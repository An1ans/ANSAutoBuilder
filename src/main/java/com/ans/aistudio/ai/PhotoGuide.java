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

   public static JsonObject guide(File file7) throws IOException {
      ImageInputStream imageInputStream = ImageIO.createImageInputStream(file7);

      BufferedImage bufferedImage;
      try {
         if (imageInputStream == null) {
            throw new IOException();
         }

         Iterator imageReaders = ImageIO.getImageReaders(imageInputStream);
         if (!imageReaders.hasNext()) {
            throw new Model.Failure("Потрібен PNG або JPEG");
         }

         ImageReader imageReader = (ImageReader)imageReaders.next();

         try {
            imageReader.setInput(imageInputStream);
            int width10 = imageReader.getWidth(0);
            int height8 = imageReader.getHeight(0);
            if (width10 > 16384 || height8 > 16384 || (long)width10 * height8 > 40000000L) {
               throw new Model.Failure("Зменш розміри фото");
            }

            int value195 = Math.max(1, (Math.max(width10, height8) + 1279) / 1280);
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

      int width11 = bufferedImage.getWidth();
      int height9 = bufferedImage.getHeight();
      BufferedImage bufferedImage2 = new BufferedImage(width11, height9, 1);
      Graphics2D graphics2D = bufferedImage2.createGraphics();

      try {
         graphics2D.drawImage(bufferedImage, 0, 0, null);

         for (int index282 = 1; index282 < 10; index282++) {
            int value196 = width11 * index282 / 10;
            int value197 = height9 * index282 / 10;
            graphics2D.setColor(new Color(0, 0, 0, 125));
            graphics2D.drawLine(value196 + 1, 0, value196 + 1, height9);
            graphics2D.drawLine(0, value197 + 1, width11, value197 + 1);
            graphics2D.setColor(new Color(64, 255, 228, 170));
            graphics2D.drawLine(value196, 0, value196, height9);
            graphics2D.drawLine(0, value197, width11, value197);
         }
      } finally {
         graphics2D.dispose();
      }

      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      ImageIO.write(bufferedImage2, "jpg", byteArrayOutputStream);
      JsonObject jsonObject18 = new JsonObject();
      JsonObject jsonObject19 = new JsonObject();
      jsonObject18.addProperty("mimeType", "image/jpeg");
      jsonObject18.addProperty("data", Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray()));
      jsonObject19.add("inlineData", jsonObject18);
      return jsonObject19;
   }
}
