package com.ans.aistudio.ai;

import com.ans.aistudio.AnsAiStudio;
import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiHttp.Cancel;
import com.ans.aistudio.core.Recovery;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioPersistence;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;

/**
 * The AI chat and its builds. Lives outside the screen, so a request goes on while the player walks around.
 * Everything except the job's own thread runs on the game's main thread.
 */
public final class AiSession {
   public static final int INFO = 0, GOOD = 1, BAD = 2;
   private static final int KEEP = 12;

   public static final List<Line> chat = new ArrayList<>();
   public static final List<Variant> variants = new ArrayList<>();
   /** The variant on screen, -1 when there is none. */
   public static int index = -1;
   /** What is typed but not sent yet; survives closing the screen and a crash. */
   public static String typed = "";
   public static File[] photos;
   /** Grows with every change, so an open screen knows when to rebuild. */
   public static int changes;
   private static boolean opened;
   private static boolean draft;
   private static String savedText = "";
   private static volatile Job job;

   private AiSession() {
   }

   public static final class Line {
      public final boolean user;
      public final String text;
      public final int kind;

      Line(boolean user, String text, int kind) {
         this.user = user;
         this.text = text;
         this.kind = kind;
      }
   }

   public static final class Variant {
      public final StudioDocument doc;
      /** What it looked like before this step, null for the very first build. */
      public final StudioDocument before;
      public final String prompt;
      public final String source;
      final boolean edit;
      final File[] photos;

      Variant(StudioDocument doc, StudioDocument before, String prompt, String source, boolean edit, File[] photos) {
         this.doc = doc;
         this.before = before;
         this.prompt = prompt;
         this.source = source;
         this.edit = edit;
         this.photos = photos;
      }

      public boolean photos() {
         return photos != null;
      }
   }

   private static final class Job implements AiService.Progress {
      final Cancel cancel = new Cancel();
      final long start = System.currentTimeMillis();
      volatile String state = "Починаю";

      @Override
      public void say(String line) {
         main(() -> {
            if (job == this) add(line, INFO);
         });
      }

      @Override
      public void now(String text) {
         state = text;
      }
   }

   private static void main(Runnable task) {
      Minecraft.getMinecraft().func_152344_a(task);
   }

