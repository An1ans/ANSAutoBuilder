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

   public static synchronized void open(String text) {
      activeId = text;
      queue.clear();
      overflow = false;
   }

   public static synchronized void close(String text) {
      if (text.equals(activeId)) {
         activeId = null;
         queue.clear();
         overflow = false;
      }
   }

   public static synchronized void receive(PacketLiveState packetLiveState) {
      if (activeId != null && activeId.equals(packetLiveState.id)) {
         if (queue.size() >= 512) {
            queue.clear();
            overflow = true;
         } else {
            if (!overflow) {
               queue.addLast(packetLiveState);
            }
         }
      }
   }

   public static synchronized void drain(LiveClientState.Session session) {
      if (session.id.equals(activeId)) {
         if (overflow) {
            queue.clear();
            overflow = false;
            session.needResync("Забагато повідомлень; потрібна синхронізація");
         } else {
            while (!queue.isEmpty()) {
               session.accept(queue.removeFirst());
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

      Edit(int value2, int value3, int value4, long value5, boolean flag) {
         this.index = value2;
         this.before = value3;
         this.after = value4;
         this.version = value5;
         this.undo = flag;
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

      public Session(String text, String text2) {
         this.id = text;
         this.actor = text2;
      }

      public int index(int value2, int value3, int value4) {
         return value2 >= 0 && value3 >= 0 && value4 >= 0 && value2 < this.width && value3 < this.height && value4 < this.length
            ? value2 + value4 * this.width + value3 * this.width * this.length
            : -1;
      }

      public int value(int value2, int value3, int value4) {
         int index2 = this.index(value2, value3, value4);
         return this.cells != null && index2 >= 0 ? this.cells[index2] : 0;
      }

      public boolean editable() {
         return this.ready && this.canEdit && !this.closed && this.pending == null && !this.pendingSave;
      }

      private static boolean validCell(int value2) {
         return value2 >= 0 && value2 <= 1048575;
      }

      public void needResync(String text) {
         this.ready = false;
         this.resync = true;
         this.pending = null;
         this.pendingSave = false;
         this.staged = null;
         this.undo.clear();
         this.status = text;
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

      public LiveClientState.Edit begin(int value2, int value3, int value4, int value5) {
         if (this.editable() && validCell(value5)) {
            int index2 = this.index(value2, value3, value4);
            return index2 >= 0 && this.cells[index2] != value5 ? this.start(new LiveClientState.Edit(index2, this.cells[index2], value5, this.version, false)) : null;
         } else {
            return null;
         }
      }

      private LiveClientState.Edit start(LiveClientState.Edit edit) {
         this.pending = edit;
         this.pendingSince = System.currentTimeMillis();
         this.status = "Очікування підтвердження сервера…";
         return edit;
      }

      public boolean canUndo() {
         return this.editable() && !this.undo.isEmpty() && this.cells[this.undo.peekLast().index] == this.undo.peekLast().after;
      }

      public LiveClientState.Edit beginUndo() {
         if (!this.canUndo()) {
            return null;
         } else {
            LiveClientState.Edit edit = this.undo.peekLast();
            return this.start(new LiveClientState.Edit(edit.index, edit.after, edit.before, this.version, true));
         }
      }

      public void beginSave() {
         if (this.editable()) {
            this.pendingSave = true;
            this.pendingSince = System.currentTimeMillis();
            this.status = "Збереження нової версії…";
         }
      }

      public boolean timedOut(long value2) {
         return (this.pending != null || this.pendingSave) && value2 - this.pendingSince > 10000L;
      }

      public void accept(PacketLiveState packetLiveState) {
         if (this.id.equals(packetLiveState.id) && !this.closed) {
            this.viewers = Math.max(0, packetLiveState.viewers);
            this.canEdit = packetLiveState.canEdit;
            switch (packetLiveState.kind) {
               case 0:
                  if (packetLiveState.width < 1
                     || packetLiveState.height < 1
                     || packetLiveState.length < 1
                     || packetLiveState.width > 512
                     || packetLiveState.height > 512
                     || packetLiveState.length > 512
                     || (long)packetLiveState.width * packetLiveState.height * packetLiveState.length > 250000L
                     || packetLiveState.version < 0L) {
                     this.needResync("Некоректний розмір сервера");
                     return;
                  }

                  this.ready = false;
                  this.resync = false;
                  this.pending = null;
                  this.pendingSave = false;
                  this.undo.clear();
                  this.sw = packetLiveState.width;
                  this.sh = packetLiveState.height;
                  this.sl = packetLiveState.length;
                  this.stagedVersion = packetLiveState.version;
                  this.staged = new int[this.sw * this.sh * this.sl];
                  this.stagedAt = 0;
                  this.status = "Завантаження моделі…";
                  break;
               case 1:
                  if (this.staged == null
                     || packetLiveState.version != this.stagedVersion
                     || packetLiveState.cells == null
                     || packetLiveState.cells.length < 1
                     || packetLiveState.cells.length > 2048
                     || packetLiveState.offset != this.stagedAt
                     || packetLiveState.cells.length > this.staged.length - this.stagedAt) {
                     this.needResync("Пошкоджена частина моделі");
                     return;
                  }

                  for (int index2 : packetLiveState.cells) {
                     if (!validCell(index2)) {
                        this.needResync("Некоректний ID блока");
                        return;
                     }
                  }

                  System.arraycopy(packetLiveState.cells, 0, this.staged, this.stagedAt, packetLiveState.cells.length);
                  this.stagedAt = this.stagedAt + packetLiveState.cells.length;
                  this.status = "Модель: " + this.stagedAt * 100 / this.staged.length + "%";
                  break;
               case 2:
                  if (this.staged == null || this.stagedAt != this.staged.length || packetLiveState.version != this.stagedVersion) {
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
                  if (!this.ready || packetLiveState.version != this.version + 1L || packetLiveState.meta < 0 || packetLiveState.meta > 15 || packetLiveState.blockId < 0 || packetLiveState.blockId > 65535) {
                     this.needResync("Конфлікт версій");
                     return;
                  }

                  int index3 = this.index(packetLiveState.x, packetLiveState.y, packetLiveState.z);
                  if (index3 < 0) {
                     this.needResync("Блок поза моделлю");
                     return;
                  }

                  int value2 = packetLiveState.blockId << 4 | packetLiveState.meta;
                  boolean equals2 = this.actor.equals(packetLiveState.message);
                  boolean flag = equals2
                     && this.pending != null
                     && this.pending.index == index3
                     && this.pending.after == value2
                     && this.pending.version == this.version;
                  int value3 = this.cells[index3];
                  this.cells[index3] = value2;
                  this.version = packetLiveState.version;
                  if (flag) {
                     LiveClientState.Edit edit = this.pending;
                     this.pending = null;
                     if (edit.undo) {
                        if (!this.undo.isEmpty()) {
                           this.undo.removeLast();
                        }
                     } else {
                        this.undo.addLast(new LiveClientState.Edit(index3, value3, value2, this.version, false));

                        while (this.undo.size() > 64) {
                           this.undo.removeFirst();
                        }
                     }

                     this.status = "Підтверджено сервером";
                  } else {
                     Iterator iterator2 = this.undo.iterator();

                     while (iterator2.hasNext()) {
                        if (((LiveClientState.Edit)iterator2.next()).index == index3) {
                           iterator2.remove();
                        }
                     }

                     this.status = this.pending == null ? "Оновлено іншими гравцями" : "Інший гравець змінив версію; очікуємо відповідь";
                  }
                  break;
               case 4:
                  this.pending = null;
                  this.pendingSave = false;
                  this.status = packetLiveState.message == null ? "Повідомлення сервера" : packetLiveState.message;
                  if (this.ready && packetLiveState.version != this.version) {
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
                  this.status = packetLiveState.message == null ? "Сесію закрито" : packetLiveState.message;
                  break;
               case 6:
                  if (this.pending == null && !this.pendingSave && this.ready) {
                     this.status = this.canEdit ? "Синхронізовано · учасників " + this.viewers : "Лише перегляд · учасників " + this.viewers;
                  }

                  if (this.ready && packetLiveState.version != this.version) {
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
