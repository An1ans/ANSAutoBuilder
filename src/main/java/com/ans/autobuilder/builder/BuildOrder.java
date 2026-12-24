package com.ans.autobuilder.builder;

public enum BuildOrder {
   SUPPORTS_FIRST("Спочатку опори"),
   BOTTOM_UP("Знизу вгору"),
   LAYERS("Шарами"),
   NEAREST_FIRST("Спочатку найближче"),
   MATERIAL_FIRST("Спочатку матеріал");

   public final String displayName;

   private BuildOrder(String nullxx) {
      this.displayName = nullxx;
   }

   public BuildOrder next() {
      BuildOrder[] buildOrders = values();
      return buildOrders[(this.ordinal() + 1) % buildOrders.length];
   }

   public static BuildOrder fromOrdinal(int value) {
      BuildOrder[] buildOrders = values();
      return value >= 0 && value < buildOrders.length ? buildOrders[value] : SUPPORTS_FIRST;
   }
}
