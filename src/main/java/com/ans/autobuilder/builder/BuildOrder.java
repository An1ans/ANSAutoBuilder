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
      BuildOrder[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   public static BuildOrder fromOrdinal(int var0) {
      BuildOrder[] var1 = values();
      return var0 >= 0 && var0 < var1.length ? var1[var0] : SUPPORTS_FIRST;
   }
}
