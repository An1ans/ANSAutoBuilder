package com.ans.autobuilder.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

public final class StudioButtonHighlight {
   private StudioButtonHighlight() {
   }

   static int color(double var0) {
      return java.awt.Color.HSBtoRGB((float)(var0 / (2 * Math.PI)), 0.78f, 1f);
   }

   private static void v(Tessellator var0, int var1, int var2, int var3) {
      var0.func_78370_a(var3 >> 16 & 0xFF, var3 >> 8 & 0xFF, var3 & 0xFF, 225);
      var0.func_78377_a(var1, var2, 0.0);
   }

   private static void quad(Tessellator var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      v(var0, var1, var4, var8);
      v(var0, var3, var4, var7);
      v(var0, var3, var2, var6);
      v(var0, var1, var2, var5);
   }

   public static void draw(GuiButton var0, int var1, int var2) {
      if (var0.field_146127_k == 609 && var0.field_146124_l) {
         int var3 = var0.field_146128_h;
         int var4 = var0.field_146129_i;
         if (var1 >= 5 && var2 >= 5) {
            double var5 = System.currentTimeMillis() % 4400L * 0.0014279966607226332;
            int var7 = color(var5);
            int var8 = color(var5 + 1.6);
            int var9 = color(var5 + 3.2);
            int var10 = color(var5 + 4.8);
            GL11.glPushAttrib(24641);

            try {
               GL11.glDisable(3553);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glShadeModel(7425);
               Tessellator var11 = Tessellator.field_78398_a;
               var11.func_78382_b();
               quad(var11, var3, var4, var3 + var1, var4 + 1, var7, var8, var8, var7);
               quad(var11, var3 + var1 - 1, var4 + 1, var3 + var1, var4 + var2 - 1, var8, var8, var9, var9);
               quad(var11, var3, var4 + var2 - 1, var3 + var1, var4 + var2, var10, var9, var9, var10);
               quad(var11, var3, var4 + 1, var3 + 1, var4 + var2 - 1, var7, var7, var10, var10);
               var11.func_78381_a();
            } finally {
               GL11.glPopAttrib();
            }
         }
      }
   }
}

