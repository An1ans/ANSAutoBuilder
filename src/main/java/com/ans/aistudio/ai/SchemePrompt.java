package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;

/** What the model is told: the plan language, and a short picture of the build it has to change. */
final class SchemePrompt {
   private static final String LANGUAGE = "You design buildings for Minecraft 1.7.10 (GTNH modpack). Answer with ONE JSON object and nothing else.\n"
      + "Coordinates: x = width, y = height (0 is the ground), z = length. The front side is z=0. Ranges include both ends. Operations run in order, later ones overwrite earlier ones.\n"
      + "Format: {\"name\":\"short name\",\"width\":W,\"height\":H,\"length\":L,\"palette\":{\"wall\":\"stonebrick\"},\"ops\":[...]}. \"block\" is a palette key or a block id.\n"
      + "Operations:\n"
      + "box, hollow_box (shell with floor and ceiling), walls (4 sides only), clear (makes air): x1,y1,z1,x2,y2,z2,block\n"
      + "floor: y,x1,z1,x2,z2,block\n"
      + "pillars (columns around the edge): x1,z1,x2,z2,y1,y2,step,block\n"
      + "cylinder, hollow_cylinder, cone: cx,cz,y1,h,r,block\n"
      + "sphere, hollow_sphere, dome: cx,cy,cz,r,block\n"
      + "roof_gable: y,x1,z1,x2,z2,block,axis (\"x\" or \"z\" = direction of the ridge),gable (block that closes the triangles),overhang (how far the roof sticks out over the gable walls)\n"
      + "roof_pyramid: y,x1,z1,x2,z2,block\n"
      + "set: x,y,z,block    door: x,y,z,facing (n,s,w,e = outside)    tree: x,y,z,h,block,leaves\n"
      + "Any operation can be copied in a row with \"repeat\":count and \"dx\",\"dy\",\"dz\" = step between copies. Use it for windows, lamps, columns and floors.\n"
      + "Roofs made of a stairs block turn the stairs by themselves.\n"
      + "Block ids of 1.7.10 only, id or id:number. Variants use numbers: planks 0 oak 1 spruce 2 birch 3 jungle 4 acacia 5 dark oak; log 0 oak 1 spruce 2 birch; stonebrick 0 plain 1 mossy 2 cracked 3 chiseled; "
      + "wool, stained_glass, stained_glass_pane, stained_hardened_clay, carpet: 0 white 1 orange 3 light blue 4 yellow 5 lime 7 gray 8 light gray 9 cyan 11 blue 12 brown 13 green 14 red 15 black. "
      + "Also: stone, cobblestone, mossy_cobblestone, brick_block, sandstone, nether_brick, quartz_block, iron_block, gold_block, obsidian, hardened_clay, glass, glass_pane, glowstone; "
      + "oak_stairs, spruce_stairs, birch_stairs, dark_oak_stairs, stone_stairs, stone_brick_stairs, brick_stairs, nether_brick_stairs, quartz_stairs, sandstone_stairs, stone_slab, wooden_slab, "
      + "fence, nether_brick_fence, iron_bars, cobblestone_wall, ladder, torch, bookshelf, crafting_table, furnace, chest, leaves:4, grass, dirt, water, flower_pot, hay_block, redstone_lamp. Blocks added after 1.7.10 do not exist.\n";

   private static final String CRAFT = "Quality rules:\n"
      + "- Follow the request exactly: type of building, size, materials, style. Without a size choose a fitting one, usually 15-40 blocks wide.\n"
      + "- Give it a shape people recognise: a base wider than the walls, corner posts or pillars of another material, a roof that sticks out one block over the walls, and depth in the facade. Never a plain box.\n"
      + "- Use 5-9 materials that fit together, one of them dominant.\n"
      + "- Walls are one block thick. Windows are real openings filled with glass or glass_pane, repeated in an even rhythm on all sides. The entrance is on the front with a door or an open gate, and nothing blocks it.\n"
      + "- Inside: a floor on every storey, a height of 3-4 blocks each, lamps, a way up (ladder or stairs) and some furniture that fits the purpose. Rooms stay empty of wall material.\n"
      + "- Roofs cover the whole building without holes.\n"
      + "- 25-90 operations; prefer repeat over long lists.\n";

