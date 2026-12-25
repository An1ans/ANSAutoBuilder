package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Castles, towers and temples. */
final class ArchCastles {
   private ArchCastles() {
   }

   /** Round tower with loopholes, a corbelled crown and a spire (h 0 = open battlements). */
   static void tower(Arch a, int x, int z, double rad, int y0, int y1, int wall, M roof, int h) {
      a.tube(x, z, rad, rad - 1.6, y0, y1, wall);
      a.disc(x, z, rad - 1.6, y0 + 1, y1, 0);
      a.disc(x, z, rad - 1.6, y0, y0, STONE);
      for (int y = y0 + 7; y < y1 - 2; y += 7) {
         a.disc(x, z, rad - 1.6, y, y, SPRUCE.full);
         a.s(x, y - 1, z, GLOW);
      }
      for (int y = y0 + 3; y < y1 - 2; y += 7) {
         for (int d = 0; d < 4; d++) {
            for (int k = (int)rad - 2; k <= rad + 1; k++) {
               a.f(x + DX[d] * k, y, z + DZ[d] * k, x + DX[d] * k, y + 1, z + DZ[d] * k, k >= rad - 1 && k < rad ? BARS : 0);
            }
         }
      }
      a.tube(x, z, rad + 1, rad - 0.2, y1, y1 + 1, wall);
      a.disc(x, z, rad - 0.2, y1, y1, SPRUCE.full);
      for (int k = 0; k < 24; k++) {
         double t = k * Math.PI / 12;
         int px = x + (int)Math.round(Math.cos(t) * (rad + 0.5)), pz = z + (int)Math.round(Math.sin(t) * (rad + 0.5));
         a.put(px, y1 - 1, pz, su(COB, Math.abs(Math.cos(t)) > 0.7 ? (Math.cos(t) > 0 ? W : E) : Math.sin(t) > 0 ? N : S));
         if (h > 0 ? k % 6 == 0 : k % 3 != 0) {
            a.f(px, y1 + 2, pz, px, y1 + (h > 0 ? 4 : 2), pz, wall);
         }
      }
      int lx = x + (int)(rad - 2);
      a.f(lx, y0 + 1, z, lx, y1, z, b(65, 4));
      if (h > 0) {
         a.disc(x, z, rad + 1, y1 + 5, y1 + 5, SPRUCE.full);
         a.spire(x, z, y1 + 6, cone(rad + 2, h, 0.95), roof);
         a.f(x, y1 + 6 + h, z, x, y1 + 8 + h, z, NFENCE);
         a.s(x, y1 + 4, z, GLOW);
      }
   }

   /** Curtain wall along x between two points of the same z; the parapet looks to +z. */
   static void curtain(Arch a, int x, int z, int dir, int n, int y0, int y1, int wall) {
      a.at(x, 0, z, dir, () -> {
         a.f(0, y0, -2, n - 1, y1, 0, wall);
         for (int i = 0; i < n; i++) {
            a.put(i, y1, 1, su(COB, N));
            a.s(i, y1 + 1, 1, wall);
            if (i % 3 != 2) {
               a.s(i, y1 + 2, 1, wall);
            }
            a.put(i, y1, -3, su(SPRUCE, S));
            if (i % 6 == 3) {
               a.f(i, y0, 1, i, y1 - 3, 1, wall);
               a.s(i, y1 - 2, 1, st(COB, N));
            }
         }
      });
   }

