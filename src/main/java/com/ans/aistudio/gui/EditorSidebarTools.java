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

   static void installIcons(int[][] intArray) {
      if (intArray.length <= 150) {
         throw new IllegalStateException("editor icon table too short");
      } else {
         for (int index = 0; index < 6; index++) {
            intArray[145 + index] = (int[])ICONS[index].clone();
         }
      }
   }

   static void layout(StudioLayout studioLayout) {
      if (!studioLayout.focused && studioLayout.left >= 39) {
         int index = 0;

         for (StudioLayout.Control control : studioLayout.controls) {
            if (sidebar(control, studioLayout)) {
               index++;
            }
         }

         if (index == 10) {
            int index6 = studioLayout.labels ? 1 : 2;
            int index7 = index + 6;
            int index2 = (index7 + index6 - 1) / index6;
            int index3 = studioLayout.labels ? 72 : 58;
            int min2 = Math.min(studioLayout.labels ? 28 : 30, (studioLayout.barY - index3 - 3) / index2);
            if (min2 >= 11) {
               int index4 = 0;

               for (int index5 = 0; index5 < studioLayout.controls.size(); index5++) {
                  StudioLayout.Control get2 = studioLayout.controls.get(index5);
                  if (sidebar(get2, studioLayout)) {
                     studioLayout.controls.set(index5, row(studioLayout, get2.id, get2.text, get2.tip, index4++, min2, index3, index6));
                  }
               }

               for (int index8 = 0; index8 < 6; index8++) {
                  studioLayout.controls.add(row(studioLayout, 145 + index8, studioLayout.labels ? NAMES[index8] : "", HINT[index8], index4++, min2, index3, index6));
               }
            }
         }
      }
   }

   private static boolean sidebar(StudioLayout.Control control, StudioLayout studioLayout) {
      return control.kind == 2 && control.x >= 0 && control.x < studioLayout.left && control.id < 145;
   }

   private static StudioLayout.Control row(StudioLayout studioLayout, int index, String text2, String text3, int index2, int index3, int index4, int index5) {
      return new StudioLayout.Control(index, 4 + index2 % index5 * 21, index4 + index2 / index5 * index3, studioLayout.labels ? studioLayout.left - 8 : 19, index3 - 2, text2, 2, text3);
   }

   static boolean dispatch(GuiButton guiButton) {
      return guiButton != null && guiButton.enabled && guiButton.id >= 145 && guiButton.id <= 150;
   }

   static void otherButton(StudioDocument studioDocument, GuiButton guiButton) {
      if (guiButton != null && guiButton.enabled && !dispatch(guiButton)) {
         cancel(studioDocument);
      }
   }

   static GuiButton hit(List<?> list, Minecraft minecraft2, int index, int index2) {
      for (Object object : list) {
         if (object instanceof UiTheme.FlatButton) {
            GuiButton guiButton = (GuiButton)object;
            if (dispatch(guiButton) && guiButton.mousePressed(minecraft2, index, index2)) {
               return guiButton;
            }
         }
      }

      return null;
   }

   static int armed(StudioDocument studioDocument) {
      EditorSidebarTools.Feedback get2 = INPUT.get(studioDocument);
      return get2 != null && get2.armed ? get2.id : 0;
   }

   static boolean hideNativeSelect(StudioDocument studioDocument, int index) {
      return index == 109 && armed(studioDocument) != 0;
   }

   static boolean highlighted(StudioDocument studioDocument, int index) {
      EditorSidebarTools.Feedback get2 = INPUT.get(studioDocument);
      EditorSidebarTools.Pending get3 = CONFIRM.get(studioDocument);
      return index == 150 && get3 != null && get3.valid(new EditorSidebarTools.Box(studioDocument), studioDocument, System.currentTimeMillis()) && studioDocument.hasSelection
         ? true
         : get2 != null && get2.armed && get2.id == index;
   }

   static String footer(StudioDocument studioDocument, String text2) {
      EditorSidebarTools.Feedback get2 = INPUT.get(studioDocument);
      return get2 == null || !get2.text.equals(text2) || !get2.armed && System.currentTimeMillis() >= get2.until ? null : get2.text;
   }

   static void cancel(StudioDocument studioDocument) {
      INPUT.remove(studioDocument);
      CONFIRM.remove(studioDocument);
   }

   private static String message(StudioDocument studioDocument, int index, boolean flag, String text2, long time) {
      INPUT.put(studioDocument, new EditorSidebarTools.Feedback(index, flag, text2, time));
      return text2;
   }

   static boolean needsHeight(int index) {
      return index != 149;
   }

   private static int heightFor(int index) {
      switch (index - 145) {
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

   private static String instruction(int index) {
      return NAMES[index - 145] + " · потягни мишею по схемі" + (needsHeight(index) ? "; Ctrl задає висоту в 3D." : ".");
   }

   static String press(StudioDocument studioDocument, BlockEntry blockEntry, int index) {
      long currentTimeMillis2 = System.currentTimeMillis();
      EditorSidebarTools.Pending get2 = CONFIRM.get(studioDocument);
      EditorSidebarTools.Feedback get3 = INPUT.get(studioDocument);
      if (get3 != null && get3.id == index && get3.armed) {
         if (index == 150 && studioDocument.hasSelection && get2 != null) {
            return finish(studioDocument, blockEntry, index, currentTimeMillis2, false);
         } else {
            cancel(studioDocument);
            return "Вибір інструмента скасовано.";
         }
      } else {
         return !studioDocument.hasSelection ? message(studioDocument, index, true, instruction(index), currentTimeMillis2) : finish(studioDocument, blockEntry, index, currentTimeMillis2, false);
      }
   }

   static String afterSelection(StudioDocument studioDocument, BlockEntry blockEntry) {
      int armed2 = armed(studioDocument);
      if (armed2 != 0 && studioDocument.hasSelection) {
         CONFIRM.remove(studioDocument);
         return finish(studioDocument, blockEntry, armed2, System.currentTimeMillis(), true);
      } else {
         return null;
      }
   }

   private static String finish(StudioDocument studioDocument, BlockEntry blockEntry, int index, long time, boolean flag) {
      EditorSidebarTools.Box box2 = new EditorSidebarTools.Box(studioDocument);
      if (!box2.valid()) {
         return message(studioDocument, index, true, "Виділення за межами схеми.", time);
      } else if (flag && box2.w == 1 && box2.h == 1 && box2.l == 1) {
         return message(studioDocument, index, true, instruction(index), time);
      } else {
         if (needsHeight(index) && box2.h == 1 && Math.max(box2.w, box2.l) >= (index == 145 ? 2 : 3)) {
            int heightFor2 = heightFor(index);
            int max2 = Math.max(box2.w, box2.l);
            int min2 = Math.min(studioDocument.getHeight() - box2.b, Math.max(heightFor2, Math.min(16, (max2 + 1) / 2)));
            if (min2 >= heightFor2) {
               studioDocument.setSelection(box2.a, box2.b, box2.c, box2.a + box2.w - 1, box2.b + min2 - 1, box2.c + box2.l - 1);
            }
         }

         long revision2 = studioDocument.revision();
         String apply2 = apply(studioDocument, index - 145, blockEntry, time);
         if ((flag || index == 150) && studioDocument.revision() != revision2) {
            studioDocument.clearSelection();
         }

         return message(studioDocument, index, true, apply2, time);
      }
   }

   static String apply(StudioDocument studioDocument, int index, BlockEntry blockEntry, long time) {
      if (index < 0 || index >= 6) {
         throw new IllegalArgumentException("bad editor tool");
      } else if (studioDocument != null && studioDocument.hasSelection) {
         if (index != 5) {
            CONFIRM.remove(studioDocument);
         }

         if (studioDocument.layerLocked[studioDocument.activeStudioLayer]) {
            return "Активний шар заблоковано.";
         } else {
            EditorSidebarTools.Box box2 = new EditorSidebarTools.Box(studioDocument);
            if (!box2.valid()) {
               return "Виділення за межами схеми.";
            } else if ((long)box2.w * box2.h * box2.l > 250000L) {
               return "Зменш виділення до 250 000 клітинок.";
            } else if (index != 0 || Math.max(box2.w, box2.l) >= 2 && box2.h >= 2) {
               if (index != 1 || Math.max(box2.w, box2.l) >= 5 && box2.h >= 4) {
                  if (index == 2 && !cylinderFits(box2)) {
                     return "Циліндр: дві сторони від 3, третя від 2.";
                  } else if (index != 3 || Math.max(box2.w, box2.l) >= 5 && box2.h >= 3) {
                     if (index == 4 && gridPlane(box2) < 0) {
                        return "Решітка: потрібна площина від 4 × 4.";
                     } else if (index != 5 || Math.max(box2.w, box2.l) >= 3 && box2.h >= 3) {
                        if (index == 5) {
                           return tunnel(studioDocument, box2, blockEntry, time);
                        } else {
                           String materialIssue2 = materialIssue(studioDocument, blockEntry);
                           if (materialIssue2 != null) {
                              return materialIssue2;
                           } else {
                              int index2 = 0;
                              studioDocument.beginAction(NAMES[index]);

                              try {
                                 if (index == 0) {
                                    index2 = stairs(studioDocument, box2, blockEntry);
                                 } else {
                                    for (int index3 = 0; index3 < box2.h; index3++) {
                                       for (int index4 = 0; index4 < box2.l; index4++) {
                                          for (int index5 = 0; index5 < box2.w; index5++) {
                                             if (member(index, box2, index5, index3, index4)) {
                                                index2 += place(studioDocument, box2.a + index5, box2.b + index3, box2.c + index4, blockEntry);
                                             }
                                          }
                                       }
                                    }
                                 }
                              } finally {
                                 studioDocument.commitAction();
                              }

                              return index2 == 0 ? NAMES[index] + ": у формі немає вільного місця." : NAMES[index] + ": додано " + index2 + " блоків · Ctrl+Z";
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
         if (studioDocument != null) {
            CONFIRM.remove(studioDocument);
         }

         return "Спочатку виділи ділянку двома кутами.";
      }
   }

   private static String materialIssue(StudioDocument studioDocument, BlockEntry blockEntry) {
      if (blockEntry == null || blockEntry.isAir()) {
         return "Спочатку обери блок на палітрі.";
      } else {
         return lockedOrHidden(studioDocument, blockEntry) ? "Шар обраного матеріалу заблоковано або приховано." : null;
      }
   }

   private static boolean lockedOrHidden(StudioDocument studioDocument, BlockEntry blockEntry) {
      int materialGroup2 = StudioDocument.materialGroup(blockEntry);
      return studioDocument.layerLocked[materialGroup2] || !studioDocument.layerVisible[materialGroup2];
   }

   private static int place(StudioDocument studioDocument, int index, int index2, int index3, BlockEntry blockEntry) {
      if (!studioDocument.getBlock(index, index2, index3).isAir()) {
         return 0;
      } else {
         studioDocument.setBlockWithHistory(index, index2, index3, blockEntry);
         return 1;
      }
   }

   private static boolean carveable(StudioDocument studioDocument, BlockEntry blockEntry) {
      return !blockEntry.isAir()
         && !(blockEntry.block instanceof BlockContainer)
         && !lockedOrHidden(studioDocument, blockEntry)
         && "minecraft".equals(blockEntry.getModId())
         && Arrays.binarySearch(TUNNEL_SAFE, Block.getIdFromBlock(blockEntry.block)) >= 0;
   }

   private static int stairs(StudioDocument studioDocument, EditorSidebarTools.Box box2, BlockEntry blockEntry) {
      int index = box2.longX ? box2.w : box2.l;
      int index2 = box2.longX ? box2.l : box2.w;
      int min2 = Math.min(box2.h, index);
      int index3 = 0;
      BlockEntry vanillaTread2 = vanillaTread(blockEntry, box2.longX);
      if (lockedOrHidden(studioDocument, vanillaTread2)) {
         vanillaTread2 = blockEntry;
      }

      for (int index4 = 0; index4 < index; index4++) {
         int index5 = index4 * min2 / index;
         boolean flag = index4 > 0 && index5 > (index4 - 1) * min2 / index;

         for (int index6 = 0; index6 < index2; index6++) {
            int index7 = box2.a + (box2.longX ? index4 : index6);
            int index8 = box2.c + (box2.longX ? index6 : index4);

            for (int index9 = 0; index9 <= index5; index9++) {
               index3 += place(studioDocument, index7, box2.b + index9, index8, flag && index9 == index5 ? vanillaTread2 : blockEntry);
            }
         }
      }

      return index3;
   }

   private static BlockEntry vanillaTread(BlockEntry blockEntry, boolean flag) {
      if (!"minecraft".equals(blockEntry.getModId())) {
         return blockEntry;
      } else {
         short value;
         int idFromBlock = Block.getIdFromBlock(blockEntry.block);
         value = 0;
         label45:
         switch (idFromBlock) {
            case 4:
               value = 67;
               break;
            case 5:
               switch (blockEntry.meta) {
                  case 0:
                     value = 53;
                     break label45;
                  case 1:
                     value = 134;
                     break label45;
                  case 2:
                     value = 135;
                     break label45;
                  case 3:
                     value = 136;
                     break label45;
                  case 4:
                     value = 163;
                     break label45;
                  case 5:
                     value = 164;
                  default:
                     break label45;
               }
            case 24:
               if (blockEntry.meta == 0) {
                  value = 128;
               }
               break;
            case 45:
               value = 108;
               break;
            case 98:
               if (blockEntry.meta == 0) {
                  value = 109;
               }
               break;
            case 112:
               value = 114;
               break;
            case 155:
               if (blockEntry.meta == 0) {
                  value = 156;
               }
         }

         Block block2 = value == 0 ? null : Block.getBlockById(value);
         return block2 == null ? blockEntry : new BlockEntry(block2, flag ? 0 : 2);
      }
   }

   private static String tunnel(StudioDocument studioDocument, EditorSidebarTools.Box box2, BlockEntry blockEntry, long time) {
      EditorSidebarTools.TunnelSection tunnelSection = new EditorSidebarTools.TunnelSection(box2);
      boolean flag = false;
      int index = 0;

      for (int index2 = 0; index2 < tunnelSection.run; index2++) {
         for (int index3 = 1; index3 < tunnelSection.span - 1; index3++) {
            for (int index4 = 1; index4 <= tunnelSection.inside[index3]; index4++) {
               BlockEntry block2 = studioDocument.getBlock(tunnelSection.x(box2, index2, index3), box2.b + index4, tunnelSection.z(box2, index2, index3));
               if (!block2.isAir()) {
                  flag = true;
                  if (carveable(studioDocument, block2)) {
                     index++;
                  }
               }
            }
         }
      }

      EditorSidebarTools.Pending remove2 = CONFIRM.remove(studioDocument);
      if (!flag) {
         String materialIssue2 = materialIssue(studioDocument, blockEntry);
         if (materialIssue2 != null) {
            return materialIssue2;
         } else {
            int index10 = 0;
            studioDocument.beginAction("Тунель · будівництво");

            try {
               for (int index12 = 0; index12 < tunnelSection.run; index12++) {
                  for (int index5 = 0; index5 < tunnelSection.span; index5++) {
                     int index6 = tunnelSection.x(box2, index12, index5);
                     int index7 = tunnelSection.z(box2, index12, index5);
                     index10 += place(studioDocument, index6, box2.b, index7, blockEntry);

                     for (int index8 = tunnelSection.inside[index5] + 1; index8 <= tunnelSection.roof[index5]; index8++) {
                        index10 += place(studioDocument, index6, box2.b + index8, index7, blockEntry);
                     }
                  }
               }
            } finally {
               studioDocument.commitAction();
            }

            return index10 > 0 ? "Тунель: побудовано " + index10 + " блоків · Ctrl+Z" : "Тунель: прохід уже відкритий; оболонка заповнена.";
         }
      } else if (index == 0) {
         return "Тунель: прохід зайнятий захищеними блоками.";
      } else if (remove2 != null && remove2.valid(box2, studioDocument, time)) {
         int index9 = 0;
         studioDocument.beginAction("Тунель · вирізання");

         try {
            for (int index11 = 0; index11 < tunnelSection.run; index11++) {
               for (int index13 = 1; index13 < tunnelSection.span - 1; index13++) {
                  int index14 = tunnelSection.x(box2, index11, index13);
                  int index15 = tunnelSection.z(box2, index11, index13);

                  for (int index16 = 1; index16 <= tunnelSection.inside[index13]; index16++) {
                     if (carveable(studioDocument, studioDocument.getBlock(index14, box2.b + index16, index15))) {
                        studioDocument.setBlockWithHistory(index14, box2.b + index16, index15, BlockEntry.AIR);
                        index9++;
                     }
                  }
               }
            }
         } finally {
            studioDocument.commitAction();
         }

         return "Тунель: вирізано " + index9 + " блоків · Ctrl+Z";
      } else {
         CONFIRM.put(studioDocument, new EditorSidebarTools.Pending(box2, studioDocument, time));
         return "Вирізати " + index + " блоків? Натисни «Тунель» ще раз.";
      }
   }

   private static double unit(int index, int index2) {
      return (2.0 * index + 1.0 - index2) / index2;
   }

   private static boolean disk(int index, int index2, int index3, int index4) {
      if (index >= 0 && index2 >= 0 && index < index3 && index2 < index4) {
         double unit2 = unit(index, index3);
         double unit3 = unit(index2, index4);
         return unit2 * unit2 + unit3 * unit3 <= 1.0;
      } else {
         return false;
      }
   }

   private static boolean dome(int index, int index2, int index3, int index4, int index5, int index6) {
      if (index >= 0 && index2 >= 0 && index3 >= 0 && index < index4 && index2 < index5 && index3 < index6) {
         double unit2 = unit(index, index4);
         double amount = (index2 + 0.5) / index5;
         double unit3 = unit(index3, index6);
         return unit2 * unit2 + amount * amount + unit3 * unit3 <= 1.0;
      } else {
         return false;
      }
   }

   private static int peak(int index, int index2, int index3, int index4) {
      double amount = 2.0 * index / (index2 - 1) - 1.0;
      return index4 + (int)Math.round((index3 - 1 - index4) * Math.sqrt(Math.max(0.0, 1.0 - amount * amount)));
   }

   private static boolean ring(int index, int index2, int index3, int index4) {
      return disk(index, index2, index3, index4)
         && (!disk(index - 1, index2, index3, index4) || !disk(index + 1, index2, index3, index4) || !disk(index, index2 - 1, index3, index4) || !disk(index, index2 + 1, index3, index4));
   }

   private static boolean cylinderFits(EditorSidebarTools.Box box2) {
      return box2.w >= 3 && box2.l >= 3 && box2.h >= 2 || box2.h >= 3 && (box2.w >= 3 && box2.l >= 2 || box2.l >= 3 && box2.w >= 2);
   }

   private static int gridPlane(EditorSidebarTools.Box box2) {
      if (box2.w >= 4 && box2.l >= 4) {
         return 0;
      } else if (box2.w >= 4 && box2.h >= 4) {
         return 1;
      } else {
         return box2.l >= 4 && box2.h >= 4 ? 2 : -1;
      }
   }

   private static boolean mesh(int index, int index2, int index3, int index4) {
      return index % 3 == 0 || index2 % 3 == 0 || index == index3 - 1 || index2 == index4 - 1;
   }

   private static boolean arc(int index, int index2, int index3, int index4, int index5) {
      if (index != 0 && index != index3 - 1) {
         int peak2 = peak(index, index3, index4, index5);
         int min2 = Math.min(peak2, Math.min(peak(index - 1, index3, index4, index5), peak(index + 1, index3, index4, index5)));
         return index2 >= min2 && index2 <= peak2;
      } else {
         return index2 <= index5;
      }
   }

   private static boolean member(int index, EditorSidebarTools.Box box2, int index2, int index3, int index4) {
      switch (index) {
         case 1:
            int index5 = box2.longX ? index4 : index2;
            int index6 = box2.longX ? box2.l : box2.w;
            if (index5 != (index6 - 1) / 2) {
               return false;
            }

            int index7 = box2.longX ? index2 : index4;
            int index8 = box2.longX ? box2.w : box2.l;
            return arc(index7, index3, index8, box2.h, Math.max(1, (box2.h - 1) / 3));
         case 2:
            if (box2.w >= 3 && box2.l >= 3) {
               return ring(index2, index4, box2.w, box2.l);
            } else {
               if (box2.w >= 3) {
                  return ring(index2, index3, box2.w, box2.h);
               }

               return ring(index4, index3, box2.l, box2.h);
            }
         case 3:
            if (Math.min(box2.w, box2.l) < 5) {
               return arc(box2.longX ? index2 : index4, index3, box2.longX ? box2.w : box2.l, box2.h, 0);
            }

            return dome(index2, index3, index4, box2.w, box2.h, box2.l)
               && (
                  !dome(index2 - 1, index3, index4, box2.w, box2.h, box2.l)
                     || !dome(index2 + 1, index3, index4, box2.w, box2.h, box2.l)
                     || !dome(index2, index3, index4 - 1, box2.w, box2.h, box2.l)
                     || !dome(index2, index3, index4 + 1, box2.w, box2.h, box2.l)
                     || !dome(index2, index3 + 1, index4, box2.w, box2.h, box2.l)
               );
         case 4:
            switch (gridPlane(box2)) {
               case 0:
                  return index3 == 0 && mesh(index2, index4, box2.w, box2.l);
               case 1:
                  return index4 == (box2.l - 1) / 2 && mesh(index2, index3, box2.w, box2.h);
               case 2:
                  return index2 == (box2.w - 1) / 2 && mesh(index4, index3, box2.l, box2.h);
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

      Box(StudioDocument studioDocument) {
         this.a = Math.max(0, Math.min(studioDocument.selMinX, studioDocument.selMaxX));
         this.b = Math.max(0, Math.min(studioDocument.selMinY, studioDocument.selMaxY));
         this.c = Math.max(0, Math.min(studioDocument.selMinZ, studioDocument.selMaxZ));
         this.w = Math.min(studioDocument.getWidth() - 1, Math.max(studioDocument.selMinX, studioDocument.selMaxX)) - this.a + 1;
         this.h = Math.min(studioDocument.getHeight() - 1, Math.max(studioDocument.selMinY, studioDocument.selMaxY)) - this.b + 1;
         this.l = Math.min(studioDocument.getLength() - 1, Math.max(studioDocument.selMinZ, studioDocument.selMaxZ)) - this.c + 1;
         this.longX = this.w >= this.l;
      }

      boolean valid() {
         return this.w > 0 && this.h > 0 && this.l > 0;
      }

      boolean equal(EditorSidebarTools.Box box2) {
         return this.a == box2.a && this.b == box2.b && this.c == box2.c && this.w == box2.w && this.h == box2.h && this.l == box2.l;
      }
   }

   private static final class Feedback {
      final int id;
      final boolean armed;
      final String text;
      final long until;

      Feedback(int index, boolean flag, String text2, long time) {
         this.id = index;
         this.armed = flag;
         this.text = text2;
         this.until = time + 5000L;
      }
   }

   private static final class Pending {
      final EditorSidebarTools.Box box;
      final long until;
      final long revision;

      Pending(EditorSidebarTools.Box box2, StudioDocument studioDocument, long time) {
         this.box = box2;
         this.revision = studioDocument.revision();
         this.until = time + 15000L;
      }

      boolean valid(EditorSidebarTools.Box box2, StudioDocument studioDocument, long time) {
         return time <= this.until && studioDocument.revision() == this.revision && this.box.equal(box2);
      }
   }

   private static final class TunnelSection {
      final boolean runX;
      final int run;
      final int span;
      final int[] roof;
      final int[] inside;

      TunnelSection(EditorSidebarTools.Box box2) {
         this.runX = box2.l < 3 ? false : (box2.w < 3 ? true : box2.longX);
         this.run = this.runX ? box2.w : box2.l;
         this.span = this.runX ? box2.l : box2.w;
         this.roof = new int[this.span];
         this.inside = new int[this.span];

         for (int index = 0; index < this.span; index++) {
            this.roof[index] = EditorSidebarTools.peak(index, this.span, box2.h, Math.max(1, (box2.h - 1) / 2));
         }

         for (int index2 = 1; index2 < this.span - 1; index2++) {
            this.inside[index2] = Math.min(this.roof[index2] - 1, Math.min(this.roof[index2 - 1], this.roof[index2 + 1]));
         }
      }

      int x(EditorSidebarTools.Box box2, int index, int index2) {
         return box2.a + (this.runX ? index : index2);
      }

      int z(EditorSidebarTools.Box box2, int index, int index2) {
         return box2.c + (this.runX ? index2 : index);
      }
   }
}