   /** Small but complete, so a weak model can copy the technique and not only the format. */
   private static final String EXAMPLE = "Example for \"small cottage\":\n"
      + "{\"name\":\"Cottage\",\"width\":13,\"height\":12,\"length\":11,\"palette\":{\"base\":\"cobblestone\",\"post\":\"log:1\",\"wall\":\"planks\",\"roof\":\"spruce_stairs\",\"trim\":\"planks:1\",\"glass\":\"glass_pane\",\"lamp\":\"glowstone\"},\"ops\":["
      + "{\"op\":\"box\",\"x1\":0,\"y1\":0,\"z1\":0,\"x2\":12,\"y2\":0,\"z2\":10,\"block\":\"base\"},"
      + "{\"op\":\"floor\",\"y\":0,\"x1\":2,\"z1\":2,\"x2\":10,\"z2\":8,\"block\":\"trim\"},"
      + "{\"op\":\"walls\",\"x1\":1,\"y1\":1,\"z1\":1,\"x2\":11,\"y2\":4,\"z2\":9,\"block\":\"wall\"},"
      + "{\"op\":\"pillars\",\"x1\":1,\"z1\":1,\"x2\":11,\"z2\":9,\"y1\":1,\"y2\":4,\"step\":5,\"block\":\"post\"},"
      + "{\"op\":\"box\",\"x1\":3,\"y1\":2,\"z1\":1,\"x2\":4,\"y2\":3,\"z2\":1,\"block\":\"glass\",\"repeat\":2,\"dx\":5},"
      + "{\"op\":\"box\",\"x1\":3,\"y1\":2,\"z1\":9,\"x2\":4,\"y2\":3,\"z2\":9,\"block\":\"glass\",\"repeat\":2,\"dx\":5},"
      + "{\"op\":\"clear\",\"x1\":6,\"y1\":1,\"z1\":1,\"x2\":6,\"y2\":2,\"z2\":1},{\"op\":\"door\",\"x\":6,\"y\":1,\"z\":1,\"facing\":\"n\"},"
      + "{\"op\":\"roof_gable\",\"y\":5,\"x1\":0,\"z1\":0,\"x2\":12,\"z2\":10,\"axis\":\"x\",\"block\":\"roof\",\"gable\":\"wall\",\"overhang\":1},"
      + "{\"op\":\"box\",\"x1\":9,\"y1\":1,\"z1\":8,\"x2\":9,\"y2\":11,\"z2\":8,\"block\":\"base\"},"
      + "{\"op\":\"set\",\"x\":3,\"y\":4,\"z\":5,\"block\":\"lamp\",\"repeat\":2,\"dx\":6},{\"op\":\"set\",\"x\":2,\"y\":1,\"z\":8,\"block\":\"crafting_table\"},{\"op\":\"set\",\"x\":3,\"y\":1,\"z\":8,\"block\":\"furnace\"}]}\n"
      + "Larger requests need clearly more shape and detail than this example.";

   private static final String EDIT = "You change an existing build. Its description follows in the message.\n"
      + "- Return only operations for what changes; everything else stays as it is. Never rebuild the whole thing.\n"
      + "- Coordinates are those of the existing build. You may go outside it, also below 0: the volume grows by itself.\n"
      + "- Extra operations: replace: target,block (swaps a material everywhere; use the exact ids from the description). "
      + "stretch: y,add (repeats layer y so the build becomes taller; runs first, all other coordinates count on the result).\n"
      + "- width, height and length may be left out.\n";

   private SchemePrompt() {
   }

