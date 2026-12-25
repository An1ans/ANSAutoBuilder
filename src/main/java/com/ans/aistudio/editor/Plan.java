package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.LinkedHashMap;
import java.util.Map;

/** Blocks a tool wants to place. They may lie outside of the scene: it grows when the plan is applied. */
public final class Plan {
   private static final int HALF = 1 << 20;
   public final StudioDocument doc;
   public final Map<Long, BlockEntry> cells = new LinkedHashMap<>();
   /** What the player should know: too steep, nothing to cover and so on. */
   public String note;

   public Plan(StudioDocument doc) {
      this.doc = doc;
   }

   static long key(int x, int y, int z) {
      return (long)(x + HALF) << 42 | (long)(y + HALF) << 21 | z + HALF;
   }

   public static int x(long key) {
      return (int)(key >> 42) - HALF;
   }

   public static int y(long key) {
      return (int)(key >> 21 & 0x1FFFFF) - HALF;
   }

   public static int z(long key) {
      return (int)(key & 0x1FFFFF) - HALF;
   }

   void set(int x, int y, int z, BlockEntry block) {
      if (y >= 0 && y < StudioDocument.MAX_AXIS && block != null) cells.put(key(x, y, z), block);
   }

   /** Places a block only where nothing stands yet. */
   boolean add(int x, int y, int z, BlockEntry block) {
      if (!at(x, y, z).isAir() && !Materials.soft(at(x, y, z))) return false;
      set(x, y, z, block);
      return true;
   }

   /** The scene as it would look with the plan applied. */
   BlockEntry at(int x, int y, int z) {
      BlockEntry planned = cells.get(key(x, y, z));
      return planned == null ? doc.getBlock(x, y, z) : planned;
   }

   boolean planned(int x, int y, int z) {
      return cells.containsKey(key(x, y, z));
   }

   /** Highest solid block at or below y, or -1. */
   int ground(int x, int y, int z) {
      for (y = Math.min(y, doc.getHeight() - 1); y >= 0; y--) if (!Materials.soft(doc.getBlock(x, y, z))) return y;
      return -1;
   }
}
