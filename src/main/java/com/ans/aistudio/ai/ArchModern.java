package com.ans.aistudio.ai;

import static com.ans.aistudio.ai.Arch.*;

/** Contemporary buildings and parks. */
final class ArchModern {
   private ArchModern() {
   }

   private static void slabFloor(Arch a, int x0, int z0, int x1, int z1, int y, int under) {
      a.f(x0, y, z0, x1, y, z1, b(155));
      a.f(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, under);
   }

   static void poolVilla(Arch a) {
      int white = a.mix(b(155), 9, wool(0), 1), wood = a.mix(SPRUCE.full, 4, DARK.full, 1);
      a.plot(0, 0, 30, 24, GRASS);
      a.f(-18, 0, -12, 20, 0, 16, a.mix(b(43, 8), 8, b(43), 1));
      a.f(-18, 1, -12, 10, 1, 4, b(43, 8));
      // ground floor: glass living room between a stone wall and a wooden core
      a.f(-17, 2, -11, 9, 5, 3, 0);
      a.f(-17, 2, -11, -17, 5, 5, a.mix(COBBLE, 3, STONE, 3, b(1), 2));
      a.f(-17, 2, -11, 9, 5, -11, wood);
      a.f(9, 2, -11, 9, 5, 3, wood);
      a.f(-16, 2, 3, 4, 5, 3, PANE);
      a.f(5, 2, 3, 9, 5, 3, wood);
      for (int x = -12; x <= 4; x += 5) {
         a.f(x, 2, 3, x, 5, 3, IRON);
      }
      a.s(-3, 2, 3, b(71, 3));
      a.s(-3, 3, 3, b(71, 8));
      a.s(-4, 2, 3, IRON);
      a.s(-4, 3, 3, IRON);
      a.s(-2, 2, 3, IRON);
      a.s(-2, 3, 3, IRON);
      a.s(7, 2, 3, b(64, 3));
      a.s(7, 3, 3, b(64, 8));
      slabFloor(a, -19, -12, 12, 7, 6, white);
      a.f(-19, 7, -12, 12, 7, 7, 0);
      // upper volume slides out over the terrace
      a.f(-9, 7, -10, 15, 11, 6, white);
      a.f(-8, 7, -9, 14, 10, 5, 0);
      a.f(-9, 6, -10, 15, 6, 6, b(155));
      a.f(-8, 6, -9, 14, 6, 5, OAK.full);
      a.f(-7, 8, 6, 3, 10, 6, PANE);
      a.f(5, 7, 6, 14, 10, 6, 0);
      a.f(5, 7, 4, 14, 10, 4, PANE);
      a.f(5, 7, 6, 14, 7, 6, pane(0));
      a.f(15, 8, -6, 15, 10, 0, PANE);
      a.f(15, 7, 5, 15, 10, 5, 0);
      a.s(15, 7, 5, pane(0));
      a.f(-9, 8, -7, -9, 10, -3, PANE);
      for (int x = -8; x <= 4; x += 3) {
         a.f(x, 7, 7, x, 11, 7, wood);
      }
      a.f(-9, 11, 7, 5, 11, 7, wood);
      a.f(12, 1, -9, 12, 5, -9, IRON);
      a.f(14, 1, -9, 14, 5, -9, IRON);
      a.f(14, 1, 5, 14, 5, 5, IRON);
      a.f(-10, 12, -11, 16, 12, 7, b(44, 7));
      a.f(-6, 12, -7, 6, 12, 2, b(155));
      for (int x = -6; x <= 5; x += 3) {
         a.f(x, 13, -5, x + 1, 13, 0, b(151));
      }
      a.f(-18, 7, -11, -11, 7, 4, GRASS);
      a.walls(-19, 7, -12, -10, 7, 7, b(44, 7));
      a.bush(-15, 8, -7, OAKLEAF);
      a.bush(-13, 8, 1, BIRCHLEAF);
      // car port
      a.f(10, 0, -11, 16, 0, 5, b(43));
      a.f(11, 1, -4, 14, 1, 1, clay(14));
      a.f(11, 2, -3, 14, 2, -1, glass(15));
      a.f(11, 3, -3, 14, 3, -1, b(44, 7));
      for (int x : new int[]{11, 14}) {
         a.s(x, 1, -3, COAL);
         a.s(x, 1, 0, COAL);
      }
      // pool
      a.pool(-15, 9, 3, 14, 2, b(155));
      a.f(-15, -2, 9, 3, -2, 14, clay(3));
      a.f(-15, -1, 10, -13, -1, 13, b(155));
      for (int x = -13; x <= 1; x += 7) {
         a.s(x, -2, 12, GLOW);
      }
      for (int x : new int[]{6, 9, 12}) {
         a.s(x, 1, 13, st(QTZ, S));
         a.f(x, 1, 12, x, 1, 11, b(44, 7));
      }
      a.f(8, 1, 9, 8, 3, 9, FENCE);
      a.f(6, 4, 7, 10, 4, 11, carpet(0));
      a.f(7, 4, 8, 9, 4, 10, wool(0));
      a.f(6, 4, 7, 6, 4, 11, 0);
      a.f(10, 4, 7, 10, 4, 11, 0);
      a.f(6, 4, 7, 10, 4, 7, 0);
      a.f(6, 4, 11, 10, 4, 11, 0);
      a.flight(6, 2, -9, W, 5, 2, QTZ);
      a.f(1, 2, -10, 1, 5, -6, KEEP);
      a.f(-16, 2, -3, -16, 3, 0, BARS);
      a.f(-17, 2, -2, -17, 3, -1, GLOW);
      a.room(-15, -6, 3, 2, 2, "living", 8);
      a.room(-15, -10, 0, -7, 2, "kitchen", -1);
      a.f(3, 7, -9, 3, 10, 3, white);
      a.f(3, 7, -2, 3, 8, -1, 0);
      a.room(4, -9, 14, 3, 7, "bed", 9);
      a.room(-8, -5, 2, 5, 7, "study", 7);
      for (int x : new int[]{-12, -5, 1}) {
         a.s(x, 6, -4, GLOW);
      }
      a.s(-3, 11, 0, GLOW);
      a.s(9, 11, -3, GLOW);
      a.path(7, 4, 10, 26, 2.6, b(43, 8));
      a.palm(-20, 1, 12, 8, W);
      a.palm(17, 1, 13, 7, E);
      a.oak(-23, 1, -6, 6, OAKLOG, OAKLEAF);
      for (int x = -17; x <= 18; x++) {
         a.put(x, 1, -14, OAKLEAF);
         a.put(x, 2, -14, x % 5 == 0 ? 0 : OAKLEAF);
      }
      a.wild(-31, -26, 31, 26, 14, b(38, 3), b(38, 8));
   }

