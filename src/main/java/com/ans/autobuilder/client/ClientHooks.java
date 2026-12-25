package com.ans.autobuilder.client;

import com.ans.autobuilder.client.gui.GuiStyledControl;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.SideHooks;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.network.ClientStatusCache;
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
   public void prepare(FMLPreInitializationEvent fmlPreInitializationEvent) {
      StudioConfig.load(new File(fmlPreInitializationEvent.getModConfigurationDirectory(), "ans_ai_studio.cfg"));
      DarkPurpleStyle.load(fmlPreInitializationEvent.getModConfigurationDirectory());
      this.studio.preInit(fmlPreInitializationEvent);
   }

   @Override
   public void setup(FMLInitializationEvent fmlInitializationEvent) {
      KeybindHandler.init();
      FMLCommonHandler.instance().bus().register(new KeybindHandler());
      ClientEventHandler clientEventHandler = new ClientEventHandler();
      FMLCommonHandler.instance().bus().register(clientEventHandler);
      MinecraftForge.EVENT_BUS.register(clientEventHandler);
      this.studio.init(fmlInitializationEvent);
   }

   @Override
   public void onBuildProgress(PacketSyncBuildProgress message) {
      Minecraft.getMinecraft().func_152344_a(() -> applyProgress(message));
   }

   /** Which hologram each build was started from, so only that one is unloaded when it is done. */
   public static final java.util.Map<String, Object> builtFrom = new java.util.HashMap<>();

      private static void applyProgress(PacketSyncBuildProgress packetSyncBuildProgress) {
      boolean flag = ClientStatusCache.buildActive;
      ClientStatusCache.buildActive = packetSyncBuildProgress.active;
      if (packetSyncBuildProgress.active != flag) {
         try {
            SchematicEditorState.exitEditorVisuals();
            MultiblockHighlighter.invalidate();
         } catch (Throwable throwable) {
         }
      }

      // the packet of a finished build may already name the next queued one
      Object finished = packetSyncBuildProgress.completedNow ? builtFrom.remove(ClientStatusCache.buildProjectName) : null;
      if (finished != null && finished == com.github.lunatrius.schematica.proxy.ClientProxy.schematic) {
         GuiStyledControl.unload();
      }

      ClientStatusCache.buildPaused = packetSyncBuildProgress.paused;
      ClientStatusCache.buildWaitingCraft = packetSyncBuildProgress.waitingCraft;
      ClientStatusCache.buildProjectName = packetSyncBuildProgress.projectName;
      ClientStatusCache.buildPlaced = packetSyncBuildProgress.placed;
      ClientStatusCache.buildTotal = packetSyncBuildProgress.total;
      ClientStatusCache.buildEtaSeconds = packetSyncBuildProgress.etaSeconds;
      if (packetSyncBuildProgress.completedNow) {
         ClientStatusCache.completionNoticeText = packetSyncBuildProgress.completionText;
         ClientStatusCache.completionNoticeUntilMs = System.currentTimeMillis() + 5500L;
      }
   }

   @Override
   public void onDownloadChunk(PacketPublicDownloadChunk message) {
      ClientDownloads.receive(message);
   }


   @Override
   public void ready(FMLPostInitializationEvent fmlPostInitializationEvent) {
      this.studio.postInit(fmlPostInitializationEvent);
   }
}
