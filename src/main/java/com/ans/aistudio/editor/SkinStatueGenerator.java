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

   public static StudioDocument fromUsername(String var0) throws Exception {
      String var1 = var0 == null ? "" : var0.trim().replaceAll("[^a-zA-Z0-9_]", "");
      if (var1.isEmpty() || var1.length() > 16) {
         throw new IllegalArgumentException("Введи коректний нікнейм (1-16 символів)");
      } else {
         URL var2 = new URL("https://minotar.net/skin/" + var1);
         HttpURLConnection var3 = (HttpURLConnection)var2.openConnection();
         try {
            var3.setConnectTimeout(10000);
            var3.setReadTimeout(15000);
            var3.setRequestProperty("User-Agent", "ANS-AI-Studio/3.1");
            BufferedImage var4;
            try (java.io.InputStream in = var3.getInputStream()) {
               var4 = readBounded(in);
            }
            if (var4 == null) {
               throw new IllegalArgumentException("Не вдалося завантажити скін: " + var1);
            } else {
               return buildFromImage(var4, "Statue_" + var1);
            }
         } finally {
            var3.disconnect();
         }
      }
   }

   public static StudioDocument fromFile(File var0) throws Exception {
      BufferedImage var1 = readBounded(var0);
      if (var1 == null) {
         throw new IllegalArgumentException("Не вдалося прочитати PNG скіна");
      } else {
         return buildFromImage(var1, "Statue_" + var0.getName().replaceAll("\\.[^.]+$", ""));
      }
   }

   private static StudioDocument buildFromImage(BufferedImage var0, String var1) {
      StudioDocument var2 = new StudioDocument(var1, 16, 32, 8);
      boolean var3 = var0.getHeight() >= 64;
      drawBox(var2, var0, 0, 0, 2, 4, 12, 4, 4, 20, 0, 20, 8, 20, 12, 20, 4, 16, 8, 16);
      if (var3) {
         drawBox(var2, var0, 8, 0, 2, 4, 12, 4, 20, 52, 16, 52, 24, 52, 28, 52, 20, 48, 24, 48);
      } else {
         drawBox(var2, var0, 8, 0, 2, 4, 12, 4, 4, 20, 0, 20, 8, 20, 12, 20, 4, 16, 8, 16);
      }

      drawBox(var2, var0, 4, 12, 2, 8, 12, 4, 20, 20, 16, 20, 28, 20, 32, 20, 20, 16, 28, 16);
      drawBox(var2, var0, 0, 12, 2, 4, 12, 4, 44, 20, 40, 20, 48, 20, 52, 20, 44, 16, 48, 16);
      if (var3) {
         drawBox(var2, var0, 12, 12, 2, 4, 12, 4, 36, 52, 32, 52, 40, 52, 44, 52, 36, 48, 40, 48);
      } else {
         drawBox(var2, var0, 12, 12, 2, 4, 12, 4, 44, 20, 40, 20, 48, 20, 52, 20, 44, 16, 48, 16);
      }

      drawBox(var2, var0, 4, 24, 0, 8, 8, 8, 8, 8, 0, 8, 16, 8, 24, 8, 8, 0, 16, 0);
      return var2;
   }

   private static void drawBox(
      StudioDocument var0,
      BufferedImage var1,
      int var2,
      int var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      int var12,
      int var13,
      int var14,
      int var15,
      int var16,
      int var17,
      int var18,
      int var19
   ) {
      for (int var20 = 0; var20 < var5; var20++) {
         for (int var21 = 0; var21 < var6; var21++) {
            putPixel(var0, var1, var2 + var20, var3 + (var6 - 1 - var21), var4, var8 + var20, var9 + var21);
         }
      }

      for (int var22 = 0; var22 < var5; var22++) {
         for (int var27 = 0; var27 < var6; var27++) {
            putPixel(var0, var1, var2 + (var5 - 1 - var22), var3 + (var6 - 1 - var27), var4 + var7 - 1, var14 + var22, var15 + var27);
         }
      }

      for (int var23 = 0; var23 < var7; var23++) {
         for (int var28 = 0; var28 < var6; var28++) {
            putPixel(var0, var1, var2, var3 + (var6 - 1 - var28), var4 + (var7 - 1 - var23), var10 + var23, var11 + var28);
         }
      }

      for (int var24 = 0; var24 < var7; var24++) {
         for (int var29 = 0; var29 < var6; var29++) {
            putPixel(var0, var1, var2 + var5 - 1, var3 + (var6 - 1 - var29), var4 + var24, var12 + var24, var13 + var29);
         }
      }

      for (int var25 = 0; var25 < var5; var25++) {
         for (int var30 = 0; var30 < var7; var30++) {
            putPixel(var0, var1, var2 + var25, var3 + var6 - 1, var4 + var30, var16 + var25, var17 + var30);
         }
      }

      for (int var26 = 0; var26 < var5; var26++) {
         for (int var31 = 0; var31 < var7; var31++) {
            putPixel(var0, var1, var2 + var26, var3, var4 + var31, var18 + var26, var19 + var31);
         }
      }
   }

   private static void putPixel(StudioDocument var0, BufferedImage var1, int var2, int var3, int var4, int var5, int var6) {
      if (var5 >= 0 && var6 >= 0 && var5 < var1.getWidth() && var6 < var1.getHeight()) {
         int var7 = var1.getRGB(var5, var6);
         if ((var7 >>> 24 & 0xFF) >= 64) {
            BlockEntry var8 = PixelArtConverter.nearestBlock(var7);
            var0.setBlockRaw(var2, var3, var4, var8);
         }
      }
   }
}
