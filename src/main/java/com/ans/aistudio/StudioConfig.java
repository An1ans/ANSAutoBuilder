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

   public static void load(File var0) {
      AiQuota.configure(var0);
      config = new Configuration(var0);
      config.load();
      sync(false);
   }

   public static void sync(boolean var0) {
      if (config != null) {
         String var1 = "ai";
         String var2 = "editor";
         if (var0) {
            config.get(var1, "aiQuotaCache", aiQuotaCache).set(aiQuotaCache);
            config.get(var1, "aiQuotaCooldown", aiQuotaCooldown).set(aiQuotaCooldown);
            config.get(var1, "aiQuotaLocalEdits", aiQuotaLocalEdits).set(aiQuotaLocalEdits);
            config.get(var1, "aiQuotaDailyRequests", aiQuotaDailyRequests).set(aiQuotaDailyRequests);
            config.get(var1, "aiQuotaDailyInputUnits", aiQuotaDailyInputUnits).set(aiQuotaDailyInputUnits);
            config.get(var1, "aiMemoryEnabled", aiMemoryEnabled).set(aiMemoryEnabled);
            config.get(var1, "aiMemoryText", aiMemoryText).set(aiMemoryText);
            config.get(var1, "sambaKey", sambaKey).set(sambaKey);
            config.get(var1, "sambaModel", sambaModel).set(sambaModel);
            config.get(var1, "cerebrasKey", cerebrasKey).set(cerebrasKey);
            config.get(var1, "cerebrasModel", cerebrasModel).set(cerebrasModel);
            config.get(var1, "openAiKey", openAiKey).set(openAiKey);
            config.get(var1, "openAiModel", openAiModel).set(openAiModel);
            config.get(var1, "claudeKey", claudeKey).set(claudeKey);
            config.get(var1, "claudeModel", claudeModel).set(claudeModel);
            config.get(var1, "deepSeekKey", deepSeekKey).set(deepSeekKey);
            config.get(var1, "deepSeekModel", deepSeekModel).set(deepSeekModel);
            config.get(var1, "mistralKey", mistralKey).set(mistralKey);
            config.get(var1, "mistralModel", mistralModel).set(mistralModel);
            config.get(var1, "allowBillable", allowBillable).set(allowBillable);
            config.get(var1, "cloudAccount", cloudAccount).set(cloudAccount);
            config.get(var1, "cloudKey", cloudKey).set(cloudKey);
            config.get(var1, "cloudModel", cloudModel).set(cloudModel);
            config.get(var1, "lmModel", lmModel).set(lmModel);
            config.get(var1, "cppModel", cppModel).set(cppModel);
            config.get(var1, "spinPreview", spinPreview).set(spinPreview);
            config.get(var1, "chatWarnings", chatWarnings).set(chatWarnings);
            config.get(var1, "customUrl", customUrl).set(customUrl);
            config.get(var1, "customModel", customModel).set(customModel);
            config.get(var1, "customKey", customKey).set(customKey);
            config.get(var1, "provider", aiProvider.name()).set(aiProvider.name());
            config.get(var1, "ollamaUrl", ollamaUrl).set(ollamaUrl);
            config.get(var1, "ollamaModel", ollamaModel).set(ollamaModel);
            config.get(var1, "geminiApiKey", geminiApiKey).set(geminiApiKey);
            config.get(var1, "geminiModel", geminiModel).set(geminiModel);
            config.get(var1, "groqApiKey", groqApiKey).set(groqApiKey);
            config.get(var1, "groqModel", groqModel).set(groqModel);
            config.get(var1, "openRouterApiKey", openRouterApiKey).set(openRouterApiKey);
            config.get(var1, "openRouterModel", openRouterModel).set(openRouterModel);
            config.get(var1, "freeRouterModel", freeRouterModel).set(freeRouterModel);
            config.get(var2, "showOnionSkin", showOnionSkin).set(showOnionSkin);
            config.get(var2, "showGrid", showGrid).set(showGrid);
            config.get(var2, "showWorldOverlay", showWorldOverlay).set(showWorldOverlay);
            config.get(var2, "autoPushToSchematica", autoPushToSchematica).set(autoPushToSchematica);
         } else {
            String var3 = config.getString(
               "provider", var1, aiProvider.name(), "AI provider mode: HYBRID_AUTO, OLLAMA, GEMINI, GROQ, OPENROUTER, CUSTOM, OFFLINE_ONLY"
            );
            aiProvider = AiProvider.fromString(var3);
            aiQuotaCache = config.getBoolean("aiQuotaCache", var1, aiQuotaCache, "Exact session-only cache for successful text requests.");
            aiQuotaCooldown = config.getBoolean("aiQuotaCooldown", var1, aiQuotaCooldown, "Wait for provider cooldown after temporary errors.");
            aiQuotaLocalEdits = config.getBoolean("aiQuotaLocalEdits", var1, aiQuotaLocalEdits, "Hybrid mode: local commands with exact matches.");
            aiQuotaDailyRequests = config.getInt(
               "aiQuotaDailyRequests", var1, aiQuotaDailyRequests, 0, 1000000, "UTC daily remote HTTP attempts including retries, 0 unlimited."
            );
            aiQuotaDailyInputUnits = config.getInt(
               "aiQuotaDailyInputUnits",
               var1,
               aiQuotaDailyInputUnits,
               0,
               Integer.MAX_VALUE,
               "UTC daily conservative estimated input units (JSON bytes / 3, not billed tokens), 0 unlimited."
            );
            aiMemoryEnabled = config.getBoolean("aiMemoryEnabled", var1, aiMemoryEnabled, "Explicitly include saved design preferences in AI requests.");
            aiMemoryText = config.getString("aiMemoryText", var1, aiMemoryText, "User-editable client-side design preferences.");
            sambaKey = config.getString("sambaKey", var1, sambaKey, "sambaKey");
            sambaModel = config.getString("sambaModel", var1, sambaModel, "sambaModel");
            cerebrasKey = config.getString("cerebrasKey", var1, cerebrasKey, "cerebrasKey");
            cerebrasModel = config.getString("cerebrasModel", var1, cerebrasModel, "cerebrasModel");
            openAiKey = config.getString("openAiKey", var1, openAiKey, "openAiKey");
            openAiModel = config.getString("openAiModel", var1, openAiModel, "openAiModel");
            claudeKey = config.getString("claudeKey", var1, claudeKey, "claudeKey");
            claudeModel = config.getString("claudeModel", var1, claudeModel, "claudeModel");
            deepSeekKey = config.getString("deepSeekKey", var1, deepSeekKey, "deepSeekKey");
            deepSeekModel = config.getString("deepSeekModel", var1, deepSeekModel, "deepSeekModel");
            mistralKey = config.getString("mistralKey", var1, mistralKey, "mistralKey");
            mistralModel = config.getString("mistralModel", var1, mistralModel, "mistralModel");
            allowBillable = config.getBoolean("allowBillable", var1, allowBillable, "Allow explicitly selected APIs which may charge money.");
            cloudAccount = config.getString("cloudAccount", var1, cloudAccount, "cloudAccount");
            cloudKey = config.getString("cloudKey", var1, cloudKey, "cloudKey");
            cloudModel = config.getString("cloudModel", var1, cloudModel, "cloudModel");
            lmModel = config.getString("lmModel", var1, lmModel, "lmModel");
            cppModel = config.getString("cppModel", var1, cppModel, "cppModel");
            spinPreview = config.getBoolean("spinPreview", var1, spinPreview, "spinPreview");
            chatWarnings = config.getBoolean("chatWarnings", var1, chatWarnings, "chatWarnings");
            customUrl = config.getString("customUrl", var1, customUrl, "OpenAI-compatible chat completions URL");
            customModel = config.getString("customModel", var1, customModel, "Custom model ID");
            customKey = config.getString("customKey", var1, customKey, "Optional Bearer token");
            ollamaUrl = config.getString("ollamaUrl", var1, ollamaUrl, "Local Ollama server base URL (free, no key required).");
            ollamaModel = config.getString("ollamaModel", var1, ollamaModel, "Ollama model name.");
            geminiApiKey = config.getString("geminiApiKey", var1, geminiApiKey, "Optional free-tier Gemini API key.");
            geminiModel = config.getString("geminiModel", var1, geminiModel, "Gemini model name.");
            groqApiKey = config.getString("groqApiKey", var1, groqApiKey, "Optional free-tier Groq API key.");
            groqModel = config.getString("groqModel", var1, groqModel, "Groq model name.");
            openRouterApiKey = config.getString("openRouterApiKey", var1, openRouterApiKey, "Optional OpenRouter API key for :free models.");
            openRouterModel = config.getString("openRouterModel", var1, openRouterModel, "OpenRouter model name.");
            freeRouterModel = config.getString("freeRouterModel", var1, freeRouterModel, "Only openrouter/free or model ID ending in :free");
            connectTimeoutMs = config.getInt("connectTimeoutMs", var1, connectTimeoutMs, 500, 30000, "HTTP connect timeout in ms.");
            readTimeoutMs = config.getInt("readTimeoutMs", var1, readTimeoutMs, 5000, 180000, "HTTP read timeout in ms.");
            defaultWidth = config.getInt("defaultWidth", var2, defaultWidth, 4, 128, "Default new schematic width (X).");
            defaultHeight = config.getInt("defaultHeight", var2, defaultHeight, 4, 128, "Default new schematic height (Y).");
            defaultLength = config.getInt("defaultLength", var2, defaultLength, 4, 128, "Default new schematic length (Z).");
            maxUndoHistory = config.getInt("maxUndoHistory", var2, maxUndoHistory, 10, 300, "Maximum Undo steps.");
            showOnionSkin = config.getBoolean("showOnionSkin", var2, showOnionSkin, "Show previous Y layer faintly in 2D editor.");
            showGrid = config.getBoolean("showGrid", var2, showGrid, "Show grid lines in 2D editor.");
            showWorldOverlay = config.getBoolean("showWorldOverlay", var2, showWorldOverlay, "Show selection box overlay in the game world.");
            autoPushToSchematica = config.getBoolean(
               "autoPushToSchematica", var2, autoPushToSchematica, "Push AI-generated schematics straight into Schematica."
            );
         }

         if (config.hasChanged()) {
            config.save();
         }
      }
   }
}
