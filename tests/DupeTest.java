import com.ans.autobuilder.compat.ModTileCompat;
import java.net.URL;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.launchwrapper.LaunchClassLoader;

/** Survival must never place more than the player paid for. */
public class DupeTest {
    // Forge's registries only work when loaded by LaunchClassLoader.
    public static void main(String[] args) throws Exception {
        String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
        URL[] urls = new URL[path.length];
        for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
        LaunchClassLoader loader = new LaunchClassLoader(urls);
        Thread.currentThread().setContextClassLoader(loader);
        loader.loadClass("DupeTest").getMethod("run").invoke(null);
    }

    public static void run() {
        cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new java.util.ArrayList<String>());
        Bootstrap.func_151354_b();
        check(ModTileCompat.survivalMeta(Blocks.snow_layer, 7) == 0, "snow layers");
        check(ModTileCompat.survivalMeta(Blocks.wheat, 7) == 0, "grown wheat");
        check(ModTileCompat.survivalMeta(Blocks.carrots, 7) == 0, "grown carrots");
        check(ModTileCompat.survivalMeta(Blocks.nether_wart, 3) == 0, "grown wart");
        check(ModTileCompat.survivalMeta(Blocks.cocoa, 9) == 1, "cocoa keeps facing only");
        check(ModTileCompat.survivalMeta(Blocks.wool, 14) == 14, "colour kept");
        check(ModTileCompat.resolveItemStacks(Blocks.lit_redstone_ore, 0, null).isEmpty(), "lit ore for one dust");
        check(ModTileCompat.resolveItemStacks(Blocks.piston_extension, 0, null).isEmpty(), "piston extension");
        check(!ModTileCompat.resolveItemStacks(Blocks.redstone_wire, 0, null).isEmpty(), "redstone wire still places");
        java.util.List<net.minecraft.item.ItemStack> slabs = ModTileCompat.resolveItemStacks(Blocks.double_stone_slab, 1, null);
        check(slabs.size() == 2 && slabs.get(0).getItem() == net.minecraft.item.Item.getItemFromBlock(Blocks.stone_slab) && slabs.get(0).getItemDamage() == 1, "double slab costs two slabs");
        check(ModTileCompat.resolveItemStacks(Blocks.carrots, 0, null).get(0).getItem() == net.minecraft.init.Items.carrot, "carrots");
        check(ModTileCompat.resolveItemStacks(Blocks.lit_furnace, 0, null).get(0).getItem() == net.minecraft.item.Item.getItemFromBlock(Blocks.furnace), "lit furnace");
        check(ModTileCompat.isSecondHalf(Blocks.wooden_door, 8) && !ModTileCompat.isSecondHalf(Blocks.wooden_door, 1), "door halves");
        check(ModTileCompat.firstHalf(5, 9, 7, Blocks.wooden_door, 8).equals(new net.minecraft.util.ChunkCoordinates(5, 8, 7)), "door bottom");
        check(ModTileCompat.firstHalf(5, 9, 8, Blocks.bed, 8).equals(new net.minecraft.util.ChunkCoordinates(5, 9, 7)), "bed foot");
        System.out.println("dupe checks OK");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
