package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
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

   /** Tilt while dragging: never under the model. */
   public static float orbit(float pitch) {
      return Math.max(0.0F, Math.min(89.0F, pitch));
   }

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
   private static final Queue<Integer> DEAD_LISTS = new ConcurrentLinkedQueue<>();
   private int lists;
   private final long[] listKeys = {-1, -1};

   private boolean textured() {
      return this.useRealTextures && this.viewMode == 0;
   }

   private BlockEntry displayBlock(StudioDocument studioDocument, int index, int index2, int index3) {
      if (this.cutAxis != 0) {
         int index4 = this.cutAxis == 1 ? index : (this.cutAxis == 2 ? index2 : index3);
         if (this.cutFromHigh ? index4 > this.cutPlane : index4 < this.cutPlane) {
            return BlockEntry.AIR;
         }
      }

      BlockEntry block2 = studioDocument.getBlock(index, index2, index3);
      return this.renderVisibility != 31 && !block2.isAir() && (this.renderVisibility & 1 << StudioDocument.materialGroup(block2)) == 0 ? BlockEntry.AIR : block2;
   }

   public void resetInspection() {
      this.cutAxis = 0;
      this.cutPlane = 0;
      this.viewMode = 0;
      this.cutFromHigh = true;
   }

   private float getBaseScale(StudioDocument studioDocument, int index, int index2) {
      double across = Math.max(1.0, Math.hypot(studioDocument.getWidth(), studioDocument.getLength()));
      // the same scale at every tilt, so turning never makes the build jump
      double up = Math.hypot(studioDocument.getHeight(), across * 0.7);
      return (float)Math.min(index * 0.92 / across, index2 * 0.88 / up) * this.zoom;
   }

   /** Turns the camera back to the default corner with the whole build in view. */
   public void fit() {
      this.yaw = 38.0F;
      this.pitch = 28.0F;
      this.zoom = 1.0F;
      this.panX = this.panY = 0.0F;
   }

   public float[] project(StudioDocument studioDocument, float scale, float scale2, float scale3, int index, int index2, int index3, int index4) {
      float scale4 = index + index3 * 0.5F + this.panX;
      float scale5 = index2 + index4 * 0.5F + this.panY;
      float baseScale = this.getBaseScale(studioDocument, index3, index4);
      float scale6 = scale - studioDocument.getWidth() * 0.5F;
      float scale7 = scale2 - studioDocument.getHeight() * 0.5F;
      float scale8 = scale3 - studioDocument.getLength() * 0.5F;
      double radians = Math.toRadians(this.yaw);
      double cos2 = Math.cos(radians);
      double sin2 = Math.sin(radians);
      float scale9 = (float)(scale6 * cos2 + scale8 * sin2);
      float scale10 = (float)(-scale6 * sin2 + scale8 * cos2);
      double radians2 = Math.toRadians(this.pitch);
      double cos3 = Math.cos(radians2);
      double sin3 = Math.sin(radians2);
      float scale11 = (float)(scale7 * cos3 - scale10 * sin3);
      float scale12 = (float)(scale7 * sin3 + scale10 * cos3);
      float scale13 = scale4 + scale9 * baseScale;
      float scale14 = scale5 - scale11 * baseScale;
      return new float[]{scale13, scale14, scale12};
   }

   public Viewport3DRenderer.HandleType pickHandle(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6) {
      if (this.showHandles && studioDocument != null) {
         Viewport3DRenderer.HandleType handleType = null;
         float scale = 12.0F;
         float scale2 = -Float.MAX_VALUE;

         for (Viewport3DRenderer.HandleType handleType2 : Viewport3DRenderer.HandleType.values()) {
            float scale3 = handleType2.sx == 0 ? studioDocument.getWidth() * 0.5F : (handleType2.sx > 0 ? studioDocument.getWidth() : 0.0F);
            float scale4 = handleType2.sy == 0 ? studioDocument.getHeight() * 0.5F : (handleType2.sy > 0 ? studioDocument.getHeight() : 0.0F);
            float scale5 = handleType2.sz == 0 ? studioDocument.getLength() * 0.5F : (handleType2.sz > 0 ? studioDocument.getLength() : 0.0F);
            float[] project2 = this.project(studioDocument, scale3, scale4, scale5, index3, index4, index5, index6);
            float hypot2 = (float)Math.hypot(index - project2[0], index2 - project2[1]);
            if (hypot2 < scale || Math.abs(hypot2 - scale) < 1.5F && project2[2] > scale2) {
               scale = hypot2;
               scale2 = project2[2];
               handleType = handleType2;
            }
         }

         return handleType;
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

   private void updateSurface(StudioDocument studioDocument, int index) {
      this.renderVisibility = studioDocument.visibilityMask();
      if (this.cachedDoc.get() != studioDocument
         || this.cachedRevision != studioDocument.revision()
         || this.cachedY != index
         || this.cachedFast != fast
         || this.cachedVisibility != studioDocument.visibilityMask()
         || this.cachedCutAxis != this.cutAxis
         || this.cachedCutPlane != this.cutPlane
         || this.cachedCutHigh != this.cutFromHigh) {
         long nanoTime2 = System.nanoTime();
         this.cacheBuildCount++;
         this.cachedFaceCount = 0;
         this.cachedFast = fast;
         this.surfaceCount = 0;
         this.cachedVisibility = studioDocument.visibilityMask();
         this.cachedCutAxis = this.cutAxis;
         this.cachedCutPlane = this.cutPlane;
         this.cachedCutHigh = this.cutFromHigh;
         int index2 = 0;

         for (int index3 = 0; index3 <= index; index3++) {
            for (int index4 = 0; index4 < studioDocument.getLength(); index4++) {
               for (int index5 = 0; index5 < studioDocument.getWidth(); index2++) {
                  BlockEntry displayBlock2 = this.displayBlock(studioDocument, index5, index3, index4);
                  if (!displayBlock2.isAir()) {
                     // stairs, fences and the like must also be drawn next to each other
                     boolean transparent = displayBlock2.isTransparent() && (displayBlock2.block instanceof net.minecraft.block.BlockLeavesBase || !BlockModels.shaped(displayBlock2));
                     byte value = 0;
                     if (fast) {
                        if (this.isFaceVisible(studioDocument, index5, index3 + 1, index4, index, transparent)) {
                           value |= 1;
                        }

                        if (this.isFaceVisible(studioDocument, index5, index3 - 1, index4, index, transparent)) {
                           value |= 2;
                        }

                        if (this.isFaceVisible(studioDocument, index5, index3, index4 - 1, index, transparent)) {
                           value |= 4;
                        }

                        if (this.isFaceVisible(studioDocument, index5, index3, index4 + 1, index, transparent)) {
                           value |= 8;
                        }

                        if (this.isFaceVisible(studioDocument, index5 - 1, index3, index4, index, transparent)) {
                           value |= 16;
                        }

                        if (this.isFaceVisible(studioDocument, index5 + 1, index3, index4, index, transparent)) {
                           value |= 32;
                        }
                     }

                     if (fast
                        ? value != 0
                        : this.isFaceVisible(studioDocument, index5, index3 + 1, index4, index, transparent)
                           || this.isFaceVisible(studioDocument, index5, index3 - 1, index4, index, transparent)
                           || this.isFaceVisible(studioDocument, index5, index3, index4 - 1, index, transparent)
                           || this.isFaceVisible(studioDocument, index5, index3, index4 + 1, index, transparent)
                           || this.isFaceVisible(studioDocument, index5 - 1, index3, index4, index, transparent)
                           || this.isFaceVisible(studioDocument, index5 + 1, index3, index4, index, transparent)) {
                        if (this.surfaceCount == this.surface.length) {
                           this.surface = Arrays.copyOf(this.surface, this.surface.length * 2);
                        }

                        if (fast) {
                           if (this.surfaceCount >= this.faces.length) {
                              this.faces = Arrays.copyOf(this.faces, this.surface.length);
                           }

                           this.faces[this.surfaceCount] = (byte)(value | (displayBlock2.isTransparent() ? 64 : 0));
                           this.cachedFaceCount = this.cachedFaceCount + Integer.bitCount(value);
                        }

                        this.surface[this.surfaceCount++] = index2;
                     }
                  }

                  index5++;
               }
            }
         }

         this.cachedDoc = new WeakReference<>(studioDocument);
         this.cachedRevision = studioDocument.revision();
         this.cachedY = index;
         this.lastCacheNanos = System.nanoTime() - nanoTime2;
      }
   }

   private double[][] cameraRay(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6) {
      double baseScale = this.getBaseScale(studioDocument, index5, index6);
      double amount = (index - index3 - index5 * 0.5 - this.panX) / baseScale;
      double amount2 = (index4 + index6 * 0.5 + this.panY - index2) / baseScale;
      double sin2 = Math.sin(Math.toRadians(this.yaw));
      double cos2 = Math.cos(Math.toRadians(this.yaw));
      double sin3 = Math.sin(Math.toRadians(this.pitch));
      double cos3 = Math.cos(Math.toRadians(this.pitch));
      return new double[][]{
         {
               studioDocument.getWidth() * 0.5 + cos2 * amount + sin2 * sin3 * amount2,
               studioDocument.getHeight() * 0.5 + cos3 * amount2,
               studioDocument.getLength() * 0.5 + sin2 * amount - cos2 * sin3 * amount2
         },
         {sin2 * cos3, -sin3, -cos2 * cos3}
      };
   }

   public Viewport3DRenderer.PickHit plane(StudioDocument studioDocument, int index, int index2, int[] intArray, int index3) {
      double[][] cameraRay2 = this.cameraRay(studioDocument, index, index2, intArray[0], intArray[1], intArray[2], intArray[3]);
      if (Math.abs(cameraRay2[1][1]) < 1.0E-5) {
         return null;
      } else {
         double amount = (index3 - cameraRay2[0][1]) / cameraRay2[1][1];
         int floor2 = (int)Math.floor(cameraRay2[0][0] + amount * cameraRay2[1][0]);
         int floor3 = (int)Math.floor(cameraRay2[0][2] + amount * cameraRay2[1][2]);
         return studioDocument.inBounds(floor2, index3, floor3) ? new Viewport3DRenderer.PickHit(floor2, index3, floor3, 0, 0, 0, (float)(-amount)) : null;
      }
   }

   /** The cell of a horizontal plane under the mouse, also outside of the scene. */
   public int[] ground(StudioDocument doc, int mouseX, int mouseY, int[] view, int y) {
      double[][] ray = this.cameraRay(doc, mouseX, mouseY, view[0], view[1], view[2], view[3]);
      if (Math.abs(ray[1][1]) < 0.05) return null;
      double t = (y + 1 - ray[0][1]) / ray[1][1];
      return new int[]{(int)Math.floor(ray[0][0] + t * ray[1][0]), y, (int)Math.floor(ray[0][2] + t * ray[1][2])};
   }

   /** Keeps the picture still when the scene is swapped for one that has grown by dx and dz towards the origin. */
   public void keep(StudioDocument from, StudioDocument to, int dx, int dz, int[] view) {
      float x = from.getWidth() * 0.5F, y = from.getHeight() * 0.5F, z = from.getLength() * 0.5F;
      float[] before = this.project(from, x, y, z, view[0], view[1], view[2], view[3]);
      this.zoom *= this.getBaseScale(from, view[2], view[3]) / this.getBaseScale(to, view[2], view[3]);
      float[] after = this.project(to, x + dx, y, z + dz, view[0], view[1], view[2], view[3]);
      this.panX += before[0] - after[0];
      this.panY += before[1] - after[1];
   }

   public Viewport3DRenderer.PickHit pickVoxel(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6) {
      if (studioDocument != null && index >= index3 && index2 >= index4 && index < index3 + index5 && index2 < index4 + index6) {
         this.renderVisibility = studioDocument.visibilityMask();
         double[][] cameraRay2 = this.cameraRay(studioDocument, index, index2, index3, index4, index5, index6);
         double[] doubleArray = cameraRay2[0];
         double[] doubleArray2 = cameraRay2[1];
         double[] doubleArray3 = new double[3];
         double[] doubleArray4 = new double[3];
         int[] intArray = new int[]{studioDocument.getWidth(), this.sliceMode ? studioDocument.activeLayer + 1 : studioDocument.getHeight(), studioDocument.getLength()};
         int[] intArray2 = new int[3];
         int[] intArray3 = new int[3];
         double amount = Double.NEGATIVE_INFINITY;
         double amount2 = Double.POSITIVE_INFINITY;
         int index7 = 0;

         for (int index8 = 0; index8 < 3; index8++) {
            if (Math.abs(doubleArray2[index8]) < 1.0E-9) {
               if (doubleArray[index8] < 0.0 || doubleArray[index8] >= intArray[index8]) {
                  return null;
               }

               doubleArray3[index8] = Double.POSITIVE_INFINITY;
            } else {
               intArray2[index8] = doubleArray2[index8] > 0.0 ? 1 : -1;
               double amount3 = -doubleArray[index8] / doubleArray2[index8];
               double amount4 = (intArray[index8] - doubleArray[index8]) / doubleArray2[index8];
               if (Math.min(amount3, amount4) > amount) {
                  amount = Math.min(amount3, amount4);
                  index7 = index8;
               }

               amount2 = Math.min(amount2, Math.max(amount3, amount4));
            }
         }

         if (amount >= amount2) {
            return null;
         } else {
            for (int index9 = 0; index9 < 3; index9++) {
               intArray3[index9] = Math.max(0, Math.min(intArray[index9] - 1, (int)Math.floor(doubleArray[index9] + doubleArray2[index9] * (amount + 1.0E-7))));
               if (intArray2[index9] != 0) {
                  doubleArray4[index9] = Math.abs(1.0 / doubleArray2[index9]);
                  doubleArray3[index9] = (intArray3[index9] + (intArray2[index9] > 0 ? 1 : 0) - doubleArray[index9]) / doubleArray2[index9];
               }
            }

            while (amount < amount2) {
               if (!this.displayBlock(studioDocument, intArray3[0], intArray3[1], intArray3[2]).isAir()) {
                  return new Viewport3DRenderer.PickHit(
                     intArray3[0], intArray3[1], intArray3[2], index7 == 0 ? -intArray2[0] : 0, index7 == 1 ? -intArray2[1] : 0, index7 == 2 ? -intArray2[2] : 0, (float)(-amount)
                  );
               }

               amount = Math.min(doubleArray3[0], Math.min(doubleArray3[1], doubleArray3[2]));

               for (int index10 = 0; index10 < 3; index10++) {
                  if (doubleArray3[index10] <= amount + 1.0E-8) {
                     index7 = index10;
                     intArray3[index10] += intArray2[index10];
                     if (intArray3[index10] < 0 || intArray3[index10] >= intArray[index10]) {
                        return null;
                     }

                     doubleArray3[index10] += doubleArray4[index10];
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   private void drawGrid(StudioDocument studioDocument, float scale) {
      int width = studioDocument.getWidth();
      int length2 = studioDocument.getLength();
      int activeLayer2 = studioDocument.activeLayer;
      int index = scale < 1.8F ? 8 : (scale < 4.0F ? 4 : 1);
      GL11.glDisable(3553);
      GL11.glDepthMask(false);
      GL11.glLineWidth(1.0F);
      GL11.glBegin(1);

      for (int index2 = 0; index2 <= width; index2 += index) {
         GL11.glColor3f(0.19F, 0.25F, index2 % 8 == 0 ? 0.39F : 0.29F);
         GL11.glVertex3i(index2, activeLayer2, 0);
         GL11.glVertex3i(index2, activeLayer2, length2);
      }

      for (int index3 = 0; index3 <= length2; index3 += index) {
         GL11.glColor3f(0.19F, 0.25F, index3 % 8 == 0 ? 0.39F : 0.29F);
         GL11.glVertex3i(0, activeLayer2, index3);
         GL11.glVertex3i(width, activeLayer2, index3);
      }

      GL11.glEnd();
      GL11.glDepthMask(true);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void walk(StudioDocument studioDocument, Walk walk2) {
      walk2.step(studioDocument);
      Minecraft minecraft2 = Minecraft.getMinecraft();
      GL11.glPushAttrib(1048575);
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      double amount = 0.034;
      double amount2 = amount * minecraft2.displayWidth / minecraft2.displayHeight;
      GL11.glFrustum(-amount2, amount2, -amount, amount, 0.05, 1024.0);
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();

      try {
         GL11.glRotatef(walk2.pitch, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(walk2.yaw, 0.0F, 1.0F, 0.0F);
         GL11.glTranslated(-walk2.x, -walk2.y - 1.62, -walk2.z);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glDisable(2912);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glClear(256);
         GL11.glDisable(3042);
         this.drawVoxelPass(studioDocument, studioDocument.getHeight() - 1, false);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         this.drawVoxelPass(studioDocument, studioDocument.getHeight() - 1, true);
      } finally {
         GL11.glPopMatrix();
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopAttrib();
         GL11.glClear(256);
      }
   }

   public void render(StudioDocument studioDocument, int index, int index2, int index3, int index4) {
      if (studioDocument != null && index3 > 10 && index4 > 10) {
         long nanoTime2 = System.nanoTime();
         for (Integer dead; (dead = DEAD_LISTS.poll()) != null; ) GL11.glDeleteLists(dead, 2);
         Minecraft minecraft2 = Minecraft.getMinecraft();
         ScaledResolution scaledResolution = new ScaledResolution(minecraft2, minecraft2.displayWidth, minecraft2.displayHeight);
         int scaleFactor = scaledResolution.getScaleFactor();
         int index5 = index * scaleFactor;
         int index6 = minecraft2.displayHeight - (index2 + index4) * scaleFactor;
         int index7 = index3 * scaleFactor;
         int index8 = index4 * scaleFactor;
         GL11.glPushAttrib(1048575);
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         GL11.glScissor(Math.max(0, index5), Math.max(0, index6), Math.max(0, index7), Math.max(0, index8));
         float scale = index + index3 * 0.5F + this.panX;
         float scale2 = index2 + index4 * 0.5F + this.panY;
         float baseScale = this.getBaseScale(studioDocument, index3, index4);
         GL11.glTranslatef(scale, scale2, 400.0F);
         GL11.glScalef(baseScale, -baseScale, baseScale);
         GL11.glRotatef(this.pitch, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(this.yaw, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(-studioDocument.getWidth() * 0.5F, -studioDocument.getHeight() * 0.5F, -studioDocument.getLength() * 0.5F);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glEnable(2929);
         GL11.glDepthFunc(515);
         GL11.glDepthMask(true);
         GL11.glClear(256);
         int index9 = this.sliceMode ? Math.min(studioDocument.getHeight() - 1, studioDocument.activeLayer) : studioDocument.getHeight() - 1;
         if (this.grid) {
            this.drawGrid(studioDocument, baseScale);
         }

         GL11.glDisable(3042);
         this.drawVoxelPass(studioDocument, index9, false);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         this.drawVoxelPass(studioDocument, index9, true);
         if (!this.cinematic) {
            this.drawWireBox(0.0F, 0.0F, 0.0F, studioDocument.getWidth(), studioDocument.getHeight(), studioDocument.getLength(), 0.22F, 0.74F, 0.97F, 0.5F, 1.1F);
            this.drawLayerOutline(0.0F, studioDocument.activeLayer, 0.0F, studioDocument.getWidth(), studioDocument.getLength(), 0.06F, 0.73F, 0.51F, 0.85F);
            if (studioDocument.hasSelection) {
               this.drawWireBox(
                  studioDocument.selMinX, studioDocument.selMinY, studioDocument.selMinZ, studioDocument.selMaxX + 1, studioDocument.selMaxY + 1, studioDocument.selMaxZ + 1, 0.96F, 0.62F, 0.04F, 0.95F, 2.0F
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
               float max2 = Math.max(0.45F, 7.0F / Math.max(1.0F, baseScale));

               for (Viewport3DRenderer.HandleType handleType : Viewport3DRenderer.HandleType.values()) {
                  float scale3 = handleType.sx == 0 ? studioDocument.getWidth() * 0.5F : (handleType.sx > 0 ? studioDocument.getWidth() : 0.0F);
                  float scale4 = handleType.sy == 0 ? studioDocument.getHeight() * 0.5F : (handleType.sy > 0 ? studioDocument.getHeight() : 0.0F);
                  float scale5 = handleType.sz == 0 ? studioDocument.getLength() * 0.5F : (handleType.sz > 0 ? studioDocument.getLength() : 0.0F);
                  boolean flag = handleType == this.hoveredHandle || handleType == this.activeHandle;
                  float scale6;
                  float scale7;
                  float scale8;
                  if (handleType.corner) {
                     scale6 = 1.0F;
                     scale7 = flag ? 1.0F : 0.78F;
                     scale8 = 0.2F;
                  } else if (handleType.sx != 0) {
                     scale6 = 0.96F;
                     scale7 = 0.28F;
                     scale8 = 0.28F;
                  } else if (handleType.sy != 0) {
                     scale6 = 0.16F;
                     scale7 = 0.92F;
                     scale8 = 0.45F;
                  } else {
                     scale6 = 0.24F;
                     scale7 = 0.62F;
                     scale8 = 1.0F;
                  }

                  float scale9 = flag ? max2 * 1.35F : max2;
                  this.drawSolidCube(scale3 - scale9, scale4 - scale9, scale5 - scale9, scale3 + scale9, scale4 + scale9, scale5 + scale9, scale6, scale7, scale8, 0.95F);
               }
            }

            if (studioDocument.symmetryX) {
               float scale10 = studioDocument.getWidth() * 0.5F;
               this.drawWireBox(scale10, 0.0F, 0.0F, scale10, studioDocument.getHeight(), studioDocument.getLength(), 0.22F, 0.74F, 0.97F, 0.75F, 1.5F);
            }

            if (studioDocument.symmetryZ) {
               float scale11 = studioDocument.getLength() * 0.5F;
               this.drawWireBox(0.0F, 0.0F, scale11, studioDocument.getWidth(), studioDocument.getHeight(), scale11, 0.06F, 0.73F, 0.51F, 0.75F, 1.5F);
            }

            if (this.showAxes) {
               this.drawAxes(studioDocument.getWidth() * 0.25F + 2.0F);
            }
         }

         GL11.glDisable(3089);
         GL11.glDisable(2929);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
         this.lastRenderNanos = System.nanoTime() - nanoTime2;
      }
   }

   private void drawVoxelPass(StudioDocument studioDocument, int index, boolean flag) {
      if (this.textured()) {
         GL11.glEnable(3553);
         GL11.glEnable(3008);
         Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      } else {
         GL11.glDisable(3553);
      }

      if (this.viewMode == 3) {
         GL11.glPolygonMode(1032, 6913);
      }

      this.updateSurface(studioDocument, index);
      int pass = flag ? 1 : 0;
      long key = this.cacheBuildCount * 8 + Math.min(this.viewMode, 3) * 2 + (this.textured() ? 1 : 0);
      if (this.lists == 0) this.lists = GL11.glGenLists(2);
      if (this.listKeys[pass] != key) {
         this.listKeys[pass] = key;
         GL11.glNewList(this.lists + pass, GL11.GL_COMPILE);
         this.drawFaces(studioDocument, index, flag);
         GL11.glEndList();
      }

      GL11.glCallList(this.lists + pass);
      if (this.viewMode == 3) {
         GL11.glPolygonMode(1032, 6914);
      }

      GL11.glDisable(3553);
   }

   /** Lists can only be deleted on the render thread, so the collector just queues them. */
   @Override
   protected void finalize() {
      if (this.lists != 0) DEAD_LISTS.add(this.lists);
   }

   private void drawFaces(StudioDocument studioDocument, int index, boolean flag) {
      Tessellator instance2 = Tessellator.instance;
      int[] models = new int[96];
      int modelCount = 0;
      instance2.startDrawingQuads();

      for (int index2 = 0; index2 < this.surfaceCount; index2++) {
         if (!fast || (this.faces[index2] & 64) != 0 == flag) {
            int index3 = this.surface[index2];
            int index4 = index3 % studioDocument.getWidth();
            int index5 = index3 / studioDocument.getWidth();
            int index6 = index5 % studioDocument.getLength();
            int index7 = index5 / studioDocument.getLength();
            BlockEntry displayBlock2 = this.displayBlock(studioDocument, index4, index7, index6);
            if (!displayBlock2.isAir()) {
               boolean flag2 = fast ? flag : displayBlock2.isTransparent();
               if (flag2 == flag && this.textured() && BlockModels.shaped(displayBlock2)) {
                  if (modelCount == models.length) models = Arrays.copyOf(models, modelCount * 2);
                  models[modelCount++] = index4;
                  models[modelCount++] = index7;
                  models[modelCount++] = index6;
               } else if (flag2 == flag) {
                  int index8 = this.textured()
                     ? 16777215
                     : (this.viewMode == 1 ? GROUP_COLORS[StudioDocument.materialGroup(displayBlock2)] : (this.viewMode >= 2 ? 7849967 : displayBlock2.getColorRGB()));
                  float scale = this.textured() ? 1.0F : (index8 >> 16 & 0xFF) / 255.0F;
                  float scale2 = this.textured() ? 1.0F : (index8 >> 8 & 0xFF) / 255.0F;
                  float scale3 = this.textured() ? 1.0F : (index8 & 0xFF) / 255.0F;
                  float scale4 = flag2 ? 0.55F : 1.0F;
                  if (fast ? (this.faces[index2] & 1) != 0 : this.isFaceVisible(studioDocument, index4, index7 + 1, index6, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        1,
                        index4,
                        index7 + 1,
                        index6 + 1,
                        index4 + 1,
                        index7 + 1,
                        index6 + 1,
                        index4 + 1,
                        index7 + 1,
                        index6,
                        index4,
                        index7 + 1,
                        index6,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        1.0F
                     );
                  }

                  if (fast ? (this.faces[index2] & 2) != 0 : index7 == 0 || this.isFaceVisible(studioDocument, index4, index7 - 1, index6, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        0,
                        index4,
                        index7,
                        index6,
                        index4 + 1,
                        index7,
                        index6,
                        index4 + 1,
                        index7,
                        index6 + 1,
                        index4,
                        index7,
                        index6 + 1,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        0.52F
                     );
                  }

                  if (fast ? (this.faces[index2] & 4) != 0 : index6 == 0 || this.isFaceVisible(studioDocument, index4, index7, index6 - 1, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        2,
                        index4 + 1,
                        index7,
                        index6,
                        index4,
                        index7,
                        index6,
                        index4,
                        index7 + 1,
                        index6,
                        index4 + 1,
                        index7 + 1,
                        index6,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        0.78F
                     );
                  }

                  if (fast ? (this.faces[index2] & 8) != 0 : index6 == studioDocument.getLength() - 1 || this.isFaceVisible(studioDocument, index4, index7, index6 + 1, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        3,
                        index4,
                        index7,
                        index6 + 1,
                        index4 + 1,
                        index7,
                        index6 + 1,
                        index4 + 1,
                        index7 + 1,
                        index6 + 1,
                        index4,
                        index7 + 1,
                        index6 + 1,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        0.88F
                     );
                  }

                  if (fast ? (this.faces[index2] & 16) != 0 : index4 == 0 || this.isFaceVisible(studioDocument, index4 - 1, index7, index6, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        4,
                        index4,
                        index7,
                        index6,
                        index4,
                        index7,
                        index6 + 1,
                        index4,
                        index7 + 1,
                        index6 + 1,
                        index4,
                        index7 + 1,
                        index6,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        0.66F
                     );
                  }

                  if (fast ? (this.faces[index2] & 32) != 0 : index4 == studioDocument.getWidth() - 1 || this.isFaceVisible(studioDocument, index4 + 1, index7, index6, index, flag2)) {
                     this.addFace(
                        instance2,
                        displayBlock2,
                        5,
                        index4 + 1,
                        index7,
                        index6 + 1,
                        index4 + 1,
                        index7,
                        index6,
                        index4 + 1,
                        index7 + 1,
                        index6,
                        index4 + 1,
                        index7 + 1,
                        index6 + 1,
                        scale,
                        scale2,
                        scale3,
                        scale4,
                        0.72F
                     );
                  }
               }
            }
         }
      }

      instance2.draw();
      if (modelCount > 0) {
         new BlockModels() {
            @Override
            BlockEntry at(int x, int y, int z) {
               return y > index ? BlockEntry.AIR : Viewport3DRenderer.this.displayBlock(studioDocument, x, y, z);
            }
         }.draw(models, modelCount);
      }
   }

   private void addFace(
      Tessellator tessellator,
      BlockEntry blockEntry,
      int index,
      float scale,
      float scale2,
      float scale3,
      float scale4,
      float scale5,
      float scale6,
      float scale7,
      float scale8,
      float scale9,
      float scale10,
      float scale11,
      float scale12,
      float scale13,
      float scale14,
      float scale15,
      float scale16,
      float scale17
   ) {
      tessellator.setColorRGBA_F(scale13 * scale17, scale14 * scale17, scale15 * scale17, scale16);
      if (this.textured()) {
         IIcon iIcon = null;

         try {
            BlockEntry look = blockEntry.look();
            // shortcut: shapes are drawn as full cubes of their material, like stairs and slabs here
            iIcon = look.block.getIcon(index, look.meta);
         } catch (Throwable throwable) {
         }

         if (iIcon != null) {
            if (index == 1 && blockEntry.block == net.minecraft.init.Blocks.grass) tessellator.setColorOpaque_I(0x91BD59);
            tessellator.addVertexWithUV(scale, scale2, scale3, iIcon.getMinU(), iIcon.getMaxV());
            tessellator.addVertexWithUV(scale4, scale5, scale6, iIcon.getMaxU(), iIcon.getMaxV());
            tessellator.addVertexWithUV(scale7, scale8, scale9, iIcon.getMaxU(), iIcon.getMinV());
            tessellator.addVertexWithUV(scale10, scale11, scale12, iIcon.getMinU(), iIcon.getMinV());
            return;
         }
      }

      tessellator.addVertex(scale, scale2, scale3);
      tessellator.addVertex(scale4, scale5, scale6);
      tessellator.addVertex(scale7, scale8, scale9);
      tessellator.addVertex(scale10, scale11, scale12);
   }

   private boolean isFaceVisible(StudioDocument studioDocument, int index, int index2, int index3, int index4, boolean flag) {
      if (index2 <= index4 && index2 >= 0 && index >= 0 && index < studioDocument.getWidth() && index3 >= 0 && index3 < studioDocument.getLength()) {
         BlockEntry displayBlock2 = this.displayBlock(studioDocument, index, index2, index3);
         if (displayBlock2.isAir()) {
            return true;
         } else {
            return flag ? false : displayBlock2.isTransparent();
         }
      } else {
         return true;
      }
   }

   private void setShadedColor(Tessellator tessellator, float scale, float scale2, float scale3, float scale4, float scale5) {
      tessellator.setColorRGBA_F(scale * scale5, scale2 * scale5, scale3 * scale5, scale4);
   }

   private void drawSolidCube(float scale, float scale2, float scale3, float scale4, float scale5, float scale6, float scale7, float scale8, float scale9, float scale10) {
      GL11.glColor4f(scale7, scale8, scale9, scale10);
      GL11.glBegin(7);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glEnd();
   }

   private void drawWireBox(
      float scale, float scale2, float scale3, float scale4, float scale5, float scale6, float scale7, float scale8, float scale9, float scale10, float scale11
   ) {
      GL11.glLineWidth(scale11);
      GL11.glColor4f(scale7, scale8, scale9, scale10);
      GL11.glBegin(1);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale, scale2, scale3);
      GL11.glVertex3f(scale, scale5, scale3);
      GL11.glVertex3f(scale4, scale2, scale3);
      GL11.glVertex3f(scale4, scale5, scale3);
      GL11.glVertex3f(scale4, scale2, scale6);
      GL11.glVertex3f(scale4, scale5, scale6);
      GL11.glVertex3f(scale, scale2, scale6);
      GL11.glVertex3f(scale, scale5, scale6);
      GL11.glEnd();
   }

   private void drawLayerOutline(float scale, float scale2, float scale3, float scale4, float scale5, float scale6, float scale7, float scale8, float scale9) {
      GL11.glLineWidth(1.8F);
      GL11.glColor4f(scale6, scale7, scale8, scale9);
      GL11.glBegin(2);
      GL11.glVertex3f(scale, scale2 + 0.02F, scale3);
      GL11.glVertex3f(scale + scale4, scale2 + 0.02F, scale3);
      GL11.glVertex3f(scale + scale4, scale2 + 0.02F, scale3 + scale5);
      GL11.glVertex3f(scale, scale2 + 0.02F, scale3 + scale5);
      GL11.glEnd();
   }

   private void drawAxes(float scale) {
      GL11.glLineWidth(2.0F);
      GL11.glBegin(1);
      GL11.glColor4f(1.0F, 0.25F, 0.25F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(scale, 0.0F, 0.0F);
      GL11.glColor4f(0.25F, 1.0F, 0.25F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(0.0F, scale, 0.0F);
      GL11.glColor4f(0.3F, 0.55F, 1.0F, 1.0F);
      GL11.glVertex3f(0.0F, 0.0F, 0.0F);
      GL11.glVertex3f(0.0F, 0.0F, scale);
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

      public PickHit(int index, int index2, int index3, int index4, int index5, int index6, float scale) {
         this.x = index;
         this.y = index2;
         this.z = index3;
         this.nx = index4;
         this.ny = index5;
         this.nz = index6;
         this.depth = scale;
      }
   }
}
