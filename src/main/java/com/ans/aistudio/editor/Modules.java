package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class Modules {
   public final int[][] cells = new int[8][8];
   public int x;
   public int z;
   public static final String[] names = new String[]{"Пусто", "Корпус", "Коридор X", "Коридор Z", "Перехрестя", "Ангар"};

   public static boolean port(int index, boolean flag) {
      return index > 0 && index != (flag ? 3 : 2);
   }

   public StudioDocument build() {
      int index = 0;
      int index2 = 0;

      for (int index3 = 0; index3 < 8; index3++) {
         for (int index4 = 0; index4 < 8; index4++) {
            if (this.cells[index3][index4] > 0) {
               index = Math.max(index, index3 + 1);
               index2 = Math.max(index2, index4 + 1);
            }
         }
      }

      if (index == 0) {
         return null;
      } else {
         StudioDocument studioDocument = new StudioDocument("Modules", 16 * index, 13, 16 * index2);
         BlockEntry parse5 = BlockEntry.parse("minecraft:stonebrick");
         BlockEntry parse2 = BlockEntry.parse("minecraft:iron_block");
         BlockEntry parse3 = BlockEntry.parse("minecraft:glass");
         BlockEntry parse4 = BlockEntry.parse("minecraft:glowstone");

         for (int index5 = 0; index5 < index; index5++) {
            for (int index6 = 0; index6 < index2; index6++) {
               int index7 = this.cells[index5][index6];
               if (index7 != 0) {
                  int index8 = index7 == 5 ? 12 : (index7 == 1 ? 8 : 5);

                  for (int index9 = 0; index9 < 16; index9++) {
                     for (int index10 = 0; index10 < 16; index10++) {
                        boolean flag = index9 >= 5 && index9 <= 10;
                        boolean flag2 = index10 >= 5 && index10 <= 10;
                        if ((index7 != 2 || flag2) && (index7 != 3 || flag) && (index7 != 4 || flag || flag2)) {
                           boolean flag3 = index9 == 0
                              || index9 == 15
                              || index10 == 0
                              || index10 == 15
                              || (index7 == 2 || index7 == 4 && !flag) && (index10 == 5 || index10 == 10)
                              || (index7 == 3 || index7 == 4 && !flag2) && (index9 == 5 || index9 == 10);
                           boolean flag4 = port(index7, true) && (index9 == 0 || index9 == 15) && index10 >= 6 && index10 <= 9
                              || port(index7, false) && (index10 == 0 || index10 == 15) && index9 >= 6 && index9 <= 9;

                           for (int index11 = 0; index11 <= index8; index11++) {
                              BlockEntry blockEntry;
                              if (index11 == 0) {
                                 blockEntry = parse5;
                              } else if (index11 == index8) {
                                 blockEntry = index9 % 8 == 0 && index10 % 8 == 0 ? parse4 : parse2;
                              } else {
                                 if (!flag3 || flag4 && index11 <= 3) {
                                    continue;
                                 }

                                 blockEntry = index11 >= 2 && index11 <= index8 - 2 && index9 % 5 != 0 && index10 % 5 != 0 ? parse3 : parse2;
                              }

                              if (flag3 && index11 == 3 && (index9 != 0 && index9 != 15 ? index9 : index10) % 5 != 0 && !flag4) {
                                 blockEntry = parse3;
                              }

                              studioDocument.setBlockRaw(index5 * 16 + index9, index11, index6 * 16 + index10, blockEntry);
                           }
                        }
                     }
                  }
               }
            }
         }

         return studioDocument;
      }
   }
}
