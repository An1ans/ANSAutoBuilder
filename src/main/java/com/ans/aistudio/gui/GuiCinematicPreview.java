package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   public GuiCinematicPreview(GuiScreen guiScreen, StudioDocument studioDocument, Viewport3DRenderer viewport3DRenderer) {
      this.parent = guiScreen;
      this.doc = studioDocument;
      this.setFrame(new CameraPath.Frame(viewport3DRenderer.yaw, viewport3DRenderer.pitch, viewport3DRenderer.zoom, viewport3DRenderer.panX, viewport3DRenderer.panY));
      this.view.useRealTextures = viewport3DRenderer.useRealTextures;
      this.view.viewMode = viewport3DRenderer.viewMode;
      this.view.cinematic = true;
      this.view.showAxes = false;
      this.view.showHandles = false;
      this.view.grid = false;
      this.orbitBase = this.frame();
      this.path.add(this.frame());
   }

   public void initGui() {
      this.buttonList.clear();
      int index = (this.width - 18) / 6;
      String[] string = new String[]{this.playing ? "Пауза" : "Пуск", this.orbit ? "Орбіта" : "Ключі", "Ключ +", "Ключ -", "Ключі скинути", "Вихід"};

      for (int index2 = 0; index2 < 6; index2++) {
         this.add(index2, 9 + index2 * index, 8, index - 2, string[index2], index2 == 0);
      }

      String[] string2 = new String[]{
         "- сек.", this.seconds + " сек.", "+ сек.", this.loop ? "Цикл: так" : "Цикл: ні", this.smooth ? "Плавно" : "Лінійно", "Гіди"
      };

      for (int index3 = 0; index3 < 6; index3++) {
         this.add(10 + index3, 9 + index3 * index, this.height - 25, index - 2, string2[index3], index3 == 3 && this.loop);
      }
   }

   private void add(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, 18, this.fontRendererObj.trimStringToWidth(text, index4 - 4), UiTheme.ACCENT_CYAN);
      if (flag) {
         if (index == 0) flatButton.kind = 3;
         else flatButton.active = true;
      }

      this.buttonList.add(flatButton);
   }

   private CameraPath.Frame frame() {
      return new CameraPath.Frame(this.view.yaw, this.view.pitch, this.view.zoom, this.view.panX, this.view.panY);
   }

   private void setFrame(CameraPath.Frame frame2) {
      this.view.yaw = frame2.yaw;
      this.view.pitch = frame2.pitch;
      this.view.zoom = frame2.zoom;
      this.view.panX = frame2.panX;
      this.view.panY = frame2.panY;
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
         this.initGui();
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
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
            this.mc.displayGuiScreen(this.parent);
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

      this.initGui();
   }

   public void drawScreen(int index, int index2, float scale) {
      if (this.playing) {
         long nanoTime2 = System.nanoTime();
         this.t = this.t + (float)(Math.max(0L, Math.min(250000000L, nanoTime2 - this.lastTime)) / (this.seconds * 1.0E9));
         this.lastTime = nanoTime2;
         if (this.t >= 1.0F) {
            if (this.loop) {
               this.t %= 1.0F;
            } else {
               this.t = 1.0F;
               this.playing = false;
               this.initGui();
            }
         }

         this.sample();
      }

      DarkPurpleStyle.backdrop(this.width, this.height);
      this.view.render(this.doc, 6, 28, this.width - 12, this.height - 86);
      drawRect(9, this.height - 53, this.width - 9, this.height - 43, UiTheme.BG_INPUT);
      drawRect(9, this.height - 53, 9 + (int)((this.width - 18) * this.t), this.height - 43, UiTheme.ACCENT_CYAN);
      if (!this.orbit && this.path.size() > 1) {
         for (int index4 = 0; index4 < this.path.size(); index4++) {
            int index3 = 9 + index4 * (this.width - 18) / (this.path.size() - 1);
            drawRect(index3 - 1, this.height - 55, index3 + 1, this.height - 41, UiTheme.TEXT_PRIMARY);
         }
      }

      this.drawString(
         this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.status, this.width - 18), 9, this.height - 66, UiTheme.TEXT_MUTED
      );
      this.drawString(
         this.fontRendererObj,
         String.format(Locale.ROOT, "%.1f / %d сек. | ключі %d/8", this.t * this.seconds, this.seconds, this.path.size()),
         9,
         this.height - 38,
         UiTheme.TEXT_PRIMARY
      );
      super.drawScreen(index, index2, scale);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (this.mc.currentScreen == this) {
         if (index2 >= this.height - 57 && index2 <= this.height - 40) {
            this.playing = false;
            this.t = Math.max(0.0F, Math.min(1.0F, (float)(index - 9) / (this.width - 18)));
            this.sample();
            this.initGui();
         } else {
            if (index2 >= 28 && index2 < this.height - 68) {
               this.playing = false;
               this.dragging = true;
               this.lastX = index;
               this.lastY = index2;
               this.initGui();
            }
         }
      }
   }

   protected void mouseClickMove(int index, int index2, int index3, long time) {
      if (this.dragging) {
         this.view.yaw = this.view.yaw + (index - this.lastX);
         this.view.pitch = Math.max(-89.0F, Math.min(89.0F, this.view.pitch + (index2 - this.lastY) * 0.65F));
         this.lastX = index;
         this.lastY = index2;
         if (this.orbit) {
            this.orbitBase = this.frame();
            this.t = 0.0F;
         }
      }
   }

   protected void mouseMovedOrUp(int index, int index2, int index3) {
      super.mouseMovedOrUp(index, index2, index3);
      this.dragging = false;
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         this.playing = false;
         this.view.zoom = Math.max(0.1F, Math.min(5.0F, this.view.zoom * (eventDWheel > 0 ? 1.12F : 0.89F)));
         if (this.orbit) {
            this.orbitBase = this.frame();
            this.t = 0.0F;
         }

         this.initGui();
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (index == 57) {
         this.play();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
