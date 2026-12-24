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

   public static int clear(int index) {
      return PITCH[index] - 10;
   }

   public static int headroom(int index) {
      return 6 + index;
   }

   public static String info(int index) {
      int clear2 = clear(index);
      return "Проліт " + clear2 + "×" + headroom(index) + "×" + clear2 + "   /   " + STAGES[index];
   }

   public static StudioDocument buildPlannedBase(int index) {
      int index2 = PITCH[index];
      int headroom2 = headroom(index);
      String[] split2 = MAP[index].split("/");
      int index3 = index2 * split2[0].length();
      int index4 = index2 * split2.length;
      Architecture architecture = new Architecture(
         "Campus_" + STAGES[index].split(" · ")[0].replace(' ', '_'), index3, headroom2 + 7, index4, index < 2 ? 0 : (index < 5 ? 1 : (index < 9 ? 2 : (index < 13 ? 3 : 4)))
      );
      BlockEntry block2 = Architecture.block(index < 3 ? "cobblestone" : "stonebrick");
      architecture.slab(0, 0, index3 - 1, index4 - 1, 0, block2);

      for (int index5 = 0; index5 < split2.length; index5++) {
         for (int index6 = 0; index6 < split2[index5].length(); index6++) {
            int index7 = index6 * index2;
            int index8 = index5 * index2;
            int index9 = index7 + index2 / 2;
            int index10 = index8 + index2 / 2;
            char charAt2 = split2[index5].charAt(index6);
            architecture.slab(index7, index8, index7 + index2 - 1, index8 + index2 - 1, 3, block2);
            architecture.slab(index7 + 3, index8 + 3, index7 + index2 - 4, index8 + index2 - 4, 3, architecture.floor);

            for (int index11 = 0; index11 < index2; index11 += 4) {
               architecture.d.setBlockRaw(index7 + index11, 3, index8 + 1, architecture.accent);
               architecture.d.setBlockRaw(index7 + 1, 3, index8 + index11, architecture.accent);
            }

            for (int index12 : new int[]{index7 + 3, index7 + index2 - 4}) {
               for (int index13 : new int[]{index8 + 3, index8 + index2 - 4}) {
                  architecture.box(index12, 1, index13, index12, 5, index13, architecture.frame);
                  architecture.d.setBlockRaw(index12, 6, index13, index < 3 ? architecture.wall : architecture.light);
               }
            }

            int index19 = index7 + 4;
            int index20 = index7 + index2 - 5;
            int index21 = index8 + 4;
            int index22 = index8 + index2 - 5;
            if (charAt2 != 'H' && charAt2 != 'G') {
               if (charAt2 == 'D') {
                  int index27 = index2 / 2 - 5;

                  for (int index28 = 0; index28 <= headroom2; index28++) {
                     int index31 = index27 * (headroom2 - index28 / 2) / headroom2;
                     architecture.circle(index9, index10, index31, 4 + index28, index28 % 5 == 0 ? architecture.frame : architecture.glass, true);
                     if (index28 > 0) {
                        architecture.circle(index9, index10, index27 * (headroom2 - (index28 - 1) / 2) / headroom2, 4 + index28, architecture.glass, true);
                     }
                  }

                  architecture.circle(index9, index10, index27 * (headroom2 - headroom2 / 2) / headroom2, 5 + headroom2, architecture.frame, false);
                  architecture.box(index9 - 2, 4, index10 - index27, index9 + 2, 8, index10 - index27 + 4, architecture.air);
               } else if (charAt2 == 'T') {
                  int index26 = index2 / 5;

                  for (int index35 : new int[]{index9 - index26 - 1, index9 + index26 + 1}) {
                     for (int index37 = 4; index37 < headroom2 + 4; index37++) {
                        architecture.circle(index35, index10, index26, index37, index37 % 5 == 0 ? architecture.frame : architecture.wall, true);
                     }

                     architecture.circle(index35, index10, index26, headroom2 + 4, architecture.accent, false);
                  }
               }
            } else {
               for (int index23 = 4; index23 <= 3 + headroom2; index23++) {
                  BlockEntry blockEntry = (index23 - 4) % 5 >= 2 ? architecture.glass : architecture.wall;
                  if (charAt2 == 'H') {
                     architecture.slab(index19, index21, index20, index21, index23, blockEntry);
                     architecture.slab(index19, index22, index20, index22, index23, blockEntry);
                     architecture.slab(index19, index21, index19, index22, index23, blockEntry);
                     architecture.slab(index20, index21, index20, index22, index23, blockEntry);
                  }

                  for (int index29 = 0; index29 < index2 - 8; index29 += 6) {
                     architecture.d.setBlockRaw(index19 + index29, index23, index21, architecture.frame);
                     architecture.d.setBlockRaw(index19 + index29, index23, index22, architecture.frame);
                     architecture.d.setBlockRaw(index19, index23, index21 + index29, architecture.frame);
                     architecture.d.setBlockRaw(index20, index23, index21 + index29, architecture.frame);
                  }
               }

               for (int index32 : new int[]{index19, index20}) {
                  for (int index14 : new int[]{index21, index22}) {
                     architecture.box(index32, 4, index14, index32, headroom2 + 3, index14, architecture.frame);
                  }
               }

               if (charAt2 == 'H') {
                  int index24 = index < 4 ? 1 : (index < 11 ? 2 : 4);

                  for (int index33 : new int[]{index21, index22}) {
                     architecture.box(index9 - index24, 4, index33, index9 + index24, Math.min(4 + index24 * 2 + 1, headroom2 + 3), index33, architecture.air);
                  }

                  for (int index34 : new int[]{index19, index20}) {
                     architecture.box(index34, 4, index10 - index24, index34, Math.min(headroom2 + 3, 8), index10 + index24, architecture.air);
                  }
               }

               for (int index25 = index19; index25 <= index20; index25++) {
                  int min2 = Math.min(2, Math.min(index25 - index19, index20 - index25) / 3);
                  if (charAt2 == 'G') {
                     min2 = 0;
                  }

                  architecture.slab(index25, index21, index25, index22, headroom2 + 4 + min2, index25 % 7 == 0 ? architecture.glass : architecture.frame);
                  if (min2 > 0) {
                     for (int index36 : new int[]{index21, index22}) {
                        architecture.box(index25, headroom2 + 4, index36, index25, headroom2 + 3 + min2, index36, architecture.accent);
                     }
                  }

                  if (index >= 3 && index25 % 7 == 2) {
                     for (int index30 = index21 + 3; index30 < index22; index30 += 7) {
                        architecture.d.setBlockRaw(index25, headroom2 + 4 + min2, index30, architecture.light);
                     }
                  }
               }
            }
         }
      }

      for (int index15 = 0; index15 < split2.length; index15++) {
         for (int index16 = 0; index16 < split2[index15].length(); index16++) {
            if (split2[index15].charAt(index16) == 'F') {
               int index17 = index16 * index2;
               int index18 = index15 * index2;
               architecture.box(index17 + 2, 4, index18 + 2, index17 + index2 - 3, 6, index18 + index2 - 3, architecture.air);
               architecture.slab(index17 + 2, index18 + 2, index17 + index2 - 3, index18 + index2 - 3, 3, architecture.floor);
               if (index16 > 0 && split2[index15].charAt(index16 - 1) == 'F') {
                  architecture.slab(index17 - 2, index18 + 2, index17 + 1, index18 + index2 - 3, 3, architecture.floor);
               }

               if (index15 > 0 && split2[index15 - 1].charAt(index16) == 'F') {
                  architecture.slab(index17 + 2, index18 - 2, index17 + index2 - 3, index18 + 1, 3, architecture.floor);
               }
            }
         }
      }

      return architecture.d;
   }
}
