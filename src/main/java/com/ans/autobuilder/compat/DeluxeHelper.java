package com.ans.autobuilder.compat;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.config.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.Event;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class DeluxeHelper {
   private static final Map<String, Class<?>> CLASSES = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> SENT = new ConcurrentHashMap<>();
   private static boolean ranksChecked;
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
         Class<?> bukkit = find("org.bukkit.Bukkit");
         if (bukkit == null) {
            return false;
         }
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
         Class<?> lpProvider = find("net.luckperms.api.LuckPermsProvider");
         if (lpProvider == null) {
            return false;
         }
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
      } catch (Throwable err) {
         if (!loggedLpErr) {
            loggedLpErr = true;
            FMLLog.warning("[ANS Deluxe] LuckPerms check error: %s", err.getClass().getSimpleName());
         }
      }
      return false;
   }

   /**
    * A rank named like {@link ModConfig#deluxeGroupName} (own or inherited, any letter case) is enough;
    * the permission node set to false on the player or a rank takes the mode away again.
    */
   private static boolean checkServerUtilitiesRanks(EntityPlayerMP player) {
      try {
         Class<?> ranksClass = find("serverutils.ranks.Ranks");
         if (ranksClass == null || !Boolean.TRUE.equals(ranksClass.getMethod("isActive").invoke(null))) {
            return false;
         }
         Object ranks = ranksClass.getField("INSTANCE").get(null);
         String node = ModConfig.deluxePermissionNode == null ? "" : ModConfig.deluxePermissionNode.trim();
         if (!node.isEmpty()) {
            Object explicit = ranksClass.getMethod("getPermissionResult", EntityPlayerMP.class, String.class, boolean.class).invoke(ranks, player, node, false);
            if (explicit == Event.Result.DENY) {
               return false;
            }
         }
         String group = ModConfig.deluxeGroupName == null ? "" : ModConfig.deluxeGroupName.trim();
         if (!group.isEmpty() && inherits(ranksClass.getMethod("getPlayerRank", EntityPlayer.class).invoke(ranks, player), group)) {
            return true;
         }
         // Covers the exact node and wildcards such as "ansautobuilder.*".
         Class<?> api = node.isEmpty() ? null : find("serverutils.lib.util.permission.PermissionAPI");
         return api != null && Boolean.TRUE.equals(api.getMethod("hasPermission", EntityPlayer.class, String.class).invoke(null, player, node));
      } catch (Throwable err) {
         if (!loggedSuErr) {
            loggedSuErr = true;
            FMLLog.warning("[ANS Deluxe] ServerUtilities Ranks check error: %s", err);
         }
         return false;
      }
   }

   /** True when a rank with this id is among the parents, at any depth. Parent loops are harmless. */
   static boolean inherits(Object rank, String group) throws ReflectiveOperationException {
      Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
      ArrayDeque<Object> open = new ArrayDeque<>();
      open.add(rank);
      while (!open.isEmpty()) {
         Object next = open.poll();
         for (Object parent : (Collection<?>)next.getClass().getMethod("getActualParents").invoke(next)) {
            if (seen.add(parent)) {
               if (group.equalsIgnoreCase(String.valueOf(parent.getClass().getMethod("getId").invoke(parent)))) {
                  return true;
               }
               open.add(parent);
            }
         }
      }
      return false;
   }

   /** Once a second: a rank given or taken by a command reaches the player's client without a relog. */
   public static void tick(MinecraftServer server) {
      if (!ranksChecked) {
         ranksChecked = true;
         warnAboutDisabledRanks(server);
      }
      for (Object online : server.getConfigurationManager().playerEntityList) {
         EntityPlayerMP player = (EntityPlayerMP)online;
         Boolean sent = SENT.get(player.getUniqueID());
         if (sent != null && sent != hasDeluxe(player)) {
            ServerAutoBuilder.syncStatusToPlayer(player);
         }
      }
   }

   /** Remembers what the client was told last. */
   public static void sent(EntityPlayerMP player, boolean deluxe) {
      SENT.put(player.getUniqueID(), deluxe);
   }

   public static void forget(UUID uuid) {
      SENT.remove(uuid);
   }

   public static void reset() {
      SENT.clear();
      ranksChecked = false;
   }

   private static void warnAboutDisabledRanks(MinecraftServer server) {
      Class<?> ranks = server.isDedicatedServer() ? find("serverutils.ranks.Ranks") : null;
      try {
         if (ranks != null && !Boolean.TRUE.equals(ranks.getMethod("isActive").invoke(null))) {
            FMLLog.warning("[ANS Deluxe] Ранги ServerUtilities вимкнено, тому ранг \"%s\" не дає Deluxe. Увімкніть: "
               + "serverutilities/serverutilities.cfg -> ranks -> enabled=true, і перезапустіть сервер.", ModConfig.deluxeGroupName);
         }
      } catch (ReflectiveOperationException | LinkageError err) {
         FMLLog.warning("[ANS Deluxe] ServerUtilities Ranks check error: %s", err);
      }
   }

   /** Missing optional mods are remembered: the check runs often. */
   private static Class<?> find(String name) {
      Class<?> known = CLASSES.get(name);
      if (known == null) {
         try {
            known = Class.forName(name);
         } catch (ClassNotFoundException | LinkageError missing) {
            known = Void.class;
         }
         CLASSES.put(name, known);
      }
      return known == Void.class ? null : known;
   }
}
