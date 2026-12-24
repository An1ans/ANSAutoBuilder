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

   public static String validateFilename(String text) {
      if (text != null
         && text.length() >= 5
         && text.length() <= 100
         && !text.startsWith(".")
         && !text.contains("/")
         && !text.contains("\\")
         && !text.contains(":")
         && !text.endsWith(".")
         && !text.endsWith(" ")
         && !text.contains("§")) {
         for (int i = 0; i < text.length(); i++) {
            if (Character.isISOControl(text.charAt(i)) || "<>|\"?*".indexOf(text.charAt(i)) >= 0) {
               return "Неприпустима назва файлу";
            }
         }

         String lowerCase = text.toLowerCase(Locale.ROOT);
         String text2 = lowerCase.substring(0, lowerCase.indexOf(46) < 0 ? lowerCase.length() : lowerCase.indexOf(46));
         if (text2.matches("con|prn|aux|nul|com[1-9]|lpt[1-9]")) {
            return "Зарезервована назва файлу";
         } else {
            return !lowerCase.endsWith(".schematic")
                  && !lowerCase.endsWith(".schem")
                  && !lowerCase.endsWith(".schemplus")
                  && !lowerCase.endsWith(".litematic")
                  && !lowerCase.endsWith(".nbt")
               ? "Для публікації конвертуйте файл у .schematic/.schem/.litematic/.nbt"
               : null;
         }
      } else {
         return "Неприпустима назва файлу";
      }
   }

   public static void validate(String text, byte[] bytes) throws IOException {
      if (validateFilename(text) == null && bytes != null && bytes.length >= 4 && bytes.length <= 4194304) {
         byte[] bytes2 = bytes;
         if ((bytes[0] & 255) == 31 && (bytes[1] & 255) == 139) {
            GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(bytes));

            try {
               ByteArrayOutputStream out = new ByteArrayOutputStream();

               try {
                  byte[] bytes3 = new byte[8192];

                  int value;
                  while ((value = gzipInputStream.read(bytes3)) != -1) {
                     if (value > 25165824 - out.size()) {
                        throw new IOException("Занадто великий розпакований файл");
                     }

                     out.write(bytes3, 0, value);
                  }

                  bytes2 = out.toByteArray();
               } catch (Throwable ex) {
                  try {
                     out.close();
                  } catch (Throwable ex2) {
                     ex.addSuppressed(ex2);
                  }

                  throw ex;
               }

               out.close();
            } catch (Throwable ex) {
               try {
                  gzipInputStream.close();
               } catch (Throwable ex2) {
                  ex.addSuppressed(ex2);
               }

               throw ex;
            }

            gzipInputStream.close();
         }

         SchematicGuard.Parser parser = new SchematicGuard.Parser(bytes2);
         if (parser.in.readUnsignedByte() != 10) {
            throw new IOException("Потрібний кореневий NBT compound");
         } else {
            parser.name();
            parser.payload(10, "", 0);
            if (parser.in.available() != 0) {
               throw new IOException("Неочікувані дані після NBT");
            } else {
               String lowerCase = text.toLowerCase(Locale.ROOT);
               if (!lowerCase.endsWith(".litematic")) {
                  if (lowerCase.endsWith(".nbt")) {
                     if (parser.structureSize == null) {
                        throw new IOException("Не знайдено розмірів структури");
                     }

                     volume(parser.structureSize[0], parser.structureSize[1], parser.structureSize[2]);
                  } else {
                     // Same order as MultiFormatLoader, so the checked size is the loaded size.
                     Map map = parser.dims.get("/Schematic");
                     if (map == null || !map.containsKey("Width")) {
                        map = parser.dims.get("");
                     }

                     if (map == null) {
                        throw new IOException("Не знайдено розмірів схеми");
                     }

                     long value = volume(get(map, "Width"), get(map, "Height"), get(map, "Length"));
                     if (lowerCase.endsWith(".schematic") && parser.legacyBlocks != value) {
                        throw new IOException("Розмір масиву Blocks не відповідає схемі");
                     }
                  }
               } else {
                  long value = 0L;
                  int index = 0;

                  for (Entry entry : parser.dims.entrySet()) {
                     String key = (String)entry.getKey();
                     if (key.startsWith("/Regions/") && key.endsWith("/Size") && key.split("/").length == 4) {
                        Map map = (Map)entry.getValue();
                        long x = volume(abs((Long)map.get("x")), abs((Long)map.get("y")), abs((Long)map.get("z")));
                        value += x;
                        if (value > 2097152L || ++index > 128) {
                           throw new IOException("Занадто багато регіонів");
                        }
                     }
                  }

                  if (index == 0) {
                     throw new IOException("Не знайдено розмірів Litematic");
                  }
               }
            }
         }
      } else {
         throw new IOException("Файл або назва недійсні");
      }
   }

   private static long get(Map<String, Long> map, String text) {
      Long value = (Long)map.get(text);
      return value == null ? -1L : value;
   }

   private static long abs(Long value) {
      return value == null ? -1L : Math.abs(value);
   }

   private static long volume(long value, long value2, long value3) throws IOException {
      if (value >= 1L && value2 >= 1L && value3 >= 1L && value <= 512L && value2 <= 512L && value3 <= 512L && value * value2 * value3 <= 2097152L) {
         return value * value2 * value3;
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

      Parser(byte[] bytes) {
         this.in = new DataInputStream(new ByteArrayInputStream(bytes));
      }

      String name() throws IOException {
         int unsignedShort = this.in.readUnsignedShort();
         if (unsignedShort <= 4096 && unsignedShort <= this.in.available()) {
            byte[] bytes = new byte[unsignedShort];
            this.in.readFully(bytes);
            return new String(bytes, "UTF-8");
         } else {
            throw new IOException("Задовгий NBT ключ");
         }
      }

      void bytes(long value) throws IOException {
         if (value >= 0L && value <= this.in.available()) {
            int value2 = (int)value;

            while (value2 > 0) {
               int value3 = this.in.skipBytes(value2);
               if (value3 <= 0) {
                  throw new EOFException();
               }

               value2 -= value3;
            }
         } else {
            throw new IOException("Недійсний розмір тегу");
         }
      }

      int len() throws IOException {
         int value = this.in.readInt();
         if (value < 0) {
            throw new IOException("Від'ємний розмір тегу");
         } else {
            return value;
         }
      }

      void number(String text, long value) {
         int value2 = text.lastIndexOf(47);
         if (value2 >= 0) {
            String text2 = text.substring(0, value2);
            String text3 = text.substring(value2 + 1);
            if ((text2.isEmpty() || text2.equals("/Schematic")) && ("Width".equals(text3) || "Height".equals(text3) || "Length".equals(text3))
               || text2.startsWith("/Regions/") && text2.endsWith("/Size") && ("x".equals(text3) || "y".equals(text3) || "z".equals(text3))) {
               Map<String, Long> map = this.dims.get(text2);
               if (map == null) {
                  map = new HashMap();
                  this.dims.put(text2, map);
               }

               map.put(text3, value);
            }
         }
      }

      void payload(int value, String text, int value2) throws IOException {
         if (++this.tags <= 350000 && value2 <= 32) {
            switch (value) {
               case 1:
                  this.number(text, this.in.readByte());
                  break;
               case 2:
                  this.number(text, this.in.readShort());
                  break;
               case 3:
                  this.number(text, this.in.readInt());
                  break;
               case 4:
                  this.number(text, this.in.readLong());
                  break;
               case 5:
                  this.bytes(4L);
                  break;
               case 6:
                  this.bytes(8L);
                  break;
               case 7:
                  int legacyBlocks = this.len();
                  if (text.equals("/Blocks")) {
                     this.legacyBlocks = legacyBlocks;
                  }

                  this.bytes(legacyBlocks);
                  break;
               case 8:
                  this.bytes(this.in.readUnsignedShort());
                  break;
               case 9:
                  int unsignedByte = this.in.readUnsignedByte();
                  int value3 = this.len();
                  if (unsignedByte > 12 || unsignedByte == 0 && value3 != 0 || value3 > 350000 - this.tags) {
                     throw new IOException("Недійсний NBT список");
                  }

                  if (text.equals("/size") && unsignedByte == 3 && value3 == 3) {
                     this.structureSize = new long[]{this.in.readInt(), this.in.readInt(), this.in.readInt()};
                  } else {
                     for (int i = 0; i < value3; i++) {
                        this.payload(unsignedByte, text + "[]", value2 + 1);
                     }
                  }
                  break;
               case 10:
                  HashSet set = new HashSet();

                  while (true) {
                     int unsignedByte2 = this.in.readUnsignedByte();
                     if (unsignedByte2 == 0) {
                        return;
                     }

                     String text2 = this.name();
                     if (!set.add(text2)) {
                        throw new IOException("Повторений NBT ключ");
                     }

                     if (text.length() + text2.length() > 8192) {
                        throw new IOException("Завеликий шлях NBT");
                     }

                     this.payload(unsignedByte2, text + "/" + text2.replace("/", "_"), value2 + 1);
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
