package com.ans.autobuilder;

import com.ans.autobuilder.network.PacketLiveState;
import com.ans.autobuilder.network.PacketPublicDownloadChunk;
import com.ans.autobuilder.network.PacketSyncBuildProgress;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class SideHooks {
   public void prepare(FMLPreInitializationEvent fMLPreInitializationEvent) {
   }

   public void setup(FMLInitializationEvent fMLInitializationEvent) {
   }

   public void ready(FMLPostInitializationEvent fMLPostInitializationEvent) {
   }

   // Server-to-client packets. No-ops on a dedicated server, so no packet class names client code.
   public void onBuildProgress(PacketSyncBuildProgress message) {
   }

   public void onLiveState(PacketLiveState message) {
   }

   public void onDownloadChunk(PacketPublicDownloadChunk message) {
   }
}
