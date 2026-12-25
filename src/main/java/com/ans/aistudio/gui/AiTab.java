package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiSession;
import com.ans.aistudio.ai.AiWorkshop;
import com.ans.aistudio.ai.ModelStatus;
import com.ans.aistudio.core.MultiFormatIO;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

/** The AI tab: chat and request on the left, the build in 3D on the right. All state worth keeping lives in AiSession. */
final class AiTab {
   private static final int PROVIDER = 2000, PROMPTS = 2001, STYLE = 2002, PHOTO = 2003, FRESH = 2004, REFINE = 2005, PICK = 2006, SEND = 2007, ANOTHER = 2008,
      QUICK = 2010, BEFORE = 2020, AFTER = 2021, PREVIOUS = 2022, NEXT = 2023, FIT = 2024, SAVE = 2030, EDITOR = 2031, SCHEMATICA = 2032, FOLDER = 2033, LIKE = 2034,
      DRAFT = 2040, CLEAR = 2041, SAMPLE = 2050;
   private static final String[][] ACTIONS = {
      {"Світло", "Додай освітлення: ліхтарі зовні й лампи всередині кожної кімнати"},
      {"Вище", "Зроби будівлю вищою на один поверх у тому самому стилі"},
      {"Стіни", "Заміни матеріал стін на інший, що пасує до даху"},
      {"Дах", "Додай гарний скатний дах зі звисом. Якщо дах уже є, заміни його кращим"}
   };

   private final GuiAnsStudio studio;
   private final Minecraft mc = Minecraft.getMinecraft();
   private final Viewport3DRenderer view = new Viewport3DRenderer();
   private TextArea prompt;
   private GuiTextField name;
   private StudioDocument named;
   private int left, chatTop, chatBottom, viewTop, viewBottom;
   private int scroll, seen = -1, shown = -1, recall = -1, samples;
   private boolean refine, before, turning, panning, moved;
   private long clearUntil;
   private int lastX, lastY;

   AiTab(GuiAnsStudio studio) {
      this.studio = studio;
      view.showAxes = false;
      view.cinematic = true;
      AiSession.open();
      samples = (int)(System.currentTimeMillis() / 1000 % 1000);
   }

   private void button(List<GuiButton> list, int id, int x, int y, int w, int h, String text, String hint, int kind, boolean active) {
      UiTheme.FlatButton button = new UiTheme.FlatButton(id, x, y, w, h, text, UiTheme.ACCENT_CYAN);
      button.hint = hint;
      button.kind = kind;
      button.active = active;
      list.add(button);
   }

