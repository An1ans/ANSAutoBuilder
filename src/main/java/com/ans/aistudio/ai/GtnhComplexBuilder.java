package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;

public final class GtnhComplexBuilder {
   private GtnhComplexBuilder() {
   }

   public static GtnhComplexBuilder.ComplexResult build(GtnhComplexBuilder.ComplexType complexType, int value60, boolean flag16) {
      if (complexType.ordinal() >= 52) {
         return IndustrialSites.build(complexType.ordinal(), complexType.label, value60, flag16);
      } else {
         int value61 = Math.max(1, Math.min(4, value60));
         if (complexType.ordinal() >= 12) {
            StudioDocument studioDocument11 = Blueprints.factory(complexType.ordinal() - 12, value61, flag16);
            return new GtnhComplexBuilder.ComplexResult(studioDocument11, complexType.desc, StudioStats.compute(studioDocument11).solidBlocks);
         } else {
            int value62 = flag16 ? 6 : 0;
            BlockEntry blockEntry27 = BlockEntry.parse("chisel:factoryblock");
            BlockEntry blockEntry28 = BlockEntry.parse("gregtech:gt.blockcasings1:11");
            BlockEntry blockEntry29 = BlockEntry.parse("minecraft:quartz_block");
            BlockEntry blockEntry30 = BlockEntry.parse("minecraft:obsidian");
            BlockEntry blockEntry31 = BlockEntry.parse("minecraft:stonebrick");
            BlockEntry blockEntry32 = BlockEntry.parse("minecraft:stained_glass:9");
            BlockEntry blockEntry33 = BlockEntry.parse("minecraft:stained_hardened_clay:11");
            BlockEntry blockEntry34 = BlockEntry.parse("minecraft:glowstone");
            StudioDocument studioDocument12;
            String string29;
            switch (complexType) {
               case HANGAR:
                  int value63 = 21 + value61 * 4 + value62;
                  int value64 = 24 + value61 * 4 + value62;
                  int value65 = 13 + value61 * 2;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value63, value65, value64);
                  fill(studioDocument12, 0, 0, 0, value63 - 1, 0, value64 - 1, blockEntry31);

                  for (int index181 = 0; index181 < value64; index181++) {
                     for (int index182 = 0; index182 < value63; index182++) {
                        double value66 = (index182 - (value63 - 1) / 2.0) / (value63 / 2.0);
                        int value67 = (int)Math.round(4.0 + (value65 - 5) * Math.sqrt(Math.max(0.0, 1.0 - value66 * value66)));
                        if (index182 == 0 || index182 == value63 - 1) {
                           for (int index183 = 1; index183 <= value67; index183++) {
                              studioDocument12.setBlockRaw(index182, index183, index181, index181 % 4 == 0 ? blockEntry28 : blockEntry27);
                           }
                        }

                        studioDocument12.setBlockRaw(index182, value67, index181, index181 % 4 == 0 ? blockEntry29 : (Math.abs(value66) < 0.18 ? blockEntry32 : blockEntry28));
                     }

                     if (index181 % 6 == 0) {
                        studioDocument12.setBlockRaw(value63 / 2, value65 - 2, index181, blockEntry34);
                     }
                  }

                  string29 = "Широкий проліт без внутрішніх колон";
                  break;
               case IND_HALL:
                  int value68 = 18 + value61 * 4 + value62;
                  int value69 = 20 + value61 * 4 + value62;
                  int value70 = 12 + value61;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value68, value70, value69);
                  fill(studioDocument12, 0, 0, 0, value68 - 1, 0, value69 - 1, blockEntry31);
                  hollowWall(studioDocument12, 0, 1, 0, value68 - 1, value70 - 5, value69 - 1, blockEntry27);

                  for (int index184 = 2; index184 < value69 - 2; index184 += 4) {
                     for (int index185 = 2; index185 <= value70 - 6; index185++) {
                        studioDocument12.setBlockRaw(0, index185, index184, blockEntry32);
                        studioDocument12.setBlockRaw(0, index185, index184 + 1, blockEntry32);
                        studioDocument12.setBlockRaw(value68 - 1, index185, index184, blockEntry32);
                        studioDocument12.setBlockRaw(value68 - 1, index185, index184 + 1, blockEntry32);
                     }
                  }

                  int value71 = Math.max(5, value68 / 3);

                  for (int index186 = 0; index186 < value68; index186++) {
                     int value72 = index186 % value71;
                     int value73 = value70 - 5 + (int)Math.round((double)value72 / value71 * 4.0);

                     for (int index187 = 0; index187 < value69; index187++) {
                        studioDocument12.setBlockRaw(index186, value73, index187, value72 == 0 ? blockEntry32 : blockEntry28);
                        if (value72 == 0 && index187 % 5 == 0) {
                           studioDocument12.setBlockRaw(index186, value73 - 1, index187, blockEntry34);
                        }
                     }
                  }

                  clear(studioDocument12, value68 / 2 - 2, 1, 0, value68 / 2 + 2, 4, 0);
                  string29 = "Пилоподібний дах з природним світлом";
                  break;
               case CHEM_PLANT:
                  int value74 = 18 + value61 * 4 + value62;
                  int value75 = 22 + value61 * 3 + value62;
                  int value76 = 12 + (flag16 ? 2 : 0);
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value74, value76, value75);
                  fill(studioDocument12, 0, 0, 0, value74 - 1, 0, value75 - 1, BlockEntry.parse("minecraft:stained_hardened_clay:9"));

                  for (int index188 = 1; index188 < value75 - 1; index188++) {
                     studioDocument12.setBlockRaw(value74 / 2, 0, index188, blockEntry33);
                     if (index188 % 4 == 0) {
                        studioDocument12.setBlockRaw(value74 / 2, 0, index188, blockEntry34);
                     }
                  }

                  hollowWall(studioDocument12, 0, 1, 0, value74 - 1, value76 - 2, value75 - 1, blockEntry29);
                  fill(studioDocument12, 0, value76 - 1, 0, value74 - 1, value76 - 1, value75 - 1, blockEntry28);

                  for (int index189 = 3; index189 < value74 - 3; index189 += 4) {
                     for (int index190 = 2; index190 < value76 - 3; index190++) {
                        studioDocument12.setBlockRaw(index189, index190, 0, blockEntry32);
                        studioDocument12.setBlockRaw(index189, index190, value75 - 1, blockEntry32);
                     }
                  }

                  string29 = "Канал для труб по центру залу";
                  break;
               case BLAST_YARD:
                  int value77 = 18 + value61 * 5 + value62;
                  int value78 = 18 + value61 * 2 + value62;
                  int value79 = 15 + value61;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value77, value79, value78);
                  fill(studioDocument12, 0, 0, 0, value77 - 1, 0, value78 - 1, blockEntry30);
                  hollowWall(studioDocument12, 0, 1, 0, value77 - 1, value79 - 5, value78 - 1, blockEntry27);

