package com.ans.autobuilder.client.mb;

import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/** A small in-memory world that structures are built into and rendered from. Never touches the real world. */
@SideOnly(Side.CLIENT)
public final class MbWorld extends SchematicWorld {
   private static final int LIMIT = 256;
   /** Position to {block id, meta}. */
   public final Map<Long, int[]> blocks = new HashMap<Long, int[]>();
   public final Map<Long, TileEntity> tiles = new HashMap<Long, TileEntity>();

   public MbWorld() {
      super(new Schematic(new ItemStack(Blocks.stone), 1, 1, 1), "ans_multiblock");
      this.isRemote = false;
   }

   /** Metadata of a placed block. GTNH 2.9.0 keeps it in a BartWorks tile; that class is gone in 2.9.1+. */
   public static int meta(net.minecraft.world.World w, int x, int y, int z) {
      TileEntity tile = w.getTileEntity(x, y, z);
      if (tile != null && tile.getClass().getName().startsWith("bartworks.system.material")) {
         try {
            return tile.getClass().getField("mMetaData").getShort(tile);
         } catch (ReflectiveOperationException other) {
            // Plain metadata below.
         }
      }
      return w.getBlockMetadata(x, y, z);
   }

   private static boolean inside(int x, int y, int z) {
      return Math.abs(x) <= LIMIT && Math.abs(y) <= LIMIT && Math.abs(z) <= LIMIT;
   }

   @Override
   public boolean setBlock(int x, int y, int z, Block block, int meta, int flags) {
      if (!inside(x, y, z)) {
         return false;
      }
      long key = MbModel.key(x, y, z);
      if (block == null || block == Blocks.air) {
         blocks.remove(key);
         tiles.remove(key);
         return true;
      }
      int id = Block.getIdFromBlock(block);
      if (id <= 0) {
         return false;
      }
      blocks.put(key, new int[] {id, meta & 0xFFFF});
      // Older BartWorks keeps the real material of its casings in a tile entity, which a real chunk would create here.
      if (block.getClass().getName().startsWith("bartworks.system.material") && block.hasTileEntity(meta & 0xFFFF)) {
         TileEntity tile = block.createTileEntity(this, meta & 0xFFFF);
         if (tile != null) {
            try {
               tile.getClass().getField("mMetaData").setShort(tile, (short)meta);
               setTileEntity(x, y, z, tile);
            } catch (ReflectiveOperationException other) {
               // Not a material casing.
            }
         }
      }
      return true;
   }

   @Override
   public boolean setBlock(int x, int y, int z, Block block) {
      return setBlock(x, y, z, block, 0, 2);
   }

   @Override
   public boolean setBlockMetadataWithNotify(int x, int y, int z, int meta, int flags) {
      int[] cell = blocks.get(MbModel.key(x, y, z));
      if (cell == null) {
         return false;
      }
      cell[1] = meta & 0xFFFF;
      return true;
   }

   @Override
   public Block getBlock(int x, int y, int z) {
      int[] cell = blocks.get(MbModel.key(x, y, z));
      Block block = cell == null ? null : Block.getBlockById(cell[0]);
      return block != null ? block : Blocks.air;
   }

   @Override
   public int getBlockMetadata(int x, int y, int z) {
      int[] cell = blocks.get(MbModel.key(x, y, z));
      return cell != null ? cell[1] : 0;
   }

   @Override
   public boolean isAirBlock(int x, int y, int z) {
      return !blocks.containsKey(MbModel.key(x, y, z));
   }

   @Override
   public boolean blockExists(int x, int y, int z) {
      return true;
   }

   @Override
   public void setTileEntity(int x, int y, int z, TileEntity tile) {
      if (tile != null && inside(x, y, z)) {
         tile.setWorldObj(this);
         tile.xCoord = x;
         tile.yCoord = y;
         tile.zCoord = z;
         tiles.put(MbModel.key(x, y, z), tile);
      }
   }

   @Override
   public TileEntity getTileEntity(int x, int y, int z) {
      return tiles.get(MbModel.key(x, y, z));
   }

   @Override
   public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min) {
      return 0xF000F0;
   }

   @Override
   public void markBlockForUpdate(int x, int y, int z) {
   }

   @Override
   public void notifyBlockChange(int x, int y, int z, Block block) {
   }

   @Override
   public boolean spawnEntityInWorld(Entity entity) {
      return false;
   }

   @Override
   public void playSoundEffect(double x, double y, double z, String name, float volume, float pitch) {
   }

   @Override
   public boolean isBlockIndirectlyGettingPowered(int x, int y, int z) {
      return false;
   }

   @Override
   public boolean checkChunksExist(int x1, int y1, int z1, int x2, int y2, int z2) {
      return true;
   }

   @Override
   public boolean doChunksNearChunkExist(int x, int y, int z, int radius) {
      return true;
   }

   @Override
   public int getBlockPowerInput(int x, int y, int z) {
      return 0;
   }
}
