package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class VoxelImports {
   private static final int MAX_BYTES = 16777216;
   private static final int MAX_FACES = 100000;

   private VoxelImports() {
   }

   public static StudioDocument fromFile(File var0, int var1, BlockEntry var2) throws IOException {
      if (var0 != null && var0.isFile() && var0.length() <= 16777216L) {
         int var3 = Math.max(8, Math.min(96, var1));
         if (var2 == null || var2.isAir()) {
            var2 = BlockEntry.parse("minecraft:stone");
         }

         String var4 = var0.getName().toLowerCase(Locale.ROOT);
         if (!var4.endsWith(".png") && !var4.endsWith(".jpg") && !var4.endsWith(".jpeg")) {
            VoxelImports.Mesh var5 = new VoxelImports.Mesh();
            byte[] var6 = Files.readAllBytes(var0.toPath());
            if (var6.length > 16777216) {
               throw new IOException("Файл завеликий");
            } else {
               if (var4.endsWith(".obj")) {
                  obj(var6, var5);
               } else {
                  if (!var4.endsWith(".stl")) {
                     throw new IOException("Підтримуються OBJ, STL, PNG, JPG");
                  }

                  stl(var6, var5);
               }

               return raster(var5, var0.getName(), var3, var2);
            }
         } else {
            return heightmap(var0, var3, var2);
         }
      } else {
         throw new IOException("Файл відсутній або перевищує 16 МБ");
      }
   }

   private static StudioDocument heightmap(File var0, int var1, BlockEntry var2) throws IOException {
      ImageInputStream var3 = ImageIO.createImageInputStream(var0);

      StudioDocument var27;
      try {
         if (var3 == null) {
            throw new IOException("Невідомий формат зображення");
         }

         Iterator var4 = ImageIO.getImageReaders(var3);
         if (!var4.hasNext()) {
            throw new IOException("Невідомий формат зображення");
         }

         ImageReader var5 = (ImageReader)var4.next();

         try {
            var5.setInput(var3, true, true);
            int var6 = var5.getWidth(0);
            int var7 = var5.getHeight(0);
            if (var6 < 1 || var7 < 1 || var6 > 4096 || var7 > 4096 || (long)var6 * var7 > 8000000L) {
               throw new IOException("Завелике зображення");
            }

            BufferedImage var8 = var5.read(0);
            int var9 = Math.max(1, Math.round((float)var1 * var6 / Math.max(var6, var7)));
            int var10 = Math.max(1, Math.round((float)var1 * var7 / Math.max(var6, var7)));
            int var11 = Math.min(64, var1);
            StudioDocument var12 = new StudioDocument(var0.getName(), var9, var11, var10);

            for (int var13 = 0; var13 < var9; var13++) {
               for (int var14 = 0; var14 < var10; var14++) {
                  int var15 = var8.getRGB(var13 * var6 / var9, var14 * var7 / var10);
                  double var16 = 0.2126 * (var15 >> 16 & 0xFF) + 0.7152 * (var15 >> 8 & 0xFF) + 0.0722 * (var15 & 0xFF);
                  int var18 = (int)Math.round(var16 * (var11 - 1) / 255.0);

                  for (int var19 = 0; var19 <= var18; var19++) {
                     var12.setBlockRaw(var13, var19, var14, var2);
                  }
               }
            }

            var27 = var12;
         } finally {
            var5.dispose();
         }
      } catch (Throwable var26) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var24) {
               var26.addSuppressed(var24);
            }
         }

         throw var26;
      }

      if (var3 != null) {
         var3.close();
      }

      return var27;
   }

   private static double coord(String var0) throws IOException {
      try {
         return checked(Double.parseDouble(var0));
      } catch (NumberFormatException var2) {
         throw new IOException("Некоректна координата", var2);
      }
   }

   private static double checked(double var0) throws IOException {
      if (Double.isFinite(var0) && !(Math.abs(var0) > 1.0E12)) {
         return var0;
      } else {
         throw new IOException("Координата поза діапазоном");
      }
   }

   private static void obj(byte[] var0, VoxelImports.Mesh var1) throws IOException {
      ArrayList var2 = new ArrayList();
      BufferedReader var3 = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(var0), StandardCharsets.UTF_8));

      String var4;
      try {
         while ((var4 = var3.readLine()) != null) {
            int var5 = var4.indexOf(35);
            if (var5 >= 0) {
               var4 = var4.substring(0, var5);
            }

            var4 = var4.trim();
            if (var4.length() > 65536) {
               throw new IOException("Завеликий рядок OBJ");
            }

            if (!var4.isEmpty()) {
               String[] var6 = var4.split("\\s+");
               if ("v".equals(var6[0])) {
                  if (var6.length < 4 || var2.size() >= 300000) {
                     throw new IOException("Некоректні вершини OBJ");
                  }

                  var2.add(new double[]{coord(var6[1]), coord(var6[2]), coord(var6[3])});
               } else if ("f".equals(var6[0])) {
                  if (var6.length < 4) {
                     throw new IOException("Некоректна грань OBJ");
                  }

                  double[] var7 = (double[])var2.get(index(var6[1], var2.size()));
                  double[] var8 = (double[])var2.get(index(var6[2], var2.size()));

                  for (int var9 = 3; var9 < var6.length; var9++) {
                     double[] var10 = (double[])var2.get(index(var6[var9], var2.size()));
                     var1.add(var7, var8, var10);
                     var8 = var10;
                  }
               }
            }
         }
      } catch (Throwable var12) {
         try {
            var3.close();
         } catch (Throwable var11) {
            var12.addSuppressed(var11);
         }

         throw var12;
      }

      var3.close();
   }

   private static int index(String var0, int var1) throws IOException {
      try {
         int var2 = var0.indexOf(47);
         int var3 = Integer.parseInt(var2 < 0 ? var0 : var0.substring(0, var2));
         int var4 = var3 < 0 ? var1 + var3 : var3 - 1;
         if (var4 >= 0 && var4 < var1) {
            return var4;
         } else {
            throw new IOException("Вершина OBJ за межами");
         }
      } catch (NumberFormatException var5) {
         throw new IOException("Некоректний індекс OBJ", var5);
      }
   }

   private static void stl(byte[] var0, VoxelImports.Mesh var1) throws IOException {
      if (var0.length >= 84) {
         ByteBuffer var2 = ByteBuffer.wrap(var0).order(ByteOrder.LITTLE_ENDIAN);
         long var3 = Integer.toUnsignedLong(var2.getInt(80));
         if (84L + 50L * var3 == var0.length) {
            if (var3 > 100000L) {
               throw new IOException("Забагато граней STL");
            }

            var2.position(84);

            for (int var14 = 0; var14 < var3; var14++) {
               var2.position(var2.position() + 12);
               double[][] var15 = new double[3][3];

               for (int var7 = 0; var7 < 3; var7++) {
                  for (int var8 = 0; var8 < 3; var8++) {
                     var15[var7][var8] = checked(var2.getFloat());
                  }
               }

               var2.getShort();
               var1.add(var15[0], var15[1], var15[2]);
            }

            return;
         }
      }

      BufferedReader var11 = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(var0), StandardCharsets.US_ASCII));

      try {
         double[][] var4 = new double[3][];
         int var5 = 0;

         String var12;
         while ((var12 = var11.readLine()) != null) {
            var12 = var12.trim();
            if (var12.length() > 65536) {
               throw new IOException("Завеликий рядок STL");
            }

            String[] var6 = var12.split("\\s+");
            if ("vertex".equalsIgnoreCase(var6[0])) {
               if (var6.length != 4) {
                  throw new IOException("Некоректна вершина STL");
               }

               var4[var5++] = new double[]{coord(var6[1]), coord(var6[2]), coord(var6[3])};
               if (var5 == 3) {
                  var1.add(var4[0], var4[1], var4[2]);
                  var5 = 0;
               }
            }
         }

         if (var5 != 0) {
            throw new IOException("Неповна грань STL");
         }
      } catch (Throwable var10) {
         try {
            var11.close();
         } catch (Throwable var9) {
            var10.addSuppressed(var9);
         }

         throw var10;
      }

      var11.close();
   }

   private static StudioDocument raster(VoxelImports.Mesh var0, String var1, int var2, BlockEntry var3) throws IOException {
      if (var0.triangles.isEmpty()) {
         throw new IOException("Файл не містить граней");
      } else {
         double[] var4 = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
         double[] var5 = new double[]{Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};

         for (double[] var7 : var0.triangles) {
            for (int var8 = 0; var8 < 9; var8++) {
               int var9 = var8 % 3;
               var4[var9] = Math.min(var4[var9], var7[var8]);
               var5[var9] = Math.max(var5[var9], var7[var8]);
            }
         }

         double var30 = Math.max(var5[0] - var4[0], Math.max(var5[1] - var4[1], var5[2] - var4[2]));
         if (var30 <= 0.0) {
            throw new IOException("Вироджена модель");
         } else {
            double var31 = (var2 - 1) / var30;
            int[] var10 = new int[3];

            for (int var11 = 0; var11 < 3; var11++) {
               var10[var11] = Math.max(1, Math.min(var2, 1 + (int)Math.ceil((var5[var11] - var4[var11]) * var31)));
            }

            StudioDocument var32 = new StudioDocument(var1, var10[0], var10[1], var10[2]);
            long var12 = 0L;

            for (double[] var15 : var0.triangles) {
               for (int var16 = 0; var16 < 9; var16++) {
                  var15[var16] = (var15[var16] - var4[var16 % 3]) * var31;
               }

               double var33 = Math.max(dist(var15, 0, 3), Math.max(dist(var15, 0, 6), dist(var15, 3, 6)));
               int var18 = Math.max(1, (int)Math.ceil(var33 * 2.5));
               var12 += (var18 + 1L) * (var18 + 2L) / 2L;
               if (var12 > 16000000L) {
                  throw new IOException("Надто складна модель: зменшіть роздільність");
               }

               for (int var19 = 0; var19 <= var18; var19++) {
                  for (int var20 = 0; var20 <= var18 - var19; var20++) {
                     double var21 = (double)var19 / var18;
                     double var23 = (double)var20 / var18;
                     double var25 = 1.0 - var21 - var23;
                     int var27 = (int)Math.round(var21 * var15[0] + var23 * var15[3] + var25 * var15[6]);
                     int var28 = (int)Math.round(var21 * var15[1] + var23 * var15[4] + var25 * var15[7]);
                     int var29 = (int)Math.round(var21 * var15[2] + var23 * var15[5] + var25 * var15[8]);
                     var32.setBlockRaw(var27, var28, var29, var3);
                  }
               }
            }

            return var32;
         }
      }
   }

   private static double dist(double[] var0, int var1, int var2) {
      return Math.sqrt(Math.pow(var0[var1] - var0[var2], 2.0) + Math.pow(var0[var1 + 1] - var0[var2 + 1], 2.0) + Math.pow(var0[var1 + 2] - var0[var2 + 2], 2.0));
   }

   private static final class Mesh {
      final List<double[]> triangles = new ArrayList<>();

      private Mesh() {
      }

      void add(double[] var1, double[] var2, double[] var3) throws IOException {
         if (this.triangles.size() >= 100000) {
            throw new IOException("Забагато граней (100 000)");
         } else {
            this.triangles.add(new double[]{var1[0], var1[1], var1[2], var2[0], var2[1], var2[2], var3[0], var3[1], var3[2]});
         }
      }
   }
}
