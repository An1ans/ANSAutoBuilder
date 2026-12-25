package com.ans.aistudio.gui;

import java.util.ArrayList;
import java.util.List;

public final class StudioLayout {
   public static final int NORMAL = 0;
   public static final int NAV = 1;
   public static final int TOOL = 2;
   public static final int PRIMARY = 3;
   public static final int DANGER = 4;
   public final List<StudioLayout.Control> controls = new ArrayList<>();
   public final int width;
   public final int height;
   public final int left;
   public final int right;
   public final int panel;
   public final int step;
   public final int fieldX;
   public final int fieldY;
   public final int fieldW;
   public final int barY;
   public final int slotW;
   public final int slotX;
   public final int[] view;
   public final boolean focused;
   public final boolean labels;
   public final boolean wide;
   public final int section;

   public StudioLayout(int index, int index2, boolean flag, boolean flag2, int index3) {
      this.width = index;
      this.height = index2;
      this.focused = flag;
      this.section = index3;
      this.wide = index >= 610;
      this.labels = index >= 560 && index2 >= 348;
      this.left = flag ? 0 : (this.labels ? 94 : 48);
      this.right = flag ? 0 : (this.wide ? 164 : (index >= 430 ? 134 : 108));
      this.panel = index - this.right;
      this.fieldX = this.panel + 6;
      this.fieldW = this.right - 12;
      this.fieldY = 81;
      this.step = Math.min(24, (index2 - 149) / 7);
      this.barY = index2 - 44;
      this.view = new int[]{this.left + 1, 53 + SceneTabs.HEIGHT, this.panel - this.left - 2, this.barY - 54 - SceneTabs.HEIGHT};
      this.slotW = Math.min(30, (index - 12) / 10);
      this.slotX = Math.max(6, Math.min(index - 10 * this.slotW - 6, this.left + (this.panel - this.left - 10 * this.slotW) / 2));
      int index4 = 5;
      int[] intArray = new int[]{726, 12, 13, 132, 1001, 1002, 1003, 1004};
      String[] string = new String[]{flag2 ? "3D" : "2D", "", "", "", "Згори", "Спереду", "Збоку", "Ізо"};
      String[] string2 = new String[]{
         "Змінити режим  ·  Tab", "Скасувати  ·  Ctrl+Z", "Повторити  ·  Ctrl+Y", "У центр  ·  F", "Вид згори", "Передній вид", "Бічний вид", "Ізометрія"
      };

      for (int index5 = 0; index5 < intArray.length && (!flag2 || index5 < 4); index5++) {
         int index6 = index5 == 0 ? 31 : (index5 < 4 ? 21 : (index < 450 ? 26 : (index5 == 5 ? 53 : 39)));
         String text2 = index < 450 && index5 >= 4 ? new String[]{"Y", "Z", "X", "Ізо"}[index5 - 4] : string[index5];
         this.add(intArray[index5], index4, 31, index6, 17, text2, 0, string2[index5]);
         index4 += index6 + 2;
      }

      this.add(1005, index - 26, 31, 21, 17, "", 0, "Сховати або повернути панелі  ·  F4");
      if (index - index4 >= 125) {
         this.add(22, index - 110, 31, 80, 17, "Зберегти", 0, "Зберегти схему  ·  Ctrl+S");
      }

      if (!flag) {
         int[] intArray2 = flag2 ? new int[]{100, 101, 102, 103, 104, 105, 106, 107, 108, 109} : new int[]{140, 109, 100, 101, 102, 103, 107, 108, 143, 142, 145, 146, 147, 148, 149, 150, 151};
         String[] string3 = new String[]{"Пензель", "Гумка", "Лінія", "Бокс", "Рамка", "Диск", "Кільце", "Заливка", "Піпетка", "Виділення"};
         int index11 = this.labels ? Math.min(28, (this.barY - 74) / intArray2.length) : Math.min(30, (this.barY - 60) / ((intArray2.length + 1) / 2));

         for (int index7 = 0; index7 < intArray2.length; index7++) {
            int index8 = intArray2[index7];
            String text3 = index8 == 140 ? "Камера" : (index8 == 142 ? "Розмір" : (index8 == 143 ? "Заміна" : index8 >= 145 ? SmartTools.NAMES[index8 - 145] : index8 == 103 && !flag2 ? "Фігура" : string3[index8 - 100]));
            int index9 = this.labels ? 0 : index7 % 2;
            int index10 = this.labels ? index7 : index7 / 2;
            this.add(
               index8,
               4 + index9 * 21,
               (this.labels ? 72 : 58) + index10 * index11,
               this.labels ? this.left - 8 : 19,
               index11 - 2,
               this.labels ? text3 : "",
               2,
               (index8 >= 145 ? SmartTools.HINTS[index8 - 145] : index8 == 103 && !flag2 ? "Куб, куля, купол, арка, сходи та інші фігури" : text3) + (index8 == 140 ? "  ·  V" : (index8 == 100 ? "  ·  B" : (index8 == 101 ? "  ·  X" : "")))
            );
         }

         String[] textArray = this.right < 130 ? new String[]{"Вид", "Дії", "Файл"} : new String[]{"Сцена", "Дії", "Файл"};

         for (int index12 = 0; index12 < 3; index12++) {
            this.add(1010 + index12, this.fieldX + index12 * this.fieldW / 3, 58, this.fieldW / 3 - 1, 18, textArray[index12], 1, textArray[index12]);
         }

         if (index3 == 0) {
            int index13 = 81 + this.step;
            this.add(10, this.fieldX, index13, 20, this.step - 2, "-", 0, "Шар нижче  ·  PgDn");
            this.add(11, this.fieldX + this.fieldW - 20, index13, 20, this.step - 2, "+", 0, "Шар вище  ·  PgUp");
            this.pair(2, flag2 ? 727 : 130, flag2 ? "Низ" : "Зріз", flag2 ? 1006 : 131, flag2 ? "Сітка" : "Осі");
            this.pair(3, 134, "Sym X", 135, "Sym Z");
            this.row(4, 1007, "Блоки", 0, "Палітра блоків  ·  M");
            this.row(5, flag2 ? 132 : 133, flag2 ? "У центр" : "Текстури", 0, "Перемкнути відображення");
         } else if (index3 == 1) {
            this.actions();
         } else if (index3 == 3) {
            this.add(1510, this.fieldX, this.barY - 22, this.fieldW * 2 / 3 - 1, 19, "Збудувати", 3, "Збудувати  ·  Enter");
            this.add(1511, this.fieldX + this.fieldW * 2 / 3 + 1, this.barY - 22, this.fieldW / 3 - 1, 19, "Знову", 0, "Прибрати точки й почати знову  ·  Esc");
         } else if (index3 == 4) {
            // the settings of the tool are drawn by SmartTools
         } else {
            this.row(1, 22, "Зберегти", 3, "Зберегти .schematic");
            this.pair(2, 1008, "Нова", 722, "Файл");
            this.row(3, 710, "Останній", 0, "Відкрити останню схему");
            this.row(4, 21, "Імпорт сцени", 0, "Завантажити активну схему зі Schematica");
            this.row(5, 392, "Матеріали", 0, "Експорт списку матеріалів");
            this.row(6, 19, "Очистити", 4, "Прибрати всі блоки");
         }

         if (index3 != 3) this.add(20, this.fieldX, this.barY - 22, this.fieldW, 19, "У Schematica", 3, "Передати поточну схему до Schematica");
      }
   }

