package com.ans.autobuilder.client;

import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketPublicDownloadChunk;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.SchematicGuard;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.client.Minecraft;

/** Assembles downloaded schematics and previews on the client. */
final class ClientDownloads {
   static void receive(PacketPublicDownloadChunk var1) {
      if (SchematicGuard.validateFilename(var1.fileName) != null || var1.data == null || var1.data.length > 65536) {
         return;
      } else if (var1.previewId == null || var1.previewId.isEmpty()) {
         synchronized (ClientPublicCache.DOWNLOAD_LOCK) {
            if (var1.isFirst) {
               ClientPublicCache.downloadBuffer = new ByteArrayOutputStream();
               ClientPublicCache.downloadFileName = var1.fileName;
               ClientPublicCache.downloadAuthor = var1.authorName;
               ClientPublicCache.lastDownloadError = null;
            }

            ByteArrayOutputStream var20 = ClientPublicCache.downloadBuffer;
            if (var20 == null || !var1.fileName.equals(ClientPublicCache.downloadFileName)) {
               return;
            } else if (var1.data.length > 4194304 - var20.size()) {
               ClientPublicCache.downloadBuffer = null;
               ClientPublicCache.lastDownloadError = "Файл перевищує ліміт";
               return;
            } else {
               var20.write(var1.data, 0, var1.data.length);
               if (var1.isLast) {
                  ClientPublicCache.downloadBuffer = null;

                  try {
                     byte[] var21 = var20.toByteArray();
                     SchematicGuard.validate(var1.fileName, var21);
                     Path var23 = new File(Minecraft.getMinecraft().mcDataDir, "schematics").toPath();
                     Files.createDirectories(var23);
                     String var24 = var1.fileName;
                     int var8 = var24.lastIndexOf(46);

                     for (int var9 = 1; var9 <= 1000; var9++) {
                        String var10 = var9 == 1 ? var24 : var24.substring(0, var8) + " (" + var9 + ")" + var24.substring(var8);
                        Path var11 = var23.resolve(var10);

                        try {
                           Files.write(var11, var21, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                           ModConfig.saveSchematicAuthor(var10, PublicSchematicManager.plain(var1.authorName, 32));
                           ClientPublicCache.lastDownloadedFile = var10;
                           ClientPublicCache.lastDownloadedAuthor = var1.authorName;
                           ClientPublicCache.lastDownloadCompletedMs = System.currentTimeMillis();
                           return;
                        } catch (FileAlreadyExistsException var16) {
                        }
                     }

                     ClientPublicCache.lastDownloadError = "Немає вільного імені файлу";
                  } catch (Exception var17) {
                     ClientPublicCache.lastDownloadError = "Не вдалося зберегти схему";
                  }
               }

               return;
            }
         }
      } else if (!PublicSchematicManager.validId(var1.previewId)) {
         return;
      } else {
         synchronized (ClientPublicCache.PREVIEW_LOCK) {
            if (var1.isFirst) {
               ClientPublicCache.previewBuffer = new ByteArrayOutputStream();
               ClientPublicCache.previewBufferId = var1.previewId;
            }

            ByteArrayOutputStream var4 = ClientPublicCache.previewBuffer;
            if (var4 == null || !var1.previewId.equals(ClientPublicCache.previewBufferId)) {
               return;
            } else if (var1.data.length > 4194304 - var4.size()) {
               ClientPublicCache.previewBuffer = null;
               ClientPublicCache.previewBufferId = null;
               return;
            } else {
               var4.write(var1.data, 0, var1.data.length);
               if (var1.isLast) {
                  ClientPublicCache.previewBuffer = null;
                  ClientPublicCache.previewBufferId = null;
                  boolean var5 = false;

                  for (ClientPublicCache.PublicItem var7 : ClientPublicCache.items) {
                     if (var1.previewId.equals(var7.id)) {
                        var5 = true;
                        break;
                     }
                  }

                  if (var5) {
                     try {
                        byte[] var22 = var4.toByteArray();
                        SchematicGuard.validate(var1.fileName, var22);
                        ClientPublicCache.putPreviewBytes(var1.previewId, var22);
                     } catch (IOException var14) {
                     }
                  }
               }

               return;
            }
         }
      }
   }
}
