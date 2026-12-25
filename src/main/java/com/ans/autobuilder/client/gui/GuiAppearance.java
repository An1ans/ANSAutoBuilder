package com.ans.autobuilder.client.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.gui.UiTheme;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public final class GuiAppearance extends GuiScreen {
   private static final int COLUMNS = 4, TILE_H = 17, STEP = 20, H = 228;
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

   /** A theme shown in its own colours. */
   static void drawTheme(int id, int x, int y, int w, int h, boolean over) {
      boolean on = DarkPurpleStyle.theme == id;
      int accent = DarkPurpleStyle.accentOf(id), panel = DarkPurpleStyle.panelOf(id);
      Gui.drawRect(x, y, x + w, y + h, on ? accent : over ? DarkPurpleStyle.mix(panel, accent, 0.6F) : DarkPurpleStyle.mix(panel, accent, 0.25F));
      Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, on || over ? DarkPurpleStyle.mix(panel, accent, 0.16F) : panel);
      Gui.drawRect(x + 1, y + 1, x + 5, y + h - 1, accent);
      DarkPurpleStyle.label((on ? "§l" : "") + DarkPurpleStyle.names[id], x + 6, y, w - 7, h, on ? accent : 0xFFECEAF1);
   }

   private static final class ThemeTile extends GuiButton {
      ThemeTile(int theme, int x, int y, int w) {
         super(10 + theme, x, y, w, TILE_H, DarkPurpleStyle.names[theme]);
      }

      @Override
      public void drawButton(net.minecraft.client.Minecraft mc, int mx, int my) {
         this.field_146123_n = mx >= this.xPosition && my >= this.yPosition && mx < this.xPosition + this.width && my < this.yPosition + this.height;
         drawTheme(this.id - 10, this.xPosition, this.yPosition, this.width, this.height, this.field_146123_n);
      }
   }

   private DarkPurpleStyle.StyledButton button(int id, int column, int row, String text) {
      int width = (this.w - 26) / 2;
      DarkPurpleStyle.StyledButton b = new DarkPurpleStyle.StyledButton(id, this.x + 10 + column * (width + 6), this.y + row, width, 17, text, id == 47);
      this.buttonList.add(b);
      return b;
   }

   private static String state(String name, boolean on) {
      return name + ": " + (on ? "увімк." : "вимк.");
   }

   public void initGui() {
      this.buttonList.clear();
      this.w = Math.min(this.width - 12, 460);
      this.x = (this.width - this.w) / 2;
      this.y = Math.max(5, (this.height - H) / 2);
      int tile = (this.w - 20 - (COLUMNS - 1) * 4) / COLUMNS;

      for (int i = 0; i < DarkPurpleStyle.ORDER.length; i++) {
         this.buttonList.add(new ThemeTile(DarkPurpleStyle.ORDER[i], this.x + 10 + i % COLUMNS * (tile + 4), this.y + 22 + i / COLUMNS * STEP, tile));
      }

      DarkPurpleStyle.StyledButton winter = new DarkPurpleStyle.StyledButton(
         48, this.x + 10 + tile + 4, this.y + 22 + 3 * STEP, 3 * tile + 8, TILE_H, state("Новорічне оздоблення, сніг і гірлянди", DarkPurpleStyle.winter), false
      );
      this.buttonList.add(winter.chosen(DarkPurpleStyle.winter));

      int value = (this.w - 26 - 86) / 2;
      this.accent = new GuiTextField(this.fontRendererObj, this.x + 11, this.y + 118, value - 2, 15);
      this.panel = new GuiTextField(this.fontRendererObj, this.x + 15 + value, this.y + 118, value - 2, 15);
      this.accent.setMaxStringLength(7);
      this.panel.setMaxStringLength(7);
      this.accent.setText(String.format("#%06X", DarkPurpleStyle.customAccent));
      this.panel.setText(String.format("#%06X", DarkPurpleStyle.customPanel));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(40, this.x + this.w - 10 - 88, this.y + 117, 88, 17, "Мої кольори", false));
      this.button(41, 0, 142, "Щільність панелей: " + Math.round(DarkPurpleStyle.opacity * 100.0F / 255.0F) + "%");
      this.button(42, 1, 142, "Масштаб меню: " + DarkPurpleStyle.scalePercent + "%");
      this.button(44, 0, 162, "Профіль: " + DarkPurpleStyle.profile);
      this.button(43, 1, 162, state("FPS і пам’ять", DarkPurpleStyle.telemetry)).chosen(DarkPurpleStyle.telemetry);
      this.button(45, 0, 182, state("Обертання моделей", StudioConfig.spinPreview)).chosen(StudioConfig.spinPreview);
      this.button(46, 1, 182, state("Кеш граней", Viewport3DRenderer.fast)).chosen(Viewport3DRenderer.fast);
      this.button(47, 1, 204, "Назад");
   }

   protected void actionPerformed(GuiButton guiButton) {
      int value = guiButton.id;
      if (value >= 10 && value < 10 + DarkPurpleStyle.names.length) {
         DarkPurpleStyle.select(value - 10);
      } else if (value == 48) {
         DarkPurpleStyle.winter = !DarkPurpleStyle.winter;
      } else if (value == 40) {
         try {
            if (!this.accent.getText().matches("#?[0-9a-fA-F]{6}") || !this.panel.getText().matches("#?[0-9a-fA-F]{6}")) {
               throw new IllegalArgumentException();
            }

            DarkPurpleStyle.customAccent = Integer.parseInt(this.accent.getText().replace("#", ""), 16);
            DarkPurpleStyle.customPanel = Integer.parseInt(this.panel.getText().replace("#", ""), 16);
            DarkPurpleStyle.select(DarkPurpleStyle.CUSTOM);
            this.notice = "";
         } catch (Exception exception) {
            this.notice = "Потрібні кольори формату #RRGGBB";
            return;
         }
      } else if (value == 41) {
         DarkPurpleStyle.opacity = DarkPurpleStyle.opacity >= 240 ? 65 : Math.min(240, DarkPurpleStyle.opacity + 35);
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
      DarkPurpleStyle.dim(this.width, this.height);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, H);
      this.drawString(this.fontRendererObj, "§lОформлення", this.x + 10, this.y + 9, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj.drawString(this.notice.isEmpty() ? "Акцент" : this.notice, this.x + 10, this.y + 106, this.notice.isEmpty() ? DarkPurpleStyle.TEXT_MUTED : UiTheme.ACCENT_RED);
      if (this.notice.isEmpty()) this.fontRendererObj.drawString("Фон", this.panel.xPosition - 1, this.y + 106, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.accent);
      DarkPurpleStyle.field(this.panel);
      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
