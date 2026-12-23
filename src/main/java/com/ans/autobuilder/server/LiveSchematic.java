package com.ans.autobuilder.server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public final class LiveSchematic {
   public final LiveGrid grid;
   private final NBTTagCompound root;
   public final long estimatedMemory;

   private LiveSchematic(NBTTagCompound var1, LiveGrid var2, long var3) {
      this.root = var1;
      this.grid = var2;
      this.estimatedMemory = var3 * 4L + var2.volume() * 5L + 65536L;
   }

   public static LiveSchematic load(String var0, byte[] var1, int var2) throws IOException {
      SchematicGuard.validate(var0, var1);
      if (!var0.toLowerCase(Locale.ROOT).endsWith(".schematic")) {
         throw new IOException("Потрібен формат .schematic");
      } else if ((var1[0] & 255) == 31 && (var1[1] & 255) == 139) {
         long var3 = 0L;
         byte[] var5 = new byte[8192];
         GZIPInputStream var6 = new GZIPInputStream(new ByteArrayInputStream(var1));

         int var7;
         try {
            while ((var7 = var6.read(var5)) != -1) {
               var3 += var7;
               if (var3 > 8388608L) {
                  throw new IOException("Live: розпакований файл перевищує 8 МБ");
               }
            }
         } catch (Throwable var29) {
            try {
               var6.close();
            } catch (Throwable var28) {
               var29.addSuppressed(var28);
            }

            throw var29;
         }

         var6.close();
         NBTTagCompound var30 = CompressedStreamTools.func_74796_a(new ByteArrayInputStream(var1));
         var7 = var30.func_74765_d("Width") & '\uffff';
         int var8 = var30.func_74765_d("Height") & '\uffff';
         int var9 = var30.func_74765_d("Length") & '\uffff';
         long var10 = (long)var7 * var8 * var9;
         if (var7 >= 1 && var8 >= 1 && var9 >= 1 && var10 <= Math.min(var2, 250000)) {
            int var12 = (int)var10;
            byte[] var13 = var30.func_74770_j("Blocks");
            byte[] var14 = var30.func_74770_j("Data");
            byte[] var15 = var30.func_74770_j("AddBlocks");
            byte[] var16 = var30.func_74770_j("Add");
            if (var13.length == var12
               && var14.length == var12
               && (var15.length == 0 || var15.length == (var12 + 1) / 2)
               && (var16.length == 0 || var16.length == var12)) {
               HashMap var17 = new HashMap();
               NBTTagCompound var18 = var30.func_74775_l("SchematicaMapping");

               for (Object var20 : var18.func_150296_c()) {
                  String var21 = String.valueOf(var20);
                  int var22 = var18.func_74765_d(var21) & '\uffff';
                  Object var23 = Block.field_149771_c.func_82594_a(var21);
                  if (var23 instanceof Block && (var23 != Blocks.field_150350_a || var22 == 0)) {
                     int var24 = Block.func_149682_b((Block)var23);
                     if (var24 >= 0 && var24 <= 65535 && var17.put(var22, var24) == null) {
                        continue;
                     }

                     throw new IOException("Некоректне відображення ID");
                  }

                  throw new IOException("Немає блоку " + var21);
               }

               int[] var32 = new int[var12];
               BitSet var33 = new BitSet(var12);
               boolean var34 = var16.length == var12;

               for (int var35 = 0; var35 < var12; var35++) {
                  int var38 = var13[var35] & 255
                     | (var34 ? (var16[var35] & 255) << 8 : (var15.length == 0 ? 0 : (var15[var35 / 2] >>> (var35 & 1) * 4 & 15) << 8));
                  if (!var17.isEmpty() && var38 != 0 && !var17.containsKey(var38)) {
                     throw new IOException("Неповна мапа ID блоку " + var38);
                  }

                  if ((var14[var35] & 255) > 15) {
                     throw new IOException("Некоректні метадані блоку");
                  }

                  int var40 = var17.containsKey(var38) ? (Integer)var17.get(var38) : var38;
                  int var41 = var14[var35] & 15;
                  Block var42 = Block.func_149729_e(var40);
                  if (var40 != 0 && (var42 == null || var42 == Blocks.field_150350_a || Block.func_149682_b(var42) != var40)) {
                     throw new IOException("Невідомий ID блоку " + var40);
                  }

                  var32[var35] = var40 << 4 | var41;
                  if (var42 != null && var42.hasTileEntity(var41)) {
                     var33.set(var35);
                  }
               }

               NBTTagList var36 = var30.func_150295_c("TileEntities", 10);

               for (int var37 = 0; var37 < var36.func_74745_c(); var37++) {
                  NBTTagCompound var39 = var36.func_150305_b(var37);
                  int var25 = var39.func_74762_e("x");
                  int var26 = var39.func_74762_e("y");
                  int var27 = var39.func_74762_e("z");
                  if (var25 < 0 || var25 >= var7 || var26 < 0 || var26 >= var8 || var27 < 0 || var27 >= var9) {
                     throw new IOException("TileEntity поза схемою");
                  }

                  var33.set(var25 + var27 * var7 + var26 * var7 * var9);
               }

               return new LiveSchematic(var30, new LiveGrid(var7, var8, var9, var32, var33, var2), var3);
            } else {
               throw new IOException("Некоректні розміри масивів");
            }
         } else {
            throw new IOException("Забагато вокселів (включно з повітрям)");
         }
      } else {
         throw new IOException("Потрібен GZIP .schematic");
      }
   }

   public byte[] save() throws IOException {
      int[] var1 = this.grid.copy();
      byte[] var2 = new byte[var1.length];
      byte[] var3 = new byte[var1.length];
      byte[] var4 = new byte[(var1.length + 1) / 2];
      byte[] var5 = new byte[var1.length];
      NBTTagCompound var6 = new NBTTagCompound();
      boolean var7 = false;
      boolean var8 = false;

      for (int var9 = 0; var9 < var1.length; var9++) {
         int var10 = var1[var9] >>> 4;
         Block var11 = Block.func_149729_e(var10);
         if (var11 == null || Block.func_149682_b(var11) != var10) {
            throw new IOException("Блок недоступний");
         }

         String var12 = Block.field_149771_c.func_148750_c(var11);
         if (var12 == null) {
            throw new IOException("Блок без registry ID");
         }

         var6.func_74777_a(var12, (short)var10);
         var2[var9] = (byte)var10;
         var3[var9] = (byte)(var1[var9] & 15);
         var4[var9 / 2] = (byte)(var4[var9 / 2] | (byte)((var10 >>> 8 & 15) << (var9 & 1) * 4));
         var5[var9] = (byte)(var10 >>> 8);
         var7 |= var10 > 255;
         var8 |= var10 > 4095;
      }

      this.root.func_74773_a("Blocks", var2);
      this.root.func_74773_a("Data", var3);
      this.root.func_74782_a("SchematicaMapping", var6);
      this.root.func_82580_o("AddBlocks");
      this.root.func_82580_o("Add");
      this.root.func_82580_o("SchematicaBlockIdEncoding");
      if (var7) {
         this.root.func_74773_a("AddBlocks", var4);
      }

      if (var8) {
         this.root.func_74773_a("Add", var5);
         this.root.func_74778_a("SchematicaBlockIdEncoding", "unsigned16");
      }

      ByteArrayOutputStream var13 = new ByteArrayOutputStream();
      CompressedStreamTools.func_74799_a(this.root, var13);
      return var13.toByteArray();
   }
}
