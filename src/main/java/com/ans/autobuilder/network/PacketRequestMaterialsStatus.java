package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketRequestMaterialsStatus implements IMessage {
   public boolean hasMeKey;
   public long meSecurityKey;
   public List<String> keys;

   public PacketRequestMaterialsStatus() {
      this.keys = new ArrayList<>();
   }

   public PacketRequestMaterialsStatus(boolean hasMeKey, long meSecurityKey, List<String> list) {
      this.hasMeKey = hasMeKey;
      this.meSecurityKey = meSecurityKey;
      this.keys = (List<String>)(list != null ? list : new ArrayList<>());
   }

   public void fromBytes(ByteBuf buf) {
      this.hasMeKey = buf.readBoolean();
      this.meSecurityKey = buf.readLong();
      int value = Math.max(0, Math.min(buf.readInt(), 1024));
      this.keys = new ArrayList<>(value);

      for (int i = 0; i < value; i++) {
         String k = ByteBufUtils.readUTF8String(buf);
         if (k != null && k.length() <= 256) {
            this.keys.add(k);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.hasMeKey);
      buf.writeLong(this.meSecurityKey);
      int value = Math.min(this.keys.size(), 1024);
      buf.writeInt(value);

      for (int i = 0; i < value; i++) {
         ByteBufUtils.writeUTF8String(buf, this.keys.get(i));
      }
   }

   public static class Handler implements IMessageHandler<PacketRequestMaterialsStatus, IMessage> {
      public IMessage onMessage(PacketRequestMaterialsStatus packetRequestMaterialsStatus, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null || packetRequestMaterialsStatus == null) {
            return null;
         }
         ServerAutoBuilder.submit(messageContext.getServerHandler().playerEntity, () -> this.process(packetRequestMaterialsStatus, messageContext));
         return null;
      }

      private IMessage process(PacketRequestMaterialsStatus packetRequestMaterialsStatus, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || packetRequestMaterialsStatus == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         }
         ServerAutoBuilder.handleMaterialsStatusRequest(player, packetRequestMaterialsStatus.hasMeKey, packetRequestMaterialsStatus.meSecurityKey, packetRequestMaterialsStatus.keys);
         return null;
      }
   }
}
