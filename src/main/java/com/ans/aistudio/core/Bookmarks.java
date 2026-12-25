package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;

/** Starred blocks and mods of the block picker, one "block ..." or "mod ..." per line. */
public final class Bookmarks {
   private static Bookmarks shared;
   public final Set<String> blocks = new LinkedHashSet<>();
   public final Set<String> mods = new LinkedHashSet<>();
   private final Path file;

   Bookmarks(Path file) {
      this.file = file;
      if (!Files.isRegularFile(file)) return;
      try {
         for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.startsWith("block ")) blocks.add(line.substring(6).trim());
            else if (line.startsWith("mod ")) mods.add(line.substring(4).trim());
         }
      } catch (IOException e) {
         AnsAiStudio.LOG.warn("Bookmarks cannot be read", e);
      }
   }

   public static Bookmarks get() {
      if (shared == null) shared = new Bookmarks(new File(Minecraft.getMinecraft().mcDataDir, "config/ans_ai_studio/bookmarks.txt").toPath());
      return shared;
   }

   /** Adds or removes the star. */
   public void toggle(Set<String> set, String value) {
      if (!set.remove(value)) set.add(value);
      try {
         StudioPersistence.writeAtomic(file, String.join("\n", lines()).getBytes(StandardCharsets.UTF_8));
      } catch (IOException e) {
         AnsAiStudio.LOG.warn("Bookmarks cannot be saved", e);
      }
   }

   private Collection<String> lines() {
      List<String> out = new ArrayList<>();
      for (String mod : mods) out.add("mod " + mod);
      for (String block : blocks) out.add("block " + block);
      return out;
   }
}
