package com.ans.autobuilder.compat;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockReed;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.fluids.IFluidBlock;

public class ModTileCompat {
   private static final Set<String> STRIP_ALWAYS = new HashSet<>(
      Arrays.asList(
         "x",
         "y",
         "z",
         "Items",
         "Inventory",
         "inventory",
         "inv",
         "Drops",
         "Buffer",
         "items",
         "ArmorItems",
         "HandItems",
         "Book",
         "RecordItem",
         "LootTable",
         "LootTableSeed",
         "Fluid",
         "mFluid",
         "mStoredSteam",
         "mStoredEnergy",
         "mEUCache",
         "storedEU",
         "energy",
         "Energy",
         "storedEnergy",
         "internalCurrentPower",
         "internalMaxPower",
         "myCurrentPower",
         "storedPower",
         "Tank",
         "Tanks",
         "tanks",
         "tank",
         "mana",
         "Mana",
         "currentMana",
         "manaToGet",
         "Aspects",
         "Essentia",
         "essentia",
         "vis",
         "currentEssence",
         "blood",
         "syphon",
         "orb",
         "storage",
         "cell",
         "cells",
         "fluidInv",
         "patterns",
         "inFilts",
         "outFilts",
         "speedUpgrades",
         "functionUpgrades",
         "inputFilterUpgrades",
         "outputFilterUpgrades",
         "SchematicaVisualState",
         "accessTicks",
         "lidAngle",
         "prevLidAngle",
         "numUsingPlayers"
      )
   );
   private static final Set<String> STRIP_SURVIVAL_ONLY = new HashSet<>(
      Arrays.asList("upgrades", "Upgrades", "mCoverSides", "mCoverData", "covers", "gt.covers", "hasFocus", "lens", "cbAttrList", "StoredItems", "amount")
   );
   private static final Set<String> AE2_PART_STRIP = new HashSet<>(
      Arrays.asList("upgrades", "Upgrades", "patterns", "inv", "Inventory", "Items", "storage", "energy", "internalCurrentPower", "internalMaxPower")
   );
   private static final Map<Class<?>, Method> METHOD_ON_READY = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_ON_LOADED = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_ISSUE_TEXTURE = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_ISSUE_CLIENT = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_UPDATE_CONN = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_MARK_UPDATE = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_AFTER_STATE = new ConcurrentHashMap<>();
   private static final Map<Class<?>, Method> METHOD_ON_CHUNK_LOAD = new ConcurrentHashMap<>();
   private static final Random SAFE_RAND = new Random();
   private static final Method MISSING_METHOD;
   private static volatile Method multipartSendDescMethod;
   private static volatile boolean multipartSendDescChecked = false;

   public static NBTTagCompound captureAndSanitizeTileNbt(TileEntity var0) {
      if (var0 == null) {
         return null;
      } else {
         try {
            NBTTagCompound var1 = new NBTTagCompound();
            var0.writeToNBT(var1);
            return sanitizeTileNbt(var1, true);
         } catch (Throwable var2) {
            return null;
         }
      }
   }

   public static NBTTagCompound sanitizeTileNbt(NBTTagCompound var0, boolean var1) {
      if (var0 == null) {
         return null;
      } else {
         NBTTagCompound var2 = new NBTTagCompound();

         for (String var5 : (Set<String>)var0.func_150296_c()) {
            if (!STRIP_ALWAYS.contains(var5)
               && (!var5.startsWith("mFluid") || var5.length() > 8)
               && (var1 || !STRIP_SURVIVAL_ONLY.contains(var5) && !var5.startsWith("facade:"))) {
               NBTBase var6 = var0.getTag(var5);
               if (var6 != null) {
                  if ((var5.startsWith("def:") || var5.startsWith("extra:")) && var6 instanceof NBTTagCompound) {
                     var2.setTag(var5, sanitizeCompoundExcluding((NBTTagCompound)var6, AE2_PART_STRIP));
                  } else if ("subTileCmp".equals(var5) && var6 instanceof NBTTagCompound) {
                     var2.setTag(var5, sanitizeCompoundExcluding((NBTTagCompound)var6, STRIP_ALWAYS));
                  } else if ("conduits".equals(var5) && var6 instanceof NBTTagList) {
                     NBTTagList var7 = (NBTTagList)var6;
                     NBTTagList var8 = new NBTTagList();

                     for (int var9 = 0; var9 < var7.tagCount(); var9++) {
                        NBTTagCompound var10 = var7.getCompoundTagAt(var9);
                        var8.appendTag(sanitizeCompoundExcluding(var10, STRIP_ALWAYS));
                     }

                     var2.setTag(var5, var8);
                  } else if ("isRunning".equals(var5) && var0.hasKey("currentEssence")) {
                     var2.setBoolean("isRunning", false);
                  } else {
                     var2.setTag(var5, var6.copy());
                  }
               }
            }
         }

         return var2;
      }
   }

