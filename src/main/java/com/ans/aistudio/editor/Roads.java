package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Roads through clicked points: paving, slopes, kerbs, bridges over gaps, lamps and trees along the sides. */
public final class Roads {
   public static final String[] TYPES = {"Бруківка", "Асфальт", "Ґрунтова", "Плитка", "Залізниця", "Міст"};
   public static final String[] CURBS = {"Без бордюру", "Бордюр рівний", "Бордюр вищий", "Тротуар"};
   public static final String[] SIDES = {"Обабіч: нічого", "Ліхтарі", "Дерева", "Ліхтарі й дерева", "Ліхтарі й лавки", "Паркан", "Живопліт"};
   public static final String[] SLOPES = {"Підйом плитами", "Підйом сходами", "Підйом блоками"};
   private static final String[] MIXES = {
      "cobblestone*4 stonebrick*4 stone*2 mossy_cobblestone*1 gravel*1", "wool:7", "dirt:1*4 gravel*3 dirt*2 grass*1",
      "stonebrick*6 double_stone_slab*3 stonebrick:2*1", "gravel*6 cobblestone*1", "stonebrick*7 stonebrick:2*1 cobblestone*2"
   };
   private static final String[] CURB_BLOCKS = {"stonebrick", "double_stone_slab", "cobblestone", "quartz_block", "gravel", "stonebrick"};
   private static final int CLEAR = 4;
   public int type, width = 5, step = 8, curb = 1, side = 3, slope;
   public boolean smooth = true;
   public final Mix mix = new Mix(MIXES[0]);

   public void type(int next) {
      type = next;
      mix.set(MIXES[next]);
      curb = new int[]{1, 3, 0, 2, 0, 2}[next];
      side = new int[]{3, 1, 2, 4, 0, 1}[next];
      if (next == 1) width = Math.max(width, 7);
   }

   private Plan p;
   private BlockEntry rim;
   private double half, full;
   private Map<Long, Path.Column> cells;

   public Plan build(StudioDocument doc, List<int[]> points) {
      p = new Plan(doc);
      if (points.isEmpty()) return p;
      Path path = new Path(points, smooth, width % 2 == 0 ? 0 : 0.5);
      rim = Materials.of(CURB_BLOCKS[type]);
      half = width / 2.0;
      full = half + new int[]{0, 1, 1, 3}[curb];
      double hump = type == 5 ? Math.min(3, path.length / 10) : 0;
      for (Path.Sample q : path.samples) q.y += hump * Math.sin(Math.PI * q.s / Math.max(1, path.length));
      cells = path.columns(full + 2);
      double steep = 0;
      for (int i = 1; i < points.size(); i++) {
         int[] a = points.get(i - 1), b = points.get(i);
         steep = Math.max(steep, Math.abs(a[1] - b[1]) / Math.max(1, Math.hypot(a[0] - b[0], a[2] - b[2])));
      }
      if (steep > 1) p.note = "Надто крутий підйом: зроби відрізок довшим.";
      for (Path.Column c : cells.values()) if (c.d < full) base(c);
      for (Path.Column c : cells.values()) if (c.d < full) pave(c);
      if (type == 4) for (int track : width >= 7 ? new int[]{-2, 2} : new int[]{0}) rails(path, track);
      sides(path);
      return p;
   }

   /** Height of the surface in half blocks, or in whole ones when the slope has no slabs. */
   private int level(Path.Column c) {
      return slope == 0 && type != 4 ? (int)Math.round(c.y * 2) : 2 * (int)Math.floor(c.y + 0.5);
   }

   private boolean bridge(int depth) {
      return type == 5 ? depth > 1 : depth > 3;
   }

   private int depth(Path.Column c) {
      int top = Math.floorDiv(level(c), 2);
      return top - 1 - p.ground(c.x, top - 1, c.z);
   }

