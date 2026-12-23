package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class PacketHandler {
   public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("ansautobuilder");

   public static void init() {
      int var0 = 0;
      INSTANCE.registerMessage(PacketStartAutoBuild.Handler.class, PacketStartAutoBuild.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketStopAutoBuild.Handler.class, PacketStopAutoBuild.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketBindCard.Handler.class, PacketBindCard.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncBoundKey.Handler.class, PacketSyncBoundKey.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketRequestStatus.Handler.class, PacketRequestStatus.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicListRequest.Handler.class, PacketPublicListRequest.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicListResponse.Handler.class, PacketPublicListResponse.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketPublicUploadChunk.Handler.class, PacketPublicUploadChunk.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicDownloadRequest.Handler.class, PacketPublicDownloadRequest.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicDownloadChunk.Handler.class, PacketPublicDownloadChunk.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketPublicDelete.Handler.class, PacketPublicDelete.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketHighlightBlock.Handler.class, PacketHighlightBlock.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketSyncBuildProgress.Handler.class, PacketSyncBuildProgress.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketTaskAction.Handler.class, PacketTaskAction.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncTasks.Handler.class, PacketSyncTasks.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketRequestMaterialsStatus.Handler.class, PacketRequestMaterialsStatus.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncMaterialsStatus.Handler.class, PacketSyncMaterialsStatus.class, var0++, Side.CLIENT);
      INSTANCE.registerMessage(PacketLiveAction.Handler.class, PacketLiveAction.class, var0++, Side.SERVER);
      INSTANCE.registerMessage(PacketLiveState.Handler.class, PacketLiveState.class, var0++, Side.CLIENT);
   }
}
