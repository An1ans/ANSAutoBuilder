import com.ans.autobuilder.format.MultiFormatLoader;
import com.github.lunatrius.schematica.api.ISchematic;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import net.minecraft.init.*;
import net.minecraft.launchwrapper.LaunchClassLoader;
import net.minecraft.nbt.*;

/** A litematic with several regions keeps all of them. */
public class RegionTest {
    public static void main(String[] args) throws Exception {
        String[] path = System.getProperty("java.class.path").split(File.pathSeparator);
        URL[] urls = new URL[path.length];
        for (int i = 0; i < path.length; i++) urls[i] = new File(path[i]).toURI().toURL();
        LaunchClassLoader loader = new LaunchClassLoader(urls);
        Thread.currentThread().setContextClassLoader(loader);
        loader.loadClass("RegionTest").getMethod("run").invoke(null);
    }

    public static void run() throws Exception {
        cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new File("."), new java.util.ArrayList<String>());
        Bootstrap.func_151354_b();
        NBTTagCompound regions = new NBTTagCompound(), root = new NBTTagCompound();
        regions.setTag("a", region(0, 1, "minecraft:stone"));
        regions.setTag("b", region(5, -2, "minecraft:gold_block"));
        root.setTag("Regions", regions);
        File file = File.createTempFile("regions", ".litematic");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) { writeWithStates(root, out); }
        ISchematic s = MultiFormatLoader.load(file).schematic;
        Files.delete(file.toPath());
        check(s.getWidth() == 6 && s.getHeight() == 1 && s.getLength() == 1, "size " + s.getWidth() + "x" + s.getHeight() + "x" + s.getLength());
        check(s.getBlock(0, 0, 0) == Blocks.stone, "first region");
        check(s.getBlock(4, 0, 0) == Blocks.gold_block && s.getBlock(5, 0, 0) == Blocks.gold_block, "second region, negative size");
        System.out.println("litematic regions OK");
    }

    private static NBTTagCompound region(int x, int width, String block) {
        NBTTagCompound r = new NBTTagCompound(), entry = new NBTTagCompound();
        r.setTag("Position", xyz(x, 0, 0));
        r.setTag("Size", xyz(width, 1, 1));
        entry.setString("Name", block);
        NBTTagList palette = new NBTTagList();
        palette.appendTag(entry);
        r.setTag("BlockStatePalette", palette);
        return r;
    }

    private static NBTTagCompound xyz(int x, int y, int z) {
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("x", x); t.setInteger("y", y); t.setInteger("z", z);
        return t;
    }

    /** Writes the tree by hand to add the long array tag (12) that 1.7.10 cannot write itself. */
    private static void writeWithStates(NBTTagCompound root, DataOutputStream out) throws IOException {
        out.writeByte(10); out.writeUTF("");
        out.writeByte(10); out.writeUTF("Regions");
        NBTTagCompound regions = root.getCompoundTag("Regions");
        for (Object key : regions.func_150296_c()) {
            NBTTagCompound r = regions.getCompoundTag((String)key);
            out.writeByte(10); out.writeUTF((String)key);
            for (String name : new String[] {"Position", "Size"}) {
                out.writeByte(10); out.writeUTF(name);
                for (String axis : new String[] {"x", "y", "z"}) { out.writeByte(3); out.writeUTF(axis); out.writeInt(r.getCompoundTag(name).getInteger(axis)); }
                out.writeByte(0);
            }
            out.writeByte(9); out.writeUTF("BlockStatePalette"); out.writeByte(10); out.writeInt(1);
            out.writeByte(8); out.writeUTF("Name"); out.writeUTF(r.getTagList("BlockStatePalette", 10).getCompoundTagAt(0).getString("Name")); out.writeByte(0);
            out.writeByte(12); out.writeUTF("BlockStates"); out.writeInt(1); out.writeLong(0);
            out.writeByte(0);
        }
        out.writeByte(0); out.writeByte(0);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
