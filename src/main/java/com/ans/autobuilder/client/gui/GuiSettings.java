package com.ans.autobuilder.client.gui;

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

   public GuiSettings(GuiScreen var1) {
      this.parentScreen = var1;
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
      int var1 = (this.panelW - 40) / 2;
      int var2 = this.panelX + 16;
      int var3 = var2 + var1 + 8;
      this.btnMissing = new DarkPurpleStyle.StyledButton(2, var2, this.panelY + 114, var1, 18, "", false);
      this.btnWrong = new DarkPurpleStyle.StyledButton(3, var3, this.panelY + 114, var1, 18, "", false);
      this.btnExtra = new DarkPurpleStyle.StyledButton(4, var2, this.panelY + 136, var1, 18, "", false);
      this.btnCorrect = new DarkPurpleStyle.StyledButton(5, var3, this.panelY + 136, var1, 18, "", false);
      this.btnClearHl = new DarkPurpleStyle.StyledButton(6, var2, this.panelY + 160, this.panelW - 32, 18, "", false);
      this.buttonList.add(this.btnMissing);
      this.buttonList.add(this.btnWrong);
      this.buttonList.add(this.btnExtra);
      this.buttonList.add(this.btnCorrect);
      this.buttonList.add(this.btnClearHl);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(7, var2, this.panelY + 186, this.panelW - 32, 20, "⌨ Гарячі клавіші...", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(811, var2, this.panelY + this.panelH - 28, this.panelW - 140, 20, "Оформлення", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 116, this.panelY + this.panelH - 28, 100, 20, "Готово", true));
      this.refreshLabels();
   }

   private void refreshLabels() {
      this.btnMissing.displayString = "Відсутні (черв.): " + (ModConfig.showMissingRed ? "§aТАК" : "§7НІ");
      this.btnWrong.displayString = "Непр. (жовт.): " + (ModConfig.showWrongYellow ? "§aТАК" : "§7НІ");
      this.btnExtra.displayString = "Зайві (син.): " + (ModConfig.showExtraBlue ? "§aТАК" : "§7НІ");
      this.btnCorrect.displayString = "Правильні (зел.): " + (ModConfig.showCorrectGreen ? "§aТАК" : "§7НІ");
      boolean var1 = SchematicEditorState.highlightBlockId >= 0;
      this.btnClearHl.enabled = var1;
      this.btnClearHl.displayString = var1 ? "Зняти підсвітку: §b" + SchematicEditorState.highlightBlockName : "Підсвітка матеріалу: немає";
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 811) {
         this.mc.displayGuiScreen(new GuiAppearance(this));
      } else {
         switch (var1.id) {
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
      } catch (Throwable var2) {
      }
   }

   private void updateAlphaFromMouse(int var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, (float)(var1 - this.alphaSliderX) / this.sliderW));
      ModConfig.hologramAlpha = 0.1F + var2 * 0.9F;
      this.applyToSchematica();
   }

   private void updateBrightFromMouse(int var1) {
      float var2 = Math.max(0.0F, Math.min(1.0F, (float)(var1 - this.brightSliderX) / this.sliderW));
      ModConfig.highlightBrightness = 0.1F + var2 * 1.9F;
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (var3 == 0) {
         if (var1 >= this.alphaSliderX && var1 <= this.alphaSliderX + this.sliderW && var2 >= this.alphaSliderY && var2 <= this.alphaSliderY + this.sliderH) {
            this.draggingAlpha = true;
            this.updateAlphaFromMouse(var1);
         } else if (var1 >= this.brightSliderX
            && var1 <= this.brightSliderX + this.sliderW
            && var2 >= this.brightSliderY
            && var2 <= this.brightSliderY + this.sliderH) {
            this.draggingBright = true;
            this.updateBrightFromMouse(var1);
         }
      }
   }

   protected void mouseClickMove(int var1, int var2, int var3, long var4) {
      if (this.draggingAlpha) {
         this.updateAlphaFromMouse(var1);
      } else if (this.draggingBright) {
         this.updateBrightFromMouse(var1);
      }

      super.mouseClickMove(var1, var2, var3, var4);
   }

   protected void mouseMovedOrUp(int var1, int var2, int var3) {
      if (var3 == 0 && (this.draggingAlpha || this.draggingBright)) {
         this.draggingAlpha = false;
         this.draggingBright = false;
         this.applyToSchematica();
         ModConfig.saveHologramSettings();
      }

      super.mouseMovedOrUp(var1, var2, var3);
   }

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "ANS AutoBuilder · 5.3.0 BETA", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      String var4 = String.format("Прозорість голограми: §e%.0f%%", ModConfig.hologramAlpha * 100.0F);
      this.fontRendererObj.drawString(var4, this.alphaSliderX, this.alphaSliderY - 12, -1906448);
      this.drawSlider(this.alphaSliderX, this.alphaSliderY, this.sliderW, this.sliderH, (ModConfig.hologramAlpha - 0.1F) / 0.9F, DarkPurpleStyle.ACCENT_GLOW);
      String var5 = String.format("Яскравість підсвічування позицій: §e%.0f%%", ModConfig.highlightBrightness * 100.0F);
      this.fontRendererObj.drawString(var5, this.brightSliderX, this.brightSliderY - 12, -1906448);
      this.drawSlider(this.brightSliderX, this.brightSliderY, this.sliderW, this.sliderH, (ModConfig.highlightBrightness - 0.1F) / 1.9F, -1722293);
      super.drawScreen(var1, var2, var3);
   }

   private void drawSlider(int var1, int var2, int var3, int var4, float var5, int var6) {
      var5 = Math.max(0.0F, Math.min(1.0F, var5));
      Gui.drawRect(var1, var2, var1 + var3, var2 + var4, -871231716);
      int var7 = (int)(var3 * var5);
      if (var7 > 0) {
         Gui.drawRect(var1, var2, var1 + var7, var2 + var4, var6);
      }

      Gui.drawRect(var1, var2, var1 + var3, var2 + 1, DarkPurpleStyle.BORDER_PURPLE);
      Gui.drawRect(var1, var2 + var4 - 1, var1 + var3, var2 + var4, DarkPurpleStyle.BORDER_PURPLE);
      int var8 = Math.max(var1, Math.min(var1 + var3 - 4, var1 + var7 - 2));
      Gui.drawRect(var8, var2 - 1, var8 + 4, var2 + var4 + 1, -1);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
