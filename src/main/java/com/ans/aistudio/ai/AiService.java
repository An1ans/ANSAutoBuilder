package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiHttp.Answer;
import com.ans.aistudio.ai.AiHttp.Cancel;
import com.ans.aistudio.ai.AiHttp.Failure;
import com.ans.aistudio.ai.AiHttp.Trouble;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.gui.WorkshopOfflineActions;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Turns one request into one build: picks a model, moves on when it fails, checks what came back. Runs on the caller's thread. */
public final class AiService {
   private static final int MAX_TOKENS = 16000;
   private static final long HYBRID_BUDGET = 360000L;
   private static final long PHOTO_BUDGET = 120000;

   private AiService() {
   }

   @FunctionalInterface
   public interface Callback {
      void onComplete(AiResult result);
   }

   interface Progress {
      void say(String line);

      void now(String state);
   }

   static final class Request {
      final String prompt;
      /** Style and personal wishes, kept apart so that offline templates only see the request. */
      final String wishes;
      final StudioDocument base;
      final File[] photos;
      /** Source of the previous variant when another one is wanted, otherwise null. */
      final String previous;

      Request(String prompt, String wishes, StudioDocument base, File[] photos, String previous) {
         this.prompt = prompt;
         this.wishes = wishes;
         this.base = base;
         this.photos = photos;
         this.previous = previous;
      }
   }

   static AiResult run(Request request, AiProvider chosen, Progress progress, Cancel cancel) {
      try {
         if (LocalGeometry.isCommand(request.prompt)) {
            AiResult shape = LocalGeometry.tryParse(request.prompt);
            return shape != null ? shape : new AiResult(null, "Без AI", "Не зрозумів команду. Приклад: " + LocalGeometry.HELP, "");
         }
         if (request.base != null) {
            AiResult exact = offlineEdit(request.base, request.prompt, true);
            if (exact != null) return exact;
         }
         if (chosen == AiProvider.OFFLINE_ONLY) return offline(request, "");

         boolean photo = request.photos != null && request.photos.length > 0;
         List<String> jpegs = null;
         if (photo) {
            progress.now("Готую фото");
            jpegs = PhotoGuide.encode(request.photos);
         }
         boolean hybrid = chosen == AiProvider.HYBRID_AUTO;
         long start = System.currentTimeMillis();
         AiResult weak = null;
         String last = "";
         int tried = 0;
         for (int round = 0; round < (photo ? 2 : 1); round++) {
            // Free models that see pictures are often all busy; then any model gets the photo as a colour mosaic.
            boolean mosaic = round == 1;
            if (mosaic) {
               jpegs = null;
               progress.say("Моделі, що бачать фото, зараз зайняті. Описую фото мозаїкою кольорів, схожість буде меншою.");
            }
            for (AiProvider provider : hybrid ? hybrid() : Arrays.asList(chosen)) {
               if (!provider.ready()) {
                  return new AiResult(null, provider.label, provider.needsKey() && provider.key.isEmpty()
                     ? "Для «" + provider.label + "» потрібен ключ. Додай його в провайдерах або вибери «Гібрид»: він працює без ключів." : "Перевір налаштування «" + provider.label + "» у провайдерах.", "");
               }
               List<String> models;
               try {
                  progress.now("Шукаю модель: " + provider.label);
                  models = ModelStatus.candidates(provider, photo && !mosaic, 4, cancel);
               } catch (Failure failure) {
                  if (failure.trouble == Trouble.STOPPED) throw failure;
                  ModelStatus.failed(provider, "*", failure);
                  last = provider.label + ": " + failure.getMessage();
                  // A computer without Ollama is normal, not news.
                  if (!hybrid || provider.kind != AiProvider.Kind.LOCAL) progress.say(last + ".");
                  continue;
               }
               if (request.previous != null && models.size() > 1 && models.remove(request.previous.replaceFirst("^.* · ", ""))) models.add(request.previous.replaceFirst("^.* · ", ""));
               if (models.isEmpty() && !hybrid) {
                  last = photo && provider.model.isEmpty() ? provider.label + ": немає доступної моделі, яка бачить фото" : ModelStatus.explain(provider, provider.model);
               }
               for (String model : models) {
                  if (hybrid && System.currentTimeMillis() - start > (photo && !mosaic ? PHOTO_BUDGET : HYBRID_BUDGET)) break;
                  tried++;
                  String source = provider.label + " · " + model;
                  try {
                     AiResult result = ask(request, provider, model, jpegs, progress, cancel);
                     ModelStatus.worked(provider, model);
                     if (!result.message.startsWith("!")) return result;
                     if (weak == null) weak = new AiResult(result.document, result.source, result.message.substring(1), result.rawJson);
                     progress.say(source + ": вийшло слабко, шукаю кращу модель.");
                  } catch (Failure failure) {
                     if (failure.trouble == Trouble.STOPPED) throw failure;
                     int minutes = ModelStatus.failed(provider, model, failure);
                     last = source + ": " + failure.getMessage();
                     progress.say(last + (minutes > 0 ? ", пауза " + minutes + " хв." : ".") + (hybrid ? " Перемикаюсь." : ""));
                     if (failure.trouble == Trouble.KEY) break;
                  }
               }
            }
            if (weak != null) return weak;
         }
         if (hybrid && !photo) return offline(request, tried == 0 ? "Усі безкоштовні моделі зараз на паузі або немає інтернету. " : "Жодна модель не впоралась. ");
         return new AiResult(null, chosen.label, photo && hybrid ? "Зараз жодна модель не впоралася з фото. Спробуй за кілька хвилин або додай безкоштовний ключ Gemini."
            : last + ". Спробуй ще раз або вибери «Гібрид».", "");
      } catch (Failure failure) {
         String text = failure.getMessage();
         return new AiResult(null, chosen.label, Character.toUpperCase(text.charAt(0)) + text.substring(1) + ".", "");
      } catch (IOException exception) {
         return new AiResult(null, chosen.label, "Не вдалося прочитати файл. Потрібен PNG або JPEG.", "");
      } catch (RuntimeException | StackOverflowError exception) {
         return new AiResult(null, chosen.label, "Не вдалося обробити запит.", "");
      }
   }

