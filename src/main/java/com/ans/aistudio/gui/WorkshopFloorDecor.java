package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiWorkshop;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.Block;

final class WorkshopFloorDecor {
   static final String[] PATTERNS = new String[]{
      "Випадковий", "Шахівниця", "Діагоналі", "Ромби", "Паркет", "Рамка", "Мозаїка", "Смуги", "Плитка зі вставками", "Змішана кладка"
   };
   static final String[] STYLES = new String[]{
      "Випадкова палітра",
      "Середньовічний камінь",
      "Світлий кварц",
      "Темний дуб",
      "Дуб і береза",
      "Ялина й камінь",
      "Індустріальний",
      "Колір міді",
      "Тепла цегла",
      "Піщаник",
      "Синя кераміка",
      "Морська хвиля",
      "Бузкова кераміка",
      "Чорно-білий",
      "Моховий камінь",
      "Теракота",
      "Східна мозаїка",
      "Нетерові цеглини",
      "Лісовий паркет",
      "Кремова плитка",
      "Сірий камінь"
   };
   private static final int[][] PALETTES = new int[][]{
      {98, 0, 4, 0, 98, 3},
      {155, 0, 155, 1, 155, 2},
      {5, 5, 5, 1, 5, 0},
      {5, 0, 5, 2, 5, 1},
      {5, 1, 98, 0, 5, 2},
      {1, 0, 159, 7, 98, 0},
      {159, 1, 159, 12, 159, 4},
      {45, 0, 159, 14, 159, 0},
      {24, 0, 24, 1, 24, 2},
      {159, 11, 159, 3, 159, 0},
      {159, 9, 159, 3, 155, 0},
      {159, 10, 159, 2, 159, 6},
      {155, 0, 159, 15, 159, 8},
      {98, 1, 48, 0, 98, 0},
      {172, 0, 159, 1, 159, 12},
      {159, 14, 159, 4, 159, 11},
      {112, 0, 159, 15, 159, 14},
      {5, 1, 5, 5, 5, 2},
      {159, 0, 24, 2, 155, 2},
      {1, 0, 98, 0, 98, 2}
   };
   private static final int[][] STONE_SLABS = new int[][]{{3, 5, 0}, {7, 0, 5}, {6, 4, 0}, {1, 7, 0}};
   private static final int[] DECOR_FULL = new int[]{1, 4, 5, 17, 24, 35, 43, 45, 48, 82, 98, 112, 125, 155, 159, 162, 172};

   private WorkshopFloorDecor() {
   }

   private static int clamp(int index, int index2) {
      return Math.min(Math.max(0, index), index2 - 1);
   }

   private static int id(BlockEntry blockEntry) {
      return Block.getIdFromBlock(blockEntry.block);
   }

   private static boolean permitted(BlockEntry blockEntry) {
      if (!"minecraft".equals(blockEntry.getModId())) {
         return false;
      } else {
         int id2 = id(blockEntry);
         return id2 == 44 || id2 == 126 || Arrays.binarySearch(DECOR_FULL, id2) >= 0;
      }
   }

   private static BlockEntry block(int index, int index2) {
      Block blockById = Block.getBlockById(index);
      if (blockById != null && Block.getIdFromBlock(blockById) == index) {
         return new BlockEntry(blockById, index2);
      } else {
         throw new IllegalArgumentException("Missing vanilla floor block " + index);
      }
   }

   private static boolean empty(StudioDocument studioDocument, int index, int index2, int index3) {
      return index2 >= studioDocument.getHeight() || studioDocument.getBlock(index, index2, index3).isAir();
   }