   private static NBTTagCompound sanitizeCompoundExcluding(NBTTagCompound var0, Set<String> var1) {
      NBTTagCompound var2 = new NBTTagCompound();

      for (String var5 : (Set<String>)var0.func_150296_c()) {
         if (!var1.contains(var5)) {
            NBTBase var6 = var0.getTag(var5);
            if (var6 != null) {
               var2.setTag(var5, var6.copy());
            }
         }
      }

      return var2;
   }

   public static List<ItemStack> resolveItemStacks(Block var0, int var1, NBTTagCompound var2) {
      if (var0 != null && var0 != Blocks.air) {
         if (var2 != null && isGregTechMachineBlock(var0)) {
            Item var3 = Item.getItemFromBlock(var0);
            if (var3 != null) {
               if (var2.hasKey("mID")) {
                  int var4 = var2.getInteger("mID");
                  if (var4 > 0) {
                     return Collections.singletonList(new ItemStack(var3, 1, var4));
                  }
               }


            }
         }

         if (var2 != null && isAE2CableBus(var0, var2)) {
            ArrayList var13 = new ArrayList();

            for (int var19 = 0; var19 <= 6; var19++) {
               String var5 = "def:" + var19;
               if (var2.hasKey(var5, 10)) {
                  NBTTagCompound var6 = var2.getCompoundTag(var5);
                  ItemStack var7 = ItemStack.loadItemStackFromNBT(var6);
                  if (var7 != null && var7.getItem() != null) {
                     var13.add(new ItemStack(var7.getItem(), 1, var7.getItemDamage()));
                  }
               }
            }

            return var13;
         } else {
            if (var2 != null && isForgeMultipart(var0, var2)) {
               List var10 = resolveMultipartStacks(var2);
               if (!var10.isEmpty()) {
                  return var10;
               }
            }

            Item var11 = Item.getItemFromBlock(var0);
            if (isGregTechFrameBlock(var0)) {
               if (var11 == null) {
                  return Collections.emptyList();
               } else {
                  int var18 = var1 > 15 ? var1 : 305;
                  return Collections.singletonList(new ItemStack(var11, 1, var18));
               }
            } else if (isChiselBlock(var0)) {
               if (var11 == null) {
                  return Collections.emptyList();
               } else {
                  int var17 = var1 & 15;
                  if (var2 != null && var2.hasKey("variation")) {
                     var17 = var2.getInteger("variation") & 15;
                  }

                  return Collections.singletonList(new ItemStack(var11, 1, var17));
               }
            } else if (var11 == null) {
               if (!isPlaceableFromDrop(var0)) {
                  return Collections.emptyList();
               }

               try {
                  var11 = var0.getItemDropped(var1, SAFE_RAND, 0);
               } catch (Throwable var9) {
                  var11 = null;
               }

               if (var11 == null) {
                  return Collections.emptyList();
               } else {
                  int var16 = 0;

                  try {
                     var16 = var0.damageDropped(var1);
                  } catch (Throwable var8) {
                  }

                  return Collections.singletonList(new ItemStack(var11, 1, var16));
               }
            } else {
               int var15 = isGregTechGroupBlock(var0) ? var1 & 15 : var0.damageDropped(var1);
               return Collections.singletonList(new ItemStack(var11, 1, var15));
            }
         }
      } else {
         return Collections.emptyList();
      }
   }

