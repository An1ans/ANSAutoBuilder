package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import java.util.ArrayList;
import java.util.List;

/** A palette of up to five blocks with weights. The same place always gets the same block, so the preview does not flicker. */
public final class Mix {
   public static final int MAX = 5;
   public static final String[] SPREAD = {"Врозкид", "Плямами", "Градієнт", "Смугами"};
   public final List<BlockEntry> blocks = new ArrayList<>();
   public final List<Integer> weights = new ArrayList<>();
   public int spread;
   public int seed = 1;

   /** "stonebrick*5 cobblestone*2" */
   public Mix(String text) {
      set(text);
   }

   public void set(String text) {
      blocks.clear();
      weights.clear();
      for (String part : text.split(" ")) {
         int star = part.indexOf('*');
         add(BlockEntry.parse(star < 0 ? part : part.substring(0, star)), star < 0 ? 1 : Integer.parseInt(part.substring(star + 1)));
      }
   }

   public void add(BlockEntry block, int weight) {
      if (!block.isAir() && blocks.size() < MAX) {
         blocks.add(block);
         weights.add(weight);
      }
   }

   public void put(int slot, BlockEntry block) {
      if (block.isAir()) return;
      if (slot < blocks.size()) blocks.set(slot, block);
      else add(block, 3);
   }

   public void remove(int slot) {
      if (blocks.size() > 1 && slot < blocks.size()) {
         blocks.remove(slot);
         weights.remove(slot);
      }
   }

   public void weigh(int slot, int by) {
      if (slot < blocks.size()) weights.set(slot, Math.max(1, Math.min(9, weights.get(slot) + by)));
   }

   public BlockEntry first() {
      return blocks.get(0);
   }

   public BlockEntry at(int x, int y, int z) {
      return at(x, y, z, 0.5);
   }

   /** @param along position between the ends of the shape, 0..1, for the gradient */
   public BlockEntry at(int x, int y, int z, double along) {
      int total = 0;
      for (int w : weights) total += w;
      double r;
      if (spread == 2) r = along + (hash(x, y, z, seed) - 0.5) * 0.9 / blocks.size();
      else if (spread == 3) r = Math.floorMod(x + y + z, total) / (double)total;
      else {
         // clumps: neighbours look up the same coarse cell, after a jitter that hides the grid
         boolean coarse = spread == 1 || hash(x, y, z, seed + 7) < 0.35;
         int size = spread == 1 ? 3 : 2;
         r = coarse ? hash(cell(x, y, z, 1, size), cell(y, z, x, 2, size), cell(z, x, y, 3, size), seed + 3) : hash(x, y, z, seed);
      }
      r = Math.max(0, Math.min(0.999999, r)) * total;
      for (int i = 0; i < blocks.size(); i++) if ((r -= weights.get(i)) < 0) return blocks.get(i);
      return blocks.get(blocks.size() - 1);
   }

   private int cell(int a, int b, int c, int salt, int size) {
      return Math.floorDiv(a + (int)(hash(a, b, c, seed + salt) * size), size);
   }

   static double hash(int x, int y, int z, int seed) {
      int h = x * 73428767 ^ y * 9122713 ^ z * 42317861 ^ seed * 1640531527;
      h = (h ^ h >>> 15) * 0x2C1B3C6D;
      h = (h ^ h >>> 12) * 0x297A2D39;
      return ((h ^ h >>> 15) & 0x7FFFFFFF) / 2147483648.0;
   }
}
