package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.StudioDocument;
import java.io.File;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;

public final class AiService {
   private static final ExecutorService EXECUTOR = queue("ANS Studio AI");
   private static final ExecutorService PREPARE = queue("ANS Studio AI queue");
   private static final AiRequestCache CACHE = new AiRequestCache();
   static final String SYSTEM_PROMPT = "You are a Minecraft 1.7.10 / GTNH schematic architect. Respond ONLY with a valid JSON object matching this schema:\n{\"name\":\"BuildName\",\"width\":20,\"height\":12,\"length\":16,\"palette\":{\"wall\":\"minecraft:stonebrick\",\"trim\":\"minecraft:iron_block\",\"glass\":\"minecraft:glass\",\"light\":\"minecraft:glowstone\"},\"ops\":[{\"op\":\"floor\",\"y\":0,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"wall\"},{\"op\":\"hollow_box\",\"x1\":0,\"y1\":1,\"z1\":0,\"x2\":19,\"y2\":10,\"z2\":15,\"block\":\"wall\"},{\"op\":\"pillars\",\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"y1\":1,\"y2\":10,\"step\":5,\"block\":\"trim\"},{\"op\":\"roof_gable\",\"y\":10,\"x1\":0,\"z1\":0,\"x2\":19,\"z2\":15,\"block\":\"trim\"},{\"op\":\"cylinder\",\"cx\":10,\"cz\":8,\"y1\":0,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"hollow_cylinder\",\"cx\":10,\"cz\":8,\"y1\":1,\"h\":8,\"r\":4,\"block\":\"wall\"},{\"op\":\"dome\",\"cx\":10,\"cy\":1,\"cz\":8,\"r\":6,\"block\":\"glass\"},{\"op\":\"clear\",\"x1\":9,\"y1\":1,\"z1\":0,\"x2\":11,\"y2\":3,\"z2\":0},{\"op\":\"set\",\"x\":10,\"y\":1,\"z\":8,\"block\":\"light\"}]}\nUse only valid Minecraft 1.7.10 block IDs (stonebrick, iron_block, obsidian, quartz_block, glass, glowstone, planks, log, cobblestone, brick_block, wool, fence). Use box for solid volumes. replace uses target and block. For edits return only changed ops, in the existing coordinate system. Do not rebuild unchanged areas. No markdown.";

