package com.ans.aistudio.core;

import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

/** Decides which blocks are for building and which are machines, plants, ores and technical leftovers. */
public final class BuildingBlocks {
   /** Their blocks keep the shape or the pattern in a tile entity and are still plain building blocks. */
   private static final Pattern SHAPED_MODS = Pattern.compile("(?i)(architecturecraft|chisel|carpentersblocks):.*");
   private static final Pattern NEVER = Pattern.compile(
      "piston|tnt|farmland|monster_egg|infested|spawner|command_block|commandblock|sapling|crop|flower|tallgrass|vine|redstone_torch|pressure|button|lever|rail(?!ing)|tripwire|fluid|liquid|blockbush|dummy|fake|technical|placeholder|bedrock|blockores|generatedores|blockhint|dimensiondisplay|portal|(fire|flame)\\b");
   private static final Pattern ORE = Pattern.compile("[:_.]ores?($|[_.\\dA-Z])|Ores?($|[_.\\dA-Z])");
   private static final Pattern SHAPE = Pattern.compile(
      "stair|slab|fence|wall|pane|door|ladder|carpet|torch|lantern|lamp|glass|leaves|roof|pillar|column|beam|railing|grate|shutter|bars");
   private static final Pattern SHAPE_CLASS = Pattern.compile("blockstairs|blockslab|blockhalfslab|blockfence|blockwall|blockpane|blockdoor|blocktrapdoor");

   private BuildingBlocks() {
   }

   /** @param classes simple names of the block's class and its parents, in lower case
    *  @param full the block fills its whole cell
    *  @param tile the block has a tile entity, so it most likely does something */
   static boolean allowed(String id, String classes, boolean full, boolean tile) {
      if (SHAPED_MODS.matcher(id).matches()) return true;
      String words = id.substring(id.indexOf(':') + 1).toLowerCase(Locale.ROOT) + " " + classes;
      if (NEVER.matcher(words).find() || ORE.matcher(id).find()) return false;
      if (SHAPE_CLASS.matcher(classes).find()) return true;
      return !tile && (full || SHAPE.matcher(words).find());
   }

   public static boolean allowed(Block block, int meta, String displayName) {
      if (block == null || block == Blocks.air || displayName.startsWith("tile.") || displayName.endsWith(".name")) return false;
      StringBuilder classes = new StringBuilder();
      for (Class<?> c = block.getClass(); c != Block.class && c != null; c = c.getSuperclass()) classes.append(c.getSimpleName()).append(' ');
      String id = String.valueOf(Block.blockRegistry.getNameForObject(block));
      try {
         block.setBlockBoundsForItemRender();
         boolean full = block.isOpaqueCube() || block.renderAsNormalBlock() || block.getRenderType() != 1
            && block.getBlockBoundsMaxX() - block.getBlockBoundsMinX() > 0.99 && block.getBlockBoundsMaxY() - block.getBlockBoundsMinY() > 0.99
            && block.getBlockBoundsMaxZ() - block.getBlockBoundsMinZ() > 0.99;
         return allowed(id, classes.toString().toLowerCase(Locale.ROOT), full, block.hasTileEntity(meta)) && (hasIcon(block, meta) || SHAPED_MODS.matcher(id).matches());
      } catch (RuntimeException | LinkageError broken) {
         return false;
      }
   }

   private static boolean hasIcon(Block block, int meta) {
      for (int side = 0; side < 6; side++) {
         IIcon icon = block.getIcon(side, meta);
         if (icon != null && !"missingno".equals(icon.getIconName())) return true;
      }
      return false;
   }
}
