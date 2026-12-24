package com.ans.autobuilder.client.editor;

import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@SideOnly(Side.CLIENT)
public class StructureLibCapture {
   public static String lastError = "";
   public static String lastMethodUsed = "";

   private static long pack(int var0, int var1, int var2) {
      return (var0 + 256 & 131071L) << 34 | (var1 + 256 & 131071L) << 17 | var2 + 256 & 131071L;
   }

   private static int unpackX(long var0) {
      return (int)(var0 >> 34 & 131071L) - 256;
   }

   private static int unpackY(long var0) {
      return (int)(var0 >> 17 & 131071L) - 256;
   }

   private static int unpackZ(long var0) {
      return (int)(var0 & 131071L) - 256;
   }

   public static GtnhPresets.BuiltPreset tryCapture(int var0, String var1, int var2, GtnhPresets.PresetConfig var3) {
      lastError = "";
      lastMethodUsed = "";

      try {
         Object[] var4 = fetchMetaTileEntities();
         if (var4 != null && var0 >= 0 && var0 < var4.length && var4[var0] != null) {
            Object var5 = var4[var0];
            Block var6 = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
            if (var6 == null) {
               lastError = "gt.blockmachines missing";
               return null;
            } else {
               int var7 = Math.max(1, Math.min(64, var2));
               ItemStack var8 = buildProjectorTrigger(var6, var7, var0);
               StructureLibCapture.RecordingWorld var9 = new StructureLibCapture.RecordingWorld();
               NBTTagCompound var10 = makeCtrlNbt(var0, 0, 0, 0);
               var9.cells.put(pack(0, 0, 0), new SchematicEditorState.BlockCell(Block.getIdFromBlock(var6), 0, var10));
               var9.minX = var9.maxX = 0;
               var9.minY = var9.maxY = 0;
               var9.minZ = var9.maxZ = 0;
               Object var11 = createRealOrProxyBMTE(var9, var0);
               if (var11 == null) {
                  lastError = "Failed to create BMTE/IGregTechTileEntity";
                  return null;
               } else {
                  if (var11 instanceof TileEntity) {
                     var9.setTileEntity(0, 0, 0, (TileEntity)var11);
                  }

                  Object var12 = createClone(var5, var11);
                  if (var12 == null) {
                     var12 = var5;
                  }

                  trySetBaseMetaTileEntity(var12, var11);
                  tryAttachMetaTileEntity(var11, var12, var0);

                  try {
                     Method var13 = findMethod(var12.getClass(), "construct", ItemStack.class, boolean.class);
                     if (var13 != null) {
                        var13.setAccessible(true);
                        var13.invoke(var12, var8, Boolean.FALSE);
                        if (var9.cells.size() > 1) {
                           lastMethodUsed = "construct(false)";
                           return finalizePreset(var9, var6, var10, var1, var0);
                        }
                     }
                  } catch (Throwable var26) {
                     Throwable var14 = var26.getCause() != null ? var26.getCause() : var26;
                     String var15 = var14.getMessage() != null ? var14.getMessage() : "";
                     if (var15.length() > 48) {
                        var15 = var15.substring(0, 48);
                     }

                     lastError = "construct: " + var14.getClass().getSimpleName() + (var15.isEmpty() ? "" : " " + var15);

                     try {
                        FMLLog.warning(
                           "[ANSAutoBuilder] construct failed for mID=%d (%s): %s", new Object[]{var0, var5.getClass().getSimpleName(), var14.toString()}
                        );
                     } catch (Throwable var22) {
                     }
                  }

                  try {
                     Method var28 = findMethod(var12.getClass(), "getStructureDefinition");
                     if (var28 != null) {
                        var28.setAccessible(true);
                        Object var31 = var28.invoke(var12);
                        if (var31 != null) {
                           Object var34 = getDefaultExtendedFacing();
                           if (var34 != null) {
                              Method var16 = findBuildOrHints(var31.getClass());
                              if (var16 != null) {
                                 var16.setAccessible(true);
                                 int[] var17 = findOffsets(var12.getClass());
                                 List var18 = findPieceNames(var12.getClass());

                                 for (int var19 = 0; var19 < var18.size(); var19++) {
                                    try {
                                       var16.invoke(var31, var12, var8, var18.get(var19), var9, var34, var17[0], var17[1], var17[2], 0, 0, 0, Boolean.FALSE);
                                    } catch (Throwable var24) {
                                       Throwable var21 = var24.getCause() != null ? var24.getCause() : var24;
                                       if (lastError.isEmpty()) {
                                          lastError = "bOH(" + (String)var18.get(var19) + "): " + var21.getClass().getSimpleName();
                                       }
                                    }
                                 }

                                 if (var9.cells.size() > 1) {
                                    lastMethodUsed = "buildOrHints";
                                    return finalizePreset(var9, var6, var10, var1, var0);
                                 }
                              }
                           }
                        }
                     }
                  } catch (Throwable var25) {
                     Throwable var30 = var25.getCause() != null ? var25.getCause() : var25;
                     lastError = "buildOrHints: " + var30.getClass().getSimpleName() + (var30.getMessage() != null ? " " + var30.getMessage() : "");
                  }

                  try {
                     Class var29 = Class.forName("com.gtnewhorizon.structurelib.structure.IItemSource");
                     Object var33 = createFakeItemSource(var29);
                     Method var35 = findMethod(var12.getClass(), "survivalConstruct", ItemStack.class, int.class, var29, EntityPlayerMP.class);
                     if (var35 != null && var33 != null) {
                        var35.setAccessible(true);
                        var35.invoke(var12, var8, Integer.MAX_VALUE, var33, null);
                        if (var9.cells.size() > 1) {
                           lastMethodUsed = "survivalConstruct";
                           return finalizePreset(var9, var6, var10, var1, var0);
                        }
                     }
                  } catch (Throwable var23) {
                     Throwable var32 = var23.getCause() != null ? var23.getCause() : var23;
                     if (lastError.isEmpty()) {
                        lastError = "survival: " + var32.getClass().getSimpleName();
                     }
                  }

                  if (lastError.isEmpty()) {
                     lastError = "No blocks emitted (" + var5.getClass().getSimpleName() + ")";
                  }

                  return null;
               }
            }
         } else {
            lastError = "MTE not found for mID=" + var0;
            return null;
         }
      } catch (Throwable var27) {
         lastError = var27.getClass().getSimpleName();
         return null;
      }
   }

