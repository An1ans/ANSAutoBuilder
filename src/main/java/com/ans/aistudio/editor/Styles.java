package com.ans.aistudio.editor;

import com.ans.aistudio.editor.FormSketch.Part;
import java.util.ArrayList;
import java.util.List;

/**
 * More looks of a form, as a table: which of the built-in shapes it grows from, its size, materials and details.
 * A look keeps the number it was added with (saved forms remember it), so rows are only ever appended.
 */
final class Styles {
   private Styles() {
   }

   private static final String STONE = "WALL=stonebrick*10,stonebrick:2*3,cobblestone*2;TRIM=double_stone_slab:8;ROOF=stained_hardened_clay:7;FLOOR=stonebrick;BEAM=log:1;FENCE=cobblestone_wall";
   private static final String MOSS = "WALL=stonebrick*4,stonebrick:1*3,stonebrick:2*2,mossy_cobblestone*2;TRIM=stonebrick:3;ROOF=stained_hardened_clay:13;FLOOR=cobblestone*3,mossy_cobblestone*2;BEAM=log:1;FENCE=cobblestone_wall:1";
   private static final String BRICK = "WALL=brick_block*8,stained_hardened_clay:14*1;TRIM=quartz_block;ROOF=nether_brick;FLOOR=planks:2;BEAM=planks:5;FENCE=nether_brick_fence";
   private static final String SAND = "WALL=sandstone:2*6,sandstone*4;TRIM=sandstone:1;ROOF=stained_hardened_clay:1;FLOOR=sandstone:2;BEAM=sandstone:2;FENCE=fence";
   private static final String MARBLE = "WALL=quartz_block*9,quartz_block:2*1;TRIM=quartz_block:1;ROOF=stained_hardened_clay:11;FLOOR=quartz_block:1;BEAM=quartz_block:2;FENCE=nether_brick_fence";
   private static final String WOOD = "WALL=planks:0*6,planks:2*2;TRIM=log:1;ROOF=planks:1*4,planks:5*1;FLOOR=planks:1;BEAM=log:1;FENCE=fence";
   private static final String DARK = "WALL=planks:5*4,planks:1*2;TRIM=log:1;ROOF=stained_hardened_clay:15;FLOOR=planks:1;BEAM=log2:1;FENCE=nether_brick_fence";
   private static final String ASIA = "WALL=stained_hardened_clay:0;TRIM=stained_hardened_clay:14;ROOF=stained_hardened_clay:15*3,coal_block*1;FLOOR=planks:1;BEAM=stained_hardened_clay:14;FENCE=nether_brick_fence";
   private static final String NETHER = "WALL=nether_brick*8,obsidian*1;TRIM=quartz_block;ROOF=stained_hardened_clay:14;FLOOR=soul_sand*1,nether_brick*4;BEAM=obsidian;FENCE=nether_brick_fence;GLASS=stained_glass:14";
   private static final String ICE = "WALL=packed_ice*3,quartz_block*4,snow*3;TRIM=wool:3;ROOF=stained_hardened_clay:11;FLOOR=quartz_block:1;BEAM=packed_ice;FENCE=iron_bars;GLASS=stained_glass:3";
   private static final String STEEL = "WALL=stone*4,iron_block*1;TRIM=stained_hardened_clay:15;ROOF=stained_hardened_clay:9;FLOOR=double_stone_slab:8;BEAM=iron_block;FENCE=iron_bars;GLASS=stained_glass:3";
   private static final String PINK = "WALL=stained_hardened_clay:6*4,quartz_block*3;TRIM=quartz_block:1;ROOF=stained_hardened_clay:2;FLOOR=planks:2;BEAM=quartz_block:2;FENCE=fence;GLASS=stained_glass:6";
   private static final String COPPER = "WALL=stonebrick;TRIM=stonebrick:3;ROOF=stained_hardened_clay:9*4,stained_hardened_clay:5*1;FLOOR=planks:5;BEAM=planks:5;FENCE=iron_bars";
   private static final String GOLD = "WALL=sandstone:2;TRIM=gold_block;ROOF=gold_block*1,stained_hardened_clay:4*3;FLOOR=quartz_block:1;BEAM=quartz_block:2;FENCE=fence";
   private static final String CIRCUS = "WALL=wool*1;TRIM=wool:14;ROOF=wool:14;CLOTH=wool:14;STRIPE=wool;FENCE=fence;BEAM=log:1";

