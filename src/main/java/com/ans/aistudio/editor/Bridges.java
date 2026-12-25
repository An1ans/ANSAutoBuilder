package com.ans.aistudio.editor;

import com.ans.aistudio.editor.FormSketch.Part;
import java.util.Random;

/** Bridges as a table: how the deck runs, what holds it, what stands along it and what it is made of. */
final class Bridges {
   private Bridges() {
   }

   private static final String WOOD = "WALL=planks:1;TRIM=log:1;FLOOR=planks;BEAM=log:1;FENCE=fence;LOG=log:1;ROOF=planks:5";
   private static final String PALE = "WALL=planks:2;TRIM=log:2;FLOOR=planks:2;BEAM=log:2;FENCE=fence;LOG=log:2;ROOF=planks:1";
   private static final String RED = "WALL=stained_hardened_clay:14;TRIM=stained_hardened_clay:14;BEAM=stained_hardened_clay:14;FLOOR=planks:1;FENCE=nether_brick_fence;ROOF=stained_hardened_clay:15";
   private static final String STEEL = "WALL=stonebrick;TRIM=iron_block;BEAM=stained_hardened_clay:9;FLOOR=stained_hardened_clay:7;FENCE=iron_bars;ROOF=iron_block";
   private static final String RUST = "WALL=brick_block;TRIM=stonebrick;BEAM=stained_hardened_clay:14*3,stained_hardened_clay:1*1;FLOOR=planks:1;FENCE=iron_bars";
   private static final String WHITE = "WALL=quartz_block;TRIM=quartz_block:1;BEAM=quartz_block;FLOOR=stained_hardened_clay:7;FENCE=iron_bars;STRIPE=wool;ROOF=quartz_block";
   private static final String SAND = "WALL=sandstone;TRIM=sandstone:2;FLOOR=sandstone:1;BEAM=sandstone:2;FENCE=fence;ROOF=stained_hardened_clay:1";
   private static final String BRICK = "WALL=brick_block;TRIM=stonebrick;FLOOR=cobblestone;BEAM=log:1;FENCE=cobblestone_wall;ROOF=stained_hardened_clay:12";
   private static final String MOSS = "WALL=stonebrick*4,stonebrick:1*3,stonebrick:2*2,mossy_cobblestone*2;TRIM=stonebrick:3;FLOOR=cobblestone*3,mossy_cobblestone*2;FENCE=cobblestone_wall:1;LEAF=leaves*1";
   private static final String ELF = "WALL=quartz_block*3,stone*1;TRIM=quartz_block:2;FLOOR=planks:2;BEAM=quartz_block:2;FENCE=fence;LEAF=leaves:2*1;ROOF=stained_hardened_clay:9";

