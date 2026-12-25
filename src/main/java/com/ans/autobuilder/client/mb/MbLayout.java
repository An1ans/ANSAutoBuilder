package com.ans.autobuilder.client.mb;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Pure transformations of {@link MbModel}: every method returns a new model and leaves the input alone. */
@SideOnly(Side.CLIENT)
public final class MbLayout {
   public static final int MAX_COPIES = 64;
   /** ForgeDirection offsets by ordinal: down, up, north, south, west, east. */
   private static final int[][] DIR = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
   /** Clockwise (seen from above) successor of a ForgeDirection ordinal. */
   private static final int[] CLOCKWISE = {0, 1, 5, 4, 2, 3};
   private static final int[] OPPOSITE = {1, 0, 3, 2, 5, 4};

   private MbLayout() {
   }

   public static final class Count {
      public final ItemStack stack;
      public final int count;

      Count(ItemStack stack, int count) {
         this.stack = stack;
         this.count = count;
      }
   }

   private interface Move {
      int[] apply(int x, int y, int z);
   }

   /** Rotates about Y in clockwise quarter turns, seen from above. Block metadata is left as is. */
   public static MbModel rotate(MbModel model, int quarterTurns) {
      MbModel result = model.copy();
      for (int turn = 0; turn < ((quarterTurns % 4) + 4) % 4; turn++) {
         final int length = result.size()[2];
         int facing = CLOCKWISE[result.facing];
         result = moved(result, new Move() {
            @Override
            public int[] apply(int x, int y, int z) {
               return new int[] {length - 1 - z, y, x};
            }
         });
         result.facing = facing;
      }
      return result;
   }

   /** N copies side by side (across the controller front, so all fronts stay free) with {@code gap} empty blocks. */
   public static MbModel line(MbModel model, int count, int gap) {
      int axis = model.facing <= 3 ? 0 : 2;
      return repeat(model, count, model.size()[axis] + Math.max(0, gap), axis);
   }

   /**
    * N copies sharing their touching layer (axis 0 = X, 1 = Y, 2 = Z). A shared position is counted once; a placed hatch
    * beats casing, and between two hatches the earlier copy wins.
    * shortcut: copies overlap by one layer of the bounding box, without asking GT whether the joined wall still forms.
    */
   public static MbModel wallShare(MbModel model, int count, int axis) {
      return repeat(model, count, Math.max(1, model.size()[axis] - 1), axis);
   }

   /** The model plus its mirror image next to it. The axis must run across the controller front. */
   public static MbModel mirrorPair(MbModel model, final int axis) {
      if (axis != (model.facing <= 3 ? 0 : 2)) {
         throw new IllegalArgumentException("Дзеркалити можна лише впоперек лицьової сторони контролера");
      }
      final int far = 2 * model.size()[axis] - 1;
      MbModel result = model.copy();
      merge(result, moved(model, new Move() {
         @Override
         public int[] apply(int x, int y, int z) {
            return axis == 0 ? new int[] {far - x, y, z} : new int[] {x, y, far - z};
         }
      }));
      return result;
   }

   private static MbModel repeat(MbModel model, int count, final int step, final int axis) {
      MbModel result = model.copy();
      for (int i = 1; i < Math.min(MAX_COPIES, count); i++) {
         final int offset = i * step;
         merge(result, moved(model, new Move() {
            @Override
            public int[] apply(int x, int y, int z) {
               return new int[] {x + (axis == 0 ? offset : 0), y + (axis == 1 ? offset : 0), z + (axis == 2 ? offset : 0)};
            }
         }));
      }
      return result;
   }

   private static MbModel moved(MbModel model, Move move) {
      MbModel result = new MbModel();
      result.controllerId = model.controllerId;
      result.name = model.name;
      result.facing = model.facing;
      for (MbModel.Cell c : model.cells.values()) {
         result.put(at(c, move));
      }
      for (MbModel.Cell c : model.casings.values()) {
         MbModel.Cell m = at(c, move);
         result.casings.put(MbModel.key(m.x, m.y, m.z), m);
      }
      for (Map.Entry<Long, List<ItemStack>> e : model.slots.entrySet()) {
         long k = e.getKey();
         int[] p = move.apply((int)(k >> 40 & 0xFFFFF), (int)(k >> 20 & 0xFFFFF), (int)(k & 0xFFFFF));
         result.slots.put(MbModel.key(p[0], p[1], p[2]), new ArrayList<ItemStack>(e.getValue()));
      }
      return result;
   }