   void build(List<GuiButton> list) {
      int width = studio.width, height = studio.height;
      FontRenderer font = AnsFont.get();
      seen = AiSession.changes;
      AiSession.Variant variant = AiSession.current();
      if (variant == null) refine = before = false;
      int position = variant == null ? -1 : System.identityHashCode(variant);
      if (position != shown) {
         shown = position;
         before = false;
         moved = false;
         view.fit();
      }

      left = Math.max(150, Math.min(330, width * 36 / 100));
      int x = 6, w = left - 9, y = 32, third = (w - 4) / 3;
      AiProvider provider = StudioConfig.aiProvider;
      button(list, PROVIDER, x, y, w, 17, provider.label, "Провайдер і модель: " + provider.label + (provider.model.isEmpty() ? "" : " · " + provider.model), 0, false);
      y += 19;
      String style = GuiDetailProfiles.current();
      button(list, PROMPTS, x, y, third, 15, "Промти", "Готові, свої та недавні промти", 0, false);
      button(list, STYLE, x + third + 2, y, third, 15, "Стиль", style.isEmpty() ? "Стиль не вибрано" : "Стиль: " + style, 0, !style.isEmpty());
      int photos = AiSession.photos == null ? 0 : AiSession.photos.length;
      button(list, PHOTO, x + 2 * third + 4, y, w - 2 * third - 4, 15, photos == 0 ? "Фото" : "Фото: " + photos + " ×",
         photos == 0 ? "Схема за фото: вибери 1–4 файли або встав картинку Ctrl+V" : "Прибрати фото", 0, photos > 0);
      chatTop = y + 18;

      int bottom = height - 20;
      if (AiSession.busy()) {
         button(list, SEND, x, bottom - 17, w, 17, "Стоп", "Зупинити генерацію", 4, false);
      } else {
         boolean another = variant != null && (!variant.prompt.isEmpty() || variant.photos());
         int send = another ? (w - 2) / 2 : w;
         button(list, SEND, x, bottom - 17, send, 17, refine ? "Доробити" : "Створити", "Enter надсилає, Shift+Enter починає новий рядок", 3, false);
         if (another) button(list, ANOTHER, x + send + 2, bottom - 17, w - send - 2, 17, "Інша варіація", "Той самий промт ще раз. Ця схема лишиться в історії", 0, false);
      }
      int area = Math.max(34, Math.min(64, height / 7));
      if (prompt == null) {
         prompt = new TextArea(font, PromptBook.TEXT);
         prompt.set(AiSession.typed);
      }
      prompt.place(x + 1, bottom - 20 - area, w - 2, area);
      int top = prompt.y - 4;
      if (refine) {
         int quarter = (w - 6) / 4;
         top -= 15;
         for (int i = 0; i < 4; i++) button(list, QUICK + i, x + i * (quarter + 2), top, i == 3 ? w - 3 * (quarter + 2) : quarter, 14, ACTIONS[i][0], ACTIONS[i][1], 0, false);
         top -= 2;
      }
      top -= 15;
      button(list, FRESH, x, top, third, 15, "Нова", "Нова схема з нуля", 1, !refine);
      button(list, REFINE, x + third + 2, top, third, 15, "Доробити", "Змінити схему на екрані словами", 1, refine);
      button(list, PICK, x + 2 * third + 4, top, w - 2 * third - 4, 15, "Схема…", "Вибрати для доробки будь-яку збережену схему", 0, false);
      chatBottom = top - 3;
      if (chatBottom - chatTop > 60 && !AiSession.chat.isEmpty()) {
         boolean sure = clearUntil > System.currentTimeMillis();
         button(list, CLEAR, x + w - (sure ? 40 : 14), chatTop + 1, sure ? 38 : 12, 11, sure ? "Точно?" : "×", "Очистити чат", sure ? 4 : 1, false);
      }

      int rx = left + 4, rw = width - rx - 6;
      viewTop = 32;
      viewBottom = bottom;
      if (variant == null) {
         name = null;
         named = null;
         int bw = Math.min(260, rw - 12), bx = rx + (rw - bw) / 2, by = Math.max(viewTop + 50, (viewTop + viewBottom) / 2 - 20);
         if (AiSession.hasDraft()) {
            button(list, DRAFT, bx, by, bw, 18, "Відновити останню схему й чат", "Повернути чернетку з минулого разу", 3, false);
            by += 24;
         }
         for (int i = 0; i < 3 && by + 17 < viewBottom; i++, by += 19) {
            String[] sample = PromptBook.sample(samples + i * 7);
            button(list, SAMPLE + i, bx, by, bw, 17, sample[0], sample[1], 0, false);
         }
         return;
      }
      viewTop += 19;
      viewBottom -= 38;
      int fit = Math.min(62, rw / 4), bx = rx;
      if (variant.before != null) {
         button(list, BEFORE, bx, 32, 30, 16, "До", "Схема до цієї зміни", 1, before);
         button(list, AFTER, bx + 32, 32, 38, 16, "Після", "Нова схема", 1, !before);
         bx += 74;
      }
      if (AiSession.variants.size() > 1) {
         button(list, PREVIOUS, bx, 32, 18, 16, "‹", "Попередній варіант, Ctrl+Z", 0, false);
         button(list, NEXT, bx + 52, 32, 18, 16, "›", "Наступний варіант, Ctrl+Y", 0, false);
         list.get(list.size() - 2).enabled = AiSession.index > 0;
         list.get(list.size() - 1).enabled = AiSession.index < AiSession.variants.size() - 1;
      }
      button(list, FIT, rx + rw - fit, 32, fit, 16, "Вмістити", "Показати схему цілком", 0, false);

      int row = bottom - 36, quarter = (rw - 6) / 4;
      String old = name != null && named == variant.doc ? name.getText() : variant.doc.getName();
      boolean focused = name != null && name.isFocused();
      name = new GuiTextField(font, rx + 1, row, rw - quarter - 4, 17);
      name.setMaxStringLength(64);
      name.setText(old);
      name.setFocused(focused);
      named = variant.doc;
      button(list, SAVE, rx + rw - quarter, row - 1, quarter, 18, "Зберегти", "Зберегти у схеми. Наявний файл не затирається: буде v2, v3…", 3, false);
      String[] text = {"В редактор", "Schematica", "Папка схем", "Подобається"};
      String[] hint = {"Відкрити в редакторі. Стару схему там поверне Ctrl+Z", "Показати голограму у світі", "Відкрити папку зі схемами", "Зберегти цей промт або стиль собі"};
      for (int i = 0; i < 4; i++) button(list, EDITOR + i, rx + i * (quarter + 2), bottom - 17, i == 3 ? rw - 3 * (quarter + 2) : quarter, 17, text[i], hint[i], 0, false);
   }

