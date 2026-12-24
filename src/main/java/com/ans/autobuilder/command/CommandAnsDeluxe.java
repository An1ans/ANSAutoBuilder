package com.ans.autobuilder.command;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.compat.DeluxeHelper;
import com.ans.autobuilder.config.ModConfig;
import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

public class CommandAnsDeluxe extends CommandBase {
   public int compareTo(Object var1) {
      return this.getCommandName().compareTo(((ICommand)var1).getCommandName());
   }

   public String getCommandName() {
      return "ansdeluxe";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "/ansdeluxe <add|remove|list|check> [нік]";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public void processCommand(ICommandSender var1, String[] var2) {
      if (var2.length == 0) {
         var1.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(var1)));
      } else {
         String var3 = var2[0].toLowerCase();
         if (!var3.equals("list")) {
            if (var2.length < 2) {
               var1.addChatMessage(new ChatComponentText("§cВкажіть нікнейм гравця: §f" + this.getCommandUsage(var1)));
            } else {
               String var7 = var2[1];
               if (var3.equals("add")) {
                  boolean var5 = ModConfig.addDeluxePlayer(var7);
                  var1.addChatMessage(
                     new ChatComponentText(
                        var5
                           ? "§a[ANS AutoBuilder]§f Гравцю §e" + var7 + "§f видано привілей §dDeluxe§f."
                           : "§e[ANS AutoBuilder]§f Гравець §e" + var7 + "§f вже є у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(var7);
               } else if (var3.equals("remove")) {
                  boolean var8 = ModConfig.removeDeluxePlayer(var7);
                  var1.addChatMessage(
                     new ChatComponentText(
                        var8
                           ? "§e[ANS AutoBuilder]§f У гравця §e" + var7 + "§f забрано привілей §dDeluxe§f."
                           : "§c[ANS AutoBuilder]§f Гравця §e" + var7 + "§f не знайдено у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(var7);
               } else if (var3.equals("check")) {
                  EntityPlayerMP var9 = MinecraftServer.getServer().getConfigurationManager().func_152612_a(var7);
                  if (var9 == null) {
                     var1.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Гравець §e" + var7 + "§f не в мережі."));
                  } else {
                     boolean var6 = DeluxeHelper.hasDeluxe(var9);
                     var1.addChatMessage(
                        new ChatComponentText(
                           "§d[ANS AutoBuilder]§f Статус §e"
                              + var7
                              + "§f: "
                              + (var6 ? "§aDeluxe (без обмеження відстані)" : "§eЗвичайний (радіус " + ModConfig.normalBuildRadius + " бл.)")
                        )
                     );
                  }
               } else {
                  var1.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(var1)));
               }
            }
         } else {
            String var4 = ModConfig.deluxePlayers != null && ModConfig.deluxePlayers.length != 0
               ? String.join(", ", Arrays.asList(ModConfig.deluxePlayers))
               : "(порожньо)";
            var1.addChatMessage(new ChatComponentText("§d[ANS AutoBuilder]§f Список Deluxe-гравців у конфігу: §e" + var4));
         }
      }
   }

   private void syncOnlinePlayer(String var1) {
      MinecraftServer var2 = MinecraftServer.getServer();
      if (var2 != null && var2.getConfigurationManager() != null) {
         EntityPlayerMP var3 = var2.getConfigurationManager().func_152612_a(var1);
         if (var3 != null) {
            ServerAutoBuilder.syncStatusToPlayer(var3);
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2) {
      if (var2.length == 1) {
         return getListOfStringsMatchingLastWord(var2, new String[]{"add", "remove", "list", "check"});
      } else {
         return var2.length == 2 ? getListOfStringsMatchingLastWord(var2, MinecraftServer.getServer().getAllUsernames()) : null;
      }
   }
}
