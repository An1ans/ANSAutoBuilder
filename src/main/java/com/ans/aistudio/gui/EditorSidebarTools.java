package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

final class EditorSidebarTools {
   static final int FIRST = 145;
   static final int COUNT = 6;
   static final int LAST = 150;
   static final int LIMIT = 250000;
   static final String[] NAMES = new String[]{"Сходи", "Арка", "Циліндр", "Купол", "Решітка", "Тунель"};
   private static final String[] HINT = new String[]{
      "Сходи · підйом уздовж довшої сторони",
      "Арка · по довшій стороні виділення",
      "Циліндр · порожниста стінка вздовж доступної осі",
      "Купол · оболонка або вузьке склепіння",
      "Решітка · сітка по підлозі або стіні",
      "Тунель · будує в порожнечі; наскрізний прохід у стіні після підтвердження"
   };
   private static final int[][] ICONS = new int[][]{
      {1, 10, 4, 10, 4, 7, 7, 7, 7, 4, 10, 4, 10, 1, 12, 1, -1, 1, 12, 12, 12},
      {1, 11, 1, 6, 3, 3, 5, 1, 7, 1, 9, 3, 11, 6, 11, 11},
      {1, 4, 3, 2, 9, 2, 11, 4, 9, 6, 3, 6, 1, 4, 1, 9, 3, 11, 9, 11, 11, 9, 11, 4},
      {1, 10, 1, 8, 3, 4, 5, 2, 7, 2, 9, 4, 11, 8, 11, 10, 1, 10},
      {1, 1, 11, 1, 11, 11, 1, 11, 1, 1, -1, 4, 1, 4, 11, -1, 8, 1, 8, 11, -1, 1, 4, 11, 4, -1, 1, 8, 11, 8},
      {2, 11, 2, 5, 4, 2, 8, 2, 10, 5, 10, 11, -1, 1, 11, 11, 11, -1, 5, 8, 8, 8, 7, 7, -1, 8, 8, 7, 9}
   };
   private static final int[] TUNNEL_SAFE = new int[]{
      1, 2, 3, 4, 5, 12, 13, 17, 20, 24, 35, 41, 42, 43, 44, 45, 48, 49, 79, 80, 82, 87, 88, 98, 112, 121, 125, 126, 155, 159, 162, 172, 174
   };
   private static final Map<StudioDocument, EditorSidebarTools.Pending> CONFIRM = new WeakHashMap<>();
   private static final Map<StudioDocument, EditorSidebarTools.Feedback> INPUT = new WeakHashMap<>();

   private EditorSidebarTools() {
   }

   static void installIcons(int[][] var0) {
      if (var0.length <= 150) {
         throw new IllegalStateException("editor icon table too short");
      } else {
         for (int var1 = 0; var1 < 6; var1++) {
            var0[145 + var1] = (int[])ICONS[var1].clone();
         }
      }
   }

   static void layout(StudioLayout var0) {
      if (!var0.focused && var0.left >= 39) {
         int var1 = 0;

         for (StudioLayout.Control var3 : var0.controls) {
            if (sidebar(var3, var0)) {
               var1++;
            }
         }

         if (var1 == 10) {
            int var10 = var0.labels ? 1 : 2;
            int var11 = var1 + 6;
            int var4 = (var11 + var10 - 1) / var10;
            int var5 = var0.labels ? 72 : 58;
            int var6 = Math.min(var0.labels ? 28 : 30, (var0.barY - var5 - 3) / var4);
            if (var6 >= 11) {
               int var7 = 0;

               for (int var8 = 0; var8 < var0.controls.size(); var8++) {
                  StudioLayout.Control var9 = var0.controls.get(var8);
                  if (sidebar(var9, var0)) {
                     var0.controls.set(var8, row(var0, var9.id, var9.text, var9.tip, var7++, var6, var5, var10));
                  }
               }

               for (int var12 = 0; var12 < 6; var12++) {
                  var0.controls.add(row(var0, 145 + var12, var0.labels ? NAMES[var12] : "", HINT[var12], var7++, var6, var5, var10));
               }
            }
         }
      }
   }

