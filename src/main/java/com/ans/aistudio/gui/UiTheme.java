package com.ans.aistudio.gui;

import net.minecraft.client.Minecraft;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

public final class UiTheme {
   public static int BG_BACKDROP = -15723235;
   public static int BG_HEADER = -15262167;
   public static int BG_PANEL = -15064530;
   public static int BG_CARD = -14339775;
   public static int BG_INPUT = -15722719;
   public static int BORDER_SUBTLE = -13813430;
   public static int BORDER_PIP = -12561548;
   public static int BORDER_ACCENT = -11019316;
   public static int ACCENT_CYAN = -10165550;
   public static int ACCENT_GREEN = -8132173;
   public static int ACCENT_AMBER = -14462;
   public static int ACCENT_RED = -30064;
   public static int TEXT_PRIMARY = -854276;
   public static int TEXT_MUTED = -4733479;
   public static int TEXT_DIM = -7232065;
   private static final int[][] paths = new int[152][];

   public static void palette(int panel, int card, int hover, int accent, int text, int muted, int dim) {
      BG_PANEL = 0xFF000000 | panel;
      BG_CARD = 0xFF000000 | card;
      BG_BACKDROP = DarkPurpleStyle.tone(darken(panel, 0.66F), 4);
      BG_HEADER = DarkPurpleStyle.tone(darken(panel, 0.9F), 5);
      BG_INPUT = DarkPurpleStyle.tone(darken(panel, 0.6F), 6);
      TEXT_PRIMARY = text;
      TEXT_MUTED = muted;
      TEXT_DIM = dim;
      ACCENT_RED = 0xFFF2757C;
      ACCENT_GREEN = 0xFF7FD6A0;
      ACCENT_AMBER = 0xFFF2C46B;
      BORDER_SUBTLE = mix(BG_CARD, hover, 0.6F);
      BORDER_PIP = 0xFF000000 | hover;
      BORDER_ACCENT = ACCENT_CYAN = 0xFF000000 | accent;
   }

   private static int darken(int index, float scale) {
      return 0xFF000000 | (int)((index >> 16 & 0xFF) * scale) << 16 | (int)((index >> 8 & 0xFF) * scale) << 8 | (int)((index & 0xFF) * scale);
   }

   private static int mix(int index, int index2, float scale) {
      int index3 = -16777216;

      for (byte value = 0; value < 24; value += 8) {
         index3 |= (int)((index >> value & 0xFF) * (1.0F - scale) + (index2 >> value & 0xFF) * scale) << value;
      }

      return index3;
   }

   private UiTheme() {
   }

   public static void drawPanel(int index, int index2, int index3, int index4, int index5, int index6) {
      if (index3 >= 24 && index4 >= 20) {
         DarkPurpleStyle.drawOrnatePanel(index, index2, index3, index4, index5, index6);
      } else {
         Gui.drawRect(index, index2, index + index3, index2 + index4, index5);
         drawBorder(index, index2, index3, index4, index6);
      }
   }

   public static void drawBorder(int index, int index2, int index3, int index4, int index5) {
      Gui.drawRect(index, index2, index + index3, index2 + 1, index5);
      Gui.drawRect(index, index2 + index4 - 1, index + index3, index2 + index4, index5);
      Gui.drawRect(index, index2, index + 1, index2 + index4, index5);
      Gui.drawRect(index + index3 - 1, index2, index + index3, index2 + index4, index5);
   }

   /** A small box beside the mouse. Draw it last: it switches depth off, so icons cannot cover it. */
   public static void tip(int mx, int my, int screenW, int screenH, String... lines) {
      FontRenderer font = AnsFont.get();
      int w = 0;
      for (String line : lines) w = Math.max(w, font.getStringWidth(line));
      w = Math.min(w + 12, screenW - 8);
      int h = 6 + 11 * lines.length, x = Math.max(4, Math.min(screenW - w - 4, mx + 10)), y = Math.max(4, Math.min(screenH - h - 4, my - 12));
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      GL11.glDisable(GL11.GL_LIGHTING);
      drawPanel(x, y, w, h, 0xFF000000 | BG_PANEL, ACCENT_CYAN);
      for (int i = 0; i < lines.length; i++) {
         font.drawString(font.trimStringToWidth(lines[i], w - 10), x + 6, y + 4 + 11 * i, i == 0 ? TEXT_PRIMARY : TEXT_DIM);
      }
   }

