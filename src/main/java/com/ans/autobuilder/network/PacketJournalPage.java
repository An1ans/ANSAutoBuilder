package com.ans.autobuilder.network;

import com.ans.autobuilder.server.BuildJournal;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

public class PacketJournalPage implements IMessage {
   public static final int SIZE = 50;
   /** Last page the server sent; null until the first answer. */
   public static volatile PacketJournalPage last;
   public int page, found;
   public List<BuildJournal.Entry> rows = new ArrayList<BuildJournal.Entry>();

   public PacketJournalPage() {
   }

   public PacketJournalPage(int page, int found, List<BuildJournal.Entry> rows) {
      this.page = page;
      this.found = found;
      this.rows = rows;
   }

   private static String cut(String s) {
      return s.length() > 100 ? s.substring(0, 100) : s;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(page);
      buf.writeInt(found);
      buf.writeByte(rows.size());
      for (BuildJournal.Entry e : rows) {
         buf.writeLong(e.start);
         buf.writeLong(e.end);
         ByteBufUtils.writeUTF8String(buf, cut(e.player));
         ByteBufUtils.writeUTF8String(buf, cut(e.project));
         for (int v : new int[] {e.dim, e.x1, e.y1, e.z1, e.x2, e.y2, e.z2, e.placed, e.total, e.status}) {
            buf.writeInt(v);
         }
      }
   }

   public void fromBytes(ByteBuf buf) {
      page = buf.readInt();
      found = buf.readInt();
      int n = buf.readUnsignedByte();
      rows = new ArrayList<BuildJournal.Entry>(n);
      for (int i = 0; i < n; i++) {
         BuildJournal.Entry e = new BuildJournal.Entry();
         e.start = buf.readLong();
         e.end = buf.readLong();
         e.player = ByteBufUtils.readUTF8String(buf);
         e.project = ByteBufUtils.readUTF8String(buf);
         e.dim = buf.readInt();
         e.x1 = buf.readInt();
         e.y1 = buf.readInt();
         e.z1 = buf.readInt();
         e.x2 = buf.readInt();
         e.y2 = buf.readInt();
         e.z2 = buf.readInt();
         e.placed = buf.readInt();
         e.total = buf.readInt();
         e.status = buf.readInt();
         rows.add(e);
      }
   }

   public static class Handler implements IMessageHandler<PacketJournalPage, IMessage> {
      public IMessage onMessage(PacketJournalPage packet, MessageContext context) {
         last = packet;
         return null;
      }
   }
}