   private static boolean sidebar(StudioLayout.Control var0, StudioLayout var1) {
      return var0.kind == 2 && var0.x >= 0 && var0.x < var1.left && var0.id < 145;
   }

   private static StudioLayout.Control row(StudioLayout var0, int var1, String var2, String var3, int var4, int var5, int var6, int var7) {
      return new StudioLayout.Control(var1, 4 + var4 % var7 * 21, var6 + var4 / var7 * var5, var0.labels ? var0.left - 8 : 19, var5 - 2, var2, 2, var3);
   }

   static boolean dispatch(GuiButton var0) {
      return var0 != null && var0.field_146124_l && var0.field_146127_k >= 145 && var0.field_146127_k <= 150;
   }

   static void otherButton(StudioDocument var0, GuiButton var1) {
      if (var1 != null && var1.field_146124_l && !dispatch(var1)) {
         cancel(var0);
      }
   }

   static GuiButton hit(List<?> var0, Minecraft var1, int var2, int var3) {
      for (Object var5 : var0) {
         if (var5 instanceof UiTheme.FlatButton) {
            GuiButton var6 = (GuiButton)var5;
            if (dispatch(var6) && var6.func_146116_c(var1, var2, var3)) {
               return var6;
            }
         }
      }

      return null;
   }

   static int armed(StudioDocument var0) {
      EditorSidebarTools.Feedback var1 = INPUT.get(var0);
      return var1 != null && var1.armed ? var1.id : 0;
   }

   static boolean hideNativeSelect(StudioDocument var0, int var1) {
      return var1 == 109 && armed(var0) != 0;
   }

   static boolean highlighted(StudioDocument var0, int var1) {
      EditorSidebarTools.Feedback var2 = INPUT.get(var0);
      EditorSidebarTools.Pending var3 = CONFIRM.get(var0);
      return var1 == 150 && var3 != null && var3.valid(new EditorSidebarTools.Box(var0), var0, System.currentTimeMillis()) && var0.hasSelection
         ? true
         : var2 != null && var2.armed && var2.id == var1;
   }

   static String footer(StudioDocument var0, String var1) {
      EditorSidebarTools.Feedback var2 = INPUT.get(var0);
      return var2 == null || !var2.text.equals(var1) || !var2.armed && System.currentTimeMillis() >= var2.until ? null : var2.text;
   }

   static void cancel(StudioDocument var0) {
      INPUT.remove(var0);
      CONFIRM.remove(var0);
   }

   private static String message(StudioDocument var0, int var1, boolean var2, String var3, long var4) {
      INPUT.put(var0, new EditorSidebarTools.Feedback(var1, var2, var3, var4));
      return var3;
   }

   static boolean needsHeight(int var0) {
      return var0 != 149;
   }

   private static int heightFor(int var0) {
      switch (var0 - 145) {
         case 0:
            return 2;
         case 1:
            return 4;
         case 2:
            return 2;
         case 3:
         case 5:
            return 3;
         case 4:
         default:
            return 1;
      }
   }

   private static String instruction(int var0) {
      return NAMES[var0 - 145] + " · потягни мишею по схемі" + (needsHeight(var0) ? "; Ctrl задає висоту в 3D." : ".");
   }

   static String press(StudioDocument var0, BlockEntry var1, int var2) {
      long var3 = System.currentTimeMillis();
      EditorSidebarTools.Pending var5 = CONFIRM.get(var0);
      EditorSidebarTools.Feedback var6 = INPUT.get(var0);
      if (var6 != null && var6.id == var2 && var6.armed) {
         if (var2 == 150 && var0.hasSelection && var5 != null) {
            return finish(var0, var1, var2, var3, false);
         } else {
            cancel(var0);
            return "Вибір інструмента скасовано.";
         }
      } else {
         return !var0.hasSelection ? message(var0, var2, true, instruction(var2), var3) : finish(var0, var1, var2, var3, false);
      }
   }

