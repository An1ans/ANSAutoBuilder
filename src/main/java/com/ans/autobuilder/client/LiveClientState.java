package com.ans.autobuilder.client;

import com.ans.autobuilder.network.PacketLiveState;
import java.util.ArrayDeque;
import java.util.Iterator;

public final class LiveClientState {
   public static final int MAX_VOLUME = 250000;
   public static final int MAX_PACKETS = 512;
   private static final ArrayDeque<PacketLiveState> queue = new ArrayDeque<>();
   private static String activeId;
   private static boolean overflow;

   public static synchronized void open(String var0) {
      activeId = var0;
      queue.clear();
      overflow = false;
   }

   public static synchronized void close(String var0) {
      if (var0.equals(activeId)) {
         activeId = null;
         queue.clear();
         overflow = false;
      }
   }

   public static synchronized void receive(PacketLiveState var0) {
      if (activeId != null && activeId.equals(var0.id)) {
         if (queue.size() >= 512) {
            queue.clear();
            overflow = true;
         } else {
            if (!overflow) {
               queue.addLast(var0);
            }
         }
      }
   }

   public static synchronized void drain(LiveClientState.Session var0) {
      if (var0.id.equals(activeId)) {
         if (overflow) {
            queue.clear();
            overflow = false;
            var0.needResync("Забагато повідомлень; потрібна синхронізація");
         } else {
            while (!queue.isEmpty()) {
               var0.accept(queue.removeFirst());
            }
         }
      }
   }

   private LiveClientState() {
   }

   public static final class Edit {
      public final int index;
      public final int before;
      public final int after;
      final long version;
      final boolean undo;

      Edit(int var1, int var2, int var3, long var4, boolean var6) {
         this.index = var1;
         this.before = var2;
         this.after = var3;
         this.version = var4;
         this.undo = var6;
      }
   }

   public static final class Session {
      public final String id;
      public final String actor;
      public int width;
      public int height;
      public int length;
      public int viewers;
      public long version;
      public int[] cells;
      private int[] staged;
      private int stagedAt;
      private int sw;
      private int sh;
      private int sl;
      private long stagedVersion;
      public boolean ready;
      public boolean canEdit;
      public boolean closed;
      public boolean resync;
      public boolean pendingSave;
      public String status = "Підключення до редактора…";
      public LiveClientState.Edit pending;
      public long pendingSince;
      private final ArrayDeque<LiveClientState.Edit> undo = new ArrayDeque<>();

      public Session(String var1, String var2) {
         this.id = var1;
         this.actor = var2;
      }

      public int index(int var1, int var2, int var3) {
         return var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < this.width && var2 < this.height && var3 < this.length
            ? var1 + var3 * this.width + var2 * this.width * this.length
            : -1;
      }

      public int value(int var1, int var2, int var3) {
         int var4 = this.index(var1, var2, var3);
         return this.cells != null && var4 >= 0 ? this.cells[var4] : 0;
      }

      public boolean editable() {
         return this.ready && this.canEdit && !this.closed && this.pending == null && !this.pendingSave;
      }

      private static boolean validCell(int var0) {
         return var0 >= 0 && var0 <= 1048575;
      }

      public void needResync(String var1) {
         this.ready = false;
         this.resync = true;
         this.pending = null;
         this.pendingSave = false;
         this.staged = null;
         this.undo.clear();
         this.status = var1;
      }

      public void requestResync() {
         this.ready = false;
         this.resync = false;
         this.pending = null;
         this.pendingSave = false;
         this.staged = null;
         this.undo.clear();
         this.status = "Синхронізація…";
      }

      public LiveClientState.Edit begin(int var1, int var2, int var3, int var4) {
         if (this.editable() && validCell(var4)) {
            int var5 = this.index(var1, var2, var3);
            return var5 >= 0 && this.cells[var5] != var4 ? this.start(new LiveClientState.Edit(var5, this.cells[var5], var4, this.version, false)) : null;
         } else {
            return null;
         }
      }

      private LiveClientState.Edit start(LiveClientState.Edit var1) {
         this.pending = var1;
         this.pendingSince = System.currentTimeMillis();
         this.status = "Очікування підтвердження сервера…";
         return var1;
      }

      public boolean canUndo() {
         return this.editable() && !this.undo.isEmpty() && this.cells[this.undo.peekLast().index] == this.undo.peekLast().after;
      }

      public LiveClientState.Edit beginUndo() {
         if (!this.canUndo()) {
            return null;
         } else {
            LiveClientState.Edit var1 = this.undo.peekLast();
            return this.start(new LiveClientState.Edit(var1.index, var1.after, var1.before, this.version, true));
         }
      }

      public void beginSave() {
         if (this.editable()) {
            this.pendingSave = true;
            this.pendingSince = System.currentTimeMillis();
            this.status = "Збереження нової версії…";
         }
      }

      public boolean timedOut(long var1) {
         return (this.pending != null || this.pendingSave) && var1 - this.pendingSince > 10000L;
      }

