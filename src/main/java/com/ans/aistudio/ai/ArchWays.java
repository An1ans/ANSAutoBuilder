package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Harbour, bridges and railway. */
final class ArchWays {
   private ArchWays() {
   }

   /** Water surface with a sandy bed. */
   static void sea(Arch a, int x0, int z0, int x1, int z1, int depth) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (a.air(x, 0, z)) {
               a.f(x, 1 - depth, z, x, 0, z, WATER);
               a.s(x, -depth, z, a.mix(SAND, 5, GRAVEL, 2, CLAY, 1));
            }
         }
      }
   }

   static void lighthouse(Arch a) {
      int rock = a.mix(STONE, 6, COBBLE, 3, MOSSY, 1), white = a.mix(b(155), 1, wool(0), 7, SNOWBLOCK, 2);
      for (int x = -22; x <= 22; x++) {
         for (int z = -20; z <= 20; z++) {
            double d = Math.hypot(x / 18.0, z / 15.0), h = 6.5 - d * 8 + a.noise(x * 0.25, z * 0.25) * 4;
            if (h > -2) {
               a.f(x, -3, z, x, (int)Math.min(5, h), z, rock);
               if (h > 4) {
                  a.s(x, (int)Math.min(5, h), z, GRASS);
               }
            }
         }
      }
      sea(a, -24, -22, 24, 22, 3);
      a.disc(4, -2, 6.4, 1, 6, rock);
      for (int y = 7; y <= 32; y++) {
         double rad = 5.2 - (y - 7) * 0.075;
         a.tube(4, -2, rad, rad - 1.5, y, y, (y - 7) / 5 % 2 == 0 ? white : wool(14));
         a.disc(4, -2, rad - 1.5, y, y, 0);
         if ((y - 7) % 6 == 0) {
            a.disc(4, -2, rad - 1.5, y - 1, y - 1, SPRUCE.full);
         }
         double t = y * 0.55;
         for (double q = 0.9; q < rad - 1.4; q += 0.5) {
            a.s(4 + (int)Math.round(Math.cos(t) * q), y, -2 + (int)Math.round(Math.sin(t) * q), b(44, 5));
         }
         a.s(4, y, -2, SBRICK);
         if (y % 6 == 4) {
            for (int d = 0; d < 4; d++) {
               a.s(4 + DX[d] * (int)Math.round(rad - 0.7), y, -2 + DZ[d] * (int)Math.round(rad - 0.7), PANE);
            }
         }
      }
      a.disc(4, -2, 5.6, 33, 33, SMOOTH);
      a.disc(4, -2, 1.2, 33, 33, 0);
      a.over = false;
      a.tube(4, -2, 5.6, 4.6, 34, 34, NFENCE);
      a.disc(4, -2, 4.6, 32, 32, SBRICK);
      a.over = true;
      a.tube(4, -2, 3.3, 2.3, 34, 38, GLASS);
      for (int d = 0; d < 4; d++) {
         a.f(4 + DX[d] * 3, 34, -2 + DZ[d] * 3, 4 + DX[d] * 3, 38, -2 + DZ[d] * 3, NBRICK);
      }
      a.f(4, 34, -2, 4, 35, -2, IRON);
      a.f(3, 36, -3, 5, 37, -1, GLOW);
      a.disc(4, -2, 4, 39, 39, NBRICK);
      a.spire(4, -2, 40, cone(4.2, 5, 0.7), NET);
      a.f(4, 45, -2, 4, 48, -2, NFENCE);
      a.f(4, 7, 3, 4, 8, 3, 0);
      a.f(4, 7, 2, 4, 8, 4, 0);
      a.s(4, 7, 3, b(64, 3));
      a.s(4, 8, 3, b(64, 8));
      // keeper's cottage
      a.f(-13, 0, -6, -3, 5, 2, rock);
      ArchHomes.box(a, -12, -5, -4, 1, 6, 4, white);
      a.f(-11, 5, -4, -5, 5, 0, SPRUCE.full);
      a.gable(-12, -5, -4, 1, 10, 1, 1, "h1", NET, QTZ, white);
      a.window(-10, 7, 1, S, 2, 2, PANE, SPRUCE, b(134));
      a.shutters(-10, 7, 1, S, 2, 2);
      a.window(-12, 7, -1, W, 2, 2, PANE, SPRUCE, b(134));
      a.window(-7, 7, -5, N, 2, 2, PANE, SPRUCE, b(134));
      a.s(-6, 6, 1, b(64, 3));
      a.s(-6, 7, 1, b(64, 8));
      a.chimney(-12, -3, 8, 15, BRICK, BRK);
      a.room(-11, -4, -5, 0, 6, "living", 11);
      a.f(-11, 10, -2, -5, 10, -2, axis(SPRUCELOG, true));
      a.lamp(-8, 10, -2, 0);
      a.lamp(5, 12, -1, 0);
      a.f(-3, 5, 1, 3, 5, 4, a.mix(GRAVEL, 1, COBBLE, 1));
      a.f(-6, 5, 2, -4, 5, 3, a.mix(GRAVEL, 1, COBBLE, 1));
      // jetty
      for (int z = 6; z <= 21; z++) {
         int y = Math.max(1, 11 - z);
         a.f(-2, y + 1, z, 0, 9, z, 0);
         a.f(-2, y, z, 0, y, z, y > 1 ? st(COB, N) : SPRUCE.full);
         a.f(-2, 0, z, 0, y - 1, z, y > 1 ? rock : KEEP);
         if (y == 1 && z % 4 == 1) {
            a.f(-3, -3, z, -3, 2, z, SPRUCELOG);
            a.f(1, -3, z, 1, 2, z, SPRUCELOG);
         }
      }
      boat(a, 5, 1, 17);
      a.wild(-22, -20, 22, 20, 40, b(38, 3), b(37));
   }

   static void boat(Arch a, int x, int y, int z) {
      for (int i = -3; i <= 3; i++) {
         int w = Math.abs(i) == 3 ? 0 : 1;
         a.f(x - w, y - 1, z + i, x + w, y - 1, z + i, SPRUCE.full);
         a.s(x - w, y, z + i, i == -3 ? st(DARK, S) : i == 3 ? st(DARK, N) : st(DARK, E) ^ 1);
         a.s(x + w, y, z + i, i == -3 ? st(DARK, S) : i == 3 ? st(DARK, N) : st(DARK, W) ^ 1);
      }
      a.f(x - 1, y - 1, z, x + 1, y - 1, z, OAK.full);
      a.s(x, y, z, top(OAK));
   }

   static void fishingPier(Arch a) {
      int plank = a.mix(SPRUCE.full, 5, OAK.full, 1, DARK.full, 1);
      a.f(-24, 0, -20, 24, 0, -13, a.patch(SAND, GRASS, 45));
      a.f(-24, -1, -20, 24, -1, -13, SAND);
      a.f(-24, 0, -20, 24, 0, -18, GRASS);
      sea(a, -24, -12, 24, 22, 3);
      a.f(-14, 1, -14, 12, 1, 4, plank);
      a.f(-4, 1, 5, 0, 1, 20, plank);
      a.f(-14, 1, 14, 8, 1, 17, plank);
      for (int x = -14; x <= 12; x += 4) {
         for (int z = -12; z <= 4; z += 4) {
            a.f(x, -3, z, x, 0, z, SPRUCELOG);
         }
      }
      for (int z = 7; z <= 20; z += 4) {
         a.f(-4, -3, z, -4, 2, z, SPRUCELOG);
         a.f(0, -3, z, 0, 2, z, SPRUCELOG);
      }
      for (int x : new int[]{-14, -9, 4, 8}) {
         a.f(x, -3, 17, x, 2, 17, SPRUCELOG);
         a.f(x, -3, 14, x, 2, 14, SPRUCELOG);
      }
      int[] colors = {14, 11, 4, 13};
      int[][] huts = {{-14, -11, -8, -2, 4}, {-6, -12, 1, -4, 7}, {4, -10, 11, -2, 5}, {-13, 14, -9, 17, 0}};
      for (int k = 0; k < 3; k++) {
         int[] h = huts[k];
         int wall = clay(colors[k]);
         int y = 2 + h[4] - 4;
         if (y > 2) {
            ArchHomes.box(a, h[0], h[1], h[2], h[3], 2, y - 2, a.mix(SPRUCE.full, 1, DARK.full, 1));
         }
         a.f(h[0], y - 1, h[1], h[2], y - 1, h[3], plank);
         ArchHomes.box(a, h[0], h[1], h[2], h[3], y, 4, wall);
         for (int x : new int[]{h[0], h[2]}) {
            for (int z : new int[]{h[1], h[3]}) {
               a.f(x, 2, z, x, y + 3, z, wool(0));
            }
         }
         a.gableZ(h[0], h[1], h[2], h[3], y + 4, 1, 1, "1", k == 1 ? NET : SPRUCE.body(DARK.full), QTZ, wall);
         int c = (h[0] + h[2]) / 2;
         a.s(c, 2, h[3], b(64, 3));
         a.s(c, 3, h[3], b(64, 8));
         a.window(c + 1, y + 1, h[3], S, 2, 2, PANE, SPRUCE, b(156));
         a.window(h[0], y + 1, h[1] + 3, W, 2, 2, PANE, SPRUCE, b(156));
         a.window(h[2], y + 1, h[1] + 4, E, 2, 2, PANE, SPRUCE, b(156));
         a.room(h[0] + 1, h[1] + 1, h[2] - 1, h[3] - 1, y, k == 1 ? "living" : "store", colors[k]);
         a.f(h[0] + 1, y + 4, h[1] + 3, h[2] - 1, y + 4, h[1] + 3, axis(SPRUCELOG, true));
         a.lamp(c, y + 4, h[1] + 3, 0);
         if (y > 2) {
            a.f(h[0] + 1, 2, h[1] + 1, h[0] + 1, y - 1, h[1] + 1, b(65, 5));
         }
      }
      // crane and nets
      a.f(6, 2, 3, 6, 9, 3, SPRUCELOG);
      a.line(6, 9, 3, 6, 11, 9, SPRUCELOG | 12);
      a.f(6, 4, 9, 6, 10, 9, FENCE);
      a.s(6, 3, 9, b(54, 3));
      for (int x = -12; x <= -6; x++) {
         a.s(x, 5, 1, axis(SPRUCELOG, true));
         for (int y = 2; y < 5; y++) {
            a.s(x, y, 1, x == -12 || x == -6 ? SPRUCELOG : (x + y) % 3 == 0 ? 0 : WEB);
         }
      }
      a.f(9, 2, 0, 11, 2, 1, b(170));
      a.f(9, 2, 3, 10, 2, 3, SPRUCELOG | 12);
      a.s(9, 3, 3, SPRUCELOG | 12);
      trawler(a, 12, 13);
      boat(a, -8, 1, 9);
      boat(a, -18, 1, 0);
      a.lantern(-4, 3, 19, FENCE, 1);
      a.lantern(0, 3, 7, FENCE, 1);
      a.palm(20, 1, -17, 7, S);
      a.palm(-20, 1, -17, 6, E);
      a.wild(-24, -20, 24, -13, 24);
   }

   private static void trawler(Arch a, int x, int z) {
      for (int i = -7; i <= 7; i++) {
         double w = 2.6 * Math.sqrt(1 - Math.pow(Math.max(0, i) / 8.0, 2.4));
         int r = (int)Math.round(w), up = i > 4 ? 1 : 0;
         a.f(x - r, 0, z + i, x + r, 0, z + i, clay(14));
         a.f(x - r, 1, z + i, x + r, 1 + up, z + i, clay(11));
         a.f(x - r + 1, 1, z + i, x + r - 1, 2, z + i, 0);
         a.f(x - r + 1, 0, z + i, x + r - 1, 0, z + i, SPRUCE.full);
         a.s(x - r, 2 + up, z + i, b(44, 7));
         a.s(x + r, 2 + up, z + i, b(44, 7));
      }
      a.f(x - 1, 1, z - 5, x + 1, 4, z - 2, wool(0));
      a.f(x - 1, 3, z - 2, x + 1, 3, z - 2, PANE);
      a.f(x - 1, 3, z - 4, x - 1, 3, z - 3, PANE);
      a.f(x + 1, 3, z - 4, x + 1, 3, z - 3, PANE);
      a.f(x - 2, 5, z - 6, x + 2, 5, z - 1, b(44, 7));
      a.f(x, 5, z - 4, x, 7, z - 4, clay(14));
      a.f(x, 1, z + 2, x, 9, z + 2, FENCE);
      a.line(x, 9, z + 2, x, 4, z + 6, FENCE);
   }

   static void galleon(Arch a) {
      sea(a, -14, -30, 14, 32, 5);
      int hull = a.mix(SPRUCE.full, 6, DARK.full, 2, OAK.full, 1);
      for (int z = -24; z <= 22; z++) {
         double t = (z + 24) / 46.0, wide = 6.4 * Math.pow(Math.sin(Math.PI * Math.min(1, 0.32 + t * 0.68)), 0.6);
         int deck = z < -14 ? 8 : z > 13 ? 6 : 4;
         for (int y = -3; y <= deck + 1; y++) {
            double w = wide * Math.min(1, 0.42 + (y + 4) * 0.13);
            if (z > 12) {
               w *= Math.max(0, 1 - Math.pow((z - 12) / (9.0 + y * 0.5), 2));
            }
            if (z < -20 && y < 0) {
               continue;
            }
            int r = (int)Math.round(w);
            if (w <= 0.2) {
               continue;
            }
            a.f(-r, y, z, r, y, z, 0);
            boolean end = z == -24 || y == -3;
            int skin = y == 1 ? DARK.full : y == 4 ? axis(DARKLOG, false) : y == deck + 1 ? FENCE : hull;
            if (end && y <= deck) {
               a.f(-r, y, z, r, y, z, skin);
            }
            a.s(-r, y, z, skin);
            a.s(r, y, z, skin);
            if (y == deck || y == 0) {
               a.f(-r + 1, y, z, r - 1, y, z, SPRUCE.full);
            }
            if (y < 0) {
               a.s(0, y, z, DARK.full);
            }
         }
      }
      // close the stepped decks
      a.f(-5, 5, -14, 5, 7, -14, hull);
      a.f(-4, 5, 13, 4, 5, 13, hull);
      a.f(-2, 5, -14, -1, 6, -14, 0);
      a.flight(3, 5, -10, N, 4, 2, SPRUCE);
      a.flight(-2, 5, 11, S, 2, 2, SPRUCE);
      a.f(-4, 9, -13, 4, 9, -13, FENCE);
      a.f(3, 9, -13, 4, 9, -13, 0);
      for (int x = -4; x <= 4; x += 2) {
         a.f(x, 5, -24, x, 6, -24, PANE);
         a.s(x, 7, -24, GOLD);
      }
      a.f(-5, 4, -25, 5, 4, -25, su(DARK, S));
      a.f(-5, 8, -25, 5, 8, -25, GOLD);
      for (int x : new int[]{-5, 5}) {
         a.f(x, 9, -24, x, 11, -24, DARKLOG);
         a.s(x, 12, -24, GLOW);
      }
      for (int z = -11; z <= 10; z += 4) {
         for (int s : new int[]{-1, 1}) {
            int x = 0;
            while (x < 9 && a.g(s * (x + 1), 2, z) == 0) {
               x++;
            }
            a.s(s * (x + 1), 2, z, COAL);
            a.s(s * (x + 2), 2, z, COAL);
         }
      }
      mast(a, -17, 9, 25, 4);
      mast(a, -4, 5, 33, 6);
      mast(a, 9, 5, 28, 5);
      a.line(0, 7, 19, 0, 13, 29, SPRUCELOG | 12);
      for (int i = 0; i <= 9; i++) {
         a.f(0, 12 - i / 3 + 2, 26 - i, 0, 13 + i, 26 - i, wool(0));
      }
      a.line(0, 23, 11, 0, 13, 28, FENCE);
      a.f(-1, 5, 0, 1, 5, 2, DARK.full);
      a.f(-1, 5, 0, 1, 5, 2, b(96, 0));
      a.room(-4, -22, 4, -16, 5, "study", 14);
      a.room(-4, -12, 4, 10, 1, "store", -1);
      a.room(-3, -22, 3, -17, 1, "bed", 11);
      a.f(0, 9, -21, 0, 9, -21, FENCE);
      a.at(0, 11, -20, N, () -> {
         a.wheel(0, 0, 0, 1.5, 0.5, SPRUCE.full);
         a.s(0, 0, 0, SPRUCELOG);
         a.f(0, -2, 0, 0, -1, 0, SPRUCELOG);
      });
      for (int z = -8; z <= 8; z += 8) {
         a.lamp(0, 4, z, 0);
      }
      a.lamp(0, 8, -19, 0);
   }

   private static void mast(Arch a, int z, int y0, int y1, int w) {
      a.f(0, 0, z, 0, y1, z, SPRUCELOG);
      int[] yards = {y0 + (y1 - y0) / 2 + 1, y1 - 3};
      for (int k = 0; k < 2; k++) {
         int y = yards[k], r = w - k * 2 + 1, h = k == 0 ? (y1 - y0) / 2 - 3 : y1 - 3 - yards[0] - 2;
         a.f(-r - 1, y, z + 1, r + 1, y, z + 1, axis(SPRUCELOG, true));
         for (int i = 1; i <= h; i++) {
            int bulge = Math.min(i, (int)Math.round(1.9 * Math.sin(Math.PI * i / (h + 1.0))));
            for (int x = -r; x <= r; x++) {
               a.put(x, y - i, z + 1 + bulge, Math.abs(x) < 2 && k == 0 && i > 2 && i < h - 1 ? wool(14) : a.mix(wool(0), 9, wool(8), 1));
            }
         }
      }
      a.disc(0, z, 1.6, y1 - 1, y1 - 1, SPRUCE.full);
      a.f(0, y1 + 1, z, 0, y1 + 3, z, FENCE);
      a.f(0, y1 + 2, z - 3, 0, y1 + 3, z - 1, wool(14));
      for (int s : new int[]{-1, 1}) {
         a.line(s, y1 - 4, z, s * 5, y0, z - 2, FENCE);
      }
   }

   static void houseBridge(Arch a) {
      int stone = ArchHomes.wallStone(a);
      a.f(-33, 0, -14, -22, 0, 14, GRASS);
      a.f(22, 0, -14, 33, 0, 14, GRASS);
      for (int x : new int[]{-1, 1}) {
         for (int z = -14; z <= 14; z++) {
            int e = 22 - (int)Math.round(3 * a.noise(z * 0.2, x + 4));
            a.f(x * e, 0, z, x * 22, 0, z, GRASS);
            a.f(x * e, -3, z, x * 33, -1, z, DIRT);
            a.s(x * (e - 1), 0, z, GRAVEL);
            a.f(x * (e - 1), -3, z, x * (e - 1), -1, z, GRAVEL);
         }
      }
      sea(a, -21, -14, 21, 14, 3);
      for (int x = -27; x <= 27; x++) {
         int road = 8 - (int)Math.round(Math.max(0, Math.abs(x) - 4) * 0.33);
         int k = Math.floorMod(x + 21, 14) - 7;
         int arch = Math.abs(x) <= 21 ? (Math.abs(k) >= 6 ? -4 : (int)Math.round(road - 3 - (1 - Math.sqrt(Math.max(0, 1 - k * k / 36.0))) * 6)) : -1;
         a.f(x, Math.max(-3, arch + 1), -4, x, road, 4, stone);
         a.f(x, road, -2, x, road, 2, a.mix(COBBLE, 4, STONE, 2, GRAVEL, 1));
         a.f(x, road + 1, -4, x, road + 1, -4, stone);
         a.f(x, road + 1, 4, x, road + 1, 4, stone);
         if (Math.abs(x) <= 21 && Math.abs(k) >= 6) {
            for (int s : new int[]{-1, 1}) {
               a.f(x, -3, s * 5, x, 3, s * 5, stone);
               if (Math.abs(k) == 7) {
                  a.f(x, -3, s * 6, x, 2, s * 6, stone);
               }
               a.s(x, 4, s * 5, st(COB, s > 0 ? N : S));
            }
         }
      }
      int[][] homes = {{-13, -1, 14, 8}, {-6, -1, 1, 10}, {5, -1, 11, 7}, {12, -1, 13, 9}, {-16, 1, 13, 7}, {-8, 1, 4, 9}, {0, 1, 14, 7}, {8, 1, 11, 10}};
      for (int[] h : homes) {
         int s = h[1], c = h[0], z0 = s > 0 ? 3 : -8, z1 = s > 0 ? 8 : -3;
         int wall = h[2] == 14 ? clay(0) : h[2] == 13 ? wool(0) : h[2] == 1 ? clay(1) : h[2] == 4 ? b(24, 2) : clay(8);
         int y = 8 - (int)Math.round(Math.max(0, Math.abs(c) - 4) * 0.33) + 1;
         a.f(c - 3, y - 1, z0, c + 3, y - 1, z1, axis(DARKLOG, true));
         for (int x = c - 2; x <= c + 2; x += 2) {
            a.s(x, y - 2, s > 0 ? 6 : -6, su(COB, s > 0 ? N : S));
            a.s(x, y - 2, s > 0 ? 5 : -5, stone);
         }
         a.f(c - 2, y - 1, z0 + 1, c + 2, y - 1, z1 - 1, SPRUCE.full);
         a.storey(c - 3, z0, c + 3, z1, y, h[3] / 2, new Skin(DARKLOG, DARKLOG, wall, 0).win(PANE, 1, 2, 1, 3).sill(b(134)));
         a.f(c - 2, y + h[3] / 2, z0 + 1, c + 2, y + h[3] / 2, z1 - 1, SPRUCE.full);
         a.storey(c - 3, z0, c + 3, z1, y + h[3] / 2 + 1, 4, new Skin(DARKLOG, DARKLOG, wall, 0).win(PANE, 1, 2, 1, 3));
         a.walls(c - 3, y + h[3] / 2, z0, c + 3, y + h[3] / 2, z1, axis(DARKLOG, true));
         a.f(c - 2, y + h[3] / 2, z0 + 1, c + 2, y + h[3] / 2, z1 - 1, SPRUCE.full);
         a.gableZ(c - 3, z0, c + 3, z1, y + h[3] / 2 + 5, 1, 1, h[3] % 2 == 0 ? "h12" : "h1", h[2] % 2 == 0 ? BRK : SPRUCE.body(DARK.full), DARK, wall);
         a.at(c, 0, s > 0 ? z0 : z1, s > 0 ? N : S, () -> {
            a.f(-1, y, -1, 1, y + 2, 0, SPRUCE.full);
            a.s(0, y, -1, b(64, 3));
            a.s(0, y + 1, -1, b(64, 8));
            a.f(0, y, 0, 0, y + 1, 1, 0);
         });
         a.room(c - 1, z0 + 2, c + 1, z1 - 2, y, h[2] % 2 == 0 ? "shop" : "living", -1);
         a.room(c - 1, z0 + 2, c + 1, z1 - 2, y + h[3] / 2 + 1, "bed", -1);
         a.f(c - 1, y, s > 0 ? z1 - 2 : z0 + 2, c - 1, y + h[3] / 2, s > 0 ? z1 - 2 : z0 + 2, 0);
         a.f(c - 1, y, s > 0 ? z1 - 2 : z0 + 2, c - 1, y + h[3] / 2, s > 0 ? z1 - 2 : z0 + 2, LADDER);
         a.s(c + 1, y + h[3] / 2 - 1, (z0 + z1) / 2, GLOW);
         a.s(c + 1, y + h[3] / 2 + 4, (z0 + z1) / 2, GLOW);
      }
      for (int x : new int[]{-23, 23}) {
         for (int z : new int[]{-4, 4}) {
            a.f(x, 1, z, x, 6, z, stone);
            a.s(x, 7, z, GLOW);
            a.s(x, 8, z, b(44, 5));
         }
      }
      a.oak(-28, 1, 9, 6, OAKLOG, OAKLEAF);
      a.willow(28, 1, -9, 6);
      a.wild(-34, -15, 34, 15, 34, b(38, 1), b(37));
      a.ivy(-28, -1, -7, 28, 7, 7, 14);
   }

   static void suspension(Arch a) {
      for (int s : new int[]{-1, 1}) {
         for (int x = 40; x <= 50; x++) {
            for (int z = -10; z <= 10; z++) {
               int h = (int)Math.round(6 + 3 * a.noise(x * 0.2 * s + 9, z * 0.2)) - (x < 42 ? 3 : 0);
               a.f(s * x, -2, z, s * x, Math.min(8, h), z, a.mix(STONE, 5, COBBLE, 2));
               if (x > 41) {
                  a.s(s * x, Math.min(8, h), z, GRASS);
               }
            }
         }
      }
      sea(a, -50, -10, 50, 10, 4);
      int red = clay(14), steel = b(43, 8);
      for (int x = -50; x <= 50; x++) {
         a.f(x, 9, -5, x, 9, 5, Math.abs(x) % 6 == 0 ? steel : clay(9));
         a.f(x, 8, -5, x, 8, -5, red);
         a.f(x, 8, 5, x, 8, 5, red);
         a.f(x, 10, -3, x, 10, 3, b(44));
         if (x % 4 != 0) {
            a.s(x, 10, 0, b(44, 7));
         }
         a.f(x, 10, -5, x, 10, -5, steel);
         a.f(x, 10, 5, x, 10, 5, steel);
         a.s(x, 11, -5, NFENCE);
         a.s(x, 11, 5, NFENCE);
         double d = Math.abs(x) <= 24 ? 12.5 + 21.5 * Math.pow(x / 24.0, 2) : 12 + 22 * Math.pow((50 - Math.abs(x)) / 26.0, 1.3);
         int c = (int)Math.round(d);
         for (int z : new int[]{-5, 5}) {
            a.s(x, c, z, red);
            double n = Math.abs(x) + 1 <= 24 ? 12.5 + 21.5 * Math.pow((Math.abs(x) + 1) / 24.0, 2) : d;
            a.f(x, c, z, x, (int)Math.min(34, Math.max(c, Math.round(n) - 1)), z, red);
            if (x % 3 == 0 && c > 12) {
               a.f(x, 12, z, x, c - 1, z, NFENCE);
            }
         }
      }
      for (int x : new int[]{-24, 24}) {
         a.f(x - 3, -4, -8, x + 3, 2, 8, a.mix(SBRICK, 4, STONE, 1));
         a.f(x - 2, 3, -7, x + 2, 3, 7, b(44, 5));
         for (int z : new int[]{-6, 6}) {
            a.f(x - 1, 3, z - 1, x + 1, 24, z + 1, red);
            a.f(x - 1, 25, z, x + 1, 36, z, red);
            a.f(x, 37, z, x, 37, z, b(44, 6));
            a.s(x, 38, z, GLOW);
            a.s(x, 37, z, NBRICK);
         }
         for (int y : new int[]{7, 18, 27, 34}) {
            a.f(x, y, -5, x, y + 1, 5, red);
            a.s(x, y - 1, -5, su(NET, N));
            a.s(x, y - 1, 5, su(NET, S));
         }
         a.f(x, 10, -5, x, 17, 5, 0);
         a.f(x, 10, -3, x, 10, 3, b(44));
      }
      for (int x = -44; x <= 44; x += 11) {
         for (int z : new int[]{-4, 4}) {
            a.f(x, 10, z, x, 14, z, NFENCE);
            a.s(x, 15, z, GLOW);
         }
      }
      a.spruce(46, 9, 8, 8, false);
      a.oak(-46, 9, -8, 5, OAKLOG, OAKLEAF);
      a.wild(-50, -10, 50, 10, 34, b(37));
   }

   static void station(Arch a) {
      int brick = BRICK, trim = b(24, 2);
      a.f(-34, 0, -10, 34, 0, 20, ArchTown.paving(a));
      a.f(-34, 0, -30, 34, 0, -11, GRAVEL);
      a.f(-20, 1, -8, 20, 1, 8, SBRICK);
      Skin sk = new Skin(trim, trim, brick, SBRICK).win(PANE, 2, 4, 1, 5).sill(b(128)).head(SND);
      a.storey(-30, -7, -10, 7, 1, 7, sk);
      a.storey(10, -7, 30, 7, 1, 7, sk);
      for (int s : new int[]{-1, 1}) {
         a.f(s * 28, 8, -5, s * 12, 8, 5, SPRUCE.full);
         a.ring(s > 0 ? 9 : -31, 8, -8, s > 0 ? 31 : -9, 8, SND, true, true);
         a.gable(s > 0 ? 10 : -30, -7, s > 0 ? 30 : -10, 7, 9, 1, 0, "h1h", NET, SND, brick);
         for (int k = 0; k < 2; k++) {
            a.dormer(s * (15 + k * 9), 9, 7, S, 5, 3, 4, brick, PANE, NET);
         }
      }
      ArchHomes.box(a, -11, -9, 11, 9, 1, 16, brick);
      a.f(-10, 1, -8, 10, 1, 8, a.mix(b(155), 1, clay(9), 1));
      a.f(-10, 2, -8, 10, 16, 8, 0);
      for (int x : new int[]{-11, -6, 6, 11}) {
         for (int z : new int[]{-10, 10}) {
            a.f(x, 1, z, x, 15, z, trim);
            a.s(x, 16, z, SND.slab);
         }
      }
      a.ring(-12, 16, -10, 12, 10, SND, true, true);
      a.hip(-11, -9, 11, 9, 17, 1, "h22hh", NET, 0);
      for (int s : new int[]{S, N}) {
         a.at(0, 0, 0, s, () -> {
            for (int x = -4; x <= 4; x++) {
               int h = 9 + (int)Math.round(Math.sqrt(20 - x * x));
               a.f(x, 2, 9, x, h, 9, Math.abs(x) % 2 == 0 ? PANE : GLASS);
               a.s(x, h + 1, 9, trim);
               a.s(x, 6, 9, trim);
            }
            a.f(-5, 2, 9, -5, 11, 9, trim);
            a.f(5, 2, 9, 5, 11, 9, trim);
            for (int x : new int[]{-3, 0, 2}) {
               a.s(x, 2, 9, b(64, 3));
               a.s(x, 3, 9, b(64, 8));
               a.s(x + 1, 2, 9, b(64, 3));
               a.s(x + 1, 3, 9, b(64, 9));
            }
            a.f(-3, 1, 10, 3, 1, 10, st(SBR, N));
            a.f(-3, 17, 9, 3, 20, 9, trim);
            a.f(-2, 21, 9, 2, 21, 9, trim);
            a.wheel(0, 18.5, 10, 2.2, -1, b(155));
            a.wheel(0, 18.5, 10, 2.6, 2.1, NBRICK);
            a.f(0, 18, 11, 0, 19, 11, NFENCE);
            a.s(1, 18, 11, NFENCE);
            a.f(-3, 22, 9, 3, 22, 9, b(44, 1));
         });
      }
      // tracks and platforms
      for (int z : new int[]{-14, -24}) {
         for (int x = -34; x <= 34; x++) {
            a.s(x, 0, z, GRAVEL);
            a.f(x, 0, z - 1, x, 0, z + 1, x % 2 == 0 ? axis(SPRUCELOG, false) : GRAVEL);
            a.s(x, 1, z, b(66, 1));
         }
      }
      a.f(-34, 1, -12, 34, 1, -10, b(43));
      a.f(-34, 1, -12, 34, 1, -12, b(24, 2));
      a.f(-34, 1, -21, 34, 1, -17, b(43));
      a.f(-34, 1, -21, 34, 1, -21, b(24, 2));
      a.f(-34, 1, -17, 34, 1, -17, b(24, 2));
      for (int x = -30; x <= 30; x += 6) {
         a.f(x, 2, -19, x, 7, -19, NFENCE);
         a.f(x, 2, -19, x, 2, -19, NBRICK);
         for (int i = 1; i < 3; i++) {
            a.s(x, 5 + i, -19 - i, NFENCE);
            a.s(x, 5 + i, -19 + i, NFENCE);
         }
         a.s(x, 7, -19, NBRICK);
         a.lamp(x + 3, 8, -19, 0);
         a.f(x + 2, 2, -19, x + 4, 2, -19, st(SPRUCE, N));
      }
      a.f(-32, 8, -22, 32, 8, -16, DARK.full);
      a.f(-32, 9, -20, 32, 9, -18, NET.slab);
      a.f(-32, 8, -23, 32, 8, -23, su(DARK, S));
      a.f(-32, 8, -15, 32, 8, -15, su(DARK, N));
      locomotive(a, 12, -24);
      a.at(-2, 0, -24, S, () -> wagon(a, 0, clay(13)));
      a.at(-16, 0, -24, S, () -> wagon(a, 0, clay(14)));
      // interior
      a.f(-9, 2, -4, -9, 4, 4, SPRUCE.full);
      a.f(-9, 3, -3, -9, 3, 3, BARS);
      a.f(-10, 2, -6, -10, 4, -5, 0);
      a.f(-11, 2, -7, -10, 4, -6, 0);
      a.f(10, 2, -1, 12, 4, 1, 0);
      a.f(-12, 2, -1, -11, 4, 1, 0);
      for (int z = -4; z <= 4; z += 4) {
         a.f(2, 2, z, 6, 2, z, st(SPRUCE, z > 0 ? S : N));
      }
      a.room(13, -5, 28, 5, 1, "tavern", 14);
      a.room(-28, -5, -13, 5, 1, "store", -1);
      a.disc(0, 0, 2.3, 13, 13, GLOW);
      a.chain(0, 14, 0, NFENCE);
      for (int x : new int[]{-24, -17, 17, 24}) {
         a.lamp(x, 8, 0, 1);
         a.lantern(x, 1, 13, NFENCE, 3);
      }
      a.f(-8, 0, 13, -14, 0, 18, GRASS);
      a.f(8, 0, 13, 14, 0, 18, GRASS);
      a.oak(-11, 1, 16, 6, OAKLOG, OAKLEAF);
      a.oak(11, 1, 16, 6, OAKLOG, OAKLEAF);
   }

   /** Steam engine heading to +x. */
   static void locomotive(Arch a, int x, int z) {
      int black = COAL;
      a.at(x, 0, z, E, () -> {
         for (int i = 0; i <= 12; i++) {
            a.f(-1, 2, i, 1, 2, i, NBRICK);
         }
         for (int s : new int[]{-2, 2}) {
            for (int i : new int[]{1, 4, 7}) {
               a.at(s, 2, i, s > 0 ? W : E, () -> a.wheel(0, 0, 0, 1.2, -1, clay(14)));
            }
            a.f(s, 2, 1, s, 2, 7, IRON);
            a.s(s, 2, 10, clay(14));
         }
         a.f(-1, 3, 3, 1, 5, 11, black);
         a.f(0, 6, 3, 0, 6, 11, b(44));
         a.f(-1, 3, 12, 1, 5, 12, OBSIDIAN);
         a.s(0, 4, 13, GLOW);
         for (int i : new int[]{5, 8}) {
            a.f(-1, 5, i, 1, 5, i, GOLD);
         }
         a.f(0, 6, 10, 0, 7, 10, black);
         a.s(0, 8, 10, NET.slab);
         a.s(0, 8, 10, WALL);
         a.s(0, 6, 6, GOLD);
         a.f(-1, 2, 13, 1, 2, 13, st(NET, N));
         a.f(-2, 3, -1, 2, 6, 2, clay(13));
         a.f(-1, 3, -1, 1, 6, 1, 0);
         a.f(-2, 5, 0, -2, 5, 1, 0);
         a.f(2, 5, 0, 2, 5, 1, 0);
         a.f(-1, 5, 2, 1, 5, 2, PANE);
         a.f(-2, 7, -1, 2, 7, 3, NET.slab);
         a.f(-1, 2, -7, 1, 2, -2, NBRICK);
         a.f(-2, 3, -7, 2, 5, -3, clay(13));
         a.f(-1, 4, -6, 1, 5, -4, COAL);
         a.f(-1, 5, -4, 1, 5, -4, 0);
         for (int s : new int[]{-2, 2}) {
            a.s(s, 2, -6, clay(14));
            a.s(s, 2, -4, clay(14));
         }
         a.f(-1, 2, -1, 1, 2, 2, SPRUCE.full);
      });
   }

   private static void wagon(Arch a, int z, int color) {
      a.f(-6, 2, z - 1, 6, 2, z + 1, NBRICK);
      a.f(-6, 3, z - 2, 6, 6, z + 2, color);
      a.f(-5, 3, z - 1, 5, 6, z + 1, 0);
      a.f(-5, 2, z - 1, 5, 2, z + 1, SPRUCE.full);
      for (int s : new int[]{-2, 2}) {
         for (int x = -4; x <= 4; x += 2) {
            a.s(x, 5, z + s, PANE);
         }
         a.f(-6, 4, z + s, 6, 4, z + s, b(24, 2));
         for (int x : new int[]{-5, -4, 4, 5}) {
            a.s(x, 2, z + s, clay(14));
         }
         a.f(-6, 7, z + s, 6, 7, z + s, NET.slab);
      }
      a.f(-6, 7, z - 1, 6, 7, z + 1, NBRICK);
      a.f(7, 2, z, 7, 2, z, IRON);
      a.f(-4, 3, z - 1, -4, 3, z - 1, st(SPRUCE, W));
      a.f(4, 3, z + 1, 4, 3, z + 1, st(SPRUCE, E));
      a.s(0, 6, z, GLOW);
      a.s(6, 3, z, b(64, 2));
      a.s(6, 4, z, b(64, 8));
   }

   static void viaduct(Arch a) {
      int stone = a.patch(a.mix(SBRICK, 6, STONE, 1, b(98, 2), 1), a.mix(SBMOSS, 2, MOSSY, 1), 24);
      for (int x = -46; x <= 46; x++) {
         for (int z = -13; z <= 13; z++) {
            double h = 18 * Math.pow(Math.abs(x) / 46.0, 2.6) + 2.4 * a.noise(x * 0.12, z * 0.12) - 1;
            int top = (int)Math.round(h);
            a.f(x, -2, z, x, top, z, DIRT);
            a.s(x, top, z, GRASS);
         }
      }
      for (int z = -14; z <= 14; z++) {
         int c = (int)Math.round(2 * Math.sin(z * 0.2));
         a.f(c - 4, -1, z, c + 4, 2, z, 0);
         a.f(c - 3, -1, z, c + 3, 0, z, WATER);
         a.f(c - 4, -2, z, c + 4, -2, z, GRAVEL);
         a.s(c - 4, -1, z, GRAVEL);
         a.s(c + 4, -1, z, GRAVEL);
      }
      for (int x = -46; x <= 46; x++) {
         int k = Math.floorMod(x + 5, 11) - 5;
         int arch = Math.abs(k) == 5 ? -3 : 19 - (int)Math.round(4 - Math.sqrt(17 - k * k));
         a.f(x, arch + 1, -2, x, 21, 2, stone);
         if (Math.abs(k) == 5) {
            a.f(x, -2, -3, x, 13, 3, stone);
            a.s(x, 14, 3, st(SBR, N));
            a.s(x, 14, -3, st(SBR, S));
         }
         a.s(x, 21, 3, su(SBR, N));
         a.s(x, 21, -3, su(SBR, S));
         a.f(x, 22, -3, x, 22, 3, SMOOTH);
         a.f(x, 22, -1, x, 22, 1, x % 2 == 0 ? axis(SPRUCELOG, false) : GRAVEL);
         a.s(x, 23, 0, b(66, 1));
         a.s(x, 23, -3, Math.abs(k) == 5 ? SBCHISEL : WALL);
         a.s(x, 23, 3, Math.abs(k) == 5 ? SBCHISEL : WALL);
         if (x % 22 == 0) {
            a.f(x, 24, 3, x, 26, 3, NFENCE);
            a.s(x, 27, 3, GLOW);
         }
      }
      a.at(0, 22, 0, S, () -> {
         locomotive(a, 10, 0);
         a.at(-4, 0, 0, S, () -> wagon(a, 0, clay(11)));
         a.at(-18, 0, 0, S, () -> wagon(a, 0, clay(11)));
      });
      int[][] t = {{-34, -10}, {-28, 9}, {-38, 8}, {30, -9}, {37, 9}, {25, 10}, {-20, -10}, {41, -8}};
      for (int i = 0; i < t.length; i++) {
         int y = 20;
         while (a.air(t[i][0], y, t[i][1])) {
            y--;
         }
         if (i % 3 == 2) {
            a.oak(t[i][0], y + 1, t[i][1], 6, OAKLOG, OAKLEAF);
         } else {
            a.spruce(t[i][0], y + 1, t[i][1], 8 + i % 4, false);
         }
      }
      a.wild(-46, -13, 46, 13, 44, b(38, 0), b(37), b(38, 3));
      a.ivy(-40, 2, -5, 40, 20, 5, 18);
   }

   static void coveredBridge(Arch a) {
      a.f(-24, 0, -12, -10, 0, 12, GRASS);
      a.f(10, 0, -12, 24, 0, 12, GRASS);
      a.f(-24, -2, -12, -11, -1, 12, DIRT);
      a.f(11, -2, -12, 24, -1, 12, DIRT);
      for (int z = -12; z <= 12; z++) {
         int q = (int)Math.round(2.5 * a.noise(z * 0.2, 2)), p = (int)Math.round(2.5 * a.noise(z * 0.2, 9));
         a.f(-10, -2, z, -10 + q, 0, z, a.mix(GRAVEL, 2, GRASS, 2, STONE, 1));
         a.f(10 - p, -2, z, 10, 0, z, a.mix(GRAVEL, 2, GRASS, 2, STONE, 1));
      }
      sea(a, -10, -12, 10, 12, 3);
      int stone = ArchHomes.rubble(a), red = clay(14);
      for (int s : new int[]{-1, 1}) {
         a.f(s * 8, -3, -4, s * 14, 1, 4, stone);
         for (int i = 0; i < 2; i++) {
            a.f(s * (15 + i), 0, -3, s * (15 + i), 1 - i, 3, stone);
            a.f(s * (15 + i), 1 - i, -2, s * (15 + i), 1 - i, 2, a.mix(GRAVEL, 1, COBBLE, 1));
         }
      }
      a.f(-14, 2, -3, 14, 2, 3, SPRUCE.full);
      a.f(-14, 1, -3, 14, 1, -3, axis(SPRUCELOG, true));
      a.f(-14, 1, 3, 14, 1, 3, axis(SPRUCELOG, true));
      a.f(15, 1, -2, 15, 1, 2, st(SPRUCE, W));
      a.f(15, 2, -2, 15, 2, 2, st(SPRUCE, W));
      a.f(-15, 2, -2, -15, 2, 2, st(SPRUCE, E));
      for (int x : new int[]{16, -16}) {
         a.f(x, 1, -2, x, 1, 2, st(SPRUCE, x > 0 ? W : E));
      }
      for (int z : new int[]{-4, 4}) {
         for (int x = -14; x <= 14; x++) {
            a.f(x, 2, z, x, 6, z, x % 7 == 0 ? SPRUCELOG : red);
            if (x % 7 != 0) {
               a.s(x, 5, z, 0);
            }
         }
      }
      a.gable(-14, -4, 14, 4, 7, 1, 1, "h1", SPRUCE.body(SPRUCE.full), QTZ, red);
      for (int x : new int[]{-14, 14}) {
         a.f(x, 3, -3, x, 6, 3, 0);
         a.f(x, 7, -2, x, 7, 2, 0);
         a.s(x, 6, -3, su(NET, N) & ~3 | S);
         a.f(x, 8, -1, x, 8, 1, wool(0));
      }
      for (int x = -7; x <= 7; x += 7) {
         a.f(x, 7, -4, x, 7, 4, axis(SPRUCELOG, false));
         a.s(x, 6, 0, GLOW);
      }
      a.path(-16, 0, -24, 2, 4, ArchHomes.trail(a));
      a.path(16, 0, 24, -2, 4, ArchHomes.trail(a));
      a.oak(-18, 1, -8, 7, OAKLOG, a.mix(OAKLEAF, 1, ACACIALEAF, 1));
      a.oak(18, 1, 8, 7, OAKLOG, ACACIALEAF);
      a.birch(17, 1, -9, 7);
      a.birch(-19, 1, 9, 6);
      a.rock(-9, 0, 8, 1.6, stone);
      a.rock(8, 0, -8, 1.8, stone);
      a.wild(-25, -13, 25, 13, 40, b(38, 1), b(37), b(38, 5));
   }
}
