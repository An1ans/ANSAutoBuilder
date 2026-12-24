package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockEntry {
   public static final BlockEntry AIR = new BlockEntry(Blocks.air, 0);
   public final Block block;
   public final int meta;
   public final String registryName;

   public BlockEntry(Block var1, int var2) {
      this.block = var1 != null ? var1 : Blocks.air;
      this.meta = Math.max(0, Math.min(15, var2));
      String var3 = GameData.getBlockRegistry().getNameForObject(this.block);
      this.registryName = var3 != null ? var3 : "minecraft:air";
   }

   public String getModId() {
      int var1 = this.registryName.indexOf(58);
      return var1 > 0 ? this.registryName.substring(0, var1) : "minecraft";
   }

   public boolean isTransparent() {
      if (this.isAir()) {
         return true;
      } else {
         String var1 = this.registryName.toLowerCase();
         return var1.contains("glass") || var1.contains("ice") || var1.contains("leaves") || !this.block.isOpaqueCube();
      }
   }

   public ItemStack toItemStack() {
      if (this.isAir()) {
         return null;
      } else {
         Item var1 = Item.getItemFromBlock(this.block);
         return var1 == null ? null : new ItemStack(var1, 1, this.meta);
      }
   }

   public boolean isAir() {
      return this.block == Blocks.air;
   }

   public String getSpec() {
      return this.meta == 0 ? this.registryName : this.registryName + ":" + this.meta;
   }

   public String getDisplayName() {
      if (this.isAir()) {
         return "Air";
      } else {
         String var1 = this.block.getLocalizedName();
         if (var1 != null && !var1.isEmpty() && !var1.startsWith("tile.")) {
            return this.meta == 0 ? var1 : var1 + " (" + this.meta + ")";
         } else {
            String var2 = this.registryName.contains(":") ? this.registryName.substring(this.registryName.indexOf(58) + 1) : this.registryName;
            return this.meta == 0 ? var2 : var2 + ":" + this.meta;
         }
      }
   }

   public int getColorRGB() {
      if (this.isAir()) {
         return 0;
      } else {
         try {
            MapColor var1 = this.block.getMapColor(this.meta);
            if (var1 != null && var1.colorValue != 0) {
               return var1.colorValue;
            }
         } catch (Throwable var5) {
         }

         int var6 = Math.abs(this.getSpec().hashCode());
         int var2 = 80 + (var6 & 127);
         int var3 = 80 + (var6 >> 7 & 127);
         int var4 = 80 + (var6 >> 14 & 127);
         return var2 << 16 | var3 << 8 | var4;
      }
   }

   public static BlockEntry parse(String var0) {
      if (var0 == null) {
         return AIR;
      } else {
         String var1 = var0.trim();
         if (!var1.isEmpty() && !"air".equalsIgnoreCase(var1) && !"minecraft:air".equalsIgnoreCase(var1)) {
            int var2 = 0;
            String var3 = var1;
            int var4 = var1.lastIndexOf(58);
            if (var4 > 0) {
               String var5 = var1.substring(var4 + 1);
               if (var5.matches("\\d+")) {
                  try {
                     var2 = Integer.parseInt(var5);
                  } catch (NumberFormatException var7) {
                     return AIR;
                  }

                  var3 = var1.substring(0, var4);
               }
            }

            if (!var3.contains(":")) {
               var3 = "minecraft:" + var3;
            }

            Block var8 = (Block)GameData.getBlockRegistry().getObject(var3);
            if (var8 == null || var8 == Blocks.air) {
               var8 = resolveAlias(var3);
            }

            return var8 == null ? AIR : new BlockEntry(var8, var2);
         } else {
            return AIR;
         }
      }
   }

   private static Block resolveAlias(String var0) {
      String var1 = var0.toLowerCase();
      if (var1.contains("concrete")) {
         return Blocks.stained_hardened_clay;
      } else if (var1.contains("steel") || var1.contains("casing")) {
         return Blocks.iron_block;
      } else if (var1.contains("glass_pane")) {
         return Blocks.glass_pane;
      } else if (var1.contains("glass")) {
         return Blocks.glass;
      } else if (var1.contains("brick")) {
         return Blocks.brick_block;
      } else if (var1.contains("stone_brick")) {
         return Blocks.stonebrick;
      } else if (var1.contains("plank") || var1.contains("wood")) {
         return Blocks.planks;
      } else if (var1.contains("log")) {
         return Blocks.log;
      } else if (var1.contains("cobble")) {
         return Blocks.cobblestone;
      } else if (var1.contains("stone")) {
         return Blocks.stone;
      } else if (var1.contains("glow") || var1.contains("lamp") || var1.contains("light")) {
         return Blocks.glowstone;
      } else if (var1.contains("obsidian")) {
         return Blocks.obsidian;
      } else if (var1.contains("quartz")) {
         return Blocks.quartz_block;
      } else if (var1.contains("iron")) {
         return Blocks.iron_block;
      } else if (var1.contains("gold")) {
         return Blocks.gold_block;
      } else if (var1.contains("wool")) {
         return Blocks.wool;
      } else if (var1.contains("slab")) {
         return Blocks.stone_slab;
      } else if (var1.contains("stair")) {
         return Blocks.stone_brick_stairs;
      } else if (var1.contains("fence")) {
         return Blocks.fence;
      } else if (var1.contains("door")) {
         return Blocks.wooden_door;
      } else {
         return var1.contains("torch") ? Blocks.torch : null;
      }
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof BlockEntry)) {
         return false;
      } else {
         BlockEntry var2 = (BlockEntry)var1;
         return this.meta == var2.meta && Objects.equals(this.block, var2.block);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.block, this.meta);
   }
}
