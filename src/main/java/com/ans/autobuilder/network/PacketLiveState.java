package com.ans.autobuilder.network;

import com.ans.autobuilder.ANSAutoBuilderMod;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class PacketLiveState implements IMessage {
   public static final int START = 0;
   public static final int CHUNK = 1;
   public static final int END = 2;
   public static final int DELTA = 3;
   public static final int NOTICE = 4;
   public static final int CLOSED = 5;
   public static final int PRESENCE = 6;
   public int kind;
   public int width;
   public int height;
   public int length;
   public int offset;
   public int x;
   public int y;
   public int z;
   public int blockId;
   public int meta;
   public int viewers;
   public String id = "";
   public String message = "";
   public long version;
   public boolean canEdit;
   public int[] cells = new int[0];

   public void fromBytes(ByteBuf buf) {
      this.kind = buf.readUnsignedByte();
      this.id = ByteBufUtils.readUTF8String(buf);
      this.message = ByteBufUtils.readUTF8String(buf);
      this.version = buf.readLong();
      this.canEdit = buf.readBoolean();
      this.width = buf.readInt();
      this.height = buf.readInt();
      this.length = buf.readInt();
      this.offset = buf.readInt();
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.blockId = buf.readInt();
      this.meta = buf.readUnsignedByte();
      this.viewers = buf.readUnsignedByte();
      int unsignedShort = buf.readUnsignedShort();
      if (this.kind <= 6
         && this.id.length() <= 32
         && this.message.length() <= 240
         && this.version >= 0L
         && unsignedShort <= 2048
         && this.offset >= 0
         && this.offset <= 250000
         && this.blockId >= 0
         && this.blockId <= 65535
         && this.meta <= 15
         && this.width >= 0
         && this.height >= 0
         && this.length >= 0
         && this.width <= 512
         && this.height <= 512
         && this.length <= 512
         && (long)this.width * this.height * this.length <= 250000L
         && unsignedShort * 4 <= buf.readableBytes()) {
         this.cells = new int[unsignedShort];

         for (int i = 0; i < unsignedShort; i++) {
            this.cells[i] = buf.readInt();
            if (this.cells[i] < 0 || this.cells[i] > 1048575) {
               throw new IllegalArgumentException("Invalid live cell");
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid live state");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.kind);
      ByteBufUtils.writeUTF8String(buf, this.id);
      ByteBufUtils.writeUTF8String(buf, this.message);
      buf.writeLong(this.version);
      buf.writeBoolean(this.canEdit);
      buf.writeInt(this.width);
      buf.writeInt(this.height);
      buf.writeInt(this.length);
      buf.writeInt(this.offset);
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.blockId);
      buf.writeByte(this.meta);
      buf.writeByte(this.viewers);
      buf.writeShort(this.cells.length);

      for (int i : this.cells) {
         buf.writeInt(i);
      }
   }

   public static class Handler implements IMessageHandler<PacketLiveState, IMessage> {
      public IMessage onMessage(PacketLiveState packetLiveState, MessageContext messageContext) {
         ANSAutoBuilderMod.hooks.onLiveState(packetLiveState);
         return null;
      }
   }
}
