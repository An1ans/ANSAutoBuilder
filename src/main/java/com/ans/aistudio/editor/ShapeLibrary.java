package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

final class ShapeLibrary {
   private ShapeLibrary() {
   }

   static StudioDocument build(AdvancedGenerators.Params params, int index, int index2, int index3, BlockEntry blockEntry, BlockEntry blockEntry2) {
      int floorMod2 = Math.floorMod(params.variant, params.type.variants.length);
      StudioDocument studioDocument = new StudioDocument(params.type.name() + "_" + (floorMod2 + 1) + "_" + index + "x" + index2 + "x" + index3, index, index2, index3);
      boolean[] booleanArray = new boolean[index * index2 * index3];

      for (int index4 = 0; index4 < index2; index4++) {
         for (int index5 = 0; index5 < index3; index5++) {
            for (int index6 = 0; index6 < index; index6++) {
               double amount = (2 * index6 + 1.0) / index - 1.0;
               double amount2 = (index4 + 0.5) / index2;
               double amount3 = (2 * index5 + 1.0) / index3 - 1.0;
               booleanArray[(index4 * index3 + index5) * index + index6] = inside(params.type, floorMod2, amount, amount2, amount3);
            }
         }
      }

      int max2 = Math.max(1, Math.min(6, params.thickness));
      int index8 = 3 + Math.floorMod(params.seed, 5);

      for (int index9 = 0; index9 < index2; index9++) {
         for (int index10 = 0; index10 < index3; index10++) {
            for (int index7 = 0; index7 < index; index7++) {
               int index11 = (index9 * index3 + index10) * index + index7;
               if (booleanArray[index11]) {
                  boolean flag = index7 < max2 || index10 < max2 || index9 < max2 || index7 >= index - max2 || index10 >= index3 - max2 || index9 >= index2 - max2;

                  for (int index12 = 1; index12 <= max2 && !flag; index12++) {
                     flag = !booleanArray[index11 - index12]
                        || !booleanArray[index11 + index12]
                        || !booleanArray[index11 - index12 * index]
                        || !booleanArray[index11 + index12 * index]
                        || !booleanArray[index11 - index12 * index * index3]
                        || !booleanArray[index11 + index12 * index * index3];
                  }

                  if (!params.hollow || flag) {
                     studioDocument.setBlockRaw(index7, index9, index10, (index9 + 1) % index8 == 0 ? blockEntry2 : blockEntry);
                  }
               }
            }
         }
      }

      return studioDocument;
   }

   private static double poly(double amount, double amount2, int index, double amount3) {
      double amount4 = (Math.PI * 2) / index;
      double amount5 = Math.atan2(amount2, amount) + amount3;
      return Math.hypot(amount, amount2) * Math.cos(amount5 - amount4 * Math.rint(amount5 / amount4)) / Math.cos(Math.PI / index);
   }

