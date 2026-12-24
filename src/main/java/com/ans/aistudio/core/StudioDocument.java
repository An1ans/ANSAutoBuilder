package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.editor.EditorTools;
import com.github.lunatrius.schematica.Schematica;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import com.github.lunatrius.schematica.world.storage.Schematic;
import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public class StudioDocument {
   private long revision;
   private String name;
   private int width;
   private int height;
   private int length;
   private BlockEntry[] voxels;
   public int activeLayer = 0;
   public boolean hasSelection = false;
   public int selMinX;
   public int selMinY;
   public int selMinZ;
   public int selMaxX;
   public int selMaxY;
   public int selMaxZ;
   private final Deque<StudioDocument.EditAction> undoStack = new ArrayDeque<>();
   private final Deque<StudioDocument.EditAction> redoStack = new ArrayDeque<>();
   private StudioDocument.EditAction openAction = null;
   public boolean dirty = false;
   public static final int MAX_AXIS = 512;
   public static final int MAX_VOXELS = 2097152;
   public static final String[] LAYER_NAMES = new String[]{"Каркас", "Стіни", "Труби", "Освітлення", "Декор"};
   public int activeStudioLayer = 0;
   public final boolean[] layerVisible = new boolean[]{true, true, true, true, true};
   public final boolean[] layerLocked = new boolean[]{false, false, false, false, false};
   public boolean symmetryX = false;
   public boolean symmetryZ = false;
   private StudioDocument.Snapshot clipboard = null;
   private static final Map<String, Integer> materialGroups = new ConcurrentHashMap<>();

   public long revision() {
      return this.revision;
   }

   private static void validateSize(int var0, int var1, int var2) {
      if (var0 < 1 || var1 < 1 || var2 < 1 || var0 > 512 || var1 > 512 || var2 > 512 || (long)var0 * var1 * var2 > 2097152L) {
         throw new IllegalArgumentException("Допустимо до 512 на вісь і 2 097 152 блоків загалом");
      }
   }

   public StudioDocument(String var1, int var2, int var3, int var4) {
      this.name = var1 != null && !var1.isEmpty() ? var1 : "Untitled";
      validateSize(var2, var3, var4);
      this.width = var2;
      this.height = clampDim(var3);
      this.length = clampDim(var4);
      this.voxels = new BlockEntry[this.width * this.height * this.length];

      for (int var5 = 0; var5 < this.voxels.length; var5++) {
         this.voxels[var5] = BlockEntry.AIR;
      }
   }

   private static int clampDim(int var0) {
      return Math.max(1, Math.min(512, var0));
   }

   private int index(int var1, int var2, int var3) {
      return (var2 * this.length + var3) * this.width + var1;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         if (!this.name.equals(var1.trim())) {
            this.dirty = true;
            this.revision++;
         }

         this.name = var1.trim();
      }
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public int getLength() {
      return this.length;
   }

   public boolean inBounds(int var1, int var2, int var3) {
      return var1 >= 0 && var1 < this.width && var2 >= 0 && var2 < this.height && var3 >= 0 && var3 < this.length;
   }

   public BlockEntry getBlock(int var1, int var2, int var3) {
      return !this.inBounds(var1, var2, var3) ? BlockEntry.AIR : this.voxels[this.index(var1, var2, var3)];
   }

   public void setBlockRaw(int var1, int var2, int var3, BlockEntry var4) {
      if (this.inBounds(var1, var2, var3)) {
         this.voxels[this.index(var1, var2, var3)] = var4 == null ? BlockEntry.AIR : var4;
         this.revision++;
         this.dirty = true;
      }
   }

   public void beginAction(String var1) {
      this.commitAction();
      this.openAction = new StudioDocument.EditAction(var1);
   }

   public void setBlockWithHistory(int var1, int var2, int var3, BlockEntry var4) {
      if (this.inBounds(var1, var2, var3)) {
         BlockEntry var5 = var4 == null ? BlockEntry.AIR : var4;
         int var6 = this.index(var1, var2, var3);
         BlockEntry var7 = this.voxels[var6];
         if (!var7.equals(var5)) {
            this.voxels[var6] = var5;
            this.revision++;
            this.dirty = true;
            if (this.openAction != null && this.openAction.snapshot == null) {
               this.openAction.deltas.add(new StudioDocument.VoxelDelta(var1, var2, var3, var7, var5));
               if (this.openAction.deltas.size() * 6 >= this.voxels.length) {
                  StudioDocument.Snapshot var8 = this.createSnapshot();

                  for (int var9 = this.openAction.deltas.size() - 1; var9 >= 0; var9--) {
                     StudioDocument.VoxelDelta var10 = this.openAction.deltas.get(var9);
                     var8.voxels[this.index(var10.x, var10.y, var10.z)] = var10.before;
                  }

                  this.openAction.snapshot = var8;
                  this.openAction.oldName = this.name;
                  this.openAction.deltas.clear();
               }
            }
         }
      }
   }

   public void commitAction() {
      if (this.openAction != null && !this.openAction.isEmpty()) {
         this.undoStack.push(this.openAction);
         int var1 = 0;

         for (StudioDocument.EditAction var3 : this.undoStack) {
            var1 += var3.cost();
         }

         while (this.undoStack.size() > Math.max(1, StudioConfig.maxUndoHistory) || var1 > 8388608) {
            var1 -= this.undoStack.getLast().cost();
            this.undoStack.removeLast();
         }

         this.redoStack.clear();
      }

      this.openAction = null;
   }

   public void recordTransform(String var1, StudioDocument.Snapshot var2) {
      this.beginAction(var1);
      this.openAction.snapshot = var2;
      this.openAction.oldName = this.name;
      this.commitAction();
      this.clearSelection();
   }

   public void acceptGenerated(StudioDocument var1) {
      this.recordTransform("AI", this.createSnapshot());
      this.restoreSnapshot(var1.createSnapshot());
      this.name = var1.getName();
   }

   private void swapSnapshot(StudioDocument.EditAction var1) {
      if (var1.snapshot != null) {
         StudioDocument.Snapshot var2 = this.createSnapshot();
         this.restoreSnapshot(var1.snapshot);
         var1.snapshot = var2;
         String var3 = this.name;
         this.name = var1.oldName;
         var1.oldName = var3;
         this.clearSelection();
      }
   }

   public boolean canUndo() {
      return !this.undoStack.isEmpty();
   }

   public boolean canRedo() {
      return !this.redoStack.isEmpty();
   }

   public String undo() {
      this.commitAction();
      if (this.undoStack.isEmpty()) {
         return null;
      } else {
         StudioDocument.EditAction var1 = this.undoStack.pop();
         this.swapSnapshot(var1);

         for (int var2 = var1.deltas.size() - 1; var2 >= 0; var2--) {
            StudioDocument.VoxelDelta var3 = var1.deltas.get(var2);
            if (this.inBounds(var3.x, var3.y, var3.z)) {
               this.voxels[this.index(var3.x, var3.y, var3.z)] = var3.before;
            }
         }

         this.redoStack.push(var1);
         this.revision++;
         this.dirty = true;
         return var1.label;
      }
   }

   public String redo() {
      this.commitAction();
      if (this.redoStack.isEmpty()) {
         return null;
      } else {
         StudioDocument.EditAction var1 = this.redoStack.pop();
         this.swapSnapshot(var1);

         for (StudioDocument.VoxelDelta var3 : var1.deltas) {
            if (this.inBounds(var3.x, var3.y, var3.z)) {
               this.voxels[this.index(var3.x, var3.y, var3.z)] = var3.after;
            }
         }

         this.undoStack.push(var1);
         this.revision++;
         this.dirty = true;
         return var1.label;
      }
   }

   public void clearAll() {
      this.beginAction("Clear All");

      for (int var1 = 0; var1 < this.height; var1++) {
         for (int var2 = 0; var2 < this.length; var2++) {
            for (int var3 = 0; var3 < this.width; var3++) {
               this.setBlockWithHistory(var3, var1, var2, BlockEntry.AIR);
            }
         }
      }

      this.commitAction();
   }

   public void setSelection(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.hasSelection = true;
      this.selMinX = Math.max(0, Math.min(var1, var4));
      this.selMinY = Math.max(0, Math.min(var2, var5));
      this.selMinZ = Math.max(0, Math.min(var3, var6));
      this.selMaxX = Math.min(this.width - 1, Math.max(var1, var4));
      this.selMaxY = Math.min(this.height - 1, Math.max(var2, var5));
      this.selMaxZ = Math.min(this.length - 1, Math.max(var3, var6));
      if (this.selMinX > this.selMaxX || this.selMinY > this.selMaxY || this.selMinZ > this.selMaxZ) {
         this.clearSelection();
      }
   }

   public int fillSelection(BlockEntry var1) {
      if (!this.hasSelection) {
         return -1;
      } else {
         int var2 = 0;
         this.beginAction(var1.isAir() ? "Delete selection" : "Fill selection");

         for (int var3 = this.selMinY; var3 <= this.selMaxY; var3++) {
            for (int var4 = this.selMinZ; var4 <= this.selMaxZ; var4++) {
               for (int var5 = this.selMinX; var5 <= this.selMaxX; var5++) {
                  if (!this.getBlock(var5, var3, var4).equals(var1)) {
                     this.setBlockWithHistory(var5, var3, var4, var1);
                     var2++;
                  }
               }
            }
         }

         this.commitAction();
         return var2;
      }
   }

   public void clearSelection() {
      this.hasSelection = false;
   }

   public int replaceBlock(BlockEntry var1, BlockEntry var2) {
      int var3 = 0;
      this.beginAction("Replace Block");

      for (int var4 = 0; var4 < this.height; var4++) {
         for (int var5 = 0; var5 < this.length; var5++) {
            for (int var6 = 0; var6 < this.width; var6++) {
               if (this.getBlock(var6, var4, var5).equals(var1)) {
                  this.setBlockWithHistory(var6, var4, var5, var2);
                  var3++;
               }
            }
         }
      }

      this.commitAction();
      return var3;
   }

   public void rotateY90() {
      int var1 = this.length;
      int var2 = this.width;
      BlockEntry[] var3 = new BlockEntry[var1 * this.height * var2];

      for (int var4 = 0; var4 < this.height; var4++) {
         for (int var5 = 0; var5 < this.length; var5++) {
            for (int var6 = 0; var6 < this.width; var6++) {
               int var7 = this.length - 1 - var5;
               var3[(var4 * var2 + var6) * var1 + var7] = this.getBlock(var6, var4, var5);
            }
         }
      }

      this.recordTransform("Rotate", this.createSnapshot());
      this.width = var1;
      this.length = var2;
      this.voxels = var3;
      this.revision++;
      this.dirty = true;
   }

   public void flipX() {
      this.beginAction("Flip X");

      for (int var1 = 0; var1 < this.height; var1++) {
         for (int var2 = 0; var2 < this.length; var2++) {
            for (int var3 = 0; var3 < this.width / 2; var3++) {
               int var4 = this.width - 1 - var3;
               BlockEntry var5 = this.getBlock(var3, var1, var2);
               BlockEntry var6 = this.getBlock(var4, var1, var2);
               this.setBlockWithHistory(var3, var1, var2, var6);
               this.setBlockWithHistory(var4, var1, var2, var5);
            }
         }
      }

      this.commitAction();
   }

   public void flipZ() {
      this.beginAction("Flip Z");

      for (int var1 = 0; var1 < this.height; var1++) {
         for (int var2 = 0; var2 < this.length / 2; var2++) {
            int var3 = this.length - 1 - var2;

            for (int var4 = 0; var4 < this.width; var4++) {
               BlockEntry var5 = this.getBlock(var4, var1, var2);
               BlockEntry var6 = this.getBlock(var4, var1, var3);
               this.setBlockWithHistory(var4, var1, var2, var6);
               this.setBlockWithHistory(var4, var1, var3, var5);
            }
         }
      }

      this.commitAction();
   }

   public void hollowInterior() {
      ArrayList<int[]> var1 = new ArrayList<>();

      for (int var2 = 1; var2 < this.height - 1; var2++) {
         for (int var3 = 1; var3 < this.length - 1; var3++) {
            for (int var4 = 1; var4 < this.width - 1; var4++) {
               if (!this.getBlock(var4, var2, var3).isAir()
                  && !this.getBlock(var4 + 1, var2, var3).isAir()
                  && !this.getBlock(var4 - 1, var2, var3).isAir()
                  && !this.getBlock(var4, var2 + 1, var3).isAir()
                  && !this.getBlock(var4, var2 - 1, var3).isAir()
                  && !this.getBlock(var4, var2, var3 + 1).isAir()
                  && !this.getBlock(var4, var2, var3 - 1).isAir()) {
                  var1.add(new int[]{var4, var2, var3});
               }
            }
         }
      }

      this.beginAction("Hollow");

      for (int[] var6 : var1) {
         this.setBlockWithHistory(var6[0], var6[1], var6[2], BlockEntry.AIR);
      }

      this.commitAction();
   }

   public StudioDocument.Snapshot createSnapshot() {
      return new StudioDocument.Snapshot(this.width, this.height, this.length, this.voxels);
   }

   public void restoreSnapshot(StudioDocument.Snapshot var1) {
      if (var1 != null) {
         this.width = var1.width;
         this.height = var1.height;
         this.length = var1.length;
         this.voxels = (BlockEntry[])var1.voxels.clone();
         this.activeLayer = Math.min(this.activeLayer, this.height - 1);
         if (this.hasSelection && (!this.inBounds(this.selMinX, this.selMinY, this.selMinZ) || !this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ))) {
            this.clearSelection();
         }

         this.revision++;
         this.dirty = true;
      }
   }

   public void resizeScale(float var1, float var2, float var3) {
      this.scaleFromSnapshot(this.createSnapshot(), Math.round(this.width * var1), Math.round(this.height * var2), Math.round(this.length * var3));
   }

   public void scaleFromSnapshot(StudioDocument.Snapshot var1, int var2, int var3, int var4) {
      if (var1 != null) {
         int var5 = Math.max(2, Math.min(512, var2));
         int var6 = Math.max(2, Math.min(512, var3));
         int var7 = Math.max(2, Math.min(512, var4));
         long var8 = (long)var5 * var6 * var7;
         if (var8 > 2097152L) {
            double var10 = Math.cbrt(2097152.0 / var8);
            var5 = Math.max(2, (int)Math.floor(var5 * var10));
            var6 = Math.max(2, (int)Math.floor(var6 * var10));
            var7 = Math.max(2, (int)Math.floor(var7 * var10));
         }

         BlockEntry[] var17 = new BlockEntry[var5 * var6 * var7];

         for (int var11 = 0; var11 < var6; var11++) {
            int var12 = Math.min(var1.height - 1, (int)Math.floor((var11 + 0.5F) * var1.height / var6));

            for (int var13 = 0; var13 < var7; var13++) {
               int var14 = Math.min(var1.length - 1, (int)Math.floor((var13 + 0.5F) * var1.length / var7));

               for (int var15 = 0; var15 < var5; var15++) {
                  int var16 = Math.min(var1.width - 1, (int)Math.floor((var15 + 0.5F) * var1.width / var5));
                  var17[(var11 * var7 + var13) * var5 + var15] = var1.voxels[(var12 * var1.length + var14) * var1.width + var16];
               }
            }
         }

         this.width = var5;
         this.height = var6;
         this.length = var7;
         this.voxels = var17;
         this.activeLayer = Math.min(this.activeLayer, this.height - 1);
         if (this.hasSelection && (!this.inBounds(this.selMinX, this.selMinY, this.selMinZ) || !this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ))) {
            this.clearSelection();
         }

         this.openAction = null;
         this.revision++;
         this.dirty = true;
      }
   }

   public void floodFill3DLayer(int var1, int var2, int var3, BlockEntry var4) {
      if (this.inBounds(var1, var2, var3)) {
         EditorTools.floodFill2D(this, var2, var1, var3, var4);
      }
   }

   public void cycleStudioLayer() {
      this.activeStudioLayer = (this.activeStudioLayer + 1) % LAYER_NAMES.length;
   }

   public String getActiveLayerName() {
      return LAYER_NAMES[this.activeStudioLayer];
   }

   public void setBlockWithSymmetry(int var1, int var2, int var3, BlockEntry var4) {
      this.setEditableCell(var1, var2, var3, var4);
      if (this.symmetryX) {
         this.setEditableCell(this.width - 1 - var1, var2, var3, var4);
      }

      if (this.symmetryZ) {
         this.setEditableCell(var1, var2, this.length - 1 - var3, var4);
      }

      if (this.symmetryX && this.symmetryZ) {
         this.setEditableCell(this.width - 1 - var1, var2, this.length - 1 - var3, var4);
      }
   }

   private void setEditableCell(int var1, int var2, int var3, BlockEntry var4) {
      BlockEntry var5 = this.getBlock(var1, var2, var3);
      BlockEntry var6 = var4 == null ? BlockEntry.AIR : var4;
      if (this.editable(var5, var6) && (var5.isAir() || this.layerVisible[materialGroup(var5)])) {
         this.setBlockWithHistory(var1, var2, var3, var6);
      }
   }

   public boolean copySelection() {
      int var1 = this.hasSelection ? this.selMinX : 0;
      int var2 = this.hasSelection ? this.selMinY : 0;
      int var3 = this.hasSelection ? this.selMinZ : 0;
      int var4 = this.hasSelection ? this.selMaxX : this.width - 1;
      int var5 = this.hasSelection ? this.selMaxY : this.height - 1;
      int var6 = this.hasSelection ? this.selMaxZ : this.length - 1;
      int var7 = var4 - var1 + 1;
      int var8 = var5 - var2 + 1;
      int var9 = var6 - var3 + 1;
      BlockEntry[] var10 = new BlockEntry[var7 * var8 * var9];

      for (int var11 = 0; var11 < var8; var11++) {
         for (int var12 = 0; var12 < var9; var12++) {
            for (int var13 = 0; var13 < var7; var13++) {
               var10[(var11 * var9 + var12) * var7 + var13] = this.getBlock(var1 + var13, var2 + var11, var3 + var12);
            }
         }
      }

      this.clipboard = new StudioDocument.Snapshot(var7, var8, var9, var10);
      return true;
   }

   public static int materialGroup(BlockEntry var0) {
      if (var0.isAir()) {
         return 0;
      } else {
         String var1 = var0.registryName;
         Integer var2 = materialGroups.get(var1);
         if (var2 != null) {
            return var2;
         } else {
            String var3 = var1.toLowerCase(Locale.ROOT);
            int var4 = var3.contains("lamp") || var3.contains("torch") || var3.contains("light") || var3.contains("glowstone")
               ? 3
               : (
                  var3.contains("pipe") || var3.contains("cable") || var3.contains("wire") || var3.contains("conduit")
                     ? 2
                     : (
                        !var3.contains("glass") && !var3.contains("brick") && !var3.contains("plank") && !var3.contains("wall")
                           ? (
                              !var3.contains("flower")
                                    && !var3.contains("leaves")
                                    && !var3.contains("carpet")
                                    && !var3.contains("wool")
                                    && !var3.contains("banner")
                                    && !var3.contains("painting")
                                 ? 0
                                 : 4
                           )
                           : 1
                     )
               );
            if (materialGroups.size() > 4096) {
               materialGroups.clear();
            }

            materialGroups.put(var1, var4);
            return var4;
         }
      }
   }

   public int visibilityMask() {
      int var1 = 0;

      for (int var2 = 0; var2 < this.layerVisible.length; var2++) {
         if (this.layerVisible[var2]) {
            var1 |= 1 << var2;
         }
      }

      return var1;
   }

   public BlockEntry getVisibleBlock(int var1, int var2, int var3) {
      BlockEntry var4 = this.getBlock(var1, var2, var3);
      return !var4.isAir() && this.visibilityMask() != 31 && !this.layerVisible[materialGroup(var4)] ? BlockEntry.AIR : var4;
   }

   private boolean editable(BlockEntry var1, BlockEntry var2) {
      return (var1.isAir() || !this.layerLocked[materialGroup(var1)]) && (var2.isAir() || !this.layerLocked[materialGroup(var2)]);
   }

   private void requireEditable(BlockEntry var1, BlockEntry var2) {
      if (!var1.equals(var2) && !this.editable(var1, var2)) {
         throw new IllegalArgumentException("Матеріал заблоковано");
      }
   }

   private StudioDocument.Snapshot selectionSnapshot() {
      if (!this.hasSelection) {
         throw new IllegalArgumentException("Спочатку виділіть область");
      } else {
         int var1 = this.selMaxX - this.selMinX + 1;
         int var2 = this.selMaxY - this.selMinY + 1;
         int var3 = this.selMaxZ - this.selMinZ + 1;
         if (var1 > 0
            && var2 > 0
            && var3 > 0
            && this.inBounds(this.selMinX, this.selMinY, this.selMinZ)
            && this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ)) {
            BlockEntry[] var4 = new BlockEntry[var1 * var2 * var3];

            for (int var5 = 0; var5 < var2; var5++) {
               for (int var6 = 0; var6 < var3; var6++) {
                  System.arraycopy(this.voxels, this.index(this.selMinX, this.selMinY + var5, this.selMinZ + var6), var4, (var5 * var3 + var6) * var1, var1);
               }
            }

            return new StudioDocument.Snapshot(var1, var2, var3, var4);
         } else {
            throw new IllegalArgumentException("Область поза сценою");
         }
      }
   }

   public String selectionMeasure() {
      StudioDocument.Snapshot var1 = this.selectionSnapshot();
      int var2 = 0;
      HashSet var3 = new HashSet();

      for (BlockEntry var7 : var1.voxels) {
         if (!var7.isAir()) {
            var2++;
            var3.add(var7);
         }
      }

      return var1.width + " × " + var1.height + " × " + var1.length + " | " + var2 + " / " + var1.voxels.length + " | типів: " + var3.size();
   }

   private void validateDestination(StudioDocument.Snapshot var1, long var2, long var4, long var6) {
      if (var2 < 0L || var4 < 0L || var6 < 0L || var2 + var1.width > this.width || var4 + var1.height > this.height || var6 + var1.length > this.length) {
         throw new IllegalArgumentException("Результат виходить за межі сцени");
      }
   }

   private static BlockEntry at(StudioDocument.Snapshot var0, int var1, int var2, int var3) {
      return var0.voxels[(var2 * var0.length + var3) * var0.width + var1];
   }

   private boolean selected(int var1, int var2, int var3) {
      return var1 >= this.selMinX && var2 >= this.selMinY && var3 >= this.selMinZ && var1 <= this.selMaxX && var2 <= this.selMaxY && var3 <= this.selMaxZ;
   }

   public void arraySelection(int var1, int var2, int var3, int var4) {
      StudioDocument.Snapshot var5 = this.selectionSnapshot();
      if (var4 >= 1 && var4 <= 128 && (long)var4 * var5.voxels.length <= 4194304L && (var1 != 0 || var2 != 0 || var3 != 0)) {
         this.validateDestination(var5, this.selMinX + (long)var1 * var4, this.selMinY + (long)var2 * var4, this.selMinZ + (long)var3 * var4);

         for (int var6 = 0; var6 < 2; var6++) {
            if (var6 == 1) {
               this.beginAction("Array");
            }

            for (int var7 = 1; var7 <= var4; var7++) {
               for (int var8 = 0; var8 < var5.height; var8++) {
                  for (int var9 = 0; var9 < var5.length; var9++) {
                     for (int var10 = 0; var10 < var5.width; var10++) {
                        BlockEntry var11 = at(var5, var10, var8, var9);
                        if (!var11.isAir()) {
                           int var12 = this.selMinX + var1 * var7 + var10;
                           int var13 = this.selMinY + var2 * var7 + var8;
                           int var14 = this.selMinZ + var3 * var7 + var9;
                           if (var6 == 0) {
                              this.requireEditable(this.getBlock(var12, var13, var14), var11);
                           } else {
                              this.setBlockWithHistory(var12, var13, var14, var11);
                           }
                        }
                     }
                  }
               }
            }
         }

         this.commitAction();
      } else {
         throw new IllegalArgumentException("Копії 1–128, ненульовий крок, обмеження 4 млн клітин");
      }
   }

   public void moveSelection(int var1, int var2, int var3) {
      StudioDocument.Snapshot var4 = this.selectionSnapshot();
      if (var1 != 0 || var2 != 0 || var3 != 0) {
         this.validateDestination(var4, (long)this.selMinX + var1, (long)this.selMinY + var2, (long)this.selMinZ + var3);

         for (int var5 = 0; var5 < var4.height; var5++) {
            for (int var6 = 0; var6 < var4.length; var6++) {
               for (int var7 = 0; var7 < var4.width; var7++) {
                  BlockEntry var8 = at(var4, var7, var5, var6);
                  if (!var8.isAir()) {
                     int var9 = this.selMinX + var7 + var1;
                     int var10 = this.selMinY + var5 + var2;
                     int var11 = this.selMinZ + var6 + var3;
                     BlockEntry var12 = this.getBlock(var9, var10, var11);
                     if (!this.selected(var9, var10, var11) && !var12.isAir()) {
                        throw new IllegalArgumentException("Перетин з блоком за межами виділення");
                     }

                     this.requireEditable(var8, BlockEntry.AIR);
                     this.requireEditable(var12, var8);
                  }
               }
            }
         }

         this.beginAction("Move selection");

         for (int var13 = 0; var13 < var4.height; var13++) {
            for (int var15 = 0; var15 < var4.length; var15++) {
               for (int var17 = 0; var17 < var4.width; var17++) {
                  this.setBlockWithHistory(this.selMinX + var17, this.selMinY + var13, this.selMinZ + var15, BlockEntry.AIR);
               }
            }
         }

         for (int var14 = 0; var14 < var4.height; var14++) {
            for (int var16 = 0; var16 < var4.length; var16++) {
               for (int var18 = 0; var18 < var4.width; var18++) {
                  if (!at(var4, var18, var14, var16).isAir()) {
                     this.setBlockWithHistory(
                        this.selMinX + var18 + var1, this.selMinY + var14 + var2, this.selMinZ + var16 + var3, at(var4, var18, var14, var16)
                     );
                  }
               }
            }
         }

         this.commitAction();
         this.setSelection(this.selMinX + var1, this.selMinY + var2, this.selMinZ + var3, this.selMaxX + var1, this.selMaxY + var2, this.selMaxZ + var3);
      }
   }

   public Map<BlockEntry, Integer> materialCounts(boolean var1) {
      HashMap var2 = new HashMap();
      int var3 = var1 && this.hasSelection ? this.selMinX : 0;
      int var4 = var1 && this.hasSelection ? this.selMinY : 0;
      int var5 = var1 && this.hasSelection ? this.selMinZ : 0;
      int var6 = var1 && this.hasSelection ? this.selMaxX : this.width - 1;
      int var7 = var1 && this.hasSelection ? this.selMaxY : this.height - 1;
      int var8 = var1 && this.hasSelection ? this.selMaxZ : this.length - 1;

      for (int var9 = var4; var9 <= var7; var9++) {
         for (int var10 = var5; var10 <= var8; var10++) {
            for (int var11 = var3; var11 <= var6; var11++) {
               BlockEntry var12 = this.getBlock(var11, var9, var10);
               if (!var12.isAir()) {
                  Integer var13 = (Integer)var2.get(var12);
                  var2.put(var12, var13 == null ? 1 : var13 + 1);
               }
            }
         }
      }

      return var2;
   }

   public int paletteReplace(BlockEntry var1, BlockEntry var2, boolean var3) {
      if (var2 != null && !var2.isAir()) {
         if ((var3 || var1 == null) && !this.hasSelection) {
            throw new IllegalArgumentException("Спочатку виділіть область");
         } else {
            int var4 = !var3 && var1 != null ? 0 : this.selMinX;
            int var5 = !var3 && var1 != null ? 0 : this.selMinY;
            int var6 = !var3 && var1 != null ? 0 : this.selMinZ;
            int var7 = !var3 && var1 != null ? this.width - 1 : this.selMaxX;
            int var8 = !var3 && var1 != null ? this.height - 1 : this.selMaxY;
            int var9 = !var3 && var1 != null ? this.length - 1 : this.selMaxZ;
            int var10 = 0;

            for (int var11 = 0; var11 < 2; var11++) {
               if (var11 == 1) {
                  this.beginAction("Palette replace");
               }

               for (int var12 = var5; var12 <= var8; var12++) {
                  for (int var13 = var6; var13 <= var9; var13++) {
                     for (int var14 = var4; var14 <= var7; var14++) {
                        BlockEntry var15 = this.getBlock(var14, var12, var13);
                        if ((var1 == null || var15.equals(var1)) && !var15.equals(var2)) {
                           if (var11 == 0) {
                              this.requireEditable(var15, var2);
                              var10++;
                           } else {
                              this.setBlockWithHistory(var14, var12, var13, var2);
                           }
                        }
                     }
                  }
               }
            }

            this.commitAction();
            return var10;
         }
      } else {
         throw new IllegalArgumentException("Потрібен матеріал");
      }
   }

   public boolean hasClipboard() {
      return this.clipboard != null;
   }

   public void applyClipboard(int var1, int var2, int var3, int var4) {
      if (this.clipboard == null) {
         throw new IllegalArgumentException("Буфер порожній");
      } else if (var4 >= 0 && var4 <= 2) {
         this.validateDestination(this.clipboard, var1, var2, var3);
         if (var4 == 2 && !this.hasSelection) {
            throw new IllegalArgumentException("Перетин потребує виділення");
         } else {
            int var5 = var4 == 2 ? this.selMinX : var1;
            int var6 = var4 == 2 ? this.selMinY : var2;
            int var7 = var4 == 2 ? this.selMinZ : var3;
            int var8 = var4 == 2 ? this.selMaxX : var1 + this.clipboard.width - 1;
            int var9 = var4 == 2 ? this.selMaxY : var2 + this.clipboard.height - 1;
            int var10 = var4 == 2 ? this.selMaxZ : var3 + this.clipboard.length - 1;

            for (int var11 = 0; var11 < 2; var11++) {
               if (var11 == 1) {
                  this.beginAction(new String[]{"Clipboard union", "Clipboard subtract", "Clipboard intersect"}[var4]);
               }

               for (int var12 = var6; var12 <= var9; var12++) {
                  for (int var13 = var7; var13 <= var10; var13++) {
                     for (int var14 = var5; var14 <= var8; var14++) {
                        int var15 = var14 - var1;
                        int var16 = var12 - var2;
                        int var17 = var13 - var3;
                        BlockEntry var18 = var15 >= 0
                              && var16 >= 0
                              && var17 >= 0
                              && var15 < this.clipboard.width
                              && var16 < this.clipboard.height
                              && var17 < this.clipboard.length
                           ? at(this.clipboard, var15, var16, var17)
                           : BlockEntry.AIR;
                        if (var4 == 2 ? var18.isAir() : !var18.isAir()) {
                           BlockEntry var19 = var4 == 0 ? var18 : BlockEntry.AIR;
                           if (var11 == 0) {
                              this.requireEditable(this.getBlock(var14, var12, var13), var19);
                           } else {
                              this.setBlockWithHistory(var14, var12, var13, var19);
                           }
                        }
                     }
                  }
               }
            }

            this.commitAction();
         }
      } else {
         throw new IllegalArgumentException("Невідома операція");
      }
   }

   public List<String> historyLabels(boolean var1) {
      ArrayList var2 = new ArrayList();

      for (StudioDocument.EditAction var4 : var1 ? this.redoStack : this.undoStack) {
         var2.add(var4.label);
      }

      return var2;
   }

   public boolean pasteAt(int var1, int var2, int var3) {
      if (this.clipboard == null) {
         return false;
      } else {
         this.beginAction("Paste");

         for (int var4 = 0; var4 < this.clipboard.height; var4++) {
            for (int var5 = 0; var5 < this.clipboard.length; var5++) {
               for (int var6 = 0; var6 < this.clipboard.width; var6++) {
                  BlockEntry var7 = this.clipboard.voxels[(var4 * this.clipboard.length + var5) * this.clipboard.width + var6];
                  if (!var7.isAir()) {
                     this.setBlockWithHistory(var1 + var6, var2 + var4, var3 + var5, var7);
                  }
               }
            }
         }

         this.commitAction();
         return true;
      }
   }

   public int stackSelectionX(int var1) {
      if (!this.hasSelection) {
         return 0;
      } else {
         int var2 = this.selMaxX - this.selMinX + 1;
         int var3 = 0;
         this.beginAction("Stack X");

         for (int var4 = 1; var4 <= var1; var4++) {
            for (int var5 = this.selMinY; var5 <= this.selMaxY; var5++) {
               for (int var6 = this.selMinZ; var6 <= this.selMaxZ; var6++) {
                  for (int var7 = this.selMinX; var7 <= this.selMaxX; var7++) {
                     int var8 = var7 + var4 * var2;
                     if (this.inBounds(var8, var5, var6)) {
                        this.setBlockWithHistory(var8, var5, var6, this.getBlock(var7, var5, var6));
                        var3++;
                     }
                  }
               }
            }
         }

         this.commitAction();
         return var3;
      }
   }

   public int autoLight(int var1) {
      int var2 = Math.max(3, var1);
      int var3 = 0;
      BlockEntry var4 = BlockEntry.parse("minecraft:glowstone");
      this.beginAction("Auto Light");

      for (int var5 = var2 / 2; var5 < this.length; var5 += var2) {
         for (int var6 = var2 / 2; var6 < this.width; var6 += var2) {
            for (int var7 = 0; var7 < this.height - 1; var7++) {
               if (!this.getBlock(var6, var7, var5).isAir() && this.getBlock(var6, var7 + 1, var5).isAir()) {
                  this.setBlockWithHistory(var6, var7, var5, var4);
                  var3++;
                  break;
               }
            }
         }
      }

      this.commitAction();
      return var3;
   }

   public int mixFillSelection(BlockEntry[] var1) {
      if (var1 != null && var1.length != 0) {
         int var2 = this.hasSelection ? this.selMinX : 0;
         int var3 = this.hasSelection ? this.selMinY : this.activeLayer;
         int var4 = this.hasSelection ? this.selMinZ : 0;
         int var5 = this.hasSelection ? this.selMaxX : this.width - 1;
         int var6 = this.hasSelection ? this.selMaxY : this.activeLayer;
         int var7 = this.hasSelection ? this.selMaxZ : this.length - 1;
         Random var8 = new Random();
         int var9 = 0;
         this.beginAction("Mix Fill");

         for (int var10 = var3; var10 <= var6; var10++) {
            for (int var11 = var4; var11 <= var7; var11++) {
               for (int var12 = var2; var12 <= var5; var12++) {
                  this.setBlockWithHistory(var12, var10, var11, var1[var8.nextInt(var1.length)]);
                  var9++;
               }
            }
         }

         this.commitAction();
         return var9;
      } else {
         return 0;
      }
   }

   public String describeForAi() {
      StudioStats var1 = StudioStats.compute(this);
      StringBuilder var2 = new StringBuilder();
      var2.append("Current schematic: ")
         .append(this.name)
         .append(" size ")
         .append(this.width)
         .append("x")
         .append(this.height)
         .append("x")
         .append(this.length)
         .append(", solid blocks: ")
         .append(var1.solidBlocks)
         .append(". Top materials: ");
      int var3 = Math.min(5, var1.materials.size());

      for (int var4 = 0; var4 < var3; var4++) {
         if (var4 > 0) {
            var2.append(", ");
         }

         var2.append(var1.materials.get(var4).entry.getSpec()).append("(").append(var1.materials.get(var4).count).append(")");
      }

      return var2.toString();
   }

   public boolean cropToContent() {
      int var1 = this.width;
      int var2 = this.height;
      int var3 = this.length;
      int var4 = -1;
      int var5 = -1;
      int var6 = -1;

      for (int var7 = 0; var7 < this.height; var7++) {
         for (int var8 = 0; var8 < this.length; var8++) {
            for (int var9 = 0; var9 < this.width; var9++) {
               if (!this.getBlock(var9, var7, var8).isAir()) {
                  if (var9 < var1) {
                     var1 = var9;
                  }

                  if (var7 < var2) {
                     var2 = var7;
                  }

                  if (var8 < var3) {
                     var3 = var8;
                  }

                  if (var9 > var4) {
                     var4 = var9;
                  }

                  if (var7 > var5) {
                     var5 = var7;
                  }

                  if (var8 > var6) {
                     var6 = var8;
                  }
               }
            }
         }
      }

      if (var4 < var1) {
         return false;
      } else {
         int var14 = var4 - var1 + 1;
         int var15 = var5 - var2 + 1;
         int var16 = var6 - var3 + 1;
         BlockEntry[] var10 = new BlockEntry[var14 * var15 * var16];

         for (int var11 = 0; var11 < var15; var11++) {
            for (int var12 = 0; var12 < var16; var12++) {
               for (int var13 = 0; var13 < var14; var13++) {
                  var10[(var11 * var16 + var12) * var14 + var13] = this.getBlock(var1 + var13, var2 + var11, var3 + var12);
               }
            }
         }

         this.recordTransform("Crop", this.createSnapshot());
         this.width = var14;
         this.height = var15;
         this.length = var16;
         this.voxels = var10;
         this.activeLayer = Math.min(this.activeLayer, var15 - 1);
         this.revision++;
         this.dirty = true;
         return true;
      }
   }

   public ISchematic toISchematic() {
      Schematic var1 = new Schematic(new ItemStack(Blocks.field_150417_aV), this.width, this.height, this.length);

      for (int var2 = 0; var2 < this.height; var2++) {
         for (int var3 = 0; var3 < this.length; var3++) {
            for (int var4 = 0; var4 < this.width; var4++) {
               BlockEntry var5 = this.getBlock(var4, var2, var3);
               if (!var5.isAir()) {
                  var1.setBlock(var4, var2, var3, var5.block, var5.meta);
               }
            }
         }
      }

      return var1;
   }

   public boolean pushToSchematica(EntityPlayer var1) {
      try {
         ISchematic var2 = this.toISchematic();
         SchematicWorld var3 = new SchematicWorld(var2, this.name);
         var3.isRendering = true;
         ClientProxy.schematic = var3;
         if (var1 != null) {
            ClientProxy.moveSchematicToPlayer(var3);
         }

         RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var3);
         RendererSchematicGlobal.INSTANCE.refresh();
         return true;
      } catch (Throwable var4) {
         AnsAiStudio.LOG.error("Failed to push schematic to Schematica", var4);
         return false;
      }
   }

   public boolean loadFromSchematica() {
      SchematicWorld var1 = ClientProxy.schematic;
      if (var1 == null) {
         return false;
      } else {
         try {
            int var2 = var1.getWidth();
            int var3 = var1.func_72800_K();
            int var4 = var1.getLength();
            validateSize(var2, var3, var4);
            BlockEntry[] var5 = new BlockEntry[var2 * var3 * var4];

            for (int var6 = 0; var6 < var3; var6++) {
               for (int var7 = 0; var7 < var4; var7++) {
                  for (int var8 = 0; var8 < var2; var8++) {
                     Block var9 = var1.func_147439_a(var8, var6, var7);
                     int var10 = var1.func_72805_g(var8, var6, var7);
                     var5[(var6 * var4 + var7) * var2 + var8] = var9 != null && var9 != Blocks.field_150350_a ? new BlockEntry(var9, var10) : BlockEntry.AIR;
                  }
               }
            }

            this.name = var1.name != null && !var1.name.isEmpty() ? var1.name : "Imported";
            this.width = var2;
            this.height = var3;
            this.length = var4;
            this.voxels = var5;
            this.revision++;
            this.openAction = null;
            this.clearSelection();
            this.activeLayer = 0;
            this.undoStack.clear();
            this.redoStack.clear();
            this.dirty = false;
            return true;
         } catch (Throwable var11) {
            AnsAiStudio.LOG.error("Failed to import schematic from Schematica", var11);
            return false;
         }
      }
   }

   public boolean saveToSchematicFile(String var1) {
      try {
         File var2 = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.func_71410_x().field_71439_g, true);
         if (!var2.exists()) {
            var2.mkdirs();
         }

         String var3 = var1.trim().replaceAll("[^\\p{L}\\p{N}._ -]", "_");
         if (var3.isEmpty()) {
            var3 = "ANS";
         }

         if (!var3.endsWith(".schematic")) {
            var3 = var3 + ".schematic";
         }

         File var4 = new File(var2, var3);
         File var5 = File.createTempFile("ans-", ".schematic", var2);

         boolean var6;
         try {
            if (!SchematicFormat.writeToFile(var5, this.toISchematic(), Minecraft.func_71410_x().field_71441_e) || var5.length() == 0L) {
               return false;
            }

            try {
               Files.move(var5.toPath(), var4.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var11) {
               Files.move(var5.toPath(), var4.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            this.dirty = false;
            StudioPersistence.addRecent(var3);
            var6 = true;
         } finally {
            if (var5.exists()) {
               var5.delete();
            }
         }

         return var6;
      } catch (Throwable var13) {
         AnsAiStudio.LOG.error("Failed to save .schematic file", var13);
         return false;
      }
   }

   public boolean loadFromSchematicFile(File var1) {
      if (var1 != null && var1.exists()) {
         try {
            ISchematic var2 = SchematicFormat.readFromFile(var1);
            if (var2 == null) {
               return false;
            } else {
               int var3 = var2.getWidth();
               int var4 = var2.getHeight();
               int var5 = var2.getLength();
               validateSize(var3, var4, var5);
               BlockEntry[] var6 = new BlockEntry[var3 * var4 * var5];

               for (int var7 = 0; var7 < var4; var7++) {
                  for (int var8 = 0; var8 < var5; var8++) {
                     for (int var9 = 0; var9 < var3; var9++) {
                        Block var10 = var2.getBlock(var9, var7, var8);
                        int var11 = var2.getBlockMetadata(var9, var7, var8);
                        var6[(var7 * var5 + var8) * var3 + var9] = var10 != null && var10 != Blocks.field_150350_a
                           ? new BlockEntry(var10, var11)
                           : BlockEntry.AIR;
                     }
                  }
               }

               this.name = var1.getName().replace(".schematic", "");
               this.width = var3;
               this.height = var4;
               this.length = var5;
               this.voxels = var6;
               this.revision++;
               this.openAction = null;
               this.clearSelection();
               this.activeLayer = 0;
               this.undoStack.clear();
               this.redoStack.clear();
               this.dirty = false;
               return true;
            }
         } catch (Throwable var12) {
            AnsAiStudio.LOG.error("Failed to read .schematic file", var12);
            return false;
         }
      } else {
         return false;
      }
   }

   public static class EditAction {
      public final String label;
      private StudioDocument.Snapshot snapshot;
      private String oldName;
      public final List<StudioDocument.VoxelDelta> deltas = new ArrayList<>();

      int cost() {
         return this.snapshot == null ? this.deltas.size() * 6 : this.snapshot.voxels.length;
      }

      public EditAction(String var1) {
         this.label = var1;
      }

      public boolean isEmpty() {
         return this.snapshot == null && this.deltas.isEmpty();
      }
   }

   public static class Snapshot {
      public final int width;
      public final int height;
      public final int length;
      public final BlockEntry[] voxels;

      public Snapshot(int var1, int var2, int var3, BlockEntry[] var4) {
         this.width = var1;
         this.height = var2;
         this.length = var3;
         this.voxels = (BlockEntry[])var4.clone();
      }
   }

   public static class VoxelDelta {
      public final int x;
      public final int y;
      public final int z;
      public final BlockEntry before;
      public final BlockEntry after;

      public VoxelDelta(int var1, int var2, int var3, BlockEntry var4, BlockEntry var5) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.before = var4;
         this.after = var5;
      }
   }
}
