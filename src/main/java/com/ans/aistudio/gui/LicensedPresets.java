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

   static boolean applies(OfflinePresetLibrary.PresetInfo var0) {
      return var0 != null && var0.archetype.startsWith("ans.licensed.blocklibrary.");
   }

   static List<OfflinePresetLibrary.PresetInfo> filter(String var0) {
      ArrayList var1 = new ArrayList();
      String var2 = var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);

      for (OfflinePresetLibrary.PresetInfo var6 : ALL) {
         if (var2.isEmpty() || var6.name.toLowerCase(Locale.ROOT).contains(var2) || var6.archetype.contains(var2) || "block library".contains(var2)) {
            var1.add(var6);
         }
      }

      return var1;
   }

   static StudioDocument build(OfflinePresetLibrary.PresetInfo var0) {
      String var1 = var0.archetype.substring("ans.licensed.blocklibrary.".length());
      if (!Arrays.asList("cabin", "pavilion", "bridge").contains(var1)) {
         return null;
      } else {
         try (InputStream var2 = LicensedPresets.class.getResourceAsStream("/assets/ans_ai_studio/licensed/" + var1 + ".ansp")) {
            if (var2 == null) {
               return null;
            } else {
               try (DataInputStream var4 = new DataInputStream(new BufferedInputStream(var2))) {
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
                           int var13 = var4.readUnsignedByte();
                           int var14 = var4.readUnsignedByte();
                           int var15 = var4.readUnsignedByte();
                           int var16 = var4.readUnsignedShort();
                           int var17 = var4.readUnsignedByte();
                           if (var10.inBounds(var13, var14, var15) && var17 <= 15) {
                              int var74 = var13 + var6 * (var15 + var8 * var14);
                              if (var11.get(var74)) {
                                 return null;
                              }

                              var11.set(var74);
                              Block var19 = Block.getBlockById(var16);
                              if (var19 != null && Block.getIdFromBlock(var19) == var16 && var16 != 0) {
                                 var10.setBlockRaw(var13, var14, var15, new BlockEntry(var19, var17));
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
         } catch (RuntimeException | IOException var68) {
            return null;
         }
      }
   }
}
