package com.ans.aistudio.command;

import com.ans.aistudio.ai.AiSession;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.gui.GuiAnsStudio;
import com.ans.aistudio.gui.GuiDetailProfiles;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.gui.BuilderHub;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketRequestStatus;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class CommandStudio extends CommandBase {
   public int compareTo(Object object) {
      return super.compareTo((ICommand)object);
   }

   public String getCommandName() {
      return "ansstudio";
   }

   public List<String> getCommandAliases() {
      return Arrays.asList("studio", "aistudio");
   }

   public String getCommandUsage(ICommandSender iCommandSender) {
      return "/ansstudio [builder | gen <prompt> | push | clear | import | save <name>]";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public void processCommand(final ICommandSender var1, String[] textArray) {
      final Minecraft var3 = Minecraft.getMinecraft();
      if (textArray.length == 0) {
         var3.func_152344_a(new Runnable() {
            @Override
            public void run() {
               var3.displayGuiScreen(new GuiAnsStudio(ClientProxy.getActiveDocument()));
            }
         });
      } else {
         String lowerCase = textArray[0].toLowerCase(java.util.Locale.ROOT);
         if ("builder".equals(lowerCase)) {
            var3.func_152344_a(new Runnable() {
               @Override
               public void run() {
                  if (var3.thePlayer != null) {
                     PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
                     var3.displayGuiScreen(BuilderHub.open());
                  }
               }
            });
         } else {
            if ("push".equals(lowerCase)) {
               ClientProxy.getActiveDocument().pushToSchematica(var3.thePlayer);
               var1.addChatMessage(new ChatComponentText(EnumChatFormatting.GREEN + "[ANS AI Studio] Схему відправлено у Schematica."));
            } else if ("import".equals(lowerCase)) {
               boolean fromSchematica = ClientProxy.getActiveDocument().loadFromSchematica();
               var1.addChatMessage(
                  new ChatComponentText(
                     fromSchematica
                        ? EnumChatFormatting.GREEN + "[ANS AI Studio] Імпортовано активну схему з Schematica."
                        : EnumChatFormatting.RED + "[ANS AI Studio] У Schematica немає активної схеми."
                  )
               );
            } else if ("clear".equals(lowerCase)) {
               ClientProxy.getActiveDocument().clearAll();
               var1.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW + "[ANS AI Studio] Полотно очищено."));
            } else if ("save".equals(lowerCase) && textArray.length >= 2) {
               String text = textArray[1];
               boolean saveToSchematicFile2 = ClientProxy.getActiveDocument().saveToSchematicFile(text);
               var1.addChatMessage(
                  new ChatComponentText(
                     saveToSchematicFile2
                        ? EnumChatFormatting.GREEN + "[ANS AI Studio] Збережено: " + ClientProxy.getActiveDocument().getName() + ".schematic"
                        : EnumChatFormatting.RED + "[ANS AI Studio] Помилка збереження."
                  )
               );
            } else if ("gen".equals(lowerCase) && textArray.length >= 2) {
               AiSession.open();
               AiSession.start(this.joinArgs(textArray, 1), GuiDetailProfiles.wishes(), null, null, false);
               var3.func_152344_a(new Runnable() {
                  @Override
                  public void run() {
                     var3.displayGuiScreen(new GuiAnsStudio(ClientProxy.getActiveDocument(), 1));
                  }
               });
            } else {
               var1.addChatMessage(new ChatComponentText(EnumChatFormatting.GRAY + this.getCommandUsage(var1)));
            }
         }
      }
   }

   private String joinArgs(String[] textArray, int index) {
      StringBuilder stringBuilder = new StringBuilder();

      for (int index2 = index; index2 < textArray.length; index2++) {
         if (index2 > index) {
            stringBuilder.append(' ');
         }

         stringBuilder.append(textArray[index2]);
      }

      return stringBuilder.toString();
   }
}
