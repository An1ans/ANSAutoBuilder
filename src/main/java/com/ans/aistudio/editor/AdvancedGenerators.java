package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.FormSketch.Part;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import java.util.Random;

/** The list of forms and the way from parameters to a scheme. */
public final class AdvancedGenerators {
   public static final int MAX = 128;

   private AdvancedGenerators() {
   }

   public static StudioDocument generate(Params params) {
      FormPalette palette = params.palette;
      if (params.primary != null || params.secondary != null) {
         // Other generators ask for two plain blocks: the main part and the trim.
         palette = new FormPalette();
         Part main = params.type == GenType.DOME || params.type == GenType.ROOF ? Part.ROOF : params.type == GenType.LANDSCAPE ? Part.ROCK : Part.WALL;
         if (params.primary != null) palette.own.put(main, java.util.Collections.singletonList(new FormPalette.Share(params.primary, 1)));
         if (params.secondary != null) palette.own.put(params.type == GenType.LANDSCAPE ? Part.GRASS : params.type == GenType.MAZE ? Part.FLOOR : Part.TRIM, java.util.Collections.singletonList(new FormPalette.Share(params.secondary, 1)));
      }
      int variant = Math.floorMod(params.variant, params.type.variants.length);
      String name = params.type == GenType.LETTER ? params.text() : params.type.label + " " + params.type.variants[variant].toLowerCase(java.util.Locale.ROOT);
      return palette.paint(sketch(params), name, params.type, variant);
   }

   private static int size(int value, int min) {
      return Math.max(min, Math.min(MAX, value));
   }

   public static FormSketch sketch(Params p) {
      GenType type = p.type;
      int v = Math.floorMod(p.variant, type.variants.length), thick = Math.max(1, Math.min(6, p.thickness));
      if (type == GenType.LETTER) return text(p.text(), size(p.height, 7), size(p.length, 1), v);
      int w = size(p.width, 5), h = type == GenType.FLOOR ? 1 : size(p.height, type == GenType.PRISM || type == GenType.GEAR ? 1 : 4);
      int l = type.uses('l') ? size(p.length, type == GenType.ARCH || type == GenType.ARCADE || type == GenType.WALL || type == GenType.FLAG || type == GenType.BRIDGE ? 3 : 5) : w;
      FormSketch s = new FormSketch(w, h, l);
      Random random = new Random(p.seed * 7919L + v * 31L);
      // a look from the table grows from one of the built-in shapes
      int added = v - type.shapes;
      if (added >= 0) v = Styles.base(type.name(), added);
      switch (type) {
         case PRISM: FormShapes.prism(s, v, thick, p.hollow); break;
         case SPHERE: FormShapes.sphere(s, v, thick, p.hollow); break;
         case PYRAMID: FormShapes.pyramid(s, v, p.hollow); break;
         case POLYHEDRON: FormShapes.polyhedron(s, v, thick, p.hollow); break;
         case TORUS: FormShapes.torus(s, v, thick, p.hollow); break;
         case HELIX: FormShapes.helix(s, v); break;
         case SURFACE: FormShapes.surface(s, v, thick); break;
         case GEAR: FormShapes.gear(s, v); break;
         case GEODESIC: FormShapes.geodesic(s, v); break;
         case ROOF: FormBuildings.roofs(s, v); break;
         case DOME: FormBuildings.dome(s, v, thick, p.hollow); break;
         case TENT: FormBuildings.tent(s, v); break;
         case ARCH: FormBuildings.arch(s, v, p.seed); break;
         case ARCADE: FormBuildings.arcade(s, v); break;
         case COLUMN: FormBuildings.column(s, v, p.seed); break;
         case TEMPLE: FormBuildings.temple(s, v, p.seed); break;
         case TOWER: FormBuildings.tower(s, v); break;
         case TWIST: FormBuildings.twist(s, v); break;
         case WALL: FormBuildings.wall(s, v, p.seed); break;
         case BRIDGE: Bridges.build(s, v); break;
         case STAIRS: FormBuildings.stairs(s, v); break;
         case SPIRAL: FormBuildings.spiral(s, v); break;
         case TUNNEL: FormBuildings.tunnel(s, v); break;
         case TREE: FormNature.tree(s, v, random); break;
         case MUSHROOM: FormNature.mushroom(s, v, random); break;
         case ROCK: FormNature.rock(s, v, p.seed, random); break;
         case ISLAND: FormNature.island(s, v, p.seed, random); break;
         case LANDSCAPE: FormNature.landscape(s, v, p.seed); break;
         case PLANET: FormNature.planet(s, v, p.seed); break;
         case FOUNTAIN: FormBuildings.fountain(s, v); break;
         case GAZEBO: FormBuildings.gazebo(s, v); break;
         case MAZE: FormBuildings.maze(s, v, random); break;
         case SHIP: FormBuildings.ship(s, v); break;
         case FLOOR: FormBuildings.floor(s, v); break;
         default: FormBuildings.flag(s, v);
      }
      if (added >= 0) Styles.detail(s, type.name(), added);
      return s;
   }

