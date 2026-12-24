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

   public static boolean admit(EntityPlayerMP player, int value) {
      if (player == null) {
         return false;
      } else {
         long value2 = System.currentTimeMillis();
         synchronized (inbound) {
            return value == 3
               ? inbound.computeIfAbsent(player.getUniqueID(), element -> new LiveCollaboration.Rate())
                  .allow(Math.min(128, Math.max(20, ModConfig.liveEditsPerSecond + 8)), value2)
               : controls.computeIfAbsent(player.getUniqueID(), element -> new LiveCollaboration.Rate()).allow(5, value2);
         }
      }
   }

   private static boolean member(LiveCollaboration.Room room, EntityPlayerMP player) {
      return player != null && PublicSchematicManager.canRead(room.acl, player.getUniqueID(), PublicSchematicManager.isAdmin(player));
   }

   private static boolean editor(LiveCollaboration.Room room, EntityPlayerMP player) {
      return member(room, player) && PublicSchematicManager.canEdit(room.acl, player.getUniqueID(), PublicSchematicManager.isAdmin(player));
   }

   private static PacketLiveState packet(LiveCollaboration.Room room, int kind, boolean canEdit, String message) {
      PacketLiveState packetLiveState = new PacketLiveState();
      packetLiveState.id = room.id;
      packetLiveState.kind = kind;
      packetLiveState.message = message;
      packetLiveState.version = room.schematic.grid.version();
      packetLiveState.canEdit = canEdit;
      packetLiveState.width = room.schematic.grid.width;
      packetLiveState.height = room.schematic.grid.height;
      packetLiveState.length = room.schematic.grid.length;
      packetLiveState.viewers = room.viewers.size();
      return packetLiveState;
   }

   private static void send(EntityPlayerMP player, PacketLiveState packetLiveState) {
      try {
         PacketHandler.INSTANCE.sendTo(packetLiveState, player);
      } catch (RuntimeException ex) {
      }
   }

   private static void error(EntityPlayerMP player, String id, String text) {
      PacketLiveState packetLiveState = new PacketLiveState();
      packetLiveState.kind = 5;
      packetLiveState.id = id;
      packetLiveState.message = PublicSchematicManager.plain(text, 180);
      send(player, packetLiveState);
   }

   private static void notice(LiveCollaboration.Room room, EntityPlayerMP player, String text) {
      send(player, packet(room, 4, editor(room, player), PublicSchematicManager.plain(text, 180)));
   }

   private static void close(LiveCollaboration.Room room, String text) {
      for (LiveCollaboration.Viewer viewer : room.viewers.values()) {
         send(viewer.player, packet(room, 5, false, text));
      }

      rooms.remove(room.id);
   }

   private static boolean connected(EntityPlayerMP player) {
      MinecraftServer server = MinecraftServer.getServer();
      return server != null && server.getConfigurationManager() != null && server.getConfigurationManager().playerEntityList.contains(player);
   }

   private static void presence(LiveCollaboration.Room room) {
      for (LiveCollaboration.Viewer viewer : room.viewers.values()) {
         send(viewer.player, packet(room, 6, editor(room, viewer.player), "Учасників: " + room.viewers.size()));
      }
   }

   private static boolean refresh(LiveCollaboration.Room room, long emptySince) {
      if (room.epoch != PublicSchematicManager.liveEpoch()) {
         room.acl = PublicSchematicManager.liveHead(room.id);
         room.epoch = PublicSchematicManager.liveEpoch();
      }

      if (room.acl == null) {
         close(room, "Версію змінено або видалено");
         return false;
      } else {
         boolean flag = false;
         Iterator iterator = room.viewers.values().iterator();

         while (iterator.hasNext()) {
            LiveCollaboration.Viewer viewer = (LiveCollaboration.Viewer)iterator.next();
            if (!connected(viewer.player)) {
               iterator.remove();
               flag = true;
            } else if (!member(room, viewer.player)) {
               send(viewer.player, packet(room, 5, false, "Доступ відкликано"));
               iterator.remove();
               flag = true;
            } else {
               boolean canEdit = editor(room, viewer.player);
               if (viewer.canEdit != canEdit) {
                  viewer.canEdit = canEdit;
                  send(viewer.player, packet(room, 6, canEdit, canEdit ? "Редагування дозволено" : "Режим перегляду"));
               }
            }
         }

         if (room.viewers.isEmpty()) {
            if (room.schematic.grid.version() == 0L) {
               rooms.remove(room.id);
               return false;
            }

            if (room.emptySince == 0L) {
               room.emptySince = emptySince;
            }

            if (emptySince - room.emptySince >= 300000L) {
               rooms.remove(room.id);
               return false;
            }
         } else {
            room.emptySince = 0L;
         }

         if (flag) {
            presence(room);
         }

         return true;
      }
   }

   private static void snapshot(LiveCollaboration.Room room, EntityPlayerMP player, long value, boolean flag) {
      UUID uuid = player.getUniqueID();
      Long value2 = snapshotAt.get(uuid);
      if (!flag && value2 != null && value - value2 < 1000L) {
         notice(room, player, "Зачекайте перед синхронізацією");
      } else {
         snapshotAt.put(uuid, value);
         boolean flag2 = editor(room, player);
         send(player, packet(room, 0, flag2, ""));

         for (int i = 0; i < room.schematic.grid.volume(); i += 2048) {
            PacketLiveState packetLiveState = packet(room, 1, flag2, "");
            packetLiveState.offset = i;
            packetLiveState.cells = room.schematic.grid.slice(i, 2048);
            send(player, packetLiveState);
         }

         send(player, packet(room, 2, flag2, ""));
      }
   }

   private static void leave(EntityPlayerMP player, String text, long emptySince) {
      LiveCollaboration.Room room = rooms.get(text);
      if (room != null && room.viewers.remove(player.getUniqueID()) != null) {
         if (room.viewers.isEmpty()) {
            if (room.schematic.grid.version() == 0L) {
               rooms.remove(room.id);
            } else {
               room.emptySince = emptySince;
            }
         } else if (refresh(room, emptySince)) {
            presence(room);
         }
      }
   }

   private static void join(EntityPlayerMP player, String text, long value) {
      UUID uuid = player.getUniqueID();
      if (activityAt.containsKey(uuid) && value - activityAt.get(uuid) < 1500L) {
         error(player, text, "Зачекайте перед підключенням");
      } else {
         activityAt.put(uuid, value);
         LiveCollaboration.Room room = rooms.get(text);
         if (room != null && !refresh(room, value)) {
            room = null;
         }

         PublicSchematicManager.PublicEntry publicEntry = room == null ? PublicSchematicManager.liveHead(text) : room.acl;
         if (!PublicSchematicManager.canRead(publicEntry, uuid, PublicSchematicManager.isAdmin(player))) {
            error(player, text, "Поточна версія недоступна");
         } else {
            if (room == null) {
               // A full server drops the longest-empty room; its draft stays in the journal.
               if (rooms.size() >= Math.min(64, ModConfig.liveMaxSessions)) {
                  LiveCollaboration.Room idle = null;
                  for (LiveCollaboration.Room other : rooms.values()) {
                     if (other.viewers.isEmpty() && (idle == null || other.emptySince < idle.emptySince)) idle = other;
                  }
                  if (idle != null) rooms.remove(idle.id);
               }
               if (rooms.size() >= Math.min(64, ModConfig.liveMaxSessions)) {
                  error(player, text, "Ліміт спільних сесій");
                  return;
               }

               try {
                  byte[] bytes = PublicSchematicManager.readFileBytes(player, text);
                  if (bytes == null) {
                     throw new IOException("Файл недоступний");
                  }

                  LiveSchematic liveSchematic = LiveSchematic.load(publicEntry.name, bytes, ModConfig.liveMaxBlocks);
                  long value2 = liveSchematic.estimatedMemory;

                  for (LiveCollaboration.Room room2 : rooms.values()) {
                     value2 += room2.schematic.estimatedMemory;
                  }

                  if (value2 > 134217728L) {
                     throw new IOException("Ліміт оперативної пам'яті спільних сесій");
                  }

                  DraftJournal journal = new DraftJournal(net.minecraft.server.MinecraftServer.getServer().getFile("ansautobuilder_public"), publicEntry.id + ":" + publicEntry.revision);
                  journal.restore(liveSchematic.grid);
                  liveSchematic.grid.journal = journal;
                  room = new LiveCollaboration.Room(text, liveSchematic, publicEntry);
                  rooms.put(text, room);
               } catch (RuntimeException | IOException ex) {
                  error(player, text, ex.getMessage() == null ? "Не вдалося відкрити схему" : ex.getMessage());
                  return;
               }
            }

            if (room.viewers.size() >= ModConfig.liveMaxMembers && !room.viewers.containsKey(uuid)) {
               error(player, text, "Сесія заповнена");
            } else {
               for (LiveCollaboration.Room room2 : new ArrayList<>(rooms.values())) {
                  if (room2 != room) {
                     leave(player, room2.id, value);
                  }
               }

               room.viewers.put(uuid, new LiveCollaboration.Viewer(player, editor(room, player)));
               room.emptySince = 0L;
               snapshot(room, player, value, true);
               presence(room);
            }
         }
      }
   }

   public static synchronized void action(EntityPlayerMP player, PacketLiveAction packetLiveAction) {
      if (player != null && connected(player)) {
         if (!ModConfig.enableLiveCollaboration) {
            error(player, packetLiveAction.id, "Live Collaboration вимкнено");
         } else {
            long value = System.currentTimeMillis();
            if (packetLiveAction.action == 0) {
               join(player, packetLiveAction.id, value);
            } else if (packetLiveAction.action == 1) {
               leave(player, packetLiveAction.id, value);
            } else {
               LiveCollaboration.Room room = rooms.get(packetLiveAction.id);
               if (room != null && refresh(room, value)) {
                  LiveCollaboration.Viewer viewer = room.viewers.get(player.getUniqueID());
                  if (viewer == null || viewer.player != player || !member(room, player)) {
                     error(player, packetLiveAction.id, "Потрібне підключення до сесії");
                  } else if (packetLiveAction.action == 2) {
                     snapshot(room, player, value, false);
                  } else if (!editor(room, player)) {
                     notice(room, player, "Режим перегляду");
                  } else if (packetLiveAction.version != room.schematic.grid.version()) {
                     notice(room, player, "Конфлікт версій: синхронізація");
                     snapshot(room, player, value, false);
                  } else {
                     if (packetLiveAction.action == 3) {
                        if (!viewer.edits.allow(ModConfig.liveEditsPerSecond, value) || !room.edits.allow(100, value)) {
                           notice(room, player, "Ліміт операцій");
                           return;
                        }

                        try {
                           if (packetLiveAction.meta < 0 || packetLiveAction.meta > 15 || packetLiveAction.blockId < 0 || packetLiveAction.blockId > 65535) throw new IOException("Недопустимий блок або метадані");
                           Block block = Block.getBlockById(packetLiveAction.blockId);
                           if (block == null
                              || Block.getIdFromBlock(block) != packetLiveAction.blockId
                              || packetLiveAction.blockId != 0 && block == Blocks.air
                              || block.hasTileEntity(packetLiveAction.meta)) {
                              throw new IOException("TileEntity або невідомий блок недоступний");
                           }

                           room.schematic.grid.set(packetLiveAction.version, packetLiveAction.x, packetLiveAction.y, packetLiveAction.z, packetLiveAction.blockId << 4 | packetLiveAction.meta);

                           for (LiveCollaboration.Viewer viewer2 : room.viewers.values()) {
                              PacketLiveState packetLiveState = packet(room, 3, editor(room, viewer2.player), player.getUniqueID().toString());
                              packetLiveState.x = packetLiveAction.x;
                              packetLiveState.y = packetLiveAction.y;
                              packetLiveState.z = packetLiveAction.z;
                              packetLiveState.blockId = packetLiveAction.blockId;
                              packetLiveState.meta = packetLiveAction.meta;
                              send(viewer2.player, packetLiveState);
                           }
                        } catch (RuntimeException | IOException ex2) {
                           notice(room, player, ex2.getMessage() == null ? "Некоректна операція" : ex2.getMessage());
                        }
                     } else if (packetLiveAction.action == 4) {
                        if (activityAt.containsKey(player.getUniqueID()) && value - activityAt.get(player.getUniqueID()) < 1500L) {
                           notice(room, player, "Зачекайте перед збереженням");
                           return;
                        }

                        activityAt.put(player.getUniqueID(), value);

                        try {
                           if (room.schematic.grid.version() == 0L) {
                              throw new IOException("Немає змін для збереження");
                           }

                           PublicSchematicManager.liveSave(player, room.id, room.schematic.save());
                           try { room.schematic.grid.journal.committed(); } catch (IOException ex) { System.err.println("[ANS] " + ex); }
                           ArrayList<Viewer> list = new ArrayList<>(room.viewers.values());
                           close(room, "Збережено нову версію. Оновіть бібліотеку.");

                           for (LiveCollaboration.Viewer viewer2 : list) {
                              PacketHandler.INSTANCE
                                 .sendTo(
                                    new PacketPublicListResponse(PublicSchematicManager.isAdmin(viewer2.player), PublicSchematicManager.listEntries(viewer2.player)),
                                    viewer2.player
                                 );
                           }
                        } catch (RuntimeException | IOException ex2) {
                           notice(room, player, ex2.getMessage() == null ? "Не вдалося зберегти" : ex2.getMessage());
                        }
                     }
                  }
               } else {
                  error(player, packetLiveAction.id, "Сесія закрита");
               }
            }
         }
      }
   }

   public static synchronized void tick() {
      long tick = System.currentTimeMillis();
      if (tick - lastTick >= 1000L) {
         lastTick = tick;
         if (!ModConfig.enableLiveCollaboration) {
            for (LiveCollaboration.Room room : new ArrayList<>(rooms.values())) {
               close(room, "Live Collaboration вимкнено");
            }
         } else {
            for (LiveCollaboration.Room room : new ArrayList<>(rooms.values())) {
               refresh(room, tick);
            }

            synchronized (inbound) {
               inbound.values().removeIf(element -> tick / 1000L - element.second > 120L);
               controls.values().removeIf(element -> tick / 1000L - element.second > 120L);
            }

            activityAt.values().removeIf(element -> tick - element > 300000L);
            snapshotAt.values().removeIf(element -> tick - element > 300000L);
         }
      }
   }

   public static synchronized void forget(UUID uuid) {
      long emptySince = System.currentTimeMillis();

      for (LiveCollaboration.Room room : new ArrayList<>(rooms.values())) {
         if (room.viewers.remove(uuid) != null) {
            if (room.viewers.isEmpty()) {
               if (room.schematic.grid.version() == 0L) {
                  rooms.remove(room.id);
               } else {
                  room.emptySince = emptySince;
               }
            } else if (refresh(room, emptySince)) {
               presence(room);
            }
         }
      }

      synchronized (inbound) {
         inbound.remove(uuid);
         controls.remove(uuid);
      }

      activityAt.remove(uuid);
      snapshotAt.remove(uuid);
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

      boolean allow(int value, long value2) {
         long second = value2 / 1000L;
         if (this.second != second) {
            this.second = second;
            this.count = 0;
         }

         return ++this.count <= value;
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

      Room(String id, LiveSchematic schematic, PublicSchematicManager.PublicEntry acl) {
         this.id = id;
         this.schematic = schematic;
         this.acl = acl;
         this.epoch = PublicSchematicManager.liveEpoch();
      }
   }

   private static class Viewer {
      final EntityPlayerMP player;
      final LiveCollaboration.Rate edits = new LiveCollaboration.Rate();
      boolean canEdit;

      Viewer(EntityPlayerMP player, boolean canEdit) {
         this.player = player;
         this.canEdit = canEdit;
      }
   }
}

