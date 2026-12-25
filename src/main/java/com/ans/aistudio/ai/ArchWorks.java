package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;
import java.util.function.Consumer;

/** Ten large empty factory buildings for the «Заводи» catalogue; machines are placed by the player. */
final class ArchWorks extends Arch {
   private ArchWorks(long seed) {
      super(seed);
   }

   private static final Consumer<Arch>[] ALL = all(ArchWorks::mill, ArchWorks::steel, ArchWorks::vault, ArchWorks::power, ArchWorks::elevator,
      ArchWorks::brewery, ArchWorks::docks, ArchWorks::refinery, ArchWorks::mine, ArchWorks::assembly);

   @SafeVarargs
   private static Consumer<Arch>[] all(Consumer<Arch>... bodies) {
      return bodies;
   }

   static final int COUNT = 10;

   static StudioDocument build(int index, String name) {
      Arch a = new Arch(index + 100);
      ALL[index].accept(a);
      return a.finish(name);
   }

   private static void ground(Arch a, int x, int z) {
      a.f(-x, 0, -z, x, 0, z, a.mix(STONE, 6, COBBLE, 1, GRAVEL, 1, b(98), 2));
   }

   /** Round brick chimney with light bands and a dark crown. */
   private static void chimney(Arch a, int x, int z, int h) {
      a.tube(x, z, 3, 1.5, 1, 4, SBRICK);
      a.tube(x, z, 2.4, 1.2, 5, h, a.patch(BRICK, clay(14), 20));
      for (int y = 10; y < h; y += 8) a.tube(x, z, 2.4, 1.2, y, y, SMOOTHSAND);
      a.tube(x, z, 3, 1.2, h + 1, h + 1, NBRICK);
   }

   /** Hollow box with pilasters and tall windows; the floor is smooth, the inside stays empty. */
   private static void hall(Arch a, int x0, int z0, int x1, int z1, int h, int wall, int pier, int glass) {
      a.f(x0, 0, z0, x1, 0, z1, SMOOTH);
      a.walls(x0, 1, z0, x1, 1, z1, SBRICK);
      a.walls(x0, 2, z0, x1, h, z1, wall);
      for (int x = x0; x <= x1; x += 5) {
         a.f(x, 1, z0 - 1, x, h, z0 - 1, pier);
         a.f(x, 1, z1 + 1, x, h, z1 + 1, pier);
         if (x + 4 <= x1) {
            a.f(x + 2, 3, z0, x + 3, h - 2, z0, glass);
            a.f(x + 2, 3, z1, x + 3, h - 2, z1, glass);
         }
      }
      for (int z = z0 + 4; z + 3 <= z1; z += 5) {
         a.f(x0, 3, z, x0, h - 2, z + 1, glass);
         a.f(x1, 3, z, x1, h - 2, z + 1, glass);
      }
   }

   /** Cart door in a wall that runs along z. */
   private static void gate(Arch a, int x, int z, int half, int h) {
      a.f(x, 1, z - half, x, h, z + half, 0);
      a.f(x, h + 1, z - half - 1, x, h + 1, z + half + 1, IRON);
      a.f(x, 1, z - half - 1, x, h, z - half - 1, COAL);
      a.f(x, 1, z + half + 1, x, h, z + half + 1, COAL);
   }

   /** Saw teeth: glass faces one way, the slate slope falls the other. */
   private static void sawtooth(Arch a, int x0, int z0, int x1, int z1, int y, int tooth, int gable) {
      for (int x = x0; x + tooth - 1 <= x1; x += tooth) {
         a.f(x, y, z0, x, y + tooth / 2, z1, PANE);
         a.f(x, y + tooth / 2 + 1, z0, x, y + tooth / 2 + 1, z1, IRON);
         for (int i = 1; i < tooth; i++) {
            int top = y + (tooth - i) / 2;
            a.f(x + i, top, z0, x + i, top, z1, b(159, 9));
            a.f(x + i, y, z0, x + i, top - 1, z0, gable);
            a.f(x + i, y, z1, x + i, top - 1, z1, gable);
         }
      }
   }

