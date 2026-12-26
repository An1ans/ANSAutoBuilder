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

/** An admin asks for a page of the build journal, in the dimension the admin is in. */
public class PacketJournalRequest implements IMessage {
   public String name = "";
   public int x, z, page;
   /** Below 0: any place. */
   public int radius = -1;

   public PacketJournalRequest() {
   }

   public PacketJournalRequest(String name, int x, int z, int radius, int page) {
      this.name = name;
      this.x = x;
      this.z = z;
      this.radius = radius;
      this.page = page;
   }

   public void fromBytes(ByteBuf buf) {
      name = ByteBufUtils.readUTF8String(buf);
      x = buf.readInt();
      z = buf.readInt();
      radius = buf.readInt();
      page = buf.readInt();
      if (name.length() > 16 || radius > 30000000 || page < 0 || page > 100000 || buf.isReadable()) {
         throw new IllegalArgumentException("Invalid journal request");
      }
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, name);
      buf.writeInt(x);
      buf.writeInt(z);
      buf.writeInt(radius);
      buf.writeInt(page);
   }

   public static class Handler implements IMessageHandler<PacketJournalRequest, IMessage> {
      private static final Map<UUID, Long> LAST = new ConcurrentHashMap<UUID, Long>();

      public IMessage onMessage(PacketJournalRequest packet, MessageContext context) {
         EntityPlayerMP player = context.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         }
         long now = System.currentTimeMillis();
         Long last = LAST.put(player.getUniqueID(), now);
         if (last == null || now - last >= 100L) {
            ServerAutoBuilder.submit(player, () -> BuildHub.sendJournal(player, packet));
         }
         return null;
      }
   }
}
