package com.ans.autobuilder.network;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientStatusCache {
   public static volatile boolean hasSyncedKey = false;
   public static volatile long syncedMeKey = 0L;
   public static volatile boolean hasDeluxeStatus = false;
   public static volatile int normalBuildRadius = 8;
   public static volatile boolean hasHighlight = false;
   public static volatile int highlightX = 0;
   public static volatile int highlightY = 0;
   public static volatile int highlightZ = 0;
   public static volatile int highlightDim = 0;
   public static volatile long highlightUntilMs = 0L;
   public static volatile boolean buildActive = false;
   public static volatile boolean buildPaused = false;
   public static volatile boolean buildWaitingCraft = false;
   public static volatile String buildProjectName = "";
   public static volatile int buildPlaced = 0;
   public static volatile int buildTotal = 0;
   public static volatile int buildEtaSeconds = -1;
   public static volatile long completionNoticeUntilMs = 0L;
   public static volatile String completionNoticeText = "";
   public static volatile boolean gizmoEnabled = false;
   public static volatile int saveGizmoTarget = 0;
   public static volatile List<ClientStatusCache.TaskInfo> tasks = new ArrayList<>();
   public static final Map<String, ClientStatusCache.MaterialMEStatus> MATERIAL_STATUS = new ConcurrentHashMap<>();

   private ClientStatusCache() {
   }

   public static void setHighlight(int var0, int var1, int var2, int var3) {
      highlightX = var0;
      highlightY = var1;
      highlightZ = var2;
      highlightDim = var3;
      highlightUntilMs = System.currentTimeMillis() + 15000L;
      hasHighlight = true;
   }

   public static void reset() {
      hasSyncedKey = false;
      syncedMeKey = 0L;
      hasDeluxeStatus = false;
      normalBuildRadius = 8;
      hasHighlight = false;
      highlightUntilMs = 0L;
      buildActive = false;
      buildPaused = false;
      buildWaitingCraft = false;
      buildProjectName = "";
      buildPlaced = 0;
      buildTotal = 0;
      buildEtaSeconds = -1;
      completionNoticeUntilMs = 0L;
      completionNoticeText = "";
      gizmoEnabled = false;
      saveGizmoTarget = 0;
      tasks = new ArrayList<>();
      MATERIAL_STATUS.clear();
   }

   public static class MaterialMEStatus {
      public final long inME;
      public final boolean craftable;

      public MaterialMEStatus(long var1, boolean var3) {
         this.inME = var1;
         this.craftable = var3;
      }
   }

   public static class TaskInfo {
      public final String taskId;
      public final String projectName;
      public final int placed;
      public final int total;
      public final int status;
      public final int buildOrder;

      public TaskInfo(String var1, String var2, int var3, int var4, int var5, int var6) {
         this.taskId = var1;
         this.projectName = var2;
         this.placed = var3;
         this.total = var4;
         this.status = var5;
         this.buildOrder = var6;
      }
   }
}
