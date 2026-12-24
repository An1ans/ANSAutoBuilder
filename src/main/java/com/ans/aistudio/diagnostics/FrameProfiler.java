package com.ans.aistudio.diagnostics;

import java.util.Arrays;

public final class FrameProfiler {
   private static final long[] samples = new long[240];
   private static int cursor;
   private static int count;
   private static boolean enabled = true;

   private FrameProfiler() {
   }

   public static synchronized long begin() {
      return enabled ? System.nanoTime() : 0L;
   }

   public static synchronized void end(long time) {
      if (time != 0L && enabled) {
         record(System.nanoTime() - time);
      }
   }

   public static synchronized void record(long time) {
      if (time >= 0L) {
         samples[cursor] = time;
         cursor = (cursor + 1) % samples.length;
         count = Math.min(samples.length, count + 1);
      }
   }

   public static synchronized void reset() {
      count = 0;
      cursor = 0;
   }

   public static synchronized boolean enabled() {
      return enabled;
   }

   public static synchronized void enabled(boolean flag) {
      enabled = flag;
   }

   public static synchronized FrameProfiler.Snapshot snapshot() {
      long[] copyOf2 = Arrays.copyOf(samples, count);
      Arrays.sort(copyOf2);
      long time = 0L;

      for (long time2 : copyOf2) {
         time += time2;
      }

      return count == 0
         ? new FrameProfiler.Snapshot(0, 0.0, 0.0, 0.0)
         : new FrameProfiler.Snapshot(count, time / (1000000.0 * count), copyOf2[(int)Math.ceil(count * 0.95) - 1] / 1000000.0, copyOf2[count - 1] / 1000000.0);
   }

   public static final class Snapshot {
      public final int count;
      public final double mean;
      public final double p95;
      public final double max;

      Snapshot(int index, double amount, double amount2, double amount3) {
         this.count = index;
         this.mean = amount;
         this.p95 = amount2;
         this.max = amount3;
      }
   }
}
