package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.EditorTools;
import com.ans.aistudio.editor.ToolType;
import net.minecraft.client.gui.Gui;

final class LayerCanvas extends Gui {
   private int size = 8;
   private int panX;
   private int panZ;
   private int x0;
   private int z0;
   private int x;
   private int z;
   private int y;
   private ToolType tool;
   private BlockEntry ink;
   private boolean pan;

   private int left(StudioDocument var1, int[] var2) {
      return var2[0] + (var2[2] - var1.getWidth() * this.size) / 2 + this.panX;
   }

   private int top(StudioDocument var1, int[] var2) {
      return var2[1] + (var2[3] - var1.getLength() * this.size) / 2 + this.panZ;
   }

   void reset() {
      this.size = 8;
      this.panX = this.panZ = 0;
   }

   void zoom(int var1) {
      this.size = Math.max(2, Math.min(40, this.size + (var1 > 0 ? 2 : -2)));
   }

   void draw(StudioDocument var1, int[] var2, int var3, int var4) {
      int var5 = this.left(var1, var2);
      int var6 = this.top(var1, var2);
      int var7 = var2[0] + var2[2];
      int var8 = var2[1] + var2[3];
      int var9 = this.size >= 5 && StudioConfig.showGrid ? 1 : 0;

      for (int var10 = Math.max(0, (var2[1] - var6) / this.size); var10 < var1.getLength() && var6 + var10 * this.size < var8; var10++) {
         for (int var11 = Math.max(0, (var2[0] - var5) / this.size); var11 < var1.getWidth() && var5 + var11 * this.size < var7; var11++) {
            int var12 = var5 + var11 * this.size;
            int var13 = var6 + var10 * this.size;
            BlockEntry var14 = var1.getVisibleBlock(var11, var1.activeLayer, var10);
            int var15 = (var11 + var10 & 1) == 0 ? -14404792 : -14866116;
            if (!var14.isAir()) {
               var15 = 0xFF000000 | var14.getColorRGB();
            } else if (StudioConfig.showOnionSkin && var1.activeLayer > 0) {
               BlockEntry var16 = var1.getVisibleBlock(var11, var1.activeLayer - 1, var10);
               if (!var16.isAir()) {
                  var15 = 1761607680 | var16.getColorRGB();
               }
            }

            int var20 = Math.max(var2[0], var12);
            int var17 = Math.max(var2[1], var13);
            int var18 = Math.min(var7, var12 + this.size - var9);
            int var19 = Math.min(var8, var13 + this.size - var9);
            if (var18 > var20 && var19 > var17) {
               func_73734_a(var20, var17, var18, var19, var15);
               if (var3 >= var12 && var3 < var12 + this.size && var4 >= var13 && var4 < var13 + this.size) {
                  func_73734_a(var20, var17, var18, var19, -1711276033);
               }

               if (this.tool != null
                  && var11 >= Math.min(this.x0, this.x)
                  && var11 <= Math.max(this.x0, this.x)
                  && var10 >= Math.min(this.z0, this.z)
                  && var10 <= Math.max(this.z0, this.z)) {
                  func_73734_a(var20, var17, var18, var19, 1610678224);
               }

               if (var1.hasSelection
                  && var1.activeLayer >= var1.selMinY
                  && var1.activeLayer <= var1.selMaxY
                  && var11 >= var1.selMinX
                  && var11 <= var1.selMaxX
                  && var10 >= var1.selMinZ
                  && var10 <= var1.selMaxZ) {
                  func_73734_a(var20, var17, var18, var19, 1728036644);
               }
            }
         }
      }
   }

   BlockEntry press(StudioDocument var1, int[] var2, int var3, int var4, int var5, ToolType var6, BlockEntry var7) {
      this.pan = var5 != 0;
      if (this.pan) {
         return var7;
      } else {
         this.x0 = this.x = Math.floorDiv(var3 - this.left(var1, var2), this.size);
         this.z0 = this.z = Math.floorDiv(var4 - this.top(var1, var2), this.size);
         this.y = var1.activeLayer;
         if (!var1.inBounds(this.x, this.y, this.z)) {
            return var7;
         } else if (var6 == ToolType.EYEDROPPER) {
            return var1.getVisibleBlock(this.x, this.y, this.z);
         } else {
            this.tool = var6;
            this.ink = var6 == ToolType.ERASER ? BlockEntry.AIR : var7;
            if (this.brush()) {
               var1.beginAction(this.tool.label);
               var1.setBlockWithSymmetry(this.x, this.y, this.z, this.ink);
            }

            return var7;
         }
      }
   }

   private boolean brush() {
      return this.tool == ToolType.BRUSH || this.tool == ToolType.ERASER;
   }

   void drag(StudioDocument var1, int[] var2, int var3, int var4, int var5, int var6) {
      if (this.pan) {
         this.panX += var5;
         this.panZ += var6;
      } else if (this.tool != null) {
         int var7 = this.x;
         int var8 = this.z;
         this.x = Math.max(0, Math.min(var1.getWidth() - 1, Math.floorDiv(var3 - this.left(var1, var2), this.size)));
         this.z = Math.max(0, Math.min(var1.getLength() - 1, Math.floorDiv(var4 - this.top(var1, var2), this.size)));
         if (this.brush()) {
            int var9 = Math.max(Math.abs(this.x - var7), Math.abs(this.z - var8));

            for (int var10 = 1; var10 <= var9; var10++) {
               var1.setBlockWithSymmetry(
                  var7 + Math.round((float)((this.x - var7) * var10) / var9), this.y, var8 + Math.round((float)((this.z - var8) * var10) / var9), this.ink
               );
            }
         }
      }
   }

   boolean release(StudioDocument var1) {
      this.pan = false;
      if (this.tool == null) {
         return false;
      } else {
         switch (this.tool) {
            case BRUSH:
            case ERASER:
               var1.commitAction();
               break;
            case LINE:
               EditorTools.drawLine2D(var1, this.y, this.x0, this.z0, this.x, this.z, this.ink);
               break;
            case RECT:
            case RECT_HOLLOW:
               EditorTools.drawRect2D(var1, this.y, this.x0, this.z0, this.x, this.z, this.ink, this.tool == ToolType.RECT_HOLLOW);
               break;
            case CIRCLE:
            case CIRCLE_HOLLOW:
               EditorTools.drawCircle2D(
                  var1,
                  this.y,
                  this.x0,
                  this.z0,
                  (int)Math.round(Math.hypot(this.x - this.x0, this.z - this.z0)),
                  this.ink,
                  this.tool == ToolType.CIRCLE_HOLLOW
               );
               break;
            case SELECT:
               var1.setSelection(this.x0, this.y, this.z0, this.x, this.y, this.z);
               break;
            case FILL:
               EditorTools.floodFill2D(var1, this.y, this.x0, this.z0, this.ink);
         }

         this.tool = null;
         return true;
      }
   }
}
