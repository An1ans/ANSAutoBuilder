package com.ans.autobuilder.network;

import com.ans.autobuilder.ANSAutoBuilderMod;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class PacketPublicDownloadChunk implements IMessage {
   public String fileName;
   public String authorName;
   public String previewId;
   public boolean isFirst;
   public boolean isLast;
   public byte[] data;

   public PacketPublicDownloadChunk() {
   }

   public PacketPublicDownloadChunk(String fileName, String authorName, String previewId, boolean isFirst, boolean isLast, byte[] data) {
      this.fileName = fileName;
      this.authorName = authorName;
      this.previewId = previewId;
      this.isFirst = isFirst;
      this.isLast = isLast;
      this.data = data;
   }

   public void fromBytes(ByteBuf buf) {
      this.fileName = ByteBufUtils.readUTF8String(buf);
      this.authorName = ByteBufUtils.readUTF8String(buf);
      this.previewId = ByteBufUtils.readUTF8String(buf);
      this.isFirst = buf.readBoolean();
      this.isLast = buf.readBoolean();
      int value = buf.readInt();
      if (value >= 0 && value <= buf.readableBytes() && value <= 1048576) {
         this.data = new byte[value];
         if (value > 0) {
            buf.readBytes(this.data);
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk length");
      }
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.fileName != null ? this.fileName : "");
      ByteBufUtils.writeUTF8String(buf, this.authorName != null ? this.authorName : "");
      ByteBufUtils.writeUTF8String(buf, this.previewId != null ? this.previewId : "");
      buf.writeBoolean(this.isFirst);
      buf.writeBoolean(this.isLast);
      buf.writeInt(this.data != null ? this.data.length : 0);
      if (this.data != null && this.data.length > 0) {
         buf.writeBytes(this.data);
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicDownloadChunk, IMessage> {
      public IMessage onMessage(PacketPublicDownloadChunk packetPublicDownloadChunk, MessageContext messageContext) {
         ANSAutoBuilderMod.hooks.onDownloadChunk(packetPublicDownloadChunk);
         return null;
      }
   }
}
