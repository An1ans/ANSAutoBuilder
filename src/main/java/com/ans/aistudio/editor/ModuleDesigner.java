package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class ModuleDesigner {
   public static final String[] NAMES = new String[]{
      "Порожньо", "Корпус", "Коридор", "Кут", "Т-вузол", "Перехрестя", "Ангар", "Термінал", "Склад", "Оранжерея", "Шлюз"
   };
   public static final int[] PORTS = new int[]{0, 15, 5, 3, 7, 15, 15, 1, 15, 15, 5};
   public final int[][] types = new int[8][8];
   public final int[][] rotation = new int[8][8];
   static final int[] DX = new int[]{1, 0, -1, 0};
   static final int[] DZ = new int[]{0, 1, 0, -1};

   public int ports(int var1, int var2) {
      if (var1 >= 0 && var1 < 8 && var2 >= 0 && var2 < 8) {
         int var3 = PORTS[this.types[var1][var2]];
         int var4 = this.rotation[var1][var2] & 3;
         return (var3 << var4 | var3 >> 4 - var4) & 15;
      } else {
         return 0;
      }
   }

   public boolean connected(int var1, int var2, int var3) {
      return (this.ports(var1, var2) & 1 << var3) != 0 && (this.ports(var1 + DX[var3], var2 + DZ[var3]) & 1 << (var3 + 2) % 4) != 0;
   }

   private boolean foot(int var1, int var2, int var3, int var4, int var5) {
      int var6 = this.types[var1][var2];
      int var7 = this.ports(var1, var2);
      int var8 = var5 / 2;
      if (var6 == 0) {
         return false;
      } else {
         return var6 != 1 && (var6 < 6 || var6 > 9)
            ? Math.abs(var3 - var8) <= 2 && Math.abs(var4 - var8) <= 2
               || (var7 & 1) != 0 && var3 >= var8 && Math.abs(var4 - var8) <= 2
               || (var7 & 2) != 0 && var4 >= var8 && Math.abs(var3 - var8) <= 2
               || (var7 & 4) != 0 && var3 <= var8 && Math.abs(var4 - var8) <= 2
               || (var7 & 8) != 0 && var4 <= var8 && Math.abs(var3 - var8) <= 2
            : true;
      }
   }

   public StudioDocument build(int var1, BlockEntry var2) {
      if (var1 >= 9 && var1 <= 21 && var1 % 2 != 0 && var2 != null && !var2.isAir()) {
         int var3 = 0;
         int var4 = 0;

         for (int var5 = 0; var5 < 8; var5++) {
            for (int var6 = 0; var6 < 8; var6++) {
               if (this.types[var5][var6] != 0) {
                  var3 = Math.max(var3, var5 + 1);
                  var4 = Math.max(var4, var6 + 1);
               }
            }
         }

         if (var3 == 0) {
            throw new IllegalArgumentException("Додайте модулі");
         } else {
            StudioDocument var21 = new StudioDocument("Modular_Designer", var3 * var1, 13, var4 * var1);
            BlockEntry var22 = BlockEntry.parse("minecraft:stonebrick");
            BlockEntry var7 = BlockEntry.parse("minecraft:iron_block");
            BlockEntry var8 = BlockEntry.parse("minecraft:glass");
            BlockEntry var9 = BlockEntry.parse("minecraft:glowstone");

            for (int var10 = 0; var10 < var3; var10++) {
               for (int var11 = 0; var11 < var4; var11++) {
                  int var12 = this.types[var10][var11];
                  if (var12 != 0) {
                     int var13 = var12 == 6 ? 12 : (var12 == 7 ? 7 : (var12 >= 8 ? 8 : (var12 == 1 ? 8 : 5)));

                     for (int var14 = 0; var14 < var1; var14++) {
                        for (int var15 = 0; var15 < var1; var15++) {
                           if (this.foot(var10, var11, var14, var15, var1)) {
                              boolean var16 = var14 == 0
                                 || var15 == 0
                                 || var14 == var1 - 1
                                 || var15 == var1 - 1
                                 || !this.foot(var10, var11, var14 - 1, var15, var1)
                                 || !this.foot(var10, var11, var14 + 1, var15, var1)
                                 || !this.foot(var10, var11, var14, var15 - 1, var1)
                                 || !this.foot(var10, var11, var14, var15 + 1, var1);
                              boolean var17 = var14 == var1 - 1 && Math.abs(var15 - var1 / 2) <= 1 && this.connected(var10, var11, 0)
                                 || var15 == var1 - 1 && Math.abs(var14 - var1 / 2) <= 1 && this.connected(var10, var11, 1)
                                 || var14 == 0 && Math.abs(var15 - var1 / 2) <= 1 && this.connected(var10, var11, 2)
                                 || var15 == 0 && Math.abs(var14 - var1 / 2) <= 1 && this.connected(var10, var11, 3);
                              int var18 = var10 * var1 + var14;
                              int var19 = var11 * var1 + var15;
                              var21.setBlockRaw(var18, 0, var19, var22);
                              var21.setBlockRaw(var18, var13, var19, (var14 + var15) % 7 == 0 ? var9 : var7);
                              if (var16) {
                                 for (int var20 = 1; var20 < var13; var20++) {
                                    if (!var17 || var20 > 3) {
                                       var21.setBlockRaw(
                                          var18,
                                          var20,
                                          var19,
                                          (var12 != 9 || var20 < 3 || var20 > 6) && (var12 < 6 || var20 != 3 || (var14 + var15) % 4 == 0) ? var2 : var8
                                       );
                                    }
                                 }
                              }

                              if (var12 == 8 && !var16 && (var14 == 2 || var14 == var1 - 3) && var15 % 5 == 2) {
                                 for (int var23 = 1; var23 <= 3; var23++) {
                                    var21.setBlockRaw(var18, var23, var19, var7);
                                 }
                              }

                              if (var12 == 9 && !var16 && var14 % 4 == 2 && var15 % 4 == 2) {
                                 var21.setBlockRaw(var18, 1, var19, BlockEntry.parse("minecraft:grass"));
                              }
                           }
                        }
                     }
                  }
               }
            }

            return var21;
         }
      } else {
         throw new IllegalArgumentException("Сітка: непарне 9–21");
      }
   }
}