   private static WorkshopFloorDecor.Floor tryPlane(StudioDocument studioDocument, WorkshopFloorDecor.Target target, int index, boolean flag) {
      int index2 = target.maxX - target.minX + 1;
      int index3 = target.maxZ - target.minZ + 1;
      if (index2 * index3 < 2) {
         return null;
      } else {
         byte[] byteArray = new byte[index2 * index3];
         int index4 = 0;

         for (int index5 = 0; index5 < index3; index5++) {
            for (int index6 = 0; index6 < index2; index6++) {
               int index7 = target.minX + index6;
               int index8 = target.minZ + index5;
               if (permitted(studioDocument.getBlock(index7, index, index8)) && empty(studioDocument, index7, index + 1, index8) && empty(studioDocument, index7, index + 2, index8)) {
                  byteArray[index5 * index2 + index6] = 1;
                  index4++;
               }
            }
         }

         if (index4 < (flag ? 2 : 4)) {
            return null;
         } else {
            boolean[] booleanArray = new boolean[index2 * index3];
            int[] intArray = new int[index4];
            int index14 = 0;

            for (int index15 = 0; index15 < byteArray.length; index15++) {
               if (byteArray[index15] == 1) {
                  int index9 = 1;
                  intArray[0] = index15;
                  byteArray[index15] = 2;
                  boolean flag2 = false;

                  for (int index10 = 0; index10 < index9; index10++) {
                     int index11 = intArray[index10];
                     int index12 = index11 % index2;
                     int index13 = index11 / index2;
                     if (index12 + 1 < index2 && index13 + 1 < index3 && byteArray[index11 + 1] != 0 && byteArray[index11 + index2] != 0 && byteArray[index11 + index2 + 1] != 0) {
                        flag2 = true;
                     }

                     if (index12 > 0 && byteArray[index11 - 1] == 1) {
                        byteArray[index11 - 1] = 2;
                        intArray[index9++] = index11 - 1;
                     }

                     if (index12 + 1 < index2 && byteArray[index11 + 1] == 1) {
                        byteArray[index11 + 1] = 2;
                        intArray[index9++] = index11 + 1;
                     }

                     if (index13 > 0 && byteArray[index11 - index2] == 1) {
                        byteArray[index11 - index2] = 2;
                        intArray[index9++] = index11 - index2;
                     }

                     if (index13 + 1 < index3 && byteArray[index11 + index2] == 1) {
                        byteArray[index11 + index2] = 2;
                        intArray[index9++] = index11 + index2;
                     }
                  }

                  if (flag && index9 >= 2 || index9 >= 4 && flag2) {
                     index14 += index9;

                     for (int index16 = 0; index16 < index9; index16++) {
                        booleanArray[intArray[index16]] = true;
                     }
                  }
               }
            }

            return index14 == 0 ? null : new WorkshopFloorDecor.Floor(index, index2, index3, target.minX, target.minZ, booleanArray);
         }
      }
   }

   private static WorkshopFloorDecor.Floor find(StudioDocument studioDocument, WorkshopFloorDecor.Target target, boolean flag) {
      if (flag) {
         return target.active >= target.minY && target.active <= target.maxY ? tryPlane(studioDocument, target, target.active, true) : null;
      } else {
         int index = !target.selected && studioDocument.getHeight() != 1 ? Math.min(target.maxY, studioDocument.getHeight() - 2) : target.maxY;

         for (int minY2 = target.minY; minY2 <= index; minY2++) {
            WorkshopFloorDecor.Floor tryPlane2 = tryPlane(studioDocument, target, minY2, target.selected || studioDocument.getHeight() == 1);
            if (tryPlane2 != null) {
               return tryPlane2;
            }
         }

         return null;
      }
   }

   private static int mix(int index, int index2, int index3) {
      int index4 = index * 739982445 ^ index2 * 695872825 ^ index3;
      index4 = (index4 ^ index4 >>> 15) * -2048144789;
      return index4 ^ index4 >>> 13;
   }

