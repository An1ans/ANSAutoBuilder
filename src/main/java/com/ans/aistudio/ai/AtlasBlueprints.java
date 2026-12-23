package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.AdvancedGenerators;
import java.util.List;

final class AtlasBlueprints {
   private static final String[] CATS = new String[]{"Транспорт", "Інтер'єри", "Фентезі", "Ландшафт", "Житло", "Місто", "Історія", "Космос"};
   private static final String[][] NAMES = new String[][]{
      {"Залізничний вокзал", "Трамвайне депо", "Морський термінал", "Вертолітний майданчик", "Естакада монорейки"},
      {"Музей із ротондою", "Архів із галереями", "Оранжерея", "Концертна зала", "Серверна з рядами стійок"},
      {"Кришталевий грот", "Портал чарівників", "Підвісна цитадель", "Храм лісових духів", "Брама дракона"},
      {"Гірський водоспад", "Тераси саду", "Архіпелаг", "Кратер вулкана", "Лабіринт живоплоту"},
      {"Атріумний дім", "Будинок на палях", "Міський таунхаус", "Вілла з басейном", "Гірська резиденція"},
      {"Вежа з терасами", "Ботанічний інститут", "Кінотеатр", "Пожежна частина", "Відкритий амфітеатр"},
      {"Римські терми", "Критий караван-сарай", "Храм на східчастій платформі", "Середньовічна кузня", "Оборонна стіна зі сторожівнями"},
      {"Місячний шлюз", "Орбітальна житлова секція", "Радарний масив", "Телескоп-рефлектор", "Планетарна станція"}
   };
   private static final int W = 49;
   private static final int H = 31;
   private static final int L = 43;

   static void register(List<OfflinePresetLibrary.PresetInfo> var0) {
      for (int var1 = 0; var1 < CATS.length; var1++) {
         for (int var2 = 0; var2 < NAMES[var1].length; var2++) {
            int var3 = var1 * 5 + var2;
            var0.add(new OfflinePresetLibrary.PresetInfo("Atlas_" + (var3 + 1), NAMES[var1][var2], CATS[var1], "atlas" + var3, 49, 31, 43, "", "", "", "", ""));
         }
      }
   }