      public void accept(PacketLiveState var1) {
         if (this.id.equals(var1.id) && !this.closed) {
            this.viewers = Math.max(0, var1.viewers);
            this.canEdit = var1.canEdit;
            switch (var1.kind) {
               case 0:
                  if (var1.width < 1
                     || var1.height < 1
                     || var1.length < 1
                     || var1.width > 512
                     || var1.height > 512
                     || var1.length > 512
                     || (long)var1.width * var1.height * var1.length > 250000L
                     || var1.version < 0L) {
                     this.needResync("Некоректний розмір сервера");
                     return;
                  }

                  this.ready = false;
                  this.resync = false;
                  this.pending = null;
                  this.pendingSave = false;
                  this.undo.clear();
                  this.sw = var1.width;
                  this.sh = var1.height;
                  this.sl = var1.length;
                  this.stagedVersion = var1.version;
                  this.staged = new int[this.sw * this.sh * this.sl];
                  this.stagedAt = 0;
                  this.status = "Завантаження моделі…";
                  break;
               case 1:
                  if (this.staged == null
                     || var1.version != this.stagedVersion
                     || var1.cells == null
                     || var1.cells.length < 1
                     || var1.cells.length > 2048
                     || var1.offset != this.stagedAt
                     || var1.cells.length > this.staged.length - this.stagedAt) {
                     this.needResync("Пошкоджена частина моделі");
                     return;
                  }

                  for (int var11 : var1.cells) {
                     if (!validCell(var11)) {
                        this.needResync("Некоректний ID блока");
                        return;
                     }
                  }

                  System.arraycopy(var1.cells, 0, this.staged, this.stagedAt, var1.cells.length);
                  this.stagedAt = this.stagedAt + var1.cells.length;
                  this.status = "Модель: " + this.stagedAt * 100 / this.staged.length + "%";
                  break;
               case 2:
                  if (this.staged == null || this.stagedAt != this.staged.length || var1.version != this.stagedVersion) {
                     this.needResync("Неповний знімок");
                     return;
                  }

                  this.width = this.sw;
                  this.height = this.sh;
                  this.length = this.sl;
                  this.version = this.stagedVersion;
                  this.cells = this.staged;
                  this.staged = null;
                  this.ready = true;
                  this.resync = false;
                  this.status = this.canEdit ? "Синхронізовано" : "Лише перегляд";
                  break;
               case 3:
                  if (!this.ready || var1.version != this.version + 1L || var1.meta < 0 || var1.meta > 15 || var1.blockId < 0 || var1.blockId > 65535) {
                     this.needResync("Конфлікт версій");
                     return;
                  }

                  int var2 = this.index(var1.x, var1.y, var1.z);
                  if (var2 < 0) {
                     this.needResync("Блок поза моделлю");
                     return;
                  }

                  int var3 = var1.blockId << 4 | var1.meta;
                  boolean var4 = this.actor.equals(var1.message);
                  boolean var5 = var4
                     && this.pending != null
                     && this.pending.index == var2
                     && this.pending.after == var3
                     && this.pending.version == this.version;
                  int var6 = this.cells[var2];
                  this.cells[var2] = var3;
                  this.version = var1.version;
                  if (var5) {
                     LiveClientState.Edit var7 = this.pending;
                     this.pending = null;
                     if (var7.undo) {
                        if (!this.undo.isEmpty()) {
                           this.undo.removeLast();
                        }
                     } else {
                        this.undo.addLast(new LiveClientState.Edit(var2, var6, var3, this.version, false));

                        while (this.undo.size() > 64) {
                           this.undo.removeFirst();
                        }
                     }

                     this.status = "Підтверджено сервером";
                  } else {
                     Iterator var12 = this.undo.iterator();

                     while (var12.hasNext()) {
                        if (((LiveClientState.Edit)var12.next()).index == var2) {
                           var12.remove();
                        }
                     }

                     this.status = this.pending == null ? "Оновлено іншими гравцями" : "Інший гравець змінив версію; очікуємо відповідь";
                  }
                  break;
               case 4:
                  this.pending = null;
                  this.pendingSave = false;
                  this.status = var1.message == null ? "Повідомлення сервера" : var1.message;
                  if (this.ready && var1.version != this.version) {
                     this.needResync(this.status);
                  }
                  break;
               case 5:
                  this.closed = true;
                  this.ready = false;
                  this.pending = null;
                  this.pendingSave = false;
                  this.staged = null;
                  this.cells = null;
                  this.undo.clear();
                  this.status = var1.message == null ? "Сесію закрито" : var1.message;
                  break;
               case 6:
                  if (this.pending == null && !this.pendingSave && this.ready) {
                     this.status = this.canEdit ? "Синхронізовано · учасників " + this.viewers : "Лише перегляд · учасників " + this.viewers;
                  }

                  if (this.ready && var1.version != this.version) {
                     this.needResync("Версія сервера змінилась");
                  }
                  break;
               default:
                  this.needResync("Невідомий стан сервера");
            }
         }
      }
   }
}
