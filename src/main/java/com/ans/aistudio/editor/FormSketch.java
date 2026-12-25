package com.ans.aistudio.editor;

import java.util.Random;

/** A form before it gets its blocks: every cell knows only its part ("wall", "roof") and its shape. No Minecraft classes here. */
public final class FormSketch {
   public enum Part {
      AIR(""), WALL("Стіни"), TRIM("Оздоблення"), ROOF("Дах"), FLOOR("Підлога"), GLASS("Скло"), LIGHT("Світло"), FENCE("Огорожа"), BEAM("Балки"),
      LOG("Стовбур"), LEAF("Листя"), ROCK("Камінь"), SOIL("Ґрунт"), GRASS("Трава"), WATER("Вода"), SAND("Пісок"), SNOW("Сніг"),
      FLOWER("Квіти"), CLOTH("Тканина"), STRIPE("Друга тканина"), THIRD("Третя тканина"), LAVA("Лава");

      public final String label;

      Part(String label) {
         this.label = label;
      }
   }

   /** Shapes: 0 is a full block, 1–8 are stairs (block data + 1), the rest are slabs and lying logs. */
   static final int SLAB = 9, TOP_SLAB = 10, LOG_X = 11, LOG_Z = 12;
   /** Stairs rise towards this side. */
   static final int EAST = 1, WEST = 2, SOUTH = 3, NORTH = 4, UPSIDE = 4;
   private static final Part[] PARTS = Part.values();
   public final int w, h, l;
   private final short[] cells;

   public FormSketch(int w, int h, int l) {
      this.w = w;
      this.h = h;
      this.l = l;
      cells = new short[w * h * l];
   }

   boolean in(int x, int y, int z) {
      return x >= 0 && y >= 0 && z >= 0 && x < w && y < h && z < l;
   }

   public Part part(int x, int y, int z) {
      return in(x, y, z) ? PARTS[cells[(y * l + z) * w + x] & 31] : Part.AIR;
   }

   public int shape(int x, int y, int z) {
      return in(x, y, z) ? cells[(y * l + z) * w + x] >> 5 : 0;
   }

   boolean empty(int x, int y, int z) {
      return part(x, y, z) == Part.AIR;
   }

   void set(int x, int y, int z, Part part, int shape) {
      if (in(x, y, z)) cells[(y * l + z) * w + x] = (short)(part.ordinal() | shape << 5);
   }

   void set(int x, int y, int z, Part part) {
      set(x, y, z, part, 0);
   }

   void set(double x, double y, double z, Part part) {
      set((int)Math.round(x), (int)Math.round(y), (int)Math.round(z), part, 0);
   }

   /** Only where nothing stands yet. */
   void add(int x, int y, int z, Part part, int shape) {
      if (empty(x, y, z)) set(x, y, z, part, shape);
   }

   void box(int x0, int y0, int z0, int x1, int y1, int z1, Part part) {
      for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) set(x, y, z, part);
   }

   interface Rule {
      Part at(int x, int y, int z);
   }

   /** Fills every cell the rule names; null leaves the cell alone. */
   void fill(Rule rule) {
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         Part part = rule.at(x, y, z);
         if (part != null) set(x, y, z, part);
      }
   }

   /** A round column or disc; thick 0 means solid. */
   void round(double cx, double cz, double r, double thick, int y0, int y1, Part part) {
      for (int z = (int)Math.floor(cz - r); z <= cz + r + 1; z++) for (int x = (int)Math.floor(cx - r); x <= cx + r + 1; x++) {
         double d = Math.hypot(x - cx, z - cz);
         if (d <= r && (thick == 0 || d > r - thick)) for (int y = y0; y <= y1; y++) set(x, y, z, part);
      }
   }

   void blob(double cx, double cy, double cz, double rx, double ry, double rz, Part part, double rough, Random random) {
      for (int y = (int)Math.floor(cy - ry); y <= cy + ry + 1; y++) for (int z = (int)Math.floor(cz - rz); z <= cz + rz + 1; z++) for (int x = (int)Math.floor(cx - rx); x <= cx + rx + 1; x++) {
         double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz;
         if (a * a + b * b + c * c <= 1 - (rough == 0 ? 0 : random.nextDouble() * rough) && empty(x, y, z)) set(x, y, z, part);
      }
   }

   void line(double x0, double y0, double z0, double x1, double y1, double z1, double thick, Part part) {
      int steps = (int)Math.ceil(Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0))) * 2) + 1;
      for (int i = 0; i <= steps; i++) {
         double t = (double)i / steps, x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t, z = z0 + (z1 - z0) * t;
         if (thick < 0.8) {
            set(x, y, z, part);
         } else {
            int r = (int)Math.ceil(thick);
            for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) for (int dx = -r; dx <= r; dx++)
               if (dx * dx + dy * dy + dz * dz <= thick * thick) set(x + dx, y + dy, z + dz, part);
         }
      }
   }

   /** Removes everything deeper than the given number of blocks. */
   void hollow(int thick) {
      boolean[] deep = new boolean[cells.length];
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
         if (empty(x, y, z)) continue;
         boolean inside = true;
         for (int d = 1; d <= thick && inside; d++)
            inside = !empty(x - d, y, z) && !empty(x + d, y, z) && !empty(x, y - d, z) && !empty(x, y + d, z) && !empty(x, y, z - d) && !empty(x, y, z + d);
         deep[(y * l + z) * w + x] = inside;
      }
      for (int i = 0; i < deep.length; i++) if (deep[i]) cells[i] = 0;
   }

   public int count() {
      int n = 0;
      for (short cell : cells) if ((cell & 31) != 0) n++;
      return n;
   }

   /** Which parts this form is made of. */
   public java.util.EnumSet<Part> parts() {
      java.util.EnumSet<Part> found = java.util.EnumSet.noneOf(Part.class);
      for (short cell : cells) if ((cell & 31) != 0) found.add(PARTS[cell & 31]);
      return found;
   }

   /** Smooth noise 0..1, the same for the same seed. */
   static double noise(double x, double y, double z, int seed) {
      int x0 = (int)Math.floor(x), y0 = (int)Math.floor(y), z0 = (int)Math.floor(z);
      double fx = ease(x - x0), fy = ease(y - y0), fz = ease(z - z0), sum = 0;
      for (int i = 0; i < 8; i++)
         sum += hash(x0 + (i & 1), y0 + (i >> 1 & 1), z0 + (i >> 2), seed) * ((i & 1) == 0 ? 1 - fx : fx) * ((i & 2) == 0 ? 1 - fy : fy) * ((i & 4) == 0 ? 1 - fz : fz);
      return sum;
   }

   private static double ease(double t) {
      return t * t * (3 - 2 * t);
   }

   /** Even noise 0..1 per cell. */
   static double hash(int x, int y, int z, int seed) {
      long n = x * 73428767L ^ y * 9122711L ^ z * 43828931L ^ seed * 7919L * 104729L;
      n = (n ^ n >>> 13) * 0x5DEECE66DL + 0xB;
      n = (n ^ n >>> 17) * 0x27D4EB2F165667C5L;
      return (n >>> 40 & 0xFFFF) / 65536.0;
   }
}
