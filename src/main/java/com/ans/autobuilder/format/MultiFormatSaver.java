package com.ans.autobuilder.format;

import com.ans.autobuilder.compat.ModTileCompat;
import com.github.lunatrius.core.util.vector.Vector3i;
import cpw.mods.fml.common.FMLLog;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPOutputStream;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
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
import net.minecraft.world.World;

public class MultiFormatSaver {
   private static final Charset UTF8 = Charset.forName("UTF-8");

   public static boolean save(EntityPlayer entityPlayer, File file, String string, MultiFormatSaver.Format format2, World world2, Vector3i vector3i, Vector3i vector3i2) {
      if (world2 != null && vector3i != null && vector3i2 != null && file != null) {
         if (!file.exists()) {
            file.mkdirs();
         }

         int min2 = Math.min(vector3i.x, vector3i2.x);
         int min3 = Math.min(vector3i.y, vector3i2.y);
         int min4 = Math.min(vector3i.z, vector3i2.z);
         int max2 = Math.max(vector3i.x, vector3i2.x);
         int max3 = Math.max(vector3i.y, vector3i2.y);
         int max4 = Math.max(vector3i.z, vector3i2.z);
         int number = max2 - min2 + 1;
         int number2 = max3 - min3 + 1;
         int number3 = max4 - min4 + 1;
         if (number > 0 && number2 > 0 && number3 > 0) {
            File file2 = new File(file, string);

            try {
               if (format2 == MultiFormatSaver.Format.SCHEMATIC) {
                  saveSchematic16(file2, world2, min2, min3, min4, number, number2, number3);
               } else if (format2 == MultiFormatSaver.Format.LITEMATIC) {
                  saveLitematic(entityPlayer, file2, world2, min2, min3, min4, number, number2, number3);
               } else if (format2 == MultiFormatSaver.Format.SCHEM) {
                  saveSpongeSchem(file2, world2, min2, min3, min4, number, number2, number3);
               } else if (format2 == MultiFormatSaver.Format.NBT) {
                  saveVanillaNbt(file2, world2, min2, min3, min4, number, number2, number3);
               } else if (format2 == MultiFormatSaver.Format.BP) {
                  saveAxiomBp(entityPlayer, file2, world2, min2, min3, min4, number, number2, number3);
               }

               return true;
            } catch (Throwable throwable) {
               FMLLog.warning("[ANSAutoBuilder] Save failed: %s", new Object[]{throwable.toString()});
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void saveSchematic16(File file3, World world3, int number4, int number5, int number6, int number7, int number8, int number9) throws IOException {
      int number10 = number7 * number8 * number9;
      byte[] byteArray = new byte[number10];
      byte[] byteArray2 = new byte[number10];
      byte[] byteArray3 = new byte[number10 + 1 >> 1];
      byte[] byteArray4 = new byte[number10];
      boolean flag = false;
      boolean flag2 = false;
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      MultiFormatSaver.NbtOutList nbtOutList = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number11 = 0; number11 < number8; number11++) {
         for (int number12 = 0; number12 < number9; number12++) {
            for (int number13 = 0; number13 < number7; number13++) {
               int number14 = number4 + number13;
               int number15 = number5 + number11;
               int number16 = number6 + number12;
               Block block2 = world3.getBlock(number14, number15, number16);
               int number17 = (number11 * number9 + number12) * number7 + number13;
               if (block2 != null && block2 != Blocks.air) {
                  int number18 = Block.getIdFromBlock(block2) & 65535;
                  int number19 = world3.getBlockMetadata(number14, number15, number16) & 15;
                  String blockName = getBlockName(block2);
                  linkedHashMap.put(blockName, number18);
                  byteArray[number17] = (byte)(number18 & 0xFF);
                  byteArray2[number17] = (byte)number19;
                  int number20 = number18 >> 8 & 15;
                  if (number20 != 0) {
                     flag = true;
                     if ((number17 & 1) == 0) {
                        byteArray3[number17 >> 1] = (byte)(byteArray3[number17 >> 1] | (byte)(number20 << 4));
                     } else {
                        byteArray3[number17 >> 1] = (byte)(byteArray3[number17 >> 1] | (byte)number20);
                     }
                  }

                  int number21 = number18 >> 8 & 0xFF;
                  byteArray4[number17] = (byte)number21;
                  if (number18 > 4095) {
                     flag2 = true;
                  }

                  TileEntity tileEntity = world3.getTileEntity(number14, number15, number16);
                  if (tileEntity != null) {
                     NBTTagCompound captureAndSanitizeTileNbt2 = ModTileCompat.captureAndSanitizeTileNbt(tileEntity);
                     if (captureAndSanitizeTileNbt2 != null) {
                        captureAndSanitizeTileNbt2.setInteger("x", number13);
                        captureAndSanitizeTileNbt2.setInteger("y", number11);
                        captureAndSanitizeTileNbt2.setInteger("z", number12);
                        nbtOutList.add(fromMcCompound(captureAndSanitizeTileNbt2));
                     }
                  }
               } else {
                  byteArray[number17] = 0;
                  byteArray2[number17] = 0;
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound.putString("Materials", "Alpha");
      nbtOutCompound.putShort("Width", (short)number7);
      nbtOutCompound.putShort("Height", (short)number8);
      nbtOutCompound.putShort("Length", (short)number9);
      nbtOutCompound.putByteArray("Blocks", byteArray);
      nbtOutCompound.putByteArray("Data", byteArray2);
      if (flag || flag2) {
         nbtOutCompound.putByteArray("AddBlocks", byteArray3);
      }

      if (flag2) {
         nbtOutCompound.putString("SchematicaBlockIdEncoding", "unsigned16");
         nbtOutCompound.putByteArray("Add", byteArray4);
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound2 = new MultiFormatSaver.NbtOutCompound();

      for (Entry entry : (java.util.Set<Entry>)linkedHashMap.entrySet()) {
         nbtOutCompound2.putShort((String)entry.getKey(), ((Integer)entry.getValue()).shortValue());
      }

      nbtOutCompound.put("SchematicaMapping", nbtOutCompound2);
      nbtOutCompound.put("TileEntities", nbtOutList);
      nbtOutCompound.put("Entities", new MultiFormatSaver.NbtOutList((byte)10));
      writeGzipNbt(file3, nbtOutCompound);
   }

   private static void saveAxiomBp(EntityPlayer entityPlayer2, File file4, World world4, int number22, int number23, int number24, int number25, int number26, int number27) throws IOException {
      int number28 = number25 + 15 >> 4;
      int number29 = number26 + 15 >> 4;
      int number30 = number27 + 15 >> 4;
      MultiFormatSaver.NbtOutList nbtOutList2 = new MultiFormatSaver.NbtOutList((byte)10);
      MultiFormatSaver.NbtOutList nbtOutList3 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number31 = 0; number31 < number29; number31++) {
         for (int number32 = 0; number32 < number30; number32++) {
            for (int number33 = 0; number33 < number28; number33++) {
               LinkedHashMap linkedHashMap2 = new LinkedHashMap();
               ArrayList arrayList = new ArrayList();
               linkedHashMap2.put("minecraft:air|0", 0);
               arrayList.add("minecraft:air|0");
               int[] intArray = new int[4096];
               boolean flag3 = false;

               for (int number34 = 0; number34 < 16; number34++) {
                  int number35 = (number31 << 4) + number34;
                  if (number35 < number26) {
                     for (int number36 = 0; number36 < 16; number36++) {
                        int number37 = (number32 << 4) + number36;
                        if (number37 < number27) {
                           for (int number38 = 0; number38 < 16; number38++) {
                              int number39 = (number33 << 4) + number38;
                              if (number39 < number25) {
                                 int number40 = number22 + number39;
                                 int number41 = number23 + number35;
                                 int number42 = number24 + number37;
                                 Block block3 = world4.getBlock(number40, number41, number42);
                                 if (block3 != null && block3 != Blocks.air) {
                                    flag3 = true;
                                    int number43 = world4.getBlockMetadata(number40, number41, number42) & 15;
                                    String string2 = getBlockName(block3) + "|" + number43;
                                    Integer get2 = (Integer)linkedHashMap2.get(string2);
                                    if (get2 == null) {
                                       get2 = arrayList.size();
                                       linkedHashMap2.put(string2, get2);
                                       arrayList.add(string2);
                                    }

                                    int number44 = number34 << 8 | number36 << 4 | number38;
                                    intArray[number44] = get2;
                                    TileEntity tileEntity2 = world4.getTileEntity(number40, number41, number42);
                                    if (tileEntity2 != null) {
                                       NBTTagCompound captureAndSanitizeTileNbt3 = ModTileCompat.captureAndSanitizeTileNbt(tileEntity2);
                                       if (captureAndSanitizeTileNbt3 != null) {
                                          captureAndSanitizeTileNbt3.setInteger("x", number39);
                                          captureAndSanitizeTileNbt3.setInteger("y", number35);
                                          captureAndSanitizeTileNbt3.setInteger("z", number37);
                                          nbtOutList3.add(fromMcCompound(captureAndSanitizeTileNbt3));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (flag3) {
                  int size2 = arrayList.size();
                  int max5 = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, size2 - 1)));
                  int number45 = 64 / max5;
                  int number46 = (4096 + number45 - 1) / number45;
                  long[] longArray = new long[number46];
                  long number47 = (1L << max5) - 1L;

                  for (int number48 = 0; number48 < 4096; number48++) {
                     int number49 = number48 / number45;
                     int number50 = number48 % number45 * max5;
                     longArray[number49] |= (intArray[number48] & number47) << number50;
                  }

                  MultiFormatSaver.NbtOutList nbtOutList4 = new MultiFormatSaver.NbtOutList((byte)10);

                  for (int number51 = 0; number51 < arrayList.size(); number51++) {
                     String[] split2 = ((String)arrayList.get(number51)).split("\\|", 2);
                     MultiFormatSaver.NbtOutCompound nbtOutCompound3 = new MultiFormatSaver.NbtOutCompound();
                     nbtOutCompound3.putString("Name", split2[0]);
                     int intValue = Integer.parseInt(split2[1]);
                     if (intValue != 0) {
                        MultiFormatSaver.NbtOutCompound nbtOutCompound4 = new MultiFormatSaver.NbtOutCompound();
                        nbtOutCompound4.putString("meta", String.valueOf(intValue));
                        nbtOutCompound3.put("Properties", nbtOutCompound4);
                     }

                     nbtOutList4.add(nbtOutCompound3);
                  }

                  MultiFormatSaver.NbtOutCompound nbtOutCompound5 = new MultiFormatSaver.NbtOutCompound();
                  nbtOutCompound5.put("palette", nbtOutList4);
                  nbtOutCompound5.putLongArray("data", longArray);
                  MultiFormatSaver.NbtOutCompound nbtOutCompound6 = new MultiFormatSaver.NbtOutCompound();
                  nbtOutCompound6.putInt("X", number33);
                  nbtOutCompound6.putInt("Y", number31);
                  nbtOutCompound6.putInt("Z", number32);
                  nbtOutCompound6.put("BlockStates", nbtOutCompound5);
                  nbtOutList2.add(nbtOutCompound6);
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound7 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound7.put("BlockRegion", nbtOutList2);
      nbtOutCompound7.put("TileEntities", nbtOutList3);
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      DataOutputStream dataOutputStream = new DataOutputStream(new GZIPOutputStream(byteArrayOutputStream));
      dataOutputStream.writeByte(10);
      writeNbtString(dataOutputStream, "");
      nbtOutCompound7.writePayload(dataOutputStream);
      dataOutputStream.close();
      byte[] byteArray5 = byteArrayOutputStream.toByteArray();
      MultiFormatSaver.NbtOutCompound nbtOutCompound8 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound8.putString("Name", file4.getName());
      nbtOutCompound8.putString("Author", entityPlayer2 != null ? entityPlayer2.getCommandSenderName() : "ANSAutoBuilder");
      ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
      DataOutputStream dataOutputStream2 = new DataOutputStream(byteArrayOutputStream2);
      dataOutputStream2.writeByte(10);
      writeNbtString(dataOutputStream2, "");
      nbtOutCompound8.writePayload(dataOutputStream2);
      dataOutputStream2.close();
      byte[] byteArray6 = byteArrayOutputStream2.toByteArray();
      DataOutputStream dataOutputStream3 = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file4)));

      try {
         dataOutputStream3.writeInt(182827830);
         dataOutputStream3.writeInt(byteArray6.length);
         dataOutputStream3.write(byteArray6);
         dataOutputStream3.writeInt(0);
         dataOutputStream3.writeInt(byteArray5.length);
         dataOutputStream3.write(byteArray5);
      } finally {
         dataOutputStream3.close();
      }
   }

   private static String getBlockName(Block block4) {
      if (block4 != null && block4 != Blocks.air) {
         String nameForObject = Block.blockRegistry.getNameForObject(block4);
         return nameForObject != null && !nameForObject.isEmpty() ? nameForObject : "minecraft:air";
      } else {
         return "minecraft:air";
      }
   }

   private static void saveLitematic(EntityPlayer entityPlayer3, File file5, World world5, int number52, int number53, int number54, int number55, int number56, int number57) throws IOException {
      LinkedHashMap linkedHashMap3 = new LinkedHashMap();
      ArrayList arrayList2 = new ArrayList();
      linkedHashMap3.put("minecraft:air|0", 0);
      arrayList2.add("minecraft:air|0");
      int number58 = number55 * number56 * number57;
      int[] intArray2 = new int[number58];
      int number59 = 0;
      ArrayList arrayList3 = new ArrayList();

      for (int number60 = 0; number60 < number56; number60++) {
         for (int number61 = 0; number61 < number57; number61++) {
            for (int number62 = 0; number62 < number55; number62++) {
               int number63 = number52 + number62;
               int number64 = number53 + number60;
               int number65 = number54 + number61;
               Block block5 = world5.getBlock(number63, number64, number65);
               int number66 = (number60 * number57 + number61) * number55 + number62;
               if (block5 != null && block5 != Blocks.air) {
                  int number67 = world5.getBlockMetadata(number63, number64, number65) & 15;
                  String blockName2 = getBlockName(block5);
                  String string3 = blockName2 + "|" + number67;
                  Integer get3 = (Integer)linkedHashMap3.get(string3);
                  if (get3 == null) {
                     get3 = arrayList2.size();
                     linkedHashMap3.put(string3, get3);
                     arrayList2.add(string3);
                  }

                  intArray2[number66] = get3;
                  number59++;
                  TileEntity tileEntity3 = world5.getTileEntity(number63, number64, number65);
                  if (tileEntity3 != null) {
                     NBTTagCompound captureAndSanitizeTileNbt4 = ModTileCompat.captureAndSanitizeTileNbt(tileEntity3);
                     if (captureAndSanitizeTileNbt4 != null) {
                        captureAndSanitizeTileNbt4.setInteger("x", number62);
                        captureAndSanitizeTileNbt4.setInteger("y", number60);
                        captureAndSanitizeTileNbt4.setInteger("z", number61);
                        arrayList3.add(captureAndSanitizeTileNbt4);
                     }
                  }
               } else {
                  intArray2[number66] = 0;
               }
            }
         }
      }

      int max6 = Math.max(1, arrayList2.size());
      int max7 = Math.max(2, 32 - Integer.numberOfLeadingZeros(max6 - 1));
      int number68 = (int)(((long)number58 * max7 + 63L) / 64L);
      long[] longArray2 = new long[number68];
      long number69 = (1L << max7) - 1L;

      for (int number70 = 0; number70 < number58; number70++) {
         long number71 = intArray2[number70] & number69;
         long number72 = (long)number70 * max7;
         int number73 = (int)(number72 >>> 6);
         int number74 = (int)(number72 & 63L);
         longArray2[number73] |= number71 << number74;
         if (number74 + max7 > 64 && number73 + 1 < longArray2.length) {
            longArray2[number73 + 1] = longArray2[number73 + 1] | number71 >>> 64 - number74;
         }
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound9 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound9.putInt("Version", 6);
      nbtOutCompound9.putInt("SubVersion", 1);
      nbtOutCompound9.putInt("MinecraftDataVersion", 3465);
      long currentTimeMillis2 = System.currentTimeMillis();
      MultiFormatSaver.NbtOutCompound nbtOutCompound10 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound10.putString("Author", entityPlayer3 != null ? entityPlayer3.getCommandSenderName() : "ANSAutoBuilder");
      nbtOutCompound10.putString("Name", file5.getName());
      nbtOutCompound10.putString("Description", "Saved by ANS AutoBuilder (GTNH 2.9)");
      nbtOutCompound10.putInt("RegionCount", 1);
      nbtOutCompound10.putLong("TimeCreated", currentTimeMillis2);
      nbtOutCompound10.putLong("TimeModified", currentTimeMillis2);
      nbtOutCompound10.putInt("TotalBlocks", number59);
      nbtOutCompound10.putInt("TotalVolume", number58);
      MultiFormatSaver.NbtOutCompound nbtOutCompound11 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound11.putInt("x", number55);
      nbtOutCompound11.putInt("y", number56);
      nbtOutCompound11.putInt("z", number57);
      nbtOutCompound10.put("EnclosingSize", nbtOutCompound11);
      nbtOutCompound9.put("Metadata", nbtOutCompound10);
      MultiFormatSaver.NbtOutCompound nbtOutCompound12 = new MultiFormatSaver.NbtOutCompound();
      MultiFormatSaver.NbtOutCompound nbtOutCompound13 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound13.putInt("x", 0);
      nbtOutCompound13.putInt("y", 0);
      nbtOutCompound13.putInt("z", 0);
      nbtOutCompound12.put("Position", nbtOutCompound13);
      MultiFormatSaver.NbtOutCompound nbtOutCompound14 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound14.putInt("x", number55);
      nbtOutCompound14.putInt("y", number56);
      nbtOutCompound14.putInt("z", number57);
      nbtOutCompound12.put("Size", nbtOutCompound14);
      MultiFormatSaver.NbtOutList nbtOutList5 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number75 = 0; number75 < arrayList2.size(); number75++) {
         String[] split3 = ((String)arrayList2.get(number75)).split("\\|", 2);
         MultiFormatSaver.NbtOutCompound nbtOutCompound15 = new MultiFormatSaver.NbtOutCompound();
         nbtOutCompound15.putString("Name", split3[0]);
         int intValue2 = Integer.parseInt(split3[1]);
         if (intValue2 != 0) {
            MultiFormatSaver.NbtOutCompound nbtOutCompound16 = new MultiFormatSaver.NbtOutCompound();
            nbtOutCompound16.putString("meta", String.valueOf(intValue2));
            nbtOutCompound15.put("Properties", nbtOutCompound16);
         }

         nbtOutList5.add(nbtOutCompound15);
      }

      nbtOutCompound12.put("BlockStatePalette", nbtOutList5);
      nbtOutCompound12.putLongArray("BlockStates", longArray2);
      MultiFormatSaver.NbtOutList nbtOutList6 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number76 = 0; number76 < arrayList3.size(); number76++) {
         nbtOutList6.add(fromMcCompound((NBTTagCompound)arrayList3.get(number76)));
      }

      nbtOutCompound12.put("TileEntities", nbtOutList6);
      nbtOutCompound12.put("Entities", new MultiFormatSaver.NbtOutList((byte)10));
      nbtOutCompound12.put("PendingBlockTicks", new MultiFormatSaver.NbtOutList((byte)10));
      nbtOutCompound12.put("PendingFluidTicks", new MultiFormatSaver.NbtOutList((byte)10));
      MultiFormatSaver.NbtOutCompound nbtOutCompound17 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound17.put("Main", nbtOutCompound12);
      nbtOutCompound9.put("Regions", nbtOutCompound17);
      writeGzipNbt(file5, nbtOutCompound9);
   }

   private static void saveSpongeSchem(File file6, World world6, int number77, int number78, int number79, int number80, int number81, int number82) throws IOException {
      LinkedHashMap linkedHashMap4 = new LinkedHashMap();
      linkedHashMap4.put("minecraft:air", 0);
      ByteArrayOutputStream byteArrayOutputStream3 = new ByteArrayOutputStream(number80 * number81 * number82);
      MultiFormatSaver.NbtOutList nbtOutList7 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number83 = 0; number83 < number81; number83++) {
         for (int number84 = 0; number84 < number82; number84++) {
            for (int number85 = 0; number85 < number80; number85++) {
               int number86 = number77 + number85;
               int number87 = number78 + number83;
               int number88 = number79 + number84;
               Block block6 = world6.getBlock(number86, number87, number88);
               int number89;
               if (block6 != null && block6 != Blocks.air) {
                  int number90 = world6.getBlockMetadata(number86, number87, number88) & 15;
                  String blockName3 = getBlockName(block6);
                  String string4 = number90 == 0 ? blockName3 : blockName3 + "[meta=" + number90 + "]";
                  Integer get4 = (Integer)linkedHashMap4.get(string4);
                  if (get4 == null) {
                     number89 = linkedHashMap4.size();
                     linkedHashMap4.put(string4, number89);
                  } else {
                     number89 = get4;
                  }

                  TileEntity tileEntity4 = world6.getTileEntity(number86, number87, number88);
                  if (tileEntity4 != null) {
                     NBTTagCompound captureAndSanitizeTileNbt5 = ModTileCompat.captureAndSanitizeTileNbt(tileEntity4);
                     if (captureAndSanitizeTileNbt5 != null) {
                        MultiFormatSaver.NbtOutCompound fromMcCompound2 = fromMcCompound(captureAndSanitizeTileNbt5);
                        fromMcCompound2.putIntArray("Pos", new int[]{number85, number83, number84});
                        if (captureAndSanitizeTileNbt5.hasKey("id")) {
                           fromMcCompound2.putString("Id", captureAndSanitizeTileNbt5.getString("id"));
                        }

                        nbtOutList7.add(fromMcCompound2);
                     }
                  }
               } else {
                  number89 = 0;
               }

               int number91;
               for (number91 = number89; (number91 & -128) != 0; number91 >>>= 7) {
                  byteArrayOutputStream3.write(number91 & 127 | 128);
               }

               byteArrayOutputStream3.write(number91);
            }
         }
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound18 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound18.putInt("Version", 2);
      nbtOutCompound18.putInt("DataVersion", 3465);
      nbtOutCompound18.putShort("Width", (short)number80);
      nbtOutCompound18.putShort("Height", (short)number81);
      nbtOutCompound18.putShort("Length", (short)number82);
      nbtOutCompound18.putIntArray("Offset", new int[]{0, 0, 0});
      nbtOutCompound18.putInt("PaletteMax", linkedHashMap4.size());
      MultiFormatSaver.NbtOutCompound nbtOutCompound19 = new MultiFormatSaver.NbtOutCompound();

      for (Entry entry2 : (java.util.Set<Entry>)linkedHashMap4.entrySet()) {
         nbtOutCompound19.putInt((String)entry2.getKey(), (Integer)entry2.getValue());
      }

      nbtOutCompound18.put("Palette", nbtOutCompound19);
      nbtOutCompound18.putByteArray("BlockData", byteArrayOutputStream3.toByteArray());
      nbtOutCompound18.put("BlockEntities", nbtOutList7);
      writeGzipNbt(file6, nbtOutCompound18);
   }

   private static void saveVanillaNbt(File file7, World world7, int number92, int number93, int number94, int number95, int number96, int number97) throws IOException {
      LinkedHashMap linkedHashMap5 = new LinkedHashMap();
      ArrayList arrayList4 = new ArrayList();
      MultiFormatSaver.NbtOutList nbtOutList8 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number98 = 0; number98 < number96; number98++) {
         for (int number99 = 0; number99 < number97; number99++) {
            for (int number100 = 0; number100 < number95; number100++) {
               int number101 = number92 + number100;
               int number102 = number93 + number98;
               int number103 = number94 + number99;
               Block block7 = world7.getBlock(number101, number102, number103);
               if (block7 != null && block7 != Blocks.air) {
                  int number104 = world7.getBlockMetadata(number101, number102, number103) & 15;
                  String string5 = getBlockName(block7) + "|" + number104;
                  Integer get5 = (Integer)linkedHashMap5.get(string5);
                  if (get5 == null) {
                     get5 = arrayList4.size();
                     linkedHashMap5.put(string5, get5);
                     arrayList4.add(string5);
                  }

                  MultiFormatSaver.NbtOutCompound nbtOutCompound20 = new MultiFormatSaver.NbtOutCompound();
                  MultiFormatSaver.NbtOutList nbtOutList9 = new MultiFormatSaver.NbtOutList((byte)3);
                  nbtOutList9.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number100));
                  nbtOutList9.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number98));
                  nbtOutList9.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number99));
                  nbtOutCompound20.put("pos", nbtOutList9);
                  nbtOutCompound20.putInt("state", get5);
                  TileEntity tileEntity5 = world7.getTileEntity(number101, number102, number103);
                  if (tileEntity5 != null) {
                     NBTTagCompound captureAndSanitizeTileNbt6 = ModTileCompat.captureAndSanitizeTileNbt(tileEntity5);
                     if (captureAndSanitizeTileNbt6 != null) {
                        captureAndSanitizeTileNbt6.setInteger("x", number100);
                        captureAndSanitizeTileNbt6.setInteger("y", number98);
                        captureAndSanitizeTileNbt6.setInteger("z", number99);
                        nbtOutCompound20.put("nbt", fromMcCompound(captureAndSanitizeTileNbt6));
                     }
                  }

                  nbtOutList8.add(nbtOutCompound20);
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound nbtOutCompound21 = new MultiFormatSaver.NbtOutCompound();
      nbtOutCompound21.putInt("DataVersion", 3465);
      MultiFormatSaver.NbtOutList nbtOutList10 = new MultiFormatSaver.NbtOutList((byte)3);
      nbtOutList10.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number95));
      nbtOutList10.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number96));
      nbtOutList10.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, number97));
      nbtOutCompound21.put("size", nbtOutList10);
      MultiFormatSaver.NbtOutList nbtOutList11 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int number105 = 0; number105 < arrayList4.size(); number105++) {
         String[] split4 = ((String)arrayList4.get(number105)).split("\\|", 2);
         MultiFormatSaver.NbtOutCompound nbtOutCompound22 = new MultiFormatSaver.NbtOutCompound();
         nbtOutCompound22.putString("Name", split4[0]);
         int intValue3 = Integer.parseInt(split4[1]);
         if (intValue3 != 0) {
            MultiFormatSaver.NbtOutCompound nbtOutCompound23 = new MultiFormatSaver.NbtOutCompound();
            nbtOutCompound23.putString("meta", String.valueOf(intValue3));
            nbtOutCompound22.put("Properties", nbtOutCompound23);
         }

         nbtOutList11.add(nbtOutCompound22);
      }

      nbtOutCompound21.put("palette", nbtOutList11);
      nbtOutCompound21.put("blocks", nbtOutList8);
      nbtOutCompound21.put("entities", new MultiFormatSaver.NbtOutList((byte)10));
      writeGzipNbt(file7, nbtOutCompound21);
   }

   private static void writeGzipNbt(File file8, MultiFormatSaver.NbtOutCompound nbtOutCompound24) throws IOException {
      DataOutputStream dataOutputStream4 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(file8))));

      try {
         dataOutputStream4.writeByte(10);
         writeNbtString(dataOutputStream4, "");
         nbtOutCompound24.writePayload(dataOutputStream4);
      } finally {
         dataOutputStream4.close();
      }
   }

