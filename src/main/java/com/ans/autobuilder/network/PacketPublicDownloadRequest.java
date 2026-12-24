package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class PacketPublicDownloadRequest implements IMessage {
   public String id;
   public boolean previewOnly;

   public PacketPublicDownloadRequest() {
   }

   public PacketPublicDownloadRequest(String text) {
      this(text, false);
   }

   public PacketPublicDownloadRequest(String id, boolean previewOnly) {
      this.id = id;
      this.previewOnly = previewOnly;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = ByteBufUtils.readUTF8String(buf);
      this.previewOnly = buf.isReadable() && buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.id != null ? this.id : "");
      buf.writeBoolean(this.previewOnly);
   }

   public static class Handler implements IMessageHandler<PacketPublicDownloadRequest, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_DL_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicDownloadRequest packetPublicDownloadRequest, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         ServerAutoBuilder.submit(player, () -> this.process(packetPublicDownloadRequest, messageContext));
         return null;
      }

      private IMessage process(PacketPublicDownloadRequest packetPublicDownloadRequest, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null || packetPublicDownloadRequest == null || packetPublicDownloadRequest.id == null || packetPublicDownloadRequest.id.trim().isEmpty() || packetPublicDownloadRequest.id.length() > 128) {
            return null;
         }
         if (!packetPublicDownloadRequest.previewOnly) {
            long now = System.currentTimeMillis();
            if (LAST_DL_MS.size() > 512) {
               LAST_DL_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
            }
            Long prev = LAST_DL_MS.put(player.getUniqueID(), now);
            if (prev != null && now - prev < 500L) {
               return null;
            }
         }
         if (PublicSchematicManager.allowDownload(player, packetPublicDownloadRequest.previewOnly)) {
            PublicSchematicManager.PublicEntry publicEntry = PublicSchematicManager.findById(player, packetPublicDownloadRequest.id);
            if (publicEntry != null && !PublicSchematicManager.allowBytes(player.getUniqueID(), publicEntry.sizeBytes, System.currentTimeMillis())) {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Ліміт завантажень. Спробуйте за хвилину."));
               return null;
            }

            byte[] bytes = publicEntry != null ? PublicSchematicManager.readFileBytes(player, publicEntry.id) : null;
            if (publicEntry != null && bytes != null) {
               int value = 0;
               int value2 = bytes.length;
               if (value2 == 0) {
                  PacketHandler.INSTANCE
                     .sendTo(new PacketPublicDownloadChunk(publicEntry.name, publicEntry.authorName, packetPublicDownloadRequest.previewOnly ? publicEntry.id : "", true, true, new byte[0]), player);
                  return null;
               } else {
                  while (value < value2) {
                     int value3 = Math.min(value2, value + 16384);
                     byte[] bytes2 = Arrays.copyOfRange(bytes, value, value3);
                     boolean flag = value == 0;
                     boolean flag2 = value3 >= value2;
                     PacketHandler.INSTANCE
                        .sendTo(new PacketPublicDownloadChunk(publicEntry.name, publicEntry.authorName, packetPublicDownloadRequest.previewOnly ? publicEntry.id : "", flag, flag2, bytes2), player);
                     value = value3;
                  }

                  return null;
               }
            } else {
               if (!packetPublicDownloadRequest.previewOnly) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Схема недоступна або пошкоджена."));
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }
}
