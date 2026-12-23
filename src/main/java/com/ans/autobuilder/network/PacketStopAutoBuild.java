package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketStopAutoBuild implements IMessage {
   public void fromBytes(ByteBuf var1) {
   }

   public void toBytes(ByteBuf var1) {
   }

   public static class Handler implements IMessageHandler<PacketStopAutoBuild, IMessage> {
      public IMessage onMessage(PacketStopAutoBuild var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         ServerAutoBuilder.submit(var2.getServerHandler().field_147369_b, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketStopAutoBuild var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null) {
            return null;
         }
         ServerAutoBuilder.stopJob(var3);
         return null;
      }
   }
}
