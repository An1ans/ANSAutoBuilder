package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Random;

final class WorldGenerators {
   private WorldGenerators() {
   }

   private static BlockEntry b(String var0) {
      return BlockEntry.parse("minecraft:" + var0);
   }

   private static void put(StudioDocument var0, int var1, int var2, int var3, BlockEntry var4) {
      if (var1 >= 0 && var1 < var0.getWidth() && var2 >= 0 && var2 < var0.getHeight() && var3 >= 0 && var3 < var0.getLength()) {
         var0.setBlockRaw(var1, var2, var3, var4);
      }
   }

   private static void box(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      for (int var8 = Math.max(0, var2); var8 <= Math.min(var5, var0.getHeight() - 1); var8++) {
         for (int var9 = Math.max(0, var3); var9 <= Math.min(var6, var0.getLength() - 1); var9++) {
            for (int var10 = Math.max(0, var1); var10 <= Math.min(var4, var0.getWidth() - 1); var10++) {
               put(var0, var10, var8, var9, var7);
            }
         }
      }
   }

   static StudioDocument build(AdvancedGenerators.Params var0, int var1, int var2, int var3, BlockEntry var4, BlockEntry var5) {
      int var6 = Math.floorMod(var0.variant, var0.type.variants.length);
      StudioDocument var7 = new StudioDocument(var0.type.name() + "_" + (var6 + 1) + "_" + var1 + "x" + var2 + "x" + var3, var1, var2, var3);
      Random var8 = new Random(var0.seed * 71237L);
      switch (var0.type) {
         case ROAD:
            road(var7, var6, var4, var5, var0.thickness);
            break;
         case TUNNEL:
            tunnel(var7, var6, var4, var5, var0.thickness, var0.hollow);
            break;
         case DISTRICT:
            district(var7, var6, var4, var5, var8);
            break;
         case MAZE:
            maze(var7, var6, var4, var5, var0.seed);
            break;
         case LANDSCAPE:
            landscape(var7, var6, var4, var5, var0.seed);
            break;
         case CELESTIAL:
            celestial(var7, var6, var4, var5, var0.seed, var0.hollow, var0.thickness);
            break;
         case DUNGEON:
            dungeon(var7, var6, var4, var5, var0.seed);
            break;
         default:
            throw new IllegalArgumentException(var0.type.name());
      }

      return var7;
   }

   private static void road(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getLength();
      int var7 = var0.getHeight();
      int var8 = var5 / 2;
      int var9 = var6 / 2;
      int var10 = Math.max(1, Math.min(Math.min(var5, var6) / 5, Math.max(2, var4 + 2)));
      int var11 = Math.max(var10 + 1, Math.min(var5, var6) / 3);
      int var12 = var1 == 5 ? Math.max(0, var7 - 2) : 0;
      BlockEntry var13 = b("wool");
      BlockEntry var14 = b("glowstone");

      for (int var15 = 0; var15 < var6; var15++) {
         for (int var16 = 0; var16 < var5; var16++) {
            double var17 = Math.abs(var16 - var8);
            switch (var1) {
               case 1:
                  var17 = Math.min(var17, (double)Math.abs(var15 - var9));
                  break;
               case 2:
                  var17 = Math.min(
                     Math.abs(Math.hypot(var16 - var8, var15 - var9) - var11),
                     Math.abs(var15 - var9) < var10 + var11 && Math.abs(var16 - var8) < var10 + var11 ? 100.0 : Math.min(var17, (double)Math.abs(var15 - var9))
                  );
                  break;
               case 3:
                  var17 = Math.min(var15 <= var9 ? var17 : 100.0, (double)Math.abs(var15 - var9));
                  break;
               case 4:
                  var17 = Math.abs(var16 - var8 - Math.sin(var15 * Math.PI * 2.0 / Math.max(1, var6 - 1)) * Math.max(0, var5 / 2 - var10 - 1));
            }

            if (var17 <= var10) {
               put(var0, var16, var12, var15, var17 < 0.6 && var15 % 5 < 3 && Math.abs(var16 - var8) < var10 - 1 ? var13 : var2);
               if (var1 == 5 && var15 % 8 == 0 && var17 <= var10 - 1) {
                  box(var0, var16, 0, var15, var16, var12 - 1, var15, var3);
               }
            } else if (var17 <= var10 + 1) {
               put(var0, var16, var12, var15, var3);
               if ((var15 % 8 == 0 || var16 % 8 == 0) && var7 > var12 + 2) {
                  put(var0, var16, var12 + 1, var15, var3);
                  put(var0, var16, var12 + 2, var15, var14);
               }
            }
         }
      }
   }

