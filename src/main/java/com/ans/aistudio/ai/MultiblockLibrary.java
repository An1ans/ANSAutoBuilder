package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class MultiblockLibrary {
   private MultiblockLibrary() {
   }

   public static int stampModule(StudioDocument studioDocument19, MultiblockLibrary.ModuleType moduleType, int value161, int value162, int value163) {
      BlockEntry blockEntry42 = BlockEntry.parse("minecraft:iron_block");
      BlockEntry blockEntry43 = BlockEntry.parse("minecraft:gold_block");
      BlockEntry blockEntry44 = BlockEntry.parse("minecraft:glass");
      BlockEntry blockEntry45 = BlockEntry.parse("minecraft:obsidian");
      BlockEntry blockEntry46 = BlockEntry.parse("minecraft:glowstone");
      studioDocument19.beginAction("Snap: " + moduleType.label);
      int value164 = 0;
      switch (moduleType) {
         case EBF:
            for (int index234 = 0; index234 < 4; index234++) {
               for (int index235 = 0; index235 < 3; index235++) {
                  for (int index236 = 0; index236 < 3; index236++) {
                     if (index234 == 0 || index234 == 3) {
                        studioDocument19.setBlockWithHistory(value161 + index236, value162 + index234, value163 + index235, blockEntry42);
                        value164++;
                     } else if (index236 != 1 || index235 != 1) {
                        studioDocument19.setBlockWithHistory(value161 + index236, value162 + index234, value163 + index235, blockEntry43);
                        value164++;
                     }
                  }
               }
            }
            break;
         case CLEANROOM:
            for (int index237 = 0; index237 < 7; index237++) {
               for (int index238 = 0; index238 < 9; index238++) {
                  for (int index239 = 0; index239 < 9; index239++) {
                     boolean flag30 = index239 == 0 || index239 == 8 || index237 == 0 || index237 == 6 || index238 == 0 || index238 == 8;
                     if (flag30) {
                        BlockEntry blockEntry47 = index237 == 6 && index239 > 0 && index239 < 8 && index238 > 0 && index238 < 8
                           ? blockEntry46
                           : (index237 < 2 || index237 > 4 || index239 != 0 && index239 != 8 && index238 != 0 && index238 != 8 || index239 == 0 && index238 == 0 ? blockEntry42 : blockEntry44);
                        studioDocument19.setBlockWithHistory(value161 + index239, value162 + index237, value163 + index238, blockEntry47);
                        value164++;
                     }
                  }
               }
            }
            break;
         case ASSLINE:
            for (int index240 = 0; index240 < 16; index240++) {
               for (int index241 = 0; index241 < 3; index241++) {
                  studioDocument19.setBlockWithHistory(value161 + index240, value162, value163 + index241, blockEntry42);
                  studioDocument19.setBlockWithHistory(value161 + index240, value162 + 3, value163 + index241, blockEntry45);
                  value164 += 2;
               }

               studioDocument19.setBlockWithHistory(value161 + index240, value162 + 1, value163, blockEntry44);
               studioDocument19.setBlockWithHistory(value161 + index240, value162 + 2, value163, blockEntry44);
               studioDocument19.setBlockWithHistory(value161 + index240, value162 + 1, value163 + 2, blockEntry44);
               studioDocument19.setBlockWithHistory(value161 + index240, value162 + 2, value163 + 2, blockEntry44);
               value164 += 4;
            }
            break;
         case FUSION_RING:
            byte value165 = 6;
            int value166 = value161 + 7;
            int value167 = value163 + 7;

            for (int index242 = -value165; index242 <= value165; index242++) {
               for (int index243 = -value165; index243 <= value165; index243++) {
                  double value168 = Math.sqrt(index243 * index243 + index242 * index242);
                  if (value168 >= value165 - 1.2 && value168 <= value165 + 0.6) {
                     studioDocument19.setBlockWithHistory(value166 + index243, value162, value167 + index242, blockEntry42);
                     studioDocument19.setBlockWithHistory(value166 + index243, value162 + 1, value167 + index242, blockEntry43);
                     studioDocument19.setBlockWithHistory(value166 + index243, value162 + 2, value167 + index242, blockEntry42);
                     value164 += 3;
                  }
               }
            }
            break;
         case LCR:
            for (int index244 = 0; index244 < 3; index244++) {
               for (int index245 = 0; index245 < 3; index245++) {
                  for (int index246 = 0; index246 < 3; index246++) {
                     if (index246 == 1 && index244 == 1 && index245 == 1) {
                        studioDocument19.setBlockWithHistory(value161 + index246, value162 + index244, value163 + index245, blockEntry43);
                     } else {
                        studioDocument19.setBlockWithHistory(value161 + index246, value162 + index244, value163 + index245, blockEntry45);
                     }

                     value164++;
                  }
               }
            }
      }

      studioDocument19.commitAction();
      return value164;
   }

   public static int tierSwap(StudioDocument studioDocument19, int value161, int value162) {
      String[] stringArray8 = new String[]{
         "minecraft:cobblestone", "minecraft:stonebrick", "minecraft:iron_block", "minecraft:gold_block", "minecraft:obsidian", "minecraft:quartz_block"
      };
      int value163 = Math.max(0, Math.min(stringArray8.length - 1, value161));
      int value164 = Math.max(0, Math.min(stringArray8.length - 1, value162));
      return value163 == value164 ? 0 : studioDocument19.replaceBlock(BlockEntry.parse(stringArray8[value163]), BlockEntry.parse(stringArray8[value164]));
   }

   public static enum ModuleType {
      EBF("EBF (3x4x3)"),
      CLEANROOM("Cleanroom (9x7x9)"),
      ASSLINE("AssLine (16x4x3)"),
      FUSION_RING("Fusion Ring (15x3x15)"),
      LCR("LCR (3x3x3)");

      public final String label;

      private ModuleType(String nullxx) {
         this.label = nullxx;
      }

      public MultiblockLibrary.ModuleType next() {
         MultiblockLibrary.ModuleType[] moduleTypeArray = values();
         return moduleTypeArray[(this.ordinal() + 1) % moduleTypeArray.length];
      }
   }
}
