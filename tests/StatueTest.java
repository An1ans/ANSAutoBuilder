package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import java.net.URL;
import net.minecraft.init.Bootstrap;
import net.minecraft.launchwrapper.LaunchClassLoader;
import java.awt.image.BufferedImage;

/** Picture colours and the statue built from a skin. */
public class StatueTest {
   // Forge's registries only work when loaded by LaunchClassLoader.
   public static void main(String[] args) throws Exception {
      String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
      URL[] urls = new URL[path.length];
      for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
      LaunchClassLoader loader = new LaunchClassLoader(urls);
      Thread.currentThread().setContextClassLoader(loader);
      loader.loadClass("com.ans.aistudio.editor.StatueTest").getMethod("run").invoke(null);
   }

   private static void check(boolean ok, String what) {
      if (!ok) throw new AssertionError(what);
   }

   public static void run() {
      cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new java.util.ArrayList<String>());
      Bootstrap.func_151354_b();
      for (int rgb : new int[]{0xC69372, 0xFFFFFF, 0x2E3A9A, 0x000000, 0x777777, 0x8B5A2B}) {
         String spec = PixelArtConverter.nearestBlock(rgb).getSpec();
         check(spec.matches("minecraft:(wool|stained_hardened_clay|hardened_clay|quartz_block|snow|coal_block).*"), spec);
      }
      // classic, modern and slim: both arms and legs must be there, without holes
      for (int[] kind : new int[][]{{32, 4}, {64, 4}, {64, 3}}) {
         BufferedImage skin = new BufferedImage(64, kind[0], BufferedImage.TYPE_INT_ARGB);
         for (int x = 0; x < 64; x++) for (int y = 0; y < kind[0]; y++) if (x < 32 || y >= 16) skin.setRGB(x, y, 0xFF8B5A2B);
         if (kind[1] == 3) for (int y = 16; y < 32; y++) for (int x = 54; x < 56; x++) skin.setRGB(x, y, 0);
         StudioDocument doc = SkinStatueGenerator.buildFromImage(skin, "t");
         int arm = kind[1];
         for (int y = 12; y < 24; y++) for (int z = 2; z < 6; z++) {
            for (int x : new int[]{4 - arm, 3, 12, 11 + arm}) check(!doc.getBlock(x, y, z).isAir(), "arm hole " + kind[0] + "/" + arm + " at " + x + "," + y + "," + z);
         }
         for (int y = 0; y < 12; y++) check(!doc.getBlock(4, y, 2).isAir() && !doc.getBlock(11, y, 2).isAir(), "leg hole");
      }
      System.out.println("StatueTest OK");
   }
}
