package com.ans.autobuilder.client.mb;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/**
 * One multiblock as data: blocks at coordinates starting from 0, and the positions that take a hatch.
 * No GregTech types here, so the viewport, storage and export code stay independent of it.
 */
@SideOnly(Side.CLIENT)
public final class MbModel {
   public static final class Cell {
      public final int x, y, z;
      public final Block block;
      public final int meta;
      /** GregTech machine id when the block is gt.blockmachines (controller or hatch), else -1. */
      public final int mteId;

      public Cell(int x, int y, int z, Block block, int meta, int mteId) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.block = block;
         this.meta = meta;
         this.mteId = mteId;
      }

      public Cell at(int nx, int ny, int nz) {
         return new Cell(nx, ny, nz, block, meta, mteId);
      }
   }

   public int controllerId;
   public String name = "";
   /** Horizontal direction the controller front looks at, as ForgeDirection ordinal (2 north, 3 south, 4 west, 5 east). */
   public int facing = 2;
   public final Map<Long, Cell> cells = new LinkedHashMap<Long, Cell>();
   /** Position to the hatch items that may stand there. A slot keeps its casing cell until a hatch is chosen. */
   public final Map<Long, List<ItemStack>> slots = new LinkedHashMap<Long, List<ItemStack>>();
   /** Casing that a slot returns to when its hatch is removed. */
   public final Map<Long, Cell> casings = new LinkedHashMap<Long, Cell>();

   public static long key(int x, int y, int z) {
      return (long)(x & 0xFFFFF) << 40 | (long)(y & 0xFFFFF) << 20 | (z & 0xFFFFF);
   }

   public void put(Cell c) {
      cells.put(key(c.x, c.y, c.z), c);
   }

   public Cell get(int x, int y, int z) {
      return cells.get(key(x, y, z));
   }

   /** {width, height, length} of the occupied box; coordinates are expected to start at 0. */
   public int[] size() {
      int w = 0, h = 0, l = 0;
      for (Cell c : cells.values()) {
         w = Math.max(w, c.x + 1);
         h = Math.max(h, c.y + 1);
         l = Math.max(l, c.z + 1);
      }
      return new int[] {w, h, l};
   }

   public MbModel copy() {
      MbModel m = new MbModel();
      m.controllerId = controllerId;
      m.name = name;
      m.facing = facing;
      m.cells.putAll(cells);
      for (Map.Entry<Long, List<ItemStack>> e : slots.entrySet()) {
         m.slots.put(e.getKey(), new ArrayList<ItemStack>(e.getValue()));
      }
      m.casings.putAll(casings);
      return m;
   }
}