   /** Cuts through hills, fills hollows and carries the road over gaps. */
   private void base(Path.Column c) {
      int top = Math.floorDiv(level(c), 2);
      for (int y = top + 1; y <= top + CLEAR + 1; y++) if (!p.doc.getBlock(c.x, y, c.z).isAir() && Materials.terrain(p.doc.getBlock(c.x, y, c.z))) p.set(c.x, y, c.z, BlockEntry.AIR);
      int depth = depth(c);
      if (!bridge(depth)) {
         for (int y = top - 1; y > top - 1 - depth; y--) p.set(c.x, y, c.z, type == 2 ? Materials.of("dirt") : type == 4 ? Materials.of("gravel") : Materials.of("cobblestone"));
         return;
      }
      BlockEntry body = type == 1 ? Materials.of("double_stone_slab") : Materials.of("stonebrick");
      int span = Math.max(8, step + 2);
      double toPier = Math.abs(c.s - span * Math.rint(c.s / span)), t = Math.min(1, toPier / (span / 2.0));
      boolean pier = toPier <= 1.2 && c.s > span * 0.4 && c.d < half + 0.6;
      double drop = Math.min(4, span * 0.4) * (1 - Math.sqrt(1 - (1 - t) * (1 - t)));
      int low = pier ? top - depth : top - 1 - (int)Math.round(drop);
      if (c.d >= half + 0.6 && curb == 3) low = top - 1;
      for (int y = top - 1; y >= Math.max(low, top - depth); y--) {
         double wear = Mix.hash(c.x, y, c.z, 11);
         p.set(c.x, y, c.z, type != 1 && wear < 0.12 ? Materials.of(wear < 0.05 ? "stonebrick:1" : "stonebrick:2") : body);
      }
   }

   private void pave(Path.Column c) {
      int level = level(c), y = Math.floorDiv(level, 2);
      boolean upper = (level & 1) != 0;
      double edge = type == 2 ? half - 0.3 + (Mix.hash(c.x, 1, c.z, 9) - 0.6) * 1.6 : half;
      if (type == 2 && c.d >= edge) {
         if (c.d < half && Materials.soft(p.at(c.x, y, c.z))) p.set(c.x, y, c.z, Materials.of("grass"));
         return;
      }
      BlockEntry block;
      if (c.d >= half) {
         block = curb == 3 && c.d >= half + 1 ? Materials.of("stonebrick") : rim;
         p.set(c.x, y, c.z, block);
         if (curb >= 2) p.set(c.x, y + 1, c.z, upper ? block : Materials.slab(block, false));
         else if (upper) p.set(c.x, y + 1, c.z, Materials.slab(rim, false));
      } else {
         block = type == 1 ? asphalt(c) : type == 2 && Math.abs(c.d - half * 0.45) < 0.5 && Mix.hash(c.x, 2, c.z, 4) < 0.6 ? Materials.of("gravel") : mix.at(c.x, y, c.z, c.d / half);
         p.set(c.x, y, c.z, block);
         if (upper) p.set(c.x, y + 1, c.z, Materials.slab(block, false));
         else if (slope == 1) step(c, y, block);
      }
      if (curb < 2 || c.d < half) {
         int depth = depth(c);
         if (bridge(depth) && c.d >= full - 1) p.set(c.x, y + (upper ? 2 : 1), c.z, Materials.post(type == 1 ? Materials.of("nether_brick") : rim));
      } else if (bridge(depth(c)) && c.d >= full - 1) p.set(c.x, y + 1, c.z, rim);
      if (bridge(depth(c)) && c.d >= full - 1 && curb >= 2) p.set(c.x, y + 2, c.z, Materials.post(rim));
   }

   private BlockEntry asphalt(Path.Column c) {
      BlockEntry white = Materials.of("quartz_block");
      boolean dash = Math.floorMod((int)Math.floor(c.s), 6) < 3;
      double side = c.side + (width % 2 == 0 ? 0.01 : 0);
      if (width >= 9 && c.d >= half - 1.5 && c.d < half - 0.5) return white;
      if (width >= 9 && Math.abs(side) < 0.5) return Materials.of("wool:4");
      if (width >= 13 && Math.abs(Math.abs(side) - half / 2) < 0.5 && dash) return white;
      if (width >= 5 && width < 9 && (width % 2 == 0 ? side >= 0 && side < 1 : Math.abs(side) < 0.5) && dash) return white;
      return mix.at(c.x, 0, c.z, c.d / half);
   }

