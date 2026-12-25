package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

/** A roof over the top of a building of any outline. */
public final class Roofs {
   public static final String[] SHAPES = {"Двосхилий", "Чотирисхилий", "Мансардний", "Шатро", "Плаский з бортом"};
   public static final String[] PITCH = {"Пологий", "Звичайний", "Крутий"};
   public static final String[] RIDGE = {"Гребінь: сам", "Гребінь: X", "Гребінь: Z"};
   private static final int LIMIT = 40000;
   public int shape, pitch = 1, eaves = 1, ridge;
   public boolean chimney = true, dormers = true;
   public final Mix mix = new Mix("planks:5");
   /** Barge boards, gable frame and the parapet. */
   public BlockEntry trim = Materials.of("planks:1");

   private Plan p;
   private boolean[][] in;
   private int x0, z0, w, l, base;
   private int[][] dist;
   private boolean alongX;

   public Plan build(StudioDocument doc, int[] at) {
      return build(doc, at, null);
   }

   /** @param to the opposite corner of a rectangle to cover, or null to follow the building under {@code at} */
   public Plan build(StudioDocument doc, int[] at, int[] to) {
      p = new Plan(doc);
      if (!outline(at, to)) return p;
      int count = 0, spanX = 0, spanZ = 0;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) if (in[x][z]) count++;
      spanX = w - 2 * pad();
      spanZ = l - 2 * pad();
      if (count < 6 || Math.min(spanX, spanZ) < 2) {
         p.note = "Замала площа для даху.";
         return p;
      }
      alongX = ridge == 1 || ridge == 0 && spanX >= spanZ;
      if (shape == 4) {
         flat();
         return p;
      }
      boolean[][] wide = in;
      for (int i = 0; i < eaves; i++) wide = grow(wide);
      dist = distances(wide);
      int peak = 0, px = 0, pz = 0;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) if (dist[x][z] > 0) {
         tile(x, z);
         if (dist[x][z] > peak) {
            peak = dist[x][z];
            px = x;
            pz = z;
         }
      }
      if (shape == 0 || shape == 2) gables();
      if (dormers && shape <= 2 && pitch > 0) dormers();
      if (shape == 3) {
         int y = cell(top(peak)) + 1;
         if (p.planned(x0 + px, y, z0 + pz)) y++;
         p.set(x0 + px, y, z0 + pz, Materials.of("fence"));
         p.set(x0 + px, y + 1, z0 + pz, Materials.of("fence"));
      } else if (chimney) chimney(peak);
      return p;
   }

   private int pad() {
      return eaves + 1;
   }

   /** Finds the top of the building under the cursor (or the selection) and fills its outline. */
   private boolean outline(int[] at, int[] to) {
      StudioDocument doc = p.doc;
      Map<Long, int[]> found = new HashMap<>();
      if (to != null) {
         base = Math.max(at[1], to[1]);
         for (int x = Math.min(at[0], to[0]); x <= Math.max(at[0], to[0]) && found.size() <= LIMIT; x++)
            for (int z = Math.min(at[2], to[2]); z <= Math.max(at[2], to[2]); z++) found.put(Plan.key(x, 0, z), new int[]{x, z});
      } else if (doc.hasSelection) {
         base = -1;
         for (int x = doc.selMinX; x <= doc.selMaxX; x++) for (int z = doc.selMinZ; z <= doc.selMaxZ; z++) base = Math.max(base, p.ground(x, doc.selMaxY, z));
         for (int x = doc.selMinX; x <= doc.selMaxX; x++) for (int z = doc.selMinZ; z <= doc.selMaxZ; z++) if (base >= 0 && !Materials.soft(doc.getBlock(x, base, z))) found.put(Plan.key(x, 0, z), new int[]{x, z});
      } else {
         if (at == null) return false;
         base = p.ground(at[0], doc.getHeight(), at[2]);
         if (base < 0) {
            p.note = "Наведи на верх будівлі або виділи її.";
            return false;
         }
         ArrayDeque<int[]> queue = new ArrayDeque<>();
         queue.add(new int[]{at[0], at[2]});
         found.put(Plan.key(at[0], 0, at[2]), queue.peek());
         while (!queue.isEmpty()) {
            int[] c = queue.remove();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
               int x = c[0] + dx, z = c[1] + dz;
               if (found.containsKey(Plan.key(x, 0, z)) || Materials.soft(doc.getBlock(x, base, z)) || !Materials.soft(doc.getBlock(x, base + 1, z))) continue;
               int[] n = {x, z};
               found.put(Plan.key(x, 0, z), n);
               queue.add(n);
               if (found.size() > LIMIT) {
                  p.note = "Площа завелика. Виділи будівлю.";
                  return false;
               }
            }
         }
      }
      if (found.isEmpty()) return false;
      int x1 = Integer.MIN_VALUE, z1 = x1;
      x0 = z0 = Integer.MAX_VALUE;
      for (int[] c : found.values()) {
         x0 = Math.min(x0, c[0]);
         z0 = Math.min(z0, c[1]);
         x1 = Math.max(x1, c[0]);
         z1 = Math.max(z1, c[1]);
      }
      x0 -= pad();
      z0 -= pad();
      w = x1 - x0 + 1 + pad();
      l = z1 - z0 + 1 + pad();
      if ((long)w * l > 4L * LIMIT) {
         p.note = "Площа завелика. Виділи будівлю.";
         return false;
      }
      // everything the outside cannot reach is under the roof, so walls without a ceiling work too
      boolean[][] outside = new boolean[w][l];
      ArrayDeque<int[]> queue = new ArrayDeque<>();
      queue.add(new int[]{0, 0});
      outside[0][0] = true;
      while (!queue.isEmpty()) {
         int[] c = queue.remove();
         for (int d = 0; d < 4; d++) {
            int x = c[0] + Turn.DX[d], z = c[1] + Turn.DZ[d];
            if (x < 0 || z < 0 || x >= w || z >= l || outside[x][z] || found.containsKey(Plan.key(x + x0, 0, z + z0))) continue;
            outside[x][z] = true;
            queue.add(new int[]{x, z});
         }
      }
      in = new boolean[w][l];
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) in[x][z] = !outside[x][z];
      return true;
   }

   private boolean[][] grow(boolean[][] a) {
      boolean[][] out = new boolean[w][l];
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) out[x][z] |= get(a, x + dx, z + dz);
      return out;
   }

   private boolean get(boolean[][] a, int x, int z) {
      return x >= 0 && z >= 0 && x < w && z < l && a[x][z];
   }

   private int dist(int x, int z) {
      return x >= 0 && z >= 0 && x < w && z < l ? dist[x][z] : 0;
   }

   /** Steps from the eaves: to the two long sides for a gable roof, to the nearest edge otherwise. */
   private int[][] distances(boolean[][] a) {
      int[][] out = new int[w][l];
      boolean gable = shape == 0 || shape == 2;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) if (a[x][z]) {
         int d = 1;
         if (gable) {
            while (get(a, alongX ? x : x - d, alongX ? z - d : z) && get(a, alongX ? x : x + d, alongX ? z + d : z)) d++;
         } else {
            boolean free = true;
            while (free) {
               for (int i = -d; i <= d && free; i++) free = get(a, x + i, z - d) && get(a, x + i, z + d) && get(a, x - d, z + i) && get(a, x + d, z + i);
               if (free) d++;
            }
         }
         out[x][z] = d;
      }
      return out;
   }

   /** Top of the roof in half blocks above the top of the walls, for a distance from the eaves. */
   private int top(int d) {
      int k = d - eaves;
      if (shape == 2) return k <= 3 ? k * 4 : 12 + (k - 3);
      int rise = shape == 3 ? 2 + pitch * 2 : pitch == 0 ? 1 : pitch * 2;
      return k * rise + (pitch == 0 && shape != 3 ? 1 : 0);
   }

   /** The block whose top is at this height. */
   private int cell(int top) {
      return base + 1 + Math.floorDiv(top - 1, 2);
   }

   private void tile(int x, int z) {
      int d = dist[x][z], top = top(d), below = d == 1 ? top - (top(2) - top(1)) : top(d - 1);
      int up = -1, lower = 0;
      boolean gable = shape == 0 || shape == 2;
      for (int i = 0; i < 4; i++) {
         if (gable && (i & 1) == (alongX ? 1 : 0)) continue;
         int n = dist(x + Turn.DX[i], z + Turn.DZ[i]);
         if (n < d) {
            lower++;
            if (dist(x + Turn.DX[i + 2 & 3], z + Turn.DZ[i + 2 & 3]) >= d) up = i + 2 & 3;
         }
      }
      boolean end = gable && !(get(alongX ? x - 1 : x, alongX ? z : z - 1) && get(alongX ? x + 1 : x, alongX ? z : z + 1));
      int wx = x + x0, wz = z + z0;
      BlockEntry block = end && eaves > 0 ? trim : mix.at(wx, 0, wz, d / (double)Math.max(2, Math.min(w, l) / 2));
      int y = cell(top);
      if (up < 0 && lower >= 2 && top - below >= 2) {
         // the very ridge
         p.set(wx, y, wz, block);
         p.set(wx, y + 1, wz, Materials.slab(block, false));
         fill(wx, y - 1, wz, below, block);
         return;
      }
      if (lower == 0) {
         p.set(wx, y, wz, block);
         return;
      }
      if (top - below < 2) p.set(wx, y, wz, (top & 1) == 0 ? block : Materials.slab(block, false));
      else p.set(wx, y, wz, Materials.stairs(block, up < 0 ? 0 : up, false));
      fill(wx, y - 1, wz, below, block);
   }

   private boolean get(int x, int z) {
      return dist(x, z) > 0;
   }

   /** Closes a steep slope between this row and the one below. */
   private void fill(int x, int y, int z, int below, BlockEntry block) {
      for (int low = cell(below) + 1; y >= low; y--) p.set(x, y, z, block);
   }

   /** Closes the ends under a gable roof with the wall of the building, beams and a window. */
   private void gables() {
      BlockEntry wall = wall();
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) {
         if (!in[x][z] || get(in, alongX ? x - 1 : x, alongX ? z : z - 1) && get(in, alongX ? x + 1 : x, alongX ? z : z + 1)) continue;
         int k = dist[x][z] - eaves, wx = x + x0, wz = z + z0, y = base + 1;
         for (; y <= cell(top(dist[x][z])) && !p.planned(wx, y, wz); y++) {
            int from = y - base;
            boolean middle = dist(alongX ? x : x - 1, alongX ? z - 1 : z) <= dist[x][z] && dist(alongX ? x : x + 1, alongX ? z + 1 : z) <= dist[x][z] && k > 3;
            BlockEntry b = middle && (from == 2 || from == 3) ? Materials.of("glass_pane") : from == 1 ? Materials.log(beam(), alongX ? 8 : 4) : k % 3 == 0 && !middle ? Materials.log(beam(), 0) : wall;
            p.set(wx, y, wz, b);
         }
      }
   }

   private BlockEntry beam() {
      for (int i = 0; i < 4; i++) if (trim.equals(Materials.of("planks:" + i))) return Materials.of("log:" + i);
      return trim.equals(Materials.of("planks:4")) ? Materials.of("log2:0") : trim.equals(Materials.of("planks:5")) ? Materials.of("log2:1") : trim;
   }

   private BlockEntry wall() {
      Map<BlockEntry, Integer> seen = new HashMap<>();
      BlockEntry best = Materials.of("planks");
      int most = 0;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) if (in[x][z]) for (int y = Math.max(0, base - 3); y <= base; y++) {
         if (get(in, x - 1, z) && get(in, x + 1, z) && get(in, x, z - 1) && get(in, x, z + 1)) continue;
         BlockEntry b = p.doc.getBlock(x + x0, y, z + z0);
         if (!Materials.cube(b)) continue;
         int n = seen.containsKey(b) ? seen.get(b) + 1 : 1;
         seen.put(b, n);
         if (n > most) {
            most = n;
            best = b;
         }
      }
      return best;
   }

   /** Small windows with their own little roofs on long slopes. */
   private void dormers() {
      if (shape == 1 && Math.min(w, l) < 13) return;
      int row = eaves + 2, run = alongX ? w : l, across = alongX ? l : w;
      BlockEntry wall = wall(), glass = Materials.of("glass_pane");
      int first = eaves + 5, last = run - eaves - 6;
      if (last < first) return;
      int count = 1 + (last - first) / 6;
      for (int n = 0; n < count; n++) {
         int a = count == 1 ? (first + last) / 2 : first + (last - first) * n / (count - 1);
         for (int hand = 0; hand < 2; hand++) {
            int b = -1;
            for (int i = 0; i < across; i++) {
               int j = hand == 0 ? i : across - 1 - i;
               if ((alongX ? dist(a, j) : dist(j, a)) == row) {
                  b = j;
                  break;
               }
            }
            if (b < 0) continue;
            int in = hand == 0 ? 1 : -1, y = cell(top(row));
            boolean fits = true;
            for (int i = -1; i <= 1; i++) for (int k = 0; k < 3; k++) fits &= (alongX ? dist(a + i, b + in * k) : dist(b + in * k, a + i)) == row + k;
            if (!fits) continue;
            int inward = alongX ? hand == 0 ? 2 : 0 : hand == 0 ? 1 : 3, left = alongX ? 3 : 0;
            for (int i = -1; i <= 1; i++) for (int k = 0; k <= 3; k++) {
               int x = x0 + (alongX ? a + i : b + in * k), z = z0 + (alongX ? b + in * k : a + i);
               int roof = cell(top(row + k));
               for (int up = 0; up < 3; up++) {
                  int yy = y + up;
                  if (up < 2 && (k == 0 || yy >= roof)) p.set(x, yy, z, i == 0 ? k == 0 ? glass : BlockEntry.AIR : wall);
               }
               if (y + 2 >= roof) p.set(x, y + 2, z, i == 0 ? trim : Materials.stairs(k == 0 ? trim : mix.first(), i < 0 ? left + 2 & 3 : left, false));
               if (i == 0 && y + 3 >= roof) p.set(x, y + 3, z, Materials.slab(mix.first(), false));
            }
         }
      }
   }

   private void chimney(int peak) {
      if (peak < eaves + 3) return;
      int want = eaves + Math.max(2, (peak - eaves) * 2 / 3), bx = -1, bz = -1, best = Integer.MAX_VALUE;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) {
         if (dist[x][z] != want || !get(in, x, z)) continue;
         // three quarters along the ridge, on the back slope
         int score = Math.abs(4 * (alongX ? x : z) - 3 * (alongX ? w : l)) - (alongX ? l - z : x);
         if (score < best) {
            best = score;
            bx = x;
            bz = z;
         }
      }
      if (bx < 0) return;
      int to = cell(top(peak)) + 2;
      for (int y = cell(top(want)) - 1; y <= to; y++) p.set(bx + x0, y, bz + z0, Materials.of("brick_block"));
      p.set(bx + x0, to + 1, bz + z0, Materials.of("flower_pot"));
   }

   private void flat() {
      BlockEntry wall = wall();
      boolean[][] rim = eaves > 0 ? grow(in) : in;
      for (int x = 0; x < w; x++) for (int z = 0; z < l; z++) {
         int wx = x + x0, wz = z + z0;
         if (in[x][z]) {
            boolean edge = !(get(in, x - 1, z) && get(in, x + 1, z) && get(in, x, z - 1) && get(in, x, z + 1));
            p.set(wx, base + 1, wz, edge ? wall : mix.at(wx, 0, wz));
            if (edge) {
               p.set(wx, base + 2, wz, wall);
               p.set(wx, base + 3, wz, Materials.slab(trim, false));
            }
         } else if (rim[x][z]) {
            int back = -1;
            for (int d = 0; d < 4; d++) if (get(in, x + Turn.DX[d], z + Turn.DZ[d])) back = d;
            for (int d = 0; back < 0 && d < 4; d++) if (get(rim, x + Turn.DX[d], z + Turn.DZ[d])) back = d;
            p.set(wx, base + 1, wz, Materials.stairs(trim, back < 0 ? 0 : back, true));
         }
      }
   }
}