   static void cliffHouse(Arch a) {
      int rock = a.mix(STONE, 7, COBBLE, 2, b(1), 2), beton = a.mix(b(43, 8), 12, b(43), 0);
      for (int x = -22; x <= 22; x++) {
         for (int z = -22; z <= 20; z++) {
            double n = a.noise(x * 0.14, z * 0.14), m = a.noise(x * 0.4, z * 0.4);
            int h = (int)Math.round(z < 0 ? 14 - n * 3 : z < 6 ? 14 - n * 3 - Math.pow(z, 1.3) * 1.25 - m * 2 : Math.max(-1, 2 - z * 0.12 - n * 2));
            a.f(x, -1, z, x, Math.max(-1, h), z, rock);
            if (z < 1 || z > 6) {
               a.s(x, Math.max(0, h), z, GRASS);
            }
         }
      }
      a.f(-12, 14, -14, 12, 22, 2, 0);
      a.f(-12, 13, -14, 12, 13, 12, beton);
      a.f(-11, 13, -13, 11, 13, 10, SPRUCE.full);
      // lower box, cantilevered 11 blocks over the drop
      a.f(-12, 18, -14, 12, 18, 12, beton);
      a.f(-12, 14, -14, -12, 17, 8, beton);
      a.f(12, 14, -10, 12, 17, 8, beton);
      a.f(-12, 14, -14, 12, 17, -14, beton);
      a.f(-11, 14, 8, 11, 17, 8, PANE);
      for (int x = -8; x <= 8; x += 4) {
         a.f(x, 14, 8, x, 17, 8, NBRICK);
      }
      a.f(12, 14, -4, 12, 17, 6, PANE);
      a.f(-12, 15, 0, -12, 16, 6, PANE);
      a.f(-12, 14, 12, 12, 14, 12, pane(7));
      a.f(-12, 14, 9, -12, 14, 12, pane(7));
      a.f(12, 14, 9, 12, 14, 12, pane(7));
      a.s(0, 14, 8, b(71, 3));
      a.s(0, 15, 8, b(71, 8));
      a.s(1, 14, 8, b(71, 3));
      a.s(1, 15, 8, b(71, 9));
      a.f(0, 16, 8, 1, 16, 8, NBRICK);
      // upper box turned across
      a.f(-4, 18, -18, 18, 18, -4, beton);
      a.f(-4, 23, -18, 18, 23, -4, beton);
      a.walls(-4, 19, -18, 18, 22, -4, a.mix(DARK.full, 5, SPRUCE.full, 1));
      a.f(-3, 19, -17, 17, 22, -5, 0);
      a.f(18, 19, -16, 18, 22, -6, PANE);
      a.f(0, 20, -4, 14, 21, -4, PANE);
      a.f(-4, 20, -14, -4, 21, -8, PANE);
      a.f(13, 13, -17, 16, 17, -12, beton);
      a.f(14, 14, -16, 15, 17, -13, 0);
      for (int s : new int[]{-9, 9}) {
         a.line(s, 3, 3, s, 13, 9, NBRICK);
         a.line(s, 2, 3, s, 12, 9, NBRICK);
      }
      a.f(-12, 19, 1, -5, 19, 11, GRASS);
      a.walls(-12, 19, -13, 12, 19, 12, b(44));
      a.f(-3, 19, 0, 11, 19, 11, b(44));
      a.s(-9, 14, -14, b(71, 1));
      a.s(-9, 15, -14, b(71, 8));
      a.f(-10, 14, -17, -8, 16, -15, 0);
      a.f(-10, 13, -18, -8, 13, -15, SMOOTH);
      a.f(-11, 17, -16, -7, 17, -15, beton);
      a.flight(2, 14, -12, E, 5, 2, STN.body(SMOOTH));
      a.f(1, 14, -10, 1, 17, 2, beton);
      a.f(1, 14, -4, 1, 16, -2, 0);
      a.f(-11, 14, -6, -11, 16, -4, BARS);
      a.f(-12, 14, -6, -12, 16, -4, GLOW);
      a.chimney(-13, -6, 14, 25, SMOOTH, STN);
      a.room(-11, -12, 0, 6, 14, "living", 7);
      a.room(3, -8, 11, 6, 14, "kitchen", 8);
      a.room(-3, -17, 6, -5, 19, "study", 15);
      a.f(7, 19, -17, 7, 22, -5, wool(8));
      a.f(7, 19, -8, 7, 20, -7, 0);
      a.room(8, -17, 17, -5, 19, "bed", 9);
      for (int x : new int[]{-7, 6}) {
         a.s(x, 17, 0, GLOW);
         a.s(x, 22, -11, GLOW);
      }
      a.pond(4, 14, 8, 5, GRAVEL, false);
      a.spruce(-17, 14, -8, 11, false);
      a.spruce(-18, 13, -16, 9, false);
      a.spruce(14, 1, 15, 8, false);
      a.birch(-14, 1, 13, 7);
      a.wild(-23, -23, 23, 21, 36, b(38, 3), b(37));
   }