   /** Called every frame before drawing. @return true when the buttons no longer match the state */
   boolean stale() {
      if (clearUntil != 0 && clearUntil < System.currentTimeMillis()) {
         clearUntil = 0;
         return true;
      }
      return seen != AiSession.changes;
   }

   void tick() {
      if (prompt != null) AiSession.typed = prompt.text();
      if (name != null) name.updateCursorCounter();
   }

   private StudioDocument visible() {
      AiSession.Variant variant = AiSession.current();
      return variant == null ? null : before && variant.before != null ? variant.before : variant.doc;
   }

   void draw() {
      FontRenderer font = AnsFont.get();
      int w = left - 9;
      Gui.drawRect(6, chatTop, 6 + w, chatBottom, UiTheme.BG_PANEL);
      AiProvider provider = StudioConfig.aiProvider;
      int badge = ModelStatus.badge(provider);
      drawChat(font, w);
      prompt.draw(refine ? "Що змінити?" : AiSession.photos != null ? "Уточнення до фото" : "Що збудувати?");

      int rx = left + 4, rw = studio.width - rx - 6;
      Gui.drawRect(rx, viewTop, rx + rw, viewBottom, UiTheme.BG_PANEL);
      StudioDocument doc = visible();
      if (doc == null) {
         int middle = Math.max(viewTop + 50, (viewTop + viewBottom) / 2 - 20);
         DarkPurpleStyle.label("Тут з’явиться твоя схема", rx, middle - 40, rw, 12, UiTheme.TEXT_PRIMARY);
         DarkPurpleStyle.label(AiSession.hasDraft() ? "Минулого разу лишилась чернетка" : "Напиши запит зліва або візьми приклад", rx, middle - 24, rw, 12, UiTheme.TEXT_MUTED);
         return;
      }
      if (!moved && StudioConfig.spinPreview) view.yaw = System.currentTimeMillis() % 32000L * 0.01125F;
      view.render(doc, rx, viewTop, rw, viewBottom - viewTop);
      font.drawString(doc.getWidth() + "×" + doc.getHeight() + "×" + doc.getLength(), rx + 5, viewBottom - 12, UiTheme.TEXT_MUTED);
      AiSession.Variant variant = AiSession.current();
      String source = font.trimStringToWidth(variant.source, rw - 80);
      font.drawString(source, rx + rw - 5 - font.getStringWidth(source), viewBottom - 12, UiTheme.TEXT_DIM);
      if (AiSession.variants.size() > 1) {
         DarkPurpleStyle.label(AiSession.index + 1 + "/" + AiSession.variants.size(), rx + (variant.before != null ? 92 : 18), 32, 34, 16, UiTheme.TEXT_PRIMARY);
      }
      DarkPurpleStyle.field(name);
      if (badge != ModelStatus.OK && badge != ModelStatus.UNKNOWN) drawBadge(badge);
   }

   private void drawBadge(int badge) {
      Gui.drawRect(left - 9, 38, left - 5, 43, GuiAiProviders.color(badge));
   }

