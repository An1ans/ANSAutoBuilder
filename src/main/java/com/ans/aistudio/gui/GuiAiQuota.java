package com.ans.aistudio.gui;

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

   public GuiAiQuota(GuiScreen var1) {
      this.parent = var1;
   }

   public void func_73866_w_() {
      Keyboard.enableRepeatEvents(true);
      this.w = Math.min(392, this.field_146294_l - 12);
      this.h = Math.min(230, this.field_146295_m - 8);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = (this.field_146295_m - this.h) / 2;
      int var1 = (this.w - 22) / 2;
      this.requests = new GuiTextField(this.field_146289_q, this.x + 8, this.y + 90, var1, 16);
      this.units = new GuiTextField(this.field_146289_q, this.x + 14 + var1, this.y + 90, var1, 16);
      this.requests.func_146203_f(9);
      this.units.func_146203_f(9);
      this.requests.func_146180_a(Integer.toString(StudioConfig.aiQuotaDailyRequests));
      this.units.func_146180_a(Integer.toString(StudioConfig.aiQuotaDailyInputUnits));
      this.rebuild();
   }

   private void btn(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(var1, var2, var3, var4, 17, var5, UiTheme.ACCENT_CYAN);
      var7.active = var6;
      this.field_146292_n.add(var7);
   }

   private void rebuild() {
      this.field_146292_n.clear();
      int var1 = (this.w - 22) / 2;
      this.btn(1, this.x + 8, this.y + 23, var1, "Кеш: " + this.on(StudioConfig.aiQuotaCache), StudioConfig.aiQuotaCache);
      this.btn(2, this.x + 14 + var1, this.y + 23, var1, "Пауза API: " + this.on(StudioConfig.aiQuotaCooldown), StudioConfig.aiQuotaCooldown);
      this.btn(3, this.x + 8, this.y + 43, this.w - 16, "Локальні команди Hybrid: " + this.on(StudioConfig.aiQuotaLocalEdits), StudioConfig.aiQuotaLocalEdits);
      this.btn(4, this.x + 8, this.y + 111, var1, "Зберегти бюджет", true);
      this.btn(5, this.x + 14 + var1, this.y + 111, var1, "Очистити кеш", false);
      this.btn(6, this.x + 8, this.y + this.h - 21, this.w - 16, "Назад", false);
   }

   private String on(boolean var1) {
      return var1 ? "УВІМК." : "ВИМК.";
   }

   private boolean saveBudget() {
      try {
         int var1 = Integer.parseInt(this.requests.func_146179_b());
         int var2 = Integer.parseInt(this.units.func_146179_b());
         if (var1 >= 0 && var1 <= 1000000 && var2 >= 0) {
            StudioConfig.aiQuotaDailyRequests = var1;
            StudioConfig.aiQuotaDailyInputUnits = var2;
            StudioConfig.sync(true);
            this.notice = "Бюджет збережено";
            return true;
         } else {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException var3) {
         this.notice = "Запити: 0–1000000; одиниці: від 0";
         return false;
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 1) {
         StudioConfig.aiQuotaCache = !StudioConfig.aiQuotaCache;
         if (!StudioConfig.aiQuotaCache) {
            AiService.clearCache();
         }
      } else if (var1.field_146127_k == 2) {
         StudioConfig.aiQuotaCooldown = !StudioConfig.aiQuotaCooldown;
      } else if (var1.field_146127_k == 3) {
         StudioConfig.aiQuotaLocalEdits = !StudioConfig.aiQuotaLocalEdits;
      } else {
         if (var1.field_146127_k == 4) {
            this.saveBudget();
            return;
         }

         if (var1.field_146127_k == 5) {
            AiService.clearCache();
            this.notice = "Кеш очищено (лічильники збережено)";
            return;
         }

         if (var1.field_146127_k == 6) {
            if (this.saveBudget()) {
               this.field_146297_k.func_147108_a(this.parent);
            }

            return;
         }
      }

      StudioConfig.sync(true);
      this.rebuild();
   }

   public void func_73863_a(int var1, int var2, float var3) {
      UiTheme.drawPanel(this.x, this.y, this.w, this.h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.func_73731_b(this.field_146289_q, "AI · Економія запитів", this.x + 8, this.y + 8, UiTheme.ACCENT_CYAN);
      this.func_73731_b(this.field_146289_q, "Денні ліміти (UTC), 0 = без обмежень", this.x + 8, this.y + 65, UiTheme.TEXT_MUTED);
      this.func_73731_b(this.field_146289_q, "Запити", this.x + 8, this.y + 79, UiTheme.TEXT_DIM);
      this.func_73731_b(this.field_146289_q, "Оцінка вхідних одиниць", this.x + 14 + (this.w - 22) / 2, this.y + 79, UiTheme.TEXT_DIM);
      this.requests.func_146194_f();
      this.units.func_146194_f();
      if (!this.notice.isEmpty()) {
         this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(this.notice, this.w - 16), this.x + 8, this.y + 130, UiTheme.ACCENT_AMBER);
      }

      int var4 = this.y + 141;
      long var5 = System.currentTimeMillis();
      if (var5 - this.refreshed >= 1000L || var5 < this.refreshed) {
         this.status = AiQuota.status();
         this.refreshed = var5;
      }

      for (Object var8 : this.field_146289_q.func_78271_c(this.status, this.w - 16)) {
         if (var4 + 9 >= this.y + this.h - 22) {
            break;
         }

         this.func_73731_b(this.field_146289_q, String.valueOf(var8), this.x + 8, var4, UiTheme.TEXT_PRIMARY);
         var4 += 10;
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      this.requests.func_146192_a(var1, var2, var3);
      this.units.func_146192_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (var2 == 28) {
         this.saveBudget();
      } else {
         if (Character.isDigit(var1) || var1 < ' ' || var2 == 199 || var2 == 207 || var2 == 203 || var2 == 205 || var2 == 211) {
            this.requests.func_146201_a(var1, var2);
            this.units.func_146201_a(var1, var2);
         }
      }
   }

   public void func_73876_c() {
      this.requests.func_146178_a();
      this.units.func_146178_a();
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean func_73868_f() {
      return false;
   }
}
