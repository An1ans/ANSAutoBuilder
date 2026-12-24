package com.ans.aistudio.editor;

import java.util.ArrayList;
import java.util.List;

public final class CameraPath {
   public static final int MAX_KEYS = 8;
   private final List<CameraPath.Frame> frames = new ArrayList<>();

   public int size() {
      return this.frames.size();
   }

   public void add(CameraPath.Frame frame) {
      if (this.frames.size() >= 8) {
         throw new IllegalArgumentException("Max 8 keys");
      } else {
         this.frames.add(frame);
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

   public CameraPath.Frame sample(float scale, boolean flag) {
      if (this.frames.isEmpty()) {
         throw new IllegalStateException("No camera keys");
      } else if (this.frames.size() == 1) {
         return this.frames.get(0);
      } else {
         float scale2 = Math.max(0.0F, Math.min(1.0F, scale)) * (this.frames.size() - 1);
         int min2 = Math.min(this.frames.size() - 2, (int)scale2);
         float scale3 = scale2 - min2;
         if (flag) {
            scale3 = scale3 * scale3 * (3.0F - 2.0F * scale3);
         }

         CameraPath.Frame get2 = this.frames.get(min2);
         CameraPath.Frame get3 = this.frames.get(min2 + 1);
         float scale4 = ((get3.yaw - get2.yaw + 180.0F) % 360.0F + 360.0F) % 360.0F - 180.0F;
         return new CameraPath.Frame(
            get2.yaw + scale4 * scale3,
            lerp(get2.pitch, get3.pitch, scale3),
            lerp(get2.zoom, get3.zoom, scale3),
            lerp(get2.panX, get3.panX, scale3),
            lerp(get2.panY, get3.panY, scale3)
         );
      }
   }

   private static float lerp(float scale, float scale2, float scale3) {
      return scale + (scale2 - scale) * scale3;
   }

   public static CameraPath.Frame orbit(CameraPath.Frame frame, float scale) {
      return new CameraPath.Frame(frame.yaw + 360.0F * Math.max(0.0F, Math.min(1.0F, scale)), frame.pitch, frame.zoom, frame.panX, frame.panY);
   }

   public static final class Frame {
      public final float yaw;
      public final float pitch;
      public final float zoom;
      public final float panX;
      public final float panY;

      public Frame(float scale, float scale2, float scale3, float scale4, float scale5) {
         if (finite(scale) && finite(scale2) && finite(scale3) && finite(scale4) && finite(scale5) && !(scale3 <= 0.0F)) {
            this.yaw = scale;
            this.pitch = scale2;
            this.zoom = scale3;
            this.panX = scale4;
            this.panY = scale5;
         } else {
            throw new IllegalArgumentException("Invalid camera");
         }
      }

      private static boolean finite(float scale) {
         return !Float.isNaN(scale) && !Float.isInfinite(scale);
      }
   }
}
