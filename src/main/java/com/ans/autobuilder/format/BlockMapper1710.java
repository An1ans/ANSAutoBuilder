package com.ans.autobuilder.format;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public class BlockMapper1710 {
   private static final Map<String, Integer> COLOR_META = new HashMap<>();
   private static final Map<String, BlockMapper1710.MappedBlock> DIRECT_MAP = new HashMap<>();

   private static void reg(String string, Block block2, int number) {
      DIRECT_MAP.put(string, new BlockMapper1710.MappedBlock(block2, number, false));
   }

   public static BlockMapper1710.MappedBlock map(String string2) {
      if (string2 != null && !string2.isEmpty()) {
         int indexOf2 = string2.indexOf(91);
         String trim2 = (indexOf2 >= 0 ? string2.substring(0, indexOf2) : string2).trim();
         String lowerCase = trim2.toLowerCase(java.util.Locale.ROOT);
         int number2 = 0;
         if (indexOf2 >= 0) {
            int indexOf3 = string2.indexOf(93, indexOf2);
            String substring2 = indexOf3 > indexOf2 ? string2.substring(indexOf2 + 1, indexOf3) : string2.substring(indexOf2 + 1);
            String[] split2 = substring2.split(",");

            for (int number3 = 0; number3 < split2.length; number3++) {
               String trim3 = split2[number3].trim();
               if (trim3.startsWith("meta=")) {
                  try {
                     number2 = Integer.parseInt(trim3.substring(5).trim()) & 15;
                  } catch (NumberFormatException numberFormatException) {
                  }
               }
            }
         }

         BlockMapper1710.MappedBlock get2 = DIRECT_MAP.get(lowerCase);
         if (get2 != null) {
            return get2;
         } else {
            String string3 = lowerCase.startsWith("minecraft:") ? lowerCase.substring("minecraft:".length()) : lowerCase;

            for (Entry entry : COLOR_META.entrySet()) {
               String key = (String)entry.getKey();
               int value = (Integer)entry.getValue();
               if (string3.equals(key + "_wool")) {
                  return new BlockMapper1710.MappedBlock(Blocks.wool, value, false);
               }

               if (string3.equals(key + "_stained_glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.stained_glass, value, false);
               }

               if (string3.equals(key + "_stained_glass_pane")) {
                  return new BlockMapper1710.MappedBlock(Blocks.stained_glass_pane, value, false);
               }

               if (!string3.equals(key + "_terracotta") && !string3.equals(key + "_glazed_terracotta")) {
                  if (string3.equals(key + "_carpet")) {
                     return new BlockMapper1710.MappedBlock(Blocks.carpet, value, false);
                  }

                  if (!string3.equals(key + "_concrete") && !string3.equals(key + "_concrete_powder")) {
                     continue;
                  }

                  return new BlockMapper1710.MappedBlock(Blocks.wool, value, true);
               }

               return new BlockMapper1710.MappedBlock(Blocks.stained_hardened_clay, value, false);
            }

            Object object = Block.blockRegistry.getObject(trim2);
            if (object instanceof Block && object != Blocks.air) {
               return new BlockMapper1710.MappedBlock((Block)object, number2, false);
            } else {
               Block blockFromName = Block.getBlockFromName(lowerCase);
               if (blockFromName != null) {
                  return new BlockMapper1710.MappedBlock(blockFromName, number2, false);
               } else if (string3.contains("air")) {
                  return new BlockMapper1710.MappedBlock(Blocks.air, 0, false);
               } else if (string3.contains("glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.glass, 0, true);
               } else if (string3.contains("planks") || string3.contains("wood")) {
                  return new BlockMapper1710.MappedBlock(Blocks.planks, 0, true);
               } else {
                  return !string3.contains("deepslate") && !string3.contains("blackstone") && !string3.contains("basalt")
                     ? new BlockMapper1710.MappedBlock(Blocks.stone, 0, true)
                     : new BlockMapper1710.MappedBlock(Blocks.cobblestone, 0, true);
               }
            }
         }
      } else {
         return new BlockMapper1710.MappedBlock(Blocks.air, 0, false);
      }
   }

   static {
      String[] stringArray = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };

      for (int number4 = 0; number4 < stringArray.length; number4++) {
         COLOR_META.put(stringArray[number4], number4);
      }

      reg("minecraft:air", Blocks.air, 0);
      reg("minecraft:cave_air", Blocks.air, 0);
      reg("minecraft:void_air", Blocks.air, 0);
      reg("minecraft:grass_block", Blocks.grass, 0);
      reg("minecraft:coarse_dirt", Blocks.dirt, 1);
      reg("minecraft:podzol", Blocks.dirt, 2);
      reg("minecraft:granite", Blocks.stone, 0);
      reg("minecraft:diorite", Blocks.stone, 0);
      reg("minecraft:andesite", Blocks.stone, 0);
      reg("minecraft:smooth_stone", Blocks.double_stone_slab, 8);
      reg("minecraft:stone_bricks", Blocks.stonebrick, 0);
      reg("minecraft:mossy_stone_bricks", Blocks.stonebrick, 1);
      reg("minecraft:cracked_stone_bricks", Blocks.stonebrick, 2);
      reg("minecraft:chiseled_stone_bricks", Blocks.stonebrick, 3);
      reg("minecraft:bricks", Blocks.brick_block, 0);
      reg("minecraft:nether_bricks", Blocks.nether_brick, 0);
      reg("minecraft:chiseled_sandstone", Blocks.sandstone, 1);
      reg("minecraft:cut_sandstone", Blocks.sandstone, 2);
      reg("minecraft:chiseled_quartz_block", Blocks.quartz_block, 1);
      reg("minecraft:quartz_pillar", Blocks.quartz_block, 2);
      reg("minecraft:oak_planks", Blocks.planks, 0);
      reg("minecraft:spruce_planks", Blocks.planks, 1);
      reg("minecraft:birch_planks", Blocks.planks, 2);
      reg("minecraft:jungle_planks", Blocks.planks, 3);
      reg("minecraft:acacia_planks", Blocks.planks, 4);
      reg("minecraft:dark_oak_planks", Blocks.planks, 5);
      reg("minecraft:oak_log", Blocks.log, 0);
      reg("minecraft:spruce_log", Blocks.log, 1);
      reg("minecraft:birch_log", Blocks.log, 2);
      reg("minecraft:jungle_log", Blocks.log, 3);
      reg("minecraft:acacia_log", Blocks.log2, 0);
      reg("minecraft:dark_oak_log", Blocks.log2, 1);
      reg("minecraft:oak_leaves", Blocks.leaves, 0);
      reg("minecraft:spruce_leaves", Blocks.leaves, 1);
      reg("minecraft:birch_leaves", Blocks.leaves, 2);
      reg("minecraft:jungle_leaves", Blocks.leaves, 3);
      reg("minecraft:oak_fence", Blocks.fence, 0);
      reg("minecraft:nether_brick_fence", Blocks.nether_brick_fence, 0);
      reg("minecraft:cobblestone_stairs", Blocks.stone_stairs, 0);
      reg("minecraft:oak_stairs", Blocks.oak_stairs, 0);
      reg("minecraft:spruce_stairs", Blocks.spruce_stairs, 0);
      reg("minecraft:birch_stairs", Blocks.birch_stairs, 0);
      reg("minecraft:jungle_stairs", Blocks.jungle_stairs, 0);
      reg("minecraft:stone_brick_stairs", Blocks.stone_brick_stairs, 0);
      reg("minecraft:brick_stairs", Blocks.brick_stairs, 0);
      reg("minecraft:sandstone_stairs", Blocks.sandstone_stairs, 0);
      reg("minecraft:quartz_stairs", Blocks.quartz_stairs, 0);
      reg("minecraft:nether_brick_stairs", Blocks.nether_brick_stairs, 0);
      reg("minecraft:wall_torch", Blocks.torch, 0);
      reg("minecraft:terracotta", Blocks.hardened_clay, 0);
      reg("minecraft:sea_lantern", Blocks.glowstone, 0);
      reg("minecraft:snow_block", Blocks.snow, 0);
      reg("minecraft:snow", Blocks.snow_layer, 0);
      reg("minecraft:smooth_quartz", Blocks.quartz_block, 0);
      reg("minecraft:quartz_bricks", Blocks.quartz_block, 0);
      reg("minecraft:smooth_quartz_stairs", Blocks.quartz_stairs, 0);
      reg("minecraft:smooth_quartz_slab", Blocks.stone_slab, 7);
      reg("minecraft:quartz_slab", Blocks.stone_slab, 7);
      reg("minecraft:red_nether_bricks", Blocks.nether_brick, 0);
      reg("minecraft:red_nether_brick_stairs", Blocks.nether_brick_stairs, 0);
      reg("minecraft:red_nether_brick_slab", Blocks.stone_slab, 6);
      reg("minecraft:nether_brick_slab", Blocks.stone_slab, 6);
      reg("minecraft:stone_brick_slab", Blocks.stone_slab, 5);
      reg("minecraft:brick_slab", Blocks.stone_slab, 4);
      reg("minecraft:cobblestone_slab", Blocks.stone_slab, 3);
      reg("minecraft:sandstone_slab", Blocks.stone_slab, 1);
      reg("minecraft:smooth_sandstone", Blocks.sandstone, 2);
      reg("minecraft:smooth_red_sandstone", Blocks.stained_hardened_clay, 1);
      reg("minecraft:red_sandstone", Blocks.stained_hardened_clay, 1);
      reg("minecraft:moss_block", Blocks.wool, 13);
      reg("minecraft:moss_carpet", Blocks.carpet, 13);
      reg("minecraft:azalea_leaves", Blocks.leaves, 0);
      reg("minecraft:flowering_azalea_leaves", Blocks.leaves, 0);
      reg("minecraft:mangrove_leaves", Blocks.leaves, 0);
      reg("minecraft:spruce_leaves", Blocks.leaves, 1);
      reg("minecraft:dark_oak_leaves", Blocks.leaves2, 1);
      reg("minecraft:acacia_leaves", Blocks.leaves2, 0);
      reg("minecraft:crimson_planks", Blocks.nether_brick, 0);
      reg("minecraft:crimson_stairs", Blocks.nether_brick_stairs, 0);
      reg("minecraft:crimson_slab", Blocks.stone_slab, 6);
      reg("minecraft:crimson_stem", Blocks.nether_brick, 0);
      reg("minecraft:stripped_crimson_stem", Blocks.nether_brick, 0);
      reg("minecraft:mangrove_planks", Blocks.stained_hardened_clay, 14);
      reg("minecraft:mangrove_log", Blocks.log2, 1);
      reg("minecraft:stripped_mangrove_log", Blocks.log2, 1);
      reg("minecraft:spruce_fence", Blocks.fence, 0);
      reg("minecraft:birch_fence", Blocks.fence, 0);
      reg("minecraft:jungle_fence", Blocks.fence, 0);
      reg("minecraft:acacia_fence", Blocks.fence, 0);
      reg("minecraft:dark_oak_fence", Blocks.fence, 0);
      reg("minecraft:oak_slab", Blocks.wooden_slab, 0);
      reg("minecraft:spruce_slab", Blocks.wooden_slab, 1);
      reg("minecraft:birch_slab", Blocks.wooden_slab, 2);
      reg("minecraft:jungle_slab", Blocks.wooden_slab, 3);
      reg("minecraft:acacia_slab", Blocks.wooden_slab, 4);
      reg("minecraft:dark_oak_slab", Blocks.wooden_slab, 5);
      reg("minecraft:stripped_oak_log", Blocks.log, 0);
      reg("minecraft:stripped_spruce_log", Blocks.log, 1);
      reg("minecraft:stripped_birch_log", Blocks.log, 2);
      reg("minecraft:stripped_jungle_log", Blocks.log, 3);
      reg("minecraft:stripped_acacia_log", Blocks.log2, 0);
      reg("minecraft:stripped_dark_oak_log", Blocks.log2, 1);
      reg("minecraft:dark_oak_stairs", Blocks.spruce_stairs, 0);
      reg("minecraft:acacia_stairs", Blocks.oak_stairs, 0);
      reg("minecraft:copper_block", Blocks.hardened_clay, 0);
      reg("minecraft:oxidized_copper", Blocks.wool, 9);
      reg("minecraft:prismarine", Blocks.wool, 9);
      reg("minecraft:prismarine_bricks", Blocks.wool, 9);
      reg("minecraft:dark_prismarine", Blocks.wool, 9);
      reg("minecraft:lantern", Blocks.glowstone, 0);
      reg("minecraft:soul_lantern", Blocks.glowstone, 0);
   }

   public static class MappedBlock {
      public final Block block;
      public final int meta;
      public final boolean approximated;

      public MappedBlock(Block block3, int number5, boolean flag) {
         this.block = block3;
         this.meta = number5;
         this.approximated = flag;
      }
   }
}
