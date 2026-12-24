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

   public static StudioDocument fromFile(File file2, int index2, BlockEntry blockEntry) throws IOException {
      if (file2 != null && file2.isFile() && file2.length() <= 16777216L) {
         int max2 = Math.max(8, Math.min(96, index2));
         if (blockEntry == null || blockEntry.isAir()) {
            blockEntry = BlockEntry.parse("minecraft:stone");
         }

         String lowerCase = file2.getName().toLowerCase(Locale.ROOT);
         if (!lowerCase.endsWith(".png") && !lowerCase.endsWith(".jpg") && !lowerCase.endsWith(".jpeg")) {
            VoxelImports.Mesh mesh = new VoxelImports.Mesh();
            byte[] allBytes = Files.readAllBytes(file2.toPath());
            if (allBytes.length > 16777216) {
               throw new IOException("Файл завеликий");
            } else {
               if (lowerCase.endsWith(".obj")) {
                  obj(allBytes, mesh);
               } else {
                  if (!lowerCase.endsWith(".stl")) {
                     throw new IOException("Підтримуються OBJ, STL, PNG, JPG");
                  }

                  stl(allBytes, mesh);
               }

               return raster(mesh, file2.getName(), max2, blockEntry);
            }
         } else {
            return heightmap(file2, max2, blockEntry);
         }
      } else {
         throw new IOException("Файл відсутній або перевищує 16 МБ");
      }
   }

   private static StudioDocument heightmap(File file2, int index2, BlockEntry blockEntry) throws IOException {
      ImageInputStream imageInputStream = ImageIO.createImageInputStream(file2);

      StudioDocument studioDocument2;
      try {
         if (imageInputStream == null) {
            throw new IOException("Невідомий формат зображення");
         }

         Iterator imageReaders = ImageIO.getImageReaders(imageInputStream);
         if (!imageReaders.hasNext()) {
            throw new IOException("Невідомий формат зображення");
         }

         ImageReader next2 = (ImageReader)imageReaders.next();

         try {
            next2.setInput(imageInputStream, true, true);
            int width = next2.getWidth(0);
            int height = next2.getHeight(0);
            if (width < 1 || height < 1 || width > 4096 || height > 4096 || (long)width * height > 8000000L) {
               throw new IOException("Завелике зображення");
            }

            BufferedImage read2 = next2.read(0);
            int max2 = Math.max(1, Math.round((float)index2 * width / Math.max(width, height)));
            int max3 = Math.max(1, Math.round((float)index2 * height / Math.max(width, height)));
            int min2 = Math.min(64, index2);
            StudioDocument studioDocument = new StudioDocument(file2.getName(), max2, min2, max3);

            for (int index3 = 0; index3 < max2; index3++) {
               for (int index4 = 0; index4 < max3; index4++) {
                  int rgb = read2.getRGB(index3 * width / max2, index4 * height / max3);
                  double amount = 0.2126 * (rgb >> 16 & 0xFF) + 0.7152 * (rgb >> 8 & 0xFF) + 0.0722 * (rgb & 0xFF);
                  int round2 = (int)Math.round(amount * (min2 - 1) / 255.0);

                  for (int index5 = 0; index5 <= round2; index5++) {
                     studioDocument.setBlockRaw(index3, index5, index4, blockEntry);
                  }
               }
            }

            studioDocument2 = studioDocument;
         } finally {
            next2.dispose();
         }
      } catch (Throwable throwable2) {
         if (imageInputStream != null) {
            try {
               imageInputStream.close();
            } catch (Throwable throwable) {
               throwable2.addSuppressed(throwable);
            }
         }

         throw throwable2;
      }

      if (imageInputStream != null) {
         imageInputStream.close();
      }

      return studioDocument2;
   }

   private static double coord(String text) throws IOException {
      try {
         return checked(Double.parseDouble(text));
      } catch (NumberFormatException numberFormatException) {
         throw new IOException("Некоректна координата", numberFormatException);
      }
   }

   private static double checked(double amount) throws IOException {
      if (Double.isFinite(amount) && !(Math.abs(amount) > 1.0E12)) {
         return amount;
      } else {
         throw new IOException("Координата поза діапазоном");
      }
   }

   private static void obj(byte[] byteArray, VoxelImports.Mesh mesh) throws IOException {
      ArrayList arrayList = new ArrayList();
      BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(byteArray), StandardCharsets.UTF_8));

      String text;
      try {
         while ((text = bufferedReader.readLine()) != null) {
            int indexOf2 = text.indexOf(35);
            if (indexOf2 >= 0) {
               text = text.substring(0, indexOf2);
            }

            text = text.trim();
            if (text.length() > 65536) {
               throw new IOException("Завеликий рядок OBJ");
            }

            if (!text.isEmpty()) {
               String[] split2 = text.split("\\s+");
               if ("v".equals(split2[0])) {
                  if (split2.length < 4 || arrayList.size() >= 300000) {
                     throw new IOException("Некоректні вершини OBJ");
                  }

                  arrayList.add(new double[]{coord(split2[1]), coord(split2[2]), coord(split2[3])});
               } else if ("f".equals(split2[0])) {
                  if (split2.length < 4) {
                     throw new IOException("Некоректна грань OBJ");
                  }

                  double[] get2 = (double[])arrayList.get(index(split2[1], arrayList.size()));
                  double[] get3 = (double[])arrayList.get(index(split2[2], arrayList.size()));

                  for (int index2 = 3; index2 < split2.length; index2++) {
                     double[] get4 = (double[])arrayList.get(index(split2[index2], arrayList.size()));
                     mesh.add(get2, get3, get4);
                     get3 = get4;
                  }
               }
            }
         }
      } catch (Throwable throwable2) {
         try {
            bufferedReader.close();
         } catch (Throwable throwable) {
            throwable2.addSuppressed(throwable);
         }

         throw throwable2;
      }

      bufferedReader.close();
   }

   private static int index(String text, int index2) throws IOException {
      try {
         int indexOf2 = text.indexOf(47);
         int parseInt2 = Integer.parseInt(indexOf2 < 0 ? text : text.substring(0, indexOf2));
         int index3 = parseInt2 < 0 ? index2 + parseInt2 : parseInt2 - 1;
         if (index3 >= 0 && index3 < index2) {
            return index3;
         } else {
            throw new IOException("Вершина OBJ за межами");
         }
      } catch (NumberFormatException numberFormatException) {
         throw new IOException("Некоректний індекс OBJ", numberFormatException);
      }
   }

   private static void stl(byte[] byteArray, VoxelImports.Mesh mesh) throws IOException {
      if (byteArray.length >= 84) {
         ByteBuffer order2 = ByteBuffer.wrap(byteArray).order(ByteOrder.LITTLE_ENDIAN);
         long unsignedLong = Integer.toUnsignedLong(order2.getInt(80));
         if (84L + 50L * unsignedLong == byteArray.length) {
            if (unsignedLong > 100000L) {
               throw new IOException("Забагато граней STL");
            }

            order2.position(84);

            for (int index5 = 0; index5 < unsignedLong; index5++) {
               order2.position(order2.position() + 12);
               double[][] doubleArray2 = new double[3][3];

               for (int index3 = 0; index3 < 3; index3++) {
                  for (int index4 = 0; index4 < 3; index4++) {
                     doubleArray2[index3][index4] = checked(order2.getFloat());
                  }
               }

               order2.getShort();
               mesh.add(doubleArray2[0], doubleArray2[1], doubleArray2[2]);
            }

            return;
         }
      }

      BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(byteArray), StandardCharsets.US_ASCII));

      try {
         double[][] doubleArray = new double[3][];
         int index2 = 0;

         String text;
         while ((text = bufferedReader.readLine()) != null) {
            text = text.trim();
            if (text.length() > 65536) {
               throw new IOException("Завеликий рядок STL");
            }

            String[] split2 = text.split("\\s+");
            if ("vertex".equalsIgnoreCase(split2[0])) {
               if (split2.length != 4) {
                  throw new IOException("Некоректна вершина STL");
               }

               doubleArray[index2++] = new double[]{coord(split2[1]), coord(split2[2]), coord(split2[3])};
               if (index2 == 3) {
                  mesh.add(doubleArray[0], doubleArray[1], doubleArray[2]);
                  index2 = 0;
               }
            }
         }

         if (index2 != 0) {
            throw new IOException("Неповна грань STL");
         }
      } catch (Throwable throwable2) {
         try {
            bufferedReader.close();
         } catch (Throwable throwable) {
            throwable2.addSuppressed(throwable);
         }

         throw throwable2;
      }

      bufferedReader.close();
   }

   private static StudioDocument raster(VoxelImports.Mesh mesh, String text, int index2, BlockEntry blockEntry) throws IOException {
      if (mesh.triangles.isEmpty()) {
         throw new IOException("Файл не містить граней");
      } else {
         double[] doubleArray = new double[]{Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
         double[] doubleArray2 = new double[]{Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};

         for (double[] doubleArray3 : mesh.triangles) {
            for (int index3 = 0; index3 < 9; index3++) {
               int index4 = index3 % 3;
               doubleArray[index4] = Math.min(doubleArray[index4], doubleArray3[index3]);
               doubleArray2[index4] = Math.max(doubleArray2[index4], doubleArray3[index3]);
            }
         }

         double max3 = Math.max(doubleArray2[0] - doubleArray[0], Math.max(doubleArray2[1] - doubleArray[1], doubleArray2[2] - doubleArray[2]));
         if (max3 <= 0.0) {
            throw new IOException("Вироджена модель");
         } else {
            double amount4 = (index2 - 1) / max3;
            int[] intArray = new int[3];

            for (int index5 = 0; index5 < 3; index5++) {
               intArray[index5] = Math.max(1, Math.min(index2, 1 + (int)Math.ceil((doubleArray2[index5] - doubleArray[index5]) * amount4)));
            }

            StudioDocument studioDocument = new StudioDocument(text, intArray[0], intArray[1], intArray[2]);
            long time = 0L;

            for (double[] doubleArray4 : mesh.triangles) {
               for (int index6 = 0; index6 < 9; index6++) {
                  doubleArray4[index6] = (doubleArray4[index6] - doubleArray[index6 % 3]) * amount4;
               }

               double max4 = Math.max(dist(doubleArray4, 0, 3), Math.max(dist(doubleArray4, 0, 6), dist(doubleArray4, 3, 6)));
               int max2 = Math.max(1, (int)Math.ceil(max4 * 2.5));
               time += (max2 + 1L) * (max2 + 2L) / 2L;
               if (time > 16000000L) {
                  throw new IOException("Надто складна модель: зменшіть роздільність");
               }

               for (int index7 = 0; index7 <= max2; index7++) {
                  for (int index8 = 0; index8 <= max2 - index7; index8++) {
                     double amount = (double)index7 / max2;
                     double amount2 = (double)index8 / max2;
                     double amount3 = 1.0 - amount - amount2;
                     int round2 = (int)Math.round(amount * doubleArray4[0] + amount2 * doubleArray4[3] + amount3 * doubleArray4[6]);
                     int round3 = (int)Math.round(amount * doubleArray4[1] + amount2 * doubleArray4[4] + amount3 * doubleArray4[7]);
                     int round4 = (int)Math.round(amount * doubleArray4[2] + amount2 * doubleArray4[5] + amount3 * doubleArray4[8]);
                     studioDocument.setBlockRaw(round2, round3, round4, blockEntry);
                  }
               }
            }

            return studioDocument;
         }
      }
   }

   private static double dist(double[] doubleArray, int index2, int index3) {
      return Math.sqrt(Math.pow(doubleArray[index2] - doubleArray[index3], 2.0) + Math.pow(doubleArray[index2 + 1] - doubleArray[index3 + 1], 2.0) + Math.pow(doubleArray[index2 + 2] - doubleArray[index3 + 2], 2.0));
   }

   private static final class Mesh {
      final List<double[]> triangles = new ArrayList<>();

      private Mesh() {
      }

      void add(double[] doubleArray, double[] doubleArray2, double[] doubleArray3) throws IOException {
         if (this.triangles.size() >= 100000) {
            throw new IOException("Забагато граней (100 000)");
         } else {
            this.triangles.add(new double[]{doubleArray[0], doubleArray[1], doubleArray[2], doubleArray2[0], doubleArray2[1], doubleArray2[2], doubleArray3[0], doubleArray3[1], doubleArray3[2]});
         }
      }
   }
}
