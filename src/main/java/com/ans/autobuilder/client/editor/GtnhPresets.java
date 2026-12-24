package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@SideOnly(Side.CLIENT)
public class GtnhPresets {
   public static final String[] COIL_NAMES = new String[]{
      "Cupronickel",
      "Kanthal",
      "Nichrome",
      "Tungstensteel",
      "HSS-G",
      "HSS-S",
      "Naquadah",
      "Naquadah Alloy",
      "Trinium",
      "Electrum Flux",
      "Awakened Draconium",
      "Infinity",
      "Hypogen",
      "Eternal"
   };
   public static final int[] COIL_METAS = new int[]{0, 1, 2, 3, 4, 9, 5, 6, 10, 7, 8, 11, 12, 13};
   public static final String[] TIER_NAMES = new String[]{"ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "UHV"};
   private static final int[] ENERGY_HATCH_IDS = new int[]{40, 41, 42, 43, 44, 45, 46, 47, 48, 49};
   private static final int[] INPUT_BUS_IDS = new int[]{70, 71, 72, 73, 74, 75, 76, 77, 78, 79};
   private static final int[] OUTPUT_BUS_IDS = new int[]{80, 81, 82, 83, 84, 85, 86, 87, 88, 89};
   private static final int[] INPUT_HATCH_IDS = new int[]{50, 51, 52, 53, 54, 55, 56, 57, 58, 59};
   private static final int[] OUTPUT_HATCH_IDS = new int[]{60, 61, 62, 63, 64, 65, 66, 67, 68, 69};
   private static final int[] MUFFLER_IDS = new int[]{91, 91, 92, 93, 94, 95, 96, 97, 98, 99};
   private static final int[] MAINT_IDS = new int[]{90, 111, 112};
   private static final int CTRL_EBF = 1000;
   private static final int CTRL_IMPLOSION = 1001;
   private static final int CTRL_VF = 1002;
   private static final int CTRL_MSM = 1003;
   private static final int CTRL_DISTILL = 1126;
   private static final int CTRL_PYROLYSE = 1159;
   private static final int CTRL_LCR = 1169;
   private static final int CTRL_CLEANROOM = 1172;
   private static final int CTRL_ALINE = 1170;
   private static final int CTRL_LST = 1131;
   private static final int CTRL_PBF = 109;
   private static final int CTRL_COKE_OVEN = 108;
   public static final GuiRegistryBlockPicker.PickResult SKIP_SLOT = new GuiRegistryBlockPicker.PickResult(null, -1, -1, "NONE", "", null);

   public static int coilTier(int value) {
      for (int index = 0; index < COIL_METAS.length; index++) {
         if (COIL_METAS[index] == value) {
            return index;
         }
      }

      return -1;
   }

   public static void attachTileEntity(Schematic schematic2, int value, int value2, int value3, Block block2, int value4, NBTTagCompound nbtTagCompound) {
      if (schematic2 != null && block2 != null && nbtTagCompound != null) {
         try {
            TileEntity tileEntity = null;

            try {
               tileEntity = block2.createTileEntity(null, value4);
            } catch (Throwable throwable) {
            }

            if (tileEntity == null) {
               tileEntity = TileEntity.createAndLoadEntity(nbtTagCompound);
            } else {
               NBTTagCompound nbtTagCompound2 = (NBTTagCompound)nbtTagCompound.copy();
               nbtTagCompound2.setInteger("x", value);
               nbtTagCompound2.setInteger("y", value2);
               nbtTagCompound2.setInteger("z", value3);
               tileEntity.readFromNBT(nbtTagCompound2);
            }

            if (tileEntity != null) {
               tileEntity.xCoord = value;
               tileEntity.yCoord = value2;
               tileEntity.zCoord = value3;
               schematic2.setTileEntity(value, value2, value3, tileEntity);
            }
         } catch (Throwable throwable2) {
         }
      }
   }

   private static Block resolveBlock(String text, Block block2) {
      try {
         Object object = Block.blockRegistry.getObject(text);
         if (object instanceof Block && object != Blocks.air) {
            return (Block)object;
         }
      } catch (Throwable throwable) {
      }

      return block2;
   }

   private static NBTTagCompound makeGtTile(int value, int value2, int value3, int value4, byte value5) {
      NBTTagCompound nbtTagCompound = new NBTTagCompound();
      nbtTagCompound.setString("id", "BaseMetaTileEntity");
      nbtTagCompound.setInteger("x", value);
      nbtTagCompound.setInteger("y", value2);
      nbtTagCompound.setInteger("z", value3);
      nbtTagCompound.setShort("mID", (short)value4);
      nbtTagCompound.setByte("mFacing", value5);
      nbtTagCompound.setByte("mColor", (byte)0);
      nbtTagCompound.setBoolean("mActive", false);
      return nbtTagCompound;
   }

   private static void setPickedOrDefault(
      GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3, GuiRegistryBlockPicker.PickResult pickResult, int value4, byte value5, Block block2
   ) {
      if (pickResult != SKIP_SLOT) {
         if (pickResult != null && pickResult.block != null) {
            if (pickResult.gtMid >= 0) {
               builtPreset.set(value, value2, value3, pickResult.block, pickResult.meta, makeGtTile(value, value2, value3, pickResult.gtMid, value5));
            } else {
               builtPreset.set(value, value2, value3, pickResult.block, pickResult.meta, null);
            }
         } else {
            Block block3 = resolveBlock("gregtech:gt.blockmachines", block2);
            if (block3 != block2) {
               builtPreset.set(value, value2, value3, block3, 0, makeGtTile(value, value2, value3, value4, value5));
            } else {
               builtPreset.set(value, value2, value3, block2, 0, null);
            }
         }
      }
   }

   private static void setCoil(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3, GtnhPresets.PresetConfig presetConfig, Block block2, int value4) {
      if (presetConfig.customCoil != SKIP_SLOT) {
         if (presetConfig.customCoil != null && presetConfig.customCoil.block != null) {
            builtPreset.set(value, value2, value3, presetConfig.customCoil.block, presetConfig.customCoil.meta, null);
         } else {
            builtPreset.set(value, value2, value3, block2, value4, null);
         }
      }
   }

   private static void setGlass(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3, GtnhPresets.PresetConfig presetConfig) {
      if (presetConfig.customGlass != SKIP_SLOT) {
         if (presetConfig.customGlass != null && presetConfig.customGlass.block != null) {
            builtPreset.set(value, value2, value3, presetConfig.customGlass.block, presetConfig.customGlass.meta, null);
         } else {
            Block block2 = resolveBlock("bartworks:BW_GlasBlocks", null);
            if (block2 != null) {
               builtPreset.set(value, value2, value3, block2, 0, null);
            } else {
               Block block3 = resolveBlock("gregtech:gt.blockglass", Blocks.glass);
               builtPreset.set(value, value2, value3, block3, 0, null);
            }
         }
      }
   }

   private static int clamp(int value, int value2, int value3) {
      return Math.max(value2, Math.min(value3, value));
   }

   public static GtnhPresets.BuiltPreset build(GtnhPresets.PresetConfig presetConfig) {
      Block block2 = resolveBlock("gregtech:gt.blockcasings", Blocks.iron_block);
      Block block3 = resolveBlock("gregtech:gt.blockcasings2", Blocks.iron_block);
      Block block4 = resolveBlock("gregtech:gt.blockcasings3", Blocks.iron_block);
      Block block5 = resolveBlock("gregtech:gt.blockcasings4", Blocks.iron_block);
      Block block6 = resolveBlock("gregtech:gt.blockcasings5", null);
      Block block7 = resolveBlock("gregtech:gt.blockcasings8", Blocks.quartz_block);
      Block block8 = resolveBlock("Railcraft:brick.infernal", Blocks.brick_block);
      int value = COIL_METAS[clamp(presetConfig.coilIdx, 0, COIL_METAS.length - 1)];
      int value2 = ENERGY_HATCH_IDS[clamp(presetConfig.energyTier, 0, 9)];
      int value3 = INPUT_BUS_IDS[clamp(presetConfig.ioTier, 0, 9)];
      int value4 = OUTPUT_BUS_IDS[clamp(presetConfig.ioTier, 0, 9)];
      int value5 = INPUT_HATCH_IDS[clamp(presetConfig.ioTier, 0, 9)];
      int value6 = OUTPUT_HATCH_IDS[clamp(presetConfig.ioTier, 0, 9)];
      int value7 = MAINT_IDS[clamp(presetConfig.maintIdx, 0, 2)];
      int value8 = MUFFLER_IDS[clamp(presetConfig.mufflerTier, 0, 9)];
      switch (presetConfig.type) {
         case EBF:
            GtnhPresets.BuiltPreset builtPreset = new GtnhPresets.BuiltPreset("EBF_" + TIER_NAMES[clamp(presetConfig.energyTier, 0, 9)], 3, 4, 3);

            for (int index = 0; index < 3; index++) {
               for (int index2 = 0; index2 < 3; index2++) {
                  builtPreset.set(index, 0, index2, block2, 11, null);
                  builtPreset.set(index, 3, index2, block2, 11, null);
               }
            }

            for (int index3 = 1; index3 <= 2; index3++) {
               for (int index4 = 0; index4 < 3; index4++) {
                  for (int index5 = 0; index5 < 3; index5++) {
                     if (index4 != 1 || index5 != 1) {
                        setCoil(builtPreset, index4, index3, index5, presetConfig, block6, value);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset, 1, 0, 0, null, 1000, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            setPickedOrDefault(builtPreset, 1, 3, 1, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            return builtPreset;
         case COKE_OVEN:
            GtnhPresets.BuiltPreset builtPreset2 = new GtnhPresets.BuiltPreset("CokeOven", 3, 3, 3);
            Block block9 = resolveBlock("gregtech:gt.blockcasings4", block8);

            for (int index6 = 0; index6 < 3; index6++) {
               for (int index7 = 0; index7 < 3; index7++) {
                  for (int index8 = 0; index8 < 3; index8++) {
                     if (index7 != 1 || index6 != 1 || index8 != 1) {
                        builtPreset2.set(index7, index6, index8, block9, block9 == block8 ? 0 : 15, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset2, 1, 1, 0, null, 108, (byte)2, Blocks.furnace);
            return builtPreset2;
         case PYROLYSE:
            GtnhPresets.BuiltPreset builtPreset3 = new GtnhPresets.BuiltPreset("Pyrolyse_" + TIER_NAMES[clamp(presetConfig.energyTier, 0, 9)], 5, 4, 5);

            for (int index9 = 0; index9 < 4; index9++) {
               for (int index10 = 0; index10 < 5; index10++) {
                  for (int index11 = 0; index11 < 5; index11++) {
                     boolean flag = index10 == 0 || index10 == 4 || index11 == 0 || index11 == 4 || index9 == 0 || index9 == 3;
                     if (flag) {
                        builtPreset3.set(index10, index9, index11, block2, 0, null);
                     }
                  }
               }
            }

            for (int index12 = 1; index12 <= 3; index12++) {
               for (int index13 = 1; index13 <= 3; index13++) {
                  setCoil(builtPreset3, index12, 1, index13, presetConfig, block6, value);
               }
            }

            setPickedOrDefault(builtPreset3, 2, 1, 0, null, 1159, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset3, 1, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset3, 3, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset3, 0, 0, 2, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset3, 4, 0, 2, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset3, 2, 0, 4, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset3, 1, 0, 4, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            setPickedOrDefault(builtPreset3, 2, 3, 2, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            return builtPreset3;
         case CLEANROOM:
            int value9 = presetConfig.sizeParam <= 5 ? 5 : (presetConfig.sizeParam <= 7 ? 7 : 9);
            GtnhPresets.BuiltPreset builtPreset4 = new GtnhPresets.BuiltPreset("Cleanroom_" + value9 + "x" + value9, value9, value9, value9);
            int value10 = value9 / 2;

            for (int index14 = 0; index14 < value9; index14++) {
               for (int index15 = 0; index15 < value9; index15++) {
                  for (int index16 = 0; index16 < value9; index16++) {
                     boolean flag2 = index15 == 0 || index15 == value9 - 1 || index16 == 0 || index16 == value9 - 1 || index14 == 0 || index14 == value9 - 1;
                     if (flag2) {
                        if (index14 == value9 - 1 && index15 > 0 && index15 < value9 - 1 && index16 > 0 && index16 < value9 - 1) {
                           builtPreset4.set(index15, index14, index16, block4, 11, null);
                        } else if (index14 <= 0 || index14 >= value9 - 1 || (index15 <= 1 || index15 >= value9 - 2) && (index16 <= 1 || index16 >= value9 - 2)) {
                           builtPreset4.set(index15, index14, index16, block4, 10, null);
                        } else {
                           setGlass(builtPreset4, index15, index14, index16, presetConfig);
                        }
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset4, value10, value9 - 1, value10, null, 1172, (byte)1, Blocks.beacon);
            setPickedOrDefault(builtPreset4, value10, 0, 0, presetConfig.customEnergy, value2, (byte)2, Blocks.redstone_block);
            setPickedOrDefault(builtPreset4, value10 + 1, 0, 0, presetConfig.customMaint, value7, (byte)2, Blocks.anvil);
            builtPreset4.set(value10, 1, 0, Blocks.iron_door, 0, null);
            builtPreset4.set(value10, 2, 0, Blocks.iron_door, 8, null);
            return builtPreset4;
         case VACUUM_FREEZER:
            GtnhPresets.BuiltPreset builtPreset5 = new GtnhPresets.BuiltPreset("VacuumFreezer", 3, 3, 3);

            for (int index17 = 0; index17 < 3; index17++) {
               for (int index18 = 0; index18 < 3; index18++) {
                  for (int index19 = 0; index19 < 3; index19++) {
                     if (index18 != 1 || index17 != 1 || index19 != 1) {
                        builtPreset5.set(index18, index17, index19, block3, 1, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset5, 1, 1, 0, null, 1002, (byte)2, Blocks.packed_ice);
            setPickedOrDefault(builtPreset5, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset5, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset5, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset5, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset5, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset5, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset5;
         case DISTILLATION:
            int clamp2 = clamp(presetConfig.sizeParam, 4, 12);
            GtnhPresets.BuiltPreset builtPreset6 = new GtnhPresets.BuiltPreset("DistillationTower_H" + clamp2, 3, clamp2, 3);

            for (int index20 = 0; index20 < clamp2; index20++) {
               for (int index21 = 0; index21 < 3; index21++) {
                  for (int index22 = 0; index22 < 3; index22++) {
                     if (index20 <= 0 || index20 >= clamp2 - 1 || index21 != 1 || index22 != 1) {
                        builtPreset6.set(index21, index20, index22, block5, 1, null);
                     }
                  }
               }

               if (index20 > 0) {
                  setPickedOrDefault(builtPreset6, 2, index20, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
               }
            }

            setPickedOrDefault(builtPreset6, 1, 0, 0, null, 1126, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset6, 0, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset6, 2, 0, 0, presetConfig.customInputHatch, value5, (byte)2, Blocks.cauldron);
            setPickedOrDefault(builtPreset6, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset6, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset6;
         case LCR:
            GtnhPresets.BuiltPreset builtPreset7 = new GtnhPresets.BuiltPreset("LCR", 3, 3, 3);

            for (int index23 = 0; index23 < 3; index23++) {
               for (int index24 = 0; index24 < 3; index24++) {
                  for (int index25 = 0; index25 < 3; index25++) {
                     if (index24 == 1 && index23 == 1 && index25 == 1) {
                        setCoil(builtPreset7, index24, index23, index25, presetConfig, block6, value);
                     } else if (index24 == 1 && index23 == 2 && index25 == 1) {
                        builtPreset7.set(index24, index23, index25, block7, 1, null);
                     } else {
                        builtPreset7.set(index24, index23, index25, block7, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset7, 1, 1, 0, null, 1169, (byte)2, Blocks.brewing_stand);
            setPickedOrDefault(builtPreset7, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset7, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset7, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset7, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset7, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset7, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset7;
         case PBF:
         default:
            GtnhPresets.BuiltPreset builtPreset8 = new GtnhPresets.BuiltPreset("PBF", 3, 4, 3);

            for (int index26 = 0; index26 < 4; index26++) {
               for (int index27 = 0; index27 < 3; index27++) {
                  for (int index28 = 0; index28 < 3; index28++) {
                     if (index26 <= 0 || index27 != 1 || index28 != 1) {
                        builtPreset8.set(index27, index26, index28, block5, 15, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset8, 1, 1, 0, null, 109, (byte)2, Blocks.furnace);
            return builtPreset8;
         case IMPLOSION:
            GtnhPresets.BuiltPreset builtPreset9 = new GtnhPresets.BuiltPreset("ImplosionCompressor", 3, 3, 3);

            for (int index29 = 0; index29 < 3; index29++) {
               for (int index30 = 0; index30 < 3; index30++) {
                  for (int index31 = 0; index31 < 3; index31++) {
                     if (index30 != 1 || index29 != 1 || index31 != 1) {
                        builtPreset9.set(index30, index29, index31, block3, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset9, 1, 1, 0, null, 1001, (byte)2, Blocks.piston);
            setPickedOrDefault(builtPreset9, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset9, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset9, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset9, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            setPickedOrDefault(builtPreset9, 1, 2, 1, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            return builtPreset9;
         case MULTI_SMELTER:
            GtnhPresets.BuiltPreset builtPreset10 = new GtnhPresets.BuiltPreset("MultiSmelter", 3, 3, 3);

            for (int index32 = 0; index32 < 3; index32++) {
               for (int index33 = 0; index33 < 3; index33++) {
                  builtPreset10.set(index32, 0, index33, block2, 11, null);
                  builtPreset10.set(index32, 2, index33, block2, 11, null);
                  if (index32 != 1 || index33 != 1) {
                     setCoil(builtPreset10, index32, 1, index33, presetConfig, block6, value);
                  }
               }
            }

            setPickedOrDefault(builtPreset10, 1, 0, 0, null, 1003, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset10, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset10, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset10, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset10, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            setPickedOrDefault(builtPreset10, 1, 2, 1, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            return builtPreset10;
         case LARGE_STEAM_TURBINE:
            GtnhPresets.BuiltPreset builtPreset11 = new GtnhPresets.BuiltPreset("LargeSteamTurbine", 3, 3, 4);

            for (int index34 = 0; index34 < 3; index34++) {
               for (int index35 = 0; index35 < 3; index35++) {
                  for (int index36 = 0; index36 < 4; index36++) {
                     if (index35 != 1 || index34 != 1 || index36 != 1 && index36 != 2) {
                        builtPreset11.set(index35, index34, index36, block5, 9, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset11, 1, 1, 0, null, 1131, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset11, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset11, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset11, 0, 0, 2, presetConfig.customMaint, value7, (byte)4, Blocks.anvil);
            return builtPreset11;
         case ASSEMBLY_LINE:
            int clamp3 = clamp(presetConfig.sizeParam, 5, 16);
            GtnhPresets.BuiltPreset builtPreset12 = new GtnhPresets.BuiltPreset("AssemblyLine_L" + clamp3, 3, 4, clamp3);

            for (int index37 = 0; index37 < clamp3; index37++) {
               setPickedOrDefault(builtPreset12, 1, 0, index37, presetConfig.customInputBus, value3, (byte)0, Blocks.chest);
               builtPreset12.set(0, 0, index37, block3, 0, null);
               builtPreset12.set(2, 0, index37, block3, 0, null);
               setGlass(builtPreset12, 0, 1, index37, presetConfig);
               setGlass(builtPreset12, 2, 1, index37, presetConfig);
               builtPreset12.set(0, 2, index37, block3, 5, null);
               builtPreset12.set(2, 2, index37, block3, 5, null);
               builtPreset12.set(1, 2, index37, block3, 9, null);
               builtPreset12.set(0, 3, index37, block3, 0, null);
               builtPreset12.set(1, 3, index37, block3, 0, null);
               builtPreset12.set(2, 3, index37, block3, 0, null);
            }

            setPickedOrDefault(builtPreset12, 1, 1, 0, null, 1170, (byte)2, Blocks.crafting_table);
            setPickedOrDefault(builtPreset12, 1, 0, clamp3 - 1, presetConfig.customOutputBus, value4, (byte)3, Blocks.chest);
            setPickedOrDefault(builtPreset12, 1, 3, clamp3 - 1, presetConfig.customEnergy, value2, (byte)1, Blocks.redstone_block);
            setPickedOrDefault(builtPreset12, 0, 3, 0, presetConfig.customMaint, value7, (byte)4, Blocks.anvil);
            return builtPreset12;
         case MEGA_EBF:
            GtnhPresets.BuiltPreset builtPreset13 = new GtnhPresets.BuiltPreset("MegaEBF_base", 5, 6, 5);

            for (int index38 = 0; index38 < 5; index38++) {
               for (int index39 = 0; index39 < 5; index39++) {
                  builtPreset13.set(index38, 0, index39, block2, 11, null);
                  builtPreset13.set(index38, 5, index39, block2, 11, null);
               }
            }

            for (int index40 = 1; index40 <= 4; index40++) {
               for (int index41 = 0; index41 < 5; index41++) {
                  for (int index42 = 0; index42 < 5; index42++) {
                     boolean flag3 = index41 == 0 || index41 == 4 || index42 == 0 || index42 == 4;
                     if (flag3) {
                        setCoil(builtPreset13, index41, index40, index42, presetConfig, block6, value);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset13, 2, 0, 0, null, 1000, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset13, 1, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset13, 3, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset13, 0, 0, 2, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset13, 4, 0, 2, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset13, 2, 0, 4, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset13, 1, 0, 4, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            setPickedOrDefault(builtPreset13, 2, 5, 2, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            return builtPreset13;
         case OIL_CRACKER:
            GtnhPresets.BuiltPreset builtPreset14 = new GtnhPresets.BuiltPreset("OilCracker", 5, 3, 3);

            for (int index43 = 0; index43 < 3; index43++) {
               for (int index44 = 0; index44 < 5; index44++) {
                  for (int index45 = 0; index45 < 3; index45++) {
                     if (index44 != 1 && index44 != 3) {
                        if (index43 != 1 || index45 != 1) {
                           builtPreset14.set(index44, index43, index45, block5, 1, null);
                        }
                     } else if (index43 != 1 || index45 != 1) {
                        setCoil(builtPreset14, index44, index43, index45, presetConfig, block6, value);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset14, 2, 1, 0, null, 1169, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset14, 0, 1, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset14, 4, 1, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset14, 2, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset14, 2, 0, 0, presetConfig.customMaint, value7, (byte)2, Blocks.anvil);
            return builtPreset14;
         case STEAM_OVEN:
         case STEAM_GRINDER:
            GtnhPresets.BuiltPreset builtPreset15 = new GtnhPresets.BuiltPreset(presetConfig.type == GtnhPresets.PresetType.STEAM_OVEN ? "SteamOven" : "SteamGrinder", 3, 3, 3);

            for (int index46 = 0; index46 < 3; index46++) {
               for (int index47 = 0; index47 < 3; index47++) {
                  for (int index48 = 0; index48 < 3; index48++) {
                     if (index47 != 1 || index46 != 1 || index48 != 1) {
                        builtPreset15.set(index47, index46, index48, block2, 10, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset15, 1, 1, 0, null, 109, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset15, 0, 1, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset15, 2, 1, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            return builtPreset15;
         case LARGE_GAS_TURBINE:
         case LARGE_PLASMA_TURBINE:
         case LCE:
         case ECE:
            String text = presetConfig.type.name();
            GtnhPresets.BuiltPreset builtPreset16 = new GtnhPresets.BuiltPreset(text, 3, 3, 4);
            int value11 = presetConfig.type != GtnhPresets.PresetType.ECE && presetConfig.type != GtnhPresets.PresetType.LARGE_PLASMA_TURBINE ? 2 : 0;

            for (int index49 = 0; index49 < 3; index49++) {
               for (int index50 = 0; index50 < 3; index50++) {
                  for (int index51 = 0; index51 < 4; index51++) {
                     if (index50 != 1 || index49 != 1 || index51 != 1 && index51 != 2) {
                        builtPreset16.set(index50, index49, index51, block5, value11, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset16, 1, 1, 0, null, 1131, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset16, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset16, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset16, 0, 0, 2, presetConfig.customMaint, value7, (byte)4, Blocks.anvil);
            if (presetConfig.type.hasMuffler) {
               setPickedOrDefault(builtPreset16, 1, 2, 2, presetConfig.customMuffler, value8, (byte)1, Blocks.hopper);
            }

            return builtPreset16;
         case PROCESSING_ARRAY:
         case IND_CENTRIFUGE:
         case IND_ELECTROLYZER:
         case IND_MACERATOR:
         case LARGE_HEAT_EXCH:
            GtnhPresets.BuiltPreset builtPreset17 = new GtnhPresets.BuiltPreset(presetConfig.type.name(), 3, presetConfig.type == GtnhPresets.PresetType.LARGE_HEAT_EXCH ? 4 : 3, 3);

            for (int index52 = 0; index52 < builtPreset17.height; index52++) {
               for (int index53 = 0; index53 < 3; index53++) {
                  for (int index54 = 0; index54 < 3; index54++) {
                     if (index53 != 1 || index52 <= 0 || index52 >= builtPreset17.height - 1 || index54 != 1) {
                        builtPreset17.set(index53, index52, index54, block5, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset17, 1, 1, 0, null, 1000, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset17, 0, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset17, 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset17, 0, 0, 1, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset17, 2, 0, 1, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            if (presetConfig.type.hasEnergy) {
               setPickedOrDefault(builtPreset17, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            }

            setPickedOrDefault(builtPreset17, 0, 0, 2, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset17;
         case ORE_DRILL:
            GtnhPresets.BuiltPreset builtPreset18 = new GtnhPresets.BuiltPreset("OreDrillingPlant", 3, 6, 3);

            for (int index55 = 0; index55 < 3; index55++) {
               for (int index56 = 0; index56 < 3; index56++) {
                  builtPreset18.set(index55, 0, index56, block3, 0, null);
               }
            }

            for (int index57 = 1; index57 < 6; index57++) {
               builtPreset18.set(0, index57, 0, block5, 1, null);
               builtPreset18.set(2, index57, 0, block5, 1, null);
               builtPreset18.set(0, index57, 2, block5, 1, null);
               builtPreset18.set(2, index57, 2, block5, 1, null);
               builtPreset18.set(1, index57, 1, block3, 12, null);
            }

            setPickedOrDefault(builtPreset18, 1, 0, 0, null, 1000, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset18, 0, 0, 1, presetConfig.customOutputBus, value4, (byte)4, Blocks.chest);
            setPickedOrDefault(builtPreset18, 1, 0, 2, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset18, 2, 0, 1, presetConfig.customMaint, value7, (byte)5, Blocks.anvil);
            return builtPreset18;
         case MEGA_VF:
         case MEGA_LCR:
            boolean flag4 = presetConfig.type == GtnhPresets.PresetType.MEGA_LCR;
            GtnhPresets.BuiltPreset builtPreset19 = new GtnhPresets.BuiltPreset(flag4 ? "MegaLCR" : "MegaVacuumFreezer", 5, 5, 5);

            for (int index58 = 0; index58 < 5; index58++) {
               for (int index59 = 0; index59 < 5; index59++) {
                  for (int index60 = 0; index60 < 5; index60++) {
                     boolean flag5 = index59 == 0 || index59 == 4 || index60 == 0 || index60 == 4 || index58 == 0 || index58 == 4;
                     if (flag5) {
                        builtPreset19.set(index59, index58, index60, flag4 ? block7 : block3, flag4 ? 0 : 1, null);
                     }
                  }
               }
            }

            if (flag4) {
               for (int index61 = 1; index61 <= 3; index61++) {
                  for (int index62 = 1; index62 <= 3; index62++) {
                     setCoil(builtPreset19, index61, 2, index62, presetConfig, block6, value);
                  }
               }
            }

            setPickedOrDefault(builtPreset19, 2, 1, 0, null, flag4 ? 1169 : 1002, (byte)2, Blocks.furnace);
            setPickedOrDefault(builtPreset19, 1, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset19, 3, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset19, 0, 0, 2, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset19, 4, 0, 2, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset19, 2, 0, 4, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset19, 1, 0, 4, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset19;
         case FUSION_MK1:
         case FUSION_MK2:
         case FUSION_MK3:
            GtnhPresets.BuiltPreset builtPreset20 = new GtnhPresets.BuiltPreset(presetConfig.type.name(), 9, 3, 9);
            byte value12 = 4;
            byte value13 = 4;

            for (int index63 = 0; index63 < 9; index63++) {
               for (int index64 = 0; index64 < 9; index64++) {
                  double sqrt2 = Math.sqrt((index63 - value12) * (index63 - value12) + (index64 - value13) * (index64 - value13));
                  if (sqrt2 >= 2.8 && sqrt2 <= 4.3) {
                     builtPreset20.set(index63, 0, index64, block5, 6, null);
                     builtPreset20.set(index63, 2, index64, block5, 6, null);
                     if (sqrt2 >= 3.3 && sqrt2 <= 3.9) {
                        setCoil(builtPreset20, index63, 1, index64, presetConfig, block6, value);
                     } else {
                        builtPreset20.set(index63, 1, index64, block5, 6, null);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset20, 4, 1, 0, null, 1000, (byte)2, Blocks.beacon);
            setPickedOrDefault(builtPreset20, 0, 1, 4, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset20, 8, 1, 4, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset20, 4, 1, 8, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            return builtPreset20;
         case SPACE_ELEVATOR:
         case DTPF:
         case QFT:
         case WATER_PURIF:
            int value14 = presetConfig.type != GtnhPresets.PresetType.DTPF && presetConfig.type != GtnhPresets.PresetType.QFT ? 5 : 7;
            GtnhPresets.BuiltPreset builtPreset21 = new GtnhPresets.BuiltPreset(presetConfig.type.name(), value14, value14, value14);
            int value15 = value14 / 2;

            for (int index65 = 0; index65 < value14; index65++) {
               for (int index66 = 0; index66 < value14; index66++) {
                  for (int index67 = 0; index67 < value14; index67++) {
                     boolean flag6 = index66 == 0 || index66 == value14 - 1 || index67 == 0 || index67 == value14 - 1 || index65 == 0 || index65 == value14 - 1;
                     if (flag6) {
                        if (index65 <= 0 || index65 >= value14 - 1 || index66 != value15 && index67 != value15) {
                           builtPreset21.set(index66, index65, index67, block7, 0, null);
                        } else {
                           setGlass(builtPreset21, index66, index65, index67, presetConfig);
                        }
                     }
                  }
               }
            }

            if (presetConfig.type.hasCoils) {
               for (int index68 = 1; index68 < value14 - 1; index68++) {
                  for (int index69 = 1; index69 < value14 - 1; index69++) {
                     if (index68 == 1 || index68 == value14 - 2 || index69 == 1 || index69 == value14 - 2) {
                        setCoil(builtPreset21, index68, 1, index69, presetConfig, block6, value);
                     }
                  }
               }
            }

            setPickedOrDefault(builtPreset21, value15, 1, 0, null, 1000, (byte)2, Blocks.beacon);
            setPickedOrDefault(builtPreset21, 1, 0, 0, presetConfig.customInputBus, value3, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset21, value14 - 2, 0, 0, presetConfig.customOutputBus, value4, (byte)2, Blocks.chest);
            setPickedOrDefault(builtPreset21, 0, 0, value15, presetConfig.customInputHatch, value5, (byte)4, Blocks.cauldron);
            setPickedOrDefault(builtPreset21, value14 - 1, 0, value15, presetConfig.customOutputHatch, value6, (byte)5, Blocks.cauldron);
            setPickedOrDefault(builtPreset21, value15, 0, value14 - 1, presetConfig.customEnergy, value2, (byte)3, Blocks.redstone_block);
            setPickedOrDefault(builtPreset21, 1, 0, value14 - 1, presetConfig.customMaint, value7, (byte)3, Blocks.anvil);
            return builtPreset21;
      }
   }

   public static void loadAsActiveHologram(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3) {
      Schematic schematic2 = builtPreset.toISchematic();
      SchematicWorld schematicWorld = new SchematicWorld(schematic2, builtPreset.name + ".schematic");
      schematicWorld.position.set(value, value2, value3);
      schematicWorld.isRendering = true;
      SchematicEditorState.clearScene();
      ClientProxy.schematic = schematicWorld;
      RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
      SchematicPrinter.INSTANCE.setSchematic(schematicWorld);
   }

   public static void addToEditorScene(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3) {
      SchematicEditorState.editorMode = true;
      SchematicEditorState.pushUndo();
      SchematicEditorState.SceneItem sceneItem = builtPreset.toSceneItem(value, value2, value3);
      SchematicEditorState.sceneItems.add(sceneItem);
      SchematicEditorState.selectedIndex = SchematicEditorState.sceneItems.size() - 1;
      SchematicEditorState.syncToActiveHologram();
   }

   public static boolean savePresetToFile(GtnhPresets.BuiltPreset builtPreset, File file) {
      return file == null ? false : SchematicFormat.writeToFile(file, builtPreset.toISchematic(), null);
   }

   public static List<GtnhPresets.PresetType> allPresets() {
      ArrayList arrayList = new ArrayList();

      for (GtnhPresets.PresetType presetType : GtnhPresets.PresetType.values()) {
         arrayList.add(presetType);
      }

      return arrayList;
   }

   public static class BuiltPreset {
      public final String name;
      public final int width;
      public final int height;
      public final int length;
      public final Map<Long, SchematicEditorState.BlockCell> cells = new HashMap<>();
      public String missingSlots = "";
      public int blockCount = 0;

      public BuiltPreset(String text, int value, int value2, int value3) {
         this.name = text;
         this.width = value;
         this.height = value2;
         this.length = value3;
      }

      public void set(int value, int value2, int value3, Block block2, int value4, NBTTagCompound nbtTagCompound) {
         if (value >= 0 && value2 >= 0 && value3 >= 0 && value < this.width && value2 < this.height && value3 < this.length) {
            if (block2 != null && block2 != Blocks.air) {
               int idFromBlock = Block.getIdFromBlock(block2);
               long key2 = SchematicEditorState.SceneItem.key(value, value2, value3);
               if (!this.cells.containsKey(key2)) {
                  this.blockCount++;
               }

               this.cells.put(key2, new SchematicEditorState.BlockCell(idFromBlock, value4, nbtTagCompound));
            } else {
               if (this.cells.remove(SchematicEditorState.SceneItem.key(value, value2, value3)) != null) {
                  this.blockCount--;
               }
            }
         }
      }

      public Schematic toISchematic() {
         Schematic schematic2 = new Schematic(new ItemStack(Blocks.iron_block), this.width, this.height, this.length);

         for (Entry entry : this.cells.entrySet()) {
            long key2 = (Long)entry.getKey();
            int value = (int)(key2 >> 40 & 1048575L);
            int value2 = (int)(key2 >> 20 & 1048575L);
            int value3 = (int)(key2 & 1048575L);
            SchematicEditorState.BlockCell blockCell = (SchematicEditorState.BlockCell)entry.getValue();
            Block block2 = Block.getBlockById(blockCell.blockId);
            if (block2 != null) {
               schematic2.setBlock(value, value2, value3, block2, blockCell.meta);
               GtnhPresets.attachTileEntity(schematic2, value, value2, value3, block2, blockCell.meta, blockCell.tileNbt);
            }
         }

         return schematic2;
      }

      public SchematicEditorState.SceneItem toSceneItem(int value, int value2, int value3) {
         SchematicEditorState.SceneItem sceneItem = new SchematicEditorState.SceneItem(this.name, value, value2, value3, this.width, this.height, this.length);
         sceneItem.blocks.putAll(this.cells);
         return sceneItem;
      }
   }

   public static class PresetConfig {
      public GtnhPresets.PresetType type = GtnhPresets.PresetType.EBF;
      public int coilIdx = 0;
      public int energyTier = 1;
      public int ioTier = 1;
      public int maintIdx = 0;
      public int mufflerTier = 1;
      public int sizeParam = 1;
      public GuiRegistryBlockPicker.PickResult customCoil = null;
      public GuiRegistryBlockPicker.PickResult customEnergy = null;
      public GuiRegistryBlockPicker.PickResult customInputBus = null;
      public GuiRegistryBlockPicker.PickResult customOutputBus = null;
      public GuiRegistryBlockPicker.PickResult customInputHatch = null;
      public GuiRegistryBlockPicker.PickResult customOutputHatch = null;
      public GuiRegistryBlockPicker.PickResult customMaint = null;
      public GuiRegistryBlockPicker.PickResult customMuffler = null;
      public GuiRegistryBlockPicker.PickResult customGlass = null;
      public GuiRegistryBlockPicker.PickResult customCatalyst = null;
      public GuiRegistryBlockPicker.PickResult customData = null;
      public GuiRegistryBlockPicker.PickResult customParam = null;
      public GuiRegistryBlockPicker.PickResult customRotor = null;
      public GuiRegistryBlockPicker.PickResult customCapacitor = null;
      public GuiRegistryBlockPicker.PickResult customPipeCasing = null;
      public GuiRegistryBlockPicker.PickResult customUnitCasing = null;
      public GuiRegistryBlockPicker.PickResult customManipulator = null;
      public GuiRegistryBlockPicker.PickResult customPiston = null;
      public GuiRegistryBlockPicker.PickResult customEssentia = null;
      public GuiRegistryBlockPicker.PickResult customCasing = null;
   }

   public static enum PresetType {
      EBF("EBF (Електродоменна піч)", "3x4x3 • Котушки + повний набір люків", true, true, true, true, true, false, false),
      COKE_OVEN("Coke Oven (Коксова піч)", "3x3x3 • Порожня всередині (цегла)", false, false, false, false, false, false, false),
      PYROLYSE("Pyrolyse Oven (Піролізна піч)", "5x4x5 • Котушки + усі люки", true, true, true, true, true, false, false),
      CLEANROOM("Cleanroom (Чиста кімната)", "5–9 • Плазмобетон, фільтри, скло", false, true, false, true, false, true, true),
      VACUUM_FREEZER("Vacuum Freezer (Морозилка)", "3x3x3 • Frost Proof + люки", false, true, true, true, false, false, false),
      DISTILLATION("Distillation Tower (Дистиляція)", "3xH x3 • Output Hatch по поверхах", false, true, true, true, false, false, true),
      LCR("LCR (Вел. хім. реактор)", "3x3x3 • PTFE + котушки + люки", true, true, true, true, false, false, false),
      PBF("PBF (Примітивна домна)", "3x4x3 • Вогнетривка цегла", false, false, false, false, false, false, false),
      IMPLOSION("Implosion Compressor", "3x3x3 • Solid Steel + люки", false, true, true, true, true, false, false),
      MULTI_SMELTER("Multi Smelter", "3x3x3 • Heat Proof + котушки + люки", true, true, true, true, true, false, false),
      LARGE_STEAM_TURBINE("Large Steam Turbine", "3x3x4 • Turbine Casing + люки", false, false, true, true, false, false, false),
      ASSEMBLY_LINE("Assembly Line (Лінія збірки)", "3x4x5–16 • Скло + рейки + люки", false, true, true, true, false, true, true),
      MEGA_EBF("Mega Blast Furnace (базова)", "5x6x5 • Великі котушки + люки", true, true, true, true, true, false, false),
      OIL_CRACKER("[LV–HV] Oil Cracker (Крекінг)", "5x3x3 • Котушки + люки", true, true, true, true, false, false, false),
      STEAM_OVEN("[Steam] Steam Oven (Парова піч)", "3x3x3 • Бронзова обшивка", false, false, true, false, false, false, false),
      STEAM_GRINDER("[Steam] Steam Grinder (Дробарка)", "3x3x3 • Бронзова обшивка", false, false, true, false, false, false, false),
      LARGE_GAS_TURBINE("[EV–IV] Large Gas Turbine", "3x3x4 • Газова турбіна", false, false, true, true, false, false, false),
      LARGE_PLASMA_TURBINE("[LuV–ZPM] Large Plasma Turbine", "3x3x4 • Плазмова турбіна", false, false, true, true, false, false, false),
      LCE("[EV–IV] Large Combustion Engine", "3x3x4 • Титановий корпус", false, false, true, true, true, false, false),
      ECE("[IV–LuV] Extreme Combustion Engine", "3x3x4 • Вольфрамсталь", false, false, true, true, true, false, false),
      PROCESSING_ARRAY("[EV–IV] Processing Array", "3x3x3 • Вольфрамсталь + люки", false, true, true, true, false, false, false),
      IND_CENTRIFUGE("[EV–IV] Industrial Centrifuge", "3x3x3 • Масив центрифуг", false, true, true, true, false, false, false),
      IND_ELECTROLYZER("[EV–IV] Industrial Electrolyzer", "3x3x3 • Масив електролізерів", false, true, true, true, false, false, false),
      IND_MACERATOR("[EV–IV] Industrial Macerator", "3x3x3 • Масив дробарок", false, true, true, true, false, false, false),
      ORE_DRILL("[EV–IV] Ore Drilling Plant", "3x6x3 • Бурова вишка", false, true, true, true, false, false, false),
      LARGE_HEAT_EXCH("[EV–IV] Large Heat Exchanger", "3x4x3 • Теплообмінник", false, false, true, true, false, false, false),
      MEGA_VF("[LuV–ZPM] Mega Vacuum Freezer", "5x5x5 • Frost Proof + люки", false, true, true, true, false, false, false),
      MEGA_LCR("[LuV–ZPM] Mega Chemical Reactor", "5x5x5 • PTFE + котушки + люки", true, true, true, true, false, false, false),
      FUSION_MK1("[LuV] Fusion Reactor Mk I", "9x3x9 • Кільце + котушки", true, true, true, false, false, false, false),
      FUSION_MK2("[ZPM] Fusion Reactor Mk II", "9x3x9 • Кільце + котушки", true, true, true, false, false, false, false),
      FUSION_MK3("[UV] Fusion Reactor Mk III", "9x3x9 • Кільце + котушки", true, true, true, false, false, false, false),
      SPACE_ELEVATOR("[UV–UEV] Space Elevator (база)", "5x5x5 • Модуль косм. ліфта", false, true, true, true, false, true, false),
      DTPF("[UEV] DTPF (Плазмова кузня)", "7x7x7 • Базовий каркас + скло", true, true, true, true, false, true, false),
      QFT("[UEV] Quantum Force Transformer", "7x7x7 • Каркас + котушки + скло", true, true, true, true, false, true, false),
      WATER_PURIF("[UV–UEV] Water Purification", "5x4x5 • Очистка води + скло", false, true, true, true, false, true, false);

      public final String title;
      public final String subtitle;
      public final boolean hasCoils;
      public final boolean hasEnergy;
      public final boolean hasIO;
      public final boolean hasMaint;
      public final boolean hasMuffler;
      public final boolean hasGlass;
      public final boolean hasSizeParam;

      private PresetType(
         String nullxx,
         String nullxxx,
         boolean nullxxxx,
         boolean nullxxxxx,
         boolean nullxxxxxx,
         boolean nullxxxxxxx,
         boolean nullxxxxxxxx,
         boolean nullxxxxxxxxx,
         boolean nullxxxxxxxxxx
      ) {
         this.title = nullxx;
         this.subtitle = nullxxx;
         this.hasCoils = nullxxxx;
         this.hasEnergy = nullxxxxx;
         this.hasIO = nullxxxxxx;
         this.hasMaint = nullxxxxxxx;
         this.hasMuffler = nullxxxxxxxx;
         this.hasGlass = nullxxxxxxxxx;
         this.hasSizeParam = nullxxxxxxxxxx;
      }
   }
}
