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

   private int left(StudioDocument studioDocument, int[] intArray) {
      return intArray[0] + (intArray[2] - studioDocument.getWidth() * this.size) / 2 + this.panX;
   }

   private int top(StudioDocument studioDocument, int[] intArray) {
      return intArray[1] + (intArray[3] - studioDocument.getLength() * this.size) / 2 + this.panZ;
   }

   void reset() {
      this.size = 8;
      this.panX = this.panZ = 0;
   }

   void zoom(int index) {
      this.size = Math.max(2, Math.min(40, this.size + (index > 0 ? 2 : -2)));
   }

   void draw(StudioDocument studioDocument, int[] intArray, int index, int index2) {
      int left2 = this.left(studioDocument, intArray);
      int top2 = this.top(studioDocument, intArray);
      int index3 = intArray[0] + intArray[2];
      int index4 = intArray[1] + intArray[3];
      int index5 = this.size >= 5 && StudioConfig.showGrid ? 1 : 0;

      for (int max2 = Math.max(0, (intArray[1] - top2) / this.size); max2 < studioDocument.getLength() && top2 + max2 * this.size < index4; max2++) {
         for (int max3 = Math.max(0, (intArray[0] - left2) / this.size); max3 < studioDocument.getWidth() && left2 + max3 * this.size < index3; max3++) {
            int index6 = left2 + max3 * this.size;
            int index7 = top2 + max2 * this.size;
            BlockEntry visibleBlock = studioDocument.getVisibleBlock(max3, studioDocument.activeLayer, max2);
            int index8 = (max3 + max2 & 1) == 0 ? -14404792 : -14866116;
            if (!visibleBlock.isAir()) {
               index8 = 0xFF000000 | visibleBlock.getColorRGB();
            } else if (StudioConfig.showOnionSkin && studioDocument.activeLayer > 0) {
               BlockEntry visibleBlock2 = studioDocument.getVisibleBlock(max3, studioDocument.activeLayer - 1, max2);
               if (!visibleBlock2.isAir()) {
                  index8 = 1761607680 | visibleBlock2.getColorRGB();
               }
            }

            int max5 = Math.max(intArray[0], index6);
            int max4 = Math.max(intArray[1], index7);
            int min2 = Math.min(index3, index6 + this.size - index5);
            int min3 = Math.min(index4, index7 + this.size - index5);
            if (min2 > max5 && min3 > max4) {
               drawRect(max5, max4, min2, min3, index8);
               if (index >= index6 && index < index6 + this.size && index2 >= index7 && index2 < index7 + this.size) {
                  drawRect(max5, max4, min2, min3, -1711276033);
               }

               if (this.tool != null
                  && max3 >= Math.min(this.x0, this.x)
                  && max3 <= Math.max(this.x0, this.x)
                  && max2 >= Math.min(this.z0, this.z)
                  && max2 <= Math.max(this.z0, this.z)) {
                  drawRect(max5, max4, min2, min3, 1610678224);
               }

               if (studioDocument.hasSelection
                  && studioDocument.activeLayer >= studioDocument.selMinY
                  && studioDocument.activeLayer <= studioDocument.selMaxY
                  && max3 >= studioDocument.selMinX
                  && max3 <= studioDocument.selMaxX
                  && max2 >= studioDocument.selMinZ
                  && max2 <= studioDocument.selMaxZ) {
                  drawRect(max5, max4, min2, min3, 1728036644);
               }
            }
         }
      }
   }

   BlockEntry press(StudioDocument studioDocument, int[] intArray, int index, int index2, int index3, ToolType toolType, BlockEntry blockEntry) {
      this.pan = index3 != 0;
      if (this.pan) {
         return blockEntry;
      } else {
         this.x0 = this.x = Math.floorDiv(index - this.left(studioDocument, intArray), this.size);
         this.z0 = this.z = Math.floorDiv(index2 - this.top(studioDocument, intArray), this.size);
         this.y = studioDocument.activeLayer;
         if (!studioDocument.inBounds(this.x, this.y, this.z)) {
            return blockEntry;
         } else if (toolType == ToolType.EYEDROPPER) {
            return studioDocument.getVisibleBlock(this.x, this.y, this.z);
         } else {
            this.tool = toolType;
            this.ink = toolType == ToolType.ERASER ? BlockEntry.AIR : blockEntry;
            if (this.brush()) {
               studioDocument.beginAction(this.tool.label);
               studioDocument.setBlockWithSymmetry(this.x, this.y, this.z, this.ink);
            }

            return blockEntry;
         }
      }
   }

   private boolean brush() {
      return this.tool == ToolType.BRUSH || this.tool == ToolType.ERASER;
   }

   void drag(StudioDocument studioDocument, int[] intArray, int index, int index2, int index3, int index4) {
      if (this.pan) {
         this.panX += index3;
         this.panZ += index4;
      } else if (this.tool != null) {
         int index5 = this.x;
         int index6 = this.z;
         this.x = Math.max(0, Math.min(studioDocument.getWidth() - 1, Math.floorDiv(index - this.left(studioDocument, intArray), this.size)));
         this.z = Math.max(0, Math.min(studioDocument.getLength() - 1, Math.floorDiv(index2 - this.top(studioDocument, intArray), this.size)));
         if (this.brush()) {
            int max2 = Math.max(Math.abs(this.x - index5), Math.abs(this.z - index6));

            for (int index7 = 1; index7 <= max2; index7++) {
               studioDocument.setBlockWithSymmetry(
                  index5 + Math.round((float)((this.x - index5) * index7) / max2), this.y, index6 + Math.round((float)((this.z - index6) * index7) / max2), this.ink
               );
            }
         }
      }
   }

   boolean release(StudioDocument studioDocument) {
      this.pan = false;
      if (this.tool == null) {
         return false;
      } else {
         switch (this.tool) {
            case BRUSH:
            case ERASER:
               studioDocument.commitAction();
               break;
            case LINE:
               EditorTools.drawLine2D(studioDocument, this.y, this.x0, this.z0, this.x, this.z, this.ink);
               break;
            case RECT:
            case RECT_HOLLOW:
               EditorTools.drawRect2D(studioDocument, this.y, this.x0, this.z0, this.x, this.z, this.ink, this.tool == ToolType.RECT_HOLLOW);
               break;
            case CIRCLE:
            case CIRCLE_HOLLOW:
               EditorTools.drawCircle2D(
                  studioDocument,
                  this.y,
                  this.x0,
                  this.z0,
                  (int)Math.round(Math.hypot(this.x - this.x0, this.z - this.z0)),
                  this.ink,
                  this.tool == ToolType.CIRCLE_HOLLOW
               );
               break;
            case SELECT:
               studioDocument.setSelection(this.x0, this.y, this.z0, this.x, this.y, this.z);
               break;
            case FILL:
               EditorTools.floodFill2D(studioDocument, this.y, this.x0, this.z0, this.ink);
         }

         this.tool = null;
         return true;
      }
   }
}
