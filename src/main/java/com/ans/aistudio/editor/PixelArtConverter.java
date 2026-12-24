package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

public final class PixelArtConverter {
   private static final PixelArtConverter.Swatch[] PALETTE = new PixelArtConverter.Swatch[]{
      new PixelArtConverter.Swatch("minecraft:wool:0", 233, 236, 236),
      new PixelArtConverter.Swatch("minecraft:wool:1", 240, 118, 19),
      new PixelArtConverter.Swatch("minecraft:wool:2", 189, 68, 179),
      new PixelArtConverter.Swatch("minecraft:wool:3", 58, 175, 217),
      new PixelArtConverter.Swatch("minecraft:wool:4", 248, 198, 39),
      new PixelArtConverter.Swatch("minecraft:wool:5", 112, 185, 25),
      new PixelArtConverter.Swatch("minecraft:wool:6", 237, 141, 172),
      new PixelArtConverter.Swatch("minecraft:wool:7", 62, 68, 71),
      new PixelArtConverter.Swatch("minecraft:wool:8", 142, 142, 134),
      new PixelArtConverter.Swatch("minecraft:wool:9", 21, 137, 145),
      new PixelArtConverter.Swatch("minecraft:wool:10", 121, 42, 172),
      new PixelArtConverter.Swatch("minecraft:wool:11", 53, 57, 157),
      new PixelArtConverter.Swatch("minecraft:wool:12", 114, 71, 40),
      new PixelArtConverter.Swatch("minecraft:wool:13", 84, 109, 27),
      new PixelArtConverter.Swatch("minecraft:wool:14", 161, 39, 34),
      new PixelArtConverter.Swatch("minecraft:wool:15", 20, 21, 25),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:0", 209, 178, 161),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:1", 161, 83, 37),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:4", 186, 133, 35),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:9", 86, 91, 91),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:12", 77, 51, 35),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:14", 143, 61, 46),
      new PixelArtConverter.Swatch("minecraft:stained_hardened_clay:15", 37, 22, 16),
      new PixelArtConverter.Swatch("minecraft:stone", 125, 125, 125),
      new PixelArtConverter.Swatch("minecraft:stonebrick", 122, 121, 122),
      new PixelArtConverter.Swatch("minecraft:quartz_block", 235, 229, 222),
      new PixelArtConverter.Swatch("minecraft:obsidian", 16, 13, 28),
      new PixelArtConverter.Swatch("minecraft:planks:0", 162, 130, 78),
      new PixelArtConverter.Swatch("minecraft:planks:1", 114, 84, 48),
      new PixelArtConverter.Swatch("minecraft:iron_block", 220, 220, 220),
      new PixelArtConverter.Swatch("minecraft:gold_block", 246, 208, 61),
      new PixelArtConverter.Swatch("minecraft:lapis_block", 30, 67, 140),
      new PixelArtConverter.Swatch("minecraft:emerald_block", 42, 203, 87),
      new PixelArtConverter.Swatch("minecraft:diamond_block", 98, 237, 228),
      new PixelArtConverter.Swatch("minecraft:netherrack", 97, 38, 38),
      new PixelArtConverter.Swatch("minecraft:sandstone", 216, 203, 155),
      new PixelArtConverter.Swatch("minecraft:glowstone", 171, 131, 84)
   };

   private PixelArtConverter() {
   }

   public static BlockEntry nearestBlock(int index) {
      int index2 = index >> 16 & 0xFF;
      int index3 = index >> 8 & 0xFF;
      int index4 = index & 0xFF;
      return BlockEntry.parse(nearestSwatch(index2, index3, index4).spec);
   }

   private static PixelArtConverter.Swatch nearestSwatch(int index, int index2, int index3) {
      PixelArtConverter.Swatch swatch = PALETTE[0];
      int index4 = Integer.MAX_VALUE;

      for (PixelArtConverter.Swatch swatch2 : PALETTE) {
         int index5 = index - swatch2.r;
         int index6 = index2 - swatch2.g;
         int index7 = index3 - swatch2.b;
         int index8 = index5 * index5 * 3 + index6 * index6 * 4 + index7 * index7 * 2;
         if (index8 < index4) {
            index4 = index8;
            swatch = swatch2;
         }
      }

      return swatch;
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

      Swatch(String text, int index, int index2, int index3) {
         this.spec = text;
         this.r = index;
         this.g = index2;
         this.b = index3;
      }
   }
}
