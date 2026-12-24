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

   static void register(List<OfflinePresetLibrary.PresetInfo> list7) {
      for (int index11 = 0; index11 < CATS.length; index11++) {
         for (int index12 = 0; index12 < NAMES[index11].length; index12++) {
            int value19 = index11 * 5 + index12;
            list7.add(new OfflinePresetLibrary.PresetInfo("Atlas_" + (value19 + 1), NAMES[index11][index12], CATS[index11], "atlas" + value19, 49, 31, 43, "", "", "", "", ""));
         }
      }
   }

   static StudioDocument build(int value19, String string14) {
      Architecture architecture2 = new Architecture(string14, 49, 31, 43, (value19 / 5 + value19) % 8);
      BlockEntry blockEntry7 = Architecture.block("stone");
      BlockEntry blockEntry8 = Architecture.block("stained_glass:11");
      BlockEntry blockEntry9 = Architecture.block("grass");
      BlockEntry blockEntry10 = Architecture.block("leaves:4");
      BlockEntry blockEntry11 = Architecture.block("sandstone");
      BlockEntry blockEntry12 = Architecture.block("snow");
      BlockEntry blockEntry13 = Architecture.block("stained_glass:3");
      BlockEntry blockEntry14 = Architecture.block("iron_block");
      byte value20 = 24;
      byte value21 = 21;
      switch (value19) {
         case 0:
            for (int index11 : new int[]{9, 31}) {
               architecture2.slab(index11, 2, index11 + 7, 40, 0, architecture2.floor);
               architecture2.slab(index11 + 3, 2, index11 + 3, 40, 1, blockEntry14);
            }

            architecture2.hall(17, 3, 30, 39, 8, 3);
            architecture2.box(18, 1, 3, 29, 5, 39, architecture2.air);

            for (byte index12 = 5; index12 < 40; index12 += 7) {
               architecture2.bridge(8, index12, 39, index12 + 2, 5);
            }
            break;
         case 1:
            architecture2.hall(3, 7, 45, 39, 9, 2);

            for (byte index13 = 8; index13 < 45; index13 += 9) {
               architecture2.box(index13 - 2, 1, 7, index13 + 2, 5, 7, architecture2.air);
               architecture2.slab(index13, 2, index13, 36, 1, blockEntry14);
               architecture2.gantry(index13 - 2, 12, index13 + 2, 34, 7);
            }
            break;
         case 2:
            architecture2.slab(0, 0, 48, 42, 0, blockEntry8);
            architecture2.slab(0, 0, 48, 9, 1, architecture2.floor);
            architecture2.hall(3, 1, 23, 8, 5, 1);

            for (int index14 : new int[]{10, 24, 38}) {
               architecture2.slab(index14 - 3, 10, index14 + 3, 38, 1, architecture2.floor);
               architecture2.gantry(index14 - 3, 15, index14 + 3, 22, 12);
               architecture2.bridge(index14, 23, index14 + 7, 25, 12);
            }
            break;
         case 3:
            architecture2.hall(4, 5, 18, 37, 10, 0);
            architecture2.gantry(20, 10, 45, 33, 8);
            architecture2.circle(32, 21, 10, 9, architecture2.floor, false);
            architecture2.circle(32, 21, 9, 10, blockEntry14, true);
            architecture2.slab(29, 17, 29, 25, 10, blockEntry14);
            architecture2.slab(35, 17, 35, 25, 10, blockEntry14);
            architecture2.slab(29, 21, 35, 21, 10, blockEntry14);
            architecture2.bridge(15, 19, 22, 23, 9);
            break;
         case 4:
            for (int index15 : new int[]{4, 18, 32}) {
               architecture2.gantry(3, index15, 45, index15 + 4, 9);
               architecture2.slab(0, index15 + 2, 48, index15 + 2, 10, blockEntry14);
            }

            architecture2.hall(15, 9, 33, 30, 6, 0);
            architecture2.bridge(22, 4, 26, 36, 11);
            break;
         case 5:
            architecture2.dome(value20, value21, 13, 15);
            architecture2.hall(2, 10, 11, 32, 8, 3);
            architecture2.hall(37, 10, 46, 32, 8, 3);
            architecture2.bridge(11, 20, 37, 22, 1);

            for (byte index16 = 15; index16 < 35; index16 += 6) {
               architecture2.box(index16, 1, 14, index16 + 2, 2, 16, architecture2.accent);
               architecture2.box(index16, 1, 26, index16 + 2, 2, 28, architecture2.accent);
            }
            break;
         case 6:
            architecture2.hall(3, 4, 45, 38, 15, 1);

            for (int index17 : new int[]{1, 7, 13}) {
               for (int index18 : new int[]{7, 12, 17, 31, 36, 41}) {
                  architecture2.box(index18, index17, 9, index18 + 1, index17 + 4, 34, architecture2.wall);

                  for (byte index19 = 10; index19 < 34; index19 += 4) {
                     architecture2.box(index18, index17 + 1, index19, index18 + 1, index17 + 2, index19 + 1, architecture2.accent);
                  }
               }
            }

            for (int index20 : new int[]{6, 12}) {
               architecture2.slab(5, 6, 18, 36, index20, architecture2.floor);
               architecture2.slab(30, 6, 43, 36, index20, architecture2.floor);
               architecture2.bridge(18, 6, 30, 9, index20);
            }
            break;
         case 7:
            architecture2.dome(value20, value21, 18, 17);

            for (byte index21 = 10; index21 <= 38; index21 += 7) {
               for (byte index22 = 10; index22 < 35; index22 += 7) {
                  if (Math.hypot(index21 - value20, index22 - value21) < 14.0) {
                     architecture2.slab(index21 - 2, index22 - 2, index21 + 2, index22 + 2, 1, blockEntry9);
                     architecture2.post(index21, index22, 5, architecture2.frame);
                     architecture2.box(index21 - 1, 5, index22 - 1, index21 + 1, 7, index22 + 1, blockEntry10);
                  }
               }
            }

            architecture2.pond(20, 18, 28, 24);
            break;
         case 8:
            architecture2.hall(3, 3, 45, 39, 15, 3);
            architecture2.slab(8, 26, 40, 35, 4, architecture2.frame);
            architecture2.box(8, 5, 34, 40, 10, 35, architecture2.accent);

            for (byte index23 = 9; index23 < 25; index23 += 3) {
               for (byte index24 = 8; index24 <= 40; index24 += 4) {
                  architecture2.box(index24, 1, index23, index24 + 2, 2, index23, architecture2.accent);
               }
            }
            break;
         case 9:
            architecture2.hall(3, 4, 45, 38, 8, 0);

            for (byte index25 = 8; index25 <= 40; index25 += 8) {
               for (byte index26 = 11; index26 < 35; index26 += 6) {
                  architecture2.box(index25, 1, index26, index25 + 2, 6, index26 + 2, architecture2.frame);

                  for (int index27 = 1; index27 <= 6; index27++) {
                     architecture2.d.setBlockRaw(index25 + 1, index27, index26, index27 % 2 == 0 ? architecture2.light : blockEntry14);
                  }
               }
            }

            architecture2.gantry(8, 8, 40, 36, 7);
            break;
         case 10:
            for (int index28 = 1; index28 < 48; index28++) {
               for (int index29 = 1; index29 < 42; index29++) {
                  int value22 = Math.min(Math.min(index28, 48 - index28), Math.min(index29, 42 - index29));
                  architecture2.box(index28, 0, index29, index28, 2, index29, blockEntry7);
                  if (value22 < 6) {
                     architecture2.box(index28, 3, index29, index28, Math.min(26, 7 + (6 - value22) * 3 + (index28 * 19 + index29 * 7 & 3)), index29, blockEntry7);
                  }
               }
            }

            for (int index30 = 0; index30 < 12; index30++) {
               int value23 = 7 + index30 * 11 % 35;
               int value24 = 7 + index30 * 17 % 29;

               for (int index31 = 3; index31 < 8 + index30 % 5; index31++) {
                  architecture2.circle(value23, value24, Math.max(1, 3 - index31 / 4), index31, blockEntry13, false);
               }
            }

            architecture2.pond(19, 17, 29, 25);
            break;
         case 11:
            architecture2.circle(value20, value21, 17, 0, architecture2.floor, false);

            for (int index32 = 1; index32 <= 24; index32++) {
               double value25 = (index32 - 13) / 12.0;
               int value26 = (int)(10.0 * Math.sqrt(Math.max(0.0, 1.0 - value25 * value25)));

               for (int index33 = value20 - value26; index33 <= value20 + value26; index33++) {
                  if (Math.abs(index33 - value20) >= value26 - 1 || index32 >= 23) {
                     architecture2.box(index33, index32, value21 - 1, index33, index32, value21 + 1, blockEntry13);
                  }
               }
            }

            for (int index34 : new int[]{8, 40}) {
               architecture2.tank(index34, value21, 4, 16);
               architecture2.circle(index34, value21, 6, 17, architecture2.accent, true);
            }
            break;
         case 12:
            for (int index35 : new int[]{10, 38}) {
               for (int index36 : new int[]{10, 32}) {
                  architecture2.gantry(index35 - 4, index36 - 4, index35 + 4, index36 + 4, 19);
                  architecture2.box(index35 - 3, 20, index36 - 3, index35 + 3, 25, index36 + 3, architecture2.wall);
                  architecture2.box(index35, 21, index36 - 3, index35, 24, index36 - 3, architecture2.glass);
               }
            }

            architecture2.bridge(10, 10, 38, 13, 20);
            architecture2.bridge(10, 29, 38, 32, 20);
            architecture2.bridge(10, 10, 13, 32, 20);
            architecture2.bridge(35, 10, 38, 32, 20);
            architecture2.gantry(19, 16, 29, 26, 17);
            architecture2.circle(value20, value21, 6, 18, architecture2.floor, false);
            break;
         case 13:
            architecture2.circle(value20, value21, 14, 0, blockEntry9, false);
            architecture2.hall(17, 14, 31, 28, 7, 1);

            for (int index37 = 0; index37 < 8; index37++) {
               double value27 = index37 * Math.PI / 4.0;
               int value28 = value20 + (int)Math.round(16.0 * Math.sin(value27));
               int value29 = value21 + (int)Math.round(16.0 * Math.cos(value27));
               architecture2.post(value28, value29, 18, architecture2.frame);

               for (int index38 = 12; index38 < 20; index38++) {
                  architecture2.circle(value28, value29, Math.max(2, 5 - (index38 - 12) / 3), index38, blockEntry10, false);
               }
            }

            architecture2.slab(22, 2, 26, 14, 0, architecture2.floor);
            break;
         case 14:
            for (int index39 : new int[]{9, 39}) {
               architecture2.tank(index39, value21, 5, 14);

               for (int index40 = 15; index40 < 24; index40++) {
                  architecture2.circle(index39, value21, Math.max(1, 5 - (index40 - 15) / 2), index40, architecture2.frame, true);
               }
            }

            for (int index41 = 9; index41 <= 39; index41++) {
               int value30 = 15 + (int)(5.0 * Math.sin((index41 - 9) * Math.PI / 30.0));
               architecture2.box(index41, value30, value21 - 2, index41, value30 + 3, value21 + 2, architecture2.wall);

               for (int index42 = value21 - 5; index42 < value21 + 6; index42 += 10) {
                  architecture2.d.setBlockRaw(index41, value30 + 2, index42, architecture2.accent);
               }
            }

            architecture2.slab(14, value21 - 3, 34, value21 + 3, 0, architecture2.floor);
            break;
         case 15:
            for (int index43 = 0; index43 < 49; index43++) {
               for (int index44 = 0; index44 < 43; index44++) {
                  int value31 = (int)(3.0 + 15.0 * Math.exp(-Math.pow((index44 - 25) / 10.0, 2.0)) * (0.8 + 0.2 * Math.cos(index43 * 0.2)));
                  architecture2.box(index43, 0, index44, index43, value31, index44, blockEntry7);
                  architecture2.d.setBlockRaw(index43, value31, index44, index43 >= 21 && index43 <= 27 ? blockEntry8 : blockEntry9);
               }
            }

            for (int index45 = 2; index45 < 16; index45++) {
               architecture2.box(22, index45, 12, 26, index45, 13 + index45 * 8 / 16, blockEntry8);
            }

            architecture2.pond(17, 2, 31, 12);
            break;
         case 16:
            for (int index46 = 0; index46 < 6; index46++) {
               int value32 = index46 * 3;
               architecture2.box(index46 * 3, 0, index46 * 3, 48 - index46 * 3, value32, 42 - index46 * 3, blockEntry7);
               architecture2.slab(index46 * 3, index46 * 3, 48 - index46 * 3, 42 - index46 * 3, value32, blockEntry9);
            }

            for (int index47 = 1; index47 < 17; index47++) {
               architecture2.box(value20 - 1, index47, 1 + index47, value20 + 1, index47, 3 + index47, architecture2.floor);
            }

            architecture2.pond(19, 17, 29, 25);
            break;
         case 17:
         case 18:
         case 19:
            AdvancedGenerators.Params params = new AdvancedGenerators.Params();
            params.width = 49;
            params.height = 31;
            params.length = 43;
            params.hollow = false;
            params.type = value19 == 19 ? AdvancedGenerators.GenType.MAZE : AdvancedGenerators.GenType.LANDSCAPE;
            params.variant = value19 == 17 ? 3 : (value19 == 18 ? 2 : 1);
            params.primary = value19 == 19 ? blockEntry10 : blockEntry7;
            params.secondary = value19 == 19 ? architecture2.floor : blockEntry9;
            StudioDocument studioDocument7 = AdvancedGenerators.generate(params);

            for (int index48 = 0; index48 < 49; index48++) {
               for (int index49 = 0; index49 < studioDocument7.getHeight(); index49++) {
                  for (int index50 = 0; index50 < 43; index50++) {
                     architecture2.d.setBlockRaw(index48, index49, index50, studioDocument7.getBlock(index48, index49, index50));
                  }
               }
            }
            break;
         case 20:
            for (int[] intArray2 : new int[][]{{4, 5, 18, 37}, {30, 5, 44, 37}, {18, 5, 30, 15}, {18, 27, 30, 37}}) {
               architecture2.hall(intArray2[0], intArray2[1], intArray2[2], intArray2[3], 6, 0);
            }

            architecture2.pond(19, 16, 29, 26);
            break;
         case 21:
            architecture2.slab(0, 0, 48, 42, 0, blockEntry8);

            for (int index51 : new int[]{8, 30}) {
               for (int index52 : new int[]{12, 30}) {
                  architecture2.gantry(index51, index52, index51 + 10, index52 + 8, 7);
                  architecture2.box(index51, 8, index52, index51 + 10, 13, index52 + 8, architecture2.wall);
                  architecture2.box(index51 + 1, 9, index52 + 1, index51 + 9, 12, index52 + 7, architecture2.air);
                  architecture2.box(index51 + 3, 10, index52, index51 + 7, 12, index52, architecture2.glass);
               }
            }

            architecture2.bridge(0, 19, 40, 23, 7);
            architecture2.bridge(13, 12, 17, 30, 7);
            architecture2.bridge(35, 12, 39, 30, 7);
            break;
         case 22:
            for (byte index53 = 3; index53 < 44; index53 += 11) {
               architecture2.hall(index53, 8, index53 + 9, 34, 12, 1);
               architecture2.slab(index53 + 1, 9, index53 + 8, 33, 6, architecture2.floor);
               architecture2.box(index53 + 3, 7, 8, index53 + 6, 9, 8, architecture2.glass);
            }

            architecture2.slab(0, 3, 48, 6, 0, architecture2.floor);
            break;
         case 23:
            architecture2.hall(5, 4, 30, 23, 6, 0);
            architecture2.hall(5, 19, 14, 37, 9, 0);
            architecture2.pond(19, 25, 45, 38);
            architecture2.bridge(14, 25, 19, 28, 1);
            architecture2.box(32, 1, 6, 44, 5, 15, architecture2.glass);
            architecture2.slab(31, 5, 45, 16, 6, architecture2.frame);
            break;
         case 24:
            for (int index54 = 0; index54 < 43; index54++) {
               int value33 = (int)(12.0 + 10.0 * Math.sin(index54 * Math.PI / 85.0));

               for (int index55 = 0; index55 < 31; index55++) {
                  architecture2.box(index55, 0, index54, index55, Math.max(0, value33 - index55 / 2), index54, blockEntry7);
               }
            }

            architecture2.hall(15, 10, 39, 32, 9, 1);

            for (byte index56 = 15; index56 <= 39; index56 += 8) {
               for (byte index57 = 10; index57 <= 32; index57 += 7) {
                  architecture2.post(index56, index57, 1, architecture2.frame);
               }
            }

            architecture2.bridge(39, 18, 48, 23, 4);
            break;
         case 25:
            for (int index58 = 0; index58 < 5; index58++) {
               int value34 = index58 * 6;
               int value35 = 4 + index58 * 3;
               int value36 = 4 + index58 * 2;
               architecture2.box(value35, value34, value36, 44 - index58 * 3, value34 + 5, 38 - index58 * 2, architecture2.glass);
               architecture2.box(value35 + 1, value34 + 1, value36 + 1, 43 - index58 * 3, value34 + 4, 37 - index58 * 2, architecture2.air);
               architecture2.slab(value35 - 1, value36 - 1, 45 - index58 * 3, 39 - index58 * 2, value34, architecture2.floor);
            }
            break;
         case 26:
            architecture2.hall(2, 4, 15, 38, 7, 0);
            architecture2.hall(33, 4, 46, 38, 7, 0);
            architecture2.dome(value20, value21, 9, 17);
            architecture2.bridge(15, 20, 33, 22, 1);

            for (byte index59 = 9; index59 < 36; index59 += 7) {
               architecture2.pond(18, index59, 21, index59 + 3);
               architecture2.pond(27, index59, 30, index59 + 3);
            }
            break;
         case 27:
            architecture2.hall(3, 3, 45, 39, 11, 0);
            architecture2.box(8, 4, 36, 40, 10, 36, blockEntry14);
            architecture2.slab(7, 32, 41, 36, 1, architecture2.frame);

            for (byte index60 = 9; index60 < 31; index60 += 3) {
               for (byte index61 = 8; index61 < 41; index61 += 4) {
                  architecture2.box(index61, (30 - index60) / 7 + 1, index60, index61 + 2, (30 - index60) / 7 + 2, index60, architecture2.accent);
               }
            }

            architecture2.box(10, 1, 3, 38, 5, 3, architecture2.glass);
            break;
         case 28:
            architecture2.hall(3, 4, 36, 31, 9, 0);

            for (byte index62 = 7; index62 < 35; index62 += 9) {
               architecture2.box(index62, 1, 4, index62 + 5, 6, 4, architecture2.air);
            }

            architecture2.tank(41, 26, 5, 24);
            architecture2.slab(3, 33, 45, 39, 0, architecture2.floor);
            architecture2.gantry(36, 13, 45, 18, 6);
            break;
         case 29:
            for (byte index63 = 20; index63 >= 8; index63 -= 2) {
               for (int index64 = 3; index64 < 46; index64++) {
                  for (int index65 = 4; index65 < 39; index65++) {
                     if (Math.hypot(index64 - value20, index65 - value21) <= index63 && Math.hypot(index64 - value20, index65 - value21) > index63 - 2 && index65 < value21 + 9) {
                        architecture2.box(index64, 0, index65, index64, (index63 - 8) / 2, index65, architecture2.floor);
                     }
                  }
               }
            }

            architecture2.slab(14, value21 + 8, 34, value21 + 18, 2, architecture2.frame);

            for (byte index66 = 14; index66 <= 34; index66 += 5) {
               architecture2.post(index66, value21 + 18, 7, architecture2.frame);
            }
            break;
         case 30:
            architecture2.hall(5, 4, 43, 39, 9, 3);

            for (int index67 : new int[]{9, 30}) {
               for (int index68 : new int[]{11, 25}) {
                  architecture2.pond(index67, index68, index67 + 9, index68 + 8);
               }
            }

            for (byte index69 = 6; index69 < 43; index69 += 6) {
               architecture2.post(index69, value21, 9, architecture2.frame);
            }
            break;
         case 31:
            architecture2.slab(2, 2, 46, 40, 0, architecture2.floor);

            for (int[] intArray3 : new int[][]{{3, 3, 14, 39}, {34, 3, 45, 39}, {14, 3, 34, 12}, {14, 30, 34, 39}}) {
               architecture2.hall(intArray3[0], intArray3[1], intArray3[2], intArray3[3], 7, 3);
            }

            architecture2.box(22, 1, 3, 26, 5, 3, architecture2.air);
            architecture2.pond(19, 16, 29, 26);
            break;
         case 32:
            for (int index70 = 0; index70 < 6; index70++) {
               architecture2.box(index70 * 3, index70 * 2, index70 * 3, 48 - index70 * 3, index70 * 2 + 1, 42 - index70 * 3, architecture2.floor);
            }

            for (int index71 : new int[]{17, 31}) {
               for (int index72 : new int[]{16, 26}) {
                  architecture2.box(index71, 12, index72, index71, 21, index72, architecture2.frame);
               }
            }

            architecture2.slab(15, 14, 33, 28, 22, architecture2.wall);
            architecture2.box(24, 23, 21, 24, 26, 21, architecture2.accent);
            break;
         case 33:
            architecture2.hall(6, 5, 31, 34, 7, 1);
            architecture2.stack(26, 26, 17);
            architecture2.box(22, 1, 23, 30, 4, 29, architecture2.wall);
            architecture2.box(24, 1, 23, 28, 2, 23, architecture2.accent);
            architecture2.gantry(33, 12, 44, 25, 7);
            architecture2.slab(35, 15, 42, 22, 2, blockEntry14);
            break;
         case 34:
            architecture2.box(0, 0, 18, 48, 7, 24, architecture2.wall);

            for (byte index73 = 1; index73 < 49; index73 += 3) {
               architecture2.slab(index73, 18, index73 + 1, 24, 8, architecture2.frame);
            }

            for (int index74 : new int[]{8, 40}) {
               architecture2.tank(index74, value21, 5, 15);
            }

            architecture2.box(22, 1, 18, 26, 5, 24, architecture2.air);
            architecture2.bridge(8, 20, 40, 22, 9);
            break;
         case 35:
            architecture2.hall(3, 14, 45, 28, 9, 3);

            for (int index75 : new int[]{11, 37}) {
               architecture2.box(index75, 1, 14, index75 + 2, 8, 28, architecture2.frame);
               architecture2.box(index75 + 1, 2, 18, index75 + 1, 6, 24, architecture2.air);
            }

            architecture2.tank(value20, 7, 5, 15);
            architecture2.tank(value20, 35, 5, 15);
            break;
         case 36:
            architecture2.gantry(6, 8, 42, 34, 10);
            architecture2.hall(8, 10, 21, 32, 9, 3);
            architecture2.hall(27, 10, 40, 32, 9, 3);
            architecture2.bridge(21, 19, 27, 23, 7);
            architecture2.slab(1, 2, 47, 6, 11, blockEntry13);
            architecture2.slab(1, 36, 47, 40, 11, blockEntry13);
            break;
         case 37:
            for (int index76 : new int[]{9, 24, 39}) {
               for (int index77 : new int[]{10, 32}) {
                  architecture2.post(index76, index77, 14, architecture2.frame);

                  for (int index78 = -6; index78 <= 6; index78++) {
                     for (int index79 = -6; index79 <= 6; index79++) {
                        if (index78 * index78 + index79 * index79 <= 36) {
                           architecture2.d.setBlockRaw(index76 + index78, 14 + (index78 * index78 + index79 * index79) / 12, index77 + index79, blockEntry14);
                        }
                     }
                  }

                  architecture2.d.setBlockRaw(index76, 20, index77, architecture2.light);
               }
            }
            break;
         case 38:
            architecture2.tank(value20, value21, 7, 9);

            for (int index80 = 5; index80 < 44; index80++) {
               for (int index81 = 3; index81 < 40; index81++) {
                  double value37 = Math.hypot(index80 - value20, index81 - value21);
                  if (value37 <= 17.0) {
                     architecture2.d.setBlockRaw(index80, 10 + (int)(value37 * value37 / 28.0), index81, blockEntry14);
                  }
               }
            }

            architecture2.box(value20, 10, value21, value20, 23, value21, architecture2.frame);
            architecture2.circle(value20, value21, 3, 24, architecture2.glass, true);
            break;
         case 39:
            architecture2.dome(value20, value21, 10, 12);

            for (int[] intArray4 : new int[][]{{8, 8}, {40, 8}, {8, 34}, {40, 34}}) {
               architecture2.tank(intArray4[0], intArray4[1], 5, 9);
               architecture2.bridge(Math.min(intArray4[0], value20), intArray4[1], Math.max(intArray4[0], value20), intArray4[1] + 2, 3);
            }

            architecture2.bridge(value20 - 1, 8, value20 + 1, 34, 3);
            architecture2.gantry(4, 17, 12, 25, 12);
            architecture2.gantry(36, 17, 44, 25, 12);
            break;
         default:
            throw new IllegalArgumentException("Unknown Atlas blueprint " + value19);
      }

      return architecture2.d;
   }
}
