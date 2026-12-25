package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Houses and farmsteads. */
final class ArchHomes {
   private ArchHomes() {
   }

   static int rubble(Arch a) {
      return a.mix(COBBLE, 5, STONE, 4, MOSSY, 1, b(1), 2);
   }

   static int wallStone(Arch a) {
      return a.patch(a.mix(SBRICK, 8, STONE, 2, SBCRACK, 1), a.mix(SBMOSS, 2, COBBLE, 1, MOSSY, 1), 24);
   }

   static int trail(Arch a) {
      return a.mix(GRAVEL, 4, COBBLE, 2, DIRT, 1, STONE, 1);
   }

   static void timberCorner(Arch a) {
      int stone = rubble(a), plaster = a.mix(clay(0), 14, HARDCLAY, 0, clay(8), 1);
      a.plot(0, 2, 25, 23, GRASS);
      a.path(-3, 6, -4, 25, 3, trail(a));
      Skin low = new Skin(DARKLOG, 0, stone, stone).win(PANE, 2, 2, 1, 5).sill(b(109)).head(SPRUCE);
      Skin up = new Skin(DARKLOG, DARKLOG, plaster, 0).win(PANE, 2, 2, 1, 4).sill(b(134)).brace().skip(3);
      a.f(-12, 1, -8, 9, 1, 4, stone);
      a.f(2, 1, 4, 12, 1, 14, stone);
      a.storey(-12, -8, 9, 4, 2, 4, low);
      a.f(-13, 6, -9, 10, 6, 5, axis(DARKLOG, true));
      a.f(-11, 6, -7, 8, 6, 3, SPRUCE.full);
      a.storey(-13, -9, 10, 5, 7, 4, up);
      a.gable(-13, -9, 10, 5, 11, 1, 1, "h1112", BRK, DARK, plaster);
      a.storey(2, 4, 12, 14, 2, 4, low);
      a.f(1, 6, 3, 13, 6, 15, axis(DARKLOG, false));
      a.f(3, 6, 4, 11, 6, 13, SPRUCE.full);
      a.storey(1, 3, 13, 15, 7, 4, up.copy().skip(0));
      a.f(4, 2, 2, 9, 4, 6, 0);
      a.f(4, 7, 3, 8, 9, 4, 0);
      a.gableZ(1, 3, 13, 15, 11, 1, 1, "h1112", BRK, DARK, plaster);
      a.wheel(7, 14, 15, 1.2, -1, PANE);
      a.f(-11, 11, -7, 8, 11, 3, SPRUCE.full);
      a.f(3, 11, 5, 11, 11, 13, SPRUCE.full);
      a.door(-4, 2, 4, S, 2, 64, DARKLOG, COB);
      a.f(-6, 6, 5, -1, 6, 8, DARK.slab);
      for (int x : new int[]{-6, -1}) {
         a.f(x, 1, 8, x, 5, 8, FENCE);
         a.s(x, 1, 8, COBBLE);
      }
      a.dormer(-7, 13, 4, S, 5, 3, 5, plaster, PANE, BRK);
      a.dormer(-7, 13, -8, N, 5, 3, 5, plaster, PANE, BRK);
      a.chimney(-12, -2, 2, 21, BRICK, COB);
      a.f(-10, 2, -2, -10, 3, -1, BARS);
      a.f(-11, 2, -2, -11, 3, -1, GLOW);
      a.flight(4, 2, -6, W, 5, 1, SPRUCE);
      a.flight(-8, 7, 2, E, 5, 1, SPRUCE);
      a.room(-9, -6, 7, 2, 2, "living", 14);
      a.room(4, 6, 10, 12, 2, "kitchen", -1);
      a.room(-11, -7, 0, 3, 7, "bed", 11);
      a.room(3, 5, 11, 13, 7, "study", 13);
      a.room(-9, -4, 6, 0, 12, "store", -1);
      for (int x = -8; x <= 6; x += 7) {
         a.lamp(x, 6, -3, 0);
         a.lamp(x, 11, -3, 0);
      }
      a.lamp(7, 6, 9, 0);
      a.lamp(7, 11, 9, 0);
      a.fence(-20, -14, 20, 20, 1, FENCE);
      a.f(-6, 1, 20, -2, 1, 20, 0);
      a.oak(-17, 1, 11, 7, OAKLOG, OAKLEAF);
      a.oak(18, 1, -8, 6, OAKLOG, OAKLEAF);
      a.bush(-15, 1, -2, OAKLEAF);
      a.bush(16, 1, 6, OAKLEAF);
      a.lantern(-8, 1, 14, FENCE, 2);
      a.f(-14, 1, 14, -10, 1, 18, b(3));
      a.wild(-24, -20, 24, 25, 34, b(38, 0), b(38, 3), b(37), b(38, 8));
      a.ivy(-14, 2, -10, 14, 11, 16, 6);
   }