   static void glassOffice(Arch a) {
      int steel = b(43, 8);
      ArchTown.street(a, -20, -17, 20, 20, 0);
      // three shifted glass boxes around a core
      int[][] box = {{-15, -12, 11, 10, 1, 3}, {-9, -14, 15, 8, 17, 4}, {-13, -10, 9, 11, 37, 3}};
      for (int[] q : box) {
         int top = q[4] + q[5] * 5;
         a.f(q[0] + 1, q[4], q[1] + 1, q[2] - 1, top, q[3] - 1, 0);
         for (int y = q[4]; y < top; y++) {
            int m = (y - q[4]) % 5;
            for (int x = q[0]; x <= q[2]; x++) {
               int g = m == 4 ? b(155) : (x - q[0]) % 4 == 0 ? steel : m == 0 ? glass(9) : glass(3);
               a.s(x, y, q[1], g);
               a.s(x, y, q[3], g);
            }
            for (int z = q[1]; z <= q[3]; z++) {
               int g = m == 4 ? b(155) : (z - q[1]) % 4 == 0 ? steel : m == 0 ? glass(9) : glass(3);
               a.s(q[0], y, z, g);
               a.s(q[2], y, z, g);
            }
            if (m == 4) {
               a.f(q[0] + 1, y, q[1] + 1, q[2] - 1, y, q[3] - 1, b(155));
               for (int x = q[0] + 4; x < q[2]; x += 5) {
                  for (int z = q[1] + 4; z < q[3]; z += 5) {
                     a.s(x, y, z, GLOW);
                  }
               }
            }
         }
         a.f(q[0], q[4] - 1, q[1], q[2], q[4] - 1, q[3], b(155));
         a.walls(q[0], top, q[1], q[2], top, q[3], pane(0));
         a.f(q[0] + 1, top - 1, q[1] + 1, q[2] - 1, top - 1, q[3] - 1, GRASS);
         a.f(q[0] + 1, top - 2, q[1] + 1, q[2] - 1, top - 2, q[3] - 1, b(155));
      }
      a.f(-15, 0, -12, 11, 0, 10, b(155));
      a.f(-3, 1, -5, 3, 53, 1, a.mix(clay(9), 1, clay(9), 1));
      a.f(-2, 1, -4, 2, 53, 0, 0);
      a.f(-2, 52, -4, 2, 52, 0, b(155));
      a.f(-4, 54, -6, 4, 54, 2, b(155));
      a.f(0, 1, -4, 0, 51, 0, clay(9));
      a.f(-2, 1, -4, -2, 51, -4, b(65, 3));
      for (int y = 1; y < 50; y += 5) {
         a.f(-1, y, 1, -1, y + 1, 1, 0);
         if (y > 1) {
            a.f(-2, y - 1, -3, -1, y - 1, 0, b(155));
         }
         int[] q = box[y < 16 ? 0 : y < 36 ? 1 : 2];
         a.room(q[0] + 1, 3, q[2] - 1, q[3] - 1, y, y == 1 ? "shop" : y % 2 == 0 ? "study" : "lab", y / 5 % 15);
         a.room(q[0] + 1, q[1] + 1, q[2] - 1, -7, y, y % 2 == 1 ? "study" : "living", 3);
      }
      a.f(12, 1, 9, 12, 15, 9, steel);
      a.f(15, 1, -14, 15, 15, -14, steel);
      a.f(15, 1, 8, 15, 15, 8, steel);
      a.f(-4, 1, 10, 2, 4, 10, 0);
      a.f(-6, 5, 11, 4, 5, 15, b(155));
      a.f(-6, 5, 11, 4, 5, 11, KEEP);
      a.f(-6, 1, 15, -6, 4, 15, steel);
      a.f(4, 1, 15, 4, 4, 15, steel);
      a.birch(13, 17, 11, 4);
      for (int x : new int[]{-12, 6}) {
         a.oak(x, 17, -9, 4, OAKLOG, OAKLEAF);
      }
      a.bush(11, 37, -11, OAKLEAF);
      a.bush(12, 37, 4, OAKLEAF);
      a.f(-18, 0, 13, -10, 0, 18, GRASS);
      a.f(-17, 1, 12, -10, 1, 12, su(QTZ, S));
      a.birch(-14, 1, 15, 6);
      a.pool(8, 14, 16, 17, 1, b(155));
      a.wild(-20, -20, 20, 20, 20, b(38, 3));
      a.f(0, 55, -2, 0, 62, -2, BARS);
      a.s(0, 63, -2, REDSTONE);
   }