   /** Captions between the groups appear only where the window is tall enough. */
   public boolean captions() {
      return this.barY - 26 - 81 - 7 * this.step >= 36;
   }

   private void actions() {
      String[][] rows = {
         {"1501", "Усе", "Виділити все"}, {"1502", "Зняти", "Зняти виділення"},
         {"136", "Копія", "Скопіювати виділене або всю сцену"}, {"137", "Встав.", "Вставити на активний шар"},
         {"14", "90°", "Повернути сцену на 90°  ·  R"}, {"1503", "Стерти", "Стерти виділене  ·  Del"},
         {"15", "Дзер. X", "Віддзеркалити виділене або сцену вздовж X"}, {"16", "Дзер. Z", "Віддзеркалити виділене або сцену вздовж Z"},
         {"17", "Порожн.", "Прибрати блоки всередині, лишити оболонку"}, {"18", "Обріз.", "Обрізати порожні краї сцени"},
         {"138", "Світло", "Розставити світильники там, де темно"}, {"151", "Декор", SmartTools.HINTS[6]}
      };
      int gap = this.captions() ? 12 : 0;

      for (int i = 0; i < rows.length; i++) {
         int row = i / 2 < 2 ? i / 2 : i / 2 + 1;
         int y = 81 + row * this.step + gap * (row < 3 ? 1 : row < 6 ? 2 : 3);
         this.add(Integer.parseInt(rows[i][0]), i % 2 == 0 ? this.fieldX : this.fieldX + this.fieldW / 2 + 1, y, this.fieldW / 2 - 1, this.step - 2, rows[i][1], 0, rows[i][2]);
      }

      String[] sides = {"X-", "X+", "Z-", "Z+", "Y-", "Y+"};

      for (int i = 0; i < 6; i++) {
         this.add(1504 + i, this.fieldX + i * this.fieldW / 6, 81 + 2 * this.step + gap, this.fieldW / 6 - 1, this.step - 2, sides[i], 0,
            "Зсунути виділене на блок: " + new String[]{"на захід", "на схід", "на північ", "на південь", "вниз", "вгору"}[i]);
      }
   }