   /** Two thatched volumes of different size pushed into each other. */
   static void thatch(Arch a) {
      int thatch = a.mix(b(170), 7, b(170, 4), 3), white = a.mix(wool(0), 9, SNOWBLOCK, 3, clay(0), 1), stone = rubble(a);
      a.plot(0, 0, 23, 19, GRASS);
      a.path(3, 7, 8, 20, 2.4, trail(a));
      a.path(3, 8, -14, 13, 1.8, trail(a));
      cottage(a, -11, -6, 9, 5, white, stone, thatch);
      cottage(a, -7, 1, 2, 11, white, stone, thatch);
      a.f(-5, 2, 0, 0, 4, 6, 0);
      a.window(-4, 3, 10, S, 3, 2, PANE, SPRUCE, b(134));
      a.shutters(-4, 3, 10, S, 3, 2);
      for (int z : new int[]{-2, 2}) {
         a.window(8, 3, z + 1, E, 2, 2, PANE, SPRUCE, b(134));
      }
      a.window(-10, 3, -2, W, 3, 2, PANE, SPRUCE, b(134));
      for (int x : new int[]{-6, 0, 5}) {
         a.window(x, 3, -5, N, 2, 2, PANE, SPRUCE, b(134));
         a.shutters(x, 3, -5, N, 2, 2);
      }
      a.window(4, 3, 4, S, 2, 2, PANE, SPRUCE, b(134));
      a.f(3, 2, 4, 3, 4, 4, SPRUCELOG);
      a.f(1, 2, 4, 1, 4, 4, SPRUCELOG);
      a.s(2, 4, 4, SPRUCELOG);
      a.s(2, 2, 4, b(64, 3));
      a.s(2, 3, 4, b(64, 8));
      a.s(2, 1, 5, st(COB, N));
      a.s(1, 4, 5, b(50, 3));
      a.chimney(9, -1, 1, 13, stone, COB);
      a.f(8, 2, -1, 8, 3, 0, GLOW);
      a.f(7, 2, -1, 7, 3, 0, BARS);
      a.f(-10, 1, -5, 8, 1, 4, SPRUCE.full);
      a.f(-6, 1, 2, 1, 1, 10, SPRUCE.full);
      a.room(-9, -4, 6, 3, 2, "living", 12);
      a.room(-5, 4, 0, 9, 2, "bed", 14);
      for (int x = -7; x <= 5; x += 6) {
         a.s(x, 5, -1, axis(SPRUCELOG, false));
         a.f(x, 5, -4, x, 5, 3, axis(SPRUCELOG, false));
         a.s(x, 4, 0, GLOW);
      }
      a.pond(15, 4, 5, 6, GRAVEL, true);
      a.f(12, 1, -8, 17, 1, -5, 0);
      for (int x = -19; x <= -14; x += 2) {
         a.f(x, 0, -8, x, 0, 2, b(60, 7));
         a.f(x, 1, -8, x, 1, 2, x % 4 == 0 ? b(59, 7) : b(59, 5));
         a.f(x + 1, 0, -8, x + 1, 0, 2, a.mix(PODZOL, 1, DIRT, 1));
      }
      a.fence(-21, -10, -12, 4, 1, FENCE);
      a.s(-12, 1, 3, b(107, 1));
      a.oak(13, 1, -10, 6, OAKLOG, OAKLEAF);
      a.oak(-17, 1, 12, 5, OAKLOG, BIRCHLEAF);
      a.bush(5, 1, 8, OAKLEAF);
      a.bush(-9, 1, 7, JUNGLELEAF);
      a.f(10, 1, 3, 12, 2, 3, axis(OAKLOG, false));
      a.wild(-24, -20, 24, 21, 42, b(37), b(38, 5), b(38, 7), b(38, 2));
   }

