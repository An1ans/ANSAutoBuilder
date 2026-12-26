package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.config.ModConfig;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

@SideOnly(Side.CLIENT)
public class GuiSettings extends GuiScreen {
   private static final int BTN_MISSING = 2;
   private static final int BTN_WRONG = 3;
   private static final int BTN_EXTRA = 4;
   private static final int BTN_CORRECT = 5;
   private static final int BTN_CLEAR_HL = 6;
   private static final int BTN_KEYBINDS = 7;
   private static final int BTN_DONE = 8;
   private static final int BTN_CORNER = 9;
   private static final String[] CORNERS = {"по центру", "правий кут", "лівий кут"};
   private final GuiScreen parentScreen;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int alphaSliderX;
   private int alphaSliderY;
   private int sliderW;
   private int sliderH;
   private int brightSliderX;
   private int brightSliderY;
   private boolean draggingAlpha = false;
   private boolean draggingBright = false;
   private DarkPurpleStyle.StyledButton btnMissing;
   private DarkPurpleStyle.StyledButton btnWrong;
   private DarkPurpleStyle.StyledButton btnExtra;
   private DarkPurpleStyle.StyledButton btnCorrect;
   private DarkPurpleStyle.StyledButton btnClearHl;
   private DarkPurpleStyle.StyledButton btnCorner;

   public GuiSettings(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(360, this.width - 8);
      this.panelH = Math.min(244, this.height - 4);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.sliderW = this.panelW - 44;
      this.sliderH = 14;
      this.alphaSliderX = this.panelX + 22;
      this.alphaSliderY = this.panelY + 46;
      this.brightSliderX = this.panelX + 22;
      this.brightSliderY = this.panelY + 84;
      int value = (this.panelW - 40) / 2;
      int value2 = this.panelX + 16;
      int value3 = value2 + value + 8;
      this.btnMissing = new DarkPurpleStyle.StyledButton(2, value2, this.panelY + 114, value, 18, "", false);
      this.btnWrong = new DarkPurpleStyle.StyledButton(3, value3, this.panelY + 114, value, 18, "", false);
      this.btnExtra = new DarkPurpleStyle.StyledButton(4, value2, this.panelY + 136, value, 18, "", false);
      this.btnCorrect = new DarkPurpleStyle.StyledButton(5, value3, this.panelY + 136, value, 18, "", false);
      this.btnClearHl = new DarkPurpleStyle.StyledButton(6, value2, this.panelY + 160, this.panelW - 32, 18, "", false);
      this.buttonList.add(this.btnMissing);
      this.buttonList.add(this.btnWrong);
      this.buttonList.add(this.btnExtra);
      this.buttonList.add(this.btnCorrect);
      this.buttonList.add(this.btnClearHl);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(7, value3, this.panelY + 186, value, 20, "Гарячі клавіші", false));
      this.buttonList.add(this.btnCorner = new DarkPurpleStyle.StyledButton(BTN_CORNER, value2, this.panelY + 186, value, 20, "", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(811, value2, this.panelY + this.panelH - 28, this.panelW - 140, 20, "Оформлення", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 116, this.panelY + this.panelH - 28, 100, 20, "Готово", true));
      this.refreshLabels();
   }