   private static void tunnel(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4, boolean var5) {
      int var6 = var0.getWidth();
      int var7 = var0.getHeight();
      int var8 = var0.getLength();
      int var9 = Math.max(1, var4);

      for (int var10 = 0; var10 < var8; var10++) {
         int var11 = var1 == 5 ? (int)(var10 * (var7 / 4.0) / Math.max(1, var8 - 1)) : 0;

         for (int var12 = 0; var12 < var6; var12++) {
            for (int var13 = var11; var13 < var7; var13++) {
               double var14 = Math.abs(2.0 * (var12 + 0.5) / var6 - 1.0);
               double var16 = (var13 - var11 + 0.5) / (var7 - var11);
               double var18 = 2.0 * var16 - 1.0;
               double var20;
               if (var1 == 3) {
                  var14 = Math.abs(4.0 * (var12 + 0.5) / var6 - (var12 < var6 / 2 ? 1 : 3));
                  var20 = Math.hypot(var14, var18);
               } else if (var1 == 0) {
                  var20 = Math.hypot(var14, var18);
               } else if (var1 == 2) {
                  var20 = var16 < 0.52 ? var14 : Math.hypot(var14, 2.0 * (var16 - 0.52));
               } else {
                  var20 = Math.max(var14, Math.abs(var18));
               }

               if (!(var20 > 1.05)) {
                  boolean var22 = var20 >= 1.0 - 2.0 * var9 / Math.min(var6, var7) || var13 == var11;
                  if (!var22 && var5) {
                     if (var1 == 4 && var13 == var11 + Math.min(3, Math.max(1, var7 / 4)) && (var12 == var6 / 4 || var12 == 3 * var6 / 4)) {
                        put(var0, var12, var13, var10, var3);
                     }
                  } else {
                     put(var0, var12, var13, var10, var13 != var11 && var10 % 8 != 0 ? var2 : var3);
                  }
               }
            }
         }

         if (var10 % 7 == 0) {
            put(var0, var6 / 2, var7 - 1, var10, b("glowstone"));
         }
      }
   }

   private static void district(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, Random var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      int var8 = Math.max(5, var1 == 3 ? 8 : 12);
      BlockEntry var9 = b("glass");
      BlockEntry var10 = b("grass");
      BlockEntry var11 = b("glowstone");
      box(var0, 0, 0, 0, var5 - 1, 0, var7 - 1, var3);

      for (int var12 = 0; var12 < var5; var12++) {
         for (int var13 = 0; var13 < var7; var13++) {
            if (var12 % var8 < 2 || var13 % var8 < 2) {
               put(var0, var12, 0, var13, var2);
               if (var12 % var8 == 0 && var13 % 7 == 0 || var13 % var8 == 0 && var12 % 7 == 0) {
                  put(var0, var12, 1, var13, var11);
               }
            }
         }
      }

      for (int var21 = 3; var21 < var5 - 2; var21 += var8) {
         for (int var22 = 3; var22 < var7 - 2; var22 += var8) {
            int var14 = Math.min(var5 - 1, var21 + var8 - 5);
            int var15 = Math.min(var7 - 1, var22 + var8 - 5);
            int var16 = var1 == 3
               ? Math.max(2, var6 / 2 + var4.nextInt(Math.max(1, var6 / 2)))
               : (var1 == 1 ? Math.max(2, var6 / 3) : (var1 == 2 ? Math.max(2, var6 * 2 / 3) : Math.max(2, var6 / 3 + var4.nextInt(Math.max(1, var6 / 2)))));
            if (var1 == 4 && var4.nextBoolean()) {
               box(var0, var21, 0, var22, var14, 0, var15, var10);
               box(var0, var21, 1, var22, var21, var6 / 4, var22, b("log"));
            } else {
               for (int var17 = 1; var17 < var16; var17++) {
                  for (int var18 = var21; var18 <= var14; var18++) {
                     for (int var19 = var22; var19 <= var15; var19++) {
                        boolean var20 = var18 == var21 || var18 == var14 || var19 == var22 || var19 == var15;
                        if (var20 || var17 % 5 == 0 || var17 == var16 - 1) {
                           put(var0, var18, var17, var19, var20 && var17 % 5 >= 2 && var18 % 3 != 0 && var19 % 3 != 0 ? var9 : (var20 ? var2 : var3));
                        }
                     }
                  }
               }

               if (var1 == 1) {
                  for (int var23 = var21; var23 <= var14; var23++) {
                     box(var0, var23, var16, var22, var23, var16 + Math.min(var23 - var21, var14 - var23), var15, var3);
                  }
               }

               if (var1 == 5) {
                  box(var0, var21, 2, var22 - 1, var14, 2, var22 - 1, var3);
               }

               box(var0, (var21 + var14) / 2, 1, var22, (var21 + var14) / 2, 2, var22, BlockEntry.AIR);
            }
         }
      }
   }

