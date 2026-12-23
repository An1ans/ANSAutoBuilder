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

   public static boolean isCommand(String var0) {
      return var0 != null && PREFIX.matcher(var0.trim()).find();
   }

   public static AiResult tryParse(String var0) {
      if (!isCommand(var0)) {
         return null;
      } else {
         try {
            StudioDocument var1 = parse(var0.trim());
            return new AiResult(
               var1,
               "Offline / Geometry",
               var1.getName() + " [" + var1.getWidth() + "×" + var1.getHeight() + "×" + var1.getLength() + "] · локально, без API",
               ""
            );
         } catch (IllegalArgumentException var2) {
            return new AiResult(
               null,
               "Offline / Geometry",
               var2.getMessage() + " · " + "/local sphere 21 hollow thickness=2 block=minecraft:stone | cylinder 21x30 | box 21x14x35",
               ""
            );
         }
      }
   }

   private static LocalGeometry.Shape shape(String var0) {
      switch (var0) {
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
            throw new IllegalArgumentException("Невідома форма: " + var0);
      }
   }

   private static StudioDocument parse(String var0) {
      if (var0.length() > 300) {
         throw new IllegalArgumentException("Команда завелика");
      } else {
         String[] var1 = var0.split("\\s+");
         if (var1.length < 3) {
            throw new IllegalArgumentException("Вкажіть форму й розміри");
         } else {
            LocalGeometry.Shape var2 = shape(var1[1].toLowerCase(Locale.ROOT));
            String var3 = var1[2].toLowerCase(Locale.ROOT);
            if (!SIZE.matcher(var3).matches()) {
               throw new IllegalArgumentException("Розміри: D, DxH або WxHxL");
            } else {
               String[] var4 = var3.split("[xх×]");
               int[] var5 = new int[var4.length];

               for (int var6 = 0; var6 < var5.length; var6++) {
                  var5[var6] = Integer.parseInt(var4[var6]);
                  if (var5[var6] < 1 || var5[var6] > 96) {
                     throw new IllegalArgumentException("Кожен розмір 1–96 блоків");
                  }
               }

               int var20 = var5[0];
               int var7 = var20;
               int var8 = var20;
               switch (var2) {
                  case BOX:
                     if (var5.length == 3) {
                        var7 = var5[1];
                        var8 = var5[2];
                     } else if (var5.length != 1) {
                        throw new IllegalArgumentException("Box: S або WxHxL");
                     }
                     break;
                  case SPHERE:
                     if ((var5.length != 3 || var5[0] != var5[1] || var5[1] != var5[2]) && var5.length != 1) {
                        throw new IllegalArgumentException("Sphere: D або DxDxD");
                     }
                     break;
                  case ELLIPSOID:
                     if (var5.length != 3) {
                        throw new IllegalArgumentException("Ellipsoid: WxHxL");
                     }

                     var7 = var5[1];
                     var8 = var5[2];
                     break;
                  default:
                     if (var5.length != 2) {
                        throw new IllegalArgumentException("Cylinder/cone/dome: діаметр x висота");
                     }

                     var7 = var5[1];
               }

               if (var2 == LocalGeometry.Shape.BOX || var20 >= 3 && var7 >= 2 && var8 >= 3) {
                  boolean var9 = false;
                  boolean var10 = false;
                  boolean var11 = false;
                  boolean var12 = false;
                  int var13 = 1;
                  String var14 = "minecraft:stone";

                  for (int var15 = 3; var15 < var1.length; var15++) {
                     String var16 = var1[var15].toLowerCase(Locale.ROOT);
                     if (!var16.equals("hollow")
                        && !var16.equals("порожній")
                        && !var16.equals("порожня")
                        && !var16.equals("контур")
                        && !var16.equals("solid")
                        && !var16.equals("суцільний")
                        && !var16.equals("суцільна")) {
                        if (!var16.startsWith("thickness=") && !var16.startsWith("товщина=")) {
                           if (!var16.startsWith("block=") && !var16.startsWith("блок=")) {
                              throw new IllegalArgumentException("Невідомий параметр: " + var16);
                           }

                           if (var12) {
                              throw new IllegalArgumentException("Повтор блоку");
                           }

                           var14 = var1[var15].substring(var16.indexOf(61) + 1);
                           var12 = true;
                        } else {
                           if (var11) {
                              throw new IllegalArgumentException("Повтор товщини");
                           }

                           String var17 = var16.substring(var16.indexOf(61) + 1);
                           if (!var17.matches("[1-9][0-9]?")) {
                              throw new IllegalArgumentException("Товщина 1–16");
                           }

                           var13 = Integer.parseInt(var17);
                           if (var13 > 16) {
                              throw new IllegalArgumentException("Товщина 1–16");
                           }

                           var11 = true;
                        }
                     } else {
                        if (var10) {
                           throw new IllegalArgumentException("Оберіть лише один режим");
                        }

                        var10 = true;
                        var9 = !var16.equals("solid") && !var16.startsWith("суціль");
                     }
                  }

                  if (var11 && !var9) {
                     throw new IllegalArgumentException("Товщина потребує hollow");
                  } else {
                     BlockEntry var21 = exactBlock(var14);
                     StudioDocument var22 = new StudioDocument("Local_" + var2.name(), var20, var7, var8);
                     if (var2 != LocalGeometry.Shape.BOX) {
                        for (int var23 = 0; var23 < var20; var23++) {
                           for (int var18 = 0; var18 < var7; var18++) {
                              for (int var19 = 0; var19 < var8; var19++) {
                                 if (inside(var2, var20, var7, var8, var23, var18, var19, 0)
                                    && (!var9 || !inside(var2, var20, var7, var8, var23, var18, var19, var13))) {
                                    var22.setBlockRaw(var23, var18, var19, var21);
                                 }
                              }
                           }
                        }

                        return var22;
                     } else if (var9 && var13 != 1) {
                        for (int var24 = 0; var24 < var20; var24++) {
                           for (int var25 = 0; var25 < var7; var25++) {
                              for (int var26 = 0; var26 < var8; var26++) {
                                 if (Math.min(
                                       Math.min(var24, var20 - 1 - var24), Math.min(Math.min(var25, var7 - 1 - var25), Math.min(var26, var8 - 1 - var26))
                                    )
                                    < var13) {
                                    var22.setBlockRaw(var24, var25, var26, var21);
                                 }
                              }
                           }
                        }

                        return var22;
                     } else {
                        EditorTools.fillBox3D(var22, 0, 0, 0, var20 - 1, var7 - 1, var8 - 1, var21, var9);
                        return var22;
                     }
                  }
               } else {
                  throw new IllegalArgumentException("Криві форми: ширина/довжина від 3, висота від 2");
               }
            }
         }
      }
   }

   private static BlockEntry exactBlock(String var0) {
      if (!BLOCK.matcher(var0).matches()) {
         throw new IllegalArgumentException("Неправильний registry ID блока");
      } else {
         if (!var0.contains(":")) {
            var0 = "minecraft:" + var0;
         } else if (var0.matches("[A-Za-z0-9_]+:[0-9]{1,2}")) {
            var0 = "minecraft:" + var0;
         }

         if (var0.matches(".*:[0-9]{1,2}$")) {
            int var1 = Integer.parseInt(var0.substring(var0.lastIndexOf(58) + 1));
            if (var1 > 15) {
               throw new IllegalArgumentException("Metadata 0–15");
            }

            var0 = var0.substring(0, var0.lastIndexOf(58)) + (var1 == 0 ? "" : ":" + var1);
         }

         BlockEntry var2 = BlockEntry.parse(var0);
         if (var2 != null && !var2.isAir() && var2.getSpec().equals(var0)) {
            return var2;
         } else {
            throw new IllegalArgumentException("Блок не знайдено: " + var0);
         }
      }
   }

   private static boolean inside(LocalGeometry.Shape var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      double var8 = var1 / 2.0 - var7;
      double var10 = var3 / 2.0 - var7;
      double var12 = var2 / 2.0 - var7;
      if (var8 <= 0.0 || var10 <= 0.0 || var12 <= 0.0) {
         return false;
      } else if (var0 == LocalGeometry.Shape.SPHERE || var0 == LocalGeometry.Shape.ELLIPSOID) {
         return sq((var4 + 0.5 - var1 / 2.0) / var8) + sq((var5 + 0.5 - var2 / 2.0) / var12) + sq((var6 + 0.5 - var3 / 2.0) / var10) <= 1.0;
      } else if (var5 >= var7 && var5 < var2 - var7) {
         double var14 = var4 + 0.5 - var1 / 2.0;
         double var16 = var6 + 0.5 - var3 / 2.0;
         if (var0 == LocalGeometry.Shape.CYLINDER) {
            return sq(var14 / var8) + sq(var16 / var10) <= 1.0;
         } else {
            double var18 = (double)var5 / (var2 - 1);
            if (var0 == LocalGeometry.Shape.CONE) {
               double var26 = Math.max(1.6 / var1, 1.0 - var18);
               double var22 = var1 / 2.0 * var26 - var7;
               double var24 = var3 / 2.0 * var26 - var7;
               return var22 > 0.0 && var24 > 0.0 && sq(var14 / var22) + sq(var16 / var24) <= 1.0;
            } else {
               double var20 = var2 - var7;
               return var20 > 0.0 && sq(var14 / var8) + sq(var16 / var10) + sq((var5 + 0.5) / var20) <= 1.0;
            }
         }
      } else {
         return false;
      }
   }

   private static double sq(double var0) {
      return var0 * var0;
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
