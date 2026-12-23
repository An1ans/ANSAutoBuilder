package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Random;

public final class AdvancedGenerators {
   private AdvancedGenerators() {
   }

   public static StudioDocument generate(AdvancedGenerators.Params var0) {
      if(var0.type.ordinal()>=49) return SpatialForms.generate(var0,var0.type.ordinal()-49);
      if (var0.type.ordinal() >= 39) {
         return MoreForms.generate(var0, var0.type.ordinal() - 39);
      } else {
         int var1 = Math.max(5, Math.min(96, var0.width));
         int var2 = Math.max(1, Math.min(64, var0.height));
         int var3 = Math.max(5, Math.min(96, var0.length));
         int var4 = Math.max(1, Math.min(6, var0.thickness));
         BlockEntry var5 = var0.primary != null && !var0.primary.isAir() ? var0.primary : BlockEntry.parse("minecraft:stonebrick");
         BlockEntry var6 = var0.secondary != null && !var0.secondary.isAir() ? var0.secondary : BlockEntry.parse("minecraft:quartz_block");
         Random var7 = new Random(var0.seed * 7919L + var0.variant * 31L + var1 * 13L);
         if ("ГЕОМЕТРІЯ".equals(var0.type.group)) {
            return ShapeLibrary.build(var0, var1, var2, var3, var5, var6);
         } else if (!"ІНФРАСТРУКТУРА".equals(var0.type.group) && !"ПРИРОДА+".equals(var0.type.group)) {
            StudioDocument var8;
            switch (var0.type) {
               case CIRCLE:
                  var8 = new StudioDocument("Circle_" + var1 + "x" + var3, var1, Math.max(1, Math.min(var2, 8)), var3);
                  genCircle(var8, var5, var6, var4, var0.hollow, var0.variant);
                  break;
               case SPHERE:
                  var8 = new StudioDocument("Sphere_" + var1 + "x" + var2, var1, var2, var3);
                  genSphere(var8, var5, var4, var0.hollow, var0.variant);
                  break;
               case DOME:
                  var8 = new StudioDocument("Dome_" + var0.type.variants[var0.variant % var0.type.variants.length], var1, var2, var3);
                  genDome(var8, var5, var6, var4, var0.hollow, var0.variant);
                  break;
               case ROOF:
                  var8 = new StudioDocument("Roof_" + var1 + "x" + var3, var1, var2, var3);
                  genRoof(var8, var5, var6, var0.variant);
                  break;
               case SPIRAL:
                  var8 = new StudioDocument("Spiral_" + var2, var1, var2, var1);
                  genSpiral(var8, var5, var6, var0.variant);
                  break;
               case TREE:
                  var8 = new StudioDocument("Tree_" + var0.type.variants[var0.variant % var0.type.variants.length], var1, var2, var1);
                  genTree(var8, var0.variant, var7);
                  break;
               case MUSHROOM:
                  var8 = new StudioDocument("Mushroom_" + var0.variant, var1, var2, var1);
                  genMushroom(var8, var0.variant, var7);
                  break;
               case ROCK:
                  var8 = new StudioDocument("Rock_" + var0.seed, var1, var2, var3);
                  genRock(var8, var5, var6, var0.variant, var7);
                  break;
               case FLOOR:
                  var8 = new StudioDocument("Floor_" + var1 + "x" + var3, var1, 1, var3);
                  genFloor(var8, var5, var6, var0.variant);
                  break;
               case GRADIENT:
                  var8 = new StudioDocument("Gradient_" + var1 + "x" + var2, var1, var0.variant == 3 ? 6 : var2, var3);
                  genGradient(var8, var0.variant, var7);
                  break;
               case FLAG:
                  var8 = new StudioDocument(
                     "Flag_" + var0.type.variants[var0.variant % var0.type.variants.length], Math.max(15, var1), Math.max(10, Math.min(var2, 24)), 1
                  );
                  genFlag(var8, var0.variant);
                  break;
               case LETTER:
               default:
                  String var9 = var0.customText != null && !var0.customText.trim().isEmpty()
                     ? var0.customText.trim()
                     : var0.type.variants[var0.variant % var0.type.variants.length];
                  var8 = genUnicodeText(var9, var5, var6, Math.max(1, Math.min(var4, 4)), Math.max(9, Math.min(18, var2)));
                  break;
               case PALETTE:
                  var8 = PaletteGenerator.buildPaletteBoard(var0.variant);
                  break;
               case AREA_PLAN:
                  var8 = AreaPlanner.buildPlannedBase(var0.variant);
            }

            return var8;
         } else {
            return WorldGenerators.build(var0, var1, var2, var3, var5, var6);
         }
      }
   }

