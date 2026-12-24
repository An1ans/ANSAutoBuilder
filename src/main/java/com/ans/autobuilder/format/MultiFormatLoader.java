package com.ans.autobuilder.format;

import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import com.github.lunatrius.schematica.world.storage.Schematic;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.tileentity.TileEntity;

public class MultiFormatLoader {
   private static final int AXIOM_MAGIC = 182827830;

   public static MultiFormatLoader.LoadResult load(File var0) throws Exception {
      String var1 = var0.getName().toLowerCase();
      if (var1.endsWith(".schematic")) {
         ISchematic var4 = tryLoadSchematic16(var0);
         if (var4 != null) {
            return new MultiFormatLoader.LoadResult(var4, 0);
         } else {
            ISchematic var5 = SchematicFormat.readFromFile(var0);
            repairTruncatedHighIds(var0, var5);
            return new MultiFormatLoader.LoadResult(var5, 0);
         }
      } else if (var1.endsWith(".bp")) {
         return loadAxiomBp(var0);
      } else {
         MultiFormatLoader.NbtTag var2 = readNbtFile(var0);
         if (!(var2 instanceof MultiFormatLoader.NbtCompound)) {
            throw new IllegalArgumentException("Невірний NBT файл: " + var0.getName());
         } else {
            MultiFormatLoader.NbtCompound var3 = (MultiFormatLoader.NbtCompound)var2;
            if (var1.endsWith(".schem") || var1.endsWith(".schemplus")) {
               return loadSpongeSchem(var3);
            } else if (var1.endsWith(".nbt")) {
               return loadVanillaNbt(var3);
            } else if (var1.endsWith(".litematic")) {
               return loadLitematic(var3);
            } else {
               throw new IllegalArgumentException("Непідтримуваний формат: " + var0.getName());
            }
         }
      }
   }

   private static ISchematic tryLoadSchematic16(File var0) {
      try {
         MultiFormatLoader.NbtTag var1 = readNbtFile(var0);
         if (!(var1 instanceof MultiFormatLoader.NbtCompound)) {
            return null;
         } else {
            MultiFormatLoader.NbtCompound var2 = (MultiFormatLoader.NbtCompound)var1;
            if (!"unsigned16".equals(var2.getString("SchematicaBlockIdEncoding"))) {
               return null;
            } else {
               int var3 = var2.getInt("Width") & 65535;
               int var4 = var2.getInt("Height") & 65535;
               int var5 = var2.getInt("Length") & 65535;
               byte[] var6 = var2.getByteArray("Blocks");
               byte[] var7 = var2.getByteArray("Data");
               byte[] var8 = var2.getByteArray("Add");
               if (var3 > 0 && var4 > 0 && var5 > 0 && var6 != null && var7 != null) {
                  HashMap var9 = new HashMap();
                  MultiFormatLoader.NbtCompound var10 = var2.getCompound("SchematicaMapping");
                  if (var10 != null) {
                     for (Entry var12 : var10.tags.entrySet()) {
                        int var13 = ((MultiFormatLoader.NbtTag)var12.getValue()).asInt() & 65535;
                        Object var14 = Block.blockRegistry.getObject((String)var12.getKey());
                        if (var14 instanceof Block) {
                           var9.put(var13, (Block)var14);
                        }
                     }
                  }

                  checkVolume(var3, var4, var5);
                  Schematic var24 = new Schematic(new ItemStack(Blocks.grass), var3, var4, var5);
                  int var25 = var3 * var4 * var5;

                  for (int var26 = 0; var26 < var25 && var26 < var6.length; var26++) {
                     int var28 = var6[var26] & 255;
                     int var15 = var8 != null && var26 < var8.length ? var8[var26] & 255 : 0;
                     int var16 = var15 << 8 | var28;
                     if (var16 != 0) {
                        Block var17 = (Block)var9.get(var16);
                        if (var17 == null) {
                           var17 = Block.getBlockById(var16);
                        }

                        if (var17 != null && var17 != Blocks.air) {
                           int var18 = var26 / (var3 * var5);
                           int var19 = var26 % (var3 * var5);
                           int var20 = var19 / var3;
                           int var21 = var19 % var3;
                           int var22 = var26 < var7.length ? var7[var26] & 15 : 0;
                           var24.setBlock(var21, var18, var20, var17, var22);
                        }
                     }
                  }

                  MultiFormatLoader.NbtList var27 = var2.getList("TileEntities");
                  if (var27 != null) {
                     for (MultiFormatLoader.NbtTag var30 : var27.items) {
                        if (var30 instanceof MultiFormatLoader.NbtCompound) {
                           MultiFormatLoader.NbtCompound var31 = (MultiFormatLoader.NbtCompound)var30;
                           restoreTileEntity(var24, var31, var31.getInt("x"), var31.getInt("y"), var31.getInt("z"));
                        }
                     }
                  }

                  return var24;
               } else {
                  return null;
               }
            }
         }
      } catch (Throwable var23) {
         return null;
      }
   }

