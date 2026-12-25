package com.ans.aistudio.ai;

/**
 * One AI service. The key, model and address are the player's settings and are loaded by StudioConfig;
 * an empty model means "pick automatically from the live list".
 */
public enum AiProvider {
   HYBRID_AUTO("Гібрид · авто", Kind.AUTO, "", "", "", "", "Сам бере модель, яка зараз працює, і перемикається, якщо вона впала або вичерпала ліміт."),
   KILO("Kilo Gateway", Kind.OPEN, "https://api.kilo.ai/api/gateway", "", "",
      "reflection/beam-contributor,upstage/solar-mini,particle-ai/particle-1:free,prime-intellect/,kilo-auto/free,stealth/glyph-cluster,nvidia/nemotron-3.5-lightning",
      "Безкоштовні моделі без ключа, до 200 запитів на годину. Запити можуть зберігатися сервісом, тому не пиши особистого."),
   POLLINATIONS("Pollinations", Kind.OPEN, "https://text.pollinations.ai", "", "", "openai-fast", "Безкоштовно без ключа, але малий денний ліміт на мережу."),
   LLM7("LLM7", Kind.OPEN, "https://api.llm7.io/v1", "", "", "default", "Безкоштовно без ключа, запасний варіант."),
   GEMINI("Google Gemini", Kind.FREE_KEY, "https://generativelanguage.googleapis.com/v1beta/openai", "geminiApiKey", "aistudio.google.com/apikey",
      "^gemini-[\\d.]+-flash$,^gemini-[\\d.]+-flash-lite$,^gemini-.*flash", "Безкоштовний ключ від Google з денним лімітом. Добре розуміє фото."),
   GROQ("Groq", Kind.FREE_KEY, "https://api.groq.com/openai/v1", "groqApiKey", "console.groq.com/keys",
      "gpt-oss-120b,llama-4,llama-3.3-70b,qwen", "Дуже швидкі відкриті моделі. Ключ безкоштовний, з лімітом."),
   OPENROUTER("OpenRouter", Kind.FREE_KEY, "https://openrouter.ai/api/v1", "openRouterApiKey", "openrouter.ai/keys",
      "z-ai/glm.*:free$,qwen.*:free$,google/gemma.*31b.*:free$,^openrouter/free$,:free$", "Один ключ до сотень моделей. «Авто» бере лише безкоштовні, платну вибери зі списку."),
   MISTRAL("Mistral", Kind.FREE_KEY, "https://api.mistral.ai/v1", "mistralKey", "console.mistral.ai/api-keys",
      "^mistral-medium-latest$,^mistral-large-latest$,^mistral-small-latest$", "Є безкоштовний план з лімітом."),
   CEREBRAS("Cerebras", Kind.FREE_KEY, "https://api.cerebras.ai/v1", "cerebrasKey", "cloud.cerebras.ai", "glm,gpt-oss-120b,qwen", "Найшвидша генерація. Є безкоштовний план."),
   SAMBA("SambaNova", Kind.FREE_KEY, "https://api.sambanova.ai/v1", "sambaKey", "cloud.sambanova.ai/apis", "glm,minimax,gpt-oss-120b,gemma", "Відкриті моделі, є безкоштовний план."),
   CLOUDFLARE("Cloudflare AI", Kind.FREE_KEY, "", "cloudKey", "dash.cloudflare.com/profile/api-tokens",
      "gpt-oss-120b,glm,qwen,llama-4,llama-3.3-70b", "Потрібні токен Workers AI та Account ID. Є денний безкоштовний обсяг."),
   CLAUDE("Claude", Kind.PAID, "https://api.anthropic.com/v1", "claudeKey", "platform.claude.com/settings/keys",
      "^claude-sonnet,^claude-haiku,^claude-opus", "Платний. Дуже якісні схеми, розуміє фото."),
   OPENAI("OpenAI", Kind.PAID, "https://api.openai.com/v1", "openAiKey", "platform.openai.com/api-keys",
      "^gpt-[\\d.]+-mini$,^gpt-[\\d.]+$,^gpt-", "Платний. Розуміє фото."),
   DEEPSEEK("DeepSeek", Kind.PAID, "https://api.deepseek.com", "deepSeekKey", "platform.deepseek.com/api_keys", "flash,chat,deepseek", "Платний, але дуже дешевий."),
   OLLAMA("Ollama", Kind.LOCAL, "", "", "ollama.com/download", "coder,qwen,gemma,llama", "Модель на твоєму ПК: без ключів і лімітів. Спочатку запусти Ollama."),
   LM("LM Studio", Kind.LOCAL, "http://127.0.0.1:1234/v1", "", "lmstudio.ai", "coder,qwen,gemma,llama", "Модель на твоєму ПК. У LM Studio увімкни Local Server."),
   CPP("llama.cpp", Kind.LOCAL, "http://127.0.0.1:8080/v1", "", "", "", "Локальний llama-server на порту 8080."),
   CUSTOM("Свій сервер", Kind.LOCAL, "", "customKey", "", "", "Будь-який OpenAI-сумісний сервер. Вкажи Base URL, наприклад http://localhost:1234/v1."),
   OFFLINE_ONLY("Без AI · шаблони", Kind.OFFLINE, "", "", "", "", "Готові будівлі за ключовими словами, без інтернету.");

