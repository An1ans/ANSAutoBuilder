package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.aistudio.core.Scenes;
import com.ans.aistudio.core.StudioDocument;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

final class NewProjectScreen extends GuiScreen {
   private final GuiAnsStudio parent;
   private final GuiTextField[] inputs = new GuiTextField[4];
   private final String[] defaults = new String[]{"Схема " + (Scenes.get().tabs().size() + 1), "48", "16", "32"};
   private final int[][] presets = new int[][]{{16, 16, 16}, {48, 16, 32}, {64, 32, 64}};
   private int left;
   private int top;
   private int selected;
   private String message = "Відкриється в новій вкладці, поточна лишиться";

   NewProjectScreen(GuiAnsStudio guiAnsStudio) {
      this.parent = guiAnsStudio;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.left = (this.width - 286) / 2;
      this.top = (this.height - 192) / 2;

      for (int index = 0; index < 4; index++) {
         String text = this.inputs[index] == null ? this.defaults[index] : this.inputs[index].getText();
         this.inputs[index] = new GuiTextField(
            this.fontRendererObj, this.left + 14 + (index == 0 ? 0 : (index - 1) * 88), this.top + (index == 0 ? 41 : 81), index == 0 ? 258 : 82, 18
         );
         this.inputs[index].setMaxStringLength(index == 0 ? 64 : 3);
         this.inputs[index].setText(text);
      }

      this.focus(this.selected);

      for (int index2 = 0; index2 < 3; index2++) {
         int[] intArray = this.presets[index2];
         this.buttonList
            .add(
               new UiTheme.FlatButton(
                  10 + index2, this.left + 14 + index2 * 88, this.top + 106, 82, 17, intArray[0] + "×" + intArray[1] + "×" + intArray[2], UiTheme.ACCENT_CYAN
               )
            );
      }

      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(1, this.left + 145, this.top + 156, 127, 22, "Створити", UiTheme.ACCENT_CYAN);
      flatButton.kind = 3;
      this.buttonList.add(flatButton);
      this.buttonList.add(new UiTheme.FlatButton(2, this.left + 14, this.top + 156, 125, 22, "Скасувати", UiTheme.ACCENT_RED));
   }

   private void focus(int index) {
      this.selected = index;

      for (int index2 = 0; index2 < 4; index2++) {
         this.inputs[index2].setFocused(index2 == index);
      }

      this.inputs[index].setCursorPositionEnd();
      this.inputs[index].setSelectionPos(0);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (this.mc.currentScreen == this && index2 <= this.top + 102) {
         for (int index4 = 0; index4 < 4; index4++) {
            this.inputs[index4].mouseClicked(index, index2, index3);
            if (this.inputs[index4].isFocused()) {
               this.selected = index4;
            }
         }
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (index == 15) {
         this.focus((this.selected + (isShiftKeyDown() ? 3 : 1)) % 4);
      } else if (index == 28) {
         this.create();
      } else {
         this.inputs[this.selected].textboxKeyTyped(ch, index);
      }
   }

   private void create() {
      try {
         String trim2 = this.inputs[0].getText().trim();
         if (trim2.isEmpty()) {
            this.message = "Введи назву";
            return;
         }

         StudioDocument studioDocument = new StudioDocument(
            trim2,
            Integer.parseInt(this.inputs[1].getText()),
            Integer.parseInt(this.inputs[2].getText()),
            Integer.parseInt(this.inputs[3].getText())
         );
         this.parent.newProject(studioDocument);
         this.mc.displayGuiScreen(this.parent);
      } catch (IllegalArgumentException illegalArgumentException) {
         this.message = "Осі 1–512, об’єм до 2 097 152 блоків";
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 1) {
         this.create();
      } else if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         for (int index = 1; index < 4; index++) {
            this.inputs[index].setText("" + this.presets[guiButton.id - 10][index - 1]);
         }
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      UiTheme.drawPanel(this.left, this.top, 286, 192, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      UiTheme.icon(0, this.left + 14, this.top + 10, UiTheme.ACCENT_CYAN);
      this.drawString(this.fontRendererObj, "НОВА СХЕМА", this.left + 34, this.top + 12, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "Назва", this.left + 14, this.top + 29, UiTheme.TEXT_DIM);

      for (int index3 = 0; index3 < 3; index3++) {
         this.drawString(
            this.fontRendererObj, new String[]{"X  Ширина", "Y  Висота", "Z  Довжина"}[index3], this.left + 14 + 88 * index3, this.top + 69, UiTheme.TEXT_DIM
         );
      }

      for (GuiTextField guiTextField : this.inputs) {
         DarkPurpleStyle.field(guiTextField);
      }

      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.message, 258), this.left + 14, this.top + 134, UiTheme.ACCENT_AMBER);
      super.drawScreen(index, index2, scale);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
