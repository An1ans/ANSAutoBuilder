package com.ans.aistudio.gui;

import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import net.minecraft.block.Block;
import org.apache.logging.log4j.LogManager;

final class AuthorPresets {
   private static final String ROOT = "/ans_author_presets/";
   private static final int MAGIC = 1095652145;
   private static final int MAX_ASSETS = 2500;
   private static final int MAX_VOLUME = 1000000;
   private static final String[][] LABELS = new String[][]{
      {"housing", "Житло · автори"},
      {"urban", "Міські будівлі · автори"},
      {"shops", "Магазини · автори"},
      {"industry", "Промисловість · автори"},
      {"transport", "Дороги й мости · автори"},
      {"landscape", "Ландшафт · автори"},
      {"infra", "Інфраструктура · автори"},
      {"decor", "Декор · автори"}
   };
   static final String OPEN = "Відкрита ліцензія";

   private AuthorPresets() {
   }

   private static Map<String, AuthorPresets.Entry> readIndex() {
      LinkedHashMap var0 = new LinkedHashMap();

      try (InputStream var1 = AuthorPresets.class.getResourceAsStream("/ans_author_presets/index.tsv")) {
         if (var1 == null) {
            throw new IOException("index missing");
         }

         String var5;
         try (BufferedReader var3 = new BufferedReader(new InputStreamReader(var1, StandardCharsets.UTF_8))) {
            while ((var5 = var3.readLine()) != null) {
               if (var0.size() != 2500 && var5.length() <= 1500) {
                  String[] var6 = var5.split("\t", -1);
                  if (var6.length == 12 && var6[0].matches("[a-f0-9]{20}")) {
                     String var7 = null;

                     for (String[] var11 : LABELS) {
                        if (var11[0].equals(var6[1])) {
                           var7 = var11[1];
                        }
                     }

                     if (var7 == null) {
                        throw new IOException("unknown category");
                     }

                     AuthorPresets.Entry var40 = new AuthorPresets.Entry(var6, var7);
                     if (var0.put(var40.id, var40) != null) {
                        throw new IOException("duplicate preset");
                     }
                     continue;
                  }

                  throw new IOException("invalid index record");
               }

               throw new IOException("index exceeds limits");
            }
         }
      } catch (RuntimeException | IOException var39) {
         LogManager.getLogger("ANS").warn("Unable to read bundled author preset index", var39);
         return Collections.emptyMap();
      }

      return Collections.unmodifiableMap(var0);
   }

   static String[] categories() {
      String[] var0 = LocalPresets.categories();
      String[] var1 = Arrays.copyOf(var0, var0.length + LABELS.length);

      for (int var2 = 0; var2 < LABELS.length; var2++) {
         var1[var0.length + var2] = LABELS[var2][1];
      }

      return var1;
   }

   static boolean authorOnly(String var0) {
      for (String[] var4 : LABELS) {
         if (var4[1].equals(var0)) {
            return true;
         }
      }

      return false;
   }

   static boolean has(OfflinePresetLibrary.PresetInfo var0) {
      return var0 instanceof AuthorPresets.Entry;
   }

   static String credit(OfflinePresetLibrary.PresetInfo var0) {
      if (!(var0 instanceof AuthorPresets.Entry)) {
         return "";
      } else {
         AuthorPresets.Entry var1 = (AuthorPresets.Entry)var0;
         return var1.creator + " · " + var1.license + " · адаптація для 1.7.10";
      }
   }

   static String source(OfflinePresetLibrary.PresetInfo var0) {
      return var0 instanceof AuthorPresets.Entry ? ((AuthorPresets.Entry)var0).source : "";
   }

   static String key(String var0) {
      return var0.trim().toLowerCase(Locale.ROOT).replace('’', '\'');
   }

   static List<OfflinePresetLibrary.PresetInfo> filter(String var0, String var1) {
      boolean var2 = "Відкрита ліцензія".equals(var0) || LocalPresets.categories()[0].equals(var0);
      if (!var2 && !authorOnly(var0)) {
         return Collections.emptyList();
      } else {
         String[] var3 = key(var1).split("\\s+");
         ArrayList var4 = new ArrayList();

         for (AuthorPresets.Entry var6 : AuthorPresets.Index.rows.values()) {
            if (var2 || var6.category.equals(var0)) {
               String var7 = key(var6.name + " " + var6.raw + " " + var6.creator + " " + var6.category + " " + var6.source);
               boolean var8 = true;

               for (String var12 : var3) {
                  if (!var7.contains(var12)) {
                     var8 = false;
                     break;
                  }
               }

               if (var8) {
                  var4.add(var6);
               }
            }
         }

         return var4;
      }
   }

