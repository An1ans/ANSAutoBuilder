package com.ans.autobuilder.server;

import cpw.mods.fml.common.FMLLog;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.zip.CRC32;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;

public final class PublicSchematicManager {
   public static final String[] CATEGORIES = new String[]{
      "Бази та Будинки",
      "Механізми та Заводи",
      "Ферми",
      "Енергетика (AE2 / GT)",
      "Декор та Ландшафт",
      "Замки та Вежі",
      "Транспорт та Портали",
      "Піксель-арт",
      "Інші"
   };
   public static final int PUBLIC = 0;
   public static final int PRIVATE = 1;
   public static final int TEAM = 2;
   public static final int MAX_MEMBERS = 16;
   public static final int MAX_COMMENTS = 8;
   public static final int MAX_ENTRIES = 512;
   public static final int MAX_OWNER_ENTRIES = 64;
   public static final long MAX_LIBRARY_BYTES = 536870912L;
   public static final long MAX_OWNER_BYTES = 67108864L;
   public static final int MAX_FILE = 4194304;
   private static final long UPLOAD_TTL = 120000L;
   private static final int MAX_UPLOADS = 8;
   private static final Map<UUID, PublicSchematicManager.Upload> transfers = new HashMap<>();
   private static final Map<UUID, Long> lastPreview = new HashMap<>();
   private static final Map<UUID, Long> lastDownload = new HashMap<>();
   private static final Map<UUID, Long> lastList = new HashMap<>();
   private static final Map<UUID, Long> lastPost = new HashMap<>();
   private static long changes;
   private static final long BYTE_WINDOW = 60000L;
   private static final long WINDOW_BYTES = 33554432L;
   private static final Map<UUID, long[]> sentBytes = new HashMap<>();
   /** File path to length and checksum of the content that already passed SchematicGuard. */
   private static final Map<String, String> validated = new HashMap<>();

   private PublicSchematicManager() {
   }

   public static synchronized long liveEpoch() {
      return changes;
   }

   public static synchronized PublicSchematicManager.PublicEntry liveHead(String text) {
      if (!validId(text)) {
         return null;
      } else {
         try {
            PublicSchematicManager.Store store = new PublicSchematicManager.Store(getStorageDir());
            List<PublicSchematicManager.PublicEntry> list = store.entries();

            for (PublicSchematicManager.PublicEntry publicEntry : list) {
               if (publicEntry.id.equals(text) && head(list, publicEntry.projectId) == publicEntry) {
                  return publicEntry;
               }
            }

            return null;
         } catch (IOException ex) {
            warning(ex);
            return null;
         }
      }
   }

   public static synchronized String liveSave(EntityPlayerMP player, String text, byte[] bytes) throws IOException {
      PublicSchematicManager.PublicEntry publicEntry = liveHead(text);
      if (player != null && publicEntry != null && canEdit(publicEntry, player.getUniqueID(), isAdmin(player))) {
         PublicSchematicManager.PublicEntry publicEntry2 = new PublicSchematicManager.Store(getStorageDir())
            .publish(player.getUniqueID(), isAdmin(player), player.getCommandSenderName(), publicEntry.name, publicEntry.category, publicEntry.visibility, publicEntry.members, bytes, text);
         changes++;
         return publicEntry2.id;
      } else {
         throw new IOException("Версія більше недоступна для редагування");
      }
   }

   private static File getStorageDir() {
      MinecraftServer server = MinecraftServer.getServer();
      return server != null ? server.getFile("ansautobuilder_public") : new File("ansautobuilder_public");
   }

   public static boolean isAdmin(EntityPlayerMP player) {
      MinecraftServer server = MinecraftServer.getServer();
      return player != null && server != null && server.getConfigurationManager() != null && server.getConfigurationManager().func_152596_g(player.getGameProfile());
   }

   public static boolean validId(String text) {
      return text != null && text.matches("[0-9a-f]{16}|[0-9a-f]{32}");
   }

   public static boolean owner(PublicSchematicManager.PublicEntry publicEntry, UUID uuid, boolean flag) {
      return publicEntry != null && uuid != null && (flag || uuid.toString().equals(publicEntry.authorUuid));
   }

   public static boolean canRead(PublicSchematicManager.PublicEntry publicEntry, UUID uuid, boolean flag) {
      return publicEntry != null
         && uuid != null
         && (publicEntry.visibility == 0 || owner(publicEntry, uuid, flag) || publicEntry.visibility == 2 && Arrays.asList(publicEntry.members).contains(uuid.toString()));
   }

   public static boolean canEdit(PublicSchematicManager.PublicEntry publicEntry, UUID uuid, boolean flag) {
      return publicEntry != null
         && uuid != null
         && (
            owner(publicEntry, uuid, flag)
               || publicEntry.visibility == 2 && Arrays.asList(publicEntry.members).contains(uuid.toString()) && Arrays.asList(publicEntry.editors).contains(uuid.toString())
         );
   }

