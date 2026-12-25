package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.SchematicImport;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Mouse;

public final class GuiPresetCatalog extends GuiScreen {
   private static GuiPresetCatalog opened;
   private final GuiAnsStudio parent;
   private List<OfflinePresetLibrary.PresetInfo> items = Collections.emptyList();
   private List<StudioLayout.Control> tabs = Collections.emptyList();
   private final String[] categories = AuthorPresets.categories();
   private GuiTextField search;
   private String query = "";
   private String notice = "";
   private int category;
   private int page;
   private int sort;
   private boolean dropdown;
   private boolean armed;
   private OfflinePresetLibrary.PresetInfo picked;
   private String hoveredId;
   private final CatalogPreview preview = new CatalogPreview();
   private StudioDocument imported;
   private String importedName = "";
   static final int M = 9;
   static final int GAP = 5;
   static final int TOP = 97;
   static final int FOOT = 48;
   static final int TILE = 34;

   public GuiPresetCatalog(GuiAnsStudio guiAnsStudio) {
      this.parent = guiAnsStudio;
   }

   private static GuiPresetCatalog of(GuiAnsStudio guiAnsStudio) {
      return opened != null && opened.parent == guiAnsStudio ? opened : null;
   }

   public static boolean intercept(GuiAnsStudio guiAnsStudio, GuiButton guiButton) {
      int id2 = guiButton.id;
      if ((id2 == 3 || id2 == 6) && guiButton.enabled) {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2 != null && minecraft2.currentScreen == guiAnsStudio && guiAnsStudio.ansBeforeCatalog()) {
            if (id2 == 6) {
               if (GuiGtnhCatalog.of(guiAnsStudio) == null) {
                  close(guiAnsStudio);
                  GuiGtnhCatalog.init(guiAnsStudio, minecraft2, true);
               }
            } else if (of(guiAnsStudio) == null) {
               close(guiAnsStudio);
               new GuiPresetCatalog(guiAnsStudio).attach(minecraft2);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void attach(Minecraft minecraft2) {
      opened = this;
      this.setWorldAndResolution(minecraft2, this.parent.width, this.parent.height);
   }

   static void openFromGtnh(GuiAnsStudio guiAnsStudio, Minecraft minecraft2) {
      new GuiPresetCatalog(guiAnsStudio).attach(minecraft2);
   }

   static int normalizeTab(GuiAnsStudio guiAnsStudio, int index) {
      if (index != 2 && index != 5) {
         return index;
      } else {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2 != null && minecraft2.currentScreen == guiAnsStudio) {
            if (index == 2 && of(guiAnsStudio) == null) {
               close(guiAnsStudio);
               opened = new GuiPresetCatalog(guiAnsStudio);
            }

            if (index == 5 && GuiGtnhCatalog.of(guiAnsStudio) == null) {
               close(guiAnsStudio);
               GuiGtnhCatalog.init(guiAnsStudio, minecraft2, false);
            }
         }

         return 0;
      }
   }

   static void close(GuiAnsStudio guiAnsStudio) {
      if (of(guiAnsStudio) != null) {
         opened = null;
      }

      GuiGtnhCatalog.close(guiAnsStudio);
   }

   static void resize(GuiAnsStudio guiAnsStudio) {
      GuiPresetCatalog of2 = of(guiAnsStudio);
      if (of2 != null) {
         of2.attach(Minecraft.getMinecraft());
      }

      GuiGtnhCatalog of3 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of3 != null) {
         of3.resize(Minecraft.getMinecraft());
      }
   }

   static boolean draw(GuiAnsStudio guiAnsStudio, int index, int index2, float scale) {
      GuiGtnhCatalog of2 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of2 != null) {
         of2.drawScreen(index, index2, scale);
         return true;
      } else {
         GuiPresetCatalog of3 = of(guiAnsStudio);
         if (of3 == null) {
            return false;
         } else {
            of3.drawScreen(index, index2, scale);
            return true;
         }
      }
   }

