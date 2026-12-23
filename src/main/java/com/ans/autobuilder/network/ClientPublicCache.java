package com.ans.autobuilder.network;

import com.ans.autobuilder.server.PublicSchematicManager;
import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class ClientPublicCache {
   public static volatile boolean isAdmin = false;
   public static volatile List<ClientPublicCache.PublicItem> items = Collections.emptyList();
   public static volatile long lastUpdatedMs = 0L;
   public static final Object DOWNLOAD_LOCK = new Object();
   public static ByteArrayOutputStream downloadBuffer = null;
   public static String downloadFileName = null;
   public static String downloadAuthor = null;
   public static volatile String lastDownloadError;
   public static volatile String lastDownloadedFile = null;
   public static volatile String lastDownloadedAuthor = null;
   public static volatile long lastDownloadCompletedMs = 0L;
   public static final Object PREVIEW_LOCK = new Object();
   public static ByteArrayOutputStream previewBuffer = null;
   public static String previewBufferId = null;
   private static final Map<String, byte[]> PREVIEW_BYTES = Collections.synchronizedMap(new LinkedHashMap<String, byte[]>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, byte[]> var1) {
         return this.size() > 8;
      }
   });

   public static void putPreviewBytes(String var0, byte[] var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null) {
         PREVIEW_BYTES.put(var0, var1);
      }
   }

   public static byte[] takePreviewBytes(String var0) {
      return var0 != null ? PREVIEW_BYTES.remove(var0) : null;
   }

   private ClientPublicCache() {
   }

   public static void reset() {
      isAdmin = false;
      items = Collections.emptyList();
      lastUpdatedMs = 0L;
      PREVIEW_BYTES.clear();
      synchronized (DOWNLOAD_LOCK) {
         downloadBuffer = null;
         downloadFileName = null;
         downloadAuthor = null;
      }

      synchronized (PREVIEW_LOCK) {
         previewBuffer = null;
         previewBufferId = null;
      }

      lastDownloadedFile = null;
      lastDownloadedAuthor = null;
      lastDownloadCompletedMs = 0L;
      lastDownloadError = null;
   }

   public static class PublicItem {
      public final String id;
      public final String name;
      public final String category;
      public final String authorName;
      public final String authorUuid;
      public final long publishedAt;
      public int revision = 1;
      public int visibility = 0;
      public int sizeBytes = 0;
      public String[] members = new String[0];
      public String[] editors = new String[0];
      public String projectId = "";
      public String previousId = "";
      public String updatedBy = "";
      public boolean head;
      public boolean canEdit;
      public List<PublicSchematicManager.Comment> comments = Collections.emptyList();

      public PublicItem(String var1, String var2, String var3, String var4, String var5, long var6) {
         this.id = var1;
         this.name = var2;
         this.category = var3;
         this.authorName = var4;
         this.authorUuid = var5;
         this.publishedAt = var6;
      }
   }
}
