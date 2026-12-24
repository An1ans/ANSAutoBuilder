package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.List;
import java.util.Locale;
import net.minecraft.init.Blocks;

public final class CatalogExtensions {
   private static final String PREFIX = "ans.plan.";
   private static final String[] ANNEX = new String[]{
      "склад", "майстерня", "двір", "брама", "навіс", "фонтан", "оранжерея", "оглядова вежа", "галерея", "тераса"
   };
   private static final String[] FAMILIES = new String[]{"Житло", "Місто", "Історія", "Споруди", "Космос", "Транспорт", "Інтер'єри", "Фентезі", "Ландшафт"};

   private CatalogExtensions() {
   }

   public static void register(List<OfflinePresetLibrary.PresetInfo> list8) {
      int value46 = list8.size();
      if (value46 < 50) {
         throw new IllegalStateException("Studio preset baseline changed");
      } else {
         for (int index155 = 0; index155 < 50; index155++) {
            OfflinePresetLibrary.PresetInfo presetInfo = (OfflinePresetLibrary.PresetInfo)list8.get(index155 < 10 ? index155 : value46 - 40 + index155 - 10);
            String string16 = presetInfo.category.startsWith("Інтер") ? FAMILIES[6] : presetInfo.category;

            for (int index156 = 0; index156 < ANNEX.length; index156++) {
               String string17 = String.format(Locale.ROOT, "ANS_plan_%02d_%02d", index155 + 1, index156 + 1);
               list8.add(
                  new OfflinePresetLibrary.PresetInfo(
                     string17,
                     presetInfo.name + " · " + ANNEX[index156],
                     string16,
                     "ans.plan." + (index155 < 10 ? index155 : value46 - 40 + index155 - 10) + "." + index156,
                     presetInfo.w + 24,
                     Math.max(presetInfo.h, 20),
                     Math.max(presetInfo.l, 32),
                     "",
                     "",
                     "",
                     "",
                     ""
                  )
               );
            }
         }
      }
   }

   public static StudioDocument buildIfVariant(OfflinePresetLibrary.PresetInfo presetInfo) {
      if (presetInfo != null && presetInfo.archetype.startsWith("ans.plan.")) {
         String[] stringArray5 = presetInfo.archetype.substring("ans.plan.".length()).split("\\.");
         if (stringArray5.length != 2) {
            throw new IllegalArgumentException("Invalid preset variant");
         } else {
            int value46 = Integer.parseInt(stringArray5[0]);
            int value47 = Integer.parseInt(stringArray5[1]);
            if (value46 >= 0 && value46 < 100 && value47 >= 0 && value47 < ANNEX.length) {
               OfflinePresetLibrary.PresetInfo allPresets2 = OfflinePresetLibrary.getAllPresets().get(value46);
               if (allPresets2.archetype.startsWith("ans.plan.")) {
                  throw new IllegalArgumentException("Invalid preset base");
               } else {
                  StudioDocument studioDocument8 = OfflinePresetLibrary.buildPreset(allPresets2);
                  return append(studioDocument8, presetInfo.name, value47);
               }
            } else {
               throw new IllegalArgumentException("Invalid preset variant");
            }
         }
      } else {
         return null;
      }
   }

