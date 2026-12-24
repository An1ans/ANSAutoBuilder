package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;

public final class MegaBaseArchitect {
   public static final String[] LAYOUTS = new String[]{"Внутрішній двір", "Хрест", "Дві магістралі", "Каскад", "Квартали", "Центральний хаб"};
   public static final String[] PALETTES = new String[]{"Індустріальний", "Світла лабораторія", "GT casing (якщо є)"};
   public static final byte EMPTY = 0;
   public static final byte HALL = 1;
   public static final byte TOWER = 2;
   public static final byte EXPANSION = 3;

   private MegaBaseArchitect() {
   }

   private static void limits(MegaBaseArchitect.Params params) {
      if (params == null
         || params.cellsX < 3
         || params.cellsX > 7
         || params.cellsZ < 3
         || params.cellsZ > 7
         || params.bay < 13
         || params.bay > 31
         || params.bay % 2 == 0
         || params.floors < 1
         || params.floors > 8
         || params.storey < 5
         || params.storey > 12
         || params.basements < 0
         || params.basements > 3
         || params.towerFloors < 0
         || params.towerFloors > 4
         || params.expansion < 0
         || params.expansion > 2
         || params.layout < 0
         || params.layout >= LAYOUTS.length
         || params.palette < 0
         || params.palette >= PALETTES.length) {
         throw new IllegalArgumentException("Сітка 3–7; проліт непарний 13–31; поверхи 1–8; висота 5–12; підземні 0–3; башти 0–4; резерв 0–2");
      }
   }

   public static MegaBaseArchitect.Plan plan(MegaBaseArchitect.Params params) {
      limits(params);
      int index = params.cellsX / 2;
      int index2 = params.cellsZ / 2;
      byte[][] byteArray = new byte[params.cellsX + params.expansion][params.cellsZ];
      int index3 = 0;
      int index4 = 0;
      int index5 = 0;

      for (int index6 = 0; index6 < params.cellsX; index6++) {
         for (int index7 = 0; index7 < params.cellsZ; index7++) {
            boolean flag;
            switch (params.layout) {
               case 0:
                  flag = index6 == 0 || index7 == 0 || index6 == params.cellsX - 1 || index7 == params.cellsZ - 1;
                  break;
               case 1:
                  flag = index6 == index || index7 == index2;
                  break;
               case 2:
                  flag = index6 == 0 || index6 == params.cellsX - 1 || index7 == index2;
                  break;
               case 3:
                  flag = index6 + index7 <= index + index2 || index6 == index || index7 == index2;
                  break;
               case 4:
                  flag = true;
                  break;
               default:
                  flag = Math.abs(index6 - index) <= 1 && Math.abs(index7 - index2) <= 1 || index6 == index || index7 == index2;
            }

            if (flag) {
               boolean flag2 = params.towerFloors > 0
                  && (
                     params.layout == 0
                        ? (index6 == 0 || index6 == params.cellsX - 1) && (index7 == 0 || index7 == params.cellsZ - 1)
                        : (
                           params.layout == 1
                              ? index6 == index && index7 == index2
                              : (
                                 params.layout == 2
                                    ? index7 == index2 && (index6 == 0 || index6 == params.cellsX - 1)
                                    : (params.layout == 3 ? index6 == 0 && index7 == 0 : (params.layout == 4 ? (index6 + index7) % 3 == 0 : index6 == index && index7 == index2))
                              )
                        )
                  );
               byteArray[index6][index7] = (byte)(flag2 ? 2 : 1);
               if (flag2) {
                  index4++;
               } else {
                  index3++;
               }
            }
         }
      }

      for (int cellsX2 = params.cellsX; cellsX2 < byteArray.length; cellsX2++) {
         for (int index9 = 0; index9 < params.cellsZ; index9++) {
            byteArray[cellsX2][index9] = 3;
            index5++;
         }
      }

      int index8 = params.bay + 5;
      int index10 = byteArray.length * index8 - 5;
      int index11 = params.cellsZ * index8 - 5;
      int index12 = (params.basements + params.floors + (index4 > 0 ? params.towerFloors : 0)) * params.storey + 3;
      if (Math.max(index10, Math.max(index12, index11)) <= 512 && (long)index10 * index12 * index11 <= 2097152L) {
         return new MegaBaseArchitect.Plan(params, byteArray, index3, index4, index5, index10, index12, index11);
      } else {
         throw new IllegalArgumentException("Завелика база: " + index10 + "×" + index12 + "×" + index11 + " (ліміт " + 2097152 + " вокселів)");
      }
   }

   private static BlockEntry block(String text) {
      return BlockEntry.parse("minecraft:" + text);
   }

