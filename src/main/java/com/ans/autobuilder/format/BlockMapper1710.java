package com.ans.autobuilder.format;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public class BlockMapper1710 {
   private static final Map<String, Integer> COLOR_META = new HashMap<>();
   private static final Map<String, BlockMapper1710.MappedBlock> DIRECT_MAP = new HashMap<>();

   private static void reg(String var0, Block var1, int var2) {
      DIRECT_MAP.put(var0, new BlockMapper1710.MappedBlock(var1, var2, false));
   }

   public static BlockMapper1710.MappedBlock map(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.indexOf(91);
         String var2 = (var1 >= 0 ? var0.substring(0, var1) : var0).trim();
         String var3 = var2.toLowerCase();
         int var4 = 0;
         if (var1 >= 0) {
            int var5 = var0.indexOf(93, var1);
            String var6 = var5 > var1 ? var0.substring(var1 + 1, var5) : var0.substring(var1 + 1);
            String[] var7 = var6.split(",");

            for (int var8 = 0; var8 < var7.length; var8++) {
               String var9 = var7[var8].trim();
               if (var9.startsWith("meta=")) {
                  try {
                     var4 = Integer.parseInt(var9.substring(5).trim()) & 15;
                  } catch (NumberFormatException var11) {
                  }
               }
            }
         }

         BlockMapper1710.MappedBlock var12 = DIRECT_MAP.get(var3);
         if (var12 != null) {
            return var12;
         } else {
            String var13 = var3.startsWith("minecraft:") ? var3.substring("minecraft:".length()) : var3;

            for (Entry var16 : COLOR_META.entrySet()) {
               String var18 = (String)var16.getKey();
               int var10 = (Integer)var16.getValue();
               if (var13.equals(var18 + "_wool")) {
                  return new BlockMapper1710.MappedBlock(Blocks.wool, var10, false);
               }

               if (var13.equals(var18 + "_stained_glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.stained_glass, var10, false);
               }

               if (var13.equals(var18 + "_stained_glass_pane")) {
                  return new BlockMapper1710.MappedBlock(Blocks.stained_glass_pane, var10, false);
               }

               if (!var13.equals(var18 + "_terracotta") && !var13.equals(var18 + "_glazed_terracotta")) {
                  if (var13.equals(var18 + "_carpet")) {
                     return new BlockMapper1710.MappedBlock(Blocks.carpet, var10, false);
                  }

                  if (!var13.equals(var18 + "_concrete") && !var13.equals(var18 + "_concrete_powder")) {
                     continue;
                  }

                  return new BlockMapper1710.MappedBlock(Blocks.wool, var10, true);
               }

               return new BlockMapper1710.MappedBlock(Blocks.stained_hardened_clay, var10, false);
            }

            Object var15 = Block.blockRegistry.getObject(var2);
            if (var15 instanceof Block && var15 != Blocks.air) {
               return new BlockMapper1710.MappedBlock((Block)var15, var4, false);
            } else {
               Block var17 = Block.getBlockFromName(var3);
               if (var17 != null) {
                  return new BlockMapper1710.MappedBlock(var17, var4, false);
               } else if (var13.contains("air")) {
                  return new BlockMapper1710.MappedBlock(Blocks.air, 0, false);
               } else if (var13.contains("glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.glass, 0, true);
               } else if (var13.contains("planks") || var13.contains("wood")) {
                  return new BlockMapper1710.MappedBlock(Blocks.planks, 0, true);
               } else {
                  return !var13.contains("deepslate") && !var13.contains("blackstone") && !var13.contains("basalt")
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
      String[] var0 = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };

      for (int var1 = 0; var1 < var0.length; var1++) {
         COLOR_META.put(var0[var1], var1);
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

      public MappedBlock(Block var1, int var2, boolean var3) {
         this.block = var1;
         this.meta = var2;
         this.approximated = var3;
      }
   }
}
