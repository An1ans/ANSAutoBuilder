package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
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
import net.minecraft.client.Minecraft;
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

   public StudioProjects(Path path9) {
      this.root = path9;
   }

   private static StudioProjects shared;
   /** Starts the name of a version the editor made by itself. Old projects have none. */
   private static final String AUTO = "[авто] ";
   private static final int MAX_AUTO = 16;

   public static synchronized StudioProjects shared() {
      if (shared == null) {
         shared = new StudioProjects(new File(Minecraft.getMinecraft().mcDataDir, "ans-studio-projects").toPath());
      }
      return shared;
   }

   /** Keeps the scheme in the project without asking; the oldest automatic versions make room. */
   public synchronized void autoVersion(String id, StudioDocument.Snapshot snapshot) throws IOException {
      Project project = this.find(id);
      if (project == null) return;
      List<String> automatic = new ArrayList<>();
      for (String version : this.versions(id)) {
         try {
            if (this.info(id, version).automatic) automatic.add(version);
         } catch (IOException damaged) {
            // Left for the player to look at.
         }
      }
      for (int i = MAX_AUTO - 1; i < automatic.size(); i++) this.deleteVersion(id, automatic.get(i));
      this.saveVersion(project, AUTO + project.name, snapshot);
   }

   public Project find(String id) throws IOException {
      for (Project project : this.list()) if (project.id.equals(id)) return project;
      return null;
   }

   public synchronized void deleteVersion(String id, String version) throws IOException {
      Files.deleteIfExists(this.versionPath(id, version));
   }

   public synchronized void delete(String id) throws IOException {
      Path folder = this.projectDir(id);
      List<Path> files = new ArrayList<>();
      try (DirectoryStream<Path> all = Files.newDirectoryStream(folder)) {
         for (Path file : all) files.add(file);
      }
      for (Path file : files) Files.deleteIfExists(file);
      Files.delete(folder);
   }

   /** A new project with all versions of this one. */
   public synchronized Project duplicate(Project from) throws IOException {
      Project copy = this.create(from.name + " (копія)", from.folder, from.tags, from.notes, from.budget);
      try {
         if (this.usage() + this.size(from.id) > STORAGE_LIMIT) throw new IOException("Ліміт сховища 512 МіБ");
         for (String version : this.versions(from.id)) Files.copy(this.versionPath(from.id, version), this.versionPath(copy.id, version));
         return copy;
      } catch (IOException e) {
         this.delete(copy.id);
         throw e;
      }
   }

   private long size(String id) throws IOException {
      long size = 0;
      for (String version : this.versions(id)) size += Files.size(this.versionPath(id, version));
      return size;
   }

   private Path projectDir(String string98) throws IOException {
      if (string98 != null && string98.matches("[0-9a-f]{32}")) {
         Path path9 = this.root.resolve(string98);
         if (Files.isSymbolicLink(path9)) {
            throw new IOException("Зовнішня папка проєкту не дозволена");
         } else {
            return path9;
         }
      } else {
         throw new IOException("Некоректний ID проєкту");
      }
   }

   private Path versionPath(String string98, String string99) throws IOException {
      if (string99 != null && string99.matches("[0-9]{13}-[0-9a-f]{8}")) {
         Path path9 = this.projectDir(string98).resolve(string99 + ".ansproj");
         if (Files.isSymbolicLink(path9)) {
            throw new IOException("Зовнішня версія не дозволена");
         } else {
            return path9;
         }
      } else {
         throw new IOException("Некоректна версія");
      }
   }

   private static String clean(String string98, int value241, String string99) {
      if (string98 == null) {
         return string99;
      } else {
         string98 = string98.trim().replaceAll("[\\p{Cntrl}]", " ");
         if (string98.length() > value241) {
            string98 = string98.substring(0, value241);
         }

         return string98.isEmpty() ? string99 : string98;
      }
   }

   public synchronized StudioProjects.Project create(String string98, String string99, String string100, String string101, int value241) throws IOException {
      Files.createDirectories(this.root);
      if (this.list().size() >= 128) {
         throw new IOException("Ліміт 128 проєктів");
      } else {
         String string102 = UUID.randomUUID().toString().replace("-", "");
         Files.createDirectory(this.projectDir(string102));
         StudioProjects.Project project2 = new StudioProjects.Project(string102, string98, string99, string100, string101, value241);

         try {
            this.saveMeta(project2);
            return project2;
         } catch (IOException iOException4) {
            Files.deleteIfExists(this.projectDir(string102));
            throw iOException4;
         }
      }
   }

   public synchronized void saveMeta(StudioProjects.Project project2) throws IOException {
      project2.name = clean(project2.name, 80, "Без назви");
      project2.folder = clean(project2.folder, 100, "Основні");
      project2.tags = clean(project2.tags, 160, "");
      project2.notes = clean(project2.notes, 1000, "");
      project2.budget = Math.max(0, Math.min(2097152, project2.budget));
      Path path9 = this.projectDir(project2.id);
      if (!Files.isDirectory(path9, LinkOption.NOFOLLOW_LINKS)) {
         throw new IOException("Проєкт відсутній");
      } else {
         Path path10 = path9.resolve("project.properties");
         Properties properties = new Properties();
         properties.setProperty("name", project2.name);
         properties.setProperty("folder", project2.folder);
         properties.setProperty("tags", project2.tags);
         properties.setProperty("notes", project2.notes);
         properties.setProperty("budget", Integer.toString(project2.budget));
         Path path11 = Files.createTempFile(path9, "meta-", ".tmp");

         try {
            BufferedWriter bufferedWriter2 = Files.newBufferedWriter(path11, StandardCharsets.UTF_8);

            try {
               properties.store(bufferedWriter2, "ANS Studio Project");
            } catch (Throwable throwable26) {
               if (bufferedWriter2 != null) {
                  try {
                     bufferedWriter2.close();
                  } catch (Throwable throwable27) {
                     throwable26.addSuppressed(throwable27);
                  }
               }

               throw throwable26;
            }

            if (bufferedWriter2 != null) {
               bufferedWriter2.close();
            }

            move(path11, path10, true);
         } finally {
            Files.deleteIfExists(path11);
         }
      }
   }

   private static void move(Path path9, Path path10, boolean flag38) throws IOException {
      try {
         if (flag38) {
            Files.move(path9, path10, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } else {
            Files.move(path9, path10, StandardCopyOption.ATOMIC_MOVE);
         }
      } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException5) {
         if (flag38) {
            Files.move(path9, path10, StandardCopyOption.REPLACE_EXISTING);
         } else {
            Files.move(path9, path10);
         }
      }
   }

   public List<StudioProjects.Project> list() throws IOException {
      ArrayList<StudioProjects.Project> arrayList9 = new ArrayList<>();
      if (!Files.isDirectory(this.root)) {
         return arrayList9;
      } else {
         DirectoryStream<Path> directoryStream = Files.newDirectoryStream(this.root);

         try {
            for (Path path9 : directoryStream) {
               String fileName3 = path9.getFileName().toString();
               if (fileName3.matches("[0-9a-f]{32}") && Files.isDirectory(path9, LinkOption.NOFOLLOW_LINKS)) {
                  Path path10 = path9.resolve("project.properties");
                  if (Files.isRegularFile(path10, LinkOption.NOFOLLOW_LINKS) && Files.size(path10) <= 16384L) {
                     try {
                        BufferedReader bufferedReader = Files.newBufferedReader(path10, StandardCharsets.UTF_8);

                        try {
                           Properties properties = new Properties();
                           properties.load(bufferedReader);
                           int property = Integer.parseInt(properties.getProperty("budget", "0"));
                           arrayList9.add(
                              new StudioProjects.Project(
                                 fileName3,
                                 clean(properties.getProperty("name"), 80, "Без назви"),
                                 clean(properties.getProperty("folder"), 100, "Основні"),
                                 clean(properties.getProperty("tags"), 160, ""),
                                 clean(properties.getProperty("notes"), 1000, ""),
                                 Math.max(0, Math.min(2097152, property))
                              )
                           );
                        } catch (Throwable throwable26) {
                           if (bufferedReader != null) {
                              try {
                                 bufferedReader.close();
                              } catch (Throwable throwable27) {
                                 throwable26.addSuppressed(throwable27);
                              }
                           }

                           throw throwable26;
                        }

                        if (bufferedReader != null) {
                           bufferedReader.close();
                        }
                     } catch (IllegalArgumentException illegalArgumentException3) {
                     }

                     if (arrayList9.size() >= 128) {
                        break;
                     }
                  }
               }
            }
         } catch (Throwable throwable28) {
            if (directoryStream != null) {
               try {
                  directoryStream.close();
               } catch (Throwable throwable29) {
                  throwable28.addSuppressed(throwable29);
               }
            }

            throw throwable28;
         }

         if (directoryStream != null) {
            directoryStream.close();
         }

         Collections.sort(arrayList9, (item7, item8) -> {
            int value241 = item7.folder.compareToIgnoreCase(item8.folder);
            return value241 == 0 ? item7.name.compareToIgnoreCase(item8.name) : value241;
         });
         return arrayList9;
      }
   }

   public List<String> versions(String string98) throws IOException {
      ArrayList arrayList9 = new ArrayList();
      Path path9 = this.projectDir(string98);
      DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path9, "*.ansproj");

      try {
         for (Path path10 : directoryStream) {
            String fileName3 = path10.getFileName().toString().replaceFirst("[.]ansproj$", "");
            if (fileName3.matches("[0-9]{13}-[0-9a-f]{8}") && Files.isRegularFile(path10, LinkOption.NOFOLLOW_LINKS)) {
               arrayList9.add(fileName3);
            }
         }
      } catch (Throwable throwable26) {
         if (directoryStream != null) {
            try {
               directoryStream.close();
            } catch (Throwable throwable27) {
               throwable26.addSuppressed(throwable27);
            }
         }

         throw throwable26;
      }

      if (directoryStream != null) {
         directoryStream.close();
      }

      Collections.sort(arrayList9, Collections.reverseOrder());
      return arrayList9;
   }

   private long usage() throws IOException {
      long value241 = 0L;

      for (StudioProjects.Project project2 : this.list()) {
         for (String string98 : this.versions(project2.id)) {
            value241 += Files.size(this.versionPath(project2.id, string98));
            if (value241 > 536870912L) {
               return value241;
            }
         }
      }

      return value241;
   }

   private static String spec(BlockEntry blockEntry60) {
      String string98 = blockEntry60.registryName;
      if (string98 == null || "minecraft:air".equals(string98) && !blockEntry60.isAir()) {
         String nameForObject2 = Block.blockRegistry.getNameForObject(blockEntry60.block);
         string98 = nameForObject2 == null ? string98 : nameForObject2.toString();
      }

      if (string98 != null && string98.contains(":")) {
         return blockEntry60.meta == 0 ? string98 : string98 + ":" + blockEntry60.meta;
      } else {
         throw new IllegalArgumentException("Не зареєстрований блок");
      }
   }

   private static BlockEntry resolve(String string98) {
      if ("minecraft:air".equals(string98)) {
         return BlockEntry.AIR;
      } else {
         int value241 = string98.lastIndexOf(58);
         int value242 = 0;
         String string99 = string98;

         try {
            if (value241 != string98.indexOf(58)) {
               value242 = Integer.parseInt(string98.substring(value241 + 1));
               string99 = string98.substring(0, value241);
            }
         } catch (NumberFormatException numberFormatException2) {
            return null;
         }

         if (value242 >= 0 && value242 <= 15 && string99.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+")) {
            Block object7 = (Block)GameData.getBlockRegistry().getObject(string99);
            if (object7 == null || object7 == Blocks.air) {
               object7 = Block.getBlockFromName(string99);
            }

            return object7 != null && object7 != Blocks.air ? new BlockEntry(object7, value242) : null;
         } else {
            return null;
         }
      }
   }

   public synchronized String saveVersion(StudioProjects.Project project2, String string98, StudioDocument.Snapshot snapshot5) throws IOException {
      Path path9 = this.projectDir(project2.id);
      if (!Files.isDirectory(path9)) {
         throw new IOException("Проєкт відсутній");
      } else if (this.versions(project2.id).size() >= 64) {
         throw new IOException("Ліміт 64 версії. Створіть інший проєкт.");
      } else {
         long value241 = this.usage();
         if (value241 >= 536870912L) {
            throw new IOException("Ліміт сховища 512 МіБ");
         } else {
            string98 = clean(string98, 120, project2.name);
            LinkedHashMap linkedHashMap2 = new LinkedHashMap();
            HashMap hashMap8 = new HashMap();
            int[] intArray26 = new int[65536];
            int[] intArray27 = new int[snapshot5.voxels.length];

            for (int index307 = 0; index307 < intArray27.length; index307++) {
               BlockEntry blockEntry60 = snapshot5.voxels[index307];
               Integer integer5 = (Integer)hashMap8.get(blockEntry60);
               if (integer5 == null) {
                  String string99 = spec(blockEntry60);
                  integer5 = (Integer)linkedHashMap2.get(string99);
                  if (integer5 == null) {
                     integer5 = linkedHashMap2.size();
                     if (integer5 >= 65536 || string99.length() > 512) {
                        throw new IOException("Завелика палітра");
                     }

                     linkedHashMap2.put(string99, integer5);
                  }

                  hashMap8.put(blockEntry60, integer5);
               }

               intArray26[integer5]++;
               intArray27[index307] = integer5;
            }

            String string100 = Long.toString(System.currentTimeMillis()) + "-" + UUID.randomUUID().toString().substring(0, 8);
            Path path10 = Files.createTempFile(path9, "version-", ".tmp");
            Path path11 = this.versionPath(project2.id, string100);

            String string101;
            try {
               DataOutputStream dataOutputStream3 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(path10))));

               try {
                  dataOutputStream3.writeInt(1095652176);
                  dataOutputStream3.writeInt(1);
                  dataOutputStream3.writeUTF(string98);
                  dataOutputStream3.writeInt(snapshot5.width);
                  dataOutputStream3.writeInt(snapshot5.height);
                  dataOutputStream3.writeInt(snapshot5.length);
                  dataOutputStream3.writeInt(linkedHashMap2.size());

                  for (Entry<String, Integer> entry6 : (java.util.Set<Entry<String, Integer>>)(java.util.Set)linkedHashMap2.entrySet()) {
                     dataOutputStream3.writeUTF((String)entry6.getKey());
                     dataOutputStream3.writeInt(intArray26[entry6.getValue()]);
                  }

                  int value242 = 0;

                  while (value242 < intArray27.length) {
                     int value243 = value242 + 1;

                     while (value243 < intArray27.length && intArray27[value242] == intArray27[value243]) {
                        value243++;
                     }

                     dataOutputStream3.writeInt(value243 - value242);
                     dataOutputStream3.writeInt(intArray27[value242]);
                     value242 = value243;
                  }
               } catch (Throwable throwable26) {
                  try {
                     dataOutputStream3.close();
                  } catch (Throwable throwable27) {
                     throwable26.addSuppressed(throwable27);
                  }

                  throw throwable26;
               }

               dataOutputStream3.close();
               if (Files.size(path10) + value241 > 536870912L) {
                  throw new IOException("Ліміт сховища 512 МіБ");
               }

               move(path10, path11, false);
               string101 = string100;
            } finally {
               Files.deleteIfExists(path10);
            }

            return string101;
         }
      }
   }

   private static DataInputStream open(Path path9) throws IOException {
      if (Files.isRegularFile(path9, LinkOption.NOFOLLOW_LINKS) && Files.size(path9) <= 33554432L) {
         return new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(path9))));
      } else {
         throw new IOException("Пошкоджена версія");
      }
   }

   private static StudioProjects.Version header(DataInputStream dataInputStream4, String string98) throws IOException {
      if (dataInputStream4.readInt() == 1095652176 && dataInputStream4.readInt() == 1) {
         String string99 = dataInputStream4.readUTF();
         if (string99.length() > 120) {
            throw new IOException("Некоректна назва");
         } else {
            int value241 = dataInputStream4.readInt();
            int value242 = dataInputStream4.readInt();
            int value243 = dataInputStream4.readInt();
            if (value241 >= 1 && value242 >= 1 && value243 >= 1 && value241 <= 512 && value242 <= 512 && value243 <= 512 && (long)value241 * value242 * value243 <= 2097152L) {
               int value244 = dataInputStream4.readInt();
               if (value244 >= 1 && value244 <= 65536 && value244 <= value241 * value242 * value243) {
                  int[] intArray26 = new int[value244];
                  LinkedHashMap linkedHashMap2 = new LinkedHashMap();
                  long value245 = 0L;

                  for (int index307 = 0; index307 < value244; index307++) {
                     String string100 = dataInputStream4.readUTF();
                     int value246 = dataInputStream4.readInt();
                     if (string100.length() > 512
                        || !string100.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+(:[0-9]{1,2})?")
                        || value246 < 1
                        || linkedHashMap2.put(string100, value246) != null) {
                        throw new IOException("Некоректний матеріал");
                     }

                     intArray26[index307] = value246;
                     value245 += value246;
                     if (value245 > value241 * value242 * value243) {
                        throw new IOException("Некоректні кількості");
                     }
                  }

                  if (value245 != value241 * value242 * value243) {
                     throw new IOException("Неповна версія");
                  } else {
                     return new StudioProjects.Version(string98, string99, value241, value242, value243, linkedHashMap2, intArray26);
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

   public StudioProjects.Version info(String string98, String string99) throws IOException {
      DataInputStream dataInputStream4 = open(this.versionPath(string98, string99));

      StudioProjects.Version version2;
      try {
         version2 = header(dataInputStream4, string99);
      } catch (Throwable throwable26) {
         if (dataInputStream4 != null) {
            try {
               dataInputStream4.close();
            } catch (Throwable throwable27) {
               throwable26.addSuppressed(throwable27);
            }
         }

         throw throwable26;
      }

      if (dataInputStream4 != null) {
         dataInputStream4.close();
      }

      return version2;
   }

   public StudioDocument read(String string98, String string99) throws IOException {
      DataInputStream dataInputStream4 = open(this.versionPath(string98, string99));

      StudioDocument studioDocument31;
      try {
         StudioProjects.Version version2 = header(dataInputStream4, string99);
         BlockEntry[] blockEntryArray3 = new BlockEntry[version2.materials.size()];
         int value241 = 0;

         for (String string100 : version2.materials.keySet()) {
            BlockEntry blockEntry60 = resolve(string100);
            if (blockEntry60 == null) {
               throw new IOException("Відсутній блок: " + string100 + " (встановіть потрібний мод)");
            }

            blockEntryArray3[value241++] = blockEntry60;
         }

         StudioDocument studioDocument32 = new StudioDocument(version2.name, version2.w, version2.h, version2.l);
         BlockEntry[] blockEntryArray4 = new BlockEntry[version2.w * version2.h * version2.l];
         int[] intArray26 = (int[])version2.counts.clone();
         int value242 = 0;

         while (value242 < blockEntryArray4.length) {
            int value243 = dataInputStream4.readInt();
            int value244 = dataInputStream4.readInt();
            if (value243 < 1 || value243 > blockEntryArray4.length - value242 || value244 < 0 || value244 >= blockEntryArray3.length || value243 > intArray26[value244]) {
               throw new IOException("Пошкоджені дані версії");
            }

            Arrays.fill(blockEntryArray4, value242, value242 + value243, blockEntryArray3[value244]);
            intArray26[value244] -= value243;
            value242 += value243;
         }

         if (dataInputStream4.read() != -1) {
            throw new IOException("Зайві дані");
         }

         studioDocument32.restoreSnapshot(new StudioDocument.Snapshot(version2.w, version2.h, version2.l, blockEntryArray4));
         studioDocument31 = studioDocument32;
      } catch (Throwable throwable26) {
         if (dataInputStream4 != null) {
            try {
               dataInputStream4.close();
            } catch (Throwable throwable27) {
               throwable26.addSuppressed(throwable27);
            }
         }

         throw throwable26;
      }

      if (dataInputStream4 != null) {
         dataInputStream4.close();
      }

      return studioDocument31;
   }

   public static final class Project {
      public final String id;
      public String name;
      public String folder;
      public String tags;
      public String notes;
      public int budget;

      Project(String string98, String string99, String string100, String string101, String string102, int value241) {
         this.id = string98;
         this.name = string99;
         this.folder = string100;
         this.tags = string101;
         this.notes = string102;
         this.budget = value241;
      }
   }

   public static final class Version {
      public final String id;
      public final String name;
      /** Made by the editor itself, not by the player. */
      public final boolean automatic;
      public final int w;
      public final int h;
      public final int l;
      public final int solid;
      public final Map<String, Integer> materials;
      public final Set<String> dependencies;
      private int[] counts;

      private Version(String string98, String string99, int value241, int value242, int value243, Map<String, Integer> map10, int[] intArray26) {
         this.id = string98;
         this.automatic = string99.startsWith(AUTO);
         this.name = this.automatic ? string99.substring(AUTO.length()) : string99;
         this.w = value241;
         this.h = value242;
         this.l = value243;
         this.materials = Collections.unmodifiableMap(map10);
         this.counts = intArray26;
         TreeSet treeSet = new TreeSet();
         int value244 = 0;

         for (Entry<String, Integer> entry6 : (java.util.Set<Entry<String, Integer>>)(java.util.Set)map10.entrySet()) {
            String key2 = (String)entry6.getKey();
            if (!"minecraft:air".equals(key2)) {
               value244 += entry6.getValue();
               treeSet.add(key2.substring(0, key2.indexOf(58)));
            }
         }

         this.solid = value244;
         treeSet.remove("minecraft");
         this.dependencies = Collections.unmodifiableSet(treeSet);
      }

      public Set<String> missingBlocks() {
         TreeSet treeSet = new TreeSet();

         for (String string98 : this.materials.keySet()) {
            if (StudioProjects.resolve(string98) == null) {
               treeSet.add(string98);
            }
         }

         return treeSet;
      }
   }
}