   private static BlockEntry exact(String text) {
      if (text != null && text.trim().length() != 0) {
         text = text.trim();
         if (text.length() > 160) {
            return null;
         } else {
            if (!text.contains(":")) {
               text = "minecraft:" + text;
            } else if (text.matches("[A-Za-z0-9_]+:[0-9]{1,2}")) {
               text = "minecraft:" + text;
            }

            if (text.matches(".*:0$")) {
               text = text.substring(0, text.length() - 2);
            }

            BlockEntry parse2 = BlockEntry.parse(text);
            return parse2 != null && !parse2.isAir() && parse2.getSpec().equals(text) ? parse2 : null;
         }
      } else {
         return null;
      }
   }

   private static boolean room(byte value) {
      return value == 1 || value == 2;
   }

   private static boolean roomAt(MegaBaseArchitect.Plan plan2, int index, int index2) {
      return index >= 0 && index2 >= 0 && index < plan2.cells.length && index2 < plan2.cells[index].length && room(plan2.cells[index][index2]);
   }

   private static int levels(MegaBaseArchitect.Params params, MegaBaseArchitect.Plan plan2, int index, int index2) {
      return !roomAt(plan2, index, index2) ? 0 : params.floors + (plan2.cells[index][index2] == 2 ? params.towerFloors : 0);
   }

   private static void set(StudioDocument studioDocument, int index, int index2, int index3, BlockEntry blockEntry) {
      if (studioDocument.inBounds(index, index2, index3)) {
         studioDocument.setBlockRaw(index, index2, index3, blockEntry);
      }
   }

   private static void box(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, int index6, BlockEntry blockEntry) {
      if (index <= index4 && index2 <= index5 && index3 <= index6) {
         for (int max2 = Math.max(0, index2); max2 <= Math.min(index5, studioDocument.getHeight() - 1); max2++) {
            for (int max3 = Math.max(0, index); max3 <= Math.min(index4, studioDocument.getWidth() - 1); max3++) {
               for (int max4 = Math.max(0, index3); max4 <= Math.min(index6, studioDocument.getLength() - 1); max4++) {
                  studioDocument.setBlockRaw(max3, max2, max4, blockEntry);
               }
            }
         }
      }
   }

