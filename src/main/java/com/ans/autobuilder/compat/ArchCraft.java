package com.ans.autobuilder.compat;

import cpw.mods.fml.common.FMLLog;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/**
 * ArchitectureCraft keeps a block's shape, material and direction in its tile entity. This class checks that data,
 * turns it, prices it and gives it a short text form: {@code ac:Stairs:minecraft:planks:1@n}, {@code ^} = upside down.
 */
public final class ArchCraft {
   private static final String PREFIX = "ArchitectureCraft:shape", FRONTS = "nwse";
   /** Shapes that mirror into themselves over the diagonal; all others do it left to right. */
   private static final List<Integer> DIAGONAL = Arrays.asList(1, 2, 8, 9, 12, 13, 14, 18, 19, 25, 28, 31, 36, 37, 38, 74, 76, 78, 81, 82, 88, 92, 93, 115);
   /** Left-hand shapes; the right-hand one has the next id. */
   private static final List<Integer> LEFT_HAND = Arrays.asList(40, 42, 50, 52);
   private static final int[][] DIRS = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
   private static final int[][] MIRROR_X = {{-1, 0, 0}, {0, 1, 0}, {0, 0, 1}}, MIRROR_DIAGONAL = {{0, 0, -1}, {0, 1, 0}, {-1, 0, 0}};
   private static Class<?> shapes;
   private static boolean searched;
   private static volatile Method drops;

   private ArchCraft() {
   }

   public static boolean isShape(Block block) {
      return block != null && String.valueOf(Block.blockRegistry.getNameForObject(block)).startsWith(PREFIX);
   }

   public static boolean installed() {
      return Block.blockRegistry.containsKey(PREFIX);
   }

   /** Shape names the text form accepts; empty without the mod. */
   public static java.util.List<String> shapeNames() {
      java.util.List<String> names = new java.util.ArrayList<>();
      if (installed()) for (Object shape : shapeList()) names.add(((Enum<?>)shape).name());
      return names;
   }

   /** Tile data of one shape made of a block, or null when the mod does not know it. */
   public static NBTTagCompound make(String name, Block base, int meta, int turn) {
      for (Object shape : shapeList()) if (((Enum<?>)shape).name().equals(name)) {
         NBTTagCompound tag = new NBTTagCompound();
         tag.setInteger("Shape", shapeId(shape));
         tag.setString("BaseName", Block.blockRegistry.getNameForObject(base));
         tag.setInteger("BaseData", meta);
         tag.setByte("turn", (byte)turn);
         return validate(tag);
      }
      return null;
   }

   // ---- directions

   /** What {@code SchematicWorld.rotate} does with coordinates; axis 0 = x, 1 = y, 2 = z. */
   public static int[][] rotation(int axis) {
      return axis == 1 ? new int[][]{{0, 0, -1}, {0, 1, 0}, {1, 0, 0}} : axis == 0 ? new int[][]{{1, 0, 0}, {0, 0, 1}, {0, -1, 0}} : new int[][]{{0, 1, 0}, {-1, 0, 0}, {0, 0, 1}};
   }

   public static int[][] mirror(int axis) {
      int[][] m = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
      m[axis][axis] = -1;
      return m;
   }

