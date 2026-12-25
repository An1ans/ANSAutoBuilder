package com.ans.aistudio.core;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class Recovery {
   private static final ExecutorService io = Executors.newSingleThreadExecutor(item4 -> {
      Thread thread3 = new Thread(item4, "ANS recovery");
      thread3.setDaemon(true);
      return thread3;
   });
   public static volatile boolean busy;
   public static volatile boolean failed;

   public static void save(Path path3, StudioDocument studioDocument26) {
      if (!busy) {
         busy = true;
         failed = false;
         StudioDocument.Snapshot snapshot3 = studioDocument26.createSnapshot();
         String name7 = studioDocument26.getName();
         io.execute(() -> {
            try {
               write(path3.resolve(System.currentTimeMillis() + ".ans"), name7, snapshot3);
               File[] fileArray4 = files(path3);

               for (int index288 = 8; index288 < fileArray4.length; index288++) {
                  fileArray4[index288].delete();
               }
            } catch (Exception exception4) {
               failed = true;
            } finally {
               busy = false;
            }
         });
      }
   }

   /** Writes the whole file aside and only then puts it in place. */
   static void write(Path file, String name, StudioDocument.Snapshot snapshot) throws IOException {
      Files.createDirectories(file.getParent());
      Path part = file.resolveSibling(file.getFileName() + ".tmp");
      try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(part))))) {
         out.writeInt(1095652102);
         out.writeUTF(name);
         out.writeInt(snapshot.width);
         out.writeInt(snapshot.height);
         out.writeInt(snapshot.length);
         int from = 0;
         while (from < snapshot.voxels.length) {
            BlockEntry block = snapshot.voxels[from];
            int to = from + 1;
            while (to < snapshot.voxels.length && block.equals(snapshot.voxels[to])) to++;
            out.writeInt(to - from);
            out.writeUTF(block.getSpec());
            from = to;
         }
      }
      try {
         Files.move(part, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException e) {
         Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
      }
   }

   public static File[] files(Path path3) {
      File[] fileArray4 = path3.toFile().listFiles((item4, item5) -> item5.matches("[0-9]+[.]ans"));
      if (fileArray4 == null) {
         return new File[0];
      } else {
         Arrays.sort(fileArray4, Collections.reverseOrder());
         return fileArray4;
      }
   }

   public static StudioDocument read(File file9) throws IOException {
      DataInputStream dataInputStream2 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(file9))));

      StudioDocument studioDocument26;
      try {
         if (dataInputStream2.readInt() != 1095652102) {
            throw new IOException();
         }

         StudioDocument studioDocument27 = new StudioDocument(dataInputStream2.readUTF(), dataInputStream2.readInt(), dataInputStream2.readInt(), dataInputStream2.readInt());
         StudioDocument.Snapshot snapshot3 = studioDocument27.createSnapshot();
         int value208 = 0;

         while (value208 < snapshot3.voxels.length) {
            int value209 = dataInputStream2.readInt();
            if (value209 > 0 && value209 <= snapshot3.voxels.length - value208) {
               String string87 = dataInputStream2.readUTF();
               BlockEntry blockEntry55 = BlockEntry.parse(string87);
               if (blockEntry55 != null && blockEntry55.getSpec().equals(string87)) {
                  Arrays.fill(snapshot3.voxels, value208, value208 + value209, blockEntry55);
                  value208 += value209;
                  continue;
               }

               throw new IOException();
            }

            throw new IOException();
         }

         if (dataInputStream2.read() != -1) {
            throw new IOException();
         }

         studioDocument27.restoreSnapshot(snapshot3);
         studioDocument26 = studioDocument27;
      } catch (Throwable throwable15) {
         try {
            dataInputStream2.close();
         } catch (Throwable throwable16) {
            throwable15.addSuppressed(throwable16);
         }

         throw throwable15;
      }

      dataInputStream2.close();
      return studioDocument26;
   }
}