   private static void maze(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      int var8 = (var5 - 1) / 2;
      int var9 = (var7 - 1) / 2;
      boolean[][] var10 = new boolean[var5][var7];
      boolean[][] var11 = new boolean[var8][var9];
      int[] var12 = new int[var8 * var9];
      Random var13 = new Random(var4 + var1 * 1087L);
      int var14 = 0;
      var12[0] = 0;
      var11[0][0] = true;
      var10[1][1] = true;
      int[] var15 = new int[]{1, -1, 0, 0};
      int[] var16 = new int[]{0, 0, 1, -1};
      int[] var17 = new int[4];

      while (var14 >= 0) {
         int var18 = var12[var14] % var8;
         int var19 = var12[var14] / var8;
         int var20 = 0;

         for (int var21 = 0; var21 < 4; var21++) {
            int var22 = var18 + var15[var21];
            int var23 = var19 + var16[var21];
            if (var22 >= 0 && var23 >= 0 && var22 < var8 && var23 < var9 && !var11[var22][var23]) {
               var17[var20++] = var21;
            }
         }

         if (var20 == 0) {
            var14--;
         } else {
            int var28 = var17[var13.nextInt(var20)];
            int var30 = var18 + var15[var28];
            int var32 = var19 + var16[var28];
            var11[var30][var32] = true;
            var10[var18 * 2 + 1 + var15[var28]][var19 * 2 + 1 + var16[var28]] = true;
            var10[var30 * 2 + 1][var32 * 2 + 1] = true;
            var12[++var14] = var32 * var8 + var30;
         }
      }

      var10[0][1] = true;

      for (int var24 = 2 * var8 - 1; var24 < var5; var24++) {
         var10[var24][2 * var9 - 1] = true;
      }

      BlockEntry var25 = b("leaves:0");
      BlockEntry var26 = b("packed_ice");

      for (int var27 = 0; var27 < var5; var27++) {
         for (int var29 = 0; var29 < var7; var29++) {
            put(var0, var27, 0, var29, var3);
            if (!var10[var27][var29]) {
               int var31 = var1 == 1 ? Math.min(3, var6 - 1) : (var1 == 3 ? Math.max(1, var13.nextInt(Math.max(2, var6))) : Math.max(1, var6 - 1));
               box(var0, var27, 1, var29, var27, var31, var29, var1 == 1 ? var25 : (var1 == 5 ? var26 : var2));
               if (var1 == 2 && (var27 + var29) % 7 == 0) {
                  put(var0, var27, var31, var29, b("glowstone"));
               }
            } else if (var1 == 4 && var6 > 4 && var29 % 6 == 2) {
               put(var0, var27, var6 - 1, var29, var3);
            }
         }
      }
   }

