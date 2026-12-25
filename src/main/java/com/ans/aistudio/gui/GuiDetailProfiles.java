package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   public GuiDetailProfiles(GuiScreen guiScreen, boolean flag) {
      this.parent = guiScreen;
      this.multi = flag;
   }

   private static Path settings() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio/ans_detail_profiles.properties").toPath();
   }

   public static String decorate(String text2) {
      if (text2 != null && !text2.trim().isEmpty() && !text2.trim().startsWith("/") && StudioConfig.aiProvider != AiProvider.OFFLINE_ONLY) {
         try {
            PromptProfileLibrary read2 = PromptProfileLibrary.read(settings());
            return compose(text2, read2.preset, read2.chosen());
         } catch (RuntimeException | IOException ioException) {
            return text2;
         }
      } else {
         return text2;
      }
   }

   static String compose(String text2, int index, String text3) {
      if (text2 != null && !text2.trim().isEmpty() && !text2.trim().startsWith("/")) {
         String clean2 = PromptProfileLibrary.clean(text3, 240);
         String text4 = index >= 0 && index < PROFILES.length ? PROFILES[index][1] : "";
         return text4.isEmpty() && clean2.isEmpty()
            ? text2
            : text2
               + "\n\nOptional detailing preferences (preserve the original requirements):"
               + (text4.isEmpty() ? "" : "\n- " + text4)
               + (clean2.isEmpty() ? "" : "\n- " + clean2);
      } else {
         return text2;
      }
   }

   private int left() {
      return Math.max(8, (this.width - 440) / 2);
   }

   private int top() {
      return Math.max(4, (this.height - 218) / 2);
   }

   private int width() {
      return this.width - 2 * this.left();
   }

   private void button(int index, int index2, int index3, int index4, String text2) {
      this.buttonList.add(new com.ans.autobuilder.client.gui.DarkPurpleStyle.StyledButton(index,index2,index3,index4,17,text2.replaceAll("^(§d|• )",""),index==42).chosen(!text2.isEmpty() && (text2.startsWith("§d") || text2.startsWith("• "))));
   }

   public void initGui() {
      if (this.library == null) {
         try {
            this.library = PromptProfileLibrary.read(settings());
            this.selected = this.library.preset; this.industrial=selected>=20;
            if (this.library.migrated) {
               this.library.write(settings());
               this.library.migrated = false;
            }
         } catch (RuntimeException | IOException ioException) {
            if (this.library == null) {
               this.library = new PromptProfileLibrary();
               this.readFailed = true;
            }

            this.status = "Не вдалося прочитати або перенести профілі.";
         }
      }

      String text2 = this.name == null ? "" : this.name.getText();
      String text3 = this.text == null ? "" : this.text.getText();
      this.name = null;
      this.text = null;
      this.buttonList.clear();
      int left2 = this.left();
      int top2 = this.top();
      int width2 = this.width();
      int index = width2 / 3;
      this.button(50, left2, top2 + 17, index - 2, !this.custom && !this.industrial ? "• Архітектура" : "Архітектура");
      this.button(60, left2 + index, top2 + 17, index - 2, !this.custom && this.industrial ? "• Матеріали й техно" : "Матеріали й техно");
      this.button(51, left2 + 2 * index, top2 + 17, width2 - 2 * index, this.custom ? "• Власні" : "Власні");
      if (!this.custom) {
         for (int index2 = 0; index2 < 20; index2++) {
            int index3 = index2 % 4;
            int index4 = index2 + (this.industrial ? 20 : 0);
            this.button(
               index4,
               left2 + index3 * width2 / 4,
               top2 + 41 + index2 / 4 * 18,
               (index3 + 1) * width2 / 4 - index3 * width2 / 4 - 2,
               (index4 == this.selected ? "§d" : "") + PROFILES[index4][0]
            );
         }

         this.button(40, left2, top2 + 141, width2 / 2 - 2, this.multi ? "Кілька проходів: ТАК" : "Кілька проходів: НІ");
         this.button(41, left2 + width2 / 2 + 2, top2 + 141, width2 - width2 / 2 - 2, "Зняти стиль");
      } else {
         ArrayList arrayList = new ArrayList<>(this.library.entries.keySet());
         int max2 = Math.max(1, (arrayList.size() + 3) / 4);
         this.page = Math.max(0, Math.min(this.page, max2 - 1));

         for (int index5 = 0; index5 < 4 && this.page * 4 + index5 < arrayList.size(); index5++) {
            String get2 = (String)arrayList.get(this.page * 4 + index5);
            this.button(
               100 + index5,
               left2 + index5 % 2 * width2 / 2,
               top2 + 39 + index5 / 2 * 18,
               width2 / 2 - 2,
               (get2.equals(this.focus) ? "§d" : (get2.equals(this.library.active) ? "§a" : "")) + get2
            );
         }

         this.button(52, left2, top2 + 76, 34, "<");
         this.button(53, left2 + 38, top2 + 76, 34, ">");
         this.button(54, left2 + 76, top2 + 76, Math.max(35, width2 - 76), "Новий / " + (this.page + 1) + "/" + max2);
         this.name = new GuiTextField(this.fontRendererObj, left2 + 1, top2 + 98, width2 - 2, 17);
         this.name.setMaxStringLength(40);
         this.name.setText(text2);
         this.text = new GuiTextField(this.fontRendererObj, left2 + 1, top2 + 126, width2 - 2, 17);
         this.text.setMaxStringLength(240);
         this.text.setText(text3);
         int index6 = width2 / 4;
         this.button(55, left2, top2 + 149, index6 - 2, "Зберегти як");
         this.button(56, left2 + index6, top2 + 149, index6 - 2, "Змінити");
         this.button(57, left2 + 2 * index6, top2 + 149, index6 - 2, "Використати");
         this.button(58, left2 + 3 * index6, top2 + 149, width2 - 3 * index6 - 2, this.deleteArmed != null ? "Підтвердити" : "Видалити");
         this.button(59, left2 + width2 / 2 + 2, top2 + 169, width2 - width2 / 2 - 2, "Вимкнути власний");
      }

      this.button(42, left2, top2 + 187, width2 / 2 - 2, "Зберегти й назад");
      this.button(43, left2 + width2 / 2 + 2, top2 + 187, width2 - width2 / 2 - 2, "Назад");
   }

   private boolean persist(PromptProfileLibrary promptProfileLibrary, String text2) {
      if (this.readFailed) {
         this.status = "Старі профілі не прочитано; файл залишено без змін.";
         return false;
      } else {
         try {
            promptProfileLibrary.write(settings());
            this.library = promptProfileLibrary;
            this.status = text2;
            return true;
         } catch (RuntimeException | IOException ioException) {
            this.status = "Помилка збереження. Старі профілі не змінено.";
            return false;
         }
      }
   }

   private void fill(String text2) {
      this.focus = text2;
      this.name.setText(text2 == null ? "" : text2);
      this.text.setText(text2 == null ? "" : this.library.entries.get(text2));
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         int id2 = guiButton.id;
         if (id2 != 58) {
            this.deleteArmed = null;
         }

         if (id2 >= 0 && id2 < PROFILES.length && !this.custom) {
            this.selected = id2;
         } else if (id2 == 40) {
            this.multi = !this.multi;
         } else if (id2 == 41) {
            this.selected = -1;
         } else if (id2 == 42) {
            PromptProfileLibrary copy2 = this.library.copy();
            copy2.preset = this.selected;
            if (this.persist(copy2, "")) {
               ((GuiAnsStudio)this.parent).ansPatchApplyDetail(this.multi);
               this.mc.displayGuiScreen(this.parent);
               return;
            }
         } else {
            if (id2 == 43) {
               this.mc.displayGuiScreen(this.parent);
               return;
            }

            if (id2 == 50 || id2 == 51 || id2 == 60) {
               this.custom = id2 == 51;
               this.industrial = id2 == 60;
               this.focus = null;
            } else if (id2 == 52 || id2 == 53) {
               this.page += id2 == 52 ? -1 : 1;
            } else if (id2 == 54) {
               this.fill(null);
            } else if (id2 >= 100 && id2 <= 103) {
               ArrayList arrayList = new ArrayList<>(this.library.entries.keySet());
               int index = this.page * 4 + id2 - 100;
               if (index < arrayList.size()) {
                  this.fill((String)arrayList.get(index));
               }
            } else if (id2 == 55 || id2 == 56) {
               String text3 = this.name.getText();
               String text2 = this.text.getText();
               PromptProfileLibrary copy5 = this.library.copy();
               if (id2 == 56 && this.focus == null) {
                  this.status = "Спочатку вибери профіль зі списку.";
               } else if (!copy5.put(id2 == 55 ? null : this.focus, text3, text2)) {
                  this.status = "Потрібні унікальна назва й текст. Ліміт: 48 профілів.";
               } else if (this.persist(copy5, "Профіль збережено.")) {
                  this.focus = this.library.find(PromptProfileLibrary.clean(text3, 40));
                  this.page = (this.library.entries.size() - 1) / 4;
               }
            } else if (id2 != 57 && id2 != 59) {
               if (id2 == 58) {
                  long currentTimeMillis2 = System.currentTimeMillis();
                  if (this.focus == null) {
                     this.status = "Спочатку вибери профіль зі списку.";
                  } else if (this.focus.equals(this.deleteArmed) && currentTimeMillis2 <= this.deleteUntil) {
                     PromptProfileLibrary copy3 = this.library.copy();
                     copy3.delete(this.focus);
                     if (this.persist(copy3, "Профіль видалено.")) {
                        this.fill(null);
                     }

                     this.deleteArmed = null;
                  } else {
                     this.deleteArmed = this.focus;
                     this.deleteUntil = currentTimeMillis2 + 5000L;
                     this.status = "Підтвердь видалення протягом 5 секунд.";
                  }
               }
            } else if (id2 != 57 || this.focus != null && this.library.entries.containsKey(this.focus)) {
               PromptProfileLibrary copy4 = this.library.copy();
               copy4.active = id2 == 59 ? "" : this.focus;
               copy4.preset = this.selected;
               this.persist(copy4, id2 == 59 ? "Власний профіль вимкнено." : "Профіль застосовується до нових запитів.");
            } else {
               this.status = "Спочатку вибери або збережи профіль.";
            }
         }

         this.initGui();
      }
   }

   public void updateScreen() {
      if (this.name != null) {
         this.name.updateCursorCounter();
      }

      if (this.text != null) {
         this.text.updateCursorCounter();
      }

      if (this.deleteArmed != null && System.currentTimeMillis() > this.deleteUntil) {
         this.deleteArmed = null;
         this.initGui();
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         if (this.name != null) {
            this.name.textboxKeyTyped(ch, index);
         }

         if (this.text != null) {
            this.text.textboxKeyTyped(ch, index);
         }
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (this.name != null) {
         this.name.mouseClicked(index, index2, index3);
      }

      if (this.text != null) {
         this.text.mouseClicked(index, index2, index3);
      }

      super.mouseClicked(index, index2, index3);
   }

   public void drawScreen(int index, int index2, float scale) {
      int left2 = this.left();
      int top2 = this.top();
      int width2 = this.width();
      DarkPurpleStyle.backdrop(this.width, this.height);
      UiTheme.drawPanel(left2-5,top2-3,width2+10,226,UiTheme.BG_PANEL,UiTheme.BORDER_SUBTLE);
      if(!custom && selected>=0) fontRendererObj.drawSplitString(PROFILES[selected][1],left2+3,top2+162,width2-6,UiTheme.TEXT_MUTED);
      this.drawCenteredString(this.fontRendererObj, "Стиль запитів AI", this.width / 2, top2 + 4, UiTheme.ACCENT_CYAN);
      if (this.custom) {
         this.drawString(this.fontRendererObj, "Назва", left2, top2 + 89, UiTheme.TEXT_PRIMARY);
         this.drawString(this.fontRendererObj, "Інструкції до 240 символів", left2, top2 + 117, UiTheme.TEXT_PRIMARY);
         DarkPurpleStyle.field(this.name);
         DarkPurpleStyle.field(this.text);
      }

      String text2 = this.status.isEmpty() ? "Активний власний: " + (this.library.active.isEmpty() ? "немає" : this.library.active) : this.status;
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, width2), left2, top2 + 207, UiTheme.TEXT_PRIMARY);
      super.drawScreen(index, index2, scale);
   }
}
