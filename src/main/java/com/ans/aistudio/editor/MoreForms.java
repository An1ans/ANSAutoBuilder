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

   public static StudioDocument generate(AdvancedGenerators.Params params, int index) {
      int max2 = Math.max(5, Math.min(160, params.width));
      int max3 = Math.max(1, Math.min(160, params.height));
      int max4 = Math.max(5, Math.min(160, params.length));
      StudioDocument studioDocument = new StudioDocument(LABELS[index] + " - " + VARIANTS[Math.floorMod(params.variant, 5)], max2, max3, max4);
      max2 = studioDocument.getWidth();
      max3 = studioDocument.getHeight();
      max4 = studioDocument.getLength();
      int floorMod2 = Math.floorMod(params.variant, 5);
      int max5 = Math.max(1, Math.min(8, params.thickness));
      int index2 = 0;

      for (int index3 = 0; index3 < max3; index3++) {
         for (int index4 = 0; index4 < max4; index4++) {
            for (int index5 = 0; index5 < max2; index5++) {
               if (inside(index, floorMod2, index5, index3, index4, max2, max3, max4)
                  && (
                     !params.hollow
                        || !inside(index, floorMod2, index5 - max5, index3, index4, max2, max3, max4)
                        || !inside(index, floorMod2, index5 + max5, index3, index4, max2, max3, max4)
                        || !inside(index, floorMod2, index5, index3 - max5, index4, max2, max3, max4)
                        || !inside(index, floorMod2, index5, index3 + max5, index4, max2, max3, max4)
                        || !inside(index, floorMod2, index5, index3, index4 - max5, max2, max3, max4)
                        || !inside(index, floorMod2, index5, index3, index4 + max5, max2, max3, max4)
                  )) {
                  studioDocument.setBlockRaw(index5, index3, index4, params.primary);
                  index2++;
               }
            }
         }
      }

      if (index2 == 0) {
         studioDocument.setBlockRaw(max2 / 2, max3 / 2, max4 / 2, params.primary);
      }

      return studioDocument;
   }

   static boolean inside(int index, int index2, int index3, int index4, int index5, int index6, int index7, int index8) {
      if (index3 >= 0 && index4 >= 0 && index5 >= 0 && index3 < index6 && index4 < index7 && index5 < index8) {
         double amount = 2.0 * (index3 + 0.5) / index6 - 1.0;
         double amount2 = 2.0 * (index4 + 0.5) / index7 - 1.0;
         double amount3 = 2.0 * (index5 + 0.5) / index8 - 1.0;
         double amount4 = index2 == 4 ? 0.15 * amount2 : 0.0;
         amount -= amount4;
         double amount5 = index2 == 3 ? Math.max(Math.abs(amount), Math.abs(amount3)) : Math.sqrt(amount * amount + amount3 * amount3);
         double amount6 = index2 == 1 ? 0.72 : (index2 == 2 ? 1.13 : 1.0);
         double atan22 = Math.atan2(amount3, amount);
         double amount7 = (amount2 + 1.0) / 2.0;
         switch (index) {
            case 0:
               return amount5 * amount5 + Math.pow(Math.max(0.0, Math.abs(amount2) - 0.42) * 1.5, 2.0) <= amount6 * 0.83;
            case 1:
               return amount5 < amount6 * (0.23 + 0.69 * Math.pow(Math.abs(amount2), 2.0)) && Math.abs(amount2) < 0.96;
            case 2:
               return amount5 < amount6 * (0.15 + 0.79 * Math.abs(amount2)) && Math.abs(amount2) < 0.97;
            case 3:
               return amount5 > amount6 * 0.46
                  && amount5 < Math.min(0.99, amount6 * 0.91)
                  && amount2 < 0.27 + 0.65 * Math.max(0.0, Math.cos((index2 == 4 ? 9 : 6) * atan22))
                  && amount2 > -0.89;
            case 4:
               return amount5 > amount6 * 0.29 && amount5 < Math.min(0.99, amount6 * 0.88) && Math.abs(amount7 - (atan22 / (Math.PI * 2) + 0.5)) < 0.08 + index2 * 0.014;
            case 5:
               return amount5 < Math.min(0.99, amount6 * (0.72 + 0.19 * Math.cos(7.0 * atan22)))
                  && amount5 > Math.max(0.1, 0.69 - 0.6 * amount7)
                  && Math.abs(amount2 + 0.42 - 0.5 * amount5 - 0.26 * Math.cos(2.0 * atan22)) < 0.17;
            case 6:
               double amount11 = amount * 3.0 / amount6;
               double amount9 = amount3 * 3.46 / amount6;
               int round2 = (int)Math.round(amount9);
               double amount10 = amount11 - (round2 % 2 == 0 ? 0.0 : 0.5);
               double abs2 = Math.abs(amount10 - Math.rint(amount10));
               double abs3 = Math.abs(amount9 - round2);
               return (abs2 < 0.105 || Math.abs(abs3 + abs2 * 0.55 - 0.42) < 0.09) && Math.abs(amount2) < 0.86 - 0.12 * amount5;
            case 7:
               return Math.abs(amount3 - 0.48 * Math.sin(3.8 * amount + index2 * 0.27)) < amount6 * 0.22 && Math.abs(amount2 - 0.31 * Math.sin(4.4 * amount + 1.0)) < 0.39;
            case 8:
               double amount8 = Math.abs((amount + 1.0) * (index2 == 3 ? 2.0 : 1.5) - Math.floor((amount + 1.0) * (index2 == 3 ? 2.0 : 1.5)) - 0.5) * 2.0;
               return Math.abs(amount3) < amount6 * 0.24
                  && (amount8 > 0.65 && amount2 < -0.12 || amount2 >= -0.18 && Math.abs(Math.hypot(amount8, (amount2 + 0.18) * 0.96) - 0.81) < amount6 * 0.18);
            case 9:
               return amount2 > -0.9
                  && Math.abs(amount) * 0.88 + Math.abs(amount3) * 0.88 + (amount2 + 0.9) * 0.54 < amount6 * 0.99
                  && (amount2 < -0.61 || Math.min(Math.abs(amount), Math.abs(amount3)) < 0.16 || amount5 > 0.38);
            default:
               return false;
         }
      } else {
         return false;
      }
   }
}