   private static int patternRole(int index, int index2, int index3, int index4, int index5, int index6) {
      switch (index) {
         case 1:
            return index2 + index3 + index6 & 1;
         case 2:
            return Math.floorMod(index2 + index3 + index6, 6) < 3 ? 0 : 1;
         case 3:
            return (Math.abs(Math.floorMod(index2, 8) - 4) + Math.abs(Math.floorMod(index3, 8) - 4)) % 4 == 0 ? 2 : index2 + index3 & 1;
         case 4:
            return (index2 / 3 + index3 / 3 & 1) == 0 ? (index3 % 3 == 0 ? 1 : 0) : (index2 % 3 == 0 ? 2 : 0);
         case 5:
            return Math.min(Math.min(index2, index4 - 1 - index2), Math.min(index3, index5 - 1 - index3)) == 0 ? 2 : index2 + index3 & 1;
         case 6:
            return Math.floorMod(mix(index2, index3, index6), 3);
         case 7:
            return (index4 >= index5 ? index2 : index3) / 2 + index6 & 1;
         case 8:
            return index2 % 4 == 0 && index3 % 4 == 0 ? 2 : index2 / 4 + index3 / 4 & 1;
         default:
            int floorMod2 = Math.floorMod(mix(index2, index3, index6), 10);
            return floorMod2 < 6 ? 0 : (floorMod2 < 9 ? 1 : 2);
      }
   }

   static AiResult preview(StudioDocument studioDocument, WorkshopFloorDecor.Target target, int index, int index2, boolean flag, long time) {
      WorkshopFloorDecor.Floor find2 = find(studioDocument, target, flag);
      if (find2 == null) {
         return new AiResult(null, "Автодекор підлоги", "Не знайшов відкритої підлоги. Виділи її блоки або вибери «Активний шар».", "");
      } else {
         Random random = new Random(time);
         int index3 = index > 0 && index < STYLES.length ? index : 1 + random.nextInt(STYLES.length - 1);
         int index4 = index2 > 0 && index2 < PATTERNS.length ? index2 : 1 + random.nextInt(PATTERNS.length - 1);
         int nextInt2 = random.nextInt();
         BlockEntry[] blockEntry = new BlockEntry[3];
         BlockEntry[][] blockEntry2 = new BlockEntry[4][3];
         int[] intArray = PALETTES[index3 - 1];
         int[] intArray2 = STONE_SLABS[(index3 - 1) % STONE_SLABS.length];

         for (int index5 = 0; index5 < 3; index5++) {
            blockEntry[index5] = block(intArray[index5 * 2], intArray[index5 * 2 + 1]);
            int index6 = (index3 - 1 + index5 * 2) % 6;
            blockEntry2[0][index5] = block(44, intArray2[index5]);
            blockEntry2[1][index5] = block(44, intArray2[index5] | 8);
            blockEntry2[2][index5] = block(126, index6);
            blockEntry2[3][index5] = block(126, index6 | 8);
         }

         StudioDocument copy2 = AiWorkshop.copy(studioDocument);
         int index11 = 0;

         for (int index7 = 0; index7 < find2.l; index7++) {
            for (int index8 = 0; index8 < find2.w; index8++) {
               if (find2.cells[index7 * find2.w + index8]) {
                  int index9 = find2.minX + index8;
                  int index10 = find2.minZ + index7;
                  int patternRole2 = patternRole(index4, index8, index7, find2.w, find2.l, nextInt2);
                  BlockEntry block2 = studioDocument.getBlock(index9, find2.y, index10);
                  int id2 = id(block2);
                  BlockEntry blockEntry3 = id2 != 44 && id2 != 126 ? blockEntry[patternRole2] : blockEntry2[(id2 == 126 ? 2 : 0) + ((block2.meta & 8) == 0 ? 0 : 1)][patternRole2];
                  if (!block2.equals(blockEntry3)) {
                     copy2.setBlockRaw(index9, find2.y, index10, blockEntry3);
                     index11++;
                  }
               }
            }
         }

         String text = "Автодекор підлоги";
         return index11 == 0
            ? new AiResult(null, text, "Ця палітра вже на підлозі. Обери іншу або натисни «Випадковий варіант».", "")
            : new AiResult(copy2, text, PATTERNS[index4] + " · " + STYLES[index3] + " · Y=" + find2.y + " · замінено " + index11 + " блоків.", "");
      }
   }