   public static StudioDocument build(MegaBaseArchitect.Params params) {
      MegaBaseArchitect.Plan plan2 = plan(params);
      MegaBaseArchitect.Palette palette2 = new MegaBaseArchitect.Palette(params);
      int pitch2 = plan2.pitch;
      int bay2 = params.bay;
      int ground2 = plan2.ground;
      int storey2 = params.storey;
      StudioDocument studioDocument = new StudioDocument("Mega_Base_" + params.layout, plan2.width, plan2.height, plan2.length);
      box(studioDocument, 0, ground2, 0, plan2.width - 1, ground2, plan2.length - 1, palette2.floor);

      for (int index = 0; index < plan2.cells.length; index++) {
         for (int index2 = 0; index2 < params.cellsZ; index2++) {
            byte value = plan2.cells[index][index2];
            int index3 = index * pitch2;
            int index4 = index2 * pitch2;
            int index5 = index3 + bay2 - 1;
            int index6 = index4 + bay2 - 1;
            if (value == 3) {
               for (int index19 = 0; index19 < bay2; index19++) {
                  set(studioDocument, index3 + index19, ground2, index4, palette2.accent);
                  set(studioDocument, index3 + index19, ground2, index6, palette2.accent);
                  set(studioDocument, index3, ground2, index4 + index19, palette2.accent);
                  set(studioDocument, index5, ground2, index4 + index19, palette2.accent);
               }

               for (int index9 : new int[]{index3 + 1, index5 - 1}) {
                  for (int index10 : new int[]{index4 + 1, index6 - 1}) {
                     set(studioDocument, index9, ground2 + 1, index10, palette2.light);
                  }
               }
            } else if (room(value)) {
               int levels2 = levels(params, plan2, index, index2);

               for (int index7 = -params.basements; index7 < levels2; index7++) {
                  int index8 = ground2 + index7 * storey2;
                  chamber(studioDocument, index3, index4, bay2, index8, storey2, palette2, index7 >= 0);
                  if (index7 == 0) {
                     doorX(studioDocument, index3, index4, bay2, index8);
                     doorX(studioDocument, index5, index4, bay2, index8);
                     doorZ(studioDocument, index3, index4, bay2, index8);
                     doorZ(studioDocument, index3, index6, bay2, index8);
                  }

                  if (index7 > 0) {
                     if (levels(params, plan2, index + 1, index2) > index7) {
                        doorX(studioDocument, index5, index4, bay2, index8);
                     }

                     if (levels(params, plan2, index - 1, index2) > index7) {
                        doorX(studioDocument, index3, index4, bay2, index8);
                     }

                     if (levels(params, plan2, index, index2 + 1) > index7) {
                        doorZ(studioDocument, index3, index6, bay2, index8);
                     }

                     if (levels(params, plan2, index, index2 - 1) > index7) {
                        doorZ(studioDocument, index3, index4, bay2, index8);
                     }
                  }

                  if (index7 < 0 && params.tunnels) {
                     if (roomAt(plan2, index + 1, index2)) {
                        doorX(studioDocument, index5, index4, bay2, index8);
                     }

                     if (roomAt(plan2, index - 1, index2)) {
                        doorX(studioDocument, index3, index4, bay2, index8);
                     }

                     if (roomAt(plan2, index, index2 + 1)) {
                        doorZ(studioDocument, index3, index6, bay2, index8);
                     }

                     if (roomAt(plan2, index, index2 - 1)) {
                        doorZ(studioDocument, index3, index4, bay2, index8);
                     }
                  }
               }

               int index21 = ground2 + levels2 * storey2;

               for (int index22 = 0; index22 < bay2; index22 += 2) {
                  set(studioDocument, index3 + index22, index21 + 1, index4, palette2.frame);
                  set(studioDocument, index3 + index22, index21 + 1, index6, palette2.frame);
                  set(studioDocument, index3, index21 + 1, index4 + index22, palette2.frame);
                  set(studioDocument, index5, index21 + 1, index4 + index22, palette2.frame);
               }

               if (value == 2) {
                  int index23 = bay2 / 2;
                  box(studioDocument, index3 + index23 - 1, index21 + 1, index4 + index23 - 1, index3 + index23 + 1, index21 + 2, index4 + index23 + 1, palette2.glass);
                  set(studioDocument, index3 + index23, index21 + 2, index4 + index23, palette2.light);
               }

               for (int index24 = -params.basements; index24 < levels2 - 1; index24++) {
                  stair(studioDocument, index3, index4, bay2, ground2 + index24 * storey2, storey2, palette2);
               }
            }
         }
      }

      for (int index12 = 0; index12 < plan2.cells.length; index12++) {
         for (int index13 = 0; index13 < params.cellsZ; index13++) {
            if (roomAt(plan2, index12, index13)) {
               for (int index14 = 0; index14 < 2; index14++) {
                  int index15 = index12 + (index14 == 0 ? 1 : 0);
                  int index16 = index13 + (index14 == 1 ? 1 : 0);
                  if (roomAt(plan2, index15, index16)) {
                     int index17 = index12 * pitch2;
                     int index18 = index13 * pitch2;
                     int index20 = bay2 / 2;
                     int min2 = Math.min(levels(params, plan2, index12, index13), levels(params, plan2, index15, index16));

                     for (int index25 = params.tunnels ? -params.basements : 0; index25 < min2; index25++) {
                        int index26 = ground2 + index25 * storey2;

                        for (int index27 = bay2; index27 < pitch2; index27++) {
                           for (int index28 = -2; index28 <= 2; index28++) {
                              int index29 = index17 + (index14 == 0 ? index27 : index20 + index28);
                              int index30 = index18 + (index14 == 0 ? index20 + index28 : index27);
                              set(studioDocument, index29, index26, index30, palette2.floor);
                              if (index25 != 0) {
                                 set(studioDocument, index29, index26 + 4, index30, index25 < 0 ? palette2.wall : palette2.glass);
                                 if (Math.abs(index28) == 2) {
                                    for (int index11 = 1; index11 <= 3; index11++) {
                                       set(studioDocument, index29, index26 + index11, index30, index25 < 0 ? palette2.wall : palette2.glass);
                                    }
                                 }

                                 if (index28 == 0 && index27 == bay2 + 2) {
                                    set(studioDocument, index29, index26 + 4, index30, palette2.light);
                                 }
                              } else if (Math.abs(index28) == 2) {
                                 set(studioDocument, index29, index26, index30, palette2.accent);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return studioDocument;
   }

   private static void chamber(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, MegaBaseArchitect.Palette palette2, boolean flag) {
      int index6 = index + index3 - 1;
      int index7 = index2 + index3 - 1;
      box(studioDocument, index, index4, index2, index6, index4, index7, palette2.floor);
      box(studioDocument, index, index4 + index5, index2, index6, index4 + index5, index7, palette2.floor);

      for (int index8 = 1; index8 < index5; index8++) {
         for (int index9 = 0; index9 < index3; index9++) {
            BlockEntry blockEntry = index9 % 6 != 0 && index9 != index3 - 1 && index8 != index5 - 1
               ? (flag && index8 >= 2 && index8 < index5 - 1 ? palette2.glass : palette2.wall)
               : palette2.frame;
            set(studioDocument, index + index9, index4 + index8, index2, blockEntry);
            set(studioDocument, index + index9, index4 + index8, index7, blockEntry);
            set(studioDocument, index, index4 + index8, index2 + index9, blockEntry);
            set(studioDocument, index6, index4 + index8, index2 + index9, blockEntry);
         }
      }

      for (int index10 = index + 3; index10 < index6 - 1; index10 += 7) {
         set(studioDocument, index10, index4 + index5 - 1, index2, palette2.light);
         set(studioDocument, index10, index4 + index5 - 1, index7, palette2.light);
      }

      for (int index11 = index2 + 3; index11 < index7 - 1; index11 += 7) {
         set(studioDocument, index, index4 + index5 - 1, index11, palette2.light);
         set(studioDocument, index6, index4 + index5 - 1, index11, palette2.light);
      }
   }

   private static void doorX(StudioDocument studioDocument, int index, int index2, int index3, int index4) {
      int index5 = index2 + index3 / 2;
      box(studioDocument, index, index4 + 1, index5 - 1, index, index4 + 3, index5 + 1, BlockEntry.AIR);
   }

   private static void doorZ(StudioDocument studioDocument, int index, int index2, int index3, int index4) {
      int index5 = index + index3 / 2;
      box(studioDocument, index5 - 1, index4 + 1, index2, index5 + 1, index4 + 3, index2, BlockEntry.AIR);
   }

   private static void stair(StudioDocument studioDocument, int index, int index2, int index3, int index4, int index5, MegaBaseArchitect.Palette palette2) {
      int index6 = (index5 + 1) / 2;

      for (int index7 = 0; index7 < index5; index7++) {
         int index8 = index + 2 + (index7 < index6 ? index7 : index5 - 1 - index7);
         int index9 = index2 + (index7 < index6 ? 2 : 4);
         int index10 = index4 + index7 + 1;
         BlockEntry block2 = block(index7 < index6 ? "stone_brick_stairs" : "stone_brick_stairs:1");

         for (int index11 = index9; index11 <= index9 + 1; index11++) {
            for (int index12 = 1; index12 <= 3; index12++) {
               set(studioDocument, index8, index10 + index12, index11, BlockEntry.AIR);
            }

            set(studioDocument, index8, index10, index11, block2);
         }

         if (index7 == index6 - 1) {
            set(studioDocument, index8, index10, index9 + 2, palette2.frame);

            for (int index13 = 1; index13 <= 3; index13++) {
               set(studioDocument, index8, index10 + index13, index9 + 2, BlockEntry.AIR);
            }
         }
      }
   }

   private static final class Palette {
      final BlockEntry wall;
      final BlockEntry frame;
      final BlockEntry floor;
      final BlockEntry accent;
      final BlockEntry glass;
      final BlockEntry light;

      Palette(MegaBaseArchitect.Params params) {
         BlockEntry exact2 = MegaBaseArchitect.exact("gregtech:gt.blockcasings");
         BlockEntry exact3 = MegaBaseArchitect.exact(params.wall);
         if (params.wall != null && !params.wall.trim().isEmpty() && exact3 == null) {
            throw new IllegalArgumentException("Блок стіни не знайдено");
         } else {
            this.wall = exact3 != null
               ? exact3
               : (
                  params.palette == 1
                     ? MegaBaseArchitect.block("quartz_block")
                     : (params.palette == 2 && exact2 != null ? exact2 : MegaBaseArchitect.block("stonebrick"))
               );
            this.frame = MegaBaseArchitect.block(params.palette == 1 ? "stained_hardened_clay:7" : "iron_block");
            this.floor = MegaBaseArchitect.block(params.palette == 1 ? "quartz_block:1" : "stonebrick");
            this.accent = MegaBaseArchitect.block(params.palette == 1 ? "stained_hardened_clay:3" : "stained_hardened_clay:4");
            this.glass = MegaBaseArchitect.block("glass");
            this.light = MegaBaseArchitect.block("glowstone");
         }
      }
   }

   public static final class Params {
      public int cellsX = 3;
      public int cellsZ = 3;
      public int bay = 19;
      public int floors = 2;
      public int storey = 7;
      public int basements = 1;
      public int towerFloors = 1;
      public int expansion = 1;
      public int layout = 0;
      public int palette = 0;
      public boolean tunnels = true;
      public String wall = "";
   }

   public static final class Plan {
      public final int width;
      public final int length;
      public final int height;
      public final int ground;
      public final int pitch;
      public final int bay;
      public final byte[][] cells;
      public final int halls;
      public final int towers;
      public final int reserved;

      private Plan(MegaBaseArchitect.Params params, byte[][] byteArray, int index, int index2, int index3, int index4, int index5, int index6) {
         this.cells = byteArray;
         this.halls = index;
         this.towers = index2;
         this.reserved = index3;
         this.width = index4;
         this.height = index5;
         this.length = index6;
         this.ground = params.basements * params.storey;
         this.pitch = params.bay + 5;
         this.bay = params.bay;
      }
   }
}
