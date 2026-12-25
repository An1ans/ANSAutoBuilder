package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Register of the built-in buildings; every size is checked against the generator by PresetTest. */
final class ArchPresets {
   static final String PREFIX = "arch.";
   private static final Map<String, Consumer<Arch>> ALL = new LinkedHashMap<>();

   private ArchPresets() {
   }

   static void register(List<OfflinePresetLibrary.PresetInfo> out) {
      add(out, "Житло", "timber_corner", "Фахверковий дім на розі", 49, 25, 49, ArchHomes::timberCorner);
      add(out, "Житло", "thatch", "Хатинка під соломою", 48, 18, 39, ArchHomes::thatch);
      add(out, "Житло", "watermill", "Водяний млин", 48, 27, 41, ArchHomes::watermill);
      add(out, "Житло", "tuscan", "Тосканська вілла", 61, 21, 47, ArchHomes::tuscanVilla);
      add(out, "Житло", "victorian", "Вікторіанський особняк", 46, 34, 44, ArchHomes::victorian);
      add(out, "Житло", "treehouse", "Дім на старому дубі", 42, 38, 43, ArchHomes::treehouse);
      add(out, "Місто", "townhall", "Ратуша з годинником", 53, 49, 38, ArchTown::townHall);
      add(out, "Місто", "paris", "Паризький наріжний дім", 36, 41, 33, ArchTown::parisCorner);
      add(out, "Місто", "bookcafe", "Книгарня-кав’ярня", 29, 27, 27, ArchTown::bookCafe);
      add(out, "Місто", "bakery", "Пекарня", 35, 25, 33, ArchTown::bakery);
      add(out, "Місто", "market", "Критий ринок", 45, 21, 30, ArchTown::marketHall);
      add(out, "Місто", "cinema", "Кінотеатр ар-деко", 33, 32, 39, ArchTown::cinema);
      add(out, "Місто", "firestation", "Пожежна станція", 38, 37, 29, ArchTown::fireStation);
      add(out, "Місто", "skyscraper", "Хмарочос ар-деко", 37, 91, 38, ArchTown::skyscraper);
      add(out, "Місто", "opera", "Опера", 47, 46, 54, ArchTown::opera);
      add(out, "Місто", "library", "Бібліотека", 49, 28, 42, ArchTown::library);
      add(out, "Замки", "rock_castle", "Замок на скелі", 62, 56, 61, ArchCastles::rockCastle);
      add(out, "Замки", "drawbridge", "Брама з підйомним мостом", 51, 32, 39, ArchCastles::gateDrawbridge);
      add(out, "Замки", "watchtower", "Прикордонна вежа", 27, 42, 26, ArchCastles::watchtower);
      add(out, "Замки", "abbey", "Руїни абатства", 37, 21, 52, ArchCastles::abbeyRuins);
      add(out, "Храми", "cathedral", "Готичний собор", 41, 62, 72, ArchCastles::cathedral);
      add(out, "Храми", "greek", "Античний храм", 47, 24, 61, ArchCastles::greekTemple);
      add(out, "Храми", "mosque", "Мечеть", 45, 42, 47, ArchCastles::mosque);
      add(out, "Храми", "pyramid", "Піраміда в джунглях", 58, 37, 54, ArchCastles::pyramid);
      add(out, "Порт і мости", "lighthouse", "Маяк на скелі", 49, 52, 45, ArchWays::lighthouse);
      add(out, "Порт і мости", "fishing_pier", "Рибальський причал", 49, 16, 44, ArchWays::fishingPier);
      add(out, "Порт і мости", "galleon", "Галеон", 29, 42, 63, ArchWays::galleon);
      add(out, "Порт і мости", "house_bridge", "Міст із будинками", 68, 29, 29, ArchWays::houseBridge);
      add(out, "Порт і мости", "suspension", "Підвісний міст", 102, 43, 24, ArchWays::suspension);
      add(out, "Порт і мости", "covered_bridge", "Критий міст", 49, 16, 25, ArchWays::coveredBridge);
      add(out, "Залізниця", "station", "Старий вокзал", 69, 26, 51, ArchWays::station);
      add(out, "Залізниця", "viaduct", "Віадук із потягом", 93, 33, 30, ArchWays::viaduct);
      add(out, "Модерн", "pool_villa", "Вілла з басейном", 64, 17, 50, ArchModern::poolVilla);
      add(out, "Модерн", "cliff_house", "Дім над урвищем", 45, 30, 43, ArchModern::cliffHouse);
      add(out, "Модерн", "glass_office", "Скляний офіс", 41, 66, 39, ArchModern::glassOffice);
      add(out, "Модерн", "twist_tower", "Закручена вежа", 35, 94, 36, ArchModern::twistTower);
      add(out, "Модерн", "motel", "Мотель і заправка", 55, 19, 41, ArchModern::motel);
      add(out, "Парки", "glasshouse", "Стара оранжерея", 53, 25, 44, ArchModern::glasshouse);
      add(out, "Парки", "plaza", "Площа з фонтаном", 49, 14, 49, ArchModern::plaza);
      add(out, "Парки", "ferris", "Колесо огляду", 41, 41, 20, ArchModern::ferrisWheel);
      add(out, "Парки", "bandstand", "Альтанка на ставку", 48, 24, 45, ArchModern::bandstand);
      add(out, "Схід", "tea_house", "Чайний дім", 52, 18, 45, ArchFolk::teaHouse);
      add(out, "Схід", "torii", "Святилище торії", 35, 23, 51, ArchFolk::toriiShrine);
      add(out, "Схід", "japan_castle", "Японський замок", 57, 43, 55, ArchFolk::japanCastle);
      add(out, "Схід", "pagoda", "Пагода", 38, 52, 37, ArchFolk::pagoda);
      add(out, "Схід", "riad", "Марокканський ріад", 51, 18, 44, ArchFolk::riad);
      add(out, "Північ", "longhouse", "Довгий дім вікінгів", 65, 20, 43, ArchFolk::longhouse);
      add(out, "Північ", "stave_church", "Ставкірка", 39, 47, 47, ArchFolk::staveChurch);
      add(out, "Північ", "rorbu", "Рибальські хатини", 61, 24, 36, ArchFolk::rorbu);
      add(out, "Україна", "hata", "Хата-мазанка", 55, 17, 42, ArchFolk::hata);
      add(out, "Україна", "windmill", "Вітряк", 43, 35, 40, ArchFolk::windmill);
      add(out, "Україна", "wood_church", "Козацька церква", 45, 36, 53, ArchFolk::woodChurch);
      add(out, "Житло", "barn", "Ферма з клунею", 61, 21, 49, ArchFolk::barn);
      add(out, "Житло", "forester", "Дім лісника", 43, 22, 38, ArchFolk::forester);
      add(out, "Житло", "canal_row", "Будинки на каналі", 60, 35, 31, ArchFolk::canalRow);
      add(out, "Фентезі", "wizard_tower", "Вежа чарівника", 37, 70, 38, ArchDreams::wizardTower);
      add(out, "Фентезі", "flying_island", "Летючий острів", 64, 58, 45, ArchDreams::flyingIsland);
      add(out, "Фентезі", "mushrooms", "Грибний дім", 45, 26, 37, ArchDreams::mushroomHouse);
      add(out, "Фентезі", "elven", "Ельфійська альтанка", 50, 43, 44, ArchDreams::elvenPavilion);
      add(out, "Фентезі", "dwarf_gate", "Брама гномів", 61, 47, 45, ArchDreams::dwarfGate);
      add(out, "Стімпанк", "airship", "Дирижабль", 25, 40, 57, ArchDreams::airship);
      add(out, "Стімпанк", "clock_workshop", "Годинникова майстерня", 37, 45, 35, ArchDreams::clockWorkshop);
      add(out, "Стімпанк", "walking_house", "Крокуючий дім", 46, 38, 42, ArchDreams::walkingHouse);
      add(out, "Космос", "rocket", "Ракета на старті", 41, 68, 39, ArchDreams::rocketPad);
      add(out, "Космос", "mars_base", "База на Марсі", 61, 20, 50, ArchDreams::marsBase);
      add(out, "Космос", "observatory", "Обсерваторія", 47, 31, 44, ArchDreams::observatory);
      add(out, "Космос", "saucer", "Розбита тарілка", 58, 18, 46, ArchDreams::saucer);
   }

   private static void add(List<OfflinePresetLibrary.PresetInfo> out, String category, String id, String name, int w, int h, int l, Consumer<Arch> body) {
      ALL.put(id, body);
      out.add(new OfflinePresetLibrary.PresetInfo("ANS_" + id, name, category, PREFIX + id, w, h, l, "", "", "", "", ""));
   }

   static StudioDocument build(OfflinePresetLibrary.PresetInfo info) {
      String id = info.archetype.substring(PREFIX.length());
      Consumer<Arch> body = ALL.get(id);
      if (body == null) {
         throw new IllegalArgumentException("Unknown preset " + id);
      }
      Arch a = new Arch(id.hashCode());
      body.accept(a);
      return a.finish(info.name);
   }
}