   private static void genCircle(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3, boolean var4, int var5) {
      int var6 = var0.getWidth();
      int var7 = var0.getLength();
      double var8 = (var6 - 1) / 2.0;
      double var10 = (var7 - 1) / 2.0;
      double var12 = Math.max(1.0, var6 / 2.0 - 0.1);
      double var14 = Math.max(1.0, var7 / 2.0 - 0.1);

      for (int var16 = 0; var16 < var0.getHeight(); var16++) {
         for (int var17 = 0; var17 < var6; var17++) {
            for (int var18 = 0; var18 < var7; var18++) {
               double var19 = (var17 - var8) / var12;
               double var21 = (var18 - var10) / var14;
               double var23;
               if (var5 == 2) {
                  var23 = Math.max(Math.abs(var19), Math.max(Math.abs(var21), (Math.abs(var19) + Math.abs(var21)) * 0.72));
               } else if (var5 == 3) {
                  var23 = Math.min(Math.abs(var19), Math.abs(var21)) < 0.25 ? Math.max(Math.abs(var19), Math.abs(var21)) : 2.0;
               } else if (var5 == 4) {
                  var23 = Math.max(Math.abs(var19), Math.abs(var21) * 0.58 + Math.abs(var19) * 0.5);
               } else if (var5 == 5) {
                  double var25 = Math.atan2(var21, var19);
                  var23 = Math.hypot(var19, var21) / (0.72 + 0.28 * Math.cos(5.0 * var25));
               } else if (var5 == 6) {
                  var23 = Math.hypot(var19, var21 / 0.72);
               } else if (var5 == 7) {
                  var23 = Math.max(Math.abs(var19), Math.abs(var21));
               } else {
                  var23 = Math.sqrt(var19 * var19 + var21 * var21);
               }

               boolean var27 = false;
               if (var5 != 1 && var4) {
                  var27 = var23 <= 1.0 && var23 >= 1.0 - var3 / Math.max(var12, var14);
               } else {
                  var27 = var23 <= 1.0;
               }

               if (var27) {
                  var0.setBlockRaw(var17, var16, var18, var5 == 3 && var23 < 0.3 ? var2 : var1);
               }
            }
         }
      }
   }

   private static void genSphere(StudioDocument var0, BlockEntry var1, int var2, boolean var3, int var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      double var8 = (var5 - 1) / 2.0;
      double var10 = (var7 - 1) / 2.0;
      double var12 = var4 == 2 ? 0.0 : (var6 - 1) / 2.0;
      double var14 = Math.max(1.0, var5 / 2.0);
      double var16 = Math.max(1.0, var4 == 2 ? var6 - 1 : var6 / 2.0);
      double var18 = Math.max(1.0, var7 / 2.0);

      for (int var20 = 0; var20 < var6; var20++) {
         for (int var21 = 0; var21 < var5; var21++) {
            for (int var22 = 0; var22 < var7; var22++) {
               double var23 = (var21 - var8) / var14;
               double var25 = (var20 - var12) / var16;
               double var27 = (var22 - var10) / var18;
               if (var4 == 0) {
                  double var29 = Math.min(var14, Math.min(var16, var18));
                  var23 = (var21 - var8) / var29;
                  var25 = (var20 - var12) / var29;
                  var27 = (var22 - var10) / var29;
               }

               double var31 = var4 == 3 ? Math.abs(var23) + Math.abs(var25) + Math.abs(var27) : Math.sqrt(var23 * var23 + var25 * var25 + var27 * var27);
               if (var31 <= 1.0 && (!var3 || var31 >= 1.0 - var2 / Math.max(2.0, Math.min(var14, var16)))) {
                  var0.setBlockRaw(var21, var20, var22, var1);
               }
            }
         }
      }
   }

