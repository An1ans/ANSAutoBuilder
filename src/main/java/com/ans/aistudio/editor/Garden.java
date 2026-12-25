package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Trees, bushes, flower beds and rocks scattered around a point, only on open ground. */
public final class Garden {
   public static final String[] KINDS = {"Мішаний ліс", "Листяні", "Хвойні", "Кипариси", "Кущі", "Клумба", "Лука", "Каміння"};
   private static final String[] FLOWERS = {"red_flower", "yellow_flower", "red_flower:3", "red_flower:8", "red_flower:2", "red_flower:5", "red_flower:7", "red_flower:4"};
   public int kind, radius = 6, density = 3, size = 2, seed = 1;

   public Plan build(StudioDocument doc, int[] at) {
      Plan p = new Plan(doc);
      Random r = new Random(seed * 31L + kind);
      if (kind == 5) {
         bed(p, at, r);
         return p;
      }
      int gap = kind <= 3 ? Math.max(3, 8 - density + size) : kind == 4 ? 5 - density / 2 : 7 - density;
      List<int[]> placed = new ArrayList<>();
      int tries = kind == 6 ? 0 : radius * radius * 4 + 8;
      for (int i = 0; i < tries; i++) {
         double a = r.nextDouble() * Math.PI * 2, d = i == 0 ? 0 : Math.sqrt(r.nextDouble()) * radius;
         int x = at[0] + (int)Math.round(Math.cos(a) * d), z = at[2] + (int)Math.round(Math.sin(a) * d), y = spot(p, x, at[1], z);
         if (y < 0) continue;
         boolean near = false;
         for (int[] o : placed) near |= Math.hypot(o[0] - x, o[1] - z) < gap;
         if (near) continue;
         placed.add(new int[]{x, z});
         if (kind <= 3) tree(p, x, y, z, kind == 0 ? r.nextInt(10) < 5 ? 0 : r.nextInt(3) : kind == 1 ? r.nextInt(5) < 3 ? 0 : 1 : kind == 2 ? 2 : 3, size, r);
         else if (kind == 4) bush(p, x, y, z, 1 + r.nextInt(size), r);
         else rock(p, x, y, z, 0.6 + size * 0.7 + r.nextDouble() * 0.6, r);
      }
      if (kind <= 4 || kind == 6) meadow(p, at, r, kind == 6 ? density * 9 : 5);
      if (p.cells.isEmpty()) p.note = "Тут немає відкритої землі: потрібна трава або ґрунт просто неба.";
      return p;
   }

   /** The free cell above open ground near a height, or -1. */
   private static int spot(Plan p, int x, int y, int z) {
      if (!p.doc.inBounds(x, 0, z)) return -1;
      int g = p.ground(x, y + 6, z);
      return g < 0 || g < y - 6 || !Materials.soil(p.at(x, g, z)) || !Materials.soft(p.at(x, g + 1, z)) || p.ground(x, p.doc.getHeight(), z) != g ? -1 : g + 1;
   }

