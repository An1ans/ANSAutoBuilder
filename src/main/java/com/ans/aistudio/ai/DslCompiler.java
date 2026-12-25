package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.ModernBlockMapper;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.editor.EditorTools;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;

/**
 * Turns a model's JSON plan into blocks. The plan is untrusted: sizes and work are capped, every block is checked
 * against this game's registry, and one bad operation is skipped instead of losing the whole build.
 */
public final class DslCompiler {
   static final int MAX = 96;
   private static final int MAX_OPS = 1500;
   private static final long MAX_WORK = 32000000L;
   private static final List<String> SURROUND = Arrays.asList("box", "hollow_box", "room", "walls", "floor", "cylinder", "hollow_cylinder", "cone",
      "sphere", "hollow_sphere", "dome", "pillars", "roof_gable", "roof_pyramid", "roof_hip", "set", "door", "tree");

   private final Map<String, BlockEntry> palette = new HashMap<>();
   private StudioDocument doc;
   private int dx, dy, dz;
   private long work;

   /** What had to be corrected, for the chat and for the repair request. */
   public final Map<String, String> replaced = new LinkedHashMap<>();
   public int applied;
   public int skipped;
   public boolean cut;

   public static StudioDocument compile(String json) {
      return new DslCompiler().build(json, null);
   }

   /** @param base the build to change, or null for a new one */
   public StudioDocument build(String answer, StudioDocument base) {
      if (answer == null || answer.length() > 1 << 20) throw new IllegalArgumentException("Response size");
      JsonObject plan = parse(answer);
      if (plan.has("palette") && plan.get("palette").isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : plan.getAsJsonObject("palette").entrySet()) {
            palette.put(entry.getKey(), block(entry.getValue().isJsonPrimitive() ? entry.getValue().getAsString() : ""));
         }
      }
      JsonArray list = plan.has("ops") && plan.get("ops").isJsonArray() ? plan.getAsJsonArray("ops") : new JsonArray();
      if (list.size() == 0) throw new IllegalArgumentException("ops");
      List<JsonObject> ops = new ArrayList<>();
      for (JsonElement element : list) {
         if (element.isJsonObject() && ops.size() < MAX_OPS) ops.add(flat(element.getAsJsonObject()));
         else skipped++;
      }

