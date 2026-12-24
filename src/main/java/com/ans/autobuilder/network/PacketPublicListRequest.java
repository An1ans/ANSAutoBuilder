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

   public PacketPublicListRequest(int action, String id, int visibility, String text) {
      this.action = action;
      this.id = id;
      this.visibility = visibility;
      this.text = text;
   }

   public void fromBytes(ByteBuf buf) {
      if (buf.isReadable()) {
         this.action = buf.readInt();
         this.visibility = buf.readInt();
         this.id = ByteBufUtils.readUTF8String(buf);
         this.text = ByteBufUtils.readUTF8String(buf);
         if (action < 1 || action > 4 || id.length() > 128 || text.length() > 2048 || buf.isReadable()
             || (action == 2 && (visibility < 0 || visibility > 2)) || (action != 4 && id.trim().isEmpty()))
            throw new IllegalArgumentException("Invalid library request");
      }
   }

   public void toBytes(ByteBuf buf) {
      if (this.action != 0) {
         buf.writeInt(this.action);
         buf.writeInt(this.visibility);
         ByteBufUtils.writeUTF8String(buf, this.id);
         ByteBufUtils.writeUTF8String(buf, this.text);
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicListRequest, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_ACTION_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicListRequest packetPublicListRequest, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         ServerAutoBuilder.submit(player, () -> this.process(packetPublicListRequest, messageContext));
         return null;
      }

      private IMessage process(PacketPublicListRequest packetPublicListRequest, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player != null && packetPublicListRequest != null) {
            if (packetPublicListRequest.action != 0) {
               long now = System.currentTimeMillis();
               if (LAST_ACTION_MS.size() > 512) {
                  LAST_ACTION_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
               }
               Long prev = LAST_ACTION_MS.put(player.getUniqueID(), now);
               if (prev != null && now - prev < 300L) {
                  return null;
               }
            }
            String text = null;
            if (packetPublicListRequest.action == 0) {
               if (!PublicSchematicManager.allowList(player)) {
                  return null;
               }
            } else if (packetPublicListRequest.action == 1) {
               text = PublicSchematicManager.comment(player, packetPublicListRequest.id, packetPublicListRequest.text);
            } else if (packetPublicListRequest.action == 2) {
               text = PublicSchematicManager.setAccess(player, packetPublicListRequest.id, packetPublicListRequest.visibility, packetPublicListRequest.text);
            } else {
               if (packetPublicListRequest.action != 3) {
                  if (packetPublicListRequest.action == 4) {
                     player.addChatMessage(new ChatComponentText("§d[ANS] " + PublicSchematicManager.diagnostics(player)));
                     return null;
                  }

                  return null;
               }

               text = PublicSchematicManager.setEditors(player, packetPublicListRequest.id, packetPublicListRequest.text);
            }

            if (packetPublicListRequest.action != 0) {
               player.addChatMessage(new ChatComponentText(text == null ? "§a[ANS] Зміни збережено." : "§c[ANS] " + text));
            }

            PacketHandler.INSTANCE.sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(player), PublicSchematicManager.listEntries(player)), player);
         }

         return null;
      }
   }
}

