package com.ans.autobuilder.server;

import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketLiveAction;
import com.ans.autobuilder.network.PacketLiveState;
import com.ans.autobuilder.network.PacketPublicListResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;

public final class LiveCollaboration {
   private static final long EMPTY_TTL = 300000L;
   private static final Map<String, LiveCollaboration.Room> rooms = new HashMap<>();
   private static final Map<UUID, Long> snapshotAt = new HashMap<>();
   private static final Map<UUID, Long> activityAt = new HashMap<>();
   private static final Map<UUID, LiveCollaboration.Rate> inbound = new HashMap<>();
   private static final Map<UUID, LiveCollaboration.Rate> controls = new HashMap<>();
   private static long lastTick;

   private LiveCollaboration() {
   }

   public static boolean admit(EntityPlayerMP var0, int var1) {
      if (var0 == null) {
         return false;
      } else {
         long var2 = System.currentTimeMillis();
         synchronized (inbound) {
            return var1 == 3
               ? inbound.computeIfAbsent(var0.func_110124_au(), var0x -> new LiveCollaboration.Rate())
                  .allow(Math.min(128, Math.max(20, ModConfig.liveEditsPerSecond + 8)), var2)
               : controls.computeIfAbsent(var0.func_110124_au(), var0x -> new LiveCollaboration.Rate()).allow(5, var2);
         }
      }
   }

   private static boolean member(LiveCollaboration.Room var0, EntityPlayerMP var1) {
      return var1 != null && PublicSchematicManager.canRead(var0.acl, var1.func_110124_au(), PublicSchematicManager.isAdmin(var1));
   }

   private static boolean editor(LiveCollaboration.Room var0, EntityPlayerMP var1) {
      return member(var0, var1) && PublicSchematicManager.canEdit(var0.acl, var1.func_110124_au(), PublicSchematicManager.isAdmin(var1));
   }

   private static PacketLiveState packet(LiveCollaboration.Room var0, int var1, boolean var2, String var3) {
      PacketLiveState var4 = new PacketLiveState();
      var4.id = var0.id;
      var4.kind = var1;
      var4.message = var3;
      var4.version = var0.schematic.grid.version();
      var4.canEdit = var2;
      var4.width = var0.schematic.grid.width;
      var4.height = var0.schematic.grid.height;
      var4.length = var0.schematic.grid.length;
      var4.viewers = var0.viewers.size();
      return var4;
   }

   private static void send(EntityPlayerMP var0, PacketLiveState var1) {
      try {
         PacketHandler.INSTANCE.sendTo(var1, var0);
      } catch (RuntimeException var3) {
      }
   }

   private static void error(EntityPlayerMP var0, String var1, String var2) {
      PacketLiveState var3 = new PacketLiveState();
      var3.kind = 5;
      var3.id = var1;
      var3.message = PublicSchematicManager.plain(var2, 180);
      send(var0, var3);
   }

   private static void notice(LiveCollaboration.Room var0, EntityPlayerMP var1, String var2) {
      send(var1, packet(var0, 4, editor(var0, var1), PublicSchematicManager.plain(var2, 180)));
   }

   private static void close(LiveCollaboration.Room var0, String var1) {
      for (LiveCollaboration.Viewer var3 : var0.viewers.values()) {
         send(var3.player, packet(var0, 5, false, var1));
      }

      rooms.remove(var0.id);
   }

   private static boolean connected(EntityPlayerMP var0) {
      MinecraftServer var1 = MinecraftServer.func_71276_C();
      return var1 != null && var1.func_71203_ab() != null && var1.func_71203_ab().field_72404_b.contains(var0);
   }

   private static void presence(LiveCollaboration.Room var0) {
      for (LiveCollaboration.Viewer var2 : var0.viewers.values()) {
         send(var2.player, packet(var0, 6, editor(var0, var2.player), "Учасників: " + var0.viewers.size()));
      }
   }

