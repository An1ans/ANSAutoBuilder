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

      try (InputStream resourceAsStream = AuthorPresets.class.getResourceAsStream("/ans_author_presets/index.tsv")) {
         if (resourceAsStream == null) {
            throw new IOException("index missing");
         }

         String var5;
         try (BufferedReader var3 = new BufferedReader(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8))) {
            while ((var5 = var3.readLine()) != null) {
               if (var0.size() != 2500 && var5.length() <= 1500) {
                  String[] split2 = var5.split("\t", -1);
                  if (split2.length == 12 && split2[0].matches("[a-f0-9]{20}")) {
                     String text = null;

                     for (String[] textArray : LABELS) {
                        if (textArray[0].equals(split2[1])) {
                           text = textArray[1];
                        }
                     }

                     if (text == null) {
                        throw new IOException("unknown category");
                     }

                     AuthorPresets.Entry entry = new AuthorPresets.Entry(split2, text);
                     if (var0.put(entry.id, entry) != null) {
                        throw new IOException("duplicate preset");
                     }
                     continue;
                  }

                  throw new IOException("invalid index record");
               }

               throw new IOException("index exceeds limits");
            }
         }
      } catch (RuntimeException | IOException ioException) {
         LogManager.getLogger("ANS").warn("Unable to read bundled author preset index", ioException);
         return Collections.emptyMap();
      }

      return Collections.unmodifiableMap(var0);
   }

   static String[] categories() {
      String[] categories2 = LocalPresets.categories();
      String[] copyOf2 = Arrays.copyOf(categories2, categories2.length + LABELS.length);

      for (int index = 0; index < LABELS.length; index++) {
         copyOf2[categories2.length + index] = LABELS[index][1];
      }

      return copyOf2;
   }

   static boolean authorOnly(String text) {
      for (String[] textArray : LABELS) {
         if (textArray[1].equals(text)) {
            return true;
         }
      }

      return false;
   }

   static boolean has(OfflinePresetLibrary.PresetInfo presetInfo) {
      return presetInfo instanceof AuthorPresets.Entry;
   }

   static String credit(OfflinePresetLibrary.PresetInfo presetInfo) {
      if (!(presetInfo instanceof AuthorPresets.Entry)) {
         return "";
      } else {
         AuthorPresets.Entry entry = (AuthorPresets.Entry)presetInfo;
         return entry.creator + " · " + entry.license + " · адаптація для 1.7.10";
      }
   }

   static String source(OfflinePresetLibrary.PresetInfo presetInfo) {
      return presetInfo instanceof AuthorPresets.Entry ? ((AuthorPresets.Entry)presetInfo).source : "";
   }

   static String key(String text) {
      return text.trim().toLowerCase(Locale.ROOT).replace('’', '\'');
   }

   static List<OfflinePresetLibrary.PresetInfo> filter(String text, String text2) {
      boolean flag = "Відкрита ліцензія".equals(text) || LocalPresets.categories()[0].equals(text);
      if (!flag && !authorOnly(text)) {
         return Collections.emptyList();
      } else {
         String[] split2 = key(text2).split("\\s+");
         ArrayList arrayList = new ArrayList();

         for (AuthorPresets.Entry entry : AuthorPresets.Index.rows.values()) {
            if (flag || entry.category.equals(text)) {
               String key2 = key(entry.name + " " + entry.raw + " " + entry.creator + " " + entry.category + " " + entry.source);
               boolean flag2 = true;

               for (String text3 : split2) {
                  if (!key2.contains(text3)) {
                     flag2 = false;
                     break;
                  }
               }

               if (flag2) {
                  arrayList.add(entry);
               }
            }
         }

         return arrayList;
      }
   }

   static StudioDocument load(OfflinePresetLibrary.PresetInfo var0) throws IOException {
      if (!(var0 instanceof AuthorPresets.Entry)) {
         throw new IllegalArgumentException("not a bundled author build");
      } else {
         AuthorPresets.Entry var1 = (AuthorPresets.Entry)var0;

         try (InputStream resourceAsStream = AuthorPresets.class.getResourceAsStream("/ans_author_presets/" + var0.id.substring(4) + ".bdat")) {
            if (resourceAsStream == null) {
               throw new IOException("blueprint missing");
            } else {
               try (DataInputStream var4 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(resourceAsStream)))) {
                  if (var4.readInt() == 1095652145
                     && var4.readUnsignedShort() == var0.w
                     && var4.readUnsignedShort() == var0.h
                     && var4.readUnsignedShort() == var0.l) {
                     int index = var4.readInt();
                     int index2 = var4.readInt();
                     int index3 = 0;
                     int index4 = 0;
                     int index5 = var0.w * var0.h * var0.l;
                     if (index == var1.blocks && index2 >= 1 && index2 <= index) {
                        StudioDocument studioDocument = new StudioDocument(var0.name, var0.w, var0.h, var0.l);
                        HashMap hashMap = new HashMap();

                        for (int index6 = 0; index6 < index2; index6++) {
                           int index7 = var4.readInt();
                           int unsignedShort = var4.readUnsignedShort();
                           int unsignedShort2 = var4.readUnsignedShort();
                           if (index7 < index4 || index7 >= index5 || unsignedShort == 0 || unsignedShort > index5 - index7 || unsignedShort > index - index3) {
                              throw new IOException("run outside blueprint");
                           }

                           BlockEntry get2 = (BlockEntry)hashMap.get(unsignedShort2);
                           if (get2 == null) {
                              int index8 = unsignedShort2 >>> 4;
                              Block blockById = Block.getBlockById(index8);
                              if (index8 == 0 || blockById == null || Block.getIdFromBlock(blockById) != index8) {
                                 throw new IOException("missing legacy block " + index8);
                              }

                              get2 = new BlockEntry(blockById, unsignedShort2 & 15);
                              hashMap.put(unsignedShort2, get2);
                           }

                           for (int index9 = index7; index9 < index7 + unsignedShort; index9++) {
                              studioDocument.setBlockRaw(index9 % var0.w, index9 / (var0.w * var0.l), index9 / var0.w % var0.l, get2);
                           }

                           index4 = index7 + unsignedShort;
                           index3 += unsignedShort;
                        }

                        if (index3 != index || var4.read() != -1) {
                           throw new IOException("blueprint length");
                        } else {
                           return studioDocument;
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

      Entry(String[] textArray, String text) {
         super("web_" + textArray[0], textArray[2], text, textArray[1], Integer.parseInt(textArray[7]), Integer.parseInt(textArray[8]), Integer.parseInt(textArray[9]), "", "", "", "", "");
         this.raw = textArray[3];
         this.creator = textArray[4];
         this.license = textArray[5];
         this.source = textArray[6];
         this.blocks = Integer.parseInt(textArray[10]);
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
