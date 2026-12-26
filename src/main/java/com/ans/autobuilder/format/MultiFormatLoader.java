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

   public static MultiFormatLoader.LoadResult load(File file) throws Exception {
      String lowerCase = file.getName().toLowerCase(java.util.Locale.ROOT);
      if (lowerCase.endsWith(".schematic")) {
         ISchematic tryLoadSchematic162 = tryLoadSchematic16(file);
         if (tryLoadSchematic162 != null) {
            return new MultiFormatLoader.LoadResult(tryLoadSchematic162, 0);
         } else {
            ISchematic fromFile = SchematicFormat.readFromFile(file);
            repairTruncatedHighIds(file, fromFile);
            return new MultiFormatLoader.LoadResult(fromFile, 0);
         }
      } else if (lowerCase.endsWith(".bp")) {
         return loadAxiomBp(file);
      } else {
         MultiFormatLoader.NbtTag nbtFile = readNbtFile(file);
         if (!(nbtFile instanceof MultiFormatLoader.NbtCompound)) {
            throw new IllegalArgumentException("Невірний NBT файл: " + file.getName());
         } else {
            MultiFormatLoader.NbtCompound nbtCompound = (MultiFormatLoader.NbtCompound)nbtFile;
            if (lowerCase.endsWith(".schem") || lowerCase.endsWith(".schemplus")) {
               return loadSpongeSchem(nbtCompound);
            } else if (lowerCase.endsWith(".nbt")) {
               return loadVanillaNbt(nbtCompound);
            } else if (lowerCase.endsWith(".litematic")) {
               return loadLitematic(nbtCompound);
            } else {
               throw new IllegalArgumentException("Непідтримуваний формат: " + file.getName());
            }
         }
      }
   }

   private static ISchematic tryLoadSchematic16(File file2) {
      try {
         MultiFormatLoader.NbtTag nbtFile2 = readNbtFile(file2);
         if (!(nbtFile2 instanceof MultiFormatLoader.NbtCompound)) {
            return null;
         } else {
            MultiFormatLoader.NbtCompound nbtCompound2 = (MultiFormatLoader.NbtCompound)nbtFile2;
            if (!"unsigned16".equals(nbtCompound2.getString("SchematicaBlockIdEncoding"))) {
               return null;
            } else {
               int number = nbtCompound2.getInt("Width") & 65535;
               int number2 = nbtCompound2.getInt("Height") & 65535;
               int number3 = nbtCompound2.getInt("Length") & 65535;
               byte[] byteArray = nbtCompound2.getByteArray("Blocks");
               byte[] byteArray2 = nbtCompound2.getByteArray("Data");
               byte[] byteArray3 = nbtCompound2.getByteArray("Add");
               if (number > 0 && number2 > 0 && number3 > 0 && byteArray != null && byteArray2 != null) {
                  HashMap hashMap = new HashMap();
                  MultiFormatLoader.NbtCompound compound = nbtCompound2.getCompound("SchematicaMapping");
                  if (compound != null) {
                     for (Entry entry : compound.tags.entrySet()) {
                        int number4 = ((MultiFormatLoader.NbtTag)entry.getValue()).asInt() & 65535;
                        Object object = Block.blockRegistry.getObject((String)entry.getKey());
                        if (object instanceof Block) {
                           hashMap.put(number4, (Block)object);
                        }
                     }
                  }

                  checkVolume(number, number2, number3);
                  Schematic schematic2 = new Schematic(new ItemStack(Blocks.grass), number, number2, number3);
                  int number5 = number * number2 * number3;

                  for (int number6 = 0; number6 < number5 && number6 < byteArray.length; number6++) {
                     int number7 = byteArray[number6] & 255;
                     int number8 = byteArray3 != null && number6 < byteArray3.length ? byteArray3[number6] & 255 : 0;
                     int number9 = number8 << 8 | number7;
                     if (number9 != 0) {
                        Block get2 = (Block)hashMap.get(number9);
                        if (get2 == null) {
                           get2 = Block.getBlockById(number9);
                        }

                        if (get2 != null && get2 != Blocks.air) {
                           int number10 = number6 / (number * number3);
                           int number11 = number6 % (number * number3);
                           int number12 = number11 / number;
                           int number13 = number11 % number;
                           int number14 = number6 < byteArray2.length ? byteArray2[number6] & 15 : 0;
                           schematic2.setBlock(number13, number10, number12, get2, number14);
                        }
                     }
                  }

                  MultiFormatLoader.NbtList list = nbtCompound2.getList("TileEntities");
                  if (list != null) {
                     for (MultiFormatLoader.NbtTag nbtTag : list.items) {
                        if (nbtTag instanceof MultiFormatLoader.NbtCompound) {
                           MultiFormatLoader.NbtCompound nbtCompound3 = (MultiFormatLoader.NbtCompound)nbtTag;
                           restoreTileEntity(schematic2, nbtCompound3, nbtCompound3.getInt("x"), nbtCompound3.getInt("y"), nbtCompound3.getInt("z"));
                        }
                     }
                  }

                  return schematic2;
               } else {
                  return null;
               }
            }
         }
      } catch (NbtLimitException ex) {
         // Falling back to Schematica's own reader would bypass the budget.
         throw new IllegalArgumentException(ex.getMessage(), ex);
      } catch (Throwable throwable) {
         return null;
      }
   }

   private static void repairTruncatedHighIds(File file3, ISchematic iSchematic) {
      if (iSchematic != null && file3 != null) {
         try {
            MultiFormatLoader.NbtTag nbtFile3 = readNbtFile(file3);
            if (!(nbtFile3 instanceof MultiFormatLoader.NbtCompound)) {
               return;
            }

            MultiFormatLoader.NbtCompound nbtCompound4 = (MultiFormatLoader.NbtCompound)nbtFile3;
            if ("unsigned16".equals(nbtCompound4.getString("SchematicaBlockIdEncoding"))) {
               return;
            }

            MultiFormatLoader.NbtCompound compound2 = nbtCompound4.getCompound("SchematicaMapping");
            if (compound2 == null || compound2.tags.isEmpty()) {
               return;
            }

            HashSet hashSet = new HashSet();

            for (MultiFormatLoader.NbtTag nbtTag2 : compound2.tags.values()) {
               hashSet.add(nbtTag2.asInt() & 65535);
            }

            HashMap hashMap2 = new HashMap();

            for (Entry entry2 : compound2.tags.entrySet()) {
               int number15 = ((MultiFormatLoader.NbtTag)entry2.getValue()).asInt() & 65535;
               if (number15 > 4095) {
                  int number16 = number15 & 4095;
                  if (!hashSet.contains(number16)) {
                     List<String> get3 = (List<String>)hashMap2.get(number16);
                     if (get3 == null) {
                        get3 = new ArrayList(1);
                        hashMap2.put(number16, get3);
                     }

                     get3.add((String)entry2.getKey());
                  }
               }
            }

            if (hashMap2.isEmpty()) {
               return;
            }

            HashMap hashMap3 = new HashMap();

            for (Entry entry3 : (java.util.Set<Entry>)hashMap2.entrySet()) {
               if (((List)entry3.getValue()).size() == 1) {
                  Block blockById = Block.getBlockById((Integer)entry3.getKey());
                  Object object2 = Block.blockRegistry.getObject((String)((List)entry3.getValue()).get(0));
                  Block block2 = object2 instanceof Block ? (Block)object2 : null;
                  if (block2 != null && block2 != Blocks.air && blockById != null && blockById != Blocks.air && blockById != block2) {
                     hashMap3.put(blockById, block2);
                  }
               }
            }

            if (hashMap3.isEmpty()) {
               return;
            }

            int width = iSchematic.getWidth();
            int height = iSchematic.getHeight();
            int length2 = iSchematic.getLength();

            for (int number17 = 0; number17 < height; number17++) {
               for (int number18 = 0; number18 < width; number18++) {
                  for (int number19 = 0; number19 < length2; number19++) {
                     Block block3 = iSchematic.getBlock(number18, number17, number19);
                     Block get4 = (Block)hashMap3.get(block3);
                     if (get4 != null) {
                        iSchematic.setBlock(number18, number17, number19, get4, iSchematic.getBlockMetadata(number18, number17, number19));
                     }
                  }
               }
            }
         } catch (Throwable throwable2) {
         }
      }
   }

   private static MultiFormatLoader.LoadResult loadAxiomBp(File file4) throws Exception {
      FileInputStream fileInputStream = new FileInputStream(file4);
      DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(fileInputStream));

      try {
         int intValue2 = dataInputStream.readInt();
         if (intValue2 == 182827830) {
            int intValue3 = dataInputStream.readInt();
            if (intValue3 > 0) {
               skipFully(dataInputStream, intValue3);
            }

            int intValue4 = dataInputStream.readInt();
            if (intValue4 > 0) {
               skipFully(dataInputStream, intValue4);
            }

            int intValue5 = dataInputStream.readInt();
            if (intValue5 <= 0) {
               throw new IllegalArgumentException("Порожній .bp файл (немає BlockData).");
            }

            if (intValue5 > file4.length()) {
               throw new IllegalArgumentException("Пошкоджений .bp файл (BlockData).");
            }

            byte[] byteArray4 = new byte[intValue5];
            dataInputStream.readFully(byteArray4);
            GZIPInputStream gZIPInputStream = new GZIPInputStream(new ByteArrayInputStream(byteArray4));

            try {
               MultiFormatLoader.NbtTag nbtStream = readNbtStream(new DataInputStream(new BufferedInputStream(gZIPInputStream)));
               if (!(nbtStream instanceof MultiFormatLoader.NbtCompound)) {
                  throw new IllegalArgumentException("Невірні NBT-дані всередині .bp файлу.");
               }

               return parseAxiomBlockData((MultiFormatLoader.NbtCompound)nbtStream);
            } finally {
               gZIPInputStream.close();
            }
         }
      } finally {
         dataInputStream.close();
      }

      MultiFormatLoader.NbtTag nbtFile4 = readNbtFile(file4);
      if (nbtFile4 instanceof MultiFormatLoader.NbtCompound) {
         MultiFormatLoader.NbtCompound nbtCompound5 = (MultiFormatLoader.NbtCompound)nbtFile4;
         if (nbtCompound5.has("BlockRegion")) {
            return parseAxiomBlockData(nbtCompound5);
         }

         if (nbtCompound5.has("Palette") || nbtCompound5.has("Schematic") || nbtCompound5.has("Blocks")) {
            return loadSpongeSchem(nbtCompound5);
         }

         if (nbtCompound5.has("Regions")) {
            return loadLitematic(nbtCompound5);
         }

         if (nbtCompound5.has("size") && nbtCompound5.has("blocks")) {
            return loadVanillaNbt(nbtCompound5);
         }
      }

      throw new IllegalArgumentException("Невідомий формат .bp файлу: " + file4.getName());
   }

   private static void skipFully(DataInputStream dataInputStream2, int number20) throws IOException {
      int number21 = number20;

      while (number21 > 0) {
         int skipBytes2 = dataInputStream2.skipBytes(number21);
         if (skipBytes2 <= 0) {
            if (dataInputStream2.read() == -1) {
               throw new EOFException();
            }

            number21--;
         } else {
            number21 -= skipBytes2;
         }
      }
   }

   private static MultiFormatLoader.LoadResult parseAxiomBlockData(MultiFormatLoader.NbtCompound nbtCompound6) {
      MultiFormatLoader.NbtList list2 = nbtCompound6.getList("BlockRegion");
      if (list2 != null && !list2.items.isEmpty()) {
         int mAX_VALUE = Integer.MAX_VALUE;
         int mAX_VALUE2 = Integer.MAX_VALUE;
         int mAX_VALUE3 = Integer.MAX_VALUE;
         int mIN_VALUE = Integer.MIN_VALUE;
         int mIN_VALUE2 = Integer.MIN_VALUE;
         int mIN_VALUE3 = Integer.MIN_VALUE;
         ArrayList arrayList = new ArrayList();
         ArrayList arrayList2 = new ArrayList();
         int number22 = 0;

         for (MultiFormatLoader.NbtTag nbtTag3 : list2.items) {
            if (nbtTag3 instanceof MultiFormatLoader.NbtCompound) {
               MultiFormatLoader.NbtCompound nbtCompound7 = (MultiFormatLoader.NbtCompound)nbtTag3;
               int number23 = nbtCompound7.getInt("X") * 16;
               int number24 = nbtCompound7.getInt("Y") * 16;
               int number25 = nbtCompound7.getInt("Z") * 16;
               MultiFormatLoader.NbtCompound compound3 = nbtCompound7.getCompound("BlockStates");
               if (compound3 != null) {
                  MultiFormatLoader.NbtList list3 = compound3.getList("palette");
                  if (list3 != null && !list3.items.isEmpty()) {
                     ArrayList arrayList3 = new ArrayList(list3.items.size());

                     for (MultiFormatLoader.NbtTag nbtTag4 : list3.items) {
                        if (nbtTag4 instanceof MultiFormatLoader.NbtCompound) {
                           arrayList3.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)nbtTag4)));
                        } else {
                           arrayList3.add(new BlockMapper1710.MappedBlock(Blocks.air, 0, false));
                        }
                     }

                     long[] longArray = compound3.getLongArray("data");
                     int size2 = arrayList3.size();
                     int max2 = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, size2 - 1)));
                     int number26 = 64 / max2;
                     long number27 = (1L << max2) - 1L;

                     for (int number28 = 0; number28 < 4096; number28++) {
                        int number29 = 0;
                        if (size2 > 1 && longArray != null && longArray.length > 0) {
                           int number30 = number28 / number26;
                           int number31 = number28 % number26 * max2;
                           if (number30 < longArray.length) {
                              number29 = (int)(longArray[number30] >>> number31 & number27);
                           }
                        }

                        if (number29 >= 0 && number29 < size2) {
                           BlockMapper1710.MappedBlock get5 = (BlockMapper1710.MappedBlock)arrayList3.get(number29);
                           if (get5 != null && get5.block != Blocks.air) {
                              int number32 = number28 & 15;
                              int number33 = number28 >> 4 & 15;
                              int number34 = number28 >> 8 & 15;
                              int number35 = number23 + number32;
                              int number36 = number24 + number34;
                              int number37 = number25 + number33;
                              if (number35 < mAX_VALUE) {
                                 mAX_VALUE = number35;
                              }

                              if (number36 < mAX_VALUE2) {
                                 mAX_VALUE2 = number36;
                              }

                              if (number37 < mAX_VALUE3) {
                                 mAX_VALUE3 = number37;
                              }

                              if (number35 > mIN_VALUE) {
                                 mIN_VALUE = number35;
                              }

                              if (number36 > mIN_VALUE2) {
                                 mIN_VALUE2 = number36;
                              }

                              if (number37 > mIN_VALUE3) {
                                 mIN_VALUE3 = number37;
                              }

                              arrayList.add(new int[]{number35, number36, number37});
                              arrayList2.add(get5);
                           }
                        }
                     }
                  }
               }
            }
         }

         if (arrayList.isEmpty()) {
            throw new IllegalArgumentException("У .bp файлі не знайдено блоків.");
         } else {
            int number38 = mIN_VALUE - mAX_VALUE + 1;
            int number39 = mIN_VALUE2 - mAX_VALUE2 + 1;
            int number40 = mIN_VALUE3 - mAX_VALUE3 + 1;
            checkVolume(number38, number39, number40);
            Schematic schematic3 = new Schematic(new ItemStack(Blocks.grass), number38, number39, number40);

            for (int number41 = 0; number41 < arrayList.size(); number41++) {
               int[] get6 = (int[])arrayList.get(number41);
               BlockMapper1710.MappedBlock get7 = (BlockMapper1710.MappedBlock)arrayList2.get(number41);
               schematic3.setBlock(get6[0] - mAX_VALUE, get6[1] - mAX_VALUE2, get6[2] - mAX_VALUE3, get7.block, get7.meta);
               if (get7.approximated) {
                  number22++;
               }
            }

            MultiFormatLoader.NbtList list4 = nbtCompound6.getList("TileEntities");
            if (list4 != null) {
               for (MultiFormatLoader.NbtTag nbtTag5 : list4.items) {
                  if (nbtTag5 instanceof MultiFormatLoader.NbtCompound) {
                     MultiFormatLoader.NbtCompound nbtCompound8 = (MultiFormatLoader.NbtCompound)nbtTag5;
                     restoreTileEntity(schematic3, nbtCompound8, nbtCompound8.getInt("x"), nbtCompound8.getInt("y"), nbtCompound8.getInt("z"));
                  }
               }
            }

            return new MultiFormatLoader.LoadResult(schematic3, number22);
         }
      } else {
         throw new IllegalArgumentException("У .bp файлі відсутні секції BlockRegion.");
      }
   }

   private static MultiFormatLoader.LoadResult loadSpongeSchem(MultiFormatLoader.NbtCompound nbtCompound9) {
      if (nbtCompound9.has("Schematic")) {
         MultiFormatLoader.NbtCompound compound4 = nbtCompound9.getCompound("Schematic");
         if (compound4 != null) {
            nbtCompound9 = compound4;
         }
      }

      int number42 = nbtCompound9.getInt("Width") & 65535;
      int number43 = nbtCompound9.getInt("Height") & 65535;
      int number44 = nbtCompound9.getInt("Length") & 65535;
      if (number42 > 0 && number43 > 0 && number44 > 0) {
         MultiFormatLoader.NbtCompound compound5 = nbtCompound9.getCompound("Palette");
         byte[] byteArray5 = nbtCompound9.getByteArray("BlockData");
         if (nbtCompound9.has("Blocks")) {
            MultiFormatLoader.NbtCompound compound6 = nbtCompound9.getCompound("Blocks");
            if (compound6 != null) {
               if (compound6.has("Palette")) {
                  compound5 = compound6.getCompound("Palette");
               }

               if (compound6.has("Data")) {
                  byteArray5 = compound6.getByteArray("Data");
               }
            }
         }

         if (compound5 != null && byteArray5 != null) {
            HashMap hashMap4 = new HashMap();

            for (Entry entry4 : compound5.tags.entrySet()) {
               hashMap4.put(((MultiFormatLoader.NbtTag)entry4.getValue()).asInt(), BlockMapper1710.map((String)entry4.getKey()));
            }

            checkVolume(number42, number43, number44);
            Schematic schematic4 = new Schematic(new ItemStack(Blocks.grass), number42, number43, number44);
            int number45 = 0;
            int number46 = 0;
            int number47 = 0;

            for (int number48 = number42 * number43 * number44; number47 < byteArray5.length && number46 < number48; number46++) {
               int number49 = 0;
               byte number50 = 0;

               while (true) {
                  if (number47 < byteArray5.length) {
                     int number51 = byteArray5[number47++] & 255;
                     number49 |= (number51 & 127) << number50;
                     if ((number51 & 128) != 0) {
                        number50 += 7;
                        continue;
                     }
                  }

                  int number52 = number46 / (number42 * number44);
                  int number53 = number46 % (number42 * number44);
                  int number54 = number53 / number42;
                  int number55 = number53 % number42;
                  BlockMapper1710.MappedBlock get8 = (BlockMapper1710.MappedBlock)hashMap4.get(number49);
                  if (get8 != null && get8.block != Blocks.air) {
                     schematic4.setBlock(number55, number52, number54, get8.block, get8.meta);
                     if (get8.approximated) {
                        number45++;
                     }
                  }
                  break;
               }
            }

            MultiFormatLoader.NbtList list5 = nbtCompound9.getList("BlockEntities");
            if (list5 == null) {
               list5 = nbtCompound9.getList("TileEntities");
            }

            if (list5 != null) {
               for (MultiFormatLoader.NbtTag nbtTag6 : list5.items) {
                  if (nbtTag6 instanceof MultiFormatLoader.NbtCompound) {
                     MultiFormatLoader.NbtCompound nbtCompound10 = (MultiFormatLoader.NbtCompound)nbtTag6;
                     int[] intArray = nbtCompound10.getIntArray("Pos");
                     int intValue6 = intArray != null && intArray.length >= 3 ? intArray[0] : nbtCompound10.getInt("x");
                     int intValue7 = intArray != null && intArray.length >= 3 ? intArray[1] : nbtCompound10.getInt("y");
                     int intValue8 = intArray != null && intArray.length >= 3 ? intArray[2] : nbtCompound10.getInt("z");
                     restoreTileEntity(schematic4, nbtCompound10, intValue6, intValue7, intValue8);
                  }
               }
            }

            return new MultiFormatLoader.LoadResult(schematic4, number45);
         } else {
            throw new IllegalArgumentException("Відсутня палітра або дані блоків у .schem.");
         }
      } else {
         throw new IllegalArgumentException("Невірні розміри .schem файлу.");
      }
   }

   private static MultiFormatLoader.LoadResult loadVanillaNbt(MultiFormatLoader.NbtCompound nbtCompound11) {
      MultiFormatLoader.NbtList list6 = nbtCompound11.getList("size");
      if (list6 != null && list6.items.size() >= 3) {
         int asInt2 = list6.items.get(0).asInt();
         int asInt3 = list6.items.get(1).asInt();
         int asInt4 = list6.items.get(2).asInt();
         MultiFormatLoader.NbtList list7 = nbtCompound11.getList("palette");
         if (list7 == null) {
            MultiFormatLoader.NbtList list8 = nbtCompound11.getList("palettes");
            if (list8 != null && !list8.items.isEmpty() && list8.items.get(0) instanceof MultiFormatLoader.NbtList) {
               list7 = (MultiFormatLoader.NbtList)list8.items.get(0);
            }
         }

         ArrayList arrayList4 = new ArrayList();
         if (list7 != null) {
            for (MultiFormatLoader.NbtTag nbtTag7 : list7.items) {
               if (nbtTag7 instanceof MultiFormatLoader.NbtCompound) {
                  arrayList4.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)nbtTag7)));
               }
            }
         }

         checkVolume(asInt2, asInt3, asInt4);
         Schematic schematic5 = new Schematic(new ItemStack(Blocks.grass), asInt2, asInt3, asInt4);
         int number56 = 0;
         MultiFormatLoader.NbtList list9 = nbtCompound11.getList("blocks");
         if (list9 != null) {
            for (MultiFormatLoader.NbtTag nbtTag8 : list9.items) {
               if (nbtTag8 instanceof MultiFormatLoader.NbtCompound) {
                  MultiFormatLoader.NbtCompound nbtCompound12 = (MultiFormatLoader.NbtCompound)nbtTag8;
                  int intValue9 = nbtCompound12.getInt("state");
                  MultiFormatLoader.NbtList list10 = nbtCompound12.getList("pos");
                  if (list10 != null && list10.items.size() >= 3) {
                     int asInt5 = list10.items.get(0).asInt();
                     int asInt6 = list10.items.get(1).asInt();
                     int asInt7 = list10.items.get(2).asInt();
                     if (intValue9 >= 0 && intValue9 < arrayList4.size()) {
                        BlockMapper1710.MappedBlock get9 = (BlockMapper1710.MappedBlock)arrayList4.get(intValue9);
                        if (get9 != null && get9.block != Blocks.air) {
                           schematic5.setBlock(asInt5, asInt6, asInt7, get9.block, get9.meta);
                           if (get9.approximated) {
                              number56++;
                           }

                           MultiFormatLoader.NbtCompound compound7 = nbtCompound12.getCompound("nbt");
                           if (compound7 != null) {
                              restoreTileEntity(schematic5, compound7, asInt5, asInt6, asInt7);
                           }
                        }
                     }
                  }
               }
            }
         }

         return new MultiFormatLoader.LoadResult(schematic5, number56);
      } else {
         throw new IllegalArgumentException("Невірний .nbt файл структури (немає тегу size).");
      }
   }

   private static MultiFormatLoader.LoadResult loadLitematic(MultiFormatLoader.NbtCompound nbtCompound13) {
      MultiFormatLoader.NbtCompound compound8 = nbtCompound13.getCompound("Regions");
      if (compound8 != null && !compound8.tags.isEmpty()) {
         List<int[]> corners = new ArrayList<>();
         List<LoadResult> parts = new ArrayList<>();
         int[] min = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
         int[] max = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
         long volume = 0L;
         for (MultiFormatLoader.NbtTag tag : compound8.tags.values()) {
            if (tag instanceof MultiFormatLoader.NbtCompound) {
               MultiFormatLoader.NbtCompound region = (MultiFormatLoader.NbtCompound)tag;
               MultiFormatLoader.NbtCompound position = region.getCompound("Position");
               MultiFormatLoader.NbtCompound size = region.getCompound("Size");
               LoadResult part = loadLitematicRegion(region);
               volume += (long)part.schematic.getWidth() * part.schematic.getHeight() * part.schematic.getLength();
               if (volume > MAX_ARRAY) {
                  throw new IllegalArgumentException("Завелика схема: забагато регіонів");
               }

               int[] corner = new int[3];
               int[] dims = {part.schematic.getWidth(), part.schematic.getHeight(), part.schematic.getLength()};
               for (int axis = 0; axis < 3; axis++) {
                  String name = axis == 0 ? "x" : axis == 1 ? "y" : "z";
                  // A negative size grows from the position towards smaller coordinates.
                  corner[axis] = (position == null ? 0 : position.getInt(name)) + Math.min(0, size.getInt(name) + 1);
                  min[axis] = Math.min(min[axis], corner[axis]);
                  max[axis] = Math.max(max[axis], corner[axis] + dims[axis]);
               }

               corners.add(corner);
               parts.add(part);
            }
         }

         if (parts.isEmpty()) {
            throw new IllegalArgumentException("Порожній регіон у .litematic.");
         }

         if (parts.size() == 1) {
            return parts.get(0);
         }

         checkVolume(max[0] - min[0], max[1] - min[1], max[2] - min[2]);
         Schematic whole = new Schematic(new ItemStack(Blocks.grass), max[0] - min[0], max[1] - min[1], max[2] - min[2]);
         int approximated = 0;
         for (int i = 0; i < parts.size(); i++) {
            ISchematic part = parts.get(i).schematic;
            int[] corner = corners.get(i);
            approximated += parts.get(i).approximatedCount;
            for (int y = 0; y < part.getHeight(); y++) {
               for (int z = 0; z < part.getLength(); z++) {
                  for (int x = 0; x < part.getWidth(); x++) {
                     Block block = part.getBlock(x, y, z);
                     if (block != Blocks.air) {
                        whole.setBlock(x + corner[0] - min[0], y + corner[1] - min[1], z + corner[2] - min[2], block, part.getBlockMetadata(x, y, z));
                     }
                  }
               }
            }

            for (Object value : part.getTileEntities()) {
               TileEntity tile = (TileEntity)value;
               tile.xCoord += corner[0] - min[0];
               tile.yCoord += corner[1] - min[1];
               tile.zCoord += corner[2] - min[2];
               whole.setTileEntity(tile.xCoord, tile.yCoord, tile.zCoord, tile);
            }
         }

         return new LoadResult(whole, approximated);
      } else {
         throw new IllegalArgumentException("У файлі .litematic немає регіонів.");
      }
   }

   private static MultiFormatLoader.LoadResult loadLitematicRegion(MultiFormatLoader.NbtCompound nbtCompound14) {
            MultiFormatLoader.NbtCompound compound9 = nbtCompound14.getCompound("Size");
            int abs2 = Math.abs(compound9.getInt("x"));
            int abs3 = Math.abs(compound9.getInt("y"));
            int abs4 = Math.abs(compound9.getInt("z"));
            if (abs2 > 0 && abs3 > 0 && abs4 > 0) {
               MultiFormatLoader.NbtList list11 = nbtCompound14.getList("BlockStatePalette");
               ArrayList arrayList5 = new ArrayList();
               if (list11 != null) {
                  for (MultiFormatLoader.NbtTag nbtTag10 : list11.items) {
                     if (nbtTag10 instanceof MultiFormatLoader.NbtCompound) {
                        arrayList5.add(BlockMapper1710.map(formatPaletteEntry((MultiFormatLoader.NbtCompound)nbtTag10)));
                     }
                  }
               }

               long[] longArray2 = nbtCompound14.getLongArray("BlockStates");
               int max3 = Math.max(1, arrayList5.size());
               int max4 = Math.max(2, 32 - Integer.numberOfLeadingZeros(max3 - 1));
               long number57 = (1L << max4) - 1L;
               checkVolume(abs2, abs3, abs4);
               Schematic schematic6 = new Schematic(new ItemStack(Blocks.grass), abs2, abs3, abs4);
               int number58 = 0;
               if (longArray2 != null) {
                  int number59 = abs2 * abs3 * abs4;

                  for (int number60 = 0; number60 < number59; number60++) {
                     long number61 = (long)number60 * max4;
                     int number62 = (int)(number61 >>> 6);
                     int number63 = (int)(number61 & 63L);
                     if (number62 >= longArray2.length) {
                        break;
                     }

                     int number64;
                     if (number63 + max4 <= 64) {
                        number64 = (int)(longArray2[number62] >>> number63 & number57);
                     } else {
                        int number65 = 64 - number63;
                        long number66 = longArray2[number62] >>> number63;
                        long number67 = number62 + 1 < longArray2.length ? longArray2[number62 + 1] << number65 : 0L;
                        number64 = (int)((number66 | number67) & number57);
                     }

                     if (number64 >= 0 && number64 < arrayList5.size()) {
                        BlockMapper1710.MappedBlock get10 = (BlockMapper1710.MappedBlock)arrayList5.get(number64);
                        if (get10 != null && get10.block != Blocks.air) {
                           int number68 = number60 / (abs2 * abs4);
                           int number69 = number60 % (abs2 * abs4);
                           int number70 = number69 / abs2;
                           int number71 = number69 % abs2;
                           schematic6.setBlock(number71, number68, number70, get10.block, get10.meta);
                           if (get10.approximated) {
                              number58++;
                           }
                        }
                     }
                  }
               }

               MultiFormatLoader.NbtList list12 = nbtCompound14.getList("TileEntities");
               if (list12 != null) {
                  for (MultiFormatLoader.NbtTag nbtTag11 : list12.items) {
                     if (nbtTag11 instanceof MultiFormatLoader.NbtCompound) {
                        MultiFormatLoader.NbtCompound nbtCompound15 = (MultiFormatLoader.NbtCompound)nbtTag11;
                        restoreTileEntity(schematic6, nbtCompound15, nbtCompound15.getInt("x"), nbtCompound15.getInt("y"), nbtCompound15.getInt("z"));
                     }
                  }
               }

               return new MultiFormatLoader.LoadResult(schematic6, number58);
            } else {
               throw new IllegalArgumentException("Невірні розміри регіону .litematic.");
            }
   }

   private static void restoreTileEntity(Schematic schematic7, MultiFormatLoader.NbtCompound nbtCompound16, int number72, int number73, int number74) {
      try {
         NBTTagCompound mcCompound = toMcCompound(nbtCompound16);
         if (!mcCompound.hasKey("id") && nbtCompound16.has("Id")) {
            mcCompound.setString("id", nbtCompound16.getString("Id"));
         }

         mcCompound.setInteger("x", number72);
         mcCompound.setInteger("y", number73);
         mcCompound.setInteger("z", number74);
         if (mcCompound.hasKey("id")) {
            TileEntity andLoadEntity = TileEntity.createAndLoadEntity(mcCompound);
            if (andLoadEntity != null) {
               schematic7.setTileEntity(number72, number73, number74, andLoadEntity);
            }
         }
      } catch (Throwable throwable3) {
      }
   }

   private static NBTTagCompound toMcCompound(MultiFormatLoader.NbtCompound nbtCompound17) {
      NBTTagCompound nBTTagCompound = new NBTTagCompound();

      for (Entry entry5 : nbtCompound17.tags.entrySet()) {
         NBTBase mcBase = toMcBase((MultiFormatLoader.NbtTag)entry5.getValue());
         if (mcBase != null) {
            nBTTagCompound.setTag((String)entry5.getKey(), mcBase);
         }
      }

      return nBTTagCompound;
   }

   private static NBTBase toMcBase(MultiFormatLoader.NbtTag nbtTag12) {
      if (nbtTag12 instanceof MultiFormatLoader.NbtNumber) {
         Number val2 = ((MultiFormatLoader.NbtNumber)nbtTag12).val;
         if (val2 instanceof Byte) {
            return new NBTTagByte(val2.byteValue());
         }

         if (val2 instanceof Short) {
            return new NBTTagShort(val2.shortValue());
         }

         if (val2 instanceof Integer) {
            return new NBTTagInt(val2.intValue());
         }

         if (val2 instanceof Long) {
            return new NBTTagLong(val2.longValue());
         }

         if (val2 instanceof Float) {
            return new NBTTagFloat(val2.floatValue());
         }

         if (val2 instanceof Double) {
            return new NBTTagDouble(val2.doubleValue());
         }
      } else {
         if (nbtTag12 instanceof MultiFormatLoader.NbtString) {
            return new NBTTagString(((MultiFormatLoader.NbtString)nbtTag12).val);
         }

         if (nbtTag12 instanceof MultiFormatLoader.NbtByteArray) {
            return new NBTTagByteArray(((MultiFormatLoader.NbtByteArray)nbtTag12).val);
         }

         if (nbtTag12 instanceof MultiFormatLoader.NbtIntArray) {
            return new NBTTagIntArray(((MultiFormatLoader.NbtIntArray)nbtTag12).val);
         }

         if (nbtTag12 instanceof MultiFormatLoader.NbtCompound) {
            return toMcCompound((MultiFormatLoader.NbtCompound)nbtTag12);
         }

         if (nbtTag12 instanceof MultiFormatLoader.NbtList) {
            NBTTagList nBTTagList = new NBTTagList();

            for (MultiFormatLoader.NbtTag nbtTag13 : ((MultiFormatLoader.NbtList)nbtTag12).items) {
               NBTBase mcBase2 = toMcBase(nbtTag13);
               if (mcBase2 != null) {
                  nBTTagList.appendTag(mcBase2);
               }
            }

            return nBTTagList;
         }
      }

      return null;
   }

   private static String formatPaletteEntry(MultiFormatLoader.NbtCompound nbtCompound18) {
      String string = nbtCompound18.getString("Name");
      MultiFormatLoader.NbtCompound compound10 = nbtCompound18.getCompound("Properties");
      if (compound10 != null && !compound10.tags.isEmpty()) {
         StringBuilder stringBuilder = new StringBuilder(string).append('[');
         boolean flag = true;

         for (Entry entry6 : compound10.tags.entrySet()) {
            if (!flag) {
               stringBuilder.append(',');
            }

            stringBuilder.append((String)entry6.getKey()).append('=').append(((MultiFormatLoader.NbtTag)entry6.getValue()).asString());
            flag = false;
         }

         stringBuilder.append(']');
         return stringBuilder.toString();
      } else {
         return string;
      }
   }

   private static MultiFormatLoader.NbtTag readNbtFile(File file5) throws IOException {
      FileInputStream fileInputStream2 = new FileInputStream(file5);
      BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream2);
      bufferedInputStream.mark(4);
      int read2 = bufferedInputStream.read();
      int read3 = bufferedInputStream.read();
      bufferedInputStream.reset();
      if (read2 == 31 && read3 == 139) {
         bufferedInputStream = new BufferedInputStream(new GZIPInputStream(bufferedInputStream));
      }

      DataInputStream dataInputStream3 = new DataInputStream(bufferedInputStream);

      MultiFormatLoader.NbtTag nbtTag14;
      try {
         nbtTag14 = readNbtStream(dataInputStream3);
      } finally {
         dataInputStream3.close();
      }

      return nbtTag14;
   }

   private static MultiFormatLoader.NbtTag readNbtStream(DataInputStream dataInputStream4) throws IOException {
      byte byteValue2 = dataInputStream4.readByte();
      if (byteValue2 == 0) {
         return new MultiFormatLoader.NbtEnd();
      } else {
         readNbtString(dataInputStream4);
         return readPayload(byteValue2, dataInputStream4, new long[]{MAX_NBT_BYTES}, 0);
      }
   }

   private static String readNbtString(DataInputStream dataInputStream5) throws IOException {
      int unsignedShort = dataInputStream5.readUnsignedShort();
      byte[] byteArray6 = new byte[unsignedShort];
      dataInputStream5.readFully(byteArray6);
      return new String(byteArray6, Charset.forName("UTF-8"));
   }

   private static final int MAX_ARRAY = 16 * 1024 * 1024;

   private static void checkVolume(int w, int h, int l) {
      if (w < 1 || h < 1 || l < 1 || w > 4096 || h > 4096 || l > 4096 || (long)w * h * l > MAX_ARRAY) {
         throw new IllegalArgumentException("Завелика схема: " + w + "x" + h + "x" + l);
      }
   }

   // Above the largest accepted volume (16M blocks: ids, add and data arrays).
   private static final long MAX_NBT_BYTES = 128L * 1024 * 1024;
   private static final int MAX_NBT_DEPTH = 64;

   private static final class NbtLimitException extends IOException {
      NbtLimitException(String message) {
         super(message);
      }
   }

   private static void charge(long[] budget, long bytes) throws IOException {
      budget[0] -= bytes;
      if (budget[0] < 0) {
         throw new NbtLimitException("NBT перевищує ліміт пам'яті");
      }
   }

   private static int length(int n) throws IOException {
      if (n < 0 || n > MAX_ARRAY) {
         throw new IOException("Некоректна довжина NBT: " + n);
      }

      return n;
   }

   private static MultiFormatLoader.NbtTag readPayload(byte number75, DataInputStream dataInputStream6, long[] budget, int depth) throws IOException {
      if (depth > MAX_NBT_DEPTH) {
         throw new NbtLimitException("NBT надто глибокий");
      }

      charge(budget, 16L);
      switch (number75) {
         case 0:
            return new MultiFormatLoader.NbtEnd();
         case 1:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readByte());
         case 2:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readShort());
         case 3:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readInt());
         case 4:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readLong());
         case 5:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readFloat());
         case 6:
            return new MultiFormatLoader.NbtNumber(dataInputStream6.readDouble());
         case 7:
            int length3 = length(dataInputStream6.readInt());
            charge(budget, length3);
            byte[] byteArray7 = new byte[length3];
            dataInputStream6.readFully(byteArray7);
            return new MultiFormatLoader.NbtByteArray(byteArray7);
         case 8:
            String value = readNbtString(dataInputStream6);
            charge(budget, 2L * value.length());
            return new MultiFormatLoader.NbtString(value);
         case 9:
            byte byteValue3 = dataInputStream6.readByte();
            int length4 = length(dataInputStream6.readInt());
            MultiFormatLoader.NbtList nbtList = new MultiFormatLoader.NbtList();

            for (int number76 = 0; number76 < length4; number76++) {
               nbtList.items.add(readPayload(byteValue3, dataInputStream6, budget, depth + 1));
            }

            return nbtList;
         case 10:
            MultiFormatLoader.NbtCompound nbtCompound19 = new MultiFormatLoader.NbtCompound();

            while (true) {
               byte byteValue4 = dataInputStream6.readByte();
               if (byteValue4 == 0) {
                  return nbtCompound19;
               }

               String nbtString = readNbtString(dataInputStream6);
               charge(budget, 56L + 2L * nbtString.length());
               nbtCompound19.tags.put(nbtString, readPayload(byteValue4, dataInputStream6, budget, depth + 1));
            }
         case 11:
            int length5 = length(dataInputStream6.readInt());
            charge(budget, 4L * length5);
            int[] intArray2 = new int[length5];

            for (int number77 = 0; number77 < length5; number77++) {
               intArray2[number77] = dataInputStream6.readInt();
            }

            return new MultiFormatLoader.NbtIntArray(intArray2);
         case 12:
            int length6 = length(dataInputStream6.readInt());
            charge(budget, 8L * length6);
            long[] longArray3 = new long[length6];

            for (int number78 = 0; number78 < length6; number78++) {
               longArray3[number78] = dataInputStream6.readLong();
            }

            return new MultiFormatLoader.NbtLongArray(longArray3);
         default:
            throw new IOException("Невідомий NBT тег: " + number75);
      }
   }

   public static class LoadResult {
      public final ISchematic schematic;
      public final int approximatedCount;

      public LoadResult(ISchematic iSchematic2, int number79) {
         this.schematic = iSchematic2;
         this.approximatedCount = number79;
      }
   }

   private static class NbtByteArray extends MultiFormatLoader.NbtTag {
      final byte[] val;

      NbtByteArray(byte[] numberArray) {
         this.val = numberArray;
      }
   }

   private static class NbtCompound extends MultiFormatLoader.NbtTag {
      final Map<String, MultiFormatLoader.NbtTag> tags = new HashMap<>();

      private NbtCompound() {
      }

      boolean has(String string2) {
         return this.tags.containsKey(string2);
      }

      int getInt(String string3) {
         MultiFormatLoader.NbtTag get11 = this.tags.get(string3);
         return get11 != null ? get11.asInt() : 0;
      }

      String getString(String string4) {
         MultiFormatLoader.NbtTag get12 = this.tags.get(string4);
         return get12 != null ? get12.asString() : "";
      }

      MultiFormatLoader.NbtCompound getCompound(String string5) {
         MultiFormatLoader.NbtTag get13 = this.tags.get(string5);
         return get13 instanceof MultiFormatLoader.NbtCompound ? (MultiFormatLoader.NbtCompound)get13 : null;
      }

      MultiFormatLoader.NbtList getList(String string6) {
         MultiFormatLoader.NbtTag get14 = this.tags.get(string6);
         return get14 instanceof MultiFormatLoader.NbtList ? (MultiFormatLoader.NbtList)get14 : null;
      }

      int[] getIntArray(String string7) {
         MultiFormatLoader.NbtTag get15 = this.tags.get(string7);
         return get15 instanceof MultiFormatLoader.NbtIntArray ? ((MultiFormatLoader.NbtIntArray)get15).val : null;
      }

      byte[] getByteArray(String string8) {
         MultiFormatLoader.NbtTag get16 = this.tags.get(string8);
         return get16 instanceof MultiFormatLoader.NbtByteArray ? ((MultiFormatLoader.NbtByteArray)get16).val : null;
      }

      long[] getLongArray(String string9) {
         MultiFormatLoader.NbtTag get17 = this.tags.get(string9);
         return get17 instanceof MultiFormatLoader.NbtLongArray ? ((MultiFormatLoader.NbtLongArray)get17).val : null;
      }
   }

   private static class NbtEnd extends MultiFormatLoader.NbtTag {
      private NbtEnd() {
      }
   }

   private static class NbtIntArray extends MultiFormatLoader.NbtTag {
      final int[] val;

      NbtIntArray(int[] numberArray2) {
         this.val = numberArray2;
      }
   }

   private static class NbtList extends MultiFormatLoader.NbtTag {
      final List<MultiFormatLoader.NbtTag> items = new ArrayList<>();

      private NbtList() {
      }
   }

   private static class NbtLongArray extends MultiFormatLoader.NbtTag {
      final long[] val;

      NbtLongArray(long[] numberArray3) {
         this.val = numberArray3;
      }
   }

   private static class NbtNumber extends MultiFormatLoader.NbtTag {
      final Number val;

      NbtNumber(Number number80) {
         this.val = number80;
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

      NbtString(String string10) {
         this.val = string10;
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
