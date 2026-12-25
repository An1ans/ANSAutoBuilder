package com.ans.autobuilder.client.mb;

import com.ans.aistudio.core.SafeNbt;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/**
 * Favourites, recently opened controllers and saved templates under config/ans_multiblocks/.
 * Every call reads the disk: screens should cache the results instead of calling per frame.
 */
@SideOnly(Side.CLIENT)
public final class MbStore {
   private static final int MAX_RECENT = 20;
   private static final int MAX_IDS = 2000;
   private static final int MAX_TEMPLATES = 500;
   private static final int MAX_CELLS = 200000;
   private static final long MAX_TEMPLATE_BYTES = 8L << 20;
   private static final String MACHINES = "gregtech:gt.blockmachines";
   private static final Charset UTF8 = Charset.forName("UTF-8");

   private MbStore() {
   }

   public static final class Loaded {
      public MbModel model;
      /** Blocks of the template that this game does not have; their cells were left out. */
      public final Set<String> missing = new LinkedHashSet<String>();
   }

   public static Set<Integer> favorites() {
      return readIds("favorites.txt", MAX_IDS);
   }

   /** Returns whether the controller is a favourite afterwards. */
   public static boolean toggleFavorite(int controllerId) {
      Set<Integer> ids = favorites();
      boolean added = !ids.remove(controllerId);
      if (added) {
         ids.add(controllerId);
      }
      return writeIds("favorites.txt", ids) ? added : !added;
   }

   /** Newest first. */
   public static List<Integer> recent() {
      return new ArrayList<Integer>(readIds("recent.txt", MAX_RECENT));
   }

   public static void addRecent(int controllerId) {
      List<Integer> ids = recent();
      ids.remove(Integer.valueOf(controllerId));
      ids.add(0, controllerId);
      writeIds("recent.txt", ids.subList(0, Math.min(MAX_RECENT, ids.size())));
   }

   public static List<String> templates() {
      List<String> names = new ArrayList<String>();
      File[] files = new File(dir(), "templates").listFiles();
      for (int i = 0; files != null && i < files.length && names.size() < MAX_TEMPLATES; i++) {
         if (!files[i].getName().endsWith(".nbt") || files[i].length() > MAX_TEMPLATE_BYTES) {
            continue;
         }
         try {
            String name = SafeNbt.str(SafeNbt.read(files[i]).get("template"));
            if (templateFile(name).getName().equals(files[i].getName())) {
               names.add(name);
            }
         } catch (Throwable t) {
            FMLLog.warning("[ANSAutoBuilder] Bad template %s: %s", files[i].getName(), t.toString());
         }
      }
      Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
      return names;
   }

   /** Saves under the name, replacing a template with exactly the same name. */
   public static boolean save(String name, MbModel model) {
      if (name == null || name.trim().isEmpty() || name.length() > 128 || model == null || model.cells.size() > MAX_CELLS) {
         return false;
      }
      File file = templateFile(name);
      if (!file.exists() && templates().size() >= MAX_TEMPLATES) {
         return false;
      }
      try {
         NBTTagCompound root = new NBTTagCompound();
         root.setString("template", name);
         root.setString("name", model.name);
         root.setInteger("controllerId", model.controllerId);
         root.setInteger("facing", model.facing);
         List<String> palette = new ArrayList<String>();
         root.setIntArray("cells", pack(model.cells.values(), palette));
         root.setIntArray("casings", pack(model.casings.values(), palette));
         NBTTagList names = new NBTTagList();
         for (String block : palette) {
            names.appendTag(new NBTTagString(block));
         }
         root.setTag("palette", names);
         // The same hatch list repeats over many slots: store each once. All hatches are gt.blockmachines items.
         NBTTagCompound lists = new NBTTagCompound();
         List<String> seen = new ArrayList<String>();
         int[] slots = new int[model.slots.size() * 4];
         int n = 0;
         for (Map.Entry<Long, List<ItemStack>> e : model.slots.entrySet()) {
            int[] ids = new int[e.getValue().size()];
            for (int i = 0; i < ids.length; i++) {
               ids[i] = e.getValue().get(i).getItemDamage();
            }
            String signature = java.util.Arrays.toString(ids);
            int index = seen.indexOf(signature);
            if (index < 0) {
               index = seen.size();
               seen.add(signature);
               lists.setTag("h" + index, new NBTTagIntArray(ids));
            }
            long k = e.getKey();
            slots[n++] = (int)(k >> 40 & 0xFFFFF);
            slots[n++] = (int)(k >> 20 & 0xFFFFF);
            slots[n++] = (int)(k & 0xFFFFF);
            slots[n++] = index;
         }
         root.setTag("hatches", lists);
         root.setIntArray("slots", slots);
         File tmp = tempFor(file);
         OutputStream out = new FileOutputStream(tmp);
         try {
            CompressedStreamTools.writeCompressed(root, out);
         } finally {
            out.close();
         }
         if (tmp.length() > MAX_TEMPLATE_BYTES) {
            tmp.delete();
            return false;
         }
         replace(tmp, file);
         return true;
      } catch (Throwable t) {
         FMLLog.warning("[ANSAutoBuilder] Template save failed: %s", t.toString());
         return false;
      }
   }