   static StudioDocument build(int var0, String var1) {
      Architecture var2 = new Architecture(var1, 49, 31, 43, (var0 / 5 + var0) % 8);
      BlockEntry var3 = Architecture.block("stone");
      BlockEntry var4 = Architecture.block("stained_glass:11");
      BlockEntry var5 = Architecture.block("grass");
      BlockEntry var6 = Architecture.block("leaves:4");
      BlockEntry var7 = Architecture.block("sandstone");
      BlockEntry var8 = Architecture.block("snow");
      BlockEntry var9 = Architecture.block("stained_glass:3");
      BlockEntry var10 = Architecture.block("iron_block");
      byte var11 = 24;
      byte var12 = 21;
      switch (var0) {
         case 0:
            for (int var147 : new int[]{9, 31}) {
               var2.slab(var147, 2, var147 + 7, 40, 0, var2.floor);
               var2.slab(var147 + 3, 2, var147 + 3, 40, 1, var10);
            }

            var2.hall(17, 3, 30, 39, 8, 3);
            var2.box(18, 1, 3, 29, 5, 39, var2.air);

            for (byte var67 = 5; var67 < 40; var67 += 7) {
               var2.bridge(8, var67, 39, var67 + 2, 5);
            }
            break;
         case 1:
            var2.hall(3, 7, 45, 39, 9, 2);

            for (byte var65 = 8; var65 < 45; var65 += 9) {
               var2.box(var65 - 2, 1, 7, var65 + 2, 5, 7, var2.air);
               var2.slab(var65, 2, var65, 36, 1, var10);
               var2.gantry(var65 - 2, 12, var65 + 2, 34, 7);
            }
            break;
         case 2:
            var2.slab(0, 0, 48, 42, 0, var4);
            var2.slab(0, 0, 48, 9, 1, var2.floor);
            var2.hall(3, 1, 23, 8, 5, 1);

            for (int var146 : new int[]{10, 24, 38}) {
               var2.slab(var146 - 3, 10, var146 + 3, 38, 1, var2.floor);
               var2.gantry(var146 - 3, 15, var146 + 3, 22, 12);
               var2.bridge(var146, 23, var146 + 7, 25, 12);
            }
            break;
         case 3:
            var2.hall(4, 5, 18, 37, 10, 0);
            var2.gantry(20, 10, 45, 33, 8);
            var2.circle(32, 21, 10, 9, var2.floor, false);
            var2.circle(32, 21, 9, 10, var10, true);
            var2.slab(29, 17, 29, 25, 10, var10);
            var2.slab(35, 17, 35, 25, 10, var10);
            var2.slab(29, 21, 35, 21, 10, var10);
            var2.bridge(15, 19, 22, 23, 9);
            break;
         case 4:
            for (int var145 : new int[]{4, 18, 32}) {
               var2.gantry(3, var145, 45, var145 + 4, 9);
               var2.slab(0, var145 + 2, 48, var145 + 2, 10, var10);
            }

            var2.hall(15, 9, 33, 30, 6, 0);
            var2.bridge(22, 4, 26, 36, 11);
            break;
         case 5:
            var2.dome(var11, var12, 13, 15);
            var2.hall(2, 10, 11, 32, 8, 3);
            var2.hall(37, 10, 46, 32, 8, 3);
            var2.bridge(11, 20, 37, 22, 1);

            for (byte var62 = 15; var62 < 35; var62 += 6) {
               var2.box(var62, 1, 14, var62 + 2, 2, 16, var2.accent);
               var2.box(var62, 1, 26, var62 + 2, 2, 28, var2.accent);
            }
            break;
         case 6:
            var2.hall(3, 4, 45, 38, 15, 1);

            for (int var143 : new int[]{1, 7, 13}) {
               for (int var172 : new int[]{7, 12, 17, 31, 36, 41}) {
                  var2.box(var172, var143, 9, var172 + 1, var143 + 4, 34, var2.wall);

                  for (byte var173 = 10; var173 < 34; var173 += 4) {
                     var2.box(var172, var143 + 1, var173, var172 + 1, var143 + 2, var173 + 1, var2.accent);
                  }
               }
            }

            for (int var144 : new int[]{6, 12}) {
               var2.slab(5, 6, 18, 36, var144, var2.floor);
               var2.slab(30, 6, 43, 36, var144, var2.floor);
               var2.bridge(18, 6, 30, 9, var144);
            }
            break;
         case 7:
            var2.dome(var11, var12, 18, 17);

            for (byte var59 = 10; var59 <= 38; var59 += 7) {
               for (byte var95 = 10; var95 < 35; var95 += 7) {
                  if (Math.hypot(var59 - var11, var95 - var12) < 14.0) {
                     var2.slab(var59 - 2, var95 - 2, var59 + 2, var95 + 2, 1, var5);
                     var2.post(var59, var95, 5, var2.frame);
                     var2.box(var59 - 1, 5, var95 - 1, var59 + 1, 7, var95 + 1, var6);
                  }
               }
            }

            var2.pond(20, 18, 28, 24);
            break;
         case 8:
            var2.hall(3, 3, 45, 39, 15, 3);
            var2.slab(8, 26, 40, 35, 4, var2.frame);
            var2.box(8, 5, 34, 40, 10, 35, var2.accent);

            for (byte var58 = 9; var58 < 25; var58 += 3) {
               for (byte var94 = 8; var94 <= 40; var94 += 4) {
                  var2.box(var94, 1, var58, var94 + 2, 2, var58, var2.accent);
               }
            }
            break;
         case 9:
            var2.hall(3, 4, 45, 38, 8, 0);

            for (byte var57 = 8; var57 <= 40; var57 += 8) {
               for (byte var93 = 11; var93 < 35; var93 += 6) {
                  var2.box(var57, 1, var93, var57 + 2, 6, var93 + 2, var2.frame);

                  for (int var121 = 1; var121 <= 6; var121++) {
                     var2.d.setBlockRaw(var57 + 1, var121, var93, var121 % 2 == 0 ? var2.light : var10);
                  }
               }
            }

            var2.gantry(8, 8, 40, 36, 7);
            break;
         case 10:
            for (int var55 = 1; var55 < 48; var55++) {
               for (int var91 = 1; var91 < 42; var91++) {
                  int var119 = Math.min(Math.min(var55, 48 - var55), Math.min(var91, 42 - var91));
                  var2.box(var55, 0, var91, var55, 2, var91, var3);
                  if (var119 < 6) {
                     var2.box(var55, 3, var91, var55, Math.min(26, 7 + (6 - var119) * 3 + (var55 * 19 + var91 * 7 & 3)), var91, var3);
                  }
               }
            }

            for (int var56 = 0; var56 < 12; var56++) {
               int var92 = 7 + var56 * 11 % 35;
               int var120 = 7 + var56 * 17 % 29;

               for (int var142 = 3; var142 < 8 + var56 % 5; var142++) {
                  var2.circle(var92, var120, Math.max(1, 3 - var142 / 4), var142, var9, false);
               }
            }

            var2.pond(19, 17, 29, 25);
            break;
         case 11:
            var2.circle(var11, var12, 17, 0, var2.floor, false);

            for (int var53 = 1; var53 <= 24; var53++) {
               double var89 = (var53 - 13) / 12.0;
               int var140 = (int)(10.0 * Math.sqrt(Math.max(0.0, 1.0 - var89 * var89)));

               for (int var155 = var11 - var140; var155 <= var11 + var140; var155++) {
                  if (Math.abs(var155 - var11) >= var140 - 1 || var53 >= 23) {
                     var2.box(var155, var53, var12 - 1, var155, var53, var12 + 1, var9);
                  }
               }
            }

            for (int var141 : new int[]{8, 40}) {
               var2.tank(var141, var12, 4, 16);
               var2.circle(var141, var12, 6, 17, var2.accent, true);
            }
            break;
         case 12:
            for (int var139 : new int[]{10, 38}) {
               for (int var171 : new int[]{10, 32}) {
                  var2.gantry(var139 - 4, var171 - 4, var139 + 4, var171 + 4, 19);
                  var2.box(var139 - 3, 20, var171 - 3, var139 + 3, 25, var171 + 3, var2.wall);
                  var2.box(var139, 21, var171 - 3, var139, 24, var171 - 3, var2.glass);
               }
            }

            var2.bridge(10, 10, 38, 13, 20);
            var2.bridge(10, 29, 38, 32, 20);
            var2.bridge(10, 10, 13, 32, 20);
            var2.bridge(35, 10, 38, 32, 20);
            var2.gantry(19, 16, 29, 26, 17);
            var2.circle(var11, var12, 6, 18, var2.floor, false);
            break;
         case 13:
            var2.circle(var11, var12, 14, 0, var5, false);
            var2.hall(17, 14, 31, 28, 7, 1);

            for (int var51 = 0; var51 < 8; var51++) {
               double var87 = var51 * Math.PI / 4.0;
               int var138 = var11 + (int)Math.round(16.0 * Math.sin(var87));
               int var153 = var12 + (int)Math.round(16.0 * Math.cos(var87));
               var2.post(var138, var153, 18, var2.frame);

               for (int var160 = 12; var160 < 20; var160++) {
                  var2.circle(var138, var153, Math.max(2, 5 - (var160 - 12) / 3), var160, var6, false);
               }
            }

            var2.slab(22, 2, 26, 14, 0, var2.floor);
            break;
         case 14:
            for (int var137 : new int[]{9, 39}) {
               var2.tank(var137, var12, 5, 14);

               for (int var152 = 15; var152 < 24; var152++) {
                  var2.circle(var137, var12, Math.max(1, 5 - (var152 - 15) / 2), var152, var2.frame, true);
               }
            }

            for (int var50 = 9; var50 <= 39; var50++) {
               int var86 = 15 + (int)(5.0 * Math.sin((var50 - 9) * Math.PI / 30.0));
               var2.box(var50, var86, var12 - 2, var50, var86 + 3, var12 + 2, var2.wall);

               for (int var116 = var12 - 5; var116 < var12 + 6; var116 += 10) {
                  var2.d.setBlockRaw(var50, var86 + 2, var116, var2.accent);
               }
            }

            var2.slab(14, var12 - 3, 34, var12 + 3, 0, var2.floor);
            break;
         case 15:
            for (int var47 = 0; var47 < 49; var47++) {
               for (int var84 = 0; var84 < 43; var84++) {
                  int var114 = (int)(3.0 + 15.0 * Math.exp(-Math.pow((var84 - 25) / 10.0, 2.0)) * (0.8 + 0.2 * Math.cos(var47 * 0.2)));
                  var2.box(var47, 0, var84, var47, var114, var84, var3);
                  var2.d.setBlockRaw(var47, var114, var84, var47 >= 21 && var47 <= 27 ? var4 : var5);
               }
            }

            for (int var48 = 2; var48 < 16; var48++) {
               var2.box(22, var48, 12, 26, var48, 13 + var48 * 8 / 16, var4);
            }

            var2.pond(17, 2, 31, 12);
            break;
         case 16:
            for (int var45 = 0; var45 < 6; var45++) {
               int var83 = var45 * 3;
               var2.box(var45 * 3, 0, var45 * 3, 48 - var45 * 3, var83, 42 - var45 * 3, var3);
               var2.slab(var45 * 3, var45 * 3, 48 - var45 * 3, 42 - var45 * 3, var83, var5);
            }

            for (int var46 = 1; var46 < 17; var46++) {
               var2.box(var11 - 1, var46, 1 + var46, var11 + 1, var46, 3 + var46, var2.floor);
            }

            var2.pond(19, 17, 29, 25);
            break;
         case 17:
         case 18:
         case 19:
            AdvancedGenerators.Params var44 = new AdvancedGenerators.Params();
            var44.width = 49;
            var44.height = 31;
            var44.length = 43;
            var44.hollow = false;
            var44.type = var0 == 19 ? AdvancedGenerators.GenType.MAZE : AdvancedGenerators.GenType.LANDSCAPE;
            var44.variant = var0 == 17 ? 3 : (var0 == 18 ? 2 : 1);
            var44.primary = var0 == 19 ? var6 : var3;
            var44.secondary = var0 == 19 ? var2.floor : var5;
            StudioDocument var82 = AdvancedGenerators.generate(var44);

            for (int var113 = 0; var113 < 49; var113++) {
               for (int var136 = 0; var136 < var82.getHeight(); var136++) {
                  for (int var151 = 0; var151 < 43; var151++) {
                     var2.d.setBlockRaw(var113, var136, var151, var82.getBlock(var113, var136, var151));
                  }
               }
            }
            break;
         case 20:
            for (int[] var135 : new int[][]{{4, 5, 18, 37}, {30, 5, 44, 37}, {18, 5, 30, 15}, {18, 27, 30, 37}}) {
               var2.hall(var135[0], var135[1], var135[2], var135[3], 6, 0);
            }

            var2.pond(19, 16, 29, 26);
            break;
         case 21:
            var2.slab(0, 0, 48, 42, 0, var4);

            for (int var134 : new int[]{8, 30}) {
               for (int var170 : new int[]{12, 30}) {
                  var2.gantry(var134, var170, var134 + 10, var170 + 8, 7);
                  var2.box(var134, 8, var170, var134 + 10, 13, var170 + 8, var2.wall);
                  var2.box(var134 + 1, 9, var170 + 1, var134 + 9, 12, var170 + 7, var2.air);
                  var2.box(var134 + 3, 10, var170, var134 + 7, 12, var170, var2.glass);
               }
            }

            var2.bridge(0, 19, 40, 23, 7);
            var2.bridge(13, 12, 17, 30, 7);
            var2.bridge(35, 12, 39, 30, 7);
            break;
         case 22:
            for (byte var41 = 3; var41 < 44; var41 += 11) {
               var2.hall(var41, 8, var41 + 9, 34, 12, 1);
               var2.slab(var41 + 1, 9, var41 + 8, 33, 6, var2.floor);
               var2.box(var41 + 3, 7, 8, var41 + 6, 9, 8, var2.glass);
            }

            var2.slab(0, 3, 48, 6, 0, var2.floor);
            break;
         case 23:
            var2.hall(5, 4, 30, 23, 6, 0);
            var2.hall(5, 19, 14, 37, 9, 0);
            var2.pond(19, 25, 45, 38);
            var2.bridge(14, 25, 19, 28, 1);
            var2.box(32, 1, 6, 44, 5, 15, var2.glass);
            var2.slab(31, 5, 45, 16, 6, var2.frame);
            break;
         case 24:
            for (int var39 = 0; var39 < 43; var39++) {
               int var78 = (int)(12.0 + 10.0 * Math.sin(var39 * Math.PI / 85.0));

               for (int var110 = 0; var110 < 31; var110++) {
                  var2.box(var110, 0, var39, var110, Math.max(0, var78 - var110 / 2), var39, var3);
               }
            }

            var2.hall(15, 10, 39, 32, 9, 1);

            for (byte var40 = 15; var40 <= 39; var40 += 8) {
               for (byte var79 = 10; var79 <= 32; var79 += 7) {
                  var2.post(var40, var79, 1, var2.frame);
               }
            }

            var2.bridge(39, 18, 48, 23, 4);
            break;
         case 25:
            for (int var38 = 0; var38 < 5; var38++) {
               int var77 = var38 * 6;
               int var109 = 4 + var38 * 3;
               int var133 = 4 + var38 * 2;
               var2.box(var109, var77, var133, 44 - var38 * 3, var77 + 5, 38 - var38 * 2, var2.glass);
               var2.box(var109 + 1, var77 + 1, var133 + 1, 43 - var38 * 3, var77 + 4, 37 - var38 * 2, var2.air);
               var2.slab(var109 - 1, var133 - 1, 45 - var38 * 3, 39 - var38 * 2, var77, var2.floor);
            }
            break;
         case 26:
            var2.hall(2, 4, 15, 38, 7, 0);
            var2.hall(33, 4, 46, 38, 7, 0);
            var2.dome(var11, var12, 9, 17);
            var2.bridge(15, 20, 33, 22, 1);

            for (byte var37 = 9; var37 < 36; var37 += 7) {
               var2.pond(18, var37, 21, var37 + 3);
               var2.pond(27, var37, 30, var37 + 3);
            }
            break;
         case 27:
            var2.hall(3, 3, 45, 39, 11, 0);
            var2.box(8, 4, 36, 40, 10, 36, var10);
            var2.slab(7, 32, 41, 36, 1, var2.frame);

            for (byte var36 = 9; var36 < 31; var36 += 3) {
               for (byte var76 = 8; var76 < 41; var76 += 4) {
                  var2.box(var76, (30 - var36) / 7 + 1, var36, var76 + 2, (30 - var36) / 7 + 2, var36, var2.accent);
               }
            }

            var2.box(10, 1, 3, 38, 5, 3, var2.glass);
            break;
         case 28:
            var2.hall(3, 4, 36, 31, 9, 0);

            for (byte var35 = 7; var35 < 35; var35 += 9) {
               var2.box(var35, 1, 4, var35 + 5, 6, 4, var2.air);
            }

            var2.tank(41, 26, 5, 24);
            var2.slab(3, 33, 45, 39, 0, var2.floor);
            var2.gantry(36, 13, 45, 18, 6);
            break;
         case 29:
            for (byte var33 = 20; var33 >= 8; var33 -= 2) {
               for (int var75 = 3; var75 < 46; var75++) {
                  for (int var108 = 4; var108 < 39; var108++) {
                     if (Math.hypot(var75 - var11, var108 - var12) <= var33 && Math.hypot(var75 - var11, var108 - var12) > var33 - 2 && var108 < var12 + 9) {
                        var2.box(var75, 0, var108, var75, (var33 - 8) / 2, var108, var2.floor);
                     }
                  }
               }
            }

            var2.slab(14, var12 + 8, 34, var12 + 18, 2, var2.frame);

            for (byte var34 = 14; var34 <= 34; var34 += 5) {
               var2.post(var34, var12 + 18, 7, var2.frame);
            }
            break;
         case 30:
            var2.hall(5, 4, 43, 39, 9, 3);

            for (int var132 : new int[]{9, 30}) {
               for (int var169 : new int[]{11, 25}) {
                  var2.pond(var132, var169, var132 + 9, var169 + 8);
               }
            }

            for (byte var32 = 6; var32 < 43; var32 += 6) {
               var2.post(var32, var12, 9, var2.frame);
            }
            break;
         case 31:
            var2.slab(2, 2, 46, 40, 0, var2.floor);

            for (int[] var131 : new int[][]{{3, 3, 14, 39}, {34, 3, 45, 39}, {14, 3, 34, 12}, {14, 30, 34, 39}}) {
               var2.hall(var131[0], var131[1], var131[2], var131[3], 7, 3);
            }

            var2.box(22, 1, 3, 26, 5, 3, var2.air);
            var2.pond(19, 16, 29, 26);
            break;
         case 32:
            for (int var28 = 0; var28 < 6; var28++) {
               var2.box(var28 * 3, var28 * 2, var28 * 3, 48 - var28 * 3, var28 * 2 + 1, 42 - var28 * 3, var2.floor);
            }

            for (int var130 : new int[]{17, 31}) {
               for (int var168 : new int[]{16, 26}) {
                  var2.box(var130, 12, var168, var130, 21, var168, var2.frame);
               }
            }

            var2.slab(15, 14, 33, 28, 22, var2.wall);
            var2.box(24, 23, 21, 24, 26, 21, var2.accent);
            break;
         case 33:
            var2.hall(6, 5, 31, 34, 7, 1);
            var2.stack(26, 26, 17);
            var2.box(22, 1, 23, 30, 4, 29, var2.wall);
            var2.box(24, 1, 23, 28, 2, 23, var2.accent);
            var2.gantry(33, 12, 44, 25, 7);
            var2.slab(35, 15, 42, 22, 2, var10);
            break;
         case 34:
            var2.box(0, 0, 18, 48, 7, 24, var2.wall);

            for (byte var26 = 1; var26 < 49; var26 += 3) {
               var2.slab(var26, 18, var26 + 1, 24, 8, var2.frame);
            }

            for (int var129 : new int[]{8, 40}) {
               var2.tank(var129, var12, 5, 15);
            }

            var2.box(22, 1, 18, 26, 5, 24, var2.air);
            var2.bridge(8, 20, 40, 22, 9);
            break;
         case 35:
            var2.hall(3, 14, 45, 28, 9, 3);

            for (int var128 : new int[]{11, 37}) {
               var2.box(var128, 1, 14, var128 + 2, 8, 28, var2.frame);
               var2.box(var128 + 1, 2, 18, var128 + 1, 6, 24, var2.air);
            }

            var2.tank(var11, 7, 5, 15);
            var2.tank(var11, 35, 5, 15);
            break;
         case 36:
            var2.gantry(6, 8, 42, 34, 10);
            var2.hall(8, 10, 21, 32, 9, 3);
            var2.hall(27, 10, 40, 32, 9, 3);
            var2.bridge(21, 19, 27, 23, 7);
            var2.slab(1, 2, 47, 6, 11, var9);
            var2.slab(1, 36, 47, 40, 11, var9);
            break;
         case 37:
            for (int var127 : new int[]{9, 24, 39}) {
               for (int var20 : new int[]{10, 32}) {
                  var2.post(var127, var20, 14, var2.frame);

                  for (int var21 = -6; var21 <= 6; var21++) {
                     for (int var22 = -6; var22 <= 6; var22++) {
                        if (var21 * var21 + var22 * var22 <= 36) {
                           var2.d.setBlockRaw(var127 + var21, 14 + (var21 * var21 + var22 * var22) / 12, var20 + var22, var10);
                        }
                     }
                  }

                  var2.d.setBlockRaw(var127, 20, var20, var2.light);
               }
            }
            break;
         case 38:
            var2.tank(var11, var12, 7, 9);

            for (int var23 = 5; var23 < 44; var23++) {
               for (int var68 = 3; var68 < 40; var68++) {
                  double var101 = Math.hypot(var23 - var11, var68 - var12);
                  if (var101 <= 17.0) {
                     var2.d.setBlockRaw(var23, 10 + (int)(var101 * var101 / 28.0), var68, var10);
                  }
               }
            }

            var2.box(var11, 10, var12, var11, 23, var12, var2.frame);
            var2.circle(var11, var12, 3, 24, var2.glass, true);
            break;
         case 39:
            var2.dome(var11, var12, 10, 12);

            for (int[] var16 : new int[][]{{8, 8}, {40, 8}, {8, 34}, {40, 34}}) {
               var2.tank(var16[0], var16[1], 5, 9);
               var2.bridge(Math.min(var16[0], var11), var16[1], Math.max(var16[0], var11), var16[1] + 2, 3);
            }

            var2.bridge(var11 - 1, 8, var11 + 1, 34, 3);
            var2.gantry(4, 17, 12, 25, 12);
            var2.gantry(36, 17, 44, 25, 12);
            break;
         default:
            throw new IllegalArgumentException("Unknown Atlas blueprint " + var0);
      }

      return var2.d;
   }
}
