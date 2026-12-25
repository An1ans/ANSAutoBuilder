package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.editor.EditorTools;
import com.ans.aistudio.editor.Plan;
import com.ans.aistudio.editor.Turn;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

   private static void validateSize(int value226, int value227, int value228) {
      if (value226 < 1 || value227 < 1 || value228 < 1 || value226 > 512 || value227 > 512 || value228 > 512 || (long)value226 * value227 * value228 > 2097152L) {
         throw new IllegalArgumentException("Допустимо до 512 на вісь і 2 097 152 блоків загалом");
      }
   }

   public StudioDocument(String string94, int value226, int value227, int value228) {
      this.name = string94 != null && !string94.isEmpty() ? string94 : "Untitled";
      validateSize(value226, value227, value228);
      this.width = value226;
      this.height = clampDim(value227);
      this.length = clampDim(value228);
      this.voxels = new BlockEntry[this.width * this.height * this.length];

      for (int index297 = 0; index297 < this.voxels.length; index297++) {
         this.voxels[index297] = BlockEntry.AIR;
      }
   }

   private static int clampDim(int value226) {
      return Math.max(1, Math.min(512, value226));
   }

   private int index(int value226, int value227, int value228) {
      return (value227 * this.length + value228) * this.width + value226;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String string94) {
      if (string94 != null && !string94.trim().isEmpty()) {
         if (!this.name.equals(string94.trim())) {
            this.dirty = true;
            this.revision++;
         }

         this.name = string94.trim();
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

   public boolean inBounds(int value226, int value227, int value228) {
      return value226 >= 0 && value226 < this.width && value227 >= 0 && value227 < this.height && value228 >= 0 && value228 < this.length;
   }

   public BlockEntry getBlock(int value226, int value227, int value228) {
      return !this.inBounds(value226, value227, value228) ? BlockEntry.AIR : this.voxels[this.index(value226, value227, value228)];
   }

   public void setBlockRaw(int value226, int value227, int value228, BlockEntry blockEntry57) {
      if (this.inBounds(value226, value227, value228)) {
         this.voxels[this.index(value226, value227, value228)] = blockEntry57 == null ? BlockEntry.AIR : blockEntry57;
         this.revision++;
         this.dirty = true;
      }
   }

   public void beginAction(String string94) {
      this.commitAction();
      this.openAction = new StudioDocument.EditAction(string94);
   }

   public void setBlockWithHistory(int value226, int value227, int value228, BlockEntry blockEntry57) {
      if (this.inBounds(value226, value227, value228)) {
         BlockEntry blockEntry58 = blockEntry57 == null ? BlockEntry.AIR : blockEntry57;
         int value229 = this.index(value226, value227, value228);
         BlockEntry blockEntry59 = this.voxels[value229];
         if (!blockEntry59.equals(blockEntry58)) {
            this.voxels[value229] = blockEntry58;
            this.revision++;
            this.dirty = true;
            if (this.openAction != null && this.openAction.snapshot == null) {
               this.openAction.deltas.add(new StudioDocument.VoxelDelta(value226, value227, value228, blockEntry59, blockEntry58));
               if (this.openAction.deltas.size() * 6 >= this.voxels.length) {
                  StudioDocument.Snapshot snapshot4 = this.createSnapshot();

                  for (int index297 = this.openAction.deltas.size() - 1; index297 >= 0; index297--) {
                     StudioDocument.VoxelDelta voxelDelta = this.openAction.deltas.get(index297);
                     snapshot4.voxels[this.index(voxelDelta.x, voxelDelta.y, voxelDelta.z)] = voxelDelta.before;
                  }

                  this.openAction.snapshot = snapshot4;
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
         int value226 = 0;

         for (StudioDocument.EditAction editAction : this.undoStack) {
            value226 += editAction.cost();
         }

         while (this.undoStack.size() > Math.max(1, StudioConfig.maxUndoHistory) || value226 > 8388608) {
            value226 -= this.undoStack.getLast().cost();
            this.undoStack.removeLast();
         }

         this.redoStack.clear();
      }

      this.openAction = null;
   }

   public void recordTransform(String string94, StudioDocument.Snapshot snapshot4) {
      this.beginAction(string94);
      this.openAction.snapshot = snapshot4;
      this.openAction.oldName = this.name;
      this.commitAction();
      this.clearSelection();
   }

   public void acceptGenerated(StudioDocument studioDocument29) {
      this.recordTransform("AI", this.createSnapshot());
      this.restoreSnapshot(studioDocument29.createSnapshot());
      this.name = studioDocument29.getName();
      this.ownFile = studioDocument29.ownFile;
   }

   private void swapSnapshot(StudioDocument.EditAction editAction) {
      if (editAction.snapshot != null) {
         StudioDocument.Snapshot snapshot4 = this.createSnapshot();
         this.restoreSnapshot(editAction.snapshot);
         editAction.snapshot = snapshot4;
         String string94 = this.name;
         this.name = editAction.oldName;
         editAction.oldName = string94;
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
         StudioDocument.EditAction editAction = this.undoStack.pop();
         this.swapSnapshot(editAction);

         for (int index297 = editAction.deltas.size() - 1; index297 >= 0; index297--) {
            StudioDocument.VoxelDelta voxelDelta = editAction.deltas.get(index297);
            if (this.inBounds(voxelDelta.x, voxelDelta.y, voxelDelta.z)) {
               this.voxels[this.index(voxelDelta.x, voxelDelta.y, voxelDelta.z)] = voxelDelta.before;
            }
         }

         this.redoStack.push(editAction);
         this.revision++;
         this.dirty = true;
         return editAction.label;
      }
   }

   public String redo() {
      this.commitAction();
      if (this.redoStack.isEmpty()) {
         return null;
      } else {
         StudioDocument.EditAction editAction = this.redoStack.pop();
         this.swapSnapshot(editAction);

         for (StudioDocument.VoxelDelta voxelDelta : editAction.deltas) {
            if (this.inBounds(voxelDelta.x, voxelDelta.y, voxelDelta.z)) {
               this.voxels[this.index(voxelDelta.x, voxelDelta.y, voxelDelta.z)] = voxelDelta.after;
            }
         }

         this.undoStack.push(editAction);
         this.revision++;
         this.dirty = true;
         return editAction.label;
      }
   }

   public void clearAll() {
      this.beginAction("Clear All");

      for (int index297 = 0; index297 < this.height; index297++) {
         for (int index298 = 0; index298 < this.length; index298++) {
            for (int index299 = 0; index299 < this.width; index299++) {
               this.setBlockWithHistory(index299, index297, index298, BlockEntry.AIR);
            }
         }
      }

      this.commitAction();
   }

   public void setSelection(int value226, int value227, int value228, int value229, int value230, int value231) {
      this.hasSelection = true;
      this.selMinX = Math.max(0, Math.min(value226, value229));
      this.selMinY = Math.max(0, Math.min(value227, value230));
      this.selMinZ = Math.max(0, Math.min(value228, value231));
      this.selMaxX = Math.min(this.width - 1, Math.max(value226, value229));
      this.selMaxY = Math.min(this.height - 1, Math.max(value227, value230));
      this.selMaxZ = Math.min(this.length - 1, Math.max(value228, value231));
      if (this.selMinX > this.selMaxX || this.selMinY > this.selMaxY || this.selMinZ > this.selMaxZ) {
         this.clearSelection();
      }
   }

   public int fillSelection(BlockEntry blockEntry57) {
      if (!this.hasSelection) {
         return -1;
      } else {
         int value226 = 0;
         this.beginAction(blockEntry57.isAir() ? "Delete selection" : "Fill selection");

         for (int index297 = this.selMinY; index297 <= this.selMaxY; index297++) {
            for (int index298 = this.selMinZ; index298 <= this.selMaxZ; index298++) {
               for (int index299 = this.selMinX; index299 <= this.selMaxX; index299++) {
                  if (!this.getBlock(index299, index297, index298).equals(blockEntry57)) {
                     this.setBlockWithHistory(index299, index297, index298, blockEntry57);
                     value226++;
                  }
               }
            }
         }

         this.commitAction();
         return value226;
      }
   }

   public void clearSelection() {
      this.hasSelection = false;
   }

   public int replaceBlock(BlockEntry from, BlockEntry to) {
      int count = 0;
      this.beginAction("Replace Block");

      for (int y = 0; y < this.height; y++) {
         for (int z = 0; z < this.length; z++) {
            for (int x = 0; x < this.width; x++) {
               BlockEntry old = this.getBlock(x, y, z);
               // stairs, slabs and logs are one material whichever way they lie
               if (old.block == from.block && (old.meta & ~turnBits(from)) == (from.meta & ~turnBits(from))) {
                  BlockEntry next = turnBits(old) != 0 && turnBits(old) == turnBits(to) ? new BlockEntry(to.block, to.meta & ~turnBits(to) | old.meta & turnBits(old)) : to;
                  if (!next.equals(old)) {
                     this.setBlockWithHistory(x, y, z, next);
                     count++;
                  }
               }
            }
         }
      }

      this.commitAction();
      return count;
   }

   /** The meta bits that only say which way a block lies. */
   private static int turnBits(BlockEntry b) {
      if (b.block instanceof net.minecraft.block.BlockStairs) return 7;
      if (b.block instanceof net.minecraft.block.BlockSlab && !b.block.isOpaqueCube()) return 8;
      return b.block instanceof net.minecraft.block.BlockRotatedPillar ? 12 : 0;
   }

   public void rotateY90() {
      int value226 = this.length;
      int value227 = this.width;
      BlockEntry[] blockEntryArray = new BlockEntry[value226 * this.height * value227];
      int[][] turn = com.ans.autobuilder.compat.ArchCraft.rotation(1);

      for (int index297 = 0; index297 < this.height; index297++) {
         for (int index298 = 0; index298 < this.length; index298++) {
            for (int index299 = 0; index299 < this.width; index299++) {
               int value228 = this.length - 1 - index298;
               blockEntryArray[(index297 * value227 + index299) * value226 + value228] = Turn.block(this.getBlock(index299, index297, index298), Turn.CLOCKWISE);
            }
         }
      }

      this.recordTransform("Rotate", this.createSnapshot());
      this.width = value226;
      this.length = value227;
      this.voxels = blockEntryArray;
      this.revision++;
      this.dirty = true;
   }

   public void flipX() {
      this.flip(true);
   }

   public void flipZ() {
      this.flip(false);
   }

   /** Mirrors the selection, or the whole scene when nothing is selected. */
   private void flip(boolean alongX) {
      int x0 = this.hasSelection ? this.selMinX : 0, x1 = this.hasSelection ? this.selMaxX : this.width - 1;
      int y0 = this.hasSelection ? this.selMinY : 0, y1 = this.hasSelection ? this.selMaxY : this.height - 1;
      int z0 = this.hasSelection ? this.selMinZ : 0, z1 = this.hasSelection ? this.selMaxZ : this.length - 1;
      int op = alongX ? Turn.MIRROR_X : Turn.MIRROR_Z;
      BlockEntry[] old = this.voxels.clone();
      this.beginAction(alongX ? "Дзеркало X" : "Дзеркало Z");

      for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) {
         this.setBlockWithHistory(x, y, z, Turn.block(old[alongX ? this.index(x0 + x1 - x, y, z) : this.index(x, y, z0 + z1 - z)], op));
      }

      this.commitAction();
   }

   public void hollowInterior() {
      ArrayList<int[]> arrayListArray = new ArrayList<>();

      for (int index297 = 1; index297 < this.height - 1; index297++) {
         for (int index298 = 1; index298 < this.length - 1; index298++) {
            for (int index299 = 1; index299 < this.width - 1; index299++) {
               if ((!this.hasSelection || this.selected(index299, index297, index298)) && !this.getBlock(index299, index297, index298).isAir()
                  && !this.getBlock(index299 + 1, index297, index298).isAir()
                  && !this.getBlock(index299 - 1, index297, index298).isAir()
                  && !this.getBlock(index299, index297 + 1, index298).isAir()
                  && !this.getBlock(index299, index297 - 1, index298).isAir()
                  && !this.getBlock(index299, index297, index298 + 1).isAir()
                  && !this.getBlock(index299, index297, index298 - 1).isAir()) {
                  arrayListArray.add(new int[]{index299, index297, index298});
               }
            }
         }
      }

      this.beginAction("Hollow");

      for (int[] intArray25 : arrayListArray) {
         this.setBlockWithHistory(intArray25[0], intArray25[1], intArray25[2], BlockEntry.AIR);
      }

      this.commitAction();
   }

   public StudioDocument.Snapshot createSnapshot() {
      return new StudioDocument.Snapshot(this.width, this.height, this.length, this.voxels);
   }

   public void restoreSnapshot(StudioDocument.Snapshot snapshot4) {
      if (snapshot4 != null) {
         this.width = snapshot4.width;
         this.height = snapshot4.height;
         this.length = snapshot4.length;
         this.voxels = (BlockEntry[])snapshot4.voxels.clone();
         this.activeLayer = Math.min(this.activeLayer, this.height - 1);
         if (this.hasSelection && (!this.inBounds(this.selMinX, this.selMinY, this.selMinZ) || !this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ))) {
            this.clearSelection();
         }

         this.revision++;
         this.dirty = true;
      }
   }

   public void resizeScale(float value226, float value227, float value228) {
      this.scaleFromSnapshot(this.createSnapshot(), Math.round(this.width * value226), Math.round(this.height * value227), Math.round(this.length * value228));
   }

   public void scaleFromSnapshot(StudioDocument.Snapshot snapshot4, int value226, int value227, int value228) {
      if (snapshot4 != null) {
         int value229 = Math.max(2, Math.min(512, value226));
         int value230 = Math.max(2, Math.min(512, value227));
         int value231 = Math.max(2, Math.min(512, value228));
         long value232 = (long)value229 * value230 * value231;
         if (value232 > 2097152L) {
            double value233 = Math.cbrt(2097152.0 / value232);
            value229 = Math.max(2, (int)Math.floor(value229 * value233));
            value230 = Math.max(2, (int)Math.floor(value230 * value233));
            value231 = Math.max(2, (int)Math.floor(value231 * value233));
         }

         BlockEntry[] blockEntryArray = new BlockEntry[value229 * value230 * value231];

         for (int index297 = 0; index297 < value230; index297++) {
            int value234 = Math.min(snapshot4.height - 1, (int)Math.floor((index297 + 0.5F) * snapshot4.height / value230));

            for (int index298 = 0; index298 < value231; index298++) {
               int value235 = Math.min(snapshot4.length - 1, (int)Math.floor((index298 + 0.5F) * snapshot4.length / value231));

               for (int index299 = 0; index299 < value229; index299++) {
                  int value236 = Math.min(snapshot4.width - 1, (int)Math.floor((index299 + 0.5F) * snapshot4.width / value229));
                  blockEntryArray[(index297 * value231 + index298) * value229 + index299] = snapshot4.voxels[(value234 * snapshot4.length + value235) * snapshot4.width + value236];
               }
            }
         }

         this.width = value229;
         this.height = value230;
         this.length = value231;
         this.voxels = blockEntryArray;
         this.activeLayer = Math.min(this.activeLayer, this.height - 1);
         if (this.hasSelection && (!this.inBounds(this.selMinX, this.selMinY, this.selMinZ) || !this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ))) {
            this.clearSelection();
         }

         this.openAction = null;
         this.revision++;
         this.dirty = true;
      }
   }

   public void floodFill3DLayer(int value226, int value227, int value228, BlockEntry blockEntry57) {
      if (this.inBounds(value226, value227, value228)) {
         EditorTools.floodFill2D(this, value227, value226, value228, blockEntry57);
      }
   }

   public void cycleStudioLayer() {
      this.activeStudioLayer = (this.activeStudioLayer + 1) % LAYER_NAMES.length;
   }

   public String getActiveLayerName() {
      return LAYER_NAMES[this.activeStudioLayer];
   }

   public void setBlockWithSymmetry(int value226, int value227, int value228, BlockEntry blockEntry57) {
      this.setEditableCell(value226, value227, value228, blockEntry57);
      BlockEntry mirrored = this.symmetryX ? Turn.block(blockEntry57, Turn.MIRROR_X) : null;
      if (this.symmetryX) {
         this.setEditableCell(this.width - 1 - value226, value227, value228, mirrored);
      }

      if (this.symmetryZ) {
         this.setEditableCell(value226, value227, this.length - 1 - value228, Turn.block(blockEntry57, Turn.MIRROR_Z));
      }

      if (this.symmetryX && this.symmetryZ) {
         this.setEditableCell(this.width - 1 - value226, value227, this.length - 1 - value228, Turn.block(mirrored, Turn.MIRROR_Z));
      }
   }

   /** A separate scene with the same blocks and settings, for a preview. */
   public StudioDocument copy() {
      StudioDocument copy = new StudioDocument(this.name, 1, 1, 1);
      copy.restoreSnapshot(this.createSnapshot());
      copy.ownFile = this.ownFile;
      copy.dirty = this.dirty;
      copy.activeLayer = this.activeLayer;
      copy.symmetryX = this.symmetryX;
      copy.symmetryZ = this.symmetryZ;
      System.arraycopy(this.layerVisible, 0, copy.layerVisible, 0, 5);
      System.arraycopy(this.layerLocked, 0, copy.layerLocked, 0, 5);
      if (this.hasSelection) copy.setSelection(this.selMinX, this.selMinY, this.selMinZ, this.selMaxX, this.selMaxY, this.selMaxZ);
      return copy;
   }

   /**
    * Applies a plan as one step of history: with symmetry, respecting locked layers, growing the scene where needed.
    * Returns {changed blocks, shift along x, shift along z}, or null when the scene cannot grow that much.
    */
   public int[] apply(String label, Plan plan) {
      int x0 = 0, z0 = 0, x1 = this.width, y1 = this.height, z1 = this.length;
      for (long key : plan.cells.keySet()) {
         if (plan.cells.get(key).isAir()) continue;
         x0 = Math.min(x0, Plan.x(key)); x1 = Math.max(x1, Plan.x(key) + 1);
         z0 = Math.min(z0, Plan.z(key)); z1 = Math.max(z1, Plan.z(key) + 1);
         y1 = Math.max(y1, Plan.y(key) + 1);
      }
      if (this.symmetryX) { int out = Math.max(-x0, x1 - this.width); x0 = -out; x1 = this.width + out; }
      if (this.symmetryZ) { int out = Math.max(-z0, z1 - this.length); z0 = -out; z1 = this.length + out; }
      int w = x1 - x0, l = z1 - z0;
      if (w > MAX_AXIS || y1 > MAX_AXIS || l > MAX_AXIS || (long)w * y1 * l > MAX_VOXELS) return null;
      boolean grow = w != this.width || y1 != this.height || l != this.length;
      Snapshot before = grow ? this.createSnapshot() : null;
      int[] sel = this.hasSelection ? new int[]{this.selMinX - x0, this.selMinY, this.selMinZ - z0, this.selMaxX - x0, this.selMaxY, this.selMaxZ - z0} : null;
      this.beginAction(label);
      if (grow) {
         this.openAction = null;
         BlockEntry[] next = new BlockEntry[w * y1 * l];
         java.util.Arrays.fill(next, BlockEntry.AIR);
         for (int y = 0; y < this.height; y++) for (int z = 0; z < this.length; z++)
            System.arraycopy(this.voxels, this.index(0, y, z), next, (y * l + z - z0) * w - x0, this.width);
         this.voxels = next;
         this.width = w;
         this.height = y1;
         this.length = l;
      }
      int changed = 0;
      for (int pass = 3; pass >= 0; pass--) {
         boolean mx = (pass & 1) != 0, mz = (pass & 2) != 0;
         if (mx && !this.symmetryX || mz && !this.symmetryZ) continue;
         for (Map.Entry<Long, BlockEntry> cell : plan.cells.entrySet()) {
            int x = Plan.x(cell.getKey()) - x0, y = Plan.y(cell.getKey()), z = Plan.z(cell.getKey()) - z0;
            BlockEntry block = cell.getValue();
            if (mx) { x = w - 1 - x; block = Turn.block(block, Turn.MIRROR_X); }
            if (mz) { z = l - 1 - z; block = Turn.block(block, Turn.MIRROR_Z); }
            if (!this.getBlock(x, y, z).equals(block)) {
               this.setEditableCell(x, y, z, block);
               if (this.getBlock(x, y, z).equals(block)) changed++;
            }
         }
      }
      if (grow) {
         this.recordTransform(label, before);
         this.revision++;
         this.dirty = true;
      } else this.commitAction();
      if (sel != null) this.setSelection(sel[0], sel[1], sel[2], sel[3], sel[4], sel[5]);
      return new int[]{changed, -x0, -z0};
   }

   private void setEditableCell(int value226, int value227, int value228, BlockEntry blockEntry57) {
      BlockEntry block11 = this.getBlock(value226, value227, value228);
      BlockEntry blockEntry58 = blockEntry57 == null ? BlockEntry.AIR : blockEntry57;
      if (this.editable(block11, blockEntry58) && (block11.isAir() || this.layerVisible[materialGroup(block11)])) {
         this.setBlockWithHistory(value226, value227, value228, blockEntry58);
      }
   }

   public boolean copySelection() {
      int value226 = this.hasSelection ? this.selMinX : 0;
      int value227 = this.hasSelection ? this.selMinY : 0;
      int value228 = this.hasSelection ? this.selMinZ : 0;
      int value229 = this.hasSelection ? this.selMaxX : this.width - 1;
      int value230 = this.hasSelection ? this.selMaxY : this.height - 1;
      int value231 = this.hasSelection ? this.selMaxZ : this.length - 1;
      int value232 = value229 - value226 + 1;
      int value233 = value230 - value227 + 1;
      int value234 = value231 - value228 + 1;
      BlockEntry[] blockEntryArray = new BlockEntry[value232 * value233 * value234];

      for (int index297 = 0; index297 < value233; index297++) {
         for (int index298 = 0; index298 < value234; index298++) {
            for (int index299 = 0; index299 < value232; index299++) {
               blockEntryArray[(index297 * value234 + index298) * value232 + index299] = this.getBlock(value226 + index299, value227 + index297, value228 + index298);
            }
         }
      }

      this.clipboard = new StudioDocument.Snapshot(value232, value233, value234, blockEntryArray);
      return true;
   }

   public static int materialGroup(BlockEntry blockEntry57) {
      if (blockEntry57.isAir()) {
         return 0;
      } else {
         String string94 = blockEntry57.registryName;
         Integer integer4 = materialGroups.get(string94);
         if (integer4 != null) {
            return integer4;
         } else {
            String string95 = string94.toLowerCase(Locale.ROOT);
            int value226 = string95.contains("lamp") || string95.contains("torch") || string95.contains("light") || string95.contains("glowstone")
               ? 3
               : (
                  string95.contains("pipe") || string95.contains("cable") || string95.contains("wire") || string95.contains("conduit")
                     ? 2
                     : (
                        !string95.contains("glass") && !string95.contains("brick") && !string95.contains("plank") && !string95.contains("wall")
                           ? (
                              !string95.contains("flower")
                                    && !string95.contains("leaves")
                                    && !string95.contains("carpet")
                                    && !string95.contains("wool")
                                    && !string95.contains("banner")
                                    && !string95.contains("painting")
                                 ? 0
                                 : 4
                           )
                           : 1
                     )
               );
            if (materialGroups.size() > 4096) {
               materialGroups.clear();
            }

            materialGroups.put(string94, value226);
            return value226;
         }
      }
   }

   public int visibilityMask() {
      int value226 = 0;

      for (int index297 = 0; index297 < this.layerVisible.length; index297++) {
         if (this.layerVisible[index297]) {
            value226 |= 1 << index297;
         }
      }

      return value226;
   }

   public BlockEntry getVisibleBlock(int value226, int value227, int value228) {
      BlockEntry block11 = this.getBlock(value226, value227, value228);
      return !block11.isAir() && this.visibilityMask() != 31 && !this.layerVisible[materialGroup(block11)] ? BlockEntry.AIR : block11;
   }

   private boolean editable(BlockEntry blockEntry57, BlockEntry blockEntry58) {
      return (blockEntry57.isAir() || !this.layerLocked[materialGroup(blockEntry57)]) && (blockEntry58.isAir() || !this.layerLocked[materialGroup(blockEntry58)]);
   }

   private void requireEditable(BlockEntry blockEntry57, BlockEntry blockEntry58) {
      if (!blockEntry57.equals(blockEntry58) && !this.editable(blockEntry57, blockEntry58)) {
         throw new IllegalArgumentException("Матеріал заблоковано");
      }
   }

   private StudioDocument.Snapshot selectionSnapshot() {
      if (!this.hasSelection) {
         throw new IllegalArgumentException("Спочатку виділіть область");
      } else {
         int value226 = this.selMaxX - this.selMinX + 1;
         int value227 = this.selMaxY - this.selMinY + 1;
         int value228 = this.selMaxZ - this.selMinZ + 1;
         if (value226 > 0
            && value227 > 0
            && value228 > 0
            && this.inBounds(this.selMinX, this.selMinY, this.selMinZ)
            && this.inBounds(this.selMaxX, this.selMaxY, this.selMaxZ)) {
            BlockEntry[] blockEntryArray = new BlockEntry[value226 * value227 * value228];

            for (int index297 = 0; index297 < value227; index297++) {
               for (int index298 = 0; index298 < value228; index298++) {
                  System.arraycopy(this.voxels, this.index(this.selMinX, this.selMinY + index297, this.selMinZ + index298), blockEntryArray, (index297 * value228 + index298) * value226, value226);
               }
            }

            return new StudioDocument.Snapshot(value226, value227, value228, blockEntryArray);
         } else {
            throw new IllegalArgumentException("Область поза сценою");
         }
      }
   }

   public String selectionMeasure() {
      StudioDocument.Snapshot snapshot4 = this.selectionSnapshot();
      int value226 = 0;
      HashSet hashSet = new HashSet();

      for (BlockEntry blockEntry57 : snapshot4.voxels) {
         if (!blockEntry57.isAir()) {
            value226++;
            hashSet.add(blockEntry57);
         }
      }

      return snapshot4.width + " × " + snapshot4.height + " × " + snapshot4.length + " | " + value226 + " / " + snapshot4.voxels.length + " | типів: " + hashSet.size();
   }

   private void validateDestination(StudioDocument.Snapshot snapshot4, long value226, long value227, long value228) {
      if (value226 < 0L || value227 < 0L || value228 < 0L || value226 + snapshot4.width > this.width || value227 + snapshot4.height > this.height || value228 + snapshot4.length > this.length) {
         throw new IllegalArgumentException("Результат виходить за межі сцени");
      }
   }

   private static BlockEntry at(StudioDocument.Snapshot snapshot4, int value226, int value227, int value228) {
      return snapshot4.voxels[(value227 * snapshot4.length + value228) * snapshot4.width + value226];
   }

   private boolean selected(int value226, int value227, int value228) {
      return value226 >= this.selMinX && value227 >= this.selMinY && value228 >= this.selMinZ && value226 <= this.selMaxX && value227 <= this.selMaxY && value228 <= this.selMaxZ;
   }

   public void arraySelection(int value226, int value227, int value228, int value229) {
      StudioDocument.Snapshot snapshot4 = this.selectionSnapshot();
      if (value229 >= 1 && value229 <= 128 && (long)value229 * snapshot4.voxels.length <= 4194304L && (value226 != 0 || value227 != 0 || value228 != 0)) {
         this.validateDestination(snapshot4, this.selMinX + (long)value226 * value229, this.selMinY + (long)value227 * value229, this.selMinZ + (long)value228 * value229);

         for (int index297 = 0; index297 < 2; index297++) {
            if (index297 == 1) {
               this.beginAction("Array");
            }

            for (int index298 = 1; index298 <= value229; index298++) {
               for (int index299 = 0; index299 < snapshot4.height; index299++) {
                  for (int index300 = 0; index300 < snapshot4.length; index300++) {
                     for (int index301 = 0; index301 < snapshot4.width; index301++) {
                        BlockEntry blockEntry57 = at(snapshot4, index301, index299, index300);
                        if (!blockEntry57.isAir()) {
                           int value230 = this.selMinX + value226 * index298 + index301;
                           int value231 = this.selMinY + value227 * index298 + index299;
                           int value232 = this.selMinZ + value228 * index298 + index300;
                           if (index297 == 0) {
                              this.requireEditable(this.getBlock(value230, value231, value232), blockEntry57);
                           } else {
                              this.setBlockWithHistory(value230, value231, value232, blockEntry57);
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

   public void moveSelection(int value226, int value227, int value228) {
      StudioDocument.Snapshot snapshot4 = this.selectionSnapshot();
      if (value226 != 0 || value227 != 0 || value228 != 0) {
         this.validateDestination(snapshot4, (long)this.selMinX + value226, (long)this.selMinY + value227, (long)this.selMinZ + value228);

         for (int index297 = 0; index297 < snapshot4.height; index297++) {
            for (int index298 = 0; index298 < snapshot4.length; index298++) {
               for (int index299 = 0; index299 < snapshot4.width; index299++) {
                  BlockEntry blockEntry57 = at(snapshot4, index299, index297, index298);
                  if (!blockEntry57.isAir()) {
                     int value229 = this.selMinX + index299 + value226;
                     int value230 = this.selMinY + index297 + value227;
                     int value231 = this.selMinZ + index298 + value228;
                     BlockEntry block11 = this.getBlock(value229, value230, value231);
                     if (!this.selected(value229, value230, value231) && !block11.isAir()) {
                        throw new IllegalArgumentException("Перетин з блоком за межами виділення");
                     }

                     this.requireEditable(blockEntry57, BlockEntry.AIR);
                     this.requireEditable(block11, blockEntry57);
                  }
               }
            }
         }

         this.beginAction("Move selection");

         for (int index300 = 0; index300 < snapshot4.height; index300++) {
            for (int index301 = 0; index301 < snapshot4.length; index301++) {
               for (int index302 = 0; index302 < snapshot4.width; index302++) {
                  this.setBlockWithHistory(this.selMinX + index302, this.selMinY + index300, this.selMinZ + index301, BlockEntry.AIR);
               }
            }
         }

         for (int index303 = 0; index303 < snapshot4.height; index303++) {
            for (int index304 = 0; index304 < snapshot4.length; index304++) {
               for (int index305 = 0; index305 < snapshot4.width; index305++) {
                  if (!at(snapshot4, index305, index303, index304).isAir()) {
                     this.setBlockWithHistory(
                        this.selMinX + index305 + value226, this.selMinY + index303 + value227, this.selMinZ + index304 + value228, at(snapshot4, index305, index303, index304)
                     );
                  }
               }
            }
         }

         this.commitAction();
         this.setSelection(this.selMinX + value226, this.selMinY + value227, this.selMinZ + value228, this.selMaxX + value226, this.selMaxY + value227, this.selMaxZ + value228);
      }
   }

   public Map<BlockEntry, Integer> materialCounts(boolean flag36) {
      HashMap hashMap7 = new HashMap();
      int value226 = flag36 && this.hasSelection ? this.selMinX : 0;
      int value227 = flag36 && this.hasSelection ? this.selMinY : 0;
      int value228 = flag36 && this.hasSelection ? this.selMinZ : 0;
      int value229 = flag36 && this.hasSelection ? this.selMaxX : this.width - 1;
      int value230 = flag36 && this.hasSelection ? this.selMaxY : this.height - 1;
      int value231 = flag36 && this.hasSelection ? this.selMaxZ : this.length - 1;

      for (int index297 = value227; index297 <= value230; index297++) {
         for (int index298 = value228; index298 <= value231; index298++) {
            for (int index299 = value226; index299 <= value229; index299++) {
               BlockEntry block11 = this.getBlock(index299, index297, index298);
               if (!block11.isAir()) {
                  Integer integer4 = (Integer)hashMap7.get(block11);
                  hashMap7.put(block11, integer4 == null ? 1 : integer4 + 1);
               }
            }
         }
      }

      return hashMap7;
   }

   public int paletteReplace(BlockEntry blockEntry57, BlockEntry blockEntry58, boolean flag36) {
      if (blockEntry58 != null && !blockEntry58.isAir()) {
         if ((flag36 || blockEntry57 == null) && !this.hasSelection) {
            throw new IllegalArgumentException("Спочатку виділіть область");
         } else {
            int value226 = !flag36 && blockEntry57 != null ? 0 : this.selMinX;
            int value227 = !flag36 && blockEntry57 != null ? 0 : this.selMinY;
            int value228 = !flag36 && blockEntry57 != null ? 0 : this.selMinZ;
            int value229 = !flag36 && blockEntry57 != null ? this.width - 1 : this.selMaxX;
            int value230 = !flag36 && blockEntry57 != null ? this.height - 1 : this.selMaxY;
            int value231 = !flag36 && blockEntry57 != null ? this.length - 1 : this.selMaxZ;
            int value232 = 0;

            for (int index297 = 0; index297 < 2; index297++) {
               if (index297 == 1) {
                  this.beginAction("Palette replace");
               }

               for (int index298 = value227; index298 <= value230; index298++) {
                  for (int index299 = value228; index299 <= value231; index299++) {
                     for (int index300 = value226; index300 <= value229; index300++) {
                        BlockEntry block11 = this.getBlock(index300, index298, index299);
                        if ((blockEntry57 == null || block11.equals(blockEntry57)) && !block11.equals(blockEntry58)) {
                           if (index297 == 0) {
                              this.requireEditable(block11, blockEntry58);
                              value232++;
                           } else {
                              this.setBlockWithHistory(index300, index298, index299, blockEntry58);
                           }
                        }
                     }
                  }
               }
            }

            this.commitAction();
            return value232;
         }
      } else {
         throw new IllegalArgumentException("Потрібен матеріал");
      }
   }

   public boolean hasClipboard() {
      return this.clipboard != null;
   }

   public void applyClipboard(int value226, int value227, int value228, int value229) {
      if (this.clipboard == null) {
         throw new IllegalArgumentException("Буфер порожній");
      } else if (value229 >= 0 && value229 <= 2) {
         this.validateDestination(this.clipboard, value226, value227, value228);
         if (value229 == 2 && !this.hasSelection) {
            throw new IllegalArgumentException("Перетин потребує виділення");
         } else {
            int value230 = value229 == 2 ? this.selMinX : value226;
            int value231 = value229 == 2 ? this.selMinY : value227;
            int value232 = value229 == 2 ? this.selMinZ : value228;
            int value233 = value229 == 2 ? this.selMaxX : value226 + this.clipboard.width - 1;
            int value234 = value229 == 2 ? this.selMaxY : value227 + this.clipboard.height - 1;
            int value235 = value229 == 2 ? this.selMaxZ : value228 + this.clipboard.length - 1;

            for (int index297 = 0; index297 < 2; index297++) {
               if (index297 == 1) {
                  this.beginAction(new String[]{"Clipboard union", "Clipboard subtract", "Clipboard intersect"}[value229]);
               }

               for (int index298 = value231; index298 <= value234; index298++) {
                  for (int index299 = value232; index299 <= value235; index299++) {
                     for (int index300 = value230; index300 <= value233; index300++) {
                        int value236 = index300 - value226;
                        int value237 = index298 - value227;
                        int value238 = index299 - value228;
                        BlockEntry blockEntry57 = value236 >= 0
                              && value237 >= 0
                              && value238 >= 0
                              && value236 < this.clipboard.width
                              && value237 < this.clipboard.height
                              && value238 < this.clipboard.length
                           ? at(this.clipboard, value236, value237, value238)
                           : BlockEntry.AIR;
                        if (value229 == 2 ? blockEntry57.isAir() : !blockEntry57.isAir()) {
                           BlockEntry blockEntry58 = value229 == 0 ? blockEntry57 : BlockEntry.AIR;
                           if (index297 == 0) {
                              this.requireEditable(this.getBlock(index300, index298, index299), blockEntry58);
                           } else {
                              this.setBlockWithHistory(index300, index298, index299, blockEntry58);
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

   public List<String> historyLabels(boolean flag36) {
      ArrayList arrayList7 = new ArrayList();

      for (StudioDocument.EditAction editAction : flag36 ? this.redoStack : this.undoStack) {
         arrayList7.add(editAction.label);
      }

      return arrayList7;
   }

   public boolean pasteAt(int value226, int value227, int value228) {
      if (this.clipboard == null) {
         return false;
      } else {
         this.beginAction("Paste");

         for (int index297 = 0; index297 < this.clipboard.height; index297++) {
            for (int index298 = 0; index298 < this.clipboard.length; index298++) {
               for (int index299 = 0; index299 < this.clipboard.width; index299++) {
                  BlockEntry blockEntry57 = this.clipboard.voxels[(index297 * this.clipboard.length + index298) * this.clipboard.width + index299];
                  if (!blockEntry57.isAir()) {
                     this.setBlockWithHistory(value226 + index299, value227 + index297, value228 + index298, blockEntry57);
                  }
               }
            }
         }

         this.commitAction();
         return true;
      }
   }

   public int autoLight(int value226) {
      int value227 = Math.max(3, value226);
      int value228 = 0;
      BlockEntry blockEntry57 = BlockEntry.parse("minecraft:glowstone");
      this.beginAction("Auto Light");

      for (int index297 = value227 / 2; index297 < this.length; index297 += value227) {
         for (int index298 = value227 / 2; index298 < this.width; index298 += value227) {
            for (int index299 = 0; index299 < this.height - 1; index299++) {
               if (!this.getBlock(index298, index299, index297).isAir() && this.getBlock(index298, index299 + 1, index297).isAir()) {
                  this.setBlockWithHistory(index298, index299, index297, blockEntry57);
                  value228++;
                  break;
               }
            }
         }
      }

      this.commitAction();
      return value228;
   }

   public boolean cropToContent() {
      int value226 = this.width;
      int value227 = this.height;
      int value228 = this.length;
      int value229 = -1;
      int value230 = -1;
      int value231 = -1;

      for (int index297 = 0; index297 < this.height; index297++) {
         for (int index298 = 0; index298 < this.length; index298++) {
            for (int index299 = 0; index299 < this.width; index299++) {
               if (!this.getBlock(index299, index297, index298).isAir()) {
                  if (index299 < value226) {
                     value226 = index299;
                  }

                  if (index297 < value227) {
                     value227 = index297;
                  }

                  if (index298 < value228) {
                     value228 = index298;
                  }

                  if (index299 > value229) {
                     value229 = index299;
                  }

                  if (index297 > value230) {
                     value230 = index297;
                  }

                  if (index298 > value231) {
                     value231 = index298;
                  }
               }
            }
         }
      }

      if (value229 < value226) {
         return false;
      } else {
         int value232 = value229 - value226 + 1;
         int value233 = value230 - value227 + 1;
         int value234 = value231 - value228 + 1;
         BlockEntry[] blockEntryArray = new BlockEntry[value232 * value233 * value234];

         for (int index300 = 0; index300 < value233; index300++) {
            for (int index301 = 0; index301 < value234; index301++) {
               for (int index302 = 0; index302 < value232; index302++) {
                  blockEntryArray[(index300 * value234 + index301) * value232 + index302] = this.getBlock(value226 + index302, value227 + index300, value228 + index301);
               }
            }
         }

         this.recordTransform("Crop", this.createSnapshot());
         this.width = value232;
         this.height = value233;
         this.length = value234;
         this.voxels = blockEntryArray;
         this.activeLayer = Math.min(this.activeLayer, value233 - 1);
         this.revision++;
         this.dirty = true;
         return true;
      }
   }

   public ISchematic toISchematic() {
      Schematic schematic2 = new Schematic(new ItemStack(Blocks.stonebrick), this.width, this.height, this.length);

      for (int index297 = 0; index297 < this.height; index297++) {
         for (int index298 = 0; index298 < this.length; index298++) {
            for (int index299 = 0; index299 < this.width; index299++) {
               BlockEntry block11 = this.getBlock(index299, index297, index298);
               if (!block11.isAir()) {
                  schematic2.setBlock(index299, index297, index298, block11.block, block11.meta);
                  com.ans.autobuilder.client.editor.GtBlocks.attachTileEntity(schematic2, index299, index297, index298, block11.block, block11.meta, block11.tile);
               }
            }
         }
      }

      return schematic2;
   }

   public boolean pushToSchematica(EntityPlayer entityPlayer) {
      try {
         ISchematic iSchematic = this.toISchematic();
         SchematicWorld schematicWorld = new SchematicWorld(iSchematic, this.name);
         schematicWorld.isRendering = true;
         ClientProxy.schematic = schematicWorld;
         if (entityPlayer != null) {
            com.ans.autobuilder.client.WorldPlacement.moveToPlayer(schematicWorld);
         }

         RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
         RendererSchematicGlobal.INSTANCE.refresh();
         // A printer left switched on would otherwise tick without a schematic and crash the game.
         com.github.lunatrius.schematica.client.printer.SchematicPrinter.INSTANCE.setSchematic(schematicWorld);
         return true;
      } catch (Throwable throwable25) {
         AnsAiStudio.LOG.error("Failed to push schematic to Schematica", throwable25);
         return false;
      }
   }

   public boolean loadFromSchematica() {
      SchematicWorld schematicWorld = ClientProxy.schematic;
      if (schematicWorld == null) {
         return false;
      } else {
         try {
            int width12 = schematicWorld.getWidth();
            int height10 = schematicWorld.getHeight();
            int length11 = schematicWorld.getLength();
            validateSize(width12, height10, length11);
            BlockEntry[] blockEntryArray = new BlockEntry[width12 * height10 * length11];

            for (int index297 = 0; index297 < height10; index297++) {
               for (int index298 = 0; index298 < length11; index298++) {
                  for (int index299 = 0; index299 < width12; index299++) {
                     Block block11 = schematicWorld.getBlock(index299, index297, index298);
                     int blockMetadata = schematicWorld.getBlockMetadata(index299, index297, index298);
                     blockEntryArray[(index297 * length11 + index298) * width12 + index299] = BlockEntry.of(block11, blockMetadata, schematicWorld.getTileEntity(index299, index297, index298));
                  }
               }
            }

            this.name = schematicWorld.name != null && !schematicWorld.name.isEmpty() ? schematicWorld.name : "Imported";
            this.width = width12;
            this.height = height10;
            this.length = length11;
            this.voxels = blockEntryArray;
            this.revision++;
            this.openAction = null;
            this.clearSelection();
            this.activeLayer = 0;
            this.undoStack.clear();
            this.redoStack.clear();
            this.dirty = false;
            return true;
         } catch (Throwable throwable25) {
            AnsAiStudio.LOG.error("Failed to import schematic from Schematica", throwable25);
            return false;
         }
      }
   }

   /** The file this build was last loaded from or saved to; only that one may be overwritten. */
   private File ownFile;

   public static File schematicFolder() {
      File folder = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.getMinecraft().thePlayer, true);
      folder.mkdirs();
      return folder;
   }

   /** "House" becomes "House v2" when another file already has that name. */
   static File freeFile(File folder, String name, File own) {
      File file = new File(folder, name + ".schematic");
      if (!file.exists() || file.equals(own)) return file;
      Matcher version = Pattern.compile("^(.*) v(\\d{1,4})$").matcher(name);
      String base = version.matches() ? version.group(1) : name;
      int number = version.matches() ? Integer.parseInt(version.group(2)) + 1 : 2;
      do file = new File(folder, base + " v" + number++ + ".schematic");
      while (file.exists() && !file.equals(own));
      return file;
   }

   public boolean saveToSchematicFile(String string94) {
      try {
         File minecraft4 = schematicFolder();

         String string95 = string94.trim().replaceAll("[^\\p{L}\\p{N}._ -]", "_");
         if (string95.isEmpty()) {
            string95 = "ANS";
         }

         File file18 = freeFile(minecraft4, string95.replaceFirst("(?i)\\.schematic$", ""), this.ownFile);
         string95 = file18.getName();
         File file19 = File.createTempFile("ans-", ".schematic", minecraft4);

         boolean flag36;
         try {
            if (!SchematicFormat.writeToFile(file19, this.toISchematic(), Minecraft.getMinecraft().theWorld) || file19.length() == 0L) {
               return false;
            }

            try {
               Files.move(file19.toPath(), file18.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException3) {
               Files.move(file19.toPath(), file18.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            this.ownFile = file18;
            this.setName(string95.replace(".schematic", ""));
            this.dirty = false;
            StudioPersistence.addRecent(string95);
            flag36 = true;
         } finally {
            if (file19.exists()) {
               file19.delete();
            }
         }

         return flag36;
      } catch (Throwable throwable25) {
         AnsAiStudio.LOG.error("Failed to save .schematic file", throwable25);
         return false;
      }
   }

   public boolean loadFromSchematicFile(File file18) {
      if (file18 != null && file18.exists()) {
         try {
            ISchematic iSchematic = SchematicFormat.readFromFile(file18);
            if (iSchematic == null) {
               return false;
            } else {
               int width12 = iSchematic.getWidth();
               int height10 = iSchematic.getHeight();
               int length11 = iSchematic.getLength();
               validateSize(width12, height10, length11);
               BlockEntry[] blockEntryArray = new BlockEntry[width12 * height10 * length11];

               for (int index297 = 0; index297 < height10; index297++) {
                  for (int index298 = 0; index298 < length11; index298++) {
                     for (int index299 = 0; index299 < width12; index299++) {
                        Block block11 = iSchematic.getBlock(index299, index297, index298);
                        int blockMetadata = iSchematic.getBlockMetadata(index299, index297, index298);
                        blockEntryArray[(index297 * length11 + index298) * width12 + index299] = BlockEntry.of(block11, blockMetadata, iSchematic.getTileEntity(index299, index297, index298));
                     }
                  }
               }

               this.name = file18.getName().replace(".schematic", "");
               this.ownFile = file18.getName().endsWith(".schematic") ? file18 : null;
               this.width = width12;
               this.height = height10;
               this.length = length11;
               this.voxels = blockEntryArray;
               this.revision++;
               this.openAction = null;
               this.clearSelection();
               this.activeLayer = 0;
               this.undoStack.clear();
               this.redoStack.clear();
               this.dirty = false;
               return true;
            }
         } catch (Throwable throwable25) {
            AnsAiStudio.LOG.error("Failed to read .schematic file", throwable25);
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

      public EditAction(String string94) {
         this.label = string94;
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

      public Snapshot(int value226, int value227, int value228, BlockEntry[] blockEntryArray) {
         this.width = value226;
         this.height = value227;
         this.length = value228;
         this.voxels = (BlockEntry[])blockEntryArray.clone();
      }
   }

   public static class VoxelDelta {
      public final int x;
      public final int y;
      public final int z;
      public final BlockEntry before;
      public final BlockEntry after;

      public VoxelDelta(int value226, int value227, int value228, BlockEntry blockEntry57, BlockEntry blockEntry58) {
         this.x = value226;
         this.y = value227;
         this.z = value228;
         this.before = blockEntry57;
         this.after = blockEntry58;
      }
   }
}
