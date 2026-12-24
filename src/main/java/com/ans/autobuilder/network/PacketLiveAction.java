package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.LiveCollaboration;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public final class PacketLiveAction implements IMessage {
   public static final int JOIN = 0;
   public static final int LEAVE = 1;
   public static final int RESYNC = 2;
   public static final int SET = 3;
   public static final int SAVE = 4;
   public int action;
   public int x;
   public int y;
   public int z;
   public int blockId;
   public int meta;
   public String id = "";
   public long version;

   public PacketLiveAction() {
   }

   public PacketLiveAction(int action, String id, long version, int x, int y, int z, int blockId, int meta) {
      this.action = action;
      this.id = id;
      this.version = version;
      this.x = x;
      this.y = y;
      this.z = z;
      this.blockId = blockId;
      this.meta = meta;
   }

   public void fromBytes(ByteBuf buf) {
      this.action = buf.readUnsignedByte();
      this.id = ByteBufUtils.readUTF8String(buf);
      this.version = buf.readLong();
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.blockId = buf.readInt();
      this.meta = buf.readUnsignedByte();
      if (buf.isReadable() || this.action > 4 || !PublicSchematicManager.validId(this.id) || this.version < 0L || this.blockId < 0 || this.blockId > 65535 || this.meta > 15) {
         throw new IllegalArgumentException("Invalid live action");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.action);
      ByteBufUtils.writeUTF8String(buf, this.id);
      buf.writeLong(this.version);
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.blockId);
      buf.writeByte(this.meta);
   }

   public static class Handler implements IMessageHandler<PacketLiveAction, IMessage> {
      public IMessage onMessage(PacketLiveAction packetLiveAction, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null || packetLiveAction == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (LiveCollaboration.admit(player, packetLiveAction.action)) {
            ServerAutoBuilder.submit(player, () -> LiveCollaboration.action(player, packetLiveAction));
         }

         return null;
      }
   }
}

