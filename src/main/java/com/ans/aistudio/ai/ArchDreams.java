package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Fantasy, steampunk and space. */
final class ArchDreams {
   private static final int CAP = b(100, 14), CAPBROWN = b(99, 14), STEM = b(99, 15);

   private ArchDreams() {
   }

   static void wizardTower(Arch a) {
      a.plot(0, 0, 19, 19, a.patch(GRASS, PODZOL, 30));
      int wall = ArchHomes.wallStone(a);
      M roof = NET;
      a.disc(0, 0, 7.5, 1, 2, ArchHomes.rubble(a));
      // shaft leans a little and flares into the study
      for (int y = 2; y <= 42; y++) {
         double r = y < 6 ? 6.6 - y * 0.2 : y < 27 ? 5 : y < 32 ? 5 + (y - 26) * 0.55 : 7.6;
         double cx = 1.3 * Math.sin(y * 0.09);
         a.tube(cx, 0, r, r - 1.4, y, y, y % 9 == 0 ? SBRICK : wall);
         a.disc(cx, 0, r - 1.4, y, y, 0);
      }
      int[] floors = {2, 9, 16, 23, 31};
      String[] kinds = {"tavern", "work", "library", "bed", "study"};
      for (int i = 0; i < floors.length; i++) {
         int y = floors[i], r = i == 4 ? 6 : 4;
         int cx = (int)Math.round(1.3 * Math.sin(y * 0.09));
         a.disc(cx, 0, i == 4 ? 7 : 4.2, y, y, SPRUCE.full);
         a.room(cx - r + 1, -r + 1, cx + r - 1, r - 1, y + 1, kinds[i], 10);
         a.s(cx + 1, y + (i == 4 ? 10 : 6), 1, GLOW);
         for (int d = 0; d < 4; d++) {
            int dd = d;
            a.at(cx, y, 0, d, () -> {
               int z = 0;
               while (z < 10 && a.air(0, 4, z)) {
                  z++;
               }
               if (z < 10 && (dd != S || y > 2)) {
                  a.f(0, 3, z, 0, 5, z + 1, 0);
                  a.f(0, 3, z, 0, 5, z, glass(dd % 2 == 0 ? 10 : 4));
                  a.s(0, 2, z + 1, su(COB, N));
               }
            });
         }
      }
      a.f(-3, 3, 0, -3, 31, 0, b(65, 5));
      a.f(-4, 3, 0, -4, 31, 0, wall);
      a.tube(0, 0, 8.6, 7, 31, 31, SBRICK);
      a.tube(0, 0, 8.6, 7, 42, 42, SBRICK);
      a.over = false;
      a.tube(0, 0, 8.6, 7.7, 32, 32, FENCE);
      a.over = true;
      // crooked hat
      for (int i = 0; i <= 24; i++) {
         double t = i / 24.0, r = 9.6 * Math.pow(1 - t, 1.25) + 0.5, cx = 6 * Math.pow(t, 2.4), cz = 2 * Math.pow(t, 2);
         a.tube(cx, cz, r, Math.max(-1, r - 2), 43 + i, 43 + i, i % 5 == 4 ? clay(10) : a.mix(clay(11), 5, wool(10), 1));
      }
      a.ball(7, 68, 2, 1.6, 1.6, 1.6, 0, 60, GOLD);
      // side turret and balcony
      a.tube(8, 3, 3, 1.8, 16, 24, wall);
      a.disc(8, 3, 1.8, 17, 24, 0);
      a.disc(8, 3, 2.8, 16, 16, SPRUCE.full);
      a.spire(8, 3, 11, new double[]{0.5, 1.2, 1.8, 2.4, 2.8}, COB);
      a.f(4, 17, 1, 7, 19, 2, 0);
      a.f(10, 19, 3, 11, 20, 3, glass(4));
      a.spire(8, 3, 25, cone(4, 9, 0.9), roof);
      a.f(8, 34, 3, 8, 36, 3, NFENCE);
      a.s(8, 23, 3, GLOW);
      a.f(-9, 31, -2, -6, 31, 2, SPRUCE.full);
      a.f(-10, 31, -1, -10, 31, 1, SPRUCE.full);
      a.f(-8, 32, -1, -6, 34, 0, 0);
      a.f(-10, 32, -1, -10, 32, 1, FENCE);
      a.line(-9, 30, 0, -5, 25, 0, SPRUCELOG);
      a.f(-9, 32, 1, -9, 33, 1, NFENCE);
      // telescope
      a.line(0, 34, 4, 0, 38, 10, GOLD);
      a.f(0, 33, 3, 0, 33, 4, IRON);
      a.door(0, 3, 6, S, 1, 64, SBRICK, COB);
      a.f(-1, 3, 4, 1, 5, 5, 0);
      a.f(-1, 2, 7, 1, 2, 8, STONE);
      a.f(-1, 2, 8, 1, 2, 8, st(COB, N));
      a.f(-1, 1, 9, 1, 1, 9, st(COB, N));
      a.path(0, 10, -4, 19, 2.4, ArchHomes.trail(a));
      // herb garden, crystals, dead trees
      for (int[] c : new int[][]{{-12, -5, 5}, {-10, -8, 3}, {12, 9, 4}, {13, 6, 3}}) {
         a.line(c[0], 1, c[1], c[0] + 1, c[2], c[1], glass(10));
         a.f(c[0], 0, c[1], c[0], 1, c[1], GLOW);
      }
      a.f(-14, 1, 6, -9, 1, 9, SPRUCE.full);
      a.f(-13, 1, 7, -10, 1, 8, b(88));
      a.f(-13, 2, 7, -10, 2, 8, b(115, 3));
      a.oak(12, 1, -10, 7, DARKLOG, DARKLEAF);
      a.oak(-13, 1, -12, 6, DARKLOG, DARKLEAF);
      a.s(8, 1, 12, b(118, 3));
      a.wild(-20, -20, 20, 20, 36, b(39), b(40), b(38, 2));
      a.ivy(-9, 2, -9, 10, 28, 9, 12);
   }

