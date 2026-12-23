package com.ans.aistudio.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Files;
import java.util.Locale;
import java.util.UUID;

public final class SchematicDownload {
   private static final int MAX_REDIRECTS = 3;
   private static final long MAX_CACHE = 268435456L;

   private SchematicDownload() {
   }

   public static void validateURL(URL var0) throws IOException {
      if ("https".equalsIgnoreCase(var0.getProtocol())
         && var0.getUserInfo() == null
         && !var0.getHost().isEmpty()
         && (var0.getPort() == -1 || var0.getPort() == 443)) {
         for (InetAddress var4 : InetAddress.getAllByName(var0.getHost())) {
            byte[] var5 = var4.getAddress();
            boolean var6 = var5.length == 4
                  && (
                     (var5[0] & 255) == 0
                        || (var5[0] & 255) == 100 && (var5[1] & 255) >= 64 && (var5[1] & 255) <= 127
                        || (var5[0] & 255) >= 224
                        || (var5[0] & 255) == 169 && (var5[1] & 255) == 254
                  )
               || var5.length == 16 && (var5[0] & 254) == 252;
            if (var6
               || var4.isAnyLocalAddress()
               || var4.isLoopbackAddress()
               || var4.isLinkLocalAddress()
               || var4.isSiteLocalAddress()
               || var4.isMulticastAddress()) {
               throw new IOException("Приватна адреса заборонена");
            }
         }
      } else {
         throw new IOException("Потрібне загальнодоступне HTTPS посилання без облікових даних");
      }
   }

   public static synchronized File cacheLocal(File var0, File var1) throws IOException {
      if (!var0.isFile() || var0.length() > 33554432L || !SchematicImport.supports(var0.getName())) {
         throw new IOException("Некоректний файл");
      } else if (!var1.isDirectory() && !var1.mkdirs()) {
         throw new IOException("Не вдалося створити кеш");
      } else if (var0.getCanonicalFile().getParentFile().equals(var1.getCanonicalFile())) {
         return var0;
      } else {
         long var2 = 0L;
         File[] var4 = var1.listFiles();
         if (var4 != null) {
            for (File var8 : var4) {
               if (var8.isFile()) {
                  var2 += var8.length();
               }
            }
         }

         if (var2 + var0.length() > 268435456L) {
            throw new IOException("Кеш заповнено (256 МіБ)");
         } else {
            String var25 = var0.getName().replaceAll("[^\\p{L}\\p{N}._-]", "_");
            if (var25.length() > 120) {
               String var26 = var25.substring(var25.lastIndexOf(46));
               var25 = var25.substring(0, 100) + var26;
            }

            File var27 = File.createTempFile("local-", ".part", var1);
            boolean var28 = false;

            File var31;
            try {
               long var29 = 0L;
               FileInputStream var10 = new FileInputStream(var0);

               try {
                  FileOutputStream var11 = new FileOutputStream(var27);

                  try {
                     byte[] var12 = new byte[8192];

                     int var13;
                     while ((var13 = var10.read(var12)) != -1) {
                        var29 += var13;
                        if (var29 > 33554432L || var2 + var29 > 268435456L || Thread.currentThread().isInterrupted()) {
                           throw new IOException("Ліміт кешу або переривання");
                        }

                        var11.write(var12, 0, var13);
                     }
                  } catch (Throwable var22) {
                     try {
                        var11.close();
                     } catch (Throwable var21) {
                        var22.addSuppressed(var21);
                     }

                     throw var22;
                  }

                  var11.close();
               } catch (Throwable var23) {
                  try {
                     var10.close();
                  } catch (Throwable var20) {
                     var23.addSuppressed(var20);
                  }

                  throw var23;
               }

               var10.close();
               SafeNbt.read(var27);
               File var30 = new File(var1, UUID.randomUUID().toString().substring(0, 8) + "-" + var25);
               Files.move(var27.toPath(), var30.toPath());
               var28 = true;
               var31 = var30;
            } finally {
               if (!var28) {
                  var27.delete();
               }
            }

            return var31;
         }
      }
   }

