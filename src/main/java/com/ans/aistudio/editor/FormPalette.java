package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.FormSketch.Part;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.init.Blocks;

/** What each part of a form is built of: a weighted mix of blocks per part, from a theme or chosen by the player. */
public final class FormPalette {
   public static final class Share {
      public BlockEntry block;
      public int weight;

      public Share(BlockEntry block, int weight) {
         this.block = block;
         this.weight = weight;
      }
   }

   private static final String COMMON = "GLASS=glass;LIGHT=glowstone;LOG=log;LEAF=leaves*9,leaves:4*2;ROCK=stone*6,cobblestone*3,stonebrick:2*1,mossy_cobblestone*1;SOIL=dirt*8,dirt:1*2;GRASS=grass;"
      + "WATER=water;SAND=sand*9,sandstone*1;SNOW=snow;FLOWER=red_flower,red_flower:3,yellow_flower,red_flower:8;CLOTH=wool:14;STRIPE=wool;THIRD=wool:4;LAVA=lava;";
   /** Name, then the mixes. Anything not named comes from COMMON. */
   private static final String[][] BUILT = {
      {"Замок", "WALL=stonebrick*10,stonebrick:2*3,stonebrick:1*2,cobblestone*2;TRIM=double_stone_slab:8*3,stone*1;ROOF=planks:5*3,planks:1*1;FLOOR=planks:1*4,planks:5*1;FENCE=cobblestone_wall*4,cobblestone_wall:1*1;BEAM=planks:5"},
      {"Мармур", "WALL=quartz_block*9,quartz_block:2*1;TRIM=stained_hardened_clay:0*2,sandstone:2*3;ROOF=stained_hardened_clay:11*2,stained_hardened_clay:9*1;FLOOR=quartz_block:1*1,stone*1;FENCE=nether_brick_fence;BEAM=quartz_block:2;CLOTH=wool:11"},
      {"Цегла", "WALL=brick_block*8,stained_hardened_clay:14*1,stained_hardened_clay:1*1;TRIM=quartz_block;ROOF=nether_brick*4,planks:5*1;FLOOR=planks:2*3,planks:0*1;FENCE=nether_brick_fence;BEAM=planks:5;CLOTH=wool:13"},
      {"Пустеля", "WALL=sandstone:2*6,sandstone*4,stained_hardened_clay:0*1;TRIM=sandstone:1*1,stained_hardened_clay:1*2;ROOF=planks:4*3,brick_block*1;FLOOR=sandstone:2*2,planks:0*1;FENCE=fence;BEAM=planks:4;CLOTH=wool:1;ROCK=sandstone*5,stained_hardened_clay:1*2,hardened_clay*2"},
      {"Хутір", "WALL=planks:0*6,planks:2*2,planks:1*1;TRIM=cobblestone*4,mossy_cobblestone*1;ROOF=planks:1*4,planks:5*1;FLOOR=planks:1;FENCE=fence;BEAM=log:1;CLOTH=wool:13"},
      {"Завод", "WALL=iron_block*4,stained_hardened_clay:9*3,stone*2;TRIM=stained_hardened_clay:15*3,coal_block*1;ROOF=stained_hardened_clay:9*3,stained_hardened_clay:7*1;FLOOR=double_stone_slab:8;GLASS=stained_glass:3;FENCE=iron_bars;BEAM=iron_block;CLOTH=wool:4;STRIPE=wool:15"},
      {"Незер", "WALL=nether_brick*8,stained_hardened_clay:15*1,obsidian*1;TRIM=quartz_block*2,netherrack*1;ROOF=stained_hardened_clay:14*3,nether_brick*1;FLOOR=soul_sand*1,stained_hardened_clay:15*3;GLASS=stained_glass:14;FENCE=nether_brick_fence;BEAM=obsidian;ROCK=netherrack*6,quartz_ore*1,obsidian*1;CLOTH=wool:15;STRIPE=wool:14"},
      {"Лід", "WALL=packed_ice*3,quartz_block*4,snow*3;TRIM=stained_hardened_clay:3*1,wool:3*2;ROOF=stained_hardened_clay:11*1,lapis_block*1;FLOOR=quartz_block:1;GLASS=stained_glass:3;FENCE=iron_bars;BEAM=planks:2;ROCK=packed_ice*4,stone*2,snow*2;CLOTH=wool:3"}
   };
   private static final String[][] WILD = {
      {"Літо", ""},
      {"Осінь", "LEAF=wool:1*3,stained_hardened_clay:1*3,wool:4*2,stained_hardened_clay:14*2;GRASS=grass*6,dirt:2*3;FLOWER=wool:1,yellow_flower;ROCK=stone*5,cobblestone*3,mossy_cobblestone*3"},
      {"Зима", "LEAF=snow*4,leaves:1*3,packed_ice*1;GRASS=snow;ROCK=stone*5,snow*2,packed_ice*1;SAND=snow*2,sand*1;FLOWER=snow;WATER=packed_ice*3,ice*1"},
      {"Казка", "LEAF=wool:10*3,wool:2*3,wool:6*2,stained_glass:2*1;LOG=stained_hardened_clay:9*2,stained_hardened_clay:11*1;GRASS=mycelium*3,stained_hardened_clay:5*1;ROCK=obsidian*2,stained_hardened_clay:11*4,stained_hardened_clay:10*2;SOIL=stained_hardened_clay:10;FLOWER=red_flower:2,red_flower:7;SAND=stained_hardened_clay:6"}
   };
   /** Which wood and leaves belong to each tree. */
   private static final String[] TREES = {"", "LOG=log:1;LEAF=leaves:1*9,leaves:5*2", "LOG=log2:1;LEAF=stained_hardened_clay:6*3,wool:6*6,wool*2;FLOWER=carpet:6*3,carpet*1", "LEAF=leaves*4,leaves:2*3", "LOG=log:3;LEAF=leaves:3;BEAM=planks:3",
      "LOG=log:3;LEAF=leaves:3*6,leaves*3", "LOG=log:2;LEAF=leaves:2*8,leaves*2", "LOG=log2:1*3,log:1*1"};
   private static final String[] CAPS = {"CLOTH=stained_hardened_clay:14*5,wool:14*2;TRIM=wool;STRIPE=stained_hardened_clay:0", "CLOTH=stained_hardened_clay:12*3,stained_hardened_clay:4*1;TRIM=stained_hardened_clay:0;STRIPE=sandstone:2",
      "CLOTH=stained_glass:3*1,wool:9*4,stained_hardened_clay:3*2;TRIM=glowstone;STRIPE=glowstone", "CLOTH=stained_hardened_clay:14*5,stained_hardened_clay:1*2;TRIM=wool;STRIPE=stained_hardened_clay:0"};
   private static final String[] FLAGS = {"CLOTH=wool:11;STRIPE=wool:4", "CLOTH=wool:11;STRIPE=wool:4", "CLOTH=wool;STRIPE=wool:14", "CLOTH=wool:15;STRIPE=wool:14;THIRD=wool:4", "CLOTH=wool:11;STRIPE=wool;THIRD=wool:14", "CLOTH=wool;STRIPE=wool:14",
      "CLOTH=wool:11;STRIPE=wool:4", "CLOTH=wool:4;STRIPE=wool:13;THIRD=wool:14"};

