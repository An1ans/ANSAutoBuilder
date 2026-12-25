package com.ans.aistudio.ai;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiHttp.Failure;
import com.ans.aistudio.ai.AiHttp.Trouble;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Properties;

/** Counts requests and tokens; the daily caps apply to requests made with the player's own keys. */
public final class AiQuota {
   private static Path file;
   private static String day = "";
   private static long dayRequests, dayTokens, sessionRequests, sessionTokens, keyRequests, keyTokens;

   private AiQuota() {
   }

   public static synchronized void configure(File config) {
      file = config == null ? null : config.toPath().toAbsolutePath().resolveSibling("ans_ai_usage.properties");
      day = "";
      sessionRequests = sessionTokens = keyRequests = keyTokens = 0;
   }

   /** Must be called before a request leaves. Two running games share the file but not the memory: shortcut: the cap is then per game, add a file lock if it matters. */
   static synchronized void reserve(AiProvider provider) throws Failure {
      if (provider.metered()) {
         today();
         if (StudioConfig.aiDailyRequests > 0 && dayRequests >= StudioConfig.aiDailyRequests) throw new Failure(Trouble.STOPPED, "досягнуто твого денного ліміту запитів (" + StudioConfig.aiDailyRequests + ")");
         if (StudioConfig.aiDailyTokens > 0 && dayTokens >= StudioConfig.aiDailyTokens) throw new Failure(Trouble.STOPPED, "досягнуто твого денного ліміту токенів (" + StudioConfig.aiDailyTokens + ")");
         dayRequests++;
         // A cap that is forgotten on restart is no cap.
         if (!save() && StudioConfig.aiDailyRequests + StudioConfig.aiDailyTokens > 0) throw new Failure(Trouble.STOPPED, "не вдалося записати лічильник, тому ліміт не діє. Запит не надіслано");
         keyRequests++;
      }
      sessionRequests++;
   }

   static synchronized void spent(AiProvider provider, int in, int out) {
      sessionTokens += in + out;
      if (provider.metered()) {
         today();
         keyTokens += in + out;
         dayTokens += in + out;
         save();
      }
   }

   private static void today() {
      String now = LocalDate.now().toString();
      if (now.equals(day)) return;
      boolean first = day.isEmpty();
      day = now;
      dayRequests = dayTokens = 0;
      if (first && file != null && Files.exists(file)) {
         Properties saved = new Properties();
         try (InputStream in = Files.newInputStream(file)) {
            saved.load(in);
            if (now.equals(saved.getProperty("day"))) {
               dayRequests = Math.max(0, Long.parseLong(saved.getProperty("requests", "0")));
               dayTokens = Math.max(0, Long.parseLong(saved.getProperty("tokens", "0")));
            }
         } catch (IOException | IllegalArgumentException exception) {
            // Broken file: start the day from zero, the next save replaces it.
         }
      }
   }

   private static boolean save() {
      if (file == null) return false;
      Properties data = new Properties();
      data.setProperty("day", day);
      data.setProperty("requests", "" + dayRequests);
      data.setProperty("tokens", "" + dayTokens);
      try {
         Path temp = file.resolveSibling(file.getFileName() + ".tmp");
         try (OutputStream out = Files.newOutputStream(temp)) {
            data.store(out, null);
         }
         Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
         return true;
      } catch (IOException exception) {
         return false;
      }
   }

   public static synchronized String session() {
      return "За сесію: " + sessionRequests + " запитів, " + sessionTokens + " токенів";
   }

   public static synchronized String keys() {
      today();
      return "З твоїми ключами: сесія " + keyRequests + " / " + keyTokens + " ток., сьогодні " + dayRequests + " / " + dayTokens + " ток.";
   }
}
