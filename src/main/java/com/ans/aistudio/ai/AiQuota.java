package com.ans.aistudio.ai;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class AiQuota {
   private static final int MAGIC = 1095651668;
   private static Path state;
   private static long day = -1L;
   private static long requests;
   private static long units;
   private static long hits;
   private static long merged;
   private static boolean persistHealthy = true;
   private static final Map<String, Long> cooldowns = new LinkedHashMap<>(16, 0.75F, true);

   private AiQuota() {
   }

   public static synchronized void configure(File file2) {
      state = file2 == null ? null : file2.toPath().toAbsolutePath().resolveSibling("ans_ai_quota.state");
      day = -1L;
      units = 0L;
      requests = 0L;
      persistHealthy = true;
   }

   static MessageDigest digest() {
      try {
         return MessageDigest.getInstance("SHA-256");
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new IllegalStateException(noSuchAlgorithmException);
      }
   }

   static void putInt(MessageDigest messageDigest, int value2) {
      messageDigest.update((byte)(value2 >>> 24));
      messageDigest.update((byte)(value2 >>> 16));
      messageDigest.update((byte)(value2 >>> 8));
      messageDigest.update((byte)value2);
   }

   static void putString(MessageDigest messageDigest, String string3) {
      byte[] bytes2 = (string3 == null ? "" : string3).getBytes(StandardCharsets.UTF_8);
      putInt(messageDigest, bytes2.length);
      messageDigest.update(bytes2);
   }

   static String hex(byte[] byteArray) {
      StringBuilder stringBuilder = new StringBuilder(byteArray.length * 2);

      for (byte index2 : byteArray) {
         stringBuilder.append(String.format(Locale.ROOT, "%02x", index2 & 255));
      }

      return stringBuilder.toString();
   }

   static String hash(String... stringArray) {
      MessageDigest messageDigest = digest();

      for (String string3 : stringArray) {
         putString(messageDigest, string3);
      }

      return hex(messageDigest.digest());
   }

   private static long utcDay() {
      return System.currentTimeMillis() / 86400000L;
   }

   private static void roll() {
      long value2 = utcDay();
      if (day != value2) {
         day = value2;
         units = 0L;
         requests = 0L;
      }
   }

   private static void read() throws IOException {
      roll();
      if (state != null && Files.exists(state)) {
         DataInputStream dataInputStream = new DataInputStream(Files.newInputStream(state));

         try {
            if (dataInputStream.readInt() != 1095651668) {
               throw new IOException("Invalid quota state");
            }

            long value2 = dataInputStream.readLong();
            long value3 = dataInputStream.readLong();
            long value4 = dataInputStream.readLong();
            if (dataInputStream.read() != -1 || value3 < 0L || value4 < 0L || value2 > utcDay()) {
               throw new IOException("Invalid quota state");
            }

            if (value2 == utcDay()) {
               requests = Math.max(requests, value3);
               units = Math.max(units, value4);
            }
         } catch (Throwable throwable) {
            try {
               dataInputStream.close();
            } catch (Throwable throwable2) {
               throwable.addSuppressed(throwable2);
            }

            throw throwable;
         }

         dataInputStream.close();
      }
   }

   private static void write() throws IOException {
      if (state != null) {
         Path parent2 = state.getParent();
         Path path2 = Files.createTempFile(parent2, "ans_ai_quota-", ".tmp");

         try {
            DataOutputStream dataOutputStream = new DataOutputStream(Files.newOutputStream(path2));

            try {
               dataOutputStream.writeInt(1095651668);
               dataOutputStream.writeLong(day);
               dataOutputStream.writeLong(requests);
               dataOutputStream.writeLong(units);
            } catch (Throwable throwable) {
               try {
                  dataOutputStream.close();
               } catch (Throwable throwable2) {
                  throwable.addSuppressed(throwable2);
               }

               throw throwable;
            }

            dataOutputStream.close();
            FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);

            try {
               fileChannel.force(true);
            } catch (Throwable throwable3) {
               if (fileChannel != null) {
                  try {
                     fileChannel.close();
                  } catch (Throwable throwable4) {
                     throwable3.addSuppressed(throwable4);
                  }
               }

               throw throwable3;
            }

            if (fileChannel != null) {
               fileChannel.close();
            }

            try {
               Files.move(path2, state, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
               Files.move(path2, state, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            Files.deleteIfExists(path2);
         }
      }
   }

   private static void reserveCounters(int value2, int value3, long value4) throws Model.Failure {
      if (value2 > 0 && requests >= value2) {
         throw new Model.Failure("Добовий бюджет AI запитів вичерпано (" + requests + "/" + value2 + ")");
      } else if (value3 <= 0 || units < value3 && value4 <= value3 - units) {
         requests++;
         units += value4;
      } else {
         throw new Model.Failure("Добовий бюджет розрахункових вхідних одиниць AI вичерпано (" + units + "/" + value3 + ")");
      }
   }

   static synchronized void reserve(int value2, int value3, long value4) throws Model.Failure {
      roll();
      if (value4 < 0L) {
         throw new IllegalArgumentException("inputUnits");
      } else if (state == null) {
         reserveCounters(value2, value3, value4);
      } else {
         boolean flag = false;

         try {
            Files.createDirectories(state.getParent());
            FileChannel fileName2 = FileChannel.open(state.resolveSibling(state.getFileName() + ".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            try {
               FileLock fileLock = fileName2.tryLock();

               try {
                  if (fileLock == null) {
                     throw new IOException("quota lock busy");
                  }

                  read();
                  reserveCounters(value2, value3, value4);
                  flag = true;
                  write();
                  persistHealthy = true;
               } catch (Throwable throwable) {
                  if (fileLock != null) {
                     try {
                        fileLock.close();
                     } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                     }
                  }

                  throw throwable;
               }

               if (fileLock != null) {
                  fileLock.close();
               }
            } catch (Throwable throwable3) {
               if (fileName2 != null) {
                  try {
                     fileName2.close();
                  } catch (Throwable throwable4) {
                     throwable3.addSuppressed(throwable4);
                  }
               }

               throw throwable3;
            }

            if (fileName2 != null) {
               fileName2.close();
            }
         } catch (Model.Failure failure) {
            throw failure;
         } catch (RuntimeException | IOException iOException) {
            persistHealthy = false;
            if (value2 > 0 || value3 > 0) {
               throw new Model.Failure("Не вдалося безпечно зберегти локальний бюджет AI; перевір config");
            }

            if (!flag) {
               reserveCounters(0, 0, value4);
            }
         }
      }
   }

   static synchronized void checkCooldown(String string3, boolean flag) throws Model.Failure {
      if (flag) {
         Long longValue2 = cooldowns.get(string3);
         long value2 = System.currentTimeMillis();
         if (longValue2 != null && longValue2 > value2) {
            throw new Model.Failure("Cooldown: повтори через " + (longValue2 - value2 + 999L) / 1000L + " с");
         } else {
            if (longValue2 != null) {
               cooldowns.remove(string3);
            }
         }
      }
   }

   static synchronized void cooldown(String string3, boolean flag, Model.Failure failure) {
      if (flag && (failure.status == 429 || failure.status == 503 || failure.status == 502 || failure.status == 504)) {
         long value2 = failure.retryAfter >= 0 ? Math.max(1, failure.retryAfter) : (failure.status == 429 ? 60L : 15L);
         long value3 = System.currentTimeMillis() + value2 * 1000L;
         Long longValue2 = cooldowns.get(string3);
         cooldowns.put(string3, longValue2 == null ? value3 : Math.max(longValue2, value3));

         while (cooldowns.size() > 64) {
            cooldowns.remove(cooldowns.keySet().iterator().next());
         }
      }
   }

   static synchronized void hit() {
      hits++;
   }

   static synchronized void merged() {
      merged++;
   }

   public static synchronized String status() {
      try {
         read();
      } catch (IOException iOException) {
         persistHealthy = false;
      }

      int value2 = 0;
      long value3 = System.currentTimeMillis();

      for (long index2 : cooldowns.values()) {
         if (index2 > value3) {
            value2++;
         }
      }

      return "UTC-доба: "
         + requests
         + " зап. · "
         + units
         + " оцін. вх. од.\nКеш: "
         + hits
         + " · Дублі: "
         + merged
         + " · Пауза: "
         + value2
         + (persistHealthy ? "" : " · Локальний журнал недоступний");
   }
}
