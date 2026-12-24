package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Arrays;

public final class Terraformer {
   private Terraformer() {
   }

   private static BlockEntry b(String text) {
      return BlockEntry.parse("minecraft:" + text);
   }

   private static int clamp(int index, int index2, int index3) {
      return Math.max(index2, Math.min(index3, index));
   }

   private static double clamp(double amount, double amount2, double amount3) {
      return Math.max(amount2, Math.min(amount3, amount));
   }

   private static double smooth(double amount) {
      amount = clamp(amount, 0.0, 1.0);
      return amount * amount * (3.0 - 2.0 * amount);
   }

   private static double hash(int index, int index2, int index3, int index4) {
      long time = index * 2654435761L ^ index2 * 2246822519L ^ index3 * 3266489917L ^ index4 * 668265263L;
      time ^= time >>> 33;
      time *= -49064778989728563L;
      time ^= time >>> 33;
      time *= -4265267296055464877L;
      time ^= time >>> 33;
      return (time >>> 11) * 1.110223E-16F * 2.0 - 1.0;
   }

   private static double lerp(double amount, double amount2, double amount3) {
      return amount + (amount2 - amount) * amount3;
   }

   private static double noise(double amount, double amount2, int index) {
      int floor2 = (int)Math.floor(amount);
      int floor3 = (int)Math.floor(amount2);
      double smooth2 = smooth(amount - floor2);
      double smooth3 = smooth(amount2 - floor3);
      return lerp(
         lerp(hash(floor2, 0, floor3, index), hash(floor2 + 1, 0, floor3, index), smooth2),
         lerp(hash(floor2, 0, floor3 + 1, index), hash(floor2 + 1, 0, floor3 + 1, index), smooth2),
         smooth3
      );
   }

   private static double fbm(double amount, double amount2, int index) {
      return noise(amount * 2.0, amount2 * 2.0, index) * 0.5
         + noise(amount * 5.0, amount2 * 5.0, index + 113) * 0.27
         + noise(amount * 11.0, amount2 * 11.0, index + 251) * 0.15
         + noise(amount * 23.0, amount2 * 23.0, index + 509) * 0.08;
   }

   private static double riverCentre(double amount, int index) {
      return 0.5 + 0.21 * Math.sin(amount * Math.PI * 2.0 + index * 0.021) + 0.055 * Math.sin(amount * Math.PI * 4.0 + index * 0.037);
   }

   private static double caveCentre(double amount, int index) {
      return 0.5 + 0.18 * Math.sin(amount * Math.PI * 2.0 + index * 0.059);
   }

   private static double caveY(double amount, int index) {
      return 0.32 + 0.055 * Math.sin(amount * Math.PI * 4.0 + index * 0.017);
   }

   private static void putColumn(StudioDocument studioDocument, int index, int index2, int index3, int index4, Terraformer.Materials materials, boolean flag) {
      for (int index5 = index3; index5 <= index4; index5++) {
         studioDocument.setBlockRaw(index, index5, index2, index5 == index4 ? (flag ? materials.bank : materials.surface) : (index5 >= index4 - 3 ? materials.soil : materials.rock));
      }
   }