   /** Letters as blocks; the second look adds a plate behind them, the third an outline. */
   private static FormSketch text(String text, int high, int deep, int look) {
      Font font = new Font("SansSerif", Font.BOLD, high);
      Graphics2D probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
      FontMetrics metrics = probe.getFontMetrics(font);
      while (metrics.stringWidth(text) + 4 > MAX && text.length() > 1) text = text.substring(0, text.length() - 1);
      int w = Math.max(5, Math.min(MAX, metrics.stringWidth(text) + 4)), h = Math.min(MAX, metrics.getHeight() + 2);
      probe.dispose();
      BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
      Graphics2D graphics = image.createGraphics();
      graphics.setFont(font);
      graphics.setColor(Color.WHITE);
      graphics.drawString(text, 2, metrics.getAscent() + 1);
      graphics.dispose();
      int first = h, last = -1;
      for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if ((image.getRGB(x, y) >>> 24) >= 96) {
         first = Math.min(first, y);
         last = Math.max(last, y);
      }
      if (last < 0) return text("ANS", high, deep, look);
      int edge = look == 0 ? 0 : 1, back = look == 1 ? 1 : 0, bottom = last;
      FormSketch s = new FormSketch(w, last - first + 1 + 2 * edge, deep + back);
      s.fill((x, y, z) -> {
         int row = bottom + edge - y;
         if (row >= 0 && row < h && (image.getRGB(x, row) >>> 24) >= 96) return z < back ? Part.TRIM : Part.WALL;
         if (z < back) return x == 0 || y == 0 || x == s.w - 1 || y == s.h - 1 ? Part.BEAM : Part.TRIM;
         if (look == 2) for (int d = 0; d < 9; d++) {
            int a = x + d % 3 - 1, b = row + d / 3 - 1;
            if (a >= 0 && b >= 0 && a < w && b < h && (image.getRGB(a, b) >>> 24) >= 96) return Part.TRIM;
         }
         return null;
      });
      return s;
   }

