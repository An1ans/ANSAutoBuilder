package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** City buildings, old and modern. */
final class ArchTown {
   private ArchTown() {
   }

   static int paving(Arch a) {
      return a.mix(b(98), 5, STONE, 3, SMOOTH, 1, COBBLE, 1);
   }

   /** Pavement slab with a kerb and a strip of street in front. */
   static void street(Arch a, int x0, int z0, int x1, int z1, int road) {
      a.f(x0, 0, z0, x1, 0, z1, paving(a));
      a.f(x0, 0, z1 + 1, x1, 0, z1 + 1, SMOOTH);
      if (road > 0) {
         a.f(x0, 0, z1 + 2, x1, 0, z1 + 1 + road, a.mix(b(172), 0, COBBLE, 3, STONE, 2, GRAVEL, 1));
      }
   }

   static void townHall(Arch a) {
      int wall = a.mix(SANDSTONE, 1, b(24, 2), 6), stone = ArchHomes.wallStone(a);
      M roof = NET;
      street(a, -26, -16, 26, 20, 0);
      a.f(-22, 1, -12, 22, 2, 8, stone);
      Skin arc = new Skin(b(24, 2), b(24, 1), wall, SBRICK).win(PANE, 2, 3, 1, 5).sill(b(128)).head(SND);
      a.storey(-22, -12, 22, 8, 3, 6, arc);
      a.f(-22, 9, -12, 22, 9, 8, b(24, 1));
      a.ring(-23, 9, -13, 23, 9, SND, true, true);
      a.f(-20, 9, -10, 20, 9, 6, DARK.full);
      a.storey(-22, -12, 22, 8, 10, 6, arc.copy().win(PANE, 2, 4, 1, 5));
      a.ring(-23, 16, -13, 23, 9, SND, true, true);
      a.f(-20, 16, -10, 20, 16, 6, DARK.full);
      a.hip(-22, -12, 22, 8, 17, 1, "h222hhh", roof, 0);
      for (int x : new int[]{-16, -11, 11, 16}) {
         a.dormer(x, 18, 8, S, 3, 4, 3, b(24, 2), PANE, roof);
         a.dormer(x, 18, -12, N, 3, 4, 3, b(24, 2), PANE, roof);
      }
      // clock tower
      ArchHomes.box(a, -5, 3, 5, 13, 1, 30, wall);
      for (int x : new int[]{-5, 5}) {
         for (int z : new int[]{3, 13}) {
            a.f(x, 1, z, x, 31, z, b(24, 2));
            a.f(x + (x > 0 ? 1 : -1), 1, z, x + (x > 0 ? 1 : -1), 28, z, SBRICK);
            a.f(x, 1, z + (z > 5 ? 1 : 0), x, 28, z + (z > 5 ? 1 : 0), SBRICK);
         }
      }
      for (int y : new int[]{9, 16, 23}) {
         a.ring(-6, y, 2, 6, 14, SND, true, true);
         a.f(-4, y, 4, 4, y, 12, DARK.full);
      }
      a.at(0, 27, 13, S, () -> clock(a));
      a.at(5, 27, 8, E, () -> clock(a));
      a.at(-5, 27, 8, W, () -> clock(a));
      a.ring(-6, 31, 2, 6, 14, SND, true, true);
      a.f(-5, 31, 3, 5, 31, 13, b(24, 1));
      for (int x : new int[]{-4, 4}) {
         for (int z : new int[]{4, 12}) {
            a.f(x, 32, z, x, 35, z, b(24, 2));
         }
      }
      a.walls(-4, 32, 4, 4, 32, 12, WALL);
      a.s(0, 35, 8, GOLD);
      a.f(0, 36, 8, 0, 36, 8, FENCE);
      a.f(-4, 36, 4, 4, 36, 12, SPRUCE.full);
      a.hip(-4, 4, 4, 12, 37, 1, "h11222", roof, 0);
      a.f(0, 44, 8, 0, 48, 8, NFENCE);
      a.s(1, 47, 8, wool(11));
      a.s(1, 46, 8, wool(4));
      a.s(2, 47, 8, wool(11));
      a.s(2, 46, 8, wool(4));
      for (int s : new int[]{S, E, W}) {
         a.at(s == S ? 0 : s == E ? 5 : -5, 11, s == S ? 13 : 8, s, () -> {
            a.f(-1, 0, 0, 1, 4, 0, PANE);
            a.f(-1, 7, 0, 1, 10, 0, PANE);
            a.f(-2, -1, 1, 2, -1, 1, su(SND, N));
         });
      }
      // portal
      a.f(-2, 3, 13, 2, 7, 13, 0);
      a.f(-2, 7, 13, -2, 7, 13, su(SND, W));
      a.s(2, 7, 13, su(SND, E));
      a.f(-4, 3, 4, 4, 8, 12, 0);
      a.f(-4, 2, 4, 4, 2, 13, SMOOTH);
      a.f(-3, 3, 3, 3, 7, 6, 0);
      for (int i = 0; i < 3; i++) {
         a.f(-5 - i, 2 - i, 14, 5 + i, 2 - i, 14 + i, SMOOTH);
         a.f(-5 - i, 2 - i, 15 + i, 5 + i, 2 - i, 15 + i, st(SBR, N));
      }
      a.f(-4, 0, 14, 4, 0, 17, paving(a));
      for (int x : new int[]{-1, 0, 1}) {
         a.f(x, 3, 3, x, 3, 12, carpet(14));
      }
      a.flight(-18, 3, 3, N, 7, 2, SBR);
      a.flight(17, 3, 3, N, 7, 2, SBR);
      a.f(-8, 3, -10, -8, 8, 6, wall);
      a.f(8, 3, -10, 8, 8, 6, wall);
      a.f(-8, 3, 0, -8, 5, 1, 0);
      a.f(8, 3, 0, 8, 5, 1, 0);
      a.room(-20, -10, -9, 6, 3, "study", 11);
      a.room(9, -10, 20, 6, 3, "library", 13);
      a.room(-20, -10, 20, 2, 10, "tavern", 14);
      for (int x = -16; x <= 16; x += 8) {
         a.lamp(x, 9, -3, 1);
         a.lamp(x, 16, -3, 1);
      }
      for (int x : new int[]{-20, -12, 12, 20}) {
         a.lantern(x, 1, 17, NFENCE, 3);
         a.f(x - 2, 1, 12, x + 2, 1, 14, OAKLEAF);
      }
      a.lamp(0, 9, 8, 1);
   }

   private static void clock(Arch a) {
      a.wheel(0, 0, 0, 3.6, -1, QUARTZ);
      a.wheel(0, 0, 1, 3.7, 2.9, NBRICK);
      a.f(0, 0, 1, 0, 2, 1, NFENCE);
      a.f(-1, 0, 1, -1, 0, 1, NFENCE);
   }

