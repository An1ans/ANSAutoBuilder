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

   public static boolean pattern(int var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      boolean var7 = var1 == 0 || var1 == var4 - 1;
      boolean var8 = var2 == 0 || var2 == var5 - 1;
      boolean var9 = var3 == 0 || var3 == var6 - 1;
      switch (var0) {
         case 0:
            return (var1 + var2 + var3) % 2 == 0;
         case 1:
            return (var7 ? 1 : 0) + (var8 ? 1 : 0) + (var9 ? 1 : 0) >= 2;
         case 2:
            return var2 <= (long)var1 * Math.min(var5 - 1, var4 - 1) / Math.max(1, var4 - 1);
         case 3:
            return (var2 == 0 || var2 == var5 - 1 || var2 % 4 == 0) && (var7 || var9 || var1 % 5 == 0 || var3 % 5 == 0);
         default:
            return false;
      }
   }

   public static int apply(StudioDocument var0, int var1, BlockEntry var2) {
      if (var1 < 0 || var1 >= 6 || !var0.hasSelection) {
         return -1;
      } else if (var0.layerLocked[var0.activeStudioLayer]) {
         return -2;
      } else if (var1 >= 4 || var2 != null && !var2.isAir()) {
         int var3 = Math.max(0, var0.selMinX);
         int var4 = Math.max(0, var0.selMinY);
         int var5 = Math.max(0, var0.selMinZ);
         int var6 = Math.min(var0.getWidth() - 1, var0.selMaxX) - var3 + 1;
         int var7 = Math.min(var0.getHeight() - 1, var0.selMaxY) - var4 + 1;
         int var8 = Math.min(var0.getLength() - 1, var0.selMaxZ) - var5 + 1;
         if (var6 < 1 || var7 < 1 || var8 < 1) {
            return -1;
         } else if ((long)var6 * var7 * var8 > 250000L) {
            return -4;
         } else {
            BlockEntry var9 = var1 == 4 ? new BlockEntry(Blocks.field_150333_U, 5) : null;
            BlockEntry var10 = var1 == 5 ? new BlockEntry(Blocks.field_150349_c, 0) : null;
            BlockEntry var11 = var1 == 5 ? new BlockEntry(Blocks.field_150328_O, 0) : null;
            if ((var1 != 4 || var9 != null && !var9.isAir()) && (var1 != 5 || var10 != null && !var10.isAir() && var11 != null && !var11.isAir())) {
               var0.beginAction(NAMES[var1]);
               int var12 = 0;

               try {
                  for (int var13 = 0; var13 < var7; var13++) {
                     for (int var14 = 0; var14 < var8; var14++) {
                        for (int var15 = 0; var15 < var6; var15++) {
                           int var16 = var3 + var15;
                           int var17 = var4 + var13;
                           int var18 = var5 + var14;
                           if (var0.getBlock(var16, var17, var18).isAir()) {
                              BlockEntry var19 = null;
                              if (var1 < 4 && pattern(var1, var15, var13, var14, var6, var7, var8)) {
                                 var19 = var2;
                              }

                              if (var1 == 4 && (var13 == 1 || var13 == var7 - 2) && (var15 == 0 || var15 == var6 - 1 || var14 == 0 || var14 == var8 - 1)) {
                                 int var20 = var16 + (var15 == 0 ? 1 : (var15 == var6 - 1 ? -1 : 0));
                                 int var21 = var18 + (var14 == 0 ? 1 : (var14 == var8 - 1 ? -1 : 0));
                                 if ((var20 != var16 || var21 != var18) && var0.inBounds(var20, var17, var21) && !var0.getBlock(var20, var17, var21).isAir()) {
                                    var19 = var9;
                                 }
                              }

                              if (var1 == 5
                                 && var13 == 0
                                 && var7 >= 2
                                 && var17 > 0
                                 && (var15 == 0 || var15 == var6 - 1 || var14 == 0 || var14 == var8 - 1)
                                 && (var15 + var14) % 4 == 1
                                 && !var0.getBlock(var16, var17 - 1, var18).isAir()
                                 && var0.getBlock(var16, var17 + 1, var18).isAir()) {
                                 var0.setBlockWithHistory(var16, var17, var18, var10);
                                 var0.setBlockWithHistory(var16, var17 + 1, var18, var11);
                                 var12 += 2;
                              }

                              if (var19 != null) {
                                 var0.setBlockWithHistory(var16, var17, var18, var19);
                                 var12++;
                              }
                           }
                        }
                     }
                  }
               } finally {
                  var0.commitAction();
               }

               return var12;
            } else {
               return -3;
            }
         }
      } else {
         return -3;
      }
   }
}
