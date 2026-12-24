package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class SchematicDiff {
   private SchematicDiff() {
   }

   public static SchematicDiff.DiffResult compare(StudioDocument studioDocument, StudioDocument studioDocument2) {
      int max2 = Math.max(studioDocument.getWidth(), studioDocument2.getWidth());
      int max3 = Math.max(studioDocument.getHeight(), studioDocument2.getHeight());
      int max4 = Math.max(studioDocument.getLength(), studioDocument2.getLength());
      StudioDocument studioDocument3 = new StudioDocument("Diff_" + studioDocument2.getName(), max2, max3, max4);
      BlockEntry parse2 = BlockEntry.parse("minecraft:wool:5");
      BlockEntry parse3 = BlockEntry.parse("minecraft:wool:14");
      BlockEntry parse4 = BlockEntry.parse("minecraft:wool:4");
      BlockEntry parse5 = BlockEntry.parse("minecraft:stained_glass:8");
      int index = 0;
      int index2 = 0;
      int index3 = 0;
      int index4 = 0;

      for (int index5 = 0; index5 < max3; index5++) {
         for (int index6 = 0; index6 < max2; index6++) {
            for (int index7 = 0; index7 < max4; index7++) {
               BlockEntry blockEntry = index6 < studioDocument.getWidth() && index5 < studioDocument.getHeight() && index7 < studioDocument.getLength()
                  ? studioDocument.getBlock(index6, index5, index7)
                  : BlockEntry.AIR;
               BlockEntry blockEntry2 = index6 < studioDocument2.getWidth() && index5 < studioDocument2.getHeight() && index7 < studioDocument2.getLength()
                  ? studioDocument2.getBlock(index6, index5, index7)
                  : BlockEntry.AIR;
               boolean flag = blockEntry == null || blockEntry.isAir();
               boolean flag2 = blockEntry2 == null || blockEntry2.isAir();
               if (!flag || !flag2) {
                  if (flag) {
                     studioDocument3.setBlockRaw(index6, index5, index7, parse2);
                     index++;
                  } else if (flag2) {
                     studioDocument3.setBlockRaw(index6, index5, index7, parse3);
                     index2++;
                  } else if (blockEntry.equals(blockEntry2)) {
                     studioDocument3.setBlockRaw(index6, index5, index7, parse5);
                     index4++;
                  } else {
                     studioDocument3.setBlockRaw(index6, index5, index7, parse4);
                     index3++;
                  }
               }
            }
         }
      }

      return new SchematicDiff.DiffResult(studioDocument3, index, index2, index3, index4);
   }

   public static class DiffResult {
      public final StudioDocument document;
      public final int added;
      public final int removed;
      public final int changed;
      public final int same;

      public DiffResult(StudioDocument studioDocument, int index, int index2, int index3, int index4) {
         this.document = studioDocument;
         this.added = index;
         this.removed = index2;
         this.changed = index3;
         this.same = index4;
      }
   }
}
