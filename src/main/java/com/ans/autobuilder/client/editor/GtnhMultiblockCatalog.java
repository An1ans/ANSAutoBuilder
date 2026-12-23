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

   public static GtnhMultiblockCatalog.MultiblockCaps detectCaps(GtnhMultiblockCatalog.DiscoveredMultiblock var0) {
      GtnhMultiblockCatalog.MultiblockCaps var1 = new GtnhMultiblockCatalog.MultiblockCaps();
      if (var0 == null) {
         return var1;
      } else {
         try {
            Object[] var2 = fetchMetaTileEntitiesArray();
            if (var2 == null || var0.mId < 0 || var0.mId >= var2.length || var2[var0.mId] == null) {
               return var1;
            }

            Object var3 = var2[var0.mId];
            StringBuilder var4 = new StringBuilder();
            var4.append(var0.displayName).append(" ").append(var0.className).append(" ");

            try {
               Method var5 = var3.getClass().getMethod("getDescription");
               Object var6 = var5.invoke(var3);
               if (var6 instanceof String[]) {
                  String[] var7 = (String[])var6;

                  for (int var8 = 0; var8 < var7.length; var8++) {
                     if (var7[var8] != null) {
                        var4.append(var7[var8]).append(" ");
                     }
                  }
               }
            } catch (Throwable var10) {
            }

            try {
               Method var12 = var3.getClass().getMethod("getStructureDescription", ItemStack.class);
               Object var14 = var12.invoke(var3, var0.iconStack);
               if (var14 instanceof String[]) {
                  String[] var15 = (String[])var14;

                  for (int var16 = 0; var16 < var15.length; var16++) {
                     if (var15[var16] != null) {
                        var4.append(var15[var16]).append(" ");
                     }
                  }
               }
            } catch (Throwable var9) {
            }

            String var13 = var4.toString().toLowerCase();
            if (var13.length() > 40) {
               var1.hasCoils = var13.contains("coil")
                  || var13.contains("heating")
                  || var13.contains("катушк")
                  || var13.contains("котушк")
                  || var13.contains("нагреват");
               var1.hasEnergy = var13.contains("energy")
                  || var13.contains("dynamo")
                  || var13.contains("laser")
                  || var13.contains("power")
                  || var13.contains("энерг")
                  || var13.contains("енерг")
                  || var13.contains("динамо");
               var1.hasInputBus = var13.contains("input bus")
                  || var13.contains("входная шина")
                  || var13.contains("входной шлюз")
                  || var13.contains("item input")
                  || var13.contains("bus")
                  || var13.contains("шин");
               var1.hasOutputBus = var13.contains("output bus")
                  || var13.contains("выходная шина")
                  || var13.contains("выходной шлюз")
                  || var13.contains("item output")
                  || var13.contains("bus")
                  || var13.contains("шин");
               var1.hasInputHatch = var13.contains("input hatch")
                  || var13.contains("входной люк")
                  || var13.contains("fluid input")
                  || var13.contains("hatch")
                  || var13.contains("люк");
               var1.hasOutputHatch = var13.contains("output hatch")
                  || var13.contains("выходной люк")
                  || var13.contains("fluid output")
                  || var13.contains("hatch")
                  || var13.contains("люк");
               var1.hasMaint = var13.contains("maintenance") || var13.contains("обслуживан") || var13.contains("обслугов") || var13.contains("ремонт");
               var1.hasMuffler = var13.contains("muffler") || var13.contains("выхлоп") || var13.contains("вихлоп") || var13.contains("глушит");
               var1.hasGlass = var13.contains("glass")
                  || var13.contains("borosilicate")
                  || var13.contains("стекл")
                  || var13.contains("скло")
                  || var13.contains("боросил");
               var1.hasCatalyst = var13.contains("catalyst") || var13.contains("катализ") || var13.contains("каталіз") || var13.contains("chemical plant");
               var1.hasData = var13.contains("data access")
                  || var13.contains("data bank")
                  || var13.contains("optical")
                  || var13.contains("доступ")
                  || var13.contains("оптич");
               var1.hasParam = var13.contains("param") || var13.contains("rack") || var13.contains("overclock") || var13.contains("quantum computer");
               var1.hasRotor = var13.contains("rotor") || var13.contains("turbine") || var13.contains("ротор") || var13.contains("турбин");
               var1.hasCapacitor = var13.contains("capacitor") || var13.contains("lapotronic") || var13.contains("tfft") || var13.contains("конденсатор");
               var1.hasPipeCasing = var13.contains("pipe casing") || var13.contains("item pipe") || var13.contains("трубн");
               var1.hasUnitCasing = var13.contains("unit casing")
                  || var13.contains("component casing")
                  || var13.contains("motor")
                  || var13.contains("space elevator")
                  || var13.contains("assembly line");
               var1.hasManipulator = var13.contains("manipulator")
                  || var13.contains("shielding")
                  || var13.contains("eye of harmony")
                  || var13.contains("spacetime");
               var1.hasPiston = var13.contains("piston") || var13.contains("protective") || var13.contains("super chest") || var13.contains("implosion");
               var1.hasEssentia = var13.contains("essentia") || var13.contains("alchem") || var13.contains("эссенц") || var13.contains("алхим");
               if (var13.contains("max") || var13.contains("uxv") || var13.contains("umv") || var13.contains("uev") || var13.contains("uiv")) {
                  var1.maxTier = 16;
               } else if (!var13.contains("tier")
                  && !var13.contains("тир")
                  && !var13.contains("height")
                  && !var13.contains("length")
                  && !var13.contains("layer")
                  && !var13.contains("высот")
                  && !var13.contains("длин")
                  && !var13.contains("слой")
                  && !var1.hasCoils
                  && !var1.hasGlass) {
                  var1.maxTier = 1;
               } else {
                  var1.maxTier = 14;
               }
            }
         } catch (Throwable var11) {
         }

         return var1;
      }
   }

   public static void clearCache() {
      CACHE = null;
   }

   public static List<GtnhMultiblockCatalog.DiscoveredMultiblock> getAllMultiblocks() {
      if (CACHE != null) {
         return CACHE;
      } else {
         ArrayList var0 = new ArrayList();
         Block var1 = null;

         try {
            Object var2 = Block.field_149771_c.func_82594_a("gregtech:gt.blockmachines");
            if (var2 instanceof Block) {
               var1 = (Block)var2;
            }
         } catch (Throwable var12) {
         }

         Item var13 = var1 != null ? Item.func_150898_a(var1) : null;
         Object[] var3 = fetchMetaTileEntitiesArray();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.length; var4++) {
               Object var5 = var3[var4];
               if (var5 != null) {
                  Class var6 = var5.getClass();
                  if (isMultiblockControllerClass(var6)) {
                     String var7 = var6.getName();
                     String var8 = var7.toLowerCase();
                     if (!var8.contains("hatch") && !var8.contains("bus") && !var8.contains("cable") && !var8.contains("pipe") && !var8.contains("wire")) {
                        ItemStack var9 = var13 != null ? new ItemStack(var13, 1, var4) : new ItemStack(Blocks.field_150339_S);
                        String var10 = resolveName(var5, var9, var6.getSimpleName());
                        if (var10 != null && !var10.isEmpty() && !var10.startsWith("tile.null")) {
                           String var11 = detectSourceMod(var7);
                           var0.add(new GtnhMultiblockCatalog.DiscoveredMultiblock(var4, var10, var6.getSimpleName(), var9, var11));
                        }
                     }
                  }
               }
            }
         }

         Collections.sort(var0, new Comparator<GtnhMultiblockCatalog.DiscoveredMultiblock>() {
            public int compare(GtnhMultiblockCatalog.DiscoveredMultiblock var1, GtnhMultiblockCatalog.DiscoveredMultiblock var2) {
               return var1.displayName.compareToIgnoreCase(var2.displayName);
            }
         });
         CACHE = var0;
         return CACHE;
      }
   }

   private static Object[] fetchMetaTileEntitiesArray() {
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

   private static boolean isMultiblockControllerClass(Class<?> var0) {
      for (Class var1 = var0; var1 != null && var1 != Object.class; var1 = var1.getSuperclass()) {
         String var2 = var1.getSimpleName();
         if (var2.contains("MultiBlockBase")
            || var2.contains("MultiblockBase")
            || var2.contains("MTEMultiBlockBase")
            || var2.contains("EnhancedMultiBlockBase")
            || var2.contains("GT_MetaTileEntity_MultiBlockBase")
            || var2.contains("ExtendedPowerMultiBlockBase")) {
            return true;
         }

         Class[] var3 = var1.getInterfaces();

         for (int var4 = 0; var4 < var3.length; var4++) {
            String var5 = var3[var4].getSimpleName();
            if (var5.equals("IConstructable")
               || var5.equals("ISurvivalConstructable")
               || var5.equals("IMultiblockInfoContainer")
               || var5.equals("IAlignmentProvider")) {
               return true;
            }
         }
      }

      return false;
   }

   private static String resolveName(Object var0, ItemStack var1, String var2) {
      try {
         String var3 = var1.func_82833_r();
         if (var3 != null && !var3.isEmpty() && !var3.startsWith("tile.") && !var3.startsWith("gt.blockmachines")) {
            return var3;
         }
      } catch (Throwable var6) {
      }

      try {
         Method var7 = var0.getClass().getMethod("getLocalName");
         Object var4 = var7.invoke(var0);
         if (var4 instanceof String && !((String)var4).isEmpty()) {
            return (String)var4;
         }
      } catch (Throwable var5) {
      }

      return var2.replace("MTE", "").replace("GT_MetaTileEntity_", "");
   }

   private static String detectSourceMod(String var0) {
      String var1 = var0.toLowerCase();
      if (var1.contains("gtplusplus")) {
         return "GT++";
      } else if (var1.contains("bartworks")) {
         return "BartWorks";
      } else if (var1.contains("goodgenerator")) {
         return "GoodGen";
      } else if (var1.contains("tectech")) {
         return "TecTech";
      } else if (var1.contains("kekztech")) {
         return "KekzTech";
      } else if (var1.contains("galaxyspace") || var1.contains("amunra")) {
         return "Space";
      } else if (var1.contains("kubatech")) {
         return "KubaTech";
      } else if (var1.contains("bwcrossmod")) {
         return "BW+";
      } else if (var1.contains("gtnhintergalactic")) {
         return "Intergalactic";
      } else {
         return var1.contains("boxplusplus") ? "Box++" : "GT5U";
      }
   }

   public static GtnhPresets.BuiltPreset buildGenericWithController(GtnhMultiblockCatalog.DiscoveredMultiblock var0, GtnhPresets.PresetConfig var1) {
      String var2 = var0.displayName.replaceAll("[^A-Za-z0-9_\\- ]", "").trim();
      if (var2.isEmpty()) {
         var2 = "GT_Multi_" + var0.mId;
      }

      if (var2.length() > 28) {
         var2 = var2.substring(0, 28).trim();
      }

      var2 = var2.replace(' ', '_');
      int var3 = Math.max(1, var1.sizeParam);
      GtnhPresets.BuiltPreset var4 = StructureLibCapture.tryCapture(var0.mId, var2, var3, var1);
      if (var4 != null && var4.blockCount > 1) {
         applyChoices(var4, var1, var0.mId);
         return var4;
      } else {
         return null;
      }
   }

   public static boolean hasCoils(GtnhPresets.BuiltPreset var0) {
      if (var0 == null) {
         return false;
      } else {
         HashSet var1 = new HashSet();

         for (SchematicEditorState.BlockCell var3 : var0.cells.values()) {
            if (var1.add(var3.blockId << 8 | var3.meta) && GuiRegistryBlockPicker.isCoil(Block.func_149729_e(var3.blockId), var3.meta)) {
               return true;
            }
         }

         return false;
      }
   }

   private static void applyChoices(GtnhPresets.BuiltPreset var0, GtnhPresets.PresetConfig var1, int var2) {
      GuiRegistryBlockPicker.PickResult[] var3 = new GuiRegistryBlockPicker.PickResult[]{
         var1.customCoil,
         var1.customEnergy,
         var1.customInputBus,
         var1.customOutputBus,
         var1.customInputHatch,
         var1.customOutputHatch,
         var1.customMaint,
         var1.customMuffler,
         var1.customGlass,
         var1.customCatalyst,
         var1.customData,
         var1.customParam,
         var1.customRotor,
         var1.customCapacitor,
         var1.customPipeCasing,
         var1.customUnitCasing,
         var1.customManipulator,
         var1.customPiston,
         var1.customEssentia,
         var1.customCasing
      };
      boolean var4 = false;

      for (GuiRegistryBlockPicker.PickResult var8 : var3) {
         if (var8 != null) {
            var4 = true;
         }
      }

      if (var4) {
         GuiRegistryBlockPicker.FilterMode[] var22 = new GuiRegistryBlockPicker.FilterMode[]{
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
         boolean[] var23 = new boolean[var3.length];
         HashMap var24 = new HashMap();

         for (long var9 : new ArrayList<>(var0.cells.keySet())) {
            SchematicEditorState.BlockCell var11 = var0.cells.get(var9);
            Block var12 = Block.func_149729_e(var11.blockId);
            int var13 = var11.tileNbt != null && var11.tileNbt.func_74764_b("mID") ? var11.tileNbt.func_74765_d("mID") & '\uffff' : -1;
            if (var12 != null && var13 != var2) {
               long var14 = (long)var11.blockId << 32 | var13 + 1L << 8 | var11.meta;
               Integer var16 = (Integer)var24.get(var14);
               if (var16 == null) {
                  var16 = -1;
                  if (GuiRegistryBlockPicker.isCoil(var12, var11.meta)) {
                     var16 = 0;
                  } else if (Item.func_150898_a(var12) != null) {
                     try {
                        ItemStack var17 = new ItemStack(var12, 1, var13 >= 0 ? var13 : var11.meta);
                        String var18 = Block.field_149771_c.func_148750_c(var12);
                        GuiRegistryBlockPicker.PickResult var19 = new GuiRegistryBlockPicker.PickResult(
                           var12, var11.meta, var13, var17.func_82833_r(), var18 + " " + var17.func_77977_a(), var18.split(":")[0], var17
                        );

                        for (int var20 = 1; var20 < var22.length; var20++) {
                           if (GuiRegistryBlockPicker.matchesSlot(var22[var20], var19)) {
                              var16 = var20;
                              break;
                           }
                        }
                     } catch (Exception var21) {
                     }
                  }

                  var24.put(var14, var16);
               }

               if (var16 >= 0 && var3[var16] != null) {
                  var23[var16] = true;
                  int var27 = (int)(var9 >> 40);
                  int var28 = (int)(var9 >> 20 & 1048575L);
                  int var29 = (int)(var9 & 1048575L);
                  if (var3[var16] == GtnhPresets.SKIP_SLOT) {
                     var0.set(var27, var28, var29, Blocks.field_150350_a, 0, null);
                  } else {
                     placePickedIfPresent(var0, var27, var28, var29, var3[var16], var11.tileNbt == null ? 2 : var11.tileNbt.func_74771_c("mFacing"));
                  }
               }
            }
         }

         for (int var26 = 0; var26 < var3.length; var26++) {
            if (var3[var26] != null && var3[var26] != GtnhPresets.SKIP_SLOT && !var23[var26]) {
               var0.missingSlots = var0.missingSlots + (var0.missingSlots.isEmpty() ? "" : ", ") + var22[var26].title;
            }
         }
      }
   }

   private static void placePickedIfPresent(GtnhPresets.BuiltPreset var0, int var1, int var2, int var3, GuiRegistryBlockPicker.PickResult var4, byte var5) {
      if (var4 != null && var4 != GtnhPresets.SKIP_SLOT && var4.block != null) {
         if (var4.gtMid >= 0) {
            NBTTagCompound var6 = new NBTTagCompound();
            var6.func_74778_a("id", "BaseMetaTileEntity");
            var6.func_74768_a("x", var1);
            var6.func_74768_a("y", var2);
            var6.func_74768_a("z", var3);
            var6.func_74777_a("mID", (short)var4.gtMid);
            var6.func_74774_a("mFacing", var5);
            var6.func_74774_a("mColor", (byte)0);
            var0.set(var1, var2, var3, var4.block, var4.meta, var6);
         } else {
            var0.set(var1, var2, var3, var4.block, var4.meta, null);
         }
      }
   }

   public static class DiscoveredMultiblock {
      public final int mId;
      public final String displayName;
      public final String className;
      public final ItemStack iconStack;
      public final String sourceTag;

      public DiscoveredMultiblock(int var1, String var2, String var3, ItemStack var4, String var5) {
         this.mId = var1;
         this.displayName = var2;
         this.className = var3;
         this.iconStack = var4;
         this.sourceTag = var5;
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