   /** Own keys first because they are the strongest, then what needs nothing, then this computer. */
   public static List<AiProvider> hybrid() {
      List<AiProvider> order = new ArrayList<>();
      for (AiProvider.Kind kind : new AiProvider.Kind[]{AiProvider.Kind.PAID, AiProvider.Kind.FREE_KEY, AiProvider.Kind.OPEN, AiProvider.Kind.LOCAL}) {
         for (AiProvider provider : AiProvider.values()) {
            if (provider.kind != kind || !provider.ready()) continue;
            boolean paid = kind == AiProvider.Kind.PAID || provider == AiProvider.OPENROUTER && !provider.model.isEmpty() && !provider.model.endsWith("free");
            if (!paid || StudioConfig.hybridPaid) order.add(provider);
         }
      }
      return order;
   }

   /** A message starting with "!" marks a poor result that is only shown when nothing better was found. */
   private static AiResult ask(Request request, AiProvider provider, String model, List<String> jpegs, Progress progress, Cancel cancel) throws IOException {
      boolean photo = request.photos != null && request.photos.length > 0;
      StringBuilder user = new StringBuilder();
      if (request.base != null) user.append(SchemePrompt.describe(request.base)).append("\nChange: ");
      else user.append(photo ? PhotoGuide.INSTRUCTIONS : "Request: ");
      user.append(request.prompt.isEmpty() ? "none" : request.prompt);
      if (photo && jpegs == null) user.append(PhotoGuide.mosaic(request.photos[0]));
      if (!request.wishes.isEmpty()) user.append("\nStyle and wishes, unless the request says otherwise: ").append(request.wishes);
      if (request.previous != null) user.append("\nMake a clearly different design than the obvious one: other proportions, roof and materials. Variation ").append(ThreadLocalRandom.current().nextInt(1000)).append('.');
      String system = SchemePrompt.system(request.base != null);
      int timeout = provider.kind == AiProvider.Kind.LOCAL ? 300000 : 150000;
      String source = provider.label + " · " + model;
      String question = user.toString();
      AiResult poor = null;
      for (int attempt = 0; attempt < 2; attempt++) {
         long start = System.currentTimeMillis();
         progress.now((attempt == 0 ? "Працює " : "Виправляє ") + source);
         Answer answer = AiHttp.chat(provider, model, system, question, jpegs, MAX_TOKENS, timeout, cancel);
         long seconds = (System.currentTimeMillis() - start) / 1000;
         progress.now("Збираю блоки");
         DslCompiler compiler = new DslCompiler();
         String problem;
         try {
            StudioDocument built = compiler.build(answer.text, request.base);
            compiler.cut |= answer.cut;
            problem = compiler.weakness(built, request.base);
            String message = summary(built) + ", " + seconds + " с." + (compiler.notes().isEmpty() ? "" : " " + compiler.notes());
            if (problem == null) return new AiResult(built, source, message, "");
            // An edit that did nothing is not a variant.
            if (request.base == null) poor = new AiResult(built, source, "!" + message + " Результат простий, спробуй уточнити запит або «Інша варіація».", "");
         } catch (RuntimeException broken) {
            problem = "it was not a valid plan (" + (answer.cut ? "the answer was too long, use fewer operations and repeat" : "check the JSON and the ops list") + ")";
         }
         cancel.check();
         // A slow model gets no second try: another one answers sooner.
         if (attempt == 1 || seconds > 60) break;
         question = user + "\n\nYour previous plan was rejected: " + problem + ". Send a corrected complete answer. Previous plan:\n" + answer.text.substring(0, Math.min(6000, answer.text.length()));
      }
      if (poor != null) return poor;
      throw new Failure(Trouble.ANSWER, request.base != null ? "не змогла виконати цю зміну" : "надіслала непридатний план");
   }

