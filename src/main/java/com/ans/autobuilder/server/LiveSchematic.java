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

   private LiveSchematic(NBTTagCompound root, LiveGrid grid, long value) {
      this.root = root;
      this.grid = grid;
      this.estimatedMemory = value * 4L + grid.volume() * 5L + 65536L;
   }

   public static LiveSchematic load(String text, byte[] bytes, int value) throws IOException {
      SchematicGuard.validate(text, bytes);
      if (!text.toLowerCase(Locale.ROOT).endsWith(".schematic")) {
         throw new IOException("Потрібен формат .schematic");
      } else if ((bytes[0] & 255) == 31 && (bytes[1] & 255) == 139) {
         long value2 = 0L;
         byte[] bytes2 = new byte[8192];
         GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(bytes));

         int value3;
         try {
            while ((value3 = gzipInputStream.read(bytes2)) != -1) {
               value2 += value3;
               if (value2 > 8388608L) {
                  throw new IOException("Live: розпакований файл перевищує 8 МБ");
               }
            }
         } catch (Throwable ex) {
            try {
               gzipInputStream.close();
            } catch (Throwable ex2) {
               ex.addSuppressed(ex2);
            }

            throw ex;
         }

         gzipInputStream.close();
         NBTTagCompound tag = CompressedStreamTools.readCompressed(new ByteArrayInputStream(bytes));
         value3 = tag.getShort("Width") & '\uffff';
         int height = tag.getShort("Height") & '\uffff';
         int length = tag.getShort("Length") & '\uffff';
         long value4 = (long)value3 * height * length;
         if (value3 >= 1 && height >= 1 && length >= 1 && value4 <= Math.min(value, 250000)) {
            int value5 = (int)value4;
            byte[] byteArray = tag.getByteArray("Blocks");
            byte[] bytes3 = tag.getByteArray("Data");
            byte[] bytes4 = tag.getByteArray("AddBlocks");
            byte[] bytes5 = tag.getByteArray("Add");
            if (byteArray.length == value5
               && bytes3.length == value5
               && (bytes4.length == 0 || bytes4.length == (value5 + 1) / 2)
               && (bytes5.length == 0 || bytes5.length == value5)) {
               HashMap map = new HashMap();
               NBTTagCompound compoundTag = tag.getCompoundTag("SchematicaMapping");

               for (Object value6 : compoundTag.func_150296_c()) {
                  String text2 = String.valueOf(value6);
                  int value7 = compoundTag.getShort(text2) & '\uffff';
                  Object value8 = Block.blockRegistry.getObject(text2);
                  if (value8 instanceof Block && (value8 != Blocks.air || value7 == 0)) {
                     int idFromBlock = Block.getIdFromBlock((Block)value8);
                     if (idFromBlock >= 0 && idFromBlock <= 65535 && map.put(value7, idFromBlock) == null) {
                        continue;
                     }

                     throw new IOException("Некоректне відображення ID");
                  }

                  throw new IOException("Немає блоку " + text2);
               }

               int[] ints = new int[value5];
               BitSet bitSet = new BitSet(value5);
               boolean flag = bytes5.length == value5;

               for (int i = 0; i < value5; i++) {
                  int value6 = byteArray[i] & 255
                     | (flag ? (bytes5[i] & 255) << 8 : (bytes4.length == 0 ? 0 : (bytes4[i / 2] >>> (i & 1) * 4 & 15) << 8));
                  if (!map.isEmpty() && value6 != 0 && !map.containsKey(value6)) {
                     throw new IOException("Неповна мапа ID блоку " + value6);
                  }

                  if ((bytes3[i] & 255) > 15) {
                     throw new IOException("Некоректні метадані блоку");
                  }

                  int value7 = map.containsKey(value6) ? (Integer)map.get(value6) : value6;
                  int value8 = bytes3[i] & 15;
                  Block block = Block.getBlockById(value7);
                  if (value7 != 0 && (block == null || block == Blocks.air || Block.getIdFromBlock(block) != value7)) {
                     throw new IOException("Невідомий ID блоку " + value7);
                  }

                  ints[i] = value7 << 4 | value8;
                  if (block != null && block.hasTileEntity(value8)) {
                     bitSet.set(i);
                  }
               }

               NBTTagList list = tag.getTagList("TileEntities", 10);

               for (int i = 0; i < list.tagCount(); i++) {
                  NBTTagCompound compoundTagAt = list.getCompoundTagAt(i);
                  int x = compoundTagAt.getInteger("x");
                  int y = compoundTagAt.getInteger("y");
                  int z = compoundTagAt.getInteger("z");
                  if (x < 0 || x >= value3 || y < 0 || y >= height || z < 0 || z >= length) {
                     throw new IOException("TileEntity поза схемою");
                  }

                  bitSet.set(x + z * value3 + y * value3 * length);
               }

               return new LiveSchematic(tag, new LiveGrid(value3, height, length, ints, bitSet, value), value2);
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
      int[] ints = this.grid.copy();
      byte[] bytes = new byte[ints.length];
      byte[] bytes2 = new byte[ints.length];
      byte[] bytes3 = new byte[(ints.length + 1) / 2];
      byte[] bytes4 = new byte[ints.length];
      NBTTagCompound tag = new NBTTagCompound();
      boolean flag = false;
      boolean flag2 = false;

      for (int i = 0; i < ints.length; i++) {
         int value = ints[i] >>> 4;
         Block block = Block.getBlockById(value);
         if (block == null || Block.getIdFromBlock(block) != value) {
            throw new IOException("Блок недоступний");
         }

         String nameForObject = Block.blockRegistry.getNameForObject(block);
         if (nameForObject == null) {
            throw new IOException("Блок без registry ID");
         }

         tag.setShort(nameForObject, (short)value);
         bytes[i] = (byte)value;
         bytes2[i] = (byte)(ints[i] & 15);
         bytes3[i / 2] = (byte)(bytes3[i / 2] | (byte)((value >>> 8 & 15) << (i & 1) * 4));
         bytes4[i] = (byte)(value >>> 8);
         flag |= value > 255;
         flag2 |= value > 4095;
      }

      this.root.setByteArray("Blocks", bytes);
      this.root.setByteArray("Data", bytes2);
      this.root.setTag("SchematicaMapping", tag);
      this.root.removeTag("AddBlocks");
      this.root.removeTag("Add");
      this.root.removeTag("SchematicaBlockIdEncoding");
      if (flag) {
         this.root.setByteArray("AddBlocks", bytes3);
      }

      if (flag2) {
         this.root.setByteArray("Add", bytes4);
         this.root.setString("SchematicaBlockIdEncoding", "unsigned16");
      }

      ByteArrayOutputStream out = new ByteArrayOutputStream();
      CompressedStreamTools.writeCompressed(this.root, out);
      return out.toByteArray();
   }
}
