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

   public PacketSyncTasks(List<ClientStatusCache.TaskInfo> var1) {
      this.tasks = (List<ClientStatusCache.TaskInfo>)(var1 != null ? var1 : new ArrayList<>());
   }

   public void fromBytes(ByteBuf var1) {
      int var2 = Math.max(0, Math.min(var1.readInt(), 128));
      this.tasks = new ArrayList<>(var2);

      for (int var3 = 0; var3 < var2; var3++) {
         String var4 = ByteBufUtils.readUTF8String(var1);
         String var5 = ByteBufUtils.readUTF8String(var1);
         int var6 = var1.readInt();
         int var7 = var1.readInt();
         int var8 = var1.readInt();
         int var9 = var1.readInt();
         this.tasks.add(new ClientStatusCache.TaskInfo(var4, var5, var6, var7, var8, var9));
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeInt(this.tasks.size());

      for (int var2 = 0; var2 < this.tasks.size(); var2++) {
         ClientStatusCache.TaskInfo var3 = this.tasks.get(var2);
         ByteBufUtils.writeUTF8String(var1, var3.taskId != null ? var3.taskId : "");
         ByteBufUtils.writeUTF8String(var1, var3.projectName != null ? var3.projectName : "");
         var1.writeInt(var3.placed);
         var1.writeInt(var3.total);
         var1.writeInt(var3.status);
         var1.writeInt(var3.buildOrder);
      }
   }

   public static class Handler implements IMessageHandler<PacketSyncTasks, IMessage> {
      public IMessage onMessage(PacketSyncTasks var1, MessageContext var2) {
         ClientStatusCache.tasks = var1.tasks;
         return null;
      }
   }
}