   /** Parts the player changed; they stay when the form changes. */
   public final Map<Part, List<Share>> own = new EnumMap<>(Part.class);
   public int theme;
   public int seed = 1;
   public boolean random = true;

   /** Sets that look right together: walls, trim, roof, floor, beams, fence, cloth, stripe. */
   private static final String[][] SETS = {
      {"stonebrick*8,stonebrick:2*2,cobblestone*1", "stonebrick:3", "planks:1*5,planks:5*1", "planks:1", "log:1", "fence", "wool:11", "wool:4"},
      {"stonebrick*8,stonebrick:1*2,mossy_cobblestone*1", "cobblestone", "planks:5", "cobblestone", "log:1", "cobblestone_wall", "wool:13", "wool:12"},
      {"cobblestone*6,stone*2,mossy_cobblestone*1", "planks:1", "planks:1", "planks", "log", "fence", "wool:14", "wool"},
      {"planks*7,planks:2*2", "log", "planks:1", "planks:1", "log", "fence", "wool:13", "wool"},
      {"planks:2*8,planks*1", "log:2", "planks:5", "planks", "log:2", "fence", "wool:11", "wool"},
      {"planks:1*7,planks:5*2", "log:1", "planks:5", "planks", "log:1", "fence", "wool:14", "wool:4"},
      {"quartz_block*9,stained_hardened_clay:0*1", "quartz_block:2", "stained_hardened_clay:11", "quartz_block:1", "quartz_block:2", "nether_brick_fence", "wool:11", "wool"},
      {"quartz_block*8,snow*2", "quartz_block:1", "stained_hardened_clay:9", "stone", "quartz_block:2", "iron_bars", "wool:3", "wool"},
      {"sandstone:2*7,sandstone*3", "sandstone:1", "planks:4", "sandstone:2", "log2", "fence", "wool:1", "wool:4"},
      {"sandstone*6,stained_hardened_clay:0*2", "sandstone:2", "stained_hardened_clay:1*4,stained_hardened_clay:14*1", "planks", "planks:4", "fence", "wool:14", "wool:1"},
      {"brick_block*8,stained_hardened_clay:14*1", "quartz_block", "nether_brick", "planks:1", "planks:5", "nether_brick_fence", "wool:15", "wool"},
      {"brick_block*8,stained_hardened_clay*1", "stonebrick", "planks:5", "planks:1", "log:1", "iron_bars", "wool:12", "wool:4"},
      {"nether_brick*8,stained_hardened_clay:15*1", "quartz_block", "stained_hardened_clay:14", "nether_brick", "obsidian", "nether_brick_fence", "wool:15", "wool:14"},
      {"stained_hardened_clay:8*6,stone*2", "stained_hardened_clay:15", "stained_hardened_clay:7", "double_stone_slab:8", "iron_block", "iron_bars", "wool:4", "wool:15"},
      {"stained_hardened_clay:0*9,quartz_block*1", "log:1", "planks:5", "planks:1", "log:1", "fence", "wool:11", "wool"},
      {"stone*5,double_stone_slab:8*3", "stonebrick", "stained_hardened_clay:9", "stonebrick", "stonebrick:3", "cobblestone_wall", "wool:9", "wool"},
   };
   private static final Part[] SET_PARTS = {Part.WALL, Part.TRIM, Part.ROOF, Part.FLOOR, Part.BEAM, Part.FENCE, Part.CLOTH, Part.STRIPE};