   private void meadow(Plan p, int[] at, Random r, int percent) {
      for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
         if (Math.hypot(dx, dz) > radius || r.nextInt(100) >= percent) continue;
         int x = at[0] + dx, z = at[2] + dz, y = spot(p, x, at[1], z);
         if (y < 0 || !p.at(x, y, z).isAir()) continue;
         // each flower keeps to its own patch
         String flower = FLOWERS[(int)(Mix.hash(Math.floorDiv(x, 4), 0, Math.floorDiv(z, 4), seed) * FLOWERS.length)];
         p.set(x, y, z, Materials.of(kind != 6 || r.nextInt(3) > 0 ? "tallgrass:" + (r.nextInt(6) == 0 ? 2 : 1) : flower));
      }
   }

   /** A bed with a stone rim, rings of flowers and a small tree or bush in the middle. */
   private void bed(Plan p, int[] at, Random r) {
      int y = at[1], first = r.nextInt(FLOWERS.length);
      double out = Math.max(2, radius) + 0.3;
      for (int dx = -radius - 1; dx <= radius + 1; dx++) for (int dz = -radius - 1; dz <= radius + 1; dz++) {
         double d = Math.hypot(dx, dz);
         int x = at[0] + dx, z = at[2] + dz;
         if (d > out || !Materials.soft(p.at(x, y + 1, z))) continue;
         if (d > out - 1) {
            p.set(x, y + 1, z, Materials.of("stone_slab:5"));
            continue;
         }
         p.set(x, y, z, Materials.of("grass"));
         int ring = (int)((out - d) / Math.max(1.0, 3.5 - density * 0.5));
         if (d < 1 && radius > 2) continue;
         p.set(x, y + 1, z, radius > 3 && d < 2.3 ? Materials.of("leaves:4") : Materials.of(FLOWERS[(first + ring) % FLOWERS.length]));
      }
      if (radius > 2) tree(p, at[0], y + 1, at[2], radius > 5 ? 0 : 3, Math.min(size, radius > 5 ? 2 : 1), r);
   }

   static void bush(Plan p, int x, int y, int z, int size, Random r) {
      BlockEntry leaf = Materials.of(r.nextInt(3) == 0 ? "leaves:5" : "leaves:4");
      double rad = 0.75 + size * 0.45;
      int n = (int)Math.ceil(rad);
      for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) for (int dy = 0; dy <= n; dy++) {
         if (Math.sqrt(dx * dx + dz * dz + dy * dy * 1.6) + r.nextDouble() * 0.45 <= rad && (dy > 0 || !Materials.soft(p.at(x + dx, y - 1, z + dz)))) p.add(x + dx, y + dy, z + dz, leaf);
      }
   }

   private static void rock(Plan p, int x, int y, int z, double rad, Random r) {
      Mix mix = new Mix("stone*4 cobblestone*3 mossy_cobblestone*2 stonebrick:2*1");
      int n = (int)Math.ceil(rad);
      double sx = 0.8 + r.nextDouble() * 0.5, sz = 0.8 + r.nextDouble() * 0.5;
      for (int dx = -n - 1; dx <= n + 1; dx++) for (int dz = -n - 1; dz <= n + 1; dz++) for (int dy = -1; dy <= n; dy++) {
         double d = Math.sqrt(dx * dx / sx / sx + dz * dz / sz / sz + dy * dy * 1.7);
         if (d + Mix.hash(x + dx, dy, z + dz, 5) * 0.5 > rad) continue;
         if (dy < 0) p.set(x + dx, y + dy, z + dz, mix.at(x + dx, dy, z + dz));
         else p.add(x + dx, y + dy, z + dz, mix.at(x + dx, dy, z + dz));
      }
   }

   /** @param kind 0 oak, 1 birch, 2 spruce, 3 cypress; y is the first cell of the trunk */
   static void tree(Plan p, int x, int y, int z, int kind, int size, Random r) {
      BlockEntry log = Materials.of(new String[]{"log:0", "log:2", "log:1", "log:1"}[kind]), leaf = Materials.of(new String[]{"leaves:4", "leaves:6", "leaves:5", "leaves:5"}[kind]);
      if (Materials.soil(p.at(x, y - 1, z))) p.set(x, y - 1, z, Materials.of("dirt"));
      if (kind >= 2) {
         int h = (kind == 2 ? 7 : 5) + size * 2 + r.nextInt(3);
         for (int i = 0; i < h; i++) p.add(x, y + i, z, log);
         for (int i = kind == 2 ? 2 : 1; i <= h + 1; i++) {
            double rad;
            if (kind == 2) {
               // skirts: every third layer is wide again, all of them narrower towards the tip
               double t = (h + 1.0 - i) / h;
               rad = t * (1.8 + size * 0.75) * (i % 3 == 2 ? 1.12 : i % 3 == 0 ? 0.82 : 0.55) + 0.35;
            } else rad = Math.sin(Math.min(1, (i + 0.6) / (h + 1.8)) * Math.PI * 0.9 + 0.25) * (0.9 + size * 0.35) + 0.3;
            layer(p, x, y + i, z, rad, leaf, r);
         }
         p.add(x, y + h + 1, z, leaf);
         return;
      }
      int h = (kind == 1 ? 5 : 3) + size + r.nextInt(2);
      for (int i = 0; i <= h; i++) p.add(x, y + i, z, log);
      double rad = (kind == 1 ? 1.4 : 1.7) + size * 0.45;
      blob(p, x, y + h + 0.6, z, rad, kind == 1 ? rad * 1.35 : rad * 0.85, leaf, r);
      int branches = kind == 1 ? 1 : 1 + size;
      double turn = r.nextDouble() * 6.28;
      for (int i = 0; i < branches; i++) {
         double a = turn + i * 6.28 / branches + r.nextDouble() * 0.7, d = rad * (0.75 + r.nextDouble() * 0.35);
         double bx = x + Math.cos(a) * d, bz = z + Math.sin(a) * d, by = y + h - 0.6 - r.nextDouble() * 1.4 + (kind == 1 ? -1 : 0);
         for (double t = 0.3; t < 1; t += 0.25) {
            int lx = (int)Math.round(x + (bx - x) * t), lz = (int)Math.round(z + (bz - z) * t);
            if (kind == 0 && (lx != x || lz != z)) p.add(lx, (int)Math.round(y + h - 2 + (by - y - h + 2) * t), lz, Materials.log(log, Math.abs(bx - x) > Math.abs(bz - z) ? 4 : 8));
         }
         blob(p, bx, by, bz, rad * 0.72, rad * 0.55, leaf, r);
      }
   }

   private static void layer(Plan p, int x, int y, int z, double rad, BlockEntry leaf, Random r) {
      int n = (int)Math.ceil(rad);
      for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) if (Math.hypot(dx, dz) + r.nextDouble() * 0.5 <= rad + 0.15) p.add(x + dx, y, z + dz, leaf);
   }

   private static void blob(Plan p, double x, double y, double z, double rad, double tall, BlockEntry leaf, Random r) {
      for (int bx = (int)Math.floor(x - rad); bx <= x + rad + 1; bx++) for (int by = (int)Math.floor(y - tall); by <= y + tall + 1; by++) for (int bz = (int)Math.floor(z - rad); bz <= z + rad + 1; bz++) {
         double dx = (bx - x) / rad, dy = (by - y) / tall, dz = (bz - z) / rad;
         if (dx * dx + dy * dy + dz * dz + r.nextDouble() * 0.3 <= 1.05) p.add(bx, by, bz, leaf);
      }
   }
}