   private static GtnhPresets.BuiltPreset finalizePreset(StructureLibCapture.RecordingWorld var0, Block var1, NBTTagCompound var2, String var3, int var4) {
      int var5 = var0.maxX - var0.minX + 1;
      int var6 = var0.maxY - var0.minY + 1;
      int var7 = var0.maxZ - var0.minZ + 1;
      if (var5 > 0 && var6 > 0 && var7 > 0 && var5 <= 128 && var6 <= 128 && var7 <= 128) {
         GtnhPresets.BuiltPreset var8 = new GtnhPresets.BuiltPreset(var3 + "_" + var4, var5, var6, var7);

         for (Entry var10 : var0.cells.entrySet()) {
            long var11 = (Long)var10.getKey();
            int var13 = unpackX(var11) - var0.minX;
            int var14 = unpackY(var11) - var0.minY;
            int var15 = unpackZ(var11) - var0.minZ;
            SchematicEditorState.BlockCell var16 = (SchematicEditorState.BlockCell)var10.getValue();
            Block var17 = Block.getBlockById(var16.blockId);
            if (var17 != null && var17 != Blocks.air) {
               NBTTagCompound var18 = var16.tileNbt;
               TileEntity var19 = var0.tiles.get(var11);
               if (var18 == null && var19 != null) {
                  try {
                     NBTTagCompound var20 = new NBTTagCompound();
                     var19.writeToNBT(var20);
                     if (var20.hasKey("id")) {
                        var20.setInteger("x", var13);
                        var20.setInteger("y", var14);
                        var20.setInteger("z", var15);
                        var18 = var20;
                     }
                  } catch (Throwable var21) {
                  }
               }

               var8.set(var13, var14, var15, var17, var16.meta, var18);
            }
         }

         int var22 = -var0.minX;
         int var23 = -var0.minY;
         int var24 = -var0.minZ;
         NBTTagCompound var12 = (NBTTagCompound)var2.copy();
         var12.setInteger("x", var22);
         var12.setInteger("y", var23);
         var12.setInteger("z", var24);
         var8.set(var22, var23, var24, var1, 0, var12);
         return var8;
      } else {
         return null;
      }
   }