   static StudioDocument load(OfflinePresetLibrary.PresetInfo var0) throws IOException {
      if (!(var0 instanceof AuthorPresets.Entry)) {
         throw new IllegalArgumentException("not a bundled author build");
      } else {
         AuthorPresets.Entry var1 = (AuthorPresets.Entry)var0;

         try (InputStream var2 = AuthorPresets.class.getResourceAsStream("/ans_author_presets/" + var0.id.substring(4) + ".bdat")) {
            if (var2 == null) {
               throw new IOException("blueprint missing");
            } else {
               try (DataInputStream var4 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(var2)))) {
                  if (var4.readInt() == 1095652145
                     && var4.readUnsignedShort() == var0.w
                     && var4.readUnsignedShort() == var0.h
                     && var4.readUnsignedShort() == var0.l) {
                     int var6 = var4.readInt();
                     int var7 = var4.readInt();
                     int var8 = 0;
                     int var9 = 0;
                     int var10 = var0.w * var0.h * var0.l;
                     if (var6 == var1.blocks && var7 >= 1 && var7 <= var6) {
                        StudioDocument var11 = new StudioDocument(var0.name, var0.w, var0.h, var0.l);
                        HashMap var12 = new HashMap();

                        for (int var13 = 0; var13 < var7; var13++) {
                           int var14 = var4.readInt();
                           int var15 = var4.readUnsignedShort();
                           int var16 = var4.readUnsignedShort();
                           if (var14 < var9 || var14 >= var10 || var15 == 0 || var15 > var10 - var14 || var15 > var6 - var8) {
                              throw new IOException("run outside blueprint");
                           }

                           BlockEntry var17 = (BlockEntry)var12.get(var16);
                           if (var17 == null) {
                              int var18 = var16 >>> 4;
                              Block var19 = Block.getBlockById(var18);
                              if (var18 == 0 || var19 == null || Block.getIdFromBlock(var19) != var18) {
                                 throw new IOException("missing legacy block " + var18);
                              }

                              var17 = new BlockEntry(var19, var16 & 15);
                              var12.put(var16, var17);
                           }

                           for (int var46 = var14; var46 < var14 + var15; var46++) {
                              var11.setBlockRaw(var46 % var0.w, var46 / (var0.w * var0.l), var46 / var0.w % var0.l, var17);
                           }

                           var9 = var14 + var15;
                           var8 += var15;
                        }

                        if (var8 != var6 || var4.read() != -1) {
                           throw new IOException("blueprint length");
                        } else {
                           return var11;
                        }
                     } else {
                        throw new IOException("blueprint count");
                     }
                  } else {
                     throw new IOException("blueprint header");
                  }
               }
            }
         }
      }
   }

   private static final class Entry extends OfflinePresetLibrary.PresetInfo {
      final String creator;
      final String license;
      final String source;
      final String raw;
      final int blocks;

      Entry(String[] var1, String var2) {
         super("web_" + var1[0], var1[2], var2, var1[1], Integer.parseInt(var1[7]), Integer.parseInt(var1[8]), Integer.parseInt(var1[9]), "", "", "", "", "");
         this.raw = var1[3];
         this.creator = var1[4];
         this.license = var1[5];
         this.source = var1[6];
         this.blocks = Integer.parseInt(var1[10]);
         if (this.w < 1
            || this.h < 1
            || this.l < 1
            || this.w > 256
            || this.h > 256
            || this.l > 256
            || (long)this.w * this.h * this.l > 1000000L
            || this.blocks < 1
            || this.blocks > this.w * this.h * this.l) {
            throw new IllegalArgumentException("source dimensions");
         }
      }
   }

   private static final class Index {
      static final Map<String, AuthorPresets.Entry> rows = AuthorPresets.readIndex();
   }
}
