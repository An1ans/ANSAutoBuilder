package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

public class Viewport3DRenderer {
   public float yaw = 38.0F;
   public float pitch = 28.0F;
   public float zoom = 1.0F;
   public float panX = 0.0F;
   public float panY = 0.0F;
   public boolean sliceMode = false;
   public boolean showAxes = true;
   public boolean showHandles = false;
   public boolean useRealTextures = true;
   public boolean cinematic = false;
   public int viewMode = 0;
   public int cutAxis = 0;
   public int cutPlane = 0;
   public boolean cutFromHigh = true;
   private int cachedCutAxis;
   private int cachedCutPlane;
   private int cachedVisibility;
   private boolean cachedCutHigh;
   private int renderVisibility = 31;
   private static final int[] GROUP_COLORS = new int[]{12896728, 10652652, 6928610, 16176248, 10864011};
   public Viewport3DRenderer.HandleType hoveredHandle = null;
   public Viewport3DRenderer.HandleType activeHandle = null;
   public Viewport3DRenderer.PickHit hoveredHit = null;
   public boolean hasPreviewBox = false;
   public int previewMinX;
   public int previewMinY;
   public int previewMinZ;
   public int previewMaxX;
   public int previewMaxY;
   public int previewMaxZ;
   public static boolean fast = true;
   private boolean cachedFast;
   private byte[] faces = new byte[256];
   private int[] surface = new int[256];
   private int surfaceCount;
   private int cachedY;
   private long cachedRevision;
   private long cacheBuildCount;
   private long lastRenderNanos;
   private long lastCacheNanos;
   private int cachedFaceCount;
   private WeakReference<StudioDocument> cachedDoc = new WeakReference<>(null);
   public boolean grid;

   private boolean textured() {
      return this.useRealTextures && this.viewMode == 0;
   }

   private BlockEntry displayBlock(StudioDocument var1, int var2, int var3, int var4) {
      if (this.cutAxis != 0) {
         int var5 = this.cutAxis == 1 ? var2 : (this.cutAxis == 2 ? var3 : var4);
         if (this.cutFromHigh ? var5 > this.cutPlane : var5 < this.cutPlane) {
            return BlockEntry.AIR;
         }
      }

      BlockEntry var6 = var1.getBlock(var2, var3, var4);
      return this.renderVisibility != 31 && !var6.isAir() && (this.renderVisibility & 1 << StudioDocument.materialGroup(var6)) == 0 ? BlockEntry.AIR : var6;
   }

   public void resetInspection() {
      this.cutAxis = 0;
      this.cutPlane = 0;
      this.viewMode = 0;
      this.cutFromHigh = true;
   }

   private float getBaseScale(StudioDocument var1, int var2, int var3) {
      int var4 = Math.max(var1.getWidth(), Math.max(var1.getHeight(), var1.getLength()));
      return Math.min(var2, var3) * 0.62F / Math.max(1, var4) * this.zoom;
   }

   public float[] project(StudioDocument var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8) {
      float var9 = var5 + var7 * 0.5F + this.panX;
      float var10 = var6 + var8 * 0.52F + this.panY;
      float var11 = this.getBaseScale(var1, var7, var8);
      float var12 = var2 - var1.getWidth() * 0.5F;
      float var13 = var3 - var1.getHeight() * 0.5F;
      float var14 = var4 - var1.getLength() * 0.5F;
      double var15 = Math.toRadians(this.yaw);
      double var17 = Math.cos(var15);
      double var19 = Math.sin(var15);
      float var21 = (float)(var12 * var17 + var14 * var19);
      float var23 = (float)(-var12 * var19 + var14 * var17);
      double var24 = Math.toRadians(this.pitch);
      double var26 = Math.cos(var24);
      double var28 = Math.sin(var24);
      float var31 = (float)(var13 * var26 - var23 * var28);
      float var32 = (float)(var13 * var28 + var23 * var26);
      float var33 = var9 + var21 * var11;
      float var34 = var10 - var31 * var11;
      return new float[]{var33, var34, var32};
   }

