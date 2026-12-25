package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import java.net.URL;
import net.minecraft.init.Bootstrap;
import net.minecraft.launchwrapper.LaunchClassLoader;

/** Every form builds at any size, and adding one to a scheme loses nothing. */
public class FormsTest {
   // Forge's registries only work when loaded by LaunchClassLoader.
   public static void main(String[] args) throws Exception {
      String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
      URL[] urls = new URL[path.length];
      for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
      LaunchClassLoader loader = new LaunchClassLoader(urls);
      Thread.currentThread().setContextClassLoader(loader);
      loader.loadClass("com.ans.aistudio.editor.FormsTest").getMethod("run").invoke(null);
   }

   public static void run() {
      cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new java.util.ArrayList<String>());
      Bootstrap.func_151354_b();
      int made = 0;
      AdvancedGenerators.Params p = new AdvancedGenerators.Params();
      // within a form, every variant looks different from the others
      for (AdvancedGenerators.GenType type : AdvancedGenerators.GenType.values()) {
         java.util.Map<String, String> looks = new java.util.HashMap<String, String>();
         p.choose(type);
         for (int v = 0; v < type.variants.length; v++) {
            p.vary(v);
            StudioDocument d = AdvancedGenerators.generate(p);
            StringBuilder look = new StringBuilder(d.getWidth() + "x" + d.getHeight() + "x" + d.getLength());
            for (int y = 0; y < d.getHeight(); y++) for (int z = 0; z < d.getLength(); z++) for (int x = 0; x < d.getWidth(); x++)
               look.append(System.identityHashCode(d.getBlock(x, y, z).block)).append(':').append(d.getBlock(x, y, z).meta).append(';');
            String twin = looks.put(look.toString(), type.variants[v]);
            check(twin == null, type + ": " + type.variants[v] + " is the same as " + twin);
         }
      }
      for (AdvancedGenerators.GenType type : AdvancedGenerators.GenType.values()) for (int v = 0; v < type.variants.length; v++) {
         p.choose(type);
         p.vary(v);
         int normal = solid(p);
         for (boolean hollow : new boolean[]{true, false}) for (int[] size : new int[][]{{1, 1, 1}, {5, 5, 5}, {7, 40, 9}, {40, 5, 12}, {6, 9, 40}, {97, 61, 97}}) {
            p.width = size[0];
            p.height = size[1];
            p.length = size[2];
            p.hollow = hollow;
            p.thickness = hollow ? 1 : 6;
            solid(p);
         }
         check(normal >= 20, type + " " + v + " is almost empty: " + normal);
         made++;
      }
      // Every matched set dresses all eight parts, with blocks that exist.
      for (int set = 0; set < FormPalette.sets(); set++) {
         FormPalette worn = new FormPalette();
         worn.wear(set, java.util.Arrays.asList(FormSketch.Part.values()));
         check(worn.own.size() == 8, "set " + set + ": parts " + worn.own.size());
         for (java.util.List<FormPalette.Share> mix : worn.own.values()) check(!mix.isEmpty(), "set " + set + ": no blocks");
      }
      // Every block name in every theme exists.
      for (AdvancedGenerators.GenType type : AdvancedGenerators.GenType.values()) for (int theme = 0; theme < 8; theme++) {
         p.palette.theme = theme;
         for (int v = 0; v < type.variants.length; v++) for (java.util.Map.Entry<FormSketch.Part, java.util.List<FormPalette.Share>> mix : p.palette.mixes(type, v).entrySet()) {
            check(!mix.getValue().isEmpty(), type + " theme " + theme + ": no blocks for " + mix.getKey());
         }
      }
      merge();
      System.out.println("forms OK: " + made);
   }

   private static int solid(AdvancedGenerators.Params p) {
      String what = p.type + " " + p.variant + " " + p.width + "x" + p.height + "x" + p.length;
      StudioDocument doc;
      try {
         doc = AdvancedGenerators.generate(p);
      } catch (RuntimeException broken) {
         throw new AssertionError(what, broken);
      }
      int count = StudioStats.compute(doc).solidBlocks;
      check(count > 0, what + " is empty");
      return count;
   }

   private static void merge() {
      BlockEntry stone = BlockEntry.parse("minecraft:stone"), wool = BlockEntry.parse("minecraft:wool:3");
      StudioDocument form = new StudioDocument("form", 3, 3, 3);
      form.setBlockRaw(0, 0, 0, wool);
      form.setBlockRaw(2, 2, 2, wool);
      for (int[] at : new int[][]{{1, 0, 1}, {-7, -2, -3}, {9, 4, 9}, {0, 0, 0}}) for (boolean over : new boolean[]{true, false}) {
         StudioDocument scene = new StudioDocument("scene", 5, 4, 5);
         for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) scene.setBlockRaw(x, 0, z, stone);
         int dx = -Math.min(0, at[0]), dy = -Math.min(0, at[1]), dz = -Math.min(0, at[2]), kept = 0;
         check(SceneMerge.apply(scene, form, at[0], at[1], at[2], over), "merge refused");
         for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) if (scene.getBlock(x + dx, dy, z + dz).equals(stone)) kept++;
         boolean meets = at[1] == 0 && at[0] >= 0;
         check(kept == (meets && over ? 24 : 25), "scene lost blocks: " + kept);
         check(scene.getBlock(at[0] + 2 + dx, at[1] + 2 + dy, at[2] + 2 + dz).equals(wool), "form lost blocks");
         scene.undo();
         check(scene.getWidth() == 5 && scene.getHeight() == 4 && StudioStats.compute(scene).solidBlocks == 25, "one undo brings the scene back");
      }
      check(!SceneMerge.apply(new StudioDocument("s", 5, 5, 5), form, 600, 0, 0, false), "too large must be refused");
   }

   private static void check(boolean ok, String what) {
      if (!ok) throw new AssertionError(what);
   }
}
