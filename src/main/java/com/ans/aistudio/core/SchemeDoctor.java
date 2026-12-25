package com.ans.aistudio.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Looks for mistakes in a build. Knows nothing about Minecraft: a cell is an index into {@link #flags},
 * where entry 0 is air, so it runs off the game thread and in plain tests.
 */
public final class SchemeDoctor {
   /** Opaque full cube / any full cube / falls without support / still fluid / any fluid. */
   public static final int FULL = 1, CUBE = 2, FALLS = 4, SOURCE = 8, FLUID = 16;
   /** Lower half of a door; its way leads along Z; has a tile entity; cannot be built by hand. */
   public static final int DOOR = 32, DOOR_Z = 64, TILE = 128, ODD = 256;

   public static int light(int level) {
      return Math.min(15, level) << 12;
   }

   public static int opacity(int level) {
      return Math.min(15, level) << 16;
   }

   public enum Kind {
      DARK, FLOATING, ISLAND, HOLE, FLUID, FALLING, DOOR, ODD, MARGIN, HIDDEN
   }

   private static final int SMALL = 40, MAX_ROOF_HOLE = 4;

   public final int w, h, l;
   private final int[] cells, flags;
   private final int layer;
   public final Map<Kind, int[]> found = new EnumMap<>(Kind.class);
   /** First and last filled cell on each axis: x, y, z, x, y, z. Null for an empty build. */
   public final int[] bounds;
   private final byte[] light;

   public SchemeDoctor(int w, int h, int l, int[] cells, int[] flags) {
      this.w = w;
      this.h = h;
      this.l = l;
      this.layer = w * l;
      this.cells = cells;
      this.flags = flags;
      this.light = new byte[cells.length];
      this.bounds = bounds();
      if (bounds == null) return;
      light();
      put(Kind.DARK, dark());
      floating();
      put(Kind.HOLE, holes());
      scan();
   }

   public int index(int x, int y, int z) {
      return (y * l + z) * w + x;
   }

   public int x(int i) {
      return i % w;
   }

   public int y(int i) {
      return i / layer;
   }

   public int z(int i) {
      return i / w % l;
   }

   private void put(Kind kind, Ints list) {
      if (list.n > 0) found.put(kind, list.array());
   }

   private int flag(int i) {
      return i < 0 ? 0 : flags[cells[i]];
   }

   private boolean air(int i) {
      return i >= 0 && cells[i] == 0;
   }

   /** Neighbour in one of six directions (-x +x -z +z -y +y), or -1 outside. */
   private int near(int i, int side) {
      switch (side) {
         case 0: return i % w == 0 ? -1 : i - 1;
         case 1: return i % w == w - 1 ? -1 : i + 1;
         case 2: return i / w % l == 0 ? -1 : i - w;
         case 3: return i / w % l == l - 1 ? -1 : i + w;
         case 4: return i < layer ? -1 : i - layer;
         default: return i + layer >= cells.length ? -1 : i + layer;
      }
   }

   private int[] bounds() {
      int[] b = {w, h, l, -1, -1, -1};
      for (int i = 0; i < cells.length; i++) if (cells[i] != 0) {
         int[] p = {x(i), y(i), z(i)};
         for (int a = 0; a < 3; a++) {
            b[a] = Math.min(b[a], p[a]);
            b[a + 3] = Math.max(b[a + 3], p[a]);
         }
      }
      return b[3] < 0 ? null : b;
   }

   // Darkness

   private void light() {
      Ints[] levels = new Ints[16];
      for (int i = 0; i < 16; i++) levels[i] = new Ints();
      for (int i = 0; i < cells.length; i++) {
         int level = flag(i) >> 12 & 15;
         if (level > 0) {
            light[i] = (byte)level;
            levels[level].add(i);
         }
      }
      spread(levels);
   }

   private void spread(Ints[] levels) {
      for (int level = 15; level > 1; level--) {
         for (int k = 0; k < levels[level].n; k++) {
            int i = levels[level].a[k];
            if (light[i] != level) continue;
            for (int side = 0; side < 6; side++) {
               int j = near(i, side);
               if (j < 0) continue;
               int next = level - Math.max(1, flag(j) >> 16 & 15);
               if (next > light[j]) {
                  light[j] = (byte)next;
                  levels[next].add(j);
               }
            }
         }
      }
   }

   private boolean stand(int i) {
      return i >= 0 && (flag(i) & (CUBE | FLUID | DOOR)) == 0;
   }

   /** Cells under a roof, reachable from outside, where a monster could appear. */
   private Ints dark() {
      boolean[] outside = new boolean[cells.length];
      Ints queue = new Ints();
      for (int i = 0; i < cells.length; i++) {
         int x = x(i), y = y(i), z = z(i);
         if ((x == 0 || z == 0 || y == h - 1 || x == w - 1 || z == l - 1) && (flag(i) & FULL) == 0) {
            outside[i] = true;
            queue.add(i);
         }
      }
      for (int k = 0; k < queue.n; k++) for (int side = 0; side < 6; side++) {
         int j = near(queue.a[k], side);
         if (j >= 0 && !outside[j] && (flag(j) & FULL) == 0) {
            outside[j] = true;
            queue.add(j);
         }
      }
      Ints out = new Ints();
      boolean[] roof = new boolean[layer];
      for (int i = cells.length - 1; i >= layer; i--) {
         if (roof[i % layer] && outside[i] && light[i] < 8 && stand(i) && stand(near(i, 5)) && (flag(i - layer) & FULL) != 0) out.add(i);
         if ((flag(i) & CUBE) != 0) roof[i % layer] = true;
      }
      return out;
   }

   /**
    * Picks places for lamps until no dark cell is left. A lamp set into the floor lights the cell above it with 14,
    * the same as a torch standing there.
    * @return cells just above the lamps
    */
   public int[] lamps() {
      int[] todo = found.get(Kind.DARK);
      if (todo == null) return new int[0];
      boolean[] dark = new boolean[cells.length];
      for (int i : todo) dark[i] = true;
      int[] stamp = new int[cells.length];
      int[] turn = {0};
      Ints out = new Ints();
      for (int start : todo) {
         if (!dark[start] || light[start] >= 8) continue;
         Ints near = reach(start, 4, stamp, ++turn[0]);
         int best = start, score = 0;
         for (int k = 0, step = Math.max(1, near.n / 90); k < near.n; k += step) {
            int i = near.a[k];
            if (!dark[i] || light[i] >= 8 || (flag(i - layer) & TILE) != 0) continue;
            int n = 0;
            Ints lit = reach(i, 6, stamp, ++turn[0]);
            for (int j = 0; j < lit.n; j++) if (dark[lit.a[j]] && light[lit.a[j]] < 8) n++;
            if (n > score) {
               score = n;
               best = i;
            }
         }
         out.add(best);
         Ints[] levels = new Ints[16];
         for (int i = 0; i < 16; i++) levels[i] = new Ints();
         light[best] = 14;
         levels[14].add(best);
         spread(levels);
      }
      return out.array();
   }

   private Ints reach(int from, int steps, int[] stamp, int turn) {
      Ints q = new Ints();
      q.add(from);
      stamp[from] = turn;
      for (int k = 0, end = 1; steps > 0 && k < end; steps--, end = q.n) for (; k < end; k++) for (int side = 0; side < 6; side++) {
         int j = near(q.a[k], side);
         if (j >= 0 && stamp[j] != turn && (flag(j) >> 16 & 15) <= 1) {
            stamp[j] = turn;
            q.add(j);
         }
      }
      return q;
   }

   // Things in the air

   private void floating() {
      boolean[] seen = new boolean[cells.length];
      int ground = bounds[1] * layer;
      Ints q = new Ints();
      for (int i = ground; i < ground + layer; i++) if (cells[i] != 0) {
         seen[i] = true;
         q.add(i);
      }
      join(q, seen);
      Ints small = new Ints(), large = new Ints();
      for (int i = ground; i < cells.length; i++) if (cells[i] != 0 && !seen[i]) {
         q = new Ints();
         seen[i] = true;
         q.add(i);
         join(q, seen);
         Ints to = q.n <= SMALL ? small : large;
         for (int k = 0; k < q.n; k++) to.add(q.a[k]);
      }
      put(Kind.FLOATING, small);
      put(Kind.ISLAND, large);
   }

   /** Blocks that touch even by a corner hold together. */
   private void join(Ints q, boolean[] seen) {
      for (int k = 0; k < q.n; k++) {
         int i = q.a[k], x = x(i), y = y(i), z = z(i);
         for (int yy = Math.max(0, y - 1); yy <= Math.min(h - 1, y + 1); yy++)
            for (int zz = Math.max(0, z - 1); zz <= Math.min(l - 1, z + 1); zz++)
               for (int xx = Math.max(0, x - 1); xx <= Math.min(w - 1, x + 1); xx++) {
                  int j = index(xx, yy, zz);
                  if (cells[j] != 0 && !seen[j]) {
                     seen[j] = true;
                     q.add(j);
                  }
               }
      }
   }

   // Holes

   private boolean cube(int i) {
      return i >= 0 && (flag(i) & CUBE) != 0;
   }

   private Ints holes() {
      Ints out = new Ints();
      boolean[] taken = new boolean[cells.length];
      for (int i = 0; i < cells.length; i++) {
         if (cells[i] != 0 || taken[i]) continue;
         int solid = 0;
         for (int side = 0; side < 6; side++) if (cube(near(i, side))) solid |= 1 << side;
         // Ends of the hole face open air, all its other sides are blocks.
         if (solid == 63 || solid == 0b111100 && through(i, 0) || solid == 0b110011 && through(i, 2)) {
            out.add(i);
         } else if ((solid & 0b110000) == 0 && (solid & 15) != 0) {
            Ints q = gap(i, taken);
            for (int k = 0; q != null && k < q.n; k++) {
               taken[q.a[k]] = true;
               out.add(q.a[k]);
            }
         }
      }
      return out;
   }

   /** One block thick: what lies before and behind is open space, not the rest of a tunnel. */
   private boolean through(int i, int side) {
      for (int s = side; s < side + 2; s++) {
         int j = near(i, s);
         if (!air(j)) return false;
         int walls = 0;
         for (int k = 0; k < 6; k++) if (k / 2 != side / 2 && cube(near(j, k))) walls++;
         if (walls == 4) return false;
      }
      return true;
   }

   private Ints gap(int from, boolean[] taken) {
      Ints q = new Ints();
      q.add(from);
      for (int k = 0; k < q.n; k++) {
         int i = q.a[k];
         int up = near(i, 5), down = near(i, 4);
         if (!air(up) || !air(down) || taken[i]) return null;
         boolean shaftUp = true, shaftDown = true;
         for (int side = 0; side < 4; side++) {
            int j = near(i, side);
            if (j < 0) return null;
            shaftUp &= cube(near(up, side));
            shaftDown &= cube(near(down, side));
            if (cube(j)) continue;
            if (cells[j] != 0) return null;
            if (!q.has(j)) q.add(j);
            if (q.n > MAX_ROOF_HOLE) return null;
         }
         if (shaftUp || shaftDown) return null;
      }
      return q;
   }

   // Everything that one look at a cell and its neighbours can tell

   private void scan() {
      Ints fluid = new Ints(), falling = new Ints(), door = new Ints(), odd = new Ints(), hidden = new Ints();
      boolean[] leak = new boolean[cells.length];
      for (int i = 0; i < cells.length; i++) {
         if (cells[i] == 0) continue;
         int f = flag(i), down = near(i, 4);
         if ((f & ODD) != 0) odd.add(i);
         if ((f & SOURCE) != 0) for (int side = 0; side < 5; side++) {
            int j = near(i, side);
            if (air(j) && !leak[j]) {
               leak[j] = true;
               fluid.add(j);
            }
         }
         if ((f & FALLS) != 0 && down >= 0 && (air(down) || (flag(down) & FLUID) != 0)) falling.add(i);
         if ((f & DOOR) != 0) for (int side = (f & DOOR_Z) != 0 ? 2 : 0, end = side + 2; side < end; side++) {
            int a = near(i, side), b = a < 0 ? -1 : near(a, 5);
            for (int j : new int[] {a, b}) if ((flag(j) & (FULL | TILE)) == FULL) door.add(j);
         }
         if ((f & (FULL | TILE)) == FULL && (f >> 12 & 15) == 0) {
            boolean covered = true;
            for (int side = 0; covered && side < 6; side++) covered = (flag(near(i, side)) & FULL) != 0;
            if (covered && (flag(near(i, 5)) & FALLS) == 0) hidden.add(i);
         }
      }
      put(Kind.FLUID, fluid);
      put(Kind.FALLING, falling);
      put(Kind.DOOR, door);
      put(Kind.ODD, odd);
      put(Kind.HIDDEN, hidden);
      if (bounds[3] - bounds[0] + 1 < w || bounds[4] - bounds[1] + 1 < h || bounds[5] - bounds[2] + 1 < l) found.put(Kind.MARGIN, new int[0]);
   }

   /** One cell for every separate place, the largest place first. */
   public int[] places(Kind kind) {
      int[] all = found.get(kind);
      if (all == null) return new int[0];
      boolean[] mine = new boolean[cells.length];
      for (int i : all) mine[i] = true;
      List<int[]> groups = new ArrayList<>();
      for (int start : all) if (mine[start]) {
         Ints q = new Ints();
         mine[start] = false;
         q.add(start);
         for (int k = 0; k < q.n; k++) for (int side = 0; side < 6; side++) {
            int j = near(q.a[k], side);
            if (j >= 0 && mine[j]) {
               mine[j] = false;
               q.add(j);
            }
         }
         groups.add(new int[] {q.a[q.n / 2], q.n});
      }
      Collections.sort(groups, new Comparator<int[]>() {
         @Override
         public int compare(int[] a, int[] b) {
            return Integer.compare(b[1], a[1]);
         }
      });
      int[] out = new int[groups.size()];
      for (int i = 0; i < out.length; i++) out[i] = groups.get(i)[0];
      return out;
   }

   private static final class Ints {
      int[] a = new int[8];
      int n;

      void add(int v) {
         if (n == a.length) a = Arrays.copyOf(a, n * 2);
         a[n++] = v;
      }

      boolean has(int v) {
         for (int i = 0; i < n; i++) if (a[i] == v) return true;
         return false;
      }

      int[] array() {
         return Arrays.copyOf(a, n);
      }
   }
}
