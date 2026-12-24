package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

public final class AdvancedGenerators {
   private AdvancedGenerators() {
   }

   public static StudioDocument generate(AdvancedGenerators.Params params) {
      if(params.type.ordinal()>=49) return SpatialForms.generate(params,params.type.ordinal()-49);
      if (params.type.ordinal() >= 39) {
         return MoreForms.generate(params, params.type.ordinal() - 39);
      } else {
         int max2 = Math.max(5, Math.min(96, params.width));
         int max3 = Math.max(1, Math.min(64, params.height));
         int max4 = Math.max(5, Math.min(96, params.length));
         int max5 = Math.max(1, Math.min(6, params.thickness));
         BlockEntry blockEntry = params.primary != null && !params.primary.isAir() ? params.primary : BlockEntry.parse("minecraft:stonebrick");
         BlockEntry blockEntry2 = params.secondary != null && !params.secondary.isAir() ? params.secondary : BlockEntry.parse("minecraft:quartz_block");
         Random random = new Random(params.seed * 7919L + params.variant * 31L + max2 * 13L);
         if ("ГЕОМЕТРІЯ".equals(params.type.group)) {
            return ShapeLibrary.build(params, max2, max3, max4, blockEntry, blockEntry2);
         } else if (!"ІНФРАСТРУКТУРА".equals(params.type.group) && !"ПРИРОДА+".equals(params.type.group)) {
            StudioDocument studioDocument;
            switch (params.type) {
               case CIRCLE:
                  studioDocument = new StudioDocument("Circle_" + max2 + "x" + max4, max2, Math.max(1, Math.min(max3, 8)), max4);
                  genCircle(studioDocument, blockEntry, blockEntry2, max5, params.hollow, params.variant);
                  break;
               case SPHERE:
                  studioDocument = new StudioDocument("Sphere_" + max2 + "x" + max3, max2, max3, max4);
                  genSphere(studioDocument, blockEntry, max5, params.hollow, params.variant);
                  break;
               case DOME:
                  studioDocument = new StudioDocument("Dome_" + params.type.variants[params.variant % params.type.variants.length], max2, max3, max4);
                  genDome(studioDocument, blockEntry, blockEntry2, max5, params.hollow, params.variant);
                  break;
               case ROOF:
                  studioDocument = new StudioDocument("Roof_" + max2 + "x" + max4, max2, max3, max4);
                  genRoof(studioDocument, blockEntry, blockEntry2, params.variant);
                  break;
               case SPIRAL:
                  studioDocument = new StudioDocument("Spiral_" + max3, max2, max3, max2);
                  genSpiral(studioDocument, blockEntry, blockEntry2, params.variant);
                  break;
               case TREE:
                  studioDocument = new StudioDocument("Tree_" + params.type.variants[params.variant % params.type.variants.length], max2, max3, max2);
                  genTree(studioDocument, params.variant, random);
                  break;
               case MUSHROOM:
                  studioDocument = new StudioDocument("Mushroom_" + params.variant, max2, max3, max2);
                  genMushroom(studioDocument, params.variant, random);
                  break;
               case ROCK:
                  studioDocument = new StudioDocument("Rock_" + params.seed, max2, max3, max4);
                  genRock(studioDocument, blockEntry, blockEntry2, params.variant, random);
                  break;
               case FLOOR:
                  studioDocument = new StudioDocument("Floor_" + max2 + "x" + max4, max2, 1, max4);
                  genFloor(studioDocument, blockEntry, blockEntry2, params.variant);
                  break;
               case GRADIENT:
                  studioDocument = new StudioDocument("Gradient_" + max2 + "x" + max3, max2, params.variant == 3 ? 6 : max3, max4);
                  genGradient(studioDocument, params.variant, random);
                  break;
               case FLAG:
                  studioDocument = new StudioDocument(
                     "Flag_" + params.type.variants[params.variant % params.type.variants.length], Math.max(15, max2), Math.max(10, Math.min(max3, 24)), 1
                  );
                  genFlag(studioDocument, params.variant);
                  break;
               case LETTER:
               default:
                  String text = params.customText != null && !params.customText.trim().isEmpty()
                     ? params.customText.trim()
                     : params.type.variants[params.variant % params.type.variants.length];
                  studioDocument = genUnicodeText(text, blockEntry, blockEntry2, Math.max(1, Math.min(max5, 4)), Math.max(9, Math.min(18, max3)));
                  break;
               case PALETTE:
                  studioDocument = PaletteGenerator.buildPaletteBoard(params.variant);
                  break;
               case AREA_PLAN:
                  studioDocument = AreaPlanner.buildPlannedBase(params.variant);
            }

            return studioDocument;
         } else {
            return WorldGenerators.build(params, max2, max3, max4, blockEntry, blockEntry2);
         }
      }
   }

   private static void genCircle(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index, boolean flag, int index2) {
      int width2 = studioDocument.getWidth();
      int length2 = studioDocument.getLength();
      double amount = (width2 - 1) / 2.0;
      double amount2 = (length2 - 1) / 2.0;
      double max2 = Math.max(1.0, width2 / 2.0 - 0.1);
      double max3 = Math.max(1.0, length2 / 2.0 - 0.1);

      for (int index3 = 0; index3 < studioDocument.getHeight(); index3++) {
         for (int index4 = 0; index4 < width2; index4++) {
            for (int index5 = 0; index5 < length2; index5++) {
               double amount3 = (index4 - amount) / max2;
               double amount4 = (index5 - amount2) / max3;
               double amount5;
               if (index2 == 2) {
                  amount5 = Math.max(Math.abs(amount3), Math.max(Math.abs(amount4), (Math.abs(amount3) + Math.abs(amount4)) * 0.72));
               } else if (index2 == 3) {
                  amount5 = Math.min(Math.abs(amount3), Math.abs(amount4)) < 0.25 ? Math.max(Math.abs(amount3), Math.abs(amount4)) : 2.0;
               } else if (index2 == 4) {
                  amount5 = Math.max(Math.abs(amount3), Math.abs(amount4) * 0.58 + Math.abs(amount3) * 0.5);
               } else if (index2 == 5) {
                  double atan22 = Math.atan2(amount4, amount3);
                  amount5 = Math.hypot(amount3, amount4) / (0.72 + 0.28 * Math.cos(5.0 * atan22));
               } else if (index2 == 6) {
                  amount5 = Math.hypot(amount3, amount4 / 0.72);
               } else if (index2 == 7) {
                  amount5 = Math.max(Math.abs(amount3), Math.abs(amount4));
               } else {
                  amount5 = Math.sqrt(amount3 * amount3 + amount4 * amount4);
               }

               boolean flag2 = false;
               if (index2 != 1 && flag) {
                  flag2 = amount5 <= 1.0 && amount5 >= 1.0 - index / Math.max(max2, max3);
               } else {
                  flag2 = amount5 <= 1.0;
               }

               if (flag2) {
                  studioDocument.setBlockRaw(index4, index3, index5, index2 == 3 && amount5 < 0.3 ? blockEntry2 : blockEntry);
               }
            }
         }
      }
   }

