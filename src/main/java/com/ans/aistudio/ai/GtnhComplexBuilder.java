package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;

public final class GtnhComplexBuilder {
   private GtnhComplexBuilder() {
   }

   public static GtnhComplexBuilder.ComplexResult build(GtnhComplexBuilder.ComplexType var0, int var1, boolean var2) {
      if (var0.ordinal() >= 52) {
         return IndustrialSites.build(var0.ordinal(), var0.label, var1, var2);
      } else {
         int var3 = Math.max(1, Math.min(4, var1));
         if (var0.ordinal() >= 12) {
            StudioDocument var31 = Blueprints.factory(var0.ordinal() - 12, var3, var2);
            return new GtnhComplexBuilder.ComplexResult(var31, var0.desc, StudioStats.compute(var31).solidBlocks);
         } else {
            int var4 = var2 ? 6 : 0;
            BlockEntry var5 = BlockEntry.parse("chisel:factoryblock");
            BlockEntry var6 = BlockEntry.parse("gregtech:gt.blockcasings1:11");
            BlockEntry var7 = BlockEntry.parse("minecraft:quartz_block");
            BlockEntry var8 = BlockEntry.parse("minecraft:obsidian");
            BlockEntry var9 = BlockEntry.parse("minecraft:stonebrick");
            BlockEntry var10 = BlockEntry.parse("minecraft:stained_glass:9");
            BlockEntry var11 = BlockEntry.parse("minecraft:stained_hardened_clay:11");
            BlockEntry var12 = BlockEntry.parse("minecraft:glowstone");
            StudioDocument var13;
            String var14;
            switch (var0) {
               case HANGAR:
                  int var39 = 21 + var3 * 4 + var4;
                  int var48 = 24 + var3 * 4 + var4;
                  int var56 = 13 + var3 * 2;
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var39, var56, var48);
                  fill(var13, 0, 0, 0, var39 - 1, 0, var48 - 1, var9);

                  for (int var66 = 0; var66 < var48; var66++) {
                     for (int var76 = 0; var76 < var39; var76++) {
                        double var80 = (var76 - (var39 - 1) / 2.0) / (var39 / 2.0);
                        int var88 = (int)Math.round(4.0 + (var56 - 5) * Math.sqrt(Math.max(0.0, 1.0 - var80 * var80)));
                        if (var76 == 0 || var76 == var39 - 1) {
                           for (int var90 = 1; var90 <= var88; var90++) {
                              var13.setBlockRaw(var76, var90, var66, var66 % 4 == 0 ? var6 : var5);
                           }
                        }

                        var13.setBlockRaw(var76, var88, var66, var66 % 4 == 0 ? var7 : (Math.abs(var80) < 0.18 ? var10 : var6));
                     }

                     if (var66 % 6 == 0) {
                        var13.setBlockRaw(var39 / 2, var56 - 2, var66, var12);
                     }
                  }

                  var14 = "Широкий проліт без внутрішніх колон";
                  break;
               case IND_HALL:
                  int var38 = 18 + var3 * 4 + var4;
                  int var47 = 20 + var3 * 4 + var4;
                  int var55 = 12 + var3;
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var38, var55, var47);
                  fill(var13, 0, 0, 0, var38 - 1, 0, var47 - 1, var9);
                  hollowWall(var13, 0, 1, 0, var38 - 1, var55 - 5, var47 - 1, var5);

                  for (int var64 = 2; var64 < var47 - 2; var64 += 4) {
                     for (int var74 = 2; var74 <= var55 - 6; var74++) {
                        var13.setBlockRaw(0, var74, var64, var10);
                        var13.setBlockRaw(0, var74, var64 + 1, var10);
                        var13.setBlockRaw(var38 - 1, var74, var64, var10);
                        var13.setBlockRaw(var38 - 1, var74, var64 + 1, var10);
                     }
                  }

                  int var65 = Math.max(5, var38 / 3);

                  for (int var75 = 0; var75 < var38; var75++) {
                     int var79 = var75 % var65;
                     int var84 = var55 - 5 + (int)Math.round((double)var79 / var65 * 4.0);

                     for (int var87 = 0; var87 < var47; var87++) {
                        var13.setBlockRaw(var75, var84, var87, var79 == 0 ? var10 : var6);
                        if (var79 == 0 && var87 % 5 == 0) {
                           var13.setBlockRaw(var75, var84 - 1, var87, var12);
                        }
                     }
                  }

                  clear(var13, var38 / 2 - 2, 1, 0, var38 / 2 + 2, 4, 0);
                  var14 = "Пилоподібний дах з природним світлом";
                  break;
               case CHEM_PLANT:
                  int var37 = 18 + var3 * 4 + var4;
                  int var46 = 22 + var3 * 3 + var4;
                  int var54 = 12 + (var2 ? 2 : 0);
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var37, var54, var46);
                  fill(var13, 0, 0, 0, var37 - 1, 0, var46 - 1, BlockEntry.parse("minecraft:stained_hardened_clay:9"));

                  for (int var62 = 1; var62 < var46 - 1; var62++) {
                     var13.setBlockRaw(var37 / 2, 0, var62, var11);
                     if (var62 % 4 == 0) {
                        var13.setBlockRaw(var37 / 2, 0, var62, var12);
                     }
                  }

                  hollowWall(var13, 0, 1, 0, var37 - 1, var54 - 2, var46 - 1, var7);
                  fill(var13, 0, var54 - 1, 0, var37 - 1, var54 - 1, var46 - 1, var6);

                  for (int var63 = 3; var63 < var37 - 3; var63 += 4) {
                     for (int var73 = 2; var73 < var54 - 3; var73++) {
                        var13.setBlockRaw(var63, var73, 0, var10);
                        var13.setBlockRaw(var63, var73, var46 - 1, var10);
                     }
                  }

                  var14 = "Канал для труб по центру залу";
                  break;
               case BLAST_YARD:
                  int var36 = 18 + var3 * 5 + var4;
                  int var45 = 18 + var3 * 2 + var4;
                  int var53 = 15 + var3;
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var36, var53, var45);
                  fill(var13, 0, 0, 0, var36 - 1, 0, var45 - 1, var8);
                  hollowWall(var13, 0, 1, 0, var36 - 1, var53 - 5, var45 - 1, var5);

