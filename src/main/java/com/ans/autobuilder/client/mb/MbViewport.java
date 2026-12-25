package com.ans.autobuilder.client.mb;

import java.util.Collections;
import java.util.Set;
import java.util.ArrayList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

/** Orbit view of an MbModel inside a GUI rectangle. Orthographic, so picking is a plain parallel ray. */
@SideOnly(Side.CLIENT)
public final class MbViewport {
   /**
    * Blocks are drawn this far from the origin. GregTech moves each face outwards by one floating point step, which at
    * coordinate 0 gives a negative denormal instead of rounding away, and some renderers then lose the whole outer side.
    */
   private static final int ORIGIN = 16;

   private int x, y, w, h;
   private MbModel model;
   private IBlockAccess world;
   private int[] size = new int[3];
   private int layer = -1;
   private boolean showSlots;

   private float yaw, pitch;
   /** GUI pixels per block. */
   private double zoom = 16, panX, panY;
   private boolean needsFit = true;

   private int list;
   private boolean dirty = true;

   private int button = -1;
   private int lastX, lastY, downX, downY;
   private boolean moved;
   private MbModel.Cell hovered, clicked;

   private Set<Long> bad = Collections.emptySet();

   /** Slots outlined red: a forbidden or surplus module. */
   public void setBad(Set<Long> keys) {
      bad = keys;
   }

   public MbViewport() {
      resetCamera();
   }

   public void setBounds(int x, int y, int w, int h) {
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
   }

   /** Call again after changing the model in place: it rebuilds the geometry. */
   public void setModel(MbModel model, IBlockAccess world) {
      int[] next = model == null ? new int[3] : model.size();
      boolean sameSize = this.model != null && next[0] == size[0] && next[1] == size[1] && next[2] == size[2];
      this.model = model;
      this.world = world;
      this.size = next;
      this.hovered = this.clicked = null;
      this.dirty = true;
      if (!sameSize) {
         resetCamera();
      }
   }

   public void setLayer(int y) {
      if (layer != y) {
         layer = y;
         dirty = true;
         hovered = clicked = null;
      }
   }

   public int getLayer() {
      return layer;
   }

   public void setShowSlots(boolean show) {
      showSlots = show;
   }

   public void resetCamera() {
      int facing = model == null ? 2 : model.facing;
      // turn the controller front towards the viewer, then a bit sideways
      yaw = (facing == 3 ? 0 : facing == 4 ? 90 : facing == 5 ? -90 : 180) + 35;
      pitch = 28;
      panX = panY = 0;
      needsFit = true;
   }

   public void dispose() {
      if (list != 0) {
         GL11.glDeleteLists(list, 1);
         list = 0;
      }
      dirty = true;
   }

   public MbModel.Cell pick() {
      return hovered;
   }

   /** The cell hit by a left click without drag, once; null otherwise. */
   public MbModel.Cell takeClick() {
      MbModel.Cell c = clicked;
      clicked = null;
      return c;
   }

   private boolean inside(int mx, int my) {
      return mx >= x && my >= y && mx < x + w && my < y + h;
   }

   public boolean mouseClicked(int mx, int my, int button) {
      if (!inside(mx, my) || button < 0 || button > 1) {
         return false;
      }
      this.button = button;
      lastX = downX = mx;
      lastY = downY = my;
      moved = false;
      clicked = null;
      return true;
   }

   public void mouseDragged(int mx, int my) {
      if (button < 0) {
         return;
      }
      if (!moved) {
         if (Math.abs(mx - downX) + Math.abs(my - downY) <= 3) {
            return;
         }
         moved = true;
      }
      if (button == 0) {
         yaw += (mx - lastX) * 0.8F;
         pitch = Math.max(-90, Math.min(90, pitch + (my - lastY) * 0.8F));
      } else {
         panX += mx - lastX;
         panY += my - lastY;
      }
      lastX = mx;
      lastY = my;
   }

   public void mouseReleased() {
      if (button == 0 && !moved) {
         clicked = cellAt(downX, downY);
      }
      button = -1;
   }

   public void scroll(int wheel, int mx, int my) {
      if (wheel == 0 || !inside(mx, my)) {
         return;
      }
      double next = Math.max(1, Math.min(200, zoom * (wheel > 0 ? 1.15 : 1 / 1.15)));
      double f = next / zoom;
      // keep the point under the cursor in place
      double ox = mx - (x + w / 2.0), oy = my - (y + h / 2.0);
      panX = ox - (ox - panX) * f;
      panY = oy - (oy - panY) * f;
      zoom = next;
   }

   private double radius() {
      return Math.max(1, Math.sqrt(size[0] * size[0] + size[1] * size[1] + size[2] * size[2]) / 2);
   }

