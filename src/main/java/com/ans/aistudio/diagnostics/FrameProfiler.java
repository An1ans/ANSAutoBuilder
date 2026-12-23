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

   public static synchronized void end(long var0) {
      if (var0 != 0L && enabled) {
         record(System.nanoTime() - var0);
      }
   }

   public static synchronized void record(long var0) {
      if (var0 >= 0L) {
         samples[cursor] = var0;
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

   public static synchronized void enabled(boolean var0) {
      enabled = var0;
   }

   public static synchronized FrameProfiler.Snapshot snapshot() {
      long[] var0 = Arrays.copyOf(samples, count);
      Arrays.sort(var0);
      long var1 = 0L;

      for (long var6 : var0) {
         var1 += var6;
      }

      return count == 0
         ? new FrameProfiler.Snapshot(0, 0.0, 0.0, 0.0)
         : new FrameProfiler.Snapshot(count, var1 / (1000000.0 * count), var0[(int)Math.ceil(count * 0.95) - 1] / 1000000.0, var0[count - 1] / 1000000.0);
   }

   public static final class Snapshot {
      public final int count;
      public final double mean;
      public final double p95;
      public final double max;

      Snapshot(int var1, double var2, double var4, double var6) {
         this.count = var1;
         this.mean = var2;
         this.p95 = var4;
         this.max = var6;
      }
   }
}
