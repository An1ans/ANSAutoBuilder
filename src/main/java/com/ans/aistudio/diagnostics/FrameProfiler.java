package com.ans.aistudio.diagnostics;

import java.util.Arrays;

/** Real frame times: between frames in the world and in menus, and how long the studio takes to draw itself. */
public final class FrameProfiler {
   public static final Track GAME = new Track(), SCREEN = new Track(), STUDIO = new Track();
   private static long last;
   private static boolean wasMenu;

   private FrameProfiler() {
   }

   /** Called once per frame. */
   public static void frame(boolean menu) {
      long now = System.nanoTime();
      // The frame in which a menu opens or closes belongs to neither; a long pause is a load, not a frame.
      if (last != 0L && menu == wasMenu && now - last < 2000000000L) (menu ? SCREEN : GAME).add(now - last);
      last = now;
      wasMenu = menu;
   }

   public static final class Track {
      private final long[] samples = new long[240];
      private int next;
      private int count;

      public synchronized void add(long nanos) {
         samples[next] = nanos;
         next = (next + 1) % samples.length;
         count = Math.min(samples.length, count + 1);
      }

      public synchronized void reset() {
         next = count = 0;
      }

      public synchronized int count() {
         return count;
      }

      /** Milliseconds, oldest first. */
      public synchronized double[] millis() {
         double[] out = new double[count];
         for (int i = 0; i < count; i++) out[i] = samples[(next - count + i + samples.length) % samples.length] / 1.0E6;
         return out;
      }

      public double mean() {
         double sum = 0;
         double[] all = millis();
         for (double v : all) sum += v;
         return all.length == 0 ? 0 : sum / all.length;
      }

      /** The time that the given share of frames fits into. */
      public double worst(double share) {
         double[] all = millis();
         Arrays.sort(all);
         return all.length == 0 ? 0 : all[Math.max(0, (int)Math.ceil(all.length * share) - 1)];
      }

      public int fps() {
         double mean = mean();
         return mean == 0 ? 0 : (int)Math.round(1000 / mean);
      }

      /** Frame rate during the slowest one percent of frames. */
      public int low() {
         double worst = worst(0.99);
         return worst == 0 ? 0 : (int)Math.round(1000 / worst);
      }
   }
}
