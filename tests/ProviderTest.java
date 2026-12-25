package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.StudioDocument;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import net.minecraft.launchwrapper.LaunchClassLoader;

/** The AI router against a small fake service: falls over, rests dead models, stops, counts, and never tells a key. */
public class ProviderTest {
   private static final String KEY = "sk-secret-123456";
   static final String HOUSE = "{\"name\":\"House\",\"size\":[9,8,9],\"palette\":{\"w\":\"minecraft:planks:1\",\"s\":\"minecraft:stonebrick\",\"x\":\"minecraft:copper_block\",\"g\":\"minecraft:glass\"},\"ops\":["
      + "{\"op\":\"box\",\"from\":[0,0,0],\"to\":[8,0,8],\"block\":\"s\"},{\"op\":\"walls\",\"from\":[0,1,0],\"to\":[8,4,8],\"block\":\"w\"},{\"op\":\"box\",\"from\":[3,2,0],\"to\":[5,3,0],\"block\":\"g\"},"
      + "{\"op\":\"roof_gable\",\"from\":[0,5,0],\"to\":[8,5,8],\"block\":\"x\"},{\"op\":\"teleport\",\"block\":\"w\"}]}";

   // Forge's registries only work when loaded by LaunchClassLoader.
   public static void main(String[] args) throws Exception {
      String[] path = System.getProperty("java.class.path").split(File.pathSeparator);
      URL[] urls = new URL[path.length];
      for (int i = 0; i < path.length; i++) urls[i] = new File(path[i]).toURI().toURL();
      LaunchClassLoader loader = new LaunchClassLoader(urls);
      Thread.currentThread().setContextClassLoader(loader);
      loader.loadClass("com.ans.aistudio.ai.ProviderTest").getMethod("run", String[].class).invoke(null, (Object)args);
      System.exit(0);
   }

   public static void run(String[] args) throws Exception {
      cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new File("."), new ArrayList<String>());
      net.minecraft.init.Bootstrap.func_151354_b();
      File folder = Files.createTempDirectory("ans-quota").toFile();
      AiQuota.configure(new File(folder, "ans.cfg"));

      // Blocks: a newer block is swapped, an unknown operation is skipped, the rest is built.
      DslCompiler compiler = new DslCompiler();
      StudioDocument house = compiler.build("Here you go:\n```json\n" + HOUSE + "\n```", null);
      check(house.getBlock(0, 1, 0).getSpec().equals("minecraft:planks:1"), "walls " + house.getBlock(0, 1, 0).getSpec());
      check(compiler.replaced.size() == 1 && compiler.skipped == 1, "sanitizer " + compiler.notes());
      check(new DslCompiler().build(HOUSE.substring(0, HOUSE.length() - 60), null) != null, "cut answer is saved");
      for (String bad : new String[]{"", "sorry", "{}", "{\"size\":[9999999,9999999,9999999],\"ops\":[]}", "[[[[[["}) {
         try {
            new DslCompiler().build(bad, null);
            throw new AssertionError("accepted " + bad);
         } catch (RuntimeException expected) {
            // The router asks again.
         }
      }

