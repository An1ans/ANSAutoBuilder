package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

/** Simple solids stretched over a box: the "Фігура" tool, and the round brush. */
public final class Figure {
   public static final String[] SHAPES = {"Куб", "Стіни", "Каркас", "Куля", "Циліндр", "Купол", "Конус", "Арка", "Сходи"};
   public int shape;
   public boolean hollow;
   public Mix mix;

   public Plan build(StudioDocument doc, int[] a, int[] b) {
      Plan p = new Plan(doc);
      int x0 = Math.min(a[0], b[0]), y0 = Math.min(a[1], b[1]), z0 = Math.min(a[2], b[2]);
      int w = Math.abs(a[0] - b[0]) + 1, h = Math.abs(a[1] - b[1]) + 1, l = Math.abs(a[2] - b[2]) + 1;
      int climb = Path.facing(b[0] - a[0], b[2] - a[2]);
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         if (!inside(x, y, z, w, h, l, climb) || hollow && shape != 1 && shape != 2 && shape != 8 && covered(x, y, z, w, h, l, climb)) continue;
         BlockEntry block = mix.at(x0 + x, y0 + y, z0 + z, h == 1 ? (double)x / w : (y + 0.5) / h);
         if (shape == 8 && !inside(x, y + 1, z, w, h, l, climb) && y == h - 1 - steps(x, z, w, h, l, climb) && Materials.hasKin(block)) block = Materials.stairs(block, climb, false);
         p.set(x0 + x, y0 + y, z0 + z, block);
      }
      return p;
   }

   private boolean covered(int x, int y, int z, int w, int h, int l, int c) {
      return inside(x - 1, y, z, w, h, l, c) && inside(x + 1, y, z, w, h, l, c) && inside(x, y - 1, z, w, h, l, c) && inside(x, y + 1, z, w, h, l, c)
         && inside(x, y, z - 1, w, h, l, c) && inside(x, y, z + 1, w, h, l, c);
   }

   /** How far below the top a stair column ends. */
   private static int steps(int x, int z, int w, int h, int l, int climb) {
      int run = (climb & 1) == 1 ? w : l, i = climb == 1 ? x : climb == 3 ? w - 1 - x : climb == 2 ? z : l - 1 - z;
      return h - 1 - i * Math.min(h, run) / run;
   }

   private boolean inside(int x, int y, int z, int w, int h, int l, int climb) {
      if (x < 0 || y < 0 || z < 0 || x >= w || y >= h || z >= l) return false;
      double u = (2.0 * x + 1 - w) / w, v = (2.0 * z + 1 - l) / l, t = (y + 0.5) / h, d = u * u + v * v;
      switch (shape) {
         case 1: return x == 0 || z == 0 || x == w - 1 || z == l - 1;
         case 2: return (x == 0 || x == w - 1 ? 1 : 0) + (y == 0 || y == h - 1 ? 1 : 0) + (z == 0 || z == l - 1 ? 1 : 0) >= 2;
         case 3: return d + (2 * t - 1) * (2 * t - 1) <= 1.02;
         case 4: return d <= 1.02;
         case 5: return d + (double)y * y / h / h <= 1.02;
         case 6: return Math.sqrt(d) <= 1.03 - t;
         case 7:
            // an arch along the longer side, as thick as the shorter one
            int run = Math.max(w, l), i = w >= l ? x : z, leg = Math.max(1, Math.min(run / 5, 4));
            double inner = Math.max(1, run - 2 * leg), at = (2.0 * i + 1 - run) / inner;
            return Math.abs(at) >= 1 || y >= (h - leg) - Math.min(h - leg, inner / 2) + Math.sqrt(1 - at * at) * Math.min(h - leg, inner / 2);
         case 8: return y <= h - 1 - steps(x, z, w, h, l, climb);
         default: return true;
      }
   }

   /** One dab of the brush around a cell. */
   static void dab(Plan p, int[] at, int size, boolean ball, boolean repaint, Mix mix) {
      double r = size / 2.0, shift = size % 2 == 0 ? 0.5 : 0;
      int n = size / 2;
      for (int dx = -n; dx <= n; dx++) for (int dy = -n; dy <= n; dy++) for (int dz = -n; dz <= n; dz++) {
         double ox = dx + shift, oy = dy + shift, oz = dz + shift;
         if (ball ? ox * ox + oy * oy + oz * oz > r * r + 0.3 : Math.max(Math.abs(ox), Math.max(Math.abs(oy), Math.abs(oz))) >= r) continue;
         int x = at[0] + dx, y = at[1] + dy, z = at[2] + dz;
         if (repaint == Materials.soft(p.at(x, y, z)) || y < 0) continue;
         p.set(x, y, z, mix.at(x, y, z, (double)y / Math.max(1, p.doc.getHeight() - 1)));
      }
   }

   /** The brush dragged through the given cells. */
   public static Plan stroke(StudioDocument doc, java.util.List<int[]> cells, int size, boolean ball, boolean repaint, Mix mix) {
      Plan p = new Plan(doc);
      for (int[] at : cells) dab(p, at, size, ball, repaint, mix);
      return p;
   }
}
