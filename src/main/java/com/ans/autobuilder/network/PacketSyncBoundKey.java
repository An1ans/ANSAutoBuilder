package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class PacketSyncBoundKey implements IMessage {
   public static volatile int serverTheme=9; public int preferred=9; public boolean hasKey;
   public long securityKey;
   public boolean hasDeluxe;
   public int normalRadius;

   public PacketSyncBoundKey() {
   }

   public PacketSyncBoundKey(boolean var1, long var2, boolean var4, int var5) {
      preferred=com.ans.autobuilder.config.ModConfig.defaultTheme; this.hasKey = var1;
      this.securityKey = var2;
      this.hasDeluxe = var4;
      this.normalRadius = var5;
   }

   public void fromBytes(ByteBuf var1) {
      this.hasKey = var1.readBoolean();
      this.securityKey = var1.readLong();
      this.hasDeluxe = var1.readBoolean();
      this.normalRadius = var1.readInt(); preferred=var1.isReadable()?var1.readUnsignedByte():9;
   }

   public void toBytes(ByteBuf var1) {
      var1.writeBoolean(this.hasKey);
      var1.writeLong(this.securityKey);
      var1.writeBoolean(this.hasDeluxe);
      var1.writeInt(this.normalRadius); var1.writeByte(preferred);
   }

   public static class Handler implements IMessageHandler<PacketSyncBoundKey, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketSyncBoundKey var1, MessageContext var2) {
         serverTheme=var1.preferred<=9?var1.preferred:9; ClientStatusCache.hasSyncedKey = var1.hasKey;
         ClientStatusCache.syncedMeKey = var1.securityKey;
         ClientStatusCache.hasDeluxeStatus = var1.hasDeluxe;
         ClientStatusCache.normalBuildRadius = Math.max(1, var1.normalRadius);
         return null;
      }
   }
}
