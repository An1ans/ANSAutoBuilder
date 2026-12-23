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

   public static String description(GtnhComplexBuilder.ComplexType var0) {
      int var1 = var0.ordinal() - 52;
      return var1 >= 0 && var1 < 200 ? PURPOSE[var1 % 20] + " · " + CAMPUS[var1 / 20] : var0.desc;
   }

   public static GtnhComplexBuilder.ComplexResult build(int var0, String var1, int var2, boolean var3) {
      int var4 = var0 - 52;
      if (var4 >= 0 && var4 < 200) {
         IndustrialSites.Site var5 = new IndustrialSites.Site(var1, Math.max(1, Math.min(5, var2)), var3);
         int var6 = var4 % 20;
         int var7 = var4 / 20;
         var5.campus(var7);
         var5.process(var6);
         int var8 = 0;

         for (int var9 = 0; var9 < var5.doc.getHeight(); var9++) {
            for (int var10 = 0; var10 < var5.doc.getLength(); var10++) {
               for (int var11 = 0; var11 < var5.doc.getWidth(); var11++) {
                  if (!var5.doc.getBlock(var11, var9, var10).isAir()) {
                     var8++;
                  }
               }
            }
         }

         return new GtnhComplexBuilder.ComplexResult(
            var5.doc, PURPOSE[var6] + " · " + CAMPUS[var7] + ". Декоративна схема; машини GTNH встановлюються окремо.", var8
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

      Site(String var1, int var2, boolean var3) {
         this.enlarge = var2 - 1;
         this.details = var3;
         this.doc = new StudioDocument(var1, this.s(80), this.s(32), this.s(74));
      }

      static BlockEntry b(String var0) {
         return BlockEntry.parse("minecraft:" + var0);
      }

      int s(int var1) {
         return var1 + var1 * this.enlarge / 12;
      }

      void fill(int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
         for (int var8 = this.s(var2); var8 < this.s(var5 + 1); var8++) {
            for (int var9 = this.s(var3); var9 < this.s(var6 + 1); var9++) {
               for (int var10 = this.s(var1); var10 < this.s(var4 + 1); var10++) {
                  this.doc.setBlockRaw(var10, var8, var9, var7);
               }
            }
         }
      }

      void drawRoad(int var1, int var2, int var3, int var4) {
         this.fill(var1, 0, var2, var3, 0, var4, this.road);
      }

      void post(int var1, int var2, int var3) {
         this.fill(var1, 1, var2, var1, var3, var2, this.frame);
         this.fill(var1, var3, var2, var1, var3, var2, this.light);
      }

      void arcade(int var1, int var2, int var3, int var4, int var5) {
         this.drawRoad(var1, var2, var3, var4);
         this.fill(var1, var5, var2, var3, var5, var4, this.roof);

         for (int var6 = var1; var6 <= var3; var6 += 5) {
            this.post(var6, var2, var5 - 1);
            this.post(var6, var4, var5 - 1);
         }

         if (var3 - var1 < 5) {
            for (int var7 = var2; var7 <= var4; var7 += 5) {
               this.post(var1, var7, var5 - 1);
               this.post(var3, var7, var5 - 1);
            }
         }
      }

      void hall(int var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
         this.fill(var1, 0, var2, var3, 0, var4, this.base);
         BlockEntry var8 = var6 ? this.glass : (var7 == 1 ? this.brick : this.wall);
         this.fill(var1, 1, var2, var3, var5 - 1, var2, var8);
         this.fill(var1, 1, var4, var3, var5 - 1, var4, var8);
         this.fill(var1, 1, var2, var1, var5 - 1, var4, var8);
         this.fill(var3, 1, var2, var3, var5 - 1, var4, var8);
         this.fill(var1, var5, var2, var3, var5, var4, var6 ? this.glass : this.roof);
         int var9 = (var1 + var3) / 2;
         int var10 = (var2 + var4) / 2;

         for (int var11 = var1; var11 <= var3; var11 += 5) {
            this.fill(var11, 1, var2, var11, var5, var2, this.frame);
            this.fill(var11, 1, var4, var11, var5, var4, this.frame);
            if (var6) {
               this.fill(var11, var5, var2, var11, var5, var4, this.frame);
            } else if (this.details && var11 > var1 && var11 < var3) {
               this.fill(var11, var5 - 1, var10, var11, var5 - 1, var10, this.light);
            }
         }

         if (!var6) {
            this.fill(var1 + 1, 3, var2, var3 - 1, 4, var2, this.glass);
            this.fill(var1 + 1, 3, var4, var3 - 1, 4, var4, this.glass);

            for (int var12 = var2 + 2; var12 < var4; var12 += 4) {
               this.fill(var1, 3, var12, var1, 4, var12 + 1, this.glass);
               this.fill(var3, 3, var12, var3, 4, var12 + 1, this.glass);
            }
         }

         int var13 = var7 == 2 ? 2 : 1;
         this.fill(var9 - var13, 1, var2, var9 + var13, 3, var2, this.air);
         this.fill(var9 - var13, 1, var4, var9 + var13, 3, var4, this.air);
         this.fill(var1, 1, var10 - 1, var1, 3, var10 + 1, this.air);
         this.fill(var3, 1, var10 - 1, var3, 3, var10 + 1, this.air);
      }

      void chimney(int var1, int var2, int var3) {
         this.tank(var1, var2, 2, var3, this.brick, false);
         this.fill(var1 - 2, var3, var2 - 2, var1 + 2, var3, var2 + 2, this.frame);
         this.fill(var1 - 1, var3, var2 - 1, var1 + 1, var3, var2 + 1, this.air);
      }

      void tank(int var1, int var2, int var3, int var4, BlockEntry var5, boolean var6) {
         for (int var7 = -var3; var7 <= var3; var7++) {
            for (int var8 = -var3; var8 <= var3; var8++) {
               int var9 = var7 * var7 + var8 * var8;
               if (var9 <= var3 * var3 + var3) {
                  this.fill(var1 + var7, 0, var2 + var8, var1 + var7, 0, var2 + var8, this.base);
                  if (var9 >= (var3 - 1) * (var3 - 1)) {
                     this.fill(var1 + var7, 1, var2 + var8, var1 + var7, var4 - 1, var2 + var8, var5);
                  }

                  if (var6) {
                     this.fill(var1 + var7, var4, var2 + var8, var1 + var7, var4, var2 + var8, var5);
                  } else if (var9 < (var3 - 1) * (var3 - 1) && var5 != this.brick) {
                     this.fill(var1 + var7, 1, var2 + var8, var1 + var7, 1, var2 + var8, this.water);
                  }
               }
            }
         }

         if (var6) {
            this.fill(var1, var4 + 1, var2, var1, var4 + 1, var2, this.light);
            this.fill(var1 - var3, 2, var2, var1 - var3, 2, var2, this.stripe);
         }
      }

      void conveyor(int var1, int var2, int var3, int var4, int var5) {
         this.fill(var1, var5, var2, var3, var5, var4, this.frame);
         boolean var6 = var3 - var1 >= var4 - var2;
         if (var6) {
            this.fill(var1, var5 + 1, var2, var3, var5 + 1, var2, this.rail);
            this.fill(var1, var5 + 1, var4, var3, var5 + 1, var4, this.rail);

            for (int var7 = var1; var7 <= var3; var7 += 6) {
               this.post(var7, var2, var5 - 1);
               if (var4 != var2) {
                  this.post(var7, var4, var5 - 1);
               }
            }
         } else {
            this.fill(var1, var5 + 1, var2, var1, var5 + 1, var4, this.rail);
            this.fill(var3, var5 + 1, var2, var3, var5 + 1, var4, this.rail);

            for (int var8 = var2; var8 <= var4; var8 += 6) {
               this.post(var1, var8, var5 - 1);
               if (var3 != var1) {
                  this.post(var3, var8, var5 - 1);
               }
            }
         }
      }

      void basin(int var1, int var2, int var3, int var4, int var5) {
         this.fill(var1, 0, var2, var3, 0, var4, this.wall);
         this.fill(var1, 1, var2, var3, var5, var2, this.frame);
         this.fill(var1, 1, var4, var3, var5, var4, this.frame);
         this.fill(var1, 1, var2, var1, var5, var4, this.frame);
         this.fill(var3, 1, var2, var3, var5, var4, this.frame);
         this.fill(var1 + 1, 1, var2 + 1, var3 - 1, 1, var4 - 1, this.water);
      }

      void track(int var1, int var2, int var3, int var4) {
         this.drawRoad(var1, var2, var3, var4);
         if (var3 - var1 > var4 - var2) {
            this.fill(var1, 1, var2 + 1, var3, 1, var2 + 1, this.rail);
            this.fill(var1, 1, var4 - 1, var3, 1, var4 - 1, this.rail);
         } else {
            this.fill(var1 + 1, 1, var2, var1 + 1, 1, var4, this.rail);
            this.fill(var3 - 1, 1, var2, var3 - 1, 1, var4, this.rail);
         }
      }

      void platforms(int var1, int var2, int var3, int var4, int var5) {
         this.fill(var1, var5, var2, var3, var5, var4, this.floor);

         for (int var6 = var1; var6 <= var3; var6 += 5) {
            this.post(var6, var2, var5 - 1);
            this.post(var6, var4, var5 - 1);
         }

         this.fill(var1, var5 + 1, var2, var3, var5 + 1, var2, this.rail);
         this.fill(var1, var5 + 1, var4, var3, var5 + 1, var4, this.rail);

         for (int var7 = 1; var7 < var5; var7++) {
            this.fill(var1 - var7, var7, var2, var1 - var7, var7, Math.min(var4, var2 + 2), this.base);
         }
      }

      void greenhouse(int var1, int var2, int var3, int var4) {
         this.hall(var1, var2, var3, var4, 5, true, 0);

         for (int var5 = 1; var5 <= 3; var5++) {
            this.fill(var1 + var5, 5 + var5, var2, var3 - var5, 5 + var5, var2, this.glass);
            this.fill(var1 + var5, 5 + var5, var4, var3 - var5, 5 + var5, var4, this.glass);
            this.fill(var1 + var5, 5 + var5, var2, var1 + var5, 5 + var5, var4, this.glass);
            this.fill(var3 - var5, 5 + var5, var2, var3 - var5, 5 + var5, var4, this.glass);
         }

         for (int var6 = var1 + 2; var6 < var3 - 1; var6 += 3) {
            this.fill(var6, 1, var2 + 2, var6, 1, var4 - 2, this.garden);
         }
      }

      void campus(int var1) {
         switch (var1) {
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

               for (byte var3 = 17; var3 < 72; var3 += 12) {
                  this.post(var3, 14, 5);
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

               for (byte var2 = 10; var2 <= 64; var2 += 18) {
                  this.arcade(7, var2, 29, var2 + 5, 5);
                  this.drawRoad(30, var2, 41, var2 + 5);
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
               throw new AssertionError(var1);
         }
      }

      void process(int var1) {
         switch (var1) {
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

               for (byte var9 = 34; var9 < 48; var9 += 5) {
                  this.post(var9, 29, 7);
               }
               break;
            case 4:
               this.basin(17, 25, 58, 54, 2);

               for (byte var8 = 23; var8 <= 53; var8 += 10) {
                  this.tank(var8, 34, 4, 11, this.brick, true);
               }

               this.chimney(43, 47, 25);
               this.hall(19, 47, 34, 56, 6, false, 1);
               break;
            case 5:
               this.hall(17, 24, 60, 54, 13, false, 2);

               for (byte var7 = 22; var7 < 60; var7 += 7) {
                  this.fill(var7, 1, 30, var7 + 2, 7, 48, this.frame);
                  this.fill(var7, 1, 35, var7 + 2, 3, 37, this.air);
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
               for (byte var6 = 23; var6 <= 55; var6 += 16) {
                  this.tank(var6, 26, 6, 12, this.frame, true);
                  this.tank(var6, 47, 7, 9, this.frame, true);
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
               for (byte var5 = 22; var5 <= 52; var5 += 10) {
                  this.track(var5, 18, var5 + 5, 58);
                  this.arcade(var5, 30, var5 + 5, 49, 8);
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

               for (byte var4 = 25; var4 <= 53; var4 += 7) {
                  this.tank(var4, 29, 2, 12 + var4 % 3 * 3, this.frame, false);
                  this.tank(var4, 46, 2, 10 + var4 % 4, this.frame, false);
               }

               this.conveyor(21, 34, 57, 38, 10);
               break;
            case 17:
               this.arcade(18, 23, 60, 54, 10);

               for (byte var3 = 22; var3 <= 52; var3 += 10) {
                  this.fill(var3, 1, 28, var3 + 4, 4, 33, this.frame);
                  this.fill(var3, 1, 43, var3 + 4, 6, 48, this.brick);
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

               for (byte var2 = 23; var2 < 59; var2 += 6) {
                  this.fill(var2, 0, 50, var2, 0, 58, this.stripe);
               }
               break;
            default:
               throw new AssertionError(var1);
         }
      }
   }
}
