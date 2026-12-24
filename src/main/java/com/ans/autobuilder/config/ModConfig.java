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

   public static void init(File var0) {
      config = new Configuration(var0);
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
         Property var0 = config.get(
            "limits",
            "blacklistedDimensions",
            new int[0],
            "Список ID вимірів, де автобудівництво заборонено (працює лише коли enableDimensionLimits = true). Приклад: -1 (Пекло), 1 (Край)."
         );
         blacklistedDimensions = var0.getIntList();
         BLACKLIST_DIM_SET.clear();

         for (int var4 : blacklistedDimensions) {
            BLACKLIST_DIM_SET.add(var4);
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
         for (String var3 : blacklistedBlocks) {
            if (var3 != null) {
               String var4 = var3.trim().toLowerCase();
               if (!var4.isEmpty()) {
                  BLACKLIST_SET.add(var4);
               }
            }
         }
      }
   }

   public static boolean isBlockBlacklisted(Block var0, int var1) {
      if (var0 != null && !BLACKLIST_SET.isEmpty()) {
         try {
            UniqueIdentifier var2 = GameRegistry.findUniqueIdentifierFor(var0);
            if (var2 != null) {
               String var3 = (var2.modId + ":" + var2.name).toLowerCase();
               if (BLACKLIST_SET.contains(var3)) {
                  return true;
               }

               if (BLACKLIST_SET.contains(var3 + ":" + (var1 & 15))) {
                  return true;
               }

               if (BLACKLIST_SET.contains(var3 + ":" + var1)) {
                  return true;
               }
            }

            String var6 = Block.blockRegistry.getNameForObject(var0);
            if (var6 != null) {
               String var4 = var6.toLowerCase();
               if (BLACKLIST_SET.contains(var4)) {
                  return true;
               }

               if (BLACKLIST_SET.contains(var4 + ":" + (var1 & 15))) {
                  return true;
               }

               if (BLACKLIST_SET.contains(var4 + ":" + var1)) {
                  return true;
               }
            }
         } catch (Throwable var5) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isDimensionBlocked(int var0) {
      return enableDimensionLimits && BLACKLIST_DIM_SET.contains(var0);
   }

   public static boolean addDeluxePlayer(String var0) {
      ArrayList<String> var1 = new ArrayList<>(Arrays.asList(deluxePlayers));

      for (String var3 : var1) {
         if (var3.equalsIgnoreCase(var0)) {
            return false;
         }
      }

      var1.add(var0);
      saveDeluxeList(var1);
      return true;
   }

   public static boolean removeDeluxePlayer(String var0) {
      ArrayList<String> var1 = new ArrayList<>(Arrays.asList(deluxePlayers));
      boolean var2 = false;

      for (int var3 = var1.size() - 1; var3 >= 0; var3--) {
         if (((String)var1.get(var3)).equalsIgnoreCase(var0)) {
            var1.remove(var3);
            var2 = true;
         }
      }

      if (var2) {
         saveDeluxeList(var1);
      }

      return var2;
   }

   private static String normalizeSchemKey(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase().replaceAll("[^a-z0-9._-]", "_");
   }

   public static void saveSchematicCoords(String var0, int var1, int var2, int var3) {
      saveSchematicCoords(var0, var1, var2, var3, "");
   }

   public static void saveSchematicCoords(String var0, int var1, int var2, int var3, String var4) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var5 = normalizeSchemKey(var0);
         String var6 = var1 + "," + var2 + "," + var3;
         if (var4 != null && !var4.isEmpty()) {
            var6 = var6 + "," + var4;
         }

         config.get("saved_schematics", var5, "").set(var6);
         config.save();
      }
   }

   public static int[] getSavedSchematicCoords(String var0) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var1 = normalizeSchemKey(var0);
         if (!config.hasKey("saved_schematics", var1)) {
            return null;
         } else {
            String var2 = config.getString(var1, "saved_schematics", "", "");
            if (var2 != null && !var2.isEmpty()) {
               String[] var3 = var2.split(",");
               if (var3.length < 3) {
                  return null;
               } else {
                  try {
                     return new int[]{Integer.parseInt(var3[0].trim()), Integer.parseInt(var3[1].trim()), Integer.parseInt(var3[2].trim())};
                  } catch (NumberFormatException var5) {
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

   public static String getSavedSchematicTransforms(String var0) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var1 = normalizeSchemKey(var0);
         if (!config.hasKey("saved_schematics", var1)) {
            return "";
         } else {
            String var2 = config.getString(var1, "saved_schematics", "", "");
            if (var2 != null && !var2.isEmpty()) {
               String[] var3 = var2.split(",", 4);
               return var3.length >= 4 ? var3[3].trim() : "";
            } else {
               return "";
            }
         }
      } else {
         return "";
      }
   }

   public static void clearSchematicCoords(String var0) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var1 = normalizeSchemKey(var0);
         if (config.hasCategory("saved_schematics") && config.getCategory("saved_schematics").containsKey(var1)) {
            config.getCategory("saved_schematics").remove(var1);
            config.save();
         }
      }
   }

   public static void saveSchematicAuthor(String var0, String var1) {
      if (config != null && var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         String var2 = normalizeSchemKey(var0);
         config.get("taken_authors", var2, "").set(var1);
         config.save();
      }
   }

   public static String getSchematicAuthor(String var0) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var1 = normalizeSchemKey(var0);
         if (!config.hasKey("taken_authors", var1)) {
            return null;
         } else {
            String var2 = config.getString(var1, "taken_authors", "", "");
            return var2 != null && !var2.isEmpty() ? var2 : null;
         }
      } else {
         return null;
      }
   }

   public static void clearSchematicAuthor(String var0) {
      if (config != null && var0 != null && !var0.isEmpty()) {
         String var1 = normalizeSchemKey(var0);
         if (config.hasCategory("taken_authors") && config.getCategory("taken_authors").containsKey(var1)) {
            config.getCategory("taken_authors").remove(var1);
            config.save();
         }
      }
   }

   public static void saveCoordsPanelPos(int var0, int var1) {
      coordsPanelX = var0;
      coordsPanelY = var1;
      if (config != null) {
         config.get("client", "coordsPanelX", -1).set(var0);
         config.get("client", "coordsPanelY", 16).set(var1);
         config.save();
      }
   }

   public static void saveCoordsCollapsed(boolean var0) {
      coordsCollapsed = var0;
      if (config != null) {
         config.get("client", "coordsCollapsed", false).set(var0);
         config.save();
      }
   }

   public static void saveGtPresetsBetaAccepted(boolean var0) {
      gtPresetsBetaAccepted = var0;
      if (config != null) {
         config.get("client", "gtPresetsBetaAccepted", false).set(var0);
         config.save();
      }
   }

   public static void saveWelcomeNoticeShown(boolean var0) {
      welcomeNoticeShown = var0;
      if (config != null) {
         config.get("client", "welcomeNoticeShown", false).set(var0);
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

   private static void saveDeluxeList(List<String> var0) {
      deluxePlayers = var0.toArray(new String[0]);
      if (config != null) {
         Property var1 = config.get("permissions", "deluxePlayers", new String[0]);
         var1.set(deluxePlayers);
         config.save();
      }
   }
}
