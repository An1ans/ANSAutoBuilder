package com.ans.aistudio.editor;

import java.util.ArrayList;
import java.util.List;

public final class CameraPath {
   public static final int MAX_KEYS = 8;
   private final List<CameraPath.Frame> frames = new ArrayList<>();

   public int size() {
      return this.frames.size();
   }

   public void add(CameraPath.Frame var1) {
      if (this.frames.size() >= 8) {
         throw new IllegalArgumentException("Max 8 keys");
      } else {
         this.frames.add(var1);
      }
   }

   public void removeLast() {
      if (!this.frames.isEmpty()) {
         this.frames.remove(this.frames.size() - 1);
      }
   }

   public void clear() {
      this.frames.clear();
   }

   public CameraPath.Frame sample(float var1, boolean var2) {
      if (this.frames.isEmpty()) {
         throw new IllegalStateException("No camera keys");
      } else if (this.frames.size() == 1) {
         return this.frames.get(0);
      } else {
         float var3 = Math.max(0.0F, Math.min(1.0F, var1)) * (this.frames.size() - 1);
         int var4 = Math.min(this.frames.size() - 2, (int)var3);
         float var5 = var3 - var4;
         if (var2) {
            var5 = var5 * var5 * (3.0F - 2.0F * var5);
         }

         CameraPath.Frame var6 = this.frames.get(var4);
         CameraPath.Frame var7 = this.frames.get(var4 + 1);
         float var8 = ((var7.yaw - var6.yaw + 180.0F) % 360.0F + 360.0F) % 360.0F - 180.0F;
         return new CameraPath.Frame(
            var6.yaw + var8 * var5,
            lerp(var6.pitch, var7.pitch, var5),
            lerp(var6.zoom, var7.zoom, var5),
            lerp(var6.panX, var7.panX, var5),
            lerp(var6.panY, var7.panY, var5)
         );
      }
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   public static CameraPath.Frame orbit(CameraPath.Frame var0, float var1) {
      return new CameraPath.Frame(var0.yaw + 360.0F * Math.max(0.0F, Math.min(1.0F, var1)), var0.pitch, var0.zoom, var0.panX, var0.panY);
   }

   public static final class Frame {
      public final float yaw;
      public final float pitch;
      public final float zoom;
      public final float panX;
      public final float panY;

      public Frame(float var1, float var2, float var3, float var4, float var5) {
         if (finite(var1) && finite(var2) && finite(var3) && finite(var4) && finite(var5) && !(var3 <= 0.0F)) {
            this.yaw = var1;
            this.pitch = var2;
            this.zoom = var3;
            this.panX = var4;
            this.panY = var5;
         } else {
            throw new IllegalArgumentException("Invalid camera");
         }
      }

      private static boolean finite(float var0) {
         return !Float.isNaN(var0) && !Float.isInfinite(var0);
      }
   }
}
