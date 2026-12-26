package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.CraftOrder;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.EntityPlayerMP;

/** Asks the server to autocraft what a schematic still needs. The server itself subtracts what is in stock. */
public class PacketOrderMaterials implements IMessage {
   public static final int MAX_KINDS = 512, MAX_COUNT = 10000000;
   public boolean hasMeKey;
   public long meSecurityKey;
   /** Item key to the amount the whole schematic needs. */
   public Map<String, Integer> needed = new LinkedHashMap<String, Integer>();

   public PacketOrderMaterials() {
   }

   public PacketOrderMaterials(boolean hasMeKey, long meSecurityKey, Map<String, Integer> needed) {
      this.hasMeKey = hasMeKey;
      this.meSecurityKey = meSecurityKey;
      this.needed = needed;
   }

   public void fromBytes(ByteBuf buf) {
      hasMeKey = buf.readBoolean();
      meSecurityKey = buf.readLong();
      int n = buf.readUnsignedShort();
      if (n > MAX_KINDS) {
         throw new IllegalArgumentException("Invalid material order");
      }
      for (int i = 0; i < n; i++) {
         String key = ByteBufUtils.readUTF8String(buf);
         int count = buf.readInt();
         if (key.length() > 256 || count <= 0 || count > MAX_COUNT) {
            throw new IllegalArgumentException("Invalid material order");
         }
         needed.put(key, count);
      }
      if (buf.isReadable()) {
         throw new IllegalArgumentException("Invalid material order");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(hasMeKey);
      buf.writeLong(meSecurityKey);
      buf.writeShort(needed.size());
      for (Map.Entry<String, Integer> e : needed.entrySet()) {
         ByteBufUtils.writeUTF8String(buf, e.getKey());
         buf.writeInt(e.getValue());
      }
   }

   public static class Handler implements IMessageHandler<PacketOrderMaterials, IMessage> {
      private static final Map<UUID, Long> LAST = new ConcurrentHashMap<UUID, Long>();

      public IMessage onMessage(PacketOrderMaterials packet, MessageContext context) {
         EntityPlayerMP player = context.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         }
         long now = System.currentTimeMillis();
         Long last = LAST.put(player.getUniqueID(), now);
         if (last == null || now - last >= 1000L) {
            ServerAutoBuilder.submit(player, () -> CraftOrder.start(player, packet.hasMeKey, packet.meSecurityKey, packet.needed));
         }
         return null;
      }
   }
}
