package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class PrimitiveGenerator {
   private PrimitiveGenerator() {
   }

   public static int generate(StudioDocument studioDocument, PrimitiveGenerator.PrimitiveType primitiveType, BlockEntry blockEntry, int index, int index2, int index3) {
      int max2 = Math.max(2, Math.min(48, index));
      int max3 = Math.max(2, Math.min(64, index2));
      int max4 = Math.max(1, Math.min(8, index3));
      int index4 = studioDocument.getWidth() / 2;
      int index5 = studioDocument.getLength() / 2;
      int activeLayer2 = studioDocument.activeLayer;
      studioDocument.beginAction("Primitive: " + primitiveType.label);
      int index6 = 0;
      switch (primitiveType) {
         case ARCH:
            for (int index15 = -max2; index15 <= max2; index15++) {
               for (int index19 = 0; index19 <= max2; index19++) {
                  double sqrt4 = Math.sqrt(index15 * index15 + index19 * index19);
                  if (sqrt4 <= max2 && sqrt4 >= max2 - max4) {
                     studioDocument.setBlockWithSymmetry(index4 + index15, activeLayer2 + index19, index5, blockEntry);
                     index6++;
                  }
               }
            }
            break;
         case SPIRAL_STAIRS:
            for (int index14 = 0; index14 < max3; index14++) {
               double amount = index14 * 0.65;
               int index25 = index4 + (int)Math.round(Math.cos(amount) * max2);
               int index26 = index5 + (int)Math.round(Math.sin(amount) * max2);
               studioDocument.setBlockWithHistory(index4, activeLayer2 + index14, index5, blockEntry);
               studioDocument.setBlockWithHistory(index25, activeLayer2 + index14, index26, blockEntry);
               index6 += 2;
            }
            break;
         case CYLINDER:
            for (int index13 = 0; index13 < max3; index13++) {
               for (int index18 = -max2; index18 <= max2; index18++) {
                  for (int index23 = -max2; index23 <= max2; index23++) {
                     double sqrt5 = Math.sqrt(index23 * index23 + index18 * index18);
                     if (sqrt5 <= max2 && sqrt5 >= max2 - max4) {
                        studioDocument.setBlockWithHistory(index4 + index23, activeLayer2 + index13, index5 + index18, blockEntry);
                        index6++;
                     }
                  }
               }
            }
            break;
         case CONE:
            for (int index12 = 0; index12 < max3; index12++) {
               float scale = max2 * (1.0F - (float)index12 / Math.max(1, max3));

               for (int index22 = -max2; index22 <= max2; index22++) {
                  for (int index24 = -max2; index24 <= max2; index24++) {
                     double sqrt3 = Math.sqrt(index24 * index24 + index22 * index22);
                     if (sqrt3 <= scale && sqrt3 >= scale - max4) {
                        studioDocument.setBlockWithHistory(index4 + index24, activeLayer2 + index12, index5 + index22, blockEntry);
                        index6++;
                     }
                  }
               }
            }
            break;
         case DOME:
            for (int index11 = 0; index11 <= max2; index11++) {
               for (int index17 = -max2; index17 <= max2; index17++) {
                  for (int index21 = -max2; index21 <= max2; index21++) {
                     double sqrt2 = Math.sqrt(index21 * index21 + index11 * index11 + index17 * index17);
                     if (sqrt2 <= max2 && sqrt2 >= max2 - max4) {
                        studioDocument.setBlockWithHistory(index4 + index21, activeLayer2 + index11, index5 + index17, blockEntry);
                        index6++;
                     }
                  }
               }
            }
            break;
         case GABLE_ROOF:
            for (int index10 = 0; index10 <= max2; index10++) {
               int index16 = activeLayer2 + index10;

               for (int index20 = -max2; index20 <= max2; index20++) {
                  studioDocument.setBlockWithHistory(index4 - max2 + index10, index16, index5 + index20, blockEntry);
                  studioDocument.setBlockWithHistory(index4 + max2 - index10, index16, index5 + index20, blockEntry);
                  index6 += 2;
               }
            }
            break;
         case PYRAMID_ROOF:
            for (int index7 = 0; index7 <= max2; index7++) {
               int index8 = max2 - index7;

               for (int index9 = -index8; index9 <= index8; index9++) {
                  studioDocument.setBlockWithHistory(index4 + index9, activeLayer2 + index7, index5 - index8, blockEntry);
                  studioDocument.setBlockWithHistory(index4 + index9, activeLayer2 + index7, index5 + index8, blockEntry);
                  studioDocument.setBlockWithHistory(index4 - index8, activeLayer2 + index7, index5 + index9, blockEntry);
                  studioDocument.setBlockWithHistory(index4 + index8, activeLayer2 + index7, index5 + index9, blockEntry);
                  index6 += 4;
               }
            }
      }

      studioDocument.commitAction();
      return index6;
   }

   public static enum PrimitiveType {
      ARCH("Арка"),
      SPIRAL_STAIRS("Сходи"),
      CYLINDER("Циліндр"),
      CONE("Конус"),
      DOME("Купол"),
      GABLE_ROOF("Дах 2-сх."),
      PYRAMID_ROOF("Піраміда");

      public final String label;

      private PrimitiveType(String nullxx) {
         this.label = nullxx;
      }

      public PrimitiveGenerator.PrimitiveType next() {
         PrimitiveGenerator.PrimitiveType[] values2 = values();
         return values2[(this.ordinal() + 1) % values2.length];
      }
   }
}
