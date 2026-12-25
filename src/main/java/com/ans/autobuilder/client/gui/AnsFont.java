package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * The mod's own typeface (Fira Sans Condensed), drawn pixel to pixel at the size the screen really needs.
 * Colour codes follow the theme. Signs the typeface lacks, and any failure, fall back to the game's font.
 */
@SideOnly(Side.CLIENT)
public final class AnsFont extends FontRenderer {
   private static final float SIZE = 9.5F, BASELINE = 7.5F;
   private static final int UNKNOWN = -1, MISSING = -2;
   private static AnsFont instance;
   private static boolean failed;
   private static int cachedW, cachedH, cachedScale = -1, factor = 1;

   private final FontRenderer vanilla;
   private final Font[] fonts = new Font[2];
   private final float[][] advances = new float[2][65536];
   private final Map<Integer, Atlas> atlases = new HashMap<Integer, Atlas>();
   private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
   private final StringBuilder missing = new StringBuilder();
   private float[] missingX = new float[16];

   private static final class Atlas {
      int texture, side, cell, columns, pad, ascent;
      float size;
      final int[] index = new int[65536];
   }

   private AnsFont(Minecraft mc) throws Exception {
      super(mc.gameSettings, new ResourceLocation("textures/font/ascii.png"), mc.renderEngine, false);
      vanilla = mc.fontRenderer;
      String[] files = {"regular", "bold"};
      for (int i = 0; i < 2; i++) {
         InputStream in = AnsFont.class.getResourceAsStream("/assets/ansautobuilder/fonts/fira-condensed-" + files[i] + ".ttf");
         try {
            fonts[i] = Font.createFont(Font.TRUETYPE_FONT, in);
         } finally {
            if (in != null) in.close();
         }
         Arrays.fill(advances[i], UNKNOWN);
      }
   }

   /** The font to draw with; at GUI scale 1 letters would be under ten pixels, where the game's own font reads better. */
   public static FontRenderer get() {
      Minecraft mc = Minecraft.getMinecraft();
      if (failed || scale(mc) < 2) return mc.fontRenderer;
      if (instance == null) {
         try {
            instance = new AnsFont(mc);
         } catch (Throwable t) {
            failed = true;
            FMLLog.warning("[ANS] Own font is unavailable, using the game's: %s", t);
            return mc.fontRenderer;
         }
      }
      return instance;
   }

   /** Called before a screen of this mod lays itself out, so that its text is measured and drawn with our font. */
   public static void install(GuiScreen screen) {
      try {
         ReflectionHelper.setPrivateValue(GuiScreen.class, screen, get(), "fontRendererObj", "field_146289_q");
      } catch (Throwable t) {
         failed = true;
      }
   }

   static int scale(Minecraft mc) {
      if (cachedW != mc.displayWidth || cachedH != mc.displayHeight || cachedScale != mc.gameSettings.guiScale) {
         cachedW = mc.displayWidth;
         cachedH = mc.displayHeight;
         cachedScale = mc.gameSettings.guiScale;
         factor = new ScaledResolution(mc, cachedW, cachedH).getScaleFactor();
      }
      return factor;
   }

   private Atlas atlas(int px, boolean bold) {
      int key = px * 2 + (bold ? 1 : 0);
      Atlas a = atlases.get(key);
      if (a != null) return a;
      a = new Atlas();
      Font font = fonts[bold ? 1 : 0].deriveFont((float)px);
      StringBuilder chars = new StringBuilder();
      for (char c = 33; c < 0x2300; c++) {
         if (font.canDisplay(c)) chars.append(c);
      }
      a.size = px;
      a.pad = Math.max(2, px / 5);
      a.ascent = px + a.pad;
      a.cell = (int)Math.ceil(px * 1.5F) + 2 * a.pad;
      int side = 256;
      while ((side / a.cell) * (side / a.cell) < chars.length()) side *= 2;
      a.side = side;
      a.columns = side / a.cell;
      BufferedImage image = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = image.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      g.setFont(font);
      g.setColor(Color.WHITE);
      for (int i = 0; i < chars.length(); i++) {
         a.index[chars.charAt(i)] = i + 1;
         g.drawString(chars.substring(i, i + 1), i % a.columns * a.cell + a.pad, i / a.columns * a.cell + a.ascent);
      }
      g.dispose();
      a.texture = new DynamicTexture(image).getGlTextureId();
      atlases.put(key, a);
      return a;
   }

