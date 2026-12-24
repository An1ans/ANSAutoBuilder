package com.ans.aistudio.ai;

import com.ans.aistudio.core.StudioDocument;

public class AiResult {
   public final StudioDocument document;
   public final String source;
   public final String message;
   public final String rawJson;

   public AiResult(StudioDocument studioDocument2, String string5, String string6, String string7) {
      this.document = studioDocument2;
      this.source = string5;
      this.message = string6;
      this.rawJson = string7;
   }
}
