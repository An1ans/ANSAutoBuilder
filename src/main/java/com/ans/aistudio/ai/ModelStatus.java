package com.ans.aistudio.ai;

import com.ans.aistudio.ai.AiHttp.Failure;
import com.ans.aistudio.ai.AiHttp.ModelInfo;
import com.ans.aistudio.ai.AiHttp.Trouble;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Which models exist, which work right now, and which are resting after an error. Lives until the game closes. */
public final class ModelStatus {
   public static final int UNKNOWN = 0, OK = 1, LIMIT = 2, DOWN = 3, NO_KEY = 4, BAD_KEY = 5;
   private static final long LIST_AGE = 3600000L;
   private static final Map<String, State> states = new ConcurrentHashMap<>();
   private static final Map<AiProvider, Listing> lists = new ConcurrentHashMap<>();
   private static final AtomicInteger checks = new AtomicInteger();
   private static final ExecutorService pool = Executors.newFixedThreadPool(6, task -> {
      Thread thread = new Thread(task, "ANS AI check");
      thread.setDaemon(true);
      return thread;
   });

   private ModelStatus() {
   }

   private static final class State {
      final int badge;
      final long until;
      final String note;

      State(int badge, long until, String note) {
         this.badge = badge;
         this.until = until;
         this.note = note;
      }
   }

   private static final class Listing {
      final List<ModelInfo> models;
      final long time = System.currentTimeMillis();

      Listing(List<ModelInfo> models) {
         this.models = models;
      }
   }

   private static String id(AiProvider provider, String model) {
      return provider.name() + "/" + model;
   }

   static void worked(AiProvider provider, String model) {
      states.put(id(provider, model), new State(OK, 0, ""));
      states.put(id(provider, "*"), new State(OK, 0, ""));
   }

   /** Puts a model to rest after a failure and says for how many minutes. */
   static int failed(AiProvider provider, String model, Failure failure) {
      if (failure.trouble == Trouble.STOPPED || failure.trouble == Trouble.ANSWER) return 0;
      int seconds = failure.trouble == Trouble.LIMIT ? Math.max(60, Math.min(7200, failure.retryAfter > 0 ? failure.retryAfter : 300))
         : failure.trouble == Trouble.DOWN ? Math.max(180, Math.min(900, failure.retryAfter)) : 1800;
      int badge = failure.trouble == Trouble.LIMIT ? LIMIT : failure.trouble == Trouble.KEY ? BAD_KEY : DOWN;
      // A rejected key or an empty balance concerns every model of the provider.
      boolean whole = failure.trouble == Trouble.KEY || failure.trouble == Trouble.LIMIT && failure.retryAfter >= 3600;
      states.put(id(provider, whole ? "*" : model), new State(badge, System.currentTimeMillis() + seconds * 1000L, failure.getMessage()));
      return (seconds + 59) / 60;
   }

   /** Forgets everything about a provider, for example after its key was changed. */
   public static void forget(AiProvider provider) {
      lists.remove(provider);
      for (String key : new ArrayList<>(states.keySet())) if (key.startsWith(provider.name() + "/")) states.remove(key);
   }

   static boolean resting(AiProvider provider, String model) {
      return rests(states.get(id(provider, model))) || rests(states.get(id(provider, "*")));
   }

   private static boolean rests(State state) {
      return state != null && state.until > System.currentTimeMillis();
   }

   public static int badge(AiProvider provider, String model) {
      if (provider.needsKey() && provider.key.isEmpty()) return NO_KEY;
      State all = states.get(id(provider, "*"));
      if (rests(all)) return all.badge;
      State own = model.isEmpty() ? all : states.get(id(provider, model));
      return own == null || own.badge != OK && !rests(own) ? UNKNOWN : own.badge;
   }

   public static int badge(AiProvider provider) {
      return !provider.remote() ? OK : badge(provider, provider.model);
   }

   public static String text(int badge) {
      return badge == OK ? "Доступна" : badge == LIMIT ? "Ліміт" : badge == DOWN ? "Не відповідає" : badge == NO_KEY ? "Немає ключа" : badge == BAD_KEY ? "Хибний ключ" : "Не перевірено";
   }

   /** The badge with the reason and how long the pause lasts. */
   public static String explain(AiProvider provider, String model) {
      int badge = provider.remote() ? badge(provider, model) : OK;
      State state = states.get(id(provider, "*"));
      if (!rests(state)) state = states.get(id(provider, model));
      return !rests(state) ? text(badge) : text(badge) + ": " + state.note + ", ще " + ((state.until - System.currentTimeMillis()) / 60000 + 1) + " хв";
   }