   private static void repairTruncatedHighIds(File var0, ISchematic var1) {
      if (var1 != null && var0 != null) {
         try {
            MultiFormatLoader.NbtTag var2 = readNbtFile(var0);
            if (!(var2 instanceof MultiFormatLoader.NbtCompound)) {
               return;
            }

            MultiFormatLoader.NbtCompound var3 = (MultiFormatLoader.NbtCompound)var2;
            if ("unsigned16".equals(var3.getString("SchematicaBlockIdEncoding"))) {
               return;
            }

            MultiFormatLoader.NbtCompound var4 = var3.getCompound("SchematicaMapping");
            if (var4 == null || var4.tags.isEmpty()) {
               return;
            }

            HashSet var5 = new HashSet();

            for (MultiFormatLoader.NbtTag var7 : var4.tags.values()) {
               var5.add(var7.asInt() & 65535);
            }

            HashMap var17 = new HashMap();

            for (Entry var8 : var4.tags.entrySet()) {
               int var9 = ((MultiFormatLoader.NbtTag)var8.getValue()).asInt() & 65535;
               if (var9 > 4095) {
                  int var10 = var9 & 4095;
                  if (!var5.contains(var10)) {
                     List<String> var11 = (List<String>)var17.get(var10);
                     if (var11 == null) {
                        var11 = new ArrayList(1);
                        var17.put(var10, var11);
                     }

                     var11.add((String)var8.getKey());
                  }
               }
            }

            if (var17.isEmpty()) {
               return;
            }

            HashMap var19 = new HashMap();

            for (Entry var22 : (java.util.Set<Entry>)var17.entrySet()) {
               if (((List)var22.getValue()).size() == 1) {
                  Block var24 = Block.getBlockById((Integer)var22.getKey());
                  Object var26 = Block.blockRegistry.getObject((String)((List)var22.getValue()).get(0));
                  Block var12 = var26 instanceof Block ? (Block)var26 : null;
                  if (var12 != null && var12 != Blocks.air && var24 != null && var24 != Blocks.air && var24 != var12) {
                     var19.put(var24, var12);
                  }
               }
            }

            if (var19.isEmpty()) {
               return;
            }

            int var21 = var1.getWidth();
            int var23 = var1.getHeight();
            int var25 = var1.getLength();

            for (int var27 = 0; var27 < var23; var27++) {
               for (int var28 = 0; var28 < var21; var28++) {
                  for (int var13 = 0; var13 < var25; var13++) {
                     Block var14 = var1.getBlock(var28, var27, var13);
                     Block var15 = (Block)var19.get(var14);
                     if (var15 != null) {
                        var1.setBlock(var28, var27, var13, var15, var1.getBlockMetadata(var28, var27, var13));
                     }
                  }
               }
            }
         } catch (Throwable var16) {
         }
      }
   }

   private static MultiFormatLoader.LoadResult loadAxiomBp(File var0) throws Exception {
      FileInputStream var1 = new FileInputStream(var0);
      DataInputStream var2 = new DataInputStream(new BufferedInputStream(var1));

      try {
         int var3 = var2.readInt();
         if (var3 == 182827830) {
            int var20 = var2.readInt();
            if (var20 > 0) {
               skipFully(var2, var20);
            }

            int var5 = var2.readInt();
            if (var5 > 0) {
               skipFully(var2, var5);
            }

            int var6 = var2.readInt();
            if (var6 <= 0) {
               throw new IllegalArgumentException("Порожній .bp файл (немає BlockData).");
            }

            byte[] var7 = new byte[var6];
            var2.readFully(var7);
            GZIPInputStream var8 = new GZIPInputStream(new ByteArrayInputStream(var7));

            try {
               MultiFormatLoader.NbtTag var9 = readNbtStream(new DataInputStream(new BufferedInputStream(var8)));
               if (!(var9 instanceof MultiFormatLoader.NbtCompound)) {
                  throw new IllegalArgumentException("Невірні NBT-дані всередині .bp файлу.");
               }

               return parseAxiomBlockData((MultiFormatLoader.NbtCompound)var9);
            } finally {
               var8.close();
            }
         }
      } finally {
         var2.close();
      }

      MultiFormatLoader.NbtTag var19 = readNbtFile(var0);
      if (var19 instanceof MultiFormatLoader.NbtCompound) {
         MultiFormatLoader.NbtCompound var4 = (MultiFormatLoader.NbtCompound)var19;
         if (var4.has("BlockRegion")) {
            return parseAxiomBlockData(var4);
         }

         if (var4.has("Palette") || var4.has("Schematic") || var4.has("Blocks")) {
            return loadSpongeSchem(var4);
         }

         if (var4.has("Regions")) {
            return loadLitematic(var4);
         }

         if (var4.has("size") && var4.has("blocks")) {
            return loadVanillaNbt(var4);
         }
      }

      throw new IllegalArgumentException("Невідомий формат .bp файлу: " + var0.getName());
   }

