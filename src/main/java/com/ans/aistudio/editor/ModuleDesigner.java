package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class ModuleDesigner {
   public static final String[] NAMES = new String[]{
      "Порожньо", "Корпус", "Коридор", "Кут", "Т-вузол", "Перехрестя", "Ангар", "Термінал", "Склад", "Оранжерея", "Шлюз"
   };
   public static final int[] PORTS = new int[]{0, 15, 5, 3, 7, 15, 15, 1, 15, 15, 5};
   public final int[][] types = new int[8][8];
   public final int[][] rotation = new int[8][8];
   static final int[] DX = new int[]{1, 0, -1, 0};
   static final int[] DZ = new int[]{0, 1, 0, -1};

   public int ports(int index, int index2) {
      if (index >= 0 && index < 8 && index2 >= 0 && index2 < 8) {
         int index3 = PORTS[this.types[index][index2]];
         int index4 = this.rotation[index][index2] & 3;
         return (index3 << index4 | index3 >> 4 - index4) & 15;
      } else {
         return 0;
      }
   }

   public boolean connected(int index, int index2, int index3) {
      return (this.ports(index, index2) & 1 << index3) != 0 && (this.ports(index + DX[index3], index2 + DZ[index3]) & 1 << (index3 + 2) % 4) != 0;
   }

   private boolean foot(int index, int index2, int index3, int index4, int index5) {
      int index6 = this.types[index][index2];
      int ports2 = this.ports(index, index2);
      int index7 = index5 / 2;
      if (index6 == 0) {
         return false;
      } else {
         return index6 != 1 && (index6 < 6 || index6 > 9)
            ? Math.abs(index3 - index7) <= 2 && Math.abs(index4 - index7) <= 2
               || (ports2 & 1) != 0 && index3 >= index7 && Math.abs(index4 - index7) <= 2
               || (ports2 & 2) != 0 && index4 >= index7 && Math.abs(index3 - index7) <= 2
               || (ports2 & 4) != 0 && index3 <= index7 && Math.abs(index4 - index7) <= 2
               || (ports2 & 8) != 0 && index4 <= index7 && Math.abs(index3 - index7) <= 2
            : true;
      }
   }

   public StudioDocument build(int index, BlockEntry blockEntry) {
      if (index >= 9 && index <= 21 && index % 2 != 0 && blockEntry != null && !blockEntry.isAir()) {
         int index2 = 0;
         int index3 = 0;

         for (int index4 = 0; index4 < 8; index4++) {
            for (int index5 = 0; index5 < 8; index5++) {
               if (this.types[index4][index5] != 0) {
                  index2 = Math.max(index2, index4 + 1);
                  index3 = Math.max(index3, index5 + 1);
               }
            }
         }

         if (index2 == 0) {
            throw new IllegalArgumentException("Додайте модулі");
         } else {
            StudioDocument studioDocument = new StudioDocument("Modular_Designer", index2 * index, 13, index3 * index);
            BlockEntry parse5 = BlockEntry.parse("minecraft:stonebrick");
            BlockEntry parse2 = BlockEntry.parse("minecraft:iron_block");
            BlockEntry parse3 = BlockEntry.parse("minecraft:glass");
            BlockEntry parse4 = BlockEntry.parse("minecraft:glowstone");

            for (int index6 = 0; index6 < index2; index6++) {
               for (int index7 = 0; index7 < index3; index7++) {
                  int index8 = this.types[index6][index7];
                  if (index8 != 0) {
                     int index9 = index8 == 6 ? 12 : (index8 == 7 ? 7 : (index8 >= 8 ? 8 : (index8 == 1 ? 8 : 5)));

                     for (int index10 = 0; index10 < index; index10++) {
                        for (int index11 = 0; index11 < index; index11++) {
                           if (this.foot(index6, index7, index10, index11, index)) {
                              boolean flag = index10 == 0
                                 || index11 == 0
                                 || index10 == index - 1
                                 || index11 == index - 1
                                 || !this.foot(index6, index7, index10 - 1, index11, index)
                                 || !this.foot(index6, index7, index10 + 1, index11, index)
                                 || !this.foot(index6, index7, index10, index11 - 1, index)
                                 || !this.foot(index6, index7, index10, index11 + 1, index);
                              boolean flag2 = index10 == index - 1 && Math.abs(index11 - index / 2) <= 1 && this.connected(index6, index7, 0)
                                 || index11 == index - 1 && Math.abs(index10 - index / 2) <= 1 && this.connected(index6, index7, 1)
                                 || index10 == 0 && Math.abs(index11 - index / 2) <= 1 && this.connected(index6, index7, 2)
                                 || index11 == 0 && Math.abs(index10 - index / 2) <= 1 && this.connected(index6, index7, 3);
                              int index12 = index6 * index + index10;
                              int index13 = index7 * index + index11;
                              studioDocument.setBlockRaw(index12, 0, index13, parse5);
                              studioDocument.setBlockRaw(index12, index9, index13, (index10 + index11) % 7 == 0 ? parse4 : parse2);
                              if (flag) {
                                 for (int index14 = 1; index14 < index9; index14++) {
                                    if (!flag2 || index14 > 3) {
                                       studioDocument.setBlockRaw(
                                          index12,
                                          index14,
                                          index13,
                                          (index8 != 9 || index14 < 3 || index14 > 6) && (index8 < 6 || index14 != 3 || (index10 + index11) % 4 == 0) ? blockEntry : parse3
                                       );
                                    }
                                 }
                              }

                              if (index8 == 8 && !flag && (index10 == 2 || index10 == index - 3) && index11 % 5 == 2) {
                                 for (int index15 = 1; index15 <= 3; index15++) {
                                    studioDocument.setBlockRaw(index12, index15, index13, parse2);
                                 }
                              }

                              if (index8 == 9 && !flag && index10 % 4 == 2 && index11 % 4 == 2) {
                                 studioDocument.setBlockRaw(index12, 1, index13, BlockEntry.parse("minecraft:grass"));
                              }
                           }
                        }
                     }
                  }
               }
            }

            return studioDocument;
         }
      } else {
         throw new IllegalArgumentException("Сітка: непарне 9–21");
      }
   }
}
