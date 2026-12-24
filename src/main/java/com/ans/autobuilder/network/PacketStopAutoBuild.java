package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketStopAutoBuild implements IMessage {
   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   public static class Handler implements IMessageHandler<PacketStopAutoBuild, IMessage> {
      public IMessage onMessage(PacketStopAutoBuild packetStopAutoBuild, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         ServerAutoBuilder.submit(messageContext.getServerHandler().playerEntity, () -> this.process(packetStopAutoBuild, messageContext));
         return null;
      }

      private IMessage process(PacketStopAutoBuild packetStopAutoBuild, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         }
         ServerAutoBuilder.stopJob(player);
         return null;
      }
   }
}
