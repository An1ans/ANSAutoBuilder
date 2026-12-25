package com.ans.autobuilder.client.mb;

import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.format.MultiFormatSaver;
import com.github.lunatrius.core.util.vector.Vector3i;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Writes a model to a schematic file, or shows it as the hologram / an editor object. */
@SideOnly(Side.CLIENT)
public final class MbExport {
   private static final long MAX_VOLUME = 8000000L;

   private MbExport() {
   }

   /** Holds exactly the NBT the file should get, without asking GregTech to load it. */
   private static final class NbtTile extends TileEntity {
      private final NBTTagCompound nbt;

      NbtTile(NBTTagCompound nbt, int x, int y, int z) {
         this.nbt = nbt;
         xCoord = x;
         yCoord = y;
         zCoord = z;
      }

      @Override
      @SuppressWarnings("unchecked")
      public void writeToNBT(NBTTagCompound tag) {
         for (String key : (java.util.Set<String>)nbt.func_150296_c()) {
            NBTBase value = nbt.getTag(key);
            tag.setTag(key, value.copy());
         }
      }

      @Override
      public boolean canUpdate() {
         return false;
      }
   }

   /**
    * Saves into Schematica's schematic folder in any of {@link MultiFormatSaver.Format}. An existing file is never
    * overwritten (name_2, name_3, ...). Returns the written file, or null on failure.
    */
   public static File export(MbModel model, String userName, MultiFormatSaver.Format format) {
      if (model == null || model.cells.isEmpty() || format == null) {
         return null;
      }
      try {
         Minecraft mc = Minecraft.getMinecraft();
         File dir = ConfigurationHandler.schematicDirectory;
         if (dir == null) {
            dir = new File(mc.mcDataDir, "schematics");
         }
         dir.mkdirs();
         String base = fileName(userName, model.name);
         File file = new File(dir, base + format.ext);
         for (int i = 2; file.exists(); i++) {
            file = new File(dir, base + "_" + i + format.ext);
         }
         int[] size = model.size();
         if ((long)size[0] * size[1] * size[2] > MAX_VOLUME || size[0] > 32767 || size[1] > 32767 || size[2] > 32767) {
            return null;
         }
         Schematic schematic = new Schematic(new ItemStack(Blocks.iron_block), size[0], size[1], size[2]);
         for (MbModel.Cell c : model.cells.values()) {
            schematic.setBlock(c.x, c.y, c.z, c.block, c.meta);
            if (c.mteId >= 0) {
               schematic.setTileEntity(c.x, c.y, c.z, new NbtTile(tileNbt(model, c), c.x, c.y, c.z));
            }
         }
         SchematicWorld world = new SchematicWorld(schematic, file.getName());
         boolean ok = MultiFormatSaver.save(mc.thePlayer, dir, file.getName(), format, world,
               new Vector3i(0, 0, 0), new Vector3i(size[0] - 1, size[1] - 1, size[2] - 1));
         return ok && file.length() > 0 ? file : null;
      } catch (Throwable t) {
         FMLLog.warning("[ANSAutoBuilder] Multiblock export failed: %s", t.toString());
         return null;
      }
   }

   /** True when {@link #showHologram} would wipe an editor scene or its undo history: confirm with the player first. */
   public static boolean hologramWouldClearEditor() {
      return !SchematicEditorState.sceneItems.isEmpty() || SchematicEditorState.canUndo() || SchematicEditorState.canRedo();
   }

   /** Makes the model the active hologram next to the player. */
   public static void showHologram(MbModel model) {
      int[] size = model.size();
      Schematic schematic = new Schematic(new ItemStack(Blocks.iron_block), size[0], size[1], size[2]);
      for (MbModel.Cell c : model.cells.values()) {
         schematic.setBlock(c.x, c.y, c.z, c.block, c.meta);
         if (c.mteId >= 0) {
            attachTileEntity(schematic, c, tileNbt(model, c));
         }
      }
      SchematicWorld world = new SchematicWorld(schematic, model.name + ".schematic");
      int[] at = nextToPlayer();
      world.position.set(at[0], at[1], at[2]);
      world.isRendering = true;
      SchematicEditorState.clearScene();
      ClientProxy.schematic = world;
      RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(world);
      SchematicPrinter.INSTANCE.setSchematic(world);
      MultiblockHighlighter.enabled = true;
      MultiblockHighlighter.invalidate();
   }