   /** form, name, base shape, width, height, length, materials, details. */
   private static final Object[][] ROWS = {
      {"ROOF", "Замковий", 2, 21, 16, 21, STONE, "crown bands"}, {"ROOF", "Хата під соломою", 0, 19, 10, 23, "ROOF=hay_block;WALL=stained_hardened_clay:0;TRIM=log:1", "plinth"}, {"ROOF", "Китайський", 4, 25, 13, 25, ASIA, "lamps"}, {"ROOF", "Шато", 3, 21, 14, 27, COPPER, "windows"},
      {"ROOF", "Церковний шпиль", 2, 15, 28, 15, COPPER, ""}, {"ROOF", "Норвезький", 0, 17, 18, 25, DARK, "ribs"}, {"ROOF", "Мексиканський", 1, 23, 8, 19, SAND, "crown"}, {"ROOF", "Скляна оранжерея", 6, 17, 10, 29, "ROOF=glass;WALL=glass;TRIM=iron_block", "ribs"},
      {"ROOF", "Руїна даху", 0, 21, 10, 25, MOSS, "ruin ivy"}, {"ROOF", "Терема", 3, 19, 17, 19, PINK, "bands"}, {"ROOF", "Ангар", 6, 27, 12, 35, STEEL, "ribs"},

      {"DOME", "Мечеть", 1, 25, 26, 25, GOLD, "bands"}, {"DOME", "Капітолій", 0, 27, 24, 27, MARBLE, "ribs windows"}, {"DOME", "Планетарій", 0, 23, 14, 23, STEEL, "ribs"}, {"DOME", "Оранжерея", 3, 29, 16, 29, "ROOF=glass;WALL=glass;TRIM=quartz_block;GLASS=glass", "ribs"},
      {"DOME", "Зіккурат", 4, 27, 18, 27, SAND, "crown"}, {"DOME", "Юрта", 0, 21, 11, 21, "ROOF=wool;WALL=wool;TRIM=log:1", "bands"}, {"DOME", "Крижаний іглу", 0, 15, 9, 15, "ROOF=snow*3,packed_ice*1;WALL=snow;TRIM=packed_ice", ""}, {"DOME", "Руїни собору", 2, 25, 24, 25, MOSS, "ruin ivy"},
      {"DOME", "Темна вежа", 2, 19, 28, 19, NETHER, "ribs lamps"}, {"DOME", "Вітражний", 3, 23, 18, 23, "ROOF=stained_glass:14*1,stained_glass:11*1,stained_glass:4*1;WALL=stained_glass:5;TRIM=coal_block", "ribs"},

      {"TENT", "Базар", 2, 17, 9, 25, "ROOF=wool:1;CLOTH=wool:1;STRIPE=wool;WALL=wool:11", "ribs"}, {"TENT", "Бедуїнський", 1, 25, 10, 19, "ROOF=wool:12;CLOTH=wool:12;STRIPE=wool:7;TRIM=sandstone", "ribs"}, {"TENT", "Лицарський", 1, 15, 17, 15, "CLOTH=wool:11;STRIPE=wool:4;ROOF=wool:11", "lamps"},
      {"TENT", "Ярмарок", 0, 29, 18, 29, "CLOTH=wool:10;STRIPE=wool:4;ROOF=wool:10", "lamps"}, {"TENT", "Польовий шпиталь", 2, 15, 9, 23, "ROOF=wool;CLOTH=wool;STRIPE=wool:14;WALL=wool", "bands"}, {"TENT", "Піратський", 3, 23, 16, 23, "CLOTH=wool:15;STRIPE=wool;ROOF=wool:15", ""},
      {"TENT", "Літнє кафе", 3, 17, 10, 17, "CLOTH=wool:5;STRIPE=wool;ROOF=wool:5", "lamps"}, {"TENT", "Казковий", 1, 19, 20, 19, "CLOTH=wool:2;STRIPE=wool:6;ROOF=wool:10", "lamps"},

      {"ARCH", "Ворота міста", 3, 27, 22, 9, STONE, "crown windows"}, {"ARCH", "Японські торії", 2, 19, 17, 5, ASIA, "ribs"}, {"ARCH", "Мармурова тріумфальна", 3, 31, 26, 9, MARBLE, "bands lamps"}, {"ARCH", "Садова з плющем", 0, 11, 11, 3, WOOD, "ivy lamps"},
      {"ARCH", "Піщана мавританська", 1, 21, 20, 5, SAND, "bands"}, {"ARCH", "Готичний портал", 1, 19, 27, 7, STONE, "windows lamps"}, {"ARCH", "Пекельна брама", 1, 23, 23, 7, NETHER, "crown lamps"}, {"ARCH", "Крижана", 0, 21, 17, 5, ICE, "lamps"},
      {"ARCH", "Метро", 2, 25, 13, 11, STEEL, "ribs"}, {"ARCH", "Цегляна залізнична", 0, 33, 20, 7, BRICK, "bands"},

      {"ARCADE", "Римська крита", 1, 49, 19, 7, SAND, "bands"}, {"ARCADE", "Монастирська", 3, 41, 13, 7, STONE, "plinth lamps"}, {"ARCADE", "Венеційська", 0, 45, 15, 5, PINK, "bands lamps"}, {"ARCADE", "Великий акведук", 2, 81, 27, 5, SAND, "bands"},
      {"ARCADE", "Торговий ряд", 0, 49, 11, 9, BRICK, "lamps windows"}, {"ARCADE", "Заросла", 2, 49, 17, 5, MOSS, "ivy ruin"}, {"ARCADE", "Мавританська", 3, 45, 15, 5, GOLD, "bands"}, {"ARCADE", "Залізна", 0, 41, 12, 5, STEEL, "ribs lamps"},
      {"ARCADE", "Пляжна галерея", 0, 37, 10, 7, ICE, "lamps"},

      {"COLUMN", "Мармурова коринфська", 1, 13, 29, 13, MARBLE, "plinth"}, {"COLUMN", "Єгипетська", 0, 13, 27, 13, SAND, "bands"}, {"COLUMN", "Перемоги", 0, 15, 37, 15, GOLD, "lamps plinth"}, {"COLUMN", "Сакура-ліхтар", 5, 9, 13, 9, ASIA, ""},
      {"COLUMN", "Вуличний стовп", 5, 7, 11, 7, STEEL, ""}, {"COLUMN", "Чорний обеліск", 6, 13, 35, 13, NETHER, "bands"}, {"COLUMN", "Руїна храму", 4, 11, 19, 11, MOSS, "ivy"}, {"COLUMN", "Крижана", 2, 11, 23, 11, ICE, "lamps"},
      {"COLUMN", "Дерев'яна опора", 3, 7, 17, 7, WOOD, "plinth"}, {"COLUMN", "Мармуровий обеліск", 6, 15, 45, 15, MARBLE, "plinth lamps"},

      {"TEMPLE", "Акрополь", 1, 29, 19, 43, MARBLE, "plinth"}, {"TEMPLE", "Піщане святилище", 1, 23, 15, 31, SAND, "bands lamps"}, {"TEMPLE", "Японська кумирня", 0, 19, 15, 19, ASIA, "lamps"}, {"TEMPLE", "Зарослий храм", 1, 23, 15, 29, MOSS, "ivy ruin"},
      {"TEMPLE", "Крижаний палац", 0, 27, 22, 27, ICE, "lamps"}, {"TEMPLE", "Пекельний вівтар", 2, 25, 11, 25, NETHER, "lamps"}, {"TEMPLE", "Мармурова ротонда", 0, 31, 24, 31, GOLD, "plinth"}, {"TEMPLE", "Менгіри", 2, 35, 12, 35, MOSS, "ruin"},

      {"TOWER", "Донжон", 1, 23, 37, 23, STONE, "bands windows"}, {"TOWER", "Біг-Бен", 4, 15, 55, 15, SAND, "bands lamps"}, {"TOWER", "Вежа мага", 2, 13, 48, 13, "WALL=stonebrick;ROOF=stained_hardened_clay:10;TRIM=lapis_block", "windows lamps"}, {"TOWER", "Мінарет", 0, 9, 45, 9, MARBLE, "bands"},
      {"TOWER", "Водонапірна", 0, 17, 29, 17, BRICK, "bands"}, {"TOWER", "Сторожова дерев'яна", 1, 9, 19, 9, WOOD, "ribs lamps"}, {"TOWER", "Червоний маяк", 3, 17, 45, 17, "WALL=wool:14;TRIM=wool;STRIPE=wool", "bands"}, {"TOWER", "Темна цитадель", 2, 19, 53, 19, NETHER, "crown lamps"},
      {"TOWER", "Крижаний шпиль", 2, 15, 45, 15, ICE, "lamps"}, {"TOWER", "Руїна вежі", 0, 17, 29, 17, MOSS, "ruin ivy"}, {"TOWER", "Голландський вітряк", 6, 21, 33, 21, BRICK, "bands"}, {"TOWER", "Храмова пагода", 5, 23, 47, 23, ASIA, "lamps"}, {"TOWER", "Казкова", 2, 13, 34, 13, PINK, "windows lamps"},

      {"TWIST", "Скляна спіраль", 0, 19, 64, 19, "WALL=stained_glass:3;TRIM=quartz_block;GLASS=stained_glass:3", ""}, {"TWIST", "Чорний моноліт", 1, 23, 56, 23, NETHER, "bands"}, {"TWIST", "Золота вежа", 2, 21, 60, 21, GOLD, "bands lamps"}, {"TWIST", "Бетонний", 3, 25, 49, 19, STEEL, "windows"},
      {"TWIST", "Крижаний бур", 1, 17, 48, 17, ICE, "lamps"},

      {"WALL", "Фортечний мур", 0, 41, 17, 9, STONE, "plinth lamps"}, {"WALL", "Піщана фортеця", 1, 41, 19, 9, SAND, "bands"}, {"WALL", "Японська огорожа", 3, 33, 6, 3, ASIA, "lamps"}, {"WALL", "Велика стіна", 0, 63, 15, 9, BRICK, "lamps"},
      {"WALL", "Руїни стіни", 0, 37, 13, 7, MOSS, "ruin ivy"}, {"WALL", "Темні ворота", 1, 45, 21, 11, NETHER, "lamps"}, {"WALL", "Крижана стіна", 0, 41, 25, 7, ICE, ""}, {"WALL", "Садова цегляна", 3, 33, 5, 3, BRICK, "ivy lamps"},
      {"WALL", "Дерев'яний палісад", 2, 37, 9, 3, DARK, "lamps"}, {"WALL", "Паркан ранчо", 3, 33, 4, 3, WOOD, ""},

      {"STAIRS", "Мармурові палацові", 0, 27, 14, 21, MARBLE, "lamps"}, {"STAIRS", "Замкові", 0, 15, 12, 17, STONE, "lamps"}, {"STAIRS", "Королівські розгалужені", 1, 37, 18, 23, GOLD, "lamps"}, {"STAIRS", "Амфітеатр", 2, 37, 11, 21, SAND, ""},
      {"STAIRS", "Ґанок", 3, 17, 6, 11, WOOD, "lamps"}, {"STAIRS", "Піраміда-вхід", 3, 27, 14, 15, MOSS, "ivy"}, {"STAIRS", "Темні сходи", 1, 29, 15, 19, NETHER, "lamps"}, {"STAIRS", "Крижані", 2, 27, 9, 15, ICE, ""},

      {"SPIRAL", "Маякові", 0, 9, 31, 9, MARBLE, "lamps"}, {"SPIRAL", "Дерев'яні гвинтові", 1, 9, 17, 9, WOOD, ""}, {"SPIRAL", "Подвійні мармурові", 2, 15, 25, 15, MARBLE, "lamps"}, {"SPIRAL", "Замкова вежа", 3, 13, 31, 13, STONE, "windows"},
      {"SPIRAL", "Пекельний колодязь", 3, 17, 35, 17, NETHER, "lamps"}, {"SPIRAL", "Залізна пожежна", 0, 7, 21, 7, STEEL, ""},

      {"TUNNEL", "Метро", 0, 15, 13, 41, STEEL, "ribs lamps"}, {"TUNNEL", "Цегляний колектор", 0, 9, 9, 31, BRICK, "ribs"}, {"TUNNEL", "Печерний", 1, 13, 11, 35, MOSS, "ivy"}, {"TUNNEL", "Скляний під водою", 0, 11, 10, 31, "WALL=glass;TRIM=quartz_block;GLASS=glass", "ribs lamps"},
      {"TUNNEL", "Крижаний", 1, 11, 10, 27, ICE, "lamps"}, {"TUNNEL", "Штольня з золотом", 2, 9, 7, 31, "WALL=stone*8,gold_ore*1,coal_ore*1;TRIM=log:1;BEAM=log:1", "lamps"}, {"TUNNEL", "Собор-галерея", 1, 17, 17, 41, STONE, "ribs windows"},

      {"FOUNTAIN", "Площа з чашею", 0, 23, 11, 23, MARBLE, "lamps"}, {"FOUNTAIN", "Три яруси", 1, 19, 17, 19, MARBLE, "plinth"}, {"FOUNTAIN", "Східний басейн", 2, 21, 7, 21, ASIA, "lamps"}, {"FOUNTAIN", "Піщаний оазис", 0, 17, 9, 17, SAND, ""},
      {"FOUNTAIN", "Замшілий", 1, 15, 11, 15, MOSS, "ivy ruin"}, {"FOUNTAIN", "Золотий палацовий", 3, 25, 15, 25, GOLD, "lamps"}, {"FOUNTAIN", "Лавовий", 0, 15, 9, 15, "WALL=nether_brick;TRIM=obsidian;WATER=lava", "lamps"}, {"FOUNTAIN", "Крижаний", 1, 15, 13, 15, ICE, ""},
      {"FOUNTAIN", "Сільський колодязь", 2, 7, 7, 7, WOOD, ""}, {"FOUNTAIN", "Паркова колона", 3, 11, 13, 11, STONE, "lamps"},

      {"GAZEBO", "Мармурова ротонда", 0, 15, 14, 15, MARBLE, "lamps"}, {"GAZEBO", "Чайний будиночок", 2, 17, 13, 17, ASIA, "lamps"}, {"GAZEBO", "Садова пергола", 1, 13, 9, 13, WOOD, "ivy"}, {"GAZEBO", "Зимова", 0, 13, 12, 13, ICE, "lamps"},
      {"GAZEBO", "Вікторіанська", 0, 17, 15, 17, COPPER, "lamps"}, {"GAZEBO", "Весільна", 0, 13, 13, 13, PINK, "ivy lamps"}, {"GAZEBO", "Музична естрада", 1, 21, 13, 21, BRICK, "lamps"}, {"GAZEBO", "Забута в лісі", 1, 13, 12, 13, MOSS, "ivy ruin"},
      {"GAZEBO", "Павільйон на колонах", 2, 21, 16, 21, GOLD, "plinth"},

      {"MAZE", "Піщаний", 0, 33, 5, 33, SAND, "lamps"}, {"MAZE", "Крижаний", 0, 33, 5, 33, ICE, "lamps"}, {"MAZE", "Пекельний", 0, 41, 6, 41, NETHER, "lamps"}, {"MAZE", "Великий живопліт", 1, 49, 4, 49, "", "lamps"}, {"MAZE", "Руїни лабіринту", 2, 33, 6, 33, MOSS, "ruin ivy"},

      {"SHIP", "Галеон", 0, 57, 41, 15, DARK, "lamps"}, {"SHIP", "Вікінгів", 0, 33, 21, 9, "WALL=planks:1;TRIM=log:1;CLOTH=wool:14;STRIPE=wool", "lamps"}, {"SHIP", "Піратський", 0, 41, 31, 11, "WALL=planks:5;TRIM=log2:1;CLOTH=wool:15;STRIPE=wool", "lamps"},
      {"SHIP", "Білий вітрильник", 0, 45, 35, 11, "WALL=quartz_block;TRIM=planks:2;CLOTH=wool:11;STRIPE=wool", ""}, {"SHIP", "Рибальський човен", 1, 13, 4, 5, WOOD, ""}, {"SHIP", "Гондола", 1, 25, 5, 5, "WALL=wool:15;TRIM=gold_block", "lamps"}, {"SHIP", "Баржа", 1, 31, 7, 11, STEEL, "lamps"},
   };