   private static boolean refresh(LiveCollaboration.Room var0, long var1) {
      if (var0.epoch != PublicSchematicManager.liveEpoch()) {
         var0.acl = PublicSchematicManager.liveHead(var0.id);
         var0.epoch = PublicSchematicManager.liveEpoch();
      }

      if (var0.acl == null) {
         close(var0, "Версію змінено або видалено");
         return false;
      } else {
         boolean var3 = false;
         Iterator var4 = var0.viewers.values().iterator();

         while (var4.hasNext()) {
            LiveCollaboration.Viewer var5 = (LiveCollaboration.Viewer)var4.next();
            if (!connected(var5.player)) {
               var4.remove();
               var3 = true;
            } else if (!member(var0, var5.player)) {
               send(var5.player, packet(var0, 5, false, "Доступ відкликано"));
               var4.remove();
               var3 = true;
            } else {
               boolean var6 = editor(var0, var5.player);
               if (var5.canEdit != var6) {
                  var5.canEdit = var6;
                  send(var5.player, packet(var0, 6, var6, var6 ? "Редагування дозволено" : "Режим перегляду"));
               }
            }
         }

         if (var0.viewers.isEmpty()) {
            if (var0.schematic.grid.version() == 0L) {
               rooms.remove(var0.id);
               return false;
            }

            if (var0.emptySince == 0L) {
               var0.emptySince = var1;
            }

            if (var1 - var0.emptySince >= 300000L) {
               rooms.remove(var0.id);
               return false;
            }
         } else {
            var0.emptySince = 0L;
         }

         if (var3) {
            presence(var0);
         }

         return true;
      }
   }

   private static void snapshot(LiveCollaboration.Room var0, EntityPlayerMP var1, long var2, boolean var4) {
      UUID var5 = var1.func_110124_au();
      Long var6 = snapshotAt.get(var5);
      if (!var4 && var6 != null && var2 - var6 < 1000L) {
         notice(var0, var1, "Зачекайте перед синхронізацією");
      } else {
         snapshotAt.put(var5, var2);
         boolean var7 = editor(var0, var1);
         send(var1, packet(var0, 0, var7, ""));

         for (int var8 = 0; var8 < var0.schematic.grid.volume(); var8 += 2048) {
            PacketLiveState var9 = packet(var0, 1, var7, "");
            var9.offset = var8;
            var9.cells = var0.schematic.grid.slice(var8, 2048);
            send(var1, var9);
         }

         send(var1, packet(var0, 2, var7, ""));
      }
   }

   private static void leave(EntityPlayerMP var0, String var1, long var2) {
      LiveCollaboration.Room var4 = rooms.get(var1);
      if (var4 != null && var4.viewers.remove(var0.func_110124_au()) != null) {
         if (var4.viewers.isEmpty()) {
            if (var4.schematic.grid.version() == 0L) {
               rooms.remove(var4.id);
            } else {
               var4.emptySince = var2;
            }
         } else if (refresh(var4, var2)) {
            presence(var4);
         }
      }
   }

   private static void join(EntityPlayerMP var0, String var1, long var2) {
      UUID var4 = var0.func_110124_au();
      if (activityAt.containsKey(var4) && var2 - activityAt.get(var4) < 1500L) {
         error(var0, var1, "Зачекайте перед підключенням");
      } else {
         activityAt.put(var4, var2);
         LiveCollaboration.Room var5 = rooms.get(var1);
         if (var5 != null && !refresh(var5, var2)) {
            var5 = null;
         }

         PublicSchematicManager.PublicEntry var6 = var5 == null ? PublicSchematicManager.liveHead(var1) : var5.acl;
         if (!PublicSchematicManager.canRead(var6, var4, PublicSchematicManager.isAdmin(var0))) {
            error(var0, var1, "Поточна версія недоступна");
         } else {
            if (var5 == null) {
               if (rooms.size() >= Math.min(64, ModConfig.liveMaxSessions)) {
                  error(var0, var1, "Ліміт спільних сесій");
                  return;
               }

               try {
                  byte[] var7 = PublicSchematicManager.readFileBytes(var0, var1);
                  if (var7 == null) {
                     throw new IOException("Файл недоступний");
                  }

                  LiveSchematic var8 = LiveSchematic.load(var6.name, var7, ModConfig.liveMaxBlocks);
                  long var9 = var8.estimatedMemory;

                  for (LiveCollaboration.Room var12 : rooms.values()) {
                     var9 += var12.schematic.estimatedMemory;
                  }

                  if (var9 > 134217728L) {
                     throw new IOException("Ліміт оперативної пам'яті спільних сесій");
                  }

                  DraftJournal journal = new DraftJournal(net.minecraft.server.MinecraftServer.func_71276_C().func_71209_f("ansautobuilder_public"), var6.id + ":" + var6.revision);
                  journal.restore(var8.grid);
                  var8.grid.journal = journal;
                  var5 = new LiveCollaboration.Room(var1, var8, var6);
                  rooms.put(var1, var5);
               } catch (RuntimeException | IOException var13) {
                  error(var0, var1, var13.getMessage() == null ? "Не вдалося відкрити схему" : var13.getMessage());
                  return;
               }
            }

            if (var5.viewers.size() >= ModConfig.liveMaxMembers && !var5.viewers.containsKey(var4)) {
               error(var0, var1, "Сесія заповнена");
            } else {
               for (LiveCollaboration.Room var15 : new ArrayList<>(rooms.values())) {
                  if (var15 != var5) {
                     leave(var0, var15.id, var2);
                  }
               }

               var5.viewers.put(var4, new LiveCollaboration.Viewer(var0, editor(var5, var0)));
               var5.emptySince = 0L;
               snapshot(var5, var0, var2, true);
               presence(var5);
            }
         }
      }
   }

