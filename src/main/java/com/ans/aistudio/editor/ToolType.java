package com.ans.aistudio.editor;

public enum ToolType {
   BRUSH("Пензель"),
   ERASER("Гумка"),
   LINE("Лінія"),
   RECT("Прямок."),
   RECT_HOLLOW("Рамка"),
   CIRCLE("Коло"),
   CIRCLE_HOLLOW("Кільце"),
   FILL("Заливка"),
   EYEDROPPER("Піпетка"),
   SELECT("Вибір");

   public final String label;

   private ToolType(String nullxx) {
      this.label = nullxx;
   }
}
