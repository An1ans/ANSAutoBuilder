package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public final class StudioProjects {
   private static final int MAGIC = 1095652176;
   private static final int FORMAT = 1;
   private static final int MAX_PROJECTS = 128;
   private static final int MAX_VERSIONS = 64;
   private static final int MAX_PALETTE = 65536;
   private static final long STORAGE_LIMIT = 536870912L;
   private final Path root;
   private static final String PROJECT_ID = "[0-9a-f]{32}";
   private static final String VERSION_ID = "[0-9]{13}-[0-9a-f]{8}";

   public StudioProjects(Path var1) {
      this.root = var1;
   }

   private Path projectDir(String var1) throws IOException {
      if (var1 != null && var1.matches("[0-9a-f]{32}")) {
         Path var2 = this.root.resolve(var1);
         if (Files.isSymbolicLink(var2)) {
            throw new IOException("Зовнішня папка проєкту не дозволена");
         } else {
            return var2;
         }
      } else {
         throw new IOException("Некоректний ID проєкту");
      }
   }

   private Path versionPath(String var1, String var2) throws IOException {
      if (var2 != null && var2.matches("[0-9]{13}-[0-9a-f]{8}")) {
         Path var3 = this.projectDir(var1).resolve(var2 + ".ansproj");
         if (Files.isSymbolicLink(var3)) {
            throw new IOException("Зовнішня версія не дозволена");
         } else {
            return var3;
         }
      } else {
         throw new IOException("Некоректна версія");
      }
   }

   private static String clean(String var0, int var1, String var2) {
      if (var0 == null) {
         return var2;
      } else {
         var0 = var0.trim().replaceAll("[\\p{Cntrl}]", " ");
         if (var0.length() > var1) {
            var0 = var0.substring(0, var1);
         }

         return var0.isEmpty() ? var2 : var0;
      }
   }

   public synchronized StudioProjects.Project create(String var1, String var2, String var3, String var4, int var5) throws IOException {
      Files.createDirectories(this.root);
      if (this.list().size() >= 128) {
         throw new IOException("Ліміт 128 проєктів");
      } else {
         String var6 = UUID.randomUUID().toString().replace("-", "");
         Files.createDirectory(this.projectDir(var6));
         StudioProjects.Project var7 = new StudioProjects.Project(var6, var1, var2, var3, var4, var5);

         try {
            this.saveMeta(var7);
            return var7;
         } catch (IOException var9) {
            Files.deleteIfExists(this.projectDir(var6));
            throw var9;
         }
      }
   }

   public synchronized void saveMeta(StudioProjects.Project var1) throws IOException {
      var1.name = clean(var1.name, 80, "Без назви");
      var1.folder = clean(var1.folder, 100, "Основні");
      var1.tags = clean(var1.tags, 160, "");
      var1.notes = clean(var1.notes, 1000, "");
      var1.budget = Math.max(0, Math.min(2097152, var1.budget));
      Path var2 = this.projectDir(var1.id);
      if (!Files.isDirectory(var2, LinkOption.NOFOLLOW_LINKS)) {
         throw new IOException("Проєкт відсутній");
      } else {
         Path var3 = var2.resolve("project.properties");
         Properties var4 = new Properties();
         var4.setProperty("name", var1.name);
         var4.setProperty("folder", var1.folder);
         var4.setProperty("tags", var1.tags);
         var4.setProperty("notes", var1.notes);
         var4.setProperty("budget", Integer.toString(var1.budget));
         Path var5 = Files.createTempFile(var2, "meta-", ".tmp");

         try {
            BufferedWriter var6 = Files.newBufferedWriter(var5, StandardCharsets.UTF_8);

            try {
               var4.store(var6, "ANS Studio Project");
            } catch (Throwable var14) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var13) {
                     var14.addSuppressed(var13);
                  }
               }

               throw var14;
            }

            if (var6 != null) {
               var6.close();
            }

            move(var5, var3, true);
         } finally {
            Files.deleteIfExists(var5);
         }
      }
   }

   private static void move(Path var0, Path var1, boolean var2) throws IOException {
      try {
         if (var2) {
            Files.move(var0, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } else {
            Files.move(var0, var1, StandardCopyOption.ATOMIC_MOVE);
         }
      } catch (AtomicMoveNotSupportedException var4) {
         if (var2) {
            Files.move(var0, var1, StandardCopyOption.REPLACE_EXISTING);
         } else {
            Files.move(var0, var1);
         }
      }
   }

   public List<StudioProjects.Project> list() throws IOException {
      ArrayList<StudioProjects.Project> var1 = new ArrayList<>();
      if (!Files.isDirectory(this.root)) {
         return var1;
      } else {
         DirectoryStream<Path> var2 = Files.newDirectoryStream(this.root);

         try {
            for (Path var4 : var2) {
               String var5 = var4.getFileName().toString();
               if (var5.matches("[0-9a-f]{32}") && Files.isDirectory(var4, LinkOption.NOFOLLOW_LINKS)) {
                  Path var6 = var4.resolve("project.properties");
                  if (Files.isRegularFile(var6, LinkOption.NOFOLLOW_LINKS) && Files.size(var6) <= 16384L) {
                     try {
                        BufferedReader var7 = Files.newBufferedReader(var6, StandardCharsets.UTF_8);

                        try {
                           Properties var8 = new Properties();
                           var8.load(var7);
                           int var9 = Integer.parseInt(var8.getProperty("budget", "0"));
                           var1.add(
                              new StudioProjects.Project(
                                 var5,
                                 clean(var8.getProperty("name"), 80, "Без назви"),
                                 clean(var8.getProperty("folder"), 100, "Основні"),
                                 clean(var8.getProperty("tags"), 160, ""),
                                 clean(var8.getProperty("notes"), 1000, ""),
                                 Math.max(0, Math.min(2097152, var9))
                              )
                           );
                        } catch (Throwable var12) {
                           if (var7 != null) {
                              try {
                                 var7.close();
                              } catch (Throwable var11) {
                                 var12.addSuppressed(var11);
                              }
                           }

                           throw var12;
                        }

                        if (var7 != null) {
                           var7.close();
                        }
                     } catch (IllegalArgumentException var13) {
                     }

                     if (var1.size() >= 128) {
                        break;
                     }
                  }
               }
            }
         } catch (Throwable var14) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var10) {
                  var14.addSuppressed(var10);
               }
            }

            throw var14;
         }

         if (var2 != null) {
            var2.close();
         }

         Collections.sort(var1, (var0, var1x) -> {
            int var2x = var0.folder.compareToIgnoreCase(var1x.folder);
            return var2x == 0 ? var0.name.compareToIgnoreCase(var1x.name) : var2x;
         });
         return var1;
      }
   }

   public List<String> versions(String var1) throws IOException {
      ArrayList var2 = new ArrayList();
      Path var3 = this.projectDir(var1);
      DirectoryStream<Path> var4 = Files.newDirectoryStream(var3, "*.ansproj");

      try {
         for (Path var6 : var4) {
            String var7 = var6.getFileName().toString().replaceFirst("[.]ansproj$", "");
            if (var7.matches("[0-9]{13}-[0-9a-f]{8}") && Files.isRegularFile(var6, LinkOption.NOFOLLOW_LINKS)) {
               var2.add(var7);
            }
         }
      } catch (Throwable var9) {
         if (var4 != null) {
            try {
               var4.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (var4 != null) {
         var4.close();
      }

      Collections.sort(var2, Collections.reverseOrder());
      return var2;
   }

   private long usage() throws IOException {
      long var1 = 0L;

      for (StudioProjects.Project var4 : this.list()) {
         for (String var6 : this.versions(var4.id)) {
            var1 += Files.size(this.versionPath(var4.id, var6));
            if (var1 > 536870912L) {
               return var1;
            }
         }
      }

      return var1;
   }

   private static String spec(BlockEntry var0) {
      String var1 = var0.registryName;
      if (var1 == null || "minecraft:air".equals(var1) && !var0.isAir()) {
         String var2 = Block.blockRegistry.getNameForObject(var0.block);
         var1 = var2 == null ? var1 : var2.toString();
      }

      if (var1 != null && var1.contains(":")) {
         return var0.meta == 0 ? var1 : var1 + ":" + var0.meta;
      } else {
         throw new IllegalArgumentException("Не зареєстрований блок");
      }
   }

   private static BlockEntry resolve(String var0) {
      if ("minecraft:air".equals(var0)) {
         return BlockEntry.AIR;
      } else {
         int var1 = var0.lastIndexOf(58);
         int var2 = 0;
         String var3 = var0;

         try {
            if (var1 != var0.indexOf(58)) {
               var2 = Integer.parseInt(var0.substring(var1 + 1));
               var3 = var0.substring(0, var1);
            }
         } catch (NumberFormatException var5) {
            return null;
         }

         if (var2 >= 0 && var2 <= 15 && var3.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+")) {
            Block var4 = (Block)GameData.getBlockRegistry().getObject(var3);
            if (var4 == null || var4 == Blocks.air) {
               var4 = Block.getBlockFromName(var3);
            }

            return var4 != null && var4 != Blocks.air ? new BlockEntry(var4, var2) : null;
         } else {
            return null;
         }
      }
   }

   public synchronized String saveVersion(StudioProjects.Project var1, String var2, StudioDocument.Snapshot var3) throws IOException {
      Path var4 = this.projectDir(var1.id);
      if (!Files.isDirectory(var4)) {
         throw new IOException("Проєкт відсутній");
      } else if (this.versions(var1.id).size() >= 64) {
         throw new IOException("Ліміт 64 версії. Створіть інший проєкт.");
      } else {
         long var5 = this.usage();
         if (var5 >= 536870912L) {
            throw new IOException("Ліміт сховища 512 МіБ");
         } else {
            var2 = clean(var2, 120, var1.name);
            LinkedHashMap var7 = new LinkedHashMap();
            HashMap var8 = new HashMap();
            int[] var9 = new int[65536];
            int[] var10 = new int[var3.voxels.length];

            for (int var11 = 0; var11 < var10.length; var11++) {
               BlockEntry var12 = var3.voxels[var11];
               Integer var13 = (Integer)var8.get(var12);
               if (var13 == null) {
                  String var14 = spec(var12);
                  var13 = (Integer)var7.get(var14);
                  if (var13 == null) {
                     var13 = var7.size();
                     if (var13 >= 65536 || var14.length() > 512) {
                        throw new IOException("Завелика палітра");
                     }

                     var7.put(var14, var13);
                  }

                  var8.put(var12, var13);
               }

               var9[var13]++;
               var10[var11] = var13;
            }

            String var25 = Long.toString(System.currentTimeMillis()) + "-" + UUID.randomUUID().toString().substring(0, 8);
            Path var26 = Files.createTempFile(var4, "version-", ".tmp");
            Path var27 = this.versionPath(var1.id, var25);

            String var29;
            try {
               DataOutputStream var28 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(var26))));

               try {
                  var28.writeInt(1095652176);
                  var28.writeInt(1);
                  var28.writeUTF(var2);
                  var28.writeInt(var3.width);
                  var28.writeInt(var3.height);
                  var28.writeInt(var3.length);
                  var28.writeInt(var7.size());

                  for (Entry<String, Integer> var16 : (java.util.Set<Entry<String, Integer>>)(java.util.Set)var7.entrySet()) {
                     var28.writeUTF((String)var16.getKey());
                     var28.writeInt(var9[var16.getValue()]);
                  }

                  int var30 = 0;

                  while (var30 < var10.length) {
                     int var31 = var30 + 1;

                     while (var31 < var10.length && var10[var30] == var10[var31]) {
                        var31++;
                     }

                     var28.writeInt(var31 - var30);
                     var28.writeInt(var10[var30]);
                     var30 = var31;
                  }
               } catch (Throwable var22) {
                  try {
                     var28.close();
                  } catch (Throwable var21) {
                     var22.addSuppressed(var21);
                  }

                  throw var22;
               }

               var28.close();
               if (Files.size(var26) + var5 > 536870912L) {
                  throw new IOException("Ліміт сховища 512 МіБ");
               }

               move(var26, var27, false);
               var29 = var25;
            } finally {
               Files.deleteIfExists(var26);
            }

            return var29;
         }
      }
   }

   private static DataInputStream open(Path var0) throws IOException {
      if (Files.isRegularFile(var0, LinkOption.NOFOLLOW_LINKS) && Files.size(var0) <= 33554432L) {
         return new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(var0))));
      } else {
         throw new IOException("Пошкоджена версія");
      }
   }

   private static StudioProjects.Version header(DataInputStream var0, String var1) throws IOException {
      if (var0.readInt() == 1095652176 && var0.readInt() == 1) {
         String var2 = var0.readUTF();
         if (var2.length() > 120) {
            throw new IOException("Некоректна назва");
         } else {
            int var3 = var0.readInt();
            int var4 = var0.readInt();
            int var5 = var0.readInt();
            if (var3 >= 1 && var4 >= 1 && var5 >= 1 && var3 <= 512 && var4 <= 512 && var5 <= 512 && (long)var3 * var4 * var5 <= 2097152L) {
               int var6 = var0.readInt();
               if (var6 >= 1 && var6 <= 65536 && var6 <= var3 * var4 * var5) {
                  int[] var7 = new int[var6];
                  LinkedHashMap var8 = new LinkedHashMap();
                  long var9 = 0L;

                  for (int var11 = 0; var11 < var6; var11++) {
                     String var12 = var0.readUTF();
                     int var13 = var0.readInt();
                     if (var12.length() > 512
                        || !var12.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+(:[0-9]{1,2})?")
                        || var13 < 1
                        || var8.put(var12, var13) != null) {
                        throw new IOException("Некоректний матеріал");
                     }

                     var7[var11] = var13;
                     var9 += var13;
                     if (var9 > var3 * var4 * var5) {
                        throw new IOException("Некоректні кількості");
                     }
                  }

                  if (var9 != var3 * var4 * var5) {
                     throw new IOException("Неповна версія");
                  } else {
                     return new StudioProjects.Version(var1, var2, var3, var4, var5, var8, var7);
                  }
               } else {
                  throw new IOException("Некоректна палітра");
               }
            } else {
               throw new IOException("Некоректний обсяг");
            }
         }
      } else {
         throw new IOException("Невідома версія формату");
      }
   }

   public StudioProjects.Version info(String var1, String var2) throws IOException {
      DataInputStream var3 = open(this.versionPath(var1, var2));

      StudioProjects.Version var4;
      try {
         var4 = header(var3, var2);
      } catch (Throwable var7) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (var3 != null) {
         var3.close();
      }

      return var4;
   }

   public StudioDocument read(String var1, String var2) throws IOException {
      DataInputStream var3 = open(this.versionPath(var1, var2));

      StudioDocument var18;
      try {
         StudioProjects.Version var4 = header(var3, var2);
         BlockEntry[] var5 = new BlockEntry[var4.materials.size()];
         int var6 = 0;

         for (String var8 : var4.materials.keySet()) {
            BlockEntry var9 = resolve(var8);
            if (var9 == null) {
               throw new IOException("Відсутній блок: " + var8 + " (встановіть потрібний мод)");
            }

            var5[var6++] = var9;
         }

         StudioDocument var15 = new StudioDocument(var4.name, var4.w, var4.h, var4.l);
         BlockEntry[] var16 = new BlockEntry[var4.w * var4.h * var4.l];
         int[] var17 = (int[])var4.counts.clone();
         int var10 = 0;

         while (var10 < var16.length) {
            int var11 = var3.readInt();
            int var12 = var3.readInt();
            if (var11 < 1 || var11 > var16.length - var10 || var12 < 0 || var12 >= var5.length || var11 > var17[var12]) {
               throw new IOException("Пошкоджені дані версії");
            }

            Arrays.fill(var16, var10, var10 + var11, var5[var12]);
            var17[var12] -= var11;
            var10 += var11;
         }

         if (var3.read() != -1) {
            throw new IOException("Зайві дані");
         }

         var15.restoreSnapshot(new StudioDocument.Snapshot(var4.w, var4.h, var4.l, var16));
         var18 = var15;
      } catch (Throwable var14) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }
         }

         throw var14;
      }

      if (var3 != null) {
         var3.close();
      }

      return var18;
   }

   public static final class Project {
      public final String id;
      public String name;
      public String folder;
      public String tags;
      public String notes;
      public int budget;

      Project(String var1, String var2, String var3, String var4, String var5, int var6) {
         this.id = var1;
         this.name = var2;
         this.folder = var3;
         this.tags = var4;
         this.notes = var5;
         this.budget = var6;
      }
   }

   public static final class Version {
      public final String id;
      public final String name;
      public final int w;
      public final int h;
      public final int l;
      public final int solid;
      public final Map<String, Integer> materials;
      public final Set<String> dependencies;
      private int[] counts;

      private Version(String var1, String var2, int var3, int var4, int var5, Map<String, Integer> var6, int[] var7) {
         this.id = var1;
         this.name = var2;
         this.w = var3;
         this.h = var4;
         this.l = var5;
         this.materials = Collections.unmodifiableMap(var6);
         this.counts = var7;
         TreeSet var8 = new TreeSet();
         int var9 = 0;

         for (Entry<String, Integer> var11 : (java.util.Set<Entry<String, Integer>>)(java.util.Set)var6.entrySet()) {
            String var12 = (String)var11.getKey();
            if (!"minecraft:air".equals(var12)) {
               var9 += var11.getValue();
               var8.add(var12.substring(0, var12.indexOf(58)));
            }
         }

         this.solid = var9;
         var8.remove("minecraft");
         this.dependencies = Collections.unmodifiableSet(var8);
      }

      public Set<String> missingBlocks() {
         TreeSet var1 = new TreeSet();

         for (String var3 : this.materials.keySet()) {
            if (StudioProjects.resolve(var3) == null) {
               var1.add(var3);
            }
         }

         return var1;
      }
   }
}
