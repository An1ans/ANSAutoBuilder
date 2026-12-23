package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.AdvancedGenerators;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class OfflinePresetLibrary {
   public static final String[] CATEGORIES = new String[]{
      "Всі", "Житло", "Місто", "Історія", "Споруди", "Космос", "Транспорт", "Інтер'єри", "Фентезі", "Ландшафт"
   };
   private static final List<OfflinePresetLibrary.PresetInfo> PRESETS = new ArrayList<>();
   private static final Pattern DIM_PATTERN = Pattern.compile("(\\d{1,3})\\s*[xXхХ*]\\s*(\\d{1,3})\\s*[xXхХ*]\\s*(\\d{1,3})");

   private OfflinePresetLibrary() {
   }

   public static List<OfflinePresetLibrary.PresetInfo> getAllPresets() {
      return Collections.unmodifiableList(PRESETS);
   }

   public static List<OfflinePresetLibrary.PresetInfo> getFiltered(String var0, String var1) {
      ArrayList var2 = new ArrayList();
      String var3 = var1 == null ? "" : var1.trim().toLowerCase();

      for (OfflinePresetLibrary.PresetInfo var5 : PRESETS) {
         boolean var6 = "Всі".equals(var0) || var5.category.equals(var0);
         boolean var7 = var3.isEmpty()
            || var5.name.toLowerCase().contains(var3)
            || var5.archetype.toLowerCase().contains(var3)
            || var5.category.toLowerCase().contains(var3);
         if (var6 && var7) {
            var2.add(var5);
         }
      }

      return var2;
   }

   private static StudioDocument market(StudioDocument var0, BlockEntry var1, BlockEntry var2, BlockEntry var3, BlockEntry var4, BlockEntry var5) {
      BlockEntry var6 = BlockEntry.parse("minecraft:stained_hardened_clay:11");
      fillRect(var0, 0, 0, 0, 47, 0, 31, var3);
      hollowBox(var0, 1, 1, 4, 46, 8, 30, var1);
      fillRect(var0, 1, 8, 4, 46, 8, 30, var1);
      fillRect(var0, 2, 1, 5, 45, 1, 29, BlockEntry.AIR);
      fillRect(var0, 2, 1, 4, 45, 5, 4, var4);

      for (int var10 : new int[]{1, 9, 17, 21, 26, 30, 38, 46}) {
         fillRect(var0, var10, 1, 3, var10, 7, 4, var1);
      }

      fillRect(var0, 22, 1, 4, 25, 4, 4, BlockEntry.AIR);
      fillRect(var0, 0, 6, 1, 47, 6, 5, var6);
      fillRect(var0, 0, 7, 1, 47, 7, 4, var2);
      fillRect(var0, 14, 7, 2, 32, 13, 3, var6);
      String[] var16 = new String[]{"01110011111011111", "10001000100010000", "11111000100011110", "10001000100010001", "10001000100011110"};

      for (int var17 = 0; var17 < 5; var17++) {
         for (int var21 = 0; var21 < 17; var21++) {
            if (var16[var17].charAt(var21) == '1') {
               var0.setBlockRaw(31 - var21, 12 - var17, 1, var1);
            }
         }
      }

      for (int var18 = 4; var18 <= 44; var18 += 5) {
         var0.setBlockRaw(var18, 6, 2, var5);

         for (int var22 = 7; var22 <= 28; var22 += 5) {
            var0.setBlockRaw(var18, 8, var22, var5);
         }
      }

      for (int var11 : new int[]{1, 46}) {
         for (int var12 = 7; var12 < 28; var12 += 6) {
            fillRect(var0, var11, 2, var12, var11, 5, var12 + 3, var4);
         }
      }

      for (int var27 : new int[]{6, 12, 18, 29, 35, 41}) {
         fillRect(var0, var27, 0, 12, var27, 0, 23, var6);

         for (int var15 : new int[]{11, 24}) {
            fillRect(var0, var27, 1, var15, var27, 3, var15, var2);
            var0.setBlockRaw(var27, 4, var15, var5);
         }

         fillRect(var0, var27, 5, 11, var27, 5, 24, var1);
      }

      return var0;
   }

   public static StudioDocument buildPreset(OfflinePresetLibrary.PresetInfo var0) {
      StudioDocument var10000 = CatalogExtensions.buildIfVariant(var0);
      if (var10000 != null) {
         return var10000;
      } else if (var0.archetype.startsWith("atlas")) {
         return AtlasBlueprints.build(Integer.parseInt(var0.archetype.substring(5)), var0.id);
      } else if (var0.archetype.startsWith("design")) {
         return Blueprints.preset(Integer.parseInt(var0.archetype.substring(6)), var0.id);
      } else {
         StudioDocument var1 = new StudioDocument(var0.id, var0.w, var0.h, var0.l);
         BlockEntry var2 = BlockEntry.parse(var0.wall);
         BlockEntry var3 = BlockEntry.parse(var0.trim);
         BlockEntry var4 = BlockEntry.parse(var0.floor);
         BlockEntry var5 = BlockEntry.parse(var0.glass);
         BlockEntry var6 = BlockEntry.parse(var0.light);
         int var7 = var0.w;
         int var8 = var0.h;
         int var9 = var0.l;
         int var10 = var7 / 2;
         int var11 = var9 / 2;
         if ("atb".equals(var0.archetype)) {
            return market(var1, var2, var3, var4, var5, var6);
         } else {
            if ("castle".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);
               hollowBox(var1, 4, 1, 4, var7 - 5, 9, var9 - 5, var2);

               for (int var12 = 4; var12 <= var7 - 5; var12 += 2) {
                  var1.setBlockRaw(var12, 10, 4, var3);
                  var1.setBlockRaw(var12, 10, var9 - 5, var3);
               }

               for (int var21 = 4; var21 <= var9 - 5; var21 += 2) {
                  var1.setBlockRaw(4, 10, var21, var3);
                  var1.setBlockRaw(var7 - 5, 10, var21, var3);
               }

               int[][] var22 = new int[][]{{4, 4}, {var7 - 5, 4}, {4, var9 - 5}, {var7 - 5, var9 - 5}};

               for (int[] var16 : var22) {
                  cylinder(var1, var16[0], 1, var16[1], 3, 14, var2, true);
                  cone(var1, var16[0], 15, var16[1], 4, 8, var3);
                  var1.setBlockRaw(var16[0], 23, var16[1], BlockEntry.parse("minecraft:gold_block"));
               }

               hollowBox(var1, var10 - 5, 1, var11 - 5, var10 + 5, 17, var11 + 5, var2);
               cone(var1, var10, 18, var11, 6, 9, var3);
               var1.setBlockRaw(var10, 27, var11, BlockEntry.parse("minecraft:gold_block"));
               clearBox(var1, var10 - 2, 1, 4, var10 + 2, 5, 5);
               var1.setBlockRaw(var10 - 2, 5, 3, var6);
               var1.setBlockRaw(var10 + 2, 5, 3, var6);
            } else if ("pagoda".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);
               byte var23 = 1;
               int var39 = 7;

               for (int var53 = 0; var53 < 4 && var23 + 5 < var8; var53++) {
                  hollowBox(var1, var10 - var39 + 2, var23, var11 - var39 + 2, var10 + var39 - 2, var23 + 3, var11 + var39 - 2, var2);
                  var1.setBlockRaw(var10, var23 + 2, var11 - var39 + 2, var6);
                  var1.setBlockRaw(var10, var23 + 2, var11 + var39 - 2, var6);

                  for (int var64 = -var39; var64 <= var39; var64++) {
                     for (int var72 = -var39; var72 <= var39; var72++) {
                        int var17 = Math.max(Math.abs(var64), Math.abs(var72));
                        if (var17 >= var39 - 2 && var17 <= var39) {
                           var1.setBlockRaw(var10 + var64, var23 + 4 + (var17 == var39 ? 1 : 0), var11 + var72, var3);
                        }
                     }
                  }

                  var23 += 5;
                  var39 = Math.max(3, var39 - 1);
               }

               for (int var54 = var23; var54 < var8; var54++) {
                  var1.setBlockRaw(var10, var54, var11, BlockEntry.parse("minecraft:gold_block"));
               }
            } else if ("bio_dome".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);
               AdvancedGenerators.Params var24 = new AdvancedGenerators.Params();
               var24.type = AdvancedGenerators.GenType.DOME;
               var24.variant = 0;
               var24.width = var7;
               var24.height = var8;
               var24.length = var9;
               var24.hollow = true;
               var24.primary = var2;
               var24.secondary = var3;
               StudioDocument var40 = AdvancedGenerators.generate(var24);
               blit(var1, var40, 0, 0, 0);

               for (int var55 = 0; var55 < var7; var55++) {
                  for (int var65 = 0; var65 < var8; var65++) {
                     if (!var40.getBlock(var55, var65, var11).isAir()) {
                        var1.setBlockRaw(var55, var65, var11, var3);
                     }
                  }
               }

               for (int var56 = 0; var56 < var9; var56++) {
                  for (int var66 = 0; var66 < var8; var66++) {
                     if (!var40.getBlock(var10, var66, var56).isAir()) {
                        var1.setBlockRaw(var10, var66, var56, var3);
                     }
                  }
               }

               AdvancedGenerators.Params var57 = new AdvancedGenerators.Params();
               var57.type = AdvancedGenerators.GenType.TREE;
               var57.variant = 0;
               var57.width = 9;
               var57.height = 10;
               blit(var1, AdvancedGenerators.generate(var57), var10 - 4, 1, var11 - 4);
            } else if ("fusion_ring".equals(var0.archetype)) {
               int var25 = Math.min(var7, var9) / 2 - 2;

               for (int var41 = 0; var41 < var7; var41++) {
                  for (int var58 = 0; var58 < var9; var58++) {
                     double var67 = Math.hypot(var41 - var10, var58 - var11);
                     if (Math.abs(var67 - var25) <= 2.2) {
                        for (int var78 = 2; var78 <= 6; var78++) {
                           boolean var18 = Math.abs(var67 - var25) >= 1.2 || var78 == 2 || var78 == 6;
                           var1.setBlockRaw(var41, var78, var58, var18 ? ((var41 + var58) % 3 == 0 ? var3 : var2) : var6);
                        }
                     }

                     if (var67 <= 4.0) {
                        var1.setBlockRaw(var41, 0, var58, var4);
                     }
                  }
               }

               for (int var42 = 0; var42 < 4; var42++) {
                  double var59 = var42 * Math.PI / 2.0;
                  int var73 = var10 + (int)Math.round(Math.cos(var59) * var25);
                  int var79 = var11 + (int)Math.round(Math.sin(var59) * var25);
                  cylinder(var1, var73, 0, var79, 1, 2, var3, false);
               }
            } else if ("onion_dome".equals(var0.archetype)) {
               cylinder(var1, var10, 0, var11, 6, 8, BlockEntry.parse("minecraft:quartz_block"), true);
               AdvancedGenerators.Params var26 = new AdvancedGenerators.Params();
               var26.type = AdvancedGenerators.GenType.DOME;
               var26.variant = 1;
               var26.width = var7 - 2;
               var26.height = var8 - 7;
               var26.length = var9 - 2;
               var26.hollow = true;
               var26.primary = var2;
               var26.secondary = var3;
               blit(var1, AdvancedGenerators.generate(var26), 1, 7, 1);
               var1.setBlockRaw(var10, var8 - 1, var11, var3);
            } else if ("sky_island".equals(var0.archetype)) {
               Random var27 = new Random(42L);

               for (int var43 = 0; var43 < 12; var43++) {
                  double var60 = 1.0 - var43 / 11.0;
                  double var74 = var7 / 2.2 * Math.pow(1.0 - var60 * 0.85, 0.7);

                  for (int var83 = 0; var83 < var7; var83++) {
                     for (int var19 = 0; var19 < var9; var19++) {
                        if (Math.hypot(var83 - var10, var19 - var11) <= var74 + (var27.nextDouble() - 0.5) * 1.4) {
                           var1.setBlockRaw(var83, var43, var19, var43 == 11 ? var3 : (var43 >= 9 ? var2 : var4));
                        }
                     }
                  }
               }

               AdvancedGenerators.Params var44 = new AdvancedGenerators.Params();
               var44.type = AdvancedGenerators.GenType.TREE;
               var44.variant = 2;
               var44.width = 13;
               var44.height = 13;
               blit(var1, AdvancedGenerators.generate(var44), var10 - 6, 12, var11 - 6);
            } else if ("mushroom_hut".equals(var0.archetype)) {
               cylinder(var1, var10, 0, var11, 4, 8, var4, true);
               clearBox(var1, var10 - 1, 1, var11 - 4, var10 + 1, 3, var11 - 3);
               AdvancedGenerators.Params var28 = new AdvancedGenerators.Params();
               var28.type = AdvancedGenerators.GenType.MUSHROOM;
               var28.variant = 0;
               var28.width = var7 - 2;
               var28.height = var8 - 4;
               blit(var1, AdvancedGenerators.generate(var28), 1, 4, 1);
               var1.setBlockRaw(var10, 1, var11, var6);
            } else if ("arch_bridge".equals(var0.archetype) || "susp_bridge".equals(var0.archetype)) {
               for (int var37 = 0; var37 < var7; var37++) {
                  for (int var50 = 1; var50 < var9 - 1; var50++) {
                     var1.setBlockRaw(var37, 6, var50, var4);
                     if (var50 == 1 || var50 == var9 - 2) {
                        var1.setBlockRaw(var37, 7, var50, var5);
                        if (var37 % 4 == 0) {
                           var1.setBlockRaw(var37, 8, var50, var6);
                        }
                     }
                  }

                  double var51 = (double)(var37 - var10) / var10;
                  int var70 = (int)Math.round(5.0 * Math.sqrt(Math.max(0.0, 1.0 - var51 * var51)));

                  for (int var76 = 0; var76 <= var70; var76++) {
                     if (var76 == var70 || var37 < 3 || var37 > var7 - 4) {
                        var1.setBlockRaw(var37, var76, 1, var2);
                        var1.setBlockRaw(var37, var76, var9 - 2, var2);
                     }
                  }
               }

               if ("susp_bridge".equals(var0.archetype)) {
                  int[] var38 = new int[]{var7 / 4, var7 * 3 / 4};

                  for (int var77 : var38) {
                     for (int var81 = 0; var81 < var8; var81++) {
                        var1.setBlockRaw(var77, var81, 1, var3);
                        var1.setBlockRaw(var77, var81, var9 - 2, var3);
                     }

                     for (int var82 = 1; var82 <= var9 - 2; var82++) {
                        var1.setBlockRaw(var77, var8 - 3, var82, var3);
                     }
                  }
               }
            } else if ("rocket".equals(var0.archetype)) {
               cylinder(var1, var10, 4, var11, 3, 20, var2, true);
               cone(var1, var10, 24, var11, 3, 9, var3);

               for (int var29 = 0; var29 < 4; var29++) {
                  int var45 = var29 == 0 ? 1 : (var29 == 1 ? -1 : 0);
                  int var61 = var29 == 2 ? 1 : (var29 == 3 ? -1 : 0);

                  for (int var68 = 3; var68 <= 6; var68++) {
                     for (int var75 = 0; var75 < 8 - var68; var75++) {
                        var1.setBlockRaw(var10 + var45 * var68, var75, var11 + var61 * var68, var3);
                     }
                  }
               }

               var1.setBlockRaw(var10, 18, var11 - 3, var5);
               var1.setBlockRaw(var10, 19, var11 - 3, var5);
               var1.setBlockRaw(var10, 3, var11, var6);
            } else if ("arena".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);

               for (int var30 = 1; var30 < var8; var30++) {
                  double var46 = var10 - 1 - (var30 < 5 ? 0 : 1);
                  double var69 = var11 - 1 - (var30 < 5 ? 0 : 1);

                  for (int var80 = 0; var80 < var7; var80++) {
                     for (int var84 = 0; var84 < var9; var84++) {
                        double var85 = Math.hypot((var80 - var10) / var46, (var84 - var11) / var69);
                        if (var85 >= 0.88 && var85 <= 1.0 && (var30 % 4 != 2 || (var80 + var84) % 3 == 0)) {
                           var1.setBlockRaw(var80, var30, var84, var30 == var8 - 1 ? var3 : var2);
                        }
                     }
                  }
               }
            } else if ("sawtooth_hall".equals(var0.archetype) || "arch_hangar".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);
               hollowBox(var1, 0, 1, 0, var7 - 1, 8, var9 - 1, var2);

               for (int var35 = 2; var35 < var7 - 2; var35 += 4) {
                  for (int var49 = 2; var49 <= 6; var49++) {
                     var1.setBlockRaw(var35, var49, 0, var5);
                     var1.setBlockRaw(var35 + 1, var49, 0, var5);
                     var1.setBlockRaw(var35, var49, var9 - 1, var5);
                     var1.setBlockRaw(var35 + 1, var49, var9 - 1, var5);
                  }
               }

               AdvancedGenerators.Params var36 = new AdvancedGenerators.Params();
               var36.type = AdvancedGenerators.GenType.ROOF;
               var36.variant = "sawtooth_hall".equals(var0.archetype) ? 5 : 3;
               var36.width = var7;
               var36.height = var8 - 8;
               var36.length = var9;
               var36.primary = var3;
               var36.secondary = var2;
               blit(var1, AdvancedGenerators.generate(var36), 0, 8, 0);
               clearBox(var1, var10 - 2, 1, 0, var10 + 2, 4, 0);
            } else if (!"wizard_tower".equals(var0.archetype) && !"lighthouse".equals(var0.archetype) && !"ebf_tower".equals(var0.archetype)) {
               fillRect(var1, 0, 0, 0, var7 - 1, 0, var9 - 1, var4);
               hollowBox(var1, 1, 1, 1, var7 - 2, var8 - 5, var9 - 2, var2);

               for (int var32 = 3; var32 < var7 - 3; var32 += 3) {
                  for (int var48 = 2; var48 < var8 - 6; var48++) {
                     var1.setBlockRaw(var32, var48, 1, var5);
                     var1.setBlockRaw(var32, var48, var9 - 2, var5);
                  }
               }

               for (int var33 = 1; var33 < var8 - 4; var33++) {
                  var1.setBlockRaw(1, var33, 1, var3);
                  var1.setBlockRaw(var7 - 2, var33, 1, var3);
                  var1.setBlockRaw(1, var33, var9 - 2, var3);
                  var1.setBlockRaw(var7 - 2, var33, var9 - 2, var3);
               }

               clearBox(var1, var10 - 1, 1, 1, var10 + 1, 4, 1);
               AdvancedGenerators.Params var34 = new AdvancedGenerators.Params();
               var34.type = "observatory".equals(var0.archetype) ? AdvancedGenerators.GenType.DOME : AdvancedGenerators.GenType.ROOF;
               var34.variant = "cathedral".equals(var0.archetype) ? 0 : ("sakura_gazebo".equals(var0.archetype) ? 4 : 1);
               var34.width = var7;
               var34.height = 5;
               var34.length = var9;
               var34.primary = var3;
               var34.secondary = var2;
               blit(var1, AdvancedGenerators.generate(var34), 0, var8 - 5, 0);
               var1.setBlockRaw(var10, var8 - 6, var11, var6);
            } else {
               int var31 = Math.max(3, Math.min(var7, var9) / 2 - 2);

               for (int var47 = 0; var47 < var8 - 9; var47++) {
                  BlockEntry var62 = "lighthouse".equals(var0.archetype) && var47 / 3 % 2 == 1 ? var3 : var2;
                  cylinder(var1, var10, var47, var11, var31, 1, var62, true);
               }

               if ("lighthouse".equals(var0.archetype)) {
                  cylinder(var1, var10, var8 - 9, var11, var31, 3, var5, true);
                  var1.setBlockRaw(var10, var8 - 8, var11, var6);
                  cone(var1, var10, var8 - 6, var11, var31 + 1, 5, var3);
               } else {
                  cylinder(var1, var10, var8 - 10, var11, var31 + 1, 2, var3, true);
                  cone(var1, var10, var8 - 8, var11, var31 + 2, 8, var3);
               }
            }

            return var1;
         }
      }
   }

   public static StudioDocument generateByPrompt(String var0) {
      String var1 = var0 == null ? "" : var0.toLowerCase();
      if (!var1.contains("атб") && !var1.contains("atb") && !var1.contains("супермаркет")) {
         for (OfflinePresetLibrary.PresetInfo var3 : PRESETS) {
            if (var1.contains(var3.name.toLowerCase(Locale.ROOT))) {
               return buildPreset(var3);
            }
         }

         int[] var8 = parseDimensions(var1);
         String var9 = "bio_dome";
         if (var1.contains("замок") || var1.contains("castle") || var1.contains("фортец")) {
            var9 = "castle";
         } else if (var1.contains("пагод") || var1.contains("pagoda") || var1.contains("япон")) {
            var9 = "pagoda";
         } else if (var1.contains("міст") || var1.contains("bridge")) {
            var9 = "arch_bridge";
         } else if (var1.contains("ракет") || var1.contains("rocket")) {
            var9 = "rocket";
         } else if (var1.contains("гриб") || var1.contains("mushroom")) {
            var9 = "mushroom_hut";
         } else if (var1.contains("острів") || var1.contains("island")) {
            var9 = "sky_island";
         } else if (var1.contains("вежа") || var1.contains("маяк") || var1.contains("tower")) {
            var9 = "wizard_tower";
         } else if (var1.contains("цех") || var1.contains("завод") || var1.contains("factory")) {
            var9 = "sawtooth_hall";
         } else if (var1.contains("купол") || var1.contains("dome")) {
            var9 = "bio_dome";
         }

         int var4 = var8 != null ? var8[0] : 23;
         int var5 = var8 != null ? var8[1] : 16;
         int var6 = var8 != null ? var8[2] : 23;
         OfflinePresetLibrary.PresetInfo var7 = new OfflinePresetLibrary.PresetInfo(
            "ai_build",
            "AI Build",
            "AI",
            var9,
            var4,
            var5,
            var6,
            "minecraft:quartz_block",
            "minecraft:stained_hardened_clay:11",
            "minecraft:stonebrick",
            "minecraft:stained_glass:3",
            "minecraft:glowstone"
         );
         return buildPreset(var7);
      } else {
         return buildPreset(
            new OfflinePresetLibrary.PresetInfo(
               "atb",
               "АТБ",
               "AI",
               "atb",
               48,
               14,
               32,
               "minecraft:quartz_block",
               "minecraft:stained_hardened_clay:14",
               "minecraft:stonebrick",
               "minecraft:glass",
               "minecraft:glowstone"
            )
         );
      }
   }

   private static int[] parseDimensions(String var0) {
      Matcher var1 = DIM_PATTERN.matcher(var0);
      return var1.find()
         ? new int[]{
            Math.max(9, Math.min(96, Integer.parseInt(var1.group(1)))),
            Math.max(6, Math.min(64, Integer.parseInt(var1.group(2)))),
            Math.max(9, Math.min(96, Integer.parseInt(var1.group(3))))
         }
         : null;
   }

   private static void fillRect(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      for (int var8 = var1; var8 <= var4; var8++) {
         for (int var9 = var2; var9 <= var5; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
               var0.setBlockRaw(var8, var9, var10, var7);
            }
         }
      }
   }

   private static void clearBox(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var7 = var1; var7 <= var4; var7++) {
         for (int var8 = var2; var8 <= var5; var8++) {
            for (int var9 = var3; var9 <= var6; var9++) {
               var0.setBlockRaw(var7, var8, var9, BlockEntry.AIR);
            }
         }
      }
   }

   private static void hollowBox(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      for (int var8 = var1; var8 <= var4; var8++) {
         for (int var9 = var2; var9 <= var5; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
               if (var8 == var1 || var8 == var4 || var10 == var3 || var10 == var6) {
                  var0.setBlockRaw(var8, var9, var10, var7);
               }
            }
         }
      }
   }

   private static void cylinder(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6, boolean var7) {
      for (int var8 = var2; var8 < var2 + var5; var8++) {
         for (int var9 = -var4; var9 <= var4; var9++) {
            for (int var10 = -var4; var10 <= var4; var10++) {
               double var11 = Math.hypot(var9, var10);
               if (var11 <= var4 + 0.2 && (!var7 || var11 >= var4 - 0.9)) {
                  var0.setBlockRaw(var1 + var9, var8, var3 + var10, var6);
               }
            }
         }
      }
   }

   private static void cone(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6) {
      for (int var7 = 0; var7 < var5; var7++) {
         double var8 = var4 * (1.0 - (double)var7 / Math.max(1, var5));

         for (int var10 = -var4; var10 <= var4; var10++) {
            for (int var11 = -var4; var11 <= var4; var11++) {
               if (Math.hypot(var10, var11) <= var8 + 0.2) {
                  var0.setBlockRaw(var1 + var10, var2 + var7, var3 + var11, var6);
               }
            }
         }
      }
   }

   private static void blit(StudioDocument var0, StudioDocument var1, int var2, int var3, int var4) {
      for (int var5 = 0; var5 < var1.getHeight(); var5++) {
         for (int var6 = 0; var6 < var1.getWidth(); var6++) {
            for (int var7 = 0; var7 < var1.getLength(); var7++) {
               BlockEntry var8 = var1.getBlock(var6, var5, var7);
               if (var8 != null && !var8.isAir()) {
                  var0.setBlockRaw(var2 + var6, var3 + var5, var4 + var7, var8);
               }
            }
         }
      }
   }

   static {
      String[] var0 = new String[]{
         "Шале біля схилу",
         "Дім із патіо",
         "Пентхаус",
         "Лісова майстерня",
         "Будинок на воді",
         "Круглий притулок",
         "Ратуша",
         "Ринок під арками",
         "Бібліотека",
         "Готель із галереєю",
         "Стадіон",
         "Павільйон виставки",
         "Форт чотирьох веж",
         "Замкова брама",
         "Піраміда сонця",
         "Пагода",
         "Форпост",
         "Колізей",
         "Маяк",
         "Вантовий міст",
         "Акведук",
         "Колонада",
         "Радіовежа",
         "Квітковий фонтан",
         "Брама зорельотів",
         "Гексабаза",
         "Небесна верф",
         "Кристалічний сад",
         "Купол зв’язку",
         "Ворота пустоти"
      };

      for (int var1 = 0; var1 < var0.length; var1++) {
         String var2 = "Design_" + (var1 + 1);
         PRESETS.add(new OfflinePresetLibrary.PresetInfo(var2, var0[var1], CATEGORIES[1 + var1 / 6], "design" + var1, 53, 31, 49, "", "", "", "", ""));
      }

      AtlasBlueprints.register(PRESETS);
      CatalogExtensions.register(PRESETS);
   }

   public static class PresetInfo {
      public final String id;
      public final String name;
      public final String category;
      public final String archetype;
      public final int w;
      public final int h;
      public final int l;
      public final String wall;
      public final String trim;
      public final String floor;
      public final String glass;
      public final String light;

      public PresetInfo(
         String var1, String var2, String var3, String var4, int var5, int var6, int var7, String var8, String var9, String var10, String var11, String var12
      ) {
         this.id = var1;
         this.name = var2;
         this.category = var3;
         this.archetype = var4;
         this.w = var5;
         this.h = var6;
         this.l = var7;
         this.wall = var8;
         this.trim = var9;
         this.floor = var10;
         this.glass = var11;
         this.light = var12;
      }
   }
}
