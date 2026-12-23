package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public final class GuiDetailProfiles extends GuiScreen {
   private static final String[][] PROFILES = new String[][]{
      {"Середньовіччя","Стиль «Середньовіччя». Використай бруківка, дубові балки й круті дахи. Збережи потрібні розміри і функції."},
      {"Готика","Стиль «Готика». Використай стрілчасті арки, контрфорси, високі вікна. Збережи потрібні розміри і функції."},
      {"Тюдор","Стиль «Тюдор». Використай світла штукатурка з темним фахверком. Збережи потрібні розміри і функції."},
      {"Вікінги","Стиль «Вікінги». Використай зруб із перехресними гребенями. Збережи потрібні розміри і функції."},
      {"Японія","Стиль «Японія». Використай вигнуті карнизи, паперові перегородки. Збережи потрібні розміри і функції."},
      {"Альпи","Стиль «Альпи». Використай кам’яний цоколь і широкі балкони. Збережи потрібні розміри і функції."},
      {"Прованс","Стиль «Прованс». Використай світлі стіни, теракота, віконниці. Збережи потрібні розміри і функції."},
      {"Рим","Стиль «Рим». Використай аркади, атріум і мозаїка. Збережи потрібні розміри і функції."},
      {"Греція","Стиль «Греція». Використай колонада і фронтон. Збережи потрібні розміри і функції."},
      {"Мая","Стиль «Мая». Використай ступінчасті тераси, різьблений камінь. Збережи потрібні розміри і функції."},
      {"Пустеля","Стиль «Пустеля». Використай внутрішній двір та плаский дах. Збережи потрібні розміри і функції."},
      {"Тропіки","Стиль «Тропіки». Використай палі, навіси з листя. Збережи потрібні розміри і функції."},
      {"Фентезі","Стиль «Фентезі». Використай башточки і світні кристали. Збережи потрібні розміри і функції."},
      {"Морський","Стиль «Морський». Використай білене дерево, канати й маяки. Збережи потрібні розміри і функції."},
      {"Артдеко","Стиль «Артдеко». Використай симетрія і золоті вставки. Збережи потрібні розміри і функції."},
      {"Модерн","Стиль «Модерн». Використай скління та консольні перекриття. Збережи потрібні розміри і функції."},
      {"Бруталізм","Стиль «Бруталізм». Використай масивні кам’яні об’єми. Збережи потрібні розміри і функції."},
      {"Лофт","Стиль «Лофт». Використай цегла і сталеві рами. Збережи потрібні розміри і функції."},
      {"Пагода","Стиль «Пагода». Використай яруси з піднятими кутами. Збережи потрібні розміри і функції."},
      {"Скандинавія","Стиль «Скандинавія». Використай сосна, прості силуети й світлі стіни. Збережи потрібні розміри і функції."},
      {"Камінь","Стиль «Камінь». Використай кам’яна цегла, плити, бруківка. Збережи потрібні розміри і функції."},
      {"Темний дуб","Стиль «Темний дуб». Використай темна деревина зі світлими акцентами. Збережи потрібні розміри і функції."},
      {"Цегла","Стиль «Цегла». Використай червона кладка, аркові вікна. Збережи потрібні розміри і функції."},
      {"Пісковик","Стиль «Пісковик». Використай пісковик із різьбленими вставками. Збережи потрібні розміри і функції."},
      {"Кварц","Стиль «Кварц». Використай кварцові ребра і скло. Збережи потрібні розміри і функції."},
      {"Крижаний","Стиль «Крижаний». Використай лід та снігові виступи. Збережи потрібні розміри і функції."},
      {"Зарослі руїни","Стиль «Зарослі руїни». Використай мох, ліани, пошкоджені арки. Збережи потрібні розміри і функції."},
      {"Стимпанк","Стиль «Стимпанк». Використай латунні механізми й парові труби. Збережи потрібні розміри і функції."},
      {"Мідь і сталь","Стиль «Мідь і сталь». Використай мідні дахи й металеві балки. Збережи потрібні розміри і функції."},
      {"Ретрофутуризм","Стиль «Ретрофутуризм». Використай заокруглені модулі з кольоровими смугами. Збережи потрібні розміри і функції."},
      {"Гірнича база","Стиль «Гірнича база». Використай рейки, підпори і вантажні шахти. Збережи потрібні розміри і функції."},
      {"Реакторний зал","Стиль «Реакторний зал». Використай захисна оболонка й технічні галереї. Збережи потрібні розміри і функції."},
      {"Кіберпанк","Стиль «Кіберпанк». Використай темні фасади з тонкими світними лініями. Збережи потрібні розміри і функції."},
      {"Орбітальна база","Стиль «Орбітальна база». Використай герметичні шлюзи та стикувальні кільця. Збережи потрібні розміри і функції."},
      {"Лабораторія","Стиль «Лабораторія». Використай світлі панелі, скляні відсіки. Збережи потрібні розміри і функції."},
      {"Бункер","Стиль «Бункер». Використай подвійні ворота і вентиляція. Збережи потрібні розміри і функції."},
      {"Верф","Стиль «Верф». Використай крани та широкі доки. Збережи потрібні розміри і функції."},
      {"Екофабрика","Стиль «Екофабрика». Використай озеленені дахи і світлові шахти. Збережи потрібні розміри і функції."},
      {"Дизельпанк","Стиль «Дизельпанк». Використай клепані плити й вихлопні труби. Збережи потрібні розміри і функції."},
      {"Технохрам","Стиль «Технохрам». Використай осьова симетрія й механічні вівтарі. Збережи потрібні розміри і функції."}
   };
   private final GuiScreen parent;
   private GuiTextField name;
   private GuiTextField text;
   private PromptProfileLibrary library;
   private int selected = -1;
   private int page;
   private boolean multi;
   private boolean custom;
   private boolean industrial;
   private boolean readFailed;
   private String focus;
   private String deleteArmed;
   private String status = "";
   private long deleteUntil;

   public GuiDetailProfiles(GuiScreen var1, boolean var2) {
      this.parent = var1;
      this.multi = var2;
   }

   private static Path settings() {
      return new File(Minecraft.func_71410_x().field_71412_D, "config/ans_ai_studio/ans_detail_profiles.properties").toPath();
   }

   public static String decorate(String var0) {
      if (var0 != null && !var0.trim().isEmpty() && !var0.trim().startsWith("/") && StudioConfig.aiProvider != AiProvider.OFFLINE_ONLY) {
         try {
            PromptProfileLibrary var1 = PromptProfileLibrary.read(settings());
            return compose(var0, var1.preset, var1.chosen());
         } catch (RuntimeException | IOException var2) {
            return var0;
         }
      } else {
         return var0;
      }
   }

   static String compose(String var0, int var1, String var2) {
      if (var0 != null && !var0.trim().isEmpty() && !var0.trim().startsWith("/")) {
         String var3 = PromptProfileLibrary.clean(var2, 240);
         String var4 = var1 >= 0 && var1 < PROFILES.length ? PROFILES[var1][1] : "";
         return var4.isEmpty() && var3.isEmpty()
            ? var0
            : var0
               + "\n\nOptional detailing preferences (preserve the original requirements):"
               + (var4.isEmpty() ? "" : "\n- " + var4)
               + (var3.isEmpty() ? "" : "\n- " + var3);
      } else {
         return var0;
      }
   }

   private int left() {
      return Math.max(8, (this.field_146294_l - 440) / 2);
   }

   private int top() {
      return Math.max(4, (this.field_146295_m - 218) / 2);
   }

   private int width() {
      return this.field_146294_l - 2 * this.left();
   }

   private void button(int var1, int var2, int var3, int var4, String var5) {
      this.field_146292_n.add(new com.ans.autobuilder.client.gui.DarkPurpleStyle.StyledButton(var1,var2,var3,var4,17,var5.replace("§d",""),var1==selected || var5.startsWith("•") || var1==42));
   }

   public void func_73866_w_() {
      if (this.library == null) {
         try {
            this.library = PromptProfileLibrary.read(settings());
            this.selected = this.library.preset; this.industrial=selected>=20;
            if (this.library.migrated) {
               this.library.write(settings());
               this.library.migrated = false;
            }
         } catch (RuntimeException | IOException var11) {
            if (this.library == null) {
               this.library = new PromptProfileLibrary();
               this.readFailed = true;
            }

            this.status = "Не вдалося прочитати або перенести профілі.";
         }
      }

      String var1 = this.name == null ? "" : this.name.func_146179_b();
      String var2 = this.text == null ? "" : this.text.func_146179_b();
      this.name = null;
      this.text = null;
      this.field_146292_n.clear();
      int var3 = this.left();
      int var4 = this.top();
      int var5 = this.width();
      int var6 = var5 / 3;
      this.button(50, var3, var4 + 17, var6 - 2, !this.custom && !this.industrial ? "• Архітектура" : "Архітектура");
      this.button(60, var3 + var6, var4 + 17, var6 - 2, !this.custom && this.industrial ? "• Матеріали й техно" : "Матеріали й техно");
      this.button(51, var3 + 2 * var6, var4 + 17, var5 - 2 * var6, this.custom ? "• Власні" : "Власні");
      if (!this.custom) {
         for (int var7 = 0; var7 < 20; var7++) {
            int var8 = var7 % 4;
            int var9 = var7 + (this.industrial ? 20 : 0);
            this.button(
               var9,
               var3 + var8 * var5 / 4,
               var4 + 41 + var7 / 4 * 18,
               (var8 + 1) * var5 / 4 - var8 * var5 / 4 - 2,
               (var9 == this.selected ? "§d" : "") + PROFILES[var9][0]
            );
         }

         this.button(40, var3, var4 + 141, var5 / 2 - 2, this.multi ? "Кілька проходів: ТАК" : "Кілька проходів: НІ");
         this.button(41, var3 + var5 / 2 + 2, var4 + 141, var5 - var5 / 2 - 2, "Зняти стиль");
      } else {
         ArrayList var12 = new ArrayList<>(this.library.entries.keySet());
         int var13 = Math.max(1, (var12.size() + 3) / 4);
         this.page = Math.max(0, Math.min(this.page, var13 - 1));

         for (int var14 = 0; var14 < 4 && this.page * 4 + var14 < var12.size(); var14++) {
            String var10 = (String)var12.get(this.page * 4 + var14);
            this.button(
               100 + var14,
               var3 + var14 % 2 * var5 / 2,
               var4 + 39 + var14 / 2 * 18,
               var5 / 2 - 2,
               (var10.equals(this.focus) ? "§d" : (var10.equals(this.library.active) ? "§a" : "")) + var10
            );
         }

         this.button(52, var3, var4 + 76, 34, "<");
         this.button(53, var3 + 38, var4 + 76, 34, ">");
         this.button(54, var3 + 76, var4 + 76, Math.max(35, var5 - 76), "Новий / " + (this.page + 1) + "/" + var13);
         this.name = new GuiTextField(this.field_146289_q, var3 + 1, var4 + 98, var5 - 2, 17);
         this.name.func_146203_f(40);
         this.name.func_146180_a(var1);
         this.text = new GuiTextField(this.field_146289_q, var3 + 1, var4 + 126, var5 - 2, 17);
         this.text.func_146203_f(240);
         this.text.func_146180_a(var2);
         int var15 = var5 / 4;
         this.button(55, var3, var4 + 149, var15 - 2, "Зберегти як");
         this.button(56, var3 + var15, var4 + 149, var15 - 2, "Змінити");
         this.button(57, var3 + 2 * var15, var4 + 149, var15 - 2, "Використати");
         this.button(58, var3 + 3 * var15, var4 + 149, var5 - 3 * var15 - 2, this.deleteArmed != null ? "Підтвердити" : "Видалити");
         this.button(59, var3 + var5 / 2 + 2, var4 + 169, var5 - var5 / 2 - 2, "Вимкнути власний");
      }

      this.button(42, var3, var4 + 187, var5 / 2 - 2, "Зберегти й назад");
      this.button(43, var3 + var5 / 2 + 2, var4 + 187, var5 - var5 / 2 - 2, "Назад");
   }

   private boolean persist(PromptProfileLibrary var1, String var2) {
      if (this.readFailed) {
         this.status = "Старі профілі не прочитано; файл залишено без змін.";
         return false;
      } else {
         try {
            var1.write(settings());
            this.library = var1;
            this.status = var2;
            return true;
         } catch (RuntimeException | IOException var4) {
            this.status = "Помилка збереження. Старі профілі не змінено.";
            return false;
         }
      }
   }

   private void fill(String var1) {
      this.focus = var1;
      this.name.func_146180_a(var1 == null ? "" : var1);
      this.text.func_146180_a(var1 == null ? "" : this.library.entries.get(var1));
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 != 58) {
            this.deleteArmed = null;
         }

         if (var2 >= 0 && var2 < PROFILES.length && !this.custom) {
            this.selected = var2;
         } else if (var2 == 40) {
            this.multi = !this.multi;
         } else if (var2 == 41) {
            this.selected = -1;
         } else if (var2 == 42) {
            PromptProfileLibrary var3 = this.library.copy();
            var3.preset = this.selected;
            if (this.persist(var3, "")) {
               ((GuiAnsStudio)this.parent).ansPatchApplyDetail(this.multi);
               this.field_146297_k.func_147108_a(this.parent);
               return;
            }
         } else {
            if (var2 == 43) {
               this.field_146297_k.func_147108_a(this.parent);
               return;
            }

            if (var2 == 50 || var2 == 51 || var2 == 60) {
               this.custom = var2 == 51;
               this.industrial = var2 == 60;
               this.focus = null;
            } else if (var2 == 52 || var2 == 53) {
               this.page += var2 == 52 ? -1 : 1;
            } else if (var2 == 54) {
               this.fill(null);
            } else if (var2 >= 100 && var2 <= 103) {
               ArrayList var9 = new ArrayList<>(this.library.entries.keySet());
               int var10 = this.page * 4 + var2 - 100;
               if (var10 < var9.size()) {
                  this.fill((String)var9.get(var10));
               }
            } else if (var2 == 55 || var2 == 56) {
               String var8 = this.name.func_146179_b();
               String var4 = this.text.func_146179_b();
               PromptProfileLibrary var11 = this.library.copy();
               if (var2 == 56 && this.focus == null) {
                  this.status = "Спочатку вибери профіль зі списку.";
               } else if (!var11.put(var2 == 55 ? null : this.focus, var8, var4)) {
                  this.status = "Потрібні унікальна назва й текст. Ліміт: 48 профілів.";
               } else if (this.persist(var11, "Профіль збережено.")) {
                  this.focus = this.library.find(PromptProfileLibrary.clean(var8, 40));
                  this.page = (this.library.entries.size() - 1) / 4;
               }
            } else if (var2 != 57 && var2 != 59) {
               if (var2 == 58) {
                  long var7 = System.currentTimeMillis();
                  if (this.focus == null) {
                     this.status = "Спочатку вибери профіль зі списку.";
                  } else if (this.focus.equals(this.deleteArmed) && var7 <= this.deleteUntil) {
                     PromptProfileLibrary var5 = this.library.copy();
                     var5.delete(this.focus);
                     if (this.persist(var5, "Профіль видалено.")) {
                        this.fill(null);
                     }

                     this.deleteArmed = null;
                  } else {
                     this.deleteArmed = this.focus;
                     this.deleteUntil = var7 + 5000L;
                     this.status = "Підтвердь видалення протягом 5 секунд.";
                  }
               }
            } else if (var2 != 57 || this.focus != null && this.library.entries.containsKey(this.focus)) {
               PromptProfileLibrary var6 = this.library.copy();
               var6.active = var2 == 59 ? "" : this.focus;
               var6.preset = this.selected;
               this.persist(var6, var2 == 59 ? "Власний профіль вимкнено." : "Профіль застосовується до нових запитів.");
            } else {
               this.status = "Спочатку вибери або збережи профіль.";
            }
         }

         this.func_73866_w_();
      }
   }

   public void func_73876_c() {
      if (this.name != null) {
         this.name.func_146178_a();
      }

      if (this.text != null) {
         this.text.func_146178_a();
      }

      if (this.deleteArmed != null && System.currentTimeMillis() > this.deleteUntil) {
         this.deleteArmed = null;
         this.func_73866_w_();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else {
         if (this.name != null) {
            this.name.func_146201_a(var1, var2);
         }

         if (this.text != null) {
            this.text.func_146201_a(var1, var2);
         }
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (this.name != null) {
         this.name.func_146192_a(var1, var2, var3);
      }

      if (this.text != null) {
         this.text.func_146192_a(var1, var2, var3);
      }

      super.func_73864_a(var1, var2, var3);
   }

   public void func_73863_a(int var1, int var2, float var3) {
      int var4 = this.left();
      int var5 = this.top();
      int var6 = this.width();
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      UiTheme.drawPanel(var4-5,var5-3,var6+10,221,UiTheme.BG_PANEL,UiTheme.BORDER_SUBTLE);
      if(!custom && selected>=0) field_146289_q.func_78279_b(PROFILES[selected][1],var4+3,var5+162,var6-6,UiTheme.TEXT_MUTED);
      this.func_73732_a(this.field_146289_q, "Стиль запитів AI", this.field_146294_l / 2, var5 + 4, UiTheme.ACCENT_CYAN);
      if (this.custom) {
         this.func_73731_b(this.field_146289_q, "Назва", var4, var5 + 89, UiTheme.TEXT_PRIMARY);
         this.func_73731_b(this.field_146289_q, "Інструкції до 240 символів", var4, var5 + 117, UiTheme.TEXT_PRIMARY);
         this.name.func_146194_f();
         this.text.func_146194_f();
      }

      String var7 = this.status.isEmpty() ? "Активний власний: " + (this.library.active.isEmpty() ? "немає" : this.library.active) : this.status;
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var7, var6), var4, var5 + 207, UiTheme.TEXT_PRIMARY);
      super.func_73863_a(var1, var2, var3);
   }
}
