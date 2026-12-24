package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class EditorTools {
   private EditorTools() {
   }

   public static void drawLine2D(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, BlockEntry blockEntry) {
      int abs2 = Math.abs(index4 - index2);
      int abs3 = Math.abs(index5 - index3);
      int index6 = index2 < index4 ? 1 : -1;
      int index7 = index3 < index5 ? 1 : -1;
      int index8 = abs2 - abs3;
      int index9 = index2;
      int index10 = index3;
      studioDocument.beginAction("Line 2D");

      while (true) {
         studioDocument.setBlockWithHistory(index9, index, index10, blockEntry);
         if (index9 == index4 && index10 == index5) {
            studioDocument.commitAction();
            return;
         }

         int index11 = index8 * 2;
         if (index11 > -abs3) {
            index8 -= abs3;
            index9 += index6;
         }

         if (index11 < abs2) {
            index8 += abs2;
            index10 += index7;
         }
      }
   }

   public static void drawRect2D(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, BlockEntry blockEntry, boolean flag) {
      int min2 = Math.min(index2, index4);
      int max2 = Math.max(index2, index4);
      int min3 = Math.min(index3, index5);
      int max3 = Math.max(index3, index5);
      studioDocument.beginAction(flag ? "Hollow Rect 2D" : "Rect 2D");

      for (int index6 = min3; index6 <= max3; index6++) {
         for (int index7 = min2; index7 <= max2; index7++) {
            if (!flag || index7 == min2 || index7 == max2 || index6 == min3 || index6 == max3) {
               studioDocument.setBlockWithHistory(index7, index, index6, blockEntry);
            }
         }
      }

      studioDocument.commitAction();
   }

   public static void drawCircle2D(StudioDocument studioDocument, int index, int index2, int index3, int index4, BlockEntry blockEntry, boolean flag) {
      int max2 = Math.max(0, index4);
      int index5 = max2 * max2;
      int max3 = Math.max(0, (max2 - 1) * (max2 - 1));
      studioDocument.beginAction(flag ? "Ring 2D" : "Circle 2D");

      for (int index6 = -max2; index6 <= max2; index6++) {
         for (int index7 = -max2; index7 <= max2; index7++) {
            int index8 = index7 * index7 + index6 * index6;
            if (index8 <= index5 && (!flag || index8 >= max3)) {
               studioDocument.setBlockWithHistory(index2 + index7, index, index3 + index6, blockEntry);
            }
         }
      }

      studioDocument.commitAction();
   }

   public static void floodFill2D(StudioDocument studioDocument, int index, int index2, int index3, BlockEntry blockEntry) {
      if (studioDocument.inBounds(index2, index, index3)) {
         BlockEntry block = studioDocument.getBlock(index2, index, index3);
         if (!block.equals(blockEntry)) {
            int width = studioDocument.getWidth();
            int length = studioDocument.getLength();
            boolean[] booleanArray = new boolean[width * length];
            int[] intArray = new int[width * length];
            int index4 = 0;
            int index5 = 0;
            intArray[index5++] = index3 * width + index2;
            booleanArray[intArray[0]] = true;
            int[] intArray2 = new int[]{1, -1, 0, 0};
            int[] intArray3 = new int[]{0, 0, 1, -1};
            studioDocument.beginAction("Flood Fill 2D");

            while (index4 < index5) {
               int index6 = intArray[index4++];
               int index7 = index6 % width;
               int index8 = index6 / width;
               studioDocument.setBlockWithHistory(index7, index, index8, blockEntry);

               for (int index9 = 0; index9 < 4; index9++) {
                  int index10 = index7 + intArray2[index9];
                  int index11 = index8 + intArray3[index9];
                  int index12 = index11 * width + index10;
                  if (studioDocument.inBounds(index10, index, index11) && !booleanArray[index12] && studioDocument.getBlock(index10, index, index11).equals(block)) {
                     booleanArray[index12] = true;
                     intArray[index5++] = index12;
                  }
               }
            }

            studioDocument.commitAction();
         }
      }
   }

   public static void fillBox3D(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6, BlockEntry blockEntry, boolean flag) {
      int max2 = Math.max(0, Math.min(index, index4));
      int min2 = Math.min(studioDocument.getWidth() - 1, Math.max(index, index4));
      int max3 = Math.max(0, Math.min(index2, index5));
      int min3 = Math.min(studioDocument.getHeight() - 1, Math.max(index2, index5));
      int max4 = Math.max(0, Math.min(index3, index6));
      int min4 = Math.min(studioDocument.getLength() - 1, Math.max(index3, index6));

      for (int index7 = max3; index7 <= min3; index7++) {
         for (int index8 = max4; index8 <= min4; index8++) {
            for (int index9 = max2; index9 <= min2; index9++) {
               if (!flag || index9 == max2 || index9 == min2 || index7 == max3 || index7 == min3 || index8 == max4 || index8 == min4) {
                  studioDocument.setBlockRaw(index9, index7, index8, blockEntry);
               }
            }
         }
      }
   }

   public static void fillCylinder3D(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, BlockEntry blockEntry, boolean flag) {
      int max2 = Math.max(1, index5);
      int index6 = max2 * max2;
      int max3 = Math.max(0, (max2 - 1) * (max2 - 1));

      for (int index7 = index2; index7 < index2 + index4; index7++) {
         for (int index8 = -max2; index8 <= max2; index8++) {
            for (int index9 = -max2; index9 <= max2; index9++) {
               int index10 = index9 * index9 + index8 * index8;
               if (index10 <= index6 && (!flag || index10 >= max3)) {
                  studioDocument.setBlockRaw(index + index9, index7, index3 + index8, blockEntry);
               }
            }
         }
      }
   }

   public static void fillSphere3D(StudioDocument studioDocument, int index, int index2, int index3, int index4, BlockEntry blockEntry, boolean flag, boolean flag2) {
      int max2 = Math.max(1, index4);
      int index5 = max2 * max2;
      int max3 = Math.max(0, (max2 - 1) * (max2 - 1));
      int index6 = flag2 ? 0 : -max2;

      for (int index7 = index6; index7 <= max2; index7++) {
         for (int index8 = -max2; index8 <= max2; index8++) {
            for (int index9 = -max2; index9 <= max2; index9++) {
               int index10 = index9 * index9 + index7 * index7 + index8 * index8;
               if (index10 <= index5 && (!flag || index10 >= max3)) {
                  studioDocument.setBlockRaw(index + index9, index2 + index7, index3 + index8, blockEntry);
               }
            }
         }
      }
   }
}