   /** Stairs in front of a cell that is one block higher uphill. */
   private void step(Path.Column c, int y, BlockEntry block) {
      int first = Path.facing(c.at.tx, c.at.tz);
      for (int d : new int[]{first, first + 2 & 3, first + 1 & 3, first + 3 & 3}) {
         Path.Column n = cells.get(Plan.key(c.x + Turn.DX[d], 0, c.z + Turn.DZ[d]));
         if (n != null && n.d < half && Math.floorDiv(level(n), 2) == y + 1) {
            p.set(c.x, y + 1, c.z, Materials.stairs(block, d, false));
            return;
         }
      }
   }

   private void rails(Path path, int track) {
      List<int[]> way = new ArrayList<>();
      for (Path.Sample q : path.samples) {
         int x = (int)Math.floor(q.x - q.tz * track), z = (int)Math.floor(q.z + q.tx * track);
         if (!way.isEmpty()) {
            int[] last = way.get(way.size() - 1);
            if (last[0] == x && last[1] == z) continue;
            if (way.size() > 1 && Math.abs(way.get(way.size() - 2)[0] - x) + Math.abs(way.get(way.size() - 2)[1] - z) < 2) way.remove(way.size() - 1);
            last = way.get(way.size() - 1);
            if (last[0] != x && last[1] != z) way.add(Math.abs(q.tx) > Math.abs(q.tz) ? new int[]{x, last[1], 0} : new int[]{last[0], z, 0});
         }
         way.add(new int[]{x, z, 0});
      }
      int n = way.size(), height = 0;
      for (int i = 0; i < n; i++) {
         int[] w = way.get(i);
         Path.Column c = cells.get(Plan.key(w[0], 0, w[1]));
         int want = c == null ? height : (int)Math.floor(c.y + 0.5);
         // a rail climbs only on a straight piece, one block at a time
         if (i == 0) height = want;
         else if (want != height && i > 1 && i + 1 < n && straight(way, i) && straight(way, i - 1)) height += Integer.signum(want - height);
         w[2] = height;
      }
      for (int i = 0; i < n; i++) {
         int[] w = way.get(i), a = way.get(Math.max(0, i - 1)), b = way.get(Math.min(n - 1, i + 1));
         int in = side(w, a), out = side(w, b);
         if (in < 0) in = out < 0 ? 0 : out + 2 & 3;
         if (out < 0) out = in + 2 & 3;
         boolean sleeper = i % 2 == 0;
         for (int k = -1; k <= 1; k++) {
            int dx = (in & 1) == 1 ? 0 : k, dz = (in & 1) == 1 ? k : 0;
            p.set(w[0] + dx, w[2], w[1] + dz, sleeper ? Materials.of("planks:1") : Materials.of("gravel"));
            if (k != 0 && !p.at(w[0] + dx, w[2] + 1, w[1] + dz).isAir() && Materials.terrain(p.at(w[0] + dx, w[2] + 1, w[1] + dz))) p.set(w[0] + dx, w[2] + 1, w[1] + dz, BlockEntry.AIR);
         }
         int up = b[2] > w[2] ? out : a[2] > w[2] ? in : -1;
         p.set(w[0], w[2] + 1, w[1], new BlockEntry(net.minecraft.init.Blocks.rail, Turn.rail(in, out, up)));
      }
   }

   private static boolean straight(List<int[]> way, int i) {
      return i > 0 && i + 1 < way.size() && side(way.get(i), way.get(i - 1)) == (side(way.get(i), way.get(i + 1)) + 2 & 3);
   }

   private static int side(int[] from, int[] to) {
      for (int d = 0; d < 4; d++) if (from[0] + Turn.DX[d] == to[0] && from[1] + Turn.DZ[d] == to[1]) return d;
      return -1;
   }

