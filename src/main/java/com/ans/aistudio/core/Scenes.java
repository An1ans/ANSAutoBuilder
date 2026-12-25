package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import com.ans.aistudio.StudioConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;

/**
 * The schemes open in the editor, like tabs of a browser. Each has its own undo history and camera and is written
 * to disk by itself, so nothing is lost when the game closes. Client thread only, except for the writing.
 */
public final class Scenes {
   public static final int LIMIT = 16;
   private static final int CLOSED = 10;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static Scenes shared;

   /** One tab. The fields up to the blank line are what the list on disk holds. */
   public static final class Scene {
      String id = Long.toString(System.currentTimeMillis(), 36) + UUID.randomUUID().toString().substring(0, 4);
      String name = "";
      /** Project this scheme was opened from or saved to, or an empty string. */
      public String project = "";
      public float yaw = 38, pitch = 28, zoom = 1, panX, panY;

      private transient StudioDocument doc;
      private transient long saved = -1;
      private transient long versionAt = System.currentTimeMillis(), versionOf = -1;

      public String title() {
         return doc == null ? name : doc.getName();
      }

      /** Null until the tab is shown for the first time after a restart. */
      public StudioDocument document() {
         return doc;
      }

      /** The project already holds the scheme as it is now. */
      public void versioned() {
         versionAt = System.currentTimeMillis();
         versionOf = doc == null ? -1 : doc.revision();
      }
   }

   private static final class Index {
      int active;
      List<Scene> tabs = new ArrayList<>(), closed = new ArrayList<>();
   }

   private final ExecutorService io = Executors.newSingleThreadExecutor(Scenes::writer);
   private final Path folder;
   private Index index = new Index();
   private boolean changed;
   private String note = "";