   /** Null when the template is absent or unreadable. */
   public static Loaded load(String name) {
      try {
         File file = templateFile(name);
         if (!file.isFile() || file.length() > MAX_TEMPLATE_BYTES) {
            return null;
         }
         Map<String, Object> root = SafeNbt.read(file);
         Loaded loaded = new Loaded();
         MbModel model = new MbModel();
         model.name = SafeNbt.str(root.get("name"));
         model.controllerId = SafeNbt.integer(root.get("controllerId"));
         int facing = SafeNbt.integer(root.get("facing"));
         model.facing = facing >= 2 && facing <= 5 ? facing : 2;
         List<Object> palette = SafeNbt.list(root.get("palette"));
         for (MbModel.Cell c : unpack((int[])root.get("cells"), palette, loaded.missing)) {
            model.put(c);
         }
         for (MbModel.Cell c : unpack((int[])root.get("casings"), palette, loaded.missing)) {
            model.casings.put(MbModel.key(c.x, c.y, c.z), c);
         }
         Map<String, Object> lists = SafeNbt.compound(root.get("hatches"));
         int[] slots = (int[])root.get("slots");
         Block machines = block(MACHINES);
         List<List<ItemStack>> cache = new ArrayList<List<ItemStack>>();
         for (int i = 0; i < lists.size(); i++) {
            List<ItemStack> stacks = new ArrayList<ItemStack>();
            for (int id : (int[])lists.get("h" + i)) {
               if (machines != null && MbStats.metaTileEntity(id) != null) {
                  stacks.add(new ItemStack(machines, 1, id));
               }
            }
            cache.add(stacks);
         }
         for (int i = 0; i + 3 < slots.length && i / 4 < MAX_CELLS; i += 4) {
            List<ItemStack> stacks = cache.get(slots[i + 3]);
            if (!stacks.isEmpty()) {
               model.slots.put(MbModel.key(slots[i], slots[i + 1], slots[i + 2]), new ArrayList<ItemStack>(stacks));
            }
         }
         loaded.model = model;
         return loaded;
      } catch (Throwable t) {
         FMLLog.warning("[ANSAutoBuilder] Template load failed: %s", t.toString());
         return null;
      }
   }

   public static boolean delete(String name) {
      return name != null && templateFile(name).delete();
   }

   /** Six ints per cell: x, y, z, palette index, meta, mteId. */
   private static int[] pack(java.util.Collection<MbModel.Cell> cells, List<String> palette) {
      int[] data = new int[cells.size() * 6];
      int n = 0;
      for (MbModel.Cell c : cells) {
         String block = Block.blockRegistry.getNameForObject(c.block);
         int index = palette.indexOf(block);
         if (index < 0) {
            index = palette.size();
            palette.add(block);
         }
         data[n++] = c.x;
         data[n++] = c.y;
         data[n++] = c.z;
         data[n++] = index;
         data[n++] = c.meta;
         data[n++] = c.mteId;
      }
      return data;
   }

   private static List<MbModel.Cell> unpack(int[] data, List<Object> palette, Set<String> missing) throws IOException {
      if (data.length % 6 != 0 || data.length / 6 > MAX_CELLS) {
         throw new IOException("Пошкоджений шаблон");
      }
      List<MbModel.Cell> cells = new ArrayList<MbModel.Cell>();
      for (int i = 0; i < data.length; i += 6) {
         String name = SafeNbt.str(palette.get(data[i + 3]));
         Block block = block(name);
         int mteId = data[i + 5];
         if (block == null) {
            missing.add(name);
         } else if (mteId >= 0 && MbStats.metaTileEntity(mteId) == null) {
            missing.add(name + " #" + mteId);
         } else if ((data[i] | data[i + 1] | data[i + 2]) >= 0 && data[i] < 1024 && data[i + 1] < 256 && data[i + 2] < 1024) {
            cells.add(new MbModel.Cell(data[i], data[i + 1], data[i + 2], block, data[i + 4] & 0xFFFF, mteId));
         }
      }
      return cells;
   }

   private static Block block(String name) {
      return Block.blockRegistry.containsKey(name) ? (Block)Block.blockRegistry.getObject(name) : null;
   }

   private static File dir() {
      return new File(Minecraft.getMinecraft().mcDataDir, "config/ans_multiblocks");
   }

   private static File templateFile(String name) {
      StringBuilder safe = new StringBuilder();
      for (int i = 0; i < name.length() && safe.length() < 48; i++) {
         char c = name.charAt(i);
         safe.append(Character.isLetterOrDigit(c) || c == '-' || c == ' ' ? c : '_');
      }
      // The hash keeps names apart that sanitise alike or differ only in case.
      return new File(new File(dir(), "templates"), safe + "_" + Integer.toHexString(name.hashCode()) + ".nbt");
   }

   private static Set<Integer> readIds(String fileName, int max) {
      Set<Integer> ids = new LinkedHashSet<Integer>();
      File file = new File(dir(), fileName);
      if (file.isFile() && file.length() <= 65536) {
         try {
            for (String line : Files.readAllLines(file.toPath(), UTF8)) {
               try {
                  if (ids.size() < max) {
                     ids.add(Integer.parseInt(line.trim()));
                  }
               } catch (NumberFormatException e) {
                  // a damaged line loses only itself
               }
            }
         } catch (IOException e) {
            FMLLog.warning("[ANSAutoBuilder] Cannot read %s: %s", fileName, e.toString());
         }
      }
      return ids;
   }

   private static boolean writeIds(String fileName, java.util.Collection<Integer> ids) {
      try {
         File file = new File(dir(), fileName);
         File tmp = tempFor(file);
         List<String> lines = new ArrayList<String>();
         for (Integer id : ids) {
            lines.add(id.toString());
         }
         Files.write(tmp.toPath(), lines, UTF8);
         replace(tmp, file);
         return true;
      } catch (IOException e) {
         FMLLog.warning("[ANSAutoBuilder] Cannot write %s: %s", fileName, e.toString());
         return false;
      }
   }

   private static File tempFor(File file) throws IOException {
      Files.createDirectories(file.getParentFile().toPath());
      return new File(file.getParentFile(), file.getName() + ".tmp");
   }

   private static void replace(File tmp, File file) throws IOException {
      try {
         Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException e) {
         Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      }
   }
}
