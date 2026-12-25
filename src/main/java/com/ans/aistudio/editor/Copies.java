package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.List;

/** Repeats the selected part along a path. */
public final class Copies {
   public int gap = 2;
   public boolean turn = true, ground = true, smooth = true;

   public Plan build(StudioDocument doc, List<int[]> points) {
      Plan p = new Plan(doc);
      if (!doc.hasSelection) {
         p.note = "Спершу виділи те, що треба повторити.";
         return p;
      }
      if (points.isEmpty()) return p;
      int w = doc.selMaxX - doc.selMinX + 1, h = doc.selMaxY - doc.selMinY + 1, l = doc.selMaxZ - doc.selMinZ + 1;
      if ((long)w * h * l > 120000) {
         p.note = "Завелика частина: до 120 000 клітинок.";
         return p;
      }
      Path path = new Path(points, smooth, 0.5);
      Path.Sample first = path.samples.get(0);
      int start = Path.facing(first.tx, first.tz), step = ((start & 1) == 1 ? w : l) + gap;
      int count = Math.min(200, 1 + (int)(path.length / step));
      if ((long)count * w * h * l > 1500000) {
         p.note = "Забагато блоків: зроби шлях коротшим або проміжок більшим.";
         return p;
      }
      for (int n = 0; n < count; n++) {
         Path.Sample q = path.at(n * (double)step);
         int spin = turn ? Path.facing(q.tx, q.tz) - start & 3 : 0, cx = (int)Math.floor(q.x), cz = (int)Math.floor(q.z), cy = (int)Math.floor(q.y + 0.5) + 1;
         if (ground) {
            int g = p.ground(cx, cy + 6, cz);
            if (g >= 0) cy = g + 1;
         }
         for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
            BlockEntry b = doc.getBlock(doc.selMinX + x, doc.selMinY + y, doc.selMinZ + z);
            if (b.isAir()) continue;
            int dx = x - w / 2, dz = z - l / 2;
            for (int i = 0; i < spin; i++) {
               int t = dx;
               dx = -dz;
               dz = t;
               b = Turn.block(b, Turn.CLOCKWISE);
            }
            p.set(cx + dx, cy + y, cz + dz, b);
         }
      }
      return p;
   }
}
