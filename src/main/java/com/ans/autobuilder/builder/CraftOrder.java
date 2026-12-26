package com.ans.autobuilder.builder;

import appeng.api.config.SecurityPermissions;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingJob;
import com.ans.autobuilder.compat.AE2Helper;
import com.ans.autobuilder.compat.ArchCraft;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Future;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;

/** "Order everything missing": hands one craft after another to AE2 while the player is online. Server thread only. */
public final class CraftOrder {
   private static final Map<UUID, CraftOrder> ORDERS = new HashMap<>();
   private static final long PLAN_LIMIT_MS = 120000L;
   private final AE2Helper.CachedMEHandle me;
   private final long key;
   private final Deque<ItemStack> queue = new ArrayDeque<>();
   private final Deque<Integer> amounts = new ArrayDeque<>();
   private final List<String> ordered = new ArrayList<>(), running = new ArrayList<>(), noPattern = new ArrayList<>(),
      noIngredients = new ArrayList<>(), noCpu = new ArrayList<>();
   private Future<ICraftingJob> plan;
   private long planSince, waitUntil;
   private boolean waitSaid;

   private static final String NO_CPU = "МЕ-мережа вимкнена (живлення, канали) або не має процесора створення (Crafting CPU).";

   private CraftOrder(long key) {
      this.key = key;
      this.me = new AE2Helper.CachedMEHandle(key);
   }

   static void clear() {
      ORDERS.clear();
   }

   private static void say(EntityPlayerMP player, String text) {
      player.addChatMessage(new ChatComponentText("§b[ANS AutoBuilder]§f " + text));
   }

   private static int id(ItemStack stack) {
      return Item.getIdFromItem(stack.getItem()) << 16 ^ stack.getItemDamage();
   }

   public static void start(EntityPlayerMP player, boolean hasKey, long key, Map<String, Integer> needed) {
      if (hasKey && !ServerAutoBuilder.verifiedCard(player, key)) {
         hasKey = false;
      }
      if (!hasKey) {
         hasKey = ServerAutoBuilder.hasPersistedMeKey(player);
         key = hasKey ? ServerAutoBuilder.getPersistedMeKey(player) : 0L;
      }
      if (ServerAutoBuilder.isEmergencyLocked()) {
         say(player, "§cАварійний стоп: замовлення зараз вимкнено.");
         return;
      }
      CraftOrder order = new CraftOrder(key);
      String error = AE2Helper.ensureConnected(hasKey, key, order.me);
      if (error == null && !AE2Helper.canAccess(true, key, player, order.me, SecurityPermissions.CRAFT)) {
         error = "AE2: немає дозволу на автокрафт.";
      }
      if (error == null && order.cpus().isEmpty()) {
         error = NO_CPU;
      }
      if (error != null) {
         say(player, "§c" + error);
         return;
      }
      CraftOrder old = ORDERS.remove(player.getUniqueID());
      if (old != null && old.plan != null) {
         old.plan.cancel(true);
      }
      for (Map.Entry<String, Integer> e : needed.entrySet()) {
         try {
            order.add(player, e.getKey(), e.getValue());
         } catch (RuntimeException | LinkageError ex) {
            // Items of other mods may fail on an unusual damage value; the rest of the list is still ordered.
            FMLLog.warning("[ANS] Cannot order item %s: %s", e.getKey(), ex);
            order.noPattern.add(e.getKey() + " §7x" + e.getValue() + "§f");
         }
      }
      if (order.queue.isEmpty()) {
         order.finish(player);
      } else {
         say(player, "Замовляю в AE2 видів предметів: §e" + order.queue.size() + "§f. Підсумок буде в чаті.");
         ORDERS.put(player.getUniqueID(), order);
      }
   }

   private void add(EntityPlayerMP player, String itemKey, int needed) {
      ItemStack stack = ArchCraft.fromItemKey(itemKey);
      if (stack == null) {
         return;
      }
      long missing = needed - AE2Helper.getAvailableInMESafe(true, this.key, player, stack, id(stack), this.me);
      for (ItemStack have : player.inventory.mainInventory) {
         if (ServerAutoBuilder.sameItem(have, stack)) {
            missing -= have.stackSize;
         }
      }
      if (missing <= 0) {
         return;
      }
      long crafting = Math.min(missing, AE2Helper.craftingAmount(true, this.key, stack, id(stack), this.me));
      if (crafting > 0) {
         this.running.add(stack.getDisplayName() + " §7x" + crafting + "§f");
         missing -= crafting;
         if (missing == 0) {
            return;
         }
      }
      String name = stack.getDisplayName() + " §7x" + missing + "§f";
      if (!AE2Helper.isCraftableInME(true, this.key, stack, id(stack), this.me)) {
         this.noPattern.add(name);
      } else {
         this.queue.add(stack);
         this.amounts.add((int)missing);
      }
   }

   /** Crafts AE2 has already accepted stay in the network. */
   public static void cancel(EntityPlayerMP player) {
      CraftOrder order = ORDERS.remove(player.getUniqueID());
      if (order == null) {
         say(player, "Немає замовлення, яке можна скасувати.");
         return;
      }
      if (order.plan != null) {
         order.plan.cancel(true);
      }
      say(player, "Замовлення скасовано. Не замовлено видів предметів: §e" + order.queue.size() + "§f. Те, що AE2 уже крафтить, зупиняйте в терміналі AE2.");
   }

