package com.ans.aistudio.gui;

import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;

public final class LicensedPresets {
   static final String CATEGORY = "Відкрита ліцензія";
   private static final String TYPE = "ans.licensed.blocklibrary.";
   private static final OfflinePresetLibrary.PresetInfo[] ALL = new OfflinePresetLibrary.PresetInfo[]{
      new OfflinePresetLibrary.PresetInfo(
         "CC0_cabin", "Альпійська хатина · CC0", "Відкрита ліцензія", "ans.licensed.blocklibrary.cabin", 23, 15, 19, "", "", "", "", ""
      ),
      new OfflinePresetLibrary.PresetInfo(
         "CC0_pavilion", "Садовий павільйон · CC0", "Відкрита ліцензія", "ans.licensed.blocklibrary.pavilion", 23, 12, 19, "", "", "", "", ""
      ),
      new OfflinePresetLibrary.PresetInfo(
         "CC0_bridge", "Кам’яний місток · CC0", "Відкрита ліцензія", "ans.licensed.blocklibrary.bridge", 23, 10, 19, "", "", "", "", ""
      )
   };

   static boolean applies(OfflinePresetLibrary.PresetInfo presetInfo) {
      return presetInfo != null && presetInfo.archetype.startsWith("ans.licensed.blocklibrary.");
   }

   static List<OfflinePresetLibrary.PresetInfo> filter(String text) {
      ArrayList arrayList = new ArrayList();
      String text2 = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);

      for (OfflinePresetLibrary.PresetInfo presetInfo : ALL) {
         if (text2.isEmpty() || presetInfo.name.toLowerCase(Locale.ROOT).contains(text2) || presetInfo.archetype.contains(text2) || "block library".contains(text2)) {
            arrayList.add(presetInfo);
         }
      }

      return arrayList;
   }

   static StudioDocument build(OfflinePresetLibrary.PresetInfo var0) {
      String substring2 = var0.archetype.substring("ans.licensed.blocklibrary.".length());
      if (!Arrays.asList("cabin", "pavilion", "bridge").contains(substring2)) {
         return null;
      } else {
         try (InputStream resourceAsStream = LicensedPresets.class.getResourceAsStream("/assets/ans_ai_studio/licensed/" + substring2 + ".ansp")) {
            if (resourceAsStream == null) {
               return null;
            } else {
               try (DataInputStream var4 = new DataInputStream(new BufferedInputStream(resourceAsStream))) {
                  if (var4.readInt() != 1095652176) {
                     return null;
                  } else {
                     int var6 = var4.readUnsignedByte();
                     int var7 = var4.readUnsignedByte();
                     int var8 = var4.readUnsignedByte();
                     int var9 = var4.readInt();
                     if (var6 != var0.w || var7 != var0.h || var8 != var0.l || var9 <= 0 || var9 > var6 * var7 * var8) {
                        return null;
                     } else {
                        StudioDocument var10 = new StudioDocument(var0.name, var6, var7, var8);
                        BitSet var11 = new BitSet(var6 * var7 * var8);
                        int var12 = 0;

                        while (var12 < var9) {
                           int unsignedByte = var4.readUnsignedByte();
                           int unsignedByte2 = var4.readUnsignedByte();
                           int unsignedByte3 = var4.readUnsignedByte();
                           int unsignedShort = var4.readUnsignedShort();
                           int unsignedByte4 = var4.readUnsignedByte();
                           if (var10.inBounds(unsignedByte, unsignedByte2, unsignedByte3) && unsignedByte4 <= 15) {
                              int index = unsignedByte + var6 * (unsignedByte3 + var8 * unsignedByte2);
                              if (var11.get(index)) {
                                 return null;
                              }

                              var11.set(index);
                              Block blockById = Block.getBlockById(unsignedShort);
                              if (blockById != null && Block.getIdFromBlock(blockById) == unsignedShort && unsignedShort != 0) {
                                 var10.setBlockRaw(unsignedByte, unsignedByte2, unsignedByte3, new BlockEntry(blockById, unsignedByte4));
                                 var12++;
                                 continue;
                              }

                              return null;
                           }

                           return null;
                        }

                        return var4.read() != -1 ? null : var10;
                     }
                  }
               }
            }
         } catch (RuntimeException | IOException ioException) {
            return null;
         }
      }
   }
}