   Scenes(Path folder) {
      this.folder = folder;
      Path file = folder.resolve("scenes.json");
      if (!Files.isRegularFile(file)) return;
      try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
         Index read = GSON.fromJson(in, Index.class);
         if (read != null && read.tabs != null && read.closed != null) index = read;
         index.tabs.removeIf(Scenes::broken);
         index.closed.removeIf(Scenes::broken);
      } catch (IOException | RuntimeException e) {
         AnsAiStudio.LOG.warn("The list of open schemes cannot be read", e);
      }
   }

   private static Thread writer(Runnable work) {
      Thread thread = new Thread(work, "ANS scenes");
      thread.setDaemon(true);
      return thread;
   }

   private static boolean broken(Scene s) {
      return s == null || s.id == null || !s.id.matches("[0-9a-z]{4,24}") || s.name == null || s.project == null;
   }

   public static Scenes get() {
      if (shared == null) {
         shared = new Scenes(new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio/scenes").toPath());
         Runtime.getRuntime().addShutdownHook(new Thread(shared::flush, "ANS scenes exit"));
      }
      return shared;
   }

   public List<Scene> tabs() {
      if (index.tabs.isEmpty()) add(blank());
      return index.tabs;
   }

   public int activeIndex() {
      return index.active = Math.max(0, Math.min(tabs().size() - 1, index.active));
   }

   public Scene activeScene() {
      Scene scene = tabs().get(activeIndex());
      while (scene.doc == null && !load(scene)) {
         // A mod is missing or the file is damaged. The file stays, so the tab can be reopened later.
         note = "«" + scene.name + "» не відкрилась: бракує мода або файл пошкоджений. Копія лишилась у закритих вкладках";
         index.tabs.remove(scene);
         index.closed.add(0, scene);
         changed = true;
         scene = tabs().get(activeIndex());
      }
      return scene;
   }

   /** The scheme everything works with. Never null. */
   public StudioDocument active() {
      return activeScene().doc;
   }

   /** Something to tell the player, once. */
   public String takeNote() {
      String text = note;
      note = "";
      return text;
   }

   private static StudioDocument blank() {
      return new StudioDocument("Нова схема", StudioConfig.defaultWidth, StudioConfig.defaultHeight, StudioConfig.defaultLength);
   }

   private Scene add(StudioDocument doc) {
      Scene scene = new Scene();
      scene.doc = doc;
      scene.name = doc.getName();
      index.tabs.add(scene);
      index.active = index.tabs.size() - 1;
      changed = true;
      return scene;
   }

   private static boolean untouched(Scene scene) {
      return scene.doc != null && scene.project.isEmpty() && !scene.doc.canUndo() && !scene.doc.canRedo() && empty(scene.doc);
   }

   private static boolean empty(StudioDocument doc) {
      for (int y = 0; y < doc.getHeight(); y++)
         for (int z = 0; z < doc.getLength(); z++)
            for (int x = 0; x < doc.getWidth(); x++) if (!doc.getBlock(x, y, z).isAir()) return false;
      return true;
   }

   /**
    * Shows a scheme in a tab of its own and makes it the active one. An empty tab is reused. With no room for one
    * more tab the scheme replaces the active one, and undo brings that back.
    */
   public Scene open(StudioDocument doc) {
      for (int i = 0; i < tabs().size(); i++) {
         if (index.tabs.get(i).doc == doc) {
            select(i);
            return activeScene();
         }
      }
      Scene now = activeScene();
      if (untouched(now)) {
         index.tabs.remove(now);
         delete(now);
         int at = index.active;
         Scene scene = add(doc.copy());
         index.tabs.remove(scene);
         index.tabs.add(index.active = Math.min(at, index.tabs.size()), scene);
         return scene;
      }
      if (index.tabs.size() >= LIMIT) {
         now.doc.acceptGenerated(doc);
         now.project = "";
         note = "Відкрито вже " + LIMIT + " вкладок, тож схема стала на місце поточної. Стару поверне Ctrl+Z";
         return now;
      }
      return add(doc.copy());
   }

   public void select(int at) {
      if (at < 0 || at >= tabs().size()) return;
      index.active = at;
      changed = true;
   }

   public void close(int at) {
      if (at < 0 || at >= tabs().size()) return;
      Scene scene = index.tabs.remove(at);
      if (at < index.active) index.active--;
      changed = true;
      if (untouched(scene)) {
         delete(scene);
      } else {
         save(scene);
         version(scene);
         scene.name = scene.title();
         // The last closed tab keeps its undo history until the next one is closed.
         for (Scene old : index.closed) old.doc = null;
         index.closed.add(0, scene);
         while (index.closed.size() > CLOSED) delete(index.closed.remove(CLOSED));
      }
      activeIndex();
   }

   public boolean hasClosed() {
      return !index.closed.isEmpty();
   }

   public String lastClosed() {
      return hasClosed() ? index.closed.get(0).title() : "";
   }

   /** Brings the last closed tab back. */
   public boolean reopen() {
      if (!hasClosed() || index.tabs.size() >= LIMIT) return false;
      Scene scene = index.closed.remove(0);
      index.tabs.add(scene);
      index.active = index.tabs.size() - 1;
      changed = true;
      return activeScene() == scene;
   }

   /** The tab a project is open in, or -1. */
   public int find(String project) {
      for (int i = 0; i < tabs().size(); i++) if (index.tabs.get(i).project.equals(project)) return i;
      return -1;
   }

   private Path file(Scene scene) {
      return folder.resolve(scene.id + ".ans");
   }

   private boolean load(Scene scene) {
      try {
         waitForWriting();
         scene.doc = Recovery.read(file(scene).toFile());
         scene.saved = scene.versionOf = scene.doc.revision();
         return true;
      } catch (IOException | RuntimeException e) {
         AnsAiStudio.LOG.warn("Scheme " + scene.name + " cannot be read", e);
         return false;
      }
   }

   /** The file asked for may still be in the queue. */
   private void waitForWriting() {
      try {
         io.submit(() -> { }).get(20, TimeUnit.SECONDS);
      } catch (Exception e) {
         AnsAiStudio.LOG.warn("Writing of schemes is slow", e);
      }
   }

   private void delete(Scene scene) {
      Path file = file(scene);
      io.execute(() -> {
         try {
            Files.deleteIfExists(file);
         } catch (IOException e) {
            AnsAiStudio.LOG.warn("Old scheme stays on disk", e);
         }
      });
   }

   private void save(Scene scene) {
      if (scene.doc == null || scene.saved == scene.doc.revision()) return;
      long revision = scene.saved = scene.doc.revision();
      StudioDocument.Snapshot snapshot = scene.doc.createSnapshot();
      String name = scene.name = scene.doc.getName();
      io.execute(() -> {
         try {
            Recovery.write(file(scene), name, snapshot);
         } catch (IOException | RuntimeException e) {
            AnsAiStudio.LOG.error("Scheme " + name + " is not saved", e);
            if (scene.saved == revision) scene.saved = -1;
         }
      });
      changed = true;
   }

   /** A scheme that belongs to a project leaves a version there by itself. */
   private void version(Scene scene) {
      if (scene.doc == null || scene.project.isEmpty() || scene.versionOf == scene.doc.revision()) return;
      scene.versioned();
      StudioDocument.Snapshot snapshot = scene.doc.createSnapshot();
      String project = scene.project;
      io.execute(() -> {
         try {
            StudioProjects.shared().autoVersion(project, snapshot);
         } catch (IOException | RuntimeException e) {
            AnsAiStudio.LOG.warn("No automatic version for project " + project, e);
         }
      });
   }

   /** Called every few seconds: writes what has changed. */
   public void autosave() {
      long now = System.currentTimeMillis();
      for (Scene scene : index.tabs) {
         save(scene);
         if (now - scene.versionAt > 300000L) version(scene);
      }
      if (changed) {
         changed = false;
         byte[] json = GSON.toJson(index).getBytes(StandardCharsets.UTF_8);
         io.execute(() -> {
            try {
               StudioPersistence.writeAtomic(folder.resolve("scenes.json"), json);
            } catch (IOException e) {
               AnsAiStudio.LOG.error("The list of open schemes is not saved", e);
            }
         });
      }
   }

   /** Everything on disk before the game is gone. */
   private void flush() {
      changed = true;
      autosave();
      io.shutdown();
      try {
         io.awaitTermination(20, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      }
   }
}
