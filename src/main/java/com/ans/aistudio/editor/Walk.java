package com.ans.aistudio.editor;

import com.ans.aistudio.core.StudioDocument;
import org.lwjgl.input.Keyboard;

public final class Walk {
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;
   private long last;
   public boolean frozen; public int speed=2;
   public void resetTime(){last=System.nanoTime();}

   public Walk(StudioDocument var1) {
      this.x = var1.getWidth() / 2.0;
      this.z = var1.getLength() / 2.0;
      this.y = 1.0;
      double var2 = Double.MAX_VALUE;

      for (int var4 = 1; var4 < var1.getHeight(); var4++) {
         for (int var5 = 0; var5 < var1.getWidth(); var5++) {
            for (int var6 = 0; var6 < var1.getLength(); var6++) {
               if (!var1.getBlock(var5, var4 - 1, var6).isAir() && this.free(var1, var5 + 0.5, var4, var6 + 0.5)) {
                  double var7 = var5 + 0.5 - var1.getWidth() / 2.0;
                  double var9 = var6 + 0.5 - var1.getLength() / 2.0;
                  double var11 = var7 * var7 + var9 * var9 + var4 * var4;
                  if (var11 < var2) {
                     var2 = var11;
                     this.x = var5 + 0.5;
                     this.z = var6 + 0.5;
                     this.y = var4;
                  }
               }
            }
         }
      }

      if (var2 == Double.MAX_VALUE) {
         this.x = -2.0;
         this.z = var1.getLength() / 2.0;
         this.yaw = 90.0F;
      }

      this.last = System.nanoTime();
   }

   private boolean free(StudioDocument var1, double var2, double var4, double var6) {
      for (int var8 = (int)Math.floor(var2 - 0.22); var8 <= Math.floor(var2 + 0.22); var8++) {
         for (int var9 = (int)Math.floor(var4); var9 <= Math.floor(var4 + 1.78); var9++) {
            for (int var10 = (int)Math.floor(var6 - 0.22); var10 <= Math.floor(var6 + 0.22); var10++) {
               if (!var1.getBlock(var8, var9, var10).isAir()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private int axis(int var1, int var2) {
      return (Keyboard.isKeyDown(var1) ? 1 : 0) - (Keyboard.isKeyDown(var2) ? 1 : 0);
   }

   public void step(StudioDocument var1) {
      if(frozen){resetTime();return;}long var2 = System.nanoTime();
      double var4 = Math.min(0.06, (var2 - this.last) * 1.0E-9);
      this.last = var2;
      this.yaw = (float)(this.yaw + var4 * 95.0 * this.axis(205, 203));
      this.pitch = Math.max(-88.0F, Math.min(88.0F, this.pitch + (float)var4 * 85.0F * this.axis(208, 200)));
      double var6 = Math.toRadians(this.yaw);
      double var8 = var4 * 5.0 * this.axis(17, 31);
      double var10 = var4 * 5.0 * this.axis(32, 30);
      double var12 = this.x + Math.sin(var6) * var8 + Math.cos(var6) * var10;
      double var14 = this.z - Math.cos(var6) * var8 + Math.sin(var6) * var10;
      double var16 = this.y + var4 * 4.0 * this.axis(57, 42);
      x += (var12-x)*speed;
      z += (var14-z)*speed;
      y += (var16-y)*speed;
   }
}