   static void rockCastle(Arch a) {
      int wall = ArchHomes.wallStone(a), rock = a.mix(STONE, 6, COBBLE, 2, b(98, 2), 1, b(1), 2);
      M blue = NET;
      for (int x = -34; x <= 34; x++) {
         for (int z = -32; z <= 34; z++) {
            double d = Math.hypot(x / 29.0, (z + 2) / 26.0), n = a.noise(x * 0.12, z * 0.12), m = a.noise(x * 0.4, z * 0.4);
            double h = d < 0.78 ? 12 : 12 - (d - 0.78) * 46 - n * 3 + m * 2;
            if (h > -2.5 + n * 2) {
               int top = (int)Math.round(Math.max(0, Math.min(12, h)));
               a.f(x, 0, z, x, top, z, rock);
               if (d < 0.78 || m > 0.62) {
                  a.s(x, top, z, GRASS);
               }
            }
         }
      }
      tower(a, -19, -14, 4.6, 8, 27, wall, blue, 11);
      tower(a, 19, -13, 4.6, 8, 24, wall, blue, 10);
      tower(a, -18, 13, 4, 8, 22, wall, blue, 9);
      tower(a, 19, 11, 5.2, 8, 30, wall, blue, 13);
      curtain(a, -15, 14, S, 30, 8, 19, wall);
      curtain(a, 15, -14, N, 30, 8, 19, wall);
      curtain(a, 20, 6, E, 14, 8, 19, wall);
      curtain(a, -20, -10, W, 20, 8, 19, wall);
      // gatehouse
      for (int x : new int[]{-5, 5}) {
         tower(a, x, 15, 3.4, 5, 24, wall, blue, 8);
      }
      a.f(-2, 5, 11, 2, 22, 16, wall);
      a.f(-1, 13, 9, 1, 17, 17, 0);
      a.f(-1, 12, 9, 1, 12, 17, STONE);
      a.f(-1, 16, 16, 1, 17, 16, BARS);
      a.s(-1, 17, 17, su(SBR, W));
      a.s(1, 17, 17, su(SBR, E));
      a.crenel(-2, 23, 11, 2, 17, wall, b(44, 5));
      // ramp
      for (int i = 0; i <= 12; i++) {
         a.f(-2, -1, 18 + i, 2, 12 - i, 18 + i, rock);
         a.f(-2, 12 - i, 18 + i, 2, 12 - i, 18 + i, st(COB, N));
         a.f(-3, -1, 18 + i, -3, 13 - i, 18 + i, wall);
         a.f(3, -1, 18 + i, 3, 13 - i, 18 + i, wall);
      }
      // great hall with a tall roof
      a.f(-15, 12, -12, 3, 12, -3, STONE);
      a.storey(-15, -12, 3, -3, 13, 9, new Skin(SBRICK, SBRICK, wall, SBRICK).win(pane(1), 2, 5, 2, 5).sill(b(109)).head(SBR));
      a.gable(-15, -12, 3, -3, 22, 1, 1, "h2", blue, SBR, wall);
      a.f(-13, 22, -10, 1, 22, -5, SPRUCE.full);
      a.door(-6, 13, -3, S, 2, 64, SBRICK, SBR);
      a.f(-12, 13, -8, 0, 13, -7, su(DARK, N));
      a.f(-12, 13, -9, 0, 13, -9, st(SPRUCE, N));
      a.f(-12, 13, -6, 0, 13, -6, st(SPRUCE, S));
      a.room(-13, -10, 1, -5, 13, "tavern", 14);
      a.room(-13, -10, 1, -5, 23, "store", -1);
      a.lamp(-10, 22, -7, 2);
      a.lamp(-2, 22, -7, 2);
      // keep
      ArchHomes.box(a, 5, -13, 16, -2, 12, 24, wall);
      for (int y : new int[]{12, 18, 24, 30}) {
         a.f(6, y, -12, 15, y, -3, y == 12 ? STONE : SPRUCE.full);
         a.lamp(10, y + 6, -7, 0);
         a.window(8, y + 2, -2, S, 1, 3, pane(1), SBR, b(109));
         a.window(12, y + 2, -2, S, 1, 3, pane(1), SBR, b(109));
         a.window(9, y + 2, -13, N, 1, 3, pane(1), SBR, b(109));
         a.window(16, y + 2, -7, E, 1, 3, pane(1), SBR, b(109));
         a.window(5, y + 2, -7, W, 1, 3, pane(1), SBR, b(109));
      }
      for (int x : new int[]{5, 16}) {
         for (int z : new int[]{-13, -2}) {
            a.f(x + (x > 9 ? 1 : -1), 12, z, x + (x > 9 ? 1 : -1), 30, z, SBRICK);
            a.f(x, 12, z + (z > -5 ? 1 : -1), x, 30, z + (z > -5 ? 1 : -1), SBRICK);
         }
      }
      a.ring(4, 36, -14, 17, -1, SBR, true, true);
      a.f(4, 37, -14, 17, 37, -1, wall);
      a.f(6, 38, -12, 15, 39, -3, wall);
      a.crenel(4, 38, -14, 17, -1, wall, b(44, 5));
      a.hip(6, -12, 15, -3, 40, 0, "2", blue, 0);
      a.f(10, 48, -8, 10, 54, -8, FENCE);
      a.f(11, 53, -8, 13, 54, -8, wool(14));
      for (int k = 0; k < 4; k++) {
         a.flight(7, 13 + 6 * k, -4 - k % 2 * 6, k % 2 == 0 ? N : S, 6, 1, SPRUCE);
      }
      a.f(9, 13, -2, 10, 15, -2, 0);
      a.s(9, 13, -2, b(64, 3));
      a.s(9, 14, -2, b(64, 8));
      a.s(10, 13, -2, SBRICK);
      a.f(10, 14, -2, 10, 15, -2, SBRICK);
      a.s(9, 15, -2, SBRICK);
      a.room(6, -12, 15, -3, 13, "store", -1);
      a.room(6, -12, 15, -3, 19, "study", 11);
      a.room(6, -12, 15, -3, 25, "bed", 14);
      a.room(6, -12, 15, -3, 31, "library", -1);
      // courtyard
      a.path(0, 9, 0, -1, 4, a.mix(COBBLE, 2, GRAVEL, 2, STONE, 1));
      a.f(-2, 12, -1, 2, 12, 12, a.mix(COBBLE, 2, GRAVEL, 2, STONE, 1));
      a.tube(9, 6, 1.6, 0.8, 13, 13, COBBLE);
      a.s(9, 12, 6, WATER);
      a.f(8, 14, 6, 8, 15, 6, FENCE);
      a.f(10, 14, 6, 10, 15, 6, FENCE);
      a.f(8, 16, 6, 10, 16, 6, SPRUCE.slab);
      a.f(-14, 12, 4, -8, 12, 9, DIRT);
      for (int x : new int[]{-14, -8}) {
         a.f(x, 13, 9, x, 15, 9, SPRUCELOG);
         a.f(x, 13, 4, x, 16, 4, SPRUCELOG);
      }
      a.f(-15, 17, 4, -7, 17, 5, SPRUCE.slab);
      a.f(-15, 16, 6, -7, 16, 7, top(SPRUCE));
      a.f(-15, 16, 8, -7, 16, 10, SPRUCE.slab);
      a.f(-13, 13, 5, -9, 13, 5, b(170));
      a.oak(12, 13, 1, 5, OAKLOG, OAKLEAF);
      a.wild(-34, -34, 34, 36, 26, b(38, 0), b(37));
      a.spruce(-27, 2, 13, 9, false);
      a.ivy(-26, 9, -22, 26, 22, 20, 16);
   }

