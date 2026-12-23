package com.ans.aistudio.gui;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

final class BundledSchematics {
    static void install(Path dir) throws IOException {
        Path marker = dir.resolve(".ans-ui16-installed");
        if (Files.isRegularFile(marker)) return;
        Files.createDirectories(dir);
        try (InputStream resource = BundledSchematics.class.getResourceAsStream("/ans-library.zip")) {
            if (resource == null) throw new IOException("Немає ans-library.zip");
            try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(resource))) {
                ZipEntry entry;
                int count = 0;
                while ((entry = zip.getNextEntry()) != null) {
                    if (!entry.getName().matches("ans-studio-imports/ANS[0-9]{3} [A-Za-z0-9 _.-]+\\.schematic")) continue;
                    Path target = dir.resolve(entry.getName().substring(entry.getName().indexOf('/')+1));
                    count++;
                    if (Files.exists(target)) continue;
                    Path temp = Files.createTempFile(dir,"ans-",".part");
                    try {
                        Files.copy(zip,temp,StandardCopyOption.REPLACE_EXISTING);
                        Files.move(temp,target);
                    } finally { Files.deleteIfExists(temp); }
                }
                if (count != 210) throw new IOException("Неповний архів схем");
            }
        }
        Files.createFile(marker);
    }
}