   private static boolean inside(AdvancedGenerators.GenType genType, int index, double amount, double amount2, double amount3) {
      double abs2 = Math.abs(amount);
      double abs3 = Math.abs(amount3);
      double hypot2 = Math.hypot(amount, amount3);
      double atan22 = Math.atan2(amount3, amount);
      double amount4 = 2.0 * amount2 - 1.0;
      int index2 = index + 3;
      switch (genType) {
         case PRISM:
            return poly(amount, amount3, index2, 0.0) <= 1.0;
         case PYRAMID:
            return poly(amount, amount3, index2, 0.0) <= 1.0 - amount2 * 0.91;
         case TWIST:
            return poly(amount, amount3, index2, amount2 * Math.PI * 0.65) <= 0.87;
         case STAR:
            return hypot2 < 0.69 + 0.3 * Math.cos(index2 * atan22);
         case TORUS:
            double amount17 = 0.63 + 0.1 * Math.cos((index + 1) * atan22);
            return Math.pow((hypot2 - amount17) / 0.265, 2.0) + amount4 * amount4 < 1.0;
         case ARCH:
            double amount16 = index == 0
               ? Math.sqrt(Math.max(0.0, 1.0 - amount * amount))
               : (
                  index == 1
                     ? 1.0 - abs2
                     : (
                        index == 2
                           ? 1.0 - amount * amount
                           : (
                              index == 3
                                 ? 1.0 - Math.pow(abs2, 4.0)
                                 : (
                                    index == 4
                                       ? 1.0 - Math.sqrt(abs2)
                                       : (
                                          index == 5
                                             ? Math.abs(Math.sin(Math.PI * amount))
                                             : (
                                                index == 6
                                                   ? 1.0 - Math.abs(Math.sin(Math.PI * amount))
                                                   : Math.sqrt(Math.max(0.0, 1.0 - Math.pow(2.0 * abs2 - 1.0, 2.0)))
                                             )
                                       )
                                 )
                           )
                     )
               );
            double amount20 = 0.3 + 0.7 * amount16;
            return amount2 <= amount20 && (amount2 >= amount20 - 0.19 || abs2 >= 0.83);
         case HELIX:
            double amount15 = atan22 + (Math.PI * 2) * amount2 * (1 + index % 4);
            return hypot2 < 0.14 || hypot2 <= 1.0 && hypot2 > 0.22 && (index < 4 ? Math.cos(amount15) : Math.abs(Math.cos(amount15))) > 0.46;
         case VESSEL:
            double amount14 = index == 0
               ? 0.95 - 0.61 * amount2
               : (
                  index == 1
                     ? 0.34 + 0.62 * amount2
                     : (
                        index == 2
                           ? 0.4 + 0.55 * amount4 * amount4
                           : (
                              index == 3
                                 ? 0.96 - 0.65 * amount4 * amount4
                                 : (
                                    index == 4
                                       ? 0.66 + 0.26 * Math.cos((Math.PI * 4) * amount2)
                                       : (
                                          index == 5
                                             ? 0.48 + 0.44 * Math.abs(amount4)
                                             : (index == 6 ? 0.35 + 0.6 * Math.sqrt(amount2) : 0.88 - 0.48 * Math.sqrt(amount2))
                                       )
                                 )
                           )
                     )
               );
            return hypot2 <= amount14;
         case GEAR:
            return hypot2 >= 0.23 && hypot2 < 0.76 + 0.23 * (Math.cos(atan22 * (6 + index * 2)) > 0.0 ? 1 : 0);
         case WAVE:
            double amount13 = 0.53 + 0.34 * Math.sin((index % 4 + 1) * Math.PI * (index < 4 ? amount : hypot2));
            return Math.abs(amount2 - amount13) < 0.115;
         case CRYSTAL:
            return poly(amount, amount3, index2, Math.PI / index2) <= 0.98 * (1.0 - Math.abs(amount4)) + 0.07;
         case TRUSS:
            double amount12 = (amount + 1.0) * (index + 2) / 2.0;
            double abs7 = Math.abs(2.0 * (amount12 - Math.floor(amount12)) - 1.0);
            return abs3 > 0.78 && (Math.abs(amount2 - abs7) < 0.12 || amount2 < 0.1 || amount2 > 0.9) || amount2 < 0.09;
         case VAULT:
            double amount11 = index == 0
               ? 1.0 - Math.min(abs2, abs3)
               : (
                  index == 1
                     ? 1.0 - Math.max(abs2, abs3)
                     : (
                        index == 2
                           ? Math.sqrt(Math.max(0.0, 1.0 - Math.min(amount * amount, amount3 * amount3)))
                           : (
                              index == 3
                                 ? Math.sqrt(Math.max(0.0, 1.0 - Math.max(amount * amount, amount3 * amount3)))
                                 : (
                                    index == 4
                                       ? 1.0 - Math.abs(abs2 - abs3)
                                       : (
                                          index == 5
                                             ? 1.0 - abs2 * abs3
                                             : (index == 6 ? 0.5 + 0.44 * Math.cos((Math.PI * 2) * hypot2) : 0.5 + 0.45 * (amount * amount - amount3 * amount3))
                                       )
                                 )
                           )
                     )
               );
            return Math.abs(amount2 - amount11) < 0.125;
         case LATTICE:
            double amount10 = (index % 4 + 1) * Math.PI;
            double amount19 = Math.sin(amount * amount10) * Math.cos(amount4 * amount10)
               + Math.sin(amount4 * amount10) * Math.cos(amount3 * amount10)
               + Math.sin(amount3 * amount10) * Math.cos(amount * amount10);
            return index < 4 ? Math.abs(amount19) < 0.39 : amount19 > 0.18;
         case SUPERELLIPSOID:
            double amount9 = new double[]{1.3, 3.5, 5.5, 7.0, 1.1, 4.5}[index];
            double amount18 = index == 3 ? 8.0 : (index == 4 ? 2.5 : amount9);
            double amount21 = index == 5 ? amount2 : Math.abs(amount4);
            return Math.pow(abs2, amount9) + Math.pow(abs3, amount9) + Math.pow(amount21, amount18) <= 1.0;
         case POLYHEDRON:
            if (index == 0) {
               return amount + amount3 + amount4 <= 1.0 && amount - amount3 - amount4 <= 1.0 && -amount + amount3 - amount4 <= 1.0 && -amount - amount3 + amount4 <= 1.0;
            } else if (index == 1) {
               return abs2 + abs3 + Math.abs(amount4) <= 1.0;
            } else if (index == 2) {
               return abs2 + abs3 + Math.abs(amount4) <= 1.8 && Math.max(abs2, Math.max(abs3, Math.abs(amount4))) <= 0.84;
            } else {
               double amount5 = (1.0 + Math.sqrt(5.0)) / 2.0;
               if (index == 3) {
                  return abs2 + abs3 + Math.abs(amount4) <= 1.7
                     && Math.max(amount5 * abs2 + abs3, Math.max(amount5 * abs3 + Math.abs(amount4), amount5 * Math.abs(amount4) + abs2)) <= 1.75;
               } else {
                  if (index == 4) {
                     return Math.max(abs2 + abs3, Math.max(abs3 + Math.abs(amount4), Math.abs(amount4) + abs2)) <= 1.3;
                  }

                  return abs2 + abs3 + Math.abs(amount4) <= 2.2 && Math.max(abs2, Math.max(abs3, Math.abs(amount4))) <= 0.88;
               }
            }
         case CURVATURE:
            if (index == 0) {
               return Math.abs(amount2 - (0.1 + 0.8 * hypot2 * hypot2)) < 0.1;
            } else if (index == 1) {
               return Math.abs(amount2 - (0.5 + 0.36 * (amount * amount - amount3 * amount3))) < 0.1;
            } else if (index == 2) {
               return Math.abs(hypot2 - 0.24 * Math.cosh(1.6 * amount4)) < 0.1;
            } else {
               if (index != 3) {
                  if (index == 4) {
                     return Math.abs(hypot2 - Math.sqrt(0.12 + 0.65 * amount4 * amount4)) < 0.1;
                  }

                  return Math.abs(amount2 - (0.16 + 0.62 * (amount * amount + 0.4 * amount3 * amount3))) < 0.1;
               }

               return Math.abs(Math.sin(atan22 - (Math.PI * 2) * amount2)) < 0.21 && hypot2 <= 0.95;
            }
         case GEODESIC:
            double amount6 = index >= 3 ? amount4 : amount2;
            double sqrt2 = Math.sqrt(amount * amount + amount6 * amount6 + amount3 * amount3);
            if (!(sqrt2 < 0.72) && !(sqrt2 > 1.05)) {
               double asin2 = Math.asin(Math.max(-1.0, Math.min(1.0, amount6 / sqrt2)));
               int index3 = 4 + index % 3 * 4;
               double amount7 = asin2 * index3 / Math.PI;
               double amount8 = atan22 * index3 / (Math.PI * 2);
               double abs4 = Math.abs(amount7 - Math.rint(amount7));
               double abs5 = Math.abs(amount8 - Math.rint(amount8));
               double abs6 = Math.abs(amount7 + amount8 - Math.rint(amount7 + amount8));
               return abs4 < 0.17 || abs5 < 0.15 || abs6 < 0.12;
            }

            return false;
         default:
            throw new IllegalArgumentException(genType.name());
      }
   }
}
