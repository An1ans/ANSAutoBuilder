package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

public class PacketHubState implements IMessage {
   /** Last state the server sent; read by the client screens. */
   public static volatile PacketHubState last = new PacketHubState();
   public boolean admin;
   public float mspt, modMs;
   public List<HubRow> rows = new ArrayList<HubRow>();

   public PacketHubState() {
   }

   public PacketHubState(boolean admin, float mspt, float modMs, List<HubRow> rows) {
      this.admin = admin;
      this.mspt = mspt;
      this.modMs = modMs;
      this.rows = rows;
   }

   private static void write(ByteBuf buf, String s) {
      // Keeps a 100-row answer well under the 1.7.10 packet limit.
      ByteBufUtils.writeUTF8String(buf, s == null ? "" : s.length() > 500 ? s.substring(0, 500) : s);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(admin);
      buf.writeFloat(mspt);
      buf.writeFloat(modMs);
      buf.writeByte(rows.size());
      for (HubRow r : rows) {
         write(buf, r.taskId);
         write(buf, r.owner);
         write(buf, r.project);
         write(buf, r.note);
         write(buf, r.need);
         write(buf, r.donors);
         buf.writeByte(r.status);
         buf.writeInt(r.placed);
         buf.writeInt(r.total);
         buf.writeFloat(r.ms);
         buf.writeBoolean(r.shared);
         buf.writeBoolean(r.mine);
      }
   }

   public void fromBytes(ByteBuf buf) {
      admin = buf.readBoolean();
      mspt = buf.readFloat();
      modMs = buf.readFloat();
      int n = buf.readUnsignedByte();
      rows = new ArrayList<HubRow>(n);
      for (int i = 0; i < n; i++) {
         HubRow r = new HubRow();
         r.taskId = ByteBufUtils.readUTF8String(buf);
         r.owner = ByteBufUtils.readUTF8String(buf);
         r.project = ByteBufUtils.readUTF8String(buf);
         r.note = ByteBufUtils.readUTF8String(buf);
         r.need = ByteBufUtils.readUTF8String(buf);
         r.donors = ByteBufUtils.readUTF8String(buf);
         r.status = buf.readByte();
         r.placed = buf.readInt();
         r.total = buf.readInt();
         r.ms = buf.readFloat();
         r.shared = buf.readBoolean();
         r.mine = buf.readBoolean();
         rows.add(r);
      }
   }

   public static class Handler implements IMessageHandler<PacketHubState, IMessage> {
      public IMessage onMessage(PacketHubState packet, MessageContext context) {
         last = packet;
         return null;
      }
   }
}