   private static void mill(Arch a) {
      ground(a, 36, 24);
      hall(a, -30, -16, 19, 12, 13, a.patch(BRICK, clay(14), 15), BRICK, PANE);
      a.f(-29, 7, -15, -18, 7, 11, SPRUCE.full);
      sawtooth(a, -30, -16, 19, 12, 14, 10, BRICK);
      gate(a, -30, -2, 3, 6);
      a.walls(22, 1, -12, 32, 20, -2, BRICK);
      a.f(22, 0, -12, 32, 0, -2, SMOOTH);
      for (int y = 4; y <= 16; y += 6) for (int x = 25; x <= 29; x += 4) a.f(x, y, -2, x, y + 3, -2, PANE);
      a.hip(21, -13, 33, -1, 21, 1, "1", NET, 0);
      a.f(27, 1, -2, 27, 3, -2, 0);
      chimney(a, 27, 10, 38);
   }

   private static void steel(Arch a) {
      ground(a, 44, 30);
      int dark = a.patch(b(159, 15), COAL, 25);
      hall(a, -38, -14, 14, 14, 18, dark, IRON, b(160, 1));
      a.gable(-38, -14, 14, 14, 19, 1, 1, "h", NET, NET, dark);
      a.f(-30, 24, -5, 8, 27, 5, 0);
      a.walls(-30, 25, -5, 8, 28, 5, BARS);
      a.gable(-31, -6, 9, 6, 29, 1, 0, "h", SBR, SBR, dark);
      gate(a, -38, 0, 5, 10);
      gate(a, 14, 0, 4, 8);
      a.tube(28, 0, 8, 6, 1, 6, NBRICK);
      a.tube(28, 0, 7, 5.5, 7, 26, a.patch(IRON, b(159, 12), 30));
      for (int y = 8; y <= 26; y += 6) a.tube(28, 0, 9, 7, y, y, BARS);
      a.tube(28, 0, 5, 3.5, 27, 34, COAL);
      a.line(14, 16, 0, 23, 24, 0, IRON);
      a.f(27, 1, -8, 29, 4, -5, 0);
      for (int i = 0; i < 3; i++) chimney(a, -28 + i * 16, -23, 40 + i % 2 * 6);
      for (int y = 8; y <= 10; y += 2) a.f(-38, y, 18, 28, y, 18, y == 8 ? IRON : BRICK);
      for (int x = -36; x <= 24; x += 10) a.f(x, 1, 18, x, 7, 18, BARS);
      a.f(28, 8, 8, 28, 8, 18, IRON);
   }

   private static void vault(Arch a) {
      ground(a, 26, 40);
      a.f(-18, 0, -32, 18, 0, 32, b(43));
      a.walls(-19, 1, -33, 19, 6, 33, BRICK);
      for (int z = -32; z <= 32; z++) {
         boolean rib = Math.floorMod(z, 6) == 2;
         for (int x = -19; x <= 19; x++) {
            int y = 7 + (int)Math.round(Math.sqrt(1.0 - x * x / 400.0) * 17);
            int next = 7 + (int)Math.round(Math.sqrt(1.0 - (Math.abs(x) + 1) * (Math.abs(x) + 1) / 400.0) * 17);
            a.f(x, Math.min(y, next + 1), z, x, y, z, rib ? IRON : Math.abs(x) < 6 ? GLASS : b(95, 9));
            if (z == -32 || z == 32) {
               a.f(x, 7, z, x, y - 1, z, Math.abs(x) % 5 == 0 ? BRICK : PANE);
            }
         }
      }
      for (int z = -30; z <= 30; z += 6) {
         a.f(-20, 1, z, -20, 11, z, SBRICK);
         a.f(20, 1, z, 20, 11, z, SBRICK);
         a.f(-19, 2, z + 2, -19, 5, z + 4, PANE);
         a.f(19, 2, z + 2, 19, 5, z + 4, PANE);
      }
      for (int z : new int[]{-33, 33}) {
         a.f(-7, 1, z, 7, 9, z, 0);
         a.f(-8, 10, z, 8, 10, z, SMOOTHSAND);
         a.wheel(0, 17, z, 5, -1, b(95, 4));
         a.wheel(0, 17, z, 6, 5, SMOOTHSAND);
         for (int x : new int[]{-21, 18}) {
            a.walls(x, 1, z - 2, x + 3, 22, z + 1, BRICK);
            a.hip(x - 1, z - 3, x + 4, z + 2, 23, 1, "1", NET, 0);
         }
      }
   }

