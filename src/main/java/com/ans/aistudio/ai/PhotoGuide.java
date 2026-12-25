package com.ans.aistudio.ai;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class PhotoGuide {
   static final String INSTRUCTIONS = "Rebuild the ONE main building or object shown in the attached photo as a Minecraft schematic. The last picture repeats the first with a 10x10 grid for measuring; the grid is not part of the building. Ignore sky, people, HUD and surroundings. Before you answer, count floors, windows per floor, roof type and steps, chimneys, entrance position, and estimate width:height from the grid and depth from the visible side. The photographed front is z=0, its left side is x=0. Match the colours of walls, trim and roof with 1.7.10 blocks. The silhouette and proportions must be recognisable. User wishes: ";

   private static BufferedImage picture(File file7) throws IOException {
      ImageInputStream imageInputStream = ImageIO.createImageInputStream(file7);

      BufferedImage bufferedImage;
      try {
         if (imageInputStream == null) {
            throw new IOException();
         }

         Iterator imageReaders = ImageIO.getImageReaders(imageInputStream);
         if (!imageReaders.hasNext()) {
            throw new AiHttp.Failure(AiHttp.Trouble.STOPPED, "Потрібен PNG або JPEG");
         }

         ImageReader imageReader = (ImageReader)imageReaders.next();

         try {
            imageReader.setInput(imageInputStream);
            int width10 = imageReader.getWidth(0);
            int height8 = imageReader.getHeight(0);
            if (width10 > 16384 || height8 > 16384 || (long)width10 * height8 > 40000000L) {
               throw new AiHttp.Failure(AiHttp.Trouble.STOPPED, "Зменш розміри фото");
            }

            int value195 = Math.max(1, (Math.max(width10, height8) + 1023) / 1024);
            ImageReadParam defaultReadParam = imageReader.getDefaultReadParam();
            defaultReadParam.setSourceSubsampling(value195, value195, 0, 0);
            bufferedImage = imageReader.read(0, defaultReadParam);
         } finally {
            imageReader.dispose();
         }
      } catch (Throwable throwable9) {
         if (imageInputStream != null) {
            try {
               imageInputStream.close();
            } catch (Throwable throwable10) {
               throwable9.addSuppressed(throwable10);
            }
         }

         throw throwable9;
      }

      if (imageInputStream != null) {
         imageInputStream.close();
      }

      BufferedImage plain = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), BufferedImage.TYPE_INT_RGB);
      Graphics2D graphics = plain.createGraphics();
      graphics.drawImage(bufferedImage, 0, 0, Color.WHITE, null);
      graphics.dispose();
      return plain;
   }

   /** Up to four photos as base64 JPEG, then the first one again with a measuring grid. */
   static List<String> encode(File[] files) throws IOException {
      List<String> result = new ArrayList<>();
      BufferedImage first = null;
      for (File file : files) {
         if (file.length() > 16777216L) throw new AiHttp.Failure(AiHttp.Trouble.STOPPED, "Фото більше 16 МБ");
         BufferedImage image = picture(file);
         if (first == null) first = image;
         result.add(jpeg(image));
         if (result.size() == 4) break;
      }
      Graphics2D graphics = first.createGraphics();
      for (int i = 1; i < 10; i++) {
         int x = first.getWidth() * i / 10, y = first.getHeight() * i / 10;
         graphics.setColor(new Color(0, 0, 0, 125));
         graphics.drawLine(x + 1, 0, x + 1, first.getHeight());
         graphics.drawLine(0, y + 1, first.getWidth(), y + 1);
         graphics.setColor(new Color(64, 255, 228, 170));
         graphics.drawLine(x, 0, x, first.getHeight());
         graphics.drawLine(0, y, first.getWidth(), y);
      }
      graphics.dispose();
      result.add(jpeg(first));
      return result;
   }

   /** The photo as rows of colour letters, so a model without eyes can follow its silhouette and colours. */
   static String mosaic(File file) throws IOException {
      BufferedImage image = picture(file);
      int side = Math.max(1, (Math.max(image.getWidth(), image.getHeight()) + 47) / 48);
      int columns = Math.max(1, image.getWidth() / side), rows = Math.max(1, image.getHeight() / side);
      int[][] cells = new int[rows][columns];
      List<int[]> palette = new ArrayList<>();
      for (int limit = 30; ; limit += 10) {
         palette.clear();
         for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
               int[] sum = new int[3];
               int count = 0;
               for (int y = row * side; y < Math.min(image.getHeight(), (row + 1) * side); y++) {
                  for (int x = column * side; x < Math.min(image.getWidth(), (column + 1) * side); x++) {
                     int rgb = image.getRGB(x, y);
                     sum[0] += rgb >> 16 & 255;
                     sum[1] += rgb >> 8 & 255;
                     sum[2] += rgb & 255;
                     count++;
                  }
               }
               int best = -1, distance = limit * limit * 3;
               for (int i = 0; i < palette.size(); i++) {
                  int[] colour = palette.get(i);
                  int off = 0;
                  for (int k = 0; k < 3; k++) off += (colour[k] - sum[k] / count) * (colour[k] - sum[k] / count);
                  if (off < distance) {
                     distance = off;
                     best = i;
                  }
               }
               if (best < 0) {
                  best = palette.size();
                  palette.add(new int[]{sum[0] / count, sum[1] / count, sum[2] / count});
               }
               cells[row][column] = best;
            }
         }
         if (palette.size() <= 14) break;
      }
      StringBuilder out = new StringBuilder("\nYou cannot see the photo itself. Here it is as a mosaic of ").append(columns).append('x').append(rows)
         .append(" square cells, top row first. Find the building in it by its outline; the border colours are usually sky and ground.\nColours:");
      for (int i = 0; i < palette.size(); i++) out.append(String.format(" %c=#%02x%02x%02x", 'A' + i, palette.get(i)[0], palette.get(i)[1], palette.get(i)[2]));
      for (int[] row : cells) {
         out.append('\n');
         for (int cell : row) out.append((char)('A' + cell));
      }
      return out.toString();
   }

   private static String jpeg(BufferedImage image) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      ImageIO.write(image, "jpg", out);
      return Base64.getEncoder().encodeToString(out.toByteArray());
   }
}