   /** Street corner building with a mansard and shops below. */
   static void parisCorner(Arch a) {
      int lime = a.mix(b(24, 2), 12, SANDSTONE, 1);
      street(a, -17, -14, 17, 17, 0);
      a.f(-13, 1, -10, 13, 1, 11, SMOOTH);
      Skin shop = new Skin(DARK.full, DARK.full, DARK.full, DARK.full).win(GLASS, 4, 3, 1, 6);
      a.storey(-13, -10, 13, 11, 2, 5, shop);
      Skin flat = new Skin(b(24, 2), 0, lime, 0).win(PANE, 1, 3, 1, 3).head(SND);
      for (int k = 0; k < 3; k++) {
         int y = 8 + k * 6;
         a.f(-14, y - 1, -11, 14, y - 1, 12, SND.slab | 8);
         a.f(-11, y - 1, -8, 11, y - 1, 9, SPRUCE.full);
         a.storey(-13, -10, 13, 11, y, 5, flat);
         if (k != 1) {
            for (int x = -14; x <= 14; x++) {
               a.put(x, y, 12, BARS);
               a.put(x, y, -11, BARS);
            }
            for (int z = -10; z <= 11; z++) {
               a.put(14, y, z, BARS);
               a.put(-14, y, z, BARS);
            }
         }
      }
      a.ring(-14, 25, -11, 14, 12, SND, true, true);
      a.f(-13, 25, -10, 13, 25, 11, b(24, 2));
      a.f(-11, 25, -8, 11, 25, 9, SPRUCE.full);
      M zinc = SBR.body(clay(9));
      a.hip(-13, -10, 13, 11, 26, 0, "33hhhhhh", zinc, 0);
      a.f(-11, 26, -8, 11, 30, 9, 0);
      for (int x = -9; x <= 9; x += 6) {
         a.dormer(x, 26, 11, S, 3, 3, 3, b(24, 2), PANE, zinc);
         a.dormer(x, 26, -10, N, 3, 3, 3, b(24, 2), PANE, zinc);
      }
      for (int z = -6; z <= 7; z += 6) {
         a.dormer(13, 26, z, E, 3, 3, 3, b(24, 2), PANE, zinc);
         a.dormer(-13, 26, z, W, 3, 3, 3, b(24, 2), PANE, zinc);
      }
      // rounded corner turret
      a.tube(13, 11, 4.4, 3.3, 7, 30, lime);
      a.disc(13, 11, 3.3, 7, 30, 0);
      for (int y : new int[]{7, 13, 19, 25, 31}) {
         a.disc(13, 11, y == 25 || y == 31 ? 5 : 4.6, y, y, b(24, 2));
      }
      for (int y : new int[]{8, 14, 20, 26}) {
         for (int k = -1; k <= 3; k++) {
            double t = k * Math.PI / 4;
            a.f(13 + (int)Math.round(Math.cos(t) * 4), y + 1, 11 + (int)Math.round(Math.sin(t) * 4), 13 + (int)Math.round(Math.cos(t) * 4), y + 3, 11 + (int)Math.round(Math.sin(t) * 4), PANE);
         }
         a.f(9, y, 8, 11, y + 2, 9, 0);
      }
      for (int i = 0; i < 6; i++) {
         a.disc(13, 11, new double[]{4.6, 4.4, 4, 3.4, 2.5, 1.3}[i], 32 + i, 32 + i, zinc.full);
      }
      a.f(13, 38, 11, 13, 40, 11, NFENCE);
      a.disc(13, 11, 4.2, 2, 6, 0);
      for (int k = 0; k < 3; k++) {
         a.f(new int[]{17, 13, 9}[k], 1, new int[]{11, 15, 11}[k], new int[]{17, 13, 9}[k], 6, new int[]{11, 15, 11}[k], b(24, 2));
      }
      a.disc(13, 11, 4.6, 7, 7, b(24, 2));
      a.disc(13, 11, 4.4, 1, 1, SMOOTH);
      a.f(9, 2, 10, 10, 4, 10, 0);
      a.door(3, 2, 11, S, 2, 64, DARK.full, null);
      a.door(-9, 2, 11, S, 1, 64, DARK.full, null);
      a.f(3, 1, 12, 4, 1, 12, st(SBR, N));
      a.s(-9, 1, 12, st(SBR, N));
      a.awning(-7, 6, 11, S, 8, 14, 0);
      a.at(13, 6, 7, E, () -> a.awning(0, 0, 0, S, 14, 13, 0));
      for (int k = 0; k < 4; k++) {
         a.flight(k % 2 == 0 ? -10 : -5, k == 0 ? 2 : 2 + 6 * k - (k == 0 ? 0 : 0), -7, k % 2 == 0 ? E : W, k == 0 ? 6 : 6, 1, SPRUCE);
      }
      a.f(-2, 2, -8, -2, 6, 9, lime);
      a.f(-2, 2, 1, -2, 4, 2, 0);
      a.room(-1, -8, 11, 9, 2, "shop", 14);
      a.room(-11, -5, -3, 9, 2, "kitchen", -1);
      String[] kinds = {"living", "bed", "library", "study"};
      for (int k = 0; k < 4; k++) {
         int y = 8 + 6 * k;
         a.f(1, y, -8, 1, y + 4, 9, k < 3 ? wool(0) : SPRUCE.full);
         a.f(1, y, 0, 1, y + 2, 1, 0);
         a.room(-11, -5, 0, 9, y, kinds[k], 1 + k * 3);
         a.room(2, -8, 11, 9, y, kinds[(k + 1) % 4], 14 - k);
         a.lamp(-6, y + 5, 3, 0);
         a.lamp(6, y + 5, 0, 0);
      }
      a.lamp(5, 7, 0, 0);
      a.lamp(-7, 7, 3, 0);
      a.chimney(-9, 0, 26, 36, BRICK, BRK);
      a.chimney(4, -3, 26, 36, BRICK, BRK);
      for (int x : new int[]{-15, 2}) {
         a.lantern(x, 1, 16, NFENCE, 3);
      }
      for (int x : new int[]{-13, -8, -3}) {
         a.s(x, 1, 15, FENCE);
         a.s(x, 2, 15, b(171, 0));
         a.s(x + 1, 1, 15, st(SPRUCE, E));
         a.s(x - 1, 1, 15, st(SPRUCE, W));
      }
   }