   private void refreshLabels() {
      this.btnCorner.displayString = "Схема: §e" + CORNERS[ModConfig.placementCorner];
      this.btnMissing.displayString = "Відсутні (черв.): " + (ModConfig.showMissingRed ? "§aТАК" : "§7НІ");
      this.btnWrong.displayString = "Непр. (жовт.): " + (ModConfig.showWrongYellow ? "§aТАК" : "§7НІ");
      this.btnExtra.displayString = "Зайві (син.): " + (ModConfig.showExtraBlue ? "§aТАК" : "§7НІ");
      this.btnCorrect.displayString = "Правильні (зел.): " + (ModConfig.showCorrectGreen ? "§aТАК" : "§7НІ");
      boolean flag = SchematicEditorState.highlightBlockId >= 0;
      this.btnClearHl.enabled = flag;
      this.btnClearHl.displayString = flag ? "Зняти підсвітку: §b" + SchematicEditorState.highlightBlockName : "Підсвітка матеріалу: немає";
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 811) {
         this.mc.displayGuiScreen(new GuiAppearance(this));
      } else {
         switch (guiButton.id) {
            case 2:
               ModConfig.showMissingRed = !ModConfig.showMissingRed;
               ModConfig.saveHologramSettings();
               this.refreshLabels();
               break;
            case 3:
               ModConfig.showWrongYellow = !ModConfig.showWrongYellow;
               ModConfig.saveHologramSettings();
               this.refreshLabels();
               break;
            case 4:
               ModConfig.showExtraBlue = !ModConfig.showExtraBlue;
               ModConfig.saveHologramSettings();
               this.refreshLabels();
               break;
            case 5:
               ModConfig.showCorrectGreen = !ModConfig.showCorrectGreen;
               ModConfig.saveHologramSettings();
               this.refreshLabels();
               break;
            case 6:
               SchematicEditorState.clearHighlight();
               this.refreshLabels();
               break;
            case 7:
               this.mc.displayGuiScreen(new GuiKeybinds(this));
               break;
            case BTN_CORNER:
               ModConfig.placementCorner = (ModConfig.placementCorner + 1) % CORNERS.length;
               ModConfig.saveHologramSettings();
               this.refreshLabels();
               break;
            case 8:
               this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   private void applyToSchematica() {
      try {
         ConfigurationHandler.enableAlpha = ModConfig.hologramAlpha < 0.99F;
         ConfigurationHandler.alpha = Math.max(0.1F, Math.min(1.0F, ModConfig.hologramAlpha));
         RendererSchematicGlobal.INSTANCE.refresh();
      } catch (Throwable throwable) {
      }
   }

   private void updateAlphaFromMouse(int value) {
      float max2 = Math.max(0.0F, Math.min(1.0F, (float)(value - this.alphaSliderX) / this.sliderW));
      ModConfig.hologramAlpha = 0.1F + max2 * 0.9F;
      this.applyToSchematica();
   }

   private void updateBrightFromMouse(int value) {
      float max2 = Math.max(0.0F, Math.min(1.0F, (float)(value - this.brightSliderX) / this.sliderW));
      ModConfig.highlightBrightness = 0.1F + max2 * 1.9F;
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (value3 == 0) {
         if (value >= this.alphaSliderX && value <= this.alphaSliderX + this.sliderW && value2 >= this.alphaSliderY && value2 <= this.alphaSliderY + this.sliderH) {
            this.draggingAlpha = true;
            this.updateAlphaFromMouse(value);
         } else if (value >= this.brightSliderX
            && value <= this.brightSliderX + this.sliderW
            && value2 >= this.brightSliderY
            && value2 <= this.brightSliderY + this.sliderH) {
            this.draggingBright = true;
            this.updateBrightFromMouse(value);
         }
      }
   }

   protected void mouseClickMove(int value, int value2, int value3, long value4) {
      if (this.draggingAlpha) {
         this.updateAlphaFromMouse(value);
      } else if (this.draggingBright) {
         this.updateBrightFromMouse(value);
      }

      super.mouseClickMove(value, value2, value3, value4);
   }

   protected void mouseMovedOrUp(int value, int value2, int value3) {
      if (value3 == 0 && (this.draggingAlpha || this.draggingBright)) {
         this.draggingAlpha = false;
         this.draggingBright = false;
         this.applyToSchematica();
         ModConfig.saveHologramSettings();
      }

      super.mouseMovedOrUp(value, value2, value3);
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "ANS AutoBuilder · 1.10.1 BETA", this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      String text = String.format("Прозорість голограми: §e%.0f%%", ModConfig.hologramAlpha * 100.0F);
      this.fontRendererObj.drawString(text, this.alphaSliderX, this.alphaSliderY - 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawSlider(this.alphaSliderX, this.alphaSliderY, this.sliderW, this.sliderH, (ModConfig.hologramAlpha - 0.1F) / 0.9F, DarkPurpleStyle.ACCENT_GLOW);
      String text2 = String.format("Яскравість підсвічування позицій: §e%.0f%%", ModConfig.highlightBrightness * 100.0F);
      this.fontRendererObj.drawString(text2, this.brightSliderX, this.brightSliderY - 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawSlider(this.brightSliderX, this.brightSliderY, this.sliderW, this.sliderH, (ModConfig.highlightBrightness - 0.1F) / 1.9F, UiTheme.ACCENT_AMBER);
      super.drawScreen(value, value2, amount);
      if (this.btnCorner.func_146115_a()) {
         String[] tips = {"Схема стає перед вами, ви навпроти середини.", "Ви біля правого кута, схема йде ліворуч.", "Ви біля лівого кута, схема йде праворуч."};
         this.func_146283_a(java.util.Collections.singletonList(tips[ModConfig.placementCorner]), value, value2);
      }
   }

   private void drawSlider(int value, int value2, int value3, int value4, float amount, int value5) {
      amount = Math.max(0.0F, Math.min(1.0F, amount));
      Gui.drawRect(value, value2, value + value3, value2 + value4, DarkPurpleStyle.INSET);
      int value6 = (int)(value3 * amount);
      if (value6 > 0) {
         Gui.drawRect(value, value2, value + value6, value2 + value4, value5);
      }

      Gui.drawRect(value, value2, value + value3, value2 + 1, DarkPurpleStyle.BORDER_PURPLE);
      Gui.drawRect(value, value2 + value4 - 1, value + value3, value2 + value4, DarkPurpleStyle.BORDER_PURPLE);
      int max2 = Math.max(value, Math.min(value + value3 - 4, value + value6 - 2));
      Gui.drawRect(max2, value2 - 1, max2 + 4, value2 + value4 + 1, -1);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
