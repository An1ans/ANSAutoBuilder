package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class BlockEntry {
   public static final BlockEntry AIR = new BlockEntry(Blocks.field_150350_a, 0);
   public final Block block;
   public final int meta;
   public final String registryName;

   public BlockEntry(Block var1, int var2) {
      this.block = var1 != null ? var1 : Blocks.field_150350_a;
      this.meta = Math.max(0, Math.min(15, var2));
      String var3 = GameData.getBlockRegistry().func_148750_c(this.block);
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
         return var1.contains("glass") || var1.contains("ice") || var1.contains("leaves") || !this.block.func_149662_c();
      }
   }

   public ItemStack toItemStack() {
      if (this.isAir()) {
         return null;
      } else {
         Item var1 = Item.func_150898_a(this.block);
         return var1 == null ? null : new ItemStack(var1, 1, this.meta);
      }
   }

   public boolean isAir() {
      return this.block == Blocks.field_150350_a;
   }

   public String getSpec() {
      return this.meta == 0 ? this.registryName : this.registryName + ":" + this.meta;
   }

   public String getDisplayName() {
      if (this.isAir()) {
         return "Air";
      } else {
         String var1 = this.block.func_149732_F();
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
            MapColor var1 = this.block.func_149728_f(this.meta);
            if (var1 != null && var1.field_76291_p != 0) {
               return var1.field_76291_p;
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

            Block var8 = (Block)GameData.getBlockRegistry().func_82594_a(var3);
            if (var8 == null || var8 == Blocks.field_150350_a) {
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
         return Blocks.field_150406_ce;
      } else if (var1.contains("steel") || var1.contains("casing")) {
         return Blocks.field_150339_S;
      } else if (var1.contains("glass_pane")) {
         return Blocks.field_150410_aZ;
      } else if (var1.contains("glass")) {
         return Blocks.field_150359_w;
      } else if (var1.contains("brick")) {
         return Blocks.field_150336_V;
      } else if (var1.contains("stone_brick")) {
         return Blocks.field_150417_aV;
      } else if (var1.contains("plank") || var1.contains("wood")) {
         return Blocks.field_150344_f;
      } else if (var1.contains("log")) {
         return Blocks.field_150364_r;
      } else if (var1.contains("cobble")) {
         return Blocks.field_150347_e;
      } else if (var1.contains("stone")) {
         return Blocks.field_150348_b;
      } else if (var1.contains("glow") || var1.contains("lamp") || var1.contains("light")) {
         return Blocks.field_150426_aN;
      } else if (var1.contains("obsidian")) {
         return Blocks.field_150343_Z;
      } else if (var1.contains("quartz")) {
         return Blocks.field_150371_ca;
      } else if (var1.contains("iron")) {
         return Blocks.field_150339_S;
      } else if (var1.contains("gold")) {
         return Blocks.field_150340_R;
      } else if (var1.contains("wool")) {
         return Blocks.field_150325_L;
      } else if (var1.contains("slab")) {
         return Blocks.field_150333_U;
      } else if (var1.contains("stair")) {
         return Blocks.field_150390_bg;
      } else if (var1.contains("fence")) {
         return Blocks.field_150422_aJ;
      } else if (var1.contains("door")) {
         return Blocks.field_150466_ao;
      } else {
         return var1.contains("torch") ? Blocks.field_150478_aa : null;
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
