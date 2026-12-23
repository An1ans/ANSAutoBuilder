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
   final LinkedHashMap<String, String> entries = new LinkedHashMap<>();
   String active = "";
   int preset = -1;
   boolean migrated;

   static String clean(String var0, int var1) {
      if (var0 == null) {
         return "";
      } else {
         var0 = var0.replaceAll("[\\p{Cntrl}&&[^\\t]]", " ").trim();
         return var0.substring(0, Math.min(var1, var0.length()));
      }
   }

   static PromptProfileLibrary read(Path var0) throws IOException {
      PromptProfileLibrary var1 = new PromptProfileLibrary();
      if (!Files.exists(var0)) {
         return var1;
      } else if (Files.size(var0) > 131072L) {
         throw new IOException("Oversize prompt profiles");
      } else {
         Properties var2 = new Properties();

         try (InputStream var3 = Files.newInputStream(var0)) {
            var2.load(var3);
         }

         try {
            int var17 = Integer.parseInt(var2.getProperty("preset", "-1"));
            var1.preset = var17 >= 0 && var17 < 40 ? var17 : -1;
         } catch (NumberFormatException var16) {
         }

         if (!"2".equals(var2.getProperty("format"))) {
            if (var2.containsKey("format")) {
               throw new IOException("Unsupported profile format");
            } else {
               String var20 = clean(var2.getProperty("custom"), 240);
               if (!var20.isEmpty()) {
                  var1.active = "Мій попередній промпт";
                  var1.entries.put(var1.active, var20);
                  var1.migrated = true;
               }

               return var1;
            }
         } else {
            for (int var18 = 0; var18 < 48; var18++) {
               String var21 = clean(var2.getProperty("name." + var18), 40);
               String var5 = clean(var2.getProperty("text." + var18), 240);
               if (!var21.isEmpty() && !var5.isEmpty() && var1.find(var21) == null) {
                  var1.entries.put(var21, var5);
               }
            }

            String var19 = var1.find(clean(var2.getProperty("active"), 40));
            var1.active = var19 == null ? "" : var19;
            return var1;
         }
      }
   }

   PromptProfileLibrary copy() {
      PromptProfileLibrary var1 = new PromptProfileLibrary();
      var1.entries.putAll(this.entries);
      var1.active = this.active;
      var1.preset = this.preset;
      return var1;
   }

   String find(String var1) {
      for (String var3 : this.entries.keySet()) {
         if (var3.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   boolean put(String var1, String var2, String var3) {
      String var4 = clean(var2, 40);
      String var5 = clean(var3, 240);
      String var6 = this.find(var4);
      if (!var4.isEmpty() && !var5.isEmpty() && (var6 == null || var6.equals(var1)) && (var1 != null || this.entries.size() < 48)) {
         if (var1 != null) {
            if (!this.entries.containsKey(var1)) {
               return false;
            }

            this.entries.remove(var1);
            if (this.active.equals(var1)) {
               this.active = var4;
            }
         }

         this.entries.put(var4, var5);
         return true;
      } else {
         return false;
      }
   }

   void delete(String var1) {
      this.entries.remove(var1);
      if (this.active.equals(var1)) {
         this.active = "";
      }
   }

   String chosen() {
      String var1 = this.entries.get(this.active);
      return var1 == null ? "" : var1;
   }

   void write(Path var1) throws IOException {
      Files.createDirectories(var1.getParent());
      Path var2 = Files.createTempFile(var1.getParent(), ".ans-detail-", ".tmp");

      try {
         Properties var3 = new Properties();
         var3.setProperty("format", "2");
         var3.setProperty("preset", Integer.toString(this.preset));
         var3.setProperty("active", this.active);
         int var4 = 0;

         for (Entry var6 : this.entries.entrySet()) {
            var3.setProperty("name." + var4, (String)var6.getKey());
            var3.setProperty("text." + var4, (String)var6.getValue());
            var4++;
         }

         try (OutputStream var28 = Files.newOutputStream(var2)) {
            var3.store(var28, "ANS AI Studio prompt profiles");
         }

         try {
            Files.move(var2, var1, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException var24) {
            Files.move(var2, var1, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var2);
      }
   }
}
