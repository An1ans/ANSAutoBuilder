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

   public PacketLiveAction(int var1, String var2, long var3, int var5, int var6, int var7, int var8, int var9) {
      this.action = var1;
      this.id = var2;
      this.version = var3;
      this.x = var5;
      this.y = var6;
      this.z = var7;
      this.blockId = var8;
      this.meta = var9;
   }

   public void fromBytes(ByteBuf var1) {
      this.action = var1.readUnsignedByte();
      this.id = ByteBufUtils.readUTF8String(var1);
      this.version = var1.readLong();
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
      this.blockId = var1.readInt();
      this.meta = var1.readUnsignedByte();
      if (var1.isReadable() || this.action > 4 || !PublicSchematicManager.validId(this.id) || this.version < 0L || this.blockId < 0 || this.blockId > 65535 || this.meta > 15) {
         throw new IllegalArgumentException("Invalid live action");
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeByte(this.action);
      ByteBufUtils.writeUTF8String(var1, this.id);
      var1.writeLong(this.version);
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
      var1.writeInt(this.blockId);
      var1.writeByte(this.meta);
   }

   public static class Handler implements IMessageHandler<PacketLiveAction, IMessage> {
      public IMessage onMessage(PacketLiveAction var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null || var1 == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (LiveCollaboration.admit(var3, var1.action)) {
            ServerAutoBuilder.submit(var3, () -> LiveCollaboration.action(var3, var1));
         }

         return null;
      }
   }
}

