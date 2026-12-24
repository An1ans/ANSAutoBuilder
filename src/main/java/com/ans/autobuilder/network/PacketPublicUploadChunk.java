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

public class PacketPublicUploadChunk implements IMessage {
   public String fileName;
   public String category;
   public boolean isFirst;
   public boolean isLast;
   public byte[] data;
   public int visibility;
   public String members = "";
   public String baseId = "";

   public PacketPublicUploadChunk() {
   }

   public PacketPublicUploadChunk(String text, String text2, boolean flag, boolean flag2, byte[] bytes) {
      this(text, text2, flag, flag2, bytes, 0, "");
   }

   public PacketPublicUploadChunk(String text, String text2, boolean flag, boolean flag2, byte[] bytes, int value, String text3) {
      this(text, text2, flag, flag2, bytes, value, text3, "");
   }

   public PacketPublicUploadChunk(String fileName, String category, boolean isFirst, boolean isLast, byte[] data, int visibility, String members, String baseId) {
      this.baseId = baseId;
      this.visibility = visibility;
      this.members = members;
      this.fileName = fileName;
      this.category = category;
      this.isFirst = isFirst;
      this.isLast = isLast;
      this.data = data;
   }

   public void fromBytes(ByteBuf buf) {
      this.fileName = ByteBufUtils.readUTF8String(buf);
      this.category = ByteBufUtils.readUTF8String(buf);
      this.isFirst = buf.readBoolean();
      this.isLast = buf.readBoolean();
      int value = buf.readInt();
      if (value >= 0 && value <= buf.readableBytes() && value <= 16384) {
         this.data = new byte[value];
         if (value > 0) {
            buf.readBytes(this.data);
         }

         if (buf.isReadable()) {
            this.visibility = buf.readInt();
            this.members = ByteBufUtils.readUTF8String(buf);
         }

         if (buf.isReadable()) {
            this.baseId = ByteBufUtils.readUTF8String(buf);
         }

         if (this.fileName.length() > 100 || this.category.length() > 64 || this.members.length() > 700 || this.baseId.length() > 32) {
            throw new IllegalArgumentException("Invalid upload metadata");
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk length");
      }
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.fileName != null ? this.fileName : "");
      ByteBufUtils.writeUTF8String(buf, this.category != null ? this.category : "Інші");
      buf.writeBoolean(this.isFirst);
      buf.writeBoolean(this.isLast);
      buf.writeInt(this.data != null ? this.data.length : 0);
      if (this.data != null && this.data.length > 0) {
         buf.writeBytes(this.data);
      }

      buf.writeInt(this.visibility);
      ByteBufUtils.writeUTF8String(buf, this.members == null ? "" : this.members);
      ByteBufUtils.writeUTF8String(buf, this.baseId == null ? "" : this.baseId);
   }

   public static class Handler implements IMessageHandler<PacketPublicUploadChunk, IMessage> {
      public IMessage onMessage(PacketPublicUploadChunk packetPublicUploadChunk, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null || packetPublicUploadChunk == null) {
            return null;
         }
         ServerAutoBuilder.submit(messageContext.getServerHandler().playerEntity, () -> this.process(packetPublicUploadChunk, messageContext));
         return null;
      }

      private IMessage process(PacketPublicUploadChunk packetPublicUploadChunk, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || packetPublicUploadChunk == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         } else {
            String text = PublicSchematicManager.receiveUploadChunk(
               player, packetPublicUploadChunk.fileName, packetPublicUploadChunk.category, packetPublicUploadChunk.isFirst, packetPublicUploadChunk.isLast, packetPublicUploadChunk.data, packetPublicUploadChunk.visibility, packetPublicUploadChunk.members, packetPublicUploadChunk.baseId
            );
            if (text != null) {
               if (packetPublicUploadChunk.isFirst || packetPublicUploadChunk.isLast) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f " + text));
               }
            } else if (packetPublicUploadChunk.isLast) {
               player.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Версію збережено у спільній бібліотеці."));
               PacketHandler.INSTANCE
                  .sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(player), PublicSchematicManager.listEntries(player)), player);
            }

            return null;
         }
      }
   }
}
