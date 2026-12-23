package com.ans.autobuilder.server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.GZIPInputStream;

public final class SchematicGuard {
   public static final int MAX_FILE = 4194304;
   public static final int MAX_EXPANDED = 25165824;
   public static final int MAX_DIM = 512;
   public static final long MAX_VOLUME = 2097152L;

   private SchematicGuard() {
   }

   public static String validateFilename(String var0) {
      if (var0 != null
         && var0.length() >= 5
         && var0.length() <= 100
         && !var0.startsWith(".")
         && !var0.contains("/")
         && !var0.contains("\\")
         && !var0.contains(":")
         && !var0.endsWith(".")
         && !var0.endsWith(" ")
         && !var0.contains("§")) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            if (Character.isISOControl(var0.charAt(var1)) || "<>|\"?*".indexOf(var0.charAt(var1)) >= 0) {
               return "Неприпустима назва файлу";
            }
         }

         String var3 = var0.toLowerCase(Locale.ROOT);
         String var2 = var3.substring(0, var3.indexOf(46) < 0 ? var3.length() : var3.indexOf(46));
         if (var2.matches("con|prn|aux|nul|com[1-9]|lpt[1-9]")) {
            return "Зарезервована назва файлу";
         } else {
            return !var3.endsWith(".schematic")
                  && !var3.endsWith(".schem")
                  && !var3.endsWith(".schemplus")
                  && !var3.endsWith(".litematic")
                  && !var3.endsWith(".nbt")
               ? "Для публікації конвертуйте файл у .schematic/.schem/.litematic/.nbt"
               : null;
         }
      } else {
         return "Неприпустима назва файлу";
      }
   }

   public static void validate(String var0, byte[] var1) throws IOException {
      if (validateFilename(var0) == null && var1 != null && var1.length >= 4 && var1.length <= 4194304) {
         byte[] var2 = var1;
         if ((var1[0] & 255) == 31 && (var1[1] & 255) == 139) {
            GZIPInputStream var3 = new GZIPInputStream(new ByteArrayInputStream(var1));

            try {
               ByteArrayOutputStream var4 = new ByteArrayOutputStream();

               try {
                  byte[] var5 = new byte[8192];

                  int var6;
                  while ((var6 = var3.read(var5)) != -1) {
                     if (var6 > 25165824 - var4.size()) {
                        throw new IOException("Занадто великий розпакований файл");
                     }

                     var4.write(var5, 0, var6);
                  }

                  var2 = var4.toByteArray();
               } catch (Throwable var16) {
                  try {
                     var4.close();
                  } catch (Throwable var15) {
                     var16.addSuppressed(var15);
                  }

                  throw var16;
               }

               var4.close();
            } catch (Throwable var17) {
               try {
                  var3.close();
               } catch (Throwable var14) {
                  var17.addSuppressed(var14);
               }

               throw var17;
            }

            var3.close();
         }

         SchematicGuard.Parser var18 = new SchematicGuard.Parser(var2);
         if (var18.in.readUnsignedByte() != 10) {
            throw new IOException("Потрібний кореневий NBT compound");
         } else {
            var18.name();
            var18.payload(10, "", 0);
            if (var18.in.available() != 0) {
               throw new IOException("Неочікувані дані після NBT");
            } else {
               String var19 = var0.toLowerCase(Locale.ROOT);
               if (!var19.endsWith(".litematic")) {
                  if (var19.endsWith(".nbt")) {
                     if (var18.structureSize == null) {
                        throw new IOException("Не знайдено розмірів структури");
                     }

                     volume(var18.structureSize[0], var18.structureSize[1], var18.structureSize[2]);
                  } else {
                     Map var21 = var18.dims.get("");
                     if (var21 == null || !var21.containsKey("Width")) {
                        var21 = var18.dims.get("/Schematic");
                     }

                     if (var21 == null) {
                        throw new IOException("Не знайдено розмірів схеми");
                     }

                     long var22 = volume(get(var21, "Width"), get(var21, "Height"), get(var21, "Length"));
                     if (var19.endsWith(".schematic") && var18.legacyBlocks != var22) {
                        throw new IOException("Розмір масиву Blocks не відповідає схемі");
                     }
                  }
               } else {
                  long var20 = 0L;
                  int var7 = 0;

                  for (Entry var9 : var18.dims.entrySet()) {
                     String var10 = (String)var9.getKey();
                     if (var10.startsWith("/Regions/") && var10.endsWith("/Size") && var10.split("/").length == 4) {
                        Map var11 = (Map)var9.getValue();
                        long var12 = volume(abs((Long)var11.get("x")), abs((Long)var11.get("y")), abs((Long)var11.get("z")));
                        var20 += var12;
                        if (var20 > 2097152L || ++var7 > 128) {
                           throw new IOException("Занадто багато регіонів");
                        }
                     }
                  }

                  if (var7 == 0) {
                     throw new IOException("Не знайдено розмірів Litematic");
                  }
               }
            }
         }
      } else {
         throw new IOException("Файл або назва недійсні");
      }
   }

   private static long get(Map<String, Long> var0, String var1) {
      Long var2 = (Long)var0.get(var1);
      return var2 == null ? -1L : var2;
   }

   private static long abs(Long var0) {
      return var0 == null ? -1L : Math.abs(var0);
   }

   private static long volume(long var0, long var2, long var4) throws IOException {
      if (var0 >= 1L && var2 >= 1L && var4 >= 1L && var0 <= 512L && var2 <= 512L && var4 <= 512L && var0 * var2 * var4 <= 2097152L) {
         return var0 * var2 * var4;
      } else {
         throw new IOException("Розмір схеми перевищує ліміт (512/2 097 152 блоків)");
      }
   }

   private static final class Parser {
      final DataInputStream in;
      int tags;
      int legacyBlocks = -1;
      long[] structureSize;
      final Map<String, Map<String, Long>> dims = new HashMap<>();

      Parser(byte[] var1) {
         this.in = new DataInputStream(new ByteArrayInputStream(var1));
      }

      String name() throws IOException {
         int var1 = this.in.readUnsignedShort();
         if (var1 <= 4096 && var1 <= this.in.available()) {
            byte[] var2 = new byte[var1];
            this.in.readFully(var2);
            return new String(var2, "UTF-8");
         } else {
            throw new IOException("Задовгий NBT ключ");
         }
      }

      void bytes(long var1) throws IOException {
         if (var1 >= 0L && var1 <= this.in.available()) {
            int var3 = (int)var1;

            while (var3 > 0) {
               int var4 = this.in.skipBytes(var3);
               if (var4 <= 0) {
                  throw new EOFException();
               }

               var3 -= var4;
            }
         } else {
            throw new IOException("Недійсний розмір тегу");
         }
      }

      int len() throws IOException {
         int var1 = this.in.readInt();
         if (var1 < 0) {
            throw new IOException("Від'ємний розмір тегу");
         } else {
            return var1;
         }
      }

      void number(String var1, long var2) {
         int var4 = var1.lastIndexOf(47);
         if (var4 >= 0) {
            String var5 = var1.substring(0, var4);
            String var6 = var1.substring(var4 + 1);
            if ((var5.isEmpty() || var5.equals("/Schematic")) && ("Width".equals(var6) || "Height".equals(var6) || "Length".equals(var6))
               || var5.startsWith("/Regions/") && var5.endsWith("/Size") && ("x".equals(var6) || "y".equals(var6) || "z".equals(var6))) {
               Object var7 = this.dims.get(var5);
               if (var7 == null) {
                  var7 = new HashMap();
                  this.dims.put(var5, (Map<String, Long>)var7);
               }

               var7.put(var6, var2);
            }
         }
      }

      void payload(int var1, String var2, int var3) throws IOException {
         if (++this.tags <= 350000 && var3 <= 32) {
            switch (var1) {
               case 1:
                  this.number(var2, this.in.readByte());
                  break;
               case 2:
                  this.number(var2, this.in.readShort());
                  break;
               case 3:
                  this.number(var2, this.in.readInt());
                  break;
               case 4:
                  this.number(var2, this.in.readLong());
                  break;
               case 5:
                  this.bytes(4L);
                  break;
               case 6:
                  this.bytes(8L);
                  break;
               case 7:
                  int var8 = this.len();
                  if (var2.equals("/Blocks")) {
                     this.legacyBlocks = var8;
                  }

                  this.bytes(var8);
                  break;
               case 8:
                  this.bytes(this.in.readUnsignedShort());
                  break;
               case 9:
                  int var7 = this.in.readUnsignedByte();
                  int var9 = this.len();
                  if (var7 > 12 || var7 == 0 && var9 != 0 || var9 > 350000 - this.tags) {
                     throw new IOException("Недійсний NBT список");
                  }

                  if (var2.equals("/size") && var7 == 3 && var9 == 3) {
                     this.structureSize = new long[]{this.in.readInt(), this.in.readInt(), this.in.readInt()};
                  } else {
                     for (int var10 = 0; var10 < var9; var10++) {
                        this.payload(var7, var2 + "[]", var3 + 1);
                     }
                  }
                  break;
               case 10:
                  HashSet var4 = new HashSet();

                  while (true) {
                     int var5 = this.in.readUnsignedByte();
                     if (var5 == 0) {
                        return;
                     }

                     String var6 = this.name();
                     if (!var4.add(var6)) {
                        throw new IOException("Повторений NBT ключ");
                     }

                     if (var2.length() + var6.length() > 8192) {
                        throw new IOException("Завеликий шлях NBT");
                     }

                     this.payload(var5, var2 + "/" + var6.replace("/", "_"), var3 + 1);
                  }
               case 11:
                  this.bytes(4L * this.len());
                  break;
               case 12:
                  this.bytes(8L * this.len());
                  break;
               default:
                  throw new IOException("Невідомий NBT тег");
            }
         } else {
            throw new IOException("NBT занадто складний");
         }
      }
   }
}
