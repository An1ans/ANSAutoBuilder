package com.ans.aistudio.editor;

import com.ans.aistudio.ai.Architecture;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class AreaPlanner {
   public static final String[] STAGES = new String[]{
      "01 Камінь · табір",
      "02 Бронза · кузня",
      "03 Пара · котельня",
      "04 LV · електрика",
      "05 LV · сталь",
      "06 MV · нафта",
      "07 MV · хімія",
      "08 HV · чиста зона",
      "09 HV · Місяць",
      "10 EV · AE2",
      "11 EV · орбіта",
      "12 IV · збірка",
      "13 LuV · обробка",
      "14 ZPM · синтез",
      "15 UV · реактори",
      "16 UHV · фабрика",
      "17 UEV · матерія",
      "18 UIV · космос",
      "19 UMV · мегазавод",
      "20 UXV · фінал"
   };
   private static final String[] MAP = new String[]{
      "GF",
      "HF/GF",
      "HT/FG",
      "HH/GF",
      "GHF/FHT",
      "THH/HFF",
      "HTH/GHF",
      "HGH/FHF",
      "HDH/GFG",
      "HHH/HFH/FGF",
      "HDF/GHG/FDH",
      "HHGH/FFFF/HGHH",
      "THHT/HFFH/GHHG",
      "GHDG/HFFH/DHHG",
      "THHT/GFFG/HFFH/THHT",
      "HHGH/GFFH/HFFG/HGHH",
      "GHDG/HFFH/HFFH/GDHG",
      "DGGD/HFFH/GFFG/DHHD",
      "HHHH/HFFH/HFFH/HHHH",
      "HGTH/GFFG/GFFG/HDGH"
   };
   private static final int[] PITCH = new int[]{24, 24, 28, 32, 32, 36, 36, 40, 40, 40, 44, 44, 48, 48, 48, 52, 52, 56, 60, 64};

   private AreaPlanner() {
   }

   public static int clear(int var0) {
      return PITCH[var0] - 10;
   }

   public static int headroom(int var0) {
      return 6 + var0;
   }

   public static String info(int var0) {
      int var1 = clear(var0);
      return "Проліт " + var1 + "×" + headroom(var0) + "×" + var1 + "   /   " + STAGES[var0];
   }

   public static StudioDocument buildPlannedBase(int var0) {
      int var1 = PITCH[var0];
      int var2 = headroom(var0);
      String[] var3 = MAP[var0].split("/");
      int var4 = var1 * var3[0].length();
      int var5 = var1 * var3.length;
      Architecture var6 = new Architecture(
         "Campus_" + STAGES[var0].split(" · ")[0].replace(' ', '_'), var4, var2 + 7, var5, var0 < 2 ? 0 : (var0 < 5 ? 1 : (var0 < 9 ? 2 : (var0 < 13 ? 3 : 4)))
      );
      BlockEntry var7 = Architecture.block(var0 < 3 ? "cobblestone" : "stonebrick");
      var6.slab(0, 0, var4 - 1, var5 - 1, 0, var7);

      for (int var8 = 0; var8 < var3.length; var8++) {
         for (int var9 = 0; var9 < var3[var8].length(); var9++) {
            int var10 = var9 * var1;
            int var11 = var8 * var1;
            int var12 = var10 + var1 / 2;
            int var13 = var11 + var1 / 2;
            char var14 = var3[var8].charAt(var9);
            var6.slab(var10, var11, var10 + var1 - 1, var11 + var1 - 1, 3, var7);
            var6.slab(var10 + 3, var11 + 3, var10 + var1 - 4, var11 + var1 - 4, 3, var6.floor);

            for (int var15 = 0; var15 < var1; var15 += 4) {
               var6.d.setBlockRaw(var10 + var15, 3, var11 + 1, var6.accent);
               var6.d.setBlockRaw(var10 + 1, 3, var11 + var15, var6.accent);
            }

            for (int var18 : new int[]{var10 + 3, var10 + var1 - 4}) {
               for (int var22 : new int[]{var11 + 3, var11 + var1 - 4}) {
                  var6.box(var18, 1, var22, var18, 5, var22, var6.frame);
                  var6.d.setBlockRaw(var18, 6, var22, var0 < 3 ? var6.wall : var6.light);
               }
            }

            int var32 = var10 + 4;
            int var33 = var10 + var1 - 5;
            int var34 = var11 + 4;
            int var35 = var11 + var1 - 5;
            if (var14 != 'H' && var14 != 'G') {
               if (var14 == 'D') {
                  int var41 = var1 / 2 - 5;

                  for (int var48 = 0; var48 <= var2; var48++) {
                     int var56 = var41 * (var2 - var48 / 2) / var2;
                     var6.circle(var12, var13, var56, 4 + var48, var48 % 5 == 0 ? var6.frame : var6.glass, true);
                     if (var48 > 0) {
                        var6.circle(var12, var13, var41 * (var2 - (var48 - 1) / 2) / var2, 4 + var48, var6.glass, true);
                     }
                  }

                  var6.circle(var12, var13, var41 * (var2 - var2 / 2) / var2, 5 + var2, var6.frame, false);
                  var6.box(var12 - 2, 4, var13 - var41, var12 + 2, 8, var13 - var41 + 4, var6.air);
               } else if (var14 == 'T') {
                  int var40 = var1 / 5;

                  for (int var65 : new int[]{var12 - var40 - 1, var12 + var40 + 1}) {
                     for (int var67 = 4; var67 < var2 + 4; var67++) {
                        var6.circle(var65, var13, var40, var67, var67 % 5 == 0 ? var6.frame : var6.wall, true);
                     }

                     var6.circle(var65, var13, var40, var2 + 4, var6.accent, false);
                  }
               }
            } else {
               for (int var36 = 4; var36 <= 3 + var2; var36++) {
                  BlockEntry var42 = (var36 - 4) % 5 >= 2 ? var6.glass : var6.wall;
                  if (var14 == 'H') {
                     var6.slab(var32, var34, var33, var34, var36, var42);
                     var6.slab(var32, var35, var33, var35, var36, var42);
                     var6.slab(var32, var34, var32, var35, var36, var42);
                     var6.slab(var33, var34, var33, var35, var36, var42);
                  }

                  for (int var49 = 0; var49 < var1 - 8; var49 += 6) {
                     var6.d.setBlockRaw(var32 + var49, var36, var34, var6.frame);
                     var6.d.setBlockRaw(var32 + var49, var36, var35, var6.frame);
                     var6.d.setBlockRaw(var32, var36, var34 + var49, var6.frame);
                     var6.d.setBlockRaw(var33, var36, var34 + var49, var6.frame);
                  }
               }

               for (int var57 : new int[]{var32, var33}) {
                  for (int var26 : new int[]{var34, var35}) {
                     var6.box(var57, 4, var26, var57, var2 + 3, var26, var6.frame);
                  }
               }

               if (var14 == 'H') {
                  int var38 = var0 < 4 ? 1 : (var0 < 11 ? 2 : 4);

                  for (int var62 : new int[]{var34, var35}) {
                     var6.box(var12 - var38, 4, var62, var12 + var38, Math.min(4 + var38 * 2 + 1, var2 + 3), var62, var6.air);
                  }

                  for (int var63 : new int[]{var32, var33}) {
                     var6.box(var63, 4, var13 - var38, var63, Math.min(var2 + 3, 8), var13 + var38, var6.air);
                  }
               }

               for (int var39 = var32; var39 <= var33; var39++) {
                  int var46 = Math.min(2, Math.min(var39 - var32, var33 - var39) / 3);
                  if (var14 == 'G') {
                     var46 = 0;
                  }

                  var6.slab(var39, var34, var39, var35, var2 + 4 + var46, var39 % 7 == 0 ? var6.glass : var6.frame);
                  if (var46 > 0) {
                     for (int var66 : new int[]{var34, var35}) {
                        var6.box(var39, var2 + 4, var66, var39, var2 + 3 + var46, var66, var6.accent);
                     }
                  }

                  if (var0 >= 3 && var39 % 7 == 2) {
                     for (int var54 = var34 + 3; var54 < var35; var54 += 7) {
                        var6.d.setBlockRaw(var39, var2 + 4 + var46, var54, var6.light);
                     }
                  }
               }
            }
         }
      }

      for (int var27 = 0; var27 < var3.length; var27++) {
         for (int var28 = 0; var28 < var3[var27].length(); var28++) {
            if (var3[var27].charAt(var28) == 'F') {
               int var29 = var28 * var1;
               int var30 = var27 * var1;
               var6.box(var29 + 2, 4, var30 + 2, var29 + var1 - 3, 6, var30 + var1 - 3, var6.air);
               var6.slab(var29 + 2, var30 + 2, var29 + var1 - 3, var30 + var1 - 3, 3, var6.floor);
               if (var28 > 0 && var3[var27].charAt(var28 - 1) == 'F') {
                  var6.slab(var29 - 2, var30 + 2, var29 + 1, var30 + var1 - 3, 3, var6.floor);
               }

               if (var27 > 0 && var3[var27 - 1].charAt(var28) == 'F') {
                  var6.slab(var29 + 2, var30 - 2, var29 + var1 - 3, var30 + 1, 3, var6.floor);
               }
            }
         }
      }

      return var6.d;
   }
}
