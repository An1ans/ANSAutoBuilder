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

public class PacketPublicDelete implements IMessage {
   public String id;

   public PacketPublicDelete() {
   }

   public PacketPublicDelete(String id) {
      this.id = id;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = ByteBufUtils.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.id != null ? this.id : "");
   }

   public static class Handler implements IMessageHandler<PacketPublicDelete, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_DELETE_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicDelete packetPublicDelete, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         ServerAutoBuilder.submit(player, () -> this.process(packetPublicDelete, messageContext));
         return null;
      }

      private IMessage process(PacketPublicDelete packetPublicDelete, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null || packetPublicDelete == null || packetPublicDelete.id == null || packetPublicDelete.id.trim().isEmpty() || packetPublicDelete.id.length() > 128) {
            return null;
         }
         long now = System.currentTimeMillis();
         if (LAST_DELETE_MS.size() > 512) {
            LAST_DELETE_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
         }
         Long prev = LAST_DELETE_MS.put(player.getUniqueID(), now);
         if (prev != null && now - prev < 500L) {
            return null;
         } else {
            boolean flag = PublicSchematicManager.deleteEntry(player, packetPublicDelete.id);
            if (flag) {
               player.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Схему видалено з публічного списку."));
            } else {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає прав або це остання версія з історією (спочатку видаліть старі)."));
            }

            PacketHandler.INSTANCE.sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(player), PublicSchematicManager.listEntries(player)), player);
            return null;
         }
      }
   }
}