   public static StudioDocument generate(Terraformer.Shape shape, int index, int index2, int index3, Terraformer.Params params) {
      if (shape != null && params != null && index >= 8 && index2 >= 8 && index3 >= 8) {
         StudioDocument studioDocument = new StudioDocument("Terra_" + shape.name() + "_" + params.seed, index, index2, index3);
         Terraformer.Materials materials = new Terraformer.Materials(params);
         int clamp2 = clamp(params.sea, 1, index2 - 2);
         double clamp3 = clamp((double)params.strength / Math.max(12, index2), 0.08, 0.8);

         for (int index4 = 0; index4 < index3; index4++) {
            for (int index5 = 0; index5 < index; index5++) {
               double amount = (index5 + 0.5) / index;
               double amount2 = (index4 + 0.5) / index3;
               double fbm2 = fbm(amount, amount2, params.seed);
               double abs2 = Math.abs(amount - riverCentre(amount2, params.seed));
               double amount3 = clamp2 + 2;
               double amount4 = amount3 + fbm2 * params.strength;
               double amount5 = 0.0;
               double amount6 = clamp2;
               boolean flag = false;
               boolean flag2 = false;
               switch (shape) {
                  case PLAINS:
                     amount4 = amount3 + fbm2 * params.strength * 0.45;
                     break;
                  case MOUNTAINS:
                     amount4 = index2 * (0.25 + 0.61 * Math.abs(noise(amount * 3.0, amount2 * 3.0, params.seed)) + 0.18 * fbm2) + params.strength * 0.3;
                     break;
                  case RIVER:
                     amount4 = clamp2 - 2 + smooth((abs2 - 0.06) / 0.13) * (4.0 + params.strength * 0.55) + fbm2 * params.strength * 0.24 * smooth(abs2 / 0.12);
                     flag = abs2 < 0.13;
                     flag2 = abs2 < 0.15;
                     break;
                  case VALLEY:
                     amount4 = clamp2 - 1 + smooth(abs2 / 0.3) * index2 * 0.62 + fbm2 * params.strength * 0.4;
                     flag = abs2 < 0.095;
                     flag2 = abs2 < 0.12;
                     break;
                  case CAVES:
                     amount4 = Math.max(index2 * 0.69, amount3) + fbm2 * params.strength * 0.25;
                     break;
                  case TERRACES:
                     amount4 = clamp2 + index2 * 0.57 * (1.0 - Math.min(1.0, Math.hypot(amount - 0.5, amount2 - 0.5) * 1.6)) + fbm2 * params.strength * 0.8;
                     amount4 = Math.floor(amount4 / params.terrace) * params.terrace;
                     break;
                  case ISLANDS:
                     double hypot2 = Math.hypot((amount - 0.35) * 1.1, (amount2 - 0.44) * 1.05);
                     double hypot3 = Math.hypot((amount - 0.76) * 1.1, (amount2 - 0.67) * 1.1);
                     double amount7 = Math.max(0.3 - hypot2, 0.18 - hypot3) + 0.045 * fbm2;
                     if (amount7 <= 0.0) {
                        continue;
                     }

                     amount4 = index2 * (0.6 + fbm2 * 0.1) + Math.min(index2 * 0.17, amount7 * index2 * 0.48);
                     amount5 = amount4 - Math.max(1.0, index2 * 0.51 * smooth(amount7 / 0.3));
                     break;
                  case WATERFALL:
                     double max2 = Math.max((double)(clamp2 + 3), index2 * 0.75);
                     double amount9 = clamp2 - 1;
                     double amount11 = amount2 < 0.48 ? max2 : amount9 + smooth(abs2 / 0.3) * index2 * 0.17;
                     amount6 = amount2 < 0.48 ? max2 - 1.0 : clamp2;
                     amount4 = amount11 + (abs2 < 0.085 ? -3.0 : fbm2 * params.strength * 0.25 + 2.0);
                     if (amount2 >= 0.48 && amount2 < 0.48 + Math.max(1.0 / index3, 0.018) && abs2 < 0.075) {
                        amount4 = clamp2 - 3;
                        amount6 = max2 - 1.0;
                     }

                     flag = abs2 < 0.13;
                     flag2 = abs2 < 0.16;
               }

               int clamp5 = clamp((int)Math.round(amount5), 0, index2 - 1);
               int clamp4 = clamp((int)Math.round(amount4), clamp5, index2 - 1);
               if (shape == Terraformer.Shape.ISLANDS) {
                  clamp5 = Math.max(1, clamp5);
               }

               putColumn(studioDocument, index5, index4, clamp5, clamp4, materials, flag2 && clamp4 <= clamp2 + 2);
               if (flag) {
                  for (int index6 = clamp4 + 1; index6 <= Math.min(index2 - 1, (int)amount6); index6++) {
                     studioDocument.setBlockRaw(index5, index6, index4, materials.water);
                  }
               }

               if (shape == Terraformer.Shape.CAVES) {
                  double amount12 = (amount - caveCentre(amount2, params.seed)) / 0.1;
                  double amount13 = caveY(amount2, params.seed) * index2;

                  for (int index7 = 1; index7 <= clamp4 - 2; index7++) {
                     double amount8 = (index7 - amount13) / Math.max(2.0, index2 * 0.14);
                     double amount10 = Math.pow((amount - 0.73) / 0.12, 2.0)
                        + Math.pow((amount2 - 0.53) / 0.17, 2.0)
                        + Math.pow((index7 - index2 * 0.34) / Math.max(2.0, index2 * 0.14), 2.0);
                     if (amount12 * amount12 + amount8 * amount8 < 1.0 + clamp3 * fbm2 * 0.2 || amount10 < 1.0) {
                        studioDocument.setBlockRaw(index5, index7, index4, BlockEntry.AIR);
                     }
                  }
               }
            }
         }

         return studioDocument;
      } else {
         throw new IllegalArgumentException("Терра: осі від 8 блоків");
      }
   }

   private static boolean terrain(BlockEntry blockEntry) {
      if (blockEntry.isAir()) {
         return false;
      } else {
         String registryName2 = blockEntry.registryName;
         return registryName2.equals("minecraft:grass")
            || registryName2.equals("minecraft:dirt")
            || registryName2.equals("minecraft:stone")
            || registryName2.equals("minecraft:cobblestone")
            || registryName2.equals("minecraft:sand")
            || registryName2.equals("minecraft:sandstone")
            || registryName2.equals("minecraft:gravel")
            || registryName2.equals("minecraft:snow")
            || registryName2.equals("minecraft:snow_layer")
            || registryName2.equals("minecraft:obsidian")
            || registryName2.equals("minecraft:hardened_clay")
            || registryName2.equals("minecraft:stained_hardened_clay")
            || registryName2.equals("minecraft:clay")
            || registryName2.equals("minecraft:netherrack")
            || registryName2.equals("minecraft:end_stone");
      }
   }

