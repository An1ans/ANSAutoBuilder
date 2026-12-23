package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

final class ShapeLibrary {
   private ShapeLibrary() {
   }

   static StudioDocument build(AdvancedGenerators.Params var0, int var1, int var2, int var3, BlockEntry var4, BlockEntry var5) {
      int var6 = Math.floorMod(var0.variant, var0.type.variants.length);
      StudioDocument var7 = new StudioDocument(var0.type.name() + "_" + (var6 + 1) + "_" + var1 + "x" + var2 + "x" + var3, var1, var2, var3);
      boolean[] var8 = new boolean[var1 * var2 * var3];

      for (int var9 = 0; var9 < var2; var9++) {
         for (int var10 = 0; var10 < var3; var10++) {
            for (int var11 = 0; var11 < var1; var11++) {
               double var12 = (2 * var11 + 1.0) / var1 - 1.0;
               double var14 = (var9 + 0.5) / var2;
               double var16 = (2 * var10 + 1.0) / var3 - 1.0;
               var8[(var9 * var3 + var10) * var1 + var11] = inside(var0.type, var6, var12, var14, var16);
            }
         }
      }

      int var18 = Math.max(1, Math.min(6, var0.thickness));
      int var19 = 3 + Math.floorMod(var0.seed, 5);

      for (int var20 = 0; var20 < var2; var20++) {
         for (int var21 = 0; var21 < var3; var21++) {
            for (int var13 = 0; var13 < var1; var13++) {
               int var22 = (var20 * var3 + var21) * var1 + var13;
               if (var8[var22]) {
                  boolean var15 = var13 < var18 || var21 < var18 || var20 < var18 || var13 >= var1 - var18 || var21 >= var3 - var18 || var20 >= var2 - var18;

                  for (int var23 = 1; var23 <= var18 && !var15; var23++) {
                     var15 = !var8[var22 - var23]
                        || !var8[var22 + var23]
                        || !var8[var22 - var23 * var1]
                        || !var8[var22 + var23 * var1]
                        || !var8[var22 - var23 * var1 * var3]
                        || !var8[var22 + var23 * var1 * var3];
                  }

                  if (!var0.hollow || var15) {
                     var7.setBlockRaw(var13, var20, var21, (var20 + 1) % var19 == 0 ? var5 : var4);
                  }
               }
            }
         }
      }

      return var7;
   }

   private static double poly(double var0, double var2, int var4, double var5) {
      double var7 = (Math.PI * 2) / var4;
      double var9 = Math.atan2(var2, var0) + var5;
      return Math.hypot(var0, var2) * Math.cos(var9 - var7 * Math.rint(var9 / var7)) / Math.cos(Math.PI / var4);
   }

