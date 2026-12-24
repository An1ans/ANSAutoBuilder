package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class HybridProviders {
   private static final ThreadLocal<Boolean> BOUNDED = new ThreadLocal<>();
   private static final String ROUTER = "https://openrouter.ai/api/v1/chat/completions";
   private static final String FREE = "openrouter/free";

   private HybridProviders() {
   }

   static int connectLimit(int value109) {
      return Boolean.TRUE.equals(BOUNDED.get()) ? Math.max(250, Math.min(1800, value109)) : value109;
   }

   static int readLimit(int value109) {
      return Boolean.TRUE.equals(BOUNDED.get()) ? Math.max(1000, Math.min(12500, value109)) : value109;
   }

   private static Model make(AiProvider aiProvider6, String string34, String string35, String string36) {
      BOUNDED.set(true);

      Model model6;
      try {
         model6 = new Model(aiProvider6, string34, string35, string36);
      } finally {
         BOUNDED.remove();
      }

      return model6;
   }

   private static String clean(String string34) {
      return string34 == null ? "" : string34.trim();
   }

   static boolean free(String string34) {
      return "openrouter/free".equals(string34) || string34.endsWith(":free");
   }

   private static boolean localName(String string34) {
      String string35 = clean(string34).toLowerCase(Locale.ROOT);
      return !string35.isEmpty()
         && string35.length() < 240
         && !string35.contains("embed")
         && !string35.contains("rerank")
         && !string35.endsWith(":cloud")
         && !string35.contains("-cloud");
   }

   static boolean loopback(String string34) {
      try {
         URI uRI = URI.create(string34);
         String host = uRI.getHost();
         return uRI.getRawUserInfo() == null
            && uRI.getRawQuery() == null
            && uRI.getRawFragment() == null
            && host != null
            && ("http".equals(uRI.getScheme()) || "https".equals(uRI.getScheme()))
            && ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "[::1]".equals(host));
      } catch (IllegalArgumentException illegalArgumentException) {
         return false;
      }
   }

   static List<Model> configured() {
      ArrayList arrayList2 = new ArrayList();
      String string34 = clean(StudioConfig.ollamaUrl).replaceAll("/+$", "");
      if (loopback(string34)) {
         arrayList2.add(make(AiProvider.OLLAMA, Model.ollamaEndpoint(string34), clean(StudioConfig.ollamaModel), ""));
      }

      arrayList2.add(make(AiProvider.LM, "http://127.0.0.1:1234/v1/chat/completions", clean(StudioConfig.lmModel), ""));
      arrayList2.add(make(AiProvider.CPP, "http://127.0.0.1:8080/v1/chat/completions", clean(StudioConfig.cppModel), ""));
      String string35 = clean(StudioConfig.openRouterApiKey);
      String string36 = clean(StudioConfig.freeRouterModel);
      if (!string35.isEmpty()) {
         if (free(string36) && !"openrouter/free".equals(string36)) {
            arrayList2.add(make(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", string36, string35));
         }

         arrayList2.add(make(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", "openrouter/free", string35));
      }

      return arrayList2;
   }

   static List<Model> candidates(Model model6, boolean flag19) {
      if (model6.provider == AiProvider.OR_FREE) {
         return free(model6.name) ? Collections.singletonList(model6) : Collections.emptyList();
      } else if (!flag19 && (model6.provider == AiProvider.OLLAMA || model6.provider == AiProvider.LM || model6.provider == AiProvider.CPP)) {
         String string34 = model6.hybridEndpoint();
         String string35 = model6.provider == AiProvider.OLLAMA ? "/api/chat" : "/v1/chat/completions";
         if (string34.endsWith(string35) && loopback(string34)) {
            String string36 = string34.substring(0, string34.length() - string35.length()) + (model6.provider == AiProvider.OLLAMA ? "/api/tags" : "/v1/models");
            List<String> list10 = discover(string36, model6.provider == AiProvider.OLLAMA);
            if (list10.isEmpty()) {
               return Collections.emptyList();
            } else {
               ArrayList arrayList2 = new ArrayList();
               if (list10.remove(model6.name)) {
                  arrayList2.add(model6);
               }

               for (String string37 : list10) {
                  if (arrayList2.size() >= 2) {
                     break;
                  }

                  arrayList2.add(make(model6.provider, string34, string37, ""));
               }

               return arrayList2;
            }
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }

   static List<String> listed(JsonObject jsonObject4, boolean flag19) {
      ArrayList arrayList2 = new ArrayList();
      JsonArray asJsonArray2 = jsonObject4.getAsJsonArray(flag19 ? "models" : "data");
      if (asJsonArray2 == null) {
         return arrayList2;
      } else {
         for (JsonElement jsonElement4 : asJsonArray2) {
            if (arrayList2.size() >= 24) {
               break;
            }

            if (jsonElement4.isJsonObject()) {
               JsonObject asJsonObject6 = jsonElement4.getAsJsonObject();
               if (!asJsonObject6.has("remote_host") && !asJsonObject6.has("remote_model")) {
                  JsonElement jsonElement5 = asJsonObject6.get(flag19 ? "name" : "id");
                  if (jsonElement5 != null && jsonElement5.isJsonPrimitive() && jsonElement5.getAsJsonPrimitive().isString()) {
                     String asString3 = jsonElement5.getAsString().trim();
                     if (localName(asString3) && !arrayList2.contains(asString3)) {
                        arrayList2.add(asString3);
                     }
                  }
               }
            }
         }

         return arrayList2;
      }
   }

   private static List<String> discover(String string34, boolean flag19) {
      if (!loopback(string34)) {
         return Collections.emptyList();
      } else {
         HttpURLConnection httpURLConnection2 = null;

         try {
            httpURLConnection2 = (HttpURLConnection)new URL(string34).openConnection(Proxy.NO_PROXY);
            httpURLConnection2.setConnectTimeout(550);
            httpURLConnection2.setReadTimeout(650);
            httpURLConnection2.setInstanceFollowRedirects(false);
            httpURLConnection2.setRequestProperty("Accept", "application/json");
            if (httpURLConnection2.getResponseCode() != 200) {
               return Collections.emptyList();
            } else {
               try (InputStreamReader inputStream2 = new InputStreamReader(httpURLConnection2.getInputStream(), StandardCharsets.UTF_8)) {
                  char[] charArray2 = new char[1024];
                  StringBuilder stringBuilder4 = new StringBuilder();
                  long value109 = System.nanoTime() + 1100000000L;

                  int value110;
                  while ((value110 = inputStream2.read(charArray2)) != -1) {
                     if (stringBuilder4.length() + value110 > 65536 || System.nanoTime() > value109) {
                        return Collections.emptyList();
                     }

                     stringBuilder4.append(charArray2, 0, value110);
                  }

                  return listed(new JsonParser().parse(stringBuilder4.toString()).getAsJsonObject(), flag19);
               }
            }
         } catch (RuntimeException | IOException iOException3) {
            return Collections.emptyList();
         } finally {
            if (httpURLConnection2 != null) {
               httpURLConnection2.disconnect();
            }
         }
      }
   }
}


