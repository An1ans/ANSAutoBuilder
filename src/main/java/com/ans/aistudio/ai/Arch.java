package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;

/**
 * Canvas for hand-written buildings. A block is {@code id << 4 | meta} (vanilla only), or a handle from {@link #mix}.
 * Directions are the stair metas: 0 east (+x), 1 west, 2 south (+z), 3 north. Every call works in the current local
 * frame, see {@link #at}; metas are turned together with the frame. y = 0 is the ground surface block.
 */
class Arch {
   static final int CX = 200, CY = 128, CZ = 200, OY = 28;
   static final int E = 0, W = 1, S = 2, N = 3;
   static final int[] DX = {1, -1, 0, 0}, DZ = {0, 0, 1, -1}, CW = {2, 3, 1, 0}, OPP = {1, 0, 3, 2};
   static final int KEEP = -1;

   static final int STONE = b(1), GRASS = b(2), DIRT = b(3), PODZOL = b(3, 2), COBBLE = b(4), MOSSY = b(48), BEDROCK = b(7), WATER = b(9), LAVA = b(11), SAND = b(12),
      GRAVEL = b(13), GLASS = b(20), SANDSTONE = b(24), CHISELSAND = b(24, 1), SMOOTHSAND = b(24, 2), WHITE = b(35), GOLD = b(41), IRON = b(42), SMOOTH = b(43, 8), DSLAB = b(43),
      BRICK = b(45), BOOKS = b(47), OBSIDIAN = b(49), DIAMOND = b(57), CRAFT = b(58), SNOWBLOCK = b(80), CLAY = b(82), FENCE = b(85), SOUL = b(88), GLOW = b(89), SBRICK = b(98),
      SBMOSS = b(98, 1), SBCRACK = b(98, 2), SBCHISEL = b(98, 3), BARS = b(101), PANE = b(102), MELON = b(103), NBRICK = b(112), NFENCE = b(113), ENDSTONE = b(121),
      WALL = b(139), MOSSWALL = b(139, 1), QUARTZ = b(155), QCHISEL = b(155, 1), PILLAR = b(155, 2), HARDCLAY = b(172), COAL = b(173), PACKED = b(174),
      TORCH = b(50), LADDER = b(65), VINE = b(106), RAIL = b(66), WEB = b(30), CAULDRON = b(118, 3), JACK = b(91), REDSTONE = b(152), EMERALD = b(133), LAPIS = b(22), HOPPER = b(154);

   /** Full block, stairs id and slab (bottom) of one material. */
   static final class M {
      final int full, stair, slab;

      M(int full, int stair, int slab) {
         this.full = full;
         this.stair = stair << 4;
         this.slab = slab;
      }

      M body(int other) {
         return new M(other, this.stair >> 4, this.slab);
      }
   }

   static final M OAK = new M(b(5), 53, b(126)), SPRUCE = new M(b(5, 1), 134, b(126, 1)), BIRCH = new M(b(5, 2), 135, b(126, 2)), JUNGLE = new M(b(5, 3), 136, b(126, 3)),
      ACACIA = new M(b(5, 4), 163, b(126, 4)), DARK = new M(b(5, 5), 164, b(126, 5)), COB = new M(COBBLE, 67, b(44, 3)), BRK = new M(BRICK, 108, b(44, 4)),
      SBR = new M(SBRICK, 109, b(44, 5)), NET = new M(NBRICK, 114, b(44, 6)), SND = new M(SANDSTONE, 128, b(44, 1)), QTZ = new M(QUARTZ, 156, b(44, 7)), STN = new M(SMOOTH, 109, b(44));
   static final int OAKLOG = b(17), SPRUCELOG = b(17, 1), BIRCHLOG = b(17, 2), JUNGLELOG = b(17, 3), ACACIALOG = b(162), DARKLOG = b(162, 1);

   static int b(int id) {
      return id << 4;
   }

   static int b(int id, int meta) {
      return id << 4 | meta;
   }

   static int clay(int color) {
      return b(159, color);
   }

   static int wool(int color) {
      return b(35, color);
   }

   static int glass(int color) {
      return b(95, color);
   }

   static int pane(int color) {
      return b(160, color);
   }

   static int carpet(int color) {
      return b(171, color);
   }

   final char[] v = new char[CX * CY * CZ];
   final Random r;
   private final long seed;
   private final List<int[]> mixes = new ArrayList<>();
   private int ox = CX / 2, oy = OY, oz = CZ / 2, rot;
   /** Set to false: only empty cells are written. */
   boolean over = true;

   Arch(long seed) {
      this.r = new Random(seed * 7919L + 13L);
      this.seed = seed;
   }

   // ---- frame -------------------------------------------------------------------------------------------------------

   /** Runs {@code body} in a frame at (x, y, z) whose +z looks to {@code dir}; +x is then to the left of that look. */
   void at(int x, int y, int z, int dir, Runnable body) {
      int sx = this.ox, sy = this.oy, sz = this.oz, sr = this.rot;
      this.ox = sx + this.wx(x, z);
      this.oy = sy + y;
      this.oz = sz + this.wz(x, z);
      this.rot = sr + (dir == S ? 0 : dir == W ? 1 : dir == N ? 2 : 3) & 3;
      try {
         body.run();
      } finally {
         this.ox = sx;
         this.oy = sy;
         this.oz = sz;
         this.rot = sr;
      }
   }

   private int wx(int x, int z) {
      return this.rot == 0 ? x : this.rot == 1 ? -z : this.rot == 2 ? -x : z;
   }

   private int wz(int x, int z) {
      return this.rot == 0 ? z : this.rot == 1 ? x : this.rot == 2 ? -z : -x;
   }

   private int cell(int x, int y, int z) {
      int a = this.ox + this.wx(x, z), h = this.oy + y, c = this.oz + this.wz(x, z);
      return a < 1 || h < 0 || c < 1 || a >= CX - 1 || h >= CY || c >= CZ - 1 ? -1 : (h * CZ + c) * CX + a;
   }

   private static int turn(int d, int times) {
      for (int i = 0; i < times; i++) {
         d = CW[d];
      }
      return d;
   }

   private static final int[] FACE = {5, 4, 3, 2};

   private static int turnBlock(int value, int rot) {
      if (rot == 0) {
         return value;
      }
      int id = value >> 4, m = value & 15;
      if (stairs(id)) {
         return id << 4 | m & 12 | turn(m & 3, rot);
      }
      switch (id) {
         case 50: case 69: case 77: case 143:
            return m >= 1 && m <= 4 ? id << 4 | turn(m - 1, rot) + 1 : value;
         case 23: case 54: case 61: case 62: case 65: case 68: case 130: case 146: case 154: case 158:
            return m >= 2 && m <= 5 ? id << 4 | FACE[turn(m == 5 ? E : m == 4 ? W : m == 3 ? S : N, rot)] : value;
         case 64: case 71:
            return m >= 8 ? value : id << 4 | m & 12 | m + rot & 3;
         case 26: case 86: case 91: case 107:
            return id << 4 | m & 12 | m + rot & 3;
         case 96:
            int e = turn((m & 3) == 0 ? S : (m & 3) == 1 ? N : (m & 3) == 2 ? E : W, rot);
            return id << 4 | m & 12 | (e == S ? 0 : e == N ? 1 : e == E ? 2 : 3);
         case 17: case 162: case 170:
            return (rot & 1) == 1 && (m & 12) != 0 && (m & 12) != 12 ? value ^ 12 : value;
         case 155:
            return (rot & 1) == 1 && m >= 3 ? id << 4 | 7 - m : value;
         case 66: case 145:
            return (rot & 1) == 1 && m < 2 ? value ^ 1 : value;
         default:
            return value;
      }
   }

