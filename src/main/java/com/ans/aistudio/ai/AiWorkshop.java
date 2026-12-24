package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;

public final class AiWorkshop {
   private static final int[][] SIDES = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};

   private AiWorkshop() {
   }

   public static StudioDocument copy(StudioDocument studioDocument5) {
      StudioDocument name3 = new StudioDocument(studioDocument5.getName(), 1, 1, 1);
      name3.restoreSnapshot(studioDocument5.createSnapshot());
      return name3;
   }

   private static boolean masonry(BlockEntry blockEntry2) {
      String spec2 = blockEntry2.getSpec();
      return spec2.equals("minecraft:stone")
         || spec2.equals("minecraft:cobblestone")
         || spec2.startsWith("minecraft:stonebrick")
         || spec2.startsWith("minecraft:sandstone")
         || spec2.equals("minecraft:brick_block")
         || spec2.startsWith("minecraft:quartz_block");
   }

   private static BlockEntry hole(StudioDocument studioDocument5, int value6, int value7, int value8) {
      if (value6 > 0
         && value7 > 0
         && value8 > 0
         && value6 < studioDocument5.getWidth() - 1
         && value7 < studioDocument5.getHeight() - 1
         && value8 < studioDocument5.getLength() - 1
         && studioDocument5.getBlock(value6, value7, value8).isAir()) {
         BlockEntry block2 = studioDocument5.getBlock(value6 - 1, value7, value8);
         if (!block2.isAir() && masonry(block2)) {
            for (int[] intArray : SIDES) {
               if (!block2.equals(studioDocument5.getBlock(value6 + intArray[0], value7 + intArray[1], value8 + intArray[2]))) {
                  return null;
               }
            }

            return block2;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean decorCandidate(StudioDocument studioDocument5, int value6, int value7, int value8) {
      if (value6 < 1 || value8 < 1 || value6 >= studioDocument5.getWidth() - 1 || value8 >= studioDocument5.getLength() - 1 || value7 >= studioDocument5.getHeight() - 2) {
         return false;
      } else {
         return masonry(studioDocument5.getBlock(value6, value7, value8)) && studioDocument5.getBlock(value6, value7 + 1, value8).isAir() && studioDocument5.getBlock(value6, value7 + 2, value8).isAir()
            ? masonry(studioDocument5.getBlock(value6 - 1, value7, value8))
               && masonry(studioDocument5.getBlock(value6 + 1, value7, value8))
               && masonry(studioDocument5.getBlock(value6, value7, value8 - 1))
               && masonry(studioDocument5.getBlock(value6, value7, value8 + 1))
            : false;
      }
   }

   public static String analyze(StudioDocument studioDocument5) {
      StudioStats studioStats = StudioStats.compute(studioDocument5);
      int value6 = 0;
      int value7 = 0;
      int value8 = 0;
      int value9 = 0;

      for (int index3 = 0; index3 < studioDocument5.getHeight(); index3++) {
         for (int index4 = 0; index4 < studioDocument5.getLength(); index4++) {
            for (int index5 = 0; index5 < studioDocument5.getWidth(); index5++) {
               BlockEntry block2 = studioDocument5.getBlock(index5, index3, index4);
               if (block2.isAir()) {
                  if (hole(studioDocument5, index5, index3, index4) != null) {
                     value6++;
                  }
               } else {
                  if (index5 % 6 == 3 && index4 % 6 == 3 && decorCandidate(studioDocument5, index5, index3, index4)) {
                     value9++;
                  }

                  if (block2.getSpec().contains("glowstone") || block2.getSpec().contains("torch") || block2.getSpec().contains("lamp")) {
                     value8++;
                  }

                  if (index3 > 0) {
                     boolean flag8 = false;

                     for (int[] intArray : SIDES) {
                        if (!studioDocument5.getBlock(index5 + intArray[0], index3 + intArray[1], index4 + intArray[2]).isAir()) {
                           flag8 = true;
                           break;
                        }
                     }

                     if (!flag8) {
                        value7++;
                     }
                  }
               }
            }
         }
      }

      StringBuilder stringBuilder2 = new StringBuilder();
      stringBuilder2.append("Габарити ")
         .append(studioDocument5.getWidth())
         .append("×")
         .append(studioDocument5.getHeight())
         .append("×")
         .append(studioDocument5.getLength())
         .append(" · ")
         .append(studioStats.solidBlocks)
         .append(" блоків · ")
         .append(studioStats.materials.size())
         .append(" матеріалів");
      stringBuilder2.append("\nСтаків по 64: ").append((studioStats.solidBlocks + 63) / 64).append(" (еквівалент)");
      if (!studioStats.materials.isEmpty()) {
         stringBuilder2.append("\nОсновний: ").append(studioStats.materials.get(0).entry.getSpec()).append(" × ").append(studioStats.materials.get(0).count);
      }

      stringBuilder2.append("\nЗамкнені одиничні порожнини: ").append(value6).append(" · ізольовані блоки: ").append(value7);
      stringBuilder2.append("\nСвітлові блоки (за ID): ").append(value8).append(" · місця для ламп: ").append(value9);
      if (value6 > 0) {
         stringBuilder2.append("\nРемонт заповнить лише замкнені однотипні порожнини після перегляду.");
      } else if (value9 > 0) {
         stringBuilder2.append("\nДекор може додати врівень лампи в кам’яній підлозі.");
      } else {
         stringBuilder2.append("\nЯвних однотипних порожнин не знайдено.");
      }

      return stringBuilder2.toString();
   }

   public static AiResult repair(StudioDocument studioDocument5) {
      StudioDocument studioDocument6 = copy(studioDocument5);
      int value6 = 0;

      for (int index3 = 1; index3 < studioDocument5.getHeight() - 1; index3++) {
         for (int index4 = 1; index4 < studioDocument5.getLength() - 1; index4++) {
            for (int index5 = 1; index5 < studioDocument5.getWidth() - 1; index5++) {
               BlockEntry blockEntry2 = hole(studioDocument5, index5, index3, index4);
               if (blockEntry2 != null) {
                  studioDocument6.setBlockRaw(index5, index3, index4, blockEntry2);
                  value6++;
               }
            }
         }
      }

      return new AiResult(value6 == 0 ? null : studioDocument6, "Smart Assistant / Offline", "Ремонт: " + value6 + " замкнених порожнин", "");
   }

   public static AiResult style(StudioDocument studioDocument5, AiWorkshop.Style style2) {
      StudioDocument studioDocument6 = copy(studioDocument5);
      int value6 = 0;
      BlockEntry blockEntry2 = BlockEntry.parse(style2.wall);
      BlockEntry blockEntry3 = BlockEntry.parse(style2.wood);
      BlockEntry blockEntry4 = BlockEntry.parse(style2.trim);
      if (!blockEntry2.isAir() && !blockEntry3.isAir() && !blockEntry4.isAir()) {
         for (int index3 = 0; index3 < studioDocument5.getHeight(); index3++) {
            for (int index4 = 0; index4 < studioDocument5.getLength(); index4++) {
               for (int index5 = 0; index5 < studioDocument5.getWidth(); index5++) {
                  BlockEntry block2 = studioDocument5.getBlock(index5, index3, index4);
                  BlockEntry blockEntry5 = null;
                  String spec2 = block2.getSpec();
                  if (masonry(block2)) {
                     blockEntry5 = blockEntry2;
                  } else if (spec2.startsWith("minecraft:planks")) {
                     blockEntry5 = blockEntry3;
                  } else if (spec2.equals("minecraft:iron_block") || spec2.equals("minecraft:obsidian")) {
                     blockEntry5 = blockEntry4;
                  }

                  if (blockEntry5 != null && !blockEntry5.equals(block2)) {
                     studioDocument6.setBlockRaw(index5, index3, index4, blockEntry5);
                     value6++;
                  }
               }
            }
         }

         return new AiResult(
            value6 == 0 ? null : studioDocument6, "Smart Assistant / Offline", "Стиль " + style2.label + " · змінено блоків: " + value6 + " · геометрія збережена", ""
         );
      } else {
         throw new IllegalStateException("Не знайдено блоки стилю");
      }
   }

   public static AiResult decorate(StudioDocument studioDocument5) {
      StudioDocument studioDocument6 = copy(studioDocument5);
      BlockEntry blockEntry2 = BlockEntry.parse("minecraft:glowstone");
      int value6 = 0;
      if (blockEntry2.isAir()) {
         throw new IllegalStateException("Не знайдено лампи");
      } else {
         for (int index3 = 3; index3 < studioDocument5.getLength(); index3 += 6) {
            for (int index4 = 3; index4 < studioDocument5.getWidth(); index4 += 6) {
               for (int index5 = 0; index5 < studioDocument5.getHeight() - 2; index5++) {
                  if (decorCandidate(studioDocument5, index4, index5, index3)) {
                     studioDocument6.setBlockRaw(index4, index5, index3, blockEntry2);
                     value6++;
                  }
               }
            }
         }

         return new AiResult(value6 == 0 ? null : studioDocument6, "Smart Assistant / Offline", "Світлові вставки врівень з підлогою: " + value6 + "", "");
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