   static String afterSelection(StudioDocument var0, BlockEntry var1) {
      int var2 = armed(var0);
      if (var2 != 0 && var0.hasSelection) {
         CONFIRM.remove(var0);
         return finish(var0, var1, var2, System.currentTimeMillis(), true);
      } else {
         return null;
      }
   }

   private static String finish(StudioDocument var0, BlockEntry var1, int var2, long var3, boolean var5) {
      EditorSidebarTools.Box var6 = new EditorSidebarTools.Box(var0);
      if (!var6.valid()) {
         return message(var0, var2, true, "Виділення за межами схеми.", var3);
      } else if (var5 && var6.w == 1 && var6.h == 1 && var6.l == 1) {
         return message(var0, var2, true, instruction(var2), var3);
      } else {
         if (needsHeight(var2) && var6.h == 1 && Math.max(var6.w, var6.l) >= (var2 == 145 ? 2 : 3)) {
            int var7 = heightFor(var2);
            int var8 = Math.max(var6.w, var6.l);
            int var9 = Math.min(var0.getHeight() - var6.b, Math.max(var7, Math.min(16, (var8 + 1) / 2)));
            if (var9 >= var7) {
               var0.setSelection(var6.a, var6.b, var6.c, var6.a + var6.w - 1, var6.b + var9 - 1, var6.c + var6.l - 1);
            }
         }

         long var10 = var0.revision();
         String var11 = apply(var0, var2 - 145, var1, var3);
         if ((var5 || var2 == 150) && var0.revision() != var10) {
            var0.clearSelection();
         }

         return message(var0, var2, true, var11, var3);
      }
   }

   static String apply(StudioDocument var0, int var1, BlockEntry var2, long var3) {
      if (var1 < 0 || var1 >= 6) {
         throw new IllegalArgumentException("bad editor tool");
      } else if (var0 != null && var0.hasSelection) {
         if (var1 != 5) {
            CONFIRM.remove(var0);
         }

         if (var0.layerLocked[var0.activeStudioLayer]) {
            return "Активний шар заблоковано.";
         } else {
            EditorSidebarTools.Box var5 = new EditorSidebarTools.Box(var0);
            if (!var5.valid()) {
               return "Виділення за межами схеми.";
            } else if ((long)var5.w * var5.h * var5.l > 250000L) {
               return "Зменш виділення до 250 000 клітинок.";
            } else if (var1 != 0 || Math.max(var5.w, var5.l) >= 2 && var5.h >= 2) {
               if (var1 != 1 || Math.max(var5.w, var5.l) >= 5 && var5.h >= 4) {
                  if (var1 == 2 && !cylinderFits(var5)) {
                     return "Циліндр: дві сторони від 3, третя від 2.";
                  } else if (var1 != 3 || Math.max(var5.w, var5.l) >= 5 && var5.h >= 3) {
                     if (var1 == 4 && gridPlane(var5) < 0) {
                        return "Решітка: потрібна площина від 4 × 4.";
                     } else if (var1 != 5 || Math.max(var5.w, var5.l) >= 3 && var5.h >= 3) {
                        if (var1 == 5) {
                           return tunnel(var0, var5, var2, var3);
                        } else {
                           String var6 = materialIssue(var0, var2);
                           if (var6 != null) {
                              return var6;
                           } else {
                              int var7 = 0;
                              var0.beginAction(NAMES[var1]);

                              try {
                                 if (var1 == 0) {
                                    var7 = stairs(var0, var5, var2);
                                 } else {
                                    for (int var8 = 0; var8 < var5.h; var8++) {
                                       for (int var9 = 0; var9 < var5.l; var9++) {
                                          for (int var10 = 0; var10 < var5.w; var10++) {
                                             if (member(var1, var5, var10, var8, var9)) {
                                                var7 += place(var0, var5.a + var10, var5.b + var8, var5.c + var9, var2);
                                             }
                                          }
                                       }
                                    }
                                 }
                              } finally {
                                 var0.commitAction();
                              }

                              return var7 == 0 ? NAMES[var1] + ": у формі немає вільного місця." : NAMES[var1] + ": додано " + var7 + " блоків · Ctrl+Z";
                           }
                        }
                     } else {
                        return "Тунель: ширина й висота проходу від 3.";
                     }
                  } else {
                     return "Купол: потрібні ширина від 5 і висота від 3.";
                  }
               } else {
                  return "Для арки потрібні ширина від 5 та висота від 4.";
               }
            } else {
               return "Сходи: потрібні довжина й висота від 2.";
            }
         }
      } else {
         if (var0 != null) {
            CONFIRM.remove(var0);
         }

         return "Спочатку виділи ділянку двома кутами.";
      }
   }