   static void motel(Arch a) {
      int teal = clay(9), cream = b(24, 2);
      a.f(-28, 0, -18, 26, 0, 20, a.mix(COBBLE, 1, STONE, 4, b(43), 3));
      a.f(-28, 0, -18, 26, 0, -15, a.patch(SAND, GRASS, 30));
      // L of rooms, two storeys with a gallery
      for (int k = 0; k < 2; k++) {
         int y = 1 + k * 5;
         ArchHomes.box(a, -26, -14, 10, -7, y, 4, k == 0 ? cream : wool(0));
         ArchHomes.box(a, -26, -7, -19, 14, y, 4, k == 0 ? cream : wool(0));
         a.f(-26, y + 4, -14, 12, y + 4, -4, b(43, 8));
         a.f(-26, y + 4, -7, -16, y + 4, 14, b(43, 8));
         a.f(-25, y - 1, -13, 9, y - 1, -8, SPRUCE.full);
         a.f(-25, y - 1, -7, -20, y - 1, 13, SPRUCE.full);
         for (int x = -14; x <= 8; x += 6) {
            a.f(x - 3, y, -13, x - 3, y + 3, -8, wool(8));
            motelRoom(a, x, y, -7, S, k == 0 ? 14 : 9);
            a.room(x - 2, -13, x + 2, -8, y, "bed", 1 + (x + 14) / 3);
            a.s(x, y + 4, -10, GLOW);
         }
         for (int z = -3; z <= 13; z += 6) {
            a.f(-25, y, z - 3, -20, y + 3, z - 3, wool(8));
            motelRoom(a, -19, y, z, E, k == 0 ? 14 : 9);
            a.room(-25, z - 2, -20, z + 2, y, "bed", 3 + z);
            a.s(-22, y + 4, z, GLOW);
         }
         if (k == 1) {
            a.f(-16, y, -4, 12, y, -4, pane(9));
            a.f(-16, y, -4, -16, y, 14, pane(9));
         }
      }
      a.f(-27, 10, -15, 13, 10, -3, teal);
      a.f(-27, 10, -7, -15, 10, 15, teal);
      a.f(-26, 11, -14, 12, 11, -4, STN.slab);
      a.f(-26, 11, -7, -16, 11, 14, STN.slab);
      for (int x = -16; x <= 12; x += 7) {
         a.f(x, 1, -4, x, 4, -4, NFENCE);
         a.f(x, 7, -4, x, 9, -4, NFENCE);
      }
      for (int z = 2; z <= 14; z += 6) {
         a.f(-16, 1, z, -16, 4, z, NFENCE);
         a.f(-16, 7, z, -16, 9, z, NFENCE);
      }
      a.flight(6, 1, -5, E, 5, 2, STN.body(SMOOTH));
      a.f(11, 6, -4, 12, 6, -4, pane(9));
      for (int y : new int[]{2, 7}) {
         for (int x = -23; x <= 7; x += 6) {
            a.window(x, y, -14, N, 2, 2, PANE, null, b(44));
         }
         for (int z = -10; z <= 12; z += 6) {
            a.window(-26, y, z, W, 2, 2, PANE, null, b(44));
         }
      }
      // fuel station with a folded canopy
      ArchHomes.box(a, 15, -13, 24, -5, 1, 5, wool(0));
      a.f(15, 5, -13, 24, 5, -5, clay(14));
      a.f(14, 6, -14, 25, 6, -4, STN.slab);
      a.f(16, 0, -12, 23, 0, -6, a.mix(b(155), 1, clay(14), 1));
      a.f(16, 1, -5, 23, 3, -5, GLASS);
      a.s(19, 1, -5, b(71, 3));
      a.s(19, 2, -5, b(71, 8));
      a.room(16, -12, 23, -6, 1, "shop", 14);
      a.s(19, 5, -9, GLOW);
      for (int x = 11; x <= 25; x++) {
         int y = 6 + Math.abs(x - 18) / 3;
         a.f(x, y, 1, x, y, 11, wool(x % 14 == 11 ? 14 : 0));
         a.s(x, y, 1, clay(14));
         a.s(x, y, 11, clay(14));
      }
      for (int x : new int[]{15, 21}) {
         a.f(x, 1, 6, x, 7, 6, IRON);
         a.f(x - 1, 0, 3, x + 1, 0, 9, b(43));
         a.f(x, 1, 4, x, 2, 4, clay(14));
         a.f(x, 1, 8, x, 2, 8, clay(14));
         a.s(x, 3, 4, b(44, 7));
         a.s(x, 3, 8, b(44, 7));
      }
      // sign
      a.f(2, 1, 17, 2, 14, 17, IRON);
      a.f(6, 1, 17, 6, 11, 17, IRON);
      a.f(0, 9, 17, 9, 12, 17, teal);
      a.f(0, 13, 17, 9, 13, 17, GLOW);
      a.f(0, 8, 17, 9, 8, 17, GLOW);
      a.f(-1, 10, 17, 10, 11, 17, wool(14));
      a.f(2, 14, 17, 2, 16, 17, wool(4));
      a.f(1, 15, 17, 3, 15, 17, wool(4));
      for (int k = 0; k < 3; k++) {
         int x = -10 + k * 6;
         car(a, x, 3, a.any(14, 11, 4, 0, 13));
         a.f(x - 3, 0, 0, x - 3, 0, 6, b(155));
      }
      a.pool(-12, 10, -5, 15, 1, wool(3));
      a.palm(-14, 1, 18, 7, W);
      a.palm(-2, 1, 13, 6, E);
      a.f(-14, 0, 18, -14, 0, 18, GRASS);
      for (int[] c : new int[][]{{24, 1, 18}, {-24, 1, -17}, {10, 1, -17}}) {
         a.s(c[0], 0, c[2], SAND);
         a.f(c[0], 1, c[2], c[0], 3, c[2], b(81));
      }
   }