                  for (int index191 = 4; index191 < value77 - 4; index191 += 6) {
                     for (int index192 = value79 - 4; index192 < value79; index192++) {
                        studioDocument12.setBlockRaw(index191, index192, value78 - 3, blockEntry28);
                        studioDocument12.setBlockRaw(index191 + 1, index192, value78 - 3, blockEntry28);
                     }

                     studioDocument12.setBlockRaw(index191, value79 - 1, value78 - 3, blockEntry34);
                  }

                  clear(studioDocument12, value77 / 2 - 3, 1, 0, value77 / 2 + 3, 5, 0);
                  string29 = "Висока зала з димоходами під печі";
                  break;
               case POWER_HUB:
               case CLEAN_LAB:
               case LOGISTICS:
               case BUNKER:
               default:
                  int value80 = 17 + value61 * 4 + value62;
                  int value81 = 17 + value61 * 4 + value62;
                  int value82 = 11 + value61 + (flag16 ? 2 : 0);
                  BlockEntry blockEntry35 = complexType != GtnhComplexBuilder.ComplexType.BUNKER && complexType != GtnhComplexBuilder.ComplexType.POWER_HUB ? blockEntry29 : blockEntry30;
                  BlockEntry blockEntry36 = complexType == GtnhComplexBuilder.ComplexType.CLEAN_LAB ? BlockEntry.parse("minecraft:iron_bars") : blockEntry28;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value80, value82, value81);
                  fill(studioDocument12, 0, 0, 0, value80 - 1, 0, value81 - 1, blockEntry31);
                  hollowWall(studioDocument12, 0, 1, 0, value80 - 1, value82 - 2, value81 - 1, blockEntry35);
                  fill(studioDocument12, 0, value82 - 1, 0, value80 - 1, value82 - 1, value81 - 1, blockEntry36);

                  for (int index193 = 3; index193 < value80 - 3; index193 += 4) {
                     for (int index194 = 2; index194 <= value82 - 4; index194++) {
                        studioDocument12.setBlockRaw(index193, index194, 0, blockEntry32);
                        studioDocument12.setBlockRaw(index193, index194, value81 - 1, blockEntry32);
                     }
                  }

                  clear(studioDocument12, value80 / 2 - 2, 1, 0, value80 / 2 + 2, 4, 0);
                  studioDocument12.setBlockRaw(value80 / 2, value82 - 2, value81 / 2, blockEntry34);
                  string29 = "Просторий універсальний корпус";
                  break;
               case RING_HALL:
                  int value83 = 11 + value61 * 2 + (flag16 ? 3 : 0);
                  int value84 = value83 * 2 + 3;
                  int value85 = value84;
                  int value86 = 12 + (flag16 ? 2 : 0);
                  int value87 = value84 / 2;
                  int value88 = value84 / 2;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_R" + value83, value84, value86, value84);

                  for (int index195 = 0; index195 < value84; index195++) {
                     for (int index196 = 0; index196 < value85; index196++) {
                        double value89 = Math.hypot(index195 - value87, index196 - value88);
                        if (value89 <= value83) {
                           studioDocument12.setBlockRaw(index195, 0, index196, blockEntry31);
                        }

                        if (Math.abs(value89 - value83) < 1.1) {
                           for (int index197 = 1; index197 < value86 - 1; index197++) {
                              studioDocument12.setBlockRaw(index195, index197, index196, index197 % 4 == 0 ? blockEntry32 : blockEntry28);
                           }
                        }

                        if (value89 <= value83) {
                           studioDocument12.setBlockRaw(index195, value86 - 1, index196, value89 < 4.0 ? blockEntry32 : blockEntry30);
                        }
                     }
                  }

                  studioDocument12.setBlockRaw(value87, value86 - 2, value88, blockEntry34);
                  string29 = "Кругла зала для кільцевих реакторів";
                  break;
               case BIO_DOME:
                  int value90 = 10 + value61 * 2 + (flag16 ? 3 : 0);
                  int value91 = value90 * 2 + 3;
                  int value92 = value91;
                  int value93 = value90 + 3;
                  int value94 = value91 / 2;
                  int value95 = value91 / 2;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_R" + value90, value91, value93, value91);

                  for (int index198 = 0; index198 < value91; index198++) {
                     for (int index199 = 0; index199 < value92; index199++) {
                        double value96 = Math.hypot(index198 - value94, index199 - value95);
                        if (value96 <= value90) {
                           studioDocument12.setBlockRaw(index198, 0, index199, BlockEntry.parse("minecraft:grass"));
                        }
                     }
                  }

                  for (int index200 = 1; index200 < value93; index200++) {
                     double value97 = (double)index200 / (value93 - 1);
                     double value98 = value90 * Math.sqrt(Math.max(0.0, 1.0 - value97 * value97));

                     for (int index201 = 0; index201 < value91; index201++) {
                        for (int index202 = 0; index202 < value92; index202++) {
                           double value99 = Math.hypot(index201 - value94, index202 - value95);
                           if (Math.abs(value99 - value98) < 1.05) {
                              boolean flag17 = index201 == value94 || index202 == value95 || index200 == 1;
                              studioDocument12.setBlockRaw(index201, index200, index202, flag17 ? blockEntry29 : blockEntry32);
                           }
                        }
                     }
                  }

                  studioDocument12.setBlockRaw(value94, value93 - 2, value95, blockEntry34);
                  string29 = "Прозорий купол для агро-ферм";
                  break;
               case SPACE_BAY:
                  int value100 = 15 + value61 * 2 + value62;
                  int value101 = value100;
                  int value102 = 24 + value61 * 4;
                  studioDocument12 = new StudioDocument(complexType.baseId + "_H" + value102, value100, value102, value100);
                  fill(studioDocument12, 0, 0, 0, value100 - 1, 0, value100 - 1, blockEntry30);
                  hollowWall(studioDocument12, 0, 1, 0, value100 - 1, value102 - 1, value100 - 1, blockEntry28);

                  for (int index203 = 4; index203 < value102 - 2; index203 += 5) {
                     for (int index204 = 2; index204 < value100 - 2; index204++) {
                        studioDocument12.setBlockRaw(index204, index203, 0, blockEntry32);
                        studioDocument12.setBlockRaw(index204, index203, value101 - 1, blockEntry32);
                     }
                  }

                  clear(studioDocument12, value100 / 2 - 3, 1, 0, value100 / 2 + 3, 12, 0);
                  string29 = "Високий вертикальний стартовий ангар";
                  break;
               case RAIL_DEPOT:
                  int value103 = 16 + value61 * 3 + value62;
                  int value104 = 28 + value61 * 4 + value62;
                  int value105 = 11 + (flag16 ? 2 : 0);
                  studioDocument12 = new StudioDocument(complexType.baseId + "_x" + value61, value103, value105, value104);
                  fill(studioDocument12, 0, 0, 0, value103 - 1, 0, value104 - 1, blockEntry31);

                  for (int index205 = 0; index205 < value104; index205++) {
                     for (int index206 = 1; index206 < value105 - 1; index206++) {
                        studioDocument12.setBlockRaw(0, index206, index205, index205 % 4 == 0 ? blockEntry28 : blockEntry27);
                        studioDocument12.setBlockRaw(value103 - 1, index206, index205, index205 % 4 == 0 ? blockEntry28 : blockEntry27);
                     }

                     for (int index207 = 0; index207 < value103; index207++) {
                        studioDocument12.setBlockRaw(index207, value105 - 1, index205, index207 == value103 / 2 ? blockEntry32 : blockEntry28);
                     }

                     if (index205 % 6 == 0) {
                        studioDocument12.setBlockRaw(value103 / 2, value105 - 2, index205, blockEntry34);
                     }
                  }

                  string29 = "Наскрізне депо без торцевих стін";
            }

            StudioStats studioStats2 = StudioStats.compute(studioDocument12);
            return new GtnhComplexBuilder.ComplexResult(studioDocument12, string29, studioStats2.solidBlocks);
         }
      }
   }

   private static void fill(StudioDocument studioDocument11, int value60, int value61, int value62, int value63, int value64, int value65, BlockEntry blockEntry27) {
      for (int index181 = value60; index181 <= value63; index181++) {
         for (int index182 = value61; index182 <= value64; index182++) {
            for (int index183 = value62; index183 <= value65; index183++) {
               studioDocument11.setBlockRaw(index181, index182, index183, blockEntry27);
            }
         }
      }
   }

   private static void clear(StudioDocument studioDocument11, int value60, int value61, int value62, int value63, int value64, int value65) {
      for (int index181 = value60; index181 <= value63; index181++) {
         for (int index182 = value61; index182 <= value64; index182++) {
            for (int index183 = value62; index183 <= value65; index183++) {
               studioDocument11.setBlockRaw(index181, index182, index183, BlockEntry.AIR);
            }
         }
      }
   }

   private static void hollowWall(StudioDocument studioDocument11, int value60, int value61, int value62, int value63, int value64, int value65, BlockEntry blockEntry27) {
      for (int index181 = value60; index181 <= value63; index181++) {
         for (int index182 = value61; index182 <= value64; index182++) {
            for (int index183 = value62; index183 <= value65; index183++) {
               if (index181 == value60 || index181 == value63 || index183 == value62 || index183 == value65) {
                  studioDocument11.setBlockRaw(index181, index182, index183, blockEntry27);
               }
            }
         }
      }
   }

   public static class ComplexResult {
      public final StudioDocument doc;
      public final String note;
      public final int totalBlocks;

      public ComplexResult(StudioDocument studioDocument11, String string29, int value60) {
         this.doc = studioDocument11;
         this.note = string29;
         this.totalBlocks = value60;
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
      SITE_000("Ткацька мануфактура", "Цегляний цех із пилоподібним дахом і конторою", "industrial_site_000"),
      SITE_001("Металургійний завод", "Ливарний зал, домна й три димарі", "industrial_site_001"),
      SITE_002("Арковий машинний зал", "Скляне склепіння на залізних ребрах і чотири вежі", "industrial_site_002"),
      SITE_003("Теплоелектростанція", "Дві градирні, турбінний зал і труба", "industrial_site_003"),
      SITE_004("Зерновий елеватор", "Чотири силоси, робоча башта й склад", "industrial_site_004"),
      SITE_005("Заводська пивоварня", "Годинникова вежа, два корпуси й чани надворі", "industrial_site_005"),
      SITE_006("Вантажний порт", "Три склади біля води й два крани", "industrial_site_006"),
      SITE_007("Нафтопереробний завод", "Колони, кульові сховища, резервуари й естакада", "industrial_site_007"),
      SITE_008("Шахта з копром", "Копер, машинний зал, конвеєр і бункер", "industrial_site_008"),
      SITE_009("Складальний завод", "Довгий цех із кран-балками, доками й офісом", "industrial_site_009"),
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

      private ComplexType(String nullxx, String nullxxx, String nullxxxx) {
         this.label = nullxx;
         this.desc = nullxxx;
         this.baseId = nullxxxx;
      }
   }
}
