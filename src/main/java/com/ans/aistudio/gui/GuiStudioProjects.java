package com.ans.aistudio.gui;

import com.ans.aistudio.core.Scenes;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioProjects;
import com.ans.aistudio.editor.SchematicDiff;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Saved schemes. The first page lists projects, the second one the versions of a project. */
public final class GuiStudioProjects extends GuiScreen {
   private static final int ROW = 38, TOP = 46;
   /** A bigger scheme is drawn only when it is selected: a list full of them would be slow. */
   private static final int THUMB_BLOCKS = 40000;

   /** A line of either list. A project shows its latest version. */
   private static final class Row {
      StudioProjects.Project project;
      String version;
      StudioProjects.Version info;
      CatalogPreview preview;
   }

   private interface Work {
      void run() throws IOException;
   }

   private final GuiScreen parent;
   private final StudioProjects store = StudioProjects.shared();
   private final List<Row> rows = new ArrayList<>();
   private final Map<String, CatalogPreview> previews = new HashMap<>();
   private final CatalogPreview difference = new CatalogPreview();
   private StudioProjects.Project project;
   private Row selected;
   private GuiTextField search;
   private String query = "", status = "";
   private int scroll, listW, listH;
   private long clicked;
   private boolean loaded;

   private String question;
   private GuiTextField answer;
   private Work accepted;

   public GuiStudioProjects(GuiScreen parent) {
      this.parent = parent;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (question == null) fill(selected == null ? null : key(selected));
      buttons();
   }

   private String key(Row row) {
      return project == null ? row.project.id : row.version;
   }

   private void fill(String keep) {
      rows.clear();
      selected = null;
      difference.clear();
      attempt(() -> {
         if (project == null) {
            String text = query.trim().toLowerCase(Locale.ROOT);
            for (StudioProjects.Project p : store.list()) {
               if (!(p.name + " " + p.folder + " " + p.tags).toLowerCase(Locale.ROOT).contains(text)) continue;
               List<String> versions = store.versions(p.id);
               row(p, versions.isEmpty() ? null : versions.get(0));
            }
         } else {
            for (String version : store.versions(project.id)) row(project, version);
         }
      });
      for (Row row : rows) if (key(row).equals(keep)) selected = row;
      if (selected == null && !rows.isEmpty()) selected = rows.get(0);
   }

   private void row(StudioProjects.Project p, String version) {
      Row row = new Row();
      row.project = p;
      row.version = version;
      try {
         if (version != null) row.info = store.info(p.id, version);
      } catch (IOException damaged) {
         // The row stays and says so.
      }
      rows.add(row);
   }

   private void attempt(Work work) {
      try {
         work.run();
      } catch (IOException | RuntimeException e) {
         status = e.getMessage() == null ? "Не вдалося" : e.getMessage();
      }
   }

   private void button(int id, int x, int y, int w, String text, boolean on, int kind) {
      UiTheme.FlatButton b = new UiTheme.FlatButton(id, x, y, w, 18, text, kind == 4 ? UiTheme.ACCENT_RED : UiTheme.ACCENT_CYAN);
      b.kind = kind;
      b.enabled = on;
      buttonList.add(b);
   }

   private void buttons() {
      buttonList.clear();
      listW = width * 58 / 100 - 8;
      listH = height - TOP - 48;
      scroll(0);
      if (question != null) {
         int x = (width - 260) / 2, y = (height - 90) / 2;
         if (answer != null) {
            String text = answer.getText();
            answer = new GuiTextField(fontRendererObj, x + 12, y + 30, 236, 18);
            answer.setMaxStringLength(64);
            answer.setText(text);
            answer.setFocused(true);
         }
         button(20, x + 12, y + 62, 115, "Скасувати", true, 0);
         button(21, x + 133, y + 62, 115, answer == null ? "Видалити" : "Готово", true, answer == null ? 4 : 3);
         return;
      }
      boolean on = selected != null, whole = on && selected.info != null;
      button(9, width - 66, 6, 58, "Назад", true, 0);
      if (project == null) {
         search = new GuiTextField(fontRendererObj, 9, 25, listW - 2, 16);
         search.setText(query);
         search.setFocused(true);
         button(1, listW + 16, 24, width - listW - 24, "Зберегти поточну схему", true, 3);
      } else {
         search = null;
         button(1, listW + 16, 24, width - listW - 24, "Зберегти версію", true, 3);
      }
      String[] names = project == null ? new String[]{"Відкрити", "Версії", "Назва", "Копія", "Видалити"}
         : new String[]{"Повернути", "Окремо", "З поточною", "З попередньою", "Видалити"};
      int w = (width - 16) / 5;
      for (int i = 0; i < 5; i++) {
         boolean can = i == 0 || project != null && i < 4 ? whole : on;
         if (project != null && i == 3) can &= rows.indexOf(selected) < rows.size() - 1;
         button(2 + i, 8 + i * w, height - 24, w - 3, names[i], can, i == 0 ? 3 : i == 4 ? 4 : 0);
      }
   }