   private static void cottage(Arch a, int x0, int z0, int x1, int z1, int wall, int stone, int thatch) {
      a.f(x0 + 1, 1, z0 + 1, x1 - 1, 1, z1 - 1, stone);
      a.walls(x0 + 1, 2, z0 + 1, x1 - 1, 4, z1 - 1, wall);
      a.f(x0 + 2, 2, z0 + 2, x1 - 2, 6, z1 - 2, 0);
      for (int x : new int[]{x0 + 1, x1 - 1}) {
         for (int z : new int[]{z0 + 1, z1 - 1}) {
            a.f(x, 2, z, x, 4, z, OAKLOG);
         }
      }
      boolean along = x1 - x0 >= z1 - z0;
      thatchRoof(a, x0, z0, x1, z1, thatch, along);
      if (along) {
         a.f(x0 + 1, 5, z0 + 2, x0 + 1, 6, z1 - 2, wall);
         a.f(x1 - 1, 5, z0 + 2, x1 - 1, 6, z1 - 2, wall);
      }
   }

   /** Soft, thick straw roof: a rounded solid minus the room below. */
   static void thatchRoof(Arch a, int x0, int z0, int x1, int z1, int thatch, boolean along) {
      double cx = (x0 + x1) / 2.0, cz = (z0 + z1) / 2.0, hx = (x1 - x0) / 2.0 + 0.6, hz = (z1 - z0) / 2.0 + 0.6;
      double half = along ? hz : hx, other = along ? hx : hz;
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            double p = Math.abs(along ? z - cz : x - cx) / half, q = Math.max(0, Math.abs(along ? x - cx : z - cz) - other + half * 0.75) / (half * 0.75);
            double d = Math.pow(Math.pow(p, 1.9) + Math.pow(q, 2.6), 0.5);
            if (d > 1.06) {
               continue;
            }
            double h = 4.1 + (half * 1.35) * (1 - Math.pow(d, 1.35));
            int top = (int)Math.round(h), under = (int)Math.round(h - 1.8 - 1.4 * (1 - d));
            for (int y = Math.max(4, under); y <= top; y++) {
               if (y > 4 || p > 0.95 || q > 0.95) {
                  a.s(x, y, z, thatch);
               }
            }
         }
      }
   }

   static void watermill(Arch a) {
      int stone = wallStone(a), plank = a.mix(SPRUCE.full, 6, OAK.full, 1, DARK.full, 2);
      a.plot(0, 0, 24, 21, GRASS);
      for (int z = -24; z <= 24; z++) {
         int c = 13 + (int)Math.round(2.2 * Math.sin(z * 0.17));
         for (int x = c - 6; x <= c + 5; x++) {
            boolean in = x > c - 5 && x < c + 4;
            if (!a.air(x, 0, z)) {
               a.s(x, 0, z, in ? WATER : a.mix(GRAVEL, 2, SAND, 1, GRASS, 2));
               a.s(x, -1, z, in ? WATER : DIRT);
               a.s(x, -2, z, a.mix(GRAVEL, 2, CLAY, 1, STONE, 1));
            }
         }
      }
      a.f(-9, -1, -8, 8, 1, 7, stone);
      a.walls(-8, 2, -7, 7, 6, 6, stone);
      a.f(-7, 2, -6, 6, 6, 5, 0);
      a.f(-9, 7, -8, 8, 7, 7, axis(SPRUCELOG, true));
      a.f(-7, 7, -6, 6, 7, 5, SPRUCE.full);
      a.storey(-9, -8, 8, 7, 8, 4, new Skin(SPRUCELOG, SPRUCELOG, plank, 0).win(PANE, 2, 2, 1, 5).sill(b(134)).brace().skip(3));
      a.gableZ(-9, -8, 8, 7, 12, 2, 1, "h11", DARK.body(DARK.full), SPRUCE, plank);
      a.f(-7, 12, -6, 6, 12, 5, SPRUCE.full);
      a.f(-2, 13, 7, 1, 15, 7, PANE);
      a.f(-1, 17, 7, 0, 17, 10, axis(DARKLOG, false));
      a.f(0, 14, 10, 0, 16, 10, FENCE);
      a.f(0, 13, 10, 0, 13, 10, b(170));
      a.door(-2, 2, 6, S, 2, 64, SPRUCELOG, COB);
      for (int x : new int[]{-6, 4}) {
         a.window(x, 3, 6, S, 2, 2, PANE, SPRUCE, b(109));
         a.window(x + 1, 3, -7, N, 2, 2, PANE, SPRUCE, b(109));
      }
      a.window(-8, 3, -2, W, 3, 2, PANE, SPRUCE, b(109));
      // wheel on the river side
      a.at(9, 2, 0, E, () -> {
         a.wheel(0, 1, 1, 5.4, 4.2, DARK.full);
         a.wheel(0, 1, 2, 5.4, 4.2, 0);
         for (int k = 0; k < 12; k++) {
            double t = k * Math.PI / 6;
            a.line(Math.cos(t) * 1, 1 + Math.sin(t) * 1, 1, Math.cos(t) * 4, 1 + Math.sin(t) * 4, 1, k % 3 == 0 ? SPRUCELOG : FENCE);
            a.s((int)Math.round(Math.cos(t) * 5.6), 1 + (int)Math.round(Math.sin(t) * 5.6), 2, DARK.slab);
            a.s((int)Math.round(Math.cos(t) * 5.0), 1 + (int)Math.round(Math.sin(t) * 5.0), 2, SPRUCE.full);
         }
         a.f(0, 1, -3, 0, 1, 3, axis(OAKLOG, false));
         a.f(0, -3, 3, 0, 0, 3, stone);
      });
      a.chimney(-9, -4, 8, 21, COBBLE, COB);
      a.flight(-4, 2, -5, E, 6, 1, SPRUCE);
      a.disc(3, 0, 1.6, 2, 2, STONE);
      a.disc(3, 0, 1.6, 3, 3, b(44));
      a.f(3, 3, 0, 3, 6, 0, SPRUCELOG);
      a.room(-7, -6, 6, 5, 2, "work", -1);
      a.room(-7, -6, 6, 5, 8, "bed", 13);
      a.room(-6, -5, 5, 4, 13, "store", -1);
      a.lamp(-4, 7, 2, 0);
      a.lamp(3, 12, 2, 0);
      a.lamp(-4, 12, -2, 0);
      // footbridge
      a.f(9, 1, 15, 21, 1, 17, SPRUCE.slab);
      a.f(9, 1, 14, 21, 1, 14, axis(SPRUCELOG, true));
      a.f(9, 1, 18, 21, 1, 18, axis(SPRUCELOG, true));
      a.f(9, 2, 14, 21, 2, 14, FENCE);
      a.f(9, 2, 18, 21, 2, 18, FENCE);
      a.path(-1, 8, 7, 16, 2.4, trail(a));
      a.path(0, 9, -10, 21, 2.4, trail(a));
      a.willow(-16, 1, 10, 6);
      a.oak(-17, 1, -11, 7, OAKLOG, OAKLEAF);
      a.birch(20, 1, -12, 7);
      a.birch(22, 1, -7, 6);
      a.f(-13, 1, 0, -11, 1, 2, b(170));
      a.s(-12, 2, 1, b(170, 4));
      a.wild(-25, -22, 25, 22, 40, b(38, 1), b(38, 3), b(37));
      a.ivy(-10, 2, -9, 9, 7, 8, 14);
   }

   static void tuscanVilla(Arch a) {
      int wall = a.patch(a.mix(b(24, 2), 9, SANDSTONE, 1), a.mix(clay(0), 3, b(24, 2), 1), 26), stone = a.mix(SANDSTONE, 4, b(24, 2), 2, COBBLE, 1);
      M tile = BRK.body(HARDCLAY);
      a.plot(0, 0, 29, 24, a.patch(GRASS, a.mix(SAND, 1, GRASS, 1, DIRT, 1), 30));
      a.f(-17, 1, -12, 16, 1, 9, stone);
      box(a, -16, -11, 0, -3, 2, 6, wall);
      a.hip(-16, -11, 0, -3, 8, 1, "h", tile, 0);
      box(a, -16, -3, -8, 8, 2, 4, wall);
      a.gableZ(-16, -3, -8, 8, 6, 1, 1, "h", tile, SND, wall);
      box(a, 1, -11, 7, -5, 2, 13, wall);
      a.f(2, 12, -12, 6, 14, -4, 0);
      a.f(0, 12, -10, 8, 14, -6, 0);
      a.walls(1, 12, -11, 7, 14, -5, 0);
      for (int x : new int[]{1, 7}) {
         for (int z : new int[]{-11, -5}) {
            a.f(x, 12, z, x, 14, z, stone);
         }
      }
      a.f(1, 11, -11, 7, 11, -5, stone);
      a.ring(0, 11, -12, 8, -4, SND, true, true);
      a.walls(1, 12, -11, 7, 12, -5, WALL);
      a.walls(1, 15, -11, 7, 15, -5, b(24, 2));
      a.hip(1, -11, 7, -5, 16, 1, "h", tile, 0);
      box(a, 8, -11, 15, 2, 2, 4, wall);
      a.gableZ(8, -11, 15, 2, 6, 1, 1, "h", tile, SND, wall);
      // loggia
      for (int x = -8; x <= 15; x += 4) {
         a.f(x == 0 ? 0 : x, 2, 3, x, 4, 3, b(24, 2));
      }
      for (int x = -7; x < 8; x++) {
         int k = Math.floorMod(x, 4);
         a.s(x, 5, 3, b(24, 2));
         if (k == 1 || k == 3) {
            a.s(x, 4, 3, su(SND, k == 1 ? W : E));
         }
         for (int z = -2; z <= 4; z++) {
            a.put(x, 7 - (z + 3) / 3, z, (z + 3) % 3 == 0 ? HARDCLAY : (z + 3) % 3 == 1 ? top(BRK) : BRK.slab);
         }
      }
      a.pool(-3, 5, 3, 8, 1, stone);
      a.f(-4, 1, 5, 4, 1, 8, 0);
      a.f(-4, 1, 4, 4, 1, 4, SND.slab);
      for (int z : new int[]{-1, 4}) {
         a.window(-16, 3, z, W, 2, 2, PANE, SND, b(128));
         a.shutters(-16, 3, z, W, 2, 2);
      }
      for (int x : new int[]{-13, -8, -3}) {
         a.window(x + 1, 6, -11, N, 1, 2, PANE, SND, b(128));
         a.shutters(x + 1, 6, -11, N, 1, 2);
         a.window(x, 6, -3, S, 1, 2, PANE, SND, b(128));
         a.window(x + 2, 3, -11, N, 2, 2, PANE, SND, b(128));
      }
      a.window(-13, 3, 8, S, 3, 2, PANE, SND, b(128));
      a.shutters(-13, 3, 8, S, 3, 2);
      a.window(15, 3, -4, E, 2, 2, PANE, SND, b(128));
      a.window(15, 3, -8, E, 2, 2, PANE, SND, b(128));
      a.window(10, 3, 2, S, 3, 2, PANE, SND, b(128));
      a.window(4, 6, -11, N, 1, 3, PANE, SND, 0);
      a.window(4, 6, -5, S, 1, 3, PANE, SND, 0);
      a.f(-5, 2, -3, -4, 3, -3, 0);
      a.s(-5, 2, -3, b(64, 3));
      a.s(-5, 3, -3, b(64, 8));
      a.s(-4, 2, -3, b(64, 3));
      a.s(-4, 3, -3, b(64, 9));
      a.f(-8, 2, 0, -8, 3, 0, 0);
      a.f(8, 2, -2, 8, 3, -2, 0);
      a.f(8, 2, -8, 8, 3, -8, 0);
      a.f(0, 2, -8, 1, 3, -8, 0);
      a.f(-12, 2, -3, -11, 3, -3, 0);
      a.f(-15, 5, -10, -1, 5, -4, SPRUCE.full);
      a.flight(-6, 2, -9, W, 4, 1, SND);
      a.f(5, 2, -10, 5, 11, -10, b(65, 3));
      a.s(4, 13, -8, GLOW);
      a.room(-15, -10, -1, -4, 2, "living", 1);
      a.room(-15, -10, -1, -4, 6, "bed", 14);
      a.room(-15, -2, -9, 7, 2, "kitchen", -1);
      a.room(9, -10, 14, 1, 2, "study", 13);
      for (int x : new int[]{-12, -4}) {
         a.lamp(x, 5, -7, 0);
         a.lamp(x, 9, -7, 0);
      }
      a.lamp(-12, 6, 2, 0);
      a.lamp(12, 6, -5, 0);
      a.ring(-17, 1, 10, 16, 10, SND, false, false);
      a.f(-17, 1, 10, 16, 1, 10, st(SND, N));
      a.path(0, 11, 2, 24, 3, a.mix(GRAVEL, 3, SAND, 2, b(24, 2), 1));
      for (int z = 13; z <= 21; z += 4) {
         a.cypress(-5, 1, z, 9 + z % 3);
         a.cypress(7, 1, z, 10 - z % 3);
      }
      a.oak(-22, 1, 8, 4, OAKLOG, a.mix(OAKLEAF, 1, ACACIALEAF, 1));
      a.oak(21, 1, 7, 4, OAKLOG, a.mix(OAKLEAF, 1, ACACIALEAF, 1));
      for (int x = 11; x <= 23; x += 3) {
         for (int z = 13; z <= 18; z++) {
            a.put(x, 1, z, z % 5 == 3 ? FENCE : OAKLEAF);
            a.put(x, 2, z, z % 2 == 0 ? OAKLEAF : 0);
         }
      }
      a.wild(-30, -26, 30, 26, 18, b(37), b(31, 1));
   }

   /** Plain walls with a solid floor under them. */
   static void box(Arch a, int x0, int z0, int x1, int z1, int y, int h, int wall) {
      a.f(x0 + 1, y, z0 + 1, x1 - 1, y + h - 1, z1 - 1, 0);
      a.walls(x0, y, z0, x1, y + h - 1, z1, wall);
   }

   static void victorian(Arch a) {
      int main = clay(3), trim = QUARTZ;
      M slate = SBR.body(b(98)), white = QTZ;
      a.plot(0, 0, 24, 22, GRASS);
      a.f(-11, 1, -10, 10, 1, 7, BRICK);
      a.f(-14, 1, 3, 10, 1, 12, BRICK);
      Skin low = new Skin(QUARTZ, QUARTZ, main, BRICK).win(PANE, 2, 3, 1, 5).sill(b(156)).head(white);
      Skin up = low.copy().win(PANE, 1, 2, 1, 4);
      for (int y : new int[]{2, 8}) {
         a.storey(-11, -10, 10, 7, y, 5, y == 2 ? low : up);
         a.storey(2, 5, 10, 12, y, 5, y == 2 ? low : up);
         a.f(3, y, 4, 9, y + 3, 6, 0);
         a.f(-12, y + 5, -11, 11, y + 5, 8, QTZ.slab);
         a.f(1, y + 5, 5, 11, y + 5, 13, QTZ.slab);
         a.f(-10, y + 5, -9, 9, y + 5, 6, SPRUCE.full);
         a.f(3, y + 5, 6, 9, y + 5, 11, SPRUCE.full);
      }
      a.gable(-11, -10, 10, 7, 14, 1, 1, "h112", slate, white, main);
      a.gableZ(2, 4, 10, 12, 14, 1, 1, "12", slate, white, main);
      a.wheel(6, 16, 11, 1.3, -1, glass(1));
      a.f(5, 15, 12, 7, 15, 12, su(QTZ, N));
      // corner turret
      a.disc(-11, 7, 4.3, 1, 1, BRICK);
      a.tube(-11, 7, 4.3, 3.2, 2, 19, main);
      a.disc(-11, 7, 3.2, 2, 19, 0);
      for (int y : new int[]{7, 13, 19}) {
         a.disc(-11, 7, 4.6, y, y, QUARTZ);
      }
      for (int y : new int[]{3, 9, 15}) {
         for (int k = 0; k < 8; k++) {
            double t = k * Math.PI / 4;
            int x = -11 + (int)Math.round(Math.cos(t) * 4.1), z = 7 + (int)Math.round(Math.sin(t) * 4.1);
            a.f(x, y, z, x, y + 2, z, PANE);
         }
      }
      a.spire(-11, 7, 20, cone(5.4, 11, 0.85), slate);
      a.f(-11, 31, 7, -11, 33, 7, FENCE);
      a.f(-9, 2, 5, -8, 4, 5, 0);
      a.f(-9, 8, 5, -8, 10, 5, 0);
      // porch
      a.f(-8, 1, 8, 1, 1, 12, SPRUCE.full);
      for (int x : new int[]{-7, -3, 1}) {
         a.f(x, 2, 12, x, 5, 12, FENCE);
         a.s(x, 6, 12, QUARTZ);
      }
      a.f(-8, 6, 12, 1, 6, 12, QTZ.slab);
      a.f(-8, 6, 8, 1, 6, 11, SBR.slab);
      a.f(-8, 6, 13, 2, 6, 13, SBR.slab);
      a.f(-7, 2, 12, 1, 2, 12, FENCE);
      a.f(-5, 2, 12, -4, 2, 12, 0);
      a.f(-5, 1, 13, -4, 1, 13, st(BRK, N));
      a.door(-5, 2, 7, S, 2, 64, QUARTZ, null);
      a.dormer(-3, 16, 6, S, 3, 3, 4, main, PANE, slate);
      a.dormer(-6, 16, -9, N, 5, 3, 4, main, PANE, slate);
      a.dormer(4, 16, -9, N, 5, 3, 4, main, PANE, slate);
      a.chimney(8, -5, 2, 26, BRICK, BRK);
      a.chimney(-8, -6, 14, 25, BRICK, BRK);
      a.f(7, 2, -5, 7, 3, -4, BARS);
      a.f(8, 2, -5, 8, 3, -4, GLOW);
      a.flight(5, 2, -8, W, 6, 2, SPRUCE);
      a.flight(-5, 8, -8, E, 6, 2, SPRUCE);
      a.f(-2, 2, -8, -2, 6, 5, main);
      a.f(-2, 2, 2, -2, 4, 3, 0);
      a.f(-1, 8, -4, 8, 12, -4, main);
      a.f(2, 8, -4, 3, 9, -4, 0);
      a.room(-9, -8, -3, 3, 2, "library", 14);
      a.room(-1, -5, 8, 4, 2, "living", 11);
      a.room(4, 6, 8, 10, 2, "kitchen", -1);
      a.room(-9, -4, -2, 5, 8, "study", 13);
      a.room(0, -3, 8, 5, 8, "bed", 10);
      a.room(4, 6, 8, 10, 8, "bed", 6);
      for (int y : new int[]{7, 13}) {
         a.lamp(-6, y, -1, 0);
         a.lamp(4, y, 0, 0);
         a.lamp(6, y, 9, 0);
      }
      a.fence(-19, -16, 18, 18, 1, BARS);
      for (int x = -19; x <= 18; x += 37) {
         for (int z = -16; z <= 18; z += 17) {
            a.f(x, 1, z, x, 2, z, BRICK);
            a.s(x, 3, z, STN.slab);
         }
      }
      a.f(-6, 1, 18, -3, 1, 18, 0);
      a.path(-5, 13, -4, 23, 2.6, a.mix(BRICK, 4, STONE, 1, HARDCLAY, 1));
      a.oak(14, 1, 14, 6, DARKLOG, DARKLEAF);
      a.oak(-16, 1, -8, 8, DARKLOG, DARKLEAF);
      for (int x = 3; x <= 12; x += 2) {
         a.put(x, 1, 14, OAKLEAF);
      }
      a.lantern(-8, 1, 15, NFENCE, 2);
      a.wild(-24, -22, 24, 22, 26, b(38, 4), b(38, 6), b(38, 8));
   }

   static void treehouse(Arch a) {
      int bark = OAKLOG | 12, plank = a.mix(SPRUCE.full, 4, DARK.full, 1, OAK.full, 1);
      a.plot(0, 0, 21, 20, a.patch(GRASS, PODZOL, 35));
      for (int y = -2; y <= 26; y++) {
         double rad = 2.6 + 3.2 * Math.exp(-Math.max(0, y) / 3.0) - y * 0.03;
         a.disc(Math.sin(y * 0.13) * 1.2, Math.cos(y * 0.1) * 0.8, rad, y, y, bark);
      }
      for (int k = 0; k < 7; k++) {
         double t = k * Math.PI * 2 / 7 + 0.3;
         a.line(Math.cos(t) * 4, 2, Math.sin(t) * 4, Math.cos(t) * 9, 0, Math.sin(t) * 9, bark);
         a.line(Math.cos(t) * 3, 1, Math.sin(t) * 3, Math.cos(t + 0.15) * 8, 0, Math.sin(t + 0.15) * 8, bark);
      }
      double[][] limbs = {{0.2, 13, 24}, {1.5, 11, 27}, {2.7, 12, 25}, {3.9, 13, 28}, {5.2, 11, 24}};
      for (double[] l : limbs) {
         double x = Math.cos(l[0]) * l[1], z = Math.sin(l[0]) * l[1];
         a.line(0, 19, 0, x * 0.6, l[2] - 2, z * 0.6, bark);
         a.line(0.6, 18, 0.6, x * 0.6, l[2] - 3, z * 0.6, bark);
         a.line(x * 0.6, l[2] - 2, z * 0.6, x, l[2], z, bark);
         a.blob(x, l[2] + 1, z, 6, 3.6, 6, a.mix(OAKLEAF, 3, JUNGLELEAF, 1));
         a.blob(x * 0.55, l[2] + 2.5, z * 0.55, 5, 3.4, 5, OAKLEAF);
      }
      a.blob(0, 31, 0, 7, 4, 7, OAKLEAF);
      deck(a, 0, 0, 10.4, 9, plank);
      deck(a, 9, -7, 5.2, 14, plank);
      // cabin on the main deck, east of the trunk
      cabin(a, 3, 0, 9, 7, 10, plank);
      cabin(a, 6, -10, 12, -5, 15, plank);
      a.f(5, 10, 0, 6, 12, 0, 0);
      a.s(5, 10, 0, b(64, 1));
      a.s(5, 11, 0, b(64, 8));
      a.f(9, 15, -5, 9, 16, -5, 0);
      a.s(9, 15, -5, b(64, 3));
      a.s(9, 16, -5, b(64, 8));
      a.room(4, 1, 8, 6, 10, "living", 13);
      a.room(7, -9, 11, -6, 15, "bed", 3);
      a.at(-3, 1, 6, S, () -> {
         for (int i = 0; i < 8; i++) {
            a.f(i % 8, i + 1, 0, i % 8, i + 1, 1, SPRUCE.slab);
         }
      });
      a.f(-4, 1, 0, -4, 9, 0, 0);
      for (int k = 0; k < 18; k++) {
         double t = 2.4 + k * 0.30;
         int x = (int)Math.round(Math.cos(t) * 5.6), z = (int)Math.round(Math.sin(t) * 5.6);
         a.f(x, 1 + k / 2, z, x, 3 + k / 2, z, 0);
         a.s(x, 1 + k / 2, z, k % 2 == 0 ? SPRUCE.slab : top(SPRUCE));
         int px = (int)Math.round(Math.cos(t) * 4.6), pz = (int)Math.round(Math.sin(t) * 4.6);
         a.s(px, 1 + k / 2, pz, k % 2 == 0 ? SPRUCE.slab : top(SPRUCE));
         if (k % 3 == 0) {
            a.f(x, 0, z, x, k / 2, z, FENCE);
         }
      }
      a.lantern(9, 1, 11, FENCE, 2);
      a.oak(-15, 1, -11, 6, OAKLOG, OAKLEAF);
      a.birch(15, 1, 12, 7);
      a.rock(-13, 1, 9, 2, a.mix(MOSSY, 1, COBBLE, 1, STONE, 1));
      a.wild(-22, -22, 22, 22, 60, b(38, 1), b(38, 8), b(40), b(39));
      a.ivy(-12, 6, -12, 14, 24, 12, 22);
   }

   private static void deck(Arch a, double cx, double cz, double rad, int y, int plank) {
      a.tube(cx, cz, rad, 0, y, y, plank);
      a.tube(cx, cz, rad + 0.6, rad - 0.5, y, y, OAKLOG | 4);
      a.over = false;
      a.tube(cx, cz, rad + 0.4, rad - 0.7, y + 1, y + 1, FENCE);
      a.over = true;
      for (int k = 0; k < 6; k++) {
         double t = k * Math.PI / 3 + 0.4;
         a.line(cx * 0.4 + Math.cos(t) * 2, y - 5, cz * 0.4 + Math.sin(t) * 2, cx + Math.cos(t) * (rad - 1), y - 1, cz + Math.sin(t) * (rad - 1), OAKLOG | 12);
         int x = (int)Math.round(cx + Math.cos(t) * rad), z = (int)Math.round(cz + Math.sin(t) * rad);
         if (k % 2 == 0) {
            a.put(x, y + 1, z, FENCE);
            a.put(x, y + 2, z, GLOW);
         }
      }
   }

   private static void cabin(Arch a, int x0, int z0, int x1, int z1, int y, int plank) {
      a.f(x0, y, z0, x1, y + 6, z1, 0);
      a.f(x0, y - 1, z0, x1, y - 1, z1, plank);
      a.walls(x0, y, z0, x1, y + 2, z1, plank);
      for (int x : new int[]{x0, x1}) {
         for (int z : new int[]{z0, z1}) {
            a.f(x, y, z, x, y + 2, z, OAKLOG);
         }
      }
      a.gable(x0, z0, x1, z1, y + 3, 1, 1, "h1", DARK, SPRUCE, plank);
      a.f(x1, y + 1, z0 + 2, x1, y + 1, z1 - 2, PANE);
      a.f(x0 + 2, y + 1, z1, x1 - 2, y + 1, z1, PANE);
      a.s((x0 + x1) / 2, y + 3, (z0 + z1) / 2, GLOW);
   }
}
