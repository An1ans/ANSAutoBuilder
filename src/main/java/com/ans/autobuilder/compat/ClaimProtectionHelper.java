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

   public static boolean canPlaceAt(WorldServer world, EntityPlayerMP player, int value, int value2, int value3, Block block, int value4) {
      if (world != null && player != null && player.dimension == world.provider.dimensionId) {
         try {
            if (!world.canMineBlock(player, value, value2, value3) || !player.canPlayerEdit(value, value2, value3, 1, player.getHeldItem())) {
               return false;
            }
         } catch (Throwable ex) {
            return false;
         }

         if (!ModConfig.enableClaimProtection) {
            return true;
         } else if (ModConfig.claimBypassForOp && isOp(player)) {
            return true;
         } else if (!checkServerUtilitiesClaim(world, player, value, value2, value3)) {
            return false;
         } else {
            if (ModConfig.claimCheckBlockPlaceEvent) {
               try {
                  BlockSnapshot blockSnapshot = BlockSnapshot.getBlockSnapshot(world, value, value2, value3);
                  PlaceEvent placeEvent = new PlaceEvent(blockSnapshot, Blocks.air, player);
                  if (MinecraftForge.EVENT_BUS.post(placeEvent) || placeEvent.isCanceled()) {
                     return false;
                  }
               } catch (Throwable ex) {
                  FMLLog.warning("[ANS] Claim event failed: %s", new Object[]{ex.getClass().getSimpleName()});
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean isOp(EntityPlayerMP player) {
      try {
         MinecraftServer server = MinecraftServer.getServer();
         return server != null && server.getConfigurationManager() != null ? server.getConfigurationManager().func_152596_g(player.getGameProfile()) : false;
      } catch (Throwable ex) {
         return player.canCommandSenderUseCommand(2, "ansab");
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
            Object blocked = suBlockEditingMethod.invoke(target, player, world.provider.dimensionId, x, y, z);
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
