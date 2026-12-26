package com.ans.aistudio.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.SSLException;

/** Talks to one provider. Nothing here may put a key or a response body into an error text. */
final class AiHttp {
   private static final int LIMIT = 1 << 20;
   private static final int LIST_LIMIT = 6 << 20;

   private AiHttp() {
   }

   /** What went wrong, sorted by what the router should do about it. */
   enum Trouble {
      KEY, LIMIT, DOWN, MODEL, ANSWER, STOPPED
   }

   static final class Failure extends IOException {
      final Trouble trouble;
      final int retryAfter;

      Failure(Trouble trouble, String message) {
         this(trouble, message, 0);
      }

      Failure(Trouble trouble, String message, int retryAfter) {
         super(message);
         this.trouble = trouble;
         this.retryAfter = retryAfter;
      }
   }

   /** Lets the Stop button break a request that is waiting for an answer. */
   static final class Cancel {
      private volatile boolean stopped;
      private volatile HttpURLConnection live;

      boolean stopped() {
         return stopped;
      }

      void stop() {
         stopped = true;
         HttpURLConnection connection = live;
         if (connection != null) {
            // Closing a TLS socket can block, and Stop is pressed on the game's main thread.
            Thread thread = new Thread(connection::disconnect, "ANS AI stop");
            thread.setDaemon(true);
            thread.start();
         }
      }

      void check() throws Failure {
         if (stopped) throw new Failure(Trouble.STOPPED, "зупинено");
      }
   }

   static final class Answer {
      final String text;
      final int in;
      final int out;
      final boolean cut;

      Answer(String text, int in, int out, boolean cut) {
         this.text = text;
         this.in = in;
         this.out = out;
         this.cut = cut;
      }
   }

   static final class ModelInfo {
      final String id;
      final boolean sees;
      final boolean free;
      final long created;

      ModelInfo(String id, boolean sees, boolean free, long created) {
         this.id = id;
         this.sees = sees;
         this.free = free;
         this.created = created;
      }
   }

