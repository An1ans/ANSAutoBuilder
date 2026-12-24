package com.ans.aistudio.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

public class StudioStats {
   public final int volume;
   public final int solidBlocks;
   public final int airBlocks;
   public final List<StudioStats.MaterialCount> materials;

   private StudioStats(int value247, int value248, int value249, List<StudioStats.MaterialCount> list13) {
      this.volume = value247;
      this.solidBlocks = value248;
      this.airBlocks = value249;
      this.materials = list13;
   }

   public static StudioStats compute(StudioDocument studioDocument33) {
      int length12 = studioDocument33.getWidth() * studioDocument33.getHeight() * studioDocument33.getLength();
      int value247 = 0;
      HashMap hashMap9 = new HashMap();

      for (int index308 = 0; index308 < studioDocument33.getHeight(); index308++) {
         for (int index309 = 0; index309 < studioDocument33.getLength(); index309++) {
            for (int index310 = 0; index310 < studioDocument33.getWidth(); index310++) {
               BlockEntry block13 = studioDocument33.getBlock(index310, index308, index309);
               if (!block13.isAir()) {
                  value247++;
                  Integer integer6 = (Integer)hashMap9.get(block13);
                  hashMap9.put(block13, integer6 == null ? 1 : integer6 + 1);
               }
            }
         }
      }

      ArrayList arrayList10 = new ArrayList(hashMap9.size());

      for (Entry entry7 : (java.util.Set<Entry>)hashMap9.entrySet()) {
         arrayList10.add(new StudioStats.MaterialCount((BlockEntry)entry7.getKey(), (Integer)entry7.getValue()));
      }

      Collections.sort(arrayList10, new Comparator<StudioStats.MaterialCount>() {
         public int compare(StudioStats.MaterialCount length12, StudioStats.MaterialCount materialCount2) {
            return Integer.compare(materialCount2.count, length12.count);
         }
      });
      return new StudioStats(length12, value247, length12 - value247, arrayList10);
   }

   public static class MaterialCount {
      public final BlockEntry entry;
      public final int count;

      public MaterialCount(BlockEntry blockEntry61, int value247) {
         this.entry = blockEntry61;
         this.count = value247;
      }
   }
}
