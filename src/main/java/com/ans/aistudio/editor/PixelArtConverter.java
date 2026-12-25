package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

public final class PixelArtConverter {
   // wool, clay and a few plain blocks only: noisy textures (glowstone, planks, ores) spoil a picture.
   // Colours are the average of the vanilla 1.7.10 textures.
   private static final String WOOL = "222,222,222 219,125,63 180,81,189 107,138,201 177,166,39 66,174,57 208,132,153 64,64,64 155,161,161 47,111,137 127,62,182 46,57,142 79,51,31 53,71,27 151,52,49 26,22,22";
   private static final String CLAY = "210,178,161 162,84,38 150,88,109 113,109,138 186,133,35 104,118,53 162,78,79 58,42,36 135,107,98 87,91,91 118,70,86 74,60,91 77,51,36 76,83,42 143,61,47 37,23,16";
   private static final java.util.List<Swatch> PALETTE = new java.util.ArrayList<>();

   static {
      row("minecraft:wool:", WOOL);
      row("minecraft:stained_hardened_clay:", CLAY);
      PALETTE.add(new Swatch("minecraft:hardened_clay", 151, 93, 67));
      PALETTE.add(new Swatch("minecraft:quartz_block", 236, 233, 226));
      PALETTE.add(new Swatch("minecraft:snow", 240, 251, 251));
      PALETTE.add(new Swatch("minecraft:coal_block", 19, 19, 19));
   }

   private static void row(String id, String colours) {
      int meta = 0;
      for (String c : colours.split(" ")) {
         String[] p = c.split(",");
         PALETTE.add(new Swatch(id + meta++, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])));
      }
   }

   private PixelArtConverter() {
   }

   public static BlockEntry nearestBlock(int index) {
      int index2 = index >> 16 & 0xFF;
      int index3 = index >> 8 & 0xFF;
      int index4 = index & 0xFF;
      return BlockEntry.parse(nearestSwatch(index2, index3, index4).spec);
   }

   private static PixelArtConverter.Swatch nearestSwatch(int r, int g, int b) {
      double[] want = lab(r, g, b);
      Swatch best = null;
      double distance = Double.MAX_VALUE;
      for (Swatch s : PALETTE) {
         double l = want[0] - s.lab[0], a = want[1] - s.lab[1], c = want[2] - s.lab[2];
         // hue matters more than lightness: a face must not turn grey or green
         double d = l * l + 2 * (a * a + c * c);
         if (d < distance) {
            distance = d;
            best = s;
         }
      }
      return best;
   }

   private static double[] lab(int r, int g, int b) {
      double lr = linear(r), lg = linear(g), lb = linear(b);
      double x = f((0.4124 * lr + 0.3576 * lg + 0.1805 * lb) / 0.95047), y = f(0.2126 * lr + 0.7152 * lg + 0.0722 * lb), z = f((0.0193 * lr + 0.1192 * lg + 0.9505 * lb) / 1.08883);
      return new double[]{116 * y - 16, 500 * (x - y), 200 * (y - z)};
   }

   private static double linear(int v) {
      double c = v / 255.0;
      return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
   }

   private static double f(double t) {
      return t > 0.008856 ? Math.cbrt(t) : 7.787 * t + 16.0 / 116;
   }

   public static StudioDocument convert(File file, int index, boolean flag, boolean flag2) throws Exception {
      BufferedImage bounded = SkinStatueGenerator.readBounded(file);
      if (bounded == null) {
         throw new IllegalArgumentException("Не вдалося прочитати зображення");
      } else {
         int max2 = Math.max(8, Math.min(96, index));
         double amount = (double)max2 / Math.max(bounded.getWidth(), bounded.getHeight());
         int max3 = Math.max(1, (int)Math.round(bounded.getWidth() * amount));
         int max4 = Math.max(1, (int)Math.round(bounded.getHeight() * amount));
         BufferedImage bufferedImage = new BufferedImage(max3, max4, 2);
         Graphics2D graphics = bufferedImage.createGraphics();
         graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
         graphics.drawImage(bounded, 0, 0, max3, max4, null);
         graphics.dispose();
         float[][][] floatArray = new float[max4][max3][3];
         boolean[][] booleanArray = new boolean[max4][max3];

         for (int index2 = 0; index2 < max4; index2++) {
            for (int index3 = 0; index3 < max3; index3++) {
               int rgb = bufferedImage.getRGB(index3, index2);
               booleanArray[index2][index3] = (rgb >>> 24 & 0xFF) >= 64;
               floatArray[index2][index3][0] = rgb >> 16 & 0xFF;
               floatArray[index2][index3][1] = rgb >> 8 & 0xFF;
               floatArray[index2][index3][2] = rgb & 0xFF;
            }
         }

         String text = (flag ? "MapArt_" : "PixelArt_") + file.getName().replaceAll("\\.[^.]+$", "");
         StudioDocument studioDocument = flag ? new StudioDocument(text, max3, 1, max4) : new StudioDocument(text, max3, max4, 1);

         for (int index5 = 0; index5 < max4; index5++) {
            for (int index4 = 0; index4 < max3; index4++) {
               if (booleanArray[index5][index4]) {
                  int clamp2 = clamp(floatArray[index5][index4][0]);
                  int clamp3 = clamp(floatArray[index5][index4][1]);
                  int clamp4 = clamp(floatArray[index5][index4][2]);
                  PixelArtConverter.Swatch nearestSwatch2 = nearestSwatch(clamp2, clamp3, clamp4);
                  BlockEntry parse2 = BlockEntry.parse(nearestSwatch2.spec);
                  if (flag) {
                     studioDocument.setBlockRaw(index4, 0, index5, parse2);
                  } else {
                     studioDocument.setBlockRaw(index4, max4 - 1 - index5, 0, parse2);
                  }

                  if (flag2) {
                     float scale = clamp2 - nearestSwatch2.r;
                     float scale2 = clamp3 - nearestSwatch2.g;
                     float scale3 = clamp4 - nearestSwatch2.b;
                     distribute(floatArray, index4 + 1, index5, scale, scale2, scale3, 0.4375F, max3, max4);
                     distribute(floatArray, index4 - 1, index5 + 1, scale, scale2, scale3, 0.1875F, max3, max4);
                     distribute(floatArray, index4, index5 + 1, scale, scale2, scale3, 0.3125F, max3, max4);
                     distribute(floatArray, index4 + 1, index5 + 1, scale, scale2, scale3, 0.0625F, max3, max4);
                  }
               }
            }
         }

         return studioDocument;
      }
   }

   private static void distribute(float[][][] floatArray, int index, int index2, float scale, float scale2, float scale3, float scale4, int index3, int index4) {
      if (index >= 0 && index < index3 && index2 >= 0 && index2 < index4) {
         floatArray[index2][index][0] = floatArray[index2][index][0] + scale * scale4;
         floatArray[index2][index][1] = floatArray[index2][index][1] + scale2 * scale4;
         floatArray[index2][index][2] = floatArray[index2][index][2] + scale3 * scale4;
      }
   }

   private static int clamp(float scale) {
      return Math.max(0, Math.min(255, Math.round(scale)));
   }

   private static class Swatch {
      final String spec;
      final int r;
      final int g;
      final int b;

      final double[] lab;

      Swatch(String text, int index, int index2, int index3) {
         this.lab = lab(index, index2, index3);
         this.spec = text;
         this.r = index;
         this.g = index2;
         this.b = index3;
      }
   }
}
