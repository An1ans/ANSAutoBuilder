package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

@SideOnly(Side.CLIENT)
public class GtnhMultiblockCatalog {
   private static List<GtnhMultiblockCatalog.DiscoveredMultiblock> CACHE = null;

   public static GtnhMultiblockCatalog.MultiblockCaps detectCaps(GtnhMultiblockCatalog.DiscoveredMultiblock discoveredMultiblock) {
      GtnhMultiblockCatalog.MultiblockCaps multiblockCaps = new GtnhMultiblockCatalog.MultiblockCaps();
      if (discoveredMultiblock == null) {
         return multiblockCaps;
      } else {
         try {
            Object[] fetchMetaTileEntitiesArrayArray = fetchMetaTileEntitiesArray();
            if (fetchMetaTileEntitiesArrayArray == null || discoveredMultiblock.mId < 0 || discoveredMultiblock.mId >= fetchMetaTileEntitiesArrayArray.length || fetchMetaTileEntitiesArrayArray[discoveredMultiblock.mId] == null) {
               return multiblockCaps;
            }

            Object value = fetchMetaTileEntitiesArrayArray[discoveredMultiblock.mId];
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(discoveredMultiblock.displayName).append(" ").append(discoveredMultiblock.className).append(" ");

            try {
               Method method = value.getClass().getMethod("getDescription");
               Object invoke2 = method.invoke(value);
               if (invoke2 instanceof String[]) {
                  String[] textArray = (String[])invoke2;

                  for (int index = 0; index < textArray.length; index++) {
                     if (textArray[index] != null) {
                        stringBuilder.append(textArray[index]).append(" ");
                     }
                  }
               }
            } catch (Throwable throwable) {
            }

            try {
               Method method2 = value.getClass().getMethod("getStructureDescription", ItemStack.class);
               Object invoke3 = method2.invoke(value, discoveredMultiblock.iconStack);
               if (invoke3 instanceof String[]) {
                  String[] textArray2 = (String[])invoke3;

                  for (int index2 = 0; index2 < textArray2.length; index2++) {
                     if (textArray2[index2] != null) {
                        stringBuilder.append(textArray2[index2]).append(" ");
                     }
                  }
               }
            } catch (Throwable throwable2) {
            }

            String text = stringBuilder.toString().toLowerCase();
            if (text.length() > 40) {
               multiblockCaps.hasCoils = text.contains("coil")
                  || text.contains("heating")
                  || text.contains("катушк")
                  || text.contains("котушк")
                  || text.contains("нагреват");
               multiblockCaps.hasEnergy = text.contains("energy")
                  || text.contains("dynamo")
                  || text.contains("laser")
                  || text.contains("power")
                  || text.contains("энерг")
                  || text.contains("енерг")
                  || text.contains("динамо");
               multiblockCaps.hasInputBus = text.contains("input bus")
                  || text.contains("входная шина")
                  || text.contains("входной шлюз")
                  || text.contains("item input")
                  || text.contains("bus")
                  || text.contains("шин");
               multiblockCaps.hasOutputBus = text.contains("output bus")
                  || text.contains("выходная шина")
                  || text.contains("выходной шлюз")
                  || text.contains("item output")
                  || text.contains("bus")
                  || text.contains("шин");
               multiblockCaps.hasInputHatch = text.contains("input hatch")
                  || text.contains("входной люк")
                  || text.contains("fluid input")
                  || text.contains("hatch")
                  || text.contains("люк");
               multiblockCaps.hasOutputHatch = text.contains("output hatch")
                  || text.contains("выходной люк")
                  || text.contains("fluid output")
                  || text.contains("hatch")
                  || text.contains("люк");
               multiblockCaps.hasMaint = text.contains("maintenance") || text.contains("обслуживан") || text.contains("обслугов") || text.contains("ремонт");
               multiblockCaps.hasMuffler = text.contains("muffler") || text.contains("выхлоп") || text.contains("вихлоп") || text.contains("глушит");
               multiblockCaps.hasGlass = text.contains("glass")
                  || text.contains("borosilicate")
                  || text.contains("стекл")
                  || text.contains("скло")
                  || text.contains("боросил");
               multiblockCaps.hasCatalyst = text.contains("catalyst") || text.contains("катализ") || text.contains("каталіз") || text.contains("chemical plant");
               multiblockCaps.hasData = text.contains("data access")
                  || text.contains("data bank")
                  || text.contains("optical")
                  || text.contains("доступ")
                  || text.contains("оптич");
               multiblockCaps.hasParam = text.contains("param") || text.contains("rack") || text.contains("overclock") || text.contains("quantum computer");
               multiblockCaps.hasRotor = text.contains("rotor") || text.contains("turbine") || text.contains("ротор") || text.contains("турбин");
               multiblockCaps.hasCapacitor = text.contains("capacitor") || text.contains("lapotronic") || text.contains("tfft") || text.contains("конденсатор");
               multiblockCaps.hasPipeCasing = text.contains("pipe casing") || text.contains("item pipe") || text.contains("трубн");
               multiblockCaps.hasUnitCasing = text.contains("unit casing")
                  || text.contains("component casing")
                  || text.contains("motor")
                  || text.contains("space elevator")
                  || text.contains("assembly line");
               multiblockCaps.hasManipulator = text.contains("manipulator")
                  || text.contains("shielding")
                  || text.contains("eye of harmony")
                  || text.contains("spacetime");
               multiblockCaps.hasPiston = text.contains("piston") || text.contains("protective") || text.contains("super chest") || text.contains("implosion");
               multiblockCaps.hasEssentia = text.contains("essentia") || text.contains("alchem") || text.contains("эссенц") || text.contains("алхим");
               if (text.contains("max") || text.contains("uxv") || text.contains("umv") || text.contains("uev") || text.contains("uiv")) {
                  multiblockCaps.maxTier = 16;
               } else if (!text.contains("tier")
                  && !text.contains("тир")
                  && !text.contains("height")
                  && !text.contains("length")
                  && !text.contains("layer")
                  && !text.contains("высот")
                  && !text.contains("длин")
                  && !text.contains("слой")
                  && !multiblockCaps.hasCoils
                  && !multiblockCaps.hasGlass) {
                  multiblockCaps.maxTier = 1;
               } else {
                  multiblockCaps.maxTier = 14;
               }
            }
         } catch (Throwable throwable3) {
         }

         return multiblockCaps;
      }
   }

