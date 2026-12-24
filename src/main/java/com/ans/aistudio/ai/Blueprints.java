package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;

final class Blueprints extends Architecture {
   private Blueprints(String string15, int value38) {
      super(string15, 55, 31, 51, value38);
      this.slab(1, 1, 53, 49, 0, this.floor);
   }

   static StudioDocument factory(int value38, int value39, boolean flag10) {
      Blueprints blueprints = new Blueprints("Factory_" + (value38 + 1) + "_x" + value39 + (flag10 ? "_mega" : ""), new int[]{1, 2, 3, 2, 4}[value38 / 8]);
      blueprints.compose(value38);
      blueprints.d.cropToContent();
      float value40 = 0.75F + 0.25F * value39 + (flag10 ? 0.25F : 0.0F);
      if (value40 != 1.0F) {
         blueprints.d.resizeScale(value40, value40, value40);
      }

      return blueprints.d;
   }

   static StudioDocument preset(int value38, String string15) {
      int[] intArray5 = new int[]{6, 5, 3, 0, 6, 0, 1, 5, 0, 3, 2, 3, 7, 1, 5, 0, 6, 5, 1, 2, 5, 3, 2, 3, 4, 3, 4, 4, 3, 7};
      Blueprints blueprints = new Blueprints(string15, intArray5[value38]);
      blueprints.compose(40 + value38);
      blueprints.d.cropToContent();
      return blueprints.d;
   }

