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
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(var1, var2, var3, var4, var1<40?15:17, var5, var6));
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.w = Math.min(this.field_146294_l - 12, 460);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = Math.max(4, (this.field_146295_m - 221) / 2);
      int var1 = (this.w - 18) / 2;

      for (int var2 = 0; var2 < DarkPurpleStyle.names.length; var2++) {
         this.button(
            10 + var2, this.x + 6 + var2 % 2 * (var1 + 6), this.y + 16 + 15 * (var2 / 2), var1, DarkPurpleStyle.names[var2], DarkPurpleStyle.theme == var2
         );
      }

      this.accent = new GuiTextField(this.field_146289_q, this.x + 6, this.y + 122, var1, 16);
      this.panel = new GuiTextField(this.field_146289_q, this.x + 12 + var1, this.y + 122, var1, 16);
      this.accent.func_146203_f(7);
      this.panel.func_146203_f(7);
      this.accent.func_146180_a(String.format("#%06X", DarkPurpleStyle.customAccent));
      this.panel.func_146180_a(String.format("#%06X", DarkPurpleStyle.customPanel));
      this.button(40, this.x + 6, this.y + 140, var1, "Застосувати кольори", false);
      this.button(41, this.x + 12 + var1, this.y + 140, var1, "Панелі " + Math.round(DarkPurpleStyle.opacity * 100.0F / 255.0F) + "%  ·  ↻", false);
      this.button(42, this.x + 6, this.y + 158, var1, "Масштаб " + DarkPurpleStyle.scalePercent + "%  ·  ↻", false);
      this.button(43, this.x + 12 + var1, this.y + 158, var1, "FPS / RAM " + (DarkPurpleStyle.telemetry ? "ON" : "OFF"), DarkPurpleStyle.telemetry);
      this.button(44, this.x + 6, this.y + 176, var1, "Профіль · " + DarkPurpleStyle.profile, false);
      this.button(45, this.x + 12 + var1, this.y + 176, var1, "Обертання " + (StudioConfig.spinPreview ? "ON" : "OFF"), StudioConfig.spinPreview);
      this.button(46, this.x + 6, this.y + 194, var1, "Кеш граней " + (Viewport3DRenderer.fast ? "ON" : "OFF"), Viewport3DRenderer.fast);
      this.button(47, this.x + 12 + var1, this.y + 194, var1, "Назад", true);
   }

   protected void func_146284_a(GuiButton var1) {
      int var2 = var1.field_146127_k;
      if (var2 >= 10 && var2 < 10 + DarkPurpleStyle.names.length) {
         DarkPurpleStyle.select(var2 - 10);
      } else if (var2 == 40) {
         try {
            if (!this.accent.func_146179_b().matches("#?[0-9a-fA-F]{6}") || !this.panel.func_146179_b().matches("#?[0-9a-fA-F]{6}")) {
               throw new IllegalArgumentException();
            }

            DarkPurpleStyle.customAccent = Integer.parseInt(this.accent.func_146179_b().replace("#", ""), 16);
            DarkPurpleStyle.customPanel = Integer.parseInt(this.panel.func_146179_b().replace("#", ""), 16);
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
         this.field_146297_k.func_147108_a(this.parent);
         return;
      }

      DarkPurpleStyle.save();
      this.func_73866_w_();
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      this.accent.func_146192_a(var1, var2, var3);
      this.panel.func_146192_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (!this.accent.func_146201_a(var1, var2) && !this.panel.func_146201_a(var1, var2)) {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, 1947209750);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 218);
      this.func_73731_b(this.field_146289_q, "ANS · Оформлення та продуктивність", this.x + 7, this.y + 5, -1906448);
      this.func_73731_b(this.field_146289_q, this.notice.isEmpty() ? "Акцент / #RRGGBB" : this.notice, this.x + 6, this.y + 112, -7035976);
      this.func_73731_b(this.field_146289_q, "Фон", this.x + this.w / 2 + 3, this.y + 112, -7035976);
      this.accent.func_146194_f();
      this.panel.func_146194_f();
      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
      return false;
   }
}
