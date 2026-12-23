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

   private static void limits(MegaBaseArchitect.Params var0) {
      if (var0 == null
         || var0.cellsX < 3
         || var0.cellsX > 7
         || var0.cellsZ < 3
         || var0.cellsZ > 7
         || var0.bay < 13
         || var0.bay > 31
         || var0.bay % 2 == 0
         || var0.floors < 1
         || var0.floors > 8
         || var0.storey < 5
         || var0.storey > 12
         || var0.basements < 0
         || var0.basements > 3
         || var0.towerFloors < 0
         || var0.towerFloors > 4
         || var0.expansion < 0
         || var0.expansion > 2
         || var0.layout < 0
         || var0.layout >= LAYOUTS.length
         || var0.palette < 0
         || var0.palette >= PALETTES.length) {
         throw new IllegalArgumentException("Сітка 3–7; проліт непарний 13–31; поверхи 1–8; висота 5–12; підземні 0–3; башти 0–4; резерв 0–2");
      }
   }

   public static MegaBaseArchitect.Plan plan(MegaBaseArchitect.Params var0) {
      limits(var0);
      int var1 = var0.cellsX / 2;
      int var2 = var0.cellsZ / 2;
      byte[][] var3 = new byte[var0.cellsX + var0.expansion][var0.cellsZ];
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;

      for (int var7 = 0; var7 < var0.cellsX; var7++) {
         for (int var8 = 0; var8 < var0.cellsZ; var8++) {
            boolean var9;
            switch (var0.layout) {
               case 0:
                  var9 = var7 == 0 || var8 == 0 || var7 == var0.cellsX - 1 || var8 == var0.cellsZ - 1;
                  break;
               case 1:
                  var9 = var7 == var1 || var8 == var2;
                  break;
               case 2:
                  var9 = var7 == 0 || var7 == var0.cellsX - 1 || var8 == var2;
                  break;
               case 3:
                  var9 = var7 + var8 <= var1 + var2 || var7 == var1 || var8 == var2;
                  break;
               case 4:
                  var9 = true;
                  break;
               default:
                  var9 = Math.abs(var7 - var1) <= 1 && Math.abs(var8 - var2) <= 1 || var7 == var1 || var8 == var2;
            }

            if (var9) {
               boolean var10 = var0.towerFloors > 0
                  && (
                     var0.layout == 0
                        ? (var7 == 0 || var7 == var0.cellsX - 1) && (var8 == 0 || var8 == var0.cellsZ - 1)
                        : (
                           var0.layout == 1
                              ? var7 == var1 && var8 == var2
                              : (
                                 var0.layout == 2
                                    ? var8 == var2 && (var7 == 0 || var7 == var0.cellsX - 1)
                                    : (var0.layout == 3 ? var7 == 0 && var8 == 0 : (var0.layout == 4 ? (var7 + var8) % 3 == 0 : var7 == var1 && var8 == var2))
                              )
                        )
                  );
               var3[var7][var8] = (byte)(var10 ? 2 : 1);
               if (var10) {
                  var5++;
               } else {
                  var4++;
               }
            }
         }
      }

      for (int var11 = var0.cellsX; var11 < var3.length; var11++) {
         for (int var13 = 0; var13 < var0.cellsZ; var13++) {
            var3[var11][var13] = 3;
            var6++;
         }
      }

      int var12 = var0.bay + 5;
      int var14 = var3.length * var12 - 5;
      int var15 = var0.cellsZ * var12 - 5;
      int var16 = (var0.basements + var0.floors + (var5 > 0 ? var0.towerFloors : 0)) * var0.storey + 3;
      if (Math.max(var14, Math.max(var16, var15)) <= 512 && (long)var14 * var16 * var15 <= 2097152L) {
         return new MegaBaseArchitect.Plan(var0, var3, var4, var5, var6, var14, var16, var15);
      } else {
         throw new IllegalArgumentException("Завелика база: " + var14 + "×" + var16 + "×" + var15 + " (ліміт " + 2097152 + " вокселів)");
      }
   }

   private static BlockEntry block(String var0) {
      return BlockEntry.parse("minecraft:" + var0);
   }

   private static BlockEntry exact(String var0) {
      if (var0 != null && var0.trim().length() != 0) {
         var0 = var0.trim();
         if (var0.length() > 160) {
            return null;
         } else {
            if (!var0.contains(":")) {
               var0 = "minecraft:" + var0;
            } else if (var0.matches("[A-Za-z0-9_]+:[0-9]{1,2}")) {
               var0 = "minecraft:" + var0;
            }

            if (var0.matches(".*:0$")) {
               var0 = var0.substring(0, var0.length() - 2);
            }

            BlockEntry var1 = BlockEntry.parse(var0);
            return var1 != null && !var1.isAir() && var1.getSpec().equals(var0) ? var1 : null;
         }
      } else {
         return null;
      }
   }

   private static boolean room(byte var0) {
      return var0 == 1 || var0 == 2;
   }

   private static boolean roomAt(MegaBaseArchitect.Plan var0, int var1, int var2) {
      return var1 >= 0 && var2 >= 0 && var1 < var0.cells.length && var2 < var0.cells[var1].length && room(var0.cells[var1][var2]);
   }

   private static int levels(MegaBaseArchitect.Params var0, MegaBaseArchitect.Plan var1, int var2, int var3) {
      return !roomAt(var1, var2, var3) ? 0 : var0.floors + (var1.cells[var2][var3] == 2 ? var0.towerFloors : 0);
   }

   private static void set(StudioDocument var0, int var1, int var2, int var3, BlockEntry var4) {
      if (var0.inBounds(var1, var2, var3)) {
         var0.setBlockRaw(var1, var2, var3, var4);
      }
   }

   private static void box(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      if (var1 <= var4 && var2 <= var5 && var3 <= var6) {
         for (int var8 = Math.max(0, var2); var8 <= Math.min(var5, var0.getHeight() - 1); var8++) {
            for (int var9 = Math.max(0, var1); var9 <= Math.min(var4, var0.getWidth() - 1); var9++) {
               for (int var10 = Math.max(0, var3); var10 <= Math.min(var6, var0.getLength() - 1); var10++) {
                  var0.setBlockRaw(var9, var8, var10, var7);
               }
            }
         }
      }
   }

   public static StudioDocument build(MegaBaseArchitect.Params var0) {
      MegaBaseArchitect.Plan var1 = plan(var0);
      MegaBaseArchitect.Palette var2 = new MegaBaseArchitect.Palette(var0);
      int var3 = var1.pitch;
      int var4 = var0.bay;
      int var5 = var1.ground;
      int var6 = var0.storey;
      StudioDocument var7 = new StudioDocument("Mega_Base_" + var0.layout, var1.width, var1.height, var1.length);
      box(var7, 0, var5, 0, var1.width - 1, var5, var1.length - 1, var2.floor);

      for (int var8 = 0; var8 < var1.cells.length; var8++) {
         for (int var9 = 0; var9 < var0.cellsZ; var9++) {
            byte var10 = var1.cells[var8][var9];
            int var11 = var8 * var3;
            int var12 = var9 * var3;
            int var13 = var11 + var4 - 1;
            int var14 = var12 + var4 - 1;
            if (var10 == 3) {
               for (int var31 = 0; var31 < var4; var31++) {
                  set(var7, var11 + var31, var5, var12, var2.accent);
                  set(var7, var11 + var31, var5, var14, var2.accent);
                  set(var7, var11, var5, var12 + var31, var2.accent);
                  set(var7, var13, var5, var12 + var31, var2.accent);
               }

               for (int var18 : new int[]{var11 + 1, var13 - 1}) {
                  for (int var22 : new int[]{var12 + 1, var14 - 1}) {
                     set(var7, var18, var5 + 1, var22, var2.light);
                  }
               }
            } else if (room(var10)) {
               int var15 = levels(var0, var1, var8, var9);

               for (int var16 = -var0.basements; var16 < var15; var16++) {
                  int var17 = var5 + var16 * var6;
                  chamber(var7, var11, var12, var4, var17, var6, var2, var16 >= 0);
                  if (var16 == 0) {
                     doorX(var7, var11, var12, var4, var17);
                     doorX(var7, var13, var12, var4, var17);
                     doorZ(var7, var11, var12, var4, var17);
                     doorZ(var7, var11, var14, var4, var17);
                  }

                  if (var16 > 0) {
                     if (levels(var0, var1, var8 + 1, var9) > var16) {
                        doorX(var7, var13, var12, var4, var17);
                     }

                     if (levels(var0, var1, var8 - 1, var9) > var16) {
                        doorX(var7, var11, var12, var4, var17);
                     }

                     if (levels(var0, var1, var8, var9 + 1) > var16) {
                        doorZ(var7, var11, var14, var4, var17);
                     }

                     if (levels(var0, var1, var8, var9 - 1) > var16) {
                        doorZ(var7, var11, var12, var4, var17);
                     }
                  }

                  if (var16 < 0 && var0.tunnels) {
                     if (roomAt(var1, var8 + 1, var9)) {
                        doorX(var7, var13, var12, var4, var17);
                     }

                     if (roomAt(var1, var8 - 1, var9)) {
                        doorX(var7, var11, var12, var4, var17);
                     }

                     if (roomAt(var1, var8, var9 + 1)) {
                        doorZ(var7, var11, var14, var4, var17);
                     }

                     if (roomAt(var1, var8, var9 - 1)) {
                        doorZ(var7, var11, var12, var4, var17);
                     }
                  }
               }

               int var34 = var5 + var15 * var6;

               for (int var37 = 0; var37 < var4; var37 += 2) {
                  set(var7, var11 + var37, var34 + 1, var12, var2.frame);
                  set(var7, var11 + var37, var34 + 1, var14, var2.frame);
                  set(var7, var11, var34 + 1, var12 + var37, var2.frame);
                  set(var7, var13, var34 + 1, var12 + var37, var2.frame);
               }

               if (var10 == 2) {
                  int var38 = var4 / 2;
                  box(var7, var11 + var38 - 1, var34 + 1, var12 + var38 - 1, var11 + var38 + 1, var34 + 2, var12 + var38 + 1, var2.glass);
                  set(var7, var11 + var38, var34 + 2, var12 + var38, var2.light);
               }

               for (int var39 = -var0.basements; var39 < var15 - 1; var39++) {
                  stair(var7, var11, var12, var4, var5 + var39 * var6, var6, var2);
               }
            }
         }
      }

      for (int var24 = 0; var24 < var1.cells.length; var24++) {
         for (int var25 = 0; var25 < var0.cellsZ; var25++) {
            if (roomAt(var1, var24, var25)) {
               for (int var26 = 0; var26 < 2; var26++) {
                  int var27 = var24 + (var26 == 0 ? 1 : 0);
                  int var28 = var25 + (var26 == 1 ? 1 : 0);
                  if (roomAt(var1, var27, var28)) {
                     int var29 = var24 * var3;
                     int var30 = var25 * var3;
                     int var33 = var4 / 2;
                     int var36 = Math.min(levels(var0, var1, var24, var25), levels(var0, var1, var27, var28));

                     for (int var41 = var0.tunnels ? -var0.basements : 0; var41 < var36; var41++) {
                        int var42 = var5 + var41 * var6;

                        for (int var43 = var4; var43 < var3; var43++) {
                           for (int var44 = -2; var44 <= 2; var44++) {
                              int var45 = var29 + (var26 == 0 ? var43 : var33 + var44);
                              int var46 = var30 + (var26 == 0 ? var33 + var44 : var43);
                              set(var7, var45, var42, var46, var2.floor);
                              if (var41 != 0) {
                                 set(var7, var45, var42 + 4, var46, var41 < 0 ? var2.wall : var2.glass);
                                 if (Math.abs(var44) == 2) {
                                    for (int var23 = 1; var23 <= 3; var23++) {
                                       set(var7, var45, var42 + var23, var46, var41 < 0 ? var2.wall : var2.glass);
                                    }
                                 }

                                 if (var44 == 0 && var43 == var4 + 2) {
                                    set(var7, var45, var42 + 4, var46, var2.light);
                                 }
                              } else if (Math.abs(var44) == 2) {
                                 set(var7, var45, var42, var46, var2.accent);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var7;
   }

   private static void chamber(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, MegaBaseArchitect.Palette var6, boolean var7) {
      int var8 = var1 + var3 - 1;
      int var9 = var2 + var3 - 1;
      box(var0, var1, var4, var2, var8, var4, var9, var6.floor);
      box(var0, var1, var4 + var5, var2, var8, var4 + var5, var9, var6.floor);

      for (int var10 = 1; var10 < var5; var10++) {
         for (int var11 = 0; var11 < var3; var11++) {
            BlockEntry var12 = var11 % 6 != 0 && var11 != var3 - 1 && var10 != var5 - 1
               ? (var7 && var10 >= 2 && var10 < var5 - 1 ? var6.glass : var6.wall)
               : var6.frame;
            set(var0, var1 + var11, var4 + var10, var2, var12);
            set(var0, var1 + var11, var4 + var10, var9, var12);
            set(var0, var1, var4 + var10, var2 + var11, var12);
            set(var0, var8, var4 + var10, var2 + var11, var12);
         }
      }

      for (int var13 = var1 + 3; var13 < var8 - 1; var13 += 7) {
         set(var0, var13, var4 + var5 - 1, var2, var6.light);
         set(var0, var13, var4 + var5 - 1, var9, var6.light);
      }

      for (int var14 = var2 + 3; var14 < var9 - 1; var14 += 7) {
         set(var0, var1, var4 + var5 - 1, var14, var6.light);
         set(var0, var8, var4 + var5 - 1, var14, var6.light);
      }
   }

   private static void doorX(StudioDocument var0, int var1, int var2, int var3, int var4) {
      int var5 = var2 + var3 / 2;
      box(var0, var1, var4 + 1, var5 - 1, var1, var4 + 3, var5 + 1, BlockEntry.AIR);
   }

   private static void doorZ(StudioDocument var0, int var1, int var2, int var3, int var4) {
      int var5 = var1 + var3 / 2;
      box(var0, var5 - 1, var4 + 1, var2, var5 + 1, var4 + 3, var2, BlockEntry.AIR);
   }

   private static void stair(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, MegaBaseArchitect.Palette var6) {
      int var7 = (var5 + 1) / 2;

      for (int var8 = 0; var8 < var5; var8++) {
         int var9 = var1 + 2 + (var8 < var7 ? var8 : var5 - 1 - var8);
         int var10 = var2 + (var8 < var7 ? 2 : 4);
         int var11 = var4 + var8 + 1;
         BlockEntry var12 = block(var8 < var7 ? "stone_brick_stairs" : "stone_brick_stairs:1");

         for (int var13 = var10; var13 <= var10 + 1; var13++) {
            for (int var14 = 1; var14 <= 3; var14++) {
               set(var0, var9, var11 + var14, var13, BlockEntry.AIR);
            }

            set(var0, var9, var11, var13, var12);
         }

         if (var8 == var7 - 1) {
            set(var0, var9, var11, var10 + 2, var6.frame);

            for (int var15 = 1; var15 <= 3; var15++) {
               set(var0, var9, var11 + var15, var10 + 2, BlockEntry.AIR);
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

      Palette(MegaBaseArchitect.Params var1) {
         BlockEntry var2 = MegaBaseArchitect.exact("gregtech:gt.blockcasings");
         BlockEntry var3 = MegaBaseArchitect.exact(var1.wall);
         if (var1.wall != null && !var1.wall.trim().isEmpty() && var3 == null) {
            throw new IllegalArgumentException("Блок стіни не знайдено");
         } else {
            this.wall = var3 != null
               ? var3
               : (
                  var1.palette == 1
                     ? MegaBaseArchitect.block("quartz_block")
                     : (var1.palette == 2 && var2 != null ? var2 : MegaBaseArchitect.block("stonebrick"))
               );
            this.frame = MegaBaseArchitect.block(var1.palette == 1 ? "stained_hardened_clay:7" : "iron_block");
            this.floor = MegaBaseArchitect.block(var1.palette == 1 ? "quartz_block:1" : "stonebrick");
            this.accent = MegaBaseArchitect.block(var1.palette == 1 ? "stained_hardened_clay:3" : "stained_hardened_clay:4");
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

      private Plan(MegaBaseArchitect.Params var1, byte[][] var2, int var3, int var4, int var5, int var6, int var7, int var8) {
         this.cells = var2;
         this.halls = var3;
         this.towers = var4;
         this.reserved = var5;
         this.width = var6;
         this.height = var7;
         this.length = var8;
         this.ground = var1.basements * var1.storey;
         this.pitch = var1.bay + 5;
         this.bay = var1.bay;
      }
   }
}
