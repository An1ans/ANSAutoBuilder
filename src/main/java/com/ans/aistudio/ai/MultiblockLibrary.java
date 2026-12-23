package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class MultiblockLibrary {
   private MultiblockLibrary() {
   }

   public static int stampModule(StudioDocument var0, MultiblockLibrary.ModuleType var1, int var2, int var3, int var4) {
      BlockEntry var5 = BlockEntry.parse("minecraft:iron_block");
      BlockEntry var6 = BlockEntry.parse("minecraft:gold_block");
      BlockEntry var7 = BlockEntry.parse("minecraft:glass");
      BlockEntry var8 = BlockEntry.parse("minecraft:obsidian");
      BlockEntry var9 = BlockEntry.parse("minecraft:glowstone");
      var0.beginAction("Snap: " + var1.label);
      int var10 = 0;
      switch (var1) {
         case EBF:
            for (int var21 = 0; var21 < 4; var21++) {
               for (int var25 = 0; var25 < 3; var25++) {
                  for (int var28 = 0; var28 < 3; var28++) {
                     if (var21 == 0 || var21 == 3) {
                        var0.setBlockWithHistory(var2 + var28, var3 + var21, var4 + var25, var5);
                        var10++;
                     } else if (var28 != 1 || var25 != 1) {
                        var0.setBlockWithHistory(var2 + var28, var3 + var21, var4 + var25, var6);
                        var10++;
                     }
                  }
               }
            }
            break;
         case CLEANROOM:
            for (int var20 = 0; var20 < 7; var20++) {
               for (int var24 = 0; var24 < 9; var24++) {
                  for (int var27 = 0; var27 < 9; var27++) {
                     boolean var29 = var27 == 0 || var27 == 8 || var20 == 0 || var20 == 6 || var24 == 0 || var24 == 8;
                     if (var29) {
                        BlockEntry var30 = var20 == 6 && var27 > 0 && var27 < 8 && var24 > 0 && var24 < 8
                           ? var9
                           : (var20 < 2 || var20 > 4 || var27 != 0 && var27 != 8 && var24 != 0 && var24 != 8 || var27 == 0 && var24 == 0 ? var5 : var7);
                        var0.setBlockWithHistory(var2 + var27, var3 + var20, var4 + var24, var30);
                        var10++;
                     }
                  }
               }
            }
            break;
         case ASSLINE:
            for (int var19 = 0; var19 < 16; var19++) {
               for (int var23 = 0; var23 < 3; var23++) {
                  var0.setBlockWithHistory(var2 + var19, var3, var4 + var23, var5);
                  var0.setBlockWithHistory(var2 + var19, var3 + 3, var4 + var23, var8);
                  var10 += 2;
               }

               var0.setBlockWithHistory(var2 + var19, var3 + 1, var4, var7);
               var0.setBlockWithHistory(var2 + var19, var3 + 2, var4, var7);
               var0.setBlockWithHistory(var2 + var19, var3 + 1, var4 + 2, var7);
               var0.setBlockWithHistory(var2 + var19, var3 + 2, var4 + 2, var7);
               var10 += 4;
            }
            break;
         case FUSION_RING:
            byte var18 = 6;
            int var22 = var2 + 7;
            int var26 = var4 + 7;

            for (int var14 = -var18; var14 <= var18; var14++) {
               for (int var15 = -var18; var15 <= var18; var15++) {
                  double var16 = Math.sqrt(var15 * var15 + var14 * var14);
                  if (var16 >= var18 - 1.2 && var16 <= var18 + 0.6) {
                     var0.setBlockWithHistory(var22 + var15, var3, var26 + var14, var5);
                     var0.setBlockWithHistory(var22 + var15, var3 + 1, var26 + var14, var6);
                     var0.setBlockWithHistory(var22 + var15, var3 + 2, var26 + var14, var5);
                     var10 += 3;
                  }
               }
            }
            break;
         case LCR:
            for (int var11 = 0; var11 < 3; var11++) {
               for (int var12 = 0; var12 < 3; var12++) {
                  for (int var13 = 0; var13 < 3; var13++) {
                     if (var13 == 1 && var11 == 1 && var12 == 1) {
                        var0.setBlockWithHistory(var2 + var13, var3 + var11, var4 + var12, var6);
                     } else {
                        var0.setBlockWithHistory(var2 + var13, var3 + var11, var4 + var12, var8);
                     }

                     var10++;
                  }
               }
            }
      }

      var0.commitAction();
      return var10;
   }

   public static int tierSwap(StudioDocument var0, int var1, int var2) {
      String[] var3 = new String[]{
         "minecraft:cobblestone", "minecraft:stonebrick", "minecraft:iron_block", "minecraft:gold_block", "minecraft:obsidian", "minecraft:quartz_block"
      };
      int var4 = Math.max(0, Math.min(var3.length - 1, var1));
      int var5 = Math.max(0, Math.min(var3.length - 1, var2));
      return var4 == var5 ? 0 : var0.replaceBlock(BlockEntry.parse(var3[var4]), BlockEntry.parse(var3[var5]));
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
         MultiblockLibrary.ModuleType[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }
}
