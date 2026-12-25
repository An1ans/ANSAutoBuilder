package com.ans.autobuilder.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

public final class StudioButtonHighlight {
   private StudioButtonHighlight() {
   }

   static int color(double amount) {
      return DarkPurpleStyle.mix(DarkPurpleStyle.ACCENT_GLOW, 0xFFFFFF, (float)(Math.sin(amount) + 1) * 0.5F);
   }

   private static void v(Tessellator tessellator, int value, int value2, int value3) {
      tessellator.setColorRGBA(value3 >> 16 & 0xFF, value3 >> 8 & 0xFF, value3 & 0xFF, 225);
      tessellator.addVertex(value, value2, 0.0);
   }

   private static void quad(Tessellator tessellator, int value, int value2, int value3, int value4, int value5, int value6, int value7, int value8) {
      v(tessellator, value, value4, value8);
      v(tessellator, value3, value4, value7);
      v(tessellator, value3, value2, value6);
      v(tessellator, value, value2, value5);
   }

   public static void draw(GuiButton guiButton, int value, int value2) {
      if (guiButton.id == 609 && guiButton.enabled) {
         int value3 = guiButton.xPosition;
         int value4 = guiButton.yPosition;
         if (value >= 5 && value2 >= 5) {
            double currentTimeMillis2 = System.currentTimeMillis() % 4400L * 0.0014279966607226332;
            int color2 = color(currentTimeMillis2);
            int color3 = color(currentTimeMillis2 + 1.6);
            int color4 = color(currentTimeMillis2 + 3.2);
            int color5 = color(currentTimeMillis2 + 4.8);
            GL11.glPushAttrib(24641);

            try {
               GL11.glDisable(3553);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glShadeModel(7425);
               Tessellator tessellator = Tessellator.instance;
               tessellator.startDrawingQuads();
               quad(tessellator, value3, value4, value3 + value, value4 + 1, color2, color3, color3, color2);
               quad(tessellator, value3 + value - 1, value4 + 1, value3 + value, value4 + value2 - 1, color3, color3, color4, color4);
               quad(tessellator, value3, value4 + value2 - 1, value3 + value, value4 + value2, color5, color4, color4, color5);
               quad(tessellator, value3, value4 + 1, value3 + 1, value4 + value2 - 1, color2, color2, color5, color5);
               tessellator.draw();
            } finally {
               GL11.glPopAttrib();
            }
         }
      }
   }
}

