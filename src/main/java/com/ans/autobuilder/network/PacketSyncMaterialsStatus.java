package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

public class PacketSyncMaterialsStatus implements IMessage {
   public List<String> keys;
   public long[] inME;
   public boolean[] craftable;

   public PacketSyncMaterialsStatus() {
      this.keys = new ArrayList<>();
      this.inME = new long[0];
      this.craftable = new boolean[0];
   }

   public PacketSyncMaterialsStatus(List<String> keys, long[] inME, boolean[] craftable) {
      this.keys = keys;
      this.inME = inME;
      this.craftable = craftable;
   }

   public void fromBytes(ByteBuf buf) {
      int value = Math.max(0, Math.min(buf.readInt(), 1024));
      this.keys = new ArrayList<>(value);
      this.inME = new long[value];
      this.craftable = new boolean[value];

      for (int i = 0; i < value; i++) {
         this.keys.add(ByteBufUtils.readUTF8String(buf));
         this.inME[i] = buf.readLong();
         this.craftable[i] = buf.readBoolean();
      }
   }

   public void toBytes(ByteBuf buf) {
      int value = Math.min(this.keys.size(), 1024);
      buf.writeInt(value);

      for (int i = 0; i < value; i++) {
         ByteBufUtils.writeUTF8String(buf, this.keys.get(i));
         buf.writeLong(i < this.inME.length ? this.inME[i] : 0L);
         buf.writeBoolean(i < this.craftable.length && this.craftable[i]);
      }
   }

   public static class Handler implements IMessageHandler<PacketSyncMaterialsStatus, IMessage> {
      public IMessage onMessage(PacketSyncMaterialsStatus packetSyncMaterialsStatus, MessageContext messageContext) {
         for (int i = 0; i < packetSyncMaterialsStatus.keys.size(); i++) {
            long value = i < packetSyncMaterialsStatus.inME.length ? packetSyncMaterialsStatus.inME[i] : 0L;
            boolean flag = i < packetSyncMaterialsStatus.craftable.length && packetSyncMaterialsStatus.craftable[i];
            ClientStatusCache.MATERIAL_STATUS.put(packetSyncMaterialsStatus.keys.get(i), new ClientStatusCache.MaterialMEStatus(value, flag));
         }

         return null;
      }
   }
}
