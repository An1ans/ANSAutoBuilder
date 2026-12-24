package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import net.minecraft.init.Blocks;

public final class SelectionTools {
   public static final String[] NAMES = new String[]{
      "Шахове заповнення", "Ребра каркаса", "Ступінчастий пандус", "Пояси балок", "Автодекор: обрамлення", "Автодекор: клумби", "Автодекор: старіння"
   };

   private SelectionTools() {
   }

   public static boolean pattern(int index, int index2, int index3, int index4, int index5, int index6, int index7) {
      boolean flag = index2 == 0 || index2 == index5 - 1;
      boolean flag2 = index3 == 0 || index3 == index6 - 1;
      boolean flag3 = index4 == 0 || index4 == index7 - 1;
      switch (index) {
         case 0:
            return (index2 + index3 + index4) % 2 == 0;
         case 1:
            return (flag ? 1 : 0) + (flag2 ? 1 : 0) + (flag3 ? 1 : 0) >= 2;
         case 2:
            return index3 <= (long)index2 * Math.min(index6 - 1, index5 - 1) / Math.max(1, index5 - 1);
         case 3:
            return (index3 == 0 || index3 == index6 - 1 || index3 % 4 == 0) && (flag || flag3 || index2 % 5 == 0 || index4 % 5 == 0);
         default:
            return false;
      }
   }

   public static int apply(StudioDocument studioDocument, int index, BlockEntry blockEntry) {
      if (index < 0 || index >= 6 || !studioDocument.hasSelection) {
         return -1;
      } else if (studioDocument.layerLocked[studioDocument.activeStudioLayer]) {
         return -2;
      } else if (index >= 4 || blockEntry != null && !blockEntry.isAir()) {
         int max2 = Math.max(0, studioDocument.selMinX);
         int max3 = Math.max(0, studioDocument.selMinY);
         int max4 = Math.max(0, studioDocument.selMinZ);
         int index2 = Math.min(studioDocument.getWidth() - 1, studioDocument.selMaxX) - max2 + 1;
         int index3 = Math.min(studioDocument.getHeight() - 1, studioDocument.selMaxY) - max3 + 1;
         int index4 = Math.min(studioDocument.getLength() - 1, studioDocument.selMaxZ) - max4 + 1;
         if (index2 < 1 || index3 < 1 || index4 < 1) {
            return -1;
         } else if ((long)index2 * index3 * index4 > 250000L) {
            return -4;
         } else {
            BlockEntry blockEntry2 = index == 4 ? new BlockEntry(Blocks.stone_slab, 5) : null;
            BlockEntry blockEntry3 = index == 5 ? new BlockEntry(Blocks.grass, 0) : null;
            BlockEntry blockEntry4 = index == 5 ? new BlockEntry(Blocks.red_flower, 0) : null;
            if ((index != 4 || blockEntry2 != null && !blockEntry2.isAir()) && (index != 5 || blockEntry3 != null && !blockEntry3.isAir() && blockEntry4 != null && !blockEntry4.isAir())) {
               studioDocument.beginAction(NAMES[index]);
               int index5 = 0;

               try {
                  for (int index6 = 0; index6 < index3; index6++) {
                     for (int index7 = 0; index7 < index4; index7++) {
                        for (int index8 = 0; index8 < index2; index8++) {
                           int index9 = max2 + index8;
                           int index10 = max3 + index6;
                           int index11 = max4 + index7;
                           if (studioDocument.getBlock(index9, index10, index11).isAir()) {
                              BlockEntry blockEntry5 = null;
                              if (index < 4 && pattern(index, index8, index6, index7, index2, index3, index4)) {
                                 blockEntry5 = blockEntry;
                              }

                              if (index == 4 && (index6 == 1 || index6 == index3 - 2) && (index8 == 0 || index8 == index2 - 1 || index7 == 0 || index7 == index4 - 1)) {
                                 int index12 = index9 + (index8 == 0 ? 1 : (index8 == index2 - 1 ? -1 : 0));
                                 int index13 = index11 + (index7 == 0 ? 1 : (index7 == index4 - 1 ? -1 : 0));
                                 if ((index12 != index9 || index13 != index11) && studioDocument.inBounds(index12, index10, index13) && !studioDocument.getBlock(index12, index10, index13).isAir()) {
                                    blockEntry5 = blockEntry2;
                                 }
                              }

                              if (index == 5
                                 && index6 == 0
                                 && index3 >= 2
                                 && index10 > 0
                                 && (index8 == 0 || index8 == index2 - 1 || index7 == 0 || index7 == index4 - 1)
                                 && (index8 + index7) % 4 == 1
                                 && !studioDocument.getBlock(index9, index10 - 1, index11).isAir()
                                 && studioDocument.getBlock(index9, index10 + 1, index11).isAir()) {
                                 studioDocument.setBlockWithHistory(index9, index10, index11, blockEntry3);
                                 studioDocument.setBlockWithHistory(index9, index10 + 1, index11, blockEntry4);
                                 index5 += 2;
                              }

                              if (blockEntry5 != null) {
                                 studioDocument.setBlockWithHistory(index9, index10, index11, blockEntry5);
                                 index5++;
                              }
                           }
                        }
                     }
                  }
               } finally {
                  studioDocument.commitAction();
               }

               return index5;
            } else {
               return -3;
            }
         }
      } else {
         return -3;
      }
   }
}