   public static int sets() {
      return SETS.length;
   }

   /** Makes the parts wear one of the matched sets. */
   public void wear(int set, Iterable<Part> parts) {
      Map<Part, List<Share>> all = new EnumMap<>(Part.class);
      StringBuilder text = new StringBuilder();
      for (int i = 0; i < SET_PARTS.length; i++) text.append(SET_PARTS[i]).append('=').append(SETS[set][i]).append(';');
      read(all, text.toString());
      for (Part part : parts) if (all.containsKey(part)) own.put(part, all.get(part));
   }

   private static String[][] themes(AdvancedGenerators.GenType type) {
      return type.wild ? WILD : BUILT;
   }

   /** The materials a look comes with; the player's choice of another theme replaces them. */
   private static String ownLook(AdvancedGenerators.GenType type, int variant) {
      if (type == AdvancedGenerators.GenType.BRIDGE) return Bridges.materials(variant);
      return variant >= type.shapes ? Styles.materials(type.name(), variant - type.shapes) : "";
   }

   public String name(AdvancedGenerators.GenType type, int variant) {
      if (Math.floorMod(theme, themes(type).length) == 0 && !ownLook(type, variant).isEmpty()) return "Рідні";
      return themes(type)[Math.floorMod(theme, themes(type).length)][0];
   }

   private static void read(Map<Part, List<Share>> into, String text) {
      for (String line : text.split(";")) {
         if (line.isEmpty()) continue;
         List<Share> mix = new ArrayList<>();
         for (String item : line.substring(line.indexOf('=') + 1).split(",")) {
            int star = item.indexOf('*');
            BlockEntry block = BlockEntry.parse("minecraft:" + (star < 0 ? item : item.substring(0, star)));
            if (!block.isAir()) mix.add(new Share(block, star < 0 ? 1 : Integer.parseInt(item.substring(star + 1))));
         }
         into.put(Part.valueOf(line.substring(0, line.indexOf('='))), mix);
      }
   }