   /** group, name, start size, what can be changed (w h l sizes, t wall thickness, o hollow or solid, s another random look), variants. */
   public enum GenType {
      ROOF("Дахи й намети", "Дах", 21, 10, 25, "whl", "Двосхилий", "Вальмовий", "Шатровий", "Мансардний", "Пагода", "Пилкоподібний", "Бочка", "Плоский", "Амбарний"),
      DOME("Дахи й намети", "Купол", 23, 18, 23, "whlto", "Класичний", "Цибулина", "Готичний", "Скляний", "Східчастий"),
      GEODESIC("Дахи й намети", "Геодезичний купол", 27, 14, 27, "whl", "Великі грані", "Дрібні грані", "Сфера"),
      TENT("Дахи й намети", "Намет", 21, 14, 21, "whl", "Цирк", "Шатро", "Похідний", "Навіс-вітрило"),
      ARCH("Арки й колони", "Арка", 21, 19, 5, "whls", "Кругла", "Стрілчаста", "Плавна", "Тріумфальна", "Руїна"),
      ARCADE("Арки й колони", "Аркада", 37, 13, 5, "whl", "З балюстрадою", "Два яруси", "Акведук", "Готична"),
      COLUMN("Арки й колони", "Колона", 11, 21, 11, "whls", "Дорична", "Коринфська", "Кручена", "Квадратна", "Зламана", "З вогнем", "Обеліск"),
      TEMPLE("Арки й колони", "Храм", 23, 17, 31, "whls", "Ротонда", "Грецький храм", "Кам'яне коло"),
      TOWER("Вежі й стіни", "Вежа", 15, 34, 15, "whl", "Кругла замкова", "Квадратна замкова", "З гострим дахом", "Маяк", "Годинникова", "Пагода", "Вітряк"),
      TWIST("Вежі й стіни", "Кручений хмарочос", 21, 49, 21, "whl", "Квадратний", "Трикутний", "П'ятикутний", "Овальний"),
      WALL("Вежі й стіни", "Замкова стіна", 33, 13, 7, "whls", "Мур", "Брама з вежами", "Частокіл", "Огорожа"),
      BRIDGE("Мости й сходи", "Міст", 41, 15, 7, "whl", Bridges.names()),
      STAIRS("Мости й сходи", "Парадні сходи", 21, 10, 15, "whl", "Прямі", "Розгалужені", "Півкруглі", "На три боки"),
      SPIRAL("Мости й сходи", "Гвинтові сходи", 11, 21, 11, "whl", "Праворуч", "Ліворуч", "Подвійні", "У вежі"),
      TUNNEL("Мости й сходи", "Тунель", 11, 10, 31, "whl", "Круглий", "Арковий", "Шахта"),
      TREE("Природа", "Дерево", 17, 20, 17, "whs", true, "Дуб", "Ялина", "Сакура", "Верба", "Пальма", "Велетень", "Береза", "Сухе"),
      MUSHROOM("Природа", "Гриб", 15, 14, 15, "whs", true, "Мухомор", "Білий", "Сяючий", "Гурт"),
      ROCK("Природа", "Скеля", 19, 13, 19, "whls", true, "Валун", "Кам'яна арка", "Шпилі", "Кристали"),
      ISLAND("Природа", "Острів", 31, 25, 31, "whls", true, "Летючий", "Тропічний", "Айсберг"),
      LANDSCAPE("Природа", "Рельєф", 49, 21, 49, "whls", true, "Гори", "Каньйон", "Вулкан", "Архіпелаг", "Дюни", "Тераси"),
      PLANET("Природа", "Планета", 31, 31, 31, "whls", true, "Земля", "Місяць", "З кільцем", "Зоря"),
      FOUNTAIN("Сад і парк", "Фонтан", 15, 9, 15, "whl", "Круглий", "Дві чаші", "Квадратний", "Каскад"),
      GAZEBO("Сад і парк", "Альтанка", 13, 12, 13, "whl", "Кругла", "Дерев'яна", "Східна"),
      MAZE("Сад і парк", "Лабіринт", 33, 6, 33, "whls", "Кам'яний", "Живопліт", "Палацовий"),
      SHIP("Сад і парк", "Корабель", 41, 31, 11, "whl", "Вітрильник", "Човен"),
      PRISM("Геометрія", "Коло, циліндр, призма", 21, 7, 21, "whlto", "Коло", "Трикутник", "Прямокутник", "П'ятикутник", "Шестикутник", "Восьмикутник", "Зірка", "Хрест", "Серце"),
      SPHERE("Геометрія", "Куля", 21, 21, 21, "whlto", "Гладка", "З ребрами", "Скляна"),
      PYRAMID("Геометрія", "Піраміда й конус", 27, 15, 27, "whlo", "Гладка", "Східчаста", "З храмом", "Конус", "Шестикутна"),
      POLYHEDRON("Геометрія", "Багатогранник", 23, 23, 23, "whlto", "Октаедр", "Ікосаедр", "Додекаедр", "Ромбічний", "Кубооктаедр"),
      TORUS("Геометрія", "Кільце й вузол", 27, 27, 27, "whlto", "Бублик", "Портал", "Вузол"),
      HELIX("Геометрія", "Спіраль", 15, 31, 15, "wh", "ДНК", "Три нитки", "Пружина"),
      SURFACE("Геометрія", "Крива поверхня", 25, 25, 25, "whlt", "Градирня", "Хвилі", "Гіроїд"),
      GEAR("Геометрія", "Шестерня", 23, 3, 23, "whl", "8 зубців", "12 зубців", "16 зубців"),
      FLOOR("Візерунки й текст", "Підлога", 25, 1, 25, "wl", "Шахівниця", "Ялинка", "Ромби", "Розетка", "Кола", "Меандр", "Плитка", "Цегла"),
      FLAG("Візерунки й текст", "Прапор", 24, 24, 5, "whl", "Україна", "ЄС", "Польща", "Німеччина", "Франція", "Японія", "Швеція", "Литва"),
      LETTER("Візерунки й текст", "Напис", 0, 14, 2, "hlx", "Літери", "На щиті", "З контуром");

