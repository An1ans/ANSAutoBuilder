package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketHighlightBlock implements IMessage {
   public int x;
   public int y;
   public int z;
   public int dim;

   public PacketHighlightBlock() {
   }

   public PacketHighlightBlock(int var1, int var2, int var3, int var4) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
      this.dim = var4;
   }

   public void fromBytes(ByteBuf var1) {
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
      this.dim = var1.readInt();
   }

   public void toBytes(ByteBuf var1) {
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
      var1.writeInt(this.dim);
   }

   public static class Handler implements IMessageHandler<PacketHighlightBlock, IMessage> {
      public IMessage onMessage(PacketHighlightBlock var1, MessageContext var2) {
         ClientStatusCache.setHighlight(var1.x, var1.y, var1.z, var1.dim);
         return null;
      }
   }
}
