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

   public static void validateURL(URL uRL2) throws IOException {
      if ("https".equalsIgnoreCase(uRL2.getProtocol())
         && uRL2.getUserInfo() == null
         && !uRL2.getHost().isEmpty()
         && (uRL2.getPort() == -1 || uRL2.getPort() == 443)) {
         for (InetAddress inetAddress : InetAddress.getAllByName(uRL2.getHost())) {
            byte[] address2 = inetAddress.getAddress();
            boolean flag33 = address2.length == 4
                  && (
                     (address2[0] & 255) == 0
                        || (address2[0] & 255) == 100 && (address2[1] & 255) >= 64 && (address2[1] & 255) <= 127
                        || (address2[0] & 255) >= 224
                        || (address2[0] & 255) == 169 && (address2[1] & 255) == 254
                  )
               || address2.length == 16 && (address2[0] & 254) == 252;
            if (flag33
               || inetAddress.isAnyLocalAddress()
               || inetAddress.isLoopbackAddress()
               || inetAddress.isLinkLocalAddress()
               || inetAddress.isSiteLocalAddress()
               || inetAddress.isMulticastAddress()) {
               throw new IOException("Приватна адреса заборонена");
            }
         }
      } else {
         throw new IOException("Потрібне загальнодоступне HTTPS посилання без облікових даних");
      }
   }

   public static synchronized File cacheLocal(File file11, File file12) throws IOException {
      if (!file11.isFile() || file11.length() > 33554432L || !SchematicImport.supports(file11.getName())) {
         throw new IOException("Некоректний файл");
      } else if (!file12.isDirectory() && !file12.mkdirs()) {
         throw new IOException("Не вдалося створити кеш");
      } else if (file11.getCanonicalFile().getParentFile().equals(file12.getCanonicalFile())) {
         return file11;
      } else {
         long value215 = 0L;
         File[] fileArray5 = file12.listFiles();
         if (fileArray5 != null) {
            for (File file13 : fileArray5) {
               if (file13.isFile()) {
                  value215 += file13.length();
               }
            }
         }

         if (value215 + file11.length() > 268435456L) {
            throw new IOException("Кеш заповнено (256 МіБ)");
         } else {
            String name8 = file11.getName().replaceAll("[^\\p{L}\\p{N}._-]", "_");
            if (name8.length() > 120) {
               String string89 = name8.substring(name8.lastIndexOf(46));
               name8 = name8.substring(0, 100) + string89;
            }

            File file14 = File.createTempFile("local-", ".part", file12);
            boolean flag33 = false;

            File file15;
            try {
               long value216 = 0L;
               FileInputStream fileInputStream = new FileInputStream(file11);

               try {
                  FileOutputStream fileOutputStream2 = new FileOutputStream(file14);

                  try {
                     byte[] byteArray4 = new byte[8192];

                     int value217;
                     while ((value217 = fileInputStream.read(byteArray4)) != -1) {
                        value216 += value217;
                        if (value216 > 33554432L || value215 + value216 > 268435456L || Thread.currentThread().isInterrupted()) {
                           throw new IOException("Ліміт кешу або переривання");
                        }

                        fileOutputStream2.write(byteArray4, 0, value217);
                     }
                  } catch (Throwable throwable21) {
                     try {
                        fileOutputStream2.close();
                     } catch (Throwable throwable22) {
                        throwable21.addSuppressed(throwable22);
                     }

                     throw throwable21;
                  }

                  fileOutputStream2.close();
               } catch (Throwable throwable23) {
                  try {
                     fileInputStream.close();
                  } catch (Throwable throwable24) {
                     throwable23.addSuppressed(throwable24);
                  }

                  throw throwable23;
               }

               fileInputStream.close();
               SafeNbt.read(file14);
               File file16 = new File(file12, UUID.randomUUID().toString().substring(0, 8) + "-" + name8);
               Files.move(file14.toPath(), file16.toPath());
               flag33 = true;
               file15 = file16;
            } finally {
               if (!flag33) {
                  file14.delete();
               }
            }

            return file15;
         }
      }
   }

   public static synchronized File download(String string89, File file11) throws IOException {
      URL uRL2 = new URL(string89.trim());
      String path6 = uRL2.getPath();
      String string90 = path6.substring(path6.lastIndexOf(47) + 1).replaceAll("[^A-Za-z0-9._-]", "_");
      if (string90.length() > 120 || !SchematicImport.supports(string90)) {
         throw new IOException("Посилання має вести на .schematic, .schem, .litematic або .nbt");
      } else if (!file11.isDirectory() && !file11.mkdirs()) {
         throw new IOException("Не вдалося створити кеш");
      } else {
         long value215 = 0L;
         File[] fileArray5 = file11.listFiles();
         if (fileArray5 != null) {
            for (File file12 : fileArray5) {
               if (file12.isFile()) {
                  value215 += file12.length();
               }
            }
         }

         File file13 = File.createTempFile("ans-", ".part", file11);
         boolean flag33 = false;

         try {
            for (int index292 = 0; index292 <= 3; index292++) {
               validateURL(uRL2);
               HttpURLConnection httpURLConnection4 = (HttpURLConnection)uRL2.openConnection(Proxy.NO_PROXY);
               httpURLConnection4.setInstanceFollowRedirects(false);
               httpURLConnection4.setConnectTimeout(8000);
               httpURLConnection4.setReadTimeout(10000);
               httpURLConnection4.setRequestProperty("User-Agent", "ANS-AutoBuilder/5.0 user-download");
               httpURLConnection4.setRequestProperty("Accept", "application/octet-stream,*/*");

               try {
                  int responseCode3 = httpURLConnection4.getResponseCode();
                  if (responseCode3 < 300 || responseCode3 >= 400) {
                     if (responseCode3 != 200) {
                        throw new IOException("HTTP " + responseCode3 + (responseCode3 == 503 ? " — сервіс тимчасово недоступний" : (responseCode3 == 429 ? " — ліміт запитів" : "")));
                     }

                     String contentType = httpURLConnection4.getContentType();
                     if (contentType != null && contentType.toLowerCase(Locale.ROOT).contains("text/html")) {
                        throw new IOException("Посилання повернуло вебсторінку, а не схему");
                     }

                     if (httpURLConnection4.getContentLengthLong() > 33554432L) {
                        throw new IOException("Завантаження більше 32 МіБ");
                     }

                     long value216 = 0L;
                     long value217 = System.nanoTime() + 90000000000L;
                     InputStream inputStream5 = httpURLConnection4.getInputStream();

                     try {
                        FileOutputStream fileOutputStream2 = new FileOutputStream(file13);

                        try {
                           byte[] byteArray4 = new byte[8192];

                           int value218;
                           while ((value218 = inputStream5.read(byteArray4)) != -1) {
                              value216 += value218;
                              if (value216 > 33554432L || value216 + value215 > 268435456L) {
                                 throw new IOException("Ліміт файлу/кешу (32/256 МіБ)");
                              }

                              if (System.nanoTime() > value217 || Thread.currentThread().isInterrupted()) {
                                 throw new IOException("Завантаження перервано");
                              }

                              fileOutputStream2.write(byteArray4, 0, value218);
                           }
                        } catch (Throwable throwable21) {
                           try {
                              fileOutputStream2.close();
                           } catch (Throwable throwable22) {
                              throwable21.addSuppressed(throwable22);
                           }

                           throw throwable21;
                        }

                        fileOutputStream2.close();
                     } catch (Throwable throwable23) {
                        if (inputStream5 != null) {
                           try {
                              inputStream5.close();
                           } catch (Throwable throwable24) {
                              throwable23.addSuppressed(throwable24);
                           }
                        }

                        throw throwable23;
                     }

                     if (inputStream5 != null) {
                        inputStream5.close();
                     }

                     SafeNbt.read(file13);
                     File file14 = new File(file11, UUID.randomUUID().toString().substring(0, 8) + "-" + string90);
                     Files.move(file13.toPath(), file14.toPath());
                     flag33 = true;
                     return file14;
                  }

                  String headerField3 = httpURLConnection4.getHeaderField("Location");
                  if (headerField3 == null) {
                     throw new IOException("HTTP " + responseCode3);
                  }

                  uRL2 = new URL(uRL2, headerField3);
               } finally {
                  httpURLConnection4.disconnect();
               }
            }

            throw new IOException("Надто багато перенаправлень");
         } finally {
            if (!flag33) {
               file13.delete();
            }
         }
      }
   }
}
