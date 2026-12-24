package com.ans.autobuilder.server;

import java.io.IOException;
import java.util.Arrays;
import java.util.BitSet;

public final class LiveGrid {
   public final int width;
   public final int height;
   public final int length;
   private final int[] cells;
   private final BitSet locked;
   private long version;
   DraftJournal journal;

   public LiveGrid(int width, int height, int length, int[] ints, BitSet bitSet, int value) throws IOException {
      long value2 = (long)width * height * length;
      if (width >= 1 && height >= 1 && length >= 1 && width <= 512 && height <= 512 && length <= 512 && value2 <= Math.min(250000, value) && ints.length == value2) {
         this.width = width;
         this.height = height;
         this.length = length;
         this.cells = (int[])ints.clone();
         this.locked = (BitSet)bitSet.clone();

         for (int i : this.cells) {
            if (i < 0 || i > 1048575) {
               throw new IOException("Некоректний блок");
            }
         }
      } else {
         throw new IOException("Забагато вокселів у схемі");
      }
   }

   public long version() {
      return this.version;
   }

   public int volume() {
      return this.cells.length;
   }

   public int index(int value, int value2, int value3) throws IOException {
      if (value >= 0 && value < this.width && value2 >= 0 && value2 < this.height && value3 >= 0 && value3 < this.length) {
         return value + value3 * this.width + value2 * this.width * this.length;
      } else {
         throw new IOException("Координати поза схемою");
      }
   }

   public int cell(int value, int value2, int value3) throws IOException {
      return this.cells[this.index(value, value2, value3)];
   }

   public int[] slice(int value, int value2) {
      return Arrays.copyOfRange(this.cells, value, Math.min(this.cells.length, value + value2));
   }

   public int[] copy() {
      return (int[])this.cells.clone();
   }

   public long set(long value, int value2, int value3, int value4, int value5) throws IOException {
      if (value != this.version) {
         throw new IOException("Конфлікт версії");
      } else {
         int value6 = this.index(value2, value3, value4);
         if (value5 < 0 || value5 > 1048575) {
            throw new IOException("Некоректний блок");
         } else if (this.locked.get(value6)) {
            throw new IOException("Клітинка з TileEntity захищена");
         } else {
            if (journal != null) journal.append(version,value2,value3,value4,value5);
            this.cells[value6] = value5;
            return ++this.version;
         }
      }
   }
}

