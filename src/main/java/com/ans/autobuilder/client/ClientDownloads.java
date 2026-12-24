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
   static void receive(PacketPublicDownloadChunk packetPublicDownloadChunk) {
      if (SchematicGuard.validateFilename(packetPublicDownloadChunk.fileName) != null || packetPublicDownloadChunk.data == null || packetPublicDownloadChunk.data.length > 65536) {
         return;
      } else if (packetPublicDownloadChunk.previewId == null || packetPublicDownloadChunk.previewId.isEmpty()) {
         synchronized (ClientPublicCache.DOWNLOAD_LOCK) {
            if (packetPublicDownloadChunk.isFirst) {
               ClientPublicCache.downloadBuffer = new ByteArrayOutputStream();
               ClientPublicCache.downloadFileName = packetPublicDownloadChunk.fileName;
               ClientPublicCache.downloadAuthor = packetPublicDownloadChunk.authorName;
               ClientPublicCache.lastDownloadError = null;
            }

            ByteArrayOutputStream byteArrayOutputStream = ClientPublicCache.downloadBuffer;
            if (byteArrayOutputStream == null || !packetPublicDownloadChunk.fileName.equals(ClientPublicCache.downloadFileName)) {
               return;
            } else if (packetPublicDownloadChunk.data.length > 4194304 - byteArrayOutputStream.size()) {
               ClientPublicCache.downloadBuffer = null;
               ClientPublicCache.lastDownloadError = "Файл перевищує ліміт";
               return;
            } else {
               byteArrayOutputStream.write(packetPublicDownloadChunk.data, 0, packetPublicDownloadChunk.data.length);
               if (packetPublicDownloadChunk.isLast) {
                  ClientPublicCache.downloadBuffer = null;

                  try {
                     byte[] byteArray = byteArrayOutputStream.toByteArray();
                     SchematicGuard.validate(packetPublicDownloadChunk.fileName, byteArray);
                     Path path = new File(Minecraft.getMinecraft().mcDataDir, "schematics").toPath();
                     Files.createDirectories(path);
                     String text = packetPublicDownloadChunk.fileName;
                     int lastIndexOf2 = text.lastIndexOf(46);

                     for (int index = 1; index <= 1000; index++) {
                        String text2 = index == 1 ? text : text.substring(0, lastIndexOf2) + " (" + index + ")" + text.substring(lastIndexOf2);
                        Path path2 = path.resolve(text2);

                        try {
                           Files.write(path2, byteArray, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                           ModConfig.saveSchematicAuthor(text2, PublicSchematicManager.plain(packetPublicDownloadChunk.authorName, 32));
                           ClientPublicCache.lastDownloadedFile = text2;
                           ClientPublicCache.lastDownloadedAuthor = packetPublicDownloadChunk.authorName;
                           ClientPublicCache.lastDownloadCompletedMs = System.currentTimeMillis();
                           return;
                        } catch (FileAlreadyExistsException fileAlreadyExistsException) {
                        }
                     }

                     ClientPublicCache.lastDownloadError = "Немає вільного імені файлу";
                  } catch (Exception exception) {
                     ClientPublicCache.lastDownloadError = "Не вдалося зберегти схему";
                  }
               }

               return;
            }
         }
      } else if (!PublicSchematicManager.validId(packetPublicDownloadChunk.previewId)) {
         return;
      } else {
         synchronized (ClientPublicCache.PREVIEW_LOCK) {
            if (packetPublicDownloadChunk.isFirst) {
               ClientPublicCache.previewBuffer = new ByteArrayOutputStream();
               ClientPublicCache.previewBufferId = packetPublicDownloadChunk.previewId;
            }

            ByteArrayOutputStream byteArrayOutputStream2 = ClientPublicCache.previewBuffer;
            if (byteArrayOutputStream2 == null || !packetPublicDownloadChunk.previewId.equals(ClientPublicCache.previewBufferId)) {
               return;
            } else if (packetPublicDownloadChunk.data.length > 4194304 - byteArrayOutputStream2.size()) {
               ClientPublicCache.previewBuffer = null;
               ClientPublicCache.previewBufferId = null;
               return;
            } else {
               byteArrayOutputStream2.write(packetPublicDownloadChunk.data, 0, packetPublicDownloadChunk.data.length);
               if (packetPublicDownloadChunk.isLast) {
                  ClientPublicCache.previewBuffer = null;
                  ClientPublicCache.previewBufferId = null;
                  boolean flag = false;

                  for (ClientPublicCache.PublicItem publicItem : ClientPublicCache.items) {
                     if (packetPublicDownloadChunk.previewId.equals(publicItem.id)) {
                        flag = true;
                        break;
                     }
                  }

                  if (flag) {
                     try {
                        byte[] byteArray2 = byteArrayOutputStream2.toByteArray();
                        SchematicGuard.validate(packetPublicDownloadChunk.fileName, byteArray2);
                        ClientPublicCache.putPreviewBytes(packetPublicDownloadChunk.previewId, byteArray2);
                     } catch (IOException ioException) {
                     }
                  }
               }

               return;
            }
         }
      }
   }
}