   private void sides(Path path) {
      if (side == 0) return;
      Random r = new Random(17);
      if (side >= 5) {
         for (Path.Column c : cells.values()) {
            if (c.d < full + 0.4 || c.d >= full + 1.45) continue;
            int y = verge(c.x, Math.floorDiv(level(c), 2), c.z);
            if (y < 0) continue;
            if (side == 6) {
               p.add(c.x, y, c.z, Materials.of("leaves:4"));
               if (Math.floorMod((int)Math.floor(c.s), step) == 0) p.add(c.x, y + 1, c.z, Materials.of("leaves:4"));
            } else {
               boolean post = Math.floorMod((int)Math.floor(c.s), 4) == 0;
               p.add(c.x, y, c.z, post ? Materials.of(type == 1 ? "nether_brick" : "log:1") : Materials.post(type == 1 ? Materials.of("nether_brick") : Materials.of("planks")));
               if (post) p.add(c.x, y + 1, c.z, type == 1 ? Materials.of("stone_slab:6") : Materials.of("wooden_slab:1"));
            }
         }
         return;
      }
      int count = path.length < 2 ? 0 : Math.max(1, (int)(path.length / step));
      double gap = path.length / Math.max(1, count);
      for (int i = 0; i < count; i++) for (int hand = -1; hand <= 1; hand += 2) {
         Path.Sample q = path.at((i + 0.5) * gap);
         boolean second = side >= 3 && (i + (hand > 0 ? 1 : 0)) % 2 == 1;
         boolean tree = side == 2 || side == 3 && second, bench = side == 4 && second;
         double off = full + (tree ? 1.6 : 0.55) - (curb == 3 && !tree ? 1 : 0);
         int x = (int)Math.floor(q.x - q.tz * hand * off), z = (int)Math.floor(q.z + q.tx * hand * off);
         Path.Column c = cells.get(Plan.key(x, 0, z));
         int inward = Path.facing(q.tz * hand, -q.tx * hand);
         boolean onRoad = c != null && c.d < full - (curb == 3 ? 1.6 : 0.1);
         if (onRoad) continue;
         int level = Math.floorDiv(c == null ? (int)Math.round(q.y * 2) : level(c), 2), y = verge(x, level, z);
         if (y < 0) {
            // no ground here: stand on the edge of the bridge
            if (tree || bench) continue;
            x = (int)Math.floor(q.x - q.tz * hand * (full - 0.5));
            z = (int)Math.floor(q.z + q.tx * hand * (full - 0.5));
            y = level + (curb >= 2 ? 2 : 1);
            p.set(x, y, z, BlockEntry.AIR);
         }
         if (tree) Garden.tree(p, x, y, z, type == 1 ? 1 : r.nextInt(4) == 0 ? 1 : 0, 1, r);
         else if (bench) {
            int along = Path.facing(q.tx, q.tz);
            for (int k = 0; k < 2; k++) p.add(x + k * Turn.DX[along], y, z + k * Turn.DZ[along], Materials.stairs(Materials.of("planks:1"), inward + 2 & 3, false));
         } else lamp(p, x, y, z, type == 1 || type == 3 ? inward : -1);
      }
   }

   /** The first free cell on the ground beside the road, or -1. */
   private int verge(int x, int level, int z) {
      for (int y = level + 3; y >= Math.max(0, level - 3); y--) if (!Materials.soft(p.at(x, y, z))) return Materials.soft(p.at(x, y + 1, z)) ? y + 1 : -1;
      return -1;
   }

   /** An old lantern on a post, or a modern lamp with an arm when a side is given. */
   static void lamp(Plan p, int x, int y, int z, int arm) {
      if (arm < 0) {
         p.set(x, y, z, Materials.of("cobblestone_wall"));
         p.set(x, y + 1, z, Materials.of("fence"));
         p.set(x, y + 2, z, Materials.of("fence"));
         p.set(x, y + 3, z, Materials.of("glowstone"));
         p.set(x, y + 4, z, Materials.of("wooden_slab:1"));
         return;
      }
      p.set(x, y, z, Materials.of("nether_brick"));
      for (int i = 1; i < 5; i++) p.set(x, y + i, z, Materials.of("nether_brick_fence"));
      for (int i = 0; i < 3; i++) p.add(x + i * Turn.DX[arm], y + 5, z + i * Turn.DZ[arm], Materials.of("stone_slab:6"));
      p.add(x + 2 * Turn.DX[arm], y + 4, z + 2 * Turn.DZ[arm], Materials.of("glowstone"));
   }
}
