package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class NodeDesigner {
   public static final String[] OPS = new String[]{"Форма", "Об'єднати", "Відняти", "Перетин", "Поворот Y", "Масив X", "Оболонка"};
   public final NodeDesigner.Node[] nodes = new NodeDesigner.Node[6];
   public int output = 0;

   public NodeDesigner() {
      for (int var1 = 0; var1 < this.nodes.length; var1++) {
         this.nodes[var1] = new NodeDesigner.Node();
         this.nodes[var1].a = Math.max(0, var1 - 1);
      }

      this.nodes[1].shape = AdvancedGenerators.GenType.PRISM;
      this.nodes[2].op = 1;
      this.nodes[2].a = 0;
      this.nodes[2].b = 1;
   }

   private static StudioDocument cloneDoc(StudioDocument var0) {
      StudioDocument var1 = new StudioDocument("Node", var0.getWidth(), var0.getHeight(), var0.getLength());
      var1.restoreSnapshot(var0.createSnapshot());
      return var1;
   }

   public StudioDocument build(BlockEntry var1, BlockEntry var2) {
      if (this.output >= 0 && this.output < this.nodes.length) {
         return this.run(this.output, new StudioDocument[this.nodes.length], var1, var2);
      } else {
         throw new IllegalArgumentException("Некоректний вихід");
      }
   }

   private StudioDocument run(int var1, StudioDocument[] var2, BlockEntry var3, BlockEntry var4) {
      if (var2[var1] != null) {
         return var2[var1];
      } else {
         NodeDesigner.Node var5 = this.nodes[var1];
         StudioDocument var6;
         if (var5.op == 0) {
            AdvancedGenerators.Params var14 = new AdvancedGenerators.Params();
            var14.type = var5.shape;
            var14.variant = Math.floorMod(var5.variant, var5.shape.variants.length);
            var14.width = var5.w;
            var14.height = var5.h;
            var14.length = var5.l;
            var14.primary = var3;
            var14.secondary = var4;
            var6 = AdvancedGenerators.generate(var14);
         } else {
            if (var5.a < 0 || var5.a >= var1) {
               throw new IllegalArgumentException("Вхід A має бути попереднім вузлом");
            }

            StudioDocument var7 = this.run(var5.a, var2, var3, var4);
            if (var5.op >= 1 && var5.op <= 3) {
               if (var5.b < 0 || var5.b >= var1) {
                  throw new IllegalArgumentException("Вхід B має бути попереднім вузлом");
               }

               var6 = this.combine(var7, this.run(var5.b, var2, var3, var4), var5);
            } else if (var5.op == 4) {
               var6 = cloneDoc(var7);
               var6.rotateY90();
            } else if (var5.op == 5) {
               int var8 = Math.max(2, Math.min(8, var5.copies));
               int var9 = Math.max(1, Math.min(96, var5.dx));
               var6 = new StudioDocument("NodeArray", var7.getWidth() + (var8 - 1) * var9, var7.getHeight(), var7.getLength());

               for (int var10 = 0; var10 < var7.getLength(); var10++) {
                  for (int var11 = 0; var11 < var7.getHeight(); var11++) {
                     for (int var12 = 0; var12 < var7.getWidth(); var12++) {
                        if (!var7.getBlock(var12, var11, var10).isAir()) {
                           for (int var13 = 0; var13 < var8; var13++) {
                              var6.setBlockRaw(var12 + var13 * var9, var11, var10, var7.getBlock(var12, var11, var10));
                           }
                        }
                     }
                  }
               }
            } else {
               if (var5.op != 6) {
                  throw new IllegalArgumentException("Невідома операція");
               }

               var6 = cloneDoc(var7);
               var6.hollowInterior();
            }
         }

         return var2[var1] = var6;
      }
   }

   private StudioDocument combine(StudioDocument var1, StudioDocument var2, NodeDesigner.Node var3) {
      if (Math.abs((long)var3.dx) <= 96L && Math.abs((long)var3.dy) <= 96L && Math.abs((long)var3.dz) <= 96L) {
         int var4 = var3.op == 1 ? -Math.min(0, var3.dx) : 0;
         int var5 = var3.op == 1 ? -Math.min(0, var3.dy) : 0;
         int var6 = var3.op == 1 ? -Math.min(0, var3.dz) : 0;
         int var7 = var3.op == 1 ? Math.max(var1.getWidth(), var3.dx + var2.getWidth()) + var4 : var1.getWidth();
         int var8 = var3.op == 1 ? Math.max(var1.getHeight(), var3.dy + var2.getHeight()) + var5 : var1.getHeight();
         int var9 = var3.op == 1 ? Math.max(var1.getLength(), var3.dz + var2.getLength()) + var6 : var1.getLength();
         StudioDocument var10 = new StudioDocument("NodeBoolean", var7, var8, var9);

         for (int var11 = 0; var11 < var8; var11++) {
            for (int var12 = 0; var12 < var7; var12++) {
               for (int var13 = 0; var13 < var9; var13++) {
                  BlockEntry var14 = var1.getBlock(var12 - var4, var11 - var5, var13 - var6);
                  BlockEntry var15 = var2.getBlock(var12 - var4 - var3.dx, var11 - var5 - var3.dy, var13 - var6 - var3.dz);
                  BlockEntry var16 = BlockEntry.AIR;
                  if (var3.op == 1) {
                     var16 = var14.isAir() ? var15 : var14;
                  } else if (var3.op == 2 && !var14.isAir() && var15.isAir() || var3.op == 3 && !var14.isAir() && !var15.isAir()) {
                     var16 = var14;
                  }

                  if (!var16.isAir()) {
                     var10.setBlockRaw(var12, var11, var13, var16);
                  }
               }
            }
         }

         return var10;
      } else {
         throw new IllegalArgumentException("Зсув -96..96");
      }
   }

   public static final class Node {
      public int op = 0;
      public int a = 0;
      public int b = 1;
      public int w = 21;
      public int h = 14;
      public int l = 21;
      public int variant = 0;
      public int dx = 8;
      public int dy = 0;
      public int dz = 0;
      public int copies = 2;
      public AdvancedGenerators.GenType shape = AdvancedGenerators.GenType.DOME;
   }
}
