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

   public PacketHighlightBlock(int x, int y, int z, int dim) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.dim = dim;
   }

   public void fromBytes(ByteBuf buf) {
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.dim = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.dim);
   }

   public static class Handler implements IMessageHandler<PacketHighlightBlock, IMessage> {
      public IMessage onMessage(PacketHighlightBlock packetHighlightBlock, MessageContext messageContext) {
         ClientStatusCache.setHighlight(packetHighlightBlock.x, packetHighlightBlock.y, packetHighlightBlock.z, packetHighlightBlock.dim);
         return null;
      }
   }
}
