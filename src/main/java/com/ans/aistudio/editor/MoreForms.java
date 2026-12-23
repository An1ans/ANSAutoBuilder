package com.ans.aistudio.editor;

import com.ans.aistudio.core.StudioDocument;

public final class MoreForms {
   public static final String[] LABELS = new String[]{
      "Капсула",
      "Гантель",
      "Пісочний годинник",
      "Корона",
      "Спіральна рампа",
      "Мушля",
      "Решітка сот",
      "Хвиляста стрічка",
      "Трикратна арка",
      "Кристалічний купол"
   };
   public static final String[] VARIANTS = new String[]{"Класична", "Вузька", "Широка", "Гранчаста", "Асиметрична"};

   public static StudioDocument generate(AdvancedGenerators.Params var0, int var1) {
      int var2 = Math.max(5, Math.min(160, var0.width));
      int var3 = Math.max(1, Math.min(160, var0.height));
      int var4 = Math.max(5, Math.min(160, var0.length));
      StudioDocument var5 = new StudioDocument(LABELS[var1] + " - " + VARIANTS[Math.floorMod(var0.variant, 5)], var2, var3, var4);
      var2 = var5.getWidth();
      var3 = var5.getHeight();
      var4 = var5.getLength();
      int var6 = Math.floorMod(var0.variant, 5);
      int var7 = Math.max(1, Math.min(8, var0.thickness));
      int var8 = 0;

      for (int var9 = 0; var9 < var3; var9++) {
         for (int var10 = 0; var10 < var4; var10++) {
            for (int var11 = 0; var11 < var2; var11++) {
               if (inside(var1, var6, var11, var9, var10, var2, var3, var4)
                  && (
                     !var0.hollow
                        || !inside(var1, var6, var11 - var7, var9, var10, var2, var3, var4)
                        || !inside(var1, var6, var11 + var7, var9, var10, var2, var3, var4)
                        || !inside(var1, var6, var11, var9 - var7, var10, var2, var3, var4)
                        || !inside(var1, var6, var11, var9 + var7, var10, var2, var3, var4)
                        || !inside(var1, var6, var11, var9, var10 - var7, var2, var3, var4)
                        || !inside(var1, var6, var11, var9, var10 + var7, var2, var3, var4)
                  )) {
                  var5.setBlockRaw(var11, var9, var10, var0.primary);
                  var8++;
               }
            }
         }
      }

      if (var8 == 0) {
         var5.setBlockRaw(var2 / 2, var3 / 2, var4 / 2, var0.primary);
      }

      return var5;
   }

   static boolean inside(int var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var2 >= 0 && var3 >= 0 && var4 >= 0 && var2 < var5 && var3 < var6 && var4 < var7) {
         double var8 = 2.0 * (var2 + 0.5) / var5 - 1.0;
         double var10 = 2.0 * (var3 + 0.5) / var6 - 1.0;
         double var12 = 2.0 * (var4 + 0.5) / var7 - 1.0;
         double var14 = var1 == 4 ? 0.15 * var10 : 0.0;
         var8 -= var14;
         double var16 = var1 == 3 ? Math.max(Math.abs(var8), Math.abs(var12)) : Math.sqrt(var8 * var8 + var12 * var12);
         double var18 = var1 == 1 ? 0.72 : (var1 == 2 ? 1.13 : 1.0);
         double var20 = Math.atan2(var12, var8);
         double var22 = (var10 + 1.0) / 2.0;
         switch (var0) {
            case 0:
               return var16 * var16 + Math.pow(Math.max(0.0, Math.abs(var10) - 0.42) * 1.5, 2.0) <= var18 * 0.83;
            case 1:
               return var16 < var18 * (0.23 + 0.69 * Math.pow(Math.abs(var10), 2.0)) && Math.abs(var10) < 0.96;
            case 2:
               return var16 < var18 * (0.15 + 0.79 * Math.abs(var10)) && Math.abs(var10) < 0.97;
            case 3:
               return var16 > var18 * 0.46
                  && var16 < Math.min(0.99, var18 * 0.91)
                  && var10 < 0.27 + 0.65 * Math.max(0.0, Math.cos((var1 == 4 ? 9 : 6) * var20))
                  && var10 > -0.89;
            case 4:
               return var16 > var18 * 0.29 && var16 < Math.min(0.99, var18 * 0.88) && Math.abs(var22 - (var20 / (Math.PI * 2) + 0.5)) < 0.08 + var1 * 0.014;
            case 5:
               return var16 < Math.min(0.99, var18 * (0.72 + 0.19 * Math.cos(7.0 * var20)))
                  && var16 > Math.max(0.1, 0.69 - 0.6 * var22)
                  && Math.abs(var10 + 0.42 - 0.5 * var16 - 0.26 * Math.cos(2.0 * var20)) < 0.17;
            case 6:
               double var36 = var8 * 3.0 / var18;
               double var26 = var12 * 3.46 / var18;
               int var28 = (int)Math.round(var26);
               double var29 = var36 - (var28 % 2 == 0 ? 0.0 : 0.5);
               double var31 = Math.abs(var29 - Math.rint(var29));
               double var33 = Math.abs(var26 - var28);
               return (var31 < 0.105 || Math.abs(var33 + var31 * 0.55 - 0.42) < 0.09) && Math.abs(var10) < 0.86 - 0.12 * var16;
            case 7:
               return Math.abs(var12 - 0.48 * Math.sin(3.8 * var8 + var1 * 0.27)) < var18 * 0.22 && Math.abs(var10 - 0.31 * Math.sin(4.4 * var8 + 1.0)) < 0.39;
            case 8:
               double var24 = Math.abs((var8 + 1.0) * (var1 == 3 ? 2.0 : 1.5) - Math.floor((var8 + 1.0) * (var1 == 3 ? 2.0 : 1.5)) - 0.5) * 2.0;
               return Math.abs(var12) < var18 * 0.24
                  && (var24 > 0.65 && var10 < -0.12 || var10 >= -0.18 && Math.abs(Math.hypot(var24, (var10 + 0.18) * 0.96) - 0.81) < var18 * 0.18);
            case 9:
               return var10 > -0.9
                  && Math.abs(var8) * 0.88 + Math.abs(var12) * 0.88 + (var10 + 0.9) * 0.54 < var18 * 0.99
                  && (var10 < -0.61 || Math.min(Math.abs(var8), Math.abs(var12)) < 0.16 || var16 > 0.38);
            default:
               return false;
         }
      } else {
         return false;
      }
   }
}