   /** name, materials, deck, support, rail, extras, width, height, length */
   private static final String[][] ROWS = {
      // the first five keep their old places: saved forms remember a variant by its number
      {"Кам'яний", "", "slight", "arches", "parapet", "lamps", "41", "15", "7"},
      {"Дерев'яний", WOOD, "flat", "logs", "fence", "lamps", "41", "12", "7"},
      {"Підвісний", STEEL, "flat", "suspension", "fence", "", "49", "21", "7"},
      {"Японський", RED, "hump", "none", "fence", "lamps", "33", "10", "7"},
      {"Залізна ферма", STEEL, "flat", "pratt", "fence", "abut", "41", "14", "7"},

      {"Римський", SAND, "flat", "arches", "parapet", "", "49", "17", "7"},
      {"Одна арка", "", "slight", "arch1", "parapet", "lamps", "33", "15", "7"},
      {"Три арки", BRICK, "slight", "arch3", "parapet", "lamps", "45", "14", "7"},
      {"Акведук", SAND, "flat", "aqueduct", "parapet", "water", "49", "23", "5"},
      {"З вежами", BRICK, "flat", "arch3", "crenel", "towers", "45", "20", "9"},
      {"Горбатий", MOSS, "hump", "arch1", "parapet", "", "25", "11", "7"},
      {"Віадук", BRICK, "flat", "viaduct", "parapet", "", "61", "24", "7"},
      {"Руїни", MOSS, "slight", "arches", "parapet", "ruin", "41", "15", "7"},

      {"Балковий", PALE, "flat", "piers", "fence", "", "31", "8", "5"},
      {"Естакада", WOOD, "flat", "trestle", "fence", "", "49", "18", "5"},
      {"Критий", RUST, "flat", "logs", "parapet", "roof lamps", "37", "14", "9"},
      {"Колодний", WOOD, "flat", "piers", "none", "logdeck", "21", "6", "5"},
      {"Причал", PALE, "flat", "stilts", "posts", "lamps", "33", "6", "7"},
      {"Мотузковий", WOOD, "sag", "none", "rope", "", "33", "10", "3"},
      {"Розвідний", BRICK, "flat", "piers", "parapet", "draw towers", "37", "18", "9"},
      {"Садовий", PALE, "slight", "arch1", "fence", "garden lamps", "25", "9", "7"},

      {"Червоний арковий", RED, "hump", "piers", "fence", "lamps", "37", "14", "7"},
      {"Зигзагом", RED, "flat", "stilts", "fence", "zigzag", "37", "6", "9"},
      {"Сходинками", SAND, "steps", "arch3", "parapet", "lamps", "37", "13", "7"},
      {"З альтанкою", RED, "slight", "arch3", "fence", "pavilion lamps", "45", "18", "9"},
      {"Місячний", SAND, "hump", "moon", "parapet", "", "25", "15", "5"},

      {"Ферма Уоррена", STEEL, "flat", "warren", "fence", "abut", "41", "13", "7"},
      {"Ферма Хау", RUST, "flat", "howe", "fence", "abut", "41", "14", "7"},
      {"Тятива", WHITE, "flat", "bowstring", "fence", "abut", "41", "17", "7"},
      {"Ґратчастий", RUST, "flat", "lattice", "fence", "abut", "41", "12", "7"},
      {"Консольний", STEEL, "flat", "cantilever", "fence", "", "61", "23", "7"},
      {"Залізничний", RUST, "flat", "trestle", "fence", "rails", "49", "15", "5"},

      {"Ванти віялом", WHITE, "flat", "fan", "fence", "stripe", "57", "25", "9"},
      {"Ванти арфою", WHITE, "flat", "harp", "fence", "stripe", "57", "25", "9"},
      {"Один пілон", WHITE, "flat", "pylon", "glass", "stripe", "49", "29", "7"},
      {"Скляний", WHITE, "slight", "underarch", "glass", "glassfloor lamps", "41", "14", "7"},
      {"Автомобільний", STEEL, "flat", "piers", "parapet", "stripe lamps", "49", "11", "11"},
      {"Пішохідна арка", WHITE, "flat", "overarch", "glass", "abut", "41", "17", "5"},
      {"Ельфійський", ELF, "hump", "arch1", "posts", "garden lamps", "33", "14", "7"},
   };

   static String[] names() {
      String[] names = new String[ROWS.length];
      for (int i = 0; i < names.length; i++) names[i] = ROWS[i][0];
      return names;
   }

   static String materials(int v) {
      return ROWS[v][1];
   }

   static int[] size(int v) {
      return new int[]{Integer.parseInt(ROWS[v][6]), Integer.parseInt(ROWS[v][7]), Integer.parseInt(ROWS[v][8])};
   }

