package com.ans.aistudio.editor;

import static com.ans.aistudio.editor.FormSketch.*;

import com.ans.aistudio.editor.FormSketch.Part;
import java.util.ArrayList;
import java.util.List;

/** Pure geometry: prisms, spheres, polyhedra, tori, curved surfaces. */
final class FormShapes {
   private FormShapes() {
   }

   private static double polygon(double x, double z, int sides, double turn) {
      double step = Math.PI * 2 / sides, a = Math.atan2(z, x) + turn;
      return Math.hypot(x, z) * Math.cos(a - step * Math.rint(a / step));
   }

   private static boolean flat(int v, double x, double z) {
      switch (v) {
         case 1: return polygon(x, z - 0.25, 3, Math.PI / 2) <= 0.62;
         case 2: return true;
         case 3: return polygon(x, z - 0.06, 5, Math.PI / 2) <= 0.84;
         case 4: return polygon(x, z, 6, 0) <= 0.88;
         case 5: return polygon(x, z, 8, 0) <= 0.98;
         case 6: {
            // A five-pointed star: inside at least four of its five edge lines.
            int inside = 0;
            for (int i = 0; i < 5; i++) if (Math.cos(Math.PI * (0.5 + i * 0.4)) * x + Math.sin(Math.PI * (0.5 + i * 0.4)) * (z - 0.08) <= 0.34) inside++;
            return inside >= 4;
         }
         case 7: return Math.min(Math.abs(x), Math.abs(z)) <= 0.36;
         case 8: {
            double a = x * 1.2, b = -z * 1.2 + 0.12, q = a * a + b * b - 1;
            return q * q * q - a * a * b * b * b <= 0;
         }
         default: return x * x + z * z <= 1;
      }
   }

