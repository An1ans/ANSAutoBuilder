package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.EditorTools;
import java.util.Locale;
import java.util.regex.Pattern;

public final class LocalGeometry {
   public static final String HELP = "/local sphere 21 hollow thickness=2 block=minecraft:stone | cylinder 21x30 | box 21x14x35";
   private static final String SOURCE = "Offline / Geometry";
   private static final Pattern PREFIX = Pattern.compile("^/(local|локально|офлайн)(?:\\s|$)", 66);
   private static final Pattern BLOCK = Pattern.compile("[A-Za-z0-9_]+(?::[A-Za-z0-9_./-]+)?(?::[0-9]{1,2})?");
   private static final Pattern SIZE = Pattern.compile("\\d{1,3}(?:[xх×]\\d{1,3}){0,2}");

   private LocalGeometry() {
   }

   public static boolean isCommand(String string42) {
      return string42 != null && PREFIX.matcher(string42.trim()).find();
   }

   public static AiResult tryParse(String string42) {
      if (!isCommand(string42)) {
         return null;
      } else {
         try {
            StudioDocument studioDocument18 = parse(string42.trim());
            return new AiResult(
               studioDocument18,
               "Offline / Geometry",
               studioDocument18.getName() + " [" + studioDocument18.getWidth() + "×" + studioDocument18.getHeight() + "×" + studioDocument18.getLength() + "] · локально, без API",
               ""
            );
         } catch (IllegalArgumentException illegalArgumentException2) {
            return new AiResult(
               null,
               "Offline / Geometry",
               illegalArgumentException2.getMessage() + " · " + "/local sphere 21 hollow thickness=2 block=minecraft:stone | cylinder 21x30 | box 21x14x35",
               ""
            );
         }
      }
   }

   private static LocalGeometry.Shape shape(String string42) {
      switch (string42) {
         case "box":
         case "кубоїд":
         case "коробка":
         case "паралелепіпед":
         case "куб":
         case "cube":
            return LocalGeometry.Shape.BOX;
         case "sphere":
         case "сфера":
         case "куля":
            return LocalGeometry.Shape.SPHERE;
         case "ellipsoid":
         case "еліпсоїд":
            return LocalGeometry.Shape.ELLIPSOID;
         case "cylinder":
         case "циліндр":
            return LocalGeometry.Shape.CYLINDER;
         case "cone":
         case "конус":
            return LocalGeometry.Shape.CONE;
         case "dome":
         case "купол":
            return LocalGeometry.Shape.DOME;
         default:
            throw new IllegalArgumentException("Невідома форма: " + string42);
      }
   }

