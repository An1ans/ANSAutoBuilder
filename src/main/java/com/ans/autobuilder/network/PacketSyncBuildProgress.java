package com.ans.autobuilder.network;

import com.ans.autobuilder.ANSAutoBuilderMod;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSyncBuildProgress implements IMessage {
   public boolean active;
   public boolean paused;
   public boolean waitingCraft;
   public String projectName;
   public int placed;
   public int total;
   public int etaSeconds;
   public boolean completedNow;
   public String completionText;

   public PacketSyncBuildProgress() {
      this.projectName = "";
      this.completionText = "";
   }

   public PacketSyncBuildProgress(boolean active, boolean paused, boolean waitingCraft, String text, int placed, int total, int etaSeconds, boolean completedNow, String text2) {
      this.active = active;
      this.paused = paused;
      this.waitingCraft = waitingCraft;
      this.projectName = text != null ? text : "";
      this.placed = placed;
      this.total = total;
      this.etaSeconds = etaSeconds;
      this.completedNow = completedNow;
      this.completionText = text2 != null ? text2 : "";
   }

   public void fromBytes(ByteBuf buf) {
      this.active = buf.readBoolean();
      this.paused = buf.readBoolean();
      this.waitingCraft = buf.readBoolean();
      this.projectName = ByteBufUtils.readUTF8String(buf);
      this.placed = buf.readInt();
      this.total = buf.readInt();
      this.etaSeconds = buf.readInt();
      this.completedNow = buf.readBoolean();
      this.completionText = ByteBufUtils.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.active);
      buf.writeBoolean(this.paused);
      buf.writeBoolean(this.waitingCraft);
      ByteBufUtils.writeUTF8String(buf, this.projectName != null ? this.projectName : "");
      buf.writeInt(this.placed);
      buf.writeInt(this.total);
      buf.writeInt(this.etaSeconds);
      buf.writeBoolean(this.completedNow);
      ByteBufUtils.writeUTF8String(buf, this.completionText != null ? this.completionText : "");
   }

   public static class Handler implements IMessageHandler<PacketSyncBuildProgress, IMessage> {
      public IMessage onMessage(PacketSyncBuildProgress packetSyncBuildProgress, MessageContext messageContext) {
         ANSAutoBuilderMod.hooks.onBuildProgress(packetSyncBuildProgress);
         return null;
      }

   }
}
