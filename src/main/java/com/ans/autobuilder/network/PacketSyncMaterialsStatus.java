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

   public PacketSyncMaterialsStatus(List<String> var1, long[] var2, boolean[] var3) {
      this.keys = var1;
      this.inME = var2;
      this.craftable = var3;
   }

   public void fromBytes(ByteBuf var1) {
      int var2 = Math.max(0, Math.min(var1.readInt(), 1024));
      this.keys = new ArrayList<>(var2);
      this.inME = new long[var2];
      this.craftable = new boolean[var2];

      for (int var3 = 0; var3 < var2; var3++) {
         this.keys.add(ByteBufUtils.readUTF8String(var1));
         this.inME[var3] = var1.readLong();
         this.craftable[var3] = var1.readBoolean();
      }
   }

   public void toBytes(ByteBuf var1) {
      int var2 = Math.min(this.keys.size(), 1024);
      var1.writeInt(var2);

      for (int var3 = 0; var3 < var2; var3++) {
         ByteBufUtils.writeUTF8String(var1, this.keys.get(var3));
         var1.writeLong(var3 < this.inME.length ? this.inME[var3] : 0L);
         var1.writeBoolean(var3 < this.craftable.length && this.craftable[var3]);
      }
   }

   public static class Handler implements IMessageHandler<PacketSyncMaterialsStatus, IMessage> {
      public IMessage onMessage(PacketSyncMaterialsStatus var1, MessageContext var2) {
         for (int var3 = 0; var3 < var1.keys.size(); var3++) {
            long var4 = var3 < var1.inME.length ? var1.inME[var3] : 0L;
            boolean var6 = var3 < var1.craftable.length && var1.craftable[var3];
            ClientStatusCache.MATERIAL_STATUS.put(var1.keys.get(var3), new ClientStatusCache.MaterialMEStatus(var4, var6));
         }

         return null;
      }
   }
}
