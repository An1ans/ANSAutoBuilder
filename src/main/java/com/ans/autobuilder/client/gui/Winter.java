package com.ans.autobuilder.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/** New Year dressing: falling snowflakes, snow lying on panels and a garland along their rims. Drawing only. */
@SideOnly(Side.CLIENT)
public final class Winter {
   private static final int[] BULBS = {0xFFFF9D42, 0xFF58C98B, 0xFFF0566A, 0xFFFFE3A3};
   private static final int SIDE = 64;
   private static int texture = -1;

   private Winter() {
   }

   private static float hash(int seed) {
      int h = seed * 0x9E3779B1;
      h = (h ^ h >>> 15) * 0x85EBCA6B;
      return ((h ^ h >>> 13) & 0xFFFF) / 65536F;
   }

   /** Two cells: a six-armed snowflake for near flakes and a soft dot for far ones. */
   private static int texture() {
      if (texture < 0) {
         DynamicTexture t = new DynamicTexture(SIDE * 2, SIDE);
         int[] data = t.getTextureData();
         for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++) {
            double dx = (x + 0.5) / SIDE * 2 - 1, dy = (y + 0.5) / SIDE * 2 - 1, r = Math.hypot(dx, dy);
            // Folded into one twelfth, a flake is one stem with two twigs.
            double sector = Math.PI / 3, a = Math.abs(((Math.atan2(dy, dx) + Math.PI * 2) % sector) - sector / 2);
            double along = r * Math.cos(sector / 2 - a), off = r * Math.sin(sector / 2 - a);
            double d = along > 0.9 ? 1 : off;
            for (double at : new double[] {0.36, 0.6}) {
               double u = along - at, reach = (at == 0.36 ? 0.3 : 0.24);
               double p = u * 0.5 + off * 0.866, q = Math.abs(off * 0.5 - u * 0.866);
               if (p > 0 && p < reach) d = Math.min(d, q);
            }
            data[y * SIDE * 2 + x] = alpha(Math.max(0, Math.min(1, (0.085 - d) / 0.05)));
            data[y * SIDE * 2 + SIDE + x] = alpha(Math.max(0, 1 - r) * Math.max(0, 1 - r) * 1.6);
         }
         t.updateDynamicTexture();
         texture = t.getGlTextureId();
         GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
      }
      return texture;
   }

   private static int alpha(double a) {
      return (int)(255 * Math.min(1, a)) << 24 | 0xFFFFFF;
   }

   /**
    * Position is a function of time alone, so nothing is stored or updated between frames.
    * The full snowfall goes behind panels; the front layer is a few faint flakes that leave text readable.
    */
   public static void snow(int width, int height, boolean front) {
      int count = Math.min(140, width * height / 2000);
      if (front) count /= 4;
      if (DarkPurpleStyle.profile.equals("Економний")) count /= 3;
      double time = System.nanoTime() / 1.0E9;
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
      try {
         GL11.glDisable(GL11.GL_DEPTH_TEST);
         GL11.glDisable(GL11.GL_LIGHTING);
         GL11.glDisable(GL11.GL_ALPHA_TEST);
         GL11.glEnable(GL11.GL_TEXTURE_2D);
         GL11.glEnable(GL11.GL_BLEND);
         GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
         GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture());
         Tessellator t = Tessellator.instance;
         t.startDrawingQuads();
         for (int i = 0; i < count; i++) {
            float near = hash((front ? 5000 : 0) + i * 7 + 1);
            near *= near;
            boolean flake = near > 0.22F;
            float size = flake ? 3 + near * 5 : 1.6F + near * 6, speed = 9 + near * 26;
            float y = (float)((time * speed + hash(i * 7 + 2) * 9999) % (height + 24)) - 12;
            float sway = MathHelper.sin((float)(time * (0.35F + hash(i * 7 + 3) * 0.5F) + i)) * (5 + near * 12);
            float x = hash(i * 7 + 4) * (width + 20) - 10 + sway;
            float turn = (float)(time * (hash(i * 7 + 5) - 0.5F) * 1.4 % (Math.PI * 2)) + i;
            float c = MathHelper.cos(turn) * size, s = MathHelper.sin(turn) * size;
            double u = flake ? 0 : 0.5;
            t.setColorRGBA(236, 245, 255, (int)(255 * (front ? 0.2F : flake ? 0.5F + near * 0.4F : 0.6F)));
            t.addVertexWithUV(x - c + s, y - s - c, 0, u, 0);
            t.addVertexWithUV(x - c - s, y - s + c, 0, u, 1);
            t.addVertexWithUV(x + c - s, y + s + c, 0, u + 0.5, 1);
            t.addVertexWithUV(x + c + s, y + s - c, 0, u + 0.5, 0);
         }
         t.draw();
      } finally {
         GL11.glPopAttrib();
         GL11.glColor4f(1, 1, 1, 1);
      }
   }

   /** Snow lying along an edge: an uneven drift that sits on top of the line y. */
   static void drift(int x, int y, int w, int depth) {
      DarkPurpleStyle.begin();
      for (int i = 0; i < w; i++) {
         float edge = Math.min(1, Math.min(i, w - 1 - i) / 6F);
         float wave = MathHelper.sin((x + i) * 0.21F) * 0.5F + MathHelper.sin((x + i) * 0.083F + 2) * 0.5F;
         float h = (0.45F + 0.55F * (wave * 0.5F + 0.5F)) * depth * edge;
         DarkPurpleStyle.quad(x + i, y - h, x + i + 1, y + 1, 0xFFF7FBFF, 0xFFC9DDF2);
      }
      DarkPurpleStyle.end();
   }

   /** Bulbs strung along the line y; they glow in turn. */
   public static void garland(int x, int y, int w) {
      double time = System.nanoTime() / 1.0E9;
      int n = w / 16;
      if (n < 1) return;
      float step = (float)w / n;
      DarkPurpleStyle.begin();
      for (int i = 0; i < n; i++) {
         int color = BULBS[i % BULBS.length] & 0xFFFFFF;
         int glow = (int)(110 + 100 * Math.sin(time * 1.7 + i * 1.9));
         float at = x + step * (i + 0.5F);
         DarkPurpleStyle.quad(at - 2.5F, y - 1, at + 2.5F, y + 5, color | glow / 3 << 24, color);
         DarkPurpleStyle.quad(at - 0.5F, y, at + 0.5F, y + 1, 0xFF20302A, 0xFF20302A);
         DarkPurpleStyle.quad(at - 1, y + 1, at + 1, y + 3.5F, color | 0x96 + glow / 2 << 24, color | 0x96 + glow / 2 << 24);
      }
      DarkPurpleStyle.end();
   }
}
