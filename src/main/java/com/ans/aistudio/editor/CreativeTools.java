package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class CreativeTools {
   public static final String[] BRUSHES = new String[]{"Підняти", "Опустити", "Згладити", "Вирівняти", "Шум", "Поверхня"};
   public static final String[] STYLES = new String[]{"Класичний", "Модерн", "Промисловий", "Середньовічний", "Футуризм", "Артдеко"};
   public static final String[] PLANS = new String[]{"Прямокутник", "L-план", "Патіо", "Вежа зі сходами"};

   private CreativeTools() {
   }

   public static int sculpt(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6, int var7) {
      if (var0.inBounds(var1, 0, var2)
         && var3 >= 1
         && var3 <= 96
         && var4 >= 1
         && var4 <= 64
         && var5 >= 0
         && var5 < BRUSHES.length
         && var6 != null
         && !var6.isAir()) {
         int var8 = var0.getWidth();
         int var9 = var0.getLength();
         int var10 = var0.getHeight();
         int[] var11 = new int[var8 * var9];

         for (int var12 = 0; var12 < var8; var12++) {
            for (int var13 = 0; var13 < var9; var13++) {
               int var14 = var10 - 1;

               while (var14 >= 0 && var0.getBlock(var12, var14, var13).isAir()) {
                  var14--;
               }

               var11[var12 * var9 + var13] = var14;
            }
         }

         int var26 = 0;
         var0.beginAction("Terrain: " + BRUSHES[var5]);

         for (int var27 = Math.max(0, var1 - var3); var27 <= Math.min(var8 - 1, var1 + var3); var27++) {
            for (int var28 = Math.max(0, var2 - var3); var28 <= Math.min(var9 - 1, var2 + var3); var28++) {
               double var15 = Math.hypot(var27 - var1, var28 - var2) / var3;
               if (!(var15 > 1.0)) {
                  int var17 = var11[var27 * var9 + var28];
                  int var18 = var17;
                  double var19 = Math.pow(1.0 - var15, 1.5);
                  int var21 = (int)Math.round(var4 * var19);
                  if (var5 == 0) {
                     var18 = var17 + var21;
                  }

                  if (var5 == 1) {
                     var18 -= var21;
                  }

                  if (var5 == 2) {
                     int var22 = 0;
                     int var23 = 0;

                     for (int var24 = Math.max(0, var27 - 1); var24 <= Math.min(var8 - 1, var27 + 1); var24++) {
                        for (int var25 = Math.max(0, var28 - 1); var25 <= Math.min(var9 - 1, var28 + 1); var25++) {
                           var22 += var11[var24 * var9 + var25];
                           var23++;
                        }
                     }

                     var18 = var17 + (int)Math.round(((double)var22 / var23 - var17) * var19);
                  }

                  if (var5 == 3) {
                     var18 = var17 + (int)Math.round((var11[var1 * var9 + var2] - var17) * var19);
                  }

                  if (var5 == 4) {
                     var18 = var17 + (int)Math.round(var21 * Math.sin(var27 * 2.73 + var28 * 4.17 + var7));
                  }

                  var18 = Math.max(-1, Math.min(var10 - 1, var18));
                  if ((var5 != 5 && var18 <= var17 || !var0.layerLocked[StudioDocument.materialGroup(var6)])
                     && (var5 != 5 || var17 < 0 || !var0.layerLocked[StudioDocument.materialGroup(var0.getBlock(var27, var17, var28))])) {
                     if (var18 < var17) {
                        boolean var30 = false;

                        for (int var33 = var17; var33 > var18; var33--) {
                           if (var0.layerLocked[StudioDocument.materialGroup(var0.getBlock(var27, var33, var28))]
                              && !var0.getBlock(var27, var33, var28).isAir()) {
                              var30 = true;
                              break;
                           }
                        }

                        if (var30) {
                           continue;
                        }
                     }

                     if (var5 == 5) {
                        if (var17 >= 0 && !var0.getBlock(var27, var17, var28).equals(var6)) {
                           var0.setBlockWithHistory(var27, var17, var28, var6);
                           var26++;
                        }
                     } else if (var18 > var17) {
                        for (int var32 = var17 + 1; var32 <= var18; var32++) {
                           var0.setBlockWithHistory(var27, var32, var28, var6);
                           var26++;
                        }
                     } else {
                        for (int var31 = var17; var31 > var18; var31--) {
                           var0.setBlockWithHistory(var27, var31, var28, BlockEntry.AIR);
                           var26++;
                        }
                     }
                  }
               }
            }
         }

         var0.commitAction();
         return var26;
      } else {
         throw new IllegalArgumentException("Некоректний пензель");
      }
   }

   private static BlockEntry block(String var0) {
      return BlockEntry.parse("minecraft:" + var0);
   }

   public static StudioDocument architecture(int var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6) {
      if (var0 >= 13
         && var0 <= 96
         && var1 >= 13
         && var1 <= 96
         && var2 >= 1
         && var2 <= 10
         && var3 >= 4
         && var3 <= 7
         && var4 >= 0
         && var4 < STYLES.length
         && var5 >= 0
         && var5 < PLANS.length
         && var6 != null
         && !var6.isAir()) {
         int var7 = var2 * var3 + 6;
         StudioDocument var8 = new StudioDocument("Architecture_" + STYLES[var4], var0, var7, var1);
         BlockEntry var9 = block(
            new String[]{"quartz_block", "stained_hardened_clay:7", "iron_block", "log:1", "stained_hardened_clay:11", "sandstone:2"}[var4]
         );
         BlockEntry var10 = block(var4 == 4 ? "stained_glass:3" : "glass");
         BlockEntry var11 = block(var4 == 3 ? "planks:1" : "stonebrick");
         BlockEntry var12 = block("glowstone");

         for (int var13 = 0; var13 <= var2 * var3; var13++) {
            for (int var14 = 1; var14 < var0 - 1; var14++) {
               for (int var15 = 1; var15 < var1 - 1; var15++) {
                  if (plan(var14, var15, var0, var1, var5)) {
                     boolean var16 = !plan(var14 + 1, var15, var0, var1, var5)
                        || !plan(var14 - 1, var15, var0, var1, var5)
                        || !plan(var14, var15 + 1, var0, var1, var5)
                        || !plan(var14, var15 - 1, var0, var1, var5);
                     int var17 = var13 % var3;
                     if (var17 == 0) {
                        var8.setBlockRaw(var14, var13, var15, var16 ? var9 : var11);
                     } else if (var16) {
                        int var18 = var4 == 2 ? 7 : (var4 == 4 ? 3 : 5);
                        boolean var19 = (var14 + var15) % var18 != 0 && var17 >= 1 + (var4 == 3 ? 1 : 0) && var17 < var3 - 1;
                        if (var15 == 1 && Math.abs(var14 - var0 / 2) <= 1 && var13 <= 3) {
                           continue;
                        }

                        var8.setBlockRaw(var14, var13, var15, var19 ? var10 : ((var14 + var15) % var18 != 0 && var17 != var3 - 1 ? var6 : var9));
                     }

                     if (!var16 && var17 == var3 - 1 && var14 % 7 == 3 && var15 % 7 == 3) {
                        var8.setBlockRaw(var14, var13, var15, var12);
                     }
                  }
               }
            }
         }

         byte var21 = 2;
         byte var22 = 3;

         for (int var23 = 0; var23 < var2; var23++) {
            for (int var25 = 0; var25 < var3; var25++) {
               int var27 = var21 + var25;
               int var29 = var23 * var3 + var25 + 1;

               for (int var31 = var22; var31 <= var22 + 1; var31++) {
                  for (int var20 = 1; var20 <= 3; var20++) {
                     var8.setBlockRaw(var27, var29 + var20, var31, BlockEntry.AIR);
                  }

                  var8.setBlockRaw(var27, var29, var31, var9);
               }
            }
         }

         for (int var24 = 0; var24 < var0; var24++) {
            for (int var26 = 0; var26 < var1; var26++) {
               if (plan(Math.max(1, Math.min(var0 - 2, var24)), Math.max(1, Math.min(var1 - 2, var26)), var0, var1, var5)) {
                  int var28 = var4 == 3
                     ? Math.min(4, Math.min(var24, var0 - 1 - var24) / 2)
                     : (var4 == 5 ? Math.min(3, Math.min(Math.min(var24, var0 - 1 - var24), Math.min(var26, var1 - 1 - var26)) / 2) : 0);
                  boolean var30 = var24 <= 1 || var26 <= 1 || var24 >= var0 - 2 || var26 >= var1 - 2;
                  var8.setBlockRaw(var24, var2 * var3 + 1 + var28, var26, var30 ? var9 : var6);
                  if (var30 && (var4 == 0 || var4 == 2 || var4 == 4)) {
                     var8.setBlockRaw(var24, var2 * var3 + 2, var26, var4 == 4 ? var10 : var9);
                  }
               }
            }
         }

         return var8;
      } else {
         throw new IllegalArgumentException("Розміри: 13–96, 1–10 поверхів, висота 4–7");
      }
   }

   private static boolean plan(int var0, int var1, int var2, int var3, int var4) {
      if (var0 < 1 || var1 < 1 || var0 >= var2 - 1 || var1 >= var3 - 1) {
         return false;
      } else if (var4 == 1) {
         return var0 < var2 / 2 || var1 >= var3 / 2;
      } else if (var4 == 2) {
         return var0 <= var2 / 3 || var0 >= 2 * var2 / 3 || var1 <= var3 / 3 || var1 >= 2 * var3 / 3;
      } else {
         return var4 != 3 ? true : var0 >= 2 && var0 <= var2 - 3 && var1 >= 2 && var1 <= var3 - 3 || var1 > var3 / 3 && var1 < 2 * var3 / 3;
      }
   }
}