   private static void power(Arch a) {
      ground(a, 44, 36);
      for (int x : new int[]{-24, 4}) {
         for (int y = 1; y <= 42; y++) {
            double d = (y - 30) / 18.0, rad = 8.5 * Math.sqrt(1 + d * d);
            a.tube(x, -16, rad, rad - 1.4, y, y, y < 4 && Math.floorMod(y + x, 2) == 0 ? BARS : y > 39 ? b(159, 14) : y % 9 == 0 ? b(159, 8) : WHITE);
         }
         for (int i = -10; i <= 10; i += 4) a.f(x + i, 1, -16 - 14, x + i, 3, -16 + 14, 0);
      }
      hall(a, -34, 10, 24, 28, 14, b(159, 0), IRON, b(95, 3));
      a.parapet(-34, 10, 24, 28, 15, b(159, 8), b(159, 0), STN);
      for (int x = -26; x <= 18; x += 11) a.walls(x, 17, 15, x + 5, 19, 23, b(159, 8));
      gate(a, -34, 19, 3, 7);
      gate(a, 24, 19, 3, 7);
      chimney(a, 32, 4, 52);
      for (int x : new int[]{-24, 4}) {
         a.f(x, 4, -5, x, 4, 9, IRON);
         a.f(x, 1, 0, x, 3, 0, BARS);
      }
   }

   private static void elevator(Arch a) {
      ground(a, 34, 22);
      int concrete = a.patch(b(159, 0), b(159, 8), 18);
      for (int x = -18; x <= 24; x += 14) {
         a.tube(x, -6, 7, 5.6, 1, 32, concrete);
         for (int y = 8; y <= 32; y += 8) a.tube(x, -6, 7.4, 6.4, y, y, b(159, 9));
         a.ball(x, 33, -6, 7, 4, 7, 1, 33, b(159, 9));
         a.f(x - 1, 1, 0, x + 1, 3, 1, 0);
      }
      a.walls(-30, 1, -10, -20, 48, 0, BRICK);
      a.f(-30, 0, -10, -20, 0, 0, SMOOTH);
      for (int y = 6; y < 44; y += 7) for (int x = -28; x <= -22; x += 6) a.f(x, y, 0, x, y + 2, 0, PANE);
      a.gableZ(-30, -10, -20, 0, 49, 1, 1, "1", NET, NET, BRICK);
      a.f(-27, 1, 0, -23, 5, 0, 0);
      a.walls(-20, 39, -8, 26, 43, -4, b(159, 9));
      a.f(-20, 39, -8, 26, 39, -4, SMOOTH);
      for (int x = -17; x <= 23; x += 4) a.f(x, 41, -8, x + 1, 42, -4, 0);
      hall(a, -8, 8, 28, 18, 8, SPRUCE.full, DARKLOG, PANE);
      a.gable(-8, 8, 28, 18, 9, 1, 1, "h1", DARK, DARK, SPRUCE.full);
      gate(a, -8, 13, 2, 5);
   }

