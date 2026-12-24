package com.ans.autobuilder.client.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.editor.Viewport3DRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public final class GuiAppearance extends GuiScreen {
   private final GuiScreen parent;
   private GuiTextField accent;
   private GuiTextField panel;
   private int x;
   private int y;
   private int w;
   private String notice = "";

   GuiAppearance(GuiScreen guiScreen) {
      this.parent = guiScreen;
   }

   public static GuiScreen open(GuiScreen guiScreen) {
      return new GuiAppearance(guiScreen);
   }

   private void button(int value, int value2, int value3, int value4, String text, boolean flag) {
      this.buttonList.add(new DarkPurpleStyle.StyledButton(value, value2, value3, value4, value<40?15:17, text, flag));
   }

   public void initGui() {
      this.buttonList.clear();
      this.w = Math.min(this.width - 12, 460);
      this.x = (this.width - this.w) / 2;
      this.y = Math.max(4, (this.height - 221) / 2);
      int value = (this.w - 18) / 2;

      for (int index = 0; index < DarkPurpleStyle.names.length; index++) {
         this.button(
            10 + index, this.x + 6 + index % 2 * (value + 6), this.y + 16 + 15 * (index / 2), value, DarkPurpleStyle.names[index], DarkPurpleStyle.theme == index
         );
      }

      this.accent = new GuiTextField(this.fontRendererObj, this.x + 6, this.y + 122, value, 16);
      this.panel = new GuiTextField(this.fontRendererObj, this.x + 12 + value, this.y + 122, value, 16);
      this.accent.setMaxStringLength(7);
      this.panel.setMaxStringLength(7);
      this.accent.setText(String.format("#%06X", DarkPurpleStyle.customAccent));
      this.panel.setText(String.format("#%06X", DarkPurpleStyle.customPanel));
      this.button(40, this.x + 6, this.y + 140, value, "Застосувати кольори", false);
      this.button(41, this.x + 12 + value, this.y + 140, value, "Панелі " + Math.round(DarkPurpleStyle.opacity * 100.0F / 255.0F) + "%  ·  ↻", false);
      this.button(42, this.x + 6, this.y + 158, value, "Масштаб " + DarkPurpleStyle.scalePercent + "%  ·  ↻", false);
      this.button(43, this.x + 12 + value, this.y + 158, value, "FPS / RAM " + (DarkPurpleStyle.telemetry ? "ON" : "OFF"), DarkPurpleStyle.telemetry);
      this.button(44, this.x + 6, this.y + 176, value, "Профіль · " + DarkPurpleStyle.profile, false);
      this.button(45, this.x + 12 + value, this.y + 176, value, "Обертання " + (StudioConfig.spinPreview ? "ON" : "OFF"), StudioConfig.spinPreview);
      this.button(46, this.x + 6, this.y + 194, value, "Кеш граней " + (Viewport3DRenderer.fast ? "ON" : "OFF"), Viewport3DRenderer.fast);
      this.button(47, this.x + 12 + value, this.y + 194, value, "Назад", true);
   }

   protected void actionPerformed(GuiButton guiButton) {
      int value = guiButton.id;
      if (value >= 10 && value < 10 + DarkPurpleStyle.names.length) {
         DarkPurpleStyle.select(value - 10);
      } else if (value == 40) {
         try {
            if (!this.accent.getText().matches("#?[0-9a-fA-F]{6}") || !this.panel.getText().matches("#?[0-9a-fA-F]{6}")) {
               throw new IllegalArgumentException();
            }

            DarkPurpleStyle.customAccent = Integer.parseInt(this.accent.getText().replace("#", ""), 16);
            DarkPurpleStyle.customPanel = Integer.parseInt(this.panel.getText().replace("#", ""), 16);
            DarkPurpleStyle.select(DarkPurpleStyle.names.length - 1);
            this.notice = "";
         } catch (Exception exception) {
            this.notice = "Потрібні кольори формату #RRGGBB";
            return;
         }
      } else if (value == 41) {
         DarkPurpleStyle.opacity = DarkPurpleStyle.opacity >= 205 ? 65 : Math.min(230, DarkPurpleStyle.opacity + 35);
      } else if (value == 42) {
         DarkPurpleStyle.scalePercent = DarkPurpleStyle.scalePercent >= 100 ? 65 : Math.min(100, DarkPurpleStyle.scalePercent + 9);
      } else if (value == 43) {
         DarkPurpleStyle.telemetry = !DarkPurpleStyle.telemetry;
      } else if (value == 44) {
         DarkPurpleStyle.profile = DarkPurpleStyle.profile.equals("Збалансований")
            ? "Економний"
            : (DarkPurpleStyle.profile.equals("Економний") ? "Потужний" : "Збалансований");
         StudioConfig.spinPreview = !DarkPurpleStyle.profile.equals("Економний");
         Viewport3DRenderer.fast = true;
         StudioConfig.sync(true);
      } else if (value == 45) {
         StudioConfig.spinPreview = !StudioConfig.spinPreview;
         StudioConfig.sync(true);
      } else if (value == 46) {
         Viewport3DRenderer.fast = !Viewport3DRenderer.fast;
      } else if (value == 47) {
         this.mc.displayGuiScreen(this.parent);
         return;
      }

      DarkPurpleStyle.save();
      this.initGui();
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      this.accent.mouseClicked(value, value2, value3);
      this.panel.mouseClicked(value, value2, value3);
   }

   protected void keyTyped(char character, int value) {
      if (value == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (!this.accent.textboxKeyTyped(character, value) && !this.panel.textboxKeyTyped(character, value)) {
         super.keyTyped(character, value);
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      drawRect(0, 0, this.width, this.height, 1947209750);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 218);
      this.drawString(this.fontRendererObj, "ANS · Оформлення та продуктивність", this.x + 7, this.y + 5, -1906448);
      this.drawString(this.fontRendererObj, this.notice.isEmpty() ? "Акцент / #RRGGBB" : this.notice, this.x + 6, this.y + 112, -7035976);
      this.drawString(this.fontRendererObj, "Фон", this.x + this.w / 2 + 3, this.y + 112, -7035976);
      this.accent.drawTextBox();
      this.panel.drawTextBox();
      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
