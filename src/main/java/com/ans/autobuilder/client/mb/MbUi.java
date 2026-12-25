package com.ans.autobuilder.client.mb;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

/** Look of the multiblock tab: a blueprint table for the model, graphite panel, amber for the one main action. */
@SideOnly(Side.CLIENT)
final class MbUi {
   static final int PAPER = 0xFF0F2538, GRID = 0xFF17344C, GRID_MAJOR = 0xFF21496A;
   static final int PANEL = 0xFF181B20, RAISED = 0xFF252A32, HOVER = 0xFF323945, LINE = 0xFF363D48;
   static final int AMBER = 0xFFF2A93B, OK = 0xFF5CD68A, BAD = 0xFFF0605D;
   static final int TEXT = 0xFFE8ECF1, MUTED = 0xFF8A95A3, INK = 0xFF1A1206;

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
   static int chip(FontRenderer font, String text, int x, int y, int color) {
      int w = font.getStringWidth(text) + 6;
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
         int fill = style == Style.PRIMARY ? enabled ? hover ? 0xFFFFC066 : AMBER : RAISED
               : style == Style.FIELD ? PANEL : hover ? HOVER : style == Style.TAB || style == Style.TAB_ON ? PANEL : RAISED;
         Gui.drawRect(xPosition, yPosition, xPosition + width, yPosition + height, fill);
         if (style == Style.FIELD) border(xPosition, yPosition, width, height, hover ? AMBER : LINE);
         if (style == Style.TAB || style == Style.TAB_ON) {
            Gui.drawRect(xPosition, yPosition + height - (style == Style.TAB_ON ? 2 : 1), xPosition + width, yPosition + height,
                  style == Style.TAB_ON ? AMBER : LINE);
         }
         int color = style == Style.PRIMARY && enabled ? INK
               : style == Style.DANGER ? BAD
               : style == Style.TAB ? enabled ? hover ? TEXT : MUTED : LINE
               : style == Style.FIELD || enabled ? TEXT : 0xFF5A636F;
         mc.fontRenderer.drawString(displayString, xPosition + (width - mc.fontRenderer.getStringWidth(displayString)) / 2,
               yPosition + (height - 8) / 2, color);
      }
   }
}
