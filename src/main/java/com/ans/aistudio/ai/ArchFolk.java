package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Folk architecture: Asia, Scandinavia, Ukraine and the countryside. */
final class ArchFolk {
   private ArchFolk() {
   }

   /** Low hipped roof whose corners sweep up. Returns nothing; the ridge is left to the caller. */
   private static void sweep(Arch a, int x0, int z0, int x1, int z1, int y, int over, String profile, M m, M trim) {
      a.hip(x0, z0, x1, z1, y, over, profile, m, 0);
      a.ring(x0 - over + 1, y - 1, z0 - over + 1, x1 + over - 1, z1 + over - 1, trim, true, true);
      int[] xs = {x0 - over, x1 + over}, zs = {z0 - over, z1 + over};
      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 2; j++) {
            int sx = i == 0 ? -1 : 1, sz = j == 0 ? -1 : 1;
            a.s(xs[i], y, zs[j], m.full);
            a.s(xs[i], y + 1, zs[j], m.slab);
            a.s(xs[i] + sx, y + 1, zs[j] + sz, m.slab);
            a.s(xs[i] + sx, y, zs[j], su(m, i == 0 ? E : W));
            a.s(xs[i], y, zs[j] + sz, su(m, j == 0 ? S : N));
            a.s(xs[i] + sx, y, zs[j] + sz, top(m));
         }
      }
   }

   /** Paper screens between dark posts, on all four sides. */
   private static void shoji(Arch a, int x0, int z0, int x1, int z1, int y, int h, int post, int paper) {
      a.f(x0, y, z0, x1, y + h - 1, z1, 0);
      for (int x = x0; x <= x1; x++) {
         for (int z : new int[]{z0, z1}) {
            a.f(x, y, z, x, y + h - 1, z, (x - x0) % 4 == 0 || x == x1 ? post : paper);
            if ((x - x0) % 4 != 0 && x != x1) {
               a.s(x, y, z, SPRUCE.full);
            }
         }
      }
      for (int z = z0; z <= z1; z++) {
         for (int x : new int[]{x0, x1}) {
            a.f(x, y, z, x, y + h - 1, z, (z - z0) % 4 == 0 || z == z1 ? post : paper);
            if ((z - z0) % 4 != 0 && z != z1) {
               a.s(x, y, z, SPRUCE.full);
            }
         }
      }
   }

   private static void stoneLantern(Arch a, int x, int y, int z) {
      a.s(x, y, z, SMOOTH);
      a.s(x, y + 1, z, WALL);
      a.s(x, y + 2, z, GLOW);
      a.s(x, y + 3, z, b(44, 5));
   }

   static void teaHouse(Arch a) {
      a.plot(0, 0, 25, 22, GRASS);
      a.pond(9, 9, 10, 7, a.mix(STONE, 2, GRAVEL, 2, MOSSY, 1), true);
      a.f(-14, 1, -12, 8, 1, 2, SPRUCE.full);
      for (int x = -14; x <= 8; x += 4) {
         for (int z : new int[]{-12, 2}) {
            a.f(x, -1, z, x, 0, z, COBBLE);
         }
      }
      a.f(-13, 0, -11, 7, 0, 1, COBBLE);
      shoji(a, -11, -9, 5, -1, 2, 4, DARKLOG, wool(0));
      a.f(-4, 2, -1, -2, 4, -1, 0);
      a.f(-4, 2, -9, -2, 4, -9, PANE);
      a.f(5, 3, -7, 5, 4, -5, PANE);
      for (int x = -14; x <= 8; x += 11) {
         a.f(x, 2, 2, x, 5, 2, DARKLOG);
         a.f(x, 2, -12, x, 5, -12, DARKLOG);
      }
      a.f(-10, 1, -8, 4, 1, -2, a.mix(b(170), 1, b(5, 2), 5));
      a.f(-14, 6, -12, 8, 6, 2, SPRUCE.full);
      sweep(a, -14, -12, 8, 2, 6, 2, "hh1h", SBR, DARK);
      a.f(-9, 9, -7, 3, 10, -3, wool(0));
      a.gable(-9, -8, 3, -2, 11, 1, 2, "h1", SBR, DARK, wool(0));
      a.f(-5, 2, -6, -2, 2, -4, su(DARK, N));
      for (int x = -5; x <= -2; x++) {
         a.s(x, 2, -7, carpet(14));
         a.s(x, 2, -3, carpet(14));
      }
      a.s(-4, 3, -5, b(140));
      a.f(-10, 2, -8, -10, 4, -5, b(47));
      a.f(2, 2, -8, 4, 2, -8, su(SPRUCE, N));
      a.s(3, 3, -8, b(140, 3));
      a.s(3, 2, -3, b(118));
      a.lamp(-7, 6, -5, 0);
      a.lamp(1, 6, -5, 0);
      a.f(-4, 0, 3, -2, 0, 3, COBBLE);
      a.f(-4, 1, 3, -2, 1, 3, st(SPRUCE, N));
      // stepping stones, arched bridge, garden
      a.path(-3, 4, -8, 21, 2.2, a.mix(GRAVEL, 2, STONE, 2, GRASS, 1));
      for (int x = 0; x <= 18; x++) {
         int y = (int)Math.round(2.6 * Math.sin(x / 18.0 * Math.PI));
         a.f(x, Math.max(0, y), 9, x, Math.max(0, y), 11, clay(14));
         a.s(x, Math.max(0, y) + 1, 8, FENCE);
         a.s(x, Math.max(0, y) + 1, 12, FENCE);
         a.s(x, Math.max(0, y), 8, clay(14));
         a.s(x, Math.max(0, y), 12, clay(14));
      }
      stoneLantern(a, -7, 1, 8);
      stoneLantern(a, 13, 1, -2);
      stoneLantern(a, -2, 1, 17);
      a.sakura(-17, 1, 9, 6);
      a.sakura(15, 1, -10, 6);
      a.sakura(20, 1, 13, 4);
      a.rock(18, 0, 3, 1.8, STONE);
      a.rock(3, 0, 16, 1.6, MOSSY);
      for (int k = 0; k < 12; k++) {
         a.f(-19 + k % 4, 1, -13 + k / 4 * 2, -19 + k % 4, 4 + k * 5 % 4, -13 + k / 4 * 2, b(83));
      }
      a.bush(-12, 1, 6, azalea(a));
      a.bush(12, 1, -6, OAKLEAF);
      a.wild(-26, -23, 26, 23, 30, b(38, 7), b(31, 2));
   }

   private static int azalea(Arch a) {
      return a.mix(OAKLEAF, 3, wool(6), 1);
   }

   static void toriiShrine(Arch a) {
      for (int x = -17; x <= 17; x++) {
         for (int z = -24; z <= 26; z++) {
            int h = z > 9 ? 0 : z > -3 ? (int)Math.round((9 - z) * 0.6) : 7;
            h -= (int)(Math.pow(Math.abs(x) / 17.0, 4) * 3 + a.noise(x * 0.3, z * 0.3) * (Math.abs(x) > 5 ? 2 : 0));
            a.f(x, -1, z, x, Math.max(0, h), z, a.mix(DIRT, 3, STONE, 1));
            a.s(x, Math.max(0, h), z, a.mix(GRASS, 5, PODZOL, 1));
         }
      }
      int red = clay(14);
      a.f(-2, 0, 10, 2, 0, 26, a.mix(STONE, 2, GRAVEL, 1, SMOOTH, 1));
      for (int i = 0; i < 12; i++) {
         int y = 1 + i * 7 / 12;
         a.f(-2, 0, 9 - i, 2, y - 1, 9 - i, STONE);
         a.f(-2, y - 1, 9 - i, 2, y, 9 - i, i % 12 * 7 % 12 < 7 ? st(COB, N) : KEEP);
         a.f(-3, 0, 9 - i, -3, y, 9 - i, COBBLE);
         a.f(3, 0, 9 - i, 3, y, 9 - i, COBBLE);
      }
      for (int[] t : new int[][]{{22, 0, 5}, {16, 0, 4}, {11, 0, 4}, {4, 3, 4}, {-1, 6, 4}}) {
         int y = t[1], z = t[0], w = t[2];
         for (int x : new int[]{-w, w}) {
            a.f(x, y, z, x, y, z, NBRICK);
            a.f(x, y + 1, z, x, y + 7, z, red);
         }
         a.f(-w - 1, y + 6, z, w + 1, y + 6, z, red);
         a.f(-w - 2, y + 8, z, w + 2, y + 8, z, red);
         a.f(-w - 2, y + 9, z, w + 2, y + 9, z, b(44, 6));
         a.s(-w - 3, y + 9, z, NBRICK);
         a.s(w + 3, y + 9, z, NBRICK);
         a.s(0, y + 7, z, GOLD);
      }
      // hall on the terrace
      a.f(-10, 7, -20, 10, 7, -5, a.mix(GRAVEL, 3, STONE, 1));
      a.f(-8, 8, -19, 8, 8, -9, SMOOTH);
      a.f(-7, 9, -18, 7, 9, -10, SPRUCE.full);
      shoji(a, -6, -17, 6, -11, 10, 5, clay(14), wool(0));
      a.f(-2, 10, -11, 2, 13, -11, 0);
      a.f(-2, 8, -8, 2, 8, -8, st(COB, N));
      a.f(-2, 9, -9, 2, 9, -9, st(SPRUCE, N));
      for (int x : new int[]{-7, -3, 3, 7}) {
         a.f(x, 9, -9, x, 14, -9, red);
      }
      a.f(-7, 14, -18, 7, 14, -9, SPRUCE.full);
      a.f(-7, 14, -9, 7, 14, -9, red);
      a.f(-2, 13, -9, 2, 13, -9, wool(0));
      sweep(a, -7, -18, 7, -9, 15, 2, "hh1", SBR.body(clay(9)), NET);
      a.gable(-5, -17, 5, -11, 18, 1, 1, "1h1", SBR.body(clay(9)), NET, wool(0));
      a.f(-2, 10, -16, 2, 10, -16, su(DARK, N));
      a.s(0, 11, -16, GOLD);
      a.s(-2, 11, -16, b(140));
      a.s(2, 11, -16, b(140));
      a.lamp(-4, 14, -14, 0);
      a.lamp(4, 14, -14, 0);
      for (int s : new int[]{-1, 1}) {
         stoneLantern(a, s * 6, 8, -6);
         stoneLantern(a, s * 5, 1, 19);
         a.sakura(s * 13, 7, -7, 5);
         a.spruce(s * 12, 1, 14 + s * 3, 9, false);
         a.spruce(s * 13, 6, -18, 8, false);
      }
      a.bush(10, 1, 8, OAKLEAF);
      a.bush(-9, 1, 21, OAKLEAF);
      a.wild(-17, -24, 17, 26, 30, b(38, 7));
   }

   static void japanCastle(Arch a) {
      a.plot(0, 0, 28, 27, GRASS);
      int base = a.mix(STONE, 4, COBBLE, 3, b(1), 1, MOSSY, 1), white = wool(0);
      for (int y = 1; y <= 9; y++) {
         int e = (int)Math.round(5 * Math.pow(1 - y / 9.0, 1.8));
         a.f(-13 - e, y, -11 - e, 13 + e, y, 11 + e, base);
      }
      int[][] f = {{13, 11, 10}, {10, 8, 17}, {7, 6, 24}, {5, 4, 31}};
      M roof = SBR.body(clay(9));
      for (int i = 0; i < 4; i++) {
         int x = f[i][0], z = f[i][1], y = f[i][2];
         a.f(-x, y - 1, -z, x, y - 1, z, SPRUCE.full);
         ArchHomes.box(a, -x, -z, x, z, y, 5, white);
         a.walls(-x, y, -z, x, y + 1, z, a.mix(DARK.full, 3, SPRUCE.full, 1));
         for (int k = -x; k <= x; k += Math.max(3, x / 2)) {
            for (int s : new int[]{-z, z}) {
               a.f(k, y, s, k, y + 4, s, DARKLOG);
            }
         }
         for (int k = -x + 2; k <= x - 3; k += 4) {
            a.f(k, y + 2, z, k + 1, y + 3, z, NFENCE);
            a.f(k, y + 2, -z, k + 1, y + 3, -z, NFENCE);
         }
         for (int k = -z + 2; k <= z - 3; k += 4) {
            a.f(x, y + 2, k, x, y + 3, k + 1, NFENCE);
            a.f(-x, y + 2, k, -x, y + 3, k + 1, NFENCE);
         }
         a.f(-x, y + 5, -z, x, y + 5, z, SPRUCE.full);
         if (i < 3) {
            sweep(a, -x, -z, x, z, y + 5, 2, "h1", roof, DARK);
            int nx = f[i + 1][0], nz = f[i + 1][1], ny = f[i + 1][2];
            a.f(-nx + 1, ny, -nz + 1, nx - 1, ny + 4, nz - 1, 0);
            for (int d : new int[]{S, N}) {
               a.at(0, y + 5, 0, d, () -> a.gableZ(-3, z - 2, 3, z + 1, 1, 1, 0, "1", roof, DARK, white));
            }
         }
         a.lamp(-3, y + 5, 0, 0);
         a.lamp(3, y + 5, 0, 0);
         a.room(-x + 1, -z + 1, x - 1, z - 1, y, new String[]{"store", "library", "living", "study"}[i], 14);
         if (i > 0) {
            int py = f[i - 1][2];
            a.flight(-2, py, i % 2 == 0 ? 2 : -2, i % 2 == 0 ? N : S, y - py, 1, SPRUCE);
         }
      }
      sweep(a, -5, -4, 5, 4, 36, 2, "h1h", roof, DARK);
      a.gable(-4, -3, 4, 3, 38, 1, 1, "1", roof, DARK, white);
      for (int x : new int[]{-5, 5}) {
         int y = 44;
         while (a.air(x, y - 1, 0)) {
            y--;
         }
         a.s(x, y, 0, GOLD);
      }
      // stone stair to the gate
      for (int i = 0; i < 9; i++) {
         a.f(-2, 1, 12 + i, 2, 9 - i, 12 + i, base);
         a.f(-2, 9 - i, 12 + i, 2, 9 - i, 12 + i, st(COB, N));
         a.f(-3, 1, 12 + i, -3, 10 - i, 12 + i, base);
         a.f(3, 1, 12 + i, 3, 10 - i, 12 + i, base);
      }
      a.f(-2, 10, 12, 2, 12, 12, 0);
      a.door(0, 10, 11, S, 2, 64, DARKLOG, null);
      a.path(0, 21, 0, 28, 4, a.mix(GRAVEL, 3, STONE, 1));
      a.sakura(-21, 1, 15, 6);
      a.sakura(20, 1, 17, 7);
      a.sakura(-22, 1, -14, 5);
      a.spruce(22, 1, -15, 10, false);
      stoneLantern(a, -5, 1, 23);
      stoneLantern(a, 5, 1, 23);
      a.wild(-29, -28, 29, 28, 30, b(38, 7), b(38, 3));
   }

   static void pagoda(Arch a) {
      a.plot(0, 0, 18, 18, a.patch(GRASS, GRAVEL, 25));
      a.f(-9, 1, -9, 9, 1, 9, SMOOTH);
      a.f(-8, 2, -8, 8, 2, 8, SBRICK);
      a.ring(-9, 2, -9, 9, 9, SBR, true, false);
      int y = 3;
      for (int i = 0; i < 6; i++) {
         int r = 6 - i / 2;
         int h = i == 0 ? 6 : 5;
         ArchHomes.box(a, -r, -r, r, r, y, h, clay(14));
         a.f(-r, y - 1, -r, r, y - 1, r, SPRUCE.full);
         for (int d = 0; d < 4; d++) {
            int yy = y;
            a.at(0, 0, 0, d, () -> {
               for (int x = -r; x <= r; x += r) {
                  a.f(x, yy, r, x, yy + h - 1, r, x == 0 ? KEEP : NBRICK);
               }
               a.f(-r + 2, yy + 1, r, -r + 2, yy + h - 2, r, NFENCE);
               a.f(r - 2, yy + 1, r, r - 2, yy + h - 2, r, NFENCE);
               a.f(-r, yy + h - 1, r, r, yy + h - 1, r, clay(4));
               a.f(0, yy, r, 0, yy + 1, r, 0);
               if (yy > 3) {
                  a.f(-r - 1, yy, r + 1, r + 1, yy, r + 1, FENCE);
               }
            });
         }
         a.f(-r, y + h, -r, r, y + h, r, SPRUCE.full);
         sweep(a, -r, -r, r, r, y + h, 3, i == 5 ? "h1h11" : "h", BRK.body(clay(1)), NET);
         a.lamp(2, y + h, 2, 0);
         a.f(-r + 1, y, -r + 1, -r + 1, y + h, -r + 1, b(65, 3));
         if (i < 5) {
            a.f(-r, y + h + 1, -r, r, y + h + 1, r, SPRUCE.full);
            a.f(-r + 1, y + h + 1, -r + 1, -r + 1, y + h + 1, -r + 1, b(65, 3));
            a.f(-r + 1, y + h, -r + 1, -r + 1, y + h, -r + 1, b(65, 3));
            y += h + 2;
         } else {
            y += h;
         }
      }
      int t = y;
      while (!a.air(0, t, 0)) {
         t++;
      }
      a.f(0, t, 0, 0, t + 6, 0, GOLD);
      a.disc(0, 0, 1.2, t + 1, t + 1, GOLD);
      a.disc(0, 0, 1.2, t + 3, t + 3, GOLD);
      a.f(-1, 1, 10, 1, 1, 10, st(SBR, N));
      a.path(0, 11, 0, 19, 3, a.mix(STONE, 2, GRAVEL, 1));
      a.s(0, 3, -3, GOLD);
      a.f(-1, 3, -4, 1, 3, -4, NBRICK);
      stoneLantern(a, -4, 1, 13);
      stoneLantern(a, 4, 1, 13);
      a.sakura(-13, 1, 6, 6);
      a.sakura(13, 1, -7, 6);
      a.bush(12, 1, 9, OAKLEAF);
      a.wild(-19, -19, 19, 19, 30, b(38, 7), b(38, 0));
   }

   static void riad(Arch a) {
      int wall = clay(1), tile = a.mix(clay(9), 1, wool(9), 3, b(155), 2);
      a.f(-19, 0, -19, 19, 0, 22, a.mix(SAND, 3, b(24, 2), 2));
      ArchHomes.box(a, -16, -16, 16, 16, 1, 13, wall);
      a.f(-15, 0, -15, 15, 0, 15, a.mix(b(24, 2), 3, clay(0), 2));
      a.f(-15, 7, -15, 15, 7, 15, SPRUCE.full);
      a.f(-15, 13, -15, 15, 13, 15, b(24, 2));
      ArchHomes.box(a, -8, -8, 8, 8, 1, 13, wall);
      a.f(-7, 0, -7, 7, 20, 7, 0);
      a.f(-7, 0, -7, 7, 0, 7, a.mix(b(24, 2), 4, b(155), 1));
      for (int d = 0; d < 4; d++) {
         a.at(0, 0, 0, d, () -> {
            for (int y : new int[]{1, 8}) {
               for (int x = -6; x <= 6; x += 4) {
                  a.f(x, y, 8, x + 1, y + 3, 8, 0);
                  a.s(x, y + 3, 8, su(SND, W));
                  a.s(x + 1, y + 3, 8, su(SND, E));
               }
               a.f(-7, y + 4, 8, 7, y + 4, 8, tile);
               if (y == 8) {
                  a.f(-7, y, 8, 7, y, 8, KEEP);
                  for (int x = -6; x <= 6; x += 4) {
                     a.f(x, y, 8, x + 1, y, 8, FENCE);
                  }
               }
            }
            a.f(-15, 1, 9, 15, 5, 10, 0);
            a.f(-15, 8, 9, 15, 11, 10, 0);
            a.f(-10, 1, 11, 10, 6, 11, wall);
            a.f(-10, 8, 11, 10, 12, 11, wall);
            for (int y : new int[]{1, 8}) {
               a.f(-1, y, 11, 0, y + 2, 11, 0);
               a.s(-1, y + 2, 11, su(SND, W));
               a.s(0, y + 2, 11, su(SND, E));
               a.lamp(5, y + 6 - (y == 8 ? 1 : 0), 10, 0);
               a.lamp(-5, y + 6 - (y == 8 ? 1 : 0), 13, 0);
            }
            for (int x = -12; x <= 12; x += 6) {
               a.f(x, 9, 16, x + 1, 10, 16, NFENCE);
               a.f(x - 1, 8, 17, x + 2, 8, 17, su(SND, N));
               a.f(x - 1, 11, 17, x + 2, 11, 17, SND.slab);
            }
            for (int x = -13; x <= 13; x += 4) {
               a.f(x, 12, 17, x, 12, 18, SPRUCELOG | 8);
            }
         });
      }
      a.crenel(-16, 14, -16, 16, 16, wall, b(44, 1));
      a.crenel(-8, 14, -8, 8, 8, b(24, 2), b(44, 1));
      a.room(-9, 12, 9, 15, 1, "living", 1);
      a.room(-9, -15, 9, -12, 1, "kitchen", -1);
      a.room(-15, -9, -12, 9, 1, "library", -1);
      a.room(12, -9, 15, 9, 1, "store", -1);
      a.room(-9, 12, 9, 15, 8, "bed", 14);
      a.room(-9, -15, 9, -12, 8, "bed", 9);
      a.room(-15, -9, -12, 9, 8, "study", 1);
      a.flight(-14, 1, -13, S, 7, 2, SND);
      a.flight(13, 8, 13, N, 6, 2, SND);
      // gate
      a.f(-4, 1, 16, 4, 9, 17, tile);
      a.f(-3, 1, 17, 3, 8, 17, b(24, 2));
      a.f(-1, 1, 11, 1, 5, 17, 0);
      a.f(-1, 5, 16, 1, 5, 16, su(SND, N));
      a.f(-4, 10, 16, 4, 10, 17, b(44, 1));
      a.f(-1, 1, 16, 1, 5, 16, KEEP);
      a.f(-2, 1, 18, -2, 3, 18, NFENCE);
      a.s(-2, 4, 18, GLOW);
      a.f(2, 1, 18, 2, 3, 18, NFENCE);
      a.s(2, 4, 18, GLOW);
      // court
      a.f(-3, 1, -3, 3, 1, 3, tile);
      a.f(-2, 1, -2, 2, 1, 2, WATER);
      a.f(0, 1, 0, 0, 2, 0, b(155, 2));
      a.s(0, 3, 0, b(155, 1));
      for (int x : new int[]{-5, 5}) {
         for (int z : new int[]{-5, 5}) {
            a.f(x, 0, z, x, 0, z, GRASS);
            a.oak(x, 1, z, 3, OAKLOG, a.mix(OAKLEAF, 6, wool(1), 1));
         }
      }
      // roof terrace
      a.f(-14, 14, 10, -10, 14, 14, carpet(14));
      for (int x : new int[]{-15, -9}) {
         for (int z : new int[]{10, 14}) {
            a.f(x, 14, z, x, 16, z, FENCE);
         }
      }
      a.f(-15, 17, 10, -9, 17, 14, wool(1));
      for (int x = -15; x <= -9; x += 2) {
         a.f(x, 17, 10, x, 17, 14, wool(0));
      }
      a.palm(-18, 1, 20, 8, W);
      a.palm(18, 1, 20, 7, E);
   }

   static void longhouse(Arch a) {
      a.plot(0, 0, 32, 20, a.patch(GRASS, PODZOL, 25));
      int wood = a.mix(SPRUCE.full, 4, DARK.full, 1);
      a.f(-22, 1, -6, 22, 1, 6, ArchHomes.rubble(a));
      for (int x = -22; x <= 22; x++) {
         double q = 1 - Math.pow(x / 34.0, 2);
         int w = (int)Math.round(6.4 * q), rise = (int)Math.round(2.5 * Math.pow(Math.abs(x) / 22.0, 2.4));
         a.f(x, 1, -w, x, 1, w, SPRUCE.full);
         a.f(x, 2, -w, x, 12, w, 0);
         a.f(x, 2, -w, x, 4, -w, x % 4 == 0 ? SPRUCELOG : wood);
         a.f(x, 2, w, x, 4, w, x % 4 == 0 ? SPRUCELOG : wood);
         a.f(x, 0, w + 1, x, 0, w + 1, GRAVEL);
         a.f(x, 0, -w - 1, x, 0, -w - 1, GRAVEL);
         for (int i = -1; i <= w + 1; i++) {
            int z = w + 1 - i, y = 4 + i + rise;
            int skin = Math.abs(x) == 22 ? DARK.full : a.mix(GRASS, 6, b(3, 2), 1);
            for (int s : new int[]{-1, 1}) {
               a.s(x, y, s * z, skin);
               a.f(x, y - 1, s * z, x, y - 1, s * z, z <= w ? SPRUCE.full : DIRT);
            }
         }
         a.s(x, 4 + w + 2 + rise, 0, axis(DARKLOG, true));
         if (Math.abs(x) == 21) {
            for (int z = -w; z <= w; z++) {
               a.f(x, 2, z, x, 3 + w + 1 - Math.abs(z) + rise, z, wood);
            }
         }
         if (x % 6 == 0 && Math.abs(x) < 20) {
            for (int s : new int[]{-1, 1}) {
               a.f(x, 0, s * (w + 3), x, 1, s * (w + 3), SPRUCELOG);
               a.line(x, 1, s * (w + 3), x, 4, s * (w + 1), SPRUCELOG);
               a.f(x, 2, s * 3, x, 8, s * 3, SPRUCELOG);
            }
            a.f(x, 7, -3, x, 7, 3, axis(SPRUCELOG, false));
         }
      }
      // dragon heads on both ridges
      for (int s : new int[]{-1, 1}) {
         int y = 13;
         a.line(s * 22, y - 1, 0, s * 25, y + 4, 0, DARKLOG | 12);
         a.f(s * 25, y + 4, 0, s * 27, y + 4, 0, DARK.full);
         a.s(s * 25, y + 5, 0, st(DARK, s > 0 ? W : E));
         a.s(s * 26, y + 5, 0, DARK.slab);
         a.s(s * 27, y + 3, 0, st(DARK, s > 0 ? E : W) ^ 1);
         a.f(s * 21, 2, -1, s * 21, 4, 0, 0);
         a.s(s * 21, 2, -1, b(64, s > 0 ? 2 : 0));
         a.s(s * 21, 3, -1, b(64, 8));
         a.s(s * 21, 2, 0, b(64, s > 0 ? 2 : 0));
         a.s(s * 21, 3, 0, b(64, 9));
         a.s(s * 21, 4, -1, SPRUCELOG);
         a.s(s * 21, 4, 0, SPRUCELOG);
         for (int z : new int[]{-3, 3}) {
            a.s(s * 21, 6, z, wool(z > 0 ? 14 : 4));
            a.f(s * 23, 1, z, s * 23, 2, z, FENCE);
            a.s(s * 23, 3, z, GLOW);
         }
      }
      for (int x = -12; x <= 12; x += 6) {
         a.f(x - 1, 1, 0, x + 1, 1, 0, COBBLE);
         a.f(x - 1, 2, 0, x + 1, 2, 0, x % 12 == 0 ? GLOW : b(173));
         a.f(x - 1, 2, 2, x + 1, 2, 2, su(SPRUCE, N));
         a.f(x - 1, 2, -2, x + 1, 2, -2, su(SPRUCE, N));
      }
      for (int x = -18; x <= 18; x++) {
         int w = (int)Math.round(6.4 * (1 - Math.pow(x / 34.0, 2)));
         if (x % 6 != 0) {
            a.s(x, 2, w - 1, x % 5 == 0 ? b(54, 2) : st(SPRUCE, S));
            a.s(x, 2, -w + 1, x % 5 == 0 ? b(54, 3) : st(SPRUCE, N));
         }
      }
      a.f(17, 2, -1, 17, 2, 1, su(DARK, E));
      a.s(18, 2, 0, st(DARK, E));
      // drying rack, wood pile, boat on the lawn
      a.f(-14, 1, 13, -14, 4, 13, SPRUCELOG);
      a.f(-6, 1, 13, -6, 4, 13, SPRUCELOG);
      a.f(-14, 5, 13, -6, 5, 13, axis(SPRUCELOG, true));
      for (int x = -13; x <= -7; x += 2) {
         a.f(x, 3, 13, x, 4, 13, a.any(wool(12), wool(14), wool(8)));
      }
      a.f(9, 1, 13, 14, 1, 14, axis(BIRCHLOG, true));
      a.f(10, 2, 13, 13, 2, 14, axis(BIRCHLOG, true));
      a.spruce(-26, 1, -11, 11, false);
      a.spruce(20, 1, 13, 10, false);
      a.spruce(9, 1, -15, 12, false);
      a.rock(-22, 0, 12, 1.8, STONE);
      a.path(22, 0, 32, 3, 3, ArchHomes.trail(a));
      a.path(-22, 0, -32, -2, 3, ArchHomes.trail(a));
      a.wild(-33, -21, 33, 21, 34, b(38, 3), b(38, 8));
   }

   static void staveChurch(Arch a) {
      a.plot(0, 0, 19, 24, GRASS);
      int wood = a.mix(DARK.full, 5, SPRUCE.full, 2);
      M shingle = SPRUCE.body(SPRUCE.full);
      a.f(-9, 1, -15, 9, 1, 12, ArchHomes.rubble(a));
      ArchHomes.box(a, -8, -14, 8, 11, 2, 4, wood);
      a.f(-7, 1, -13, 7, 1, 10, SPRUCE.full);
      a.hip(-8, -14, 8, 11, 6, 1, "11h", shingle, 0);
      a.f(-4, 5, -10, 4, 9, 7, 0);
      ArchHomes.box(a, -5, -11, 5, 8, 9, 5, wood);
      a.f(-4, 6, -10, 4, 13, 7, 0);
      a.gableZ(-5, -11, 5, 8, 14, 1, 1, "2", shingle, DARK, wood);
      a.f(-4, 14, -10, 4, 14, 7, 0);
      ArchHomes.box(a, -3, -5, 3, 1, 22, 5, wood);
      a.f(-3, 22, -5, 3, 22, 1, SPRUCE.full);
      a.hip(-3, -5, 3, 1, 27, 1, "2", shingle, 0);
      a.f(-1, 33, -3, 1, 35, -1, wood);
      a.spire(0, -2, 36, new double[]{2.3, 1.6, 1.1, 0.6, 0.5, 0.4, 0.4}, shingle);
      a.f(0, 43, -2, 0, 45, -2, GOLD);
      a.f(-1, 44, -2, 1, 44, -2, GOLD);
      for (int d = 0; d < 4; d++) {
         a.at(0, 0, -2, d, () -> {
            a.f(-1, 24, 3, 1, 25, 3, 0);
            a.s(0, 24, 3, FENCE);
         });
      }
      // porch with crossed dragon gables
      a.f(-3, 1, 12, 3, 1, 15, SPRUCE.full);
      for (int x : new int[]{-3, 3}) {
         a.f(x, 2, 15, x, 5, 15, SPRUCELOG);
      }
      a.gableZ(-3, 11, 3, 15, 6, 1, 1, "2", shingle, DARK, wood);
      a.f(-2, 2, 11, 2, 5, 12, KEEP);
      a.door(0, 2, 11, S, 2, 64, DARKLOG, null);
      a.f(-1, 1, 16, 1, 1, 16, st(SPRUCE, N));
      for (int[] g : new int[][]{{9, 24}, {-12, 24}, {16, 15}}) {
         a.f(0, g[1] - (g[0] > 0 ? 1 : 0), g[0], 0, g[1] + 1, g[0], DARKLOG);
         a.s(0, g[1] + 2, g[0], st(DARK, g[0] > 0 ? S : N));
      }
      for (int x : new int[]{-8, 8}) {
         for (int z = -11; z <= 8; z += 4) {
            a.window(x, 3, z, x > 0 ? E : W, 1, 2, PANE, SPRUCE, 0);
         }
      }
      for (int z = -8; z <= 5; z += 4) {
         for (int x : new int[]{-5, 5}) {
            a.f(x, 11, z, x, 12, z, PANE);
            a.f(x / 5 * 4, 2, z, x / 5 * 4, 13, z, SPRUCELOG);
         }
         a.f(-3, 12, z, 3, 12, z, axis(SPRUCELOG, true));
         a.lamp(0, 12, z, 1);
      }
      for (int z = -2; z <= 7; z += 2) {
         a.f(-3, 2, z, -1, 2, z, st(SPRUCE, S));
         a.f(1, 2, z, 3, 2, z, st(SPRUCE, S));
      }
      a.f(-1, 2, -10, 1, 2, -10, DARK.full);
      a.f(-1, 3, -10, 1, 3, -10, carpet(14));
      a.f(0, 4, -13, 0, 5, -13, KEEP);
      for (int i = 0; i < 9; i++) {
         a.s(-14 + i % 3 * 3, 1, -8 + i * 2, WALL);
         a.s(-14 + i % 3 * 3, 2, -8 + i * 2, i % 2 == 0 ? b(44, 3) : 0);
      }
      for (int x = -19; x <= 19; x++) {
         for (int z = -24; z <= 24; z++) {
            double d = Math.hypot(x / 17.0, z / 22.0);
            if (d > 0.95 && d < 1 && Math.abs(x) > 2 && a.air(x, 1, z) && !a.air(x, 0, z)) {
               a.s(x, 1, z, a.mix(COBBLE, 2, MOSSY, 1));
            }
         }
      }
      a.path(0, 17, 0, 24, 3, ArchHomes.trail(a));
      a.spruce(13, 1, -10, 13, true);
      a.spruce(-12, 1, 15, 9, true);
      a.wild(-20, -25, 20, 25, 20);
      a.cap(-20, -25, 20, 25, 0, 48, 72, false);
   }

   static void rorbu(Arch a) {
      int rock = a.mix(STONE, 6, COBBLE, 2, b(1), 1);
      for (int x = -30; x <= 30; x++) {
         for (int z = -16; z <= 4; z++) {
            double h = 1.5 - z * 0.42 + a.noise(x * 0.18, z * 0.18) * 4 - (z > -4 ? 1.4 : 0);
            if (h >= -2) {
               a.f(x, -3, z, x, (int)h, z, rock);
               if (h > 4 && a.noise(x * 0.3, z * 0.3) > 0.4) {
                  a.s(x, (int)h, z, GRASS);
               }
            }
         }
      }
      ArchWays.sea(a, -30, -4, 30, 18, 3);
      int plank = a.mix(SPRUCE.full, 5, DARK.full, 1);
      a.f(-27, 2, 1, 27, 2, 12, plank);
      for (int x = -26; x <= 26; x += 4) {
         for (int z : new int[]{2, 7, 12}) {
            a.f(x, -3, z, x, 1, z, SPRUCELOG);
         }
      }
      int[] cx = {-20, -7, 6, 19}, col = {14, 14, 4, 14}, wide = {4, 5, 4, 5};
      for (int k = 0; k < 4; k++) {
         int c = cx[k], w = wide[k], wall = clay(col[k]);
         a.f(c - w, 3, -6, c + w, 9 + w, 7, 0);
         a.f(c - w, 2, -6, c + w, 2, 7, plank);
         a.f(c - w, -2, -6, c + w, 1, 0, rock);
         ArchHomes.box(a, c - w, -6, c + w, 7, 3, 5, wall);
         for (int x : new int[]{c - w, c + w}) {
            for (int z : new int[]{-6, 7}) {
               a.f(x, 3, z, x, 7, z, b(155));
            }
         }
         a.gableZ(c - w, -6, c + w, 7, 8, 1, 1, "1", k % 2 == 0 ? SBR.body(clay(9)) : STN.body(GRASS), QTZ, wall);
         a.f(c - w + 1, 8, -5, c + w - 1, 8, 6, SPRUCE.full);
         a.door(c - 2, 3, 7, S, 1, 64, b(155), null);
         a.window(c, 4, 7, S, 2, 2, PANE, QTZ, 0);
         a.window(c, 10, 7, S, 1, 2, PANE, null, 0);
         for (int z : new int[]{-3, 2}) {
            a.window(c - w, 4, z, W, 2, 2, PANE, QTZ, 0);
            a.window(c + w, 4, z, E, 2, 2, PANE, QTZ, 0);
         }
         a.chimney(c + 2, -3, 8, 11 + w, BRICK, BRK);
         a.room(c - w + 1, -5, c + w - 1, 6, 3, k % 2 == 0 ? "living" : "bed", col[k]);
         a.lamp(c, 8, 0, 0);
      }
      for (int x = -24; x <= 24; x += 12) {
         a.lantern(x, 3, 12, FENCE, 2);
      }
      a.f(-1, 3, 9, 0, 3, 9, b(170));
      a.s(11, 3, 9, b(54, 3));
      a.f(-13, 0, 11, -13, 5, 11, KEEP);
      ArchWays.boat(a, -14, 1, 15);
      ArchWays.boat(a, 13, 1, 15);
      a.spruce(-26, 9, -13, 9, true);
      a.spruce(0, 9, -14, 8, true);
      a.spruce(27, 9, -13, 9, true);
      a.cap(-30, -16, 30, 12, 2, 40, 55, false);
   }

   /** Whitewashed clay house under a high thatched roof, with a yard. */
   static void hata(Arch a) {
      a.plot(0, 0, 27, 21, GRASS);
      int white = a.mix(wool(0), 9, b(155), 2), thatch = a.mix(b(170), 7, b(170, 4), 3);
      a.f(-12, 1, -7, 8, 1, 3, clay(11));
      a.f(-13, 1, 4, 9, 1, 4, clay(12));
      ArchHomes.box(a, -11, -6, 7, 2, 1, 5, white);
      a.walls(-11, 1, -6, 7, 1, 2, clay(11));
      a.f(-10, 1, -5, 6, 1, 1, SPRUCE.full);
      a.f(-10, 6, -5, 6, 6, 1, SPRUCE.full);
      ArchHomes.thatchRoof(a, -11, -6, 7, 2, thatch, true);
      for (int x : new int[]{-9, -5, 3}) {
         a.window(x, 3, 2, S, 2, 2, PANE, null, b(134));
         a.shutters(x, 3, 2, S, 2, 2);
      }
      a.window(-11, 3, -2, W, 2, 2, PANE, null, b(134));
      a.window(7, 3, -2, E, 2, 2, PANE, null, b(134));
      a.window(-5, 3, -6, N, 2, 2, PANE, null, b(134));
      a.door(-1, 2, 2, S, 1, 64, wool(11), null);
      a.f(-2, 1, 3, 0, 1, 5, SPRUCE.full);
      a.f(-2, 1, 5, 0, 1, 5, st(SPRUCE, N));
      // stove, table, benches, icon corner
      a.f(-3, 2, -5, -1, 3, -3, white);
      a.s(-2, 2, -3, b(61, 3));
      a.f(-3, 4, -5, -2, 14, -4, white);
      a.f(3, 2, -1, 4, 2, 0, su(SPRUCE, N));
      a.f(6, 2, -4, 6, 2, 1, st(SPRUCE, E));
      a.s(3, 2, -3, b(54, 3));
      a.f(-10, 2, -5, -6, 2, -5, st(SPRUCE, N));
      a.f(-9, 2, -1, -7, 2, 0, carpet(14));
      a.room(-10, -4, -5, 1, 2, "bed", 14);
      a.lamp(2, 6, -2, 0);
      a.lamp(-7, 6, -2, 0);
      // yard: wattle fence, well with a sweep, barn, sunflowers
      a.fence(-20, -13, 20, 14, 1, FENCE);
      a.f(-3, 1, 14, 0, 1, 14, 0);
      for (int x = -20; x <= 20; x += 5) {
         if (!a.air(x, 1, 14)) {
            a.s(x, 2, 14, a.any(b(140), clay(12), clay(1), 0));
         }
      }
      a.tube(-13, 9, 1.7, 0.8, 1, 1, OAKLOG);
      a.f(-13, -2, 9, -13, 0, 9, WATER);
      a.f(-17, 1, 9, -17, 6, 9, OAKLOG);
      a.line(-20, 4, 9, -13, 9, 9, FENCE);
      a.f(-13, 3, 9, -13, 8, 9, FENCE);
      ArchHomes.box(a, 12, -9, 18, -2, 1, 4, a.mix(SPRUCE.full, 3, OAK.full, 2));
      a.f(12, 5, -9, 18, 5, -2, SPRUCE.full);
      ArchHomes.thatchRoof(a, 12, -9, 18, -2, thatch, false);
      a.f(14, 1, -2, 16, 3, -2, 0);
      a.f(13, 1, -8, 15, 2, -7, b(170));
      a.f(17, 1, -8, 17, 1, -6, b(54, 4));
      a.f(11, 0, 4, 17, 0, 11, b(60, 7));
      a.f(14, 0, 4, 14, 0, 11, WATER);
      for (int z = 4; z <= 11; z++) {
         for (int x : new int[]{11, 12, 13, 15, 16, 17}) {
            a.s(x, 1, z, z % 4 < 2 ? b(59, 7) : b(141, 7));
         }
      }
      for (int x = -10; x <= 6; x++) {
         if (x < -3 || x > 1) {
            a.f(x, 1, 5, x, 1, 5, a.mix(b(38, 4), 1, b(38, 0), 1, b(37), 1));
         }
      }
      for (int[] p : new int[][]{{-19, -5}, {-19, -3}, {-19, -1}, {-18, -4}, {-18, 2}, {9, 13}, {7, 13}, {5, 13}}) {
         a.s(p[0], 0, p[1], GRASS);
         a.s(p[0], 1, p[1], b(175, 0));
         a.s(p[0], 2, p[1], b(175, 8));
      }
      a.path(-1, 6, -2, 21, 2.4, ArchHomes.trail(a));
      a.oak(-16, 1, -10, 5, OAKLOG, a.mix(OAKLEAF, 6, wool(14), 1));
      a.oak(1, 1, -12, 5, OAKLOG, a.mix(OAKLEAF, 7, wool(14), 1));
      a.willow(21, 1, 16, 5);
      a.wild(-28, -22, 28, 22, 34, b(38, 0), b(37), b(38, 8));
   }

   static void windmill(Arch a) {
      a.plot(0, 0, 21, 20, GRASS);
      for (int i = 0; i < 4; i++) {
         a.disc(0, 0, 12 - i * 2.1, 0, i, GRASS);
      }
      int log = a.mix(SPRUCE.full, 4, DARK.full, 1), straw = a.mix(b(170), 6, b(170, 4), 2);
      a.disc(0, 0, 4.6, 3, 4, ArchHomes.rubble(a));
      // octagonal body that narrows upwards
      for (int y = 5; y <= 20; y++) {
         double r = 5.2 - (y - 5) * 0.13;
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               double d = Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.72);
               if (d <= r) {
                  a.s(x, y, z, d > r - 1 ? Math.abs(Math.abs(x) - Math.abs(z)) == 2 ? SPRUCELOG : log : y == 5 || y == 11 || y == 17 ? SPRUCE.full : 0);
               }
            }
         }
      }
      a.disc(0, 0, 4.8, 21, 21, SPRUCE.full);
      a.gable(-4, -4, 4, 4, 22, 1, 1, "1", OAK.body(straw), DARK, log);
      a.f(-3, 22, -3, 3, 22, 3, 0);
      a.f(-3, 23, -2, 3, 23, 2, 0);
      // sails on the south side
      a.f(0, 22, -3, 0, 22, 8, axis(SPRUCELOG, false));
      a.disc(0, 7, 1.2, 21, 23, SPRUCELOG | 12);
      for (int k = 0; k < 4; k++) {
         double t = k * Math.PI / 2 + 0.5, c = Math.cos(t), s = Math.sin(t);
         for (double q = 1; q <= 14; q += 0.4) {
            a.s((int)Math.round(c * q), 22 + (int)Math.round(s * q), 8, SPRUCELOG | 12);
            if (q > 4) {
               for (double w = 1; w <= 3; w += 0.5) {
                  int x = (int)Math.round(c * q - s * w), y = 22 + (int)Math.round(s * q + c * w);
                  a.put(x, y, 8, ((int)Math.round(q) + (int)Math.round(w)) % 3 == 0 ? FENCE : a.mix(wool(0), 8, wool(8), 1));
               }
            }
         }
      }
      // tail beam
      a.line(0, 21, -5, 0, 3, -13, axis(SPRUCELOG, false));
      a.door(0, 5, 5, S, 1, 64, SPRUCELOG, null);
      a.f(0, 5, 4, 0, 6, 5, KEEP);
      a.f(-1, 4, 5, 1, 4, 7, SPRUCE.full);
      a.f(-1, 4, 8, 1, 4, 8, st(SPRUCE, N));
      a.f(-1, 1, 6, 1, 3, 7, SPRUCE.full);
      for (int i = 0; i < 3; i++) {
         a.f(-1, 0, 9 + i, 1, 3 - i, 9 + i, DIRT);
         a.f(-1, 3 - i, 9 + i, 1, 3 - i, 9 + i, st(COB, N));
      }
      for (int y : new int[]{8, 14}) {
         a.f(-5, y, 0, -4, y + 1, 0, 0);
         a.f(4, y, 0, 5, y + 1, 0, 0);
         a.f(-4, y, 0, -4, y + 1, 0, PANE);
         a.f(4, y, 0, 4, y + 1, 0, PANE);
      }
      a.f(0, 5, 0, 0, 21, 0, SPRUCELOG);
      a.disc(0, 0, 1.9, 12, 12, b(43));
      a.disc(0, 0, 1.6, 13, 13, b(43, 8));
      a.f(-2, 6, -3, -2, 20, -3, b(65, 3));
      a.f(2, 6, -2, 2, 7, -2, b(170));
      a.s(2, 6, 2, b(54, 1));
      a.s(1, 11, 1, GLOW);
      a.s(1, 17, 1, GLOW);
      // sacks, cart, wheat field
      a.f(9, 0, 6, 17, 0, 14, b(60, 7));
      a.f(13, 0, 6, 13, 0, 14, WATER);
      a.f(9, 1, 6, 12, 1, 14, b(59, 7));
      a.f(14, 1, 6, 17, 1, 14, b(59, 7));
      a.f(-9, 1, 12, -6, 1, 13, SPRUCE.slab);
      a.f(-9, 1, 12, -6, 1, 13, axis(OAKLOG, true));
      a.f(-8, 2, 12, -7, 2, 13, b(170));
      a.path(0, 12, -3, 21, 2.4, ArchHomes.trail(a));
      a.oak(-14, 1, -7, 6, OAKLOG, OAKLEAF);
      a.birch(14, 1, -9, 7);
      a.wild(-22, -21, 22, 21, 36, b(38, 0), b(38, 3), b(37));
   }

   /** Three-part Cossack church with pear-shaped domes. */
   static void woodChurch(Arch a) {
      a.plot(0, 0, 22, 25, GRASS);
      int wall = a.mix(SPRUCE.full, 6, OAK.full, 1), green = clay(13);
      a.f(-12, 1, -15, 12, 1, 15, ArchHomes.rubble(a));
      int[][] part = {{0, 0, 6, 14}, {0, 10, 4, 10}, {0, -10, 4, 10}, {-9, 0, 3, 9}, {9, 0, 3, 9}};
      for (int[] p : part) {
         ArchHomes.box(a, p[0] - p[2], p[1] - p[2], p[0] + p[2], p[1] + p[2], 2, p[3], wall);
         a.f(p[0] - p[2] + 1, 1, p[1] - p[2] + 1, p[0] + p[2] - 1, 1, p[1] + p[2] - 1, SPRUCE.full);
      }
      for (int[] p : part) {
         a.f(p[0] - p[2] + 1, 2, p[1] - p[2] + 1, p[0] + p[2] - 1, p[3], p[1] + p[2] - 1, 0);
         for (int x : new int[]{-1, 1}) {
            for (int z : new int[]{-1, 1}) {
               int px = p[0] + x * p[2], pz = p[1] + z * p[2];
               a.f(px, 2, pz, px, p[3] + 1, pz, SPRUCELOG);
            }
         }
      }
      a.f(-3, 2, -7, 3, 7, 7, 0);
      a.f(-7, 2, -1, 7, 6, 1, 0);
      // skirt roof all around
      for (int[] p : part) {
         int r = p[2], y = 2 + p[3];
         a.ring(p[0] - r, y - 1, p[1] - r, p[0] + r, p[1] + r, SPRUCE.body(green), true, true);
         a.hip(p[0] - r, p[1] - r, p[0] + r, p[1] + r, y, 1, "1h", SPRUCE.body(green), 0);
         double q = r * 0.62;
         int ty = y + (r > 5 ? 4 : r > 3 ? 3 : 2);
         a.tube(p[0], p[1], q, q - 1, ty - 1, ty + r / 2 + 1, wall);
         a.f(p[0] - (int)q, ty + 1, p[1], p[0] + (int)q, ty + r / 2, p[1], KEEP);
         ArchCastles.onion(a, p[0], p[1], ty + r / 2 + 2, q + 0.7, r + 1, green);
         int top = ty + r / 2 + 3 + r;
         a.f(p[0], top, p[1], p[0], top + 3, p[1], GOLD);
         a.f(p[0] - 1, top + 2, p[1], p[0] + 1, top + 2, p[1], GOLD);
      }
      // gallery on posts
      a.f(-6, 1, 15, 6, 1, 17, SPRUCE.full);
      for (int x = -6; x <= 6; x += 4) {
         a.f(x, 2, 17, x, 4, 17, SPRUCELOG);
      }
      a.f(-6, 2, 17, -2, 2, 17, FENCE);
      a.f(2, 2, 17, 6, 2, 17, FENCE);
      a.f(-7, 6, 15, 7, 6, 15, b(134, 3));
      a.f(-7, 5, 16, 7, 5, 16, b(134, 3));
      a.f(-7, 5, 17, 7, 5, 17, SPRUCE.slab);
      a.door(0, 2, 14, S, 2, 64, SPRUCELOG, null);
      a.f(-1, 1, 18, 1, 1, 18, st(SPRUCE, N));
      a.f(-1, 2, 5, 1, 5, 7, 0);
      for (int s : new int[]{-1, 1}) {
         a.window(s * 4, 5, 10, s > 0 ? E : W, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 4, 5, -10, s > 0 ? E : W, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 12, 5, 0, s > 0 ? E : W, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 6, 10, 3, s > 0 ? E : W, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 6, 10, -3, s > 0 ? E : W, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 3, 10, 6, S, 1, 3, PANE, SPRUCE, 0);
         a.window(s * 3, 10, -6, N, 1, 3, PANE, SPRUCE, 0);
      }
      a.window(0, 5, -14, N, 1, 3, PANE, SPRUCE, 0);
      // iconostasis
      for (int x = -3; x <= 3; x++) {
         a.f(x, 2, -6, x, 7 - Math.abs(x) / 2, -6, x % 2 == 0 ? GOLD : clay(11));
      }
      a.f(0, 2, -6, 0, 4, -6, 0);
      a.f(-1, 2, -11, 1, 2, -11, b(155));
      a.f(0, 2, -4, 0, 2, 12, carpet(14));
      for (int x : new int[]{-4, 4}) {
         a.f(x, 2, -3, x, 3, -3, FENCE);
         a.s(x, 4, -3, GLOW);
         a.f(x, 2, 3, x, 3, 3, FENCE);
         a.s(x, 4, 3, GLOW);
      }
      a.lamp(0, 12, 10, 2);
      // separate belfry
      for (int x : new int[]{-18, -13}) {
         for (int z : new int[]{13, 18}) {
            a.f(x, 1, z, x, 9, z, SPRUCELOG);
         }
      }
      a.f(-18, 5, 13, -13, 5, 18, SPRUCE.full);
      a.walls(-18, 6, 13, -13, 6, 18, FENCE);
      a.f(-18, 1, 13, -18, 4, 18, wall);
      a.f(-13, 1, 13, -13, 4, 18, wall);
      a.f(-18, 1, 13, -13, 4, 13, wall);
      a.f(-16, 1, 14, -16, 5, 14, b(65, 3));
      a.hip(-18, 13, -13, 18, 10, 1, "1", SPRUCE.body(green), 0);
      a.f(-16, 8, 15, -15, 9, 16, GOLD);
      a.f(-18, 10, 15, -13, 10, 16, axis(SPRUCELOG, true));
      a.path(0, 19, 0, 26, 3, ArchHomes.trail(a));
      a.oak(16, 1, 14, 7, OAKLOG, OAKLEAF);
      a.birch(15, 1, -14, 8);
      a.birch(-16, 1, -13, 7);
      a.wild(-23, -26, 23, 26, 34, b(38, 0), b(38, 3), b(38, 8));
   }

   static void barn(Arch a) {
      a.plot(0, 0, 31, 23, GRASS);
      int red = a.mix(clay(14), 12, wool(14), 1), white = wool(0);
      a.f(-9, 0, -12, 9, 0, 10, COBBLE);
      ArchHomes.box(a, -9, -12, 9, 10, 1, 7, red);
      a.f(-8, 0, -11, 8, 0, 9, a.mix(DIRT, 3, b(170), 1, SPRUCE.full, 1));
      a.gableZ(-9, -12, 9, 10, 8, 1, 1, "22111h", SBR.body(clay(9)), QTZ, red);
      a.f(-8, 8, -11, 8, 8, -3, SPRUCE.full);
      for (int x : new int[]{-9, 9}) {
         for (int z : new int[]{-12, 10}) {
            a.f(x, 1, z, x, 8, z, white);
         }
         for (int z = -9; z <= 7; z += 4) {
            a.window(x, 3, z, x > 0 ? E : W, 2, 2, PANE, null, 0);
            a.f(x + x / 9, 2, z, x + x / 9, 2, z + 1, QTZ.slab);
         }
      }
      a.f(-3, 1, 10, 3, 6, 10, 0);
      a.f(-4, 1, 11, -4, 7, 11, white);
      a.f(4, 1, 11, 4, 7, 11, white);
      a.f(-4, 7, 11, 4, 7, 11, white);
      for (int s : new int[]{-1, 1}) {
         a.f(s * 5, 1, 11, s * 8, 6, 11, red);
         for (int i = 0; i < 6; i++) {
            a.s(s * 5, 1 + i, 11, white);
            a.s(s * 8, 1 + i, 11, white);
         }
      }
      for (int y : new int[]{1, 6}) {
         a.f(-8, y, 11, -5, y, 11, white);
         a.f(5, y, 11, 8, y, 11, white);
      }
      for (int x : new int[]{-5, 0, 5}) {
         a.window(x, 4, -12, N, 2, 2, PANE, QTZ, 0);
      }
      a.window(0, 11, -12, N, 2, 3, PANE, QTZ, 0);
      a.window(-1, 11, 10, S, 3, 3, 0, QTZ, 0);
      a.f(0, 17, 10, 0, 17, 13, axis(SPRUCELOG, false));
      a.chain(0, 14, 12, FENCE);
      for (int x : new int[]{-5, 5}) {
         for (int z = -9; z <= 7; z += 4) {
            a.f(x, 1, z, x, 7, z, OAKLOG);
            a.f(x > 0 ? x + 1 : -8, 1, z, x > 0 ? 8 : x - 1, 1, z, FENCE);
         }
         a.f(x, 1, -10, x, 1, 8, KEEP);
      }
      a.f(-6, 9, -10, -3, 10, -6, b(170));
      a.f(2, 9, -10, 5, 10, -8, b(170));
      a.f(4, 1, -11, 4, 8, -11, b(65, 3));
      a.lamp(0, 8, -6, 1);
      for (int z : new int[]{-1, 6}) {
         a.f(-8, 8, z, 8, 8, z, axis(OAKLOG, true));
         a.lamp(0, 8, z, 1);
      }
      // silos
      for (int z : new int[]{-8, -1}) {
         a.tube(14, z, 3.2, 2.2, 1, 17 - (z + 8) / 3, a.mix(b(43), 1, b(43, 8), 1));
         a.ball(14, 18 - (z + 8) / 3, z, 3.2, 2.6, 3.2, 1, 18 - (z + 8) / 3, IRON);
         a.f(18, 1, z, 18, 17 - (z + 8) / 3, z, b(65, 5));
         a.disc(14, z, 2.2, 0, 6, b(170));
      }
      a.line(11, 16, -4, 9, 14, -4, BARS);
      // paddock, field, scarecrow
      a.fence(-25, -10, -12, 6, 1, FENCE);
      a.f(-22, 1, -7, -20, 1, -7, b(118, 3));
      a.f(-15, 1, 2, -14, 2, 3, b(170));
      a.f(12, 0, 7, 25, 0, 16, b(60, 7));
      a.f(18, 0, 7, 19, 0, 16, WATER);
      for (int x = 12; x <= 25; x++) {
         if (x < 18 || x > 19) {
            a.f(x, 1, 7, x, 1, 16, x % 4 < 2 ? b(59, 7) : b(141, 7));
         }
      }
      a.f(15, 0, 12, 15, 0, 12, DIRT);
      a.f(15, 1, 12, 15, 2, 12, FENCE);
      a.f(14, 3, 12, 16, 3, 12, FENCE);
      a.s(15, 3, 12, wool(12));
      a.s(15, 4, 12, b(86, 0));
      ArchModern.car(a, -7, 16, 13);
      a.path(0, 11, -2, 23, 4, ArchHomes.trail(a));
      a.oak(-18, 1, 13, 7, OAKLOG, OAKLEAF);
      a.oak(24, 1, -12, 7, OAKLOG, OAKLEAF);
      a.wild(-32, -24, 32, 24, 34, b(38, 8), b(37));
   }

   static void forester(Arch a) {
      a.plot(0, 0, 21, 19, a.patch(GRASS, PODZOL, 35));
      int stone = ArchHomes.rubble(a);
      a.f(-8, 1, -7, 8, 1, 5, stone);
      a.f(-8, 1, 6, 8, 1, 9, SPRUCE.full);
      ArchHomes.box(a, -8, -7, 8, 5, 2, 5, axis(SPRUCELOG, true));
      for (int z = -7; z <= 5; z++) {
         a.f(-8, 2, z, -8, 6, z, axis(SPRUCELOG, false));
         a.f(8, 2, z, 8, 6, z, axis(SPRUCELOG, false));
      }
      for (int x : new int[]{-8, 8}) {
         for (int z : new int[]{-7, 5}) {
            for (int y = 2; y <= 6; y++) {
               a.s(x + (y % 2 == 0 ? Integer.signum(x) : 0), y, z + (y % 2 == 0 ? 0 : z > 0 ? 1 : -1), axis(SPRUCELOG, y % 2 == 0));
            }
            a.f(x, 2, z, x, 6, z, SPRUCELOG);
         }
      }
      a.gableZ(-8, -7, 8, 9, 7, 1, 1, "h1", SPRUCE.body(DARK.full), DARK, a.mix(SPRUCE.full, 3, DARK.full, 1));
      a.f(-7, 7, -6, 7, 7, 4, SPRUCE.full);
      a.f(-6, 7, 9, 6, 7, 9, axis(SPRUCELOG, true));
      a.f(-6, 8, 9, 6, 12, 9, 0);
      a.f(-6, 8, 5, 6, 12, 5, KEEP);
      for (int x : new int[]{-8, -3, 3, 8}) {
         a.f(x, 2, 9, x, 7, 9, SPRUCELOG);
      }
      a.f(-7, 2, 9, -4, 2, 9, FENCE);
      a.f(4, 2, 9, 7, 2, 9, FENCE);
      a.f(-1, 1, 10, 1, 1, 10, st(SPRUCE, N));
      a.door(0, 2, 5, S, 1, 64, DARKLOG, null);
      a.window(-6, 3, 5, S, 3, 2, PANE, SPRUCE, 0);
      a.window(4, 3, 5, S, 3, 2, PANE, SPRUCE, 0);
      for (int d : new int[]{E, W}) {
         a.window(d == E ? 8 : -8, 3, -4, d, 2, 2, PANE, SPRUCE, b(134));
         a.window(d == E ? 8 : -8, 3, 1, d, 2, 2, PANE, SPRUCE, b(134));
      }
      a.window(-1, 3, -7, N, 2, 2, PANE, SPRUCE, b(134));
      a.chimney(-9, -2, 1, 18, stone, COB);
      a.f(-9, 1, -3, -9, 6, 0, stone);
      a.f(-8, 2, -2, -8, 3, -1, BARS);
      a.f(-9, 2, -2, -9, 3, -1, GLOW);
      a.room(-7, -6, 7, 4, 2, "living", 13);
      a.room(-4, -6, 4, 4, 8, "bed", 14);
      a.lamp(-3, 7, -1, 0);
      a.lamp(4, 7, -1, 0);
      a.lamp(0, 7, 7, 0);
      a.flight(2, 2, 2, N, 6, 1, SPRUCE);
      a.f(5, 2, 7, 6, 2, 7, st(SPRUCE, S));
      // woodshed and chopping block
      a.f(10, 1, -6, 10, 4, -6, SPRUCELOG);
      a.f(10, 1, 0, 10, 4, 0, SPRUCELOG);
      a.f(13, 1, -6, 13, 3, -6, SPRUCELOG);
      a.f(13, 1, 0, 13, 3, 0, SPRUCELOG);
      a.f(9, 5, -7, 11, 5, 1, SPRUCE.slab);
      a.f(12, 4, -7, 14, 4, 1, top(SPRUCE));
      a.f(10, 1, -5, 12, 3, -1, axis(BIRCHLOG, true));
      a.s(12, 1, 7, SPRUCELOG);
      a.path(0, 11, 3, 20, 2.6, ArchHomes.trail(a));
      for (int[] t : new int[][]{{-16, -9, 13}, {-14, 6, 10}, {15, 11, 12}, {3, -14, 14}, {-8, -14, 10}, {17, -10, 11}}) {
         a.spruce(t[0], 1, t[1], t[2], false);
      }
      a.rock(-12, 0, 13, 1.5, stone);
      a.wild(-22, -20, 22, 20, 40, b(39), b(40), b(38, 3));
   }

   /** Row of narrow merchant houses on a quay; every facade is different. */
   static void canalRow(Arch a) {
      a.f(-29, 0, -12, 29, 0, 7, a.mix(BRICK, 3, b(98), 1, COBBLE, 1));
      a.f(-29, -3, 7, 29, 0, 7, SBRICK);
      ArchWays.sea(a, -29, 8, 29, 18, 2);
      int[] w = {7, 9, 7, 8, 9, 7, 9}, h = {3, 3, 4, 3, 4, 3, 3};
      int[] wall = {BRICK, clay(13), clay(15), clay(14), BRICK, b(24, 2), clay(9)};
      int x = -28;
      for (int k = 0; k < 7; k++) {
         int x1 = x + w[k] - 1, c = (x + x1) / 2, y = 1;
         int wa = wall[k];
         ArchHomes.box(a, x, -10, x1, 2, 1, h[k] * 5, wa);
         for (int f = 0; f < h[k]; f++) {
            y = 1 + f * 5;
            a.f(x + 1, y - 1, -9, x1 - 1, y - 1, 1, SPRUCE.full);
            for (int i = x + 1; i < x1; i += 2) {
               if (f == 0 && Math.abs(i - c) < 1) {
                  continue;
               }
               a.f(i, y + 1, 2, i, y + 3, 2, PANE);
               a.s(i, y + 1, 3, b(44, 7));
               a.s(i, y + 4, 2, b(155));
               a.f(i, y + 1, -10, i, y + 2, -10, f == 0 ? KEEP : PANE);
            }
            a.f(x, y + 4, 3, x1, y + 4, 3, f == h[k] - 1 ? su(QTZ, N) : KEEP);
            a.room(x + 1, -9, x1 - 1, 1, y, new String[]{"shop", "living", "bed", "study"}[f], k * 2 + 1);
            a.s(c, y + 4, -4, GLOW);
            a.f(x + 1, y, -5, x + 1, y + 4, -5, 0);
            if (f < h[k] - 1) {
               a.f(x + 1, y, -5, x + 1, y + 4, -5, b(65, 5));
            }
         }
         int top = 1 + h[k] * 5;
         a.gableZ(x, -10, x1, 1, top, 0, 0, "2", k % 2 == 0 ? BRK : NET, null, wa);
         a.f(x + 1, top - 1, -9, x1 - 1, top - 1, 1, SPRUCE.full);
         a.f(x + 1, top - 1, -5, x + 1, top - 1, -5, b(65, 5));
         int half = w[k] / 2;
         for (int i = 0; i <= half; i++) {
            int up = k % 3 == 0 ? (i / 2 + 1) * 3 : k % 3 == 1 ? (i < half - 1 ? i + 1 : half + 4) : i * 2 + 2;
            for (int s : new int[]{x + i, x1 - i}) {
               a.f(s, top, 2, s, top + up, 2, wa);
               a.s(s, top + up + 1, 2, b(44, 7));
            }
         }
         a.f(c, top + 2, 2, c, top + 3, 2, PANE);
         a.f(c, top + half + 2, 3, c, top + half + 2, 4, axis(SPRUCELOG, false));
         a.s(c, 1, 2, b(64, 3));
         a.s(c, 2, 2, b(64, 8));
         a.f(c, 3, 2, c, 4, 2, PANE);
         a.f(c - 1, 1, 3, c + 1, 1, 3, st(SBR, N));
         a.chain(x1 - 1, top + 2, -7, BRICK);
         a.f(x1 - 1, top + 4, -7, x1 - 1, top + half + 6, -7, BRICK);
         x = x1 + 1;
      }
      for (int i = -26; i <= 26; i += 10) {
         a.f(i, 0, 5, i, 0, 5, GRASS);
         a.birch(i, 1, 5, 5);
         a.lantern(i + 5, 1, 6, NFENCE, 3);
      }
      for (int i = -29; i <= 29; i += 4) {
         a.s(i, 1, 7, WALL);
      }
      ArchWays.boat(a, -14, 1, 12);
      ArchWays.boat(a, 9, 1, 13);
      a.f(15, 0, 9, 26, 0, 13, DARK.full);
      a.f(16, 1, 10, 24, 3, 12, clay(9));
      a.f(17, 1, 11, 23, 2, 11, 0);
      a.f(17, 2, 13, 23, 2, 13, KEEP);
      for (int i = 17; i <= 23; i += 2) {
         a.s(i, 2, 12, PANE);
         a.s(i, 2, 10, PANE);
      }
      a.f(15, 4, 9, 25, 4, 13, b(44, 7));
   }
}
