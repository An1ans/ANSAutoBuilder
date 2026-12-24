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
   private static final ExecutorService ATTEMPTS = new ThreadPoolExecutor(0, 3, 10L, TimeUnit.SECONDS, new SynchronousQueue<>(), item3 -> {
      Thread thread2 = new Thread(item3, "ANS Hybrid Provider");
      thread2.setDaemon(true);
      return thread2;
   });

   private HybridGeneration() {
   }

   static AiResult generate(AiProvider aiProvider5, List<Model> list9, String string30, StudioDocument studioDocument13, File[] fileArray2) {
      string30 = string30 == null ? "" : string30;
      String string31 = OfflinePrompt.key(string30);
      boolean flag18 = string31.startsWith("original brief:") || string30.contains("\nPrevious plan: ");
      StudioDocument studioDocument14 = fileArray2 == null && !flag18 && OfflinePrompt.newBrief(string30) ? null : studioDocument13;
      if (aiProvider5 == AiProvider.HYBRID_AUTO) {
         String string32 = studioDocument14 == null ? string30 : studioDocument14.describeForAi() + "\nEDIT ONLY: " + string30;
         long value106 = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(32000L);

         for (Model model4 : list9) {
            if (left(value106) < 250L || Thread.currentThread().isInterrupted()) {
               break;
            }

            for (Model model5 : HybridProviders.candidates(model4, fileArray2 != null)) {
               long value107 = left(value106);
               if (value107 < 250L) {
                  break;
               }

               long value108 = Math.min(value107, model5.provider == AiProvider.OR_FREE ? 10500L : 8000L);
               Future future = null;

               try {
                  future = ATTEMPTS.submit(() -> {
                     String string33 = model5.completeImages(string32, fileArray2);
                     StudioDocument studioDocument15 = DslCompiler.compile(string33, studioDocument14);
                     if (!usable(studioDocument15, studioDocument14)) {
                        return null;
                     } else {
                        String length10 = studioDocument15.getWidth() + "×" + studioDocument15.getHeight() + "×" + studioDocument15.getLength();
                        return new AiResult(studioDocument15, model5.provider.label + " / " + model5.name, "Схема готова · " + length10, string33);
                     }
                  });
                  AiResult aiResult5 = (AiResult)future.get(value108, TimeUnit.MILLISECONDS);
                  if (aiResult5 != null) {
                     return aiResult5;
                  }
               } catch (InterruptedException interruptedException) {
                  Thread.currentThread().interrupt();
                  break;
               } catch (TimeoutException | RejectedExecutionException | ExecutionException executionException) {
               } finally {
                  if (future != null && !future.isDone()) {
                     future.cancel(true);
                  }
               }
            }
         }
      }

      if (fileArray2 != null) {
         return new AiResult(null, "Offline", "Фото не оброблено: немає доступної моделі для зображень. Запит текстом можна згенерувати офлайн.", "");
      } else if (studioDocument14 == null) {
         return OfflinePrompt.generate(string30);
      } else {
         return flag18 ? new AiResult(null, "Offline", "Уточнення пропущено: провайдер недоступний. Попередній результат збережено.", "") : localEdit(studioDocument14, string31);
      }
   }

   private static long left(long value106) {
      return TimeUnit.NANOSECONDS.toMillis(value106 - System.nanoTime());
   }

   private static boolean usable(StudioDocument studioDocument13, StudioDocument studioDocument14) {
      if (studioDocument13 == null) {
         return false;
      } else {
         boolean length10 = studioDocument14 == null || studioDocument13.getWidth() != studioDocument14.getWidth() || studioDocument13.getHeight() != studioDocument14.getHeight() || studioDocument13.getLength() != studioDocument14.getLength();
         boolean flag18 = false;

         for (int index208 = 0; index208 < studioDocument13.getHeight(); index208++) {
            for (int index209 = 0; index209 < studioDocument13.getLength(); index209++) {
               for (int index210 = 0; index210 < studioDocument13.getWidth(); index210++) {
                  BlockEntry block4 = studioDocument13.getBlock(index210, index208, index209);
                  if (!block4.isAir()) {
                     flag18 = true;
                  }

                  if (!length10 && !block4.equals(studioDocument14.getBlock(index210, index208, index209))) {
                     length10 = true;
                  }

                  if (flag18 && length10) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   static AiResult floorEdit(StudioDocument studioDocument13) {
      AiResult aiResult5 = WorkshopOfflineActions.decorateFloor(studioDocument13, ThreadLocalRandom.current().nextLong());
      return new AiResult(aiResult5.document, "Offline", aiResult5.message, "");
   }

   private static AiResult localEdit(StudioDocument studioDocument13, String string30) {
      if (OfflinePrompt.one(string30, "декор підлог", "підлог", "floor decor", "пола", "паркет")) {
         return floorEdit(studioDocument13);
      } else if (OfflinePrompt.one(string30, "порожнин", "sealed holes")) {
         AiResult aiResult5 = AiWorkshop.repair(studioDocument13);
         return new AiResult(aiResult5.document, "Offline", aiResult5.document == null ? "Замкнених порожнин не знайдено." : aiResult5.message, "");
      } else {
         StudioDocument studioDocument14;
         String string31;
         if (OfflinePrompt.one(string30, "освіт", "світл", "light", "освещ")) {
            studioDocument14 = AiWorkshop.copy(studioDocument13);
            if (studioDocument14.autoLight(6) <= 0) {
               return new AiResult(null, "Offline", "Не знайшов місць для додаткового освітлення. Схема без змін.", "");
            }

            string31 = "Освітлення";
         } else if (OfflinePrompt.one(string30, "поверн", "rotate", "повернуть")) {
            studioDocument14 = AiWorkshop.copy(studioDocument13);
            studioDocument14.rotateY90();
            string31 = "Поворот на 90°";
         } else {
            if (!OfflinePrompt.one(string30, "дзеркал", "mirror", "зеркал")) {
               return new AiResult(
                  null, "Offline", "Офлайн не може виконати це редагування. Для нової будівлі вибери «Нова схема» або напиши «Створи нову схему: …».", ""
               );
            }

            studioDocument14 = AiWorkshop.copy(studioDocument13);
            boolean flag18 = string30.matches(".*(?:\\bz\\b|\\bзет\\b).*");
            if (flag18) {
               studioDocument14.flipZ();
               string31 = "Дзеркало Z";
            } else {
               studioDocument14.flipX();
               string31 = "Дзеркало X";
            }
         }

         return new AiResult(studioDocument14, "Offline", string31 + " · локально; застосуй після перегляду.", "");
      }
   }
}
