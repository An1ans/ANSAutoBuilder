package com.ans.autobuilder.network;

import com.ans.autobuilder.client.LiveClientState;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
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

   public void fromBytes(ByteBuf var1) {
      this.kind = var1.readUnsignedByte();
      this.id = ByteBufUtils.readUTF8String(var1);
      this.message = ByteBufUtils.readUTF8String(var1);
      this.version = var1.readLong();
      this.canEdit = var1.readBoolean();
      this.width = var1.readInt();
      this.height = var1.readInt();
      this.length = var1.readInt();
      this.offset = var1.readInt();
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
      this.blockId = var1.readInt();
      this.meta = var1.readUnsignedByte();
      this.viewers = var1.readUnsignedByte();
      int var2 = var1.readUnsignedShort();
      if (this.kind <= 6
         && this.id.length() <= 32
         && this.message.length() <= 240
         && this.version >= 0L
         && var2 <= 2048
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
         && var2 * 4 <= var1.readableBytes()) {
         this.cells = new int[var2];

         for (int var3 = 0; var3 < var2; var3++) {
            this.cells[var3] = var1.readInt();
            if (this.cells[var3] < 0 || this.cells[var3] > 1048575) {
               throw new IllegalArgumentException("Invalid live cell");
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid live state");
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeByte(this.kind);
      ByteBufUtils.writeUTF8String(var1, this.id);
      ByteBufUtils.writeUTF8String(var1, this.message);
      var1.writeLong(this.version);
      var1.writeBoolean(this.canEdit);
      var1.writeInt(this.width);
      var1.writeInt(this.height);
      var1.writeInt(this.length);
      var1.writeInt(this.offset);
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
      var1.writeInt(this.blockId);
      var1.writeByte(this.meta);
      var1.writeByte(this.viewers);
      var1.writeShort(this.cells.length);

      for (int var5 : this.cells) {
         var1.writeInt(var5);
      }
   }

   public static class Handler implements IMessageHandler<PacketLiveState, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketLiveState var1, MessageContext var2) {
         LiveClientState.receive(var1);
         return null;
      }
   }
}