   private static void skipFully(DataInputStream var0, int var1) throws IOException {
      int var2 = var1;

      while (var2 > 0) {
         int var3 = var0.skipBytes(var2);
         if (var3 <= 0) {
            if (var0.read() == -1) {
               throw new EOFException();
            }

            var2--;
         } else {
            var2 -= var3;
         }
      }
   }

   private static MultiFormatLoader.LoadResult parseAxiomBlockData(MultiFormatLoader.NbtCompound var0) {
      MultiFormatLoader.NbtList var1 = var0.getList("BlockRegion");
      if (var1 != null && !var1.items.isEmpty()) {
         int var2 = Integer.MAX_VALUE;
         int var3 = Integer.MAX_VALUE;
         int var4 = Integer.MAX_VALUE;
         int var5 = Integer.MIN_VALUE;
         int var6 = Integer.MIN_VALUE;
         int var7 = Integer.MIN_VALUE;
         ArrayList var8 = new ArrayList();
         ArrayList var9 = new ArrayList();
         int var10 = 0;

         for (MultiFormatLoader.NbtTag var12 : var1.items) {
            if (var12 instanceof MultiFormatLoader.NbtCompound) {
               MultiFormatLoader.NbtCompound var13 = (MultiFormatLoader.NbtCompound)var12;
               int var14 = var13.getInt("X") * 16;
               int var15 = var13.getInt("Y") * 16;
               int var16 = var13.getInt("Z") * 16;
               MultiFormatLoader.NbtCompound var17 = var13.getCompound("BlockStates");
               if (var17 != null) {
                  MultiFormatLoader.NbtList var18 = var17.getList("palette");
                  if (var18 != null && !var18.items.isEmpty()) {
                     ArrayList var19 = new ArrayList(var18.items.size());

                     for (MultiFormatLoader.NbtTag var21 : var18.items) {
                        if (var21 instanceof MultiFormatLoader.NbtCompound) {
                           var19.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)var21)));
                        } else {
                           var19.add(new BlockMapper1710.MappedBlock(Blocks.air, 0, false));
                        }
                     }

                     long[] var46 = var17.getLongArray("data");
                     int var47 = var19.size();
                     int var22 = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, var47 - 1)));
                     int var23 = 64 / var22;
                     long var24 = (1L << var22) - 1L;

                     for (int var26 = 0; var26 < 4096; var26++) {
                        int var27 = 0;
                        if (var47 > 1 && var46 != null && var46.length > 0) {
                           int var28 = var26 / var23;
                           int var29 = var26 % var23 * var22;
                           if (var28 < var46.length) {
                              var27 = (int)(var46[var28] >>> var29 & var24);
                           }
                        }

                        if (var27 >= 0 && var27 < var47) {
                           BlockMapper1710.MappedBlock var48 = (BlockMapper1710.MappedBlock)var19.get(var27);
                           if (var48 != null && var48.block != Blocks.air) {
                              int var49 = var26 & 15;
                              int var30 = var26 >> 4 & 15;
                              int var31 = var26 >> 8 & 15;
                              int var32 = var14 + var49;
                              int var33 = var15 + var31;
                              int var34 = var16 + var30;
                              if (var32 < var2) {
                                 var2 = var32;
                              }

                              if (var33 < var3) {
                                 var3 = var33;
                              }

                              if (var34 < var4) {
                                 var4 = var34;
                              }

                              if (var32 > var5) {
                                 var5 = var32;
                              }

                              if (var33 > var6) {
                                 var6 = var33;
                              }

                              if (var34 > var7) {
                                 var7 = var34;
                              }

                              var8.add(new int[]{var32, var33, var34});
                              var9.add(var48);
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var8.isEmpty()) {
            throw new IllegalArgumentException("У .bp файлі не знайдено блоків.");
         } else {
            int var35 = var5 - var2 + 1;
            int var36 = var6 - var3 + 1;
            int var37 = var7 - var4 + 1;
            checkVolume(var35, var36, var37);
            Schematic var38 = new Schematic(new ItemStack(Blocks.grass), var35, var36, var37);

            for (int var39 = 0; var39 < var8.size(); var39++) {
               int[] var41 = (int[])var8.get(var39);
               BlockMapper1710.MappedBlock var43 = (BlockMapper1710.MappedBlock)var9.get(var39);
               var38.setBlock(var41[0] - var2, var41[1] - var3, var41[2] - var4, var43.block, var43.meta);
               if (var43.approximated) {
                  var10++;
               }
            }

            MultiFormatLoader.NbtList var40 = var0.getList("TileEntities");
            if (var40 != null) {
               for (MultiFormatLoader.NbtTag var44 : var40.items) {
                  if (var44 instanceof MultiFormatLoader.NbtCompound) {
                     MultiFormatLoader.NbtCompound var45 = (MultiFormatLoader.NbtCompound)var44;
                     restoreTileEntity(var38, var45, var45.getInt("x"), var45.getInt("y"), var45.getInt("z"));
                  }
               }
            }

            return new MultiFormatLoader.LoadResult(var38, var10);
         }
      } else {
         throw new IllegalArgumentException("У .bp файлі відсутні секції BlockRegion.");
      }
   }

   private static MultiFormatLoader.LoadResult loadSpongeSchem(MultiFormatLoader.NbtCompound var0) {
      if (var0.has("Schematic")) {
         MultiFormatLoader.NbtCompound var1 = var0.getCompound("Schematic");
         if (var1 != null) {
            var0 = var1;
         }
      }

      int var20 = var0.getInt("Width") & 65535;
      int var2 = var0.getInt("Height") & 65535;
      int var3 = var0.getInt("Length") & 65535;
      if (var20 > 0 && var2 > 0 && var3 > 0) {
         MultiFormatLoader.NbtCompound var4 = var0.getCompound("Palette");
         byte[] var5 = var0.getByteArray("BlockData");
         if (var0.has("Blocks")) {
            MultiFormatLoader.NbtCompound var6 = var0.getCompound("Blocks");
            if (var6 != null) {
               if (var6.has("Palette")) {
                  var4 = var6.getCompound("Palette");
               }

               if (var6.has("Data")) {
                  var5 = var6.getByteArray("Data");
               }
            }
         }

         if (var4 != null && var5 != null) {
            HashMap var21 = new HashMap();

            for (Entry var8 : var4.tags.entrySet()) {
               var21.put(((MultiFormatLoader.NbtTag)var8.getValue()).asInt(), BlockMapper1710.map((String)var8.getKey()));
            }

            checkVolume(var20, var2, var3);
            Schematic var22 = new Schematic(new ItemStack(Blocks.grass), var20, var2, var3);
            int var23 = 0;
            int var9 = 0;
            int var10 = 0;

            for (int var11 = var20 * var2 * var3; var10 < var5.length && var9 < var11; var9++) {
               int var12 = 0;
               byte var13 = 0;

               while (true) {
                  if (var10 < var5.length) {
                     int var14 = var5[var10++] & 255;
                     var12 |= (var14 & 127) << var13;
                     if ((var14 & 128) != 0) {
                        var13 += 7;
                        continue;
                     }
                  }

                  int var26 = var9 / (var20 * var3);
                  int var15 = var9 % (var20 * var3);
                  int var16 = var15 / var20;
                  int var17 = var15 % var20;
                  BlockMapper1710.MappedBlock var18 = (BlockMapper1710.MappedBlock)var21.get(var12);
                  if (var18 != null && var18.block != Blocks.air) {
                     var22.setBlock(var17, var26, var16, var18.block, var18.meta);
                     if (var18.approximated) {
                        var23++;
                     }
                  }
                  break;
               }
            }

            MultiFormatLoader.NbtList var24 = var0.getList("BlockEntities");
            if (var24 == null) {
               var24 = var0.getList("TileEntities");
            }

            if (var24 != null) {
               for (MultiFormatLoader.NbtTag var27 : var24.items) {
                  if (var27 instanceof MultiFormatLoader.NbtCompound) {
                     MultiFormatLoader.NbtCompound var28 = (MultiFormatLoader.NbtCompound)var27;
                     int[] var29 = var28.getIntArray("Pos");
                     int var30 = var29 != null && var29.length >= 3 ? var29[0] : var28.getInt("x");
                     int var31 = var29 != null && var29.length >= 3 ? var29[1] : var28.getInt("y");
                     int var19 = var29 != null && var29.length >= 3 ? var29[2] : var28.getInt("z");
                     restoreTileEntity(var22, var28, var30, var31, var19);
                  }
               }
            }

            return new MultiFormatLoader.LoadResult(var22, var23);
         } else {
            throw new IllegalArgumentException("Відсутня палітра або дані блоків у .schem.");
         }
      } else {
         throw new IllegalArgumentException("Невірні розміри .schem файлу.");
      }
   }

   private static MultiFormatLoader.LoadResult loadVanillaNbt(MultiFormatLoader.NbtCompound var0) {
      MultiFormatLoader.NbtList var1 = var0.getList("size");
      if (var1 != null && var1.items.size() >= 3) {
         int var2 = var1.items.get(0).asInt();
         int var3 = var1.items.get(1).asInt();
         int var4 = var1.items.get(2).asInt();
         MultiFormatLoader.NbtList var5 = var0.getList("palette");
         if (var5 == null) {
            MultiFormatLoader.NbtList var6 = var0.getList("palettes");
            if (var6 != null && !var6.items.isEmpty() && var6.items.get(0) instanceof MultiFormatLoader.NbtList) {
               var5 = (MultiFormatLoader.NbtList)var6.items.get(0);
            }
         }

         ArrayList var20 = new ArrayList();
         if (var5 != null) {
            for (MultiFormatLoader.NbtTag var8 : var5.items) {
               if (var8 instanceof MultiFormatLoader.NbtCompound) {
                  var20.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)var8)));
               }
            }
         }

         checkVolume(var2, var3, var4);
         Schematic var21 = new Schematic(new ItemStack(Blocks.grass), var2, var3, var4);
         int var22 = 0;
         MultiFormatLoader.NbtList var9 = var0.getList("blocks");
         if (var9 != null) {
            for (MultiFormatLoader.NbtTag var11 : var9.items) {
               if (var11 instanceof MultiFormatLoader.NbtCompound) {
                  MultiFormatLoader.NbtCompound var12 = (MultiFormatLoader.NbtCompound)var11;
                  int var13 = var12.getInt("state");
                  MultiFormatLoader.NbtList var14 = var12.getList("pos");
                  if (var14 != null && var14.items.size() >= 3) {
                     int var15 = var14.items.get(0).asInt();
                     int var16 = var14.items.get(1).asInt();
                     int var17 = var14.items.get(2).asInt();
                     if (var13 >= 0 && var13 < var20.size()) {
                        BlockMapper1710.MappedBlock var18 = (BlockMapper1710.MappedBlock)var20.get(var13);
                        if (var18 != null && var18.block != Blocks.air) {
                           var21.setBlock(var15, var16, var17, var18.block, var18.meta);
                           if (var18.approximated) {
                              var22++;
                           }

                           MultiFormatLoader.NbtCompound var19 = var12.getCompound("nbt");
                           if (var19 != null) {
                              restoreTileEntity(var21, var19, var15, var16, var17);
                           }
                        }
                     }
                  }
               }
            }
         }

         return new MultiFormatLoader.LoadResult(var21, var22);
      } else {
         throw new IllegalArgumentException("Невірний .nbt файл структури (немає тегу size).");
      }
   }

   private static MultiFormatLoader.LoadResult loadLitematic(MultiFormatLoader.NbtCompound var0) {
      MultiFormatLoader.NbtCompound var1 = var0.getCompound("Regions");
      if (var1 != null && !var1.tags.isEmpty()) {
         MultiFormatLoader.NbtCompound var2 = null;

         for (MultiFormatLoader.NbtTag var4 : var1.tags.values()) {
            if (var4 instanceof MultiFormatLoader.NbtCompound) {
               var2 = (MultiFormatLoader.NbtCompound)var4;
               break;
            }
         }

         if (var2 == null) {
            throw new IllegalArgumentException("Порожній регіон у .litematic.");
         } else {
            MultiFormatLoader.NbtCompound var28 = var2.getCompound("Size");
            int var29 = Math.abs(var28.getInt("x"));
            int var5 = Math.abs(var28.getInt("y"));
            int var6 = Math.abs(var28.getInt("z"));
            if (var29 > 0 && var5 > 0 && var6 > 0) {
               MultiFormatLoader.NbtList var7 = var2.getList("BlockStatePalette");
               ArrayList var8 = new ArrayList();
               if (var7 != null) {
                  for (MultiFormatLoader.NbtTag var10 : var7.items) {
                     if (var10 instanceof MultiFormatLoader.NbtCompound) {
                        var8.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)var10)));
                     }
                  }
               }

               long[] var30 = var2.getLongArray("BlockStates");
               int var31 = Math.max(1, var8.size());
               int var11 = Math.max(2, 32 - Integer.numberOfLeadingZeros(var31 - 1));
               long var12 = (1L << var11) - 1L;
               checkVolume(var29, var5, var6);
               Schematic var14 = new Schematic(new ItemStack(Blocks.grass), var29, var5, var6);
               int var15 = 0;
               if (var30 != null) {
                  int var16 = var29 * var5 * var6;

                  for (int var17 = 0; var17 < var16; var17++) {
                     long var18 = (long)var17 * var11;
                     int var20 = (int)(var18 >>> 6);
                     int var21 = (int)(var18 & 63L);
                     if (var20 >= var30.length) {
                        break;
                     }

                     int var22;
                     if (var21 + var11 <= 64) {
                        var22 = (int)(var30[var20] >>> var21 & var12);
                     } else {
                        int var23 = 64 - var21;
                        long var24 = var30[var20] >>> var21;
                        long var26 = var20 + 1 < var30.length ? var30[var20 + 1] << var23 : 0L;
                        var22 = (int)((var24 | var26) & var12);
                     }

                     if (var22 >= 0 && var22 < var8.size()) {
                        BlockMapper1710.MappedBlock var35 = (BlockMapper1710.MappedBlock)var8.get(var22);
                        if (var35 != null && var35.block != Blocks.air) {
                           int var36 = var17 / (var29 * var6);
                           int var25 = var17 % (var29 * var6);
                           int var37 = var25 / var29;
                           int var27 = var25 % var29;
                           var14.setBlock(var27, var36, var37, var35.block, var35.meta);
                           if (var35.approximated) {
                              var15++;
                           }
                        }
                     }
                  }
               }

               MultiFormatLoader.NbtList var32 = var2.getList("TileEntities");
               if (var32 != null) {
                  for (MultiFormatLoader.NbtTag var34 : var32.items) {
                     if (var34 instanceof MultiFormatLoader.NbtCompound) {
                        MultiFormatLoader.NbtCompound var19 = (MultiFormatLoader.NbtCompound)var34;
                        restoreTileEntity(var14, var19, var19.getInt("x"), var19.getInt("y"), var19.getInt("z"));
                     }
                  }
               }

               return new MultiFormatLoader.LoadResult(var14, var15);
            } else {
               throw new IllegalArgumentException("Невірні розміри регіону .litematic.");
            }
         }
      } else {
         throw new IllegalArgumentException("У файлі .litematic немає регіонів.");
      }
   }

   private static void restoreTileEntity(Schematic var0, MultiFormatLoader.NbtCompound var1, int var2, int var3, int var4) {
      try {
         NBTTagCompound var5 = toMcCompound(var1);
         if (!var5.hasKey("id") && var1.has("Id")) {
            var5.setString("id", var1.getString("Id"));
         }

         var5.setInteger("x", var2);
         var5.setInteger("y", var3);
         var5.setInteger("z", var4);
         if (var5.hasKey("id")) {
            TileEntity var6 = TileEntity.createAndLoadEntity(var5);
            if (var6 != null) {
               var0.setTileEntity(var2, var3, var4, var6);
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static NBTTagCompound toMcCompound(MultiFormatLoader.NbtCompound var0) {
      NBTTagCompound var1 = new NBTTagCompound();

      for (Entry var3 : var0.tags.entrySet()) {
         NBTBase var4 = toMcBase((MultiFormatLoader.NbtTag)var3.getValue());
         if (var4 != null) {
            var1.setTag((String)var3.getKey(), var4);
         }
      }

      return var1;
   }

   private static NBTBase toMcBase(MultiFormatLoader.NbtTag var0) {
      if (var0 instanceof MultiFormatLoader.NbtNumber) {
         Number var1 = ((MultiFormatLoader.NbtNumber)var0).val;
         if (var1 instanceof Byte) {
            return new NBTTagByte(var1.byteValue());
         }

         if (var1 instanceof Short) {
            return new NBTTagShort(var1.shortValue());
         }

         if (var1 instanceof Integer) {
            return new NBTTagInt(var1.intValue());
         }

         if (var1 instanceof Long) {
            return new NBTTagLong(var1.longValue());
         }

         if (var1 instanceof Float) {
            return new NBTTagFloat(var1.floatValue());
         }

         if (var1 instanceof Double) {
            return new NBTTagDouble(var1.doubleValue());
         }
      } else {
         if (var0 instanceof MultiFormatLoader.NbtString) {
            return new NBTTagString(((MultiFormatLoader.NbtString)var0).val);
         }

         if (var0 instanceof MultiFormatLoader.NbtByteArray) {
            return new NBTTagByteArray(((MultiFormatLoader.NbtByteArray)var0).val);
         }

         if (var0 instanceof MultiFormatLoader.NbtIntArray) {
            return new NBTTagIntArray(((MultiFormatLoader.NbtIntArray)var0).val);
         }

         if (var0 instanceof MultiFormatLoader.NbtCompound) {
            return toMcCompound((MultiFormatLoader.NbtCompound)var0);
         }

         if (var0 instanceof MultiFormatLoader.NbtList) {
            NBTTagList var5 = new NBTTagList();

            for (MultiFormatLoader.NbtTag var3 : ((MultiFormatLoader.NbtList)var0).items) {
               NBTBase var4 = toMcBase(var3);
               if (var4 != null) {
                  var5.appendTag(var4);
               }
            }

            return var5;
         }
      }

      return null;
   }

   private static String formatPaletteEntry(MultiFormatLoader.NbtCompound var0) {
      String var1 = var0.getString("Name");
      MultiFormatLoader.NbtCompound var2 = var0.getCompound("Properties");
      if (var2 != null && !var2.tags.isEmpty()) {
         StringBuilder var3 = new StringBuilder(var1).append('[');
         boolean var4 = true;

         for (Entry var6 : var2.tags.entrySet()) {
            if (!var4) {
               var3.append(',');
            }

            var3.append((String)var6.getKey()).append('=').append(((MultiFormatLoader.NbtTag)var6.getValue()).asString());
            var4 = false;
         }

         var3.append(']');
         return var3.toString();
      } else {
         return var1;
      }
   }

   private static MultiFormatLoader.NbtTag readNbtFile(File var0) throws IOException {
      FileInputStream var1 = new FileInputStream(var0);
      BufferedInputStream var2 = new BufferedInputStream(var1);
      var2.mark(4);
      int var3 = var2.read();
      int var4 = var2.read();
      var2.reset();
      if (var3 == 31 && var4 == 139) {
         var2 = new BufferedInputStream(new GZIPInputStream(var2));
      }

      DataInputStream var5 = new DataInputStream(var2);

      MultiFormatLoader.NbtTag var6;
      try {
         var6 = readNbtStream(var5);
      } finally {
         var5.close();
      }

      return var6;
   }

   private static MultiFormatLoader.NbtTag readNbtStream(DataInputStream var0) throws IOException {
      byte var1 = var0.readByte();
      if (var1 == 0) {
         return new MultiFormatLoader.NbtEnd();
      } else {
         readNbtString(var0);
         return readPayload(var1, var0);
      }
   }

   private static String readNbtString(DataInputStream var0) throws IOException {
      int var1 = var0.readUnsignedShort();
      byte[] var2 = new byte[var1];
      var0.readFully(var2);
      return new String(var2, Charset.forName("UTF-8"));
   }

   private static final int MAX_ARRAY = 16 * 1024 * 1024;

   private static void checkVolume(int w, int h, int l) {
      if (w < 1 || h < 1 || l < 1 || w > 4096 || h > 4096 || l > 4096 || (long)w * h * l > MAX_ARRAY) {
         throw new IllegalArgumentException("Завелика схема: " + w + "x" + h + "x" + l);
      }
   }

   private static int length(int n) throws IOException {
      if (n < 0 || n > MAX_ARRAY) {
         throw new IOException("Некоректна довжина NBT: " + n);
      }

      return n;
   }

   private static MultiFormatLoader.NbtTag readPayload(byte var0, DataInputStream var1) throws IOException {
      switch (var0) {
         case 0:
            return new MultiFormatLoader.NbtEnd();
         case 1:
            return new MultiFormatLoader.NbtNumber(var1.readByte());
         case 2:
            return new MultiFormatLoader.NbtNumber(var1.readShort());
         case 3:
            return new MultiFormatLoader.NbtNumber(var1.readInt());
         case 4:
            return new MultiFormatLoader.NbtNumber(var1.readLong());
         case 5:
            return new MultiFormatLoader.NbtNumber(var1.readFloat());
         case 6:
            return new MultiFormatLoader.NbtNumber(var1.readDouble());
         case 7:
            int var9 = length(var1.readInt());
            byte[] var13 = new byte[var9];
            var1.readFully(var13);
            return new MultiFormatLoader.NbtByteArray(var13);
         case 8:
            return new MultiFormatLoader.NbtString(readNbtString(var1));
         case 9:
            byte var8 = var1.readByte();
            int var12 = length(var1.readInt());
            MultiFormatLoader.NbtList var16 = new MultiFormatLoader.NbtList();

            for (int var5 = 0; var5 < var12; var5++) {
               var16.items.add(readPayload(var8, var1));
            }

            return var16;
         case 10:
            MultiFormatLoader.NbtCompound var7 = new MultiFormatLoader.NbtCompound();

            while (true) {
               byte var11 = var1.readByte();
               if (var11 == 0) {
                  return var7;
               }

               String var15 = readNbtString(var1);
               var7.tags.put(var15, readPayload(var11, var1));
            }
         case 11:
            int var6 = length(var1.readInt());
            int[] var10 = new int[var6];

            for (int var14 = 0; var14 < var6; var14++) {
               var10[var14] = var1.readInt();
            }

            return new MultiFormatLoader.NbtIntArray(var10);
         case 12:
            int var2 = length(var1.readInt());
            long[] var3 = new long[var2];

            for (int var4 = 0; var4 < var2; var4++) {
               var3[var4] = var1.readLong();
            }

            return new MultiFormatLoader.NbtLongArray(var3);
         default:
            throw new IOException("Невідомий NBT тег: " + var0);
      }
   }

   public static class LoadResult {
      public final ISchematic schematic;
      public final int approximatedCount;

      public LoadResult(ISchematic var1, int var2) {
         this.schematic = var1;
         this.approximatedCount = var2;
      }
   }

   private static class NbtByteArray extends MultiFormatLoader.NbtTag {
      final byte[] val;

      NbtByteArray(byte[] var1) {
         this.val = var1;
      }
   }

   private static class NbtCompound extends MultiFormatLoader.NbtTag {
      final Map<String, MultiFormatLoader.NbtTag> tags = new HashMap<>();

      private NbtCompound() {
      }

      boolean has(String var1) {
         return this.tags.containsKey(var1);
      }

      int getInt(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 != null ? var2.asInt() : 0;
      }

      String getString(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 != null ? var2.asString() : "";
      }

      MultiFormatLoader.NbtCompound getCompound(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 instanceof MultiFormatLoader.NbtCompound ? (MultiFormatLoader.NbtCompound)var2 : null;
      }

      MultiFormatLoader.NbtList getList(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 instanceof MultiFormatLoader.NbtList ? (MultiFormatLoader.NbtList)var2 : null;
      }

      int[] getIntArray(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 instanceof MultiFormatLoader.NbtIntArray ? ((MultiFormatLoader.NbtIntArray)var2).val : null;
      }

      byte[] getByteArray(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 instanceof MultiFormatLoader.NbtByteArray ? ((MultiFormatLoader.NbtByteArray)var2).val : null;
      }

      long[] getLongArray(String var1) {
         MultiFormatLoader.NbtTag var2 = this.tags.get(var1);
         return var2 instanceof MultiFormatLoader.NbtLongArray ? ((MultiFormatLoader.NbtLongArray)var2).val : null;
      }
   }

   private static class NbtEnd extends MultiFormatLoader.NbtTag {
      private NbtEnd() {
      }
   }

   private static class NbtIntArray extends MultiFormatLoader.NbtTag {
      final int[] val;

      NbtIntArray(int[] var1) {
         this.val = var1;
      }
   }

   private static class NbtList extends MultiFormatLoader.NbtTag {
      final List<MultiFormatLoader.NbtTag> items = new ArrayList<>();

      private NbtList() {
      }
   }

   private static class NbtLongArray extends MultiFormatLoader.NbtTag {
      final long[] val;

      NbtLongArray(long[] var1) {
         this.val = var1;
      }
   }

   private static class NbtNumber extends MultiFormatLoader.NbtTag {
      final Number val;

      NbtNumber(Number var1) {
         this.val = var1;
      }

      @Override
      int asInt() {
         return this.val.intValue();
      }

      @Override
      String asString() {
         return String.valueOf(this.val);
      }
   }

   private static class NbtString extends MultiFormatLoader.NbtTag {
      final String val;

      NbtString(String var1) {
         this.val = var1;
      }

      @Override
      String asString() {
         return this.val;
      }
   }

   private abstract static class NbtTag {
      private NbtTag() {
      }

      int asInt() {
         return 0;
      }

      String asString() {
         return "";
      }
   }
}
