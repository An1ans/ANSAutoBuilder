import com.ans.autobuilder.client.editor.GtnhPresets;
import java.io.File;
import java.nio.file.Files;

/** Saving a GT preset must never pick an existing file. */
public class GtnhFreeFileCheck {
   public static void main(String[] args) throws Exception {
      File dir = Files.createTempDirectory("gtfree").toFile();
      for (String expected : new String[]{"a.schematic", "a_2.schematic", "a_3.schematic"}) {
         File file = GtnhPresets.freeFile(dir, "a");
         if (!file.getName().equals(expected) || !file.createNewFile()) {
            throw new AssertionError(file.getName() + " != " + expected);
         }
      }
      for (File file : dir.listFiles()) {
         file.delete();
      }
      dir.delete();
      System.out.println("GtnhFreeFileCheck OK");
   }
}