   static boolean stairs(int id) {
      return id == 53 || id == 67 || id == 108 || id == 109 || id == 114 || id == 128 || id >= 134 && id <= 136 || id == 156 || id == 163 || id == 164;
   }

   // ---- materials ---------------------------------------------------------------------------------------------------

   /** Random mixture: block, weight, block, weight... KEEP leaves the cell as it was. */
   int mix(int... pairs) {
      this.mixes.add(pairs);
      return 1 << 20 | this.mixes.size() - 1;
   }

   /** {@code base}, with {@code worn} appearing in soft patches; share is in percent. */
   int patch(int base, int worn, int share) {
      this.mixes.add(new int[]{base, worn, share});
      return 1 << 21 | this.mixes.size() - 1;
   }

   private int resolve(int value, int x, int y, int z) {
      while (value >= 1 << 20) {
         int[] p = this.mixes.get(value & 0xFFFFF);
         if (value >= 1 << 21) {
            value = noise(x * 0.31 + y * 0.17, y * 0.33 + z * 0.29) + (hash(x, y, z) % 100) / 400.0 < p[2] / 100.0 ? p[1] : p[0];
         } else {
            int sum = 0;
            for (int i = 1; i < p.length; i += 2) {
               sum += p[i];
            }
            int pick = hash(x, y, z) % sum, i = 0;
            while (pick >= p[i + 1]) {
               pick -= p[i + 1];
               i += 2;
            }
            value = p[i];
         }
      }
      return value;
   }

   private int hash(int x, int y, int z) {
      long h = this.seed * 0x9E3779B97F4A7C15L ^ x * 73428767L ^ y * 912931L * 31L ^ z * 42317861L;
      h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
      h ^= h >>> 32;
      return (int)(h & 0x3FFFFFFF);
   }

   /** Value noise in 0..1. */
   double noise(double x, double z) {
      int ix = (int)Math.floor(x), iz = (int)Math.floor(z);
      double fx = x - ix, fz = z - iz;
      fx = fx * fx * (3 - 2 * fx);
      fz = fz * fz * (3 - 2 * fz);
      double a = this.hash(ix, 7, iz) % 1000, c = this.hash(ix + 1, 7, iz) % 1000, d = this.hash(ix, 7, iz + 1) % 1000, e = this.hash(ix + 1, 7, iz + 1) % 1000;
      return ((a * (1 - fx) + c * fx) * (1 - fz) + (d * (1 - fx) + e * fx) * fz) / 1000.0;
   }

   boolean chance(int percent) {
      return this.r.nextInt(100) < percent;
   }

   int any(int... values) {
      return values[this.r.nextInt(values.length)];
   }

   static int st(M m, int up) {
      return m.stair | up;
   }

   /** Upside-down stairs. */
   static int su(M m, int up) {
      return m.stair | up | 4;
   }

   static int top(M m) {
      return m.slab | 8;
   }

   // ---- primitives --------------------------------------------------------------------------------------------------

   void s(int x, int y, int z, int block) {
      int i = this.cell(x, y, z);
      if (i >= 0 && (this.over || this.v[i] == 0)) {
         int value = this.resolve(block, i % CX, i / (CX * CZ), i / CX % CZ);
         if (value != KEEP) {
            this.v[i] = (char)turnBlock(value, block >= 1 << 20 ? 0 : this.rot);
         }
      }
   }

   int g(int x, int y, int z) {
      int i = this.cell(x, y, z);
      return i < 0 ? 0 : this.v[i];
   }

   boolean air(int x, int y, int z) {
      return this.g(x, y, z) == 0;
   }

   /** Writes only into an empty cell. */
   void put(int x, int y, int z, int block) {
      if (this.air(x, y, z)) {
         this.s(x, y, z, block);
      }
   }