   private static NBTTagCompound makeCtrlNbt(int var0, int var1, int var2, int var3) {
      NBTTagCompound var4 = new NBTTagCompound();
      var4.setString("id", "BaseMetaTileEntity");
      var4.setInteger("x", var1);
      var4.setInteger("y", var2);
      var4.setInteger("z", var3);
      var4.setShort("mID", (short)var0);
      var4.setByte("mFacing", (byte)ForgeDirection.NORTH.ordinal());
      var4.setByte("mColor", (byte)0);
      return var4;
   }

   private static List<String> findPieceNames(Class<?> var0) {
      ArrayList var1 = new ArrayList();
      var1.add("main");

      for (Class var2 = var0; var2 != null && var2 != Object.class; var2 = var2.getSuperclass()) {
         Field[] var3 = var2.getDeclaredFields();

         for (int var4 = 0; var4 < var3.length; var4++) {
            Field var5 = var3[var4];
            if (var5.getType() == String.class && var5.getName().toUpperCase().contains("PIECE")) {
               try {
                  var5.setAccessible(true);
                  Object var6 = var5.get(null);
                  if (var6 instanceof String && !((String)var6).isEmpty() && !var1.contains(var6)) {
                     var1.add((String)var6);
                  }
               } catch (Throwable var7) {
               }
            }
         }
      }

      return var1;
   }

   private static Method findBuildOrHints(Class<?> var0) {
      Method[] var1 = var0.getMethods();

      for (int var2 = 0; var2 < var1.length; var2++) {
         if ("buildOrHints".equals(var1[var2].getName()) && var1[var2].getParameterTypes().length == 12) {
            return var1[var2];
         }
      }

      return null;
   }

