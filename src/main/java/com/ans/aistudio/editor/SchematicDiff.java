package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class SchematicDiff {
   private SchematicDiff() {
   }

   public static SchematicDiff.DiffResult compare(StudioDocument var0, StudioDocument var1) {
      int var2 = Math.max(var0.getWidth(), var1.getWidth());
      int var3 = Math.max(var0.getHeight(), var1.getHeight());
      int var4 = Math.max(var0.getLength(), var1.getLength());
      StudioDocument var5 = new StudioDocument("Diff_" + var1.getName(), var2, var3, var4);
      BlockEntry var6 = BlockEntry.parse("minecraft:wool:5");
      BlockEntry var7 = BlockEntry.parse("minecraft:wool:14");
      BlockEntry var8 = BlockEntry.parse("minecraft:wool:4");
      BlockEntry var9 = BlockEntry.parse("minecraft:stained_glass:8");
      int var10 = 0;
      int var11 = 0;
      int var12 = 0;
      int var13 = 0;

      for (int var14 = 0; var14 < var3; var14++) {
         for (int var15 = 0; var15 < var2; var15++) {
            for (int var16 = 0; var16 < var4; var16++) {
               BlockEntry var17 = var15 < var0.getWidth() && var14 < var0.getHeight() && var16 < var0.getLength()
                  ? var0.getBlock(var15, var14, var16)
                  : BlockEntry.AIR;
               BlockEntry var18 = var15 < var1.getWidth() && var14 < var1.getHeight() && var16 < var1.getLength()
                  ? var1.getBlock(var15, var14, var16)
                  : BlockEntry.AIR;
               boolean var19 = var17 == null || var17.isAir();
               boolean var20 = var18 == null || var18.isAir();
               if (!var19 || !var20) {
                  if (var19) {
                     var5.setBlockRaw(var15, var14, var16, var6);
                     var10++;
                  } else if (var20) {
                     var5.setBlockRaw(var15, var14, var16, var7);
                     var11++;
                  } else if (var17.equals(var18)) {
                     var5.setBlockRaw(var15, var14, var16, var9);
                     var13++;
                  } else {
                     var5.setBlockRaw(var15, var14, var16, var8);
                     var12++;
                  }
               }
            }
         }
      }

      return new SchematicDiff.DiffResult(var5, var10, var11, var12, var13);
   }

   public static class DiffResult {
      public final StudioDocument document;
      public final int added;
      public final int removed;
      public final int changed;
      public final int same;

      public DiffResult(StudioDocument var1, int var2, int var3, int var4, int var5) {
         this.document = var1;
         this.added = var2;
         this.removed = var3;
         this.changed = var4;
         this.same = var5;
      }
   }
}
