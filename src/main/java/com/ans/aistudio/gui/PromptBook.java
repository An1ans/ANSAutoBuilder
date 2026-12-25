package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/** Ready requests, the player's own ones, and those already sent. */
final class PromptBook {
   static final int TEXT = 800;
   private static final String[][] READY = {
      {"Будинки"},
      {"Затишний котедж", "Двоповерховий дерев'яний котедж 17×14×15 на кам'яному цоколі: крутий дах зі звисом, димар, ґанок зі стовпами, квіти під вікнами, меблі всередині"},
      {"Сучасна вілла", "Сучасна вілла 28×12×22 з білого кварцу й темного дерева: плаский дах у два рівні, панорамні вікна, тераса, басейн перед будинком"},
      {"Хата під стріхою", "Українська хата 15×11×11: білі стіни, солом'яний дах, сині віконниці, призьба, піч, тин і криниця у дворі"},
      {"Будинок на дереві", "Будинок на великому дереві: товстий стовбур, крона з листя, дві платформи з хатинками, місток між ними, драбина й ліхтарі"},
      {"Замки й вежі"},
      {"Середньовічний замок", "Середньовічний замок 45×28×45: чотири круглі вежі з конусними дахами, мури із зубцями, брама з ґратами, головна будівля посередині двору"},
      {"Вежа мага", "Вежа мага заввишки 34 блоки: круглий кам'яний стовбур, ширша верхівка з вікнами, гострий фіолетовий дах, балкон, бібліотека всередині"},
      {"Маяк", "Маяк 17×32×17 у червоно-білу смугу на скелі: гвинтові сходи, світлова камера зі скла, маленький будиночок доглядача поруч"},
      {"База й техніка"},
      {"Цех для GTNH", "Промисловий цех 41×16×27 для машин GregTech: сталевий каркас, великі вікна, пилчастий дах зі світловими ліхтарями, широкі ворота, вільна підлога всередині, яскраве світло"},
      {"База під куполом", "Наукова база 41×20×41: великий скляний купол на кварцовому кільці, чотири бокові модулі, коридори між ними, світло вздовж підлоги"},
      {"Склад із вежею", "Склад 31×18×21: цегляні стіни, арочний дах, рампа для розвантаження, кран-балка всередині, водонапірна вежа поруч"},
      {"Ангар", "Ангар 45×18×31 з напівкруглим дахом із заліза: відкриті ворота на всю ширину, розмітка на підлозі, диспетчерська збоку"},
      {"Громадські"},
      {"Собор", "Готичний собор 27×34×43: дві вежі на фасаді, велике кругле вікно-роза, контрфорси, високі вітражі, колони й лави всередині"},
      {"Бібліотека", "Бібліотека 31×20×23: колони на фасаді, широкі сходи, скляний купол над залом, книжкові шафи у два яруси, столи й лампи"},
      {"Вокзал", "Залізничний вокзал 45×20×21 з годинниковою вежею: арочні вікна, накрита платформа, дві колії, лавки"},
      {"Краєвиди"},
      {"Японський сад з пагодою", "Триярусна пагода 21×26×21 з вигнутими дахами, перед нею ставок із містком, вишні з рожевої вовни, кам'яні ліхтарі"},
      {"Арковий міст", "Кам'яний арковий міст 45×16×9: три арки, перила, ліхтарі через рівні проміжки, дві башточки на кінцях"},
      {"Летючий острів", "Летючий острів 33×26×33: знизу скеля, що звужується, зверху трава, дерева, водоспад з краю і маленький храм"},
      {"Фонтан для площі", "Площа 25×12×25 з триярусним фонтаном: кварцові чаші, вода, лавки, клумби, чотири ліхтарі"}
   };

   private PromptBook() {
   }

   private static Path file() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio/ans_prompts.properties").toPath();
   }

   /** @return what went wrong, or null when it was saved */
   static String keep(String name, String prompt) {
      try {
         PromptProfileLibrary own = PromptProfileLibrary.read(file(), TEXT);
         if (!own.put(null, name, prompt)) return "Потрібна назва, якої ще немає в списку (до 48 записів).";
         own.write(file());
         return null;
      } catch (IOException | RuntimeException exception) {
         return "Не вдалося записати файл із промтами.";
      }
   }

   static GuiPickList open(GuiScreen parent, Consumer<String> use) {
      List<GuiPickList.Row> rows = new ArrayList<>();
      try {
         PromptProfileLibrary own = PromptProfileLibrary.read(file(), TEXT);
         if (!own.entries.isEmpty()) rows.add(new GuiPickList.Row("Мої", "", null, null));
         for (Map.Entry<String, String> entry : own.entries.entrySet()) {
            rows.add(new GuiPickList.Row(entry.getKey(), entry.getValue(), () -> use.accept(entry.getValue()), () -> {
               try {
                  own.delete(entry.getKey());
                  own.write(file());
               } catch (IOException exception) {
                  AiSession.add("Не вдалося видалити промт із файлу.", AiSession.BAD);
               }
            }));
         }
      } catch (IOException | RuntimeException exception) {
         rows.add(new GuiPickList.Row("Мої промти не прочитано, файл залишено без змін", "", null, null));
      }
      List<String> sent = AiSession.history();
      Collections.reverse(sent);
      if (!sent.isEmpty()) rows.add(new GuiPickList.Row("Недавні", "", null, null));
      for (String text : sent.subList(0, Math.min(8, sent.size()))) rows.add(new GuiPickList.Row(text, "", () -> use.accept(text), null));
      for (String[] ready : READY) {
         rows.add(ready.length == 1 ? new GuiPickList.Row(ready[0], "", null, null) : new GuiPickList.Row(ready[0], ready[1], () -> use.accept(ready[1]), null));
      }
      return new GuiPickList(parent, "Промти", rows);
   }

   static String[] sample(int number) {
      List<String[]> all = new ArrayList<>();
      for (String[] ready : READY) if (ready.length == 2) all.add(ready);
      return all.get(Math.floorMod(number, all.size()));
   }
}