   static void prism(FormSketch s, int v, int thick, boolean hollow) {
      boolean[] in = new boolean[s.w * s.l];
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) in[z * s.w + x] = flat(v, (2 * x + 1.0) / s.w - 1, (2 * z + 1.0) / s.l - 1);
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         if (!in[z * s.w + x]) continue;
         boolean edge = false;
         for (int d = 1; d <= thick && !edge; d++) edge = out(in, s, x - d, z) || out(in, s, x + d, z) || out(in, s, x, z - d) || out(in, s, x, z + d);
         if (!hollow || edge) for (int y = 0; y < s.h; y++) s.set(x, y, z, s.h >= 5 && edge && (y == 0 || y == s.h - 1) ? Part.TRIM : Part.WALL);
      }
   }

   private static boolean out(boolean[] in, FormSketch s, int x, int z) {
      return x < 0 || z < 0 || x >= s.w || z >= s.l || !in[z * s.w + x];
   }

   static void sphere(FormSketch s, int v, int thick, boolean hollow) {
      s.fill((x, y, z) -> {
         double a = (2 * x + 1.0) / s.w - 1, b = (2 * y + 1.0) / s.h - 1, c = (2 * z + 1.0) / s.l - 1;
         return a * a + b * b + c * c <= 1 ? Part.WALL : null;
      });
      if (hollow || v >= 1) s.hollow(thick);
      if (v == 0) return;
      double cx = (s.w - 1) / 2.0, cy = (s.h - 1) / 2.0, cz = (s.l - 1) / 2.0;
      s.fill((x, y, z) -> {
         if (s.empty(x, y, z)) return null;
         boolean rib = Math.abs(x - cx) < 0.8 || Math.abs(z - cz) < 0.8 || Math.abs(Math.abs(x - cx) / s.w - Math.abs(z - cz) / s.l) * Math.min(s.w, s.l) < 0.8 || Math.abs(y - cy) < 0.8
            || Math.abs(Math.abs(y - cy) - s.h * 0.25) < 0.5;
         return rib ? Part.TRIM : v == 2 ? Part.GLASS : null;
      });
   }

   static void pyramid(FormSketch s, int v, boolean hollow) {
      int half = (Math.min(s.w, s.l) - 1) / 2;
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0;
      if (v == 0) {
         for (int y = 0; y < s.h; y++) {
            int r = (int)Math.round(half * (1 - (double)y / Math.max(1, s.h - 1)));
            for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
               double d = Math.max(Math.abs(x - cx) - (s.w - 1) / 2.0 + half, Math.abs(z - cz) - (s.l - 1) / 2.0 + half);
               if (d <= r) s.set(x, y, z, y >= s.h - Math.max(1, s.h / 7) ? Part.TRIM : Part.WALL);
            }
         }
         if (hollow) s.hollow(1);
      } else if (v == 1 || v == 2) {
         int temple = v == 2 && s.h >= 9 && half >= 5 ? Math.max(4, s.h / 4) : 0, body = s.h - temple;
         int steps = Math.max(2, Math.min(body, body / 3)), top = v == 2 ? Math.max(3, half / 3) : 1;
         for (int y = 0; y < body; y++) {
            int step = Math.min(steps - 1, y * steps / body), in = step * (half - top) / Math.max(1, steps - 1);
            boolean rim = y + 1 == body || Math.min(steps - 1, (y + 1) * steps / body) != step;
            for (int z = in; z < s.l - in; z++) for (int x = in; x < s.w - in; x++) {
               boolean edge = x == in || z == in || x == s.w - 1 - in || z == s.l - 1 - in;
               s.set(x, y, z, rim && edge ? Part.TRIM : Part.WALL);
            }
         }
         if (hollow) s.hollow(1);
         // Stairway on the front, one step per level.
         int road = Math.max(1, half / 6), mid = s.w / 2, end = (half - top);
         for (int y = 0; y < body; y++) {
            int z = s.l - 1 - (int)Math.round((double)y * end / Math.max(1, body - 1));
            for (int x = mid - road; x <= mid + road; x++) {
               for (int d = 0; d <= y; d++) s.set(x, y - d, z, Part.TRIM);
               s.set(x, y, z, Part.TRIM, NORTH);
               for (int up = 1; up <= 3; up++) s.set(x, y + up, z, Part.AIR);
            }
            s.set(mid - road - 1, y, z, Part.TRIM);
            s.set(mid + road + 1, y, z, Part.TRIM);
         }
         if (temple > 0) {
            int in = half - top + 1;
            for (int y = body; y < s.h - 1; y++) for (int z = in; z < s.l - in; z++) for (int x = in; x < s.w - in; x++) {
               boolean edge = x == in || z == in || x == s.w - 1 - in || z == s.l - 1 - in;
               if (edge) s.set(x, y, z, (x == in || x == s.w - 1 - in) && (z == in || z == s.l - 1 - in) ? Part.TRIM : Part.WALL);
            }
            s.box(mid - Math.min(1, road), body, s.l - 1 - in, mid + Math.min(1, road), Math.min(s.h - 2, body + 2), s.l - 1 - in, Part.AIR);
            s.box(in - 1, s.h - 1, in - 1, s.w - in, s.h - 1, s.l - in, Part.TRIM);
            s.set(mid, body, s.l / 2, Part.LIGHT);
         }
      } else {
         s.fill((x, y, z) -> {
            double a = (x - cx) / (s.w / 2.0), c = (z - cz) / (s.l / 2.0), t = 1 - (double)y / s.h;
            return (v == 3 ? Math.hypot(a, c) : polygon(a, c, 6, 0) / 0.87) <= t ? y >= s.h * 0.86 || y == 0 ? Part.TRIM : Part.WALL : null;
         });
         if (hollow) s.hollow(1);
      }
   }

   private static void plane(List<double[]> out, double a, double b, double c, double at) {
      double n = Math.sqrt(a * a + b * b + c * c);
      out.add(new double[]{a / n, b / n, c / n, at});
   }

   /** Twelve planes: (0, a, b) with every sign, turned through the three axes. */
   private static void around(List<double[]> out, double a, double b, double at) {
      for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) {
         plane(out, 0, i * a, j * b, at);
         plane(out, i * a, j * b, 0, at);
         plane(out, j * b, 0, i * a, at);
      }
   }

   /** Solids cut by planes, with the edges drawn in the second material. */
   static void polyhedron(FormSketch s, int v, int thick, boolean hollow) {
      List<double[]> cut = new ArrayList<>();
      double g = (1 + Math.sqrt(5)) / 2;
      if (v == 0 || v == 1 || v == 4) for (int i = 0; i < 8; i++) plane(cut, (i & 1) * 2 - 1, (i & 2) - 1, (i >> 2) * 2 - 1, v == 0 ? 0.577 : v == 1 ? 0.934 : 1.18);
      if (v == 1) around(cut, 1 / g, g, 0.934);
      if (v == 2) around(cut, 1, g, 0.851);
      if (v == 3) around(cut, 1, 1, 0.707);
      if (v == 4) for (int i = -1; i <= 1; i += 2) {
         plane(cut, i, 0, 0, 0.98);
         plane(cut, 0, i, 0, 0.98);
         plane(cut, 0, 0, i, 0.98);
      }
      double near = 1.5 / Math.min(s.w, Math.min(s.h, s.l)) * 1.35;
      s.fill((x, y, z) -> {
         double a = (2 * x + 1.0) / s.w - 1, b = (2 * y + 1.0) / s.h - 1, c = (2 * z + 1.0) / s.l - 1, first = -9, second = -9;
         for (double[] p : cut) {
            double d = p[0] * a + p[1] * b + p[2] * c - p[3];
            if (d > first) {
               second = first;
               first = d;
            } else if (d > second) {
               second = d;
            }
         }
         return first > 0 ? null : second > -near && first > -near ? Part.TRIM : Part.WALL;
      });
      if (hollow) s.hollow(thick);
   }

   static void torus(FormSketch s, int v, int thick, boolean hollow) {
      double cx = (s.w - 1) / 2.0, cy = (s.h - 1) / 2.0, cz = (s.l - 1) / 2.0;
      if (v <= 1) {
         // Lying ring, or a standing portal.
         double tube = v == 0 ? Math.min(cy, Math.min(cx, cz) * 0.45) : Math.max(1, Math.min(Math.min(cx, cy) * 0.3, cz));
         double ra = cx - tube, rb = (v == 0 ? cz : cy) - tube;
         s.fill((x, y, z) -> {
            double a = x - cx, b = v == 0 ? z - cz : y - cy, up = v == 0 ? y - cy : z - cz, angle = Math.atan2(b / Math.max(1, rb), a / Math.max(1, ra));
            double d = Math.hypot(Math.hypot(a - Math.cos(angle) * ra, b - Math.sin(angle) * rb), up);
            if (d > tube + 0.3) return null;
            double turn = angle / (Math.PI * 2) * 12;
            return Math.abs(turn - Math.rint(turn)) < 0.14 ? Part.TRIM : Part.WALL;
         });
         if (v == 1) s.box((int)(cx - tube * 1.6), 0, 0, (int)Math.ceil(cx + tube * 1.6), Math.max(0, (int)(tube / 2)), s.l - 1, Part.TRIM);
      } else {
         double tube = Math.max(0.7, Math.min(s.w, Math.min(s.h * 1.6, s.l)) * 0.085), top = Math.max(0, cy - tube);
         int steps = 40 * Math.max(s.w, Math.max(s.h, s.l));
         for (int i = 0; i < steps; i++) {
            double t = (double)i / steps, a = t * Math.PI * 2, x, y, z;
            x = (Math.sin(a) + 2 * Math.sin(2 * a)) / 3;
            z = (Math.cos(a) - 2 * Math.cos(2 * a)) / 3;
            y = -Math.sin(3 * a);
            s.blob(cx + x * (cx - tube), cy + y * top, cz + z * (cz - tube), tube + 0.35, tube + 0.35, tube + 0.35, (int)(t * 24) % 4 == 0 ? Part.TRIM : Part.WALL, 0, null);
         }
      }
      if (hollow) s.hollow(thick);
   }

   static void helix(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, tube = Math.max(0.75, Math.min(s.w, s.l) * 0.085), r = Math.max(1, Math.min(cx, cz) - tube);
      int strands = v == 0 ? 2 : v == 1 ? 3 : 1;
      double turns = Math.max(1, s.h / (Math.PI * 2 * r) * (v == 2 ? 2.6 : 1.3));
      if (v == 0) for (int y = 1; y < s.h; y += 3) {
         double a = Math.PI * 2 * turns * y / s.h;
         s.line(cx + Math.cos(a) * r, y, cz + Math.sin(a) * r, cx, y, cz, 0, Part.TRIM);
         s.line(cx - Math.cos(a) * r, y, cz - Math.sin(a) * r, cx, y, cz, 0, Part.LIGHT);
      }
      if (v == 1) s.round(cx, cz, Math.max(0.6, r * 0.22), 0, 0, s.h - 1, Part.TRIM);
      int steps = (int)(s.h * 4 + turns * r * 30);
      for (int n = 0; n < strands; n++) for (int i = 0; i <= steps; i++) {
         double y = tube / 2 + (s.h - 1 - tube) * i / steps, a = Math.PI * 2 * (turns * y / s.h + (double)n / strands);
         s.blob(cx + Math.cos(a) * r, y, cz + Math.sin(a) * r, tube + 0.2, tube + 0.2, tube + 0.2, Part.WALL, 0, null);
      }
   }

   static void surface(FormSketch s, int v, int thick) {
      double t = thick * 1.0 / Math.min(s.w, s.l) + 0.012;
      s.fill((x, y, z) -> {
         double a = (2 * x + 1.0) / s.w - 1, b = (2 * y + 1.0) / s.h - 1, c = (2 * z + 1.0) / s.l - 1, r = Math.hypot(a, c), up = 1.5 / s.h + 0.02;
         if (v == 0) {
            // Cooling tower.
            double wall = Math.sqrt(0.3 + 0.62 * Math.pow(Math.max(-1, b * 0.85 - 0.25), 2) / 1.21);
            return r <= wall && r > wall - 2.1 * t ? y == s.h - 1 || y == 0 || y == s.h / 9 + 1 ? Part.TRIM : y > 0 && y <= s.h / 9 ? (int)Math.floor(Math.atan2(c, a) / Math.PI * 12) % 2 == 0 ? null : Part.TRIM : Part.WALL : null;
         }
         if (v == 1) return b <= 0.62 * Math.cos(r * 9) * Math.max(0.12, 1.15 - r) && b > 0.62 * Math.cos(r * 9) * Math.max(0.12, 1.15 - r) - up * (thick + 1) ? Math.cos(r * 9) > 0.8 ? Part.TRIM : Part.WALL : null;
         double k = Math.PI * 1.5, q = Math.sin(a * k) * Math.cos(b * k) + Math.sin(b * k) * Math.cos(c * k) + Math.sin(c * k) * Math.cos(a * k);
         return Math.abs(q) < 0.2 + 0.11 * thick ? q > 0.05 ? Part.TRIM : Part.WALL : null;
      });
   }

   static void gear(FormSketch s, int v) {
      int teeth = 8 + v * 4;
      s.fill((x, y, z) -> {
         double a = (2 * x + 1.0) / s.w - 1, c = (2 * z + 1.0) / s.l - 1, r = Math.hypot(a, c), angle = Math.atan2(c, a);
         double wave = Math.cos(angle * teeth), spoke = Math.abs(Math.sin(angle * (v == 0 ? 2 : 3))) * r;
         if (r > (wave > 0.05 ? 1.0 : 0.8) || r < 0.14) return null;
         if (r > 0.6) return r < 0.68 ? Part.TRIM : Part.WALL;
         return r < 0.27 ? Part.TRIM : spoke < 0.13 * (v == 0 ? 2 : 2.4) * 0.62 ? Part.WALL : null;
      });
   }

   /** A sphere of glass triangles between straight ribs. */
   static void geodesic(FormSketch s, int v) {
      boolean full = v == 2;
      int freq = v == 1 ? 4 : v == 2 ? 3 : 2;
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, cy = full ? (s.h - 1) / 2.0 : 0, rx = cx, rz = cz, ry = full ? cy : s.h - 1;
      s.fill((x, y, z) -> {
         double a = (x - cx) / (rx + 0.5), b = (y - cy) / (ry + 0.5), c = (z - cz) / (rz + 0.5);
         return a * a + b * b + c * c <= 1 ? Part.GLASS : null;
      });
      s.hollow(1);
      if (!full) for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         double r = Math.hypot((x - cx) / (rx + 0.5), (z - cz) / (rz + 0.5));
         s.set(x, 0, z, r > 1 ? Part.AIR : r > 1 - 2.4 / s.w ? Part.TRIM : Part.AIR);
      }
      double g = (1 + Math.sqrt(5)) / 2;
      // Turned so that one corner points straight up.
      double tilt = Math.atan2(1, g);
      List<double[]> tops = new ArrayList<>();
      for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) for (double[] p : new double[][]{{0, b * g, a}, {a, 0, b * g}, {b * g, a, 0}})
         tops.add(new double[]{p[0], p[1] * Math.cos(tilt) + p[2] * Math.sin(tilt), -p[1] * Math.sin(tilt) + p[2] * Math.cos(tilt)});
      for (double[] a : tops) for (double[] b : tops) for (double[] c : tops) {
         if (!near(a, b) || !near(b, c) || !near(a, c)) continue;
         for (int i = 0; i < freq; i++) for (int j = 0; i + j <= freq; j++) {
            double[] from = mix(a, b, c, i, j, freq), to = mix(a, b, c, i + 1, j, freq);
            if (i + j < freq) for (int k = 0; k <= 60; k++) {
               double x = from[0] + (to[0] - from[0]) * k / 60, y = from[1] + (to[1] - from[1]) * k / 60, z = from[2] + (to[2] - from[2]) * k / 60, n = Math.sqrt(x * x + y * y + z * z);
               if (full || y >= 0) s.set(cx + x / n * rx, cy + y / n * ry, cz + z / n * rz, Part.TRIM);
            }
         }
      }
      if (!full) {
         int door = Math.min(3, s.h / 3);
         for (int y = 0; y < door + 1; y++) for (int x = (int)cx - 2; x <= cx + 2; x++) for (int z = s.l - 3; z < s.l; z++) if (Math.abs(x - cx) <= 1 && y < door) s.set(x, y, z, Part.AIR);
      }
   }

   private static boolean near(double[] a, double[] b) {
      double x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2], d = x * x + y * y + z * z;
      return d > 1 && d < 5;
   }

   private static double[] mix(double[] a, double[] b, double[] c, int i, int j, int n) {
      double[] p = new double[3];
      for (int k = 0; k < 3; k++) p[k] = (a[k] * i + b[k] * j + c[k] * (n - i - j)) / n;
      return p;
   }
}
