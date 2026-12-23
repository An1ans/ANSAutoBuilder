package com.ans.aistudio.diagnostics;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import cpw.mods.fml.common.registry.GameData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.item.Item;

public final class StudioSafety {
   private StudioSafety() {
   }

   public static StudioSafety.Audit inspect(StudioDocument var0) {
      StudioSafety.Audit var1 = new StudioSafety.Audit();
      var1.revision = var0.revision();
      StudioStats var2 = StudioStats.compute(var0);
      var1.volume = var2.volume;
      var1.solid = var2.solidBlocks;
      var1.variants = var2.materials.size();

      for (StudioStats.MaterialCount var4 : var2.materials) {
         BlockEntry var5 = var4.entry;
         var1.mods.add(var5.getModId());
         if (GameData.getBlockRegistry().func_82594_a(var5.registryName) != var5.block) {
            var1.unregistered = var1.unregistered + var4.count;
            var1.add("Registry mismatch: " + var5.getSpec());
         }

         try {
            if (Item.func_150898_a(var5.block) == null) {
               var1.noItem = var1.noItem + var4.count;
               var1.add("No item form: " + var5.getSpec());
            }

            if (var5.block.hasTileEntity(var5.meta)) {
               var1.tiles = var1.tiles + var4.count;
            }
         } catch (RuntimeException var7) {
            var1.add("Block inspection failed: " + var5.getSpec());
         }
      }

      return var1;
   }

   public static long estimatedWorkingBytes(int var0) {
      if (var0 < 0) {
         throw new IllegalArgumentException("negative volume");
      } else {
         return 32L * var0 + 8388608L;
      }
   }

   public static long headroom() {
      Runtime var0 = Runtime.getRuntime();
      return var0.maxMemory() - (var0.totalMemory() - var0.freeMemory());
   }

   public static final class Audit {
      public int solid;
      public int variants;
      public int noItem;
      public int tiles;
      public int unregistered;
      public int volume;
      public long revision;
      public final Set<String> mods = new TreeSet<>();
      public final List<String> problems = new ArrayList<>();

      private void add(String var1) {
         if (this.problems.size() < 24) {
            this.problems.add(var1);
         }
      }

      public String report() {
         StringBuilder var1 = new StringBuilder("ANS local scene audit\n");
         var1.append("Volume: ")
            .append(this.volume)
            .append("\nSolid blocks: ")
            .append(this.solid)
            .append("\nBlock variants: ")
            .append(this.variants)
            .append("\nRegistry mismatches: ")
            .append(this.unregistered)
            .append("\nBlocks without item form: ")
            .append(this.noItem)
            .append("\nTile entity blocks: ")
            .append(this.tiles)
            .append("\nRegistry namespaces: ")
            .append(this.mods)
            .append('\n');

         for (String var3 : this.problems) {
            var1.append(var3).append('\n');
         }

         return var1.toString();
      }
   }
}