   private void drawChat(FontRenderer font, int w) {
      int y = chatBottom - 3;
      if (AiSession.busy()) {
         List<String> lines = font.listFormattedStringToWidth(AiSession.state(), w - 12);
         y -= 10 * lines.size() + 5;
         for (int i = 0; i < lines.size(); i++) font.drawString(lines.get(i), 12, y + i * 10, UiTheme.ACCENT_CYAN);
         int run = (int)(System.currentTimeMillis() / 12 % (w - 12 + 40)), bar = chatBottom - 3;
         Gui.drawRect(12, bar, w, bar + 1, UiTheme.BORDER_SUBTLE);
         Gui.drawRect(Math.max(12, run - 28), bar, Math.min(w, run + 12), bar + 1, UiTheme.ACCENT_CYAN);
         y -= 4;
      }
      int skip = scroll;
      for (int i = AiSession.chat.size() - 1; i >= 0 && y > chatTop + 10; i--) {
         AiSession.Line line = AiSession.chat.get(i);
         List<String> lines = font.listFormattedStringToWidth(line.text, w - 14);
         int color = line.user ? UiTheme.TEXT_PRIMARY : line.kind == AiSession.GOOD ? UiTheme.ACCENT_GREEN : line.kind == AiSession.BAD ? UiTheme.ACCENT_RED : UiTheme.TEXT_MUTED;
         int end = y;
         for (int j = lines.size() - 1; j >= 0 && y > chatTop + 10; j--) {
            if (skip > 0) {
               skip--;
               continue;
            }
            y -= 10;
            font.drawString(lines.get(j), 14, y, color);
         }
         if (y < end) {
            if (line.user) Gui.drawRect(9, y, 11, end - 1, UiTheme.ACCENT_CYAN);
            y -= 5;
         }
      }
      // Scrolled past the oldest line.
      if (skip > 0) scroll -= skip;
   }

   private void send(String text) {
      scroll = 0;
      recall = -1;
      if (AiSession.busy()) return;
      if (text.trim().isEmpty() && AiSession.photos == null) {
         studio.say("Напиши, що збудувати, або вибери готовий промт");
         return;
      }
      AiSession.Variant variant = AiSession.current();
      AiSession.start(text, GuiDetailProfiles.wishes(), refine && variant != null ? variant.doc : null, AiSession.photos, false);
      AiSession.photos = null;
      prompt.set("");
      AiSession.typed = "";
   }

   private void show(int position) {
      AiSession.show(position);
      before = false;
   }

   /** Makes any build the one on screen, ready to be changed. */
   void open(StudioDocument doc, String source) {
      AiSession.accept(new AiResult(AiWorkshop.copy(doc), source, "«" + doc.getName() + "» " + doc.getWidth() + "×" + doc.getHeight() + "×" + doc.getLength() + ". Напиши, що змінити.", ""), null, "", false, null);
      refine = true;
   }

