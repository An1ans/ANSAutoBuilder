package com.ans.aistudio.gui;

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

   public GuiPresetCatalog(GuiAnsStudio var1) {
      this.parent = var1;
   }

   private static GuiPresetCatalog of(GuiAnsStudio var0) {
      return opened != null && opened.parent == var0 ? opened : null;
   }

   public static boolean intercept(GuiAnsStudio var0, GuiButton var1) {
      int var2 = var1.field_146127_k;
      if ((var2 == 3 || var2 == 6) && var1.field_146124_l) {
         Minecraft var3 = Minecraft.func_71410_x();
         if (var3 != null && var3.field_71462_r == var0 && var0.ansBeforeCatalog()) {
            if (var2 == 6) {
               if (GuiGtnhCatalog.of(var0) == null) {
                  close(var0);
                  GuiGtnhCatalog.init(var0, var3, true);
               }
            } else if (of(var0) == null) {
               close(var0);
               new GuiPresetCatalog(var0).attach(var3);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void attach(Minecraft var1) {
      opened = this;
      this.func_146280_a(var1, this.parent.field_146294_l, this.parent.field_146295_m);
   }

   static void openFromGtnh(GuiAnsStudio var0, Minecraft var1) {
      new GuiPresetCatalog(var0).attach(var1);
   }

   static int normalizeTab(GuiAnsStudio var0, int var1) {
      if (var1 != 2 && var1 != 5) {
         return var1;
      } else {
         Minecraft var2 = Minecraft.func_71410_x();
         if (var2 != null && var2.field_71462_r == var0) {
            if (var1 == 2 && of(var0) == null) {
               close(var0);
               opened = new GuiPresetCatalog(var0);
            }

            if (var1 == 5 && GuiGtnhCatalog.of(var0) == null) {
               close(var0);
               GuiGtnhCatalog.init(var0, var2, false);
            }
         }

         return 0;
      }
   }

   static void close(GuiAnsStudio var0) {
      if (of(var0) != null) {
         opened = null;
      }

      GuiGtnhCatalog.close(var0);
   }

   static void resize(GuiAnsStudio var0) {
      GuiPresetCatalog var1 = of(var0);
      if (var1 != null) {
         var1.attach(Minecraft.func_71410_x());
      }

      GuiGtnhCatalog var2 = GuiGtnhCatalog.of(var0);
      if (var2 != null) {
         var2.resize(Minecraft.func_71410_x());
      }
   }

   static boolean draw(GuiAnsStudio var0, int var1, int var2, float var3) {
      GuiGtnhCatalog var4 = GuiGtnhCatalog.of(var0);
      if (var4 != null) {
         var4.func_73863_a(var1, var2, var3);
         return true;
      } else {
         GuiPresetCatalog var5 = of(var0);
         if (var5 == null) {
            return false;
         } else {
            var5.func_73863_a(var1, var2, var3);
            return true;
         }
      }
   }

   static boolean click(GuiAnsStudio var0, int var1, int var2, int var3) {
      GuiGtnhCatalog var4 = GuiGtnhCatalog.of(var0);
      if (var4 != null) {
         var4.func_73864_a(var1, var2, var3);
         return true;
      } else {
         GuiPresetCatalog var5 = of(var0);
         if (var5 == null) {
            return false;
         } else {
            var5.func_73864_a(var1, var2, var3);
            return true;
         }
      }
   }

   static boolean key(GuiAnsStudio var0, char var1, int var2) {
      GuiGtnhCatalog var3 = GuiGtnhCatalog.of(var0);
      if (var3 != null) {
         var3.func_73869_a(var1, var2);
         return true;
      } else {
         GuiPresetCatalog var4 = of(var0);
         if (var4 == null) {
            return false;
         } else {
            var4.func_73869_a(var1, var2);
            return true;
         }
      }
   }

   static boolean captured(GuiAnsStudio var0) {
      return of(var0) != null || GuiGtnhCatalog.of(var0) != null;
   }

   static boolean wheel(GuiAnsStudio var0) {
      GuiGtnhCatalog var1 = GuiGtnhCatalog.of(var0);
      if (var1 != null) {
         return var1.mouse();
      } else {
         GuiPresetCatalog var2 = of(var0);
         if (var2 == null) {
            return false;
         } else {
            int var3 = Mouse.getEventDWheel();
            if (var3 != 0 && !var2.dropdown) {
               var2.move(var3 > 0 ? -1 : 1);
            }

            return true;
         }
      }
   }

   static void tick(GuiAnsStudio var0) {
      GuiPresetCatalog var1 = of(var0);
      if (var1 != null && var1.search != null) {
         var1.search.func_146178_a();
      }

      GuiGtnhCatalog var2 = GuiGtnhCatalog.of(var0);
      if (var2 != null) {
         var2.tick();
      }
   }

   private int w() {
      return this.field_146294_l;
   }

   private int h() {
      return this.field_146295_m;
   }

   static int columns(int var0) {
      return Math.max(2, Math.min(8, (var0 - 18 + 5) / 122));
   }

   static int rows(int var0) {
      return Math.max(0, (var0 - 48 - 97 + 5) / 39);
   }

   static int previewWidth(int var0) {
      int var1 = var0 - 18 - 5 - 3;
      return Math.min(Math.max(68, var1 / 2), Math.max(105, var0 * 39 / 100));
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

   private int tileX(int var1) {
      return 9 + var1 % this.cols() * (this.tileWidth() + 5);
   }

   private int tileY(int var1) {
      return 97 + var1 / this.cols() * 39;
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

   private int menuX(int var1) {
      return 9 + var1 % this.menuCols() * (this.menuW() + 5);
   }

   private int menuStep() {
      int var1 = (this.categories.length + this.menuCols() - 1) / this.menuCols();
      return Math.max(10, Math.min(20, (this.h() - 94) / var1));
   }

   private int menuY(int var1) {
      return 93 + var1 / this.menuCols() * this.menuStep();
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

   private void move(int var1) {
      this.page = Math.max(0, Math.min(this.pages() - 1, this.page + var1));
      this.armed = false;
   }

   private void refresh() {
      String var1 = this.categories[this.category];
      this.items = AuthorPresets.authorOnly(var1) ? new ArrayList<>() : new ArrayList<>(LocalPresets.filterCached(var1, this.query));
      this.items.addAll(AuthorPresets.filter(var1, this.query));
      if (this.sort != 0) {
         this.items.sort((var1x, var2) -> {
            int var3 = var1x.name.compareToIgnoreCase(var2.name);
            return var3 == 0 ? var1x.id.compareTo(var2.id) : (this.sort == 1 ? var3 : -var3);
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

   public void func_73866_w_() {
      this.tabs = StudioLayout.header(this.w());
      this.field_146292_n.clear();

      for (StudioLayout.Control var2 : this.tabs) {
         this.field_146292_n.add(new UiTheme.FlatButton(var2, var2.id == 3));
      }

      this.search = new GuiTextField(this.field_146289_q, 9, 49, Math.max(45, this.w() - 165), 17);
      this.search.func_146203_f(64);
      this.search.func_146180_a(this.query);
      LocalPresets.scan();
      this.refresh();
   }

   void returnInline(Minecraft var1) {
      var1.func_147108_a(this.parent);
      this.attach(var1);
   }

   void showImported(SchematicImport.Result var1, String var2) {
      if (var1 != null && var1.document != null) {
         this.clearPick();
         this.imported = var1.document;
         this.preview.show(this.imported);
         this.importedName = var2;
         this.notice = var1.summary();
      }
   }

   private void apply() {
      if (this.picked != null || this.imported != null) {
         if (!this.armed) {
            this.armed = true;
            this.notice = "Підтвердь заміну поточної схеми. Попередню можна повернути через Undo.";
         } else {
            try {
               StudioDocument var1 = this.preview.document();
               if (var1 == null) {
                  this.armed = false;
                  this.notice = "Не вдалося прочитати схему.";
                  return;
               }

               this.parent.ansApplyCatalogPreset(var1);
               close(this.parent);
               this.parent.func_73866_w_();
            } catch (RuntimeException var2) {
               this.armed = false;
               this.notice = "Не вдалося відкрити схему.";
            }
         }
      }
   }

   private static boolean inside(int var0, int var1, int var2, int var3, int var4, int var5) {
      return var0 >= var2 && var0 < var2 + var4 && var1 >= var3 && var1 < var3 + var5;
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (var3 == 0) {
         for (int var4 = 0; var4 < this.tabs.size(); var4++) {
            StudioLayout.Control var5 = this.tabs.get(var4);
            if (var5.contains(var1, var2)) {
               if (var5.id == 3) {
                  this.dropdown = false;
                  return;
               }

               GuiButton var6 = (GuiButton)this.field_146292_n.get(var4);
               close(this.parent);
               this.parent.func_146284_a(var6);
               return;
            }
         }

         if (this.dropdown) {
            for (int var9 = 0; var9 < this.categories.length; var9++) {
               if (inside(var1, var2, this.menuX(var9), this.menuY(var9), this.menuW(), this.menuStep() - 2)) {
                  this.category = var9;
                  this.page = 0;
                  this.clearPick();
                  this.refresh();
                  break;
               }
            }

            this.dropdown = false;
         } else if (inside(var1, var2, this.w() - 151, 28, 142, 17)) {
            int var8 = Arrays.asList(this.categories).indexOf("Відкрита ліцензія");
            if (var8 >= 0) {
               this.category = this.category == var8 ? 0 : var8;
               this.page = 0;
               this.clearPick();
               this.refresh();
            }
         } else {
            this.search.func_146192_a(var1, var2, var3);
            if (inside(var1, var2, this.w() - 80, 48, 71, 19)) {
               this.field_146297_k.func_147108_a(new GuiPresetImport(this));
            } else if (inside(var1, var2, this.w() - 151, 48, 66, 19)) {
               this.query = "";
               this.search.func_146180_a("");
               this.page = 0;
               this.clearPick();
               this.refresh();
            } else if (inside(var1, var2, 9, 72, this.filterW(), 19)) {
               this.dropdown = true;
            } else if (inside(var1, var2, this.sortX(), 72, this.sortW(), 19)) {
               this.sort = (this.sort + 1) % 3;
               this.page = 0;
               this.refresh();
            } else if (inside(var1, var2, this.presetsBtnX(), 72, this.modeW(), 19)) {
               return;
            } else if (inside(var1, var2, this.factoriesBtnX(), 72, this.modeW(), 19)) {
               close(this.parent);
               GuiGtnhCatalog.init(this.parent, this.field_146297_k, true);
               return;
            } else if (inside(var1, var2, 9, this.h() - 29, 24, 19)) {
               this.move(-1);
            } else if (inside(var1, var2, 38, this.h() - 29, 24, 19)) {
               this.move(1);
            } else if (inside(var1, var2, this.w() - 146, this.h() - 29, 137, 19)) {
               this.apply();
            } else {
               int var7 = Math.min(this.perPage(), this.items.size() - this.page * this.perPage());
               if (rows(this.h()) > 0) {
                  for (int var10 = 0; var10 < var7; var10++) {
                     if (inside(var1, var2, this.tileX(var10), this.tileY(var10), this.tileWidth(), 34)) {
                        this.clearPick();
                        this.picked = this.items.get(this.page * this.perPage() + var10);
                        this.preview.load(this.picked);
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         if (this.dropdown) {
            this.dropdown = false;
         } else {
            close(this.parent);
            this.parent.func_73866_w_();
         }
      } else if (!this.dropdown) {
         if (var2 != 201 && var2 != 209) {
            if (this.search != null && this.search.func_146201_a(var1, var2)) {
               String var3 = this.search.func_146179_b();
               if (!var3.equals(this.query)) {
                  this.query = var3;
                  this.page = 0;
                  this.clearPick();
                  this.refresh();
               }
            }
         } else {
            this.move(var2 == 201 ? -1 : 1);
         }
      }
   }

   private void text(String var1, int var2, int var3, int var4, int var5) {
      if (var4 > 0) {
         this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, var4), var2, var3, var5);
      }
   }

   private void box(String var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, boolean var9) {
      int var10 = var8 ? UiTheme.BG_CARD : UiTheme.BG_PANEL;
      if (!var8 && var9 && inside(var6, var7, var2, var3, var4, var5)) {
         var10 = UiTheme.BG_CARD;
      }

      UiTheme.drawPanel(var2, var3, var4, var5, var10, var8 ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
      this.text(var1, var2 + 5, var3 + 5, var4 - 10, var8 ? UiTheme.ACCENT_CYAN : (var9 ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED));
   }

   private void drawPreview(OfflinePresetLibrary.PresetInfo shown) {
      int var1 = this.previewX();
      byte var2 = 97;
      int var3 = previewWidth(this.w());
      int var4 = Math.max(0, this.h() - 48 - var2);
      if (var3 >= 30 && var4 >= 35) {
         UiTheme.drawPanel(var1, var2, var3, var4, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
         StudioDocument var5 = this.preview.document();
         if (var5 == null) {
            this.text("3D-вигляд", var1 + 7, var2 + 6, var3 - 14, UiTheme.TEXT_PRIMARY);
            this.text(this.preview.failed() ? "Не вдалося прочитати схему." : "Вибери плитку ліворуч.", var1 + 7, var2 + 21, var3 - 14, UiTheme.TEXT_MUTED);
         } else {
            String var6 = shown != null ? shown.name : (this.imported != null ? this.importedName : var5.getName());
            this.text(var6, var1 + 7, var2 + 6, var3 - 14, UiTheme.TEXT_PRIMARY);
            this.text(var5.getWidth() + " × " + var5.getHeight() + " × " + var5.getLength(), var1 + 7, var2 + 20, var3 - 14, UiTheme.TEXT_MUTED);
            this.preview.draw(var1 + 3, var2 + 32, var3 - 6, var4 - 35);
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      int var4 = this.w();
      int var5 = this.h();
      func_73734_a(0, 0, var4, var5, UiTheme.BG_BACKDROP);
      this.text("ANS AI STUDIO", 9, 10, 92, UiTheme.ACCENT_CYAN);
      this.text("КАТАЛОГ ПРЕСЕТІВ", 9, 33, var4 - 18, UiTheme.TEXT_PRIMARY);
      boolean var6 = "Відкрита ліцензія".equals(this.categories[this.category]) || AuthorPresets.authorOnly(this.categories[this.category]);
      this.box("Схеми з інтернету", var4 - 151, 28, 142, 17, var1, var2, var6, true);
      this.search.func_146194_f();
      if (this.query.isEmpty() && !this.search.func_146206_l()) {
         this.text("Назва або автор…", 13, 54, var4 - 177, UiTheme.TEXT_MUTED);
      }

      this.box("Очистити", var4 - 151, 48, 66, 19, var1, var2, false, !this.query.isEmpty());
      this.box("Імпорт", var4 - 80, 48, 71, 19, var1, var2, false, true);
      String var7 = this.categories[this.category];
      this.box("Категорія: " + var7 + "  ▾", 9, 72, this.filterW(), 19, var1, var2, this.dropdown, true);
      this.box(
         this.sort == 0 ? "Типове сортування" : (this.sort == 1 ? "Назва: А–Я" : "Назва: Я–А"),
         this.sortX(),
         72,
         this.sortW(),
         19,
         var1,
         var2,
         false,
         true
      );
      this.box("Пресети", this.presetsBtnX(), 72, this.modeW(), 19, var1, var2, true, true);
      this.box("Заводи", this.factoriesBtnX(), 72, this.modeW(), 19, var1, var2, false, true);
      if (this.items.isEmpty()) {
         this.text("Нічого не знайдено.", 9, 97, this.gridWidth(), UiTheme.TEXT_MUTED);
      }

      OfflinePresetLibrary.PresetInfo hoverInfo = null;
      if (rows(this.h()) > 0 && !this.dropdown) {
         for (int var8 = 0; var8 < this.perPage() && this.page * this.perPage() + var8 < this.items.size(); var8++) {
            OfflinePresetLibrary.PresetInfo var9 = this.items.get(this.page * this.perPage() + var8);
            if (inside(var1, var2, this.tileX(var8), this.tileY(var8), this.tileWidth(), 34)) {
               hoverInfo = var9;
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
         for (int var8 = 0; var8 < this.perPage() && this.page * this.perPage() + var8 < this.items.size(); var8++) {
            OfflinePresetLibrary.PresetInfo var9 = this.items.get(this.page * this.perPage() + var8);
            int var10 = this.tileX(var8);
            int var11 = this.tileY(var8);
            int var12 = this.tileWidth();
            boolean var13 = activeInfo != null && activeInfo.id.equals(var9.id);
            this.box(var9.name, var10, var11, var12, 34, var1, var2, var13, true);
            String var14 = AuthorPresets.has(var9)
               ? AuthorPresets.credit(var9)
               : (LocalPresets.local(var9) ? var9.category : var9.category + "  ·  " + var9.w + " × " + var9.h + " × " + var9.l);
            this.text(var14, var10 + 5, var11 + 20, var12 - 10, UiTheme.TEXT_MUTED);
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
         var5 - 43,
         var4 - 18,
         UiTheme.TEXT_DIM
      );
      this.box("‹", 9, var5 - 29, 24, 19, var1, var2, false, this.page > 0);
      this.box("›", 38, var5 - 29, 24, 19, var1, var2, false, this.page + 1 < this.pages());
      this.text(this.page + 1 + " / " + this.pages() + " · " + this.items.size() + " схем", 68, var5 - 24, var4 - 224, UiTheme.TEXT_MUTED);
      this.box(
         this.armed ? "Підтвердити заміну" : "У редактор", var4 - 146, var5 - 29, 137, 19, var1, var2, this.armed, this.picked != null || this.imported != null
      );
      if (this.dropdown) {
         for (int var15 = 0; var15 < this.categories.length; var15++) {
            this.box(this.categories[var15], this.menuX(var15), this.menuY(var15), this.menuW(), this.menuStep() - 2, var1, var2, var15 == this.category, true);
         }
      }

      super.func_73863_a(var1, var2, var3);
   }
}
