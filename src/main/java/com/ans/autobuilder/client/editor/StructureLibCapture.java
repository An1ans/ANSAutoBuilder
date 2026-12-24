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

   private static long pack(int value, int value2, int value3) {
      return (value + 256 & 131071L) << 34 | (value2 + 256 & 131071L) << 17 | value3 + 256 & 131071L;
   }

   private static int unpackX(long value) {
      return (int)(value >> 34 & 131071L) - 256;
   }

   private static int unpackY(long value) {
      return (int)(value >> 17 & 131071L) - 256;
   }

   private static int unpackZ(long value) {
      return (int)(value & 131071L) - 256;
   }

   public static GtnhPresets.BuiltPreset tryCapture(int value, String text, int value2, GtnhPresets.PresetConfig presetConfig) {
      lastError = "";
      lastMethodUsed = "";

      try {
         Object[] fetchMetaTileEntitiesArray = fetchMetaTileEntities();
         if (fetchMetaTileEntitiesArray != null && value >= 0 && value < fetchMetaTileEntitiesArray.length && fetchMetaTileEntitiesArray[value] != null) {
            Object value3 = fetchMetaTileEntitiesArray[value];
            Block block2 = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
            if (block2 == null) {
               lastError = "gt.blockmachines missing";
               return null;
            } else {
               int max2 = Math.max(1, Math.min(64, value2));
               ItemStack itemStack = buildProjectorTrigger(block2, max2, value);
               StructureLibCapture.RecordingWorld recordingWorld = new StructureLibCapture.RecordingWorld();
               NBTTagCompound nbtTagCompound = makeCtrlNbt(value, 0, 0, 0);
               recordingWorld.cells.put(pack(0, 0, 0), new SchematicEditorState.BlockCell(Block.getIdFromBlock(block2), 0, nbtTagCompound));
               recordingWorld.minX = recordingWorld.maxX = 0;
               recordingWorld.minY = recordingWorld.maxY = 0;
               recordingWorld.minZ = recordingWorld.maxZ = 0;
               Object realOrProxyBMTE = createRealOrProxyBMTE(recordingWorld, value);
               if (realOrProxyBMTE == null) {
                  lastError = "Failed to create BMTE/IGregTechTileEntity";
                  return null;
               } else {
                  if (realOrProxyBMTE instanceof TileEntity) {
                     recordingWorld.setTileEntity(0, 0, 0, (TileEntity)realOrProxyBMTE);
                  }

                  Object clone = createClone(value3, realOrProxyBMTE);
                  if (clone == null) {
                     clone = value3;
                  }

                  trySetBaseMetaTileEntity(clone, realOrProxyBMTE);
                  tryAttachMetaTileEntity(realOrProxyBMTE, clone, value);

                  try {
                     Method method = findMethod(clone.getClass(), "construct", ItemStack.class, boolean.class);
                     if (method != null) {
                        method.setAccessible(true);
                        method.invoke(clone, itemStack, Boolean.FALSE);
                        if (recordingWorld.cells.size() > 1) {
                           lastMethodUsed = "construct(false)";
                           return finalizePreset(recordingWorld, block2, nbtTagCompound, text, value);
                        }
                     }
                  } catch (Throwable throwable) {
                     Throwable throwable2 = throwable.getCause() != null ? throwable.getCause() : throwable;
                     String text2 = throwable2.getMessage() != null ? throwable2.getMessage() : "";
                     if (text2.length() > 48) {
                        text2 = text2.substring(0, 48);
                     }

                     lastError = "construct: " + throwable2.getClass().getSimpleName() + (text2.isEmpty() ? "" : " " + text2);

                     try {
                        FMLLog.warning(
                           "[ANSAutoBuilder] construct failed for mID=%d (%s): %s", new Object[]{value, value3.getClass().getSimpleName(), throwable2.toString()}
                        );
                     } catch (Throwable throwable3) {
                     }
                  }

                  try {
                     Method method2 = findMethod(clone.getClass(), "getStructureDefinition");
                     if (method2 != null) {
                        method2.setAccessible(true);
                        Object invoke2 = method2.invoke(clone);
                        if (invoke2 != null) {
                           Object defaultExtendedFacing = getDefaultExtendedFacing();
                           if (defaultExtendedFacing != null) {
                              Method method3 = findBuildOrHints(invoke2.getClass());
                              if (method3 != null) {
                                 method3.setAccessible(true);
                                 int[] intArray = findOffsets(clone.getClass());
                                 List list = findPieceNames(clone.getClass());

                                 for (int index = 0; index < list.size(); index++) {
                                    try {
                                       method3.invoke(invoke2, clone, itemStack, list.get(index), recordingWorld, defaultExtendedFacing, intArray[0], intArray[1], intArray[2], 0, 0, 0, Boolean.FALSE);
                                    } catch (Throwable throwable4) {
                                       Throwable throwable5 = throwable4.getCause() != null ? throwable4.getCause() : throwable4;
                                       if (lastError.isEmpty()) {
                                          lastError = "bOH(" + (String)list.get(index) + "): " + throwable5.getClass().getSimpleName();
                                       }
                                    }
                                 }

                                 if (recordingWorld.cells.size() > 1) {
                                    lastMethodUsed = "buildOrHints";
                                    return finalizePreset(recordingWorld, block2, nbtTagCompound, text, value);
                                 }
                              }
                           }
                        }
                     }
                  } catch (Throwable throwable6) {
                     Throwable throwable7 = throwable6.getCause() != null ? throwable6.getCause() : throwable6;
                     lastError = "buildOrHints: " + throwable7.getClass().getSimpleName() + (throwable7.getMessage() != null ? " " + throwable7.getMessage() : "");
                  }

                  try {
                     Class class2 = Class.forName("com.gtnewhorizon.structurelib.structure.IItemSource");
                     Object fakeItemSource = createFakeItemSource(class2);
                     Method method4 = findMethod(clone.getClass(), "survivalConstruct", ItemStack.class, int.class, class2, EntityPlayerMP.class);
                     if (method4 != null && fakeItemSource != null) {
                        method4.setAccessible(true);
                        method4.invoke(clone, itemStack, Integer.MAX_VALUE, fakeItemSource, null);
                        if (recordingWorld.cells.size() > 1) {
                           lastMethodUsed = "survivalConstruct";
                           return finalizePreset(recordingWorld, block2, nbtTagCompound, text, value);
                        }
                     }
                  } catch (Throwable throwable8) {
                     Throwable throwable9 = throwable8.getCause() != null ? throwable8.getCause() : throwable8;
                     if (lastError.isEmpty()) {
                        lastError = "survival: " + throwable9.getClass().getSimpleName();
                     }
                  }

                  if (lastError.isEmpty()) {
                     lastError = "No blocks emitted (" + value3.getClass().getSimpleName() + ")";
                  }

                  return null;
               }
            }
         } else {
            lastError = "MTE not found for mID=" + value;
            return null;
         }
      } catch (Throwable throwable10) {
         lastError = throwable10.getClass().getSimpleName();
         return null;
      }
   }

   private static GtnhPresets.BuiltPreset finalizePreset(StructureLibCapture.RecordingWorld recordingWorld, Block block2, NBTTagCompound nbtTagCompound, String text, int value) {
      int value2 = recordingWorld.maxX - recordingWorld.minX + 1;
      int value3 = recordingWorld.maxY - recordingWorld.minY + 1;
      int value4 = recordingWorld.maxZ - recordingWorld.minZ + 1;
      if (value2 > 0 && value3 > 0 && value4 > 0 && value2 <= 128 && value3 <= 128 && value4 <= 128) {
         GtnhPresets.BuiltPreset builtPreset = new GtnhPresets.BuiltPreset(text + "_" + value, value2, value3, value4);

         for (Entry entry : recordingWorld.cells.entrySet()) {
            long key = (Long)entry.getKey();
            int unpackX2 = unpackX(key) - recordingWorld.minX;
            int unpackY2 = unpackY(key) - recordingWorld.minY;
            int unpackZ2 = unpackZ(key) - recordingWorld.minZ;
            SchematicEditorState.BlockCell blockCell = (SchematicEditorState.BlockCell)entry.getValue();
            Block block3 = Block.getBlockById(blockCell.blockId);
            if (block3 != null && block3 != Blocks.air) {
               NBTTagCompound nbtTagCompound2 = blockCell.tileNbt;
               TileEntity tileEntity = recordingWorld.tiles.get(key);
               if (nbtTagCompound2 == null && tileEntity != null) {
                  try {
                     NBTTagCompound nbtTagCompound3 = new NBTTagCompound();
                     tileEntity.writeToNBT(nbtTagCompound3);
                     if (nbtTagCompound3.hasKey("id")) {
                        nbtTagCompound3.setInteger("x", unpackX2);
                        nbtTagCompound3.setInteger("y", unpackY2);
                        nbtTagCompound3.setInteger("z", unpackZ2);
                        nbtTagCompound2 = nbtTagCompound3;
                     }
                  } catch (Throwable throwable) {
                  }
               }

               builtPreset.set(unpackX2, unpackY2, unpackZ2, block3, blockCell.meta, nbtTagCompound2);
            }
         }

         int value5 = -recordingWorld.minX;
         int value6 = -recordingWorld.minY;
         int value7 = -recordingWorld.minZ;
         NBTTagCompound nbtTagCompound4 = (NBTTagCompound)nbtTagCompound.copy();
         nbtTagCompound4.setInteger("x", value5);
         nbtTagCompound4.setInteger("y", value6);
         nbtTagCompound4.setInteger("z", value7);
         builtPreset.set(value5, value6, value7, block2, 0, nbtTagCompound4);
         return builtPreset;
      } else {
         return null;
      }
   }

   private static NBTTagCompound makeCtrlNbt(int value, int value2, int value3, int value4) {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setString("id", "BaseMetaTileEntity");
      nbtTagCompound.setInteger("x", value2);
      nbtTagCompound.setInteger("y", value3);
      nbtTagCompound.setInteger("z", value4);
      nbtTagCompound.setShort("mID", (short)value);
      nbtTagCompound.setByte("mFacing", (byte)ForgeDirection.NORTH.ordinal());
      nbtTagCompound.setByte("mColor", (byte)0);
      return nbtTagCompound;
   }

   private static List<String> findPieceNames(Class<?> class2) {
      ArrayList arrayList = new ArrayList();
      arrayList.add("main");

      for (Class class3 = class2; class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         Field[] fieldArray = class3.getDeclaredFields();

         for (int index = 0; index < fieldArray.length; index++) {
            Field field = fieldArray[index];
            if (field.getType() == String.class && field.getName().toUpperCase().contains("PIECE")) {
               try {
                  field.setAccessible(true);
                  Object get2 = field.get(null);
                  if (get2 instanceof String && !((String)get2).isEmpty() && !arrayList.contains(get2)) {
                     arrayList.add((String)get2);
                  }
               } catch (Throwable throwable) {
               }
            }
         }
      }

      return arrayList;
   }

   private static Method findBuildOrHints(Class<?> class2) {
      Method[] methodArray = class2.getMethods();

      for (int index = 0; index < methodArray.length; index++) {
         if ("buildOrHints".equals(methodArray[index].getName()) && methodArray[index].getParameterTypes().length == 12) {
            return methodArray[index];
         }
      }

      return null;
   }

   private static Object getDefaultExtendedFacing() {
      try {
         Class class2 = Class.forName("com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing");
         Method method = class2.getMethod("of", ForgeDirection.class);
         return method.invoke(null, ForgeDirection.NORTH);
      } catch (Throwable throwable) {
         return null;
      }
   }

   private static ItemStack buildProjectorTrigger(Block block2, int value, int value2) {
      ItemStack itemStack;
      try {
         Item item2 = (Item)Item.itemRegistry.getObject("structurelib:item.structurelib.constructableTrigger");
         if (item2 != null) {
            itemStack = new ItemStack(item2, value);
         } else {
            itemStack = new ItemStack(block2, value, value2);
         }
      } catch (Throwable throwable) {
         itemStack = new ItemStack(block2, value, value2);
      }

      NBTTagCompound nbtTagCompound = itemStack.getTagCompound();
      if (nbtTagCompound == null) {
         nbtTagCompound = new NBTTagCompound();
         itemStack.setTagCompound(nbtTagCompound);
      }

      NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
      nbtTagCompound2.setInteger("gt_hatch", 1);
      nbtTagCompound2.setInteger("coil", value);
      nbtTagCompound2.setInteger("glass", value);
      nbtTagCompound2.setInteger("casing", value);
      nbtTagCompound2.setInteger("machine_casing", value);
      nbtTagCompound2.setInteger("unit_casing", Math.min(value, 5));
      nbtTagCompound2.setInteger("height", Math.max(4, Math.min(value + 3, 12)));
      nbtTagCompound2.setInteger("length", Math.max(5, Math.min(value + 4, 16)));
      nbtTagCompound.setTag("channelData", nbtTagCompound2);
      return itemStack;
   }

   private static Object createFakeItemSource(Class<?> class2) {
      try {
         return Proxy.newProxyInstance(class2.getClassLoader(), new Class[]{class2}, new InvocationHandler() {
            @Override
            public Object invoke(Object value, Method method, Object[] valueArray) {
               String text = method.getName();
               if ("takeOne".equals(text) && valueArray != null && valueArray.length >= 1) {
                  Object value2 = valueArray[0];
                  if (value2 instanceof ItemStack) {
                     ItemStack itemStack = ((ItemStack)value2).copy();
                     itemStack.stackSize = 1;
                     return itemStack;
                  }

                  if (value2 instanceof Iterable) {
                     for (Object value3 : (Iterable)value2) {
                        if (value3 instanceof ItemStack) {
                           ItemStack itemStack2 = ((ItemStack)value3).copy();
                           itemStack2.stackSize = 1;
                           return itemStack2;
                        }
                     }
                  }
               }

               if ("takeAll".equals(text)) {
                  return 1;
               } else if ("simulateTake".equals(text)) {
                  return Boolean.TRUE;
               } else {
                  Class class3 = method.getReturnType();
                  if (class3 == boolean.class) {
                     return Boolean.TRUE;
                  } else {
                     return class3 == int.class ? 1 : null;
                  }
               }
            }
         });
      } catch (Throwable throwable) {
         return null;
      }
   }

   private static Object[] fetchMetaTileEntities() {
      String[] textArray = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

      for (int index = 0; index < textArray.length; index++) {
         try {
            Class class2 = Class.forName(textArray[index]);
            Field field = class2.getField("METATILEENTITIES");
            Object get2 = field.get(null);
            if (get2 instanceof Object[]) {
               return (Object[])get2;
            }
         } catch (Throwable throwable) {
         }
      }

      return null;
   }

   private static Method findMethod(Class<?> class2, String text, Class<?>... classArray) {
      for (Class class3 = class2; class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         try {
            return class3.getDeclaredMethod(text, classArray);
         } catch (NoSuchMethodException noSuchMethodException) {
         }
      }

      return null;
   }

   private static Object createClone(Object value, Object value2) {
      try {
         Class class2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         Method method = findMethod(value.getClass(), "newMetaEntity", class2);
         if (method != null) {
            method.setAccessible(true);
            return method.invoke(value, value2);
         }
      } catch (Throwable throwable) {
      }

      return null;
   }

   private static void trySetBaseMetaTileEntity(Object value, Object value2) {
      try {
         Class class2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         Method method = findMethod(value.getClass(), "setBaseMetaTileEntity", class2);
         if (method != null) {
            method.setAccessible(true);
            method.invoke(value, value2);
            return;
         }
      } catch (Throwable throwable) {
      }

      for (Class class3 = value.getClass(); class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         try {
            Field field = class3.getDeclaredField("mBaseMetaTileEntity");
            field.setAccessible(true);
            field.set(value, value2);
            return;
         } catch (Throwable throwable2) {
         }
      }
   }

   private static Object createRealOrProxyBMTE(StructureLibCapture.RecordingWorld recordingWorld, int value) {
      try {
         Class class2 = Class.forName("gregtech.api.metatileentity.BaseMetaTileEntity");
         Object newInstance2 = class2.newInstance();
         if (newInstance2 instanceof TileEntity) {
            TileEntity tileEntity = (TileEntity)newInstance2;
            tileEntity.setWorldObj(recordingWorld);
            tileEntity.xCoord = 0;
            tileEntity.yCoord = 0;
            tileEntity.zCoord = 0;
         }

         setFieldIfPresent(newInstance2, "mID", (short)value);
         setFieldIfPresent(newInstance2, "mFacing", (byte)ForgeDirection.NORTH.ordinal());
         return newInstance2;
      } catch (Throwable throwable) {
         Throwable throwable2 = throwable;

         try {
            FMLLog.warning("[ANSAutoBuilder] Real BaseMetaTileEntity fallback to proxy: %s", new Object[]{throwable2.toString()});
         } catch (Throwable throwable3) {
         }

         return createFakeIGregTechTileEntity(recordingWorld, value);
      }
   }

   private static void tryAttachMetaTileEntity(Object value, Object value2, int value3) {
      if (value != null && value2 != null) {
         setFieldIfPresent(value, "mMetaTileEntity", value2);
         setFieldIfPresent(value, "mID", (short)value3);
         setFieldIfPresent(value, "mFacing", (byte)ForgeDirection.NORTH.ordinal());
      }
   }

   private static void setFieldIfPresent(Object value, String text, Object value2) {
      for (Class class2 = value.getClass(); class2 != null && class2 != Object.class; class2 = class2.getSuperclass()) {
         try {
            Field field = class2.getDeclaredField(text);
            field.setAccessible(true);
            field.set(value, value2);
            return;
         } catch (Throwable throwable) {
         }
      }
   }

   private static int[] findOffsets(Class<?> class2) {
      int value = 0;
      int value2 = 0;
      int value3 = 0;

      for (Class class3 = class2; class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         Field[] fieldArray = class3.getDeclaredFields();

         for (int index = 0; index < fieldArray.length; index++) {
            Field field = fieldArray[index];
            if (field.getType() == int.class) {
               String text = field.getName().toUpperCase();

               try {
                  field.setAccessible(true);
                  int int2 = field.getInt(null);
                  if (int2 >= -32 && int2 <= 32) {
                     if (value != 0 || !text.contains("HORIZONTAL_OFF") && !text.equals("OFFSET_X")) {
                        if (value2 != 0 || !text.contains("VERTICAL_OFF") && !text.equals("OFFSET_Y")) {
                           if (value3 == 0 && (text.contains("DEPTH_OFF") || text.equals("OFFSET_Z"))) {
                              value3 = int2;
                           }
                        } else {
                           value2 = int2;
                        }
                     } else {
                        value = int2;
                     }
                  }
               } catch (Throwable throwable) {
               }
            }
         }
      }

      return new int[]{value, value2, value3};
   }

   private static Object createFakeIGregTechTileEntity(final StructureLibCapture.RecordingWorld var0, final int var1) {
      try {
         Class class2 = Class.forName("gregtech.api.interfaces.tileentity.IGregTechTileEntity");
         return Proxy.newProxyInstance(
            class2.getClassLoader(),
            new Class[]{class2},
            new InvocationHandler() {
               @Override
               public Object invoke(Object value, Method method, Object[] valueArray) {
                  String text = method.getName();
                  if ("getWorld".equals(text)) {
                     return var0;
                  } else if (!"getXCoord".equals(text) && !"getYCoord".equals(text) && !"getZCoord".equals(text)) {
                     if ("getOffsetX".equals(text) && valueArray != null && valueArray.length >= 2) {
                        ForgeDirection forgeDirection = valueArray[0] instanceof ForgeDirection ? (ForgeDirection)valueArray[0] : ForgeDirection.NORTH;
                        int value2 = valueArray[1] instanceof Integer ? (Integer)valueArray[1] : 0;
                        return forgeDirection.offsetX * value2;
                     } else if ("getOffsetY".equals(text) && valueArray != null && valueArray.length >= 2) {
                        ForgeDirection forgeDirection2 = valueArray[0] instanceof ForgeDirection ? (ForgeDirection)valueArray[0] : ForgeDirection.NORTH;
                        int value3 = valueArray[1] instanceof Integer ? (Integer)valueArray[1] : 0;
                        return forgeDirection2.offsetY * value3;
                     } else if ("getOffsetZ".equals(text) && valueArray != null && valueArray.length >= 2) {
                        ForgeDirection forgeDirection3 = valueArray[0] instanceof ForgeDirection ? (ForgeDirection)valueArray[0] : ForgeDirection.NORTH;
                        int value4 = valueArray[1] instanceof Integer ? (Integer)valueArray[1] : 0;
                        return forgeDirection3.offsetZ * value4;
                     } else if ("getFrontFacing".equals(text)) {
                        return ForgeDirection.NORTH;
                     } else if ("getBackFacing".equals(text)) {
                        return ForgeDirection.SOUTH;
                     } else if ("getMetaTileID".equals(text)) {
                        return (short)var1;
                     } else if ("isServerSide".equals(text)) {
                        return Boolean.TRUE;
                     } else if ("isClientSide".equals(text)) {
                        return Boolean.FALSE;
                     } else if ("isInvalidTileEntity".equals(text)) {
                        return Boolean.FALSE;
                     } else if ("isDead".equals(text)) {
                        return Boolean.FALSE;
                     } else if (!"getBlock".equals(text) && !"getBlockOffset".equals(text)) {
                        if (!"getMetaID".equals(text) && !"getMetaIDOffset".equals(text)) {
                           if (!"getTileEntity".equals(text) && !"getTileEntityOffset".equals(text)) {
                              if ("getOwnerName".equals(text)) {
                                 return "";
                              } else {
                                 Class class3 = method.getReturnType();
                                 if (class3 == boolean.class) {
                                    return Boolean.FALSE;
                                 } else if (class3 == byte.class) {
                                    return (byte)0;
                                 } else if (class3 == short.class) {
                                    return (short)0;
                                 } else if (class3 == int.class) {
                                    return 0;
                                 } else if (class3 == long.class) {
                                    return 0L;
                                 } else if (class3 == float.class) {
                                    return 0.0F;
                                 } else {
                                    return class3 == double.class ? 0.0 : null;
                                 }
                              }
                           } else {
                              return valueArray != null && valueArray.length >= 3 && valueArray[0] instanceof Integer
                                 ? var0.getTileEntity((Integer)valueArray[0], (Integer)valueArray[1], (Integer)valueArray[2])
                                 : null;
                           }
                        } else {
                           return valueArray != null && valueArray.length >= 3 && valueArray[0] instanceof Integer
                              ? (byte)var0.getBlockMetadata((Integer)valueArray[0], (Integer)valueArray[1], (Integer)valueArray[2])
                              : (byte)0;
                        }
                     } else {
                        return valueArray != null && valueArray.length >= 3 && valueArray[0] instanceof Integer
                           ? var0.getBlock((Integer)valueArray[0], (Integer)valueArray[1], (Integer)valueArray[2])
                           : Blocks.air;
                     }
                  } else {
                     return 0;
                  }
               }
            }
         );
      } catch (Throwable throwable) {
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

      private void expand(int value, int value2, int value3) {
         if (value < this.minX) {
            this.minX = value;
         }

         if (value > this.maxX) {
            this.maxX = value;
         }

         if (value2 < this.minY) {
            this.minY = value2;
         }

         if (value2 > this.maxY) {
            this.maxY = value2;
         }

         if (value3 < this.minZ) {
            this.minZ = value3;
         }

         if (value3 > this.maxZ) {
            this.maxZ = value3;
         }
      }

      public boolean setBlock(int value, int value2, int value3, Block block2, int value4, int value5) {
         if (Math.abs(value) <= 96 && Math.abs(value2) <= 96 && Math.abs(value3) <= 96) {
            long pack2 = StructureLibCapture.pack(value, value2, value3);
            if (block2 != null && block2 != Blocks.air) {
               int idFromBlock = Block.getIdFromBlock(block2);
               if (idFromBlock <= 0) {
                  return false;
               } else {
                  this.cells.put(pack2, new SchematicEditorState.BlockCell(idFromBlock, value4 & 15, null));
                  this.expand(value, value2, value3);
                  return true;
               }
            } else {
               this.cells.remove(pack2);
               this.tiles.remove(pack2);
               return true;
            }
         } else {
            return false;
         }
      }

      public boolean setBlock(int value, int value2, int value3, Block block2) {
         return this.setBlock(value, value2, value3, block2, 0, 2);
      }

      public boolean setBlockMetadataWithNotify(int value, int value2, int value3, int value4, int value5) {
         long pack2 = StructureLibCapture.pack(value, value2, value3);
         SchematicEditorState.BlockCell blockCell = this.cells.get(pack2);
         if (blockCell != null) {
            this.cells.put(pack2, new SchematicEditorState.BlockCell(blockCell.blockId, value4 & 15, blockCell.tileNbt));
            return true;
         } else {
            return false;
         }
      }

      public Block getBlock(int value, int value2, int value3) {
         SchematicEditorState.BlockCell blockCell = this.cells.get(StructureLibCapture.pack(value, value2, value3));
         if (blockCell == null) {
            return Blocks.air;
         } else {
            Block block2 = Block.getBlockById(blockCell.blockId);
            return block2 != null ? block2 : Blocks.air;
         }
      }

      public int getBlockMetadata(int value, int value2, int value3) {
         SchematicEditorState.BlockCell blockCell = this.cells.get(StructureLibCapture.pack(value, value2, value3));
         return blockCell != null ? blockCell.meta : 0;
      }

      public boolean isAirBlock(int value, int value2, int value3) {
         return this.getBlock(value, value2, value3) == Blocks.air;
      }

      public boolean blockExists(int value, int value2, int value3) {
         return true;
      }

      public boolean canPlaceEntityOnSide(Block block2, int value, int value2, int value3, boolean flag, int value4, Entity entity2, ItemStack itemStack) {
         return true;
      }

      public void setTileEntity(int value, int value2, int value3, TileEntity tileEntity) {
         if (tileEntity != null && Math.abs(value) <= 96 && Math.abs(value2) <= 96 && Math.abs(value3) <= 96) {
            try {
               tileEntity.setWorldObj(this);
               tileEntity.xCoord = value;
               tileEntity.yCoord = value2;
               tileEntity.zCoord = value3;
            } catch (Throwable throwable) {
            }

            this.tiles.put(StructureLibCapture.pack(value, value2, value3), tileEntity);
            this.expand(value, value2, value3);
         }
      }

      public TileEntity getTileEntity(int value, int value2, int value3) {
         return this.tiles.get(StructureLibCapture.pack(value, value2, value3));
      }

      public void markBlockForUpdate(int value, int value2, int value3) {
      }

      public void notifyBlockChange(int value, int value2, int value3, Block block2) {
      }

      public boolean spawnEntityInWorld(Entity entity2) {
         return false;
      }

      public void playSoundEffect(double amount, double amount2, double amount3, String text, float amount4, float amount5) {
      }

      public boolean isBlockIndirectlyGettingPowered(int value, int value2, int value3) {
         return false;
      }

      public boolean checkChunksExist(int value, int value2, int value3, int value4, int value5, int value6) {
         return true;
      }

      public boolean doChunksNearChunkExist(int value, int value2, int value3, int value4) {
         return true;
      }

      public int getBlockPowerInput(int value, int value2, int value3) {
         return 0;
      }
   }
}
