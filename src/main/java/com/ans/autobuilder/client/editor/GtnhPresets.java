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

   public static int coilTier(int var0) {
      for (int var1 = 0; var1 < COIL_METAS.length; var1++) {
         if (COIL_METAS[var1] == var0) {
            return var1;
         }
      }

      return -1;
   }

   public static void attachTileEntity(Schematic var0, int var1, int var2, int var3, Block var4, int var5, NBTTagCompound var6) {
      if (var0 != null && var4 != null && var6 != null) {
         try {
            TileEntity var7 = null;

            try {
               var7 = var4.createTileEntity(null, var5);
            } catch (Throwable var9) {
            }

            if (var7 == null) {
               var7 = TileEntity.func_145827_c(var6);
            } else {
               NBTTagCompound var8 = (NBTTagCompound)var6.func_74737_b();
               var8.func_74768_a("x", var1);
               var8.func_74768_a("y", var2);
               var8.func_74768_a("z", var3);
               var7.func_145839_a(var8);
            }

            if (var7 != null) {
               var7.field_145851_c = var1;
               var7.field_145848_d = var2;
               var7.field_145849_e = var3;
               var0.setTileEntity(var1, var2, var3, var7);
            }
         } catch (Throwable var10) {
         }
      }
   }

   private static Block resolveBlock(String var0, Block var1) {
      try {
         Object var2 = Block.field_149771_c.func_82594_a(var0);
         if (var2 instanceof Block && var2 != Blocks.field_150350_a) {
            return (Block)var2;
         }
      } catch (Throwable var3) {
      }

      return var1;
   }

   private static NBTTagCompound makeGtTile(int var0, int var1, int var2, int var3, byte var4) {
      NBTTagCompound var5 = new NBTTagCompound();
      var5.func_74778_a("id", "BaseMetaTileEntity");
      var5.func_74768_a("x", var0);
      var5.func_74768_a("y", var1);
      var5.func_74768_a("z", var2);
      var5.func_74777_a("mID", (short)var3);
      var5.func_74774_a("mFacing", var4);
      var5.func_74774_a("mColor", (byte)0);
      var5.func_74757_a("mActive", false);
      return var5;
   }

   private static void setPickedOrDefault(
      GtnhPresets.BuiltPreset var0, int var1, int var2, int var3, GuiRegistryBlockPicker.PickResult var4, int var5, byte var6, Block var7
   ) {
      if (var4 != SKIP_SLOT) {
         if (var4 != null && var4.block != null) {
            if (var4.gtMid >= 0) {
               var0.set(var1, var2, var3, var4.block, var4.meta, makeGtTile(var1, var2, var3, var4.gtMid, var6));
            } else {
               var0.set(var1, var2, var3, var4.block, var4.meta, null);
            }
         } else {
            Block var8 = resolveBlock("gregtech:gt.blockmachines", var7);
            if (var8 != var7) {
               var0.set(var1, var2, var3, var8, 0, makeGtTile(var1, var2, var3, var5, var6));
            } else {
               var0.set(var1, var2, var3, var7, 0, null);
            }
         }
      }
   }

   private static void setCoil(GtnhPresets.BuiltPreset var0, int var1, int var2, int var3, GtnhPresets.PresetConfig var4, Block var5, int var6) {
      if (var4.customCoil != SKIP_SLOT) {
         if (var4.customCoil != null && var4.customCoil.block != null) {
            var0.set(var1, var2, var3, var4.customCoil.block, var4.customCoil.meta, null);
         } else {
            var0.set(var1, var2, var3, var5, var6, null);
         }
      }
   }

   private static void setGlass(GtnhPresets.BuiltPreset var0, int var1, int var2, int var3, GtnhPresets.PresetConfig var4) {
      if (var4.customGlass != SKIP_SLOT) {
         if (var4.customGlass != null && var4.customGlass.block != null) {
            var0.set(var1, var2, var3, var4.customGlass.block, var4.customGlass.meta, null);
         } else {
            Block var5 = resolveBlock("bartworks:BW_GlasBlocks", null);
            if (var5 != null) {
               var0.set(var1, var2, var3, var5, 0, null);
            } else {
               Block var6 = resolveBlock("gregtech:gt.blockglass", Blocks.field_150359_w);
               var0.set(var1, var2, var3, var6, 0, null);
            }
         }
      }
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public static GtnhPresets.BuiltPreset build(GtnhPresets.PresetConfig var0) {
      Block var1 = resolveBlock("gregtech:gt.blockcasings", Blocks.field_150339_S);
      Block var2 = resolveBlock("gregtech:gt.blockcasings2", Blocks.field_150339_S);
      Block var3 = resolveBlock("gregtech:gt.blockcasings3", Blocks.field_150339_S);
      Block var4 = resolveBlock("gregtech:gt.blockcasings4", Blocks.field_150339_S);
      Block var5 = resolveBlock("gregtech:gt.blockcasings5", null);
      Block var6 = resolveBlock("gregtech:gt.blockcasings8", Blocks.field_150371_ca);
      Block var7 = resolveBlock("Railcraft:brick.infernal", Blocks.field_150336_V);
      int var8 = COIL_METAS[clamp(var0.coilIdx, 0, COIL_METAS.length - 1)];
      int var9 = ENERGY_HATCH_IDS[clamp(var0.energyTier, 0, 9)];
      int var10 = INPUT_BUS_IDS[clamp(var0.ioTier, 0, 9)];
      int var11 = OUTPUT_BUS_IDS[clamp(var0.ioTier, 0, 9)];
      int var12 = INPUT_HATCH_IDS[clamp(var0.ioTier, 0, 9)];
      int var13 = OUTPUT_HATCH_IDS[clamp(var0.ioTier, 0, 9)];
      int var14 = MAINT_IDS[clamp(var0.maintIdx, 0, 2)];
      int var15 = MUFFLER_IDS[clamp(var0.mufflerTier, 0, 9)];
      switch (var0.type) {
         case EBF:
            GtnhPresets.BuiltPreset var42 = new GtnhPresets.BuiltPreset("EBF_" + TIER_NAMES[clamp(var0.energyTier, 0, 9)], 3, 4, 3);

            for (int var65 = 0; var65 < 3; var65++) {
               for (int var89 = 0; var89 < 3; var89++) {
                  var42.set(var65, 0, var89, var1, 11, null);
                  var42.set(var65, 3, var89, var1, 11, null);
               }
            }

            for (int var66 = 1; var66 <= 2; var66++) {
               for (int var90 = 0; var90 < 3; var90++) {
                  for (int var109 = 0; var109 < 3; var109++) {
                     if (var90 != 1 || var109 != 1) {
                        setCoil(var42, var90, var66, var109, var0, var5, var8);
                     }
                  }
               }
            }

            setPickedOrDefault(var42, 1, 0, 0, null, 1000, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var42, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var42, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var42, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var42, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var42, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var42, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            setPickedOrDefault(var42, 1, 3, 1, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            return var42;
         case COKE_OVEN:
            GtnhPresets.BuiltPreset var41 = new GtnhPresets.BuiltPreset("CokeOven", 3, 3, 3);
            Block var64 = resolveBlock("gregtech:gt.blockcasings4", var7);

            for (int var88 = 0; var88 < 3; var88++) {
               for (int var108 = 0; var108 < 3; var108++) {
                  for (int var118 = 0; var118 < 3; var118++) {
                     if (var108 != 1 || var88 != 1 || var118 != 1) {
                        var41.set(var108, var88, var118, var64, var64 == var7 ? 0 : 15, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var41, 1, 1, 0, null, 108, (byte)2, Blocks.field_150460_al);
            return var41;
         case PYROLYSE:
            GtnhPresets.BuiltPreset var40 = new GtnhPresets.BuiltPreset("Pyrolyse_" + TIER_NAMES[clamp(var0.energyTier, 0, 9)], 5, 4, 5);

            for (int var62 = 0; var62 < 4; var62++) {
               for (int var86 = 0; var86 < 5; var86++) {
                  for (int var107 = 0; var107 < 5; var107++) {
                     boolean var117 = var86 == 0 || var86 == 4 || var107 == 0 || var107 == 4 || var62 == 0 || var62 == 3;
                     if (var117) {
                        var40.set(var86, var62, var107, var1, 0, null);
                     }
                  }
               }
            }

            for (int var63 = 1; var63 <= 3; var63++) {
               for (int var87 = 1; var87 <= 3; var87++) {
                  setCoil(var40, var63, 1, var87, var0, var5, var8);
               }
            }

            setPickedOrDefault(var40, 2, 1, 0, null, 1159, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var40, 1, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var40, 3, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var40, 0, 0, 2, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var40, 4, 0, 2, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var40, 2, 0, 4, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var40, 1, 0, 4, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            setPickedOrDefault(var40, 2, 3, 2, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            return var40;
         case CLEANROOM:
            int var39 = var0.sizeParam <= 5 ? 5 : (var0.sizeParam <= 7 ? 7 : 9);
            GtnhPresets.BuiltPreset var61 = new GtnhPresets.BuiltPreset("Cleanroom_" + var39 + "x" + var39, var39, var39, var39);
            int var85 = var39 / 2;

            for (int var106 = 0; var106 < var39; var106++) {
               for (int var116 = 0; var116 < var39; var116++) {
                  for (int var122 = 0; var122 < var39; var122++) {
                     boolean var123 = var116 == 0 || var116 == var39 - 1 || var122 == 0 || var122 == var39 - 1 || var106 == 0 || var106 == var39 - 1;
                     if (var123) {
                        if (var106 == var39 - 1 && var116 > 0 && var116 < var39 - 1 && var122 > 0 && var122 < var39 - 1) {
                           var61.set(var116, var106, var122, var3, 11, null);
                        } else if (var106 <= 0 || var106 >= var39 - 1 || (var116 <= 1 || var116 >= var39 - 2) && (var122 <= 1 || var122 >= var39 - 2)) {
                           var61.set(var116, var106, var122, var3, 10, null);
                        } else {
                           setGlass(var61, var116, var106, var122, var0);
                        }
                     }
                  }
               }
            }

            setPickedOrDefault(var61, var85, var39 - 1, var85, null, 1172, (byte)1, Blocks.field_150461_bJ);
            setPickedOrDefault(var61, var85, 0, 0, var0.customEnergy, var9, (byte)2, Blocks.field_150451_bX);
            setPickedOrDefault(var61, var85 + 1, 0, 0, var0.customMaint, var14, (byte)2, Blocks.field_150467_bQ);
            var61.set(var85, 1, 0, Blocks.field_150454_av, 0, null);
            var61.set(var85, 2, 0, Blocks.field_150454_av, 8, null);
            return var61;
         case VACUUM_FREEZER:
            GtnhPresets.BuiltPreset var38 = new GtnhPresets.BuiltPreset("VacuumFreezer", 3, 3, 3);

            for (int var60 = 0; var60 < 3; var60++) {
               for (int var84 = 0; var84 < 3; var84++) {
                  for (int var105 = 0; var105 < 3; var105++) {
                     if (var84 != 1 || var60 != 1 || var105 != 1) {
                        var38.set(var84, var60, var105, var2, 1, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var38, 1, 1, 0, null, 1002, (byte)2, Blocks.field_150403_cj);
            setPickedOrDefault(var38, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var38, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var38, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var38, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var38, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var38, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var38;
         case DISTILLATION:
            int var37 = clamp(var0.sizeParam, 4, 12);
            GtnhPresets.BuiltPreset var59 = new GtnhPresets.BuiltPreset("DistillationTower_H" + var37, 3, var37, 3);

            for (int var83 = 0; var83 < var37; var83++) {
               for (int var104 = 0; var104 < 3; var104++) {
                  for (int var115 = 0; var115 < 3; var115++) {
                     if (var83 <= 0 || var83 >= var37 - 1 || var104 != 1 || var115 != 1) {
                        var59.set(var104, var83, var115, var4, 1, null);
                     }
                  }
               }

               if (var83 > 0) {
                  setPickedOrDefault(var59, 2, var83, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
               }
            }

            setPickedOrDefault(var59, 1, 0, 0, null, 1126, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var59, 0, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var59, 2, 0, 0, var0.customInputHatch, var12, (byte)2, Blocks.field_150383_bp);
            setPickedOrDefault(var59, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var59, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var59;
         case LCR:
            GtnhPresets.BuiltPreset var36 = new GtnhPresets.BuiltPreset("LCR", 3, 3, 3);

            for (int var58 = 0; var58 < 3; var58++) {
               for (int var82 = 0; var82 < 3; var82++) {
                  for (int var103 = 0; var103 < 3; var103++) {
                     if (var82 == 1 && var58 == 1 && var103 == 1) {
                        setCoil(var36, var82, var58, var103, var0, var5, var8);
                     } else if (var82 == 1 && var58 == 2 && var103 == 1) {
                        var36.set(var82, var58, var103, var6, 1, null);
                     } else {
                        var36.set(var82, var58, var103, var6, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var36, 1, 1, 0, null, 1169, (byte)2, Blocks.field_150382_bo);
            setPickedOrDefault(var36, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var36, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var36, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var36, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var36, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var36, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var36;
         case PBF:
         default:
            GtnhPresets.BuiltPreset var35 = new GtnhPresets.BuiltPreset("PBF", 3, 4, 3);

            for (int var57 = 0; var57 < 4; var57++) {
               for (int var81 = 0; var81 < 3; var81++) {
                  for (int var102 = 0; var102 < 3; var102++) {
                     if (var57 <= 0 || var81 != 1 || var102 != 1) {
                        var35.set(var81, var57, var102, var4, 15, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var35, 1, 1, 0, null, 109, (byte)2, Blocks.field_150460_al);
            return var35;
         case IMPLOSION:
            GtnhPresets.BuiltPreset var34 = new GtnhPresets.BuiltPreset("ImplosionCompressor", 3, 3, 3);

            for (int var56 = 0; var56 < 3; var56++) {
               for (int var80 = 0; var80 < 3; var80++) {
                  for (int var101 = 0; var101 < 3; var101++) {
                     if (var80 != 1 || var56 != 1 || var101 != 1) {
                        var34.set(var80, var56, var101, var2, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var34, 1, 1, 0, null, 1001, (byte)2, Blocks.field_150331_J);
            setPickedOrDefault(var34, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var34, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var34, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var34, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            setPickedOrDefault(var34, 1, 2, 1, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            return var34;
         case MULTI_SMELTER:
            GtnhPresets.BuiltPreset var33 = new GtnhPresets.BuiltPreset("MultiSmelter", 3, 3, 3);

            for (int var55 = 0; var55 < 3; var55++) {
               for (int var79 = 0; var79 < 3; var79++) {
                  var33.set(var55, 0, var79, var1, 11, null);
                  var33.set(var55, 2, var79, var1, 11, null);
                  if (var55 != 1 || var79 != 1) {
                     setCoil(var33, var55, 1, var79, var0, var5, var8);
                  }
               }
            }

            setPickedOrDefault(var33, 1, 0, 0, null, 1003, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var33, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var33, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var33, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var33, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            setPickedOrDefault(var33, 1, 2, 1, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            return var33;
         case LARGE_STEAM_TURBINE:
            GtnhPresets.BuiltPreset var32 = new GtnhPresets.BuiltPreset("LargeSteamTurbine", 3, 3, 4);

            for (int var54 = 0; var54 < 3; var54++) {
               for (int var78 = 0; var78 < 3; var78++) {
                  for (int var100 = 0; var100 < 4; var100++) {
                     if (var78 != 1 || var54 != 1 || var100 != 1 && var100 != 2) {
                        var32.set(var78, var54, var100, var4, 9, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var32, 1, 1, 0, null, 1131, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var32, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var32, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var32, 0, 0, 2, var0.customMaint, var14, (byte)4, Blocks.field_150467_bQ);
            return var32;
         case ASSEMBLY_LINE:
            int var31 = clamp(var0.sizeParam, 5, 16);
            GtnhPresets.BuiltPreset var53 = new GtnhPresets.BuiltPreset("AssemblyLine_L" + var31, 3, 4, var31);

            for (int var77 = 0; var77 < var31; var77++) {
               setPickedOrDefault(var53, 1, 0, var77, var0.customInputBus, var10, (byte)0, Blocks.field_150486_ae);
               var53.set(0, 0, var77, var2, 0, null);
               var53.set(2, 0, var77, var2, 0, null);
               setGlass(var53, 0, 1, var77, var0);
               setGlass(var53, 2, 1, var77, var0);
               var53.set(0, 2, var77, var2, 5, null);
               var53.set(2, 2, var77, var2, 5, null);
               var53.set(1, 2, var77, var2, 9, null);
               var53.set(0, 3, var77, var2, 0, null);
               var53.set(1, 3, var77, var2, 0, null);
               var53.set(2, 3, var77, var2, 0, null);
            }

            setPickedOrDefault(var53, 1, 1, 0, null, 1170, (byte)2, Blocks.field_150462_ai);
            setPickedOrDefault(var53, 1, 0, var31 - 1, var0.customOutputBus, var11, (byte)3, Blocks.field_150486_ae);
            setPickedOrDefault(var53, 1, 3, var31 - 1, var0.customEnergy, var9, (byte)1, Blocks.field_150451_bX);
            setPickedOrDefault(var53, 0, 3, 0, var0.customMaint, var14, (byte)4, Blocks.field_150467_bQ);
            return var53;
         case MEGA_EBF:
            GtnhPresets.BuiltPreset var30 = new GtnhPresets.BuiltPreset("MegaEBF_base", 5, 6, 5);

            for (int var51 = 0; var51 < 5; var51++) {
               for (int var75 = 0; var75 < 5; var75++) {
                  var30.set(var51, 0, var75, var1, 11, null);
                  var30.set(var51, 5, var75, var1, 11, null);
               }
            }

            for (int var52 = 1; var52 <= 4; var52++) {
               for (int var76 = 0; var76 < 5; var76++) {
                  for (int var99 = 0; var99 < 5; var99++) {
                     boolean var114 = var76 == 0 || var76 == 4 || var99 == 0 || var99 == 4;
                     if (var114) {
                        setCoil(var30, var76, var52, var99, var0, var5, var8);
                     }
                  }
               }
            }

            setPickedOrDefault(var30, 2, 0, 0, null, 1000, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var30, 1, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var30, 3, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var30, 0, 0, 2, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var30, 4, 0, 2, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var30, 2, 0, 4, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var30, 1, 0, 4, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            setPickedOrDefault(var30, 2, 5, 2, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            return var30;
         case OIL_CRACKER:
            GtnhPresets.BuiltPreset var29 = new GtnhPresets.BuiltPreset("OilCracker", 5, 3, 3);

            for (int var50 = 0; var50 < 3; var50++) {
               for (int var74 = 0; var74 < 5; var74++) {
                  for (int var98 = 0; var98 < 3; var98++) {
                     if (var74 != 1 && var74 != 3) {
                        if (var50 != 1 || var98 != 1) {
                           var29.set(var74, var50, var98, var4, 1, null);
                        }
                     } else if (var50 != 1 || var98 != 1) {
                        setCoil(var29, var74, var50, var98, var0, var5, var8);
                     }
                  }
               }
            }

            setPickedOrDefault(var29, 2, 1, 0, null, 1169, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var29, 0, 1, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var29, 4, 1, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var29, 2, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var29, 2, 0, 0, var0.customMaint, var14, (byte)2, Blocks.field_150467_bQ);
            return var29;
         case STEAM_OVEN:
         case STEAM_GRINDER:
            GtnhPresets.BuiltPreset var28 = new GtnhPresets.BuiltPreset(var0.type == GtnhPresets.PresetType.STEAM_OVEN ? "SteamOven" : "SteamGrinder", 3, 3, 3);

            for (int var49 = 0; var49 < 3; var49++) {
               for (int var73 = 0; var73 < 3; var73++) {
                  for (int var97 = 0; var97 < 3; var97++) {
                     if (var73 != 1 || var49 != 1 || var97 != 1) {
                        var28.set(var73, var49, var97, var1, 10, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var28, 1, 1, 0, null, 109, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var28, 0, 1, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var28, 2, 1, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            return var28;
         case LARGE_GAS_TURBINE:
         case LARGE_PLASMA_TURBINE:
         case LCE:
         case ECE:
            String var27 = var0.type.name();
            GtnhPresets.BuiltPreset var48 = new GtnhPresets.BuiltPreset(var27, 3, 3, 4);
            int var72 = var0.type != GtnhPresets.PresetType.ECE && var0.type != GtnhPresets.PresetType.LARGE_PLASMA_TURBINE ? 2 : 0;

            for (int var96 = 0; var96 < 3; var96++) {
               for (int var113 = 0; var113 < 3; var113++) {
                  for (int var121 = 0; var121 < 4; var121++) {
                     if (var113 != 1 || var96 != 1 || var121 != 1 && var121 != 2) {
                        var48.set(var113, var96, var121, var4, var72, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var48, 1, 1, 0, null, 1131, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var48, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var48, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var48, 0, 0, 2, var0.customMaint, var14, (byte)4, Blocks.field_150467_bQ);
            if (var0.type.hasMuffler) {
               setPickedOrDefault(var48, 1, 2, 2, var0.customMuffler, var15, (byte)1, Blocks.field_150438_bZ);
            }

            return var48;
         case PROCESSING_ARRAY:
         case IND_CENTRIFUGE:
         case IND_ELECTROLYZER:
         case IND_MACERATOR:
         case LARGE_HEAT_EXCH:
            GtnhPresets.BuiltPreset var26 = new GtnhPresets.BuiltPreset(var0.type.name(), 3, var0.type == GtnhPresets.PresetType.LARGE_HEAT_EXCH ? 4 : 3, 3);

            for (int var47 = 0; var47 < var26.height; var47++) {
               for (int var71 = 0; var71 < 3; var71++) {
                  for (int var95 = 0; var95 < 3; var95++) {
                     if (var71 != 1 || var47 <= 0 || var47 >= var26.height - 1 || var95 != 1) {
                        var26.set(var71, var47, var95, var4, 0, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var26, 1, 1, 0, null, 1000, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var26, 0, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var26, 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var26, 0, 0, 1, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var26, 2, 0, 1, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            if (var0.type.hasEnergy) {
               setPickedOrDefault(var26, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            }

            setPickedOrDefault(var26, 0, 0, 2, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var26;
         case ORE_DRILL:
            GtnhPresets.BuiltPreset var25 = new GtnhPresets.BuiltPreset("OreDrillingPlant", 3, 6, 3);

            for (int var45 = 0; var45 < 3; var45++) {
               for (int var70 = 0; var70 < 3; var70++) {
                  var25.set(var45, 0, var70, var2, 0, null);
               }
            }

            for (int var46 = 1; var46 < 6; var46++) {
               var25.set(0, var46, 0, var4, 1, null);
               var25.set(2, var46, 0, var4, 1, null);
               var25.set(0, var46, 2, var4, 1, null);
               var25.set(2, var46, 2, var4, 1, null);
               var25.set(1, var46, 1, var2, 12, null);
            }

            setPickedOrDefault(var25, 1, 0, 0, null, 1000, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var25, 0, 0, 1, var0.customOutputBus, var11, (byte)4, Blocks.field_150486_ae);
            setPickedOrDefault(var25, 1, 0, 2, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var25, 2, 0, 1, var0.customMaint, var14, (byte)5, Blocks.field_150467_bQ);
            return var25;
         case MEGA_VF:
         case MEGA_LCR:
            boolean var24 = var0.type == GtnhPresets.PresetType.MEGA_LCR;
            GtnhPresets.BuiltPreset var44 = new GtnhPresets.BuiltPreset(var24 ? "MegaLCR" : "MegaVacuumFreezer", 5, 5, 5);

            for (int var68 = 0; var68 < 5; var68++) {
               for (int var93 = 0; var93 < 5; var93++) {
                  for (int var112 = 0; var112 < 5; var112++) {
                     boolean var120 = var93 == 0 || var93 == 4 || var112 == 0 || var112 == 4 || var68 == 0 || var68 == 4;
                     if (var120) {
                        var44.set(var93, var68, var112, var24 ? var6 : var2, var24 ? 0 : 1, null);
                     }
                  }
               }
            }

            if (var24) {
               for (int var69 = 1; var69 <= 3; var69++) {
                  for (int var94 = 1; var94 <= 3; var94++) {
                     setCoil(var44, var69, 2, var94, var0, var5, var8);
                  }
               }
            }

            setPickedOrDefault(var44, 2, 1, 0, null, var24 ? 1169 : 1002, (byte)2, Blocks.field_150460_al);
            setPickedOrDefault(var44, 1, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var44, 3, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var44, 0, 0, 2, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var44, 4, 0, 2, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var44, 2, 0, 4, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var44, 1, 0, 4, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var44;
         case FUSION_MK1:
         case FUSION_MK2:
         case FUSION_MK3:
            GtnhPresets.BuiltPreset var23 = new GtnhPresets.BuiltPreset(var0.type.name(), 9, 3, 9);
            byte var43 = 4;
            byte var67 = 4;

            for (int var92 = 0; var92 < 9; var92++) {
               for (int var111 = 0; var111 < 9; var111++) {
                  double var119 = Math.sqrt((var92 - var43) * (var92 - var43) + (var111 - var67) * (var111 - var67));
                  if (var119 >= 2.8 && var119 <= 4.3) {
                     var23.set(var92, 0, var111, var4, 6, null);
                     var23.set(var92, 2, var111, var4, 6, null);
                     if (var119 >= 3.3 && var119 <= 3.9) {
                        setCoil(var23, var92, 1, var111, var0, var5, var8);
                     } else {
                        var23.set(var92, 1, var111, var4, 6, null);
                     }
                  }
               }
            }

            setPickedOrDefault(var23, 4, 1, 0, null, 1000, (byte)2, Blocks.field_150461_bJ);
            setPickedOrDefault(var23, 0, 1, 4, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var23, 8, 1, 4, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var23, 4, 1, 8, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            return var23;
         case SPACE_ELEVATOR:
         case DTPF:
         case QFT:
         case WATER_PURIF:
            int var16 = var0.type != GtnhPresets.PresetType.DTPF && var0.type != GtnhPresets.PresetType.QFT ? 5 : 7;
            GtnhPresets.BuiltPreset var17 = new GtnhPresets.BuiltPreset(var0.type.name(), var16, var16, var16);
            int var18 = var16 / 2;

            for (int var19 = 0; var19 < var16; var19++) {
               for (int var20 = 0; var20 < var16; var20++) {
                  for (int var21 = 0; var21 < var16; var21++) {
                     boolean var22 = var20 == 0 || var20 == var16 - 1 || var21 == 0 || var21 == var16 - 1 || var19 == 0 || var19 == var16 - 1;
                     if (var22) {
                        if (var19 <= 0 || var19 >= var16 - 1 || var20 != var18 && var21 != var18) {
                           var17.set(var20, var19, var21, var6, 0, null);
                        } else {
                           setGlass(var17, var20, var19, var21, var0);
                        }
                     }
                  }
               }
            }

            if (var0.type.hasCoils) {
               for (int var91 = 1; var91 < var16 - 1; var91++) {
                  for (int var110 = 1; var110 < var16 - 1; var110++) {
                     if (var91 == 1 || var91 == var16 - 2 || var110 == 1 || var110 == var16 - 2) {
                        setCoil(var17, var91, 1, var110, var0, var5, var8);
                     }
                  }
               }
            }

            setPickedOrDefault(var17, var18, 1, 0, null, 1000, (byte)2, Blocks.field_150461_bJ);
            setPickedOrDefault(var17, 1, 0, 0, var0.customInputBus, var10, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var17, var16 - 2, 0, 0, var0.customOutputBus, var11, (byte)2, Blocks.field_150486_ae);
            setPickedOrDefault(var17, 0, 0, var18, var0.customInputHatch, var12, (byte)4, Blocks.field_150383_bp);
            setPickedOrDefault(var17, var16 - 1, 0, var18, var0.customOutputHatch, var13, (byte)5, Blocks.field_150383_bp);
            setPickedOrDefault(var17, var18, 0, var16 - 1, var0.customEnergy, var9, (byte)3, Blocks.field_150451_bX);
            setPickedOrDefault(var17, 1, 0, var16 - 1, var0.customMaint, var14, (byte)3, Blocks.field_150467_bQ);
            return var17;
      }
   }

   public static void loadAsActiveHologram(GtnhPresets.BuiltPreset var0, int var1, int var2, int var3) {
      Schematic var4 = var0.toISchematic();
      SchematicWorld var5 = new SchematicWorld(var4, var0.name + ".schematic");
      var5.position.set(var1, var2, var3);
      var5.isRendering = true;
      SchematicEditorState.clearScene();
      ClientProxy.schematic = var5;
      RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var5);
      SchematicPrinter.INSTANCE.setSchematic(var5);
   }

   public static void addToEditorScene(GtnhPresets.BuiltPreset var0, int var1, int var2, int var3) {
      SchematicEditorState.editorMode = true;
      SchematicEditorState.pushUndo();
      SchematicEditorState.SceneItem var4 = var0.toSceneItem(var1, var2, var3);
      SchematicEditorState.sceneItems.add(var4);
      SchematicEditorState.selectedIndex = SchematicEditorState.sceneItems.size() - 1;
      SchematicEditorState.syncToActiveHologram();
   }

   public static boolean savePresetToFile(GtnhPresets.BuiltPreset var0, File var1) {
      return var1 == null ? false : SchematicFormat.writeToFile(var1, var0.toISchematic(), null);
   }

   public static List<GtnhPresets.PresetType> allPresets() {
      ArrayList var0 = new ArrayList();

      for (GtnhPresets.PresetType var4 : GtnhPresets.PresetType.values()) {
         var0.add(var4);
      }

      return var0;
   }

   public static class BuiltPreset {
      public final String name;
      public final int width;
      public final int height;
      public final int length;
      public final Map<Long, SchematicEditorState.BlockCell> cells = new HashMap<>();
      public String missingSlots = "";
      public int blockCount = 0;

      public BuiltPreset(String var1, int var2, int var3, int var4) {
         this.name = var1;
         this.width = var2;
         this.height = var3;
         this.length = var4;
      }

      public void set(int var1, int var2, int var3, Block var4, int var5, NBTTagCompound var6) {
         if (var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.length) {
            if (var4 != null && var4 != Blocks.field_150350_a) {
               int var7 = Block.func_149682_b(var4);
               long var8 = SchematicEditorState.SceneItem.key(var1, var2, var3);
               if (!this.cells.containsKey(var8)) {
                  this.blockCount++;
               }

               this.cells.put(var8, new SchematicEditorState.BlockCell(var7, var5, var6));
            } else {
               if (this.cells.remove(SchematicEditorState.SceneItem.key(var1, var2, var3)) != null) {
                  this.blockCount--;
               }
            }
         }
      }

      public Schematic toISchematic() {
         Schematic var1 = new Schematic(new ItemStack(Blocks.field_150339_S), this.width, this.height, this.length);

         for (Entry var3 : this.cells.entrySet()) {
            long var4 = (Long)var3.getKey();
            int var6 = (int)(var4 >> 40 & 1048575L);
            int var7 = (int)(var4 >> 20 & 1048575L);
            int var8 = (int)(var4 & 1048575L);
            SchematicEditorState.BlockCell var9 = (SchematicEditorState.BlockCell)var3.getValue();
            Block var10 = Block.func_149729_e(var9.blockId);
            if (var10 != null) {
               var1.setBlock(var6, var7, var8, var10, var9.meta);
               GtnhPresets.attachTileEntity(var1, var6, var7, var8, var10, var9.meta, var9.tileNbt);
            }
         }

         return var1;
      }

      public SchematicEditorState.SceneItem toSceneItem(int var1, int var2, int var3) {
         SchematicEditorState.SceneItem var4 = new SchematicEditorState.SceneItem(this.name, var1, var2, var3, this.width, this.height, this.length);
         var4.blocks.putAll(this.cells);
         return var4;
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