   public enum Kind {
      AUTO("Автоматично"), OPEN("Безкоштовно, без ключа"), FREE_KEY("Безкоштовний ключ"), PAID("Платні"), LOCAL("На твоєму ПК"), OFFLINE("Без інтернету");

      public final String label;

      Kind(String label) {
         this.label = label;
      }
   }

   public final String label;
   public final Kind kind;
   /** Name of the key in the config file, empty when the service takes none. */
   public final String keyName;
   public final String site;
   public final String about;
   final String[] prefer;
   private final String base;
   public volatile String key = "";
   public volatile String model = "";
   /** Address for OLLAMA and CUSTOM, account ID for CLOUDFLARE. */
   public volatile String url = "";

   AiProvider(String label, Kind kind, String base, String keyName, String site, String prefer, String about) {
      this.label = label;
      this.kind = kind;
      this.base = base;
      this.keyName = keyName;
      this.site = site;
      this.prefer = prefer.split(",");
      this.about = about;
      if (label.equals("Ollama")) url = "http://localhost:11434";
      if (label.equals("Свій сервер")) url = "http://localhost:1234/v1";
   }

   /** A service that talks over the network, as opposed to the hybrid and the templates. */
   public boolean remote() {
      return kind != Kind.AUTO && kind != Kind.OFFLINE;
   }

   public boolean needsKey() {
      return kind == Kind.FREE_KEY || kind == Kind.PAID;
   }

   public boolean hasUrl() {
      return this == OLLAMA || this == CUSTOM || this == CLOUDFLARE;
   }

   /** Requests that spend the player's own quota or money. */
   public boolean metered() {
      return !key.isEmpty();
   }

   public boolean ready() {
      return remote() && (!needsKey() || !key.isEmpty()) && (this != CLOUDFLARE || url.matches("[0-9a-fA-F]{32}"));
   }

   /** Base address without a trailing slash; accepts what people paste, including a full chat address. */
   String base() {
      String text = this == CLOUDFLARE ? "https://api.cloudflare.com/client/v4/accounts/" + url + "/ai/v1" : base.isEmpty() ? url.trim() : base;
      text = text.replaceAll("/+$", "").replaceAll("/chat/completions$", "").replaceAll("/+$", "");
      if (this == OLLAMA) text = text.replaceAll("/(api|v1)$", "") + "/v1";
      return text;
   }

   String chatUrl() {
      return this == CLAUDE ? base() + "/messages" : this == POLLINATIONS ? base() + "/openai" : base() + "/chat/completions";
   }

   public static AiProvider fromString(String name) {
      if ("OR_FREE".equalsIgnoreCase(name)) return OPENROUTER;
      for (AiProvider value : values()) if (value.name().equalsIgnoreCase(name)) return value;
      return HYBRID_AUTO;
   }
}