   static void build(FormSketch s, int v) {
      String[] row = ROWS[v];
      String curve = row[2], support = row[3], rail = row[4], extra = " " + row[5] + " ";
      int w = s.w - 1, l = s.l - 1;
      boolean above = "pratt warren howe bowstring lattice overarch".contains(support);
      boolean hung = "suspension fan harp pylon cantilever".contains(support);
      int head = above ? Math.max(3, s.h / 2) : hung ? (int)(s.h * 0.55) : extra.contains(" roof ") || extra.contains(" pavilion ") || extra.contains(" towers ") ? Math.min(7, s.h / 2) : 3;
      int deck = Math.max(1, s.h - 1 - head);
      int[] y = new int[w + 1];
      double cx = w / 2.0;
      for (int x = 0; x <= w; x++) {
         double u = (x - cx) / Math.max(1, cx);
         y[x] = curve.equals("hump") ? (int)Math.round((s.h - 3) * (1 - u * u))
            : curve.equals("slight") ? deck - (int)Math.round(Math.min(3, deck / 3) * u * u)
            : curve.equals("sag") ? deck - (int)Math.round(Math.min(4, deck / 2) * (1 - u * u))
            : curve.equals("steps") ? Math.max(1, deck - (int)(Math.abs(u) * 3.6)) : deck;
      }
      // what holds the deck
      int bays = support.equals("arch1") ? 1 : support.equals("arch3") ? 3 : support.equals("viaduct") ? Math.max(2, s.w / 9) : Math.max(1, (int)Math.round(s.w / Math.max(6.0, deck * 1.9)));
      if (support.startsWith("arch") || support.equals("aqueduct") || support.equals("viaduct") || support.equals("moon")) {
         for (int x = 0; x <= w; x++) if (y[x] > 0) s.box(x, 0, 0, x, y[x] - 1, l, Part.WALL);
         if (support.equals("aqueduct")) {
            int mid = Math.max(2, deck * 3 / 5);
            arches(s, Math.max(2, s.w / 10), mid - 2);
            for (int x = 2; x + 3 <= w; x += 5) hole(s, x, x + 2, mid + 1, Math.max(mid + 1, deck - 2));
            s.box(0, mid, 0, w, mid, l, Part.TRIM);
         } else if (support.equals("moon")) {
            double r = Math.min(cx - 2, s.h - 5);
            for (int x = 0; x <= w; x++) {
               int top = (int)Math.round(Math.sqrt(Math.max(0, r * r - (x - cx) * (x - cx))));
               if (Math.abs(x - cx) < r) for (int d = 0; d < Math.min(top, y[x] - 1); d++) for (int z = 0; z <= l; z++) s.set(x, d, z, Part.AIR);
            }
         } else arches(s, bays, deck - 2);
      } else if (support.equals("logs") || support.equals("piers") || support.equals("stilts") || support.equals("trestle")) {
         int gap = support.equals("trestle") || support.equals("stilts") ? 4 : Math.max(4, Math.min(9, w / 5));
         for (int x = 0; x <= w; x += gap) {
            for (int z : new int[]{0, l}) for (int d = 0; d < y[x]; d++) s.set(x, d, z, support.equals("piers") ? Part.WALL : Part.LOG);
            if (support.equals("piers")) s.box(x, Math.max(0, y[x] - 1), 0, x, Math.max(0, y[x] - 1), l, Part.TRIM);
            if ((support.equals("logs") || support.equals("trestle")) && y[x] > 2) {
               s.line(x, 0, 0, x, y[x] - 1, l, 0, Part.BEAM);
               s.line(x, y[x] - 1, 0, x, 0, l, 0, Part.BEAM);
            }
            if (support.equals("trestle") && x + gap <= w) for (int z : new int[]{0, l}) {
               s.line(x, 0, z, x + gap, y[x] - 1, z, 0, Part.BEAM);
               s.line(x, y[x] - 1, z, x + gap, 0, z, 0, Part.BEAM);
            }
         }
      } else if (support.equals("underarch")) {
         for (int x = 0; x <= w; x++) {
            double u = (x - cx) / Math.max(1, cx);
            int at = (int)Math.round((deck - 1) * (1 - u * u));
            for (int z : new int[]{0, l}) {
               s.set(x, at, z, Part.BEAM);
               if (x % 4 == 0) for (int d = at + 1; d < y[x]; d++) s.set(x, d, z, Part.FENCE);
            }
         }
      }
      // the deck itself
      for (int x = 0; x <= w; x++) {
         int shift = extra.contains(" zigzag ") ? (x / 6 % 2) * Math.min(2, l / 3) : 0;
         int last = x > 0 ? y[x - 1] : y[x], next = x < w ? y[x + 1] : y[x];
         for (int z = 0; z <= l - (extra.contains(" zigzag ") ? Math.min(2, l / 3) : 0); z++) {
            int zz = z + shift, far = l - (extra.contains(" zigzag ") ? Math.min(2, l / 3) : 0);
            boolean side = z == 0 || z == far;
            Part floor = side ? Part.TRIM : extra.contains(" glassfloor ") ? Part.GLASS : extra.contains(" logdeck ") ? Part.LOG
               : extra.contains(" stripe ") && z == far / 2 && x % 4 < 2 ? Part.STRIPE : extra.contains(" rails ") && x % 2 == 0 ? Part.BEAM : Part.FLOOR;
            // steep curves are closed downwards so nobody falls through the joints
            for (int d = Math.max(0, Math.min(y[x], Math.min(next, last))); d < y[x]; d++) s.set(x, d, zz, floor);
            s.set(x, y[x], zz, floor);
            if (!side) continue;
            int top = y[x] + 1;
            boolean post = x % 5 == 0 || x == w;
            if (rail.equals("fence")) s.set(x, top, zz, post ? Part.BEAM : Part.FENCE);
            else if (rail.equals("parapet")) s.set(x, top, zz, post ? Part.TRIM : Part.WALL);
            else if (rail.equals("crenel")) {
               s.set(x, top, zz, Part.WALL);
               if (x % 2 == 0) s.set(x, top + 1, zz, Part.WALL);
            } else if (rail.equals("glass")) s.set(x, top, zz, post ? Part.TRIM : Part.GLASS);
            else if (rail.equals("posts") && x % 3 == 0) s.set(x, top, zz, Part.FENCE);
            else if (rail.equals("rope")) {
               if (x % 6 == 0) {
                  s.set(x, top, zz, Part.LOG);
                  s.set(x, top + 1, zz, Part.LOG);
               } else s.set(x, top + 1, zz, Part.FENCE);
            }
            if (extra.contains(" lamps ") && x % 8 == 0) {
               s.set(x, top, zz, Part.BEAM);
               s.set(x, top + 1, zz, Part.FENCE);
               s.set(x, top + 2, zz, Part.LIGHT);
            }
         }
      }
      structure(s, support, y, deck);
      extras(s, extra, y, deck);
   }

