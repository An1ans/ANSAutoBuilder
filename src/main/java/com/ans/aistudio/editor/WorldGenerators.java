package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Random;

final class WorldGenerators {
   private WorldGenerators() {
   }

   private static BlockEntry b(String text) {
      return BlockEntry.parse("minecraft:" + text);
   }

   private static void put(StudioDocument studioDocument, int index, int index2, int index3, BlockEntry blockEntry) {
      if (index >= 0 && index < studioDocument.getWidth() && index2 >= 0 && index2 < studioDocument.getHeight() && index3 >= 0 && index3 < studioDocument.getLength()) {
         studioDocument.setBlockRaw(index, index2, index3, blockEntry);
      }
   }

   private static void box(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6, BlockEntry blockEntry) {
      for (int max2 = Math.max(0, index2); max2 <= Math.min(index5, studioDocument.getHeight() - 1); max2++) {
         for (int max3 = Math.max(0, index3); max3 <= Math.min(index6, studioDocument.getLength() - 1); max3++) {
            for (int max4 = Math.max(0, index); max4 <= Math.min(index4, studioDocument.getWidth() - 1); max4++) {
               put(studioDocument, max4, max2, max3, blockEntry);
            }
         }
      }
   }

   static StudioDocument build(AdvancedGenerators.Params params, int index, int index2, int index3, BlockEntry blockEntry, BlockEntry blockEntry2) {
      int floorMod2 = Math.floorMod(params.variant, params.type.variants.length);
      StudioDocument studioDocument = new StudioDocument(params.type.name() + "_" + (floorMod2 + 1) + "_" + index + "x" + index2 + "x" + index3, index, index2, index3);
      Random random = new Random(params.seed * 71237L);
      switch (params.type) {
         case ROAD:
            road(studioDocument, floorMod2, blockEntry, blockEntry2, params.thickness);
            break;
         case TUNNEL:
            tunnel(studioDocument, floorMod2, blockEntry, blockEntry2, params.thickness, params.hollow);
            break;
         case DISTRICT:
            district(studioDocument, floorMod2, blockEntry, blockEntry2, random);
            break;
         case MAZE:
            maze(studioDocument, floorMod2, blockEntry, blockEntry2, params.seed);
            break;
         case LANDSCAPE:
            landscape(studioDocument, floorMod2, blockEntry, blockEntry2, params.seed);
            break;
         case CELESTIAL:
            celestial(studioDocument, floorMod2, blockEntry, blockEntry2, params.seed, params.hollow, params.thickness);
            break;
         case DUNGEON:
            dungeon(studioDocument, floorMod2, blockEntry, blockEntry2, params.seed);
            break;
         default:
            throw new IllegalArgumentException(params.type.name());
      }

      return studioDocument;
   }

   private static void road(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2) {
      int width = studioDocument.getWidth();
      int length2 = studioDocument.getLength();
      int height = studioDocument.getHeight();
      int index3 = width / 2;
      int index4 = length2 / 2;
      int max2 = Math.max(1, Math.min(Math.min(width, length2) / 5, Math.max(2, index2 + 2)));
      int max3 = Math.max(max2 + 1, Math.min(width, length2) / 3);
      int index5 = index == 5 ? Math.max(0, height - 2) : 0;
      BlockEntry blockEntry3 = b("wool");
      BlockEntry blockEntry4 = b("glowstone");

      for (int index6 = 0; index6 < length2; index6++) {
         for (int index7 = 0; index7 < width; index7++) {
            double abs2 = Math.abs(index7 - index3);
            switch (index) {
               case 1:
                  abs2 = Math.min(abs2, (double)Math.abs(index6 - index4));
                  break;
               case 2:
                  abs2 = Math.min(
                     Math.abs(Math.hypot(index7 - index3, index6 - index4) - max3),
                     Math.abs(index6 - index4) < max2 + max3 && Math.abs(index7 - index3) < max2 + max3 ? 100.0 : Math.min(abs2, (double)Math.abs(index6 - index4))
                  );
                  break;
               case 3:
                  abs2 = Math.min(index6 <= index4 ? abs2 : 100.0, (double)Math.abs(index6 - index4));
                  break;
               case 4:
                  abs2 = Math.abs(index7 - index3 - Math.sin(index6 * Math.PI * 2.0 / Math.max(1, length2 - 1)) * Math.max(0, width / 2 - max2 - 1));
            }

            if (abs2 <= max2) {
               put(studioDocument, index7, index5, index6, abs2 < 0.6 && index6 % 5 < 3 && Math.abs(index7 - index3) < max2 - 1 ? blockEntry3 : blockEntry);
               if (index == 5 && index6 % 8 == 0 && abs2 <= max2 - 1) {
                  box(studioDocument, index7, 0, index6, index7, index5 - 1, index6, blockEntry2);
               }
            } else if (abs2 <= max2 + 1) {
               put(studioDocument, index7, index5, index6, blockEntry2);
               if ((index6 % 8 == 0 || index7 % 8 == 0) && height > index5 + 2) {
                  put(studioDocument, index7, index5 + 1, index6, blockEntry2);
                  put(studioDocument, index7, index5 + 2, index6, blockEntry4);
               }
            }
         }
      }
   }

