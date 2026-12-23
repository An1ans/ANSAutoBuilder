package com.ans.aistudio.ai;

import com.google.gson.JsonObject;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public final class PhotoGuide {
   static final String INSTRUCTIONS = "Reconstruct ONE building from the original and its duplicate with a 10x10 measurement grid. Ignore grid lines, HUD, sky, landscaping, players and perspective distortion. Infer facade width from repeated bays, door height and visible voxel edges. Respect explicit user dimensions. Estimate depth from side walls and foreshortening. Front faces z=0; +x right, +y up. Before writing JSON silently count floors, setbacks, roof steps, chimney positions, window spacing and entrance offsets. Match dominant and accent materials to 1.7.10. Use distinct hollow volumes, floors, then inset glazing, projecting trim and roof silhouette. Clear internal doorways and entrance last. Keep paths open and all geometry in bounds. User instructions: ";

   public static JsonObject guide(File var0) throws IOException {
      ImageInputStream var2 = ImageIO.createImageInputStream(var0);

      BufferedImage var1;
      try {
         if (var2 == null) {
            throw new IOException();
         }

         Iterator var3 = ImageIO.getImageReaders(var2);
         if (!var3.hasNext()) {
            throw new Model.Failure("Потрібен PNG або JPEG");
         }

         ImageReader var4 = (ImageReader)var3.next();

         try {
            var4.setInput(var2);
            int var5 = var4.getWidth(0);
            int var6 = var4.getHeight(0);
            if (var5 > 16384 || var6 > 16384 || (long)var5 * var6 > 40000000L) {
               throw new Model.Failure("Зменш розміри фото");
            }

            int var7 = Math.max(1, (Math.max(var5, var6) + 1279) / 1280);
            ImageReadParam var8 = var4.getDefaultReadParam();
            var8.setSourceSubsampling(var7, var7, 0, 0);
            var1 = var4.read(0, var8);
         } finally {
            var4.dispose();
         }
      } catch (Throwable var22) {
         if (var2 != null) {
            try {
               var2.close();
            } catch (Throwable var19) {
               var22.addSuppressed(var19);
            }
         }

         throw var22;
      }

      if (var2 != null) {
         var2.close();
      }

      int var23 = var1.getWidth();
      int var24 = var1.getHeight();
      BufferedImage var25 = new BufferedImage(var23, var24, 1);
      Graphics2D var26 = var25.createGraphics();

      try {
         var26.drawImage(var1, 0, 0, null);

         for (int var27 = 1; var27 < 10; var27++) {
            int var29 = var23 * var27 / 10;
            int var31 = var24 * var27 / 10;
            var26.setColor(new Color(0, 0, 0, 125));
            var26.drawLine(var29 + 1, 0, var29 + 1, var24);
            var26.drawLine(0, var31 + 1, var23, var31 + 1);
            var26.setColor(new Color(64, 255, 228, 170));
            var26.drawLine(var29, 0, var29, var24);
            var26.drawLine(0, var31, var23, var31);
         }
      } finally {
         var26.dispose();
      }

      ByteArrayOutputStream var28 = new ByteArrayOutputStream();
      ImageIO.write(var25, "jpg", var28);
      JsonObject var30 = new JsonObject();
      JsonObject var32 = new JsonObject();
      var30.addProperty("mimeType", "image/jpeg");
      var30.addProperty("data", Base64.getEncoder().encodeToString(var28.toByteArray()));
      var32.add("inlineData", var30);
      return var32;
   }
}