   private void ask(String question, String text, Work accepted) {
      this.question = question;
      this.accepted = accepted;
      answer = null;
      if (text != null) {
         answer = new GuiTextField(fontRendererObj, 0, 0, 236, 18);
         answer.setMaxStringLength(64);
         answer.setText(text);
      }
      buttons();
   }

   private void finish(boolean yes) {
      Work work = accepted;
      if (yes && answer != null && answer.getText().trim().isEmpty()) return;
      question = null;
      if (yes) attempt(work);
      answer = null;
      accepted = null;
      buttons();
   }

   private void select(Row row) {
      selected = row;
      difference.clear();
      status = "";
      buttons();
   }

   private void go(StudioProjects.Project to) {
      String keep = project == null ? null : project.id;
      project = to;
      scroll = 0;
      status = "";
      fill(keep);
      buttons();
   }

   private void editor() {
      mc.displayGuiScreen(new GuiAnsStudio(null, GuiAnsStudio.TAB_3D));
   }

   private void openTab(boolean link) throws IOException {
      Scenes scenes = Scenes.get();
      StudioDocument doc = store.read(selected.project.id, selected.version);
      Scenes.Scene scene = scenes.open(doc);
      if (link) {
         scene.project = selected.project.id;
         scene.versioned();
      }
      editor();
   }

   /** The tab this project is edited in; otherwise the one on top. */
   private Scenes.Scene source() {
      Scenes scenes = Scenes.get();
      int at = project == null ? -1 : scenes.find(project.id);
      return at >= 0 && scenes.tabs().get(at).document() != null ? scenes.tabs().get(at) : scenes.activeScene();
   }

   private void save(StudioProjects.Project into, Scenes.Scene scene, String name) throws IOException {
      store.saveVersion(into, name, scene.document().createSnapshot());
      if (project == null || Scenes.get().find(into.id) < 0) scene.project = into.id;
      if (scene.project.equals(into.id)) scene.versioned();
      status = "Збережено";
   }

   private void compare(StudioDocument before, StudioDocument after) {
      SchematicDiff.DiffResult d = SchematicDiff.compare(before, after);
      difference.show(d.document);
      status = "Додано " + d.added + "  ·  прибрано " + d.removed + "  ·  замінено " + d.changed;
   }

   protected void actionPerformed(GuiButton b) {
      if (b.id == 20 || b.id == 21) {
         finish(b.id == 21);
         return;
      }
      if (b.id == 9) {
         if (project == null) mc.displayGuiScreen(parent);
         else go(null);
         return;
      }
      if (b.id == 1) {
         Scenes.Scene scene = source();
         if (project == null) {
            ask("Новий проєкт", scene.title(), () -> {
               StudioProjects.Project made = store.create(answer.getText().trim(), "", "", "", 0);
               try {
                  save(made, scene, "Перша версія");
               } catch (IOException | RuntimeException e) {
                  store.delete(made.id);
                  throw e;
               }
               query = "";
               fill(made.id);
            });
         } else {
            ask("Версія схеми «" + scene.title() + "»", "Версія " + (rows.size() + 1), () -> {
               save(project, scene, answer.getText().trim());
               fill(null);
            });
         }
         return;
      }
      if (selected == null) return;
      Row row = selected;
      StudioProjects.Project p = row.project;
      if (project == null) {
         if (b.id == 2) open();
         else if (b.id == 3) go(p);
         else if (b.id == 4) ask("Нова назва", p.name, () -> {
            p.name = answer.getText().trim();
            store.saveMeta(p);
            fill(p.id);
         });
         else if (b.id == 5) attempt(() -> {
            fill(store.duplicate(p).id);
            status = "Копію створено";
            buttons();
         });
         else ask("Видалити «" + p.name + "» і всі версії?", null, () -> {
            store.delete(p.id);
            fill(null);
         });
      } else if (b.id == 2) {
         attempt(this::restore);
      } else if (b.id == 3) {
         attempt(() -> openTab(false));
      } else if (b.id == 4) {
         attempt(() -> compare(store.read(p.id, row.version), source().document()));
      } else if (b.id == 5) {
         attempt(() -> compare(store.read(p.id, rows.get(rows.indexOf(row) + 1).version), store.read(p.id, row.version)));
      } else {
         ask("Видалити цю версію?", null, () -> {
            store.deleteVersion(p.id, row.version);
            previews.remove(row.version);
            fill(null);
         });
      }
   }

