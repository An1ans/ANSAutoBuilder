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
      File minecraft5 = new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio");
      if (!minecraft5.exists()) {
         minecraft5.mkdirs();
      }

      return minecraft5;
   }

   static void writeAtomic(Path path7, byte[] byteArray8) throws IOException {
      Path parent3 = path7.toAbsolutePath().getParent();
      Files.createDirectories(parent3);
      Path path8 = Files.createTempFile(parent3, ".ans-studio-", ".tmp");

      try {
         Files.write(path8, byteArray8);

         try {
            Files.move(path8, path7, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException4) {
            Files.move(path8, path7, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(path8);
      }
   }

   public static void saveChat(List<StudioPersistence.SavedChatLine> list12) {
      try {
         JsonArray jsonArray5 = new JsonArray();
         int value239 = Math.max(0, list12.size() - 100);

         for (int index306 = value239; index306 < list12.size(); index306++) {
            StudioPersistence.SavedChatLine savedChatLine = (StudioPersistence.SavedChatLine)list12.get(index306);
            JsonObject jsonObject20 = new JsonObject();
            jsonObject20.addProperty("u", savedChatLine.isUser);
            jsonObject20.addProperty("t", savedChatLine.text);
            jsonObject20.addProperty("c", savedChatLine.color);
            jsonArray5.add(jsonObject20);
         }

         File dir2 = new File(getDir(), "chat_history.json");
         writeAtomic(dir2.toPath(), GSON.toJson(jsonArray5).getBytes(StandardCharsets.UTF_8));
      } catch (Exception exception5) {
         AnsAiStudio.LOG.warn("Failed to save chat history", exception5);
      }
   }

   public static List<StudioPersistence.SavedChatLine> loadChat() {
      ArrayList arrayList8 = new ArrayList();

      try {
         File dir2 = new File(getDir(), "chat_history.json");
         if (!dir2.exists()) {
            return arrayList8;
         }

         String string96 = new String(Files.readAllBytes(dir2.toPath()), StandardCharsets.UTF_8);

         for (JsonElement jsonElement6 : new JsonParser().parse(string96).getAsJsonArray()) {
            JsonObject asJsonObject7 = jsonElement6.getAsJsonObject();
            arrayList8.add(new StudioPersistence.SavedChatLine(asJsonObject7.get("u").getAsBoolean(), asJsonObject7.get("t").getAsString(), asJsonObject7.get("c").getAsInt()));
         }
      } catch (Exception exception5) {
      }

      return arrayList8;
   }

   public static void addRecent(String string96) {
      if (string96 != null && !string96.trim().isEmpty()) {
         List<String> list12 = loadRecents();
         list12.remove(string96);
         list12.add(0, string96);

         while (list12.size() > 10) {
            list12.remove(list12.size() - 1);
         }

         try {
            JsonArray jsonArray5 = new JsonArray();

            for (String string97 : list12) {
               jsonArray5.add(new JsonPrimitive(string97));
            }

            File dir2 = new File(getDir(), "recent_files.json");
            writeAtomic(dir2.toPath(), GSON.toJson(jsonArray5).getBytes(StandardCharsets.UTF_8));
         } catch (Exception exception5) {
         }
      }
   }

   public static List<String> loadRecents() {
      ArrayList arrayList8 = new ArrayList();

      try {
         File dir2 = new File(getDir(), "recent_files.json");
         if (!dir2.exists()) {
            return arrayList8;
         }

         String string96 = new String(Files.readAllBytes(dir2.toPath()), StandardCharsets.UTF_8);

         for (JsonElement jsonElement6 : new JsonParser().parse(string96).getAsJsonArray()) {
            arrayList8.add(jsonElement6.getAsString());
         }
      } catch (Exception exception5) {
      }

      return arrayList8;
   }

   public static void savePalette(String string96, BlockEntry[] blockEntryArray2) {
      if (string96 != null && !string96.trim().isEmpty() && blockEntryArray2 != null) {
         List<StudioPersistence.NamedPalette> list12 = loadPalettes();
         String[] stringArray15 = new String[10];

         for (int index306 = 0; index306 < 10; index306++) {
            stringArray15[index306] = index306 < blockEntryArray2.length && blockEntryArray2[index306] != null ? blockEntryArray2[index306].getSpec() : "minecraft:stonebrick";
         }

         list12.removeIf(item6 -> item6.name.equalsIgnoreCase(string96.trim()));
         list12.add(new StudioPersistence.NamedPalette(string96.trim(), stringArray15));

         try {
            JsonArray jsonArray5 = new JsonArray();

            for (StudioPersistence.NamedPalette namedPalette : list12) {
               JsonObject jsonObject20 = new JsonObject();
               jsonObject20.addProperty("name", namedPalette.name);
               JsonArray jsonArray6 = new JsonArray();

               for (String string97 : namedPalette.specs) {
                  jsonArray6.add(new JsonPrimitive(string97));
               }

               jsonObject20.add("slots", jsonArray6);
               jsonArray5.add(jsonObject20);
            }

            File dir2 = new File(getDir(), "palettes.json");
            writeAtomic(dir2.toPath(), GSON.toJson(jsonArray5).getBytes(StandardCharsets.UTF_8));
         } catch (Exception exception5) {
         }
      }
   }

   public static List<StudioPersistence.NamedPalette> loadPalettes() {
      ArrayList arrayList8 = new ArrayList();

      try {
         File dir2 = new File(getDir(), "palettes.json");
         if (!dir2.exists()) {
            arrayList8.add(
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
            arrayList8.add(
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
            return arrayList8;
         }

         String string96 = new String(Files.readAllBytes(dir2.toPath()), StandardCharsets.UTF_8);

         for (JsonElement jsonElement6 : new JsonParser().parse(string96).getAsJsonArray()) {
            JsonObject asJsonObject7 = jsonElement6.getAsJsonObject();
            JsonArray asJsonArray3 = asJsonObject7.getAsJsonArray("slots");
            String[] stringArray15 = new String[10];

            for (int index306 = 0; index306 < 10; index306++) {
               stringArray15[index306] = asJsonArray3 != null && index306 < asJsonArray3.size() ? asJsonArray3.get(index306).getAsString() : "minecraft:stonebrick";
            }

            arrayList8.add(new StudioPersistence.NamedPalette(asJsonObject7.get("name").getAsString(), stringArray15));
         }
      } catch (Exception exception5) {
      }

      return arrayList8;
   }

   public static String exportBom(StudioDocument studioDocument30, StudioStats studioStats4) {
      StringBuilder stringBuilder8 = new StringBuilder();
      stringBuilder8.append("=== BOM: ")
         .append(studioDocument30.getName())
         .append(" (")
         .append(studioDocument30.getWidth())
         .append("x")
         .append(studioDocument30.getHeight())
         .append("x")
         .append(studioDocument30.getLength())
         .append(") ===\n");
      stringBuilder8.append("Всього блоків: ").append(studioStats4.solidBlocks).append("\n\n");

      for (StudioStats.MaterialCount materialCount : studioStats4.materials) {
         int value239 = materialCount.count / 64;
         int value240 = materialCount.count % 64;
         stringBuilder8.append(String.format("- %s (%s): %d (%d ст. + %d)\n", materialCount.entry.getDisplayName(), materialCount.entry.getSpec(), materialCount.count, value239, value240));
      }

      String string96 = stringBuilder8.toString();

      try {
         File name11 = new File(getDir(), "bom_" + studioDocument30.getName().replaceAll("[^a-zA-Z0-9._-]", "_") + ".txt");
         Files.write(name11.toPath(), string96.getBytes(StandardCharsets.UTF_8));
      } catch (Exception exception5) {
      }

      try {
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(string96), null);
      } catch (Exception exception6) {
      }

      return string96;
   }

   public static class NamedPalette {
      public String name;
      public String[] specs;

      public NamedPalette(String string96, String[] stringArray15) {
         this.name = string96;
         this.specs = stringArray15;
      }
   }

   public static class SavedChatLine {
      public boolean isUser;
      public String text;
      public int color;

      public SavedChatLine(boolean flag37, String string96, int value239) {
         this.isUser = flag37;
         this.text = string96;
         this.color = value239;
      }
   }
}
