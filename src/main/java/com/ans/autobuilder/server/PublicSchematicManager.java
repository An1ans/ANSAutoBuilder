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

   private PublicSchematicManager() {
   }

   public static synchronized long liveEpoch() {
      return changes;
   }

   public static synchronized PublicSchematicManager.PublicEntry liveHead(String var0) {
      if (!validId(var0)) {
         return null;
      } else {
         try {
            PublicSchematicManager.Store var1 = new PublicSchematicManager.Store(getStorageDir());
            List<PublicSchematicManager.PublicEntry> var2 = var1.entries();

            for (PublicSchematicManager.PublicEntry var4 : var2) {
               if (var4.id.equals(var0) && head(var2, var4.projectId) == var4) {
                  return var4;
               }
            }

            return null;
         } catch (IOException var5) {
            warning(var5);
            return null;
         }
      }
   }

   public static synchronized String liveSave(EntityPlayerMP var0, String var1, byte[] var2) throws IOException {
      PublicSchematicManager.PublicEntry var3 = liveHead(var1);
      if (var0 != null && var3 != null && canEdit(var3, var0.func_110124_au(), isAdmin(var0))) {
         PublicSchematicManager.PublicEntry var4 = new PublicSchematicManager.Store(getStorageDir())
            .publish(var0.func_110124_au(), isAdmin(var0), var0.func_70005_c_(), var3.name, var3.category, var3.visibility, var3.members, var2, var1);
         changes++;
         return var4.id;
      } else {
         throw new IOException("Версія більше недоступна для редагування");
      }
   }

   private static File getStorageDir() {
      MinecraftServer var0 = MinecraftServer.func_71276_C();
      return var0 != null ? var0.func_71209_f("ansautobuilder_public") : new File("ansautobuilder_public");
   }

   public static boolean isAdmin(EntityPlayerMP var0) {
      MinecraftServer var1 = MinecraftServer.func_71276_C();
      return var0 != null && var1 != null && var1.func_71203_ab() != null && var1.func_71203_ab().func_152596_g(var0.func_146103_bH());
   }

   public static boolean validId(String var0) {
      return var0 != null && var0.matches("[0-9a-f]{16}|[0-9a-f]{32}");
   }

   public static boolean owner(PublicSchematicManager.PublicEntry var0, UUID var1, boolean var2) {
      return var0 != null && var1 != null && (var2 || var1.toString().equals(var0.authorUuid));
   }

   public static boolean canRead(PublicSchematicManager.PublicEntry var0, UUID var1, boolean var2) {
      return var0 != null
         && var1 != null
         && (var0.visibility == 0 || owner(var0, var1, var2) || var0.visibility == 2 && Arrays.asList(var0.members).contains(var1.toString()));
   }

   public static boolean canEdit(PublicSchematicManager.PublicEntry var0, UUID var1, boolean var2) {
      return var0 != null
         && var1 != null
         && (
            owner(var0, var1, var2)
               || var0.visibility == 2 && Arrays.asList(var0.members).contains(var1.toString()) && Arrays.asList(var0.editors).contains(var1.toString())
         );
   }

   private static String project(String var0, String var1) {
      return UUID.nameUUIDFromBytes((var0 + "\n" + var1.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
   }

   private static PublicSchematicManager.PublicEntry head(List<PublicSchematicManager.PublicEntry> var0, String var1) {
      PublicSchematicManager.PublicEntry var2 = null;

      for (PublicSchematicManager.PublicEntry var4 : var0) {
         if (var4.projectId.equals(var1)
            && (
               var2 == null
                  || var4.revision > var2.revision
                  || var4.revision == var2.revision
                     && (var4.publishedAt > var2.publishedAt || var4.publishedAt == var2.publishedAt && var4.id.compareTo(var2.id) > 0)
            )) {
            var2 = var4;
         }
      }

      return var2;
   }

   public static String visibilityName(int var0) {
      return var0 == 1 ? "Приватна" : (var0 == 2 ? "Команда" : "Публічна");
   }

   public static String plain(String var0, int var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuilder var2 = new StringBuilder();

         for (int var3 = 0; var3 < var0.length() && var2.length() < var1; var3++) {
            char var4 = var0.charAt(var3);
            if (var4 == 167) {
               var3++;
            } else if (!Character.isISOControl(var4) && !Character.isSurrogate(var4)) {
               var2.append(var4);
            }
         }

         return var2.toString().trim();
      }
   }

   private static String category(String var0) {
      return Arrays.asList(CATEGORIES).contains(var0) ? var0 : "Інші";
   }

   private static boolean validVisibility(int var0) {
      return var0 >= 0 && var0 <= 2;
   }

   private static String[] normalizeMembers(String var0) throws IOException {
      if (var0 != null && !var0.trim().isEmpty()) {
         if (var0.length() > 700) {
            throw new IOException("Забагато учасників");
         } else {
            LinkedHashSet var1 = new LinkedHashSet();
            MinecraftServer var2 = MinecraftServer.func_71276_C();

            for (String var6 : var0.split("[,;\\s]+")) {
               if (!var6.isEmpty()) {
                  try {
                     var1.add(UUID.fromString(var6).toString());
                  } catch (IllegalArgumentException var12) {
                     EntityPlayerMP var8 = null;
                     if (var2 != null && var2.func_71203_ab() != null) {
                        for (Object var10 : var2.func_71203_ab().field_72404_b) {
                           if (var10 instanceof EntityPlayerMP) {
                              EntityPlayerMP var11 = (EntityPlayerMP)var10;
                              if (var11.func_70005_c_().equalsIgnoreCase(var6)) {
                                 var8 = var11;
                                 break;
                              }
                           }
                        }
                     }

                     if (var8 == null) {
                        throw new IOException("Гравець " + plain(var6, 32) + " не в мережі. Використайте UUID");
                     }

                     var1.add(var8.func_110124_au().toString());
                  }

                  if (var1.size() > 16) {
                     throw new IOException("Максимум 16 учасників");
                  }
               }
            }

            return var1.toArray(new String[0]);
         }
      } else {
         return new String[0];
      }
   }

   private static void prune(long var0) {
      transfers.entrySet().removeIf(var2 -> var0 - var2.getValue().last > 120000L);
      lastPreview.values().removeIf(var2 -> var0 - var2 > 120000L);
      lastDownload.values().removeIf(var2 -> var0 - var2 > 120000L);
      lastList.values().removeIf(var2 -> var0 - var2 > 120000L);
      lastPost.values().removeIf(var2 -> var0 - var2 > 120000L);
   }

   private static boolean rate(Map<UUID, Long> var0, UUID var1, long var2) {
      long var4 = System.currentTimeMillis();
      prune(var4);
      Long var6 = (Long)var0.get(var1);
      if (var6 != null && var4 - var6 < var2) {
         return false;
      } else {
         var0.put(var1, var4);
         return true;
      }
   }

   public static synchronized boolean allowList(EntityPlayerMP var0) {
      return var0 != null && rate(lastList, var0.func_110124_au(), 500L);
   }

   public static synchronized boolean allowDownload(EntityPlayerMP var0, boolean var1) {
      return var0 != null && rate(var1 ? lastPreview : lastDownload, var0.func_110124_au(), var1 ? 750L : 2000L);
   }

   public static synchronized void forget(UUID var0) {
      transfers.remove(var0);
      lastList.remove(var0);
      lastPreview.remove(var0);
      lastDownload.remove(var0);
      lastPost.remove(var0);
   }

   public static synchronized void resetTransfers() {
      transfers.clear();
      lastList.clear();
      lastPreview.clear();
      lastDownload.clear();
      lastPost.clear();
      changes++;
   }

   private static void warning(Exception var0) {
      FMLLog.warning("[ANS] Shared library IO failed: %s", new Object[]{var0.getClass().getSimpleName()});
   }

   public static synchronized List<PublicSchematicManager.PublicEntry> listEntries(EntityPlayerMP var0) {
      if (var0 == null) {
         return Collections.emptyList();
      } else {
         try {
            UUID var1 = var0.func_110124_au();
            boolean var2 = isAdmin(var0);
            List<PublicSchematicManager.PublicEntry> var3 = new PublicSchematicManager.Store(getStorageDir()).visible(var1, var2);

            for (PublicSchematicManager.PublicEntry var5 : var3) {
               if (!owner(var5, var1, var2)) {
                  var5.members = new String[0];
                  var5.editors = new String[0];
               }
            }

            return var3;
         } catch (IOException var6) {
            warning(var6);
            return Collections.emptyList();
         }
      }
   }

   public static synchronized String receiveUploadChunk(
      EntityPlayerMP var0, String var1, String var2, boolean var3, boolean var4, byte[] var5, int var6, String var7, String var8
   ) {
      if (var0 == null) {
         return "Помилка гравця";
      } else {
         UUID var9 = var0.func_110124_au();
         long var10 = System.currentTimeMillis();
         prune(var10);

         try {
            if (var5 != null && var5.length != 0 && var5.length <= 65536) {
               if (var3) {
                  String var12 = SchematicGuard.validateFilename(var1);
                  if (var12 != null) {
                     throw new IOException(var12);
                  }

                  if (!validVisibility(var6)) {
                     throw new IOException("Недійсний доступ");
                  }

                  if (var8 == null || !var8.isEmpty() && !validId(var8)) {
                     throw new IOException("Недійсна базова версія");
                  }

                  if (!transfers.containsKey(var9) && transfers.size() >= 8) {
                     throw new IOException("Забагато активних завантажень");
                  }

                  if (!rate(lastPost, var9, 1500L)) {
                     throw new IOException("Зачекайте перед новою публікацією");
                  }

                  String[] var13 = var8.isEmpty() && var6 == 2 ? normalizeMembers(var7) : new String[0];
                  if (var8.isEmpty() && var6 == 2 && var13.length == 0) {
                     throw new IOException("Додайте учасника або оберіть приватний доступ");
                  }

                  transfers.put(var9, new PublicSchematicManager.Upload(var1, category(var2), var6, var13, var8));
               }

               PublicSchematicManager.Upload var15 = transfers.get(var9);
               if (var15 == null) {
                  throw new IOException("Завантаження не розпочато або прострочено");
               } else if (!var15.name.equals(var1) || !var15.category.equals(category(var2)) || !var15.base.equals(var8)) {
                  throw new IOException("Метадані завантаження змінилися");
               } else if (var5.length > 4194304 - var15.bytes.size()) {
                  throw new IOException("Максимальний розмір файлу 4 МБ");
               } else {
                  var15.bytes.write(var5);
                  var15.last = var10;
                  if (var4) {
                     transfers.remove(var9);
                     new PublicSchematicManager.Store(getStorageDir())
                        .publish(
                           var9,
                           isAdmin(var0),
                           var0.func_70005_c_(),
                           var15.name,
                           var15.category,
                           var15.visibility,
                           var15.members,
                           var15.bytes.toByteArray(),
                           var15.base
                        );
                     changes++;
                  }

                  return null;
               }
            } else {
               throw new IOException("Недійсна частина файлу");
            }
         } catch (IOException var14) {
            transfers.remove(var9);
            return plain(var14.getMessage(), 160);
         }
      }
   }

   public static synchronized PublicSchematicManager.PublicEntry findById(EntityPlayerMP var0, String var1) {
      if (var0 != null && validId(var1)) {
         try {
            PublicSchematicManager.PublicEntry var2 = new PublicSchematicManager.Store(getStorageDir()).find(var1);
            return canRead(var2, var0.func_110124_au(), isAdmin(var0)) ? var2 : null;
         } catch (IOException var3) {
            warning(var3);
            return null;
         }
      } else {
         return null;
      }
   }

   public static synchronized byte[] readFileBytes(EntityPlayerMP var0, String var1) {
      try {
         return var0 == null ? null : new PublicSchematicManager.Store(getStorageDir()).read(var0.func_110124_au(), isAdmin(var0), var1);
      } catch (IOException var3) {
         warning(var3);
         return null;
      }
   }

   public static synchronized boolean deleteEntry(EntityPlayerMP var0, String var1) {
      try {
         boolean var2 = var0 != null && new PublicSchematicManager.Store(getStorageDir()).delete(var0.func_110124_au(), isAdmin(var0), var1);
         if (var2) {
            changes++;
         }

         return var2;
      } catch (IOException var3) {
         warning(var3);
         return false;
      }
   }

   public static synchronized String comment(EntityPlayerMP var0, String var1, String var2) {
      if (var0 == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, var0.func_110124_au(), 1500L)) {
         return "Зачекайте перед коментарем";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir()).comment(var0.func_110124_au(), isAdmin(var0), var0.func_70005_c_(), var1, var2);
            return null;
         } catch (IOException var4) {
            return plain(var4.getMessage(), 160);
         }
      }
   }

   public static synchronized String setAccess(EntityPlayerMP var0, String var1, int var2, String var3) {
      if (var0 == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, var0.func_110124_au(), 1500L)) {
         return "Зачекайте перед зміною доступу";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir())
               .access(var0.func_110124_au(), isAdmin(var0), var1, var2, var2 == 2 ? normalizeMembers(var3) : new String[0]);
            changes++;
            return null;
         } catch (IOException var5) {
            return plain(var5.getMessage(), 160);
         }
      }
   }

   public static synchronized String setEditors(EntityPlayerMP var0, String var1, String var2) {
      if (var0 == null) {
         return "Помилка гравця";
      } else if (!rate(lastPost, var0.func_110124_au(), 1500L)) {
         return "Зачекайте перед зміною доступу";
      } else {
         try {
            new PublicSchematicManager.Store(getStorageDir()).editors(var0.func_110124_au(), isAdmin(var0), var1, normalizeMembers(var2));
            changes++;
            return null;
         } catch (IOException var4) {
            return plain(var4.getMessage(), 160);
         }
      }
   }

   public static synchronized String diagnostics(EntityPlayerMP var0) {
      if (var0 == null) {
         return "Помилка гравця";
      } else if (!rate(lastList, var0.func_110124_au(), 1500L)) {
         return "Зачекайте";
      } else {
         try {
            return new PublicSchematicManager.Store(getStorageDir()).usage(var0.func_110124_au(), isAdmin(var0));
         } catch (IOException var2) {
            return "Індекс бібліотеки недоступний";
         }
      }
   }

   public static final class Comment {
      public final String author;
      public final String text;
      public final long time;

      public Comment(String var1, String var2, long var3) {
         this.author = var1;
         this.text = var2;
         this.time = var3;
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
      public boolean head;
      public boolean canEdit;
      public List<PublicSchematicManager.Comment> comments = new ArrayList<>();
   }

   public static final class Store {
      final File dir;

      public Store(File var1) {
         this.dir = var1;
      }

      private File bin(String var1) throws IOException {
         if (!PublicSchematicManager.validId(var1)) {
            throw new IOException("Невідомий ID");
         } else {
            File var2 = new File(this.dir, var1 + ".bin");
            if (!this.dir.getCanonicalFile().equals(var2.getCanonicalFile().getParentFile())) {
               throw new IOException("Недійсний шлях");
            } else {
               return var2;
            }
         }
      }

      private File idx() {
         return new File(this.dir, "index.dat");
      }

      private List<PublicSchematicManager.PublicEntry> entries() throws IOException {
         ArrayList var1 = new ArrayList();
         if (!this.idx().exists()) {
            return var1;
         } else if (this.idx().length() > 8388608L) {
            throw new IOException("Занадто великий індекс");
         } else {
            FileInputStream var3 = new FileInputStream(this.idx());

            NBTTagCompound var2;
            try {
               var2 = CompressedStreamTools.func_74796_a(var3);
            } catch (Throwable var17) {
               try {
                  var3.close();
               } catch (Throwable var15) {
                  var17.addSuppressed(var15);
               }

               throw var17;
            }

            var3.close();
            NBTTagList var18 = var2.func_150295_c("entries", 10);
            if (var18.func_74745_c() > 8192) {
               throw new IOException("Занадто багато записів");
            } else {
               HashSet var4 = new HashSet();

               for (int var5 = 0; var5 < var18.func_74745_c(); var5++) {
                  NBTTagCompound var6 = var18.func_150305_b(var5);
                  PublicSchematicManager.PublicEntry var7 = new PublicSchematicManager.PublicEntry();
                  var7.id = var6.func_74779_i("id");
                  if (!PublicSchematicManager.validId(var7.id) || !var4.add(var7.id)) {
                     throw new IOException("Недійсний індекс");
                  }

                  var7.name = PublicSchematicManager.plain(var6.func_74779_i("name"), 100);
                  var7.category = PublicSchematicManager.category(var6.func_74779_i("category"));
                  var7.authorName = PublicSchematicManager.plain(var6.func_74779_i("authorName"), 32);
                  var7.authorUuid = var6.func_74779_i("authorUuid");
                  var7.publishedAt = var6.func_74763_f("publishedAt");
                  var7.sizeBytes = var6.func_74762_e("sizeBytes");
                  var7.revision = Math.max(1, var6.func_74762_e("revision"));
                  var7.visibility = var6.func_74764_b("visibility") ? var6.func_74762_e("visibility") : 0;
                  if (!PublicSchematicManager.validVisibility(var7.visibility)) {
                     var7.visibility = 1;
                  }

                  NBTTagList var8 = var6.func_150295_c("members", 8);
                  ArrayList var9 = new ArrayList();

                  for (int var10 = 0; var10 < Math.min(16, var8.func_74745_c()); var10++) {
                     try {
                        var9.add(UUID.fromString(var8.func_150307_f(var10)).toString());
                     } catch (IllegalArgumentException var16) {
                     }
                  }

                  var7.members = var9.toArray(new String[0]);
                  var7.projectId = var6.func_74779_i("projectId");
                  if (!PublicSchematicManager.validId(var7.projectId)) {
                     var7.projectId = PublicSchematicManager.project(var7.authorUuid, var7.name);
                  }

                  var7.previousId = var6.func_74779_i("previousId");
                  if (!PublicSchematicManager.validId(var7.previousId)) {
                     var7.previousId = "";
                  }

                  var7.updatedBy = PublicSchematicManager.plain(var6.func_74779_i("updatedBy"), 32);
                  if (var7.updatedBy.isEmpty()) {
                     var7.updatedBy = var7.authorName;
                  }

                  NBTTagList var19 = var6.func_150295_c("editors", 8);
                  ArrayList var11 = new ArrayList();

                  for (int var12 = 0; var12 < Math.min(16, var19.func_74745_c()); var12++) {
                     if (var7.visibility == 2 && var9.contains(var19.func_150307_f(var12))) {
                        var11.add(var19.func_150307_f(var12));
                     }
                  }

                  var7.editors = var11.toArray(new String[0]);
                  NBTTagList var20 = var6.func_150295_c("comments", 10);

                  for (int var13 = 0; var13 < Math.min(8, var20.func_74745_c()); var13++) {
                     NBTTagCompound var14 = var20.func_150305_b(var13);
                     var7.comments
                        .add(
                           new PublicSchematicManager.Comment(
                              PublicSchematicManager.plain(var14.func_74779_i("author"), 32),
                              PublicSchematicManager.plain(var14.func_74779_i("text"), 180),
                              var14.func_74763_f("time")
                           )
                        );
                  }

                  if (this.bin(var7.id).isFile()) {
                     var7.sizeBytes = (int)Math.min(2147483647L, this.bin(var7.id).length());
                     var1.add(var7);
                  }
               }

               var1.sort(Comparator.<PublicSchematicManager.PublicEntry>comparingLong(var0 -> var0.publishedAt).reversed());
               return var1;
            }
         }
      }

      private static void replace(Path var0, Path var1) throws IOException {
         try {
            Files.move(var0, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var3) {
            Files.move(var0, var1, StandardCopyOption.REPLACE_EXISTING);
         }
      }

      private void save(List<PublicSchematicManager.PublicEntry> var1) throws IOException {
         Files.createDirectories(this.dir.toPath());
         NBTTagCompound var2 = new NBTTagCompound();
         NBTTagList var3 = new NBTTagList();

         for (PublicSchematicManager.PublicEntry var5 : var1) {
            NBTTagCompound var6 = new NBTTagCompound();
            var6.func_74778_a("id", var5.id);
            var6.func_74778_a("name", var5.name);
            var6.func_74778_a("category", var5.category);
            var6.func_74778_a("authorName", var5.authorName);
            var6.func_74778_a("authorUuid", var5.authorUuid);
            var6.func_74772_a("publishedAt", var5.publishedAt);
            var6.func_74768_a("sizeBytes", var5.sizeBytes);
            var6.func_74768_a("revision", var5.revision);
            var6.func_74768_a("visibility", var5.visibility);
            NBTTagList var7 = new NBTTagList();

            for (String var11 : var5.members) {
               var7.func_74742_a(new NBTTagString(var11));
            }

            var6.func_74782_a("members", var7);
            var6.func_74778_a("projectId", var5.projectId);
            var6.func_74778_a("previousId", var5.previousId);
            var6.func_74778_a("updatedBy", var5.updatedBy);
            NBTTagList var22 = new NBTTagList();

            for (String var12 : var5.editors) {
               var22.func_74742_a(new NBTTagString(var12));
            }

            var6.func_74782_a("editors", var22);
            NBTTagList var24 = new NBTTagList();

            for (PublicSchematicManager.Comment var28 : var5.comments) {
               NBTTagCompound var29 = new NBTTagCompound();
               var29.func_74778_a("author", var28.author);
               var29.func_74778_a("text", var28.text);
               var29.func_74772_a("time", var28.time);
               var24.func_74742_a(var29);
            }

            var6.func_74782_a("comments", var24);
            var3.func_74742_a(var6);
         }

         var2.func_74782_a("entries", var3);
         Path var20 = Files.createTempFile(this.dir.toPath(), "index", ".tmp");

         try {
            OutputStream var21 = Files.newOutputStream(var20);

            try {
               CompressedStreamTools.func_74799_a(var2, var21);
            } catch (Throwable var18) {
               if (var21 != null) {
                  try {
                     var21.close();
                  } catch (Throwable var17) {
                     var18.addSuppressed(var17);
                  }
               }

               throw var18;
            }

            if (var21 != null) {
               var21.close();
            }

            replace(var20, this.idx().toPath());
         } finally {
            Files.deleteIfExists(var20);
         }
      }

      public List<PublicSchematicManager.PublicEntry> visible(UUID var1, boolean var2) throws IOException {
         List<PublicSchematicManager.PublicEntry> var3 = this.entries();

         for (PublicSchematicManager.PublicEntry var5 : var3) {
            var5.head = PublicSchematicManager.head(var3, var5.projectId) == var5;
            var5.canEdit = var5.head && PublicSchematicManager.canEdit(var5, var1, var2);
         }

         var3.removeIf(var2x -> !PublicSchematicManager.canRead(var2x, var1, var2));
         return var3;
      }

      public PublicSchematicManager.PublicEntry find(String var1) throws IOException {
         if (!PublicSchematicManager.validId(var1)) {
            return null;
         } else {
            for (PublicSchematicManager.PublicEntry var3 : this.entries()) {
               if (var1.equals(var3.id)) {
                  return var3;
               }
            }

            return null;
         }
      }

      public PublicSchematicManager.PublicEntry publish(UUID var1, String var2, String var3, String var4, int var5, String[] var6, byte[] var7) throws IOException {
         return this.publish(var1, false, var2, var3, var4, var5, var6, var7, "");
      }

      public PublicSchematicManager.PublicEntry publish(
         UUID var1, boolean var2, String var3, String var4, String var5, int var6, String[] var7, byte[] var8, String var9
      ) throws IOException {
         if (var1 != null && var9 != null && (var9.isEmpty() || PublicSchematicManager.validId(var9))) {
            List var10 = this.entries();
            PublicSchematicManager.PublicEntry var11 = null;
            String var12 = PublicSchematicManager.project(var1.toString(), var4 == null ? "" : var4);
            if (var9.isEmpty()) {
               if (PublicSchematicManager.head(var10, var12) != null) {
                  throw new IOException("Проєкт вже існує. Виберіть поточну версію та натисніть Нова версія.");
               }
            } else {
               Iterator var13 = var10.iterator();

               while (true) {
                  if (var13.hasNext()) {
                     PublicSchematicManager.PublicEntry var14 = (PublicSchematicManager.PublicEntry)var13.next();
                     if (!var14.id.equals(var9)) {
                        continue;
                     }

                     var11 = var14;
                  }

                  if (!PublicSchematicManager.canEdit(var11, var1, var2)) {
                     throw new IOException("Недоступна версія або немає прав редактора");
                  }

                  if (PublicSchematicManager.head(var10, var11.projectId) != var11) {
                     throw new IOException("Конфлікт: існує новіша версія. Оновіть бібліотеку.");
                  }

                  var12 = var11.projectId;
                  if (var4 == null || !var4.substring(var4.lastIndexOf(46) + 1).equalsIgnoreCase(var11.name.substring(var11.name.lastIndexOf(46) + 1))) {
                     throw new IOException("Формат нової версії має збігатися з базовою");
                  }

                  SchematicGuard.validate(var4, var8);
                  var4 = var11.name;
                  var5 = var11.category;
                  var6 = var11.visibility;
                  var7 = (String[])var11.members.clone();
                  break;
               }
            }

            if (PublicSchematicManager.validVisibility(var6) && var7 != null && var7.length <= 16 && (var6 != 2 || var7.length != 0)) {
               if (var6 != 2) {
                  var7 = new String[0];
               }

               for (String var16 : var7) {
                  try {
                     UUID.fromString(var16);
                  } catch (IllegalArgumentException var26) {
                     throw new IOException("Недійсний UUID");
                  }
               }

               SchematicGuard.validate(var4, var8);
               long var30 = 0L;
               long var32 = 0L;
               int var17 = 0;
               String var18 = var11 == null ? var1.toString() : var11.authorUuid;

               for (PublicSchematicManager.PublicEntry var20 : var10) {
                  long var21 = this.bin(var20.id).length();
                  var32 += var21;
                  if (var20.authorUuid.equals(var18)) {
                     var30 += var21;
                     var17++;
                  }
               }

               var32 += this.orphanBytes(var10);
               if (var10.size() >= 512 || var32 + var8.length > 536870912L) {
                  throw new IOException("Ліміт серверної бібліотеки вичерпано");
               } else if (var17 < 64 && var30 + var8.length <= 67108864L) {
                  PublicSchematicManager.PublicEntry var34 = new PublicSchematicManager.PublicEntry();
                  var34.id = UUID.randomUUID().toString().replace("-", "");
                  var34.name = var4;
                  var34.category = PublicSchematicManager.category(var5);
                  var34.authorName = var11 == null ? PublicSchematicManager.plain(var3, 32) : var11.authorName;
                  var34.authorUuid = var18;
                  var34.publishedAt = System.currentTimeMillis();
                  var34.sizeBytes = var8.length;
                  var34.revision = var11 == null ? 1 : var11.revision + 1;
                  var34.visibility = var6;
                  var34.members = (String[])var7.clone();
                  var34.projectId = var12;
                  var34.previousId = var9;
                  var34.updatedBy = PublicSchematicManager.plain(var3, 32);
                  var34.editors = var11 == null ? new String[0] : (String[])var11.editors.clone();
                  Files.createDirectories(this.dir.toPath());
                  Path var35 = this.bin(var34.id).toPath();
                  boolean var36 = false;

                  try {
                     OutputStream var22 = Files.newOutputStream(var35, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);

                     try {
                        var36 = true;
                        var22.write(var8);
                     } catch (Throwable var27) {
                        if (var22 != null) {
                           try {
                              var22.close();
                           } catch (Throwable var25) {
                              var27.addSuppressed(var25);
                           }
                        }

                        throw var27;
                     }

                     if (var22 != null) {
                        var22.close();
                     }

                     var10.add(var34);
                     this.save(var10);
                     return var34;
                  } catch (IOException var28) {
                     if (var36) {
                        Files.deleteIfExists(var35);
                     }

                     throw var28;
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

      public byte[] read(UUID var1, boolean var2, String var3) throws IOException {
         PublicSchematicManager.PublicEntry var4 = this.find(var3);
         if (!PublicSchematicManager.canRead(var4, var1, var2)) {
            return null;
         } else {
            File var5 = this.bin(var3);
            if (var5.isFile() && var5.length() <= 4194304L && var5.length() >= 4L) {
               FileInputStream var7 = new FileInputStream(var5);

               byte[] var6;
               try {
                  ByteArrayOutputStream var8 = new ByteArrayOutputStream();

                  try {
                     byte[] var9 = new byte[8192];

                     int var10;
                     while ((var10 = var7.read(var9)) != -1) {
                        if (var10 > 4194304 - var8.size()) {
                           throw new IOException("Файл занадто великий");
                        }

                        var8.write(var9, 0, var10);
                     }

                     var6 = var8.toByteArray();
                  } catch (Throwable var13) {
                     try {
                        var8.close();
                     } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                     }

                     throw var13;
                  }

                  var8.close();
               } catch (Throwable var14) {
                  try {
                     var7.close();
                  } catch (Throwable var11) {
                     var14.addSuppressed(var11);
                  }

                  throw var14;
               }

               var7.close();
               SchematicGuard.validate(var4.name, var6);
               return var6;
            } else {
               return null;
            }
         }
      }

      public boolean delete(UUID var1, boolean var2, String var3) throws IOException {
         if (!PublicSchematicManager.validId(var3)) {
            return false;
         } else {
            List<PublicSchematicManager.PublicEntry> var4 = this.entries();

            for (PublicSchematicManager.PublicEntry var6 : var4) {
               if (var6.id.equals(var3) && PublicSchematicManager.owner(var6, var1, var2)) {
                  if (PublicSchematicManager.head(var4, var6.projectId) == var6) {
                     for (PublicSchematicManager.PublicEntry var8 : var4) {
                        if (var8 != var6 && var8.projectId.equals(var6.projectId)) {
                           return false;
                        }
                     }
                  }

                  var4.remove(var6);
                  this.save(var4);
                  Files.deleteIfExists(this.bin(var3).toPath());
                  return true;
               }
            }

            return false;
         }
      }

      public void comment(UUID var1, boolean var2, String var3, String var4, String var5) throws IOException {
         List<PublicSchematicManager.PublicEntry> var6 = this.entries();

         for (PublicSchematicManager.PublicEntry var8 : var6) {
            if (var8.id.equals(var4) && PublicSchematicManager.canRead(var8, var1, var2)) {
               String var9 = PublicSchematicManager.plain(var5, 180);
               if (var9.isEmpty()) {
                  throw new IOException("Коментар порожній");
               }

               if (var8.comments.size() >= 8) {
                  var8.comments.remove(0);
               }

               var8.comments.add(new PublicSchematicManager.Comment(PublicSchematicManager.plain(var3, 32), var9, System.currentTimeMillis()));
               this.save(var6);
               return;
            }
         }

         throw new IOException("Немає доступу до версії");
      }

      public void access(UUID var1, boolean var2, String var3, int var4, String[] var5) throws IOException {
         if (PublicSchematicManager.validVisibility(var4) && var5 != null && var5.length <= 16 && (var4 != 2 || var5.length != 0)) {
            for (String var9 : var5) {
               try {
                  UUID.fromString(var9);
               } catch (IllegalArgumentException var11) {
                  throw new IOException("Недійсний UUID");
               }
            }

            List<PublicSchematicManager.PublicEntry> var12 = this.entries();

            for (PublicSchematicManager.PublicEntry var14 : var12) {
               if (var14.id.equals(var3) && PublicSchematicManager.owner(var14, var1, var2)) {
                  var14.visibility = var4;
                  var14.members = var4 == 2 ? (String[])var5.clone() : new String[0];
                  ArrayList var15 = new ArrayList<>(Arrays.asList(var14.editors));
                  var15.retainAll(Arrays.asList(var14.members));
                  var14.editors = var15.toArray(new String[0]);
                  this.save(var12);
                  return;
               }
            }

            throw new IOException("Доступ може змінити лише власник або адміністратор");
         } else {
            throw new IOException("Недійсний доступ");
         }
      }

      public void editors(UUID var1, boolean var2, String var3, String[] var4) throws IOException {
         if (var4 != null && var4.length <= 16) {
            List<PublicSchematicManager.PublicEntry> var5 = this.entries();

            for (PublicSchematicManager.PublicEntry var7 : var5) {
               if (var7.id.equals(var3) && PublicSchematicManager.owner(var7, var1, var2)) {
                  if (PublicSchematicManager.head(var5, var7.projectId) == var7 && var7.visibility == 2) {
                     if (!Arrays.asList(var7.members).containsAll(Arrays.asList(var4))) {
                        throw new IOException("Редактор спочатку має бути учасником команди");
                     }

                     var7.editors = (String[])var4.clone();
                     this.save(var5);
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

      private long orphanBytes(List<PublicSchematicManager.PublicEntry> var1) throws IOException {
         HashSet var2 = new HashSet();

         for (PublicSchematicManager.PublicEntry var4 : var1) {
            var2.add(var4.id + ".bin");
         }

         long var10 = 0L;
         File[] var5 = this.dir.listFiles();
         if (var5 != null) {
            for (File var9 : var5) {
               if (var9.isFile() && var9.getName().endsWith(".bin") && !var2.contains(var9.getName())) {
                  var10 += var9.length();
               }
            }
         }

         return var10;
      }

      public String usage(UUID var1, boolean var2) throws IOException {
         List<PublicSchematicManager.PublicEntry> var3 = this.entries();
         int var4 = 0;
         long var5 = 0L;
         long var7 = 0L;

         for (PublicSchematicManager.PublicEntry var10 : var3) {
            long var11 = this.bin(var10.id).length();
            var7 += var11;
            if (var1.toString().equals(var10.authorUuid)) {
               var4++;
               var5 += var11;
            }
         }

         String var13 = "Ваші версії: " + var4 + "/" + 64 + ", " + var5 / 1024L + " / " + 65536L + " КБ";
         if (var2) {
            long var14 = this.orphanBytes(var3);
            var13 = var13
               + "; сервер: "
               + var3.size()
               + "/"
               + 512
               + ", "
               + (var7 + var14) / 1024L
               + " / "
               + 524288L
               + " КБ; без індексу: "
               + var14 / 1024L
               + " КБ";
         }

         return var13;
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

      Upload(String var1, String var2, int var3, String[] var4, String var5) {
         this.name = var1;
         this.category = var2;
         this.visibility = var3;
         this.members = var4;
         this.base = var5;
      }
   }
}