   private static void genDome(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3, boolean var4, int var5) {
      int var6 = var0.getWidth();
      int var7 = var0.getHeight();
      int var8 = var0.getLength();
      double var9 = (var6 - 1) / 2.0;
      double var11 = (var8 - 1) / 2.0;
      double var13 = Math.max(1.5, var6 / 2.0 - 0.1);
      double var15 = Math.max(1.5, var8 / 2.0 - 0.1);

      for (int var17 = 0; var17 < var7; var17++) {
         double var18 = var7 <= 1 ? 1.0 : (double)var17 / (var7 - 1);
         double var20;
         switch (Math.floorMod(var5, 9)) {
            case 1:
               var20 = Math.sin(Math.pow(1.0 - var18, 0.72) * Math.PI * 0.65) * 1.08;
               if (var18 > 0.72) {
                  var20 *= Math.max(0.0, (1.0 - var18) / 0.28);
               }
               break;
            case 2:
               var20 = 1.0 - var18;
               break;
            case 3:
               var20 = Math.pow(1.0 - var18, 2.0);
               break;
            case 4:
               var20 = Math.pow(1.0 - var18, 1.35) + (var18 < 0.2 ? (0.2 - var18) * 0.8 : 0.0);
               break;
            case 5:
               var20 = 1.0 - var18 * 0.85;
               break;
            case 6:
               var20 = Math.min(1.0, 0.45 + 1.2 * (1.0 - var18));
               break;
            case 7:
               var20 = Math.max(0.08, 1.0 - 0.23 * Math.floor(var18 * 4.0));
               break;
            case 8:
               var20 = var18 < 0.25 ? 1.0 : Math.sqrt(Math.max(0.0, 1.0 - Math.pow((var18 - 0.25) / 0.75, 2.0)));
               break;
            default:
               var20 = Math.sqrt(Math.max(0.0, 1.0 - var18 * var18));
         }

         for (int var22 = 0; var22 < var6; var22++) {
            for (int var23 = 0; var23 < var8; var23++) {
               double var24 = (var22 - var9) / var13;
               double var26 = (var23 - var11) / var15;
               double var28;
               if (var5 == 5) {
                  var28 = Math.min(Math.abs(var24), Math.abs(var26)) * 0.15 + Math.max(Math.abs(var24), Math.abs(var26)) * 0.85;
               } else {
                  var28 = Math.sqrt(var24 * var24 + var26 * var26);
               }

               double var30 = Math.max(0.0, var20 - var3 / Math.max(2.0, Math.min(var13, var15)) * 1.2);
               if (var28 <= var20 && (!var4 || var28 >= var30 || var17 == 0 && var5 == 5)) {
                  var0.setBlockRaw(var22, var17, var23, var17 != var7 - 1 && (var5 != 4 || var17 % 3 != 0 || !(var28 > var20 - 0.18)) ? var1 : var2);
               }
            }
         }
      }
   }

