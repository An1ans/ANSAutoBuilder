package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OfflinePrompt {
   private static final Pattern SIZE = Pattern.compile("(?<![0-9])([0-9]{1,3})\\s*[xх×*]\\s*([0-9]{1,3})\\s*[xх×*]\\s*([0-9]{1,3})(?![0-9])");
   private static final OfflinePrompt.Template HOUSE = new OfflinePrompt.Template("Будинок", "house", 26, 14, 22);

   private OfflinePrompt() {
   }

   static String brief(String var0) {
      String var1 = var0 == null ? "" : var0.trim();

      for (String var5 : new String[]{"\n\nOptional detailing preferences", "\nSaved user design preferences", "\nARCHITECT:"}) {
         int var6 = var1.indexOf(var5);
         if (var6 >= 0) {
            var1 = var1.substring(0, var6).trim();
         }
      }

      return var1;
   }

   static String key(String var0) {
      return brief(var0).toLowerCase(Locale.ROOT).replace('ё', 'е').replace('’', '\'');
   }

   static boolean one(String var0, String... var1) {
      for (String var5 : var1) {
         if (var0.contains(var5)) {
            return true;
         }
      }

      return false;
   }

   private static OfflinePrompt.Template find(String var0) {
      if (one(var0, "супермаркет", "supermarket", "атб", "atb", "крамниц", "магазин", "grocery")) {
         return new OfflinePrompt.Template(one(var0, "атб", "atb") ? "АТБ" : "Магазин", "atb", 48, 14, 32);
      } else if (one(var0, "завод", "фабрик", "factory", "склад", "warehouse", "цех")) {
         return new OfflinePrompt.Template(one(var0, "склад", "warehouse") ? "Склад" : "Заводський цех", "sawtooth_hall", 43, 18, 35);
      } else if (one(var0, "ангар", "hangar", "депо")) {
         return new OfflinePrompt.Template("Ангар", "arch_hangar", 48, 20, 40);
      } else if (one(var0, "замок", "фортец", "castle", "fortress", "крепост")) {
         return new OfflinePrompt.Template("Замок", "castle", 40, 30, 40);
      } else if (one(var0, "міст ", "міст.", "місток", "мост", "bridge")) {
         return new OfflinePrompt.Template("Міст", "arch_bridge", 41, 15, 17);
      } else if (one(var0, "маяк", "lighthouse")) {
         return new OfflinePrompt.Template("Маяк", "lighthouse", 23, 31, 23);
      } else if (one(var0, "веж", "tower", "башн")) {
         return new OfflinePrompt.Template("Вежа", "wizard_tower", 25, 34, 25);
      } else if (one(var0, "пагод", "pagoda", "японськ", "японск")) {
         return new OfflinePrompt.Template("Пагода", "pagoda", 33, 28, 33);
      } else if (one(var0, "куполь", "купол", "теплиц", "greenhouse", "dome")) {
         return new OfflinePrompt.Template("Купол", "bio_dome", 31, 23, 31);
      } else if (one(var0, "острів", "остров", "island")) {
         return new OfflinePrompt.Template("Острів", "sky_island", 33, 22, 33);
      } else if (one(var0, "ракет", "rocket")) {
         return new OfflinePrompt.Template("Ракета", "rocket", 23, 40, 23);
      } else if (one(var0, "арена", "арену", "стадіон", "stadium", "arena")) {
         return new OfflinePrompt.Template("Арена", "arena", 49, 18, 49);
      } else if (one(var0, "храм", "собор", "temple", "cathedral")) {
         return new OfflinePrompt.Template("Храм", "cathedral", 33, 24, 43);
      } else {
         return one(var0, "будинок", "будиноч", "будівл", "хата", "хиж", "котедж", "шале", "вілл", "house", "cottage", "домик", " дом") ? HOUSE : null;
      }
   }

   static boolean newBrief(String var0) {
      String var1 = key(var0) + " ";
      if (var1.contains("additional user instructions:")
         || one(
            var1,
            "допрацюй",
            "покращ",
            "заміни",
            "прибери",
            "поточн",
            "існуюч",
            "existing",
            "replace",
            "remove",
            "edit the",
            "в цій схемі",
            "у цій схемі",
            "в цьому будинку",
            "до цього",
            "у чинній"
         )) {
         return false;
      } else if (one(var1, "нова схема", "нову схему", "з нуля", "from scratch", "new schematic", "create a new")) {
         return true;
      } else {
         return find(var1) == null
            ? false
            : one(var1, "побудуй", "построй", "створи", "создай", "згенер", "сгенер", "зроби", "сделай", "create", "build ", "generate")
               || SIZE.matcher(var1).find() && !one(var1, "збільш", "зменш", "розшир", "resize", "increase", "decrease");
      }
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   static AiResult generate(String var0) {
      String var1 = key(var0);
      if (var1.isEmpty()) {
         return new AiResult(null, "Offline", "Напиши, яку схему побудувати. Наприклад: «будинок 24×12×20».", "");
      } else {
         OfflinePrompt.Template var2 = find(var1 + " ");
         if (var2 == null) {
            var2 = HOUSE;
         }

         Matcher var3 = SIZE.matcher(var1);
         int var4 = var2.w;
         int var5 = var2.h;
         int var6 = var2.l;
         if (var3.find()) {
            var4 = clamp(Integer.parseInt(var3.group(1)), 9, 96);
            var5 = clamp(Integer.parseInt(var3.group(2)), 6, 64);
            var6 = clamp(Integer.parseInt(var3.group(3)), 9, 96);
         }

         String var7 = "minecraft:stonebrick";
         String var8 = "minecraft:planks:1";
         String var9 = "minecraft:stonebrick";
         if (var2 == HOUSE || one(var1, "дерев", "wood", "соснов", "червоного дуба")) {
            var7 = "minecraft:planks";
            var9 = "minecraft:planks:2";
         }

         if (one(var1, "сучасн", "модерн", "modern", "кварц", "quartz", "білий") || "atb".equals(var2.shape)) {
            var7 = "minecraft:quartz_block";
            var8 = "minecraft:stained_hardened_clay:11";
         }

         if (one(var1, "цегл", "кирпич", "brick")) {
            var7 = "minecraft:brick_block";
            var8 = "minecraft:stonebrick";
         }

         if ("АТБ".equals(var2.label)) {
            var8 = "minecraft:stained_hardened_clay:14";
         }

         OfflinePresetLibrary.PresetInfo var10 = new OfflinePresetLibrary.PresetInfo(
            "Offline " + var2.label, var2.label, "Offline", var2.shape, var4, var5, var6, var7, var8, var9, "minecraft:glass", "minecraft:glowstone"
         );
         StudioDocument var11 = OfflinePresetLibrary.buildPreset(var10);
         var11.setName(var2.label + " · офлайн");
         return new AiResult(
            var11, "Offline", "Схема за локальним шаблоном «" + var2.label + "» · " + var4 + "×" + var5 + "×" + var6 + " · без AI-провайдера.", ""
         );
      }
   }

   private static final class Template {
      final String label;
      final String shape;
      final int w;
      final int h;
      final int l;

      Template(String var1, String var2, int var3, int var4, int var5) {
         this.label = var1;
         this.shape = var2;
         this.w = var3;
         this.h = var4;
         this.l = var5;
      }
   }
}
