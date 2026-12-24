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

   public PacketPublicDownloadChunk(String var1, String var2, String var3, boolean var4, boolean var5, byte[] var6) {
      this.fileName = var1;
      this.authorName = var2;
      this.previewId = var3;
      this.isFirst = var4;
      this.isLast = var5;
      this.data = var6;
   }

   public void fromBytes(ByteBuf var1) {
      this.fileName = ByteBufUtils.readUTF8String(var1);
      this.authorName = ByteBufUtils.readUTF8String(var1);
      this.previewId = ByteBufUtils.readUTF8String(var1);
      this.isFirst = var1.readBoolean();
      this.isLast = var1.readBoolean();
      int var2 = var1.readInt();
      if (var2 >= 0 && var2 <= var1.readableBytes() && var2 <= 1048576) {
         this.data = new byte[var2];
         if (var2 > 0) {
            var1.readBytes(this.data);
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk length");
      }
   }

   public void toBytes(ByteBuf var1) {
      ByteBufUtils.writeUTF8String(var1, this.fileName != null ? this.fileName : "");
      ByteBufUtils.writeUTF8String(var1, this.authorName != null ? this.authorName : "");
      ByteBufUtils.writeUTF8String(var1, this.previewId != null ? this.previewId : "");
      var1.writeBoolean(this.isFirst);
      var1.writeBoolean(this.isLast);
      var1.writeInt(this.data != null ? this.data.length : 0);
      if (this.data != null && this.data.length > 0) {
         var1.writeBytes(this.data);
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicDownloadChunk, IMessage> {
      public IMessage onMessage(PacketPublicDownloadChunk var1, MessageContext var2) {
         ANSAutoBuilderMod.hooks.onDownloadChunk(var1);
         return null;
      }
   }
}