   private static void genRoof(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3) {
      int var4 = var0.getWidth();
      int var5 = var0.getHeight();
      int var6 = var0.getLength();

      for (int var7 = 0; var7 < var5; var7++) {
         double var8 = var5 <= 1 ? 1.0 : (double)var7 / (var5 - 1);

         for (int var10 = 0; var10 < var4; var10++) {
            for (int var11 = 0; var11 < var6; var11++) {
               boolean var12 = false;
               int var13 = (int)Math.round(var8 * ((Math.min(var4, var6) - 1) / 2.0));
               if (var3 == 0) {
                  int var14 = (int)Math.round(var8 * ((var4 - 1) / 2.0));
                  var12 = var10 == var14 || var10 == var4 - 1 - var14 || (var11 == 0 || var11 == var6 - 1) && var10 >= var14 && var10 <= var4 - 1 - var14;
               } else if (var3 == 1) {
                  int var18 = (int)Math.round(var8 * Math.min((var4 - 1) / 2.0, (var6 - 1) / 4.0));
                  var12 = var10 >= var18
                     && var10 <= var4 - 1 - var18
                     && var11 >= var13
                     && var11 <= var6 - 1 - var13
                     && (var10 == var18 || var10 == var4 - 1 - var18 || var11 == var13 || var11 == var6 - 1 - var13 || var7 == var5 - 1);
               } else if (var3 == 2) {
                  var12 = var10 >= var13
                     && var10 <= var4 - 1 - var13
                     && var11 >= var13
                     && var11 <= var6 - 1 - var13
                     && (var10 == var13 || var10 == var4 - 1 - var13 || var11 == var13 || var11 == var6 - 1 - var13);
               } else if (var3 == 3) {
                  int var19 = (int)Math.round((var8 < 0.5 ? var8 * 0.45 : 0.225 + (var8 - 0.5) * 0.55) * (var4 / 2.0));
                  var12 = var10 == var19 || var10 == var4 - 1 - var19 || (var11 == 0 || var11 == var6 - 1) && var10 >= var19 && var10 <= var4 - 1 - var19;
               } else if (var3 == 4) {
                  int var20 = (int)Math.round(Math.pow(var8, 1.3) * (Math.min(var4, var6) / 2.0));
                  var12 = var10 >= var20
                     && var10 <= var4 - 1 - var20
                     && var11 >= var20
                     && var11 <= var6 - 1 - var20
                     && (var10 == var20 || var10 == var4 - 1 - var20 || var11 == var20 || var11 == var6 - 1 - var20 || var7 == 0);
               } else if (var3 == 6) {
                  double var21 = 2.0 * var10 / (var4 - 1) - 1.0;
                  int var16 = (int)Math.round((var5 - 1) * Math.sqrt(Math.max(0.0, 1.0 - var21 * var21)));
                  var12 = var7 == var16 || (var11 == 0 || var11 == var6 - 1) && var7 <= var16;
               } else if (var3 == 7) {
                  var12 = var7 == 0 || var7 <= Math.max(1, var5 / 5) && (var10 == 0 || var10 == var4 - 1 || var11 == 0 || var11 == var6 - 1);
               } else if (var3 == 8) {
                  double var22 = Math.max(Math.abs(2.0 * var10 / (var4 - 1) - 1.0), Math.abs(2.0 * var11 / (var6 - 1) - 1.0));
                  int var25 = (int)Math.round((var5 - 1) * Math.pow(1.0 - var22, 0.65));
                  var12 = var7 == var25;
               } else if (var3 == 9) {
                  double var23 = Math.max(Math.abs(2.0 * var10 / (var4 - 1) - 1.0), Math.abs(2.0 * var11 / (var6 - 1) - 1.0));
                  int var26 = (int)Math.round((var5 - 1) * Math.floor((1.0 - var23) * 4.0) / 4.0);
                  var12 = var7 == var26;
               } else {
                  int var24 = Math.max(4, var4 / 3);
                  int var15 = var10 % var24;
                  int var27 = (int)Math.round((double)var15 / var24 * (var5 - 1));
                  var12 = var7 == var27 || var15 == 0 && var7 <= var27;
               }

               if (var12) {
                  var0.setBlockRaw(var10, var7, var11, var7 != 0 && var7 != var5 - 1 ? var1 : var2);
               }
            }
         }
      }
   }

   private static void genSpiral(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3) {
      int var4 = var0.getWidth();
      int var5 = var0.getHeight();
      int var6 = var4 / 2;
      int var7 = var4 / 2;
      int var8 = Math.max(3, var4 / 2 - 1);
      double var9 = var3 == 1 ? -1.0 : 1.0;

      for (int var11 = 0; var11 < var5; var11++) {
         if (var3 == 2) {
            var0.setBlockRaw(var6, var11, var7, var2);
            var0.setBlockRaw(var6 + 1, var11, var7, var2);
            var0.setBlockRaw(var6, var11, var7 + 1, var2);
         } else {
            var0.setBlockRaw(var6, var11, var7, var1);
         }

         double var12 = var11 * 0.42 * var9;

         for (int var14 = 1; var14 <= var8; var14++) {
            int var15 = var6 + (int)Math.round(Math.cos(var12) * var14);
            int var16 = var7 + (int)Math.round(Math.sin(var12) * var14);
            var0.setBlockRaw(var15, var11, var16, var14 == var8 ? var2 : var1);
            if (var3 == 3) {
               int var17 = var6 + (int)Math.round(Math.cos(var12 + Math.PI) * var14);
               int var18 = var7 + (int)Math.round(Math.sin(var12 + Math.PI) * var14);
               var0.setBlockRaw(var17, var11, var18, var14 == var8 ? var2 : var1);
            }
         }
      }
   }

