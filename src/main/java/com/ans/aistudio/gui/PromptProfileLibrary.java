package com.ans.aistudio.gui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Properties;
import java.util.Map.Entry;

final class PromptProfileLibrary {
   static final int LIMIT = 48;
   static final int NAME = 40;
   static final int TEXT = 240;
   private final int limit;
   final LinkedHashMap<String, String> entries = new LinkedHashMap<>();
   String active = "";
   int preset = -1;
   boolean migrated;

   static String clean(String text, int index) {
      if (text == null) {
         return "";
      } else {
         text = text.replaceAll("[\\p{Cntrl}&&[^\\t]]", " ").trim();
         return text.substring(0, Math.min(index, text.length()));
      }
   }

   PromptProfileLibrary() {
      this(TEXT);
   }

   PromptProfileLibrary(int limit) {
      this.limit = limit;
   }

   static PromptProfileLibrary read(Path path) throws IOException {
      return read(path, TEXT);
   }

   static PromptProfileLibrary read(Path path, int limit) throws IOException {
      PromptProfileLibrary promptProfileLibrary = new PromptProfileLibrary(limit);
      if (!Files.exists(path)) {
         return promptProfileLibrary;
      } else if (Files.size(path) > 524288L) {
         throw new IOException("Oversize prompt profiles");
      } else {
         Properties properties = new Properties();

         try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
         }

         try {
            int parseInt2 = Integer.parseInt(properties.getProperty("preset", "-1"));
            promptProfileLibrary.preset = parseInt2 >= 0 && parseInt2 < 40 ? parseInt2 : -1;
         } catch (NumberFormatException numberFormatException) {
         }

         if (!"2".equals(properties.getProperty("format"))) {
            if (properties.containsKey("format")) {
               throw new IOException("Unsupported profile format");
            } else {
               String clean3 = clean(properties.getProperty("custom"), 240);
               if (!clean3.isEmpty()) {
                  promptProfileLibrary.active = "Мій попередній промпт";
                  promptProfileLibrary.entries.put(promptProfileLibrary.active, clean3);
                  promptProfileLibrary.migrated = true;
               }

               return promptProfileLibrary;
            }
         } else {
            for (int index = 0; index < 48; index++) {
               String clean4 = clean(properties.getProperty("name." + index), 40);
               String clean2 = clean(properties.getProperty("text." + index), limit);
               if (!clean4.isEmpty() && !clean2.isEmpty() && promptProfileLibrary.find(clean4) == null) {
                  promptProfileLibrary.entries.put(clean4, clean2);
               }
            }

            String find2 = promptProfileLibrary.find(clean(properties.getProperty("active"), 40));
            promptProfileLibrary.active = find2 == null ? "" : find2;
            return promptProfileLibrary;
         }
      }
   }

   PromptProfileLibrary copy() {
      PromptProfileLibrary promptProfileLibrary = new PromptProfileLibrary(this.limit);
      promptProfileLibrary.entries.putAll(this.entries);
      promptProfileLibrary.active = this.active;
      promptProfileLibrary.preset = this.preset;
      return promptProfileLibrary;
   }

   String find(String text) {
      for (String text2 : this.entries.keySet()) {
         if (text2.equalsIgnoreCase(text)) {
            return text2;
         }
      }

      return null;
   }

   boolean put(String text, String text2, String text3) {
      String clean2 = clean(text2, 40);
      String clean3 = clean(text3, this.limit);
      String find2 = this.find(clean2);
      if (!clean2.isEmpty() && !clean3.isEmpty() && (find2 == null || find2.equals(text)) && (text != null || this.entries.size() < 48)) {
         if (text != null) {
            if (!this.entries.containsKey(text)) {
               return false;
            }

            this.entries.remove(text);
            if (this.active.equals(text)) {
               this.active = clean2;
            }
         }

         this.entries.put(clean2, clean3);
         return true;
      } else {
         return false;
      }
   }

   void delete(String text) {
      this.entries.remove(text);
      if (this.active.equals(text)) {
         this.active = "";
      }
   }

   String chosen() {
      String get2 = this.entries.get(this.active);
      return get2 == null ? "" : get2;
   }

   void write(Path path) throws IOException {
      Files.createDirectories(path.getParent());
      Path tempFile = Files.createTempFile(path.getParent(), ".ans-detail-", ".tmp");

      try {
         Properties properties = new Properties();
         properties.setProperty("format", "2");
         properties.setProperty("preset", Integer.toString(this.preset));
         properties.setProperty("active", this.active);
         int index = 0;

         for (Entry entry : this.entries.entrySet()) {
            properties.setProperty("name." + index, (String)entry.getKey());
            properties.setProperty("text." + index, (String)entry.getValue());
            index++;
         }

         try (OutputStream outputStream = Files.newOutputStream(tempFile)) {
            properties.store(outputStream, "ANS AI Studio prompt profiles");
         }

         try {
            Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(tempFile);
      }
   }
}
