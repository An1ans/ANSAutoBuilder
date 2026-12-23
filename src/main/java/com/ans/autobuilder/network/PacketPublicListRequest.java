package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class PacketPublicListRequest implements IMessage {
   public int action = 0;
   public int visibility = 0;
   public String id = "";
   public String text = "";

   public PacketPublicListRequest() {
   }

   public PacketPublicListRequest(int var1, String var2, int var3, String var4) {
      this.action = var1;
      this.id = var2;
      this.visibility = var3;
      this.text = var4;
   }

   public void fromBytes(ByteBuf var1) {
      if (var1.isReadable()) {
         this.action = var1.readInt();
         this.visibility = var1.readInt();
         this.id = ByteBufUtils.readUTF8String(var1);
         this.text = ByteBufUtils.readUTF8String(var1);
         if (action < 1 || action > 4 || id.length() > 128 || text.length() > 2048 || var1.isReadable()
             || (action == 2 && (visibility < 0 || visibility > 2)) || (action != 4 && id.trim().isEmpty()))
            throw new IllegalArgumentException("Invalid library request");
      }
   }

   public void toBytes(ByteBuf var1) {
      if (this.action != 0) {
         var1.writeInt(this.action);
         var1.writeInt(this.visibility);
         ByteBufUtils.writeUTF8String(var1, this.id);
         ByteBufUtils.writeUTF8String(var1, this.text);
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicListRequest, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_ACTION_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicListRequest var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         EntityPlayerMP player = var2.getServerHandler().field_147369_b;
         ServerAutoBuilder.submit(player, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketPublicListRequest var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 != null && var1 != null) {
            if (var1.action != 0) {
               long now = System.currentTimeMillis();
               if (LAST_ACTION_MS.size() > 512) {
                  LAST_ACTION_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
               }
               Long prev = LAST_ACTION_MS.put(var3.func_110124_au(), now);
               if (prev != null && now - prev < 300L) {
                  return null;
               }
            }
            String var4 = null;
            if (var1.action == 0) {
               if (!PublicSchematicManager.allowList(var3)) {
                  return null;
               }
            } else if (var1.action == 1) {
               var4 = PublicSchematicManager.comment(var3, var1.id, var1.text);
            } else if (var1.action == 2) {
               var4 = PublicSchematicManager.setAccess(var3, var1.id, var1.visibility, var1.text);
            } else {
               if (var1.action != 3) {
                  if (var1.action == 4) {
                     var3.func_145747_a(new ChatComponentText("§d[ANS] " + PublicSchematicManager.diagnostics(var3)));
                     return null;
                  }

                  return null;
               }

               var4 = PublicSchematicManager.setEditors(var3, var1.id, var1.text);
            }

            if (var1.action != 0) {
               var3.func_145747_a(new ChatComponentText(var4 == null ? "§a[ANS] Зміни збережено." : "§c[ANS] " + var4));
            }

            PacketHandler.INSTANCE.sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(var3), PublicSchematicManager.listEntries(var3)), var3);
         }

         return null;
      }
   }
}