   private static void genTree(StudioDocument var0, int var1, Random var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      int var5 = var3 / 2;
      int var6 = var3 / 2;
      BlockEntry var7 = BlockEntry.parse(var1 == 1 ? "minecraft:log:1" : (var1 == 2 ? "minecraft:log:1" : (var1 == 4 ? "minecraft:log:3" : "minecraft:log:0")));
      BlockEntry var8 = BlockEntry.parse(
         var1 == 1 ? "minecraft:leaves:1" : (var1 == 2 ? "minecraft:stained_glass:6" : (var1 == 4 ? "minecraft:leaves:3" : "minecraft:leaves:0"))
      );
      int var9 = Math.max(4, var4 / 2);
      if (var1 == 4) {
         double var25 = var5;
         double var28 = var6;

         for (int var33 = 0; var33 < var4 - 2; var33++) {
            var0.setBlockRaw((int)var25, var33, (int)var28, var7);
            var25 += 0.12;
         }

         int var34 = (int)var25;
         int var37 = (int)var28;
         int var16 = var4 - 2;

         for (int var38 = 0; var38 < 6; var38++) {
            double var18 = var38 * Math.PI / 3.0;

            for (int var20 = 1; var20 <= Math.max(3, var3 / 3); var20++) {
               var0.setBlockRaw(
                  var34 + (int)Math.round(Math.cos(var18) * var20), var16 - (var20 > 3 ? 1 : 0), var37 + (int)Math.round(Math.sin(var18) * var20), var8
               );
            }
         }
      } else {
         for (int var10 = 0; var10 < var9 + 2 && var10 < var4; var10++) {
            var0.setBlockRaw(var5, var10, var6, var7);
            if (var1 == 5) {
               var0.setBlockRaw(var5 + 1, var10, var6, var7);
               var0.setBlockRaw(var5, var10, var6 + 1, var7);
               var0.setBlockRaw(var5 + 1, var10, var6 + 1, var7);
            }
         }

         if (var1 == 1) {
            for (int var23 = 3; var23 < var4; var23++) {
               double var11 = (double)(var23 - 3) / Math.max(1, var4 - 3);
               int var13 = Math.max(0, (int)Math.round((1.0 - var11) * (var3 / 2.2)));
               if (var23 % 2 == 0) {
                  var13 = Math.max(0, var13 - 1);
               }

               for (int var14 = -var13; var14 <= var13; var14++) {
                  for (int var15 = -var13; var15 <= var13; var15++) {
                     if (var14 * var14 + var15 * var15 <= var13 * var13 + 1) {
                        var0.setBlockRaw(var5 + var14, var23, var6 + var15, var8);
                     }
                  }
               }
            }
         } else {
            int var24 = var9 + Math.max(1, (var4 - var9) / 3);
            int var26 = Math.max(3, var3 / 2 - 2);

            for (int var12 = Math.max(2, var24 - var26); var12 < var4; var12++) {
               for (int var29 = 0; var29 < var3; var29++) {
                  for (int var31 = 0; var31 < var3; var31++) {
                     double var35 = (double)(var29 - var5) / var26;
                     double var17 = (var12 - var24) / Math.max(2.0, var26 * 0.72);
                     double var19 = (double)(var31 - var6) / var26;
                     double var21 = var35 * var35 + var17 * var17 + var19 * var19;
                     if (var21 <= 1.0 - var2.nextDouble() * 0.18) {
                        var0.setBlockRaw(var29, var12, var31, var8);
                     }
                  }
               }
            }

            if (var1 == 3) {
               for (int var27 = 1; var27 < var3 - 1; var27++) {
                  for (int var30 = 1; var30 < var3 - 1; var30++) {
                     if (var0.getBlock(var27, var24, var30).equals(var8) && var2.nextInt(4) == 0) {
                        int var32 = 2 + var2.nextInt(Math.max(2, var24 - 2));

                        for (int var36 = 1; var36 <= var32; var36++) {
                           if (var24 - var36 >= 1) {
                              var0.setBlockRaw(var27, var24 - var36, var30, var8);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void genMushroom(StudioDocument var0, int var1, Random var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      int var5 = var3 / 2;
      int var6 = var3 / 2;
      BlockEntry var7 = BlockEntry.parse("minecraft:quartz_block");
      BlockEntry var8 = BlockEntry.parse(
         var1 == 1 ? "minecraft:stained_hardened_clay:12" : (var1 == 2 ? "minecraft:glowstone" : "minecraft:stained_hardened_clay:14")
      );
      BlockEntry var9 = BlockEntry.parse("minecraft:snow");
      int var10 = var1 == 3 ? 3 : 1;

      for (int var11 = 0; var11 < var10; var11++) {
         int var12 = var5 + (var10 == 1 ? 0 : (var11 - 1) * Math.max(3, var3 / 4));
         int var13 = var6 + (var10 == 1 ? 0 : (var11 % 2 == 0 ? -1 : 2));
         int var14 = Math.max(4, var4 - 4 - (var10 == 1 ? 0 : var11 * 2));
         int var15 = Math.max(3, var3 / (var10 == 1 ? 2 : 4) - 1);

         for (int var16 = 0; var16 < var14; var16++) {
            var0.setBlockRaw(var12, var16, var13, var7);
         }

         for (int var21 = -var15; var21 <= var15; var21++) {
            for (int var17 = -var15; var17 <= var15; var17++) {
               for (int var18 = 0; var18 <= var15 / 2 + 1; var18++) {
                  double var19 = Math.sqrt(var21 * var21 + var17 * var17) / var15 + var18 / (var15 * 0.9);
                  if (var19 <= 1.15 && var19 >= 0.72) {
                     var0.setBlockRaw(var12 + var21, var14 - 1 + var18, var13 + var17, var1 == 0 && var2.nextInt(6) == 0 ? var9 : var8);
                  }
               }
            }
         }
      }
   }

   private static void genRock(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3, Random var4) {
      int var5 = var0.getWidth();
      int var6 = var0.getHeight();
      int var7 = var0.getLength();
      double var8 = (var5 - 1) / 2.0;
      double var10 = (var7 - 1) / 2.0;

      for (int var12 = 0; var12 < var6; var12++) {
         double var13 = var6 <= 1 ? 0.0 : (double)var12 / (var6 - 1);

         for (int var15 = 0; var15 < var5; var15++) {
            for (int var16 = 0; var16 < var7; var16++) {
               double var17 = (var15 - var8) / (var5 / 2.0);
               double var19 = (var16 - var10) / (var7 / 2.0);
               double var21 = Math.sqrt(var17 * var17 + var19 * var19);
               double var23 = (var4.nextDouble() - 0.5) * 0.16;
               boolean var25 = false;
               if (var3 == 1) {
                  double var26 = (double)var12 / var6;
                  var25 = var21 < 0.95 && var26 < 1.0 - Math.abs(var17) * 0.45 && (!(Math.abs(var17) < 0.38) || !(var26 < 0.55));
               } else if (var3 == 2) {
                  var25 = var21 < Math.pow(1.0 - var13, 1.35) + var23;
               } else if (var3 == 4) {
                  var25 = var21 < 1.05 - var13 * 0.85 + var23;
               } else {
                  var25 = var21 < Math.sin((1.0 - var13 * 0.88) * Math.PI * 0.6) + var23;
               }

               if (var25) {
                  var0.setBlockRaw(var15, var12, var16, var4.nextInt(4) == 0 ? var2 : var1);
               }
            }
         }
      }
   }

   private static void genFloor(StudioDocument var0, BlockEntry var1, BlockEntry var2, int var3) {
      int var4 = var0.getWidth();
      int var5 = var0.getLength();
      int var6 = var4 / 2;
      int var7 = var5 / 2;

      for (int var8 = 0; var8 < var4; var8++) {
         for (int var9 = 0; var9 < var5; var9++) {
            boolean var10;
            switch (var3 % 12) {
               case 1:
                  var10 = (var8 + var9) / 2 % 2 == 0;
                  break;
               case 2:
                  var10 = var8 == 0
                     || var9 == 0
                     || var8 == var4 - 1
                     || var9 == var5 - 1
                     || var8 == 2 && var9 >= 2 && var9 <= var5 - 3
                     || var9 == 2 && var8 >= 2 && var8 <= var4 - 3;
                  break;
               case 3:
                  var10 = var8 % 4 == 0 && var9 % 4 != 2 || var9 % 4 == 0 && var8 % 4 != 2;
                  break;
               case 4:
                  var10 = var8 % 5 == 2 || var9 % 5 == 2;
                  break;
               case 5:
                  var10 = (int)Math.sqrt((var8 - var6) * (var8 - var6) + (var9 - var7) * (var9 - var7)) % 2 == 0;
                  break;
               case 6:
                  var10 = var9 % 2 == 0 ? var8 % 4 == 0 : (var8 + 2) % 4 == 0;
                  break;
               case 7:
                  var10 = var8 % 3 == 0;
                  break;
               case 8:
                  var10 = (Math.abs(var8 - var6) + Math.abs(var9 - var7)) % 4 < 2;
                  break;
               case 9:
                  var10 = var8 % 4 == 0 || var9 % 4 == 0;
                  break;
               case 10:
                  var10 = (var8 + Math.abs(var9 - var7)) % 4 == 0;
                  break;
               case 11:
                  var10 = Math.min(Math.min(var8, var4 - 1 - var8), Math.min(var9, var5 - 1 - var9)) % 2 == 0;
                  break;
               default:
                  var10 = (var8 + var9) % 2 == 0;
            }

            var0.setBlockRaw(var8, 0, var9, var10 ? var1 : var2);
         }
      }
   }

   private static void genGradient(StudioDocument var0, int var1, Random var2) {
      BlockEntry[] var3 = new BlockEntry[]{
         BlockEntry.parse("minecraft:obsidian"),
         BlockEntry.parse("minecraft:coal_block"),
         BlockEntry.parse("minecraft:stonebrick"),
         BlockEntry.parse("minecraft:cobblestone"),
         BlockEntry.parse("minecraft:quartz_block"),
         BlockEntry.parse("minecraft:snow")
      };
      if (var1 == 3) {
         BlockEntry[] var14 = new BlockEntry[]{
            BlockEntry.parse("minecraft:stained_glass:10"),
            BlockEntry.parse("minecraft:stained_glass:2"),
            BlockEntry.parse("minecraft:stained_glass:6"),
            BlockEntry.parse("minecraft:stained_glass:3"),
            BlockEntry.parse("minecraft:stained_glass:0")
         };

         for (int var15 = 0; var15 < var0.getHeight(); var15++) {
            BlockEntry var16 = var14[var15 % var14.length];

            for (int var17 = 0; var17 < var0.getWidth(); var17++) {
               for (int var18 = 0; var18 < var0.getLength(); var18++) {
                  var0.setBlockRaw(var17, var15, var18, var15 == 0 ? BlockEntry.parse("minecraft:glowstone") : var16);
               }
            }
         }
      } else {
         int var4 = var0.getWidth();
         int var5 = var0.getHeight();

         for (int var6 = 0; var6 < var5; var6++) {
            for (int var7 = 0; var7 < var4; var7++) {
               double var8;
               if (var1 == 1) {
                  double var10 = (var7 - var4 / 2.0) / (var4 / 2.0);
                  double var12 = (var6 - var5 / 2.0) / (var5 / 2.0);
                  var8 = Math.min(1.0, Math.sqrt(var10 * var10 + var12 * var12));
               } else if (var1 == 2) {
                  var8 = ((double)var7 / var4 + (double)var6 / var5) * 0.5;
               } else {
                  var8 = (double)var6 / Math.max(1, var5 - 1);
               }

               int var19 = Math.max(0, Math.min(var3.length - 1, (int)Math.round(var8 * (var3.length - 1) + (var2.nextDouble() - 0.5) * 0.6)));
               var0.setBlockRaw(var7, var6, 0, var3[var19]);
            }
         }
      }
   }

   private static void genFlag(StudioDocument var0, int var1) {
      int var2 = var0.getWidth();
      int var3 = var0.getHeight();

      for (int var4 = 0; var4 < var3; var4++) {
         for (int var5 = 0; var5 < var2; var5++) {
            BlockEntry var6;
            switch (var1 % 7) {
               case 0:
                  var6 = BlockEntry.parse(var4 < var3 / 2 ? "minecraft:wool:4" : "minecraft:wool:3");
                  break;
               case 1:
                  double var7 = Math.atan2(var4 - var3 / 2.0, var5 - var2 / 2.0);
                  double var9 = Math.hypot((var5 - var2 / 2.0) / (var2 * 0.25), (var4 - var3 / 2.0) / (var3 * 0.35));
                  var6 = BlockEntry.parse(Math.abs(var9 - 1.0) < 0.22 && (int)Math.round(var7 * 2.0) % 2 == 0 ? "minecraft:wool:4" : "minecraft:wool:11");
                  break;
               case 2:
                  double var11 = Math.hypot(var5 - var2 / 2.0, var4 - var3 / 2.0);
                  var6 = BlockEntry.parse(var11 < var3 * 0.3 ? "minecraft:wool:14" : "minecraft:wool:0");
                  break;
               case 3:
                  boolean var13 = var5 < var2 * 0.4 && var4 >= var3 * 0.45;
                  var6 = BlockEntry.parse(
                     var13 ? ((var5 + var4) % 2 == 0 ? "minecraft:wool:11" : "minecraft:wool:0") : (var4 % 2 == 0 ? "minecraft:wool:14" : "minecraft:wool:0")
                  );
                  break;
               case 4:
                  var6 = BlockEntry.parse(var4 < var3 / 3 ? "minecraft:wool:4" : (var4 < 2 * var3 / 3 ? "minecraft:wool:14" : "minecraft:wool:15"));
                  break;
               case 5:
                  var6 = BlockEntry.parse(Math.abs(var5 - var2 / 3) > 1 && Math.abs(var4 - var3 / 2) > 1 ? "minecraft:wool:3" : "minecraft:wool:4");
                  break;
               default:
                  var6 = BlockEntry.parse(var5 < var2 / 3 ? "minecraft:wool:11" : (var5 < 2 * var2 / 3 ? "minecraft:wool:0" : "minecraft:wool:14"));
            }

            var0.setBlockRaw(var5, var4, 0, var6);
         }
      }
   }

   private static void genText(StudioDocument var0, String var1, BlockEntry var2, BlockEntry var3) {
      byte var4 = 1;

      for (int var5 = 0; var5 < var1.length(); var5++) {
         String[] var6 = glyph(var1.charAt(var5));

         for (int var7 = 0; var7 < var6.length; var7++) {
            for (int var8 = 0; var8 < var6[var7].length(); var8++) {
               if (var6[var7].charAt(var8) == '#') {
                  for (int var9 = 0; var9 < var0.getLength(); var9++) {
                     var0.setBlockRaw(var4 + var8, 7 - var7, var9, var9 == 0 ? var2 : var3);
                  }
               }
            }
         }

         var4 += 6;
      }
   }

   private static String[] glyph(char var0) {
      switch (Character.toUpperCase(var0)) {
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

   private static StudioDocument genUnicodeText(String var0, BlockEntry var1, BlockEntry var2, int var3, int var4) {
      try {
         Font var5 = new Font("SansSerif", 1, var4);
         BufferedImage var19 = new BufferedImage(1, 1, 2);
         Graphics2D var20 = var19.createGraphics();
         var20.setFont(var5);
         FontMetrics var8 = var20.getFontMetrics();
         int var9 = Math.max(6, Math.min(96, var8.stringWidth(var0) + 4));
         int var10 = Math.max(8, Math.min(28, var8.getHeight() + 2));
         var20.dispose();
         BufferedImage var11 = new BufferedImage(var9, var10, 2);
         Graphics2D var12 = var11.createGraphics();
         var12.setFont(var5);
         var12.setColor(Color.WHITE);
         var12.drawString(var0, 2, var8.getAscent() + 1);
         var12.dispose();
         StudioDocument var13 = new StudioDocument("Text_" + var0.replaceAll("\\s+", "_"), var9, var10, var3);

         for (int var14 = 0; var14 < var10; var14++) {
            for (int var15 = 0; var15 < var9; var15++) {
               int var16 = var11.getRGB(var15, var14) >>> 24 & 0xFF;
               if (var16 >= 96) {
                  for (int var17 = 0; var17 < var3; var17++) {
                     var13.setBlockRaw(var15, var10 - 1 - var14, var17, var17 == 0 ? var1 : var2);
                  }
               }
            }
         }

         return var13;
      } catch (Throwable var18) {
         int var6 = Math.max(8, var0.length() * 6 + 2);
         StudioDocument var7 = new StudioDocument("Text", var6, 9, var3);
         genText(var7, var0, var1, var2);
         return var7;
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
