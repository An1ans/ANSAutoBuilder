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

   public static BlockEntry mapTo1710(String var0) {
      if (var0 == null) {
         return BlockEntry.AIR;
      } else {
         String var1 = var0.trim();
         String var2 = var1.toLowerCase(Locale.ROOT);
         HashMap var3 = new HashMap();
         int var4 = var2.indexOf(91);
         if (var4 >= 0) {
            for (String var8 : var2.substring(var4 + 1).replace("]", "").split(",")) {
               String[] var9 = var8.split("=", 2);
               if (var9.length == 2) {
                  var3.put(var9[0], var9[1]);
               }
            }
         }

         String var18 = var4 < 0 ? var1 : var1.substring(0, var4);
         String var19 = var18;
         int var20 = 0;
         int var21 = var18.lastIndexOf(58);
         if (var21 > 0 && var18.substring(var21 + 1).matches("[0-9]{1,2}")) {
            var20 = Integer.parseInt(var18.substring(var21 + 1));
            var19 = var18.substring(0, var21);
         }

         if (!var19.contains(":")) {
            var19 = "minecraft:" + var19;
         }

         Block var22 = (Block)GameData.getBlockRegistry().func_82594_a(var19);
         if (var22 == null || var22 == Blocks.field_150350_a) {
            var22 = Block.func_149684_b(var19);
         }

         if (var22 != null && var22 != Blocks.field_150350_a && !var19.startsWith("minecraft:")) {
            return new BlockEntry(var22, var20);
         } else if (var4 < 0 && var22 != null && var22 != Blocks.field_150350_a) {
            return new BlockEntry(var22, var20);
         } else {
            int var10 = var2.indexOf(91);
            if (var10 > 0) {
               var2 = var2.substring(0, var10);
            }

            String var11 = var2.startsWith("minecraft:") ? var2.substring(10) : var2;
            if (!var2.startsWith("minecraft:") && var2.contains(":")) {
               return BlockEntry.AIR;
            } else {
               String[] var12 = new String[]{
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

               for (int var13 = 0; var13 < var12.length; var13++) {
                  String var14 = var12[var13] + "_";
                  if (var11.startsWith(var14)) {
                     String var15 = var11.substring(var14.length());
                     String var16 = null;
                     if (var15.equals("wool") || var15.equals("carpet") || var15.equals("stained_glass") || var15.equals("stained_glass_pane")) {
                        var16 = var15;
                     } else if (var15.equals("terracotta") || var15.equals("concrete") || var15.equals("concrete_powder") || var15.equals("glazed_terracotta")) {
                        var16 = "stained_hardened_clay";
                     }

                     if (var16 != null) {
                        return parse("minecraft:" + var16 + ":" + var13);
                     }
                  }
               }

               String[] var23 = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};

               for (int var24 = var23.length - 1; var24 >= 0; var24--) {
                  String var26 = var23[var24];
                  String var28 = var11.startsWith("stripped_") ? var11.substring(9) : var11;
                  if (var28.equals(var26 + "_log") || var28.equals(var26 + "_wood")) {
                     int var29 = var28.endsWith("_wood") ? 12 : ("x".equals(var3.get("axis")) ? 4 : ("z".equals(var3.get("axis")) ? 8 : 0));
                     return parse("minecraft:" + (var24 >= 4 ? "log2" : "log") + ":" + (var24 % 4 + var29));
                  }

                  if (var28.equals(var26 + "_planks")) {
                     return parse("minecraft:planks:" + var24);
                  }

                  if (var28.equals(var26 + "_leaves")) {
                     return parse("minecraft:" + (var24 >= 4 ? "leaves2" : "leaves") + ":" + (var24 % 4 + 4));
                  }

                  if (var28.equals(var26 + "_slab")) {
                     String var17 = (String)var3.get("type");
                     return parse(
                        "minecraft:" + ("double".equals(var17) ? "double_wooden_slab" : "wooden_slab") + ":" + (var24 + ("top".equals(var17) ? 8 : 0))
                     );
                  }

                  if (var28.equals(var26 + "_stairs")) {
                     return parse("minecraft:" + var26 + "_stairs:" + stairMeta(var3));
                  }
               }

               if (var11.endsWith("_stairs")) {
                  String var25 = var11.substring(0, var11.length() - 7);
                  String var27 = var25.equals("stone_brick")
                     ? "stone_brick_stairs"
                     : (
                        var25.equals("cobblestone")
                           ? "stone_stairs"
                           : (
                              var25.equals("brick")
                                 ? "brick_stairs"
                                 : (
                                    var25.equals("quartz")
                                       ? "quartz_stairs"
                                       : (var25.equals("sandstone") ? "sandstone_stairs" : (var25.equals("nether_brick") ? "nether_brick_stairs" : null))
                                 )
                           )
                     );
                  if (var27 != null) {
                     return parse("minecraft:" + var27 + ":" + stairMeta(var3));
                  }
               }

               if (var11.equals("stone_bricks")
                  || var11.equals("mossy_stone_bricks")
                  || var11.equals("cracked_stone_bricks")
                  || var11.equals("chiseled_stone_bricks")) {
                  return parse(
                     "minecraft:stonebrick:" + (var11.startsWith("mossy") ? 1 : (var11.startsWith("cracked") ? 2 : (var11.startsWith("chiseled") ? 3 : 0)))
                  );
               } else if (var22 != null && var22 != Blocks.field_150350_a) {
                  return new BlockEntry(var22, var20);
               } else if (var2.equals("air") || var2.equals("minecraft:air") || var2.contains("cave_air") || var2.contains("void_air")) {
                  return BlockEntry.AIR;
               } else if (var2.contains("deepslate") || var2.contains("blackstone") || var2.contains("basalt")) {
                  return parse("minecraft:obsidian");
               } else if (var2.contains("white_concrete")) {
                  return parse("minecraft:stained_hardened_clay:0");
               } else if (var2.contains("orange_concrete")) {
                  return parse("minecraft:stained_hardened_clay:1");
               } else if (var2.contains("magenta_concrete")) {
                  return parse("minecraft:stained_hardened_clay:2");
               } else if (var2.contains("light_blue_concrete")) {
                  return parse("minecraft:stained_hardened_clay:3");
               } else if (var2.contains("yellow_concrete")) {
                  return parse("minecraft:stained_hardened_clay:4");
               } else if (var2.contains("lime_concrete")) {
                  return parse("minecraft:stained_hardened_clay:5");
               } else if (var2.contains("pink_concrete")) {
                  return parse("minecraft:stained_hardened_clay:6");
               } else if (var2.contains("gray_concrete")) {
                  return parse("minecraft:stained_hardened_clay:7");
               } else if (var2.contains("light_gray_concrete")) {
                  return parse("minecraft:stained_hardened_clay:8");
               } else if (var2.contains("cyan_concrete")) {
                  return parse("minecraft:stained_hardened_clay:9");
               } else if (var2.contains("purple_concrete")) {
                  return parse("minecraft:stained_hardened_clay:10");
               } else if (var2.contains("blue_concrete")) {
                  return parse("minecraft:stained_hardened_clay:11");
               } else if (var2.contains("brown_concrete")) {
                  return parse("minecraft:stained_hardened_clay:12");
               } else if (var2.contains("green_concrete")) {
                  return parse("minecraft:stained_hardened_clay:13");
               } else if (var2.contains("red_concrete")) {
                  return parse("minecraft:stained_hardened_clay:14");
               } else if (var2.contains("black_concrete")) {
                  return parse("minecraft:stained_hardened_clay:15");
               } else if (var2.contains("terracotta")) {
                  return parse("minecraft:hardened_clay");
               } else if (var2.contains("spruce_planks")) {
                  return parse("minecraft:planks:1");
               } else if (var2.contains("birch_planks")) {
                  return parse("minecraft:planks:2");
               } else if (var2.contains("jungle_planks")) {
                  return parse("minecraft:planks:3");
               } else if (var2.contains("acacia_planks")) {
                  return parse("minecraft:planks:4");
               } else if (var2.contains("dark_oak_planks")) {
                  return parse("minecraft:planks:5");
               } else if (var2.contains("oak_planks")) {
                  return parse("minecraft:planks:0");
               } else if (var2.contains("spruce_log") || var2.contains("dark_oak_log")) {
                  return parse("minecraft:log:1");
               } else if (var2.contains("birch_log")) {
                  return parse("minecraft:log:2");
               } else if (var2.contains("oak_log") || var2.contains("stripped_")) {
                  return parse("minecraft:log:0");
               } else if (var2.contains("quartz_brick") || var2.contains("smooth_quartz")) {
                  return parse("minecraft:quartz_block");
               } else if (var2.contains("andesite") || var2.contains("diorite") || var2.contains("granite") || var2.contains("tuff")) {
                  return parse("minecraft:stone");
               } else if (var2.contains("copper")) {
                  return parse("minecraft:brick_block");
               } else if (var2.contains("sea_lantern") || var2.contains("shroomlight") || var2.contains("froglight") || var2.contains("end_rod")) {
                  return parse("minecraft:glowstone");
               } else if (var2.contains("netherite") || var2.contains("anvil")) {
                  return parse("minecraft:iron_block");
               } else if (var2.contains("glass_pane")) {
                  return parse("minecraft:glass_pane");
               } else if (var2.contains("stained_glass")) {
                  return parse("minecraft:stained_glass:3");
               } else if (var2.contains("tinted_glass") || var2.contains("glass")) {
                  return parse("minecraft:glass");
               } else if (var2.contains("stone_bricks")) {
                  return parse("minecraft:stonebrick");
               } else if (var2.contains("mud_bricks") || var2.contains("bricks")) {
                  return parse("minecraft:brick_block");
               } else if (var2.contains("cobble")) {
                  return parse("minecraft:cobblestone");
               } else {
                  return var2.contains("lantern") ? parse("minecraft:torch") : parse(var2);
               }
            }
         }
      }
   }

   private static BlockEntry parse(String var0) {
      int var1 = var0.lastIndexOf(58);
      String var2 = var0;
      int var3 = 0;
      if (var1 > 0 && var0.substring(var1 + 1).matches("[0-9]{1,2}")) {
         var2 = var0.substring(0, var1);
         var3 = Integer.parseInt(var0.substring(var1 + 1));
      }

      Block var4 = (Block)GameData.getBlockRegistry().func_82594_a(var2);
      if (var4 == null || var4 == Blocks.field_150350_a) {
         var4 = Block.func_149684_b(var2);
      }

      return var4 != null && var4 != Blocks.field_150350_a ? new BlockEntry(var4, var3) : BlockEntry.parse(var0);
   }

   private static int stairMeta(Map<String, String> var0) {
      String var1 = (String)var0.get("facing");
      return ("west".equals(var1) ? 1 : ("south".equals(var1) ? 2 : ("north".equals(var1) ? 3 : 0))) + ("top".equals(var0.get("half")) ? 4 : 0);
   }
}