      List<String> asked = new CopyOnWriteArrayList<>();
      HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      server.setExecutor(Executors.newCachedThreadPool());
      server.createContext("/v1/models", exchange -> answer(exchange, 200, "{\"data\":[{\"id\":\"a-limit\"},{\"id\":\"b-broken\"},{\"id\":\"c-chatty\"},{\"id\":\"d-good\"}]}"));
      server.createContext("/v1/chat/completions", exchange -> {
         ByteArrayOutputStream in = new ByteArrayOutputStream();
         InputStream stream = exchange.getRequestBody();
         for (int b; (b = stream.read()) >= 0;) in.write(b);
         String body = new String(in.toByteArray(), StandardCharsets.UTF_8);
         String model = new com.google.gson.JsonParser().parse(body).getAsJsonObject().get("model").getAsString();
         asked.add(model);
         check(("Bearer " + KEY).equals(exchange.getRequestHeaders().getFirst("Authorization")), "key header");
         if (model.startsWith("a")) {
            exchange.getResponseHeaders().add("Retry-After", "120");
            answer(exchange, 429, "{\"error\":{\"message\":\"limit for " + KEY + "\"}}");
         } else if (model.startsWith("b")) {
            answer(exchange, 503, "<html>" + KEY);
         } else if (model.startsWith("slow")) {
            try {
               Thread.sleep(8000);
            } catch (InterruptedException exception) {
               return;
            }
            answer(exchange, 200, "{}");
         } else {
            com.google.gson.JsonObject message = new com.google.gson.JsonObject();
            message.addProperty("content", model.startsWith("c") ? "I can not do that" : HOUSE);
            answer(exchange, 200, "{\"choices\":[{\"message\":" + message + ",\"finish_reason\":\"stop\"}],\"usage\":{\"prompt_tokens\":100,\"completion_tokens\":50}}");
         }
      });
      server.start();
      try {
         AiProvider own = AiProvider.CUSTOM;
         own.url = "http://localhost:" + server.getAddress().getPort() + "/v1/";
         own.key = KEY;
         List<String> said = new CopyOnWriteArrayList<>();
         AiService.Progress progress = new AiService.Progress() {
            @Override
            public void say(String line) {
               said.add(line);
            }

            @Override
            public void now(String state) {
            }
         };
         AiResult result = AiService.run(new AiService.Request("house", "", null, null, null), own, progress, new AiHttp.Cancel());
         check(result.document != null && result.source.endsWith("d-good"), "falls over to the good model: " + result.message + said);
         check(asked.contains("a-limit") && asked.contains("b-broken") && asked.contains("c-chatty"), "order " + asked);
         check(ModelStatus.badge(own, "a-limit") == ModelStatus.LIMIT && ModelStatus.badge(own, "b-broken") == ModelStatus.DOWN && ModelStatus.badge(own, "d-good") == ModelStatus.OK, "badges");
         check(said.toString().contains("пауза 2 хв"), "says the pause " + said);
         asked.clear();
         result = AiService.run(new AiService.Request("house", "", house, null, null), own, progress, new AiHttp.Cancel());
         check(!asked.contains("a-limit") && !asked.contains("b-broken"), "resting models are left alone " + asked);
         check(AiQuota.keys().contains(" ток."), "counts");

         ModelStatus.forget(own);
         StudioConfig.aiDailyRequests = 1;
         asked.clear();
         result = AiService.run(new AiService.Request("house", "", null, null, null), own, progress, new AiHttp.Cancel());
         check(result.document == null && asked.isEmpty(), "daily cap " + result.message + asked);
         StudioConfig.aiDailyRequests = 0;

         ModelStatus.forget(own);
         own.model = "slow";
         AiHttp.Cancel cancel = new AiHttp.Cancel();
         new Thread(() -> {
            try {
               Thread.sleep(700);
            } catch (InterruptedException exception) {
               return;
            }
            cancel.stop();
         }).start();
         long start = System.currentTimeMillis();
         result = AiService.run(new AiService.Request("house", "", null, null, null), own, progress, cancel);
         check(result.document == null && System.currentTimeMillis() - start < 4000, "stop");
         check(ModelStatus.badge(own, "slow") != ModelStatus.DOWN, "stop is not a failure");
         check(!said.toString().contains(KEY) && !result.message.contains(KEY), "key in a message");

         own.url = "http://example.com/v1";
         check(!own.ready() || AiService.run(new AiService.Request("house", "", null, null, null), own, progress, new AiHttp.Cancel()).document == null, "key over plain http");
      } finally {
         server.stop(0);
      }
      java.awt.image.BufferedImage picture = new java.awt.image.BufferedImage(480, 320, java.awt.image.BufferedImage.TYPE_INT_RGB);
      for (int x = 100; x < 200; x++) for (int y = 100; y < 320; y++) picture.setRGB(x, y, 0xC02020);
      File png = File.createTempFile("mosaic", ".png");
      javax.imageio.ImageIO.write(picture, "png", png);
      String mosaic = PhotoGuide.mosaic(png);
      png.delete();
      String[] rows = mosaic.split("\n");
      check(mosaic.contains("48x32") && mosaic.contains("A=#000000 B=#c02020") && rows[rows.length - 1].matches("A{10}B{10}A{28}"), "mosaic: " + mosaic);
      System.out.println("AI router OK");
      for (String file : args) {
         DslCompiler each = new DslCompiler();
         try {
            StudioDocument doc = each.build(new String(Files.readAllBytes(new File(file).toPath()), StandardCharsets.UTF_8), null);
            System.out.println(new File(file).getName() + ": " + AiService.summary(doc) + " | " + each.notes() + " | weak: " + each.weakness(doc, null));
         } catch (RuntimeException exception) {
            System.out.println(new File(file).getName() + ": " + exception);
         }
      }
   }

   private static void answer(com.sun.net.httpserver.HttpExchange exchange, int status, String text) throws java.io.IOException {
      byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(status, bytes.length);
      exchange.getResponseBody().write(bytes);
      exchange.close();
   }

   private static void check(boolean ok, String what) {
      if (!ok) throw new AssertionError(what);
   }
}
