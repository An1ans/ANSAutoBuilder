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

   public static List<OfflinePresetLibrary.PresetInfo> getFiltered(String string51, String string52) {
      ArrayList arrayList4 = new ArrayList();
      String string53 = string52 == null ? "" : string52.trim().toLowerCase(java.util.Locale.ROOT);

      for (OfflinePresetLibrary.PresetInfo presetInfo2 : PRESETS) {
         boolean flag31 = "Всі".equals(string51) || presetInfo2.category.equals(string51);
         boolean flag32 = string53.isEmpty()
            || presetInfo2.name.toLowerCase(java.util.Locale.ROOT).contains(string53)
            || presetInfo2.archetype.toLowerCase(java.util.Locale.ROOT).contains(string53)
            || presetInfo2.category.toLowerCase(java.util.Locale.ROOT).contains(string53);
         if (flag31 && flag32) {
            arrayList4.add(presetInfo2);
         }
      }

      return arrayList4;
   }

   private static StudioDocument market(StudioDocument studioDocument20, BlockEntry blockEntry48, BlockEntry blockEntry49, BlockEntry blockEntry50, BlockEntry blockEntry51, BlockEntry blockEntry52) {
      BlockEntry blockEntry53 = BlockEntry.parse("minecraft:stained_hardened_clay:11");
      fillRect(studioDocument20, 0, 0, 0, 47, 0, 31, blockEntry50);
      hollowBox(studioDocument20, 1, 1, 4, 46, 8, 30, blockEntry48);
      fillRect(studioDocument20, 1, 8, 4, 46, 8, 30, blockEntry48);
      fillRect(studioDocument20, 2, 1, 5, 45, 1, 29, BlockEntry.AIR);
      fillRect(studioDocument20, 2, 1, 4, 45, 5, 4, blockEntry51);

      for (int index247 : new int[]{1, 9, 17, 21, 26, 30, 38, 46}) {
         fillRect(studioDocument20, index247, 1, 3, index247, 7, 4, blockEntry48);
      }

      fillRect(studioDocument20, 22, 1, 4, 25, 4, 4, BlockEntry.AIR);
      fillRect(studioDocument20, 0, 6, 1, 47, 6, 5, blockEntry53);
      fillRect(studioDocument20, 0, 7, 1, 47, 7, 4, blockEntry49);
      fillRect(studioDocument20, 14, 7, 2, 32, 13, 3, blockEntry53);
      String[] stringArray9 = new String[]{"01110011111011111", "10001000100010000", "11111000100011110", "10001000100010001", "10001000100011110"};

      for (int index248 = 0; index248 < 5; index248++) {
         for (int index249 = 0; index249 < 17; index249++) {
            if (stringArray9[index248].charAt(index249) == '1') {
               studioDocument20.setBlockRaw(31 - index249, 12 - index248, 1, blockEntry48);
            }
         }
      }

      for (int index250 = 4; index250 <= 44; index250 += 5) {
         studioDocument20.setBlockRaw(index250, 6, 2, blockEntry52);

         for (int index251 = 7; index251 <= 28; index251 += 5) {
            studioDocument20.setBlockRaw(index250, 8, index251, blockEntry52);
         }
      }

      for (int index252 : new int[]{1, 46}) {
         for (int index253 = 7; index253 < 28; index253 += 6) {
            fillRect(studioDocument20, index252, 2, index253, index252, 5, index253 + 3, blockEntry51);
         }
      }

      for (int index254 : new int[]{6, 12, 18, 29, 35, 41}) {
         fillRect(studioDocument20, index254, 0, 12, index254, 0, 23, blockEntry53);

         for (int index255 : new int[]{11, 24}) {
            fillRect(studioDocument20, index254, 1, index255, index254, 3, index255, blockEntry49);
            studioDocument20.setBlockRaw(index254, 4, index255, blockEntry52);
         }

         fillRect(studioDocument20, index254, 5, 11, index254, 5, 24, blockEntry48);
      }

      return studioDocument20;
   }

   public static StudioDocument buildPreset(OfflinePresetLibrary.PresetInfo presetInfo2) {
      StudioDocument studioDocument20 = CatalogExtensions.buildIfVariant(presetInfo2);
      if (studioDocument20 != null) {
         return studioDocument20;
      } else if (presetInfo2.archetype.startsWith(ArchPresets.PREFIX)) {
         return ArchPresets.build(presetInfo2);
      } else if (presetInfo2.archetype.startsWith("atlas")) {
         return AtlasBlueprints.build(Integer.parseInt(presetInfo2.archetype.substring(5)), presetInfo2.id);
      } else if (presetInfo2.archetype.startsWith("design")) {
         return Blueprints.preset(Integer.parseInt(presetInfo2.archetype.substring(6)), presetInfo2.id);
      } else {
         StudioDocument studioDocument21 = new StudioDocument(presetInfo2.id, presetInfo2.w, presetInfo2.h, presetInfo2.l);
         BlockEntry blockEntry48 = BlockEntry.parse(presetInfo2.wall);
         BlockEntry blockEntry49 = BlockEntry.parse(presetInfo2.trim);
         BlockEntry blockEntry50 = BlockEntry.parse(presetInfo2.floor);
         BlockEntry blockEntry51 = BlockEntry.parse(presetInfo2.glass);
         BlockEntry blockEntry52 = BlockEntry.parse(presetInfo2.light);
         int value169 = presetInfo2.w;
         int value170 = presetInfo2.h;
         int value171 = presetInfo2.l;
         int value172 = value169 / 2;
         int value173 = value171 / 2;
         if ("atb".equals(presetInfo2.archetype)) {
            return market(studioDocument21, blockEntry48, blockEntry49, blockEntry50, blockEntry51, blockEntry52);
         } else {
            if ("castle".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);
               hollowBox(studioDocument21, 4, 1, 4, value169 - 5, 9, value171 - 5, blockEntry48);

               for (int index247 = 4; index247 <= value169 - 5; index247 += 2) {
                  studioDocument21.setBlockRaw(index247, 10, 4, blockEntry49);
                  studioDocument21.setBlockRaw(index247, 10, value171 - 5, blockEntry49);
               }

               for (int index248 = 4; index248 <= value171 - 5; index248 += 2) {
                  studioDocument21.setBlockRaw(4, 10, index248, blockEntry49);
                  studioDocument21.setBlockRaw(value169 - 5, 10, index248, blockEntry49);
               }

               int[][] intArray13 = new int[][]{{4, 4}, {value169 - 5, 4}, {4, value171 - 5}, {value169 - 5, value171 - 5}};

               for (int[] intArray14 : intArray13) {
                  cylinder(studioDocument21, intArray14[0], 1, intArray14[1], 3, 14, blockEntry48, true);
                  cone(studioDocument21, intArray14[0], 15, intArray14[1], 4, 8, blockEntry49);
                  studioDocument21.setBlockRaw(intArray14[0], 23, intArray14[1], BlockEntry.parse("minecraft:gold_block"));
               }

               hollowBox(studioDocument21, value172 - 5, 1, value173 - 5, value172 + 5, 17, value173 + 5, blockEntry48);
               cone(studioDocument21, value172, 18, value173, 6, 9, blockEntry49);
               studioDocument21.setBlockRaw(value172, 27, value173, BlockEntry.parse("minecraft:gold_block"));
               clearBox(studioDocument21, value172 - 2, 1, 4, value172 + 2, 5, 5);
               studioDocument21.setBlockRaw(value172 - 2, 5, 3, blockEntry52);
               studioDocument21.setBlockRaw(value172 + 2, 5, 3, blockEntry52);
            } else if ("pagoda".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);
               byte value174 = 1;
               int value175 = 7;

               for (int index249 = 0; index249 < 4 && value174 + 5 < value170; index249++) {
                  hollowBox(studioDocument21, value172 - value175 + 2, value174, value173 - value175 + 2, value172 + value175 - 2, value174 + 3, value173 + value175 - 2, blockEntry48);
                  studioDocument21.setBlockRaw(value172, value174 + 2, value173 - value175 + 2, blockEntry52);
                  studioDocument21.setBlockRaw(value172, value174 + 2, value173 + value175 - 2, blockEntry52);

                  for (int index250 = -value175; index250 <= value175; index250++) {
                     for (int index251 = -value175; index251 <= value175; index251++) {
                        int value176 = Math.max(Math.abs(index250), Math.abs(index251));
                        if (value176 >= value175 - 2 && value176 <= value175) {
                           studioDocument21.setBlockRaw(value172 + index250, value174 + 4 + (value176 == value175 ? 1 : 0), value173 + index251, blockEntry49);
                        }
                     }
                  }

                  value174 += 5;
                  value175 = Math.max(3, value175 - 1);
               }

               for (int index252 = value174; index252 < value170; index252++) {
                  studioDocument21.setBlockRaw(value172, index252, value173, BlockEntry.parse("minecraft:gold_block"));
               }
            } else if ("bio_dome".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);
               AdvancedGenerators.Params params2 = new AdvancedGenerators.Params();
               params2.type = AdvancedGenerators.GenType.DOME;
               params2.variant = 0;
               params2.width = value169;
               params2.height = value170;
               params2.length = value171;
               params2.hollow = true;
               params2.primary = blockEntry48;
               params2.secondary = blockEntry49;
               StudioDocument studioDocument22 = AdvancedGenerators.generate(params2);
               blit(studioDocument21, studioDocument22, 0, 0, 0);

               for (int index253 = 0; index253 < value169; index253++) {
                  for (int index254 = 0; index254 < value170; index254++) {
                     if (!studioDocument22.getBlock(index253, index254, value173).isAir()) {
                        studioDocument21.setBlockRaw(index253, index254, value173, blockEntry49);
                     }
                  }
               }

               for (int index255 = 0; index255 < value171; index255++) {
                  for (int index256 = 0; index256 < value170; index256++) {
                     if (!studioDocument22.getBlock(value172, index256, index255).isAir()) {
                        studioDocument21.setBlockRaw(value172, index256, index255, blockEntry49);
                     }
                  }
               }

               AdvancedGenerators.Params params3 = new AdvancedGenerators.Params();
               params3.type = AdvancedGenerators.GenType.TREE;
               params3.variant = 0;
               params3.width = 9;
               params3.height = 10;
               blit(studioDocument21, AdvancedGenerators.generate(params3), value172 - 4, 1, value173 - 4);
            } else if ("fusion_ring".equals(presetInfo2.archetype)) {
               int value177 = Math.min(value169, value171) / 2 - 2;

               for (int index257 = 0; index257 < value169; index257++) {
                  for (int index258 = 0; index258 < value171; index258++) {
                     double value178 = Math.hypot(index257 - value172, index258 - value173);
                     if (Math.abs(value178 - value177) <= 2.2) {
                        for (int index259 = 2; index259 <= 6; index259++) {
                           boolean flag31 = Math.abs(value178 - value177) >= 1.2 || index259 == 2 || index259 == 6;
                           studioDocument21.setBlockRaw(index257, index259, index258, flag31 ? ((index257 + index258) % 3 == 0 ? blockEntry49 : blockEntry48) : blockEntry52);
                        }
                     }

                     if (value178 <= 4.0) {
                        studioDocument21.setBlockRaw(index257, 0, index258, blockEntry50);
                     }
                  }
               }

               for (int index260 = 0; index260 < 4; index260++) {
                  double value179 = index260 * Math.PI / 2.0;
                  int value180 = value172 + (int)Math.round(Math.cos(value179) * value177);
                  int value181 = value173 + (int)Math.round(Math.sin(value179) * value177);
                  cylinder(studioDocument21, value180, 0, value181, 1, 2, blockEntry49, false);
               }
            } else if ("onion_dome".equals(presetInfo2.archetype)) {
               cylinder(studioDocument21, value172, 0, value173, 6, 8, BlockEntry.parse("minecraft:quartz_block"), true);
               AdvancedGenerators.Params params4 = new AdvancedGenerators.Params();
               params4.type = AdvancedGenerators.GenType.DOME;
               params4.variant = 1;
               params4.width = value169 - 2;
               params4.height = value170 - 7;
               params4.length = value171 - 2;
               params4.hollow = true;
               params4.primary = blockEntry48;
               params4.secondary = blockEntry49;
               blit(studioDocument21, AdvancedGenerators.generate(params4), 1, 7, 1);
               studioDocument21.setBlockRaw(value172, value170 - 1, value173, blockEntry49);
            } else if ("sky_island".equals(presetInfo2.archetype)) {
               Random random2 = new Random(42L);

               for (int index261 = 0; index261 < 12; index261++) {
                  double value182 = 1.0 - index261 / 11.0;
                  double value183 = value169 / 2.2 * Math.pow(1.0 - value182 * 0.85, 0.7);

                  for (int index262 = 0; index262 < value169; index262++) {
                     for (int index263 = 0; index263 < value171; index263++) {
                        if (Math.hypot(index262 - value172, index263 - value173) <= value183 + (random2.nextDouble() - 0.5) * 1.4) {
                           studioDocument21.setBlockRaw(index262, index261, index263, index261 == 11 ? blockEntry49 : (index261 >= 9 ? blockEntry48 : blockEntry50));
                        }
                     }
                  }
               }

               AdvancedGenerators.Params params5 = new AdvancedGenerators.Params();
               params5.type = AdvancedGenerators.GenType.TREE;
               params5.variant = 2;
               params5.width = 13;
               params5.height = 13;
               blit(studioDocument21, AdvancedGenerators.generate(params5), value172 - 6, 12, value173 - 6);
            } else if ("mushroom_hut".equals(presetInfo2.archetype)) {
               cylinder(studioDocument21, value172, 0, value173, 4, 8, blockEntry50, true);
               clearBox(studioDocument21, value172 - 1, 1, value173 - 4, value172 + 1, 3, value173 - 3);
               AdvancedGenerators.Params params6 = new AdvancedGenerators.Params();
               params6.type = AdvancedGenerators.GenType.MUSHROOM;
               params6.variant = 0;
               params6.width = value169 - 2;
               params6.height = value170 - 4;
               blit(studioDocument21, AdvancedGenerators.generate(params6), 1, 4, 1);
               studioDocument21.setBlockRaw(value172, 1, value173, blockEntry52);
            } else if ("arch_bridge".equals(presetInfo2.archetype) || "susp_bridge".equals(presetInfo2.archetype)) {
               for (int index264 = 0; index264 < value169; index264++) {
                  for (int index265 = 1; index265 < value171 - 1; index265++) {
                     studioDocument21.setBlockRaw(index264, 6, index265, blockEntry50);
                     if (index265 == 1 || index265 == value171 - 2) {
                        studioDocument21.setBlockRaw(index264, 7, index265, blockEntry51);
                        if (index264 % 4 == 0) {
                           studioDocument21.setBlockRaw(index264, 8, index265, blockEntry52);
                        }
                     }
                  }

                  double value184 = (double)(index264 - value172) / value172;
                  int value185 = (int)Math.round(5.0 * Math.sqrt(Math.max(0.0, 1.0 - value184 * value184)));

                  for (int index266 = 0; index266 <= value185; index266++) {
                     if (index266 == value185 || index264 < 3 || index264 > value169 - 4) {
                        studioDocument21.setBlockRaw(index264, index266, 1, blockEntry48);
                        studioDocument21.setBlockRaw(index264, index266, value171 - 2, blockEntry48);
                     }
                  }
               }

               if ("susp_bridge".equals(presetInfo2.archetype)) {
                  int[] intArray15 = new int[]{value169 / 4, value169 * 3 / 4};

                  for (int index267 : intArray15) {
                     for (int index268 = 0; index268 < value170; index268++) {
                        studioDocument21.setBlockRaw(index267, index268, 1, blockEntry49);
                        studioDocument21.setBlockRaw(index267, index268, value171 - 2, blockEntry49);
                     }

                     for (int index269 = 1; index269 <= value171 - 2; index269++) {
                        studioDocument21.setBlockRaw(index267, value170 - 3, index269, blockEntry49);
                     }
                  }
               }
            } else if ("rocket".equals(presetInfo2.archetype)) {
               cylinder(studioDocument21, value172, 4, value173, 3, 20, blockEntry48, true);
               cone(studioDocument21, value172, 24, value173, 3, 9, blockEntry49);

               for (int index270 = 0; index270 < 4; index270++) {
                  int value186 = index270 == 0 ? 1 : (index270 == 1 ? -1 : 0);
                  int value187 = index270 == 2 ? 1 : (index270 == 3 ? -1 : 0);

                  for (int index271 = 3; index271 <= 6; index271++) {
                     for (int index272 = 0; index272 < 8 - index271; index272++) {
                        studioDocument21.setBlockRaw(value172 + value186 * index271, index272, value173 + value187 * index271, blockEntry49);
                     }
                  }
               }

               studioDocument21.setBlockRaw(value172, 18, value173 - 3, blockEntry51);
               studioDocument21.setBlockRaw(value172, 19, value173 - 3, blockEntry51);
               studioDocument21.setBlockRaw(value172, 3, value173, blockEntry52);
            } else if ("arena".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);

               for (int index273 = 1; index273 < value170; index273++) {
                  double value188 = value172 - 1 - (index273 < 5 ? 0 : 1);
                  double value189 = value173 - 1 - (index273 < 5 ? 0 : 1);

                  for (int index274 = 0; index274 < value169; index274++) {
                     for (int index275 = 0; index275 < value171; index275++) {
                        double value190 = Math.hypot((index274 - value172) / value188, (index275 - value173) / value189);
                        if (value190 >= 0.88 && value190 <= 1.0 && (index273 % 4 != 2 || (index274 + index275) % 3 == 0)) {
                           studioDocument21.setBlockRaw(index274, index273, index275, index273 == value170 - 1 ? blockEntry49 : blockEntry48);
                        }
                     }
                  }
               }
            } else if ("sawtooth_hall".equals(presetInfo2.archetype) || "arch_hangar".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);
               hollowBox(studioDocument21, 0, 1, 0, value169 - 1, 8, value171 - 1, blockEntry48);

               for (int index276 = 2; index276 < value169 - 2; index276 += 4) {
                  for (int index277 = 2; index277 <= 6; index277++) {
                     studioDocument21.setBlockRaw(index276, index277, 0, blockEntry51);
                     studioDocument21.setBlockRaw(index276 + 1, index277, 0, blockEntry51);
                     studioDocument21.setBlockRaw(index276, index277, value171 - 1, blockEntry51);
                     studioDocument21.setBlockRaw(index276 + 1, index277, value171 - 1, blockEntry51);
                  }
               }

               AdvancedGenerators.Params params7 = new AdvancedGenerators.Params();
               params7.type = AdvancedGenerators.GenType.ROOF;
               params7.variant = "sawtooth_hall".equals(presetInfo2.archetype) ? 5 : 3;
               params7.width = value169;
               params7.height = value170 - 8;
               params7.length = value171;
               params7.primary = blockEntry49;
               params7.secondary = blockEntry48;
               blit(studioDocument21, AdvancedGenerators.generate(params7), 0, 8, 0);
               clearBox(studioDocument21, value172 - 2, 1, 0, value172 + 2, 4, 0);
            } else if (!"wizard_tower".equals(presetInfo2.archetype) && !"lighthouse".equals(presetInfo2.archetype) && !"ebf_tower".equals(presetInfo2.archetype)) {
               fillRect(studioDocument21, 0, 0, 0, value169 - 1, 0, value171 - 1, blockEntry50);
               hollowBox(studioDocument21, 1, 1, 1, value169 - 2, value170 - 5, value171 - 2, blockEntry48);

               for (int index278 = 3; index278 < value169 - 3; index278 += 3) {
                  for (int index279 = 2; index279 < value170 - 6; index279++) {
                     studioDocument21.setBlockRaw(index278, index279, 1, blockEntry51);
                     studioDocument21.setBlockRaw(index278, index279, value171 - 2, blockEntry51);
                  }
               }

               for (int index280 = 1; index280 < value170 - 4; index280++) {
                  studioDocument21.setBlockRaw(1, index280, 1, blockEntry49);
                  studioDocument21.setBlockRaw(value169 - 2, index280, 1, blockEntry49);
                  studioDocument21.setBlockRaw(1, index280, value171 - 2, blockEntry49);
                  studioDocument21.setBlockRaw(value169 - 2, index280, value171 - 2, blockEntry49);
               }

               clearBox(studioDocument21, value172 - 1, 1, 1, value172 + 1, 4, 1);
               AdvancedGenerators.Params params8 = new AdvancedGenerators.Params();
               params8.type = "observatory".equals(presetInfo2.archetype) ? AdvancedGenerators.GenType.DOME : AdvancedGenerators.GenType.ROOF;
               params8.variant = "cathedral".equals(presetInfo2.archetype) ? 0 : ("sakura_gazebo".equals(presetInfo2.archetype) ? 4 : 1);
               params8.width = value169;
               params8.height = 5;
               params8.length = value171;
               params8.primary = blockEntry49;
               params8.secondary = blockEntry48;
               blit(studioDocument21, AdvancedGenerators.generate(params8), 0, value170 - 5, 0);
               studioDocument21.setBlockRaw(value172, value170 - 6, value173, blockEntry52);
            } else {
               int value191 = Math.max(3, Math.min(value169, value171) / 2 - 2);

               for (int index281 = 0; index281 < value170 - 9; index281++) {
                  BlockEntry blockEntry53 = "lighthouse".equals(presetInfo2.archetype) && index281 / 3 % 2 == 1 ? blockEntry49 : blockEntry48;
                  cylinder(studioDocument21, value172, index281, value173, value191, 1, blockEntry53, true);
               }

               if ("lighthouse".equals(presetInfo2.archetype)) {
                  cylinder(studioDocument21, value172, value170 - 9, value173, value191, 3, blockEntry51, true);
                  studioDocument21.setBlockRaw(value172, value170 - 8, value173, blockEntry52);
                  cone(studioDocument21, value172, value170 - 6, value173, value191 + 1, 5, blockEntry49);
               } else {
                  cylinder(studioDocument21, value172, value170 - 10, value173, value191 + 1, 2, blockEntry49, true);
                  cone(studioDocument21, value172, value170 - 8, value173, value191 + 2, 8, blockEntry49);
               }
            }

            return studioDocument21;
         }
      }
   }

   public static StudioDocument generateByPrompt(String string51) {
      String string52 = string51 == null ? "" : string51.toLowerCase(java.util.Locale.ROOT);
      if (!string52.contains("атб") && !string52.contains("atb") && !string52.contains("супермаркет")) {
         for (OfflinePresetLibrary.PresetInfo presetInfo2 : PRESETS) {
            if (string52.contains(presetInfo2.name.toLowerCase(Locale.ROOT))) {
               return buildPreset(presetInfo2);
            }
         }

         int[] intArray13 = parseDimensions(string52);
         String string53 = "bio_dome";
         if (string52.contains("замок") || string52.contains("castle") || string52.contains("фортец")) {
            string53 = "castle";
         } else if (string52.contains("пагод") || string52.contains("pagoda") || string52.contains("япон")) {
            string53 = "pagoda";
         } else if (string52.contains("міст") || string52.contains("bridge")) {
            string53 = "arch_bridge";
         } else if (string52.contains("ракет") || string52.contains("rocket")) {
            string53 = "rocket";
         } else if (string52.contains("гриб") || string52.contains("mushroom")) {
            string53 = "mushroom_hut";
         } else if (string52.contains("острів") || string52.contains("island")) {
            string53 = "sky_island";
         } else if (string52.contains("вежа") || string52.contains("маяк") || string52.contains("tower")) {
            string53 = "wizard_tower";
         } else if (string52.contains("цех") || string52.contains("завод") || string52.contains("factory")) {
            string53 = "sawtooth_hall";
         } else if (string52.contains("купол") || string52.contains("dome")) {
            string53 = "bio_dome";
         }

         int value169 = intArray13 != null ? intArray13[0] : 23;
         int value170 = intArray13 != null ? intArray13[1] : 16;
         int value171 = intArray13 != null ? intArray13[2] : 23;
         OfflinePresetLibrary.PresetInfo presetInfo3 = new OfflinePresetLibrary.PresetInfo(
            "ai_build",
            "AI Build",
            "AI",
            string53,
            value169,
            value170,
            value171,
            "minecraft:quartz_block",
            "minecraft:stained_hardened_clay:11",
            "minecraft:stonebrick",
            "minecraft:stained_glass:3",
            "minecraft:glowstone"
         );
         return buildPreset(presetInfo3);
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

   private static int[] parseDimensions(String string51) {
      Matcher matcher2 = DIM_PATTERN.matcher(string51);
      return matcher2.find()
         ? new int[]{
            Math.max(9, Math.min(96, Integer.parseInt(matcher2.group(1)))),
            Math.max(6, Math.min(64, Integer.parseInt(matcher2.group(2)))),
            Math.max(9, Math.min(96, Integer.parseInt(matcher2.group(3))))
         }
         : null;
   }

   private static void fillRect(StudioDocument studioDocument20, int value169, int value170, int value171, int value172, int value173, int value174, BlockEntry blockEntry48) {
      for (int index247 = value169; index247 <= value172; index247++) {
         for (int index248 = value170; index248 <= value173; index248++) {
            for (int index249 = value171; index249 <= value174; index249++) {
               studioDocument20.setBlockRaw(index247, index248, index249, blockEntry48);
            }
         }
      }
   }

   private static void clearBox(StudioDocument studioDocument20, int value169, int value170, int value171, int value172, int value173, int value174) {
      for (int index247 = value169; index247 <= value172; index247++) {
         for (int index248 = value170; index248 <= value173; index248++) {
            for (int index249 = value171; index249 <= value174; index249++) {
               studioDocument20.setBlockRaw(index247, index248, index249, BlockEntry.AIR);
            }
         }
      }
   }

   private static void hollowBox(StudioDocument studioDocument20, int value169, int value170, int value171, int value172, int value173, int value174, BlockEntry blockEntry48) {
      for (int index247 = value169; index247 <= value172; index247++) {
         for (int index248 = value170; index248 <= value173; index248++) {
            for (int index249 = value171; index249 <= value174; index249++) {
               if (index247 == value169 || index247 == value172 || index249 == value171 || index249 == value174) {
                  studioDocument20.setBlockRaw(index247, index248, index249, blockEntry48);
               }
            }
         }
      }
   }

   private static void cylinder(StudioDocument studioDocument20, int value169, int value170, int value171, int value172, int value173, BlockEntry blockEntry48, boolean flag31) {
      for (int index247 = value170; index247 < value170 + value173; index247++) {
         for (int index248 = -value172; index248 <= value172; index248++) {
            for (int index249 = -value172; index249 <= value172; index249++) {
               double value174 = Math.hypot(index248, index249);
               if (value174 <= value172 + 0.2 && (!flag31 || value174 >= value172 - 0.9)) {
                  studioDocument20.setBlockRaw(value169 + index248, index247, value171 + index249, blockEntry48);
               }
            }
         }
      }
   }

   private static void cone(StudioDocument studioDocument20, int value169, int value170, int value171, int value172, int value173, BlockEntry blockEntry48) {
      for (int index247 = 0; index247 < value173; index247++) {
         double value174 = value172 * (1.0 - (double)index247 / Math.max(1, value173));

         for (int index248 = -value172; index248 <= value172; index248++) {
            for (int index249 = -value172; index249 <= value172; index249++) {
               if (Math.hypot(index248, index249) <= value174 + 0.2) {
                  studioDocument20.setBlockRaw(value169 + index248, value170 + index247, value171 + index249, blockEntry48);
               }
            }
         }
      }
   }

   private static void blit(StudioDocument studioDocument20, StudioDocument studioDocument21, int value169, int value170, int value171) {
      for (int index247 = 0; index247 < studioDocument21.getHeight(); index247++) {
         for (int index248 = 0; index248 < studioDocument21.getWidth(); index248++) {
            for (int index249 = 0; index249 < studioDocument21.getLength(); index249++) {
               BlockEntry block8 = studioDocument21.getBlock(index248, index247, index249);
               if (block8 != null && !block8.isAir()) {
                  studioDocument20.setBlockRaw(value169 + index248, value170 + index247, value171 + index249, block8);
               }
            }
         }
      }
   }

   static {
      String[] stringArray9 = new String[]{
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

      for (int index247 = 0; index247 < stringArray9.length; index247++) {
         String string51 = "Design_" + (index247 + 1);
         PRESETS.add(new OfflinePresetLibrary.PresetInfo(string51, stringArray9[index247], CATEGORIES[1 + index247 / 6], "design" + index247, 53, 31, 49, "", "", "", "", ""));
      }

      AtlasBlueprints.register(PRESETS);
      CatalogExtensions.register(PRESETS);
      ArchPresets.register(PRESETS);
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
         String string51, String string52, String string53, String string54, int value169, int value170, int value171, String string55, String string56, String string57, String string58, String string59
      ) {
         this.id = string51;
         this.name = string52;
         this.category = string53;
         this.archetype = string54;
         this.w = value169;
         this.h = value170;
         this.l = value171;
         this.wall = string55;
         this.trim = string56;
         this.floor = string57;
         this.glass = string58;
         this.light = string59;
      }
   }
}