   public static void clearCache() {
      CACHE = null;
   }

   public static List<GtnhMultiblockCatalog.DiscoveredMultiblock> getAllMultiblocks() {
      if (CACHE != null) {
         return CACHE;
      } else {
         ArrayList arrayList = new ArrayList();
         Block block2 = null;

         try {
            Object object = Block.blockRegistry.getObject("gregtech:gt.blockmachines");
            if (object instanceof Block) {
               block2 = (Block)object;
            }
         } catch (Throwable throwable) {
         }

         Item item2 = block2 != null ? Item.getItemFromBlock(block2) : null;
         Object[] fetchMetaTileEntitiesArrayArray = fetchMetaTileEntitiesArray();
         if (fetchMetaTileEntitiesArrayArray != null) {
            for (int index = 0; index < fetchMetaTileEntitiesArrayArray.length; index++) {
               Object value = fetchMetaTileEntitiesArrayArray[index];
               if (value != null) {
                  Class class2 = value.getClass();
                  if (isMultiblockControllerClass(class2)) {
                     String text = class2.getName();
                     String text2 = text.toLowerCase();
                     if (!text2.contains("hatch") && !text2.contains("bus") && !text2.contains("cable") && !text2.contains("pipe") && !text2.contains("wire")) {
                        ItemStack itemStack = item2 != null ? new ItemStack(item2, 1, index) : new ItemStack(Blocks.iron_block);
                        String text3 = resolveName(value, itemStack, class2.getSimpleName());
                        if (text3 != null && !text3.isEmpty() && !text3.startsWith("tile.null")) {
                           String text4 = detectSourceMod(text);
                           arrayList.add(new GtnhMultiblockCatalog.DiscoveredMultiblock(index, text3, class2.getSimpleName(), itemStack, text4));
                        }
                     }
                  }
               }
            }
         }

         Collections.sort(arrayList, new Comparator<GtnhMultiblockCatalog.DiscoveredMultiblock>() {
            public int compare(GtnhMultiblockCatalog.DiscoveredMultiblock block2, GtnhMultiblockCatalog.DiscoveredMultiblock object) {
               return block2.displayName.compareToIgnoreCase(object.displayName);
            }
         });
         CACHE = arrayList;
         return CACHE;
      }
   }

