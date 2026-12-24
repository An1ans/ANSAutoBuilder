package com.ans.autobuilder.command;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketHighlightBlock;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

public class CommandAnsab extends CommandBase {
   public int compareTo(Object var1) {
      return this.getCommandName().compareTo(((ICommand)var1).getCommandName());
   }

   public String getCommandName() {
      return "ansab";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "/ansab diagnose | pause | resume | status | <нік> stop | emergency lock | emergency unlock";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public boolean canCommandSenderUseCommand(ICommandSender var1) {
      return true;
   }

   public void processCommand(ICommandSender var1, String[] var2) {
      if (var2.length == 0) {
         var1.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(var1)));
      } else {
         String var3 = var2[0].toLowerCase();
         if ("highlight".equals(var3) && var2.length >= 5) {
            if (var1 instanceof EntityPlayerMP) {
               try {
                  int var12 = Integer.parseInt(var2[1]);
                  int var16 = Integer.parseInt(var2[2]);
                  int var17 = Integer.parseInt(var2[3]);
                  int var7 = Integer.parseInt(var2[4]);
                  if (var12 < -30000000 || var12 > 30000000 || var17 < -30000000 || var17 > 30000000 || var16 < 0 || var16 > 255) {
                     var1.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Некоректні координати."));
                     return;
                  }
                  PacketHandler.INSTANCE.sendTo(new PacketHighlightBlock(var12, var16, var17, var7), (EntityPlayerMP)var1);
                  var1.addChatMessage(
                     new ChatComponentText("§c[ANS AutoBuilder]§f Підсвічено місце зупинки: §e" + var12 + ", " + var16 + ", " + var17 + "§f (15 сек).")
                  );
               } catch (NumberFormatException var8) {
               }
            }
         } else if ("diagnose".equals(var3) && var1 instanceof EntityPlayerMP) {
            for (String var15 : ServerAutoBuilder.getPlayerDiagnostics((EntityPlayerMP)var1)) {
               var1.addChatMessage(new ChatComponentText(var15));
            }
         } else if (("pause".equals(var3) || "resume".equals(var3)) && var2.length == 1 && var1 instanceof EntityPlayerMP) {
            ServerAutoBuilder.handleTaskAction((EntityPlayerMP)var1, "pause".equals(var3) ? 4 : 5, "");
         } else if (!var1.canCommandSenderUseCommand(2, "ansab")) {
            var1.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Недостатньо прав для цієї команди."));
         } else if ("emergency".equals(var3) && var2.length == 2) {
            boolean var10 = "lock".equalsIgnoreCase(var2[1]);
            if (!var10 && !"unlock".equalsIgnoreCase(var2[1])) {
               var1.addChatMessage(new ChatComponentText("§e/ansab emergency lock | unlock"));
            } else {
               int var14 = ServerAutoBuilder.setEmergencyLocked(var10);
               var1.addChatMessage(
                  new ChatComponentText(
                     var10
                        ? "§c[ANS AutoBuilder] Аварійний стоп активовано. Завдань на паузі: " + var14
                        : "§a[ANS AutoBuilder] Аварійний стоп знято. Завдання залишаються на паузі до ручного продовження."
                  )
               );
            }
         } else if (!"status".equals(var3)) {
            if (var2.length >= 2 && "stop".equalsIgnoreCase(var2[1])) {
               String var9 = var2[0];
               boolean var13 = ServerAutoBuilder.forceStopPlayerTasks(var9, var1.getCommandSenderName());
               if (var13) {
                  var1.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Усі завдання гравця §e" + var9 + "§f примусово зупинено."));
               } else {
                  var1.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f У гравця §e" + var9 + "§f немає активних чи відкладених завдань."));
               }
            } else {
               var1.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(var1)));
            }
         } else {
            for (String var6 : ServerAutoBuilder.getAdminStatusLines()) {
               var1.addChatMessage(new ChatComponentText(var6));
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender var1, String[] var2) {
      boolean isAdmin = var1.canCommandSenderUseCommand(2, "ansab");
      if (var2.length == 1) {
         if (!isAdmin) {
            return getListOfStringsMatchingLastWord(var2, new String[]{"diagnose", "pause", "resume"});
         }
         String[] var3 = MinecraftServer.getServer().getAllUsernames();
         String[] var4 = new String[]{"diagnose", "pause", "resume", "status", "emergency"};
         String[] var5 = new String[var3.length + var4.length];
         System.arraycopy(var4, 0, var5, 0, var4.length);
         System.arraycopy(var3, 0, var5, var4.length, var3.length);
         return getListOfStringsMatchingLastWord(var2, var5);
      } else if (!isAdmin) {
         return null;
      } else if (var2.length == 2 && "emergency".equalsIgnoreCase(var2[0])) {
         return getListOfStringsMatchingLastWord(var2, new String[]{"lock", "unlock"});
      } else {
         return var2.length == 2 && !"status".equalsIgnoreCase(var2[0]) ? getListOfStringsMatchingLastWord(var2, new String[]{"stop"}) : null;
      }
   }
}
