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
      store.publish(author, false, "a", "x.nbt", "", 2, new String[0], bytes, first.id);
      if (!store.usage(author, false).contains(" 2/64") || !store.usage(editor, false).contains(" 0/64")) throw new AssertionError("quota");
      if (!store.delete(author, false, first.id)) throw new AssertionError("delete");
      UUID player = UUID.randomUUID();
      if (!PublicSchematicManager.allowBytes(player, 33554432L, 0L) || PublicSchematicManager.allowBytes(player, 1L, 1L)
            || !PublicSchematicManager.allowBytes(player, 1L, 60000L)) throw new AssertionError("budget");
      System.out.println("library store OK");
   }
}