   boolean action(int id) {
      AiSession.Variant variant = AiSession.current();
      if (id == PROVIDER) {
         mc.displayGuiScreen(new GuiAiProviders(studio));
      } else if (id == PROMPTS) {
         mc.displayGuiScreen(PromptBook.open(studio, text -> prompt.set(text)));
      } else if (id == STYLE) {
         mc.displayGuiScreen(new GuiDetailProfiles(studio));
      } else if (id == PHOTO) {
         if (AiSession.photos != null) {
            AiSession.photos = null;
            AiSession.changes++;
         } else {
            choosePhotos();
         }
      } else if (id == FRESH) {
         refine = false;
         AiSession.changes++;
      } else if (id == REFINE) {
         if (variant == null) pick();
         else refine = true;
         AiSession.changes++;
      } else if (id == PICK) {
         pick();
      } else if (id == SEND) {
         if (AiSession.busy()) AiSession.stop();
         else send(prompt.text());
      } else if (id == ANOTHER) {
         scroll = 0;
         AiSession.another(GuiDetailProfiles.wishes());
      } else if (id >= QUICK && id < QUICK + 4) {
         send(ACTIONS[id - QUICK][1]);
      } else if (id == BEFORE || id == AFTER) {
         before = id == BEFORE;
         AiSession.changes++;
      } else if (id == PREVIOUS || id == NEXT) {
         show(AiSession.index + (id == NEXT ? 1 : -1));
      } else if (id == FIT) {
         moved = false;
         view.fit();
      } else if (id == DRAFT) {
         AiSession.restore();
      } else if (id == CLEAR) {
         if (clearUntil > System.currentTimeMillis()) {
            clearUntil = 0;
            AiSession.clearChat();
         } else {
            clearUntil = System.currentTimeMillis() + 4000;
            AiSession.changes++;
         }
      } else if (id >= SAMPLE && id < SAMPLE + 3) {
         prompt.set(PromptBook.sample(samples + (id - SAMPLE) * 7)[1]);
         prompt.focused = true;
      } else if (id == FOLDER) {
         File folder = StudioDocument.schematicFolder();
         background("ANS open folder", () -> Desktop.getDesktop().open(folder), "Не вдалося відкрити папку: " + folder.getPath());
      } else if (variant != null && id == LIKE) {
         mc.displayGuiScreen(new GuiKeep(studio, variant));
      } else if (variant != null && (id == SAVE || id == EDITOR || id == SCHEMATICA)) {
         // What is on screen is what gets saved, "before" included.
         StudioDocument doc = visible();
         if (!name.getText().trim().isEmpty()) doc.setName(name.getText().trim());
         if (id == SAVE) {
            boolean saved = doc.saveToSchematicFile(doc.getName());
            studio.say(saved ? "Збережено: " + doc.getName() + ".schematic" : "Не вдалося зберегти. Перевір місце на диску");
            AiSession.add(saved ? "Збережено як «" + doc.getName() + ".schematic»." : "Не вдалося зберегти файл.", saved ? AiSession.GOOD : AiSession.BAD);
            named = null;
         } else if (id == EDITOR) {
            studio.edit(doc);
         } else {
            studio.say(doc.pushToSchematica(mc.thePlayer) ? "Голограма «" + doc.getName() + "» у світі. Закрий меню, щоб побачити" : "Не вдалося передати у Schematica");
         }
      } else {
         return false;
      }
      return true;
   }

