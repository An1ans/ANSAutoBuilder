package com.ans.autobuilder.server;

import java.io.*;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

final class DraftJournal {
   private final File file;
   private static final int RECORD = 20;
   private static final long LIMIT = 8L * 1024 * 1024;

   DraftJournal(File root, String version) {
      file = new File(root, UUID.nameUUIDFromBytes(version.getBytes(StandardCharsets.UTF_8)) + ".draft");
   }

   private static long checksum(long position, int[] row) {
      CRC32 crc = new CRC32();
      for (long value : new long[]{position,row[0],row[1],row[2],row[3]})
         for (int i=0; i<8; i++) crc.update((int)(value >>> (i*8)));
      return crc.getValue();
   }

   void restore(LiveGrid grid) throws IOException {
      if (!file.exists()) return;
      try (RandomAccessFile input = new RandomAccessFile(file,"rw")) {
         if (input.length() > LIMIT) throw new IOException("Завеликий журнал змін");
         long complete = input.length() / RECORD * RECORD;
         if (complete != input.length()) input.setLength(complete);
         while (input.getFilePointer() < complete) {
            long offset = input.getFilePointer();
            int[] row = {input.readInt(),input.readInt(),input.readInt(),input.readInt()};
            if ((int)checksum(offset,row) != input.readInt()) throw new IOException("Пошкоджено журнал змін");
            grid.set(grid.version(),row[0],row[1],row[2],row[3]);
         }
      }
   }

   void append(long version, int x,int y,int z,int value) throws IOException {
      try (RandomAccessFile output = new RandomAccessFile(file,"rw")) {
         long offset = output.length();
         if (offset != version*RECORD || offset + RECORD > LIMIT) throw new IOException("Збережіть поточну версію схеми");
         output.seek(offset);
         int[] row = {x,y,z,value};
         try {
            for (int field : row) output.writeInt(field);
            output.writeInt((int)checksum(offset,row));
            // No fsync: it stalls the server tick on every edit; only an OS crash can lose the last writes.
         } catch (IOException error) {
            output.setLength(offset);
            throw error;
         }
      }
   }

   void committed() throws IOException { java.nio.file.Files.deleteIfExists(file.toPath()); }
}