   public static void star(float x, float y, float size, int color) {
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      GL11.glDisable(GL11.GL_CULL_FACE);
      GL11.glColor3ub((byte)(color >> 16), (byte)(color >> 8), (byte)color);
      GL11.glBegin(GL11.GL_TRIANGLE_FAN);
      float half = size / 2;
      GL11.glVertex2f(x + half, y + half);
      for (int i = 0; i <= 10; i++) {
         double turn = Math.PI * i / 5, far = i % 2 == 0 ? half : half * 0.42;
         GL11.glVertex2f((float)(x + half + Math.sin(turn) * far), (float)(y + half - Math.cos(turn) * far));
      }
      GL11.glEnd();
      GL11.glPopAttrib();
   }

   public static void icon(int index, int index2, int index3, int index4) {
      if (index == 1005 || index < paths.length) {
         int[] intArray = index == 1005 ? paths[132] : paths[index];
         if (intArray != null) {
            GL11.glPushAttrib(8197);
            GL11.glDisable(3553);
            GL11.glDisable(2929);
            GL11.glLineWidth(1.8F);
            GL11.glColor3ub((byte)(index4 >> 16), (byte)(index4 >> 8), (byte)index4);
            GL11.glBegin(3);
            int index5 = 0;

            while (index5 < intArray.length) {
               int index6 = intArray[index5++];
               if (index6 < 0) {
                  GL11.glEnd();
                  GL11.glBegin(3);
               } else {
                  GL11.glVertex2f(index2 + index6 + 0.5F, index3 + intArray[index5++] + 0.5F);
               }
            }

            GL11.glEnd();
            GL11.glPopAttrib();
         }
      }
   }

   static {
      paths[0] = new int[]{6, 0, 12, 3, 12, 9, 6, 12, 0, 9, 0, 3, 6, 0, -1, 0, 3, 6, 6, 12, 3, -1, 6, 6, 6, 12};
      paths[12] = new int[]{4, 1, 1, 4, 4, 7, -1, 1, 4, 8, 4, 11, 7, 11, 10, 6, 10};
      paths[13] = new int[]{8, 1, 11, 4, 8, 7, -1, 11, 4, 4, 4, 1, 7, 1, 10, 6, 10};
      paths[132] = new int[]{1, 4, 1, 1, 4, 1, -1, 8, 1, 11, 1, 11, 4, -1, 1, 8, 1, 11, 4, 11, -1, 8, 11, 11, 11, 11, 8, -1, 5, 6, 7, 6};
      paths[100] = new int[]{1, 11, 2, 7, 8, 1, 11, 4, 5, 10, 1, 11, -1, 6, 3, 9, 6};
      paths[101] = new int[]{1, 7, 7, 1, 11, 5, 5, 11, 1, 7, -1, 4, 4, 8, 8, -1, 5, 11, 11, 11};
      paths[102] = new int[]{1, 9, 3, 9, 3, 11, 1, 11, 1, 9, -1, 3, 9, 9, 3, 9, 1, 11, 1, 11, 3, 9, 3};
      paths[103] = paths[0];
      paths[104] = new int[]{1, 2, 11, 2, 11, 10, 1, 10, 1, 2, -1, 3, 4, 9, 4, 9, 8, 3, 8, 3, 4};
      paths[105] = new int[]{4, 1, 8, 1, 11, 4, 11, 8, 8, 11, 4, 11, 1, 8, 1, 4, 4, 1, -1, 2, 5, 10, 5, -1, 2, 7, 10, 7};
      paths[106] = new int[]{4, 1, 8, 1, 11, 4, 11, 8, 8, 11, 4, 11, 1, 8, 1, 4, 4, 1};
      paths[107] = new int[]{1, 6, 6, 1, 11, 6, 6, 11, 1, 6, 11, 6, -1, 2, 1, 6, 5, -1, 11, 9, 11, 11};
      paths[108] = new int[]{1, 11, 2, 8, 8, 2, 10, 4, 4, 10, 1, 11, -1, 6, 2, 10, 6, -1, 8, 2, 10, 0, 12, 2, 10, 4};
      paths[109] = new int[]{2, 1, 2, 11, 5, 8, 8, 12, 10, 10, 7, 7, 11, 6, 2, 1};
      paths[140] = new int[]{1, 3, 8, 3, 8, 10, 1, 10, 1, 3, -1, 8, 5, 11, 3, 11, 10, 8, 8};
      paths[142] = new int[]{1, 7, 1, 11, 5, 11, -1, 1, 11, 11, 1, 7, 1, -1, 11, 1, 11, 5};
      paths[143] = new int[]{1, 4, 11, 4, 8, 1, -1, 11, 8, 1, 8, 4, 11};
      SmartTools.installIcons(paths);
   }

