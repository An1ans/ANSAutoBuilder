package com.ans.autobuilder.builder;

import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.network.HubRow;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketHubState;
import com.ans.autobuilder.server.SharedStash;
import cpw.mods.fml.common.FMLLog;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/** Admin panel and shared builds. Everything here runs on the server thread. */
public final class BuildHub {
   public static final int REFRESH = 0, PAUSE = 1, RESUME = 2, STOP = 3, PAUSE_ALL = 4, RESUME_ALL = 5, STOP_ALL = 6,
         TOGGLE_SHARED = 7, GIVE_NEEDED = 8, GIVE_HELD = 9, WITHDRAW = 10;
   static final Map<String, SharedStash> STASHES = new HashMap<String, SharedStash>();
   private static final Map<UUID, List<ItemStack>> RETURNS = new HashMap<UUID, List<ItemStack>>();
   private static File file;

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
      } else if (action != REFRESH) {
         ServerAutoBuilder.BuildJob job = find(taskId);
         if (job == null) {
            say(player, "§eЦього проєкту вже немає.");
         } else if (action == TOGGLE_SHARED) {
            if (job.playerUuid.equals(player.getUniqueID())) {
               job.shared = !job.shared;
               ServerAutoBuilder.dirty = true;
               if (!job.shared) {
                  refundOthers(job);
               }
               say(player, job.shared ? "§aПроєкт відкрито для спільного внеску." : "§eСпільний внесок закрито, чужі матеріали повертаються.");
            }
         } else if (action == WITHDRAW) {
            SharedStash stash = STASHES.get(job.taskId);
            if (stash != null) {
               give(player, stash.withdraw(player.getUniqueID()));
               job.needAtMs = 0L;
            }
         } else if (job.shared || job.playerUuid.equals(player.getUniqueID())) {
            donate(player, job, action == GIVE_HELD);
         }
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

   /** What the unbuilt blocks cost, minus what is already in the stash. */
   static List<ItemStack> need(ServerAutoBuilder.BuildJob job) {
      long now = System.currentTimeMillis();
      if (job.need != null && now - job.needAtMs < 5000L) {
         return job.need;
      }
      Map<String, ItemStack> sum = new LinkedHashMap<String, ItemStack>();
      for (ServerAutoBuilder.BuildBlock b : job.queue) {
         Block block = b.done ? null : Block.getBlockById(b.blockId);
         if (block == null) {
            continue;
         }
         try {
            NBTTagCompound tag = b.tileNbt == null ? null : ModTileCompat.validatedBuildTile(block, b.tileNbt);
            for (ItemStack s : ModTileCompat.resolveItemStacks(block, ModTileCompat.survivalMeta(block, b.meta), tag)) {
               if (s != null && s.getItem() != null) {
                  String key = net.minecraft.item.Item.getIdFromItem(s.getItem()) + ":" + s.getItemDamage() + ":" + s.getTagCompound();
                  ItemStack total = sum.get(key);
                  if (total == null) {
                     total = s.copy();
                     total.stackSize = 0;
                     sum.put(key, total);
                  }
                  total.stackSize++;
               }
            }
         } catch (RuntimeException | LinkageError ex) {
            FMLLog.warning("[ANS] Cannot price block %s: %s", block, ex.getClass().getSimpleName());
         }
      }
      SharedStash stash = STASHES.get(job.taskId);
      List<ItemStack> need = new ArrayList<ItemStack>();
      for (ItemStack s : sum.values()) {
         s.stackSize -= stash == null ? 0 : stash.count(s);
         if (s.stackSize > 0) {
            need.add(s);
         }
      }
      Collections.sort(need, new Comparator<ItemStack>() {
         public int compare(ItemStack a, ItemStack b) {
            return b.stackSize - a.stackSize;
         }
      });
      job.need = need;
      job.needAtMs = now;
      return need;
   }

   private static void donate(EntityPlayerMP player, ServerAutoBuilder.BuildJob job, boolean heldOnly) {
      job.needAtMs = 0L;
      List<ItemStack> need = need(job);
      SharedStash stash = STASHES.get(job.taskId);
      if (stash == null) {
         stash = new SharedStash();
      }
      int moved = 0;
      ItemStack[] inv = player.inventory.mainInventory;
      for (int slot = 0; slot < inv.length; slot++) {
         if (inv[slot] == null || heldOnly && slot != player.inventory.currentItem) {
            continue;
         }
         for (ItemStack wanted : need) {
            if (wanted.stackSize > 0 && inv[slot] != null && ServerAutoBuilder.sameItem(wanted, inv[slot])) {
               int n = Math.min(wanted.stackSize, inv[slot].stackSize);
               stash.add(player.getUniqueID(), player.getCommandSenderName(), inv[slot], n);
               player.inventory.decrStackSize(slot, n);
               wanted.stackSize -= n;
               moved += n;
            }
         }
      }
      job.needAtMs = 0L;
      if (moved > 0) {
         STASHES.put(job.taskId, stash);
         player.inventory.markDirty();
         player.inventoryContainer.detectAndSendChanges();
         job.unavailableMaterials.clear();
         job.retryAtMs = 0L;
         say(player, "§aВнесено предметів: " + moved + " у «" + job.projectName + "».");
         EntityPlayerMP owner = online(job.playerUuid);
         if (owner != null && owner != player) {
            notify(owner, "§a" + player.getCommandSenderName() + " вніс " + moved + " предм. у «" + job.projectName + "».");
         }
      } else {
         say(player, heldOnly ? "§eПредмет у руці зараз не потрібен." : "§eВ інвентарі немає потрібних матеріалів.");
      }
   }

   private static void refundOthers(ServerAutoBuilder.BuildJob job) {
      SharedStash stash = STASHES.get(job.taskId);
      if (stash != null) {
         for (UUID donor : new ArrayList<UUID>(stash.stats.keySet())) {
            if (!donor.equals(job.playerUuid)) {
               queueReturn(donor, stash.withdraw(donor));
            }
         }
      }
   }

   private static void queueReturn(UUID donor, List<ItemStack> items) {
      if (!items.isEmpty()) {
         List<ItemStack> list = RETURNS.get(donor);
         if (list == null) {
            RETURNS.put(donor, list = new ArrayList<ItemStack>());
         }
         list.addAll(items);
      }
   }

   private static void give(EntityPlayerMP player, List<ItemStack> items) {
      for (ItemStack item : items) {
         ItemStack s = item.copy();
         player.inventory.addItemStackToInventory(s);
         if (s.stackSize > 0) {
            player.entityDropItem(s, 0.0F);
         }
      }
      if (!items.isEmpty()) {
         player.inventoryContainer.detectAndSendChanges();
      }
   }

   /** One place for every way a job can end: whatever is left in its stash goes back to the givers. */
   static void tick() {
      if (!STASHES.isEmpty()) {
         java.util.Set<String> alive = new java.util.HashSet<String>();
         for (ServerAutoBuilder.BuildJob job : all()) {
            alive.add(job.taskId);
         }
         for (Iterator<Map.Entry<String, SharedStash>> it = STASHES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, SharedStash> e = it.next();
            if (!alive.contains(e.getKey())) {
               for (UUID donor : e.getValue().stats.keySet()) {
                  queueReturn(donor, e.getValue().withdraw(donor));
               }
               it.remove();
            }
         }
      }
      for (Iterator<Map.Entry<UUID, List<ItemStack>>> it = RETURNS.entrySet().iterator(); it.hasNext(); ) {
         Map.Entry<UUID, List<ItemStack>> e = it.next();
         EntityPlayerMP player = online(e.getKey());
         if (player != null && !player.isDead) {
            give(player, e.getValue());
            say(player, "§eПовернуто невикористані матеріали зі спільного будівництва.");
            it.remove();
         }
      }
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
         boolean mine = job.playerUuid.equals(player.getUniqueID());
         float ms = active ? (float)(job.loadNs / 1000000.0) : 0.0F;
         total += ms;
         if (!admin && !mine && !job.shared || rows.size() >= 100) {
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
         row.ms = admin ? ms : 0.0F;
         row.shared = job.shared;
         row.mine = mine;
         if (job.shared || mine) {
            StringBuilder text = new StringBuilder();
            List<ItemStack> need = need(job);
            for (int i = 0; i < need.size() && i < 6; i++) {
               text.append(need.get(i).getDisplayName()).append(" x").append(need.get(i).stackSize).append('\n');
            }
            if (need.size() > 6) {
               text.append("… ще видів: ").append(need.size() - 6);
            }
            row.need = text.toString();
            SharedStash stash = STASHES.get(job.taskId);
            StringBuilder who = new StringBuilder();
            if (stash != null) {
               int shown = 0;
               for (Map.Entry<UUID, int[]> s : stash.stats.entrySet()) {
                  if (shown++ == 8) {
                     break;
                  }
                  who.append(stash.names.get(s.getKey())).append(": дав ").append(s.getValue()[0]).append(", пішло в діло ")
                        .append(s.getValue()[1]).append('\n');
               }
            }
            row.donors = who.toString();
         }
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

   static void load(File worldDir) {
      STASHES.clear();
      RETURNS.clear();
      file = new File(worldDir, "shared.dat");
      if (!file.exists()) {
         return;
      }
      try {
         FileInputStream in = new FileInputStream(file);
         NBTTagCompound tag;
         try {
            tag = CompressedStreamTools.readCompressed(in);
         } finally {
            in.close();
         }
         NBTTagList stashes = tag.getTagList("stashes", 10);
         for (int i = 0; i < stashes.tagCount(); i++) {
            NBTTagCompound t = stashes.getCompoundTagAt(i);
            STASHES.put(t.getString("task"), SharedStash.read(t));
         }
         NBTTagList returns = tag.getTagList("returns", 10);
         for (int i = 0; i < returns.tagCount(); i++) {
            NBTTagCompound t = returns.getCompoundTagAt(i);
            ItemStack item = ItemStack.loadItemStackFromNBT(t);
            if (item != null) {
               queueReturn(UUID.fromString(t.getString("donor")), Collections.singletonList(item));
            }
         }
      } catch (Exception ex) {
         FMLLog.warning("[ANS] Cannot read %s: %s", file, ex);
         file.renameTo(new File(file.getPath() + ".bad-" + System.currentTimeMillis()));
      }
   }

   /** Called together with the world save, so stash and player inventories stay in step after a crash. */
   static void save() {
      if (file == null) {
         return;
      }
      try {
         NBTTagCompound tag = new NBTTagCompound();
         NBTTagList stashes = new NBTTagList();
         for (Map.Entry<String, SharedStash> e : STASHES.entrySet()) {
            NBTTagCompound t = e.getValue().write();
            t.setString("task", e.getKey());
            stashes.appendTag(t);
         }
         NBTTagList returns = new NBTTagList();
         for (Map.Entry<UUID, List<ItemStack>> e : RETURNS.entrySet()) {
            for (ItemStack item : e.getValue()) {
               NBTTagCompound t = item.writeToNBT(new NBTTagCompound());
               t.setString("donor", e.getKey().toString());
               returns.appendTag(t);
            }
         }
         tag.setTag("stashes", stashes);
         tag.setTag("returns", returns);
         File tmp = new File(file.getPath() + ".tmp");
         FileOutputStream out = new FileOutputStream(tmp);
         try {
            CompressedStreamTools.writeCompressed(tag, out);
         } finally {
            out.close();
         }
         Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception ex) {
         FMLLog.warning("[ANS] Cannot save shared stash: %s", ex);
      }
   }
}