   static void tick(List<EntityPlayerMP> players) {
      for (Iterator<Map.Entry<UUID, CraftOrder>> it = ORDERS.entrySet().iterator(); it.hasNext(); ) {
         Map.Entry<UUID, CraftOrder> entry = it.next();
         EntityPlayerMP player = null;
         for (EntityPlayerMP p : players) {
            if (p.getUniqueID().equals(entry.getKey())) {
               player = p;
            }
         }
         CraftOrder order = entry.getValue();
         if (player == null) {
            if (order.plan != null) {
               order.plan.cancel(true);
            }
            it.remove();
         } else {
            try {
               if (order.step(player)) {
                  it.remove();
                  order.finish(player);
               }
            } catch (RuntimeException | LinkageError ex) {
               // An error of another mod here would take the whole server down.
               it.remove();
               FMLLog.warning("[ANS] Craft order failed: %s", ex);
               say(player, "§cЗамовлення перервано через помилку. Подробиці в журналі сервера.");
            }
         }
      }
   }

   /** @return true when nothing is left to do */
   private boolean step(EntityPlayerMP player) {
      long now = System.currentTimeMillis();
      if (this.queue.isEmpty()) {
         return true;
      }
      if (now < this.waitUntil) {
         return false;
      }
      ItemStack stack = this.queue.peek();
      int amount = this.amounts.peek();
      if (this.plan == null) {
         String error = AE2Helper.ensureConnected(true, this.key, this.me);
         if (error != null) {
            say(player, "§cЗамовлення перервано: " + error);
            return true;
         }
         Collection<ICraftingCPU> cpus = this.cpus();
         boolean free = false;
         for (ICraftingCPU cpu : cpus) {
            free |= !cpu.isBusy();
         }
         if (cpus.isEmpty()) {
            say(player, "§c" + NO_CPU);
            return true;
         }
         if (!free) {
            this.waitForCpu(player, now);
            return false;
         }
         this.plan = AE2Helper.beginAutocraftJob(true, this.key, player.worldObj, player, stack, id(stack), amount, this.me);
         this.planSince = now;
         if (this.plan == null) {
            this.next(this.noIngredients, stack, amount);
         }
         return false;
      }
      if (!this.plan.isDone()) {
         if (now - this.planSince > PLAN_LIMIT_MS) {
            this.plan.cancel(true);
            this.next(this.noIngredients, stack, amount);
         }
         return false;
      }
      ICraftingJob job = null;
      try {
         job = this.plan.get();
      } catch (Exception ex) {
         // Counted as not craftable below.
      }
      if (job == null || job.isSimulation()) {
         this.next(this.noIngredients, stack, amount);
         return false;
      }
      // Older AE2 returns no link for an accepted job, so the network itself is asked.
      long before = AE2Helper.craftingAmount(true, this.key, stack, id(stack), this.me);
      if (AE2Helper.submitAutocraftJob(this.me, player, job) != null || AE2Helper.craftingAmount(true, this.key, stack, id(stack), this.me) > before) {
         this.next(this.ordered, stack, amount);
         return false;
      }
      for (ICraftingCPU cpu : this.cpus()) {
         // A bigger processor may still become free.
         if (cpu.isBusy() && cpu.getAvailableStorage() >= job.getByteTotal()) {
            this.plan = null;
            this.waitForCpu(player, now);
            return false;
         }
      }
      this.next(this.noCpu, stack, amount);
      return false;
   }

   private Collection<ICraftingCPU> cpus() {
      return this.me.craftingGrid == null ? new ArrayList<ICraftingCPU>() : this.me.craftingGrid.getCpus();
   }

   private void waitForCpu(EntityPlayerMP player, long now) {
      this.waitUntil = now + 1000L;
      if (!this.waitSaid) {
         this.waitSaid = true;
         say(player, "Процесори AE2 зайняті: решту замовлю, щойно звільняться. Не виходьте з гри. Скасувати: §e/ansab cancel");
      }
   }

   private void next(List<String> result, ItemStack stack, int amount) {
      result.add(stack.getDisplayName() + " §7x" + amount + "§f");
      this.plan = null;
      this.queue.remove();
      this.amounts.remove();
   }

   private void finish(EntityPlayerMP player) {
      for (int left = this.queue.size(); left > 0; left--) {
         this.next(this.noCpu, this.queue.peek(), this.amounts.peek());
      }
      if (this.ordered.isEmpty() && this.running.isEmpty() && this.noPattern.isEmpty() && this.noIngredients.isEmpty() && this.noCpu.isEmpty()) {
         say(player, "§aУсі матеріали вже є.");
         return;
      }
      report(player, "§aЗамовлено", this.ordered);
      report(player, "§eВже крафтиться", this.running);
      report(player, "§cНе вистачає інгредієнтів", this.noIngredients);
      report(player, "§cНемає шаблону", this.noPattern);
      report(player, "§cНе замовлено (процесор замалий або мережа недоступна)", this.noCpu);
   }

   private static void report(EntityPlayerMP player, String title, List<String> names) {
      if (!names.isEmpty()) {
         int shown = Math.min(10, names.size());
         StringBuilder text = new StringBuilder(title).append(" (").append(names.size()).append("):§f ");
         for (int i = 0; i < shown; i++) {
            text.append(i == 0 ? "" : ", ").append(names.get(i));
         }
         say(player, text + (names.size() > shown ? " …" : ""));
      }
   }
}
