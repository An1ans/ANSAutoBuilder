package com.ans.autobuilder.builder;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.metatileentity.implementations.MTEMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** What a built GregTech multiblock still needs to start. Loaded only when a GregTech machine stands in the world. */
final class LaunchCheck {
   private static final String[] TIERS = {"ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "UHV", "UEV", "UIV", "UMV", "UXV", "MAX"};

   /** Any other error means GregTech stopped before it had seen the hatches. */
   private static boolean aboutHatches(StructureError error) {
      String id = error.getId().name();
      return id.contains("HATCH") || id.contains("MISSING_") || id.contains("MAINTENANCE") || id.contains("MUFFLER") || id.equals("TRANSLATABLE_ERROR");
   }

   private LaunchCheck() {
   }

   private static MTEMultiBlockBase controller(World world, int x, int y, int z) {
      TileEntity tile = world.getTileEntity(x, y, z);
      IMetaTileEntity mte = tile instanceof IGregTechTileEntity ? ((IGregTechTileEntity)tile).getMetaTileEntity() : null;
      return mte instanceof MTEMultiBlockBase ? (MTEMultiBlockBase)mte : null;
   }

   static boolean isController(World world, int x, int y, int z) {
      try {
         return controller(world, x, y, z) != null;
      } catch (RuntimeException | LinkageError ex) {
         return false;
      }
   }

   /** The voltage tier that carries this many EU/t. */
   static String tier(long eut) {
      int t = 0;
      while (t < TIERS.length - 1 && 8L << 2 * t < eut) {
         t++;
      }
      return TIERS[t];
   }

   /** Chat lines, or null when there is no controller at the position. */
   static List<String> report(World world, int x, int y, int z) {
      MTEMultiBlockBase machine = controller(world, x, y, z);
      if (machine == null) {
         return null;
      }
      IGregTechTileEntity base = machine.getBaseMetaTileEntity();
      List<String> out = new ArrayList<>();
      out.add("§b[ANS AutoBuilder]§f Запуск «§e" + machine.getLocalName() + "§f» (" + x + ", " + y + ", " + z + "):");
      boolean unfinished = false;
      boolean complete = machine.checkStructure(true, base);
      if (complete) {
         out.add("§a ✔ Структуру зібрано");
      } else {
         // GregTech keeps its error list private, so the same check is run once more into our own.
         List<StructureError> errors = new ArrayList<>();
         machine.clearHatches();
         machine.checkMachine(base, machine.getControllerSlot(), errors);
         out.add("§c ✘ Структуру не зібрано. GregTech повідомляє:");
         for (int i = 0; i < errors.size() && i < 8; i++) {
            out.add("§c   • §f" + errors.get(i).getDisplayString().replaceAll("\\s*\\n\\s*", " "));
         }
         for (StructureError error : errors) {
            unfinished |= !aboutHatches(error);
         }
         if (errors.size() > 8) {
            out.add("§7   … ще " + (errors.size() - 8));
         }
      }
      recipes(machine, complete, unfinished, out);
      if (machine.getDefaultHasMaintenanceChecks() && !MTEMultiBlockBase.disableMaintenance && machine.getRepairStatus() < machine.getIdealStatus()) {
         StringBuilder tools = new StringBuilder();
         tool(tools, machine.mWrench, "ключ");
         tool(tools, machine.mScrewdriver, "викрутка");
         tool(tools, machine.mSoftMallet, "м'який молоток");
         tool(tools, machine.mHardHammer, "молот");
         tool(tools, machine.mSolderingTool, "паяльник");
         tool(tools, machine.mCrowbar, "лом");
         out.add("§e • Обслуговування через Maintenance Hatch: §f" + tools);
      }
      return out;
   }

   private static void tool(StringBuilder out, boolean fixed, String name) {
      if (!fixed) {
         out.append(out.length() == 0 ? "" : ", ").append(name);
      }
   }

   private static void recipes(MTEMultiBlockBase machine, boolean complete, boolean unfinished, List<String> out) {
      RecipeMap<?> map = machine.getRecipeMap();
      if (map == null) {
         return;
      }
      long low = Long.MAX_VALUE, high = 0L;
      boolean items = false, fluids = false, itemsOut = false, fluidsOut = false;
      for (GTRecipe r : map.getAllRecipes()) {
         if (!r.mEnabled || r.mFakeRecipe) {
            continue;
         }
         if (r.mEUt > 0) {
            low = Math.min(low, r.mEUt);
            high = Math.max(high, r.mEUt);
         }
         items |= any(r.mInputs);
         fluids |= any(r.mFluidInputs);
         itemsOut |= any(r.mOutputs);
         fluidsOut |= any(r.mFluidOutputs);
      }
      // Steam machines share the recipes of electric ones but take no EU.
      boolean steam = machine.getClass().getSimpleName().contains("Steam");
      if (high > 0 && !steam) {
         out.add("§e • Енергія для рецептів: §fвід " + tier(low) + " (" + low + " EU/t) до " + tier(high) + " (" + high + " EU/t)");
      }
      if (unfinished) {
         out.add("§e • §fЛюки перевіряться, коли корпус буде повний.");
         return;
      }
      if (complete && machine.getExoticAndNormalEnergyHatchList().isEmpty() && machine.mInputBusses.isEmpty() && machine.mInputHatches.isEmpty()
         && machine.mOutputBusses.isEmpty() && machine.mOutputHatches.isEmpty() && machine.mDualInputHatches.isEmpty()) {
         // Modules of a bigger machine are fed through it and have no hatches of their own.
         out.add("§e • §fЛюків немає, і GregTech їх тут не вимагає.");
         return;
      }
      if (high > 0 && !steam) {
         long power = 0L;
         int hatches = 0;
         for (MTEHatch hatch : machine.getExoticAndNormalEnergyHatchList()) {
            hatches++;
            power += hatch.maxEUInput() * Math.max(1L, hatch.maxWorkingAmperesIn());
         }
         out.add(hatches == 0 ? "§c   • §fЛюка енергії немає"
            : (power < low ? "§c   • §fЗамало: " : "§a   • §f") + "люків енергії: " + hatches + ", разом до " + power + " EU/t");
      }
      boolean dual = !machine.mDualInputHatches.isEmpty();
      if (items && machine.mInputBusses.isEmpty() && !dual) {
         out.add("§e   • §fНемає вхідної шини: потрібна для рецептів із предметами");
      }
      if (fluids && machine.mInputHatches.isEmpty() && !dual) {
         out.add("§e   • §fНемає вхідного люка: потрібен для рецептів із рідинами");
      }
      if (itemsOut && machine.mOutputBusses.isEmpty()) {
         out.add("§e   • §fНемає вихідної шини: потрібна для рецептів із предметами");
      }
      if (fluidsOut && machine.mOutputHatches.isEmpty()) {
         out.add("§e   • §fНемає вихідного люка: потрібен для рецептів із рідинами");
      }
   }

   private static boolean any(Object[] values) {
      if (values != null) {
         for (Object value : values) {
            if (value != null) {
               return true;
            }
         }
      }
      return false;
   }
}