   static void bookCafe(Arch a) {
      int brick = BRICK;
      street(a, -14, -12, 14, 13, 0);
      a.f(-10, 1, -9, 9, 1, 7, SBRICK);
      Skin low = new Skin(SPRUCELOG, axis(DARKLOG, true), brick, SBRICK).win(GLASS, 4, 3, 1, 6).head(DARK);
      a.storey(-10, -9, 9, 7, 2, 5, low);
      a.f(-11, 7, -10, 10, 7, 8, DARK.full);
      a.f(-8, 7, -7, 7, 7, 5, OAK.full);
      a.storey(-10, -9, 9, 7, 8, 5, new Skin(BRICK, 0, brick, 0).win(PANE, 2, 3, 1, 5).sill(b(109)).head(SBR));
      a.f(-10, 13, -9, 9, 13, 7, b(45));
      a.ring(-11, 13, -10, 10, 8, BRK, true, true);
      a.f(-8, 13, -7, 7, 13, 5, OAK.full);
      // stepped gable facing the street
      for (int i = 0; i <= 9; i++) {
         int top = 14 + (9 - i) / 2 * 2 + 1;
         a.f(-1 - i, 14, 7, -1 - i, top, 7, brick);
         a.f(i, 14, 7, i, top, 7, brick);
         a.s(-1 - i, top + 1, 7, b(44, 5));
         a.s(i, top + 1, 7, b(44, 5));
      }
      a.gableZ(-10, -9, 9, 6, 13, 0, 0, "1", SBR.body(SBRICK), null, brick);
      a.wheel(-0.5, 18.5, 7, 1.6, -1, PANE);
      a.window(-5, 15, 7, S, 2, 2, PANE, SBR, 0);
      a.window(3, 15, 7, S, 2, 2, PANE, SBR, 0);
      // sign: an open book
      a.f(-2, 13, 8, 1, 13, 8, DARK.full);
      a.f(10, 8, 9, 13, 8, 9, FENCE);
      a.f(11, 6, 9, 11, 7, 9, wool(0));
      a.f(12, 6, 9, 12, 7, 9, wool(0));
      a.f(13, 6, 9, 13, 7, 9, wool(14));
      a.f(10, 8, 8, 10, 8, 9, FENCE);
      a.door(-1, 2, 7, S, 2, 64, DARK.full, null);
      a.f(-1, 1, 8, 0, 1, 8, st(SBR, N));
      a.awning(-9, 6, 7, S, 7, 13, 0);
      a.awning(2, 6, 7, S, 7, 13, 0);
      a.f(-9, 1, 9, -4, 1, 9, 0);
      a.flight(6, 2, -7, W, 6, 2, OAK);
      // galleries of books
      for (int z = -4; z <= 3; z += 3) {
         a.f(-8, 2, z, -4, 4, z, BOOKS);
         a.s(-6, 5, z, GLOW);
         a.f(-8, 8, z, -4, 10, z, BOOKS);
      }
      a.f(4, 2, -1, 7, 2, -1, su(SPRUCE, N));
      a.f(4, 2, 0, 4, 2, 3, su(SPRUCE, W));
      a.s(5, 3, -1, b(117));
      a.s(7, 3, -1, b(140, 1));
      a.f(-2, 7, -3, 3, 7, 2, 0);
      a.walls(-3, 8, -4, 4, 8, 3, FENCE);
      a.f(-1, 9, 0, 0, 9, 0, GLOW);
      a.f(-1, 10, 0, -1, 12, 0, FENCE);
      a.f(0, 10, 0, 0, 12, 0, FENCE);
      a.room(-8, -7, 7, 5, 2, "library", -1);
      a.room(-8, -7, 7, 5, 8, "library", -1);
      a.room(-7, -6, 6, 4, 14, "store", -1);
      a.lamp(5, 13, 3, 0);
      a.lamp(-6, 13, -6, 0);
      for (int x : new int[]{-8, -4, 5}) {
         a.s(x, 1, 11, FENCE);
         a.s(x, 2, 11, b(171, 1));
         a.s(x - 1, 1, 11, st(OAK, W));
         a.s(x + 1, 1, 11, st(OAK, E));
      }
      a.birch(12, 1, 11, 6);
      a.walls(11, 1, 10, 13, 1, 12, 0);
      a.f(12, 0, 11, 12, 0, 11, GRASS);
      a.lantern(-12, 1, 11, NFENCE, 3);
      a.f(10, 1, -6, 11, 2, -4, b(54, 5));
      a.f(10, 1, -6, 11, 2, -4, 0);
      a.f(-12, 1, -7, -12, 1, -3, OAKLEAF);
      a.ivy(-12, 2, -11, 11, 13, 6, 26);
      a.chimney(5, -5, 14, 24, BRICK, BRK);
   }

   static void bakery(Arch a) {
      int wall = clay(0), stone = ArchHomes.rubble(a);
      a.plot(0, 0, 17, 16, GRASS);
      street(a, -11, 5, 12, 11, 0);
      a.f(-8, 1, -7, 7, 1, 6, stone);
      a.walls(-7, 2, -6, 6, 5, 5, stone);
      a.f(-6, 2, -5, 5, 5, 4, 0);
      a.f(-6, 1, -5, 5, 1, 4, a.mix(BRICK, 3, HARDCLAY, 2));
      a.f(-8, 6, -7, 7, 6, 6, axis(OAKLOG, true));
      a.f(-6, 6, -5, 5, 6, 4, OAK.full);
      a.storey(-8, -7, 7, 6, 7, 4, new Skin(OAKLOG, OAKLOG, wall, 0).win(PANE, 2, 2, 1, 5).sill(b(53)).flowers(OAKLEAF));
      a.gableZ(-8, -7, 7, 6, 11, 1, 1, "h1112", SPRUCE.body(SPRUCE.full), OAK, wall);
      a.f(-1, 13, 5, 0, 14, 5, PANE);
      // bread oven at the back
      a.ball(0, 1, -9, 4.5, 5, 4, 0, 1, a.mix(BRICK, 5, HARDCLAY, 1));
      a.f(-1, 2, -8, 1, 3, -6, 0);
      a.f(-1, 2, -9, 1, 2, -9, GLOW);
      a.f(-1, 2, -7, 1, 2, -7, BARS);
      a.chimney(0, -10, 5, 20, BRICK, BRK);
      a.window(-5, 3, 5, S, 3, 2, GLASS, OAK, b(53));
      a.window(3, 3, 5, S, 3, 2, GLASS, OAK, b(53));
      a.window(6, 3, 1, E, 3, 2, PANE, OAK, b(53));
      a.window(-7, 3, -1, W, 3, 2, PANE, OAK, b(53));
      a.f(-1, 2, 5, 1, 4, 5, OAKLOG);
      a.s(0, 2, 5, b(64, 3));
      a.s(0, 3, 5, b(64, 8));
      a.s(0, 1, 6, st(COB, N));
      a.f(0, 1, 7, 0, 1, 7, 0);
      a.awning(-6, 5, 6, S, 5, 4, 0);
      a.awning(2, 5, 6, S, 5, 4, 0);
      for (int x : new int[]{-6, 2}) {
         a.f(x, 1, 8, x + 4, 1, 8, su(OAK, N));
         a.f(x, 2, 8, x + 1, 2, 8, b(170));
         a.s(x + 3, 2, 8, MELON);
         a.s(x + 4, 2, 8, b(86));
      }
      a.f(8, 5, 6, 10, 5, 6, FENCE);
      a.f(9, 3, 6, 10, 4, 6, b(170, 4));
      a.f(-4, 2, 1, 4, 2, 1, su(SPRUCE, S));
      a.s(3, 2, 1, 0);
      a.s(-2, 3, 1, b(92));
      a.s(1, 3, 1, b(140, 2));
      a.flight(-5, 2, -5, E, 5, 1, OAK);
      a.room(-6, -5, 5, 0, 2, "kitchen", -1);
      a.room(-6, -5, 5, 4, 7, "bed", 4);
      a.lamp(0, 6, 3, 0);
      a.lamp(3, 6, -3, 0);
      a.lamp(0, 11, 0, 0);
      a.f(-6, 11, -5, 5, 11, 4, OAK.full);
      a.f(-13, 1, -4, -10, 2, -1, axis(OAKLOG, true));
      a.f(-13, 3, -4, -10, 3, -3, axis(OAKLOG, true));
      a.oak(12, 1, -7, 6, OAKLOG, OAKLEAF);
      a.bush(-11, 1, 3, OAKLEAF);
      a.path(1, 11, 3, 17, 3, ArchHomes.trail(a));
      a.lantern(-10, 1, 10, FENCE, 2);
      a.wild(-18, -17, 18, 17, 36, b(37), b(38, 0));
   }

