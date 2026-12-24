package com.ans.autobuilder.builder;

import java.util.HashMap;
import java.util.Map;

/** AE2 crafts submitted without a link: not re-ordered until the items are used or the cooldown ends. */
final class OutstandingCrafts {
   static final long COOLDOWN_MS = 120000L;
   private final Map<Integer, long[]> crafts = new HashMap<>();

   void submitted(int key, int count, long now) {
      this.crafts.put(key, new long[]{now + COOLDOWN_MS, count});
   }

   void consumed(int key) {
      long[] craft = this.crafts.get(key);
      if (craft != null && --craft[1] <= 0L) {
         this.crafts.remove(key);
      }
   }

   boolean pending(int key, long now) {
      long[] craft = this.crafts.get(key);
      return craft != null && now < craft[0];
   }
}