   private static void brewery(Arch a) {
      ground(a, 34, 30);
      int red = a.patch(BRICK, clay(6), 12);
      hall(a, -28, -20, 8, -2, 15, red, SBRICK, PANE);
      a.f(-27, 8, -19, 7, 8, -3, SPRUCE.full);
      a.gable(-28, -20, 8, -2, 16, 1, 1, "1", NET, NET, red);
      hall(a, 8, -2, 26, 24, 10, red, SBRICK, PANE);
      a.gableZ(8, -2, 26, 24, 11, 1, 1, "1", SBR, SBR, red);
      a.walls(8, 1, -20, 20, 34, -8, red);
      a.f(8, 0, -20, 20, 0, -8, SMOOTH);
      for (int y = 5; y <= 21; y += 8) a.f(13, y, -8, 15, y + 4, -8, PANE);
      a.wheel(14, 30, -7, 3.2, -1, WHITE);
      a.wheel(14, 30, -7, 4.2, 3.2, COAL);
      a.f(14, 30, -6, 14, 32, -6, COAL);
      a.ring(7, 34, -21, 21, -7, SND, true, true);
      a.hip(8, -20, 20, -8, 35, 1, "2", NET, 0);
      gate(a, -28, -11, 3, 6);
      a.f(14, 1, 24, 20, 6, 24, 0);
      chimney(a, -20, 10, 30);
      for (int x = -12; x <= 0; x += 6) for (int z = 8; z <= 20; z += 6) {
         a.disc(x, z, 2, 1, 2, SPRUCE.full);
         a.disc(x, z, 2, 3, 3, b(44, 1));
      }
   }

   private static void docks(Arch a) {
      a.f(-40, -1, 14, 40, -1, 30, SAND);
      a.f(-40, 0, 14, 40, 0, 30, WATER);
      a.f(-40, 0, -26, 40, 0, 13, a.mix(b(98), 4, STONE, 2, COBBLE, 1));
      a.f(-40, 1, 13, 40, 1, 13, SMOOTH);
      for (int x = -36; x < 30; x += 24) {
         hall(a, x, -22, x + 20, -2, 11, a.patch(BRICK, clay(12), 15), SBRICK, PANE);
         a.gableZ(x, -22, x + 20, -2, 12, 1, 0, "h1", NET, NET, BRICK);
         a.f(x + 7, 1, -2, x + 13, 6, -2, 0);
         a.f(x + 6, 7, -2, x + 14, 7, -2, IRON);
         a.wheel(x + 10, 14, -2, 2, -1, PANE);
      }
      for (int x : new int[]{-12, 18}) {
         for (int dx : new int[]{-4, 4}) for (int z : new int[]{3, 11}) {
            a.f(x + dx, 1, z, x + dx, 24, z, b(159, 4));
            a.s(x + dx, 1, z, COAL);
         }
         a.f(x - 4, 24, 3, x + 4, 24, 11, BARS);
         a.f(x - 1, 25, -2, x + 1, 26, 28, b(159, 4));
         a.walls(x - 2, 27, 4, x + 2, 30, 8, PANE);
         a.f(x - 2, 31, 4, x + 2, 31, 8, b(159, 4));
         a.f(x, 12, 24, x, 24, 24, BARS);
         a.f(x - 2, 9, 22, x + 2, 11, 26, b(159, 14));
      }
   }