   static void marketHall(Arch a) {
      street(a, -22, -14, 22, 14, 0);
      int iron = a.mix(clay(13), 1, clay(13), 1);
      for (int z = -10; z <= 10; z += 5) {
         for (int x : new int[]{-18, -7, 7, 18}) {
            a.s(x, 1, z, SBCHISEL);
            a.f(x, 2, z, x, x == -7 || x == 7 ? 11 : 6, z, iron);
         }
         for (int x : new int[]{-1, 1}) {
            for (int i = 1; i <= 2; i++) {
               a.s(x * 7 - x * i, 7 - i + 2, z, NFENCE);
               a.s(x * 18 - x * i, 7 - i, z, NFENCE);
               a.s(x * 7 + x * i, 7 - i, z, NFENCE);
            }
         }
      }
      for (int x : new int[]{-18, -7, 7, 18}) {
         int y = x == -7 || x == 7 ? 12 : 7;
         a.f(x, y, -11, x, y, 11, iron);
      }
      for (int z = -12; z <= 12; z++) {
         boolean rib = z % 5 == 0;
         for (int i = 0; i <= 9; i++) {
            double h = 5.2 * Math.sin(Math.acos(i / 9.0));
            int y = 12 + (int)Math.round(h);
            int m = rib ? iron : i <= 2 ? KEEP : i % 3 == 0 ? iron : glass(3);
            a.s(-i, y, z, m);
            a.s(i, y, z, m);
            if (i == 9) {
               a.s(-9, 12, z, iron);
               a.s(9, 12, z, iron);
            }
            int y2 = 12 + (int)Math.round(5.2 * Math.sin(Math.acos(Math.min(1, (i + 1) / 9.0))));
            for (int k = y2 + 1; k < y; k++) {
               a.s(-i, k, z, m);
               a.s(i, k, z, m);
            }
         }
         for (int x = 8; x <= 21; x++) {
            int half = 21 - x;
            int m = rib ? b(44, 5) : b(44, 6);
            a.put(x, 6 + half / 2 / 2, z, half / 2 % 2 == 0 ? m : m | 8);
            a.put(-x, 6 + half / 2 / 2, z, half / 2 % 2 == 0 ? m : m | 8);
         }
         a.f(7, 9, z, 7, 11, z, rib ? iron : PANE);
         a.f(-7, 9, z, -7, 11, z, rib ? iron : PANE);
      }
      // lantern along the ridge
      for (int z = -12; z <= 12; z++) {
         a.s(-2, 18, z, z % 5 == 0 ? iron : PANE);
         a.s(2, 18, z, z % 5 == 0 ? iron : PANE);
         a.f(-3, 19, z, 3, 19, z, b(44, 6));
         a.f(-1, 19, z, 1, 19, z, NBRICK);
         a.s(0, 20, z, b(44, 6));
      }
      for (int z : new int[]{-12, 12}) {
         for (int x = -8; x <= 8; x++) {
            int y = 12 + (int)Math.round(5.2 * Math.sin(Math.acos(Math.abs(x) / 9.0)));
            for (int k = 13; k < y; k++) {
               a.s(x, k, z, (x + k) % 3 == 0 || k == 13 ? iron : PANE);
            }
         }
         a.f(-8, 12, z, 8, 12, z, iron);
         a.wheel(0, 14, z + (z > 0 ? 1 : -1), 1.6, -1, QUARTZ);
      }
      int[] c = {14, 4, 5, 11, 1, 10, 3, 13};
      int n = 0;
      for (int z = -9; z <= 7; z += 5) {
         for (int x : new int[]{-13, 13, -2}) {
            stall(a, x, z, c[n % 8], n % 4);
            n++;
         }
      }
      for (int z = -5; z <= 5; z += 10) {
         for (int x : new int[]{-13, 0, 13}) {
            a.f(x, x == 0 ? 11 : 6, z, x, x == 0 ? 17 : 8, z, NFENCE);
            a.s(x, x == 0 ? 10 : 5, z, GLOW);
         }
      }
      for (int x : new int[]{-20, 20}) {
         a.lantern(x, 1, 13, NFENCE, 3);
         a.f(x - 1, 1, -13, x + 1, 2, -12, b(170));
      }
   }

   private static void stall(Arch a, int x, int z, int color, int goods) {
      a.f(x - 2, 1, z + 1, x + 2, 1, z + 1, su(SPRUCE, N));
      a.f(x - 2, 1, z, x - 2, 1, z, su(SPRUCE, W));
      a.s(x - 2, 2, z + 1, FENCE);
      a.s(x + 2, 2, z + 1, FENCE);
      a.f(x - 2, 1, z - 1, x - 2, 2, z - 1, FENCE);
      a.f(x + 2, 1, z - 1, x + 2, 2, z - 1, FENCE);
      for (int i = -2; i <= 2; i++) {
         a.f(x + i, 3, z - 1, x + i, 3, z + 1, wool(i % 2 == 0 ? color : 0));
         a.s(x + i, 3, z + 2, carpet(i % 2 == 0 ? color : 0));
         a.s(x + i, 3, z + 2, 0);
      }
      int g = goods == 0 ? MELON : goods == 1 ? b(86) : goods == 2 ? b(170) : BOOKS;
      a.s(x - 1, 2, z + 1, goods == 3 ? b(140, 1) : g);
      a.s(x + 1, 2, z + 1, goods == 3 ? b(140, 2) : b(171, color));
      a.s(x, 1, z - 1, b(54, 3));
   }

