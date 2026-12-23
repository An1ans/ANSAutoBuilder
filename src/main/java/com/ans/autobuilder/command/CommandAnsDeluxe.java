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
      return this.func_71517_b().compareTo(((ICommand)var1).func_71517_b());
   }

   public String func_71517_b() {
      return "ansdeluxe";
   }

   public String func_71518_a(ICommandSender var1) {
      return "/ansdeluxe <add|remove|list|check> [нік]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void func_71515_b(ICommandSender var1, String[] var2) {
      if (var2.length == 0) {
         var1.func_145747_a(new ChatComponentText("§eВикористання: §f" + this.func_71518_a(var1)));
      } else {
         String var3 = var2[0].toLowerCase();
         if (!var3.equals("list")) {
            if (var2.length < 2) {
               var1.func_145747_a(new ChatComponentText("§cВкажіть нікнейм гравця: §f" + this.func_71518_a(var1)));
            } else {
               String var7 = var2[1];
               if (var3.equals("add")) {
                  boolean var5 = ModConfig.addDeluxePlayer(var7);
                  var1.func_145747_a(
                     new ChatComponentText(
                        var5
                           ? "§a[ANS AutoBuilder]§f Гравцю §e" + var7 + "§f видано привілей §dDeluxe§f."
                           : "§e[ANS AutoBuilder]§f Гравець §e" + var7 + "§f вже є у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(var7);
               } else if (var3.equals("remove")) {
                  boolean var8 = ModConfig.removeDeluxePlayer(var7);
                  var1.func_145747_a(
                     new ChatComponentText(
                        var8
                           ? "§e[ANS AutoBuilder]§f У гравця §e" + var7 + "§f забрано привілей §dDeluxe§f."
                           : "§c[ANS AutoBuilder]§f Гравця §e" + var7 + "§f не знайдено у списку Deluxe."
                     )
                  );
                  this.syncOnlinePlayer(var7);
               } else if (var3.equals("check")) {
                  EntityPlayerMP var9 = MinecraftServer.func_71276_C().func_71203_ab().func_152612_a(var7);
                  if (var9 == null) {
                     var1.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Гравець §e" + var7 + "§f не в мережі."));
                  } else {
                     boolean var6 = DeluxeHelper.hasDeluxe(var9);
                     var1.func_145747_a(
                        new ChatComponentText(
                           "§d[ANS AutoBuilder]§f Статус §e"
                              + var7
                              + "§f: "
                              + (var6 ? "§aDeluxe (без обмеження відстані)" : "§eЗвичайний (радіус " + ModConfig.normalBuildRadius + " бл.)")
                        )
                     );
                  }
               } else {
                  var1.func_145747_a(new ChatComponentText("§eВикористання: §f" + this.func_71518_a(var1)));
               }
            }
         } else {
            String var4 = ModConfig.deluxePlayers != null && ModConfig.deluxePlayers.length != 0
               ? String.join(", ", Arrays.asList(ModConfig.deluxePlayers))
               : "(порожньо)";
            var1.func_145747_a(new ChatComponentText("§d[ANS AutoBuilder]§f Список Deluxe-гравців у конфігу: §e" + var4));
         }
      }
   }

   private void syncOnlinePlayer(String var1) {
      MinecraftServer var2 = MinecraftServer.func_71276_C();
      if (var2 != null && var2.func_71203_ab() != null) {
         EntityPlayerMP var3 = var2.func_71203_ab().func_152612_a(var1);
         if (var3 != null) {
            ServerAutoBuilder.syncStatusToPlayer(var3);
         }
      }
   }

   public List func_71516_a(ICommandSender var1, String[] var2) {
      if (var2.length == 1) {
         return func_71530_a(var2, new String[]{"add", "remove", "list", "check"});
      } else {
         return var2.length == 2 ? func_71530_a(var2, MinecraftServer.func_71276_C().func_71213_z()) : null;
      }
   }
}
