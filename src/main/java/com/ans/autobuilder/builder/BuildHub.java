package com.ans.autobuilder.builder;

import com.ans.autobuilder.network.HubRow;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketHubState;
import com.ans.autobuilder.network.PacketJournalPage;
import com.ans.autobuilder.network.PacketJournalRequest;
import com.ans.autobuilder.server.BuildJournal;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/** Admin panel. Everything here runs on the server thread. */
public final class BuildHub {
   public static final int REFRESH = 0, PAUSE = 1, RESUME = 2, STOP = 3, PAUSE_ALL = 4, RESUME_ALL = 5, STOP_ALL = 6;

   private BuildHub() {
   }

   public static boolean isAdmin(EntityPlayerMP player) {
      return player.canCommandSenderUseCommand(2, "ansab");
   }

   public static void handle(EntityPlayerMP player, int action, String taskId) {
      if (action >= PAUSE && action <= STOP_ALL) {
         if (!isAdmin(player)) {
            return;
         }
         admin(player, action, taskId);
      }
      send(player);
   }

   private static void admin(EntityPlayerMP player, int action, String taskId) {
      List<ServerAutoBuilder.BuildJob> targets = new ArrayList<ServerAutoBuilder.BuildJob>();
      if (action >= PAUSE_ALL) {
         targets.addAll(all());
      } else {
         ServerAutoBuilder.BuildJob job = find(taskId);
         if (job != null) {
            targets.add(job);
         }
      }
      // Queued jobs go first, so stopping a player's active job does not promote one that is about to be stopped.
      Collections.sort(targets, new Comparator<ServerAutoBuilder.BuildJob>() {
         public int compare(ServerAutoBuilder.BuildJob a, ServerAutoBuilder.BuildJob b) {
            return Boolean.compare(isActive(a), isActive(b));
         }
      });
      for (ServerAutoBuilder.BuildJob job : targets) {
         EntityPlayerMP owner = online(job.playerUuid);
         if (action == STOP || action == STOP_ALL) {
            ServerAutoBuilder.removeJob(job, owner);
            notify(owner, "§cАдміністратор §e" + player.getCommandSenderName() + "§c зупинив «" + job.projectName + "».");
         } else {
            boolean pause = action == PAUSE || action == PAUSE_ALL;
            if (pause == job.paused || !pause && ServerAutoBuilder.isEmergencyLocked()) {
               continue;
            }
            job.paused = pause;
            if (pause) {
               ServerAutoBuilder.cancelCraft(job);
            } else {
               job.retryAtMs = 0L;
               job.waitReason = "";
               job.unavailableMaterials.clear();
            }
            notify(owner, (pause ? "§eАдміністратор поставив на паузу «" : "§aАдміністратор продовжив «") + job.projectName + "».");
         }
         ServerAutoBuilder.dirty = true;
         if (owner != null) {
            ServerAutoBuilder.syncStatusToPlayer(owner);
         }
      }
      FMLLog.info("[ANS] Admin %s: action %s on %s job(s)", player.getCommandSenderName(), action, targets.size());
   }

   public static void sendJournal(EntityPlayerMP player, PacketJournalRequest request) {
      if (!isAdmin(player)) {
         return;
      }
      List<BuildJournal.Entry> running = new ArrayList<BuildJournal.Entry>();
      for (ServerAutoBuilder.BuildJob job : ServerAutoBuilder.ACTIVE_JOBS.values()) {
         if (job.box != null) {
            running.add(ServerAutoBuilder.journalEntry(job, BuildJournal.RUNNING));
         }
      }
      List<BuildJournal.Entry> found = BuildJournal.find(running, request.name, player.dimension, request.x, request.z, request.radius);
      int from = (int)Math.min((long)request.page * PacketJournalPage.SIZE, found.size());
      List<BuildJournal.Entry> rows = found.subList(from, Math.min(from + PacketJournalPage.SIZE, found.size()));
      PacketHandler.INSTANCE.sendTo(new PacketJournalPage(request.page, found.size(), new ArrayList<BuildJournal.Entry>(rows)), player);
   }

   private static boolean isActive(ServerAutoBuilder.BuildJob job) {
      return ServerAutoBuilder.ACTIVE_JOBS.get(job.playerUuid) == job;
   }

   static List<ServerAutoBuilder.BuildJob> all() {
      List<ServerAutoBuilder.BuildJob> jobs = new ArrayList<ServerAutoBuilder.BuildJob>(ServerAutoBuilder.ACTIVE_JOBS.values());
      for (List<ServerAutoBuilder.BuildJob> queued : ServerAutoBuilder.QUEUED_JOBS.values()) {
         jobs.addAll(queued);
      }
      return jobs;
   }

   private static ServerAutoBuilder.BuildJob find(String taskId) {
      for (ServerAutoBuilder.BuildJob job : all()) {
         if (job.taskId.equals(taskId)) {
            return job;
         }
      }
      return null;
   }

   private static EntityPlayerMP online(UUID uuid) {
      MinecraftServer server = MinecraftServer.getServer();
      if (server != null) {
         for (Object o : server.getConfigurationManager().playerEntityList) {
            if (((EntityPlayerMP)o).getUniqueID().equals(uuid)) {
               return (EntityPlayerMP)o;
            }
         }
      }
      return null;
   }

   private static void say(EntityPlayerMP player, String text) {
      player.addChatMessage(new ChatComponentText("§d[ANS AutoBuilder]§f " + text));
   }

   private static void notify(EntityPlayerMP player, String text) {
      if (player != null) {
         say(player, text);
      }
   }

   public static void send(EntityPlayerMP player) {
      boolean admin = isAdmin(player);
      List<HubRow> rows = new ArrayList<HubRow>();
      float total = 0.0F;
      for (ServerAutoBuilder.BuildJob job : all()) {
         boolean active = isActive(job);
         float ms = active ? (float)(job.loadNs / 1000000.0) : 0.0F;
         total += ms;
         if (!admin || rows.size() >= 100) {
            continue;
         }
         HubRow row = new HubRow();
         row.taskId = job.taskId;
         row.owner = job.playerName;
         row.project = job.projectName;
         row.status = job.paused ? HubRow.PAUSED : !active ? HubRow.QUEUED : HubRow.ACTIVE;
         row.note = active ? job.waitReason : "";
         row.placed = job.placedCount;
         row.total = job.totalCount;
         row.ms = ms;
         rows.add(row);
      }
      MinecraftServer server = MinecraftServer.getServer();
      long sum = 0L;
      for (long t : server.tickTimeArray) {
         sum += t;
      }
      float mspt = (float)(sum / (double)server.tickTimeArray.length / 1000000.0);
      PacketHandler.INSTANCE.sendTo(new PacketHubState(admin, admin ? mspt : 0.0F, admin ? total : 0.0F, rows), player);
   }
}
