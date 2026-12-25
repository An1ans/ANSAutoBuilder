package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

/** Puts one scheme into another without losing anything of either's surroundings. */
public final class SceneMerge {
   private SceneMerge() {
   }

   /**
    * The scene with the form at (x, y, z), grown when the form sticks out. Air of the form never erases anything.
    * @param over the form replaces blocks it meets, otherwise the scene keeps its own
    * @return null when the result would be too large
    */
   public static StudioDocument merge(StudioDocument scene, StudioDocument form, int x, int y, int z, boolean over) {
      int x0 = Math.min(0, x), y0 = Math.min(0, y), z0 = Math.min(0, z);
      long w = Math.max(scene.getWidth(), (long)x + form.getWidth()) - x0, h = Math.max(scene.getHeight(), (long)y + form.getHeight()) - y0, l = Math.max(scene.getLength(), (long)z + form.getLength()) - z0;
      if (w > StudioDocument.MAX_AXIS || h > StudioDocument.MAX_AXIS || l > StudioDocument.MAX_AXIS || w * h * l > StudioDocument.MAX_VOXELS) return null;
      StudioDocument all = new StudioDocument(scene.getName(), (int)w, (int)h, (int)l);
      copy(scene, all, -x0, -y0, -z0, true);
      copy(form, all, x - x0, y - y0, z - z0, over);
      return all;
   }

   private static void copy(StudioDocument from, StudioDocument to, int x0, int y0, int z0, boolean over) {
      for (int y = 0; y < from.getHeight(); y++) for (int z = 0; z < from.getLength(); z++) for (int x = 0; x < from.getWidth(); x++) {
         BlockEntry block = from.getBlock(x, y, z);
         if (!block.isAir() && (over || to.getBlock(x0 + x, y0 + y, z0 + z).isAir())) to.setBlockRaw(x0 + x, y0 + y, z0 + z, block);
      }
   }

   /** Lowest and highest used cell {x0, y0, z0, x1, y1, z1}, or null for an empty scheme. */
   public static int[] used(StudioDocument doc) {
      int[] box = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1, -1};
      for (int y = 0; y < doc.getHeight(); y++) for (int z = 0; z < doc.getLength(); z++) for (int x = 0; x < doc.getWidth(); x++) {
         if (doc.getBlock(x, y, z).isAir()) continue;
         box[0] = Math.min(box[0], x); box[1] = Math.min(box[1], y); box[2] = Math.min(box[2], z);
         box[3] = Math.max(box[3], x); box[4] = Math.max(box[4], y); box[5] = Math.max(box[5], z);
      }
      return box[3] < 0 ? null : box;
   }

   /** Adds the form as one step of the scene's history. */
   public static boolean apply(StudioDocument scene, StudioDocument form, int x, int y, int z, boolean over) {
      StudioDocument all = merge(scene, form, x, y, z, over);
      if (all == null) return false;
      scene.recordTransform("Форма: " + form.getName(), scene.createSnapshot());
      scene.restoreSnapshot(all.createSnapshot());
      return true;
   }
}
