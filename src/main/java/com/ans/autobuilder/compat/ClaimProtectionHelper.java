package com.ans.autobuilder.compat;

import com.ans.autobuilder.config.ModConfig;
import cpw.mods.fml.common.FMLLog;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;

public class ClaimProtectionHelper {
   private static boolean checkedSU = false;
   private static boolean suWarningLogged = false;
   private static Method suBlockEditingMethod = null;
   private static Field suInstanceField = null;

   public static boolean canPlaceAt(WorldServer var0, EntityPlayerMP var1, int var2, int var3, int var4, Block var5, int var6) {
      if (var0 != null && var1 != null && var1.field_71093_bK == var0.field_73011_w.field_76574_g) {
         try {
            if (!var0.func_72962_a(var1, var2, var3, var4) || !var1.func_82247_a(var2, var3, var4, 1, var1.func_70694_bm())) {
               return false;
            }
         } catch (Throwable var10) {
            return false;
         }

         if (!ModConfig.enableClaimProtection) {
            return true;
         } else if (ModConfig.claimBypassForOp && isOp(var1)) {
            return true;
         } else if (!checkServerUtilitiesClaim(var0, var1, var2, var3, var4)) {
            return false;
         } else {
            if (ModConfig.claimCheckBlockPlaceEvent) {
               try {
                  BlockSnapshot var7 = BlockSnapshot.getBlockSnapshot(var0, var2, var3, var4);
                  PlaceEvent var8 = new PlaceEvent(var7, Blocks.field_150350_a, var1);
                  if (MinecraftForge.EVENT_BUS.post(var8) || var8.isCanceled()) {
                     return false;
                  }
               } catch (Throwable var9) {
                  FMLLog.warning("[ANS] Claim event failed: %s", new Object[]{var9.getClass().getSimpleName()});
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean isOp(EntityPlayerMP var0) {
      try {
         MinecraftServer var1 = MinecraftServer.func_71276_C();
         return var1 != null && var1.func_71203_ab() != null ? var1.func_71203_ab().func_152596_g(var0.func_146103_bH()) : false;
      } catch (Throwable var2) {
         return var0.func_70003_b(2, "ansab");
      }
   }

   private static boolean checkServerUtilitiesClaim(WorldServer world, EntityPlayerMP player, int x, int y, int z) {
      if (!checkedSU) {
         checkedSU = true;
         try {
            Class<?> suClass = Class.forName("serverutils.data.ClaimedChunks");
            // ServerUtilities 2.4.22: blockBlockEditing(EntityPlayer, int dim, int x, int y, int z) returns TRUE when BLOCKED
            suBlockEditingMethod = suClass.getMethod(
               "blockBlockEditing", EntityPlayer.class, int.class, int.class, int.class, int.class
            );
            if (!Modifier.isStatic(suBlockEditingMethod.getModifiers())) {
               suInstanceField = suClass.getField("instance");
            } else {
               suInstanceField = null;
            }
         } catch (Throwable err) {
            suBlockEditingMethod = null;
            suInstanceField = null;
            if (!suWarningLogged) {
               suWarningLogged = true;
               FMLLog.warning(
                  "[ANS] ServerUtilities ClaimedChunks API not matched (%s). requireServerUtilities=%s",
                  new Object[]{err.getClass().getSimpleName(), ModConfig.requireServerUtilities}
               );
            }
         }
      }

      if (suBlockEditingMethod != null) {
         try {
            Object target = null;
            if (!Modifier.isStatic(suBlockEditingMethod.getModifiers())) {
               if (suInstanceField == null) {
                  return !ModConfig.requireServerUtilities;
               }
               target = suInstanceField.get(null);
               if (target == null) {
                  return !ModConfig.requireServerUtilities;
               }
            }
            Object blocked = suBlockEditingMethod.invoke(target, player, world.field_73011_w.field_76574_g, x, y, z);
            if (blocked instanceof Boolean) {
               return !((Boolean)blocked);
            }
            return !ModConfig.requireServerUtilities;
         } catch (Throwable err) {
            FMLLog.warning("[ANS] ServerUtilities claim check failed: %s", new Object[]{err.getClass().getSimpleName()});
            return false;
         }
      } else {
         if (ModConfig.requireServerUtilities) {
            return false;
         }
         return ModConfig.claimCheckBlockPlaceEvent;
      }
   }
}
