package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@SideOnly(Side.CLIENT)
public class GtnhPresets {
   public static final String[] COIL_NAMES = new String[]{
      "Cupronickel",
      "Kanthal",
      "Nichrome",
      "Tungstensteel",
      "HSS-G",
      "HSS-S",
      "Naquadah",
      "Naquadah Alloy",
      "Trinium",
      "Electrum Flux",
      "Awakened Draconium",
      "Infinity",
      "Hypogen",
      "Eternal"
   };
   public static final int[] COIL_METAS = new int[]{0, 1, 2, 3, 4, 9, 5, 6, 10, 7, 8, 11, 12, 13};
   public static final GuiRegistryBlockPicker.PickResult SKIP_SLOT = new GuiRegistryBlockPicker.PickResult(null, -1, -1, "NONE", "", null);

   public static int coilTier(int value) {
      for (int index = 0; index < COIL_METAS.length; index++) {
         if (COIL_METAS[index] == value) {
            return index;
         }
      }

      return -1;
   }

   public static void attachTileEntity(Schematic schematic2, int value, int value2, int value3, Block block2, int value4, NBTTagCompound nbtTagCompound) {
      if (schematic2 != null && block2 != null && nbtTagCompound != null) {
         try {
            TileEntity tileEntity = null;

            try {
               tileEntity = block2.createTileEntity(null, value4);
            } catch (Throwable throwable) {
            }

            if (tileEntity == null) {
               tileEntity = TileEntity.createAndLoadEntity(nbtTagCompound);
            } else {
               NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtTagCompound.copy();
               nbtTagCompound2.setInteger("x", value);
               nbtTagCompound2.setInteger("y", value2);
               nbtTagCompound2.setInteger("z", value3);
               tileEntity.readFromNBT(nbtTagCompound2);
            }

            if (tileEntity != null) {
               tileEntity.xCoord = value;
               tileEntity.yCoord = value2;
               tileEntity.zCoord = value3;
               schematic2.setTileEntity(value, value2, value3, tileEntity);
            }
         } catch (Throwable throwable2) {
         }
      }
   }

   public static void loadAsActiveHologram(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3) {
      Schematic schematic2 = builtPreset.toISchematic();
      SchematicWorld schematicWorld = new SchematicWorld(schematic2, builtPreset.name + ".schematic");
      schematicWorld.position.set(value, value2, value3);
      schematicWorld.isRendering = true;
      SchematicEditorState.clearScene();
      ClientProxy.schematic = schematicWorld;
      RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
      SchematicPrinter.INSTANCE.setSchematic(schematicWorld);
   }

   public static void addToEditorScene(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3) {
      SchematicEditorState.editorMode = true;
      SchematicEditorState.pushUndo();
      SchematicEditorState.SceneItem sceneItem = builtPreset.toSceneItem(value, value2, value3);
      SchematicEditorState.sceneItems.add(sceneItem);
      SchematicEditorState.selectedIndex = SchematicEditorState.sceneItems.size() - 1;
      SchematicEditorState.syncToActiveHologram();
   }

   public static boolean savePresetToFile(GtnhPresets.BuiltPreset builtPreset, File file) {
      return file == null ? false : SchematicFormat.writeToFile(file, builtPreset.toISchematic(), null);
   }

   /** First of base.schematic, base_2.schematic, ... that does not exist yet, so saving never overwrites. */
   public static File freeFile(File dir, String base) {
      File file = new File(dir, base + ".schematic");

      for (int index = 2; file.exists(); index++) {
         file = new File(dir, base + "_" + index + ".schematic");
      }

      return file;
   }

   public static class BuiltPreset {
      public final String name;
      public final int width;
      public final int height;
      public final int length;
      public final Map<Long, SchematicEditorState.BlockCell> cells = new HashMap<>();
      public String missingSlots = "";
      public int blockCount = 0;

      public BuiltPreset(String text, int value, int value2, int value3) {
         this.name = text;
         this.width = value;
         this.height = value2;
         this.length = value3;
      }

      public void set(int value, int value2, int value3, Block block2, int value4, NBTTagCompound nbtTagCompound) {
         if (value >= 0 && value2 >= 0 && value3 >= 0 && value < this.width && value2 < this.height && value3 < this.length) {
            if (block2 != null && block2 != Blocks.air) {
               int idFromBlock = Block.getIdFromBlock(block2);
               long key2 = SchematicEditorState.SceneItem.key(value, value2, value3);
               if (!this.cells.containsKey(key2)) {
                  this.blockCount++;
               }

               this.cells.put(key2, new SchematicEditorState.BlockCell(idFromBlock, value4, nbtTagCompound));
            } else {
               if (this.cells.remove(SchematicEditorState.SceneItem.key(value, value2, value3)) != null) {
                  this.blockCount--;
               }
            }
         }
      }

      public Schematic toISchematic() {
         Schematic schematic2 = new Schematic(new ItemStack(Blocks.iron_block), this.width, this.height, this.length);

         for (Entry entry : this.cells.entrySet()) {
            long key2 = (Long)entry.getKey();
            int value = (int)(key2 >> 40 & 1048575L);
            int value2 = (int)(key2 >> 20 & 1048575L);
            int value3 = (int)(key2 & 1048575L);
            SchematicEditorState.BlockCell blockCell = (SchematicEditorState.BlockCell)entry.getValue();
            Block block2 = Block.getBlockById(blockCell.blockId);
            if (block2 != null) {
               schematic2.setBlock(value, value2, value3, block2, blockCell.meta);
               GtnhPresets.attachTileEntity(schematic2, value, value2, value3, block2, blockCell.meta, blockCell.tileNbt);
            }
         }

         return schematic2;
      }

      public SchematicEditorState.SceneItem toSceneItem(int value, int value2, int value3) {
         SchematicEditorState.SceneItem sceneItem = new SchematicEditorState.SceneItem(this.name, value, value2, value3, this.width, this.height, this.length);
         sceneItem.blocks.putAll(this.cells);
         return sceneItem;
      }
   }

   public static class PresetConfig {
      public int sizeParam = 1;
      public GuiRegistryBlockPicker.PickResult customCoil = null;
      public GuiRegistryBlockPicker.PickResult customEnergy = null;
      public GuiRegistryBlockPicker.PickResult customInputBus = null;
      public GuiRegistryBlockPicker.PickResult customOutputBus = null;
      public GuiRegistryBlockPicker.PickResult customInputHatch = null;
      public GuiRegistryBlockPicker.PickResult customOutputHatch = null;
      public GuiRegistryBlockPicker.PickResult customMaint = null;
      public GuiRegistryBlockPicker.PickResult customMuffler = null;
      public GuiRegistryBlockPicker.PickResult customGlass = null;
      public GuiRegistryBlockPicker.PickResult customCatalyst = null;
      public GuiRegistryBlockPicker.PickResult customData = null;
      public GuiRegistryBlockPicker.PickResult customParam = null;
      public GuiRegistryBlockPicker.PickResult customRotor = null;
      public GuiRegistryBlockPicker.PickResult customCapacitor = null;
      public GuiRegistryBlockPicker.PickResult customPipeCasing = null;
      public GuiRegistryBlockPicker.PickResult customUnitCasing = null;
      public GuiRegistryBlockPicker.PickResult customManipulator = null;
      public GuiRegistryBlockPicker.PickResult customPiston = null;
      public GuiRegistryBlockPicker.PickResult customEssentia = null;
      public GuiRegistryBlockPicker.PickResult customCasing = null;
   }
}
