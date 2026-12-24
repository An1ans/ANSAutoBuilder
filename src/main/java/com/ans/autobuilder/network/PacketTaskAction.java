package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketTaskAction implements IMessage {
   public static final int ACTION_PAUSE_RESUME = 0;
   public static final int ACTION_CANCEL = 1;
   public static final int ACTION_MOVE_UP = 2;
   public static final int PAUSE = 4;
   public static final int RESUME = 5;
   public static final int ACTION_REQUEST_SYNC = 3;
   public int action;
   public String taskId;

   public static boolean targetPaused(int value, boolean flag) {
      if (value == 4) {
         return true;
      } else if (value == 5) {
         return false;
      } else {
         return value == 0 ? !flag : flag;
      }
   }

   public PacketTaskAction() {
      this.taskId = "";
   }

   public PacketTaskAction(int action, String text) {
      this.action = action;
      this.taskId = text != null ? text : "";
   }

   public void fromBytes(ByteBuf buf) {
      this.action = buf.readInt();
      this.taskId = ByteBufUtils.readUTF8String(buf);
      if (action < 0 || action > 5 || taskId.length() > 128 || buf.isReadable()) throw new IllegalArgumentException("Invalid task request");
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.action);
      ByteBufUtils.writeUTF8String(buf, this.taskId != null ? this.taskId : "");
   }

   public static class Handler implements IMessageHandler<PacketTaskAction, IMessage> {
      public IMessage onMessage(PacketTaskAction packetTaskAction, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null || packetTaskAction == null) {
            return null;
         }
         ServerAutoBuilder.submit(messageContext.getServerHandler().playerEntity, () -> this.process(packetTaskAction, messageContext));
         return null;
      }

      private IMessage process(PacketTaskAction packetTaskAction, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || packetTaskAction == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         }
         ServerAutoBuilder.handleTaskAction(player, packetTaskAction.action, packetTaskAction.taskId);
         return null;
      }
   }
}


