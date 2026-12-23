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

   static boolean local(OfflinePresetLibrary.PresetInfo var0) {
      return var0 != null && "ans.local.import".equals(var0.archetype);
   }

   static void invalidate() {
      scanned = 0L;
   }

   static void scan() {
      long var0 = System.nanoTime();
      if (scanned == 0L || var0 - scanned >= 5000000000L) {
         scanned = var0;
         Minecraft var2 = Minecraft.func_71410_x();
         if (var2 != null) {
            File var3 = var2.field_71412_D;

            File var4;
            try {
               var4 = Schematica.proxy.getPlayerSchematicDirectory(var2.field_71439_g, true);
            } catch (Exception var6) {
               var4 = null;
            }

            if (var4 == null) {
               var4 = new File(var3, "schematics");
            }

            scanPaths(var4.toPath(), new File(var3, "ans-studio-imports").toPath());
         }
      }
   }

   static void scanPaths(Path... var0) {
      byId.clear();
      HashSet var1 = new HashSet();
      ArrayList var2 = new ArrayList();

      for (Path var6 : var0) {
         if (Files.isDirectory(var6)) {
            try (Stream var7 = Files.walk(var6, 5)) {
               Iterator var9 = var7.limit(12000L).iterator();

               while (var9.hasNext() && var2.size() < 4000) {
                  Path var10 = (Path)var9.next();

                  try {
                     if (Files.isRegularFile(var10, LinkOption.NOFOLLOW_LINKS) && SchematicImport.supports(var10.getFileName().toString())) {
                        long var11 = Files.size(var10);
                        if (var11 > 0L && var11 <= 8388608L) {
                           Path var13 = var10.toRealPath();
                           if (var1.add(var13)) {
                              String var14 = var10.getFileName().toString();
                              String var15 = "local-" + UUID.nameUUIDFromBytes(var13.toString().getBytes(StandardCharsets.UTF_8));
                              byId.put(var15, var13);
                              var2.add(new OfflinePresetLibrary.PresetInfo(var15, var14, "Локальні схеми", "ans.local.import", 1, 1, 1, "", "", "", "", ""));
                           }
                        }
                     }
                  } catch (SecurityException | IOException var24) {
                  }
               }
            } catch (UncheckedIOException | SecurityException | IOException var28) {
            }
         }
      }

      Collections.sort(
         var2,
         Comparator.<OfflinePresetLibrary.PresetInfo, String>comparing(var0x -> var0x.name, String.CASE_INSENSITIVE_ORDER).thenComparing(var0x -> var0x.id)
      );
      catalog = var2;
   }

   public static List<OfflinePresetLibrary.PresetInfo> filter(String var0, String var1) {
      if (cats[0].equals(var0) || "Локальні схеми".equals(var0)) {
         scan();
      }

      return filterCached(var0, var1);
   }

   static List<OfflinePresetLibrary.PresetInfo> filterCached(String var0, String var1) {
      if ("Відкрита ліцензія".equals(var0)) {
         return LicensedPresets.filter(var1);
      } else {
         boolean var2 = cats[0].equals(var0);
         boolean var3 = "Авторські".equals(var0);
         String var4 = var1 == null ? "" : var1.trim().toLowerCase(Locale.ROOT);
         if (var3) {
            ArrayList var8 = new ArrayList();

            for (OfflinePresetLibrary.PresetInfo var10 : OfflinePresetLibrary.getAllPresets()) {
               if (var10.id.startsWith("ANS_plan_")
                  && (var4.isEmpty() || var10.name.toLowerCase(Locale.ROOT).contains(var4) || var10.id.toLowerCase(Locale.ROOT).contains(var4))) {
                  var8.add(var10);
               }
            }

            return var8;
         } else {
            ArrayList var5 = "Локальні схеми".equals(var0) ? new ArrayList() : new ArrayList<>(OfflinePresetLibrary.getFiltered(var0, var1));
            if (!var2 && !"Локальні схеми".equals(var0)) {
               return var5;
            } else {
               if (var2) {
                  var5.addAll(LicensedPresets.filter(var1));
               }

               for (OfflinePresetLibrary.PresetInfo var7 : catalog) {
                  if (var4.isEmpty() || var7.name.toLowerCase(Locale.ROOT).contains(var4)) {
                     var5.add(var7);
                  }
               }

               return var5;
            }
         }
      }
   }

   public static OfflinePresetLibrary.PresetInfo hover(OfflinePresetLibrary.PresetInfo var0) {
      return local(var0) ? null : var0;
   }

   public static StudioDocument build(OfflinePresetLibrary.PresetInfo var0) {
      if (LicensedPresets.applies(var0)) {
         return LicensedPresets.build(var0);
      } else if (!local(var0)) {
         return OfflinePresetLibrary.buildPreset(var0);
      } else {
         Path var1 = byId.get(var0.id);

         try {
            if (var1 != null && Files.isRegularFile(var1, LinkOption.NOFOLLOW_LINKS) && Files.size(var1) <= 8388608L) {
               return SchematicImport.read(var1.toFile()).document;
            }
         } catch (RuntimeException | IOException var3) {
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
