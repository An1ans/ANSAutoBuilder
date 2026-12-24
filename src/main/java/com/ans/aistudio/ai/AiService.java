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

   private static ExecutorService queue(String var0) {
      return new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(32), var1 -> {
         Thread var2 = new Thread(var1, var0);
         var2.setDaemon(true);
         return var2;
      }, new AbortPolicy());
   }

   public static void clearCache() {
      synchronized (CACHE) {
         CACHE.clear();
      }
   }

   private AiService() {
   }

   public static void generateAsync(String var0, AiService.Callback var1) {
      submit(var0, null, null, var1);
   }

   public static void generateEditAsync(StudioDocument var0, String var1, AiService.Callback var2) {
      StudioDocument var3 = new StudioDocument(var0.getName(), 1, 1, 1);
      var3.restoreSnapshot(var0.createSnapshot());
      submit(var1, var3, null, var2);
   }

   public static void generateRoleAsync(StudioDocument var0, AiWorkshop.Role var1, String var2, AiService.Callback var3) {
      generateEditAsync(var0, var1.brief + "\nAdditional user instructions: " + (var2 == null ? "" : var2), var3);
   }

   public static void generateMultiPassAsync(String var0, AiService.Callback var1) {
      submit(var0, null, null, var1, true);
   }

   public static void generateFromImageAsync(File var0, String var1, AiService.Callback var2) {
      generateFromImagesAsync(new File[]{var0}, var1, var2);
   }

   public static void generateFromImagesAsync(File[] var0, String var1, AiService.Callback var2) {
      if (var0 != null && var0.length != 0) {
         submit(var1, null, (File[])var0.clone(), var2, false);
      } else {
         if (var2 != null) {
            var2.onComplete(new AiResult(null, "Vision", "Не вибрано фото", ""));
         }
      }
   }

   private static void submit(String var0, StudioDocument var1, File[] var2, AiService.Callback var3) {
      submit(var0, var1, var2, var3, false);
   }

   private static void submit(String var0, StudioDocument var1, File[] var2, AiService.Callback var3, boolean var4) {
      String var5 = var0 == null ? "" : var0;
      boolean var6 = LocalGeometry.isCommand(var5);
      if (var6) {
         enqueue(EXECUTOR, () -> {
            if (var1 == null && var2 == null) {
               try {
                  AiResult var4x = LocalGeometry.tryParse(var5);
                  deliver(var3, var4x == null ? new AiResult(null, "Local", "Некоректна локальна команда", "") : var4x);
               } catch (Exception var5x) {
                  deliver(var3, new AiResult(null, "Local", "Не вдалося створити локальну форму", ""));
               }
            } else {
               deliver(var3, new AiResult(null, "Local", "/local працює в режимі нової генерації, без фото", ""));
            }
         }, var3);
      } else {
         AiProvider var7 = StudioConfig.aiProvider;
         List var8 = Model.forMode(var7);
         boolean var9 = StudioConfig.aiQuotaCache;
         boolean var10 = StudioConfig.aiQuotaLocalEdits;
         String var11 = StudioConfig.aiMemoryEnabled ? StudioConfig.aiMemoryText.trim() : "";
         String var12 = var11.isEmpty()
            ? var5
            : var5 + "\nSaved user design preferences (apply unless current brief overrides them): " + var11.substring(0, Math.min(var11.length(), 1500));
         if (var2 != null) {
            enqueue(EXECUTOR, () -> deliver(var3, run(var7, var8, var12, var1, var2, var4, var5, var10)), var3);
         } else {
            enqueue(PREPARE, () -> {
               String var9x;
               try {
                  var9x = AiRequestCache.key(var7, var8, var12, var1, var4, var10);
               } catch (Exception var19) {
                  deliver(var3, new AiResult(null, var7.label, "Не вдалося підготувати AI запит", ""));
                  return;
               }

               AiResult var12x = null;
               long var10x;
               synchronized (CACHE) {
                  if (var9 && StudioConfig.aiQuotaCache) {
                     var12x = CACHE.get(var9x);
                  }

                  if (var12x == null) {
                     List var14 = CACHE.pending.get(var9x);
                     if (var14 != null) {
                        if (var14.size() < 16) {
                           var14.add(var3);
                           AiQuota.merged();
                           return;
                        }

                        var12x = new AiResult(null, var7.label, "Черга однакових запитів заповнена", "");
                     } else if (CACHE.pending.size() >= 32) {
                        var12x = new AiResult(null, var7.label, "Черга AI заповнена", "");
                     } else {
                        ArrayList var15 = new ArrayList();
                        var15.add(var3);
                        CACHE.pending.put(var9x, var15);
                     }
                  } else {
                     AiQuota.hit();
                  }

                  var10x = CACHE.epoch;
               }

               if (var12x != null) {
                  deliver(var3, var12x);
               } else {
                  try {
                     EXECUTOR.execute(() -> {
                        AiResult var11x = run(var7, var8, var12, var1, null, var4, var5, var10);
                        List<AiService.Callback> var12xx;
                        synchronized (CACHE) {
                           var12xx = CACHE.pending.remove(var9x);
                           if (var9 && StudioConfig.aiQuotaCache && CACHE.epoch == var10x) {
                              CACHE.put(var9x, var11x);
                           }
                        }

                        if (var12xx != null) {
                           for (AiService.Callback var14x : var12xx) {
                              if (var14x != null) {
                                 deliver(var14x, AiRequestCache.defensiveCopy(var11x));
                              }
                           }
                        }
                     });
                  } catch (RejectedExecutionException var20) {
                     List<AiService.Callback> var22;
                     synchronized (CACHE) {
                        var22 = CACHE.pending.remove(var9x);
                     }

                     if (var22 != null) {
                        for (AiService.Callback var16 : var22) {
                           deliver(var16, new AiResult(null, var7.label, "Черга AI заповнена", ""));
                        }
                     }
                  }
               }
            }, var3);
         }
      }
   }

   private static AiResult run(AiProvider var0, List<Model> var1, String var2, StudioDocument var3, File[] var4, boolean var5, String var6, boolean var7) {
      try {
         if (var0 == AiProvider.HYBRID_AUTO && var7 && var3 != null && var4 == null) {
            AiResult var8 = exactLocalEdit(var3, var6);
            if (var8 != null) {
               return var8;
            }
         }

         return var5 ? refine(var0, var1, var2) : generate(var0, var1, var2, var3, var4);
      } catch (StackOverflowError | Exception var9) {
         return new AiResult(null, var0.label, "Не вдалося обробити запит", "");
      }
   }

   private static AiResult exactLocalEdit(StudioDocument var0, String var1) {
      String var2 = var1.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
      StudioDocument var3;
      switch (var2) {
         case "rotate":
         case "rotate 90":
         case "повернути":
         case "повернути на 90":
            var3 = AiWorkshop.copy(var0);
            var3.rotateY90();
            break;
         case "mirror x":
         case "дзеркало x":
         case "дзеркало х":
            var3 = AiWorkshop.copy(var0);
            var3.flipX();
            break;
         case "mirror z":
         case "дзеркало z":
            var3 = AiWorkshop.copy(var0);
            var3.flipZ();
            break;
         case "repair sealed holes":
         case "ремонт порожнин":
            return AiWorkshop.repair(var0);
         case "floor decor":
         case "декор підлоги":
            return HybridGeneration.floorEdit(var0);
         default:
            return null;
      }

      return new AiResult(var3, "Offline", "Локальний точний інструмент (Hybrid) · " + summary(var3), "");
   }

   private static void enqueue(ExecutorService var0, Runnable var1, AiService.Callback var2) {
      try {
         var0.execute(var1);
      } catch (RejectedExecutionException var4) {
         deliver(var2, new AiResult(null, "AI", "Черга AI заповнена", ""));
      }
   }

   private static void deliver(AiService.Callback var0, AiResult var1) {
      if (var0 != null) {
         try {
            var0.onComplete(var1);
         } catch (RuntimeException var3) {
         }
      }
   }

   private static AiResult refine(AiProvider var0, List<Model> var1, String var2) {
      AiResult var3 = generate(var0, var1, var2 + "\nARCHITECT: structural shell, floors, load-bearing frame, and circulation.", null, null);
      if (var3.document != null && !"Offline".equals(var3.source)) {
         String var4 = "Архітектор: OK";
         String var5 = var3.rawJson;

         for (String[] var9 : new String[][]{
            {"Інтер’єр", "INTERIOR DESIGNER: add realistic functional rooms, openings, furnishings, stairs. Preserve shell."},
            {"Освітлення", "LIGHTING AND DETAIL DESIGNER: add lighting, facade detail, trims. Preserve shell and circulation."}
         }) {
            AiResult var10 = generate(
               var0,
               var1,
               "Original brief: " + var2 + "\n" + var9[1] + "\nPrevious plan: " + var5.substring(0, Math.min(var5.length(), 20000)),
               var3.document,
               null
            );
            if (var10.document == null || "Offline".equals(var10.source)) {
               var4 = var4 + " / " + var9[0] + ": пропущено (" + var10.message + ")";
               break;
            }

            var3 = var10;
            var5 = var5 + "\n" + var10.rawJson;
            var4 = var4 + " / " + var9[0] + ": OK";
         }

         return new AiResult(var3.document, var3.source, var4 + " · " + var3.message, var3.rawJson);
      } else {
         return var3;
      }
   }

   private static AiResult generate(AiProvider var0, List<Model> var1, String var2, StudioDocument var3, File[] var4) {
      if (var0 != AiProvider.OFFLINE_ONLY && var0 != AiProvider.HYBRID_AUTO) {
         String var5 = var3 == null ? var2 : var3.describeForAi() + "\nEDIT ONLY: " + var2;
         String var6 = "";

         for (Model var8 : var1) {
            try {
               String var9 = var8.completeImages(var5, var4);
               StudioDocument var10 = DslCompiler.compile(var9, var3);
               return new AiResult(
                  var10,
                  var8.provider.label + " / " + var8.ansDisplayModel(),
                  (var6.isEmpty() ? "" : var6 + " → ") + (var8.notice.isEmpty() ? "" : var8.notice + " → ") + summary(var10),
                  var9
               );
            } catch (Exception var11) {
               var6 = var6
                  + (var6.isEmpty() ? "" : " / ")
                  + var8.provider.label
                  + " · "
                  + (
                     var11 instanceof Model.Failure
                        ? var11.getMessage()
                        : (
                           var11 instanceof SocketTimeoutException
                              ? "час очікування вичерпано"
                              : (var11 instanceof IOException ? "помилка з’єднання" : "некоректний план блоків")
                        )
                  );
            }
         }

         if (var4 != null) {
            return new AiResult(null, var0.label, var6.isEmpty() ? "Фото потребує сумісного AI-провайдера" : var6, "");
         } else if (var0 != AiProvider.OFFLINE_ONLY && var0 != AiProvider.HYBRID_AUTO) {
            return new AiResult(null, var0.label, var6, "");
         } else {
            if (var3 != null) {
               StudioDocument var13 = new StudioDocument(var3.getName(), 1, 1, 1);
               var13.restoreSnapshot(var3.createSnapshot());
               var3 = var13;
               String var14 = var2.toLowerCase(Locale.ROOT);
               if (var14.contains("освіт") || var14.contains("світл") || var14.contains("light")) {
                  var13.autoLight(6);
               } else if (!var14.contains("повер") && !var14.contains("rotate")) {
                  if (!var14.contains("дзеркал") && !var14.contains("mirror")) {
                     return new AiResult(null, "Offline", var6 + " Офлайн: освітлення, повернути, дзеркало X/Z", "");
                  }

                  if (var14.contains("z")) {
                     var13.flipZ();
                  } else {
                     var13.flipX();
                  }
               } else {
                  var13.rotateY90();
               }
            } else {
               var3 = OfflinePresetLibrary.generateByPrompt(var2);
            }

            return new AiResult(var3, "Offline", (var6.isEmpty() ? "" : var6 + " → ") + summary(var3), "");
         }
      } else {
         return HybridGeneration.generate(var0, var1, var2, var3, var4);
      }
   }

   private static String summary(StudioDocument var0) {
      return var0.getName() + " [" + var0.getWidth() + "×" + var0.getHeight() + "×" + var0.getLength() + "]";
   }

   public interface Callback {
      void onComplete(AiResult var1);
   }
}
