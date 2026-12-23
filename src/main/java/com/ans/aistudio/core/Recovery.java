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
   private static final ExecutorService io = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "ANS recovery");
      var1.setDaemon(true);
      return var1;
   });
   public static volatile boolean busy;
   public static volatile boolean failed;

   public static void save(Path var0, StudioDocument var1) {
      if (!busy) {
         busy = true;
         failed = false;
         StudioDocument.Snapshot var2 = var1.createSnapshot();
         String var3 = var1.getName();
         io.execute(() -> {
            try {
               Files.createDirectories(var0);
               Path var3x = var0.resolve("writing.tmp");
               DataOutputStream var4 = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(var3x))));

               try {
                  var4.writeInt(1095652102);
                  var4.writeUTF(var3);
                  var4.writeInt(var2.width);
                  var4.writeInt(var2.height);
                  var4.writeInt(var2.length);
                  int var5 = 0;

                  while (var5 < var2.voxels.length) {
                     BlockEntry var7 = var2.voxels[var5];
                     int var6 = var5 + 1;

                     while (var6 < var2.voxels.length && var7.equals(var2.voxels[var6])) {
                        var6++;
                     }

                     var4.writeInt(var6 - var5);
                     var4.writeUTF(var7.getSpec());
                     var5 = var6;
                  }
               } catch (Throwable var16) {
                  try {
                     var4.close();
                  } catch (Throwable var14) {
                     var16.addSuppressed(var14);
                  }

                  throw var16;
               }

               var4.close();
               Path var19 = var0.resolve(System.currentTimeMillis() + ".ans");

               try {
                  Files.move(var3x, var19, StandardCopyOption.ATOMIC_MOVE);
               } catch (AtomicMoveNotSupportedException var15) {
                  Files.move(var3x, var19);
               }

               File[] var20 = files(var0);

               for (int var21 = 8; var21 < var20.length; var21++) {
                  var20[var21].delete();
               }
            } catch (Exception var17) {
               failed = true;
            } finally {
               busy = false;
            }
         });
      }
   }

   public static File[] files(Path var0) {
      File[] var1 = var0.toFile().listFiles((var0x, var1x) -> var1x.matches("[0-9]+[.]ans"));
      if (var1 == null) {
         return new File[0];
      } else {
         Arrays.sort(var1, Collections.reverseOrder());
         return var1;
      }
   }

   public static StudioDocument read(File var0) throws IOException {
      DataInputStream var1 = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(var0))));

      StudioDocument var10;
      try {
         if (var1.readInt() != 1095652102) {
            throw new IOException();
         }

         StudioDocument var2 = new StudioDocument(var1.readUTF(), var1.readInt(), var1.readInt(), var1.readInt());
         StudioDocument.Snapshot var3 = var2.createSnapshot();
         int var4 = 0;

         while (var4 < var3.voxels.length) {
            int var5 = var1.readInt();
            if (var5 > 0 && var5 <= var3.voxels.length - var4) {
               String var6 = var1.readUTF();
               BlockEntry var7 = BlockEntry.parse(var6);
               if (var7 != null && var7.getSpec().equals(var6)) {
                  Arrays.fill(var3.voxels, var4, var4 + var5, var7);
                  var4 += var5;
                  continue;
               }

               throw new IOException();
            }

            throw new IOException();
         }

         if (var1.read() != -1) {
            throw new IOException();
         }

         var2.restoreSnapshot(var3);
         var10 = var2;
      } catch (Throwable var9) {
         try {
            var1.close();
         } catch (Throwable var8) {
            var9.addSuppressed(var8);
         }

         throw var9;
      }

      var1.close();
      return var10;
   }
}