   private float advance(char c, boolean bold) {
      float[] table = advances[bold ? 1 : 0];
      float w = table[c];
      if (w == UNKNOWN) {
         Font font = fonts[bold ? 1 : 0];
         w = c != 32 && c >= 0x2300 || !font.canDisplay(c) ? MISSING
               : (float)font.deriveFont(100F).getStringBounds(String.valueOf(c), new FontRenderContext(null, true, true)).getWidth() * SIZE / 100F;
         table[c] = w;
      }
      return w == MISSING ? vanilla.getCharWidth(c) : w;
   }

   private boolean lacks(char c, boolean bold) {
      advance(c, bold);
      return advances[bold ? 1 : 0][c] == MISSING;
   }

   /** Theme colour of a formatting code 0-f. */
   private static int code(int i) {
      switch (i) {
         case 0: return UiTheme.BG_INPUT;
         case 1: case 3: case 9: case 11: return DarkPurpleStyle.INFO;
         case 2: case 10: return UiTheme.ACCENT_GREEN;
         case 4: case 12: return UiTheme.ACCENT_RED;
         case 5: case 13: return UiTheme.ACCENT_CYAN;
         case 6: return DarkPurpleStyle.ORANGE;
         case 14: return UiTheme.ACCENT_AMBER;
         case 7: return UiTheme.TEXT_MUTED;
         case 8: return UiTheme.TEXT_DIM;
         default: return UiTheme.TEXT_PRIMARY;
      }
   }