   public static synchronized void action(EntityPlayerMP var0, PacketLiveAction var1) {
      if (var0 != null && connected(var0)) {
         if (!ModConfig.enableLiveCollaboration) {
            error(var0, var1.id, "Live Collaboration вимкнено");
         } else {
            long var2 = System.currentTimeMillis();
            if (var1.action == 0) {
               join(var0, var1.id, var2);
            } else if (var1.action == 1) {
               leave(var0, var1.id, var2);
            } else {
               LiveCollaboration.Room var4 = rooms.get(var1.id);
               if (var4 != null && refresh(var4, var2)) {
                  LiveCollaboration.Viewer var5 = var4.viewers.get(var0.func_110124_au());
                  if (var5 == null || var5.player != var0 || !member(var4, var0)) {
                     error(var0, var1.id, "Потрібне підключення до сесії");
                  } else if (var1.action == 2) {
                     snapshot(var4, var0, var2, false);
                  } else if (!editor(var4, var0)) {
                     notice(var4, var0, "Режим перегляду");
                  } else if (var1.version != var4.schematic.grid.version()) {
                     notice(var4, var0, "Конфлікт версій: синхронізація");
                     snapshot(var4, var0, var2, false);
                  } else {
                     if (var1.action == 3) {
                        if (!var5.edits.allow(ModConfig.liveEditsPerSecond, var2) || !var4.edits.allow(100, var2)) {
                           notice(var4, var0, "Ліміт операцій");
                           return;
                        }

                        try {
                           if (var1.meta < 0 || var1.meta > 15 || var1.blockId < 0 || var1.blockId > 65535) throw new IOException("Недопустимий блок або метадані");
                           Block var12 = Block.func_149729_e(var1.blockId);
                           if (var12 == null
                              || Block.func_149682_b(var12) != var1.blockId
                              || var1.blockId != 0 && var12 == Blocks.field_150350_a
                              || var12.hasTileEntity(var1.meta)) {
                              throw new IOException("TileEntity або невідомий блок недоступний");
                           }

                           var4.schematic.grid.set(var1.version, var1.x, var1.y, var1.z, var1.blockId << 4 | var1.meta);

                           for (LiveCollaboration.Viewer var14 : var4.viewers.values()) {
                              PacketLiveState var9 = packet(var4, 3, editor(var4, var14.player), var0.func_110124_au().toString());
                              var9.x = var1.x;
                              var9.y = var1.y;
                              var9.z = var1.z;
                              var9.blockId = var1.blockId;
                              var9.meta = var1.meta;
                              send(var14.player, var9);
                           }
                        } catch (RuntimeException | IOException var11) {
                           notice(var4, var0, var11.getMessage() == null ? "Некоректна операція" : var11.getMessage());
                        }
                     } else if (var1.action == 4) {
                        if (activityAt.containsKey(var0.func_110124_au()) && var2 - activityAt.get(var0.func_110124_au()) < 1500L) {
                           notice(var4, var0, "Зачекайте перед збереженням");
                           return;
                        }

                        activityAt.put(var0.func_110124_au(), var2);

                        try {
                           if (var4.schematic.grid.version() == 0L) {
                              throw new IOException("Немає змін для збереження");
                           }

                           PublicSchematicManager.liveSave(var0, var4.id, var4.schematic.save());
                           try { var4.schematic.grid.journal.committed(); } catch (IOException ex) { System.err.println("[ANS] " + ex); }
                           ArrayList<Viewer> var6 = new ArrayList<>(var4.viewers.values());
                           close(var4, "Збережено нову версію. Оновіть бібліотеку.");

                           for (LiveCollaboration.Viewer var8 : var6) {
                              PacketHandler.INSTANCE
                                 .sendTo(
                                    new PacketPublicListResponse(PublicSchematicManager.isAdmin(var8.player), PublicSchematicManager.listEntries(var8.player)),
                                    var8.player
                                 );
                           }
                        } catch (RuntimeException | IOException var10) {
                           notice(var4, var0, var10.getMessage() == null ? "Не вдалося зберегти" : var10.getMessage());
                        }
                     }
                  }
               } else {
                  error(var0, var1.id, "Сесія закрита");
               }
            }
         }
      }
   }

