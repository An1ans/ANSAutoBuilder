package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

final class NewProjectScreen extends GuiScreen {
   private final GuiAnsStudio parent;
   private final GuiTextField[] inputs = new GuiTextField[4];
   private final String[] defaults = new String[]{"Проєкт", "48", "16", "32"};
   private final int[][] presets = new int[][]{{16, 16, 16}, {48, 16, 32}, {64, 32, 64}};
   private int left;
   private int top;
   private int selected;
   private String message = "Попередню схему можна повернути через Ctrl+Z";

   NewProjectScreen(GuiAnsStudio var1) {
      this.parent = var1;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.left = (this.width - 286) / 2;
      this.top = (this.height - 192) / 2;

      for (int var1 = 0; var1 < 4; var1++) {
         String var2 = this.inputs[var1] == null ? this.defaults[var1] : this.inputs[var1].getText();
         this.inputs[var1] = new GuiTextField(
            this.fontRendererObj, this.left + 14 + (var1 == 0 ? 0 : (var1 - 1) * 88), this.top + (var1 == 0 ? 41 : 81), var1 == 0 ? 258 : 82, 18
         );
         this.inputs[var1].setMaxStringLength(var1 == 0 ? 64 : 3);
         this.inputs[var1].setText(var2);
      }

      this.focus(this.selected);

      for (int var3 = 0; var3 < 3; var3++) {
         int[] var5 = this.presets[var3];
         this.buttonList
            .add(
               new UiTheme.FlatButton(
                  10 + var3, this.left + 14 + var3 * 88, this.top + 106, 82, 17, var5[0] + "×" + var5[1] + "×" + var5[2], UiTheme.ACCENT_CYAN
               )
            );
      }

      UiTheme.FlatButton var4 = new UiTheme.FlatButton(1, this.left + 145, this.top + 156, 127, 22, "Створити", UiTheme.ACCENT_CYAN);
      var4.kind = 3;
      this.buttonList.add(var4);
      this.buttonList.add(new UiTheme.FlatButton(2, this.left + 14, this.top + 156, 125, 22, "Скасувати", UiTheme.ACCENT_RED));
   }

   private void focus(int var1) {
      this.selected = var1;

      for (int var2 = 0; var2 < 4; var2++) {
         this.inputs[var2].setFocused(var2 == var1);
      }

      this.inputs[var1].setCursorPositionEnd();
      this.inputs[var1].setSelectionPos(0);
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.mc.currentScreen == this && var2 <= this.top + 102) {
         for (int var4 = 0; var4 < 4; var4++) {
            this.inputs[var4].mouseClicked(var1, var2, var3);
            if (this.inputs[var4].isFocused()) {
               this.selected = var4;
            }
         }
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (var2 == 15) {
         this.focus((this.selected + (isShiftKeyDown() ? 3 : 1)) % 4);
      } else if (var2 == 28) {
         this.create();
      } else {
         this.inputs[this.selected].textboxKeyTyped(var1, var2);
      }
   }

   private void create() {
      try {
         String var1 = this.inputs[0].getText().trim();
         if (var1.isEmpty()) {
            this.message = "Введи назву";
            return;
         }

         StudioDocument var2 = new StudioDocument(
            var1,
            Integer.parseInt(this.inputs[1].getText()),
            Integer.parseInt(this.inputs[2].getText()),
            Integer.parseInt(this.inputs[3].getText())
         );
         this.parent.newProject(var2);
         this.mc.displayGuiScreen(this.parent);
      } catch (IllegalArgumentException var3) {
         this.message = "Осі 1–512, об’єм до 2 097 152 блоків";
      }
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 1) {
         this.create();
      } else if (var1.id == 2) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         for (int var2 = 1; var2 < 4; var2++) {
            this.inputs[var2].setText("" + this.presets[var1.id - 10][var2 - 1]);
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, UiTheme.BG_BACKDROP);
      UiTheme.drawPanel(this.left, this.top, 286, 192, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      UiTheme.icon(0, this.left + 14, this.top + 10, UiTheme.ACCENT_CYAN);
      this.drawString(this.fontRendererObj, "НОВА СХЕМА", this.left + 34, this.top + 12, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "Назва", this.left + 14, this.top + 29, UiTheme.TEXT_DIM);

      for (int var4 = 0; var4 < 3; var4++) {
         this.drawString(
            this.fontRendererObj, new String[]{"X  Ширина", "Y  Висота", "Z  Довжина"}[var4], this.left + 14 + 88 * var4, this.top + 69, UiTheme.TEXT_DIM
         );
      }

      for (GuiTextField var7 : this.inputs) {
         var7.drawTextBox();
      }

      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.message, 258), this.left + 14, this.top + 134, UiTheme.ACCENT_AMBER);
      super.drawScreen(var1, var2, var3);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