   private static String materialIssue(StudioDocument var0, BlockEntry var1) {
      if (var1 == null || var1.isAir()) {
         return "Спочатку обери блок на палітрі.";
      } else {
         return lockedOrHidden(var0, var1) ? "Шар обраного матеріалу заблоковано або приховано." : null;
      }
   }

   private static boolean lockedOrHidden(StudioDocument var0, BlockEntry var1) {
      int var2 = StudioDocument.materialGroup(var1);
      return var0.layerLocked[var2] || !var0.layerVisible[var2];
   }

   private static int place(StudioDocument var0, int var1, int var2, int var3, BlockEntry var4) {
      if (!var0.getBlock(var1, var2, var3).isAir()) {
         return 0;
      } else {
         var0.setBlockWithHistory(var1, var2, var3, var4);
         return 1;
      }
   }

   private static boolean carveable(StudioDocument var0, BlockEntry var1) {
      return !var1.isAir()
         && !(var1.block instanceof BlockContainer)
         && !lockedOrHidden(var0, var1)
         && "minecraft".equals(var1.getModId())
         && Arrays.binarySearch(TUNNEL_SAFE, Block.func_149682_b(var1.block)) >= 0;
   }

   private static int stairs(StudioDocument var0, EditorSidebarTools.Box var1, BlockEntry var2) {
      int var3 = var1.longX ? var1.w : var1.l;
      int var4 = var1.longX ? var1.l : var1.w;
      int var5 = Math.min(var1.h, var3);
      int var6 = 0;
      BlockEntry var7 = vanillaTread(var2, var1.longX);
      if (lockedOrHidden(var0, var7)) {
         var7 = var2;
      }

      for (int var8 = 0; var8 < var3; var8++) {
         int var9 = var8 * var5 / var3;
         boolean var10 = var8 > 0 && var9 > (var8 - 1) * var5 / var3;

         for (int var11 = 0; var11 < var4; var11++) {
            int var12 = var1.a + (var1.longX ? var8 : var11);
            int var13 = var1.c + (var1.longX ? var11 : var8);

            for (int var14 = 0; var14 <= var9; var14++) {
               var6 += place(var0, var12, var1.b + var14, var13, var10 && var14 == var9 ? var7 : var2);
            }
         }
      }

      return var6;
   }

   private static BlockEntry vanillaTread(BlockEntry var0, boolean var1) {
      if (!"minecraft".equals(var0.getModId())) {
         return var0;
      } else {
         short var3;
         int var2 = Block.func_149682_b(var0.block);
         var3 = 0;
         label45:
         switch (var2) {
            case 4:
               var3 = 67;
               break;
            case 5:
               switch (var0.meta) {
                  case 0:
                     var3 = 53;
                     break label45;
                  case 1:
                     var3 = 134;
                     break label45;
                  case 2:
                     var3 = 135;
                     break label45;
                  case 3:
                     var3 = 136;
                     break label45;
                  case 4:
                     var3 = 163;
                     break label45;
                  case 5:
                     var3 = 164;
                  default:
                     break label45;
               }
            case 24:
               if (var0.meta == 0) {
                  var3 = 128;
               }
               break;
            case 45:
               var3 = 108;
               break;
            case 98:
               if (var0.meta == 0) {
                  var3 = 109;
               }
               break;
            case 112:
               var3 = 114;
               break;
            case 155:
               if (var0.meta == 0) {
                  var3 = 156;
               }
         }

         Block var4 = var3 == 0 ? null : Block.func_149729_e(var3);
         return var4 == null ? var0 : new BlockEntry(var4, var1 ? 0 : 2);
      }
   }

