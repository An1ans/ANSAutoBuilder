package com.ans.autobuilder.server;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** Materials that players put into one build project, with who gave what. Server thread only. */
public final class SharedStash {
   public static final class Entry {
      public final UUID donor;
      public final ItemStack item;
      public int count;

      Entry(UUID donor, ItemStack item, int count) {
         this.donor = donor;
         this.item = item.copy();
         this.item.stackSize = 1;
         this.count = count;
      }
   }

   /** given, used */
   public final Map<UUID, int[]> stats = new LinkedHashMap<UUID, int[]>();
   public final Map<UUID, String> names = new LinkedHashMap<UUID, String>();
   public final List<Entry> entries = new ArrayList<Entry>();

   private static boolean same(ItemStack a, ItemStack b) {
      return a.getItem() == b.getItem() && a.getItemDamage() == b.getItemDamage() && ItemStack.areItemStackTagsEqual(a, b);
   }

   public void add(UUID donor, String name, ItemStack item, int count) {
      if (item == null || item.getItem() == null || count <= 0) {
         return;
      }
      names.put(donor, name);
      stats(donor)[0] += count;
      for (Entry e : entries) {
         if (e.donor.equals(donor) && same(e.item, item)) {
            e.count += count;
            return;
         }
      }
      entries.add(new Entry(donor, item, count));
   }

   private int[] stats(UUID donor) {
      int[] s = stats.get(donor);
      if (s == null) {
         stats.put(donor, s = new int[2]);
      }
      return s;
   }

   public int count(ItemStack item) {
      int n = 0;
      for (Entry e : entries) {
         if (same(e.item, item)) {
            n += e.count;
         }
      }
      return n;
   }

   /** Takes one item; the returned entry goes to {@link #giveBack} if the block is not placed. */
   public Entry take(ItemStack item) {
      for (Entry e : entries) {
         if (e.count > 0 && same(e.item, item)) {
            e.count--;
            stats(e.donor)[1]++;
            return e;
         }
      }
      return null;
   }

   public void giveBack(Entry e) {
      e.count++;
      stats(e.donor)[1]--;
   }

   /** Removes what one donor has not been used yet and returns it in normal stack sizes. */
   public List<ItemStack> withdraw(UUID donor) {
      List<ItemStack> out = new ArrayList<ItemStack>();
      for (Entry e : entries) {
         if (e.donor.equals(donor) && e.count > 0) {
            stats(donor)[0] -= e.count;
            split(out, e.item, e.count);
            e.count = 0;
         }
      }
      return out;
   }

   public static void split(List<ItemStack> out, ItemStack item, int count) {
      while (count > 0) {
         ItemStack s = item.copy();
         s.stackSize = Math.min(count, Math.max(1, s.getMaxStackSize()));
         count -= s.stackSize;
         out.add(s);
      }
   }

   public NBTTagCompound write() {
      NBTTagCompound tag = new NBTTagCompound();
      NBTTagList donors = new NBTTagList();
      for (Map.Entry<UUID, int[]> s : stats.entrySet()) {
         NBTTagCompound t = new NBTTagCompound();
         t.setString("id", s.getKey().toString());
         t.setString("name", names.get(s.getKey()));
         t.setInteger("given", s.getValue()[0]);
         t.setInteger("used", s.getValue()[1]);
         donors.appendTag(t);
      }
      NBTTagList items = new NBTTagList();
      for (Entry e : entries) {
         if (e.count > 0) {
            NBTTagCompound t = new NBTTagCompound();
            t.setString("donor", e.donor.toString());
            t.setInteger("count", e.count);
            t.setTag("item", e.item.writeToNBT(new NBTTagCompound()));
            items.appendTag(t);
         }
      }
      tag.setTag("donors", donors);
      tag.setTag("items", items);
      return tag;
   }

   public static SharedStash read(NBTTagCompound tag) {
      SharedStash stash = new SharedStash();
      NBTTagList donors = tag.getTagList("donors", 10);
      for (int i = 0; i < donors.tagCount(); i++) {
         NBTTagCompound t = donors.getCompoundTagAt(i);
         UUID id = UUID.fromString(t.getString("id"));
         stash.names.put(id, t.getString("name"));
         stash.stats.put(id, new int[] {t.getInteger("given"), t.getInteger("used")});
      }
      NBTTagList items = tag.getTagList("items", 10);
      for (int i = 0; i < items.tagCount(); i++) {
         NBTTagCompound t = items.getCompoundTagAt(i);
         ItemStack item = ItemStack.loadItemStackFromNBT(t.getCompoundTag("item"));
         if (item != null) {
            stash.entries.add(new Entry(UUID.fromString(t.getString("donor")), item, t.getInteger("count")));
         }
      }
      return stash;
   }
}