                  for (int var61 = 4; var61 < var36 - 4; var61 += 6) {
                     for (int var72 = var53 - 4; var72 < var53; var72++) {
                        var13.setBlockRaw(var61, var72, var45 - 3, var6);
                        var13.setBlockRaw(var61 + 1, var72, var45 - 3, var6);
                     }

                     var13.setBlockRaw(var61, var53 - 1, var45 - 3, var12);
                  }

                  clear(var13, var36 / 2 - 3, 1, 0, var36 / 2 + 3, 5, 0);
                  var14 = "Висока зала з димоходами під печі";
                  break;
               case POWER_HUB:
               case CLEAN_LAB:
               case LOGISTICS:
               case BUNKER:
               default:
                  int var35 = 17 + var3 * 4 + var4;
                  int var44 = 17 + var3 * 4 + var4;
                  int var52 = 11 + var3 + (var2 ? 2 : 0);
                  BlockEntry var60 = var0 != GtnhComplexBuilder.ComplexType.BUNKER && var0 != GtnhComplexBuilder.ComplexType.POWER_HUB ? var7 : var8;
                  BlockEntry var71 = var0 == GtnhComplexBuilder.ComplexType.CLEAN_LAB ? BlockEntry.parse("minecraft:iron_bars") : var6;
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var35, var52, var44);
                  fill(var13, 0, 0, 0, var35 - 1, 0, var44 - 1, var9);
                  hollowWall(var13, 0, 1, 0, var35 - 1, var52 - 2, var44 - 1, var60);
                  fill(var13, 0, var52 - 1, 0, var35 - 1, var52 - 1, var44 - 1, var71);

                  for (int var78 = 3; var78 < var35 - 3; var78 += 4) {
                     for (int var83 = 2; var83 <= var52 - 4; var83++) {
                        var13.setBlockRaw(var78, var83, 0, var10);
                        var13.setBlockRaw(var78, var83, var44 - 1, var10);
                     }
                  }

                  clear(var13, var35 / 2 - 2, 1, 0, var35 / 2 + 2, 4, 0);
                  var13.setBlockRaw(var35 / 2, var52 - 2, var44 / 2, var12);
                  var14 = "Просторий універсальний корпус";
                  break;
               case RING_HALL:
                  int var34 = 11 + var3 * 2 + (var2 ? 3 : 0);
                  int var43 = var34 * 2 + 3;
                  int var51 = var43;
                  int var59 = 12 + (var2 ? 2 : 0);
                  int var70 = var43 / 2;
                  int var77 = var43 / 2;
                  var13 = new StudioDocument(var0.baseId + "_R" + var34, var43, var59, var43);

                  for (int var82 = 0; var82 < var43; var82++) {
                     for (int var86 = 0; var86 < var51; var86++) {
                        double var89 = Math.hypot(var82 - var70, var86 - var77);
                        if (var89 <= var34) {
                           var13.setBlockRaw(var82, 0, var86, var9);
                        }

                        if (Math.abs(var89 - var34) < 1.1) {
                           for (int var25 = 1; var25 < var59 - 1; var25++) {
                              var13.setBlockRaw(var82, var25, var86, var25 % 4 == 0 ? var10 : var6);
                           }
                        }

                        if (var89 <= var34) {
                           var13.setBlockRaw(var82, var59 - 1, var86, var89 < 4.0 ? var10 : var8);
                        }
                     }
                  }

                  var13.setBlockRaw(var70, var59 - 2, var77, var12);
                  var14 = "Кругла зала для кільцевих реакторів";
                  break;
               case BIO_DOME:
                  int var33 = 10 + var3 * 2 + (var2 ? 3 : 0);
                  int var42 = var33 * 2 + 3;
                  int var50 = var42;
                  int var58 = var33 + 3;
                  int var69 = var42 / 2;
                  int var20 = var42 / 2;
                  var13 = new StudioDocument(var0.baseId + "_R" + var33, var42, var58, var42);

                  for (int var21 = 0; var21 < var42; var21++) {
                     for (int var22 = 0; var22 < var50; var22++) {
                        double var23 = Math.hypot(var21 - var69, var22 - var20);
                        if (var23 <= var33) {
                           var13.setBlockRaw(var21, 0, var22, BlockEntry.parse("minecraft:grass"));
                        }
                     }
                  }

                  for (int var81 = 1; var81 < var58; var81++) {
                     double var85 = (double)var81 / (var58 - 1);
                     double var24 = var33 * Math.sqrt(Math.max(0.0, 1.0 - var85 * var85));

                     for (int var26 = 0; var26 < var42; var26++) {
                        for (int var27 = 0; var27 < var50; var27++) {
                           double var28 = Math.hypot(var26 - var69, var27 - var20);
                           if (Math.abs(var28 - var24) < 1.05) {
                              boolean var30 = var26 == var69 || var27 == var20 || var81 == 1;
                              var13.setBlockRaw(var26, var81, var27, var30 ? var7 : var10);
                           }
                        }
                     }
                  }

                  var13.setBlockRaw(var69, var58 - 2, var20, var12);
                  var14 = "Прозорий купол для агро-ферм";
                  break;
               case SPACE_BAY:
                  int var32 = 15 + var3 * 2 + var4;
                  int var41 = var32;
                  int var49 = 24 + var3 * 4;
                  var13 = new StudioDocument(var0.baseId + "_H" + var49, var32, var49, var32);
                  fill(var13, 0, 0, 0, var32 - 1, 0, var32 - 1, var8);
                  hollowWall(var13, 0, 1, 0, var32 - 1, var49 - 1, var32 - 1, var6);

                  for (int var57 = 4; var57 < var49 - 2; var57 += 5) {
                     for (int var68 = 2; var68 < var32 - 2; var68++) {
                        var13.setBlockRaw(var68, var57, 0, var10);
                        var13.setBlockRaw(var68, var57, var41 - 1, var10);
                     }
                  }

                  clear(var13, var32 / 2 - 3, 1, 0, var32 / 2 + 3, 12, 0);
                  var14 = "Високий вертикальний стартовий ангар";
                  break;
               case RAIL_DEPOT:
                  int var15 = 16 + var3 * 3 + var4;
                  int var16 = 28 + var3 * 4 + var4;
                  int var17 = 11 + (var2 ? 2 : 0);
                  var13 = new StudioDocument(var0.baseId + "_x" + var3, var15, var17, var16);
                  fill(var13, 0, 0, 0, var15 - 1, 0, var16 - 1, var9);

                  for (int var18 = 0; var18 < var16; var18++) {
                     for (int var19 = 1; var19 < var17 - 1; var19++) {
                        var13.setBlockRaw(0, var19, var18, var18 % 4 == 0 ? var6 : var5);
                        var13.setBlockRaw(var15 - 1, var19, var18, var18 % 4 == 0 ? var6 : var5);
                     }

                     for (int var67 = 0; var67 < var15; var67++) {
                        var13.setBlockRaw(var67, var17 - 1, var18, var67 == var15 / 2 ? var10 : var6);
                     }

                     if (var18 % 6 == 0) {
                        var13.setBlockRaw(var15 / 2, var17 - 2, var18, var12);
                     }
                  }

                  var14 = "Наскрізне депо без торцевих стін";
            }

            StudioStats var40 = StudioStats.compute(var13);
            return new GtnhComplexBuilder.ComplexResult(var13, var14, var40.solidBlocks);
         }
      }
   }

   private static void fill(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      for (int var8 = var1; var8 <= var4; var8++) {
         for (int var9 = var2; var9 <= var5; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
               var0.setBlockRaw(var8, var9, var10, var7);
            }
         }
      }
   }

   private static void clear(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var7 = var1; var7 <= var4; var7++) {
         for (int var8 = var2; var8 <= var5; var8++) {
            for (int var9 = var3; var9 <= var6; var9++) {
               var0.setBlockRaw(var7, var8, var9, BlockEntry.AIR);
            }
         }
      }
   }

   private static void hollowWall(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      for (int var8 = var1; var8 <= var4; var8++) {
         for (int var9 = var2; var9 <= var5; var9++) {
            for (int var10 = var3; var10 <= var6; var10++) {
               if (var8 == var1 || var8 == var4 || var10 == var3 || var10 == var6) {
                  var0.setBlockRaw(var8, var9, var10, var7);
               }
            }
         }
      }
   }

   public static class ComplexResult {
      public final StudioDocument doc;
      public final String note;
      public final int totalBlocks;

      public ComplexResult(StudioDocument var1, String var2, int var3) {
         this.doc = var1;
         this.note = var2;
         this.totalBlocks = var3;
      }
   }

   public static enum ComplexType {
      HANGAR("Авіа-ангар", "Широкий арочний ангар для великих машин", "factory_hangar"),
      IND_HALL("Індустріальний цех", "Високий цех із пилоподібним дахом і вікнами", "industrial_hall"),
      CHEM_PLANT("Хімічний завод", "Дворядний корпус із каналом для труб", "chem_plant"),
      BLAST_YARD("Доменний двір", "Просторий корпус для печей із димоходами", "blast_yard"),
      POWER_HUB("Енерго-хаб", "Посилений бункер із шинами й галереєю", "power_hub"),
      CLEAN_LAB("Стерильна лаб.", "Світла зала з фільтр-стелею та склом", "clean_lab"),
      RING_HALL("Кільцева зала", "Простора кругла зала під великі кільця", "ring_hall"),
      LOGISTICS("Термінал AE2", "Складський термінал із доками та світлом", "logistics_hub"),
      BIO_DOME("Агро-купол", "Скляний ботанічний ангар для ферм", "bio_dome_hall"),
      SPACE_BAY("Космічний ангар", "Висока вертикальна башта для ракет", "space_bay"),
      RAIL_DEPOT("Залізничне депо", "Довгий наскрізний корпус на 2–4 колії", "rail_depot"),
      BUNKER("Підземний бункер", "Захищений монолітний цех із колонами", "deep_bunker"),
      PLANT_00("Ливарна арка", "Два димарі, галерея та арочна зала", "gtnh_00"),
      PLANT_01("Коксова батарея", "Послідовні печі з боковим проходом", "gtnh_01"),
      PLANT_02("Прокатний стан", "Три наскрізні прольоти", "gtnh_02"),
      PLANT_03("Мідна плавильня", "Високий центральний конвертер", "gtnh_03"),
      PLANT_04("Кар’єрний підйомник", "Копер і приймальне відділення", "gtnh_04"),
      PLANT_05("Дробильна станція", "Каскад корпусів різної висоти", "gtnh_05"),
      PLANT_06("Склад руди", "Шість бункерів і пункт видачі", "gtnh_06"),
      PLANT_07("Ковальський двір", "Відкрита кузня з двома горнами", "gtnh_07"),
      PLANT_08("Нафтоперегонка", "Ректифікаційні колони та естакада", "gtnh_08"),
      PLANT_09("Полімерний завод", "Дві лінії та спільний змішувач", "gtnh_09"),
      PLANT_10("Кислотний басейн", "Чотири ізольовані ванни", "gtnh_10"),
      PLANT_11("Газгольдери", "Дві широкі ємності й диспетчерська", "gtnh_11"),
      PLANT_12("Кріогенний блок", "Кільце охолодження з центральним резервуаром", "gtnh_12"),
      PLANT_13("Очищення води", "Відстійник і фільтрувальні касети", "gtnh_13"),
      PLANT_14("Фармацевтика", "Засклений перехід між чистими зонами", "gtnh_14"),
      PLANT_15("Каталізаторна", "Високий реактор та ряд колон", "gtnh_15"),
      PLANT_16("Турбінна станція", "Подвійний турбінний корпус", "gtnh_16"),
      PLANT_17("Градирні", "Дві гіперболоїдні оболонки", "gtnh_17"),
      PLANT_18("Сонячна ферма", "Похилі фотопанелі і вузол збору", "gtnh_18"),
      PLANT_19("Трансформатори", "Розподільний двір з трьома порталами", "gtnh_19"),
      PLANT_20("Гідровузол", "Гребля, водоскид і три машинні ніші", "gtnh_20"),
      PLANT_21("Геотермальна", "Свердловини навколо парової зали", "gtnh_21"),
      PLANT_22("Термоядро", "Тороїдна камера і чотири опори", "gtnh_22"),
      PLANT_23("Банк енергії", "Матриця накопичувачів із проходами", "gtnh_23"),
      PLANT_24("Вантажний порт", "Док з козловим краном", "gtnh_24"),
      PLANT_25("Сортувальний хаб", "Чотири промені та центральний вузол", "gtnh_25"),
      PLANT_26("Контейнерний парк", "Ряди відкритих складських секцій", "gtnh_26"),
      PLANT_27("Локомотивний цех", "Ремонтні канави та кранова балка", "gtnh_27"),
      PLANT_28("Центр AE2", "Башта з бічними серверними крилами", "gtnh_28"),
      PLANT_29("Шлюз телепортів", "Ряд вільних порталів із підсвіткою", "gtnh_29"),
      PLANT_30("Пасажирський вокзал", "Зала і два криті перони", "gtnh_30"),
      PLANT_31("Сервіс дронів", "Дах із чотирма майданчиками", "gtnh_31"),
      PLANT_32("Біосфера", "Купол із двома малими оранжереями", "gtnh_32"),
      PLANT_33("Пасіка", "Криті павільйони для вуликів", "gtnh_33"),
      PLANT_34("Гідропоніка", "Паралельні грядки під скляним дахом", "gtnh_34"),
      PLANT_35("Обсерваторія", "Вежа з розрізним куполом", "gtnh_35"),
      PLANT_36("Стартовий стіл", "Відкрита платформа та вежа обслуговування", "gtnh_36"),
      PLANT_37("Орбітальна лабораторія", "Чотири капсули навколо ядра", "gtnh_37"),
      PLANT_38("Випробувальний полігон", "Довгий тунель із силовими рамами", "gtnh_38"),
      PLANT_39("Квантовий центр", "Плаваюче ядро в подвійній рамі", "gtnh_39"),
      SITE_000("Збагачення · Анфілада", "Корпуси вздовж осі; збагачення", "industrial_site_000"),
      SITE_001("Ливарня · Анфілада", "Корпуси вздовж осі; ливарня", "industrial_site_001"),
      SITE_002("Енергозал · Анфілада", "Корпуси вздовж осі; енергозал", "industrial_site_002"),
      SITE_003("Хімлабораторія · Анфілада", "Корпуси вздовж осі; хімлабораторія", "industrial_site_003"),
      SITE_004("Термостанція · Анфілада", "Корпуси вздовж осі; термостанція", "industrial_site_004"),
      SITE_005("Склад · Анфілада", "Корпуси вздовж осі; склад", "industrial_site_005"),
      SITE_006("Диспетчерська · Анфілада", "Корпуси вздовж осі; диспетчерська", "industrial_site_006"),
      SITE_007("Сортування · Анфілада", "Корпуси вздовж осі; сортування", "industrial_site_007"),
      SITE_008("Складальна · Анфілада", "Корпуси вздовж осі; складальна", "industrial_site_008"),
      SITE_009("Ремонтна · Анфілада", "Корпуси вздовж осі; ремонтна", "industrial_site_009"),
      SITE_010("Резервуари · Анфілада", "Корпуси вздовж осі; резервуари", "industrial_site_010"),
      SITE_011("Прокатна · Анфілада", "Корпуси вздовж осі; прокатна", "industrial_site_011"),
      SITE_012("Теплиця · Анфілада", "Корпуси вздовж осі; теплиця", "industrial_site_012"),
      SITE_013("Кристалізація · Анфілада", "Корпуси вздовж осі; кристалізація", "industrial_site_013"),
      SITE_014("Депо · Анфілада", "Корпуси вздовж осі; депо", "industrial_site_014"),
      SITE_015("Фільтрація · Анфілада", "Корпуси вздовж осі; фільтрація", "industrial_site_015"),
      SITE_016("Вентиляція · Анфілада", "Корпуси вздовж осі; вентиляція", "industrial_site_016"),
      SITE_017("Мехобробка · Анфілада", "Корпуси вздовж осі; мехобробка", "industrial_site_017"),
      SITE_018("Наукова · Анфілада", "Корпуси вздовж осі; наукова", "industrial_site_018"),
      SITE_019("Пакування · Анфілада", "Корпуси вздовж осі; пакування", "industrial_site_019"),
      SITE_020("Збагачення · Подвір’я", "Три корпуси навколо відкритого двору; збагачення", "industrial_site_020"),
      SITE_021("Ливарня · Подвір’я", "Три корпуси навколо відкритого двору; ливарня", "industrial_site_021"),
      SITE_022("Енергозал · Подвір’я", "Три корпуси навколо відкритого двору; енергозал", "industrial_site_022"),
      SITE_023("Хімлабораторія · Подвір’я", "Три корпуси навколо відкритого двору; хімлабораторія", "industrial_site_023"),
      SITE_024("Термостанція · Подвір’я", "Три корпуси навколо відкритого двору; термостанція", "industrial_site_024"),
      SITE_025("Склад · Подвір’я", "Три корпуси навколо відкритого двору; склад", "industrial_site_025"),
      SITE_026("Диспетчерська · Подвір’я", "Три корпуси навколо відкритого двору; диспетчерська", "industrial_site_026"),
      SITE_027("Сортування · Подвір’я", "Три корпуси навколо відкритого двору; сортування", "industrial_site_027"),
      SITE_028("Складальна · Подвір’я", "Три корпуси навколо відкритого двору; складальна", "industrial_site_028"),
      SITE_029("Ремонтна · Подвір’я", "Три корпуси навколо відкритого двору; ремонтна", "industrial_site_029"),
      SITE_030("Резервуари · Подвір’я", "Три корпуси навколо відкритого двору; резервуари", "industrial_site_030"),
      SITE_031("Прокатна · Подвір’я", "Три корпуси навколо відкритого двору; прокатна", "industrial_site_031"),
      SITE_032("Теплиця · Подвір’я", "Три корпуси навколо відкритого двору; теплиця", "industrial_site_032"),
      SITE_033("Кристалізація · Подвір’я", "Три корпуси навколо відкритого двору; кристалізація", "industrial_site_033"),
      SITE_034("Депо · Подвір’я", "Три корпуси навколо відкритого двору; депо", "industrial_site_034"),
      SITE_035("Фільтрація · Подвір’я", "Три корпуси навколо відкритого двору; фільтрація", "industrial_site_035"),
      SITE_036("Вентиляція · Подвір’я", "Три корпуси навколо відкритого двору; вентиляція", "industrial_site_036"),
      SITE_037("Мехобробка · Подвір’я", "Три корпуси навколо відкритого двору; мехобробка", "industrial_site_037"),
      SITE_038("Наукова · Подвір’я", "Три корпуси навколо відкритого двору; наукова", "industrial_site_038"),
      SITE_039("Пакування · Подвір’я", "Три корпуси навколо відкритого двору; пакування", "industrial_site_039"),
      SITE_040("Збагачення · Два крила", "Два довгі паралельні крила; збагачення", "industrial_site_040"),
      SITE_041("Ливарня · Два крила", "Два довгі паралельні крила; ливарня", "industrial_site_041"),
      SITE_042("Енергозал · Два крила", "Два довгі паралельні крила; енергозал", "industrial_site_042"),
      SITE_043("Хімлабораторія · Два крила", "Два довгі паралельні крила; хімлабораторія", "industrial_site_043"),
      SITE_044("Термостанція · Два крила", "Два довгі паралельні крила; термостанція", "industrial_site_044"),
      SITE_045("Склад · Два крила", "Два довгі паралельні крила; склад", "industrial_site_045"),
      SITE_046("Диспетчерська · Два крила", "Два довгі паралельні крила; диспетчерська", "industrial_site_046"),
      SITE_047("Сортування · Два крила", "Два довгі паралельні крила; сортування", "industrial_site_047"),
      SITE_048("Складальна · Два крила", "Два довгі паралельні крила; складальна", "industrial_site_048"),
      SITE_049("Ремонтна · Два крила", "Два довгі паралельні крила; ремонтна", "industrial_site_049"),
      SITE_050("Резервуари · Два крила", "Два довгі паралельні крила; резервуари", "industrial_site_050"),
      SITE_051("Прокатна · Два крила", "Два довгі паралельні крила; прокатна", "industrial_site_051"),
      SITE_052("Теплиця · Два крила", "Два довгі паралельні крила; теплиця", "industrial_site_052"),
      SITE_053("Кристалізація · Два крила", "Два довгі паралельні крила; кристалізація", "industrial_site_053"),
      SITE_054("Депо · Два крила", "Два довгі паралельні крила; депо", "industrial_site_054"),
      SITE_055("Фільтрація · Два крила", "Два довгі паралельні крила; фільтрація", "industrial_site_055"),
      SITE_056("Вентиляція · Два крила", "Два довгі паралельні крила; вентиляція", "industrial_site_056"),
      SITE_057("Мехобробка · Два крила", "Два довгі паралельні крила; мехобробка", "industrial_site_057"),
      SITE_058("Наукова · Два крила", "Два довгі паралельні крила; наукова", "industrial_site_058"),
      SITE_059("Пакування · Два крила", "Два довгі паралельні крила; пакування", "industrial_site_059"),
      SITE_060("Збагачення · Хрест", "Корпуси на чотирьох сторонах перехрестя; збагачення", "industrial_site_060"),
      SITE_061("Ливарня · Хрест", "Корпуси на чотирьох сторонах перехрестя; ливарня", "industrial_site_061"),
      SITE_062("Енергозал · Хрест", "Корпуси на чотирьох сторонах перехрестя; енергозал", "industrial_site_062"),
      SITE_063("Хімлабораторія · Хрест", "Корпуси на чотирьох сторонах перехрестя; хімлабораторія", "industrial_site_063"),
      SITE_064("Термостанція · Хрест", "Корпуси на чотирьох сторонах перехрестя; термостанція", "industrial_site_064"),
      SITE_065("Склад · Хрест", "Корпуси на чотирьох сторонах перехрестя; склад", "industrial_site_065"),
      SITE_066("Диспетчерська · Хрест", "Корпуси на чотирьох сторонах перехрестя; диспетчерська", "industrial_site_066"),
      SITE_067("Сортування · Хрест", "Корпуси на чотирьох сторонах перехрестя; сортування", "industrial_site_067"),
      SITE_068("Складальна · Хрест", "Корпуси на чотирьох сторонах перехрестя; складальна", "industrial_site_068"),
      SITE_069("Ремонтна · Хрест", "Корпуси на чотирьох сторонах перехрестя; ремонтна", "industrial_site_069"),
      SITE_070("Резервуари · Хрест", "Корпуси на чотирьох сторонах перехрестя; резервуари", "industrial_site_070"),
      SITE_071("Прокатна · Хрест", "Корпуси на чотирьох сторонах перехрестя; прокатна", "industrial_site_071"),
      SITE_072("Теплиця · Хрест", "Корпуси на чотирьох сторонах перехрестя; теплиця", "industrial_site_072"),
      SITE_073("Кристалізація · Хрест", "Корпуси на чотирьох сторонах перехрестя; кристалізація", "industrial_site_073"),
      SITE_074("Депо · Хрест", "Корпуси на чотирьох сторонах перехрестя; депо", "industrial_site_074"),
      SITE_075("Фільтрація · Хрест", "Корпуси на чотирьох сторонах перехрестя; фільтрація", "industrial_site_075"),
      SITE_076("Вентиляція · Хрест", "Корпуси на чотирьох сторонах перехрестя; вентиляція", "industrial_site_076"),
      SITE_077("Мехобробка · Хрест", "Корпуси на чотирьох сторонах перехрестя; мехобробка", "industrial_site_077"),
      SITE_078("Наукова · Хрест", "Корпуси на чотирьох сторонах перехрестя; наукова", "industrial_site_078"),
      SITE_079("Пакування · Хрест", "Корпуси на чотирьох сторонах перехрестя; пакування", "industrial_site_079"),
      SITE_080("Збагачення · Кутовий", "Г-подібне зонування; збагачення", "industrial_site_080"),
      SITE_081("Ливарня · Кутовий", "Г-подібне зонування; ливарня", "industrial_site_081"),
      SITE_082("Енергозал · Кутовий", "Г-подібне зонування; енергозал", "industrial_site_082"),
      SITE_083("Хімлабораторія · Кутовий", "Г-подібне зонування; хімлабораторія", "industrial_site_083"),
      SITE_084("Термостанція · Кутовий", "Г-подібне зонування; термостанція", "industrial_site_084"),
      SITE_085("Склад · Кутовий", "Г-подібне зонування; склад", "industrial_site_085"),
      SITE_086("Диспетчерська · Кутовий", "Г-подібне зонування; диспетчерська", "industrial_site_086"),
      SITE_087("Сортування · Кутовий", "Г-подібне зонування; сортування", "industrial_site_087"),
      SITE_088("Складальна · Кутовий", "Г-подібне зонування; складальна", "industrial_site_088"),
      SITE_089("Ремонтна · Кутовий", "Г-подібне зонування; ремонтна", "industrial_site_089"),
      SITE_090("Резервуари · Кутовий", "Г-подібне зонування; резервуари", "industrial_site_090"),
      SITE_091("Прокатна · Кутовий", "Г-подібне зонування; прокатна", "industrial_site_091"),
      SITE_092("Теплиця · Кутовий", "Г-подібне зонування; теплиця", "industrial_site_092"),
      SITE_093("Кристалізація · Кутовий", "Г-подібне зонування; кристалізація", "industrial_site_093"),
      SITE_094("Депо · Кутовий", "Г-подібне зонування; депо", "industrial_site_094"),
      SITE_095("Фільтрація · Кутовий", "Г-подібне зонування; фільтрація", "industrial_site_095"),
      SITE_096("Вентиляція · Кутовий", "Г-подібне зонування; вентиляція", "industrial_site_096"),
      SITE_097("Мехобробка · Кутовий", "Г-подібне зонування; мехобробка", "industrial_site_097"),
      SITE_098("Наукова · Кутовий", "Г-подібне зонування; наукова", "industrial_site_098"),
      SITE_099("Пакування · Кутовий", "Г-подібне зонування; пакування", "industrial_site_099"),
      SITE_100("Збагачення · Гребінка", "Три виробничі відгалуження; збагачення", "industrial_site_100"),
      SITE_101("Ливарня · Гребінка", "Три виробничі відгалуження; ливарня", "industrial_site_101"),
      SITE_102("Енергозал · Гребінка", "Три виробничі відгалуження; енергозал", "industrial_site_102"),
      SITE_103("Хімлабораторія · Гребінка", "Три виробничі відгалуження; хімлабораторія", "industrial_site_103"),
      SITE_104("Термостанція · Гребінка", "Три виробничі відгалуження; термостанція", "industrial_site_104"),
      SITE_105("Склад · Гребінка", "Три виробничі відгалуження; склад", "industrial_site_105"),
      SITE_106("Диспетчерська · Гребінка", "Три виробничі відгалуження; диспетчерська", "industrial_site_106"),
      SITE_107("Сортування · Гребінка", "Три виробничі відгалуження; сортування", "industrial_site_107"),
      SITE_108("Складальна · Гребінка", "Три виробничі відгалуження; складальна", "industrial_site_108"),
      SITE_109("Ремонтна · Гребінка", "Три виробничі відгалуження; ремонтна", "industrial_site_109"),
      SITE_110("Резервуари · Гребінка", "Три виробничі відгалуження; резервуари", "industrial_site_110"),
      SITE_111("Прокатна · Гребінка", "Три виробничі відгалуження; прокатна", "industrial_site_111"),
      SITE_112("Теплиця · Гребінка", "Три виробничі відгалуження; теплиця", "industrial_site_112"),
      SITE_113("Кристалізація · Гребінка", "Три виробничі відгалуження; кристалізація", "industrial_site_113"),
      SITE_114("Депо · Гребінка", "Три виробничі відгалуження; депо", "industrial_site_114"),
      SITE_115("Фільтрація · Гребінка", "Три виробничі відгалуження; фільтрація", "industrial_site_115"),
      SITE_116("Вентиляція · Гребінка", "Три виробничі відгалуження; вентиляція", "industrial_site_116"),
      SITE_117("Мехобробка · Гребінка", "Три виробничі відгалуження; мехобробка", "industrial_site_117"),
      SITE_118("Наукова · Гребінка", "Три виробничі відгалуження; наукова", "industrial_site_118"),
      SITE_119("Пакування · Гребінка", "Три виробничі відгалуження; пакування", "industrial_site_119"),
      SITE_120("Збагачення · Тераса", "Ступінчасті корпуси; збагачення", "industrial_site_120"),
      SITE_121("Ливарня · Тераса", "Ступінчасті корпуси; ливарня", "industrial_site_121"),
      SITE_122("Енергозал · Тераса", "Ступінчасті корпуси; енергозал", "industrial_site_122"),
      SITE_123("Хімлабораторія · Тераса", "Ступінчасті корпуси; хімлабораторія", "industrial_site_123"),
      SITE_124("Термостанція · Тераса", "Ступінчасті корпуси; термостанція", "industrial_site_124"),
      SITE_125("Склад · Тераса", "Ступінчасті корпуси; склад", "industrial_site_125"),
      SITE_126("Диспетчерська · Тераса", "Ступінчасті корпуси; диспетчерська", "industrial_site_126"),
      SITE_127("Сортування · Тераса", "Ступінчасті корпуси; сортування", "industrial_site_127"),
      SITE_128("Складальна · Тераса", "Ступінчасті корпуси; складальна", "industrial_site_128"),
      SITE_129("Ремонтна · Тераса", "Ступінчасті корпуси; ремонтна", "industrial_site_129"),
      SITE_130("Резервуари · Тераса", "Ступінчасті корпуси; резервуари", "industrial_site_130"),
      SITE_131("Прокатна · Тераса", "Ступінчасті корпуси; прокатна", "industrial_site_131"),
      SITE_132("Теплиця · Тераса", "Ступінчасті корпуси; теплиця", "industrial_site_132"),
      SITE_133("Кристалізація · Тераса", "Ступінчасті корпуси; кристалізація", "industrial_site_133"),
      SITE_134("Депо · Тераса", "Ступінчасті корпуси; депо", "industrial_site_134"),
      SITE_135("Фільтрація · Тераса", "Ступінчасті корпуси; фільтрація", "industrial_site_135"),
      SITE_136("Вентиляція · Тераса", "Ступінчасті корпуси; вентиляція", "industrial_site_136"),
      SITE_137("Мехобробка · Тераса", "Ступінчасті корпуси; мехобробка", "industrial_site_137"),
      SITE_138("Наукова · Тераса", "Ступінчасті корпуси; наукова", "industrial_site_138"),
      SITE_139("Пакування · Тераса", "Ступінчасті корпуси; пакування", "industrial_site_139"),
      SITE_140("Збагачення · Міст", "Пари корпусів із піднятим переходом; збагачення", "industrial_site_140"),
      SITE_141("Ливарня · Міст", "Пари корпусів із піднятим переходом; ливарня", "industrial_site_141"),
      SITE_142("Енергозал · Міст", "Пари корпусів із піднятим переходом; енергозал", "industrial_site_142"),
      SITE_143("Хімлабораторія · Міст", "Пари корпусів із піднятим переходом; хімлабораторія", "industrial_site_143"),
      SITE_144("Термостанція · Міст", "Пари корпусів із піднятим переходом; термостанція", "industrial_site_144"),
      SITE_145("Склад · Міст", "Пари корпусів із піднятим переходом; склад", "industrial_site_145"),
      SITE_146("Диспетчерська · Міст", "Пари корпусів із піднятим переходом; диспетчерська", "industrial_site_146"),
      SITE_147("Сортування · Міст", "Пари корпусів із піднятим переходом; сортування", "industrial_site_147"),
      SITE_148("Складальна · Міст", "Пари корпусів із піднятим переходом; складальна", "industrial_site_148"),
      SITE_149("Ремонтна · Міст", "Пари корпусів із піднятим переходом; ремонтна", "industrial_site_149"),
      SITE_150("Резервуари · Міст", "Пари корпусів із піднятим переходом; резервуари", "industrial_site_150"),
      SITE_151("Прокатна · Міст", "Пари корпусів із піднятим переходом; прокатна", "industrial_site_151"),
      SITE_152("Теплиця · Міст", "Пари корпусів із піднятим переходом; теплиця", "industrial_site_152"),
      SITE_153("Кристалізація · Міст", "Пари корпусів із піднятим переходом; кристалізація", "industrial_site_153"),
      SITE_154("Депо · Міст", "Пари корпусів із піднятим переходом; депо", "industrial_site_154"),
      SITE_155("Фільтрація · Міст", "Пари корпусів із піднятим переходом; фільтрація", "industrial_site_155"),
      SITE_156("Вентиляція · Міст", "Пари корпусів із піднятим переходом; вентиляція", "industrial_site_156"),
      SITE_157("Мехобробка · Міст", "Пари корпусів із піднятим переходом; мехобробка", "industrial_site_157"),
      SITE_158("Наукова · Міст", "Пари корпусів із піднятим переходом; наукова", "industrial_site_158"),
      SITE_159("Пакування · Міст", "Пари корпусів із піднятим переходом; пакування", "industrial_site_159"),
      SITE_160("Збагачення · Кільце", "Замкнене кільце з внутрішнім двором; збагачення", "industrial_site_160"),
      SITE_161("Ливарня · Кільце", "Замкнене кільце з внутрішнім двором; ливарня", "industrial_site_161"),
      SITE_162("Енергозал · Кільце", "Замкнене кільце з внутрішнім двором; енергозал", "industrial_site_162"),
      SITE_163("Хімлабораторія · Кільце", "Замкнене кільце з внутрішнім двором; хімлабораторія", "industrial_site_163"),
      SITE_164("Термостанція · Кільце", "Замкнене кільце з внутрішнім двором; термостанція", "industrial_site_164"),
      SITE_165("Склад · Кільце", "Замкнене кільце з внутрішнім двором; склад", "industrial_site_165"),
      SITE_166("Диспетчерська · Кільце", "Замкнене кільце з внутрішнім двором; диспетчерська", "industrial_site_166"),
      SITE_167("Сортування · Кільце", "Замкнене кільце з внутрішнім двором; сортування", "industrial_site_167"),
      SITE_168("Складальна · Кільце", "Замкнене кільце з внутрішнім двором; складальна", "industrial_site_168"),
      SITE_169("Ремонтна · Кільце", "Замкнене кільце з внутрішнім двором; ремонтна", "industrial_site_169"),
      SITE_170("Резервуари · Кільце", "Замкнене кільце з внутрішнім двором; резервуари", "industrial_site_170"),
      SITE_171("Прокатна · Кільце", "Замкнене кільце з внутрішнім двором; прокатна", "industrial_site_171"),
      SITE_172("Теплиця · Кільце", "Замкнене кільце з внутрішнім двором; теплиця", "industrial_site_172"),
      SITE_173("Кристалізація · Кільце", "Замкнене кільце з внутрішнім двором; кристалізація", "industrial_site_173"),
      SITE_174("Депо · Кільце", "Замкнене кільце з внутрішнім двором; депо", "industrial_site_174"),
      SITE_175("Фільтрація · Кільце", "Замкнене кільце з внутрішнім двором; фільтрація", "industrial_site_175"),
      SITE_176("Вентиляція · Кільце", "Замкнене кільце з внутрішнім двором; вентиляція", "industrial_site_176"),
      SITE_177("Мехобробка · Кільце", "Замкнене кільце з внутрішнім двором; мехобробка", "industrial_site_177"),
      SITE_178("Наукова · Кільце", "Замкнене кільце з внутрішнім двором; наукова", "industrial_site_178"),
      SITE_179("Пакування · Кільце", "Замкнене кільце з внутрішнім двором; пакування", "industrial_site_179"),
      SITE_180("Збагачення · Ешелон", "Каскад зміщених цехів; збагачення", "industrial_site_180"),
      SITE_181("Ливарня · Ешелон", "Каскад зміщених цехів; ливарня", "industrial_site_181"),
      SITE_182("Енергозал · Ешелон", "Каскад зміщених цехів; енергозал", "industrial_site_182"),
      SITE_183("Хімлабораторія · Ешелон", "Каскад зміщених цехів; хімлабораторія", "industrial_site_183"),
      SITE_184("Термостанція · Ешелон", "Каскад зміщених цехів; термостанція", "industrial_site_184"),
      SITE_185("Склад · Ешелон", "Каскад зміщених цехів; склад", "industrial_site_185"),
      SITE_186("Диспетчерська · Ешелон", "Каскад зміщених цехів; диспетчерська", "industrial_site_186"),
      SITE_187("Сортування · Ешелон", "Каскад зміщених цехів; сортування", "industrial_site_187"),
      SITE_188("Складальна · Ешелон", "Каскад зміщених цехів; складальна", "industrial_site_188"),
      SITE_189("Ремонтна · Ешелон", "Каскад зміщених цехів; ремонтна", "industrial_site_189"),
      SITE_190("Резервуари · Ешелон", "Каскад зміщених цехів; резервуари", "industrial_site_190"),
      SITE_191("Прокатна · Ешелон", "Каскад зміщених цехів; прокатна", "industrial_site_191"),
      SITE_192("Теплиця · Ешелон", "Каскад зміщених цехів; теплиця", "industrial_site_192"),
      SITE_193("Кристалізація · Ешелон", "Каскад зміщених цехів; кристалізація", "industrial_site_193"),
      SITE_194("Депо · Ешелон", "Каскад зміщених цехів; депо", "industrial_site_194"),
      SITE_195("Фільтрація · Ешелон", "Каскад зміщених цехів; фільтрація", "industrial_site_195"),
      SITE_196("Вентиляція · Ешелон", "Каскад зміщених цехів; вентиляція", "industrial_site_196"),
      SITE_197("Мехобробка · Ешелон", "Каскад зміщених цехів; мехобробка", "industrial_site_197"),
      SITE_198("Наукова · Ешелон", "Каскад зміщених цехів; наукова", "industrial_site_198"),
      SITE_199("Пакування · Ешелон", "Каскад зміщених цехів; пакування", "industrial_site_199");
      public final String label;
      public final String desc;
      public final String baseId;
      // $VF: synthetic field
      private static final GtnhComplexBuilder.ComplexType[] $VALUES = $values();

      private ComplexType(String nullxx, String nullxxx, String nullxxxx) {
         this.label = nullxx;
         this.desc = nullxxx;
         this.baseId = nullxxxx;
      }
   }
}