   public Viewport3DRenderer.HandleType pickHandle(StudioDocument var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (this.showHandles && var1 != null) {
         Viewport3DRenderer.HandleType var8 = null;
         float var9 = 12.0F;
         float var10 = -Float.MAX_VALUE;

         for (Viewport3DRenderer.HandleType var14 : Viewport3DRenderer.HandleType.values()) {
            float var15 = var14.sx == 0 ? var1.getWidth() * 0.5F : (var14.sx > 0 ? var1.getWidth() : 0.0F);
            float var16 = var14.sy == 0 ? var1.getHeight() * 0.5F : (var14.sy > 0 ? var1.getHeight() : 0.0F);
            float var17 = var14.sz == 0 ? var1.getLength() * 0.5F : (var14.sz > 0 ? var1.getLength() : 0.0F);
            float[] var18 = this.project(var1, var15, var16, var17, var4, var5, var6, var7);
            float var19 = (float)Math.hypot(var2 - var18[0], var3 - var18[1]);
            if (var19 < var9 || Math.abs(var19 - var9) < 1.5F && var18[2] > var10) {
               var9 = var19;
               var10 = var18[2];
               var8 = var14;
            }
         }

         return var8;
      } else {
         return null;
      }
   }

   public long getCacheBuildCount() {
      return this.cacheBuildCount;
   }

   public int getCachedSurfaceCount() {
      return this.surfaceCount;
   }

   public int getCachedFaceCount() {
      return fast ? this.cachedFaceCount : -1;
   }

   public double getLastFrameMillis() {
      return this.lastRenderNanos / 1000000.0;
   }

   public double getLastCacheMillis() {
      return this.lastCacheNanos / 1000000.0;
   }

   private void updateSurface(StudioDocument var1, int var2) {
      this.renderVisibility = var1.visibilityMask();
      if (this.cachedDoc.get() != var1
         || this.cachedRevision != var1.revision()
         || this.cachedY != var2
         || this.cachedFast != fast
         || this.cachedVisibility != var1.visibilityMask()
         || this.cachedCutAxis != this.cutAxis
         || this.cachedCutPlane != this.cutPlane
         || this.cachedCutHigh != this.cutFromHigh) {
         long var3 = System.nanoTime();
         this.cacheBuildCount++;
         this.cachedFaceCount = 0;
         this.cachedFast = fast;
         this.surfaceCount = 0;
         this.cachedVisibility = var1.visibilityMask();
         this.cachedCutAxis = this.cutAxis;
         this.cachedCutPlane = this.cutPlane;
         this.cachedCutHigh = this.cutFromHigh;
         int var5 = 0;

         for (int var6 = 0; var6 <= var2; var6++) {
            for (int var7 = 0; var7 < var1.getLength(); var7++) {
               for (int var8 = 0; var8 < var1.getWidth(); var5++) {
                  BlockEntry var9 = this.displayBlock(var1, var8, var6, var7);
                  if (!var9.isAir()) {
                     boolean var10 = var9.isTransparent();
                     byte var11 = 0;
                     if (fast) {
                        if (this.isFaceVisible(var1, var8, var6 + 1, var7, var2, var10)) {
                           var11 |= 1;
                        }

                        if (this.isFaceVisible(var1, var8, var6 - 1, var7, var2, var10)) {
                           var11 |= 2;
                        }

                        if (this.isFaceVisible(var1, var8, var6, var7 - 1, var2, var10)) {
                           var11 |= 4;
                        }

                        if (this.isFaceVisible(var1, var8, var6, var7 + 1, var2, var10)) {
                           var11 |= 8;
                        }

                        if (this.isFaceVisible(var1, var8 - 1, var6, var7, var2, var10)) {
                           var11 |= 16;
                        }

                        if (this.isFaceVisible(var1, var8 + 1, var6, var7, var2, var10)) {
                           var11 |= 32;
                        }
                     }

                     if (fast
                        ? var11 != 0
                        : this.isFaceVisible(var1, var8, var6 + 1, var7, var2, var10)
                           || this.isFaceVisible(var1, var8, var6 - 1, var7, var2, var10)
                           || this.isFaceVisible(var1, var8, var6, var7 - 1, var2, var10)
                           || this.isFaceVisible(var1, var8, var6, var7 + 1, var2, var10)
                           || this.isFaceVisible(var1, var8 - 1, var6, var7, var2, var10)
                           || this.isFaceVisible(var1, var8 + 1, var6, var7, var2, var10)) {
                        if (this.surfaceCount == this.surface.length) {
                           this.surface = Arrays.copyOf(this.surface, this.surface.length * 2);
                        }

                        if (fast) {
                           if (this.surfaceCount >= this.faces.length) {
                              this.faces = Arrays.copyOf(this.faces, this.surface.length);
                           }

                           this.faces[this.surfaceCount] = (byte)(var11 | (var10 ? 64 : 0));
                           this.cachedFaceCount = this.cachedFaceCount + Integer.bitCount(var11);
                        }

                        this.surface[this.surfaceCount++] = var5;
                     }
                  }

                  var8++;
               }
            }
         }

         this.cachedDoc = new WeakReference<>(var1);
         this.cachedRevision = var1.revision();
         this.cachedY = var2;
         this.lastCacheNanos = System.nanoTime() - var3;
      }
   }

