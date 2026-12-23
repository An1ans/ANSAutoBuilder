package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Arrays;

public final class Terraformer {
   private Terraformer() {
   }

   private static BlockEntry b(String var0) {
      return BlockEntry.parse("minecraft:" + var0);
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static double clamp(double var0, double var2, double var4) {
      return Math.max(var2, Math.min(var4, var0));
   }

   private static double smooth(double var0) {
      var0 = clamp(var0, 0.0, 1.0);
      return var0 * var0 * (3.0 - 2.0 * var0);
   }

   private static double hash(int var0, int var1, int var2, int var3) {
      long var4 = var0 * 2654435761L ^ var1 * 2246822519L ^ var2 * 3266489917L ^ var3 * 668265263L;
      var4 ^= var4 >>> 33;
      var4 *= -49064778989728563L;
      var4 ^= var4 >>> 33;
      var4 *= -4265267296055464877L;
      var4 ^= var4 >>> 33;
      return (var4 >>> 11) * 1.110223E-16F * 2.0 - 1.0;
   }

   private static double lerp(double var0, double var2, double var4) {
      return var0 + (var2 - var0) * var4;
   }

   private static double noise(double var0, double var2, int var4) {
      int var5 = (int)Math.floor(var0);
      int var6 = (int)Math.floor(var2);
      double var7 = smooth(var0 - var5);
      double var9 = smooth(var2 - var6);
      return lerp(
         lerp(hash(var5, 0, var6, var4), hash(var5 + 1, 0, var6, var4), var7),
         lerp(hash(var5, 0, var6 + 1, var4), hash(var5 + 1, 0, var6 + 1, var4), var7),
         var9
      );
   }

   private static double fbm(double var0, double var2, int var4) {
      return noise(var0 * 2.0, var2 * 2.0, var4) * 0.5
         + noise(var0 * 5.0, var2 * 5.0, var4 + 113) * 0.27
         + noise(var0 * 11.0, var2 * 11.0, var4 + 251) * 0.15
         + noise(var0 * 23.0, var2 * 23.0, var4 + 509) * 0.08;
   }

   private static double riverCentre(double var0, int var2) {
      return 0.5 + 0.21 * Math.sin(var0 * Math.PI * 2.0 + var2 * 0.021) + 0.055 * Math.sin(var0 * Math.PI * 4.0 + var2 * 0.037);
   }

   private static double caveCentre(double var0, int var2) {
      return 0.5 + 0.18 * Math.sin(var0 * Math.PI * 2.0 + var2 * 0.059);
   }

   private static double caveY(double var0, int var2) {
      return 0.32 + 0.055 * Math.sin(var0 * Math.PI * 4.0 + var2 * 0.017);
   }

   private static void putColumn(StudioDocument var0, int var1, int var2, int var3, int var4, Terraformer.Materials var5, boolean var6) {
      for (int var7 = var3; var7 <= var4; var7++) {
         var0.setBlockRaw(var1, var7, var2, var7 == var4 ? (var6 ? var5.bank : var5.surface) : (var7 >= var4 - 3 ? var5.soil : var5.rock));
      }
   }

   public static StudioDocument generate(Terraformer.Shape var0, int var1, int var2, int var3, Terraformer.Params var4) {
      if (var0 != null && var4 != null && var1 >= 8 && var2 >= 8 && var3 >= 8) {
         StudioDocument var5 = new StudioDocument("Terra_" + var0.name() + "_" + var4.seed, var1, var2, var3);
         Terraformer.Materials var6 = new Terraformer.Materials(var4);
         int var7 = clamp(var4.sea, 1, var2 - 2);
         double var8 = clamp((double)var4.strength / Math.max(12, var2), 0.08, 0.8);

         for (int var10 = 0; var10 < var3; var10++) {
            for (int var11 = 0; var11 < var1; var11++) {
               double var12 = (var11 + 0.5) / var1;
               double var14 = (var10 + 0.5) / var3;
               double var16 = fbm(var12, var14, var4.seed);
               double var18 = Math.abs(var12 - riverCentre(var14, var4.seed));
               double var20 = var7 + 2;
               double var22 = var20 + var16 * var4.strength;
               double var24 = 0.0;
               double var26 = var7;
               boolean var28 = false;
               boolean var29 = false;
               switch (var0) {
                  case PLAINS:
                     var22 = var20 + var16 * var4.strength * 0.45;
                     break;
                  case MOUNTAINS:
                     var22 = var2 * (0.25 + 0.61 * Math.abs(noise(var12 * 3.0, var14 * 3.0, var4.seed)) + 0.18 * var16) + var4.strength * 0.3;
                     break;
                  case RIVER:
                     var22 = var7 - 2 + smooth((var18 - 0.06) / 0.13) * (4.0 + var4.strength * 0.55) + var16 * var4.strength * 0.24 * smooth(var18 / 0.12);
                     var28 = var18 < 0.13;
                     var29 = var18 < 0.15;
                     break;
                  case VALLEY:
                     var22 = var7 - 1 + smooth(var18 / 0.3) * var2 * 0.62 + var16 * var4.strength * 0.4;
                     var28 = var18 < 0.095;
                     var29 = var18 < 0.12;
                     break;
                  case CAVES:
                     var22 = Math.max(var2 * 0.69, var20) + var16 * var4.strength * 0.25;
                     break;
                  case TERRACES:
                     var22 = var7 + var2 * 0.57 * (1.0 - Math.min(1.0, Math.hypot(var12 - 0.5, var14 - 0.5) * 1.6)) + var16 * var4.strength * 0.8;
                     var22 = Math.floor(var22 / var4.terrace) * var4.terrace;
                     break;
                  case ISLANDS:
                     double var30 = Math.hypot((var12 - 0.35) * 1.1, (var14 - 0.44) * 1.05);
                     double var32 = Math.hypot((var12 - 0.76) * 1.1, (var14 - 0.67) * 1.1);
                     double var34 = Math.max(0.3 - var30, 0.18 - var32) + 0.045 * var16;
                     if (var34 <= 0.0) {
                        continue;
                     }

                     var22 = var2 * (0.6 + var16 * 0.1) + Math.min(var2 * 0.17, var34 * var2 * 0.48);
                     var24 = var22 - Math.max(1.0, var2 * 0.51 * smooth(var34 / 0.3));
                     break;
                  case WATERFALL:
                     double var36 = Math.max((double)(var7 + 3), var2 * 0.75);
                     double var38 = var7 - 1;
                     double var40 = var14 < 0.48 ? var36 : var38 + smooth(var18 / 0.3) * var2 * 0.17;
                     var26 = var14 < 0.48 ? var36 - 1.0 : var7;
                     var22 = var40 + (var18 < 0.085 ? -3.0 : var16 * var4.strength * 0.25 + 2.0);
                     if (var14 >= 0.48 && var14 < 0.48 + Math.max(1.0 / var3, 0.018) && var18 < 0.075) {
                        var22 = var7 - 3;
                        var26 = var36 - 1.0;
                     }

                     var28 = var18 < 0.13;
                     var29 = var18 < 0.16;
               }

               int var43 = clamp((int)Math.round(var24), 0, var2 - 1);
               int var31 = clamp((int)Math.round(var22), var43, var2 - 1);
               if (var0 == Terraformer.Shape.ISLANDS) {
                  var43 = Math.max(1, var43);
               }

               putColumn(var5, var11, var10, var43, var31, var6, var29 && var31 <= var7 + 2);
               if (var28) {
                  for (int var44 = var31 + 1; var44 <= Math.min(var2 - 1, (int)var26); var44++) {
                     var5.setBlockRaw(var11, var44, var10, var6.water);
                  }
               }

               if (var0 == Terraformer.Shape.CAVES) {
                  double var45 = (var12 - caveCentre(var14, var4.seed)) / 0.1;
                  double var46 = caveY(var14, var4.seed) * var2;

                  for (int var47 = 1; var47 <= var31 - 2; var47++) {
                     double var37 = (var47 - var46) / Math.max(2.0, var2 * 0.14);
                     double var39 = Math.pow((var12 - 0.73) / 0.12, 2.0)
                        + Math.pow((var14 - 0.53) / 0.17, 2.0)
                        + Math.pow((var47 - var2 * 0.34) / Math.max(2.0, var2 * 0.14), 2.0);
                     if (var45 * var45 + var37 * var37 < 1.0 + var8 * var16 * 0.2 || var39 < 1.0) {
                        var5.setBlockRaw(var11, var47, var10, BlockEntry.AIR);
                     }
                  }
               }
            }
         }

         return var5;
      } else {
         throw new IllegalArgumentException("Терра: осі від 8 блоків");
      }
   }

   private static boolean terrain(BlockEntry var0) {
      if (var0.isAir()) {
         return false;
      } else {
         String var1 = var0.registryName;
         return var1.equals("minecraft:grass")
            || var1.equals("minecraft:dirt")
            || var1.equals("minecraft:stone")
            || var1.equals("minecraft:cobblestone")
            || var1.equals("minecraft:sand")
            || var1.equals("minecraft:sandstone")
            || var1.equals("minecraft:gravel")
            || var1.equals("minecraft:snow")
            || var1.equals("minecraft:snow_layer")
            || var1.equals("minecraft:obsidian")
            || var1.equals("minecraft:hardened_clay")
            || var1.equals("minecraft:stained_hardened_clay")
            || var1.equals("minecraft:clay")
            || var1.equals("minecraft:netherrack")
            || var1.equals("minecraft:end_stone");
      }
   }

   private static boolean fluid(BlockEntry var0) {
      return var0.registryName.equals("minecraft:water") || var0.registryName.equals("minecraft:flowing_water");
   }

   private static boolean editable(StudioDocument var0, BlockEntry var1) {
      return var1.isAir() || !var0.layerLocked[StudioDocument.materialGroup(var1)];
   }

   private static void write(StudioDocument var0, StudioDocument var1, int var2, int var3, int var4, BlockEntry var5) {
      BlockEntry var6 = var0.getBlock(var2, var3, var4);
      if (!var6.equals(var5) && editable(var0, var6) && editable(var0, var5)) {
         var1.setBlockRaw(var2, var3, var4, var5);
      }
   }

   public static StudioDocument edit(StudioDocument var0, Terraformer.Edit var1, Terraformer.Params var2) {
      if (var0 != null && var1 != null && var2 != null && var0.hasSelection) {
         int var3 = var0.selMinX;
         int var4 = var0.selMinY;
         int var5 = var0.selMinZ;
         int var6 = var0.selMaxX;
         int var7 = var0.selMaxY;
         int var8 = var0.selMaxZ;
         if (var0.inBounds(var3, var4, var5) && var0.inBounds(var6, var7, var8) && var6 >= var3 && var7 >= var4 && var8 >= var5) {
            StudioDocument var9 = new StudioDocument(var0.getName(), var0.getWidth(), var0.getHeight(), var0.getLength());
            var9.restoreSnapshot(var0.createSnapshot());
            Terraformer.Materials var10 = new Terraformer.Materials(var2);
            int var11 = var6 - var3 + 1;
            int var12 = var8 - var5 + 1;
            int var13 = var7 - var4 + 1;
            int[] var14 = new int[var11 * var12];
            Arrays.fill(var14, var4 - 1);

            for (int var15 = var5; var15 <= var8; var15++) {
               for (int var16 = var3; var16 <= var6; var16++) {
                  int var17 = (var15 - var5) * var11 + var16 - var3;

                  for (int var18 = var7; var18 >= var4; var18--) {
                     BlockEntry var19 = var0.getBlock(var16, var18, var15);
                     if (!var19.isAir() && !fluid(var19)) {
                        var14[var17] = terrain(var19) ? var18 : -1000;
                        break;
                     }
                  }
               }
            }

            for (int var33 = var5; var33 <= var8; var33++) {
               for (int var34 = var3; var34 <= var6; var34++) {
                  int var35 = (var33 - var5) * var11 + var34 - var3;
                  int var36 = var14[var35];
                  double var37 = (var34 - var3 + 0.5) / var11;
                  double var21 = (var33 - var5 + 0.5) / var12;
                  double var23 = Math.abs(var37 - riverCentre(var21, var2.seed));
                  if (var1 == Terraformer.Edit.FOUNDATION) {
                     int var40 = -1;

                     for (int var46 = var4; var46 <= var7; var46++) {
                        if (!var0.getBlock(var34, var46, var33).isAir() && !fluid(var0.getBlock(var34, var46, var33))) {
                           var40 = var46;
                           break;
                        }
                     }

                     if (var40 >= 0) {
                        for (int var47 = var4; var47 < var40; var47++) {
                           if (var0.getBlock(var34, var47, var33).isAir()) {
                              write(var0, var9, var34, var47, var33, var10.rock);
                           }
                        }
                     }
                  } else if (var1 == Terraformer.Edit.CAVE) {
                     double var39 = (var37 - caveCentre(var21, var2.seed)) / 0.13;
                     double var50 = var4 + var13 * 0.45;

                     for (int var51 = var4 + 1; var51 < var7; var51++) {
                        if (var39 * var39 + Math.pow((var51 - var50) / Math.max(1.0, var13 * 0.24), 2.0) < 1.0 && terrain(var0.getBlock(var34, var51, var33))) {
                           write(var0, var9, var34, var51, var33, BlockEntry.AIR);
                        }
                     }
                  } else if (var36 >= var4) {
                     int var25 = var36;
                     switch (var1) {
                        case RAISE:
                           var25 = var36 + var2.strength;
                           break;
                        case LOWER:
                           var25 = var36 - var2.strength;
                           break;
                        case SMOOTH:
                           int var26 = 0;
                           int var27 = 0;

                           for (int var28 = -1; var28 <= 1; var28++) {
                              for (int var29 = -1; var29 <= 1; var29++) {
                                 int var30 = var34 - var3 + var29;
                                 int var31 = var33 - var5 + var28;
                                 if (var30 >= 0 && var30 < var11 && var31 >= 0 && var31 < var12) {
                                    int var32 = var14[var31 * var11 + var30];
                                    if (var32 >= var4) {
                                       var26 += var32;
                                       var27++;
                                    }
                                 }
                              }
                           }

                           if (var27 > 0) {
                              var25 = var36 + clamp(Math.round((float)var26 / var27) - var36, -var2.strength, var2.strength);
                           }
                           break;
                        case TERRACE:
                           var25 = var4 + (var36 - var4) / var2.terrace * var2.terrace;
                           break;
                        case RIVER:
                           if (var23 > 0.16) {
                              continue;
                           }

                           var25 = var36 - (int)Math.round(var2.strength * (1.0 - smooth(var23 / 0.16)));
                     }

                     var25 = clamp(var25, var4, var7);
                     if (var25 < var36) {
                        for (int var41 = var36; var41 > var25; var41--) {
                           BlockEntry var48 = var0.getBlock(var34, var41, var33);
                           if (!var48.isAir() && (!terrain(var48) || !editable(var0, var48))) {
                              var25 = var41;
                              break;
                           }

                           if (terrain(var48)) {
                              write(var0, var9, var34, var41, var33, BlockEntry.AIR);
                           }
                        }

                        BlockEntry var42 = var0.getBlock(var34, var25, var33);
                        if (terrain(var42)) {
                           write(var0, var9, var34, var25, var33, var1 == Terraformer.Edit.RIVER ? var10.bank : var10.surface);
                        }
                     } else if (var25 > var36) {
                        if (!editable(var0, var0.getBlock(var34, var36, var33)) || !editable(var0, var10.soil) || !editable(var0, var10.surface)) {
                           continue;
                        }

                        for (int var43 = var36 + 1; var43 <= var25; var43++) {
                           if (!var0.getBlock(var34, var43, var33).isAir()) {
                              var25 = var43 - 1;
                              break;
                           }
                        }

                        if (var25 > var36) {
                           write(var0, var9, var34, var36, var33, var10.soil);

                           for (int var44 = var36 + 1; var44 <= var25; var44++) {
                              write(var0, var9, var34, var44, var33, var44 == var25 ? var10.surface : var10.soil);
                           }
                        }
                     }

                     if (var1 == Terraformer.Edit.RIVER && var23 < 0.11) {
                        for (int var45 = var25 + 1; var45 <= Math.min(var7, var2.sea) && var9.getBlock(var34, var45, var33).isAir(); var45++) {
                           BlockEntry var49 = var0.getBlock(var34, var45, var33);
                           if (!var49.isAir() && (!terrain(var49) || !editable(var0, var49))) {
                              break;
                           }

                           write(var0, var9, var34, var45, var33, var10.water);
                        }
                     }
                  }
               }
            }

            return var9;
         } else {
            throw new IllegalArgumentException("Некоректна область");
         }
      } else {
         throw new IllegalArgumentException("Спочатку виберіть область у редакторі");
      }
   }

   public static enum Edit {
      RAISE("Підняти"),
      LOWER("Опустити"),
      SMOOTH("Згладити"),
      TERRACE("Терасувати"),
      RIVER("Прорізати річку"),
      CAVE("Прорізати печеру"),
      FOUNDATION("Підґрунтя під будови");

      public final String label;

      private Edit(String nullxx) {
         this.label = nullxx;
      }
   }

   private static class Materials {
      final BlockEntry surface;
      final BlockEntry soil;
      final BlockEntry rock;
      final BlockEntry bank;
      final BlockEntry water;

      Materials(Terraformer.Params var1) {
         this.surface = Terraformer.b(var1.palette.surface);
         this.soil = Terraformer.b(var1.palette.soil);
         this.rock = Terraformer.b(var1.palette.rock);
         this.bank = Terraformer.b(var1.palette.bank);
         this.water = Terraformer.b(var1.fluid ? "water" : "stained_glass:11");
      }
   }

   public static enum Palette {
      GRASS("Зелений", "grass", "dirt", "stone", "sand"),
      DESERT("Пустеля", "sand", "sandstone", "sandstone", "sand"),
      SNOW("Тундра", "snow", "dirt", "stone", "gravel"),
      BASALT("Вулканічний", "cobblestone", "stone", "obsidian", "gravel"),
      MESA("Каньйон", "stained_hardened_clay:1", "hardened_clay", "stone", "sandstone");

      public final String label;
      final String surface;
      final String soil;
      final String rock;
      final String bank;

      private Palette(String nullxx, String nullxxx, String nullxxxx, String nullxxxxx, String nullxxxxxx) {
         this.label = nullxx;
         this.surface = nullxxx;
         this.soil = nullxxxx;
         this.rock = nullxxxxx;
         this.bank = nullxxxxxx;
      }
   }

   public static final class Params {
      public final int seed;
      public final int strength;
      public final int sea;
      public final int terrace;
      public final Terraformer.Palette palette;
      public final boolean fluid;

      public Params(int var1, int var2, int var3, int var4, Terraformer.Palette var5, boolean var6) {
         if (var2 >= 1 && var2 <= 32 && var3 >= 0 && var3 <= 511 && var4 >= 1 && var4 <= 32 && var5 != null) {
            this.seed = var1;
            this.strength = var2;
            this.sea = var3;
            this.terrace = var4;
            this.palette = var5;
            this.fluid = var6;
         } else {
            throw new IllegalArgumentException("Сила/крок: 1–32; вода: 0–511");
         }
      }
   }

   public static enum Shape {
      PLAINS("Рівнина"),
      MOUNTAINS("Гори"),
      RIVER("Звивиста річка"),
      VALLEY("Долина"),
      CAVES("Печери"),
      TERRACES("Тераси"),
      ISLANDS("Летючі острови"),
      WATERFALL("Водоспад");

      public final String label;

      private Shape(String nullxx) {
         this.label = nullxx;
      }
   }
}
