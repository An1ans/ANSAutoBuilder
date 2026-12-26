package com.ans.aistudio.core;

import com.ans.autobuilder.compat.ArchCraft;
import com.ans.autobuilder.compat.ModTileCompat;
import cpw.mods.fml.common.registry.GameData;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class BlockEntry {
   public static final BlockEntry AIR = new BlockEntry(Blocks.air, 0);
   public final Block block;
   public final int meta;
   public final String registryName;
   /** Cleaned tile entity data (shape and material, machine id, sign text), or null. Never changed after creation. */
   public final NBTTagCompound tile;
   private String spec;

   public BlockEntry(Block block9, int value198) {
      this(block9, value198, null);
   }

   public BlockEntry(Block block9, int value198, NBTTagCompound tile) {
      this.tile = tile == null || tile.hasNoTags() ? null : tile;
      this.block = block9 != null ? block9 : Blocks.air;
      this.meta = Math.max(0, Math.min(15, value198));
      String nameForObject = GameData.getBlockRegistry().getNameForObject(this.block);
      this.registryName = nameForObject != null ? nameForObject : "minecraft:air";
   }

   public static BlockEntry of(Block block, int meta, TileEntity tile) {
      return block == null || block == Blocks.air ? AIR : new BlockEntry(block, meta, ModTileCompat.captureAndSanitizeTileNbt(tile));
   }

   public boolean isShape() {
      return this.tile != null && ArchCraft.isShape(this.block);
   }

   /** The block whose icon and colour this one shows: a shape looks like its material. */
   public BlockEntry look() {
      if (!this.isShape()) return this;
      Object[] base = ArchCraft.base(this.tile);
      return new BlockEntry((Block)base[0], (Integer)base[1]);
   }

   /** This block after the build was turned or mirrored, see {@link ArchCraft#rotation} and {@link ArchCraft#mirror}. */
   public BlockEntry turned(int[][] by) {
      if (this.tile == null) return this;
      NBTTagCompound tag = (NBTTagCompound)this.tile.copy();
      if (this.isShape()) {
         ArchCraft.transform(tag, by);
      } else if (tag.hasKey("mID")) {
         int facing = tag.getInteger("mFacing");
         if (tag.hasKey("mFacing") && facing >= 0 && facing < 6) tag.setShort("mFacing", (short)ArchCraft.side(by, facing));
         if (tag.hasKey("mConnections")) tag.setByte("mConnections", (byte)ArchCraft.sides(by, tag.getInteger("mConnections") & 63));
      } else {
         return this;
      }
      return new BlockEntry(this.block, this.meta, tag);
   }

   public String getModId() {
      int value198 = this.registryName.indexOf(58);
      return value198 > 0 ? this.registryName.substring(0, value198) : "minecraft";
   }

   public boolean isTransparent() {
      if (this.isAir()) {
         return true;
      } else {
         String string65 = this.registryName.toLowerCase(java.util.Locale.ROOT);
         return string65.contains("glass") || string65.contains("ice") || string65.contains("leaves") || !this.block.isOpaqueCube();
      }
   }

   public ItemStack toItemStack() {
      if (this.isAir()) {
         return null;
      } else {
         if (this.tile != null) {
            List<ItemStack> stacks = ModTileCompat.resolveItemStacks(this.block, this.meta, this.tile);
            if (!stacks.isEmpty()) return stacks.get(0);
         }
         Item itemFromBlock = Item.getItemFromBlock(this.block);
         return itemFromBlock == null ? null : new ItemStack(itemFromBlock, 1, this.meta);
      }
   }

   public boolean isAir() {
      return this.block == Blocks.air;
   }

   public String getSpec() {
      if (this.spec == null) {
         String plain = this.meta == 0 ? this.registryName : this.registryName + ":" + this.meta;
         this.spec = this.tile == null ? plain : this.isShape() && ArchCraft.plain(this.tile) ? ArchCraft.describe(this.block, this.tile) : plain + "#" + pack(this.tile);
      }
      return this.spec;
   }

   private static String pack(NBTTagCompound tag) {
      try {
         return Base64.getEncoder().encodeToString(CompressedStreamTools.compress(tag));
      } catch (IOException exception) {
         return "";
      }
   }

   /** Bounded, because presets and projects come from other people. */
   private static NBTTagCompound unpack(String text) {
      try {
         return text.length() > 32768 ? null : ModTileCompat.sanitizeTileNbt(CompressedStreamTools.func_152457_a(Base64.getDecoder().decode(text), new NBTSizeTracker(262144L)), true);
      } catch (IOException | RuntimeException exception) {
         return null;
      }
   }

   public String getDisplayName() {
      if (this.isAir()) {
         return "Air";
      } else {
         if (this.tile != null) {
            try {
               return this.toItemStack().getDisplayName();
            } catch (Throwable throwable) {
               // The plain block name below.
            }
         }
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
      } else if (this.isShape()) {
         return this.look().getColorRGB();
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
         if (ArchCraft.isText(string66)) {
            BlockEntry base = parse(ArchCraft.materialOf(string66));
            NBTTagCompound shape = ArchCraft.parse(string66, base.block, base.meta);
            return shape == null ? base : new BlockEntry(ArchCraft.blockOf(string66), 0, shape);
         }
         int hash = string66.indexOf('#');
         if (hash > 0) {
            BlockEntry plain = parse(string66.substring(0, hash));
            return plain.isAir() ? AIR : new BlockEntry(plain.block, plain.meta, unpack(string66.substring(hash + 1)));
         }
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
      String string66 = string65.toLowerCase(java.util.Locale.ROOT);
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
         return this.meta == blockEntry54.meta && Objects.equals(this.block, blockEntry54.block) && Objects.equals(this.tile, blockEntry54.tile);
      }
   }

   @Override
   public int hashCode() {
      return this.tile == null ? Objects.hash(this.block, this.meta) : Objects.hash(this.block, this.meta, this.tile);
   }
}