   private static boolean fluid(BlockEntry blockEntry) {
      return blockEntry.registryName.equals("minecraft:water") || blockEntry.registryName.equals("minecraft:flowing_water");
   }

   private static boolean editable(StudioDocument studioDocument, BlockEntry blockEntry) {
      return blockEntry.isAir() || !studioDocument.layerLocked[StudioDocument.materialGroup(blockEntry)];
   }

   private static void write(StudioDocument studioDocument, StudioDocument studioDocument2, int index, int index2, int index3, BlockEntry blockEntry) {
      BlockEntry block = studioDocument.getBlock(index, index2, index3);
      if (!block.equals(blockEntry) && editable(studioDocument, block) && editable(studioDocument, blockEntry)) {
         studioDocument2.setBlockRaw(index, index2, index3, blockEntry);
      }
   }

   public static StudioDocument edit(StudioDocument studioDocument, Terraformer.Edit edit2, Terraformer.Params params) {
      if (studioDocument != null && edit2 != null && params != null && studioDocument.hasSelection) {
         int selMinX2 = studioDocument.selMinX;
         int selMinY2 = studioDocument.selMinY;
         int selMinZ2 = studioDocument.selMinZ;
         int selMaxX2 = studioDocument.selMaxX;
         int selMaxY2 = studioDocument.selMaxY;
         int selMaxZ2 = studioDocument.selMaxZ;
         if (studioDocument.inBounds(selMinX2, selMinY2, selMinZ2) && studioDocument.inBounds(selMaxX2, selMaxY2, selMaxZ2) && selMaxX2 >= selMinX2 && selMaxY2 >= selMinY2 && selMaxZ2 >= selMinZ2) {
            StudioDocument studioDocument2 = new StudioDocument(studioDocument.getName(), studioDocument.getWidth(), studioDocument.getHeight(), studioDocument.getLength());
            studioDocument2.restoreSnapshot(studioDocument.createSnapshot());
            Terraformer.Materials materials = new Terraformer.Materials(params);
            int index = selMaxX2 - selMinX2 + 1;
            int index2 = selMaxZ2 - selMinZ2 + 1;
            int index3 = selMaxY2 - selMinY2 + 1;
            int[] intArray = new int[index * index2];
            Arrays.fill(intArray, selMinY2 - 1);

            for (int index4 = selMinZ2; index4 <= selMaxZ2; index4++) {
               for (int index5 = selMinX2; index5 <= selMaxX2; index5++) {
                  int index6 = (index4 - selMinZ2) * index + index5 - selMinX2;

                  for (int index7 = selMaxY2; index7 >= selMinY2; index7--) {
                     BlockEntry block = studioDocument.getBlock(index5, index7, index4);
                     if (!block.isAir() && !fluid(block)) {
                        intArray[index6] = terrain(block) ? index7 : -1000;
                        break;
                     }
                  }
               }
            }

            for (int index16 = selMinZ2; index16 <= selMaxZ2; index16++) {
               for (int index17 = selMinX2; index17 <= selMaxX2; index17++) {
                  int index18 = (index16 - selMinZ2) * index + index17 - selMinX2;
                  int index19 = intArray[index18];
                  double amount2 = (index17 - selMinX2 + 0.5) / index;
                  double amount = (index16 - selMinZ2 + 0.5) / index2;
                  double abs2 = Math.abs(amount2 - riverCentre(amount, params.seed));
                  if (edit2 == Terraformer.Edit.FOUNDATION) {
                     int index20 = -1;

                     for (int index25 = selMinY2; index25 <= selMaxY2; index25++) {
                        if (!studioDocument.getBlock(index17, index25, index16).isAir() && !fluid(studioDocument.getBlock(index17, index25, index16))) {
                           index20 = index25;
                           break;
                        }
                     }

                     if (index20 >= 0) {
                        for (int index26 = selMinY2; index26 < index20; index26++) {
                           if (studioDocument.getBlock(index17, index26, index16).isAir()) {
                              write(studioDocument, studioDocument2, index17, index26, index16, materials.rock);
                           }
                        }
                     }
                  } else if (edit2 == Terraformer.Edit.CAVE) {
                     double amount3 = (amount2 - caveCentre(amount, params.seed)) / 0.13;
                     double amount4 = selMinY2 + index3 * 0.45;

                     for (int index27 = selMinY2 + 1; index27 < selMaxY2; index27++) {
                        if (amount3 * amount3 + Math.pow((index27 - amount4) / Math.max(1.0, index3 * 0.24), 2.0) < 1.0 && terrain(studioDocument.getBlock(index17, index27, index16))) {
                           write(studioDocument, studioDocument2, index17, index27, index16, BlockEntry.AIR);
                        }
                     }
                  } else if (index19 >= selMinY2) {
                     int index8 = index19;
                     switch (edit2) {
                        case RAISE:
                           index8 = index19 + params.strength;
                           break;
                        case LOWER:
                           index8 = index19 - params.strength;
                           break;
                        case SMOOTH:
                           int index9 = 0;
                           int index10 = 0;

                           for (int index11 = -1; index11 <= 1; index11++) {
                              for (int index12 = -1; index12 <= 1; index12++) {
                                 int index13 = index17 - selMinX2 + index12;
                                 int index14 = index16 - selMinZ2 + index11;
                                 if (index13 >= 0 && index13 < index && index14 >= 0 && index14 < index2) {
                                    int index15 = intArray[index14 * index + index13];
                                    if (index15 >= selMinY2) {
                                       index9 += index15;
                                       index10++;
                                    }
                                 }
                              }
                           }

                           if (index10 > 0) {
                              index8 = index19 + clamp(Math.round((float)index9 / index10) - index19, -params.strength, params.strength);
                           }
                           break;
                        case TERRACE:
                           index8 = selMinY2 + (index19 - selMinY2) / params.terrace * params.terrace;
                           break;
                        case RIVER:
                           if (abs2 > 0.16) {
                              continue;
                           }

                           index8 = index19 - (int)Math.round(params.strength * (1.0 - smooth(abs2 / 0.16)));
                     }

                     index8 = clamp(index8, selMinY2, selMaxY2);
                     if (index8 < index19) {
                        for (int index21 = index19; index21 > index8; index21--) {
                           BlockEntry block3 = studioDocument.getBlock(index17, index21, index16);
                           if (!block3.isAir() && (!terrain(block3) || !editable(studioDocument, block3))) {
                              index8 = index21;
                              break;
                           }

                           if (terrain(block3)) {
                              write(studioDocument, studioDocument2, index17, index21, index16, BlockEntry.AIR);
                           }
                        }

                        BlockEntry block2 = studioDocument.getBlock(index17, index8, index16);
                        if (terrain(block2)) {
                           write(studioDocument, studioDocument2, index17, index8, index16, edit2 == Terraformer.Edit.RIVER ? materials.bank : materials.surface);
                        }
                     } else if (index8 > index19) {
                        if (!editable(studioDocument, studioDocument.getBlock(index17, index19, index16)) || !editable(studioDocument, materials.soil) || !editable(studioDocument, materials.surface)) {
                           continue;
                        }

                        for (int index22 = index19 + 1; index22 <= index8; index22++) {
                           if (!studioDocument.getBlock(index17, index22, index16).isAir()) {
                              index8 = index22 - 1;
                              break;
                           }
                        }

                        if (index8 > index19) {
                           write(studioDocument, studioDocument2, index17, index19, index16, materials.soil);

                           for (int index23 = index19 + 1; index23 <= index8; index23++) {
                              write(studioDocument, studioDocument2, index17, index23, index16, index23 == index8 ? materials.surface : materials.soil);
                           }
                        }
                     }

                     if (edit2 == Terraformer.Edit.RIVER && abs2 < 0.11) {
                        for (int index24 = index8 + 1; index24 <= Math.min(selMaxY2, params.sea) && studioDocument2.getBlock(index17, index24, index16).isAir(); index24++) {
                           BlockEntry block4 = studioDocument.getBlock(index17, index24, index16);
                           if (!block4.isAir() && (!terrain(block4) || !editable(studioDocument, block4))) {
                              break;
                           }

                           write(studioDocument, studioDocument2, index17, index24, index16, materials.water);
                        }
                     }
                  }
               }
            }

            return studioDocument2;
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

      Materials(Terraformer.Params params) {
         this.surface = Terraformer.b(params.palette.surface);
         this.soil = Terraformer.b(params.palette.soil);
         this.rock = Terraformer.b(params.palette.rock);
         this.bank = Terraformer.b(params.palette.bank);
         this.water = Terraformer.b(params.fluid ? "water" : "stained_glass:11");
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

      public Params(int index, int index2, int index3, int index4, Terraformer.Palette palette2, boolean flag) {
         if (index2 >= 1 && index2 <= 32 && index3 >= 0 && index3 <= 511 && index4 >= 1 && index4 <= 32 && palette2 != null) {
            this.seed = index;
            this.strength = index2;
            this.sea = index3;
            this.terrace = index4;
            this.palette = palette2;
            this.fluid = flag;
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
