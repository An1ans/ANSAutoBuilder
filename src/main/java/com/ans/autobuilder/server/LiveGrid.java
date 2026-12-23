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

   public LiveGrid(int var1, int var2, int var3, int[] var4, BitSet var5, int var6) throws IOException {
      long var7 = (long)var1 * var2 * var3;
      if (var1 >= 1 && var2 >= 1 && var3 >= 1 && var1 <= 512 && var2 <= 512 && var3 <= 512 && var7 <= Math.min(250000, var6) && var4.length == var7) {
         this.width = var1;
         this.height = var2;
         this.length = var3;
         this.cells = (int[])var4.clone();
         this.locked = (BitSet)var5.clone();

         for (int var12 : this.cells) {
            if (var12 < 0 || var12 > 1048575) {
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

   public int index(int var1, int var2, int var3) throws IOException {
      if (var1 >= 0 && var1 < this.width && var2 >= 0 && var2 < this.height && var3 >= 0 && var3 < this.length) {
         return var1 + var3 * this.width + var2 * this.width * this.length;
      } else {
         throw new IOException("Координати поза схемою");
      }
   }

   public int cell(int var1, int var2, int var3) throws IOException {
      return this.cells[this.index(var1, var2, var3)];
   }

   public int[] slice(int var1, int var2) {
      return Arrays.copyOfRange(this.cells, var1, Math.min(this.cells.length, var1 + var2));
   }

   public int[] copy() {
      return (int[])this.cells.clone();
   }

   public long set(long var1, int var3, int var4, int var5, int var6) throws IOException {
      if (var1 != this.version) {
         throw new IOException("Конфлікт версії");
      } else {
         int var7 = this.index(var3, var4, var5);
         if (var6 < 0 || var6 > 1048575) {
            throw new IOException("Некоректний блок");
         } else if (this.locked.get(var7)) {
            throw new IOException("Клітинка з TileEntity захищена");
         } else {
            if (journal != null) journal.append(version,var3,var4,var5,var6);
            this.cells[var7] = var6;
            return ++this.version;
         }
      }
   }
}