   private static boolean inside(AdvancedGenerators.GenType var0, int var1, double var2, double var4, double var6) {
      double var8 = Math.abs(var2);
      double var10 = Math.abs(var6);
      double var12 = Math.hypot(var2, var6);
      double var14 = Math.atan2(var6, var2);
      double var16 = 2.0 * var4 - 1.0;
      int var18 = var1 + 3;
      switch (var0) {
         case PRISM:
            return poly(var2, var6, var18, 0.0) <= 1.0;
         case PYRAMID:
            return poly(var2, var6, var18, 0.0) <= 1.0 - var4 * 0.91;
         case TWIST:
            return poly(var2, var6, var18, var4 * Math.PI * 0.65) <= 0.87;
         case STAR:
            return var12 < 0.69 + 0.3 * Math.cos(var18 * var14);
         case TORUS:
            double var46 = 0.63 + 0.1 * Math.cos((var1 + 1) * var14);
            return Math.pow((var12 - var46) / 0.265, 2.0) + var16 * var16 < 1.0;
         case ARCH:
            double var45 = var1 == 0
               ? Math.sqrt(Math.max(0.0, 1.0 - var2 * var2))
               : (
                  var1 == 1
                     ? 1.0 - var8
                     : (
                        var1 == 2
                           ? 1.0 - var2 * var2
                           : (
                              var1 == 3
                                 ? 1.0 - Math.pow(var8, 4.0)
                                 : (
                                    var1 == 4
                                       ? 1.0 - Math.sqrt(var8)
                                       : (
                                          var1 == 5
                                             ? Math.abs(Math.sin(Math.PI * var2))
                                             : (
                                                var1 == 6
                                                   ? 1.0 - Math.abs(Math.sin(Math.PI * var2))
                                                   : Math.sqrt(Math.max(0.0, 1.0 - Math.pow(2.0 * var8 - 1.0, 2.0)))
                                             )
                                       )
                                 )
                           )
                     )
               );
            double var50 = 0.3 + 0.7 * var45;
            return var4 <= var50 && (var4 >= var50 - 0.19 || var8 >= 0.83);
         case HELIX:
            double var44 = var14 + (Math.PI * 2) * var4 * (1 + var1 % 4);
            return var12 < 0.14 || var12 <= 1.0 && var12 > 0.22 && (var1 < 4 ? Math.cos(var44) : Math.abs(Math.cos(var44))) > 0.46;
         case VESSEL:
            double var43 = var1 == 0
               ? 0.95 - 0.61 * var4
               : (
                  var1 == 1
                     ? 0.34 + 0.62 * var4
                     : (
                        var1 == 2
                           ? 0.4 + 0.55 * var16 * var16
                           : (
                              var1 == 3
                                 ? 0.96 - 0.65 * var16 * var16
                                 : (
                                    var1 == 4
                                       ? 0.66 + 0.26 * Math.cos((Math.PI * 4) * var4)
                                       : (
                                          var1 == 5
                                             ? 0.48 + 0.44 * Math.abs(var16)
                                             : (var1 == 6 ? 0.35 + 0.6 * Math.sqrt(var4) : 0.88 - 0.48 * Math.sqrt(var4))
                                       )
                                 )
                           )
                     )
               );
            return var12 <= var43;
         case GEAR:
            return var12 >= 0.23 && var12 < 0.76 + 0.23 * (Math.cos(var14 * (6 + var1 * 2)) > 0.0 ? 1 : 0);
         case WAVE:
            double var42 = 0.53 + 0.34 * Math.sin((var1 % 4 + 1) * Math.PI * (var1 < 4 ? var2 : var12));
            return Math.abs(var4 - var42) < 0.115;
         case CRYSTAL:
            return poly(var2, var6, var18, Math.PI / var18) <= 0.98 * (1.0 - Math.abs(var16)) + 0.07;
         case TRUSS:
            double var41 = (var2 + 1.0) * (var1 + 2) / 2.0;
            double var49 = Math.abs(2.0 * (var41 - Math.floor(var41)) - 1.0);
            return var10 > 0.78 && (Math.abs(var4 - var49) < 0.12 || var4 < 0.1 || var4 > 0.9) || var4 < 0.09;
         case VAULT:
            double var40 = var1 == 0
               ? 1.0 - Math.min(var8, var10)
               : (
                  var1 == 1
                     ? 1.0 - Math.max(var8, var10)
                     : (
                        var1 == 2
                           ? Math.sqrt(Math.max(0.0, 1.0 - Math.min(var2 * var2, var6 * var6)))
                           : (
                              var1 == 3
                                 ? Math.sqrt(Math.max(0.0, 1.0 - Math.max(var2 * var2, var6 * var6)))
                                 : (
                                    var1 == 4
                                       ? 1.0 - Math.abs(var8 - var10)
                                       : (
                                          var1 == 5
                                             ? 1.0 - var8 * var10
                                             : (var1 == 6 ? 0.5 + 0.44 * Math.cos((Math.PI * 2) * var12) : 0.5 + 0.45 * (var2 * var2 - var6 * var6))
                                       )
                                 )
                           )
                     )
               );
            return Math.abs(var4 - var40) < 0.125;
         case LATTICE:
            double var39 = (var1 % 4 + 1) * Math.PI;
            double var48 = Math.sin(var2 * var39) * Math.cos(var16 * var39)
               + Math.sin(var16 * var39) * Math.cos(var6 * var39)
               + Math.sin(var6 * var39) * Math.cos(var2 * var39);
            return var1 < 4 ? Math.abs(var48) < 0.39 : var48 > 0.18;
         case SUPERELLIPSOID:
            double var38 = new double[]{1.3, 3.5, 5.5, 7.0, 1.1, 4.5}[var1];
            double var47 = var1 == 3 ? 8.0 : (var1 == 4 ? 2.5 : var38);
            double var51 = var1 == 5 ? var4 : Math.abs(var16);
            return Math.pow(var8, var38) + Math.pow(var10, var38) + Math.pow(var51, var47) <= 1.0;
         case POLYHEDRON:
            if (var1 == 0) {
               return var2 + var6 + var16 <= 1.0 && var2 - var6 - var16 <= 1.0 && -var2 + var6 - var16 <= 1.0 && -var2 - var6 + var16 <= 1.0;
            } else if (var1 == 1) {
               return var8 + var10 + Math.abs(var16) <= 1.0;
            } else if (var1 == 2) {
               return var8 + var10 + Math.abs(var16) <= 1.8 && Math.max(var8, Math.max(var10, Math.abs(var16))) <= 0.84;
            } else {
               double var19 = (1.0 + Math.sqrt(5.0)) / 2.0;
               if (var1 == 3) {
                  return var8 + var10 + Math.abs(var16) <= 1.7
                     && Math.max(var19 * var8 + var10, Math.max(var19 * var10 + Math.abs(var16), var19 * Math.abs(var16) + var8)) <= 1.75;
               } else {
                  if (var1 == 4) {
                     return Math.max(var8 + var10, Math.max(var10 + Math.abs(var16), Math.abs(var16) + var8)) <= 1.3;
                  }

                  return var8 + var10 + Math.abs(var16) <= 2.2 && Math.max(var8, Math.max(var10, Math.abs(var16))) <= 0.88;
               }
            }
         case CURVATURE:
            if (var1 == 0) {
               return Math.abs(var4 - (0.1 + 0.8 * var12 * var12)) < 0.1;
            } else if (var1 == 1) {
               return Math.abs(var4 - (0.5 + 0.36 * (var2 * var2 - var6 * var6))) < 0.1;
            } else if (var1 == 2) {
               return Math.abs(var12 - 0.24 * Math.cosh(1.6 * var16)) < 0.1;
            } else {
               if (var1 != 3) {
                  if (var1 == 4) {
                     return Math.abs(var12 - Math.sqrt(0.12 + 0.65 * var16 * var16)) < 0.1;
                  }

                  return Math.abs(var4 - (0.16 + 0.62 * (var2 * var2 + 0.4 * var6 * var6))) < 0.1;
               }

               return Math.abs(Math.sin(var14 - (Math.PI * 2) * var4)) < 0.21 && var12 <= 0.95;
            }
         case GEODESIC:
            double var21 = var1 >= 3 ? var16 : var4;
            double var23 = Math.sqrt(var2 * var2 + var21 * var21 + var6 * var6);
            if (!(var23 < 0.72) && !(var23 > 1.05)) {
               double var25 = Math.asin(Math.max(-1.0, Math.min(1.0, var21 / var23)));
               int var27 = 4 + var1 % 3 * 4;
               double var28 = var25 * var27 / Math.PI;
               double var30 = var14 * var27 / (Math.PI * 2);
               double var32 = Math.abs(var28 - Math.rint(var28));
               double var34 = Math.abs(var30 - Math.rint(var30));
               double var36 = Math.abs(var28 + var30 - Math.rint(var28 + var30));
               return var32 < 0.17 || var34 < 0.15 || var36 < 0.12;
            }

            return false;
         default:
            throw new IllegalArgumentException(var0.name());
      }
   }
}
