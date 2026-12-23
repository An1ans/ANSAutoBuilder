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

   public static void register(List<OfflinePresetLibrary.PresetInfo> var0) {
      int var1 = var0.size();
      if (var1 < 50) {
         throw new IllegalStateException("Studio preset baseline changed");
      } else {
         for (int var2 = 0; var2 < 50; var2++) {
            OfflinePresetLibrary.PresetInfo var3 = (OfflinePresetLibrary.PresetInfo)var0.get(var2 < 10 ? var2 : var1 - 40 + var2 - 10);
            String var4 = var3.category.startsWith("Інтер") ? FAMILIES[6] : var3.category;

            for (int var5 = 0; var5 < ANNEX.length; var5++) {
               String var6 = String.format(Locale.ROOT, "ANS_plan_%02d_%02d", var2 + 1, var5 + 1);
               var0.add(
                  new OfflinePresetLibrary.PresetInfo(
                     var6,
                     var3.name + " · " + ANNEX[var5],
                     var4,
                     "ans.plan." + (var2 < 10 ? var2 : var1 - 40 + var2 - 10) + "." + var5,
                     var3.w + 24,
                     Math.max(var3.h, 20),
                     Math.max(var3.l, 32),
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

   public static StudioDocument buildIfVariant(OfflinePresetLibrary.PresetInfo var0) {
      if (var0 != null && var0.archetype.startsWith("ans.plan.")) {
         String[] var1 = var0.archetype.substring("ans.plan.".length()).split("\\.");
         if (var1.length != 2) {
            throw new IllegalArgumentException("Invalid preset variant");
         } else {
            int var2 = Integer.parseInt(var1[0]);
            int var3 = Integer.parseInt(var1[1]);
            if (var2 >= 0 && var2 < 100 && var3 >= 0 && var3 < ANNEX.length) {
               OfflinePresetLibrary.PresetInfo var4 = OfflinePresetLibrary.getAllPresets().get(var2);
               if (var4.archetype.startsWith("ans.plan.")) {
                  throw new IllegalArgumentException("Invalid preset base");
               } else {
                  StudioDocument var5 = OfflinePresetLibrary.buildPreset(var4);
                  return append(var5, var0.name, var3);
               }
            } else {
               throw new IllegalArgumentException("Invalid preset variant");
            }
         }
      } else {
         return null;
      }
   }

   static StudioDocument append(StudioDocument var0, String var1, int var2) {
      int var3 = var0.getWidth();
      int var4 = var0.getHeight();
      int var5 = var0.getLength();
      StudioDocument var6 = new StudioDocument(var1, var3 + 24, Math.max(var4, 20), Math.max(var5, 32));
      if (var6.getWidth() == var3 + 24 && var6.getHeight() >= var4 && var6.getLength() >= var5) {
         for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var5; var8++) {
               for (int var9 = 0; var9 < var3; var9++) {
                  BlockEntry var10 = var0.getBlock(var9, var7, var8);
                  if (var10 != null && !var10.isAir()) {
                     var6.setBlockRaw(var9, var7, var8, var10);
                  }
               }
            }
         }

         BlockEntry var29 = new BlockEntry(Blocks.field_150417_aV, 0);
         BlockEntry var30 = new BlockEntry(Blocks.field_150344_f, 0);
         BlockEntry var31 = new BlockEntry(Blocks.field_150359_w, 0);
         BlockEntry var32 = new BlockEntry(Blocks.field_150371_ca, 0);
         BlockEntry var11 = new BlockEntry(Blocks.field_150339_S, 0);
         BlockEntry var12 = new BlockEntry(Blocks.field_150426_aN, 0);
         BlockEntry var13 = new BlockEntry(Blocks.field_150349_c, 0);
         BlockEntry var14 = new BlockEntry(Blocks.field_150362_t, 0);
         BlockEntry var15 = new BlockEntry(Blocks.field_150336_V, 0);
         BlockEntry var16 = new BlockEntry(Blocks.field_150347_e, 0);
         BlockEntry var17 = new BlockEntry(Blocks.field_150406_ce, 11);
         int var18 = var3 + 5;
         int var19 = Math.max(4, (var5 - 19) / 2);
         int var20 = var19 + 8;
         box(var6, var3, 0, var20, var18, 0, var20 + 3, var29);
         box(var6, var3, 2, var20, var3, 2, var20, var12);
         switch (var2) {
            case 0:
               shell(var6, var18, var19, 15, 18, 7, var16, var30);

               for (byte var43 = 2; var43 < 15; var43 += 5) {
                  box(var6, var18 + var43, 1, var19 + 4, var18 + var43, 4, var19 + 14, var30);
                  box(var6, var18 + var43, 5, var19 + 4, var18 + var43, 5, var19 + 14, var12);
               }
               break;
            case 1:
               shell(var6, var18, var19 + 1, 12, 15, 8, var15, var29);
               box(var6, var18 + 7, 1, var19 + 9, var18 + 9, 1, var19 + 13, var11);
               box(var6, var18 + 8, 5, var19 + 11, var18 + 10, 12, var19 + 13, var15);
               box(var6, var18 + 8, 12, var19 + 11, var18 + 10, 12, var19 + 13, var11);
               break;
            case 2:
               box(var6, var18, 0, var19, var18 + 16, 0, var19 + 18, var13);
               box(var6, var18 + 7, 0, var19, var18 + 9, 0, var19 + 18, var29);
               box(var6, var18, 0, var19 + 7, var18 + 16, 0, var19 + 10, var29);

               for (int var24 : new int[]{2, 14}) {
                  for (int var28 : new int[]{3, 15}) {
                     box(var6, var18 + var24, 1, var19 + var28, var18 + var24, 3, var19 + var28, var30);
                     box(var6, var18 + var24 - 1, 4, var19 + var28 - 1, var18 + var24 + 1, 5, var19 + var28 + 1, var14);
                  }
               }
               break;
            case 3:
               shell(var6, var18 + 2, var19 + 1, 6, 6, 13, var29, var30);
               shell(var6, var18 + 2, var19 + 13, 6, 6, 13, var29, var30);
               box(var6, var18 + 2, 6, var19 + 7, var18 + 5, 8, var19 + 13, var15);

               for (byte var41 = 0; var41 < 6; var41 += 2) {
                  box(var6, var18 + var41 + 2, 14, var19 + 1, var18 + var41 + 2, 14, var19 + 1, var29);
                  box(var6, var18 + var41 + 2, 14, var19 + 18, var18 + var41 + 2, 14, var19 + 18, var29);
               }
               break;
            case 4:
               box(var6, var18, 0, var19, var18 + 15, 0, var19 + 17, var29);

               for (byte var39 = 1; var39 < 15; var39 += 6) {
                  for (byte var44 = 1; var44 < 17; var44 += 5) {
                     box(var6, var18 + var39, 1, var19 + var44, var18 + var39, 5, var19 + var44, var30);
                  }
               }

               for (int var40 = 0; var40 < 5; var40++) {
                  box(var6, var18 + var40, 6 + var40, var19, var18 + 15 - var40, 6 + var40, var19 + 17, var30);
               }
               break;
            case 5:
               for (int var38 = -7; var38 <= 7; var38++) {
                  for (int var22 = -8; var22 <= 8; var22++) {
                     int var23 = var38 * var38 + var22 * var22;
                     if (var23 <= 60) {
                        box(var6, var18 + 8 + var38, 0, var19 + 9 + var22, var18 + 8 + var38, 0, var19 + 9 + var22, var29);
                        if (var23 >= 43) {
                           box(var6, var18 + 8 + var38, 1, var19 + 9 + var22, var18 + 8 + var38, 1, var19 + 9 + var22, var32);
                        }

                        if (var23 < 43) {
                           box(var6, var18 + 8 + var38, 1, var19 + 9 + var22, var18 + 8 + var38, 1, var19 + 9 + var22, var17);
                        }
                     }
                  }
               }

               box(var6, var18 + 8, 2, var19 + 9, var18 + 8, 8, var19 + 9, var32);
               box(var6, var18 + 6, 6, var19 + 7, var18 + 10, 6, var19 + 11, var31);
               box(var6, var18 + 8, 9, var19 + 9, var18 + 8, 9, var19 + 9, var12);
               break;
            case 6:
               shell(var6, var18 + 1, var19, 14, 17, 7, var31, var13);

               for (byte var36 = 0; var36 < 14; var36 += 3) {
                  box(var6, var18 + 1 + var36, 7, var19, var18 + 1 + var36, 7, var19 + 16, var11);
               }

               for (byte var37 = 2; var37 < 13; var37 += 4) {
                  box(var6, var18 + 1 + var37, 1, var19 + 2, var18 + 1 + var37, 1, var19 + 14, var14);
               }
               break;
            case 7:
               shell(var6, var18 + 4, var19 + 4, 8, 9, 14, var29, var30);
               box(var6, var18 + 2, 13, var19 + 2, var18 + 13, 13, var19 + 14, var15);

               for (int var34 = 0; var34 < 5; var34++) {
                  box(var6, var18 + 2 + var34, 14 + var34, var19 + 2 + var34, var18 + 13 - var34, 14 + var34, var19 + 14 - var34, var30);
               }

               for (int var35 = 0; var35 < 13; var35++) {
                  box(var6, var18 + 3 + var35 % 2, var35, var19 + 2 + var35 / 2, var18 + 3 + var35 % 2, var35, var19 + 2 + var35 / 2, var29);
               }
               break;
            case 8:
               shell(var6, var18, var19 + 5, 17, 9, 6, var32, var29);

               for (byte var33 = 2; var33 < 15; var33 += 3) {
                  box(var6, var18 + var33, 2, var19 + 5, var18 + var33 + 1, 4, var19 + 5, var31);
                  box(var6, var18 + var33, 2, var19 + 13, var18 + var33 + 1, 4, var19 + 13, var31);
                  box(var6, var18 + var33, 1, var19 + 4, var18 + var33, 5, var19 + 4, var32);
               }
               break;
            case 9:
               for (int var21 = 0; var21 < 6; var21++) {
                  box(var6, var18 + var21, 0, var19 + var21, var18 + 17 - var21, var21, var19 + 18 - var21, var29);
                  box(var6, var18 + var21, var21 + 1, var19 + var21, var18 + var21, var21 + 1, var19 + 18 - var21, var30);
               }

               box(var6, var18 + 8, 6, var19 + 8, var18 + 10, 6, var19 + 10, var12);
               break;
            default:
               throw new IllegalArgumentException("variant");
         }

         return var6;
      } else {
         throw new IllegalArgumentException("Preset exceeds editor limits");
      }
   }

   private static void shell(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, BlockEntry var6, BlockEntry var7) {
      box(var0, var1, 0, var2, var1 + var3 - 1, 0, var2 + var4 - 1, var7);
      box(var0, var1, 1, var2, var1, var5, var2 + var4 - 1, var6);
      box(var0, var1 + var3 - 1, 1, var2, var1 + var3 - 1, var5, var2 + var4 - 1, var6);
      box(var0, var1, 1, var2, var1 + var3 - 1, var5, var2, var6);
      box(var0, var1, 1, var2 + var4 - 1, var1 + var3 - 1, var5, var2 + var4 - 1, var6);
      box(var0, var1, var5, var2, var1 + var3 - 1, var5, var2 + var4 - 1, var6);
      box(var0, var1, 1, var2 + var4 / 2 - 1, var1, 3, var2 + var4 / 2 + 1, BlockEntry.AIR);
   }

   private static void box(StudioDocument var0, int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      if (var0.inBounds(var1, var2, var3) && var0.inBounds(var4, var5, var6)) {
         for (int var8 = var2; var8 <= var5; var8++) {
            for (int var9 = var3; var9 <= var6; var9++) {
               for (int var10 = var1; var10 <= var4; var10++) {
                  var0.setBlockRaw(var10, var8, var9, var7);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Annex exceeds preset bounds");
      }
   }
}
