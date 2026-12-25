package com.ans.autobuilder.server;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.launchwrapper.LaunchClassLoader;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Old shared-build materials come back exactly once, also after a crash or with a full inventory. */
public class StashRefundTest {
    // Forge's registries only work when loaded by LaunchClassLoader.
    public static void main(String[] args) throws Exception {
        String[] path = System.getProperty("java.class.path").split(java.io.File.pathSeparator);
        URL[] urls = new URL[path.length];
        for (int i = 0; i < path.length; i++) urls[i] = new java.io.File(path[i]).toURI().toURL();
        LaunchClassLoader loader = new LaunchClassLoader(urls);
        Thread.currentThread().setContextClassLoader(loader);
        loader.loadClass("com.ans.autobuilder.server.StashRefundTest").getMethod("run").invoke(null);
    }

    public static void run() {
        cpw.mods.fml.common.Loader.injectData("10", "13", "4", "1614", "1.7.10", "9.05", new java.io.File("."), new java.util.ArrayList<String>());
        Bootstrap.func_151354_b();
        UUID donor = UUID.randomUUID();
        // The 1.6 file: 100 stone left in a stash, 5 wool waiting to be returned.
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString("donor", donor.toString());
        entry.setInteger("count", 100);
        entry.setTag("item", new ItemStack(Blocks.stone).writeToNBT(new NBTTagCompound()));
        NBTTagList items = new NBTTagList();
        items.appendTag(entry);
        NBTTagCompound stash = new NBTTagCompound();
        stash.setTag("items", items);
        NBTTagList stashes = new NBTTagList();
        stashes.appendTag(stash);
        NBTTagCompound wool = new ItemStack(Blocks.wool, 5, 14).writeToNBT(new NBTTagCompound());
        wool.setString("donor", donor.toString());
        NBTTagList returns = new NBTTagList();
        returns.appendTag(wool);
        NBTTagCompound file = new NBTTagCompound();
        file.setTag("stashes", stashes);
        file.setTag("returns", returns);

        Map<UUID, List<ItemStack>> owed = StashRefund.read(file);
        check(owed.size() == 1 && owed.get(donor).size() == 3, "64 + 36 stone and the wool");
        List<ItemStack> mine = owed.get(donor);
        NBTTagCompound player = new NBTTagCompound();
        int[] room = {70};
        check(give(player, mine, room) == 70 && give(player, mine, room) == 0, "a full inventory keeps the rest");
        NBTTagCompound saved = (NBTTagCompound)player.copy();
        room[0] = 1000;
        check(give(player, mine, room) == 35 && give(player, mine, room) == 0, "the rest comes once");
        check(give(saved, mine, room) == 35 && give(saved, mine, room) == 0, "a rolled back player gets only what the old save lacked");
        System.out.println("stash refund OK");
    }

    private static int give(NBTTagCompound player, List<ItemStack> owed, int[] room) {
        return StashRefund.settle(player, "a.dat", owed, stack -> {
            int n = Math.min(room[0], stack.stackSize);
            room[0] -= n;
            stack.stackSize -= n;
        });
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