   static StudioDocument append(StudioDocument studioDocument8, String string16, int value46) {
      int width2 = studioDocument8.getWidth();
      int height2 = studioDocument8.getHeight();
      int length2 = studioDocument8.getLength();
      StudioDocument studioDocument9 = new StudioDocument(string16, width2 + 24, Math.max(height2, 20), Math.max(length2, 32));
      if (studioDocument9.getWidth() == width2 + 24 && studioDocument9.getHeight() >= height2 && studioDocument9.getLength() >= length2) {
         for (int index155 = 0; index155 < height2; index155++) {
            for (int index156 = 0; index156 < length2; index156++) {
               for (int index157 = 0; index157 < width2; index157++) {
                  BlockEntry block3 = studioDocument8.getBlock(index157, index155, index156);
                  if (block3 != null && !block3.isAir()) {
                     studioDocument9.setBlockRaw(index157, index155, index156, block3);
                  }
               }
            }
         }

         BlockEntry blockEntry15 = new BlockEntry(Blocks.stonebrick, 0);
         BlockEntry blockEntry16 = new BlockEntry(Blocks.planks, 0);
         BlockEntry blockEntry17 = new BlockEntry(Blocks.glass, 0);
         BlockEntry blockEntry18 = new BlockEntry(Blocks.quartz_block, 0);
         BlockEntry blockEntry19 = new BlockEntry(Blocks.iron_block, 0);
         BlockEntry blockEntry20 = new BlockEntry(Blocks.glowstone, 0);
         BlockEntry blockEntry21 = new BlockEntry(Blocks.grass, 0);
         BlockEntry blockEntry22 = new BlockEntry(Blocks.leaves, 0);
         BlockEntry blockEntry23 = new BlockEntry(Blocks.brick_block, 0);
         BlockEntry blockEntry24 = new BlockEntry(Blocks.cobblestone, 0);
         BlockEntry blockEntry25 = new BlockEntry(Blocks.stained_hardened_clay, 11);
         int value47 = width2 + 5;
         int value48 = Math.max(4, (length2 - 19) / 2);
         int value49 = value48 + 8;
         box(studioDocument9, width2, 0, value49, value47, 0, value49 + 3, blockEntry15);
         box(studioDocument9, width2, 2, value49, width2, 2, value49, blockEntry20);
         switch (value46) {
            case 0:
               shell(studioDocument9, value47, value48, 15, 18, 7, blockEntry24, blockEntry16);

               for (byte index158 = 2; index158 < 15; index158 += 5) {
                  box(studioDocument9, value47 + index158, 1, value48 + 4, value47 + index158, 4, value48 + 14, blockEntry16);
                  box(studioDocument9, value47 + index158, 5, value48 + 4, value47 + index158, 5, value48 + 14, blockEntry20);
               }
               break;
            case 1:
               shell(studioDocument9, value47, value48 + 1, 12, 15, 8, blockEntry23, blockEntry15);
               box(studioDocument9, value47 + 7, 1, value48 + 9, value47 + 9, 1, value48 + 13, blockEntry19);
               box(studioDocument9, value47 + 8, 5, value48 + 11, value47 + 10, 12, value48 + 13, blockEntry23);
               box(studioDocument9, value47 + 8, 12, value48 + 11, value47 + 10, 12, value48 + 13, blockEntry19);
               break;
            case 2:
               box(studioDocument9, value47, 0, value48, value47 + 16, 0, value48 + 18, blockEntry21);
               box(studioDocument9, value47 + 7, 0, value48, value47 + 9, 0, value48 + 18, blockEntry15);
               box(studioDocument9, value47, 0, value48 + 7, value47 + 16, 0, value48 + 10, blockEntry15);

               for (int index159 : new int[]{2, 14}) {
                  for (int index160 : new int[]{3, 15}) {
                     box(studioDocument9, value47 + index159, 1, value48 + index160, value47 + index159, 3, value48 + index160, blockEntry16);
                     box(studioDocument9, value47 + index159 - 1, 4, value48 + index160 - 1, value47 + index159 + 1, 5, value48 + index160 + 1, blockEntry22);
                  }
               }
               break;
            case 3:
               shell(studioDocument9, value47 + 2, value48 + 1, 6, 6, 13, blockEntry15, blockEntry16);
               shell(studioDocument9, value47 + 2, value48 + 13, 6, 6, 13, blockEntry15, blockEntry16);
               box(studioDocument9, value47 + 2, 6, value48 + 7, value47 + 5, 8, value48 + 13, blockEntry23);

               for (byte index161 = 0; index161 < 6; index161 += 2) {
                  box(studioDocument9, value47 + index161 + 2, 14, value48 + 1, value47 + index161 + 2, 14, value48 + 1, blockEntry15);
                  box(studioDocument9, value47 + index161 + 2, 14, value48 + 18, value47 + index161 + 2, 14, value48 + 18, blockEntry15);
               }
               break;
            case 4:
               box(studioDocument9, value47, 0, value48, value47 + 15, 0, value48 + 17, blockEntry15);

               for (byte index162 = 1; index162 < 15; index162 += 6) {
                  for (byte index163 = 1; index163 < 17; index163 += 5) {
                     box(studioDocument9, value47 + index162, 1, value48 + index163, value47 + index162, 5, value48 + index163, blockEntry16);
                  }
               }

               for (int index164 = 0; index164 < 5; index164++) {
                  box(studioDocument9, value47 + index164, 6 + index164, value48, value47 + 15 - index164, 6 + index164, value48 + 17, blockEntry16);
               }
               break;
            case 5:
               for (int index165 = -7; index165 <= 7; index165++) {
                  for (int index166 = -8; index166 <= 8; index166++) {
                     int value50 = index165 * index165 + index166 * index166;
                     if (value50 <= 60) {
                        box(studioDocument9, value47 + 8 + index165, 0, value48 + 9 + index166, value47 + 8 + index165, 0, value48 + 9 + index166, blockEntry15);
                        if (value50 >= 43) {
                           box(studioDocument9, value47 + 8 + index165, 1, value48 + 9 + index166, value47 + 8 + index165, 1, value48 + 9 + index166, blockEntry18);
                        }

                        if (value50 < 43) {
                           box(studioDocument9, value47 + 8 + index165, 1, value48 + 9 + index166, value47 + 8 + index165, 1, value48 + 9 + index166, blockEntry25);
                        }
                     }
                  }
               }

               box(studioDocument9, value47 + 8, 2, value48 + 9, value47 + 8, 8, value48 + 9, blockEntry18);
               box(studioDocument9, value47 + 6, 6, value48 + 7, value47 + 10, 6, value48 + 11, blockEntry17);
               box(studioDocument9, value47 + 8, 9, value48 + 9, value47 + 8, 9, value48 + 9, blockEntry20);
               break;
            case 6:
               shell(studioDocument9, value47 + 1, value48, 14, 17, 7, blockEntry17, blockEntry21);

               for (byte index167 = 0; index167 < 14; index167 += 3) {
                  box(studioDocument9, value47 + 1 + index167, 7, value48, value47 + 1 + index167, 7, value48 + 16, blockEntry19);
               }

               for (byte index168 = 2; index168 < 13; index168 += 4) {
                  box(studioDocument9, value47 + 1 + index168, 1, value48 + 2, value47 + 1 + index168, 1, value48 + 14, blockEntry22);
               }
               break;
            case 7:
               shell(studioDocument9, value47 + 4, value48 + 4, 8, 9, 14, blockEntry15, blockEntry16);
               box(studioDocument9, value47 + 2, 13, value48 + 2, value47 + 13, 13, value48 + 14, blockEntry23);

               for (int index169 = 0; index169 < 5; index169++) {
                  box(studioDocument9, value47 + 2 + index169, 14 + index169, value48 + 2 + index169, value47 + 13 - index169, 14 + index169, value48 + 14 - index169, blockEntry16);
               }

               for (int index170 = 0; index170 < 13; index170++) {
                  box(studioDocument9, value47 + 3 + index170 % 2, index170, value48 + 2 + index170 / 2, value47 + 3 + index170 % 2, index170, value48 + 2 + index170 / 2, blockEntry15);
               }
               break;
            case 8:
               shell(studioDocument9, value47, value48 + 5, 17, 9, 6, blockEntry18, blockEntry15);

               for (byte index171 = 2; index171 < 15; index171 += 3) {
                  box(studioDocument9, value47 + index171, 2, value48 + 5, value47 + index171 + 1, 4, value48 + 5, blockEntry17);
                  box(studioDocument9, value47 + index171, 2, value48 + 13, value47 + index171 + 1, 4, value48 + 13, blockEntry17);
                  box(studioDocument9, value47 + index171, 1, value48 + 4, value47 + index171, 5, value48 + 4, blockEntry18);
               }
               break;
            case 9:
               for (int index172 = 0; index172 < 6; index172++) {
                  box(studioDocument9, value47 + index172, 0, value48 + index172, value47 + 17 - index172, index172, value48 + 18 - index172, blockEntry15);
                  box(studioDocument9, value47 + index172, index172 + 1, value48 + index172, value47 + index172, index172 + 1, value48 + 18 - index172, blockEntry16);
               }

               box(studioDocument9, value47 + 8, 6, value48 + 8, value47 + 10, 6, value48 + 10, blockEntry20);
               break;
            default:
               throw new IllegalArgumentException("variant");
         }

         return studioDocument9;
      } else {
         throw new IllegalArgumentException("Preset exceeds editor limits");
      }
   }