   private void open() {
      int at = Scenes.get().find(selected.project.id);
      if (at >= 0) {
         Scenes.get().select(at);
         editor();
      } else if (selected.info != null) {
         attempt(() -> openTab(true));
      }
   }

   /** Puts the version in the project's tab. What was there becomes a version too, and undo brings it back. */
   private void restore() throws IOException {
      int at = Scenes.get().find(project.id);
      if (at < 0) {
         openTab(true);
         return;
      }
      StudioDocument doc = store.read(project.id, selected.version);
      Scenes.get().select(at);
      Scenes.Scene scene = Scenes.get().activeScene();
      if (scene.project.equals(project.id)) {
         store.autoVersion(project.id, scene.document().createSnapshot());
         scene.document().acceptGenerated(doc);
         scene.versioned();
         editor();
      } else {
         openTab(true);
      }
   }

   private void scroll(int by) {
      scroll = Math.max(0, Math.min(Math.max(0, rows.size() - listH / ROW), scroll + by));
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0 && question == null) scroll(wheel > 0 ? -1 : 1);
   }

   protected void mouseClicked(int mx, int my, int button) {
      if (question != null) {
         if (answer != null) answer.mouseClicked(mx, my, button);
         super.mouseClicked(mx, my, button);
         return;
      }
      int at = scroll + (my - TOP) / ROW;
      if (button == 0 && mx >= 8 && mx < 8 + listW && my >= TOP && my < TOP + listH / ROW * ROW && at < rows.size()) {
         Row row = rows.get(at);
         boolean twice = row == selected && System.currentTimeMillis() - clicked < 350;
         clicked = System.currentTimeMillis();
         select(row);
         if (twice && project == null) open();
         return;
      }
      if (search != null) search.mouseClicked(mx, my, button);
      super.mouseClicked(mx, my, button);
   }

   protected void keyTyped(char c, int key) {
      if (question != null) {
         if (key == 1) finish(false);
         else if (key == 28 && answer != null) finish(true);
         else if (answer != null) answer.textboxKeyTyped(c, key);
         return;
      }
      int at = rows.indexOf(selected);
      if (key == 1) {
         if (project == null) mc.displayGuiScreen(parent);
         else go(null);
      } else if ((key == 200 || key == 208) && !rows.isEmpty()) {
         at = Math.max(0, Math.min(rows.size() - 1, at + (key == 200 ? -1 : 1)));
         select(rows.get(at));
         if (at < scroll) scroll = at;
         scroll(Math.max(0, at - scroll - listH / ROW + 1));
      } else if (key == 28 && project == null && selected != null) {
         open();
      } else if (search != null && search.textboxKeyTyped(c, key) && !search.getText().equals(query)) {
         query = search.getText();
         scroll = 0;
         fill(null);
         buttons();
      }
   }

   private CatalogPreview preview(Row row, boolean big) {
      if (row.info == null || !big && row.info.solid > THUMB_BLOCKS) return null;
      if (row.preview == null) row.preview = previews.get(row.version);
      // One scheme a frame, so that a long list opens at once.
      if (row.preview == null && !loaded) {
         loaded = true;
         row.preview = new CatalogPreview();
         try {
            row.preview.show(store.read(row.project.id, row.version));
         } catch (IOException | RuntimeException missing) {
            row.preview.show(null);
         }
         previews.put(row.version, row.preview);
      }
      return row.preview;
   }

   private static String date(String version) {
      return new SimpleDateFormat("dd.MM.yyyy  HH:mm").format(new Date(Long.parseLong(version.substring(0, 13))));
   }

   public void drawScreen(int mx, int my, float partial) {
      loaded = false;
      FontRenderer font = AnsFont.get();
      DarkPurpleStyle.backdrop(width, height);
      font.drawString(font.trimStringToWidth(project == null ? "Мої проєкти" : project.name, width - 90), 10, 10, UiTheme.TEXT_PRIMARY);
      if (search != null) {
         DarkPurpleStyle.field(search);
         if (query.isEmpty() && question == null) font.drawString("Пошук", 18, 29, UiTheme.TEXT_DIM);
      } else {
         font.drawString(font.trimStringToWidth("Версії. Нові з'являються й самі", listW), 10, 30, UiTheme.TEXT_DIM);
      }
      int shown = listH / ROW;
      if (rows.isEmpty()) {
         font.drawSplitString(project != null ? "Версій ще немає" : query.isEmpty() ? "Проєктів ще немає. Натисни «Зберегти поточну схему»" : "Нічого не знайдено", 16, TOP + 12, listW - 16, UiTheme.TEXT_MUTED);
      }
      for (int i = 0; i < shown && scroll + i < rows.size(); i++) {
         Row row = rows.get(scroll + i);
         int y = TOP + i * ROW;
         boolean over = question == null && mx >= 8 && mx < 8 + listW && my >= y && my < y + ROW;
         UiTheme.drawPanel(8, y, listW - 5, ROW - 3, row == selected ? DarkPurpleStyle.SELECTED : over ? DarkPurpleStyle.ROW : UiTheme.BG_CARD, row == selected ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
         CatalogPreview small = question == null ? preview(row, false) : null;
         if (small != null) small.draw(11, y + 3, 46, ROW - 9);
         int x = 63, room = listW - 64;
         boolean open = project == null && Scenes.get().find(row.project.id) >= 0;
         String name = project == null ? row.project.name : row.info == null ? "Версія" : row.info.name;
         font.drawString(font.trimStringToWidth(name, room), x, y + 4, UiTheme.TEXT_PRIMARY);
         font.drawString(font.trimStringToWidth(row.version == null ? "порожній" : date(row.version) + (project != null && row.info != null && row.info.automatic ? "  ·  авто" : "") + (open ? "  ·  відкритий" : ""), room), x, y + 14, open ? UiTheme.ACCENT_GREEN : UiTheme.TEXT_MUTED);
         font.drawString(font.trimStringToWidth(row.info == null ? row.version == null ? "" : "файл пошкоджений" : size(row.info), room), x, y + 24, UiTheme.TEXT_DIM);
      }
      if (rows.size() > shown) {
         int all = shown * ROW - 3, bar = Math.max(12, all * shown / rows.size());
         int at = TOP + (all - bar) * scroll / (rows.size() - shown);
         Gui.drawRect(5 + listW, TOP, 7 + listW, TOP + all, UiTheme.BG_INPUT);
         Gui.drawRect(5 + listW, at, 7 + listW, at + bar, UiTheme.BORDER_ACCENT);
      }
      big(font);
      font.drawString(font.trimStringToWidth(status, width - 20), 10, height - 37, UiTheme.ACCENT_AMBER);
      if (question != null) {
         DarkPurpleStyle.dim(width, height);
         int x = (width - 260) / 2, y = (height - 90) / 2;
         UiTheme.drawPanel(x, y, 260, 90, UiTheme.BG_PANEL, UiTheme.BORDER_ACCENT);
         font.drawSplitString(question, x + 12, y + 10, 236, UiTheme.TEXT_PRIMARY);
         if (answer != null) DarkPurpleStyle.field(answer);
      }
      super.drawScreen(mx, my, partial);
   }

   private static String size(StudioProjects.Version v) {
      return v.w + "×" + v.h + "×" + v.l + "  ·  " + v.solid + " бл.";
   }

   private void big(FontRenderer font) {
      int x = listW + 16, w = width - x - 8, h = listH - 3;
      UiTheme.drawPanel(x, TOP, w, h, UiTheme.BG_INPUT, UiTheme.BORDER_SUBTLE);
      if (selected == null || question != null) return;
      boolean compared = difference.document() != null;
      CatalogPreview view = compared ? difference : preview(selected, true);
      if (view != null && view.document() != null) {
         view.draw(x + 2, TOP + 2, w - 4, h - (compared ? 28 : 4));
         if (compared) {
            font.drawString("Зелене: додано", x + 6, TOP + h - 23, 0xFF7ED957);
            font.drawString("Червоне: прибрано", x + 6, TOP + h - 12, 0xFFE05A5A);
            font.drawString("Жовте: замінено", x + w - 8 - font.getStringWidth("Жовте: замінено"), TOP + h - 23, 0xFFE8C840);
         }
      } else if (view != null) {
         font.drawSplitString("Схема не відкривається: бракує мода або файл пошкоджений", x + 8, TOP + 8, w - 16, UiTheme.ACCENT_RED);
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
