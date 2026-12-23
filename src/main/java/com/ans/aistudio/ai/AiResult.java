package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;

public class AiResult {
   public final StudioDocument document;
   public final String source;
   public final String message;
   public final String rawJson;

   public AiResult(StudioDocument var1, String var2, String var3, String var4) {
      this.document = var1;
      this.source = var2;
      this.message = var3;
      this.rawJson = var4;
   }
}