   static AiResult restyle(StudioDocument studioDocument, WorkshopFloorDecor.Target target, int index, long time) {
      int index2 = index > 0 && index < STYLES.length ? index : 1 + new Random(time).nextInt(STYLES.length - 1);
      int[] intArray = PALETTES[index2 - 1];
      BlockEntry[] blockEntry = new BlockEntry[]{block(intArray[0], intArray[1]), block(intArray[2], intArray[3]), block(intArray[4], intArray[5])};
      StudioDocument copy2 = AiWorkshop.copy(studioDocument);
      int index3 = 0;

      for (int minY2 = target.minY; minY2 <= target.maxY; minY2++) {
         for (int minZ2 = target.minZ; minZ2 <= target.maxZ; minZ2++) {
            for (int minX2 = target.minX; minX2 <= target.maxX; minX2++) {
               BlockEntry block2 = studioDocument.getBlock(minX2, minY2, minZ2);
               if ("minecraft".equals(block2.getModId())) {
                  BlockEntry blockEntry2;
                  switch (id(block2)) {
                     case 1:
                     case 4:
                     case 24:
                     case 45:
                     case 48:
                     case 98:
                     case 112:
                     case 155:
                     case 172:
                        blockEntry2 = blockEntry[0];
                        break;
                     case 5:
                        blockEntry2 = blockEntry[1];
                        break;
                     case 35:
                     case 159:
                        blockEntry2 = blockEntry[2];
                        break;
                     default:
                        continue;
                  }

                  if (!block2.equals(blockEntry2)) {
                     copy2.setBlockRaw(minX2, minY2, minZ2, blockEntry2);
                     index3++;
                  }
               }
            }
         }
      }

      return new AiResult(
         index3 == 0 ? null : copy2,
         "Палітра матеріалів",
         index3 == 0 ? "У вибраній області немає матеріалів для заміни." : STYLES[index2] + " · замінено " + index3 + " повних блоків. Форма збережена.",
         ""
      );
   }

   private static final class Floor {
      final int y;
      final int w;
      final int l;
      final int minX;
      final int minZ;
      final boolean[] cells;

      Floor(int index, int index2, int index3, int index4, int index5, boolean[] booleanArray) {
         this.y = index;
         this.w = index2;
         this.l = index3;
         this.minX = index4;
         this.minZ = index5;
         this.cells = booleanArray;
      }
   }

   static final class Target {
      final int minX;
      final int maxX;
      final int minY;
      final int maxY;
      final int minZ;
      final int maxZ;
      final int active;
      final boolean selected;

      Target(StudioDocument studioDocument) {
         this.selected = studioDocument.hasSelection;
         this.active = WorkshopFloorDecor.clamp(studioDocument.activeLayer, studioDocument.getHeight());
         this.minX = this.selected ? WorkshopFloorDecor.clamp(Math.min(studioDocument.selMinX, studioDocument.selMaxX), studioDocument.getWidth()) : 0;
         this.maxX = this.selected ? WorkshopFloorDecor.clamp(Math.max(studioDocument.selMinX, studioDocument.selMaxX), studioDocument.getWidth()) : studioDocument.getWidth() - 1;
         this.minY = this.selected ? WorkshopFloorDecor.clamp(Math.min(studioDocument.selMinY, studioDocument.selMaxY), studioDocument.getHeight()) : 0;
         this.maxY = this.selected ? WorkshopFloorDecor.clamp(Math.max(studioDocument.selMinY, studioDocument.selMaxY), studioDocument.getHeight()) : studioDocument.getHeight() - 1;
         this.minZ = this.selected ? WorkshopFloorDecor.clamp(Math.min(studioDocument.selMinZ, studioDocument.selMaxZ), studioDocument.getLength()) : 0;
         this.maxZ = this.selected ? WorkshopFloorDecor.clamp(Math.max(studioDocument.selMinZ, studioDocument.selMaxZ), studioDocument.getLength()) : studioDocument.getLength() - 1;
      }
   }
}