   private static Object[] fetchMetaTileEntitiesArray() {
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

   private static boolean isMultiblockControllerClass(Class<?> class2) {
      for (Class class3 = class2; class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         String text = class3.getSimpleName();
         if (text.contains("MultiBlockBase")
            || text.contains("MultiblockBase")
            || text.contains("MTEMultiBlockBase")
            || text.contains("EnhancedMultiBlockBase")
            || text.contains("GT_MetaTileEntity_MultiBlockBase")
            || text.contains("ExtendedPowerMultiBlockBase")) {
            return true;
         }

         Class[] classArray = class3.getInterfaces();

         for (int index = 0; index < classArray.length; index++) {
            String text2 = classArray[index].getSimpleName();
            if (text2.equals("IConstructable")
               || text2.equals("ISurvivalConstructable")
               || text2.equals("IMultiblockInfoContainer")
               || text2.equals("IAlignmentProvider")) {
               return true;
            }
         }
      }

      return false;
   }

   private static String resolveName(Object value, ItemStack itemStack, String text) {
      try {
         String text2 = itemStack.getDisplayName();
         if (text2 != null && !text2.isEmpty() && !text2.startsWith("tile.") && !text2.startsWith("gt.blockmachines")) {
            return text2;
         }
      } catch (Throwable throwable) {
      }

      try {
         Method method = value.getClass().getMethod("getLocalName");
         Object invoke2 = method.invoke(value);
         if (invoke2 instanceof String && !((String)invoke2).isEmpty()) {
            return (String)invoke2;
         }
      } catch (Throwable throwable2) {
      }

      return text.replace("MTE", "").replace("GT_MetaTileEntity_", "");
   }

   private static String detectSourceMod(String text) {
      String text2 = text.toLowerCase();
      if (text2.contains("gtplusplus")) {
         return "GT++";
      } else if (text2.contains("bartworks")) {
         return "BartWorks";
      } else if (text2.contains("goodgenerator")) {
         return "GoodGen";
      } else if (text2.contains("tectech")) {
         return "TecTech";
      } else if (text2.contains("kekztech")) {
         return "KekzTech";
      } else if (text2.contains("galaxyspace") || text2.contains("amunra")) {
         return "Space";
      } else if (text2.contains("kubatech")) {
         return "KubaTech";
      } else if (text2.contains("bwcrossmod")) {
         return "BW+";
      } else if (text2.contains("gtnhintergalactic")) {
         return "Intergalactic";
      } else {
         return text2.contains("boxplusplus") ? "Box++" : "GT5U";
      }
   }

   public static GtnhPresets.BuiltPreset buildGenericWithController(GtnhMultiblockCatalog.DiscoveredMultiblock discoveredMultiblock, GtnhPresets.PresetConfig presetConfig) {
      String text = discoveredMultiblock.displayName.replaceAll("[^A-Za-z0-9_\\- ]", "").trim();
      if (text.isEmpty()) {
         text = "GT_Multi_" + discoveredMultiblock.mId;
      }

      if (text.length() > 28) {
         text = text.substring(0, 28).trim();
      }

      text = text.replace(' ', '_');
      int max2 = Math.max(1, presetConfig.sizeParam);
      GtnhPresets.BuiltPreset builtPreset = StructureLibCapture.tryCapture(discoveredMultiblock.mId, text, max2, presetConfig);
      if (builtPreset != null && builtPreset.blockCount > 1) {
         applyChoices(builtPreset, presetConfig, discoveredMultiblock.mId);
         return builtPreset;
      } else {
         return null;
      }
   }

   public static boolean hasCoils(GtnhPresets.BuiltPreset builtPreset) {
      if (builtPreset == null) {
         return false;
      } else {
         HashSet hashSet = new HashSet();

         for (SchematicEditorState.BlockCell blockCell : builtPreset.cells.values()) {
            if (hashSet.add(blockCell.blockId << 8 | blockCell.meta) && GuiRegistryBlockPicker.isCoil(Block.getBlockById(blockCell.blockId), blockCell.meta)) {
               return true;
            }
         }

         return false;
      }
   }

   private static void applyChoices(GtnhPresets.BuiltPreset builtPreset, GtnhPresets.PresetConfig presetConfig, int value) {
      GuiRegistryBlockPicker.PickResult[] pickResultArray = new GuiRegistryBlockPicker.PickResult[]{
         presetConfig.customCoil,
         presetConfig.customEnergy,
         presetConfig.customInputBus,
         presetConfig.customOutputBus,
         presetConfig.customInputHatch,
         presetConfig.customOutputHatch,
         presetConfig.customMaint,
         presetConfig.customMuffler,
         presetConfig.customGlass,
         presetConfig.customCatalyst,
         presetConfig.customData,
         presetConfig.customParam,
         presetConfig.customRotor,
         presetConfig.customCapacitor,
         presetConfig.customPipeCasing,
         presetConfig.customUnitCasing,
         presetConfig.customManipulator,
         presetConfig.customPiston,
         presetConfig.customEssentia,
         presetConfig.customCasing
      };
      boolean flag = false;

      for (GuiRegistryBlockPicker.PickResult pickResult : pickResultArray) {
         if (pickResult != null) {
            flag = true;
         }
      }

      if (flag) {
         GuiRegistryBlockPicker.FilterMode[] filterModeArray = new GuiRegistryBlockPicker.FilterMode[]{
            GuiRegistryBlockPicker.FilterMode.COILS,
            GuiRegistryBlockPicker.FilterMode.ENERGY,
            GuiRegistryBlockPicker.FilterMode.INPUT_BUS,
            GuiRegistryBlockPicker.FilterMode.OUTPUT_BUS,
            GuiRegistryBlockPicker.FilterMode.INPUT_HATCH,
            GuiRegistryBlockPicker.FilterMode.OUTPUT_HATCH,
            GuiRegistryBlockPicker.FilterMode.MAINT,
            GuiRegistryBlockPicker.FilterMode.MUFFLER,
            GuiRegistryBlockPicker.FilterMode.GLASS,
            GuiRegistryBlockPicker.FilterMode.CATALYST,
            GuiRegistryBlockPicker.FilterMode.DATA_ACCESS,
            GuiRegistryBlockPicker.FilterMode.PARAM_HATCH,
            GuiRegistryBlockPicker.FilterMode.ROTOR,
            GuiRegistryBlockPicker.FilterMode.CAPACITOR,
            GuiRegistryBlockPicker.FilterMode.PIPE_CASING,
            GuiRegistryBlockPicker.FilterMode.UNIT_CASING,
            GuiRegistryBlockPicker.FilterMode.MANIPULATOR,
            GuiRegistryBlockPicker.FilterMode.PISTON,
            GuiRegistryBlockPicker.FilterMode.ESSENTIA,
            GuiRegistryBlockPicker.FilterMode.CASING
         };
         boolean[] booleanArray = new boolean[pickResultArray.length];
         HashMap map = new HashMap();

         for (long index : new ArrayList<>(builtPreset.cells.keySet())) {
            SchematicEditorState.BlockCell blockCell = builtPreset.cells.get(index);
            Block block2 = Block.getBlockById(blockCell.blockId);
            int short2 = blockCell.tileNbt != null && blockCell.tileNbt.hasKey("mID") ? blockCell.tileNbt.getShort("mID") & '\uffff' : -1;
            if (block2 != null && short2 != value) {
               long value2 = (long)blockCell.blockId << 32 | short2 + 1L << 8 | blockCell.meta;
               Integer integer = (Integer)map.get(value2);
               if (integer == null) {
                  integer = -1;
                  if (GuiRegistryBlockPicker.isCoil(block2, blockCell.meta)) {
                     integer = 0;
                  } else if (Item.getItemFromBlock(block2) != null) {
                     try {
                        ItemStack itemStack = new ItemStack(block2, 1, short2 >= 0 ? short2 : blockCell.meta);
                        String text = Block.blockRegistry.getNameForObject(block2);
                        GuiRegistryBlockPicker.PickResult pickResult2 = new GuiRegistryBlockPicker.PickResult(
                           block2, blockCell.meta, short2, itemStack.getDisplayName(), text + " " + itemStack.getUnlocalizedName(), text.split(":")[0], itemStack
                        );

                        for (int index2 = 1; index2 < filterModeArray.length; index2++) {
                           if (GuiRegistryBlockPicker.matchesSlot(filterModeArray[index2], pickResult2)) {
                              integer = index2;
                              break;
                           }
                        }
                     } catch (Exception exception) {
                     }
                  }

                  map.put(value2, integer);
               }

               if (integer >= 0 && pickResultArray[integer] != null) {
                  booleanArray[integer] = true;
                  int value3 = (int)(index >> 40);
                  int value4 = (int)(index >> 20 & 1048575L);
                  int value5 = (int)(index & 1048575L);
                  if (pickResultArray[integer] == GtnhPresets.SKIP_SLOT) {
                     builtPreset.set(value3, value4, value5, Blocks.air, 0, null);
                  } else {
                     placePickedIfPresent(builtPreset, value3, value4, value5, pickResultArray[integer], blockCell.tileNbt == null ? 2 : blockCell.tileNbt.getByte("mFacing"));
                  }
               }
            }
         }

         for (int index3 = 0; index3 < pickResultArray.length; index3++) {
            if (pickResultArray[index3] != null && pickResultArray[index3] != GtnhPresets.SKIP_SLOT && !booleanArray[index3]) {
               builtPreset.missingSlots = builtPreset.missingSlots + (builtPreset.missingSlots.isEmpty() ? "" : ", ") + filterModeArray[index3].title;
            }
         }
      }
   }

   private static void placePickedIfPresent(GtnhPresets.BuiltPreset builtPreset, int value, int value2, int value3, GuiRegistryBlockPicker.PickResult pickResult, byte value4) {
      if (pickResult != null && pickResult != GtnhPresets.SKIP_SLOT && pickResult.block != null) {
         if (pickResult.gtMid >= 0) {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            nbtTagCompound.setString("id", "BaseMetaTileEntity");
            nbtTagCompound.setInteger("x", value);
            nbtTagCompound.setInteger("y", value2);
            nbtTagCompound.setInteger("z", value3);
            nbtTagCompound.setShort("mID", (short)pickResult.gtMid);
            nbtTagCompound.setByte("mFacing", value4);
            nbtTagCompound.setByte("mColor", (byte)0);
            builtPreset.set(value, value2, value3, pickResult.block, pickResult.meta, nbtTagCompound);
         } else {
            builtPreset.set(value, value2, value3, pickResult.block, pickResult.meta, null);
         }
      }
   }

   public static class DiscoveredMultiblock {
      public final int mId;
      public final String displayName;
      public final String className;
      public final ItemStack iconStack;
      public final String sourceTag;

      public DiscoveredMultiblock(int value, String text, String text2, ItemStack itemStack, String text3) {
         this.mId = value;
         this.displayName = text;
         this.className = text2;
         this.iconStack = itemStack;
         this.sourceTag = text3;
      }
   }

   public static class MultiblockCaps {
      public boolean hasCoils = true;
      public boolean hasEnergy = true;
      public boolean hasInputBus = true;
      public boolean hasOutputBus = true;
      public boolean hasInputHatch = true;
      public boolean hasOutputHatch = true;
      public boolean hasMaint = true;
      public boolean hasMuffler = true;
      public boolean hasGlass = true;
      public boolean hasCatalyst = false;
      public boolean hasData = false;
      public boolean hasParam = false;
      public boolean hasRotor = false;
      public boolean hasCapacitor = false;
      public boolean hasPipeCasing = false;
      public boolean hasUnitCasing = false;
      public boolean hasManipulator = false;
      public boolean hasPiston = false;
      public boolean hasEssentia = false;
      public boolean hasCasing = true;
      public int maxTier = 16;
   }
}