   static void cinema(Arch a) {
      street(a, -16, -20, 16, 14, 3);
      int cream = a.mix(b(24, 2), 10, b(155), 1), dark = clay(11);
      ArchHomes.box(a, -13, -18, 13, 8, 1, 12, dark);
      a.f(-13, 1, -18, 13, 1, 8, SMOOTH);
      a.f(-13, 13, -18, 13, 13, 8, SMOOTH);
      a.walls(-13, 14, -18, 13, 14, 8, cream);
      for (int z = -17; z <= 4; z += 4) {
         a.f(13, 2, z, 13, 13, z, cream);
         a.f(-13, 2, z, -13, 13, z, cream);
         a.f(14, 1, z, 14, 11, z, cream);
         a.f(-14, 1, z, -14, 11, z, cream);
         a.s(14, 12, z, SND.slab);
         a.s(-14, 12, z, SND.slab);
      }
      a.f(-13, 2, 8, 13, 15, 8, cream);
      for (int i = 0; i < 5; i++) {
         a.f(-9 + i * 2, 16, 8, 9 - i * 2, 16 + i * 2, 8, cream);
         a.f(-8 + i * 2, 8, 9, -8 + i * 2, 15 + i * 2, 9, i == 4 ? GOLD : wool(14));
         a.f(8 - i * 2, 8, 9, 8 - i * 2, 15 + i * 2, 9, i == 4 ? GOLD : wool(14));
      }
      a.f(0, 8, 9, 0, 29, 10, wool(14));
      a.f(0, 9, 11, 0, 27, 11, GLOW);
      a.f(0, 30, 9, 0, 31, 9, GOLD);
      a.f(-1, 25, 8, 1, 26, 8, cream);
      // marquee
      a.f(-10, 6, 9, 10, 7, 13, wool(0));
      a.f(-10, 6, 13, 10, 6, 13, GLOW);
      a.f(-10, 7, 13, 10, 7, 13, wool(14));
      a.f(-9, 6, 10, 9, 6, 12, b(43, 8));
      for (int x = -8; x <= 8; x += 4) {
         a.s(x, 6, 11, GLOW);
      }
      a.f(-10, 8, 9, 10, 8, 13, STN.slab);
      for (int i : new int[]{-9, -8, -6, -4, -3, -2, 1, 2, 4, 6, 7, 9}) {
         a.s(i, 7, 14, wool(15));
      }
      a.f(-6, 2, 8, 6, 5, 8, 0);
      a.f(-6, 2, 7, 6, 5, 7, GLASS);
      for (int x : new int[]{-4, 0, 3}) {
         a.f(x, 2, 7, x + 1, 3, 7, 0);
         a.s(x, 2, 7, b(71, 3));
         a.s(x, 3, 7, b(71, 8));
         a.s(x + 1, 2, 7, b(71, 3));
         a.s(x + 1, 3, 7, b(71, 9));
         a.s(x, 1, 8, SMOOTH);
      }
      a.f(-6, 1, 9, 6, 1, 9, st(SBR, N));
      for (int x : new int[]{-11, -9, 9, 11}) {
         a.f(x, 3, 9, x, 5, 9, x % 11 == 0 ? wool(4) : wool(11));
      }
      // foyer and hall
      a.f(-12, 1, 1, 12, 1, 6, a.mix(b(155), 1, clay(15), 1));
      a.f(-12, 2, 0, 12, 12, 0, wool(14));
      a.f(-8, 2, 0, -7, 4, 0, 0);
      a.f(7, 2, 0, 8, 4, 0, 0);
      a.f(-12, 7, 1, 12, 7, 6, cream);
      a.f(-4, 2, 2, 4, 2, 2, su(DARK, S));
      a.s(-3, 3, 2, b(117));
      a.s(0, 3, 2, b(140, 1));
      a.s(3, 3, 2, b(92));
      for (int x = -8; x <= 8; x += 8) {
         a.s(x, 7, 4, GLOW);
      }
      for (int i = 0; i < 6; i++) {
         int z = -2 - i * 2, y = 5 - i;
         a.f(-12, 1, z - 1, 12, Math.max(1, y - 1), z, clay(15));
         for (int x = -10; x <= 10; x++) {
            if (Math.abs(x) > 1 || i > 6) {
               a.s(x, Math.max(2, y), z, b(114, 2));
            }
         }
         a.f(-1, Math.max(2, y), z, 1, Math.max(2, y), z, carpet(14));
      }
      a.f(-12, 1, -16, 12, 2, -15, SPRUCE.full);
      a.f(-9, 4, -17, 9, 10, -17, wool(0));
      for (int x : new int[]{-12, -11, -10, 10, 11, 12}) {
         a.f(x, 3, -16, x, 11, -16, wool(14));
      }
      a.f(-12, 11, -16, 12, 12, -16, wool(14));
      for (int z = -13; z <= -3; z += 5) {
         for (int x : new int[]{-12, 12}) {
            a.s(x, 8, z, GLOW);
            a.s(x, 7, z, BARS);
         }
         a.f(-11, 12, z, 11, 12, z, b(172));
      }
      a.f(-8, 2, -1, -7, 5, -1, 0);
      a.f(7, 2, -1, 8, 5, -1, 0);
      a.flight(-8, 2, -1, N, 2, 2, NET);
      a.flight(8, 2, -1, N, 2, 2, NET);
      for (int x : new int[]{-14, 14}) {
         a.lantern(x, 1, 12, NFENCE, 3);
      }
      a.f(6, 14, -12, 9, 16, -9, IRON);
      a.f(-9, 14, -14, -6, 15, -8, b(43, 8));
   }