   /** Meta that survival may place: growth, stacked layers and contents are not paid for by one item. */
   public static int survivalMeta(Block block, int meta) {
      return block == Blocks.snow_layer || block == Blocks.cauldron || block == Blocks.flower_pot || block instanceof BlockCrops
            || block instanceof BlockStem || block == Blocks.nether_wart || block == Blocks.cocoa ? meta & (block == Blocks.cocoa ? 3 : 0) : meta;
   }

   /** Vanilla blocks without their own ItemBlock that break into what was paid for them. */
   private static boolean isPlaceableFromDrop(Block block) {
      return Arrays.<Block>asList(Blocks.redstone_wire, Blocks.unpowered_repeater, Blocks.powered_repeater, Blocks.unpowered_comparator,
            Blocks.powered_comparator, Blocks.reeds, Blocks.cake, Blocks.bed, Blocks.wooden_door, Blocks.iron_door, Blocks.flower_pot,
            Blocks.cauldron, Blocks.brewing_stand, Blocks.skull, Blocks.standing_sign, Blocks.wall_sign, Blocks.tripwire, Blocks.wheat,
            Blocks.nether_wart, Blocks.pumpkin_stem, Blocks.melon_stem, Blocks.lit_redstone_lamp, Blocks.unlit_redstone_torch).contains(block);
   }

   public static boolean isLiquidBlock(Block var0) {
      if (var0 == null) {
         return false;
      } else if (!(var0 instanceof BlockLiquid) && !(var0 instanceof IFluidBlock)) {
         try {
            return var0.getMaterial() != null && var0.getMaterial().isLiquid();
         } catch (Throwable var2) {
            return false;
         }
      } else {
         return true;
      }
   }

   public static boolean isSupportDependent(Block var0) {
      return var0 == null
         ? false
         : var0 instanceof BlockTorch
            || var0 instanceof BlockDoor
            || var0 instanceof BlockRedstoneWire
            || var0 instanceof BlockRedstoneDiode
            || var0 instanceof BlockLever
            || var0 instanceof BlockButton
            || var0 instanceof BlockBasePressurePlate
            || var0 instanceof BlockRailBase
            || var0 instanceof BlockLadder
            || var0 instanceof BlockSign
            || var0 instanceof BlockTripWire
            || var0 instanceof BlockTripWireHook
            || var0 instanceof BlockCarpet
            || var0 instanceof BlockSnow
            || var0 instanceof BlockFlower
            || var0 instanceof BlockCrops
            || var0 instanceof BlockReed
            || var0 instanceof BlockVine;
   }

