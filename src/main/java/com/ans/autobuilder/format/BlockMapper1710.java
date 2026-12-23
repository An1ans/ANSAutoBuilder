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
                  return new BlockMapper1710.MappedBlock(Blocks.field_150325_L, var10, false);
               }

               if (var13.equals(var18 + "_stained_glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.field_150399_cn, var10, false);
               }

               if (var13.equals(var18 + "_stained_glass_pane")) {
                  return new BlockMapper1710.MappedBlock(Blocks.field_150397_co, var10, false);
               }

               if (!var13.equals(var18 + "_terracotta") && !var13.equals(var18 + "_glazed_terracotta")) {
                  if (var13.equals(var18 + "_carpet")) {
                     return new BlockMapper1710.MappedBlock(Blocks.field_150404_cg, var10, false);
                  }

                  if (!var13.equals(var18 + "_concrete") && !var13.equals(var18 + "_concrete_powder")) {
                     continue;
                  }

                  return new BlockMapper1710.MappedBlock(Blocks.field_150325_L, var10, true);
               }

               return new BlockMapper1710.MappedBlock(Blocks.field_150406_ce, var10, false);
            }

            Object var15 = Block.field_149771_c.func_82594_a(var2);
            if (var15 instanceof Block && var15 != Blocks.field_150350_a) {
               return new BlockMapper1710.MappedBlock((Block)var15, var4, false);
            } else {
               Block var17 = Block.func_149684_b(var3);
               if (var17 != null) {
                  return new BlockMapper1710.MappedBlock(var17, var4, false);
               } else if (var13.contains("air")) {
                  return new BlockMapper1710.MappedBlock(Blocks.field_150350_a, 0, false);
               } else if (var13.contains("glass")) {
                  return new BlockMapper1710.MappedBlock(Blocks.field_150359_w, 0, true);
               } else if (var13.contains("planks") || var13.contains("wood")) {
                  return new BlockMapper1710.MappedBlock(Blocks.field_150344_f, 0, true);
               } else {
                  return !var13.contains("deepslate") && !var13.contains("blackstone") && !var13.contains("basalt")
                     ? new BlockMapper1710.MappedBlock(Blocks.field_150348_b, 0, true)
                     : new BlockMapper1710.MappedBlock(Blocks.field_150347_e, 0, true);
               }
            }
         }
      } else {
         return new BlockMapper1710.MappedBlock(Blocks.field_150350_a, 0, false);
      }
   }

   static {
      String[] var0 = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };

      for (int var1 = 0; var1 < var0.length; var1++) {
         COLOR_META.put(var0[var1], var1);
      }

      reg("minecraft:air", Blocks.field_150350_a, 0);
      reg("minecraft:cave_air", Blocks.field_150350_a, 0);
      reg("minecraft:void_air", Blocks.field_150350_a, 0);
      reg("minecraft:grass_block", Blocks.field_150349_c, 0);
      reg("minecraft:coarse_dirt", Blocks.field_150346_d, 1);
      reg("minecraft:podzol", Blocks.field_150346_d, 2);
      reg("minecraft:granite", Blocks.field_150348_b, 0);
      reg("minecraft:diorite", Blocks.field_150348_b, 0);
      reg("minecraft:andesite", Blocks.field_150348_b, 0);
      reg("minecraft:smooth_stone", Blocks.field_150334_T, 8);
      reg("minecraft:stone_bricks", Blocks.field_150417_aV, 0);
      reg("minecraft:mossy_stone_bricks", Blocks.field_150417_aV, 1);
      reg("minecraft:cracked_stone_bricks", Blocks.field_150417_aV, 2);
      reg("minecraft:chiseled_stone_bricks", Blocks.field_150417_aV, 3);
      reg("minecraft:bricks", Blocks.field_150336_V, 0);
      reg("minecraft:nether_bricks", Blocks.field_150385_bj, 0);
      reg("minecraft:chiseled_sandstone", Blocks.field_150322_A, 1);
      reg("minecraft:cut_sandstone", Blocks.field_150322_A, 2);
      reg("minecraft:chiseled_quartz_block", Blocks.field_150371_ca, 1);
      reg("minecraft:quartz_pillar", Blocks.field_150371_ca, 2);
      reg("minecraft:oak_planks", Blocks.field_150344_f, 0);
      reg("minecraft:spruce_planks", Blocks.field_150344_f, 1);
      reg("minecraft:birch_planks", Blocks.field_150344_f, 2);
      reg("minecraft:jungle_planks", Blocks.field_150344_f, 3);
      reg("minecraft:acacia_planks", Blocks.field_150344_f, 4);
      reg("minecraft:dark_oak_planks", Blocks.field_150344_f, 5);
      reg("minecraft:oak_log", Blocks.field_150364_r, 0);
      reg("minecraft:spruce_log", Blocks.field_150364_r, 1);
      reg("minecraft:birch_log", Blocks.field_150364_r, 2);
      reg("minecraft:jungle_log", Blocks.field_150364_r, 3);
      reg("minecraft:acacia_log", Blocks.field_150363_s, 0);
      reg("minecraft:dark_oak_log", Blocks.field_150363_s, 1);
      reg("minecraft:oak_leaves", Blocks.field_150362_t, 0);
      reg("minecraft:spruce_leaves", Blocks.field_150362_t, 1);
      reg("minecraft:birch_leaves", Blocks.field_150362_t, 2);
      reg("minecraft:jungle_leaves", Blocks.field_150362_t, 3);
      reg("minecraft:oak_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:nether_brick_fence", Blocks.field_150386_bk, 0);
      reg("minecraft:cobblestone_stairs", Blocks.field_150446_ar, 0);
      reg("minecraft:oak_stairs", Blocks.field_150476_ad, 0);
      reg("minecraft:spruce_stairs", Blocks.field_150485_bF, 0);
      reg("minecraft:birch_stairs", Blocks.field_150487_bG, 0);
      reg("minecraft:jungle_stairs", Blocks.field_150481_bH, 0);
      reg("minecraft:stone_brick_stairs", Blocks.field_150390_bg, 0);
      reg("minecraft:brick_stairs", Blocks.field_150389_bf, 0);
      reg("minecraft:sandstone_stairs", Blocks.field_150372_bz, 0);
      reg("minecraft:quartz_stairs", Blocks.field_150370_cb, 0);
      reg("minecraft:nether_brick_stairs", Blocks.field_150387_bl, 0);
      reg("minecraft:wall_torch", Blocks.field_150478_aa, 0);
      reg("minecraft:terracotta", Blocks.field_150405_ch, 0);
      reg("minecraft:sea_lantern", Blocks.field_150426_aN, 0);
      reg("minecraft:snow_block", Blocks.field_150433_aE, 0);
      reg("minecraft:snow", Blocks.field_150431_aC, 0);
      reg("minecraft:smooth_quartz", Blocks.field_150371_ca, 0);
      reg("minecraft:quartz_bricks", Blocks.field_150371_ca, 0);
      reg("minecraft:smooth_quartz_stairs", Blocks.field_150370_cb, 0);
      reg("minecraft:smooth_quartz_slab", Blocks.field_150333_U, 7);
      reg("minecraft:quartz_slab", Blocks.field_150333_U, 7);
      reg("minecraft:red_nether_bricks", Blocks.field_150385_bj, 0);
      reg("minecraft:red_nether_brick_stairs", Blocks.field_150387_bl, 0);
      reg("minecraft:red_nether_brick_slab", Blocks.field_150333_U, 6);
      reg("minecraft:nether_brick_slab", Blocks.field_150333_U, 6);
      reg("minecraft:stone_brick_slab", Blocks.field_150333_U, 5);
      reg("minecraft:brick_slab", Blocks.field_150333_U, 4);
      reg("minecraft:cobblestone_slab", Blocks.field_150333_U, 3);
      reg("minecraft:sandstone_slab", Blocks.field_150333_U, 1);
      reg("minecraft:smooth_sandstone", Blocks.field_150322_A, 2);
      reg("minecraft:smooth_red_sandstone", Blocks.field_150406_ce, 1);
      reg("minecraft:red_sandstone", Blocks.field_150406_ce, 1);
      reg("minecraft:moss_block", Blocks.field_150325_L, 13);
      reg("minecraft:moss_carpet", Blocks.field_150404_cg, 13);
      reg("minecraft:azalea_leaves", Blocks.field_150362_t, 0);
      reg("minecraft:flowering_azalea_leaves", Blocks.field_150362_t, 0);
      reg("minecraft:mangrove_leaves", Blocks.field_150362_t, 0);
      reg("minecraft:spruce_leaves", Blocks.field_150362_t, 1);
      reg("minecraft:dark_oak_leaves", Blocks.field_150361_u, 1);
      reg("minecraft:acacia_leaves", Blocks.field_150361_u, 0);
      reg("minecraft:crimson_planks", Blocks.field_150385_bj, 0);
      reg("minecraft:crimson_stairs", Blocks.field_150387_bl, 0);
      reg("minecraft:crimson_slab", Blocks.field_150333_U, 6);
      reg("minecraft:crimson_stem", Blocks.field_150385_bj, 0);
      reg("minecraft:stripped_crimson_stem", Blocks.field_150385_bj, 0);
      reg("minecraft:mangrove_planks", Blocks.field_150406_ce, 14);
      reg("minecraft:mangrove_log", Blocks.field_150363_s, 1);
      reg("minecraft:stripped_mangrove_log", Blocks.field_150363_s, 1);
      reg("minecraft:spruce_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:birch_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:jungle_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:acacia_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:dark_oak_fence", Blocks.field_150422_aJ, 0);
      reg("minecraft:oak_slab", Blocks.field_150376_bx, 0);
      reg("minecraft:spruce_slab", Blocks.field_150376_bx, 1);
      reg("minecraft:birch_slab", Blocks.field_150376_bx, 2);
      reg("minecraft:jungle_slab", Blocks.field_150376_bx, 3);
      reg("minecraft:acacia_slab", Blocks.field_150376_bx, 4);
      reg("minecraft:dark_oak_slab", Blocks.field_150376_bx, 5);
      reg("minecraft:stripped_oak_log", Blocks.field_150364_r, 0);
      reg("minecraft:stripped_spruce_log", Blocks.field_150364_r, 1);
      reg("minecraft:stripped_birch_log", Blocks.field_150364_r, 2);
      reg("minecraft:stripped_jungle_log", Blocks.field_150364_r, 3);
      reg("minecraft:stripped_acacia_log", Blocks.field_150363_s, 0);
      reg("minecraft:stripped_dark_oak_log", Blocks.field_150363_s, 1);
      reg("minecraft:dark_oak_stairs", Blocks.field_150485_bF, 0);
      reg("minecraft:acacia_stairs", Blocks.field_150476_ad, 0);
      reg("minecraft:copper_block", Blocks.field_150405_ch, 0);
      reg("minecraft:oxidized_copper", Blocks.field_150325_L, 9);
      reg("minecraft:prismarine", Blocks.field_150325_L, 9);
      reg("minecraft:prismarine_bricks", Blocks.field_150325_L, 9);
      reg("minecraft:dark_prismarine", Blocks.field_150325_L, 9);
      reg("minecraft:lantern", Blocks.field_150426_aN, 0);
      reg("minecraft:soul_lantern", Blocks.field_150426_aN, 0);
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
