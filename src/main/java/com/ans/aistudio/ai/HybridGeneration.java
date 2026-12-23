package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.gui.WorkshopOfflineActions;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

final class HybridGeneration {
   private static final long BUDGET_MS = 32000L;
   private static final ExecutorService ATTEMPTS = new ThreadPoolExecutor(0, 3, 10L, TimeUnit.SECONDS, new SynchronousQueue<>(), var0 -> {
      Thread var1 = new Thread(var0, "ANS Hybrid Provider");
      var1.setDaemon(true);
      return var1;
   });

   private HybridGeneration() {
   }

   static AiResult generate(AiProvider var0, List<Model> var1, String var2, StudioDocument var3, File[] var4) {
      var2 = var2 == null ? "" : var2;
      String var5 = OfflinePrompt.key(var2);
      boolean var6 = var5.startsWith("original brief:") || var2.contains("\nPrevious plan: ");
      StudioDocument var7 = var4 == null && !var6 && OfflinePrompt.newBrief(var2) ? null : var3;
      if (var0 == AiProvider.HYBRID_AUTO) {
         String var8 = var7 == null ? var2 : var7.describeForAi() + "\nEDIT ONLY: " + var2;
         long var9 = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(32000L);

         for (Model var12 : var1) {
            if (left(var9) < 250L || Thread.currentThread().isInterrupted()) {
               break;
            }

            for (Model var14 : HybridProviders.candidates(var12, var4 != null)) {
               long var15 = left(var9);
               if (var15 < 250L) {
                  break;
               }

               long var17 = Math.min(var15, var14.provider == AiProvider.OR_FREE ? 10500L : 8000L);
               Future var19 = null;

               try {
                  var19 = ATTEMPTS.submit(() -> {
                     String var4x = var14.completeImages(var8, var4);
                     StudioDocument var5x = DslCompiler.compile(var4x, var7);
                     if (!usable(var5x, var7)) {
                        return null;
                     } else {
                        String var6x = var5x.getWidth() + "×" + var5x.getHeight() + "×" + var5x.getLength();
                        return new AiResult(var5x, var14.provider.label + " / " + var14.name, "Схема готова · " + var6x, var4x);
                     }
                  });
                  AiResult var20 = (AiResult)var19.get(var17, TimeUnit.MILLISECONDS);
                  if (var20 != null) {
                     return var20;
                  }
               } catch (InterruptedException var26) {
                  Thread.currentThread().interrupt();
                  break;
               } catch (TimeoutException | RejectedExecutionException | ExecutionException var27) {
               } finally {
                  if (var19 != null && !var19.isDone()) {
                     var19.cancel(true);
                  }
               }
            }
         }
      }

      if (var4 != null) {
         return new AiResult(null, "Offline", "Фото не оброблено: немає доступної моделі для зображень. Запит текстом можна згенерувати офлайн.", "");
      } else if (var7 == null) {
         return OfflinePrompt.generate(var2);
      } else {
         return var6 ? new AiResult(null, "Offline", "Уточнення пропущено: провайдер недоступний. Попередній результат збережено.", "") : localEdit(var7, var5);
      }
   }

   private static long left(long var0) {
      return TimeUnit.NANOSECONDS.toMillis(var0 - System.nanoTime());
   }

   private static boolean usable(StudioDocument var0, StudioDocument var1) {
      if (var0 == null) {
         return false;
      } else {
         boolean var2 = var1 == null || var0.getWidth() != var1.getWidth() || var0.getHeight() != var1.getHeight() || var0.getLength() != var1.getLength();
         boolean var3 = false;

         for (int var4 = 0; var4 < var0.getHeight(); var4++) {
            for (int var5 = 0; var5 < var0.getLength(); var5++) {
               for (int var6 = 0; var6 < var0.getWidth(); var6++) {
                  BlockEntry var7 = var0.getBlock(var6, var4, var5);
                  if (!var7.isAir()) {
                     var3 = true;
                  }

                  if (!var2 && !var7.equals(var1.getBlock(var6, var4, var5))) {
                     var2 = true;
                  }

                  if (var3 && var2) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   static AiResult floorEdit(StudioDocument var0) {
      AiResult var1 = WorkshopOfflineActions.decorateFloor(var0, ThreadLocalRandom.current().nextLong());
      return new AiResult(var1.document, "Offline", var1.message, "");
   }

   private static AiResult localEdit(StudioDocument var0, String var1) {
      if (OfflinePrompt.one(var1, "декор підлог", "підлог", "floor decor", "пола", "паркет")) {
         return floorEdit(var0);
      } else if (OfflinePrompt.one(var1, "порожнин", "sealed holes")) {
         AiResult var5 = AiWorkshop.repair(var0);
         return new AiResult(var5.document, "Offline", var5.document == null ? "Замкнених порожнин не знайдено." : var5.message, "");
      } else {
         StudioDocument var2;
         String var3;
         if (OfflinePrompt.one(var1, "освіт", "світл", "light", "освещ")) {
            var2 = AiWorkshop.copy(var0);
            if (var2.autoLight(6) <= 0) {
               return new AiResult(null, "Offline", "Не знайшов місць для додаткового освітлення. Схема без змін.", "");
            }

            var3 = "Освітлення";
         } else if (OfflinePrompt.one(var1, "поверн", "rotate", "повернуть")) {
            var2 = AiWorkshop.copy(var0);
            var2.rotateY90();
            var3 = "Поворот на 90°";
         } else {
            if (!OfflinePrompt.one(var1, "дзеркал", "mirror", "зеркал")) {
               return new AiResult(
                  null, "Offline", "Офлайн не може виконати це редагування. Для нової будівлі вибери «Нова схема» або напиши «Створи нову схему: …».", ""
               );
            }

            var2 = AiWorkshop.copy(var0);
            boolean var4 = var1.matches(".*(?:\\bz\\b|\\bзет\\b).*");
            if (var4) {
               var2.flipZ();
               var3 = "Дзеркало Z";
            } else {
               var2.flipX();
               var3 = "Дзеркало X";
            }
         }

         return new AiResult(var2, "Offline", var3 + " · локально; застосуй після перегляду.", "");
      }
   }
}
