package com.ans.aistudio.gui;

import com.ans.aistudio.ai.GtnhComplexBuilder;
import com.ans.aistudio.ai.IndustrialSites;
import com.ans.aistudio.core.AutoBuilderBridge;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.input.Mouse;

final class GuiGtnhCatalog extends GuiScreen {
   private static GuiGtnhCatalog open;
   private static final GtnhComplexBuilder.ComplexType[] ALL = GtnhComplexBuilder.ComplexType.values();
   private static final int FIRST = 52;
   private static final int PER_LAYOUT = 20;
   private static final String[] GROUPS = new String[]{"Усі", "Базові", "Заводи"};
   private static final String[] LAYOUTS = new String[]{
      "Усі планування", "Анфілада", "Подвір’я", "Два крила", "Хрест", "Кутовий", "Гребінка", "Тераса", "Міст", "Кільце", "Ешелон"
   };
   private static final int EDIT = 1;
   private static final int EXPORT = 2;
   private static final int SAVE = 3;
   private static final int BUILD = 4;
   private static final int GAP = 5;
   private static final int M = 9;
   private static final int TOP = 100;
   private static final int TILE = 31;
   private static final int FOOTER = 81;
   private final GuiAnsStudio studio;
   private List<StudioLayout.Control> tabs = Collections.emptyList();
   private List<GtnhComplexBuilder.ComplexType> results = Collections.emptyList();
   private GuiTextField search;
   private String query = "";
   private String status = "";
   private int group;
   private int layout;
   private int page;
   private int scale = 1;
   private int armed;
   private boolean chooseLayout;
   private boolean expanded;
   private GtnhComplexBuilder.ComplexType selected;
   private GtnhComplexBuilder.ComplexType hovered;
   private GtnhComplexBuilder.ComplexResult generated;
   private GtnhComplexBuilder.ComplexResult previewResult;
   private final CatalogPreview preview = new CatalogPreview();
   private boolean previewDirty;

   private GuiGtnhCatalog(GuiAnsStudio var1) {
      this.studio = var1;
   }

   static GuiGtnhCatalog of(GuiAnsStudio var0) {
      return open != null && open.studio == var0 ? open : null;
   }

   static void init(GuiAnsStudio var0, Minecraft var1, boolean var2) {
      open = new GuiGtnhCatalog(var0);
      if (var2) {
         open.resize(var1);
      }
   }

   static void close(GuiAnsStudio var0) {
      if (of(var0) != null) {
         open = null;
      }
   }

   void resize(Minecraft var1) {
      this.func_146280_a(var1, this.studio.field_146294_l, this.studio.field_146295_m);
   }

   void tick() {
      if (this.search != null) {
         this.search.func_146178_a();
      }

      this.updatePreview();
   }

   private void updatePreview() {
      if (this.previewDirty) {
         this.previewDirty = false;
         GtnhComplexBuilder.ComplexType target = this.hovered != null ? this.hovered : this.selected;
         if (target != null) {
            try {
               this.previewResult = GtnhComplexBuilder.build(target, this.scale, this.expanded);
               this.preview.show(this.previewResult.doc);
            } catch (RuntimeException var2) {
               this.previewResult = null;
               this.preview.show(null);
               LogManager.getLogger("ANS").warn("Cannot preview GTNH complex", var2);
            }
         }
      }
   }

   boolean mouse() {
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0 && !this.chooseLayout) {
         this.page(var1 > 0 ? -1 : 1);
      }

