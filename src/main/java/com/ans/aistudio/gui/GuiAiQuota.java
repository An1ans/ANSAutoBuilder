package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiQuota;
import com.ans.aistudio.ai.AiService;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public final class GuiAiQuota extends GuiScreen {
   private final GuiScreen parent;
   private GuiTextField requests;
   private GuiTextField units;
   private int x;
   private int y;
   private int w;
   private int h;
   private String notice = "";
   private String status = "";
   private long refreshed;

   public GuiAiQuota(GuiScreen guiScreen) {
      this.parent = guiScreen;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.w = Math.min(392, this.width - 12);
      this.h = Math.min(230, this.height - 8);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      int index = (this.w - 22) / 2;
      this.requests = new GuiTextField(this.fontRendererObj, this.x + 8, this.y + 90, index, 16);
      this.units = new GuiTextField(this.fontRendererObj, this.x + 14 + index, this.y + 90, index, 16);
      this.requests.setMaxStringLength(9);
      this.units.setMaxStringLength(9);
      this.requests.setText(Integer.toString(StudioConfig.aiQuotaDailyRequests));
      this.units.setText(Integer.toString(StudioConfig.aiQuotaDailyInputUnits));
      this.rebuild();
   }

   private void btn(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, 17, text, UiTheme.ACCENT_CYAN);
      flatButton.active = flag;
      if (text.equals("Зберегти бюджет")) flatButton.kind = 3;
      this.buttonList.add(flatButton);
   }

   private void rebuild() {
      this.buttonList.clear();
      int index = (this.w - 22) / 2;
      this.btn(1, this.x + 8, this.y + 23, index, "Кеш: " + this.on(StudioConfig.aiQuotaCache), StudioConfig.aiQuotaCache);
      this.btn(2, this.x + 14 + index, this.y + 23, index, "Пауза API: " + this.on(StudioConfig.aiQuotaCooldown), StudioConfig.aiQuotaCooldown);
      this.btn(3, this.x + 8, this.y + 43, this.w - 16, "Локальні команди Hybrid: " + this.on(StudioConfig.aiQuotaLocalEdits), StudioConfig.aiQuotaLocalEdits);
      this.btn(4, this.x + 8, this.y + 111, index, "Зберегти бюджет", true);
      this.btn(5, this.x + 14 + index, this.y + 111, index, "Очистити кеш", false);
      this.btn(6, this.x + 8, this.y + this.h - 21, this.w - 16, "Назад", false);
   }

   private String on(boolean flag) {
      return flag ? "УВІМК." : "ВИМК.";
   }

   private boolean saveBudget() {
      try {
         int parseInt2 = Integer.parseInt(this.requests.getText());
         int parseInt3 = Integer.parseInt(this.units.getText());
         if (parseInt2 >= 0 && parseInt2 <= 1000000 && parseInt3 >= 0) {
            StudioConfig.aiQuotaDailyRequests = parseInt2;
            StudioConfig.aiQuotaDailyInputUnits = parseInt3;
            StudioConfig.sync(true);
            this.notice = "Бюджет збережено";
            return true;
         } else {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException numberFormatException) {
         this.notice = "Запити: 0–1000000; одиниці: від 0";
         return false;
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 1) {
         StudioConfig.aiQuotaCache = !StudioConfig.aiQuotaCache;
         if (!StudioConfig.aiQuotaCache) {
            AiService.clearCache();
         }
      } else if (guiButton.id == 2) {
         StudioConfig.aiQuotaCooldown = !StudioConfig.aiQuotaCooldown;
      } else if (guiButton.id == 3) {
         StudioConfig.aiQuotaLocalEdits = !StudioConfig.aiQuotaLocalEdits;
      } else {
         if (guiButton.id == 4) {
            this.saveBudget();
            return;
         }

         if (guiButton.id == 5) {
            AiService.clearCache();
            this.notice = "Кеш очищено (лічильники збережено)";
            return;
         }

         if (guiButton.id == 6) {
            if (this.saveBudget()) {
               this.mc.displayGuiScreen(this.parent);
            }

            return;
         }
      }

      StudioConfig.sync(true);
      this.rebuild();
   }

   public void drawScreen(int index, int index2, float scale) {
      UiTheme.drawPanel(this.x, this.y, this.w, this.h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.drawString(this.fontRendererObj, "AI · Економія запитів", this.x + 8, this.y + 8, UiTheme.ACCENT_CYAN);
      this.drawString(this.fontRendererObj, "Денні ліміти (UTC), 0 = без обмежень", this.x + 8, this.y + 65, UiTheme.TEXT_MUTED);
      this.drawString(this.fontRendererObj, "Запити", this.x + 8, this.y + 79, UiTheme.TEXT_DIM);
      this.drawString(this.fontRendererObj, "Оцінка вхідних одиниць", this.x + 14 + (this.w - 22) / 2, this.y + 79, UiTheme.TEXT_DIM);
      DarkPurpleStyle.field(this.requests);
      DarkPurpleStyle.field(this.units);
      if (!this.notice.isEmpty()) {
         this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.notice, this.w - 16), this.x + 8, this.y + 130, UiTheme.ACCENT_AMBER);
      }

      int index3 = this.y + 141;
      long currentTimeMillis2 = System.currentTimeMillis();
      if (currentTimeMillis2 - this.refreshed >= 1000L || currentTimeMillis2 < this.refreshed) {
         this.status = AiQuota.status();
         this.refreshed = currentTimeMillis2;
      }

      for (Object object : this.fontRendererObj.listFormattedStringToWidth(this.status, this.w - 16)) {
         if (index3 + 9 >= this.y + this.h - 22) {
            break;
         }

         this.drawString(this.fontRendererObj, String.valueOf(object), this.x + 8, index3, UiTheme.TEXT_PRIMARY);
         index3 += 10;
      }

      super.drawScreen(index, index2, scale);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      this.requests.mouseClicked(index, index2, index3);
      this.units.mouseClicked(index, index2, index3);
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (index == 28) {
         this.saveBudget();
      } else {
         if (Character.isDigit(ch) || ch < ' ' || index == 199 || index == 207 || index == 203 || index == 205 || index == 211) {
            this.requests.textboxKeyTyped(ch, index);
            this.units.textboxKeyTyped(ch, index);
         }
      }
   }

   public void updateScreen() {
      this.requests.updateCursorCounter();
      this.units.updateCursorCounter();
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