   private static void writeNbtString(DataOutputStream dataOutputStream5, String string6) throws IOException {
      byte[] bytes = string6.getBytes(UTF8);
      dataOutputStream5.writeShort(bytes.length);
      dataOutputStream5.write(bytes);
   }

   private static MultiFormatSaver.NbtOutCompound fromMcCompound(NBTTagCompound nBTTagCompound) {
      MultiFormatSaver.NbtOutCompound nbtOutCompound25 = new MultiFormatSaver.NbtOutCompound();

      for (String string7 : (java.util.Set<String>)nBTTagCompound.func_150296_c()) {
         NBTBase tag = nBTTagCompound.getTag(string7);
         MultiFormatSaver.NbtOutTag fromMcBase2 = fromMcBase(tag);
         if (fromMcBase2 != null) {
            nbtOutCompound25.put(string7, fromMcBase2);
         }
      }

      return nbtOutCompound25;
   }

   private static MultiFormatSaver.NbtOutTag fromMcBase(NBTBase nBTBase) {
      if (nBTBase == null) {
         return null;
      } else if (nBTBase instanceof NBTTagByte) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)1, ((NBTTagByte)nBTBase).func_150290_f());
      } else if (nBTBase instanceof NBTTagShort) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)2, ((NBTTagShort)nBTBase).func_150289_e());
      } else if (nBTBase instanceof NBTTagInt) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)3, ((NBTTagInt)nBTBase).func_150287_d());
      } else if (nBTBase instanceof NBTTagLong) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)4, ((NBTTagLong)nBTBase).func_150291_c());
      } else if (nBTBase instanceof NBTTagFloat) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)5, ((NBTTagFloat)nBTBase).func_150288_h());
      } else if (nBTBase instanceof NBTTagDouble) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)6, ((NBTTagDouble)nBTBase).func_150286_g());
      } else if (nBTBase instanceof NBTTagByteArray) {
         return new MultiFormatSaver.NbtOutByteArray(((NBTTagByteArray)nBTBase).func_150292_c());
      } else if (nBTBase instanceof NBTTagString) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)8, ((NBTTagString)nBTBase).func_150285_a_());
      } else if (nBTBase instanceof NBTTagIntArray) {
         return new MultiFormatSaver.NbtOutIntArray(((NBTTagIntArray)nBTBase).func_150302_c());
      } else if (nBTBase instanceof NBTTagCompound) {
         return fromMcCompound((NBTTagCompound)nBTBase);
      } else if (nBTBase instanceof NBTTagList) {
         NBTTagList nBTTagList = (NBTTagList)nBTBase;
         byte func_150303_d2 = (byte)nBTTagList.func_150303_d();
         MultiFormatSaver.NbtOutList nbtOutList12 = new MultiFormatSaver.NbtOutList(func_150303_d2 == 0 ? 10 : func_150303_d2);
         if (func_150303_d2 == 10) {
            for (int number106 = 0; number106 < nBTTagList.tagCount(); number106++) {
               nbtOutList12.add(fromMcCompound(nBTTagList.getCompoundTagAt(number106)));
            }
         } else if (func_150303_d2 == 8) {
            for (int number107 = 0; number107 < nBTTagList.tagCount(); number107++) {
               nbtOutList12.add(new MultiFormatSaver.NbtOutPrimitive((byte)8, nBTTagList.getStringTagAt(number107)));
            }
         } else if (func_150303_d2 == 3) {
            int[] intArray3 = new int[nBTTagList.tagCount()];

            for (int number108 = 0; number108 < nBTTagList.tagCount(); number108++) {
               String stringTagAt = nBTTagList.getStringTagAt(number108);

               try {
                  intArray3[number108] = Integer.parseInt(stringTagAt);
               } catch (Throwable throwable2) {
               }

               nbtOutList12.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, intArray3[number108]));
            }
         } else if (func_150303_d2 == 6) {
            for (int number109 = 0; number109 < nBTTagList.tagCount(); number109++) {
               nbtOutList12.add(new MultiFormatSaver.NbtOutPrimitive((byte)6, nBTTagList.func_150309_d(number109)));
            }
         } else if (func_150303_d2 == 5) {
            for (int number110 = 0; number110 < nBTTagList.tagCount(); number110++) {
               nbtOutList12.add(new MultiFormatSaver.NbtOutPrimitive((byte)5, nBTTagList.func_150308_e(number110)));
            }
         }

         return nbtOutList12;
      } else {
         return null;
      }
   }

   public static enum Format {
      SCHEMATIC(".schematic", "§d.schematic"),
      LITEMATIC(".litematic", "§b.litematic"),
      SCHEM(".schem", "§a.schem"),
      NBT(".nbt", "§e.nbt"),
      BP(".bp", "§6.bp");

      public final String ext;
      public final String label;

      private Format(String nullxx, String nullxxx) {
         this.ext = nullxx;
         this.label = nullxxx;
      }

      public MultiFormatSaver.Format next() {
         MultiFormatSaver.Format[] values2 = values();
         return values2[(this.ordinal() + 1) % values2.length];
      }
   }

   private static class NbtOutByteArray implements MultiFormatSaver.NbtOutTag {
      final byte[] val;

      NbtOutByteArray(byte[] numberArray) {
         this.val = numberArray;
      }

      @Override
      public byte getId() {
         return 7;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream6) throws IOException {
         dataOutputStream6.writeInt(this.val.length);
         dataOutputStream6.write(this.val);
      }
   }

   private static class NbtOutCompound implements MultiFormatSaver.NbtOutTag {
      final Map<String, MultiFormatSaver.NbtOutTag> tags = new LinkedHashMap<>();

      private NbtOutCompound() {
      }

      void put(String string8, MultiFormatSaver.NbtOutTag nbtOutTag) {
         this.tags.put(string8, nbtOutTag);
      }

      void putShort(String string9, short number111) {
         this.tags.put(string9, new MultiFormatSaver.NbtOutPrimitive((byte)2, number111));
      }

      void putInt(String string10, int number112) {
         this.tags.put(string10, new MultiFormatSaver.NbtOutPrimitive((byte)3, number112));
      }

      void putLong(String string11, long number113) {
         this.tags.put(string11, new MultiFormatSaver.NbtOutPrimitive((byte)4, number113));
      }

      void putString(String string12, String string13) {
         this.tags.put(string12, new MultiFormatSaver.NbtOutPrimitive((byte)8, string13 != null ? string13 : ""));
      }

      void putByteArray(String string14, byte[] numberArray2) {
         this.tags.put(string14, new MultiFormatSaver.NbtOutByteArray(numberArray2));
      }

      void putIntArray(String string15, int[] numberArray3) {
         this.tags.put(string15, new MultiFormatSaver.NbtOutIntArray(numberArray3));
      }

      void putLongArray(String string16, long[] numberArray4) {
         this.tags.put(string16, new MultiFormatSaver.NbtOutLongArray(numberArray4));
      }

      @Override
      public byte getId() {
         return 10;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream7) throws IOException {
         for (Entry entry3 : this.tags.entrySet()) {
            dataOutputStream7.writeByte(((MultiFormatSaver.NbtOutTag)entry3.getValue()).getId());
            MultiFormatSaver.writeNbtString(dataOutputStream7, (String)entry3.getKey());
            ((MultiFormatSaver.NbtOutTag)entry3.getValue()).writePayload(dataOutputStream7);
         }

         dataOutputStream7.writeByte(0);
      }
   }

   private static class NbtOutIntArray implements MultiFormatSaver.NbtOutTag {
      final int[] val;

      NbtOutIntArray(int[] numberArray5) {
         this.val = numberArray5;
      }

      @Override
      public byte getId() {
         return 11;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream8) throws IOException {
         dataOutputStream8.writeInt(this.val.length);

         for (int number114 = 0; number114 < this.val.length; number114++) {
            dataOutputStream8.writeInt(this.val[number114]);
         }
      }
   }

   private static class NbtOutList implements MultiFormatSaver.NbtOutTag {
      final byte elemType;
      final List<MultiFormatSaver.NbtOutTag> items = new ArrayList<>();

      NbtOutList(byte number115) {
         this.elemType = number115;
      }

      void add(MultiFormatSaver.NbtOutTag nbtOutTag2) {
         this.items.add(nbtOutTag2);
      }

      @Override
      public byte getId() {
         return 9;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream9) throws IOException {
         dataOutputStream9.writeByte(this.items.isEmpty() ? 0 : this.elemType);
         dataOutputStream9.writeInt(this.items.size());

         for (int number116 = 0; number116 < this.items.size(); number116++) {
            this.items.get(number116).writePayload(dataOutputStream9);
         }
      }
   }

   private static class NbtOutLongArray implements MultiFormatSaver.NbtOutTag {
      final long[] val;

      NbtOutLongArray(long[] numberArray6) {
         this.val = numberArray6;
      }

      @Override
      public byte getId() {
         return 12;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream10) throws IOException {
         dataOutputStream10.writeInt(this.val.length);

         for (int number117 = 0; number117 < this.val.length; number117++) {
            dataOutputStream10.writeLong(this.val[number117]);
         }
      }
   }

   private static class NbtOutPrimitive implements MultiFormatSaver.NbtOutTag {
      final byte id;
      final Object val;

      NbtOutPrimitive(byte number118, Object object) {
         this.id = number118;
         this.val = object;
      }

      @Override
      public byte getId() {
         return this.id;
      }

      @Override
      public void writePayload(DataOutputStream dataOutputStream11) throws IOException {
         switch (this.id) {
            case 1:
               dataOutputStream11.writeByte((Byte)this.val);
               break;
            case 2:
               dataOutputStream11.writeShort((Short)this.val);
               break;
            case 3:
               dataOutputStream11.writeInt((Integer)this.val);
               break;
            case 4:
               dataOutputStream11.writeLong((Long)this.val);
               break;
            case 5:
               dataOutputStream11.writeFloat((Float)this.val);
               break;
            case 6:
               dataOutputStream11.writeDouble((Double)this.val);
            case 7:
            default:
               break;
            case 8:
               MultiFormatSaver.writeNbtString(dataOutputStream11, (String)this.val);
         }
      }
   }

   private interface NbtOutTag {
      byte getId();

      void writePayload(DataOutputStream dataOutputStream12) throws IOException;
   }
}
