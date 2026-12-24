package com.ans.autobuilder.compat;

import com.ans.autobuilder.config.ModConfig;
import cpw.mods.fml.common.FMLLog;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class DeluxeHelper {
   private static boolean loggedBukkitErr = false;
   private static boolean loggedLpErr = false;
   private static boolean loggedSuErr = false;

   public static boolean hasDeluxe(EntityPlayerMP player) {
      if (player == null) {
         return false;
      }
      String name = player.getCommandSenderName();
      UUID uuid = player.getUniqueID();

      if (ModConfig.deluxePlayers != null) {
         for (String entry : ModConfig.deluxePlayers) {
            if (entry != null) {
               String e = entry.trim();
               if (!e.isEmpty() && (e.equalsIgnoreCase(name) || e.equalsIgnoreCase(uuid.toString()))) {
                  return true;
               }
            }
         }
      }

      MinecraftServer server = MinecraftServer.getServer();
      if (ModConfig.opCountsAsDeluxe && server != null && server.getConfigurationManager() != null && server.getConfigurationManager().func_152596_g(player.getGameProfile())) {
         return true;
      }

      if (checkBukkitPermission(uuid, name)) {
         return true;
      }
      if (checkLuckPerms(uuid)) {
         return true;
      }
      return checkServerUtilitiesRanks(player);
   }

   private static boolean checkBukkitPermission(UUID uuid, String name) {
      try {
         Class<?> bukkit = Class.forName("org.bukkit.Bukkit");
         Object bPlayer = null;
         try {
            bPlayer = bukkit.getMethod("getPlayer", UUID.class).invoke(null, uuid);
         } catch (Throwable ignored) {
         }
         if (bPlayer == null) {
            bPlayer = bukkit.getMethod("getPlayerExact", String.class).invoke(null, name);
         }
         if (bPlayer == null) {
            return false;
         }
         Method hasPerm = bPlayer.getClass().getMethod("hasPermission", String.class);
         if (ModConfig.deluxePermissionNode != null && !ModConfig.deluxePermissionNode.isEmpty()
            && Boolean.TRUE.equals(hasPerm.invoke(bPlayer, ModConfig.deluxePermissionNode))) {
            return true;
         }
         if (ModConfig.deluxeGroupName != null && !ModConfig.deluxeGroupName.isEmpty()
            && Boolean.TRUE.equals(hasPerm.invoke(bPlayer, "group." + ModConfig.deluxeGroupName))) {
            return true;
         }
      } catch (ClassNotFoundException ignored) {
         // Pure Forge without Bukkit/Crucible
      } catch (Throwable err) {
         if (!loggedBukkitErr) {
            loggedBukkitErr = true;
            FMLLog.warning("[ANS Deluxe] Bukkit check error: %s", err.getClass().getSimpleName());
         }
      }
      return false;
   }

   private static boolean checkLuckPerms(UUID uuid) {
      try {
         Class<?> lpProvider = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object lp = lpProvider.getMethod("get").invoke(null);
         if (lp == null) {
            return false;
         }
         Object userManager = lp.getClass().getMethod("getUserManager").invoke(lp);
         Object user = userManager.getClass().getMethod("getUser", UUID.class).invoke(userManager, uuid);
         if (user == null) {
            return false;
         }

         String targetGroup = ModConfig.deluxeGroupName != null ? ModConfig.deluxeGroupName.trim() : "";
         if (!targetGroup.isEmpty()) {
            String primaryGroup = (String)user.getClass().getMethod("getPrimaryGroup").invoke(user);
            if (primaryGroup != null && primaryGroup.equalsIgnoreCase(targetGroup)) {
               return true;
            }
            // Also check inherited groups (when Deluxe is a secondary/inherited LuckPerms group)
            try {
               Object queryOptions = lp.getClass().getMethod("getContextManager").invoke(lp);
               Object opts = queryOptions.getClass().getMethod("getStaticQueryOptions").invoke(queryOptions);
               Method getInherited = null;
               for (Method m : user.getClass().getMethods()) {
                  if ("getInheritedGroups".equals(m.getName()) && m.getParameterCount() == 1) {
                     getInherited = m;
                     break;
                  }
               }
               if (getInherited != null && opts != null) {
                  Object groupsObj = getInherited.invoke(user, opts);
                  if (groupsObj instanceof Collection) {
                     for (Object g : (Collection<?>)groupsObj) {
                        Object gName = g.getClass().getMethod("getName").invoke(g);
                        if (gName != null && targetGroup.equalsIgnoreCase(gName.toString())) {
                           return true;
                        }
                     }
                  }
               }
            } catch (Throwable ignored) {
            }
         }

         Object cachedData = user.getClass().getMethod("getCachedData").invoke(user);
         Object permData = cachedData.getClass().getMethod("getPermissionData").invoke(cachedData);
         Method checkPerm = permData.getClass().getMethod("checkPermission", String.class);

         if (ModConfig.deluxePermissionNode != null && !ModConfig.deluxePermissionNode.isEmpty()) {
            Object res = checkPerm.invoke(permData, ModConfig.deluxePermissionNode);
            if (Boolean.TRUE.equals(res.getClass().getMethod("asBoolean").invoke(res))) {
               return true;
            }
         }
         if (!targetGroup.isEmpty()) {
            Object res = checkPerm.invoke(permData, "group." + targetGroup);
            if (Boolean.TRUE.equals(res.getClass().getMethod("asBoolean").invoke(res))) {
               return true;
            }
         }
      } catch (ClassNotFoundException ignored) {
         // LuckPerms not installed
      } catch (Throwable err) {
         if (!loggedLpErr) {
            loggedLpErr = true;
            FMLLog.warning("[ANS Deluxe] LuckPerms check error: %s", err.getClass().getSimpleName());
         }
      }
      return false;
   }

   private static boolean checkServerUtilitiesRanks(EntityPlayerMP player) {
      try {
         Class<?> ranksClass = Class.forName("serverutils.ranks.Ranks");
         Object isActiveObj = ranksClass.getMethod("isActive").invoke(null);
         if (!Boolean.TRUE.equals(isActiveObj)) {
            return false;
         }
         Object ranksInstance = ranksClass.getField("INSTANCE").get(null);
         if (ranksInstance == null) {
            return false;
         }

         // Try PermissionAPI.hasPermission(EntityPlayer, String) first (standard Forge/ServerUtilities 2.4.22)
         if (ModConfig.deluxePermissionNode != null && !ModConfig.deluxePermissionNode.isEmpty()) {
            try {
               Class<?> permApi = Class.forName("serverutils.lib.util.permission.PermissionAPI");
               Object has = permApi.getMethod("hasPermission", net.minecraft.entity.player.EntityPlayer.class, String.class)
                  .invoke(null, player, ModConfig.deluxePermissionNode);
               if (Boolean.TRUE.equals(has)) {
                  return true;
               }
            } catch (Throwable ignored) {
            }
         }

         // Fallback: check Ranks.getPlayerData / getRank match against deluxeGroupName
         String targetGroup = ModConfig.deluxeGroupName != null ? ModConfig.deluxeGroupName.trim() : "";
         if (!targetGroup.isEmpty()) {
            Method getPerm = null;
            for (Method m : ranksInstance.getClass().getMethods()) {
               if ("getPermission".equals(m.getName()) && m.getParameterCount() == 2) {
                  getPerm = m;
                  break;
               }
            }
            if (getPerm != null && ModConfig.deluxePermissionNode != null && !ModConfig.deluxePermissionNode.isEmpty()) {
               Object val = getPerm.invoke(ranksInstance, player, ModConfig.deluxePermissionNode);
               if (val != null && ("true".equalsIgnoreCase(val.toString()) || "1".equals(val.toString()))) {
                  return true;
               }
            }
         }
      } catch (ClassNotFoundException ignored) {
         // ServerUtilities Ranks not installed
      } catch (Throwable err) {
         if (!loggedSuErr) {
            loggedSuErr = true;
            FMLLog.warning("[ANS Deluxe] ServerUtilities Ranks check error: %s", err.getClass().getSimpleName());
         }
      }
      return false;
   }
}
