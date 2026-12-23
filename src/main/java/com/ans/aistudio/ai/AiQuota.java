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

   public static synchronized void configure(File var0) {
      state = var0 == null ? null : var0.toPath().toAbsolutePath().resolveSibling("ans_ai_quota.state");
      day = -1L;
      units = 0L;
      requests = 0L;
      persistHealthy = true;
   }

   static MessageDigest digest() {
      try {
         return MessageDigest.getInstance("SHA-256");
      } catch (NoSuchAlgorithmException var1) {
         throw new IllegalStateException(var1);
      }
   }

   static void putInt(MessageDigest var0, int var1) {
      var0.update((byte)(var1 >>> 24));
      var0.update((byte)(var1 >>> 16));
      var0.update((byte)(var1 >>> 8));
      var0.update((byte)var1);
   }

   static void putString(MessageDigest var0, String var1) {
      byte[] var2 = (var1 == null ? "" : var1).getBytes(StandardCharsets.UTF_8);
      putInt(var0, var2.length);
      var0.update(var2);
   }

   static String hex(byte[] var0) {
      StringBuilder var1 = new StringBuilder(var0.length * 2);

      for (byte var5 : var0) {
         var1.append(String.format(Locale.ROOT, "%02x", var5 & 255));
      }

      return var1.toString();
   }

   static String hash(String... var0) {
      MessageDigest var1 = digest();

      for (String var5 : var0) {
         putString(var1, var5);
      }

      return hex(var1.digest());
   }

   private static long utcDay() {
      return System.currentTimeMillis() / 86400000L;
   }

   private static void roll() {
      long var0 = utcDay();
      if (day != var0) {
         day = var0;
         units = 0L;
         requests = 0L;
      }
   }

   private static void read() throws IOException {
      roll();
      if (state != null && Files.exists(state)) {
         DataInputStream var0 = new DataInputStream(Files.newInputStream(state));

         try {
            if (var0.readInt() != 1095651668) {
               throw new IOException("Invalid quota state");
            }

            long var1 = var0.readLong();
            long var3 = var0.readLong();
            long var5 = var0.readLong();
            if (var0.read() != -1 || var3 < 0L || var5 < 0L || var1 > utcDay()) {
               throw new IOException("Invalid quota state");
            }

            if (var1 == utcDay()) {
               requests = Math.max(requests, var3);
               units = Math.max(units, var5);
            }
         } catch (Throwable var8) {
            try {
               var0.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }

            throw var8;
         }

         var0.close();
      }
   }

   private static void write() throws IOException {
      if (state != null) {
         Path var0 = state.getParent();
         Path var1 = Files.createTempFile(var0, "ans_ai_quota-", ".tmp");

         try {
            DataOutputStream var2 = new DataOutputStream(Files.newOutputStream(var1));

            try {
               var2.writeInt(1095651668);
               var2.writeLong(day);
               var2.writeLong(requests);
               var2.writeLong(units);
            } catch (Throwable var15) {
               try {
                  var2.close();
               } catch (Throwable var13) {
                  var15.addSuppressed(var13);
               }

               throw var15;
            }

            var2.close();
            FileChannel var18 = FileChannel.open(var1, StandardOpenOption.WRITE);

            try {
               var18.force(true);
            } catch (Throwable var16) {
               if (var18 != null) {
                  try {
                     var18.close();
                  } catch (Throwable var12) {
                     var16.addSuppressed(var12);
                  }
               }

               throw var16;
            }

            if (var18 != null) {
               var18.close();
            }

            try {
               Files.move(var1, state, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var14) {
               Files.move(var1, state, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            Files.deleteIfExists(var1);
         }
      }
   }

   private static void reserveCounters(int var0, int var1, long var2) throws Model.Failure {
      if (var0 > 0 && requests >= var0) {
         throw new Model.Failure("Добовий бюджет AI запитів вичерпано (" + requests + "/" + var0 + ")");
      } else if (var1 <= 0 || units < var1 && var2 <= var1 - units) {
         requests++;
         units += var2;
      } else {
         throw new Model.Failure("Добовий бюджет розрахункових вхідних одиниць AI вичерпано (" + units + "/" + var1 + ")");
      }
   }

   static synchronized void reserve(int var0, int var1, long var2) throws Model.Failure {
      roll();
      if (var2 < 0L) {
         throw new IllegalArgumentException("inputUnits");
      } else if (state == null) {
         reserveCounters(var0, var1, var2);
      } else {
         boolean var4 = false;

         try {
            Files.createDirectories(state.getParent());
            FileChannel var5 = FileChannel.open(state.resolveSibling(state.getFileName() + ".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);

            try {
               FileLock var6 = var5.tryLock();

               try {
                  if (var6 == null) {
                     throw new IOException("quota lock busy");
                  }

                  read();
                  reserveCounters(var0, var1, var2);
                  var4 = true;
                  write();
                  persistHealthy = true;
               } catch (Throwable var11) {
                  if (var6 != null) {
                     try {
                        var6.close();
                     } catch (Throwable var10) {
                        var11.addSuppressed(var10);
                     }
                  }

                  throw var11;
               }

               if (var6 != null) {
                  var6.close();
               }
            } catch (Throwable var12) {
               if (var5 != null) {
                  try {
                     var5.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }
               }

               throw var12;
            }

            if (var5 != null) {
               var5.close();
            }
         } catch (Model.Failure var13) {
            throw var13;
         } catch (RuntimeException | IOException var14) {
            persistHealthy = false;
            if (var0 > 0 || var1 > 0) {
               throw new Model.Failure("Не вдалося безпечно зберегти локальний бюджет AI; перевір config");
            }

            if (!var4) {
               reserveCounters(0, 0, var2);
            }
         }
      }
   }

   static synchronized void checkCooldown(String var0, boolean var1) throws Model.Failure {
      if (var1) {
         Long var2 = cooldowns.get(var0);
         long var3 = System.currentTimeMillis();
         if (var2 != null && var2 > var3) {
            throw new Model.Failure("Cooldown: повтори через " + (var2 - var3 + 999L) / 1000L + " с");
         } else {
            if (var2 != null) {
               cooldowns.remove(var0);
            }
         }
      }
   }

   static synchronized void cooldown(String var0, boolean var1, Model.Failure var2) {
      if (var1 && (var2.status == 429 || var2.status == 503 || var2.status == 502 || var2.status == 504)) {
         long var3 = var2.retryAfter >= 0 ? Math.max(1, var2.retryAfter) : (var2.status == 429 ? 60L : 15L);
         long var5 = System.currentTimeMillis() + var3 * 1000L;
         Long var7 = cooldowns.get(var0);
         cooldowns.put(var0, var7 == null ? var5 : Math.max(var7, var5));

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
      } catch (IOException var6) {
         persistHealthy = false;
      }

      int var0 = 0;
      long var1 = System.currentTimeMillis();

      for (long var4 : cooldowns.values()) {
         if (var4 > var1) {
            var0++;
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
         + var0
         + (persistHealthy ? "" : " · Локальний журнал недоступний");
   }
}
