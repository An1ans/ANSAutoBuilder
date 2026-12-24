package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

public class PacketSyncTasks implements IMessage {
   public List<ClientStatusCache.TaskInfo> tasks;

   public PacketSyncTasks() {
      this.tasks = new ArrayList<>();
   }

   public PacketSyncTasks(List<ClientStatusCache.TaskInfo> list) {
      this.tasks = (List<ClientStatusCache.TaskInfo>)(list != null ? list : new ArrayList<>());
   }

   public void fromBytes(ByteBuf buf) {
      int value = Math.max(0, Math.min(buf.readInt(), 128));
      this.tasks = new ArrayList<>(value);

      for (int i = 0; i < value; i++) {
         String uTF8String = ByteBufUtils.readUTF8String(buf);
         String text = ByteBufUtils.readUTF8String(buf);
         int value2 = buf.readInt();
         int value3 = buf.readInt();
         int value4 = buf.readInt();
         int value5 = buf.readInt();
         this.tasks.add(new ClientStatusCache.TaskInfo(uTF8String, text, value2, value3, value4, value5));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.tasks.size());

      for (int i = 0; i < this.tasks.size(); i++) {
         ClientStatusCache.TaskInfo taskInfo = this.tasks.get(i);
         ByteBufUtils.writeUTF8String(buf, taskInfo.taskId != null ? taskInfo.taskId : "");
         ByteBufUtils.writeUTF8String(buf, taskInfo.projectName != null ? taskInfo.projectName : "");
         buf.writeInt(taskInfo.placed);
         buf.writeInt(taskInfo.total);
         buf.writeInt(taskInfo.status);
         buf.writeInt(taskInfo.buildOrder);
      }
   }

   public static class Handler implements IMessageHandler<PacketSyncTasks, IMessage> {
      public IMessage onMessage(PacketSyncTasks packetSyncTasks, MessageContext messageContext) {
         ClientStatusCache.tasks = packetSyncTasks.tasks;
         return null;
      }
   }
}
