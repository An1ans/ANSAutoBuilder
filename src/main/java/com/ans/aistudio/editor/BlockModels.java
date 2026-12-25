package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

/** Draws blocks that are not cubes (stairs, slabs, fences, plants) in the editor the way the game does. */
abstract class BlockModels implements IBlockAccess {
   abstract BlockEntry at(int x, int y, int z);

   static boolean shaped(BlockEntry entry) {
      Block b = entry.block;
      int type = b.getRenderType();
      if (b instanceof BlockLeavesBase) return true;
      if (type == 0) return !b.renderAsNormalBlock() && b.getMaterial() != Material.glass && b.getMaterial() != Material.ice;
      if (type == 31) return (entry.meta & 12) != 0;
      if (type < 0 || type == 4 || type == 16 || type == 17 || type == 22 || type == 39) return false;
      return type < 42 || !b.isOpaqueCube() && !b.hasTileEntity(entry.meta);
   }

   /** Draws the given cells (x, y, z triples). A block that fails to draw is left out. */
   void draw(int[] cells, int count) {
      Tessellator t = Tessellator.instance;
      RenderBlocks render = new RenderBlocks(this);
      t.startDrawingQuads();
      for (int i = 0; i < count; i += 3) {
         try {
            render.renderBlockByRenderType(this.getBlock(cells[i], cells[i + 1], cells[i + 2]), cells[i], cells[i + 1], cells[i + 2]);
         } catch (Exception e) {
            // mods expect a real world here
            render = new RenderBlocks(this);
         }
      }
      t.draw();
   }

   @Override public Block getBlock(int x, int y, int z) { return at(x, y, z).block; }
   @Override public int getBlockMetadata(int x, int y, int z) { return at(x, y, z).meta; }
   @Override public TileEntity getTileEntity(int x, int y, int z) { return null; }
   @Override public int getLightBrightnessForSkyBlocks(int x, int y, int z, int light) { return 0xF000F0; }
   @Override public int isBlockProvidingPowerTo(int x, int y, int z, int side) { return 0; }
   @Override public boolean isAirBlock(int x, int y, int z) { return at(x, y, z).isAir(); }
   @Override public BiomeGenBase getBiomeGenForCoords(int x, int z) { return BiomeGenBase.plains; }
   @Override public int getHeight() { return 256; }
   @Override public boolean extendedLevelsInChunkCache() { return false; }
   @Override public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean fallback) {
      return at(x, y, z).block.isSideSolid(this, x, y, z, side);
   }
}
