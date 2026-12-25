package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   public GuiAiWorkshop(GuiScreen guiScreen, StudioDocument studioDocument, AiService.Callback callback2) {
      this.pattern = lastPattern;
      this.draft = "";
      this.status = "";
      this.report = "Аналізую схему...";
      this.parent = guiScreen;
      this.target = new WorkshopFloorDecor.Target(studioDocument);
      this.source = AiWorkshop.copy(studioDocument);
      this.callback = callback2;
      this.notes = StudioConfig.aiMemoryText == null ? "" : StudioConfig.aiMemoryText;
      this.notesEnabled = StudioConfig.aiMemoryEnabled;
      Thread thread = new Thread(() -> {
         try {
            StringBuilder stringBuilder = new StringBuilder();

            for (String text : AiWorkshop.analyze(this.source).split("\\r?\\n")) {
               if (!text.startsWith("Декор може додати врівень лампи")) {
                  stringBuilder.append(text.split(" · місця для ламп:", 2)[0]).append('\n');
               }
            }

            this.report = stringBuilder.append("Автодекор застосовується тільки до відкритої підлоги.").toString();
         } catch (Exception exception) {
            this.report = "Не вдалося проаналізувати схему.";
         }
      }, "ANS Workshop Analysis");
      thread.setDaemon(true);
      thread.start();
   }

   private void button(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(
         index, this.x + index2, this.y + index3, index4, 17, this.fontRendererObj.trimStringToWidth(text, index4 - 8), UiTheme.ACCENT_CYAN
      );
      flatButton.active = flag;
      if (index == 2 || index == 5 || index == 8) flatButton.kind = 3;
      flatButton.enabled = !this.busy || index == 0;
      this.buttonList.add(flatButton);
   }

   public void initGui() {
      this.closed = false;
      Keyboard.enableRepeatEvents(true);
      this.w = Math.min(485, this.width - 12);
      this.h = Math.min(234, this.height - 10);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      this.rebuild();
   }

   private void remember() {
      if (this.field != null) {
         if (this.tab == 1) {
            this.draft = this.field.getText();
         }

         if (this.tab == 3) {
            this.notes = this.field.getText();
         }
      }
   }

   private void createField(String text, int index, int index2) {
      this.field = new GuiTextField(this.fontRendererObj, this.x + 9, this.y + index, this.w - 18, 17);
      this.field.setMaxStringLength(index2);
      this.field.setText(text);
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

   private void flipList(int index) {
      this.page = Math.max(0, Math.min(this.listPages() - 1, this.page + index));
      this.rebuild();
   }

   private void openList(int index) {
      this.picker = index;
      this.page = (index == 1 ? this.style : this.pattern) / this.listRows();
      this.rebuild();
   }

   private void pickerButtons() {
      String[] choices2 = this.choices();
      int index = this.page * this.listRows();

      for (int index2 = 0; index2 < this.listRows() && index + index2 < choices2.length; index2++) {
         int index3 = index + index2;
         this.button(100 + index3, 8, 67 + index2 * 18, this.w - 16, choices2[index3], index3 == (this.picker == 1 ? this.style : this.pattern));
      }

      this.button(90, 8, this.h - 30, 31, "‹", false);
      this.button(91, 44, this.h - 30, 31, "›", false);
      this.button(92, this.w - 77, this.h - 30, 69, "Закрити", false);
   }

   private void rebuild() {
      this.buttonList.clear();
      this.field = null;
      this.button(0, this.w - 65, 5, 57, "Назад", false);
      String[] string = new String[]{"Без AI", "Запит до AI", "Стан схеми", "Нотатки"};
      int index2 = (this.w - 19) / 4;

      for (int index = 0; index < 4; index++) {
         this.button(30 + index, 8 + index * index2, 26, index2 - 3, string[index], index == this.tab);
      }

      int index7 = (this.w - 21) / 2;
      if (this.tab == 0) {
         if (this.picker != 0) {
            this.pickerButtons();
            return;
         }

         this.button(3, 8, 66, index7, "Матеріали: " + WorkshopFloorDecor.STYLES[this.style] + " ▾", false);
         this.button(9, 12 + index7, 66, index7, "Візерунок: " + WorkshopFloorDecor.PATTERNS[this.pattern] + " ▾", false);
         this.button(20, 8, 88, index7, this.activeOnly ? "Зона: активний шар" : "Зона: " + (this.target.selected ? "виділення" : "авто"), this.activeOnly);
         this.button(21, 12 + index7, 88, index7, "Випадковий варіант", false);
         this.button(2, 8, 111, this.w - 16, "Автодекор підлоги · перегляд", false);
         this.button(1, 8, 153, index7, "Дрібні порожнини", false);
         this.button(4, 12 + index7, 153, index7, "Палітра споруди", false);
      } else if (this.tab == 1) {
         for (int index3 = 0; index3 < AiWorkshop.Role.values().length; index3++) {
            int index4 = index3 % 3;
            int index5 = index3 / 3;
            int index6 = (this.w - 14) / 3;
            this.button(10 + index3, 8 + index4 * index6, 76 + index5 * 19, index6 - 4, AiWorkshop.Role.values()[index3].label, this.role.ordinal() == index3);
         }

         this.createField(this.draft, 131, 1200);
         this.button(5, 8, 152, this.w - 16, "Підготувати попередній перегляд", false);
      } else if (this.tab == 3) {
         this.createField(this.notes, 81, 1500);
         this.button(6, 8, 105, index7, this.notesEnabled ? "Додавати до AI: так" : "Додавати до AI: ні", this.notesEnabled);
         this.button(7, 12 + index7, 105, index7, "Очистити введене", false);
         this.button(8, 8, 128, this.w - 16, "Зберегти нотатки", false);
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         int id2 = guiButton.id;
         if (id2 == 0) {
            this.mc.displayGuiScreen(this.parent);
         } else if (!this.busy) {
            this.remember();
            if (id2 >= 30 && id2 < 34) {
               this.picker = 0;
               this.tab = id2 - 30;
               this.status = "";
               this.rebuild();
            } else if (id2 >= 10 && id2 < 10 + AiWorkshop.Role.values().length) {
               this.role = AiWorkshop.Role.values()[id2 - 10];
               this.rebuild();
            } else if (this.picker != 0) {
               if (id2 == 90) {
                  this.flipList(-1);
               } else if (id2 == 91) {
                  this.flipList(1);
               } else if (id2 == 92) {
                  this.picker = 0;
                  this.rebuild();
               } else {
                  if (id2 >= 100 && id2 < 100 + this.choices().length) {
                     if (this.picker == 1) {
                        lastStyle = this.style = id2 - 100;
                     } else {
                        lastPattern = this.pattern = id2 - 100;
                     }

                     this.picker = 0;
                     this.rebuild();
                  }
               }
            } else if (id2 == 3 || id2 == 9) {
               this.openList(id2 == 3 ? 1 : 2);
            } else if (id2 == 20) {
               this.activeOnly = !this.activeOnly;
               this.rebuild();
            } else if (id2 == 6) {
               this.notesEnabled = !this.notesEnabled;
               this.rebuild();
            } else if (id2 == 7) {
               this.notes = "";
               this.rebuild();
            } else if (id2 == 8) {
               StudioConfig.aiMemoryText = this.notes.trim();
               StudioConfig.aiMemoryEnabled = this.notesEnabled;
               StudioConfig.sync(true);
               this.status = "Нотатки збережено.";
            } else if (id2 == 5) {
               this.busy = true;
               this.status = "AI готує варіант…";
               this.rebuild();

               try {
                  AiService.generateRoleAsync(this.source, this.role, this.draft, this::done);
               } catch (RuntimeException runtimeException) {
                  this.busy = false;
                  this.status = "Не вдалося надіслати запит.";
                  this.rebuild();
               }
            } else if (id2 == 1 || id2 == 2 || id2 == 4 || id2 == 21) {
               int index = id2 == 21 ? 0 : this.style;
               int index2 = id2 == 21 ? 0 : this.pattern;
               boolean activeOnly2 = this.activeOnly;
               long nextLong2 = ThreadLocalRandom.current().nextLong();
               this.busy = true;
               this.status = "Готую варіант без AI…";
               this.rebuild();
               Thread thread = new Thread(() -> {
                  try {
                     AiResult aiResult;
                     if (id2 == 1) {
                        aiResult = AiWorkshop.repair(this.source);
                        if (aiResult.document == null) {
                           aiResult = new AiResult(null, "Ремонт", "Замкнених порожнин не знайдено. Схема без змін.", "");
                        }
                     } else if (id2 == 4) {
                        aiResult = WorkshopFloorDecor.restyle(this.source, this.target, index, nextLong2);
                     } else {
                        aiResult = WorkshopFloorDecor.preview(this.source, this.target, index, index2, activeOnly2, nextLong2);
                     }

                     this.done(aiResult);
                  } catch (Exception exception) {
                     this.done(new AiResult(null, "Offline", "Не вдалося підготувати зміни.", ""));
                  }
               }, "ANS Workshop Action");
               thread.setDaemon(true);
               thread.start();
            }
         }
      }
   }

   private void done(AiResult aiResult) {
      this.mc.func_152344_a(() -> {
         this.busy = false;
         if (!this.closed && this.mc.currentScreen == this) {
            String text = this.status = aiResult == null ? "Порожня відповідь." : aiResult.message;
            if (aiResult != null && aiResult.document != null) {
               this.mc.displayGuiScreen(this.parent);
               if (this.callback != null) {
                  this.callback.onComplete(aiResult);
               }
            } else {
               this.rebuild();
            }
         }
      });
   }

   private void line(String text, int index, int index2) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text, this.w - 17), this.x + 8, this.y + index, index2);
   }

   private void line(String text, int index, int index2, int index3) {
      this.drawString(this.fontRendererObj, text, this.x + index3, this.y + index, index2);
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (this.picker != 0 && eventDWheel != 0 && !this.busy) {
         this.flipList(eventDWheel > 0 ? -1 : 1);
      }
   }

   public void drawScreen(int index, int index2, float scale) {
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
         byte value = 70;

         for (String text : this.report.split("\\r?\\n")) {
            if (value > this.h - 26) {
               break;
            }

            for (Object object : this.fontRendererObj.listFormattedStringToWidth(text, this.w - 17)) {
               if (value > this.h - 26) {
                  break;
               }

               this.line(String.valueOf(object), value, UiTheme.TEXT_MUTED);
               value += 11;
            }
         }
      } else {
         this.line("Що варто враховувати в майбутніх запитах", 53, UiTheme.TEXT_PRIMARY);
         this.line("Наприклад: використовуй скло й темне дерево.", 66, UiTheme.TEXT_DIM);
         this.line("Нотатки додаються до AI-запитів лише якщо увімкнено.", 153, UiTheme.TEXT_MUTED);
      }

      if (this.field != null) {
         DarkPurpleStyle.field(this.field);
      }

      if (this.status != null && !this.status.isEmpty()) {
         this.line(this.status, this.h - 16, UiTheme.ACCENT_CYAN);
      }

      super.drawScreen(index, index2, scale);
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         if (this.picker != 0) {
            this.picker = 0;
            this.rebuild();
         } else {
            this.mc.displayGuiScreen(this.parent);
         }
      } else if (this.picker == 0 || index != 201 && index != 209) {
         if (!this.busy && this.field != null) {
            this.field.textboxKeyTyped(ch, index);
         }
      } else {
         this.flipList(index == 201 ? -1 : 1);
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (!this.busy && this.field != null) {
         this.field.mouseClicked(index, index2, index3);
      }
   }

   public void updateScreen() {
      if (this.field != null) {
         this.field.updateCursorCounter();
      }
   }

   public void onGuiClosed() {
      this.closed = true;
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
