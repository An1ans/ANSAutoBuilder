package com.ans.aistudio.core;

import com.ans.aistudio.core.SchemeDoctor.Kind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraftforge.fluids.IFluidBlock;

/** Tells {@link SchemeDoctor} what blocks are, and mends what it finds. */
public final class SchemeFixes {
   /** No recipe and no way to pick them up: fine in creative, impossible on a survival server. */
   private static final List<Block> UNREACHABLE = Arrays.asList(Blocks.bedrock, Blocks.command_block, Blocks.mob_spawner, Blocks.end_portal_frame,
      Blocks.end_portal, Blocks.portal, Blocks.fire);

   private SchemeFixes() {
   }

   public static SchemeDoctor examine(StudioDocument doc) {
      int w = doc.getWidth(), h = doc.getHeight(), l = doc.getLength(), i = 0;
      int[] cells = new int[w * h * l];
      Map<BlockEntry, Integer> ids = new HashMap<>();
      List<Integer> flags = new ArrayList<>();
      flags.add(0);
      for (int y = 0; y < h; y++) for (int z = 0; z < l; z++) for (int x = 0; x < w; x++, i++) {
         BlockEntry entry = doc.getBlock(x, y, z);
         if (entry.isAir()) continue;
         Integer id = ids.get(entry);
         if (id == null) {
            ids.put(entry, id = flags.size());
            flags.add(flags(entry));
         }
         cells[i] = id;
      }
      int[] table = new int[flags.size()];
      for (int k = 0; k < table.length; k++) table[k] = flags.get(k);
      return new SchemeDoctor(w, h, l, cells, table);
   }

   private static int flags(BlockEntry entry) {
      Block b = entry.block;
      int f = 0;
      try {
         Material material = b.getMaterial();
         if (material.isLiquid()) {
            boolean still = entry.meta == 0 && (b instanceof BlockLiquid || b instanceof IFluidBlock);
            return SchemeDoctor.FLUID | (still ? SchemeDoctor.SOURCE : 0) | SchemeDoctor.light(b.getLightValue()) | SchemeDoctor.opacity(Math.max(1, b.getLightOpacity()));
         }
         if (b.isOpaqueCube()) f |= SchemeDoctor.FULL | SchemeDoctor.CUBE | SchemeDoctor.opacity(15);
         else {
            if (material != Material.leaves && material.isSolid()
               && (b.getRenderType() == 0 && b.renderAsNormalBlock() || entry.registryName.toLowerCase(java.util.Locale.ROOT).contains("glass") && b.getRenderType() != 18)) f |= SchemeDoctor.CUBE;
            f |= SchemeDoctor.opacity(b.getLightOpacity());
         }
         f |= SchemeDoctor.light(b.getLightValue());
         if (b instanceof BlockFalling) f |= SchemeDoctor.FALLS;
         if (b instanceof BlockDoor && entry.meta < 8) f |= SchemeDoctor.DOOR | ((entry.meta & 1) == 1 ? SchemeDoctor.DOOR_Z : 0);
         if (b.hasTileEntity(entry.meta)) f |= SchemeDoctor.TILE;
         if (UNREACHABLE.contains(b) || b != Blocks.piston_head && b != Blocks.piston_extension
            && Item.getItemFromBlock(b) == null && b.getItemDropped(entry.meta, new Random(0), 0) == null) f |= SchemeDoctor.ODD;
      } catch (RuntimeException | LinkageError broken) {
         // A mod's block that needs a world to answer: treated as something small that is simply there.
      }
      return f;
   }

   public static boolean fixable(Kind kind) {
      return kind != Kind.ISLAND;
   }

   /**
    * Mends one kind of trouble in place.
    * @param torches light with torches instead of lamps in the floor
    * @param fill put cobblestone in place of hidden blocks instead of taking them out
    * @return how many blocks changed
    */
   public static int fix(StudioDocument doc, SchemeDoctor doctor, Kind kind, boolean torches, boolean fill) {
      int[] cells = doctor.found.get(kind);
      if (cells == null || !fixable(kind)) return 0;
      if (kind == Kind.MARGIN) return doc.cropToContent() ? 1 : 0;
      if (kind == Kind.DARK) cells = doctor.lamps();
      int changed = 0;
      BlockEntry[] put = new BlockEntry[cells.length];
      for (int k = 0; k < cells.length; k++) {
         int x = doctor.x(cells[k]), y = doctor.y(cells[k]), z = doctor.z(cells[k]);
         BlockEntry now = doc.getBlock(x, y, z);
         switch (kind) {
            case DARK:
               boolean torch = torches && now.isAir();
               doc.setBlockRaw(x, torch ? y : y - 1, z, torch ? new BlockEntry(Blocks.torch, 5) : new BlockEntry(Blocks.glowstone, 0));
               changed++;
               continue;
            case HOLE: put[k] = usual(doc, x, y, z); break;
            case FLUID: put[k] = new BlockEntry(Blocks.glass, 0); break;
            case FALLING: put[k] = now.block == Blocks.sand ? now.meta == 1 ? new BlockEntry(Blocks.stained_hardened_clay, 1) : new BlockEntry(Blocks.sandstone, 0)
               : new BlockEntry(Blocks.cobblestone, 0); break;
            case ODD: put[k] = now.block.getMaterial().isSolid() ? usual(doc, x, y, z) : BlockEntry.AIR; break;
            case HIDDEN: put[k] = fill ? new BlockEntry(Blocks.cobblestone, 0) : BlockEntry.AIR; break;
            default: put[k] = BlockEntry.AIR;
         }
      }
      // Written afterwards, so that a filled cell does not decide what its neighbour becomes.
      if (kind != Kind.DARK) for (int k = 0; k < cells.length; k++) {
         int x = doctor.x(cells[k]), y = doctor.y(cells[k]), z = doctor.z(cells[k]);
         if (put[k].equals(doc.getBlock(x, y, z))) continue;
         doc.setBlockRaw(x, y, z, put[k]);
         changed++;
      }
      return changed;
   }

   /** The most common plain full block around a cell. */
   private static BlockEntry usual(StudioDocument doc, int x, int y, int z) {
      Map<BlockEntry, Integer> seen = new HashMap<>();
      BlockEntry best = new BlockEntry(Blocks.stone, 0);
      int most = 0;
      for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) for (int dx = -1; dx <= 1; dx++) {
         BlockEntry e = doc.getBlock(x + dx, y + dy, z + dz);
         int f = flags(e);
         if ((f & SchemeDoctor.CUBE) == 0 || (f & (SchemeDoctor.ODD | SchemeDoctor.TILE | SchemeDoctor.FALLS)) != 0) continue;
         int n = (seen.containsKey(e) ? seen.get(e) : 0) + (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == 1 ? 3 : 1);
         seen.put(e, n);
         if (n > most) {
            most = n;
            best = e;
         }
      }
      return best;
   }
}
