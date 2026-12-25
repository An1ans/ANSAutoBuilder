package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dresses the outside of a finished building. It reads the facade first (what is wall, window, door, corner, floor)
 * and then only adds blocks into free air in front of it or swaps plain wall blocks. Doorways stay clear.
 */
public final class Decorator {
   public static final String[] PARTS = {"Цоколь", "Кути", "Карниз", "Вікна", "Балки", "Ліхтарі", "Камінь", "Рослини"};
   public static final String[] STYLES = {"Стиль: сам", "Камінь", "Дерево", "Піщаник", "Кварц", "Цегла", "Темний"};
   /** Base, corner, trim (needs stairs and a slab), beam. */
   private static final String[][] SETS = {
      null, {"cobblestone", "stonebrick:3", "stonebrick", "stonebrick"}, {"cobblestone", "log:1", "planks:1", "log:1"},
      {"stonebrick", "sandstone:2", "sandstone:2", "sandstone:1"}, {"double_stone_slab", "quartz_block:2", "quartz_block", "quartz_block:1"},
      {"stonebrick", "stonebrick", "brick_block", "stonebrick"}, {"nether_brick", "obsidian", "nether_brick", "obsidian"}
   };
   private static final int LIMIT = 2_000_000;
   public final boolean[] parts = {true, true, true, true, true, true, true, true};
   public int power = 2, style;
   /** The player's own blocks; null takes the block of the style. */
   public BlockEntry ownBase, ownTrim, ownBeam, ownLight;

   private Plan p;
   private int x0, y0, z0, w, h, l;
   /** 0 outside air, 1 solid, 2 inside or closed off, 3 window, 4 a doorway or another gap in a wall. */
   private byte[] kind;
   private final Set<Long> keep = new HashSet<>();
   private BlockEntry base, corner, trim, beam;
   private Set<BlockEntry> plain;

   /** One block of the facade that looks outside. */
   private static final class Face {
      final int x, y, z, side;