   static void gateDrawbridge(Arch a) {
      int wall = a.patch(a.mix(SANDSTONE, 5, b(24, 2), 4, COBBLE, 1), a.mix(COBBLE, 2, SBRICK, 1), 25);
      a.plot(0, -2, 24, 19, GRASS);
      for (int z = 5; z <= 12; z++) {
         for (int x = -26; x <= 26; x++) {
            int q = z + (int)Math.round(Math.sin(x * 0.2));
            if (!a.air(x, 0, q)) {
               a.s(x, 0, q, WATER);
               a.s(x, -1, q, WATER);
               a.s(x, -2, q, a.mix(CLAY, 1, GRAVEL, 2));
            }
         }
      }
      for (int x : new int[]{-9, 9}) {
         ArchHomes.box(a, x - 4, -8, x + 4, 2, 1, 20, wall);
         for (int y : new int[]{7, 14, 20}) {
            a.f(x - 3, y, -7, x + 3, y, 1, SPRUCE.full);
            a.lamp(x, y, -3, 0);
            a.window(x, y - 4, 2, S, 1, 3, 0, null, 0);
            a.window(x, y - 4, -8, N, 1, 3, PANE, SND, b(128));
            a.s(x, y - 1, 3, su(SND, N));
         }
         a.ring(x - 5, 20, -9, x + 5, 3, SND, true, true);
         a.f(x - 5, 21, -9, x + 5, 21, 3, wall);
         a.crenel(x - 5, 22, -9, x + 5, 3, wall, b(44, 1));
         a.f(x - 3, 21, -6, x + 3, 22, 0, wall);
         a.hip(x - 3, -7, x + 3, 1, 23, 0, "h222", BRK, 0);
         a.f(x, 1, -8, x, 2, -8, 0);
         a.f(x + 3, 1, -5, x + 3, 21, -5, b(65, 4));
         for (int k : new int[]{x - 4, x + 4}) {
            for (int i = 0; i < 4; i++) {
               a.f(k, 1, 3, k, 9 - i * 3, 3 + i / 2, wall);
            }
         }
         a.room(x - 3, -7, x + 2, 1, 8, "store", -1);
         a.room(x - 3, -7, x + 2, 1, 15, "work", -1);
      }
      a.f(-4, 1, -6, 4, 14, 1, wall);
      a.f(-2, 1, -6, 2, 6, 1, 0);
      a.f(-2, 0, -8, 2, 0, 4, a.mix(COBBLE, 2, STONE, 1));
      for (int z = -6; z <= 1; z++) {
         a.s(-2, 6, z, su(SND, W));
         a.s(2, 6, z, su(SND, E));
      }
      a.f(-2, 4, -1, 2, 6, -1, BARS);
      a.f(-4, 9, -5, 4, 13, 0, 0);
      a.f(-4, 8, -5, 4, 8, 0, SPRUCE.full);
      a.f(-5, 9, -3, -5, 10, -3, 0);
      a.f(5, 9, -3, 5, 10, -3, 0);
      a.lamp(0, 14, -2, 1);
      a.window(-1, 10, 1, S, 3, 2, BARS, SND, b(128));
      a.crenel(-5, 15, -7, 5, 2, wall, b(44, 1));
      a.f(-2, 11, 2, -2, 14, 2, wool(14));
      a.f(2, 11, 2, 2, 14, 2, wool(14));
      // drawbridge on chains
      a.f(-2, 0, 4, 2, 0, 13, DARK.full);
      a.f(-2, 0, 4, -2, 0, 13, axis(SPRUCELOG, false));
      a.f(2, 0, 4, 2, 0, 13, axis(SPRUCELOG, false));
      for (int x : new int[]{-3, 3}) {
         a.line(x, 9, 2, x, 1, 12, BARS);
         a.s(x, 0, 12, DARK.full);
         a.s(x, 0, 11, DARK.full);
      }
      curtain(a, -24, 1, S, 11, 1, 9, wall);
      curtain(a, 14, 1, S, 11, 1, 9, wall);
      a.path(0, 13, 1, 20, 4, ArchHomes.trail(a));
      a.path(0, -8, -2, -20, 4, ArchHomes.trail(a));
      a.oak(-17, 1, -12, 7, OAKLOG, OAKLEAF);
      a.oak(18, 1, -13, 6, OAKLOG, OAKLEAF);
      a.f(8, 1, -13, 11, 1, -11, b(170));
      a.s(9, 2, -12, b(170, 4));
      a.wild(-25, -22, 25, 18, 32, b(38, 0), b(37), b(38, 3));
      a.ivy(-26, 1, -10, 26, 16, 4, 12);
   }

   static void abbeyRuins(Arch a) {
      int wall = a.patch(a.mix(SBRICK, 3, SBCRACK, 2, STONE, 1), a.mix(SBMOSS, 3, MOSSY, 2), 45);
      a.plot(0, 0, 17, 26, a.patch(GRASS, PODZOL, 25));
      a.f(-7, 0, -20, 7, 0, 18, a.patch(a.mix(SBRICK, 2, STONE, 2, SBCRACK, 1), GRASS, 38));
      for (int z = -20; z <= 18; z++) {
         for (int x : new int[]{-8, 8}) {
            double n = a.noise(z * 0.13 + x, 3.3), h = 4 + 11 * n + (z < -8 ? 4 : 0);
            boolean pier = Math.floorMod(z, 6) == 0;
            for (int y = 1; y <= h + (pier ? 3 : 0); y++) {
               int k = Math.floorMod(z, 6);
               boolean hole = k >= 2 && k <= 4 && y >= 3 && y <= (k == 3 ? 10 : 9);
               if (!hole) {
                  a.s(x, y, z, wall);
               }
            }
            if (pier) {
               a.f(x + x / 8, 1, z, x + x / 8, (int)Math.min(9, h), z, wall);
               a.f(x + x / 4, 1, z, x + x / 4, (int)Math.min(5, h), z, wall);
               a.s(x + x / 4, (int)Math.min(5, h) + 1, z, st(COB, x > 0 ? W : E));
            }
         }
      }
      // west front with a broken rose window
      for (int x = -8; x <= 8; x++) {
         int h = 20 - Math.abs(x) + (x > 2 ? -(int)(7 * a.noise(x * 0.6, 8)) - x / 2 : 0);
         a.f(x, 1, 18, x, h, 18, wall);
      }
      a.wheel(0, 13, 18, 3.6, -1, 0);
      a.wheel(0, 13, 18, 4.3, 3.5, SBCHISEL);
      a.f(0, 11, 18, 0, 16, 18, WALL);
      a.f(-3, 13, 18, 1, 13, 18, WALL);
      a.f(-2, 1, 18, 2, 6, 18, 0);
      a.f(-1, 7, 18, 1, 7, 18, 0);
      a.s(-2, 6, 18, su(COB, W));
      a.s(2, 6, 18, su(COB, E));
      for (int x : new int[]{-4, 4}) {
         a.f(x, 1, 19, x, 14, 19, wall);
         a.s(x, 15, 19, st(COB, N));
      }
      // apse
      a.over = false;
      for (int k = 0; k <= 40; k++) {
         double t = Math.PI + k * Math.PI / 40;
         int x = (int)Math.round(Math.cos(t) * 8), z = -20 + (int)Math.round(Math.sin(t) * 7), h = 7 + (int)(9 * a.noise(k * 0.22, 5));
         a.f(x, 1, z, x, k % 8 > 2 && k % 8 < 6 ? 2 : h, z, wall);
         a.f(x, 0, z, x, 0, z, wall);
         if (k % 8 > 2 && k % 8 < 6 && h > 10) {
            a.f(x, 10, z, x, h, z, wall);
         }
      }
      a.over = true;
      // surviving arches of the nave
      for (int z : new int[]{-12, -6, 12}) {
         for (int i = 0; i <= 8; i++) {
            int y = 12 + (int)Math.round(5 * Math.sqrt(1 - i * i / 72.0));
            if (z != 12 || i > 3) {
               a.f(-i, y, z, -i, y + 1, z, wall);
               if (z != 12) {
                  a.f(i, y, z, i, y + 1, z, wall);
               }
            }
         }
         a.f(-8, 1, z, -8, 14, z, wall);
         a.f(8, 1, z, 8, z == 12 ? 6 : 14, z, wall);
      }
      for (int[] c : new int[][]{{-4, 8, 3}, {4, 8, 5}, {-4, 2, 5}, {4, 2, 2}, {-4, -4, 7}, {4, -4, 4}}) {
         a.s(c[0], 1, c[1], SBCHISEL);
         a.f(c[0], 2, c[1], c[0], 1 + c[2], c[1], b(43, 8));
      }
      a.f(-2, 1, -19, 2, 1, -17, b(44, 3));
      a.f(-1, 1, -18, 1, 2, -18, SBCHISEL);
      a.s(0, 3, -18, b(140, 1));
      a.f(3, 1, 9, 4, 1, 14, axis(b(17, 0), false));
      for (int i = 0; i < 22; i++) {
         int x = a.r.nextInt(26) - 13, z = a.r.nextInt(44) - 22;
         if (a.air(x, 1, z) && !a.air(x, 0, z)) {
            a.s(x, 1, z, a.any(COBBLE, b(44, 3), MOSSY, SBCRACK, st(COB, a.r.nextInt(4))));
         }
      }
      a.oak(1, 1, 4, 9, OAKLOG, OAKLEAF);
      a.oak(-14, 1, -13, 6, DARKLOG, DARKLEAF);
      for (int i = 0; i < 7; i++) {
         a.s(-14 + i % 2, 1, 2 + i * 2, WALL);
         a.s(-14 + i % 2, 2, 2 + i * 2, i % 3 == 0 ? b(44, 5) : 0);
      }
      a.wild(-20, -30, 20, 28, 60, b(38, 8), b(38, 3), b(40));
      a.ivy(-12, 1, -28, 12, 16, 20, 24);
   }

