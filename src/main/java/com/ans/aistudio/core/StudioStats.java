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

   private StudioStats(int var1, int var2, int var3, List<StudioStats.MaterialCount> var4) {
      this.volume = var1;
      this.solidBlocks = var2;
      this.airBlocks = var3;
      this.materials = var4;
   }

   public static StudioStats compute(StudioDocument var0) {
      int var1 = var0.getWidth() * var0.getHeight() * var0.getLength();
      int var2 = 0;
      HashMap var3 = new HashMap();

      for (int var4 = 0; var4 < var0.getHeight(); var4++) {
         for (int var5 = 0; var5 < var0.getLength(); var5++) {
            for (int var6 = 0; var6 < var0.getWidth(); var6++) {
               BlockEntry var7 = var0.getBlock(var6, var4, var5);
               if (!var7.isAir()) {
                  var2++;
                  Integer var8 = (Integer)var3.get(var7);
                  var3.put(var7, var8 == null ? 1 : var8 + 1);
               }
            }
         }
      }

      ArrayList var9 = new ArrayList(var3.size());

      for (Entry var11 : (java.util.Set<Entry>)var3.entrySet()) {
         var9.add(new StudioStats.MaterialCount((BlockEntry)var11.getKey(), (Integer)var11.getValue()));
      }

      Collections.sort(var9, new Comparator<StudioStats.MaterialCount>() {
         public int compare(StudioStats.MaterialCount var1, StudioStats.MaterialCount var2x) {
            return Integer.compare(var2x.count, var1.count);
         }
      });
      return new StudioStats(var1, var2, var1 - var2, var9);
   }

   public static class MaterialCount {
      public final BlockEntry entry;
      public final int count;

      public MaterialCount(BlockEntry var1, int var2) {
         this.entry = var1;
         this.count = var2;
      }
   }
}