   private void pick() {
      List<GuiPickList.Row> rows = new ArrayList<>();
      StudioDocument editor = studio.document();
      rows.add(new GuiPickList.Row("Схема з редактора: " + editor.getName(), editor.getWidth() + "×" + editor.getHeight() + "×" + editor.getLength(), () -> open(editor, "З редактора"), null));
      File[] files = StudioDocument.schematicFolder().listFiles((folder, file) -> file.toLowerCase(Locale.ROOT).matches(".*\\.(schematic|schem|nbt)"));
      if (files != null) {
         Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
         rows.add(new GuiPickList.Row("Збережені схеми, нові зверху", "", null, null));
         for (File file : files) {
            rows.add(new GuiPickList.Row(file.getName(), new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm").format(file.lastModified()) + ", " + (file.length() + 1023) / 1024 + " КБ", () -> {
               StudioDocument doc = MultiFormatIO.importAny(file);
               if (doc == null) AiSession.add("Не вдалося прочитати " + file.getName() + ".", AiSession.BAD);
               else open(doc, "Відкрито");
            }, null));
         }
      }
      mc.displayGuiScreen(new GuiPickList(studio, "Яку схему доробити?", rows));
   }

   private interface Work {
      void run() throws Exception;
   }

   private void background(String title, Work work, String problem) {
      Thread thread = new Thread(() -> {
         try {
            work.run();
         } catch (Exception | LinkageError exception) {
            mc.func_152344_a(() -> AiSession.add(problem, AiSession.BAD));
         }
      }, title);
      thread.setDaemon(true);
      thread.start();
   }

   private void photos(File[] files) {
      if (files.length == 0) return;
      AiSession.photos = Arrays.copyOf(files, Math.min(4, files.length));
      AiSession.add(files.length > 4 ? "Взяв перші 4 фото. Можеш додати опис і натиснути «Створити»." : "Фото додано: " + files.length + ". Можеш додати опис і натиснути «Створити».", AiSession.INFO);
   }

   private void choosePhotos() {
      studio.say("Вікно вибору файлів відкрите. Якщо його не видно, вийди з повного екрана");
      background("ANS photo chooser", () -> {
         JFrame owner = new JFrame();
         owner.setAlwaysOnTop(true);
         owner.setLocationRelativeTo(null);
         try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Фото для схеми, 1–4 файли");
            chooser.setMultiSelectionEnabled(true);
            chooser.setFileFilter(new FileNameExtensionFilter("Зображення (*.png, *.jpg)", "png", "jpg", "jpeg"));
            if (chooser.showOpenDialog(owner) == JFileChooser.APPROVE_OPTION) mc.func_152344_a(() -> photos(chooser.getSelectedFiles()));
         } finally {
            owner.dispose();
         }
      }, "Не вдалося відкрити вибір файлів. Скопіюй картинку й натисни Ctrl+V.");
   }

   /** @return false when the clipboard has no picture, so the text can be pasted instead */
   private boolean pastePhoto() {
      try {
         Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
         if (clipboard.isDataFlavorAvailable(DataFlavor.javaFileListFlavor)) {
            List<File> files = new ArrayList<>();
            for (Object file : (List<?>)clipboard.getData(DataFlavor.javaFileListFlavor)) if (file.toString().toLowerCase(Locale.ROOT).matches(".*\\.(png|jpe?g)")) files.add((File)file);
            photos(files.toArray(new File[0]));
            return !files.isEmpty();
         }
         if (!clipboard.isDataFlavorAvailable(DataFlavor.imageFlavor)) return false;
         Image image = (Image)clipboard.getData(DataFlavor.imageFlavor);
         BufferedImage copy = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_RGB);
         Graphics2D graphics = copy.createGraphics();
         graphics.drawImage(image, 0, 0, null);
         graphics.dispose();
         File file = File.createTempFile("ans-photo-", ".png");
         file.deleteOnExit();
         ImageIO.write(copy, "png", file);
         photos(new File[]{file});
         return true;
      } catch (Exception | LinkageError exception) {
         return false;
      }
   }

   boolean key(char c, int key) {
      if (name != null && name.isFocused()) {
         if (key == 28) name.setFocused(false);
         return key == 28 || name.textboxKeyTyped(c, key);
      }
      boolean ctrl = GuiScreen.isCtrlKeyDown();
      if (ctrl && (key == 44 || key == 21) && !AiSession.variants.isEmpty()) {
         show(AiSession.index + (key == 21 ? 1 : -1));
         return true;
      }
      if (ctrl && key == 47 && pastePhoto()) return true;
      if (prompt.key(c, key)) return true;
      if ((key == 28 || key == 156) && prompt.focused) {
         send(prompt.text());
         return true;
      }
      if (key == 200 || key == 208) {
         List<String> sent = AiSession.history();
         if (sent.isEmpty()) return true;
         recall = Math.max(-1, Math.min(sent.size() - 1, recall + (key == 200 ? 1 : -1)));
         prompt.set(recall < 0 ? "" : sent.get(sent.size() - 1 - recall));
         return true;
      }
      return false;
   }

   private boolean inView(int x, int y) {
      return x > left + 4 && y >= viewTop && y < viewBottom;
   }

   void click(int x, int y, int button) {
      prompt.click(x, y);
      if (name != null) name.mouseClicked(x, y, button);
      lastX = x;
      lastY = y;
      turning = button == 0 && inView(x, y);
      panning = button != 0 && inView(x, y);
      if (turning || panning) moved = true;
   }

   void drag(int x, int y) {
      if (turning) {
         view.yaw += (x - lastX) * 0.65F;
         view.pitch = Math.max(-89.0F, Math.min(89.0F, view.pitch + (y - lastY) * 0.65F));
      } else if (panning) {
         view.panX += x - lastX;
         view.panY += y - lastY;
      }
      lastX = x;
      lastY = y;
   }

   void wheel(int x, int y, boolean up) {
      if (inView(x, y)) view.zoom = Math.max(0.25F, Math.min(8.0F, view.zoom * (up ? 1.15F : 0.87F)));
      else if (y >= chatTop && y < chatBottom) scroll = Math.max(0, scroll + (up ? 3 : -3));
   }
}
