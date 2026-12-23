package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.core.StudioDocument;

public final class WorkshopOfflineActions {
   private WorkshopOfflineActions() {
   }

   public static AiResult decorateFloor(StudioDocument var0, long var1) {
      return WorkshopFloorDecor.preview(var0, new WorkshopFloorDecor.Target(var0), 0, 0, false, var1);
   }
}
