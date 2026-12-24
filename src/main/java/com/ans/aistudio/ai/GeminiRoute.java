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
      String string22 = normalize(StudioConfig.geminiModel);
      if (string22.isEmpty()) {
         string22 = "gemini-3.5-flash-lite";
      }

      return new Model(
         AiProvider.GEMINI,
         "https://generativelanguage.googleapis.com/v1beta/models/" + string22 + ":generateContent",
         string22,
         StudioConfig.geminiApiKey == null ? "" : StudioConfig.geminiApiKey
      );
   }

   static String normalize(String string22) {
      if (string22 == null) {
         return "";
      } else {
         string22 = string22.trim();
         return string22.startsWith("models/") ? string22.substring("models/".length()) : string22;
      }
   }

   private static boolean idOK(String string22) {
      return string22 != null && string22.matches("gemini-[a-zA-Z0-9_.-]{1,80}");
   }

   private static synchronized String cached(String string22) {
      GeminiRoute.Choice choice2 = CHOICES.get(string22);
      if (choice2 != null && System.currentTimeMillis() < choice2.until) {
         return choice2.model;
      } else {
         CHOICES.remove(string22);
         return null;
      }
   }

   private static synchronized void remember(String string22, String string23) {
      if (CHOICES.size() >= 12 && !CHOICES.containsKey(string22)) {
         CHOICES.remove(CHOICES.keySet().iterator().next());
      }

      CHOICES.put(string22, new GeminiRoute.Choice(string23, System.currentTimeMillis()));
   }

   static GeminiRoute.Reply call(String string22, String string23, JsonObject jsonObject2, int value56, int value57, int value58, int value59) throws IOException {
      if (!idOK(string22)) {
         throw new Model.Failure("некоректний ID моделі Gemini");
      } else if (string23 != null && !string23.isEmpty()) {
         if (string23.length() <= 1024 && string23.matches("[!-~]+")) {
            String string24 = AiQuota.hash("gemini-route", string23, string22);
            String string25 = cached(string24);
            if (string25 == null) {
               string25 = string22;
            }

            JsonObject jsonObject3 = obj(jsonObject2, "generationConfig");
            if (jsonObject3 == null) {
               jsonObject3 = new JsonObject();
               jsonObject2.add("generationConfig", jsonObject3);
            }

            jsonObject3.addProperty("responseMimeType", "application/json");
            byte[] bytes3 = jsonObject2.toString().getBytes(StandardCharsets.UTF_8);
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            linkedHashSet.add(string25);

            try {
               return new GeminiRoute.Reply(send(string25, string23, bytes3, value56, value57, value58, value59), string25);
            } catch (Model.Failure failure2) {
               if (failure2.status != 404) {
                  throw failure2;
               } else {
                  Set<String> set2;
                  try {
                     set2 = discover(string23, value56, value57);
                  } catch (Model.Failure failure3) {
                     if (failure3.status == 400 || failure3.status == 401 || failure3.status == 403 || failure3.status == 402 || failure3.status == 429) {
                        throw failure3;
                     }

                     set2 = new LinkedHashSet();
                  } catch (IOException iOException2) {
                     set2 = new LinkedHashSet();
                  }

                  LinkedHashSet<String> linkedHashSet2 = new LinkedHashSet();

                  for (String string26 : FALLBACKS) {
                     if (set2.contains(string26)) {
                        linkedHashSet2.add(string26);
                     }
                  }

                  for (String string27 : FALLBACKS) {
                     linkedHashSet2.add(string27);
                  }

                  for (String string28 : linkedHashSet2) {
                     if (linkedHashSet.size() < 3) {
                        if (!linkedHashSet.add(string28)) {
                           continue;
                        }

                        try {
                           GeminiRoute.Reply reply = new GeminiRoute.Reply(send(string28, string23, bytes3, value56, value57, value58, value59), string28);
                           remember(string24, string28);
                           return reply;
                        } catch (Model.Failure failure4) {
                           if (failure4.status == 404) {
                              continue;
                           }

                           throw failure4;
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

   private static int stricter(int value56, int value57) {
      return value56 <= 0 ? Math.max(0, value57) : (value57 <= 0 ? value56 : Math.min(value56, value57));
   }

   private static JsonObject send(String string22, String string23, byte[] byteArray2, int value56, int value57, int value58, int value59) throws IOException {
      AiQuota.reserve(stricter(value58, StudioConfig.aiQuotaDailyRequests), stricter(value59, StudioConfig.aiQuotaDailyInputUnits), (byteArray2.length + 2L) / 3L);
      return request("https://generativelanguage.googleapis.com/v1beta/models/" + string22 + ":generateContent", string23, byteArray2, value56, value57);
   }

   private static Set<String> discover(String string22, int value56, int value57) throws IOException {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      String string23 = "";

      for (int index180 = 0; index180 < 2; index180++) {
         JsonObject jsonObject2 = request(
            "https://generativelanguage.googleapis.com/v1beta/models?pageSize=100" + (string23.isEmpty() ? "" : "&pageToken=" + URLEncoder.encode(string23, "UTF-8")),
            string22,
            null,
            Math.min(value56, 5000),
            Math.min(value57, 6500)
         );

         for (JsonElement jsonElement2 : arr(jsonObject2, "models")) {
            if (jsonElement2.isJsonObject()) {
               JsonObject asJsonObject4 = jsonElement2.getAsJsonObject();
               String string24 = normalize(text(asJsonObject4, "name"));
               if (idOK(string24)) {
                  for (JsonElement jsonElement3 : arr(asJsonObject4, "supportedGenerationMethods")) {
                     if (jsonElement3.isJsonPrimitive() && "generateContent".equals(jsonElement3.getAsString())) {
                        linkedHashSet.add(string24);
                        break;
                     }
                  }
               }
            }
         }

         string23 = text(jsonObject2, "nextPageToken");
         if (string23.isEmpty() || string23.length() > 512) {
            break;
         }
      }

      return linkedHashSet;
   }

   private static JsonObject request(String string22, String string23, byte[] byteArray2, int value56, int value57) throws IOException {
      HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(string22).openConnection();

      JsonObject jsonObject2;
      try {
         httpURLConnection.setInstanceFollowRedirects(false);
         httpURLConnection.setConnectTimeout(value56);
         httpURLConnection.setReadTimeout(value57);
         httpURLConnection.setRequestProperty("x-goog-api-key", string23);
         httpURLConnection.setRequestProperty("Accept", "application/json");
         if (byteArray2 != null) {
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setFixedLengthStreamingMode(byteArray2.length);

            try (OutputStream outputStream = httpURLConnection.getOutputStream()) {
               outputStream.write(byteArray2);
            }
         } else {
            httpURLConnection.setRequestMethod("GET");
         }

         int responseCode = httpURLConnection.getResponseCode();
         if (responseCode < 200 || responseCode >= 300) {
            boolean flag14 = false;
            if (responseCode == 400) {
               try {
                  JsonObject errorStream = obj(read(httpURLConnection.getErrorStream(), 8192), "error");
                  String string24 = text(errorStream, "message").toLowerCase(Locale.ROOT);
                  flag14 = string24.contains("api key not valid") || string24.contains("api key expired");

                  for (JsonElement jsonElement2 : arr(errorStream, "details")) {
                     if (jsonElement2.isJsonObject()) {
                        String asJsonObject4 = text(jsonElement2.getAsJsonObject(), "reason");
                        if ("API_KEY_INVALID".equals(asJsonObject4) || "API_KEY_EXPIRED".equals(asJsonObject4)) {
                           flag14 = true;
                        }
                     }
                  }
               } catch (RuntimeException | IOException iOException2) {
               }
            }

            int headerField = Model.retryAfter(httpURLConnection.getHeaderField("Retry-After"));
            String string25;
            if (flag14 || responseCode == 401) {
               string25 = "ключ Gemini недійсний або прострочений";
            } else if (responseCode == 403) {
               string25 = "немає доступу до Gemini API: перевір права ключа й проєкту";
            } else if (responseCode == 402) {
               string25 = "проєкт Gemini потребує перевірки оплати";
            } else if (responseCode == 429) {
               string25 = "вичерпано квоту Gemini" + (headerField >= 0 ? "; повтор через " + headerField + " с" : "; спробуй пізніше");
            } else if (responseCode == 404) {
               string25 = "обрана модель Gemini недоступна";
            } else if (responseCode == 400) {
               string25 = "Gemini відхилив формат або налаштування запиту";
            } else if (responseCode == 503) {
               string25 = "Gemini тимчасово недоступний";
            } else if (responseCode >= 300 && responseCode < 400) {
               string25 = "неочікуване переспрямування Gemini заблоковано";
            } else {
               string25 = "Gemini відхилив запит";
            }

            throw new Model.Failure("HTTP " + responseCode + " · " + string25, responseCode, headerField);
         }

         jsonObject2 = read(httpURLConnection.getInputStream(), 1048576);
      } finally {
         httpURLConnection.disconnect();
      }

      return jsonObject2;
   }

   private static JsonObject read(InputStream inputStream, int value56) throws IOException {
      if (inputStream == null) {
         throw new Model.Failure("порожня відповідь Gemini");
      } else {
         StringBuilder stringBuilder3 = new StringBuilder();

         try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            char[] charArray = new char[4096];

            int value57;
            while ((value57 = inputStreamReader.read(charArray)) != -1) {
               if (stringBuilder3.length() + value57 > value56) {
                  throw new Model.Failure("завелика відповідь Gemini");
               }

               stringBuilder3.append(charArray, 0, value57);
            }
         }

         try {
            return new JsonParser().parse(stringBuilder3.toString()).getAsJsonObject();
         } catch (RuntimeException runtimeException2) {
            throw new Model.Failure("Gemini повернув некоректну JSON-відповідь");
         }
      }
   }

   static String extract(JsonObject jsonObject2) throws Model.Failure {
      String string22 = text(obj(jsonObject2, "promptFeedback"), "blockReason");
      if (!string22.isEmpty() && !"BLOCK_REASON_UNSPECIFIED".equals(string22)) {
         throw new Model.Failure("Gemini заблокував цей запит.");
      } else {
         boolean flag14 = false;
         boolean flag15 = false;

         for (JsonElement jsonElement2 : arr(jsonObject2, "candidates")) {
            if (jsonElement2.isJsonObject()) {
               JsonObject asJsonObject4 = jsonElement2.getAsJsonObject();
               String string23 = text(asJsonObject4, "finishReason");
               if ("MAX_TOKENS".equals(string23)) {
                  flag14 = true;
               } else if (!string23.isEmpty() && !"STOP".equals(string23) && !"FINISH_REASON_UNSPECIFIED".equals(string23)) {
                  flag15 = true;
               } else {
                  StringBuilder stringBuilder3 = new StringBuilder();

                  for (JsonElement jsonElement3 : arr(obj(asJsonObject4, "content"), "parts")) {
                     if (jsonElement3.isJsonObject()) {
                        JsonObject asJsonObject5 = jsonElement3.getAsJsonObject();
                        if (!"true".equalsIgnoreCase(text(asJsonObject5, "thought"))) {
                           stringBuilder3.append(text(asJsonObject5, "text"));
                        }
                     }
                  }

                  if (!stringBuilder3.toString().trim().isEmpty()) {
                     return stringBuilder3.toString();
                  }
               }
            }
         }

         throw new Model.Failure(
            flag14
               ? "Gemini обірвав відповідь: скороти або поділи запит."
               : (flag15 ? "Gemini не завершив відповідь на цей запит." : "Gemini не повернув текст зі схемою.")
         );
      }
   }

   private static JsonObject obj(JsonObject jsonObject2, String string22) {
      JsonElement jsonElement2 = jsonObject2 == null ? null : jsonObject2.get(string22);
      return jsonElement2 != null && jsonElement2.isJsonObject() ? jsonElement2.getAsJsonObject() : null;
   }

   private static JsonArray arr(JsonObject jsonObject2, String string22) {
      JsonElement jsonElement2 = jsonObject2 == null ? null : jsonObject2.get(string22);
      return jsonElement2 != null && jsonElement2.isJsonArray() ? jsonElement2.getAsJsonArray() : new JsonArray();
   }

   private static String text(JsonObject jsonObject2, String string22) {
      JsonElement jsonElement2 = jsonObject2 == null ? null : jsonObject2.get(string22);
      return jsonElement2 != null && jsonElement2.isJsonPrimitive() ? jsonElement2.getAsString() : "";
   }

   private static final class Choice {
      final String model;
      final long until;

      Choice(String string22, long value56) {
         this.model = string22;
         this.until = value56 + 1200000L;
      }
   }

   static final class Reply {
      final JsonObject json;
      final String model;

      Reply(JsonObject jsonObject2, String string22) {
         this.json = jsonObject2;
         this.model = string22;
      }
   }
}


