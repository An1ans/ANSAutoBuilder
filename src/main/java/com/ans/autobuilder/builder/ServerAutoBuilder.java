package com.ans.autobuilder.builder;

import appeng.api.config.SecurityPermissions;
import appeng.api.networking.crafting.ICraftingJob;
import appeng.api.networking.crafting.ICraftingLink;
import com.ans.autobuilder.compat.ArchCraft;
import com.ans.autobuilder.compat.AE2Helper;
import com.ans.autobuilder.compat.ClaimProtectionHelper;
import com.ans.autobuilder.compat.DeluxeHelper;
import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.license.LicenseGuard;
import com.ans.autobuilder.item.ItemMECard;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketSyncBoundKey;
import com.ans.autobuilder.network.PacketSyncBuildProgress;
import com.ans.autobuilder.network.PacketSyncMaterialsStatus;
import com.ans.autobuilder.network.PacketSyncTasks;
import com.ans.autobuilder.network.PacketTaskAction;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.BuildJournal;
import com.ans.autobuilder.server.StashRefund;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.Future;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class ServerAutoBuilder {
   public static final String NBT_BOUND_KEY = "ansAutoBuilderMeKey";
   static final Map<UUID, ServerAutoBuilder.BuildJob> ACTIVE_JOBS = new ConcurrentHashMap<>();
   static final Map<UUID, List<ServerAutoBuilder.BuildJob>> QUEUED_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, List<ServerAutoBuilder.BuildBlock>> STAGING_BUFFERS = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> DAILY_QUOTA_USED = new ConcurrentHashMap<>();
   private static volatile String currentQuotaDay = "";
   private static volatile boolean serverStopping = false;
   private static File persistenceFile = null;
   private int tickCounter = 0;
   private long tickStartNs;
   private int jobCursor;
   static boolean dirty = true;
   private static boolean emergencyLocked = false;
   private static final ArrayBlockingQueue<Runnable> requests = new ArrayBlockingQueue<>(8192);
   /** Above the ~420 chunks of the largest default upload, far below the shared queue. */
   private static final int MAX_PENDING_PER_PLAYER = 1024;
   private static final ConcurrentHashMap<UUID, AtomicInteger> PENDING = new ConcurrentHashMap<>();
   private static final Map<UUID, EntityPlayerMP> OVERFLOWED = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> STAGING_NEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> STAGING_LAST = new ConcurrentHashMap<>();
   private static final long STAGING_IDLE_MS = 120000L;
   private static final Map<UUID, Long> LAST_MATERIALS_MS = new ConcurrentHashMap<>();
   /** Built controllers wait here until GregTech has ticked them. */
   private static final List<LaunchTask> LAUNCH_CHECKS = new ArrayList<>();
   private static final ThreadLocal<SimpleDateFormat> DAY_FMT = new ThreadLocal<SimpleDateFormat>() {
      protected SimpleDateFormat initialValue() {
         return new SimpleDateFormat("yyyy-MM-dd");
      }
   };

   private static int countUndone(List<ServerAutoBuilder.BuildBlock> list) {
      int index = 0;

      for (int i = 0; i < list.size(); i++) {
         if (!((ServerAutoBuilder.BuildBlock)list.get(i)).done) {
            index++;
         }
      }

      return index;
   }

   private static long chunkKey(int value, int value2) {
      return (long)value << 32 | value2 & 4294967295L;
   }

   /** Called on the server thread: an upload with dropped chunks would otherwise wait forever without a word. */
   private static void abortOverflowedUploads() {
      for (Iterator<Map.Entry<UUID, EntityPlayerMP>> it = OVERFLOWED.entrySet().iterator(); it.hasNext(); ) {
         Map.Entry<UUID, EntityPlayerMP> entry = it.next();
         AtomicInteger pending = PENDING.get(entry.getKey());
         // The accepted chunks go first, otherwise they would re-create the buffer.
         if (pending == null || pending.get() == 0) {
            it.remove();
            STAGING_NEXT.remove(entry.getKey());
            if (STAGING_BUFFERS.remove(entry.getKey()) != null) {
               entry.getValue().addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Проєкт завеликий для передачі: запуск скасовано."));
            }
         }
      }
   }

   public static void submit(EntityPlayerMP player, Runnable task) {
      if (player != null && !serverStopping) {
         AtomicInteger pending = PENDING.computeIfAbsent(player.getUniqueID(), k -> new AtomicInteger());
         if (pending.incrementAndGet() > MAX_PENDING_PER_PLAYER) {
            pending.decrementAndGet();
            OVERFLOWED.put(player.getUniqueID(), player);
            return;
         }

         boolean queued = requests.offer(() -> {
            pending.decrementAndGet();
            MinecraftServer server = MinecraftServer.getServer();
            if (server != null && server.getConfigurationManager().playerEntityList.contains(player)) {
               task.run();
            }
         });
         if (!queued) {
            pending.decrementAndGet();
            OVERFLOWED.put(player.getUniqueID(), player);
         }
      }
   }

   static boolean verifiedCard(EntityPlayerMP player, long value) {
      for (ItemStack stack : player.inventory.mainInventory) {
         if (stack != null && stack.getItem() instanceof ItemMECard && ItemMECard.isLinked(stack) && ItemMECard.getParsedKey(stack) == value) {
            return true;
         }
      }

      return false;
   }

   public static void onServerStarting(MinecraftServer server) {
      serverStopping = false;
      ACTIVE_JOBS.clear();
      QUEUED_JOBS.clear();
      STAGING_BUFFERS.clear();
      requests.clear();
      PENDING.clear();
      STAGING_NEXT.clear();
      OVERFLOWED.clear();
      LAST_MATERIALS_MS.clear();
      BuildJournal.unload();
      CraftOrder.clear();
      LAUNCH_CHECKS.clear();
      DeluxeHelper.reset();
      PublicSchematicManager.resetTransfers();
      DAILY_QUOTA_USED.clear();
      currentQuotaDay = "";
      emergencyLocked = false;
      persistenceFile = null;
      dirty = true;
      if (server != null) {
         try {
            File file = server.getEntityWorld().getSaveHandler().getWorldDirectory();
            File file2 = new File(file, "ansautobuilder");
            if (!file2.exists()) {
               file2.mkdirs();
            }

            persistenceFile = new File(file2, "tasks.dat");
            loadTasksFromDisk();
            StashRefund.load(file2);
            BuildJournal.load(file2);
         } catch (Throwable ex) {
         }
      }
   }

   public static void onServerStopping() {
      serverStopping = true;
      PublicSchematicManager.resetTransfers();
      requests.clear();
      STAGING_BUFFERS.clear();
      saveTasksToDisk();
      BuildJournal.unload();
      CraftOrder.clear();
      LAUNCH_CHECKS.clear();
      ACTIVE_JOBS.clear();
      QUEUED_JOBS.clear();
      PENDING.clear();
      STAGING_NEXT.clear();
      OVERFLOWED.clear();
      LAST_MATERIALS_MS.clear();
   }

   private static String todayStr() {
      return DAY_FMT.get().format(new Date());
   }

   private static int getDailyUsed(UUID uuid) {
      String day = todayStr();
      if (!day.equals(currentQuotaDay)) {
         DAILY_QUOTA_USED.clear();
         currentQuotaDay = day;
      }

      Integer value = DAILY_QUOTA_USED.get(uuid);
      return value != null ? value : 0;
   }

   private static void addDailyUsed(UUID uuid, int value) {
      String day = todayStr();
      if (!day.equals(currentQuotaDay)) {
         DAILY_QUOTA_USED.clear();
         currentQuotaDay = day;
      }

      Integer value2 = DAILY_QUOTA_USED.get(uuid);
      DAILY_QUOTA_USED.put(uuid, (value2 != null ? value2 : 0) + value);
      dirty = true;
   }

   public static void setPersistedMeKey(EntityPlayerMP player, long value) {
      NBTTagCompound tag = player.getEntityData();
      NBTTagCompound compoundTag = tag.getCompoundTag("PlayerPersisted");
      compoundTag.setLong("ansAutoBuilderMeKey", value);
      tag.setTag("PlayerPersisted", compoundTag);
   }

   public static boolean hasPersistedMeKey(EntityPlayerMP player) {
      NBTTagCompound tag = player.getEntityData();
      if (tag.hasKey("PlayerPersisted")) {
         NBTTagCompound compoundTag = tag.getCompoundTag("PlayerPersisted");
         return compoundTag.hasKey("ansAutoBuilderMeKey");
      } else {
         return false;
      }
   }

   public static long getPersistedMeKey(EntityPlayerMP player) {
      return player.getEntityData().getCompoundTag("PlayerPersisted").getLong("ansAutoBuilderMeKey");
   }

   public static void syncStatusToPlayer(EntityPlayerMP player) {
      if (player != null) {
         boolean flag = hasPersistedMeKey(player);
         long value = flag ? getPersistedMeKey(player) : 0L;
         boolean isDeluxe = DeluxeHelper.hasDeluxe(player);
         ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(player.getUniqueID());
         if (buildJob != null) {
            buildJob.isDeluxe = isDeluxe;
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncBoundKey(flag, value, isDeluxe, ModConfig.normalBuildRadius), player);
         DeluxeHelper.sent(player, isDeluxe);
         syncTasksToPlayer(player);
         syncProgressToPlayer(player, buildJob, false, "");
      }
   }

   public static void syncTasksToPlayer(EntityPlayerMP player) {
      if (player != null) {
         UUID uuid = player.getUniqueID();
         ArrayList list = new ArrayList();
         ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
         if (buildJob != null) {
            list.add(
               new ClientStatusCache.TaskInfo(
                  buildJob.taskId, buildJob.projectName, buildJob.totalCount - buildJob.remainingCount, buildJob.totalCount, buildJob.paused ? 1 : 0, buildJob.buildOrder.ordinal()
               )
            );
         }

         List list2 = QUEUED_JOBS.get(uuid);
         if (list2 != null) {
            for (int i = 0; i < list2.size(); i++) {
               ServerAutoBuilder.BuildJob buildJob2 = (ServerAutoBuilder.BuildJob)list2.get(i);
               list.add(new ClientStatusCache.TaskInfo(buildJob2.taskId, buildJob2.projectName, buildJob2.placedCount, buildJob2.totalCount, 2, buildJob2.buildOrder.ordinal()));
            }
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncTasks(list), player);
      }
   }

   private static void syncProgressToPlayer(EntityPlayerMP player, ServerAutoBuilder.BuildJob buildJob, boolean flag, String text) {
      if (player != null) {
         if (buildJob == null) {
            PacketHandler.INSTANCE.sendTo(new PacketSyncBuildProgress(false, false, false, "", 0, 0, -1, flag, text), player);
         } else {
            int value = estimateRemainingSeconds(buildJob, System.currentTimeMillis());
            boolean flag2 = buildJob.pendingCraftFuture != null || buildJob.activeCraftLink != null;
            PacketHandler.INSTANCE
               .sendTo(
                  new PacketSyncBuildProgress(
                     true, buildJob.paused, flag2, buildJob.projectName, buildJob.totalCount - buildJob.remainingCount, buildJob.totalCount, value, flag, text
                  ),
                  player
               );
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLogin(PlayerLoggedInEvent playerLoggedInEvent) {
      if (playerLoggedInEvent.player instanceof EntityPlayerMP) {
         EntityPlayerMP player = (EntityPlayerMP)playerLoggedInEvent.player;
         syncStatusToPlayer(player);
         ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(player.getUniqueID());
         if (buildJob != null && !buildJob.paused) {
            player.addChatMessage(
               new ChatComponentText(
                  "§a[ANS AutoBuilder]§f Продовжено збережений проєкт «§e" + buildJob.projectName + "§f» (залишилось §6" + buildJob.remainingCount + "§f бл.)."
               )
            );
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLogout(PlayerLoggedOutEvent playerLoggedOutEvent) {
      if (playerLoggedOutEvent.player != null) {
         UUID uuid = playerLoggedOutEvent.player.getUniqueID();
         STAGING_BUFFERS.remove(uuid);
         DeluxeHelper.forget(uuid);
         PublicSchematicManager.forget(uuid);
         dirty = true;
      }
   }

   @SubscribeEvent
   public void onPlayerDeath(LivingDeathEvent livingDeathEvent) {
      if (livingDeathEvent.entityLiving instanceof EntityPlayerMP) {
         EntityPlayerMP player = (EntityPlayerMP)livingDeathEvent.entityLiving;
         UUID uuid = player.getUniqueID();
         ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
         if (buildJob != null && !buildJob.paused) {
            buildJob.retryAtMs = System.currentTimeMillis() + 5000L;
            dirty = true;
            player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Завдання «§e" + buildJob.projectName + "§f» очікує повернення гравця."));
            syncProgressToPlayer(player, buildJob, false, "");
            syncTasksToPlayer(player);
         }
      }
   }

   @SubscribeEvent
   public void onDimensionChange(PlayerChangedDimensionEvent playerChangedDimensionEvent) {
      if (playerChangedDimensionEvent.player instanceof EntityPlayerMP) {
         EntityPlayerMP player = (EntityPlayerMP)playerChangedDimensionEvent.player;
         UUID uuid = player.getUniqueID();
         ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
         if (buildJob != null && !buildJob.paused) {
            buildJob.retryAtMs = System.currentTimeMillis() + 5000L;
            dirty = true;
            player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Завдання «§e" + buildJob.projectName + "§f» очікує повернення у вимір."));
            syncProgressToPlayer(player, buildJob, false, "");
            syncTasksToPlayer(player);
         }
      }
   }

   public static void receiveChunk(
      EntityPlayerMP player,
      boolean flag,
      long value,
      boolean flag2,
      boolean flag3,
      BuildOrder buildOrder,
      int value2,
      int value3,
      String text,
      boolean flag4,
      int value4,
      boolean flag5,
      List<ServerAutoBuilder.BuildBlock> list,
      int seq
   ) {
      if (player != null && !emergencyLocked) {
         UUID uuid = player.getUniqueID();
         if (flag2) {
            STAGING_BUFFERS.put(uuid, new ArrayList<>());
            STAGING_NEXT.put(uuid, 0);
         }

         Integer expected = STAGING_NEXT.get(uuid);
         if (expected == null || expected != seq) {
            STAGING_BUFFERS.remove(uuid);
            if (STAGING_NEXT.remove(uuid) != null || flag3) {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Проєкт передано не повністю. Спробуйте ще раз."));
            }

            return;
         }

         STAGING_NEXT.put(uuid, seq + 1);
         STAGING_LAST.put(uuid, System.currentTimeMillis());

         List list2 = STAGING_BUFFERS.get(uuid);
         if (list2 != null) {
            int value5 = ModConfig.enablePlayerLimits ? ModConfig.maxBlocksPerTask : 10000000;
            if (list != null && list.size() <= value5 - list2.size()) {
               list2.addAll(list);
               if (flag3) {
                  List list3 = STAGING_BUFFERS.remove(uuid);
                  if (list3 != null && !list3.isEmpty()) {
                     flag = flag && verifiedCard(player, value);
                     boolean flag6 = flag || hasPersistedMeKey(player);
                     long value6 = flag ? value : (flag6 ? getPersistedMeKey(player) : 0L);
                     startOrQueueJob(player, flag6, value6, buildOrder, value2, value3, text, flag4, value4, flag5, list3);
                  }
               }
            } else {
               STAGING_BUFFERS.remove(uuid);
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Ліміт завдання · " + value5 + " блоків"));
            }
         }
      }
   }

   public static void startOrQueueJob(
      EntityPlayerMP player,
      boolean flag,
      long value,
      BuildOrder buildOrder,
      int value2,
      int value3,
      String text,
      boolean flag2,
      int scheduleMode,
      boolean flag3,
      List<ServerAutoBuilder.BuildBlock> list
   ) {
      if (player != null && list != null && !list.isEmpty()) {
         if (emergencyLocked) {
            player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Серверний аварійний стоп активний."));
         } else {
            scheduleMode = Math.max(0, Math.min(2, scheduleMode));
            if (ModConfig.isDimensionBlocked(player.dimension)) {
               player.addChatMessage(
                  new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування в цьому вимірі (" + player.dimension + ") заборонено лімітом конфігу.")
               );
            } else if (player.dimension != 0 && !ModConfig.allowOtherDimensions) {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування дозволено лише в основному світі (Overworld)."));
            } else if (player.dimension == 0 && !ModConfig.allowOverworldAnywhere) {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування в Overworld вимкнено в конфігу."));
            } else if (list.size() <= 10000000 && (!ModConfig.enablePlayerLimits || list.size() <= ModConfig.maxBlocksPerTask)) {
               if (ModConfig.enableDailyQuotas && getDailyUsed(player.getUniqueID()) >= ModConfig.dailyBlockQuota) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Денну квоту блоків (§e" + ModConfig.dailyBlockQuota + "§f) вичерпано."));
               } else {
                  ArrayList list2 = new ArrayList(list.size());
                  int index = 0;
                  HashSet set = new HashSet();

                  for (int i = 0; i < list.size(); i++) {
                     ServerAutoBuilder.BuildBlock buildBlock = (ServerAutoBuilder.BuildBlock)list.get(i);
                     if (buildBlock != null
                        && validPosition(buildBlock.x, buildBlock.y, buildBlock.z)
                        && buildBlock.meta >= 0
                        && buildBlock.meta <= 65535
                        && set.add(positionKey(buildBlock.x, buildBlock.y, buildBlock.z))) {
                        Block block = Block.getBlockById(buildBlock.blockId);
                        if (block != null && block != Blocks.air && !ModTileCompat.isLiquidBlock(block)) {
                           if (ModConfig.isBlockBlacklisted(block, buildBlock.meta)) {
                              index++;
                           } else {
                              list2.add(buildBlock);
                           }
                        }
                     } else {
                        index++;
                     }
                  }

                  if (index > 0) {
                     player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Пропущено §c" + index + "§f блоків із чорного списку конфігу."));
                  }

                  if (list2.isEmpty()) {
                     player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає дозволених блоків для побудови."));
                  } else {
                     applyBuildOrder(list2, buildOrder, value2, value3, player.posX, player.posY, player.posZ);
                     boolean hasDeluxe = DeluxeHelper.hasDeluxe(player);
                     UUID uuid = player.getUniqueID();
                     if (flag2 && ACTIVE_JOBS.containsKey(uuid)) {
                        List<ServerAutoBuilder.BuildJob> list3 = QUEUED_JOBS.get(uuid);
                        if (list3 == null) {
                           list3 = new ArrayList();
                           QUEUED_JOBS.put(uuid, list3);
                        }

                        if (list3.size() < 100 && (!ModConfig.enablePlayerLimits || list3.size() + 1 < ModConfig.maxQueuedTasksPerPlayer)) {
                           ServerAutoBuilder.BuildJob buildJob = new ServerAutoBuilder.BuildJob(
                              null, uuid, player.getCommandSenderName(), text, player.dimension, flag, value, buildOrder, value2, value3, list2, hasDeluxe
                           );
                           if (hasDeluxe && ModConfig.enableScheduler) {
                              buildJob.scheduleMode = scheduleMode;
                              buildJob.allowOffline = flag3 && ModConfig.schedulerAllowOffline;
                           }

                           list3.add(buildJob);
                           dirty = true;
                           player.addChatMessage(
                              new ChatComponentText(
                                 "§d[ANS AutoBuilder]§f Проєкт «§e"
                                    + buildJob.projectName
                                    + "§f» додано в чергу (#"
                                    + list3.size()
                                    + ", "
                                    + list2.size()
                                    + " бл.)."
                              )
                           );
                           syncTasksToPlayer(player);
                        } else {
                           player.addChatMessage(
                              new ChatComponentText("§c[ANS AutoBuilder]§f Досягнуто ліміт черги завдань (§e" + ModConfig.maxQueuedTasksPerPlayer + "§f).")
                           );
                        }
                     } else {
                        ServerAutoBuilder.BuildJob buildJob = new ServerAutoBuilder.BuildJob(
                           null, uuid, player.getCommandSenderName(), text, player.dimension, flag, value, buildOrder, value2, value3, list2, hasDeluxe
                        );
                        if (hasDeluxe && ModConfig.enableScheduler) {
                           buildJob.scheduleMode = scheduleMode;
                           buildJob.allowOffline = flag3 && ModConfig.schedulerAllowOffline;
                        }

                        ServerAutoBuilder.BuildJob replaced = ACTIVE_JOBS.get(uuid);
                        if (replaced != null) {
                           cancelCraft(replaced);
                           journal(replaced, BuildJournal.STOPPED);
                        }
                        ACTIVE_JOBS.put(uuid, buildJob);
                        dirty = true;
                        syncStatusToPlayer(player);
                        String text2 = hasDeluxe ? "§dРежим: Deluxe" : "§eРежим: Звичайний (" + ModConfig.normalBuildRadius + " бл.)";
                        player.addChatMessage(
                           new ChatComponentText(
                              "§a[ANS AutoBuilder]§f Розпочато «§e"
                                 + buildJob.projectName
                                 + "§f» ("
                                 + list2.size()
                                 + " бл., порядок: §b"
                                 + buildOrder.displayName
                                 + "§f). "
                                 + text2
                           )
                        );
                     }
                  }
               }
            } else {
               player.addChatMessage(
                  new ChatComponentText(
                     "§c[ANS AutoBuilder]§f Перевищено ліміт блоків на завдання (§e" + list.size() + "§f > §c" + ModConfig.maxBlocksPerTask + "§f)."
                  )
               );
            }
         }
      }
   }

   private static void applyBuildOrder(
      List<ServerAutoBuilder.BuildBlock> list, final BuildOrder var1, final int var2, final int var3, final double var4, final double var6, final double var8
   ) {
      if (list != null && list.size() > 1) {
         Collections.sort(
            list,
            new Comparator<ServerAutoBuilder.BuildBlock>() {
               public int compare(ServerAutoBuilder.BuildBlock buildBlock, ServerAutoBuilder.BuildBlock buildBlock2) {
                  if (var1 == BuildOrder.MATERIAL_FIRST) {
                     boolean flag = buildBlock.blockId == var2 && (var3 < 0 || buildBlock.meta == var3);
                     boolean flag2 = buildBlock2.blockId == var2 && (var3 < 0 || buildBlock2.meta == var3);
                     if (flag != flag2) {
                        return flag ? -1 : 1;
                     }
                  }

                  if (var1 == BuildOrder.SUPPORTS_FIRST || var1 == BuildOrder.MATERIAL_FIRST) {
                     boolean isSupportDependent = ModTileCompat.isSupportDependent(Block.getBlockById(buildBlock.blockId));
                     boolean flag = ModTileCompat.isSupportDependent(Block.getBlockById(buildBlock2.blockId));
                     if (isSupportDependent != flag) {
                        return isSupportDependent ? 1 : -1;
                     }
                  }

                  if (var1 == BuildOrder.NEAREST_FIRST) {
                     double amount = (buildBlock.x + 0.5 - var4) * (buildBlock.x + 0.5 - var4)
                        + (buildBlock.y + 0.5 - var6) * (buildBlock.y + 0.5 - var6)
                        + (buildBlock.z + 0.5 - var8) * (buildBlock.z + 0.5 - var8);
                     double amount2 = (buildBlock2.x + 0.5 - var4) * (buildBlock2.x + 0.5 - var4)
                        + (buildBlock2.y + 0.5 - var6) * (buildBlock2.y + 0.5 - var6)
                        + (buildBlock2.z + 0.5 - var8) * (buildBlock2.z + 0.5 - var8);
                     int value = Double.compare(amount, amount2);
                     if (value != 0) {
                        return value;
                     }
                  }

                  if (buildBlock.y != buildBlock2.y) {
                     return Integer.compare(buildBlock.y, buildBlock2.y);
                  } else {
                     return buildBlock.x != buildBlock2.x ? Integer.compare(buildBlock.x, buildBlock2.x) : Integer.compare(buildBlock.z, buildBlock2.z);
                  }
               }
            }
         );
      }
   }

   /** Removes an active or queued job; the next queued one takes the place of an active job. */
   static void removeJob(ServerAutoBuilder.BuildJob job, EntityPlayerMP owner) {
      if (ACTIVE_JOBS.get(job.playerUuid) == job) {
         cancelCraft(job);
         journal(job, BuildJournal.STOPPED);
         ACTIVE_JOBS.remove(job.playerUuid);
         promoteNextQueuedJob(job.playerUuid, owner);
      } else {
         List<ServerAutoBuilder.BuildJob> queued = QUEUED_JOBS.get(job.playerUuid);
         if (queued != null && queued.remove(job) && queued.isEmpty()) {
            QUEUED_JOBS.remove(job.playerUuid);
         }
      }
      if (owner != null) {
         syncTasksToPlayer(owner);
      }
      dirty = true;
   }

   static void cancelCraft(ServerAutoBuilder.BuildJob job) {
      if (job.pendingCraftFuture != null) {
         job.pendingCraftFuture.cancel(true);
         job.pendingCraftFuture = null;
      }

      if (job.activeCraftLink != null) {
         job.activeCraftLink.cancel();
         job.activeCraftLink = null;
      }
   }

   public static void stopJob(EntityPlayerMP player) {
      if (player != null) {
         UUID uuid = player.getUniqueID();
         STAGING_BUFFERS.remove(uuid);
         ServerAutoBuilder.BuildJob stopped = ACTIVE_JOBS.remove(uuid);
         if (stopped != null) {
            cancelCraft(stopped);
            journal(stopped, BuildJournal.STOPPED);
            dirty = true;
            player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Автобудування зупинено."));
            promoteNextQueuedJob(uuid, player);
         }

         syncStatusToPlayer(player);
      }
   }

   private static void promoteNextQueuedJob(UUID uuid, EntityPlayerMP player) {
      List list = QUEUED_JOBS.get(uuid);
      if (list != null && !list.isEmpty()) {
         ServerAutoBuilder.BuildJob buildJob = (ServerAutoBuilder.BuildJob)list.remove(0);
         if (list.isEmpty()) {
            QUEUED_JOBS.remove(uuid);
         }

         buildJob.startedMs = System.currentTimeMillis();
         if (emergencyLocked) {
            buildJob.paused = true;
         }

         ACTIVE_JOBS.put(uuid, buildJob);
         if (player != null) {
            player.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Запуск наступного завдання з черги: «§e" + buildJob.projectName + "§f»."));
         }
      }
   }

   public static void handleTaskAction(EntityPlayerMP player, int value, String text) {
      if (player != null) {
         UUID uuid = player.getUniqueID();
         if (value == 3) {
            syncTasksToPlayer(player);
         } else {
            ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
            boolean flag = value == 4 || value == 5;
            if (buildJob == null || !buildJob.taskId.equals(text) && (!flag || !"".equals(text))) {
               List list = QUEUED_JOBS.get(uuid);
               if (list != null) {
                  for (int i = 0; i < list.size(); i++) {
                     if (((ServerAutoBuilder.BuildJob)list.get(i)).taskId.equals(text)) {
                        if (value == 1) {
                           dirty = true;
                           ServerAutoBuilder.BuildJob buildJob2 = (ServerAutoBuilder.BuildJob)list.remove(i);
                           player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Видалено з черги: «" + buildJob2.projectName + "»."));
                           if (list.isEmpty()) {
                              QUEUED_JOBS.remove(uuid);
                           }
                        } else if (value == 2 && i > 0) {
                           dirty = true;
                           ServerAutoBuilder.BuildJob buildJob2 = (ServerAutoBuilder.BuildJob)list.get(i - 1);
                           list.set(i - 1, (ServerAutoBuilder.BuildJob)list.get(i));
                           list.set(i, buildJob2);
                        }
                        break;
                     }
                  }
               }

               syncTasksToPlayer(player);
            } else {
               if (flag || value == 0) {
                  boolean paused = PacketTaskAction.targetPaused(value, buildJob.paused);
                  if (buildJob.paused == paused) {
                     syncStatusToPlayer(player);
                     return;
                  }

                  if (!paused && emergencyLocked) {
                     player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Серверний аварійний стоп активний."));
                     syncStatusToPlayer(player);
                     return;
                  }

                  buildJob.paused = paused;
                  buildJob.rateSampleMs = 0L;
                  buildJob.smoothedRate = 0.0;
                  buildJob.lastCompletionMs = 0L;
                  dirty = true;
                  if (!buildJob.paused) {
                     buildJob.retryAtMs = 0L;
                     buildJob.unavailableMaterials.clear();
                     buildJob.waitReason = "";
                     buildJob.madeProgressThisPass = false;
                     buildJob.lastDeferredSupportBlock = null;
                  }

                  player.addChatMessage(
                     new ChatComponentText(
                        buildJob.paused
                           ? "§e[ANS AutoBuilder]§f Завдання «§f" + buildJob.projectName + "§e» поставлено на паузу."
                           : "§a[ANS AutoBuilder]§f Завдання «§f" + buildJob.projectName + "§a» продовжено."
                     )
                  );
               } else if (value == 1) {
                  dirty = true;
                  cancelCraft(buildJob);
                  journal(buildJob, BuildJournal.STOPPED);
                  ACTIVE_JOBS.remove(uuid);
                  player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Завдання «§f" + buildJob.projectName + "§e» скасовано."));
                  promoteNextQueuedJob(uuid, player);
               }

               syncStatusToPlayer(player);
            }
         }
      }
   }

   public static void handleMaterialsStatusRequest(EntityPlayerMP player, boolean flag, long value, List<String> list) {
      if (player != null && list != null && !list.isEmpty()) {
         long now = System.currentTimeMillis();
         Long last = LAST_MATERIALS_MS.put(player.getUniqueID(), now);
         if (last != null && now - last < 200L) {
            return;
         }

         flag = flag && verifiedCard(player, value);
         boolean flag2 = flag || hasPersistedMeKey(player);
         long value2 = flag ? value : (flag2 ? getPersistedMeKey(player) : 0L);
         AE2Helper.CachedMEHandle cachedMEHandle = new AE2Helper.CachedMEHandle(value2);
         int value3 = list.size();
         long[] longs = new long[value3];
         boolean[] booleans = new boolean[value3];

         for (int i = 0; i < value3; i++) {
            String text = (String)list.get(i);

            try {
               ItemStack stack = ArchCraft.fromItemKey(text);
               if (stack != null) {
                  int value6 = Item.getIdFromItem(stack.getItem()) << 16 ^ stack.getItemDamage();
                  if (AE2Helper.canAccess(flag2, value2, player, cachedMEHandle, SecurityPermissions.EXTRACT)) {
                     longs[i] = AE2Helper.getAvailableInME(flag2, value2, stack, value6, cachedMEHandle);
                  }

                  if (AE2Helper.canAccess(flag2, value2, player, cachedMEHandle, SecurityPermissions.CRAFT)) {
                     booleans[i] = AE2Helper.isCraftableInME(flag2, value2, stack, value6, cachedMEHandle);
                  }
               }
            } catch (Throwable ex) {
            }
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncMaterialsStatus(list, longs, booleans), player);
      }
   }

   public static boolean isEmergencyLocked() {
      return emergencyLocked;
   }

   public static int setEmergencyLocked(boolean locked) {
      emergencyLocked = locked;
      dirty = true;
      int index = 0;
      if (locked) {
         CraftOrder.clear();
         for (ServerAutoBuilder.BuildJob buildJob : ACTIVE_JOBS.values()) {
            buildJob.paused = true;
            buildJob.waitReason = "Аварійний стоп";
            buildJob.smoothedRate = 0.0;
            index++;
            if (buildJob.pendingCraftFuture != null) {
               buildJob.pendingCraftFuture.cancel(true);
               buildJob.pendingCraftFuture = null;
            }

            MinecraftServer server = MinecraftServer.getServer();
            if (server != null) {
               EntityPlayerMP player = server.getConfigurationManager().func_152612_a(buildJob.playerName);
               if (player != null && player.getUniqueID().equals(buildJob.playerUuid)) {
                  syncStatusToPlayer(player);
               }
            }
         }

         STAGING_BUFFERS.clear();
      }

      saveTasksToDisk();
      return index;
   }

   static int estimateRemainingSeconds(ServerAutoBuilder.BuildJob buildJob, long value) {
      return !buildJob.paused
            && buildJob.retryAtMs <= value
            && buildJob.pendingCraftFuture == null
            && buildJob.activeCraftLink == null
            && !(buildJob.smoothedRate <= 0.05)
            && value - buildJob.lastCompletionMs <= 5000L
         ? (int)Math.min(2.147483647E9, Math.ceil(buildJob.remainingCount / buildJob.smoothedRate))
         : -1;
   }

   static double blendRate(double amount, double amount2) {
      return amount <= 0.0 ? amount2 : amount * 0.65 + amount2 * 0.35;
   }

   private void recordCompletion(ServerAutoBuilder.BuildJob buildJob, ServerAutoBuilder.BuildBlock buildBlock) {
      long value = demandKey(buildBlock);
      Integer value2 = buildJob.remainingByType.get(value);
      if (value2 != null) {
         if (value2 <= 1) {
            buildJob.remainingByType.remove(value);
         } else {
            buildJob.remainingByType.put(value, value2 - 1);
         }
      }

      long rateSampleMs = System.currentTimeMillis();
      int rateSampleDone = buildJob.totalCount - buildJob.remainingCount;
      if (buildJob.rateSampleMs == 0L || rateSampleMs - buildJob.lastCompletionMs > 5000L) {
         buildJob.rateSampleMs = rateSampleMs;
         buildJob.rateSampleDone = rateSampleDone;
         buildJob.smoothedRate = 0.0;
      } else if (rateSampleMs - buildJob.rateSampleMs >= 1000L) {
         double amount = (rateSampleDone - buildJob.rateSampleDone) * 1000.0 / (rateSampleMs - buildJob.rateSampleMs);
         buildJob.smoothedRate = blendRate(buildJob.smoothedRate, amount);
         buildJob.rateSampleMs = rateSampleMs;
         buildJob.rateSampleDone = rateSampleDone;
      }

      buildJob.lastCompletionMs = rateSampleMs;
   }

   private static String stateOf(ServerAutoBuilder.BuildJob buildJob) {
      if (emergencyLocked) {
         return "аварійний стоп";
      } else if (buildJob.paused) {
         return "пауза";
      } else if (buildJob.activeCraftLink != null || buildJob.pendingCraftFuture != null) {
         return "AE2 автокрафт";
      } else {
         return !buildJob.waitReason.isEmpty() ? buildJob.waitReason : "активне";
      }
   }

   public static List<String> getPlayerDiagnostics(EntityPlayerMP player) {
      ArrayList list = new ArrayList();
      UUID uuid = player.getUniqueID();
      ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
      List list2 = QUEUED_JOBS.get(uuid);
      list.add("§d[ANS AutoBuilder] §fСтан сервера: " + (emergencyLocked ? "§cАварійний стоп" : "§aДоступно"));
      if (buildJob == null) {
         list.add("§7Немає активного завдання.");
      } else {
         int value = estimateRemainingSeconds(buildJob, System.currentTimeMillis());
         list.add("§fПроєкт: " + buildJob.projectName + " | " + stateOf(buildJob));
         list.add("§fВстановлено " + buildJob.placedCount + ", пропущено " + buildJob.skippedCount + ", залишилось " + buildJob.remainingCount);
         list.add("§fШвидкість: " + String.format(Locale.ROOT, "%.1f", buildJob.smoothedRate) + " бл./сек | ETA " + (value < 0 ? "—" : value + " сек"));
         list.add("§fВимір: " + buildJob.dimensionId + " | Режим: " + (buildJob.isDeluxe ? "Deluxe" : "звичайний") + " | Порядок: " + buildJob.buildOrder.displayName);
      }

      list.add("§fУ черзі: " + (list2 == null ? 0 : list2.size()));
      if (ModConfig.enableDailyQuotas) {
         list.add("§fДенна квота: " + getDailyUsed(uuid) + "/" + ModConfig.dailyBlockQuota);
      }

      return list;
   }

   public static List<String> getAdminStatusLines() {
      ArrayList list = new ArrayList();
      list.add("§d[ANS AutoBuilder] §fСервер: " + (emergencyLocked ? "§cАварійний стоп" : "§aДоступно"));
      if (ACTIVE_JOBS.isEmpty()) {
         list.add("§d[ANS AutoBuilder]§f Зараз ніхто не будує.");
         return list;
      } else {
         list.add("§d[ANS AutoBuilder]§f Активні будівництва (" + ACTIVE_JOBS.size() + "):");

         for (ServerAutoBuilder.BuildJob buildJob : ACTIVE_JOBS.values()) {
            String text = "§e[" + stateOf(buildJob) + "]";
            list.add(
               " §7- §e"
                  + buildJob.playerName
                  + "§f ("
                  + buildJob.projectName
                  + ") "
                  + text
                  + " §f| Встановлено: §6"
                  + buildJob.placedCount
                  + "§f | Пропущено: "
                  + buildJob.skippedCount
                  + "§f | Залишилось: §b"
                  + buildJob.remainingCount
            );
         }

         return list;
      }
   }

   public static boolean forceStopPlayerTasks(String text, String text2) {
      if (text != null && !text.isEmpty()) {
         boolean flag = false;
         MinecraftServer server = MinecraftServer.getServer();
         EntityPlayerMP player = server != null ? server.getConfigurationManager().func_152612_a(text) : null;

         for (UUID uuid : new ArrayList<>(ACTIVE_JOBS.keySet())) {
            ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
            if (buildJob != null && (buildJob.playerName.equalsIgnoreCase(text) || player != null && player.getUniqueID().equals(uuid))) {
               dirty = true;
               cancelCraft(buildJob);
               journal(buildJob, BuildJournal.STOPPED);
               ACTIVE_JOBS.remove(uuid);
               QUEUED_JOBS.remove(uuid);
               STAGING_BUFFERS.remove(uuid);
               flag = true;
               if (player != null) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Ваше будівництво примусово зупинено адміністратором §e" + text2 + "§f."));
                  syncStatusToPlayer(player);
               }
            }
         }

         if (!flag && player != null && QUEUED_JOBS.remove(player.getUniqueID()) != null) {
            flag = true;
            syncTasksToPlayer(player);
         }

         return flag;
      } else {
         return false;
      }
   }

   private void expireIdleUploads() {
      long now = System.currentTimeMillis();
      for (Iterator<Map.Entry<UUID, Long>> it = STAGING_LAST.entrySet().iterator(); it.hasNext(); ) {
         Map.Entry<UUID, Long> entry = it.next();
         if (now - entry.getValue() > STAGING_IDLE_MS) {
            it.remove();
            if (STAGING_BUFFERS.remove(entry.getKey()) != null) {
               STAGING_NEXT.remove(entry.getKey());
               MinecraftServer server = MinecraftServer.getServer();
               EntityPlayerMP player = server == null ? null : this.findPlayer(server, entry.getKey());
               if (player != null) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Передачу проєкту перервано. Спробуйте ще раз."));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent serverTickEvent) {
      if (serverTickEvent.phase == Phase.START) {
         this.tickStartNs = System.nanoTime();
      } else {
         long value = System.nanoTime();
         long value2 = value + tickBudgetNs(this.tickStartNs == 0L ? 0L : value - this.tickStartNs);

         for (int i = 0; i < 96 && System.nanoTime() < value2; i++) {
            Runnable task = requests.poll();
            if (task == null) {
               break;
            }

            try {
               task.run();
            } catch (RuntimeException | LinkageError ex) {
               FMLLog.warning("[ANS] Request failed: %s", new Object[]{ex.getClass().getSimpleName()});
            }
         }

         abortOverflowedUploads();
         this.tickCounter++;
         if (this.tickCounter % 20 == 0) {
            DeluxeHelper.tick(MinecraftServer.getServer());
         }
         if (this.tickCounter % 100 == 0) {
            this.expireIdleUploads();
         }

         MinecraftServer running = MinecraftServer.getServer();
         if (running != null) {
            CraftOrder.tick(running.getConfigurationManager().playerEntityList);
            this.runLaunchChecks(running);
         }
         if (this.tickCounter % 100 == 0) {
            StashRefund.tick();
         }
         for (ServerAutoBuilder.BuildJob job : ACTIVE_JOBS.values()) {
            job.loadNs = job.loadNs * 0.95 + job.tickNs * 0.05;
            job.tickNs = 0L;
         }
         if (this.tickCounter % 600 == 0 && dirty) {
            saveTasksToDisk();
         }

         if (!ACTIVE_JOBS.isEmpty()) {
            if (this.tickCounter % Math.max(1, ModConfig.tickInterval) == 0) {
               MinecraftServer server = MinecraftServer.getServer();
               if (server != null && !LicenseGuard.verifyServer(server)) {
                  LicenseGuard.notifyPlayersOnce(server);
               } else if (server != null) {
                  ArrayList list = new ArrayList<>(ACTIVE_JOBS.keySet());
                  Collections.sort(list);
                  int value3 = list.isEmpty() ? 0 : Math.floorMod(this.jobCursor++, list.size());
                  int maxConcurrent = Math.max(1, ModConfig.maxConcurrentBuilds);
                  int runningBuilds = 0;

                  ServerAutoBuilder.BuildJob timed = null;
                  long timedFrom = 0L;

                  for (int i = 0; i < list.size() && System.nanoTime() < value2; i++) {
                     UUID uuid = (UUID)list.get((value3 + i) % list.size());
                     ServerAutoBuilder.BuildJob buildJob = ACTIVE_JOBS.get(uuid);
                     long now = System.nanoTime();
                     if (timed != null) {
                        timed.tickNs += now - timedFrom;
                     }
                     timed = buildJob;
                     timedFrom = now;
                     if (buildJob != null) {
                        EntityPlayerMP player = this.findPlayer(server, buildJob.playerUuid);
                        if (player != null && !player.isDead && player.dimension == buildJob.dimensionId) {
                           buildJob.isDeluxe = DeluxeHelper.hasDeluxe(player);
                           if (!emergencyLocked && !buildJob.paused && System.currentTimeMillis() >= buildJob.retryAtMs) {
                              if (!ModConfig.isDimensionBlocked(buildJob.dimensionId)
                                 && (buildJob.dimensionId == 0 || ModConfig.allowOtherDimensions)
                                 && (buildJob.dimensionId != 0 || ModConfig.allowOverworldAnywhere)) {
                                 WorldServer world = server.worldServerForDimension(buildJob.dimensionId);
                                 if (world != null) {
                                    if (buildJob.isDeluxe && ModConfig.enableScheduler && !isScheduleWindowOpen(world, buildJob)) {
                                       buildJob.waitReason = "Очікування розкладу";
                                    } else {
                                       buildJob.waitReason = "";
                                       if (buildJob.pendingCraftFuture != null) {
                                          if (!buildJob.pendingCraftFuture.isDone()) {
                                             if (System.currentTimeMillis() - buildJob.craftWaitStartedMs > 120000L) {
                                                buildJob.pendingCraftFuture.cancel(true);
                                                buildJob.pendingCraftFuture = null;
                                                buildJob.retryAtMs = System.currentTimeMillis() + 10000L;
                                             }
                                          } else {
                                             try {
                                                ICraftingJob craftingJob = buildJob.pendingCraftFuture.get();
                                                buildJob.pendingCraftFuture = null;
                                                ICraftingLink activeCraftLink = AE2Helper.submitAutocraftJob(buildJob.meHandle, player, craftingJob);
                                                if (activeCraftLink != null) {
                                                   buildJob.activeCraftLink = activeCraftLink;
                                                   buildJob.craftWaitStartedMs = System.currentTimeMillis();
                                                } else if (craftingJob != null && !craftingJob.isSimulation()) {
                                                   // AE2 returns no link for a null requester even when it accepted the job.
                                                   buildJob.outstandingCrafts.submitted(buildJob.craftWaitItemKey, buildJob.craftWaitCount, System.currentTimeMillis());
                                                }
                                             } catch (Throwable ex) {
                                                buildJob.pendingCraftFuture = null;
                                             }
                                          }
                                       } else {
                                          // A running craft does not stop the build: AE2 delivers finished items one by one.
                                          if (buildJob.activeCraftLink != null && (buildJob.activeCraftLink.isDone() || buildJob.activeCraftLink.isCanceled())) {
                                             buildJob.activeCraftLink = null;
                                          }

                                          if (runningBuilds >= maxConcurrent) {
                                             buildJob.waitReason = "Очікування черги (" + runningBuilds + "/" + maxConcurrent + ")";
                                             continue;
                                          }
                                          runningBuilds++;

                                          int index = Math.max(1, ModConfig.blocksPerCycle);
                                          int index2 = Math.max(256, Math.min(65536, index * 16));
                                          boolean flag = false;
                                          if (buildJob.isDeluxe) {
                                             while (index > 0 && buildJob.remainingCount > 0 && index2-- > 0 && System.nanoTime() < value2) {
                                                if (buildJob.index >= buildJob.queue.size()) {
                                                   if (!buildJob.madeProgressThisPass) {
                                                      if (buildJob.lastDeferredSupportBlock != null) {
                                                         this.stopForMissingSupport(player, buildJob, buildJob.lastDeferredSupportBlock);
                                                         flag = true;
                                                      }
                                                      break;
                                                   }

                                                   buildJob.index = 0;
                                                   buildJob.madeProgressThisPass = false;
                                                   buildJob.lastDeferredSupportBlock = null;
                                                }

                                                ServerAutoBuilder.BuildBlock lastDeferredSupportBlock = buildJob.queue.get(buildJob.index);
                                                if (!lastDeferredSupportBlock.done) {
                                                   int value4 = this.safeProcessBlock(world, player, buildJob, lastDeferredSupportBlock);
                                                   if (value4 == -1 || value4 == -2) {
                                                      flag = true;
                                                      break;
                                                   }

                                                   if (value4 == 2) {
                                                      if (buildJob.lastDeferredSupportBlock == null) {
                                                         buildJob.lastDeferredSupportBlock = lastDeferredSupportBlock;
                                                      }

                                                      buildJob.index++;
                                                   } else {
                                                      lastDeferredSupportBlock.done = true;
                                                      dirty = true;
                                                      if (value4 == 0) {
                                                         buildJob.skippedCount++;
                                                      }

                                                      buildJob.remainingCount--;
                                                      this.recordCompletion(buildJob, lastDeferredSupportBlock);
                                                      buildJob.madeProgressThisPass = true;
                                                      buildJob.index++;
                                                      if (value4 == 1) {
                                                         index--;
                                                      }
                                                   }
                                                } else {
                                                   buildJob.index++;
                                                }
                                             }
                                          } else {
                                             int value4 = Math.max(1, ModConfig.normalBuildRadius);
                                             double amount = (double)value4 * value4;
                                             int value5 = (int)Math.floor(player.posX) >> 4;
                                             int value6 = (int)Math.floor(player.posZ) >> 4;
                                             int value7 = (value4 >> 4) + 1;
                                             boolean flag2 = false;
                                             ServerAutoBuilder.BuildBlock buildBlock = null;
                                             int value8 = value7 * 2 + 1;
                                             int value9 = value8 * value8;
                                             int value10 = Math.floorMod(buildJob.chunkCursor++, value9);

                                             label275:
                                             for (int j = 0; j < value9 && index2 > 0 && System.nanoTime() < value2; j++) {
                                                int value11 = (value10 + j) % value9;
                                                int value12 = value5 - value7 + value11 / value8;
                                                int value13 = value6 - value7 + value11 % value8;
                                                long value14 = chunkKey(value12, value13);
                                                List list2 = buildJob.chunkBuckets.get(value14);
                                                if (list2 != null) {
                                                   int index3 = 0;
                                                   int index4 = list2.isEmpty() ? -1 : Math.floorMod(buildJob.bucketCursor, list2.size());

                                                   while (!list2.isEmpty() && index3 < list2.size() && index2-- > 0 && System.nanoTime() < value2) {
                                                      index4 = Math.floorMod(index4, list2.size());
                                                      buildJob.bucketCursor++;
                                                      ServerAutoBuilder.BuildBlock buildBlock2 = (ServerAutoBuilder.BuildBlock)list2.get(index4);
                                                      if (buildBlock2.done) {
                                                         list2.remove(index4);
                                                      } else {
                                                         double amount2 = buildBlock2.x + 0.5 - player.posX;
                                                         double amount3 = buildBlock2.y + 0.5 - player.posY;
                                                         double amount4 = buildBlock2.z + 0.5 - player.posZ;
                                                         if (amount2 * amount2 + amount3 * amount3 + amount4 * amount4 > amount) {
                                                            index4++;
                                                            index3++;
                                                         } else {
                                                            int value15 = this.safeProcessBlock(world, player, buildJob, buildBlock2);
                                                            if (value15 == -1 || value15 == -2) {
                                                               flag = true;
                                                               break label275;
                                                            }

                                                            if (value15 == 2) {
                                                               if (buildBlock == null) {
                                                                  buildBlock = buildBlock2;
                                                               }

                                                               index4++;
                                                               index3++;
                                                            } else {
                                                               flag2 = true;
                                                               buildBlock2.done = true;
                                                               dirty = true;
                                                               if (value15 == 0) {
                                                                  buildJob.skippedCount++;
                                                               }

                                                               buildJob.remainingCount--;
                                                               this.recordCompletion(buildJob, buildBlock2);
                                                               list2.remove(index4);
                                                               if (value15 == 1) {
                                                                  if (--index <= 0) {
                                                                     break label275;
                                                                  }
                                                               }
                                                            }
                                                         }
                                                      }
                                                   }

                                                   if (list2.isEmpty()) {
                                                      buildJob.chunkBuckets.remove(value14);
                                                   }
                                                }
                                             }

                                             if (!flag && !flag2 && buildBlock != null && index2 > 0 && System.nanoTime() < value2) {
                                                this.stopForMissingSupport(player, buildJob, buildBlock);
                                                flag = true;
                                             } else if (!flag && buildJob.remainingCount > 0 && !flag2 && index2 > 0 && System.nanoTime() < value2) {
                                                long lastWaitNotifyMs = System.currentTimeMillis();
                                                if (lastWaitNotifyMs - buildJob.lastWaitNotifyMs > 10000L) {
                                                   buildJob.lastWaitNotifyMs = lastWaitNotifyMs;
                                                   buildJob.waitReason = "Поза радіусом";
                                                   player.addChatMessage(
                                                      new ChatComponentText(
                                                         "§e[ANS AutoBuilder]§f Поблизу (в радіусі §e"
                                                            + value4
                                                            + "§f бл.) немає блоків для побудови. Підійдіть ближче до схеми!"
                                                      )
                                                   );
                                                }
                                             }
                                          }

                                          if (!flag && buildJob.remainingCount <= 0) {
                                             String text = "Будівництво «"
                                                + buildJob.projectName
                                                + "» завершено! ("
                                                + buildJob.placedCount
                                                + " встановлено, "
                                                + buildJob.skippedCount
                                                + " пропущено)";
                                             if (player != null) {
                                                player.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f " + text));
                                             }

                                             dirty = true;
                                             journal(buildJob, BuildJournal.DONE);
                                             for (int[] at : buildJob.controllers) {
                                                LAUNCH_CHECKS.add(new LaunchTask(uuid, buildJob.dimensionId, at));
                                             }
                                             ACTIVE_JOBS.remove(uuid);
                                             promoteNextQueuedJob(uuid, player);
                                             ServerAutoBuilder.BuildJob buildJob2 = ACTIVE_JOBS.get(uuid);
                                             if (player != null) {
                                                syncProgressToPlayer(player, buildJob2, true, text);
                                                syncTasksToPlayer(player);
                                             }
                                          } else if (ACTIVE_JOBS.containsKey(uuid)) {
                                             long lastProgressSyncMs = System.currentTimeMillis();
                                             if (player != null && lastProgressSyncMs - buildJob.lastProgressSyncMs >= 500L) {
                                                buildJob.lastProgressSyncMs = lastProgressSyncMs;
                                                syncProgressToPlayer(player, buildJob, false, "");
                                             }
                                          }
                                       }
                                    }
                                 }
                              } else {
                                 buildJob.waitReason = "Вимір заборонено";
                              }
                           }
                        } else {
                           buildJob.waitReason = "Очікування гравця/виміру";
                        }
                     }
                  }
               }
            }
         }
      }
   }

   /** Skips door tops and bed heads whose first half is neither standing nor still to be built. */
   private boolean skipOrphanHalves(World world, ServerAutoBuilder.BuildJob buildJob) {
      List<ServerAutoBuilder.BuildBlock> seconds = new ArrayList<>();
      Set<ChunkCoordinates> pending = new HashSet<>();
      for (ServerAutoBuilder.BuildBlock buildBlock : buildJob.queue) {
         if (!buildBlock.done) {
            if (ModTileCompat.isSecondHalf(Block.getBlockById(buildBlock.blockId), buildBlock.meta)) {
               seconds.add(buildBlock);
            } else {
               pending.add(new ChunkCoordinates(buildBlock.x, buildBlock.y, buildBlock.z));
            }
         }
      }

      boolean skipped = false;
      for (ServerAutoBuilder.BuildBlock buildBlock : seconds) {
         Block block = Block.getBlockById(buildBlock.blockId);
         ChunkCoordinates first = ModTileCompat.firstHalf(buildBlock.x, buildBlock.y, buildBlock.z, block, buildBlock.meta);
         if (!pending.contains(first)
            && world.blockExists(first.posX, first.posY, first.posZ)
            && !ModTileCompat.hasFirstHalf(world, buildBlock.x, buildBlock.y, buildBlock.z, block, buildBlock.meta)) {
            buildBlock.done = true;
            buildJob.skippedCount++;
            buildJob.remainingCount--;
            this.recordCompletion(buildJob, buildBlock);
            dirty = true;
            skipped = true;
         }
      }
      return skipped;
   }

   private void stopForMissingSupport(EntityPlayerMP player, ServerAutoBuilder.BuildJob buildJob, ServerAutoBuilder.BuildBlock buildBlock) {
      if (this.skipOrphanHalves(player.worldObj, buildJob)) {
         buildJob.index = 0;
         buildJob.madeProgressThisPass = false;
         buildJob.lastDeferredSupportBlock = null;
         return;
      }

      buildJob.retryAtMs = System.currentTimeMillis() + 3000L;
      if (buildJob.waitReason.isEmpty()) {
         buildJob.waitReason = "Очікування опори/чанку/матеріалу";
      }

      buildJob.index = 0;
      buildJob.madeProgressThisPass = false;
      buildJob.lastDeferredSupportBlock = null;
      if (System.currentTimeMillis() - buildJob.lastWaitNotifyMs >= 10000L) {
         buildJob.lastWaitNotifyMs = System.currentTimeMillis();
         player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Очікування опори, чанку або матеріалу. Повтор автоматично."));
         ChatComponentText chatComponentText = new ChatComponentText(
            "§c§n[Натисніть сюди, щоб підсвітити місце зупинки (" + buildBlock.x + ", " + buildBlock.y + ", " + buildBlock.z + ") червоним]"
         );
         ChatStyle chatStyle = new ChatStyle();
         chatStyle.setChatClickEvent(new ClickEvent(Action.RUN_COMMAND, "/ansab highlight " + buildBlock.x + " " + buildBlock.y + " " + buildBlock.z + " " + buildJob.dimensionId));
         chatStyle.setChatHoverEvent(
            new HoverEvent(
               net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText("§eКлікніть, щоб підсвітити координати червоним миганням у світі")
            )
         );
         chatComponentText.setChatStyle(chatStyle);
         player.addChatMessage(chatComponentText);
         syncProgressToPlayer(player, buildJob, false, "");
         syncTasksToPlayer(player);
      }
   }

   private int safeProcessBlock(WorldServer world, EntityPlayerMP player, ServerAutoBuilder.BuildJob buildJob, ServerAutoBuilder.BuildBlock buildBlock) {
      try {
         return this.processSingleBlock(world, player, buildJob, buildBlock);
      } catch (RuntimeException | LinkageError ex) {
         buildJob.paused = true;
         dirty = true;
         FMLLog.warning("[ANS] Job %s paused at %s,%s,%s: %s", new Object[]{buildJob.taskId, buildBlock.x, buildBlock.y, buildBlock.z, ex.getClass().getSimpleName()});
         player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Помилка модифікованого блока. Завдання на паузі."));
         syncStatusToPlayer(player);
         return -1;
      }
   }

   private int processSingleBlock(WorldServer world, EntityPlayerMP player, ServerAutoBuilder.BuildJob buildJob, ServerAutoBuilder.BuildBlock buildBlock) {
      if (validPosition(buildBlock.x, buildBlock.y, buildBlock.z) && player != null && world.blockExists(buildBlock.x, buildBlock.y, buildBlock.z)) {
         Block block = Block.getBlockById(buildBlock.blockId);
         if (block == null || block == Blocks.air || ModTileCompat.isLiquidBlock(block)) {
            return 0;
         } else if (ModConfig.isBlockBlacklisted(block, buildBlock.meta)) {
            return 0;
         } else if (ModConfig.enableDailyQuotas && getDailyUsed(player.getUniqueID()) >= ModConfig.dailyBlockQuota) {
            player.addChatMessage(
               new ChatComponentText("§c[ANS AutoBuilder]§f Досягнуто денної квоти блоків (§e" + ModConfig.dailyBlockQuota + "§f). Завдання призупинено.")
            );
            buildJob.retryAtMs = System.currentTimeMillis() + 60000L;
            syncProgressToPlayer(player, buildJob, false, "");
            syncTasksToPlayer(player);
            return -2;
         } else {
            Block block2 = world.getBlock(buildBlock.x, buildBlock.y, buildBlock.z);
            int blockMetadata = world.getBlockMetadata(buildBlock.x, buildBlock.y, buildBlock.z);
            // Survival may place a smaller meta than the schematic has; that block is done too, or it is paid for again.
            int placedMeta = player.capabilities.isCreativeMode ? buildBlock.meta : ModTileCompat.survivalMeta(block, buildBlock.meta);
            if (block2 == block && (blockMetadata == buildBlock.meta || blockMetadata == placedMeta) && buildBlock.tileNbt == null) {
               return 0;
            } else if (block2 == Blocks.air || ModConfig.replaceSoftBlocks && block2.isReplaceable(world, buildBlock.x, buildBlock.y, buildBlock.z)) {
               boolean secondHalf = ModTileCompat.isSecondHalf(block, buildBlock.meta);
               if (secondHalf) {
                  if (!ModTileCompat.hasFirstHalf(world, buildBlock.x, buildBlock.y, buildBlock.z, block, buildBlock.meta)) {
                     return 2;
                  }
               } else if (ModTileCompat.isSupportDependent(block)) {
                  boolean flag = false;

                  try {
                     flag = block.canPlaceBlockAt(world, buildBlock.x, buildBlock.y, buildBlock.z);
                  } catch (Throwable ex) {
                     flag = false;
                  }

                  if (!flag) {
                     return 2;
                  }
               }

               if (player != null && !ClaimProtectionHelper.canPlaceAt(world, player, buildBlock.x, buildBlock.y, buildBlock.z, block, buildBlock.meta)) {
                  long lastClaimNotifyMs = System.currentTimeMillis();
                  if (lastClaimNotifyMs - buildJob.lastClaimNotifyMs > 8000L) {
                     buildJob.lastClaimNotifyMs = lastClaimNotifyMs;
                     player.addChatMessage(
                        new ChatComponentText("§c[ANS AutoBuilder]§f Пропущено блок у чужому приваті (" + buildBlock.x + ", " + buildBlock.y + ", " + buildBlock.z + ").")
                     );
                  }

                  return 0;
               } else {
                  boolean flag = player != null && player.capabilities.isCreativeMode;
                  NBTTagCompound tag = buildBlock.tileNbt == null ? null : ModTileCompat.validatedBuildTile(block, buildBlock.tileNbt);
                  // A shape without its data is a broken block, in creative too.
                  if (tag == null && ArchCraft.isShape(block)) {
                     return 0;
                  }
                  if (buildBlock.tileNbt != null && tag == null) {
                     long lastClaimNotifyMs = System.currentTimeMillis();
                     if (lastClaimNotifyMs - buildJob.lastClaimNotifyMs > 8000L) {
                        buildJob.lastClaimNotifyMs = lastClaimNotifyMs;
                        player.addChatMessage(
                           new ChatComponentText(
                              "§e[ANS AutoBuilder] Непідтримуваний NBT блока: ручне встановлення (" + buildBlock.x + ", " + buildBlock.y + ", " + buildBlock.z + ")"
                           )
                        );
                     }

                     if (ModTileCompat.isGregTechMachineBlock(block)
                        || block.getClass().getName().contains("CableBus")
                        || block.getClass().getName().startsWith("codechicken.multipart.")
                        || !block.hasTileEntity(buildBlock.meta)) {
                        return 0;
                     }
                  }

                  int meta = flag ? buildBlock.meta : ModTileCompat.survivalMeta(block, buildBlock.meta);
                  List<ItemStack> list = ModTileCompat.resolveItemStacks(block, meta, tag);
                  if (list.isEmpty() && !flag && !secondHalf) {
                     return 0;
                  } else {
                     ArrayList<ItemStack> list2 = new ArrayList<>(list.size());
                     if (!flag) {
                        long value = System.currentTimeMillis();

                        for (ItemStack stack : list) {
                           int itemDamage = Item.getIdFromItem(stack.getItem()) << 16 ^ stack.getItemDamage();
                           Long value2 = buildJob.unavailableMaterials.get(itemDamage);
                           if (value2 != null && value2 > value) {
                              buildJob.waitReason = "Очікування матеріалу";
                              return 2;
                           }
                        }

                        ItemStack stack = this.firstMissingForBlock(buildJob, player, list);
                        if (stack != null) {
                           int itemDamage = Item.getIdFromItem(stack.getItem()) << 16 ^ stack.getItemDamage();
                           return this.deferMissingMaterial(buildJob, world, player, buildBlock, stack, itemDamage, null, list.size());
                        }

                        for (int i = 0; i < list.size(); i++) {
                           ItemStack stack2 = (ItemStack)list.get(i);
                           int itemDamage = Item.getIdFromItem(stack2.getItem()) << 16 ^ stack2.getItemDamage();
                           boolean flag2 = player != null && this.consumeFromInventory(player.inventory, stack2);
                           String text = null;
                           if (!flag2) {
                              AE2Helper.ExtractResult extractResult = AE2Helper.extractOneFromME(buildJob.hasMeKey, buildJob.meSecurityKey, player, stack2, itemDamage, buildJob.meHandle);
                              flag2 = extractResult.success;
                              text = extractResult.errorReason;
                              if (flag2) {
                                 buildJob.outstandingCrafts.consumed(itemDamage);
                              }
                           }

                           if (!flag2) {
                              for (int j = 0; j < list2.size(); j++) {
                                 ItemStack stack3 = ((ItemStack)list2.get(j)).copy();
                                 player.inventory.addItemStackToInventory(stack3);
                                 if (stack3.stackSize > 0) {
                                    player.entityDropItem(stack3, 0.0F);
                                 }
                              }

                              return this.deferMissingMaterial(buildJob, world, player, buildBlock, stack2, itemDamage, text, list.size());
                           }

                           buildJob.unavailableMaterials.remove(itemDamage);
                           list2.add(stack2);
                        }
                     }

                     boolean flag2 = true;
                     // Set once the world accepted the block: it may then remove itself (TNT, golems), so no refund.
                     boolean placed = false;

                     try {
                        if (tag != null) {
                           placed = world.setBlock(buildBlock.x, buildBlock.y, buildBlock.z, block, meta & 15, 2);
                           flag2 = ModTileCompat.applyValidatedBuildTile(world, buildBlock.x, buildBlock.y, buildBlock.z, block, tag);
                        } else if (!ModTileCompat.isGregTechFrameBlock(block) && !block.hasTileEntity(meta)) {
                           placed = world.setBlock(buildBlock.x, buildBlock.y, buildBlock.z, block, meta & 15, 2);
                        } else {
                           Item item = Item.getItemFromBlock(block);
                           ItemStack stack = !list.isEmpty()
                              ? (ItemStack)list.get(0)
                              : (item != null ? new ItemStack(item, 1, ModTileCompat.isGregTechFrameBlock(block) ? 305 : meta & 15) : null);
                           placed = ModTileCompat.placeItemBlock(world, player, buildBlock.x, buildBlock.y, buildBlock.z, block, meta, stack);
                           if (placed) {
                              ModTileCompat.restoreFacing(world, buildBlock.x, buildBlock.y, buildBlock.z, meta);
                           }
                        }
                        if (flag2 && player != null) {
                           ModTileCompat.assignGregTechOwner(world, buildBlock.x, buildBlock.y, buildBlock.z, block, player);
                        }
                     } catch (RuntimeException | LinkageError ex) {
                        flag2 = false;
                        FMLLog.warning("[ANS] Placement failed: %s", new Object[]{ex.getClass().getSimpleName()});
                     }

                     Block block3 = world.getBlock(buildBlock.x, buildBlock.y, buildBlock.z);
                     if (block3 == block) {
                        if (!flag2) {
                           if (ModConfig.enableDailyQuotas) {
                              addDailyUsed(player.getUniqueID(), 1);
                           }

                           buildJob.paused = true;
                           dirty = true;
                           player.addChatMessage(
                              new ChatComponentText("§c[ANS AutoBuilder] Блок встановлено, але NBT не відновлено. Перевірте блок перед продовженням.")
                           );
                           syncStatusToPlayer(player);
                           return -1;
                        } else {
                           recordPlaced(world, buildJob, buildBlock);
                           if (ModConfig.enableDailyQuotas) {
                              addDailyUsed(player.getUniqueID(), 1);
                           }

                           return 1;
                        }
                     } else if (placed) {
                        recordPlaced(world, buildJob, buildBlock);
                        dirty = true;
                        if (ModConfig.enableDailyQuotas) {
                           addDailyUsed(player.getUniqueID(), 1);
                        }

                        return 1;
                     } else {
                        if (block3 == block2 && world.getBlockMetadata(buildBlock.x, buildBlock.y, buildBlock.z) == blockMetadata) {
                           for (ItemStack stack : list2) {
                              ItemStack stack2 = stack.copy();
                              player.inventory.addItemStackToInventory(stack2);
                              if (stack2.stackSize > 0) {
                                 player.entityDropItem(stack2, 0.0F);
                              }
                           }
                        }

                        buildJob.paused = true;
                        dirty = true;
                        player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Встановлення не вдалося: завдання на паузі. Перевірте блок."));
                        syncStatusToPlayer(player);
                        return -1;
                     }
                  }
               }
            } else {
               return 0;
            }
         }
      } else {
         return 2;
      }
   }

   private static void recordPlaced(World world, ServerAutoBuilder.BuildJob job, ServerAutoBuilder.BuildBlock at) {
      job.placedCount++;
      if (job.box == null) {
         job.box = new int[] {at.x, at.y, at.z, at.x, at.y, at.z};
      }
      int[] b = job.box;
      b[0] = Math.min(b[0], at.x);
      b[1] = Math.min(b[1], at.y);
      b[2] = Math.min(b[2], at.z);
      b[3] = Math.max(b[3], at.x);
      b[4] = Math.max(b[4], at.y);
      b[5] = Math.max(b[5], at.z);
      // Four reports at most, or a factory floods the chat.
      if (job.controllers.size() < 4 && ModTileCompat.isGregTechMachineBlock(Block.getBlockById(at.blockId)) && LaunchCheck.isController(world, at.x, at.y, at.z)) {
         job.controllers.add(new int[] {at.x, at.y, at.z});
      }
   }

   static BuildJournal.Entry journalEntry(ServerAutoBuilder.BuildJob job, int status) {
      BuildJournal.Entry e = new BuildJournal.Entry();
      e.start = job.startedMs;
      e.end = System.currentTimeMillis();
      e.player = job.playerName;
      e.project = job.projectName;
      e.dim = job.dimensionId;
      e.x1 = job.box[0];
      e.y1 = job.box[1];
      e.z1 = job.box[2];
      e.x2 = job.box[3];
      e.y2 = job.box[4];
      e.z2 = job.box[5];
      e.placed = job.placedCount;
      e.total = job.totalCount;
      e.status = status;
      return e;
   }

   private static void journal(ServerAutoBuilder.BuildJob job, int status) {
      // Nothing placed, nothing to look for later.
      if (job.box != null) {
         BuildJournal.add(journalEntry(job, status));
      }
   }

   private static final class LaunchTask {
      final UUID player;
      final int dim;
      final int[] at;
      int ticks = 40;

      LaunchTask(UUID player, int dim, int[] at) {
         this.player = player;
         this.dim = dim;
         this.at = at;
      }
   }

   private void runLaunchChecks(MinecraftServer server) {
      for (Iterator<LaunchTask> it = LAUNCH_CHECKS.iterator(); it.hasNext(); ) {
         LaunchTask task = it.next();
         if (--task.ticks <= 0) {
            it.remove();
            EntityPlayerMP player = this.findPlayer(server, task.player);
            if (player != null && player.dimension == task.dim) {
               sendLaunchReport(player, task.at[0], task.at[1], task.at[2]);
            }
         }
      }
   }

   /** Tells the player what the multiblock at the position still needs, with a link that checks again. */
   public static void sendLaunchReport(EntityPlayerMP player, int x, int y, int z) {
      World world = player.worldObj;
      List<String> lines = null;
      if (world.blockExists(x, y, z) && ModTileCompat.isGregTechMachineBlock(world.getBlock(x, y, z))) {
         try {
            lines = LaunchCheck.report(world, x, y, z);
         } catch (RuntimeException | LinkageError ex) {
            FMLLog.warning("[ANS] Launch check failed at %s %s %s: %s", x, y, z, ex);
            player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Цей мультиблок не дає себе перевірити. Дивіться його меню."));
            return;
         }
      }
      if (lines == null) {
         player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Тут немає контролера мультиблока."));
         return;
      }
      for (String line : lines) {
         player.addChatMessage(new ChatComponentText(line));
      }
      ChatComponentText again = new ChatComponentText("§b§n[Перевірити ще раз]");
      again.setChatStyle(new ChatStyle().setChatClickEvent(new ClickEvent(Action.RUN_COMMAND, "/ansab check " + x + " " + y + " " + z)));
      player.addChatMessage(again);
   }

   static long demandKey(ServerAutoBuilder.BuildBlock buildBlock) {
      int mID = buildBlock.tileNbt != null && buildBlock.tileNbt.hasKey("mID") ? buildBlock.tileNbt.getInteger("mID") & 65535 : 0;
      return (long)buildBlock.blockId << 32 | (long)(buildBlock.meta & 65535) << 16 | mID;
   }

   private ItemStack firstMissingForBlock(ServerAutoBuilder.BuildJob buildJob, EntityPlayerMP player, List<ItemStack> list) {
      if (list.size() < 2) {
         return null;
      } else {
         ArrayList<ItemStack> list2 = new ArrayList<>();

         for (ItemStack stack : list) {
            if (stack == null || stack.getItem() == null) {
               return stack;
            }

            ItemStack stack2 = null;
            Iterator iterator = list2.iterator();

            while (true) {
               if (iterator.hasNext()) {
                  ItemStack stack3 = (ItemStack)iterator.next();
                  if (!sameItem(stack3, stack)) {
                     continue;
                  }

                  stack2 = stack3;
               }

               if (stack2 == null) {
                  stack2 = stack.copy();
                  stack2.stackSize = 0;
                  list2.add(stack2);
               }

               stack2.stackSize++;
               break;
            }
         }

         for (ItemStack stack : list2) {
            int value = 0;

            for (ItemStack stack2 : player.inventory.mainInventory) {
               if (stack2 != null && sameItem(stack, stack2)) {
                  value += stack2.stackSize;
               }
            }

            int value2 = Math.max(0, stack.stackSize - value);
            int itemDamage = Item.getIdFromItem(stack.getItem()) << 16 ^ stack.getItemDamage();
            if (value2 > 0 && AE2Helper.simulateExtract(buildJob.hasMeKey, buildJob.meSecurityKey, player, stack, itemDamage, value2, buildJob.meHandle) < value2) {
               return stack;
            }
         }

         return null;
      }
   }

   static boolean sameItem(ItemStack stack, ItemStack stack2) {
      return stack != null
         && stack2 != null
         && stack.getItem() == stack2.getItem()
         && stack.getItemDamage() == stack2.getItemDamage()
         && ItemStack.areItemStackTagsEqual(stack, stack2);
   }

   private int deferMissingMaterial(
      ServerAutoBuilder.BuildJob buildJob,
      WorldServer world,
      EntityPlayerMP player,
      ServerAutoBuilder.BuildBlock buildBlock,
      ItemStack stack,
      int craftWaitItemKey,
      String text,
      int value
   ) {
      Integer value2 = buildJob.remainingByType.get(demandKey(buildBlock));
      int value3 = value > 1 ? 1 : Math.max(1, value2 == null ? 1 : value2);
      long crafting = text == null && buildJob.activeCraftLink == null
         ? AE2Helper.craftingAmount(buildJob.hasMeKey, buildJob.meSecurityKey, stack, craftWaitItemKey, buildJob.meHandle) : 0L;
      if (text == null
         && buildJob.activeCraftLink == null
         && crafting < value3
         && !buildJob.outstandingCrafts.pending(craftWaitItemKey, System.currentTimeMillis())
         && AE2Helper.canAccess(buildJob.hasMeKey, buildJob.meSecurityKey, player, buildJob.meHandle, SecurityPermissions.CRAFT)
         && AE2Helper.isCraftableInME(buildJob.hasMeKey, buildJob.meSecurityKey, stack, craftWaitItemKey, buildJob.meHandle)) {
         int value4 = (int)Math.min(64L, value3 - crafting);
         Future pendingCraftFuture = AE2Helper.beginAutocraftJob(buildJob.hasMeKey, buildJob.meSecurityKey, world, player, stack, craftWaitItemKey, value4, buildJob.meHandle);
         if (pendingCraftFuture != null) {
            buildJob.pendingCraftFuture = pendingCraftFuture;
            buildJob.craftWaitItemKey = craftWaitItemKey;
            buildJob.craftWaitCount = value4;
            buildJob.craftWaitItemName = stack.getDisplayName();
            buildJob.craftWaitStartedMs = System.currentTimeMillis();
            player.addChatMessage(new ChatComponentText("§b[ANS AutoBuilder] §fАвтокрафт AE2: " + stack.getDisplayName() + " x" + value4));
            syncProgressToPlayer(player, buildJob, false, "");
            return -2;
         }
      }

      if (buildJob.unavailableMaterials.size() >= 4096) {
         buildJob.unavailableMaterials.clear();
      }

      buildJob.unavailableMaterials.put(craftWaitItemKey, System.currentTimeMillis() + 3000L);
      buildJob.waitReason = "Очікування матеріалу";
      if (System.currentTimeMillis() - buildJob.lastWaitNotifyMs >= 10000L) {
         buildJob.lastWaitNotifyMs = System.currentTimeMillis();
         if (text != null) {
            player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] " + text));
         }

         player.addChatMessage(
            new ChatComponentText(
               "§e[ANS AutoBuilder] §fОчікування " + stack.getDisplayName() + " (залишилось " + value3 + "). Інші доступні блоки продовжують будуватись."
            )
         );
         syncProgressToPlayer(player, buildJob, false, "");
      }

      return 2;
   }

   private boolean consumeFromInventory(InventoryPlayer inventoryPlayer, ItemStack stack) {
      Item item = stack.getItem();
      int itemDamage = stack.getItemDamage();

      for (int i = 0; i < inventoryPlayer.mainInventory.length; i++) {
         ItemStack stack2 = inventoryPlayer.mainInventory[i];
         if (stack2 != null && stack2.getItem() == item && stack2.getItemDamage() == itemDamage && ItemStack.areItemStackTagsEqual(stack2, stack)) {
            inventoryPlayer.decrStackSize(i, 1);
            inventoryPlayer.markDirty();
            return true;
         }
      }

      return false;
   }

   private EntityPlayerMP findPlayer(MinecraftServer server, UUID uuid) {
      List list = server.getConfigurationManager().playerEntityList;

      for (int i = 0; i < list.size(); i++) {
         EntityPlayerMP player = (EntityPlayerMP)list.get(i);
         if (player.getUniqueID().equals(uuid)) {
            return player;
         }
      }

      return null;
   }

   private static boolean isScheduleWindowOpen(WorldServer world, ServerAutoBuilder.BuildJob buildJob) {
      if (ModConfig.schedulerForceNightOnly || buildJob.scheduleMode == 1) {
         long worldTime = world.getWorldTime() % 24000L;
         return worldTime >= 13000L && worldTime <= 23000L;
      } else if (buildJob.scheduleMode == 2) {
         int value = Calendar.getInstance().get(11);
         int value2 = ModConfig.schedulerStartHour;
         int value3 = ModConfig.schedulerEndHour;
         return isHourWindowOpen(value, value2, value3);
      } else {
         return true;
      }
   }

   static boolean isHourWindowOpen(int value, int value2, int value3) {
      if (value >= 0 && value <= 23 && value2 >= 0 && value2 <= 23 && value3 >= 0 && value3 <= 24) {
         return value2 <= value3 ? value >= value2 && value < value3 : value >= value2 || value < value3;
      } else {
         return false;
      }
   }

   static boolean validPosition(int value, int value2, int value3) {
      return value >= -30000000 && value < 30000000 && value3 >= -30000000 && value3 < 30000000 && value2 >= 0 && value2 < 256;
   }

   static long positionKey(int value, int value2, int value3) {
      return (long)(value & 67108863) << 34 | (long)(value3 & 67108863) << 8 | value2 & 0xFF;
   }

   static long tickBudgetNs(long value) {
      return Math.max(1000000L, Math.min(6000000L, 45000000L - value));
   }

   private static void saveTasksToDisk() {
      if (persistenceFile != null) {
         try {
            NBTTagCompound tag = new NBTTagCompound();
            NBTTagList list = new NBTTagList();

            for (ServerAutoBuilder.BuildJob buildJob : ACTIVE_JOBS.values()) {
               list.appendTag(writeJobNbt(buildJob, false));
            }

            for (List<ServerAutoBuilder.BuildJob> list2 : QUEUED_JOBS.values()) {
               for (ServerAutoBuilder.BuildJob buildJob : list2) {
                  list.appendTag(writeJobNbt(buildJob, true));
               }
            }

            tag.setTag("Jobs", list);
            tag.setBoolean("EmergencyLocked", emergencyLocked);
            tag.setString("QuotaDay", currentQuotaDay);
            NBTTagCompound tag2 = new NBTTagCompound();

            for (Entry entry : DAILY_QUOTA_USED.entrySet()) {
               tag2.setInteger(((UUID)entry.getKey()).toString(), (Integer)entry.getValue());
            }

            tag.setTag("Quota", tag2);
            File file = new File(persistenceFile.getPath() + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);

            try {
               CompressedStreamTools.writeCompressed(tag, fileOutputStream);
            } finally {
               fileOutputStream.close();
            }

            try {
               Files.move(file.toPath(), persistenceFile.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
               Files.move(file.toPath(), persistenceFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            dirty = false;
         } catch (Throwable ex) {
            FMLLog.warning("[ANS] Task checkpoint failed: %s", new Object[]{ex.toString()});
         }
      }
   }

   private static NBTTagCompound writeJobNbt(ServerAutoBuilder.BuildJob buildJob, boolean flag) {
      NBTTagCompound tag = new NBTTagCompound();
      tag.setString("taskId", buildJob.taskId);
      tag.setString("uuid", buildJob.playerUuid.toString());
      tag.setString("playerName", buildJob.playerName);
      tag.setString("projectName", buildJob.projectName);
      tag.setInteger("dim", buildJob.dimensionId);
      tag.setBoolean("hasMe", buildJob.hasMeKey);
      tag.setLong("meKey", buildJob.meSecurityKey);
      tag.setInteger("order", buildJob.buildOrder.ordinal());
      tag.setInteger("prioId", buildJob.priorityBlockId);
      tag.setInteger("prioMeta", buildJob.priorityMeta);
      tag.setBoolean("deluxe", buildJob.isDeluxe);
      tag.setBoolean("paused", buildJob.paused);
      tag.setBoolean("queued", flag);
      tag.setInteger("schedMode", buildJob.scheduleMode);
      tag.setBoolean("allowOffline", buildJob.allowOffline);
      tag.setInteger("placedCount", buildJob.placedCount);
      tag.setInteger("skippedCount", buildJob.skippedCount);
      tag.setInteger("totalCount", buildJob.totalCount);
      tag.setLong("started", buildJob.startedMs);
      if (buildJob.box != null) {
         tag.setIntArray("box", buildJob.box);
      }
      int[] controllers = new int[buildJob.controllers.size() * 3];
      for (int i = 0; i < controllers.length; i++) {
         controllers[i] = buildJob.controllers.get(i / 3)[i % 3];
      }
      tag.setIntArray("controllers", controllers);
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < buildJob.queue.size(); i++) {
         ServerAutoBuilder.BuildBlock buildBlock = buildJob.queue.get(i);
         if (!buildBlock.done) {
            NBTTagCompound tag2 = new NBTTagCompound();
            tag2.setInteger("x", buildBlock.x);
            tag2.setInteger("y", buildBlock.y);
            tag2.setInteger("z", buildBlock.z);
            tag2.setInteger("id", buildBlock.blockId);
            String nameForObject = Block.blockRegistry.getNameForObject(Block.getBlockById(buildBlock.blockId));
            if (nameForObject != null) {
               tag2.setString("blockName", nameForObject.toString());
            }

            tag2.setInteger("m", buildBlock.meta);
            if (buildBlock.tileNbt != null) {
               tag2.setTag("nbt", buildBlock.tileNbt);
            }

            list.appendTag(tag2);
         }
      }

      tag.setTag("Blocks", list);
      return tag;
   }

   private static void backupTasksFile() {
      // One copy per broken file version, so a later corruption is kept as well.
      File bad = new File(persistenceFile.getPath() + ".bad-" + persistenceFile.lastModified());
      if (!bad.exists()) {
         try {
            Files.copy(persistenceFile.toPath(), bad.toPath());
         } catch (IOException e) {
            FMLLog.warning("[ANS] Cannot back up %s: %s", persistenceFile, e);
         }
      }
   }

   private static void loadTasksFromDisk() {
      if (persistenceFile != null && persistenceFile.exists()) {
         try {
            FileInputStream fileInputStream = new FileInputStream(persistenceFile);

            NBTTagCompound tag;
            try {
               tag = CompressedStreamTools.readCompressed(fileInputStream);
            } finally {
               fileInputStream.close();
            }

            emergencyLocked = tag.getBoolean("EmergencyLocked");
            currentQuotaDay = tag.getString("QuotaDay");
            if (todayStr().equals(currentQuotaDay)) {
               NBTTagCompound compoundTag = tag.getCompoundTag("Quota");

               for (Object value : compoundTag.func_150296_c()) {
                  try {
                     DAILY_QUOTA_USED.put(UUID.fromString(value.toString()), Math.max(0, compoundTag.getInteger(value.toString())));
                  } catch (IllegalArgumentException ex) {
                  }
               }
            }

            NBTTagList list = tag.getTagList("Jobs", 10);

            for (int i = 0; i < list.tagCount(); i++) {
               try {
               NBTTagCompound compoundTagAt = list.getCompoundTagAt(i);
               UUID uuid = UUID.fromString(compoundTagAt.getString("uuid"));
               NBTTagList tagList = compoundTagAt.getTagList("Blocks", 10);
               ArrayList list2 = new ArrayList(tagList.tagCount());

               for (int j = 0; j < tagList.tagCount(); j++) {
                  NBTTagCompound tag2 = tagList.getCompoundTagAt(j);
                  NBTTagCompound compoundTag = tag2.hasKey("nbt", 10) ? tag2.getCompoundTag("nbt") : null;
                  int x = tag2.getInteger("x");
                  int y = tag2.getInteger("y");
                  int z = tag2.getInteger("z");
                  Block block = tag2.hasKey("blockName")
                     ? (Block)Block.blockRegistry.getObject(tag2.getString("blockName"))
                     : Block.getBlockById(tag2.getInteger("id"));
                  if (block != null && block != Blocks.air && validPosition(x, y, z)) {
                     list2.add(new ServerAutoBuilder.BuildBlock(x, y, z, Block.getIdFromBlock(block), tag2.func_150299_b("m") == 1 ? tag2.getByte("m") & 255 : tag2.getInteger("m"), compoundTag));
                  }
               }

               if (list2.size() < tagList.tagCount()) {
                  FMLLog.warning("[ANS] Saved task #%s lost %s blocks (mod removed?), keeping a backup", i, tagList.tagCount() - list2.size());
                  backupTasksFile();
               }

               if (!list2.isEmpty()) {
                  ServerAutoBuilder.BuildJob buildJob = new ServerAutoBuilder.BuildJob(
                     compoundTagAt.getString("taskId"),
                     uuid,
                     compoundTagAt.getString("playerName"),
                     compoundTagAt.getString("projectName"),
                     compoundTagAt.getInteger("dim"),
                     compoundTagAt.getBoolean("hasMe"),
                     compoundTagAt.getLong("meKey"),
                     BuildOrder.fromOrdinal(compoundTagAt.getInteger("order")),
                     compoundTagAt.getInteger("prioId"),
                     compoundTagAt.getInteger("prioMeta"),
                     list2,
                     compoundTagAt.getBoolean("deluxe")
                  );
                  buildJob.paused = emergencyLocked || compoundTagAt.getBoolean("paused");
                  buildJob.scheduleMode = compoundTagAt.getInteger("schedMode");
                  buildJob.allowOffline = compoundTagAt.getBoolean("allowOffline");
                  buildJob.placedCount = compoundTagAt.getInteger("placedCount");
                  buildJob.skippedCount = compoundTagAt.getInteger("skippedCount");
                  buildJob.totalCount = buildJob.placedCount + buildJob.skippedCount + list2.size();
                  if (compoundTagAt.hasKey("started")) {
                     buildJob.startedMs = compoundTagAt.getLong("started");
                  }
                  int[] box = compoundTagAt.getIntArray("box");
                  buildJob.box = box.length == 6 ? box : null;
                  int[] controllers = compoundTagAt.getIntArray("controllers");
                  for (int j = 0; j + 2 < controllers.length; j += 3) {
                     buildJob.controllers.add(new int[] {controllers[j], controllers[j + 1], controllers[j + 2]});
                  }
                  if (!compoundTagAt.getBoolean("queued") && !ACTIVE_JOBS.containsKey(uuid)) {
                     ACTIVE_JOBS.put(uuid, buildJob);
                  } else {
                     List<ServerAutoBuilder.BuildJob> list3 = QUEUED_JOBS.get(uuid);
                     if (list3 == null) {
                        list3 = new ArrayList();
                        QUEUED_JOBS.put(uuid, list3);
                     }

                     list3.add(buildJob);
                  }
               }
               } catch (RuntimeException | LinkageError e) {
                  FMLLog.warning("[ANS] Saved task #%s skipped: %s", i, e);
                  backupTasksFile();
               }
            }
         } catch (Throwable ex) {
            FMLLog.warning("[ANS] Cannot read saved tasks: %s", ex);
            backupTasksFile();
         }
      }
   }

   public static class BuildBlock {
      public final int x;
      public final int y;
      public final int z;
      public final int blockId;
      public final int meta;
      public final NBTTagCompound tileNbt;
      public boolean done = false;

      public BuildBlock(int value, int value2, int value3, int value4, int value5) {
         this(value, value2, value3, value4, value5, null);
      }

      public BuildBlock(int x, int y, int z, int blockId, int meta, NBTTagCompound tileNbt) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.blockId = blockId;
         this.meta = meta;
         this.tileNbt = tileNbt;
      }
   }

   public static class BuildJob {
      public final String taskId;
      public final UUID playerUuid;
      public String playerName;
      public String projectName;
      public final int dimensionId;
      public final boolean hasMeKey;
      public final long meSecurityKey;
      public final BuildOrder buildOrder;
      public final int priorityBlockId;
      public final int priorityMeta;
      public final List<ServerAutoBuilder.BuildBlock> queue;
      public final Map<Long, List<ServerAutoBuilder.BuildBlock>> chunkBuckets = new HashMap<>();
      public final AE2Helper.CachedMEHandle meHandle;
      public int index = 0;
      public int totalCount;
      public int remainingCount;
      public int placedCount = 0;
      /** Lowest and highest corner of the blocks placed so far; null before the first one. */
      int[] box;
      final List<int[]> controllers = new ArrayList<>();
      public long retryAtMs = 0L;
      public int skippedCount = 0;
      public int bucketCursor = 0;
      public int chunkCursor = 0;
      public String waitReason = "";
      public long rateSampleMs = 0L;
      public int rateSampleDone;
      public long lastCompletionMs;
      public double smoothedRate;
      public final Map<Integer, Long> unavailableMaterials = new HashMap<>();
      public final Map<Long, Integer> remainingByType = new HashMap<>();
      public boolean isDeluxe;
      public boolean paused = false;
      long tickNs;
      double loadNs;
      public int scheduleMode = 0;
      public boolean allowOffline = false;
      public long lastClaimNotifyMs = 0L;
      public long startedMs;
      public long lastWaitNotifyMs = 0L;
      public long lastProgressSyncMs = 0L;
      public boolean madeProgressThisPass = false;
      public ServerAutoBuilder.BuildBlock lastDeferredSupportBlock = null;
      public Future<ICraftingJob> pendingCraftFuture = null;
      public ICraftingLink activeCraftLink = null;
      public int craftWaitItemKey = 0;
      public int craftWaitCount = 0;
      final OutstandingCrafts outstandingCrafts = new OutstandingCrafts();
      public String craftWaitItemName = "";
      public long craftWaitStartedMs = 0L;

      public BuildJob(
         String text,
         UUID playerUuid,
         String text2,
         String text3,
         int dimensionId,
         boolean hasMeKey,
         long meSecurityKey,
         BuildOrder buildOrder,
         int priorityBlockId,
         int priorityMeta,
         List<ServerAutoBuilder.BuildBlock> queue,
         boolean isDeluxe
      ) {
         this.taskId = text != null && !text.isEmpty() ? text : UUID.randomUUID().toString().substring(0, 8);
         this.playerUuid = playerUuid;
         this.playerName = text2 != null ? text2 : "Player";
         this.projectName = text3 != null && !text3.isEmpty() ? text3 : "Проєкт";
         this.dimensionId = dimensionId;
         this.hasMeKey = hasMeKey;
         this.meSecurityKey = meSecurityKey;
         this.buildOrder = buildOrder != null ? buildOrder : BuildOrder.SUPPORTS_FIRST;
         this.priorityBlockId = priorityBlockId;
         this.priorityMeta = priorityMeta;
         this.queue = queue;
         this.totalCount = queue.size();
         this.remainingCount = ServerAutoBuilder.countUndone(queue);
         this.isDeluxe = isDeluxe;
         this.startedMs = System.currentTimeMillis();
         this.meHandle = new AE2Helper.CachedMEHandle(meSecurityKey);

         for (ServerAutoBuilder.BuildBlock buildBlock : queue) {
            if (!buildBlock.done) {
               long value = ServerAutoBuilder.demandKey(buildBlock);
               Integer value2 = this.remainingByType.get(value);
               this.remainingByType.put(value, value2 == null ? 1 : value2 + 1);
            }
         }

         this.rebuildChunkBuckets();
      }

      public void rebuildChunkBuckets() {
         this.chunkBuckets.clear();

         for (int i = 0; i < this.queue.size(); i++) {
            ServerAutoBuilder.BuildBlock buildBlock = this.queue.get(i);
            if (!buildBlock.done) {
               long value = ServerAutoBuilder.chunkKey(buildBlock.x >> 4, buildBlock.z >> 4);
               List<ServerAutoBuilder.BuildBlock> list = this.chunkBuckets.get(value);
               if (list == null) {
                  list = new ArrayList(16);
                  this.chunkBuckets.put(value, list);
               }

               list.add(buildBlock);
            }
         }
      }
   }
}
