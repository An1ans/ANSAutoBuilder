package com.ans.autobuilder.server;

import com.ans.autobuilder.network.*;
import io.netty.buffer.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;

public class JournalTest {
   static BuildJournal.Entry entry(String player, int dim, int x, int z) {
      BuildJournal.Entry e = new BuildJournal.Entry();
      e.start = 1; e.end = 2; e.player = player; e.project = "Дім\tз\nтабом"; e.dim = dim;
      e.x1 = x; e.x2 = x + 10; e.z1 = z; e.z2 = z + 10; e.y1 = 4; e.y2 = 9; e.placed = 5; e.total = 7; e.status = BuildJournal.DONE;
      return e;
   }

   static void check(boolean ok, String what) {
      if (!ok) throw new AssertionError(what);
   }

   static int count(String name, int dim, int x, int z, int r) {
      return BuildJournal.find(new ArrayList<BuildJournal.Entry>(), name, dim, x, z, r).size();
   }

   public static void main(String[] args) throws Exception {
      File dir = Files.createTempDirectory(Paths.get("."), "journal").toFile();
      BuildJournal.load(dir);
      BuildJournal.add(entry("Alice", 0, 100, -50));
      BuildJournal.add(entry("Bob", 7, 100, -50));
      // A crash cut this line; the next record must survive.
      Files.write(new File(dir, "journal.tsv").toPath(), "123\tCar".getBytes("UTF-8"), StandardOpenOption.APPEND);
      BuildJournal.add(entry("Carol", 0, 5000, 5000));
      BuildJournal.unload();
      check(count("", 0, 0, 0, -1) == 0, "unloaded");
      BuildJournal.load(dir);
      check(count("", 0, 0, 0, -1) == 3, "reloaded with a broken line");
      check(count("ali", 0, 0, 0, -1) == 1, "name, any case");
      check(count("", 0, 105, -45, 0) == 1, "inside the box, other dimension left out");
      check(count("", 0, 95, -45, 4) == 0 && count("", 0, 95, -45, 5) == 1, "radius edge");
      check(count("", 0, Integer.MAX_VALUE, 0, 30000000) == 0, "no overflow");
      List<BuildJournal.Entry> all = BuildJournal.find(new ArrayList<BuildJournal.Entry>(), "", 0, 0, 0, -1);
      check(all.get(0).player.equals("Carol") && all.get(2).project.equals("Дім з табом"), "newest first, clean text");

      ByteBuf b = Unpooled.buffer();
      new PacketJournalPage(1, 3, all).toBytes(b);
      PacketJournalPage p = new PacketJournalPage();
      p.fromBytes(b);
      check(p.rows.size() == 3 && p.found == 3 && p.rows.get(0).line().equals(all.get(0).line()) && !b.isReadable(), "page packet");

      Map<String, Integer> needed = new LinkedHashMap<>();
      needed.put("1:0", 64);
      b = Unpooled.buffer();
      new PacketOrderMaterials(true, 5L, needed).toBytes(b);
      PacketOrderMaterials o = new PacketOrderMaterials();
      o.fromBytes(b);
      check(o.needed.equals(needed) && o.hasMeKey && o.meSecurityKey == 5L, "order packet");
      for (int bad : new int[] {0, -1, PacketOrderMaterials.MAX_COUNT + 1}) {
         needed.put("1:0", bad);
         b = Unpooled.buffer();
         new PacketOrderMaterials(true, 5L, needed).toBytes(b);
         try {
            new PacketOrderMaterials().fromBytes(b);
            throw new AssertionError("bad count " + bad);
         } catch (IllegalArgumentException expected) {
         }
      }

      for (int i = 0; i < BuildJournal.MAX + 5; i++) BuildJournal.add(entry("P" + i, 0, 0, 0));
      check(count("", 0, 0, 0, -1) == BuildJournal.MAX, "limit holds without a restart");
      BuildJournal.load(dir);
      check(count("", 0, 0, 0, -1) == BuildJournal.MAX, "old records dropped");
      BuildJournal.load(dir);
      check(count("", 0, 0, 0, -1) == BuildJournal.MAX, "trimmed file reads back");
      System.out.println("journal OK");
   }
}
