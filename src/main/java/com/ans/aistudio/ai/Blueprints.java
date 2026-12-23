package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;

final class Blueprints extends Architecture {
   private Blueprints(String var1, int var2) {
      super(var1, 55, 31, 51, var2);
      this.slab(1, 1, 53, 49, 0, this.floor);
   }

   static StudioDocument factory(int var0, int var1, boolean var2) {
      Blueprints var3 = new Blueprints("Factory_" + (var0 + 1) + "_x" + var1 + (var2 ? "_mega" : ""), new int[]{1, 2, 3, 2, 4}[var0 / 8]);
      var3.compose(var0);
      var3.d.cropToContent();
      float var4 = 0.75F + 0.25F * var1 + (var2 ? 0.25F : 0.0F);
      if (var4 != 1.0F) {
         var3.d.resizeScale(var4, var4, var4);
      }

      return var3.d;
   }

   static StudioDocument preset(int var0, String var1) {
      int[] var2 = new int[]{6, 5, 3, 0, 6, 0, 1, 5, 0, 3, 2, 3, 7, 1, 5, 0, 6, 5, 1, 2, 5, 3, 2, 3, 4, 3, 4, 4, 3, 7};
      Blueprints var3 = new Blueprints(var1, var2[var0]);
      var3.compose(40 + var0);
      var3.d.cropToContent();
      return var3.d;
   }

