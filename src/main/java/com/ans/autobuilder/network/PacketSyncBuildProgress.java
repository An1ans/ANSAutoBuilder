package com.ans.autobuilder.network;

import com.ans.autobuilder.ANSAutoBuilderMod;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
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

   public PacketSyncBuildProgress(boolean var1, boolean var2, boolean var3, String var4, int var5, int var6, int var7, boolean var8, String var9) {
      this.active = var1;
      this.paused = var2;
      this.waitingCraft = var3;
      this.projectName = var4 != null ? var4 : "";
      this.placed = var5;
      this.total = var6;
      this.etaSeconds = var7;
      this.completedNow = var8;
      this.completionText = var9 != null ? var9 : "";
   }

   public void fromBytes(ByteBuf var1) {
      this.active = var1.readBoolean();
      this.paused = var1.readBoolean();
      this.waitingCraft = var1.readBoolean();
      this.projectName = ByteBufUtils.readUTF8String(var1);
      this.placed = var1.readInt();
      this.total = var1.readInt();
      this.etaSeconds = var1.readInt();
      this.completedNow = var1.readBoolean();
      this.completionText = ByteBufUtils.readUTF8String(var1);
   }

   public void toBytes(ByteBuf var1) {
      var1.writeBoolean(this.active);
      var1.writeBoolean(this.paused);
      var1.writeBoolean(this.waitingCraft);
      ByteBufUtils.writeUTF8String(var1, this.projectName != null ? this.projectName : "");
      var1.writeInt(this.placed);
      var1.writeInt(this.total);
      var1.writeInt(this.etaSeconds);
      var1.writeBoolean(this.completedNow);
      ByteBufUtils.writeUTF8String(var1, this.completionText != null ? this.completionText : "");
   }

   public static class Handler implements IMessageHandler<PacketSyncBuildProgress, IMessage> {
      public IMessage onMessage(PacketSyncBuildProgress var1, MessageContext var2) {
         ANSAutoBuilderMod.hooks.runOnClientThread(() -> apply(var1));
         return null;
      }

      private static void apply(PacketSyncBuildProgress var1) {
         boolean var3 = ClientStatusCache.buildActive;
         ClientStatusCache.buildActive = var1.active;
         if (var1.active != var3) {
            try {
               SchematicEditorState.exitEditorVisuals();
               MultiblockHighlighter.invalidate();
            } catch (Throwable var5) {
            }
         }

         ClientStatusCache.buildPaused = var1.paused;
         ClientStatusCache.buildWaitingCraft = var1.waitingCraft;
         ClientStatusCache.buildProjectName = var1.projectName;
         ClientStatusCache.buildPlaced = var1.placed;
         ClientStatusCache.buildTotal = var1.total;
         ClientStatusCache.buildEtaSeconds = var1.etaSeconds;
         if (var1.completedNow) {
            ClientStatusCache.completionNoticeText = var1.completionText;
            ClientStatusCache.completionNoticeUntilMs = System.currentTimeMillis() + 5500L;
         }
      }
   }
}
