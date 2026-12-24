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

   public static StudioSafety.Audit inspect(StudioDocument studioDocument) {
      StudioSafety.Audit audit = new StudioSafety.Audit();
      audit.revision = studioDocument.revision();
      StudioStats compute2 = StudioStats.compute(studioDocument);
      audit.volume = compute2.volume;
      audit.solid = compute2.solidBlocks;
      audit.variants = compute2.materials.size();

      for (StudioStats.MaterialCount materialCount : compute2.materials) {
         BlockEntry entry2 = materialCount.entry;
         audit.mods.add(entry2.getModId());
         if (GameData.getBlockRegistry().getObject(entry2.registryName) != entry2.block) {
            audit.unregistered = audit.unregistered + materialCount.count;
            audit.add("Registry mismatch: " + entry2.getSpec());
         }

         try {
            if (Item.getItemFromBlock(entry2.block) == null) {
               audit.noItem = audit.noItem + materialCount.count;
               audit.add("No item form: " + entry2.getSpec());
            }

            if (entry2.block.hasTileEntity(entry2.meta)) {
               audit.tiles = audit.tiles + materialCount.count;
            }
         } catch (RuntimeException runtimeException) {
            audit.add("Block inspection failed: " + entry2.getSpec());
         }
      }

      return audit;
   }

   public static long estimatedWorkingBytes(int index) {
      if (index < 0) {
         throw new IllegalArgumentException("negative volume");
      } else {
         return 32L * index + 8388608L;
      }
   }

   public static long headroom() {
      Runtime runtime = Runtime.getRuntime();
      return runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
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

      private void add(String text) {
         if (this.problems.size() < 24) {
            this.problems.add(text);
         }
      }

      public String report() {
         StringBuilder stringBuilder = new StringBuilder("ANS local scene audit\n");
         stringBuilder.append("Volume: ")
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

         for (String text : this.problems) {
            stringBuilder.append(text).append('\n');
         }

         return stringBuilder.toString();
      }
   }
}
