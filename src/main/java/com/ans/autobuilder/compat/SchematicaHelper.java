package com.ans.autobuilder.compat;

import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@SideOnly(Side.CLIENT)
public class SchematicaHelper {
   private static Field schematicField;

   public static SchematicWorld getActiveSchematic() {
      return ClientProxy.schematic;
   }

   public static ISchematic getUnderlyingSchematic(SchematicWorld schematicWorld) {
      if (schematicWorld == null) {
         return null;
      } else {
         try {
            if (schematicField == null) {
               schematicField = SchematicWorld.class.getDeclaredField("schematic");
               schematicField.setAccessible(true);
            }

            return (ISchematic)schematicField.get(schematicWorld);
         } catch (Throwable ex) {
            return null;
         }
      }
   }

   public static List<SchematicaHelper.BlockEntry> collectBlocksToPlace() {
      return collectBlocksWithStats().entries;
   }

   public static SchematicaHelper.CollectResult collectBlocksWithStats() {
      ArrayList<SchematicaHelper.BlockEntry> list = new ArrayList<>();
      int index = 0;
      int value = 0;
      SchematicWorld schematicWorld = getActiveSchematic();
      if (schematicWorld == null) {
         return new SchematicaHelper.CollectResult(list, 0, 0);
      } else {
         int value2 = schematicWorld.position.x;
         int value3 = schematicWorld.position.y;
         int value4 = schematicWorld.position.z;
         int width = schematicWorld.getWidth();
         int height = schematicWorld.getHeight();
         int length = schematicWorld.getLength();

         for (int i = 0; i < height; i++) {
            if (!schematicWorld.isRenderingLayer || schematicWorld.renderingLayer == i) {
               for (int j = 0; j < width; j++) {
                  for (int k = 0; k < length; k++) {
                     Block block = schematicWorld.getBlock(j, i, k);
                     if (block != null && block != Blocks.air) {
                        if (ModTileCompat.isLiquidBlock(block)) {
                           index++;
                        } else {
                           int blockMetadata = schematicWorld.getBlockMetadata(j, i, k);
                           int idFromBlock = Block.getIdFromBlock(block);
                           TileEntity tile = schematicWorld.getTileEntity(j, i, k);
                           NBTTagCompound tag = ModTileCompat.captureAndSanitizeTileNbt(tile);
                           list.add(new SchematicaHelper.BlockEntry(value2 + j, value3 + i, value4 + k, idFromBlock, blockMetadata, tag));
                        }
                     }
                  }
               }
            }
         }

         try {
            if (schematicWorld.loadedEntityList != null) {
               for (Object value5 : schematicWorld.loadedEntityList) {
                  if (value5 instanceof Entity && !(value5 instanceof EntityPlayer)) {
                     value++;
                  }
               }
            }
         } catch (Throwable ex) {
         }

         return new SchematicaHelper.CollectResult(list, index, value);
      }
   }

   public static List<SchematicaHelper.MaterialSummary> summarizeMaterials(List<SchematicaHelper.BlockEntry> list) {
      LinkedHashMap linkedHashMap = new LinkedHashMap();

      for (SchematicaHelper.BlockEntry blockEntry : list) {
         Block block = Block.getBlockById(blockEntry.blockId);
         if (block != null && block != Blocks.air && !ModTileCompat.isLiquidBlock(block)) {
            List list2 = ModTileCompat.resolveItemStacks(block, blockEntry.meta, blockEntry.tileNbt);

            for (int i = 0; i < list2.size(); i++) {
               ItemStack stack = (ItemStack)list2.get(i);
               if (stack != null && stack.getItem() != null) {
                  int itemDamage = stack.getItemDamage();
                  String idFromItem = Item.getIdFromItem(stack.getItem()) + ":" + itemDamage;
                  SchematicaHelper.MaterialSummary materialSummary = (SchematicaHelper.MaterialSummary)linkedHashMap.get(idFromItem);
                  if (materialSummary == null) {
                     linkedHashMap.put(idFromItem, new SchematicaHelper.MaterialSummary(new ItemStack(stack.getItem(), 1, itemDamage), 1));
                  } else {
                     materialSummary.count++;
                  }
               }
            }
         }
      }

      return new ArrayList<>(linkedHashMap.values());
   }

   public static class BlockEntry {
      public final int x;
      public final int y;
      public final int z;
      public final int blockId;
      public final int meta;
      public final NBTTagCompound tileNbt;

      public BlockEntry(int x, int y, int z, int blockId, int meta, NBTTagCompound tileNbt) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.blockId = blockId;
         this.meta = meta;
         this.tileNbt = tileNbt;
      }
   }

   public static class CollectResult {
      public final List<SchematicaHelper.BlockEntry> entries;
      public final int skippedLiquids;
      public final int skippedEntities;

      public CollectResult(List<SchematicaHelper.BlockEntry> entries, int skippedLiquids, int skippedEntities) {
         this.entries = entries;
         this.skippedLiquids = skippedLiquids;
         this.skippedEntities = skippedEntities;
      }
   }

   public static class MaterialSummary {
      public final ItemStack stack;
      public int count;

      public MaterialSummary(ItemStack stack, int count) {
         this.stack = stack;
         this.count = count;
      }
   }
}
