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

   static int connectLimit(int var0) {
      return Boolean.TRUE.equals(BOUNDED.get()) ? Math.max(250, Math.min(1800, var0)) : var0;
   }

   static int readLimit(int var0) {
      return Boolean.TRUE.equals(BOUNDED.get()) ? Math.max(1000, Math.min(12500, var0)) : var0;
   }

   private static Model make(AiProvider var0, String var1, String var2, String var3) {
      BOUNDED.set(true);

      Model var4;
      try {
         var4 = new Model(var0, var1, var2, var3);
      } finally {
         BOUNDED.remove();
      }

      return var4;
   }

   private static String clean(String var0) {
      return var0 == null ? "" : var0.trim();
   }

   static boolean free(String var0) {
      return "openrouter/free".equals(var0) || var0.endsWith(":free");
   }

   private static boolean localName(String var0) {
      String var1 = clean(var0).toLowerCase(Locale.ROOT);
      return !var1.isEmpty()
         && var1.length() < 240
         && !var1.contains("embed")
         && !var1.contains("rerank")
         && !var1.endsWith(":cloud")
         && !var1.contains("-cloud");
   }

   static boolean loopback(String var0) {
      try {
         URI var1 = URI.create(var0);
         String var2 = var1.getHost();
         return var1.getRawUserInfo() == null
            && var1.getRawQuery() == null
            && var1.getRawFragment() == null
            && var2 != null
            && ("http".equals(var1.getScheme()) || "https".equals(var1.getScheme()))
            && ("localhost".equalsIgnoreCase(var2) || "127.0.0.1".equals(var2) || "[::1]".equals(var2));
      } catch (IllegalArgumentException var3) {
         return false;
      }
   }

   static List<Model> configured() {
      ArrayList var0 = new ArrayList();
      String var1 = clean(StudioConfig.ollamaUrl).replaceAll("/+$", "");
      if (loopback(var1)) {
         var0.add(make(AiProvider.OLLAMA, Model.ollamaEndpoint(var1), clean(StudioConfig.ollamaModel), ""));
      }

      var0.add(make(AiProvider.LM, "http://127.0.0.1:1234/v1/chat/completions", clean(StudioConfig.lmModel), ""));
      var0.add(make(AiProvider.CPP, "http://127.0.0.1:8080/v1/chat/completions", clean(StudioConfig.cppModel), ""));
      String var2 = clean(StudioConfig.openRouterApiKey);
      String var3 = clean(StudioConfig.freeRouterModel);
      if (!var2.isEmpty()) {
         if (free(var3) && !"openrouter/free".equals(var3)) {
            var0.add(make(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", var3, var2));
         }

         var0.add(make(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", "openrouter/free", var2));
      }

      return var0;
   }

   static List<Model> candidates(Model var0, boolean var1) {
      if (var0.provider == AiProvider.OR_FREE) {
         return free(var0.name) ? Collections.singletonList(var0) : Collections.emptyList();
      } else if (!var1 && (var0.provider == AiProvider.OLLAMA || var0.provider == AiProvider.LM || var0.provider == AiProvider.CPP)) {
         String var2 = var0.hybridEndpoint();
         String var3 = var0.provider == AiProvider.OLLAMA ? "/api/chat" : "/v1/chat/completions";
         if (var2.endsWith(var3) && loopback(var2)) {
            String var4 = var2.substring(0, var2.length() - var3.length()) + (var0.provider == AiProvider.OLLAMA ? "/api/tags" : "/v1/models");
            List<String> var5 = discover(var4, var0.provider == AiProvider.OLLAMA);
            if (var5.isEmpty()) {
               return Collections.emptyList();
            } else {
               ArrayList var6 = new ArrayList();
               if (var5.remove(var0.name)) {
                  var6.add(var0);
               }

               for (String var8 : var5) {
                  if (var6.size() >= 2) {
                     break;
                  }

                  var6.add(make(var0.provider, var2, var8, ""));
               }

               return var6;
            }
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }

   static List<String> listed(JsonObject var0, boolean var1) {
      ArrayList var2 = new ArrayList();
      JsonArray var3 = var0.getAsJsonArray(var1 ? "models" : "data");
      if (var3 == null) {
         return var2;
      } else {
         for (JsonElement var5 : var3) {
            if (var2.size() >= 24) {
               break;
            }

            if (var5.isJsonObject()) {
               JsonObject var6 = var5.getAsJsonObject();
               if (!var6.has("remote_host") && !var6.has("remote_model")) {
                  JsonElement var7 = var6.get(var1 ? "name" : "id");
                  if (var7 != null && var7.isJsonPrimitive() && var7.getAsJsonPrimitive().isString()) {
                     String var8 = var7.getAsString().trim();
                     if (localName(var8) && !var2.contains(var8)) {
                        var2.add(var8);
                     }
                  }
               }
            }
         }

         return var2;
      }
   }

   private static List<String> discover(String var0, boolean var1) {
      if (!loopback(var0)) {
         return Collections.emptyList();
      } else {
         HttpURLConnection var2 = null;

         try {
            var2 = (HttpURLConnection)new URL(var0).openConnection(Proxy.NO_PROXY);
            var2.setConnectTimeout(550);
            var2.setReadTimeout(650);
            var2.setInstanceFollowRedirects(false);
            var2.setRequestProperty("Accept", "application/json");
            if (var2.getResponseCode() != 200) {
               return Collections.emptyList();
            } else {
               try (InputStreamReader var3 = new InputStreamReader(var2.getInputStream(), StandardCharsets.UTF_8)) {
                  char[] var5 = new char[1024];
                  StringBuilder var7 = new StringBuilder();
                  long var8 = System.nanoTime() + 1100000000L;

                  int var6;
                  while ((var6 = var3.read(var5)) != -1) {
                     if (var7.length() + var6 > 65536 || System.nanoTime() > var8) {
                        return Collections.emptyList();
                     }

                     var7.append(var5, 0, var6);
                  }

                  return listed(new JsonParser().parse(var7.toString()).getAsJsonObject(), var1);
               }
            }
         } catch (RuntimeException | IOException var32) {
            return Collections.emptyList();
         } finally {
            if (var2 != null) {
               var2.disconnect();
            }
         }
      }
   }
}


