package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class Model {
   final AiProvider provider;
   final String name;
   private final String endpoint;
   private final String key;
   private final boolean allowBillable;
   String notice = "";
   private final int connectTimeout;
   private final int readTimeout;
   private final boolean quotaCooldown;
   private final int quotaRequests;
   private final int quotaUnits;
   private final String cooldownKey;
   private String ansGeminiResolved;

   Model(AiProvider var1, String var2, String var3, String var4) {
      this.provider = var1;
      this.endpoint = var2.trim();
      this.name = var3.trim();
      this.key = var4.trim();
      this.allowBillable = StudioConfig.allowBillable;
      this.connectTimeout = HybridProviders.connectLimit(StudioConfig.connectTimeoutMs);
      this.readTimeout = HybridProviders.readLimit(StudioConfig.readTimeoutMs);
      this.quotaCooldown = StudioConfig.aiQuotaCooldown;
      this.quotaRequests = StudioConfig.aiQuotaDailyRequests;
      this.quotaUnits = StudioConfig.aiQuotaDailyInputUnits;
      String var5 = this.endpoint;

      try {
         URL var6 = new URL(var5);
         if (var1 != AiProvider.CUSTOM) {
            var5 = var6.getProtocol() + "://" + var6.getHost() + ":" + var6.getPort();
         }
      } catch (MalformedURLException var7) {
      }

      this.cooldownKey = AiQuota.hash(var1.name(), var5, this.key);
   }

   String cacheIdentity() {
      return AiQuota.hash(
         this.provider.name(),
         this.endpoint,
         this.name,
         this.key,
         Boolean.toString(this.allowBillable),
         Integer.toString(this.connectTimeout),
         Integer.toString(this.readTimeout)
      );
   }

   static String ollamaEndpoint(String address) {
      String url = address.trim().replaceAll("/+$", "");
      if (url.endsWith("/api/chat")) return url;
      return url + (url.endsWith("/api") ? "/chat" : "/api/chat");
   }

   static List<Model> forMode(AiProvider var0) {
      if (var0 == AiProvider.GEMINI) {
         return Collections.singletonList(GeminiRoute.configured());
      } else if (var0 == AiProvider.HYBRID_AUTO) {
         return HybridProviders.configured();
      } else {
         ArrayList var1 = new ArrayList();
         boolean var2 = var0 == AiProvider.HYBRID_AUTO;
         if (var2 || var0 == AiProvider.OLLAMA) {
            var1.add(new Model(AiProvider.OLLAMA, ollamaEndpoint(StudioConfig.ollamaUrl), StudioConfig.ollamaModel, ""));
         }

         if (var0 == AiProvider.GEMINI) {
            var1.add(
               new Model(
                  AiProvider.GEMINI,
                  "https://generativelanguage.googleapis.com/v1beta/models/" + StudioConfig.geminiModel + ":generateContent",
                  StudioConfig.geminiModel,
                  StudioConfig.geminiApiKey
               )
            );
         }

         if (var0 == AiProvider.GROQ) {
            var1.add(new Model(AiProvider.GROQ, "https://api.groq.com/openai/v1/chat/completions", StudioConfig.groqModel, StudioConfig.groqApiKey));
         }

         if (var0 == AiProvider.OPENROUTER) {
            var1.add(
               new Model(AiProvider.OPENROUTER, "https://openrouter.ai/api/v1/chat/completions", StudioConfig.openRouterModel, StudioConfig.openRouterApiKey)
            );
         }

         if (var0 == AiProvider.OR_FREE || var2 && !StudioConfig.openRouterApiKey.trim().isEmpty()) {
            var1.add(
               new Model(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", StudioConfig.freeRouterModel, StudioConfig.openRouterApiKey)
            );
         }

         if (var0 == AiProvider.CLOUDFLARE) {
            var1.add(
               new Model(
                  var0,
                  "https://api.cloudflare.com/client/v4/accounts/" + StudioConfig.cloudAccount + "/ai/v1/chat/completions",
                  StudioConfig.cloudModel,
                  StudioConfig.cloudKey
               )
            );
         }

         if (var0 == AiProvider.LM) {
            var1.add(new Model(var0, "http://127.0.0.1:1234/v1/chat/completions", StudioConfig.lmModel, ""));
         }

         if (var0 == AiProvider.CPP) {
            var1.add(new Model(var0, "http://127.0.0.1:8080/v1/chat/completions", StudioConfig.cppModel, ""));
         }

         if (var0 == AiProvider.CUSTOM) {
            var1.add(new Model(var0, StudioConfig.customUrl, StudioConfig.customModel, StudioConfig.customKey));
         }

         if (var0 == AiProvider.OPENAI) {
            var1.add(new Model(var0, "https://api.openai.com/v1/chat/completions", StudioConfig.openAiModel, StudioConfig.openAiKey));
         }

         if (var0 == AiProvider.CLAUDE) {
            var1.add(new Model(var0, "https://api.anthropic.com/v1/messages", StudioConfig.claudeModel, StudioConfig.claudeKey));
         }

         if (var0 == AiProvider.DEEPSEEK) {
            var1.add(new Model(var0, "https://api.deepseek.com/chat/completions", StudioConfig.deepSeekModel, StudioConfig.deepSeekKey));
         }

         if (var0 == AiProvider.MISTRAL) {
            var1.add(new Model(var0, "https://api.mistral.ai/v1/chat/completions", StudioConfig.mistralModel, StudioConfig.mistralKey));
         }

         if (var0 == AiProvider.SAMBA) {
            var1.add(new Model(var0, "https://api.sambanova.ai/v1/chat/completions", StudioConfig.sambaModel, StudioConfig.sambaKey));
         }

         if (var0 == AiProvider.CEREBRAS) {
            var1.add(new Model(var0, "https://api.cerebras.ai/v1/chat/completions", StudioConfig.cerebrasModel, StudioConfig.cerebrasKey));
         }

         return var1;
      }
   }

   String complete(String var1, File var2) throws IOException {
      return this.completeImages(var1, var2 == null ? null : new File[]{var2});
   }

   String completeImages(String var1, File[] var2) throws IOException {
      this.notice = "";
      AiQuota.checkCooldown(this.cooldownKey, this.quotaCooldown);
      if (this.provider == AiProvider.OR_FREE && !"openrouter/free".equals(this.name) && !this.name.endsWith(":free")) {
         throw new Model.Failure("Free: обери openrouter/free або модель :free");
      } else {
         boolean var3 = this.provider == AiProvider.GEMINI;
         boolean var4 = this.provider == AiProvider.CLAUDE;
         boolean var5 = var3
            || var4
            || this.provider == AiProvider.OPENAI
            || this.provider == AiProvider.OR_FREE
            || this.provider == AiProvider.OPENROUTER
            || this.provider == AiProvider.CUSTOM;
         if (var2 != null && !var5) {
            throw new Model.Failure("цей провайдер не налаштований для фото");
         } else if (this.provider.mayBill() && !this.allowBillable) {
            throw new Model.Failure("дозволь API з можливою оплатою у налаштуваннях");
         } else {
            if (var2 != null) {
               if (var2.length < 1 || var2.length > 4) {
                  throw new Model.Failure("обери від одного до чотирьох фото");
               }

               long var6 = 0L;

               for (File var11 : var2) {
                  if (var11 == null || !var11.isFile() || var11.length() < 1L || var11.length() > 8388608L) {
                     throw new Model.Failure("порожнє фото або понад 8 МіБ");
                  }

                  var6 += var11.length();
               }

               if (var6 > 16777216L) {
                  throw new Model.Failure("сумарно фото понад 16 МіБ");
               }
            }

            if (var3 && !this.name.matches("[A-Za-z0-9_.-]+")) {
               throw new Model.Failure("некоректний ID моделі");
            } else {
               if (var2 != null) {
                  var1 = "Reconstruct ONE building from the original and its duplicate with a 10x10 measurement grid. Ignore grid lines, HUD, sky, landscaping, players and perspective distortion. Infer facade width from repeated bays, door height and visible voxel edges. Respect explicit user dimensions. Estimate depth from side walls and foreshortening. Front faces z=0; +x right, +y up. Before writing JSON silently count floors, setbacks, roof steps, chimney positions, window spacing and entrance offsets. Match dominant and accent materials to 1.7.10. Use distinct hollow volumes, floors, then inset glazing, projecting trim and roof silhouette. Clear internal doorways and entrance last. Keep paths open and all geometry in bounds. User instructions: Reconcile the "
                     + var2.length
                     + " distinct views into one coherent building; each original is followed by its duplicate grid. "
                     + var1;
               }

               boolean var26 = this.provider == AiProvider.OLLAMA;
               if (this.name.isEmpty()) {
                  throw new Model.Failure("вкажи модель");
               } else if (this.provider == AiProvider.CLOUDFLARE
                  && !this.endpoint.matches("https://api[.]cloudflare[.]com/client/v4/accounts/[a-fA-F0-9]{32}/ai/v1/chat/completions")) {
                  throw new Model.Failure("Перевір Account ID Cloudflare");
               } else if (!var26
                  && this.provider != AiProvider.LM
                  && this.provider != AiProvider.CPP
                  && this.provider != AiProvider.CUSTOM
                  && this.key.isEmpty()) {
                  throw new Model.Failure("потрібен API-ключ");
               } else {
                  JsonObject var7 = new JsonObject();
                  if (var3) {
                     JsonArray var27 = new JsonArray();
                     JsonArray var30 = new JsonArray();
                     JsonObject var34 = new JsonObject();
                     JsonObject var37 = new JsonObject();
                     var37.addProperty(
                        "text",
                        "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown.\n"
                           + var1
                     );
                     var30.add(var37);
                     if (var2 != null) {
                        for (File var15 : var2) {
                           if (var15.length() > 8388608L) {
                              throw new Model.Failure("фото понад 8 МіБ");
                           }

                           JsonObject var16 = new JsonObject();
                           JsonObject var17 = new JsonObject();
                           var16.addProperty("mimeType", var15.getName().toLowerCase(Locale.ROOT).endsWith(".png") ? "image/png" : "image/jpeg");
                           var16.addProperty("data", Base64.getEncoder().encodeToString(Files.readAllBytes(var15.toPath())));
                           var17.add("inlineData", var16);
                           var30.add(var17);
                           var30.add(PhotoGuide.guide(var15));
                        }

                        JsonObject var40 = new JsonObject();
                        var40.addProperty("temperature", 0.2);
                        var40.addProperty("responseMimeType", "application/json");
                        var7.add("generationConfig", var40);
                     }

                     var34.add("parts", var30);
                     var27.add(var34);
                     var7.add("contents", var27);
                  } else {
                     var7.addProperty("model", this.name);
                     var7.addProperty("stream", false);
                     if (var4) {
                        var7.addProperty(
                           "system",
                           "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
                        );
                        var7.addProperty("max_tokens", 8192);
                     }

                     if (var26) {
                        var7.addProperty("format", "json");
                     }

                     JsonArray var28 = new JsonArray();
                     if (!var4) {
                        var28.add(
                           message(
                              "system",
                              "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
                           )
                        );
                     }

                     JsonObject var31 = message("user", var1);
                     if (var2 != null) {
                        JsonArray var35 = new JsonArray();
                        JsonObject var38 = new JsonObject();
                        var38.addProperty("type", "text");
                        var38.addProperty("text", var1);
                        var35.add(var38);

                        for (File var45 : var2) {
                           String var46 = var45.getName().toLowerCase(Locale.ROOT).endsWith(".png") ? "image/png" : "image/jpeg";
                           String var47 = Base64.getEncoder().encodeToString(Files.readAllBytes(var45.toPath()));
                           JsonObject var18 = new JsonObject();
                           JsonObject var19 = new JsonObject();
                           if (var4) {
                              var18.addProperty("type", "image");
                              var19.addProperty("type", "base64");
                              var19.addProperty("media_type", var46);
                              var19.addProperty("data", var47);
                              var18.add("source", var19);
                           } else {
                              var18.addProperty("type", "image_url");
                              var19.addProperty("url", "data:" + var46 + ";base64," + var47);
                              var18.add("image_url", var19);
                           }

                           var35.add(var18);
                           String var20 = PhotoGuide.guide(var45).getAsJsonObject("inlineData").get("data").getAsString();
                           JsonObject var21 = new JsonObject();
                           JsonObject var22 = new JsonObject();
                           if (var4) {
                              var21.addProperty("type", "image");
                              var22.addProperty("type", "base64");
                              var22.addProperty("media_type", "image/jpeg");
                              var22.addProperty("data", var20);
                              var21.add("source", var22);
                           } else {
                              var21.addProperty("type", "image_url");
                              var22.addProperty("url", "data:image/jpeg;base64," + var20);
                              var21.add("image_url", var22);
                           }

                           var35.add(var21);
                        }

                        var31.add("content", var35);
                     }

                     var28.add(var31);
                     var7.add("messages", var28);
                  }

                  JsonObject var29;
                  try {
                     var29 = this.post(var7);
                  } catch (Model.Failure var25) {
                     Model.Failure var32 = var25;
                     if (var25.status != 503
                           && (this.provider.mayBill() || var25.status != 502 && var25.status != 504)
                           && (var25.status != 429 || var25.retryAfter < 0)
                        || var25.retryAfter > 3) {
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, var25);
                        throw var25;
                     }

                     try {
                        Thread.sleep(var32.retryAfter >= 0 ? Math.max(500, var32.retryAfter * 1000) : 800L);
                     } catch (InterruptedException var24) {
                        Thread.currentThread().interrupt();
                        throw new Model.Failure("перервано");
                     }

                     try {
                        var29 = this.post(var7);
                        this.notice = var32.getMessage() + " · повтор успішний";
                     } catch (Model.Failure var23) {
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, var25);
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, var23);
                        throw new Model.Failure(var23.getMessage() + " (повтор не допоміг)", var23.status, var23.retryAfter);
                     }
                  }

                  return extractResponse(provider, var29);
               }
            }
         }
      }
   }

   static String extractResponse(AiProvider provider, JsonObject response) throws Model.Failure {
      if (provider == AiProvider.GEMINI) return GeminiRoute.extract(response);
      StringBuilder text = new StringBuilder();
      try {
         JsonElement content;
         if (provider == AiProvider.CLAUDE) {
            content = response.get("content");
         } else {
            JsonObject choice = provider == AiProvider.OLLAMA ? response : response.getAsJsonArray("choices").get(0).getAsJsonObject();
            JsonObject message = choice.getAsJsonObject("message");
            if (message.has("refusal") && !message.get("refusal").isJsonNull())
               throw new Model.Failure(provider + ": модель відхилила запит");
            content = message.get("content");
         }
         if (content != null && content.isJsonArray()) {
            for (JsonElement part : content.getAsJsonArray()) {
               JsonObject chunk = part.getAsJsonObject();
               if (chunk.has("text") && !chunk.get("text").isJsonNull()) text.append(chunk.get("text").getAsString());
            }
         } else if (content != null && content.isJsonPrimitive() && content.getAsJsonPrimitive().isString()) {
            text.append(content.getAsString());
         }
      } catch (RuntimeException invalid) {
         throw new Model.Failure(provider + ": неочікуваний формат відповіді. Перевірте модель та URL API.");
      }
      if (text.toString().trim().isEmpty()) throw new Model.Failure(provider + ": модель повернула порожню відповідь");
      return text.toString();
   }

   private static JsonObject message(String var0, String var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("role", var0);
      var2.addProperty("content", var1);
      return var2;
   }

   private static int stricter(int var0, int var1) {
      return var0 <= 0 ? Math.max(0, var1) : (var1 <= 0 ? var0 : Math.min(var0, var1));
   }

   static int retryAfter(String var0) {
      if (var0 == null) {
         return -1;
      } else {
         var0 = var0.trim();

         try {
            if (var0.matches("[0-9]{1,10}")) {
               return (int)Math.min(2147483647L, Long.parseLong(var0));
            } else {
               long var1 = ZonedDateTime.parse(var0, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond() - System.currentTimeMillis() / 1000L;
               return (int)Math.max(0L, Math.min(2147483647L, var1));
            }
         } catch (RuntimeException var3) {
            return -1;
         }
      }
   }

   private JsonObject post(JsonObject var1) throws IOException {
      if (this.provider == AiProvider.GEMINI) {
         GeminiRoute.Reply var22 = GeminiRoute.call(this.name, this.key, var1, this.connectTimeout, this.readTimeout, this.quotaRequests, this.quotaUnits);
         this.ansGeminiResolved = var22.model;
         return var22.json;
      } else {
         URL var2 = new URL(this.endpoint.trim());
         if (var2.getHost().isEmpty() || var2.getUserInfo()!=null || var2.getRef()!=null ||
             !("https".equals(var2.getProtocol()) || "http".equals(var2.getProtocol()))) {
            throw new Model.Failure("Некоректна адреса API. Перевірте URL провайдера.");
         }
         if (key.indexOf('\r') >= 0 || key.indexOf('\n') >= 0) throw new Model.Failure("Приберіть переноси рядка з ключа API");
         boolean var3 = Arrays.asList("localhost", "127.0.0.1", "[::1]").contains(var2.getHost().toLowerCase(Locale.ROOT));
         if ((this.provider == AiProvider.OLLAMA || this.provider == AiProvider.LM || this.provider == AiProvider.CPP) && !var3) {
            throw new Model.Failure("локальний провайдер дозволяє лише loopback");
         } else if (this.provider == AiProvider.CUSTOM && !var3 && !this.allowBillable) {
            throw new Model.Failure("дозволь зовнішній API з можливою оплатою");
         } else if (var2.getUserInfo() != null) {
            throw new Model.Failure("облікові дані не допускаються в URL");
         } else if ("https".equals(var2.getProtocol()) || var3 && "http".equals(var2.getProtocol())) {
            byte[] var4 = var1.toString().getBytes(StandardCharsets.UTF_8);
            if (!var3) {
               AiQuota.reserve(
                  stricter(this.quotaRequests, StudioConfig.aiQuotaDailyRequests),
                  stricter(this.quotaUnits, StudioConfig.aiQuotaDailyInputUnits),
                  (var4.length + 2L) / 3L
               );
            }

            HttpURLConnection var5 = (HttpURLConnection)var2.openConnection();

            JsonObject var25;
            try {
               var5.setInstanceFollowRedirects(false);
               var5.setRequestMethod("POST"); var5.setRequestProperty("Accept","application/json");
               var5.setConnectTimeout(this.connectTimeout);
               var5.setReadTimeout(this.readTimeout);
               var5.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
               if (this.provider == AiProvider.GEMINI) {
                  var5.setRequestProperty("x-goog-api-key", this.key);
               } else if (this.provider == AiProvider.CLAUDE) {
                  var5.setRequestProperty("x-api-key", this.key);
                  var5.setRequestProperty("anthropic-version", "2023-06-01");
               } else if (!this.key.isEmpty()) {
                  var5.setRequestProperty("Authorization", "Bearer " + this.key);
               }

               var5.setDoOutput(true);
               OutputStream var6 = var5.getOutputStream();

               try {
                  var6.write(var4);
               } catch (Throwable var19) {
                  if (var6 != null) {
                     try {
                        var6.close();
                     } catch (Throwable var18) {
                        var19.addSuppressed(var18);
                     }
                  }

                  throw var19;
               }

               if (var6 != null) {
                  var6.close();
               }

               int var23 = var5.getResponseCode();
               if (var23 < 200 || var23 >= 300) {
                  String var24 = var5.getHeaderField("Retry-After");
                  String var26 = var23 == 429
                     ? "ліміт запитів або квоти" + (var24 != null && var24.matches("[0-9]{1,8}") ? ", повтори через " + var24 + " с" : ", спробуй пізніше")
                     : (
                        var23 != 401 && var23 != 403
                           ? (
                              var23 == 402
                                 ? "перевір баланс"
                                 : (
                                    var23 == 404
                                       ? "перевір адресу та модель"
                                       : (var23 == 413 ? "скороть запит" : (var23 >= 500 ? "збій сервісу" : "запит відхилено"))
                                 )
                           )
                           : "перевір ключ і права доступу"
                     );
                  int var27 = retryAfter(var24);
                  if (var23 == 429 && var27 >= 0) {
                     var26 = "ліміт запитів або квоти, повтори через " + var27 + " с";
                  }

                  if (var23 == 503) {
                     var26 = "сервіс або модель тимчасово недоступні" + (var27 >= 0 ? ", повтор через " + var27 + " с" : "");
                  }

                  throw new Model.Failure("HTTP " + var23 + " · " + var26, var23, var27);
               }

               StringBuilder var7 = new StringBuilder();
               InputStreamReader var8 = new InputStreamReader(var5.getInputStream(), StandardCharsets.UTF_8);

               try {
                  char[] var9 = new char[4096];

                  int var10;
                  while ((var10 = var8.read(var9)) != -1) {
                     if (var7.length() + var10 > 1048576) {
                        throw new Model.Failure("завелика відповідь");
                     }

                     var7.append(var9, 0, var10);
                  }
               } catch (Throwable var20) {
                  try {
                     var8.close();
                  } catch (Throwable var17) {
                     var20.addSuppressed(var17);
                  }

                  throw var20;
               }

               var8.close();
               try {
                  var25 = new JsonParser().parse(var7.toString()).getAsJsonObject();
               } catch (RuntimeException invalid) {
                  throw new Model.Failure(provider + ": відповідь не є JSON-об’єктом. Перевірте endpoint і модель.");
               }
               if (var25.has("error") && !var25.get("error").isJsonNull())
                  throw new Model.Failure(provider + ": API повернув помилку. Перевірте модель, ключ і квоту.");
            } finally {
               var5.disconnect();
            }

            return var25;
         } else {
            throw new Model.Failure("потрібен HTTPS або localhost");
         }
      }
   }

   String hybridEndpoint() {
      return this.endpoint;
   }

   String ansDisplayModel() {
      return this.ansGeminiResolved == null ? this.name : this.ansGeminiResolved;
   }

   static final class Failure extends IOException {
      final int status;
      final int retryAfter;

      Failure(String var1) {
         this(var1, 0, -1);
      }

      Failure(String var1, int var2, int var3) {
         super(var1);
         this.status = var2;
         this.retryAfter = var3;
      }
   }
}


