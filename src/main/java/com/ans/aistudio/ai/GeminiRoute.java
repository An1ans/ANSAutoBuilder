package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class GeminiRoute {
   static final String FIRST = "gemini-3.5-flash-lite";
   private static final String ROOT = "https://generativelanguage.googleapis.com/v1beta/models";
   private static final String[] FALLBACKS = new String[]{"gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-3.8-flash"};
   private static final long CACHE_MS = 1200000L;
   private static final int MAX_GENERATIONS = 3;
   private static final int MAX_PAGES = 2;
   private static final int RESPONSE_LIMIT = 1048576;
   private static final Map<String, GeminiRoute.Choice> CHOICES = new LinkedHashMap<>();

   private GeminiRoute() {
   }

   static Model configured() {
      String var0 = normalize(StudioConfig.geminiModel);
      if (var0.isEmpty()) {
         var0 = "gemini-3.5-flash-lite";
      }

      return new Model(
         AiProvider.GEMINI,
         "https://generativelanguage.googleapis.com/v1beta/models/" + var0 + ":generateContent",
         var0,
         StudioConfig.geminiApiKey == null ? "" : StudioConfig.geminiApiKey
      );
   }

   static String normalize(String var0) {
      if (var0 == null) {
         return "";
      } else {
         var0 = var0.trim();
         return var0.startsWith("models/") ? var0.substring("models/".length()) : var0;
      }
   }

   private static boolean idOK(String var0) {
      return var0 != null && var0.matches("gemini-[a-zA-Z0-9_.-]{1,80}");
   }

   private static synchronized String cached(String var0) {
      GeminiRoute.Choice var1 = CHOICES.get(var0);
      if (var1 != null && System.currentTimeMillis() < var1.until) {
         return var1.model;
      } else {
         CHOICES.remove(var0);
         return null;
      }
   }

   private static synchronized void remember(String var0, String var1) {
      if (CHOICES.size() >= 12 && !CHOICES.containsKey(var0)) {
         CHOICES.remove(CHOICES.keySet().iterator().next());
      }

      CHOICES.put(var0, new GeminiRoute.Choice(var1, System.currentTimeMillis()));
   }

   static GeminiRoute.Reply call(String var0, String var1, JsonObject var2, int var3, int var4, int var5, int var6) throws IOException {
      if (!idOK(var0)) {
         throw new Model.Failure("некоректний ID моделі Gemini");
      } else if (var1 != null && !var1.isEmpty()) {
         if (var1.length() <= 1024 && var1.matches("[!-~]+")) {
            String var7 = AiQuota.hash("gemini-route", var1, var0);
            String var8 = cached(var7);
            if (var8 == null) {
               var8 = var0;
            }

            JsonObject var9 = obj(var2, "generationConfig");
            if (var9 == null) {
               var9 = new JsonObject();
               var2.add("generationConfig", var9);
            }

            var9.addProperty("responseMimeType", "application/json");
            byte[] var10 = var2.toString().getBytes(StandardCharsets.UTF_8);
            LinkedHashSet var11 = new LinkedHashSet();
            var11.add(var8);

            try {
               return new GeminiRoute.Reply(send(var8, var1, var10, var3, var4, var5, var6), var8);
            } catch (Model.Failure var21) {
               if (var21.status != 404) {
                  throw var21;
               } else {
                  Set<String> var12;
                  try {
                     var12 = discover(var1, var3, var4);
                  } catch (Model.Failure var19) {
                     if (var19.status == 400 || var19.status == 401 || var19.status == 403 || var19.status == 402 || var19.status == 429) {
                        throw var19;
                     }

                     var12 = new LinkedHashSet();
                  } catch (IOException var20) {
                     var12 = new LinkedHashSet();
                  }

                  LinkedHashSet<String> var13 = new LinkedHashSet();

                  for (String var17 : FALLBACKS) {
                     if (var12.contains(var17)) {
                        var13.add(var17);
                     }
                  }

                  for (String var28 : FALLBACKS) {
                     var13.add(var28);
                  }

                  for (String var25 : var13) {
                     if (var11.size() < 3) {
                        if (!var11.add(var25)) {
                           continue;
                        }

                        try {
                           GeminiRoute.Reply var27 = new GeminiRoute.Reply(send(var25, var1, var10, var3, var4, var5, var6), var25);
                           remember(var7, var25);
                           return var27;
                        } catch (Model.Failure var18) {
                           if (var18.status == 404) {
                              continue;
                           }

                           throw var18;
                        }
                     }
                     break;
                  }

                  throw new Model.Failure("HTTP 404 · моделі Gemini недоступні для цього проєкту. Спробуй іншу модель у «AI-провайдери».", 404, -1);
               }
            }
         } else {
            throw new Model.Failure("некоректний формат ключа Gemini");
         }
      } else {
         throw new Model.Failure("потрібен API-ключ Gemini");
      }
   }

   private static int stricter(int var0, int var1) {
      return var0 <= 0 ? Math.max(0, var1) : (var1 <= 0 ? var0 : Math.min(var0, var1));
   }

   private static JsonObject send(String var0, String var1, byte[] var2, int var3, int var4, int var5, int var6) throws IOException {
      AiQuota.reserve(stricter(var5, StudioConfig.aiQuotaDailyRequests), stricter(var6, StudioConfig.aiQuotaDailyInputUnits), (var2.length + 2L) / 3L);
      return request("https://generativelanguage.googleapis.com/v1beta/models/" + var0 + ":generateContent", var1, var2, var3, var4);
   }

   private static Set<String> discover(String var0, int var1, int var2) throws IOException {
      LinkedHashSet var3 = new LinkedHashSet();
      String var4 = "";

      for (int var5 = 0; var5 < 2; var5++) {
         JsonObject var6 = request(
            "https://generativelanguage.googleapis.com/v1beta/models?pageSize=100" + (var4.isEmpty() ? "" : "&pageToken=" + URLEncoder.encode(var4, "UTF-8")),
            var0,
            null,
            Math.min(var1, 5000),
            Math.min(var2, 6500)
         );

         for (JsonElement var8 : arr(var6, "models")) {
            if (var8.isJsonObject()) {
               JsonObject var9 = var8.getAsJsonObject();
               String var10 = normalize(text(var9, "name"));
               if (idOK(var10)) {
                  for (JsonElement var12 : arr(var9, "supportedGenerationMethods")) {
                     if (var12.isJsonPrimitive() && "generateContent".equals(var12.getAsString())) {
                        var3.add(var10);
                        break;
                     }
                  }
               }
            }
         }

         var4 = text(var6, "nextPageToken");
         if (var4.isEmpty() || var4.length() > 512) {
            break;
         }
      }

      return var3;
   }

   private static JsonObject request(String var0, String var1, byte[] var2, int var3, int var4) throws IOException {
      HttpURLConnection var5 = (HttpURLConnection)new URL(var0).openConnection();

      JsonObject var32;
      try {
         var5.setInstanceFollowRedirects(false);
         var5.setConnectTimeout(var3);
         var5.setReadTimeout(var4);
         var5.setRequestProperty("x-goog-api-key", var1);
         var5.setRequestProperty("Accept", "application/json");
         if (var2 != null) {
            var5.setRequestMethod("POST");
            var5.setDoOutput(true);
            var5.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            var5.setFixedLengthStreamingMode(var2.length);

            try (OutputStream var6 = var5.getOutputStream()) {
               var6.write(var2);
            }
         } else {
            var5.setRequestMethod("GET");
         }

         int var31 = var5.getResponseCode();
         if (var31 < 200 || var31 >= 300) {
            boolean var33 = false;
            if (var31 == 400) {
               try {
                  JsonObject var8 = obj(read(var5.getErrorStream(), 8192), "error");
                  String var9 = text(var8, "message").toLowerCase(Locale.ROOT);
                  var33 = var9.contains("api key not valid") || var9.contains("api key expired");

                  for (JsonElement var11 : arr(var8, "details")) {
                     if (var11.isJsonObject()) {
                        String var12 = text(var11.getAsJsonObject(), "reason");
                        if ("API_KEY_INVALID".equals(var12) || "API_KEY_EXPIRED".equals(var12)) {
                           var33 = true;
                        }
                     }
                  }
               } catch (RuntimeException | IOException var29) {
               }
            }

            int var34 = Model.retryAfter(var5.getHeaderField("Retry-After"));
            String var35;
            if (var33 || var31 == 401) {
               var35 = "ключ Gemini недійсний або прострочений";
            } else if (var31 == 403) {
               var35 = "немає доступу до Gemini API: перевір права ключа й проєкту";
            } else if (var31 == 402) {
               var35 = "проєкт Gemini потребує перевірки оплати";
            } else if (var31 == 429) {
               var35 = "вичерпано квоту Gemini" + (var34 >= 0 ? "; повтор через " + var34 + " с" : "; спробуй пізніше");
            } else if (var31 == 404) {
               var35 = "обрана модель Gemini недоступна";
            } else if (var31 == 400) {
               var35 = "Gemini відхилив формат або налаштування запиту";
            } else if (var31 == 503) {
               var35 = "Gemini тимчасово недоступний";
            } else if (var31 >= 300 && var31 < 400) {
               var35 = "неочікуване переспрямування Gemini заблоковано";
            } else {
               var35 = "Gemini відхилив запит";
            }

            throw new Model.Failure("HTTP " + var31 + " · " + var35, var31, var34);
         }

         var32 = read(var5.getInputStream(), 1048576);
      } finally {
         var5.disconnect();
      }

      return var32;
   }

   private static JsonObject read(InputStream var0, int var1) throws IOException {
      if (var0 == null) {
         throw new Model.Failure("порожня відповідь Gemini");
      } else {
         StringBuilder var2 = new StringBuilder();

         try (InputStreamReader var3 = new InputStreamReader(var0, StandardCharsets.UTF_8)) {
            char[] var5 = new char[4096];

            int var6;
            while ((var6 = var3.read(var5)) != -1) {
               if (var2.length() + var6 > var1) {
                  throw new Model.Failure("завелика відповідь Gemini");
               }

               var2.append(var5, 0, var6);
            }
         }

         try {
            return new JsonParser().parse(var2.toString()).getAsJsonObject();
         } catch (RuntimeException var15) {
            throw new Model.Failure("Gemini повернув некоректну JSON-відповідь");
         }
      }
   }

   static String extract(JsonObject var0) throws Model.Failure {
      String var1 = text(obj(var0, "promptFeedback"), "blockReason");
      if (!var1.isEmpty() && !"BLOCK_REASON_UNSPECIFIED".equals(var1)) {
         throw new Model.Failure("Gemini заблокував цей запит.");
      } else {
         boolean var2 = false;
         boolean var3 = false;

         for (JsonElement var5 : arr(var0, "candidates")) {
            if (var5.isJsonObject()) {
               JsonObject var6 = var5.getAsJsonObject();
               String var7 = text(var6, "finishReason");
               if ("MAX_TOKENS".equals(var7)) {
                  var2 = true;
               } else if (!var7.isEmpty() && !"STOP".equals(var7) && !"FINISH_REASON_UNSPECIFIED".equals(var7)) {
                  var3 = true;
               } else {
                  StringBuilder var8 = new StringBuilder();

                  for (JsonElement var10 : arr(obj(var6, "content"), "parts")) {
                     if (var10.isJsonObject()) {
                        JsonObject var11 = var10.getAsJsonObject();
                        if (!"true".equalsIgnoreCase(text(var11, "thought"))) {
                           var8.append(text(var11, "text"));
                        }
                     }
                  }

                  if (!var8.toString().trim().isEmpty()) {
                     return var8.toString();
                  }
               }
            }
         }

         throw new Model.Failure(
            var2
               ? "Gemini обірвав відповідь: скороти або поділи запит."
               : (var3 ? "Gemini не завершив відповідь на цей запит." : "Gemini не повернув текст зі схемою.")
         );
      }
   }

   private static JsonObject obj(JsonObject var0, String var1) {
      JsonElement var2 = var0 == null ? null : var0.get(var1);
      return var2 != null && var2.isJsonObject() ? var2.getAsJsonObject() : null;
   }

   private static JsonArray arr(JsonObject var0, String var1) {
      JsonElement var2 = var0 == null ? null : var0.get(var1);
      return var2 != null && var2.isJsonArray() ? var2.getAsJsonArray() : new JsonArray();
   }

   private static String text(JsonObject var0, String var1) {
      JsonElement var2 = var0 == null ? null : var0.get(var1);
      return var2 != null && var2.isJsonPrimitive() ? var2.getAsString() : "";
   }

   private static final class Choice {
      final String model;
      final long until;

      Choice(String var1, long var2) {
         this.model = var1;
         this.until = var2 + 1200000L;
      }
   }

   static final class Reply {
      final JsonObject json;
      final String model;

      Reply(JsonObject var1, String var2) {
         this.json = var1;
         this.model = var2;
      }
   }
}