   public static final class FlatButton extends GuiButton {
      public boolean active;
      public int accentColor;
      public int kind;
      public String hint;

      public FlatButton(int index, int index2, int index3, int index4, int index5, String text2, int index6) {
         super(index, index2, index3, index4, index5, text2);
         this.hint = text2;
         this.accentColor = index6;
         if (index6 == UiTheme.ACCENT_RED) {
            this.kind = 4;
         }
      }

      public FlatButton(StudioLayout.Control control, boolean flag) {
         this(control.id, control.x, control.y, control.w, control.h, control.text, UiTheme.ACCENT_CYAN);
         this.kind = control.kind;
         this.active = flag;
         this.hint = control.tip;
      }

      public boolean over() {
         return this.visible && this.field_146123_n;
      }

      public void drawButton(Minecraft minecraft2, int index, int index2) {
         if (this.visible) {
            int xPosition2 = this.xPosition;
            int yPosition2 = this.yPosition;
            this.field_146123_n = index >= xPosition2 && index2 >= yPosition2 && index < xPosition2 + this.width && index2 < yPosition2 + this.height;
            boolean flag2 = this.kind == 1;
            boolean flag3 = this.kind == 2;
            int style = this.kind == 3 ? DarkPurpleStyle.PRIMARY
               : this.active && this.enabled ? DarkPurpleStyle.CHOSEN
               : this.kind == 4 ? DarkPurpleStyle.DANGER
               : flag2 || flag3 ? DarkPurpleStyle.QUIET : DarkPurpleStyle.NORMAL;
            int index3 = DarkPurpleStyle.plate(xPosition2, yPosition2, this.width, this.height, style, this.enabled, this.field_146123_n);
            if (this.active && flag3) index3 = UiTheme.ACCENT_CYAN;

            boolean flag4 = flag3 || this.displayString.isEmpty();
            if (flag4) {
               UiTheme.icon(
                  this.id, xPosition2 + (this.displayString.isEmpty() ? (this.width - 12) / 2 : 6), yPosition2 + (this.height - 12) / 2, index3
               );
            }

            if (!this.displayString.isEmpty()) {
               FontRenderer fontRenderer2 = AnsFont.get();
               int max2 = Math.max(1, this.width - (flag3 ? 26 : 5));
               String trimStringToWidth2 = fontRenderer2.trimStringToWidth(this.displayString, max2);
               fontRenderer2.drawString(
                  trimStringToWidth2, flag3 ? xPosition2 + 22 : xPosition2 + (this.width - fontRenderer2.getStringWidth(trimStringToWidth2)) / 2, yPosition2 + (this.height - 8) / 2, index3, false
               );
            }
         }
      }
   }
}
