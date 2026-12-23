package com.ans.aistudio.gui;

import net.minecraft.client.Minecraft;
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
   private static final int[][] paths = new int[151][];

   public static void palette(int var0, int var1, int var2, int var3) {
      BG_PANEL = 0xFF000000 | var0;
      BG_CARD = 0xFF000000 | var1;
      BG_BACKDROP = DarkPurpleStyle.tone(darken(var0,0.82F),4);
      BG_HEADER = DarkPurpleStyle.tone(darken(var0,0.96F),5);
      BG_INPUT = DarkPurpleStyle.tone(darken(var0,0.76F),6);
      TEXT_PRIMARY=DarkPurpleStyle.tone(0xffd4d7dd,7);
      TEXT_MUTED=DarkPurpleStyle.tone(0xffaeb6c2,7);
      TEXT_DIM=DarkPurpleStyle.tone(0xff939dac,7);
      ACCENT_RED=DarkPurpleStyle.tone(0xffd98c90,3);
      ACCENT_GREEN=DarkPurpleStyle.tone(0xff89bba8,3);
      ACCENT_AMBER=DarkPurpleStyle.tone(0xffcdb080,3);
      BORDER_SUBTLE = darken(var2, 0.64F);
      BORDER_PIP = 0xFF000000 | var2;
      BORDER_ACCENT = ACCENT_CYAN = 0xFF000000 | var3;
   }

   private static int darken(int var0, float var1) {
      return 0xFF000000 | (int)((var0 >> 16 & 0xFF) * var1) << 16 | (int)((var0 >> 8 & 0xFF) * var1) << 8 | (int)((var0 & 0xFF) * var1);
   }

   private static int mix(int var0, int var1, float var2) {
      int var3 = -16777216;

      for (byte var4 = 0; var4 < 24; var4 += 8) {
         var3 |= (int)((var0 >> var4 & 0xFF) * (1.0F - var2) + (var1 >> var4 & 0xFF) * var2) << var4;
      }

      return var3;
   }

   private UiTheme() {
   }

   public static void drawPanel(int var0, int var1, int var2, int var3, int var4, int var5) {
      Gui.func_73734_a(var0, var1, var0 + var2, var1 + var3, var4);
      if(DarkPurpleStyle.amethyst() && var2>=90 && var3>=55)DarkPurpleStyle.frame(var0,var1,var2,var3); else drawBorder(var0, var1, var2, var3, var5);
   }

   public static void drawBorder(int var0, int var1, int var2, int var3, int var4) {
      Gui.func_73734_a(var0, var1, var0 + var2, var1 + 1, var4);
      Gui.func_73734_a(var0, var1 + var3 - 1, var0 + var2, var1 + var3, var4);
      Gui.func_73734_a(var0, var1, var0 + 1, var1 + var3, var4);
      Gui.func_73734_a(var0 + var2 - 1, var1, var0 + var2, var1 + var3, var4);
   }

   public static void icon(int var0, int var1, int var2, int var3) {
      if (var0 == 1005 || var0 < paths.length) {
         int[] var4 = var0 == 1005 ? paths[132] : paths[var0];
         if (var4 != null) {
            GL11.glPushAttrib(8197);
            GL11.glDisable(3553);
            GL11.glDisable(2929);
            GL11.glLineWidth(1.8F);
            GL11.glColor3ub((byte)(var3 >> 16), (byte)(var3 >> 8), (byte)var3);
            GL11.glBegin(3);
            int var5 = 0;

            while (var5 < var4.length) {
               int var6 = var4[var5++];
               if (var6 < 0) {
                  GL11.glEnd();
                  GL11.glBegin(3);
               } else {
                  GL11.glVertex2f(var1 + var6 + 0.5F, var2 + var4[var5++] + 0.5F);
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
      EditorSidebarTools.installIcons(paths);
   }

   public static final class FlatButton extends GuiButton {
      public boolean active;
      public int accentColor;
      public int kind;
      public String hint;

      public FlatButton(int var1, int var2, int var3, int var4, int var5, String var6, int var7) {
         super(var1, var2, var3, var4, var5, var6);
         this.hint = var6;
         this.accentColor = var7;
         if (var7 == UiTheme.ACCENT_RED) {
            this.kind = 4;
         }
      }

      public FlatButton(StudioLayout.Control var1, boolean var2) {
         this(var1.id, var1.x, var1.y, var1.w, var1.h, var1.text, UiTheme.ACCENT_CYAN);
         this.kind = var1.kind;
         this.active = var2;
         this.hint = var1.tip;
      }

      public boolean over() {
         return this.field_146125_m && this.field_146123_n;
      }

      public void func_146112_a(Minecraft var1, int var2, int var3) {
         if (this.field_146125_m) {
            int var4 = this.field_146128_h;
            int var5 = this.field_146129_i;
            this.field_146123_n = var2 >= var4 && var3 >= var5 && var2 < var4 + this.field_146120_f && var3 < var5 + this.field_146121_g;
            boolean var6 = this.kind == 3;
            boolean var7 = this.kind == 1;
            boolean var8 = this.kind == 2;
            int var9 = !this.field_146124_l
               ? UiTheme.TEXT_DIM
               : (
                  var6
                     ? UiTheme.BG_INPUT
                     : (
                        this.kind == 4
                           ? UiTheme.ACCENT_RED
                           : (this.active ? this.accentColor : (this.field_146123_n ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED))
                     )
               );
            int var10 = var6
               ? (this.field_146123_n ? UiTheme.mix(UiTheme.ACCENT_CYAN, -1, 0.22F) : UiTheme.ACCENT_CYAN)
               : (
                  this.field_146123_n
                     ? UiTheme.mix(UiTheme.BG_CARD, UiTheme.ACCENT_CYAN, 0.22F)
                     : (this.active ? UiTheme.mix(UiTheme.BG_PANEL, UiTheme.ACCENT_CYAN, 0.24F) : (this.kind == 4 ? -13031372 : UiTheme.BG_CARD))
               );
            if(DarkPurpleStyle.amethyst()){
               boolean on=field_146124_l&&(var6||active);
               DarkPurpleStyle.keycap(var4,var5,field_146120_f,field_146121_g,var10,on);
               if(on)var9=UiTheme.TEXT_PRIMARY;
            } else if (this.active || this.field_146123_n || !var7 && !var8) {
               Gui.func_73734_a(var4 + 1, var5, var4 + this.field_146120_f - 1, var5 + this.field_146121_g, var10);
               Gui.func_73734_a(var4, var5 + 1, var4 + this.field_146120_f, var5 + this.field_146121_g - 1, var10);
            }

            if (this.active && var7) {
               Gui.func_73734_a(var4 + 3, var5 + this.field_146121_g - 2, var4 + this.field_146120_f - 3, var5 + this.field_146121_g, UiTheme.ACCENT_CYAN);
            }

            if (this.active && var8) {
               Gui.func_73734_a(var4, var5 + 2, var4 + 2, var5 + this.field_146121_g - 2, UiTheme.ACCENT_CYAN);
            }

            boolean var11 = var8 || this.field_146126_j.isEmpty();
            if (var11) {
               UiTheme.icon(
                  this.field_146127_k, var4 + (this.field_146126_j.isEmpty() ? (this.field_146120_f - 12) / 2 : 6), var5 + (this.field_146121_g - 12) / 2, var9
               );
            }

            if (!this.field_146126_j.isEmpty()) {
               FontRenderer var12 = var1.field_71466_p;
               int var13 = Math.max(1, this.field_146120_f - (var8 ? 26 : 5));
               String var14 = var12.func_78269_a(this.field_146126_j, var13);
               var12.func_85187_a(
                  var14, var8 ? var4 + 22 : var4 + (this.field_146120_f - var12.func_78256_a(var14)) / 2, var5 + (this.field_146121_g - 8) / 2, var9, false
               );
            }
         }
      }
   }
}