      public final String group;
      public final String label;
      public final String[] variants;
      /** How many of the variants have their own geometry; the rest come from the Styles table. */
      final int shapes;
      public final int w, h, l;
      final boolean wild;
      private final String uses;

      GenType(String group, String label, int w, int h, int l, String uses, String... variants) {
         this(group, label, w, h, l, uses, false, variants);
      }

      GenType(String group, String label, int w, int h, int l, String uses, boolean wild, String... variants) {
         this.group = group;
         this.label = label;
         this.w = w;
         this.h = h;
         this.l = l;
         this.uses = uses;
         this.wild = wild;
         String[] more = Styles.names(name());
         this.shapes = variants.length;
         this.variants = java.util.Arrays.copyOf(variants, variants.length + more.length);
         System.arraycopy(more, 0, this.variants, shapes, more.length);
      }

      /** The size a variant looks best at. */
      int[] size(int variant) {
         if (this == BRIDGE) return Bridges.size(variant);
         if (variant >= shapes) return Styles.size(name(), variant - shapes);
         if (this == SHIP && variant == 1) return new int[]{17, 5, 7};
         if (this == GEODESIC && variant == 2) return new int[]{27, 27, 27};
         if (this == TEMPLE && variant == 2) return new int[]{25, 8, 25};
         if (this == TEMPLE && variant == 0) return new int[]{23, 17, 23};
         if (this == WALL && variant == 3) return new int[]{33, 4, 3};
         if (this == TREE && variant == 5) return new int[]{29, 34, 29};
         if (this == SURFACE && variant == 1) return new int[]{31, 13, 31};
         return new int[]{w, h, l};
      }

      public boolean uses(char what) {
         return uses.indexOf(what) >= 0;
      }
   }

   public static class Params {
      public GenType type = GenType.DOME;
      public int variant = 0;
      public int width = 21;
      public int height = 14;
      public int length = 21;
      public int thickness = 1;
      public boolean hollow = true;
      public int seed = 1;
      /** Set only by other generators; the forms tab uses the palette. */
      public BlockEntry primary;
      public BlockEntry secondary;
      public String customText = "";
      public FormPalette palette = new FormPalette();

      String text() {
         return customText == null || customText.trim().isEmpty() ? "ANS" : customText.trim();
      }

      /** Chooses a form together with the size it looks best at. */
      public void choose(GenType type) {
         this.type = type;
         thickness = 1;
         hollow = true;
         resize(type.size(variant = 0));
      }

      /** Another variant; a size the player set stays. */
      public void vary(int next) {
         boolean own = !java.util.Arrays.equals(type.size(variant), new int[]{width, height, length});
         variant = Math.floorMod(next, type.variants.length);
         if (!own) resize(type.size(variant));
      }

      private void resize(int[] size) {
         width = size[0];
         height = size[1];
         length = size[2];
      }

      /** The parts this form has now, in a fixed order. */
      public EnumSet<Part> parts() {
         return sketch(this).parts();
      }
   }
}