   private static double noise(double var0, double var2, int var4) {
      return 0.48 * Math.sin(var0 * 5.7 + var4 * 0.17) * Math.cos(var2 * 6.1 + var4 * 0.23)
         + 0.33 * Math.sin(var0 * 12.0 + var2 * 7.0 + var4 * 0.08)
         + 0.19 * Math.cos(var2 * 19.0 - var0 * 12.0 + var4 * 0.9);
   }

   private static void landscape(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      BlockEntry var8 = b("stained_glass:11");
      BlockEntry var9 = b("stained_hardened_clay:14");

      for (int var10 = 0; var10 < var5; var10++) {
         for (int var11 = 0; var11 < var7; var11++) {
            double var12 = 2.0 * (var10 + 0.5) / var5 - 1.0;
            double var14 = 2.0 * (var11 + 0.5) / var7 - 1.0;
            double var16 = Math.hypot(var12, var14);
            double var18 = noise(var12, var14, var4);
            double var20;
            switch (var1) {
               case 0:
                  var20 = 0.18 + 0.72 * Math.exp(-3.0 * Math.pow(var12 - 0.23 * Math.sin(3.0 * var14), 2.0)) + 0.16 * var18;
                  break;
               case 1:
                  var20 = 0.13 + 0.72 * Math.min(1.0, Math.abs(var12 - 0.24 * Math.sin(4.0 * var14)) * 5.0) + 0.1 * var18;
                  break;
               case 2:
                  var20 = Math.max(0.08, (0.93 - var16) * 1.45) * Math.min(1.0, 0.22 + var16 * 3.0) + 0.1 * var18;
                  break;
               case 3:
                  var20 = 0.2
                     + 0.65
                        * Math.max(
                           Math.exp(-8.0 * Math.pow(var12 + 0.5, 2.0) - 8.0 * Math.pow(var14 + 0.3, 2.0)),
                           Math.exp(-8.0 * Math.pow(var12 - 0.38, 2.0) - 10.0 * Math.pow(var14 - 0.35, 2.0))
                        )
                     + 0.15 * var18;
                  break;
               case 4:
                  var20 = 0.38 + 0.22 * Math.sin(var14 * 9.0 + var12 * 3.0) + 0.07 * var18;
                  break;
               default:
                  var20 = 0.15 + Math.floor(5.0 * Math.max(0.0, 1.0 - var16 + 0.15 * var18)) * 0.14;
            }

            int var22 = Math.max(0, Math.min(var6 - 1, (int)(var20 * var6)));
            box(var0, var10, 0, var11, var10, var22, var11, var2);
            put(var0, var10, var22, var11, var1 == 2 && var16 < 0.16 ? var9 : var3);
            if (var1 == 3) {
               for (int var23 = var22 + 1; var23 < Math.min(var6, var6 / 4); var23++) {
                  put(var0, var10, var23, var11, var8);
               }
            }
         }
      }
   }

   private static void celestial(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4, boolean var5, int var6) {
      int var7 = var0.getWidth();
      int var8 = var0.getHeight();
      int var9 = var0.getLength();
      double var10 = Math.max(0.04, 2.0 * Math.max(1, var6) / Math.min(var7, Math.min(var8, var9)));

      for (int var12 = 0; var12 < var8; var12++) {
         for (int var13 = 0; var13 < var9; var13++) {
            for (int var14 = 0; var14 < var7; var14++) {
               double var15 = 2.0 * (var14 + 0.5) / var7 - 1.0;
               double var17 = 2.0 * (var13 + 0.5) / var9 - 1.0;
               double var19 = 2.0 * (var12 + 0.5) / var8 - 1.0;
               double var21 = Math.hypot(var15, var17);
               double var23 = Math.sqrt(var15 * var15 + var19 * var19 + var17 * var17);
               double var25 = var1 == 4 ? 0.55 : (var1 == 2 ? 0.86 : 0.93);
               if (var1 == 1) {
                  var25 -= 0.18 * Math.max(0.0, Math.sin(var15 * 14.0 + var19 * 11.0 + var4) * Math.cos(var17 * 13.0 - var19 * 7.0));
               }

               if (var1 == 2) {
                  var25 += 0.15 * noise(var15, var17 + var19, var4);
               }

               if (var1 != 5 || !(Math.abs(var15 - var19 * 0.35) < 0.09)) {
                  boolean var27 = var23 <= var25 && (!var5 || var23 >= var25 - var10);
                  if (var1 == 3) {
                     double var28 = Math.sqrt(Math.pow(var15 + 0.4, 2.0) + var19 * var19 + var17 * var17);
                     var27 = var28 <= 0.53 && (!var5 || var28 >= 0.53 - var10)
                        || var15 > -0.1 && Math.abs(var19) < 0.26 - 0.16 * var15 && Math.abs(var17) < 0.22 - 0.13 * var15;
                  }

                  if (var27) {
                     put(var0, var14, var12, var13, noise(var15, var17 + var19, var4) > 0.16 ? var3 : var2);
                  }

                  if (var1 == 4 && var21 > 0.68 && var21 < 0.96 && Math.abs(var19 - 0.24 * var15) < Math.max(0.07, 1.0 / var8)) {
                     put(var0, var14, var12, var13, var3);
                  }
               }
            }
         }
      }
   }

