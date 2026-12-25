package com.ans.autobuilder.client;

import com.ans.autobuilder.config.ModConfig;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/** Where a new hologram appears: right in front of the player, at foot level, never over them. */
public final class WorldPlacement {
   /** The player looks at the middle, or stands at the right or left corner of the front side. */
   public static final int CENTER = 0, RIGHT = 1, LEFT = 2;
   private static final double HALF_BODY = 0.3;

   private WorldPlacement() {
   }

   /** 0 south (+z), 1 west (-x), 2 north (-z), 3 east (+x). */
   public static int facing(float yaw) {
      return Math.floorMod((int)Math.floor(yaw / 90.0 + 0.5), 4);
   }

   /** @return x and z of the lowest corner of a w × l area */
   public static int[] origin(int mode, int facing, double x, double z, int w, int l) {
      boolean alongX = facing == 0 || facing == 2;
      double side = alongX ? x : z;
      int size = alongX ? w : l, at;
      if (mode == CENTER) at = (int)Math.round(side - size * 0.5);
      // Looking south or west, the right hand points to lower coordinates.
      else at = (int)Math.floor(side) - (mode == RIGHT == facing < 2 ? 0 : size - 1);
      switch (facing) {
         case 0: return new int[]{at, (int)Math.ceil(z + HALF_BODY)};
         case 1: return new int[]{(int)Math.floor(x - HALF_BODY) - w, at};
         case 2: return new int[]{at, (int)Math.floor(z - HALF_BODY) - l};
         default: return new int[]{(int)Math.ceil(x + HALF_BODY), at};
      }
   }

   /** @return x, y, z for something of this size in front of the local player */
   public static int[] atPlayer(int w, int l) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      int[] at = origin(ModConfig.placementCorner, facing(player.rotationYaw), player.posX, player.posZ, w, l);
      return new int[]{at[0], (int)Math.floor(player.boundingBox.minY + 0.01), at[1]};
   }

   public static void moveToPlayer(SchematicWorld world) {
      if (world == null || Minecraft.getMinecraft().thePlayer == null) return;
      int[] at = atPlayer(world.getWidth(), world.getLength());
      world.position.set(at[0], at[1], at[2]);
   }
}
