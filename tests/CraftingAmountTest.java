import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.storage.data.IAEItemStack;
import com.ans.autobuilder.compat.AE2Helper;
import java.lang.reflect.Proxy;
import java.util.Arrays;

/** Only what AE2 will really deliver may lower a material order. */
public class CraftingAmountTest {
    static IAEItemStack stack(String type, long size) {
        return (IAEItemStack) Proxy.newProxyInstance(CraftingAmountTest.class.getClassLoader(), new Class<?>[] {IAEItemStack.class}, (self, m, a) ->
            m.getName().equals("getStackSize") ? (Object) size : m.getName().equals("isSameType") ? (Object) a[0].toString().equals(type) : type);
    }

    static ICraftingCPU cpu(boolean busy, IAEItemStack output) {
        return (ICraftingCPU) Proxy.newProxyInstance(CraftingAmountTest.class.getClassLoader(), new Class<?>[] {ICraftingCPU.class}, (self, m, a) ->
            m.getName().equals("isBusy") ? (Object) busy : m.getName().equals("getFinalOutput") ? output : null);
    }

    public static void main(String[] args) {
        long n = AE2Helper.craftingAmount(Arrays.asList(cpu(true, stack("stone", 5)), cpu(true, stack("sand", 50)), cpu(false, stack("stone", 9)),
            cpu(true, null), cpu(true, stack("stone", 7))), stack("stone", 1));
        if (n != 12) throw new AssertionError("expected 12, got " + n);
        System.out.println("crafting amount OK");
    }
}
