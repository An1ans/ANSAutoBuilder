package com.ans.aistudio.ai;

import com.ans.aistudio.core.SchemeDoctor;
import com.ans.aistudio.core.SchemeFixes;
import com.ans.aistudio.core.StudioDocument;

public final class AiWorkshop {
   private AiWorkshop() {
   }

   public static StudioDocument copy(StudioDocument from) {
      StudioDocument to = new StudioDocument(from.getName(), 1, 1, 1);
      to.restoreSnapshot(from.createSnapshot());
      return to;
   }

   static AiResult repair(StudioDocument base) {
      StudioDocument doc = copy(base);
      int n = SchemeFixes.fix(doc, SchemeFixes.examine(base), SchemeDoctor.Kind.HOLE, false, false);
      return new AiResult(n == 0 ? null : doc, "Без AI", n == 0 ? "Дірок у стінах і даху не знайдено." : "Закрито дірок: " + n + ".", "");
   }
}
