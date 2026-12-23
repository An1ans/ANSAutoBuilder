package com.ans.aistudio.core;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

public final class SafeNbt {
   public static final int MAX_FILE = 33554432;
   private static final int MAX_BYTES = 67108864;
   private final DataInputStream in;
   private int budget = 67108864;

   private SafeNbt(DataInputStream var1) {
      this.in = var1;
   }

   public static Map<String, Object> read(File var0) throws IOException {
      if (var0.isFile() && var0.length() >= 3L && var0.length() <= 33554432L) {
         BufferedInputStream var1 = new BufferedInputStream(new FileInputStream(var0));

         Map var8;
         try {
            var1.mark(2);
            int var2 = var1.read();
            int var3 = var1.read();
            var1.reset();
            Object var4 = var2 == 31 && var3 == 139 ? new GZIPInputStream(var1) : var1;
            DataInputStream var5 = new DataInputStream(new SafeNbt.Bounded((InputStream)var4));

            try {
               SafeNbt var6 = new SafeNbt(var5);
               if (var5.readUnsignedByte() != 10) {
                  throw new IOException("Очікується NBT compound");
               }

               var6.string();
               Map var7 = compound(var6.payload(10, 0));
               if (var5.read() != -1) {
                  throw new IOException("Зайві дані після NBT");
               }

               var8 = var7;
            } catch (Throwable var11) {
               try {
                  var5.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }

               throw var11;
            }

            var5.close();
         } catch (Throwable var12) {
            try {
               var1.close();
            } catch (Throwable var9) {
               var12.addSuppressed(var9);
            }

            throw var12;
         }

         var1.close();
         return var8;
      } else {
         throw new IOException("Файл відсутній або перевищує 32 МіБ");
      }
   }

   private void charge(long var1) throws IOException {
      if (var1 >= 0L && var1 <= this.budget) {
         this.budget -= (int)var1;
      } else {
         throw new IOException("NBT перевищує ліміт пам'яті");
      }
   }

   private String string() throws IOException {
      String var1 = this.in.readUTF();
      this.charge(32L + 2L * var1.length());
      return var1;
   }

   private int count(int var1) throws IOException {
      int var2 = this.in.readInt();
      if (var2 < 0) {
         throw new IOException("Некоректна довжина NBT");
      } else {
         this.charge((long)var2 * var1);
         return var2;
      }
   }

   private Object payload(int var1, int var2) throws IOException {
      if (var2 > 48) {
         throw new IOException("NBT надто глибокий");
      } else {
         this.charge(16L);
         switch (var1) {
            case 1:
               return this.in.readByte();
            case 2:
               return this.in.readShort();
            case 3:
               return this.in.readInt();
            case 4:
               return this.in.readLong();
            case 5:
               return this.in.readFloat();
            case 6:
               return this.in.readDouble();
            case 7:
               byte[] var10 = new byte[this.count(1)];
               this.in.readFully(var10);
               return var10;
            case 8:
               return this.string();
            case 9:
               int var9 = this.in.readUnsignedByte();
               int var13 = this.count(12);
               if (var9 <= 12 && (var9 != 0 || var13 == 0)) {
                  ArrayList var14 = new ArrayList(var13);

                  for (int var6 = 0; var6 < var13; var6++) {
                     var14.add(this.payload(var9, var2 + 1));
                  }

                  return var14;
               } else {
                  throw new IOException("Некоректний NBT list");
               }
            case 10:
               LinkedHashMap var8 = new LinkedHashMap();

               while (true) {
                  int var12 = this.in.readUnsignedByte();
                  if (var12 == 0) {
                     return var8;
                  }

                  String var5 = this.string();
                  this.charge(56L);
                  if (var8.containsKey(var5)) {
                     throw new IOException("Повтор NBT ключа");
                  }

                  var8.put(var5, this.payload(var12, var2 + 1));
               }
            case 11:
               int[] var7 = new int[this.count(4)];

               for (int var11 = 0; var11 < var7.length; var11++) {
                  var7[var11] = this.in.readInt();
               }

               return var7;
            case 12:
               long[] var3 = new long[this.count(8)];

               for (int var4 = 0; var4 < var3.length; var4++) {
                  var3[var4] = this.in.readLong();
               }

               return var3;
            default:
               throw new IOException("Невідомий тип NBT " + var1);
         }
      }
   }

   public static Map<String, Object> compound(Object var0) throws IOException {
      if (!(var0 instanceof Map)) {
         throw new IOException("Відсутній NBT compound");
      } else {
         return (Map<String, Object>)var0;
      }
   }

   public static List<Object> list(Object var0) throws IOException {
      if (!(var0 instanceof List)) {
         throw new IOException("Відсутній NBT list");
      } else {
         return (List<Object>)var0;
      }
   }

   public static int integer(Object var0) throws IOException {
      if (!(var0 instanceof Byte) && !(var0 instanceof Short) && !(var0 instanceof Integer)) {
         throw new IOException("Очікується NBT integer");
      } else {
         return ((Number)var0).intValue();
      }
   }

   public static String str(Object var0) throws IOException {
      if (!(var0 instanceof String)) {
         throw new IOException("Очікується NBT string");
      } else {
         return (String)var0;
      }
   }

   public static byte[] bytes(Object var0) throws IOException {
      if (!(var0 instanceof byte[])) {
         throw new IOException("Очікується NBT byte array");
      } else {
         return (byte[])var0;
      }
   }

   public static long[] longs(Object var0) throws IOException {
      if (!(var0 instanceof long[])) {
         throw new IOException("Очікується NBT long array");
      } else {
         return (long[])var0;
      }
   }

   private static final class Bounded extends FilterInputStream {
      int remain = 67108864;

      Bounded(InputStream var1) {
         super(var1);
      }

      @Override
      public int read() throws IOException {
         if (this.remain == 0) {
            if (super.read() == -1) {
               return -1;
            } else {
               throw new IOException("NBT перевищує 64 МіБ");
            }
         } else {
            int var1 = super.read();
            if (var1 >= 0) {
               this.remain--;
            }

            return var1;
         }
      }

      @Override
      public int read(byte[] var1, int var2, int var3) throws IOException {
         if (var3 == 0) {
            return 0;
         } else if (this.remain == 0) {
            return this.read();
         } else {
            int var4 = super.read(var1, var2, Math.min(this.remain, var3));
            if (var4 > 0) {
               this.remain -= var4;
            }

            return var4;
         }
      }
   }
}
