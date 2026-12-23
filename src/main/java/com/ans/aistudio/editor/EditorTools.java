package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class EditorTools {
   private EditorTools() {
   }

   public static void drawLine2D(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6) {
      int var7 = Math.abs(var4 - var2);
      int var8 = Math.abs(var5 - var3);
      int var9 = var2 < var4 ? 1 : -1;
      int var10 = var3 < var5 ? 1 : -1;
      int var11 = var7 - var8;
      int var12 = var2;
      int var13 = var3;
      var0.beginAction("Line 2D");

      while (true) {
         var0.setBlockWithHistory(var12, var1, var13, var6);
         if (var12 == var4 && var13 == var5) {
            var0.commitAction();
            return;
         }

         int var14 = var11 * 2;
         if (var14 > -var8) {
            var11 -= var8;
            var12 += var9;
         }

         if (var14 < var7) {
            var11 += var7;
            var13 += var10;
         }
      }
   }

   public static void drawRect2D(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6, boolean var7) {
      int var8 = Math.min(var2, var4);
      int var9 = Math.max(var2, var4);
      int var10 = Math.min(var3, var5);
      int var11 = Math.max(var3, var5);
      var0.beginAction(var7 ? "Hollow Rect 2D" : "Rect 2D");

      for (int var12 = var10; var12 <= var11; var12++) {
         for (int var13 = var8; var13 <= var9; var13++) {
            if (!var7 || var13 == var8 || var13 == var9 || var12 == var10 || var12 == var11) {
               var0.setBlockWithHistory(var13, var1, var12, var6);
            }
         }
      }

      var0.commitAction();
   }

   public static void drawCircle2D(StudioDocument var0, int var1, int var2, int var3, int var4, BlockEntry var5, boolean var6) {
      int var7 = Math.max(0, var4);
      int var8 = var7 * var7;
      int var9 = Math.max(0, (var7 - 1) * (var7 - 1));
      var0.beginAction(var6 ? "Ring 2D" : "Circle 2D");

      for (int var10 = -var7; var10 <= var7; var10++) {
         for (int var11 = -var7; var11 <= var7; var11++) {
            int var12 = var11 * var11 + var10 * var10;
            if (var12 <= var8 && (!var6 || var12 >= var9)) {
               var0.setBlockWithHistory(var2 + var11, var1, var3 + var10, var5);
            }
         }
      }

      var0.commitAction();
   }

   public static void floodFill2D(StudioDocument var0, int var1, int var2, int var3, BlockEntry var4) {
      if (var0.inBounds(var2, var1, var3)) {
         BlockEntry var5 = var0.getBlock(var2, var1, var3);
         if (!var5.equals(var4)) {
            int var6 = var0.getWidth();
            int var7 = var0.getLength();
            boolean[] var8 = new boolean[var6 * var7];
            int[] var9 = new int[var6 * var7];
            int var10 = 0;
            int var11 = 0;
            var9[var11++] = var3 * var6 + var2;
            var8[var9[0]] = true;
            int[] var12 = new int[]{1, -1, 0, 0};
            int[] var13 = new int[]{0, 0, 1, -1};
            var0.beginAction("Flood Fill 2D");

            while (var10 < var11) {
               int var14 = var9[var10++];
               int var15 = var14 % var6;
               int var16 = var14 / var6;
               var0.setBlockWithHistory(var15, var1, var16, var4);

               for (int var17 = 0; var17 < 4; var17++) {
                  int var18 = var15 + var12[var17];
                  int var19 = var16 + var13[var17];
                  int var20 = var19 * var6 + var18;
                  if (var0.inBounds(var18, var1, var19) && !var8[var20] && var0.getBlock(var18, var1, var19).equals(var5)) {
                     var8[var20] = true;
                     var9[var11++] = var20;
                  }
               }
            }

            var0.commitAction();
         }
      }
   }

   public static void fillBox3D(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7, boolean var8) {
      int var9 = Math.max(0, Math.min(var1, var4));
      int var10 = Math.min(var0.getWidth() - 1, Math.max(var1, var4));
      int var11 = Math.max(0, Math.min(var2, var5));
      int var12 = Math.min(var0.getHeight() - 1, Math.max(var2, var5));
      int var13 = Math.max(0, Math.min(var3, var6));
      int var14 = Math.min(var0.getLength() - 1, Math.max(var3, var6));

      for (int var15 = var11; var15 <= var12; var15++) {
         for (int var16 = var13; var16 <= var14; var16++) {
            for (int var17 = var9; var17 <= var10; var17++) {
               if (!var8 || var17 == var9 || var17 == var10 || var15 == var11 || var15 == var12 || var16 == var13 || var16 == var14) {
                  var0.setBlockRaw(var17, var15, var16, var7);
               }
            }
         }
      }
   }

   public static void fillCylinder3D(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6, boolean var7) {
      int var8 = Math.max(1, var5);
      int var9 = var8 * var8;
      int var10 = Math.max(0, (var8 - 1) * (var8 - 1));

      for (int var11 = var2; var11 < var2 + var4; var11++) {
         for (int var12 = -var8; var12 <= var8; var12++) {
            for (int var13 = -var8; var13 <= var8; var13++) {
               int var14 = var13 * var13 + var12 * var12;
               if (var14 <= var9 && (!var7 || var14 >= var10)) {
                  var0.setBlockRaw(var1 + var13, var11, var3 + var12, var6);
               }
            }
         }
      }
   }

   public static void fillSphere3D(StudioDocument var0, int var1, int var2, int var3, int var4, BlockEntry var5, boolean var6, boolean var7) {
      int var8 = Math.max(1, var4);
      int var9 = var8 * var8;
      int var10 = Math.max(0, (var8 - 1) * (var8 - 1));
      int var11 = var7 ? 0 : -var8;

      for (int var12 = var11; var12 <= var8; var12++) {
         for (int var13 = -var8; var13 <= var8; var13++) {
            for (int var14 = -var8; var14 <= var8; var14++) {
               int var15 = var14 * var14 + var12 * var12 + var13 * var13;
               if (var15 <= var9 && (!var6 || var15 >= var10)) {
                  var0.setBlockRaw(var1 + var14, var2 + var12, var3 + var13, var5);
               }
            }
         }
      }
   }
}
