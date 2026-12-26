package com.ans.autobuilder.server;

import cpw.mods.fml.common.FMLLog;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Who built where and when: one line per ended build in the world folder. Server thread only. */
public final class BuildJournal {
   public static final int RUNNING = 0, DONE = 1, STOPPED = 2;
   static final int MAX = 10000;
   private static final List<Entry> ENTRIES = new ArrayList<>();
   private static File file;

   private BuildJournal() {
   }

   public static final class Entry {
      public long start, end;
      public String player = "", project = "";
      /** Lowest and highest corner of the blocks really placed. */
      public int dim, x1, y1, z1, x2, y2, z2, placed, total, status;

      String line() {
         return start + "\t" + end + "\t" + clean(player) + "\t" + clean(project) + "\t" + dim + "\t" + x1 + "\t" + y1 + "\t" + z1
            + "\t" + x2 + "\t" + y2 + "\t" + z2 + "\t" + placed + "\t" + total + "\t" + status;
      }

      static Entry parse(String line) {
         String[] p = line.split("\t", -1);
         if (p.length != 14) {
            return null;
         }
         try {
            Entry e = new Entry();
            e.start = Long.parseLong(p[0]);
            e.end = Long.parseLong(p[1]);
            e.player = p[2];
            e.project = p[3];
            e.dim = Integer.parseInt(p[4]);
            e.x1 = Integer.parseInt(p[5]);
            e.y1 = Integer.parseInt(p[6]);
            e.z1 = Integer.parseInt(p[7]);
            e.x2 = Integer.parseInt(p[8]);
            e.y2 = Integer.parseInt(p[9]);
            e.z2 = Integer.parseInt(p[10]);
            e.placed = Integer.parseInt(p[11]);
            e.total = Integer.parseInt(p[12]);
            e.status = Integer.parseInt(p[13]);
            return e;
         } catch (NumberFormatException ex) {
            return null;
         }
      }

      /** The box of the build comes within {@code radius} blocks of x, z in that dimension. */
      public boolean near(int inDim, int x, int z, int radius) {
         return dim == inDim && x >= (long)x1 - radius && x <= (long)x2 + radius && z >= (long)z1 - radius && z <= (long)z2 + radius;
      }

      public boolean by(String name) {
         return player.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT));
      }
   }

   private static String clean(String s) {
      return s.replaceAll("[\\t\\r\\n]", " ");
   }

   public static void load(File dir) {
      ENTRIES.clear();
      file = new File(dir, "journal.tsv");
      if (!file.exists()) {
         return;
      }
      try {
         // Decoded by hand: a half-written line must not make the whole journal unreadable.
         for (String line : new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).split("\n")) {
            Entry e = Entry.parse(line.trim());
            if (e != null) {
               ENTRIES.add(e);
            }
         }
         if (ENTRIES.size() > MAX) {
            ENTRIES.subList(0, ENTRIES.size() - MAX).clear();
            StringBuilder text = new StringBuilder();
            for (Entry e : ENTRIES) {
               text.append(e.line()).append('\n');
            }
            File tmp = new File(dir, "journal.tsv.tmp");
            Files.write(tmp.toPath(), text.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (IOException ex) {
         FMLLog.warning("[ANS] Cannot read the build journal: %s", ex);
      }
   }

   public static void unload() {
      ENTRIES.clear();
      file = null;
   }

   public static void add(Entry e) {
      ENTRIES.add(e);
      if (ENTRIES.size() > MAX) {
         ENTRIES.remove(0);
      }
      if (file != null) {
         try {
            // The leading line break closes a line cut off by a crash; empty lines are skipped on load.
            Files.write(file.toPath(), ("\n" + e.line() + "\n").getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException ex) {
            FMLLog.warning("[ANS] Cannot write the build journal: %s", ex);
         }
      }
   }

   /** Newest first. {@code radius} below 0 means any place. */
   public static List<Entry> find(List<Entry> running, String name, int dim, int x, int z, int radius) {
      List<Entry> all = new ArrayList<>(ENTRIES);
      all.addAll(running);
      List<Entry> found = new ArrayList<>();
      Collections.reverse(all);
      for (Entry e : all) {
         if (e.by(name) && (radius < 0 || e.near(dim, x, z, radius))) {
            found.add(e);
         }
      }
      return found;
   }
}
