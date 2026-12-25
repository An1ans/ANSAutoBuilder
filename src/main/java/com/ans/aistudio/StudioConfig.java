package com.ans.aistudio;

import com.ans.aistudio.ai.AiProvider;
import com.ans.aistudio.ai.AiQuota;
import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class StudioConfig {
   private static Configuration config;
   public static AiProvider aiProvider = AiProvider.HYBRID_AUTO;
   public static boolean spinPreview = true;
   public static boolean chatWarnings = true;
   public static boolean aiIntroShown = false;
   public static boolean aiMemoryEnabled = false;
   public static String aiMemoryText = "";
   /** Lets the hybrid spend money through the paid services the player entered a key for. */
   public static volatile boolean hybridPaid = false;
   public static volatile int aiDailyRequests = 0;
   public static volatile int aiDailyTokens = 0;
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

   private static final String MODELS = "ai_models";

   private static String urlName(AiProvider item) {
      return item == AiProvider.CLOUDFLARE ? "cloudAccount" : item == AiProvider.OLLAMA ? "ollamaUrl" : "customUrl";
   }

   /** A model the player typed in before 1.6. The old defaults mean "never chosen". */
   private static String oldModel(AiProvider item) {
      String name = item == AiProvider.CLOUDFLARE ? "cloudModel" : item == AiProvider.OPENAI ? "openAiModel" : item == AiProvider.OPENROUTER ? "openRouterModel"
         : item == AiProvider.DEEPSEEK ? "deepSeekModel" : item.name().toLowerCase(java.util.Locale.ROOT) + "Model";
      if (!config.hasKey("ai", name)) return "";
      String value = config.get("ai", name, "").getString();
      return value.matches("@cf/meta/llama-3\\.1-8b-instruct|local-model|qwen2\\.5-coder:7b|gemini-3\\..*|llama-3\\.3-70b-versatile|openrouter/free|gpt-5\\.4-mini|claude-haiku-5-5|deepseek-flash|mistral-small-latest|gpt-oss-120b") ? "" : value;
   }

   public static void sync(boolean flag) {
      if (config != null) {
         String text = "ai";
         String text2 = "editor";
         if (flag) {
            config.get(text, "aiQuotaDailyRequests", aiDailyRequests).set(aiDailyRequests);
            config.get(text, "aiQuotaDailyInputUnits", aiDailyTokens).set(aiDailyTokens);
            config.get(text, "hybridPaid", hybridPaid).set(hybridPaid);
            for (AiProvider item : AiProvider.values()) {
               if (!item.keyName.isEmpty()) config.get(text, item.keyName, "").set(item.key);
               if (item.remote()) config.get(MODELS, item.name(), "").set(item.model);
               if (item.hasUrl()) config.get(text, urlName(item), "").set(item.url);
            }
            config.get(text, "aiIntroShown", aiIntroShown).set(aiIntroShown);
            config.get(text, "aiMemoryEnabled", aiMemoryEnabled).set(aiMemoryEnabled);
            config.get(text, "aiMemoryText", aiMemoryText).set(aiMemoryText);
            config.get(text, "spinPreview", spinPreview).set(spinPreview);
            config.get(text, "chatWarnings", chatWarnings).set(chatWarnings);
            config.get(text, "provider", aiProvider.name()).set(aiProvider.name());
            config.get(text2, "showOnionSkin", showOnionSkin).set(showOnionSkin);
            config.get(text2, "showGrid", showGrid).set(showGrid);
            config.get(text2, "showWorldOverlay", showWorldOverlay).set(showWorldOverlay);
            config.get(text2, "autoPushToSchematica", autoPushToSchematica).set(autoPushToSchematica);
         } else {
            aiProvider = AiProvider.fromString(config.getString("provider", text, aiProvider.name(), "AI provider, HYBRID_AUTO picks one that works."));
            aiDailyRequests = config.getInt("aiQuotaDailyRequests", text, aiDailyRequests, 0, 1000000, "Daily cap of requests made with your own keys, 0 = unlimited.");
            aiDailyTokens = config.getInt("aiQuotaDailyInputUnits", text, aiDailyTokens, 0, Integer.MAX_VALUE, "Daily cap of tokens spent with your own keys, 0 = unlimited.");
            hybridPaid = config.getBoolean("hybridPaid", text, hybridPaid, "Hybrid may use paid services you entered a key for.");
            for (AiProvider item : AiProvider.values()) {
               if (!item.keyName.isEmpty()) item.key = config.getString(item.keyName, text, "", "API key, stays on this computer.").trim();
               if (item.remote()) item.model = config.getString(item.name(), MODELS, oldModel(item), "Model ID, empty = automatic.").trim();
               if (item.hasUrl()) item.url = config.getString(urlName(item), text, item.url, "Address or account of this service.").trim();
            }
            aiIntroShown = config.getBoolean("aiIntroShown", text, aiIntroShown, "The short explanation in the AI chat was shown.");
            aiMemoryEnabled = config.getBoolean("aiMemoryEnabled", text, aiMemoryEnabled, "Explicitly include saved design preferences in AI requests.");
            aiMemoryText = config.getString("aiMemoryText", text, aiMemoryText, "User-editable client-side design preferences.");
            spinPreview = config.getBoolean("spinPreview", text, spinPreview, "spinPreview");
            chatWarnings = config.getBoolean("chatWarnings", text, chatWarnings, "chatWarnings");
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
}