   static void fireStation(Arch a) {
      int brick = BRICK;
      street(a, -18, -13, 19, 14, 0);
      a.f(-15, 1, -10, 8, 1, 7, SMOOTH);
      ArchHomes.box(a, -15, -10, 8, 7, 2, 7, brick);
      for (int x : new int[]{-13, -6, 1}) {
         a.f(x, 1, 7, x + 5, 5, 7, 0);
         a.f(x, 1, 5, x + 5, 1, 9, STONE);
         a.f(x, 6, 7, x + 5, 6, 7, b(24, 2));
         a.s(x, 5, 7, su(BRK, W));
         a.s(x + 5, 5, 7, su(BRK, E));
         a.f(x, 5, 6, x + 5, 5, 6, wool(14));
         a.f(x, 4, 6, x + 5, 4, 6, x == -6 ? wool(14) : 0);
         if (x == -6) {
            a.f(x, 2, 6, x + 5, 3, 6, wool(14));
            a.f(x + 1, 3, 6, x + 4, 3, 6, PANE);
         }
      }
      for (int x : new int[]{-15, -7, 0, 8}) {
         a.f(x, 2, 8, x, 8, 8, BRICK);
      }
      a.ring(-16, 9, -11, 9, 8, QTZ, true, true);
      a.f(-15, 9, -10, 8, 9, 7, b(155));
      a.f(-13, 9, -8, 6, 9, 5, SPRUCE.full);
      a.storey(-15, -10, 8, 7, 10, 5, new Skin(BRICK, 0, brick, 0).win(PANE, 2, 3, 1, 4).sill(b(156)).head(QTZ));
      a.ring(-16, 15, -11, 9, 8, QTZ, true, true);
      a.parapet(-15, -10, 8, 7, 15, SMOOTH, brick, QTZ);
      a.f(-6, 17, 7, -1, 19, 7, brick);
      a.f(-7, 17, 7, -7, 17, 7, brick);
      a.f(-5, 20, 7, -2, 20, 7, b(44, 7));
      a.f(-4, 18, 8, -3, 18, 8, GOLD);
      // hose tower
      ArchHomes.box(a, 8, -8, 14, -2, 1, 24, brick);
      for (int y = 4; y < 22; y += 5) {
         a.window(11, y, -2, S, 1, 3, PANE, QTZ, b(156));
         a.window(14, y, -5, E, 1, 3, PANE, QTZ, b(156));
         a.window(11, y, -8, N, 1, 3, PANE, QTZ, b(156));
      }
      a.ring(7, 24, -9, 15, -1, QTZ, true, true);
      a.f(8, 24, -8, 14, 24, -2, b(155));
      for (int x : new int[]{8, 14}) {
         for (int z : new int[]{-8, -2}) {
            a.f(x, 25, z, x, 28, z, brick);
         }
      }
      a.walls(8, 25, -8, 14, 25, -2, brick);
      a.f(11, 26, -5, 11, 27, -5, GOLD);
      a.chain(11, 28, -5, FENCE);
      a.hip(8, -8, 14, -2, 29, 1, "h12", SBR, 0);
      for (int x : new int[]{8, 14}) {
         a.f(x, 28, -8, x, 28, -2, brick);
      }
      a.f(9, 28, -8, 13, 28, -8, brick);
      a.f(9, 28, -2, 13, 28, -2, brick);
      a.f(9, 2, -7, 9, 23, -7, b(65, 3));
      a.f(8, 2, -4, 8, 4, -4, 0);
      a.f(8, 10, -4, 8, 12, -4, 0);
      a.f(9, 9, -6, 13, 9, -3, SPRUCE.full);
      engine(a, -11, -4);
      engine(a, 3, -4);
      a.f(-4, 2, -7, -4, 14, -7, BARS);
      a.f(-5, 9, -8, -3, 9, -6, 0);
      a.walls(-6, 10, -9, -2, 10, -5, FENCE);
      a.f(-4, 10, -5, -4, 10, -5, 0);
      a.flight(-13, 2, -8, E, 8, 1, SPRUCE);
      a.f(0, 10, -8, 0, 14, 5, wool(0));
      a.f(0, 10, 1, 0, 11, 1, 0);
      a.room(1, -8, 6, 5, 10, "bed", 14);
      a.room(-13, -4, -1, 5, 10, "kitchen", 14);
      a.room(-14, -9, 7, 6, 2, "work", -1);
      for (int x : new int[]{-10, -3, 4}) {
         a.lamp(x, 9, 0, 0);
         a.lamp(x, 15, 0, 0);
      }
      a.f(14, 1, 10, 14, 10, 10, IRON);
      a.f(13, 8, 10, 11, 10, 10, wool(14));
      a.f(12, 9, 10, 12, 9, 10, wool(0));
      a.f(17, 1, 5, 17, 1, 5, wool(14));
      a.s(17, 2, 5, WALL);
      a.f(9, 1, 8, 17, 1, 8, OAKLEAF);
      a.lantern(-17, 1, 12, NFENCE, 3);
   }

   private static void engine(Arch a, int x, int z) {
      a.f(x - 1, 2, z - 1, x + 1, 2, z + 6, wool(14));
      a.f(x - 1, 3, z - 1, x + 1, 4, z + 3, wool(14));
      a.f(x - 1, 3, z + 4, x + 1, 4, z + 6, GLASS);
      a.f(x - 1, 4, z + 4, x + 1, 4, z + 4, wool(14));
      a.f(x - 1, 5, z + 4, x + 1, 5, z + 6, b(44));
      a.s(x, 5, z + 5, REDSTONE);
      a.f(x, 5, z - 1, x, 5, z + 3, b(66));
      for (int k : new int[]{-1, 1}) {
         a.s(x + k, 2, z, COAL);
         a.s(x + k, 2, z + 5, COAL);
         a.f(x + k, 3, z, x + k, 3, z + 2, IRON);
      }
   }

   static void skyscraper(Arch a) {
      street(a, -18, -18, 18, 18, 0);
      int lime = a.mix(b(24, 2), 14, SANDSTONE, 1);
      int[][] tiers = {{14, 1, 14}, {11, 15, 24}, {8, 39, 20}, {5, 59, 10}};
      for (int[] t : tiers) {
         int s = t[0], y0 = t[1], h = t[2];
         a.f(-s + 1, y0, -s + 1, s - 1, y0 + h - 1, s - 1, 0);
         for (int d = 0; d < 4; d++) {
            a.at(0, y0, 0, d, () -> {
               for (int x = -s; x <= s; x++) {
                  int k = Math.floorMod(x + s, 4);
                  boolean pier = k == 0 || Math.abs(x) >= s - 1;
                  for (int y = 0; y < h; y++) {
                     a.s(x, y, s, pier || (k != 2 ? false : y % 5 == 4) ? lime : y % 5 >= 3 ? (y % 5 == 4 ? clay(8) : clay(13)) : y0 == 1 && y < 5 ? GLASS : pane(15));
                  }
                  if (pier && k == 0 && Math.abs(x) < s) {
                     a.f(x, 0, s + 1, x, h - 2, s + 1, lime);
                     a.s(x, h - 1, s + 1, st(SND, N));
                     a.s(x, h, s, lime);
                     a.s(x, h + 1, s, b(44, 1));
                  } else {
                     a.s(x, h, s, b(44, 1));
                  }
               }
            });
         }
         for (int f = y0; f <= y0 + h; f += 5) {
            a.f(-s + 1, f == 1 ? 1 : f - 1, -s + 1, s - 1, f == 1 ? 1 : f - 1, s - 1, f == 1 ? b(155) : SMOOTH);
            if (f > 1 && f < y0 + h) {
               for (int x = -s + 4; x < s; x += 6) {
                  for (int z = -s + 4; z < s; z += 6) {
                     a.s(x, f - 1, z, GLOW);
                  }
               }
            }
         }
         a.f(-s + 1, y0 + h - 1, -s + 1, s - 1, y0 + h - 1, s - 1, SMOOTH);
      }
      // crown
      for (int i = 0; i < 4; i++) {
         a.f(-4 + i, 69 + i * 2, -4 + i, 4 - i, 70 + i * 2, 4 - i, i % 2 == 0 ? lime : clay(13));
         for (int d = 0; d < 4; d++) {
            int k = i;
            a.at(0, 0, 0, d, () -> a.f(0, 69 + k * 2, 4 - k, 0, 71 + k * 2, 5 - k, GOLD));
         }
      }
      a.f(0, 77, 0, 0, 84, 0, IRON);
      a.f(0, 85, 0, 0, 90, 0, NFENCE);
      // entrance
      a.f(-3, 2, 14, 3, 8, 15, 0);
      a.f(-3, 9, 15, 3, 9, 16, GOLD);
      a.f(-4, 1, 15, -4, 9, 15, clay(15));
      a.f(4, 1, 15, 4, 9, 15, clay(15));
      a.f(-3, 5, 14, 3, 8, 14, pane(4));
      for (int x = -3; x <= 2; x += 2) {
         a.s(x, 2, 14, b(71, 3));
         a.s(x, 3, 14, b(71, 8));
         a.s(x + 1, 2, 14, b(71, 3));
         a.s(x + 1, 3, 14, b(71, 9));
      }
      a.f(-3, 4, 14, 3, 4, 14, GOLD);
      a.f(3, 2, 14, 3, 3, 14, GOLD);
      a.f(-3, 1, 15, 3, 1, 15, b(155));
      a.f(-3, 1, 16, 3, 1, 16, st(QTZ, N));
      a.f(-3, 5, 1, 3, 5, 12, 0);
      // core with the lift and stairs
      a.walls(-3, 2, -3, 3, 66, 1, clay(9));
      a.f(-2, 1, -2, -1, 66, 0, 0);
      a.f(-2, 1, -2, -2, 66, -2, b(65, 5));
      a.f(-2, 1, 0, -1, 1, 0, SMOOTH);
      a.f(0, 2, -2, 0, 66, 0, clay(9));
      for (int f = 2; f < 66; f += 5) {
         a.f(-2, f, 1, -1, f + 1, 1, 0);
         if (f < 60) {
            int s = f < 14 ? 13 : f < 38 ? 10 : 7;
            a.room(-s + 1, 4, s - 1, s - 1, f, f == 2 ? "shop" : f % 2 == 0 ? "study" : "library", f / 5 % 15);
            a.room(-s + 1, -s + 1, s - 1, -5, f, f % 2 == 0 ? "study" : "living", 11);
         }
      }
      for (int x : new int[]{-16, 16}) {
         a.lantern(x, 1, 16, NFENCE, 3);
         a.f(x, 0, -8, x, 0, 8, GRASS);
         a.birch(x, 1, -5, 5);
         a.birch(x, 1, 5, 5);
      }
   }