   static void flyingIsland(Arch a) {
      int rock = a.mix(STONE, 7, COBBLE, 2, b(1), 1, MOSSY, 1);
      for (int x = -24; x <= 24; x++) {
         for (int z = -20; z <= 20; z++) {
            double d = Math.hypot(x / 22.0, z / 18.0) + (a.noise(x * 0.18, z * 0.18) - 0.5) * 0.3;
            if (d < 1) {
               int deep = (int)Math.round(2 + 22 * Math.pow(1 - d, 1.25) + a.noise(x * 0.5, z * 0.5) * 5 * (1 - d));
               a.f(x, -deep, z, x, -2, z, rock);
               a.f(x, -2, z, x, -1, z, DIRT);
               a.s(x, 0, z, GRASS);
            }
         }
      }
      a.ivy(-25, -12, -21, 25, 0, 21, 25);
      // round-roofed manor
      int wall = a.mix(b(24, 2), 8, SANDSTONE, 1);
      a.disc(-3, -4, 8, 0, 1, SBRICK);
      a.tube(-3, -4, 7, 5.6, 2, 11, wall);
      a.disc(-3, -4, 5.6, 2, 11, 0);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         int x = -3 + (int)Math.round(Math.cos(t) * 7), z = -4 + (int)Math.round(Math.sin(t) * 7);
         a.f(x, 1, z, x, 12, z, SPRUCELOG);
         int wx = -3 + (int)Math.round(Math.cos(t + 0.39) * 6.3), wz = -4 + (int)Math.round(Math.sin(t + 0.39) * 6.3);
         a.f(wx, 3, wz, wx, 5, wz, PANE);
         a.f(wx, 8, wz, wx, 10, wz, PANE);
      }
      a.disc(-3, -4, 5.8, 7, 7, SPRUCE.full);
      a.disc(-3, -4, 8.4, 12, 12, SPRUCE.full);
      a.spire(-3, -4, 13, cone(8.8, 13, 0.8), BRK);
      a.f(-3, 26, -4, -3, 30, -4, FENCE);
      a.f(-2, 28, -4, 1, 29, -4, wool(3));
      a.f(-4, 2, 1, -2, 4, 4, 0);
      a.f(-4, 2, 2, -4, 5, 2, SPRUCELOG);
      a.f(-2, 2, 2, -2, 5, 2, SPRUCELOG);
      a.s(-3, 5, 2, SPRUCE.full);
      a.s(-3, 4, 2, wall);
      a.s(-3, 2, 2, b(64, 3));
      a.s(-3, 3, 2, b(64, 8));
      a.f(-4, 1, 4, -2, 1, 4, st(SBR, N));
      a.flight(-7, 2, -5, S, 5, 1, SPRUCE);
      a.room(-6, -8, 0, 0, 2, "living", 3);
      a.room(-6, -8, 0, 0, 8, "bed", 3);
      a.lamp(-3, 7, -4, 0);
      a.lamp(-3, 12, -4, 0);
      // spring that spills over the edge
      a.pond(11, 2, 6, 5, rock, true);
      for (int x = 11; x <= 23; x++) {
         if (!a.air(x, 0, 3)) {
            a.f(x, 0, 2, x, 0, 3, WATER);
            a.f(x, -1, 2, x, -1, 3, rock);
         } else {
            a.f(x, -22, 2, x, 0, 3, WATER);
            break;
         }
      }
      // airship pier
      a.f(-4, 0, 10, -2, 0, 23, SPRUCE.full);
      a.line(-3, -5, 14, -3, -1, 21, SPRUCELOG);
      for (int z = 17; z <= 23; z += 3) {
         a.s(-5, 0, z, SPRUCELOG);
         a.s(-1, 0, z, SPRUCELOG);
         a.s(-5, 1, z, FENCE);
         a.s(-1, 1, z, FENCE);
      }
      a.lantern(-5, 1, 23, FENCE, 1);
      a.path(-3, 5, -3, 11, 2.6, a.mix(COBBLE, 1, GRAVEL, 2));
      // satellite rocks on chains
      for (int[] s : new int[][]{{-28, 5, 10, 3}, {27, 6, -11, 4}}) {
         a.ball(s[0], s[1] - 2, s[2], s[3], 3, s[3], 0, s[1] - 6, rock);
         a.disc(s[0], s[2], s[3], s[1], s[1], GRASS);
         a.oak(s[0], s[1] + 1, s[2], 3 + s[3] / 2, OAKLOG, a.mix(OAKLEAF, 3, wool(6), 1));
         a.line(s[0] - Integer.signum(s[0]) * (s[3] - 1), s[1] - 1, s[2], Integer.signum(s[0]) * 16, 0, s[2] / 2, BARS);
      }
      a.sakura(-15, 1, 5, 6);
      a.oak(9, 1, -9, 8, OAKLOG, OAKLEAF);
      a.bush(3, 1, 10, OAKLEAF);
      a.wild(-25, -21, 25, 21, 40, b(38, 1), b(38, 2), b(37), b(38, 3));
   }

   private static void mushroom(Arch a, int x, int z, int y, int h, double r, int cap, double tall) {
      a.disc(x, z, Math.max(0.6, r * 0.32), y, y + h, STEM);
      a.ball(x, y + h, z, r, tall, r, 1.4, y + h, cap);
      for (int k = 0; k < r * 2; k++) {
         double t = k * 2.4, q = r * (0.25 + 0.6 * ((k * 7 % 5) / 5.0));
         int px = x + (int)Math.round(Math.cos(t) * q), pz = z + (int)Math.round(Math.sin(t) * q), py = y + h + (int)tall + 1;
         while (py > y + h && a.air(px, py, pz)) {
            py--;
         }
         if (cap == CAP && py > y + h) {
            a.s(px, py, pz, wool(0));
         }
      }
   }

   static void mushroomHouse(Arch a) {
      a.plot(0, 0, 22, 19, a.patch(GRASS, b(110), 30));
      int stem = a.mix(STEM, 6, wool(0), 1, clay(0), 1);
      // two giant stems, one bridge
      for (int[] m : new int[][]{{-6, 0, 6, 14, 12}, {11, -5, 4, 9, 8}}) {
         int x = m[0], z = m[1], r = m[2], h = m[3], cap = m[4];
         for (int y = 1; y <= h; y++) {
            double q = r + 1.2 * Math.pow(1 - y / (double)h, 3) * 2 - 0.5 * Math.sin(y * Math.PI / h);
            a.tube(x, z, q, q - 1.4, y, y, stem);
            a.disc(x, z, q - 1.4, y, y, 0);
         }
         a.disc(x, z, r, 0, 0, SPRUCE.full);
         a.tube(x, z, cap, r - 1.6, h, h, b(99, 0));
         a.disc(x, z, r - 1, h, h, SPRUCE.full);
         a.ball(x, h, z, cap + 0.4, cap * 0.8, cap + 0.4, 1.5, h + 1, m[0] < 0 ? CAP : CAPBROWN);
         for (int k = 0; k < 14; k++) {
            double t = k * 2.4, q = cap * (0.2 + 0.75 * (k / 14.0));
            int px = x + (int)Math.round(Math.cos(t) * q), pz = z + (int)Math.round(Math.sin(t) * q), py = h + cap;
            while (py > h && a.air(px, py, pz)) {
               py--;
            }
            for (int i = 0; i < 2 && m[0] < 0; i++) {
               for (int j = 0; j < 2; j++) {
                  if (!a.air(px + i, py, pz + j)) {
                     a.s(px + i, py, pz + j, wool(0));
                  }
               }
            }
         }
         for (int d = 0; d < 4; d++) {
            a.at(x, 0, z, d, () -> {
               for (int k : new int[]{-cap / 2, cap / 2}) {
                  int zz = 0;
                  while (zz < 16 && a.air(k, h + 3, zz)) {
                     zz++;
                  }
                  a.f(k, h + 2, zz, k, h + 3, zz, PANE);
               }
            });
         }
      }
      a.disc(-6, 0, 4.4, 7, 7, SPRUCE.full);
      a.f(-9, 1, -2, -9, 14, -2, 0);
      a.f(-9, 1, -2, -9, 14, -2, b(65, 5));
      a.f(-10, 1, -2, -10, 14, -2, stem);
      a.f(9, 1, -7, 9, 9, -7, b(65, 5));
      a.f(8, 1, -7, 8, 9, -7, stem);
      a.room(-9, -3, -3, 3, 1, "kitchen", -1);
      a.room(-9, -3, -3, 3, 8, "store", -1);
      a.room(-13, -7, 1, 7, 15, "living", 14);
      a.room(6, -10, 16, 0, 10, "bed", 13);
      a.lamp(-6, 7, 0, 0);
      a.lamp(-6, 14, 0, 0);
      a.lamp(11, 9, -5, 0);
      a.chain(-6, 22, 0, FENCE);
      a.s(-6, 21, 0, GLOW);
      a.chain(11, 14, -5, FENCE);
      a.s(11, 13, -5, GLOW);
      // doors
      a.f(-7, 1, 4, -5, 3, 9, 0);
      a.f(-7, 1, 6, -7, 3, 6, SPRUCELOG);
      a.f(-5, 1, 6, -5, 3, 6, SPRUCELOG);
      a.f(-7, 4, 6, -5, 4, 7, SPRUCE.full);
      a.s(-6, 3, 6, SPRUCE.full);
      a.s(-6, 1, 6, b(64, 3));
      a.s(-6, 2, 6, b(64, 8));
      a.f(-8, 3, 7, -4, 3, 8, KEEP);
      a.s(-4, 3, 7, GLOW);
      for (int[] w : new int[][]{{-1, 3, 0}, {-12, 3, 0}, {-6, 10, 5}, {-1, 10, 0}, {-6, 10, -5}}) {
         a.f(w[0], w[1], w[2], w[0], w[1] + 1, w[2], PANE);
      }
      // rope bridge from the small cap to the big stem
      for (int x = 0; x <= 8; x++) {
         int y = 9 - (int)Math.round(1.6 * Math.sin(x / 8.0 * Math.PI));
         a.f(x, y, -3, x, y, -2, SPRUCE.slab);
         a.s(x, y, -4, SPRUCE.full);
         a.s(x, y, -1, SPRUCE.full);
         a.s(x, y + 1, -4, FENCE);
         a.s(x, y + 1, -1, FENCE);
      }
      a.f(-2, 8, -3, 0, 10, -2, 0);
      a.f(7, 10, -3, 10, 11, -2, 0);
      mushroom(a, -17, 9, 1, 5, 3.6, CAP, 2.6);
      mushroom(a, 14, 9, 1, 7, 4.2, CAPBROWN, 2);
      mushroom(a, 17, 5, 1, 3, 2.4, CAP, 2);
      mushroom(a, -15, -12, 1, 4, 3, CAPBROWN, 1.8);
      a.path(-6, 7, 2, 19, 2.4, a.mix(COBBLE, 1, MOSSY, 1, GRAVEL, 2));
      a.pond(4, 11, 3.6, 2.6, GRAVEL, true);
      a.wild(-23, -20, 23, 20, 44, b(39), b(40), b(38, 1));
   }

   static void elvenPavilion(Arch a) {
      a.plot(0, 0, 25, 22, GRASS);
      int white = a.mix(b(155), 8, wool(0), 1, SNOWBLOCK, 1);
      M leaf = BIRCH.body(BIRCH.full);
      a.pond(0, 0, 19, 15, a.mix(b(155), 1, GRASS, 2), true);
      a.disc(0, 0, 11, -2, 1, white);
      a.tube(0, 0, 11, 10, 1, 1, b(155, 1));
      a.disc(0, 0, 5, 1, 1, a.mix(b(155), 2, clay(3), 1));
      // ribs that rise like petals and meet at the top
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4 + Math.PI / 8, c = Math.cos(t), s = Math.sin(t);
         double px = c * 10, py = 2, pz = s * 10;
         for (int i = 1; i <= 24; i++) {
            double q = i / 24.0, r = 10 + 3.5 * Math.sin(q * Math.PI * 0.75) - 12.6 * Math.pow(q, 2.6), y = 2 + 25 * Math.pow(q, 0.92);
            a.line(px, py, pz, c * r, y, s * r, white);
            a.line(px - s * 0.7, py, pz + c * 0.7, c * r - s * 0.7, y, s * r + c * 0.7, white);
            px = c * r;
            py = y;
            pz = s * r;
         }
      }
      // leaf-shaped roof panels between ribs, two tiers
      for (int y = 14; y <= 27; y++) {
         double q = Math.pow((y - 2) / 25.0, 1 / 0.92), r = 10 + 3.5 * Math.sin(q * Math.PI * 0.75) - 12.6 * Math.pow(q, 2.6);
         a.over = false;
         a.tube(0, 0, r, r - 1.3, y, y, y == 14 || y == 20 ? leaf.full : a.mix(BIRCH.full, 5, b(24, 2), 1));
         a.over = true;
      }
      a.tube(0, 0, 13.6, 12, 13, 13, b(126, 10));
      a.f(0, 27, 0, 0, 34, 0, b(155, 2));
      a.ball(0, 35, 0, 1.4, 1.8, 1.4, 0, 33, GLOW);
      a.f(0, 37, 0, 0, 40, 0, b(155, 2));
      // central tree of light
      a.disc(0, 0, 2.6, 1, 1, GRASS);
      a.tube(0, 0, 3.4, 2.4, 2, 2, b(44, 7));
      a.oak(0, 2, 0, 6, BIRCHLOG, a.mix(BIRCHLEAF, 5, GLOW, 1));
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         int x = (int)Math.round(Math.cos(t) * 7), z = (int)Math.round(Math.sin(t) * 7);
         if (k % 2 == 1) {
            a.s(x, 2, z, st(QTZ, x > 0 ? E : W));
         }
      }
      // slender bridges
      for (int d : new int[]{S, N}) {
         a.at(0, 0, 0, d, () -> {
            for (int z = 10; z <= 21; z++) {
               int y = 1 + (int)Math.round(2.2 * Math.sin((z - 10) / 11.0 * Math.PI));
               a.f(-1, y, z, 1, y, z, white);
               a.s(-2, y, z, b(155));
               a.s(2, y, z, b(155));
               a.s(-2, y + 1, z, z % 3 == 0 ? b(155, 1) : b(44, 7));
               a.s(2, y + 1, z, z % 3 == 0 ? b(155, 1) : b(44, 7));
               if (z % 6 == 3) {
                  a.s(-2, y + 2, z, GLOW);
                  a.s(2, y + 2, z, GLOW);
               }
            }
            a.f(-1, 2, 9, 1, 4, 11, 0);
         });
      }
      a.sakura(-21, 1, -5, 7);
      a.birch(21, 1, 7, 9);
      a.birch(19, 1, -11, 8);
      a.willow(-19, 1, 11, 6);
      a.wild(-26, -23, 26, 23, 40, b(38, 1), b(38, 3), b(38, 8), b(38, 6));
   }

   static void dwarfGate(Arch a) {
      int rock = a.mix(STONE, 9, COBBLE, 2, b(1), 1);
      for (int x = -30; x <= 30; x++) {
         for (int z = -24; z <= 20; z++) {
            double h = z > 2 ? a.noise(x * 0.2, z * 0.2) * 1.4 - 0.6 + Math.max(0, Math.abs(x) - 17) * 0.9
               : 40 - Math.abs(x) * 0.85 - Math.max(0, -z - 6) * 0.75 + (a.noise(x * 0.13, z * 0.13) - 0.5) * 16;
            int top = (int)Math.round(Math.max(0, h));
            a.f(x, -1, z, x, top, z, rock);
            if (z > 2 && top < 5) {
               a.s(x, top, z, a.mix(GRASS, 3, GRAVEL, 1, STONE, 1));
            }
         }
      }
      int cut = a.mix(SBRICK, 5, SMOOTH, 1);
      a.f(-16, 0, 0, 16, 0, 14, a.mix(SBRICK, 3, STONE, 2));
      a.f(-16, 1, 3, 16, 30, 20, KEEP);
      a.f(-13, 1, -1, 13, 26, 2, cut);
      a.f(-14, 1, 3, 14, 34, 3, 0);
      // stepped portal
      for (int i = 0; i < 4; i++) {
         int w = 6 - i, h = 15 - i;
         a.f(-w, 1, 2 - i, w, h, 2 - i, i % 2 == 0 ? NBRICK : SBCHISEL);
         a.f(-w + 1, 1, 2 - i, w - 1, h - 1, 2 - i, 0);
         a.s(-w + 1, h - 1, 2 - i, su(SBR, W));
         a.s(w - 1, h - 1, 2 - i, su(SBR, E));
      }
      a.f(-2, 1, -2, 2, 11, -2, IRON);
      a.f(0, 1, -2, 0, 11, -2, NBRICK);
      for (int y = 2; y <= 10; y += 4) {
         a.f(-2, y, -2, -1, y, -2, GOLD);
         a.f(1, y, -2, 2, y, -2, GOLD);
      }
      a.f(-1, 1, -2, 1, 4, -2, 0);
      // guardians
      for (int s : new int[]{-1, 1}) {
         int x = s * 10;
         a.f(x - 3, 1, 2, x + 3, 3, 7, SBRICK);
         a.f(x - 2, 4, 3, x - 1, 8, 5, SMOOTH);
         a.f(x + 1, 4, 3, x + 2, 8, 5, SMOOTH);
         a.f(x - 3, 9, 3, x + 3, 16, 6, SMOOTH);
         a.f(x - 3, 10, 6, x + 3, 10, 6, GOLD);
         a.f(x - 4, 14, 3, x + 4, 17, 5, IRON);
         a.f(x - 5, 11, 4, x - 4, 15, 6, SMOOTH);
         a.f(x + 4, 11, 4, x + 5, 15, 6, SMOOTH);
         a.f(x - 2, 17, 3, x + 2, 21, 6, SMOOTH);
         a.f(x - 2, 12, 7, x + 2, 18, 7, SBRICK);
         a.f(x - 1, 9, 7, x + 1, 11, 7, SBRICK);
         a.s(x - 1, 19, 6, GLOW);
         a.s(x + 1, 19, 6, GLOW);
         a.f(x - 2, 20, 7, x + 2, 22, 7, IRON);
         a.f(x - 3, 21, 3, x + 3, 22, 6, IRON);
         a.f(x, 23, 4, x, 24, 5, GOLD);
         a.f(x, 2, 8, x, 12, 8, SPRUCELOG);
         a.f(x - 2, 11, 8, x + 2, 14, 8, IRON);
         a.f(x - s * 5, 1, 12, x - s * 5, 3, 12, SBRICK);
         a.s(x - s * 5, 4, 12, b(87));
         a.s(x - s * 5, 5, 12, GLOW);
      }
      a.wheel(0, 21, 2, 3.4, -1, NBRICK);
      a.wheel(0, 21, 3, 3.4, 2.4, GOLD);
      a.f(0, 19, 3, 0, 23, 3, IRON);
      a.f(-1, 22, 3, 1, 23, 3, IRON);
      a.f(-14, 27, -1, 14, 27, 3, SBCHISEL);
      a.f(-14, 28, 3, 14, 28, 3, b(44, 5));
      // hall in the mountain
      a.f(-9, 1, -20, 9, 14, -3, KEEP);
      a.f(-8, 1, -19, 8, 13, -3, 0);
      a.f(-8, 0, -19, 8, 0, -3, a.mix(SMOOTH, 3, SBRICK, 1));
      a.f(-1, 0, -18, 1, 0, 14, NBRICK);
      for (int z = -17; z <= -4; z += 4) {
         for (int x : new int[]{-5, 5}) {
            a.f(x, 1, z, x, 13, z, SBCHISEL);
            for (int d = 0; d < 4; d++) {
               a.s(x + DX[d], 1, z + DZ[d], st(SBR, OPP[d]));
               a.s(x + DX[d], 12, z + DZ[d], su(SBR, OPP[d]));
            }
            a.s(x > 0 ? 4 : -4, 6, z, GLOW);
         }
         a.lamp(0, 14, z, 3);
      }
      a.f(-2, 1, -19, 2, 1, -17, SBRICK);
      a.f(0, 2, -18, 0, 2, -18, st(QTZ, N));
      a.f(-1, 2, -19, 1, 5, -19, GOLD);
      a.f(-8, 1, -16, -7, 1, -8, b(54, 5));
      a.f(-8, 1, -16, -8, 1, -8, 0);
      a.f(7, 1, -13, 8, 2, -10, GOLD);
      a.f(8, 3, -12, 8, 3, -11, GOLD);
      a.spruce(-22, 5, 12, 11, false);
      a.spruce(23, 6, 9, 9, false);
      a.wild(-30, 3, 30, 20, 20, b(38, 3));
   }

   static void airship(Arch a) {
      int skin = a.mix(wool(0), 6, clay(0), 1), wood = a.mix(SPRUCE.full, 5, DARK.full, 1);
      // envelope
      for (int z = -27; z <= 27; z++) {
         double r = 9.2 * Math.pow(Math.max(0, 1 - Math.pow(Math.abs(z) / 28.0, 2.6)), 0.55);
         for (int x = -10; x <= 10; x++) {
            for (int y = -10; y <= 10; y++) {
               double d = Math.hypot(x, y * 1.06);
               if (d <= r && d > r - (Math.abs(z) > 21 ? 3 : 1.5)) {
                  double t = Math.atan2(y, x);
                  a.s(x, 28 + y, z, z % 9 == 0 ? NBRICK : Math.abs(Math.sin(t * 4)) < 0.12 ? NBRICK : Math.abs(z) > 22 ? clay(14) : Math.abs(y) < 2 ? clay(14) : skin);
               }
            }
         }
      }
      a.f(0, 27, 28, 0, 29, 29, GOLD);
      for (int d = 0; d < 4; d++) {
         int dx = d == 0 ? 1 : d == 1 ? -1 : 0, dy = d == 2 ? 1 : d == 3 ? -1 : 0;
         for (int i = 3; i <= 11; i++) {
            for (int z = -27; z <= -17 - i / 3; z++) {
               if (z >= -28 + i / 4) {
                  a.s(dx * i, 28 + dy * i, z, i == 11 ? NBRICK : clay(14));
               }
            }
         }
      }
      // gondola: a wooden hull
      for (int z = -15; z <= 16; z++) {
         double w = z > 6 ? 4.2 * Math.sqrt(Math.max(0, 1 - Math.pow((z - 6) / 10.5, 2))) : z < -12 ? 3.4 : 4.2;
         for (int y = 5; y <= 10; y++) {
            int r = (int)Math.round(w * Math.min(1, 0.35 + (y - 5) * 0.2));
            a.f(-r, y, z, r, y, z, 0);
            if (y == 5 || y == 8 || z == -15) {
               a.f(-r, y, z, r, y, z, y == 8 ? SPRUCE.full : wood);
            }
            int side = y == 10 ? FENCE : y == 8 ? NBRICK : wood;
            a.s(-r, y, z, side);
            a.s(r, y, z, side);
         }
      }
      a.f(-3, 9, -14, 3, 12, -7, wood);
      a.f(-2, 9, -13, 2, 12, -8, 0);
      a.f(-4, 13, -15, 4, 13, -6, DARK.slab);
      a.f(-2, 10, -7, 2, 11, -7, PANE);
      a.s(0, 9, -7, b(64, 3));
      a.s(0, 10, -7, b(64, 8));
      a.s(0, 11, -7, wood);
      for (int z = -12; z <= -9; z += 3) {
         a.f(-3, 10, z, -3, 11, z + 1, PANE);
         a.f(3, 10, z, 3, 11, z + 1, PANE);
      }
      a.room(-2, -13, 2, -8, 9, "study", 14);
      a.room(-2, -13, 2, 6, 6, "store", -1);
      a.s(0, 12, -10, GLOW);
      a.s(0, 7, 0, GLOW);
      a.f(0, 9, 11, 0, 9, 11, FENCE);
      a.wheel(0, 11, 12, 1.5, 0.5, SPRUCE.full);
      a.f(0, 9, 12, 0, 10, 12, FENCE);
      for (int z = -14; z <= 12; z += 5) {
         int w = z > 9 ? 3 : 4;
         a.line(-w, 11, z, -5, 21, z, BARS);
         a.line(w, 11, z, 5, 21, z, BARS);
      }
      // burner and engines
      a.f(-1, 9, 0, 1, 10, 2, IRON);
      a.f(0, 11, 1, 0, 13, 1, GOLD);
      a.s(0, 14, 1, GLOW);
      a.f(0, 15, 1, 0, 19, 1, BARS);
      for (int s : new int[]{-1, 1}) {
         a.f(s * 5, 7, -9, s * 7, 7, -9, IRON);
         a.f(s * 7, 6, -12, s * 9, 8, -7, NBRICK);
         a.f(s * 7, 7, -6, s * 9, 7, -6, GOLD);
         a.wheel(s * 8, 7, -13, 1.4, -1, IRON);
         for (int k = 0; k < 4; k++) {
            double t = k * Math.PI / 2 + 0.4;
            a.line(s * 8, 7, -14, s * 8 + Math.cos(t) * 4, 7 + Math.sin(t) * 4, -14, SPRUCE.full);
         }
         a.f(s * 8, 9, -9, s * 8, 10, -9, IRON);
         a.f(s * 5, 8, 4, s * 5, 8, 4, GLOW);
      }
      a.f(0, 5, 17, 0, 9, 17, GOLD);
      // mooring mast so that the ship does not hang in the air
      a.plot(0, 2, 12, 14, GRASS);
      a.f(-3, 0, -1, 3, 0, 5, SBRICK);
      for (int x : new int[]{-2, 2}) {
         for (int z : new int[]{0, 4}) {
            a.f(x, 1, z, x, 4, z, SPRUCELOG);
         }
      }
      a.f(-3, 4, -1, 3, 4, 5, SPRUCE.full);
      a.f(3, 1, 2, 3, 4, 2, 0);
      a.f(3, 1, 2, 3, 9, 2, b(65, 5));
      a.f(-8, 1, 8, -6, 2, 9, b(54, 3));
      a.f(-8, 1, 8, -6, 2, 8, SPRUCE.full);
      a.wild(-13, -13, 13, 17, 26);
   }

   static void clockWorkshop(Arch a) {
      ArchTown.street(a, -18, -16, 18, 17, 0);
      int brass = a.mix(clay(4), 5, clay(1), 1);
      Skin low = new Skin(NBRICK, NBRICK, BRICK, SBRICK).win(PANE, 3, 3, 1, 4).sill(b(44, 4)).head(BRK);
      a.f(-13, 1, -11, 7, 1, 9, SBRICK);
      a.storey(-13, -11, 7, 9, 2, 6, low);
      a.f(-12, 8, -10, 6, 8, 8, SPRUCE.full);
      a.ring(-13, 8, -11, 7, 9, NET, true, true);
      a.f(-13, 8, -11, 7, 8, 9, KEEP);
      a.storey(-13, -11, 7, 9, 9, 5, low);
      a.f(-11, 14, -9, 5, 14, 7, SPRUCE.full);
      a.gable(-13, -11, 7, 9, 14, 1, 1, "h1", NET.body(clay(9)), SBR, BRICK);
      a.f(-9, 14, -7, 3, 14, 5, SPRUCE.full);
      // glazed saw lights
      for (int x = -9; x <= 3; x += 6) {
         a.dormer(x, 16, 9, S, 5, 4, 5, NBRICK, PANE, NET);
      }
      // clock tower
      ArchHomes.box(a, 6, -3, 14, 5, 1, 27, BRICK);
      for (int x : new int[]{6, 14}) {
         for (int z : new int[]{-3, 5}) {
            a.f(x, 1, z, x, 28, z, NBRICK);
         }
      }
      for (int y : new int[]{8, 14, 19}) {
         a.f(7, y, -2, 13, y, 4, SPRUCE.full);
         a.ring(6, y, -3, 14, 5, NET, true, true);
      }
      for (int d : new int[]{S, E, N}) {
         a.at(10, 0, 1, d, () -> {
            a.wheel(0, 23, 4, 3.6, -1, b(155));
            a.wheel(0, 23, 5, 4.3, 3.4, GOLD);
            a.line(0, 23, 5, 0, 26, 5, NFENCE);
            a.line(0, 23, 5, 2, 23, 5, NFENCE);
            a.f(-1, 10, 4, 1, 12, 4, PANE);
            a.f(-1, 16, 4, 1, 17, 4, PANE);
         });
      }
      a.ring(5, 28, -4, 15, 6, NET, true, true);
      a.f(5, 28, -4, 15, 28, 6, NBRICK);
      a.hip(6, -3, 14, 5, 29, 1, "1h22", NET.body(clay(9)), 0);
      int top = 45;
      while (a.air(10, top - 1, 1)) {
         top--;
      }
      a.f(10, top, 1, 10, top + 4, 1, NFENCE);
      a.ball(10, top + 5, 1, 1.4, 1.4, 1.4, 0, top + 4, GOLD);
      a.door(10, 2, 5, S, 1, 71, NBRICK, null);
      a.f(9, 1, 6, 11, 1, 6, st(SBR, N));
      a.f(10, 1, 5, 10, 1, 5, SBRICK);
      // gears on the wall, pipes, boiler with stacks
      gear(a, -13, 11, 0, W, 4, brass);
      gear(a, -13, 6, 5, W, 2.6, IRON);
      gear(a, -13, 5, -5, W, 3, GOLD);
      for (int z : new int[]{-7, -3}) {
         a.f(-17, 1, z - 1, -14, 4, z + 1, NBRICK);
         a.disc(-16, z, 1.2, 4, 24, z == -7 ? BRICK : IRON);
         a.tube(-16, z, 1.9, 0.6, 24, 25, NBRICK);
         a.f(-16, 25, z, -16, 25, z, 0);
         a.f(-14, 12, z, -14, 12, z, GOLD);
      }
      a.f(-17, 2, -9, -14, 2, -9, GLOW);
      a.f(-17, 1, -10, -14, 4, -9, KEEP);
      a.f(-14, 10, 9, -14, 10, 9, IRON);
      a.f(8, 6, 8, 8, 6, 8, KEEP);
      // workshop door, crane beam
      a.f(-6, 2, 8, -2, 6, 9, 0);
      a.f(-6, 6, 9, -2, 6, 9, NBRICK);
      a.f(-7, 1, 10, -1, 1, 11, st(SBR, N));
      a.f(-7, 1, 10, -1, 1, 10, SBRICK);
      a.f(-4, 13, 10, -4, 13, 14, NBRICK);
      a.f(-4, 7, 13, -4, 12, 13, NFENCE);
      a.f(-5, 5, 12, -3, 6, 14, SPRUCE.full);
      a.room(-11, -9, 4, 6, 2, "work", -1);
      a.room(-11, -9, 5, 7, 9, "study", 1);
      a.flight(2, 2, 3, N, 6, 2, SPRUCE);
      a.f(6, 2, 0, 6, 4, 1, 0);
      a.f(5, 2, 0, 5, 4, 1, 0);
      a.f(7, 2, -2, 7, 19, -2, b(65, 3));
      for (int y : new int[]{7, 13, 18}) {
         a.s(10, y, 1, GLOW);
      }
      a.f(10, 20, 1, 10, 25, 1, IRON);
      for (int x : new int[]{-8, 0}) {
         a.lamp(x, 8, -3, 1);
         a.lamp(x, 14, -1, 0);
      }
      a.lantern(-10, 1, 14, NFENCE, 3);
      a.lantern(4, 1, 14, NFENCE, 3);
   }

   private static void gear(Arch a, int x, int y, int z, int dir, double r, int block) {
      a.at(x, y, z, dir, () -> {
         a.wheel(0, 0, 1, r, r - 1.3, block);
         a.wheel(0, 0, 1, 1, -1, block);
         for (int k = 0; k < 8; k++) {
            double t = k * Math.PI / 4;
            a.s((int)Math.round(Math.cos(t) * (r + 1)), (int)Math.round(Math.sin(t) * (r + 1)), 1, block);
            if (k % 2 == 0) {
               a.line(0, 0, 1, Math.cos(t) * r, Math.sin(t) * r, 1, block);
            }
         }
         a.s(0, 0, 0, NBRICK);
      });
   }

   /** House on four mechanical legs. */
   static void walkingHouse(Arch a) {
      a.plot(0, 0, 23, 21, a.patch(GRASS, DIRT, 25));
      int metal = a.mix(IRON, 1, b(43, 8), 7, clay(9), 1);
      int[][] leg = {{-1, 1, 13, 13}, {1, 1, 15, 9}, {-1, -1, 15, -8}, {1, -1, 12, -13}};
      for (int[] l : leg) {
         int hx = l[0] * 6, hz = l[1] * 5, kx = l[0] * 13, kz = l[1] * 9, fx = l[0] * l[2], fz = l[3];
         for (int o = 0; o < 2; o++) {
            a.line(hx, 11 + o, hz, kx, 16 + o, kz, metal);
            a.line(hx + l[0] * o, 11, hz, kx + l[0] * o, 16, kz, metal);
            a.line(kx + l[0] * o, 16, kz, fx + l[0] * o, 2, fz, metal);
            a.line(kx, 16, kz + l[1] * o, fx, 2, fz + l[1] * o, metal);
         }
         a.ball(kx, 16, kz, 1.8, 1.8, 1.8, 0, 10, GOLD);
         a.f(fx - 2, 1, fz - 2, fx + 2, 1, fz + 2, NBRICK);
         a.f(fx - 1, 2, fz - 1, fx + 1, 2, fz + 1, metal);
         a.line(hx, 9, hz, (hx + kx) / 2.0, 13, (hz + kz) / 2.0, BARS);
      }
      // chassis
      a.f(-7, 10, -8, 7, 11, 8, NBRICK);
      a.f(-6, 12, -7, 6, 12, 7, metal);
      a.f(-4, 8, -5, 4, 9, 5, metal);
      a.f(-2, 7, -2, 2, 7, 2, GLOW);
      a.ball(0, 7, 0, 2, 1.4, 2, 0, 5, GOLD);
      for (int d : new int[]{E, W}) {
         gear(a, d == E ? 7 : -7, 10, 0, d, 2.4, GOLD);
      }
      a.f(-9, 12, -10, 9, 12, 11, a.mix(SPRUCE.full, 5, DARK.full, 1));
      a.f(-9, 13, -10, 9, 13, 11, KEEP);
      a.over = false;
      a.walls(-9, 13, -10, 9, 13, 11, FENCE);
      a.over = true;
      // crooked house
      Skin k = new Skin(DARKLOG, DARKLOG, a.mix(clay(0), 6, wool(0), 1), 0).win(PANE, 2, 2, 1, 4).sill(b(134));
      a.storey(-7, -8, 5, 6, 13, 4, k);
      a.f(-6, 17, -7, 4, 17, 5, SPRUCE.full);
      a.walls(-8, 17, -9, 6, 17, 7, axis(DARKLOG, true));
      a.f(-7, 17, -8, 5, 17, 6, SPRUCE.full);
      a.storey(-8, -9, 6, 7, 18, 4, k);
      a.f(-7, 22, -8, 5, 22, 6, SPRUCE.full);
      a.gableZ(-8, -9, 6, 7, 22, 1, 1, "1h2", SBR.body(clay(13)), DARK, clay(0));
      ArchHomes.box(a, 4, -6, 9, -1, 17, 12, a.mix(SPRUCE.full, 4, DARK.full, 1));
      a.f(5, 17, -5, 8, 17, -2, SPRUCE.full);
      a.f(5, 23, -5, 8, 23, -2, SPRUCE.full);
      a.hip(4, -6, 9, -1, 29, 1, "2", SBR.body(clay(13)), 0);
      a.window(9, 19, -4, E, 2, 2, PANE, SPRUCE, b(134));
      a.window(9, 25, -4, E, 2, 2, PANE, SPRUCE, b(134));
      a.f(4, 18, -4, 6, 20, -3, 0);
      a.line(9, 16, -5, 7, 12, -5, SPRUCELOG);
      a.line(9, 16, -2, 7, 12, -2, SPRUCELOG);
      a.dormer(-1, 24, 7, S, 1, 1, 1, clay(0), PANE, SBR);
      a.door(-1, 13, 6, S, 1, 64, DARKLOG, null);
      a.chimney(-9, -4, 12, 31, BRICK, BRK);
      a.f(-6, 13, 9, -6, 22, 9, KEEP);
      {
         int z = -11;
         a.f(-3, 12, z, -1, 14, z, NBRICK);
         a.disc(-2, z, 1.2, 15, 21, IRON);
         a.f(-2, 21, z, -2, 21, z, 0);
      }
      a.room(-5, -6, 3, 4, 13, "living", 14);
      a.room(-6, -7, 3, 5, 18, "bed", 11);
      a.room(5, -5, 8, -2, 18, "library", -1);
      a.flight(-5, 13, 3, N, 5, 1, SPRUCE);
      a.lamp(-1, 17, 0, 0);
      a.lamp(-1, 22, 0, 0);
      a.s(6, 22, -3, GLOW);
      a.f(8, 1, 11, 8, 12, 11, 0);
      a.f(8, 1, 11, 8, 12, 11, b(65, 3));
      a.f(8, 1, 10, 8, 11, 10, SPRUCELOG);
      a.s(8, 13, 11, 0);
      a.lantern(-9, 13, 11, FENCE, 1);
      a.lantern(4, 13, 11, FENCE, 1);
      a.wild(-24, -22, 24, 22, 30, b(38, 3), b(37));
      a.rock(-8, 0, 16, 1.6, STONE);
      a.oak(-17, 1, 1, 5, OAKLOG, OAKLEAF);
   }

   static void rocketPad(Arch a) {
      int beton = a.mix(b(43, 8), 8, b(43), 1, STONE, 1), white = a.mix(b(155), 6, IRON, 1), black = wool(15);
      a.f(-20, 0, -18, 20, 0, 20, beton);
      a.disc(0, 0, 11, 1, 2, a.mix(SBRICK, 3, STONE, 1));
      a.disc(0, 0, 4, 1, 2, 0);
      a.tube(0, 0, 11, 10, 2, 2, clay(4));
      for (int d = 0; d < 4; d++) {
         a.at(0, 0, 0, d, () -> {
            a.f(-1, 1, 6, 1, 1, 12, 0);
            a.f(-4, 3, 4, -4, 7, 4, IRON);
         });
      }
      // rocket
      for (int k = 0; k < 4; k++) {
         int ex = k < 2 ? k * 4 - 2 : 0, ez = k < 2 ? 0 : k * 4 - 10;
         a.spire(ex, ez, 3, new double[]{1.7, 1.4, 1, 0.8}, NET);
      }
      for (int y = 6; y <= 62; y++) {
         double r = y < 38 ? 4.4 : y < 41 ? 4.4 - (y - 37) * 0.35 : y < 53 ? 3.4 : 3.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 53) / 10.0, 2)));
         a.tube(0, 0, r, r - 1.4, y, y, y == 38 || y == 22 || y == 7 ? black : y > 59 ? NBRICK : white);
         a.disc(0, 0, r - 1.4, y, y, y % 8 == 6 ? IRON : 0);
         if (y > 25 && y < 35) {
            a.s(4, y, 0, y % 3 == 0 ? black : wool(14));
            a.s(0, y, 4, wool(14));
            a.s(0, y, -4, wool(14));
            a.s(-4, y, 0, wool(14));
         }
      }
      for (int d = 0; d < 4; d++) {
         a.at(0, 0, 0, d, () -> {
            for (int i = 0; i < 5; i++) {
               a.f(0, 6 + i / 2, 4 + i, 0, 15 - i * 2, 4 + i, black);
            }
            a.f(0, 48, 3, 0, 49, 3, glass(3));
            a.f(0, 56, 3, 0, 56, 3, glass(3));
         });
         double t = d * Math.PI / 2 + Math.PI / 4;
         int bx = (int)Math.round(Math.cos(t) * 5.6), bz = (int)Math.round(Math.sin(t) * 5.6);
         a.disc(bx, bz, 1.6, 5, 27, white);
         a.spire(bx, bz, 28, new double[]{1.6, 1.2, 0.6, 0.5}, NET);
         a.spire(bx, bz, 3, new double[]{1.4, 1}, NET);
      }
      a.f(-1, 47, -1, 1, 47, 1, IRON);
      a.f(0, 6, 0, 0, 55, 0, b(43, 8));
      a.f(1, 7, 0, 1, 55, 0, b(65, 5));
      a.s(-1, 48, 0, GLOW);
      a.s(-1, 57, 0, GLOW);
      a.disc(0, 0, 1.9, 54, 54, IRON);
      a.f(1, 54, 0, 1, 54, 0, b(65, 5));
      // service tower
      int red = clay(14);
      for (int x : new int[]{-17, -12}) {
         for (int z : new int[]{-3, 3}) {
            a.f(x, 1, z, x, 56, z, red);
         }
      }
      for (int y = 4; y <= 56; y += 6) {
         a.f(-17, y, -3, -12, y, 3, KEEP);
         a.walls(-17, y, -3, -12, y, 3, red);
         a.f(-16, y, -2, -13, y, 2, b(44, 8));
         a.f(-15, y, 0, -15, y, 0, 0);
         if (y < 56) {
            for (int z : new int[]{-3, 3}) {
               a.line(-16, y + 1, z, -13, y + 5, z, BARS);
            }
            a.line(-17, y + 1, -2, -17, y + 5, 2, BARS);
            a.s(-12, y + 1, 0, GLOW);
         }
      }
      a.f(-16, 1, 0, -16, 56, 0, b(43, 8));
      a.f(-15, 1, 0, -15, 56, 0, b(65, 5));
      a.f(-12, 1, -2, -12, 3, 2, KEEP);
      for (int y : new int[]{22, 46}) {
         int r = y == 22 ? 5 : 4;
         a.f(-12, y, -1, -r, y, 1, b(43, 8));
         a.f(-12, y + 1, -1, -r, y + 1, -1, BARS);
         a.f(-12, y + 1, 1, -r, y + 1, 1, BARS);
         a.f(-12, y - 1, 0, -r - 1, y - 1, 0, red);
         a.f(-12, y + 1, 0, -12, y + 3, 0, 0);
      }
      a.f(-4, 47, 0, -2, 48, 0, 0);
      a.f(-15, 57, 0, -15, 66, 0, BARS);
      a.s(-15, 67, 0, REDSTONE);
      // tanks and bunker
      for (int z : new int[]{-12, -6}) {
         a.f(12, 1, z, 12, 2, z, IRON);
         a.f(17, 1, z, 17, 2, z, IRON);
         a.ball(14.5, 5, z, 3.8, 2.6, 2.6, 0, 1, z == -12 ? wool(0) : clay(3));
         a.line(12, 3, z, 9, 2, z / 2, IRON);
      }
      a.f(10, 1, 12, 18, 4, 18, beton);
      a.f(11, 1, 13, 17, 3, 17, 0);
      a.f(11, 2, 12, 17, 2, 12, glass(7));
      a.f(9, 5, 11, 19, 5, 19, b(44));
      a.f(10, 1, 15, 10, 2, 15, 0);
      a.s(10, 1, 15, b(71, 0));
      a.s(10, 2, 15, b(71, 8));
      a.room(11, 13, 17, 17, 1, "lab", 11);
      a.s(14, 4, 15, GLOW);
      a.f(14, 6, 15, 14, 9, 15, IRON);
      a.ball(14, 11, 15, 2.6, 1.6, 2.6, 1, 11, wool(0));
      for (int[] c : new int[][]{{-18, 18}, {18, 4}, {-18, -16}, {6, -16}}) {
         a.f(c[0], 1, c[1], c[0], 8, c[1], IRON);
         a.f(c[0] - 1, 9, c[1], c[0] + 1, 9, c[1], GLOW);
      }
      a.f(-3, 0, 12, 3, 0, 20, STONE);
      a.f(0, 0, 13, 0, 0, 19, clay(4));
   }

   static void marsBase(Arch a) {
      int red = a.mix(HARDCLAY, 5, clay(1), 4, b(12, 1), 3);
      for (int x = -32; x <= 32; x++) {
         for (int z = -26; z <= 26; z++) {
            double d = Math.hypot(x / 31.0, z / 25.0);
            if (d + a.noise(x * 0.2, z * 0.2) * 0.12 < 1.02) {
               double crater = Math.hypot(x - 20, z - 14), h = a.noise(x * 0.09, z * 0.09) * 3 - 1.5;
               h = crater < 5 ? -1 : crater < 7.5 ? 2 : Math.hypot(x, z) < 24 ? 0 : h;
               int top = (int)Math.round(h);
               a.f(x, -3, z, x, top, z, red);
            }
         }
      }
      int white = a.mix(b(155), 5, IRON, 1), grey = b(43, 8);
      // habitat domes
      int[][] dome = {{0, 0, 9}, {-17, 4, 6}, {13, -10, 6}, {-8, -16, 5}};
      for (int i = 0; i < 4; i++) {
         int x = dome[i][0], z = dome[i][1], r = dome[i][2];
         a.disc(x, z, r + 1, 0, 0, grey);
         a.disc(x, z, r, 1, r + 2, 0);
         a.tube(x, z, r + 0.4, r - 1, 1, 2, white);
         a.ball(x, 2, z, r + 0.4, r * 0.85, r + 0.4, 1.4, 3, i == 0 || i == 2 ? GLASS : white);
         for (int k = 0; k < 8; k++) {
            double t = k * Math.PI / 4 + Math.PI / 8;
            for (double q = 0.1; q < 1.57; q += 0.06) {
               a.s(x + (int)Math.round(Math.cos(t) * r * Math.cos(q)), 2 + (int)Math.round(r * 0.85 * Math.sin(q)), z + (int)Math.round(Math.sin(t) * r * Math.cos(q)), white);
            }
         }
         a.s(x, 1 + (int)Math.round(r * 0.85), z, GLOW);
      }
      a.disc(0, 0, 7.4, 0, 0, a.mix(grey, 3, b(155), 1));
      a.disc(0, 0, 3, 0, 0, GRASS);
      a.tube(0, 0, 3.8, 2.8, 1, 1, b(44, 7));
      a.oak(0, 1, 0, 4, OAKLOG, OAKLEAF);
      a.f(7, 0, -14, 18, 0, -6, KEEP);
      for (int x = 9; x <= 17; x++) {
         for (int z = -14; z <= -6; z++) {
            if (Math.hypot(x - 13, z + 10) < 4.6 && x != 13) {
               a.s(x, 0, z, x % 4 == 3 ? WATER : b(60, 7));
               if (x % 4 != 3) {
                  a.s(x, 1, z, x % 2 == 0 ? b(59, 7) : b(142, 7));
               }
            }
         }
      }
      a.room(-21, 1, -13, 7, 1, "bed", 3);
      a.room(-11, -19, -5, -13, 1, "lab", 11);
      for (int k = 0; k < 6; k++) {
         double t = k * Math.PI / 3;
         a.s((int)Math.round(Math.cos(t) * 6), 1, (int)Math.round(Math.sin(t) * 6), k % 2 == 0 ? b(58) : IRON);
      }
      // tunnels
      tunnel(a, -9, 2, -12, 3, white);
      tunnel(a, 6, -5, 10, -7, white);
      tunnel(a, -4, -8, -6, -12, white);
      tunnel(a, 0, 8, 0, 14, white);
      a.f(-2, 1, 14, 2, 4, 17, white);
      a.f(-1, 1, 14, 1, 3, 17, 0);
      a.f(-1, 0, 14, 1, 0, 18, grey);
      a.f(-1, 1, 17, 1, 3, 17, clay(1));
      a.s(0, 1, 17, b(71, 3));
      a.s(0, 2, 17, b(71, 8));
      a.f(-2, 1, 18, -2, 3, 18, KEEP);
      a.s(-2, 4, 17, GLOW);
      a.s(2, 4, 17, GLOW);
      // solar field
      for (int z = 11; z <= 19; z += 4) {
         for (int x = -22; x <= -8; x += 5) {
            a.f(x + 1, 1, z, x + 1, 1, z, IRON);
            a.f(x, 2, z - 1, x + 3, 2, z, b(151));
         }
      }
      // lander on its legs
      for (int s : new int[]{-1, 1}) {
         for (int q : new int[]{-1, 1}) {
            a.line(20 + s * 5, 0, 1 + q * 5, 20 + s * 2, 4, 1 + q * 2, IRON);
         }
      }
      a.disc(20, 1, 3.6, 4, 5, GOLD);
      a.tube(20, 1, 3, 1.8, 6, 12, white);
      a.disc(20, 1, 1.8, 6, 12, 0);
      a.ball(20, 12, 1, 3, 3.4, 3, 1.3, 13, white);
      a.disc(20, 1, 1.4, 3, 3, NBRICK);
      a.f(17, 6, 1, 17, 8, 1, 0);
      a.f(16, 1, 1, 16, 5, 1, b(65, 4));
      a.f(17, 1, 1, 17, 4, 1, IRON);
      a.f(20, 9, 4, 20, 10, 4, glass(3));
      a.s(20, 6, 1, GLOW);
      // rover and mast
      ArchModern.car(a, 8, 16, 0);
      a.f(-24, 0, -10, -24, 11, -10, IRON);
      a.ball(-24, 13, -10, 3, 1.8, 3, 1, 13, wool(0));
      a.f(-24, 12, -10, -24, 15, -10, IRON);
      a.s(-24, 16, -10, REDSTONE);
      a.rock(27, 1, -12, 2, red);
      a.rock(-27, 1, 9, 2.4, red);
      a.rock(4, 0, -23, 1.8, red);
   }

   private static void tunnel(Arch a, int x0, int z0, int x1, int z1, int wall) {
      int n = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
      boolean alongX = Math.abs(x1 - x0) > Math.abs(z1 - z0);
      for (int pass = 0; pass < 2; pass++) {
         for (int i = -2; i <= n + 2; i++) {
            int x = x0 + (int)Math.round((x1 - x0) * i / (double)n), z = z0 + (int)Math.round((z1 - z0) * i / (double)n), w = pass == 0 ? 2 : 1;
            int ax = alongX ? 0 : w, az = alongX ? w : 0;
            if (pass == 0) {
               a.f(x - ax, 0, z - az, x + ax, 4, z + az, i % 2 == 0 ? wall : GLASS);
               a.f(x - ax, 0, z - az, x + ax, 0, z + az, b(43, 8));
            } else {
               a.f(x - ax, 1, z - az, x + ax, 3, z + az, 0);
            }
         }
      }
   }

   static void observatory(Arch a) {
      int rock = a.mix(STONE, 7, COBBLE, 2, b(1), 1), white = a.mix(b(155), 6, wool(0), 1);
      for (int x = -24; x <= 24; x++) {
         for (int z = -22; z <= 22; z++) {
            double d = Math.hypot(x / 23.0, z / 21.0) + (a.noise(x * 0.15, z * 0.15) - 0.5) * 0.25;
            int h = (int)Math.round(d < 0.72 ? 8 : 8 - (d - 0.72) * 34);
            if (h >= -1) {
               a.f(x, -2, z, x, h, z, rock);
               if (d < 0.76 || a.noise(x * 0.3, z * 0.3) > 0.55) {
                  a.s(x, h, z, GRASS);
               }
            }
         }
      }
      a.disc(-2, -2, 11.6, 8, 9, SBRICK);
      a.tube(-2, -2, 10, 8.6, 10, 17, white);
      a.disc(-2, -2, 8.6, 10, 17, 0);
      a.disc(-2, -2, 8.6, 9, 9, a.mix(b(155), 1, clay(9), 1));
      for (int k = 0; k < 12; k++) {
         double t = k * Math.PI / 6;
         int x = -2 + (int)Math.round(Math.cos(t) * 10.4), z = -2 + (int)Math.round(Math.sin(t) * 10.4);
         a.f(x, 9, z, x, 17, z, b(155, 2));
         int wx = -2 + (int)Math.round(Math.cos(t + 0.26) * 9.4), wz = -2 + (int)Math.round(Math.sin(t + 0.26) * 9.4);
         a.f(wx, 12, wz, wx, 14, wz, PANE);
      }
      a.tube(-2, -2, 11.4, 8.4, 18, 18, b(155, 1));
      // dome with an open slit
      a.ball(-2, 18, -2, 10.4, 10.4, 10.4, 1.4, 19, clay(9));
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4 + Math.PI / 8;
         for (double q = 0.1; q < 1.5; q += 0.04) {
            a.s(-2 + (int)Math.round(Math.cos(t) * 10 * Math.cos(q)), 18 + (int)Math.round(10 * Math.sin(q)), -2 + (int)Math.round(Math.sin(t) * 10 * Math.cos(q)), b(43, 8));
         }
      }
      a.f(-3, 20, -1, -1, 30, 10, 0);
      a.f(-4, 20, 0, -4, 28, 10, KEEP);
      // telescope
      a.f(-4, 10, -4, 0, 12, 0, SBRICK);
      a.f(-2, 13, -2, -2, 16, -2, IRON);
      for (int o = -1; o <= 1; o++) {
         for (int p = 0; p < 3; p++) {
            a.line(-2 + o, 15 + p, -5, -2 + o, 25 + p, 6, o == 0 && p == 1 ? 0 : b(155));
         }
      }
      a.f(-3, 25, 6, -1, 27, 6, glass(3));
      a.f(-3, 16, -5, -1, 17, -5, GOLD);
      a.f(-2, 14, -5, -2, 14, -5, NBRICK);
      a.room(-8, -8, 4, 4, 10, "study", 11);
      for (int k = 0; k < 4; k++) {
         double t = k * Math.PI / 2 + Math.PI / 4;
         a.s(-2 + (int)Math.round(Math.cos(t) * 8), 16, -2 + (int)Math.round(Math.sin(t) * 8), GLOW);
      }
      a.door(-2, 10, 7, S, 2, 64, b(155, 2), null);
      a.f(-3, 10, 6, -2, 11, 6, 0);
      a.f(-4, 9, 9, 0, 9, 10, b(155));
      a.f(-4, 9, 11, 0, 9, 11, st(QTZ, N));
      // annex
      ArchHomes.box(a, 8, -7, 17, 1, 9, 5, white);
      a.f(9, 9, -6, 16, 9, 0, SPRUCE.full);
      a.parapet(8, -7, 17, 1, 14, b(43, 8), white, QTZ);
      a.window(10, 11, 1, S, 5, 2, PANE, null, b(156));
      a.window(17, 11, -4, E, 3, 2, PANE, null, b(156));
      a.f(6, 10, -4, 8, 12, -3, 0);
      a.room(9, -6, 16, 0, 10, "library", 11);
      a.lamp(12, 14, -3, 0);
      a.ball(14, 18, -4, 2.8, 1.8, 2.8, 1, 18, wool(0));
      a.f(14, 15, -4, 14, 19, -4, IRON);
      // serpentine path
      a.f(-3, 8, 12, -1, 8, 15, a.mix(GRAVEL, 2, COBBLE, 1));
      for (int z = 15; z <= 22; z++) {
         int h = 8;
         while (h > 0 && a.air(-2, h, z)) {
            h--;
         }
         a.f(-3, h, z, -1, h, z, st(COB, N));
         a.f(-3, h - 1, z, -1, h - 1, z, COBBLE);
      }
      a.spruce(-17, 9, 4, 9, false);
      a.spruce(-15, 9, 10, 7, false);
      a.spruce(8, 9, 10, 8, false);
      a.lantern(2, 9, 13, NFENCE, 2);
      a.wild(-24, -22, 24, 22, 36, b(38, 3), b(38, 8));
   }

   static void saucer(Arch a) {
      // crash furrow through a wheat field
      a.plot(0, 0, 27, 23, GRASS);
      a.f(-24, 0, 10, -6, 0, 19, b(60, 7));
      a.f(-24, 1, 10, -6, 1, 19, b(59, 7));
      for (int x = -26; x <= 26; x++) {
         for (int z = -22; z <= 22; z++) {
            double u = x * 0.8 + z * 0.3 + 6, v = Math.abs(z - x * 0.35);
            if (!a.air(x, 0, z) && u < 4 && v < 3.4) {
               a.f(x, 0, z, x, 2, z, 0);
               a.s(x, -1, z, a.mix(DIRT, 4, COAL, 1, GRAVEL, 1));
            } else if (!a.air(x, 0, z) && u < 6 && v < 5) {
               a.f(x, 1, z, x, 1, z, DIRT);
            }
         }
      }
      int hull = a.mix(IRON, 5, b(43, 8), 1), dark = clay(9);
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            double d = Math.hypot(x, z);
            if (d > 16.4) {
               continue;
            }
            // tilted disc: one edge dug in
            double base = 7 + x * 0.3 + z * 0.1;
            double half = 4.4 * Math.pow(Math.max(0, 1 - d / 16.6), 0.62);
            int y0 = (int)Math.round(base - half * 0.8), y1 = (int)Math.round(base + half);
            for (int y = y0; y <= y1; y++) {
               boolean shell = y == y0 || y == y1 || d > 14.6;
               a.s(x + 2, y, z, shell ? d > 15 ? Math.abs(Math.sin(Math.atan2(z, x) * 8)) < 0.35 ? GLOW : dark : Math.abs(d - 9) < 0.6 ? dark : hull : d < 13 && y == y0 + 1 ? b(155) : 0);
            }
            if (d < 5.4) {
               double top = Math.sqrt(30 - d * d);
               int yt = (int)Math.round(base + half * 0.7);
               for (int y = yt; y <= yt + top; y++) {
                  a.s(x + 2, y, z, y > yt + top - 1.4 || d > 4.4 ? glass(13) : 0);
               }
            }
         }
      }
      a.f(1, 9, -1, 3, 9, 1, dark);
      a.f(2, 10, 0, 2, 11, 0, REDSTONE);
      a.s(2, 12, 0, GLOW);
      for (int[] c : new int[][]{{-3, 4}, {7, 4}, {-3, -4}, {7, -4}}) {
         int y = 5;
         while (y < 16 && !a.air(c[0], y, c[1])) {
            y++;
         }
         a.f(c[0], y, c[1], c[0], y + 1, c[1], glass(5));
         a.s(c[0], y + 1, c[1], GLOW);
      }
      // ramp and landing leg
      for (int i = 0; i <= 8; i++) {
         a.f(10 + i, 7 - i, -1, 10 + i, 7 - i, 1, st(STN.body(SMOOTH), W));
         a.f(10 + i, 8 - i, -1, 10 + i, 11 - i, 1, 0);
      }
      a.line(11, 6, 9, 14, 1, 12, IRON);
      a.line(11, 6, -9, 14, 1, -12, IRON);
      a.f(13, 1, 11, 15, 1, 13, dark);
      a.f(13, 1, -13, 15, 1, -11, dark);
      // research camp
      for (int[] t : new int[][]{{20, 14, 1}, {21, -8, 13}}) {
         a.f(t[0] - 2, 1, t[1] - 2, t[0] + 2, 1, t[1] + 2, carpet(8));
         for (int i = 0; i < 3; i++) {
            a.f(t[0] - 3 + i, 1 + i, t[1] - 2, t[0] - 3 + i, 1 + i, t[1] + 2, wool(t[2]));
            a.f(t[0] + 3 - i, 1 + i, t[1] - 2, t[0] + 3 - i, 1 + i, t[1] + 2, wool(t[2]));
         }
         a.f(t[0], 4, t[1] - 2, t[0], 4, t[1] + 2, wool(t[2]));
      }
      a.f(17, 1, 17, 17, 6, 17, NFENCE);
      a.f(16, 7, 17, 18, 7, 17, GLOW);
      a.oak(-12, 1, -16, 7, OAKLOG, OAKLEAF);
      a.oak(12, 1, -18, 6, OAKLOG, OAKLEAF);
      a.spruce(-20, 1, -9, 9, false);
      a.wild(-28, -24, 28, 24, 30, b(37), b(38, 3));
   }
}