   private static String tunnel(StudioDocument var0, EditorSidebarTools.Box var1, BlockEntry var2, long var3) {
      EditorSidebarTools.TunnelSection var5 = new EditorSidebarTools.TunnelSection(var1);
      boolean var6 = false;
      int var7 = 0;

      for (int var8 = 0; var8 < var5.run; var8++) {
         for (int var9 = 1; var9 < var5.span - 1; var9++) {
            for (int var10 = 1; var10 <= var5.inside[var9]; var10++) {
               BlockEntry var11 = var0.getBlock(var5.x(var1, var8, var9), var1.b + var10, var5.z(var1, var8, var9));
               if (!var11.isAir()) {
                  var6 = true;
                  if (carveable(var0, var11)) {
                     var7++;
                  }
               }
            }
         }
      }

      EditorSidebarTools.Pending var23 = CONFIRM.remove(var0);
      if (!var6) {
         String var24 = materialIssue(var0, var2);
         if (var24 != null) {
            return var24;
         } else {
            int var26 = 0;
            var0.beginAction("Тунель · будівництво");

            try {
               for (int var28 = 0; var28 < var5.run; var28++) {
                  for (int var12 = 0; var12 < var5.span; var12++) {
                     int var13 = var5.x(var1, var28, var12);
                     int var14 = var5.z(var1, var28, var12);
                     var26 += place(var0, var13, var1.b, var14, var2);

                     for (int var15 = var5.inside[var12] + 1; var15 <= var5.roof[var12]; var15++) {
                        var26 += place(var0, var13, var1.b + var15, var14, var2);
                     }
                  }
               }
            } finally {
               var0.commitAction();
            }

            return var26 > 0 ? "Тунель: побудовано " + var26 + " блоків · Ctrl+Z" : "Тунель: прохід уже відкритий; оболонка заповнена.";
         }
      } else if (var7 == 0) {
         return "Тунель: прохід зайнятий захищеними блоками.";
      } else if (var23 != null && var23.valid(var1, var0, var3)) {
         int var25 = 0;
         var0.beginAction("Тунель · вирізання");

         try {
            for (int var27 = 0; var27 < var5.run; var27++) {
               for (int var29 = 1; var29 < var5.span - 1; var29++) {
                  int var30 = var5.x(var1, var27, var29);
                  int var31 = var5.z(var1, var27, var29);

                  for (int var32 = 1; var32 <= var5.inside[var29]; var32++) {
                     if (carveable(var0, var0.getBlock(var30, var1.b + var32, var31))) {
                        var0.setBlockWithHistory(var30, var1.b + var32, var31, BlockEntry.AIR);
                        var25++;
                     }
                  }
               }
            }
         } finally {
            var0.commitAction();
         }

         return "Тунель: вирізано " + var25 + " блоків · Ctrl+Z";
      } else {
         CONFIRM.put(var0, new EditorSidebarTools.Pending(var1, var0, var3));
         return "Вирізати " + var7 + " блоків? Натисни «Тунель» ще раз.";
      }
   }

   private static double unit(int var0, int var1) {
      return (2.0 * var0 + 1.0 - var1) / var1;
   }

