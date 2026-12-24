package com.ans.aistudio;

import com.ans.aistudio.ai.AiProvider;
import com.ans.aistudio.ai.AiQuota;
import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class StudioConfig {
   private static Configuration config;
   public static AiProvider aiProvider = AiProvider.HYBRID_AUTO;
   public static String cloudAccount = "";
   public static String cloudKey = "";
   public static String cloudModel = "@cf/meta/llama-3.1-8b-instruct";
   public static String lmModel = "local-model";
   public static String cppModel = "local-model";
   public static boolean spinPreview = true;
   public static boolean chatWarnings = true;
   public static String customUrl = "http://localhost:1234/v1/chat/completions";
   public static String customModel = "local-model";
   public static String customKey = "";
   public static String ollamaUrl = "http://localhost:11434";
   public static String ollamaModel = "qwen2.5-coder:7b";
   public static String geminiApiKey = "";
   public static final String[] GEMINI_MODELS = new String[]{"gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-3.8-flash"};
   public static String geminiModel = "gemini-3.5-flash-lite";
   public static String groqApiKey = "";
   public static String groqModel = "llama-3.3-70b-versatile";
   public static String openRouterApiKey = "";
   public static String openRouterModel = "openrouter/free";
   public static String freeRouterModel = "openrouter/free";
   public static String openAiKey = "";
   public static String openAiModel = "gpt-5.4-mini";
   public static String claudeKey = "";
   public static String claudeModel = "claude-haiku-5-5";
   public static String deepSeekKey = "";
   public static String deepSeekModel = "deepseek-flash";
   public static String mistralKey = "";
   public static String mistralModel = "mistral-small-latest";
   public static String sambaKey = "";
   public static String sambaModel = "gpt-oss-120b";
   public static String cerebrasKey = "";
   public static String cerebrasModel = "gpt-oss-120b";
   public static boolean aiMemoryEnabled = false;
   public static String aiMemoryText = "";
   public static boolean allowBillable = false;
   public static volatile boolean aiQuotaCache = true;
   public static volatile boolean aiQuotaCooldown = true;
   public static volatile boolean aiQuotaLocalEdits = true;
   public static volatile int aiQuotaDailyRequests = 0;
   public static volatile int aiQuotaDailyInputUnits = 0;
   public static int connectTimeoutMs = 4000;
   public static int readTimeoutMs = 60000;
   public static int defaultWidth = 24;
   public static int defaultHeight = 16;
   public static int defaultLength = 24;
   public static int maxUndoHistory = 80;
   public static boolean showOnionSkin = true;
   public static boolean showGrid = true;
   public static boolean showWorldOverlay = true;
   public static boolean autoPushToSchematica = true;

   public static void load(File file) {
      AiQuota.configure(file);
      config = new Configuration(file);
      config.load();
      sync(false);
   }

   public static void sync(boolean flag) {
      if (config != null) {
         String text = "ai";
         String text2 = "editor";
         if (flag) {
            config.get(text, "aiQuotaCache", aiQuotaCache).set(aiQuotaCache);
            config.get(text, "aiQuotaCooldown", aiQuotaCooldown).set(aiQuotaCooldown);
            config.get(text, "aiQuotaLocalEdits", aiQuotaLocalEdits).set(aiQuotaLocalEdits);
            config.get(text, "aiQuotaDailyRequests", aiQuotaDailyRequests).set(aiQuotaDailyRequests);
            config.get(text, "aiQuotaDailyInputUnits", aiQuotaDailyInputUnits).set(aiQuotaDailyInputUnits);
            config.get(text, "aiMemoryEnabled", aiMemoryEnabled).set(aiMemoryEnabled);
            config.get(text, "aiMemoryText", aiMemoryText).set(aiMemoryText);
            config.get(text, "sambaKey", sambaKey).set(sambaKey);
            config.get(text, "sambaModel", sambaModel).set(sambaModel);
            config.get(text, "cerebrasKey", cerebrasKey).set(cerebrasKey);
            config.get(text, "cerebrasModel", cerebrasModel).set(cerebrasModel);
            config.get(text, "openAiKey", openAiKey).set(openAiKey);
            config.get(text, "openAiModel", openAiModel).set(openAiModel);
            config.get(text, "claudeKey", claudeKey).set(claudeKey);
            config.get(text, "claudeModel", claudeModel).set(claudeModel);
            config.get(text, "deepSeekKey", deepSeekKey).set(deepSeekKey);
            config.get(text, "deepSeekModel", deepSeekModel).set(deepSeekModel);
            config.get(text, "mistralKey", mistralKey).set(mistralKey);
            config.get(text, "mistralModel", mistralModel).set(mistralModel);
            config.get(text, "allowBillable", allowBillable).set(allowBillable);
            config.get(text, "cloudAccount", cloudAccount).set(cloudAccount);
            config.get(text, "cloudKey", cloudKey).set(cloudKey);
            config.get(text, "cloudModel", cloudModel).set(cloudModel);
            config.get(text, "lmModel", lmModel).set(lmModel);
            config.get(text, "cppModel", cppModel).set(cppModel);
            config.get(text, "spinPreview", spinPreview).set(spinPreview);
            config.get(text, "chatWarnings", chatWarnings).set(chatWarnings);
            config.get(text, "customUrl", customUrl).set(customUrl);
            config.get(text, "customModel", customModel).set(customModel);
            config.get(text, "customKey", customKey).set(customKey);
            config.get(text, "provider", aiProvider.name()).set(aiProvider.name());
            config.get(text, "ollamaUrl", ollamaUrl).set(ollamaUrl);
            config.get(text, "ollamaModel", ollamaModel).set(ollamaModel);
            config.get(text, "geminiApiKey", "").set(fromEnv("ANS_GEMINI_API_KEY") ? "" : geminiApiKey);
            config.get(text, "geminiModel", geminiModel).set(geminiModel);
            config.get(text, "groqApiKey", "").set(fromEnv("ANS_GROQ_API_KEY") ? "" : groqApiKey);
            config.get(text, "groqModel", groqModel).set(groqModel);
            config.get(text, "openRouterApiKey", "").set(fromEnv("ANS_OPENROUTER_API_KEY") ? "" : openRouterApiKey);
            config.get(text, "openRouterModel", openRouterModel).set(openRouterModel);
            config.get(text, "freeRouterModel", freeRouterModel).set(freeRouterModel);
            config.get(text2, "showOnionSkin", showOnionSkin).set(showOnionSkin);
            config.get(text2, "showGrid", showGrid).set(showGrid);
            config.get(text2, "showWorldOverlay", showWorldOverlay).set(showWorldOverlay);
            config.get(text2, "autoPushToSchematica", autoPushToSchematica).set(autoPushToSchematica);
         } else {
            String string = config.getString(
               "provider", text, aiProvider.name(), "AI provider mode: HYBRID_AUTO, OLLAMA, GEMINI, GROQ, OPENROUTER, CUSTOM, OFFLINE_ONLY"
            );
            aiProvider = AiProvider.fromString(string);
            aiQuotaCache = config.getBoolean("aiQuotaCache", text, aiQuotaCache, "Exact session-only cache for successful text requests.");
            aiQuotaCooldown = config.getBoolean("aiQuotaCooldown", text, aiQuotaCooldown, "Wait for provider cooldown after temporary errors.");
            aiQuotaLocalEdits = config.getBoolean("aiQuotaLocalEdits", text, aiQuotaLocalEdits, "Hybrid mode: local commands with exact matches.");
            aiQuotaDailyRequests = config.getInt(
               "aiQuotaDailyRequests", text, aiQuotaDailyRequests, 0, 1000000, "UTC daily remote HTTP attempts including retries, 0 unlimited."
            );
            aiQuotaDailyInputUnits = config.getInt(
               "aiQuotaDailyInputUnits",
               text,
               aiQuotaDailyInputUnits,
               0,
               Integer.MAX_VALUE,
               "UTC daily conservative estimated input units (JSON bytes / 3, not billed tokens), 0 unlimited."
            );
            aiMemoryEnabled = config.getBoolean("aiMemoryEnabled", text, aiMemoryEnabled, "Explicitly include saved design preferences in AI requests.");
            aiMemoryText = config.getString("aiMemoryText", text, aiMemoryText, "User-editable client-side design preferences.");
            sambaKey = config.getString("sambaKey", text, sambaKey, "sambaKey");
            sambaModel = config.getString("sambaModel", text, sambaModel, "sambaModel");
            cerebrasKey = config.getString("cerebrasKey", text, cerebrasKey, "cerebrasKey");
            cerebrasModel = config.getString("cerebrasModel", text, cerebrasModel, "cerebrasModel");
            openAiKey = config.getString("openAiKey", text, openAiKey, "openAiKey");
            openAiModel = config.getString("openAiModel", text, openAiModel, "openAiModel");
            claudeKey = config.getString("claudeKey", text, claudeKey, "claudeKey");
            claudeModel = config.getString("claudeModel", text, claudeModel, "claudeModel");
            deepSeekKey = config.getString("deepSeekKey", text, deepSeekKey, "deepSeekKey");
            deepSeekModel = config.getString("deepSeekModel", text, deepSeekModel, "deepSeekModel");
            mistralKey = config.getString("mistralKey", text, mistralKey, "mistralKey");
            mistralModel = config.getString("mistralModel", text, mistralModel, "mistralModel");
            allowBillable = config.getBoolean("allowBillable", text, allowBillable, "Allow explicitly selected APIs which may charge money.");
            cloudAccount = config.getString("cloudAccount", text, cloudAccount, "cloudAccount");
            cloudKey = config.getString("cloudKey", text, cloudKey, "cloudKey");
            cloudModel = config.getString("cloudModel", text, cloudModel, "cloudModel");
            lmModel = config.getString("lmModel", text, lmModel, "lmModel");
            cppModel = config.getString("cppModel", text, cppModel, "cppModel");
            spinPreview = config.getBoolean("spinPreview", text, spinPreview, "spinPreview");
            chatWarnings = config.getBoolean("chatWarnings", text, chatWarnings, "chatWarnings");
            customUrl = config.getString("customUrl", text, customUrl, "OpenAI-compatible chat completions URL");
            customModel = config.getString("customModel", text, customModel, "Custom model ID");
            customKey = config.getString("customKey", text, customKey, "Optional Bearer token");
            ollamaUrl = config.getString("ollamaUrl", text, ollamaUrl, "Local Ollama server base URL (free, no key required).");
            ollamaModel = config.getString("ollamaModel", text, ollamaModel, "Ollama model name.");
            geminiApiKey = config.getString("geminiApiKey", text, geminiApiKey, "Optional free-tier Gemini API key. Safer: set the ANS_GEMINI_API_KEY environment variable. Safer: set the ANS_GEMINI_API_KEY environment variable. Safer: set the ANS_GEMINI_API_KEY environment variable.");
            geminiApiKey = envOr("ANS_GEMINI_API_KEY", geminiApiKey);
            geminiModel = config.getString("geminiModel", text, geminiModel, "Gemini model name.");
            groqApiKey = config.getString("groqApiKey", text, groqApiKey, "Optional free-tier Groq API key.");
            groqApiKey = envOr("ANS_GROQ_API_KEY", groqApiKey);
            groqModel = config.getString("groqModel", text, groqModel, "Groq model name.");
            openRouterApiKey = config.getString("openRouterApiKey", text, openRouterApiKey, "Optional OpenRouter API key for :free models.");
            openRouterApiKey = envOr("ANS_OPENROUTER_API_KEY", openRouterApiKey);
            openRouterModel = config.getString("openRouterModel", text, openRouterModel, "OpenRouter model name.");
            freeRouterModel = config.getString("freeRouterModel", text, freeRouterModel, "Only openrouter/free or model ID ending in :free");
            connectTimeoutMs = config.getInt("connectTimeoutMs", text, connectTimeoutMs, 500, 30000, "HTTP connect timeout in ms.");
            readTimeoutMs = config.getInt("readTimeoutMs", text, readTimeoutMs, 5000, 180000, "HTTP read timeout in ms.");
            defaultWidth = config.getInt("defaultWidth", text2, defaultWidth, 4, 128, "Default new schematic width (X).");
            defaultHeight = config.getInt("defaultHeight", text2, defaultHeight, 4, 128, "Default new schematic height (Y).");
            defaultLength = config.getInt("defaultLength", text2, defaultLength, 4, 128, "Default new schematic length (Z).");
            maxUndoHistory = config.getInt("maxUndoHistory", text2, maxUndoHistory, 10, 300, "Maximum Undo steps.");
            showOnionSkin = config.getBoolean("showOnionSkin", text2, showOnionSkin, "Show previous Y layer faintly in 2D editor.");
            showGrid = config.getBoolean("showGrid", text2, showGrid, "Show grid lines in 2D editor.");
            showWorldOverlay = config.getBoolean("showWorldOverlay", text2, showWorldOverlay, "Show selection box overlay in the game world.");
            autoPushToSchematica = config.getBoolean(
               "autoPushToSchematica", text2, autoPushToSchematica, "Push AI-generated schematics straight into Schematica."
            );
         }

         if (config.hasChanged()) {
            config.save();
         }
      }
   }

   // A key from the environment is never written to the config file.
   private static boolean fromEnv(String name) {
      String value = System.getenv(name);
      return value != null && !value.trim().isEmpty();
   }

   private static String envOr(String name, String fallback) {
      return fromEnv(name) ? System.getenv(name).trim() : fallback;
   }
}
