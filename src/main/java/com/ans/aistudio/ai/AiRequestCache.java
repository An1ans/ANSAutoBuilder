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

   static String key(AiProvider aiProvider3, List<Model> list2, String string4, StudioDocument studioDocument, boolean flag2, boolean flag3) {
      MessageDigest messageDigest2 = AiQuota.digest();
      AiQuota.putString(messageDigest2, aiProvider3.name());
      AiQuota.putString(messageDigest2, string4);
      AiQuota.putString(
         messageDigest2,
         "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
      );
      messageDigest2.update((byte)(flag2 ? 1 : 0));
      messageDigest2.update((byte)(flag3 ? 1 : 0));
      AiQuota.putInt(messageDigest2, list2.size());

      for (Model model2 : list2) {
         AiQuota.putString(messageDigest2, model2.cacheIdentity());
      }

      if (studioDocument == null) {
         messageDigest2.update((byte)0);
      } else {
         messageDigest2.update((byte)1);
         AiQuota.putString(messageDigest2, studioDocument.getName());
         StudioDocument.Snapshot snapshot2 = studioDocument.createSnapshot();
         AiQuota.putInt(messageDigest2, snapshot2.width);
         AiQuota.putInt(messageDigest2, snapshot2.height);
         AiQuota.putInt(messageDigest2, snapshot2.length);
         HashMap hashMap = new HashMap();

         for (BlockEntry blockEntry : snapshot2.voxels) {
            Integer integer2 = (Integer)hashMap.get(blockEntry);
            if (integer2 == null) {
               integer2 = hashMap.size();
               hashMap.put(blockEntry, integer2);
               messageDigest2.update((byte)1);
               AiQuota.putString(messageDigest2, blockEntry.getSpec());
            } else {
               messageDigest2.update((byte)0);
            }

            AiQuota.putInt(messageDigest2, integer2);
         }
      }

      return AiQuota.hex(messageDigest2.digest());
   }

   AiResult get(String string4) {
      AiRequestCache.Entry entry2 = this.entries.get(string4);
      if (entry2 == null) {
         return null;
      } else if (System.currentTimeMillis() - entry2.created > 900000L) {
         this.entries.remove(string4);
         this.retained = this.retained - entry2.size();
         return null;
      } else {
         return entry2.copy();
      }
   }

   void put(String string4, AiResult aiResult) {
      if (aiResult.document != null && !"Offline".equals(aiResult.source) && !aiResult.message.contains("пропущено") && aiResult.rawJson != null && !aiResult.rawJson.isEmpty()) {
         AiRequestCache.Entry entry2 = new AiRequestCache.Entry(aiResult);
         AiRequestCache.Entry entry3 = this.entries.remove(string4);
         if (entry3 != null) {
            this.retained = this.retained - entry3.size();
         }

         if (entry2.size() <= 2097152) {
            this.entries.put(string4, entry2);
            this.retained = this.retained + entry2.size();

            while (this.retained > 2097152 || this.entries.size() > 12) {
               Iterator iterator2 = this.entries.values().iterator();
               this.retained = this.retained - ((AiRequestCache.Entry)iterator2.next()).size();
               iterator2.remove();
            }
         }
      }
   }

   void clear() {
      this.entries.clear();
      this.retained = 0;
      this.epoch++;
   }

   static AiResult defensiveCopy(AiResult aiResult) {
      return new AiResult(aiResult.document == null ? null : AiWorkshop.copy(aiResult.document), aiResult.source, aiResult.message, aiResult.rawJson);
   }

   private static class Entry {
      final String name;
      final String source;
      final String message;
      final String rawJson;
      final StudioDocument.Snapshot snapshot;
      final long created = System.currentTimeMillis();

      Entry(AiResult aiResult) {
         this.name = aiResult.document.getName();
         this.source = aiResult.source;
         this.message = aiResult.message;
         this.rawJson = aiResult.rawJson;
         this.snapshot = aiResult.document.createSnapshot();
      }

      int size() {
         return this.snapshot.voxels.length;
      }

      AiResult copy() {
         StudioDocument studioDocument = new StudioDocument(this.name, 1, 1, 1);
         studioDocument.restoreSnapshot(this.snapshot);
         return new AiResult(studioDocument, this.source, this.message + " · Точний кеш (без нового запиту)", this.rawJson);
      }
   }
}