   private static void motelRoom(Arch a, int x, int y, int z, int dir, int color) {
      a.at(x, y, z, dir, () -> {
         a.s(-1, 0, 0, b(64, 3));
         a.s(-1, 1, 0, b(64, 8));
         a.f(1, 1, 0, 2, 2, 0, PANE);
         a.f(1, 0, 0, 2, 0, 0, clay(color));
         a.s(0, 1, 1, b(50, 3));
      });
   }

   static void car(Arch a, int x, int z, int color) {
      a.f(x - 1, 1, z - 2, x + 1, 1, z + 2, clay(color));
      a.f(x - 1, 2, z - 1, x + 1, 2, z + 1, glass(15));
      a.f(x - 1, 3, z - 1, x + 1, 3, z + 1, b(44));
      a.f(x - 1, 2, z - 2, x + 1, 2, z - 2, carpet(color));
      a.f(x - 1, 2, z + 2, x + 1, 2, z + 2, carpet(color));
      for (int s : new int[]{-1, 1}) {
         a.s(x + s, 1, z - 1, COAL);
         a.s(x + s, 1, z + 1, COAL);
      }
   }

   /** Tower whose storeys turn a little each. */
   static void twistTower(Arch a) {
      ArchTown.street(a, -17, -17, 17, 17, 0);
      a.disc(0, 0, 14, 1, 1, SMOOTH);
      for (int y = 2; y <= 74; y++) {
         int m = (y - 2) % 4;
         double t = (y - 2) / 4 * 0.06, half = 9.2 - y * 0.028, c = Math.cos(t), s = Math.sin(t);
         for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
               double p = Math.abs(x * c + z * s), q = Math.abs(z * c - x * s), d = Math.max(Math.max(p, q), (p + q) * 0.76);
               double rim = half + (m == 3 ? 1.1 : 0);
               if (d > rim) {
                  continue;
               }
               if (m == 3) {
                  a.s(x, y, z, d > half - 0.6 ? b(155) : (x % 5 == 0 && z % 5 == 0) ? GLOW : b(43, 8));
               } else if (d > half - 1.1) {
                  double e = Math.max(p, q) == d ? Math.min(p, q) : 9;
                  a.s(x, y, z, e > half * 0.56 && e < half * 0.7 || y < 6 && e < 0.6 ? b(155) : m == 0 ? glass(11) : glass(3));
               }
            }
         }
      }
      a.f(-2, 2, -2, 2, 74, 2, clay(9));
      a.f(-1, 2, -1, 1, 74, 1, 0);
      a.f(0, 2, -1, 0, 74, -1, b(65, 3));
      for (int y = 2; y < 74; y += 4) {
         a.f(0, y, 2, 0, y + 1, 2, 0);
         a.f(-1, y - 1, 0, 1, y - 1, 1, b(43, 8));
         a.room(-7, -7, 7, 7, y, y % 3 == 0 ? "living" : y % 3 == 1 ? "study" : "bed", y % 15);
      }
      a.f(-2, 2, 7, 2, 4, 11, 0);
      a.f(-3, 5, 8, 3, 5, 13, b(155));
      a.f(-3, 2, 13, -3, 4, 13, IRON);
      a.f(3, 2, 13, 3, 4, 13, IRON);
      a.f(-3, 1, 14, 3, 1, 14, st(QTZ, N));
      a.f(0, 75, 0, 0, 86, 0, IRON);
      a.f(0, 87, 0, 0, 92, 0, BARS);
      a.s(0, 93, 0, REDSTONE);
      for (int[] c : new int[][]{{-13, 13}, {13, 13}, {-13, -13}, {13, -13}}) {
         a.disc(c[0], c[1], 2.4, 0, 0, GRASS);
         a.birch(c[0], 1, c[1], 5);
      }
   }

   static void glasshouse(Arch a) {
      int frame = b(155);
      a.plot(0, 0, 27, 21, GRASS);
      a.f(-20, 0, -7, 20, 0, 7, a.mix(b(43), 3, SBRICK, 1));
      a.disc(0, 0, 11, 0, 0, a.mix(b(43), 3, SBRICK, 1));
      for (int s : new int[]{-1, 1}) {
         for (int i = 9; i <= 20; i++) {
            int x = s * i;
            boolean rib = i % 4 == 0;
            for (int z = -7; z <= 7; z++) {
               int h = 5 + (int)Math.round(4.6 * Math.sqrt(1 - Math.pow(Math.abs(z) / 7.6, 2.2)));
               int h2 = Math.abs(z) == 7 ? 1 : 5 + (int)Math.round(4.6 * Math.sqrt(1 - Math.pow((Math.abs(z) + 1) / 7.6, 2.2)));
               for (int y = i == 20 ? 1 : Math.min(h, h2 + 1); y <= h; y++) {
                  a.s(x, y, z, y == 1 ? BRICK : rib && i != 20 || i == 20 && z % 3 == 0 || y == 5 ? frame : GLASS);
               }
            }
         }
         a.f(s * 20, 1, -1, s * 20, 3, 1, 0);
         a.s(s * 20, 2, -2, frame);
         a.s(s * 20, 2, 2, frame);
      }
      a.tube(0, 0, 10.4, 9.2, 1, 9, GLASS);
      a.tube(0, 0, 10.4, 9.2, 1, 1, BRICK);
      a.disc(0, 0, 9.2, 1, 12, 0);
      for (int k = 0; k < 16; k++) {
         double t = k * Math.PI / 8;
         a.f((int)Math.round(Math.cos(t) * 9.8), 1, (int)Math.round(Math.sin(t) * 9.8), (int)Math.round(Math.cos(t) * 9.8), 9, (int)Math.round(Math.sin(t) * 9.8), frame);
      }
      a.tube(0, 0, 11, 8.6, 10, 10, frame);
      a.ball(0, 10, 0, 10, 8.4, 10, 1.3, 11, GLASS);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         for (double q = 0; q < 1.5; q += 0.05) {
            a.s((int)Math.round(Math.cos(t) * 9.6 * Math.cos(q)), 10 + (int)Math.round(8 * Math.sin(q)), (int)Math.round(Math.sin(t) * 9.6 * Math.cos(q)), frame);
         }
      }
      a.tube(0, 0, 2.6, 1.6, 18, 20, GLASS);
      a.disc(0, 0, 3, 21, 21, frame);
      a.spire(0, 0, 22, new double[]{2, 1.2, 0.4}, QTZ);
      for (int d : new int[]{S, N}) {
         a.at(0, 0, 0, d, () -> {
            a.f(-3, 1, 9, 3, 6, 12, frame);
            a.f(-2, 1, 8, 2, 5, 12, 0);
            a.f(-3, 2, 10, -3, 5, 11, GLASS);
            a.f(3, 2, 10, 3, 5, 11, GLASS);
            a.gableZ(-3, 9, 3, 12, 7, 0, 0, "1", QTZ, null, GLASS);
            a.f(-3, 6, 9, 3, 6, 11, 0);
            a.f(-2, 6, 12, 2, 6, 12, frame);
         });
      }
      for (int x = -8; x <= 8; x += 16) {
         a.f(x > 0 ? 8 : -10, 1, -3, x > 0 ? 10 : -8, 4, 3, 0);
      }
      // planting
      a.disc(0, 0, 4.6, 0, 0, GRASS);
      a.tube(0, 0, 5.4, 4.6, 1, 1, b(44, 7));
      a.palm(0, 1, 0, 8, E);
      a.wild(-5, -5, 5, 5, 80, b(38, 1), b(38, 2), b(38, 4));
      for (int s : new int[]{-1, 1}) {
         for (int z : new int[]{-1, 1}) {
            a.f(s * 11, 0, z * 3, s * 18, 0, z * 5, GRASS);
            a.walls(Math.min(s * 11, s * 18), 1, Math.min(z * 2, z * 2), Math.max(s * 11, s * 18), 1, z * 2, b(44, 7));
            a.f(s * 12, 1, z * 4, s * 17, 1, z * 4, a.mix(b(38, 0), 1, b(38, 4), 1, b(38, 5), 1, b(38, 7), 1, b(31, 2), 2));
            a.f(s * 12, 1, z * 5, s * 12, 3, z * 5, JUNGLELOG);
            a.blob(s * 12, 4, z * 5, 1.9, 1.3, 1.6, JUNGLELEAF);
            a.blob(s * 16, 1, z * 5, 1.4, 1.4, 1, ACACIALEAF);
         }
         a.f(s * 15, 1, 0, s * 15, 1, 0, WALL);
         a.s(s * 15, 2, 0, GLOW);
      }
      a.path(0, 13, 0, 23, 3, a.mix(GRAVEL, 3, SAND, 1));
      a.path(-21, 0, -28, 2, 3, a.mix(GRAVEL, 3, SAND, 1));
      a.path(21, 0, 28, 1, 3, a.mix(GRAVEL, 3, SAND, 1));
      for (int s : new int[]{-1, 1}) {
         a.f(s * 5, 1, 13, s * 5, 1, 18, OAKLEAF);
         a.lantern(s * 4, 1, 19, NFENCE, 2);
         a.oak(s * 20, 1, 14, 6, OAKLOG, OAKLEAF);
      }
      a.wild(-29, -23, 29, 23, 30, b(38, 4), b(38, 6), b(37));
   }

   static void plaza(Arch a) {
      int pave = a.mix(b(24, 2), 6, SANDSTONE, 2, b(43), 1);
      a.disc(0, 0, 24, 0, 0, pave);
      a.tube(0, 0, 24, 23, 0, 0, SBRICK);
      a.tube(0, 0, 15.2, 14.2, 0, 0, BRICK);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         a.line(Math.cos(t) * 9, 0, Math.sin(t) * 9, Math.cos(t) * 23, 0, Math.sin(t) * 23, BRICK);
      }
      // fountain in three tiers
      a.disc(0, 0, 8, 1, 1, b(155));
      a.tube(0, 0, 8.4, 7.2, 1, 2, b(155));
      a.disc(0, 0, 7.2, 1, 1, WATER);
      a.disc(0, 0, 7.2, 0, 0, clay(9));
      a.disc(0, 0, 2.4, 1, 3, b(155, 1));
      a.tube(0, 0, 4.4, 0, 4, 4, b(155));
      a.tube(0, 0, 4.4, 3.4, 5, 5, b(44, 7));
      a.disc(0, 0, 3.4, 5, 5, WATER);
      a.f(0, 5, 0, 0, 9, 0, b(155, 2));
      a.disc(0, 0, 2.2, 9, 9, b(155));
      a.tube(0, 0, 2.2, 1.2, 10, 10, b(44, 7));
      a.f(0, 10, 0, 0, 11, 0, b(155, 2));
      a.s(0, 12, 0, GOLD);
      a.s(0, 13, 0, WALL);
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4;
         int x = (int)Math.round(Math.cos(t) * 6), z = (int)Math.round(Math.sin(t) * 6);
         a.s(x, 1, z, b(155));
         a.s(x, 2, z, k % 2 == 0 ? GLOW : b(155, 1));
         a.s(x, 3, z, b(44, 7));
      }
      // flower beds, benches, trees
      for (int k = 0; k < 4; k++) {
         int kk = k;
         a.at(0, 0, 0, k, () -> {
            for (int x = -22; x <= 22; x++) {
               for (int z = -22; z <= 22; z++) {
                  double d = Math.hypot(x, z), t = Math.atan2(z, x);
                  if (d > 16.6 && d < 21.4 && Math.abs(t - Math.PI / 4) < 0.52) {
                     boolean rim = d < 17.6 || d > 20.4 || Math.abs(t - Math.PI / 4) > 0.46;
                     a.s(x, 1, z, rim ? b(44, 7) : GRASS);
                     if (!rim) {
                        a.s(x, 2, z, d > 18.8 ? b(38, 4 + (kk + x) % 4) : a.mix(b(37), 1, b(38, 0), 1, b(31, 1), 1));
                     }
                  }
               }
            }
            a.f(13, 1, 13, 13, 1, 13, DIRT);
            a.oak(13, 2, 13, 5, OAKLOG, kk % 2 == 0 ? OAKLEAF : BIRCHLEAF);
            for (int x = -2; x <= 2; x++) {
               a.s(x == 0 ? 2 : x, 1, 20, KEEP);
            }
            a.f(4, 1, 17, 6, 1, 17, st(SPRUCE, S));
            a.f(-6, 1, 17, -4, 1, 17, st(SPRUCE, S));
            a.lantern(3, 1, 22, NFENCE, 3);
            a.lantern(-3, 1, 22, NFENCE, 3);
         });
      }
      // coffee kiosk
      a.disc(-11, 11, 2.6, 0, 0, SPRUCE.full);
   }

   static void ferrisWheel(Arch a) {
      a.f(-20, 0, -9, 20, 0, 9, a.mix(b(43), 4, SBRICK, 1, STONE, 1));
      int white = b(155), rim = clay(11);
      for (int z : new int[]{-2, 2}) {
         a.wheel(0, 22, z, 18.4, 17.3, rim);
         a.wheel(0, 22, z, 12.4, 11.6, white);
         for (int k = 0; k < 12; k++) {
            double t = k * Math.PI / 6;
            a.line(0, 22, z, Math.cos(t) * 17.4, 22 + Math.sin(t) * 17.4, z, k % 2 == 0 ? white : BARS);
            if (k % 2 == 1) {
               a.line(0, 22, z, Math.cos(t) * 17.4, 22 + Math.sin(t) * 17.4, z, white);
            }
         }
         a.wheel(0, 22, z, 2.4, -1, IRON);
         int s = z > 0 ? 4 : -4;
         a.line(0, 22, s, -11, 1, z > 0 ? 7 : -7, white);
         a.line(0, 22, s, 11, 1, z > 0 ? 7 : -7, white);
         a.line(1, 22, s, 12, 1, z > 0 ? 7 : -7, white);
         a.line(-1, 22, s, -12, 1, z > 0 ? 7 : -7, white);
         a.f(-7, 9, z > 0 ? 6 : -6, 7, 9, z > 0 ? 6 : -6, white);
         a.f(-13, 0, z > 0 ? 6 : -8, -10, 1, z > 0 ? 8 : -6, SBRICK);
         a.f(10, 0, z > 0 ? 6 : -8, 13, 1, z > 0 ? 8 : -6, SBRICK);
      }
      a.f(0, 22, -5, 0, 22, 5, IRON);
      int[] c = {14, 1, 4, 5, 13, 3, 11, 10, 2, 6, 9, 0};
      for (int k = 0; k < 12; k++) {
         double t = k * Math.PI / 6;
         int x = (int)Math.round(Math.cos(t) * 18), y = 22 + (int)Math.round(Math.sin(t) * 18), col = c[k];
         a.f(x, y, -2, x, y, 2, IRON);
         a.f(x - 1, y - 1, -1, x + 1, y - 1, 1, wool(col));
         a.f(x - 1, y - 4, -1, x + 1, y - 2, 1, 0);
         a.f(x - 1, y - 4, -1, x + 1, y - 4, 1, wool(col));
         for (int i : new int[]{-1, 1}) {
            for (int j : new int[]{-1, 1}) {
               a.f(x + i, y - 3, j, x + i, y - 2, j, pane(col));
            }
            a.s(x + i, y - 3, 0, pane(col));
         }
         a.s(x, y, -3, GLOW);
         a.s(x, y, 3, GLOW);
      }
      a.f(-6, 1, 3, 6, 1, 8, KEEP);
      a.f(-4, 0, -1, 4, 0, 1, SPRUCE.full);
      a.f(-5, 1, 3, -5, 1, 8, FENCE);
      a.f(5, 1, 3, 5, 1, 8, FENCE);
      // ticket booth
      ArchHomes.box(a, 14, 2, 18, 6, 1, 3, wool(14));
      a.f(15, 2, 6, 17, 2, 6, 0);
      a.f(15, 1, 6, 17, 1, 6, wool(0));
      a.hip(14, 2, 18, 6, 4, 1, "1", QTZ.body(wool(14)), 0);
      a.s(16, 1, 2, b(64, 1));
      a.s(16, 2, 2, b(64, 8));
      for (int x = -18; x <= 18; x += 12) {
         a.lantern(x, 1, 8, NFENCE, 3);
      }
      a.f(-19, 0, -7, -15, 0, -3, GRASS);
      a.oak(-17, 1, -5, 5, OAKLOG, OAKLEAF);
   }

   static void bandstand(Arch a) {
      a.plot(0, 0, 24, 21, GRASS);
      a.pond(0, 2, 17, 13, a.mix(GRAVEL, 1, SAND, 1, GRASS, 1), true);
      a.disc(0, 2, 7, -2, 0, ArchHomes.rubble(a));
      a.disc(0, 2, 6.6, 1, 1, SPRUCE.full);
      a.tube(0, 2, 7.2, 6.2, 1, 1, b(155));
      for (int k = 0; k < 8; k++) {
         double t = k * Math.PI / 4 + Math.PI / 8;
         int x = (int)Math.round(Math.cos(t) * 6), z = 2 + (int)Math.round(Math.sin(t) * 6);
         a.f(x, 2, z, x, 6, z, b(155, 2));
         double u = t + Math.PI / 4;
         int x2 = (int)Math.round(Math.cos(u) * 6), z2 = 2 + (int)Math.round(Math.sin(u) * 6);
         a.over = false;
         a.line(x, 6, z, x2, 6, z2, FENCE);
         if (k != 1 && k != 5) {
            a.line(x, 2, z, x2, 2, z2, FENCE);
         }
         a.over = true;
      }
      a.tube(0, 2, 7.6, 5, 7, 7, b(155));
      a.spire(0, 2, 8, new double[]{8, 7.2, 6.3, 5.2, 4, 3}, SBR.body(clay(9)));
      a.tube(0, 2, 2.4, 1.3, 14, 15, b(155));
      a.spire(0, 2, 16, new double[]{3.2, 2.2, 1.2, 0.4}, SBR.body(clay(9)));
      a.f(0, 20, 2, 0, 21, 2, GOLD);
      a.s(0, 7, 2, GLOW);
      a.chain(0, 8, 2, FENCE);
      a.f(-2, 2, -2, 2, 2, -2, KEEP);
      a.s(-2, 2, 1, st(SPRUCE, W));
      a.s(2, 2, 1, st(SPRUCE, E));
      // humped bridge from the bank
      for (int z = 8; z <= 21; z++) {
         int y = (int)Math.round(1 + 2.4 * Math.sin((z - 8) / 13.0 * Math.PI));
         a.f(-1, y, z, 1, y, z, SPRUCE.full);
         a.s(-2, y, z, axis(OAKLOG, false));
         a.s(2, y, z, axis(OAKLOG, false));
         a.s(-2, y + 1, z, FENCE);
         a.s(2, y + 1, z, FENCE);
      }
      a.f(-1, 1, 7, 1, 1, 8, SPRUCE.full);
      a.f(-1, 2, 7, 1, 3, 8, 0);
      a.f(-1, 2, 5, 1, 2, 9, 0);
      a.willow(-19, 1, -8, 6);
      a.oak(18, 1, -11, 7, OAKLOG, OAKLEAF);
      a.birch(20, 1, 9, 7);
      a.birch(17, 1, 13, 6);
      a.sakura(-19, 1, 10, 5);
      a.lantern(4, 1, 20, NFENCE, 2);
      a.f(7, 1, 18, 9, 1, 18, st(SPRUCE, S));
      a.path(-10, 20, 10, 19, 2.4, a.mix(GRAVEL, 2, COBBLE, 1));
      a.wild(-26, -23, 26, 23, 48, b(38, 1), b(38, 8), b(38, 5), b(37));
   }
}
