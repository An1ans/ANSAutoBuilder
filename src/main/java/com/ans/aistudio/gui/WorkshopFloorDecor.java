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

   private static int clamp(int var0, int var1) {
      return Math.min(Math.max(0, var0), var1 - 1);
   }

   private static int id(BlockEntry var0) {
      return Block.getIdFromBlock(var0.block);
   }

   private static boolean permitted(BlockEntry var0) {
      if (!"minecraft".equals(var0.getModId())) {
         return false;
      } else {
         int var1 = id(var0);
         return var1 == 44 || var1 == 126 || Arrays.binarySearch(DECOR_FULL, var1) >= 0;
      }
   }

   private static BlockEntry block(int var0, int var1) {
      Block var2 = Block.getBlockById(var0);
      if (var2 != null && Block.getIdFromBlock(var2) == var0) {
         return new BlockEntry(var2, var1);
      } else {
         throw new IllegalArgumentException("Missing vanilla floor block " + var0);
      }
   }

   private static boolean empty(StudioDocument var0, int var1, int var2, int var3) {
      return var2 >= var0.getHeight() || var0.getBlock(var1, var2, var3).isAir();
   }

   private static WorkshopFloorDecor.Floor tryPlane(StudioDocument var0, WorkshopFloorDecor.Target var1, int var2, boolean var3) {
      int var4 = var1.maxX - var1.minX + 1;
      int var5 = var1.maxZ - var1.minZ + 1;
      if (var4 * var5 < 2) {
         return null;
      } else {
         byte[] var6 = new byte[var4 * var5];
         int var7 = 0;

         for (int var8 = 0; var8 < var5; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
               int var10 = var1.minX + var9;
               int var11 = var1.minZ + var8;
               if (permitted(var0.getBlock(var10, var2, var11)) && empty(var0, var10, var2 + 1, var11) && empty(var0, var10, var2 + 2, var11)) {
                  var6[var8 * var4 + var9] = 1;
                  var7++;
               }
            }
         }

         if (var7 < (var3 ? 2 : 4)) {
            return null;
         } else {
            boolean[] var18 = new boolean[var4 * var5];
            int[] var19 = new int[var7];
            int var20 = 0;

            for (int var21 = 0; var21 < var6.length; var21++) {
               if (var6[var21] == 1) {
                  int var12 = 1;
                  var19[0] = var21;
                  var6[var21] = 2;
                  boolean var13 = false;

                  for (int var14 = 0; var14 < var12; var14++) {
                     int var15 = var19[var14];
                     int var16 = var15 % var4;
                     int var17 = var15 / var4;
                     if (var16 + 1 < var4 && var17 + 1 < var5 && var6[var15 + 1] != 0 && var6[var15 + var4] != 0 && var6[var15 + var4 + 1] != 0) {
                        var13 = true;
                     }

                     if (var16 > 0 && var6[var15 - 1] == 1) {
                        var6[var15 - 1] = 2;
                        var19[var12++] = var15 - 1;
                     }

                     if (var16 + 1 < var4 && var6[var15 + 1] == 1) {
                        var6[var15 + 1] = 2;
                        var19[var12++] = var15 + 1;
                     }

                     if (var17 > 0 && var6[var15 - var4] == 1) {
                        var6[var15 - var4] = 2;
                        var19[var12++] = var15 - var4;
                     }

                     if (var17 + 1 < var5 && var6[var15 + var4] == 1) {
                        var6[var15 + var4] = 2;
                        var19[var12++] = var15 + var4;
                     }
                  }

                  if (var3 && var12 >= 2 || var12 >= 4 && var13) {
                     var20 += var12;

                     for (int var22 = 0; var22 < var12; var22++) {
                        var18[var19[var22]] = true;
                     }
                  }
               }
            }

            return var20 == 0 ? null : new WorkshopFloorDecor.Floor(var2, var4, var5, var1.minX, var1.minZ, var18);
         }
      }
   }

   private static WorkshopFloorDecor.Floor find(StudioDocument var0, WorkshopFloorDecor.Target var1, boolean var2) {
      if (var2) {
         return var1.active >= var1.minY && var1.active <= var1.maxY ? tryPlane(var0, var1, var1.active, true) : null;
      } else {
         int var3 = !var1.selected && var0.getHeight() != 1 ? Math.min(var1.maxY, var0.getHeight() - 2) : var1.maxY;

         for (int var4 = var1.minY; var4 <= var3; var4++) {
            WorkshopFloorDecor.Floor var5 = tryPlane(var0, var1, var4, var1.selected || var0.getHeight() == 1);
            if (var5 != null) {
               return var5;
            }
         }

         return null;
      }
   }

   private static int mix(int var0, int var1, int var2) {
      int var3 = var0 * 739982445 ^ var1 * 695872825 ^ var2;
      var3 = (var3 ^ var3 >>> 15) * -2048144789;
      return var3 ^ var3 >>> 13;
   }

   private static int patternRole(int var0, int var1, int var2, int var3, int var4, int var5) {
      switch (var0) {
         case 1:
            return var1 + var2 + var5 & 1;
         case 2:
            return Math.floorMod(var1 + var2 + var5, 6) < 3 ? 0 : 1;
         case 3:
            return (Math.abs(Math.floorMod(var1, 8) - 4) + Math.abs(Math.floorMod(var2, 8) - 4)) % 4 == 0 ? 2 : var1 + var2 & 1;
         case 4:
            return (var1 / 3 + var2 / 3 & 1) == 0 ? (var2 % 3 == 0 ? 1 : 0) : (var1 % 3 == 0 ? 2 : 0);
         case 5:
            return Math.min(Math.min(var1, var3 - 1 - var1), Math.min(var2, var4 - 1 - var2)) == 0 ? 2 : var1 + var2 & 1;
         case 6:
            return Math.floorMod(mix(var1, var2, var5), 3);
         case 7:
            return (var3 >= var4 ? var1 : var2) / 2 + var5 & 1;
         case 8:
            return var1 % 4 == 0 && var2 % 4 == 0 ? 2 : var1 / 4 + var2 / 4 & 1;
         default:
            int var6 = Math.floorMod(mix(var1, var2, var5), 10);
            return var6 < 6 ? 0 : (var6 < 9 ? 1 : 2);
      }
   }

   static AiResult preview(StudioDocument var0, WorkshopFloorDecor.Target var1, int var2, int var3, boolean var4, long var5) {
      WorkshopFloorDecor.Floor var7 = find(var0, var1, var4);
      if (var7 == null) {
         return new AiResult(null, "Автодекор підлоги", "Не знайшов відкритої підлоги. Виділи її блоки або вибери «Активний шар».", "");
      } else {
         Random var8 = new Random(var5);
         int var9 = var2 > 0 && var2 < STYLES.length ? var2 : 1 + var8.nextInt(STYLES.length - 1);
         int var10 = var3 > 0 && var3 < PATTERNS.length ? var3 : 1 + var8.nextInt(PATTERNS.length - 1);
         int var11 = var8.nextInt();
         BlockEntry[] var12 = new BlockEntry[3];
         BlockEntry[][] var13 = new BlockEntry[4][3];
         int[] var14 = PALETTES[var9 - 1];
         int[] var15 = STONE_SLABS[(var9 - 1) % STONE_SLABS.length];

         for (int var16 = 0; var16 < 3; var16++) {
            var12[var16] = block(var14[var16 * 2], var14[var16 * 2 + 1]);
            int var17 = (var9 - 1 + var16 * 2) % 6;
            var13[0][var16] = block(44, var15[var16]);
            var13[1][var16] = block(44, var15[var16] | 8);
            var13[2][var16] = block(126, var17);
            var13[3][var16] = block(126, var17 | 8);
         }

         StudioDocument var26 = AiWorkshop.copy(var0);
         int var27 = 0;

         for (int var18 = 0; var18 < var7.l; var18++) {
            for (int var19 = 0; var19 < var7.w; var19++) {
               if (var7.cells[var18 * var7.w + var19]) {
                  int var20 = var7.minX + var19;
                  int var21 = var7.minZ + var18;
                  int var22 = patternRole(var10, var19, var18, var7.w, var7.l, var11);
                  BlockEntry var23 = var0.getBlock(var20, var7.y, var21);
                  int var24 = id(var23);
                  BlockEntry var25 = var24 != 44 && var24 != 126 ? var12[var22] : var13[(var24 == 126 ? 2 : 0) + ((var23.meta & 8) == 0 ? 0 : 1)][var22];
                  if (!var23.equals(var25)) {
                     var26.setBlockRaw(var20, var7.y, var21, var25);
                     var27++;
                  }
               }
            }
         }

         String var28 = "Автодекор підлоги";
         return var27 == 0
            ? new AiResult(null, var28, "Ця палітра вже на підлозі. Обери іншу або натисни «Випадковий варіант».", "")
            : new AiResult(var26, var28, PATTERNS[var10] + " · " + STYLES[var9] + " · Y=" + var7.y + " · замінено " + var27 + " блоків.", "");
      }
   }

   static AiResult restyle(StudioDocument var0, WorkshopFloorDecor.Target var1, int var2, long var3) {
      int var5 = var2 > 0 && var2 < STYLES.length ? var2 : 1 + new Random(var3).nextInt(STYLES.length - 1);
      int[] var6 = PALETTES[var5 - 1];
      BlockEntry[] var7 = new BlockEntry[]{block(var6[0], var6[1]), block(var6[2], var6[3]), block(var6[4], var6[5])};
      StudioDocument var8 = AiWorkshop.copy(var0);
      int var9 = 0;

      for (int var10 = var1.minY; var10 <= var1.maxY; var10++) {
         for (int var11 = var1.minZ; var11 <= var1.maxZ; var11++) {
            for (int var12 = var1.minX; var12 <= var1.maxX; var12++) {
               BlockEntry var13 = var0.getBlock(var12, var10, var11);
               if ("minecraft".equals(var13.getModId())) {
                  BlockEntry var14;
                  switch (id(var13)) {
                     case 1:
                     case 4:
                     case 24:
                     case 45:
                     case 48:
                     case 98:
                     case 112:
                     case 155:
                     case 172:
                        var14 = var7[0];
                        break;
                     case 5:
                        var14 = var7[1];
                        break;
                     case 35:
                     case 159:
                        var14 = var7[2];
                        break;
                     default:
                        continue;
                  }

                  if (!var13.equals(var14)) {
                     var8.setBlockRaw(var12, var10, var11, var14);
                     var9++;
                  }
               }
            }
         }
      }

      return new AiResult(
         var9 == 0 ? null : var8,
         "Палітра матеріалів",
         var9 == 0 ? "У вибраній області немає матеріалів для заміни." : STYLES[var5] + " · замінено " + var9 + " повних блоків. Форма збережена.",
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

      Floor(int var1, int var2, int var3, int var4, int var5, boolean[] var6) {
         this.y = var1;
         this.w = var2;
         this.l = var3;
         this.minX = var4;
         this.minZ = var5;
         this.cells = var6;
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

      Target(StudioDocument var1) {
         this.selected = var1.hasSelection;
         this.active = WorkshopFloorDecor.clamp(var1.activeLayer, var1.getHeight());
         this.minX = this.selected ? WorkshopFloorDecor.clamp(Math.min(var1.selMinX, var1.selMaxX), var1.getWidth()) : 0;
         this.maxX = this.selected ? WorkshopFloorDecor.clamp(Math.max(var1.selMinX, var1.selMaxX), var1.getWidth()) : var1.getWidth() - 1;
         this.minY = this.selected ? WorkshopFloorDecor.clamp(Math.min(var1.selMinY, var1.selMaxY), var1.getHeight()) : 0;
         this.maxY = this.selected ? WorkshopFloorDecor.clamp(Math.max(var1.selMinY, var1.selMaxY), var1.getHeight()) : var1.getHeight() - 1;
         this.minZ = this.selected ? WorkshopFloorDecor.clamp(Math.min(var1.selMinZ, var1.selMaxZ), var1.getLength()) : 0;
         this.maxZ = this.selected ? WorkshopFloorDecor.clamp(Math.max(var1.selMinZ, var1.selMaxZ), var1.getLength()) : var1.getLength() - 1;
      }
   }
}