   private static Object getDefaultExtendedFacing() {
      try {
         Class var0 = Class.forName("com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing");
         Method var1 = var0.getMethod("of", ForgeDirection.class);
         return var1.invoke(null, ForgeDirection.NORTH);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static ItemStack buildProjectorTrigger(Block var0, int var1, int var2) {
      ItemStack var3;
      try {
         Item var4 = (Item)Item.itemRegistry.getObject("structurelib:item.structurelib.constructableTrigger");
         if (var4 != null) {
            var3 = new ItemStack(var4, var1);
         } else {
            var3 = new ItemStack(var0, var1, var2);
         }
      } catch (Throwable var6) {
         var3 = new ItemStack(var0, var1, var2);
      }

      NBTTagCompound var7 = var3.getTagCompound();
      if (var7 == null) {
         var7 = new NBTTagCompound();
         var3.setTagCompound(var7);
      }

      NBTTagCompound var5 = new NBTTagCompound();
      var5.setInteger("gt_hatch", 1);
      var5.setInteger("coil", var1);
      var5.setInteger("glass", var1);
      var5.setInteger("casing", var1);
      var5.setInteger("machine_casing", var1);
      var5.setInteger("unit_casing", Math.min(var1, 5));
      var5.setInteger("height", Math.max(4, Math.min(var1 + 3, 12)));
      var5.setInteger("length", Math.max(5, Math.min(var1 + 4, 16)));
      var7.setTag("channelData", var5);
      return var3;
   }

   private static Object createFakeItemSource(Class<?> var0) {
      try {
         return Proxy.newProxyInstance(var0.getClassLoader(), new Class[]{var0}, new InvocationHandler() {
            @Override
            public Object invoke(Object var1, Method var2x, Object[] var3) {
               String var4 = var2x.getName();
               if ("takeOne".equals(var4) && var3 != null && var3.length >= 1) {
                  Object var5 = var3[0];
                  if (var5 instanceof ItemStack) {
                     ItemStack var10 = ((ItemStack)var5).copy();
                     var10.stackSize = 1;
                     return var10;
                  }

                  if (var5 instanceof Iterable) {
                     for (Object var7 : (Iterable)var5) {
                        if (var7 instanceof ItemStack) {
                           ItemStack var8 = ((ItemStack)var7).copy();
                           var8.stackSize = 1;
                           return var8;
                        }
                     }
                  }
               }

               if ("takeAll".equals(var4)) {
                  return 1;
               } else if ("simulateTake".equals(var4)) {
                  return Boolean.TRUE;
               } else {
                  Class var9 = var2x.getReturnType();
                  if (var9 == boolean.class) {
                     return Boolean.TRUE;
                  } else {
                     return var9 == int.class ? 1 : null;
                  }
               }
            }
         });
      } catch (Throwable var2) {
         return null;
      }
   }

   private static Object[] fetchMetaTileEntities() {
      String[] var0 = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

      for (int var1 = 0; var1 < var0.length; var1++) {
         try {
            Class var2 = Class.forName(var0[var1]);
            Field var3 = var2.getField("METATILEENTITIES");
            Object var4 = var3.get(null);
            if (var4 instanceof Object[]) {
               return (Object[])var4;
            }
         } catch (Throwable var5) {
         }
      }

      return null;
   }

   private static Method findMethod(Class<?> var0, String var1, Class<?>... var2) {
      for (Class var3 = var0; var3 != null && var3 != Object.class; var3 = var3.getSuperclass()) {
         try {
            return var3.getDeclaredMethod(var1, var2);
         } catch (NoSuchMethodException var5) {
         }
      }

      return null;
   }

   private static Object createClone(Object var0, Object var1) {
      try {
         Class var2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         Method var3 = findMethod(var0.getClass(), "newMetaEntity", var2);
         if (var3 != null) {
            var3.setAccessible(true);
            return var3.invoke(var0, var1);
         }
      } catch (Throwable var4) {
      }

      return null;
   }

   private static void trySetBaseMetaTileEntity(Object var0, Object var1) {
      try {
         Class var2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         Method var3 = findMethod(var0.getClass(), "setBaseMetaTileEntity", var2);
         if (var3 != null) {
            var3.setAccessible(true);
            var3.invoke(var0, var1);
            return;
         }
      } catch (Throwable var4) {
      }

      for (Class var6 = var0.getClass(); var6 != null && var6 != Object.class; var6 = var6.getSuperclass()) {
         try {
            Field var7 = var6.getDeclaredField("mBaseMetaTileEntity");
            var7.setAccessible(true);
            var7.set(var0, var1);
            return;
         } catch (Throwable var5) {
         }
      }
   }

   private static Object createRealOrProxyBMTE(StructureLibCapture.RecordingWorld var0, int var1) {
      try {
         Class var7 = Class.forName("gregtech.api.metatileentity.BaseMetaTileEntity");
         Object var3 = var7.newInstance();
         if (var3 instanceof TileEntity) {
            TileEntity var4 = (TileEntity)var3;
            var4.setWorldObj(var0);
            var4.xCoord = 0;
            var4.yCoord = 0;
            var4.zCoord = 0;
         }

         setFieldIfPresent(var3, "mID", (short)var1);
         setFieldIfPresent(var3, "mFacing", (byte)ForgeDirection.NORTH.ordinal());
         return var3;
      } catch (Throwable var6) {
         Throwable var2 = var6;

         try {
            FMLLog.warning("[ANSAutoBuilder] Real BaseMetaTileEntity fallback to proxy: %s", new Object[]{var2.toString()});
         } catch (Throwable var5) {
         }

         return createFakeIGregTechTileEntity(var0, var1);
      }
   }

   private static void tryAttachMetaTileEntity(Object var0, Object var1, int var2) {
      if (var0 != null && var1 != null) {
         setFieldIfPresent(var0, "mMetaTileEntity", var1);
         setFieldIfPresent(var0, "mID", (short)var2);
         setFieldIfPresent(var0, "mFacing", (byte)ForgeDirection.NORTH.ordinal());
      }
   }

   private static void setFieldIfPresent(Object var0, String var1, Object var2) {
      for (Class var3 = var0.getClass(); var3 != null && var3 != Object.class; var3 = var3.getSuperclass()) {
         try {
            Field var4 = var3.getDeclaredField(var1);
            var4.setAccessible(true);
            var4.set(var0, var2);
            return;
         } catch (Throwable var5) {
         }
      }
   }

   private static int[] findOffsets(Class<?> var0) {
      int var1 = 0;
      int var2 = 0;
      int var3 = 0;

      for (Class var4 = var0; var4 != null && var4 != Object.class; var4 = var4.getSuperclass()) {
         Field[] var5 = var4.getDeclaredFields();

         for (int var6 = 0; var6 < var5.length; var6++) {
            Field var7 = var5[var6];
            if (var7.getType() == int.class) {
               String var8 = var7.getName().toUpperCase();

               try {
                  var7.setAccessible(true);
                  int var9 = var7.getInt(null);
                  if (var9 >= -32 && var9 <= 32) {
                     if (var1 != 0 || !var8.contains("HORIZONTAL_OFF") && !var8.equals("OFFSET_X")) {
                        if (var2 != 0 || !var8.contains("VERTICAL_OFF") && !var8.equals("OFFSET_Y")) {
                           if (var3 == 0 && (var8.contains("DEPTH_OFF") || var8.equals("OFFSET_Z"))) {
                              var3 = var9;
                           }
                        } else {
                           var2 = var9;
                        }
                     } else {
                        var1 = var9;
                     }
                  }
               } catch (Throwable var10) {
               }
            }
         }
      }

      return new int[]{var1, var2, var3};
   }

   private static Object createFakeIGregTechTileEntity(final StructureLibCapture.RecordingWorld var0, final int var1) {
      try {
         Class var2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         return Proxy.newProxyInstance(
            var2.getClassLoader(),
            new Class[]{var2},
            new InvocationHandler() {
               @Override
               public Object invoke(Object var1x, Method var2x, Object[] var3x) {
                  String var4 = var2x.getName();
                  if ("getWorld".equals(var4)) {
                     return var0;
                  } else if (!"getXCoord".equals(var4) && !"getYCoord".equals(var4) && !"getZCoord".equals(var4)) {
                     if ("getOffsetX".equals(var4) && var3x != null && var3x.length >= 2) {
                        ForgeDirection var9 = var3x[0] instanceof ForgeDirection ? (ForgeDirection)var3x[0] : ForgeDirection.NORTH;
                        int var11 = var3x[1] instanceof Integer ? (Integer)var3x[1] : 0;
                        return var9.offsetX * var11;
                     } else if ("getOffsetY".equals(var4) && var3x != null && var3x.length >= 2) {
                        ForgeDirection var8 = var3x[0] instanceof ForgeDirection ? (ForgeDirection)var3x[0] : ForgeDirection.NORTH;
                        int var10 = var3x[1] instanceof Integer ? (Integer)var3x[1] : 0;
                        return var8.offsetY * var10;
                     } else if ("getOffsetZ".equals(var4) && var3x != null && var3x.length >= 2) {
                        ForgeDirection var7 = var3x[0] instanceof ForgeDirection ? (ForgeDirection)var3x[0] : ForgeDirection.NORTH;
                        int var6 = var3x[1] instanceof Integer ? (Integer)var3x[1] : 0;
                        return var7.offsetZ * var6;
                     } else if ("getFrontFacing".equals(var4)) {
                        return ForgeDirection.NORTH;
                     } else if ("getBackFacing".equals(var4)) {
                        return ForgeDirection.SOUTH;
                     } else if ("getMetaTileID".equals(var4)) {
                        return (short)var1;
                     } else if ("isServerSide".equals(var4)) {
                        return Boolean.TRUE;
                     } else if ("isClientSide".equals(var4)) {
                        return Boolean.FALSE;
                     } else if ("isInvalidTileEntity".equals(var4)) {
                        return Boolean.FALSE;
                     } else if ("isDead".equals(var4)) {
                        return Boolean.FALSE;
                     } else if (!"getBlock".equals(var4) && !"getBlockOffset".equals(var4)) {
                        if (!"getMetaID".equals(var4) && !"getMetaIDOffset".equals(var4)) {
                           if (!"getTileEntity".equals(var4) && !"getTileEntityOffset".equals(var4)) {
                              if ("getOwnerName".equals(var4)) {
                                 return "";
                              } else {
                                 Class var5 = var2x.getReturnType();
                                 if (var5 == boolean.class) {
                                    return Boolean.FALSE;
                                 } else if (var5 == byte.class) {
                                    return (byte)0;
                                 } else if (var5 == short.class) {
                                    return (short)0;
                                 } else if (var5 == int.class) {
                                    return 0;
                                 } else if (var5 == long.class) {
                                    return 0L;
                                 } else if (var5 == float.class) {
                                    return 0.0F;
                                 } else {
                                    return var5 == double.class ? 0.0 : null;
                                 }
                              }
                           } else {
                              return var3x != null && var3x.length >= 3 && var3x[0] instanceof Integer
                                 ? var0.getTileEntity((Integer)var3x[0], (Integer)var3x[1], (Integer)var3x[2])
                                 : null;
                           }
                        } else {
                           return var3x != null && var3x.length >= 3 && var3x[0] instanceof Integer
                              ? (byte)var0.getBlockMetadata((Integer)var3x[0], (Integer)var3x[1], (Integer)var3x[2])
                              : (byte)0;
                        }
                     } else {
                        return var3x != null && var3x.length >= 3 && var3x[0] instanceof Integer
                           ? var0.getBlock((Integer)var3x[0], (Integer)var3x[1], (Integer)var3x[2])
                           : Blocks.air;
                     }
                  } else {
                     return 0;
                  }
               }
            }
         );
      } catch (Throwable var3) {
         return null;
      }
   }

   public static class RecordingWorld extends SchematicWorld {
      public final Map<Long, SchematicEditorState.BlockCell> cells = new HashMap<>();
      public final Map<Long, TileEntity> tiles = new HashMap<>();
      public int minX = Integer.MAX_VALUE;
      public int minY = Integer.MAX_VALUE;
      public int minZ = Integer.MAX_VALUE;
      public int maxX = Integer.MIN_VALUE;
      public int maxY = Integer.MIN_VALUE;
      public int maxZ = Integer.MIN_VALUE;

      public RecordingWorld() {
         super(new Schematic(new ItemStack(Blocks.stone), 1, 1, 1), "gtnh_capture");
         this.isRemote = false;
      }

      private void expand(int var1, int var2, int var3) {
         if (var1 < this.minX) {
            this.minX = var1;
         }

         if (var1 > this.maxX) {
            this.maxX = var1;
         }

         if (var2 < this.minY) {
            this.minY = var2;
         }

         if (var2 > this.maxY) {
            this.maxY = var2;
         }

         if (var3 < this.minZ) {
            this.minZ = var3;
         }

         if (var3 > this.maxZ) {
            this.maxZ = var3;
         }
      }

      public boolean setBlock(int var1, int var2, int var3, Block var4, int var5, int var6) {
         if (Math.abs(var1) <= 96 && Math.abs(var2) <= 96 && Math.abs(var3) <= 96) {
            long var7 = StructureLibCapture.pack(var1, var2, var3);
            if (var4 != null && var4 != Blocks.air) {
               int var9 = Block.getIdFromBlock(var4);
               if (var9 <= 0) {
                  return false;
               } else {
                  this.cells.put(var7, new SchematicEditorState.BlockCell(var9, var5 & 15, null));
                  this.expand(var1, var2, var3);
                  return true;
               }
            } else {
               this.cells.remove(var7);
               this.tiles.remove(var7);
               return true;
            }
         } else {
            return false;
         }
      }

      public boolean setBlock(int var1, int var2, int var3, Block var4) {
         return this.setBlock(var1, var2, var3, var4, 0, 2);
      }

      public boolean setBlockMetadataWithNotify(int var1, int var2, int var3, int var4, int var5) {
         long var6 = StructureLibCapture.pack(var1, var2, var3);
         SchematicEditorState.BlockCell var8 = this.cells.get(var6);
         if (var8 != null) {
            this.cells.put(var6, new SchematicEditorState.BlockCell(var8.blockId, var4 & 15, var8.tileNbt));
            return true;
         } else {
            return false;
         }
      }

      public Block getBlock(int var1, int var2, int var3) {
         SchematicEditorState.BlockCell var4 = this.cells.get(StructureLibCapture.pack(var1, var2, var3));
         if (var4 == null) {
            return Blocks.air;
         } else {
            Block var5 = Block.getBlockById(var4.blockId);
            return var5 != null ? var5 : Blocks.air;
         }
      }

      public int getBlockMetadata(int var1, int var2, int var3) {
         SchematicEditorState.BlockCell var4 = this.cells.get(StructureLibCapture.pack(var1, var2, var3));
         return var4 != null ? var4.meta : 0;
      }

      public boolean isAirBlock(int var1, int var2, int var3) {
         return this.getBlock(var1, var2, var3) == Blocks.air;
      }

      public boolean blockExists(int var1, int var2, int var3) {
         return true;
      }

      public boolean canPlaceEntityOnSide(Block var1, int var2, int var3, int var4, boolean var5, int var6, Entity var7, ItemStack var8) {
         return true;
      }

      public void setTileEntity(int var1, int var2, int var3, TileEntity var4) {
         if (var4 != null && Math.abs(var1) <= 96 && Math.abs(var2) <= 96 && Math.abs(var3) <= 96) {
            try {
               var4.setWorldObj(this);
               var4.xCoord = var1;
               var4.yCoord = var2;
               var4.zCoord = var3;
            } catch (Throwable var6) {
            }

            this.tiles.put(StructureLibCapture.pack(var1, var2, var3), var4);
            this.expand(var1, var2, var3);
         }
      }

      public TileEntity getTileEntity(int var1, int var2, int var3) {
         return this.tiles.get(StructureLibCapture.pack(var1, var2, var3));
      }

      public void markBlockForUpdate(int var1, int var2, int var3) {
      }

      public void notifyBlockChange(int var1, int var2, int var3, Block var4) {
      }

      public boolean spawnEntityInWorld(Entity var1) {
         return false;
      }

      public void playSoundEffect(double var1, double var3, double var5, String var7, float var8, float var9) {
      }

      public boolean isBlockIndirectlyGettingPowered(int var1, int var2, int var3) {
         return false;
      }

      public boolean checkChunksExist(int var1, int var2, int var3, int var4, int var5, int var6) {
         return true;
      }

      public boolean doChunksNearChunkExist(int var1, int var2, int var3, int var4) {
         return true;
      }

      public int getBlockPowerInput(int var1, int var2, int var3) {
         return 0;
      }
   }
}
