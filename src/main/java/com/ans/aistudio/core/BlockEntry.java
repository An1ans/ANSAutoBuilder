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

   public BlockEntry(Block block9, int value198) {
      this.block = block9 != null ? block9 : Blocks.air;
      this.meta = Math.max(0, Math.min(15, value198));
      String nameForObject = GameData.getBlockRegistry().getNameForObject(this.block);
      this.registryName = nameForObject != null ? nameForObject : "minecraft:air";
   }

   public String getModId() {
      int value198 = this.registryName.indexOf(58);
      return value198 > 0 ? this.registryName.substring(0, value198) : "minecraft";
   }

   public boolean isTransparent() {
      if (this.isAir()) {
         return true;
      } else {
         String string65 = this.registryName.toLowerCase();
         return string65.contains("glass") || string65.contains("ice") || string65.contains("leaves") || !this.block.isOpaqueCube();
      }
   }

   public ItemStack toItemStack() {
      if (this.isAir()) {
         return null;
      } else {
         Item itemFromBlock = Item.getItemFromBlock(this.block);
         return itemFromBlock == null ? null : new ItemStack(itemFromBlock, 1, this.meta);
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
         String localizedName = this.block.getLocalizedName();
         if (localizedName != null && !localizedName.isEmpty() && !localizedName.startsWith("tile.")) {
            return this.meta == 0 ? localizedName : localizedName + " (" + this.meta + ")";
         } else {
            String string65 = this.registryName.contains(":") ? this.registryName.substring(this.registryName.indexOf(58) + 1) : this.registryName;
            return this.meta == 0 ? string65 : string65 + ":" + this.meta;
         }
      }
   }

   public int getColorRGB() {
      if (this.isAir()) {
         return 0;
      } else {
         try {
            MapColor mapColor = this.block.getMapColor(this.meta);
            if (mapColor != null && mapColor.colorValue != 0) {
               return mapColor.colorValue;
            }
         } catch (Throwable throwable11) {
         }

         int spec4 = Math.abs(this.getSpec().hashCode());
         int value198 = 80 + (spec4 & 127);
         int value199 = 80 + (spec4 >> 7 & 127);
         int value200 = 80 + (spec4 >> 14 & 127);
         return value198 << 16 | value199 << 8 | value200;
      }
   }

   public static BlockEntry parse(String string65) {
      if (string65 == null) {
         return AIR;
      } else {
         String string66 = string65.trim();
         if (!string66.isEmpty() && !"air".equalsIgnoreCase(string66) && !"minecraft:air".equalsIgnoreCase(string66)) {
            int value198 = 0;
            String string67 = string66;
            int value199 = string66.lastIndexOf(58);
            if (value199 > 0) {
               String string68 = string66.substring(value199 + 1);
               if (string68.matches("\\d+")) {
                  try {
                     value198 = Integer.parseInt(string68);
                  } catch (NumberFormatException numberFormatException) {
                     return AIR;
                  }

                  string67 = string66.substring(0, value199);
               }
            }

            if (!string67.contains(":")) {
               string67 = "minecraft:" + string67;
            }

            Block object2 = (Block)GameData.getBlockRegistry().getObject(string67);
            if (object2 == null || object2 == Blocks.air) {
               object2 = resolveAlias(string67);
            }

            return object2 == null ? AIR : new BlockEntry(object2, value198);
         } else {
            return AIR;
         }
      }
   }

   private static Block resolveAlias(String string65) {
      String string66 = string65.toLowerCase();
      if (string66.contains("concrete")) {
         return Blocks.stained_hardened_clay;
      } else if (string66.contains("steel") || string66.contains("casing")) {
         return Blocks.iron_block;
      } else if (string66.contains("glass_pane")) {
         return Blocks.glass_pane;
      } else if (string66.contains("glass")) {
         return Blocks.glass;
      } else if (string66.contains("brick")) {
         return Blocks.brick_block;
      } else if (string66.contains("stone_brick")) {
         return Blocks.stonebrick;
      } else if (string66.contains("plank") || string66.contains("wood")) {
         return Blocks.planks;
      } else if (string66.contains("log")) {
         return Blocks.log;
      } else if (string66.contains("cobble")) {
         return Blocks.cobblestone;
      } else if (string66.contains("stone")) {
         return Blocks.stone;
      } else if (string66.contains("glow") || string66.contains("lamp") || string66.contains("light")) {
         return Blocks.glowstone;
      } else if (string66.contains("obsidian")) {
         return Blocks.obsidian;
      } else if (string66.contains("quartz")) {
         return Blocks.quartz_block;
      } else if (string66.contains("iron")) {
         return Blocks.iron_block;
      } else if (string66.contains("gold")) {
         return Blocks.gold_block;
      } else if (string66.contains("wool")) {
         return Blocks.wool;
      } else if (string66.contains("slab")) {
         return Blocks.stone_slab;
      } else if (string66.contains("stair")) {
         return Blocks.stone_brick_stairs;
      } else if (string66.contains("fence")) {
         return Blocks.fence;
      } else if (string66.contains("door")) {
         return Blocks.wooden_door;
      } else {
         return string66.contains("torch") ? Blocks.torch : null;
      }
   }

   @Override
   public boolean equals(Object object2) {
      if (this == object2) {
         return true;
      } else if (!(object2 instanceof BlockEntry)) {
         return false;
      } else {
         BlockEntry blockEntry54 = (BlockEntry)object2;
         return this.meta == blockEntry54.meta && Objects.equals(this.block, blockEntry54.block);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.block, this.meta);
   }
}
