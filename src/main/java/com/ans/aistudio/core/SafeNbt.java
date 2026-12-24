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

   private SafeNbt(DataInputStream dataInputStream3) {
      this.in = dataInputStream3;
   }

   public static Map<String, Object> read(File file10) throws IOException {
      if (file10.isFile() && file10.length() >= 3L && file10.length() <= 33554432L) {
         BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file10));

         Map map4;
         try {
            bufferedInputStream.mark(2);
            int value210 = bufferedInputStream.read();
            int value211 = bufferedInputStream.read();
            bufferedInputStream.reset();
            Object object4 = value210 == 31 && value211 == 139 ? new GZIPInputStream(bufferedInputStream) : bufferedInputStream;
            DataInputStream dataInputStream3 = new DataInputStream(new SafeNbt.Bounded((InputStream)object4));

            try {
               SafeNbt safeNbt = new SafeNbt(dataInputStream3);
               if (dataInputStream3.readUnsignedByte() != 10) {
                  throw new IOException("Очікується NBT compound");
               }

               safeNbt.string();
               Map map5 = compound(safeNbt.payload(10, 0));
               if (dataInputStream3.read() != -1) {
                  throw new IOException("Зайві дані після NBT");
               }

               map4 = map5;
            } catch (Throwable throwable17) {
               try {
                  dataInputStream3.close();
               } catch (Throwable throwable18) {
                  throwable17.addSuppressed(throwable18);
               }

               throw throwable17;
            }

            dataInputStream3.close();
         } catch (Throwable throwable19) {
            try {
               bufferedInputStream.close();
            } catch (Throwable throwable20) {
               throwable19.addSuppressed(throwable20);
            }

            throw throwable19;
         }

         bufferedInputStream.close();
         return map4;
      } else {
         throw new IOException("Файл відсутній або перевищує 32 МіБ");
      }
   }

   private void charge(long value210) throws IOException {
      if (value210 >= 0L && value210 <= this.budget) {
         this.budget -= (int)value210;
      } else {
         throw new IOException("NBT перевищує ліміт пам'яті");
      }
   }

   private String string() throws IOException {
      String string88 = this.in.readUTF();
      this.charge(32L + 2L * string88.length());
      return string88;
   }

   private int count(int value210) throws IOException {
      int value211 = this.in.readInt();
      if (value211 < 0) {
         throw new IOException("Некоректна довжина NBT");
      } else {
         this.charge((long)value211 * value210);
         return value211;
      }
   }

   private Object payload(int value210, int value211) throws IOException {
      if (value211 > 48) {
         throw new IOException("NBT надто глибокий");
      } else {
         this.charge(16L);
         switch (value210) {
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
               byte[] byteArray3 = new byte[this.count(1)];
               this.in.readFully(byteArray3);
               return byteArray3;
            case 8:
               return this.string();
            case 9:
               int value212 = this.in.readUnsignedByte();
               int value213 = this.count(12);
               if (value212 <= 12 && (value212 != 0 || value213 == 0)) {
                  ArrayList arrayList6 = new ArrayList(value213);

                  for (int index289 = 0; index289 < value213; index289++) {
                     arrayList6.add(this.payload(value212, value211 + 1));
                  }

                  return arrayList6;
               } else {
                  throw new IOException("Некоректний NBT list");
               }
            case 10:
               LinkedHashMap linkedHashMap = new LinkedHashMap();

               while (true) {
                  int value214 = this.in.readUnsignedByte();
                  if (value214 == 0) {
                     return linkedHashMap;
                  }

                  String string88 = this.string();
                  this.charge(56L);
                  if (linkedHashMap.containsKey(string88)) {
                     throw new IOException("Повтор NBT ключа");
                  }

                  linkedHashMap.put(string88, this.payload(value214, value211 + 1));
               }
            case 11:
               int[] intArray16 = new int[this.count(4)];

               for (int index290 = 0; index290 < intArray16.length; index290++) {
                  intArray16[index290] = this.in.readInt();
               }

               return intArray16;
            case 12:
               long[] longArray = new long[this.count(8)];

               for (int index291 = 0; index291 < longArray.length; index291++) {
                  longArray[index291] = this.in.readLong();
               }

               return longArray;
            default:
               throw new IOException("Невідомий тип NBT " + value210);
         }
      }
   }

   public static Map<String, Object> compound(Object object4) throws IOException {
      if (!(object4 instanceof Map)) {
         throw new IOException("Відсутній NBT compound");
      } else {
         return (Map<String, Object>)object4;
      }
   }

   public static List<Object> list(Object object4) throws IOException {
      if (!(object4 instanceof List)) {
         throw new IOException("Відсутній NBT list");
      } else {
         return (List<Object>)object4;
      }
   }

   public static int integer(Object object4) throws IOException {
      if (!(object4 instanceof Byte) && !(object4 instanceof Short) && !(object4 instanceof Integer)) {
         throw new IOException("Очікується NBT integer");
      } else {
         return ((Number)object4).intValue();
      }
   }

   public static String str(Object object4) throws IOException {
      if (!(object4 instanceof String)) {
         throw new IOException("Очікується NBT string");
      } else {
         return (String)object4;
      }
   }

   public static byte[] bytes(Object object4) throws IOException {
      if (!(object4 instanceof byte[])) {
         throw new IOException("Очікується NBT byte array");
      } else {
         return (byte[])object4;
      }
   }

   public static long[] longs(Object object4) throws IOException {
      if (!(object4 instanceof long[])) {
         throw new IOException("Очікується NBT long array");
      } else {
         return (long[])object4;
      }
   }

   private static final class Bounded extends FilterInputStream {
      int remain = 67108864;

      Bounded(InputStream inputStream4) {
         super(inputStream4);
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
            int value210 = super.read();
            if (value210 >= 0) {
               this.remain--;
            }

            return value210;
         }
      }

      @Override
      public int read(byte[] byteArray3, int value210, int value211) throws IOException {
         if (value211 == 0) {
            return 0;
         } else if (this.remain == 0) {
            return this.read();
         } else {
            int value212 = super.read(byteArray3, value210, Math.min(this.remain, value211));
            if (value212 > 0) {
               this.remain -= value212;
            }

            return value212;
         }
      }
   }
}