   private static StudioDocument parse(String string42) {
      if (string42.length() > 300) {
         throw new IllegalArgumentException("Команда завелика");
      } else {
         String[] stringArray6 = string42.split("\\s+");
         if (stringArray6.length < 3) {
            throw new IllegalArgumentException("Вкажіть форму й розміри");
         } else {
            LocalGeometry.Shape shape2 = shape(stringArray6[1].toLowerCase(Locale.ROOT));
            String string43 = stringArray6[2].toLowerCase(Locale.ROOT);
            if (!SIZE.matcher(string43).matches()) {
               throw new IllegalArgumentException("Розміри: D, DxH або WxHxL");
            } else {
               String[] stringArray7 = string43.split("[xх×]");
               int[] intArray12 = new int[stringArray7.length];

               for (int index226 = 0; index226 < intArray12.length; index226++) {
                  intArray12[index226] = Integer.parseInt(stringArray7[index226]);
                  if (intArray12[index226] < 1 || intArray12[index226] > 96) {
                     throw new IllegalArgumentException("Кожен розмір 1–96 блоків");
                  }
               }

               int value142 = intArray12[0];
               int value143 = value142;
               int value144 = value142;
               switch (shape2) {
                  case BOX:
                     if (intArray12.length == 3) {
                        value143 = intArray12[1];
                        value144 = intArray12[2];
                     } else if (intArray12.length != 1) {
                        throw new IllegalArgumentException("Box: S або WxHxL");
                     }
                     break;
                  case SPHERE:
                     if ((intArray12.length != 3 || intArray12[0] != intArray12[1] || intArray12[1] != intArray12[2]) && intArray12.length != 1) {
                        throw new IllegalArgumentException("Sphere: D або DxDxD");
                     }
                     break;
                  case ELLIPSOID:
                     if (intArray12.length != 3) {
                        throw new IllegalArgumentException("Ellipsoid: WxHxL");
                     }

                     value143 = intArray12[1];
                     value144 = intArray12[2];
                     break;
                  default:
                     if (intArray12.length != 2) {
                        throw new IllegalArgumentException("Cylinder/cone/dome: діаметр x висота");
                     }

                     value143 = intArray12[1];
               }

               if (shape2 == LocalGeometry.Shape.BOX || value142 >= 3 && value143 >= 2 && value144 >= 3) {
                  boolean flag22 = false;
                  boolean flag23 = false;
                  boolean flag24 = false;
                  boolean flag25 = false;
                  int value145 = 1;
                  String string44 = "minecraft:stone";

                  for (int index227 = 3; index227 < stringArray6.length; index227++) {
                     String string45 = stringArray6[index227].toLowerCase(Locale.ROOT);
                     if (!string45.equals("hollow")
                        && !string45.equals("порожній")
                        && !string45.equals("порожня")
                        && !string45.equals("контур")
                        && !string45.equals("solid")
                        && !string45.equals("суцільний")
                        && !string45.equals("суцільна")) {
                        if (!string45.startsWith("thickness=") && !string45.startsWith("товщина=")) {
                           if (!string45.startsWith("block=") && !string45.startsWith("блок=")) {
                              throw new IllegalArgumentException("Невідомий параметр: " + string45);
                           }

                           if (flag25) {
                              throw new IllegalArgumentException("Повтор блоку");
                           }

                           string44 = stringArray6[index227].substring(string45.indexOf(61) + 1);
                           flag25 = true;
                        } else {
                           if (flag24) {
                              throw new IllegalArgumentException("Повтор товщини");
                           }

                           String string46 = string45.substring(string45.indexOf(61) + 1);
                           if (!string46.matches("[1-9][0-9]?")) {
                              throw new IllegalArgumentException("Товщина 1–16");
                           }

                           value145 = Integer.parseInt(string46);
                           if (value145 > 16) {
                              throw new IllegalArgumentException("Товщина 1–16");
                           }

                           flag24 = true;
                        }
                     } else {
                        if (flag23) {
                           throw new IllegalArgumentException("Оберіть лише один режим");
                        }

                        flag23 = true;
                        flag22 = !string45.equals("solid") && !string45.startsWith("суціль");
                     }
                  }

                  if (flag24 && !flag22) {
                     throw new IllegalArgumentException("Товщина потребує hollow");
                  } else {
                     BlockEntry blockEntry41 = exactBlock(string44);
                     StudioDocument studioDocument18 = new StudioDocument("Local_" + shape2.name(), value142, value143, value144);
                     if (shape2 != LocalGeometry.Shape.BOX) {
                        for (int index228 = 0; index228 < value142; index228++) {
                           for (int index229 = 0; index229 < value143; index229++) {
                              for (int index230 = 0; index230 < value144; index230++) {
                                 if (inside(shape2, value142, value143, value144, index228, index229, index230, 0)
                                    && (!flag22 || !inside(shape2, value142, value143, value144, index228, index229, index230, value145))) {
                                    studioDocument18.setBlockRaw(index228, index229, index230, blockEntry41);
                                 }
                              }
                           }
                        }

                        return studioDocument18;
                     } else if (flag22 && value145 != 1) {
                        for (int index231 = 0; index231 < value142; index231++) {
                           for (int index232 = 0; index232 < value143; index232++) {
                              for (int index233 = 0; index233 < value144; index233++) {
                                 if (Math.min(
                                       Math.min(index231, value142 - 1 - index231), Math.min(Math.min(index232, value143 - 1 - index232), Math.min(index233, value144 - 1 - index233))
                                    )
                                    < value145) {
                                    studioDocument18.setBlockRaw(index231, index232, index233, blockEntry41);
                                 }
                              }
                           }
                        }

                        return studioDocument18;
                     } else {
                        EditorTools.fillBox3D(studioDocument18, 0, 0, 0, value142 - 1, value143 - 1, value144 - 1, blockEntry41, flag22);
                        return studioDocument18;
                     }
                  }
               } else {
                  throw new IllegalArgumentException("Криві форми: ширина/довжина від 3, висота від 2");
               }
            }
         }
      }
   }

