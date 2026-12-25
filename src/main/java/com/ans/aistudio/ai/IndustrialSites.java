package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class IndustrialSites {
   public static final int FIRST_ORDINAL = 52;
   public static final int COUNT = 200;
   private static final String[] PURPOSE = new String[]{
      "бункери, сортувальна галерея і приймальна рампа",
      "високий ливарний зал, кранова балка і труби",
      "дві турбінні лінії та центральна сервісна зала",
      "лабораторні крила, шлюзи та технічні шахти",
      "відкриті котли, димар і підживлення",
      "стелажні проходи та завантаження зі двору",
      "оглядова вежа і ступінчастий диспетчерський корпус",
      "розгалужена стрічкова естакада",
      "три складальні зали навколо відкритого двору",
      "ремонтні бокси й відкрита сервісна канава",
      "ферма круглих баків з обвалуванням",
      "довга прокатна лінія, гарячий і холодний цехи",
      "теплиці з різними кониками та водний канал",
      "каскад кристалізаторів і високий скляний корпус",
      "ворота депо, паралельні колії і відкритий навіс",
      "каскад фільтрів і круглий відстійник",
      "вентиляційні шахти, повітропроводи й кожухи",
      "виробничі острови та кранова кліть",
      "дослідницький атріум і окремі лабораторії",
      "два потоки пакування і зона відправки"
   };
   private static final String[] CAMPUS = new String[]{
      "осьова галерея",
      "сервісне подвір’я",
      "парні крила",
      "хрестова розв’язка",
      "кутова ділянка",
      "гребінка",
      "тераси",
      "надземний міст",
      "кільцева петля",
      "ступінчастий двір"
   };

   private IndustrialSites() {
   }

   public static String description(GtnhComplexBuilder.ComplexType complexType2) {
      int value111 = complexType2.ordinal() - 52;
      return value111 >= ArchWorks.COUNT && value111 < 200 ? PURPOSE[value111 % 20] + " · " + CAMPUS[value111 / 20] : complexType2.desc;
   }

   public static GtnhComplexBuilder.ComplexResult build(int value111, String string38, int value112, boolean flag20) {
      int value113 = value111 - 52;
      // Hand-written buildings have one size; the level and detail switches do not apply to them.
      if (value113 >= 0 && value113 < ArchWorks.COUNT) {
         StudioDocument doc = ArchWorks.build(value113, string38);
         return new GtnhComplexBuilder.ComplexResult(doc, "Порожня будівля; машини GTNH встановлюються окремо.", com.ans.aistudio.core.StudioStats.compute(doc).solidBlocks);
      }
      if (value113 >= 0 && value113 < 200) {
         IndustrialSites.Site site = new IndustrialSites.Site(string38, Math.max(1, Math.min(5, value112)), flag20);
         int value114 = value113 % 20;
         int value115 = value113 / 20;
         site.campus(value115);
         site.process(value114);
         int value116 = 0;

         for (int index211 = 0; index211 < site.doc.getHeight(); index211++) {
            for (int index212 = 0; index212 < site.doc.getLength(); index212++) {
               for (int index213 = 0; index213 < site.doc.getWidth(); index213++) {
                  if (!site.doc.getBlock(index213, index211, index212).isAir()) {
                     value116++;
                  }
               }
            }
         }

         return new GtnhComplexBuilder.ComplexResult(
            site.doc, PURPOSE[value114] + " · " + CAMPUS[value115] + ". Декоративна схема; машини GTNH встановлюються окремо.", value116
         );
      } else {
         throw new IllegalArgumentException("Unknown industrial campus");
      }
   }

   private static final class Site {
      final StudioDocument doc;
      final int enlarge;
      final boolean details;
      final BlockEntry air = BlockEntry.AIR;
      final BlockEntry base = b("stonebrick");
      final BlockEntry floor = b("stone_slab:5");
      final BlockEntry wall = b("stonebrick:1");
      final BlockEntry frame = b("iron_block");
      final BlockEntry roof = b("stained_hardened_clay:7");
      final BlockEntry road = b("cobblestone");
      final BlockEntry glass = b("glass");
      final BlockEntry light = b("glowstone");
      final BlockEntry brick = b("brick_block");
      final BlockEntry stripe = b("stained_hardened_clay:4");
      final BlockEntry rail = b("iron_bars");
      final BlockEntry garden = b("grass");
      final BlockEntry water = b("stained_glass:3");

      Site(String string38, int value111, boolean flag20) {
         this.enlarge = value111 - 1;
         this.details = flag20;
         this.doc = new StudioDocument(string38, this.s(80), this.s(32), this.s(74));
      }

      static BlockEntry b(String string38) {
         return BlockEntry.parse("minecraft:" + string38);
      }

      int s(int value111) {
         return value111 + value111 * this.enlarge / 12;
      }

      void fill(int value111, int value112, int value113, int value114, int value115, int value116, BlockEntry blockEntry37) {
         for (int index211 = this.s(value112); index211 < this.s(value115 + 1); index211++) {
            for (int index212 = this.s(value113); index212 < this.s(value116 + 1); index212++) {
               for (int index213 = this.s(value111); index213 < this.s(value114 + 1); index213++) {
                  this.doc.setBlockRaw(index213, index211, index212, blockEntry37);
               }
            }
         }
      }

      void drawRoad(int value111, int value112, int value113, int value114) {
         this.fill(value111, 0, value112, value113, 0, value114, this.road);
      }

      void post(int value111, int value112, int value113) {
         this.fill(value111, 1, value112, value111, value113, value112, this.frame);
         this.fill(value111, value113, value112, value111, value113, value112, this.light);
      }

      void arcade(int value111, int value112, int value113, int value114, int value115) {
         this.drawRoad(value111, value112, value113, value114);
         this.fill(value111, value115, value112, value113, value115, value114, this.roof);

         for (int index211 = value111; index211 <= value113; index211 += 5) {
            this.post(index211, value112, value115 - 1);
            this.post(index211, value114, value115 - 1);
         }

         if (value113 - value111 < 5) {
            for (int index212 = value112; index212 <= value114; index212 += 5) {
               this.post(value111, index212, value115 - 1);
               this.post(value113, index212, value115 - 1);
            }
         }
      }

      void hall(int value111, int value112, int value113, int value114, int value115, boolean flag20, int value116) {
         this.fill(value111, 0, value112, value113, 0, value114, this.base);
         BlockEntry blockEntry37 = flag20 ? this.glass : (value116 == 1 ? this.brick : this.wall);
         this.fill(value111, 1, value112, value113, value115 - 1, value112, blockEntry37);
         this.fill(value111, 1, value114, value113, value115 - 1, value114, blockEntry37);
         this.fill(value111, 1, value112, value111, value115 - 1, value114, blockEntry37);
         this.fill(value113, 1, value112, value113, value115 - 1, value114, blockEntry37);
         this.fill(value111, value115, value112, value113, value115, value114, flag20 ? this.glass : this.roof);
         int value117 = (value111 + value113) / 2;
         int value118 = (value112 + value114) / 2;

         for (int index211 = value111; index211 <= value113; index211 += 5) {
            this.fill(index211, 1, value112, index211, value115, value112, this.frame);
            this.fill(index211, 1, value114, index211, value115, value114, this.frame);
            if (flag20) {
               this.fill(index211, value115, value112, index211, value115, value114, this.frame);
            } else if (this.details && index211 > value111 && index211 < value113) {
               this.fill(index211, value115 - 1, value118, index211, value115 - 1, value118, this.light);
            }
         }

         if (!flag20) {
            this.fill(value111 + 1, 3, value112, value113 - 1, 4, value112, this.glass);
            this.fill(value111 + 1, 3, value114, value113 - 1, 4, value114, this.glass);

            for (int index212 = value112 + 2; index212 < value114; index212 += 4) {
               this.fill(value111, 3, index212, value111, 4, index212 + 1, this.glass);
               this.fill(value113, 3, index212, value113, 4, index212 + 1, this.glass);
            }
         }

         int value119 = value116 == 2 ? 2 : 1;
         this.fill(value117 - value119, 1, value112, value117 + value119, 3, value112, this.air);
         this.fill(value117 - value119, 1, value114, value117 + value119, 3, value114, this.air);
         this.fill(value111, 1, value118 - 1, value111, 3, value118 + 1, this.air);
         this.fill(value113, 1, value118 - 1, value113, 3, value118 + 1, this.air);
      }

      void chimney(int value111, int value112, int value113) {
         this.tank(value111, value112, 2, value113, this.brick, false);
         this.fill(value111 - 2, value113, value112 - 2, value111 + 2, value113, value112 + 2, this.frame);
         this.fill(value111 - 1, value113, value112 - 1, value111 + 1, value113, value112 + 1, this.air);
      }

      void tank(int value111, int value112, int value113, int value114, BlockEntry blockEntry37, boolean flag20) {
         for (int index211 = -value113; index211 <= value113; index211++) {
            for (int index212 = -value113; index212 <= value113; index212++) {
               int value115 = index211 * index211 + index212 * index212;
               if (value115 <= value113 * value113 + value113) {
                  this.fill(value111 + index211, 0, value112 + index212, value111 + index211, 0, value112 + index212, this.base);
                  if (value115 >= (value113 - 1) * (value113 - 1)) {
                     this.fill(value111 + index211, 1, value112 + index212, value111 + index211, value114 - 1, value112 + index212, blockEntry37);
                  }

                  if (flag20) {
                     this.fill(value111 + index211, value114, value112 + index212, value111 + index211, value114, value112 + index212, blockEntry37);
                  } else if (value115 < (value113 - 1) * (value113 - 1) && blockEntry37 != this.brick) {
                     this.fill(value111 + index211, 1, value112 + index212, value111 + index211, 1, value112 + index212, this.water);
                  }
               }
            }
         }

         if (flag20) {
            this.fill(value111, value114 + 1, value112, value111, value114 + 1, value112, this.light);
            this.fill(value111 - value113, 2, value112, value111 - value113, 2, value112, this.stripe);
         }
      }

      void conveyor(int value111, int value112, int value113, int value114, int value115) {
         this.fill(value111, value115, value112, value113, value115, value114, this.frame);
         boolean flag20 = value113 - value111 >= value114 - value112;
         if (flag20) {
            this.fill(value111, value115 + 1, value112, value113, value115 + 1, value112, this.rail);
            this.fill(value111, value115 + 1, value114, value113, value115 + 1, value114, this.rail);

            for (int index211 = value111; index211 <= value113; index211 += 6) {
               this.post(index211, value112, value115 - 1);
               if (value114 != value112) {
                  this.post(index211, value114, value115 - 1);
               }
            }
         } else {
            this.fill(value111, value115 + 1, value112, value111, value115 + 1, value114, this.rail);
            this.fill(value113, value115 + 1, value112, value113, value115 + 1, value114, this.rail);

            for (int index212 = value112; index212 <= value114; index212 += 6) {
               this.post(value111, index212, value115 - 1);
               if (value113 != value111) {
                  this.post(value113, index212, value115 - 1);
               }
            }
         }
      }

      void basin(int value111, int value112, int value113, int value114, int value115) {
         this.fill(value111, 0, value112, value113, 0, value114, this.wall);
         this.fill(value111, 1, value112, value113, value115, value112, this.frame);
         this.fill(value111, 1, value114, value113, value115, value114, this.frame);
         this.fill(value111, 1, value112, value111, value115, value114, this.frame);
         this.fill(value113, 1, value112, value113, value115, value114, this.frame);
         this.fill(value111 + 1, 1, value112 + 1, value113 - 1, 1, value114 - 1, this.water);
      }

      void track(int value111, int value112, int value113, int value114) {
         this.drawRoad(value111, value112, value113, value114);
         if (value113 - value111 > value114 - value112) {
            this.fill(value111, 1, value112 + 1, value113, 1, value112 + 1, this.rail);
            this.fill(value111, 1, value114 - 1, value113, 1, value114 - 1, this.rail);
         } else {
            this.fill(value111 + 1, 1, value112, value111 + 1, 1, value114, this.rail);
            this.fill(value113 - 1, 1, value112, value113 - 1, 1, value114, this.rail);
         }
      }

      void platforms(int value111, int value112, int value113, int value114, int value115) {
         this.fill(value111, value115, value112, value113, value115, value114, this.floor);

         for (int index211 = value111; index211 <= value113; index211 += 5) {
            this.post(index211, value112, value115 - 1);
            this.post(index211, value114, value115 - 1);
         }

         this.fill(value111, value115 + 1, value112, value113, value115 + 1, value112, this.rail);
         this.fill(value111, value115 + 1, value114, value113, value115 + 1, value114, this.rail);

         for (int index212 = 1; index212 < value115; index212++) {
            this.fill(value111 - index212, index212, value112, value111 - index212, index212, Math.min(value114, value112 + 2), this.base);
         }
      }

      void greenhouse(int value111, int value112, int value113, int value114) {
         this.hall(value111, value112, value113, value114, 5, true, 0);

         for (int index211 = 1; index211 <= 3; index211++) {
            this.fill(value111 + index211, 5 + index211, value112, value113 - index211, 5 + index211, value112, this.glass);
            this.fill(value111 + index211, 5 + index211, value114, value113 - index211, 5 + index211, value114, this.glass);
            this.fill(value111 + index211, 5 + index211, value112, value111 + index211, 5 + index211, value114, this.glass);
            this.fill(value113 - index211, 5 + index211, value112, value113 - index211, 5 + index211, value114, this.glass);
         }

         for (int index212 = value111 + 2; index212 < value113 - 1; index212 += 3) {
            this.fill(index212, 1, value112 + 2, index212, 1, value114 - 2, this.garden);
         }
      }

      void campus(int value111) {
         switch (value111) {
            case 0:
               this.drawRoad(36, 2, 43, 71);
               this.arcade(27, 3, 52, 9, 5);
               this.hall(6, 5, 15, 14, 7, false, 0);
               this.hall(65, 55, 75, 68, 7, false, 0);
               break;
            case 1:
               this.drawRoad(3, 5, 76, 12);
               this.drawRoad(3, 5, 9, 67);
               this.hall(12, 4, 24, 12, 8, false, 1);
               this.arcade(54, 5, 72, 12, 6);

               for (byte index211 = 17; index211 < 72; index211 += 12) {
                  this.post(index211, 14, 5);
               }
               break;
            case 2:
               this.drawRoad(7, 10, 12, 65);
               this.drawRoad(67, 10, 72, 65);
               this.hall(3, 12, 13, 31, 8, false, 1);
               this.hall(66, 42, 77, 65, 10, true, 0);
               this.arcade(12, 60, 21, 66, 6);
               break;
            case 3:
               this.hall(4, 4, 16, 15, 5, false, 0);
               this.tank(68, 10, 5, 9, this.frame, true);
               this.arcade(3, 57, 19, 69, 7);
               this.hall(65, 58, 75, 70, 11, true, 0);
               this.drawRoad(9, 33, 71, 39);
               this.drawRoad(37, 11, 43, 64);
               break;
            case 4:
               this.drawRoad(10, 7, 72, 12);
               this.drawRoad(9, 7, 15, 65);
               this.hall(7, 8, 18, 22, 8, true, 0);
               this.hall(61, 7, 72, 15, 8, false, 0);
               this.tank(12, 61, 4, 9, this.brick, true);
               break;
            case 5:
               this.drawRoad(38, 3, 41, 70);

               for (byte index212 = 10; index212 <= 64; index212 += 18) {
                  this.arcade(7, index212, 29, index212 + 5, 5);
                  this.drawRoad(30, index212, 41, index212 + 5);
               }

               this.hall(57, 4, 73, 11, 5, false, 0);
               break;
            case 6:
               this.platforms(12, 5, 32, 12, 4);
               this.platforms(49, 59, 73, 66, 8);
               this.arcade(62, 7, 74, 14, 5);
               this.drawRoad(6, 60, 46, 69);
               break;
            case 7:
               this.hall(5, 6, 18, 16, 10, false, 0);
               this.hall(61, 56, 75, 68, 12, false, 0);
               this.conveyor(15, 13, 65, 16, 9);
               this.conveyor(62, 16, 65, 58, 9);
               break;
            case 8:
               this.drawRoad(3, 4, 76, 8);
               this.drawRoad(3, 65, 76, 69);
               this.drawRoad(3, 4, 7, 69);
               this.drawRoad(72, 4, 76, 69);
               this.tank(10, 10, 4, 10, this.frame, true);
               this.tank(68, 62, 4, 7, this.frame, true);
               break;
            case 9:
               this.platforms(17, 4, 32, 11, 3);
               this.platforms(33, 8, 55, 15, 5);
               this.platforms(57, 13, 72, 20, 7);
               this.arcade(6, 56, 19, 68, 8);
               this.drawRoad(4, 50, 9, 69);
               break;
            default:
               throw new AssertionError(value111);
         }
      }

      void process(int value111) {
         switch (value111) {
            case 0:
               this.tank(23, 25, 5, 12, this.frame, true);
               this.tank(36, 25, 5, 10, this.frame, true);
               this.conveyor(23, 22, 55, 24, 7);
               this.conveyor(52, 24, 55, 51, 9);
               this.hall(22, 37, 48, 55, 7, false, 2);
               this.arcade(45, 48, 59, 54, 5);
               break;
            case 1:
               this.hall(18, 27, 59, 46, 14, false, 1);
               this.hall(31, 46, 46, 56, 8, false, 1);
               this.chimney(23, 23, 23);
               this.chimney(30, 23, 20);
               this.conveyor(21, 34, 55, 37, 11);
               break;
            case 2:
               this.hall(18, 23, 28, 54, 11, false, 0);
               this.hall(50, 23, 61, 54, 11, false, 0);
               this.hall(28, 36, 50, 43, 8, true, 0);
               this.tank(38, 23, 6, 12, this.frame, true);
               this.tank(38, 56, 5, 9, this.frame, true);
               break;
            case 3:
               this.hall(31, 24, 48, 48, 8, true, 0);
               this.hall(17, 23, 31, 32, 6, true, 0);
               this.hall(48, 41, 60, 52, 7, true, 0);
               this.hall(25, 48, 39, 57, 6, false, 0);

               for (byte index211 = 34; index211 < 48; index211 += 5) {
                  this.post(index211, 29, 7);
               }
               break;
            case 4:
               this.basin(17, 25, 58, 54, 2);

               for (byte index212 = 23; index212 <= 53; index212 += 10) {
                  this.tank(index212, 34, 4, 11, this.brick, true);
               }

               this.chimney(43, 47, 25);
               this.hall(19, 47, 34, 56, 6, false, 1);
               break;
            case 5:
               this.hall(17, 24, 60, 54, 13, false, 2);

               for (byte index213 = 22; index213 < 60; index213 += 7) {
                  this.fill(index213, 1, 30, index213 + 2, 7, 48, this.frame);
                  this.fill(index213, 1, 35, index213 + 2, 3, 37, this.air);
               }

               this.arcade(22, 54, 56, 61, 5);
               break;
            case 6:
               this.hall(20, 24, 55, 34, 5, false, 0);
               this.hall(26, 35, 52, 47, 7, true, 0);
               this.hall(33, 47, 46, 56, 9, true, 0);
               this.hall(35, 51, 44, 56, 20, true, 0);
               this.platforms(21, 37, 28, 54, 4);
               break;
            case 7:
               this.conveyor(18, 26, 61, 29, 7);
               this.conveyor(31, 29, 34, 54, 9);
               this.conveyor(47, 29, 50, 50, 7);
               this.hall(24, 52, 43, 59, 6, false, 2);
               this.hall(41, 46, 61, 54, 5, false, 0);
               break;
            case 8:
               this.hall(17, 22, 58, 31, 12, false, 2);
               this.hall(17, 31, 29, 55, 8, false, 0);
               this.hall(46, 31, 59, 56, 11, false, 2);
               this.arcade(29, 34, 45, 40, 5);
               this.drawRoad(29, 41, 45, 58);
               break;
            case 9:
               this.arcade(18, 23, 58, 31, 7);
               this.hall(18, 32, 29, 44, 9, false, 0);
               this.hall(34, 34, 46, 47, 9, false, 0);
               this.hall(50, 33, 60, 44, 9, false, 0);
               this.track(23, 49, 59, 54);
               this.arcade(19, 55, 49, 59, 5);
               break;
            case 10:
               for (byte index214 = 23; index214 <= 55; index214 += 16) {
                  this.tank(index214, 26, 6, 12, this.frame, true);
                  this.tank(index214, 47, 7, 9, this.frame, true);
               }

               this.platforms(20, 34, 58, 37, 4);
               break;
            case 11:
               this.hall(22, 18, 33, 59, 13, false, 1);
               this.hall(44, 24, 58, 48, 8, false, 2);
               this.track(32, 33, 58, 39);
               this.conveyor(29, 32, 57, 33, 8);
               this.chimney(40, 48, 21);
               break;
            case 12:
               this.greenhouse(17, 24, 28, 54);
               this.greenhouse(34, 21, 48, 51);
               this.greenhouse(51, 28, 61, 56);
               this.basin(29, 25, 33, 52, 2);
               this.arcade(25, 54, 54, 59, 5);
               break;
            case 13:
               this.hall(20, 25, 37, 49, 18, true, 0);
               this.tank(49, 25, 5, 13, this.glass, true);
               this.tank(54, 38, 6, 9, this.glass, true);
               this.tank(45, 52, 7, 6, this.glass, true);
               this.conveyor(35, 36, 54, 39, 7);
               break;
            case 14:
               for (byte index215 = 22; index215 <= 52; index215 += 10) {
                  this.track(index215, 18, index215 + 5, 58);
                  this.arcade(index215, 30, index215 + 5, 49, 8);
               }

               this.hall(19, 20, 61, 31, 12, false, 2);
               this.hall(53, 47, 61, 57, 7, false, 0);
               break;
            case 15:
               this.basin(18, 21, 38, 29, 2);
               this.basin(18, 31, 38, 39, 3);
               this.basin(18, 41, 38, 49, 4);
               this.tank(51, 38, 10, 4, this.wall, false);
               this.platforms(26, 34, 59, 36, 5);
               this.hall(24, 53, 43, 58, 6, false, 0);
               break;
            case 16:
               this.hall(21, 26, 57, 49, 6, false, 0);

               for (byte index216 = 25; index216 <= 53; index216 += 7) {
                  this.tank(index216, 29, 2, 12 + index216 % 3 * 3, this.frame, false);
                  this.tank(index216, 46, 2, 10 + index216 % 4, this.frame, false);
               }

               this.conveyor(21, 34, 57, 38, 10);
               break;
            case 17:
               this.arcade(18, 23, 60, 54, 10);

               for (byte index217 = 22; index217 <= 52; index217 += 10) {
                  this.fill(index217, 1, 28, index217 + 4, 4, 33, this.frame);
                  this.fill(index217, 1, 43, index217 + 4, 6, 48, this.brick);
               }

               this.conveyor(21, 36, 56, 39, 8);
               break;
            case 18:
               this.hall(31, 27, 48, 48, 16, true, 0);
               this.hall(18, 20, 31, 34, 8, true, 0);
               this.hall(48, 39, 61, 55, 10, true, 0);
               this.greenhouse(22, 46, 33, 58);
               this.platforms(30, 34, 50, 37, 7);
               break;
            case 19:
               this.hall(19, 24, 38, 47, 8, false, 0);
               this.hall(40, 24, 58, 47, 8, false, 2);
               this.conveyor(25, 41, 54, 43, 5);
               this.arcade(18, 48, 59, 59, 6);

               for (byte index218 = 23; index218 < 59; index218 += 6) {
                  this.fill(index218, 0, 50, index218, 0, 58, this.stripe);
               }
               break;
            default:
               throw new AssertionError(value111);
         }
      }
   }
}
