package com.ans.aistudio.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A line through clicked points, sampled every quarter of a block. */
final class Path {
   static final class Sample {
      double x, y, z, s, tx, tz;
   }

   /** The place on the path nearest to a column of blocks. */
   static final class Column {
      final int x, z;
      /** Distance from the centre line, position along it, height, signed distance (left is negative). */
      double d = 1e9, s, y, side;
      Sample at;

      Column(int x, int z) {
         this.x = x;
         this.z = z;
      }
   }

   final List<Sample> samples = new ArrayList<>();
   double length;

   /** @param shift 0.5 centres the path on blocks, 0 on their edges (for even widths) */
   Path(List<int[]> points, boolean smooth, double shift) {
      List<int[]> p = new ArrayList<>();
      for (int[] point : points) if (p.isEmpty() || p.get(p.size() - 1)[0] != point[0] || p.get(p.size() - 1)[2] != point[2]) p.add(point);
      for (int i = 0; i + 1 < p.size(); i++) {
         int[] a = p.get(i), b = p.get(i + 1);
         double chord = Math.hypot(b[0] - a[0], b[2] - a[2]);
         int steps = Math.max(1, (int)Math.ceil(chord * 4));
         for (int k = i == 0 ? 0 : 1; k <= steps; k++) {
            double t = (double)k / steps;
            Sample q = new Sample();
            if (smooth) {
               q.x = spline(p, i, t, 0);
               q.z = spline(p, i, t, 2);
            } else {
               q.x = a[0] + t * (b[0] - a[0]);
               q.z = a[2] + t * (b[2] - a[2]);
            }
            q.x += shift;
            q.z += shift;
            q.y = a[1] + t * (b[1] - a[1]);
            samples.add(q);
         }
      }
      if (samples.isEmpty() && !p.isEmpty()) {
         Sample q = new Sample();
         q.x = p.get(0)[0] + shift;
         q.y = p.get(0)[1];
         q.z = p.get(0)[2] + shift;
         samples.add(q);
      }
      for (int i = 0; i < samples.size(); i++) {
         Sample q = samples.get(i), prev = samples.get(Math.max(0, i - 1)), a = samples.get(Math.max(0, i - 2)), b = samples.get(Math.min(samples.size() - 1, i + 2));
         q.s = prev.s + (i == 0 ? 0 : Math.hypot(q.x - prev.x, q.z - prev.z));
         double l = Math.hypot(b.x - a.x, b.z - a.z);
         q.tx = l == 0 ? 1 : (b.x - a.x) / l;
         q.tz = l == 0 ? 0 : (b.z - a.z) / l;
         length = q.s;
      }
   }

   /** Cardinal spline whose tangents are limited by the shorter neighbour, so it does not loop. */
   private static double spline(List<int[]> p, int i, double t, int axis) {
      double a = p.get(i)[axis], b = p.get(i + 1)[axis], l = Math.hypot(p.get(i + 1)[0] - p.get(i)[0], p.get(i + 1)[2] - p.get(i)[2]);
      double ma = tangent(p, i, axis) * l, mb = tangent(p, i + 1, axis) * l;
      double t2 = t * t, t3 = t2 * t;
      return (2 * t3 - 3 * t2 + 1) * a + (t3 - 2 * t2 + t) * ma + (3 * t2 - 2 * t3) * b + (t3 - t2) * mb;
   }

   private static double tangent(List<int[]> p, int i, int axis) {
      int[] a = p.get(Math.max(0, i - 1)), b = p.get(i), c = p.get(Math.min(p.size() - 1, i + 1));
      double la = Math.hypot(b[0] - a[0], b[2] - a[2]), lc = Math.hypot(c[0] - b[0], c[2] - b[2]);
      double ua = la == 0 ? 0 : (b[axis] - a[axis]) / la, uc = lc == 0 ? 0 : (c[axis] - b[axis]) / lc;
      return la == 0 ? uc : lc == 0 ? ua : (ua * lc + uc * la) / (la + lc);
   }

   Sample at(double s) {
      int lo = 0, hi = samples.size() - 1;
      while (lo < hi) {
         int mid = lo + hi >>> 1;
         if (samples.get(mid).s < s) lo = mid + 1;
         else hi = mid;
      }
      return samples.get(lo);
   }

   Map<Long, Column> columns(double radius) {
      Map<Long, Column> out = new HashMap<>();
      int r = (int)Math.ceil(radius);
      for (int i = 0; i < samples.size(); i++) {
         Sample q = samples.get(i);
         int cx = (int)Math.floor(q.x), cz = (int)Math.floor(q.z);
         for (int x = cx - r; x <= cx + r; x++) for (int z = cz - r; z <= cz + r; z++) {
            double dx = x + 0.5 - q.x, dz = z + 0.5 - q.z, d = Math.hypot(dx, dz);
            if (d > radius) continue;
            // no round caps: cells before the start and after the end do not belong to the path
            double forward = dx * q.tx + dz * q.tz;
            if (samples.size() > 1 && (i == 0 && forward < -0.51 || i == samples.size() - 1 && forward > 0.51)) continue;
            long key = Plan.key(x, 0, z);
            Column c = out.get(key);
            if (c == null) out.put(key, c = new Column(x, z));
            if (d < c.d) {
               c.d = d;
               c.s = q.s + forward;
               c.y = q.y;
               c.side = q.tx * dz - q.tz * dx;
               c.at = q;
            }
         }
      }
      return out;
   }

   /** Side of the compass closest to a direction. */
   static int facing(double dx, double dz) {
      return Math.abs(dx) >= Math.abs(dz) ? dx >= 0 ? 1 : 3 : dz >= 0 ? 2 : 0;
   }
}