   static void watchtower(Arch a) {
      int stone = ArchHomes.rubble(a);
      a.plot(0, 0, 13, 13, a.patch(GRASS, a.mix(STONE, 1, GRAVEL, 1), 25));
      for (int i = 0; i < 4; i++) {
         a.f(-5 + i / 2, i + 1, -5 + i / 2, 5 - i / 2, i + 1, 5 - i / 2, stone);
      }
      ArchHomes.box(a, -4, -4, 4, 4, 1, 12, stone);
      a.f(-3, 1, -3, 3, 1, 3, COBBLE);
      for (int[] c : new int[][]{{-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
         a.f(c[0], 1, c[1], c[0], 24, c[1], SPRUCELOG);
         for (int i = 0; i < 3; i++) {
            a.s(c[0] - Integer.signum(c[0]) * (i + 1), 17 - 2 + i, c[1], SPRUCELOG | 12);
            a.s(c[0], 15 + i, c[1] - Integer.signum(c[1]) * (i + 1), SPRUCELOG | 12);
         }
      }
      a.f(-5, 12, -5, 5, 12, 5, SPRUCE.full);
      for (int i = 12; i < 18; i += 6) {
         for (int d = 0; d < 4; d++) {
            a.at(0, i, 0, d, () -> {
               a.line(-4, 1, 5, 4, 5, 5, FENCE);
               a.line(4, 1, 5, -4, 5, 5, FENCE);
            });
         }
      }
      a.f(-7, 18, -7, 7, 18, 7, SPRUCE.full);
      a.ring(-7, 17, -7, 7, 7, SPRUCE, true, true);
      a.walls(-7, 19, -7, 7, 20, 7, a.mix(SPRUCE.full, 5, DARK.full, 2));
      for (int x = -6; x <= 6; x += 2) {
         for (int d = 0; d < 4; d++) {
            int k = x;
            a.at(0, 0, 0, d, () -> a.s(k, 21, 7, SPRUCE.slab));
         }
      }
      for (int x : new int[]{-7, 7}) {
         for (int z : new int[]{-7, 7}) {
            a.f(x, 19, z, x, 23, z, SPRUCELOG);
         }
      }
      a.f(-7, 24, -7, 7, 24, 7, 0);
      a.hip(-7, -7, 7, 7, 24, 1, "h112", DARK, 0);
      a.walls(-7, 24, -7, 7, 24, 7, axis(SPRUCELOG, true));
      a.f(0, 32, 0, 0, 41, 0, FENCE);
      a.f(1, 40, 0, 3, 41, 0, wool(14));
      a.f(-2, 2, -3, -2, 18, -3, b(65, 3));
      a.f(-2, 13, -4, -2, 17, -4, SPRUCELOG);
      a.door(0, 5, 4, S, 1, 64, SPRUCELOG, null);
      a.f(-3, 4, -3, 3, 4, 3, SPRUCE.full);
      a.s(-2, 4, -3, b(65, 3));
      a.f(0, 0, 9, 1, 0, 9, STONE);
      for (int i = 0; i < 4; i++) {
         a.f(-1, 1, 5, 1, 4 - i, 5 + i, stone);
         a.f(-1, 4 - i, 5 + i, 1, 4 - i, 5 + i, st(COB, N));
      }
      for (int d = 0; d < 4; d++) {
         a.at(0, 8, 0, d, () -> a.f(2, 0, 3, 2, 1, 5, 0));
      }
      a.f(-3, 9, -3, 3, 9, 3, SPRUCE.full);
      a.s(-2, 9, -3, b(65, 3));
      a.room(-3, -3, 3, 3, 5, "living", -1);
      a.room(-3, -3, 3, 3, 10, "store", -1);
      a.lamp(1, 9, 1, 0);
      a.lamp(1, 18, 1, 2);
      a.lamp(0, 24, 0, 1);
      a.f(4, 19, 4, 5, 20, 5, b(170));
      a.s(4, 19, -5, b(54, 3));
      for (int k = 0; k < 9; k++) {
         double t = 0.6 + k * 0.42;
         int x = (int)Math.round(Math.cos(t) * 10), z = (int)Math.round(Math.sin(t) * -10);
         a.f(x, 1, z, x, 3 + k % 2, z, SPRUCELOG);
      }
      a.spruce(-9, 1, 6, 9, false);
      a.path(0, 8, 2, 14, 2.4, ArchHomes.trail(a));
      a.f(6, 1, 8, 7, 1, 8, axis(OAKLOG, true));
      a.wild(-14, -14, 14, 14, 36, b(38, 3));
   }

   static void cathedral(Arch a) {
      int wall = a.mix(b(98), 7, STONE, 2, SBCRACK, 1), light = SMOOTH;
      M lead = SBR.body(clay(9));
      ArchTown.street(a, -20, -36, 20, 34, 0);
      a.f(-13, 1, -28, 13, 1, 24, SBRICK);
      // nave
      ArchHomes.box(a, -6, -22, 6, 20, 2, 24, wall);
      a.gableZ(-6, -22, 6, 20, 26, 1, 0, "h2", lead, null, wall);
      for (int z = -20; z <= 18; z++) {
         for (int x : new int[]{-13, 13}) {
            a.f(x, 2, z, x, 11, z, wall);
         }
         a.f(-12, 2, z, -7, 11, z, 0);
         a.f(7, 2, z, 12, 11, z, 0);
         for (int i = 0; i <= 7; i++) {
            int h = i * 5 / 7;
            a.s(-14 + i, 12 + h / 2, z, h % 2 == 0 ? b(44, 5) : b(44, 13));
            a.s(14 - i, 12 + h / 2, z, h % 2 == 0 ? b(44, 5) : b(44, 13));
         }
      }
      for (int x : new int[]{-1, 1}) {
         a.f(x * 12, 2, -21, x * 7, 11, -21, wall);
         for (int z = -20; z <= 20; z += 5) {
            a.f(x * 14, 1, z, x * 14, 13, z, light);
            a.f(x * 15, 1, z, x * 15, 10, z, light);
            a.s(x * 15, 11, z, st(SBR, x > 0 ? W : E));
            a.f(x * 14, 14, z, x * 14, 17, z, light);
            a.s(x * 14, 18, z, WALL);
            for (int i = 0; i <= 7; i++) {
               a.s(x * (14 - i), 15 + i * 5 / 7 + (i > 4 ? 1 : 0), z, st(SBR, x > 0 ? W : E));
               a.s(x * (14 - i), 14 + i * 5 / 7 + (i > 4 ? 1 : 0), z, su(SBR, x > 0 ? E : W));
            }
            a.f(x * 6, 2, z, x * 6, 24, z, light);
         }
         for (int z = -18; z <= 16; z += 5) {
            int g = a.any(1, 11, 14, 5, 10);
            a.f(x * 13, 4, z, x * 13, 9, z + 1, glass(g));
            a.f(x * 6, 17, z, x * 6, 23, z + 1, glass(a.any(1, 11, 14, 4)));
            a.f(x * 6, 2, z - 1, x * 6, 9, z + 2, 0);
            a.f(x * 6, 10, z, x * 6, 10, z + 1, 0);
            a.s(x * 6, 9, z - 1, su(SBR, N));
            a.s(x * 6, 9, z + 2, su(SBR, S));
            a.s(x * 9, 12, z, GLOW);
         }
      }
      // vault ribs
      for (int z = -20; z <= 20; z++) {
         boolean rib = Math.floorMod(z, 5) == 0;
         for (int i = 0; i <= 5; i++) {
            int y = 24 - (i > 3 ? (i - 3) * 2 : i / 2);
            a.s(-i, y, z, rib ? light : QUARTZ);
            a.s(i, y, z, rib ? light : QUARTZ);
         }
      }
      // choir
      a.tube(0, -22, 7.4, 5.6, 2, 24, wall);
      a.disc(0, -23, 5.4, 2, 23, 0);
      a.f(-5, 2, -22, 5, 22, -21, 0);
      for (int k = 0; k < 5; k++) {
         double t = Math.PI + (k + 0.5) * Math.PI / 5;
         for (double q = 4.8; q < 8; q += 0.4) {
            int x = (int)Math.round(Math.cos(t) * q), z = -22 + (int)Math.round(Math.sin(t) * q);
            if (!a.air(x, 12, z)) {
               a.f(x, 8, z, x, 20, z, glass(a.any(14, 11, 4)));
            }
         }
      }
      a.over = false;
      a.spire(0, -22, 25, cone(8.2, 8, 0.8), lead);
      a.over = true;
      // towers
      for (int x : new int[]{-9, 9}) {
         ArchHomes.box(a, x - 5, 18, x + 5, 28, 1, 42, wall);
         a.f(x - 4, 1, 19, x + 4, 1, 27, SBRICK);
         for (int c : new int[]{x - 5, x + 5}) {
            for (int z : new int[]{18, 28}) {
               a.f(c, 1, z, c, 45, z, light);
               a.f(c + (c > x ? 1 : -1), 1, z, c + (c > x ? 1 : -1), 34, z, light);
               a.f(c, 1, z + (z > 20 ? 1 : -1), c, 34, z + (z > 20 ? 1 : -1), light);
               a.spire(c, z, 46, new double[]{1.2, 1.2, 0.5, 0.4, 0.4}, SBR);
            }
         }
         for (int y : new int[]{14, 28, 42}) {
            a.f(x - 4, y, 19, x + 4, y, 27, SPRUCE.full);
            a.ring(x - 6, y, 17, x + 6, 29, SBR, true, true);
         }
         for (int y : new int[]{17, 31}) {
            for (int d : new int[]{S, x > 0 ? E : W, N}) {
               a.at(x, y, 23, d, () -> {
                  for (int k : new int[]{-2, 2}) {
                     a.f(k - 1, 0, 5, k, 8, 5, y == 31 ? 0 : glass(15));
                     a.f(k, 9, 5, k, 9, 5, su(SBR, W));
                     a.f(k - 1, 9, 5, k - 1, 9, 5, su(SBR, E));
                     if (y == 31) {
                        for (int i = 0; i < 9; i += 2) {
                           a.f(k - 1, i, 5, k, i, 5, b(44, 5));
                        }
                     }
                  }
               });
            }
         }
         a.f(x - 5, 43, 18, x + 5, 43, 28, SBRICK);
         a.walls(x - 5, 44, 18, x + 5, 44, 28, WALL);
         a.hip(x - 4, 19, x + 4, 27, 44, 0, "3", lead, 0);
         a.f(x, 58, 23, x, 61, 23, GOLD);
         a.f(x - 1, 60, 23, x + 1, 60, 23, GOLD);
         a.f(x, 34, 23, x, 41, 23, NFENCE);
         a.ball(x, 34, 23, 1.6, 1.8, 1.6, 0, 33, GOLD);
         a.f(x + 4, 2, 19, x + 4, 42, 19, b(65, 3));
      }
      a.f(-4, 2, 20, 4, 26, 26, wall);
      a.f(-3, 2, 19, 3, 22, 25, 0);
      a.gableZ(-4, 20, 4, 26, 27, 0, 0, "2", lead, SBR, wall);
      a.wheel(0, 18, 26, 3.7, -1, glass(11));
      a.wheel(0, 18, 26, 2.6, 1.6, glass(14));
      a.wheel(0, 18, 26, 0.8, -1, glass(4));
      a.wheel(0, 18, 27, 4.4, 3.6, light);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         a.line(Math.cos(t), 18 + Math.sin(t), 27, Math.cos(t) * 3.5, 18 + Math.sin(t) * 3.5, 27, WALL);
      }
      for (int i = 0; i < 3; i++) {
         a.f(-3 + i, 2, 26 + 2 - i, 3 - i, 11 - i, 28 - i, light);
         a.f(-2 + i, 2, 28 - i, 2 - i, 9 - i, 28 - i, 0);
      }
      a.f(-1, 2, 24, 1, 8, 28, 0);
      a.f(-1, 4, 26, 1, 8, 26, glass(4));
      a.s(0, 2, 26, b(64, 3));
      a.s(0, 3, 26, b(64, 8));
      a.f(-1, 2, 26, -1, 3, 26, light);
      a.f(1, 2, 26, 1, 3, 26, light);
      a.f(-15, 1, 29, 15, 1, 29, SBRICK);
      a.f(-15, 1, 30, 15, 1, 30, st(SBR, N));
      // pews and altar
      for (int z = -10; z <= 14; z += 2) {
         a.f(-4, 2, z, -2, 2, z, st(DARK, S));
         a.f(2, 2, z, 4, 2, z, st(DARK, S));
      }
      a.f(0, 2, -18, 0, 2, 24, carpet(14));
      a.f(-5, 2, -24, 5, 2, -17, b(155));
      a.f(-5, 2, -16, 5, 2, -16, st(QTZ, N));
      a.f(-2, 3, -22, 2, 3, -22, b(155, 1));
      a.f(-2, 4, -22, 2, 4, -22, carpet(0));
      a.f(0, 5, -23, 0, 9, -23, GOLD);
      a.f(-1, 8, -23, 1, 8, -23, GOLD);
      a.f(0, 3, -23, 0, 4, -23, b(155));
      for (int z = -12; z <= 14; z += 13) {
         a.lamp(0, 24, z, 6);
      }
      for (int x : new int[]{-18, 18}) {
         a.lantern(x, 1, 30, NFENCE, 3);
      }
   }

   static void greekTemple(Arch a) {
      int marble = a.mix(QUARTZ, 10, wool(0), 1, SNOWBLOCK, 1);
      a.plot(0, 0, 23, 30, a.patch(GRASS, a.mix(SAND, 1, b(24, 2), 1), 34));
      for (int i = 0; i < 3; i++) {
         a.f(-13 + i, 1 + i, -20 + i, 13 - i, 1 + i, 20 - i, i == 2 ? b(155) : a.mix(b(24, 2), 3, b(155), 1));
      }
      a.f(-5, 1, 19, 5, 3, 19, st(QTZ, N));
      for (int i = 0; i < 3; i++) {
         a.f(-4, 3 - i, 19 + i, 4, 3 - i, 19 + i, st(QTZ, N));
         a.f(-4, 1, 18, 4, 2 - i + 1 > 0 ? 3 - i - 1 : 1, 18 + i, i == 2 ? KEEP : marble);
      }
      a.over = false;
      for (int z = -16; z <= 16; z += 4) {
         for (int x = -9; x <= 9; x += z == -16 || z == 16 ? 3 : 18) {
            column(a, x, z, 4, 10);
         }
      }
      for (int x : new int[]{-3, 3}) {
         column(a, x, 12, 4, 10);
      }
      a.over = true;
      a.f(-10, 14, -17, 10, 14, 17, b(155, 1));
      a.f(-10, 15, -17, 10, 15, 17, marble);
      for (int z = -17; z <= 17; z++) {
         for (int x : new int[]{-11, 11}) {
            a.s(x, 15, z, z % 2 == 0 ? su(QTZ, x > 0 ? W : E) : clay(11));
         }
      }
      a.gableZ(-10, -17, 10, 17, 16, 1, 1, "h", new M(HARDCLAY, 108, b(44, 4)), QTZ, marble);
      a.f(-9, 15, -16, 9, 15, 16, SPRUCE.full);
      for (int s : new int[]{-1, 1}) {
         a.f(0, 17, s * 18, 0, 19, s * 18, GOLD);
         for (int x : new int[]{-3, -5, 3, 5}) {
            a.f(x, 17, s * 18, x, Math.abs(x) == 3 ? 18 : 17, s * 18, marble);
         }
      }
      ArchHomes.box(a, -6, -12, 6, 8, 4, 10, marble);
      a.f(-2, 4, 8, 2, 10, 8, 0);
      a.f(-6, 13, -12, 6, 13, 8, SPRUCE.full);
      a.f(-1, 4, -10, 1, 5, -8, b(155, 1));
      statue(a, 0, 6, -9);
      a.f(-4, 3, -10, 4, 3, 6, a.mix(b(155), 2, clay(0), 1, b(24, 2), 1));
      a.pool(-1, -3, 1, 3, 1, b(155));
      a.f(-2, -2, -4, 2, 2, 4, b(155));
      a.f(-1, 3, -3, 1, 3, 3, WATER);
      for (int z = -10; z <= 6; z += 4) {
         for (int x : new int[]{-5, 5}) {
            a.f(x, 4, z, x, 5, z, WALL);
            a.s(x, 6, z, GLOW);
         }
      }
      a.path(0, 22, 2, 33, 4, a.mix(b(24, 2), 2, GRAVEL, 2, SAND, 1));
      a.oak(-18, 1, 14, 4, OAKLOG, a.mix(OAKLEAF, 1, ACACIALEAF, 1));
      a.oak(18, 1, -16, 4, OAKLOG, a.mix(OAKLEAF, 1, ACACIALEAF, 1));
      a.cypress(17, 1, 18, 11);
      a.cypress(-18, 1, -19, 12);
      a.f(12, 1, 22, 17, 1, 22, axis(b(155, 2), true) | 1);
      a.s(9, 1, 24, b(155, 1));
      a.f(-9, 1, 24, -9, 3, 24, b(155, 2));
      a.wild(-24, -32, 24, 32, 24, b(37), b(38, 3));
   }

   private static void column(Arch a, int x, int z, int y, int h) {
      a.s(x, y, z, b(155, 1));
      a.f(x, y + 1, z, x, y + h - 2, z, b(155, 2));
      a.s(x, y + h - 1, z, b(155, 1));
      for (int d = 0; d < 4; d++) {
         a.s(x + DX[d], y + h - 1, z + DZ[d], su(QTZ, OPP[d]));
      }
   }

   private static void statue(Arch a, int x, int y, int z) {
      a.f(x, y, z, x, y + 2, z, b(155, 2));
      a.f(x - 1, y + 2, z, x + 1, y + 2, z, b(155));
      a.s(x, y + 3, z, b(155, 1));
      a.f(x + 1, y + 3, z + 1, x + 1, y + 5, z + 1, GOLD);
      a.s(x + 1, y + 2, z + 1, b(155));
   }

   static void mosque(Arch a) {
      int wall = a.mix(b(24, 2), 10, SANDSTONE, 1), tile = a.mix(wool(9), 4, clay(9), 1, LAPIS, 1);
      M sand = SND;
      a.f(-22, 0, -20, 22, 0, 26, a.mix(b(24, 2), 5, SANDSTONE, 2, b(155), 1));
      a.f(-14, 1, -16, 14, 1, 10, b(24, 1));
      ArchHomes.box(a, -13, -15, 13, 9, 2, 11, wall);
      a.f(-12, 1, -14, 12, 1, 8, b(155));
      a.f(-13, 13, -15, 13, 13, 9, b(24, 2));
      a.ring(-14, 12, -16, 14, 10, sand, true, true);
      a.crenel(-13, 14, -15, 13, 9, wall, b(44, 1));
      a.tube(0, -3, 9.4, 8, 13, 18, wall);
      a.disc(0, -3, 8, 12, 18, 0);
      for (int k = 0; k < 16; k++) {
         double t = k * Math.PI / 8;
         a.f((int)Math.round(Math.cos(t) * 8.8), 15, -3 + (int)Math.round(Math.sin(t) * 8.8), (int)Math.round(Math.cos(t) * 8.8), 17, -3 + (int)Math.round(Math.sin(t) * 8.8), glass(3));
      }
      a.tube(0, -3, 10, 7.8, 18, 18, b(24, 1));
      onion(a, 0, -3, 19, 9.4, 12, tile);
      for (int x : new int[]{-10, 10}) {
         for (int z : new int[]{-12, 6}) {
            a.tube(x, z, 3, 1.9, 14, 15, wall);
            onion(a, x, z, 16, 3, 4, tile);
         }
      }
      // iwan
      a.f(-7, 1, 9, 7, 17, 12, wall);
      a.walls(-7, 1, 13, 7, 17, 13, KEEP);
      a.f(-6, 2, 13, -6, 16, 13, tile);
      a.f(6, 2, 13, 6, 16, 13, tile);
      a.f(-6, 16, 13, 6, 16, 13, tile);
      a.crenel(-7, 18, 9, 7, 12, wall, b(44, 1));
      for (int x = -4; x <= 4; x++) {
         int h = 12 - (int)Math.round(Math.pow(Math.abs(x) / 4.0, 2.2) * 4);
         a.f(x, 2, 10, x, h, 13, 0);
         a.f(x, 2, 9, x, h, 9, tile);
      }
      a.f(-1, 2, 8, 1, 5, 10, 0);
      a.f(-1, 5, 9, 1, 5, 9, su(SND, N));
      a.f(-4, 1, 10, 4, 1, 13, b(155));
      a.f(-4, 1, 14, 4, 1, 14, st(SND, N));
      for (int z = -12; z <= 6; z += 6) {
         for (int x : new int[]{-13, 13}) {
            a.f(x, 4, z, x, 8, z + 1, NFENCE);
            a.f(x + (x > 0 ? 1 : -1), 3, z - 1, x + (x > 0 ? 1 : -1), 3, z + 2, su(SND, x > 0 ? W : E));
            a.f(x + (x > 0 ? 1 : -1), 9, z - 1, x + (x > 0 ? 1 : -1), 9, z + 2, su(SND, x > 0 ? W : E));
         }
      }
      for (int x : new int[]{-18, 18}) {
         minaret(a, x, 11, wall, tile);
         minaret(a, x, -17, wall, tile);
      }
      // interior
      for (int x : new int[]{-8, 8}) {
         for (int z : new int[]{-11, 5}) {
            a.f(x, 2, z, x, 11, z, b(155, 2));
            a.s(x, 12, z, b(155, 1));
         }
      }
      a.f(-11, 2, -13, 11, 2, 7, carpet(14));
      for (int z = -12; z <= 6; z += 3) {
         a.f(-11, 2, z, 11, 2, z, carpet(4));
      }
      a.f(-2, 2, -15, 2, 8, -14, tile);
      a.f(-1, 2, -14, 1, 6, -14, 0);
      a.f(5, 2, -13, 5, 2, -10, st(DARK, N));
      a.f(0, 14, -3, 0, 30, -3, NFENCE);
      a.disc(0, -3, 3.2, 13, 13, NFENCE);
      a.tube(0, -3, 3.4, 2.5, 12, 12, GLOW);
      // court with a fountain
      a.tube(0, 20, 3.4, 2.2, 1, 1, b(155));
      a.disc(0, 20, 2.2, 1, 1, WATER);
      a.f(0, 1, 20, 0, 3, 20, b(155, 2));
      a.s(0, 4, 20, WATER);
      a.f(0, 4, 20, 0, 4, 20, b(155, 1));
      for (int x : new int[]{-12, 12}) {
         a.f(x - 2, 0, 16, x + 2, 0, 22, GRASS);
         a.walls(x - 3, 1, 15, x + 3, 1, 23, b(44, 1));
         a.palm(x, 1, 19, 8, x > 0 ? E : W);
      }
   }

   static void onion(Arch a, double x, double z, int y, double rad, int h, int block) {
      for (int i = 0; i <= h; i++) {
         double t = i / (double)h, q = t < 0.25 ? 1 + 0.28 * Math.sin(t / 0.25 * Math.PI / 2) * (1 - t) : Math.max(0, 1.2 * Math.cos((t - 0.25) / 0.75 * Math.PI / 2));
         a.tube(x, z, Math.max(0.5, rad * Math.min(1.14, q)), rad * Math.min(1.14, q) - 1.8, y + i, y + i, block);
      }
      a.f((int)x, y + h, (int)z, (int)x, y + h + 2, (int)z, GOLD);
   }

   private static void minaret(Arch a, int x, int z, int wall, int tile) {
      a.f(x - 2, 1, z - 2, x + 2, 6, z + 2, wall);
      a.disc(x, z, 2.3, 7, 30, wall);
      a.disc(x, z, 1.1, 1, 30, 0);
      a.tube(x, z, 2.3, 1.2, 14, 14, tile);
      a.tube(x, z, 2.3, 1.2, 22, 22, tile);
      for (int y : new int[]{18, 27}) {
         a.disc(x, z, 3.3, y, y, b(24, 1));
         a.disc(x, z, 1.1, y, y, 0);
         a.over = false;
         a.tube(x, z, 3.3, 2.4, y + 1, y + 1, FENCE);
         a.over = true;
      }
      a.f(x + 1, 1, z, x + 1, 30, z, b(65, 4));
      a.f(x, 1, z + 2, x, 2, z + 2, 0);
      for (int[] c : new int[][]{{-1, -1}, {1, 1}, {-1, 1}, {1, -1}}) {
         a.f(x + c[0], 31, z + c[1], x + c[0], 33, z + c[1], b(24, 2));
      }
      onion(a, x, z, 34, 2, 5, tile);
   }

   static void pyramid(Arch a) {
      int stone = a.patch(a.mix(COBBLE, 3, STONE, 3, SBRICK, 2), a.mix(MOSSY, 3, SBMOSS, 1), 38);
      a.plot(0, 0, 27, 27, a.patch(GRASS, PODZOL, 25));
      for (int i = 0; i < 8; i++) {
         int s = 19 - i * 2;
         a.f(-s, 1 + i * 3, -s, s, 3 + i * 3, s, stone);
         a.ring(-s - 1, 3 + i * 3, -s - 1, s + 1, s + 1, COB, true, true);
         for (int d = 0; d < 4; d++) {
            int y = 1 + i * 3;
            a.at(0, 0, 0, d, () -> {
               for (int x = -s + 2; x < s; x += 4) {
                  a.s(x, y + 1, s, SBCHISEL);
               }
               for (int k = 0; k < 3; k++) {
                  int z = s + 2 - k * 2 / 3;
                  a.f(-4, y - (y > 1 ? 1 : 0), s, 4, y + k, s + 1, k < 2 ? stone : KEEP);
               }
            });
         }
      }
      for (int d = 0; d < 4; d++) {
         a.at(0, 0, 0, d, () -> {
            for (int y = 1; y <= 24; y++) {
               int z = 21 + 2 - (int)Math.round(y * 2 / 3.0);
               a.f(-3, y, 5, 3, y, z, stone);
               a.f(-2, y, z, 2, y, z, st(COB, N));
               a.f(-3, y + 1, z, -3, y + 1, z, WALL);
               a.f(3, y + 1, z, 3, y + 1, z, WALL);
            }
            for (int x : new int[]{-3, 3}) {
               a.f(x, 1, 23, x, 2, 24, SBCHISEL);
               a.s(x, 3, 24, b(91, 0));
            }
         });
      }
      a.f(-4, 25, -4, 4, 25, 4, STONE);
      ArchHomes.box(a, -4, -4, 4, 4, 25, 6, stone);
      for (int d = 0; d < 4; d++) {
         a.at(0, 25, 0, d, () -> {
            a.f(-1, 0, 4, 1, 3, 4, 0);
            a.f(-3, 3, 4, -3, 4, 4, clay(14));
            a.f(3, 3, 4, 3, 4, 4, clay(14));
         });
      }
      a.f(-4, 24, -4, 4, 24, 4, SBRICK);
      a.ring(-5, 30, -5, 5, 5, COB, true, true);
      a.f(-5, 31, -5, 5, 31, 5, stone);
      a.f(-3, 32, -3, 3, 33, 3, SBCHISEL);
      a.f(-2, 34, -1, 2, 36, 1, stone);
      a.f(0, 35, 1, 0, 35, 1, GOLD);
      a.f(-1, 25, -1, 1, 25, 1, SBCHISEL);
      a.s(0, 26, 0, GLOW);
      // hidden chamber
      a.f(-6, 2, -6, 6, 8, 6, 0);
      a.walls(-7, 1, -7, 7, 9, 7, SBCHISEL);
      a.f(-6, 1, -6, 6, 1, 6, a.mix(OBSIDIAN, 1, SBRICK, 4));
      a.f(0, 2, 7, 0, 3, 23, 0);
      a.f(-2, 2, -4, 2, 2, -2, SBCHISEL);
      a.f(-1, 3, -3, 1, 3, -3, GOLD);
      for (int x : new int[]{-5, 5}) {
         for (int z : new int[]{-5, 5}) {
            a.f(x, 2, z, x, 7, z, SBMOSS);
            a.s(x, 8, z, GLOW);
         }
      }
      for (int[] t : new int[][]{{-23, -19}, {23, 17}, {-22, 20}, {22, -21}}) {
         a.oak(t[0], 1, t[1], 9, JUNGLELOG, JUNGLELEAF);
      }
      a.wild(-30, -30, 30, 30, 60, b(38, 1), b(31, 2));
      a.ivy(-24, 2, -24, 24, 26, 24, 26);
   }
}