   public static synchronized File download(String var0, File var1) throws IOException {
      URL var2 = new URL(var0.trim());
      String var3 = var2.getPath();
      String var4 = var3.substring(var3.lastIndexOf(47) + 1).replaceAll("[^A-Za-z0-9._-]", "_");
      if (var4.length() > 120 || !SchematicImport.supports(var4)) {
         throw new IOException("Посилання має вести на .schematic, .schem, .litematic або .nbt");
      } else if (!var1.isDirectory() && !var1.mkdirs()) {
         throw new IOException("Не вдалося створити кеш");
      } else {
         long var5 = 0L;
         File[] var7 = var1.listFiles();
         if (var7 != null) {
            for (File var11 : var7) {
               if (var11.isFile()) {
                  var5 += var11.length();
               }
            }
         }

         File var42 = File.createTempFile("ans-", ".part", var1);
         boolean var43 = false;

         try {
            for (int var44 = 0; var44 <= 3; var44++) {
               validateURL(var2);
               HttpURLConnection var45 = (HttpURLConnection)var2.openConnection(Proxy.NO_PROXY);
               var45.setInstanceFollowRedirects(false);
               var45.setConnectTimeout(8000);
               var45.setReadTimeout(10000);
               var45.setRequestProperty("User-Agent", "ANS-AutoBuilder/5.0 user-download");
               var45.setRequestProperty("Accept", "application/octet-stream,*/*");

               try {
                  int var12 = var45.getResponseCode();
                  if (var12 < 300 || var12 >= 400) {
                     if (var12 != 200) {
                        throw new IOException("HTTP " + var12 + (var12 == 503 ? " — сервіс тимчасово недоступний" : (var12 == 429 ? " — ліміт запитів" : "")));
                     }

                     String var46 = var45.getContentType();
                     if (var46 != null && var46.toLowerCase(Locale.ROOT).contains("text/html")) {
                        throw new IOException("Посилання повернуло вебсторінку, а не схему");
                     }

                     if (var45.getContentLengthLong() > 33554432L) {
                        throw new IOException("Завантаження більше 32 МіБ");
                     }

                     long var14 = 0L;
                     long var16 = System.nanoTime() + 90000000000L;
                     InputStream var18 = var45.getInputStream();

                     try {
                        FileOutputStream var19 = new FileOutputStream(var42);

                        try {
                           byte[] var20 = new byte[8192];

                           int var21;
                           while ((var21 = var18.read(var20)) != -1) {
                              var14 += var21;
                              if (var14 > 33554432L || var14 + var5 > 268435456L) {
                                 throw new IOException("Ліміт файлу/кешу (32/256 МіБ)");
                              }

                              if (System.nanoTime() > var16 || Thread.currentThread().isInterrupted()) {
                                 throw new IOException("Завантаження перервано");
                              }

                              var19.write(var20, 0, var21);
                           }
                        } catch (Throwable var38) {
                           try {
                              var19.close();
                           } catch (Throwable var37) {
                              var38.addSuppressed(var37);
                           }

                           throw var38;
                        }

                        var19.close();
                     } catch (Throwable var39) {
                        if (var18 != null) {
                           try {
                              var18.close();
                           } catch (Throwable var36) {
                              var39.addSuppressed(var36);
                           }
                        }

                        throw var39;
                     }

                     if (var18 != null) {
                        var18.close();
                     }

                     SafeNbt.read(var42);
                     File var47 = new File(var1, UUID.randomUUID().toString().substring(0, 8) + "-" + var4);
                     Files.move(var42.toPath(), var47.toPath());
                     var43 = true;
                     return var47;
                  }

                  String var13 = var45.getHeaderField("Location");
                  if (var13 == null) {
                     throw new IOException("HTTP " + var12);
                  }

                  var2 = new URL(var2, var13);
               } finally {
                  var45.disconnect();
               }
            }

            throw new IOException("Надто багато перенаправлень");
         } finally {
            if (!var43) {
               var42.delete();
            }
         }
      }
   }
}
