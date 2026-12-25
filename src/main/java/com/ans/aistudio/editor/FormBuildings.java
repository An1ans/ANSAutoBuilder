package com.ans.aistudio.editor;

import static com.ans.aistudio.editor.FormSketch.*;

import com.ans.aistudio.editor.FormSketch.Part;
import java.util.ArrayDeque;
import java.util.Random;

/** Built things: roofs, domes, towers, arches, bridges, stairs, tents, fountains. */
final class FormBuildings {
   private FormBuildings() {
   }

   // ---- roofs

   private interface Height {
      double at(double t);
   }

   /**
    * A roof as a height map: from the eave (t = 0) to the ridge (t = 1). Slopes of one block get stairs, steeper ones are closed below.
    * axes: 1 slopes only across x, 2 only across z, 3 from all four sides.
    */
   private static void roof(FormSketch s, int x0, int y0, int z0, int x1, int z1, int rise, int axes, Part part, Part ridge, Height height) {
      int half = axes == 1 ? (x1 - x0) / 2 : axes == 2 ? (z1 - z0) / 2 : Math.min(x1 - x0, z1 - z0) / 2;
      for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) {
         int dx = (axes & 1) == 0 ? 999 : Math.min(x - x0, x1 - x), dz = (axes & 2) == 0 ? 999 : Math.min(z - z0, z1 - z), d = Math.min(dx, dz);
         int y = level(d, half, rise, height), next = d >= half ? y : level(d + 1, half, rise, height);
         int side = dx <= dz ? x - x0 <= x1 - x ? EAST : WEST : z - z0 <= z1 - z ? SOUTH : NORTH;
         for (int up = y; up < next; up++) s.set(x, y0 + up, z, part);
         if (d >= half) s.set(x, y0 + y, z, ridge);
         else s.set(x, y0 + Math.max(y, next - 1), z, part, next > y ? side : 0);
      }
   }

   private static int level(int d, int half, int rise, Height height) {
      return (int)Math.round(Math.max(0, Math.min(1, height.at(half == 0 ? 1 : (double)d / half))) * rise);
   }

   private static void hip(FormSketch s, int x0, int y0, int z0, int x1, int z1, int rise, Part part) {
      roof(s, x0, y0, z0, x1, z1, rise, 3, part, Part.TRIM, t -> t);
   }

   /** Closes a gable: wall cells under the roof at the given z. */
   private static void gable(FormSketch s, int z, int from, Part part) {
      for (int x = 1; x < s.w - 1; x++) for (int y = s.h - 1; y >= from; y--) if (!s.empty(x, y, z)) {
         for (int d = from; d < y; d++) s.add(x, d, z, part, 0);
         break;
      }
   }

   static void roofs(FormSketch s, int v) {
      int top = s.h - 1, w = s.w - 1, l = s.l - 1, mid = s.w / 2;
      switch (v) {
         case 1:
            hip(s, 0, 0, 0, w, l, top, Part.ROOF);
            break;
         case 2: {
            int spike = s.h > 7 ? Math.max(1, s.h / 7) : 0;
            roof(s, 0, 0, 0, w, l, top - spike, 3, Part.ROOF, Part.TRIM, t -> Math.pow(t, 1.5));
            for (int i = 0; i < spike; i++) s.set(mid, top - i, s.l / 2, i == 0 && spike > 1 ? Part.LIGHT : Part.TRIM);
            break;
         }
         case 3:
            roof(s, 0, 0, 0, w, l, top, 3, Part.ROOF, Part.ROOF, t -> t < 0.3 ? t / 0.3 * 0.72 : 0.72 + (t - 0.3) / 0.7 * 0.28);
            // Dormer windows in the steep part.
            if (s.h >= 7 && s.w >= 13) for (int x = 4; x <= w - 4; x += 5) for (int side = 0; side < 2; side++) {
               int z = side == 0 ? 1 : l - 1;
               for (int y = 1; y <= 3; y++) for (int dx = -1; dx <= 1; dx++) s.set(x + dx, y, z, dx == 0 && y < 3 ? Part.GLASS : Part.TRIM);
               for (int dx = -1; dx <= 1; dx++) s.set(x + dx, 4, z, Part.ROOF, side == 0 ? SOUTH : NORTH);
            }
            break;
         case 4: {
            int lower = Math.max(1, (int)(top * 0.4)), wall = top >= 8 ? 2 : 1, in = Math.max(2, Math.min(s.w, s.l) / 4);
            curved(s, 0, 0, 0, w, l, lower, in);
            for (int y = lower; y < lower + wall; y++) for (int z = in; z <= l - in; z++) for (int x = in; x <= w - in; x++)
               if (x == in || z == in || x == w - in || z == l - in) s.set(x, y, z, (x + z) % 3 == 0 ? Part.TRIM : Part.WALL);
            curved(s, in - 1, lower + wall, in - 1, w - in + 1, l - in + 1, Math.max(1, top - lower - wall - 1), 99);
            s.set(mid, top, s.l / 2, Part.TRIM);
            break;
         }
         case 5: {
            int bays = Math.max(1, s.w / Math.max(5, Math.min(9, s.h + 2)));
            for (int b = 0; b < bays; b++) {
               int a = b * s.w / bays, c = (b + 1) * s.w / bays - 1;
               for (int z = 0; z <= l; z++) {
                  for (int x = a + 1; x <= c; x++) {
                     int y = Math.round((float)(top) * (c - x) / Math.max(1, c - a - 1)), next = x == a + 1 ? top : Math.round((float)(top) * (c - x + 1) / Math.max(1, c - a - 1));
                     for (int up = y; up < Math.max(y + 1, next); up++) s.set(x, up, z, Part.ROOF, up == Math.max(y, next - 1) && next > y ? WEST : 0);
                     if (z == 0 || z == l) for (int up = 0; up < y; up++) s.set(x, up, z, Part.WALL);
                  }
                  for (int y = 0; y <= top; y++) s.set(a, y, z, y == 0 || y == top || z % 4 == 0 || z == l ? Part.TRIM : Part.GLASS);
               }
            }
            break;
         }
         case 6:
            roof(s, 0, 0, 0, w, l, top, 1, Part.ROOF, Part.ROOF, t -> Math.sqrt(1 - (1 - t) * (1 - t)));
            for (int z = 0; z <= l; z++) if (z % 5 == 0 || z == l) for (int x = 0; x <= w; x++) for (int y = 0; y <= top; y++) if (!s.empty(x, y, z)) s.set(x, y, z, Part.TRIM);
            gable(s, 1, 0, Part.GLASS);
            gable(s, l - 1, 0, Part.GLASS);
            break;
         case 7: {
            int rim = Math.min(top, 2);
            for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
               boolean edge = x == 0 || z == 0 || x == w || z == l;
               s.set(x, 0, z, edge ? Part.WALL : Part.FLOOR);
               if (edge) for (int y = 1; y <= rim; y++) s.set(x, y, z, y == rim ? Part.TRIM : Part.WALL);
            }
            if (s.w >= 11 && s.l >= 11) {
               int gx = s.w / 5, gz = s.l / 4;
               s.box(gx, 1, gz, w - gx, 1, l - gz, Part.TRIM);
               s.box(gx + 1, 1, gz + 1, w - gx - 1, 1, l - gz - 1, Part.AIR);
               roof(s, gx, 1, gz, w - gx, l - gz, Math.max(1, Math.min(top - 1, gx)), 1, Part.GLASS, Part.TRIM, t -> t);
               for (int i = 0; i < 4; i++) s.set(i % 2 == 0 ? 0 : w, rim + 1, i < 2 ? 0 : l, Part.LIGHT);
            }
            break;
         }
         case 8:
            roof(s, 0, 0, 0, w, l, top, 1, Part.ROOF, Part.TRIM, t -> t < 0.36 ? t / 0.36 * 0.64 : 0.64 + (t - 0.36) / 0.64 * 0.36);
            gables(s);
            break;
         default:
            roof(s, 0, 0, 0, w, l, top, 1, Part.ROOF, Part.TRIM, t -> t);
            gables(s);
      }
   }

   private static void gables(FormSketch s) {
      gable(s, 1, 0, Part.WALL);
      gable(s, s.l - 2, 0, Part.WALL);
      if (s.h >= 7) for (int z : new int[]{1, s.l - 2}) for (int y = s.h / 4; y < s.h / 4 + Math.max(2, s.h / 4); y++) for (int x = s.w / 2 - 1; x <= s.w / 2 + 1; x++) s.set(x, y, z, Part.GLASS);
   }

   /** An eastern roof: soft slope at the eaves, corners turned up. limit stops the slope at the wall above. */
   private static void curved(FormSketch s, int x0, int y0, int z0, int x1, int z1, int rise, int limit) {
      int half = Math.min(limit, Math.min(x1 - x0, z1 - z0) / 2);
      for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) {
         int dx = Math.min(x - x0, x1 - x), dz = Math.min(z - z0, z1 - z), d = Math.min(dx, dz);
         if (d > half) continue;
         int y = level(d, half, rise, t -> Math.pow(t, 1.6)), next = d >= half ? y : level(d + 1, half, rise, t -> Math.pow(t, 1.6));
         int side = dx <= dz ? x - x0 <= x1 - x ? EAST : WEST : z - z0 <= z1 - z ? SOUTH : NORTH;
         for (int up = y; up <= Math.max(y, next - 1); up++) s.set(x, y0 + up, z, d == half && limit > 90 || dx == dz ? Part.TRIM : Part.ROOF, up == Math.max(y, next - 1) && next > y && dx != dz ? side : 0);
         if (dx + dz <= 1 && Math.min(x1 - x0, z1 - z0) >= 8) s.set(x, y0 + 1, z, dx + dz == 0 ? Part.TRIM : Part.ROOF, dx + dz == 0 ? 0 : SLAB);
      }
   }

   static void dome(FormSketch s, int v, int thick, boolean hollow) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0;
      int spike = s.h >= 8 ? Math.max(2, s.h / 7) : 0, body = s.h - spike, drum = v == 1 || s.h < 8 ? 0 : Math.max(1, s.h / 8);
      Height radius = v == 1 ? t -> t < 0.5 ? 0.72 + 0.28 * Math.sin(t / 0.5 * Math.PI * 0.82) : Math.max(0, 0.865 * Math.pow((1 - t) / 0.5, 0.62) * (1 - 0.35 * Math.sin((t - 0.5) * 2 * Math.PI)))
         : v == 2 ? t -> Math.sqrt(Math.max(0, 1 - t)) * (1 - 0.18 * t)
         : v == 4 ? t -> Math.sqrt(1 - Math.pow(Math.floor(t * 6) / 6, 2)) : t -> Math.sqrt(1 - t * t);
      s.fill((x, y, z) -> {
         if (y >= body) return null;
         double a = (x - cx) / (cx + 0.5), c = (z - cz) / (cz + 0.5), t = y < drum ? 0 : (y - drum + 0.35) / Math.max(1, body - drum);
         return Math.hypot(a, c) <= radius.at(t) ? v == 3 ? Part.GLASS : Part.ROOF : null;
      });
      if (hollow) {
         s.hollow(thick);
         for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
            double r = Math.hypot((x - cx) / (cx + 0.5), (z - cz) / (cz + 0.5));
            if (r < radius.at(0) - 2.3 * thick / Math.min(s.w, s.l)) s.set(x, 0, z, Part.AIR);
         }
      }
      int ribs = v == 3 ? 8 : 4;
      s.fill((x, y, z) -> {
         if (s.empty(x, y, z)) return null;
         if (y < drum) return y == drum - 1 ? Part.TRIM : (int)Math.floor((Math.atan2(z - cz, x - cx) / Math.PI + 1) * ribs * 1.5) % 2 == 0 ? Part.GLASS : Part.WALL;
         double a = Math.atan2(z - cz, x - cx), r = Math.hypot(x - cx, z - cz), step = Math.PI / ribs;
         return v != 4 && Math.abs(Math.sin(a - step * Math.rint(a / step))) * r < 0.6 || v == 3 && (y - drum) % 4 == 0 || y >= body - 1 ? Part.TRIM : null;
      });
      for (int i = 0; i < spike; i++) s.set((int)cx, body + i, (int)cz, i == 0 ? Part.LIGHT : Part.TRIM);
   }

   // ---- arches and columns

   private static double opening(int v, double u) {
      switch (v) {
         case 1: return Math.sqrt(Math.max(0, 1 - Math.pow((Math.abs(u) + 1) / 2, 2))) / 0.866;
         case 2: return Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(u), 2.6)));
         default: return Math.sqrt(Math.max(0, 1 - u * u));
      }
   }

   /** Cuts an arched opening through the wall between x0 and x1 and frames it. */
   private static void cut(FormSketch s, int v, int x0, int x1, int y0, int top, int z0, int z1) {
      double cx = (x0 + x1) / 2.0, half = (x1 - x0 + 1) / 2.0;
      int curve = Math.max(1, Math.min(top - y0, (int)Math.round(half * (v == 1 ? 1.35 : 1))));
      for (int pass = 0; pass < 2; pass++) for (int y = y0; y <= top + 1; y++) for (int x = x0 - 1; x <= x1 + 1; x++) {
         double grow = pass == 0 ? 1 : 0, u = (x - cx) / (half + grow), up = (y - (top - curve)) / (curve + grow);
         double narrow = v == 2 && y - y0 < (top - y0) * 0.45 ? 0.86 : 1;
         if (Math.abs(u) > narrow || up > 0 && up > opening(v, u) + 0.02) continue;
         for (int z = z0; z <= z1; z++) if (pass == 1) s.set(x, y, z, Part.AIR);
         else if (!s.empty(x, y, z)) s.set(x, y, z, Part.TRIM);
      }
   }

   static void arch(FormSketch s, int v, int seed) {
      int w = s.w - 1, top = s.h - 1, l = s.l - 1, leg = Math.max(1, s.w / (v == 3 ? 4 : 5)), z0 = l >= 2 ? 1 : 0, z1 = l - z0;
      int crown = top - (v == 3 ? Math.max(2, s.h / 4) : s.h > 8 ? 2 : 1);
      s.box(z0, 0, z0, w - z0, top - z0, z1, Part.WALL);
      cut(s, v == 3 || v == 4 ? 0 : v, leg, w - leg, 0, crown, z0, z1);
      if (z0 == 1) {
         // Plinth, cornice and keystone stand one block proud.
         for (int side = 0; side < 2; side++) s.box(side == 0 ? 0 : w - leg + 1, 0, 0, side == 0 ? leg - 1 : w, 0, l, Part.TRIM);
         s.box(0, top - 1, 0, w, top - 1, l, Part.TRIM);
         for (int x = 0; x <= w; x++) {
            s.set(x, top - 1, 0, Part.TRIM, SOUTH + UPSIDE);
            s.set(x, top - 1, l, Part.TRIM, NORTH + UPSIDE);
         }
         if (crown + 1 < top - 1) s.box(s.w / 2 - (1 - s.w % 2), crown + 1, 0, s.w / 2, crown + 1, l, Part.TRIM);
      }
      if (v == 3) {
         for (int i = 0; i < 4; i++) {
            int x = i == 0 ? 1 : i == 1 ? leg - 1 : i == 2 ? w - leg + 1 : w - 1;
            for (int y = 1; y < top - 1; y++) for (int z : new int[]{0, l}) s.set(x, y, z, Part.TRIM);
         }
         int band = crown + 2;
         for (int x = leg + 1; x < w - leg; x++) for (int z : new int[]{z0, z1}) if (band < top - 1) s.set(x, band, z, x % 2 == 0 ? Part.FLOOR : Part.TRIM);
         for (int x = 1; x < w; x++) for (int z : new int[]{z0, z1}) s.set(x, top, z, x % 2 == 0 ? Part.TRIM : Part.WALL);
      } else if (v == 4) {
         // A ruin: the right half has fallen.
         for (int x = 0; x <= w; x++) for (int z = 0; z <= l; z++) {
            int left = (int)(top * (x < w * 0.55 ? 1.05 - 0.1 * noise(x * 0.5, 0, z, seed) : 0.25 + 0.55 * Math.abs(x - w * 0.6) / (w * 0.4) + 0.2 * noise(x * 0.4, 3, z * 0.5, seed)));
            for (int y = left + 1; y <= top; y++) s.set(x, y, z, Part.AIR);
            if (x > leg && x < w - leg && hash(x, 9, z, seed) < 0.22) s.set(x, 0, z, Part.WALL, hash(x, 5, z, seed) < 0.5 ? SLAB : 0);
            else if (left > 1 && left < top && s.part(x, left, z) != Part.AIR && s.empty(x, left + 1, z) && hash(x, 2, z, seed) < 0.3) s.set(x, left, z, Part.LEAF);
         }
      } else {
         s.box(1, top, z0, w - 1, top, z1, Part.WALL);
      }
   }

   private static void balustrade(FormSketch s, int x0, int x1, int y, int z) {
      for (int x = x0; x <= x1; x++) {
         boolean post = (x - x0) % 4 == 0 || x == x1;
         s.set(x, y, z, post ? Part.TRIM : Part.FENCE);
         if (post) s.set(x, y + 1, z, Part.TRIM, SLAB);
      }
   }

   static void arcade(FormSketch s, int v) {
      int rail = v == 0 ? 2 : 0, tiers = v == 1 || v == 2 && s.h >= 16 ? 2 : 1, body = s.h - rail - 1, y0 = 0, z0 = s.l >= 3 ? 1 : 0, z1 = s.l - 1 - z0;
      s.box(0, 0, z0, s.w - 1, body, z1, Part.WALL);
      for (int tier = 0; tier < tiers; tier++) {
         int y1 = tiers == 1 ? body : tier == 0 ? (int)(body * (v == 2 ? 0.66 : 0.52)) : body;
         int bay = Math.max(5, Math.min(s.w, (int)((y1 - y0) * (v == 2 && tier == 1 ? 1.3 : 0.75)) + 1)), bays = Math.max(1, (s.w - 1) / bay);
         for (int b = 0; b < bays; b++) {
            int a = b * (s.w - 1) / bays, c = (b + 1) * (s.w - 1) / bays;
            cut(s, v == 3 ? 1 : 0, a + 1 + (bay > 8 ? 1 : 0), c - 1 - (bay > 8 ? 1 : 0), y0 + (tier > 0 ? 1 : 0), y1 - 2, z0, z1);
            for (int z : new int[]{0, s.l - 1}) for (int y = y0; y < y1; y++) {
               s.set(a, y, z, y == y0 ? Part.TRIM : Part.WALL);
               s.set(c, y, z, y == y0 ? Part.TRIM : Part.WALL);
            }
         }
         for (int x = 0; x < s.w; x++) {
            for (int z = z0; z <= z1; z++) s.set(x, y1, z, Part.TRIM);
            s.set(x, y1, 0, Part.TRIM, SOUTH + UPSIDE);
            s.set(x, y1, s.l - 1, Part.TRIM, NORTH + UPSIDE);
         }
         y0 = y1;
      }
      if (v == 0) {
         balustrade(s, 0, s.w - 1, body + 1, 0);
         balustrade(s, 0, s.w - 1, body + 1, s.l - 1);
      } else if (v == 2 && s.l >= 5) {
         s.box(0, body, 2, s.w - 1, body, s.l - 3, Part.WATER);
      }
   }

   /** A column with base and capital; radius 0 is one block thick. */
   private static void column(FormSketch s, double cx, double cz, double r, int y0, int y1, Part shaft) {
      if (r < 0.7) {
         s.box((int)cx, y0, (int)cz, (int)cx, y1, (int)cz, shaft);
         s.set((int)cx, y0, (int)cz, Part.TRIM);
         s.set((int)cx, y1, (int)cz, Part.TRIM);
      } else {
         s.round(cx, cz, r, 0, y0, y1, shaft);
         s.round(cx, cz, r + 0.8, 0, y0, y0, Part.TRIM);
         s.round(cx, cz, r + 0.8, 0, y1, y1, Part.TRIM);
      }
   }

   static void column(FormSketch s, int v, int seed) {
      int top = s.h - 1;
      if (v == 6) {
         obelisk(s);
         return;
      }
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz), r = Math.max(0.6, half * 0.62);
      int base = Math.max(1, s.h / 10), cap = Math.max(1, s.h / 7);
      if (v == 3) s.box((int)Math.ceil(cx - r), 0, (int)Math.ceil(cz - r), (int)(cx + r), top, (int)(cz + r), Part.WALL);
      else s.fill((x, y, z) -> {
         double a = x - cx, c = z - cz, d = Math.hypot(a, c), angle = Math.atan2(c, a), swell = r * (1 - 0.14 * y / s.h);
         if (v == 2) return d <= r * 0.72 || Math.hypot(a - Math.cos(y * 0.45) * r * 0.62, c - Math.sin(y * 0.45) * r * 0.62) <= r * 0.6 ? Part.WALL
            : Math.hypot(a + Math.cos(y * 0.45) * r * 0.62, c + Math.sin(y * 0.45) * r * 0.62) <= r * 0.6 ? Part.TRIM : null;
         return d <= swell + 0.3 && !(r >= 2.5 && v < 2 && d > swell - 0.7 && Math.cos(angle * 8) < -0.45) ? Part.WALL : null;
      });
      if (v == 3 && r >= 2) for (int y = base + 1; y < top - cap; y++) for (int i = -1; i <= 1; i++) {
         boolean end = y == base + 1 || y == top - cap - 1;
         Part part = end || i != 0 ? Part.TRIM : (y - base) % 5 == 3 ? Part.LIGHT : Part.WALL;
         s.set(cx + i * 0.99, y, Math.ceil(cz - r), part);
         s.set(cx + i * 0.99, y, Math.floor(cz + r), part);
         s.set(Math.ceil(cx - r), y, cz + i * 0.99, part);
         s.set(Math.floor(cx + r), y, cz + i * 0.99, part);
      }
      for (int i = 0; i < base; i++) {
         double e = half - i * 0.8;
         for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) if (Math.abs(x - cx) <= e && Math.abs(z - cz) <= e) s.set(x, i, z, Part.TRIM);
      }
      if (v != 4) {
         for (int i = 0; i < cap; i++) {
            double e = half - i;
            for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
               double ax = Math.abs(x - cx), az = Math.abs(z - cz);
               if (Math.max(ax, az) > e || v == 1 && i > 0 && Math.min(ax, az) < e * 0.3 && Math.max(ax, az) > e - 0.6) continue;
               boolean rim = i > 0 && Math.max(ax, az) > e - 1;
               s.set(x, top - i, z, Part.TRIM, !rim ? 0 : ax >= az ? (x < cx ? EAST : WEST) + UPSIDE : (z < cz ? SOUTH : NORTH) + UPSIDE);
            }
         }
         if (v == 5) {
            s.round(cx, cz, Math.max(0.5, half * 0.6), 0, top, top, Part.LIGHT);
         }
      } else {
         s.fill((x, y, z) -> y > s.h * (0.55 + 0.4 * noise(x * 0.45, 1, z * 0.45, seed)) && y > base ? Part.AIR : null);
         for (int i = 0; i < s.w * s.l / 4; i++) {
            int x = (int)(hash(i, 1, 0, seed) * s.w), z = (int)(hash(i, 2, 0, seed) * s.l);
            s.add(x, base, z, hash(i, 3, 0, seed) < 0.4 ? Part.LEAF : Part.WALL, hash(i, 4, 0, seed) < 0.5 ? SLAB : 0);
         }
      }
   }

   private static void obelisk(FormSketch s) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz);
      int base = Math.max(1, s.h / 9), tip = Math.max(2, s.h / 6);
      for (int y = 0; y < s.h; y++) {
         int up = y - (s.h - tip);
         double r = y < base ? half - y : up < 0 ? half * (0.62 - 0.2 * y / s.h) : half * 0.42 * (1 - (double)up / Math.max(1, tip - 1));
         for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) <= Math.max(0.5, r)) s.set(x, y, z, y < base || up >= 0 ? Part.TRIM : Part.WALL);
      }
   }

   static void temple(FormSketch s, int v, int seed) {
      int top = s.h - 1;
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz);
      int steps = Math.max(1, Math.min(3, s.h / 6));
      if (v == 0) {
         for (int i = 0; i < steps; i++) s.round(cx, cz, half + 0.3 - i, 0, i, i, i == steps - 1 ? Part.FLOOR : Part.TRIM);
         int eave = steps + Math.max(2, (int)((s.h - steps) * 0.48)), count = Math.max(6, (int)(half * 1.3) / 2 * 2);
         double ring = half - steps - 0.4;
         for (int i = 0; i < count; i++) column(s, Math.round(cx + Math.cos(Math.PI * 2 * (i + 0.5) / count) * ring), Math.round(cz + Math.sin(Math.PI * 2 * (i + 0.5) / count) * ring), 0, steps, eave - 1, Part.WALL);
         s.round(cx, cz, ring + 1.1, 2.2, eave, eave, Part.TRIM);
         int rise = Math.max(1, top - eave - (s.h > 9 ? 2 : 0));
         for (int y = 0; y < rise; y++) {
            double r = (ring + 0.6) * Math.sqrt(1 - Math.pow((double)y / rise, 2)), in = y + 1 < rise ? (ring + 0.6) * Math.sqrt(1 - Math.pow((y + 1.0) / rise, 2)) : 0;
            s.round(cx, cz, r, Math.max(1.1, r - in + 0.7), eave + 1 + y, eave + 1 + y, Part.ROOF);
         }
         if (s.h > 9) for (int y = eave + rise + 1; y <= top; y++) s.set((int)cx, y, (int)cz, y == top ? Part.TRIM : Part.LIGHT);
      } else if (v == 1) {
         for (int i = 0; i < steps; i++) s.box(i, i, i, s.w - 1 - i, i, s.l - 1 - i, i == steps - 1 ? Part.FLOOR : Part.TRIM);
         int x0 = steps, x1 = s.w - 1 - steps, z0 = steps, z1 = s.l - 1 - steps, rise = Math.max(1, Math.min((x1 - x0) / 3, s.h / 3)), eave = top - rise - 1;
         int nx = Math.max(1, (x1 - x0) / 4), nz = Math.max(1, (z1 - z0) / 4);
         for (int i = 0; i <= nx; i++) for (int z : new int[]{z0, z1}) column(s, x0 + (x1 - x0) * i / nx, z, 0, steps, eave - 1, Part.WALL);
         for (int i = 0; i <= nz; i++) for (int x : new int[]{x0, x1}) column(s, x, z0 + (z1 - z0) * i / nz, 0, steps, eave - 1, Part.WALL);
         if (x1 - x0 >= 9 && z1 - z0 >= 9) {
            for (int y = steps; y < eave; y++) for (int z = z0 + 3; z <= z1 - 3; z++) for (int x = x0 + 3; x <= x1 - 3; x++) if (x == x0 + 3 || x == x1 - 3 || z == z0 + 3 || z == z1 - 3) s.set(x, y, z, Part.WALL);
            s.box(s.w / 2 - 1, steps, z1 - 3, s.w / 2 + 1, Math.min(eave - 1, steps + 3), z1 - 3, Part.AIR);
         }
         s.box(x0 - 1, eave, z0 - 1, x1 + 1, eave, z1 + 1, Part.TRIM);
         roof(s, x0 - 1, eave + 1, z0 - 1, x1 + 1, z1 + 1, rise, 1, Part.ROOF, Part.TRIM, t -> t);
         for (int z : new int[]{z0, z1}) for (int x = x0; x <= x1; x++) for (int y = eave + 1; y < eave + 1 + Math.min(x - x0, x1 - x) * rise / Math.max(1, (x1 - x0) / 2); y++) s.add(x, y, z, Part.WALL, 0);
      } else {
         // A circle of standing stones with lintels.
         int count = Math.max(6, (int)(half * 0.9)), high = Math.max(3, top - 1);
         for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count, b = Math.PI * 2 * (i + 1) / count, r = half - 1;
            boolean fallen = hash(i, 0, 0, seed) < 0.2;
            for (double t : new double[]{0.18, 0.62}) {
               double q = a + (b - a) * t;
               int y1 = fallen ? (int)(high * hash(i, (int)(t * 10), 1, seed) * 0.7) : high - 1;
               for (int y = 0; y <= y1; y++) for (int k = 0; k < 2; k++) s.set(cx + Math.cos(q) * (r - k), y, cz + Math.sin(q) * (r - k), Part.ROCK);
            }
            if (!fallen) for (int k = 0; k < 2; k++) s.line(cx + Math.cos(a + (b - a) * 0.08) * (r - k), high, cz + Math.sin(a + (b - a) * 0.08) * (r - k), cx + Math.cos(a + (b - a) * 0.76) * (r - k), high, cz + Math.sin(a + (b - a) * 0.76) * (r - k), 0, Part.ROCK);
         }
         s.box((int)cx - 1, 0, (int)cz - 1, (int)cx + 1, 0, (int)cz + 1, Part.ROCK);
         s.set((int)cx, 1, (int)cz, Part.LIGHT);
      }
   }

   // ---- bridges, stairs, tunnels

   static void bridge(FormSketch s, int v) {
      int w = s.w - 1, l = s.l - 1, deck = Math.max(1, s.h - 1 - (v == 2 ? (int)(s.h * 0.6) : v == 4 ? Math.max(3, s.h / 2) : 3));
      double cx = w / 2.0;
      for (int x = 0; x <= w; x++) {
         double u = (x - cx) / Math.max(1, cx);
         int y = v == 3 ? (int)Math.round((s.h - 3) * (1 - u * u)) : v == 0 ? deck - (int)Math.round(Math.min(3, deck / 3) * u * u) : deck;
         double nextU = (x + 1 - cx) / Math.max(1, cx), lastU = (x - 1 - cx) / Math.max(1, cx);
         int next = v == 3 ? (int)Math.round((s.h - 3) * (1 - nextU * nextU)) : y, last = v == 3 ? (int)Math.round((s.h - 3) * (1 - lastU * lastU)) : y;
         for (int z = 0; z <= l; z++) {
            boolean side = z == 0 || z == l;
            if (v == 0) {
               s.box(x, 0, z, x, y - 1, z, Part.WALL);
               s.set(x, y, z, side ? Part.TRIM : Part.FLOOR);
               if (side) s.set(x, y + 1, z, x % 8 == 0 ? Part.TRIM : Part.WALL);
               if (side && x % 8 == 0) s.set(x, y + 2, z, Part.LIGHT);
            } else if (v == 3) {
               for (int d = Math.min(y, Math.max(0, Math.min(next, last))); d <= y; d++) s.set(x, d, z, side ? Part.BEAM : Part.FLOOR);
               if (!side && x > 0 && x < w && next != last && (last < y || next < y)) s.set(x, y, z, Part.FLOOR, last < y ? EAST : WEST);
               if (side) {
                  s.set(x, y + 1, z, x % 5 == 0 || x == w ? Part.BEAM : Part.FENCE);
                  if (x % 5 == 0 || x == w) s.set(x, y + 2, z, Part.LIGHT);
               }
            } else {
               s.set(x, y, z, side ? Part.BEAM : Part.FLOOR);
               if (side && v != 4) s.set(x, y + 1, z, Part.FENCE);
            }
         }
      }
      if (v == 0) {
         int bays = Math.max(1, (int)Math.round(s.w / Math.max(6.0, deck * 1.9)));
         for (int b = 0; b < bays; b++) cut(s, 0, b * s.w / bays + 2, (b + 1) * s.w / bays - 1 - (b == bays - 1 ? 1 : 0), 0, Math.max(1, deck - 2 - Math.min(3, deck / 3) * (bays > 1 && (b == 0 || b == bays - 1) ? 1 : 0)), 0, l);
      } else if (v == 1) {
         for (int x = 0; x <= w; x += Math.max(4, Math.min(8, w / 5))) {
            for (int z : new int[]{0, l}) for (int y = 0; y <= deck + 2; y++) s.set(x, y, z, y == deck + 2 ? Part.LIGHT : Part.LOG);
            if (deck > 2) s.line(x, 0, 0, x, deck - 1, l, 0, Part.BEAM);
            if (deck > 2) s.line(x, deck - 1, 0, x, 0, l, 0, Part.BEAM);
            for (int z = 0; z <= l; z++) s.set(x, deck - 1, z, Part.LOG, LOG_Z);
         }
      } else if (v == 2) {
         int a = Math.max(1, w / 5), b = w - a, top = s.h - 1;
         for (int x : new int[]{a, b}) {
            for (int z : new int[]{0, l}) for (int y = 0; y <= top; y++) for (int d = 0; d <= (s.w > 24 ? 1 : 0); d++) s.set(x + (x == a ? d : -d), y, z, y % 6 == 5 ? Part.TRIM : Part.WALL);
            for (int y : new int[]{top - 1, Math.min(top, deck + 5)}) s.box(x, y, 0, x, y, l, Part.TRIM);
         }
         for (int z : new int[]{0, l}) for (int x = 0; x <= w; x++) {
            double t = x < a ? (double)x / a : x > b ? (double)(w - x) / (w - b) : Math.pow(2.0 * (x - a) / Math.max(1, b - a) - 1, 2);
            int y = deck + 2 + (int)Math.round((top - 1 - deck - 2) * (x < a || x > b ? t * t * 0.4 + t * 0.6 : t));
            s.set(x, y, z, Part.BEAM);
            if (x % 3 == 0) for (int d = deck + 1; d < y; d++) s.add(x, d, z, Part.FENCE, 0);
         }
      } else if (v == 4) {
         int high = s.h - 1 - deck, bay = Math.max(2, high);
         for (int z : new int[]{0, l}) {
            for (int x = 0; x <= w; x++) if (x >= Math.min(bay, w / 3) && x <= w - Math.min(bay, w / 3)) s.set(x, s.h - 1, z, Part.BEAM);
            int count = Math.max(2, Math.round((float)w / bay)), n = count + count % 2;
            for (int i = 0; i < n; i++) s.line((double)w * i / n, i % 2 == 0 ? deck : s.h - 1, z, (double)w * (i + 1) / n, i % 2 == 0 ? s.h - 1 : deck, z, 0, Part.BEAM);
            for (int i = 1; i < n; i += 2) s.line((double)w * i / n, deck, z, (double)w * i / n, s.h - 1, z, 0, Part.BEAM);
            for (int i = 1; i < n; i += 2) s.box((int)Math.round((double)w * i / n), s.h - 1, 0, (int)Math.round((double)w * i / n), s.h - 1, l, Part.BEAM);
         }
         for (int x : new int[]{Math.min(2, w), Math.max(0, w - 2)}) s.box(x, 0, 0, x, deck - 1, l, Part.WALL);
      }
   }

   static void stairs(FormSketch s, int v) {
      int w = s.w - 1, l = s.l - 1, top = s.h - 1;
      double cx = w / 2.0;
      if (v == 2 || v == 3) {
         // Round or three-sided steps around a landing at the back.
         for (int y = 0; y <= top; y++) for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
            double in = (double)y / Math.max(1, s.h) * 0.72, a = Math.abs(x - cx) / (cx + 0.5), c = (double)z / (l + 0.5);
            double d = v == 2 ? Math.hypot(a, c) : Math.max(a, c);
            if (d > 1 - in) continue;
            boolean edge = v == 3 && y < top && d > 1 - in - 1.0 / Math.max(cx, l) * 1.01;
            int side = a >= c ? x < cx ? EAST : WEST : NORTH;
            s.set(x, y, z, y == top ? Part.FLOOR : Part.TRIM, edge ? side : 0);
         }
         return;
      }
      int cheek = s.w >= 7 ? Math.max(1, s.w / 12) : 0;
      if (v == 0) {
         flight(s, cheek, w - cheek, 0, top, l, l + 1);
         for (int z = 0; z <= l; z++) for (int side = 0; side < 2; side++) for (int c = 0; c < cheek; c++) {
            int x = side == 0 ? c : w - c, y = Math.min(top - 1, (l - z) * s.h / Math.max(1, Math.max(l, top)) + 1);
            s.box(x, 0, z, x, y - 1, z, Part.WALL);
            s.set(x, y, z, Part.TRIM);
            if (z % 5 == l % 5 && c == 0) s.set(x, y + 1, z, Part.LIGHT);
         }
         return;
      }
      // Imperial staircase: one flight to a landing, then two along the back wall.
      int landing = Math.max(1, top / 2), deep = Math.max(2, s.l / 4), road = Math.max(2, s.w / 4), run = l - deep;
      int m0 = (int)Math.ceil(cx - road / 2.0), m1 = (int)Math.floor(cx + road / 2.0);
      s.box(m0, 0, 0, m1, landing, deep - 1, Part.WALL);
      s.box(m0, landing, 0, m1, landing, deep - 1, Part.FLOOR);
      for (int i = 0; i <= run; i++) {
         int z = l - i, y = Math.min(landing, i * (landing + 1) / Math.max(1, Math.min(run + 1, landing + 1)));
         for (int x = m0; x <= m1; x++) {
            s.box(x, 0, z, x, y, z, Part.WALL);
            s.set(x, y, z, y == landing && i > landing ? Part.FLOOR : Part.TRIM, i <= landing ? NORTH : 0);
         }
         for (int x : new int[]{m0 - 1, m1 + 1}) {
            s.box(x, 0, z, x, y, z, Part.WALL);
            s.set(x, y + 1, z, Part.FENCE);
         }
      }
      for (int side = -1; side <= 1; side += 2) for (int i = 0; ; i++) {
         int x = side < 0 ? m0 - 1 - i : m1 + 1 + i, y = Math.min(top - 1, landing + 1 + i);
         if (x < 0 || x > w) break;
         for (int z = 0; z < deep; z++) {
            s.box(x, 0, z, x, y - 1, z, Part.WALL);
            s.set(x, y, z, y == landing + 1 + i ? Part.TRIM : Part.FLOOR, y == landing + 1 + i ? side < 0 ? WEST : EAST : 0);
         }
         s.set(x, y + 1, deep - 1, i % 4 == 0 ? Part.TRIM : Part.FENCE);
      }
      for (int x = m0 - 1; x <= m1 + 1; x++) s.add(x, landing + 1, 0, Part.FENCE, 0);
   }

   /** A straight flight that rises towards z = 0, with a landing when there is room. */
   private static void flight(FormSketch s, int x0, int x1, int y0, int y1, int z1, int run) {
      for (int i = 0; i < run; i++) {
         int y = y0 + (int)((long)i * (y1 - y0 + 1) / Math.max(run, y1 - y0 + 1)), before = i == 0 ? y0 - 1 : y0 + (int)((long)(i - 1) * (y1 - y0 + 1) / Math.max(run, y1 - y0 + 1));
         if (run > y1 - y0 + 1) {
            y = Math.min(y1, y0 + i);
            before = i == 0 ? y0 - 1 : Math.min(y1, y0 + i - 1);
         }
         for (int x = x0; x <= x1; x++) {
            s.box(x, 0, z1 - i, x, y, z1 - i, Part.WALL);
            s.set(x, y, z1 - i, y > before ? Part.TRIM : Part.FLOOR, y > before ? NORTH : 0);
         }
      }
   }

   static void spiral(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz) + 0.3, r = v == 3 ? half - 1 : half, step = Math.min(Math.PI / 4, 1.35 / Math.max(1, r * 0.72)), core = v == 3 ? 0 : Math.max(0.6, half * 0.17);
      int arms = v == 2 ? 2 : 1;
      s.fill((x, y, z) -> {
         double a = x - cx, c = z - cz, d = Math.hypot(a, c), angle = Math.atan2(c, a) * (v == 1 ? -1 : 1);
         if (d <= core) return Part.WALL;
         if (v == 3 && d <= half && d > r - 0.1) return s.h - y > 2 && y > 3 && y % 5 < 2 && Math.abs(Math.sin(angle * 2)) * d < 0.8 ? Part.GLASS : y < 3 && c > 0 && Math.abs(a) < 1.2 ? null : Part.WALL;
         if (d > r) return null;
         for (int arm = 0; arm < arms; arm++) {
            double turn = angle - y * step - Math.PI * 2 * arm / arms;
            turn -= Math.PI * 2 * Math.floor(turn / (Math.PI * 2));
            if (turn < step) return d > r - 1.1 ? Part.TRIM : v == 3 && d < r * 0.3 ? null : Part.FLOOR;
            if (v != 3 && turn > Math.PI * 2 - step && d > r - 1.1 && y > 0) return Part.FENCE;
         }
         return null;
      });
   }

   static void tunnel(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, half = s.w / 2.0;
      int top = s.h - 1;
      s.fill((x, y, z) -> {
         double u = (x - cx) / half, side = Math.abs(u);
         boolean ring = z % 5 == 0, inside, shell;
         if (v == 0) {
            double b = (y - top / 2.0) / (s.h / 2.0), d = Math.hypot(u, b), edge = 2.05 / Math.min(s.w, s.h);
            if (d > 1) return null;
            shell = d > 1 - edge;
            if (!shell && b < -0.5) return side < 0.12 ? Part.TRIM : Part.FLOOR;
         } else if (v == 1) {
            double curve = Math.max(1, Math.min(top - 1, half)), up = (y - (top + 0.4 - curve)) / curve;
            inside = up <= 0 || Math.hypot(u, up) <= 1;
            if (!inside) return null;
            shell = y == 0 || side > 1 - 2.05 / s.w || up > 0 && Math.hypot(u, up) > 1 - 1.05 / Math.min(half, curve);
            if (y == 0 && side < 1 - 2.05 / s.w) return Part.FLOOR;
         } else {
            // A mine: rough rock with timber frames.
            boolean edge = x == 0 || x == s.w - 1 || y == top;
            if (y == 0) return Part.SOIL;
            if (edge) return Part.ROCK;
            return ring && (x == 1 || x == s.w - 2) ? Part.LOG : ring && y == top - 1 ? x == (int)cx && top > 3 ? Part.LIGHT : Part.BEAM : null;
         }
         if (!shell) return null;
         return ring ? Part.TRIM : z % 5 == 2 && side < 0.1 + 0.5 / s.w && y > top / 2 ? Part.LIGHT : Part.WALL;
      });
   }

   // ---- towers and walls

   /** Battlements on a round or square top. */
   private static void crown(FormSketch s, double cx, double cz, double r, int y, boolean square) {
      for (int z = (int)(cz - r - 1); z <= cz + r + 1; z++) for (int x = (int)(cx - r - 1); x <= cx + r + 1; x++) {
         double d = square ? Math.max(Math.abs(x - cx), Math.abs(z - cz)) : Math.hypot(x - cx, z - cz);
         if (d > r) continue;
         boolean rim = d > r - 1.05;
         s.set(x, y, z, rim ? Part.TRIM : Part.FLOOR);
         if (!rim) continue;
         s.set(x, y + 1, z, Part.WALL);
         int along = square ? Math.abs(x - cx) > Math.abs(z - cz) ? z - (int)cz : x - (int)cx : (int)Math.floor(Math.atan2(z - cz, x - cx) * r / 1.0);
         if (Math.floorMod(along, 3) != 1) s.set(x, y + 2, z, Part.WALL);
      }
   }

   static void tower(FormSketch s, int v) {
      int top = s.h - 1;
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz), r = Math.max(1.5, half - 1);
      if (v == 5) {
         pagoda(s);
         return;
      }
      if (v == 6) {
         mill(s);
         return;
      }
      boolean square = v == 1 || v == 4;
      int body = v <= 1 ? top - 3 : v == 3 ? top - Math.max(4, s.h / 6) : top - Math.max(3, (int)(s.h * (v == 2 ? 0.36 : 0.24)));
      s.fill((x, y, z) -> {
         double a = x - cx, c = z - cz, d = square ? Math.max(Math.abs(a), Math.abs(c)) : Math.hypot(a, c);
         double wall = v == 3 ? half - (half * 0.34) * y / body : y <= s.h / 14 ? r + 0.9 : r + 0.2;
         if (y > body || d > wall + 0.05) return null;
         boolean base = v != 3 && y <= s.h / 14;
         if (d <= wall - 1.1) return y == 0 || y == body || y % 6 == 0 && y < body - 2 ? Part.FLOOR : null;
         if (c > 0 && Math.abs(a) < 1.1 && y > 0 && y <= 3) return y == 3 && Math.abs(a) > 0.6 ? Part.TRIM : null;
         if (base) return Part.TRIM;
         if (v == 3) return (y * 5 / Math.max(1, body)) % 2 == 1 ? Part.CLOTH : Math.min(Math.abs(a), Math.abs(c)) < 0.6 && y % 7 == 5 ? Part.GLASS : Part.WALL;
         if (square && Math.abs(Math.abs(a) - Math.abs(c)) < 0.6) return Part.TRIM;
         if (Math.min(Math.abs(a), Math.abs(c)) < (half > 6 ? 1.1 : 0.6) && y % 6 >= 3 && y % 6 <= 4 && y < body - 1 && y > 5) return Part.GLASS;
         return y == body - 1 || y % 12 == 0 && v != 1 ? Part.TRIM : Part.WALL;
      });
      if (v <= 1) {
         crown(s, cx, cz, half + (square ? 0 : 0.3), body + 1, square);
         s.set((int)cx, body + 2, (int)cz, Part.LIGHT);
      } else if (v == 2) {
         int rise = top - body - 1;
         for (int y = 0; y <= rise; y++) {
            double q = (half + 0.4) * Math.pow(1 - (double)y / (rise + 1), 1.15), in = y < rise ? (half + 0.4) * Math.pow(1 - (y + 1.0) / (rise + 1), 1.15) : 0;
            s.round(cx, cz, Math.max(0.6, q), Math.max(1.2, q - in + 0.8), body + 1 + y, body + 1 + y, Part.ROOF);
         }
         s.set((int)cx, top, (int)cz, Part.TRIM);
      } else if (v == 3) {
         double q = half * 0.66;
         s.round(cx, cz, q + 1.6, 0, body, body, Part.TRIM);
         s.round(cx, cz, q + 1.6, 1.1, body + 1, body + 1, Part.FENCE);
         int lamp = top - Math.max(1, (top - body) / 3);
         s.round(cx, cz, q, 1.2, body + 1, lamp - 1, Part.GLASS);
         s.round(cx, cz, Math.max(0.6, q * 0.4), 0, body + 1, lamp - 1, Part.LIGHT);
         for (int y = lamp; y <= top; y++) s.round(cx, cz, Math.max(0.5, (q + 0.8) * (1 - (double)(y - lamp) / (top - lamp + 1))), 0, y, y, Part.ROOF);
      } else {
         // Clock faces under a steep roof.
         int face = body - (int)Math.max(3, r * 0.8) - 1;
         double dial = Math.max(1.4, Math.min(r - 1, face > 0 ? r * 0.62 : 1));
         int e0 = (int)Math.ceil(cx - r - 0.2), e1 = (int)Math.floor(cx + r + 0.2), f0 = (int)Math.ceil(cz - r - 0.2), f1 = (int)Math.floor(cz + r + 0.2);
         for (int d = -(int)dial - 1; d <= dial + 1; d++) for (int y = -(int)dial - 1; y <= dial + 1; y++) {
            double q = Math.hypot(d, y);
            if (q > dial + 0.5) continue;
            Part part = q > dial - 0.5 ? Part.TRIM : d == 0 && y >= 0 || y == 0 && d >= 0 && d <= dial * 0.6 ? Part.BEAM : Part.LIGHT;
            s.set((int)cx + d, face + y, f0, part);
            s.set((int)cx + d, face + y, f1, part);
            s.set(e0, face + y, (int)cz + d, part);
            s.set(e1, face + y, (int)cz + d, part);
         }
         roof(s, 0, body + 1, 0, s.w - 1, s.l - 1, top - body - 1, 3, Part.ROOF, Part.TRIM, t -> Math.pow(t, 1.3));
      }
   }

   private static void pagoda(FormSketch s) {
      int tiers = Math.max(2, Math.min(7, s.h / 7)), y0 = 0, small = Math.min(s.w, s.l);
      for (int i = 0; i < tiers; i++) {
         int y1 = (s.h - 2) * (i + 1) / tiers, in = (int)Math.round(i * small * 0.28 / tiers), wall = in + Math.max(1, small / 6), high = y1 - y0, eave = Math.max(1, high * 3 / 5);
         int x0 = wall, x1 = s.w - 1 - wall, z0 = wall, z1 = s.l - 1 - wall;
         for (int y = y0; y < y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) {
            boolean ex = x == x0 || x == x1, ez = z == z0 || z == z1;
            if (!ex && !ez) {
               if (y == y0) s.set(x, y, z, Part.FLOOR);
               continue;
            }
            boolean door = i == 0 && z == z1 && Math.abs(x - s.w / 2) <= 1 && y > y0 && y < y0 + 3;
            if (!door) s.set(x, y, z, ex && ez ? Part.BEAM : (ex ? z - z0 : x - x0) % 3 == 1 && y > y0 && y < y0 + eave - 1 ? Part.GLASS : Part.WALL);
         }
         curved(s, in, y0 + eave, in, s.w - 1 - in, s.l - 1 - in, Math.max(1, high - eave), i == tiers - 1 ? 99 : wall - in);
         for (int k = 0; k < 4; k++) s.set(k % 2 == 0 ? in + 1 : s.w - 2 - in, y0 + eave - 1, k < 2 ? in + 1 : s.l - 2 - in, Part.LIGHT);
         y0 = y1;
      }
      s.box(s.w / 2, y0, s.l / 2, s.w / 2, s.h - 1, s.l / 2, Part.TRIM);
   }

   private static void mill(FormSketch s) {
      double cx = (s.w - 1) / 2.0, blade = Math.min(s.w / 2.0 - 0.3, s.h * 0.42), cz = (s.l - 2) / 2.0;
      int hub = (int)(s.h - 1 - blade), body = Math.min(s.h - 2, hub + 1);
      double r0 = Math.max(1.5, Math.min(cz, cx * 0.75));
      for (int y = 0; y <= body; y++) {
         double r = r0 * (1 - 0.32 * y / Math.max(1, body));
         s.round(cx, cz, r, y == 0 || y % 6 == 0 ? 0 : 1.3, y, y, y < s.h / 7 ? Part.TRIM : y % 6 == 0 ? Part.FLOOR : Part.WALL);
         if (y % 6 == 3 && y > 4) for (int d = -1; d <= 1; d += 2) s.set(cx + d * Math.floor(r), y, cz, Part.GLASS);
      }
      int cap = Math.max(2, Math.min(s.h - 1 - body, (int)(r0 * 0.9)));
      for (int y = 0; y < cap; y++) s.round(cx, cz, Math.max(0.6, (r0 * 0.68 + 1.2) * (1 - (double)y / cap)), 0, body + 1 + y, body + 1 + y, Part.ROOF);
      for (int y = 1; y <= 2; y++) s.set((int)cx, y, (int)Math.round(cz + r0 * 0.98), Part.AIR);
      s.box((int)cx, hub, (int)cz, (int)cx, hub, s.l - 1, Part.BEAM);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 4 + k * Math.PI / 2, dx = Math.cos(a), dy = Math.sin(a);
         for (double t = 1; t <= blade; t += 0.4) {
            s.set(cx + dx * t, hub + dy * t, s.l - 1, Part.BEAM);
            if (t > blade * 0.25) for (double q = 0.8; q <= Math.max(1, blade * 0.22); q += 0.5) {
               int x = (int)Math.round(cx + dx * t - dy * q), y = (int)Math.round(hub + dy * t + dx * q);
               s.add(x, y, s.l - 1, Part.CLOTH, 0);
            }
         }
      }
   }

   static void twist(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz);
      int sides = v == 0 ? 4 : v == 1 ? 3 : 5;
      s.fill((x, y, z) -> {
         double turn = Math.PI * 0.75 * y / s.h, shrink = 1 - 0.18 * y / s.h, a = (x - cx) / half / shrink, c = (z - cz) / half / shrink;
         double d, corner = 9;
         if (v == 3) {
            double p = a * Math.cos(turn) + c * Math.sin(turn), q = -a * Math.sin(turn) + c * Math.cos(turn);
            d = Math.hypot(p, q / 0.62);
            corner = Math.abs(q) * half;
         } else {
            double step = Math.PI * 2 / sides, angle = Math.atan2(c, a) + turn, off = angle - step * Math.rint(angle / step);
            d = Math.hypot(a, c) * Math.cos(off) / Math.cos(Math.PI / sides);
            corner = (step / 2 - Math.abs(off)) * Math.hypot(a, c) * half;
         }
         if (d > 1.02) return Math.hypot(x - cx, z - cz) < 1 ? Part.WALL : null;
         boolean shell = d > 1 - 1.25 / half / shrink, plate = y % 4 == 0 || y == s.h - 1;
         if (plate) return shell ? Part.TRIM : Part.FLOOR;
         if (shell) return corner < 1.1 ? Part.BEAM : Part.GLASS;
         return Math.max(Math.abs(x - cx), Math.abs(z - cz)) <= Math.max(1, half / 5) && Math.max(Math.abs(x - cx), Math.abs(z - cz)) > Math.max(1, half / 5) - 1 ? Part.WALL : y % 4 == 3 && hash(x, y, z, 1) < 0.04 ? Part.LIGHT : null;
      });
   }

   static void wall(FormSketch s, int v, int seed) {
      int w = s.w - 1, l = s.l - 1, top = s.h - 1;
      if (v == 2) {
         int gate = s.w >= 15 ? Math.max(1, s.w / 12) : 0, mid = s.w / 2, z = l / 2;
         for (int x = 0; x <= w; x++) {
            int y1 = top - 1 - (int)(hash(x, 0, 0, seed) * 2.5);
            if (gate == 0 || Math.abs(x - mid) > gate) s.box(x, 0, z, x, y1, z, Part.LOG);
            if (x % 6 == 0 && z > 0 && Math.abs(x - mid) > gate + 1) s.line(x, y1 - 2, z - 1, x, 0, 0, 0, Part.LOG);
            if (l >= 4 && Math.abs(x - mid) > gate) s.set(x, top / 2, z - 1, Part.FLOOR, TOP_SLAB);
         }
         if (gate > 0) {
            for (int side = -1; side <= 1; side += 2) {
               s.box(mid + side * (gate + 1), 0, z, mid + side * (gate + 1), top, z, Part.BEAM);
               s.set(mid + side * (gate + 1), Math.min(top - 1, 3), Math.min(l, z + 1), Part.LIGHT);
            }
            s.box(mid - gate, Math.min(top, 4), z, mid + gate, Math.min(top, 5), z, Part.BEAM);
         }
         return;
      }
      if (v == 3) {
         int z = l / 2;
         for (int x = 0; x <= w; x++) {
            boolean post = x % 6 == 0 || x == w;
            int y1 = post ? Math.min(top, 3) : Math.min(top, 0);
            s.box(x, 0, z, x, y1, z, post ? Part.TRIM : Part.WALL);
            if (!post) for (int y = 1; y <= Math.min(top, 2); y++) s.set(x, y, z, Part.FENCE);
            else s.set(x, Math.min(top, 4), z, x % 12 == 0 ? Part.LIGHT : Part.TRIM, x % 12 == 0 ? 0 : SLAB);
         }
         return;
      }
      int walk = v == 1 ? Math.max(3, (int)(top * 0.62)) : Math.max(1, top - 3), z0 = l >= 6 ? 1 : 0, z1 = l - z0;
      s.box(0, 0, z0, w, walk, z1, Part.WALL);
      s.box(0, walk, z0, w, walk, z1, Part.FLOOR);
      for (int x = 0; x <= w; x++) for (int z : new int[]{z0, z1}) {
         s.set(x, walk, z, Part.TRIM);
         s.set(x, walk + 1, z, Part.WALL);
         if (x % 3 != 1) s.set(x, walk + 2, z, Part.WALL);
         s.set(x, 0, z == z0 ? 0 : l, Part.TRIM);
         if (v == 0 && x % 8 == 4) {
            int out = z == z0 ? 0 : l;
            for (int y = 0; y < walk - 1; y++) s.set(x, y, out, Part.TRIM);
            s.set(x, walk - 1, out, Part.TRIM, z == z0 ? SOUTH : NORTH);
         }
         if (v == 0 && x % 8 == 0) for (int y = walk / 2; y < walk / 2 + 2; y++) s.set(x, y, z, Part.GLASS);
         if (v == 0 && x % 8 == 0) s.set(x, walk + 3, z, Part.LIGHT);
      }
      if (v == 1) {
         double r = Math.max(1.5, Math.min(l / 2.0, s.w / 5.0)), cz = l / 2.0;
         int gate = Math.max(1, (int)(w / 2.0 - 2 * r - 1));
         for (int side = -1; side <= 1; side += 2) {
            double cx = w / 2.0 + side * (gate + r + 1);
            s.round(cx, cz, r - 0.3, 0, 0, top - 3, Part.WALL);
            s.round(cx, cz, r - 1.4, 0, 1, top - 4, Part.AIR);
            s.round(cx, cz, r + 0.2, 1, 0, 0, Part.TRIM);
            crown(s, cx, cz, r + 0.2, top - 2, false);
            for (int y = 4; y < top - 4; y += 4) for (int z : new int[]{(int)Math.round(cz - r + 0.3), (int)Math.round(cz + r - 0.3)}) s.set((int)cx, y, z, Part.GLASS);
         }
         int c0 = (int)Math.ceil(w / 2.0 - gate), c1 = (int)Math.floor(w / 2.0 + gate);
         cut(s, 0, c0, c1, 0, Math.max(2, walk - 2), 0, l);
         for (int x = c0; x <= c1; x++) for (int y = Math.max(1, walk - 2); y > walk / 2; y--) if (s.empty(x, y, l / 2)) s.set(x, y, l / 2, Part.FENCE);
      }
   }

   // ---- tents, garden, ship

   static void tent(FormSketch s, int v) {
      int top = s.h - 1, w = s.w - 1, l = s.l - 1;
      double cx = w / 2.0, cz = l / 2.0, half = Math.min(cx, cz);
      if (v == 0) {
         int wall = Math.max(1, s.h / 4), mast = Math.max(1, s.h / 7), rise = top - mast - wall;
         s.fill((x, y, z) -> {
            double a = (x - cx) / (cx + 0.3), c = (z - cz) / (cz + 0.3), d = Math.hypot(a, c), angle = Math.atan2(c, a);
            if (y > top - mast) return null;
            double t = y < wall ? 0 : (double)(y - wall) / Math.max(1, rise + 1), r = y < wall ? 0.93 : Math.pow(1 - t, 1.35), next = y < wall ? 0.93 : Math.pow(Math.max(0, 1 - (double)(y + 1 - wall) / Math.max(1, rise + 1)), 1.35);
            if (d > r || d < Math.min(r - 1.25 / half, next - 0.25 / half)) return null;
            if (y < wall - 1 + (wall < 3 ? 1 : 0) && c > 0 && Math.abs(x - cx) < 1.6) return null;
            return y == wall ? Part.THIRD : (int)Math.floor((angle / Math.PI + 1) * 8) % 2 == 0 ? Part.CLOTH : Part.STRIPE;
         });
         for (int y = 0; y <= top; y++) s.add((int)cx, y, (int)cz, Part.BEAM, 0);
         if (mast >= 2) s.box((int)cx + 1, top - 1, (int)cz, Math.min(w, (int)cx + 3), top, (int)cz, Part.THIRD);
      } else if (v == 1) {
         int wall = Math.max(2, s.h * 2 / 5), rise = Math.max(1, top - wall - 1);
         for (int y = 0; y < wall; y++) for (int z = 1; z < l; z++) for (int x = 1; x < w; x++) {
            boolean ex = x == 1 || x == w - 1, ez = z == 1 || z == l - 1;
            if (!ex && !ez || z == l - 1 && Math.abs(x - cx) < Math.max(1.1, half / 3)) continue;
            s.set(x, y, z, ex && ez ? Part.BEAM : (x + z) % 4 < 2 ? Part.CLOTH : Part.STRIPE);
         }
         for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) if ((x == 0 || z == 0 || x == w || z == l) && (x + z) % 2 == 0) s.set(x, wall - 1, z, Part.THIRD);
         int n = Math.min(w, l) / 2;
         for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
            int d = Math.min(Math.min(x, w - x), Math.min(z, l - z)), y = level(d, n, rise, t -> Math.pow(t, 1.4)), next = d >= n ? y + 1 : level(d + 1, n, rise, t -> Math.pow(t, 1.4));
            boolean across = Math.min(x, w - x) < Math.min(z, l - z);
            for (int up = y; up < Math.max(y + 1, next); up++) s.set(x, wall + up, z, d == 0 ? Part.THIRD : (across ? z : x) % 4 < 2 ? Part.CLOTH : Part.STRIPE);
         }
         s.set((int)cx, top, (int)cz, Part.LIGHT);
      } else if (v == 2) {
         for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
            int d = Math.min(x, w - x), y = (int)Math.round(d * (top - 1) / Math.max(1.0, cx)), next = d + 1 > cx ? y + 1 : (int)Math.round((d + 1) * (top - 1) / Math.max(1.0, cx));
            for (int up = y; up < Math.max(y + 1, next); up++) {
               s.set(x, up, z, z == 0 || z == l ? Part.STRIPE : Part.CLOTH);
               if (z == 1) for (int k = 0; k < up; k++) s.set(x, k, z, Part.CLOTH);
            }
         }
         for (int z : new int[]{0, l}) for (int y = 0; y <= top; y++) if (z == 0 || y >= top - 1) s.set((int)cx, y, z, Part.BEAM);
         for (int z = 0; z <= l; z++) s.set((int)cx, top, z, Part.BEAM);
         if (l > 4) s.set((int)cx, Math.max(1, top - 2), l / 2, Part.LIGHT);
      } else {
         // A shade sail stretched between two high and two low posts.
         double low = top * 0.45;
         s.fill((x, y, z) -> {
            double a = x / (double)w, c = z / (double)l, sag = 1 - 0.32 * 4 * a * (1 - a), sag2 = 1 - 0.32 * 4 * c * (1 - c);
            double e = Math.abs(c - 0.5) * 2, f = Math.abs(a - 0.5) * 2;
            if (e > sag + 0.06 || f > sag2 + 0.06) return null;
            double high = low + (top - 1 - low) * (a * c + (1 - a) * (1 - c));
            return y == (int)Math.round(high) ? (x + z) / 3 % 2 == 0 ? Part.CLOTH : Part.STRIPE : null;
         });
         for (int k = 0; k < 4; k++) {
            int y1 = k == 0 || k == 3 ? top : (int)Math.round(low) + 1;
            s.box(k % 2 == 0 ? 0 : w, 0, k < 2 ? 0 : l, k % 2 == 0 ? 0 : w, y1, k < 2 ? 0 : l, Part.BEAM);
         }
      }
   }

   static void fountain(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz) + 0.3;
      int top = s.h - 1, x = (int)cx, z = (int)cz;
      if (v == 3) {
         // Cascade: pools that spill one into the next.
         int steps = Math.max(2, Math.min(5, s.h / 2)), deep = s.l / steps;
         for (int i = 0; i < steps; i++) {
            int y = (steps - 1 - i) * (top - 1) / Math.max(1, steps - 1), z0 = i * deep, z1 = i == steps - 1 ? s.l - 1 : z0 + deep - 1, in = Math.max(0, (steps - 1 - i) * s.w / (steps * 4));
            s.box(in, 0, z0, s.w - 1 - in, y, z1, Part.WALL);
            for (int a = in; a < s.w - in; a++) for (int c = z0; c <= z1; c++) {
               boolean rim = a == in || a == s.w - 1 - in || c == z1 || c == z0 && i == 0;
               s.set(a, y + 1, c, rim ? Math.abs(a - cx) < Math.max(1, s.w / 8.0) && c == z1 && i < steps - 1 ? Part.WATER : Part.TRIM : Part.WATER);
            }
            if (i < steps - 1) for (int a = 0; a < s.w; a++) if (Math.abs(a - cx) < Math.max(1, s.w / 8.0)) for (int d = (steps - 2 - i) * (top - 1) / Math.max(1, steps - 1) + 2; d <= y + 1; d++) s.set(a, d, z1 + 1, Part.WATER);
         }
         return;
      }
      int rim = Math.max(1, s.h / 6);
      s.fill((a, y, c) -> {
         double d = v == 2 ? Math.max(Math.abs(a - cx) / (cx + 0.3), Math.abs(c - cz) / (cz + 0.3)) * half : Math.hypot(a - cx, c - cz);
         if (d > half || y > rim) return null;
         return d > half - 1.1 ? y == rim ? Part.TRIM : Part.WALL : y == 0 ? Part.FLOOR : Part.WATER;
      });
      int bowls = v == 1 && s.h >= 9 ? 2 : 1;
      s.box(x, 1, z, x, top - 1, z, Part.TRIM);
      for (int b = 0; b < bowls; b++) {
         int y = rim + (top - 1 - rim) * (b + 1) / bowls;
         double r = half * (b == 0 && bowls == 2 ? 0.56 : bowls == 2 ? 0.32 : 0.46);
         s.round(cx, cz, r - 0.8, 0, y - 1, y - 1, Part.WALL);
         s.round(cx, cz, r, 0, y, y, Part.TRIM);
         s.round(cx, cz, Math.max(0.5, r - 1), 0, y, y, Part.WATER);
         for (int k = 0; k < 4; k++) {
            int dx = k == 0 ? 1 : k == 1 ? -1 : 0, dz = k == 2 ? 1 : k == 3 ? -1 : 0, e = (int)Math.floor(r);
            s.set(x + dx * e, y, z + dz * e, Part.WATER);
            for (int d = y; d > 0; d--) s.add(x + dx * (e + 1), d, z + dz * (e + 1), Part.WATER, 0);
         }
      }
      s.box(x, rim + 1, z, x, top - 1, z, Part.TRIM);
      s.set(x, top, z, Part.WATER);
      if (v == 2) for (int k = 0; k < 4; k++) {
         int a = k % 2 == 0 ? 0 : s.w - 1, c = k < 2 ? 0 : s.l - 1;
         s.box(a, 0, c, a, rim + 1, c, Part.TRIM);
         s.set(a, rim + 2, c, Part.LIGHT);
      }
   }

   static void gazebo(FormSketch s, int v) {
      double cx = (s.w - 1) / 2.0, cz = (s.l - 1) / 2.0, half = Math.min(cx, cz);
      int top = s.h - 1, w = s.w - 1, l = s.l - 1, eave = Math.max(2, top - Math.max(2, (int)(s.h * 0.4)));
      if (v == 0) {
         s.round(cx, cz, half + 0.3, 0, 0, 0, Part.TRIM);
         s.round(cx, cz, half - 0.8, 0, 0, 0, Part.FLOOR);
         for (int i = 0; i < 8; i++) {
            double a = Math.PI / 8 + i * Math.PI / 4;
            s.box((int)Math.round(cx + Math.cos(a) * (half - 0.8)), 1, (int)Math.round(cz + Math.sin(a) * (half - 0.8)), (int)Math.round(cx + Math.cos(a) * (half - 0.8)), eave - 1, (int)Math.round(cz + Math.sin(a) * (half - 0.8)), Part.TRIM);
         }
         for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
            double d = Math.hypot(x - cx, z - cz);
            if (d <= half - 0.2 && d > half - 1.3 && !(z > cz && Math.abs(x - cx) < 1.6)) s.add(x, 1, z, Part.FENCE, 0);
         }
         s.round(cx, cz, half + 0.3, 1.4, eave, eave, Part.WALL);
         int rise = Math.max(1, top - eave - 1);
         for (int y = 0; y <= rise; y++) {
            double r = (half + 0.3) * Math.pow(1 - (double)y / (rise + 1), 0.75), in = (half + 0.3) * Math.pow(Math.max(0, 1 - (y + 1.0) / (rise + 1)), 0.75);
            s.round(cx, cz, Math.max(0.6, r), Math.max(1.1, r - in + 0.6), eave + 1 + y, eave + 1 + y, Part.ROOF);
         }
      } else {
         s.box(1, 0, 1, w - 1, 0, l - 1, Part.FLOOR);
         for (int z = 1; z < l; z++) for (int x = 1; x < w; x++) {
            boolean ex = x == 1 || x == w - 1, ez = z == 1 || z == l - 1;
            if (!ex && !ez) continue;
            boolean post = ex && ez || s.w > 10 && (ez && (x == w / 3 || x == w - w / 3) || ex && (z == l / 3 || z == l - l / 3));
            if (post) s.box(x, 1, z, x, eave - 1, z, Part.BEAM);
            else if (!(z == l - 1 && Math.abs(x - cx) < Math.max(1.1, w / 6.0))) s.set(x, 1, z, Part.FENCE);
            s.set(x, eave - 1, z, post ? Part.BEAM : v == 2 ? Part.TRIM : Part.BEAM);
         }
         if (v == 1) hip(s, 0, eave, 0, w, l, Math.max(1, top - eave), Part.ROOF);
         else {
            curved(s, 0, eave, 0, w, l, Math.max(1, top - eave - 1), 99);
            for (int k = 0; k < 4; k++) s.set(k % 2 == 0 ? 0 : w, eave - 1, k < 2 ? 0 : l, Part.LIGHT);
         }
         s.set((int)cx, eave - 1, (int)cz, Part.LIGHT);
         if (v == 2) s.set((int)cx, top, (int)cz, Part.TRIM);
      }
   }

   static void maze(FormSketch s, int v, Random random) {
      int cols = Math.max(1, (s.w - 1) / 2), rows = Math.max(1, (s.l - 1) / 2), w = cols * 2, l = rows * 2, high = Math.min(s.h - 1, v == 1 ? 3 : 4);
      boolean[][] open = new boolean[w + 1][l + 1];
      ArrayDeque<int[]> path = new ArrayDeque<>();
      path.push(new int[]{1, 1});
      open[1][1] = true;
      while (!path.isEmpty()) {
         int[] at = path.peek(), next = null;
         int start = random.nextInt(4);
         for (int k = 0; k < 4 && next == null; k++) {
            int d = (start + k) % 4, x = at[0] + (d == 0 ? 2 : d == 1 ? -2 : 0), z = at[1] + (d == 2 ? 2 : d == 3 ? -2 : 0);
            if (x > 0 && z > 0 && x < w && z < l && !open[x][z]) next = new int[]{x, z};
         }
         if (next == null) {
            path.pop();
         } else {
            open[(at[0] + next[0]) / 2][(at[1] + next[1]) / 2] = open[next[0]][next[1]] = true;
            path.push(next);
         }
      }
      open[1][0] = open[w - 1][l] = true;
      int court = v == 2 && w >= 16 && l >= 16 ? 3 : 0;
      Part wall = v == 1 ? Part.LEAF : Part.WALL;
      for (int z = 0; z <= l; z++) for (int x = 0; x <= w; x++) {
         boolean yard = court > 0 && Math.abs(x - w / 2) <= court && Math.abs(z - l / 2) <= court;
         s.set(x, 0, z, v == 1 ? open[x][z] || yard ? Part.SAND : Part.SOIL : Part.FLOOR);
         if (open[x][z] || yard) continue;
         boolean post = x % 2 == 0 && z % 2 == 0;
         for (int y = 1; y <= high; y++) s.set(x, y, z, v == 1 ? hash(x, y, z, 7) < 0.05 ? Part.FLOWER : wall : y == high || v == 2 && post ? Part.TRIM : wall);
         if (post && x % 6 == 0 && z % 6 == 0) s.set(x, Math.min(s.h - 1, high + 1), z, Part.LIGHT);
      }
      if (court > 0) {
         int x = w / 2, z = l / 2;
         s.round(x, z, 2.2, 0, 1, 1, Part.TRIM);
         s.round(x, z, 1.2, 0, 1, 1, Part.WATER);
         s.box(x, 1, z, x, Math.min(s.h - 1, 3), z, Part.TRIM);
         s.set(x, Math.min(s.h - 1, 4), z, Part.LIGHT);
      }
   }

   static void ship(FormSketch s, int v) {
      double cz = (s.l - 1) / 2.0;
      int w = s.w - 1, hull = Math.max(2, (int)(s.h * (v == 0 ? 0.24 : 0.45))), top = s.h - 1;
      for (int x = 0; x <= w; x++) {
         double t = (double)x / w, wide = (t < 0.18 ? 0.72 + 0.28 * t / 0.18 : t > 0.62 ? Math.sqrt(Math.max(0, 1 - Math.pow((t - 0.62) / 0.34, 2))) : 1) * (cz + 0.45);
         int rail = hull + (v == 0 ? t < 0.24 ? Math.max(2, s.h / 9) : t > 0.8 ? Math.max(1, s.h / 14) : 0 : 0);
         if (t > 0.96) continue;
         for (int y = 0; y <= rail; y++) {
            double up = Math.min(1, (y + 0.7) / hull), half = wide * Math.pow(up, 0.5) * (t > 0.62 && y < hull ? 0.7 + 0.3 * up : 1);
            for (int z = 0; z < s.l; z++) {
               double d = Math.abs(z - cz);
               if (d > half) continue;
               boolean shell = d > half - 1.2 || y == 0 || x == 0 || d > wide * Math.pow(Math.min(1, (y - 0.3) / hull), 0.5) - 0.5 && y < hull;
               boolean deck = y == rail - 1 || t >= 0.24 - 1.0 / w && t < 0.24 && y >= hull - 1;
               if (y == rail) {
                  if (shell && y > 0) s.set(x, y, z, d > half - 1.2 || x == 0 ? Part.TRIM : Part.AIR);
               } else if (shell || deck) {
                  s.set(x, y, z, deck && !(d > half - 1.2) ? Part.FLOOR : y == hull - 1 ? Part.TRIM : v == 0 && x == 0 && y > hull / 2 && z % 2 == 0 ? Part.GLASS : Part.WALL);
               }
            }
         }
      }
      int c = (int)Math.round(cz);
      if (v == 1) {
         for (int x = w / 5; x < w * 3 / 4; x += Math.max(3, w / 5)) for (int z = 0; z < s.l; z++) if (!s.empty(x, hull, z)) for (int q = z; q < s.l - z; q++) s.set(x, hull, q, Part.FLOOR);
         return;
      }
      s.line(w * 0.88, hull + 1, c, w, Math.min(top, hull + Math.max(2, s.h / 6)), c, 0, Part.BEAM);
      double[] masts = s.w >= 30 ? new double[]{0.2, 0.46, 0.72} : s.w >= 18 ? new double[]{0.32, 0.66} : new double[]{0.45};
      for (int i = 0; i < masts.length; i++) {
         int x = (int)Math.round(w * masts[i]), high = i == masts.length / 2 ? top : top - Math.max(1, s.h / 8), foot = hull;
         s.box(x, 1, c, x, high, c, Part.LOG);
         int sails = high - foot > 14 ? 2 : 1, y0 = foot + 3;
         for (int k = 0; k < sails; k++) {
            int y1 = y0 + (high - 1 - y0) * (k + 1) / sails - (k + 1 < sails ? 0 : 0), a = k == 0 ? y0 : y0 + (high - 1 - y0) * k / sails + 1;
            double half = (cz + 0.4) * (k == 0 ? 1 : 0.72);
            for (int z = 0; z < s.l; z++) if (Math.abs(z - cz) <= half) {
               s.set(x, y1, z, Part.BEAM);
               for (int y = a; y < y1; y++) {
                  double belly = Math.sin(Math.PI * (y - a + 0.5) / Math.max(1, y1 - a)) * Math.cos((z - cz) / (half + 1) * Math.PI / 2);
                  s.set(x + 1 + (int)Math.round(belly * Math.max(1, half * 0.35)), y, z, z % 4 == 1 && i == masts.length / 2 ? Part.STRIPE : Part.CLOTH);
               }
            }
         }
         s.box(x - 2, high - 1, c, x - 1, high, c, Part.THIRD);
         s.set(x, foot + 1, c, Part.LOG);
      }
      s.set(0, Math.min(top, hull + Math.max(2, s.h / 9) + 1), c, Part.LIGHT);
   }

   // ---- patterns

   static void floor(FormSketch s, int v) {
      int w = s.w, l = s.l;
      double cx = (w - 1) / 2.0, cz = (l - 1) / 2.0, half = Math.min(cx, cz) + 0.5;
      s.fill((x, y, z) -> {
         int edge = Math.min(Math.min(x, w - 1 - x), Math.min(z, l - 1 - z));
         double r = Math.hypot(x - cx, z - cz), a = Math.atan2(z - cz, x - cx);
         switch (v) {
            case 1: {
               // Herringbone out of 4 × 2 planks.
               int d = Math.floorMod(x - z, 8), e = Math.floorMod(x + z, 8);
               return d < 4 ? Math.floorMod(z, 2) == 0 ? Part.WALL : Part.FLOOR : e < 4 ? Part.WALL : Part.TRIM;
            }
            case 2: {
               int d = Math.floorMod(x + z, 8), e = Math.floorMod(x - z, 8);
               return d == 0 || e == 0 ? Part.TRIM : Math.abs(d - 4) + Math.abs(e - 4) <= 1 ? Part.FLOOR : Part.WALL;
            }
            case 3: {
               if (edge == 0) return Part.TRIM;
               double petal = half * (0.55 + 0.4 * Math.cos(a * 8));
               return r < half * 0.16 ? Part.TRIM : r < petal ? r > petal - 1.3 ? Part.TRIM : Part.FLOOR : Math.abs(r - half + 1) < 0.6 ? Part.TRIM : Part.WALL;
            }
            case 4: return (int)(r / 2) % 3 == 0 ? Part.TRIM : (int)(r / 2) % 3 == 1 ? Part.WALL : Part.FLOOR;
            case 5: {
               // Greek key along the border, checker inside.
               if (edge == 0 || edge == 6) return Part.TRIM;
               if (edge > 6) return (x / 2 + z / 2) % 2 == 0 ? Part.WALL : Part.FLOOR;
               boolean lying = Math.min(z, l - 1 - z) < Math.min(x, w - 1 - x);
               int t = Math.floorMod(lying ? x : z, 6);
               return edge == 5 ? t == 5 ? Part.WALL : Part.TRIM : edge == 1 ? Part.WALL : t == 0 ? Part.TRIM : edge == 2 ? t == 5 ? Part.WALL : Part.TRIM : edge == 3 ? t == 4 ? Part.TRIM : Part.WALL : t == 2 || t == 3 || t == 4 ? Part.TRIM : Part.WALL;
            }
            case 6: {
               int d = Math.floorMod(x, 6), e = Math.floorMod(z, 6), q = Math.abs(d - 3) + Math.abs(e - 3);
               return d == 0 || e == 0 ? Part.FLOOR : q <= 1 ? Part.TRIM : Part.WALL;
            }
            case 7: {
               int row = z / 2, d = Math.floorMod(x + (row % 2) * 2, 4);
               return z % 2 == 1 || d == 3 ? Part.FLOOR : hash((x + (row % 2) * 2) / 4, 0, row, 3) < 0.25 ? Part.TRIM : Part.WALL;
            }
            default: return edge == 0 ? Part.TRIM : (x / 2 + z / 2) % 2 == 0 ? Part.WALL : Part.FLOOR;
         }
      });
   }

   static void flag(FormSketch s, int v) {
      int high = Math.max(3, Math.min(s.h - 2, (int)(s.h * 0.62))), y0 = s.h - 1 - high, w = s.w - 1, mid = s.l / 2;
      s.box(0, 0, mid, 0, s.h - 1, mid, Part.BEAM);
      s.set(0, s.h - 1, mid, Part.TRIM);
      for (int x = Math.max(0, 0) - 1; x <= 1; x++) for (int z = mid - 1; z <= mid + 1; z++) s.add(x, 0, z, Part.WALL, 0);
      for (int x = 1; x <= w; x++) {
         int z = mid + (int)Math.round(Math.sin(x * 0.55) * Math.min((s.l - 1) / 2.0, 0.4 + x * 1.8 / w));
         for (int y = 0; y < high; y++) {
            double u = (x - 0.5) / w, t = (y + 0.5) / high;
            Part part;
            switch (v) {
               case 1: {
                  double a = Math.atan2(y + 0.5 - high / 2.0, x - w / 2.0 - 0.5), r = Math.hypot(x - w / 2.0 - 0.5, y + 0.5 - high / 2.0), ring = high * 0.32, step = Math.PI / 6;
                  part = Math.hypot(r - ring, (a - step * Math.rint(a / step)) * ring) < Math.max(0.55, high * 0.035) ? Part.STRIPE : Part.CLOTH;
                  break;
               }
               case 3:
               case 7: part = t < 0.334 ? Part.THIRD : t < 0.667 ? Part.STRIPE : Part.CLOTH; break;
               case 4: part = u < 0.334 ? Part.CLOTH : u < 0.667 ? Part.STRIPE : Part.THIRD; break;
               case 5: part = Math.hypot(x - w / 2.0 - 0.5, y + 0.5 - high / 2.0) < high * 0.31 ? Part.STRIPE : Part.CLOTH; break;
               case 6: part = Math.abs(u - 0.36) < 0.07 || Math.abs(t - 0.5) < 0.11 ? Part.STRIPE : Part.CLOTH; break;
               default: part = t > 0.5 ? Part.CLOTH : Part.STRIPE;
            }
            s.set(x, y0 + y, z, part);
         }
      }
   }
}
