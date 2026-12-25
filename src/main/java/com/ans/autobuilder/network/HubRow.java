package com.ans.autobuilder.network;

/** One build project as the admin panel and the shared-build screen show it. */
public class HubRow {
   public static final int ACTIVE = 0, PAUSED = 1, QUEUED = 2;
   public String taskId = "", owner = "", project = "", note = "", need = "", donors = "";
   public int status, placed, total;
   public float ms;
   public boolean shared, mine;
}