   /** What the installed decoration mods add; nothing is said about missing ones. */
   private static String mods() {
      StringBuilder out = new StringBuilder();
      java.util.List<String> shapes = com.ans.autobuilder.compat.ArchCraft.shapeNames();
      if (!shapes.isEmpty()) {
         out.append("ArchitectureCraft shapes are available and welcome for roofs, trim, arches and columns. A block id is \"ac:SHAPE:material:number@facing\", facing n, s, w or e, with ^ for upside down, ")
            .append("for example \"ac:").append(shapes.get(0)).append(":minecraft:planks:0@n\". Shapes: ").append(String.join(", ", shapes.subList(0, Math.min(40, shapes.size())))).append(".\n");
      }
      int chisel = 0;
      for (Object key : net.minecraft.block.Block.blockRegistry.getKeys()) {
         String id = String.valueOf(key);
         if (!id.startsWith("chisel:") || !id.matches("chisel:(marble|limestone|andesite|diorite|granite|factoryblock|concrete|laboratory|technical|warningSign|basalt|cloud|fantasy|temple|futura)")) continue;
         out.append(chisel++ == 0 ? "Chisel decoration blocks are available, data 0-15 picks the carving: " : ", ").append(id);
      }
      if (chisel > 0) out.append(".\n");
      return out.toString();
   }

   static String system(boolean edit) {
      return edit ? LANGUAGE + mods() + EDIT : LANGUAGE + mods() + CRAFT + EXAMPLE;
   }

   /** Size, materials with their extent, and two small maps instead of thousands of blocks. */
   static String describe(StudioDocument doc) {
      int w = doc.getWidth(), h = doc.getHeight(), l = doc.getLength();
      StudioStats stats = StudioStats.compute(doc);
      StringBuilder out = new StringBuilder("Existing build: width ").append(w).append(", height ").append(h).append(", length ").append(l).append(".\nMaterials (letter, id, count, x y z range):\n");
      String letters = "ABCDEFGHIJKLMN";
      int shown = Math.min(letters.length(), stats.materials.size());
      BlockEntry[] known = new BlockEntry[shown];
      for (int i = 0; i < shown; i++) {
         known[i] = stats.materials.get(i).entry;
         int[] b = {w, h, l, -1, -1, -1};
         for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++) {
            if (!doc.getBlock(x, y, z).equals(known[i])) continue;
            b[0] = Math.min(b[0], x);
            b[1] = Math.min(b[1], y);
            b[2] = Math.min(b[2], z);
            b[3] = Math.max(b[3], x);
            b[4] = Math.max(b[4], y);
            b[5] = Math.max(b[5], z);
         }
         out.append(letters.charAt(i)).append(' ').append(known[i].getSpec().replaceFirst("^minecraft:", "")).append(' ').append(stats.materials.get(i).count)
            .append("  ").append(b[0]).append("..").append(b[3]).append(' ').append(b[1]).append("..").append(b[4]).append(' ').append(b[2]).append("..").append(b[5]).append('\n');
      }
      int sx = (w + 39) / 40, sy = (h + 39) / 40, sz = (l + 39) / 40;
      int level = Math.min(h - 1, 2);
      out.append("Front view from z=0 (top row is y=").append((h - 1) / sy * sy).append(", one letter = ").append(sx).append('x').append(sy).append(" blocks, . is air, ? is another block):\n");
      for (int y = (h - 1) / sy * sy; y >= 0; y -= sy) {
         for (int x = 0; x < w; x += sx) {
            BlockEntry seen = BlockEntry.AIR;
            for (int z = 0; z < l && seen.isAir(); z++) seen = doc.getBlock(x, y, z);
            out.append(letter(seen, known, letters));
         }
         out.append('\n');
      }
      out.append("Plan at y=").append(level).append(" (first row is z=0, one letter = ").append(sx).append('x').append(sz).append(" blocks):\n");
      for (int z = 0; z < l; z += sz) {
         for (int x = 0; x < w; x += sx) out.append(letter(doc.getBlock(x, level, z), known, letters));
         out.append('\n');
      }
      return out.toString();
   }

   private static char letter(BlockEntry block, BlockEntry[] known, String letters) {
      if (block.isAir()) return '.';
      for (int i = 0; i < known.length; i++) if (known[i].equals(block)) return letters.charAt(i);
      return '?';
   }
}
