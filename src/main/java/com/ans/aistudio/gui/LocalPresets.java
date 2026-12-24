package com.ans.aistudio.gui;

import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.SchematicImport;
import com.ans.aistudio.core.StudioDocument;
import com.github.lunatrius.schematica.Schematica;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;

public final class LocalPresets {
   static final String LOCAL = "Локальні схеми";
   static final String ORIGINAL = "Авторські";
   static final long LIMIT = 8388608L;
   static final Map<String, Path> byId = new HashMap<>();
   static List<OfflinePresetLibrary.PresetInfo> catalog = Collections.emptyList();
   static long scanned = 0L;
   static final String[] cats = Arrays.copyOf(OfflinePresetLibrary.CATEGORIES, OfflinePresetLibrary.CATEGORIES.length + 3);

   public static String[] categories() {
      return cats;
   }

   static boolean local(OfflinePresetLibrary.PresetInfo presetInfo) {
      return presetInfo != null && "ans.local.import".equals(presetInfo.archetype);
   }

   static void invalidate() {
      scanned = 0L;
   }

   static void scan() {
      long nanoTime2 = System.nanoTime();
      if (scanned == 0L || nanoTime2 - scanned >= 5000000000L) {
         scanned = nanoTime2;
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2 != null) {
            File mcDataDir2 = minecraft2.mcDataDir;

            File file2;
            try {
               file2 = Schematica.proxy.getPlayerSchematicDirectory(minecraft2.thePlayer, true);
            } catch (Exception exception) {
               file2 = null;
            }

            if (file2 == null) {
               file2 = new File(mcDataDir2, "schematics");
            }

            scanPaths(file2.toPath(), new File(mcDataDir2, "ans-studio-imports").toPath());
         }
      }
   }

   static void scanPaths(Path... path) {
      byId.clear();
      HashSet hashSet = new HashSet();
      ArrayList arrayList = new ArrayList();

      for (Path path2 : path) {
         if (Files.isDirectory(path2)) {
            try (Stream walk2 = Files.walk(path2, 5)) {
               Iterator iterator2 = walk2.limit(12000L).iterator();

               while (iterator2.hasNext() && arrayList.size() < 4000) {
                  Path next2 = (Path)iterator2.next();

                  try {
                     if (Files.isRegularFile(next2, LinkOption.NOFOLLOW_LINKS) && SchematicImport.supports(next2.getFileName().toString())) {
                        long size2 = Files.size(next2);
                        if (size2 > 0L && size2 <= 8388608L) {
                           Path realPath = next2.toRealPath();
                           if (hashSet.add(realPath)) {
                              String string = next2.getFileName().toString();
                              String text = "local-" + UUID.nameUUIDFromBytes(realPath.toString().getBytes(StandardCharsets.UTF_8));
                              byId.put(text, realPath);
                              arrayList.add(new OfflinePresetLibrary.PresetInfo(text, string, "Локальні схеми", "ans.local.import", 1, 1, 1, "", "", "", "", ""));
                           }
                        }
                     }
                  } catch (SecurityException | IOException ioException) {
                  }
               }
            } catch (UncheckedIOException | SecurityException | IOException ioException2) {
            }
         }
      }

      Collections.sort(
         arrayList,
         Comparator.<OfflinePresetLibrary.PresetInfo, String>comparing(value -> value.name, String.CASE_INSENSITIVE_ORDER).thenComparing(value -> value.id)
      );
      catalog = arrayList;
   }

   public static List<OfflinePresetLibrary.PresetInfo> filter(String text, String text2) {
      if (cats[0].equals(text) || "Локальні схеми".equals(text)) {
         scan();
      }

      return filterCached(text, text2);
   }

   static List<OfflinePresetLibrary.PresetInfo> filterCached(String text, String text2) {
      if ("Відкрита ліцензія".equals(text)) {
         return LicensedPresets.filter(text2);
      } else {
         boolean equals2 = cats[0].equals(text);
         boolean flag = "Авторські".equals(text);
         String text3 = text2 == null ? "" : text2.trim().toLowerCase(Locale.ROOT);
         if (flag) {
            ArrayList arrayList2 = new ArrayList();

            for (OfflinePresetLibrary.PresetInfo presetInfo2 : OfflinePresetLibrary.getAllPresets()) {
               if (presetInfo2.id.startsWith("ANS_plan_")
                  && (text3.isEmpty() || presetInfo2.name.toLowerCase(Locale.ROOT).contains(text3) || presetInfo2.id.toLowerCase(Locale.ROOT).contains(text3))) {
                  arrayList2.add(presetInfo2);
               }
            }

            return arrayList2;
         } else {
            ArrayList arrayList = "Локальні схеми".equals(text) ? new ArrayList() : new ArrayList<>(OfflinePresetLibrary.getFiltered(text, text2));
            if (!equals2 && !"Локальні схеми".equals(text)) {
               return arrayList;
            } else {
               if (equals2) {
                  arrayList.addAll(LicensedPresets.filter(text2));
               }

               for (OfflinePresetLibrary.PresetInfo presetInfo : catalog) {
                  if (text3.isEmpty() || presetInfo.name.toLowerCase(Locale.ROOT).contains(text3)) {
                     arrayList.add(presetInfo);
                  }
               }

               return arrayList;
            }
         }
      }
   }

   public static OfflinePresetLibrary.PresetInfo hover(OfflinePresetLibrary.PresetInfo presetInfo) {
      return local(presetInfo) ? null : presetInfo;
   }

   public static StudioDocument build(OfflinePresetLibrary.PresetInfo presetInfo) {
      if (LicensedPresets.applies(presetInfo)) {
         return LicensedPresets.build(presetInfo);
      } else if (!local(presetInfo)) {
         return OfflinePresetLibrary.buildPreset(presetInfo);
      } else {
         Path get2 = byId.get(presetInfo.id);

         try {
            if (get2 != null && Files.isRegularFile(get2, LinkOption.NOFOLLOW_LINKS) && Files.size(get2) <= 8388608L) {
               return SchematicImport.read(get2.toFile()).document;
            }
         } catch (RuntimeException | IOException ioException) {
         }

         return null;
      }
   }

   static {
      cats[cats.length - 3] = "Авторські";
      cats[cats.length - 2] = "Відкрита ліцензія";
      cats[cats.length - 1] = "Локальні схеми";
   }
}
