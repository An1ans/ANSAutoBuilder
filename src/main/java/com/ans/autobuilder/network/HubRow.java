package com.ans.autobuilder.network;

/** One build project as the admin panel shows it. */
public class HubRow {
   public static final int ACTIVE = 0, PAUSED = 1, QUEUED = 2;
   public String taskId = "", owner = "", project = "", note = "";
   public int status, placed, total;
   public float ms;
}
