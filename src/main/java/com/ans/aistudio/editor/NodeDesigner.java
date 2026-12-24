package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class NodeDesigner {
   public static final String[] OPS = new String[]{"Форма", "Об'єднати", "Відняти", "Перетин", "Поворот Y", "Масив X", "Оболонка"};
   public final NodeDesigner.Node[] nodes = new NodeDesigner.Node[6];
   public int output = 0;

   public NodeDesigner() {
      for (int index = 0; index < this.nodes.length; index++) {
         this.nodes[index] = new NodeDesigner.Node();
         this.nodes[index].a = Math.max(0, index - 1);
      }

      this.nodes[1].shape = AdvancedGenerators.GenType.PRISM;
      this.nodes[2].op = 1;
      this.nodes[2].a = 0;
      this.nodes[2].b = 1;
   }

   private static StudioDocument cloneDoc(StudioDocument studioDocument) {
      StudioDocument studioDocument2 = new StudioDocument("Node", studioDocument.getWidth(), studioDocument.getHeight(), studioDocument.getLength());
      studioDocument2.restoreSnapshot(studioDocument.createSnapshot());
      return studioDocument2;
   }

   public StudioDocument build(BlockEntry blockEntry, BlockEntry blockEntry2) {
      if (this.output >= 0 && this.output < this.nodes.length) {
         return this.run(this.output, new StudioDocument[this.nodes.length], blockEntry, blockEntry2);
      } else {
         throw new IllegalArgumentException("Некоректний вихід");
      }
   }

   private StudioDocument run(int index, StudioDocument[] studioDocumentArray, BlockEntry blockEntry, BlockEntry blockEntry2) {
      if (studioDocumentArray[index] != null) {
         return studioDocumentArray[index];
      } else {
         NodeDesigner.Node node = this.nodes[index];
         StudioDocument studioDocument;
         if (node.op == 0) {
            AdvancedGenerators.Params params = new AdvancedGenerators.Params();
            params.type = node.shape;
            params.variant = Math.floorMod(node.variant, node.shape.variants.length);
            params.width = node.w;
            params.height = node.h;
            params.length = node.l;
            params.primary = blockEntry;
            params.secondary = blockEntry2;
            studioDocument = AdvancedGenerators.generate(params);
         } else {
            if (node.a < 0 || node.a >= index) {
               throw new IllegalArgumentException("Вхід A має бути попереднім вузлом");
            }

            StudioDocument run2 = this.run(node.a, studioDocumentArray, blockEntry, blockEntry2);
            if (node.op >= 1 && node.op <= 3) {
               if (node.b < 0 || node.b >= index) {
                  throw new IllegalArgumentException("Вхід B має бути попереднім вузлом");
               }

               studioDocument = this.combine(run2, this.run(node.b, studioDocumentArray, blockEntry, blockEntry2), node);
            } else if (node.op == 4) {
               studioDocument = cloneDoc(run2);
               studioDocument.rotateY90();
            } else if (node.op == 5) {
               int max2 = Math.max(2, Math.min(8, node.copies));
               int max3 = Math.max(1, Math.min(96, node.dx));
               studioDocument = new StudioDocument("NodeArray", run2.getWidth() + (max2 - 1) * max3, run2.getHeight(), run2.getLength());

               for (int index2 = 0; index2 < run2.getLength(); index2++) {
                  for (int index3 = 0; index3 < run2.getHeight(); index3++) {
                     for (int index4 = 0; index4 < run2.getWidth(); index4++) {
                        if (!run2.getBlock(index4, index3, index2).isAir()) {
                           for (int index5 = 0; index5 < max2; index5++) {
                              studioDocument.setBlockRaw(index4 + index5 * max3, index3, index2, run2.getBlock(index4, index3, index2));
                           }
                        }
                     }
                  }
               }
            } else {
               if (node.op != 6) {
                  throw new IllegalArgumentException("Невідома операція");
               }

               studioDocument = cloneDoc(run2);
               studioDocument.hollowInterior();
            }
         }

         return studioDocumentArray[index] = studioDocument;
      }
   }

   private StudioDocument combine(StudioDocument studioDocument, StudioDocument studioDocument2, NodeDesigner.Node node) {
      if (Math.abs((long)node.dx) <= 96L && Math.abs((long)node.dy) <= 96L && Math.abs((long)node.dz) <= 96L) {
         int index = node.op == 1 ? -Math.min(0, node.dx) : 0;
         int index2 = node.op == 1 ? -Math.min(0, node.dy) : 0;
         int index3 = node.op == 1 ? -Math.min(0, node.dz) : 0;
         int index4 = node.op == 1 ? Math.max(studioDocument.getWidth(), node.dx + studioDocument2.getWidth()) + index : studioDocument.getWidth();
         int index5 = node.op == 1 ? Math.max(studioDocument.getHeight(), node.dy + studioDocument2.getHeight()) + index2 : studioDocument.getHeight();
         int index6 = node.op == 1 ? Math.max(studioDocument.getLength(), node.dz + studioDocument2.getLength()) + index3 : studioDocument.getLength();
         StudioDocument studioDocument3 = new StudioDocument("NodeBoolean", index4, index5, index6);

         for (int index7 = 0; index7 < index5; index7++) {
            for (int index8 = 0; index8 < index4; index8++) {
               for (int index9 = 0; index9 < index6; index9++) {
                  BlockEntry block = studioDocument.getBlock(index8 - index, index7 - index2, index9 - index3);
                  BlockEntry block2 = studioDocument2.getBlock(index8 - index - node.dx, index7 - index2 - node.dy, index9 - index3 - node.dz);
                  BlockEntry air = BlockEntry.AIR;
                  if (node.op == 1) {
                     air = block.isAir() ? block2 : block;
                  } else if (node.op == 2 && !block.isAir() && block2.isAir() || node.op == 3 && !block.isAir() && !block2.isAir()) {
                     air = block;
                  }

                  if (!air.isAir()) {
                     studioDocument3.setBlockRaw(index8, index7, index9, air);
                  }
               }
            }
         }

         return studioDocument3;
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
