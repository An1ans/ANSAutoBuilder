package com.ans.autobuilder.client;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.SideHooks;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketLiveState;
import com.ans.autobuilder.network.PacketPublicDownloadChunk;
import com.ans.autobuilder.network.PacketSyncBuildProgress;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public class ClientHooks extends SideHooks {
   private final ClientProxy studio = new ClientProxy();

   @Override
   public void prepare(FMLPreInitializationEvent var1) {
      StudioConfig.load(new File(var1.getModConfigurationDirectory(), "ans_ai_studio.cfg"));
      DarkPurpleStyle.load(var1.getModConfigurationDirectory());
      this.studio.preInit(var1);
   }

   @Override
   public void setup(FMLInitializationEvent var1) {
      KeybindHandler.init();
      FMLCommonHandler.instance().bus().register(new KeybindHandler());
      ClientEventHandler var2 = new ClientEventHandler();
      FMLCommonHandler.instance().bus().register(var2);
      MinecraftForge.EVENT_BUS.register(var2);
      this.studio.init(var1);
   }

   @Override
   public void onBuildProgress(PacketSyncBuildProgress message) {
      Minecraft.getMinecraft().func_152344_a(() -> applyProgress(message));
   }

      private static void applyProgress(PacketSyncBuildProgress var1) {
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

   @Override
   public void onLiveState(PacketLiveState message) {
      LiveClientState.receive(message);
   }

   @Override
   public void onDownloadChunk(PacketPublicDownloadChunk message) {
      ClientDownloads.receive(message);
   }


   @Override
   public void ready(FMLPostInitializationEvent var1) {
      this.studio.postInit(var1);
   }
}
