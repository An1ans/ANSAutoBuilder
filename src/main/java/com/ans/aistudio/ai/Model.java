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

   Model(AiProvider aiProvider7, String string47, String string48, String string49) {
      this.provider = aiProvider7;
      this.endpoint = string47.trim();
      this.name = string48.trim();
      this.key = string49.trim();
      this.allowBillable = StudioConfig.allowBillable;
      this.connectTimeout = HybridProviders.connectLimit(StudioConfig.connectTimeoutMs);
      this.readTimeout = HybridProviders.readLimit(StudioConfig.readTimeoutMs);
      this.quotaCooldown = StudioConfig.aiQuotaCooldown;
      this.quotaRequests = StudioConfig.aiQuotaDailyRequests;
      this.quotaUnits = StudioConfig.aiQuotaDailyInputUnits;
      String string50 = this.endpoint;

      try {
         URL uRL = new URL(string50);
         if (aiProvider7 != AiProvider.CUSTOM) {
            string50 = uRL.getProtocol() + "://" + uRL.getHost() + ":" + uRL.getPort();
         }
      } catch (MalformedURLException malformedURLException) {
      }

      this.cooldownKey = AiQuota.hash(aiProvider7.name(), string50, this.key);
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

   static List<Model> forMode(AiProvider aiProvider7) {
      if (aiProvider7 == AiProvider.GEMINI) {
         return Collections.singletonList(GeminiRoute.configured());
      } else if (aiProvider7 == AiProvider.HYBRID_AUTO) {
         return HybridProviders.configured();
      } else {
         ArrayList arrayList3 = new ArrayList();
         boolean flag26 = aiProvider7 == AiProvider.HYBRID_AUTO;
         if (flag26 || aiProvider7 == AiProvider.OLLAMA) {
            arrayList3.add(new Model(AiProvider.OLLAMA, ollamaEndpoint(StudioConfig.ollamaUrl), StudioConfig.ollamaModel, ""));
         }

         if (aiProvider7 == AiProvider.GEMINI) {
            arrayList3.add(
               new Model(
                  AiProvider.GEMINI,
                  "https://generativelanguage.googleapis.com/v1beta/models/" + StudioConfig.geminiModel + ":generateContent",
                  StudioConfig.geminiModel,
                  StudioConfig.geminiApiKey
               )
            );
         }

         if (aiProvider7 == AiProvider.GROQ) {
            arrayList3.add(new Model(AiProvider.GROQ, "https://api.groq.com/openai/v1/chat/completions", StudioConfig.groqModel, StudioConfig.groqApiKey));
         }

         if (aiProvider7 == AiProvider.OPENROUTER) {
            arrayList3.add(
               new Model(AiProvider.OPENROUTER, "https://openrouter.ai/api/v1/chat/completions", StudioConfig.openRouterModel, StudioConfig.openRouterApiKey)
            );
         }

         if (aiProvider7 == AiProvider.OR_FREE || flag26 && !StudioConfig.openRouterApiKey.trim().isEmpty()) {
            arrayList3.add(
               new Model(AiProvider.OR_FREE, "https://openrouter.ai/api/v1/chat/completions", StudioConfig.freeRouterModel, StudioConfig.openRouterApiKey)
            );
         }

         if (aiProvider7 == AiProvider.CLOUDFLARE) {
            arrayList3.add(
               new Model(
                  aiProvider7,
                  "https://api.cloudflare.com/client/v4/accounts/" + StudioConfig.cloudAccount + "/ai/v1/chat/completions",
                  StudioConfig.cloudModel,
                  StudioConfig.cloudKey
               )
            );
         }

         if (aiProvider7 == AiProvider.LM) {
            arrayList3.add(new Model(aiProvider7, "http://127.0.0.1:1234/v1/chat/completions", StudioConfig.lmModel, ""));
         }

         if (aiProvider7 == AiProvider.CPP) {
            arrayList3.add(new Model(aiProvider7, "http://127.0.0.1:8080/v1/chat/completions", StudioConfig.cppModel, ""));
         }

         if (aiProvider7 == AiProvider.CUSTOM) {
            arrayList3.add(new Model(aiProvider7, StudioConfig.customUrl, StudioConfig.customModel, StudioConfig.customKey));
         }

         if (aiProvider7 == AiProvider.OPENAI) {
            arrayList3.add(new Model(aiProvider7, "https://api.openai.com/v1/chat/completions", StudioConfig.openAiModel, StudioConfig.openAiKey));
         }

         if (aiProvider7 == AiProvider.CLAUDE) {
            arrayList3.add(new Model(aiProvider7, "https://api.anthropic.com/v1/messages", StudioConfig.claudeModel, StudioConfig.claudeKey));
         }

         if (aiProvider7 == AiProvider.DEEPSEEK) {
            arrayList3.add(new Model(aiProvider7, "https://api.deepseek.com/chat/completions", StudioConfig.deepSeekModel, StudioConfig.deepSeekKey));
         }

         if (aiProvider7 == AiProvider.MISTRAL) {
            arrayList3.add(new Model(aiProvider7, "https://api.mistral.ai/v1/chat/completions", StudioConfig.mistralModel, StudioConfig.mistralKey));
         }

         if (aiProvider7 == AiProvider.SAMBA) {
            arrayList3.add(new Model(aiProvider7, "https://api.sambanova.ai/v1/chat/completions", StudioConfig.sambaModel, StudioConfig.sambaKey));
         }

         if (aiProvider7 == AiProvider.CEREBRAS) {
            arrayList3.add(new Model(aiProvider7, "https://api.cerebras.ai/v1/chat/completions", StudioConfig.cerebrasModel, StudioConfig.cerebrasKey));
         }

         return arrayList3;
      }
   }

   String complete(String string47, File file4) throws IOException {
      return this.completeImages(string47, file4 == null ? null : new File[]{file4});
   }

   String completeImages(String string47, File[] fileArray3) throws IOException {
      this.notice = "";
      AiQuota.checkCooldown(this.cooldownKey, this.quotaCooldown);
      if (this.provider == AiProvider.OR_FREE && !"openrouter/free".equals(this.name) && !this.name.endsWith(":free")) {
         throw new Model.Failure("Free: обери openrouter/free або модель :free");
      } else {
         boolean flag26 = this.provider == AiProvider.GEMINI;
         boolean flag27 = this.provider == AiProvider.CLAUDE;
         boolean flag28 = flag26
            || flag27
            || this.provider == AiProvider.OPENAI
            || this.provider == AiProvider.OR_FREE
            || this.provider == AiProvider.OPENROUTER
            || this.provider == AiProvider.CUSTOM;
         if (fileArray3 != null && !flag28) {
            throw new Model.Failure("цей провайдер не налаштований для фото");
         } else if (this.provider.mayBill() && !this.allowBillable) {
            throw new Model.Failure("дозволь API з можливою оплатою у налаштуваннях");
         } else {
            if (fileArray3 != null) {
               if (fileArray3.length < 1 || fileArray3.length > 4) {
                  throw new Model.Failure("обери від одного до чотирьох фото");
               }

               long value159 = 0L;

               for (File file4 : fileArray3) {
                  if (file4 == null || !file4.isFile() || file4.length() < 1L || file4.length() > 8388608L) {
                     throw new Model.Failure("порожнє фото або понад 8 МіБ");
                  }

                  value159 += file4.length();
               }

               if (value159 > 16777216L) {
                  throw new Model.Failure("сумарно фото понад 16 МіБ");
               }
            }

            if (flag26 && !this.name.matches("[A-Za-z0-9_.-]+")) {
               throw new Model.Failure("некоректний ID моделі");
            } else {
               if (fileArray3 != null) {
                  string47 = "Reconstruct ONE building from the original and its duplicate with a 10x10 measurement grid. Ignore grid lines, HUD, sky, landscaping, players and perspective distortion. Infer facade width from repeated bays, door height and visible voxel edges. Respect explicit user dimensions. Estimate depth from side walls and foreshortening. Front faces z=0; +x right, +y up. Before writing JSON silently count floors, setbacks, roof steps, chimney positions, window spacing and entrance offsets. Match dominant and accent materials to 1.7.10. Use distinct hollow volumes, floors, then inset glazing, projecting trim and roof silhouette. Clear internal doorways and entrance last. Keep paths open and all geometry in bounds. User instructions: Reconcile the "
                     + fileArray3.length
                     + " distinct views into one coherent building; each original is followed by its duplicate grid. "
                     + string47;
               }

               boolean flag29 = this.provider == AiProvider.OLLAMA;
               if (this.name.isEmpty()) {
                  throw new Model.Failure("вкажи модель");
               } else if (this.provider == AiProvider.CLOUDFLARE
                  && !this.endpoint.matches("https://api[.]cloudflare[.]com/client/v4/accounts/[a-fA-F0-9]{32}/ai/v1/chat/completions")) {
                  throw new Model.Failure("Перевір Account ID Cloudflare");
               } else if (!flag29
                  && this.provider != AiProvider.LM
                  && this.provider != AiProvider.CPP
                  && this.provider != AiProvider.CUSTOM
                  && this.key.isEmpty()) {
                  throw new Model.Failure("потрібен API-ключ");
               } else {
                  JsonObject jsonObject5 = new JsonObject();
                  if (flag26) {
                     JsonArray jsonArray = new JsonArray();
                     JsonArray jsonArray2 = new JsonArray();
                     JsonObject jsonObject6 = new JsonObject();
                     JsonObject jsonObject7 = new JsonObject();
                     jsonObject7.addProperty(
                        "text",
                        "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown.\n"
                           + string47
                     );
                     jsonArray2.add(jsonObject7);
                     if (fileArray3 != null) {
                        for (File file5 : fileArray3) {
                           if (file5.length() > 8388608L) {
                              throw new Model.Failure("фото понад 8 МіБ");
                           }

                           JsonObject jsonObject8 = new JsonObject();
                           JsonObject jsonObject9 = new JsonObject();
                           jsonObject8.addProperty("mimeType", file5.getName().toLowerCase(Locale.ROOT).endsWith(".png") ? "image/png" : "image/jpeg");
                           jsonObject8.addProperty("data", Base64.getEncoder().encodeToString(Files.readAllBytes(file5.toPath())));
                           jsonObject9.add("inlineData", jsonObject8);
                           jsonArray2.add(jsonObject9);
                           jsonArray2.add(PhotoGuide.guide(file5));
                        }

                        JsonObject jsonObject10 = new JsonObject();
                        jsonObject10.addProperty("temperature", 0.2);
                        jsonObject10.addProperty("responseMimeType", "application/json");
                        jsonObject5.add("generationConfig", jsonObject10);
                     }

                     jsonObject6.add("parts", jsonArray2);
                     jsonArray.add(jsonObject6);
                     jsonObject5.add("contents", jsonArray);
                  } else {
                     jsonObject5.addProperty("model", this.name);
                     jsonObject5.addProperty("stream", false);
                     if (flag27) {
                        jsonObject5.addProperty(
                           "system",
                           "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
                        );
                        jsonObject5.addProperty("max_tokens", 8192);
                     }

                     if (flag29) {
                        jsonObject5.addProperty("format", "json");
                     }

                     JsonArray jsonArray3 = new JsonArray();
                     if (!flag27) {
                        jsonArray3.add(
                           message(
                              "system",
                              "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown."
                           )
                        );
                     }

                     JsonObject jsonObject11 = message("user", string47);
                     if (fileArray3 != null) {
                        JsonArray jsonArray4 = new JsonArray();
                        JsonObject jsonObject12 = new JsonObject();
                        jsonObject12.addProperty("type", "text");
                        jsonObject12.addProperty("text", string47);
                        jsonArray4.add(jsonObject12);

                        for (File file6 : fileArray3) {
                           String name5 = file6.getName().toLowerCase(Locale.ROOT).endsWith(".png") ? "image/png" : "image/jpeg";
                           String encoder = Base64.getEncoder().encodeToString(Files.readAllBytes(file6.toPath()));
                           JsonObject jsonObject13 = new JsonObject();
                           JsonObject jsonObject14 = new JsonObject();
                           if (flag27) {
                              jsonObject13.addProperty("type", "image");
                              jsonObject14.addProperty("type", "base64");
                              jsonObject14.addProperty("media_type", name5);
                              jsonObject14.addProperty("data", encoder);
                              jsonObject13.add("source", jsonObject14);
                           } else {
                              jsonObject13.addProperty("type", "image_url");
                              jsonObject14.addProperty("url", "data:" + name5 + ";base64," + encoder);
                              jsonObject13.add("image_url", jsonObject14);
                           }

                           jsonArray4.add(jsonObject13);
                           String asString4 = PhotoGuide.guide(file6).getAsJsonObject("inlineData").get("data").getAsString();
                           JsonObject jsonObject15 = new JsonObject();
                           JsonObject jsonObject16 = new JsonObject();
                           if (flag27) {
                              jsonObject15.addProperty("type", "image");
                              jsonObject16.addProperty("type", "base64");
                              jsonObject16.addProperty("media_type", "image/jpeg");
                              jsonObject16.addProperty("data", asString4);
                              jsonObject15.add("source", jsonObject16);
                           } else {
                              jsonObject15.addProperty("type", "image_url");
                              jsonObject16.addProperty("url", "data:image/jpeg;base64," + asString4);
                              jsonObject15.add("image_url", jsonObject16);
                           }

                           jsonArray4.add(jsonObject15);
                        }

                        jsonObject11.add("content", jsonArray4);
                     }

                     jsonArray3.add(jsonObject11);
                     jsonObject5.add("messages", jsonArray3);
                  }

                  JsonObject jsonObject17;
                  try {
                     jsonObject17 = this.post(jsonObject5);
                  } catch (Model.Failure failure5) {
                     Model.Failure failure6 = failure5;
                     if (failure5.status != 503
                           && (this.provider.mayBill() || failure5.status != 502 && failure5.status != 504)
                           && (failure5.status != 429 || failure5.retryAfter < 0)
                        || failure5.retryAfter > 3) {
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, failure5);
                        throw failure5;
                     }

                     try {
                        Thread.sleep(failure6.retryAfter >= 0 ? Math.max(500, failure6.retryAfter * 1000) : 800L);
                     } catch (InterruptedException interruptedException2) {
                        Thread.currentThread().interrupt();
                        throw new Model.Failure("перервано");
                     }

                     try {
                        jsonObject17 = this.post(jsonObject5);
                        this.notice = failure6.getMessage() + " · повтор успішний";
                     } catch (Model.Failure failure7) {
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, failure5);
                        AiQuota.cooldown(this.cooldownKey, this.quotaCooldown, failure7);
                        throw new Model.Failure(failure7.getMessage() + " (повтор не допоміг)", failure7.status, failure7.retryAfter);
                     }
                  }

                  return extractResponse(provider, jsonObject17);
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

   private static JsonObject message(String string47, String string48) {
      JsonObject jsonObject5 = new JsonObject();
      jsonObject5.addProperty("role", string47);
      jsonObject5.addProperty("content", string48);
      return jsonObject5;
   }

   private static int stricter(int value159, int value160) {
      return value159 <= 0 ? Math.max(0, value160) : (value160 <= 0 ? value159 : Math.min(value159, value160));
   }

   static int retryAfter(String string47) {
      if (string47 == null) {
         return -1;
      } else {
         string47 = string47.trim();

         try {
            if (string47.matches("[0-9]{1,10}")) {
               return (int)Math.min(2147483647L, Long.parseLong(string47));
            } else {
               long value159 = ZonedDateTime.parse(string47, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond() - System.currentTimeMillis() / 1000L;
               return (int)Math.max(0L, Math.min(2147483647L, value159));
            }
         } catch (RuntimeException runtimeException3) {
            return -1;
         }
      }
   }

   private JsonObject post(JsonObject jsonObject5) throws IOException {
      if (this.provider == AiProvider.GEMINI) {
         GeminiRoute.Reply reply2 = GeminiRoute.call(this.name, this.key, jsonObject5, this.connectTimeout, this.readTimeout, this.quotaRequests, this.quotaUnits);
         this.ansGeminiResolved = reply2.model;
         return reply2.json;
      } else {
         URL uRL = new URL(this.endpoint.trim());
         if (uRL.getHost().isEmpty() || uRL.getUserInfo()!=null || uRL.getRef()!=null ||
             !("https".equals(uRL.getProtocol()) || "http".equals(uRL.getProtocol()))) {
            throw new Model.Failure("Некоректна адреса API. Перевірте URL провайдера.");
         }
         if (key.indexOf('\r') >= 0 || key.indexOf('\n') >= 0) throw new Model.Failure("Приберіть переноси рядка з ключа API");
         boolean host2 = Arrays.asList("localhost", "127.0.0.1", "[::1]").contains(uRL.getHost().toLowerCase(Locale.ROOT));
         if ((this.provider == AiProvider.OLLAMA || this.provider == AiProvider.LM || this.provider == AiProvider.CPP) && !host2) {
            throw new Model.Failure("локальний провайдер дозволяє лише loopback");
         } else if (this.provider == AiProvider.CUSTOM && !host2 && !this.allowBillable) {
            throw new Model.Failure("дозволь зовнішній API з можливою оплатою");
         } else if (uRL.getUserInfo() != null) {
            throw new Model.Failure("облікові дані не допускаються в URL");
         } else if ("https".equals(uRL.getProtocol()) || host2 && "http".equals(uRL.getProtocol())) {
            byte[] bytes4 = jsonObject5.toString().getBytes(StandardCharsets.UTF_8);
            if (!host2) {
               AiQuota.reserve(
                  stricter(this.quotaRequests, StudioConfig.aiQuotaDailyRequests),
                  stricter(this.quotaUnits, StudioConfig.aiQuotaDailyInputUnits),
                  (bytes4.length + 2L) / 3L
               );
            }

            HttpURLConnection httpURLConnection3 = (HttpURLConnection)uRL.openConnection();

            JsonObject jsonObject6;
            try {
               httpURLConnection3.setInstanceFollowRedirects(false);
               httpURLConnection3.setRequestMethod("POST"); httpURLConnection3.setRequestProperty("Accept","application/json");
               httpURLConnection3.setConnectTimeout(this.connectTimeout);
               httpURLConnection3.setReadTimeout(this.readTimeout);
               httpURLConnection3.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
               if (this.provider == AiProvider.GEMINI) {
                  httpURLConnection3.setRequestProperty("x-goog-api-key", this.key);
               } else if (this.provider == AiProvider.CLAUDE) {
                  httpURLConnection3.setRequestProperty("x-api-key", this.key);
                  httpURLConnection3.setRequestProperty("anthropic-version", "2023-06-01");
               } else if (!this.key.isEmpty()) {
                  httpURLConnection3.setRequestProperty("Authorization", "Bearer " + this.key);
               }

               httpURLConnection3.setDoOutput(true);
               OutputStream outputStream2 = httpURLConnection3.getOutputStream();

               try {
                  outputStream2.write(bytes4);
               } catch (Throwable throwable5) {
                  if (outputStream2 != null) {
                     try {
                        outputStream2.close();
                     } catch (Throwable throwable6) {
                        throwable5.addSuppressed(throwable6);
                     }
                  }

                  throw throwable5;
               }

               if (outputStream2 != null) {
                  outputStream2.close();
               }

               int responseCode2 = httpURLConnection3.getResponseCode();
               if (responseCode2 < 200 || responseCode2 >= 300) {
                  String headerField2 = httpURLConnection3.getHeaderField("Retry-After");
                  String string47 = responseCode2 == 429
                     ? "ліміт запитів або квоти" + (headerField2 != null && headerField2.matches("[0-9]{1,8}") ? ", повтори через " + headerField2 + " с" : ", спробуй пізніше")
                     : (
                        responseCode2 != 401 && responseCode2 != 403
                           ? (
                              responseCode2 == 402
                                 ? "перевір баланс"
                                 : (
                                    responseCode2 == 404
                                       ? "перевір адресу та модель"
                                       : (responseCode2 == 413 ? "скороть запит" : (responseCode2 >= 500 ? "збій сервісу" : "запит відхилено"))
                                 )
                           )
                           : "перевір ключ і права доступу"
                     );
                  int value159 = retryAfter(headerField2);
                  if (responseCode2 == 429 && value159 >= 0) {
                     string47 = "ліміт запитів або квоти, повтори через " + value159 + " с";
                  }

                  if (responseCode2 == 503) {
                     string47 = "сервіс або модель тимчасово недоступні" + (value159 >= 0 ? ", повтор через " + value159 + " с" : "");
                  }

                  throw new Model.Failure("HTTP " + responseCode2 + " · " + string47, responseCode2, value159);
               }

               StringBuilder stringBuilder5 = new StringBuilder();
               InputStreamReader inputStream3 = new InputStreamReader(httpURLConnection3.getInputStream(), StandardCharsets.UTF_8);

               try {
                  char[] charArray3 = new char[4096];

                  int value160;
                  while ((value160 = inputStream3.read(charArray3)) != -1) {
                     if (stringBuilder5.length() + value160 > 1048576) {
                        throw new Model.Failure("завелика відповідь");
                     }

                     stringBuilder5.append(charArray3, 0, value160);
                  }
               } catch (Throwable throwable7) {
                  try {
                     inputStream3.close();
                  } catch (Throwable throwable8) {
                     throwable7.addSuppressed(throwable8);
                  }

                  throw throwable7;
               }

               inputStream3.close();
               try {
                  jsonObject6 = new JsonParser().parse(stringBuilder5.toString()).getAsJsonObject();
               } catch (RuntimeException invalid) {
                  throw new Model.Failure(provider + ": відповідь не є JSON-об’єктом. Перевірте endpoint і модель.");
               }
               if (jsonObject6.has("error") && !jsonObject6.get("error").isJsonNull())
                  throw new Model.Failure(provider + ": API повернув помилку. Перевірте модель, ключ і квоту.");
            } finally {
               httpURLConnection3.disconnect();
            }

            return jsonObject6;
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

      Failure(String string47) {
         this(string47, 0, -1);
      }

      Failure(String string47, int value159, int value160) {
         super(string47);
         this.status = value159;
         this.retryAfter = value160;
      }
   }
}