   /** Trusses, cables and everything else that stands over the deck. */
   private static void structure(FormSketch s, String support, int[] y, int deck) {
      int w = s.w - 1, l = s.l - 1, top = s.h - 1, high = top - deck;
      double cx = w / 2.0;
      for (int z : new int[]{0, l}) {
         if (support.equals("pratt") || support.equals("warren") || support.equals("howe") || support.equals("lattice")) {
            int in = Math.min(Math.max(2, high), w / 3), bay = Math.max(2, high);
            for (int x = in; x <= w - in; x++) s.set(x, top, z, Part.BEAM);
            s.line(0, deck, z, in, top, z, 0, Part.BEAM);
            s.line(w - in, top, z, w, deck, z, 0, Part.BEAM);
            int n = Math.max(2, Math.round((float)(w - 2 * in) / (support.equals("lattice") ? Math.max(2, high / 2) : bay)));
            for (int i = 0; i < n; i++) {
               double a = in + (double)(w - 2 * in) * i / n, b = in + (double)(w - 2 * in) * (i + 1) / n;
               boolean left = (a + b) / 2 < cx;
               if (support.equals("warren")) s.line(a, i % 2 == 0 ? deck : top, z, b, i % 2 == 0 ? top : deck, z, 0, Part.BEAM);
               else {
                  s.line(a, deck, z, a, top, z, 0, Part.BEAM);
                  if (support.equals("lattice") || left == support.equals("howe")) s.line(a, deck, z, b, top, z, 0, Part.BEAM);
                  if (support.equals("lattice") || left != support.equals("howe")) s.line(a, top, z, b, deck, z, 0, Part.BEAM);
               }
            }
            s.line(w - in, deck, z, w - in, top, z, 0, Part.BEAM);
         } else if (support.equals("bowstring") || support.equals("overarch")) {
            for (int x = 0; x <= w; x++) {
               double u = (x - cx) / Math.max(1, cx), nu = (x + 1 - cx) / Math.max(1, cx);
               int at = deck + (int)Math.round(high * (1 - u * u)), next = deck + (int)Math.round(high * (1 - Math.min(1, nu * nu)));
               s.line(x, at, z, Math.min(w, x + 1), next, z, 0, Part.BEAM);
               if (x % (support.equals("overarch") ? 3 : 4) == 0) for (int d = deck + 1; d < at; d++) s.add(x, d, z, support.equals("overarch") ? Part.FENCE : Part.BEAM, 0);
            }
         } else if (support.equals("suspension")) {
            int a = Math.max(1, w / 5), b = w - a;
            for (int x : new int[]{a, b}) for (int d = 0; d <= top; d++) s.set(x, d, z, d % 6 == 5 ? Part.TRIM : Part.WALL);
            for (int x = 0; x <= w; x++) {
               double t = x < a ? (double)x / a : x > b ? (double)(w - x) / (w - b) : Math.pow(2.0 * (x - a) / Math.max(1, b - a) - 1, 2);
               int at = deck + 2 + (int)Math.round((top - 1 - deck - 2) * t);
               s.set(x, at, z, Part.BEAM);
               if (x % 3 == 0) for (int d = deck + 1; d < at; d++) s.add(x, d, z, Part.FENCE, 0);
            }
         } else if (support.equals("fan") || support.equals("harp") || support.equals("pylon")) {
            for (int x : support.equals("pylon") ? new int[]{w / 2} : new int[]{w / 4, w - w / 4}) {
               for (int d = 0; d <= top; d++) s.set(x, d, z, Part.WALL);
               s.set(x, top, z, Part.LIGHT);
               int reach = support.equals("pylon") ? w / 2 : w / 4;
               for (int far = 4; far <= reach; far += 4) {
                  int from = support.equals("harp") ? deck + Math.max(2, high * far / Math.max(1, reach)) : top - 1;
                  s.line(x, from, z, x - far, deck + 1, z, 0, Part.FENCE);
                  s.line(x, from, z, x + far, deck + 1, z, 0, Part.FENCE);
               }
            }
         } else if (support.equals("cantilever")) {
            int a = w / 4, b = w - a;
            for (int x : new int[]{a, b}) for (int d = 0; d <= top; d++) s.set(x, d, z, d <= deck ? Part.WALL : Part.BEAM);
            int[][] chord = {{0, deck + 1}, {a, top}, {w / 2, deck + Math.max(2, high / 3)}, {b, top}, {w, deck + 1}};
            for (int i = 0; i + 1 < chord.length; i++) s.line(chord[i][0], chord[i][1], z, chord[i + 1][0], chord[i + 1][1], z, 0, Part.BEAM);
            for (int x = 4; x < w; x += 5) for (int d = deck + 1; d < top; d++) {
               if (!s.empty(x, d, z)) break;
               if (above(s, x, d, z, top)) s.set(x, d, z, Part.BEAM);
            }
         }
      }
      if (support.equals("pratt") || support.equals("warren") || support.equals("howe") || support.equals("lattice"))
         for (int x = Math.min(Math.max(2, high), w / 3); x <= w - Math.min(Math.max(2, high), w / 3); x += Math.max(3, high)) s.box(x, top, 0, x, top, l, Part.BEAM);
      if (support.equals("suspension") || support.equals("fan") || support.equals("harp") || support.equals("pylon"))
         for (int x = 0; x <= w; x++) if (!s.empty(x, top, 0) && s.part(x, deck + 4, 0) == Part.WALL) s.box(x, top, 0, x, top, l, Part.TRIM);
   }