   private static boolean disk(int var0, int var1, int var2, int var3) {
      if (var0 >= 0 && var1 >= 0 && var0 < var2 && var1 < var3) {
         double var4 = unit(var0, var2);
         double var6 = unit(var1, var3);
         return var4 * var4 + var6 * var6 <= 1.0;
      } else {
         return false;
      }
   }

   private static boolean dome(int var0, int var1, int var2, int var3, int var4, int var5) {
      if (var0 >= 0 && var1 >= 0 && var2 >= 0 && var0 < var3 && var1 < var4 && var2 < var5) {
         double var6 = unit(var0, var3);
         double var8 = (var1 + 0.5) / var4;
         double var10 = unit(var2, var5);
         return var6 * var6 + var8 * var8 + var10 * var10 <= 1.0;
      } else {
         return false;
      }
   }

   private static int peak(int var0, int var1, int var2, int var3) {
      double var4 = 2.0 * var0 / (var1 - 1) - 1.0;
      return var3 + (int)Math.round((var2 - 1 - var3) * Math.sqrt(Math.max(0.0, 1.0 - var4 * var4)));
   }

   private static boolean ring(int var0, int var1, int var2, int var3) {
      return disk(var0, var1, var2, var3)
         && (!disk(var0 - 1, var1, var2, var3) || !disk(var0 + 1, var1, var2, var3) || !disk(var0, var1 - 1, var2, var3) || !disk(var0, var1 + 1, var2, var3));
   }

   private static boolean cylinderFits(EditorSidebarTools.Box var0) {
      return var0.w >= 3 && var0.l >= 3 && var0.h >= 2 || var0.h >= 3 && (var0.w >= 3 && var0.l >= 2 || var0.l >= 3 && var0.w >= 2);
   }

   private static int gridPlane(EditorSidebarTools.Box var0) {
      if (var0.w >= 4 && var0.l >= 4) {
         return 0;
      } else if (var0.w >= 4 && var0.h >= 4) {
         return 1;
      } else {
         return var0.l >= 4 && var0.h >= 4 ? 2 : -1;
      }
   }

   private static boolean mesh(int var0, int var1, int var2, int var3) {
      return var0 % 3 == 0 || var1 % 3 == 0 || var0 == var2 - 1 || var1 == var3 - 1;
   }

   private static boolean arc(int var0, int var1, int var2, int var3, int var4) {
      if (var0 != 0 && var0 != var2 - 1) {
         int var5 = peak(var0, var2, var3, var4);
         int var6 = Math.min(var5, Math.min(peak(var0 - 1, var2, var3, var4), peak(var0 + 1, var2, var3, var4)));
         return var1 >= var6 && var1 <= var5;
      } else {
         return var1 <= var4;
      }
   }

   private static boolean member(int var0, EditorSidebarTools.Box var1, int var2, int var3, int var4) {
      switch (var0) {
         case 1:
            int var5 = var1.longX ? var4 : var2;
            int var6 = var1.longX ? var1.l : var1.w;
            if (var5 != (var6 - 1) / 2) {
               return false;
            }

            int var7 = var1.longX ? var2 : var4;
            int var8 = var1.longX ? var1.w : var1.l;
            return arc(var7, var3, var8, var1.h, Math.max(1, (var1.h - 1) / 3));
         case 2:
            if (var1.w >= 3 && var1.l >= 3) {
               return ring(var2, var4, var1.w, var1.l);
            } else {
               if (var1.w >= 3) {
                  return ring(var2, var3, var1.w, var1.h);
               }

               return ring(var4, var3, var1.l, var1.h);
            }
         case 3:
            if (Math.min(var1.w, var1.l) < 5) {
               return arc(var1.longX ? var2 : var4, var3, var1.longX ? var1.w : var1.l, var1.h, 0);
            }

            return dome(var2, var3, var4, var1.w, var1.h, var1.l)
               && (
                  !dome(var2 - 1, var3, var4, var1.w, var1.h, var1.l)
                     || !dome(var2 + 1, var3, var4, var1.w, var1.h, var1.l)
                     || !dome(var2, var3, var4 - 1, var1.w, var1.h, var1.l)
                     || !dome(var2, var3, var4 + 1, var1.w, var1.h, var1.l)
                     || !dome(var2, var3 + 1, var4, var1.w, var1.h, var1.l)
               );
         case 4:
            switch (gridPlane(var1)) {
               case 0:
                  return var3 == 0 && mesh(var2, var4, var1.w, var1.l);
               case 1:
                  return var4 == (var1.l - 1) / 2 && mesh(var2, var3, var1.w, var1.h);
               case 2:
                  return var2 == (var1.w - 1) / 2 && mesh(var4, var3, var1.l, var1.h);
               default:
                  return false;
            }
         default:
            return false;
      }
   }