   public void draw(Minecraft mc, int mouseX, int mouseY) {
      if (model == null || w <= 0 || h <= 0) {
         hovered = null;
         return;
      }
      if (needsFit) {
         zoom = Math.min(w, h) * 0.95 / (2 * radius());
         needsFit = false;
      }
      hovered = inside(mouseX, mouseY) ? cellAt(mouseX, mouseY) : null;

      int f = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      GL11.glPushMatrix();
      try {
         GL11.glEnable(GL11.GL_SCISSOR_TEST);
         GL11.glScissor(x * f, mc.displayHeight - (y + h) * f, w * f, h * f);
         GL11.glDepthMask(true);
         GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
         GL11.glEnable(GL11.GL_DEPTH_TEST);
         GL11.glDepthFunc(GL11.GL_LEQUAL);
         GL11.glDisable(GL11.GL_LIGHTING);
         GL11.glDisable(GL11.GL_CULL_FACE); // some packs draw outer faces wound backwards; depth test orders them
         GL11.glEnable(GL11.GL_TEXTURE_2D);
         GL11.glEnable(GL11.GL_ALPHA_TEST);
         GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
         GL11.glEnable(GL11.GL_BLEND);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glColor4f(1, 1, 1, 1);
         OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glDisable(GL11.GL_TEXTURE_2D);
         OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);

         GL11.glTranslated(x + w / 2.0 + panX, y + h / 2.0 + panY, 0);
         // depth is scaled on its own to stay inside the GUI's +-1000 z range at any zoom
         GL11.glScaled(zoom, -zoom, Math.min(zoom, 900 / radius()));
         GL11.glRotatef(pitch, 1, 0, 0);
         GL11.glRotatef(yaw, 0, 1, 0);
         GL11.glTranslated(-size[0] / 2.0, -size[1] / 2.0, -size[2] / 2.0);

         mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         if (dirty) {
            compile();
         }
         if (world == null) {
            RenderHelper.enableStandardItemLighting();
            GL11.glEnable(GL11.GL_NORMALIZE);
         }
         GL11.glCallList(list);
         GL11.glDisable(GL11.GL_LIGHTING);

         GL11.glDisable(GL11.GL_TEXTURE_2D);
         GL11.glLineWidth(2);
         if (showSlots) {
            for (Long key : model.slots.keySet()) {
               MbModel.Cell c = model.cells.containsKey(key) ? model.cells.get(key) : emptySlot(key);
               if (visible(c)) {
                  if (bad.contains(key)) {
                     GL11.glColor4f(1, 0.15F, 0.15F, 1);
                  } else if (c.mteId >= 0) {
                     GL11.glColor4f(0.2F, 1, 0.3F, 1);
                  } else {
                     GL11.glColor4f(1, 0.85F, 0.1F, 1);
                  }
                  outline(c, 0.01);
               }
            }
         }
         if (hovered != null) {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glColor4f(1, 1, 1, 1);
            outline(hovered, 0.03);
         }
      } finally {
         // the GUI draws on top afterwards: leave no model depth behind
         GL11.glDepthMask(true);
         GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
      }
   }

   private boolean visible(MbModel.Cell c) {
      return layer < 0 || c.y == layer;
   }

   private void compile() {
      if (list == 0) {
         list = GL11.glGenLists(1);
      }
      GL11.glNewList(list, GL11.GL_COMPILE);
      try {
         if (world == null) {
            compileAsItems();
         } else {
            compileWorld();
         }
      } finally {
         GL11.glEndList();
      }
      dirty = false;
   }

   private void compileWorld() {
      Sliced access = new Sliced(world, layer);
      RenderBlocks render = new RenderBlocks(access);
      Tessellator t = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glTranslatef(-ORIGIN, -ORIGIN, -ORIGIN);
      try {
         for (int pass = 0; pass < 2; pass++) {
            ForgeHooksClient.setRenderPass(pass);
            t.startDrawingQuads();
            for (MbModel.Cell c : model.cells.values()) {
               if (!visible(c) || !c.block.canRenderInPass(pass) || enclosed(access, c)) {
                  continue;
               }
               try {
                  // casings and frames lose whole sides in the mod renderers of some packs, so these cubes are drawn here
                  if (!c.block.hasTileEntity(c.meta) && (gtCube(c.block) || c.block.isOpaqueCube() && c.block.getRenderType() == 0)) {
                     if (pass != 0 || plainCube(access, c)) continue;
                  }
                  render.renderBlockByRenderType(c.block, c.x + ORIGIN, c.y + ORIGIN, c.z + ORIGIN);
               } catch (Exception e) {
                  // a broken third party renderer only loses its own block
                  render = new RenderBlocks(access);
               }
            }
            t.draw();
         }
      } finally {
         GL11.glPopMatrix();
         ForgeHooksClient.setRenderPass(-1);
      }
   }

   /** GregTech casings (GT++ ones extend them) and frame boxes, told apart by class so no new dependency is needed. */
   private static boolean gtCube(Block block) {
      for (Class<?> k = block.getClass(); k != null; k = k.getSuperclass()) {
         if (k.getName().equals("gregtech.common.blocks.BlockFrameBox") || k.getName().startsWith("gregtech.common.blocks.BlockCasings")) return true;
      }
      return false;
   }

   /** A frame box icon is grey: the material colours it. */
   private static int tint(MbModel.Cell c) {
      if (c.block.getClass().getName().endsWith(".BlockFrameBox") && c.meta >= 0 && c.meta < gregtech.api.GregTechAPI.sGeneratedMaterials.length
            && gregtech.api.GregTechAPI.sGeneratedMaterials[c.meta] != null) {
         short[] rgba = gregtech.api.GregTechAPI.sGeneratedMaterials[c.meta].mRGBa;
         return rgba[0] << 16 | rgba[1] << 8 | rgba[2];
      }
      return c.block.getRenderColor(c.meta);
   }

   /** The six faces of a full cube with its item textures. False when the block has none to give. */
   private static boolean plainCube(IBlockAccess access, MbModel.Cell c) {
      net.minecraft.util.IIcon[] icons = new net.minecraft.util.IIcon[6];
      for (int side = 0; side < 6; side++) {
         icons[side] = c.block.getIcon(side, c.meta);
         if (icons[side] == null) return false;
      }
      Tessellator t = Tessellator.instance;
      int x = c.x + ORIGIN, y = c.y + ORIGIN, z = c.z + ORIGIN, rgb = tint(c);
      t.setBrightness(0xF000F0);
      for (int side = 0; side < 6; side++) {
         ForgeDirection d = ForgeDirection.VALID_DIRECTIONS[side];
         if (access.getBlock(x + d.offsetX, y + d.offsetY, z + d.offsetZ).isOpaqueCube()) continue;
         float shade = side == 0 ? 0.5F : side == 1 ? 1.0F : side < 4 ? 0.8F : 0.6F;
         t.setColorOpaque_F((rgb >> 16 & 255) / 255F * shade, (rgb >> 8 & 255) / 255F * shade, (rgb & 255) / 255F * shade);
         net.minecraft.util.IIcon icon = icons[side];
         for (int i = 0; i < 4; i++) {
            // corners of the face, as texture coordinates: left top, left bottom, right bottom, right top
            int u = i < 2 ? 0 : 1, v = i == 1 || i == 2 ? 1 : 0;
            double px = side == 4 ? 0 : side == 5 ? 1 : side == 2 ? 1 - u : u;
            double py = side == 0 ? 0 : side == 1 ? 1 : 1 - v;
            double pz = side == 2 ? 0 : side == 3 ? 1 : side == 4 ? u : side == 5 ? 1 - u : v;
            t.addVertexWithUV(x + px, y + py, z + pz, icon.getInterpolatedU(u * 16), icon.getInterpolatedV(v * 16));
         }
      }
      return true;
   }

   private void compileAsItems() {
      RenderBlocks render = new RenderBlocks();
      for (MbModel.Cell c : model.cells.values()) {
         if (!visible(c) || enclosedInModel(c)) {
            continue;
         }
         GL11.glPushMatrix();
         GL11.glTranslatef(c.x + 0.5F, c.y + 0.5F, c.z + 0.5F);
         // renderBlockAsItem turns cubes by 90 degrees; turn them back
         GL11.glRotatef(-90, 0, 1, 0);
         try {
            render.renderBlockAsItem(c.block, c.meta, 1);
         } catch (Exception e) {
            render = new RenderBlocks();
         }
         GL11.glPopMatrix();
      }
   }

   private static boolean enclosed(IBlockAccess a, MbModel.Cell c) {
      if (!c.block.isOpaqueCube()) {
         return false;
      }
      for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
         if (!a.getBlock(c.x + d.offsetX + ORIGIN, c.y + d.offsetY + ORIGIN, c.z + d.offsetZ + ORIGIN).isOpaqueCube()) {
            return false;
         }
      }
      return true;
   }

   private boolean enclosedInModel(MbModel.Cell c) {
      if (layer >= 0 || !c.block.isOpaqueCube()) {
         return false;
      }
      for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
         MbModel.Cell n = model.get(c.x + d.offsetX, c.y + d.offsetY, c.z + d.offsetZ);
         if (n == null || !n.block.isOpaqueCube()) {
            return false;
         }
      }
      return true;
   }

   /** Nearest visible unit cube on the view ray through a GUI point, with the same transform as draw(). */
   private MbModel.Cell cellAt(int mx, int my) {
      if (model == null) {
         return null;
      }
      double sy = Math.sin(Math.toRadians(yaw)), cy = Math.cos(Math.toRadians(yaw));
      double sp = Math.sin(Math.toRadians(pitch)), cp = Math.cos(Math.toRadians(pitch));
      double vx = (mx - (x + w / 2.0) - panX) / zoom;
      double vy = -(my - (y + h / 2.0) - panY) / zoom;
      double vz = 4 * radius();
      // inverse pitch, then inverse yaw
      double ry = vy * cp + vz * sp, rz = -vy * sp + vz * cp;
      double[] o = {vx * cy - rz * sy + size[0] / 2.0, ry + size[1] / 2.0, vx * sy + rz * cy + size[2] / 2.0};
      double[] dir = {cp * sy, -sp, -cp * cy};

      MbModel.Cell best = null;
      double bestT = Double.MAX_VALUE;
      List<MbModel.Cell> targets = new ArrayList<MbModel.Cell>(model.cells.values());
      if (showSlots) {
         for (Long key : model.slots.keySet()) {
            if (!model.cells.containsKey(key)) {
               targets.add(emptySlot(key));
            }
         }
      }
      for (MbModel.Cell c : targets) {
         if (!visible(c)) {
            continue;
         }
         double near = -Double.MAX_VALUE, far = Double.MAX_VALUE;
         for (int i = 0; i < 3 && near <= far; i++) {
            int lo = i == 0 ? c.x : i == 1 ? c.y : c.z;
            if (Math.abs(dir[i]) < 1e-9) {
               if (o[i] < lo || o[i] >= lo + 1) {
                  far = -Double.MAX_VALUE;
               }
            } else {
               double a = (lo - o[i]) / dir[i], b = (lo + 1 - o[i]) / dir[i];
               near = Math.max(near, Math.min(a, b));
               far = Math.min(far, Math.max(a, b));
            }
         }
         if (near <= far && near < bestT) {
            bestT = near;
            best = c;
         }
      }
      return best;
   }

   /** A module position where nothing stands yet (GregTech leaves some hatch spots empty). */
   private static MbModel.Cell emptySlot(long key) {
      return new MbModel.Cell((int)(key >> 40 & 0xFFFFF), (int)(key >> 20 & 0xFFFFF), (int)(key & 0xFFFFF), Blocks.air, 0, -1);
   }

   private static void outline(MbModel.Cell c, double grow) {
      double[] xs = {c.x - grow, c.x + 1 + grow}, ys = {c.y - grow, c.y + 1 + grow}, zs = {c.z - grow, c.z + 1 + grow};
      GL11.glBegin(GL11.GL_LINES);
      for (int a = 0; a < 2; a++) {
         for (int b = 0; b < 2; b++) {
            GL11.glVertex3d(xs[0], ys[a], zs[b]);
            GL11.glVertex3d(xs[1], ys[a], zs[b]);
            GL11.glVertex3d(xs[a], ys[0], zs[b]);
            GL11.glVertex3d(xs[a], ys[1], zs[b]);
            GL11.glVertex3d(xs[a], ys[b], zs[0]);
            GL11.glVertex3d(xs[a], ys[b], zs[1]);
         }
      }
      GL11.glEnd();
   }

   /** The model moved to ORIGIN: full brightness, and air outside the shown layer so the cut faces are drawn. */
   @SideOnly(Side.CLIENT)
   private static final class Sliced implements IBlockAccess {
      private final IBlockAccess in;
      private final int layer;

      Sliced(IBlockAccess in, int layer) {
         this.in = in;
         this.layer = layer;
      }

      private boolean hidden(int y) {
         return layer >= 0 && y - ORIGIN != layer;
      }

      public Block getBlock(int x, int y, int z) {
         return hidden(y) ? Blocks.air : in.getBlock(x - ORIGIN, y - ORIGIN, z - ORIGIN);
      }

      public TileEntity getTileEntity(int x, int y, int z) {
         return hidden(y) ? null : in.getTileEntity(x - ORIGIN, y - ORIGIN, z - ORIGIN);
      }

      public int getBlockMetadata(int x, int y, int z) {
         return hidden(y) ? 0 : in.getBlockMetadata(x - ORIGIN, y - ORIGIN, z - ORIGIN);
      }

      public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min) {
         return 0xF000F0;
      }

      public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
         return 0;
      }

      public boolean isAirBlock(int x, int y, int z) {
         return getBlock(x, y, z).isAir(this, x, y, z);
      }

      public BiomeGenBase getBiomeGenForCoords(int x, int z) {
         return BiomeGenBase.plains;
      }

      public int getHeight() {
         return 256;
      }

      public boolean extendedLevelsInChunkCache() {
         return false;
      }

      public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean def) {
         return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
      }
   }
}
