package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public final class ModernBlockMapper {
   private ModernBlockMapper() {
   }

   public static BlockEntry mapTo1710(String string69) {
      if (string69 == null) {
         return BlockEntry.AIR;
      } else {
         String string70 = string69.trim();
         String string71 = string70.toLowerCase(Locale.ROOT);
         HashMap hashMap3 = new HashMap();
         int value201 = string71.indexOf(91);
         if (value201 >= 0) {
            for (String string72 : string71.substring(value201 + 1).replace("]", "").split(",")) {
               String[] stringArray11 = string72.split("=", 2);
               if (stringArray11.length == 2) {
                  hashMap3.put(stringArray11[0], stringArray11[1]);
               }
            }
         }

         String string73 = value201 < 0 ? string70 : string70.substring(0, value201);
         String string74 = string73;
         int value202 = 0;
         int value203 = string73.lastIndexOf(58);
         if (value203 > 0 && string73.substring(value203 + 1).matches("[0-9]{1,2}")) {
            value202 = Integer.parseInt(string73.substring(value203 + 1));
            string74 = string73.substring(0, value203);
         }

         if (!string74.contains(":")) {
            string74 = "minecraft:" + string74;
         }

         Block object3 = (Block)GameData.getBlockRegistry().getObject(string74);
         if (object3 == null || object3 == Blocks.air) {
            object3 = Block.getBlockFromName(string74);
         }

         if (object3 != null && object3 != Blocks.air && !string74.startsWith("minecraft:")) {
            return new BlockEntry(object3, value202);
         } else if (value201 < 0 && object3 != null && object3 != Blocks.air) {
            return new BlockEntry(object3, value202);
         } else {
            int value204 = string71.indexOf(91);
            if (value204 > 0) {
               string71 = string71.substring(0, value204);
            }

            String string75 = string71.startsWith("minecraft:") ? string71.substring(10) : string71;
            if (!string71.startsWith("minecraft:") && string71.contains(":")) {
               return BlockEntry.AIR;
            } else {
               String[] stringArray12 = new String[]{
                  "white",
                  "orange",
                  "magenta",
                  "light_blue",
                  "yellow",
                  "lime",
                  "pink",
                  "gray",
                  "light_gray",
                  "cyan",
                  "purple",
                  "blue",
                  "brown",
                  "green",
                  "red",
                  "black"
               };

               for (int index283 = 0; index283 < stringArray12.length; index283++) {
                  String string76 = stringArray12[index283] + "_";
                  if (string75.startsWith(string76)) {
                     String string77 = string75.substring(string76.length());
                     String string78 = null;
                     if (string77.equals("wool") || string77.equals("carpet") || string77.equals("stained_glass") || string77.equals("stained_glass_pane")) {
                        string78 = string77;
                     } else if (string77.equals("terracotta") || string77.equals("concrete") || string77.equals("concrete_powder") || string77.equals("glazed_terracotta")) {
                        string78 = "stained_hardened_clay";
                     }

                     if (string78 != null) {
                        return parse("minecraft:" + string78 + ":" + index283);
                     }
                  }
               }

               String[] stringArray13 = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};

               for (int index284 = stringArray13.length - 1; index284 >= 0; index284--) {
                  String string79 = stringArray13[index284];
                  String string80 = string75.startsWith("stripped_") ? string75.substring(9) : string75;
                  if (string80.equals(string79 + "_log") || string80.equals(string79 + "_wood")) {
                     int value205 = string80.endsWith("_wood") ? 12 : ("x".equals(hashMap3.get("axis")) ? 4 : ("z".equals(hashMap3.get("axis")) ? 8 : 0));
                     return parse("minecraft:" + (index284 >= 4 ? "log2" : "log") + ":" + (index284 % 4 + value205));
                  }

                  if (string80.equals(string79 + "_planks")) {
                     return parse("minecraft:planks:" + index284);
                  }

                  if (string80.equals(string79 + "_leaves")) {
                     return parse("minecraft:" + (index284 >= 4 ? "leaves2" : "leaves") + ":" + (index284 % 4 + 4));
                  }

                  if (string80.equals(string79 + "_slab")) {
                     String string81 = (String)hashMap3.get("type");
                     return parse(
                        "minecraft:" + ("double".equals(string81) ? "double_wooden_slab" : "wooden_slab") + ":" + (index284 + ("top".equals(string81) ? 8 : 0))
                     );
                  }

                  if (string80.equals(string79 + "_stairs")) {
                     return parse("minecraft:" + string79 + "_stairs:" + stairMeta(hashMap3));
                  }
               }

               if (string75.endsWith("_stairs")) {
                  String string82 = string75.substring(0, string75.length() - 7);
                  String string83 = string82.equals("stone_brick")
                     ? "stone_brick_stairs"
                     : (
                        string82.equals("cobblestone")
                           ? "stone_stairs"
                           : (
                              string82.equals("brick")
                                 ? "brick_stairs"
                                 : (
                                    string82.equals("quartz")
                                       ? "quartz_stairs"
                                       : (string82.equals("sandstone") ? "sandstone_stairs" : (string82.equals("nether_brick") ? "nether_brick_stairs" : null))
                                 )
                           )
                     );
                  if (string83 != null) {
                     return parse("minecraft:" + string83 + ":" + stairMeta(hashMap3));
                  }
               }

               if (string75.equals("stone_bricks")
                  || string75.equals("mossy_stone_bricks")
                  || string75.equals("cracked_stone_bricks")
                  || string75.equals("chiseled_stone_bricks")) {
                  return parse(
                     "minecraft:stonebrick:" + (string75.startsWith("mossy") ? 1 : (string75.startsWith("cracked") ? 2 : (string75.startsWith("chiseled") ? 3 : 0)))
                  );
               } else if (object3 != null && object3 != Blocks.air) {
                  return new BlockEntry(object3, value202);
               } else if (string71.equals("air") || string71.equals("minecraft:air") || string71.contains("cave_air") || string71.contains("void_air")) {
                  return BlockEntry.AIR;
               } else if (string71.contains("deepslate") || string71.contains("blackstone") || string71.contains("basalt")) {
                  return parse("minecraft:obsidian");
               } else if (string71.contains("white_concrete")) {
                  return parse("minecraft:stained_hardened_clay:0");
               } else if (string71.contains("orange_concrete")) {
                  return parse("minecraft:stained_hardened_clay:1");
               } else if (string71.contains("magenta_concrete")) {
                  return parse("minecraft:stained_hardened_clay:2");
               } else if (string71.contains("light_blue_concrete")) {
                  return parse("minecraft:stained_hardened_clay:3");
               } else if (string71.contains("yellow_concrete")) {
                  return parse("minecraft:stained_hardened_clay:4");
               } else if (string71.contains("lime_concrete")) {
                  return parse("minecraft:stained_hardened_clay:5");
               } else if (string71.contains("pink_concrete")) {
                  return parse("minecraft:stained_hardened_clay:6");
               } else if (string71.contains("gray_concrete")) {
                  return parse("minecraft:stained_hardened_clay:7");
               } else if (string71.contains("light_gray_concrete")) {
                  return parse("minecraft:stained_hardened_clay:8");
               } else if (string71.contains("cyan_concrete")) {
                  return parse("minecraft:stained_hardened_clay:9");
               } else if (string71.contains("purple_concrete")) {
                  return parse("minecraft:stained_hardened_clay:10");
               } else if (string71.contains("blue_concrete")) {
                  return parse("minecraft:stained_hardened_clay:11");
               } else if (string71.contains("brown_concrete")) {
                  return parse("minecraft:stained_hardened_clay:12");
               } else if (string71.contains("green_concrete")) {
                  return parse("minecraft:stained_hardened_clay:13");
               } else if (string71.contains("red_concrete")) {
                  return parse("minecraft:stained_hardened_clay:14");
               } else if (string71.contains("black_concrete")) {
                  return parse("minecraft:stained_hardened_clay:15");
               } else if (string71.contains("terracotta")) {
                  return parse("minecraft:hardened_clay");
               } else if (string71.contains("spruce_planks")) {
                  return parse("minecraft:planks:1");
               } else if (string71.contains("birch_planks")) {
                  return parse("minecraft:planks:2");
               } else if (string71.contains("jungle_planks")) {
                  return parse("minecraft:planks:3");
               } else if (string71.contains("acacia_planks")) {
                  return parse("minecraft:planks:4");
               } else if (string71.contains("dark_oak_planks")) {
                  return parse("minecraft:planks:5");
               } else if (string71.contains("oak_planks")) {
                  return parse("minecraft:planks:0");
               } else if (string71.contains("spruce_log") || string71.contains("dark_oak_log")) {
                  return parse("minecraft:log:1");
               } else if (string71.contains("birch_log")) {
                  return parse("minecraft:log:2");
               } else if (string71.contains("oak_log") || string71.contains("stripped_")) {
                  return parse("minecraft:log:0");
               } else if (string71.contains("quartz_brick") || string71.contains("smooth_quartz")) {
                  return parse("minecraft:quartz_block");
               } else if (string71.contains("andesite") || string71.contains("diorite") || string71.contains("granite") || string71.contains("tuff")) {
                  return parse("minecraft:stone");
               } else if (string71.contains("copper")) {
                  return parse("minecraft:brick_block");
               } else if (string71.contains("sea_lantern") || string71.contains("shroomlight") || string71.contains("froglight") || string71.contains("end_rod")) {
                  return parse("minecraft:glowstone");
               } else if (string71.contains("netherite") || string71.contains("anvil")) {
                  return parse("minecraft:iron_block");
               } else if (string71.contains("glass_pane")) {
                  return parse("minecraft:glass_pane");
               } else if (string71.contains("stained_glass")) {
                  return parse("minecraft:stained_glass:3");
               } else if (string71.contains("tinted_glass") || string71.contains("glass")) {
                  return parse("minecraft:glass");
               } else if (string71.contains("stone_bricks")) {
                  return parse("minecraft:stonebrick");
               } else if (string71.contains("mud_bricks") || string71.contains("bricks")) {
                  return parse("minecraft:brick_block");
               } else if (string71.contains("cobble")) {
                  return parse("minecraft:cobblestone");
               } else {
                  return string71.contains("lantern") ? parse("minecraft:torch") : parse(string71);
               }
            }
         }
      }
   }

   private static BlockEntry parse(String string69) {
      int value201 = string69.lastIndexOf(58);
      String string70 = string69;
      int value202 = 0;
      if (value201 > 0 && string69.substring(value201 + 1).matches("[0-9]{1,2}")) {
         string70 = string69.substring(0, value201);
         value202 = Integer.parseInt(string69.substring(value201 + 1));
      }

      Block object3 = (Block)GameData.getBlockRegistry().getObject(string70);
      if (object3 == null || object3 == Blocks.air) {
         object3 = Block.getBlockFromName(string70);
      }

      return object3 != null && object3 != Blocks.air ? new BlockEntry(object3, value202) : BlockEntry.parse(string69);
   }

   private static int stairMeta(Map<String, String> map3) {
      String string69 = (String)map3.get("facing");
      return ("west".equals(string69) ? 1 : ("south".equals(string69) ? 2 : ("north".equals(string69) ? 3 : 0))) + ("top".equals(map3.get("half")) ? 4 : 0);
   }
}
