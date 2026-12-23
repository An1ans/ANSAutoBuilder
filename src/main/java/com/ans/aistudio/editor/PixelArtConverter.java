package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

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

   public static BlockEntry nearestBlock(int var0) {
      int var1 = var0 >> 16 & 0xFF;
      int var2 = var0 >> 8 & 0xFF;
      int var3 = var0 & 0xFF;
      return BlockEntry.parse(nearestSwatch(var1, var2, var3).spec);
   }

   private static PixelArtConverter.Swatch nearestSwatch(int var0, int var1, int var2) {
      PixelArtConverter.Swatch var3 = PALETTE[0];
      int var4 = Integer.MAX_VALUE;

      for (PixelArtConverter.Swatch var8 : PALETTE) {
         int var9 = var0 - var8.r;
         int var10 = var1 - var8.g;
         int var11 = var2 - var8.b;
         int var12 = var9 * var9 * 3 + var10 * var10 * 4 + var11 * var11 * 2;
         if (var12 < var4) {
            var4 = var12;
            var3 = var8;
         }
      }

      return var3;
   }

   public static StudioDocument convert(File var0, int var1, boolean var2, boolean var3) throws Exception {
      BufferedImage var4 = ImageIO.read(var0);
      if (var4 == null) {
         throw new IllegalArgumentException("Не вдалося прочитати зображення");
      } else {
         int var5 = Math.max(8, Math.min(96, var1));
         double var6 = (double)var5 / Math.max(var4.getWidth(), var4.getHeight());
         int var8 = Math.max(1, (int)Math.round(var4.getWidth() * var6));
         int var9 = Math.max(1, (int)Math.round(var4.getHeight() * var6));
         BufferedImage var10 = new BufferedImage(var8, var9, 2);
         Graphics2D var11 = var10.createGraphics();
         var11.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
         var11.drawImage(var4, 0, 0, var8, var9, null);
         var11.dispose();
         float[][][] var12 = new float[var9][var8][3];
         boolean[][] var13 = new boolean[var9][var8];

         for (int var14 = 0; var14 < var9; var14++) {
            for (int var15 = 0; var15 < var8; var15++) {
               int var16 = var10.getRGB(var15, var14);
               var13[var14][var15] = (var16 >>> 24 & 0xFF) >= 64;
               var12[var14][var15][0] = var16 >> 16 & 0xFF;
               var12[var14][var15][1] = var16 >> 8 & 0xFF;
               var12[var14][var15][2] = var16 & 0xFF;
            }
         }

         String var26 = (var2 ? "MapArt_" : "PixelArt_") + var0.getName().replaceAll("\\.[^.]+$", "");
         StudioDocument var27 = var2 ? new StudioDocument(var26, var8, 1, var9) : new StudioDocument(var26, var8, var9, 1);

         for (int var28 = 0; var28 < var9; var28++) {
            for (int var17 = 0; var17 < var8; var17++) {
               if (var13[var28][var17]) {
                  int var18 = clamp(var12[var28][var17][0]);
                  int var19 = clamp(var12[var28][var17][1]);
                  int var20 = clamp(var12[var28][var17][2]);
                  PixelArtConverter.Swatch var21 = nearestSwatch(var18, var19, var20);
                  BlockEntry var22 = BlockEntry.parse(var21.spec);
                  if (var2) {
                     var27.setBlockRaw(var17, 0, var28, var22);
                  } else {
                     var27.setBlockRaw(var17, var9 - 1 - var28, 0, var22);
                  }

                  if (var3) {
                     float var23 = var18 - var21.r;
                     float var24 = var19 - var21.g;
                     float var25 = var20 - var21.b;
                     distribute(var12, var17 + 1, var28, var23, var24, var25, 0.4375F, var8, var9);
                     distribute(var12, var17 - 1, var28 + 1, var23, var24, var25, 0.1875F, var8, var9);
                     distribute(var12, var17, var28 + 1, var23, var24, var25, 0.3125F, var8, var9);
                     distribute(var12, var17 + 1, var28 + 1, var23, var24, var25, 0.0625F, var8, var9);
                  }
               }
            }
         }

         return var27;
      }
   }

   private static void distribute(float[][][] var0, int var1, int var2, float var3, float var4, float var5, float var6, int var7, int var8) {
      if (var1 >= 0 && var1 < var7 && var2 >= 0 && var2 < var8) {
         var0[var2][var1][0] = var0[var2][var1][0] + var3 * var6;
         var0[var2][var1][1] = var0[var2][var1][1] + var4 * var6;
         var0[var2][var1][2] = var0[var2][var1][2] + var5 * var6;
      }
   }

   private static int clamp(float var0) {
      return Math.max(0, Math.min(255, Math.round(var0)));
   }

   private static class Swatch {
      final String spec;
      final int r;
      final int g;
      final int b;

      Swatch(String var1, int var2, int var3, int var4) {
         this.spec = var1;
         this.r = var2;
         this.g = var3;
         this.b = var4;
      }
   }
}
