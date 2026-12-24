package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class CreativeTools {
   public static final String[] BRUSHES = new String[]{"Підняти", "Опустити", "Згладити", "Вирівняти", "Шум", "Поверхня"};
   public static final String[] STYLES = new String[]{"Класичний", "Модерн", "Промисловий", "Середньовічний", "Футуризм", "Артдеко"};
   public static final String[] PLANS = new String[]{"Прямокутник", "L-план", "Патіо", "Вежа зі сходами"};

   private CreativeTools() {
   }

   public static int sculpt(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, BlockEntry blockEntry, int index6) {
      if (studioDocument.inBounds(index, 0, index2)
         && index3 >= 1
         && index3 <= 96
         && index4 >= 1
         && index4 <= 64
         && index5 >= 0
         && index5 < BRUSHES.length
         && blockEntry != null
         && !blockEntry.isAir()) {
         int width = studioDocument.getWidth();
         int length2 = studioDocument.getLength();
         int height = studioDocument.getHeight();
         int[] intArray = new int[width * length2];

         for (int index7 = 0; index7 < width; index7++) {
            for (int index8 = 0; index8 < length2; index8++) {
               int index9 = height - 1;

               while (index9 >= 0 && studioDocument.getBlock(index7, index9, index8).isAir()) {
                  index9--;
               }

               intArray[index7 * length2 + index8] = index9;
            }
         }

         int index14 = 0;
         studioDocument.beginAction("Terrain: " + BRUSHES[index5]);

         for (int max4 = Math.max(0, index - index3); max4 <= Math.min(width - 1, index + index3); max4++) {
            for (int max5 = Math.max(0, index2 - index3); max5 <= Math.min(length2 - 1, index2 + index3); max5++) {
               double amount = Math.hypot(max4 - index, max5 - index2) / index3;
               if (!(amount > 1.0)) {
                  int index10 = intArray[max4 * length2 + max5];
                  int index11 = index10;
                  double pow2 = Math.pow(1.0 - amount, 1.5);
                  int round2 = (int)Math.round(index4 * pow2);
                  if (index5 == 0) {
                     index11 = index10 + round2;
                  }

                  if (index5 == 1) {
                     index11 -= round2;
                  }

                  if (index5 == 2) {
                     int index12 = 0;
                     int index13 = 0;

                     for (int max2 = Math.max(0, max4 - 1); max2 <= Math.min(width - 1, max4 + 1); max2++) {
                        for (int max3 = Math.max(0, max5 - 1); max3 <= Math.min(length2 - 1, max5 + 1); max3++) {
                           index12 += intArray[max2 * length2 + max3];
                           index13++;
                        }
                     }

                     index11 = index10 + (int)Math.round(((double)index12 / index13 - index10) * pow2);
                  }

                  if (index5 == 3) {
                     index11 = index10 + (int)Math.round((intArray[index * length2 + index2] - index10) * pow2);
                  }

                  if (index5 == 4) {
                     index11 = index10 + (int)Math.round(round2 * Math.sin(max4 * 2.73 + max5 * 4.17 + index6));
                  }

                  index11 = Math.max(-1, Math.min(height - 1, index11));
                  if ((index5 != 5 && index11 <= index10 || !studioDocument.layerLocked[StudioDocument.materialGroup(blockEntry)])
                     && (index5 != 5 || index10 < 0 || !studioDocument.layerLocked[StudioDocument.materialGroup(studioDocument.getBlock(max4, index10, max5))])) {
                     if (index11 < index10) {
                        boolean flag = false;

                        for (int index17 = index10; index17 > index11; index17--) {
                           if (studioDocument.layerLocked[StudioDocument.materialGroup(studioDocument.getBlock(max4, index17, max5))]
                              && !studioDocument.getBlock(max4, index17, max5).isAir()) {
                              flag = true;
                              break;
                           }
                        }

                        if (flag) {
                           continue;
                        }
                     }

                     if (index5 == 5) {
                        if (index10 >= 0 && !studioDocument.getBlock(max4, index10, max5).equals(blockEntry)) {
                           studioDocument.setBlockWithHistory(max4, index10, max5, blockEntry);
                           index14++;
                        }
                     } else if (index11 > index10) {
                        for (int index16 = index10 + 1; index16 <= index11; index16++) {
                           studioDocument.setBlockWithHistory(max4, index16, max5, blockEntry);
                           index14++;
                        }
                     } else {
                        for (int index15 = index10; index15 > index11; index15--) {
                           studioDocument.setBlockWithHistory(max4, index15, max5, BlockEntry.AIR);
                           index14++;
                        }
                     }
                  }
               }
            }
         }

         studioDocument.commitAction();
         return index14;
      } else {
         throw new IllegalArgumentException("Некоректний пензель");
      }
   }

   private static BlockEntry block(String text) {
      return BlockEntry.parse("minecraft:" + text);
   }

   public static StudioDocument architecture(int index, int index2, int index3, int index4, int index5, int index6, BlockEntry blockEntry) {
      if (index >= 13
         && index <= 96
         && index2 >= 13
         && index2 <= 96
         && index3 >= 1
         && index3 <= 10
         && index4 >= 4
         && index4 <= 7
         && index5 >= 0
         && index5 < STYLES.length
         && index6 >= 0
         && index6 < PLANS.length
         && blockEntry != null
         && !blockEntry.isAir()) {
         int index7 = index3 * index4 + 6;
         StudioDocument studioDocument = new StudioDocument("Architecture_" + STYLES[index5], index, index7, index2);
         BlockEntry block2 = block(
            new String[]{"quartz_block", "stained_hardened_clay:7", "iron_block", "log:1", "stained_hardened_clay:11", "sandstone:2"}[index5]
         );
         BlockEntry block3 = block(index5 == 4 ? "stained_glass:3" : "glass");
         BlockEntry block4 = block(index5 == 3 ? "planks:1" : "stonebrick");
         BlockEntry block5 = block("glowstone");

         for (int index8 = 0; index8 <= index3 * index4; index8++) {
            for (int index9 = 1; index9 < index - 1; index9++) {
               for (int index10 = 1; index10 < index2 - 1; index10++) {
                  if (plan(index9, index10, index, index2, index6)) {
                     boolean flag = !plan(index9 + 1, index10, index, index2, index6)
                        || !plan(index9 - 1, index10, index, index2, index6)
                        || !plan(index9, index10 + 1, index, index2, index6)
                        || !plan(index9, index10 - 1, index, index2, index6);
                     int index11 = index8 % index4;
                     if (index11 == 0) {
                        studioDocument.setBlockRaw(index9, index8, index10, flag ? block2 : block4);
                     } else if (flag) {
                        int index12 = index5 == 2 ? 7 : (index5 == 4 ? 3 : 5);
                        boolean flag2 = (index9 + index10) % index12 != 0 && index11 >= 1 + (index5 == 3 ? 1 : 0) && index11 < index4 - 1;
                        if (index10 == 1 && Math.abs(index9 - index / 2) <= 1 && index8 <= 3) {
                           continue;
                        }

                        studioDocument.setBlockRaw(index9, index8, index10, flag2 ? block3 : ((index9 + index10) % index12 != 0 && index11 != index4 - 1 ? blockEntry : block2));
                     }

                     if (!flag && index11 == index4 - 1 && index9 % 7 == 3 && index10 % 7 == 3) {
                        studioDocument.setBlockRaw(index9, index8, index10, block5);
                     }
                  }
               }
            }
         }

         byte value = 2;
         byte value2 = 3;

         for (int index14 = 0; index14 < index3; index14++) {
            for (int index16 = 0; index16 < index4; index16++) {
               int index18 = value + index16;
               int index20 = index14 * index4 + index16 + 1;

               for (int index21 = value2; index21 <= value2 + 1; index21++) {
                  for (int index13 = 1; index13 <= 3; index13++) {
                     studioDocument.setBlockRaw(index18, index20 + index13, index21, BlockEntry.AIR);
                  }

                  studioDocument.setBlockRaw(index18, index20, index21, block2);
               }
            }
         }

         for (int index15 = 0; index15 < index; index15++) {
            for (int index17 = 0; index17 < index2; index17++) {
               if (plan(Math.max(1, Math.min(index - 2, index15)), Math.max(1, Math.min(index2 - 2, index17)), index, index2, index6)) {
                  int index19 = index5 == 3
                     ? Math.min(4, Math.min(index15, index - 1 - index15) / 2)
                     : (index5 == 5 ? Math.min(3, Math.min(Math.min(index15, index - 1 - index15), Math.min(index17, index2 - 1 - index17)) / 2) : 0);
                  boolean flag3 = index15 <= 1 || index17 <= 1 || index15 >= index - 2 || index17 >= index2 - 2;
                  studioDocument.setBlockRaw(index15, index3 * index4 + 1 + index19, index17, flag3 ? block2 : blockEntry);
                  if (flag3 && (index5 == 0 || index5 == 2 || index5 == 4)) {
                     studioDocument.setBlockRaw(index15, index3 * index4 + 2, index17, index5 == 4 ? block3 : block2);
                  }
               }
            }
         }

         return studioDocument;
      } else {
         throw new IllegalArgumentException("Розміри: 13–96, 1–10 поверхів, висота 4–7");
      }
   }

   private static boolean plan(int index, int index2, int index3, int index4, int index5) {
      if (index < 1 || index2 < 1 || index >= index3 - 1 || index2 >= index4 - 1) {
         return false;
      } else if (index5 == 1) {
         return index < index3 / 2 || index2 >= index4 / 2;
      } else if (index5 == 2) {
         return index <= index3 / 3 || index >= 2 * index3 / 3 || index2 <= index4 / 3 || index2 >= 2 * index4 / 3;
      } else {
         return index5 != 3 ? true : index >= 2 && index <= index3 - 3 && index2 >= 2 && index2 <= index4 - 3 || index2 > index4 / 3 && index2 < 2 * index4 / 3;
      }
   }
}