   private static BlockEntry exactBlock(String string42) {
      if (!BLOCK.matcher(string42).matches()) {
         throw new IllegalArgumentException("Неправильний registry ID блока");
      } else {
         if (!string42.contains(":")) {
            string42 = "minecraft:" + string42;
         } else if (string42.matches("[A-Za-z0-9_]+:[0-9]{1,2}")) {
            string42 = "minecraft:" + string42;
         }

         if (string42.matches(".*:[0-9]{1,2}$")) {
            int value142 = Integer.parseInt(string42.substring(string42.lastIndexOf(58) + 1));
            if (value142 > 15) {
               throw new IllegalArgumentException("Metadata 0–15");
            }

            string42 = string42.substring(0, string42.lastIndexOf(58)) + (value142 == 0 ? "" : ":" + value142);
         }

         BlockEntry blockEntry41 = BlockEntry.parse(string42);
         if (blockEntry41 != null && !blockEntry41.isAir() && blockEntry41.getSpec().equals(string42)) {
            return blockEntry41;
         } else {
            throw new IllegalArgumentException("Блок не знайдено: " + string42);
         }
      }
   }

   private static boolean inside(LocalGeometry.Shape shape2, int value142, int value143, int value144, int value145, int value146, int value147, int value148) {
      double value149 = value142 / 2.0 - value148;
      double value150 = value144 / 2.0 - value148;
      double value151 = value143 / 2.0 - value148;
      if (value149 <= 0.0 || value150 <= 0.0 || value151 <= 0.0) {
         return false;
      } else if (shape2 == LocalGeometry.Shape.SPHERE || shape2 == LocalGeometry.Shape.ELLIPSOID) {
         return sq((value145 + 0.5 - value142 / 2.0) / value149) + sq((value146 + 0.5 - value143 / 2.0) / value151) + sq((value147 + 0.5 - value144 / 2.0) / value150) <= 1.0;
      } else if (value146 >= value148 && value146 < value143 - value148) {
         double value152 = value145 + 0.5 - value142 / 2.0;
         double value153 = value147 + 0.5 - value144 / 2.0;
         if (shape2 == LocalGeometry.Shape.CYLINDER) {
            return sq(value152 / value149) + sq(value153 / value150) <= 1.0;
         } else {
            double value154 = (double)value146 / (value143 - 1);
            if (shape2 == LocalGeometry.Shape.CONE) {
               double value155 = Math.max(1.6 / value142, 1.0 - value154);
               double value156 = value142 / 2.0 * value155 - value148;
               double value157 = value144 / 2.0 * value155 - value148;
               return value156 > 0.0 && value157 > 0.0 && sq(value152 / value156) + sq(value153 / value157) <= 1.0;
            } else {
               double value158 = value143 - value148;
               return value158 > 0.0 && sq(value152 / value149) + sq(value153 / value150) + sq((value146 + 0.5) / value158) <= 1.0;
            }
         }
      } else {
         return false;
      }
   }

   private static double sq(double value142) {
      return value142 * value142;
   }

   private static enum Shape {
      BOX,
      SPHERE,
      ELLIPSOID,
      CYLINDER,
      CONE,
      DOME;
   }
}