   private static ExecutorService queue(String string8) {
      return new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(32), item2 -> {
         Thread thread = new Thread(item2, string8);
         thread.setDaemon(true);
         return thread;
      }, new AbortPolicy());
   }

   public static void clearCache() {
      synchronized (CACHE) {
         CACHE.clear();
      }
   }

   private AiService() {
   }

   public static void generateAsync(String string8, AiService.Callback callback2) {
      submit(string8, null, null, callback2);
   }

   public static void generateEditAsync(StudioDocument studioDocument3, String string8, AiService.Callback callback2) {
      StudioDocument name2 = new StudioDocument(studioDocument3.getName(), 1, 1, 1);
      name2.restoreSnapshot(studioDocument3.createSnapshot());
      submit(string8, name2, null, callback2);
   }

   public static void generateRoleAsync(StudioDocument studioDocument3, AiWorkshop.Role role2, String string8, AiService.Callback callback2) {
      generateEditAsync(studioDocument3, role2.brief + "\nAdditional user instructions: " + (string8 == null ? "" : string8), callback2);
   }

   public static void generateMultiPassAsync(String string8, AiService.Callback callback2) {
      submit(string8, null, null, callback2, true);
   }

   public static void generateFromImageAsync(File file3, String string8, AiService.Callback callback2) {
      generateFromImagesAsync(new File[]{file3}, string8, callback2);
   }

   public static void generateFromImagesAsync(File[] fileArray, String string8, AiService.Callback callback2) {
      if (fileArray != null && fileArray.length != 0) {
         submit(string8, null, (File[])fileArray.clone(), callback2, false);
      } else {
         if (callback2 != null) {
            callback2.onComplete(new AiResult(null, "Vision", "Не вибрано фото", ""));
         }
      }
   }

   private static void submit(String string8, StudioDocument studioDocument3, File[] fileArray, AiService.Callback callback2) {
      submit(string8, studioDocument3, fileArray, callback2, false);
   }

   private static void submit(String string8, StudioDocument studioDocument3, File[] fileArray, AiService.Callback callback2, boolean flag4) {
      String string9 = string8 == null ? "" : string8;
      boolean flag5 = LocalGeometry.isCommand(string9);
      if (flag5) {
         enqueue(EXECUTOR, () -> {
            if (studioDocument3 == null && fileArray == null) {
               try {
                  AiResult aiResult2 = LocalGeometry.tryParse(string9);
                  deliver(callback2, aiResult2 == null ? new AiResult(null, "Local", "Некоректна локальна команда", "") : aiResult2);
               } catch (Exception exception) {
                  deliver(callback2, new AiResult(null, "Local", "Не вдалося створити локальну форму", ""));
               }
            } else {
               deliver(callback2, new AiResult(null, "Local", "/local працює в режимі нової генерації, без фото", ""));
            }
         }, callback2);
      } else {
         AiProvider aiProvider4 = StudioConfig.aiProvider;
         List list3 = Model.forMode(aiProvider4);
         boolean flag6 = StudioConfig.aiQuotaCache;
         boolean flag7 = StudioConfig.aiQuotaLocalEdits;
         String string10 = StudioConfig.aiMemoryEnabled ? StudioConfig.aiMemoryText.trim() : "";
         String string11 = string10.isEmpty()
            ? string9
            : string9 + "\nSaved user design preferences (apply unless current brief overrides them): " + string10.substring(0, Math.min(string10.length(), 1500));
         if (fileArray != null) {
            enqueue(EXECUTOR, () -> deliver(callback2, run(aiProvider4, list3, string11, studioDocument3, fileArray, flag4, string9, flag7)), callback2);
         } else {
            enqueue(PREPARE, () -> {
               String string12;
               try {
                  string12 = AiRequestCache.key(aiProvider4, list3, string11, studioDocument3, flag4, flag7);
               } catch (Exception exception2) {
                  deliver(callback2, new AiResult(null, aiProvider4.label, "Не вдалося підготувати AI запит", ""));
                  return;
               }

               AiResult aiResult3 = null;
               long value5;
               synchronized (CACHE) {
                  if (flag6 && StudioConfig.aiQuotaCache) {
                     aiResult3 = CACHE.get(string12);
                  }

                  if (aiResult3 == null) {
                     List list4 = CACHE.pending.get(string12);
                     if (list4 != null) {
                        if (list4.size() < 16) {
                           list4.add(callback2);
                           AiQuota.merged();
                           return;
                        }

                        aiResult3 = new AiResult(null, aiProvider4.label, "Черга однакових запитів заповнена", "");
                     } else if (CACHE.pending.size() >= 32) {
                        aiResult3 = new AiResult(null, aiProvider4.label, "Черга AI заповнена", "");
                     } else {
                        ArrayList arrayList = new ArrayList();
                        arrayList.add(callback2);
                        CACHE.pending.put(string12, arrayList);
                     }
                  } else {
                     AiQuota.hit();
                  }

                  value5 = CACHE.epoch;
               }

               if (aiResult3 != null) {
                  deliver(callback2, aiResult3);
               } else {
                  try {
                     EXECUTOR.execute(() -> {
                        AiResult aiResult4 = run(aiProvider4, list3, string11, studioDocument3, null, flag4, string9, flag7);
                        List<AiService.Callback> list5;
                        synchronized (CACHE) {
                           list5 = CACHE.pending.remove(string12);
                           if (flag6 && StudioConfig.aiQuotaCache && CACHE.epoch == value5) {
                              CACHE.put(string12, aiResult4);
                           }
                        }

                        if (list5 != null) {
                           for (AiService.Callback callback3 : list5) {
                              if (callback3 != null) {
                                 deliver(callback3, AiRequestCache.defensiveCopy(aiResult4));
                              }
                           }
                        }
                     });
                  } catch (RejectedExecutionException rejectedExecutionException) {
                     List<AiService.Callback> list6;
                     synchronized (CACHE) {
                        list6 = CACHE.pending.remove(string12);
                     }

                     if (list6 != null) {
                        for (AiService.Callback callback4 : list6) {
                           deliver(callback4, new AiResult(null, aiProvider4.label, "Черга AI заповнена", ""));
                        }
                     }
                  }
               }
            }, callback2);
         }
      }
   }

   private static AiResult run(AiProvider aiProvider4, List<Model> list3, String string8, StudioDocument studioDocument3, File[] fileArray, boolean flag4, String string9, boolean flag5) {
      try {
         if (aiProvider4 == AiProvider.HYBRID_AUTO && flag5 && studioDocument3 != null && fileArray == null) {
            AiResult aiResult2 = exactLocalEdit(studioDocument3, string9);
            if (aiResult2 != null) {
               return aiResult2;
            }
         }

         return flag4 ? refine(aiProvider4, list3, string8) : generate(aiProvider4, list3, string8, studioDocument3, fileArray);
      } catch (StackOverflowError | Exception exception) {
         return new AiResult(null, aiProvider4.label, "Не вдалося обробити запит", "");
      }
   }

   private static AiResult exactLocalEdit(StudioDocument studioDocument3, String string8) {
      String string9 = string8.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
      StudioDocument studioDocument4;
      switch (string9) {
         case "rotate":
         case "rotate 90":
         case "повернути":
         case "повернути на 90":
            studioDocument4 = AiWorkshop.copy(studioDocument3);
            studioDocument4.rotateY90();
            break;
         case "mirror x":
         case "дзеркало x":
         case "дзеркало х":
            studioDocument4 = AiWorkshop.copy(studioDocument3);
            studioDocument4.flipX();
            break;
         case "mirror z":
         case "дзеркало z":
            studioDocument4 = AiWorkshop.copy(studioDocument3);
            studioDocument4.flipZ();
            break;
         case "repair sealed holes":
         case "ремонт порожнин":
            return AiWorkshop.repair(studioDocument3);
         case "floor decor":
         case "декор підлоги":
            return HybridGeneration.floorEdit(studioDocument3);
         default:
            return null;
      }

      return new AiResult(studioDocument4, "Offline", "Локальний точний інструмент (Hybrid) · " + summary(studioDocument4), "");
   }

   private static void enqueue(ExecutorService executorService, Runnable runnable, AiService.Callback callback2) {
      try {
         executorService.execute(runnable);
      } catch (RejectedExecutionException rejectedExecutionException) {
         deliver(callback2, new AiResult(null, "AI", "Черга AI заповнена", ""));
      }
   }

   private static void deliver(AiService.Callback callback2, AiResult aiResult2) {
      if (callback2 != null) {
         try {
            callback2.onComplete(aiResult2);
         } catch (RuntimeException runtimeException) {
         }
      }
   }

   private static AiResult refine(AiProvider aiProvider4, List<Model> list3, String string8) {
      AiResult aiResult2 = generate(aiProvider4, list3, string8 + "\nARCHITECT: structural shell, floors, load-bearing frame, and circulation.", null, null);
      if (aiResult2.document != null && !"Offline".equals(aiResult2.source)) {
         String string9 = "Архітектор: OK";
         String string10 = aiResult2.rawJson;

         for (String[] stringArray2 : new String[][]{
            {"Інтер’єр", "INTERIOR DESIGNER: add realistic functional rooms, openings, furnishings, stairs. Preserve shell."},
            {"Освітлення", "LIGHTING AND DETAIL DESIGNER: add lighting, facade detail, trims. Preserve shell and circulation."}
         }) {
            AiResult aiResult3 = generate(
               aiProvider4,
               list3,
               "Original brief: " + string8 + "\n" + stringArray2[1] + "\nPrevious plan: " + string10.substring(0, Math.min(string10.length(), 20000)),
               aiResult2.document,
               null
            );
            if (aiResult3.document == null || "Offline".equals(aiResult3.source)) {
               string9 = string9 + " / " + stringArray2[0] + ": пропущено (" + aiResult3.message + ")";
               break;
            }

            aiResult2 = aiResult3;
            string10 = string10 + "\n" + aiResult3.rawJson;
            string9 = string9 + " / " + stringArray2[0] + ": OK";
         }

         return new AiResult(aiResult2.document, aiResult2.source, string9 + " · " + aiResult2.message, aiResult2.rawJson);
      } else {
         return aiResult2;
      }
   }

   private static AiResult generate(AiProvider aiProvider4, List<Model> list3, String string8, StudioDocument studioDocument3, File[] fileArray) {
      if (aiProvider4 != AiProvider.OFFLINE_ONLY && aiProvider4 != AiProvider.HYBRID_AUTO) {
         String string9 = studioDocument3 == null ? string8 : studioDocument3.describeForAi() + "\nEDIT ONLY: " + string8;
         String string10 = "";

         for (Model model3 : list3) {
            try {
               String string11 = model3.completeImages(string9, fileArray);
               StudioDocument studioDocument4 = DslCompiler.compile(string11, studioDocument3);
               return new AiResult(
                  studioDocument4,
                  model3.provider.label + " / " + model3.ansDisplayModel(),
                  (string10.isEmpty() ? "" : string10 + " → ") + (model3.notice.isEmpty() ? "" : model3.notice + " → ") + summary(studioDocument4),
                  string11
               );
            } catch (Exception exception) {
               string10 = string10
                  + (string10.isEmpty() ? "" : " / ")
                  + model3.provider.label
                  + " · "
                  + (
                     exception instanceof Model.Failure
                        ? exception.getMessage()
                        : (
                           exception instanceof SocketTimeoutException
                              ? "час очікування вичерпано"
                              : (exception instanceof IOException ? "помилка з’єднання" : "некоректний план блоків")
                        )
                  );
            }
         }

         if (fileArray != null) {
            return new AiResult(null, aiProvider4.label, string10.isEmpty() ? "Фото потребує сумісного AI-провайдера" : string10, "");
         } else if (aiProvider4 != AiProvider.OFFLINE_ONLY && aiProvider4 != AiProvider.HYBRID_AUTO) {
            return new AiResult(null, aiProvider4.label, string10, "");
         } else {
            if (studioDocument3 != null) {
               StudioDocument name2 = new StudioDocument(studioDocument3.getName(), 1, 1, 1);
               name2.restoreSnapshot(studioDocument3.createSnapshot());
               studioDocument3 = name2;
               String string12 = string8.toLowerCase(Locale.ROOT);
               if (string12.contains("освіт") || string12.contains("світл") || string12.contains("light")) {
                  name2.autoLight(6);
               } else if (!string12.contains("повер") && !string12.contains("rotate")) {
                  if (!string12.contains("дзеркал") && !string12.contains("mirror")) {
                     return new AiResult(null, "Offline", string10 + " Офлайн: освітлення, повернути, дзеркало X/Z", "");
                  }

                  if (string12.contains("z")) {
                     name2.flipZ();
                  } else {
                     name2.flipX();
                  }
               } else {
                  name2.rotateY90();
               }
            } else {
               studioDocument3 = OfflinePresetLibrary.generateByPrompt(string8);
            }

            return new AiResult(studioDocument3, "Offline", (string10.isEmpty() ? "" : string10 + " → ") + summary(studioDocument3), "");
         }
      } else {
         return HybridGeneration.generate(aiProvider4, list3, string8, studioDocument3, fileArray);
      }
   }

   private static String summary(StudioDocument studioDocument3) {
      return studioDocument3.getName() + " [" + studioDocument3.getWidth() + "×" + studioDocument3.getHeight() + "×" + studioDocument3.getLength() + "]";
   }

   public interface Callback {
      void onComplete(AiResult aiResult2);
   }
}
