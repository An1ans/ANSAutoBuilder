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

   public StudioLayout(int var1, int var2, boolean var3, boolean var4, int var5) {
      this.width = var1;
      this.height = var2;
      this.focused = var3;
      this.section = var5;
      this.wide = var1 >= 610;
      this.labels = var1 >= 560 && var2 >= 348;
      this.left = var3 ? 0 : (this.labels ? 94 : 48);
      this.right = var3 ? 0 : (this.wide ? 164 : (var1 >= 430 ? 134 : 108));
      this.panel = var1 - this.right;
      this.fieldX = this.panel + 6;
      this.fieldW = this.right - 12;
      this.fieldY = 81;
      this.step = Math.min(24, (var2 - 149) / 7);
      this.barY = var2 - 44;
      this.view = new int[]{this.left + 1, 53, this.panel - this.left - 2, this.barY - 54};
      this.slotW = Math.min(30, (var1 - 12) / 10);
      this.slotX = Math.max(6, Math.min(var1 - 10 * this.slotW - 6, this.left + (this.panel - this.left - 10 * this.slotW) / 2));
      int var6 = 5;
      int[] var7 = new int[]{726, 12, 13, 132, 1001, 1002, 1003, 1004};
      String[] var8 = new String[]{var4 ? "3D" : "2D", "", "", "", "Згори", "Спереду", "Збоку", "Ізо"};
      String[] var9 = new String[]{
         "Змінити режим  ·  Tab", "Скасувати  ·  Ctrl+Z", "Повторити  ·  Ctrl+Y", "У центр  ·  F", "Вид згори", "Передній вид", "Бічний вид", "Ізометрія"
      };

      for (int var10 = 0; var10 < var7.length && (!var4 || var10 < 4); var10++) {
         int var11 = var10 == 0 ? 31 : (var10 < 4 ? 21 : (var1 < 450 ? 26 : (var10 == 5 ? 53 : 39)));
         String var12 = var1 < 450 && var10 >= 4 ? new String[]{"Y", "Z", "X", "Ізо"}[var10 - 4] : var8[var10];
         this.add(var7[var10], var6, 31, var11, 17, var12, 0, var9[var10]);
         var6 += var11 + 2;
      }

      this.add(1005, var1 - 26, 31, 21, 17, "", 0, "Сховати або повернути панелі  ·  F4");
      if (var1 - var6 >= 125) {
         this.add(22, var1 - 110, 31, 80, 17, "Зберегти", 0, "Зберегти схему  ·  Ctrl+S");
      }

      if (var3) {
         EditorSidebarTools.layout(this);
      } else {
         int[] var18 = var4 ? new int[]{100, 101, 102, 103, 104, 105, 106, 107, 108, 109} : new int[]{140, 100, 101, 109, 142, 143, 108, 107, 103, 104};
         String[] var19 = new String[]{"Пензель", "Гумка", "Лінія", "Бокс", "Рамка", "Диск", "Кільце", "Заливка", "Піпетка", "Виділення"};
         int var20 = this.labels ? Math.min(28, (this.barY - 74) / 10) : Math.min(30, (this.barY - 64) / 5);

         for (int var13 = 0; var13 < var18.length; var13++) {
            int var14 = var18[var13];
            String var15 = var14 == 140 ? "Камера" : (var14 == 142 ? "Розмір" : (var14 == 143 ? "Заміна" : var19[var14 - 100]));
            int var16 = this.labels ? 0 : var13 % 2;
            int var17 = this.labels ? var13 : var13 / 2;
            this.add(
               var14,
               4 + var16 * 21,
               (this.labels ? 72 : 58) + var17 * var20,
               this.labels ? this.left - 8 : 19,
               var20 - 2,
               this.labels ? var15 : "",
               2,
               var15 + (var14 == 140 ? "  ·  V" : (var14 == 100 ? "  ·  B" : (var14 == 101 ? "  ·  X" : "")))
            );
         }

         String[] var21 = this.right < 130 ? new String[]{"Вид", "Дії", "Файл"} : new String[]{"Сцена", "Правки", "Файл"};

         for (int var22 = 0; var22 < 3; var22++) {
            this.add(1010 + var22, this.fieldX + var22 * this.fieldW / 3, 58, this.fieldW / 3 - 1, 18, var21[var22], 1, var21[var22]);
         }

         if (var5 == 0) {
            int var23 = 81 + this.step;
            this.add(10, this.fieldX, var23, 20, this.step - 2, "-", 0, "Шар нижче  ·  PgDn");
            this.add(11, this.fieldX + this.fieldW - 20, var23, 20, this.step - 2, "+", 0, "Шар вище  ·  PgUp");
            this.pair(2, var4 ? 727 : 130, var4 ? "Низ" : "Зріз", var4 ? 1006 : 131, var4 ? "Сітка" : "Осі");
            this.pair(3, 134, "Sym X", 135, "Sym Z");
            this.row(4, 1007, "Блоки", 0, "Палітра блоків  ·  M");
            this.row(5, var4 ? 132 : 133, var4 ? "У центр" : "Текстури", 0, "Перемкнути відображення");
         } else if (var5 == 1) {
            this.pair(0, 12, "Undo", 13, "Redo");
            this.pair(1, 15, "Flip X", 16, "Flip Z");
            this.pair(2, 136, "Копія", 137, "Встав.");
            this.pair(3, 17, "Пусто", 18, "Обріз.");
            this.pair(4, 138, "Світло", 139, "Мікс");
            this.row(5, 14, "Повернути 90°", 0, "Повернути схему  ·  R");
            this.row(6, 720, "Інструм. / декор", 0, "Додати деталі до фасаду");
         } else {
            this.row(1, 22, "Зберегти", 3, "Зберегти .schematic");
            this.pair(2, 1008, "Нова", 722, "Файл");
            this.row(3, 710, "Останній", 0, "Відкрити останню схему");
            this.row(4, 21, "Імпорт сцени", 0, "Завантажити активну схему зі Schematica");
            this.row(5, 392, "Матеріали", 0, "Експорт списку матеріалів");
            this.row(6, 19, "Очистити", 4, "Прибрати всі блоки");
         }

         this.add(20, this.fieldX, this.barY - 22, this.fieldW, 19, "У Schematica", 3, "Передати поточну схему до Schematica");
         EditorSidebarTools.layout(this);
      }
   }

   private void pair(int var1, int var2, String var3, int var4, String var5) {
      this.add(var2, this.fieldX, 81 + var1 * this.step, this.fieldW / 2 - 1, this.step - 2, var3, 0, var2 == 17 ? "Зробити порожнистою" : var3);
      this.add(
         var4, this.fieldX + this.fieldW / 2 + 1, 81 + var1 * this.step, this.fieldW / 2 - 1, this.step - 2, var5, 0, var4 == 18 ? "Обрізати до вмісту" : var5
      );
   }

   private void row(int var1, int var2, String var3, int var4, String var5) {
      this.add(var2, this.fieldX, 81 + var1 * this.step, this.fieldW, this.step - 2, var3, var4, var5);
   }

   private void add(int var1, int var2, int var3, int var4, int var5, String var6, int var7, String var8) {
      this.controls.add(new StudioLayout.Control(var1, var2, var3, var4, var5, var6, var7, var8));
   }

   public static List<StudioLayout.Control> header(int var0) {
      ArrayList var1 = new ArrayList();
      boolean var2 = var0 >= 540;
      byte var3 = 108;
      String[] var4 = var2
         ? new String[]{"Редактор", "AI чат", "Пресети", "Генератори", "Параметри", "Ще"}
         : new String[]{"3D", "AI", "Прес.", "Форми", "Опції", "+"};
      int var5 = Math.min(99, (var0 - var3 - 4) / 6);
      int[] var6 = new int[]{1, 2, 3, 5, 4, 1300};

      for (int var7 = 0; var7 < 6; var7++) {
         var1.add(new StudioLayout.Control(var6[var7], var3 + var7 * var5, 3, var5 - 1, 21, var4[var7], 1, var4[var7]));
      }

      return var1;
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

      Control(int var1, int var2, int var3, int var4, int var5, String var6, int var7, String var8) {
         this.id = var1;
         this.x = var2;
         this.y = var3;
         this.w = var4;
         this.h = var5;
         this.text = var6;
         this.kind = var7;
         this.tip = var8;
      }

      public boolean contains(int var1, int var2) {
         return this.x <= var1 && var1 < this.x + this.w && this.y <= var2 && var2 < this.y + this.h;
      }
   }
}
