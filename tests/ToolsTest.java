import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.*;
import java.net.URL;
import java.util.*;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.launchwrapper.LaunchClassLoader;

/** The building tools of the 3D editor: what they build is whole, passable and undone in one step. */
public class ToolsTest {
    public static void main(String[] args) throws Exception {
        String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
        URL[] urls = new URL[path.length];
        for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
        LaunchClassLoader loader = new LaunchClassLoader(urls);
        Thread.currentThread().setContextClassLoader(loader);
        loader.loadClass("ToolsTest").getMethod("run").invoke(null);
    }

    public static void run() {
        cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new ArrayList<String>());
        Bootstrap.func_151354_b();
        turns();
        rails();
        history();
        roof();
        decor();
        System.out.println("building tools OK");
    }

    private static void turns() {
        for (String s : new String[]{"stone_stairs:0", "stone_stairs:6", "torch:2", "rail:7", "rail:4", "vine:3", "ladder:3", "log:5", "trapdoor:5", "wooden_door:2"}) {
            BlockEntry b = BlockEntry.parse(s), r = b;
            for (int i = 0; i < 4; i++) r = Turn.block(r, Turn.CLOCKWISE);
            check(r.equals(b), "four turns of " + s + " gave " + r.getSpec());
            check(Turn.block(Turn.block(b, Turn.MIRROR_X), Turn.MIRROR_X).equals(b), "double mirror of " + s);
        }
        check(Turn.block(BlockEntry.parse("stone_stairs:0"), Turn.CLOCKWISE).meta == 2, "stairs climbing east turn south");
    }

    /** Every rail of a curved climbing track joins the next one, so a cart runs through. */
    private static void rails() {
        Roads road = new Roads();
        road.type(4);
        StudioDocument doc = land(60, 20, 50);
        check(doc.apply("", road.build(doc, way(4, 3, 5, 30, 3, 8, 40, 7, 40))) != null, "track fits");
        int rails = 0, ends = 0;
        int[][][] joins = {{{0, -1}, {0, 1}}, {{-1, 0}, {1, 0}}, {{-1, 0}, {1, 0}}, {{-1, 0}, {1, 0}}, {{0, -1}, {0, 1}}, {{0, -1}, {0, 1}}, {{0, 1}, {1, 0}}, {{0, 1}, {-1, 0}}, {{0, -1}, {-1, 0}}, {{0, -1}, {1, 0}}};
        for (int y = 0; y < doc.getHeight(); y++) for (int z = 0; z < doc.getLength(); z++) for (int x = 0; x < doc.getWidth(); x++) {
            BlockEntry b = doc.getBlock(x, y, z);
            if (b.block != Blocks.rail) continue;
            rails++;
            for (int[] d : joins[b.meta]) {
                boolean next = false;
                for (int dy = -1; dy <= 1; dy++) next |= doc.getBlock(x + d[0], y + dy, z + d[1]).block == Blocks.rail;
                if (!next) ends++;
            }
        }
        check(rails > 50 && ends == 2, rails + " rails with " + ends + " open ends");
    }

    private static void history() {
        StudioDocument doc = land(20, 6, 20), was = doc.copy();
        Walls wall = new Walls();
        doc.symmetryX = true;
        int[] done = doc.apply("Стіна", wall.build(doc, way(-6, 3, 4, 2, 3, 4)));
        check(done != null && done[1] > 0 && doc.getWidth() == 20 + 2 * done[1], "scene grows evenly with symmetry");
        for (int x = 0; x < doc.getWidth(); x++) check(doc.getBlock(x, 6, 4).block == doc.getBlock(doc.getWidth() - 1 - x, 6, 4).block, "mirrored");
        doc.undo();
        check(same(doc, was), "one undo restores the scene");
        check(doc.apply("", wall.build(doc, way(0, 3, 0, 900, 3, 0))) == null && same(doc, was), "a wall that does not fit changes nothing");
    }

    /** Rain cannot get into an L-shaped house under any roof. */
    private static void roof() {
        for (int shape = 0; shape < Roofs.SHAPES.length; shape++) for (int pitch = 0; pitch < 3; pitch++) {
            StudioDocument doc = land(34, 12, 30);
            house(doc, 6, 6, 18, 9);
            house(doc, 6, 10, 9, 13);
            box(doc, 7, 4, 10, 13, 7, 14, "air");
            Roofs roof = new Roofs();
            roof.shape = shape;
            roof.pitch = pitch;
            check(doc.apply("", roof.build(doc, new int[]{6, 8, 8})) != null, "roof fits");
            for (int x = 6; x < 24; x++) for (int z = 6; z < 23; z++) {
                if (z > 14 && x > 14) continue;
                int y = doc.getHeight() - 1;
                while (doc.getBlock(x, y, z).isAir()) y--;
                check(y >= 9, "hole in " + Roofs.SHAPES[shape] + " " + pitch + " at " + x + "," + z + " y" + y);
            }
        }
    }

    private static void decor() {
        for (int power = 1; power <= 3; power++) {
            StudioDocument doc = land(26, 16, 22), was = doc.copy();
            house(doc, 6, 6, 13, 10);
            box(doc, 12, 4, 6, 13, 6, 6, "air");
            box(doc, 8, 5, 6, 9, 6, 6, "glass_pane");
            StudioDocument before = doc.copy();
            Decorator decor = new Decorator();
            decor.power = power;
            int[] done = doc.apply("Декор", decor.build(doc));
            check(done != null && done[0] > 60, "decor does something");
            for (int x = 12; x <= 13; x++) for (int y = 4; y <= 5; y++) for (int z = 0; z <= 14; z++) check(doc.getBlock(x, y, z).isAir(), "the way in is clear");
            for (int y = 0; y < 16; y++) for (int z = 0; z < 22; z++) for (int x = 0; x < 26; x++)
                if (!before.getBlock(x, y, z).isAir()) check(!doc.getBlock(x, y, z).isAir(), "nothing is removed");
            check(doc.getBlock(8, 5, 6).block == Blocks.glass_pane, "windows stay");
            check(!same(before, was), "house stands");
        }
    }

    private static List<int[]> way(int... a) {
        List<int[]> out = new ArrayList<>();
        for (int i = 0; i < a.length; i += 3) out.add(new int[]{a[i], a[i + 1], a[i + 2]});
        return out;
    }

    private static StudioDocument land(int w, int h, int l) {
        StudioDocument doc = new StudioDocument("test", w, h, l);
        box(doc, 0, 0, 0, w - 1, 2, l - 1, "dirt");
        box(doc, 0, 3, 0, w - 1, 3, l - 1, "grass");
        return doc;
    }

    private static void house(StudioDocument doc, int x, int z, int w, int l) {
        box(doc, x, 4, z, x + w - 1, 8, z + l - 1, "stonebrick");
        box(doc, x + 1, 4, z + 1, x + w - 2, 7, z + l - 2, "air");
    }

    private static void box(StudioDocument doc, int x0, int y0, int z0, int x1, int y1, int z1, String block) {
        for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) doc.setBlockRaw(x, y, z, BlockEntry.parse(block));
    }

    private static boolean same(StudioDocument a, StudioDocument b) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight() || a.getLength() != b.getLength()) return false;
        for (int y = 0; y < a.getHeight(); y++) for (int z = 0; z < a.getLength(); z++) for (int x = 0; x < a.getWidth(); x++) if (!a.getBlock(x, y, z).equals(b.getBlock(x, y, z))) return false;
        return true;
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