   private double[][] cameraRay(StudioDocument var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      double var8 = this.getBaseScale(var1, var6, var7);
      double var10 = (var2 - var4 - var6 * 0.5 - this.panX) / var8;
      double var12 = (var5 + var7 * 0.52 + this.panY - var3) / var8;
      double var14 = Math.sin(Math.toRadians(this.yaw));
      double var16 = Math.cos(Math.toRadians(this.yaw));
      double var18 = Math.sin(Math.toRadians(this.pitch));
      double var20 = Math.cos(Math.toRadians(this.pitch));
      return new double[][]{
         {
               var1.getWidth() * 0.5 + var16 * var10 + var14 * var18 * var12,
               var1.getHeight() * 0.5 + var20 * var12,
               var1.getLength() * 0.5 + var14 * var10 - var16 * var18 * var12
         },
         {var14 * var20, -var18, -var16 * var20}
      };
   }

   public Viewport3DRenderer.PickHit plane(StudioDocument var1, int var2, int var3, int[] var4, int var5) {
      double[][] var6 = this.cameraRay(var1, var2, var3, var4[0], var4[1], var4[2], var4[3]);
      if (Math.abs(var6[1][1]) < 1.0E-5) {
         return null;
      } else {
         double var7 = (var5 - var6[0][1]) / var6[1][1];
         int var9 = (int)Math.floor(var6[0][0] + var7 * var6[1][0]);
         int var10 = (int)Math.floor(var6[0][2] + var7 * var6[1][2]);
         return var1.inBounds(var9, var5, var10) ? new Viewport3DRenderer.PickHit(var9, var5, var10, 0, 0, 0, (float)(-var7)) : null;
      }
   }

