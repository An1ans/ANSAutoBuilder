package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.BuildHub;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketHubAction implements IMessage {
   public int action;
   public String taskId = "";

   public PacketHubAction() {
   }

   public PacketHubAction(int action, String taskId) {
      this.action = action;
      this.taskId = taskId == null ? "" : taskId;
   }

   public void fromBytes(ByteBuf buf) {
      action = buf.readByte();
      taskId = ByteBufUtils.readUTF8String(buf);
      if (action < 0 || action > BuildHub.WITHDRAW || taskId.length() > 128 || buf.isReadable()) {
         throw new IllegalArgumentException("Invalid hub request");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(action);
      ByteBufUtils.writeUTF8String(buf, taskId);
   }

   public static class Handler implements IMessageHandler<PacketHubAction, IMessage> {
      private static final Map<UUID, Long> LAST = new ConcurrentHashMap<UUID, Long>();
      private static final Map<UUID, Long> LAST_REFRESH = new ConcurrentHashMap<UUID, Long>();

      public IMessage onMessage(final PacketHubAction packet, MessageContext context) {
         final EntityPlayerMP player = context.getServerHandler().playerEntity;
         // One hub request per player per 200 ms: each answer prices whole projects.
         long now = System.currentTimeMillis();
         // The screen refreshes itself once a second; that must not swallow a button press.
         Map<UUID, Long> limit = packet.action == BuildHub.REFRESH ? LAST_REFRESH : LAST;
         Long last = player == null ? null : limit.put(player.getUniqueID(), now);
         if (player != null && (last == null || now - last >= 200L)) {
            ServerAutoBuilder.submit(player, new Runnable() {
               public void run() {
                  BuildHub.handle(player, packet.action, packet.taskId);
               }
            });
         }
         return null;
      }
   }
}