   private static boolean above(FormSketch s, int x, int y, int z, int top) {
      for (int d = y + 1; d <= top; d++) if (!s.empty(x, d, z)) return true;
      return false;
   }

   private static void extras(FormSketch s, String extra, int[] y, int deck) {
      int w = s.w - 1, l = s.l - 1, top = s.h - 1;
      if (extra.contains(" abut ")) for (int x : new int[]{Math.min(2, w), Math.max(0, w - 2)}) s.box(x, 0, 0, x, deck - 1, l, Part.WALL);
      if (extra.contains(" water ")) for (int x = 0; x <= w; x++) s.box(x, deck + 1, 1, x, deck + 1, l - 1, Part.WATER);
      if (extra.contains(" roof ")) {
         int eave = Math.min(top - 1, deck + 4);
         for (int x = 0; x <= w; x += 4) for (int z : new int[]{0, l}) for (int d = deck + 1; d < eave; d++) s.set(x, d, z, Part.BEAM);
         for (int i = 0; i <= l / 2 && eave + i <= top; i++) {
            s.box(0, eave + i, i, w, eave + i, i, Part.ROOF);
            s.box(0, eave + i, l - i, w, eave + i, l - i, Part.ROOF);
         }
      }
      if (extra.contains(" pavilion ")) {
         int a = w / 2 - 4, b = w / 2 + 4, eave = Math.min(top - 1, deck + 5);
         for (int x : new int[]{a, b}) for (int z : new int[]{0, l}) for (int d = deck + 1; d < eave; d++) s.set(x, d, z, Part.BEAM);
         for (int i = 0; eave + i <= top && i <= Math.min(l / 2 + 1, 4); i++) s.box(a - 1 + i, eave + i, i, b + 1 - i, eave + i, l - i, Part.ROOF);
      }
      if (extra.contains(" towers ")) for (int x : new int[]{Math.min(1, w), Math.max(0, w - 4)}) for (int z : new int[]{0, Math.max(0, l - 2)}) {
         for (int d = 0; d < top; d++) s.box(x, d, z, x + 3, d, z + 2, d == deck ? Part.TRIM : Part.WALL);
         for (int i = 0; i <= 3; i += 2) for (int j = 0; j <= 2; j += 2) s.set(x + i, top, z + j, Part.TRIM);
         // the way across goes through the tower
         s.set(x, top - 1, z + 1, Part.LIGHT);
      }
      if (extra.contains(" towers ")) for (int x : new int[]{Math.min(1, w), Math.max(0, w - 4)}) for (int i = x; i <= x + 3; i++)
         for (int z = 1; z < l; z++) for (int d = deck + 1; d <= deck + 3 && d < top; d++) s.set(i, d, z, Part.AIR);
      if (extra.contains(" draw ")) {
         int a = w / 2 - Math.max(2, w / 8), b = w - a;
         for (int x = a; x <= b; x++) for (int d = 0; d <= deck + 2; d++) for (int z = 0; z <= l; z++) s.set(x, d, z, d == deck && z > 0 && z < l ? Part.BEAM : Part.AIR);
         for (int z : new int[]{0, l}) {
            s.line(Math.min(3, w), top - 1, z, w / 2.0 - 1, deck + 1, z, 0, Part.FENCE);
            s.line(Math.max(0, w - 3), top - 1, z, w / 2.0 + 1, deck + 1, z, 0, Part.FENCE);
         }
      }
      if (extra.contains(" garden ")) for (int x = 2; x < w - 1; x += 3) for (int z : new int[]{1, Math.max(1, l - 1)}) s.add(x, y[x] + 1, z, x % 6 == 2 ? Part.LEAF : Part.FLOWER, 0);
      if (extra.contains(" ruin ")) {
         Random random = new Random(41);
         for (int i = 0; i < s.w * s.l / 6 + 4; i++) {
            int x = random.nextInt(s.w), z = random.nextInt(s.l), r = random.nextInt(2) + 1;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) for (int d = y[x] - r + Math.abs(dx) + Math.abs(dz); d <= top; d++) s.set(x + dx, Math.max(1, d), z + dz, Part.AIR);
         }
      }
   }

   private static void arches(FormSketch s, int bays, int height) {
      for (int b = 0; b < bays; b++) hole(s, b * s.w / bays + 2, (b + 1) * s.w / bays - 1 - (b == bays - 1 ? 1 : 0), 0, Math.max(1, height));
   }

   /** An arched opening through the whole width, from y0 up to y1. */
   private static void hole(FormSketch s, int x0, int x1, int y0, int y1) {
      double mid = (x0 + x1) / 2.0, half = (x1 - x0) / 2.0 + 0.3;
      for (int x = x0; x <= x1; x++) {
         double u = (x - mid) / half;
         int high = y0 + (int)Math.round((y1 - y0) * (0.55 + 0.45 * Math.sqrt(Math.max(0, 1 - u * u))));
         for (int y = y0; y <= high; y++) for (int z = 0; z < s.l; z++) s.set(x, y, z, Part.AIR);
      }
   }
}
