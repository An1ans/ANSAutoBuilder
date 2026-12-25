package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class PacketPublicListRequest implements IMessage {
   /** Asks for the player's library quota in chat instead of the list. */
   public boolean quota;

   public PacketPublicListRequest() {
   }

   public PacketPublicListRequest(boolean quota) {
      this.quota = quota;
   }

   public void fromBytes(ByteBuf buf) {
      this.quota = buf.readBoolean();
      if (buf.isReadable()) {
         throw new IllegalArgumentException("Invalid library request");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.quota);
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
            if (packetPublicListRequest.quota) {
               long now = System.currentTimeMillis();
               if (LAST_ACTION_MS.size() > 512) {
                  LAST_ACTION_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
               }
               Long prev = LAST_ACTION_MS.put(player.getUniqueID(), now);
               if (prev != null && now - prev < 300L) {
                  return null;
               }
               player.addChatMessage(new ChatComponentText("§d[ANS] " + PublicSchematicManager.diagnostics(player)));
               return null;
            }
            if (!PublicSchematicManager.allowList(player)) {
               return null;
            }

            PacketHandler.INSTANCE.sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(player), PublicSchematicManager.listEntries(player)), player);
         }

         return null;
      }
   }
}

