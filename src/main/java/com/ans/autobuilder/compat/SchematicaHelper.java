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

   public static ISchematic getUnderlyingSchematic(SchematicWorld var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            if (schematicField == null) {
               schematicField = SchematicWorld.class.getDeclaredField("schematic");
               schematicField.setAccessible(true);
            }

            return (ISchematic)schematicField.get(var0);
         } catch (Throwable var2) {
            return null;
         }
      }
   }

   public static List<SchematicaHelper.BlockEntry> collectBlocksToPlace() {
      return collectBlocksWithStats().entries;
   }

   public static SchematicaHelper.CollectResult collectBlocksWithStats() {
      ArrayList<SchematicaHelper.BlockEntry> var0 = new ArrayList<>();
      int var1 = 0;
      int var2 = 0;
      SchematicWorld var3 = getActiveSchematic();
      if (var3 == null) {
         return new SchematicaHelper.CollectResult(var0, 0, 0);
      } else {
         int var4 = var3.position.x;
         int var5 = var3.position.y;
         int var6 = var3.position.z;
         int var7 = var3.getWidth();
         int var8 = var3.func_72800_K();
         int var9 = var3.getLength();

         for (int var10 = 0; var10 < var8; var10++) {
            if (!var3.isRenderingLayer || var3.renderingLayer == var10) {
               for (int var11 = 0; var11 < var7; var11++) {
                  for (int var12 = 0; var12 < var9; var12++) {
                     Block var13 = var3.func_147439_a(var11, var10, var12);
                     if (var13 != null && var13 != Blocks.field_150350_a) {
                        if (ModTileCompat.isLiquidBlock(var13)) {
                           var1++;
                        } else {
                           int var14 = var3.func_72805_g(var11, var10, var12);
                           int var15 = Block.func_149682_b(var13);
                           TileEntity var16 = var3.func_147438_o(var11, var10, var12);
                           NBTTagCompound var17 = ModTileCompat.captureAndSanitizeTileNbt(var16);
                           var0.add(new SchematicaHelper.BlockEntry(var4 + var11, var5 + var10, var6 + var12, var15, var14, var17));
                        }
                     }
                  }
               }
            }
         }

         try {
            if (var3.field_72996_f != null) {
               for (Object var20 : var3.field_72996_f) {
                  if (var20 instanceof Entity && !(var20 instanceof EntityPlayer)) {
                     var2++;
                  }
               }
            }
         } catch (Throwable var18) {
         }

         return new SchematicaHelper.CollectResult(var0, var1, var2);
      }
   }

   public static List<SchematicaHelper.MaterialSummary> summarizeMaterials(List<SchematicaHelper.BlockEntry> var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (SchematicaHelper.BlockEntry var3 : var0) {
         Block var4 = Block.func_149729_e(var3.blockId);
         if (var4 != null && var4 != Blocks.field_150350_a && !ModTileCompat.isLiquidBlock(var4)) {
            List var5 = ModTileCompat.resolveItemStacks(var4, var3.meta, var3.tileNbt);

            for (int var6 = 0; var6 < var5.size(); var6++) {
               ItemStack var7 = (ItemStack)var5.get(var6);
               if (var7 != null && var7.func_77973_b() != null) {
                  int var8 = var7.func_77960_j();
                  String var9 = Item.func_150891_b(var7.func_77973_b()) + ":" + var8;
                  SchematicaHelper.MaterialSummary var10 = (SchematicaHelper.MaterialSummary)var1.get(var9);
                  if (var10 == null) {
                     var1.put(var9, new SchematicaHelper.MaterialSummary(new ItemStack(var7.func_77973_b(), 1, var8), 1));
                  } else {
                     var10.count++;
                  }
               }
            }
         }
      }

      return new ArrayList<>(var1.values());
   }

   public static class BlockEntry {
      public final int x;
      public final int y;
      public final int z;
      public final int blockId;
      public final int meta;
      public final NBTTagCompound tileNbt;

      public BlockEntry(int var1, int var2, int var3, int var4, int var5, NBTTagCompound var6) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.blockId = var4;
         this.meta = var5;
         this.tileNbt = var6;
      }
   }

   public static class CollectResult {
      public final List<SchematicaHelper.BlockEntry> entries;
      public final int skippedLiquids;
      public final int skippedEntities;

      public CollectResult(List<SchematicaHelper.BlockEntry> var1, int var2, int var3) {
         this.entries = var1;
         this.skippedLiquids = var2;
         this.skippedEntities = var3;
      }
   }

   public static class MaterialSummary {
      public final ItemStack stack;
      public int count;

      public MaterialSummary(ItemStack var1, int var2) {
         this.stack = var1;
         this.count = var2;
      }
   }
}
