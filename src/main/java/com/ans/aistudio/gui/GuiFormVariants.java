package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.AdvancedGenerators;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** Every variant of a form with its picture: click the one you want. */
final class GuiFormVariants extends GuiScreen {
   private static final int CELL_W = 104, CELL_H = 82, PIC_W = 192, PIC_H = 128;
   private final GuiScreen parent;
   private final AdvancedGenerators.Params params = new AdvancedGenerators.Params();
   private final IntConsumer chosen;
   private final int now;
   private final ResourceLocation[] pictures;
   private int x, y, cols, rows, scroll;

   GuiFormVariants(GuiScreen parent, AdvancedGenerators.Params from, IntConsumer chosen) {
      this.parent = parent;
      this.chosen = chosen;
      this.now = from.variant;
      params.choose(from.type);
      params.seed = from.seed;
      params.customText = from.customText;
      params.palette.theme = from.palette.theme;
      pictures = new ResourceLocation[from.type.variants.length];
   }

   @Override
   public void initGui() {
      cols = Math.max(1, (width - 20) / CELL_W);
      rows = Math.max(1, (height - 44) / CELL_H);
      x = (width - cols * CELL_W) / 2;
      y = 28;
      scroll = Math.max(0, now / cols - rows + 1);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      Gui.drawRect(0, 0, width, height, UiTheme.BG_BACKDROP);
      drawCenteredString(fontRendererObj, params.type.label + ": вибери вигляд    Esc — назад", width / 2, 12, UiTheme.TEXT_PRIMARY);
      boolean built = false;
      for (int i = scroll * cols; i < pictures.length && i < (scroll + rows) * cols; i++) {
         int cx = x + i % cols * CELL_W, cy = y + (i / cols - scroll) * CELL_H;
         boolean over = mx >= cx && mx < cx + CELL_W - 4 && my >= cy && my < cy + CELL_H - 4;
         Gui.drawRect(cx, cy, cx + CELL_W - 4, cy + CELL_H - 4, over || i == now ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
         if (i == now) Gui.drawRect(cx, cy + CELL_H - 6, cx + CELL_W - 4, cy + CELL_H - 4, UiTheme.ACCENT_AMBER);
         // one new picture a frame keeps the menu responsive
         if (pictures[i] == null && !built) {
            params.vary(i);
            pictures[i] = mc.getTextureManager().getDynamicTextureLocation("ans_form", new DynamicTexture(picture(AdvancedGenerators.generate(params))));
            built = true;
         }
         if (pictures[i] != null) {
            mc.getTextureManager().bindTexture(pictures[i]);
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glEnable(GL11.GL_BLEND);
            func_146110_a(cx + 2, cy + 2, 0, 0, PIC_W / 2, PIC_H / 2, PIC_W / 2, PIC_H / 2);
         }
         String name = fontRendererObj.trimStringToWidth(params.type.variants[i], CELL_W - 8);
         fontRendererObj.drawString(name, cx + (CELL_W - 4 - fontRendererObj.getStringWidth(name)) / 2, cy + CELL_H - 15, UiTheme.TEXT_PRIMARY);
      }
      int all = (pictures.length + cols - 1) / cols;
      if (all > rows) {
         int track = rows * CELL_H, bar = Math.max(12, track * rows / all), top = y + (track - bar) * scroll / (all - rows);
         Gui.drawRect(x + cols * CELL_W, top, x + cols * CELL_W + 2, top + bar, UiTheme.BORDER_PIP);
      }
   }

   /** A small isometric drawing in the colours the blocks have on a map. */
   static BufferedImage picture(StudioDocument doc) {
      int w = doc.getWidth(), h = doc.getHeight(), l = doc.getLength();
      double unit = Math.min(PIC_W / ((w + l) * 0.87), PIC_H / (h + (w + l) * 0.5));
      BufferedImage image = new BufferedImage(PIC_W, PIC_H, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = image.createGraphics();
      double ox = PIC_W / 2.0 + (l - w) * 0.435 * unit, oy = (PIC_H - (h + (w + l) * 0.5) * unit) / 2 + h * unit;
      for (int by = 0; by < h; by++) for (int bz = 0; bz < l; bz++) for (int bx = 0; bx < w; bx++) {
         BlockEntry block = doc.getBlock(bx, by, bz);
         if (block.isAir()) continue;
         boolean top = by + 1 >= h || doc.getBlock(bx, by + 1, bz).isAir(), front = bz + 1 >= l || doc.getBlock(bx, by, bz + 1).isAir(),
            side = bx + 1 >= w || doc.getBlock(bx + 1, by, bz).isAir();
         if (!top && !front && !side) continue;
         int rgb = block.block.getMapColor(block.meta).colorValue;
         Color colour = new Color(rgb == 0 ? 0x808080 : rgb);
         double px = ox + (bx - bz) * 0.87 * unit, py = oy + (bx + bz) * 0.5 * unit - by * unit;
         if (top) face(g, colour, px, py - unit, px + 0.87 * unit, py - 0.5 * unit, px, py, px - 0.87 * unit, py - 0.5 * unit);
         if (front) face(g, shade(colour, 0.78F), px - 0.87 * unit, py - 0.5 * unit, px, py, px, py + unit, px - 0.87 * unit, py + 0.5 * unit);
         if (side) face(g, shade(colour, 0.6F), px, py, px + 0.87 * unit, py - 0.5 * unit, px + 0.87 * unit, py + 0.5 * unit, px, py + unit);
      }
      g.dispose();
      return image;
   }

   private static Color shade(Color c, float by) {
      return new Color((int)(c.getRed() * by), (int)(c.getGreen() * by), (int)(c.getBlue() * by));
   }

   private static void face(Graphics2D g, Color colour, double... p) {
      Polygon shape = new Polygon();
      for (int i = 0; i < p.length; i += 2) shape.addPoint((int)Math.round(p[i]), (int)Math.round(p[i + 1]));
      g.setColor(colour);
      g.fillPolygon(shape);
      g.drawPolygon(shape);
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      if (button != 0 || mx < x || my < y || mx >= x + cols * CELL_W || (my - y) / CELL_H >= rows) return;
      int i = (scroll + (my - y) / CELL_H) * cols + (mx - x) / CELL_W;
      if (i >= pictures.length) return;
      chosen.accept(i);
      mc.displayGuiScreen(parent);
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scroll = Math.max(0, Math.min((pictures.length + cols - 1) / cols - rows, scroll + (wheel > 0 ? -1 : 1)));
   }

   @Override
   protected void keyTyped(char c, int code) {
      if (code == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
   }

   @Override
   public void onGuiClosed() {
      for (int i = 0; i < pictures.length; i++) {
         if (pictures[i] != null) mc.getTextureManager().deleteTexture(pictures[i]);
         pictures[i] = null;
      }
   }
}
