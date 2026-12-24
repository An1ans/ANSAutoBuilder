package com.ans.autobuilder.builder;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
public class LimitsTest {
   public static void main(String[] args) throws Exception {
      OutstandingCrafts crafts = new OutstandingCrafts();
      crafts.submitted(1, 2, 0L);
      crafts.consumed(1);
      if (!crafts.pending(1, 1L) || crafts.pending(1, OutstandingCrafts.COOLDOWN_MS)) throw new AssertionError();
      crafts.consumed(1);
      if (crafts.pending(1, 1L)) throw new AssertionError();

      // 100 nested compounds, over the depth budget.
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      DataOutputStream out = new DataOutputStream(bytes);
      for (int i = 0; i < 100; i++) { out.writeByte(10); out.writeUTF(""); }
      for (int i = 0; i < 100; i++) out.writeByte(0);
      File file = Files.createTempFile(Paths.get("."), "deep", ".nbt").toFile();
      Files.write(file.toPath(), bytes.toByteArray());
      Method read = Class.forName("com.ans.autobuilder.format.MultiFormatLoader").getDeclaredMethod("readNbtFile", File.class);
      read.setAccessible(true);
      try {
         read.invoke(null, file);
         throw new AssertionError("depth");
      } catch (InvocationTargetException expected) {
         if (!(expected.getCause() instanceof IOException)) throw new AssertionError(expected);
      }
      System.out.println("limits OK");
   }
}
