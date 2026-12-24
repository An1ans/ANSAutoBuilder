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

   public PacketSyncBoundKey(boolean hasKey, long securityKey, boolean hasDeluxe, int normalRadius) {
      preferred=com.ans.autobuilder.config.ModConfig.defaultTheme; this.hasKey = hasKey;
      this.securityKey = securityKey;
      this.hasDeluxe = hasDeluxe;
      this.normalRadius = normalRadius;
   }

   public void fromBytes(ByteBuf buf) {
      this.hasKey = buf.readBoolean();
      this.securityKey = buf.readLong();
      this.hasDeluxe = buf.readBoolean();
      this.normalRadius = buf.readInt(); preferred=buf.isReadable()?buf.readUnsignedByte():9;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.hasKey);
      buf.writeLong(this.securityKey);
      buf.writeBoolean(this.hasDeluxe);
      buf.writeInt(this.normalRadius); buf.writeByte(preferred);
   }

   public static class Handler implements IMessageHandler<PacketSyncBoundKey, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketSyncBoundKey packetSyncBoundKey, MessageContext messageContext) {
         serverTheme=packetSyncBoundKey.preferred<=9?packetSyncBoundKey.preferred:9; ClientStatusCache.hasSyncedKey = packetSyncBoundKey.hasKey;
         ClientStatusCache.syncedMeKey = packetSyncBoundKey.securityKey;
         ClientStatusCache.hasDeluxeStatus = packetSyncBoundKey.hasDeluxe;
         ClientStatusCache.normalBuildRadius = Math.max(1, packetSyncBoundKey.normalRadius);
         return null;
      }
   }
}
