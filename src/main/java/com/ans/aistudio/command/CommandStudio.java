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
   public int compareTo(Object var1) {
      return super.compareTo((ICommand)var1);
   }

   public String func_71517_b() {
      return "ansstudio";
   }

   public List<String> func_71514_a() {
      return Arrays.asList("studio", "aistudio");
   }

   public String func_71518_a(ICommandSender var1) {
      return "/ansstudio [builder | gen <prompt> | push | clear | import | save <name>]";
   }

   public int func_82362_a() {
      return 0;
   }

   public void func_71515_b(final ICommandSender var1, String[] var2) {
      final Minecraft var3 = Minecraft.func_71410_x();
      if (var2.length == 0) {
         var3.func_152344_a(new Runnable() {
            @Override
            public void run() {
               var3.func_147108_a(new GuiAnsStudio(ClientProxy.getActiveDocument()));
            }
         });
      } else {
         String var4 = var2[0].toLowerCase();
         if ("builder".equals(var4)) {
            var3.func_152344_a(new Runnable() {
               @Override
               public void run() {
                  if (var3.field_71439_g != null) {
                     PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
                     var3.func_147108_a(BuilderHub.open());
                  }
               }
            });
         } else {
            if ("push".equals(var4)) {
               ClientProxy.getActiveDocument().pushToSchematica(var3.field_71439_g);
               var1.func_145747_a(new ChatComponentText(EnumChatFormatting.GREEN + "[ANS AI Studio] Схему відправлено у Schematica."));
            } else if ("import".equals(var4)) {
               boolean var5 = ClientProxy.getActiveDocument().loadFromSchematica();
               var1.func_145747_a(
                  new ChatComponentText(
                     var5
                        ? EnumChatFormatting.GREEN + "[ANS AI Studio] Імпортовано активну схему з Schematica."
                        : EnumChatFormatting.RED + "[ANS AI Studio] У Schematica немає активної схеми."
                  )
               );
            } else if ("clear".equals(var4)) {
               ClientProxy.getActiveDocument().clearAll();
               var1.func_145747_a(new ChatComponentText(EnumChatFormatting.YELLOW + "[ANS AI Studio] Полотно очищено."));
            } else if ("save".equals(var4) && var2.length >= 2) {
               String var10 = var2[1];
               boolean var11 = ClientProxy.getActiveDocument().saveToSchematicFile(var10);
               var1.func_145747_a(
                  new ChatComponentText(
                     var11
                        ? EnumChatFormatting.GREEN + "[ANS AI Studio] Збережено: " + var10 + ".schematic"
                        : EnumChatFormatting.RED + "[ANS AI Studio] Помилка збереження."
                  )
               );
            } else if ("gen".equals(var4) && var2.length >= 2) {
               final StudioDocument var9 = ClientProxy.getActiveDocument();
               final long var6 = var9.revision();
               String var8 = this.joinArgs(var2, 1);
               var1.func_145747_a(new ChatComponentText(EnumChatFormatting.AQUA + "[ANS AI Studio] Генерація: " + var8 + "..."));
               AiService.generateAsync(
                  var8,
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
                                       || var3.field_71439_g != var1
                                       || var3.field_71462_r != null) {
                                       var1.func_145747_a(new ChatComponentText("ANS · Документ чи екран змінився. Повтори запит у вкладці AI."));
                                       return;
                                    }

                                    GuiAnsStudio var1xx = new GuiAnsStudio(var9, 1);
                                    var1xx.previewResult(var1x);
                                    var3.func_147108_a(var1xx);
                                    var1.func_145747_a(
                                       new ChatComponentText(EnumChatFormatting.GREEN + "[ANS AI Studio] Готово (" + var1x.source + "): " + var1x.message)
                                    );
                                 } else {
                                    var1.func_145747_a(new ChatComponentText(EnumChatFormatting.RED + "[ANS AI Studio] Помилка генерації: " + var1x.message));
                                 }
                              }
                           }
                        );
                     }
                  }
               );
            } else {
               var1.func_145747_a(new ChatComponentText(EnumChatFormatting.GRAY + this.func_71518_a(var1)));
            }
         }
      }
   }

   private String joinArgs(String[] var1, int var2) {
      StringBuilder var3 = new StringBuilder();

      for (int var4 = var2; var4 < var1.length; var4++) {
         if (var4 > var2) {
            var3.append(' ');
         }

         var3.append(var1[var4]);
      }

      return var3.toString();
   }
}
