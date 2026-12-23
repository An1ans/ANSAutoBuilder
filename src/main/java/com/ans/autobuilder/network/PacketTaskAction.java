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

   public static boolean targetPaused(int var0, boolean var1) {
      if (var0 == 4) {
         return true;
      } else if (var0 == 5) {
         return false;
      } else {
         return var0 == 0 ? !var1 : var1;
      }
   }

   public PacketTaskAction() {
      this.taskId = "";
   }

   public PacketTaskAction(int var1, String var2) {
      this.action = var1;
      this.taskId = var2 != null ? var2 : "";
   }

   public void fromBytes(ByteBuf var1) {
      this.action = var1.readInt();
      this.taskId = ByteBufUtils.readUTF8String(var1);
      if (action < 0 || action > 5 || taskId.length() > 128 || var1.isReadable()) throw new IllegalArgumentException("Invalid task request");
   }

   public void toBytes(ByteBuf var1) {
      var1.writeInt(this.action);
      ByteBufUtils.writeUTF8String(var1, this.taskId != null ? this.taskId : "");
   }

   public static class Handler implements IMessageHandler<PacketTaskAction, IMessage> {
      public IMessage onMessage(PacketTaskAction var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null || var1 == null) {
            return null;
         }
         ServerAutoBuilder.submit(var2.getServerHandler().field_147369_b, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketTaskAction var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var1 == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null) {
            return null;
         }
         ServerAutoBuilder.handleTaskAction(var3, var1.action, var1.taskId);
         return null;
      }
   }
}


