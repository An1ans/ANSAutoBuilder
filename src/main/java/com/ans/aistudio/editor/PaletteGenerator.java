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

   public static StudioDocument buildPaletteBoard(int index) {
      byte value = 5;
      byte value2 = 5;
      StudioDocument studioDocument = new StudioDocument("BlockPalette_" + (index + 1), value2 * 3, value * 3, 2);

      for (int index2 = 0; index2 < value; index2++) {
         String[] textArray = GRADIENTS[(Math.abs(index) + index2) % GRADIENTS.length];

         for (int index3 = 0; index3 < value2; index3++) {
            BlockEntry parse2 = BlockEntry.parse(textArray[index3]);

            for (int index4 = 0; index4 < 3; index4++) {
               for (int index5 = 0; index5 < 3; index5++) {
                  studioDocument.setBlockRaw(index3 * 3 + index4, (value - 1 - index2) * 3 + index5, 0, parse2);
               }
            }
         }
      }

      return studioDocument;
   }

   public static BlockEntry[] getFiveBlockGradient(int index) {
      String[] textArray = GRADIENTS[Math.abs(index) % GRADIENTS.length];
      BlockEntry[] blockEntry = new BlockEntry[textArray.length];

      for (int index2 = 0; index2 < textArray.length; index2++) {
         blockEntry[index2] = BlockEntry.parse(textArray[index2]);
      }

      return blockEntry;
   }
}