   private void pair(int index, int index2, String text2, int index3, String text3) {
      this.add(index2, this.fieldX, 81 + index * this.step, this.fieldW / 2 - 1, this.step - 2, text2, 0, text2);
      this.add(
         index3, this.fieldX + this.fieldW / 2 + 1, 81 + index * this.step, this.fieldW / 2 - 1, this.step - 2, text3, 0, text3
      );
   }

   private void row(int index, int index2, String text2, int index3, String text3) {
      this.add(index2, this.fieldX, 81 + index * this.step, this.fieldW, this.step - 2, text2, index3, text3);
   }

   private void add(int index, int index2, int index3, int index4, int index5, String text2, int index6, String text3) {
      this.controls.add(new StudioLayout.Control(index, index2, index3, index4, index5, text2, index6, text3));
   }

   public static List<StudioLayout.Control> header(int index) {
      ArrayList arrayList = new ArrayList();
      boolean flag = index >= 540;
      byte value = 108;
      String[] textArray = flag
         ? new String[]{"Редактор", "AI чат", "Пресети", "Форми", "Параметри", "Ще"}
         : new String[]{"3D", "AI", "Прес.", "Форми", "Опції", "+"};
      int min2 = Math.min(99, (index - value - 4) / 6);
      int[] intArray = new int[]{1, 2, 3, 5, 4, 1300};

      for (int index2 = 0; index2 < 6; index2++) {
         arrayList.add(new StudioLayout.Control(intArray[index2], value + index2 * min2, 3, min2 - 1, 21, textArray[index2], 1, textArray[index2]));
      }

      return arrayList;
   }

   public static final class Control {
      public final int id;
      public final int x;
      public final int y;
      public final int w;
      public final int h;
      public final int kind;
      public final String text;
      public final String tip;

      Control(int index, int index2, int index3, int index4, int index5, String text2, int index6, String text3) {
         this.id = index;
         this.x = index2;
         this.y = index3;
         this.w = index4;
         this.h = index5;
         this.text = text2;
         this.kind = index6;
         this.tip = text3;
      }

      public boolean contains(int index, int index2) {
         return this.x <= index && index < this.x + this.w && this.y <= index2 && index2 < this.y + this.h;
      }
   }
}
