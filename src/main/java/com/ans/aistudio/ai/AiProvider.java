package com.ans.aistudio.ai;

public enum AiProvider {
   HYBRID_AUTO("Hybrid Auto", "Авто: локальні → Free → офлайн"),
   OLLAMA("Ollama Local", "Локально · без ключа"),
   GEMINI("Gemini", "Квота / можлива оплата"),
   GROQ("Groq", "Квота / можлива оплата"),
   OPENROUTER("OpenRouter", "Платні / вибрані моделі"),
   OR_FREE("OpenRouter Free", "Free-моделі · потрібен ключ"),
   CLOUDFLARE("Workers AI", "Квота / можлива оплата"),
   LM("LM Studio", "Локально · без ключа"),
   CPP("llama.cpp", "Локально · без ключа"),
   CUSTOM("Custom API", "Власний сервер / API"),
   OFFLINE_ONLY("Offline Presets", "Офлайн · без мережі"),
   OPENAI("OpenAI GPT", "Платний API"),
   CLAUDE("Anthropic Claude", "Платний API"),
   DEEPSEEK("DeepSeek", "Платний API"),
   MISTRAL("Mistral", "Платний API"),
   SAMBA("SambaNova", "Free без картки / оплата"),
   CEREBRAS("Cerebras", "Пробні кредити / оплата");

   public final String label;
   public final String category;

   private AiProvider(String nullxx, String nullxxx) {
      this.label = nullxx;
      this.category = nullxxx;
   }

   public boolean mayBill() {
      switch (this) {
         case GEMINI:
         case GROQ:
         case OPENROUTER:
         case CLOUDFLARE:
         case OPENAI:
         case CLAUDE:
         case DEEPSEEK:
         case MISTRAL:
         case SAMBA:
         case CEREBRAS:
            return true;
         case OR_FREE:
         case LM:
         case CPP:
         case CUSTOM:
         case OFFLINE_ONLY:
         default:
            return false;
      }
   }

   public static AiProvider fromString(String var0) {
      if (var0 != null) {
         for (AiProvider var4 : values()) {
            if (var4.name().equalsIgnoreCase(var0.trim())) {
               return var4;
            }
         }
      }

      return HYBRID_AUTO;
   }

   public AiProvider next() {
      AiProvider[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }
}
