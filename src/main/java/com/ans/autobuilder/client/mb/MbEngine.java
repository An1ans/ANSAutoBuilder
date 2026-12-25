package com.ans.autobuilder.client.mb;

import gregtech.api.metatileentity.implementations.MTEHatch;
import java.util.HashMap;
import com.gtnewhorizon.structurelib.alignment.constructable.ChannelDataAccessor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatchDynamo;
import gregtech.api.metatileentity.implementations.MTEHatchEnergy;
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.metatileentity.implementations.MTEHatchInputBus;
import gregtech.api.metatileentity.implementations.MTEHatchMaintenance;
import gregtech.api.metatileentity.implementations.MTEHatchMuffler;
import gregtech.api.metatileentity.implementations.MTEHatchOutput;
import gregtech.api.metatileentity.implementations.MTEHatchOutputBus;
import gregtech.api.metatileentity.implementations.MTEMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTETieredMachineBlock;
import gregtech.api.structure.error.StructureError;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

/** Everything about a multiblock that needs GregTech: list, shapes by tier, module slots and the structure check. */
@SideOnly(Side.CLIENT)
public final class MbEngine {
   public enum Category {
      MAINTENANCE("Maintenance"), MUFFLER("Глушники"), ENERGY("Енергія (вхід)"), DYNAMO("Динамо (вихід)"),
      INPUT_BUS("Вхідні шини"), INPUT_HATCH("Вхідні люки"), OUTPUT_BUS("Вихідні шини"), OUTPUT_HATCH("Вихідні люки"), OTHER("Інші");

      public final String title;

      Category(String title) {
         this.title = title;
      }
   }

   public static final class Info {
      public final int id;
      public final String name, tag, metaName;
      public final ItemStack icon;

      Info(int id, String name, String tag, String metaName, ItemStack icon) {
         this.id = id;
         this.name = name;
         this.tag = tag;
         this.metaName = metaName;
         this.icon = icon;
      }
   }

   private static List<Info> list;

   private MbEngine() {
   }

