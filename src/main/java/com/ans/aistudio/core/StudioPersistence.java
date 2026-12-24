package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class StudioPersistence {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private StudioPersistence() {
   }

   private static File getDir() {
      File var0 = new File(Minecraft.func_71410_x().field_71412_D, "config/ans_ai_studio");
      if (!var0.exists()) {
         var0.mkdirs();
      }

      return var0;
   }

   static void writeAtomic(Path var0, byte[] var1) throws IOException {
      Path var2 = var0.toAbsolutePath().getParent();
      Files.createDirectories(var2);
      Path var3 = Files.createTempFile(var2, ".ans-studio-", ".tmp");

      try {
         Files.write(var3, var1);

         try {
            Files.move(var3, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var8) {
            Files.move(var3, var0, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var3);
      }
   }

   public static void saveChat(List<StudioPersistence.SavedChatLine> var0) {
      try {
         JsonArray var1 = new JsonArray();
         int var2 = Math.max(0, var0.size() - 100);

         for (int var3 = var2; var3 < var0.size(); var3++) {
            StudioPersistence.SavedChatLine var4 = (StudioPersistence.SavedChatLine)var0.get(var3);
            JsonObject var5 = new JsonObject();
            var5.addProperty("u", var4.isUser);
            var5.addProperty("t", var4.text);
            var5.addProperty("c", var4.color);
            var1.add(var5);
         }

         File var7 = new File(getDir(), "chat_history.json");
         writeAtomic(var7.toPath(), GSON.toJson(var1).getBytes(StandardCharsets.UTF_8));
      } catch (Exception var6) {
         AnsAiStudio.LOG.warn("Failed to save chat history", var6);
      }
   }

   public static List<StudioPersistence.SavedChatLine> loadChat() {
      ArrayList var0 = new ArrayList();

      try {
         File var1 = new File(getDir(), "chat_history.json");
         if (!var1.exists()) {
            return var0;
         }

         String var2 = new String(Files.readAllBytes(var1.toPath()), StandardCharsets.UTF_8);

         for (JsonElement var5 : new JsonParser().parse(var2).getAsJsonArray()) {
            JsonObject var6 = var5.getAsJsonObject();
            var0.add(new StudioPersistence.SavedChatLine(var6.get("u").getAsBoolean(), var6.get("t").getAsString(), var6.get("c").getAsInt()));
         }
      } catch (Exception var7) {
      }

      return var0;
   }

   public static void addRecent(String var0) {
      if (var0 != null && !var0.trim().isEmpty()) {
         List<String> var1 = loadRecents();
         var1.remove(var0);
         var1.add(0, var0);

         while (var1.size() > 10) {
            var1.remove(var1.size() - 1);
         }

         try {
            JsonArray var2 = new JsonArray();

            for (String var4 : var1) {
               var2.add(new JsonPrimitive(var4));
            }

            File var6 = new File(getDir(), "recent_files.json");
            writeAtomic(var6.toPath(), GSON.toJson(var2).getBytes(StandardCharsets.UTF_8));
         } catch (Exception var5) {
         }
      }
   }

   public static List<String> loadRecents() {
      ArrayList var0 = new ArrayList();

      try {
         File var1 = new File(getDir(), "recent_files.json");
         if (!var1.exists()) {
            return var0;
         }

         String var2 = new String(Files.readAllBytes(var1.toPath()), StandardCharsets.UTF_8);

         for (JsonElement var5 : new JsonParser().parse(var2).getAsJsonArray()) {
            var0.add(var5.getAsString());
         }
      } catch (Exception var6) {
      }

      return var0;
   }

   public static void savePalette(String var0, BlockEntry[] var1) {
      if (var0 != null && !var0.trim().isEmpty() && var1 != null) {
         List<StudioPersistence.NamedPalette> var2 = loadPalettes();
         String[] var3 = new String[10];

         for (int var4 = 0; var4 < 10; var4++) {
            var3[var4] = var4 < var1.length && var1[var4] != null ? var1[var4].getSpec() : "minecraft:stonebrick";
         }

         var2.removeIf(var1x -> var1x.name.equalsIgnoreCase(var0.trim()));
         var2.add(new StudioPersistence.NamedPalette(var0.trim(), var3));

         try {
            JsonArray var14 = new JsonArray();

            for (StudioPersistence.NamedPalette var6 : var2) {
               JsonObject var7 = new JsonObject();
               var7.addProperty("name", var6.name);
               JsonArray var8 = new JsonArray();

               for (String var12 : var6.specs) {
                  var8.add(new JsonPrimitive(var12));
               }

               var7.add("slots", var8);
               var14.add(var7);
            }

            File var15 = new File(getDir(), "palettes.json");
            writeAtomic(var15.toPath(), GSON.toJson(var14).getBytes(StandardCharsets.UTF_8));
         } catch (Exception var13) {
         }
      }
   }

   public static List<StudioPersistence.NamedPalette> loadPalettes() {
      ArrayList var0 = new ArrayList();

      try {
         File var1 = new File(getDir(), "palettes.json");
         if (!var1.exists()) {
            var0.add(
               new StudioPersistence.NamedPalette(
                  "GTNH Цех",
                  new String[]{
                     "minecraft:iron_block",
                     "minecraft:stonebrick",
                     "minecraft:obsidian",
                     "minecraft:glass",
                     "minecraft:glowstone",
                     "minecraft:quartz_block",
                     "minecraft:stained_hardened_clay:15",
                     "minecraft:stained_hardened_clay:9",
                     "minecraft:cobblestone",
                     "minecraft:fence"
                  }
               )
            );
            var0.add(
               new StudioPersistence.NamedPalette(
                  "База / Дім",
                  new String[]{
                     "minecraft:quartz_block",
                     "minecraft:planks:0",
                     "minecraft:planks:1",
                     "minecraft:log:0",
                     "minecraft:glass",
                     "minecraft:brick_block",
                     "minecraft:stonebrick",
                     "minecraft:glowstone",
                     "minecraft:stone_slab",
                     "minecraft:fence"
                  }
               )
            );
            return var0;
         }

         String var2 = new String(Files.readAllBytes(var1.toPath()), StandardCharsets.UTF_8);

         for (JsonElement var5 : new JsonParser().parse(var2).getAsJsonArray()) {
            JsonObject var6 = var5.getAsJsonObject();
            JsonArray var7 = var6.getAsJsonArray("slots");
            String[] var8 = new String[10];

            for (int var9 = 0; var9 < 10; var9++) {
               var8[var9] = var7 != null && var9 < var7.size() ? var7.get(var9).getAsString() : "minecraft:stonebrick";
            }

            var0.add(new StudioPersistence.NamedPalette(var6.get("name").getAsString(), var8));
         }
      } catch (Exception var10) {
      }

      return var0;
   }

   public static String exportBom(StudioDocument var0, StudioStats var1) {
      StringBuilder var2 = new StringBuilder();
      var2.append("=== BOM: ")
         .append(var0.getName())
         .append(" (")
         .append(var0.getWidth())
         .append("x")
         .append(var0.getHeight())
         .append("x")
         .append(var0.getLength())
         .append(") ===\n");
      var2.append("Всього блоків: ").append(var1.solidBlocks).append("\n\n");

      for (StudioStats.MaterialCount var4 : var1.materials) {
         int var5 = var4.count / 64;
         int var6 = var4.count % 64;
         var2.append(String.format("- %s (%s): %d (%d ст. + %d)\n", var4.entry.getDisplayName(), var4.entry.getSpec(), var4.count, var5, var6));
      }

      String var9 = var2.toString();

      try {
         File var10 = new File(getDir(), "bom_" + var0.getName().replaceAll("[^a-zA-Z0-9._-]", "_") + ".txt");
         Files.write(var10.toPath(), var9.getBytes(StandardCharsets.UTF_8));
      } catch (Exception var8) {
      }

      try {
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(var9), null);
      } catch (Exception var7) {
      }

      return var9;
   }

   public static class NamedPalette {
      public String name;
      public String[] specs;

      public NamedPalette(String var1, String[] var2) {
         this.name = var1;
         this.specs = var2;
      }
   }

   public static class SavedChatLine {
      public boolean isUser;
      public String text;
      public int color;

      public SavedChatLine(boolean var1, String var2, int var3) {
         this.isUser = var1;
         this.text = var2;
         this.color = var3;
      }
   }
}
