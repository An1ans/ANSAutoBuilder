package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Even rows of windows on a flat wall. Doors, corners and existing windows stay as they are. */
public final class Windows {
   public static final String[] STYLES = {"Прості", "З віконницями", "Аркові", "Вітражні", "Суцільні смуги", "Бійниці"};
   public int style = 1, width = 2, height = 2, gap = 2, sill = 2, floor = 5;
   public BlockEntry glass = Materials.of("glass_pane"), frame = Materials.of("planks:1");

   private Plan p;
   private int[] at;
   private int side, across;
   private Set<Long> wall;

   /**
    * @param at a block of the wall
    * @param side the side of the block that faces outside
    * @param to the opposite corner of the area, or null for one window right there
    */
   public Plan build(StudioDocument doc, int[] at, int side, int[] to) {
      p = new Plan(doc);
      this.at = at;
      this.side = side;
      across = side + 1 & 3;
      wall = new HashSet<>();
      int u0 = 0, u1 = 0, v0 = 0, v1 = 0;
      ArrayDeque<int[]> queue = new ArrayDeque<>();
      if (part(0, 0)) queue.add(new int[]{0, 0});
      wall.add(Plan.key(0, 0, 0));
      int maxU = Integer.MAX_VALUE, minU = Integer.MIN_VALUE, minV = minU, maxV = maxU;
      if (to != null) {
         int u = (to[0] - at[0]) * Turn.DX[across] + (to[2] - at[2]) * Turn.DZ[across], v = to[1] - at[1];
         minU = Math.min(0, u);
         maxU = Math.max(0, u);
         minV = Math.min(0, v);
         maxV = Math.max(0, v);
      }
      while (!queue.isEmpty() && wall.size() < 60000) {
         int[] c = queue.remove();
         u0 = Math.min(u0, c[0]);
         u1 = Math.max(u1, c[0]);
         v0 = Math.min(v0, c[1]);
         v1 = Math.max(v1, c[1]);
         for (int d = 0; d < 4; d++) {
            int u = c[0] + Turn.DX[d], v = c[1] + Turn.DZ[d];
            if (u < minU || u > maxU || v < minV || v > maxV || !part(u, v) || !wall.add(Plan.key(u, v, 0))) continue;
            queue.add(new int[]{u, v});
         }
      }
      if (to == null) {
         // one window around the clicked block, shifted until it fits
         int w1 = style == 5 ? 1 : width;
         for (int dv : new int[]{(height - 1) / 2, 0, height - 1}) for (int du : new int[]{(w1 - 1) / 2, 0, w1 - 1}) if (window(-du, -dv, w1, height)) return p;
         p.note = "Тут вікно не вміщається: потрібна рівна стіна.";
         return p;
      }
      boolean drag = true;
      int margin = drag ? 0 : 1, w = style == 5 ? 1 : Math.min(width, u1 - u0 + 1 - 2 * margin), h = height;
      int room = u1 - u0 + 1 - 2 * margin, unit = w + Math.max(style == 1 ? 2 + (gap > 2 ? 1 : 0) : 1, gap);
      if (style == 4) {
         w = room - (drag ? 0 : 2);
         unit = w + 2;
      }
      int count = w < 1 ? 0 : (room + unit - w) / unit, used = count * unit - (unit - w), first = u0 + margin + (room - used) / 2;
      // spread what is left over between the windows
      int spare = count > 1 ? (room - used) / (count - 1) : 0;
      if (spare > 0 && style != 4) {
         unit += Math.min(spare, 1);
         used = count * unit - (unit - w);
         first = u0 + margin + (room - used) / 2;
      }
      int made = 0;
      for (int v = v0 + (drag ? 0 : sill); v + h <= v1 + 1; v += Math.max(floor, h + 2)) for (int i = 0; i < count; i++) if (window(first + i * unit, v, w, h)) made++;
      if (made == 0) p.note = "На цій стіні не вміщається жодне вікно.";
      return p;
   }

   private int x(int u, int out) {
      return at[0] + u * Turn.DX[across] + out * Turn.DX[side];
   }

   private int z(int u, int out) {
      return at[2] + u * Turn.DZ[across] + out * Turn.DZ[side];
   }

   private BlockEntry get(int u, int v, int out) {
      return p.doc.getBlock(x(u, out), at[1] + v, z(u, out));
   }

   private void set(int u, int v, int out, BlockEntry block) {
      p.set(x(u, out), at[1] + v, z(u, out), block);
   }

   private boolean part(int u, int v) {
      return Materials.cube(get(u, v, 0)) && Materials.soft(get(u, v, 1));
   }

   private boolean window(int u, int v, int w, int h) {
      for (int i = -1; i <= w; i++) for (int j = -1; j <= h; j++) {
         boolean corner = (i < 0 || i == w) && (j < 0 || j == h);
         if (!corner && !wall.contains(Plan.key(u + i, v + j, 0)) && (i >= 0 && i < w && j >= 0 && j < h || !Materials.cube(get(u + i, v + j, 0)))) return false;
      }
      boolean arch = style == 2 || style == 3;
      BlockEntry pane = style == 5 ? Materials.of("iron_bars") : glass;
      for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) {
         BlockEntry b = pane;
         // the wall behind a thick wall is cut as well, so the glass really lets light in
         if (style == 4 && i % 4 == 3) b = frame;
         if (style == 3) b = Materials.of(glass.block == net.minecraft.init.Blocks.glass_pane ? "stained_glass_pane:" + new int[]{14, 4, 11, 1, 3}[(int)(Mix.hash(i * i + (w - 1 - i) * (w - 1 - i), j, 0, 5) * 5)] : glass.getSpec());
         set(u + i, v + j, 0, b);
         for (int in = 1; in <= 3 && Materials.cube(get(u + i, v + j, -in)); in++) if (in == 3 || Materials.soft(get(u + i, v + j, -in - 1))) for (int k = 1; k <= in; k++) set(u + i, v + j, -k, BlockEntry.AIR);
      }
      if (style == 5) {
         soft(u, v + h, Materials.slab(frame, false));
         return true;
      }
      int inward = side + 2 & 3;
      if (arch) {
         // upper corners are rounded with stairs set into the opening
         if (w > 1 && h > 1) {
            set(u, v + h - 1, 0, Materials.stairs(frame, across + 2 & 3, true));
            set(u + w - 1, v + h - 1, 0, Materials.stairs(frame, across, true));
         }
         for (int j = 0; j < h; j++) {
            set(u - 1, v + j, 0, frame);
            set(u + w, v + j, 0, frame);
         }
      }
      for (int i = style == 1 ? 0 : -1; i < w + (style == 1 ? 0 : 1); i++) {
         soft(u + i, v - 1, Materials.stairs(frame, inward, true));
         soft(u + i, v + h, i < 0 || i == w ? Materials.slab(frame, false) : arch ? Materials.stairs(frame, inward, false) : Materials.slab(frame, false));
      }
      if (style == 1) for (int j = 0; j < h; j++) {
         BlockEntry shutter = new BlockEntry(net.minecraft.init.Blocks.trapdoor, Turn.trapdoor(inward, true));
         soft(u - 1, v + j, shutter);
         soft(u + w, v + j, shutter);
      }
      return true;
   }

   /** Something in front of the wall, only into free space. */
   private void soft(int u, int v, BlockEntry block) {
      if (get(u, v, 1).isAir()) set(u, v, 1, block);
   }
}