   private static void dungeon(StudioDocument var0, int var1, BlockEntry var2, BlockEntry var3, int var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      int var8 = var5 / 2;
      int var9 = var7 / 2;
      BlockEntry var10 = b("glowstone");
      Random var11 = new Random(var4 + var1 * 547L);
      box(var0, 0, 0, 0, var5 - 1, 0, var7 - 1, var3);
      if (var6 > 1) {
         box(var0, 0, var6 - 1, 0, var5 - 1, var6 - 1, var7 - 1, var3);
      }

      for (int var12 = 0; var12 < var5; var12++) {
         for (int var13 = 0; var13 < var7; var13++) {
            boolean var14 = var12 == 0 || var13 == 0 || var12 == var5 - 1 || var13 == var7 - 1;
            boolean var15;
            switch (var1) {
               case 0:
                  var15 = var12 % 7 == 0 && Math.abs(var13 - var9) > 1 && var13 % 5 != 2;
                  break;
               case 1:
                  var15 = var12 % 5 == 1 && var13 % 6 == 2;
                  break;
               case 2:
                  var15 = Math.abs(var12 - var8) == Math.max(1, var5 / 4) && Math.abs(var13 - var9) > 1
                     || Math.abs(var13 - var9) == Math.max(1, var7 / 4) && Math.abs(var12 - var8) > 1;
                  break;
               case 3:
                  var15 = (var12 % 7 == 0 || var13 % 7 == 0) && Math.abs(var12 - var8) > 1 && Math.abs(var13 - var9) > 1 && (var12 + var13) % 5 != 2;
                  break;
               case 4:
                  var15 = var12 % 5 == 0 && var13 % 5 == 0;
                  break;
               default:
                  var15 = Math.sin(var12 * 0.8 + var4) * Math.cos(var13 * 0.56) > 0.5 && Math.abs(var12 - var8) > 1 && Math.abs(var13 - var9) > 1;
            }

            if (!var14 && !var15) {
               if (var1 == 1 && Math.abs(var12 - var8) > 1 && Math.abs(var13 - var9) > 1) {
                  put(var0, var12, 0, var13, b("stained_glass:11"));
               } else if (var1 == 4 && Math.abs(var12 - var8) > 2 && Math.abs(var13 - var9) > 2 && var11.nextInt(6) == 0) {
                  put(var0, var12, 0, var13, b("stained_hardened_clay:14"));
               }
            } else {
               box(var0, var12, 1, var13, var12, var6 - 2, var13, var2);
            }

            if (!var14 && (var12 % 6 == 3 && var13 % 6 == 3 || var12 == var8 && var13 % 6 == 0)) {
               put(var0, var12, var6 - 1, var13, var10);
            }
         }
      }

      box(var0, var8, 1, 0, var8, Math.min(3, var6 - 2), 0, BlockEntry.AIR);
      box(var0, var8, 1, var7 - 1, var8, Math.min(3, var6 - 2), var7 - 1, BlockEntry.AIR);
   }
}