   private static int[][] times(int[][] a, int[][] b) {
      int[][] out = new int[3][3];
      for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) for (int k = 0; k < 3; k++) out[i][j] += a[i][k] * b[k][j];
      return out;
   }

   private static int[][] turn(int i, int j, int quarters) {
      int q = quarters & 3, c = q == 0 ? 1 : q == 2 ? -1 : 0, s = q == 1 ? 1 : q == 3 ? -1 : 0;
      int[][] m = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
      m[i][i] = m[j][j] = c;
      m[i][j] = -s;
      m[j][i] = s;
      return m;
   }

   /** Local to world, as in ArchitectureCraft's own side and turn tables. */
   static int[][] matrix(int side, int turn) {
      int[][] base;
      switch (side) {
         case 1: base = turn(1, 2, 2); break;
         case 2: base = turn(1, 2, 1); break;
         case 3: base = times(turn(1, 2, -1), turn(2, 0, 2)); break;
         case 4: base = times(turn(0, 1, -1), turn(2, 0, 1)); break;
         case 5: base = times(turn(0, 1, 1), turn(2, 0, -1)); break;
         default: base = turn(1, 2, 0);
      }
      return times(base, turn(2, 0, turn));
   }

   /** The side (0..5) that a side becomes. */
   public static int side(int[][] by, int side) {
      int[] d = DIRS[side], v = new int[3];
      for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) v[i] += by[i][j] * d[j];
      for (int i = 0; i < 6; i++) if (Arrays.equals(DIRS[i], v)) return i;
      return side;
   }

   public static int sides(int[][] by, int mask) {
      int out = 0;
      for (int i = 0; i < 6; i++) if ((mask >> i & 1) != 0) out |= 1 << side(by, i);
      return out;
   }

   private static boolean isMirror(int[][] m) {
      return m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) - m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) + m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]) < 0;
   }

   /** Turns or mirrors a shape in place. */
   public static void transform(NBTTagCompound tag, int[][] by) {
      int[][] m = times(by, matrix(clamp(tag.getInteger("side"), 5), tag.getInteger("turn") & 3));
      if (isMirror(by)) {
         int id = tag.getInteger("Shape");
         m = times(m, DIAGONAL.contains(id) ? MIRROR_DIAGONAL : MIRROR_X);
         if (LEFT_HAND.contains(id)) tag.setInteger("Shape", id + 1);
         else if (LEFT_HAND.contains(id - 1)) tag.setInteger("Shape", id - 1);
         if (tag.hasKey("offsetX")) tag.setByte("offsetX", (byte)-tag.getByte("offsetX"));
      }
      for (int side = 0; side < 6; side++) for (int turn = 0; turn < 4; turn++) {
         if (!Arrays.deepEquals(matrix(side, turn), m)) continue;
         tag.setByte("side", (byte)side);
         tag.setByte("turn", (byte)turn);
      }
      if (tag.hasKey("Disconnected")) tag.setInteger("Disconnected", sides(by, tag.getInteger("Disconnected")));
   }

   private static int clamp(int value, int max) {
      return Math.max(0, Math.min(max, value));
   }

   // ---- data and price

   /** Only the known keys within their limits: a wrong side crashes everyone who sees the block. Null = not a shape. */
   public static NBTTagCompound validate(NBTTagCompound tag) {
      Block base = tag == null ? null : Block.getBlockFromName(tag.getString("BaseName"));
      if (base == null || base == Blocks.air || !tag.hasKey("Shape") || shapeName(tag.getInteger("Shape")) == null) return null;
      NBTTagCompound out = new NBTTagCompound();
      out.setInteger("Shape", tag.getInteger("Shape"));
      material(tag, out, "BaseName", "BaseData", base);
      Block second = Block.getBlockFromName(tag.getString("Name2"));
      if (second != null && second != Blocks.air) material(tag, out, "Name2", "Data2", second);
      out.setByte("side", (byte)clamp(tag.getInteger("side"), 5));
      out.setByte("turn", (byte)(tag.getInteger("turn") & 3));
      if ((tag.getInteger("Disconnected") & 63) != 0) out.setInteger("Disconnected", tag.getInteger("Disconnected") & 63);
      int offset = Math.max(-8, Math.min(8, tag.getInteger("offsetX")));
      if (offset != 0) out.setByte("offsetX", (byte)offset);
      return out;
   }

   private static void material(NBTTagCompound from, NBTTagCompound to, String name, String data, Block block) {
      to.setString(name, Block.blockRegistry.getNameForObject(block));
      to.setInteger(data, from.getInteger(data) & 65535);
   }

   /** Exactly what the block drops when broken, so building and breaking never gains anything; empty when unknown. */
   public static List<ItemStack> cost(Block block, NBTTagCompound tag) {
      NBTTagCompound clean = validate(tag);
      if (clean == null) return Collections.emptyList();
      try {
         TileEntity tile = block.createTileEntity(null, 0);
         tile.readFromNBT(clean);
         if (drops == null) {
            for (Class<?> type = block.getClass(); drops == null && type != null; type = type.getSuperclass()) {
               for (Method method : type.getDeclaredMethods()) {
                  if (!method.getName().equals("getDropsFromTileEntity") || method.getParameterTypes().length != 5) continue;
                  method.setAccessible(true);
                  drops = method;
               }
            }
         }
         List<?> found = (List<?>)drops.invoke(block, null, null, null, tile, 0);
         List<ItemStack> out = new java.util.ArrayList<>();
         for (Object stack : found) {
            if (!(stack instanceof ItemStack) || ((ItemStack)stack).getItem() == null || ((ItemStack)stack).stackSize != 1) return Collections.emptyList();
            out.add((ItemStack)stack);
         }
         return out;
      } catch (Exception | LinkageError ex) {
         FMLLog.warning("[ANS] ArchitectureCraft item is unknown: %s", ex.toString());
         return Collections.emptyList();
      }
   }

   /** Block and meta the shape is made of, for icons and colours. */
   public static Object[] base(NBTTagCompound tag) {
      Block block = Block.getBlockFromName(tag.getString("BaseName"));
      return new Object[]{block == null ? Blocks.planks : block, tag.getInteger("BaseData") & 15};
   }

   // ---- item keys "id:damage[:rest]" for material lists

   public static String itemKey(ItemStack stack) {
      String key = Item.getIdFromItem(stack.getItem()) + ":" + stack.getItemDamage();
      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null) return key;
      if (tag.hasKey("BaseName")) return key + ":" + tag.getInteger("Shape") + "," + tag.getInteger("BaseData") + "," + tag.getString("BaseName");
      return tag.hasKey("block") ? key + ":" + tag.getString("block") : key;
   }

   /** Reads a key from the network; never throws on nonsense, null when there is no such item. */
   public static ItemStack fromItemKey(String key) {
      try {
         String[] parts = key.split(":", 3);
         Item item = Item.getItemById(Integer.parseInt(parts[0]));
         if (item == null) return null;
         ItemStack stack = new ItemStack(item, 1, parts.length > 1 ? Integer.parseInt(parts[1]) : 0);
         if (parts.length > 2) {
            NBTTagCompound tag = new NBTTagCompound();
            String[] shape = parts[2].split(",", 3);
            if (shape.length == 3) {
               tag.setInteger("Shape", Integer.parseInt(shape[0]));
               tag.setString("BaseName", shape[2]);
               tag.setInteger("BaseData", Integer.parseInt(shape[1]));
            } else {
               tag.setString("block", parts[2]);
            }
            stack.setTagCompound(tag);
         }
         return stack;
      } catch (RuntimeException ex) {
         return null;
      }
   }

   // ---- names and text

   private static Object[] shapeList() {
      if (!searched) {
         searched = true;
         try {
            if (installed()) shapes = Class.forName("gcewing.architecture.common.shape.Shape");
         } catch (ClassNotFoundException | LinkageError ex) {
            FMLLog.warning("[ANS] ArchitectureCraft shapes are unknown: %s", ex.toString());
         }
      }
      return shapes == null ? new Object[0] : shapes.getEnumConstants();
   }

   private static int shapeId(Object shape) {
      try {
         return shapes.getField("id").getInt(shape);
      } catch (ReflectiveOperationException ex) {
         return -1;
      }
   }

   private static String shapeName(int id) {
      for (Object shape : shapeList()) if (shapeId(shape) == id) return ((Enum<?>)shape).name();
      return null;
   }

   public static String describe(Block block, NBTTagCompound tag) {
      int side = tag.getInteger("side"), turn = tag.getInteger("turn") & 3;
      String at = side == 0 ? "" + FRONTS.charAt(turn) : side == 1 ? FRONTS.charAt((6 - turn) & 3) + "^" : side + "." + turn;
      return (String.valueOf(Block.blockRegistry.getNameForObject(block)).endsWith("SE") ? "acglow:" : "ac:") + shapeName(tag.getInteger("Shape"))
         + ":" + tag.getString("BaseName") + ":" + tag.getInteger("BaseData") + "@" + at;
   }

   /** True when the text form says everything about this block. */
   public static boolean plain(NBTTagCompound tag) {
      return shapeName(tag.getInteger("Shape")) != null && !tag.hasKey("Name2") && tag.getInteger("Disconnected") == 0 && tag.getInteger("offsetX") == 0;
   }

   public static boolean isText(String text) {
      return text.regionMatches(true, 0, "ac:", 0, 3) || text.regionMatches(true, 0, "acglow:", 0, 7);
   }

   public static Block blockOf(String text) {
      return (Block)Block.blockRegistry.getObject(PREFIX + (text.regionMatches(true, 0, "acglow:", 0, 7) ? "SE" : ""));
   }

   /** The material part of the text form, also when the mod is missing. */
   public static String materialOf(String text) {
      String[] parts = text.split("@", 2)[0].split(":", 3);
      return parts.length < 3 ? "" : parts[2];
   }

   /** @param base the material, already looked up; null when the text names no known shape */
   public static NBTTagCompound parse(String text, Block base, int meta) {
      String[] halves = text.split("@", 2), parts = halves[0].split(":", 3);
      if (parts.length < 3 || base == null || base == Blocks.air) return null;
      for (Object shape : shapeList()) {
         if (!((Enum<?>)shape).name().equalsIgnoreCase(parts[1].trim())) continue;
         NBTTagCompound tag = new NBTTagCompound();
         tag.setInteger("Shape", shapeId(shape));
         tag.setString("BaseName", Block.blockRegistry.getNameForObject(base));
         tag.setInteger("BaseData", meta);
         String at = halves.length > 1 ? halves[1].trim().toLowerCase(java.util.Locale.ROOT) : "n";
         int side = 0, turn = 0;
         if (at.matches("[0-5]\\.[0-3]")) {
            side = at.charAt(0) - '0';
            turn = at.charAt(2) - '0';
         } else {
            turn = at.isEmpty() ? 0 : Math.max(0, FRONTS.indexOf(at.charAt(0)));
            if (at.endsWith("^")) {
               side = 1;
               turn = (6 - turn) & 3;
            }
         }
         tag.setByte("side", (byte)side);
         tag.setByte("turn", (byte)turn);
         return tag;
      }
      return null;
   }

   /** The same shape with its low front towards n, w, s or e (0..3), used by roofs. */
   public static NBTTagCompound facing(NBTTagCompound tag, int front) {
      NBTTagCompound out = (NBTTagCompound)tag.copy();
      boolean up = tag.getInteger("side") == 1;
      out.setByte("side", (byte)(up ? 1 : 0));
      out.setByte("turn", (byte)(up ? (6 - front) & 3 : front));
      return out;
   }
}