   private static final class Box {
      final int a;
      final int b;
      final int c;
      final int w;
      final int h;
      final int l;
      final boolean longX;

      Box(StudioDocument var1) {
         this.a = Math.max(0, Math.min(var1.selMinX, var1.selMaxX));
         this.b = Math.max(0, Math.min(var1.selMinY, var1.selMaxY));
         this.c = Math.max(0, Math.min(var1.selMinZ, var1.selMaxZ));
         this.w = Math.min(var1.getWidth() - 1, Math.max(var1.selMinX, var1.selMaxX)) - this.a + 1;
         this.h = Math.min(var1.getHeight() - 1, Math.max(var1.selMinY, var1.selMaxY)) - this.b + 1;
         this.l = Math.min(var1.getLength() - 1, Math.max(var1.selMinZ, var1.selMaxZ)) - this.c + 1;
         this.longX = this.w >= this.l;
      }

      boolean valid() {
         return this.w > 0 && this.h > 0 && this.l > 0;
      }

      boolean equal(EditorSidebarTools.Box var1) {
         return this.a == var1.a && this.b == var1.b && this.c == var1.c && this.w == var1.w && this.h == var1.h && this.l == var1.l;
      }
   }

   private static final class Feedback {
      final int id;
      final boolean armed;
      final String text;
      final long until;

      Feedback(int var1, boolean var2, String var3, long var4) {
         this.id = var1;
         this.armed = var2;
         this.text = var3;
         this.until = var4 + 5000L;
      }
   }

   private static final class Pending {
      final EditorSidebarTools.Box box;
      final long until;
      final long revision;

      Pending(EditorSidebarTools.Box var1, StudioDocument var2, long var3) {
         this.box = var1;
         this.revision = var2.revision();
         this.until = var3 + 15000L;
      }

      boolean valid(EditorSidebarTools.Box var1, StudioDocument var2, long var3) {
         return var3 <= this.until && var2.revision() == this.revision && this.box.equal(var1);
      }
   }

   private static final class TunnelSection {
      final boolean runX;
      final int run;
      final int span;
      final int[] roof;
      final int[] inside;

      TunnelSection(EditorSidebarTools.Box var1) {
         this.runX = var1.l < 3 ? false : (var1.w < 3 ? true : var1.longX);
         this.run = this.runX ? var1.w : var1.l;
         this.span = this.runX ? var1.l : var1.w;
         this.roof = new int[this.span];
         this.inside = new int[this.span];

         for (int var2 = 0; var2 < this.span; var2++) {
            this.roof[var2] = EditorSidebarTools.peak(var2, this.span, var1.h, Math.max(1, (var1.h - 1) / 2));
         }

         for (int var3 = 1; var3 < this.span - 1; var3++) {
            this.inside[var3] = Math.min(this.roof[var3] - 1, Math.min(this.roof[var3 - 1], this.roof[var3 + 1]));
         }
      }

      int x(EditorSidebarTools.Box var1, int var2, int var3) {
         return var1.a + (this.runX ? var2 : var3);
      }

      int z(EditorSidebarTools.Box var1, int var2, int var3) {
         return var1.c + (this.runX ? var3 : var2);
      }
   }
}