      return true;
   }

   static List<GtnhComplexBuilder.ComplexType> filter(int var0, int var1, String var2) {
      String[] var3 = normalize(var2).split("\\s+");
      ArrayList var4 = new ArrayList();

      for (GtnhComplexBuilder.ComplexType var8 : ALL) {
         boolean var9 = var8.ordinal() >= 52;
         if ((var0 != 1 || !var9) && (var0 != 2 || var9) && (var1 <= 0 || var9 && (var8.ordinal() - 52) / 20 == var1 - 1)) {
            String var10 = normalize(var8.label + " " + IndustrialSites.description(var8));
            boolean var11 = true;

            for (String var15 : var3) {
               if (!var10.contains(var15)) {
                  var11 = false;
                  break;
               }
            }

            if (var11) {
               var4.add(var8);
            }
         }
      }

      return var4;
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replace('’', '\'').trim();
   }

   private int w() {
      return this.field_146294_l;
   }

   private int h() {
      return this.field_146295_m;
   }

   private int previewWidth() {
      return GuiPresetCatalog.previewWidth(this.w());
   }

   private int previewX() {
      return this.w() - 9 - this.previewWidth();
   }

   private int gridWidth() {
      return this.previewX() - 9 - 5 - 3;
   }

   private int cols() {
      return Math.min(GuiPresetCatalog.columns(this.w()), Math.max(1, this.gridWidth() / 78));
   }

   private int tileW() {
      return (this.gridWidth() - (this.cols() - 1) * 5) / this.cols();
   }

   private boolean compact() {
      return this.h() <= 270;
   }

   private int tileTop() {
      return this.compact() ? 95 : 100;
   }

   private int tileHeight() {
      return this.compact() ? 18 : 31;
   }

   private int rows() {
      return Math.max(0, (this.h() - 81 - this.tileTop() + 5) / (this.tileHeight() + 5));
   }

   private int per() {
      return Math.max(1, this.rows() * this.cols());
   }

   private int pages() {
      return Math.max(1, (this.results.size() + this.per() - 1) / this.per());
   }

   private int tileX(int var1) {
      return 9 + var1 % this.cols() * (this.tileW() + 5);
   }

   private int tileY(int var1) {
      return this.tileTop() + var1 / this.cols() * (this.tileHeight() + 5);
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

   private int groupW() {
      return Math.max(70, (this.w() - 18 - this.modeW() * 2 - 15) * 46 / 100);
   }

   private int layoutX() {
      return 9 + this.groupW() + 5;
   }

   private int layoutW() {
      return Math.max(54, this.presetsBtnX() - 5 - this.layoutX());
   }

   private int groupPart() {
      return (this.groupW() - 10) / 3;
   }

   private int groupX(int var1) {
      return 9 + var1 * (this.groupPart() + 5);
   }

   private int menuCols() {
      return Math.min(3, Math.max(2, (this.w() - 18) / 114));
   }

   private int menuW() {
      return Math.min(162, (this.w() - 18 - (this.menuCols() - 1) * 5) / this.menuCols());
   }

   private int menuX(int var1) {
      return 9 + var1 % this.menuCols() * (this.menuW() + 5);
   }

   private int menuStep() {
      return Math.max(10, Math.min(20, (this.h() - 98) / ((LAYOUTS.length + this.menuCols() - 1) / this.menuCols())));
   }

   private int menuY(int var1) {
      return 96 + var1 / this.menuCols() * this.menuStep();
   }

   private int actionW(int var1) {
      return (this.w() - 18 - 15) / 4;
   }

   private int actionX(int var1) {
      return 9 + (var1 - 1) * (this.actionW(var1) + 5);
   }

   private void page(int var1) {
      this.page = Math.max(0, Math.min(this.pages() - 1, this.page + var1));
      this.armed = 0;
   }

   private void rebuild(boolean var1) {
      if (var1) {
         this.page = 0;
         this.selected = null;
         this.invalidate();
      }

      this.results = filter(this.group, this.layout, this.query);
      this.page(0);
      if (this.selected == null && !this.results.isEmpty()) {
         this.selected = this.results.get(0);
         this.hovered = null;
         this.previewDirty = true;
      }
   }

   private boolean canWorld() {
      return this.field_146297_k.field_71439_g != null && this.field_146297_k.field_71441_e != null;
   }

   public void func_73866_w_() {
      this.tabs = StudioLayout.header(this.w());
      this.field_146292_n.clear();

      for (StudioLayout.Control var2 : this.tabs) {
         this.field_146292_n.add(new UiTheme.FlatButton(var2, var2.id == 3));
      }

      this.search = new GuiTextField(this.field_146289_q, 9, 48, Math.max(43, this.w() - 102), 17);
      this.search.func_146203_f(80);
      this.search.func_146180_a(this.query);
      this.rebuild(false);
   }

   public boolean func_73868_f() {
      return false;
   }

   private boolean hit(int var1, int var2, int var3, int var4, int var5, int var6) {
      return var1 >= var3 && var1 < var3 + var5 && var2 >= var4 && var2 < var4 + var6;
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (var3 == 0) {
         for (int var4 = 0; var4 < this.tabs.size(); var4++) {
            StudioLayout.Control var5 = this.tabs.get(var4);
            if (var5.contains(var1, var2)) {
               if (var5.id == 3) {
                  this.chooseLayout = false;
                  this.armed = 0;
                  GuiPresetCatalog.close(this.studio);
                  GuiPresetCatalog.openFromGtnh(this.studio, this.field_146297_k);
                  return;
               }

               GuiPresetCatalog.close(this.studio);
               this.studio.func_146284_a((GuiButton)this.field_146292_n.get(var4));
               return;
            }
         }

         if (this.chooseLayout) {
            for (int var9 = 0; var9 < LAYOUTS.length; var9++) {
               if (this.hit(var1, var2, this.menuX(var9), this.menuY(var9), this.menuW(), this.menuStep() - 2)) {
                  this.layout = var9;
                  if (this.layout > 0) {
                     this.group = 2;
                  }

                  this.rebuild(true);
                  break;
               }
            }

            this.chooseLayout = false;
         } else {
            this.search.func_146192_a(var1, var2, var3);
            if (this.hit(var1, var2, this.w() - 85, 47, 76, 19)) {
               this.query = "";
               this.search.func_146180_a("");
               this.layout = 0;
               this.group = 0;
               this.rebuild(true);
            } else {
               for (int var7 = 0; var7 < GROUPS.length; var7++) {
                  if (this.hit(var1, var2, this.groupX(var7), 73, this.groupPart(), 19)) {
                     this.group = var7;
                     this.layout = 0;
                     this.rebuild(true);
                     return;
                  }
               }

               if (this.hit(var1, var2, this.layoutX(), 73, this.layoutW(), 19)) {
                  this.chooseLayout = true;
                  this.armed = 0;
               } else if (this.hit(var1, var2, this.presetsBtnX(), 73, this.modeW(), 19)) {
                  GuiPresetCatalog.close(this.studio);
                  GuiPresetCatalog.openFromGtnh(this.studio, this.field_146297_k);
                  return;
               } else if (this.hit(var1, var2, this.factoriesBtnX(), 73, this.modeW(), 19)) {
                  return;
               } else {
                  int var8 = this.h() - 54;
                  if (this.hit(var1, var2, 9, var8, 22, 19)) {
                     this.page(-1);
                  } else if (this.hit(var1, var2, 36, var8, 22, 19)) {
                     this.page(1);
                  } else {
                     int var10 = this.w() - 197;
                     if (this.hit(var1, var2, var10, var8, 23, 19)) {
                        this.scale(-1);
                     } else if (this.hit(var1, var2, var10 + 67, var8, 23, 19)) {
                        this.scale(1);
                     } else if (this.hit(var1, var2, this.w() - 101, var8, 92, 19)) {
                        this.expanded = !this.expanded;
                        this.invalidate();
                     } else {
                        for (int var6 = 1; var6 <= 4; var6++) {
                           if (this.hit(var1, var2, this.actionX(var6), this.h() - 30, this.actionW(var6), 21)) {
                              this.act(var6);
                              return;
                           }
                        }

                        if (this.rows() > 0) {
                           for (int var11 = 0; var11 < this.per() && this.page * this.per() + var11 < this.results.size(); var11++) {
                              if (this.hit(var1, var2, this.tileX(var11), this.tileY(var11), this.tileW(), this.tileHeight())) {
                                 this.selected = this.results.get(this.page * this.per() + var11);
                                 this.invalidate();
                                 return;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void scale(int var1) {
      int var2 = Math.max(1, Math.min(4, this.scale + var1));
      if (var2 != this.scale) {
         this.scale = var2;
         this.invalidate();
      }
   }

   private void invalidate() {
      this.generated = null;
      this.previewResult = null;
      this.preview.clear();
      this.previewDirty = this.selected != null;
      this.armed = 0;
      this.status = "";
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         if (this.chooseLayout) {
            this.chooseLayout = false;
         } else if (this.armed != 0) {
            this.armed = 0;
            this.status = "Дію скасовано.";
         } else {
            GuiPresetCatalog.close(this.studio);
            this.studio.func_73866_w_();
         }
      } else if (!this.chooseLayout) {
         if (var2 != 201 && var2 != 209) {
            if (this.search != null && this.search.func_146201_a(var1, var2)) {
               String var3 = this.search.func_146179_b();
               if (!var3.equals(this.query)) {
                  this.query = var3;
                  this.rebuild(true);
               }
            }
         } else {
            this.page(var2 == 201 ? -1 : 1);
         }
      }
   }

   private void act(int var1) {
      if (this.selected != null) {
         if (var1 != 1 && !this.canWorld()) {
            this.status = "Ця дія доступна у відкритому світі.";
         } else if ((var1 == 1 || var1 == 4) && this.armed != var1) {
            this.armed = var1;
            this.status = var1 == 1
               ? "Ще один клік «Відкрити» замінить поточну схему. Можна скасувати через Undo."
               : "Ще один клік «Автобудівник» передасть замовлення для цієї схеми.";
         } else {
            this.armed = 0;

            try {
               if (this.generated == null) {
                  this.generated = this.previewResult != null ? this.previewResult : GtnhComplexBuilder.build(this.selected, this.scale, this.expanded);
               }

               switch (var1) {
                  case 1:
                     this.studio.ansApplyCatalogPreset(this.generated.doc);
                     GuiPresetCatalog.close(this.studio);
                     this.studio.func_73866_w_();
                     break;
                  case 2:
                     this.status = this.generated.doc.pushToSchematica(this.field_146297_k.field_71439_g)
                        ? "Передано в Schematica: " + this.generated.doc.getName()
                        : "Не вдалося передати у Schematica.";
                     break;
                  case 3:
                     this.status = this.generated.doc.saveToSchematicFile(this.generated.doc.getName())
                        ? "Збережено у папці схем."
                        : "Не вдалося зберегти файл схеми.";
                     break;
                  case 4:
                     this.status = AutoBuilderBridge.orderAndBuild(this.generated.doc);
               }
            } catch (RuntimeException var3) {
               this.status = "Не вдалося завершити дію.";
            }
         }
      }
   }

   private void text(String var1, int var2, int var3, int var4, int var5) {
      if (var1 != null && var4 > 0) {
         this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, var4), var2, var3, var5);
      }
   }

   private void box(String var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, boolean var9) {
      boolean var10 = var9 && !this.chooseLayout && this.hit(var6, var7, var2, var3, var4, var5);
      UiTheme.drawPanel(var2, var3, var4, var5, !var8 && !var10 ? UiTheme.BG_PANEL : UiTheme.BG_CARD, var8 ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
      this.text(var1, var2 + 5, var3 + 5, var4 - 10, var8 ? UiTheme.ACCENT_CYAN : (var9 ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED));
   }

   private void drawPreview() {
      int var1 = this.previewX();
      int var2 = this.tileTop();
      int var3 = this.previewWidth();
      int var4 = this.h() - 81 - var2;
      if (var3 >= 32 && var4 >= 31) {
         UiTheme.drawPanel(var1, var2, var3, var4, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
         if (this.preview.document() == null) {
            this.text(this.selected == null ? "3D-вигляд" : this.selected.label, var1 + 7, var2 + 6, var3 - 14, UiTheme.TEXT_PRIMARY);
            this.text(
               this.previewDirty ? "Створюю перегляд…" : (this.preview.failed() ? "Не вдалося побудувати 3D." : "Вибери комплекс ліворуч."),
               var1 + 7,
               var2 + 19,
               var3 - 14,
               UiTheme.TEXT_MUTED
            );
         } else {
            GtnhComplexBuilder.ComplexType pvType = this.hovered != null ? this.hovered : this.selected;
            this.text(pvType != null ? pvType.label : "", var1 + 7, var2 + 6, var3 - 14, UiTheme.TEXT_PRIMARY);
            if (!this.compact()) {
               this.text(
                  this.preview.document().getWidth() + " × " + this.preview.document().getHeight() + " × " + this.preview.document().getLength(),
                  var1 + 7,
                  var2 + 19,
                  var3 - 14,
                  UiTheme.TEXT_MUTED
               );
            }

            int var5 = this.compact() ? 19 : 31;
            this.preview.draw(var1 + 3, var2 + var5, var3 - 6, var4 - var5 - 3);
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      int var4 = this.w();
      int var5 = this.h();
      func_73734_a(0, 0, var4, var5, UiTheme.BG_BACKDROP);
      this.text("ANS AI STUDIO", 9, 10, 91, UiTheme.ACCENT_CYAN);
      this.text("GTNH  /  КАТАЛОГ КОМПЛЕКСІВ", 9, 33, var4 - 18, UiTheme.TEXT_PRIMARY);
      this.search.func_146194_f();
      if (this.query.isEmpty() && !this.search.func_146206_l()) {
         this.text("Назва, призначення або планування…", 13, 53, var4 - 113, UiTheme.TEXT_MUTED);
      }

      this.box("Скинути", var4 - 85, 47, 76, 19, var1, var2, false, true);

      for (int var6 = 0; var6 < GROUPS.length; var6++) {
         this.box(GROUPS[var6], this.groupX(var6), 73, this.groupPart(), 19, var1, var2, this.group == var6, true);
      }

      this.box("Планування: " + LAYOUTS[this.layout] + "  ▾", this.layoutX(), 73, this.layoutW(), 19, var1, var2, this.chooseLayout, true);
      this.box("Пресети", this.presetsBtnX(), 73, this.modeW(), 19, var1, var2, false, true);
      this.box("Заводи", this.factoriesBtnX(), 73, this.modeW(), 19, var1, var2, true, true);
      if (this.results.isEmpty()) {
         this.text("За цими фільтрами нічого не знайдено.", 9, this.tileTop(), this.gridWidth(), UiTheme.TEXT_MUTED);
      }

      GtnhComplexBuilder.ComplexType hoverType = null;
      if (this.rows() > 0 && !this.chooseLayout) {
         for (int var11 = 0; var11 < this.per() && this.page * this.per() + var11 < this.results.size(); var11++) {
            GtnhComplexBuilder.ComplexType var7 = this.results.get(this.page * this.per() + var11);
            if (this.hit(var1, var2, this.tileX(var11), this.tileY(var11), this.tileW(), this.tileHeight())) {
               hoverType = var7;
               break;
            }
         }
      }
      if (hoverType != this.hovered) {
         this.hovered = hoverType;
         this.previewDirty = true;
      }
      GtnhComplexBuilder.ComplexType activeType = this.hovered != null ? this.hovered : this.selected;
      if (this.rows() > 0) {
         for (int var11 = 0; var11 < this.per() && this.page * this.per() + var11 < this.results.size(); var11++) {
            GtnhComplexBuilder.ComplexType var7 = this.results.get(this.page * this.per() + var11);
            int var8 = this.tileX(var11);
            int var9 = this.tileY(var11);
            this.box(var7.label, var8, var9, this.tileW(), this.tileHeight(), var1, var2, var7 == activeType, true);
            if (!this.compact()) {
               this.text(IndustrialSites.description(var7), var8 + 5, var9 + 17, this.tileW() - 10, UiTheme.TEXT_MUTED);
            }
         }
      }

      this.drawPreview();
      int var12 = var5 - 54;
      int var13 = var4 - 197;
      String var14 = activeType == null
         ? "Вибери комплекс, щоб побачити його праворуч."
         : activeType.label + " · " + IndustrialSites.description(activeType);
      this.text(this.status.isEmpty() ? var14 : this.status, 9, var5 - 69, var4 - 18, this.status.isEmpty() ? UiTheme.TEXT_DIM : UiTheme.ACCENT_CYAN);
      this.box("‹", 9, var12, 22, 19, var1, var2, false, this.page > 0);
      this.box("›", 36, var12, 22, 19, var1, var2, false, this.page + 1 < this.pages());
      this.text(this.page + 1 + "/" + this.pages() + " · " + this.results.size(), 62, var12 + 5, Math.max(29, var13 - 67), UiTheme.TEXT_MUTED);
      this.box("−", var13, var12, 23, 19, var1, var2, false, this.scale > 1);
      this.text("×" + this.scale, var13 + 34, var12 + 5, 30, UiTheme.TEXT_PRIMARY);
      this.box("+", var13 + 67, var12, 23, 19, var1, var2, false, this.scale < 4);
      this.box(this.expanded ? "Деталі: більше" : "Деталі: базові", var4 - 101, var12, 92, 19, var1, var2, this.expanded, true);
      String[] var15 = new String[]{this.armed == 1 ? "Підтвердити" : "Відкрити", "У Schematica", "Зберегти", this.armed == 4 ? "Підтвердити" : "Автобудівник"};

      for (int var10 = 1; var10 <= 4; var10++) {
         this.box(
            var15[var10 - 1],
            this.actionX(var10),
            var5 - 30,
            this.actionW(var10),
            21,
            var1,
            var2,
            this.armed == var10,
            this.selected != null && (var10 == 1 || this.canWorld())
         );
      }

      if (this.chooseLayout) {
         for (int var16 = 0; var16 < LAYOUTS.length; var16++) {
            this.box(LAYOUTS[var16], this.menuX(var16), this.menuY(var16), this.menuW(), this.menuStep() - 2, var1, var2, var16 == this.layout, true);
         }
      }

      super.func_73863_a(var1, var2, var3);
   }
}
