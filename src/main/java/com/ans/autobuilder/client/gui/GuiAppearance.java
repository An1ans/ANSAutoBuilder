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

   GuiAppearance(GuiScreen var1) {
      this.parent = var1;
   }

   public static GuiScreen open(GuiScreen var0) {
      return new GuiAppearance(var0);
   }

   private void button(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      this.buttonList.add(new DarkPurpleStyle.StyledButton(var1, var2, var3, var4, var1<40?15:17, var5, var6));
   }

   public void initGui() {
      this.buttonList.clear();
      this.w = Math.min(this.width - 12, 460);
      this.x = (this.width - this.w) / 2;
      this.y = Math.max(4, (this.height - 221) / 2);
      int var1 = (this.w - 18) / 2;

      for (int var2 = 0; var2 < DarkPurpleStyle.names.length; var2++) {
         this.button(
            10 + var2, this.x + 6 + var2 % 2 * (var1 + 6), this.y + 16 + 15 * (var2 / 2), var1, DarkPurpleStyle.names[var2], DarkPurpleStyle.theme == var2
         );
      }

      this.accent = new GuiTextField(this.fontRendererObj, this.x + 6, this.y + 122, var1, 16);
      this.panel = new GuiTextField(this.fontRendererObj, this.x + 12 + var1, this.y + 122, var1, 16);
      this.accent.setMaxStringLength(7);
      this.panel.setMaxStringLength(7);
      this.accent.setText(String.format("#%06X", DarkPurpleStyle.customAccent));
      this.panel.setText(String.format("#%06X", DarkPurpleStyle.customPanel));
      this.button(40, this.x + 6, this.y + 140, var1, "Застосувати кольори", false);
      this.button(41, this.x + 12 + var1, this.y + 140, var1, "Панелі " + Math.round(DarkPurpleStyle.opacity * 100.0F / 255.0F) + "%  ·  ↻", false);
      this.button(42, this.x + 6, this.y + 158, var1, "Масштаб " + DarkPurpleStyle.scalePercent + "%  ·  ↻", false);
      this.button(43, this.x + 12 + var1, this.y + 158, var1, "FPS / RAM " + (DarkPurpleStyle.telemetry ? "ON" : "OFF"), DarkPurpleStyle.telemetry);
      this.button(44, this.x + 6, this.y + 176, var1, "Профіль · " + DarkPurpleStyle.profile, false);
      this.button(45, this.x + 12 + var1, this.y + 176, var1, "Обертання " + (StudioConfig.spinPreview ? "ON" : "OFF"), StudioConfig.spinPreview);
      this.button(46, this.x + 6, this.y + 194, var1, "Кеш граней " + (Viewport3DRenderer.fast ? "ON" : "OFF"), Viewport3DRenderer.fast);
      this.button(47, this.x + 12 + var1, this.y + 194, var1, "Назад", true);
   }

   protected void actionPerformed(GuiButton var1) {
      int var2 = var1.id;
      if (var2 >= 10 && var2 < 10 + DarkPurpleStyle.names.length) {
         DarkPurpleStyle.select(var2 - 10);
      } else if (var2 == 40) {
         try {
            if (!this.accent.getText().matches("#?[0-9a-fA-F]{6}") || !this.panel.getText().matches("#?[0-9a-fA-F]{6}")) {
               throw new IllegalArgumentException();
            }

            DarkPurpleStyle.customAccent = Integer.parseInt(this.accent.getText().replace("#", ""), 16);
            DarkPurpleStyle.customPanel = Integer.parseInt(this.panel.getText().replace("#", ""), 16);
            DarkPurpleStyle.select(DarkPurpleStyle.names.length - 1);
            this.notice = "";
         } catch (Exception var4) {
            this.notice = "Потрібні кольори формату #RRGGBB";
            return;
         }
      } else if (var2 == 41) {
         DarkPurpleStyle.opacity = DarkPurpleStyle.opacity >= 205 ? 65 : Math.min(230, DarkPurpleStyle.opacity + 35);
      } else if (var2 == 42) {
         DarkPurpleStyle.scalePercent = DarkPurpleStyle.scalePercent >= 100 ? 65 : Math.min(100, DarkPurpleStyle.scalePercent + 9);
      } else if (var2 == 43) {
         DarkPurpleStyle.telemetry = !DarkPurpleStyle.telemetry;
      } else if (var2 == 44) {
         DarkPurpleStyle.profile = DarkPurpleStyle.profile.equals("Збалансований")
            ? "Економний"
            : (DarkPurpleStyle.profile.equals("Економний") ? "Потужний" : "Збалансований");
         StudioConfig.spinPreview = !DarkPurpleStyle.profile.equals("Економний");
         Viewport3DRenderer.fast = true;
         StudioConfig.sync(true);
      } else if (var2 == 45) {
         StudioConfig.spinPreview = !StudioConfig.spinPreview;
         StudioConfig.sync(true);
      } else if (var2 == 46) {
         Viewport3DRenderer.fast = !Viewport3DRenderer.fast;
      } else if (var2 == 47) {
         this.mc.displayGuiScreen(this.parent);
         return;
      }

      DarkPurpleStyle.save();
      this.initGui();
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      this.accent.mouseClicked(var1, var2, var3);
      this.panel.mouseClicked(var1, var2, var3);
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (!this.accent.textboxKeyTyped(var1, var2) && !this.panel.textboxKeyTyped(var1, var2)) {
         super.keyTyped(var1, var2);
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, 1947209750);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 218);
      this.drawString(this.fontRendererObj, "ANS · Оформлення та продуктивність", this.x + 7, this.y + 5, -1906448);
      this.drawString(this.fontRendererObj, this.notice.isEmpty() ? "Акцент / #RRGGBB" : this.notice, this.x + 6, this.y + 112, -7035976);
      this.drawString(this.fontRendererObj, "Фон", this.x + this.w / 2 + 3, this.y + 112, -7035976);
      this.accent.drawTextBox();
      this.panel.drawTextBox();
      super.drawScreen(var1, var2, var3);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