   /** Adds the model as an object of the editor scene; the caller then opens GuiSchematicEditor. */
   public static void addToEditor(MbModel model) {
      int[] size = model.size();
      int[] at = nextToPlayer();
      SchematicEditorState.SceneItem item =
            new SchematicEditorState.SceneItem(model.name, at[0], at[1], at[2], size[0], size[1], size[2]);
      for (MbModel.Cell c : model.cells.values()) {
         item.blocks.put(SchematicEditorState.SceneItem.key(c.x, c.y, c.z), new SchematicEditorState.BlockCell(
               net.minecraft.block.Block.getIdFromBlock(c.block), c.meta, c.mteId >= 0 ? tileNbt(model, c) : null));
      }
      SchematicEditorState.editorMode = true;
      SchematicEditorState.pushUndo();
      SchematicEditorState.sceneItems.add(item);
      SchematicEditorState.selectedIndex = SchematicEditorState.sceneItems.size() - 1;
      SchematicEditorState.syncToActiveHologram();
   }

   private static int[] nextToPlayer() {
      Minecraft mc = Minecraft.getMinecraft();
      return new int[] {(int)Math.floor(mc.thePlayer.posX) + 1, (int)Math.floor(mc.thePlayer.posY),
            (int)Math.floor(mc.thePlayer.posZ) + 1};
   }

   private static NBTTagCompound tileNbt(MbModel model, MbModel.Cell c) {
      Object mte = MbStats.metaTileEntity(c.mteId);
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.setString("id", mte != null && MbStats.isA(mte, "MetaPipeEntity") ? "BaseMetaPipeEntity" : "BaseMetaTileEntity");
      nbt.setInteger("x", c.x);
      nbt.setInteger("y", c.y);
      nbt.setInteger("z", c.z);
      nbt.setShort("mID", (short)c.mteId);
      nbt.setByte("mFacing", (byte)(c.mteId == model.controllerId ? model.facing : MbLayout.outward(model, c)));
      nbt.setByte("mColor", (byte)0);
      return nbt;
   }

   // Same steps as GtBlocks.attachTileEntity, copied because that class is going away.
   private static void attachTileEntity(Schematic schematic, MbModel.Cell c, NBTTagCompound nbt) {
      try {
         TileEntity tile = null;
         try {
            tile = c.block.createTileEntity(null, c.meta);
         } catch (Throwable t) {
            // fall back to loading from NBT
         }
         if (tile == null) {
            tile = TileEntity.createAndLoadEntity(nbt);
         } else {
            tile.readFromNBT((NBTTagCompound)nbt.copy());
         }
         if (tile != null) {
            tile.xCoord = c.x;
            tile.yCoord = c.y;
            tile.zCoord = c.z;
            schematic.setTileEntity(c.x, c.y, c.z, tile);
         }
      } catch (Throwable t) {
         FMLLog.warning("[ANSAutoBuilder] Tile entity for mID %d failed: %s", c.mteId, t.toString());
      }
   }

   private static String fileName(String wanted, String fallback) {
      String text = wanted == null || wanted.trim().isEmpty() ? fallback : wanted.trim();
      for (MultiFormatSaver.Format f : MultiFormatSaver.Format.values()) {
         if (text.toLowerCase(java.util.Locale.ROOT).endsWith(f.ext)) {
            text = text.substring(0, text.length() - f.ext.length());
            break;
         }
      }
      StringBuilder safe = new StringBuilder();
      for (int i = 0; i < text.length() && safe.length() < 64; i++) {
         char c = text.charAt(i);
         safe.append(Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == ' ' || c == '.' && safe.length() > 0 ? c : '_');
      }
      return safe.length() == 0 ? "multiblock" : safe.toString();
   }
}