   /** The live list; empty until it was fetched once. */
   public static List<String> known(AiProvider provider) {
      Listing listing = lists.get(provider);
      if (listing == null) return Collections.emptyList();
      List<String> ids = new ArrayList<>();
      for (ModelInfo info : ordered(provider, listing.models, false, true)) ids.add(info.id);
      return ids;
   }

   public static boolean sees(AiProvider provider, String model) {
      Listing listing = lists.get(provider);
      if (listing != null) for (ModelInfo info : listing.models) if (info.id.equals(model)) return info.sees;
      return AiHttp.sees(provider, model);
   }

   public static boolean free(AiProvider provider, String model) {
      Listing listing = lists.get(provider);
      if (listing != null) for (ModelInfo info : listing.models) if (info.id.equals(model)) return info.free;
      return false;
   }

   private static List<ModelInfo> list(AiProvider provider, AiHttp.Cancel cancel) throws IOException {
      Listing listing = lists.get(provider);
      if (listing == null || System.currentTimeMillis() - listing.time > LIST_AGE) {
         listing = new Listing(AiHttp.models(provider, cancel));
         lists.put(provider, listing);
      }
      return listing.models;
   }

   /** Models worth trying for this request, best first, without the resting ones. */
   static List<String> candidates(AiProvider provider, boolean photo, int limit, AiHttp.Cancel cancel) throws IOException {
      List<String> result = new ArrayList<>();
      if (!provider.model.isEmpty()) {
         if (!resting(provider, provider.model)) result.add(provider.model);
         return result;
      }
      for (ModelInfo info : ordered(provider, list(provider, cancel), photo, false)) {
         if (result.size() < limit && !resting(provider, info.id)) result.add(info.id);
      }
      return result;
   }

   static List<ModelInfo> ordered(AiProvider provider, List<ModelInfo> models, boolean photo, boolean all) {
      List<ModelInfo> result = new ArrayList<>();
      for (ModelInfo info : models) if ((!photo || info.sees) && (all || rank(provider, info.id) < provider.prefer.length || photo && info.free)) result.add(info);
      // A provider can rename everything; then any chat model is better than none, but never surprise with a paid one.
      if (result.isEmpty()) for (ModelInfo info : models) if ((!photo || info.sees) && (provider != AiProvider.OPENROUTER || info.free)) result.add(info);
      result.sort((a, b) -> {
         int order = Integer.compare(rank(provider, a.id), rank(provider, b.id));
         return order != 0 ? order : Long.compare(b.created, a.created);
      });
      return result;
   }

   private static int rank(AiProvider provider, String id) {
      for (int i = 0; i < provider.prefer.length; i++) {
         if (java.util.regex.Pattern.compile(provider.prefer[i], java.util.regex.Pattern.CASE_INSENSITIVE).matcher(id).find()) return i;
      }
      return provider.prefer.length;
   }

   public static boolean checking() {
      return checks.get() > 0;
   }

   /** Fetches the list of models and asks up to three of them for one word. */
   public static void check(AiProvider provider) {
      if (!provider.ready()) return;
      forget(provider);
      run(() -> {
         AiHttp.Cancel cancel = new AiHttp.Cancel();
         try {
            try {
               list(provider, cancel);
            } catch (Failure failure) {
               // Without a list a model typed by hand can still work.
               if (provider.model.isEmpty() || failure.trouble == Trouble.KEY) throw failure;
            }
            List<String> models = candidates(provider, false, provider.kind == AiProvider.Kind.OPEN ? 6 : 3, cancel);
            if (models.isEmpty()) failed(provider, "*", new Failure(Trouble.DOWN, "немає придатних моделей"));
            for (String model : models) run(() -> ping(provider, model, cancel));
         } catch (Failure failure) {
            failed(provider, "*", failure);
         } catch (IOException exception) {
            failed(provider, "*", new Failure(Trouble.DOWN, "немає зв’язку"));
         }
      });
   }

   private static void ping(AiProvider provider, String model, AiHttp.Cancel cancel) {
      try {
         AiHttp.chat(provider, model, "Answer with one word.", "Say OK", null, 2000, 45000, cancel);
         worked(provider, model);
      } catch (Failure failure) {
         // An empty or odd answer to a one-word question still proves that the model is reachable.
         if (failure.trouble == Trouble.ANSWER) worked(provider, model);
         else failed(provider, model, failure);
      } catch (IOException exception) {
         failed(provider, model, new Failure(Trouble.DOWN, "немає зв’язку"));
      }
   }

   private static void run(Runnable task) {
      checks.incrementAndGet();
      pool.execute(() -> {
         try {
            task.run();
         } finally {
            checks.decrementAndGet();
         }
      });
   }
}