   public static synchronized void tick() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastTick >= 1000L) {
         lastTick = var0;
         if (!ModConfig.enableLiveCollaboration) {
            for (LiveCollaboration.Room var8 : new ArrayList<>(rooms.values())) {
               close(var8, "Live Collaboration вимкнено");
            }
         } else {
            for (LiveCollaboration.Room var3 : new ArrayList<>(rooms.values())) {
               refresh(var3, var0);
            }

            synchronized (inbound) {
               inbound.values().removeIf(var2 -> var0 / 1000L - var2.second > 120L);
               controls.values().removeIf(var2 -> var0 / 1000L - var2.second > 120L);
            }

            activityAt.values().removeIf(var2 -> var0 - var2 > 300000L);
            snapshotAt.values().removeIf(var2 -> var0 - var2 > 300000L);
         }
      }
   }

   public static synchronized void forget(UUID var0) {
      long var1 = System.currentTimeMillis();

      for (LiveCollaboration.Room var4 : new ArrayList<>(rooms.values())) {
         if (var4.viewers.remove(var0) != null) {
            if (var4.viewers.isEmpty()) {
               if (var4.schematic.grid.version() == 0L) {
                  rooms.remove(var4.id);
               } else {
                  var4.emptySince = var1;
               }
            } else if (refresh(var4, var1)) {
               presence(var4);
            }
         }
      }

      synchronized (inbound) {
         inbound.remove(var0);
         controls.remove(var0);
      }

      activityAt.remove(var0);
      snapshotAt.remove(var0);
   }

   public static synchronized void reset() {
      rooms.clear();
      synchronized (inbound) {
         inbound.clear();
         controls.clear();
      }

      activityAt.clear();
      snapshotAt.clear();
      lastTick = 0L;
   }

   private static class Rate {
      long second;
      int count;

      private Rate() {
      }

      boolean allow(int var1, long var2) {
         long var4 = var2 / 1000L;
         if (this.second != var4) {
            this.second = var4;
            this.count = 0;
         }

         return ++this.count <= var1;
      }
   }

   private static class Room {
      final String id;
      final LiveSchematic schematic;
      final LiveCollaboration.Rate edits = new LiveCollaboration.Rate();
      final Map<UUID, LiveCollaboration.Viewer> viewers = new LinkedHashMap<>();
      PublicSchematicManager.PublicEntry acl;
      long epoch;
      long emptySince;

      Room(String var1, LiveSchematic var2, PublicSchematicManager.PublicEntry var3) {
         this.id = var1;
         this.schematic = var2;
         this.acl = var3;
         this.epoch = PublicSchematicManager.liveEpoch();
      }
   }

   private static class Viewer {
      final EntityPlayerMP player;
      final LiveCollaboration.Rate edits = new LiveCollaboration.Rate();
      boolean canEdit;

      Viewer(EntityPlayerMP var1, boolean var2) {
         this.player = var1;
         this.canEdit = var2;
      }
   }
}

