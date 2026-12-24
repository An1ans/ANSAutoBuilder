package com.ans.autobuilder.config;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class ModConfig {
   public static Configuration config;
   public static int defaultTheme=9;
   public static int blocksPerCycle = 10;
   public static int tickInterval = 2;
   public static boolean allowOverworldAnywhere = true;
   public static boolean allowOtherDimensions = false;
   public static boolean replaceSoftBlocks = false;
   public static int normalBuildRadius = 8;
   public static String deluxePermissionNode = "ansautobuilder.deluxe";
   public static String deluxeGroupName = "deluxe";
   public static boolean opCountsAsDeluxe = false;
   public static String[] deluxePlayers = new String[0];
   private static final String[] DEFAULT_BLACKLIST = {"minecraft:bedrock", "minecraft:command_block", "minecraft:end_portal", "minecraft:end_portal_frame", "minecraft:portal", "minecraft:mob_spawner", "minecraft:tnt"};
   public static String[] blacklistedBlocks = DEFAULT_BLACKLIST;
   private static final Set<String> BLACKLIST_SET = new HashSet<>();
   public static boolean enablePlayerLimits = true;
   public static int maxBlocksPerTask = 50000;
   public static int maxQueuedTasksPerPlayer = 5;
   public static int maxConcurrentBuilds = 2;
   public static boolean enableDimensionLimits = false;
   public static int[] blacklistedDimensions = new int[0];
   private static final Set<Integer> BLACKLIST_DIM_SET = new HashSet<>();
   public static boolean enableDailyQuotas = false;
   public static int dailyBlockQuota = 10000;
   public static boolean useStyledMenu = true;
   public static int coordsPanelX = -1;
   public static int coordsPanelY = 16;
   public static boolean coordsCollapsed = false;
   public static boolean gtPresetsBetaAccepted = false;
   public static boolean welcomeNoticeShown = false;
   public static float hologramAlpha = 0.55F;
   public static float highlightBrightness = 1.0F;
   public static boolean showMissingRed = true;
   public static boolean showWrongYellow = true;
   public static boolean showExtraBlue = true;
   public static boolean showCorrectGreen = false;
   public static boolean enableScheduler = true;
   public static int schedulerStartHour = 0;
   public static int schedulerEndHour = 6;
   public static boolean schedulerAllowOffline = false;
   public static boolean schedulerForceNightOnly = false;
   public static boolean enableClaimProtection = true;
   public static boolean claimCheckBlockPlaceEvent = true;
   public static boolean claimBypassForOp = false;
   public static boolean requireServerUtilities = true;
   public static boolean enableLiveCollaboration = true;
   public static int liveMaxSessions = 16;
   public static int liveMaxMembers = 8;
   public static int liveMaxBlocks = 50000;
   public static int liveEditsPerSecond = 20;

   public static void init(File file) {
      config = new Configuration(file);
      sync();
   }

   public static void sync() {
      try {
         config.load();
         config.addCustomCategoryComment("speed", "Налаштування швидкості роботи автобілдера на сервері.");
         defaultTheme=config.getInt("defaultTheme","appearance",9,0,9,"0-8 classic, 9 Amethyst");
         blocksPerCycle = config.getInt(
            "blocksPerCycle", "speed", 10, 1, 256, "Скільки блоків встановлюється за один цикл будівництва (більше значення = швидше будівництво)."
         );
         tickInterval = config.getInt("tickInterval", "speed", 2, 1, 100, "Затримка між циклами будівництва в тіках гри (1 = 20 разів/сек, 2 = 10 разів/сек).");
         config.addCustomCategoryComment("general", "Загальні правила автобілдера.");
         allowOverworldAnywhere = config.getBoolean(
            "allowOverworldAnywhere", "general", true, "Дозволити автобудування в основному світі (Overworld, вимір 0)."
         );
         allowOtherDimensions = config.getBoolean(
            "allowOtherDimensions", "general", false, "Дозволити автобудування також у Пеклі (Nether), Краї (End) та інших вимірах."
         );
         replaceSoftBlocks = config.getBoolean("replaceSoftBlocks", "general", false, "Замінювати м'які блоки (висока трава, сніг) під час будівництва.");
         config.addCustomCategoryComment("permissions", "Налаштування привілею Deluxe та обмеження радіусу для звичайних гравців.");
         normalBuildRadius = config.getInt(
            "normalBuildRadius",
            "permissions",
            8,
            1,
            128,
            "Максимальна відстань у блоках від гравця для звичайного режиму (коли у гравця НЕМАЄ привілею Deluxe)."
         );
         deluxePermissionNode = config.getString(
            "deluxePermissionNode",
            "permissions",
            "ansautobuilder.deluxe",
            "Право (permission node) у Bukkit / LuckPerms / Vault, яке дає режим Deluxe (будівництво без обмеження відстані)."
         );
         deluxeGroupName = config.getString(
            "deluxeGroupName", "permissions", "deluxe", "Назва групи у LuckPerms (або право group.<назва>), яка вважається привілеєм Deluxe."
         );
         opCountsAsDeluxe = config.getBoolean(
            "opCountsAsDeluxe", "permissions", false, "Чи вважати операторів сервера (OP) власниками привілею Deluxe (у одиночній грі гравець зазвичай OP)."
         );
         deluxePlayers = config.getStringList(
            "deluxePlayers",
            "permissions",
            new String[0],
            "Список нікнеймів гравців з привілеєм Deluxe для чистого Forge-сервера без плагінів (також керується командою /ansdeluxe)."
         );
         config.addCustomCategoryComment(
            "blacklist",
            "ЧОРНИЙ СПИСОК БЛОКІВ ДЛЯ АВТОБУДІВНИЦТВА.\nЯк додавати блоки:\n  1. Запишіть кожен блок з нового рядка всередині S:blacklistedBlocks < ... >\n  2. Формат запису: 'modid:blockname' (забороняє всі метадані блока)\n     або 'modid:blockname:meta' (забороняє конкретний варіант метаданих).\n  Приклади:\n     minecraft:bedrock\n     minecraft:tnt\n     gregtech:gt.blockmachines:1234\n  Щоб дізнатись ID блока в грі, наведіть на нього в NEI з увімкненим F3+H."
         );
         blacklistedBlocks = config.getStringList(
            "blacklistedBlocks",
            "blacklist",
            DEFAULT_BLACKLIST,
            "Список заборонених для автобудівництва блоків (формат: modid:blockname або modid:blockname:meta)."
         );
         rebuildBlacklistSet();
         config.addCustomCategoryComment(
            "limits",
            "ЛІМІТИ ПО ГРАВЦЯХ, ВИМІРАХ ТА ДЕННІ КВОТИ.\nЗа замовчуванням додаткові ліміти будівництва та денні квоти ВИМКНЕНО (false). Базові технічні обмеження залишаються активними.\nЩоб увімкнути потрібне обмеження, змініть відповідний прапорець B:enable... на true і налаштуйте числові значення:\n  - B:enablePlayerLimits=true -> вмикає I:maxBlocksPerTask (макс. блоків за 1 завдання) та I:maxQueuedTasksPerPlayer (макс. завдань у черзі гравця).\n  - I:maxConcurrentBuilds -> скільки будівництв виконуються одночасно на сервері (решта чекають черги).\n  - B:enableDimensionLimits=true -> вмикає I:blacklistedDimensions (список ID вимірів, де заборонено будувати, напр. -1 для Незеру, 1 для Краю).\n  - B:enableDailyQuotas=true -> вмикає I:dailyBlockQuota (макс. кількість блоків на 1 гравця за добу)."
         );
         enablePlayerLimits = config.getBoolean(
            "enablePlayerLimits", "limits", true, "Увімкнути ліміти на розмір завдання та кількість завдань у черзі на одного гравця (false = вимкнено)."
         );
         maxBlocksPerTask = config.getInt(
            "maxBlocksPerTask", "limits", 50000, 1, 10000000, "Максимум блоків в одному завданні на гравця (працює лише коли enablePlayerLimits = true)."
         );
         maxQueuedTasksPerPlayer = config.getInt(
            "maxQueuedTasksPerPlayer",
            "limits",
            5,
            1,
            100,
            "Максимум завдань у черзі на одного гравця включно з активним (працює лише коли enablePlayerLimits = true)."
         );
         maxConcurrentBuilds = config.getInt(
            "maxConcurrentBuilds",
            "limits",
            2,
            1,
            100,
            "Максимум одночасних активних будівництв на сервері (решта завдань чекають своєї черги)."
         );
         enableDimensionLimits = config.getBoolean("enableDimensionLimits", "limits", false, "Увімкнути чорний список вимірів (false = вимкнено).");
         Property get2 = config.get(
            "limits",
            "blacklistedDimensions",
            new int[0],
            "Список ID вимірів, де автобудівництво заборонено (працює лише коли enableDimensionLimits = true). Приклад: -1 (Пекло), 1 (Край)."
         );
         blacklistedDimensions = get2.getIntList();
         BLACKLIST_DIM_SET.clear();

         for (int number : blacklistedDimensions) {
            BLACKLIST_DIM_SET.add(number);
         }

         enableDailyQuotas = config.getBoolean(
            "enableDailyQuotas", "limits", false, "Увімкнути денну квоту на кількість поставлених блоків на гравця (false = вимкнено)."
         );
         dailyBlockQuota = config.getInt(
            "dailyBlockQuota",
            "limits",
            10000,
            1,
            100000000,
            "Максимум блоків, які гравець може поставити за 1 календарний день (працює лише коли enableDailyQuotas = true)."
         );
         config.addCustomCategoryComment("client", "Клієнтські налаштування інтерфейсу.");
         useStyledMenu = config.getBoolean(
            "useStyledMenu", "client", true, "Використовувати оновлене меню Schematica від ANS AutoBuilder замість стандартного."
         );
         coordsPanelX = config.getInt("coordsPanelX", "client", -1, -1, 10000, "Збережена X-позиція пересувної панелі координат (-1 = по центру).");
         coordsPanelY = config.getInt("coordsPanelY", "client", 16, 0, 10000, "Збережена Y-позиція пересувної панелі координат.");
         coordsCollapsed = config.getBoolean("coordsCollapsed", "client", false, "Чи згорнута панель координат.");
         gtPresetsBetaAccepted = config.getBoolean(
            "gtPresetsBetaAccepted", "client", false, "Чи прийнято попередження про BETA-режим пресетів мультиблоків GT."
         );
         welcomeNoticeShown = config.getBoolean("welcomeNoticeShown", "client", false, "Чи показано привітальне повідомлення з посиланням на Discord-форум.");
         config.addCustomCategoryComment("hologram", "Налаштування зовнішнього вигляду голограми, рентген-режиму та кольорової індикації.");
         hologramAlpha = config.getFloat("hologramAlpha", "hologram", 0.55F, 0.1F, 1.0F, "Прозорість голограми (0.1 = майже прозора, 1.0 = непрозора).");
         highlightBrightness = config.getFloat(
            "highlightBrightness", "hologram", 1.0F, 0.1F, 2.0F, "Яскравість підсвічування позицій (рамок і кубиків мультиблоків)."
         );
         showMissingRed = config.getBoolean("showMissingRed", "hologram", true, "Підсвічувати відсутні блоки червоним.");
         showWrongYellow = config.getBoolean("showWrongYellow", "hologram", true, "Підсвічувати неправильні блоки (інший блок/мета) жовтим.");
         showExtraBlue = config.getBoolean("showExtraBlue", "hologram", true, "Підсвічувати зайві блоки у світі синім.");
         showCorrectGreen = config.getBoolean("showCorrectGreen", "hologram", false, "Підсвічувати правильні блоки зеленим (false = приховано).");
         config.addCustomCategoryComment(
            "scheduler",
            "ПЛАНУВАЛЬНИК БУДІВНИЦТВА (ЛИШЕ ДЛЯ ПРИВІЛЕЮ DELUXE).\nДозволяє запускати будівництво вночі або у визначені години реального часу. Завдання чекають повернення авторизованого гравця."
         );
         enableScheduler = config.getBoolean("enableScheduler", "scheduler", true, "Дозволити функцію планувальника для Deluxe-гравців.");
         schedulerStartHour = config.getInt(
            "schedulerStartHour", "scheduler", 0, 0, 23, "Година початку дозволеного вікна для планувальника за часом сервера (0..23)."
         );
         schedulerEndHour = config.getInt(
            "schedulerEndHour", "scheduler", 6, 0, 23, "Година завершення дозволеного вікна для планувальника за часом сервера (0..23)."
         );
         schedulerAllowOffline = config.getBoolean(
            "schedulerAllowOffline",
            "scheduler",
            false,
            "Застаріла опція для сумісності зі старим конфігом. Встановлення блоків офлайн вимкнено незалежно від цього прапорця."
         );
         schedulerForceNightOnly = config.getBoolean(
            "schedulerForceNightOnly", "scheduler", false, "Якщо true — усі плановані завдання будуються лише вночі (ігровий час >= 13000)."
         );
         config.addCustomCategoryComment(
            "collaboration", "СПІЛЬНЕ РЕДАГУВАННЯ СХЕМ. Сервер контролює доступ, кількість сесій, учасників і обсяг правок. Не змінює світ напряму."
         );
         enableLiveCollaboration = config.getBoolean("enableLiveCollaboration", "collaboration", true, "Дозволити Live Collaboration на цьому сервері.");
         liveMaxSessions = config.getInt("liveMaxSessions", "collaboration", 16, 1, 64, "Максимум одночасних активних сесій на сервері.");
         liveMaxMembers = config.getInt("liveMaxMembers", "collaboration", 8, 2, 32, "Максимум учасників однієї сесії включно з власником.");
         liveMaxBlocks = config.getInt(
            "liveMaxBlocks",
            "collaboration",
            50000,
            1,
            250000,
            "Максимум вокселів об’єму однієї спільної схеми (включно з повітрям: ширина × висота × довжина)."
         );
         liveEditsPerSecond = config.getInt("liveEditsPerSecond", "collaboration", 20, 1, 100, "Максимум операцій редагування на одного учасника за секунду.");
         config.addCustomCategoryComment(
            "claims",
            "ЗАХИСТ ВІД БУДІВНИЦТВА НА ЧУЖИХ ПРИВАТАХ.\nВиконує базову перевірку Minecraft, Forge BlockEvent.PlaceEvent та спробу перевірки через ServerUtilities. Сторонні плагіни приватів потрібно перевірити перед використанням."
         );
         enableClaimProtection = config.getBoolean("enableClaimProtection", "claims", true, "Увімкнути захист від встановлення блоків у чужих приватах.");
         claimCheckBlockPlaceEvent = config.getBoolean(
            "claimCheckBlockPlaceEvent",
            "claims",
            true,
            "Генерувати BlockEvent.PlaceEvent перед встановленням блока, щоб плагіни/моди приватів могли заблокувати дію."
         );
         claimBypassForOp = config.getBoolean("claimBypassForOp", "claims", false, "Дозволити операторам сервера (OP) ігнорувати перевірку приватів.");
         requireServerUtilities = config.getBoolean("requireServerUtilities", "claims", true, "Вимагати наявність ServerUtilities для прямої перевірки приватів.");
      } finally {
         if (config.hasChanged()) {
            config.save();
         }
      }
   }

   private static void rebuildBlacklistSet() {
      BLACKLIST_SET.clear();
      if (blacklistedBlocks != null) {
         for (String string : blacklistedBlocks) {
            if (string != null) {
               String lowerCase = string.trim().toLowerCase();
               if (!lowerCase.isEmpty()) {
                  BLACKLIST_SET.add(lowerCase);
               }
            }
         }
      }
   }

   public static boolean isBlockBlacklisted(Block block2, int number2) {
      if (block2 != null && !BLACKLIST_SET.isEmpty()) {
         try {
            UniqueIdentifier uniqueIdentifierFor = GameRegistry.findUniqueIdentifierFor(block2);
            if (uniqueIdentifierFor != null) {
               String lowerCase2 = (uniqueIdentifierFor.modId + ":" + uniqueIdentifierFor.name).toLowerCase();
               if (BLACKLIST_SET.contains(lowerCase2)) {
                  return true;
               }

               if (BLACKLIST_SET.contains(lowerCase2 + ":" + (number2 & 15))) {
                  return true;
               }

               if (BLACKLIST_SET.contains(lowerCase2 + ":" + number2)) {
                  return true;
               }
            }

            String nameForObject = Block.blockRegistry.getNameForObject(block2);
            if (nameForObject != null) {
               String lowerCase3 = nameForObject.toLowerCase();
               if (BLACKLIST_SET.contains(lowerCase3)) {
                  return true;
               }

               if (BLACKLIST_SET.contains(lowerCase3 + ":" + (number2 & 15))) {
                  return true;
               }

               if (BLACKLIST_SET.contains(lowerCase3 + ":" + number2)) {
                  return true;
               }
            }
         } catch (Throwable throwable) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isDimensionBlocked(int number3) {
      return enableDimensionLimits && BLACKLIST_DIM_SET.contains(number3);
   }

   public static boolean addDeluxePlayer(String string2) {
      ArrayList<String> arrayList = new ArrayList<>(Arrays.asList(deluxePlayers));

      for (String string3 : arrayList) {
         if (string3.equalsIgnoreCase(string2)) {
            return false;
         }
      }

      arrayList.add(string2);
      saveDeluxeList(arrayList);
      return true;
   }

   public static boolean removeDeluxePlayer(String string4) {
      ArrayList<String> arrayList2 = new ArrayList<>(Arrays.asList(deluxePlayers));
      boolean flag = false;

      for (int number4 = arrayList2.size() - 1; number4 >= 0; number4--) {
         if (((String)arrayList2.get(number4)).equalsIgnoreCase(string4)) {
            arrayList2.remove(number4);
            flag = true;
         }
      }

      if (flag) {
         saveDeluxeList(arrayList2);
      }

      return flag;
   }

   private static String normalizeSchemKey(String string5) {
      return string5 == null ? "" : string5.trim().toLowerCase().replaceAll("[^a-z0-9._-]", "_");
   }

   public static void saveSchematicCoords(String string6, int number5, int number6, int number7) {
      saveSchematicCoords(string6, number5, number6, number7, "");
   }

   public static void saveSchematicCoords(String string7, int number8, int number9, int number10, String string8) {
      if (config != null && string7 != null && !string7.isEmpty()) {
         String normalizeSchemKey2 = normalizeSchemKey(string7);
         String string9 = number8 + "," + number9 + "," + number10;
         if (string8 != null && !string8.isEmpty()) {
            string9 = string9 + "," + string8;
         }

         config.get("saved_schematics", normalizeSchemKey2, "").set(string9);
         config.save();
      }
   }

   public static int[] getSavedSchematicCoords(String string10) {
      if (config != null && string10 != null && !string10.isEmpty()) {
         String normalizeSchemKey3 = normalizeSchemKey(string10);
         if (!config.hasKey("saved_schematics", normalizeSchemKey3)) {
            return null;
         } else {
            String string11 = config.getString(normalizeSchemKey3, "saved_schematics", "", "");
            if (string11 != null && !string11.isEmpty()) {
               String[] split2 = string11.split(",");
               if (split2.length < 3) {
                  return null;
               } else {
                  try {
                     return new int[]{Integer.parseInt(split2[0].trim()), Integer.parseInt(split2[1].trim()), Integer.parseInt(split2[2].trim())};
                  } catch (NumberFormatException numberFormatException) {
                     return null;
                  }
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   public static String getSavedSchematicTransforms(String string12) {
      if (config != null && string12 != null && !string12.isEmpty()) {
         String normalizeSchemKey4 = normalizeSchemKey(string12);
         if (!config.hasKey("saved_schematics", normalizeSchemKey4)) {
            return "";
         } else {
            String string13 = config.getString(normalizeSchemKey4, "saved_schematics", "", "");
            if (string13 != null && !string13.isEmpty()) {
               String[] split3 = string13.split(",", 4);
               return split3.length >= 4 ? split3[3].trim() : "";
            } else {
               return "";
            }
         }
      } else {
         return "";
      }
   }

   public static void clearSchematicCoords(String string14) {
      if (config != null && string14 != null && !string14.isEmpty()) {
         String normalizeSchemKey5 = normalizeSchemKey(string14);
         if (config.hasCategory("saved_schematics") && config.getCategory("saved_schematics").containsKey(normalizeSchemKey5)) {
            config.getCategory("saved_schematics").remove(normalizeSchemKey5);
            config.save();
         }
      }
   }

   public static void saveSchematicAuthor(String string15, String string16) {
      if (config != null && string15 != null && !string15.isEmpty() && string16 != null && !string16.isEmpty()) {
         String normalizeSchemKey6 = normalizeSchemKey(string15);
         config.get("taken_authors", normalizeSchemKey6, "").set(string16);
         config.save();
      }
   }

   public static String getSchematicAuthor(String string17) {
      if (config != null && string17 != null && !string17.isEmpty()) {
         String normalizeSchemKey7 = normalizeSchemKey(string17);
         if (!config.hasKey("taken_authors", normalizeSchemKey7)) {
            return null;
         } else {
            String string18 = config.getString(normalizeSchemKey7, "taken_authors", "", "");
            return string18 != null && !string18.isEmpty() ? string18 : null;
         }
      } else {
         return null;
      }
   }

   public static void clearSchematicAuthor(String string19) {
      if (config != null && string19 != null && !string19.isEmpty()) {
         String normalizeSchemKey8 = normalizeSchemKey(string19);
         if (config.hasCategory("taken_authors") && config.getCategory("taken_authors").containsKey(normalizeSchemKey8)) {
            config.getCategory("taken_authors").remove(normalizeSchemKey8);
            config.save();
         }
      }
   }

   public static void saveCoordsPanelPos(int number11, int number12) {
      coordsPanelX = number11;
      coordsPanelY = number12;
      if (config != null) {
         config.get("client", "coordsPanelX", -1).set(number11);
         config.get("client", "coordsPanelY", 16).set(number12);
         config.save();
      }
   }

   public static void saveCoordsCollapsed(boolean flag2) {
      coordsCollapsed = flag2;
      if (config != null) {
         config.get("client", "coordsCollapsed", false).set(flag2);
         config.save();
      }
   }

   public static void saveGtPresetsBetaAccepted(boolean flag3) {
      gtPresetsBetaAccepted = flag3;
      if (config != null) {
         config.get("client", "gtPresetsBetaAccepted", false).set(flag3);
         config.save();
      }
   }

   public static void saveWelcomeNoticeShown(boolean flag4) {
      welcomeNoticeShown = flag4;
      if (config != null) {
         config.get("client", "welcomeNoticeShown", false).set(flag4);
         config.save();
      }
   }

   public static void saveHologramSettings() {
      if (config != null) {
         config.get("hologram", "hologramAlpha", 0.55F).set(hologramAlpha);
         config.get("hologram", "highlightBrightness", 1.0).set(highlightBrightness);
         config.get("hologram", "showMissingRed", true).set(showMissingRed);
         config.get("hologram", "showWrongYellow", true).set(showWrongYellow);
         config.get("hologram", "showExtraBlue", true).set(showExtraBlue);
         config.get("hologram", "showCorrectGreen", false).set(showCorrectGreen);
         config.save();
      }
   }

   private static void saveDeluxeList(List<String> list) {
      deluxePlayers = list.toArray(new String[0]);
      if (config != null) {
         Property get3 = config.get("permissions", "deluxePlayers", new String[0]);
         get3.set(deluxePlayers);
         config.save();
      }
   }
}
