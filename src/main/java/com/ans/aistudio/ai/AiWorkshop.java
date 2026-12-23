package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;

public final class AiWorkshop {
   private static final int[][] SIDES = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};

   private AiWorkshop() {
   }

   public static StudioDocument copy(StudioDocument var0) {
      StudioDocument var1 = new StudioDocument(var0.getName(), 1, 1, 1);
      var1.restoreSnapshot(var0.createSnapshot());
      return var1;
   }

   private static boolean masonry(BlockEntry var0) {
      String var1 = var0.getSpec();
      return var1.equals("minecraft:stone")
         || var1.equals("minecraft:cobblestone")
         || var1.startsWith("minecraft:stonebrick")
         || var1.startsWith("minecraft:sandstone")
         || var1.equals("minecraft:brick_block")
         || var1.startsWith("minecraft:quartz_block");
   }

   private static BlockEntry hole(StudioDocument var0, int var1, int var2, int var3) {
      if (var1 > 0
         && var2 > 0
         && var3 > 0
         && var1 < var0.getWidth() - 1
         && var2 < var0.getHeight() - 1
         && var3 < var0.getLength() - 1
         && var0.getBlock(var1, var2, var3).isAir()) {
         BlockEntry var4 = var0.getBlock(var1 - 1, var2, var3);
         if (!var4.isAir() && masonry(var4)) {
            for (int[] var8 : SIDES) {
               if (!var4.equals(var0.getBlock(var1 + var8[0], var2 + var8[1], var3 + var8[2]))) {
                  return null;
               }
            }

            return var4;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean decorCandidate(StudioDocument var0, int var1, int var2, int var3) {
      if (var1 < 1 || var3 < 1 || var1 >= var0.getWidth() - 1 || var3 >= var0.getLength() - 1 || var2 >= var0.getHeight() - 2) {
         return false;
      } else {
         return masonry(var0.getBlock(var1, var2, var3)) && var0.getBlock(var1, var2 + 1, var3).isAir() && var0.getBlock(var1, var2 + 2, var3).isAir()
            ? masonry(var0.getBlock(var1 - 1, var2, var3))
               && masonry(var0.getBlock(var1 + 1, var2, var3))
               && masonry(var0.getBlock(var1, var2, var3 - 1))
               && masonry(var0.getBlock(var1, var2, var3 + 1))
            : false;
      }
   }

   public static String analyze(StudioDocument var0) {
      StudioStats var1 = StudioStats.compute(var0);
      int var2 = 0;
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;

      for (int var6 = 0; var6 < var0.getHeight(); var6++) {
         for (int var7 = 0; var7 < var0.getLength(); var7++) {
            for (int var8 = 0; var8 < var0.getWidth(); var8++) {
               BlockEntry var9 = var0.getBlock(var8, var6, var7);
               if (var9.isAir()) {
                  if (hole(var0, var8, var6, var7) != null) {
                     var2++;
                  }
               } else {
                  if (var8 % 6 == 3 && var7 % 6 == 3 && decorCandidate(var0, var8, var6, var7)) {
                     var5++;
                  }

                  if (var9.getSpec().contains("glowstone") || var9.getSpec().contains("torch") || var9.getSpec().contains("lamp")) {
                     var4++;
                  }

                  if (var6 > 0) {
                     boolean var10 = false;

                     for (int[] var14 : SIDES) {
                        if (!var0.getBlock(var8 + var14[0], var6 + var14[1], var7 + var14[2]).isAir()) {
                           var10 = true;
                           break;
                        }
                     }

                     if (!var10) {
                        var3++;
                     }
                  }
               }
            }
         }
      }

      StringBuilder var15 = new StringBuilder();
      var15.append("Габарити ")
         .append(var0.getWidth())
         .append("×")
         .append(var0.getHeight())
         .append("×")
         .append(var0.getLength())
         .append(" · ")
         .append(var1.solidBlocks)
         .append(" блоків · ")
         .append(var1.materials.size())
         .append(" матеріалів");
      var15.append("\nСтаків по 64: ").append((var1.solidBlocks + 63) / 64).append(" (еквівалент)");
      if (!var1.materials.isEmpty()) {
         var15.append("\nОсновний: ").append(var1.materials.get(0).entry.getSpec()).append(" × ").append(var1.materials.get(0).count);
      }

      var15.append("\nЗамкнені одиничні порожнини: ").append(var2).append(" · ізольовані блоки: ").append(var3);
      var15.append("\nСвітлові блоки (за ID): ").append(var4).append(" · місця для ламп: ").append(var5);
      if (var2 > 0) {
         var15.append("\nРемонт заповнить лише замкнені однотипні порожнини після перегляду.");
      } else if (var5 > 0) {
         var15.append("\nДекор може додати врівень лампи в кам’яній підлозі.");
      } else {
         var15.append("\nЯвних однотипних порожнин не знайдено.");
      }

      return var15.toString();
   }

   public static AiResult repair(StudioDocument var0) {
      StudioDocument var1 = copy(var0);
      int var2 = 0;

      for (int var3 = 1; var3 < var0.getHeight() - 1; var3++) {
         for (int var4 = 1; var4 < var0.getLength() - 1; var4++) {
            for (int var5 = 1; var5 < var0.getWidth() - 1; var5++) {
               BlockEntry var6 = hole(var0, var5, var3, var4);
               if (var6 != null) {
                  var1.setBlockRaw(var5, var3, var4, var6);
                  var2++;
               }
            }
         }
      }

      return new AiResult(var2 == 0 ? null : var1, "Smart Assistant / Offline", "Ремонт: " + var2 + " замкнених порожнин", "");
   }

   public static AiResult style(StudioDocument var0, AiWorkshop.Style var1) {
      StudioDocument var2 = copy(var0);
      int var3 = 0;
      BlockEntry var4 = BlockEntry.parse(var1.wall);
      BlockEntry var5 = BlockEntry.parse(var1.wood);
      BlockEntry var6 = BlockEntry.parse(var1.trim);
      if (!var4.isAir() && !var5.isAir() && !var6.isAir()) {
         for (int var7 = 0; var7 < var0.getHeight(); var7++) {
            for (int var8 = 0; var8 < var0.getLength(); var8++) {
               for (int var9 = 0; var9 < var0.getWidth(); var9++) {
                  BlockEntry var10 = var0.getBlock(var9, var7, var8);
                  BlockEntry var11 = null;
                  String var12 = var10.getSpec();
                  if (masonry(var10)) {
                     var11 = var4;
                  } else if (var12.startsWith("minecraft:planks")) {
                     var11 = var5;
                  } else if (var12.equals("minecraft:iron_block") || var12.equals("minecraft:obsidian")) {
                     var11 = var6;
                  }

                  if (var11 != null && !var11.equals(var10)) {
                     var2.setBlockRaw(var9, var7, var8, var11);
                     var3++;
                  }
               }
            }
         }

         return new AiResult(
            var3 == 0 ? null : var2, "Smart Assistant / Offline", "Стиль " + var1.label + " · змінено блоків: " + var3 + " · геометрія збережена", ""
         );
      } else {
         throw new IllegalStateException("Не знайдено блоки стилю");
      }
   }

   public static AiResult decorate(StudioDocument var0) {
      StudioDocument var1 = copy(var0);
      BlockEntry var2 = BlockEntry.parse("minecraft:glowstone");
      int var3 = 0;
      if (var2.isAir()) {
         throw new IllegalStateException("Не знайдено лампи");
      } else {
         for (int var4 = 3; var4 < var0.getLength(); var4 += 6) {
            for (int var5 = 3; var5 < var0.getWidth(); var5 += 6) {
               for (int var6 = 0; var6 < var0.getHeight() - 2; var6++) {
                  if (decorCandidate(var0, var5, var6, var4)) {
                     var1.setBlockRaw(var5, var6, var4, var2);
                     var3++;
                  }
               }
            }
         }

         return new AiResult(var3 == 0 ? null : var1, "Smart Assistant / Offline", "Світлові вставки врівень з підлогою: " + var3 + "", "");
      }
   }

   public static enum Role {
      ARCHITECT("Архітектор", "Improve architecture, walkable access, proportions, and structural details."),
      INTERIOR("Інтер’єр", "Add believable interior furniture, rooms and circulation; don't obstruct existing doorway or passages."),
      FACADE("Фасад", "Refine facade openings, rhythm, trim, windows and silhouette while preserving existing footprint."),
      LANDSCAPE("Ландшафт", "Improve landscape within existing dimensions without covering buildings or entries."),
      REPAIR(
         "Ремонт", "Identify and repair only clearly unintended gaps or unsupported architectural elements; retain doors, windows and all deliberate openings."
      ),
      DECOR("Декор", "Add tasteful variation, trims and lighting, preserving material function and access.");

      public final String label;
      public final String brief;

      private Role(String nullxx, String nullxxx) {
         this.label = nullxx;
         this.brief = nullxxx;
      }
   }

   public static enum Style {
      MEDIEVAL("Середньовічний", "minecraft:stonebrick", "minecraft:planks:1", "minecraft:log:1"),
      INDUSTRIAL("Індустріальний", "minecraft:brick_block", "minecraft:iron_block", "minecraft:stonebrick"),
      FUTURISTIC("Футуристичний", "minecraft:quartz_block", "minecraft:iron_block", "minecraft:obsidian"),
      CLASSICAL("Класичний", "minecraft:sandstone", "minecraft:quartz_block", "minecraft:stonebrick");

      public final String label;
      public final String wall;
      public final String wood;
      public final String trim;

      private Style(String nullxx, String nullxxx, String nullxxxx, String nullxxxxx) {
         this.label = nullxx;
         this.wall = nullxxx;
         this.wood = nullxxxx;
         this.trim = nullxxxxx;
      }
   }
}
