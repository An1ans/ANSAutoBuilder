package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class Modules {
   public final int[][] cells = new int[8][8];
   public int x;
   public int z;
   public static final String[] names = new String[]{"Пусто", "Корпус", "Коридор X", "Коридор Z", "Перехрестя", "Ангар"};

   public static boolean port(int var0, boolean var1) {
      return var0 > 0 && var0 != (var1 ? 3 : 2);
   }

   public StudioDocument build() {
      int var1 = 0;
      int var2 = 0;

      for (int var3 = 0; var3 < 8; var3++) {
         for (int var4 = 0; var4 < 8; var4++) {
            if (this.cells[var3][var4] > 0) {
               var1 = Math.max(var1, var3 + 1);
               var2 = Math.max(var2, var4 + 1);
            }
         }
      }

      if (var1 == 0) {
         return null;
      } else {
         StudioDocument var20 = new StudioDocument("Modules", 16 * var1, 13, 16 * var2);
         BlockEntry var21 = BlockEntry.parse("minecraft:stonebrick");
         BlockEntry var5 = BlockEntry.parse("minecraft:iron_block");
         BlockEntry var6 = BlockEntry.parse("minecraft:glass");
         BlockEntry var7 = BlockEntry.parse("minecraft:glowstone");

         for (int var8 = 0; var8 < var1; var8++) {
            for (int var9 = 0; var9 < var2; var9++) {
               int var10 = this.cells[var8][var9];
               if (var10 != 0) {
                  int var11 = var10 == 5 ? 12 : (var10 == 1 ? 8 : 5);

                  for (int var12 = 0; var12 < 16; var12++) {
                     for (int var13 = 0; var13 < 16; var13++) {
                        boolean var14 = var12 >= 5 && var12 <= 10;
                        boolean var15 = var13 >= 5 && var13 <= 10;
                        if ((var10 != 2 || var15) && (var10 != 3 || var14) && (var10 != 4 || var14 || var15)) {
                           boolean var16 = var12 == 0
                              || var12 == 15
                              || var13 == 0
                              || var13 == 15
                              || (var10 == 2 || var10 == 4 && !var14) && (var13 == 5 || var13 == 10)
                              || (var10 == 3 || var10 == 4 && !var15) && (var12 == 5 || var12 == 10);
                           boolean var17 = port(var10, true) && (var12 == 0 || var12 == 15) && var13 >= 6 && var13 <= 9
                              || port(var10, false) && (var13 == 0 || var13 == 15) && var12 >= 6 && var12 <= 9;

                           for (int var18 = 0; var18 <= var11; var18++) {
                              BlockEntry var19;
                              if (var18 == 0) {
                                 var19 = var21;
                              } else if (var18 == var11) {
                                 var19 = var12 % 8 == 0 && var13 % 8 == 0 ? var7 : var5;
                              } else {
                                 if (!var16 || var17 && var18 <= 3) {
                                    continue;
                                 }

                                 var19 = var18 >= 2 && var18 <= var11 - 2 && var12 % 5 != 0 && var13 % 5 != 0 ? var6 : var5;
                              }

                              if (var16 && var18 == 3 && (var12 != 0 && var12 != 15 ? var12 : var13) % 5 != 0 && !var17) {
                                 var19 = var6;
                              }

                              var20.setBlockRaw(var8 * 16 + var12, var18, var9 * 16 + var13, var19);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var20;
      }
   }
}