   private void compose(int value38) {
      switch (value38) {
         case 0:
            this.hall(4, 5, 38, 43, 12, 3);
            this.stack(46, 13, 26);
            this.stack(46, 35, 22);
            this.bridge(38, 22, 46, 25, 7);
            break;
         case 1:
            this.hall(3, 5, 23, 44, 9, 2);

            for (byte index82 = 8; index82 < 45; index82 += 9) {
               this.tank(36, index82, 4, 12);
            }

            this.stack(48, 27, 25);
            break;
         case 2:
            for (byte index83 = 3; index83 < 50; index83 += 17) {
               this.hall(index83, 4, index83 + 13, 46, 10, 1);
               this.box(index83 + 5, 1, 46, index83 + 8, 4, 46, this.air);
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
            for (int index84 = 0; index84 < 3; index84++) {
               this.hall(4 + index84 * 16, 6 + index84 * 5, 18 + index84 * 16, 42 - index84 * 3, 16 - 4 * index84, 2);
            }
            break;
         case 6:
            for (byte index85 = 10; index85 <= 46; index85 += 18) {
               for (byte index86 = 20; index86 < 44; index86 += 16) {
                  this.tank(index85, index86, 7, 12);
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
            for (int index87 = 0; index87 < 4; index87++) {
               this.tank(8 + index87 * 13, 34, 5, 14 + index87 * 4);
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
            for (byte index88 = 4; index88 < 32; index88 += 26) {
               for (byte index89 = 5; index89 < 33; index89 += 21) {
                  this.pond(index88, index89, index88 + 19, index89 + 16);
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

            for (int index90 = 0; index90 < 6; index90++) {
               this.tank(27 + (int)(17.0 * Math.cos(index90 * Math.PI / 3.0)), 25 + (int)(17.0 * Math.sin(index90 * Math.PI / 3.0)), 4, 9);
            }
            break;
         case 13:
            this.pond(4, 6, 29, 43);

            for (byte index91 = 7; index91 < 45; index91 += 9) {
               this.pond(33, index91, 49, index91 + 6);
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

            for (byte index92 = 8; index92 < 44; index92 += 11) {
               this.stack(41, index92, 23);
            }
            break;
         case 16:
            this.hall(5, 6, 49, 22, 13, 3);
            this.hall(5, 27, 49, 43, 13, 3);
            this.stack(27, 24, 20);
            break;
         case 17:
            for (int index93 : new int[]{14, 41}) {
               for (int index94 = 1; index94 <= 27; index94++) {
                  this.circle(index93, 25, 7 + (index94 - 17) * (index94 - 17) / 60, index94, index94 % 8 == 0 ? this.accent : this.wall, true);
               }
            }
            break;
         case 18:
            for (byte index95 = 4; index95 < 36; index95 += 8) {
               for (int index96 = 0; index96 < 6; index96++) {
                  this.slab(5, index95 + index96, 48, index95 + index96, 2 + index96 / 2, block("stained_glass:11"));
                  if (index96 % 5 == 0) {
                     for (byte index97 = 5; index97 < 50; index97 += 11) {
                        this.post(index97, index95 + index96, 2 + index96 / 2, this.frame);
                     }
                  }
               }
            }

            this.hall(15, 37, 37, 45, 5, 0);
            break;
         case 19:
            for (byte index98 = 6; index98 < 44; index98 += 17) {
               this.gantry(index98, 5, index98 + 10, 44, 16);
            }

            this.bridge(6, 20, 50, 22, 13);
            break;
         case 20:
            this.pond(3, 24, 51, 45);
            this.box(3, 1, 21, 51, 10, 23, this.wall);

            for (byte index99 = 6; index99 < 46; index99 += 16) {
               this.hall(index99, 4, index99 + 11, 20, 7, 1);
            }
            break;
         case 21:
            this.hall(15, 14, 40, 35, 9, 3);

            for (int index100 : new int[]{8, 47}) {
               for (int index101 : new int[]{9, 41}) {
                  this.gantry(index100 - 4, index101 - 4, index100 + 4, index101 + 4, 20);
               }
            }
            break;
         case 22:
            for (int index102 = 4; index102 <= 12; index102++) {
               for (int index103 = 12; index103 <= 22; index103++) {
                  if ((index103 - 17) * (index103 - 17) + (index102 - 8) * (index102 - 8) <= 25) {
                     this.circle(27, 25, index103, index102, index102 == 8 ? this.light : this.frame, true);
                  }
               }
            }

            for (int index104 : new int[]{14, 40}) {
               for (int index105 : new int[]{14, 36}) {
                  this.post(index104, index105, 15, this.accent);
               }
            }
            break;
         case 23:
            for (byte index106 = 7; index106 < 50; index106 += 10) {
               for (byte index107 = 9; index107 < 45; index107 += 14) {
                  this.tank(index106, index107, 3, 8 + index106 / 10 % 2 * 4);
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
            for (int index108 = 0; index108 < 4; index108++) {
               for (int index109 = 0; index109 < 3; index109++) {
                  this.hall(3 + 13 * index108, 4 + index109 * 15, 12 + 13 * index108, 14 + index109 * 15, 5 + (index108 + index109) % 3 * 3, 0);
               }
            }
            break;
         case 27:
            this.hall(4, 4, 50, 45, 15, 3);

            for (byte index110 = 12; index110 < 48; index110 += 15) {
               this.slab(index110, 7, index110 + 2, 42, 0, this.air);
            }

            this.bridge(6, 27, 48, 29, 10);
            break;
         case 28:
            this.hall(17, 9, 37, 42, 22, 0);

            for (int index111 : new int[]{3, 40}) {
               this.hall(index111, 15, index111 + 11, 36, 9, 2);
            }

            this.slab(20, 13, 34, 38, 24, this.glass);
            break;
         case 29:
            for (byte index112 = 6; index112 <= 44; index112 += 9) {
               this.gantry(13, index112, 41, index112 + 2, 16);
               this.slab(14, index112, 40, index112 + 2, 15, this.light);
            }
            break;
         case 30:
            this.hall(4, 4, 24, 45, 13, 1);
            this.gantry(28, 4, 36, 45, 8);
            this.gantry(42, 4, 50, 45, 8);
            break;
         case 31:
            this.hall(4, 4, 50, 45, 9, 0);

            for (int index113 : new int[]{15, 39}) {
               for (int index114 : new int[]{15, 34}) {
                  this.circle(index113, index114, 8, 11, this.frame, false);
                  this.circle(index113, index114, 6, 12, this.light, true);
               }
            }
            break;
         case 32:
            this.dome(27, 30, 16, 18);
            this.dome(10, 10, 8, 7);
            this.dome(44, 10, 8, 7);
            break;
         case 33:
            for (byte index115 = 5; index115 < 50; index115 += 16) {
               this.hall(index115, 6, index115 + 12, 24, 6, 1);
            }

            this.dome(27, 36, 10, 9);
            break;
         case 34:
            this.gantry(3, 3, 51, 46, 12);

            for (byte index116 = 6; index116 < 49; index116 += 6) {
               this.pond(index116, 6, index116 + 3, 43);
            }
            break;
         case 35:
            this.tank(27, 25, 15, 12);

            for (int index117 = 0; index117 < 14; index117++) {
               this.circle(27, 25, (int)Math.sqrt(196 - index117 * index117), 13 + index117, this.wall, true);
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

            for (int index118 : new int[]{11, 43}) {
               for (int index119 : new int[]{10, 40}) {
                  this.dome(index118, index119, 8, 9);
               }
            }

            this.bridge(10, 24, 44, 26, 5);
            break;
         case 38:
            for (byte index120 = 4; index120 <= 46; index120 += 6) {
               this.gantry(index120, 14, index120 + 2, 36, 16);
            }

            this.hall(17, 3, 37, 11, 6, 0);
            break;
         case 39:
            this.gantry(8, 6, 46, 44, 24);
            this.gantry(17, 15, 37, 35, 20);

            for (int index121 = 5; index121 <= 19; index121++) {
               this.circle(27, 25, 8 - Math.abs(index121 - 12), index121, this.light, true);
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

            for (int index122 = 0; index122 < 9; index122++) {
               this.circle(27, 26, 17 - 2 * index122, 8 + index122, this.frame, false);
            }

            this.gantry(21, 3, 33, 9, 4);
            break;
         case 46:
            this.hall(5, 12, 49, 41, 12, 1);
            this.hall(21, 5, 33, 20, 22, 1);
            this.slab(23, 4, 31, 4, 17, this.light);
            break;
         case 47:
            for (int index123 = 0; index123 < 3; index123++) {
               this.gantry(5 + 16 * index123, 7, 17 + 16 * index123, 43, 8);
            }

            for (byte index124 = 9; index124 <= 40; index124 += 7) {
               for (byte index125 = 6; index125 <= 44; index125 += 16) {
                  this.slab(index125, index124, index125 + 9, index124 + 2, 1, this.wall);
               }
            }
            break;
         case 48:
            this.hall(6, 6, 48, 44, 12, 1);

            for (byte index126 = 10; index126 <= 46; index126 += 6) {
               for (int index127 : new int[]{12, 29}) {
                  this.box(index126, 1, index127, index126, 4, index127 + 9, block("bookshelf"));
               }
            }
            break;
         case 49:
            this.hall(10, 9, 44, 41, 22, 0);

            for (byte index128 = 5; index128 <= 20; index128 += 5) {
               this.slab(11, 10, 43, 40, index128, this.floor);
               this.bridge(9, 5, 45, 8, index128);
               this.box(15, index128, 15, 18, index128, 18, this.air);
            }
            break;
         case 50:
            for (int index129 = 0; index129 < 7; index129++) {
               int value39 = 9 - index129;
               this.slab(value39, 6, value39, 44, index129 + 1, this.frame);
               this.slab(54 - value39, 6, 54 - value39, 44, index129 + 1, this.frame);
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
            for (int index130 : new int[]{10, 44}) {
               for (int index131 : new int[]{10, 40}) {
                  this.tank(index130, index131, 7, 18);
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
            for (int index132 = 0; index132 < 19; index132++) {
               this.slab(5 + index132, 3 + index132, 49 - index132, 47 - index132, 1 + index132, index132 % 4 == 0 ? this.accent : this.wall);
            }

            this.box(25, 1, 2, 29, 5, 29, this.air);
            break;
         case 55:
            this.hall(15, 13, 39, 37, 19, 0);

            for (int index133 = 0; index133 < 4; index133++) {
               for (int index134 = 0; index134 < 4; index134++) {
                  this.slab(9 + index133 + index134, 7 + index133 + index134, 45 - index133 - index134, 43 - index133 - index134, 6 + 5 * index133 + index134, this.accent);
               }
            }
            break;
         case 56:
            this.hall(9, 12, 30, 40, 8, 1);
            this.gantry(35, 10, 47, 22, 20);
            this.bridge(25, 15, 40, 18, 7);

            for (byte index135 = 3; index135 < 46; index135 += 3) {
               this.post(4, index135, 5, this.frame);
            }
            break;
         case 57:
            for (int index136 : new int[]{14, 20}) {
               for (int index137 = 1; index137 <= 14; index137++) {
                  this.circle(27, 25, index136, index137, index137 % 5 == 0 ? this.frame : this.wall, true);
               }
            }

            for (byte index138 = 10; index138 < 47; index138 += 6) {
               this.box(index138, 1, 3, index138 + 2, 4, 46, this.air);
            }
            break;
         case 58:
            for (int index139 = 1; index139 < 24; index139++) {
               this.circle(27, 25, 9 - index139 / 5, index139, index139 % 8 < 4 ? this.wall : this.accent, true);
            }

            this.circle(27, 25, 8, 24, this.frame, false);
            this.circle(27, 25, 4, 25, this.light, false);
            this.circle(27, 25, 6, 26, this.frame, false);
            break;
         case 59:
            this.bridge(1, 19, 53, 31, 6);

            for (int index140 : new int[]{14, 40}) {
               for (int index141 : new int[]{19, 31}) {
                  this.post(index140, index141, 21, this.frame);

                  for (int index142 = -13; index142 <= 13; index142++) {
                     this.d.setBlockRaw(index140 + index142, 20 - Math.abs(index142), index141, this.wall);
                  }
               }
            }
            break;
         case 60:
            for (byte index143 = 4; index143 <= 52; index143 += 8) {
               this.box(index143, 1, 20, index143 + 1, 13, 29, this.wall);
            }

            this.bridge(2, 19, 53, 30, 14);
            this.slab(2, 20, 53, 29, 15, block("stained_glass:3"));
            break;
         case 61:
            for (byte index144 = 5; index144 <= 50; index144 += 5) {
               for (int index145 : new int[]{12, 35}) {
                  this.post(index144, index145, 12, this.wall);
                  this.slab(index144 - 1, index145 - 1, index144 + 1, index145 + 1, 11, this.accent);
               }
            }

            this.slab(3, 10, 52, 37, 13, this.frame);
            break;
         case 62:
            for (int index146 = 0; index146 < 3; index146++) {
               this.gantry(12 + index146 * 5, 10 + index146 * 5, 42 - index146 * 5, 40 - index146 * 5, 8 + index146 * 8);
            }

            this.post(27, 25, 29, this.light);
            break;
         case 63:
            for (int index147 = 0; index147 < 3; index147++) {
               this.circle(27, 25, 14 - 5 * index147, 1 + index147 * 4, this.wall, false);
               this.circle(27, 25, 13 - 5 * index147, 2 + index147 * 4, block("stained_glass:3"), false);
            }

            this.post(27, 25, 14, this.light);
            break;
         case 64:
            for (int index148 = -13; index148 <= 13; index148++) {
               for (int index149 = -13; index149 <= 13; index149++) {
                  if (index148 * index148 + index149 * index149 <= 169 && index148 * index148 + index149 * index149 >= 110) {
                     this.box(27 + index148, 14 + index149, 23, 27 + index148, 14 + index149, 27, index148 % 4 == 0 ? this.light : this.frame);
                  }
               }
            }

            this.slab(10, 17, 44, 33, 1, this.wall);
            break;
         case 65:
            for (int index150 = 0; index150 < 6; index150++) {
               int value40 = 27 + (int)(16.0 * Math.cos(index150 * Math.PI / 3.0));
               int value41 = 25 + (int)(16.0 * Math.sin(index150 * Math.PI / 3.0));
               this.tank(value40, value41, 6, 7 + index150 * 2);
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
            for (int index151 = 0; index151 < 9; index151++) {
               int value42 = 10 + index151 % 3 * 17;
               int value43 = 8 + index151 / 3 * 16;
               int value44 = 9 + index151 * 2;

               for (int index152 = 1; index152 <= value44; index152++) {
                  this.circle(value42, value43, Math.min(5, value44 - index152 + 1), index152, index151 % 2 == 0 ? this.accent : this.glass, true);
               }
            }
            break;
         case 68:
            this.dome(27, 25, 18, 11);
            this.post(27, 25, 22, this.frame);

            for (int index153 = 0; index153 < 6; index153++) {
               this.circle(27, 25, 2 + 2 * index153, 21 + index153, this.wall, true);
            }
            break;
         case 69:
            for (int index154 = 0; index154 < 5; index154++) {
               int value45 = 3 * index154;
               this.gantry(5 + value45, 6 + value45, 49 - value45, 44 - value45, 8 + 4 * index154);
            }

            this.tank(27, 25, 5, 26);
            break;
         default:
            throw new IllegalArgumentException("Unknown blueprint");
      }
   }
}
