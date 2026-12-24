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

   public Walk(StudioDocument studioDocument) {
      this.x = studioDocument.getWidth() / 2.0;
      this.z = studioDocument.getLength() / 2.0;
      this.y = 1.0;
      double amount = Double.MAX_VALUE;

      for (int index = 1; index < studioDocument.getHeight(); index++) {
         for (int index2 = 0; index2 < studioDocument.getWidth(); index2++) {
            for (int index3 = 0; index3 < studioDocument.getLength(); index3++) {
               if (!studioDocument.getBlock(index2, index - 1, index3).isAir() && this.free(studioDocument, index2 + 0.5, index, index3 + 0.5)) {
                  double amount2 = index2 + 0.5 - studioDocument.getWidth() / 2.0;
                  double amount3 = index3 + 0.5 - studioDocument.getLength() / 2.0;
                  double amount4 = amount2 * amount2 + amount3 * amount3 + index * index;
                  if (amount4 < amount) {
                     amount = amount4;
                     this.x = index2 + 0.5;
                     this.z = index3 + 0.5;
                     this.y = index;
                  }
               }
            }
         }
      }

      if (amount == Double.MAX_VALUE) {
         this.x = -2.0;
         this.z = studioDocument.getLength() / 2.0;
         this.yaw = 90.0F;
      }

      this.last = System.nanoTime();
   }

   private boolean free(StudioDocument studioDocument, double amount, double amount2, double amount3) {
      for (int floor2 = (int)Math.floor(amount - 0.22); floor2 <= Math.floor(amount + 0.22); floor2++) {
         for (int floor3 = (int)Math.floor(amount2); floor3 <= Math.floor(amount2 + 1.78); floor3++) {
            for (int floor4 = (int)Math.floor(amount3 - 0.22); floor4 <= Math.floor(amount3 + 0.22); floor4++) {
               if (!studioDocument.getBlock(floor2, floor3, floor4).isAir()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private int axis(int index, int index2) {
      return (Keyboard.isKeyDown(index) ? 1 : 0) - (Keyboard.isKeyDown(index2) ? 1 : 0);
   }

   public void step(StudioDocument studioDocument) {
      if(frozen){resetTime();return;}long nanoTime2 = System.nanoTime();
      double min2 = Math.min(0.06, (nanoTime2 - this.last) * 1.0E-9);
      this.last = nanoTime2;
      this.yaw = (float)(this.yaw + min2 * 95.0 * this.axis(205, 203));
      this.pitch = Math.max(-88.0F, Math.min(88.0F, this.pitch + (float)min2 * 85.0F * this.axis(208, 200)));
      double radians = Math.toRadians(this.yaw);
      double amount = min2 * 5.0 * this.axis(17, 31);
      double amount2 = min2 * 5.0 * this.axis(32, 30);
      double amount3 = this.x + Math.sin(radians) * amount + Math.cos(radians) * amount2;
      double amount4 = this.z - Math.cos(radians) * amount + Math.sin(radians) * amount2;
      double amount5 = this.y + min2 * 4.0 * this.axis(57, 42);
      x += (amount3-x)*speed;
      z += (amount4-z)*speed;
      y += (amount5-y)*speed;
      // Never drift out of sight of the build.
      x = Math.max(-32.0, Math.min(studioDocument.getWidth() + 32.0, x));
      y = Math.max(-8.0, Math.min(studioDocument.getHeight() + 32.0, y));
      z = Math.max(-32.0, Math.min(studioDocument.getLength() + 32.0, z));
   }
}
