package com.ans.autobuilder.command;

import com.ans.autobuilder.builder.CraftOrder;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketHighlightBlock;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

public class CommandAnsab extends CommandBase {
   private static final Map<EntityPlayerMP, Long> LAST_CHECK = new WeakHashMap<>();

   public int compareTo(Object value) {
      return this.getCommandName().compareTo(((ICommand)value).getCommandName());
   }

   public String getCommandName() {
      return "ansab";
   }

   public String getCommandUsage(ICommandSender sender) {
      return "/ansab diagnose | pause | resume | check <x> <y> <z> | cancel | status | <нік> stop | emergency lock | emergency unlock";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return true;
   }

   public void processCommand(ICommandSender sender, String[] texts) {
      if (texts.length == 0) {
         sender.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(sender)));
      } else {
         String lowerCase = texts[0].toLowerCase(java.util.Locale.ROOT);
         if ("highlight".equals(lowerCase) && texts.length >= 5) {
            if (sender instanceof EntityPlayerMP) {
               try {
                  int value = Integer.parseInt(texts[1]);
                  int value2 = Integer.parseInt(texts[2]);
                  int value3 = Integer.parseInt(texts[3]);
                  int value4 = Integer.parseInt(texts[4]);
                  if (value < -30000000 || value > 30000000 || value3 < -30000000 || value3 > 30000000 || value2 < 0 || value2 > 255) {
                     sender.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Некоректні координати."));
                     return;
                  }
                  PacketHandler.INSTANCE.sendTo(new PacketHighlightBlock(value, value2, value3, value4), (EntityPlayerMP)sender);
                  sender.addChatMessage(
                     new ChatComponentText("§c[ANS AutoBuilder]§f Підсвічено місце зупинки: §e" + value + ", " + value2 + ", " + value3 + "§f (15 сек).")
                  );
               } catch (NumberFormatException ex) {
               }
            }
         } else if ("check".equals(lowerCase) && texts.length == 4 && sender instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)sender;
            try {
               int x = Integer.parseInt(texts[1]), y = Integer.parseInt(texts[2]), z = Integer.parseInt(texts[3]);
               if (player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) > 64.0 * 64.0) {
                  sender.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Підійдіть до мультиблока ближче ніж на 64 блоки."));
               } else if (!LAST_CHECK.containsKey(player) || System.currentTimeMillis() - LAST_CHECK.get(player) >= 1000L) {
                  // One check scans a whole multiblock, so a chat macro must not run it every tick.
                  LAST_CHECK.put(player, System.currentTimeMillis());
                  ServerAutoBuilder.sendLaunchReport(player, x, y, z);
               }
            } catch (NumberFormatException ex) {
               sender.addChatMessage(new ChatComponentText("§e/ansab check <x> <y> <z>"));
            }
         } else if ("cancel".equals(lowerCase) && texts.length == 1 && sender instanceof EntityPlayerMP) {
            CraftOrder.cancel((EntityPlayerMP)sender);
         } else if ("diagnose".equals(lowerCase) && sender instanceof EntityPlayerMP) {
            for (String text : ServerAutoBuilder.getPlayerDiagnostics((EntityPlayerMP)sender)) {
               sender.addChatMessage(new ChatComponentText(text));
            }
         } else if (("pause".equals(lowerCase) || "resume".equals(lowerCase)) && texts.length == 1 && sender instanceof EntityPlayerMP) {
            ServerAutoBuilder.handleTaskAction((EntityPlayerMP)sender, "pause".equals(lowerCase) ? 4 : 5, "");
         } else if (!sender.canCommandSenderUseCommand(2, "ansab")) {
            sender.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Недостатньо прав для цієї команди."));
         } else if ("emergency".equals(lowerCase) && texts.length == 2) {
            boolean flag = "lock".equalsIgnoreCase(texts[1]);
            if (!flag && !"unlock".equalsIgnoreCase(texts[1])) {
               sender.addChatMessage(new ChatComponentText("§e/ansab emergency lock | unlock"));
            } else {
               int value = ServerAutoBuilder.setEmergencyLocked(flag);
               sender.addChatMessage(
                  new ChatComponentText(
                     flag
                        ? "§c[ANS AutoBuilder] Аварійний стоп активовано. Завдань на паузі: " + value
                        : "§a[ANS AutoBuilder] Аварійний стоп знято. Завдання залишаються на паузі до ручного продовження."
                  )
               );
            }
         } else if (!"status".equals(lowerCase)) {
            if (texts.length >= 2 && "stop".equalsIgnoreCase(texts[1])) {
               String text = texts[0];
               boolean flag = ServerAutoBuilder.forceStopPlayerTasks(text, sender.getCommandSenderName());
               if (flag) {
                  sender.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Усі завдання гравця §e" + text + "§f примусово зупинено."));
               } else {
                  sender.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f У гравця §e" + text + "§f немає активних чи відкладених завдань."));
               }
            } else {
               sender.addChatMessage(new ChatComponentText("§eВикористання: §f" + this.getCommandUsage(sender)));
            }
         } else {
            for (String text : ServerAutoBuilder.getAdminStatusLines()) {
               sender.addChatMessage(new ChatComponentText(text));
            }
         }
      }
   }

   public List addTabCompletionOptions(ICommandSender sender, String[] texts) {
      boolean isAdmin = sender.canCommandSenderUseCommand(2, "ansab");
      if (texts.length == 1) {
         if (!isAdmin) {
            return getListOfStringsMatchingLastWord(texts, new String[]{"diagnose", "pause", "resume", "check", "cancel"});
         }
         String[] allUsernames = MinecraftServer.getServer().getAllUsernames();
         String[] texts2 = new String[]{"diagnose", "pause", "resume", "check", "cancel", "status", "emergency"};
         String[] texts3 = new String[allUsernames.length + texts2.length];
         System.arraycopy(texts2, 0, texts3, 0, texts2.length);
         System.arraycopy(allUsernames, 0, texts3, texts2.length, allUsernames.length);
         return getListOfStringsMatchingLastWord(texts, texts3);
      } else if (!isAdmin) {
         return null;
      } else if (texts.length == 2 && "emergency".equalsIgnoreCase(texts[0])) {
         return getListOfStringsMatchingLastWord(texts, new String[]{"lock", "unlock"});
      } else {
         return texts.length == 2 && !"status".equalsIgnoreCase(texts[0]) ? getListOfStringsMatchingLastWord(texts, new String[]{"stop"}) : null;
      }
   }
}
