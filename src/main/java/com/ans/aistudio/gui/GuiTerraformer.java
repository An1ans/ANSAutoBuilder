package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Terraformer;
import com.ans.aistudio.editor.Viewport3DRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class GuiTerraformer extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument source;
   private final Viewport3DRenderer viewport = new Viewport3DRenderer();
   private StudioDocument candidate;
   private GuiTextField[] fields = new GuiTextField[7];
   private final String[] values = new String[]{"64", "36", "64", "9041", "16", "10", "4"};
   private boolean sculpt = false;
   private boolean fluid = false;
   private boolean section = false;
   private boolean dragging = false;
   private int shape = 2;
   private int edit = 0;
   private int palette = 0;
   private int panelWidth;
   private int previewWidth;
   private int lastX;
   private int lastY;
   private long baseRevision = -1L;
   private String status = "Задайте параметри і натисніть «Перегляд»";

   public GuiTerraformer(GuiScreen guiScreen, StudioDocument studioDocument) {
      if (studioDocument == null) {
         throw new IllegalArgumentException("Потрібен проєкт");
      } else {
         this.parent = guiScreen;
         this.source = studioDocument;
         this.viewport.cinematic = true;
         this.viewport.showAxes = false;
         this.viewport.showHandles = false;
         this.viewport.grid = false;
      }
   }

   private void remember() {
      for (int index = 0; index < this.fields.length; index++) {
         if (this.fields[index] != null) {
            this.values[index] = this.fields[index].getText();
         }
      }
   }

   private void invalidate() {
      this.candidate = null;
      this.baseRevision = -1L;
      this.status = "Параметри змінено — оновіть перегляд";
   }

   public void initGui() {
      this.remember();
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.panelWidth = Math.min(218, Math.max(150, this.width / 2));
      this.previewWidth = this.width - this.panelWidth - 12;
      int index = 10 + this.pnel();
      int index2 = (this.panelWidth - 29) / 2;
      this.add(1, index, 28, index2, this.sculpt ? "Редактор" : "Генератор", false);
      this.add(2, index + index2 + 3, 28, index2, "Вийти", false);
      this.add(3, index, 49, 18, "<", false);
      this.add(4, index + this.panelWidth - 37, 49, 18, ">", false);
      this.add(5, index, 73, this.panelWidth - 19, Terraformer.Palette.values()[this.palette].label, false);
      int index3 = (this.panelWidth - 25) / 3;

      for (int index4 = 0; index4 < 3; index4++) {
         this.field(index4, index + index4 * (index3 + 2), 104, index3, !this.sculpt);
      }

      for (int index5 = 3; index5 <= 4; index5++) {
         this.field(index5, index + (index5 - 3) * (index2 + 3), 132, index2, true);
      }

      for (int index6 = 5; index6 <= 6; index6++) {
         this.field(index6, index + (index6 - 5) * (index2 + 3), 160, index2, true);
      }

      this.add(6, index, 181, this.panelWidth - 19, this.fluid ? "Джерела (не принтер)" : "Вода: синє скло", this.fluid);
      int index7 = this.height - 27;
      this.add(7, index, index7, index2, "Перегляд", true);
      GuiButton add2 = this.add(8, index + index2 + 3, index7, index2, "Застосувати", true);
      add2.enabled = this.candidate != null;
      this.add(9, 8, this.height - 27, Math.max(48, this.previewWidth / 2 - 6), this.section ? "Зріз: увімк." : "Зріз: вимк.", this.section);
      this.add(10, Math.max(58, this.previewWidth / 2 + 5), this.height - 27, Math.max(48, this.previewWidth / 2 - 6), "Камера", false);
   }

   private int pnel() {
      return this.width - this.panelWidth;
   }

   private GuiButton add(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, 18, this.fontRendererObj.trimStringToWidth(text, index4 - 5), UiTheme.ACCENT_CYAN);
      if (flag) {
         if (index == 7 || index == 8) flatButton.kind = 3;
         else flatButton.active = true;
      }

      this.buttonList.add(flatButton);
      return flatButton;
   }

   private void field(int index, int index2, int index3, int index4, boolean flag) {
      GuiTextField guiTextField = new GuiTextField(this.fontRendererObj, index2, index3, index4, 17);
      guiTextField.setMaxStringLength(index == 3 ? 11 : 4);
      guiTextField.setText(this.values[index]);
      guiTextField.setEnabled(flag);
      this.fields[index] = guiTextField;
   }

   private int value(int index) {
      return Integer.parseInt(this.fields[index].getText().trim());
   }

   private void preview() {
      try {
         Terraformer.Params params = new Terraformer.Params(
            this.value(3), this.value(4), this.value(5), this.value(6), Terraformer.Palette.values()[this.palette], this.fluid
         );
         long nanoTime2 = System.nanoTime();
         StudioDocument studioDocument = this.sculpt
            ? Terraformer.edit(this.source, Terraformer.Edit.values()[this.edit], params)
            : Terraformer.generate(Terraformer.Shape.values()[this.shape], this.value(0), this.value(1), this.value(2), params);
         this.candidate = studioDocument;
         this.baseRevision = this.source.revision();
         this.status = "Перегляд • "
            + studioDocument.getWidth()
            + "×"
            + studioDocument.getHeight()
            + "×"
            + studioDocument.getLength()
            + " • "
            + (System.nanoTime() - nanoTime2) / 1000000L
            + " мс";
         this.initGui();
      } catch (IllegalArgumentException illegalArgumentException) {
         this.invalidate();
         this.status = illegalArgumentException.getMessage();
         if (this.status == null || this.status.isEmpty()) {
            this.status = "Перевірте параметри";
         }

         this.initGui();
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
         case 1:
            this.sculpt = !this.sculpt;
            this.invalidate();
            this.initGui();
            return;
         case 2:
            this.mc.displayGuiScreen(this.parent);
            return;
         case 3:
         case 4:
            int index = guiButton.id == 3 ? -1 : 1;
            if (this.sculpt) {
               this.edit = Math.floorMod(this.edit + index, Terraformer.Edit.values().length);
            } else {
               this.shape = Math.floorMod(this.shape + index, Terraformer.Shape.values().length);
            }

            this.invalidate();
            this.initGui();
            return;
         case 5:
            this.palette = (this.palette + 1) % Terraformer.Palette.values().length;
            this.invalidate();
            this.initGui();
            return;
         case 6:
            this.fluid = !this.fluid;
            this.invalidate();
            this.initGui();
            return;
         case 7:
            this.preview();
            return;
         case 8:
            if (this.candidate == null) {
               return;
            } else {
               if (this.source.revision() != this.baseRevision) {
                  this.invalidate();
                  this.status = "Сцена змінилась. Оновіть перегляд.";
                  this.initGui();
                  return;
               }

               this.source.recordTransform(this.sculpt ? "Terraform selection" : "Generate terrain", this.source.createSnapshot());
               this.source.restoreSnapshot(this.candidate.createSnapshot());
               this.source.setName(this.candidate.getName());
               this.mc.displayGuiScreen(this.parent);
               return;
            }
         case 9:
            this.section = !this.section;
            this.initGui();
            return;
         case 10:
            this.viewport.pitch = 28.0F;
            this.viewport.yaw = 38.0F;
            this.viewport.zoom = 1.0F;
            this.viewport.panX = this.viewport.panY = 0.0F;
            return;
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      UiTheme.drawPanel(5, 5, this.previewWidth, this.height - 35, UiTheme.BG_INPUT, UiTheme.BORDER_SUBTLE);
      UiTheme.drawPanel(this.pnel() + 3, 5, this.panelWidth - 8, this.height - 10, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.drawString(this.fontRendererObj, "WORLD TERRAFORMER", 11, 11, UiTheme.TEXT_PRIMARY);
      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.candidate != null ? "Кандидат" : "Поточна схема", this.previewWidth - 12),
         11,
         23,
         UiTheme.TEXT_MUTED
      );
      StudioDocument studioDocument = this.candidate == null ? this.source : this.candidate;
      this.viewport.cutAxis = this.section ? 1 : 0;
      this.viewport.cutPlane = studioDocument.getWidth() / 2;
      this.viewport.render(studioDocument, 7, 35, this.previewWidth - 4, this.height - 117);
      if (this.sculpt) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj.trimStringToWidth("Будівлі з природних блоків", this.previewWidth - 12),
            11,
            this.height - 79,
            UiTheme.ACCENT_AMBER
         );
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj.trimStringToWidth("теж можуть змінитися!", this.previewWidth - 12),
            11,
            this.height - 68,
            UiTheme.ACCENT_AMBER
         );
      } else if (this.fluid) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj.trimStringToWidth("Рідина: може не будуватися", this.previewWidth - 12),
            11,
            this.height - 79,
            UiTheme.ACCENT_AMBER
         );
         this.drawString(
            this.fontRendererObj, this.fontRendererObj.trimStringToWidth("автопринтером", this.previewWidth - 12), 11, this.height - 68, UiTheme.ACCENT_AMBER
         );
      }

      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.status == null ? "" : this.status, this.previewWidth - 12),
         11,
         this.height - 57,
         UiTheme.ACCENT_AMBER
      );
      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.sculpt ? "Редагування лише виділення" : "Застосування замінить схему", this.previewWidth - 12),
         11,
         this.height - 45,
         UiTheme.TEXT_MUTED
      );
      int index3 = this.pnel() + 10;
      this.drawString(this.fontRendererObj, "ТЕРАФОРМУВАННЯ", index3, 12, UiTheme.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         this.fontRendererObj
            .trimStringToWidth(this.sculpt ? Terraformer.Edit.values()[this.edit].label : Terraformer.Shape.values()[this.shape].label, this.panelWidth - 62),
         this.pnel() + this.panelWidth / 2,
         54,
         UiTheme.TEXT_PRIMARY
      );
      this.drawString(this.fontRendererObj, this.sculpt ? "Розміри — з виділення" : "X / Y / Z", index3, 94, UiTheme.TEXT_DIM);
      this.drawString(this.fontRendererObj, "Seed / сила", index3, 121, UiTheme.TEXT_DIM);
      this.drawString(this.fontRendererObj, "Висота води / крок терас", index3, 149, UiTheme.TEXT_DIM);

      for (GuiTextField guiTextField : this.fields) {
         DarkPurpleStyle.field(guiTextField);
      }

      super.drawScreen(index, index2, scale);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      GuiTextField[] fields2 = this.fields;
      super.mouseClicked(index, index2, index3);
      if (this.mc.currentScreen == this) {
         if (fields2 == this.fields) {
            for (GuiTextField guiTextField : this.fields) {
               guiTextField.mouseClicked(index, index2, index3);
            }
         }

         if (index < this.previewWidth && index2 >= 35 && index2 < this.height - 82) {
            this.dragging = true;
            this.lastX = index;
            this.lastY = index2;
         }
      }
   }

   protected void mouseClickMove(int index, int index2, int index3, long time) {
      if (this.dragging) {
         this.viewport.yaw = this.viewport.yaw + (index - this.lastX);
         this.viewport.pitch = Math.max(-89.0F, Math.min(89.0F, this.viewport.pitch + (index2 - this.lastY) * 0.65F));
         this.lastX = index;
         this.lastY = index2;
      }
   }

   protected void mouseMovedOrUp(int index, int index2, int index3) {
      super.mouseMovedOrUp(index, index2, index3);
      this.dragging = false;
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         this.viewport.zoom = Math.max(0.1F, Math.min(5.0F, this.viewport.zoom * (eventDWheel > 0 ? 1.12F : 0.89F)));
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (index == 28) {
         this.preview();
      } else {
         for (GuiTextField guiTextField : this.fields) {
            if (guiTextField.textboxKeyTyped(ch, index)) {
               this.invalidate();

               for (Object object : this.buttonList) {
                  if (object instanceof GuiButton && ((GuiButton)object).id == 8) {
                     ((GuiButton)object).enabled = false;
                  }
               }

               return;
            }
         }
      }
   }

   public void updateScreen() {
      for (GuiTextField guiTextField : this.fields) {
         guiTextField.updateCursorCounter();
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