   void f(int x0, int y0, int z0, int x1, int y1, int z1, int block) {
      for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
         for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
               this.s(x, y, z, block);
            }
         }
      }
   }

   void walls(int x0, int y0, int z0, int x1, int y1, int z1, int block) {
      this.f(x0, y0, z0, x1, y1, z0, block);
      this.f(x0, y0, z1, x1, y1, z1, block);
      this.f(x0, y0, z0, x0, y1, z1, block);
      this.f(x1, y0, z0, x1, y1, z1, block);
   }

   /** Horizontal ring of stairs outside a rectangle; {@code inward}: the high side looks at the rectangle. */
   void ring(int x0, int y, int z0, int x1, int z1, M m, boolean inward, boolean upside) {
      int u = upside ? 4 : 0;
      for (int x = x0; x <= x1; x++) {
         this.s(x, y, z0, m.stair | (inward ? S : N) | u);
         this.s(x, y, z1, m.stair | (inward ? N : S) | u);
      }
      for (int z = z0 + 1; z < z1; z++) {
         this.s(x0, y, z, m.stair | (inward ? E : W) | u);
         this.s(x1, y, z, m.stair | (inward ? W : E) | u);
      }
      if (inward) {
         this.s(x0, y, z0, m.stair | E | u);
         this.s(x0, y, z1, m.stair | E | u);
         this.s(x1, y, z0, m.stair | W | u);
         this.s(x1, y, z1, m.stair | W | u);
      }
   }

   void disc(double cx, double cz, double rad, int y0, int y1, int block) {
      this.tube(cx, cz, rad, -1, y0, y1, block);
   }

   /** Ring between radii {@code in} (exclusive) and {@code rad}. */
   void tube(double cx, double cz, double rad, double in, int y0, int y1, int block) {
      for (int y = y0; y <= y1; y++) {
         for (int z = (int)Math.floor(cz - rad); z <= cz + rad + 1; z++) {
            for (int x = (int)Math.floor(cx - rad); x <= cx + rad + 1; x++) {
               double d = Math.hypot(x - cx, z - cz);
               if (d <= rad && d > in) {
                  this.s(x, y, z, block);
               }
            }
         }
      }
   }

   /** Ellipsoid; {@code shell} 0 is solid, otherwise wall thickness. Only y >= {@code from} is written. */
   void ball(double cx, double cy, double cz, double rx, double ry, double rz, double shell, int from, int block) {
      for (int y = Math.max(from, (int)Math.floor(cy - ry)); y <= cy + ry + 1; y++) {
         for (int z = (int)Math.floor(cz - rz); z <= cz + rz + 1; z++) {
            for (int x = (int)Math.floor(cx - rx); x <= cx + rx + 1; x++) {
               double a = (x - cx) / rx, h = (y - cy) / ry, c = (z - cz) / rz;
               if (a * a + h * h + c * c <= 1) {
                  if (shell > 0) {
                     double p = (x - cx) / (rx - shell), q = (y - cy) / (ry - shell), t = (z - cz) / (rz - shell);
                     if (p * p + q * q + t * t <= 1) {
                        continue;
                     }
                  }
                  this.s(x, y, z, block);
               }
            }
         }
      }
   }

   /** Round spire: solid of revolution with radius given per layer, skinned with stairs that climb to the axis. */
   void spire(double cx, double cz, int y, double[] radii, M m) {
      for (int i = 0; i < radii.length; i++) {
         double rad = radii[i], next = i + 1 < radii.length ? radii[i + 1] : -1;
         for (int z = (int)Math.floor(cz - rad); z <= cz + rad + 1; z++) {
            for (int x = (int)Math.floor(cx - rad); x <= cx + rad + 1; x++) {
               double a = x - cx, c = z - cz, d = Math.hypot(a, c);
               if (d <= rad && d > Math.min(next, rad - 1.45)) {
                  boolean step = d > next;
                  int dir = Math.abs(a) > Math.abs(c) ? (a > 0 ? W : E) : (c > 0 ? N : S);
                  this.s(x, y + i, z, step && rad - next < 1.6 && d > 0.6 ? st(m, dir) : m.full);
               }
            }
         }
      }
   }

   static double[] cone(double rad, int h, double curve) {
      double[] out = new double[h];
      for (int i = 0; i < h; i++) {
         out[i] = Math.max(0.4, rad * Math.pow(1.0 - (double)i / h, curve));
      }
      return out;
   }

   /** Vertical disc in the local XY plane (wheels, clocks, rose windows). */
   void wheel(double cx, double cy, int z, double rad, double in, int block) {
      for (int y = (int)Math.floor(cy - rad); y <= cy + rad + 1; y++) {
         for (int x = (int)Math.floor(cx - rad); x <= cx + rad + 1; x++) {
            double d = Math.hypot(x - cx, y - cy);
            if (d <= rad && d > in) {
               this.s(x, y, z, block);
            }
         }
      }
   }

   void line(double x0, double y0, double z0, double x1, double y1, double z1, int block) {
      int n = (int)Math.ceil(Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0))) * 1.4) + 1;
      for (int i = 0; i <= n; i++) {
         double t = (double)i / n;
         this.s((int)Math.round(x0 + (x1 - x0) * t), (int)Math.round(y0 + (y1 - y0) * t), (int)Math.round(z0 + (z1 - z0) * t), block);
      }
   }

   // ---- roofs -------------------------------------------------------------------------------------------------------

   /**
    * One slope step at {@code half} (height in half blocks), rising towards {@code dir}. Rises: 'h' half block, '1' one
    * block, '2' and '3' two and three blocks. Returns the new height.
    */
   private int slope(int x, int y, int z, int half, char rise, int dir, M m) {
      int base = y + half / 2;
      if (rise == 'h') {
         this.s(x, base, z, half % 2 == 0 ? m.slab : top(m));
         return half + 1;
      }
      if (half % 2 != 0) {
         this.s(x, base, z, top(m));
         base++;
         half++;
      }
      for (int i = 1; i < rise - '0'; i++) {
         this.s(x, base++, z, m.full);
         half += 2;
      }
      this.s(x, base, z, st(m, dir));
      return half + 2;
   }

   private static char rise(String profile, int i) {
      return profile.charAt(Math.min(i, profile.length() - 1));
   }

   /**
    * Gable roof, ridge along x, over the wall rectangle. {@code eave}: overhang of the slopes, {@code over}: overhang of
    * the gable ends, {@code fill}: gable wall (0 = open), {@code trim}: barge boards. {@code y} is the first course above
    * the wall top. Returns the ridge height.
    */
   int gable(int x0, int z0, int x1, int z1, int y, int eave, int over, String profile, M m, M trim, int fill) {
      int lo = z0 - eave, hi = z1 + eave, half = -2 * this.drop(profile, eave), n = (hi - lo) / 2;
      int[] heights = new int[n + 1];
      for (int i = 0; i <= n; i++) {
         char c = rise(profile, i);
         boolean ridge = lo + i == hi - i;
         int next = half;
         for (int x = x0 - over; x <= x1 + over; x++) {
            M use = trim != null && (x == x0 - over || x == x1 + over) ? trim : m;
            if (ridge) {
               for (int k = 0; k < (c == 'h' ? 0 : c - '1'); k++) {
                  this.s(x, y + half / 2 + k, lo + i, use.full);
               }
               int cap = half / 2 + (c == 'h' ? 0 : c - '1');
               this.s(x, y + cap, lo + i, half % 2 == 0 ? use.slab : use.full);
               next = 2 * cap + 1;
            } else {
               this.slope(x, y, lo + i, half, c, S, use);
               next = this.slope(x, y, hi - i, half, c, N, use);
            }
         }
         heights[i] = y + half / 2;
         if (fill != 0 && lo + i >= z0) {
            for (int h = y; h < y + half / 2; h++) {
               for (int z : new int[]{lo + i, hi - i}) {
                  this.put(x0, h, z, fill);
                  this.put(x1, h, z, fill);
               }
            }
         }
         half = next;
      }
      return y + half / 2;
   }

   /** Whole blocks the eave hangs below the wall top. */
   private int drop(String profile, int eave) {
      int half = 0;
      for (int i = 0; i < eave; i++) {
         char c = rise(profile, i);
         half += c == 'h' ? 1 : 2 * (c - '0');
      }
      return half / 2;
   }

   /** Gable roof with the ridge along z. */
   int gableZ(int x0, int z0, int x1, int z1, int y, int eave, int over, String profile, M m, M trim, int fill) {
      int[] out = new int[1];
      this.at(0, 0, 0, W, () -> out[0] = this.gable(z0, -x1, z1, -x0, y, eave, over, profile, m, trim, fill));
      return out[0];
   }

   /** Hip roof; stops after {@code max} rings and closes with a flat cap when max > 0. Returns the top height. */
   int hip(int x0, int z0, int x1, int z1, int y, int eave, String profile, M m, int max) {
      int a = x0 - eave, c = z0 - eave, b = x1 + eave, d = z1 + eave, half = -2 * this.drop(profile, eave);
      for (int i = 0; a <= b && c <= d; i++, a++, c++, b--, d--) {
         if (max > 0 && i >= max) {
            this.f(a, y + half / 2, c, b, y + half / 2, d, half % 2 == 0 ? m.slab : m.full);
            return y + half / 2;
         }
         char q = rise(profile, i);
         int next = half;
         if (a == b || c == d) {
            int k = half / 2;
            for (int h = 1; q != 'h' && h < q - '0'; h++, k++) {
               this.f(a, y + k, c, b, y + k, d, m.full);
            }
            this.f(a, y + k, c, b, y + k, d, half % 2 == 0 ? m.slab : m.full);
            return y + k + 1;
         }
         for (int x = a; x <= b; x++) {
            this.slope(x, y, c, half, q, S, m);
            next = this.slope(x, y, d, half, q, N, m);
         }
         for (int z = c + 1; z < d; z++) {
            this.slope(a, y, z, half, q, E, m);
            this.slope(b, y, z, half, q, W, m);
         }
         half = next;
      }
      return y + half / 2;
   }

   /** Flat roof with a parapet. */
   void parapet(int x0, int z0, int x1, int z1, int y, int roof, int wall, M cap) {
      this.f(x0, y, z0, x1, y, z1, roof);
      this.walls(x0, y, z0, x1, y + 1, z1, wall);
      this.walls(x0, y + 2, z0, x1, y + 2, z1, cap.slab);
   }

   /** Merlons on top of a rectangle. */
   void crenel(int x0, int y, int z0, int x1, int z1, int block, int slab) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (x == x0 || x == x1 || z == z0 || z == z1) {
               int k = x == x0 || x == x1 ? z - z0 + (x == x0 || x == x1 ? 0 : 1) : x - x0;
               int span = x == x0 || x == x1 ? z1 - z0 : x1 - x0;
               boolean up = Math.min(k, span - k) % 3 != 2;
               this.s(x, y, z, block);
               if (up) {
                  this.s(x, y + 1, z, slab);
               }
            }
         }
      }
   }

   // ---- facades -----------------------------------------------------------------------------------------------------

   /** Outer skin of a storey: posts and beams stand on the rectangle, the infill sits one block deeper. */
   static final class Skin {
      int post, beam, infill, base, glass = PANE, sill, shutter, box;
      int bay = 4, winW = 2, winH = 2, winY = 1, skip;
      M head;
      boolean brace;

      Skin(int post, int beam, int infill, int base) {
         this.post = post;
         this.beam = beam;
         this.infill = infill;
         this.base = base;
      }

      Skin win(int glass, int w, int h, int y, int bay) {
         this.glass = glass;
         this.winW = w;
         this.winH = h;
         this.winY = y;
         this.bay = bay;
         return this;
      }

      Skin sill(int block) {
         this.sill = block;
         return this;
      }

      Skin head(M m) {
         this.head = m;
         return this;
      }

      Skin brace() {
         this.brace = true;
         return this;
      }

      Skin flowers(int box) {
         this.box = box;
         return this;
      }

      /** Bays without a window: every n-th. */
      Skin skip(int n) {
         this.skip = n;
         return this;
      }

      Skin copy() {
         Skin s = new Skin(this.post, this.beam, this.infill, this.base).win(this.glass, this.winW, this.winH, this.winY, this.bay).sill(this.sill).head(this.head).flowers(this.box).skip(this.skip);
         s.brace = this.brace;
         return s;
      }
   }

   static int axis(int log, boolean alongX) {
      int id = log >> 4;
      return id == 17 || id == 162 ? log & ~12 | (alongX ? 4 : 8) : log;
   }

   /** One storey: y is the first free layer above the floor, h the clear height. The room inside is x0+2..x1-2. */
   void storey(int x0, int z0, int x1, int z1, int y, int h, Skin k) {
      this.f(x0 + 1, y, z0 + 1, x1 - 1, y + h - 1, z1 - 1, 0);
      this.side(x0, z1, x1 - x0 + 1, S, y, h, k);
      this.side(x1, z0, x1 - x0 + 1, N, y, h, k);
      this.side(x1, z1, z1 - z0 + 1, E, y, h, k);
      this.side(x0, z0, z1 - z0 + 1, W, y, h, k);
   }

   /** A facade of length n that starts at (x, z) and looks to dir. */
   void side(int x, int z, int n, int dir, int y, int h, Skin k) {
      this.at(x, y, z, dir, () -> {
         if (k.infill != 0) {
            this.f(1, 0, -1, n - 2, h - 1, -1, k.infill);
         }
         int bays = Math.max(1, (int)Math.round((n - 1) / (double)k.bay));
         int[] posts = new int[bays + 1];
         for (int i = 0; i <= bays; i++) {
            posts[i] = (int)Math.round(i * (n - 1) / (double)bays);
            if (2 * i > bays) {
               posts[i] = n - 1 - (int)Math.round((bays - i) * (n - 1) / (double)bays);
            }
         }
         for (int p : posts) {
            this.f(p, 0, 0, p, h - 1, 0, k.post);
         }
         if (k.beam != 0) {
            for (int i = 0; i < n; i++) {
               this.put(i, h - 1, 0, axis(k.beam, true));
            }
         }
         if (k.base != 0) {
            for (int i = 0; i < n; i++) {
               this.put(i, 0, 0, k.base);
            }
         }
         for (int i = 0; i < bays; i++) {
            int a = posts[i] + 1, w = posts[i + 1] - posts[i] - 1;
            if (k.glass == 0 || k.skip > 0 && i % k.skip == k.skip - 1) {
               if (k.brace && w >= 2) {
                  for (int j = 0; j < Math.min(w, h - 2); j++) {
                     this.put(i % 2 == 0 ? a + j : a + w - 1 - j, 1 + j, 0, k.post);
                  }
               }
               continue;
            }
            int ww = Math.min(k.winW, w), s = a + (w - ww) / 2;
            this.f(s, k.winY, -1, s + ww - 1, Math.min(h - 1, k.winY + k.winH - 1), -1, k.glass);
            for (int j = s; j < s + ww; j++) {
               if (k.sill != 0) {
                  this.put(j, k.winY - 1, 0, stairs(k.sill >> 4) ? k.sill & ~7 | N | 4 : k.sill);
               }
               if (k.head != null && k.winY + k.winH < h) {
                  this.put(j, k.winY + k.winH, 0, su(k.head, N));
               }
               if (k.box != 0 && this.air(j, k.winY, 0) && k.sill != 0) {
                  this.put(j, k.winY, 0, k.box);
               }
            }
         }
      });
   }

   /** Doorway cut through both skins, looking to dir. w is 1 or 2; frame may be 0. */
   void door(int x, int y, int z, int dir, int w, int doorId, int frame, M step) {
      this.at(x, y, z, dir, () -> {
         int hi = w == 1 ? 1 : 2;
         this.f(-1, 0, -1, hi, 2, 0, 0);
         if (frame != 0) {
            this.f(-1, 0, -1, -1, 2, 0, frame);
            this.f(hi, 0, -1, hi, 2, 0, frame);
         } else {
            this.f(-1, 0, -1, -1, 2, -1, this.g(-2, 1, -1) == 0 ? PLANKY : this.g(-2, 1, -1));
            this.f(hi, 0, -1, hi, 2, -1, this.g(hi + 1, 1, -1) == 0 ? PLANKY : this.g(hi + 1, 1, -1));
         }
         for (int i = 0; i < w; i++) {
            this.s(i, 2, -1, frame != 0 ? frame : PLANKY);
            this.s(i, 0, -1, b(doorId, 3));
            this.s(i, 1, -1, b(doorId, 8 + i));
            if (step != null) {
               this.s(i, 2, 0, su(step, N));
               this.s(i, -1, 0, step.full);
               this.s(i, -1, 1, st(step, N));
               for (int d = 1; d < 4 && this.air(i, -1 - d, 1 + d) && this.oy - 1 - d > OY; d++) {
                  this.s(i, -1 - d, 1 + d, st(step, N));
                  this.f(i, -1 - d, 1, i, -1 - d, d, step.full);
               }
            }
         }
      });
   }

   private static final int PLANKY = b(5, 1);

   /** Glazed opening in a one-block wall; (x, y) is the lower left corner in the frame of the wall. */
   void window(int x, int y, int z, int dir, int w, int h, int glass, M frame, int sill) {
      this.at(x, y, z, dir, () -> {
         this.f(0, 0, 0, w - 1, h - 1, 0, glass);
         for (int i = 0; i < w; i++) {
            if (frame != null) {
               this.s(i, h, 1, su(frame, N));
            }
            if (sill != 0) {
               this.s(i, -1, 1, stairs(sill >> 4) ? sill & ~7 | N | 4 : sill);
            }
         }
      });
   }

   /** Open shutters on both sides of a window placed with {@link #window}. */
   void shutters(int x, int y, int z, int dir, int w, int h) {
      this.at(x, y, z, dir, () -> {
         for (int i = 0; i < h; i++) {
            this.put(-1, i, 1, b(96, 5));
            this.put(w, i, 1, b(96, 5));
         }
      });
   }

   /** Dormer: a small gabled box whose front (width w, odd) looks to dir; it runs back until it meets the roof. */
   void dormer(int x, int y, int z, int dir, int w, int h, int depth, int wall, int glass, M m) {
      this.at(x, y, z, dir, () -> {
         int c = w / 2;
         this.f(-c, 0, -depth, c, h - 1, 0, wall);
         this.f(1 - c, 0, -depth, c - 1, h - 1, -1, 0);
         this.f(c > 1 ? 1 - c : 0, 1, 0, c > 1 ? c - 1 : 0, h - 1, 0, glass);
         for (int i = 0; i <= c + 1; i++) {
            for (int d = -depth; d <= 1; d++) {
               int hy = h - 1 + i, a = c + 1 - i;
               if (a == 0) {
                  this.s(0, hy, d, m.slab);
               } else {
                  this.s(-a, hy, d, st(m, E));
                  this.s(a, hy, d, st(m, W));
                  if (a <= c && d <= 0) {
                     if (d == 0) {
                        this.f(1 - a, hy, 0, a - 1, hy, 0, wall);
                     }
                  }
               }
            }
         }
      });
   }

   void chimney(int x, int z, int y0, int y1, int block, M cap) {
      this.f(x, y0, z, x + 1, y1, z + 1, block);
      this.ring(x - 1, y1, z - 1, x + 2, z + 2, cap, true, true);
      this.f(x, y1 + 1, z, x + 1, y1 + 1, z + 1, cap.full);
      this.s(x, y1 + 2, z, cap.slab);
      this.s(x + 1, y1 + 2, z + 1, cap.slab);
   }

   /** Straight flight going up to dir, h blocks high, with the headroom cleared. */
   void flight(int x, int y, int z, int dir, int h, int w, M m) {
      this.at(x, y, z, dir, () -> {
         for (int i = 0; i < h; i++) {
            for (int k = 0; k < w; k++) {
               this.f(k, i + 1, i, k, Math.max(i + 3, h), i, 0);
               this.s(k, i, i, st(m, S));
               if (i > 0) {
                  this.s(k, i - 1, i, su(m, N));
               }
            }
         }
      });
   }

   void lantern(int x, int y, int z, int post, int h) {
      this.f(x, y, z, x, y + h - 1, z, post);
      this.s(x, y + h, z, GLOW);
      this.s(x, y + h + 1, z, b(44));
      for (int d = 0; d < 4; d++) {
         this.s(x + DX[d], y + h, z + DZ[d], b(96, 4 | (d == E ? 3 : d == W ? 2 : d == S ? 1 : 0)));
      }
   }

   /** Lamp hanging from the ceiling block at y. */
   void lamp(int x, int y, int z, int drop) {
      if (drop > 0) {
         this.f(x, y - drop, z, x, y - 1, z, FENCE);
      }
      this.s(x, y - drop - 1, z, GLOW);
   }

   /** Fills upwards from y until something solid holds it. */
   void chain(int x, int y, int z, int block) {
      int top = y;
      while (top < 90 && this.air(x, top, z)) {
         top++;
      }
      if (top < 90) {
         this.f(x, y, z, x, top - 1, z, block);
      }
   }

   void awning(int x, int y, int z, int dir, int w, int c1, int c2) {
      this.at(x, y, z, dir, () -> {
         for (int i = 0; i < w; i++) {
            this.s(i, 0, 1, wool(i % 2 == 0 ? c1 : c2));
            this.s(i, 0, 2, carpet(i % 2 == 0 ? c1 : c2));
            this.s(i, -1, 2, 0);
         }
         for (int i = 0; i < w; i++) {
            this.s(i, 0, 2, 0);
            this.s(i, -1, 2, wool(i % 2 == 0 ? c1 : c2));
         }
      });
   }

   // ---- nature ------------------------------------------------------------------------------------------------------

   private static final int LEAF = 4;

   /** Uneven round plot with grass, or any other surface, at y = 0. */
   void plot(double cx, double cz, double rx, double rz, int surface) {
      for (int z = (int)(cz - rz - 3); z <= cz + rz + 3; z++) {
         for (int x = (int)(cx - rx - 3); x <= cx + rx + 3; x++) {
            double a = Math.atan2(z - cz, x - cx);
            double wob = 0.86 + 0.24 * this.noise(Math.cos(a) * 2.2 + 9, Math.sin(a) * 2.2 + 9);
            double p = Math.pow(Math.abs((x - cx) / rx), 2.6) + Math.pow(Math.abs((z - cz) / rz), 2.6);
            if (Math.pow(p, 1 / 2.6) <= wob) {
               this.s(x, 0, z, surface);
            }
         }
      }
   }

   /** Meandering path of width w painted over the ground. */
   void path(int x0, int z0, int x1, int z1, double w, int block) {
      double len = Math.max(1, Math.hypot(x1 - x0, z1 - z0)), nx = -(z1 - z0) / len, nz = (x1 - x0) / len;
      for (double t = 0; t <= 1; t += 0.4 / len) {
         double bend = Math.sin(t * Math.PI) * (this.noise(t * 3 + x0, z0 + 0.5) - 0.5) * Math.min(6, len * 0.25);
         double px = x0 + (x1 - x0) * t + nx * bend, pz = z0 + (z1 - z0) * t + nz * bend;
         double rad = w / 2 * (0.85 + 0.3 * this.noise(px * 0.5, pz * 0.5));
         for (int z = (int)Math.floor(pz - rad); z <= pz + rad + 1; z++) {
            for (int x = (int)Math.floor(px - rad); x <= px + rad + 1; x++) {
               if (Math.hypot(x - px, z - pz) <= rad && this.ground(x, z)) {
                  this.s(x, 0, z, block);
               }
            }
         }
      }
   }

   private boolean ground(int x, int z) {
      int id = this.g(x, 0, z) >> 4;
      return (id == 2 || id == 3 || id == 12 || id == 13 || id == 80) && this.air(x, 1, z);
   }

   private boolean free(int x, int y, int z) {
      return this.g(x, y, z) >> 4 == 2 && this.air(x, y + 1, z) && this.air(x, y + 2, z);
   }

   /** Tall grass, flowers and bushes over the free lawn. */
   void wild(int x0, int z0, int x1, int z1, int percent, int... flowers) {
      for (int z = z0; z <= z1; z++) {
         for (int x = x0; x <= x1; x++) {
            for (int y = 12; y >= -20; y--) {
               if (this.free(x, y, z) && this.sky(x, y + 1, z)) {
                  double d = this.noise(x * 0.22, z * 0.22);
                  if (this.r.nextInt(100) < percent * 2 * d) {
                     int k = this.r.nextInt(10);
                     if (k < 6 || flowers.length == 0) {
                        this.s(x, y + 1, z, b(31, k == 5 ? 2 : 1));
                     } else if (k < 9) {
                        this.s(x, y + 1, z, flowers[(int)(d * 7 + k) % flowers.length]);
                     } else if (d > 0.5) {
                        this.s(x, y + 1, z, b(175, 2));
                        this.s(x, y + 2, z, b(175, 8));
                     }
                  }
                  break;
               }
            }
         }
      }
   }

   boolean sky(int x, int y, int z) {
      for (int h = y; h < y + 9; h++) {
         if (!this.air(x, h, z)) {
            return false;
         }
      }
      return true;
   }

   void blob(double cx, double cy, double cz, double rx, double ry, double rz, int leaf) {
      for (int y = (int)Math.floor(cy - ry); y <= cy + ry + 1; y++) {
         for (int z = (int)Math.floor(cz - rz); z <= cz + rz + 1; z++) {
            for (int x = (int)Math.floor(cx - rx); x <= cx + rx + 1; x++) {
               double a = (x - cx) / rx, h = (y - cy) / ry, c = (z - cz) / rz, d = a * a + h * h + c * c;
               if (d <= 0.72 || d <= 1.05 && this.hash(x, y, z) % 100 < 62) {
                  this.put(x, y, z, leaf);
               }
            }
         }
      }
   }

   static final int OAKLEAF = b(18, LEAF), SPRUCELEAF = b(18, LEAF | 1), BIRCHLEAF = b(18, LEAF | 2), JUNGLELEAF = b(18, LEAF | 3), ACACIALEAF = b(161, LEAF), DARKLEAF = b(161, LEAF | 1);

   /** Broad tree with a leaning trunk, roots and several crowns. */
   void oak(int x, int y, int z, int h, int log, int leaf) {
      double lx = this.r.nextDouble() * 2 - 1, lz = this.r.nextDouble() * 2 - 1;
      for (int i = -1; i < h; i++) {
         double t = Math.pow(Math.max(0, i) / (double)h, 1.6);
         this.s(x + (int)Math.round(lx * t * 2), y + i, z + (int)Math.round(lz * t * 2), log);
         if (i > 0) {
            this.s(x + (int)Math.round(lx * Math.pow((i - 1) / (double)h, 1.6) * 2), y + i, z + (int)Math.round(lz * t * 2), log);
         }
      }
      for (int d = 0; d < 4; d++) {
         if (this.chance(55) && h > 5 && !this.air(x + DX[d], y - 1, z + DZ[d])) {
            this.put(x + DX[d], y, z + DZ[d], log | 12);
         }
      }
      double tx = x + lx * 2, tz = z + lz * 2, k = Math.min(3.6, 1.7 + h * 0.22);
      this.blob(tx, y + h, tz, k, k * 0.8, k, leaf);
      int n = 2 + h / 3;
      for (int i = 0; i < n; i++) {
         double a = i * Math.PI * 2 / n + this.r.nextDouble(), d = k * (0.7 + this.r.nextDouble() * 0.35), up = y + h - 1.2 - this.r.nextInt(2);
         double bx = tx + Math.cos(a) * d, bz = tz + Math.sin(a) * d;
         this.line(x + lx, y + h - 3, z + lz, bx, up, bz, log | 12);
         this.blob(bx, up + 0.4, bz, k * 0.72, k * 0.55, k * 0.72, leaf);
      }
   }

   void birch(int x, int y, int z, int h) {
      this.f(x, y - 1, z, x, y + h, z, BIRCHLOG);
      this.blob(x, y + h * 0.72, z, 2.3, h * 0.36, 2.3, BIRCHLEAF);
      this.blob(x, y + h + 0.6, z, 1.4, 1.8, 1.4, BIRCHLEAF);
   }

   void spruce(int x, int y, int z, int h, boolean snow) {
      this.f(x, y - 1, z, x, y + h - 1, z, SPRUCELOG);
      for (int i = 2; i <= h + 1; i++) {
         double t = (h + 1 - i) / (double)h, rad = Math.max(0.4, t * h * 0.36 * ((h - i) % 3 == 0 ? 1.15 : (h - i) % 3 == 1 ? 0.85 : 0.6) + 0.4);
         for (int a = (int)-rad - 1; a <= rad + 1; a++) {
            for (int c = (int)-rad - 1; c <= rad + 1; c++) {
               double d = Math.hypot(a, c);
               if (d <= rad && (d < rad - 0.7 || this.hash(x + a, y + i, z + c) % 100 < 72)) {
                  this.put(x + a, y + i, z + c, SPRUCELEAF);
               }
            }
         }
      }
      if (snow) {
         this.cap(x - 6, z - 6, x + 6, z + 6, y + 1, y + h + 3, 70, true);
      }
   }

   /** Thin snow on everything open to the sky. */
   void cap(int x0, int z0, int x1, int z1, int y0, int y1, int percent, boolean leavesOnly) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            for (int y = y1; y >= y0; y--) {
               int g = this.g(x, y, z);
               if (g != 0) {
                  int id = g >> 4;
                  boolean leaf = id == 18 || id == 161;
                  boolean solid = leaf || !leavesOnly && Block.getBlockById(id).isOpaqueCube() && id != 79 && id != 174;
                  if (solid && this.chance(percent)) {
                     this.s(x, y + 1, z, b(78, this.r.nextInt(5) == 0 ? 1 : 0));
                  }
                  break;
               }
            }
         }
      }
   }

   void cypress(int x, int y, int z, int h) {
      this.f(x, y - 1, z, x, y + h - 2, z, SPRUCELOG);
      this.blob(x, y + h * 0.52, z, 1.45, h * 0.5, 1.45, SPRUCELEAF);
      this.put(x, y + h, z, SPRUCELEAF);
   }

   void willow(int x, int y, int z, int h) {
      this.oak(x, y, z, h, OAKLOG, OAKLEAF);
      for (int i = 0; i < 90; i++) {
         int a = x + this.r.nextInt(13) - 6, c = z + this.r.nextInt(13) - 6;
         for (int k = y + h + 3; k > y + 2; k--) {
            if (this.g(a, k, c) >> 4 == 18 && this.air(a, k - 1, c)) {
               for (int n = 1 + this.r.nextInt(3); n > 0 && this.air(a, k - n, c) && k - n > y + 1; n--) {
                  this.f(a, k - n, c, a, k - 1, c, OAKLEAF);
                  break;
               }
               break;
            }
         }
      }
   }

   void sakura(int x, int y, int z, int h) {
      this.oak(x, y, z, h, b(17, 1), this.mix(wool(6), 6, glass(6), 3, wool(0), 1));
   }

   void palm(int x, int y, int z, int h, int dir) {
      int tx = x, tz = z;
      for (int i = -1; i <= h; i++) {
         tx = x + (int)Math.round(DX[dir] * 2.6 * Math.pow(Math.max(0, i) / (double)h, 2));
         tz = z + (int)Math.round(DZ[dir] * 2.6 * Math.pow(Math.max(0, i) / (double)h, 2));
         this.s(tx, y + i, tz, JUNGLELOG);
      }
      for (int k = 0; k < 8; k++) {
         double a = k * Math.PI / 4;
         for (int i = 1; i <= 4; i++) {
            int px = tx + (int)Math.round(Math.cos(a) * i), pz = tz + (int)Math.round(Math.sin(a) * i);
            this.put(px, y + h + (i == 1 ? 1 : i == 4 ? -1 : i == 3 ? 0 : 1), pz, JUNGLELEAF);
            if (i == 3) {
               this.put(px, y + h + 1, pz, k % 2 == 0 ? JUNGLELEAF : 0);
            }
         }
      }
      this.s(tx, y + h + 1, tz, JUNGLELEAF);
   }

   void bush(int x, int y, int z, int leaf) {
      this.blob(x, y, z, 1.3 + this.r.nextDouble() * 0.6, 1.2, 1.3 + this.r.nextDouble() * 0.6, leaf);
   }

   void rock(int x, int y, int z, double size, int block) {
      this.ball(x, y, z, size * (0.8 + this.r.nextDouble() * 0.5), size * 0.8, size * (0.8 + this.r.nextDouble() * 0.5), 0, y - 1, block);
   }

   /** Pond with a gravel bed, one block below the lawn. */
   void pond(double cx, double cz, double rx, double rz, int edge, boolean lilies) {
      for (int x = (int)(cx - rx - 2); x <= cx + rx + 2; x++) {
         for (int z = (int)(cz - rz - 2); z <= cz + rz + 2; z++) {
            double d = Math.hypot((x - cx) / rx, (z - cz) / rz) * (0.9 + 0.25 * this.noise(x * 0.35, z * 0.35));
            if (d <= 1.22 && d > 1 && this.air(x, 1, z) && !this.air(x, 0, z)) {
               this.s(x, 0, z, edge);
               this.s(x, -1, z, DIRT);
            } else if (d <= 1 && this.air(x, 1, z)) {
               this.s(x, 0, z, WATER);
               this.s(x, -1, z, d < 0.65 ? WATER : SAND);
               if (d < 0.65) {
                  this.s(x, -2, z, CLAY);
               }
               if (lilies && this.chance(9)) {
                  this.s(x, 1, z, b(111));
               }
            }
         }
      }
   }

   /** Rectangular pool with a rim at y = 0; water is depth blocks deep. */
   void pool(int x0, int z0, int x1, int z1, int depth, int wall) {
      this.f(x0 - 1, -depth - 1, z0 - 1, x1 + 1, 0, z1 + 1, wall);
      this.f(x0, -depth, z0, x1, 0, z1, WATER);
   }

   /** Fence along a rectangle that follows free ground only. */
   void fence(int x0, int z0, int x1, int z1, int y, int block) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if ((x == x0 || x == x1 || z == z0 || z == z1) && !this.air(x, y - 1, z)) {
               this.put(x, y, z, block);
            }
         }
      }
   }

   // ---- interior ----------------------------------------------------------------------------------------------------

   /**
    * Furnishes a room (inner free rectangle, y is the first free layer) with units along the walls. Doors, stairs and
    * narrow passages are kept clear. Kinds: living, bed, kitchen, library, work, tavern, shop, store, study, lab.
    */
   void room(int x0, int z0, int x1, int z1, int y, String kind, int accent) {
      String wall, mid;
      switch (kind) {
         case "bed": wall = "BKPCKSP"; mid = "r"; break;
         case "kitchen": wall = "FWUHQUWCP"; mid = "t"; break;
         case "library": wall = "KKKPKKKS"; mid = "ts"; break;
         case "work": wall = "WAUHQCUF"; mid = "a"; break;
         case "tavern": wall = "RUPRQKR"; mid = "tttt"; break;
         case "shop": wall = "QKQUHCQ"; mid = "c"; break;
         case "store": wall = "HRHCHRHH"; mid = "h"; break;
         case "study": wall = "KDKPKSC"; mid = "r"; break;
         case "lab": wall = "UNWUNKUC"; mid = "n"; break;
         default: wall = "LKPLCKSP"; mid = "rt";
      }
      int next = this.r.nextInt(wall.length()), run = 0;
      for (int d : new int[]{N, E, S, W}) {
         int len = d == N || d == S ? x1 - x0 + 1 : z1 - z0 + 1;
         for (int i = 0; i < len; i++) {
            int x = d == N ? x0 + i : d == S ? x1 - i : d == E ? x1 : x0;
            int z = d == N ? z0 : d == S ? z1 : d == E ? z0 + i : z1 - i;
            int bx = x + DX[d], bz = z + DZ[d];
            if (!this.air(x, y, z) || !this.solid(x, y - 1, z) || !this.solid(bx, y, bz) || !this.clear(x, y, z)) {
               continue;
            }
            run++;
            char u = wall.charAt(next % wall.length());
            if (this.r.nextInt(10) < 2) {
               continue;
            }
            next++;
            boolean high = this.solid(bx, y + 1, bz) && this.air(x, y + 1, z);
            this.at(x, y, z, OPP[d], () -> this.unit(u, high, accent));
         }
      }
      int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2, wide = x1 - x0, deep = z1 - z0;
      if (wide < 4 || deep < 4) {
         return;
      }
      if (mid.indexOf('r') >= 0 || accent >= 0 && !kind.equals("store") && !kind.equals("work")) {
         for (int x = x0 + 2; x <= x1 - 2; x++) {
            for (int z = z0 + 2; z <= z1 - 2; z++) {
               if (this.air(x, y, z) && this.solid(x, y - 1, z) && Math.abs(x - mx) < 4 && Math.abs(z - mz) < 4) {
                  boolean rim = x == Math.max(x0 + 2, mx - 3) || x == Math.min(x1 - 2, mx + 3) || z == Math.max(z0 + 2, mz - 3) || z == Math.min(z1 - 2, mz + 3);
                  this.s(x, y, z, carpet(rim ? Math.max(0, accent) : accent == 0 ? 8 : 0));
               }
            }
         }
      }
      int step = mid.length() > 1 ? 5 : 99;
      for (int x = mid.length() > 1 ? x0 + 3 : mx; x <= x1 - 2; x += step) {
         for (int z = mid.length() > 1 ? z0 + 3 : mz; z <= z1 - 2; z += step) {
            int px = x, pz = z;
            char t = mid.charAt(mid.length() - 1);
            if (!this.open(x - 1, y, z - 1) || !this.open(x + 1, y, z + 1) || !this.open(x, y, z)) {
               continue;
            }
            if (t == 't' || t == 's') {
               this.s(px, y, pz, FENCE);
               this.s(px, y + 1, pz, b(171, 12));
               int q = this.r.nextInt(2);
               this.s(px + DX[q * 2], y, pz + DZ[q * 2], b(53, q * 2));
               this.s(px - DX[q * 2], y, pz - DZ[q * 2], b(53, q * 2 + 1));
            } else if (t == 'a') {
               this.s(px, y, pz, b(145));
            } else if (t == 'h') {
               this.f(px, y, pz, px + 1, y, pz + 1, b(170));
               this.s(px, y + 1, pz, b(170, 4));
            } else if (t == 'n') {
               this.f(px - 1, y, pz, px + 1, y, pz, QUARTZ);
               this.s(px, y + 1, pz, b(117));
            } else if (t == 'c') {
               for (int k = -2; k <= 2; k++) {
                  this.s(px + k, y, pz, su(SPRUCE, N));
               }
               this.s(px + 1, y + 1, pz, b(140, 1));
            }
         }
      }
   }

   private boolean open(int x, int y, int z) {
      int id = this.g(x, y, z) >> 4;
      return (id == 0 || id == 171) && this.air(x, y + 1, z) && this.solid(x, y - 1, z);
   }

   private boolean clear(int x, int y, int z) {
      for (int a = -1; a <= 1; a++) {
         for (int c = -1; c <= 1; c++) {
            for (int h = -1; h <= 1; h++) {
               int id = this.g(x + a, y + h, z + c) >> 4;
               if (id == 64 || id == 71 || id == 65 || id == 107 || h == 0 && stairs(id) && (this.g(x + a, y, z + c) & 4) == 0) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   boolean solid(int x, int y, int z) {
      int g = this.g(x, y, z);
      return g != 0 && Block.getBlockById(g >> 4).isOpaqueCube();
   }

   /** Furniture unit at the origin; the wall is behind (-z). */
   private void unit(char u, boolean high, int accent) {
      switch (u) {
         case 'B':
            if (this.air(0, 0, 1) && this.solid(0, -1, 1)) {
               this.s(0, 0, 0, b(26, 10));
               this.s(0, 0, 1, b(26, 2));
            }
            break;
         case 'K': this.f(0, 0, 0, 0, high ? 1 : 0, 0, BOOKS); break;
         case 'P': this.s(0, 0, 0, SPRUCE.full); this.s(0, 1, 0, b(140, this.any(1, 2, 3, 8, 11))); break;
         case 'C': this.s(0, 0, 0, b(54, 3)); break;
         case 'S': this.s(0, 0, 0, b(53, 3)); break;
         case 'L': this.s(0, 0, 0, b(any(134, 164), 3)); break;
         case 'F': this.s(0, 0, 0, b(61, 3)); if (high) this.s(0, 1, 0, any(b(44, 5), b(61, 3))); break;
         case 'W': this.s(0, 0, 0, CAULDRON); break;
         case 'U': this.s(0, 0, 0, su(SPRUCE, N)); if (this.chance(40)) this.s(0, 1, 0, b(140, any(0, 1, 2))); break;
         case 'H': this.s(0, 0, 0, b(170, any(0, 4))); if (high && this.chance(50)) this.s(0, 1, 0, b(170)); break;
         case 'R': this.s(0, 0, 0, b(17, 9)); if (high) this.s(0, 1, 0, b(17, 9)); break;
         case 'Q': this.s(0, 0, 0, b(54, 3)); if (high) this.s(0, 2, 0, top(SPRUCE)); break;
         case 'A': this.s(0, 0, 0, CRAFT); break;
         case 'D': this.s(0, 0, 0, su(DARK, N)); this.s(0, 1, 0, b(171, Math.max(0, accent))); break;
         case 'N': this.s(0, 0, 0, QUARTZ); this.s(0, 1, 0, any(b(117), glass(5), glass(3))); break;
         default:
      }
   }

   // ---- output ------------------------------------------------------------------------------------------------------

   private int raw(int i) {
      return i < 0 || i >= this.v.length ? 0 : this.v[i];
   }

   private boolean opaque(int i) {
      int id = this.raw(i) >> 4;
      return id != 0 && Block.getBlockById(id).isOpaqueCube();
   }

   /** Turns torches, ladders and vines to a real support and removes the ones without any. */
   private void settle() {
      int up = CX * CZ;
      int[] side = {-1, 1, -CX, CX};
      // Water at or under the ground must not run out over the edge.
      List<Integer> rim = new ArrayList<>();
      for (int i = up; i < (OY + 1) * up; i++) {
         if (this.v[i] >> 4 == 9 && (this.v[i - up] == 0 || this.v[i - 1] == 0 || this.v[i + 1] == 0 || this.v[i - CX] == 0 || this.v[i + CX] == 0)) {
            rim.add(i);
         }
      }
      for (int i : rim) {
         this.v[i] = (char)SANDSTONE;
      }
      for (int i = up; i < this.v.length - up; i++) {
         int id = this.v[i] >> 4, m = this.v[i] & 15;
         if (id == 0) {
            continue;
         }
         boolean floor = this.opaque(i - up);
         int below = this.raw(i - up) >> 4;
         switch (id) {
            case 50:
               int hold = 0;
               for (int d = 0; d < 4; d++) {
                  if (this.opaque(i + side[d]) && (hold == 0 || m == d + 1)) {
                     hold = d + 1;
                  }
               }
               boolean stand = floor || below == 85 || below == 113 || below == 139;
               this.v[i] = (char)(hold != 0 && (m >= 1 && m <= 4 || !stand) ? b(50, hold) : stand ? b(50, 5) : 0);
               break;
            case 65:
               int back = 0;
               int[] meta = {5, 4, 3, 2};
               for (int d = 0; d < 4; d++) {
                  if (this.opaque(i + side[d]) && (back == 0 || m == meta[d])) {
                     back = meta[d];
                  }
               }
               this.v[i] = (char)(back == 0 ? 0 : b(65, back));
               break;
            case 2:
               if (this.opaque(i + up)) {
                  this.v[i] = (char)DIRT;
               }
               break;
            case 6: case 31: case 37: case 38:
               if (below != 2 && below != 3) {
                  this.v[i] = 0;
               }
               break;
            case 175:
               boolean upper = m >= 8;
               if (upper ? below != 175 : below != 2 && below != 3 || this.raw(i + up) >> 4 != 175) {
                  this.v[i] = 0;
                  if (!upper && this.raw(i + up) >> 4 == 175) {
                     this.v[i + up] = 0;
                  }
               }
               break;
            case 78: case 70: case 72:
               if (!floor && below != 18 && below != 161) {
                  this.v[i] = 0;
               }
               break;
            case 111:
               if (below != 9) {
                  this.v[i] = 0;
               }
               break;
            case 171:
               if (below == 0) {
                  this.v[i] = 0;
               }
               break;
            case 12: case 13:
               if (below == 0) {
                  this.v[i] = (char)(id == 12 ? SANDSTONE : COBBLE);
               }
               break;
            default:
         }
      }
      int[] bit = {2, 8, 4, 1};
      for (int y = CY - 2; y > 0; y--) {
         for (int k = CX; k < up - CX; k++) {
            int i = y * up + k;
            if (this.v[i] >> 4 == 106) {
               int m = 0;
               for (int d = 0; d < 4; d++) {
                  if (this.opaque(i + side[d]) || this.raw(i + side[d]) >> 4 == 18) {
                     m |= bit[d];
                  }
               }
               if (this.raw(i + up) >> 4 == 106) {
                  m |= this.raw(i + up) & 15;
               }
               this.v[i] = (char)(m == 0 ? 0 : b(106, m));
            }
         }
      }
   }

   /** True when at least one horizontal ray reaches the open. */
   private boolean outside(int x, int y, int z) {
      for (int d = 0; d < 4; d++) {
         int i = 1;
         while (i < 14 && this.air(x + DX[d] * i, y, z + DZ[d] * i)) {
            i++;
         }
         if (i == 14) {
            return true;
         }
      }
      return false;
   }

   /** Vines hanging on the outside of whatever is in the box. */
   void ivy(int x0, int y0, int z0, int x1, int y1, int z1, int percent) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (this.r.nextInt(100) < percent * 2 * this.noise(x * 0.4 + 3, z * 0.4)) {
               boolean on = false;
               int len = 2 + this.r.nextInt(Math.max(1, y1 - y0));
               for (int y = y1; y >= y0 && len > 0; y--) {
                  if (this.air(x, y, z) && this.outside(x, y, z) && (on || this.solid(x + 1, y, z) || this.solid(x - 1, y, z) || this.solid(x, y, z + 1) || this.solid(x, y, z - 1))) {
                     this.s(x, y, z, VINE);
                     on = true;
                     len--;
                  } else if (on) {
                     break;
                  }
               }
            }
         }
      }
   }

   StudioDocument finish(String name) {
      this.settle();
      int x0 = CX, y0 = CY, z0 = CZ, x1 = -1, y1 = -1, z1 = -1;
      for (int i = 0; i < this.v.length; i++) {
         if (this.v[i] != 0) {
            int x = i % CX, y = i / (CX * CZ), z = i / CX % CZ;
            x0 = Math.min(x0, x);
            x1 = Math.max(x1, x);
            y0 = Math.min(y0, y);
            y1 = Math.max(y1, y);
            z0 = Math.min(z0, z);
            z1 = Math.max(z1, z);
         }
      }
      StudioDocument doc = new StudioDocument(name, x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1);
      Map<Integer, BlockEntry> used = new HashMap<>();
      for (int y = y0; y <= y1; y++) {
         for (int z = z0; z <= z1; z++) {
            for (int x = x0; x <= x1; x++) {
               int value = this.v[(y * CZ + z) * CX + x];
               if (value != 0) {
                  doc.setBlockRaw(x - x0, y - y0, z - z0, used.computeIfAbsent(value, k -> new BlockEntry(Block.getBlockById(k >> 4), k & 15)));
               }
            }
         }
      }
      return doc;
   }

   static int[] ints(int... values) {
      return Arrays.copyOf(values, values.length);
   }
}