   /** The mixes for a form: theme, then what this kind of tree or flag needs, then the player's own choice. */
   public Map<Part, List<Share>> mixes(AdvancedGenerators.GenType type, int variant) {
      Map<Part, List<Share>> all = new EnumMap<>(Part.class);
      read(all, COMMON + BUILT[0][1]);
      String look = themes(type)[Math.floorMod(theme, themes(type).length)][1];
      String mine = ownLook(type, variant);
      // the conditions below are about shapes, so a table look counts as the shape it grew from
      int shape = variant >= type.shapes ? Styles.base(type.name(), variant - type.shapes) : variant;
      if (type == AdvancedGenerators.GenType.TREE) read(all, TREES[variant]);
      if (type == AdvancedGenerators.GenType.MUSHROOM) read(all, "WALL=quartz_block:2*1,wool*3;" + CAPS[variant]);
      if (type == AdvancedGenerators.GenType.PLANET) read(all, "WALL=stone*5,double_stone_slab:8*3;TRIM=stained_hardened_clay:9*1,stone*1;ROCK=stained_hardened_clay:9*2,cobblestone*2,stone*2;WATER=lapis_block*3,stained_hardened_clay:11*2,wool:11*2;GRASS=stained_hardened_clay:13*2,wool:13*2,stained_hardened_clay:5*1;"
         + "CLOTH=stained_hardened_clay:1*2,sandstone*1;STRIPE=stained_hardened_clay:0*2,sandstone:2*1;LAVA=stained_hardened_clay:14*1,wool:14*1,redstone_block*1;LIGHT=glowstone*3,gold_block*1,wool:4*1");
      if (type == AdvancedGenerators.GenType.ROCK && shape == 3) read(all, "GLASS=stained_glass:3*2,stained_glass:9*2,stained_glass:11*1");
      if (type == AdvancedGenerators.GenType.MAZE && shape == 1) read(all, "FLOWER=leaves:4;SAND=gravel*3,sand*1");
      read(all, look);
      if (Math.floorMod(theme, themes(type).length) == 0) read(all, mine);
      if (type == AdvancedGenerators.GenType.FLAG) read(all, FLAGS[variant]);
      all.putAll(own);
      return all;
   }

   public StudioDocument paint(FormSketch sketch, String name, AdvancedGenerators.GenType type, int variant) {
      Map<Part, List<Share>> mixes = mixes(type, variant);
      StudioDocument doc = new StudioDocument(name, sketch.w, sketch.h, sketch.l);
      for (int y = 0; y < sketch.h; y++) for (int z = 0; z < sketch.l; z++) for (int x = 0; x < sketch.w; x++) {
         Part part = sketch.part(x, y, z);
         if (part != Part.AIR) doc.setBlockRaw(x, y, z, shaped(pick(mixes.get(part), x, y, z), sketch.shape(x, y, z)));
      }
      return doc;
   }

   private BlockEntry pick(List<Share> mix, int x, int y, int z) {
      Share main = null;
      int sum = 0;
      for (Share share : mix) {
         sum += share.weight;
         if (main == null || share.weight > main.weight) main = share;
      }
      if (main == null) return BlockEntry.AIR;
      if (!random) return main.block;
      double at = FormSketch.hash(x, y, z, seed) * sum;
      for (Share share : mix) if ((at -= share.weight) < 0) return share.block;
      return main.block;
   }

   /** Stairs, slabs and lying logs of the same material; blocks without them stay whole. */
   private static BlockEntry shaped(BlockEntry b, int shape) {
      if (shape == 0) return b;
      if (shape >= FormSketch.LOG_X) return b.block == Blocks.log || b.block == Blocks.log2 ? new BlockEntry(b.block, b.meta & 3 | (shape == FormSketch.LOG_X ? 4 : 8)) : b;
      int wood = b.block == Blocks.planks ? Math.min(5, b.meta) : -1;
      if (shape <= 8) {
         net.minecraft.block.Block stairs = wood >= 0 ? new net.minecraft.block.Block[]{Blocks.oak_stairs, Blocks.spruce_stairs, Blocks.birch_stairs, Blocks.jungle_stairs, Blocks.acacia_stairs, Blocks.dark_oak_stairs}[wood]
            : b.block == Blocks.stonebrick ? Blocks.stone_brick_stairs : b.block == Blocks.cobblestone || b.block == Blocks.mossy_cobblestone || b.block == Blocks.stone || b.block == Blocks.double_stone_slab ? Blocks.stone_stairs
            : b.block == Blocks.brick_block ? Blocks.brick_stairs : b.block == Blocks.nether_brick ? Blocks.nether_brick_stairs : b.block == Blocks.quartz_block ? Blocks.quartz_stairs : b.block == Blocks.sandstone ? Blocks.sandstone_stairs : null;
         return stairs == null ? b : new BlockEntry(stairs, shape - 1);
      }
      int up = shape == FormSketch.TOP_SLAB ? 8 : 0;
      if (wood >= 0) return new BlockEntry(Blocks.wooden_slab, wood | up);
      int kind = b.block == Blocks.double_stone_slab || b.block == Blocks.stone ? 0 : b.block == Blocks.sandstone ? 1 : b.block == Blocks.cobblestone || b.block == Blocks.mossy_cobblestone ? 3 : b.block == Blocks.brick_block ? 4
         : b.block == Blocks.stonebrick ? 5 : b.block == Blocks.nether_brick ? 6 : b.block == Blocks.quartz_block ? 7 : -1;
      return kind < 0 ? b : new BlockEntry(Blocks.stone_slab, kind | up);
   }
}