   private static Path folder() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio/ai_draft").toPath();
   }

   /** Loads the chat and looks for a draft once per game start. */
   public static void open() {
      if (opened) return;
      opened = true;
      for (StudioPersistence.SavedChatLine line : StudioPersistence.loadChat()) chat.add(new Line(line.isUser, line.text.replaceFirst("^Ти: ", ""), line.color == GOOD || line.color == BAD ? line.color : INFO));
      if (!StudioConfig.aiIntroShown) {
         StudioConfig.aiIntroShown = true;
         StudioConfig.sync(true);
         add("Привіт! Напиши внизу, що збудувати, і натисни Enter. Наприклад: «двоповерховий будинок з балконом 20×14×16».", INFO);
         add("«Гібрид» сам знаходить безкоштовну модель і перемикається, якщо вона не відповідає. Ключі не потрібні. Схема готова за 1–2 хвилини, меню можна закрити.", INFO);
         add("Готову схему крути мишкою, наближай коліщатком. Кнопкою «Доробити» зміни її словами. Сподобалась: збережи або відкрий у редакторі.", INFO);
         add("Безкоштовні сервіси можуть зберігати запити, тому не пиши особистого.", INFO);
      }
      draft = Recovery.files(folder()).length > 0;
      try {
         Path file = folder().resolve("typed.txt");
         if (Files.exists(file) && Files.size(file) < 20000) typed = savedText = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
      } catch (IOException exception) {
         AnsAiStudio.LOG.warn("AI draft text could not be read", exception);
      }
   }

   public static void add(String text, int kind) {
      push(new Line(false, text, kind));
   }

   private static void push(Line line) {
      chat.add(line);
      if (chat.size() > 200) chat.remove(0);
      changes++;
      List<StudioPersistence.SavedChatLine> save = new ArrayList<>();
      for (Line each : chat) save.add(new StudioPersistence.SavedChatLine(each.user, each.text, each.kind));
      StudioPersistence.saveChat(save);
   }

   public static void clearChat() {
      chat.clear();
      changes++;
      StudioPersistence.saveChat(new ArrayList<>());
   }

   /** Requests already sent, newest last, for the arrow keys and the prompt list. */
   public static List<String> history() {
      List<String> result = new ArrayList<>();
      for (Line line : chat) if (line.user) {
         String text = line.text.replaceFirst(" \\[фото: \\d+\\]$", "");
         result.remove(text);
         if (!text.isEmpty()) result.add(text);
      }
      return result;
   }

   public static boolean busy() {
      return job != null;
   }

   /** What the job is doing and for how long, for the line above the prompt. */
   public static String state() {
      Job now = job;
      return now == null ? "" : now.state + ", " + (System.currentTimeMillis() - now.start) / 1000 + " с";
   }

   public static Variant current() {
      return index >= 0 && index < variants.size() ? variants.get(index) : null;
   }

   /** @param base the build to change, null for a new one */
   public static void start(String prompt, String wishes, StudioDocument base, File[] pictures, boolean another) {
      String text = prompt.trim();
      if (job != null || text.isEmpty() && pictures == null) return;
      Variant shown = current();
      Job next = job = new Job();
      push(new Line(true, text + (pictures == null ? "" : " [фото: " + pictures.length + "]"), INFO));
      StudioDocument copy = base == null ? null : AiWorkshop.copy(base);
      AiService.Request request = new AiService.Request(text, wishes, copy, pictures, another && shown != null ? shown.source : null);
      AiProvider provider = StudioConfig.aiProvider;
      Thread thread = new Thread(() -> {
         AiResult result = AiService.run(request, provider, next, next.cancel);
         main(() -> finish(next, request, result));
      }, "ANS AI job");
      thread.setDaemon(true);
      thread.start();
   }

   /** The same request again; the variant on screen stays in the list. */
   public static void another(String wishes) {
      Variant shown = current();
      if (shown != null) start(shown.prompt, wishes, shown.edit ? shown.before : null, shown.photos, true);
   }

   public static void stop() {
      Job now = job;
      if (now == null) return;
      job = null;
      now.cancel.stop();
      add("Зупинено.", INFO);
   }

   private static void finish(Job done, AiService.Request request, AiResult result) {
      // A stopped job may still deliver its answer.
      if (job != done) return;
      job = null;
      if (result.document == null) {
         add(result.message, BAD);
      } else {
         accept(result, request.base != null ? request.base : current() == null ? null : current().doc, request.prompt, request.base != null, request.photos);
      }
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.currentScreen == null && minecraft.thePlayer != null && StudioConfig.chatWarnings) {
         minecraft.thePlayer.addChatMessage(new ChatComponentText("[ANS AI] " + (result.document == null ? result.message : "Схема «" + result.document.getName() + "» готова. Відкрий вкладку AI.")));
      }
   }

   /** Shows a build made elsewhere (for example by the offline tools) as the next variant. */
   public static void accept(AiResult result, StudioDocument before, String prompt, boolean edit, File[] pictures) {
      add(result.source + ": " + result.message, GOOD);
      variants.add(new Variant(result.document, before, prompt, result.source, edit, pictures));
      if (variants.size() > KEEP) variants.remove(0);
      index = variants.size() - 1;
      draft = false;
      changes++;
      Recovery.save(folder(), result.document);
   }

   public static void show(int position) {
      index = Math.max(0, Math.min(variants.size() - 1, position));
      changes++;
   }

   public static boolean hasDraft() {
      return draft && variants.isEmpty();
   }

   public static void restore() {
      draft = false;
      File[] files = Recovery.files(folder());
      for (int i = Math.min(files.length, 8) - 1; i >= 0; i--) {
         try {
            StudioDocument doc = Recovery.read(files[i]);
            StudioDocument before = variants.isEmpty() ? null : variants.get(variants.size() - 1).doc;
            List<String> sent = history();
            variants.add(new Variant(doc, before, sent.isEmpty() ? doc.getName() : sent.get(sent.size() - 1), "Чернетка", false, null));
         } catch (IOException | RuntimeException exception) {
            AnsAiStudio.LOG.warn("AI draft skipped: " + files[i].getName());
         }
      }
      index = variants.size() - 1;
      add(variants.isEmpty() ? "Чернетку не вдалося прочитати." : "Чернетку відновлено, варіантів: " + variants.size() + ".", variants.isEmpty() ? BAD : GOOD);
   }

   /** Called often; writes only when the text changed. */
   public static void keepTyped() {
      if (typed.equals(savedText)) return;
      savedText = typed;
      try {
         Files.createDirectories(folder());
         Files.write(folder().resolve("typed.txt"), typed.getBytes(StandardCharsets.UTF_8));
      } catch (IOException exception) {
         AnsAiStudio.LOG.warn("AI draft text could not be saved", exception);
      }
   }
}