   static void opera(Arch a) {
      int marble = a.mix(QUARTZ, 12, wool(0), 1);
      M copper = new M(clay(9), 109, b(44, 5));
      int green = a.mix(clay(9), 1, wool(9), 12);
      street(a, -23, -30, 23, 22, 0);
      a.f(-19, 1, -27, 19, 3, 8, b(24, 2));
      ArchHomes.box(a, -18, -26, 18, 7, 4, 13, marble);
      a.f(-17, 3, -25, 17, 3, 6, b(155));
      for (int z = -24; z <= 4; z += 4) {
         for (int x : new int[]{-19, 19}) {
            a.f(x, 4, z, x, 15, z, b(155, 2));
            a.s(x, 16, z, b(155, 1));
         }
         a.window(-18, 6, z + 1, W, 3, 5, PANE, QTZ, b(156));
         a.window(18, 6, z + 3, E, 3, 5, PANE, QTZ, b(156));
      }
      a.ring(-20, 17, -28, 20, 9, QTZ, true, true);
      a.f(-19, 17, -27, 19, 17, 8, b(155));
      a.walls(-19, 18, -27, 19, 18, 8, WALL);
      a.f(-15, 17, -23, 15, 17, 4, b(155));
      // portico
      a.f(-15, 1, 8, 15, 3, 15, b(24, 2));
      for (int i = 0; i < 3; i++) {
         a.f(-15 - i, 3 - i, 16 + i, 15 + i, 3 - i, 16 + i, st(QTZ, N));
         a.f(-15 - i, 1, 8, 15 + i, 3 - i, 15 + i, b(24, 2));
      }
      for (int x = -14; x <= 14; x += 4) {
         a.s(x, 4, 14, b(155, 1));
         a.f(x, 5, 14, x, 14, 14, b(155, 2));
         a.s(x, 15, 14, b(155, 1));
         a.s(x - 1, 15, 14, su(QTZ, E));
         a.s(x + 1, 15, 14, su(QTZ, W));
      }
      a.f(-16, 16, 8, 16, 17, 15, marble);
      a.f(-14, 17, 16, 14, 17, 16, su(QTZ, N));
      a.gableZ(-16, 8, 16, 15, 18, 1, 1, "h", SBR.body(green), QTZ, marble);
      a.f(-14, 16, 9, 14, 16, 13, b(155));
      a.wheel(0, 21, 15, 2.2, -1, GOLD);
      a.wheel(0, 21, 16, 1.1, -1, marble);
      // dome over the auditorium
      a.tube(0, -11, 12.4, 11, 17, 23, marble);
      a.disc(0, -11, 11, 16, 23, 0);
      for (int k = 0; k < 16; k++) {
         double t = k * Math.PI / 8 + 0.2;
         int x = (int)Math.round(Math.cos(t) * 11.8), z = -11 + (int)Math.round(Math.sin(t) * 11.8);
         a.f(x, 19, z, x, 22, z, PANE);
      }
      a.tube(0, -11, 13.2, 10.8, 24, 24, b(155));
      a.ball(0, 24, -11, 12, 10.5, 12, 1.4, 25, green);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         for (double q = 0; q < 1.45; q += 0.05) {
            a.s((int)Math.round(Math.cos(t) * 12.2 * Math.cos(q)), 24 + (int)Math.round(10.7 * Math.sin(q)), -11 + (int)Math.round(Math.sin(t) * 12.2 * Math.cos(q)), b(155));
         }
      }
      a.tube(0, -11, 3.2, 2, 34, 37, b(155));
      a.disc(0, -11, 2, 34, 37, 0);
      a.disc(0, -11, 3.6, 38, 38, b(155));
      a.spire(0, -11, 39, cone(2.8, 4, 0.7), QTZ.body(green));
      a.f(0, 43, -11, 0, 45, -11, GOLD);
      a.f(-2, 4, 7, 1, 8, 8, 0);
      for (int x : new int[]{-8, -1, 6}) {
         a.f(x - 1, 4, 7, x + 2, 8, 7, b(155, 1));
         a.f(x, 4, 7, x + 1, 7, 7, PANE);
         a.s(x, 4, 7, b(64, 3));
         a.s(x, 5, 7, b(64, 8));
         a.s(x + 1, 4, 7, b(64, 3));
         a.s(x + 1, 5, 7, b(64, 9));
      }
      // foyer wall, seats, stage
      a.f(-17, 4, 0, 17, 15, 0, wool(14));
      a.f(-2, 4, 0, 2, 7, 0, 0);
      a.f(-17, 4, 1, 17, 4, 6, carpet(14));
      a.f(-17, 3, -25, 17, 3, -1, DARK.full);
      for (int rad = 6; rad <= 14; rad += 2) {
         for (double t = 0.15; t < Math.PI - 0.15; t += 0.05) {
            int x = (int)Math.round(Math.cos(t) * rad), z = -15 + (int)Math.round(Math.sin(t) * rad);
            if (Math.abs(x) > 1 && z < -1 && a.air(x, 4, z)) {
               a.s(x, 4, z, b(114, S));
            }
         }
      }
      a.f(-1, 4, -14, 1, 4, -1, carpet(14));
      for (int y : new int[]{8, 12}) {
         a.over = false;
         a.tube(0, -11, 17, 13, y, y, b(155));
         a.tube(0, -11, 13.9, 13, y + 1, y + 1, b(44, 7));
         a.over = true;
      }
      a.f(-12, 4, -25, 12, 14, -17, 0);
      a.f(-12, 4, -25, 12, 4, -17, SPRUCE.full);
      a.f(-13, 5, -17, 13, 15, -17, marble);
      a.f(-9, 5, -17, 9, 13, -17, 0);
      for (int x : new int[]{-9, -8, 8, 9}) {
         a.f(x, 5, -18, x, 13, -18, wool(14));
      }
      a.f(-9, 13, -18, 9, 14, -18, wool(14));
      a.f(-10, 5, -24, 10, 13, -24, a.patch(wool(3), wool(9), 45));
      a.disc(0, -11, 2.4, 26, 26, GLOW);
      a.chain(0, 27, -11, NFENCE);
      a.disc(0, -11, 1.3, 25, 25, GOLD);
      for (int x = -14; x <= 14; x += 7) {
         a.lamp(x, 16, 4, 2);
      }
      for (int x : new int[]{-20, 20}) {
         a.lantern(x, 1, 18, NFENCE, 3);
         a.lantern(x, 1, 6, NFENCE, 3);
      }
   }

   static void library(Arch a) {
      int brick = BRICK;
      a.plot(0, 0, 25, 22, GRASS);
      a.f(-18, 1, -11, 18, 1, 9, SBRICK);
      Skin sk = new Skin(SBRICK, SBRICK, brick, SBRICK).win(PANE, 2, 6, 1, 5).sill(b(109)).head(SBR);
      a.storey(-18, -11, 18, 9, 2, 9, sk);
      a.f(-18, 11, -11, 18, 11, 9, SBRICK);
      a.f(-16, 11, -9, 16, 11, 7, 0);
      a.ring(-19, 11, -12, 19, 10, SBR, true, true);
      a.gable(-18, -11, 18, 9, 12, 1, 1, "h11", COB.body(COBBLE), SBR, brick);
      // central bay
      ArchHomes.box(a, -6, 5, 6, 13, 1, 13, brick);
      a.f(-5, 1, 6, 5, 1, 12, SBRICK);
      for (int x : new int[]{-6, 6}) {
         a.f(x, 1, 13, x, 14, 13, SBRICK);
         a.f(x, 1, 14, x, 9, 14, SBRICK);
         a.s(x, 10, 14, st(SBR, N));
      }
      a.f(-5, 2, 5, 5, 12, 8, 0);
      a.gableZ(-6, 0, 6, 13, 14, 1, 1, "1", COB.body(COBBLE), SBR, brick);
      a.wheel(0, 13, 13, 2.3, -1, glass(11));
      a.wheel(0, 13, 13, 1.1, -1, glass(4));
      a.wheel(0, 13, 14, 3.2, 2.3, SBRICK);
      a.f(-2, 2, 13, 2, 7, 13, SBRICK);
      a.f(-1, 2, 13, 0, 6, 13, PANE);
      a.s(-1, 2, 13, b(64, 3));
      a.s(-1, 3, 13, b(64, 8));
      a.s(0, 2, 13, b(64, 3));
      a.s(0, 3, 13, b(64, 9));
      a.f(-2, 1, 14, 1, 1, 14, st(SBR, N));
      a.f(-4, 4, 13, -4, 7, 13, PANE);
      a.f(4, 4, 13, 4, 7, 13, PANE);
      // corner tower with a cone
      a.tube(-18, -11, 3.6, 2.4, 1, 18, brick);
      a.disc(-18, -11, 2.4, 2, 18, 0);
      a.disc(-18, -11, 4, 18, 18, SBRICK);
      a.spire(-18, -11, 19, cone(4.8, 9, 0.9), SBR);
      for (int y = 4; y < 17; y += 5) {
         a.f(-22, y, -11, -21, y + 2, -11, PANE);
         a.f(-18, y, -15, -18, y + 2, -14, PANE);
      }
      a.f(-17, 2, -9, -17, 5, -9, 0);
      // gallery and shelves
      a.f(-16, 6, -9, 16, 6, -6, SPRUCE.full);
      a.f(-16, 6, 4, -7, 6, 7, SPRUCE.full);
      a.f(7, 6, 4, 16, 6, 7, SPRUCE.full);
      a.f(-16, 6, -9, -13, 6, 7, SPRUCE.full);
      a.f(13, 6, -9, 16, 6, 7, SPRUCE.full);
      a.walls(-12, 7, -5, 12, 7, 3, FENCE);
      a.f(-12, 2, -6, -12, 5, -6, SPRUCELOG);
      for (int x : new int[]{-12, -4, 4, 12}) {
         a.f(x, 2, -6, x, 5, -6, SPRUCELOG);
      }
      a.flight(5, 2, -7, E, 5, 1, SPRUCE);
      a.f(4, 7, -8, 11, 7, -8, 0);
      for (int x = -14; x <= 14; x += 4) {
         if (Math.abs(x) > 2) {
            a.f(x, 2, -2, x, 4, 2, BOOKS);
            a.s(x, 5, 0, GLOW);
         }
      }
      a.f(-1, 2, -3, 1, 2, -3, su(DARK, S));
      a.room(-16, -9, 16, 7, 2, "library", -1);
      a.room(-16, -9, 16, 7, 7, "library", -1);
      a.f(0, 2, -1, 0, 2, 12, carpet(14));
      for (int x = -12; x <= 12; x += 8) {
         a.f(x, 12, -9, x, 12, 7, axis(SPRUCELOG, false));
         a.lamp(x, 12, -1, 2);
      }
      a.path(0, 15, 0, 23, 4, a.mix(BRICK, 5, SBRICK, 1));
      a.oak(-14, 1, 15, 7, OAKLOG, OAKLEAF);
      a.oak(15, 1, 15, 8, OAKLOG, OAKLEAF);
      a.f(-5, 1, 17, -4, 1, 18, su(SPRUCE, S));
      a.lantern(4, 1, 19, NFENCE, 3);
      a.f(7, 1, 12, 13, 1, 12, OAKLEAF);
      a.f(-13, 1, 12, -7, 1, 12, OAKLEAF);
      a.ivy(-24, 2, -17, 20, 11, 10, 14);
      a.wild(-26, -22, 26, 23, 22, b(38, 4), b(37));
   }
}