   static String summary(StudioDocument doc) {
      StudioStats stats = StudioStats.compute(doc);
      return doc.getWidth() + "×" + doc.getHeight() + "×" + doc.getLength() + ", блоків " + stats.solidBlocks + ", матеріалів " + stats.materials.size();
   }

   private static AiResult offline(Request request, String why) {
      if (request.base != null) {
         AiResult edit = offlineEdit(request.base, request.prompt, false);
         return edit != null ? edit : new AiResult(null, "Без AI", why + "Без AI я вмію лише світло, поворот, дзеркало, підлогу й ремонт порожнин.", "");
      }
      if (request.photos != null && request.photos.length > 0) return new AiResult(null, "Без AI", "Для фото потрібна модель AI, яка бачить зображення.", "");
      AiResult template = OfflinePrompt.generate(request.prompt);
      return template.document == null ? template : new AiResult(template.document, "Готовий шаблон", why + "Це не AI, а готова будівля за словами із запиту: " + summary(template.document) + ".", "");
   }

   /** @param exact only commands that need no understanding, so they never cost a request */
   private static AiResult offlineEdit(StudioDocument base, String prompt, boolean exact) {
      String text = prompt.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s.!]+", " ").trim();
      boolean brief = text.length() < 30;
      if (exact && !brief) return null;
      StudioDocument doc = AiWorkshop.copy(base);
      if (text.matches(exact ? "(поверни|повернути|rotate)( на)?( 90)?°?" : ".*(поверн|rotate).*")) {
         doc.rotateY90();
      } else if (text.matches(exact ? "(дзеркало|відзеркаль|mirror)( [xхz])?" : ".*(дзеркал|mirror).*")) {
         if (text.endsWith("z")) doc.flipZ();
         else doc.flipX();
      } else if (exact) {
         return null;
      } else if (text.matches(".*(освіт|світл|ламп|light).*")) {
         if (doc.autoLight(6) == 0) return null;
      } else if (text.matches(".*(порожнин|ремонт|repair).*")) {
         return AiWorkshop.repair(base);
      } else if (text.matches(".*(підлог|floor).*")) {
         return WorkshopOfflineActions.decorateFloor(base, ThreadLocalRandom.current().nextLong());
      } else {
         return null;
      }
      return new AiResult(doc, "Без AI", "Виконано без AI: " + summary(doc) + ".", "");
   }
}
