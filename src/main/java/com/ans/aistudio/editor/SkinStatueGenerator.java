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

   public static StudioDocument buildFromImage(BufferedImage skin, String name) {
      if (skin.getWidth() < 64 || skin.getHeight() < 32) throw new IllegalArgumentException("Це не скін: потрібна картинка 64×32 або 64×64");
      if (skin.getWidth() > 64) {
         BufferedImage small = new BufferedImage(64, skin.getHeight() * 64 / skin.getWidth(), BufferedImage.TYPE_INT_ARGB);
         small.createGraphics().drawImage(skin, 0, 0, small.getWidth(), small.getHeight(), null);
         skin = small;
      }
      StudioDocument doc = new StudioDocument(name, 16, 32, 8);
      boolean tall = skin.getHeight() >= 64;
      // "slim" skins have arms three pixels wide and leave this column empty
      int arm = tall && skin.getRGB(54, 20) >>> 24 < 64 ? 3 : 4;
      // old skins draw the hat layer only when it is not a solid rectangle
      boolean hat = tall;
      for (int x = 32; x < 64 && !hat; x++) for (int y = 0; y < 16 && !hat; y++) hat = skin.getRGB(x, y) >>> 24 < 128;
      box(doc, skin, 4, 24, 0, 8, 8, 8, 0, 0, hat ? 32 : -1, 0, false);
      box(doc, skin, 4, 12, 2, 8, 12, 4, 16, 16, tall ? 16 : -1, 32, false);
      box(doc, skin, 4 - arm, 12, 2, arm, 12, 4, 40, 16, tall ? 40 : -1, 32, false);
      box(doc, skin, 4, 0, 2, 4, 12, 4, 0, 16, tall ? 0 : -1, 32, false);
      // old skins have one arm and one leg: the other side is their mirror image
      box(doc, skin, 12, 12, 2, arm, 12, 4, tall ? 32 : 40, tall ? 48 : 16, tall ? 48 : -1, 48, !tall);
      box(doc, skin, 8, 0, 2, 4, 12, 4, tall ? 16 : 0, tall ? 48 : 16, tall ? 0 : -1, 48, !tall);
      return doc;
   }

   /** One body part: {@code (u, v)} is its corner in the skin, {@code (ou, ov)} that of the layer worn over it. */
   private static void box(StudioDocument doc, BufferedImage skin, int x, int y, int z, int w, int h, int d, int u, int v, int ou, int ov, boolean mirror) {
      for (int i = 0; i < w; i++) {
         int px = x + (mirror ? w - 1 - i : i);
         for (int j = 0; j < h; j++) {
            put(doc, skin, px, y + h - 1 - j, z, u + d + i, v + d + j, ou, ov, u, v);
            put(doc, skin, x + (mirror ? i : w - 1 - i), y + h - 1 - j, z + d - 1, u + 2 * d + w + i, v + d + j, ou, ov, u, v);
         }
      }
      for (int i = 0; i < d; i++) for (int j = 0; j < h; j++) {
         put(doc, skin, x + (mirror ? w - 1 : 0), y + h - 1 - j, z + d - 1 - i, u + i, v + d + j, ou, ov, u, v);
         put(doc, skin, x + (mirror ? 0 : w - 1), y + h - 1 - j, z + i, u + d + w + i, v + d + j, ou, ov, u, v);
      }
      for (int i = 0; i < w; i++) for (int j = 0; j < d; j++) {
         int px = x + (mirror ? w - 1 - i : i);
         put(doc, skin, px, y + h - 1, z + j, u + d + i, v + j, ou, ov, u, v);
         put(doc, skin, px, y, z + j, u + d + w + i, v + j, ou, ov, u, v);
      }
   }

   private static void put(StudioDocument doc, BufferedImage skin, int x, int y, int z, int tx, int ty, int ou, int ov, int u, int v) {
      int rgb = skin.getRGB(tx, ty);
      if (ou >= 0) {
         int over = skin.getRGB(tx - u + ou, ty - v + ov);
         if (over >>> 24 >= 128) rgb = over;
      }
      // a see-through pixel would leave a hole: take the nearest one above or below in the skin
      for (int step = 1; rgb >>> 24 < 64 && step < 12; step++) {
         rgb = skin.getRGB(tx, Math.max(0, ty - step));
         if (rgb >>> 24 < 64) rgb = skin.getRGB(tx, Math.min(skin.getHeight() - 1, ty + step));
      }
      if (rgb >>> 24 >= 64) doc.setBlockRaw(x, y, z, PixelArtConverter.nearestBlock(rgb));
   }
}
