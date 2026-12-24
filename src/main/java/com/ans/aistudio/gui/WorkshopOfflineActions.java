package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.core.StudioDocument;

public final class WorkshopOfflineActions {
   private WorkshopOfflineActions() {
   }

   public static AiResult decorateFloor(StudioDocument studioDocument, long time) {
      return WorkshopFloorDecor.preview(studioDocument, new WorkshopFloorDecor.Target(studioDocument), 0, 0, false, time);
   }
}