   static boolean click(GuiAnsStudio guiAnsStudio, int index, int index2, int index3) {
      GuiGtnhCatalog of2 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of2 != null) {
         of2.mouseClicked(index, index2, index3);
         return true;
      } else {
         GuiPresetCatalog of3 = of(guiAnsStudio);
         if (of3 == null) {
            return false;
         } else {
            of3.mouseClicked(index, index2, index3);
            return true;
         }
      }
   }

   static boolean key(GuiAnsStudio guiAnsStudio, char ch, int index) {
      GuiGtnhCatalog of2 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of2 != null) {
         of2.keyTyped(ch, index);
         return true;
      } else {
         GuiPresetCatalog of3 = of(guiAnsStudio);
         if (of3 == null) {
            return false;
         } else {
            of3.keyTyped(ch, index);
            return true;
         }
      }
   }

   static boolean captured(GuiAnsStudio guiAnsStudio) {
      return of(guiAnsStudio) != null || GuiGtnhCatalog.of(guiAnsStudio) != null;
   }

   static boolean wheel(GuiAnsStudio guiAnsStudio) {
      GuiGtnhCatalog of2 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of2 != null) {
         return of2.mouse();
      } else {
         GuiPresetCatalog of3 = of(guiAnsStudio);
         if (of3 == null) {
            return false;
         } else {
            int eventDWheel = Mouse.getEventDWheel();
            if (eventDWheel != 0 && !of3.dropdown) {
               of3.move(eventDWheel > 0 ? -1 : 1);
            }

            return true;
         }
      }
   }

   static void tick(GuiAnsStudio guiAnsStudio) {
      GuiPresetCatalog of2 = of(guiAnsStudio);
      if (of2 != null && of2.search != null) {
         of2.search.updateCursorCounter();
      }

      GuiGtnhCatalog of3 = GuiGtnhCatalog.of(guiAnsStudio);
      if (of3 != null) {
         of3.tick();
      }
   }

   private int w() {
      return this.width;
   }

   private int h() {
      return this.height;
   }

   static int columns(int index) {
      return Math.max(2, Math.min(8, (index - 18 + 5) / 122));
   }

   static int rows(int index) {
      return Math.max(0, (index - 48 - 97 + 5) / 39);
   }

   static int previewWidth(int index) {
      int index2 = index - 18 - 5 - 3;
      return Math.min(Math.max(68, index2 / 2), Math.max(105, index * 39 / 100));
   }

   private int previewX() {
      return this.w() - 9 - previewWidth(this.w());
   }

   private int gridWidth() {
      return this.previewX() - 9 - 5 - 3;
   }

   private int cols() {
      return Math.min(columns(this.w()), Math.max(1, this.gridWidth() / 82));
   }

   private int perPage() {
      return Math.max(1, this.cols() * rows(this.h()));
   }

   private int pages() {
      return Math.max(1, (this.items.size() + this.perPage() - 1) / this.perPage());
   }

   private int tileWidth() {
      return (this.gridWidth() - (this.cols() - 1) * 5) / this.cols();
   }

   private int tileX(int index) {
      return 9 + index % this.cols() * (this.tileWidth() + 5);
   }

   private int tileY(int index) {
      return 97 + index / this.cols() * 39;
   }

   private int modeW() {
      return Math.min(58, Math.max(40, (this.w() - 18) / 8));
   }

   private int presetsBtnX() {
      return this.w() - 9 - this.modeW() * 2 - 5;
   }

   private int factoriesBtnX() {
      return this.w() - 9 - this.modeW();
   }

   private int filterW() {
      return Math.min(180, Math.max(66, (this.w() - 28 - this.modeW() * 2 - 10) * 52 / 100));
   }

   private int sortX() {
      return 9 + this.filterW() + 5;
   }

   private int sortW() {
      return Math.max(54, this.presetsBtnX() - 5 - this.sortX());
   }

   private int menuCols() {
      return Math.min(3, Math.max(1, (this.w() - 18) / 117));
   }

   private int menuW() {
      return Math.min(172, (this.w() - 18 - (this.menuCols() - 1) * 5) / this.menuCols());
   }

   private int menuX(int index) {
      return 9 + index % this.menuCols() * (this.menuW() + 5);
   }

   private int menuStep() {
      int index = (this.categories.length + this.menuCols() - 1) / this.menuCols();
      return Math.max(10, Math.min(20, (this.h() - 94) / index));
   }

   private int menuY(int index) {
      return 93 + index / this.menuCols() * this.menuStep();
   }

   private void clearPick() {
      this.preview.clear();
      this.picked = null;
      this.hoveredId = null;
      this.imported = null;
      this.importedName = "";
      this.armed = false;
      this.notice = "";
   }

   private void move(int index) {
      this.page = Math.max(0, Math.min(this.pages() - 1, this.page + index));
      this.armed = false;
   }

   private void refresh() {
      String text2 = this.categories[this.category];
      this.items = AuthorPresets.authorOnly(text2) ? new ArrayList<>() : new ArrayList<>(LocalPresets.filterCached(text2, this.query));
      this.items.addAll(AuthorPresets.filter(text2, this.query));
      if (this.sort != 0) {
         this.items.sort((value, value2) -> {
            int compareToIgnoreCase2 = value.name.compareToIgnoreCase(value2.name);
            return compareToIgnoreCase2 == 0 ? value.id.compareTo(value2.id) : (this.sort == 1 ? compareToIgnoreCase2 : -compareToIgnoreCase2);
         });
      }

      this.move(0);
      if (this.picked == null && this.imported == null && !this.items.isEmpty()) {
         int firstIdx = Math.min(this.items.size() - 1, this.page * this.perPage());
         this.picked = this.items.get(firstIdx);
         this.hoveredId = null;
         this.preview.load(this.picked);
      }
   }

   public void initGui() {
      this.tabs = StudioLayout.header(this.w());
      this.buttonList.clear();

      for (StudioLayout.Control control : this.tabs) {
         this.buttonList.add(new UiTheme.FlatButton(control, control.id == 3));
      }

      this.search = new GuiTextField(this.fontRendererObj, 9, 49, Math.max(45, this.w() - 165), 17);
      this.search.setMaxStringLength(64);
      this.search.setText(this.query);
      LocalPresets.scan();
      this.refresh();
   }

   void returnInline(Minecraft minecraft2) {
      minecraft2.displayGuiScreen(this.parent);
      this.attach(minecraft2);
   }

   void showImported(SchematicImport.Result result, String text2) {
      if (result != null && result.document != null) {
         this.clearPick();
         this.imported = result.document;
         this.preview.show(this.imported);
         this.importedName = text2;
         this.notice = result.summary();
      }
   }

   private void apply() {
      if (this.picked != null || this.imported != null) {
         if (!this.armed) {
            this.armed = true;
            this.notice = "Підтвердь заміну поточної схеми. Попередню можна повернути через Undo.";
         } else {
            try {
               StudioDocument document2 = this.preview.document();
               if (document2 == null) {
                  this.armed = false;
                  this.notice = "Не вдалося прочитати схему.";
                  return;
               }

               this.parent.ansApplyCatalogPreset(document2);
               close(this.parent);
               this.parent.initGui();
            } catch (RuntimeException runtimeException) {
               this.armed = false;
               this.notice = "Не вдалося відкрити схему.";
            }
         }
      }
   }

   private static boolean inside(int index, int index2, int index3, int index4, int index5, int index6) {
      return index >= index3 && index < index3 + index5 && index2 >= index4 && index2 < index4 + index6;
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (index3 == 0) {
         for (int index4 = 0; index4 < this.tabs.size(); index4++) {
            StudioLayout.Control get2 = this.tabs.get(index4);
            if (get2.contains(index, index2)) {
               if (get2.id == 3) {
                  this.dropdown = false;
                  return;
               }

               GuiButton get3 = (GuiButton)this.buttonList.get(index4);
               close(this.parent);
               this.parent.actionPerformed(get3);
               return;
            }
         }

         if (this.dropdown) {
            for (int index5 = 0; index5 < this.categories.length; index5++) {
               if (inside(index, index2, this.menuX(index5), this.menuY(index5), this.menuW(), this.menuStep() - 2)) {
                  this.category = index5;
                  this.page = 0;
                  this.clearPick();
                  this.refresh();
                  break;
               }
            }

            this.dropdown = false;
         } else if (inside(index, index2, this.w() - 151, 28, 142, 17)) {
            int indexOf2 = Arrays.asList(this.categories).indexOf("Відкрита ліцензія");
            if (indexOf2 >= 0) {
               this.category = this.category == indexOf2 ? 0 : indexOf2;
               this.page = 0;
               this.clearPick();
               this.refresh();
            }
         } else {
            this.search.mouseClicked(index, index2, index3);
            if (inside(index, index2, this.w() - 80, 48, 71, 19)) {
               this.mc.displayGuiScreen(new GuiPresetImport(this));
            } else if (inside(index, index2, this.w() - 151, 48, 66, 19)) {
               this.query = "";
               this.search.setText("");
               this.page = 0;
               this.clearPick();
               this.refresh();
            } else if (inside(index, index2, 9, 72, this.filterW(), 19)) {
               this.dropdown = true;
            } else if (inside(index, index2, this.sortX(), 72, this.sortW(), 19)) {
               this.sort = (this.sort + 1) % 3;
               this.page = 0;
               this.refresh();
            } else if (inside(index, index2, this.presetsBtnX(), 72, this.modeW(), 19)) {
               return;
            } else if (inside(index, index2, this.factoriesBtnX(), 72, this.modeW(), 19)) {
               close(this.parent);
               GuiGtnhCatalog.init(this.parent, this.mc, true);
               return;
            } else if (inside(index, index2, 9, this.h() - 29, 24, 19)) {
               this.move(-1);
            } else if (inside(index, index2, 38, this.h() - 29, 24, 19)) {
               this.move(1);
            } else if (inside(index, index2, this.w() - 146, this.h() - 29, 137, 19)) {
               this.apply();
            } else {
               int min2 = Math.min(this.perPage(), this.items.size() - this.page * this.perPage());
               if (rows(this.h()) > 0) {
                  for (int index6 = 0; index6 < min2; index6++) {
                     if (inside(index, index2, this.tileX(index6), this.tileY(index6), this.tileWidth(), 34)) {
                        this.clearPick();
                        this.picked = this.items.get(this.page * this.perPage() + index6);
                        this.preview.load(this.picked);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         if (this.dropdown) {
            this.dropdown = false;
         } else {
            close(this.parent);
            this.parent.initGui();
         }
      } else if (!this.dropdown) {
         if (index != 201 && index != 209) {
            if (this.search != null && this.search.textboxKeyTyped(ch, index)) {
               String text2 = this.search.getText();
               if (!text2.equals(this.query)) {
                  this.query = text2;
                  this.page = 0;
                  this.clearPick();
                  this.refresh();
               }
            }
         } else {
            this.move(index == 201 ? -1 : 1);
         }
      }
   }

   private void text(String text2, int index, int index2, int index3, int index4) {
      if (index3 > 0) {
         this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, index3), index, index2, index4);
      }
   }

   private void box(String text2, int index, int index2, int index3, int index4, int index5, int index6, boolean flag, boolean flag2) {
      if (index4 <= 22) {
         DarkPurpleStyle.label(text2, index, index2, index3, index4, DarkPurpleStyle.plate(index, index2, index3, index4, flag ? DarkPurpleStyle.CHOSEN : DarkPurpleStyle.NORMAL, flag2, inside(index5, index6, index, index2, index3, index4)));
         return;
      }

      int index7 = flag ? UiTheme.BG_CARD : UiTheme.BG_PANEL;
      if (!flag && flag2 && inside(index5, index6, index, index2, index3, index4)) {
         index7 = UiTheme.BG_CARD;
      }

      UiTheme.drawPanel(index, index2, index3, index4, index7, flag ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
      this.text(text2, index + 5, index2 + 5, index3 - 10, flag ? UiTheme.ACCENT_CYAN : (flag2 ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED));
   }

   private void drawPreview(OfflinePresetLibrary.PresetInfo shown) {
      int previewX2 = this.previewX();
      byte value = 97;
      int previewWidth2 = previewWidth(this.w());
      int max2 = Math.max(0, this.h() - 48 - value);
      if (previewWidth2 >= 30 && max2 >= 35) {
         UiTheme.drawPanel(previewX2, value, previewWidth2, max2, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
         StudioDocument document2 = this.preview.document();
         if (document2 == null) {
            this.text("3D-вигляд", previewX2 + 7, value + 6, previewWidth2 - 14, UiTheme.TEXT_PRIMARY);
            this.text(this.preview.failed() ? "Не вдалося прочитати схему." : "Вибери плитку ліворуч.", previewX2 + 7, value + 21, previewWidth2 - 14, UiTheme.TEXT_MUTED);
         } else {
            String text2 = shown != null ? shown.name : (this.imported != null ? this.importedName : document2.getName());
            this.text(text2, previewX2 + 7, value + 6, previewWidth2 - 14, UiTheme.TEXT_PRIMARY);
            this.text(document2.getWidth() + " × " + document2.getHeight() + " × " + document2.getLength(), previewX2 + 7, value + 20, previewWidth2 - 14, UiTheme.TEXT_MUTED);
            this.preview.draw(previewX2 + 3, value + 32, previewWidth2 - 6, max2 - 35);
         }
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      int index3 = this.w();
      int index4 = this.h();
      drawRect(0, 0, index3, index4, UiTheme.BG_BACKDROP);
      this.text("ANS AI STUDIO", 9, 10, 92, UiTheme.ACCENT_CYAN);
      this.text("КАТАЛОГ ПРЕСЕТІВ", 9, 33, index3 - 18, UiTheme.TEXT_PRIMARY);
      boolean flag = "Відкрита ліцензія".equals(this.categories[this.category]) || AuthorPresets.authorOnly(this.categories[this.category]);
      this.box("Схеми з інтернету", index3 - 151, 28, 142, 17, index, index2, flag, true);
      DarkPurpleStyle.field(this.search);
      if (this.query.isEmpty() && !this.search.isFocused()) {
         this.text("Назва або автор…", 13, 54, index3 - 177, UiTheme.TEXT_MUTED);
      }

      this.box("Очистити", index3 - 151, 48, 66, 19, index, index2, false, !this.query.isEmpty());
      this.box("Імпорт", index3 - 80, 48, 71, 19, index, index2, false, true);
      String text2 = this.categories[this.category];
      this.box("Категорія: " + text2 + "  ▾", 9, 72, this.filterW(), 19, index, index2, this.dropdown, true);
      this.box(
         this.sort == 0 ? "Типове сортування" : (this.sort == 1 ? "Назва: А–Я" : "Назва: Я–А"),
         this.sortX(),
         72,
         this.sortW(),
         19,
         index,
         index2,
         false,
         true
      );
      this.box("Пресети", this.presetsBtnX(), 72, this.modeW(), 19, index, index2, true, true);
      this.box("Заводи", this.factoriesBtnX(), 72, this.modeW(), 19, index, index2, false, true);
      if (this.items.isEmpty()) {
         this.text("Нічого не знайдено.", 9, 97, this.gridWidth(), UiTheme.TEXT_MUTED);
      }

      OfflinePresetLibrary.PresetInfo hoverInfo = null;
      if (rows(this.h()) > 0 && !this.dropdown) {
         for (int index5 = 0; index5 < this.perPage() && this.page * this.perPage() + index5 < this.items.size(); index5++) {
            OfflinePresetLibrary.PresetInfo get2 = this.items.get(this.page * this.perPage() + index5);
            if (inside(index, index2, this.tileX(index5), this.tileY(index5), this.tileWidth(), 34)) {
               hoverInfo = get2;
               break;
            }
         }
      }

      if (hoverInfo != null) {
         if (!hoverInfo.id.equals(this.hoveredId)) {
            this.hoveredId = hoverInfo.id;
            this.preview.load(hoverInfo);
         }
      } else if (this.hoveredId != null) {
         this.hoveredId = null;
         if (this.imported != null) {
            this.preview.show(this.imported);
         } else {
            this.preview.load(this.picked);
         }
      }

      OfflinePresetLibrary.PresetInfo activeInfo = hoverInfo != null ? hoverInfo : this.picked;
      if (rows(this.h()) > 0) {
         for (int index5 = 0; index5 < this.perPage() && this.page * this.perPage() + index5 < this.items.size(); index5++) {
            OfflinePresetLibrary.PresetInfo get2 = this.items.get(this.page * this.perPage() + index5);
            int tileX2 = this.tileX(index5);
            int tileY2 = this.tileY(index5);
            int tileWidth2 = this.tileWidth();
            boolean flag2 = activeInfo != null && activeInfo.id.equals(get2.id);
            this.box(get2.name, tileX2, tileY2, tileWidth2, 34, index, index2, flag2, true);
            String text3 = AuthorPresets.has(get2)
               ? AuthorPresets.credit(get2)
               : (LocalPresets.local(get2) ? get2.category : get2.category + "  ·  " + get2.w + " × " + get2.h + " × " + get2.l);
            this.text(text3, tileX2 + 5, tileY2 + 20, tileWidth2 - 10, UiTheme.TEXT_MUTED);
         }
      }

      this.drawPreview(activeInfo);
      this.text(
         !this.notice.isEmpty() && hoverInfo == null
            ? this.notice
            : (
               hoverInfo != null
                  ? (AuthorPresets.has(hoverInfo) ? AuthorPresets.credit(hoverInfo) : "Перегляд: " + hoverInfo.name)
                  : (
                     this.imported != null
                        ? "Імпорт: " + this.importedName
                        : (
                           this.picked != null
                              ? (AuthorPresets.has(this.picked) ? AuthorPresets.credit(this.picked) : "Вибрано: " + this.picked.name)
                              : "Вибери плитку, щоб відкрити схему в редакторі."
                        )
                  )
            ),
         9,
         index4 - 43,
         index3 - 18,
         UiTheme.TEXT_DIM
      );
      this.box("‹", 9, index4 - 29, 24, 19, index, index2, false, this.page > 0);
      this.box("›", 38, index4 - 29, 24, 19, index, index2, false, this.page + 1 < this.pages());
      this.text(this.page + 1 + " / " + this.pages() + " · " + this.items.size() + " схем", 68, index4 - 24, index3 - 224, UiTheme.TEXT_MUTED);
      this.box(
         this.armed ? "Підтвердити заміну" : "У редактор", index3 - 146, index4 - 29, 137, 19, index, index2, this.armed, this.picked != null || this.imported != null
      );
      if (this.dropdown) {
         for (int index6 = 0; index6 < this.categories.length; index6++) {
            this.box(this.categories[index6], this.menuX(index6), this.menuY(index6), this.menuW(), this.menuStep() - 2, index, index2, index6 == this.category, true);
         }
      }

      super.drawScreen(index, index2, scale);
   }
}