   private static void genSphere(StudioDocument studioDocument, BlockEntry blockEntry, int index, boolean flag, int index2) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      double amount = (width2 - 1) / 2.0;
      double amount2 = (length2 - 1) / 2.0;
      double amount3 = index2 == 2 ? 0.0 : (height2 - 1) / 2.0;
      double max2 = Math.max(1.0, width2 / 2.0);
      double max3 = Math.max(1.0, index2 == 2 ? height2 - 1 : height2 / 2.0);
      double max4 = Math.max(1.0, length2 / 2.0);

      for (int index3 = 0; index3 < height2; index3++) {
         for (int index4 = 0; index4 < width2; index4++) {
            for (int index5 = 0; index5 < length2; index5++) {
               double amount4 = (index4 - amount) / max2;
               double amount5 = (index3 - amount3) / max3;
               double amount6 = (index5 - amount2) / max4;
               if (index2 == 0) {
                  double min2 = Math.min(max2, Math.min(max3, max4));
                  amount4 = (index4 - amount) / min2;
                  amount5 = (index3 - amount3) / min2;
                  amount6 = (index5 - amount2) / min2;
               }

               double amount7 = index2 == 3 ? Math.abs(amount4) + Math.abs(amount5) + Math.abs(amount6) : Math.sqrt(amount4 * amount4 + amount5 * amount5 + amount6 * amount6);
               if (amount7 <= 1.0 && (!flag || amount7 >= 1.0 - index / Math.max(2.0, Math.min(max2, max3)))) {
                  studioDocument.setBlockRaw(index4, index3, index5, blockEntry);
               }
            }
         }
      }
   }

   private static void genDome(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index, boolean flag, int index2) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      double amount = (width2 - 1) / 2.0;
      double amount2 = (length2 - 1) / 2.0;
      double max2 = Math.max(1.5, width2 / 2.0 - 0.1);
      double max3 = Math.max(1.5, length2 / 2.0 - 0.1);

      for (int index3 = 0; index3 < height2; index3++) {
         double amount3 = height2 <= 1 ? 1.0 : (double)index3 / (height2 - 1);
         double amount4;
         switch (Math.floorMod(index2, 9)) {
            case 1:
               amount4 = Math.sin(Math.pow(1.0 - amount3, 0.72) * Math.PI * 0.65) * 1.08;
               if (amount3 > 0.72) {
                  amount4 *= Math.max(0.0, (1.0 - amount3) / 0.28);
               }
               break;
            case 2:
               amount4 = 1.0 - amount3;
               break;
            case 3:
               amount4 = Math.pow(1.0 - amount3, 2.0);
               break;
            case 4:
               amount4 = Math.pow(1.0 - amount3, 1.35) + (amount3 < 0.2 ? (0.2 - amount3) * 0.8 : 0.0);
               break;
            case 5:
               amount4 = 1.0 - amount3 * 0.85;
               break;
            case 6:
               amount4 = Math.min(1.0, 0.45 + 1.2 * (1.0 - amount3));
               break;
            case 7:
               amount4 = Math.max(0.08, 1.0 - 0.23 * Math.floor(amount3 * 4.0));
               break;
            case 8:
               amount4 = amount3 < 0.25 ? 1.0 : Math.sqrt(Math.max(0.0, 1.0 - Math.pow((amount3 - 0.25) / 0.75, 2.0)));
               break;
            default:
               amount4 = Math.sqrt(Math.max(0.0, 1.0 - amount3 * amount3));
         }

         for (int index4 = 0; index4 < width2; index4++) {
            for (int index5 = 0; index5 < length2; index5++) {
               double amount5 = (index4 - amount) / max2;
               double amount6 = (index5 - amount2) / max3;
               double amount7;
               if (index2 == 5) {
                  amount7 = Math.min(Math.abs(amount5), Math.abs(amount6)) * 0.15 + Math.max(Math.abs(amount5), Math.abs(amount6)) * 0.85;
               } else {
                  amount7 = Math.sqrt(amount5 * amount5 + amount6 * amount6);
               }

               double max4 = Math.max(0.0, amount4 - index / Math.max(2.0, Math.min(max2, max3)) * 1.2);
               if (amount7 <= amount4 && (!flag || amount7 >= max4 || index3 == 0 && index2 == 5)) {
                  studioDocument.setBlockRaw(index4, index3, index5, index3 != height2 - 1 && (index2 != 4 || index3 % 3 != 0 || !(amount7 > amount4 - 0.18)) ? blockEntry : blockEntry2);
               }
            }
         }
      }
   }

   private static void genRoof(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int length2 = studioDocument.getLength();

      for (int index2 = 0; index2 < height2; index2++) {
         double amount = height2 <= 1 ? 1.0 : (double)index2 / (height2 - 1);

         for (int index3 = 0; index3 < width2; index3++) {
            for (int index4 = 0; index4 < length2; index4++) {
               boolean flag = false;
               int round2 = (int)Math.round(amount * ((Math.min(width2, length2) - 1) / 2.0));
               if (index == 0) {
                  int round3 = (int)Math.round(amount * ((width2 - 1) / 2.0));
                  flag = index3 == round3 || index3 == width2 - 1 - round3 || (index4 == 0 || index4 == length2 - 1) && index3 >= round3 && index3 <= width2 - 1 - round3;
               } else if (index == 1) {
                  int round5 = (int)Math.round(amount * Math.min((width2 - 1) / 2.0, (length2 - 1) / 4.0));
                  flag = index3 >= round5
                     && index3 <= width2 - 1 - round5
                     && index4 >= round2
                     && index4 <= length2 - 1 - round2
                     && (index3 == round5 || index3 == width2 - 1 - round5 || index4 == round2 || index4 == length2 - 1 - round2 || index2 == height2 - 1);
               } else if (index == 2) {
                  flag = index3 >= round2
                     && index3 <= width2 - 1 - round2
                     && index4 >= round2
                     && index4 <= length2 - 1 - round2
                     && (index3 == round2 || index3 == width2 - 1 - round2 || index4 == round2 || index4 == length2 - 1 - round2);
               } else if (index == 3) {
                  int round6 = (int)Math.round((amount < 0.5 ? amount * 0.45 : 0.225 + (amount - 0.5) * 0.55) * (width2 / 2.0));
                  flag = index3 == round6 || index3 == width2 - 1 - round6 || (index4 == 0 || index4 == length2 - 1) && index3 >= round6 && index3 <= width2 - 1 - round6;
               } else if (index == 4) {
                  int round7 = (int)Math.round(Math.pow(amount, 1.3) * (Math.min(width2, length2) / 2.0));
                  flag = index3 >= round7
                     && index3 <= width2 - 1 - round7
                     && index4 >= round7
                     && index4 <= length2 - 1 - round7
                     && (index3 == round7 || index3 == width2 - 1 - round7 || index4 == round7 || index4 == length2 - 1 - round7 || index2 == 0);
               } else if (index == 6) {
                  double amount2 = 2.0 * index3 / (width2 - 1) - 1.0;
                  int round4 = (int)Math.round((height2 - 1) * Math.sqrt(Math.max(0.0, 1.0 - amount2 * amount2)));
                  flag = index2 == round4 || (index4 == 0 || index4 == length2 - 1) && index2 <= round4;
               } else if (index == 7) {
                  flag = index2 == 0 || index2 <= Math.max(1, height2 / 5) && (index3 == 0 || index3 == width2 - 1 || index4 == 0 || index4 == length2 - 1);
               } else if (index == 8) {
                  double max2 = Math.max(Math.abs(2.0 * index3 / (width2 - 1) - 1.0), Math.abs(2.0 * index4 / (length2 - 1) - 1.0));
                  int round8 = (int)Math.round((height2 - 1) * Math.pow(1.0 - max2, 0.65));
                  flag = index2 == round8;
               } else if (index == 9) {
                  double max3 = Math.max(Math.abs(2.0 * index3 / (width2 - 1) - 1.0), Math.abs(2.0 * index4 / (length2 - 1) - 1.0));
                  int round9 = (int)Math.round((height2 - 1) * Math.floor((1.0 - max3) * 4.0) / 4.0);
                  flag = index2 == round9;
               } else {
                  int max4 = Math.max(4, width2 / 3);
                  int index5 = index3 % max4;
                  int round10 = (int)Math.round((double)index5 / max4 * (height2 - 1));
                  flag = index2 == round10 || index5 == 0 && index2 <= round10;
               }

               if (flag) {
                  studioDocument.setBlockRaw(index3, index2, index4, index2 != 0 && index2 != height2 - 1 ? blockEntry : blockEntry2);
               }
            }
         }
      }
   }

   private static void genSpiral(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int index2 = width2 / 2;
      int index3 = width2 / 2;
      int max2 = Math.max(3, width2 / 2 - 1);
      double amount = index == 1 ? -1.0 : 1.0;

      for (int index4 = 0; index4 < height2; index4++) {
         if (index == 2) {
            studioDocument.setBlockRaw(index2, index4, index3, blockEntry2);
            studioDocument.setBlockRaw(index2 + 1, index4, index3, blockEntry2);
            studioDocument.setBlockRaw(index2, index4, index3 + 1, blockEntry2);
         } else {
            studioDocument.setBlockRaw(index2, index4, index3, blockEntry);
         }

         double amount2 = index4 * 0.42 * amount;

         for (int index5 = 1; index5 <= max2; index5++) {
            int index6 = index2 + (int)Math.round(Math.cos(amount2) * index5);
            int index7 = index3 + (int)Math.round(Math.sin(amount2) * index5);
            studioDocument.setBlockRaw(index6, index4, index7, index5 == max2 ? blockEntry2 : blockEntry);
            if (index == 3) {
               int index8 = index2 + (int)Math.round(Math.cos(amount2 + Math.PI) * index5);
               int index9 = index3 + (int)Math.round(Math.sin(amount2 + Math.PI) * index5);
               studioDocument.setBlockRaw(index8, index4, index9, index5 == max2 ? blockEntry2 : blockEntry);
            }
         }
      }
   }

   private static void genTree(StudioDocument studioDocument, int index, Random random) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int index2 = width2 / 2;
      int index3 = width2 / 2;
      BlockEntry parse2 = BlockEntry.parse(index == 1 ? "minecraft:log:1" : (index == 2 ? "minecraft:log:1" : (index == 4 ? "minecraft:log:3" : "minecraft:log:0")));
      BlockEntry parse3 = BlockEntry.parse(
         index == 1 ? "minecraft:leaves:1" : (index == 2 ? "minecraft:stained_glass:6" : (index == 4 ? "minecraft:leaves:3" : "minecraft:leaves:0"))
      );
      int max2 = Math.max(4, height2 / 2);
      if (index == 4) {
         double amount6 = index2;
         double amount7 = index3;

         for (int index16 = 0; index16 < height2 - 2; index16++) {
            studioDocument.setBlockRaw((int)amount6, index16, (int)amount7, parse2);
            amount6 += 0.12;
         }

         int index17 = (int)amount6;
         int index19 = (int)amount7;
         int index7 = height2 - 2;

         for (int index20 = 0; index20 < 6; index20++) {
            double amount3 = index20 * Math.PI / 3.0;

            for (int index8 = 1; index8 <= Math.max(3, width2 / 3); index8++) {
               studioDocument.setBlockRaw(
                  index17 + (int)Math.round(Math.cos(amount3) * index8), index7 - (index8 > 3 ? 1 : 0), index19 + (int)Math.round(Math.sin(amount3) * index8), parse3
               );
            }
         }
      } else {
         for (int index4 = 0; index4 < max2 + 2 && index4 < height2; index4++) {
            studioDocument.setBlockRaw(index2, index4, index3, parse2);
            if (index == 5) {
               studioDocument.setBlockRaw(index2 + 1, index4, index3, parse2);
               studioDocument.setBlockRaw(index2, index4, index3 + 1, parse2);
               studioDocument.setBlockRaw(index2 + 1, index4, index3 + 1, parse2);
            }
         }

         if (index == 1) {
            for (int index9 = 3; index9 < height2; index9++) {
               double amount = (double)(index9 - 3) / Math.max(1, height2 - 3);
               int max4 = Math.max(0, (int)Math.round((1.0 - amount) * (width2 / 2.2)));
               if (index9 % 2 == 0) {
                  max4 = Math.max(0, max4 - 1);
               }

               for (int index5 = -max4; index5 <= max4; index5++) {
                  for (int index6 = -max4; index6 <= max4; index6++) {
                     if (index5 * index5 + index6 * index6 <= max4 * max4 + 1) {
                        studioDocument.setBlockRaw(index2 + index5, index9, index3 + index6, parse3);
                     }
                  }
               }
            }
         } else {
            int index10 = max2 + Math.max(1, (height2 - max2) / 3);
            int max5 = Math.max(3, width2 / 2 - 2);

            for (int max3 = Math.max(2, index10 - max5); max3 < height2; max3++) {
               for (int index12 = 0; index12 < width2; index12++) {
                  for (int index14 = 0; index14 < width2; index14++) {
                     double amount8 = (double)(index12 - index2) / max5;
                     double amount2 = (max3 - index10) / Math.max(2.0, max5 * 0.72);
                     double amount4 = (double)(index14 - index3) / max5;
                     double amount5 = amount8 * amount8 + amount2 * amount2 + amount4 * amount4;
                     if (amount5 <= 1.0 - random.nextDouble() * 0.18) {
                        studioDocument.setBlockRaw(index12, max3, index14, parse3);
                     }
                  }
               }
            }

            if (index == 3) {
               for (int index11 = 1; index11 < width2 - 1; index11++) {
                  for (int index13 = 1; index13 < width2 - 1; index13++) {
                     if (studioDocument.getBlock(index11, index10, index13).equals(parse3) && random.nextInt(4) == 0) {
                        int index15 = 2 + random.nextInt(Math.max(2, index10 - 2));

                        for (int index18 = 1; index18 <= index15; index18++) {
                           if (index10 - index18 >= 1) {
                              studioDocument.setBlockRaw(index11, index10 - index18, index13, parse3);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void genMushroom(StudioDocument studioDocument, int index, Random random) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int index2 = width2 / 2;
      int index3 = width2 / 2;
      BlockEntry parse2 = BlockEntry.parse("minecraft:quartz_block");
      BlockEntry parse3 = BlockEntry.parse(
         index == 1 ? "minecraft:stained_hardened_clay:12" : (index == 2 ? "minecraft:glowstone" : "minecraft:stained_hardened_clay:14")
      );
      BlockEntry parse4 = BlockEntry.parse("minecraft:snow");
      int index4 = index == 3 ? 3 : 1;

      for (int index5 = 0; index5 < index4; index5++) {
         int index6 = index2 + (index4 == 1 ? 0 : (index5 - 1) * Math.max(3, width2 / 4));
         int index7 = index3 + (index4 == 1 ? 0 : (index5 % 2 == 0 ? -1 : 2));
         int max2 = Math.max(4, height2 - 4 - (index4 == 1 ? 0 : index5 * 2));
         int max3 = Math.max(3, width2 / (index4 == 1 ? 2 : 4) - 1);

         for (int index8 = 0; index8 < max2; index8++) {
            studioDocument.setBlockRaw(index6, index8, index7, parse2);
         }

         for (int index11 = -max3; index11 <= max3; index11++) {
            for (int index9 = -max3; index9 <= max3; index9++) {
               for (int index10 = 0; index10 <= max3 / 2 + 1; index10++) {
                  double amount = Math.sqrt(index11 * index11 + index9 * index9) / max3 + index10 / (max3 * 0.9);
                  if (amount <= 1.15 && amount >= 0.72) {
                     studioDocument.setBlockRaw(index6 + index11, max2 - 1 + index10, index7 + index9, index == 0 && random.nextInt(6) == 0 ? parse4 : parse3);
                  }
               }
            }
         }
      }
   }

   private static void genRock(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index, Random random) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();
      int length2 = studioDocument.getLength();
      double amount = (width2 - 1) / 2.0;
      double amount2 = (length2 - 1) / 2.0;

      for (int index2 = 0; index2 < height2; index2++) {
         double amount3 = height2 <= 1 ? 0.0 : (double)index2 / (height2 - 1);

         for (int index3 = 0; index3 < width2; index3++) {
            for (int index4 = 0; index4 < length2; index4++) {
               double amount4 = (index3 - amount) / (width2 / 2.0);
               double amount5 = (index4 - amount2) / (length2 / 2.0);
               double sqrt2 = Math.sqrt(amount4 * amount4 + amount5 * amount5);
               double amount6 = (random.nextDouble() - 0.5) * 0.16;
               boolean flag = false;
               if (index == 1) {
                  double amount7 = (double)index2 / height2;
                  flag = sqrt2 < 0.95 && amount7 < 1.0 - Math.abs(amount4) * 0.45 && (!(Math.abs(amount4) < 0.38) || !(amount7 < 0.55));
               } else if (index == 2) {
                  flag = sqrt2 < Math.pow(1.0 - amount3, 1.35) + amount6;
               } else if (index == 4) {
                  flag = sqrt2 < 1.05 - amount3 * 0.85 + amount6;
               } else {
                  flag = sqrt2 < Math.sin((1.0 - amount3 * 0.88) * Math.PI * 0.6) + amount6;
               }

               if (flag) {
                  studioDocument.setBlockRaw(index3, index2, index4, random.nextInt(4) == 0 ? blockEntry2 : blockEntry);
               }
            }
         }
      }
   }

   private static void genFloor(StudioDocument studioDocument, BlockEntry blockEntry, BlockEntry blockEntry2, int index) {
      int width2 = studioDocument.getWidth();
      int length2 = studioDocument.getLength();
      int index2 = width2 / 2;
      int index3 = length2 / 2;

      for (int index4 = 0; index4 < width2; index4++) {
         for (int index5 = 0; index5 < length2; index5++) {
            boolean flag;
            switch (index % 12) {
               case 1:
                  flag = (index4 + index5) / 2 % 2 == 0;
                  break;
               case 2:
                  flag = index4 == 0
                     || index5 == 0
                     || index4 == width2 - 1
                     || index5 == length2 - 1
                     || index4 == 2 && index5 >= 2 && index5 <= length2 - 3
                     || index5 == 2 && index4 >= 2 && index4 <= width2 - 3;
                  break;
               case 3:
                  flag = index4 % 4 == 0 && index5 % 4 != 2 || index5 % 4 == 0 && index4 % 4 != 2;
                  break;
               case 4:
                  flag = index4 % 5 == 2 || index5 % 5 == 2;
                  break;
               case 5:
                  flag = (int)Math.sqrt((index4 - index2) * (index4 - index2) + (index5 - index3) * (index5 - index3)) % 2 == 0;
                  break;
               case 6:
                  flag = index5 % 2 == 0 ? index4 % 4 == 0 : (index4 + 2) % 4 == 0;
                  break;
               case 7:
                  flag = index4 % 3 == 0;
                  break;
               case 8:
                  flag = (Math.abs(index4 - index2) + Math.abs(index5 - index3)) % 4 < 2;
                  break;
               case 9:
                  flag = index4 % 4 == 0 || index5 % 4 == 0;
                  break;
               case 10:
                  flag = (index4 + Math.abs(index5 - index3)) % 4 == 0;
                  break;
               case 11:
                  flag = Math.min(Math.min(index4, width2 - 1 - index4), Math.min(index5, length2 - 1 - index5)) % 2 == 0;
                  break;
               default:
                  flag = (index4 + index5) % 2 == 0;
            }

            studioDocument.setBlockRaw(index4, 0, index5, flag ? blockEntry : blockEntry2);
         }
      }
   }

   private static void genGradient(StudioDocument studioDocument, int index, Random random) {
      BlockEntry[] blockEntry = new BlockEntry[]{
         BlockEntry.parse("minecraft:obsidian"),
         BlockEntry.parse("minecraft:coal_block"),
         BlockEntry.parse("minecraft:stonebrick"),
         BlockEntry.parse("minecraft:cobblestone"),
         BlockEntry.parse("minecraft:quartz_block"),
         BlockEntry.parse("minecraft:snow")
      };
      if (index == 3) {
         BlockEntry[] blockEntry2 = new BlockEntry[]{
            BlockEntry.parse("minecraft:stained_glass:10"),
            BlockEntry.parse("minecraft:stained_glass:2"),
            BlockEntry.parse("minecraft:stained_glass:6"),
            BlockEntry.parse("minecraft:stained_glass:3"),
            BlockEntry.parse("minecraft:stained_glass:0")
         };

         for (int index4 = 0; index4 < studioDocument.getHeight(); index4++) {
            BlockEntry blockEntry3 = blockEntry2[index4 % blockEntry2.length];

            for (int index5 = 0; index5 < studioDocument.getWidth(); index5++) {
               for (int index6 = 0; index6 < studioDocument.getLength(); index6++) {
                  studioDocument.setBlockRaw(index5, index4, index6, index4 == 0 ? BlockEntry.parse("minecraft:glowstone") : blockEntry3);
               }
            }
         }
      } else {
         int width2 = studioDocument.getWidth();
         int height2 = studioDocument.getHeight();

         for (int index2 = 0; index2 < height2; index2++) {
            for (int index3 = 0; index3 < width2; index3++) {
               double amount;
               if (index == 1) {
                  double amount2 = (index3 - width2 / 2.0) / (width2 / 2.0);
                  double amount3 = (index2 - height2 / 2.0) / (height2 / 2.0);
                  amount = Math.min(1.0, Math.sqrt(amount2 * amount2 + amount3 * amount3));
               } else if (index == 2) {
                  amount = ((double)index3 / width2 + (double)index2 / height2) * 0.5;
               } else {
                  amount = (double)index2 / Math.max(1, height2 - 1);
               }

               int max2 = Math.max(0, Math.min(blockEntry.length - 1, (int)Math.round(amount * (blockEntry.length - 1) + (random.nextDouble() - 0.5) * 0.6)));
               studioDocument.setBlockRaw(index3, index2, 0, blockEntry[max2]);
            }
         }
      }
   }

   private static void genFlag(StudioDocument studioDocument, int index) {
      int width2 = studioDocument.getWidth();
      int height2 = studioDocument.getHeight();

      for (int index2 = 0; index2 < height2; index2++) {
         for (int index3 = 0; index3 < width2; index3++) {
            BlockEntry blockEntry;
            switch (index % 7) {
               case 0:
                  blockEntry = BlockEntry.parse(index2 < height2 / 2 ? "minecraft:wool:4" : "minecraft:wool:3");
                  break;
               case 1:
                  double atan22 = Math.atan2(index2 - height2 / 2.0, index3 - width2 / 2.0);
                  double hypot2 = Math.hypot((index3 - width2 / 2.0) / (width2 * 0.25), (index2 - height2 / 2.0) / (height2 * 0.35));
                  blockEntry = BlockEntry.parse(Math.abs(hypot2 - 1.0) < 0.22 && (int)Math.round(atan22 * 2.0) % 2 == 0 ? "minecraft:wool:4" : "minecraft:wool:11");
                  break;
               case 2:
                  double hypot3 = Math.hypot(index3 - width2 / 2.0, index2 - height2 / 2.0);
                  blockEntry = BlockEntry.parse(hypot3 < height2 * 0.3 ? "minecraft:wool:14" : "minecraft:wool:0");
                  break;
               case 3:
                  boolean flag = index3 < width2 * 0.4 && index2 >= height2 * 0.45;
                  blockEntry = BlockEntry.parse(
                     flag ? ((index3 + index2) % 2 == 0 ? "minecraft:wool:11" : "minecraft:wool:0") : (index2 % 2 == 0 ? "minecraft:wool:14" : "minecraft:wool:0")
                  );
                  break;
               case 4:
                  blockEntry = BlockEntry.parse(index2 < height2 / 3 ? "minecraft:wool:4" : (index2 < 2 * height2 / 3 ? "minecraft:wool:14" : "minecraft:wool:15"));
                  break;
               case 5:
                  blockEntry = BlockEntry.parse(Math.abs(index3 - width2 / 3) > 1 && Math.abs(index2 - height2 / 2) > 1 ? "minecraft:wool:3" : "minecraft:wool:4");
                  break;
               default:
                  blockEntry = BlockEntry.parse(index3 < width2 / 3 ? "minecraft:wool:11" : (index3 < 2 * width2 / 3 ? "minecraft:wool:0" : "minecraft:wool:14"));
            }

            studioDocument.setBlockRaw(index3, index2, 0, blockEntry);
         }
      }
   }

   private static void genText(StudioDocument studioDocument, String text, BlockEntry blockEntry, BlockEntry blockEntry2) {
      byte value = 1;

      for (int index = 0; index < text.length(); index++) {
         String[] glyph2 = glyph(text.charAt(index));

         for (int index2 = 0; index2 < glyph2.length; index2++) {
            for (int index3 = 0; index3 < glyph2[index2].length(); index3++) {
               if (glyph2[index2].charAt(index3) == '#') {
                  for (int index4 = 0; index4 < studioDocument.getLength(); index4++) {
                     studioDocument.setBlockRaw(value + index3, 7 - index2, index4, index4 == 0 ? blockEntry : blockEntry2);
                  }
               }
            }
         }

         value += 6;
      }
   }

   private static String[] glyph(char ch) {
      switch (Character.toUpperCase(ch)) {
         case '0':
            return new String[]{" ### ", "#  ##", "# # #", "##  #", " ### "};
         case '1':
            return new String[]{"  #  ", " ##  ", "  #  ", "  #  ", "#####"};
         case '2':
            return new String[]{" ### ", "#   #", "  ## ", " #   ", "#####"};
         case '3':
            return new String[]{"#### ", "    #", " ### ", "    #", "#### "};
         case '4':
         case '5':
         case '6':
         case '7':
         case '8':
         case '9':
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case 'C':
         case 'D':
         case 'F':
         case 'J':
         case 'K':
         case 'M':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         default:
            return new String[]{"#####", "#   #", "#   #", "#   #", "#####"};
         case 'A':
            return new String[]{" ### ", "#   #", "#####", "#   #", "#   #"};
         case 'B':
            return new String[]{"#### ", "#   #", "#### ", "#   #", "#### "};
         case 'E':
            return new String[]{"#####", "#    ", "#### ", "#    ", "#####"};
         case 'G':
            return new String[]{" ####", "#    ", "#  ##", "#   #", " ####"};
         case 'H':
            return new String[]{"#   #", "#   #", "#####", "#   #", "#   #"};
         case 'I':
            return new String[]{"#####", "  #  ", "  #  ", "  #  ", "#####"};
         case 'L':
            return new String[]{"#    ", "#    ", "#    ", "#    ", "#####"};
         case 'N':
            return new String[]{"#   #", "##  #", "# # #", "#  ##", "#   #"};
         case 'S':
            return new String[]{" ####", "#    ", " ### ", "    #", "#### "};
         case 'T':
            return new String[]{"#####", "  #  ", "  #  ", "  #  ", "  #  "};
      }
   }

   private static StudioDocument genUnicodeText(String text, BlockEntry blockEntry, BlockEntry blockEntry2, int index, int index2) {
      try {
         Font font = new Font("SansSerif", 1, index2);
         BufferedImage bufferedImage2 = new BufferedImage(1, 1, 2);
         Graphics2D graphics2 = bufferedImage2.createGraphics();
         graphics2.setFont(font);
         FontMetrics fontMetrics = graphics2.getFontMetrics();
         int max3 = Math.max(6, Math.min(96, fontMetrics.stringWidth(text) + 4));
         int max4 = Math.max(8, Math.min(28, fontMetrics.getHeight() + 2));
         graphics2.dispose();
         BufferedImage bufferedImage = new BufferedImage(max3, max4, 2);
         Graphics2D graphics = bufferedImage.createGraphics();
         graphics.setFont(font);
         graphics.setColor(Color.WHITE);
         graphics.drawString(text, 2, fontMetrics.getAscent() + 1);
         graphics.dispose();
         StudioDocument studioDocument2 = new StudioDocument("Text_" + text.replaceAll("\\s+", "_"), max3, max4, index);

         for (int index3 = 0; index3 < max4; index3++) {
            for (int index4 = 0; index4 < max3; index4++) {
               int index5 = bufferedImage.getRGB(index4, index3) >>> 24 & 0xFF;
               if (index5 >= 96) {
                  for (int index6 = 0; index6 < index; index6++) {
                     studioDocument2.setBlockRaw(index4, max4 - 1 - index3, index6, index6 == 0 ? blockEntry : blockEntry2);
                  }
               }
            }
         }

         return studioDocument2;
      } catch (Throwable throwable) {
         int max2 = Math.max(8, text.length() * 6 + 2);
         StudioDocument studioDocument = new StudioDocument("Text", max2, 9, index);
         genText(studioDocument, text, blockEntry, blockEntry2);
         return studioDocument;
      }
   }

   public static enum GenType {
      CIRCLE("ФІГУРИ", "Коло / Овал", new String[]{"Кільце", "Диск", "Восьмикутник", "Хрест", "Шестикутник", "Зірка", "Овал", "Рамка"}),
      SPHERE("ФІГУРИ", "Сфера / Еліпс", new String[]{"Звичайна", "Еліпсоїд", "Половина", "Діамант"}),
      DOME("ФІГУРИ", "Купол / Шпиль", new String[]{"Класичний", "Цибуля", "Конус", "Шпиль", "Пагода", "Хрестовий", "Фаска", "Східчастий", "Іглу"}),
      ROOF(
         "АРХІТЕКТУРА",
         "Дахи (Roofs)",
         new String[]{"Двосхилий", "Вальмовий", "Піраміда", "Мансарда", "Пагода", "Пилоподібний", "Бочка", "Плоский-борт", "Шатрова", "Східчаста"}
      ),
      SPIRAL("АРХІТЕКТУРА", "Гвинтові сходи", new String[]{"За год.", "Проти год.", "З колоною", "Подвійні"}),
      TREE("ПРИРОДА", "Дерева", new String[]{"Дуб", "Ялина", "Сакура", "Верба", "Пальма", "Велетень"}),
      MUSHROOM("ПРИРОДА", "Гриби", new String[]{"Мухомор", "Білий", "Сяючий", "Кластер"}),
      ROCK("ПРИРОДА", "Скелі / Террайн", new String[]{"Валун", "Арка", "Шпиль", "Скеля", "Пагорб"}),
      FLOOR(
         "ПАТЕРНИ",
         "Патерни підлоги",
         new String[]{"Шахматка", "Діагональ", "Рамка", "Лабіринт", "Хрести", "Спіраль", "Цегла", "Смуги", "Ромби", "Сітка GT", "Стріли", "Подвійна рамка"}
      ),
      GRADIENT("ПАТЕРНИ", "Градієнти", new String[]{"Лінійний", "Радіальний", "4-кутній", "Туманний"}),
      FLAG("ПАТЕРНИ", "Прапори світу", new String[]{"Україна", "ЄС", "Японія", "США", "Німеччина", "Швеція", "Франція"}),
      LETTER("ПАТЕРНИ", "Букви / Текст", new String[]{"ANS", "GTNH", "КИЇВ", "БАЗА", "AI", "2026"}),
      PALETTE("ПАТЕРНИ", "Палитри блоків", new String[]{"Сірі", "Теплі", "Сині", "Вогняні", "Зелені", "GTNH", "Неон"}),
      AREA_PLAN("GTNH", "Кампус / База", AreaPlanner.STAGES),
      PRISM("ГЕОМЕТРІЯ", "Призми", new String[]{"3 гран.", "4 гран.", "5 гран.", "6 гран.", "7 гран.", "8 гран.", "9 гран.", "10 гран."}),
      PYRAMID("ГЕОМЕТРІЯ", "Піраміди", new String[]{"3 гран.", "4 гран.", "5 гран.", "6 гран.", "7 гран.", "8 гран.", "9 гран.", "10 гран."}),
      TWIST("ГЕОМЕТРІЯ", "Кручені вежі", new String[]{"3 гран.", "4 гран.", "5 гран.", "6 гран.", "7 гран.", "8 гран.", "9 гран.", "10 гран."}),
      STAR("ГЕОМЕТРІЯ", "Зірки", new String[]{"3 променів", "4 променів", "5 променів", "6 променів", "7 променів", "8 променів", "9 променів", "10 променів"}),
      TORUS("ГЕОМЕТРІЯ", "Хвилясті тори", new String[]{"1 хв.", "2 хв.", "3 хв.", "4 хв.", "5 хв.", "6 хв.", "7 хв.", "8 хв."}),
      ARCH("ГЕОМЕТРІЯ", "Арки", new String[]{"Кругла", "Стрілчаста", "Парабола", "Пласка", "Кілеподібна", "Корона", "Пелюстка", "Подвійна"}),
      HELIX("ГЕОМЕТРІЯ", "Спіралі", new String[]{"Одна ×1", "Одна ×2", "Одна ×3", "Одна ×4", "Подвійна ×1", "Подвійна ×2", "Подвійна ×3", "Подвійна ×4"}),
      VESSEL("ГЕОМЕТРІЯ", "Профілі ємностей", new String[]{"Конус", "Лійка", "Градирня", "Бочка", "Гофра", "Пісочний годинник", "Чаша", "Колба"}),
      GEAR("ГЕОМЕТРІЯ", "Шестерні", new String[]{"6 зуб.", "8 зуб.", "10 зуб.", "12 зуб.", "14 зуб.", "16 зуб.", "18 зуб.", "20 зуб."}),
      WAVE("ГЕОМЕТРІЯ", "Хвилі", new String[]{"Смуги ×1", "Смуги ×2", "Смуги ×3", "Смуги ×4", "Кола ×1", "Кола ×2", "Кола ×3", "Кола ×4"}),
      CRYSTAL("ГЕОМЕТРІЯ", "Кристали", new String[]{"3 гран.", "4 гран.", "5 гран.", "6 гран.", "7 гран.", "8 гран.", "9 гран.", "10 гран."}),
      TRUSS("ГЕОМЕТРІЯ", "Мостові ферми", new String[]{"2 секцій", "3 секцій", "4 секцій", "5 секцій", "6 секцій", "7 секцій", "8 секцій", "9 секцій"}),
      VAULT("ГЕОМЕТРІЯ", "Склепіння", new String[]{"Хрест", "Шатро", "Парус", "Зімкнуте", "Діагональ", "Крила", "Радіус", "Сідло"}),
      LATTICE("ГЕОМЕТРІЯ", "Гіроїди", new String[]{"Сітка ×1", "Сітка ×2", "Сітка ×3", "Сітка ×4", "Масив ×1", "Масив ×2", "Масив ×3", "Масив ×4"}),
      SUPERELLIPSOID(
         "ГЕОМЕТРІЯ", "Супереліпсоїди", new String[]{"Супероктаедр", "Округла коробка", "М'який куб", "Суперциліндр", "Гранчастий еліпс", "Квадратний купол"}
      ),
      POLYHEDRON("ГЕОМЕТРІЯ", "Багатогранники", new String[]{"Тетраедр", "Октаедр", "Кубооктаедр", "Ікосаедр", "Ромбододекаедр", "Зрізаний куб"}),
      CURVATURE("ГЕОМЕТРІЯ", "Криві поверхні", new String[]{"Параболоїд", "Сідловий параболоїд", "Катеноїд", "Гелікoїд", "Гіперболоїд", "Еліптична чаша"}),
      GEODESIC("ГЕОМЕТРІЯ", "Геодезичні каркаси", new String[]{"Купол ×4", "Купол ×8", "Купол ×12", "Сфера ×4", "Сфера ×8", "Сфера ×12"}),
      ROAD("ІНФРАСТРУКТУРА", "Дороги", new String[]{"Проспект", "Перехрестя", "Кругова розв'язка", "Т-перехрестя", "Звивиста", "Естакада"}),
      TUNNEL("ІНФРАСТРУКТУРА", "Тунелі", new String[]{"Круглий", "Прямокутний", "Арочний", "Подвійний", "Кабельний", "Зі схилом"}),
      DISTRICT("ІНФРАСТРУКТУРА", "Квартали", new String[]{"Середмістя", "Субурбія", "Технопарк", "Мегаполіс", "Парковий квартал", "Торговий"}),
      MAZE("ІНФРАСТРУКТУРА", "Лабіринти", new String[]{"Класичний", "Садовий", "Палацовий", "Руїни", "З галереєю", "Льодовий"}),
      LANDSCAPE("ПРИРОДА+", "Рельєф", new String[]{"Гірський хребет", "Каньйон", "Вулкан", "Архіпелаг", "Дюни", "Тераси"}),
      CELESTIAL("ПРИРОДА+", "Космічний рельєф", new String[]{"Планета", "Кратерний місяць", "Астероїд", "Комета", "Планета з кільцем", "Розколота планета"}),
      DUNGEON("ІНФРАСТРУКТУРА", "Підземелля", new String[]{"Катакомби", "Затоплений зал", "Гробниця", "Підземна фортеця", "Лавовий храм", "Кристалічна печера"}),
      UI2_CAPSULE("Додаткові форми", MoreForms.LABELS[0], (String[])MoreForms.VARIANTS.clone()),
      UI2_DUMBBELL("Додаткові форми", MoreForms.LABELS[1], (String[])MoreForms.VARIANTS.clone()),
      UI2_HOURGLASS("Додаткові форми", MoreForms.LABELS[2], (String[])MoreForms.VARIANTS.clone()),
      UI2_CROWN("Додаткові форми", MoreForms.LABELS[3], (String[])MoreForms.VARIANTS.clone()),
      UI2_RAMP_COIL("Додаткові форми", MoreForms.LABELS[4], (String[])MoreForms.VARIANTS.clone()),
      UI2_SCALLOP("Додаткові форми", MoreForms.LABELS[5], (String[])MoreForms.VARIANTS.clone()),
      UI2_HONEYCOMB("Додаткові форми", MoreForms.LABELS[6], (String[])MoreForms.VARIANTS.clone()),
      UI2_RIBBON("Додаткові форми", MoreForms.LABELS[7], (String[])MoreForms.VARIANTS.clone()),
      UI2_TRIPLE_ARCH("Додаткові форми", MoreForms.LABELS[8], (String[])MoreForms.VARIANTS.clone()),
      UI2_CRYSTAL_CANOPY("Додаткові форми", MoreForms.LABELS[9], (String[])MoreForms.VARIANTS.clone()),
      FORM0("Просторові форми","Скручена вежа",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM1("Просторові форми","Ребристий купол",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM2("Просторові форми","Гіперболоїд",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM3("Просторові форми","Зоряна призма",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM4("Просторові форми","Воронка",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM5("Просторові форми","Ступінчаста зікурат",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM6("Просторові форми","Хвильовий дах",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM7("Просторові форми","Подвійна спіраль",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM8("Просторові форми","Кільцевий павільйон",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"}),
      FORM9("Просторові форми","Арковий ангар",new String[]{"Базова","Витягнута","Хвиляста","Гвинтова"});
      public final String group;
      public final String label;
      public final String[] variants;


      private GenType(String nullxx, String nullxxx, String[] nullxxxx) {
         this.group = nullxx;
         this.label = nullxxx;
         this.variants = nullxxxx;
      }


   }

   public static class Params {
      public AdvancedGenerators.GenType type = AdvancedGenerators.GenType.DOME;
      public int variant = 0;
      public int width = 21;
      public int height = 14;
      public int length = 21;
      public int thickness = 1;
      public boolean hollow = true;
      public int seed = 1;
      public BlockEntry primary = BlockEntry.parse("minecraft:planks:1");
      public BlockEntry secondary = BlockEntry.parse("minecraft:stonebrick");
      public String customText = "";
   }
}