   private static Block machines() {
      return (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
   }

   private static IMetaTileEntity prototype(int id) {
      return id > 0 && id < GregTechAPI.METATILEENTITIES.length ? GregTechAPI.METATILEENTITIES[id] : null;
   }

   /** Every multiblock controller registered by GregTech and its addons that can show its own structure. */
   public static List<Info> controllers() {
      if (list == null) {
         List<Info> out = new ArrayList<Info>();
         for (int id = 1; id < GregTechAPI.METATILEENTITIES.length; id++) {
            IMetaTileEntity mte = GregTechAPI.METATILEENTITIES[id];
            if (mte instanceof MTEMultiBlockBase && mte instanceof com.gtnewhorizon.structurelib.alignment.constructable.IConstructable) {
               try {
                  ItemStack icon = new ItemStack(machines(), 1, id);
                  out.add(new Info(id, icon.getDisplayName(), tag(mte.getClass().getName()), mte.getMetaName(), icon));
               } catch (RuntimeException | LinkageError broken) {
                  // A broken addon machine must not take the list down.
               }
            }
         }
         java.util.Collections.sort(out, new java.util.Comparator<Info>() {
            public int compare(Info a, Info b) {
               return a.name.compareToIgnoreCase(b.name);
            }
         });
         list = out;
      }
      return list;
   }

   private static String tag(String className) {
      if (className.startsWith("tectech.")) return "TT";
      if (className.startsWith("gtPlusPlus.")) return "GT++";
      if (className.startsWith("bartworks.")) return "BW";
      if (className.startsWith("goodgenerator.")) return "GG";
      if (className.startsWith("kekztech.")) return "Kekz";
      if (className.startsWith("kubatech.")) return "Kuba";
      if (className.startsWith("gtnhlanth.")) return "Lanth";
      if (className.startsWith("gtnhintergalactic.")) return "GTNHI";
      if (className.startsWith("gregtech.")) return "GT5U";
      int dot = className.indexOf('.');
      return dot > 0 ? className.substring(0, dot) : "?";
   }

   /** The controller's in-game tooltip lines. */
   public static List<String> description(int id) {
      List<String> lines = new ArrayList<String>();
      IMetaTileEntity mte = prototype(id);
      if (mte != null) {
         try {
            String[] text = mte.getDescription();
            if (text != null) {
               java.util.Collections.addAll(lines, text);
            }
         } catch (RuntimeException | LinkageError broken) {
            lines.add("§cОпис недоступний");
         }
      }
      return lines;
   }

   /** The item StructureLib reads tiers from: stack size is the main tier, channels override single parts. */
   private static ItemStack trigger(int tier, Map<String, Integer> channels) {
      ItemStack stack = new ItemStack((Item)Item.itemRegistry.getObject("structurelib:item.structurelib.constructableTrigger"), Math.max(1, Math.min(64, tier)));
      for (Map.Entry<String, Integer> e : channels.entrySet()) {
         if (e.getValue() > 0) {
            ChannelDataAccessor.setChannelData(stack, e.getKey(), e.getValue());
         }
      }
      return stack;
   }

   public static final class Built {
      public MbModel model;
      /** Names of the separately selectable parts (coils, glass, height…). */
      public final TreeSet<String> channels = new TreeSet<String>();
      public String error = "";
   }

   public static Built build(int id, int tier, Map<String, Integer> channels) {
      Built out = new Built();
      MbCapture.Result r = MbCapture.capture(id, trigger(tier, channels));
      out.error = r.error;
      if (r.world.blocks.size() <= 1) {
         if (out.error.isEmpty()) out.error = "Мод не віддає структуру цього контролера";
         return out;
      }
      for (MbCapture.Visit v : r.visits.values()) {
         try {
            out.channels.addAll(v.channels());
         } catch (RuntimeException | LinkageError ignored) {
            // Channel names are optional.
         }
      }
      int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
      for (Long key : r.world.blocks.keySet()) {
         minX = Math.min(minX, coord(key, 40));
         minY = Math.min(minY, coord(key, 20));
         minZ = Math.min(minZ, coord(key, 0));
      }
      MbModel m = new MbModel();
      m.controllerId = id;
      m.name = new ItemStack(machines(), 1, id).getDisplayName();
      for (Map.Entry<Long, int[]> e : r.world.blocks.entrySet()) {
         int x = coord(e.getKey(), 40), y = coord(e.getKey(), 20), z = coord(e.getKey(), 0);
         Block block = Block.getBlockById(e.getValue()[0]);
         int mteId = -1;
         if (x == 0 && y == 0 && z == 0) {
            mteId = id;
         } else if (block == machines()) {
            net.minecraft.tileentity.TileEntity tile = r.world.tiles.get(e.getKey());
            mteId = tile instanceof BaseMetaTileEntity ? ((BaseMetaTileEntity)tile).getMetaTileID() : -1;
         }
         m.put(new MbModel.Cell(x - minX, y - minY, z - minZ, block, e.getValue()[1], mteId));
      }
      for (Map.Entry<String, List<ItemStack>> e : r.slots.entrySet()) {
         String[] p = e.getKey().split(",");
         long key = MbModel.key(Integer.parseInt(p[0]) - minX, Integer.parseInt(p[1]) - minY, Integer.parseInt(p[2]) - minZ);
         // Some positions (mufflers) stay empty until a hatch is chosen: they are slots without a casing.
         m.slots.put(key, e.getValue());
         MbModel.Cell casing = m.cells.get(key);
         if (casing != null) {
            m.casings.put(key, casing);
         }
      }
      if (m.slots.isEmpty()) {
         openWalls(m);
      }
      out.model = m;
      return out;
   }

   /** A cleanroom takes its hatches anywhere in the shell: offered when the controller asks for hatches and names no spot. */
   private static void openWalls(MbModel m) {
      boolean asks = false;
      for (String error : check(m)) asks |= error.startsWith("Needs") && error.contains("Hatch");
      if (!asks) return;
      List<ItemStack> plain = new ArrayList<ItemStack>();
      for (ItemStack s : MbCapture.allHatches()) {
         String kind = prototype(s.getItemDamage()).getClass().getSimpleName();
         if (kind.equals("MTEHatchEnergy") || kind.equals("MTEHatchMaintenance")) plain.add(s);
      }
      for (Map.Entry<Long, MbModel.Cell> e : m.cells.entrySet()) {
         if (e.getValue().mteId >= 0) continue;
         m.slots.put(e.getKey(), plain);
         m.casings.put(e.getKey(), e.getValue());
      }
   }

   private static int coord(long key, int shift) {
      int v = (int)(key >> shift & 0xFFFFF);
      return v >= 0x80000 ? v - 0x100000 : v;
   }

   /** Highest trigger value that still changes the shape, up to 32. {@code channel} null means the main tier. */
   public static int maxTier(int id, String channel, Map<String, Integer> channels) {
      int max = 1;
      String last = null;
      int same = 0;
      for (int t = 1; t <= 32 && same < 5; t++) {
         Map<String, Integer> c = new LinkedHashMap<String, Integer>(channels);
         if (channel != null) c.put(channel, t);
         MbCapture.Result r = MbCapture.capture(id, trigger(channel == null ? t : 1, c));
         StringBuilder sig = new StringBuilder();
         for (Map.Entry<Long, int[]> e : new java.util.TreeMap<Long, int[]>(r.world.blocks).entrySet()) {
            sig.append(e.getKey()).append(':').append(e.getValue()[0]).append(':').append(e.getValue()[1]).append(';');
         }
         if (sig.toString().equals(last)) {
            same++;
         } else {
            same = 0;
            max = t;
            last = sig.toString();
         }
      }
      return max;
   }

   public static Category category(ItemStack hatch) {
      IMetaTileEntity mte = prototype(hatch.getItemDamage());
      if (mte instanceof MTEHatchMaintenance) return Category.MAINTENANCE;
      if (mte instanceof MTEHatchMuffler) return Category.MUFFLER;
      if (mte instanceof MTEHatchInputBus) return Category.INPUT_BUS;
      if (mte instanceof MTEHatchOutputBus) return Category.OUTPUT_BUS;
      if (mte instanceof MTEHatchInput) return Category.INPUT_HATCH;
      if (mte instanceof MTEHatchOutput) return Category.OUTPUT_HATCH;
      if (mte instanceof MTEHatchEnergy) return Category.ENERGY;
      if (mte instanceof MTEHatchDynamo) return Category.DYNAMO;
      String name = mte == null ? "" : mte.getClass().getSimpleName();
      if (name.contains("Energy") || name.contains("Laser") && name.contains("Target")) return Category.ENERGY;
      if (name.contains("Dynamo") || name.contains("Laser")) return Category.DYNAMO;
      return Category.OTHER;
   }

   private static int hatchTier(ItemStack hatch) {
      IMetaTileEntity mte = prototype(hatch.getItemDamage());
      return mte instanceof MTETieredMachineBlock ? ((MTETieredMachineBlock)mte).mTier : 0;
   }

   /** Puts a module into a slot, or restores the casing when {@code hatch} is null. */
   public static void setModule(MbModel m, long key, ItemStack hatch) {
      if (!m.slots.containsKey(key)) {
         return;
      }
      if (hatch != null) {
         m.put(new MbModel.Cell((int)(key >> 40 & 0xFFFFF), (int)(key >> 20 & 0xFFFFF), (int)(key & 0xFFFFF), machines(), 0, hatch.getItemDamage()));
      } else if (m.casings.containsKey(key)) {
         m.cells.put(key, m.casings.get(key));
      } else {
         m.cells.remove(key);
      }
   }

   public static void clearModules(MbModel m) {
      for (Long key : m.slots.keySet()) {
         setModule(m, key, null);
      }
   }

   /** Picks the hatch of one category: the chosen voltage tier for budget, the most capable one for top. */
   private static ItemStack choose(List<ItemStack> accepted, Category category, int tier, boolean top) {
      ItemStack best = null;
      int bestScore = Integer.MIN_VALUE;
      for (ItemStack s : accepted) {
         if (category(s) != category) continue;
         IMetaTileEntity mte = prototype(s.getItemDamage());
         String name = mte.getClass().getSimpleName();
         boolean fancy = name.contains("Auto") || name.contains("ME") || name.contains("Multi") || name.contains("CraftingInput") || name.contains("Debug") || name.contains("Drone");
         if (name.contains("Debug") || name.contains("Creative") || name.contains("CraftingInput")) continue;
         int score = -Math.abs(hatchTier(s) - tier) * 10;
         if (category == Category.MAINTENANCE) {
            score = top ? (name.contains("Auto") ? 100 : 0) : (fancy ? 0 : 100);
         } else {
            // Exact class match keeps special-purpose hatches (cryotheum, steam…) out of the automatic choice.
            boolean plain = name.equals("MTEHatchEnergy") || name.equals("MTEHatchInput") || name.equals("MTEHatchOutput")
                  || name.equals("MTEHatchInputBus") || name.equals("MTEHatchOutputBus") || name.equals("MTEHatchMuffler") || name.equals("MTEHatchDynamo");
            score += top ? (fancy ? 5 : plain ? 3 : 0) : (plain ? 5 : fancy ? -500 : -200);
         }
         if (score > bestScore) {
            bestScore = score;
            best = s;
         }
      }
      return best;
   }

   /** Fills the slots with one of each module the machine normally needs; dedicated slots are all filled. */
   private static final String[] TIERS = {"ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "UHV", "UEV", "UIV", "UMV", "UXV", "MAX"};

   /**
    * Places the modules a machine needs and lets the controller's own check judge every one of them: StructureLib offers
    * more hatches per spot than many controllers accept.
    */
   public static List<String> autoFill(MbModel m, int tier, boolean top) {
      List<String> notes = fill(m, tier, top);
      // The controller may ask for a higher voltage than chosen.
      int needed = tier;
      java.util.regex.Pattern wanted = java.util.regex.Pattern.compile("required (\\w+)-tiered energy|Tier too low \\(minimum: (\\w+)\\)");
      for (String error : check(m)) {
         java.util.regex.Matcher found = wanted.matcher(error);
         if (found.find()) needed = Math.max(needed, java.util.Arrays.asList(TIERS).indexOf(found.group(1) != null ? found.group(1) : found.group(2)));
      }
      if (needed > tier) {
         notes = fill(m, needed, top);
         notes.add("Контролер вимагає люки " + TIERS[needed]);
      }
      return notes;
   }

   private static List<String> fill(MbModel m, int tier, boolean top) {
      clearModules(m);
      List<String> notes = new ArrayList<String>();
      IMetaTileEntity mte = prototype(m.controllerId);
      MTEMultiBlockBase machine = mte instanceof MTEMultiBlockBase ? (MTEMultiBlockBase)mte : null;
      java.util.Set<Long> used = new java.util.HashSet<Long>();
      for (Map.Entry<Long, List<ItemStack>> slot : m.slots.entrySet()) {
         TreeSet<Category> kinds = new TreeSet<Category>();
         for (ItemStack s : slot.getValue()) kinds.add(category(s));
         // Mufflers, and spots where only one kind of hatch may stand and no casing can, are not optional.
         if (kinds.size() == 1 && (kinds.first() == Category.MUFFLER || !m.casings.containsKey(slot.getKey()))) {
            ItemStack h = choose(slot.getValue(), kinds.first(), tier, top);
            if (h != null) {
               setModule(m, slot.getKey(), h);
               used.add(slot.getKey());
            }
         }
      }
      List<String> errors = check(m);
      Category[] wanted = {Category.MAINTENANCE, Category.MUFFLER, Category.ENERGY, Category.DYNAMO, Category.INPUT_BUS,
            Category.INPUT_HATCH, Category.OUTPUT_BUS, Category.OUTPUT_HATCH};
      for (Category category : wanted) {
         if (category == Category.MAINTENANCE && machine != null && !machine.getDefaultHasMaintenanceChecks()) continue;
         boolean done = false;
         for (Long key : used) {
            done |= category(stackOf(m.cells.get(key))) == category;
         }
         if (done) continue;
         List<Map.Entry<Long, List<ItemStack>>> spots = new ArrayList<Map.Entry<Long, List<ItemStack>>>();
         for (Map.Entry<Long, List<ItemStack>> slot : m.slots.entrySet()) {
            if (!used.contains(slot.getKey()) && choose(slot.getValue(), category, tier, top) != null) spots.add(slot);
         }
         // The most specialised spot first, so universal ones stay free.
         java.util.Collections.sort(spots, new java.util.Comparator<Map.Entry<Long, List<ItemStack>>>() {
            public int compare(Map.Entry<Long, List<ItemStack>> a, Map.Entry<Long, List<ItemStack>> b) {
               return a.getValue().size() - b.getValue().size();
            }
         });
         boolean placed = false;
         for (Map.Entry<Long, List<ItemStack>> slot : spread(spots, 12)) {
            setModule(m, slot.getKey(), choose(slot.getValue(), category, tier, top));
            List<String> after = check(m);
            if (!broke(errors, after)) {
               errors = after;
               used.add(slot.getKey());
               placed = true;
               break;
            }
            setModule(m, slot.getKey(), null);
         }
         if (!placed && spots.isEmpty() && acceptsAnywhere(m, category)) {
            notes.add("Не вистачило місця: " + category.title);
         }
      }
      addMissing(m, used, errors, tier);
      return notes;
   }

   private static boolean structural(List<String> errors) {
      for (String e : errors) {
         if (e.startsWith("Expected at") || e.startsWith("Invalid block") || e.startsWith("Does not accept")) return true;
      }
      return false;
   }

   private static boolean broke(List<String> before, List<String> after) {
      return structural(after) && !structural(before);
   }

   /** At most {@code limit} entries, taken evenly across the list so that every layer gets a try. */
   private static <T> List<T> spread(List<T> all, int limit) {
      if (all.size() <= limit) return all;
      List<T> some = new ArrayList<T>();
      for (int i = 0; i < limit; i++) some.add(all.get(i * all.size() / limit));
      return some;
   }

   /**
    * Steam, rotor, beam, data hatches, a second input, one output per layer and the like: keeps adding (or swapping) a
    * hatch while the controller's own check gets closer to passing.
    */
   private static void addMissing(MbModel m, java.util.Set<Long> used, List<String> errors, int tier) {
      long deadline = System.currentTimeMillis() + 4000;
      java.util.regex.Pattern exactly = java.util.regex.Pattern.compile("Needs exactly (\\d+) (.+?) Hatch");
      for (int round = 0; round < 48 && !errors.isEmpty(); round++) {
         boolean trimmed = false;
         for (String error : errors) {
            java.util.regex.Matcher exact = exactly.matcher(error);
            trimmed |= exact.find() && removeSurplus(m, exact.group(2), Integer.parseInt(exact.group(1)));
         }
         if (trimmed) {
            errors = check(m);
            continue;
         }
         List<String> next = addOne(m, used, errors, tier, false, deadline);
         // Only when no free spot helps may a placed hatch make way for another.
         if (next == null) next = addOne(m, used, errors, tier, true, deadline);
         if (next == null) return;
         errors = next;
      }
   }

   /** One more hatch that brings the check closer to passing: the errors left, or null when none does. */
   private static List<String> addOne(MbModel m, java.util.Set<Long> used, List<String> errors, int tier, boolean swap, long deadline) {
      String first = errors.get(0);
      // A wrong voltage or glass is solved elsewhere: another hatch must not be piled on for it.
      boolean absent = first.startsWith("Missing") || first.startsWith("Expect") || first.startsWith("Need") || first.startsWith("Require")
            || first.contains("needs at least");
      java.util.regex.Matcher exact = java.util.regex.Pattern.compile("Needs exactly (\\d+) (.+?) Hatch").matcher(first);
      int needed = exact.find() ? Integer.parseInt(exact.group(1)) : 0;
      Map<Class<?>, List<Long>> spots = new java.util.LinkedHashMap<Class<?>, List<Long>>();
      Map<Class<?>, ItemStack> picks = new HashMap<Class<?>, ItemStack>();
      for (Map.Entry<Long, List<ItemStack>> slot : m.slots.entrySet()) {
         if (used.contains(slot.getKey()) != swap) continue;
         for (ItemStack s : slot.getValue()) {
            IMetaTileEntity mte = prototype(s.getItemDamage());
            if (mte == null) continue;
            Class<?> kind = mte.getClass();
            // Never picked automatically: they are offered by StructureLib yet rejected by many controllers.
            String simple = kind.getSimpleName();
            if (simple.contains("CraftingInput") || simple.contains("ME") || simple.contains("Debug") || simple.contains("Creative")) continue;
            List<Long> list = spots.get(kind);
            if (list == null) spots.put(kind, list = new ArrayList<Long>());
            if (!list.contains(slot.getKey())) list.add(slot.getKey());
            ItemStack old = picks.get(kind);
            if (old == null || distance(s, tier) < distance(old, tier)) picks.put(kind, s);
         }
      }
      for (Map.Entry<Class<?>, List<Long>> e : spots.entrySet()) {
         String kindName = picks.get(e.getKey()).getDisplayName();
         for (Long key : spread(e.getValue(), 24)) {
            if (System.currentTimeMillis() > deadline) return null;
            ItemStack hatch = null;
            for (ItemStack s : m.slots.get(key)) {
               IMetaTileEntity mte = prototype(s.getItemDamage());
               if (mte != null && mte.getClass() == e.getKey() && (hatch == null || distance(s, tier) < distance(hatch, tier))) hatch = s;
            }
            MbModel.Cell old = m.cells.get(key);
            ItemStack previous = old != null && old.mteId >= 0 ? stackOf(old) : null;
            setModule(m, key, hatch);
            List<String> after = check(m);
            boolean moved = after.size() == errors.size() && !after.contains(first);
            boolean better = !broke(errors, after) && (after.size() < errors.size()
                  || moved && (swap ? first.startsWith("Expect") : absent)
                  || !swap && needed > 0 && after.size() == errors.size() && kindName.contains(exact.group(2)) && count(m, e.getKey()) <= needed);
            if (better) {
               used.add(key);
               return after;
            }
            setModule(m, key, previous);
         }
      }
      return null;
   }

   private static boolean removeSurplus(MbModel m, String name, int wanted) {
      List<Long> found = new ArrayList<Long>();
      for (Long key : m.slots.keySet()) {
         MbModel.Cell c = m.cells.get(key);
         if (c != null && c.mteId >= 0 && c.mteId != m.controllerId && stackOf(c).getDisplayName().contains(name)) found.add(key);
      }
      for (int i = wanted; i < found.size(); i++) setModule(m, found.get(i), null);
      return found.size() > wanted;
   }

   private static int count(MbModel m, Class<?> kind) {
      int n = 0;
      for (Long key : m.slots.keySet()) {
         MbModel.Cell c = m.cells.get(key);
         if (c != null && c.mteId >= 0 && prototype(c.mteId).getClass() == kind) n++;
      }
      return n;
   }

   private static int distance(ItemStack hatch, int tier) {
      IMetaTileEntity mte = prototype(hatch.getItemDamage());
      return mte instanceof MTEHatch ? Math.abs(((MTEHatch)mte).mTier - tier) : 99;
   }

   private static boolean acceptsAnywhere(MbModel m, Category category) {
      for (List<ItemStack> l : m.slots.values()) {
         for (ItemStack s : l) {
            if (category(s) == category) return true;
         }
      }
      return false;
   }

   /** An in-memory world with the model's blocks and GregTech tile entities, for rendering and checking. */
   public static MbWorld world(MbModel m) {
      MbWorld w = new MbWorld();
      for (MbModel.Cell c : m.cells.values()) {
         w.setBlock(c.x, c.y, c.z, c.block, c.meta, 2);
         IMetaTileEntity proto = c.mteId < 0 ? null : prototype(c.mteId);
         if (proto != null) {
            try {
               BaseMetaTileEntity base = new BaseMetaTileEntity();
               base.setWorldObj(w);
               base.xCoord = c.x;
               base.yCoord = c.y;
               base.zCoord = c.z;
               IMetaTileEntity mte = proto.newMetaEntity(base);
               base.setMetaTileID((short)c.mteId);
               base.setMetaTileEntity(mte);
               mte.setBaseMetaTileEntity(base);
               base.setFrontFacing(c.mteId == m.controllerId ? ForgeDirection.getOrientation(m.facing) : outward(m, c));
               w.setTileEntity(c.x, c.y, c.z, base);
            } catch (RuntimeException | LinkageError broken) {
               // Rendered as a plain machine block instead.
            }
         }
      }
      return w;
   }

   /** Hatches face the open side of the structure. */
   private static ForgeDirection outward(MbModel m, MbModel.Cell c) {
      int[] size = m.size();
      if (c.y == size[1] - 1 && m.get(c.x, c.y + 1, c.z) == null && c.x > 0 && c.x < size[0] - 1 && c.z > 0 && c.z < size[2] - 1) return ForgeDirection.UP;
      for (ForgeDirection d : new ForgeDirection[] {ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST, ForgeDirection.UP, ForgeDirection.DOWN}) {
         if (m.get(c.x + d.offsetX, c.y + d.offsetY, c.z + d.offsetZ) == null) return d;
      }
      return ForgeDirection.NORTH;
   }

   /** Runs the controller's own structure check against the model. Empty result means the machine would form. */
   public static List<String> check(MbModel m) {
      return check(m, null);
   }

   /**
    * When the structure is valid, gives the hatches in {@code view} (built from {@code m}) the casing texture they get in game,
    * so the 3D view shows the formed machine.
    */
   public static boolean showFormed(MbModel m, MbWorld view) {
      Map<Long, Integer> textures = new HashMap<Long, Integer>();
      if (!check(m, textures).isEmpty()) return false;
      for (Map.Entry<Long, Integer> e : textures.entrySet()) {
         net.minecraft.tileentity.TileEntity tile = view.tiles.get(e.getKey());
         if (tile instanceof BaseMetaTileEntity && ((BaseMetaTileEntity)tile).getMetaTileEntity() instanceof MTEHatch) {
            ((MTEHatch)((BaseMetaTileEntity)tile).getMetaTileEntity()).updateTexture(e.getValue());
         }
      }
      return true;
   }

   private static List<String> check(MbModel m, Map<Long, Integer> textures) {
      List<String> errors = new ArrayList<String>();
      try {
         int turns = (4 - turnsFromNorth(m.facing)) % 4;
         m = MbLayout.rotate(m, turns);
         MbWorld w = world(m);
         BaseMetaTileEntity base = null;
         for (MbModel.Cell c : m.cells.values()) {
            if (c.mteId == m.controllerId) base = (BaseMetaTileEntity)w.tiles.get(MbModel.key(c.x, c.y, c.z));
         }
         if (base == null) {
            errors.add("Немає контролера");
            return errors;
         }
         MTEMultiBlockBase machine = (MTEMultiBlockBase)base.getMetaTileEntity();
         machine.clearHatches();
         List<StructureError> found = new ArrayList<StructureError>();
         machine.checkMachine(base, null, found);
         for (StructureError e : found) errors.add(e.getDisplayString());
         // Some machines claim maintenance yet have no place for the hatch.
         if (machine.getDefaultHasMaintenanceChecks() && !MTEMultiBlockBase.disableMaintenance && machine.mMaintenanceHatches.isEmpty()
               && acceptsAnywhere(m, Category.MAINTENANCE)) {
            errors.add("Немає Maintenance Hatch");
         }
         if (textures != null && errors.isEmpty()) {
            // Carry each texture index in the cell meta while turning the model back.
            for (Long key : new ArrayList<Long>(m.cells.keySet())) {
               net.minecraft.tileentity.TileEntity tile = w.tiles.get(key);
               if (!(tile instanceof BaseMetaTileEntity) || !(((BaseMetaTileEntity)tile).getMetaTileEntity() instanceof MTEHatch)) continue;
               MbModel.Cell c = m.cells.get(key);
               m.cells.put(key, new MbModel.Cell(c.x, c.y, c.z, c.block, textureIndex((MTEHatch)((BaseMetaTileEntity)tile).getMetaTileEntity()), c.mteId));
            }
            for (MbModel.Cell c : MbLayout.rotate(m, (4 - turns) % 4).cells.values()) {
               if (c.mteId >= 0 && c.meta > 0) textures.put(MbModel.key(c.x, c.y, c.z), c.meta);
            }
         }
      } catch (RuntimeException | LinkageError e) {
         errors.add("Контролер не дає перевірити себе без світу (" + e.getClass().getSimpleName() + ")");
      }
      return errors;
   }

   private static int textureIndex(MTEHatch hatch) {
      try {
         java.lang.reflect.Field page = MTEHatch.class.getDeclaredField("texturePage");
         java.lang.reflect.Field index = MTEHatch.class.getDeclaredField("textureIndex");
         page.setAccessible(true);
         index.setAccessible(true);
         return page.getInt(hatch) << 7 | index.getInt(hatch);
      } catch (ReflectiveOperationException e) {
         return 0;
      }
   }

   public static ItemStack stackOf(MbModel.Cell c) {
      if (c.mteId >= 0) {
         return new ItemStack(machines(), 1, c.mteId);
      }
      Item item = Item.getItemFromBlock(c.block);
      return item == null ? null : new ItemStack(item, 1, c.block.damageDropped(c.meta));
   }

   public static boolean needsMaintenance(int id) {
      IMetaTileEntity mte = prototype(id);
      return mte instanceof MTEMultiBlockBase && ((MTEMultiBlockBase)mte).getDefaultHasMaintenanceChecks();
   }

   public static int pollutionPerSecond(int id) {
      IMetaTileEntity mte = prototype(id);
      try {
         return mte instanceof MTEMultiBlockBase ? ((MTEMultiBlockBase)mte).getPollutionPerSecond(null) : 0;
      } catch (RuntimeException | LinkageError e) {
         return 0;
      }
   }

   /** Reads real blocks into a model. Positions that are air are skipped; the first controller found names the model. */
   public static MbModel fromWorld(net.minecraft.world.World w, Iterable<int[]> positions, int[] origin) {
      MbModel m = new MbModel();
      m.controllerId = -1;
      for (int[] p : positions) {
         Block block = w.getBlock(p[0], p[1], p[2]);
         if (block == null || block.isAir(w, p[0], p[1], p[2])) continue;
         int mteId = -1;
         net.minecraft.tileentity.TileEntity tile = w.getTileEntity(p[0], p[1], p[2]);
         if (block == machines() && tile instanceof gregtech.api.interfaces.tileentity.IGregTechTileEntity) {
            gregtech.api.interfaces.tileentity.IGregTechTileEntity gt = (gregtech.api.interfaces.tileentity.IGregTechTileEntity)tile;
            mteId = gt.getMetaTileID();
            if (m.controllerId < 0 && prototype(mteId) instanceof MTEMultiBlockBase) {
               m.controllerId = mteId;
               m.name = new ItemStack(machines(), 1, mteId).getDisplayName();
               m.facing = Math.max(2, gt.getFrontFacing().ordinal());
            }
         }
         int meta = tile instanceof bartworks.system.material.TileEntityMetaGeneratedBlock
               ? ((bartworks.system.material.TileEntityMetaGeneratedBlock)tile).mMetaData : w.getBlockMetadata(p[0], p[1], p[2]);
         m.put(new MbModel.Cell(p[0] - origin[0], p[1] - origin[1], p[2] - origin[2], block, meta, mteId));
      }
      return m;
   }

   /**
    * Copies the formed machine the player looks at: finds the tier whose shape fits the real blocks best, then reads the
    * real blocks, hatches and coils at those positions.
    */
   public static MbModel scan(net.minecraft.world.World w, int x, int y, int z) {
      net.minecraft.tileentity.TileEntity tile = w.getTileEntity(x, y, z);
      if (!(tile instanceof gregtech.api.interfaces.tileentity.IGregTechTileEntity)) return null;
      gregtech.api.interfaces.tileentity.IGregTechTileEntity gt = (gregtech.api.interfaces.tileentity.IGregTechTileEntity)tile;
      int id = gt.getMetaTileID();
      if (!(prototype(id) instanceof MTEMultiBlockBase)) return null;
      int turns = turnsFromNorth(gt.getFrontFacing().ordinal());
      List<int[]> best = null;
      Built bestBuilt = null;
      double bestScore = 0;
      int[] bestOrigin = null;
      int max = maxTier(id, null, new LinkedHashMap<String, Integer>());
      for (int tier = 1; tier <= max; tier++) {
         Built built = build(id, tier, new LinkedHashMap<String, Integer>());
         if (built.model == null) continue;
         MbModel shape = MbLayout.rotate(built.model, turns);
         MbModel.Cell controller = null;
         for (MbModel.Cell c : shape.cells.values()) {
            if (c.mteId == id) controller = c;
         }
         if (controller == null) continue;
         int[] origin = {x - controller.x, y - controller.y, z - controller.z};
         List<int[]> positions = new ArrayList<int[]>();
         int same = 0;
         for (MbModel.Cell c : shape.cells.values()) {
            int[] p = {origin[0] + c.x, origin[1] + c.y, origin[2] + c.z};
            positions.add(p);
            if (w.getBlock(p[0], p[1], p[2]) == c.block) same++;
         }
         // Hatch spots that are empty in the generated shape (mufflers) are read too.
         for (Long key : shape.slots.keySet()) {
            if (!shape.cells.containsKey(key)) {
               positions.add(new int[] {origin[0] + coord(key, 40), origin[1] + coord(key, 20), origin[2] + coord(key, 0)});
            }
         }
         // A bigger shape wins only if it fits at least as well.
         double score = same - (shape.cells.size() - same);
         if (best == null || score > bestScore) {
            bestScore = score;
            best = positions;
            bestBuilt = built;
            bestOrigin = origin;
         }
      }
      if (best == null) return null;
      MbModel real = fromWorld(w, best, bestOrigin);
      real.controllerId = id;
      real.name = bestBuilt.model.name;
      real.facing = Math.max(2, gt.getFrontFacing().ordinal());
      MbModel shape = MbLayout.rotate(bestBuilt.model, turns);
      for (Map.Entry<Long, List<ItemStack>> e : shape.slots.entrySet()) {
         real.slots.put(e.getKey(), e.getValue());
         if (shape.casings.containsKey(e.getKey())) {
            real.casings.put(e.getKey(), shape.casings.get(e.getKey()));
         }
      }
      return real;
   }

   /** Clockwise quarter turns that take a north-facing shape to {@code facing}. */
   public static int turnsFromNorth(int facing) {
      return facing == 5 ? 1 : facing == 3 ? 2 : facing == 4 ? 3 : 0;
   }

   /** Saved templates keep blocks only: take the module positions back from the matching generated shape. */
   public static void restoreSlots(MbModel m) {
      if (!(prototype(m.controllerId) instanceof MTEMultiBlockBase)) return;
      int max = maxTier(m.controllerId, null, new LinkedHashMap<String, Integer>());
      for (int tier = 1; tier <= max; tier++) {
         Built built = build(m.controllerId, tier, new LinkedHashMap<String, Integer>());
         if (built.model == null) continue;
         MbModel shape = MbLayout.rotate(built.model, turnsFromNorth(m.facing));
         java.util.Set<Long> expected = new java.util.HashSet<Long>(shape.cells.keySet());
         expected.addAll(shape.slots.keySet());
         if (!expected.containsAll(m.cells.keySet()) || !m.cells.keySet().containsAll(shape.cells.keySet())) continue;
         m.slots.clear();
         m.casings.clear();
         m.slots.putAll(shape.slots);
         m.casings.putAll(shape.casings);
         return;
      }
   }

   /** Saves a selected part of the world as a template of the multiblock tab. */
   public static boolean saveRegion(net.minecraft.world.World w, com.github.lunatrius.core.util.vector.Vector3i min,
         com.github.lunatrius.core.util.vector.Vector3i max, String name) {
      long volume = (max.x - min.x + 1L) * (max.y - min.y + 1L) * (max.z - min.z + 1L);
      if (volume <= 0 || volume > 1000000L) return false;
      List<int[]> positions = new ArrayList<int[]>();
      for (int x = min.x; x <= max.x; x++) {
         for (int y = min.y; y <= max.y; y++) {
            for (int z = min.z; z <= max.z; z++) positions.add(new int[] {x, y, z});
         }
      }
      MbModel m = fromWorld(w, positions, new int[] {min.x, min.y, min.z});
      if (m.cells.isEmpty()) return false;
      if (m.name.isEmpty()) m.name = name;
      return MbStore.save(name.isEmpty() ? "multiblock" : name, m);
   }
}
