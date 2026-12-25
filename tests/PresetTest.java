import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.StudioDocument;
import java.net.URL;
import java.util.*;
import net.minecraft.init.Bootstrap;
import net.minecraft.launchwrapper.LaunchClassLoader;

/** Every built-in building builds, and the size in the catalog is the size it builds. */
public class PresetTest {
    public static void main(String[] args) throws Exception {
        String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
        URL[] urls = new URL[path.length];
        for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
        LaunchClassLoader loader = new LaunchClassLoader(urls);
        Thread.currentThread().setContextClassLoader(loader);
        loader.loadClass("PresetTest").getMethod("run").invoke(null);
    }

    public static void run() {
        cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new ArrayList<String>());
        Bootstrap.func_151354_b();
        int count = 0;
        StringBuilder wrong = new StringBuilder();
        for (OfflinePresetLibrary.PresetInfo info : OfflinePresetLibrary.getAllPresets()) {
            if (!info.archetype.startsWith("arch.")) continue;
            count++;
            try {
                StudioDocument d = OfflinePresetLibrary.buildPreset(info);
                if (d.getWidth() != info.w || d.getHeight() != info.h || d.getLength() != info.l)
                    wrong.append(info.id.substring(4)).append(' ').append(d.getWidth()).append(' ').append(d.getHeight()).append(' ').append(d.getLength()).append('\n');
            } catch (RuntimeException e) {
                wrong.append(info.id).append(" FAILED ").append(e).append('\n');
            }
        }
        for (int i = 0; i < 10; i++) {
            com.ans.aistudio.ai.GtnhComplexBuilder.ComplexType type = com.ans.aistudio.ai.GtnhComplexBuilder.ComplexType.values()[52 + i];
            com.ans.aistudio.ai.GtnhComplexBuilder.ComplexResult r = com.ans.aistudio.ai.GtnhComplexBuilder.build(type, 1, true);
            if (r.totalBlocks < 3000) wrong.append(type).append(" is nearly empty: ").append(r.totalBlocks).append('\n');
            else System.out.println(type + " " + r.doc.getWidth() + "x" + r.doc.getHeight() + "x" + r.doc.getLength() + " " + r.totalBlocks);
        }
        if (wrong.length() > 0 || count < 60) throw new AssertionError("built-in buildings: " + count + "\n" + wrong);
        System.out.println("built-in buildings OK: " + count);
    }
}
