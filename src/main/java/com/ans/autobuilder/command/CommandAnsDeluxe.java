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
   public int compareTo(Object value) {
      return this.getCommandName().compareTo(((ICommand)value).getCommandName());
   }

   public String getCommandName() {
      return "ansdeluxe";
   }

   public String getCommandUsage(ICommandSender sender) {
      return "/ansdeluxe <add|remove|list|check> [нік]";
   }

   public int getRequiredPermissionLevel() {
      return 2;
   }

   public void processCommand(ICommandSender sender, String[] texts) {
      if (texts.length == 0) {
         sender.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(sender)));
      } else {
         String lowerCase = texts[0].toLowerCase();
         if (!lowerCase.equals("list")) {
            if (texts.length < 2) {
               sender.addChatMessage(new ChatComponentText("§cВкажіть нікнейм гравця: §f" + this.getCommandUsage(sender)));
            } else {
               String text = texts[1];
               if (lowerCase.equals("add")) {
                  boolean flag = ModConfig.addDeluxePlayer(text);
                  sender.addChatMessage(
                     new ChatComponentText(
                        flag
                           ? "§a[ANS AutoBuilder]§f Гравцю §e" + text + "§f видано привілей §dDeluxe§f."
                           : "§e[ANS AutoBuilder]§f Гравець §e" + text + "§f вже є у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(text);
               } else if (lowerCase.equals("remove")) {
                  boolean deluxePlayer = ModConfig.removeDeluxePlayer(text);
                  sender.addChatMessage(
                     new ChatComponentText(
                        deluxePlayer
                           ? "§e[ANS AutoBuilder]§f У гравця §e" + text + "§f забрано привілей §dDeluxe§f."
                           : "§c[ANS AutoBuilder]§f Гравця §e" + text + "§f не знайдено у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(text);
               } else if (lowerCase.equals("check")) {
                  EntityPlayerMP player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(text);
                  if (player == null) {
                     sender.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Гравець §e" + text + "§f не в мережі."));
                  } else {
                     boolean hasDeluxe = DeluxeHelper.hasDeluxe(player);
                     sender.addChatMessage(
                        new ChatComponentText(
                           "§d[ANS AutoBuilder]§f Статус §e"
                              + text
                              + "§f: "
                              + (hasDeluxe ? "§aDeluxe (без обмеження відстані)" : "§eЗвичайний (радіус " + ModConfig.normalBuildRadius + " бл.)")
                        )
                     );
                  }
               } else {
                  sender.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(sender)));
               }
            }
         } else {
            String text = ModConfig.deluxePlayers != null && ModConfig.deluxePlayers.length != 0
               ? String.join(", ", Arrays.asList(ModConfig.deluxePlayers))
               : "(порожньо)";
            sender.addChatMessage(new ChatComponentText("§d[ANS AutoBuilder]§f Список Deluxe-гравців у конфігу: §e" + text));
         }
      }
   }

   private void syncOnlinePlayer(String text) {
      MinecraftServer server = MinecraftServer.getServer();
      if (server != null && server.getConfigurationManager() != null) {
         EntityPlayerMP player = server.getConfigurationManager().func_152612_a(text);
         if (player != null) {
            ServerAutoBuilder.syncStatusToPlayer(player);
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] texts) {
      if (texts.length == 1) {
         return getListOfStringsMatchingLastWord(texts, new String[]{"add", "remove", "list", "check"});
      } else {
         return texts.length == 2 ? getListOfStringsMatchingLastWord(texts, MinecraftServer.getServer().getAllUsernames()) : null;
      }
   }
}
