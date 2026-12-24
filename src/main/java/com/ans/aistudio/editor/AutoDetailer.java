package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Random;

public final class AutoDetailer {
   private AutoDetailer() {
   }

   public static int applyDetailAndWeathering(StudioDocument studioDocument) {
      if (studioDocument == null) {
         return 0;
      } else {
         studioDocument.beginAction("Auto Detail");
         int width = studioDocument.getWidth();
         int height = studioDocument.getHeight();
         int length = studioDocument.getLength();
         int index = 0;
         Random random = new Random(width * 31L + height * 17L + length * 13L + System.currentTimeMillis() % 1000L);
         BlockEntry parse2 = BlockEntry.parse("minecraft:log:1");
         BlockEntry parse3 = BlockEntry.parse("minecraft:quartz_block");
         BlockEntry parse4 = BlockEntry.parse("minecraft:stonebrick:2");
         BlockEntry parse5 = BlockEntry.parse("minecraft:stonebrick:1");
         BlockEntry parse6 = BlockEntry.parse("minecraft:cobblestone");
         BlockEntry parse7 = BlockEntry.parse("minecraft:stained_glass:9");
         BlockEntry parse8 = BlockEntry.parse("minecraft:glowstone");

         for (int index2 = 0; index2 < height; index2++) {
            for (int index3 = 0; index3 < width; index3++) {
               for (int index4 = 0; index4 < length; index4++) {
                  BlockEntry block = studioDocument.getBlock(index3, index2, index4);
                  if (block != null && !block.isAir()) {
                     String spec = block.getSpec();
                     boolean flag = index3 == 0 || index3 == width - 1;
                     boolean flag2 = index4 == 0 || index4 == length - 1;
                     boolean flag3 = flag && flag2;
                     boolean flag4 = flag || flag2;
                     if (flag3 && index2 >= 1 && index2 <= height - 2) {
                        studioDocument.setBlockWithHistory(index3, index2, index4, parse2);
                        index++;
                     } else if (flag4 && index2 == height - 1 && !flag3) {
                        studioDocument.setBlockWithHistory(index3, index2, index4, parse3);
                        index++;
                     } else if (flag4 && index2 <= 1 && (spec.contains("stonebrick") || spec.contains("cobble")) && random.nextInt(3) == 0) {
                        studioDocument.setBlockWithHistory(index3, index2, index4, parse5);
                        index++;
                     } else if (!flag4
                        || flag3
                        || index2 < 1
                        || index2 > height - 2
                        || (!flag || index4 % 5 != 0) && (!flag2 || index3 % 5 != 0)
                        || index2 != 1 && index2 != height - 2) {
                        if (!flag4 || flag3 || index2 < 2 || index2 > height - 3 || index2 % 2 != 0 || (!flag || index4 % 4 != 2) && (!flag2 || index3 % 4 != 2)) {
                           if (index2 != 3 || !flag4 || flag3 || (!flag || index4 % 6 != 0) && (!flag2 || index3 % 6 != 0)) {
                              if (index2 == 0 && !flag4 && index3 % 6 == 3 && index4 % 6 == 3) {
                                 studioDocument.setBlockWithHistory(index3, index2, index4, parse8);
                                 index++;
                              } else if (spec.contains("stonebrick") && random.nextInt(7) == 0) {
                                 studioDocument.setBlockWithHistory(index3, index2, index4, random.nextBoolean() ? parse4 : parse6);
                                 index++;
                              }
                           } else {
                              studioDocument.setBlockWithHistory(index3, index2, index4, parse8);
                              index++;
                           }
                        } else {
                           studioDocument.setBlockWithHistory(index3, index2, index4, parse7);
                           index++;
                        }
                     } else {
                        studioDocument.setBlockWithHistory(index3, index2, index4, parse3);
                        index++;
                     }
                  }
               }
            }
         }

         studioDocument.commitAction();
         return index;
      }
   }
}