   /** The names added for a form, in order. */
   static String[] names(String form) {
      List<String> names = new ArrayList<>();
      for (Object[] row : ROWS) if (row[0].equals(form)) names.add((String)row[1]);
      return names.toArray(new String[0]);
   }

   /** The row of the n-th added look of a form. */
   private static Object[] row(String form, int n) {
      for (Object[] row : ROWS) if (row[0].equals(form) && n-- == 0) return row;
      throw new IllegalArgumentException(form);
   }

   static int base(String form, int n) {
      return (Integer)row(form, n)[2];
   }

   static int[] size(String form, int n) {
      Object[] row = row(form, n);
      return new int[]{(Integer)row[3], (Integer)row[4], (Integer)row[5]};
   }

   static String materials(String form, int n) {
      return (String)row(form, n)[6];
   }

   /** Adds the row's details to a finished shape. */
   static void detail(FormSketch s, String form, int n) {
      for (String what : ((String)row(form, n)[7]).split(" ")) {
         if (what.equals("crown")) crown(s);
         else if (what.equals("lamps")) lamps(s);
         else if (!what.isEmpty()) repaint(s, what);
      }
   }

   private static boolean solid(Part part) {
      return part == Part.WALL || part == Part.ROOF;
   }

   private static void repaint(FormSketch s, String what) {
      for (int y = 0; y < s.h; y++) for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         Part part = s.part(x, y, z);
         if (!solid(part)) continue;
         switch (what) {
            case "bands": if (y % 5 == 4) s.set(x, y, z, Part.TRIM, s.shape(x, y, z)); break;
            case "ribs": if ((s.w >= s.l ? x : z) % 4 == 0) s.set(x, y, z, Part.TRIM, s.shape(x, y, z)); break;
            case "plinth": if (y < Math.max(1, s.h / 8)) s.set(x, y, z, Part.TRIM, s.shape(x, y, z)); break;
            case "windows": if (y % 6 >= 2 && y % 6 <= 3 && y < s.h - 2 && (x + z) % 4 == 1 && s.shape(x, y, z) == 0) s.set(x, y, z, Part.GLASS); break;
            case "ivy": if (FormSketch.hash(x, y, z, 71) < 0.16 && s.shape(x, y, z) == 0) s.set(x, y, z, Part.LEAF); break;
            // the higher a block, the likelier it has fallen
            case "ruin": if (FormSketch.hash(x, y / 2, z, 37) < 0.75 * y / s.h - 0.15) s.set(x, y, z, Part.AIR); break;
            default: throw new IllegalArgumentException(what);
         }
      }
   }

   /** Top block of a column, or -1. */
   private static int top(FormSketch s, int x, int z) {
      for (int y = s.h - 1; y >= 0; y--) if (!s.empty(x, y, z)) return y;
      return -1;
   }

   /** Battlements: every other top block on the outer edge of the shape gets one above it, where there is room. */
   private static void crown(FormSketch s) {
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         int y = top(s, x, z);
         if (y < 0 || (x + z) % 2 != 0 || !edge(s, x, z)) continue;
         if (y + 1 < s.h) s.set(x, y + 1, z, Part.TRIM);
         else s.set(x, y, z, Part.AIR);
      }
   }

   private static boolean edge(FormSketch s, int x, int z) {
      return x == 0 || z == 0 || x == s.w - 1 || z == s.l - 1 || top(s, x - 1, z) < 0 || top(s, x + 1, z) < 0 || top(s, x, z - 1) < 0 || top(s, x, z + 1) < 0;
   }

   /** Lights set into the tops, spread out. */
   private static void lamps(FormSketch s) {
      int step = Math.max(3, Math.min(s.w, s.l) / 4), found = 0;
      int[] highest = {-1, 0, 0};
      for (int z = 0; z < s.l; z++) for (int x = 0; x < s.w; x++) {
         int y = top(s, x, z);
         if (y > highest[0]) highest = new int[]{y, x, z};
         if (y >= 0 && x % step == 0 && z % step == 0 && solid(s.part(x, y, z)) | s.part(x, y, z) == Part.TRIM) {
            s.set(x, y, z, Part.LIGHT);
            found++;
         }
      }
      if (found == 0 && highest[0] >= 0) s.set(highest[1], highest[0], highest[2], Part.LIGHT);
   }
}
