package com.ans.autobuilder.client.editor;

import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Coil names and tile entity restoring shared by the editor, the block picker and the cable tools. */
@SideOnly(Side.CLIENT)
public final class GtBlocks {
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
}