   private static void shell(StudioDocument studioDocument8, int value46, int value47, int value48, int value49, int value50, BlockEntry blockEntry15, BlockEntry blockEntry16) {
      box(studioDocument8, value46, 0, value47, value46 + value48 - 1, 0, value47 + value49 - 1, blockEntry16);
      box(studioDocument8, value46, 1, value47, value46, value50, value47 + value49 - 1, blockEntry15);
      box(studioDocument8, value46 + value48 - 1, 1, value47, value46 + value48 - 1, value50, value47 + value49 - 1, blockEntry15);
      box(studioDocument8, value46, 1, value47, value46 + value48 - 1, value50, value47, blockEntry15);
      box(studioDocument8, value46, 1, value47 + value49 - 1, value46 + value48 - 1, value50, value47 + value49 - 1, blockEntry15);
      box(studioDocument8, value46, value50, value47, value46 + value48 - 1, value50, value47 + value49 - 1, blockEntry15);
      box(studioDocument8, value46, 1, value47 + value49 / 2 - 1, value46, 3, value47 + value49 / 2 + 1, BlockEntry.AIR);
   }

   private static void box(StudioDocument studioDocument8, int value46, int value47, int value48, int value49, int value50, int value51, BlockEntry blockEntry15) {
      if (studioDocument8.inBounds(value46, value47, value48) && studioDocument8.inBounds(value49, value50, value51)) {
         for (int index155 = value47; index155 <= value50; index155++) {
            for (int index156 = value48; index156 <= value51; index156++) {
               for (int index157 = value46; index157 <= value49; index157++) {
                  studioDocument8.setBlockRaw(index157, index155, index156, blockEntry15);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Annex exceeds preset bounds");
      }
   }
}