   public static boolean isChiselBlock(Block var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getClass().getName().toLowerCase();
         if (!var1.contains("chisel") && !var1.contains("carvable")) {
            try {
               UniqueIdentifier var2 = GameRegistry.findUniqueIdentifierFor(var0);
               if (var2 != null && var2.modId != null) {
                  String var3 = var2.modId.toLowerCase();
                  return "chisel".equals(var3) || "chisel2".equals(var3);
               }
            } catch (Throwable var4) {
            }

            return false;
         } else {
            return true;
         }
      }
   }

   public static boolean isGregTechFrameBlock(Block var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = Block.blockRegistry.getNameForObject(var0);
         if ("gregtech:gt.blockframes".equals(var1)) {
            return true;
         } else {
            String var2 = var0.getClass().getName();
            return var2.contains("Block_Frames") || var2.contains("GT_Block_Frames");
         }
      }
   }

   public static void placeItemBlock(World var0, EntityPlayer var1, int var2, int var3, int var4, Block var5, int var6, ItemStack var7) {
      if (var0 != null && var5 != null) {
         if (var7 != null && var7.getItem() instanceof ItemBlock) {
            try {
               ItemBlock var8 = (ItemBlock)var7.getItem();
               if (var8.placeBlockAt(var7, var1, var0, var2, var3, var4, 1, 0.5F, 0.5F, 0.5F, var7.getItemDamage())) {
                  return;
               }
            } catch (Throwable var9) {
            }
         } else {
            var0.setBlock(var2, var3, var4, var5, var6 & 15, 2);
         }
      }
   }

   public static boolean isGregTechGroupBlock(Block var0) {
      if (isGregTechMachineBlock(var0)) {
         return true;
      } else {
         try {
            UniqueIdentifier var1 = GameRegistry.findUniqueIdentifierFor(var0);
            if (var1 != null && var1.modId != null) {
               String var2 = var1.modId;
               return "gregtech".equals(var2)
                  || "miscutils".equals(var2)
                  || "gtPlusPlus".equals(var2)
                  || "tectech".equals(var2)
                  || "goodgenerator".equals(var2)
                  || "bartworks".equals(var2);
            }
         } catch (Throwable var3) {
         }

         return false;
      }
   }

   public static boolean isGregTechMachineBlock(Block var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getClass().getName();
         if (!var1.startsWith("gregtech.")
            && !var1.startsWith("gtPlusPlus.")
            && !var1.startsWith("tectech.")
            && !var1.startsWith("goodgenerator.")
            && !var1.startsWith("bartworks.")) {
            try {
               UniqueIdentifier var2 = GameRegistry.findUniqueIdentifierFor(var0);
               if (var2 != null && "gregtech".equals(var2.modId)) {
                  return true;
               }
            } catch (Throwable var3) {
            }

            return false;
         } else {
            return true;
         }
      }
   }

   private static boolean isForgeMultipart(Block var0, NBTTagCompound var1) {
      return var0 != null && var0.getClass().getName().startsWith("codechicken.multipart.")
         ? true
         : var1 != null && "savedMultipart".equals(var1.getString("id")) && var1.hasKey("parts");
   }

   private static List<ItemStack> resolveMultipartStacks(NBTTagCompound var0) {
      ArrayList var1 = new ArrayList();

      try {
         TileEntity var2 = TileEntity.createAndLoadEntity(var0);
         if (var2 == null) {
            return var1;
         }

         Method var3 = var2.getClass().getMethod("jPartList");
         Object var4 = var3.invoke(var2);
         if (var4 instanceof Iterable) {
            for (Object var6 : (Iterable)var4) {
               if (var6 != null) {
                  try {
                     Method var7 = var6.getClass().getMethod("pickItem", MovingObjectPosition.class);
                     Object var8 = var7.invoke(var6, (Object[])null);
                     if (var8 instanceof ItemStack) {
                        ItemStack var9 = (ItemStack)var8;
                        if (var9.getItem() != null) {
                           var1.add(var9.copy());
                        }
                     }
                  } catch (Throwable var10) {
                  }
               }
            }
         }
      } catch (Throwable var11) {
      }

      return var1;
   }

   private static boolean isAE2CableBus(Block var0, NBTTagCompound var1) {
      String var2 = var0.getClass().getName();
      return var2.contains("BlockCableBus") ? true : var1.hasKey("def:6") || var1.hasKey("def:0") || var1.hasKey("def:1");
   }

   public static void placeBlockSilent(World var0, int var1, int var2, int var3, Block var4, int var5) {
      if (var0 != null && var4 != null) {
         if (var2 >= 0 && var2 < 256) {
            try {
               Chunk var6 = var0.getChunkFromChunkCoords(var1 >> 4, var3 >> 4);
               if (var6 != null) {
                  ExtendedBlockStorage[] var7 = var6.getBlockStorageArray();
                  int var8 = var2 >> 4;
                  ExtendedBlockStorage var9 = var7[var8];
                  if (var9 == null && var4 != Blocks.air) {
                     var9 = new ExtendedBlockStorage(var8 << 4, !var0.provider.hasNoSky);
                     var7[var8] = var9;
                  }

                  if (var9 != null) {
                     int var10 = var1 & 15;
                     int var11 = var2 & 15;
                     int var12 = var3 & 15;
                     var0.removeTileEntity(var1, var2, var3);
                     var9.func_150818_a(var10, var11, var12, var4);
                     var9.setExtBlockMetadata(var10, var11, var12, var5 & 15);
                     var6.setChunkModified();
                     var0.func_147451_t(var1, var2, var3);
                     var0.markBlockForUpdate(var1, var2, var3);
                     return;
                  }
               }
            } catch (Throwable var13) {
            }

            var0.setBlock(var1, var2, var3, var4, var5 & 15, 2);
         }
      }
   }

   public static void initClientSchematicWorld(World var0) {
      if (var0 != null) {
         try {
            List var1 = var0.loadedTileEntityList;
            if (var1 == null) {
               return;
            }

            for (int var2 = 0; var2 < var1.size(); var2++) {
               TileEntity var3 = (TileEntity)var1.get(var2);
               if (var3 != null) {
                  try {
                     var3.setWorldObj(var0);
                     var3.validate();
                     invokePostRestoreHooks(var0, var3.xCoord, var3.yCoord, var3.zCoord, var3, new NBTTagCompound());
                  } catch (Throwable var5) {
                  }
               }
            }
         } catch (Throwable var6) {
         }
      }
   }

   private static boolean isAllowedAE2CablePart(Item var0) {
      if (var0 == null || !var0.getClass().getName().startsWith("appeng.")) {
         return false;
      }
      Class<?> c = var0.getClass();
      while (c != null) {
         for (Class<?> iface : c.getInterfaces()) {
            String n = iface.getName();
            if ("appeng.api.parts.IPartItem".equals(n) || "appeng.facade.IFacadeItem".equals(n)) {
               return true;
            }
         }
         c = c.getSuperclass();
      }
      return false;
   }

   public static NBTTagCompound validatedBuildTile(Block var0, NBTTagCompound var1) {
      if (var1 != null && var0 != null) {
         NBTTagCompound var2 = new NBTTagCompound();
         String var3 = var0.getClass().getName();
         if (var3.contains("BlockCableBus") && var3.startsWith("appeng.")) {
            for (int var8 = 0; var8 <= 6; var8++) {
               String var10 = "def:" + var8;
               if (var1.hasKey(var10, 10)) {
                  ItemStack var11 = ItemStack.loadItemStackFromNBT(var1.getCompoundTag(var10));
                  if (var11 == null || !isAllowedAE2CablePart(var11.getItem())) {
                     return null;
                  }

                  var11 = new ItemStack(var11.getItem(), 1, var11.getItemDamage());
                  NBTTagCompound var13 = new NBTTagCompound();
                  var11.writeToNBT(var13);
                  var2.setTag(var10, var13);
               }
            }

            return var2.hasNoTags() ? null : var2;
         } else {
            String var4 = Block.blockRegistry.getNameForObject(var0);
            if ("gregtech:gt.blockmachines".equals(String.valueOf(var4)) && var1.hasKey("mID")) {
               int var9 = var1.getInteger("mID");
               if (var9 > 0 && var9 <= 32767) {
                  var2.setShort("mID", (short)var9);
                  if (var1.hasKey("mFacing")) {
                     var2.setByte("mFacing", (byte)Math.max(0, Math.min(5, var1.getInteger("mFacing"))));
                  }

                  if (var1.hasKey("mColor")) {
                     var2.setByte("mColor", (byte)Math.max(0, Math.min(16, var1.getInteger("mColor"))));
                  }

                  if (var1.hasKey("mConnections")) {
                     var2.setByte("mConnections", (byte)(var1.getInteger("mConnections") & 63));
                  }

                  return var2;
               } else {
                  return null;
               }
            } else if (!(var0 instanceof BlockSign)) {
               return null;
            } else {
               for (int var5 = 1; var5 <= 4; var5++) {
                  String var6 = "Text" + var5;
                  String var7 = var1.getString(var6);
                  var2.setString(var6, var7.substring(0, Math.min(var7.length(), 15)));
               }

               return var2;
            }
         }
      } else {
         return null;
      }
   }

   public static boolean applyValidatedBuildTile(World var0, int var1, int var2, int var3, Block var4, NBTTagCompound var5) {
      if (var0 != null && var5 != null && var0.getBlock(var1, var2, var3) == var4) {
         try {
            TileEntity var6 = var0.getTileEntity(var1, var2, var3);
            if (var6 == null) {
               return false;
            } else {
               NBTTagCompound var7 = new NBTTagCompound();
               var6.writeToNBT(var7);
               var5.setString("id", var7.getString("id"));
               var5.setInteger("x", var1);
               var5.setInteger("y", var2);
               var5.setInteger("z", var3);
               var6.readFromNBT(var5);
               var6.markDirty();
               invokePostRestoreHooks(var0, var1, var2, var3, var6, var5);
               var0.markBlockForUpdate(var1, var2, var3);
               return true;
            }
         } catch (Throwable var8) {
            FMLLog.warning("[ANS] Tile restoration failed [%s]: %s", new Object[]{var4, var8.getClass().getSimpleName()});
            return false;
         }
      } else {
         return false;
      }
   }

   public static void assignGregTechOwner(World world, int x, int y, int z, Block block, net.minecraft.entity.player.EntityPlayerMP player) {
      if (world == null || player == null || !isGregTechMachineBlock(block)) {
         return;
      }
      try {
         TileEntity te = world.getTileEntity(x, y, z);
         if (te == null) {
            return;
         }
         java.util.UUID uuid = player.getUniqueID();
         String name = player.getCommandSenderName();
         boolean updated = false;
         try {
            java.lang.reflect.Method mUuid = te.getClass().getMethod("setOwnerUuid", java.util.UUID.class);
            mUuid.invoke(te, uuid);
            updated = true;
         } catch (NoSuchMethodException ignored) {
         }
         try {
            java.lang.reflect.Method mName = te.getClass().getMethod("setOwnerName", String.class);
            mName.invoke(te, name);
            updated = true;
         } catch (NoSuchMethodException ignored) {
         }
         if (updated) {
            te.markDirty();
            world.markBlockForUpdate(x, y, z);
         }
      } catch (Throwable err) {
         FMLLog.warning("[ANS] Failed to assign GregTech owner at (%d,%d,%d): %s", x, y, z, err.getClass().getSimpleName());
      }
   }

   public static void applyTileEntity(World var0, int var1, int var2, int var3, Block var4, int var5, NBTTagCompound var6, boolean var7) {
      if (var0 != null && var6 != null) {
         NBTTagCompound var8 = sanitizeTileNbt(var6, var7);
         var8.setInteger("x", var1);
         var8.setInteger("y", var2);
         var8.setInteger("z", var3);
         TileEntity var9 = null;

         try {
            if (var8.hasKey("id")) {
               var9 = TileEntity.createAndLoadEntity(var8);
            }
         } catch (Throwable var13) {
            var9 = null;
         }

         if (var9 == null) {
            try {
               if (var4.hasTileEntity(var5)) {
                  var9 = var4.createTileEntity(var0, var5);
                  if (var9 != null) {
                     var9.readFromNBT(var8);
                  }
               }
            } catch (Throwable var12) {
               var9 = null;
            }
         }

         if (var9 == null) {
            var9 = var0.getTileEntity(var1, var2, var3);
            if (var9 != null) {
               try {
                  var9.readFromNBT(var8);
               } catch (Throwable var11) {
               }
            }
         }

         if (var9 != null) {
            var9.xCoord = var1;
            var9.yCoord = var2;
            var9.zCoord = var3;
            var9.setWorldObj(var0);
            var9.validate();
            var0.setTileEntity(var1, var2, var3, var9);
            var9.markDirty();
            invokePostRestoreHooks(var0, var1, var2, var3, var9, var8);
            var0.markBlockForUpdate(var1, var2, var3);
         }
      }
   }

   private static void invokePostRestoreHooks(World var0, int var1, int var2, int var3, TileEntity var4, NBTTagCompound var5) {
      Class var6 = var4.getClass();
      String var7 = var6.getName();
      if (var7.startsWith("gregtech.")
         || var7.startsWith("gtPlusPlus.")
         || var7.startsWith("tectech.")
         || var7.startsWith("goodgenerator.")
         || var7.startsWith("bartworks.")) {
         invokeNoArg(var4, findMethod(var6, "issueTextureUpdate", METHOD_ISSUE_TEXTURE));
         invokeNoArg(var4, findMethod(var6, "issueClientUpdate", METHOD_ISSUE_CLIENT));

         try {
            Method var16 = findMethod(var6, "getMetaTileEntity", METHOD_ON_LOADED);
            if (var16 != null) {
               Object var18 = var16.invoke(var4);
               if (var18 != null) {
                  Method var10 = findMethod(var18.getClass(), "onFirstTick", METHOD_ON_READY);
                  if (var10 != null) {
                  }
               }
            }
         } catch (Throwable var14) {
         }

         var0.notifyBlocksOfNeighborChange(var1, var2, var3, var0.getBlock(var1, var2, var3));

         try {
            Field var17 = findFieldInHierarchy(var6, "mConnections");
            if (var17 != null && var5.hasKey("mConnections")) {
               byte var19 = var5.getByte("mConnections");
               if (var17.getType() == byte.class) {
                  var17.setByte(var4, var19);
               } else if (var17.getType() == int.class) {
                  var17.setInt(var4, var19 & 255);
               }
            }
         } catch (Throwable var13) {
         }
      } else if (var7.startsWith("appeng.") || var7.startsWith("com.glodblock.")) {
         invokeNoArg(var4, findMethod(var6, "onReady", METHOD_ON_READY));
         invokeNoArg(var4, findMethod(var6, "updateConnections", METHOD_UPDATE_CONN));
         invokeNoArg(var4, findMethod(var6, "markForUpdate", METHOD_MARK_UPDATE));
      } else if (var7.startsWith("ic2.")) {
         invokeNoArg(var4, findMethod(var6, "onLoaded", METHOD_ON_LOADED));
      } else if (var7.startsWith("crazypants.enderio.")) {
         try {
            Field var15 = findFieldInHierarchy(var6, "collidablesDirty");
            if (var15 != null) {
               var15.setBoolean(var4, true);
            }

            Field var9 = findFieldInHierarchy(var6, "connectorsDirty");
            if (var9 != null) {
               var9.setBoolean(var4, true);
            }
         } catch (Throwable var11) {
         }
      } else if (!var7.startsWith("buildcraft.") && !var7.startsWith("logisticspipes.")) {
         if (!var7.toLowerCase().contains("chisel") && !var7.toLowerCase().contains("carvable")) {
            if (var7.startsWith("codechicken.multipart.")) {
               invokeNoArg(var4, findMethod(var6, "onChunkLoad", METHOD_ON_CHUNK_LOAD));

               try {
                  if (!multipartSendDescChecked) {
                     multipartSendDescChecked = true;
                     Class var8 = Class.forName("codechicken.multipart.MultipartHelper");
                     multipartSendDescMethod = var8.getMethod("sendDescPacket", World.class, TileEntity.class);
                  }

                  if (multipartSendDescMethod != null) {
                     multipartSendDescMethod.invoke(null, var0, var4);
                  }
               } catch (Throwable var12) {
               }
            }
         } else {
            var0.markBlockForUpdate(var1, var2, var3);
         }
      } else {
         invokeNoArg(var4, findMethod(var6, "afterStateUpdated", METHOD_AFTER_STATE));
      }
   }

   private static Method findMethod(Class<?> var0, String var1, Map<Class<?>, Method> var2) {
      Method var3 = (Method)var2.get(var0);
      if (var3 == MISSING_METHOD) {
         return null;
      } else if (var3 != null) {
         return var3;
      } else {
         for (Class var4 = var0; var4 != null && var4 != Object.class; var4 = var4.getSuperclass()) {
            try {
               Method var5 = var4.getDeclaredMethod(var1);
               var5.setAccessible(true);
               var2.put(var0, var5);
               return var5;
            } catch (NoSuchMethodException var6) {
            } catch (Throwable var7) {
               break;
            }
         }

         if (MISSING_METHOD != null) {
            var2.put(var0, MISSING_METHOD);
         }

         return null;
      }
   }

   private static Field findFieldInHierarchy(Class<?> var0, String var1) {
      Class var2 = var0;

      while (var2 != null && var2 != Object.class) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3;
         } catch (NoSuchFieldException var4) {
            var2 = var2.getSuperclass();
         } catch (Throwable var5) {
            return null;
         }
      }

      return null;
   }

   private static void invokeNoArg(Object var0, Method var1) {
      if (var1 != null) {
         try {
            var1.invoke(var0);
         } catch (Throwable var3) {
         }
      }
   }

   static {
      Method var0 = null;

      try {
         var0 = Object.class.getDeclaredMethod("toString");
      } catch (Throwable var2) {
      }

      MISSING_METHOD = var0;
   }
}
