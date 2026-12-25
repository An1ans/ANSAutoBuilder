package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   private GuiGtnhCatalog(GuiAnsStudio guiAnsStudio) {
      this.studio = guiAnsStudio;
   }

   static GuiGtnhCatalog of(GuiAnsStudio guiAnsStudio) {
      return open != null && open.studio == guiAnsStudio ? open : null;
   }

   static void init(GuiAnsStudio guiAnsStudio, Minecraft minecraft2, boolean flag) {
      open = new GuiGtnhCatalog(guiAnsStudio);
      if (flag) {
         open.resize(minecraft2);
      }
   }

   static void close(GuiAnsStudio guiAnsStudio) {
      if (of(guiAnsStudio) != null) {
         open = null;
      }
   }

   void resize(Minecraft minecraft2) {
      this.setWorldAndResolution(minecraft2, this.studio.width, this.studio.height);
   }

   void tick() {
      if (this.search != null) {
         this.search.updateCursorCounter();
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
            } catch (RuntimeException runtimeException) {
               this.previewResult = null;
               this.preview.show(null);
               LogManager.getLogger("ANS").warn("Cannot preview GTNH complex", runtimeException);
            }
         }
      }
   }

   boolean mouse() {
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0 && !this.chooseLayout) {
         this.page(eventDWheel > 0 ? -1 : 1);
      }

      return true;
   }

   static List<GtnhComplexBuilder.ComplexType> filter(int index, int index2, String text2) {
      String[] split2 = normalize(text2).split("\\s+");
      ArrayList arrayList = new ArrayList();

      for (GtnhComplexBuilder.ComplexType complexType : ALL) {
         boolean flag = complexType.ordinal() >= 52;
         if ((index != 1 || !flag) && (index != 2 || flag) && (index2 <= 0 || flag && (complexType.ordinal() - 52) / 20 == index2 - 1)) {
            String normalize2 = normalize(complexType.label + " " + IndustrialSites.description(complexType));
            boolean flag2 = true;

            for (String text3 : split2) {
               if (!normalize2.contains(text3)) {
                  flag2 = false;
                  break;
               }
            }

            if (flag2) {
               arrayList.add(complexType);
            }
         }
      }

      return arrayList;
   }

   private static String normalize(String text2) {
      return text2 == null ? "" : text2.toLowerCase(Locale.ROOT).replace('’', '\'').trim();
   }

   private int w() {
      return this.width;
   }

   private int h() {
      return this.height;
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

   private int tileX(int index) {
      return 9 + index % this.cols() * (this.tileW() + 5);
   }

   private int tileY(int index) {
      return this.tileTop() + index / this.cols() * (this.tileHeight() + 5);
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

   private int groupX(int index) {
      return 9 + index * (this.groupPart() + 5);
   }

   private int menuCols() {
      return Math.min(3, Math.max(2, (this.w() - 18) / 114));
   }

   private int menuW() {
      return Math.min(162, (this.w() - 18 - (this.menuCols() - 1) * 5) / this.menuCols());
   }

   private int menuX(int index) {
      return 9 + index % this.menuCols() * (this.menuW() + 5);
   }

   private int menuStep() {
      return Math.max(10, Math.min(20, (this.h() - 98) / ((LAYOUTS.length + this.menuCols() - 1) / this.menuCols())));
   }

   private int menuY(int index) {
      return 96 + index / this.menuCols() * this.menuStep();
   }

   private int actionW(int index) {
      return (this.w() - 18 - 15) / 4;
   }

   private int actionX(int index) {
      return 9 + (index - 1) * (this.actionW(index) + 5);
   }

   private void page(int index) {
      this.page = Math.max(0, Math.min(this.pages() - 1, this.page + index));
      this.armed = 0;
   }

   private void rebuild(boolean flag) {
      if (flag) {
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
      return this.mc.thePlayer != null && this.mc.theWorld != null;
   }

   public void initGui() {
      this.tabs = StudioLayout.header(this.w());
      this.buttonList.clear();

      for (StudioLayout.Control control : this.tabs) {
         this.buttonList.add(new UiTheme.FlatButton(control, control.id == 3));
      }

      this.search = new GuiTextField(this.fontRendererObj, 9, 48, Math.max(43, this.w() - 102), 17);
      this.search.setMaxStringLength(80);
      this.search.setText(this.query);
      this.rebuild(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private boolean hit(int index, int index2, int index3, int index4, int index5, int index6) {
      return index >= index3 && index < index3 + index5 && index2 >= index4 && index2 < index4 + index6;
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (index3 == 0) {
         for (int index4 = 0; index4 < this.tabs.size(); index4++) {
            StudioLayout.Control get2 = this.tabs.get(index4);
            if (get2.contains(index, index2)) {
               if (get2.id == 3) {
                  this.chooseLayout = false;
                  this.armed = 0;
                  GuiPresetCatalog.close(this.studio);
                  GuiPresetCatalog.openFromGtnh(this.studio, this.mc);
                  return;
               }

               GuiPresetCatalog.close(this.studio);
               this.studio.actionPerformed((GuiButton)this.buttonList.get(index4));
               return;
            }
         }

         if (this.chooseLayout) {
            for (int index8 = 0; index8 < LAYOUTS.length; index8++) {
               if (this.hit(index, index2, this.menuX(index8), this.menuY(index8), this.menuW(), this.menuStep() - 2)) {
                  this.layout = index8;
                  if (this.layout > 0) {
                     this.group = 2;
                  }

                  this.rebuild(true);
                  break;
               }
            }

            this.chooseLayout = false;
         } else {
            this.search.mouseClicked(index, index2, index3);
            if (this.hit(index, index2, this.w() - 85, 47, 76, 19)) {
               this.query = "";
               this.search.setText("");
               this.layout = 0;
               this.group = 0;
               this.rebuild(true);
            } else {
               for (int index6 = 0; index6 < GROUPS.length; index6++) {
                  if (this.hit(index, index2, this.groupX(index6), 73, this.groupPart(), 19)) {
                     this.group = index6;
                     this.layout = 0;
                     this.rebuild(true);
                     return;
                  }
               }

               if (this.hit(index, index2, this.layoutX(), 73, this.layoutW(), 19)) {
                  this.chooseLayout = true;
                  this.armed = 0;
               } else if (this.hit(index, index2, this.presetsBtnX(), 73, this.modeW(), 19)) {
                  GuiPresetCatalog.close(this.studio);
                  GuiPresetCatalog.openFromGtnh(this.studio, this.mc);
                  return;
               } else if (this.hit(index, index2, this.factoriesBtnX(), 73, this.modeW(), 19)) {
                  return;
               } else {
                  int index7 = this.h() - 54;
                  if (this.hit(index, index2, 9, index7, 22, 19)) {
                     this.page(-1);
                  } else if (this.hit(index, index2, 36, index7, 22, 19)) {
                     this.page(1);
                  } else {
                     int index9 = this.w() - 197;
                     if (this.hit(index, index2, index9, index7, 23, 19)) {
                        this.scale(-1);
                     } else if (this.hit(index, index2, index9 + 67, index7, 23, 19)) {
                        this.scale(1);
                     } else if (this.hit(index, index2, this.w() - 101, index7, 92, 19)) {
                        this.expanded = !this.expanded;
                        this.invalidate();
                     } else {
                        for (int index5 = 1; index5 <= 4; index5++) {
                           if (this.hit(index, index2, this.actionX(index5), this.h() - 30, this.actionW(index5), 21)) {
                              this.act(index5);
                              return;
                           }
                        }

                        if (this.rows() > 0) {
                           for (int index10 = 0; index10 < this.per() && this.page * this.per() + index10 < this.results.size(); index10++) {
                              if (this.hit(index, index2, this.tileX(index10), this.tileY(index10), this.tileW(), this.tileHeight())) {
                                 this.selected = this.results.get(this.page * this.per() + index10);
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

   private void scale(int index) {
      int max2 = Math.max(1, Math.min(4, this.scale + index));
      if (max2 != this.scale) {
         this.scale = max2;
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

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         if (this.chooseLayout) {
            this.chooseLayout = false;
         } else if (this.armed != 0) {
            this.armed = 0;
            this.status = "Дію скасовано.";
         } else {
            GuiPresetCatalog.close(this.studio);
            this.studio.initGui();
         }
      } else if (!this.chooseLayout) {
         if (index != 201 && index != 209) {
            if (this.search != null && this.search.textboxKeyTyped(ch, index)) {
               String text2 = this.search.getText();
               if (!text2.equals(this.query)) {
                  this.query = text2;
                  this.rebuild(true);
               }
            }
         } else {
            this.page(index == 201 ? -1 : 1);
         }
      }
   }

   private void act(int index) {
      if (this.selected != null) {
         if (index != 1 && !this.canWorld()) {
            this.status = "Ця дія доступна у відкритому світі.";
         } else if ((index == 1 || index == 4) && this.armed != index) {
            this.armed = index;
            this.status = index == 1
               ? "Ще один клік «Відкрити» замінить поточну схему. Можна скасувати через Undo."
               : "Ще один клік «Автобудівник» передасть замовлення для цієї схеми.";
         } else {
            this.armed = 0;

            try {
               if (this.generated == null) {
                  this.generated = this.previewResult != null ? this.previewResult : GtnhComplexBuilder.build(this.selected, this.scale, this.expanded);
               }

               switch (index) {
                  case 1:
                     this.studio.ansApplyCatalogPreset(this.generated.doc);
                     GuiPresetCatalog.close(this.studio);
                     this.studio.initGui();
                     break;
                  case 2:
                     this.status = this.generated.doc.pushToSchematica(this.mc.thePlayer)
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
            } catch (RuntimeException runtimeException) {
               this.status = "Не вдалося завершити дію.";
            }
         }
      }
   }

   private void text(String text2, int index, int index2, int index3, int index4) {
      if (text2 != null && index3 > 0) {
         this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, index3), index, index2, index4);
      }
   }

   private void box(String text2, int index, int index2, int index3, int index4, int index5, int index6, boolean flag, boolean flag2) {
      boolean flag3 = flag2 && !this.chooseLayout && this.hit(index5, index6, index, index2, index3, index4);
      if (index4 <= 22) {
         DarkPurpleStyle.label(text2, index, index2, index3, index4, DarkPurpleStyle.plate(index, index2, index3, index4, flag ? DarkPurpleStyle.CHOSEN : DarkPurpleStyle.NORMAL, flag2, flag3));
         return;
      }

      UiTheme.drawPanel(index, index2, index3, index4, !flag && !flag3 ? UiTheme.BG_PANEL : UiTheme.BG_CARD, flag ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
      this.text(text2, index + 5, index2 + 5, index3 - 10, flag ? UiTheme.ACCENT_CYAN : (flag2 ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED));
   }

   private void drawPreview() {
      int previewX2 = this.previewX();
      int tileTop2 = this.tileTop();
      int previewWidth2 = this.previewWidth();
      int index = this.h() - 81 - tileTop2;
      if (previewWidth2 >= 32 && index >= 31) {
         UiTheme.drawPanel(previewX2, tileTop2, previewWidth2, index, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
         if (this.preview.document() == null) {
            this.text(this.selected == null ? "3D-вигляд" : this.selected.label, previewX2 + 7, tileTop2 + 6, previewWidth2 - 14, UiTheme.TEXT_PRIMARY);
            this.text(
               this.previewDirty ? "Створюю перегляд…" : (this.preview.failed() ? "Не вдалося побудувати 3D." : "Вибери комплекс ліворуч."),
               previewX2 + 7,
               tileTop2 + 19,
               previewWidth2 - 14,
               UiTheme.TEXT_MUTED
            );
         } else {
            GtnhComplexBuilder.ComplexType pvType = this.hovered != null ? this.hovered : this.selected;
            this.text(pvType != null ? pvType.label : "", previewX2 + 7, tileTop2 + 6, previewWidth2 - 14, UiTheme.TEXT_PRIMARY);
            if (!this.compact()) {
               this.text(
                  this.preview.document().getWidth() + " × " + this.preview.document().getHeight() + " × " + this.preview.document().getLength(),
                  previewX2 + 7,
                  tileTop2 + 19,
                  previewWidth2 - 14,
                  UiTheme.TEXT_MUTED
               );
            }

            int index2 = this.compact() ? 19 : 31;
            this.preview.draw(previewX2 + 3, tileTop2 + index2, previewWidth2 - 6, index - index2 - 3);
         }
      }
   }

   public void drawScreen(int index, int index2, float scale2) {
      int index3 = this.w();
      int index4 = this.h();
      drawRect(0, 0, index3, index4, UiTheme.BG_BACKDROP);
      this.text("ANS AI STUDIO", 9, 10, 91, UiTheme.ACCENT_CYAN);
      this.text("GTNH  /  КАТАЛОГ КОМПЛЕКСІВ", 9, 33, index3 - 18, UiTheme.TEXT_PRIMARY);
      DarkPurpleStyle.field(this.search);
      if (this.query.isEmpty() && !this.search.isFocused()) {
         this.text("Назва, призначення або планування…", 13, 53, index3 - 113, UiTheme.TEXT_MUTED);
      }

      this.box("Скинути", index3 - 85, 47, 76, 19, index, index2, false, true);

      for (int index5 = 0; index5 < GROUPS.length; index5++) {
         this.box(GROUPS[index5], this.groupX(index5), 73, this.groupPart(), 19, index, index2, this.group == index5, true);
      }

      this.box("Планування: " + LAYOUTS[this.layout] + "  ▾", this.layoutX(), 73, this.layoutW(), 19, index, index2, this.chooseLayout, true);
      this.box("Пресети", this.presetsBtnX(), 73, this.modeW(), 19, index, index2, false, true);
      this.box("Заводи", this.factoriesBtnX(), 73, this.modeW(), 19, index, index2, true, true);
      if (this.results.isEmpty()) {
         this.text("За цими фільтрами нічого не знайдено.", 9, this.tileTop(), this.gridWidth(), UiTheme.TEXT_MUTED);
      }

      GtnhComplexBuilder.ComplexType hoverType = null;
      if (this.rows() > 0 && !this.chooseLayout) {
         for (int index7 = 0; index7 < this.per() && this.page * this.per() + index7 < this.results.size(); index7++) {
            GtnhComplexBuilder.ComplexType get2 = this.results.get(this.page * this.per() + index7);
            if (this.hit(index, index2, this.tileX(index7), this.tileY(index7), this.tileW(), this.tileHeight())) {
               hoverType = get2;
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
         for (int index7 = 0; index7 < this.per() && this.page * this.per() + index7 < this.results.size(); index7++) {
            GtnhComplexBuilder.ComplexType get2 = this.results.get(this.page * this.per() + index7);
            int tileX2 = this.tileX(index7);
            int tileY2 = this.tileY(index7);
            this.box(get2.label, tileX2, tileY2, this.tileW(), this.tileHeight(), index, index2, get2 == activeType, true);
            if (!this.compact()) {
               this.text(IndustrialSites.description(get2), tileX2 + 5, tileY2 + 17, this.tileW() - 10, UiTheme.TEXT_MUTED);
            }
         }
      }

      this.drawPreview();
      int index8 = index4 - 54;
      int index9 = index3 - 197;
      String text2 = activeType == null
         ? "Вибери комплекс, щоб побачити його праворуч."
         : activeType.label + " · " + IndustrialSites.description(activeType);
      this.text(this.status.isEmpty() ? text2 : this.status, 9, index4 - 69, index3 - 18, this.status.isEmpty() ? UiTheme.TEXT_DIM : UiTheme.ACCENT_CYAN);
      this.box("‹", 9, index8, 22, 19, index, index2, false, this.page > 0);
      this.box("›", 36, index8, 22, 19, index, index2, false, this.page + 1 < this.pages());
      this.text(this.page + 1 + "/" + this.pages() + " · " + this.results.size(), 62, index8 + 5, Math.max(29, index9 - 67), UiTheme.TEXT_MUTED);
      this.box("−", index9, index8, 23, 19, index, index2, false, this.scale > 1);
      this.text("×" + this.scale, index9 + 34, index8 + 5, 30, UiTheme.TEXT_PRIMARY);
      this.box("+", index9 + 67, index8, 23, 19, index, index2, false, this.scale < 4);
      this.box(this.expanded ? "Деталі: більше" : "Деталі: базові", index3 - 101, index8, 92, 19, index, index2, this.expanded, true);
      String[] string = new String[]{this.armed == 1 ? "Підтвердити" : "Відкрити", "У Schematica", "Зберегти", this.armed == 4 ? "Підтвердити" : "Автобудівник"};

      for (int index6 = 1; index6 <= 4; index6++) {
         this.box(
            string[index6 - 1],
            this.actionX(index6),
            index4 - 30,
            this.actionW(index6),
            21,
            index,
            index2,
            this.armed == index6,
            this.selected != null && (index6 == 1 || this.canWorld())
         );
      }

      if (this.chooseLayout) {
         for (int index10 = 0; index10 < LAYOUTS.length; index10++) {
            this.box(LAYOUTS[index10], this.menuX(index10), this.menuY(index10), this.menuW(), this.menuStep() - 2, index, index2, index10 == this.layout, true);
         }
      }

      super.drawScreen(index, index2, scale2);
   }
}