   private float render(String text, float x, float y, int color, boolean shadow) {
      if ((color & 0xFC000000) == 0) color |= 0xFF000000;
      matrix.clear();
      GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, matrix);
      float sx = Math.abs(matrix.get(0)), sf = scale(Minecraft.getMinecraft());
      if (sx < 0.05F) sx = 1;
      float s = sx * sf, ox = matrix.get(12) * sf, oy = matrix.get(13) * sf;
      int px = Math.max(8, Math.min(64, Math.round(SIZE * s)));
      boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glEnable(GL11.GL_TEXTURE_2D);
      GL11.glColor4f(1, 1, 1, 1);
      float baseline = (Math.round(oy + (y + BASELINE) * s) - oy) / s;
      float end = x;
      for (int pass = shadow ? 0 : 1; pass < 2; pass++) {
         float drop = pass == 0 ? Math.max(1, Math.round(s / 2)) / s : 0;
         end = pass(text, x, baseline + drop, drop, color, pass == 0, px, s, ox, y);
      }
      if (!blend) GL11.glDisable(GL11.GL_BLEND);
      return end;
   }

   private float pass(String text, float x, float baseline, float drop, int base, boolean dark, int px, float s, float ox, float y) {
      int color = dark ? base >>> 25 << 24 : base;
      boolean bold = false, under = false, strike = false;
      Atlas a = null;
      Tessellator t = Tessellator.instance;
      missing.setLength(0);
      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == '\u00a7' && i + 1 < text.length()) {
            int f = "0123456789abcdefklmnor".indexOf(Character.toLowerCase(text.charAt(++i)));
            if (f < 0) continue;
            if (f < 16 || f == 21) {
               if (!dark) color = f == 21 ? base : code(f) & 0xFFFFFF | base & 0xFF000000;
               bold = under = strike = false;
            } else if (f == 17) bold = true;
            else if (f == 18) strike = true;
            else if (f == 19) under = true;
            if (bold != (a != null && a == atlases.get(px * 2 + 1)) && a != null) {
               t.draw();
               a = null;
            }
            continue;
         }
         float w = advance(c, bold);
         if (lacks(c, bold)) {
            if (!dark) {
               if (missing.length() == missingX.length) missingX = Arrays.copyOf(missingX, missingX.length * 2);
               missingX[missing.length()] = x;
               missing.append(c);
            }
         } else if (c != 32 && c != 160) {
            if (a == null) {
               a = atlas(px, bold);
               GL11.glBindTexture(GL11.GL_TEXTURE_2D, a.texture);
               t.startDrawingQuads();
            }
            int at = a.index[c] - 1;
            if (at >= 0) {
               float left = (Math.round(ox + (x + drop) * s) - a.pad - ox) / s, top = baseline - a.ascent / s, size = a.cell / s;
               double u = (double)(at % a.columns * a.cell) / a.side, v = (double)(at / a.columns * a.cell) / a.side, d = (double)a.cell / a.side;
               t.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);
               t.addVertexWithUV(left, top + size, 0, u, v + d);
               t.addVertexWithUV(left + size, top + size, 0, u + d, v + d);
               t.addVertexWithUV(left + size, top, 0, u + d, v);
               t.addVertexWithUV(left, top, 0, u, v);
            }
         }
         if ((under || strike) && !dark) {
            if (a != null) {
               t.draw();
               a = null;
            }
            float line = under ? baseline + 1 : baseline - 3;
            DarkPurpleStyle.gradient(x, line, x + w, line + Math.max(1, Math.round(s / 2)) / s, color, color);
         }
         x += w;
      }
      if (a != null) t.draw();
      for (int i = 0; i < missing.length(); i++) {
         GL11.glPushMatrix();
         GL11.glTranslatef(missingX[i], y, 0);
         vanilla.drawString(missing.substring(i, i + 1), 0, 0, color);
         GL11.glPopMatrix();
      }
      return x;
   }

   @Override
   public int drawStringWithShadow(String text, int x, int y, int color) {
      return drawString(text, x, y, color, true);
   }

   @Override
   public int drawString(String text, int x, int y, int color) {
      return drawString(text, x, y, color, false);
   }

   @Override
   public int drawString(String text, int x, int y, int color, boolean shadow) {
      return text == null ? 0 : (int)Math.ceil(render(text, x, y, color, shadow));
   }

   @Override
   public int getStringWidth(String text) {
      if (text == null) return 0;
      float w = 0;
      boolean bold = false;
      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == '\u00a7' && i + 1 < text.length()) bold = bold(text.charAt(++i), bold);
         else w += advance(c, bold);
      }
      return (int)Math.ceil(w);
   }

   private static boolean bold(char code, boolean now) {
      code = Character.toLowerCase(code);
      return code == 'l' || now && code >= 'k' && code <= 'o';
   }

   @Override
   public int getCharWidth(char c) {
      return c == '\u00a7' ? -1 : (int)Math.ceil(advance(c, false));
   }

   @Override
   public String trimStringToWidth(String text, int width) {
      return trimStringToWidth(text, width, false);
   }

   @Override
   public String trimStringToWidth(String text, int width, boolean fromEnd) {
      if (fromEnd) {
         int start = text.length();
         float w = 0;
         while (start > 0) {
            char c = text.charAt(start - 1);
            boolean code = start > 1 && text.charAt(start - 2) == '\u00a7';
            if (!code && (w += advance(c, false)) > width) break;
            start -= code ? 2 : 1;
         }
         return text.substring(start);
      }
      return text.substring(0, fit(text, width));
   }

   /** How many characters fit into the width. */
   private int fit(String text, float width) {
      float w = 0;
      boolean bold = false;
      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == '\u00a7' && i + 1 < text.length()) bold = bold(text.charAt(++i), bold);
         else if ((w += advance(c, bold)) > width) return i;
      }
      return text.length();
   }

   @Override
   public List listFormattedStringToWidth(String text, int width) {
      List<String> lines = new ArrayList<String>();
      for (String part : text.split("\n", -1)) {
         String rest = part;
         while (true) {
            int n = fit(rest, width);
            if (n >= rest.length()) break;
            int space = rest.lastIndexOf(' ', n);
            int cut = space > 0 ? space : Math.max(1, n);
            String line = rest.substring(0, cut);
            lines.add(line);
            rest = codes(line) + rest.substring(space > 0 ? cut + 1 : cut);
            if (rest.length() >= part.length() + 8) break;
         }
         lines.add(rest);
      }
      return lines;
   }

   /** Formatting still in force at the end of the line. */
   private static String codes(String line) {
      String out = "";
      for (int i = 0; i + 1 < line.length(); i++) {
         if (line.charAt(i) != '\u00a7') continue;
         char c = Character.toLowerCase(line.charAt(++i));
         out = c == 'r' ? "" : c >= 'k' && c <= 'o' ? out + "\u00a7" + c : "\u00a7" + c;
      }
      return out;
   }

   @Override
   public void drawSplitString(String text, int x, int y, int width, int color) {
      for (Object line : listFormattedStringToWidth(text, width)) {
         drawString((String)line, x, y, color, false);
         y += FONT_HEIGHT;
      }
   }

   @Override
   public int splitStringWidth(String text, int width) {
      return FONT_HEIGHT * listFormattedStringToWidth(text, width).size();
   }
}