   private static MbModel.Cell at(MbModel.Cell c, Move move) {
      int[] p = move.apply(c.x, c.y, c.z);
      return c.at(p[0], p[1], p[2]);
   }

   /** A hatch or the controller: a GT machine standing where the structure does not merely want casing. */
   private static boolean isMachine(MbModel.Cell c) {
      return c.mteId >= 0;
   }

   private static void merge(MbModel into, MbModel other) {
      for (Map.Entry<Long, MbModel.Cell> e : other.cells.entrySet()) {
         Long key = e.getKey();
         MbModel.Cell mine = into.cells.get(key);
         if (mine == null) {
            into.cells.put(key, e.getValue());
            copySlot(into, other, key);
            continue;
         }
         // A shared position may take a hatch only if both structures accept it there.
         List<ItemStack> a = into.slots.get(key);
         List<ItemStack> b = other.slots.get(key);
         if (!isMachine(mine) && isMachine(e.getValue())) {
            into.cells.put(key, e.getValue());
            into.slots.remove(key);
            into.casings.remove(key);
            copySlot(into, other, key);
         } else if (!isMachine(mine) && a != null) {
            if (b == null) {
               into.slots.remove(key);
               into.casings.remove(key);
            } else {
               for (int i = a.size() - 1; i >= 0; i--) {
                  if (!contains(b, a.get(i))) {
                     a.remove(i);
                  }
               }
               if (a.isEmpty()) {
                  into.slots.remove(key);
                  into.casings.remove(key);
               }
            }
         }
      }
      // Slots that are still air (no cell) come along too.
      for (Long key : other.slots.keySet()) {
         if (!into.cells.containsKey(key) && !into.slots.containsKey(key)) {
            copySlot(into, other, key);
         }
      }
   }

   private static void copySlot(MbModel into, MbModel from, Long key) {
      if (from.slots.containsKey(key)) {
         into.slots.put(key, from.slots.get(key));
      }
      if (from.casings.containsKey(key)) {
         into.casings.put(key, from.casings.get(key));
      }
   }

   private static boolean contains(List<ItemStack> list, ItemStack wanted) {
      for (ItemStack s : list) {
         if (s == wanted || s != null && wanted != null && s.getItem() == wanted.getItem() && s.getItemDamage() == wanted.getItemDamage()) {
            return true;
         }
      }
      return false;
   }

   /**
    * Direction (ForgeDirection ordinal) a hatch should face: first side with nothing between it and the edge of the box,
    * else the first empty neighbour, else the controller's direction.
    */
   public static int outward(MbModel model, MbModel.Cell c) {
      int f = model.facing;
      int[] order = {f, CLOCKWISE[f], OPPOSITE[f], OPPOSITE[CLOCKWISE[f]], 1, 0};
      int[] size = model.size();
      for (int d : order) {
         int x = c.x + DIR[d][0], y = c.y + DIR[d][1], z = c.z + DIR[d][2];
         while (x >= 0 && y >= 0 && z >= 0 && x < size[0] && y < size[1] && z < size[2] && model.get(x, y, z) == null) {
            x += DIR[d][0];
            y += DIR[d][1];
            z += DIR[d][2];
         }
         if (x < 0 || y < 0 || z < 0 || x >= size[0] || y >= size[1] || z >= size[2]) {
            return d;
         }
      }
      for (int d : order) {
         if (model.get(c.x + DIR[d][0], c.y + DIR[d][1], c.z + DIR[d][2]) == null) {
            return d;
         }
      }
      return f;
   }

   /** Items needed to build the model, most numerous first. Blocks without an item are left out. */
   public static List<Count> blockCounts(MbModel model) {
      Map<String, ItemStack> stacks = new LinkedHashMap<String, ItemStack>();
      Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
      for (MbModel.Cell c : model.cells.values()) {
         Item item = c.block == null ? null : Item.getItemFromBlock(c.block);
         if (item == null) {
            continue;
         }
         int damage = c.mteId >= 0 ? c.mteId : c.meta;
         String key = Item.getIdFromItem(item) + ":" + damage;
         if (!stacks.containsKey(key)) {
            stacks.put(key, new ItemStack(item, 1, damage));
         }
         Integer n = counts.get(key);
         counts.put(key, n == null ? 1 : n + 1);
      }
      List<Count> result = new ArrayList<Count>();
      for (Map.Entry<String, ItemStack> e : stacks.entrySet()) {
         result.add(new Count(e.getValue(), counts.get(e.getKey())));
      }
      Collections.sort(result, new Comparator<Count>() {
         @Override
         public int compare(Count a, Count b) {
            return b.count - a.count;
         }
      });
      return result;
   }
}