   private static String project(String text, String text2) {
      return UUID.nameUUIDFromBytes((text + "\n" + text2.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
   }

   private static PublicSchematicManager.PublicEntry head(List<PublicSchematicManager.PublicEntry> list, String text) {
      PublicSchematicManager.PublicEntry publicEntry = null;

      for (PublicSchematicManager.PublicEntry publicEntry2 : list) {
         if (publicEntry2.projectId.equals(text)
            && (
               publicEntry == null
                  || publicEntry2.revision > publicEntry.revision
                  || publicEntry2.revision == publicEntry.revision
                     && (publicEntry2.publishedAt > publicEntry.publishedAt || publicEntry2.publishedAt == publicEntry.publishedAt && publicEntry2.id.compareTo(publicEntry.id) > 0)
            )) {
            publicEntry = publicEntry2;
         }
      }

      return publicEntry;
   }

   public static String visibilityName(int value) {
      return value == 1 ? "Приватна" : (value == 2 ? "Команда" : "Публічна");
   }

   public static String plain(String text, int value) {
      if (text == null) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder();

         for (int i = 0; i < text.length() && stringBuilder.length() < value; i++) {
            char ch = text.charAt(i);
            if (ch == 167) {
               i++;
            } else if (!Character.isISOControl(ch) && !Character.isSurrogate(ch)) {
               stringBuilder.append(ch);
            }
         }

         return stringBuilder.toString().trim();
      }
   }

   private static String category(String text) {
      return Arrays.asList(CATEGORIES).contains(text) ? text : "Інші";
   }

   private static boolean validVisibility(int value) {
      return value >= 0 && value <= 2;
   }

   private static String[] normalizeMembers(String text) throws IOException {
      if (text != null && !text.trim().isEmpty()) {
         if (text.length() > 700) {
            throw new IOException("Забагато учасників");
         } else {
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet<>();
            MinecraftServer server = MinecraftServer.getServer();

            for (String text2 : text.split("[,;\\s]+")) {
               if (!text2.isEmpty()) {
                  try {
                     linkedHashSet.add(UUID.fromString(text2).toString());
                  } catch (IllegalArgumentException ex) {
                     EntityPlayerMP player = null;
                     if (server != null && server.getConfigurationManager() != null) {
                        for (Object value : server.getConfigurationManager().playerEntityList) {
                           if (value instanceof EntityPlayerMP) {
                              EntityPlayerMP player2 = (EntityPlayerMP)value;
                              if (player2.getCommandSenderName().equalsIgnoreCase(text2)) {
                                 player = player2;
                                 break;
                              }
                           }
                        }
                     }

                     if (player == null) {
                        throw new IOException("Гравець " + plain(text2, 32) + " не в мережі. Використайте UUID");
                     }

                     linkedHashSet.add(player.getUniqueID().toString());
                  }

                  if (linkedHashSet.size() > 16) {
                     throw new IOException("Максимум 16 учасників");
                  }
               }
            }

            return linkedHashSet.toArray(new String[0]);
         }
      } else {
         return new String[0];
      }
   }

   private static void prune(long value) {
      transfers.entrySet().removeIf(element -> value - element.getValue().last > 120000L || value - element.getValue().started > 300000L);
      lastPreview.values().removeIf(element -> value - element > 120000L);
      lastDownload.values().removeIf(element -> value - element > 120000L);
      lastList.values().removeIf(element -> value - element > 120000L);
      lastPost.values().removeIf(element -> value - element > 120000L);
   }

   private static boolean rate(Map<UUID, Long> map, UUID uuid, long value) {
      long value2 = System.currentTimeMillis();
      prune(value2);
      Long value3 = (Long)map.get(uuid);
      if (value3 != null && value2 - value3 < value) {
         return false;
      } else {
         map.put(uuid, value2);
         return true;
      }
   }

   public static synchronized boolean allowList(EntityPlayerMP player) {
      return player != null && rate(lastList, player.getUniqueID(), 500L);
   }

   public static synchronized boolean allowDownload(EntityPlayerMP player, boolean flag) {
      return player != null && rate(flag ? lastPreview : lastDownload, player.getUniqueID(), flag ? 750L : 2000L);
   }

   /** Per-player download/preview volume in a fixed window; kept across relog on purpose. */
   public static synchronized boolean allowBytes(UUID uuid, long bytes, long now) {
      sentBytes.values().removeIf(window -> now - window[0] >= BYTE_WINDOW);
      long[] window = sentBytes.computeIfAbsent(uuid, k -> new long[]{now, 0L});
      if (window[1] + bytes > WINDOW_BYTES) {
         return false;
      }

      window[1] += bytes;
      return true;
   }

   public static synchronized void forget(UUID uuid) {
      transfers.remove(uuid);
      lastList.remove(uuid);
      lastPreview.remove(uuid);
      lastDownload.remove(uuid);
      lastPost.remove(uuid);
   }

   public static synchronized void resetTransfers() {
      transfers.clear();
      lastList.clear();
      lastPreview.clear();
      lastDownload.clear();
      lastPost.clear();
      changes++;
   }

   private static void warning(Exception ex) {
      FMLLog.warning("[ANS] Shared library IO failed: %s", new Object[]{ex.getClass().getSimpleName()});
   }

   public static synchronized List<PublicSchematicManager.PublicEntry> listEntries(EntityPlayerMP player) {
      if (player == null) {
         return Collections.emptyList();
      } else {
         try {
            UUID uuid = player.getUniqueID();
            boolean flag = isAdmin(player);
            List<PublicSchematicManager.PublicEntry> list = new PublicSchematicManager.Store(getStorageDir()).visible(uuid, flag);

            for (PublicSchematicManager.PublicEntry publicEntry : list) {
               if (!owner(publicEntry, uuid, flag)) {
                  publicEntry.members = new String[0];
                  publicEntry.editors = new String[0];
               }
            }

            return list;
         } catch (IOException ex) {
            warning(ex);
            return Collections.emptyList();
         }
      }
   }

   public static synchronized String receiveUploadChunk(
      EntityPlayerMP player, String text, String text2, boolean flag, boolean flag2, byte[] bytes, int value, String text3, String text4
   ) {
      if (player == null) {
         return "Помилка гравця";
      } else {
         UUID uuid = player.getUniqueID();
         long last = System.currentTimeMillis();
         prune(last);

         try {
            if (bytes != null && bytes.length != 0 && bytes.length <= 65536) {
               if (flag) {
                  String text5 = SchematicGuard.validateFilename(text);
                  if (text5 != null) {
                     throw new IOException(text5);
                  }

                  if (!validVisibility(value)) {
                     throw new IOException("Недійсний доступ");
                  }

                  if (text4 == null || !text4.isEmpty() && !validId(text4)) {
                     throw new IOException("Недійсна базова версія");
                  }

                  if (!transfers.containsKey(uuid) && transfers.size() >= 8) {
                     throw new IOException("Забагато активних завантажень");
                  }

                  if (!rate(lastPost, uuid, 1500L)) {
                     throw new IOException("Зачекайте перед новою публікацією");
                  }

                  String[] texts = text4.isEmpty() && value == 2 ? normalizeMembers(text3) : new String[0];
                  if (text4.isEmpty() && value == 2 && texts.length == 0) {
                     throw new IOException("Додайте учасника або оберіть приватний доступ");
                  }

                  transfers.put(uuid, new PublicSchematicManager.Upload(text, category(text2), value, texts, text4));
               }

               PublicSchematicManager.Upload upload = transfers.get(uuid);
               if (upload == null) {
                  throw new IOException("Завантаження не розпочато або прострочено");
               } else if (!upload.name.equals(text) || !upload.category.equals(category(text2)) || !upload.base.equals(text4)) {
                  throw new IOException("Метадані завантаження змінилися");
               } else if (bytes.length > 4194304 - upload.bytes.size()) {
                  throw new IOException("Максимальний розмір файлу 4 МБ");
               } else {
                  upload.bytes.write(bytes);
                  upload.last = last;
                  if (flag2) {
                     transfers.remove(uuid);
                     new PublicSchematicManager.Store(getStorageDir())
                        .publish(
                           uuid,
                           isAdmin(player),
                           player.getCommandSenderName(),
                           upload.name,
                           upload.category,
                           upload.visibility,
                           upload.members,
                           upload.bytes.toByteArray(),
                           upload.base
                        );
                     changes++;
                  }

                  return null;
               }
            } else {
               throw new IOException("Недійсна частина файлу");
            }
         } catch (IOException ex) {
            transfers.remove(uuid);
            return plain(ex.getMessage(), 160);
         }
      }
   }

   public static synchronized PublicSchematicManager.PublicEntry findById(EntityPlayerMP player, String text) {
      if (player != null && validId(text)) {
         try {
            PublicSchematicManager.PublicEntry publicEntry = new PublicSchematicManager.Store(getStorageDir()).find(text);
            return canRead(publicEntry, player.getUniqueID(), isAdmin(player)) ? publicEntry : null;
         } catch (IOException ex) {
            warning(ex);
            return null;
         }
      } else {
         return null;
      }
   }

   public static synchronized byte[] readFileBytes(EntityPlayerMP player, String text) {
      try {
         return player == null ? null : new PublicSchematicManager.Store(getStorageDir()).read(player.getUniqueID(), isAdmin(player), text);
      } catch (IOException ex) {
         warning(ex);
         return null;
      }
   }

   public static synchronized boolean deleteEntry(EntityPlayerMP player, String text) {
      try {
         boolean flag = player != null && new PublicSchematicManager.Store(getStorageDir()).delete(player.getUniqueID(), isAdmin(player), text);
         if (flag) {
            changes++;
         }

         return flag;
      } catch (IOException ex) {
         warning(ex);
         return false;
      }
   }

   public static synchronized String comment(EntityPlayerMP player, String text, String text2) {
      if (player == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, player.getUniqueID(), 1500L)) {
         return "Зачекайте перед коментарем";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir()).comment(player.getUniqueID(), isAdmin(player), player.getCommandSenderName(), text, text2);
            return null;
         } catch (IOException ex) {
            return plain(ex.getMessage(), 160);
         }
      }
   }

   public static synchronized String setAccess(EntityPlayerMP player, String text, int value, String text2) {
      if (player == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, player.getUniqueID(), 1500L)) {
         return "Зачекайте перед зміною доступу";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir())
               .access(player.getUniqueID(), isAdmin(player), text, value, value == 2 ? normalizeMembers(text2) : new String[0]);
            changes++;
            return null;
         } catch (IOException ex) {
            return plain(ex.getMessage(), 160);
         }
      }
   }

   public static synchronized String setEditors(EntityPlayerMP player, String text, String text2) {
      if (player == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, player.getUniqueID(), 1500L)) {
         return "Зачекайте перед зміною доступу";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir()).editors(player.getUniqueID(), isAdmin(player), text, normalizeMembers(text2));
            changes++;
            return null;
         } catch (IOException ex) {
            return plain(ex.getMessage(), 160);
         }
      }
   }

   public static synchronized String diagnostics(EntityPlayerMP player) {
      if (player == null) {
         return "Помилка гравця";
      } else if (!rate(lastList, player.getUniqueID(), 1500L)) {
         return "Зачекайте";
      } else {
         try {
            return new PublicSchematicManager.Store(getStorageDir()).usage(player.getUniqueID(), isAdmin(player));
         } catch (IOException ex) {
            return "Індекс бібліотеки недоступний";
         }
      }
   }

   public static final class Comment {
      public final String author;
      public final String text;
      public final long time;

      public Comment(String author, String text, long time) {
         this.author = author;
         this.text = text;
         this.time = time;
      }
   }

   public static class PublicEntry {
      public String id = "";
      public String name = "";
      public String category = "";
      public String authorName = "";
      public String authorUuid = "";
      public long publishedAt;
      public int sizeBytes;
      public int revision = 1;
      public int visibility = 0;
      public String[] members = new String[0];
      public String[] editors = new String[0];
      public String projectId = "";
      public String previousId = "";
      public String updatedBy = "";
      /** Whose quota this version counts against. */
      public String uploaderUuid = "";
      public boolean head;
      public boolean canEdit;
      public List<PublicSchematicManager.Comment> comments = new ArrayList<>();
   }

   public static final class Store {
      final File dir;

      public Store(File dir) {
         this.dir = dir;
      }

      private File bin(String text) throws IOException {
         if (!PublicSchematicManager.validId(text)) {
            throw new IOException("Невідомий ID");
         } else {
            File file = new File(this.dir, text + ".bin");
            if (!this.dir.getCanonicalFile().equals(file.getCanonicalFile().getParentFile())) {
               throw new IOException("Недійсний шлях");
            } else {
               return file;
            }
         }
      }

      private File idx() {
         return new File(this.dir, "index.dat");
      }

      private List<PublicSchematicManager.PublicEntry> entries() throws IOException {
         ArrayList<PublicSchematicManager.PublicEntry> list = new ArrayList<>();
         if (!this.idx().exists()) {
            return list;
         } else if (this.idx().length() > 8388608L) {
            throw new IOException("Занадто великий індекс");
         } else {
            FileInputStream fileInputStream = new FileInputStream(this.idx());

            NBTTagCompound tag;
            try {
               tag = CompressedStreamTools.readCompressed(fileInputStream);
            } catch (Throwable ex) {
               try {
                  fileInputStream.close();
               } catch (Throwable ex2) {
                  ex.addSuppressed(ex2);
               }

               throw ex;
            }

            fileInputStream.close();
            NBTTagList tagList = tag.getTagList("entries", 10);
            if (tagList.tagCount() > 8192) {
               throw new IOException("Занадто багато записів");
            } else {
               HashSet set = new HashSet();

               for (int i = 0; i < tagList.tagCount(); i++) {
                  NBTTagCompound compoundTagAt = tagList.getCompoundTagAt(i);
                  PublicSchematicManager.PublicEntry publicEntry = new PublicSchematicManager.PublicEntry();
                  publicEntry.id = compoundTagAt.getString("id");
                  if (!PublicSchematicManager.validId(publicEntry.id) || !set.add(publicEntry.id)) {
                     throw new IOException("Недійсний індекс");
                  }

                  publicEntry.name = PublicSchematicManager.plain(compoundTagAt.getString("name"), 100);
                  publicEntry.category = PublicSchematicManager.category(compoundTagAt.getString("category"));
                  publicEntry.authorName = PublicSchematicManager.plain(compoundTagAt.getString("authorName"), 32);
                  publicEntry.authorUuid = compoundTagAt.getString("authorUuid");
                  publicEntry.uploaderUuid = compoundTagAt.getString("uploaderUuid");
                  if (publicEntry.uploaderUuid.isEmpty()) {
                     publicEntry.uploaderUuid = publicEntry.authorUuid;
                  }

                  publicEntry.publishedAt = compoundTagAt.getLong("publishedAt");
                  publicEntry.sizeBytes = compoundTagAt.getInteger("sizeBytes");
                  publicEntry.revision = Math.max(1, compoundTagAt.getInteger("revision"));
                  publicEntry.visibility = compoundTagAt.hasKey("visibility") ? compoundTagAt.getInteger("visibility") : 0;
                  if (!PublicSchematicManager.validVisibility(publicEntry.visibility)) {
                     publicEntry.visibility = 1;
                  }

                  NBTTagList list2 = compoundTagAt.getTagList("members", 8);
                  ArrayList<String> list3 = new ArrayList<>();

                  for (int j = 0; j < Math.min(16, list2.tagCount()); j++) {
                     try {
                        list3.add(UUID.fromString(list2.getStringTagAt(j)).toString());
                     } catch (IllegalArgumentException ex) {
                     }
                  }

                  publicEntry.members = list3.toArray(new String[0]);
                  publicEntry.projectId = compoundTagAt.getString("projectId");
                  if (!PublicSchematicManager.validId(publicEntry.projectId)) {
                     publicEntry.projectId = PublicSchematicManager.project(publicEntry.authorUuid, publicEntry.name);
                  }

                  publicEntry.previousId = compoundTagAt.getString("previousId");
                  if (!PublicSchematicManager.validId(publicEntry.previousId)) {
                     publicEntry.previousId = "";
                  }

                  publicEntry.updatedBy = PublicSchematicManager.plain(compoundTagAt.getString("updatedBy"), 32);
                  if (publicEntry.updatedBy.isEmpty()) {
                     publicEntry.updatedBy = publicEntry.authorName;
                  }

                  NBTTagList list4 = compoundTagAt.getTagList("editors", 8);
                  ArrayList<String> list5 = new ArrayList<>();

                  for (int j = 0; j < Math.min(16, list4.tagCount()); j++) {
                     if (publicEntry.visibility == 2 && list3.contains(list4.getStringTagAt(j))) {
                        list5.add(list4.getStringTagAt(j));
                     }
                  }

                  publicEntry.editors = list5.toArray(new String[0]);
                  NBTTagList list6 = compoundTagAt.getTagList("comments", 10);

                  for (int j = 0; j < Math.min(8, list6.tagCount()); j++) {
                     NBTTagCompound tag2 = list6.getCompoundTagAt(j);
                     publicEntry.comments
                        .add(
                           new PublicSchematicManager.Comment(
                              PublicSchematicManager.plain(tag2.getString("author"), 32),
                              PublicSchematicManager.plain(tag2.getString("text"), 180),
                              tag2.getLong("time")
                           )
                        );
                  }

                  if (this.bin(publicEntry.id).isFile()) {
                     publicEntry.sizeBytes = (int)Math.min(2147483647L, this.bin(publicEntry.id).length());
                     list.add(publicEntry);
                  }
               }

               list.sort(Comparator.<PublicSchematicManager.PublicEntry>comparingLong(element -> element.publishedAt).reversed());
               return list;
            }
         }
      }

      private static void replace(Path path, Path path2) throws IOException {
         try {
            Files.move(path, path2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException ex) {
            Files.move(path, path2, StandardCopyOption.REPLACE_EXISTING);
         }
      }

      private void save(List<PublicSchematicManager.PublicEntry> list) throws IOException {
         Files.createDirectories(this.dir.toPath());
         NBTTagCompound tag = new NBTTagCompound();
         NBTTagList list2 = new NBTTagList();

         for (PublicSchematicManager.PublicEntry publicEntry : list) {
            NBTTagCompound tag2 = new NBTTagCompound();
            tag2.setString("id", publicEntry.id);
            tag2.setString("name", publicEntry.name);
            tag2.setString("category", publicEntry.category);
            tag2.setString("authorName", publicEntry.authorName);
            tag2.setString("authorUuid", publicEntry.authorUuid);
            tag2.setString("uploaderUuid", publicEntry.uploaderUuid);
            tag2.setLong("publishedAt", publicEntry.publishedAt);
            tag2.setInteger("sizeBytes", publicEntry.sizeBytes);
            tag2.setInteger("revision", publicEntry.revision);
            tag2.setInteger("visibility", publicEntry.visibility);
            NBTTagList list3 = new NBTTagList();

            for (String text : publicEntry.members) {
               list3.appendTag(new NBTTagString(text));
            }

            tag2.setTag("members", list3);
            tag2.setString("projectId", publicEntry.projectId);
            tag2.setString("previousId", publicEntry.previousId);
            tag2.setString("updatedBy", publicEntry.updatedBy);
            NBTTagList list4 = new NBTTagList();

            for (String text : publicEntry.editors) {
               list4.appendTag(new NBTTagString(text));
            }

            tag2.setTag("editors", list4);
            NBTTagList list5 = new NBTTagList();

            for (PublicSchematicManager.Comment comment : publicEntry.comments) {
               NBTTagCompound tag3 = new NBTTagCompound();
               tag3.setString("author", comment.author);
               tag3.setString("text", comment.text);
               tag3.setLong("time", comment.time);
               list5.appendTag(tag3);
            }

            tag2.setTag("comments", list5);
            list2.appendTag(tag2);
         }

         tag.setTag("entries", list2);
         Path path = Files.createTempFile(this.dir.toPath(), "index", ".tmp");

         try {
            OutputStream out = Files.newOutputStream(path);

            try {
               CompressedStreamTools.writeCompressed(tag, out);
            } catch (Throwable ex) {
               if (out != null) {
                  try {
                     out.close();
                  } catch (Throwable ex2) {
                     ex.addSuppressed(ex2);
                  }
               }

               throw ex;
            }

            if (out != null) {
               out.close();
            }

            replace(path, this.idx().toPath());
         } finally {
            Files.deleteIfExists(path);
         }
      }

      public List<PublicSchematicManager.PublicEntry> visible(UUID uuid, boolean flag) throws IOException {
         List<PublicSchematicManager.PublicEntry> list = this.entries();

         for (PublicSchematicManager.PublicEntry publicEntry : list) {
            publicEntry.head = PublicSchematicManager.head(list, publicEntry.projectId) == publicEntry;
            publicEntry.canEdit = publicEntry.head && PublicSchematicManager.canEdit(publicEntry, uuid, flag);
         }

         list.removeIf(element -> !PublicSchematicManager.canRead(element, uuid, flag));
         return list;
      }

      public PublicSchematicManager.PublicEntry find(String text) throws IOException {
         if (!PublicSchematicManager.validId(text)) {
            return null;
         } else {
            for (PublicSchematicManager.PublicEntry publicEntry : this.entries()) {
               if (text.equals(publicEntry.id)) {
                  return publicEntry;
               }
            }

            return null;
         }
      }

      public PublicSchematicManager.PublicEntry publish(UUID uuid, String text, String text2, String text3, int value, String[] texts, byte[] bytes) throws IOException {
         return this.publish(uuid, false, text, text2, text3, value, texts, bytes, "");
      }

      public PublicSchematicManager.PublicEntry publish(
         UUID uuid, boolean flag, String text, String name, String text2, int visibility, String[] texts, byte[] bytes, String previousId
      ) throws IOException {
         if (uuid != null && previousId != null && (previousId.isEmpty() || PublicSchematicManager.validId(previousId))) {
            List<PublicSchematicManager.PublicEntry> list = this.entries();
            PublicSchematicManager.PublicEntry publicEntry = null;
            String projectId = PublicSchematicManager.project(uuid.toString(), name == null ? "" : name);
            if (previousId.isEmpty()) {
               if (PublicSchematicManager.head(list, projectId) != null) {
                  throw new IOException("Проєкт вже існує. Виберіть поточну версію та натисніть Нова версія.");
               }
            } else {
               Iterator iterator = list.iterator();

               while (true) {
                  if (iterator.hasNext()) {
                     PublicSchematicManager.PublicEntry publicEntry2 = (PublicSchematicManager.PublicEntry)iterator.next();
                     if (!publicEntry2.id.equals(previousId)) {
                        continue;
                     }

                     publicEntry = publicEntry2;
                  }

                  if (!PublicSchematicManager.canEdit(publicEntry, uuid, flag)) {
                     throw new IOException("Недоступна версія або немає прав редактора");
                  }

                  if (PublicSchematicManager.head(list, publicEntry.projectId) != publicEntry) {
                     throw new IOException("Конфлікт: існує новіша версія. Оновіть бібліотеку.");
                  }

                  projectId = publicEntry.projectId;
                  if (name == null || !name.substring(name.lastIndexOf(46) + 1).equalsIgnoreCase(publicEntry.name.substring(publicEntry.name.lastIndexOf(46) + 1))) {
                     throw new IOException("Формат нової версії має збігатися з базовою");
                  }

                  SchematicGuard.validate(name, bytes);
                  name = publicEntry.name;
                  text2 = publicEntry.category;
                  visibility = publicEntry.visibility;
                  texts = (String[])publicEntry.members.clone();
                  break;
               }
            }

            if (PublicSchematicManager.validVisibility(visibility) && texts != null && texts.length <= 16 && (visibility != 2 || texts.length != 0)) {
               if (visibility != 2) {
                  texts = new String[0];
               }

               for (String text3 : texts) {
                  try {
                     UUID.fromString(text3);
                  } catch (IllegalArgumentException ex) {
                     throw new IOException("Недійсний UUID");
                  }
               }

               SchematicGuard.validate(name, bytes);
               long value = 0L;
               long value2 = 0L;
               int index = 0;
               String authorUuid = publicEntry == null ? uuid.toString() : publicEntry.authorUuid;

               for (PublicSchematicManager.PublicEntry publicEntry2 : list) {
                  long value3 = this.bin(publicEntry2.id).length();
                  value2 += value3;
                  if (publicEntry2.uploaderUuid.equals(uuid.toString())) {
                     value += value3;
                     index++;
                  }
               }

               value2 += this.orphanBytes(list);
               if (list.size() >= 512 || value2 + bytes.length > 536870912L) {
                  throw new IOException("Ліміт серверної бібліотеки вичерпано");
               } else if (index < 64 && value + bytes.length <= 67108864L) {
                  PublicSchematicManager.PublicEntry publicEntry2 = new PublicSchematicManager.PublicEntry();
                  publicEntry2.id = UUID.randomUUID().toString().replace("-", "");
                  publicEntry2.name = name;
                  publicEntry2.category = PublicSchematicManager.category(text2);
                  publicEntry2.authorName = publicEntry == null ? PublicSchematicManager.plain(text, 32) : publicEntry.authorName;
                  publicEntry2.authorUuid = authorUuid;
                  publicEntry2.uploaderUuid = uuid.toString();
                  publicEntry2.publishedAt = System.currentTimeMillis();
                  publicEntry2.sizeBytes = bytes.length;
                  publicEntry2.revision = publicEntry == null ? 1 : publicEntry.revision + 1;
                  publicEntry2.visibility = visibility;
                  publicEntry2.members = (String[])texts.clone();
                  publicEntry2.projectId = projectId;
                  publicEntry2.previousId = previousId;
                  publicEntry2.updatedBy = PublicSchematicManager.plain(text, 32);
                  publicEntry2.editors = publicEntry == null ? new String[0] : (String[])publicEntry.editors.clone();
                  Files.createDirectories(this.dir.toPath());
                  Path path = this.bin(publicEntry2.id).toPath();
                  boolean flag2 = false;

                  try {
                     OutputStream out = Files.newOutputStream(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);

                     try {
                        flag2 = true;
                        out.write(bytes);
                     } catch (Throwable ex) {
                        if (out != null) {
                           try {
                              out.close();
                           } catch (Throwable ex2) {
                              ex.addSuppressed(ex2);
                           }
                        }

                        throw ex;
                     }

                     if (out != null) {
                        out.close();
                     }

                     list.add(publicEntry2);
                     this.save(list);
                     if (publicEntry != null) {
                        this.dropDraft(publicEntry);
                     }

                     return publicEntry2;
                  } catch (IOException ex) {
                     if (flag2) {
                        Files.deleteIfExists(path);
                     }

                     throw ex;
                  }
               } else {
                  throw new IOException("Ліміт автора: 64 версії / 64 МБ");
               }
            } else {
               throw new IOException("Недійсний доступ");
            }
         } else {
            throw new IOException("Недійсна базова версія");
         }
      }

      /** Best effort: the index is already saved, so a locked draft file must not fail the operation. */
      private void dropDraft(PublicSchematicManager.PublicEntry entry) {
         try {
            new DraftJournal(this.dir, entry.id + ":" + entry.revision).committed();
         } catch (IOException ex) {
            System.err.println("[ANS] " + ex);
         }
      }

      public byte[] read(UUID uuid, boolean flag, String text) throws IOException {
         PublicSchematicManager.PublicEntry publicEntry = this.find(text);
         if (!PublicSchematicManager.canRead(publicEntry, uuid, flag)) {
            return null;
         } else {
            File file = this.bin(text);
            if (file.isFile() && file.length() <= 4194304L && file.length() >= 4L) {
               FileInputStream fileInputStream = new FileInputStream(file);

               byte[] bytes;
               try {
                  ByteArrayOutputStream out = new ByteArrayOutputStream();

                  try {
                     byte[] bytes2 = new byte[8192];

                     int value;
                     while ((value = fileInputStream.read(bytes2)) != -1) {
                        if (value > 4194304 - out.size()) {
                           throw new IOException("Файл занадто великий");
                        }

                        out.write(bytes2, 0, value);
                     }

                     bytes = out.toByteArray();
                  } catch (Throwable ex) {
                     try {
                        out.close();
                     } catch (Throwable ex2) {
                        ex.addSuppressed(ex2);
                     }

                     throw ex;
                  }

                  out.close();
               } catch (Throwable ex) {
                  try {
                     fileInputStream.close();
                  } catch (Throwable ex2) {
                     ex.addSuppressed(ex2);
                  }

                  throw ex;
               }

               fileInputStream.close();
               CRC32 crc = new CRC32();
               crc.update(bytes);
               String stamp = publicEntry.name + ":" + bytes.length + ":" + crc.getValue();
               if (!stamp.equals(validated.get(file.getPath()))) {
                  SchematicGuard.validate(publicEntry.name, bytes);
                  validated.put(file.getPath(), stamp);
               }

               return bytes;
            } else {
               return null;
            }
         }
      }

      public boolean delete(UUID uuid, boolean flag, String text) throws IOException {
         if (!PublicSchematicManager.validId(text)) {
            return false;
         } else {
            List<PublicSchematicManager.PublicEntry> list = this.entries();

            for (PublicSchematicManager.PublicEntry publicEntry : list) {
               if (publicEntry.id.equals(text) && PublicSchematicManager.owner(publicEntry, uuid, flag)) {
                  if (PublicSchematicManager.head(list, publicEntry.projectId) == publicEntry) {
                     for (PublicSchematicManager.PublicEntry publicEntry2 : list) {
                        if (publicEntry2 != publicEntry && publicEntry2.projectId.equals(publicEntry.projectId)) {
                           return false;
                        }
                     }
                  }

                  list.remove(publicEntry);
                  this.save(list);
                  validated.remove(this.bin(text).getPath());
                  this.dropDraft(publicEntry);
                  Files.deleteIfExists(this.bin(text).toPath());
                  return true;
               }
            }

            return false;
         }
      }

      public void comment(UUID uuid, boolean flag, String text, String text2, String text3) throws IOException {
         List<PublicSchematicManager.PublicEntry> list = this.entries();

         for (PublicSchematicManager.PublicEntry publicEntry : list) {
            if (publicEntry.id.equals(text2) && PublicSchematicManager.canRead(publicEntry, uuid, flag)) {
               String text4 = PublicSchematicManager.plain(text3, 180);
               if (text4.isEmpty()) {
                  throw new IOException("Коментар порожній");
               }

               if (publicEntry.comments.size() >= 8) {
                  publicEntry.comments.remove(0);
               }

               publicEntry.comments.add(new PublicSchematicManager.Comment(PublicSchematicManager.plain(text, 32), text4, System.currentTimeMillis()));
               this.save(list);
               return;
            }
         }

         throw new IOException("Немає доступу до версії");
      }

      public void access(UUID uuid, boolean flag, String text, int visibility, String[] texts) throws IOException {
         if (PublicSchematicManager.validVisibility(visibility) && texts != null && texts.length <= 16 && (visibility != 2 || texts.length != 0)) {
            for (String text2 : texts) {
               try {
                  UUID.fromString(text2);
               } catch (IllegalArgumentException ex) {
                  throw new IOException("Недійсний UUID");
               }
            }

            List<PublicSchematicManager.PublicEntry> list = this.entries();

            for (PublicSchematicManager.PublicEntry publicEntry : list) {
               if (publicEntry.id.equals(text) && PublicSchematicManager.owner(publicEntry, uuid, flag)) {
                  for (PublicSchematicManager.PublicEntry version : list) {
                     if (!version.projectId.equals(publicEntry.projectId)) continue;
                     version.visibility = visibility;
                     version.members = visibility == 2 ? (String[])texts.clone() : new String[0];
                     ArrayList<String> list2 = new ArrayList<>(Arrays.asList(version.editors));
                     list2.retainAll(Arrays.asList(version.members));
                     version.editors = list2.toArray(new String[0]);
                  }
                  this.save(list);
                  return;
               }
            }

            throw new IOException("Доступ може змінити лише власник або адміністратор");
         } else {
            throw new IOException("Недійсний доступ");
         }
      }

      public void editors(UUID uuid, boolean flag, String text, String[] texts) throws IOException {
         if (texts != null && texts.length <= 16) {
            List<PublicSchematicManager.PublicEntry> list = this.entries();

            for (PublicSchematicManager.PublicEntry publicEntry : list) {
               if (publicEntry.id.equals(text) && PublicSchematicManager.owner(publicEntry, uuid, flag)) {
                  if (PublicSchematicManager.head(list, publicEntry.projectId) == publicEntry && publicEntry.visibility == 2) {
                     if (!Arrays.asList(publicEntry.members).containsAll(Arrays.asList(texts))) {
                        throw new IOException("Редактор спочатку має бути учасником команди");
                     }

                     publicEntry.editors = (String[])texts.clone();
                     this.save(list);
                     return;
                  }

                  throw new IOException("Редактори доступні лише для поточної командної версії");
               }
            }

            throw new IOException("Немає прав на редакторів");
         } else {
            throw new IOException("Недійсні редактори");
         }
      }

      private long orphanBytes(List<PublicSchematicManager.PublicEntry> list) throws IOException {
         HashSet set = new HashSet();

         for (PublicSchematicManager.PublicEntry publicEntry : list) {
            set.add(publicEntry.id + ".bin");
         }

         long value = 0L;
         File[] files = this.dir.listFiles();
         if (files != null) {
            for (File file : files) {
               if (file.isFile() && file.getName().endsWith(".bin") && !set.contains(file.getName())) {
                  value += file.length();
               }
            }
         }

         return value;
      }

      public String usage(UUID uuid, boolean flag) throws IOException {
         List<PublicSchematicManager.PublicEntry> list = this.entries();
         int index = 0;
         long value = 0L;
         long value2 = 0L;

         for (PublicSchematicManager.PublicEntry publicEntry : list) {
            long value3 = this.bin(publicEntry.id).length();
            value2 += value3;
            if (uuid.toString().equals(publicEntry.uploaderUuid)) {
               index++;
               value += value3;
            }
         }

         String text = "Ваші версії: " + index + "/" + 64 + ", " + value / 1024L + " / " + 65536L + " КБ";
         if (flag) {
            long value3 = this.orphanBytes(list);
            text = text
               + "; сервер: "
               + list.size()
               + "/"
               + 512
               + ", "
               + (value2 + value3) / 1024L
               + " / "
               + 524288L
               + " КБ; без індексу: "
               + value3 / 1024L
               + " КБ";
         }

         return text;
      }
   }

   private static final class Upload {
      final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      final String name;
      final String category;
      final String base;
      final int visibility;
      final String[] members;
      long last = System.currentTimeMillis();
      final long started = System.currentTimeMillis();

      Upload(String name, String category, int visibility, String[] members, String base) {
         this.name = name;
         this.category = category;
         this.visibility = visibility;
         this.members = members;
         this.base = base;
      }
   }
}
