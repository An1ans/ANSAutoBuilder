package com.ans.autobuilder.server;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.nbt.*;
public class LibraryStoreTest {
   public static void main(String[] args) throws Exception {
      File dir = Files.createTempDirectory(Paths.get("."), "test-").toFile();
      NBTTagCompound tag = new NBTTagCompound();
      NBTTagList size = new NBTTagList();
      for (int i = 0; i < 3; i++) size.appendTag(new NBTTagInt(1));
      tag.setTag("size", size);
      byte[] bytes = CompressedStreamTools.compress(tag);
      UUID author = UUID.randomUUID(), editor = UUID.randomUUID();
      PublicSchematicManager.Store store = new PublicSchematicManager.Store(dir);
      PublicSchematicManager.PublicEntry first = store.publish(author, "a", "x.nbt", "", 2, new String[]{editor.toString()}, bytes);
      store.editors(author, false, first.id, new String[]{editor.toString()});
      new DraftJournal(dir, first.id + ":1").append(0, 0, 0, 0, 16);
      if (drafts(dir) != 1) throw new AssertionError();
      store.publish(editor, false, "e", "x.nbt", "", 2, new String[0], bytes, first.id);
      if (drafts(dir) != 0) throw new AssertionError("superseded draft kept");
      if (!store.usage(author, false).contains(" 1/64") || !store.usage(editor, false).contains(" 1/64")) throw new AssertionError("quota");
      new DraftJournal(dir, first.id + ":1").append(0, 0, 0, 0, 16);
      if (!store.delete(author, false, first.id) || drafts(dir) != 0) throw new AssertionError("deleted draft kept");
      UUID player = UUID.randomUUID();
      if (!PublicSchematicManager.allowBytes(player, 33554432L, 0L) || PublicSchematicManager.allowBytes(player, 1L, 1L)
            || !PublicSchematicManager.allowBytes(player, 1L, 60000L)) throw new AssertionError("budget");
      System.out.println("library store OK");
   }
   private static int drafts(File dir) {
      return dir.listFiles((d, name) -> name.endsWith(".draft")).length;
   }
}
