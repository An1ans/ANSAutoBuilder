package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.autobuilder.compat.ArchCraft;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockVine;
import net.minecraft.init.Blocks;

/** Turns the direction stored in block metadata together with the build. Directions: 0 north, 1 east, 2 south, 3 west. */
public final class Turn {
   public static final int CLOCKWISE = 0, MIRROR_X = 1, MIRROR_Z = 2;
   public static final int[] DX = {0, 1, 0, -1}, DZ = {-1, 0, 1, 0};
   private static final int[] STAIRS = {3, 0, 2, 1}, TORCH = {4, 1, 3, 2}, FACE = {2, 5, 3, 4}, TRAPDOOR = {1, 2, 0, 3}, FLAT = {2, 3, 0, 1}, DOOR = {1, 2, 3, 0};
   private static final int[] RAIL_UP = {4, 2, 5, 3};
   /** Corner rails 6..9 as the pair of sides they join. */
   private static final int[][] RAIL_BEND = {{2, 1}, {2, 3}, {0, 3}, {0, 1}};

   private Turn() {
   }

   private static int dir(int op, int d) {
      return op == CLOCKWISE ? d + 1 & 3 : (d & 1) == (op == MIRROR_X ? 1 : 0) ? d + 2 & 3 : d;
   }

   private static int swap(int[] table, int op, int value) {
      for (int d = 0; d < 4; d++) if (table[d] == value) return table[dir(op, d)];
      return value;
   }

   public static BlockEntry block(BlockEntry entry, int op) {
      BlockEntry e = entry.turned(op == CLOCKWISE ? ArchCraft.rotation(1) : ArchCraft.mirror(op == MIRROR_X ? 0 : 2));
      int meta = meta(e.block, e.meta, op);
      return meta == e.meta ? e : new BlockEntry(e.block, meta, e.tile);
   }

   private static int meta(Block b, int m, int op) {
      if (b instanceof BlockStairs) return m & 12 | swap(STAIRS, op, m & 3);
      if (b instanceof BlockRotatedPillar) return op == CLOCKWISE && (m & 12) != 0 && (m & 12) != 12 ? m ^ 12 : m;
      if (b == Blocks.quartz_block) return op == CLOCKWISE && m > 2 && m < 5 ? 7 - m : m;
      if (b instanceof BlockTorch) return swap(TORCH, op, m);
      if (b instanceof BlockButton || b instanceof BlockLever) return m & 8 | swap(TORCH, op, m & 7);
      if (b instanceof BlockLadder || b instanceof BlockChest || b instanceof BlockEnderChest || b instanceof BlockFurnace || b == Blocks.wall_sign) return swap(FACE, op, m);
      if (b instanceof BlockPistonBase || b instanceof BlockDispenser || b instanceof BlockHopper) return m & 8 | swap(FACE, op, m & 7);
      if (b instanceof BlockTrapDoor) return m & 12 | swap(TRAPDOOR, op, m & 3);
      if (b instanceof BlockDirectional) return m & 12 | swap(FLAT, op, m & 3);
      if (b instanceof BlockDoor) return (m & 8) != 0 ? op == CLOCKWISE ? m : m ^ 1 : m & 12 | swap(DOOR, op, m & 3);
      if (b instanceof BlockVine) {
         int out = 0;
         for (int d = 0; d < 4; d++) if ((m & 1 << (d + 2 & 3)) != 0) out |= 1 << (dir(op, d) + 2 & 3);
         return out;
      }
      if (b instanceof BlockRailBase) {
         boolean straight = ((BlockRailBase)b).isPowered();
         int keep = straight ? m & 8 : 0, r = straight ? m & 7 : m;
         if (r < 2) return keep | (op == CLOCKWISE ? 1 - r : r);
         if (r < 6) return keep | swap(RAIL_UP, op, r);
         return r > 9 ? m : bend(dir(op, RAIL_BEND[r - 6][0]), dir(op, RAIL_BEND[r - 6][1]));
      }
      return m;
   }

   private static int bend(int a, int b) {
      for (int i = 0; i < 4; i++) if (RAIL_BEND[i][0] == a && RAIL_BEND[i][1] == b || RAIL_BEND[i][0] == b && RAIL_BEND[i][1] == a) return 6 + i;
      return 0;
   }

   /** Rail joining the sides a and b of a cell; up is the side that is one block higher, or -1. */
   static int rail(int a, int b, int up) {
      return up >= 0 ? RAIL_UP[up] : (a + 2 & 3) == b ? a & 1 : bend(a, b);
   }

   /** Metadata of stairs that climb towards the given side. */
   static int stairs(int d, boolean flipped) {
      return STAIRS[d] | (flipped ? 4 : 0);
   }

   static int trapdoor(int against, boolean open) {
      return TRAPDOOR[against] | (open ? 4 : 0);
   }

   static int torch(int towards) {
      return TORCH[towards];
   }

   static int vine(int against) {
      return 1 << (against + 2 & 3);
   }
}
