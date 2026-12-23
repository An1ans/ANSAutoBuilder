package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiService;
import com.ans.aistudio.ai.AiWorkshop;
import com.ans.aistudio.core.StudioDocument;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class GuiAiWorkshop extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument source;
   private final AiService.Callback callback;
   private AiWorkshop.Role role = AiWorkshop.Role.ARCHITECT;
   private static final int STYLE = 1;
   private static final int PATTERN = 2;
   private static final int PICK_BASE = 100;
   private static final int PREVIOUS = 90;
   private static final int NEXT = 91;
   private static final int CLOSE_PICKER = 92;
   private final WorkshopFloorDecor.Target target;
   private static int lastStyle = 1;
   private static int lastPattern;
   private int style = lastStyle;
   private int pattern;
   private int picker;
   private int page;
   private boolean activeOnly;
   private int x;
   private int y;
   private int w;
   private int h;
   private int tab;
   private GuiTextField field;
   private String draft;
   private String notes;
   private String status;
   private boolean notesEnabled;
   private boolean busy;
   private boolean closed;
   private volatile String report;
   private static final String[] ROLE_HINT = new String[]{
      "Перевіряє планування: поверхи, проходи й основні зони.",
      "Покращує приміщення: меблі, освітлення та проходи.",
      "Працює із зовнішніми стінами, входами та вікнами.",
      "Пропонує рельєф і природні деталі для ділянки.",
      "Пропонує, як виправити пропуски та пошкоджені частини.",
      "Додає оздоблення без зміни основного планування."
   };

   public GuiAiWorkshop(GuiScreen var1, StudioDocument var2, AiService.Callback var3) {
      this.pattern = lastPattern;
      this.draft = "";
      this.status = "";
      this.report = "Аналізую схему...";
      this.parent = var1;
      this.target = new WorkshopFloorDecor.Target(var2);
      this.source = AiWorkshop.copy(var2);
      this.callback = var3;
      this.notes = StudioConfig.aiMemoryText == null ? "" : StudioConfig.aiMemoryText;
      this.notesEnabled = StudioConfig.aiMemoryEnabled;
      Thread var4 = new Thread(() -> {
         try {
            StringBuilder var1x = new StringBuilder();

            for (String var5 : AiWorkshop.analyze(this.source).split("\\r?\\n")) {
               if (!var5.startsWith("Декор може додати врівень лампи")) {
                  var1x.append(var5.split(" · місця для ламп:", 2)[0]).append('\n');
               }
            }

            this.report = var1x.append("Автодекор застосовується тільки до відкритої підлоги.").toString();
         } catch (Exception var6) {
            this.report = "Не вдалося проаналізувати схему.";
         }
      }, "ANS Workshop Analysis");
      var4.setDaemon(true);
      var4.start();
   }

   private void button(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(
         var1, this.x + var2, this.y + var3, var4, 17, this.field_146289_q.func_78269_a(var5, var4 - 8), UiTheme.ACCENT_CYAN
      );
      var7.active = var6;
      var7.field_146124_l = !this.busy || var1 == 0;
      this.field_146292_n.add(var7);
   }

   public void func_73866_w_() {
      this.closed = false;
      Keyboard.enableRepeatEvents(true);
      this.w = Math.min(485, this.field_146294_l - 12);
      this.h = Math.min(234, this.field_146295_m - 10);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = (this.field_146295_m - this.h) / 2;
      this.rebuild();
   }

   private void remember() {
      if (this.field != null) {
         if (this.tab == 1) {
            this.draft = this.field.func_146179_b();
         }

         if (this.tab == 3) {
            this.notes = this.field.func_146179_b();
         }
      }
   }

   private void createField(String var1, int var2, int var3) {
      this.field = new GuiTextField(this.field_146289_q, this.x + 9, this.y + var2, this.w - 18, 17);
      this.field.func_146203_f(var3);
      this.field.func_146180_a(var1);
   }

   private String[] choices() {
      return this.picker == 1 ? WorkshopFloorDecor.STYLES : WorkshopFloorDecor.PATTERNS;
   }

   private int listRows() {
      return Math.max(3, (this.h - 102) / 18);
   }

   private int listPages() {
      return (this.choices().length + this.listRows() - 1) / this.listRows();
   }

   private void flipList(int var1) {
      this.page = Math.max(0, Math.min(this.listPages() - 1, this.page + var1));
      this.rebuild();
   }

   private void openList(int var1) {
      this.picker = var1;
      this.page = (var1 == 1 ? this.style : this.pattern) / this.listRows();
      this.rebuild();
   }

   private void pickerButtons() {
      String[] var1 = this.choices();
      int var2 = this.page * this.listRows();

      for (int var3 = 0; var3 < this.listRows() && var2 + var3 < var1.length; var3++) {
         int var4 = var2 + var3;
         this.button(100 + var4, 8, 67 + var3 * 18, this.w - 16, var1[var4], var4 == (this.picker == 1 ? this.style : this.pattern));
      }

      this.button(90, 8, this.h - 30, 31, "‹", false);
      this.button(91, 44, this.h - 30, 31, "›", false);
      this.button(92, this.w - 77, this.h - 30, 69, "Закрити", false);
   }

   private void rebuild() {
      this.field_146292_n.clear();
      this.field = null;
      this.button(0, this.w - 65, 5, 57, "Назад", false);
      String[] var2 = new String[]{"Без AI", "Запит до AI", "Стан схеми", "Нотатки"};
      int var3 = (this.w - 19) / 4;

      for (int var1 = 0; var1 < 4; var1++) {
         this.button(30 + var1, 8 + var1 * var3, 26, var3 - 3, var2[var1], var1 == this.tab);
      }

      int var8 = (this.w - 21) / 2;
      if (this.tab == 0) {
         if (this.picker != 0) {
            this.pickerButtons();
            return;
         }

         this.button(3, 8, 66, var8, "Матеріали: " + WorkshopFloorDecor.STYLES[this.style] + " ▾", true);
         this.button(9, 12 + var8, 66, var8, "Візерунок: " + WorkshopFloorDecor.PATTERNS[this.pattern] + " ▾", true);
         this.button(20, 8, 88, var8, this.activeOnly ? "Зона: активний шар" : "Зона: " + (this.target.selected ? "виділення" : "авто"), this.activeOnly);
         this.button(21, 12 + var8, 88, var8, "Випадковий варіант", false);
         this.button(2, 8, 111, this.w - 16, "Автодекор підлоги · перегляд", false);
         this.button(1, 8, 153, var8, "Дрібні порожнини", false);
         this.button(4, 12 + var8, 153, var8, "Палітра споруди", false);
      } else if (this.tab == 1) {
         for (int var4 = 0; var4 < AiWorkshop.Role.values().length; var4++) {
            int var5 = var4 % 3;
            int var6 = var4 / 3;
            int var7 = (this.w - 14) / 3;
            this.button(10 + var4, 8 + var5 * var7, 76 + var6 * 19, var7 - 4, AiWorkshop.Role.values()[var4].label, this.role.ordinal() == var4);
         }

         this.createField(this.draft, 131, 1200);
         this.button(5, 8, 152, this.w - 16, "Підготувати попередній перегляд", false);
      } else if (this.tab == 3) {
         this.createField(this.notes, 81, 1500);
         this.button(6, 8, 105, var8, this.notesEnabled ? "Додавати до AI: так" : "Додавати до AI: ні", this.notesEnabled);
         this.button(7, 12 + var8, 105, var8, "Очистити введене", false);
         this.button(8, 8, 128, this.w - 16, "Зберегти нотатки", false);
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 == 0) {
            this.field_146297_k.func_147108_a(this.parent);
         } else if (!this.busy) {
            this.remember();
            if (var2 >= 30 && var2 < 34) {
               this.picker = 0;
               this.tab = var2 - 30;
               this.status = "";
               this.rebuild();
            } else if (var2 >= 10 && var2 < 10 + AiWorkshop.Role.values().length) {
               this.role = AiWorkshop.Role.values()[var2 - 10];
               this.rebuild();
            } else if (this.picker != 0) {
               if (var2 == 90) {
                  this.flipList(-1);
               } else if (var2 == 91) {
                  this.flipList(1);
               } else if (var2 == 92) {
                  this.picker = 0;
                  this.rebuild();
               } else {
                  if (var2 >= 100 && var2 < 100 + this.choices().length) {
                     if (this.picker == 1) {
                        lastStyle = this.style = var2 - 100;
                     } else {
                        lastPattern = this.pattern = var2 - 100;
                     }

                     this.picker = 0;
                     this.rebuild();
                  }
               }
            } else if (var2 == 3 || var2 == 9) {
               this.openList(var2 == 3 ? 1 : 2);
            } else if (var2 == 20) {
               this.activeOnly = !this.activeOnly;
               this.rebuild();
            } else if (var2 == 6) {
               this.notesEnabled = !this.notesEnabled;
               this.rebuild();
            } else if (var2 == 7) {
               this.notes = "";
               this.rebuild();
            } else if (var2 == 8) {
               StudioConfig.aiMemoryText = this.notes.trim();
               StudioConfig.aiMemoryEnabled = this.notesEnabled;
               StudioConfig.sync(true);
               this.status = "Нотатки збережено.";
            } else if (var2 == 5) {
               this.busy = true;
               this.status = "AI готує варіант…";
               this.rebuild();

               try {
                  AiService.generateRoleAsync(this.source, this.role, this.draft, this::done);
               } catch (RuntimeException var9) {
                  this.busy = false;
                  this.status = "Не вдалося надіслати запит.";
                  this.rebuild();
               }
            } else if (var2 == 1 || var2 == 2 || var2 == 4 || var2 == 21) {
               int var3 = var2 == 21 ? 0 : this.style;
               int var4 = var2 == 21 ? 0 : this.pattern;
               boolean var5 = this.activeOnly;
               long var6 = ThreadLocalRandom.current().nextLong();
               this.busy = true;
               this.status = "Готую варіант без AI…";
               this.rebuild();
               Thread var8 = new Thread(() -> {
                  try {
                     AiResult var7;
                     if (var2 == 1) {
                        var7 = AiWorkshop.repair(this.source);
                        if (var7.document == null) {
                           var7 = new AiResult(null, "Ремонт", "Замкнених порожнин не знайдено. Схема без змін.", "");
                        }
                     } else if (var2 == 4) {
                        var7 = WorkshopFloorDecor.restyle(this.source, this.target, var3, var6);
                     } else {
                        var7 = WorkshopFloorDecor.preview(this.source, this.target, var3, var4, var5, var6);
                     }

                     this.done(var7);
                  } catch (Exception var8x) {
                     this.done(new AiResult(null, "Offline", "Не вдалося підготувати зміни.", ""));
                  }
               }, "ANS Workshop Action");
               var8.setDaemon(true);
               var8.start();
            }
         }
      }
   }

   private void done(AiResult var1) {
      this.field_146297_k.func_152344_a(() -> {
         this.busy = false;
         if (!this.closed && this.field_146297_k.field_71462_r == this) {
            String var2 = this.status = var1 == null ? "Порожня відповідь." : var1.message;
            if (var1 != null && var1.document != null) {
               this.field_146297_k.func_147108_a(this.parent);
               if (this.callback != null) {
                  this.callback.onComplete(var1);
               }
            } else {
               this.rebuild();
            }
         }
      });
   }

   private void line(String var1, int var2, int var3) {
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, this.w - 17), this.x + 8, this.y + var2, var3);
   }

   private void line(String var1, int var2, int var3, int var4) {
      this.func_73731_b(this.field_146289_q, var1, this.x + var4, this.y + var2, var3);
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (this.picker != 0 && var1 != 0 && !this.busy) {
         this.flipList(var1 > 0 ? -1 : 1);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      UiTheme.drawPanel(this.x, this.y, this.w, this.h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.line("Помічник схем", 10, UiTheme.TEXT_PRIMARY);
      if (this.tab == 0) {
         if (this.picker != 0) {
            this.line(this.picker == 1 ? "Стилі матеріалів" : "Візерунки підлоги", 53, UiTheme.TEXT_PRIMARY);
            this.line(this.page + 1 + " / " + this.listPages(), this.h - 26, UiTheme.TEXT_DIM, 90);
         } else {
            this.line("Автодекор · змінює блоки підлоги без AI", 53, UiTheme.TEXT_PRIMARY);
            this.line("Інші дії без AI", 140, UiTheme.TEXT_DIM);
            this.line("Спочатку перегляд, потім застосування. Можна скасувати через Undo.", 179, UiTheme.TEXT_MUTED);
         }
      } else if (this.tab == 1) {
         this.line("Роль: " + this.role.label, 53, UiTheme.TEXT_PRIMARY);
         this.line(ROLE_HINT[Math.min(this.role.ordinal(), ROLE_HINT.length - 1)], 64, UiTheme.TEXT_MUTED);
         this.line("Уточнення до запиту (необов’язково)", 119, UiTheme.TEXT_DIM);
         this.line("Використовується вибраний AI-провайдер.", 174, UiTheme.TEXT_MUTED);
      } else if (this.tab == 2) {
         this.line("Що є у схемі зараз (без змін і без AI)", 53, UiTheme.TEXT_PRIMARY);
         byte var4 = 70;

         for (String var8 : this.report.split("\\r?\\n")) {
            if (var4 > this.h - 26) {
               break;
            }

            for (Object var10 : this.field_146289_q.func_78271_c(var8, this.w - 17)) {
               if (var4 > this.h - 26) {
                  break;
               }

               this.line(String.valueOf(var10), var4, UiTheme.TEXT_MUTED);
               var4 += 11;
            }
         }
      } else {
         this.line("Що варто враховувати в майбутніх запитах", 53, UiTheme.TEXT_PRIMARY);
         this.line("Наприклад: використовуй скло й темне дерево.", 66, UiTheme.TEXT_DIM);
         this.line("Нотатки додаються до AI-запитів лише якщо увімкнено.", 153, UiTheme.TEXT_MUTED);
      }

      if (this.field != null) {
         this.field.func_146194_f();
      }

      if (this.status != null && !this.status.isEmpty()) {
         this.line(this.status, this.h - 16, UiTheme.ACCENT_CYAN);
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         if (this.picker != 0) {
            this.picker = 0;
            this.rebuild();
         } else {
            this.field_146297_k.func_147108_a(this.parent);
         }
      } else if (this.picker == 0 || var2 != 201 && var2 != 209) {
         if (!this.busy && this.field != null) {
            this.field.func_146201_a(var1, var2);
         }
      } else {
         this.flipList(var2 == 201 ? -1 : 1);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (!this.busy && this.field != null) {
         this.field.func_146192_a(var1, var2, var3);
      }
   }

   public void func_73876_c() {
      if (this.field != null) {
         this.field.func_146178_a();
      }
   }

   public void func_146281_b() {
      this.closed = true;
      Keyboard.enableRepeatEvents(false);
   }

   public boolean func_73868_f() {
      return false;
   }
}
