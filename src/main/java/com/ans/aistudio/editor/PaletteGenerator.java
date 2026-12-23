package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class PaletteGenerator {
   private static final String[][] GRADIENTS = new String[][]{
      {"minecraft:obsidian", "minecraft:coal_block", "minecraft:stonebrick", "minecraft:cobblestone", "minecraft:quartz_block"},
      {"minecraft:stained_hardened_clay:15", "minecraft:stained_hardened_clay:12", "minecraft:planks:1", "minecraft:planks:0", "minecraft:sandstone"},
      {"minecraft:stained_hardened_clay:11", "minecraft:wool:11", "minecraft:stained_hardened_clay:9", "minecraft:wool:3", "minecraft:diamond_block"},
      {"minecraft:netherrack", "minecraft:stained_hardened_clay:14", "minecraft:brick_block", "minecraft:stained_hardened_clay:1", "minecraft:gold_block"},
      {"minecraft:stained_hardened_clay:13", "minecraft:wool:13", "minecraft:stained_hardened_clay:5", "minecraft:wool:5", "minecraft:emerald_block"},
      {"minecraft:obsidian", "chisel:factoryblock", "gregtech:gt.blockcasings1:11", "minecraft:iron_block", "minecraft:quartz_block"},
      {"minecraft:stained_hardened_clay:10", "minecraft:wool:10", "minecraft:wool:2", "minecraft:wool:6", "minecraft:wool:0"}
   };

   private PaletteGenerator() {
   }

   public static StudioDocument buildPaletteBoard(int var0) {
      byte var1 = 5;
      byte var2 = 5;
      StudioDocument var3 = new StudioDocument("BlockPalette_" + (var0 + 1), var2 * 3, var1 * 3, 2);

      for (int var4 = 0; var4 < var1; var4++) {
         String[] var5 = GRADIENTS[(Math.abs(var0) + var4) % GRADIENTS.length];

         for (int var6 = 0; var6 < var2; var6++) {
            BlockEntry var7 = BlockEntry.parse(var5[var6]);

            for (int var8 = 0; var8 < 3; var8++) {
               for (int var9 = 0; var9 < 3; var9++) {
                  var3.setBlockRaw(var6 * 3 + var8, (var1 - 1 - var4) * 3 + var9, 0, var7);
               }
            }
         }
      }

      return var3;
   }

   public static BlockEntry[] getFiveBlockGradient(int var0) {
      String[] var1 = GRADIENTS[Math.abs(var0) % GRADIENTS.length];
      BlockEntry[] var2 = new BlockEntry[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         var2[var3] = BlockEntry.parse(var1[var3]);
      }

      return var2;
   }
}
