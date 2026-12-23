package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class PrimitiveGenerator {
   private PrimitiveGenerator() {
   }

   public static int generate(StudioDocument var0, PrimitiveGenerator.PrimitiveType var1, BlockEntry var2, int var3, int var4, int var5) {
      int var6 = Math.max(2, Math.min(48, var3));
      int var7 = Math.max(2, Math.min(64, var4));
      int var8 = Math.max(1, Math.min(8, var5));
      int var9 = var0.getWidth() / 2;
      int var10 = var0.getLength() / 2;
      int var11 = var0.activeLayer;
      var0.beginAction("Primitive: " + var1.label);
      int var12 = 0;
      switch (var1) {
         case ARCH:
            for (int var24 = -var6; var24 <= var6; var24++) {
               for (int var30 = 0; var30 <= var6; var30++) {
                  double var35 = Math.sqrt(var24 * var24 + var30 * var30);
                  if (var35 <= var6 && var35 >= var6 - var8) {
                     var0.setBlockWithSymmetry(var9 + var24, var11 + var30, var10, var2);
                     var12++;
                  }
               }
            }
            break;
         case SPIRAL_STAIRS:
            for (int var23 = 0; var23 < var7; var23++) {
               double var29 = var23 * 0.65;
               int var38 = var9 + (int)Math.round(Math.cos(var29) * var6);
               int var39 = var10 + (int)Math.round(Math.sin(var29) * var6);
               var0.setBlockWithHistory(var9, var11 + var23, var10, var2);
               var0.setBlockWithHistory(var38, var11 + var23, var39, var2);
               var12 += 2;
            }
            break;
         case CYLINDER:
            for (int var22 = 0; var22 < var7; var22++) {
               for (int var28 = -var6; var28 <= var6; var28++) {
                  for (int var34 = -var6; var34 <= var6; var34++) {
                     double var37 = Math.sqrt(var34 * var34 + var28 * var28);
                     if (var37 <= var6 && var37 >= var6 - var8) {
                        var0.setBlockWithHistory(var9 + var34, var11 + var22, var10 + var28, var2);
                        var12++;
                     }
                  }
               }
            }
            break;
         case CONE:
            for (int var21 = 0; var21 < var7; var21++) {
               float var27 = var6 * (1.0F - (float)var21 / Math.max(1, var7));

               for (int var33 = -var6; var33 <= var6; var33++) {
                  for (int var36 = -var6; var36 <= var6; var36++) {
                     double var17 = Math.sqrt(var36 * var36 + var33 * var33);
                     if (var17 <= var27 && var17 >= var27 - var8) {
                        var0.setBlockWithHistory(var9 + var36, var11 + var21, var10 + var33, var2);
                        var12++;
                     }
                  }
               }
            }
            break;
         case DOME:
            for (int var20 = 0; var20 <= var6; var20++) {
               for (int var26 = -var6; var26 <= var6; var26++) {
                  for (int var32 = -var6; var32 <= var6; var32++) {
                     double var16 = Math.sqrt(var32 * var32 + var20 * var20 + var26 * var26);
                     if (var16 <= var6 && var16 >= var6 - var8) {
                        var0.setBlockWithHistory(var9 + var32, var11 + var20, var10 + var26, var2);
                        var12++;
                     }
                  }
               }
            }
            break;
         case GABLE_ROOF:
            for (int var19 = 0; var19 <= var6; var19++) {
               int var25 = var11 + var19;

               for (int var31 = -var6; var31 <= var6; var31++) {
                  var0.setBlockWithHistory(var9 - var6 + var19, var25, var10 + var31, var2);
                  var0.setBlockWithHistory(var9 + var6 - var19, var25, var10 + var31, var2);
                  var12 += 2;
               }
            }
            break;
         case PYRAMID_ROOF:
            for (int var13 = 0; var13 <= var6; var13++) {
               int var14 = var6 - var13;

               for (int var15 = -var14; var15 <= var14; var15++) {
                  var0.setBlockWithHistory(var9 + var15, var11 + var13, var10 - var14, var2);
                  var0.setBlockWithHistory(var9 + var15, var11 + var13, var10 + var14, var2);
                  var0.setBlockWithHistory(var9 - var14, var11 + var13, var10 + var15, var2);
                  var0.setBlockWithHistory(var9 + var14, var11 + var13, var10 + var15, var2);
                  var12 += 4;
               }
            }
      }

      var0.commitAction();
      return var12;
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
         PrimitiveGenerator.PrimitiveType[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }
}
