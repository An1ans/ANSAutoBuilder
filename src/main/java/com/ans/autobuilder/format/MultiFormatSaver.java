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

   public static boolean save(EntityPlayer var0, File var1, String var2, MultiFormatSaver.Format var3, World var4, Vector3i var5, Vector3i var6) {
      if (var4 != null && var5 != null && var6 != null && var1 != null) {
         if (!var1.exists()) {
            var1.mkdirs();
         }

         int var7 = Math.min(var5.x, var6.x);
         int var8 = Math.min(var5.y, var6.y);
         int var9 = Math.min(var5.z, var6.z);
         int var10 = Math.max(var5.x, var6.x);
         int var11 = Math.max(var5.y, var6.y);
         int var12 = Math.max(var5.z, var6.z);
         int var13 = var10 - var7 + 1;
         int var14 = var11 - var8 + 1;
         int var15 = var12 - var9 + 1;
         if (var13 > 0 && var14 > 0 && var15 > 0) {
            File var16 = new File(var1, var2);

            try {
               if (var3 == MultiFormatSaver.Format.SCHEMATIC) {
                  saveSchematic16(var16, var4, var7, var8, var9, var13, var14, var15);
               } else if (var3 == MultiFormatSaver.Format.LITEMATIC) {
                  saveLitematic(var0, var16, var4, var7, var8, var9, var13, var14, var15);
               } else if (var3 == MultiFormatSaver.Format.SCHEM) {
                  saveSpongeSchem(var16, var4, var7, var8, var9, var13, var14, var15);
               } else if (var3 == MultiFormatSaver.Format.NBT) {
                  saveVanillaNbt(var16, var4, var7, var8, var9, var13, var14, var15);
               } else if (var3 == MultiFormatSaver.Format.BP) {
                  saveAxiomBp(var0, var16, var4, var7, var8, var9, var13, var14, var15);
               }

               return true;
            } catch (Throwable var18) {
               FMLLog.warning("[ANSAutoBuilder] Save failed: %s", new Object[]{var18.toString()});
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void saveSchematic16(File var0, World var1, int var2, int var3, int var4, int var5, int var6, int var7) throws IOException {
      int var8 = var5 * var6 * var7;
      byte[] var9 = new byte[var8];
      byte[] var10 = new byte[var8];
      byte[] var11 = new byte[var8 + 1 >> 1];
      byte[] var12 = new byte[var8];
      boolean var13 = false;
      boolean var14 = false;
      LinkedHashMap var15 = new LinkedHashMap();
      MultiFormatSaver.NbtOutList var16 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var17 = 0; var17 < var6; var17++) {
         for (int var18 = 0; var18 < var7; var18++) {
            for (int var19 = 0; var19 < var5; var19++) {
               int var20 = var2 + var19;
               int var21 = var3 + var17;
               int var22 = var4 + var18;
               Block var23 = var1.func_147439_a(var20, var21, var22);
               int var24 = (var17 * var7 + var18) * var5 + var19;
               if (var23 != null && var23 != Blocks.field_150350_a) {
                  int var25 = Block.func_149682_b(var23) & 65535;
                  int var26 = var1.func_72805_g(var20, var21, var22) & 15;
                  String var27 = getBlockName(var23);
                  var15.put(var27, var25);
                  var9[var24] = (byte)(var25 & 0xFF);
                  var10[var24] = (byte)var26;
                  int var28 = var25 >> 8 & 15;
                  if (var28 != 0) {
                     var13 = true;
                     if ((var24 & 1) == 0) {
                        var11[var24 >> 1] = (byte)(var11[var24 >> 1] | (byte)(var28 << 4));
                     } else {
                        var11[var24 >> 1] = (byte)(var11[var24 >> 1] | (byte)var28);
                     }
                  }

                  int var29 = var25 >> 8 & 0xFF;
                  var12[var24] = (byte)var29;
                  if (var25 > 4095) {
                     var14 = true;
                  }

                  TileEntity var30 = var1.func_147438_o(var20, var21, var22);
                  if (var30 != null) {
                     NBTTagCompound var31 = ModTileCompat.captureAndSanitizeTileNbt(var30);
                     if (var31 != null) {
                        var31.func_74768_a("x", var19);
                        var31.func_74768_a("y", var17);
                        var31.func_74768_a("z", var18);
                        var16.add(fromMcCompound(var31));
                     }
                  }
               } else {
                  var9[var24] = 0;
                  var10[var24] = 0;
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound var32 = new MultiFormatSaver.NbtOutCompound();
      var32.putString("Materials", "Alpha");
      var32.putShort("Width", (short)var5);
      var32.putShort("Height", (short)var6);
      var32.putShort("Length", (short)var7);
      var32.putByteArray("Blocks", var9);
      var32.putByteArray("Data", var10);
      if (var13 || var14) {
         var32.putByteArray("AddBlocks", var11);
      }

      if (var14) {
         var32.putString("SchematicaBlockIdEncoding", "unsigned16");
         var32.putByteArray("Add", var12);
      }

      MultiFormatSaver.NbtOutCompound var33 = new MultiFormatSaver.NbtOutCompound();

      for (Entry var35 : var15.entrySet()) {
         var33.putShort((String)var35.getKey(), ((Integer)var35.getValue()).shortValue());
      }

      var32.put("SchematicaMapping", var33);
      var32.put("TileEntities", var16);
      var32.put("Entities", new MultiFormatSaver.NbtOutList((byte)10));
      writeGzipNbt(var0, var32);
   }

   private static void saveAxiomBp(EntityPlayer var0, File var1, World var2, int var3, int var4, int var5, int var6, int var7, int var8) throws IOException {
      int var9 = var6 + 15 >> 4;
      int var10 = var7 + 15 >> 4;
      int var11 = var8 + 15 >> 4;
      MultiFormatSaver.NbtOutList var12 = new MultiFormatSaver.NbtOutList((byte)10);
      MultiFormatSaver.NbtOutList var13 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var14 = 0; var14 < var10; var14++) {
         for (int var15 = 0; var15 < var11; var15++) {
            for (int var16 = 0; var16 < var9; var16++) {
               LinkedHashMap var17 = new LinkedHashMap();
               ArrayList var18 = new ArrayList();
               var17.put("minecraft:air|0", 0);
               var18.add("minecraft:air|0");
               int[] var19 = new int[4096];
               boolean var20 = false;

               for (int var21 = 0; var21 < 16; var21++) {
                  int var22 = (var14 << 4) + var21;
                  if (var22 < var7) {
                     for (int var23 = 0; var23 < 16; var23++) {
                        int var24 = (var15 << 4) + var23;
                        if (var24 < var8) {
                           for (int var25 = 0; var25 < 16; var25++) {
                              int var26 = (var16 << 4) + var25;
                              if (var26 < var6) {
                                 int var27 = var3 + var26;
                                 int var28 = var4 + var22;
                                 int var29 = var5 + var24;
                                 Block var30 = var2.func_147439_a(var27, var28, var29);
                                 if (var30 != null && var30 != Blocks.field_150350_a) {
                                    var20 = true;
                                    int var31 = var2.func_72805_g(var27, var28, var29) & 15;
                                    String var32 = getBlockName(var30) + "|" + var31;
                                    Integer var33 = (Integer)var17.get(var32);
                                    if (var33 == null) {
                                       var33 = var18.size();
                                       var17.put(var32, var33);
                                       var18.add(var32);
                                    }

                                    int var34 = var21 << 8 | var23 << 4 | var25;
                                    var19[var34] = var33;
                                    TileEntity var35 = var2.func_147438_o(var27, var28, var29);
                                    if (var35 != null) {
                                       NBTTagCompound var36 = ModTileCompat.captureAndSanitizeTileNbt(var35);
                                       if (var36 != null) {
                                          var36.func_74768_a("x", var26);
                                          var36.func_74768_a("y", var22);
                                          var36.func_74768_a("z", var24);
                                          var13.add(fromMcCompound(var36));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var20) {
                  int var47 = var18.size();
                  int var49 = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, var47 - 1)));
                  int var51 = 64 / var49;
                  int var52 = (4096 + var51 - 1) / var51;
                  long[] var53 = new long[var52];
                  long var54 = (1L << var49) - 1L;

                  for (int var55 = 0; var55 < 4096; var55++) {
                     int var57 = var55 / var51;
                     int var60 = var55 % var51 * var49;
                     var53[var57] |= (var19[var55] & var54) << var60;
                  }

                  MultiFormatSaver.NbtOutList var56 = new MultiFormatSaver.NbtOutList((byte)10);

                  for (int var58 = 0; var58 < var18.size(); var58++) {
                     String[] var61 = ((String)var18.get(var58)).split("\\|", 2);
                     MultiFormatSaver.NbtOutCompound var63 = new MultiFormatSaver.NbtOutCompound();
                     var63.putString("Name", var61[0]);
                     int var64 = Integer.parseInt(var61[1]);
                     if (var64 != 0) {
                        MultiFormatSaver.NbtOutCompound var65 = new MultiFormatSaver.NbtOutCompound();
                        var65.putString("meta", String.valueOf(var64));
                        var63.put("Properties", var65);
                     }

                     var56.add(var63);
                  }

                  MultiFormatSaver.NbtOutCompound var59 = new MultiFormatSaver.NbtOutCompound();
                  var59.put("palette", var56);
                  var59.putLongArray("data", var53);
                  MultiFormatSaver.NbtOutCompound var62 = new MultiFormatSaver.NbtOutCompound();
                  var62.putInt("X", var16);
                  var62.putInt("Y", var14);
                  var62.putInt("Z", var15);
                  var62.put("BlockStates", var59);
                  var12.add(var62);
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound var40 = new MultiFormatSaver.NbtOutCompound();
      var40.put("BlockRegion", var12);
      var40.put("TileEntities", var13);
      ByteArrayOutputStream var41 = new ByteArrayOutputStream();
      DataOutputStream var42 = new DataOutputStream(new GZIPOutputStream(var41));
      var42.writeByte(10);
      writeNbtString(var42, "");
      var40.writePayload(var42);
      var42.close();
      byte[] var43 = var41.toByteArray();
      MultiFormatSaver.NbtOutCompound var44 = new MultiFormatSaver.NbtOutCompound();
      var44.putString("Name", var1.getName());
      var44.putString("Author", var0 != null ? var0.func_70005_c_() : "ANSAutoBuilder");
      ByteArrayOutputStream var45 = new ByteArrayOutputStream();
      DataOutputStream var46 = new DataOutputStream(var45);
      var46.writeByte(10);
      writeNbtString(var46, "");
      var44.writePayload(var46);
      var46.close();
      byte[] var48 = var45.toByteArray();
      DataOutputStream var50 = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(var1)));

      try {
         var50.writeInt(182827830);
         var50.writeInt(var48.length);
         var50.write(var48);
         var50.writeInt(0);
         var50.writeInt(var43.length);
         var50.write(var43);
      } finally {
         var50.close();
      }
   }

   private static String getBlockName(Block var0) {
      if (var0 != null && var0 != Blocks.field_150350_a) {
         String var1 = Block.field_149771_c.func_148750_c(var0);
         return var1 != null && !var1.isEmpty() ? var1 : "minecraft:air";
      } else {
         return "minecraft:air";
      }
   }

   private static void saveLitematic(EntityPlayer var0, File var1, World var2, int var3, int var4, int var5, int var6, int var7, int var8) throws IOException {
      LinkedHashMap var9 = new LinkedHashMap();
      ArrayList var10 = new ArrayList();
      var9.put("minecraft:air|0", 0);
      var10.add("minecraft:air|0");
      int var11 = var6 * var7 * var8;
      int[] var12 = new int[var11];
      int var13 = 0;
      ArrayList var14 = new ArrayList();

      for (int var15 = 0; var15 < var7; var15++) {
         for (int var16 = 0; var16 < var8; var16++) {
            for (int var17 = 0; var17 < var6; var17++) {
               int var18 = var3 + var17;
               int var19 = var4 + var15;
               int var20 = var5 + var16;
               Block var21 = var2.func_147439_a(var18, var19, var20);
               int var22 = (var15 * var8 + var16) * var6 + var17;
               if (var21 != null && var21 != Blocks.field_150350_a) {
                  int var23 = var2.func_72805_g(var18, var19, var20) & 15;
                  String var24 = getBlockName(var21);
                  String var25 = var24 + "|" + var23;
                  Integer var26 = (Integer)var9.get(var25);
                  if (var26 == null) {
                     var26 = var10.size();
                     var9.put(var25, var26);
                     var10.add(var25);
                  }

                  var12[var22] = var26;
                  var13++;
                  TileEntity var27 = var2.func_147438_o(var18, var19, var20);
                  if (var27 != null) {
                     NBTTagCompound var28 = ModTileCompat.captureAndSanitizeTileNbt(var27);
                     if (var28 != null) {
                        var28.func_74768_a("x", var17);
                        var28.func_74768_a("y", var15);
                        var28.func_74768_a("z", var16);
                        var14.add(var28);
                     }
                  }
               } else {
                  var12[var22] = 0;
               }
            }
         }
      }

      int var35 = Math.max(1, var10.size());
      int var36 = Math.max(2, 32 - Integer.numberOfLeadingZeros(var35 - 1));
      int var37 = (int)(((long)var11 * var36 + 63L) / 64L);
      long[] var38 = new long[var37];
      long var39 = (1L << var36) - 1L;

      for (int var40 = 0; var40 < var11; var40++) {
         long var42 = var12[var40] & var39;
         long var44 = (long)var40 * var36;
         int var47 = (int)(var44 >>> 6);
         int var49 = (int)(var44 & 63L);
         var38[var47] |= var42 << var49;
         if (var49 + var36 > 64 && var47 + 1 < var38.length) {
            var38[var47 + 1] = var38[var47 + 1] | var42 >>> 64 - var49;
         }
      }

      MultiFormatSaver.NbtOutCompound var41 = new MultiFormatSaver.NbtOutCompound();
      var41.putInt("Version", 6);
      var41.putInt("SubVersion", 1);
      var41.putInt("MinecraftDataVersion", 3465);
      long var43 = System.currentTimeMillis();
      MultiFormatSaver.NbtOutCompound var45 = new MultiFormatSaver.NbtOutCompound();
      var45.putString("Author", var0 != null ? var0.func_70005_c_() : "ANSAutoBuilder");
      var45.putString("Name", var1.getName());
      var45.putString("Description", "Saved by ANS AutoBuilder (GTNH 2.9)");
      var45.putInt("RegionCount", 1);
      var45.putLong("TimeCreated", var43);
      var45.putLong("TimeModified", var43);
      var45.putInt("TotalBlocks", var13);
      var45.putInt("TotalVolume", var11);
      MultiFormatSaver.NbtOutCompound var46 = new MultiFormatSaver.NbtOutCompound();
      var46.putInt("x", var6);
      var46.putInt("y", var7);
      var46.putInt("z", var8);
      var45.put("EnclosingSize", var46);
      var41.put("Metadata", var45);
      MultiFormatSaver.NbtOutCompound var48 = new MultiFormatSaver.NbtOutCompound();
      MultiFormatSaver.NbtOutCompound var50 = new MultiFormatSaver.NbtOutCompound();
      var50.putInt("x", 0);
      var50.putInt("y", 0);
      var50.putInt("z", 0);
      var48.put("Position", var50);
      MultiFormatSaver.NbtOutCompound var51 = new MultiFormatSaver.NbtOutCompound();
      var51.putInt("x", var6);
      var51.putInt("y", var7);
      var51.putInt("z", var8);
      var48.put("Size", var51);
      MultiFormatSaver.NbtOutList var29 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var30 = 0; var30 < var10.size(); var30++) {
         String[] var31 = ((String)var10.get(var30)).split("\\|", 2);
         MultiFormatSaver.NbtOutCompound var32 = new MultiFormatSaver.NbtOutCompound();
         var32.putString("Name", var31[0]);
         int var33 = Integer.parseInt(var31[1]);
         if (var33 != 0) {
            MultiFormatSaver.NbtOutCompound var34 = new MultiFormatSaver.NbtOutCompound();
            var34.putString("meta", String.valueOf(var33));
            var32.put("Properties", var34);
         }

         var29.add(var32);
      }

      var48.put("BlockStatePalette", var29);
      var48.putLongArray("BlockStates", var38);
      MultiFormatSaver.NbtOutList var52 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var53 = 0; var53 < var14.size(); var53++) {
         var52.add(fromMcCompound((NBTTagCompound)var14.get(var53)));
      }

      var48.put("TileEntities", var52);
      var48.put("Entities", new MultiFormatSaver.NbtOutList((byte)10));
      var48.put("PendingBlockTicks", new MultiFormatSaver.NbtOutList((byte)10));
      var48.put("PendingFluidTicks", new MultiFormatSaver.NbtOutList((byte)10));
      MultiFormatSaver.NbtOutCompound var54 = new MultiFormatSaver.NbtOutCompound();
      var54.put("Main", var48);
      var41.put("Regions", var54);
      writeGzipNbt(var1, var41);
   }

   private static void saveSpongeSchem(File var0, World var1, int var2, int var3, int var4, int var5, int var6, int var7) throws IOException {
      LinkedHashMap var8 = new LinkedHashMap();
      var8.put("minecraft:air", 0);
      ByteArrayOutputStream var9 = new ByteArrayOutputStream(var5 * var6 * var7);
      MultiFormatSaver.NbtOutList var10 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var11 = 0; var11 < var6; var11++) {
         for (int var12 = 0; var12 < var7; var12++) {
            for (int var13 = 0; var13 < var5; var13++) {
               int var14 = var2 + var13;
               int var15 = var3 + var11;
               int var16 = var4 + var12;
               Block var17 = var1.func_147439_a(var14, var15, var16);
               int var18;
               if (var17 != null && var17 != Blocks.field_150350_a) {
                  int var19 = var1.func_72805_g(var14, var15, var16) & 15;
                  String var20 = getBlockName(var17);
                  String var21 = var19 == 0 ? var20 : var20 + "[meta=" + var19 + "]";
                  Integer var22 = (Integer)var8.get(var21);
                  if (var22 == null) {
                     var18 = var8.size();
                     var8.put(var21, var18);
                  } else {
                     var18 = var22;
                  }

                  TileEntity var23 = var1.func_147438_o(var14, var15, var16);
                  if (var23 != null) {
                     NBTTagCompound var24 = ModTileCompat.captureAndSanitizeTileNbt(var23);
                     if (var24 != null) {
                        MultiFormatSaver.NbtOutCompound var25 = fromMcCompound(var24);
                        var25.putIntArray("Pos", new int[]{var13, var11, var12});
                        if (var24.func_74764_b("id")) {
                           var25.putString("Id", var24.func_74779_i("id"));
                        }

                        var10.add(var25);
                     }
                  }
               } else {
                  var18 = 0;
               }

               int var30;
               for (var30 = var18; (var30 & -128) != 0; var30 >>>= 7) {
                  var9.write(var30 & 127 | 128);
               }

               var9.write(var30);
            }
         }
      }

      MultiFormatSaver.NbtOutCompound var26 = new MultiFormatSaver.NbtOutCompound();
      var26.putInt("Version", 2);
      var26.putInt("DataVersion", 3465);
      var26.putShort("Width", (short)var5);
      var26.putShort("Height", (short)var6);
      var26.putShort("Length", (short)var7);
      var26.putIntArray("Offset", new int[]{0, 0, 0});
      var26.putInt("PaletteMax", var8.size());
      MultiFormatSaver.NbtOutCompound var27 = new MultiFormatSaver.NbtOutCompound();

      for (Entry var29 : var8.entrySet()) {
         var27.putInt((String)var29.getKey(), (Integer)var29.getValue());
      }

      var26.put("Palette", var27);
      var26.putByteArray("BlockData", var9.toByteArray());
      var26.put("BlockEntities", var10);
      writeGzipNbt(var0, var26);
   }

   private static void saveVanillaNbt(File var0, World var1, int var2, int var3, int var4, int var5, int var6, int var7) throws IOException {
      LinkedHashMap var8 = new LinkedHashMap();
      ArrayList var9 = new ArrayList();
      MultiFormatSaver.NbtOutList var10 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var11 = 0; var11 < var6; var11++) {
         for (int var12 = 0; var12 < var7; var12++) {
            for (int var13 = 0; var13 < var5; var13++) {
               int var14 = var2 + var13;
               int var15 = var3 + var11;
               int var16 = var4 + var12;
               Block var17 = var1.func_147439_a(var14, var15, var16);
               if (var17 != null && var17 != Blocks.field_150350_a) {
                  int var18 = var1.func_72805_g(var14, var15, var16) & 15;
                  String var19 = getBlockName(var17) + "|" + var18;
                  Integer var20 = (Integer)var8.get(var19);
                  if (var20 == null) {
                     var20 = var9.size();
                     var8.put(var19, var20);
                     var9.add(var19);
                  }

                  MultiFormatSaver.NbtOutCompound var21 = new MultiFormatSaver.NbtOutCompound();
                  MultiFormatSaver.NbtOutList var22 = new MultiFormatSaver.NbtOutList((byte)3);
                  var22.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var13));
                  var22.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var11));
                  var22.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var12));
                  var21.put("pos", var22);
                  var21.putInt("state", var20);
                  TileEntity var23 = var1.func_147438_o(var14, var15, var16);
                  if (var23 != null) {
                     NBTTagCompound var24 = ModTileCompat.captureAndSanitizeTileNbt(var23);
                     if (var24 != null) {
                        var24.func_74768_a("x", var13);
                        var24.func_74768_a("y", var11);
                        var24.func_74768_a("z", var12);
                        var21.put("nbt", fromMcCompound(var24));
                     }
                  }

                  var10.add(var21);
               }
            }
         }
      }

      MultiFormatSaver.NbtOutCompound var25 = new MultiFormatSaver.NbtOutCompound();
      var25.putInt("DataVersion", 3465);
      MultiFormatSaver.NbtOutList var26 = new MultiFormatSaver.NbtOutList((byte)3);
      var26.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var5));
      var26.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var6));
      var26.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var7));
      var25.put("size", var26);
      MultiFormatSaver.NbtOutList var27 = new MultiFormatSaver.NbtOutList((byte)10);

      for (int var28 = 0; var28 < var9.size(); var28++) {
         String[] var29 = ((String)var9.get(var28)).split("\\|", 2);
         MultiFormatSaver.NbtOutCompound var30 = new MultiFormatSaver.NbtOutCompound();
         var30.putString("Name", var29[0]);
         int var31 = Integer.parseInt(var29[1]);
         if (var31 != 0) {
            MultiFormatSaver.NbtOutCompound var32 = new MultiFormatSaver.NbtOutCompound();
            var32.putString("meta", String.valueOf(var31));
            var30.put("Properties", var32);
         }

         var27.add(var30);
      }

      var25.put("palette", var27);
      var25.put("blocks", var10);
      var25.put("entities", new MultiFormatSaver.NbtOutList((byte)10));
      writeGzipNbt(var0, var25);
   }

   private static void writeGzipNbt(File var0, MultiFormatSaver.NbtOutCompound var1) throws IOException {
      DataOutputStream var2 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(var0))));

      try {
         var2.writeByte(10);
         writeNbtString(var2, "");
         var1.writePayload(var2);
      } finally {
         var2.close();
      }
   }

   private static void writeNbtString(DataOutputStream var0, String var1) throws IOException {
      byte[] var2 = var1.getBytes(UTF8);
      var0.writeShort(var2.length);
      var0.write(var2);
   }

   private static MultiFormatSaver.NbtOutCompound fromMcCompound(NBTTagCompound var0) {
      MultiFormatSaver.NbtOutCompound var1 = new MultiFormatSaver.NbtOutCompound();

      for (String var4 : var0.func_150296_c()) {
         NBTBase var5 = var0.func_74781_a(var4);
         MultiFormatSaver.NbtOutTag var6 = fromMcBase(var5);
         if (var6 != null) {
            var1.put(var4, var6);
         }
      }

      return var1;
   }

   private static MultiFormatSaver.NbtOutTag fromMcBase(NBTBase var0) {
      if (var0 == null) {
         return null;
      } else if (var0 instanceof NBTTagByte) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)1, ((NBTTagByte)var0).func_150290_f());
      } else if (var0 instanceof NBTTagShort) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)2, ((NBTTagShort)var0).func_150289_e());
      } else if (var0 instanceof NBTTagInt) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)3, ((NBTTagInt)var0).func_150287_d());
      } else if (var0 instanceof NBTTagLong) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)4, ((NBTTagLong)var0).func_150291_c());
      } else if (var0 instanceof NBTTagFloat) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)5, ((NBTTagFloat)var0).func_150288_h());
      } else if (var0 instanceof NBTTagDouble) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)6, ((NBTTagDouble)var0).func_150286_g());
      } else if (var0 instanceof NBTTagByteArray) {
         return new MultiFormatSaver.NbtOutByteArray(((NBTTagByteArray)var0).func_150292_c());
      } else if (var0 instanceof NBTTagString) {
         return new MultiFormatSaver.NbtOutPrimitive((byte)8, ((NBTTagString)var0).func_150285_a_());
      } else if (var0 instanceof NBTTagIntArray) {
         return new MultiFormatSaver.NbtOutIntArray(((NBTTagIntArray)var0).func_150302_c());
      } else if (var0 instanceof NBTTagCompound) {
         return fromMcCompound((NBTTagCompound)var0);
      } else if (var0 instanceof NBTTagList) {
         NBTTagList var1 = (NBTTagList)var0;
         byte var2 = (byte)var1.func_150303_d();
         MultiFormatSaver.NbtOutList var3 = new MultiFormatSaver.NbtOutList(var2 == 0 ? 10 : var2);
         if (var2 == 10) {
            for (int var4 = 0; var4 < var1.func_74745_c(); var4++) {
               var3.add(fromMcCompound(var1.func_150305_b(var4)));
            }
         } else if (var2 == 8) {
            for (int var9 = 0; var9 < var1.func_74745_c(); var9++) {
               var3.add(new MultiFormatSaver.NbtOutPrimitive((byte)8, var1.func_150307_f(var9)));
            }
         } else if (var2 == 3) {
            int[] var10 = new int[var1.func_74745_c()];

            for (int var5 = 0; var5 < var1.func_74745_c(); var5++) {
               String var6 = var1.func_150307_f(var5);

               try {
                  var10[var5] = Integer.parseInt(var6);
               } catch (Throwable var8) {
               }

               var3.add(new MultiFormatSaver.NbtOutPrimitive((byte)3, var10[var5]));
            }
         } else if (var2 == 6) {
            for (int var11 = 0; var11 < var1.func_74745_c(); var11++) {
               var3.add(new MultiFormatSaver.NbtOutPrimitive((byte)6, var1.func_150309_d(var11)));
            }
         } else if (var2 == 5) {
            for (int var12 = 0; var12 < var1.func_74745_c(); var12++) {
               var3.add(new MultiFormatSaver.NbtOutPrimitive((byte)5, var1.func_150308_e(var12)));
            }
         }

         return var3;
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
         MultiFormatSaver.Format[] var1 = values();
         return var1[(this.ordinal() + 1) % var1.length];
      }
   }

   private static class NbtOutByteArray implements MultiFormatSaver.NbtOutTag {
      final byte[] val;

      NbtOutByteArray(byte[] var1) {
         this.val = var1;
      }

      @Override
      public byte getId() {
         return 7;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         var1.writeInt(this.val.length);
         var1.write(this.val);
      }
   }

   private static class NbtOutCompound implements MultiFormatSaver.NbtOutTag {
      final Map<String, MultiFormatSaver.NbtOutTag> tags = new LinkedHashMap<>();

      private NbtOutCompound() {
      }

      void put(String var1, MultiFormatSaver.NbtOutTag var2) {
         this.tags.put(var1, var2);
      }

      void putShort(String var1, short var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutPrimitive((byte)2, var2));
      }

      void putInt(String var1, int var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutPrimitive((byte)3, var2));
      }

      void putLong(String var1, long var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutPrimitive((byte)4, var2));
      }

      void putString(String var1, String var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutPrimitive((byte)8, var2 != null ? var2 : ""));
      }

      void putByteArray(String var1, byte[] var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutByteArray(var2));
      }

      void putIntArray(String var1, int[] var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutIntArray(var2));
      }

      void putLongArray(String var1, long[] var2) {
         this.tags.put(var1, new MultiFormatSaver.NbtOutLongArray(var2));
      }

      @Override
      public byte getId() {
         return 10;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         for (Entry var3 : this.tags.entrySet()) {
            var1.writeByte(((MultiFormatSaver.NbtOutTag)var3.getValue()).getId());
            MultiFormatSaver.writeNbtString(var1, (String)var3.getKey());
            ((MultiFormatSaver.NbtOutTag)var3.getValue()).writePayload(var1);
         }

         var1.writeByte(0);
      }
   }

   private static class NbtOutIntArray implements MultiFormatSaver.NbtOutTag {
      final int[] val;

      NbtOutIntArray(int[] var1) {
         this.val = var1;
      }

      @Override
      public byte getId() {
         return 11;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         var1.writeInt(this.val.length);

         for (int var2 = 0; var2 < this.val.length; var2++) {
            var1.writeInt(this.val[var2]);
         }
      }
   }

   private static class NbtOutList implements MultiFormatSaver.NbtOutTag {
      final byte elemType;
      final List<MultiFormatSaver.NbtOutTag> items = new ArrayList<>();

      NbtOutList(byte var1) {
         this.elemType = var1;
      }

      void add(MultiFormatSaver.NbtOutTag var1) {
         this.items.add(var1);
      }

      @Override
      public byte getId() {
         return 9;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         var1.writeByte(this.items.isEmpty() ? 0 : this.elemType);
         var1.writeInt(this.items.size());

         for (int var2 = 0; var2 < this.items.size(); var2++) {
            this.items.get(var2).writePayload(var1);
         }
      }
   }

   private static class NbtOutLongArray implements MultiFormatSaver.NbtOutTag {
      final long[] val;

      NbtOutLongArray(long[] var1) {
         this.val = var1;
      }

      @Override
      public byte getId() {
         return 12;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         var1.writeInt(this.val.length);

         for (int var2 = 0; var2 < this.val.length; var2++) {
            var1.writeLong(this.val[var2]);
         }
      }
   }

   private static class NbtOutPrimitive implements MultiFormatSaver.NbtOutTag {
      final byte id;
      final Object val;

      NbtOutPrimitive(byte var1, Object var2) {
         this.id = var1;
         this.val = var2;
      }

      @Override
      public byte getId() {
         return this.id;
      }

      @Override
      public void writePayload(DataOutputStream var1) throws IOException {
         switch (this.id) {
            case 1:
               var1.writeByte((Byte)this.val);
               break;
            case 2:
               var1.writeShort((Short)this.val);
               break;
            case 3:
               var1.writeInt((Integer)this.val);
               break;
            case 4:
               var1.writeLong((Long)this.val);
               break;
            case 5:
               var1.writeFloat((Float)this.val);
               break;
            case 6:
               var1.writeDouble((Double)this.val);
            case 7:
            default:
               break;
            case 8:
               MultiFormatSaver.writeNbtString(var1, (String)this.val);
         }
      }
   }

   private interface NbtOutTag {
      byte getId();

      void writePayload(DataOutputStream var1) throws IOException;
   }
}
