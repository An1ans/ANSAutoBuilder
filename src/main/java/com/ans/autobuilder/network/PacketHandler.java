package com.ans.autobuilder.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public class PacketHandler {
   public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("ansautobuilder");

   public static void init() {
      int index = 0;
      INSTANCE.registerMessage(PacketStartAutoBuild.Handler.class, PacketStartAutoBuild.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketStopAutoBuild.Handler.class, PacketStopAutoBuild.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketBindCard.Handler.class, PacketBindCard.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncBoundKey.Handler.class, PacketSyncBoundKey.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketRequestStatus.Handler.class, PacketRequestStatus.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicListRequest.Handler.class, PacketPublicListRequest.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicListResponse.Handler.class, PacketPublicListResponse.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketPublicUploadChunk.Handler.class, PacketPublicUploadChunk.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicDownloadRequest.Handler.class, PacketPublicDownloadRequest.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketPublicDownloadChunk.Handler.class, PacketPublicDownloadChunk.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketPublicDelete.Handler.class, PacketPublicDelete.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketHighlightBlock.Handler.class, PacketHighlightBlock.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketSyncBuildProgress.Handler.class, PacketSyncBuildProgress.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketTaskAction.Handler.class, PacketTaskAction.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncTasks.Handler.class, PacketSyncTasks.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketRequestMaterialsStatus.Handler.class, PacketRequestMaterialsStatus.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketSyncMaterialsStatus.Handler.class, PacketSyncMaterialsStatus.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketHubAction.Handler.class, PacketHubAction.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketHubState.Handler.class, PacketHubState.class, index++, Side.CLIENT);
      INSTANCE.registerMessage(PacketOrderMaterials.Handler.class, PacketOrderMaterials.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketJournalRequest.Handler.class, PacketJournalRequest.class, index++, Side.SERVER);
      INSTANCE.registerMessage(PacketJournalPage.Handler.class, PacketJournalPage.class, index++, Side.CLIENT);
   }
}
