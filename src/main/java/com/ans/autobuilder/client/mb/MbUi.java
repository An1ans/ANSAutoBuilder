package com.ans.autobuilder.client.mb;

import com.ans.aistudio.gui.UiTheme;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

/** Look of the multiblock tab: a blueprint table for the model and a panel, in the colours of the theme. */
@SideOnly(Side.CLIENT)
final class MbUi {
   static int PAPER, GRID, GRID_MAJOR, PANEL, RAISED, HOVER, LINE, AMBER, OK, BAD, TEXT, MUTED;

   static void sync() {
      PANEL = UiTheme.BG_PANEL;
      RAISED = UiTheme.BG_CARD;
      HOVER = UiTheme.BORDER_PIP;
      LINE = UiTheme.BORDER_SUBTLE;
      PAPER = UiTheme.BG_BACKDROP;
      GRID = DarkPurpleStyle.mix(PAPER, HOVER, 0.28F);
      GRID_MAJOR = DarkPurpleStyle.mix(PAPER, HOVER, 0.7F);
      AMBER = UiTheme.ACCENT_CYAN;
      OK = UiTheme.ACCENT_GREEN;
      BAD = UiTheme.ACCENT_RED;
      TEXT = UiTheme.TEXT_PRIMARY;
      MUTED = UiTheme.TEXT_MUTED;
   }

   enum Style { NORMAL, PRIMARY, TAB, TAB_ON, FIELD, DANGER }

   private MbUi() {
   }

   static void blueprint(int x, int y, int w, int h) {
      Gui.drawRect(x, y, x + w, y + h, PAPER);
      for (int i = 8; i < w; i += 8) Gui.drawRect(x + i, y, x + i + 1, y + h, i % 40 == 0 ? GRID_MAJOR : GRID);
      for (int i = 8; i < h; i += 8) Gui.drawRect(x, y + i, x + w, y + i + 1, i % 40 == 0 ? GRID_MAJOR : GRID);
      border(x, y, w, h, GRID_MAJOR);
   }

   static void border(int x, int y, int w, int h, int color) {
      Gui.drawRect(x, y, x + w, y + 1, color);
      Gui.drawRect(x, y + h - 1, x + w, y + h, color);
      Gui.drawRect(x, y, x + 1, y + h, color);
      Gui.drawRect(x + w - 1, y, x + w, y + h, color);
   }

   /** A small coloured label; returns its width. */
   static int chipWidth(FontRenderer font, String text) {
      return font.getStringWidth(text) + 6;
   }

   static int chip(FontRenderer font, String text, int x, int y, int color) {
      int w = chipWidth(font, text);
      Gui.drawRect(x, y, x + w, y + 9, (color & 0xFFFFFF) | 0x30000000);
      font.drawString(text, x + 3, y + 1, color);
      return w;
   }

   /** Section heading with a rule running to the right edge. */
   static void section(FontRenderer font, String text, int x, int y, int w) {
      font.drawString(text, x, y, MUTED);
      int from = x + font.getStringWidth(text) + 4;
      Gui.drawRect(from, y + 4, x + w, y + 5, LINE);
   }

   static void tile(FontRenderer font, String label, String value, int color, int x, int y, int w) {
      Gui.drawRect(x, y, x + w, y + 21, RAISED);
      font.drawString(font.trimStringToWidth(label, w - 6), x + 4, y + 2, MUTED);
      font.drawString(font.trimStringToWidth(value, w - 6), x + 4, y + 12, color);
   }

   static void scaled(FontRenderer font, String text, int x, int y, float scale, int color) {
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, 0);
      GL11.glScalef(scale, scale, 1);
      font.drawStringWithShadow(text, 0, 0, color);
      GL11.glPopMatrix();
   }

   static final class Button extends GuiButton {
      private final Style style;

      Button(int id, int x, int y, int w, int h, String text, Style style) {
         super(id, x, y, w, h, text);
         this.style = style;
      }

      @Override
      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (!visible) return;
         field_146123_n = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
         boolean hover = field_146123_n && enabled;
         int color;
         if (style == Style.TAB || style == Style.TAB_ON) {
            boolean on = style == Style.TAB_ON;
            Gui.drawRect(xPosition, yPosition + height - (on ? 2 : 1), xPosition + width, yPosition + height, on ? AMBER : LINE);
            color = on || hover ? TEXT : enabled ? MUTED : UiTheme.TEXT_DIM;
         } else {
            color = DarkPurpleStyle.plate(xPosition, yPosition, width, height, style == Style.PRIMARY ? DarkPurpleStyle.PRIMARY
                  : style == Style.DANGER ? DarkPurpleStyle.DANGER : DarkPurpleStyle.NORMAL, enabled, hover);
         }
         DarkPurpleStyle.label(displayString, xPosition, yPosition, width, height, color);
      }
   }
}
