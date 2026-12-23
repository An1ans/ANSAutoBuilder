package com.ans.autobuilder.network;

import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.SchematicGuard;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.client.Minecraft;

public class PacketPublicDownloadChunk implements IMessage {
   public String fileName;
   public String authorName;
   public String previewId;
   public boolean isFirst;
   public boolean isLast;
   public byte[] data;

   public PacketPublicDownloadChunk() {
   }

   public PacketPublicDownloadChunk(String var1, String var2, String var3, boolean var4, boolean var5, byte[] var6) {
      this.fileName = var1;
      this.authorName = var2;
      this.previewId = var3;
      this.isFirst = var4;
      this.isLast = var5;
      this.data = var6;
   }

   public void fromBytes(ByteBuf var1) {
      this.fileName = ByteBufUtils.readUTF8String(var1);
      this.authorName = ByteBufUtils.readUTF8String(var1);
      this.previewId = ByteBufUtils.readUTF8String(var1);
      this.isFirst = var1.readBoolean();
      this.isLast = var1.readBoolean();
      int var2 = var1.readInt();
      if (var2 >= 0 && var2 <= var1.readableBytes() && var2 <= 1048576) {
         this.data = new byte[var2];
         if (var2 > 0) {
            var1.readBytes(this.data);
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk length");
      }
   }

   public void toBytes(ByteBuf var1) {
      ByteBufUtils.writeUTF8String(var1, this.fileName != null ? this.fileName : "");
      ByteBufUtils.writeUTF8String(var1, this.authorName != null ? this.authorName : "");
      ByteBufUtils.writeUTF8String(var1, this.previewId != null ? this.previewId : "");
      var1.writeBoolean(this.isFirst);
      var1.writeBoolean(this.isLast);
      var1.writeInt(this.data != null ? this.data.length : 0);
      if (this.data != null && this.data.length > 0) {
         var1.writeBytes(this.data);
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicDownloadChunk, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketPublicDownloadChunk var1, MessageContext var2) {
         if (SchematicGuard.validateFilename(var1.fileName) != null || var1.data == null || var1.data.length > 65536) {
            return null;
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
                  return null;
               } else if (var1.data.length > 4194304 - var20.size()) {
                  ClientPublicCache.downloadBuffer = null;
                  ClientPublicCache.lastDownloadError = "Файл перевищує ліміт";
                  return null;
               } else {
                  var20.write(var1.data, 0, var1.data.length);
                  if (var1.isLast) {
                     ClientPublicCache.downloadBuffer = null;

                     try {
                        byte[] var21 = var20.toByteArray();
                        SchematicGuard.validate(var1.fileName, var21);
                        Path var23 = new File(Minecraft.func_71410_x().field_71412_D, "schematics").toPath();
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
                              return null;
                           } catch (FileAlreadyExistsException var16) {
                           }
                        }

                        ClientPublicCache.lastDownloadError = "Немає вільного імені файлу";
                     } catch (Exception var17) {
                        ClientPublicCache.lastDownloadError = "Не вдалося зберегти схему";
                     }
                  }

                  return null;
               }
            }
         } else if (!PublicSchematicManager.validId(var1.previewId)) {
            return null;
         } else {
            synchronized (ClientPublicCache.PREVIEW_LOCK) {
               if (var1.isFirst) {
                  ClientPublicCache.previewBuffer = new ByteArrayOutputStream();
                  ClientPublicCache.previewBufferId = var1.previewId;
               }

               ByteArrayOutputStream var4 = ClientPublicCache.previewBuffer;
               if (var4 == null || !var1.previewId.equals(ClientPublicCache.previewBufferId)) {
                  return null;
               } else if (var1.data.length > 4194304 - var4.size()) {
                  ClientPublicCache.previewBuffer = null;
                  ClientPublicCache.previewBufferId = null;
                  return null;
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

                  return null;
               }
            }
         }
      }
   }
}
