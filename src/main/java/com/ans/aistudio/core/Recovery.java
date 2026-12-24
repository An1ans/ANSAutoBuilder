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
               Files.createDirectories(path3);
               Path path4 = path3.resolve("writing.tmp");
               DataOutputStream dataOutputStream2 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(path4))));

               try {
                  dataOutputStream2.writeInt(1095652102);
                  dataOutputStream2.writeUTF(name7);
                  dataOutputStream2.writeInt(snapshot3.width);
                  dataOutputStream2.writeInt(snapshot3.height);
                  dataOutputStream2.writeInt(snapshot3.length);
                  int value208 = 0;

                  while (value208 < snapshot3.voxels.length) {
                     BlockEntry blockEntry55 = snapshot3.voxels[value208];
                     int value209 = value208 + 1;

                     while (value209 < snapshot3.voxels.length && blockEntry55.equals(snapshot3.voxels[value209])) {
                        value209++;
                     }

                     dataOutputStream2.writeInt(value209 - value208);
                     dataOutputStream2.writeUTF(blockEntry55.getSpec());
                     value208 = value209;
                  }
               } catch (Throwable throwable15) {
                  try {
                     dataOutputStream2.close();
                  } catch (Throwable throwable16) {
                     throwable15.addSuppressed(throwable16);
                  }

                  throw throwable15;
               }

               dataOutputStream2.close();
               Path path5 = path3.resolve(System.currentTimeMillis() + ".ans");

               try {
                  Files.move(path4, path5, StandardCopyOption.ATOMIC_MOVE);
               } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException2) {
                  Files.move(path4, path5);
               }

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