   static URL endpoint(String address, boolean localOnly) throws Failure {
      try {
         URI uri = new URI(address);
         String host = uri.getHost();
         boolean local = host != null && (host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1") || host.equals("[::1]"));
         if (host == null || uri.getUserInfo() != null || uri.getFragment() != null
            || !("https".equalsIgnoreCase(uri.getScheme()) || local && "http".equalsIgnoreCase(uri.getScheme())) || localOnly && !local) {
            throw new IllegalArgumentException();
         }
         return uri.toURL();
      } catch (Exception exception) {
         throw new Failure(Trouble.MODEL, localOnly ? "адреса має вести на цей ПК (localhost)" : "адреса має починатися з https:// (http лише для localhost)");
      }
   }

   static Answer chat(AiProvider provider, String model, String system, String user, List<String> jpegs, int maxTokens, int timeoutMs, Cancel cancel) throws IOException {
      AiQuota.reserve(provider);
      Answer answer = read(provider, call(provider, provider.chatUrl(), body(provider, model, system, user, jpegs, maxTokens), timeoutMs, LIMIT, cancel));
      AiQuota.spent(provider, answer.in, answer.out);
      return answer;
   }

   static JsonObject body(AiProvider provider, String model, String system, String user, List<String> jpegs, int maxTokens) {
      boolean claude = provider == AiProvider.CLAUDE;
      JsonObject body = new JsonObject();
      body.addProperty("model", model);
      JsonArray messages = new JsonArray();
      if (claude) {
         body.addProperty("system", system);
      } else {
         body.addProperty("stream", false);
         messages.add(message("system", system));
      }
      JsonObject question = message("user", user);
      if (jpegs != null && !jpegs.isEmpty()) {
         JsonArray content = new JsonArray();
         for (String data : jpegs) {
            JsonObject part = new JsonObject();
            JsonObject source = new JsonObject();
            if (claude) {
               source.addProperty("type", "base64");
               source.addProperty("media_type", "image/jpeg");
               source.addProperty("data", data);
               part.addProperty("type", "image");
               part.add("source", source);
            } else {
               source.addProperty("url", "data:image/jpeg;base64," + data);
               part.addProperty("type", "image_url");
               part.add("image_url", source);
            }
            content.add(part);
         }
         JsonObject text = new JsonObject();
         text.addProperty("type", "text");
         text.addProperty("text", user);
         content.add(text);
         question.add("content", content);
      }
      messages.add(question);
      body.add("messages", messages);
      if (provider == AiProvider.OPENAI) {
         body.addProperty("max_completion_tokens", maxTokens);
      } else if (claude || provider == AiProvider.OPENROUTER || provider == AiProvider.CLOUDFLARE) {
         // The others use the model's own maximum when the field is missing, and some reject a value above it.
         body.addProperty("max_tokens", provider == AiProvider.CLOUDFLARE ? Math.min(maxTokens, 8000) : maxTokens);
      } else if (provider == AiProvider.DEEPSEEK) {
         body.addProperty("max_tokens", Math.min(maxTokens, 8000));
      }
      return body;
   }

   private static JsonObject message(String role, String text) {
      JsonObject message = new JsonObject();
      message.addProperty("role", role);
      message.addProperty("content", text);
      return message;
   }

   static Answer read(AiProvider provider, JsonElement json) throws Failure {
      try {
         JsonObject root = json.getAsJsonObject();
         if (root.has("error") && !root.get("error").isJsonNull()) throw refusal(502, root.toString(), null);
         JsonObject usage = root.has("usage") && root.get("usage").isJsonObject() ? root.getAsJsonObject("usage") : new JsonObject();
         StringBuilder text = new StringBuilder();
         String end;
         if (provider == AiProvider.CLAUDE) {
            end = string(root, "stop_reason");
            for (JsonElement part : root.getAsJsonArray("content")) {
               if ("text".equals(string(part.getAsJsonObject(), "type"))) text.append(string(part.getAsJsonObject(), "text"));
            }
         } else {
            JsonObject choice = root.getAsJsonArray("choices").get(0).getAsJsonObject();
            end = string(choice, "finish_reason");
            JsonElement content = choice.getAsJsonObject("message").get("content");
            if (content != null && content.isJsonArray()) {
               for (JsonElement part : content.getAsJsonArray()) text.append(string(part.getAsJsonObject(), "text"));
            } else if (content != null && !content.isJsonNull()) {
               text.append(content.getAsString());
            }
         }
         if (end.equals("refusal") || end.equals("content_filter")) throw new Failure(Trouble.ANSWER, "модель відмовилась відповідати");
         boolean cut = end.equals("max_tokens") || end.equals("length");
         if (text.toString().trim().isEmpty()) throw new Failure(Trouble.ANSWER, cut ? "не вистачило довжини відповіді" : "порожня відповідь");
         return new Answer(text.toString(), number(usage, "input_tokens", "prompt_tokens"), number(usage, "output_tokens", "completion_tokens"), cut);
      } catch (RuntimeException exception) {
         throw new Failure(Trouble.ANSWER, "незрозуміла відповідь сервера");
      }
   }

   static List<ModelInfo> models(AiProvider provider, Cancel cancel) throws IOException {
      List<ModelInfo> result = new ArrayList<>();
      if (provider == AiProvider.POLLINATIONS || provider == AiProvider.LLM7) {
         // Both answer anonymous requests under a single model name.
         result.add(new ModelInfo(provider.prefer[0], false, true, 0));
         return result;
      }
      String address = provider == AiProvider.CLOUDFLARE
         ? provider.base().replaceAll("/v1$", "") + "/models/search?per_page=100&task=Text%20Generation"
         : provider.base() + "/models" + (provider == AiProvider.CLAUDE ? "?limit=100" : "");
      try {
         JsonElement json = call(provider, address, null, 15000, LIST_LIMIT, cancel);
         JsonArray list = json.isJsonArray() ? json.getAsJsonArray() : json.getAsJsonObject().getAsJsonArray(provider == AiProvider.CLOUDFLARE ? "result" : "data");
         for (JsonElement element : list) {
            JsonObject item = element.getAsJsonObject();
            String id = string(item, provider == AiProvider.CLOUDFLARE ? "name" : "id").replaceFirst("^models/", "");
            if (id.isEmpty() || id.length() > 160 || !id.matches("[\\w@./:+-]+")) continue;
            boolean free = id.endsWith(":free") || id.equals("openrouter/free") || provider.kind == AiProvider.Kind.LOCAL
               || item.has("isFree") && item.get("isFree").getAsBoolean();
            if (provider == AiProvider.KILO && !free) continue;
            String modes = item.has("architecture") && item.get("architecture").isJsonObject() ? string(item.getAsJsonObject("architecture"), "input_modalities") : "";
            String output = item.has("architecture") && item.get("architecture").isJsonObject() ? string(item.getAsJsonObject("architecture"), "output_modalities") : "";
            if (!output.isEmpty() && !output.contains("text") || !chats(id)) continue;
            result.add(new ModelInfo(id, modes.isEmpty() ? sees(provider, id) : modes.contains("image"), free, item.has("created") ? created(item) : 0));
         }
      } catch (RuntimeException exception) {
         throw new Failure(Trouble.ANSWER, "незрозумілий список моделей");
      }
      return result;
   }

   private static long created(JsonObject item) {
      try {
         return item.get("created").getAsLong();
      } catch (RuntimeException exception) {
         return 0;
      }
   }

   static boolean chats(String id) {
      return !id.toLowerCase(java.util.Locale.ROOT).matches(".*(embed|rerank|whisper|tts|audio|speech|transcri|moderation|guard|safety|ocr|realtime|dall-e|gpt-image|-image|sora|veo-|imagen|lyria|-live|robotics|computer-use|search-preview|bge-|instruct-0914|babbage|davinci).*");
   }

   static boolean sees(AiProvider provider, String id) {
      return provider == AiProvider.CLAUDE || provider == AiProvider.GEMINI || provider == AiProvider.OPENAI
         || id.toLowerCase(java.util.Locale.ROOT).matches(".*(vision|[-/.]vl|vl[-:.]|gemma-?[3-9]|pixtral|llava|llama-?4|omni|minicpm-v|mistral-(small|medium|large)).*");
   }

   static JsonElement call(AiProvider provider, String address, JsonObject body, int timeoutMs, int limit, Cancel cancel) throws IOException {
      cancel.check();
      if (provider.key.indexOf('\r') >= 0 || provider.key.indexOf('\n') >= 0) throw new Failure(Trouble.KEY, "ключ містить зайвий перенос рядка");
      long deadline = System.nanoTime() + timeoutMs * 1000000L;
      HttpURLConnection connection = (HttpURLConnection)endpoint(address, provider.kind == AiProvider.Kind.LOCAL && provider != AiProvider.CUSTOM).openConnection();
      cancel.live = connection;
      try {
         connection.setInstanceFollowRedirects(false);
         connection.setConnectTimeout(provider.kind == AiProvider.Kind.LOCAL ? 1500 : 8000);
         connection.setReadTimeout(timeoutMs);
         connection.setRequestProperty("Accept", "application/json");
         connection.setRequestProperty("User-Agent", "Minecraft-Mod/1.0");
         if (provider == AiProvider.CLAUDE) {
            connection.setRequestProperty("anthropic-version", "2023-06-01");
            connection.setRequestProperty("x-api-key", provider.key);
         } else if (!provider.key.isEmpty()) {
            connection.setRequestProperty("Authorization", "Bearer " + provider.key);
         }
         if (body != null) {
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            connection.getOutputStream().write(bytes);
         }
         int status = connection.getResponseCode();
         if (status / 100 != 2) {
            throw refusal(status, slurp(connection.getErrorStream(), 65536, deadline, cancel, false), connection.getHeaderField("Retry-After"));
         }
         return new JsonParser().parse(slurp(connection.getInputStream(), limit, deadline, cancel, true));
      } catch (Failure failure) {
         throw failure;
      } catch (SocketTimeoutException exception) {
         cancel.check();
         throw new Failure(Trouble.DOWN, "не відповіла вчасно");
      } catch (SSLException exception) {
         cancel.check();
         throw new Failure(Trouble.DOWN, "захищене з’єднання не вдалося");
      } catch (IOException exception) {
         cancel.check();
         throw new Failure(Trouble.DOWN, provider.kind == AiProvider.Kind.LOCAL ? "сервер не запущено" : "немає зв’язку");
      } catch (RuntimeException exception) {
         cancel.check();
         throw new Failure(Trouble.ANSWER, "незрозуміла відповідь сервера");
      } finally {
         cancel.live = null;
         connection.disconnect();
      }
   }

   private static String slurp(InputStream stream, int limit, long deadline, Cancel cancel, boolean strict) throws IOException {
      if (stream == null) return "";
      try (InputStream in = stream) {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buffer = new byte[8192];
         for (int n; (n = in.read(buffer)) >= 0; ) {
            cancel.check();
            // Some gateways keep the line alive with spaces, so the read timeout alone never fires.
            if (System.nanoTime() > deadline) throw new SocketTimeoutException();
            if (out.size() + n > limit) {
               if (strict) throw new Failure(Trouble.ANSWER, "завелика відповідь");
               break;
            }
            out.write(buffer, 0, n);
         }
         return new String(out.toByteArray(), StandardCharsets.UTF_8);
      }
   }

   /** The body only helps to sort the error; its text never leaves this method. */
   static Failure refusal(int status, String body, String retryHeader) {
      String text = body == null ? "" : body.toLowerCase(java.util.Locale.ROOT);
      int wait = retryAfter(retryHeader);
      java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("retry_?after\"?\\s*:\\s*\"?(\\d{1,6})").matcher(text);
      if (wait == 0 && matcher.find()) wait = Integer.parseInt(matcher.group(1));
      java.util.regex.Matcher code = java.util.regex.Pattern.compile("\"(?:code|status)\"\\s*:\\s*(4\\d\\d|5\\d\\d)").matcher(text);
      if (status == 502 && code.find()) status = Integer.parseInt(code.group(1));
      if (status == 402 || text.contains("credit balance") || text.contains("insufficient_quota") || text.contains("insufficient balance")) {
         return new Failure(Trouble.LIMIT, "закінчився баланс або безкоштовний ліміт", Math.max(wait, 3600));
      }
      if (status == 401 || status == 403 || text.contains("api key not valid") || text.contains("invalid api key")) return new Failure(Trouble.KEY, "ключ не прийнято");
      if (status == 429) return new Failure(Trouble.LIMIT, "ліміт запитів", wait);
      if (status == 408 || status >= 500) return new Failure(Trouble.DOWN, "сервер перевантажений (HTTP " + status + ")", wait);
      if (status == 404) return new Failure(Trouble.MODEL, "моделі немає (HTTP 404)");
      return new Failure(Trouble.MODEL, "запит відхилено (HTTP " + status + ")");
   }

   static int retryAfter(String header) {
      if (header == null) return 0;
      try {
         String text = header.trim();
         long seconds = text.matches("\\d+") ? Long.parseLong(text)
            : Duration.between(ZonedDateTime.now(), ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME)).getSeconds();
         return (int)Math.max(0, Math.min(86400, seconds));
      } catch (RuntimeException exception) {
         return 0;
      }
   }

   private static String string(JsonObject object, String name) {
      JsonElement value = object.get(name);
      return value == null || value.isJsonNull() ? "" : value.isJsonPrimitive() ? value.getAsString() : value.toString();
   }

   private static int number(JsonObject object, String... names) {
      for (String name : names) if (object.has(name) && object.get(name).isJsonPrimitive()) return Math.max(0, object.get(name).getAsInt());
      return 0;
   }
}
