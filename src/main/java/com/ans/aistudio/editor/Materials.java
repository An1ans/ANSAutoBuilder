package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

/** Which vanilla stairs, slab and post go with a block, and what counts as terrain. */
final class Materials {
   private static final Map<BlockEntry, BlockEntry[]> KIN = new HashMap<>();
   private static final Map<String, BlockEntry> PARSED = new HashMap<>();
   private static final BlockEntry[] WOOD, ROCK;

   static {
      String[] wood = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
      for (int i = 0; i < 6; i++) kin("planks:" + i, wood[i] + "_stairs", "wooden_slab:" + i, "fence");
      for (int i = 0; i < 4; i++) {
         kin("stonebrick:" + i, "stone_brick_stairs", "stone_slab:5", i == 1 ? "cobblestone_wall:1" : "cobblestone_wall");
         kin("log:" + i, wood[i] + "_stairs", "wooden_slab:" + i, "fence");
      }
      kin("log2:0", "acacia_stairs", "wooden_slab:4", "fence");
      kin("log2:1", "dark_oak_stairs", "wooden_slab:5", "fence");
      kin("cobblestone", "stone_stairs", "stone_slab:3", "cobblestone_wall");
      kin("mossy_cobblestone", "stone_stairs", "stone_slab:3", "cobblestone_wall:1");
      kin("stone", "stone_brick_stairs", "stone_slab", "cobblestone_wall");
      kin("gravel", "stone_stairs", "stone_slab:3", "cobblestone_wall");
      kin("double_stone_slab", "stone_brick_stairs", "stone_slab", "cobblestone_wall");
      kin("brick_block", "brick_stairs", "stone_slab:4", "cobblestone_wall");
      kin("nether_brick", "nether_brick_stairs", "stone_slab:6", "nether_brick_fence");
      for (int i = 0; i < 3; i++) {
         kin("sandstone:" + i, "sandstone_stairs", "stone_slab:1", "cobblestone_wall");
         kin("quartz_block:" + i, "quartz_stairs", "stone_slab:7", "iron_bars");
      }
      for (int i : new int[]{1, 7, 8, 12, 14, 15}) kin("stained_hardened_clay:" + i, i == 15 || i == 7 ? "nether_brick_stairs" : "brick_stairs", i == 15 || i == 7 ? "stone_slab:6" : "stone_slab:4", "nether_brick_fence");
      kin("stained_hardened_clay:0", "quartz_stairs", "stone_slab:7", "iron_bars");
      kin("wool:0", "quartz_stairs", "stone_slab:7", "iron_bars");
      kin("wool:15", "nether_brick_stairs", "stone_slab:6", "nether_brick_fence");
      kin("iron_block", "quartz_stairs", "stone_slab", "iron_bars");
      WOOD = KIN.get(of("planks"));
      ROCK = KIN.get(of("stonebrick"));
   }

   private Materials() {
   }

   private static void kin(String block, String stairs, String slab, String post) {
      KIN.put(of(block), new BlockEntry[]{of(stairs), of(slab), of(post)});
   }

   static BlockEntry of(String spec) {
      BlockEntry block = PARSED.get(spec);
      if (block == null) PARSED.put(spec, block = BlockEntry.parse(spec));
      return block;
   }

   private static BlockEntry[] kin(BlockEntry block) {
      BlockEntry[] kin = KIN.get(block);
      return kin != null ? kin : block.block.getMaterial() == Material.wood ? WOOD : ROCK;
   }

   static boolean hasKin(BlockEntry block) {
      return KIN.containsKey(block);
   }

   /** Stairs of the same material climbing towards a side. */
   static BlockEntry stairs(BlockEntry block, int towards, boolean flipped) {
      Block stairs = block.block instanceof BlockStairs ? block.block : kin(block)[0].block;
      return new BlockEntry(stairs, Turn.stairs(towards, flipped));
   }

   static BlockEntry slab(BlockEntry block, boolean upper) {
      BlockEntry slab = kin(block)[1];
      return upper ? new BlockEntry(slab.block, slab.meta | 8) : slab;
   }

   static BlockEntry post(BlockEntry block) {
      return kin(block)[2];
   }

   /** A log lying along x or z, or standing. */
   static BlockEntry log(BlockEntry log, int axis) {
      return log.block instanceof net.minecraft.block.BlockRotatedPillar ? new BlockEntry(log.block, log.meta & 3 | axis) : log;
   }

   /** Air, plants, snow, water: tools may build through it. */
   static boolean soft(BlockEntry block) {
      if (block.isAir()) return true;
      Material m = block.block.getMaterial();
      return m.isReplaceable() || m.isLiquid() || m == Material.plants || m == Material.vine || block.block instanceof BlockLeavesBase;
   }

   /** Terrain a road may cut through or cover. */
   static boolean terrain(BlockEntry block) {
      Block b = block.block;
      return soft(block) || b == Blocks.grass || b == Blocks.dirt || b == Blocks.stone || b == Blocks.sand || b == Blocks.gravel || b == Blocks.snow || b == Blocks.clay
         || b == Blocks.sandstone && block.meta == 0 || b == Blocks.mycelium;
   }

   /** Ground plants can grow on. */
   static boolean soil(BlockEntry block) {
      return block.block == Blocks.grass || block.block == Blocks.dirt || block.block == Blocks.mycelium;
   }

   /** An ordinary full block, safe to swap for another one. */
   static boolean cube(BlockEntry block) {
      return !block.isAir() && block.block.isOpaqueCube() && !block.block.hasTileEntity(block.meta);
   }
}
