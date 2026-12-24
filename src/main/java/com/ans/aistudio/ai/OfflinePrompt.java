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

   static String brief(String string60) {
      String string61 = string60 == null ? "" : string60.trim();

      for (String string62 : new String[]{"\n\nOptional detailing preferences", "\nSaved user design preferences", "\nARCHITECT:"}) {
         int value192 = string61.indexOf(string62);
         if (value192 >= 0) {
            string61 = string61.substring(0, value192).trim();
         }
      }

      return string61;
   }

   static String key(String string60) {
      return brief(string60).toLowerCase(Locale.ROOT).replace('ё', 'е').replace('’', '\'');
   }

   static boolean one(String string60, String... stringArray10) {
      for (String string61 : stringArray10) {
         if (string60.contains(string61)) {
            return true;
         }
      }

      return false;
   }

   private static OfflinePrompt.Template find(String string60) {
      if (one(string60, "супермаркет", "supermarket", "атб", "atb", "крамниц", "магазин", "grocery")) {
         return new OfflinePrompt.Template(one(string60, "атб", "atb") ? "АТБ" : "Магазин", "atb", 48, 14, 32);
      } else if (one(string60, "завод", "фабрик", "factory", "склад", "warehouse", "цех")) {
         return new OfflinePrompt.Template(one(string60, "склад", "warehouse") ? "Склад" : "Заводський цех", "sawtooth_hall", 43, 18, 35);
      } else if (one(string60, "ангар", "hangar", "депо")) {
         return new OfflinePrompt.Template("Ангар", "arch_hangar", 48, 20, 40);
      } else if (one(string60, "замок", "фортец", "castle", "fortress", "крепост")) {
         return new OfflinePrompt.Template("Замок", "castle", 40, 30, 40);
      } else if (one(string60, "міст ", "міст.", "місток", "мост", "bridge")) {
         return new OfflinePrompt.Template("Міст", "arch_bridge", 41, 15, 17);
      } else if (one(string60, "маяк", "lighthouse")) {
         return new OfflinePrompt.Template("Маяк", "lighthouse", 23, 31, 23);
      } else if (one(string60, "веж", "tower", "башн")) {
         return new OfflinePrompt.Template("Вежа", "wizard_tower", 25, 34, 25);
      } else if (one(string60, "пагод", "pagoda", "японськ", "японск")) {
         return new OfflinePrompt.Template("Пагода", "pagoda", 33, 28, 33);
      } else if (one(string60, "куполь", "купол", "теплиц", "greenhouse", "dome")) {
         return new OfflinePrompt.Template("Купол", "bio_dome", 31, 23, 31);
      } else if (one(string60, "острів", "остров", "island")) {
         return new OfflinePrompt.Template("Острів", "sky_island", 33, 22, 33);
      } else if (one(string60, "ракет", "rocket")) {
         return new OfflinePrompt.Template("Ракета", "rocket", 23, 40, 23);
      } else if (one(string60, "арена", "арену", "стадіон", "stadium", "arena")) {
         return new OfflinePrompt.Template("Арена", "arena", 49, 18, 49);
      } else if (one(string60, "храм", "собор", "temple", "cathedral")) {
         return new OfflinePrompt.Template("Храм", "cathedral", 33, 24, 43);
      } else {
         return one(string60, "будинок", "будиноч", "будівл", "хата", "хиж", "котедж", "шале", "вілл", "house", "cottage", "домик", " дом") ? HOUSE : null;
      }
   }

   static boolean newBrief(String string60) {
      String string61 = key(string60) + " ";
      if (string61.contains("additional user instructions:")
         || one(
            string61,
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
      } else if (one(string61, "нова схема", "нову схему", "з нуля", "from scratch", "new schematic", "create a new")) {
         return true;
      } else {
         return find(string61) == null
            ? false
            : one(string61, "побудуй", "построй", "створи", "создай", "згенер", "сгенер", "зроби", "сделай", "create", "build ", "generate")
               || SIZE.matcher(string61).find() && !one(string61, "збільш", "зменш", "розшир", "resize", "increase", "decrease");
      }
   }

   private static int clamp(int value192, int value193, int value194) {
      return Math.max(value193, Math.min(value194, value192));
   }

   static AiResult generate(String string60) {
      String string61 = key(string60);
      if (string61.isEmpty()) {
         return new AiResult(null, "Offline", "Напиши, яку схему побудувати. Наприклад: «будинок 24×12×20».", "");
      } else {
         OfflinePrompt.Template template = find(string61 + " ");
         if (template == null) {
            template = HOUSE;
         }

         Matcher matcher3 = SIZE.matcher(string61);
         int value192 = template.w;
         int value193 = template.h;
         int value194 = template.l;
         if (matcher3.find()) {
            value192 = clamp(Integer.parseInt(matcher3.group(1)), 9, 96);
            value193 = clamp(Integer.parseInt(matcher3.group(2)), 6, 64);
            value194 = clamp(Integer.parseInt(matcher3.group(3)), 9, 96);
         }

         String string62 = "minecraft:stonebrick";
         String string63 = "minecraft:planks:1";
         String string64 = "minecraft:stonebrick";
         if (template == HOUSE || one(string61, "дерев", "wood", "соснов", "червоного дуба")) {
            string62 = "minecraft:planks";
            string64 = "minecraft:planks:2";
         }

         if (one(string61, "сучасн", "модерн", "modern", "кварц", "quartz", "білий") || "atb".equals(template.shape)) {
            string62 = "minecraft:quartz_block";
            string63 = "minecraft:stained_hardened_clay:11";
         }

         if (one(string61, "цегл", "кирпич", "brick")) {
            string62 = "minecraft:brick_block";
            string63 = "minecraft:stonebrick";
         }

         if ("АТБ".equals(template.label)) {
            string63 = "minecraft:stained_hardened_clay:14";
         }

         OfflinePresetLibrary.PresetInfo presetInfo4 = new OfflinePresetLibrary.PresetInfo(
            "Offline " + template.label, template.label, "Offline", template.shape, value192, value193, value194, string62, string63, string64, "minecraft:glass", "minecraft:glowstone"
         );
         StudioDocument studioDocument23 = OfflinePresetLibrary.buildPreset(presetInfo4);
         studioDocument23.setName(template.label + " · офлайн");
         return new AiResult(
            studioDocument23, "Offline", "Схема за локальним шаблоном «" + template.label + "» · " + value192 + "×" + value193 + "×" + value194 + " · без AI-провайдера.", ""
         );
      }
   }

   private static final class Template {
      final String label;
      final String shape;
      final int w;
      final int h;
      final int l;

      Template(String string60, String string61, int value192, int value193, int value194) {
         this.label = string60;
         this.shape = string61;
         this.w = value192;
         this.h = value193;
         this.l = value194;
      }
   }
}
