package com.ans.aistudio.editor;

import static com.ans.aistudio.editor.FormSketch.*;

import com.ans.aistudio.editor.FormSketch.Part;
import java.util.Random;

/** Trees, mushrooms, rocks, islands, terrain, planets. */
final class FormNature {
   private FormNature() {
   }

   static void tree(FormSketch s, int v, Random random) {
      double cx = (s.w - 1) / 2, cz = (s.l - 1) / 2, half = Math.max(1, Math.min(s.w, s.l) / 2.0 - 0.5);
      int top = s.h - 1;
      double thick = v == 5 ? Math.max(1.3, half * 0.2) : s.h >= 18 && v != 4 && v != 6 ? 0.9 : 0;
      if (v == 1) {
         s.line(cx, 0, cz, cx, top - 1, cz, thick, Part.LOG);
         int from = Math.max(1, s.h / 8), tier = Math.max(3, s.h / 6);
         for (int y = from; y <= top; y++) {
            double t = (double)(y - from) / (top - from + 1), saw = (double)((top - y) % tier) / tier, r = half * (1 - t) * (0.6 + 0.45 * saw) + 0.4;
            for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
               double d = Math.hypot(x - cx, z - cz);
               if (d <= r - random.nextDouble() * 0.7 || d < 0.5) s.add(x, y, z, Part.LEAF, 0);
            }
         }
         return;
      }
      if (v == 4) {
         double lean = half * 0.35, x = cx, y1 = Math.max(1, top - 2);
         for (int y = 0; y <= y1; y++) {
            x = cx - lean + lean * Math.pow(y / y1, 1.8) * 1.6;
            s.set(x, y, cz, Part.LOG);
            if (y < s.h / 6) s.set(x + 1, y, cz, Part.LOG);
         }
         for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.2, reach = half * (k % 2 == 0 ? 0.95 : 0.75);
            for (double t = 0; t <= 1; t += 0.5 / Math.max(2, reach)) {
               double y = y1 + 1 + 1.4 * Math.sin(t * Math.PI * 0.7) - 4.2 * t * t * Math.min(1, reach / 6);
               s.set(x + Math.cos(a) * reach * t, y, cz + Math.sin(a) * reach * t, Part.LEAF);
               if (t > 0.2 && t < 0.8 && reach > 4) s.set(x + Math.cos(a) * reach * t - Math.sin(a) * 0.9, y - 0.4, cz + Math.sin(a) * reach * t + Math.cos(a) * 0.9, Part.LEAF);
            }
         }
         for (int k = 0; k < 4; k++) s.add((int)Math.round(x) + (k == 0 ? 1 : k == 1 ? -1 : 0), (int)y1 - 1, (int)cz + (k == 2 ? 1 : k == 3 ? -1 : 0), Part.BEAM, 0);
         return;
      }
      // Trunk, branches that end in clusters of leaves.
      int fork = (int)(top * (v == 5 ? 0.42 : v == 6 ? 0.45 : v == 3 ? 0.5 : 0.36)), crownY = v == 6 ? (int)(top * 0.68) : (int)(top * 0.66);
      double bend = v == 2 ? half * 0.22 : 0;
      s.line(cx, 0, cz, cx + bend, fork, cz, thick, Part.LOG);
      s.line(cx + bend, fork, cz, cx, crownY, cz, thick * 0.8, Part.LOG);
      if (thick > 0 && half >= 5) for (int k = 0; k < 5; k++) {
         double a = k * Math.PI * 0.4 + random.nextDouble() * 0.5;
         s.line(cx, thick + 1, cz, cx + Math.cos(a) * (thick + 1.7), 0, cz + Math.sin(a) * (thick + 1.7), 0, Part.LOG);
      }
      int arms = v == 6 ? 3 : v == 5 || v == 7 ? 9 : 6;
      double leaf = Math.max(1.3, half * (v == 5 ? 0.42 : v == 6 ? 0.5 : v == 3 ? 0.44 : 0.46));
      double[][] ends = new double[arms + 1][];
      ends[arms] = new double[]{cx, top - leaf * 0.75, cz};
      for (int k = 0; k < arms; k++) {
         double a = k * 2.4 + random.nextDouble() * 0.6, reach = (half - leaf * 0.85) * (0.75 + 0.3 * random.nextDouble()) * (v == 6 ? 0.45 : 1), from = fork + (crownY - fork) * (double)k / arms;
         double y = v == 2 ? crownY - 1 + random.nextDouble() * 2 : from + (top - leaf - from) * (0.35 + 0.5 * random.nextDouble());
         ends[k] = new double[]{cx + Math.cos(a) * reach, Math.min(top - leaf * 0.6, y), cz + Math.sin(a) * reach};
         s.line(cx + bend * (1 - (double)k / arms), from, cz, ends[k][0], ends[k][1], ends[k][2], v == 5 && k % 3 == 0 ? 0.9 : 0, Part.LOG);
      }
      if (v == 7) {
         for (double[] e : ends) for (int k = 0; k < 3; k++) {
            double a = random.nextDouble() * Math.PI * 2;
            s.line(e[0], e[1], e[2], e[0] + Math.cos(a) * leaf, e[1] + leaf * (0.3 + random.nextDouble()), e[2] + Math.sin(a) * leaf, 0, Part.LOG);
         }
         return;
      }
      for (double[] e : ends) s.blob(e[0], e[1], e[2], leaf, leaf * (v == 2 ? 0.62 : v == 6 ? 0.95 : 0.74), leaf, Part.LEAF, 0.28, random);
      if (v == 3) for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         int y = 0;
         while (y <= top && s.part(x, y, z) != Part.LEAF) y++;
         double d = Math.hypot(x - cx, z - cz);
         if (y > top || d < half * 0.35 || random.nextInt(10) > 4 || !s.empty(x, y - 1, z)) continue;
         int drop = (int)((y - 1) * (0.35 + 0.6 * random.nextDouble()));
         for (int k = 1; k <= drop; k++) s.add(x, y - k, z, Part.LEAF, 0);
      }
      if (v == 2) for (int i = 0; i < s.w * s.l / 9; i++) {
         double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * half;
         s.add((int)(cx + Math.cos(a) * r), 0, (int)(cz + Math.sin(a) * r), Part.FLOWER, 0);
      }
   }

   private static void cap(FormSketch s, double cx, double cz, int foot, int top, double r, boolean flat, Random random) {
      int rise = Math.max(2, (int)(r * (flat ? 0.55 : 0.85)));
      int stem = Math.max(foot + 1, top - rise);
      double w = Math.max(0.6, r * 0.2);
      for (int y = foot; y <= Math.max(stem, top - 1); y++) s.round(cx, cz, y < stem ? w + (y == foot && r > 5 ? 0.8 : 0) : 0.5, 0, y, y, Part.WALL);
      for (int y = 0; y <= rise; y++) {
         double q = r * Math.sqrt(Math.max(0, 1 - Math.pow((double)y / (rise + 0.4), 2))), in = r * Math.sqrt(Math.max(0, 1 - Math.pow((y + 1.0) / (rise + 0.4), 2)));
         for (int z = (int)(cz - q); z <= cz + q + 1; z++) for (int x = (int)(cx - q); x <= cx + q + 1; x++) {
            double d = Math.hypot(x - cx, z - cz);
            if (d > q || d < Math.min(in, q - 1.2) && y > 0 || y == 0 && d < q - 1.2) continue;
            s.set(x, stem + y, z, hash(x / 2, y / 2, z / 2, 5) < 0.17 && y > 0 ? Part.TRIM : Part.CLOTH);
         }
      }
      if (r > 3) for (int z = (int)(cz - r); z <= cz + r; z++) for (int x = (int)(cx - r); x <= cx + r; x++) if (Math.hypot(x - cx, z - cz) < r - 1.1) s.add(x, stem, z, Part.STRIPE, 0);
   }

   static void mushroom(FormSketch s, int v, Random random) {
      double cx = (s.w - 1) / 2, cz = (s.l - 1) / 2, half = Math.max(1, Math.min(cx, cz));
      if (v < 3) {
         cap(s, cx, cz, 0, s.h - 1, half, v == 1, random);
         if (v == 2) for (int k = 0; k < 8; k++) {
            int x = (int)(cx + Math.cos(k * Math.PI / 4) * half * 0.6), z = (int)(cz + Math.sin(k * Math.PI / 4) * half * 0.6), y = s.h - 1;
            while (y > 0 && s.empty(x, y, z)) y--;
            while (y > 0 && !s.empty(x, y, z)) y--;
            if (y > 1) for (int d = 0; d < 2; d++) s.add(x, y - d, z, d == 1 ? Part.LIGHT : Part.FENCE, 0);
         }
         return;
      }
      for (int k = 0; k < 5; k++) {
         double a = k * 2.5, r = k == 0 ? 0 : half * 0.6, size = half * (k == 0 ? 0.5 : 0.22 + 0.12 * random.nextDouble());
         cap(s, Math.round(cx + Math.cos(a) * r), Math.round(cz + Math.sin(a) * r), 0, k == 0 ? s.h - 1 : Math.max(2, (int)(s.h * (0.3 + 0.35 * random.nextDouble()))), Math.max(1, size), k % 2 == 1, random);
      }
   }

   static void rock(FormSketch s, int v, int seed, Random random) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, rough = Math.max(2.5, Math.min(s.w, s.l) / 4.5);
      if (v == 2 || v == 3) {
         // Pinnacles of rock, or crystals leaning out of a base.
         int count = v == 2 ? 6 : 8;
         for (int k = 0; k < count; k++) {
            double a = k * 2.4 + 0.4, off = k == 0 ? 0 : (v == 2 ? 0.58 : 0.35) * Math.min(cx, cz), x = cx + Math.cos(a) * off, z = cz + Math.sin(a) * off;
            double high = (s.h - 1) * (k == 0 ? 1 : 0.35 + 0.45 * random.nextDouble()), wide = Math.max(0.8, Math.min(cx, cz) * (v == 2 ? 0.36 : 0.2) * (k == 0 ? 1.1 : 0.75)), lean = v == 3 && k > 0 ? 0.55 : 0;
            for (int y = 0; y <= high; y++) {
               double t = y / (high + 1), r = v == 2 ? wide * (1 - Math.pow(t, 1.6)) * (0.8 + 0.4 * noise(y * 0.35, k, 0, seed)) : t < 0.75 ? wide : wide * (1 - t) / 0.25;
               s.round(x + Math.cos(a) * lean * y * 0.6, z + Math.sin(a) * lean * y * 0.6, Math.max(0.5, r), 0, y, y, v == 2 ? Part.ROCK : (int)(x + y + z + k) % 7 == 0 ? Part.LIGHT : Part.GLASS);
            }
         }
         s.fill((x, y, z) -> y <= 1 && Math.hypot((x - cx) / (cx + 0.5), (z - cz) / (cz + 0.5)) < 0.75 - y * 0.2 + 0.3 * noise(x * 0.5, y, z * 0.5, seed) && s.empty(x, y, z) ? Part.ROCK : null);
      } else {
         s.fill((x, y, z) -> {
            double a = (x - cx) / (cx + 0.5), b = (y + 0.5) / s.h, c = (z - cz) / (cz + 0.5), n = noise(x / rough, y / rough, z / rough, seed) * 0.75 + noise(x / rough * 2.3, y / rough * 2.3, z / rough * 2.3, seed + 1) * 0.25;
            if (v == 0) return Math.sqrt(a * a + b * b * 0.95 + c * c) < 0.72 + 0.42 * (n - 0.35) ? Part.ROCK : null;
            double ring = Math.hypot(a, b * 1.02);
            return Math.abs(ring - 0.74) < 0.13 + 0.14 * n + 0.12 * Math.abs(a) * (1 - b) && Math.abs(c) < 0.5 + 0.55 * (n - 0.3) ? Part.ROCK : null;
         });
      }
      if (v != 3) turf(s, Part.ROCK, Part.GRASS, v == 2 ? 0.75 : 0.45, seed);
   }

   /** Moss or grass on upward faces, in patches. */
   private static void turf(FormSketch s, Part on, Part with, double share, int seed) {
      for (int y = s.h - 2; y > 0; y--) for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++)
         if (s.part(x, y, z) == on && s.empty(x, y + 1, z) && noise(x * 0.3, y * 0.2, z * 0.3, seed + 9) < share) s.set(x, y, z, with);
   }

   static void island(FormSketch s, int v, int seed, Random random) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0;
      int ground = v == 0 ? (int)(s.h * 0.62) : Math.max(1, s.h / 5);
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         double a = (x - cx) / (cx + 0.5), c = (z - cz) / (cz + 0.5), n = noise(x * 0.17, 0, z * 0.17, seed), r = Math.hypot(a, c), shore = 0.72 + 0.4 * (n - 0.35);
         if (v == 0) {
            if (r > shore) continue;
            double in = 1 - r / shore;
            int up = ground + (int)Math.round(in * 3 * n + in), down = ground - 1 - (int)((ground - 1) * Math.pow(in, 0.75) * (0.62 + 0.5 * noise(x * 0.4, 7, z * 0.4, seed)));
            for (int y = Math.max(0, down); y <= up; y++) s.set(x, y, z, y == up ? Part.GRASS : y > up - 3 ? Part.SOIL : Part.ROCK);
         } else if (v == 1) {
            // A sandy atoll island in a round of sea.
            if (r > 0.98) continue;
            double in = Math.max(0, 1 - r / shore);
            int up = r < shore ? (int)Math.round(ground + in * s.h * 0.28 * (0.6 + n)) : 0;
            for (int y = 0; y <= Math.max(up, ground); y++) s.set(x, y, z, y > up ? Part.WATER : up <= ground + 1 ? Part.SAND : y == up ? Part.GRASS : Part.SOIL);
         } else {
            double hump = Math.max(0, 1 - r / shore) * (0.7 + 0.6 * noise(x * 0.3, 2, z * 0.3, seed));
            if (r > 0.98) continue;
            int up = r < shore ? ground + (int)((s.h - 1 - ground) * Math.pow(Math.min(1, hump * 1.25), 0.8)) : -1;
            for (int y = 0; y <= Math.max(up, ground); y++) s.set(x, y, z, y <= up ? y >= up - 1 ? Part.SNOW : Part.ROCK : Part.WATER);
         }
      }
      if (v == 2) return;
      int plants = Math.max(1, s.w * s.l / 110);
      for (int k = 0; k < plants; k++) {
         int x = (int)(cx + (random.nextDouble() - 0.5) * cx), z = (int)(cz + (random.nextDouble() - 0.5) * cz), y = s.h - 1;
         while (y > 0 && s.part(x, y, z) != Part.GRASS) y--;
         int high = Math.min(s.h - 1 - y, 4 + random.nextInt(4));
         if (y == 0 || high < 3 || !s.empty(x, y + 1, z)) continue;
         s.box(x, y + 1, z, x, y + high - 1, z, Part.LOG);
         if (v == 0) s.blob(x, y + high - 1, z, 2.3, 2, 2.3, Part.LEAF, 0.35, random);
         else for (int d = -2; d <= 2; d++) {
            int q = y + high - (Math.abs(d) == 2 ? 1 : 0);
            s.add(x + d, q, z, Part.LEAF, 0);
            s.add(x, q, z + d, Part.LEAF, 0);
         }
      }
      if (v == 0) for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) for (int y = 1; y < s.h; y++)
         if (s.part(x, y - 1, z) == Part.GRASS && s.empty(x, y, z) && random.nextInt(14) == 0) s.set(x, y, z, Part.FLOWER);
   }

   private static double hills(double x, double z, int seed) {
      return noise(x, 0, z, seed) * 0.6 + noise(x * 2.1, 1, z * 2.1, seed) * 0.28 + noise(x * 4.3, 2, z * 4.3, seed) * 0.12;
   }

   static void landscape(FormSketch s, int v, int seed) {
      int sea = v == 3 ? Math.max(1, (int)(s.h * 0.34)) : v == 1 ? Math.max(1, s.h / 9) : -1;
      double size = 3.2 / Math.max(s.w, s.l);
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         double a = 2.0 * x / Math.max(1, s.w - 1) - 1, c = 2.0 * z / Math.max(1, s.l - 1) - 1, n = hills(x * size, z * size, seed), t;
         double crater = Math.hypot(a, c) + 0.12 * (n - 0.5);
         if (v == 0) t = Math.pow(1 - Math.abs(2 * n - 1), 1.7) * Math.max(0.15, 1.1 - Math.abs(c + 0.4 * Math.sin(a * 2.4)) * 0.9);
         else if (v == 1) {
            double river = Math.abs(c - 0.38 * Math.sin(a * 2.8)) + 0.12 * (n - 0.5);
            t = river < 0.16 ? 0 : Math.min(1, 0.12 + Math.floor(Math.min(1, (river - 0.16) * 3.2) * 5) / 5 * 0.72 + 0.16 * n);
         } else if (v == 2) t = crater < 0.17 ? 0.72 : Math.max(0.05 * n, Math.pow(Math.max(0, 1.13 - crater), 1.7));
         else if (v == 3) t = 0.1 + 0.95 * Math.max(0, n * 1.5 - 0.42) * Math.max(0, 1.15 - 0.5 * Math.hypot(a, c));
         else if (v == 4) t = 0.15 + 0.5 * Math.pow(Math.abs(Math.sin((x * 0.5 + z * 0.9) * size * 2.4 + 2.5 * n)), 1.4) + 0.2 * n;
         else t = Math.floor((0.15 + 0.85 * n * (1.1 - 0.5 * crater)) * 7) / 7;
         int up = Math.max(0, Math.min(s.h - 1, (int)(t * (s.h - 1))));
         for (int y = 0; y <= Math.max(up, sea); y++) {
            Part part = y > up ? Part.WATER : v == 4 ? Part.SAND : v == 2 ? crater < 0.17 && y == up ? Part.LAVA : t < 0.12 && y == up ? Part.GRASS : Part.ROCK
               : v == 1 ? y == up && up > s.h * 0.7 ? Part.GRASS : up <= sea ? Part.SAND : y % 5 == 3 ? Part.SAND : Part.ROCK
               : up <= sea + 1 && v == 3 ? Part.SAND : y >= s.h * 0.72 && v == 0 && y == up ? Part.SNOW : y >= s.h * 0.45 && v == 0 ? Part.ROCK : y == up ? Part.GRASS : y > up - 3 ? Part.SOIL : Part.ROCK;
            s.set(x, y, z, part);
         }
         if (v == 5 && up > 0 && up < s.h - 1 && (x + z) % 9 == 0 && hash(x, 0, z, seed) < 0.3) s.set(x, up + 1, z, Part.FLOWER);
      }
   }

   static void planet(FormSketch s, int v, int seed) {
      double cx = (s.w - 1) / 2.0, cy = (s.h - 1) / 2.0, cz = (s.l - 1) / 2.0, all = Math.min(cx, Math.min(cy, cz)) + 0.4, r = v == 2 ? Math.min(all, Math.min(cx, cz) * 0.62) : all;
      double[][] pits = new double[14][];
      Random random = new Random(seed * 31L + 5);
      for (int i = 0; i < pits.length; i++) {
         double b = random.nextDouble() * 2 - 1, a = random.nextDouble() * Math.PI * 2, q = Math.sqrt(1 - b * b);
         pits[i] = new double[]{Math.cos(a) * q, b, Math.sin(a) * q, 0.12 + random.nextDouble() * 0.2};
      }
      s.fill((x, y, z) -> {
         double a = (x - cx) / r, b = (y - cy) / r, c = (z - cz) / r, d = Math.sqrt(a * a + b * b + c * c);
         if (v == 2 && d > 1) {
            double tilt = Math.abs(b - a * 0.32) * r, ring = Math.hypot(Math.hypot(a, b), c);
            return tilt < 0.55 && ring > 1.22 && ring < Math.min(cx, cz) / r + 0.03 && Math.abs(ring - 1.42) > 0.04 ? ring < 1.42 ? Part.SAND : Part.ROCK : null;
         }
         if (d > 1 || d < 1 - 2.4 / r) return null;
         double n = hills(a * 2 + 5, c * 2 + b * 2.3, seed) * 0.5 + noise(a * 2.4, b * 2.4, c * 2.4, seed) * 0.5;
         if (v == 0) return Math.abs(b) > 0.82 + 0.1 * n ? Part.SNOW : n < 0.5 ? Part.WATER : n < 0.53 ? Part.SAND : n > 0.66 ? Part.ROCK : Part.GRASS;
         if (v == 1) {
            for (double[] pit : pits) {
               double e = Math.sqrt(Math.pow(a / d - pit[0], 2) + Math.pow(b / d - pit[1], 2) + Math.pow(c / d - pit[2], 2));
               if (e < pit[3]) return d > 1 - 1.15 / r && r > 5 ? null : Part.ROCK;
               if (e < pit[3] + 1.3 / r) return Part.TRIM;
            }
            return Part.WALL;
         }
         if (v == 2) return (int)Math.floor((b + 0.05 * Math.sin(Math.atan2(c, a) * 3) + 1) * 5) % 2 == 0 ? Part.CLOTH : Part.STRIPE;
         return n > 0.58 ? Part.LAVA : Part.LIGHT;
      });
   }
}
