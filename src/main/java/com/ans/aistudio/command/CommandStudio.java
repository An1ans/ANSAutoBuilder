package com.ans.aistudio.command;

import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiService;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.gui.GuiAnsStudio;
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
         String lowerCase = textArray[0].toLowerCase();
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
                        ? EnumChatFormatting.GREEN + "[ANS AI Studio] Збережено: " + text + ".schematic"
                        : EnumChatFormatting.RED + "[ANS AI Studio] Помилка збереження."
                  )
               );
            } else if ("gen".equals(lowerCase) && textArray.length >= 2) {
               final StudioDocument var9 = ClientProxy.getActiveDocument();
               final long var6 = var9.revision();
               String joinArgs2 = this.joinArgs(textArray, 1);
               var1.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + "[ANS AI Studio] Генерація: " + joinArgs2 + "..."));
               AiService.generateAsync(
                  joinArgs2,
                  new AiService.Callback() {
                     @Override
                     public void onComplete(final AiResult var1x) {
                        var3.func_152344_a(
                           new Runnable() {
                              @Override
                              public void run() {
                                 if (var1x.document != null) {
                                    if (var9 != ClientProxy.getActiveDocument()
                                       || var6 != var9.revision()
                                       || var3.thePlayer != var1
                                       || var3.currentScreen != null) {
                                       var1.addChatMessage(new ChatComponentText("ANS · Документ чи екран змінився. Повтори запит у вкладці AI."));
                                       return;
                                    }

                                    GuiAnsStudio guiAnsStudio = new GuiAnsStudio(var9, 1);
                                    guiAnsStudio.previewResult(var1x);
                                    var3.displayGuiScreen(guiAnsStudio);
                                    var1.addChatMessage(
                                       new ChatComponentText(EnumChatFormatting.GREEN + "[ANS AI Studio] Готово (" + var1x.source + "): " + var1x.message)
                                    );
                                 } else {
                                    var1.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "[ANS AI Studio] Помилка генерації: " + var1x.message));
                                 }
                              }
                           }
                        );
                     }
                  }
               );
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
