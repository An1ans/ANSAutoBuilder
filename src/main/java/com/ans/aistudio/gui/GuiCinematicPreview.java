package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.CameraPath;
import com.ans.aistudio.editor.Viewport3DRenderer;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

public final class GuiCinematicPreview extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument doc;
   private final Viewport3DRenderer view = new Viewport3DRenderer();
   private final CameraPath path = new CameraPath();
   private CameraPath.Frame orbitBase;
   private boolean playing = false;
   private boolean orbit = true;
   private boolean loop = true;
   private boolean smooth = true;
   private boolean dragging = false;
   private int lastX;
   private int lastY;
   private int seconds = 8;
   private long lastTime;
   private float t;
   private String status = "ЛКМ — поворот, колесо — масштаб, Space — пауза";

   public GuiCinematicPreview(GuiScreen var1, StudioDocument var2, Viewport3DRenderer var3) {
      this.parent = var1;
      this.doc = var2;
      this.setFrame(new CameraPath.Frame(var3.yaw, var3.pitch, var3.zoom, var3.panX, var3.panY));
      this.view.useRealTextures = var3.useRealTextures;
      this.view.viewMode = var3.viewMode;
      this.view.cinematic = true;
      this.view.showAxes = false;
      this.view.showHandles = false;
      this.view.grid = false;
      this.orbitBase = this.frame();
      this.path.add(this.frame());
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      int var1 = (this.field_146294_l - 18) / 6;
      String[] var2 = new String[]{this.playing ? "Пауза" : "Пуск", this.orbit ? "Орбіта" : "Ключі", "Ключ +", "Ключ -", "Ключі скинути", "Вихід"};

      for (int var3 = 0; var3 < 6; var3++) {
         this.add(var3, 9 + var3 * var1, 8, var1 - 2, var2[var3], var3 == 0);
      }

      String[] var5 = new String[]{
         "- сек.", this.seconds + " сек.", "+ сек.", this.loop ? "Цикл: так" : "Цикл: ні", this.smooth ? "Плавно" : "Лінійно", "Гіди"
      };

      for (int var4 = 0; var4 < 6; var4++) {
         this.add(10 + var4, 9 + var4 * var1, this.field_146295_m - 25, var1 - 2, var5[var4], var4 == 3);
      }
   }

   private void add(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(var1, var2, var3, var4, 18, this.field_146289_q.func_78269_a(var5, var4 - 4), UiTheme.ACCENT_CYAN);
      if (var6) {
         var7.kind = 3;
      }

      this.field_146292_n.add(var7);
   }

   private CameraPath.Frame frame() {
      return new CameraPath.Frame(this.view.yaw, this.view.pitch, this.view.zoom, this.view.panX, this.view.panY);
   }

   private void setFrame(CameraPath.Frame var1) {
      this.view.yaw = var1.yaw;
      this.view.pitch = var1.pitch;
      this.view.zoom = var1.zoom;
      this.view.panX = var1.panX;
      this.view.panY = var1.panY;
   }

   private void sample() {
      if (this.orbit) {
         this.setFrame(CameraPath.orbit(this.orbitBase, this.t));
      } else if (this.path.size() > 0) {
         this.setFrame(this.path.sample(this.t, this.smooth));
      }
   }

   private void play() {
      if (!this.playing && !this.orbit && this.path.size() < 2) {
         this.status = "Для траєкторії додайте щонайменше 2 ключі";
      } else {
         if (!this.playing && this.t >= 1.0F) {
            this.t = 0.0F;
         }

         if (!this.playing && this.orbit && this.t == 0.0F) {
            this.orbitBase = this.frame();
         }

         this.playing = !this.playing;
         this.lastTime = System.nanoTime();
         this.func_73866_w_();
      }
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 0:
            this.play();
            return;
         case 1:
            this.playing = false;
            this.orbit = !this.orbit;
            this.t = 0.0F;
            this.orbitBase = this.frame();
            this.sample();
            break;
         case 2:
            this.playing = false;
            if (this.path.size() < 8) {
               this.path.add(this.frame());
               this.status = "Додано ключ " + this.path.size();
            } else {
               this.status = "До 8 ключів";
            }
            break;
         case 3:
            this.playing = false;
            this.path.removeLast();
            this.status = "Ключів: " + this.path.size();
            break;
         case 4:
            this.playing = false;
            this.path.clear();
            this.path.add(this.frame());
            this.t = 0.0F;
            this.status = "Залишено перший ключ";
            break;
         case 5:
            this.field_146297_k.func_147108_a(this.parent);
            return;
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         default:
            break;
         case 10:
            this.seconds = Math.max(2, this.seconds - 2);
            break;
         case 12:
            this.seconds = Math.min(60, this.seconds + 2);
            break;
         case 13:
            this.loop = !this.loop;
            break;
         case 14:
            this.smooth = !this.smooth;
            break;
         case 15:
            this.view.cinematic = !this.view.cinematic;
            this.view.grid = !this.view.cinematic;
      }

      this.func_73866_w_();
   }

   public void func_73863_a(int var1, int var2, float var3) {
      if (this.playing) {
         long var4 = System.nanoTime();
         this.t = this.t + (float)(Math.max(0L, Math.min(250000000L, var4 - this.lastTime)) / (this.seconds * 1.0E9));
         this.lastTime = var4;
         if (this.t >= 1.0F) {
            if (this.loop) {
               this.t %= 1.0F;
            } else {
               this.t = 1.0F;
               this.playing = false;
               this.func_73866_w_();
            }
         }

         this.sample();
      }

      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      this.view.render(this.doc, 6, 28, this.field_146294_l - 12, this.field_146295_m - 86);
      func_73734_a(9, this.field_146295_m - 53, this.field_146294_l - 9, this.field_146295_m - 43, UiTheme.BG_INPUT);
      func_73734_a(9, this.field_146295_m - 53, 9 + (int)((this.field_146294_l - 18) * this.t), this.field_146295_m - 43, UiTheme.ACCENT_CYAN);
      if (!this.orbit && this.path.size() > 1) {
         for (int var6 = 0; var6 < this.path.size(); var6++) {
            int var5 = 9 + var6 * (this.field_146294_l - 18) / (this.path.size() - 1);
            func_73734_a(var5 - 1, this.field_146295_m - 55, var5 + 1, this.field_146295_m - 41, UiTheme.TEXT_PRIMARY);
         }
      }

      this.func_73731_b(
         this.field_146289_q, this.field_146289_q.func_78269_a(this.status, this.field_146294_l - 18), 9, this.field_146295_m - 66, UiTheme.TEXT_MUTED
      );
      this.func_73731_b(
         this.field_146289_q,
         String.format(Locale.ROOT, "%.1f / %d сек. | ключі %d/8", this.t * this.seconds, this.seconds, this.path.size()),
         9,
         this.field_146295_m - 38,
         UiTheme.TEXT_PRIMARY
      );
      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (this.field_146297_k.field_71462_r == this) {
         if (var2 >= this.field_146295_m - 57 && var2 <= this.field_146295_m - 40) {
            this.playing = false;
            this.t = Math.max(0.0F, Math.min(1.0F, (float)(var1 - 9) / (this.field_146294_l - 18)));
            this.sample();
            this.func_73866_w_();
         } else {
            if (var2 >= 28 && var2 < this.field_146295_m - 68) {
               this.playing = false;
               this.dragging = true;
               this.lastX = var1;
               this.lastY = var2;
               this.func_73866_w_();
            }
         }
      }
   }

   protected void func_146273_a(int var1, int var2, int var3, long var4) {
      if (this.dragging) {
         this.view.yaw = this.view.yaw + (var1 - this.lastX);
         this.view.pitch = Math.max(-89.0F, Math.min(89.0F, this.view.pitch + (var2 - this.lastY) * 0.65F));
         this.lastX = var1;
         this.lastY = var2;
         if (this.orbit) {
            this.orbitBase = this.frame();
            this.t = 0.0F;
         }
      }
   }

   protected void func_146286_b(int var1, int var2, int var3) {
      super.func_146286_b(var1, var2, var3);
      this.dragging = false;
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         this.playing = false;
         this.view.zoom = Math.max(0.1F, Math.min(5.0F, this.view.zoom * (var1 > 0 ? 1.12F : 0.89F)));
         if (this.orbit) {
            this.orbitBase = this.frame();
            this.t = 0.0F;
         }

         this.func_73866_w_();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (var2 == 57) {
         this.play();
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
