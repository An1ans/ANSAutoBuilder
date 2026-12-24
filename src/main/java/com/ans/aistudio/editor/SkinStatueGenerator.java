package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class SkinStatueGenerator {
   /** ImageIO.read with the size checked from the header, so a tiny file cannot allocate gigabytes. */
   static BufferedImage readBounded(Object source) throws java.io.IOException {
      try (ImageInputStream in = ImageIO.createImageInputStream(source)) {
         java.util.Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
         if (readers == null || !readers.hasNext()) {
            return null;
         }

         ImageReader reader = readers.next();
         try {
            reader.setInput(in, true, true);
            if ((long)reader.getWidth(0) * reader.getHeight(0) > 16000000L) {
               throw new java.io.IOException("Завелике зображення");
            }

            return reader.read(0);
         } finally {
            reader.dispose();
         }
      }
   }

   private SkinStatueGenerator() {
   }

   public static StudioDocument fromUsername(String text) throws Exception {
      String text2 = text == null ? "" : text.trim().replaceAll("[^a-zA-Z0-9_]", "");
      if (text2.isEmpty() || text2.length() > 16) {
         throw new IllegalArgumentException("Введи коректний нікнейм (1-16 символів)");
      } else {
         URL url = new URL("https://minotar.net/skin/" + text2);
         HttpURLConnection openConnection2 = (HttpURLConnection)url.openConnection();
         try {
            openConnection2.setConnectTimeout(10000);
            openConnection2.setReadTimeout(15000);
            openConnection2.setRequestProperty("User-Agent", "ANS-AI-Studio/3.1");
            BufferedImage bufferedImage;
            try (java.io.InputStream in = openConnection2.getInputStream()) {
               bufferedImage = readBounded(in);
            }
            if (bufferedImage == null) {
               throw new IllegalArgumentException("Не вдалося завантажити скін: " + text2);
            } else {
               return buildFromImage(bufferedImage, "Statue_" + text2);
            }
         } finally {
            openConnection2.disconnect();
         }
      }
   }

   public static StudioDocument fromFile(File file) throws Exception {
      BufferedImage bounded = readBounded(file);
      if (bounded == null) {
         throw new IllegalArgumentException("Не вдалося прочитати PNG скіна");
      } else {
         return buildFromImage(bounded, "Statue_" + file.getName().replaceAll("\\.[^.]+$", ""));
      }
   }

   private static StudioDocument buildFromImage(BufferedImage bufferedImage, String text) {
      StudioDocument studioDocument = new StudioDocument(text, 16, 32, 8);
      boolean flag = bufferedImage.getHeight() >= 64;
      drawBox(studioDocument, bufferedImage, 0, 0, 2, 4, 12, 4, 4, 20, 0, 20, 8, 20, 12, 20, 4, 16, 8, 16);
      if (flag) {
         drawBox(studioDocument, bufferedImage, 8, 0, 2, 4, 12, 4, 20, 52, 16, 52, 24, 52, 28, 52, 20, 48, 24, 48);
      } else {
         drawBox(studioDocument, bufferedImage, 8, 0, 2, 4, 12, 4, 4, 20, 0, 20, 8, 20, 12, 20, 4, 16, 8, 16);
      }

      drawBox(studioDocument, bufferedImage, 4, 12, 2, 8, 12, 4, 20, 20, 16, 20, 28, 20, 32, 20, 20, 16, 28, 16);
      drawBox(studioDocument, bufferedImage, 0, 12, 2, 4, 12, 4, 44, 20, 40, 20, 48, 20, 52, 20, 44, 16, 48, 16);
      if (flag) {
         drawBox(studioDocument, bufferedImage, 12, 12, 2, 4, 12, 4, 36, 52, 32, 52, 40, 52, 44, 52, 36, 48, 40, 48);
      } else {
         drawBox(studioDocument, bufferedImage, 12, 12, 2, 4, 12, 4, 44, 20, 40, 20, 48, 20, 52, 20, 44, 16, 48, 16);
      }

      drawBox(studioDocument, bufferedImage, 4, 24, 0, 8, 8, 8, 8, 8, 0, 8, 16, 8, 24, 8, 8, 0, 16, 0);
      return studioDocument;
   }

   private static void drawBox(
      StudioDocument studioDocument,
      BufferedImage bufferedImage,
      int index,
      int index2,
      int index3,
      int index4,
      int index5,
      int index6,
      int index7,
      int index8,
      int index9,
      int index10,
      int index11,
      int index12,
      int index13,
      int index14,
      int index15,
      int index16,
      int index17,
      int index18
   ) {
      for (int index19 = 0; index19 < index4; index19++) {
         for (int index20 = 0; index20 < index5; index20++) {
            putPixel(studioDocument, bufferedImage, index + index19, index2 + (index5 - 1 - index20), index3, index7 + index19, index8 + index20);
         }
      }

      for (int index21 = 0; index21 < index4; index21++) {
         for (int index26 = 0; index26 < index5; index26++) {
            putPixel(studioDocument, bufferedImage, index + (index4 - 1 - index21), index2 + (index5 - 1 - index26), index3 + index6 - 1, index13 + index21, index14 + index26);
         }
      }

      for (int index22 = 0; index22 < index6; index22++) {
         for (int index27 = 0; index27 < index5; index27++) {
            putPixel(studioDocument, bufferedImage, index, index2 + (index5 - 1 - index27), index3 + (index6 - 1 - index22), index9 + index22, index10 + index27);
         }
      }

      for (int index23 = 0; index23 < index6; index23++) {
         for (int index28 = 0; index28 < index5; index28++) {
            putPixel(studioDocument, bufferedImage, index + index4 - 1, index2 + (index5 - 1 - index28), index3 + index23, index11 + index23, index12 + index28);
         }
      }

      for (int index24 = 0; index24 < index4; index24++) {
         for (int index29 = 0; index29 < index6; index29++) {
            putPixel(studioDocument, bufferedImage, index + index24, index2 + index5 - 1, index3 + index29, index15 + index24, index16 + index29);
         }
      }

      for (int index25 = 0; index25 < index4; index25++) {
         for (int index30 = 0; index30 < index6; index30++) {
            putPixel(studioDocument, bufferedImage, index + index25, index2, index3 + index30, index17 + index25, index18 + index30);
         }
      }
   }

   private static void putPixel(StudioDocument studioDocument, BufferedImage bufferedImage, int index, int index2, int index3, int index4, int index5) {
      if (index4 >= 0 && index5 >= 0 && index4 < bufferedImage.getWidth() && index5 < bufferedImage.getHeight()) {
         int rgb = bufferedImage.getRGB(index4, index5);
         if ((rgb >>> 24 & 0xFF) >= 64) {
            BlockEntry nearestBlock2 = PixelArtConverter.nearestBlock(rgb);
            studioDocument.setBlockRaw(index, index2, index3, nearestBlock2);
         }
      }
   }
}
