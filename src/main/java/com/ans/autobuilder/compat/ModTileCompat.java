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
import net.minecraft.block.BlockBed;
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
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.ForgeDirection;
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

   public static NBTTagCompound captureAndSanitizeTileNbt(TileEntity tile) {
      if (tile == null) {
         return null;
      } else {
         try {
            NBTTagCompound tag = new NBTTagCompound();
            tile.writeToNBT(tag);
            return sanitizeTileNbt(tag, true);
         } catch (Throwable ex) {
            return null;
         }
      }
   }

   public static NBTTagCompound sanitizeTileNbt(NBTTagCompound tag, boolean flag) {
      if (tag == null) {
         return null;
      } else {
         NBTTagCompound tag2 = new NBTTagCompound();

         for (String text : (Set<String>)tag.func_150296_c()) {
            if (!STRIP_ALWAYS.contains(text)
               && (!text.startsWith("mFluid") || text.length() > 8)
               && (flag || !STRIP_SURVIVAL_ONLY.contains(text) && !text.startsWith("facade:"))) {
               NBTBase tag3 = tag.getTag(text);
               if (tag3 != null) {
                  if ((text.startsWith("def:") || text.startsWith("extra:")) && tag3 instanceof NBTTagCompound) {
                     tag2.setTag(text, sanitizeCompoundExcluding((NBTTagCompound)tag3, AE2_PART_STRIP));
                  } else if ("subTileCmp".equals(text) && tag3 instanceof NBTTagCompound) {
                     tag2.setTag(text, sanitizeCompoundExcluding((NBTTagCompound)tag3, STRIP_ALWAYS));
                  } else if ("conduits".equals(text) && tag3 instanceof NBTTagList) {
                     NBTTagList list = (NBTTagList)tag3;
                     NBTTagList list2 = new NBTTagList();

                     for (int i = 0; i < list.tagCount(); i++) {
                        NBTTagCompound compoundTagAt = list.getCompoundTagAt(i);
                        list2.appendTag(sanitizeCompoundExcluding(compoundTagAt, STRIP_ALWAYS));
                     }

                     tag2.setTag(text, list2);
                  } else if ("isRunning".equals(text) && tag.hasKey("currentEssence")) {
                     tag2.setBoolean("isRunning", false);
                  } else {
                     tag2.setTag(text, tag3.copy());
                  }
               }
            }
         }

         return tag2;
      }
   }

   private static NBTTagCompound sanitizeCompoundExcluding(NBTTagCompound tag, Set<String> set) {
      NBTTagCompound tag2 = new NBTTagCompound();

      for (String text : (Set<String>)tag.func_150296_c()) {
         if (!set.contains(text)) {
            NBTBase tag3 = tag.getTag(text);
            if (tag3 != null) {
               tag2.setTag(text, tag3.copy());
            }
         }
      }

      return tag2;
   }

   public static List<ItemStack> resolveItemStacks(Block block, int value, NBTTagCompound tag) {
      if (block != null && block != Blocks.air) {
         if (ArchCraft.isShape(block)) {
            return tag == null ? Collections.<ItemStack>emptyList() : ArchCraft.cost(block, tag);
         }
         if (tag != null && isGregTechMachineBlock(block)) {
            Item item = Item.getItemFromBlock(block);
            if (item != null) {
               if (tag.hasKey("mID")) {
                  int mID = tag.getInteger("mID");
                  if (mID > 0) {
                     return Collections.singletonList(new ItemStack(item, 1, mID));
                  }
               }


            }
         }

         if (tag != null && isAE2CableBus(block, tag)) {
            ArrayList list = new ArrayList();

            for (int i = 0; i <= 6; i++) {
               String text = "def:" + i;
               if (tag.hasKey(text, 10)) {
                  NBTTagCompound compoundTag = tag.getCompoundTag(text);
                  ItemStack stack = ItemStack.loadItemStackFromNBT(compoundTag);
                  if (stack != null && stack.getItem() != null) {
                     list.add(new ItemStack(stack.getItem(), 1, stack.getItemDamage()));
                  }
               }
            }

            return list;
         } else {
            if (tag != null && isForgeMultipart(block, tag)) {
               List list = resolveMultipartStacks(tag);
               if (!list.isEmpty()) {
                  return list;
               }
            }

            ItemStack vanilla = vanillaCost(block);
            if (vanilla != null) {
               return Collections.singletonList(vanilla);
            }
            if (block instanceof BlockSlab && block.isOpaqueCube()) {
               // A double slab has no item players can get: it is paid for with the two slabs it drops.
               Item slab = block.getItemDropped(value, SAFE_RAND, 0);
               return slab == null
                  ? Collections.<ItemStack>emptyList()
                  : Arrays.asList(new ItemStack(slab, 1, block.damageDropped(value)), new ItemStack(slab, 1, block.damageDropped(value)));
            }

            Item item = Item.getItemFromBlock(block);
            if (isGregTechFrameBlock(block)) {
               if (item == null) {
                  return Collections.emptyList();
               } else {
                  int value2 = value > 15 ? value : 305;
                  return Collections.singletonList(new ItemStack(item, 1, value2));
               }
            } else if (isChiselBlock(block) && !(block instanceof BlockStairs)) { // the meta of stairs is their facing
               if (item == null) {
                  return Collections.emptyList();
               } else {
                  int value2 = value & 15;
                  if (tag != null && tag.hasKey("variation")) {
                     value2 = tag.getInteger("variation") & 15;
                  }

                  return Collections.singletonList(new ItemStack(item, 1, value2));
               }
            } else if (item == null) {
               if (!isPlaceableFromDrop(block)) {
                  return Collections.emptyList();
               }

               try {
                  item = block.getItemDropped(value, SAFE_RAND, 0);
               } catch (Throwable ex) {
                  item = null;
               }

               if (item == null) {
                  return Collections.emptyList();
               } else {
                  int value2 = 0;

                  try {
                     value2 = block.damageDropped(value);
                  } catch (Throwable ex) {
                  }

                  return Collections.singletonList(new ItemStack(item, 1, value2));
               }
            } else {
               int value2 = isGregTechGroupBlock(block) ? value & 15 : block.damageDropped(value);
               return Collections.singletonList(new ItemStack(item, 1, value2));
            }
         }
      } else {
         return Collections.emptyList();
      }
   }

   /** Vanilla blocks whose own item players cannot get, or that drop nothing, with the item that places them. */
   private static ItemStack vanillaCost(Block block) {
      Item item = block == Blocks.lit_furnace ? Item.getItemFromBlock(Blocks.furnace)
         : block == Blocks.farmland ? Item.getItemFromBlock(Blocks.dirt)
         : block == Blocks.carrots ? Items.carrot
         : block == Blocks.potatoes ? Items.potato
         : block == Blocks.cocoa ? Items.dye
         : block == Blocks.nether_wart ? Items.nether_wart
         : block == Blocks.pumpkin_stem ? Items.pumpkin_seeds
         : block == Blocks.melon_stem ? Items.melon_seeds
         : block == Blocks.cake ? Items.cake : null;
      return item == null ? null : new ItemStack(item, 1, block == Blocks.cocoa ? 3 : 0);
   }

   /** Upper door half or bed head: paid for together with the first half. */
   public static boolean isSecondHalf(Block block, int meta) {
      return (block instanceof BlockDoor || block instanceof BlockBed) && (meta & 8) != 0;
   }

   /** Where the paid half of this door or bed belongs. */
   public static ChunkCoordinates firstHalf(int x, int y, int z, Block block, int meta) {
      if (block instanceof BlockDoor) {
         return new ChunkCoordinates(x, y - 1, z);
      }
      int[] head = BlockBed.field_149981_a[meta & 3];
      return new ChunkCoordinates(x - head[0], y, z - head[1]);
   }

   /** True when the paid half of this door or bed already stands in the world. */
   public static boolean hasFirstHalf(World world, int x, int y, int z, Block block, int meta) {
      ChunkCoordinates at = firstHalf(x, y, z, block, meta);
      int found = world.getBlockMetadata(at.posX, at.posY, at.posZ);
      return world.getBlock(at.posX, at.posY, at.posZ) == block && (block instanceof BlockDoor ? (found & 8) == 0 : found == (meta & 3));
   }

   /** Vanilla containers keep only their facing in the meta, so the schematic's value costs nothing extra. */
   public static void restoreFacing(World world, int x, int y, int z, int meta) {
      if (Arrays.<Block>asList(Blocks.furnace, Blocks.lit_furnace, Blocks.chest, Blocks.trapped_chest, Blocks.ender_chest,
            Blocks.hopper, Blocks.dispenser, Blocks.dropper).contains(world.getBlock(x, y, z))) {
         world.setBlockMetadataWithNotify(x, y, z, meta & 7, 2);
      } else {
         restoreModdedFacing(world, x, y, z, meta);
      }
   }

   /** Other mods' rotatable blocks get their meta back only when it does not change what the block costs. */
   private static void restoreModdedFacing(World world, int x, int y, int z, int meta) {
      Block block = world.getBlock(x, y, z);
      int placed = world.getBlockMetadata(x, y, z);
      if (placed == meta || isGregTechGroupBlock(block)) {
         return;
      }
      try {
         ForgeDirection[] rotations = block.getValidRotations(world, x, y, z);
         if (rotations != null && rotations.length > 0 && samePrice(resolveItemStacks(block, meta, null), resolveItemStacks(block, placed, null))) {
            world.setBlockMetadataWithNotify(x, y, z, meta, 2);
         }
      } catch (RuntimeException | LinkageError ex) {
         // The block stays as its own item placed it.
      }
   }

   private static boolean samePrice(List<ItemStack> a, List<ItemStack> b) {
      if (a.size() != b.size()) {
         return false;
      }
      for (int i = 0; i < a.size(); i++) {
         if (!ItemStack.areItemStacksEqual(a.get(i), b.get(i))) {
            return false;
         }
      }
      return true;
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

   public static boolean isLiquidBlock(Block block) {
      if (block == null) {
         return false;
      } else if (!(block instanceof BlockLiquid) && !(block instanceof IFluidBlock)) {
         try {
            return block.getMaterial() != null && block.getMaterial().isLiquid();
         } catch (Throwable ex) {
            return false;
         }
      } else {
         return true;
      }
   }

   public static boolean isSupportDependent(Block block) {
      return block == null
         ? false
         : block instanceof BlockTorch
            || block instanceof BlockDoor
            || block instanceof BlockRedstoneWire
            || block instanceof BlockRedstoneDiode
            || block instanceof BlockLever
            || block instanceof BlockButton
            || block instanceof BlockBasePressurePlate
            || block instanceof BlockRailBase
            || block instanceof BlockLadder
            || block instanceof BlockSign
            || block instanceof BlockTripWire
            || block instanceof BlockTripWireHook
            || block instanceof BlockCarpet
            || block instanceof BlockSnow
            || block instanceof BlockFlower
            || block instanceof BlockCrops
            || block instanceof BlockReed
            || block instanceof BlockVine;
   }

   public static boolean isChiselBlock(Block block) {
      if (block == null) {
         return false;
      } else {
         String lowerCase = block.getClass().getName().toLowerCase(java.util.Locale.ROOT);
         if (!lowerCase.contains("chisel") && !lowerCase.contains("carvable")) {
            try {
               UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(block);
               if (uniqueIdentifier != null && uniqueIdentifier.modId != null) {
                  String text = uniqueIdentifier.modId.toLowerCase(java.util.Locale.ROOT);
                  return "chisel".equals(text) || "chisel2".equals(text);
               }
            } catch (Throwable ex) {
            }

            return false;
         } else {
            return true;
         }
      }
   }

   public static boolean isGregTechFrameBlock(Block block) {
      if (block == null) {
         return false;
      } else {
         String nameForObject = Block.blockRegistry.getNameForObject(block);
         if ("gregtech:gt.blockframes".equals(nameForObject)) {
            return true;
         } else {
            String name = block.getClass().getName();
            return name.contains("Block_Frames") || name.contains("GT_Block_Frames");
         }
      }
   }

   public static boolean placeItemBlock(World world, EntityPlayer player, int value, int value2, int value3, Block block, int value4, ItemStack stack) {
      if (world != null && block != null) {
         if (stack != null && stack.getItem() instanceof ItemBlock) {
            try {
               ItemBlock itemBlock = (ItemBlock)stack.getItem();
               if (itemBlock.placeBlockAt(stack, player, world, value, value2, value3, 1, 0.5F, 0.5F, 0.5F, stack.getItemDamage())) {
                  return true;
               }
            } catch (Throwable ex) {
            }
         } else {
            return world.setBlock(value, value2, value3, block, value4 & 15, 2);
         }
      }

      return false;
   }

   public static boolean isGregTechGroupBlock(Block block) {
      if (isGregTechMachineBlock(block)) {
         return true;
      } else {
         try {
            UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(block);
            if (uniqueIdentifier != null && uniqueIdentifier.modId != null) {
               String text = uniqueIdentifier.modId;
               return "gregtech".equals(text)
                  || "miscutils".equals(text)
                  || "gtPlusPlus".equals(text)
                  || "tectech".equals(text)
                  || "goodgenerator".equals(text)
                  || "bartworks".equals(text);
            }
         } catch (Throwable ex) {
         }

         return false;
      }
   }

   public static boolean isGregTechMachineBlock(Block block) {
      if (block == null) {
         return false;
      } else {
         String name = block.getClass().getName();
         if (!name.startsWith("gregtech.")
            && !name.startsWith("gtPlusPlus.")
            && !name.startsWith("tectech.")
            && !name.startsWith("goodgenerator.")
            && !name.startsWith("bartworks.")) {
            try {
               UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(block);
               if (uniqueIdentifier != null && "gregtech".equals(uniqueIdentifier.modId)) {
                  return true;
               }
            } catch (Throwable ex) {
            }

            return false;
         } else {
            return true;
         }
      }
   }

   private static boolean isForgeMultipart(Block block, NBTTagCompound tag) {
      return block != null && block.getClass().getName().startsWith("codechicken.multipart.")
         ? true
         : tag != null && "savedMultipart".equals(tag.getString("id")) && tag.hasKey("parts");
   }

   private static List<ItemStack> resolveMultipartStacks(NBTTagCompound tag) {
      ArrayList list = new ArrayList();

      try {
         TileEntity tile = TileEntity.createAndLoadEntity(tag);
         if (tile == null) {
            return list;
         }

         Method method = tile.getClass().getMethod("jPartList");
         Object value = method.invoke(tile);
         if (value instanceof Iterable) {
            for (Object value2 : (Iterable)value) {
               if (value2 != null) {
                  try {
                     Method method2 = value2.getClass().getMethod("pickItem", MovingObjectPosition.class);
                     Object value3 = method2.invoke(value2, (Object[])null);
                     if (value3 instanceof ItemStack) {
                        ItemStack stack = (ItemStack)value3;
                        if (stack.getItem() != null) {
                           list.add(stack.copy());
                        }
                     }
                  } catch (Throwable ex) {
                  }
               }
            }
         }
      } catch (Throwable ex) {
      }

      return list;
   }

   private static boolean isAE2CableBus(Block block, NBTTagCompound tag) {
      String name = block.getClass().getName();
      return name.contains("BlockCableBus") ? true : tag.hasKey("def:6") || tag.hasKey("def:0") || tag.hasKey("def:1");
   }

   public static void placeBlockSilent(World world, int value, int value2, int value3, Block block, int value4) {
      if (world != null && block != null) {
         if (value2 >= 0 && value2 < 256) {
            try {
               Chunk chunk = world.getChunkFromChunkCoords(value >> 4, value3 >> 4);
               if (chunk != null) {
                  ExtendedBlockStorage[] extendedBlockStorages = chunk.getBlockStorageArray();
                  int value5 = value2 >> 4;
                  ExtendedBlockStorage extendedBlockStorage = extendedBlockStorages[value5];
                  if (extendedBlockStorage == null && block != Blocks.air) {
                     extendedBlockStorage = new ExtendedBlockStorage(value5 << 4, !world.provider.hasNoSky);
                     extendedBlockStorages[value5] = extendedBlockStorage;
                  }

                  if (extendedBlockStorage != null) {
                     int value6 = value & 15;
                     int value7 = value2 & 15;
                     int value8 = value3 & 15;
                     world.removeTileEntity(value, value2, value3);
                     extendedBlockStorage.func_150818_a(value6, value7, value8, block);
                     extendedBlockStorage.setExtBlockMetadata(value6, value7, value8, value4 & 15);
                     chunk.setChunkModified();
                     world.func_147451_t(value, value2, value3);
                     world.markBlockForUpdate(value, value2, value3);
                     return;
                  }
               }
            } catch (Throwable ex) {
            }

            world.setBlock(value, value2, value3, block, value4 & 15, 2);
         }
      }
   }

   public static void initClientSchematicWorld(World world) {
      if (world != null) {
         try {
            List list = world.loadedTileEntityList;
            if (list == null) {
               return;
            }

            for (int i = 0; i < list.size(); i++) {
               TileEntity tile = (TileEntity)list.get(i);
               if (tile != null) {
                  try {
                     tile.setWorldObj(world);
                     tile.validate();
                     invokePostRestoreHooks(world, tile.xCoord, tile.yCoord, tile.zCoord, tile, new NBTTagCompound());
                  } catch (Throwable ex) {
                  }
               }
            }
         } catch (Throwable ex) {
         }
      }
   }

   private static boolean isAllowedAE2CablePart(Item item) {
      if (item == null || !item.getClass().getName().startsWith("appeng.")) {
         return false;
      }
      Class<?> c = item.getClass();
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

   public static NBTTagCompound validatedBuildTile(Block block, NBTTagCompound tag) {
      if (tag != null && block != null) {
         if (ArchCraft.isShape(block)) {
            return ArchCraft.validate(tag);
         }
         NBTTagCompound tag2 = new NBTTagCompound();
         String name = block.getClass().getName();
         if (name.contains("BlockCableBus") && name.startsWith("appeng.")) {
            for (int i = 0; i <= 6; i++) {
               String text = "def:" + i;
               if (tag.hasKey(text, 10)) {
                  ItemStack stack = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(text));
                  if (stack == null || !isAllowedAE2CablePart(stack.getItem())) {
                     return null;
                  }

                  stack = new ItemStack(stack.getItem(), 1, stack.getItemDamage());
                  NBTTagCompound tag3 = new NBTTagCompound();
                  stack.writeToNBT(tag3);
                  tag2.setTag(text, tag3);
               }
            }

            return tag2.hasNoTags() ? null : tag2;
         } else {
            String nameForObject = Block.blockRegistry.getNameForObject(block);
            if ("gregtech:gt.blockmachines".equals(String.valueOf(nameForObject)) && tag.hasKey("mID")) {
               int mID = tag.getInteger("mID");
               if (mID > 0 && mID <= 32767) {
                  tag2.setShort("mID", (short)mID);
                  if (tag.hasKey("mFacing")) {
                     tag2.setByte("mFacing", (byte)Math.max(0, Math.min(5, tag.getInteger("mFacing"))));
                  }

                  if (tag.hasKey("mColor")) {
                     tag2.setByte("mColor", (byte)Math.max(0, Math.min(16, tag.getInteger("mColor"))));
                  }

                  if (tag.hasKey("mConnections")) {
                     tag2.setByte("mConnections", (byte)(tag.getInteger("mConnections") & 63));
                  }

                  return tag2;
               } else {
                  return null;
               }
            } else if (!(block instanceof BlockSign)) {
               return null;
            } else {
               for (int i = 1; i <= 4; i++) {
                  String text = "Text" + i;
                  // Same filter vanilla applies to typed signs: no section-sign formatting from schematics.
                  String text2 = net.minecraft.util.ChatAllowedCharacters.filerAllowedCharacters(tag.getString(text));
                  tag2.setString(text, text2.substring(0, Math.min(text2.length(), 15)));
               }

               return tag2;
            }
         }
      } else {
         return null;
      }
   }

   public static boolean applyValidatedBuildTile(World world, int value, int value2, int value3, Block block, NBTTagCompound tag) {
      if (world != null && tag != null && world.getBlock(value, value2, value3) == block) {
         try {
            TileEntity tile = world.getTileEntity(value, value2, value3);
            if (tile == null) {
               return false;
            } else {
               NBTTagCompound tag2 = new NBTTagCompound();
               tile.writeToNBT(tag2);
               tag.setString("id", tag2.getString("id"));
               tag.setInteger("x", value);
               tag.setInteger("y", value2);
               tag.setInteger("z", value3);
               tile.readFromNBT(tag);
               tile.markDirty();
               invokePostRestoreHooks(world, value, value2, value3, tile, tag);
               world.markBlockForUpdate(value, value2, value3);
               return true;
            }
         } catch (Throwable ex) {
            FMLLog.warning("[ANS] Tile restoration failed [%s]: %s", new Object[]{block, ex.getClass().getSimpleName()});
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

   public static void applyTileEntity(World world, int xCoord, int yCoord, int zCoord, Block block, int value, NBTTagCompound tag, boolean flag) {
      if (world != null && tag != null) {
         NBTTagCompound tag2 = sanitizeTileNbt(tag, flag);
         tag2.setInteger("x", xCoord);
         tag2.setInteger("y", yCoord);
         tag2.setInteger("z", zCoord);
         TileEntity tile = null;

         try {
            if (tag2.hasKey("id")) {
               tile = TileEntity.createAndLoadEntity(tag2);
            }
         } catch (Throwable ex) {
            tile = null;
         }

         if (tile == null) {
            try {
               if (block.hasTileEntity(value)) {
                  tile = block.createTileEntity(world, value);
                  if (tile != null) {
                     tile.readFromNBT(tag2);
                  }
               }
            } catch (Throwable ex) {
               tile = null;
            }
         }

         if (tile == null) {
            tile = world.getTileEntity(xCoord, yCoord, zCoord);
            if (tile != null) {
               try {
                  tile.readFromNBT(tag2);
               } catch (Throwable ex) {
               }
            }
         }

         if (tile != null) {
            tile.xCoord = xCoord;
            tile.yCoord = yCoord;
            tile.zCoord = zCoord;
            tile.setWorldObj(world);
            tile.validate();
            world.setTileEntity(xCoord, yCoord, zCoord, tile);
            tile.markDirty();
            invokePostRestoreHooks(world, xCoord, yCoord, zCoord, tile, tag2);
            world.markBlockForUpdate(xCoord, yCoord, zCoord);
         }
      }
   }

   private static void invokePostRestoreHooks(World world, int value, int value2, int value3, TileEntity tile, NBTTagCompound tag) {
      Class type = tile.getClass();
      String name = type.getName();
      if (name.startsWith("gregtech.")
         || name.startsWith("gtPlusPlus.")
         || name.startsWith("tectech.")
         || name.startsWith("goodgenerator.")
         || name.startsWith("bartworks.")) {
         invokeNoArg(tile, findMethod(type, "issueTextureUpdate", METHOD_ISSUE_TEXTURE));
         invokeNoArg(tile, findMethod(type, "issueClientUpdate", METHOD_ISSUE_CLIENT));

         try {
            Method method = findMethod(type, "getMetaTileEntity", METHOD_ON_LOADED);
            if (method != null) {
               Object value4 = method.invoke(tile);
               if (value4 != null) {
                  Method method2 = findMethod(value4.getClass(), "onFirstTick", METHOD_ON_READY);
                  if (method2 != null) {
                  }
               }
            }
         } catch (Throwable ex) {
         }

         world.notifyBlocksOfNeighborChange(value, value2, value3, world.getBlock(value, value2, value3));

         try {
            Field field = findFieldInHierarchy(type, "mConnections");
            if (field != null && tag.hasKey("mConnections")) {
               byte mConnections = tag.getByte("mConnections");
               if (field.getType() == byte.class) {
                  field.setByte(tile, mConnections);
               } else if (field.getType() == int.class) {
                  field.setInt(tile, mConnections & 255);
               }
            }
         } catch (Throwable ex) {
         }
      } else if (name.startsWith("appeng.") || name.startsWith("com.glodblock.")) {
         invokeNoArg(tile, findMethod(type, "onReady", METHOD_ON_READY));
         invokeNoArg(tile, findMethod(type, "updateConnections", METHOD_UPDATE_CONN));
         invokeNoArg(tile, findMethod(type, "markForUpdate", METHOD_MARK_UPDATE));
      } else if (name.startsWith("ic2.")) {
         invokeNoArg(tile, findMethod(type, "onLoaded", METHOD_ON_LOADED));
      } else if (name.startsWith("crazypants.enderio.")) {
         try {
            Field field = findFieldInHierarchy(type, "collidablesDirty");
            if (field != null) {
               field.setBoolean(tile, true);
            }

            Field field2 = findFieldInHierarchy(type, "connectorsDirty");
            if (field2 != null) {
               field2.setBoolean(tile, true);
            }
         } catch (Throwable ex) {
         }
      } else if (!name.startsWith("buildcraft.") && !name.startsWith("logisticspipes.")) {
         if (!name.toLowerCase(java.util.Locale.ROOT).contains("chisel") && !name.toLowerCase(java.util.Locale.ROOT).contains("carvable")) {
            if (name.startsWith("codechicken.multipart.")) {
               invokeNoArg(tile, findMethod(type, "onChunkLoad", METHOD_ON_CHUNK_LOAD));

               try {
                  if (!multipartSendDescChecked) {
                     multipartSendDescChecked = true;
                     Class type2 = Class.forName("codechicken.multipart.MultipartHelper");
                     multipartSendDescMethod = type2.getMethod("sendDescPacket", World.class, TileEntity.class);
                  }

                  if (multipartSendDescMethod != null) {
                     multipartSendDescMethod.invoke(null, world, tile);
                  }
               } catch (Throwable ex) {
               }
            }
         } else {
            world.markBlockForUpdate(value, value2, value3);
         }
      } else {
         invokeNoArg(tile, findMethod(type, "afterStateUpdated", METHOD_AFTER_STATE));
      }
   }

   private static Method findMethod(Class<?> type, String text, Map<Class<?>, Method> map) {
      Method method = (Method)map.get(type);
      if (method == MISSING_METHOD) {
         return null;
      } else if (method != null) {
         return method;
      } else {
         for (Class type2 = type; type2 != null && type2 != Object.class; type2 = type2.getSuperclass()) {
            try {
               Method declaredMethod = type2.getDeclaredMethod(text);
               declaredMethod.setAccessible(true);
               map.put(type, declaredMethod);
               return declaredMethod;
            } catch (NoSuchMethodException ex) {
            } catch (Throwable ex) {
               break;
            }
         }

         if (MISSING_METHOD != null) {
            map.put(type, MISSING_METHOD);
         }

         return null;
      }
   }

   private static Field findFieldInHierarchy(Class<?> type, String text) {
      Class type2 = type;

      while (type2 != null && type2 != Object.class) {
         try {
            Field field = type2.getDeclaredField(text);
            field.setAccessible(true);
            return field;
         } catch (NoSuchFieldException ex) {
            type2 = type2.getSuperclass();
         } catch (Throwable ex) {
            return null;
         }
      }

      return null;
   }

   private static void invokeNoArg(Object value, Method method) {
      if (method != null) {
         try {
            method.invoke(value);
         } catch (Throwable ex) {
         }
      }
   }

   static {
      Method method = null;

      try {
         method = Object.class.getDeclaredMethod("toString");
      } catch (Throwable ex) {
      }

      MISSING_METHOD = method;
   }
}