   private static void tunnel(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2, boolean flag) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      int max2 = Math.max(1, index2);

      for (int index3 = 0; index3 < length2; index3++) {
         int index4 = index == 5 ? (int)(index3 * (height / 4.0) / Math.max(1, length2 - 1)) : 0;

         for (int index5 = 0; index5 < width; index5++) {
            for (int index6 = index4; index6 < height; index6++) {
               double abs2 = Math.abs(2.0 * (index5 + 0.5) / width - 1.0);
               double amount = (index6 - index4 + 0.5) / (height - index4);
               double amount2 = 2.0 * amount - 1.0;
               double amount3;
               if (index == 3) {
                  abs2 = Math.abs(4.0 * (index5 + 0.5) / width - (index5 < width / 2 ? 1 : 3));
                  amount3 = Math.hypot(abs2, amount2);
               } else if (index == 0) {
                  amount3 = Math.hypot(abs2, amount2);
               } else if (index == 2) {
                  amount3 = amount < 0.52 ? abs2 : Math.hypot(abs2, 2.0 * (amount - 0.52));
               } else {
                  amount3 = Math.max(abs2, Math.abs(amount2));
               }

               if (!(amount3 > 1.05)) {
                  boolean flag2 = amount3 >= 1.0 - 2.0 * max2 / Math.min(width, height) || index6 == index4;
                  if (!flag2 && flag) {
                     if (index == 4 && index6 == index4 + Math.min(3, Math.max(1, height / 4)) && (index5 == width / 4 || index5 == 3 * width / 4)) {
                        put(studioDocument, index5, index6, index3, blockEntry2);
                     }
                  } else {
                     put(studioDocument, index5, index6, index3, index6 != index4 && index3 % 8 != 0 ? blockEntry : blockEntry2);
                  }
               }
            }
         }

         if (index3 % 7 == 0) {
            put(studioDocument, width / 2, height - 1, index3, b("glowstone"));
         }
      }
   }

   private static void district(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, Random random) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      int max2 = Math.max(5, index == 3 ? 8 : 12);
      BlockEntry blockEntry3 = b("glass");
      BlockEntry blockEntry4 = b("grass");
      BlockEntry blockEntry5 = b("glowstone");
      box(studioDocument, 0, 0, 0, width - 1, 0, length2 - 1, blockEntry2);

      for (int index2 = 0; index2 < width; index2++) {
         for (int index3 = 0; index3 < length2; index3++) {
            if (index2 % max2 < 2 || index3 % max2 < 2) {
               put(studioDocument, index2, 0, index3, blockEntry);
               if (index2 % max2 == 0 && index3 % 7 == 0 || index3 % max2 == 0 && index2 % 7 == 0) {
                  put(studioDocument, index2, 1, index3, blockEntry5);
               }
            }
         }
      }

      for (int index8 = 3; index8 < width - 2; index8 += max2) {
         for (int index9 = 3; index9 < length2 - 2; index9 += max2) {
            int min2 = Math.min(width - 1, index8 + max2 - 5);
            int min3 = Math.min(length2 - 1, index9 + max2 - 5);
            int index4 = index == 3
               ? Math.max(2, height / 2 + random.nextInt(Math.max(1, height / 2)))
               : (index == 1 ? Math.max(2, height / 3) : (index == 2 ? Math.max(2, height * 2 / 3) : Math.max(2, height / 3 + random.nextInt(Math.max(1, height / 2)))));
            if (index == 4 && random.nextBoolean()) {
               box(studioDocument, index8, 0, index9, min2, 0, min3, blockEntry4);
               box(studioDocument, index8, 1, index9, index8, height / 4, index9, b("log"));
            } else {
               for (int index5 = 1; index5 < index4; index5++) {
                  for (int index6 = index8; index6 <= min2; index6++) {
                     for (int index7 = index9; index7 <= min3; index7++) {
                        boolean flag = index6 == index8 || index6 == min2 || index7 == index9 || index7 == min3;
                        if (flag || index5 % 5 == 0 || index5 == index4 - 1) {
                           put(studioDocument, index6, index5, index7, flag && index5 % 5 >= 2 && index6 % 3 != 0 && index7 % 3 != 0 ? blockEntry3 : (flag ? blockEntry : blockEntry2));
                        }
                     }
                  }
               }

               if (index == 1) {
                  for (int index10 = index8; index10 <= min2; index10++) {
                     box(studioDocument, index10, index4, index9, index10, index4 + Math.min(index10 - index8, min2 - index10), min3, blockEntry2);
                  }
               }

               if (index == 5) {
                  box(studioDocument, index8, 2, index9 - 1, min2, 2, index9 - 1, blockEntry2);
               }

               box(studioDocument, (index8 + min2) / 2, 1, index9, (index8 + min2) / 2, 2, index9, BlockEntry.AIR);
            }
         }
      }
   }

   private static void maze(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      int index3 = (width - 1) / 2;
      int index4 = (length2 - 1) / 2;
      boolean[][] booleanArray = new boolean[width][length2];
      boolean[][] booleanArray2 = new boolean[index3][index4];
      int[] intArray = new int[index3 * index4];
      Random random = new Random(index2 + index * 1087L);
      int index5 = 0;
      intArray[0] = 0;
      booleanArray2[0][0] = true;
      booleanArray[1][1] = true;
      int[] intArray2 = new int[]{1, -1, 0, 0};
      int[] intArray3 = new int[]{0, 0, 1, -1};
      int[] intArray4 = new int[4];

      while (index5 >= 0) {
         int index6 = intArray[index5] % index3;
         int index7 = intArray[index5] / index3;
         int index8 = 0;

         for (int index9 = 0; index9 < 4; index9++) {
            int index10 = index6 + intArray2[index9];
            int index11 = index7 + intArray3[index9];
            if (index10 >= 0 && index11 >= 0 && index10 < index3 && index11 < index4 && !booleanArray2[index10][index11]) {
               intArray4[index8++] = index9;
            }
         }

         if (index8 == 0) {
            index5--;
         } else {
            int index14 = intArray4[random.nextInt(index8)];
            int index16 = index6 + intArray2[index14];
            int index18 = index7 + intArray3[index14];
            booleanArray2[index16][index18] = true;
            booleanArray[index6 * 2 + 1 + intArray2[index14]][index7 * 2 + 1 + intArray3[index14]] = true;
            booleanArray[index16 * 2 + 1][index18 * 2 + 1] = true;
            intArray[++index5] = index18 * index3 + index16;
         }
      }

      booleanArray[0][1] = true;

      for (int index12 = 2 * index3 - 1; index12 < width; index12++) {
         booleanArray[index12][2 * index4 - 1] = true;
      }

      BlockEntry blockEntry3 = b("leaves:0");
      BlockEntry blockEntry4 = b("packed_ice");

      for (int index13 = 0; index13 < width; index13++) {
         for (int index15 = 0; index15 < length2; index15++) {
            put(studioDocument, index13, 0, index15, blockEntry2);
            if (!booleanArray[index13][index15]) {
               int index17 = index == 1 ? Math.min(3, height - 1) : (index == 3 ? Math.max(1, random.nextInt(Math.max(2, height))) : Math.max(1, height - 1));
               box(studioDocument, index13, 1, index15, index13, index17, index15, index == 1 ? blockEntry3 : (index == 5 ? blockEntry4 : blockEntry));
               if (index == 2 && (index13 + index15) % 7 == 0) {
                  put(studioDocument, index13, index17, index15, b("glowstone"));
               }
            } else if (index == 4 && height > 4 && index15 % 6 == 2) {
               put(studioDocument, index13, height - 1, index15, blockEntry2);
            }
         }
      }
   }

   private static double noise(double amount, double amount2, int index) {
      return 0.48 * Math.sin(amount * 5.7 + index * 0.17) * Math.cos(amount2 * 6.1 + index * 0.23)
         + 0.33 * Math.sin(amount * 12.0 + amount2 * 7.0 + index * 0.08)
         + 0.19 * Math.cos(amount2 * 19.0 - amount * 12.0 + index * 0.9);
   }

   private static void landscape(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      BlockEntry blockEntry3 = b("stained_glass:11");
      BlockEntry blockEntry4 = b("stained_hardened_clay:14");

      for (int index3 = 0; index3 < width; index3++) {
         for (int index4 = 0; index4 < length2; index4++) {
            double amount = 2.0 * (index3 + 0.5) / width - 1.0;
            double amount2 = 2.0 * (index4 + 0.5) / length2 - 1.0;
            double hypot2 = Math.hypot(amount, amount2);
            double noise2 = noise(amount, amount2, index2);
            double amount3;
            switch (index) {
               case 0:
                  amount3 = 0.18 + 0.72 * Math.exp(-3.0 * Math.pow(amount - 0.23 * Math.sin(3.0 * amount2), 2.0)) + 0.16 * noise2;
                  break;
               case 1:
                  amount3 = 0.13 + 0.72 * Math.min(1.0, Math.abs(amount - 0.24 * Math.sin(4.0 * amount2)) * 5.0) + 0.1 * noise2;
                  break;
               case 2:
                  amount3 = Math.max(0.08, (0.93 - hypot2) * 1.45) * Math.min(1.0, 0.22 + hypot2 * 3.0) + 0.1 * noise2;
                  break;
               case 3:
                  amount3 = 0.2
                     + 0.65
                        * Math.max(
                           Math.exp(-8.0 * Math.pow(amount + 0.5, 2.0) - 8.0 * Math.pow(amount2 + 0.3, 2.0)),
                           Math.exp(-8.0 * Math.pow(amount - 0.38, 2.0) - 10.0 * Math.pow(amount2 - 0.35, 2.0))
                        )
                     + 0.15 * noise2;
                  break;
               case 4:
                  amount3 = 0.38 + 0.22 * Math.sin(amount2 * 9.0 + amount * 3.0) + 0.07 * noise2;
                  break;
               default:
                  amount3 = 0.15 + Math.floor(5.0 * Math.max(0.0, 1.0 - hypot2 + 0.15 * noise2)) * 0.14;
            }

            int max2 = Math.max(0, Math.min(height - 1, (int)(amount3 * height)));
            box(studioDocument, index3, 0, index4, index3, max2, index4, blockEntry);
            put(studioDocument, index3, max2, index4, index == 2 && hypot2 < 0.16 ? blockEntry4 : blockEntry2);
            if (index == 3) {
               for (int index5 = max2 + 1; index5 < Math.min(height, height / 4); index5++) {
                  put(studioDocument, index3, index5, index4, blockEntry3);
               }
            }
         }
      }
   }

   private static void celestial(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2, boolean flag, int index3) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      double max2 = Math.max(0.04, 2.0 * Math.max(1, index3) / Math.min(width, Math.min(height, length2)));

      for (int index4 = 0; index4 < height; index4++) {
         for (int index5 = 0; index5 < length2; index5++) {
            for (int index6 = 0; index6 < width; index6++) {
               double amount = 2.0 * (index6 + 0.5) / width - 1.0;
               double amount2 = 2.0 * (index5 + 0.5) / length2 - 1.0;
               double amount3 = 2.0 * (index4 + 0.5) / height - 1.0;
               double hypot2 = Math.hypot(amount, amount2);
               double sqrt2 = Math.sqrt(amount * amount + amount3 * amount3 + amount2 * amount2);
               double amount4 = index == 4 ? 0.55 : (index == 2 ? 0.86 : 0.93);
               if (index == 1) {
                  amount4 -= 0.18 * Math.max(0.0, Math.sin(amount * 14.0 + amount3 * 11.0 + index2) * Math.cos(amount2 * 13.0 - amount3 * 7.0));
               }

               if (index == 2) {
                  amount4 += 0.15 * noise(amount, amount2 + amount3, index2);
               }

               if (index != 5 || !(Math.abs(amount - amount3 * 0.35) < 0.09)) {
                  boolean flag2 = sqrt2 <= amount4 && (!flag || sqrt2 >= amount4 - max2);
                  if (index == 3) {
                     double sqrt3 = Math.sqrt(Math.pow(amount + 0.4, 2.0) + amount3 * amount3 + amount2 * amount2);
                     flag2 = sqrt3 <= 0.53 && (!flag || sqrt3 >= 0.53 - max2)
                        || amount > -0.1 && Math.abs(amount3) < 0.26 - 0.16 * amount && Math.abs(amount2) < 0.22 - 0.13 * amount;
                  }

                  if (flag2) {
                     put(studioDocument, index6, index4, index5, noise(amount, amount2 + amount3, index2) > 0.16 ? blockEntry2 : blockEntry);
                  }

                  if (index == 4 && hypot2 > 0.68 && hypot2 < 0.96 && Math.abs(amount3 - 0.24 * amount) < Math.max(0.07, 1.0 / height)) {
                     put(studioDocument, index6, index4, index5, blockEntry2);
                  }
               }
            }
         }
      }
   }

   private static void dungeon(StudioDocument studioDocument, int index, BlockEntry blockEntry, BlockEntry blockEntry2, int index2) {
      int width = studioDocument.getWidth();
      int height = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      int index3 = width / 2;
      int index4 = length2 / 2;
      BlockEntry blockEntry3 = b("glowstone");
      Random random = new Random(index2 + index * 547L);
      box(studioDocument, 0, 0, 0, width - 1, 0, length2 - 1, blockEntry2);
      if (height > 1) {
         box(studioDocument, 0, height - 1, 0, width - 1, height - 1, length2 - 1, blockEntry2);
      }

      for (int index5 = 0; index5 < width; index5++) {
         for (int index6 = 0; index6 < length2; index6++) {
            boolean flag = index5 == 0 || index6 == 0 || index5 == width - 1 || index6 == length2 - 1;
            boolean flag2;
            switch (index) {
               case 0:
                  flag2 = index5 % 7 == 0 && Math.abs(index6 - index4) > 1 && index6 % 5 != 2;
                  break;
               case 1:
                  flag2 = index5 % 5 == 1 && index6 % 6 == 2;
                  break;
               case 2:
                  flag2 = Math.abs(index5 - index3) == Math.max(1, width / 4) && Math.abs(index6 - index4) > 1
                     || Math.abs(index6 - index4) == Math.max(1, length2 / 4) && Math.abs(index5 - index3) > 1;
                  break;
               case 3:
                  flag2 = (index5 % 7 == 0 || index6 % 7 == 0) && Math.abs(index5 - index3) > 1 && Math.abs(index6 - index4) > 1 && (index5 + index6) % 5 != 2;
                  break;
               case 4:
                  flag2 = index5 % 5 == 0 && index6 % 5 == 0;
                  break;
               default:
                  flag2 = Math.sin(index5 * 0.8 + index2) * Math.cos(index6 * 0.56) > 0.5 && Math.abs(index5 - index3) > 1 && Math.abs(index6 - index4) > 1;
            }

            if (!flag && !flag2) {
               if (index == 1 && Math.abs(index5 - index3) > 1 && Math.abs(index6 - index4) > 1) {
                  put(studioDocument, index5, 0, index6, b("stained_glass:11"));
               } else if (index == 4 && Math.abs(index5 - index3) > 2 && Math.abs(index6 - index4) > 2 && random.nextInt(6) == 0) {
                  put(studioDocument, index5, 0, index6, b("stained_hardened_clay:14"));
               }
            } else {
               box(studioDocument, index5, 1, index6, index5, height - 2, index6, blockEntry);
            }

            if (!flag && (index5 % 6 == 3 && index6 % 6 == 3 || index5 == index3 && index6 % 6 == 0)) {
               put(studioDocument, index5, height - 1, index6, blockEntry3);
            }
         }
      }

      box(studioDocument, index3, 1, 0, index3, Math.min(3, height - 2), 0, BlockEntry.AIR);
      box(studioDocument, index3, 1, length2 - 1, index3, Math.min(3, height - 2), length2 - 1, BlockEntry.AIR);
   }
}