      Face(int x, int y, int z, int side) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.side = side;
      }
   }

   public Plan build(StudioDocument doc) {
      p = new Plan(doc);
      keep.clear();
      if (!read(doc)) return p;
      List<Face> faces = faces();
      if (faces.size() < 12) {
         p.note = "Не бачу стін: виділи будівлю або побудуй стіни вищі за 2 блоки.";
         return p;
      }
      doors();
      materials(faces);
      Map<Long, int[]> runs = runs(faces);
      if (parts[6]) weather(faces);
      if (parts[4]) beams(faces, runs);
      if (parts[1]) corners(faces);
      if (parts[0]) plinth(faces, runs);
      if (parts[3]) windows(faces);
      if (parts[2]) cornice(faces, runs);
      if (parts[5]) lamps(faces, runs);
      if (parts[7]) plants(faces, runs);
      if (p.cells.isEmpty()) p.note = "Тут уже нічого додати.";
      return p;
   }

   private boolean read(StudioDocument doc) {
      int[] lo = {doc.getWidth(), doc.getHeight(), doc.getLength()}, hi = {-1, -1, -1};
      for (int y = doc.hasSelection ? doc.selMinY : 0; y <= (doc.hasSelection ? doc.selMaxY : doc.getHeight() - 1); y++)
         for (int z = doc.hasSelection ? doc.selMinZ : 0; z <= (doc.hasSelection ? doc.selMaxZ : doc.getLength() - 1); z++)
            for (int x = doc.hasSelection ? doc.selMinX : 0; x <= (doc.hasSelection ? doc.selMaxX : doc.getWidth() - 1); x++) if (!doc.getBlock(x, y, z).isAir()) {
               int[] c = {x, y, z};
               for (int i = 0; i < 3; i++) {
                  lo[i] = Math.min(lo[i], c[i]);
                  hi[i] = Math.max(hi[i], c[i]);
               }
            }
      if (hi[0] < 0) {
         p.note = "Тут порожньо.";
         return false;
      }
      x0 = lo[0] - 2;
      y0 = lo[1];
      z0 = lo[2] - 2;
      w = hi[0] - x0 + 3;
      h = hi[1] - y0 + 2;
      l = hi[2] - z0 + 3;
      if ((long)w * h * l > LIMIT) {
         p.note = "Завелика ділянка: виділи одну будівлю.";
         return false;
      }
      kind = new byte[w * h * l];
      ArrayDeque<int[]> queue = new ArrayDeque<>();
      // every level first: the doorway test below looks at the levels above
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         BlockEntry b = doc.getBlock(x + x0, y + y0, z + z0);
         kind[i(x, y, z)] = (byte)(Materials.soft(b) ? 2 : glass(b) ? 3 : 1);
      }
      for (int y = 0; y < h; y++) {
         // gaps up to four wide between two walls, with something above them, are doorways and open windows
         for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) if (kind[i(x, y, z)] == 2 && (gap(x, y, z, 1, 0) || gap(x, y, z, 0, 1)) && covered(x, y, z)) kind[i(x, y, z)] = 4;
         // the outside is what can be reached on this level from the border without going through a gap
         queue.add(new int[]{0, 0});
         kind[i(0, y, 0)] = 0;
         while (!queue.isEmpty()) {
            int[] c = queue.remove();
            for (int d = 0; d < 4; d++) {
               int x = c[0] + Turn.DX[d], z = c[1] + Turn.DZ[d];
               if (x < 0 || z < 0 || x >= w || z >= l || kind[i(x, y, z)] != 2) continue;
               kind[i(x, y, z)] = 0;
               queue.add(new int[]{x, z});
            }
         }
      }
      return true;
   }

   private int i(int x, int y, int z) {
      return (y * l + z) * w + x;
   }

   private int kind(int x, int y, int z) {
      return x < 0 || y < 0 || z < 0 || x >= w || y >= h || z >= l ? 0 : kind[i(x, y, z)];
   }

   private boolean wallAt(int x, int y, int z) {
      int k = kind(x, y, z);
      return k == 1 || k == 3;
   }

   private boolean gap(int x, int y, int z, int dx, int dz) {
      int a = 1, b = 1;
      while (a <= 4 && !wallAt(x - a * dx, y, z - a * dz)) a++;
      while (b <= 4 && !wallAt(x + b * dx, y, z + b * dz)) b++;
      if (a + b > 5) return false;
      // the wall must end here: across the gap it is one or two blocks thick, not a long alley
      int run = 1;
      while (run < 4 && kind(x + run * dz, y, z + run * dx) != 1 && wallAt(x - a * dx + run * dz, y, z - a * dz + run * dx) && wallAt(x + b * dx + run * dz, y, z + b * dz + run * dx)) run++;
      int back = 1;
      while (back < 4 && wallAt(x - a * dx - back * dz, y, z - a * dz - back * dx) && wallAt(x + b * dx - back * dz, y, z + b * dz - back * dx)) back++;
      return run + back < 5;
   }

   private boolean covered(int x, int y, int z) {
      for (int up = 1; up <= 6; up++) if (kind(x, y + up, z) == 1) return true;
      return false;
   }

   private static boolean glass(BlockEntry b) {
      return b.block.getMaterial() == net.minecraft.block.material.Material.glass || b.block instanceof net.minecraft.block.BlockPane;
   }

   private BlockEntry block(int x, int y, int z) {
      return p.doc.getBlock(x + x0, y + y0, z + z0);
   }

   private List<Face> faces() {
      List<Face> out = new ArrayList<>();
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         if (kind(x, y, z) != 1 || !Materials.cube(block(x, y, z)) || Materials.soil(block(x, y, z))) continue;
         for (int d = 0; d < 4; d++) if (kind(x + Turn.DX[d], y, z + Turn.DZ[d]) == 0) out.add(new Face(x, y, z, d));
      }
      // low things such as paving and kerbs are not walls
      Set<Long> seen = new HashSet<>();
      for (Face f : out) seen.add(id(f));
      List<Face> walls = new ArrayList<>();
      for (Face f : out) {
         int up = 1, down = 1;
         while (up < 4 && (seen.contains(id(f.x, f.y + up, f.z, f.side)) || kind(f.x, f.y + up, f.z) == 3)) up++;
         while (down < 4 && (seen.contains(id(f.x, f.y - down, f.z, f.side)) || kind(f.x, f.y - down, f.z) == 3)) down++;
         if (up + down > 3) walls.add(f);
      }
      return walls;
   }

   private static long id(Face f) {
      return id(f.x, f.y, f.z, f.side);
   }

   private static long id(int x, int y, int z, int side) {
      return Plan.key(x * 4 + side, y, z);
   }

   /** Keeps the way in front of every doorway clear. */
   private void doors() {
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         boolean door = kind(x, y, z) == 4 || kind(x, y, z) == 1 && block(x, y, z).block instanceof net.minecraft.block.BlockDoor;
         if (!door) continue;
         for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 0; dy++) for (int out = 1; out <= 3; out++) {
            keep.add(Plan.key(x + dx * out, y + dy, z + dz * out));
            keep.add(Plan.key(x + dx, y + dy, z + dz * out));
            keep.add(Plan.key(x + dx * out, y + dy, z + dz));
         }
      }
   }

   private void materials(List<Face> faces) {
      Map<BlockEntry, Integer> count = new HashMap<>();
      for (Face f : faces) {
         Integer n = count.get(block(f.x, f.y, f.z));
         count.put(block(f.x, f.y, f.z), n == null ? 1 : n + 1);
      }
      BlockEntry main = null;
      plain = new HashSet<>();
      for (Map.Entry<BlockEntry, Integer> e : count.entrySet()) {
         if (e.getValue() * 9 > faces.size()) plain.add(e.getKey());
         if (main == null || e.getValue() > count.get(main)) main = e.getKey();
      }
      int pick = style;
      if (pick == 0) {
         String name = main.registryName;
         net.minecraft.block.material.Material m = main.block.getMaterial();
         pick = name.contains("sandstone") ? 3 : name.contains("quartz") || m == net.minecraft.block.material.Material.iron ? 4 : name.equals("minecraft:brick_block") ? 5
            : name.contains("nether") || name.contains("obsidian") || name.endsWith("clay:15") ? 6
            // stone houses get timber, wooden and painted ones get a stone footing
            : name.contains("stonebrick") || name.contains("cobble") || name.endsWith(":stone") ? 2 : m == net.minecraft.block.material.Material.wood || name.contains("clay") || m == net.minecraft.block.material.Material.cloth ? 2 : 1;
      }
      base = Materials.of(SETS[pick][0]);
      corner = Materials.of(SETS[pick][1]);
      trim = Materials.of(SETS[pick][2]);
      beam = Materials.of(SETS[pick][3]);
      if (ownBase != null) base = ownBase;
      if (ownTrim != null) trim = corner = ownTrim;
      if (ownBeam != null) beam = ownBeam;
      if (main.equals(base)) base = Materials.of(main.equals(Materials.of("stonebrick")) ? "cobblestone" : "stonebrick");
      if (main.equals(corner)) corner = Materials.of("stonebrick:3");
   }

   /** Bottom and top of the wall in every column of the facade. */
   private Map<Long, int[]> runs(List<Face> faces) {
      Map<Long, int[]> out = new HashMap<>();
      for (Face f : faces) {
         long key = id(f.x, 0, f.z, f.side);
         int[] r = out.get(key);
         if (r == null) out.put(key, new int[]{f.y, f.y});
         else {
            r[0] = Math.min(r[0], f.y);
            r[1] = Math.max(r[1], f.y);
         }
      }
      return out;
   }

   private void swap(Face f, BlockEntry block) {
      if (plain.contains(block(f.x, f.y, f.z))) p.set(f.x + x0, f.y + y0, f.z + z0, block);
   }

   /** Adds a block in front of the facade, unless something is there or it is a way in. */
   private boolean front(Face f, int up, BlockEntry block) {
      int x = f.x + Turn.DX[f.side], y = f.y + up, z = f.z + Turn.DZ[f.side];
      return free(x, y, z) && put(x, y, z, block);
   }

   private boolean free(int x, int y, int z) {
      return kind(x, y, z) == 0 && !keep.contains(Plan.key(x, y, z)) && p.at(x + x0, y + y0, z + z0).isAir();
   }

   private boolean put(int x, int y, int z, BlockEntry block) {
      p.set(x + x0, y + y0, z + z0, block);
      return true;
   }

   private boolean isCorner(Face f) {
      return kind(f.x + Turn.DX[f.side + 1 & 3], f.y, f.z + Turn.DZ[f.side + 1 & 3]) == 0 || kind(f.x + Turn.DX[f.side + 3 & 3], f.y, f.z + Turn.DZ[f.side + 3 & 3]) == 0;
   }

   private void weather(List<Face> faces) {
      double chance = 0.07 + power * 0.06;
      for (Face f : faces) {
         BlockEntry b = block(f.x, f.y, f.z);
         String name = b.getSpec();
         int gx = f.x + x0, gy = f.y + y0, gz = f.z + z0;
         // patches, denser near the ground
         double r = Mix.hash(gx, gy, gz, 3) * 0.6 + Mix.hash(Math.floorDiv(gx + gz, 3), Math.floorDiv(gy, 2), Math.floorDiv(gx - gz, 3), 5) * 0.4, low = f.y < 3 ? 1.9 : 1;
         if (r > (chance + 0.12) * low) continue;
         double pick = Mix.hash(gx, gy, gz, 8);
         String to = name.equals("minecraft:stonebrick") ? f.y < 3 && pick < 0.5 ? "stonebrick:1" : pick < 0.75 ? "stonebrick:2" : "cobblestone"
            : name.equals("minecraft:cobblestone") ? f.y < 4 && pick < 0.6 ? "mossy_cobblestone" : "stone" : name.equals("minecraft:stone") ? pick < 0.6 ? "cobblestone" : "stonebrick"
            : name.equals("minecraft:sandstone") ? "sandstone:2" : name.equals("minecraft:brick_block") ? pick < 0.4 ? "stained_hardened_clay:14" : null
            : name.equals("minecraft:sandstone:2") ? "sandstone" : null;
         if (to != null) swap(f, Materials.of(to));
      }
   }

   private void corners(List<Face> faces) {
      for (Face f : faces) {
         if (!isCorner(f)) continue;
         BlockEntry b = block(f.x, f.y, f.z);
         if (plain.contains(b)) p.set(f.x + x0, f.y + y0, f.z + z0, Materials.log(corner, 0));
      }
   }

   /** Beams at every floor; on tall blank walls without floors every five blocks. */
   private void beams(List<Face> faces, Map<Long, int[]> runs) {
      int[] solid = new int[h], area = new int[h], front = new int[h];
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         int k = kind(x, y, z);
         if (k != 0) area[y]++;
         if (k == 1) solid[y]++;
      }
      for (Face f : faces) front[f.y]++;
      boolean[] level = new boolean[h];
      int last = -9;
      for (int y = 3; y < h - 2; y++) if (front[y] > 0 && area[y] > 0 && solid[y] * 10 > area[y] * 7 && solid[y + 1] * 10 < area[y + 1] * 7 && y - last > 2) {
         level[y] = true;
         last = y;
      }
      if (last < 0) for (int y = 4; y < h - 3; y += 5) level[y] = true;
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         if (!level[f.y] || f.y == r[1] || f.y < r[0] + 2 || isCorner(f) && parts[1]) continue;
         swap(f, Materials.log(beam, (f.side & 1) == 0 ? 4 : 8));
         if (power > 2) front(f, 0, Materials.slab(trim, true));
      }
      if (power < 2 || !(beam.block instanceof net.minecraft.block.BlockRotatedPillar)) return;
      // upright timbers split long walls into panels
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         int along = (f.side & 1) == 0 ? f.x : f.z, step = 5;
         if (Math.floorMod(along - first(f), step) != 0 || p.planned(f.x + x0, f.y + y0, f.z + z0) && level[f.y] || f.y <= r[0]) continue;
         boolean clear = true;
         for (int y = r[0]; y <= r[1]; y++) clear &= kind(f.x, y, f.z) == 1;
         for (int s = -1; s <= 1; s += 2) for (int y = r[0]; y <= r[1]; y++) clear &= kind(f.x + s * Turn.DX[f.side + 1 & 3], y, f.z + s * Turn.DZ[f.side + 1 & 3]) == 1;
         if (clear) swap(f, Materials.log(beam, 0));
      }
   }

   /** Where the straight wall of this face starts. */
   private int first(Face f) {
      int d = (f.side & 1) == 0 ? 3 : 0, x = f.x, z = f.z;
      while (wallAt(x + Turn.DX[d], f.y, z + Turn.DZ[d]) && kind(x + Turn.DX[d] + Turn.DX[f.side], f.y, z + Turn.DZ[d] + Turn.DZ[f.side]) == 0) {
         x += Turn.DX[d];
         z += Turn.DZ[d];
      }
      return (f.side & 1) == 0 ? x : z;
   }

   private void plinth(List<Face> faces, Map<Long, int[]> runs) {
      int tall = power > 1 ? 2 : 1;
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         if (r[1] - r[0] < 3 || !footed(f, r[0])) continue;
         int from = f.y - start(f, r[0]);
         if (from < 0 || from >= tall) continue;
         swap(f, base);
         if (from == 0) front(f, 0, Materials.stairs(base, f.side + 2 & 3, false));
      }
      // the outer corners of the plinth
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         if (r[1] - r[0] < 3 || !footed(f, r[0]) || f.y != start(f, r[0]) || !isCorner(f)) continue;
         for (int s = 1; s <= 3; s += 2) {
            int d = f.side + s & 3, x = f.x + Turn.DX[f.side] + Turn.DX[d], z = f.z + Turn.DZ[f.side] + Turn.DZ[d];
            if (kind(f.x + Turn.DX[d], f.y, f.z + Turn.DZ[d]) == 0 && free(x, f.y, z) && p.planned(f.x + Turn.DX[f.side] + x0, f.y + y0, f.z + Turn.DZ[f.side] + z0)) put(x, f.y, z, Materials.stairs(base, f.side + 2 & 3, false));
         }
      }
   }

   /** The first row above the ground outside. */
   private int start(Face f, int low) {
      int x = f.x + Turn.DX[f.side], z = f.z + Turn.DZ[f.side], y = low;
      while (y < h && kind(x, y, z) == 1) y++;
      return y;
   }

   private boolean footed(Face f, int low) {
      int x = f.x + Turn.DX[f.side], z = f.z + Turn.DZ[f.side], y = start(f, low);
      return y + y0 == 0 || kind(x, y - 1, z) == 1 || y == 0 && low == 0;
   }

   private void windows(List<Face> faces) {
      Set<Long> done = new HashSet<>();
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         if (kind(x, y, z) != 3) continue;
         for (int d = 0; d < 4; d++) {
            if (kind(x + Turn.DX[d], y, z + Turn.DZ[d]) != 0 || done.contains(id(x, y, z, d))) continue;
            int a = d + 1 & 3, u0 = 0, u1 = 0, v0 = 0, v1 = 0, size = 0;
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(new int[]{0, 0});
            done.add(id(x, y, z, d));
            while (!queue.isEmpty()) {
               int[] c = queue.remove();
               size++;
               u0 = Math.min(u0, c[0]);
               u1 = Math.max(u1, c[0]);
               v0 = Math.min(v0, c[1]);
               v1 = Math.max(v1, c[1]);
               for (int s = 0; s < 4; s++) {
                  int u = c[0] + Turn.DX[s], v = c[1] + Turn.DZ[s], nx = x + u * Turn.DX[a], nz = z + u * Turn.DZ[a];
                  if (kind(nx, y + v, nz) == 3 && kind(nx + Turn.DX[d], y + v, nz + Turn.DZ[d]) == 0 && done.add(id(nx, y + v, nz, d))) queue.add(new int[]{u, v});
               }
            }
            int wide = u1 - u0 + 1, tall = v1 - v0 + 1;
            // curtain walls only get a sill and a lintel
            boolean big = wide > 6 || tall > 5;
            if (size * 2 < wide * tall) continue;
            for (int u = u0 - (big ? 0 : 1); u <= u1 + (big ? 0 : 1); u++) {
               Face low = new Face(x + u * Turn.DX[a], y + v0 - 1, z + u * Turn.DZ[a], d), high = new Face(low.x, y + v1 + 1, low.z, d);
               boolean end = u < u0 || u > u1;
               if (kind(low.x, low.y, low.z) == 1 && (!end || power > 1)) front(low, 0, Materials.stairs(trim, d + 2 & 3, true));
               if (kind(high.x, high.y, high.z) == 1) front(high, 0, end || power < 2 ? Materials.slab(trim, false) : Materials.stairs(trim, d + 2 & 3, false));
            }
            if (big) continue;
            for (int v = v0; v <= v1; v++) for (int u : new int[]{u0 - 1, u1 + 1}) {
               Face f = new Face(x + u * Turn.DX[a], y + v, z + u * Turn.DZ[a], d);
               if (kind(f.x, f.y, f.z) != 1) continue;
               if (power < 3) swap(f, trim);
               else front(f, 0, new BlockEntry(net.minecraft.init.Blocks.trapdoor, Turn.trapdoor(d + 2 & 3, true)));
            }
         }
      }
   }

   private void cornice(List<Face> faces, Map<Long, int[]> runs) {
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         if (f.y != r[1] || r[1] - r[0] < 3 || wallAt(f.x, f.y + 1, f.z) && kind(f.x + Turn.DX[f.side], f.y + 1, f.z + Turn.DZ[f.side]) == 1) continue;
         if (!front(f, 0, Materials.stairs(trim, f.side + 2 & 3, true))) continue;
         if (power > 1 && kind(f.x, f.y + 1, f.z) != 1) front(f, 1, Materials.slab(trim, false));
         if (isCorner(f)) for (int s = 1; s <= 3; s += 2) {
            int d = f.side + s & 3, x = f.x + Turn.DX[f.side] + Turn.DX[d], z = f.z + Turn.DZ[f.side] + Turn.DZ[d];
            if (kind(f.x + Turn.DX[d], f.y, f.z + Turn.DZ[d]) != 0 || !free(x, f.y, z)) continue;
            put(x, f.y, z, Materials.stairs(trim, f.side + 2 & 3, true));
            if (power > 1 && free(x, f.y + 1, z)) put(x, f.y + 1, z, Materials.slab(trim, false));
         }
      }
   }

   private void lamps(List<Face> faces, Map<Long, int[]> runs) {
      List<int[]> lit = new ArrayList<>();
      for (int pass = 0; pass < 2; pass++) for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         int up = f.y - start(f, r[0]);
         if (up != 3 || r[1] < f.y + 1 || !footed(f, r[0])) continue;
         boolean door = kind(f.x + Turn.DX[f.side + 1 & 3], f.y - 2, f.z + Turn.DZ[f.side + 1 & 3]) == 4 || kind(f.x + Turn.DX[f.side + 3 & 3], f.y - 2, f.z + Turn.DZ[f.side + 3 & 3]) == 4;
         if (door != (pass == 0) || pass == 1 && power < 2 || kind(f.x, f.y - 1, f.z) != 1 || isCorner(f)) continue;
         boolean near = false;
         for (int[] o : lit) near |= Math.abs(o[0] - f.x) + Math.abs(o[1] - f.z) < (pass == 0 ? 2 : 12 - power * 2);
         if (near || !front(f, 0, Materials.stairs(trim, f.side + 2 & 3, true))) continue;
         int x = f.x + Turn.DX[f.side], z = f.z + Turn.DZ[f.side];
         // a lantern on a short chain under the bracket, or right under it when there is no room
         int low = free(x, f.y - 2, z) && free(x, f.y - 1, z) && power > 1 ? f.y - 2 : f.y - 1;
         if (free(x, low, z)) {
            if (low == f.y - 2) put(x, f.y - 1, z, Materials.of("fence"));
            put(x, low, z, ownLight != null ? ownLight : Materials.of("glowstone"));
         }
         lit.add(new int[]{f.x, f.z});
      }
   }

   private void plants(List<Face> faces, Map<Long, int[]> runs) {
      for (Face f : faces) {
         int[] r = runs.get(id(f.x, 0, f.z, f.side));
         int low = start(f, r[0]), x = f.x + Turn.DX[f.side], z = f.z + Turn.DZ[f.side], gx = x + x0, gz = z + z0;
         double patch = Mix.hash(Math.floorDiv(gx, 3), f.side, Math.floorDiv(gz, 3), 12), own = Mix.hash(gx, f.side, gz, 13);
         // ivy hangs from the middle of the wall down in patches
         if (patch < 0.08 + power * 0.07) {
            int top = low + (int)((r[1] - low) * (0.35 + own * 0.6)), bottom = low + (int)(own * 10) % 3;
            if (f.y <= top && f.y >= bottom && kind(f.x, f.y, f.z) == 1) front(f, 0, new BlockEntry(net.minecraft.init.Blocks.vine, Turn.vine(f.side + 2 & 3)));
         }
         if (f.y != low || !footed(f, r[0])) continue;
         // bushes and flowers one step away from the wall
         int bx = x + Turn.DX[f.side], bz = z + Turn.DZ[f.side];
         if (low > 0 && kind(bx, low, bz) == 0 && Materials.soil(block(bx, low - 1, bz)) && free(bx, low, bz)) {
            if (own < 0.10 + power * 0.08) put(bx, low, bz, Materials.of("leaves:4"));
            else if (own > 0.96 - power * 0.07) put(bx, low, bz, Materials.of(patch < 0.5 ? "red_flower" : "yellow_flower"));
         }
      }
   }
}
