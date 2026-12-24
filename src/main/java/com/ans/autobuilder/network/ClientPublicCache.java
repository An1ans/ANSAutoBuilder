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
      protected boolean removeEldestEntry(Entry<String, byte[]> entrys) {
         return this.size() > 8;
      }
   });

   public static void putPreviewBytes(String text, byte[] bytes) {
      if (text != null && !text.isEmpty() && bytes != null) {
         PREVIEW_BYTES.put(text, bytes);
      }
   }

   public static byte[] takePreviewBytes(String text) {
      return text != null ? PREVIEW_BYTES.remove(text) : null;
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

      public PublicItem(String id, String name, String category, String authorName, String authorUuid, long publishedAt) {
         this.id = id;
         this.name = name;
         this.category = category;
         this.authorName = authorName;
         this.authorUuid = authorUuid;
         this.publishedAt = publishedAt;
      }
   }
}
