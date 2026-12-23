package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class AiRequestCache {
   static final int MAX_PENDING = 32;
   static final int MAX_FOLLOWERS = 16;
   private static final int MAX_ENTRIES = 12;
   private static final int MAX_VOXELS = 2097152;
   private static final long TTL = 900000L;
   private final Map<String, AiRequestCache.Entry> entries = new LinkedHashMap<>(16, 0.75F, true);
   final Map<String, List<AiService.Callback>> pending = new HashMap<>();
   private int retained;
   long epoch;

   static String key(AiProvider var0, List<Model> var1, String var2, StudioDocument var3, boolean var4, boolean var5) {
      MessageDigest var6 = AiQuota.digest();
      AiQuota.putString(var6, var0.name());
      AiQuota.putString(var6, var2);
      AiQuota.putString(
         var6,
         "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
      );
      var6.update((byte)(var4 ? 1 : 0));
      var6.update((byte)(var5 ? 1 : 0));
      AiQuota.putInt(var6, var1.size());

      for (Model var8 : var1) {
         AiQuota.putString(var6, var8.cacheIdentity());
      }

      if (var3 == null) {
         var6.update((byte)0);
      } else {
         var6.update((byte)1);
         AiQuota.putString(var6, var3.getName());
         StudioDocument.Snapshot var14 = var3.createSnapshot();
         AiQuota.putInt(var6, var14.width);
         AiQuota.putInt(var6, var14.height);
         AiQuota.putInt(var6, var14.length);
         HashMap var15 = new HashMap();

         for (BlockEntry var12 : var14.voxels) {
            Integer var13 = (Integer)var15.get(var12);
            if (var13 == null) {
               var13 = var15.size();
               var15.put(var12, var13);
               var6.update((byte)1);
               AiQuota.putString(var6, var12.getSpec());
            } else {
               var6.update((byte)0);
            }

            AiQuota.putInt(var6, var13);
         }
      }

      return AiQuota.hex(var6.digest());
   }

   AiResult get(String var1) {
      AiRequestCache.Entry var2 = this.entries.get(var1);
      if (var2 == null) {
         return null;
      } else if (System.currentTimeMillis() - var2.created > 900000L) {
         this.entries.remove(var1);
         this.retained = this.retained - var2.size();
         return null;
      } else {
         return var2.copy();
      }
   }

   void put(String var1, AiResult var2) {
      if (var2.document != null && !"Offline".equals(var2.source) && !var2.message.contains("пропущено") && var2.rawJson != null && !var2.rawJson.isEmpty()) {
         AiRequestCache.Entry var3 = new AiRequestCache.Entry(var2);
         AiRequestCache.Entry var4 = this.entries.remove(var1);
         if (var4 != null) {
            this.retained = this.retained - var4.size();
         }

         if (var3.size() <= 2097152) {
            this.entries.put(var1, var3);
            this.retained = this.retained + var3.size();

            while (this.retained > 2097152 || this.entries.size() > 12) {
               Iterator var5 = this.entries.values().iterator();
               this.retained = this.retained - ((AiRequestCache.Entry)var5.next()).size();
               var5.remove();
            }
         }
      }
   }

   void clear() {
      this.entries.clear();
      this.retained = 0;
      this.epoch++;
   }

   static AiResult defensiveCopy(AiResult var0) {
      return new AiResult(var0.document == null ? null : AiWorkshop.copy(var0.document), var0.source, var0.message, var0.rawJson);
   }

   private static class Entry {
      final String name;
      final String source;
      final String message;
      final String rawJson;
      final StudioDocument.Snapshot snapshot;
      final long created = System.currentTimeMillis();

      Entry(AiResult var1) {
         this.name = var1.document.getName();
         this.source = var1.source;
         this.message = var1.message;
         this.rawJson = var1.rawJson;
         this.snapshot = var1.document.createSnapshot();
      }

      int size() {
         return this.snapshot.voxels.length;
      }

      AiResult copy() {
         StudioDocument var1 = new StudioDocument(this.name, 1, 1, 1);
         var1.restoreSnapshot(this.snapshot);
         return new AiResult(var1, this.source, this.message + " · Точний кеш (без нового запиту)", this.rawJson);
      }
   }
}