      spread(plan, "size", "width", "height", "length");
      if (base != null) base = stretch(AiWorkshop.copy(base), ops);
      int w = base != null ? base.getWidth() : clamp(number(plan, "width", 20), 1, MAX);
      int h = base != null ? base.getHeight() : clamp(number(plan, "height", 14), 1, MAX);
      int l = base != null ? base.getLength() : clamp(number(plan, "length", 20), 1, MAX);
      int[] box = {0, 0, 0, w - 1, h - 1, l - 1};
      // Eaves at -1 or a tower above the declared height are normal; move and grow the volume instead of cutting them.
      for (JsonObject op : ops) reach(op, box, w, h, l);
      dx = -Math.max(box[0], -MAX);
      dy = -Math.max(box[1], -MAX);
      dz = -Math.max(box[2], -MAX);
      int limit = base == null ? MAX : 128;
      doc = new StudioDocument(base != null ? base.getName() : name(plan), Math.max(w, Math.min(limit, box[3] + 1 + dx)), Math.max(h, Math.min(limit, box[4] + 1 + dy)), Math.max(l, Math.min(limit, box[5] + 1 + dz)));
      if (base != null) {
         for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
            if (!base.getBlock(x, y, z).isAir() && doc.inBounds(x + dx, y + dy, z + dz)) doc.setBlockRaw(x + dx, y + dy, z + dz, base.getBlock(x, y, z));
         }
      }
      for (JsonObject op : ops) {
         try {
            if (!kind(op).equals("stretch")) repeat(op, w, h, l);
            applied++;
         } catch (IllegalArgumentException | IllegalStateException | ClassCastException | UnsupportedOperationException exception) {
            skipped++;
         }
      }
      if (applied == 0) throw new IllegalArgumentException("ops");
      if (base == null) {
         if (StudioStats.compute(doc).solidBlocks == 0) throw new IllegalArgumentException("Empty design");
         doc.cropToContent();
         StudioDocument clean = new StudioDocument(doc.getName(), 1, 1, 1);
         clean.restoreSnapshot(doc.createSnapshot());
         doc = clean;
      }
      return doc;
   }

   /** Why the result is not worth showing, or null when it looks like a real build. */
   public String weakness(StudioDocument result, StudioDocument base) {
      if (base != null) return same(result, base) ? "the edit changed nothing" : skipped > applied ? "most operations were invalid" : null;
      StudioStats stats = StudioStats.compute(result);
      long volume = (long)result.getWidth() * result.getHeight() * result.getLength();
      if (skipped > applied) return "most operations were invalid";
      if (stats.solidBlocks < 40) return "the build is almost empty";
      if (stats.materials.size() < 3) return "only " + stats.materials.size() + " material used, details are missing";
      if (volume > 300 && stats.solidBlocks > volume * 0.9) return "it is a solid block without rooms or shape";
      return null;
   }

   private static boolean same(StudioDocument a, StudioDocument b) {
      return a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight() && a.getLength() == b.getLength()
         && Arrays.equals(a.createSnapshot().voxels, b.createSnapshot().voxels);
   }

   /** One line for the chat, empty when nothing had to be fixed. */
   public String notes() {
      StringBuilder out = new StringBuilder();
      if (!replaced.isEmpty()) {
         out.append("Замінив блоки, яких немає в 1.7.10: ");
         int shown = 0;
         for (Map.Entry<String, String> entry : replaced.entrySet()) {
            if (shown++ == 4) {
               out.append(" та ще ").append(replaced.size() - 4);
               break;
            }
            out.append(shown > 1 ? ", " : "").append(entry.getKey()).append(" на ").append(entry.getValue());
         }
         out.append(". ");
      }
      if (skipped > 0) out.append("Пропустив хибних дій: ").append(skipped).append(". ");
      if (cut) out.append("Відповідь обірвалась, побудував те, що надійшло. ");
      return out.toString().trim();
   }

   /** Some models write corners as lists: "from":[0,1,0],"to":[8,4,8]. */
   private static JsonObject flat(JsonObject op) {
      spread(op, "from", "x1", "y1", "z1");
      spread(op, "to", "x2", "y2", "z2");
      for (String name : new String[]{"at", "pos", "position"}) spread(op, name, "x", "y", "z");
      spread(op, "center", "cx", "y", "cz");
      return op;
   }

   private static void spread(JsonObject object, String name, String... parts) {
      JsonElement list = object.get(name);
      if (list == null || !list.isJsonArray() || list.getAsJsonArray().size() != 3) return;
      for (int i = 0; i < 3; i++) if (!object.has(parts[i])) object.add(parts[i], list.getAsJsonArray().get(i));
      object.remove(name);
   }

   private JsonObject parse(String answer) {
      int start = answer.indexOf('{'), end = answer.lastIndexOf('}');
      if (start < 0 || end <= start) throw new IllegalArgumentException("No JSON");
      try {
         return new JsonParser().parse(answer.substring(start, end + 1)).getAsJsonObject();
      } catch (RuntimeException broken) {
         // A long plan is often cut in the middle of its last operation; keep the complete ones.
         int ops = answer.indexOf("\"ops\"", start);
         for (int tries = 0; ops > 0 && end > ops && tries < 40; tries++, end = answer.lastIndexOf('}', end - 1)) {
            try {
               JsonObject plan = new JsonParser().parse(answer.substring(start, end + 1) + "]}").getAsJsonObject();
               cut = true;
               return plan;
            } catch (RuntimeException again) {
               // Try one operation less.
            }
         }
         throw new IllegalArgumentException("Broken JSON");
      }
   }

   /** Inserts copies of a layer first, so all other coordinates can already count on the new height. */
   private StudioDocument stretch(StudioDocument base, List<JsonObject> ops) {
      for (JsonObject op : ops) {
         if (!kind(op).equals("stretch")) continue;
         int at = clamp(number(op, "y", base.getHeight() / 2), 0, base.getHeight() - 1);
         int add = clamp(number(op, "add", 1), 0, 128 - base.getHeight());
         StudioDocument taller = new StudioDocument(base.getName(), base.getWidth(), base.getHeight() + add, base.getLength());
         for (int y = 0; y < taller.getHeight(); y++) for (int z = 0; z < base.getLength(); z++) for (int x = 0; x < base.getWidth(); x++) {
            taller.setBlockRaw(x, y, z, base.getBlock(x, y <= at ? y : Math.max(at, y - add), z));
         }
         base = taller;
      }
      return base;
   }

   private void reach(JsonObject op, int[] box, int w, int h, int l) {
      String kind = kind(op);
      if (!SURROUND.contains(kind)) return;
      try {
         int[] b = bounds(op, kind, w, h, l);
         int n = Math.max(0, copies(op) - 1);
         for (int i = 0; i < 3; i++) {
            int step = number(op, i == 0 ? "dx" : i == 1 ? "dy" : "dz", 0) * n;
            box[i] = Math.min(box[i], Math.min(b[i], b[i] + step));
            box[i + 3] = Math.max(box[i + 3], Math.max(b[i + 3], b[i + 3] + step));
         }
      } catch (IllegalArgumentException exception) {
         // The same operation is reported when it runs.
      }
   }

   private static String kind(JsonObject op) {
      String kind = text(op, "op", text(op, "type", "")).toLowerCase(Locale.ROOT);
      switch (kind) {
         case "fill": case "cuboid": case "wall": case "solid_box": return "box";
         case "shell": case "hollow": return "hollow_box";
         case "roof": case "gable_roof": return "roof_gable";
         case "pyramid": case "pyramid_roof": return "roof_pyramid";
         case "place": case "block": return "set";
         default: return kind;
      }
   }

   private static int[] bounds(JsonObject op, String kind, int w, int h, int l) {
      int x1 = number(op, "x1", 0), z1 = number(op, "z1", 0), x2 = number(op, "x2", w - 1), z2 = number(op, "z2", l - 1);
      if (op.has("cx") || op.has("cz") || op.has("r")) {
         int r = clamp(number(op, "r", 5), 1, 64), cx = number(op, "cx", w / 2), cz = number(op, "cz", l / 2);
         boolean ball = kind.contains("sphere") || kind.equals("dome");
         int y1 = ball ? number(op, "cy", number(op, "y", h / 2)) - (kind.equals("dome") ? 0 : r) : number(op, "y1", number(op, "y", 0));
         return new int[]{cx - r, y1, cz - r, cx + r, ball ? y1 + (kind.equals("dome") ? r : 2 * r) : y1 + height(op, 8) - 1, cz + r};
      }
      if (kind.equals("set") || kind.equals("door") || kind.equals("tree")) {
         int x = number(op, "x", number(op, "x1", 0)), y = number(op, "y", number(op, "y1", 0)), z = number(op, "z", number(op, "z1", 0));
         return kind.equals("tree") ? new int[]{x - 2, y, z - 2, x + 2, y + number(op, "h", 5) + 1, z + 2} : new int[]{x, y, z, x, kind.equals("door") ? y + 1 : y, z};
      }
      if (kind.startsWith("roof")) {
         int y = number(op, "y", number(op, "y1", h / 2));
         int span = kind.equals("roof_gable") ? (alongX(op, x1, z1, x2, z2) ? Math.abs(z2 - z1) : Math.abs(x2 - x1)) : Math.min(Math.abs(x2 - x1), Math.abs(z2 - z1));
         return new int[]{Math.min(x1, x2), y, Math.min(z1, z2), Math.max(x1, x2), y + span / 2, Math.max(z1, z2)};
      }
      int y1 = kind.equals("floor") ? number(op, "y", number(op, "y1", 0)) : number(op, "y1", number(op, "y", 0));
      int y2 = kind.equals("floor") ? y1 : number(op, "y2", op.has("h") ? y1 + height(op, 1) - 1 : op.has("y") ? y1 : h - 1);
      return new int[]{Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)};
   }

   private static int height(JsonObject op, int fallback) {
      return clamp(op.has("h") || !op.has("y2") ? number(op, "h", fallback) : number(op, "y2", 0) - number(op, "y1", 0) + 1, 1, 128);
   }

   private static int copies(JsonObject op) {
      return clamp(number(op, "repeat", 1), 1, 64);
   }

   private void repeat(JsonObject op, int w, int h, int l) {
      String kind = kind(op);
      if (kind.equals("replace")) {
         replace(op);
         return;
      }
      boolean clear = kind.equals("clear");
      if (!clear && !SURROUND.contains(kind)) throw new IllegalArgumentException("Unknown op");
      int[] b = bounds(op, kind, w, h, l);
      for (int i = 0; i < copies(op); i++) {
         work += (long)(b[3] - b[0] + 1) * (b[4] - b[1] + 1) * (b[5] - b[2] + 1);
         if (work > MAX_WORK) throw new IllegalArgumentException("Work limit");
         int x = dx + i * number(op, "dx", 0), y = dy + i * number(op, "dy", 0), z = dz + i * number(op, "dz", 0);
         draw(op, kind, clear ? BlockEntry.AIR : named(text(op, "block", kind.equals("door") ? "wooden_door" : "stonebrick")), b[0] + x, b[1] + y, b[2] + z, b[3] + x, b[4] + y, b[5] + z, x, y, z);
      }
   }

   private void draw(JsonObject op, String kind, BlockEntry block, int x1, int y1, int z1, int x2, int y2, int z2, int ox, int oy, int oz) {
      boolean round = op.has("cx") || op.has("cz") || op.has("r");
      if (round) {
         int r = (x2 - x1) / 2;
         if (kind.equals("cone") || kind.startsWith("roof")) {
            int rise = y2 - y1 + 1;
            for (int i = 0; i < rise; i++) EditorTools.fillCylinder3D(doc, x1 + r, y1 + i, z1 + r, 1, Math.max(1, r - i * r / rise), block, false);
         } else if (kind.contains("sphere") || kind.equals("dome")) {
            EditorTools.fillSphere3D(doc, x1 + r, kind.equals("dome") ? y1 : y1 + r, z1 + r, r, block, !kind.equals("sphere"), kind.equals("dome"));
         } else {
            EditorTools.fillCylinder3D(doc, x1 + r, y1, z1 + r, y2 - y1 + 1, r, block, !kind.equals("cylinder"));
         }
      } else if (kind.equals("walls")) {
         EditorTools.fillBox3D(doc, x1, y1, z1, x2, y2, z1, block, false);
         EditorTools.fillBox3D(doc, x1, y1, z2, x2, y2, z2, block, false);
         EditorTools.fillBox3D(doc, x1, y1, z1, x1, y2, z2, block, false);
         EditorTools.fillBox3D(doc, x2, y1, z1, x2, y2, z2, block, false);
      } else if (kind.equals("pillars")) {
         int step = Math.max(2, number(op, "step", 4));
         for (int x = x1; x <= x2; x += step) for (int z : new int[]{z1, z2}) EditorTools.fillBox3D(doc, x, y1, z, x, y2, z, block, false);
         for (int z = z1; z <= z2; z += step) for (int x : new int[]{x1, x2}) EditorTools.fillBox3D(doc, x, y1, z, x, y2, z, block, false);
         EditorTools.fillBox3D(doc, x2, y1, z2, x2, y2, z2, block, false);
      } else if (kind.equals("roof_gable")) {
         gable(op, block, x1, y1, z1, x2, z2, alongX(op, x1, z1, x2, z2));
      } else if (kind.startsWith("roof")) {
         for (int i = 0; x1 + i <= x2 - i && z1 + i <= z2 - i; i++) {
            int a = x1 + i, b = x2 - i, c = z1 + i, d = z2 - i;
            EditorTools.fillBox3D(doc, a, y1 + i, c, b, y1 + i, c, slope(block, 2), false);
            EditorTools.fillBox3D(doc, a, y1 + i, d, b, y1 + i, d, slope(block, 3), false);
            EditorTools.fillBox3D(doc, a, y1 + i, c, a, y1 + i, d, slope(block, 0), false);
            EditorTools.fillBox3D(doc, b, y1 + i, c, b, y1 + i, d, slope(block, 1), false);
            // The next ring stands on this one, so the roof has no holes at the corners.
            if (b - a < 2 || d - c < 2) EditorTools.fillBox3D(doc, a, y1 + i, c, b, y1 + i, d, solid(block), false);
         }
      } else if (kind.equals("door")) {
         int side = Math.max(0, "wsen".indexOf(text(op, "facing", "n").toLowerCase(Locale.ROOT).charAt(0)));
         // The panel sits on the outer side: 0 west, 1 north, 2 east, 3 south.
         doc.setBlockRaw(x1, y1, z1, new BlockEntry(block.block, new int[]{0, 3, 2, 1}[side]));
         doc.setBlockRaw(x1, y1 + 1, z1, new BlockEntry(block.block, 8));
      } else if (kind.equals("tree")) {
         int top = y2 - 1;
         BlockEntry leaves = named(text(op, "leaves", "leaves:4"));
         for (int y = top - 2; y <= top + 1; y++) {
            int r = y < top ? 2 : 1;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
               if (Math.abs(x) + Math.abs(z) < 2 * r && doc.getBlock(x1 + 2 + x, y, z1 + 2 + z).isAir()) doc.setBlockRaw(x1 + 2 + x, y, z1 + 2 + z, leaves);
            }
         }
         EditorTools.fillBox3D(doc, x1 + 2, y1, z1 + 2, x1 + 2, top - 1, z1 + 2, op.has("block") ? block : named("log"), false);
      } else {
         EditorTools.fillBox3D(doc, x1, y1, z1, x2, y2, z2, block, kind.equals("hollow_box") || kind.equals("room"));
      }
   }

   private static boolean alongX(JsonObject op, int x1, int z1, int x2, int z2) {
      String axis = text(op, "axis", "");
      return axis.isEmpty() ? Math.abs(x2 - x1) > Math.abs(z2 - z1) : axis.equalsIgnoreCase("x");
   }

   /** @param ridgeX the ridge runs along x, the slopes face north and south */
   private void gable(JsonObject op, BlockEntry block, int x1, int y, int z1, int x2, int z2, boolean ridgeX) {
      int span = ridgeX ? z2 - z1 : x2 - x1;
      BlockEntry fill = op.has("gable") ? named(text(op, "gable", "")) : null;
      for (int i = 0; i <= span / 2; i++) {
         if (fill != null && span - 2 * i > 1) {
            if (ridgeX) for (int x : new int[]{x1 + inset(op), x2 - inset(op)}) EditorTools.fillBox3D(doc, x, y + i, z1 + i + 1, x, y + i, z2 - i - 1, fill, false);
            else for (int z : new int[]{z1 + inset(op), z2 - inset(op)}) EditorTools.fillBox3D(doc, x1 + i + 1, y + i, z, x2 - i - 1, y + i, z, fill, false);
         }
         BlockEntry ridge = span - 2 * i == 0 ? solid(block) : null;
         if (ridgeX) {
            EditorTools.fillBox3D(doc, x1, y + i, z1 + i, x2, y + i, z1 + i, ridge != null ? ridge : slope(block, 2), false);
            EditorTools.fillBox3D(doc, x1, y + i, z2 - i, x2, y + i, z2 - i, ridge != null ? ridge : slope(block, 3), false);
         } else {
            EditorTools.fillBox3D(doc, x1 + i, y + i, z1, x1 + i, y + i, z2, ridge != null ? ridge : slope(block, 0), false);
            EditorTools.fillBox3D(doc, x2 - i, y + i, z1, x2 - i, y + i, z2, ridge != null ? ridge : slope(block, 1), false);
         }
      }
   }

   private static int inset(JsonObject op) {
      return clamp(number(op, "overhang", 0), 0, 4);
   }

   private static BlockEntry slope(BlockEntry block, int meta) {
      return block.block instanceof BlockStairs ? new BlockEntry(block.block, meta) : block;
   }

   /** Stairs have no shape for a ridge; the full block they are cut from does. */
   private static BlockEntry solid(BlockEntry block) {
      if (!(block.block instanceof BlockStairs)) return block;
      String name = block.registryName;
      String[][] pairs = {{"spruce", "planks:1"}, {"birch", "planks:2"}, {"jungle", "planks:3"}, {"acacia", "planks:4"}, {"dark_oak", "planks:5"}, {"oak", "planks"},
         {"stone_brick", "stonebrick"}, {"nether", "nether_brick"}, {"brick", "brick_block"}, {"quartz", "quartz_block"}, {"sandstone", "sandstone"}};
      for (String[] pair : pairs) if (name.contains(pair[0])) return BlockEntry.parse(pair[1]);
      return BlockEntry.parse("cobblestone");
   }

   private void replace(JsonObject op) {
      BlockEntry target = named(text(op, "target", text(op, "from", ""))), block = named(text(op, "block", text(op, "to", "")));
      if (target.isAir()) throw new IllegalArgumentException("target");
      work += (long)doc.getWidth() * doc.getHeight() * doc.getLength();
      if (work > MAX_WORK) throw new IllegalArgumentException("Work limit");
      // Models often forget the variant number, so fall back to every variant of the same block.
      if (swap(target, block, true) == 0 && swap(target, block, false) == 0) throw new IllegalArgumentException("target");
   }

   private int swap(BlockEntry target, BlockEntry block, boolean exact) {
      int count = 0;
      for (int y = 0; y < doc.getHeight(); y++) for (int z = 0; z < doc.getLength(); z++) for (int x = 0; x < doc.getWidth(); x++) {
         BlockEntry old = doc.getBlock(x, y, z);
         if (exact ? !old.equals(target) : old.block != target.block) continue;
         boolean stairs = old.block instanceof BlockStairs && block.block instanceof BlockStairs;
         doc.setBlockRaw(x, y, z, stairs ? new BlockEntry(block.block, old.meta) : block);
         count++;
      }
      return count;
   }

   private BlockEntry named(String name) {
      BlockEntry known = palette.get(name);
      return known != null ? known : block(name);
   }

   /** A block that surely exists in this game, whatever the model made up. */
   BlockEntry block(String spec) {
      String name = spec.trim();
      if (name.length() > 100) name = name.substring(0, 100);
      if (name.equalsIgnoreCase("air") || name.equalsIgnoreCase("minecraft:air")) return BlockEntry.AIR;
      if (com.ans.autobuilder.compat.ArchCraft.isText(name)) {
         BlockEntry shaped = BlockEntry.parse(name);
         if (!shaped.isAir()) return shaped;
      }
      BlockEntry found = BlockEntry.AIR;
      try {
         // Models write both "Stone_Bricks" and "stone bricks"; block names of mods can hold capitals, so try as is first.
         if (name.matches("\\d{1,3}(:\\d{1,2})?")) {
            String[] id = name.split(":");
            found = new BlockEntry(Block.getBlockById(Integer.parseInt(id[0])), id.length > 1 ? Integer.parseInt(id[1]) : 0);
         } else {
            found = ModernBlockMapper.mapTo1710(name);
         }
         if (found.isAir()) found = ModernBlockMapper.mapTo1710(name.toLowerCase(Locale.ROOT).replace(' ', '_'));
         if (found.isAir() && name.contains(":")) found = ModernBlockMapper.mapTo1710(name.replaceAll("(:\\d+)?$", "").replaceAll("^.*:", "").toLowerCase(Locale.ROOT));
      } catch (RuntimeException exception) {
         // Falls through to the plain stone below.
      }
      if (found.isAir()) found = BlockEntry.parse("minecraft:stonebrick");
      if (found.block instanceof BlockTorch && found.meta == 0) found = new BlockEntry(found.block, 5);
      String asked = name.replaceFirst("^minecraft:", "").replaceFirst(":\\d+$", ""), got = found.registryName.replaceFirst("^minecraft:", "");
      if (!asked.equalsIgnoreCase(got) && replaced.size() < 64) replaced.put(asked.isEmpty() ? "(порожньо)" : asked, found.getSpec().replaceFirst("^minecraft:", ""));
      return found;
   }

   private static String name(JsonObject plan) {
      String name = text(plan, "name", "AI").replaceAll("[\\p{Cntrl}§]", " ").trim();
      return name.isEmpty() ? "AI" : name.substring(0, Math.min(48, name.length()));
   }

   private static String text(JsonObject object, String name, String fallback) {
      JsonElement value = object.get(name);
      return value == null || !value.isJsonPrimitive() || value.getAsString().trim().isEmpty() ? fallback : value.getAsString().trim();
   }

   private static int number(JsonObject object, String name, int fallback) {
      JsonElement value = object.get(name);
      if (value == null || !value.isJsonPrimitive()) return fallback;
      double number = Double.parseDouble(value.getAsString().trim());
      if (!(Math.abs(number) <= 512)) throw new IllegalArgumentException("Coordinate");
      return (int)Math.round(number);
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }
}
