package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.Recovery;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.diagnostics.FrameProfiler;
import com.ans.aistudio.diagnostics.StudioSafety;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketStopAutoBuild;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public final class GuiSafetyCenter extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument doc;
   private final Viewport3DRenderer view;
   private StudioSafety.Audit audit;
   private int x;
   private int y;
   private int w;
   private boolean confirm;
   private String status = "";

   public GuiSafetyCenter(GuiScreen var1, StudioDocument var2, Viewport3DRenderer var3) {
      this.parent = var1;
      this.doc = var2;
      this.view = var3;
   }

   public void func_73866_w_() {
      this.w = Math.min(this.field_146294_l - 12, 460);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = Math.max(4, (this.field_146295_m - 214) / 2);
      this.field_146292_n.clear();
      int var1 = (this.w - 18) / 2;
      this.add(1, this.x + 6, this.y + 128, var1, "Перевірити схему", true);
      this.add(2, this.x + 12 + var1, this.y + 128, var1, "Діагностичний звіт", false);
      this.add(3, this.x + 6, this.y + 147, var1, FrameProfiler.enabled() ? "Профайлер: ON" : "Профайлер: OFF", false);
      this.add(4, this.x + 12 + var1, this.y + 147, var1, "Скинути виміри", false);
      this.add(5, this.x + 6, this.y + 166, var1, "Безпечний перегляд", false);
      this.add(6, this.x + 12 + var1, this.y + 166, var1, "Резервна копія", false);
      this.add(7, this.x + 6, this.y + 185, var1, this.confirm ? "Підтвердити СТОП" : "Стоп мого будівництва", false);
      this.add(0, this.x + 12 + var1, this.y + 185, var1, "Назад", true);
      if (this.audit == null) {
         this.audit = StudioSafety.inspect(this.doc);
      }
   }

   private void add(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(var1, var2, var3, var4, 17, var5, var6));
   }

   private Path backups() {
      return this.field_146297_k.field_71412_D.toPath().resolve("config/ans_ai_studio/recovery");
   }

   private String summary() {
      FrameProfiler.Snapshot var1 = FrameProfiler.snapshot();
      return String.format(Locale.ROOT, "CPU GUI frame (%d): avg %.2f ms; p95 %.2f ms; max %.2f ms", var1.count, var1.mean, var1.p95, var1.max);
   }

   private String geometry() {
      return String.format(
         Locale.ROOT,
         "Кеш: %d · граней %d · CPU %.2f / %.2f мс (кадр / кеш)",
         this.view.getCacheBuildCount(),
         this.view.getCachedFaceCount(),
         this.view.getLastFrameMillis(),
         this.view.getLastCacheMillis()
      );
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k != 7) {
         this.confirm = false;
      }

      try {
         switch (var1.field_146127_k) {
            case 0:
               this.field_146297_k.func_147108_a(this.parent);
               return;
            case 1:
               this.audit = StudioSafety.inspect(this.doc);
               this.status = "Локальний реєстр перевірено";
               break;
            case 2:
               this.audit = StudioSafety.inspect(this.doc);
               Path var2 = this.field_146297_k.field_71412_D.toPath().resolve("config/ans_ai_studio/diagnostics");
               Files.createDirectories(var2);
               Path var3 = Files.createTempFile(var2, "audit-", ".txt");
               String var4 = this.audit.report() + this.summary() + "\n" + this.geometry() + "\nHeap headroom MiB: " + (StudioSafety.headroom() >> 20) + "\n";
               Files.write(var3, var4.getBytes(StandardCharsets.UTF_8));
               this.status = "Збережено: " + var3.getFileName();
               break;
            case 3:
               FrameProfiler.enabled(!FrameProfiler.enabled());
               break;
            case 4:
               FrameProfiler.reset();
               break;
            case 5:
               StudioConfig.showWorldOverlay = false;
               StudioConfig.spinPreview = false;
               Viewport3DRenderer.fast = true;
               StudioConfig.sync(true);
               this.status = "Оверлей та обертання вимкнено";
               break;
            case 6:
               if (Recovery.busy) {
                  this.status = "Копія вже записується";
               } else if (StudioSafety.headroom() < StudioSafety.estimatedWorkingBytes(this.audit.volume)) {
                  this.status = "Мало вільної пам’яті для копії";
               } else {
                  Recovery.save(this.backups(), this.doc);
                  this.status = "Запит на резервне копіювання";
               }
               break;
            case 7:
               if (!this.confirm) {
                  this.confirm = true;
                  this.status = "Стоп скасує поточну задачу (не відкат)";
               } else if (this.field_146297_k.field_71439_g != null) {
                  PacketHandler.INSTANCE.sendToServer(new PacketStopAutoBuild());
                  this.confirm = false;
                  this.status = "Команду зупинки надіслано";
               } else {
                  this.confirm = false;
                  this.status = "Немає підключеного гравця";
               }
         }
      } catch (Exception var5) {
         this.status = "Помилка: " + var5.getClass().getSimpleName();
      }

      this.func_73866_w_();
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 211);
      this.line("ANS · Safety & Performance", 8, UiTheme.TEXT_PRIMARY);
      this.line("Обсяг: " + this.audit.volume + " · блоків " + this.audit.solid + " · типів " + this.audit.variants, 24, UiTheme.TEXT_MUTED);
      this.line(
         "Недоступні: " + this.audit.unregistered + " · без предмета: " + this.audit.noItem + " · Tile: " + this.audit.tiles,
         36,
         this.audit.unregistered == 0 ? UiTheme.TEXT_MUTED : UiTheme.ACCENT_RED
      );
      this.line(this.geometry(), 48, UiTheme.TEXT_MUTED);
      this.line(
         "Вільний heap: " + (StudioSafety.headroom() >> 20) + " MiB · оцінка роботи: " + (StudioSafety.estimatedWorkingBytes(this.audit.volume) >> 20) + " MiB",
         60,
         UiTheme.TEXT_MUTED
      );
      this.line(this.summary(), 72, UiTheme.TEXT_MUTED);
      this.line(
         "Копії: " + Recovery.files(this.backups()).length + " · " + (Recovery.busy ? "запис" : (Recovery.failed ? "помилка" : "очікування")),
         84,
         UiTheme.TEXT_MUTED
      );
      this.line("Перевіряється клієнт, не приват/права на сервері", 96, UiTheme.TEXT_DIM);
      this.line(this.status, 111, UiTheme.ACCENT_CYAN);
      super.func_73863_a(var1, var2, var3);
   }

   private void line(String var1, int var2, int var3) {
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, this.w - 12), this.x + 6, this.y + var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