   public Viewport3DRenderer.PickHit pickVoxel(StudioDocument var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var1 != null && var2 >= var4 && var3 >= var5 && var2 < var4 + var6 && var3 < var5 + var7) {
         this.renderVisibility = var1.visibilityMask();
         double[][] var8 = this.cameraRay(var1, var2, var3, var4, var5, var6, var7);
         double[] var9 = var8[0];
         double[] var10 = var8[1];
         double[] var11 = new double[3];
         double[] var12 = new double[3];
         int[] var13 = new int[]{var1.getWidth(), this.sliceMode ? var1.activeLayer + 1 : var1.getHeight(), var1.getLength()};
         int[] var14 = new int[3];
         int[] var15 = new int[3];
         double var16 = Double.NEGATIVE_INFINITY;
         double var18 = Double.POSITIVE_INFINITY;
         int var20 = 0;

         for (int var21 = 0; var21 < 3; var21++) {
            if (Math.abs(var10[var21]) < 1.0E-9) {
               if (var9[var21] < 0.0 || var9[var21] >= var13[var21]) {
                  return null;
               }

               var11[var21] = Double.POSITIVE_INFINITY;
            } else {
               var14[var21] = var10[var21] > 0.0 ? 1 : -1;
               double var22 = -var9[var21] / var10[var21];
               double var24 = (var13[var21] - var9[var21]) / var10[var21];
               if (Math.min(var22, var24) > var16) {
                  var16 = Math.min(var22, var24);
                  var20 = var21;
               }

               var18 = Math.min(var18, Math.max(var22, var24));
            }
         }

         if (var16 >= var18) {
            return null;
         } else {
            for (int var26 = 0; var26 < 3; var26++) {
               var15[var26] = Math.max(0, Math.min(var13[var26] - 1, (int)Math.floor(var9[var26] + var10[var26] * (var16 + 1.0E-7))));
               if (var14[var26] != 0) {
                  var12[var26] = Math.abs(1.0 / var10[var26]);
                  var11[var26] = (var15[var26] + (var14[var26] > 0 ? 1 : 0) - var9[var26]) / var10[var26];
               }
            }

            while (var16 < var18) {
               if (!this.displayBlock(var1, var15[0], var15[1], var15[2]).isAir()) {
                  return new Viewport3DRenderer.PickHit(
                     var15[0], var15[1], var15[2], var20 == 0 ? -var14[0] : 0, var20 == 1 ? -var14[1] : 0, var20 == 2 ? -var14[2] : 0, (float)(-var16)
                  );
               }

               var16 = Math.min(var11[0], Math.min(var11[1], var11[2]));

               for (int var27 = 0; var27 < 3; var27++) {
                  if (var11[var27] <= var16 + 1.0E-8) {
                     var20 = var27;
                     var15[var27] += var14[var27];
                     if (var15[var27] < 0 || var15[var27] >= var13[var27]) {
                        return null;
                     }

                     var11[var27] += var12[var27];
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private void drawGrid(StudioDocument var1, float var2) {
      int var3 = var1.getWidth();
      int var4 = var1.getLength();
      int var5 = var1.activeLayer;
      int var6 = var2 < 1.8F ? 8 : (var2 < 4.0F ? 4 : 1);
      GL11.glDisable(3553);
      GL11.glDepthMask(false);
      GL11.glLineWidth(1.0F);
      GL11.glBegin(1);

      for (int var7 = 0; var7 <= var3; var7 += var6) {
         GL11.glColor3f(0.19F, 0.25F, var7 % 8 == 0 ? 0.39F : 0.29F);
         GL11.glVertex3i(var7, var5, 0);
         GL11.glVertex3i(var7, var5, var4);
      }

      for (int var8 = 0; var8 <= var4; var8 += var6) {
         GL11.glColor3f(0.19F, 0.25F, var8 % 8 == 0 ? 0.39F : 0.29F);
         GL11.glVertex3i(0, var5, var8);
         GL11.glVertex3i(var3, var5, var8);
      }

      GL11.glEnd();
      GL11.glDepthMask(true);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void walk(StudioDocument var1, Walk var2) {
      var2.step(var1);
      Minecraft var3 = Minecraft.func_71410_x();
      GL11.glPushAttrib(1048575);
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      double var4 = 0.034;
      double var6 = var4 * var3.field_71443_c / var3.field_71440_d;
      GL11.glFrustum(-var6, var6, -var4, var4, 0.05, 1024.0);
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();

      try {
         GL11.glRotatef(var2.pitch, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(var2.yaw, 0.0F, 1.0F, 0.0F);
         GL11.glTranslated(-var2.x, -var2.y - 1.62, -var2.z);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glDisable(2912);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glClear(256);
         GL11.glDisable(3042);
         this.drawVoxelPass(var1, var1.getHeight() - 1, false);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDepthMask(false);
         this.drawVoxelPass(var1, var1.getHeight() - 1, true);
      } finally {
         GL11.glPopMatrix();
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopAttrib();
         GL11.glClear(256);
      }
   }

   public void render(StudioDocument var1, int var2, int var3, int var4, int var5) {
      if (var1 != null && var4 > 10 && var5 > 10) {
         long var6 = System.nanoTime();
         Minecraft var8 = Minecraft.func_71410_x();
         ScaledResolution var9 = new ScaledResolution(var8, var8.field_71443_c, var8.field_71440_d);
         int var10 = var9.func_78325_e();
         int var11 = var2 * var10;
         int var12 = var8.field_71440_d - (var3 + var5) * var10;
         int var13 = var4 * var10;
         int var14 = var5 * var10;
         GL11.glPushAttrib(1048575);
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         GL11.glScissor(Math.max(0, var11), Math.max(0, var12), Math.max(0, var13), Math.max(0, var14));
         float var15 = var2 + var4 * 0.5F + this.panX;
         float var16 = var3 + var5 * 0.52F + this.panY;
         float var17 = this.getBaseScale(var1, var4, var5);
         GL11.glTranslatef(var15, var16, 400.0F);
         GL11.glScalef(var17, -var17, var17);
         GL11.glRotatef(this.pitch, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(this.yaw, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-var1.getWidth() * 0.5F, -var1.getHeight() * 0.5F, -var1.getLength() * 0.5F);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glEnable(2929);
         GL11.glDepthFunc(515);
         GL11.glDepthMask(true);
         GL11.glClear(256);
         int var18 = this.sliceMode ? Math.min(var1.getHeight() - 1, var1.activeLayer) : var1.getHeight() - 1;
         if (this.grid) {
            this.drawGrid(var1, var17);
         }

         GL11.glDisable(3042);
         this.drawVoxelPass(var1, var18, false);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDepthMask(false);
         this.drawVoxelPass(var1, var18, true);
         GL11.glDepthMask(true);
         if (!this.cinematic) {
            this.drawWireBox(0.0F, 0.0F, 0.0F, var1.getWidth(), var1.getHeight(), var1.getLength(), 0.22F, 0.74F, 0.97F, 0.5F, 1.1F);
            this.drawLayerOutline(0.0F, var1.activeLayer, 0.0F, var1.getWidth(), var1.getLength(), 0.06F, 0.73F, 0.51F, 0.85F);
            if (var1.hasSelection) {
               this.drawWireBox(
                  var1.selMinX, var1.selMinY, var1.selMinZ, var1.selMaxX + 1, var1.selMaxY + 1, var1.selMaxZ + 1, 0.96F, 0.62F, 0.04F, 0.95F, 2.0F
               );
            }

            if (this.hoveredHit != null) {
               this.drawWireBox(
                  this.hoveredHit.x - 0.02F,
                  this.hoveredHit.y - 0.02F,
                  this.hoveredHit.z - 0.02F,
                  this.hoveredHit.x + 1.02F,
                  this.hoveredHit.y + 1.02F,
                  this.hoveredHit.z + 1.02F,
                  1.0F,
                  0.95F,
                  0.25F,
                  0.95F,
                  2.4F
               );
            }

            if (this.hasPreviewBox) {
               this.drawWireBox(
                  this.previewMinX - 0.03F,
                  this.previewMinY - 0.03F,
                  this.previewMinZ - 0.03F,
                  this.previewMaxX + 1.03F,
                  this.previewMaxY + 1.03F,
                  this.previewMaxZ + 1.03F,
                  0.06F,
                  0.95F,
                  0.5F,
                  0.95F,
                  2.5F
               );
            }

            if (this.showHandles) {
               float var19 = Math.max(0.45F, 7.0F / Math.max(1.0F, var17));

               for (Viewport3DRenderer.HandleType var23 : Viewport3DRenderer.HandleType.values()) {
                  float var24 = var23.sx == 0 ? var1.getWidth() * 0.5F : (var23.sx > 0 ? var1.getWidth() : 0.0F);
                  float var25 = var23.sy == 0 ? var1.getHeight() * 0.5F : (var23.sy > 0 ? var1.getHeight() : 0.0F);
                  float var26 = var23.sz == 0 ? var1.getLength() * 0.5F : (var23.sz > 0 ? var1.getLength() : 0.0F);
                  boolean var27 = var23 == this.hoveredHandle || var23 == this.activeHandle;
                  float var28;
                  float var29;
                  float var30;
                  if (var23.corner) {
                     var28 = 1.0F;
                     var29 = var27 ? 1.0F : 0.78F;
                     var30 = 0.2F;
                  } else if (var23.sx != 0) {
                     var28 = 0.96F;
                     var29 = 0.28F;
                     var30 = 0.28F;
                  } else if (var23.sy != 0) {
                     var28 = 0.16F;
                     var29 = 0.92F;
                     var30 = 0.45F;
                  } else {
                     var28 = 0.24F;
                     var29 = 0.62F;
                     var30 = 1.0F;
                  }

                  float var31 = var27 ? var19 * 1.35F : var19;
                  this.drawSolidCube(var24 - var31, var25 - var31, var26 - var31, var24 + var31, var25 + var31, var26 + var31, var28, var29, var30, 0.95F);
               }
            }

            if (var1.symmetryX) {
               float var32 = var1.getWidth() * 0.5F;
               this.drawWireBox(var32, 0.0F, 0.0F, var32, var1.getHeight(), var1.getLength(), 0.22F, 0.74F, 0.97F, 0.75F, 1.5F);
            }

            if (var1.symmetryZ) {
               float var33 = var1.getLength() * 0.5F;
               this.drawWireBox(0.0F, 0.0F, var33, var1.getWidth(), var1.getHeight(), var33, 0.06F, 0.73F, 0.51F, 0.75F, 1.5F);
            }

            if (this.showAxes) {
               this.drawAxes(var1.getWidth() * 0.25F + 2.0F);
            }
         }

         GL11.glDisable(3089);
         GL11.glDisable(2929);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         this.lastRenderNanos = System.nanoTime() - var6;
      }
   }

   private void drawVoxelPass(StudioDocument var1, int var2, boolean var3) {
      if (this.textured()) {
         GL11.glEnable(3553);
         Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
      } else {
         GL11.glDisable(3553);
      }

      if (this.viewMode == 3) {
         GL11.glPolygonMode(1032, 6913);
      }

      Tessellator var4 = Tessellator.field_78398_a;
      var4.func_78382_b();
      this.updateSurface(var1, var2);

      for (int var5 = 0; var5 < this.surfaceCount; var5++) {
         if (!fast || (this.faces[var5] & 64) != 0 == var3) {
            int var6 = this.surface[var5];
            int var7 = var6 % var1.getWidth();
            int var8 = var6 / var1.getWidth();
            int var9 = var8 % var1.getLength();
            int var10 = var8 / var1.getLength();
            BlockEntry var11 = this.displayBlock(var1, var7, var10, var9);
            if (!var11.isAir()) {
               boolean var12 = fast ? var3 : var11.isTransparent();
               if (var12 == var3) {
                  int var13 = this.textured()
                     ? 16777215
                     : (this.viewMode == 1 ? GROUP_COLORS[StudioDocument.materialGroup(var11)] : (this.viewMode >= 2 ? 7849967 : var11.getColorRGB()));
                  float var14 = this.textured() ? 1.0F : (var13 >> 16 & 0xFF) / 255.0F;
                  float var15 = this.textured() ? 1.0F : (var13 >> 8 & 0xFF) / 255.0F;
                  float var16 = this.textured() ? 1.0F : (var13 & 0xFF) / 255.0F;
                  float var17 = var12 ? 0.55F : 1.0F;
                  if (fast ? (this.faces[var5] & 1) != 0 : this.isFaceVisible(var1, var7, var10 + 1, var9, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        1,
                        var7,
                        var10 + 1,
                        var9 + 1,
                        var7 + 1,
                        var10 + 1,
                        var9 + 1,
                        var7 + 1,
                        var10 + 1,
                        var9,
                        var7,
                        var10 + 1,
                        var9,
                        var14,
                        var15,
                        var16,
                        var17,
                        1.0F
                     );
                  }

                  if (fast ? (this.faces[var5] & 2) != 0 : var10 == 0 || this.isFaceVisible(var1, var7, var10 - 1, var9, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        0,
                        var7,
                        var10,
                        var9,
                        var7 + 1,
                        var10,
                        var9,
                        var7 + 1,
                        var10,
                        var9 + 1,
                        var7,
                        var10,
                        var9 + 1,
                        var14,
                        var15,
                        var16,
                        var17,
                        0.52F
                     );
                  }

                  if (fast ? (this.faces[var5] & 4) != 0 : var9 == 0 || this.isFaceVisible(var1, var7, var10, var9 - 1, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        2,
                        var7 + 1,
                        var10,
                        var9,
                        var7,
                        var10,
                        var9,
                        var7,
                        var10 + 1,
                        var9,
                        var7 + 1,
                        var10 + 1,
                        var9,
                        var14,
                        var15,
                        var16,
                        var17,
                        0.78F
                     );
                  }

                  if (fast ? (this.faces[var5] & 8) != 0 : var9 == var1.getLength() - 1 || this.isFaceVisible(var1, var7, var10, var9 + 1, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        3,
                        var7,
                        var10,
                        var9 + 1,
                        var7 + 1,
                        var10,
                        var9 + 1,
                        var7 + 1,
                        var10 + 1,
                        var9 + 1,
                        var7,
                        var10 + 1,
                        var9 + 1,
                        var14,
                        var15,
                        var16,
                        var17,
                        0.88F
                     );
                  }

                  if (fast ? (this.faces[var5] & 16) != 0 : var7 == 0 || this.isFaceVisible(var1, var7 - 1, var10, var9, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        4,
                        var7,
                        var10,
                        var9,
                        var7,
                        var10,
                        var9 + 1,
                        var7,
                        var10 + 1,
                        var9 + 1,
                        var7,
                        var10 + 1,
                        var9,
                        var14,
                        var15,
                        var16,
                        var17,
                        0.66F
                     );
                  }

                  if (fast ? (this.faces[var5] & 32) != 0 : var7 == var1.getWidth() - 1 || this.isFaceVisible(var1, var7 + 1, var10, var9, var2, var12)) {
                     this.addFace(
                        var4,
                        var11,
                        5,
                        var7 + 1,
                        var10,
                        var9 + 1,
                        var7 + 1,
                        var10,
                        var9,
                        var7 + 1,
                        var10 + 1,
                        var9,
                        var7 + 1,
                        var10 + 1,
                        var9 + 1,
                        var14,
                        var15,
                        var16,
                        var17,
                        0.72F
                     );
                  }
               }
            }
         }
      }

      var4.func_78381_a();
      if (this.viewMode == 3) {
         GL11.glPolygonMode(1032, 6914);
      }

      GL11.glDisable(3553);
   }

   private void addFace(
      Tessellator var1,
      BlockEntry var2,
      int var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19,
      float var20
   ) {
      var1.func_78369_a(var16 * var20, var17 * var20, var18 * var20, var19);
      if (this.textured()) {
         IIcon var21 = null;

         try {
            var21 = var2.block.func_149691_a(var3, var2.meta);
         } catch (Throwable var23) {
         }

         if (var21 != null) {
            var1.func_78374_a(var4, var5, var6, var21.func_94209_e(), var21.func_94210_h());
            var1.func_78374_a(var7, var8, var9, var21.func_94212_f(), var21.func_94210_h());
            var1.func_78374_a(var10, var11, var12, var21.func_94212_f(), var21.func_94206_g());
            var1.func_78374_a(var13, var14, var15, var21.func_94209_e(), var21.func_94206_g());
            return;
         }
      }

      var1.func_78377_a(var4, var5, var6);
      var1.func_78377_a(var7, var8, var9);
      var1.func_78377_a(var10, var11, var12);
      var1.func_78377_a(var13, var14, var15);
   }

   private boolean isFaceVisible(StudioDocument var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (var3 <= var5 && var3 >= 0 && var2 >= 0 && var2 < var1.getWidth() && var4 >= 0 && var4 < var1.getLength()) {
         BlockEntry var7 = this.displayBlock(var1, var2, var3, var4);
         if (var7.isAir()) {
            return true;
         } else {
            return var6 ? false : var7.isTransparent();
         }
      } else {
         return true;
      }
   }

   private void setShadedColor(Tessellator var1, float var2, float var3, float var4, float var5, float var6) {
      var1.func_78369_a(var2 * var6, var3 * var6, var4 * var6, var5);
   }

   private void drawSolidCube(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
      GL11.glColor4f(var7, var8, var9, var10);
      GL11.glBegin(7);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glEnd();
   }

   private void drawWireBox(
      float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      GL11.glLineWidth(var11);
      GL11.glColor4f(var7, var8, var9, var10);
      GL11.glBegin(1);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var1, var2, var3);
      GL11.glVertex3f(var1, var5, var3);
      GL11.glVertex3f(var4, var2, var3);
      GL11.glVertex3f(var4, var5, var3);
      GL11.glVertex3f(var4, var2, var6);
      GL11.glVertex3f(var4, var5, var6);
      GL11.glVertex3f(var1, var2, var6);
      GL11.glVertex3f(var1, var5, var6);
      GL11.glEnd();
   }

   private void drawLayerOutline(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      GL11.glLineWidth(1.8F);
      GL11.glColor4f(var6, var7, var8, var9);
      GL11.glBegin(2);
      GL11.glVertex3f(var1, var2 + 0.02F, var3);
      GL11.glVertex3f(var1 + var4, var2 + 0.02F, var3);
      GL11.glVertex3f(var1 + var4, var2 + 0.02F, var3 + var5);
      GL11.glVertex3f(var1, var2 + 0.02F, var3 + var5);
      GL11.glEnd();
   }

   private void drawAxes(float var1) {
      GL11.glLineWidth(2.0F);
      GL11.glBegin(1);
      GL11.glColor4f(1.0F, 0.25F, 0.25F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(var1, 0.0F, 0.0F);
      GL11.glColor4f(0.25F, 1.0F, 0.25F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(0.0F, var1, 0.0F);
      GL11.glColor4f(0.3F, 0.55F, 1.0F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(0.0F, 0.0F, var1);
      GL11.glEnd();
   }

   public static enum HandleType {
      POS_X(1, 0, 0, false),
      NEG_X(-1, 0, 0, false),
      POS_Y(0, 1, 0, false),
      NEG_Y(0, -1, 0, false),
      POS_Z(0, 0, 1, false),
      NEG_Z(0, 0, -1, false),
      CORNER_PPP(1, 1, 1, true),
      CORNER_PPN(1, 1, -1, true),
      CORNER_PNP(1, -1, 1, true),
      CORNER_PNN(1, -1, -1, true),
      CORNER_NPP(-1, 1, 1, true),
      CORNER_NPN(-1, 1, -1, true),
      CORNER_NNP(-1, -1, 1, true),
      CORNER_NNN(-1, -1, -1, true);

      public final int sx;
      public final int sy;
      public final int sz;
      public final boolean corner;

      private HandleType(int nullxx, int nullxxx, int nullxxxx, boolean nullxxxxx) {
         this.sx = nullxx;
         this.sy = nullxxx;
         this.sz = nullxxxx;
         this.corner = nullxxxxx;
      }
   }

   public static class PickHit {
      public final int x;
      public final int y;
      public final int z;
      public final int nx;
      public final int ny;
      public final int nz;
      public final float depth;

      public PickHit(int var1, int var2, int var3, int var4, int var5, int var6, float var7) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.nx = var4;
         this.ny = var5;
         this.nz = var6;
         this.depth = var7;
      }
   }
}
