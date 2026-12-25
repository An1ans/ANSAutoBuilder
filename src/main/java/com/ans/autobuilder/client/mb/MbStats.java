package com.ans.autobuilder.client.mb;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;

/** Power figures of the hatches placed in a model, and detection of deprecated controllers. GregTech via reflection. */
@SideOnly(Side.CLIENT)
public final class MbStats {
   /** EU/t per amp by GT tier index: ULV .. UXV, MAX. */
   private static final long[] VOLTAGE = {8, 32, 128, 512, 2048, 8192, 32768, 131072, 524288, 2097152, 8388608, 33554432,
         134217728, 536870912, 2147483647};
   private static final String[] LEGACY = {"deprecated", "legacy", "obsolete", "outdated", "will be removed", "застаріл", "устаревш"};

   private MbStats() {
   }

   public static final class Power {
      public int energyHatches;
      /** Voltage of the strongest energy hatch. */
      public long voltage;
      /** Amps over all energy hatches. */
      public long amperes;
      /** Sum of voltage x amps over all energy hatches. */
      public long euPerTick;
   }

   public static long tierVoltage(int tier) {
      return VOLTAGE[Math.max(0, Math.min(VOLTAGE.length - 1, tier))];
   }

   public static Power power(MbModel model) {
      Power power = new Power();
      for (MbModel.Cell c : model.cells.values()) {
         Object mte = c.mteId >= 0 ? metaTileEntity(c.mteId) : null;
         if (mte == null) {
            continue;
         }
         long amps;
         if (isA(mte, "MTEHatchEnergyMulti")) {
            // Covers TecTech multi-amp and laser (tunnel) input hatches.
            amps = number(mte, "maxAmperes");
         } else if (isA(mte, "MTEHatchEnergy")) {
            amps = 2;
         } else {
            continue;
         }
         long voltage = tierVoltage((int)number(mte, "mTier"));
         power.energyHatches++;
         power.voltage = Math.max(power.voltage, voltage);
         power.amperes += amps;
         power.euPerTick += voltage * amps;
      }
      return power;
   }

   public static boolean isLegacy(String displayName, List<String> tooltipLines) {
      if (hasLegacyWord(displayName)) {
         return true;
      }
      if (tooltipLines != null) {
         for (String line : tooltipLines) {
            if (hasLegacyWord(line)) {
               return true;
            }
         }
      }
      return false;
   }

   private static boolean hasLegacyWord(String text) {
      if (text == null) {
         return false;
      }
      String plain = text.replaceAll("\u00a7.", "").toLowerCase(Locale.ROOT);
      for (String word : LEGACY) {
         if (plain.contains(word)) {
            return true;
         }
      }
      return false;
   }

   /** The registered GregTech meta tile entity, or null when GregTech or the id is absent. */
   static Object metaTileEntity(int id) {
      try {
         Object[] all = (Object[])Class.forName("gregtech.api.GregTechAPI").getField("METATILEENTITIES").get(null);
         return id >= 0 && id < all.length ? all[id] : null;
      } catch (Throwable t) {
         return null;
      }
   }

   static boolean isA(Object value, String simpleName) {
      for (Class<?> c = value.getClass(); c != null; c = c.getSuperclass()) {
         if (c.getSimpleName().equals(simpleName)) {
            return true;
         }
      }
      return false;
   }

   private static long number(Object value, String name) {
      for (Class<?> c = value.getClass(); c != null; c = c.getSuperclass()) {
         try {
            Field field = c.getDeclaredField(name);
            field.setAccessible(true);
            return ((Number)field.get(value)).longValue();
         } catch (NoSuchFieldException e) {
            continue;
         } catch (Throwable t) {
            return 0;
         }
      }
      return 0;
   }
}