   private void compose(int var1) {
      switch (var1) {
         case 0:
            this.hall(4, 5, 38, 43, 12, 3);
            this.stack(46, 13, 26);
            this.stack(46, 35, 22);
            this.bridge(38, 22, 46, 25, 7);
            break;
         case 1:
            this.hall(3, 5, 23, 44, 9, 2);

            for (byte var60 = 8; var60 < 45; var60 += 9) {
               this.tank(36, var60, 4, 12);
            }

            this.stack(48, 27, 25);
            break;
         case 2:
            for (byte var59 = 3; var59 < 50; var59 += 17) {
               this.hall(var59, 4, var59 + 13, 46, 10, 1);
               this.box(var59 + 5, 1, 46, var59 + 8, 4, 46, this.air);
            }
            break;
         case 3:
            this.tank(27, 25, 10, 20);
            this.hall(2, 6, 14, 43, 8, 2);
            this.hall(40, 6, 52, 43, 8, 2);
            this.bridge(8, 24, 46, 26, 10);
            break;
         case 4:
            this.gantry(7, 8, 20, 23, 28);
            this.hall(28, 7, 51, 40, 8, 1);
            this.bridge(10, 15, 33, 18, 13);
            this.pond(5, 30, 22, 44);
            break;
         case 5:
            for (int var58 = 0; var58 < 3; var58++) {
               this.hall(4 + var58 * 16, 6 + var58 * 5, 18 + var58 * 16, 42 - var58 * 3, 16 - 4 * var58, 2);
            }
            break;
         case 6:
            for (byte var57 = 10; var57 <= 46; var57 += 18) {
               for (byte var83 = 20; var83 < 44; var83 += 16) {
                  this.tank(var57, var83, 7, 12);
               }
            }

            this.hall(8, 3, 46, 11, 6, 0);
            break;
         case 7:
            this.gantry(5, 6, 48, 40, 12);
            this.stack(13, 32, 21);
            this.stack(41, 32, 21);
            this.hall(19, 26, 35, 45, 7, 1);
            break;
         case 8:
            for (int var56 = 0; var56 < 4; var56++) {
               this.tank(8 + var56 * 13, 34, 5, 14 + var56 * 4);
            }

            this.hall(5, 4, 49, 21, 9, 0);
            this.bridge(5, 26, 49, 28, 7);
            break;
         case 9:
            this.hall(3, 4, 20, 45, 10, 3);
            this.hall(34, 4, 51, 45, 10, 3);
            this.tank(27, 23, 6, 17);
            break;
         case 10:
            for (byte var55 = 4; var55 < 32; var55 += 26) {
               for (byte var82 = 5; var82 < 33; var82 += 21) {
                  this.pond(var55, var82, var55 + 19, var82 + 16);
               }
            }

            this.gantry(24, 5, 29, 42, 8);
            break;
         case 11:
            this.tank(14, 28, 12, 11);
            this.tank(41, 28, 12, 11);
            this.hall(17, 3, 38, 12, 6, 0);
            break;
         case 12:
            this.tank(27, 25, 8, 24);

            for (int var54 = 0; var54 < 6; var54++) {
               this.tank(27 + (int)(17.0 * Math.cos(var54 * Math.PI / 3.0)), 25 + (int)(17.0 * Math.sin(var54 * Math.PI / 3.0)), 4, 9);
            }
            break;
         case 13:
            this.pond(4, 6, 29, 43);

            for (byte var53 = 7; var53 < 45; var53 += 9) {
               this.pond(33, var53, 49, var53 + 6);
            }

            this.bridge(3, 23, 50, 25, 4);
            break;
         case 14:
            this.dome(14, 23, 12, 12);
            this.dome(41, 23, 12, 12);
            this.bridge(10, 21, 44, 25, 5);
            this.hall(15, 38, 40, 46, 6, 0);
            break;
         case 15:
            this.hall(4, 5, 28, 44, 19, 2);

            for (byte var52 = 8; var52 < 44; var52 += 11) {
               this.stack(41, var52, 23);
            }
            break;
         case 16:
            this.hall(5, 6, 49, 22, 13, 3);
            this.hall(5, 27, 49, 43, 13, 3);
            this.stack(27, 24, 20);
            break;
         case 17:
            for (int var107 : new int[]{14, 41}) {
               for (int var117 = 1; var117 <= 27; var117++) {
                  this.circle(var107, 25, 7 + (var117 - 17) * (var117 - 17) / 60, var117, var117 % 8 == 0 ? this.accent : this.wall, true);
               }
            }
            break;
         case 18:
            for (byte var50 = 4; var50 < 36; var50 += 8) {
               for (int var80 = 0; var80 < 6; var80++) {
                  this.slab(5, var50 + var80, 48, var50 + var80, 2 + var80 / 2, block("stained_glass:11"));
                  if (var80 % 5 == 0) {
                     for (byte var95 = 5; var95 < 50; var95 += 11) {
                        this.post(var95, var50 + var80, 2 + var80 / 2, this.frame);
                     }
                  }
               }
            }

            this.hall(15, 37, 37, 45, 5, 0);
            break;
         case 19:
            for (byte var49 = 6; var49 < 44; var49 += 17) {
               this.gantry(var49, 5, var49 + 10, 44, 16);
            }

            this.bridge(6, 20, 50, 22, 13);
            break;
         case 20:
            this.pond(3, 24, 51, 45);
            this.box(3, 1, 21, 51, 10, 23, this.wall);

            for (byte var48 = 6; var48 < 46; var48 += 16) {
               this.hall(var48, 4, var48 + 11, 20, 7, 1);
            }
            break;
         case 21:
            this.hall(15, 14, 40, 35, 9, 3);

            for (int var106 : new int[]{8, 47}) {
               for (int var132 : new int[]{9, 41}) {
                  this.gantry(var106 - 4, var132 - 4, var106 + 4, var132 + 4, 20);
               }
            }
            break;
         case 22:
            for (int var45 = 4; var45 <= 12; var45++) {
               for (int var77 = 12; var77 <= 22; var77++) {
                  if ((var77 - 17) * (var77 - 17) + (var45 - 8) * (var45 - 8) <= 25) {
                     this.circle(27, 25, var77, var45, var45 == 8 ? this.light : this.frame, true);
                  }
               }
            }

            for (int var105 : new int[]{14, 40}) {
               for (int var131 : new int[]{14, 36}) {
                  this.post(var105, var131, 15, this.accent);
               }
            }
            break;
         case 23:
            for (byte var44 = 7; var44 < 50; var44 += 10) {
               for (byte var76 = 9; var76 < 45; var76 += 14) {
                  this.tank(var44, var76, 3, 8 + var44 / 10 % 2 * 4);
               }
            }
            break;
         case 24:
            this.pond(2, 6, 25, 46);
            this.gantry(7, 12, 36, 23, 20);
            this.hall(30, 29, 51, 45, 7, 1);
            break;
         case 25:
            this.hall(5, 18, 49, 31, 8, 0);
            this.hall(20, 3, 34, 46, 10, 1);
            this.tank(27, 25, 6, 17);
            break;
         case 26:
            for (int var43 = 0; var43 < 4; var43++) {
               for (int var75 = 0; var75 < 3; var75++) {
                  this.hall(3 + 13 * var43, 4 + var75 * 15, 12 + 13 * var43, 14 + var75 * 15, 5 + (var43 + var75) % 3 * 3, 0);
               }
            }
            break;
         case 27:
            this.hall(4, 4, 50, 45, 15, 3);

            for (byte var42 = 12; var42 < 48; var42 += 15) {
               this.slab(var42, 7, var42 + 2, 42, 0, this.air);
            }

            this.bridge(6, 27, 48, 29, 10);
            break;
         case 28:
            this.hall(17, 9, 37, 42, 22, 0);

            for (int var104 : new int[]{3, 40}) {
               this.hall(var104, 15, var104 + 11, 36, 9, 2);
            }

            this.slab(20, 13, 34, 38, 24, this.glass);
            break;
         case 29:
            for (byte var40 = 6; var40 <= 44; var40 += 9) {
               this.gantry(13, var40, 41, var40 + 2, 16);
               this.slab(14, var40, 40, var40 + 2, 15, this.light);
            }
            break;
         case 30:
            this.hall(4, 4, 24, 45, 13, 1);
            this.gantry(28, 4, 36, 45, 8);
            this.gantry(42, 4, 50, 45, 8);
            break;
         case 31:
            this.hall(4, 4, 50, 45, 9, 0);

            for (int var103 : new int[]{15, 39}) {
               for (int var130 : new int[]{15, 34}) {
                  this.circle(var103, var130, 8, 11, this.frame, false);
                  this.circle(var103, var130, 6, 12, this.light, true);
               }
            }
            break;
         case 32:
            this.dome(27, 30, 16, 18);
            this.dome(10, 10, 8, 7);
            this.dome(44, 10, 8, 7);
            break;
         case 33:
            for (byte var38 = 5; var38 < 50; var38 += 16) {
               this.hall(var38, 6, var38 + 12, 24, 6, 1);
            }

            this.dome(27, 36, 10, 9);
            break;
         case 34:
            this.gantry(3, 3, 51, 46, 12);

            for (byte var37 = 6; var37 < 49; var37 += 6) {
               this.pond(var37, 6, var37 + 3, 43);
            }
            break;
         case 35:
            this.tank(27, 25, 15, 12);

            for (int var36 = 0; var36 < 14; var36++) {
               this.circle(27, 25, (int)Math.sqrt(196 - var36 * var36), 13 + var36, this.wall, true);
            }

            this.box(25, 14, 9, 29, 28, 25, this.air);
            break;
         case 36:
            this.circle(24, 26, 16, 1, this.frame, false);
            this.circle(24, 26, 12, 2, this.accent, true);
            this.gantry(41, 14, 51, 36, 28);
            this.bridge(24, 24, 47, 28, 20);
            break;
         case 37:
            this.dome(27, 25, 9, 16);

            for (int var102 : new int[]{11, 43}) {
               for (int var129 : new int[]{10, 40}) {
                  this.dome(var102, var129, 8, 9);
               }
            }

            this.bridge(10, 24, 44, 26, 5);
            break;
         case 38:
            for (byte var34 = 4; var34 <= 46; var34 += 6) {
               this.gantry(var34, 14, var34 + 2, 36, 16);
            }

            this.hall(17, 3, 37, 11, 6, 0);
            break;
         case 39:
            this.gantry(8, 6, 46, 44, 24);
            this.gantry(17, 15, 37, 35, 20);

            for (int var33 = 5; var33 <= 19; var33++) {
               this.circle(27, 25, 8 - Math.abs(var33 - 12), var33, this.light, true);
            }
            break;
         case 40:
            this.hall(8, 12, 40, 37, 8, 1);
            this.hall(32, 5, 49, 23, 6, 1);
            this.stack(17, 30, 16);
            break;
         case 41:
            this.hall(5, 5, 18, 43, 7, 0);
            this.hall(36, 5, 49, 43, 7, 0);
            this.hall(18, 30, 36, 43, 7, 0);
            this.pond(21, 12, 33, 25);
            break;
         case 42:
            this.hall(6, 5, 48, 44, 8, 0);
            this.box(15, 9, 14, 39, 17, 36, this.glass);
            this.box(16, 9, 15, 38, 16, 35, this.air);
            this.slab(14, 13, 40, 37, 18, this.frame);
            this.box(25, 10, 14, 28, 12, 14, this.air);
            break;
         case 43:
            this.hall(9, 8, 33, 40, 9, 2);
            this.gantry(35, 14, 48, 34, 8);
            this.stack(16, 32, 19);
            break;
         case 44:
            this.pond(3, 3, 51, 46);
            this.hall(14, 15, 40, 36, 8, 1);
            this.bridge(25, 2, 29, 16, 2);
            this.slab(14, 15, 40, 36, 1, this.floor);
            break;
         case 45:
            this.tank(27, 26, 16, 7);

            for (int var32 = 0; var32 < 9; var32++) {
               this.circle(27, 26, 17 - 2 * var32, 8 + var32, this.frame, false);
            }

            this.gantry(21, 3, 33, 9, 4);
            break;
         case 46:
            this.hall(5, 12, 49, 41, 12, 1);
            this.hall(21, 5, 33, 20, 22, 1);
            this.slab(23, 4, 31, 4, 17, this.light);
            break;
         case 47:
            for (int var30 = 0; var30 < 3; var30++) {
               this.gantry(5 + 16 * var30, 7, 17 + 16 * var30, 43, 8);
            }

            for (byte var31 = 9; var31 <= 40; var31 += 7) {
               for (byte var71 = 6; var71 <= 44; var71 += 16) {
                  this.slab(var71, var31, var71 + 9, var31 + 2, 1, this.wall);
               }
            }
            break;
         case 48:
            this.hall(6, 6, 48, 44, 12, 1);

            for (byte var29 = 10; var29 <= 46; var29 += 6) {
               for (int var112 : new int[]{12, 29}) {
                  this.box(var29, 1, var112, var29, 4, var112 + 9, block("bookshelf"));
               }
            }
            break;
         case 49:
            this.hall(10, 9, 44, 41, 22, 0);

            for (byte var28 = 5; var28 <= 20; var28 += 5) {
               this.slab(11, 10, 43, 40, var28, this.floor);
               this.bridge(9, 5, 45, 8, var28);
               this.box(15, var28, 15, 18, var28, 18, this.air);
            }
            break;
         case 50:
            for (int var27 = 0; var27 < 7; var27++) {
               int var69 = 9 - var27;
               this.slab(var69, 6, var69, 44, var27 + 1, this.frame);
               this.slab(54 - var69, 6, 54 - var69, 44, var27 + 1, this.frame);
            }

            this.slab(10, 6, 44, 44, 0, block("grass"));
            this.circle(27, 25, 6, 0, this.wall, true);
            break;
         case 51:
            this.dome(27, 26, 19, 17);
            this.gantry(20, 2, 34, 7, 8);
            this.circle(27, 26, 9, 1, this.accent, true);
            break;
         case 52:
            for (int var100 : new int[]{10, 44}) {
               for (int var128 : new int[]{10, 40}) {
                  this.tank(var100, var128, 7, 18);
               }
            }

            this.hall(10, 10, 44, 40, 8, 0);
            this.box(16, 9, 16, 38, 9, 34, this.air);
            break;
         case 53:
            this.tank(15, 24, 8, 19);
            this.tank(39, 24, 8, 19);
            this.bridge(14, 19, 40, 29, 13);
            this.slab(12, 17, 42, 31, 21, this.frame);
            this.gantry(21, 18, 33, 30, 20);
            break;
         case 54:
            for (int var25 = 0; var25 < 19; var25++) {
               this.slab(5 + var25, 3 + var25, 49 - var25, 47 - var25, 1 + var25, var25 % 4 == 0 ? this.accent : this.wall);
            }

            this.box(25, 1, 2, 29, 5, 29, this.air);
            break;
         case 55:
            this.hall(15, 13, 39, 37, 19, 0);

            for (int var24 = 0; var24 < 4; var24++) {
               for (int var67 = 0; var67 < 4; var67++) {
                  this.slab(9 + var24 + var67, 7 + var24 + var67, 45 - var24 - var67, 43 - var24 - var67, 6 + 5 * var24 + var67, this.accent);
               }
            }
            break;
         case 56:
            this.hall(9, 12, 30, 40, 8, 1);
            this.gantry(35, 10, 47, 22, 20);
            this.bridge(25, 15, 40, 18, 7);

            for (byte var23 = 3; var23 < 46; var23 += 3) {
               this.post(4, var23, 5, this.frame);
            }
            break;
         case 57:
            for (int var99 : new int[]{14, 20}) {
               for (int var110 = 1; var110 <= 14; var110++) {
                  this.circle(27, 25, var99, var110, var110 % 5 == 0 ? this.frame : this.wall, true);
               }
            }

            for (byte var22 = 10; var22 < 47; var22 += 6) {
               this.box(var22, 1, 3, var22 + 2, 4, 46, this.air);
            }
            break;
         case 58:
            for (int var20 = 1; var20 < 24; var20++) {
               this.circle(27, 25, 9 - var20 / 5, var20, var20 % 8 < 4 ? this.wall : this.accent, true);
            }

            this.circle(27, 25, 8, 24, this.frame, false);
            this.circle(27, 25, 4, 25, this.light, false);
            this.circle(27, 25, 6, 26, this.frame, false);
            break;
         case 59:
            this.bridge(1, 19, 53, 31, 6);

            for (int var98 : new int[]{14, 40}) {
               for (int var9 : new int[]{19, 31}) {
                  this.post(var98, var9, 21, this.frame);

                  for (int var10 = -13; var10 <= 13; var10++) {
                     this.d.setBlockRaw(var98 + var10, 20 - Math.abs(var10), var9, this.wall);
                  }
               }
            }
            break;
         case 60:
            for (byte var18 = 4; var18 <= 52; var18 += 8) {
               this.box(var18, 1, 20, var18 + 1, 13, 29, this.wall);
            }

            this.bridge(2, 19, 53, 30, 14);
            this.slab(2, 20, 53, 29, 15, block("stained_glass:3"));
            break;
         case 61:
            for (byte var17 = 5; var17 <= 50; var17 += 5) {
               for (int var108 : new int[]{12, 35}) {
                  this.post(var17, var108, 12, this.wall);
                  this.slab(var17 - 1, var108 - 1, var17 + 1, var108 + 1, 11, this.accent);
               }
            }

            this.slab(3, 10, 52, 37, 13, this.frame);
            break;
         case 62:
            for (int var16 = 0; var16 < 3; var16++) {
               this.gantry(12 + var16 * 5, 10 + var16 * 5, 42 - var16 * 5, 40 - var16 * 5, 8 + var16 * 8);
            }

            this.post(27, 25, 29, this.light);
            break;
         case 63:
            for (int var15 = 0; var15 < 3; var15++) {
               this.circle(27, 25, 14 - 5 * var15, 1 + var15 * 4, this.wall, false);
               this.circle(27, 25, 13 - 5 * var15, 2 + var15 * 4, block("stained_glass:3"), false);
            }

            this.post(27, 25, 14, this.light);
            break;
         case 64:
            for (int var14 = -13; var14 <= 13; var14++) {
               for (int var63 = -13; var63 <= 13; var63++) {
                  if (var14 * var14 + var63 * var63 <= 169 && var14 * var14 + var63 * var63 >= 110) {
                     this.box(27 + var14, 14 + var63, 23, 27 + var14, 14 + var63, 27, var14 % 4 == 0 ? this.light : this.frame);
                  }
               }
            }

            this.slab(10, 17, 44, 33, 1, this.wall);
            break;
         case 65:
            for (int var13 = 0; var13 < 6; var13++) {
               int var62 = 27 + (int)(16.0 * Math.cos(var13 * Math.PI / 3.0));
               int var84 = 25 + (int)(16.0 * Math.sin(var13 * Math.PI / 3.0));
               this.tank(var62, var84, 6, 7 + var13 * 2);
            }

            this.dome(27, 25, 8, 12);
            break;
         case 66:
            this.gantry(5, 4, 49, 46, 24);
            this.bridge(5, 4, 14, 46, 13);
            this.bridge(40, 4, 49, 46, 13);
            this.bridge(14, 35, 40, 40, 13);
            break;
         case 67:
            for (int var12 = 0; var12 < 9; var12++) {
               int var61 = 10 + var12 % 3 * 17;
               int var4 = 8 + var12 / 3 * 16;
               int var5 = 9 + var12 * 2;

               for (int var6 = 1; var6 <= var5; var6++) {
                  this.circle(var61, var4, Math.min(5, var5 - var6 + 1), var6, var12 % 2 == 0 ? this.accent : this.glass, true);
               }
            }
            break;
         case 68:
            this.dome(27, 25, 18, 11);
            this.post(27, 25, 22, this.frame);

            for (int var11 = 0; var11 < 6; var11++) {
               this.circle(27, 25, 2 + 2 * var11, 21 + var11, this.wall, true);
            }
            break;
         case 69:
            for (int var2 = 0; var2 < 5; var2++) {
               int var3 = 3 * var2;
               this.gantry(5 + var3, 6 + var3, 49 - var3, 44 - var3, 8 + 4 * var2);
            }

            this.tank(27, 25, 5, 26);
            break;
         default:
            throw new IllegalArgumentException("Unknown blueprint");
      }
   }
}
