package com.ans.autobuilder.builder;

import appeng.api.config.SecurityPermissions;
import appeng.api.networking.crafting.ICraftingJob;
import appeng.api.networking.crafting.ICraftingLink;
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
import com.ans.autobuilder.server.LiveCollaboration;
import com.ans.autobuilder.server.PublicSchematicManager;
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
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class ServerAutoBuilder {
   public static final String NBT_BOUND_KEY = "ansAutoBuilderMeKey";
   private static final Map<UUID, ServerAutoBuilder.BuildJob> ACTIVE_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, List<ServerAutoBuilder.BuildJob>> QUEUED_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, List<ServerAutoBuilder.BuildBlock>> STAGING_BUFFERS = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> DAILY_QUOTA_USED = new ConcurrentHashMap<>();
   private static volatile String currentQuotaDay = "";
   private static volatile boolean serverStopping = false;
   private static File persistenceFile = null;
   private int tickCounter = 0;
   private long tickStartNs;
   private int jobCursor;
   private static boolean dirty = true;
   private static boolean emergencyLocked = false;
   private static final ArrayBlockingQueue<Runnable> requests = new ArrayBlockingQueue<>(8192);
   /** Above the ~420 chunks of the largest default upload, far below the shared queue. */
   private static final int MAX_PENDING_PER_PLAYER = 1024;
   private static final ConcurrentHashMap<UUID, AtomicInteger> PENDING = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> STAGING_NEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_MATERIALS_MS = new ConcurrentHashMap<>();
   private static final ThreadLocal<SimpleDateFormat> DAY_FMT = new ThreadLocal<SimpleDateFormat>() {
      protected SimpleDateFormat initialValue() {
         return new SimpleDateFormat("yyyy-MM-dd");
      }
   };

   private static int countUndone(List<ServerAutoBuilder.BuildBlock> var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (!((ServerAutoBuilder.BuildBlock)var0.get(var2)).done) {
            var1++;
         }
      }

      return var1;
   }

   private static long chunkKey(int var0, int var1) {
      return (long)var0 << 32 | var1 & 4294967295L;
   }

   public static void submit(EntityPlayerMP var0, Runnable var1) {
      if (var0 != null && !serverStopping) {
         AtomicInteger pending = PENDING.computeIfAbsent(var0.getUniqueID(), k -> new AtomicInteger());
         if (pending.incrementAndGet() > MAX_PENDING_PER_PLAYER) {
            pending.decrementAndGet();
            return;
         }

         boolean queued = requests.offer(() -> {
            pending.decrementAndGet();
            MinecraftServer var2 = MinecraftServer.getServer();
            if (var2 != null && var2.getConfigurationManager().playerEntityList.contains(var0)) {
               var1.run();
            }
         });
         if (!queued) {
            pending.decrementAndGet();
         }
      }
   }

   private static boolean verifiedCard(EntityPlayerMP var0, long var1) {
      for (ItemStack var6 : var0.inventory.mainInventory) {
         if (var6 != null && var6.getItem() instanceof ItemMECard && ItemMECard.isLinked(var6) && ItemMECard.getParsedKey(var6) == var1) {
            return true;
         }
      }

      return false;
   }

   public static void onServerStarting(MinecraftServer var0) {
      serverStopping = false;
      ACTIVE_JOBS.clear();
      QUEUED_JOBS.clear();
      STAGING_BUFFERS.clear();
      requests.clear();
      PENDING.clear();
      STAGING_NEXT.clear();
      LAST_MATERIALS_MS.clear();
      PublicSchematicManager.resetTransfers();
      LiveCollaboration.reset();
      DAILY_QUOTA_USED.clear();
      currentQuotaDay = "";
      emergencyLocked = false;
      persistenceFile = null;
      dirty = true;
      if (var0 != null) {
         try {
            File var1 = var0.getEntityWorld().getSaveHandler().getWorldDirectory();
            File var2 = new File(var1, "ansautobuilder");
            if (!var2.exists()) {
               var2.mkdirs();
            }

            persistenceFile = new File(var2, "tasks.dat");
            loadTasksFromDisk();
         } catch (Throwable var3) {
         }
      }
   }

   public static void onServerStopping() {
      serverStopping = true;
      PublicSchematicManager.resetTransfers();
      LiveCollaboration.reset();
      requests.clear();
      STAGING_BUFFERS.clear();
      saveTasksToDisk();
      ACTIVE_JOBS.clear();
      QUEUED_JOBS.clear();
      PENDING.clear();
      STAGING_NEXT.clear();
      LAST_MATERIALS_MS.clear();
   }

   private static String todayStr() {
      return DAY_FMT.get().format(new Date());
   }

   private static int getDailyUsed(UUID var0) {
      String var1 = todayStr();
      if (!var1.equals(currentQuotaDay)) {
         DAILY_QUOTA_USED.clear();
         currentQuotaDay = var1;
      }

      Integer var2 = DAILY_QUOTA_USED.get(var0);
      return var2 != null ? var2 : 0;
   }

   private static void addDailyUsed(UUID var0, int var1) {
      String var2 = todayStr();
      if (!var2.equals(currentQuotaDay)) {
         DAILY_QUOTA_USED.clear();
         currentQuotaDay = var2;
      }

      Integer var3 = DAILY_QUOTA_USED.get(var0);
      DAILY_QUOTA_USED.put(var0, (var3 != null ? var3 : 0) + var1);
      dirty = true;
   }

   public static void setPersistedMeKey(EntityPlayerMP var0, long var1) {
      NBTTagCompound var3 = var0.getEntityData();
      NBTTagCompound var4 = var3.getCompoundTag("PlayerPersisted");
      var4.setLong("ansAutoBuilderMeKey", var1);
      var3.setTag("PlayerPersisted", var4);
   }

   public static boolean hasPersistedMeKey(EntityPlayerMP var0) {
      NBTTagCompound var1 = var0.getEntityData();
      if (var1.hasKey("PlayerPersisted")) {
         NBTTagCompound var2 = var1.getCompoundTag("PlayerPersisted");
         return var2.hasKey("ansAutoBuilderMeKey");
      } else {
         return false;
      }
   }

   public static long getPersistedMeKey(EntityPlayerMP var0) {
      return var0.getEntityData().getCompoundTag("PlayerPersisted").getLong("ansAutoBuilderMeKey");
   }

   public static void syncStatusToPlayer(EntityPlayerMP var0) {
      if (var0 != null) {
         boolean var1 = hasPersistedMeKey(var0);
         long var2 = var1 ? getPersistedMeKey(var0) : 0L;
         boolean var4 = DeluxeHelper.hasDeluxe(var0);
         ServerAutoBuilder.BuildJob var5 = ACTIVE_JOBS.get(var0.getUniqueID());
         if (var5 != null) {
            var5.isDeluxe = var4;
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncBoundKey(var1, var2, var4, ModConfig.normalBuildRadius), var0);
         syncTasksToPlayer(var0);
         syncProgressToPlayer(var0, var5, false, "");
      }
   }

   public static void syncTasksToPlayer(EntityPlayerMP var0) {
      if (var0 != null) {
         UUID var1 = var0.getUniqueID();
         ArrayList var2 = new ArrayList();
         ServerAutoBuilder.BuildJob var3 = ACTIVE_JOBS.get(var1);
         if (var3 != null) {
            var2.add(
               new ClientStatusCache.TaskInfo(
                  var3.taskId, var3.projectName, var3.totalCount - var3.remainingCount, var3.totalCount, var3.paused ? 1 : 0, var3.buildOrder.ordinal()
               )
            );
         }

         List var4 = QUEUED_JOBS.get(var1);
         if (var4 != null) {
            for (int var5 = 0; var5 < var4.size(); var5++) {
               ServerAutoBuilder.BuildJob var6 = (ServerAutoBuilder.BuildJob)var4.get(var5);
               var2.add(new ClientStatusCache.TaskInfo(var6.taskId, var6.projectName, var6.placedCount, var6.totalCount, 2, var6.buildOrder.ordinal()));
            }
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncTasks(var2), var0);
      }
   }

   private static void syncProgressToPlayer(EntityPlayerMP var0, ServerAutoBuilder.BuildJob var1, boolean var2, String var3) {
      if (var0 != null) {
         if (var1 == null) {
            PacketHandler.INSTANCE.sendTo(new PacketSyncBuildProgress(false, false, false, "", 0, 0, -1, var2, var3), var0);
         } else {
            int var4 = estimateRemainingSeconds(var1, System.currentTimeMillis());
            boolean var5 = var1.pendingCraftFuture != null || var1.activeCraftLink != null;
            PacketHandler.INSTANCE
               .sendTo(
                  new PacketSyncBuildProgress(
                     true, var1.paused, var5, var1.projectName, var1.totalCount - var1.remainingCount, var1.totalCount, var4, var2, var3
                  ),
                  var0
               );
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLogin(PlayerLoggedInEvent var1) {
      if (var1.player instanceof EntityPlayerMP) {
         EntityPlayerMP var2 = (EntityPlayerMP)var1.player;
         syncStatusToPlayer(var2);
         ServerAutoBuilder.BuildJob var3 = ACTIVE_JOBS.get(var2.getUniqueID());
         if (var3 != null && !var3.paused) {
            var2.addChatMessage(
               new ChatComponentText(
                  "§a[ANS AutoBuilder]§f Продовжено збережений проєкт «§e" + var3.projectName + "§f» (залишилось §6" + var3.remainingCount + "§f бл.)."
               )
            );
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLogout(PlayerLoggedOutEvent var1) {
      if (var1.player != null) {
         UUID var2 = var1.player.getUniqueID();
         STAGING_BUFFERS.remove(var2);
         PublicSchematicManager.forget(var2);
         LiveCollaboration.forget(var2);
         dirty = true;
      }
   }

   @SubscribeEvent
   public void onPlayerDeath(LivingDeathEvent var1) {
      if (var1.entityLiving instanceof EntityPlayerMP) {
         EntityPlayerMP var2 = (EntityPlayerMP)var1.entityLiving;
         UUID var3 = var2.getUniqueID();
         ServerAutoBuilder.BuildJob var4 = ACTIVE_JOBS.get(var3);
         if (var4 != null && !var4.paused) {
            var4.retryAtMs = System.currentTimeMillis() + 5000L;
            dirty = true;
            var2.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Завдання «§e" + var4.projectName + "§f» очікує повернення гравця."));
            syncProgressToPlayer(var2, var4, false, "");
            syncTasksToPlayer(var2);
         }
      }
   }

   @SubscribeEvent
   public void onDimensionChange(PlayerChangedDimensionEvent var1) {
      if (var1.player instanceof EntityPlayerMP) {
         EntityPlayerMP var2 = (EntityPlayerMP)var1.player;
         UUID var3 = var2.getUniqueID();
         ServerAutoBuilder.BuildJob var4 = ACTIVE_JOBS.get(var3);
         if (var4 != null && !var4.paused) {
            var4.retryAtMs = System.currentTimeMillis() + 5000L;
            dirty = true;
            var2.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Завдання «§e" + var4.projectName + "§f» очікує повернення у вимір."));
            syncProgressToPlayer(var2, var4, false, "");
            syncTasksToPlayer(var2);
         }
      }
   }

   public static void receiveChunk(
      EntityPlayerMP var0,
      boolean var1,
      long var2,
      boolean var4,
      boolean var5,
      BuildOrder var6,
      int var7,
      int var8,
      String var9,
      boolean var10,
      int var11,
      boolean var12,
      List<ServerAutoBuilder.BuildBlock> var13,
      int seq
   ) {
      if (var0 != null && !emergencyLocked) {
         UUID var14 = var0.getUniqueID();
         if (var4) {
            STAGING_BUFFERS.put(var14, new ArrayList<>());
            STAGING_NEXT.put(var14, 0);
         }

         Integer expected = STAGING_NEXT.get(var14);
         if (expected == null || expected != seq) {
            STAGING_BUFFERS.remove(var14);
            if (STAGING_NEXT.remove(var14) != null || var5) {
               var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Проєкт передано не повністю. Спробуйте ще раз."));
            }

            return;
         }

         STAGING_NEXT.put(var14, seq + 1);

         List var15 = STAGING_BUFFERS.get(var14);
         if (var15 != null) {
            int var16 = ModConfig.enablePlayerLimits ? ModConfig.maxBlocksPerTask : 10000000;
            if (var13 != null && var13.size() <= var16 - var15.size()) {
               var15.addAll(var13);
               if (var5) {
                  List var17 = STAGING_BUFFERS.remove(var14);
                  if (var17 != null && !var17.isEmpty()) {
                     var1 = var1 && verifiedCard(var0, var2);
                     boolean var18 = var1 || hasPersistedMeKey(var0);
                     long var19 = var1 ? var2 : (var18 ? getPersistedMeKey(var0) : 0L);
                     startOrQueueJob(var0, var18, var19, var6, var7, var8, var9, var10, var11, var12, var17);
                  }
               }
            } else {
               STAGING_BUFFERS.remove(var14);
               var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Ліміт завдання · " + var16 + " блоків"));
            }
         }
      }
   }

   public static void startOrQueueJob(
      EntityPlayerMP var0,
      boolean var1,
      long var2,
      BuildOrder var4,
      int var5,
      int var6,
      String var7,
      boolean var8,
      int var9,
      boolean var10,
      List<ServerAutoBuilder.BuildBlock> var11
   ) {
      if (var0 != null && var11 != null && !var11.isEmpty()) {
         if (emergencyLocked) {
            var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Серверний аварійний стоп активний."));
         } else {
            var9 = Math.max(0, Math.min(2, var9));
            if (ModConfig.isDimensionBlocked(var0.dimension)) {
               var0.addChatMessage(
                  new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування в цьому вимірі (" + var0.dimension + ") заборонено лімітом конфігу.")
               );
            } else if (var0.dimension != 0 && !ModConfig.allowOtherDimensions) {
               var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування дозволено лише в основному світі (Overworld)."));
            } else if (var0.dimension == 0 && !ModConfig.allowOverworldAnywhere) {
               var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Автобудування в Overworld вимкнено в конфігу."));
            } else if (var11.size() <= 10000000 && (!ModConfig.enablePlayerLimits || var11.size() <= ModConfig.maxBlocksPerTask)) {
               if (ModConfig.enableDailyQuotas && getDailyUsed(var0.getUniqueID()) >= ModConfig.dailyBlockQuota) {
                  var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Денну квоту блоків (§e" + ModConfig.dailyBlockQuota + "§f) вичерпано."));
               } else {
                  ArrayList var12 = new ArrayList(var11.size());
                  int var13 = 0;
                  HashSet var14 = new HashSet();

                  for (int var15 = 0; var15 < var11.size(); var15++) {
                     ServerAutoBuilder.BuildBlock var16 = (ServerAutoBuilder.BuildBlock)var11.get(var15);
                     if (var16 != null
                        && validPosition(var16.x, var16.y, var16.z)
                        && var16.meta >= 0
                        && var16.meta <= 65535
                        && var14.add(positionKey(var16.x, var16.y, var16.z))) {
                        Block var17 = Block.getBlockById(var16.blockId);
                        if (var17 != null && var17 != Blocks.air && !ModTileCompat.isLiquidBlock(var17)) {
                           if (ModConfig.isBlockBlacklisted(var17, var16.meta)) {
                              var13++;
                           } else {
                              var12.add(var16);
                           }
                        }
                     } else {
                        var13++;
                     }
                  }

                  if (var13 > 0) {
                     var0.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Пропущено §c" + var13 + "§f блоків із чорного списку конфігу."));
                  }

                  if (var12.isEmpty()) {
                     var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає дозволених блоків для побудови."));
                  } else {
                     applyBuildOrder(var12, var4, var5, var6, var0.posX, var0.posY, var0.posZ);
                     boolean var20 = DeluxeHelper.hasDeluxe(var0);
                     UUID var21 = var0.getUniqueID();
                     if (var8 && ACTIVE_JOBS.containsKey(var21)) {
                        List<ServerAutoBuilder.BuildJob> var23 = QUEUED_JOBS.get(var21);
                        if (var23 == null) {
                           var23 = new ArrayList();
                           QUEUED_JOBS.put(var21, var23);
                        }

                        if (var23.size() < 100 && (!ModConfig.enablePlayerLimits || var23.size() + 1 < ModConfig.maxQueuedTasksPerPlayer)) {
                           ServerAutoBuilder.BuildJob var24 = new ServerAutoBuilder.BuildJob(
                              null, var21, var0.getCommandSenderName(), var7, var0.dimension, var1, var2, var4, var5, var6, var12, var20
                           );
                           if (var20 && ModConfig.enableScheduler) {
                              var24.scheduleMode = var9;
                              var24.allowOffline = var10 && ModConfig.schedulerAllowOffline;
                           }

                           var23.add(var24);
                           dirty = true;
                           var0.addChatMessage(
                              new ChatComponentText(
                                 "§d[ANS AutoBuilder]§f Проєкт «§e"
                                    + var24.projectName
                                    + "§f» додано в чергу (#"
                                    + var23.size()
                                    + ", "
                                    + var12.size()
                                    + " бл.)."
                              )
                           );
                           syncTasksToPlayer(var0);
                        } else {
                           var0.addChatMessage(
                              new ChatComponentText("§c[ANS AutoBuilder]§f Досягнуто ліміт черги завдань (§e" + ModConfig.maxQueuedTasksPerPlayer + "§f).")
                           );
                        }
                     } else {
                        ServerAutoBuilder.BuildJob var22 = new ServerAutoBuilder.BuildJob(
                           null, var21, var0.getCommandSenderName(), var7, var0.dimension, var1, var2, var4, var5, var6, var12, var20
                        );
                        if (var20 && ModConfig.enableScheduler) {
                           var22.scheduleMode = var9;
                           var22.allowOffline = var10 && ModConfig.schedulerAllowOffline;
                        }

                        ACTIVE_JOBS.put(var21, var22);
                        dirty = true;
                        syncStatusToPlayer(var0);
                        String var18 = var20 ? "§dРежим: Deluxe" : "§eРежим: Звичайний (" + ModConfig.normalBuildRadius + " бл.)";
                        var0.addChatMessage(
                           new ChatComponentText(
                              "§a[ANS AutoBuilder]§f Розпочато «§e"
                                 + var22.projectName
                                 + "§f» ("
                                 + var12.size()
                                 + " бл., порядок: §b"
                                 + var4.displayName
                                 + "§f). "
                                 + var18
                           )
                        );
                     }
                  }
               }
            } else {
               var0.addChatMessage(
                  new ChatComponentText(
                     "§c[ANS AutoBuilder]§f Перевищено ліміт блоків на завдання (§e" + var11.size() + "§f > §c" + ModConfig.maxBlocksPerTask + "§f)."
                  )
               );
            }
         }
      }
   }

   private static void applyBuildOrder(
      List<ServerAutoBuilder.BuildBlock> var0, final BuildOrder var1, final int var2, final int var3, final double var4, final double var6, final double var8
   ) {
      if (var0 != null && var0.size() > 1) {
         Collections.sort(
            var0,
            new Comparator<ServerAutoBuilder.BuildBlock>() {
               public int compare(ServerAutoBuilder.BuildBlock var1x, ServerAutoBuilder.BuildBlock var2x) {
                  if (var1 == BuildOrder.MATERIAL_FIRST) {
                     boolean var3x = var1x.blockId == var2 && (var3 < 0 || var1x.meta == var3);
                     boolean var4x = var2x.blockId == var2 && (var3 < 0 || var2x.meta == var3);
                     if (var3x != var4x) {
                        return var3x ? -1 : 1;
                     }
                  }

                  if (var1 == BuildOrder.SUPPORTS_FIRST || var1 == BuildOrder.MATERIAL_FIRST) {
                     boolean var8x = ModTileCompat.isSupportDependent(Block.getBlockById(var1x.blockId));
                     boolean var10 = ModTileCompat.isSupportDependent(Block.getBlockById(var2x.blockId));
                     if (var8x != var10) {
                        return var8x ? 1 : -1;
                     }
                  }

                  if (var1 == BuildOrder.NEAREST_FIRST) {
                     double var9 = (var1x.x + 0.5 - var4) * (var1x.x + 0.5 - var4)
                        + (var1x.y + 0.5 - var6) * (var1x.y + 0.5 - var6)
                        + (var1x.z + 0.5 - var8) * (var1x.z + 0.5 - var8);
                     double var5 = (var2x.x + 0.5 - var4) * (var2x.x + 0.5 - var4)
                        + (var2x.y + 0.5 - var6) * (var2x.y + 0.5 - var6)
                        + (var2x.z + 0.5 - var8) * (var2x.z + 0.5 - var8);
                     int var7 = Double.compare(var9, var5);
                     if (var7 != 0) {
                        return var7;
                     }
                  }

                  if (var1x.y != var2x.y) {
                     return Integer.compare(var1x.y, var2x.y);
                  } else {
                     return var1x.x != var2x.x ? Integer.compare(var1x.x, var2x.x) : Integer.compare(var1x.z, var2x.z);
                  }
               }
            }
         );
      }
   }

   private static void cancelCraft(ServerAutoBuilder.BuildJob job) {
      if (job.pendingCraftFuture != null) {
         job.pendingCraftFuture.cancel(true);
         job.pendingCraftFuture = null;
      }

      if (job.activeCraftLink != null) {
         job.activeCraftLink.cancel();
         job.activeCraftLink = null;
      }
   }

   public static void stopJob(EntityPlayerMP var0) {
      if (var0 != null) {
         UUID var1 = var0.getUniqueID();
         STAGING_BUFFERS.remove(var1);
         ServerAutoBuilder.BuildJob stopped = ACTIVE_JOBS.remove(var1);
         if (stopped != null) {
            cancelCraft(stopped);
            dirty = true;
            var0.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Автобудування зупинено."));
            promoteNextQueuedJob(var1, var0);
         }

         syncStatusToPlayer(var0);
      }
   }

   private static void promoteNextQueuedJob(UUID var0, EntityPlayerMP var1) {
      List var2 = QUEUED_JOBS.get(var0);
      if (var2 != null && !var2.isEmpty()) {
         ServerAutoBuilder.BuildJob var3 = (ServerAutoBuilder.BuildJob)var2.remove(0);
         if (var2.isEmpty()) {
            QUEUED_JOBS.remove(var0);
         }

         var3.startedMs = System.currentTimeMillis();
         if (emergencyLocked) {
            var3.paused = true;
         }

         ACTIVE_JOBS.put(var0, var3);
         if (var1 != null) {
            var1.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Запуск наступного завдання з черги: «§e" + var3.projectName + "§f»."));
         }
      }
   }

   public static void handleTaskAction(EntityPlayerMP var0, int var1, String var2) {
      if (var0 != null) {
         UUID var3 = var0.getUniqueID();
         if (var1 == 3) {
            syncTasksToPlayer(var0);
         } else {
            ServerAutoBuilder.BuildJob var4 = ACTIVE_JOBS.get(var3);
            boolean var5 = var1 == 4 || var1 == 5;
            if (var4 == null || !var4.taskId.equals(var2) && (!var5 || !"".equals(var2))) {
               List var9 = QUEUED_JOBS.get(var3);
               if (var9 != null) {
                  for (int var7 = 0; var7 < var9.size(); var7++) {
                     if (((ServerAutoBuilder.BuildJob)var9.get(var7)).taskId.equals(var2)) {
                        if (var1 == 1) {
                           dirty = true;
                           ServerAutoBuilder.BuildJob var8 = (ServerAutoBuilder.BuildJob)var9.remove(var7);
                           var0.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Видалено з черги: «" + var8.projectName + "»."));
                           if (var9.isEmpty()) {
                              QUEUED_JOBS.remove(var3);
                           }
                        } else if (var1 == 2 && var7 > 0) {
                           dirty = true;
                           ServerAutoBuilder.BuildJob var10 = (ServerAutoBuilder.BuildJob)var9.get(var7 - 1);
                           var9.set(var7 - 1, (ServerAutoBuilder.BuildJob)var9.get(var7));
                           var9.set(var7, var10);
                        }
                        break;
                     }
                  }
               }

               syncTasksToPlayer(var0);
            } else {
               if (var5 || var1 == 0) {
                  boolean var6 = PacketTaskAction.targetPaused(var1, var4.paused);
                  if (var4.paused == var6) {
                     syncStatusToPlayer(var0);
                     return;
                  }

                  if (!var6 && emergencyLocked) {
                     var0.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Серверний аварійний стоп активний."));
                     syncStatusToPlayer(var0);
                     return;
                  }

                  var4.paused = var6;
                  var4.rateSampleMs = 0L;
                  var4.smoothedRate = 0.0;
                  var4.lastCompletionMs = 0L;
                  dirty = true;
                  if (!var4.paused) {
                     var4.retryAtMs = 0L;
                     var4.unavailableMaterials.clear();
                     var4.waitReason = "";
                     var4.madeProgressThisPass = false;
                     var4.lastDeferredSupportBlock = null;
                  }

                  var0.addChatMessage(
                     new ChatComponentText(
                        var4.paused
                           ? "§e[ANS AutoBuilder]§f Завдання «§f" + var4.projectName + "§e» поставлено на паузу."
                           : "§a[ANS AutoBuilder]§f Завдання «§f" + var4.projectName + "§a» продовжено."
                     )
                  );
               } else if (var1 == 1) {
                  dirty = true;
                  cancelCraft(var4);
                  ACTIVE_JOBS.remove(var3);
                  var0.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Завдання «§f" + var4.projectName + "§e» скасовано."));
                  promoteNextQueuedJob(var3, var0);
               }

               syncStatusToPlayer(var0);
            }
         }
      }
   }

   public static void handleMaterialsStatusRequest(EntityPlayerMP var0, boolean var1, long var2, List<String> var4) {
      if (var0 != null && var4 != null && !var4.isEmpty()) {
         long now = System.currentTimeMillis();
         Long last = LAST_MATERIALS_MS.put(var0.getUniqueID(), now);
         if (last != null && now - last < 200L) {
            return;
         }

         var1 = var1 && verifiedCard(var0, var2);
         boolean var5 = var1 || hasPersistedMeKey(var0);
         long var6 = var1 ? var2 : (var5 ? getPersistedMeKey(var0) : 0L);
         AE2Helper.CachedMEHandle var8 = new AE2Helper.CachedMEHandle(var6);
         int var9 = var4.size();
         long[] var10 = new long[var9];
         boolean[] var11 = new boolean[var9];

         for (int var12 = 0; var12 < var9; var12++) {
            String var13 = (String)var4.get(var12);

            try {
               String[] var14 = var13.split(":");
               int var15 = Integer.parseInt(var14[0]);
               int var16 = var14.length > 1 ? Integer.parseInt(var14[1]) : 0;
               Item var17 = Item.getItemById(var15);
               if (var17 != null) {
                  ItemStack var18 = new ItemStack(var17, 1, var16);
                  int var19 = var15 << 16 ^ var16;
                  if (AE2Helper.canAccess(var5, var6, var0, var8, SecurityPermissions.EXTRACT)) {
                     var10[var12] = AE2Helper.getAvailableInME(var5, var6, var18, var19, var8);
                  }

                  if (AE2Helper.canAccess(var5, var6, var0, var8, SecurityPermissions.CRAFT)) {
                     var11[var12] = AE2Helper.isCraftableInME(var5, var6, var18, var19, var8);
                  }
               }
            } catch (Throwable var20) {
            }
         }

         PacketHandler.INSTANCE.sendTo(new PacketSyncMaterialsStatus(var4, var10, var11), var0);
      }
   }

   public static boolean isEmergencyLocked() {
      return emergencyLocked;
   }

   public static int setEmergencyLocked(boolean var0) {
      emergencyLocked = var0;
      dirty = true;
      int var1 = 0;
      if (var0) {
         for (ServerAutoBuilder.BuildJob var3 : ACTIVE_JOBS.values()) {
            var3.paused = true;
            var3.waitReason = "Аварійний стоп";
            var3.smoothedRate = 0.0;
            var1++;
            if (var3.pendingCraftFuture != null) {
               var3.pendingCraftFuture.cancel(true);
               var3.pendingCraftFuture = null;
            }

            MinecraftServer var4 = MinecraftServer.getServer();
            if (var4 != null) {
               EntityPlayerMP var5 = var4.getConfigurationManager().func_152612_a(var3.playerName);
               if (var5 != null && var5.getUniqueID().equals(var3.playerUuid)) {
                  syncStatusToPlayer(var5);
               }
            }
         }

         STAGING_BUFFERS.clear();
      }

      saveTasksToDisk();
      return var1;
   }

   static int estimateRemainingSeconds(ServerAutoBuilder.BuildJob var0, long var1) {
      return !var0.paused
            && var0.retryAtMs <= var1
            && var0.pendingCraftFuture == null
            && var0.activeCraftLink == null
            && !(var0.smoothedRate <= 0.05)
            && var1 - var0.lastCompletionMs <= 5000L
         ? (int)Math.min(2.147483647E9, Math.ceil(var0.remainingCount / var0.smoothedRate))
         : -1;
   }

   static double blendRate(double var0, double var2) {
      return var0 <= 0.0 ? var2 : var0 * 0.65 + var2 * 0.35;
   }

   private void recordCompletion(ServerAutoBuilder.BuildJob var1, ServerAutoBuilder.BuildBlock var2) {
      long var3 = demandKey(var2);
      Integer var5 = var1.remainingByType.get(var3);
      if (var5 != null) {
         if (var5 <= 1) {
            var1.remainingByType.remove(var3);
         } else {
            var1.remainingByType.put(var3, var5 - 1);
         }
      }

      long var6 = System.currentTimeMillis();
      int var8 = var1.totalCount - var1.remainingCount;
      if (var1.rateSampleMs == 0L || var6 - var1.lastCompletionMs > 5000L) {
         var1.rateSampleMs = var6;
         var1.rateSampleDone = var8;
         var1.smoothedRate = 0.0;
      } else if (var6 - var1.rateSampleMs >= 1000L) {
         double var9 = (var8 - var1.rateSampleDone) * 1000.0 / (var6 - var1.rateSampleMs);
         var1.smoothedRate = blendRate(var1.smoothedRate, var9);
         var1.rateSampleMs = var6;
         var1.rateSampleDone = var8;
      }

      var1.lastCompletionMs = var6;
   }

   private static String stateOf(ServerAutoBuilder.BuildJob var0) {
      if (emergencyLocked) {
         return "аварійний стоп";
      } else if (var0.paused) {
         return "пауза";
      } else if (var0.activeCraftLink != null || var0.pendingCraftFuture != null) {
         return "AE2 автокрафт";
      } else {
         return !var0.waitReason.isEmpty() ? var0.waitReason : "активне";
      }
   }

   public static List<String> getPlayerDiagnostics(EntityPlayerMP var0) {
      ArrayList var1 = new ArrayList();
      UUID var2 = var0.getUniqueID();
      ServerAutoBuilder.BuildJob var3 = ACTIVE_JOBS.get(var2);
      List var4 = QUEUED_JOBS.get(var2);
      var1.add("§d[ANS AutoBuilder] §fСтан сервера: " + (emergencyLocked ? "§cАварійний стоп" : "§aДоступно"));
      if (var3 == null) {
         var1.add("§7Немає активного завдання.");
      } else {
         int var5 = estimateRemainingSeconds(var3, System.currentTimeMillis());
         var1.add("§fПроєкт: " + var3.projectName + " | " + stateOf(var3));
         var1.add("§fВстановлено " + var3.placedCount + ", пропущено " + var3.skippedCount + ", залишилось " + var3.remainingCount);
         var1.add("§fШвидкість: " + String.format(Locale.ROOT, "%.1f", var3.smoothedRate) + " бл./сек | ETA " + (var5 < 0 ? "—" : var5 + " сек"));
         var1.add("§fВимір: " + var3.dimensionId + " | Режим: " + (var3.isDeluxe ? "Deluxe" : "звичайний") + " | Порядок: " + var3.buildOrder.displayName);
      }

      var1.add("§fУ черзі: " + (var4 == null ? 0 : var4.size()));
      if (ModConfig.enableDailyQuotas) {
         var1.add("§fДенна квота: " + getDailyUsed(var2) + "/" + ModConfig.dailyBlockQuota);
      }

      return var1;
   }

   public static List<String> getAdminStatusLines() {
      ArrayList var0 = new ArrayList();
      var0.add("§d[ANS AutoBuilder] §fСервер: " + (emergencyLocked ? "§cАварійний стоп" : "§aДоступно"));
      if (ACTIVE_JOBS.isEmpty()) {
         var0.add("§d[ANS AutoBuilder]§f Зараз ніхто не будує.");
         return var0;
      } else {
         var0.add("§d[ANS AutoBuilder]§f Активні будівництва (" + ACTIVE_JOBS.size() + "):");

         for (ServerAutoBuilder.BuildJob var2 : ACTIVE_JOBS.values()) {
            String var3 = "§e[" + stateOf(var2) + "]";
            var0.add(
               " §7- §e"
                  + var2.playerName
                  + "§f ("
                  + var2.projectName
                  + ") "
                  + var3
                  + " §f| Встановлено: §6"
                  + var2.placedCount
                  + "§f | Пропущено: "
                  + var2.skippedCount
                  + "§f | Залишилось: §b"
                  + var2.remainingCount
            );
         }

         return var0;
      }
   }

   public static boolean forceStopPlayerTasks(String var0, String var1) {
      if (var0 != null && !var0.isEmpty()) {
         boolean var2 = false;
         MinecraftServer var3 = MinecraftServer.getServer();
         EntityPlayerMP var4 = var3 != null ? var3.getConfigurationManager().func_152612_a(var0) : null;

         for (UUID var6 : new ArrayList<>(ACTIVE_JOBS.keySet())) {
            ServerAutoBuilder.BuildJob var7 = ACTIVE_JOBS.get(var6);
            if (var7 != null && (var7.playerName.equalsIgnoreCase(var0) || var4 != null && var4.getUniqueID().equals(var6))) {
               dirty = true;
               cancelCraft(var7);
               ACTIVE_JOBS.remove(var6);
               QUEUED_JOBS.remove(var6);
               STAGING_BUFFERS.remove(var6);
               var2 = true;
               if (var4 != null) {
                  var4.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Ваше будівництво примусово зупинено адміністратором §e" + var1 + "§f."));
                  syncStatusToPlayer(var4);
               }
            }
         }

         if (!var2 && var4 != null && QUEUED_JOBS.remove(var4.getUniqueID()) != null) {
            var2 = true;
            syncTasksToPlayer(var4);
         }

         return var2;
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent var1) {
      if (var1.phase == Phase.START) {
         this.tickStartNs = System.nanoTime();
      } else {
         long var2 = System.nanoTime();
         long var4 = var2 + tickBudgetNs(this.tickStartNs == 0L ? 0L : var2 - this.tickStartNs);

         for (int var6 = 0; var6 < 96 && System.nanoTime() < var4; var6++) {
            Runnable var7 = requests.poll();
            if (var7 == null) {
               break;
            }

            try {
               var7.run();
            } catch (RuntimeException | LinkageError var46) {
               FMLLog.warning("[ANS] Request failed: %s", new Object[]{var46.getClass().getSimpleName()});
            }
         }

         this.tickCounter++;
         LiveCollaboration.tick();
         if (this.tickCounter % 600 == 0 && dirty) {
            saveTasksToDisk();
         }

         if (!ACTIVE_JOBS.isEmpty()) {
            if (this.tickCounter % Math.max(1, ModConfig.tickInterval) == 0) {
               MinecraftServer var47 = MinecraftServer.getServer();
               if (var47 != null && !LicenseGuard.verifyServer(var47)) {
                  LicenseGuard.notifyPlayersOnce(var47);
               } else if (var47 != null) {
                  ArrayList var48 = new ArrayList<>(ACTIVE_JOBS.keySet());
                  Collections.sort(var48);
                  int var8 = var48.isEmpty() ? 0 : Math.floorMod(this.jobCursor++, var48.size());
                  int maxConcurrent = Math.max(1, ModConfig.maxConcurrentBuilds);
                  int runningBuilds = 0;

                  for (int var9 = 0; var9 < var48.size() && System.nanoTime() < var4; var9++) {
                     UUID var10 = (UUID)var48.get((var8 + var9) % var48.size());
                     ServerAutoBuilder.BuildJob var11 = ACTIVE_JOBS.get(var10);
                     if (var11 != null) {
                        EntityPlayerMP var12 = this.findPlayer(var47, var11.playerUuid);
                        if (var12 != null && !var12.isDead && var12.dimension == var11.dimensionId) {
                           var11.isDeluxe = DeluxeHelper.hasDeluxe(var12);
                           if (!emergencyLocked && !var11.paused && System.currentTimeMillis() >= var11.retryAtMs) {
                              if (!ModConfig.isDimensionBlocked(var11.dimensionId)
                                 && (var11.dimensionId == 0 || ModConfig.allowOtherDimensions)
                                 && (var11.dimensionId != 0 || ModConfig.allowOverworldAnywhere)) {
                                 WorldServer var13 = var47.worldServerForDimension(var11.dimensionId);
                                 if (var13 != null) {
                                    if (var11.isDeluxe && ModConfig.enableScheduler && !isScheduleWindowOpen(var13, var11)) {
                                       var11.waitReason = "Очікування розкладу";
                                    } else {
                                       var11.waitReason = "";
                                       if (var11.pendingCraftFuture != null) {
                                          if (!var11.pendingCraftFuture.isDone()) {
                                             if (System.currentTimeMillis() - var11.craftWaitStartedMs > 120000L) {
                                                var11.pendingCraftFuture.cancel(true);
                                                var11.pendingCraftFuture = null;
                                                var11.retryAtMs = System.currentTimeMillis() + 10000L;
                                             }
                                          } else {
                                             try {
                                                ICraftingJob var14 = var11.pendingCraftFuture.get();
                                                var11.pendingCraftFuture = null;
                                                ICraftingLink var15 = AE2Helper.submitAutocraftJob(var11.meHandle, var12, var14);
                                                if (var15 != null) {
                                                   var11.activeCraftLink = var15;
                                                   var11.craftWaitStartedMs = System.currentTimeMillis();
                                                }
                                             } catch (Throwable var45) {
                                                var11.pendingCraftFuture = null;
                                             }
                                          }
                                       } else {
                                          if (var11.activeCraftLink != null) {
                                             if (!var11.activeCraftLink.isDone() && !var11.activeCraftLink.isCanceled()) {
                                                continue;
                                             }

                                             var11.activeCraftLink = null;
                                          }

                                          if (runningBuilds >= maxConcurrent) {
                                             var11.waitReason = "Очікування черги (" + runningBuilds + "/" + maxConcurrent + ")";
                                             continue;
                                          }
                                          runningBuilds++;

                                          int var49 = Math.max(1, ModConfig.blocksPerCycle);
                                          int var50 = Math.max(256, Math.min(65536, var49 * 16));
                                          boolean var16 = false;
                                          if (var11.isDeluxe) {
                                             while (var49 > 0 && var11.remainingCount > 0 && var50-- > 0 && System.nanoTime() < var4) {
                                                if (var11.index >= var11.queue.size()) {
                                                   if (!var11.madeProgressThisPass) {
                                                      if (var11.lastDeferredSupportBlock != null) {
                                                         this.stopForMissingSupport(var12, var11, var11.lastDeferredSupportBlock);
                                                         var16 = true;
                                                      }
                                                      break;
                                                   }

                                                   var11.index = 0;
                                                   var11.madeProgressThisPass = false;
                                                   var11.lastDeferredSupportBlock = null;
                                                }

                                                ServerAutoBuilder.BuildBlock var51 = var11.queue.get(var11.index);
                                                if (!var51.done) {
                                                   int var54 = this.safeProcessBlock(var13, var12, var11, var51);
                                                   if (var54 == -1 || var54 == -2) {
                                                      var16 = true;
                                                      break;
                                                   }

                                                   if (var54 == 2) {
                                                      if (var11.lastDeferredSupportBlock == null) {
                                                         var11.lastDeferredSupportBlock = var51;
                                                      }

                                                      var11.index++;
                                                   } else {
                                                      var51.done = true;
                                                      dirty = true;
                                                      if (var54 == 0) {
                                                         var11.skippedCount++;
                                                      }

                                                      var11.remainingCount--;
                                                      this.recordCompletion(var11, var51);
                                                      var11.madeProgressThisPass = true;
                                                      var11.index++;
                                                      if (var54 == 1) {
                                                         var49--;
                                                      }
                                                   }
                                                } else {
                                                   var11.index++;
                                                }
                                             }
                                          } else {
                                             int var17 = Math.max(1, ModConfig.normalBuildRadius);
                                             double var18 = (double)var17 * var17;
                                             int var20 = (int)Math.floor(var12.posX) >> 4;
                                             int var21 = (int)Math.floor(var12.posZ) >> 4;
                                             int var22 = (var17 >> 4) + 1;
                                             boolean var23 = false;
                                             ServerAutoBuilder.BuildBlock var24 = null;
                                             int var25 = var22 * 2 + 1;
                                             int var26 = var25 * var25;
                                             int var27 = Math.floorMod(var11.chunkCursor++, var26);

                                             label275:
                                             for (int var28 = 0; var28 < var26 && var50 > 0 && System.nanoTime() < var4; var28++) {
                                                int var29 = (var27 + var28) % var26;
                                                int var30 = var20 - var22 + var29 / var25;
                                                int var31 = var21 - var22 + var29 % var25;
                                                long var32 = chunkKey(var30, var31);
                                                List var34 = var11.chunkBuckets.get(var32);
                                                if (var34 != null) {
                                                   int var35 = 0;
                                                   int var36 = var34.isEmpty() ? -1 : Math.floorMod(var11.bucketCursor, var34.size());

                                                   while (!var34.isEmpty() && var35 < var34.size() && var50-- > 0 && System.nanoTime() < var4) {
                                                      var36 = Math.floorMod(var36, var34.size());
                                                      var11.bucketCursor++;
                                                      ServerAutoBuilder.BuildBlock var37 = (ServerAutoBuilder.BuildBlock)var34.get(var36);
                                                      if (var37.done) {
                                                         var34.remove(var36);
                                                      } else {
                                                         double var38 = var37.x + 0.5 - var12.posX;
                                                         double var40 = var37.y + 0.5 - var12.posY;
                                                         double var42 = var37.z + 0.5 - var12.posZ;
                                                         if (var38 * var38 + var40 * var40 + var42 * var42 > var18) {
                                                            var36++;
                                                            var35++;
                                                         } else {
                                                            int var44 = this.safeProcessBlock(var13, var12, var11, var37);
                                                            if (var44 == -1 || var44 == -2) {
                                                               var16 = true;
                                                               break label275;
                                                            }

                                                            if (var44 == 2) {
                                                               if (var24 == null) {
                                                                  var24 = var37;
                                                               }

                                                               var36++;
                                                               var35++;
                                                            } else {
                                                               var23 = true;
                                                               var37.done = true;
                                                               dirty = true;
                                                               if (var44 == 0) {
                                                                  var11.skippedCount++;
                                                               }

                                                               var11.remainingCount--;
                                                               this.recordCompletion(var11, var37);
                                                               var34.remove(var36);
                                                               if (var44 == 1) {
                                                                  if (--var49 <= 0) {
                                                                     break label275;
                                                                  }
                                                               }
                                                            }
                                                         }
                                                      }
                                                   }

                                                   if (var34.isEmpty()) {
                                                      var11.chunkBuckets.remove(var32);
                                                   }
                                                }
                                             }

                                             if (!var16 && !var23 && var24 != null && var50 > 0 && System.nanoTime() < var4) {
                                                this.stopForMissingSupport(var12, var11, var24);
                                                var16 = true;
                                             } else if (!var16 && var11.remainingCount > 0 && !var23 && var50 > 0 && System.nanoTime() < var4) {
                                                long var56 = System.currentTimeMillis();
                                                if (var56 - var11.lastWaitNotifyMs > 10000L) {
                                                   var11.lastWaitNotifyMs = var56;
                                                   var11.waitReason = "Поза радіусом";
                                                   var12.addChatMessage(
                                                      new ChatComponentText(
                                                         "§e[ANS AutoBuilder]§f Поблизу (в радіусі §e"
                                                            + var17
                                                            + "§f бл.) немає блоків для побудови. Підійдіть ближче до схеми!"
                                                      )
                                                   );
                                                }
                                             }
                                          }

                                          if (!var16 && var11.remainingCount <= 0) {
                                             String var53 = "Будівництво «"
                                                + var11.projectName
                                                + "» завершено! ("
                                                + var11.placedCount
                                                + " встановлено, "
                                                + var11.skippedCount
                                                + " пропущено)";
                                             if (var12 != null) {
                                                var12.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f " + var53));
                                             }

                                             dirty = true;
                                             ACTIVE_JOBS.remove(var10);
                                             promoteNextQueuedJob(var10, var12);
                                             ServerAutoBuilder.BuildJob var55 = ACTIVE_JOBS.get(var10);
                                             if (var12 != null) {
                                                syncProgressToPlayer(var12, var55, true, var53);
                                                syncTasksToPlayer(var12);
                                             }
                                          } else if (ACTIVE_JOBS.containsKey(var10)) {
                                             long var52 = System.currentTimeMillis();
                                             if (var12 != null && var52 - var11.lastProgressSyncMs >= 500L) {
                                                var11.lastProgressSyncMs = var52;
                                                syncProgressToPlayer(var12, var11, false, "");
                                             }
                                          }
                                       }
                                    }
                                 }
                              } else {
                                 var11.waitReason = "Вимір заборонено";
                              }
                           }
                        } else {
                           var11.waitReason = "Очікування гравця/виміру";
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void stopForMissingSupport(EntityPlayerMP var1, ServerAutoBuilder.BuildJob var2, ServerAutoBuilder.BuildBlock var3) {
      var2.retryAtMs = System.currentTimeMillis() + 3000L;
      if (var2.waitReason.isEmpty()) {
         var2.waitReason = "Очікування опори/чанку/матеріалу";
      }

      var2.index = 0;
      var2.madeProgressThisPass = false;
      var2.lastDeferredSupportBlock = null;
      if (System.currentTimeMillis() - var2.lastWaitNotifyMs >= 10000L) {
         var2.lastWaitNotifyMs = System.currentTimeMillis();
         var1.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Очікування опори, чанку або матеріалу. Повтор автоматично."));
         ChatComponentText var4 = new ChatComponentText(
            "§c§n[Натисніть сюди, щоб підсвітити місце зупинки (" + var3.x + ", " + var3.y + ", " + var3.z + ") червоним]"
         );
         ChatStyle var5 = new ChatStyle();
         var5.setChatClickEvent(new ClickEvent(Action.RUN_COMMAND, "/ansab highlight " + var3.x + " " + var3.y + " " + var3.z + " " + var2.dimensionId));
         var5.setChatHoverEvent(
            new HoverEvent(
               net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText("§eКлікніть, щоб підсвітити координати червоним миганням у світі")
            )
         );
         var4.setChatStyle(var5);
         var1.addChatMessage(var4);
         syncProgressToPlayer(var1, var2, false, "");
         syncTasksToPlayer(var1);
      }
   }

   private int safeProcessBlock(WorldServer var1, EntityPlayerMP var2, ServerAutoBuilder.BuildJob var3, ServerAutoBuilder.BuildBlock var4) {
      try {
         return this.processSingleBlock(var1, var2, var3, var4);
      } catch (RuntimeException | LinkageError var6) {
         var3.paused = true;
         dirty = true;
         FMLLog.warning("[ANS] Job %s paused at %s,%s,%s: %s", new Object[]{var3.taskId, var4.x, var4.y, var4.z, var6.getClass().getSimpleName()});
         var2.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Помилка модифікованого блока. Завдання на паузі."));
         syncStatusToPlayer(var2);
         return -1;
      }
   }

   private int processSingleBlock(WorldServer var1, EntityPlayerMP var2, ServerAutoBuilder.BuildJob var3, ServerAutoBuilder.BuildBlock var4) {
      if (validPosition(var4.x, var4.y, var4.z) && var2 != null && var1.blockExists(var4.x, var4.y, var4.z)) {
         Block var5 = Block.getBlockById(var4.blockId);
         if (var5 == null || var5 == Blocks.air || ModTileCompat.isLiquidBlock(var5)) {
            return 0;
         } else if (ModConfig.isBlockBlacklisted(var5, var4.meta)) {
            return 0;
         } else if (ModConfig.enableDailyQuotas && getDailyUsed(var2.getUniqueID()) >= ModConfig.dailyBlockQuota) {
            var2.addChatMessage(
               new ChatComponentText("§c[ANS AutoBuilder]§f Досягнуто денної квоти блоків (§e" + ModConfig.dailyBlockQuota + "§f). Завдання призупинено.")
            );
            var3.retryAtMs = System.currentTimeMillis() + 60000L;
            syncProgressToPlayer(var2, var3, false, "");
            syncTasksToPlayer(var2);
            return -2;
         } else {
            Block var6 = var1.getBlock(var4.x, var4.y, var4.z);
            int var7 = var1.getBlockMetadata(var4.x, var4.y, var4.z);
            if (var6 == var5 && var7 == var4.meta && var4.tileNbt == null) {
               return 0;
            } else if (var6 == Blocks.air || ModConfig.replaceSoftBlocks && var6.isReplaceable(var1, var4.x, var4.y, var4.z)) {
               if (ModTileCompat.isSupportDependent(var5)) {
                  boolean var8 = false;

                  try {
                     var8 = var5.canPlaceBlockAt(var1, var4.x, var4.y, var4.z);
                  } catch (Throwable var22) {
                     var8 = false;
                  }

                  if (!var8) {
                     return 2;
                  }
               }

               if (var2 != null && !ClaimProtectionHelper.canPlaceAt(var1, var2, var4.x, var4.y, var4.z, var5, var4.meta)) {
                  long var26 = System.currentTimeMillis();
                  if (var26 - var3.lastClaimNotifyMs > 8000L) {
                     var3.lastClaimNotifyMs = var26;
                     var2.addChatMessage(
                        new ChatComponentText("§c[ANS AutoBuilder]§f Пропущено блок у чужому приваті (" + var4.x + ", " + var4.y + ", " + var4.z + ").")
                     );
                  }

                  return 0;
               } else {
                  boolean var25 = var2 != null && var2.capabilities.isCreativeMode;
                  NBTTagCompound var9 = var4.tileNbt == null ? null : ModTileCompat.validatedBuildTile(var5, var4.tileNbt);
                  if (var4.tileNbt != null && var9 == null) {
                     long var10 = System.currentTimeMillis();
                     if (var10 - var3.lastClaimNotifyMs > 8000L) {
                        var3.lastClaimNotifyMs = var10;
                        var2.addChatMessage(
                           new ChatComponentText(
                              "§e[ANS AutoBuilder] Непідтримуваний NBT блока: ручне встановлення (" + var4.x + ", " + var4.y + ", " + var4.z + ")"
                           )
                        );
                     }

                     if (ModTileCompat.isGregTechMachineBlock(var5)
                        || var5.getClass().getName().contains("CableBus")
                        || var5.getClass().getName().startsWith("codechicken.multipart.")
                        || !var5.hasTileEntity(var4.meta)) {
                        return 0;
                     }
                  }

                  int meta = var25 ? var4.meta : ModTileCompat.survivalMeta(var5, var4.meta);
                  List<ItemStack> var27 = ModTileCompat.resolveItemStacks(var5, meta, var9);
                  if (var27.isEmpty() && !var25) {
                     return 0;
                  } else {
                     ArrayList<ItemStack> var11 = new ArrayList<>(var27.size());
                     if (!var25) {
                        long var12 = System.currentTimeMillis();

                        for (ItemStack var15 : var27) {
                           int var16 = Item.getIdFromItem(var15.getItem()) << 16 ^ var15.getItemDamage();
                           Long var17 = var3.unavailableMaterials.get(var16);
                           if (var17 != null && var17 > var12) {
                              var3.waitReason = "Очікування матеріалу";
                              return 2;
                           }
                        }

                        ItemStack var30 = this.firstMissingForBlock(var3, var2, var27);
                        if (var30 != null) {
                           int var35 = Item.getIdFromItem(var30.getItem()) << 16 ^ var30.getItemDamage();
                           return this.deferMissingMaterial(var3, var1, var2, var4, var30, var35, null, var27.size());
                        }

                        for (int var33 = 0; var33 < var27.size(); var33++) {
                           ItemStack var36 = (ItemStack)var27.get(var33);
                           int var38 = Item.getIdFromItem(var36.getItem()) << 16 ^ var36.getItemDamage();
                           boolean var18 = var2 != null && this.consumeFromInventory(var2.inventory, var36);
                           String var19 = null;
                           if (!var18) {
                              AE2Helper.ExtractResult var20 = AE2Helper.extractOneFromME(var3.hasMeKey, var3.meSecurityKey, var2, var36, var38, var3.meHandle);
                              var18 = var20.success;
                              var19 = var20.errorReason;
                           }

                           if (!var18) {
                              for (int var39 = 0; var39 < var11.size(); var39++) {
                                 ItemStack var21 = ((ItemStack)var11.get(var39)).copy();
                                 var2.inventory.addItemStackToInventory(var21);
                                 if (var21.stackSize > 0) {
                                    var2.entityDropItem(var21, 0.0F);
                                 }
                              }

                              return this.deferMissingMaterial(var3, var1, var2, var4, var36, var38, var19, var27.size());
                           }

                           var3.unavailableMaterials.remove(var38);
                           var11.add(var36);
                        }
                     }

                     boolean var28 = true;

                     try {
                        if (var9 != null) {
                           var1.setBlock(var4.x, var4.y, var4.z, var5, meta & 15, 2);
                           var28 = ModTileCompat.applyValidatedBuildTile(var1, var4.x, var4.y, var4.z, var5, var9);
                        } else if (!ModTileCompat.isGregTechFrameBlock(var5) && !var5.hasTileEntity(meta)) {
                           var1.setBlock(var4.x, var4.y, var4.z, var5, meta & 15, 2);
                        } else {
                           Item var13 = Item.getItemFromBlock(var5);
                           ItemStack var31 = !var27.isEmpty()
                              ? (ItemStack)var27.get(0)
                              : (var13 != null ? new ItemStack(var13, 1, ModTileCompat.isGregTechFrameBlock(var5) ? 305 : meta & 15) : null);
                           ModTileCompat.placeItemBlock(var1, var2, var4.x, var4.y, var4.z, var5, meta, var31);
                        }
                        if (var28 && var2 != null) {
                           ModTileCompat.assignGregTechOwner(var1, var4.x, var4.y, var4.z, var5, var2);
                        }
                     } catch (RuntimeException | LinkageError var23) {
                        var28 = false;
                        FMLLog.warning("[ANS] Placement failed: %s", new Object[]{var23.getClass().getSimpleName()});
                     }

                     Block var29 = var1.getBlock(var4.x, var4.y, var4.z);
                     if (var29 == var5) {
                        if (!var28) {
                           if (ModConfig.enableDailyQuotas) {
                              addDailyUsed(var2.getUniqueID(), 1);
                           }

                           var3.paused = true;
                           dirty = true;
                           var2.addChatMessage(
                              new ChatComponentText("§c[ANS AutoBuilder] Блок встановлено, але NBT не відновлено. Перевірте блок перед продовженням.")
                           );
                           syncStatusToPlayer(var2);
                           return -1;
                        } else {
                           var3.placedCount++;
                           if (ModConfig.enableDailyQuotas) {
                              addDailyUsed(var2.getUniqueID(), 1);
                           }

                           return 1;
                        }
                     } else {
                        if (var29 == var6 && var1.getBlockMetadata(var4.x, var4.y, var4.z) == var7) {
                           for (ItemStack var34 : var11) {
                              ItemStack var37 = var34.copy();
                              var2.inventory.addItemStackToInventory(var37);
                              if (var37.stackSize > 0) {
                                 var2.entityDropItem(var37, 0.0F);
                              }
                           }
                        }

                        var3.paused = true;
                        dirty = true;
                        var2.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Встановлення не вдалося: завдання на паузі. Перевірте блок."));
                        syncStatusToPlayer(var2);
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

   static long demandKey(ServerAutoBuilder.BuildBlock var0) {
      int var1 = var0.tileNbt != null && var0.tileNbt.hasKey("mID") ? var0.tileNbt.getInteger("mID") & 65535 : 0;
      return (long)var0.blockId << 32 | (long)(var0.meta & 65535) << 16 | var1;
   }

   private ItemStack firstMissingForBlock(ServerAutoBuilder.BuildJob var1, EntityPlayerMP var2, List<ItemStack> var3) {
      if (var3.size() < 2) {
         return null;
      } else {
         ArrayList<ItemStack> var4 = new ArrayList<>();

         for (ItemStack var6 : var3) {
            if (var6 == null || var6.getItem() == null) {
               return var6;
            }

            ItemStack var7 = null;
            Iterator var8 = var4.iterator();

            while (true) {
               if (var8.hasNext()) {
                  ItemStack var9 = (ItemStack)var8.next();
                  if (!sameItem(var9, var6)) {
                     continue;
                  }

                  var7 = var9;
               }

               if (var7 == null) {
                  var7 = var6.copy();
                  var7.stackSize = 0;
                  var4.add(var7);
               }

               var7.stackSize++;
               break;
            }
         }

         for (ItemStack var13 : var4) {
            int var14 = 0;

            for (ItemStack var11 : var2.inventory.mainInventory) {
               if (var11 != null && sameItem(var13, var11)) {
                  var14 += var11.stackSize;
               }
            }

            int var16 = Math.max(0, var13.stackSize - var14);
            int var18 = Item.getIdFromItem(var13.getItem()) << 16 ^ var13.getItemDamage();
            if (var16 > 0 && AE2Helper.simulateExtract(var1.hasMeKey, var1.meSecurityKey, var2, var13, var18, var16, var1.meHandle) < var16) {
               return var13;
            }
         }

         return null;
      }
   }

   static boolean sameItem(ItemStack var0, ItemStack var1) {
      return var0 != null
         && var1 != null
         && var0.getItem() == var1.getItem()
         && var0.getItemDamage() == var1.getItemDamage()
         && ItemStack.areItemStackTagsEqual(var0, var1);
   }

   private int deferMissingMaterial(
      ServerAutoBuilder.BuildJob var1,
      WorldServer var2,
      EntityPlayerMP var3,
      ServerAutoBuilder.BuildBlock var4,
      ItemStack var5,
      int var6,
      String var7,
      int var8
   ) {
      Integer var9 = var1.remainingByType.get(demandKey(var4));
      int var10 = var8 > 1 ? 1 : Math.max(1, var9 == null ? 1 : var9);
      if (var7 == null
         && AE2Helper.canAccess(var1.hasMeKey, var1.meSecurityKey, var3, var1.meHandle, SecurityPermissions.CRAFT)
         && AE2Helper.isCraftableInME(var1.hasMeKey, var1.meSecurityKey, var5, var6, var1.meHandle)) {
         int var11 = Math.min(64, var10);
         Future var12 = AE2Helper.beginAutocraftJob(var1.hasMeKey, var1.meSecurityKey, var2, var3, var5, var6, var11, var1.meHandle);
         if (var12 != null) {
            var1.pendingCraftFuture = var12;
            var1.craftWaitItemKey = var6;
            var1.craftWaitItemName = var5.getDisplayName();
            var1.craftWaitStartedMs = System.currentTimeMillis();
            var3.addChatMessage(new ChatComponentText("§b[ANS AutoBuilder] §fАвтокрафт AE2: " + var5.getDisplayName() + " x" + var11));
            syncProgressToPlayer(var3, var1, false, "");
            return -2;
         }
      }

      if (var1.unavailableMaterials.size() >= 4096) {
         var1.unavailableMaterials.clear();
      }

      var1.unavailableMaterials.put(var6, System.currentTimeMillis() + 3000L);
      var1.waitReason = "Очікування матеріалу";
      if (System.currentTimeMillis() - var1.lastWaitNotifyMs >= 10000L) {
         var1.lastWaitNotifyMs = System.currentTimeMillis();
         if (var7 != null) {
            var3.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] " + var7));
         }

         var3.addChatMessage(
            new ChatComponentText(
               "§e[ANS AutoBuilder] §fОчікування " + var5.getDisplayName() + " (залишилось " + var10 + "). Інші доступні блоки продовжують будуватись."
            )
         );
         syncProgressToPlayer(var3, var1, false, "");
      }

      return 2;
   }

   private boolean consumeFromInventory(InventoryPlayer var1, ItemStack var2) {
      Item var3 = var2.getItem();
      int var4 = var2.getItemDamage();

      for (int var5 = 0; var5 < var1.mainInventory.length; var5++) {
         ItemStack var6 = var1.mainInventory[var5];
         if (var6 != null && var6.getItem() == var3 && var6.getItemDamage() == var4 && ItemStack.areItemStackTagsEqual(var6, var2)) {
            var1.decrStackSize(var5, 1);
            var1.markDirty();
            return true;
         }
      }

      return false;
   }

   private EntityPlayerMP findPlayer(MinecraftServer var1, UUID var2) {
      List var3 = var1.getConfigurationManager().playerEntityList;

      for (int var4 = 0; var4 < var3.size(); var4++) {
         EntityPlayerMP var5 = (EntityPlayerMP)var3.get(var4);
         if (var5.getUniqueID().equals(var2)) {
            return var5;
         }
      }

      return null;
   }

   private static boolean isScheduleWindowOpen(WorldServer var0, ServerAutoBuilder.BuildJob var1) {
      if (ModConfig.schedulerForceNightOnly || var1.scheduleMode == 1) {
         long var5 = var0.getWorldTime() % 24000L;
         return var5 >= 13000L && var5 <= 23000L;
      } else if (var1.scheduleMode == 2) {
         int var2 = Calendar.getInstance().get(11);
         int var3 = ModConfig.schedulerStartHour;
         int var4 = ModConfig.schedulerEndHour;
         return isHourWindowOpen(var2, var3, var4);
      } else {
         return true;
      }
   }

   static boolean isHourWindowOpen(int var0, int var1, int var2) {
      if (var0 >= 0 && var0 <= 23 && var1 >= 0 && var1 <= 23 && var2 >= 0 && var2 <= 24) {
         return var1 <= var2 ? var0 >= var1 && var0 < var2 : var0 >= var1 || var0 < var2;
      } else {
         return false;
      }
   }

   static boolean validPosition(int var0, int var1, int var2) {
      return var0 >= -30000000 && var0 < 30000000 && var2 >= -30000000 && var2 < 30000000 && var1 >= 0 && var1 < 256;
   }

   static long positionKey(int var0, int var1, int var2) {
      return (long)(var0 & 67108863) << 34 | (long)(var2 & 67108863) << 8 | var1 & 0xFF;
   }

   static long tickBudgetNs(long var0) {
      return Math.max(1000000L, Math.min(6000000L, 45000000L - var0));
   }

   private static void saveTasksToDisk() {
      if (persistenceFile != null) {
         try {
            NBTTagCompound var0 = new NBTTagCompound();
            NBTTagList var1 = new NBTTagList();

            for (ServerAutoBuilder.BuildJob var3 : ACTIVE_JOBS.values()) {
               var1.appendTag(writeJobNbt(var3, false));
            }

            for (List<ServerAutoBuilder.BuildJob> var15 : QUEUED_JOBS.values()) {
               for (ServerAutoBuilder.BuildJob var5 : var15) {
                  var1.appendTag(writeJobNbt(var5, true));
               }
            }

            var0.setTag("Jobs", var1);
            var0.setBoolean("EmergencyLocked", emergencyLocked);
            var0.setString("QuotaDay", currentQuotaDay);
            NBTTagCompound var14 = new NBTTagCompound();

            for (Entry var18 : DAILY_QUOTA_USED.entrySet()) {
               var14.setInteger(((UUID)var18.getKey()).toString(), (Integer)var18.getValue());
            }

            var0.setTag("Quota", var14);
            File var17 = new File(persistenceFile.getPath() + ".tmp");
            FileOutputStream var19 = new FileOutputStream(var17);

            try {
               CompressedStreamTools.writeCompressed(var0, var19);
            } finally {
               var19.close();
            }

            try {
               Files.move(var17.toPath(), persistenceFile.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var10) {
               Files.move(var17.toPath(), persistenceFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            dirty = false;
         } catch (Throwable var12) {
            FMLLog.warning("[ANS] Task checkpoint failed: %s", new Object[]{var12.toString()});
         }
      }
   }

   private static NBTTagCompound writeJobNbt(ServerAutoBuilder.BuildJob var0, boolean var1) {
      NBTTagCompound var2 = new NBTTagCompound();
      var2.setString("taskId", var0.taskId);
      var2.setString("uuid", var0.playerUuid.toString());
      var2.setString("playerName", var0.playerName);
      var2.setString("projectName", var0.projectName);
      var2.setInteger("dim", var0.dimensionId);
      var2.setBoolean("hasMe", var0.hasMeKey);
      var2.setLong("meKey", var0.meSecurityKey);
      var2.setInteger("order", var0.buildOrder.ordinal());
      var2.setInteger("prioId", var0.priorityBlockId);
      var2.setInteger("prioMeta", var0.priorityMeta);
      var2.setBoolean("deluxe", var0.isDeluxe);
      var2.setBoolean("paused", var0.paused);
      var2.setBoolean("queued", var1);
      var2.setInteger("schedMode", var0.scheduleMode);
      var2.setBoolean("allowOffline", var0.allowOffline);
      var2.setInteger("placedCount", var0.placedCount);
      var2.setInteger("skippedCount", var0.skippedCount);
      var2.setInteger("totalCount", var0.totalCount);
      NBTTagList var3 = new NBTTagList();

      for (int var4 = 0; var4 < var0.queue.size(); var4++) {
         ServerAutoBuilder.BuildBlock var5 = var0.queue.get(var4);
         if (!var5.done) {
            NBTTagCompound var6 = new NBTTagCompound();
            var6.setInteger("x", var5.x);
            var6.setInteger("y", var5.y);
            var6.setInteger("z", var5.z);
            var6.setInteger("id", var5.blockId);
            String var7 = Block.blockRegistry.getNameForObject(Block.getBlockById(var5.blockId));
            if (var7 != null) {
               var6.setString("blockName", var7.toString());
            }

            var6.setByte("m", (byte)(var5.meta & 0xFF));
            if (var5.tileNbt != null) {
               var6.setTag("nbt", var5.tileNbt);
            }

            var3.appendTag(var6);
         }
      }

      var2.setTag("Blocks", var3);
      return var2;
   }

   private static void backupTasksFile() {
      File bad = new File(persistenceFile.getPath() + ".bad");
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
            FileInputStream var1 = new FileInputStream(persistenceFile);

            NBTTagCompound var0;
            try {
               var0 = CompressedStreamTools.readCompressed(var1);
            } finally {
               var1.close();
            }

            emergencyLocked = var0.getBoolean("EmergencyLocked");
            currentQuotaDay = var0.getString("QuotaDay");
            if (todayStr().equals(currentQuotaDay)) {
               NBTTagCompound var2 = var0.getCompoundTag("Quota");

               for (Object var4 : var2.func_150296_c()) {
                  try {
                     DAILY_QUOTA_USED.put(UUID.fromString(var4.toString()), Math.max(0, var2.getInteger(var4.toString())));
                  } catch (IllegalArgumentException var18) {
                  }
               }
            }

            NBTTagList var21 = var0.getTagList("Jobs", 10);

            for (int var22 = 0; var22 < var21.tagCount(); var22++) {
               try {
               NBTTagCompound var23 = var21.getCompoundTagAt(var22);
               UUID var5 = UUID.fromString(var23.getString("uuid"));
               NBTTagList var6 = var23.getTagList("Blocks", 10);
               ArrayList var7 = new ArrayList(var6.tagCount());

               for (int var8 = 0; var8 < var6.tagCount(); var8++) {
                  NBTTagCompound var9 = var6.getCompoundTagAt(var8);
                  NBTTagCompound var10 = var9.hasKey("nbt", 10) ? var9.getCompoundTag("nbt") : null;
                  int var11 = var9.getInteger("x");
                  int var12 = var9.getInteger("y");
                  int var13 = var9.getInteger("z");
                  Block var14 = var9.hasKey("blockName")
                     ? (Block)Block.blockRegistry.getObject(var9.getString("blockName"))
                     : Block.getBlockById(var9.getInteger("id"));
                  if (var14 != null && var14 != Blocks.air && validPosition(var11, var12, var13)) {
                     var7.add(new ServerAutoBuilder.BuildBlock(var11, var12, var13, Block.getIdFromBlock(var14), var9.getByte("m") & 255, var10));
                  }
               }

               if (!var7.isEmpty()) {
                  ServerAutoBuilder.BuildJob var24 = new ServerAutoBuilder.BuildJob(
                     var23.getString("taskId"),
                     var5,
                     var23.getString("playerName"),
                     var23.getString("projectName"),
                     var23.getInteger("dim"),
                     var23.getBoolean("hasMe"),
                     var23.getLong("meKey"),
                     BuildOrder.fromOrdinal(var23.getInteger("order")),
                     var23.getInteger("prioId"),
                     var23.getInteger("prioMeta"),
                     var7,
                     var23.getBoolean("deluxe")
                  );
                  var24.paused = emergencyLocked || var23.getBoolean("paused");
                  var24.scheduleMode = var23.getInteger("schedMode");
                  var24.allowOffline = var23.getBoolean("allowOffline");
                  var24.placedCount = var23.getInteger("placedCount");
                  var24.skippedCount = var23.getInteger("skippedCount");
                  var24.totalCount = var24.placedCount + var24.skippedCount + var7.size();
                  if (!var23.getBoolean("queued") && !ACTIVE_JOBS.containsKey(var5)) {
                     ACTIVE_JOBS.put(var5, var24);
                  } else {
                     List<ServerAutoBuilder.BuildJob> var25 = QUEUED_JOBS.get(var5);
                     if (var25 == null) {
                        var25 = new ArrayList();
                        QUEUED_JOBS.put(var5, var25);
                     }

                     var25.add(var24);
                  }
               }
               } catch (RuntimeException | LinkageError e) {
                  FMLLog.warning("[ANS] Saved task #%s skipped: %s", var22, e);
                  backupTasksFile();
               }
            }
         } catch (Throwable var20) {
            FMLLog.warning("[ANS] Cannot read saved tasks: %s", var20);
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

      public BuildBlock(int var1, int var2, int var3, int var4, int var5) {
         this(var1, var2, var3, var4, var5, null);
      }

      public BuildBlock(int var1, int var2, int var3, int var4, int var5, NBTTagCompound var6) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.blockId = var4;
         this.meta = var5;
         this.tileNbt = var6;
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
      public String craftWaitItemName = "";
      public long craftWaitStartedMs = 0L;

      public BuildJob(
         String var1,
         UUID var2,
         String var3,
         String var4,
         int var5,
         boolean var6,
         long var7,
         BuildOrder var9,
         int var10,
         int var11,
         List<ServerAutoBuilder.BuildBlock> var12,
         boolean var13
      ) {
         this.taskId = var1 != null && !var1.isEmpty() ? var1 : UUID.randomUUID().toString().substring(0, 8);
         this.playerUuid = var2;
         this.playerName = var3 != null ? var3 : "Player";
         this.projectName = var4 != null && !var4.isEmpty() ? var4 : "Проєкт";
         this.dimensionId = var5;
         this.hasMeKey = var6;
         this.meSecurityKey = var7;
         this.buildOrder = var9 != null ? var9 : BuildOrder.SUPPORTS_FIRST;
         this.priorityBlockId = var10;
         this.priorityMeta = var11;
         this.queue = var12;
         this.totalCount = var12.size();
         this.remainingCount = ServerAutoBuilder.countUndone(var12);
         this.isDeluxe = var13;
         this.startedMs = System.currentTimeMillis();
         this.meHandle = new AE2Helper.CachedMEHandle(var7);

         for (ServerAutoBuilder.BuildBlock var15 : var12) {
            if (!var15.done) {
               long var16 = ServerAutoBuilder.demandKey(var15);
               Integer var18 = this.remainingByType.get(var16);
               this.remainingByType.put(var16, var18 == null ? 1 : var18 + 1);
            }
         }

         this.rebuildChunkBuckets();
      }

      public void rebuildChunkBuckets() {
         this.chunkBuckets.clear();

         for (int var1 = 0; var1 < this.queue.size(); var1++) {
            ServerAutoBuilder.BuildBlock var2 = this.queue.get(var1);
            if (!var2.done) {
               long var3 = ServerAutoBuilder.chunkKey(var2.x >> 4, var2.z >> 4);
               List<ServerAutoBuilder.BuildBlock> var5 = this.chunkBuckets.get(var3);
               if (var5 == null) {
                  var5 = new ArrayList(16);
                  this.chunkBuckets.put(var3, var5);
               }

               var5.add(var2);
            }
         }
      }
   }
}