   private static void refinery(Arch a) {
      ground(a, 40, 32);
      for (int i = 0; i < 4; i++) {
         int x = -30 + i * 11, h = 30 + (i * 7) % 17;
         a.tube(x, -16, 3.2, 2, 1, h, i % 2 == 0 ? IRON : b(159, 0));
         a.ball(x, h, -16, 3.2, 3, 3.2, 1, h, IRON);
         for (int y = 10; y < h; y += 9) a.tube(x, -16, 4.6, 3.2, y, y, BARS);
         a.f(x, 8, -13, x, 8, 0, BRICK);
      }
      for (int x : new int[]{18, 32}) {
         a.ball(x, 13, -16, 6, 6, 6, 1, 0, WHITE);
         for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-4, 4}) a.f(x + dx, 1, -16 + dz, x + dx, 10, -16 + dz, IRON);
      }
      for (int x = -34; x <= 34; x += 9) {
         a.f(x, 1, -2, x, 8, -2, SBRICK);
         a.f(x, 1, 2, x, 8, 2, SBRICK);
         a.f(x, 7, -2, x, 7, 2, IRON);
      }
      a.f(-34, 8, -1, 34, 8, -1, b(159, 14));
      a.f(-34, 8, 1, 34, 8, 1, b(159, 4));
      for (int x : new int[]{-24, -4}) {
         a.tube(x, 18, 8.5, 7.4, 1, 11, a.patch(b(159, 8), b(159, 12), 15));
         a.ball(x, 11, 18, 8.5, 3, 8.5, 1, 11, b(159, 7));
         a.walls(x - 10, 1, 8, x + 10, 2, 28, SBRICK);
      }
      hall(a, 12, 12, 34, 28, 9, b(159, 9), IRON, b(95, 0));
      a.parapet(12, 12, 34, 28, 10, b(159, 7), b(159, 9), STN);
      gate(a, 12, 20, 2, 5);
   }

   private static void mine(Arch a) {
      ground(a, 36, 28);
      int iron = b(159, 14);
      for (int z : new int[]{-5, 5}) {
         a.line(-18, 1, z, -13, 34, z, iron);
         a.line(-6, 1, z, -11, 34, z, iron);
         a.line(8, 1, z, -11, 32, z, iron);
         a.wheel(-12, 37, z, 4.5, 3.4, COAL);
         a.line(-16, 37, z, -8, 37, z, BARS);
         a.line(-12, 33, z, -12, 41, z, BARS);
      }
      for (int y = 8; y <= 32; y += 8) a.walls(-16 + y / 8, y, -5, -8 - y / 8, y, 5, BARS);
      a.walls(-16, 1, -4, -8, 1, 4, SBRICK);
      a.f(-14, 0, -2, -10, 0, 2, COAL);
      hall(a, 6, -10, 26, 10, 14, a.patch(BRICK, clay(14), 10), SBRICK, PANE);
      a.gable(6, -10, 26, 10, 15, 1, 1, "1", NET, NET, BRICK);
      gate(a, 6, 0, 3, 7);
      hall(a, -32, 12, -14, 24, 12, COBBLE, DARKLOG, PANE);
      a.gable(-32, 12, -14, 24, 13, 1, 1, "h1", DARK, DARK, COBBLE);
      for (int x = -12; x <= 20; x++) {
         int y = 3 + (x + 12) / 3;
         a.f(x, y, 17, x, y, 20, SMOOTH);
         a.f(x, y + 3, 17, x, y + 3, 20, b(159, 12));
         a.s(x, y + 1, 17, BARS);
         a.s(x, y + 1, 20, BARS);
         if (x % 8 == 0) a.f(x, 1, 18, x, y - 1, 19, IRON);
      }
      a.walls(20, 1, 14, 30, 22, 23, b(159, 12));
      a.f(20, 14, 17, 20, 16, 20, 0);
      a.hip(19, 13, 31, 24, 23, 1, "h", SBR, 0);
   }

   private static void assembly(Arch a) {
      ground(a, 42, 30);
      hall(a, -36, -22, 36, 20, 16, b(159, 0), b(159, 9), b(95, 3));
      sawtooth(a, -36, -22, 36, 20, 17, 12, b(159, 0));
      a.walls(-36, 15, -22, 36, 16, 20, b(159, 9));
      for (int x = -30; x <= 30; x += 10) {
         a.f(x, 1, -14, x, 11, -14, IRON);
         a.f(x, 1, 12, x, 11, 12, IRON);
         a.f(x, 16, -21, x, 16, 19, BARS);
      }
      a.f(-31, 12, -14, 31, 12, -14, b(159, 4));
      a.f(-31, 12, 12, 31, 12, 12, b(159, 4));
      a.f(-2, 13, -14, 2, 13, 12, b(159, 4));
      gate(a, -36, -1, 5, 9);
      for (int x = -28; x <= 20; x += 16) {
         a.f(x, 1, 20, x + 7, 6, 20, 0);
         a.f(x - 1, 7, 21, x + 8, 7, 24, b(44));
         a.f(x, 1, 21, x + 7, 1, 23, b(44, 8));
      }
      for (int x = -34; x <= 34; x += 4) a.s(x, 0, 25, b(159, 4));
      a.walls(24, 1, -30, 36, 24, -23, b(159, 9));
      for (int y = 4; y <= 19; y += 5) a.f(25, y, -30, 35, y + 2, -30, b(95, 3));
      a.parapet(24, -30, 36, -23, 25, SMOOTH, b(159, 0), STN);
   }
}
