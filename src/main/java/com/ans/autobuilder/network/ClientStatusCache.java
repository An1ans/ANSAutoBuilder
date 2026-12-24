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

   public static void setHighlight(int x, int y, int z, int dim) {
      highlightX = x;
      highlightY = y;
      highlightZ = z;
      highlightDim = dim;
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

      public MaterialMEStatus(long inME, boolean craftable) {
         this.inME = inME;
         this.craftable = craftable;
      }
   }

   public static class TaskInfo {
      public final String taskId;
      public final String projectName;
      public final int placed;
      public final int total;
      public final int status;
      public final int buildOrder;

      public TaskInfo(String taskId, String projectName, int placed, int total, int status, int buildOrder) {
         this.taskId = taskId;
         this.projectName = projectName;
         this.placed = placed;
         this.total = total;
         this.status = status;
         this.buildOrder = buildOrder;
      }
   }
}
