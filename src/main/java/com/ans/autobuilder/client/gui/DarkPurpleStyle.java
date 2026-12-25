package com.ans.autobuilder.client.gui;

import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.gui.UiTheme;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DarkPurpleStyle {
   public static int PANEL_BG;
   public static int CARD_BG;
   public static int CARD_HOVER;
   public static int BORDER_PURPLE;
   public static int BORDER_MUTED;
   public static int ACCENT_GLOW;
   /** Follows the server; the player's own colours; the New Year palette. The first ten are also what a server may pick. */
   public static final int SERVER = 10, CUSTOM = 11, NEW_YEAR = 12;
   /** Order in which themes are offered. */
   public static final int[] ORDER = {NEW_YEAR, SERVER, 9, 0, 1, 2, 3, 4, 5, 6, 7, 8, CUSTOM};
   public static final String[] names = new String[]{
      "Сутінки", "Лагуна", "Льодовик", "Хвоя", "Бурштин", "Космос", "Титан", "Неон", "Гранат", "Аметист", "Як на сервері", "Власна", "Новорічна"
   };
   /** Panel, card, hover, accent. */
   private static final int[][] palettes = new int[][]{
      {0x1f1e2c,0x2c2a3e,0x453f61,0xf4a68c},
      {0x0c2227,0x14343a,0x1f535b,0x55d9c6},
      {0x14202e,0x1f3146,0x31516f,0xa6dcff},
      {0x151f1a,0x213128,0x36523f,0xb9d470},
      {0x221b15,0x34291e,0x57432e,0xf3b24b},
      {0x11132b,0x1c2044,0x343a74,0x93a0ff},
      {0x1b1d21,0x292c32,0x444a53,0xff9150},
      {0x1a1127,0x291a3d,0x4c2c6d,0xff6fd4},
      {0x22131a,0x351d28,0x5d2d40,0xff7185},
      {0x19142a,0x271f40,0x453570,0xc59bff},
      null,null,
      {0x0f1b30,0x19294a,0x2d4675,0xffa04d}
   };
   public static int theme;
   public static int opacity = 205;
   public static int scalePercent = 84;
   public static int customAccent = 0xa499bd;
   public static int customPanel = 0x22242e;
   public static boolean telemetry = false;
   public static String profile = "Збалансований";
   private static File file;
   /** Marks a file already written by a version with this look. */
   private static final String LOOK = "ui20";
   private static long frameStart;
   private static int frames;
   private static int fps;
   /** Falling snow. The New Year theme brings garlands and drifts by itself. */
   public static boolean winter = false;
   public static boolean festive() { return winter || theme == NEW_YEAR; }
   public static int TEXT_PRIMARY, TEXT_MUTED, INFO, ORANGE;
   /** Sunken area, row under the mouse, chosen row, text on an accent fill. */
   public static int INSET, ROW, SELECTED, INK;

   public static String frameMetrics() {
      if (!telemetry) {
         return "";
      } else {
         long nanoTime2 = System.nanoTime();
         if (frameStart == 0L) {
            frameStart = nanoTime2;
         }

         frames++;
         if (nanoTime2 - frameStart >= 1000000000L) {
            fps = (int)(frames * 1.0E9 / (nanoTime2 - frameStart));
            frames = 0;
            frameStart = nanoTime2;
         }

         Runtime runtime = Runtime.getRuntime();
         return fps + " FPS · " + (runtime.totalMemory() - runtime.freeMemory() >> 20) + " MiB";
      }
   }

   public static void load(File file2) {
      file = new File(file2, "ans-builder-theme.txt");

      try {
         List list = Files.readAllLines(file.toPath());
         if (list.size() >= 7) {
            opacity = Math.max(45, Math.min(240, Integer.parseInt((String)list.get(1))));
            scalePercent = Math.max(65, Math.min(100, Integer.parseInt((String)list.get(2))));
            customAccent = Integer.parseInt((String)list.get(3)) & 16777215;
            customPanel = Integer.parseInt((String)list.get(4)) & 16777215;
            telemetry = Boolean.parseBoolean((String)list.get(5));
            profile = (String)list.get(6);
            winter = list.contains(LOOK) && Boolean.parseBoolean((String)list.get(17));
            // The old default let the world show through the text.
            if (list.size() <= 17 && opacity == 105) opacity = 205;
            if (list.size() > 7) {
               Viewport3DRenderer.fast = Boolean.parseBoolean((String)list.get(7));
            }
         }

         for(int i=0;i<levels.length && i+8<list.size();i++) levels[i]=Math.max(50,Math.min(140,Integer.parseInt((String)list.get(i+8))));
         // The New Year look is shown once to everyone who updates; from then on the player's choice is kept.
         if (list.contains(LOOK)) apply(Integer.parseInt((String)list.get(0)));
         else select(NEW_YEAR);
      } catch (Exception exception) {
         apply(NEW_YEAR);
      }
   }

   public static void cycle() {
      select(theme + 1);
   }

   public static void select(int value) {
      apply(value);
      save();
   }

   public static void save() {
      if (file != null) {
         try {
            File file2 = new File(file.getParentFile(), file.getName() + ".tmp");
            Files.write(
               file2.toPath(),
               Arrays.asList(
                  "" + theme, "" + opacity, "" + scalePercent, "" + customAccent, "" + customPanel, "" + telemetry, profile, "" + Viewport3DRenderer.fast, ""+levels[0], ""+levels[1], ""+levels[2], ""+levels[3], ""+levels[4], ""+levels[5], ""+levels[6], ""+levels[7],LOOK,""+winter
               )
            );

            try {
               Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
               Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (Exception exception) {
            FMLLog.warning("ANS theme save failed", new Object[0]);
         }
      }
   }

   private static int blend(int value, int value2, float amount) {
      int value3 = 0;

      for (byte index = 0; index <= 16; index += 8) {
         value3 |= (int)((value >> index & 0xFF) * (1.0F - amount) + (value2 >> index & 0xFF) * amount) << index;
      }

      return value3;
   }

   public static final int[] levels={100,100,100,100,100,100,100,100};
   public static int tone(int rgb,int level){
      int result=rgb&0xff000000;
      for(int i=0;i<=16;i+=8) result |= Math.min(255,((rgb>>i)&255)*levels[level]/100)<<i;
      return result;
   }
   public static void refresh(){ apply(theme); }
   private static int resolved;
   /** The server's look can change after joining; checked by the drawing calls. */
   private static void follow(){
      if(theme==SERVER && resolved!=com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme)apply(SERVER);
   }
   public static int accentOf(int id){ return 0xff000000|(id==CUSTOM?customAccent:palettes[source(id)][3]); }
   public static int panelOf(int id){ return 0xff000000|(id==CUSTOM?customPanel:palettes[source(id)][0]); }
   private static int source(int id){ return id==SERVER?com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme:id; }

   private static void apply(int value) {
      theme = Math.floorMod(value, names.length);
      resolved = source(theme);
      int[] c = theme == CUSTOM
         ? new int[]{customPanel, blend(customPanel, customAccent, 0.10F), blend(customPanel, customAccent, 0.30F), customAccent}
         : palettes[resolved].clone();
      for(int i=0;i<4;i++)c[i]=tone(c[i],i);
      int text = blend(0xf4f3f6, c[3], 0.06F);
      PANEL_BG = 0xF6000000 | c[0];
      CARD_BG = 0xFF000000 | c[1];
      CARD_HOVER = 0xFF000000 | c[2];
      BORDER_PURPLE = 0xFF000000 | blend(c[2], c[3], 0.28F);
      BORDER_MUTED = 0xFF000000 | blend(c[1], c[2], 0.6F);
      ACCENT_GLOW = 0xFF000000 | c[3];
      INSET = 0xC0000000 | blend(c[0], 0, 0.36F);
      ROW = 0x90000000 | c[2];
      SELECTED = 0xFF000000 | blend(c[2], c[3], 0.15F);
      INK = bright(c[3]) ? 0xFF000000 | blend(c[0], 0, 0.45F) : 0xFFFFFFFF;
      TEXT_PRIMARY = tone(0xFF000000 | text, 7);
      TEXT_MUTED = tone(0xFF000000 | blend(text, c[0], 0.34F), 7);
      INFO = 0xFF8FCBF2;
      ORANGE = 0xFFEE9E62;
      UiTheme.palette(c[0], c[1], c[2], c[3], TEXT_PRIMARY, TEXT_MUTED, tone(0xFF000000 | blend(text, c[0], 0.52F), 7));
   }

   private static boolean bright(int c) {
      return (c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255) > 1150;
   }

   public static int mix(int a, int b, float amount) {
      return a & 0xFF000000 | blend(a, b, amount);
   }

   static int translucent(int value, int value2) {
      return value & 16777215 | value2 << 24;
   }

   static void begin() {
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glDisable(GL11.GL_ALPHA_TEST);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glShadeModel(GL11.GL_SMOOTH);
      Tessellator.instance.startDrawingQuads();
   }

   static void quad(float x1, float y1, float x2, float y2, int top, int bottom) {
      Tessellator t = Tessellator.instance;
      t.setColorRGBA(bottom >> 16 & 255, bottom >> 8 & 255, bottom & 255, bottom >>> 24);
      t.addVertex(x1, y2, 0);
      t.addVertex(x2, y2, 0);
      t.setColorRGBA(top >> 16 & 255, top >> 8 & 255, top & 255, top >>> 24);
      t.addVertex(x2, y1, 0);
      t.addVertex(x1, y1, 0);
   }

   static void end() {
      Tessellator.instance.draw();
      GL11.glShadeModel(GL11.GL_FLAT);
      GL11.glEnable(GL11.GL_ALPHA_TEST);
      GL11.glEnable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_BLEND);
      GL11.glColor4f(1, 1, 1, 1);
   }

   static void gradient(float x1, float y1, float x2, float y2, int top, int bottom) {
      boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
      begin();
      quad(x1, y1, x2, y2, top, bottom);
      end();
      if (blend) GL11.glEnable(GL11.GL_BLEND);
   }

   private static void box(float x, float y, float w, float h, int c) {
      quad(x, y, x + w, y + h, c, c);
   }

   /** Fills the whole screen behind a full-size tool: a drafting sheet, slightly lit from above. */
   public static void backdrop(int w, int h) {
      follow();
      begin();
      quad(0, 0, w, h, UiTheme.BG_HEADER, UiTheme.BG_BACKDROP);
      int line = UiTheme.BORDER_PIP & 0xFFFFFF;
      for (int i = 16; i < w; i += 16) box(i, 0, 0.5F, h, line | (i % 80 == 0 ? 0x2C000000 : 0x14000000));
      for (int i = 16; i < h; i += 16) box(0, i, w, 0.5F, line | (i % 80 == 0 ? 0x2C000000 : 0x14000000));
      end();
      if (winter) Winter.snow(w, h, false);
   }

   /** Dims the world or the screen below a dialog. */
   public static void dim(int w, int h) {
      gradient(0, 0, w, h, mix(0x9A000000, UiTheme.BG_BACKDROP, 0.7F), mix(0xD2000000, UiTheme.BG_BACKDROP, 0.7F));
   }

   public static void drawOrnatePanel(int value, int value2, int value3, int value4) {
      drawOrnatePanel(value, value2, value3, value4, PANEL_BG, BORDER_PURPLE);
   }

   public static void drawTranslucentOrnatePanel(int value, int value2, int value3, int value4) {
      drawOrnatePanel(value, value2, value3, value4, translucent(PANEL_BG, opacity), BORDER_PURPLE);
   }

   /** A plate with cut corners, lit from above, with a scale along its top edge (a garland in winter). */
   public static void drawOrnatePanel(int x, int y, int w, int h, int fill, int border) {
      follow();
      int cut = Math.min(4, Math.min(w, h) / 6);
      boolean large = w >= 90 && h >= 55;
      begin();
      if (large) for (int i = 1; i <= 4; i++) box(x - i, y + cut + i, w + 2 * i, h - cut, 0x16000000);
      int top = mix(fill, 0xFFFFFF, 0.055F);
      for (int i = 0; i < cut; i++) {
         box(x + cut - i, y + i, w - 2 * (cut - i), 1, i == 0 ? border : top);
         box(x + cut - i, y + h - 1 - i, w - 2 * (cut - i), 1, i == 0 ? border : fill);
         if (i > 0) for (int row : new int[]{y + i, y + h - 1 - i}) {
            box(x + cut - i, row, 1, 1, border);
            box(x + w - cut + i - 1, row, 1, 1, border);
         }
      }
      quad(x, y + cut, x + w, y + h - cut, top, fill);
      box(x, y + cut, 1, h - 2 * cut, border);
      box(x + w - 1, y + cut, 1, h - 2 * cut, border);
      if (large) {
         int accent = ACCENT_GLOW & 0xFFFFFF;
         box(x + cut, y, Math.min(44, w / 3), 1, ACCENT_GLOW);
         if (!festive()) for (int i = 6; i < w - 2 * cut; i += 6) {
            box(x + cut + i, y + 1, 0.5F, i % 30 == 0 ? 3 : 1.5F, accent | (i % 30 == 0 ? 0xB0000000 : 0x60000000));
         }
         if (resolved == 9) {
            gem(x + w / 2, y + h);
         }
      }
      end();
      if (large && festive()) {
         Winter.garland(x + cut + 2, y, w - 2 * cut - 4);
         Winter.drift(x + cut - 1, y, w - 2 * cut + 2, 4);
      }
   }

   /** A cut amethyst set into the lower rim: the mark of the server's theme. */
   private static void gem(int x, int y) {
      box(x - 7, y - 1, 14, 1, PANEL_BG | 0xFF000000);
      for (int i = -4; i <= 4; i++) {
         float half = 5 - Math.abs(i);
         int light = mix(ACCENT_GLOW, 0xFFFFFF, i < 0 ? 0.42F : 0.05F), dark = mix(ACCENT_GLOW, CARD_HOVER, i < 0 ? 0.35F : 0.72F);
         box(x - half, y + i - 1, half, 1, light);
         box(x, y + i - 1, half, 1, dark);
      }
   }

   public static final int NORMAL = 0, PRIMARY = 1, CHOSEN = 2, DANGER = 3, QUIET = 4;

   /** Body of a button. Returns the colour for its text. */
   public static int plate(int x, int y, int w, int h, int kind, boolean enabled, boolean hover) {
      follow();
      if (w < 3 || h < 3) return TEXT_MUTED;
      hover &= enabled;
      if (kind == QUIET && !hover) return enabled ? TEXT_MUTED : UiTheme.TEXT_DIM;
      int fill = kind == PRIMARY ? hover ? mix(ACCENT_GLOW, 0xFFFFFF, 0.24F) : ACCENT_GLOW
            : kind == CHOSEN ? hover ? mix(SELECTED, ACCENT_GLOW, 0.14F) : SELECTED
            : kind == DANGER ? mix(CARD_BG, UiTheme.ACCENT_RED, hover ? 0.42F : 0.20F)
            : hover ? CARD_HOVER : CARD_BG;
      begin();
      if (!enabled) {
         int line = BORDER_MUTED & 0xFFFFFF | 0x8C000000;
         box(x + 1, y + 1, w - 2, h - 2, CARD_BG & 0xFFFFFF | 0x48000000);
         box(x + 1, y, w - 2, 1, line);
         box(x + 1, y + h - 1, w - 2, 1, line);
         box(x, y + 1, 1, h - 2, line);
         box(x + w - 1, y + 1, 1, h - 2, line);
         end();
         return UiTheme.TEXT_DIM;
      }
      box(x + 1, y + h - 1, w - 2, 1, mix(fill, 0, 0.42F));
      box(x + 1, y, w - 2, 1, mix(fill, 0xFFFFFF, kind == PRIMARY ? 0.45F : 0.15F));
      quad(x, y + 1, x + w, y + h - 1, mix(fill, 0xFFFFFF, 0.05F), fill);
      if (kind == CHOSEN) box(x, y + 1, 2, h - 2, ACCENT_GLOW);
      else if (hover && kind != PRIMARY) box(x + 1, y + h - 1, w - 2, 1, kind == DANGER ? UiTheme.ACCENT_RED : ACCENT_GLOW);
      end();
      if (kind == PRIMARY && festive() && w >= 60 && h >= 16) Winter.drift(x + 1, y, w - 2, 2);
      return kind == PRIMARY ? INK : kind == DANGER ? mix(UiTheme.ACCENT_RED, 0xFFFFFF, 0.3F) : TEXT_PRIMARY;
   }

   /** Text centred in a box and cut to it. */
   public static void label(String text, int x, int y, int w, int h, int color) {
      if (text == null) return;
      FontRenderer font = AnsFont.get();
      if (font.getStringWidth(text) > w - 4) {
         text = font.trimStringToWidth(text, Math.max(1, w - 4 - font.getStringWidth("…"))) + "…";
      }
      font.drawString(text, x + (w - font.getStringWidth(text)) / 2, y + (h - 8) / 2, color);
      GL11.glColor4f(1, 1, 1, 1);
   }

   /** Section heading with a rule running to the right edge. */
   public static void section(String text, int x, int y, int w) {
      FontRenderer font = AnsFont.get();
      font.drawString(text, x, y, TEXT_MUTED);
      int from = x + font.getStringWidth(text) + 5;
      if (from < x + w) gradient(from, y + 4, x + w, y + 4.5F, BORDER_MUTED, BORDER_MUTED);
   }

   public static void well(int x, int y, int w, int h, boolean focused) {
      int line = focused ? ACCENT_GLOW : BORDER_MUTED;
      begin();
      box(x, y, w, h, UiTheme.BG_INPUT);
      box(x, y - 1, w, 1, focused ? line : mix(BORDER_MUTED, 0, 0.4F));
      box(x, y + h, w, 1, line);
      box(x - 1, y, 1, h, line);
      box(x + w, y, 1, h, line);
      end();
   }

   /** Draws a text field in the mod's look. The field keeps all of its own behaviour. */
   public static void field(GuiTextField field) {
      if (!field.getVisible() || !field.getEnableBackgroundDrawing()) {
         field.drawTextBox();
         return;
      }
      well(field.xPosition, field.yPosition, field.width, field.height, field.isFocused());
      int x = field.xPosition, y = field.yPosition, w = field.width;
      field.setEnableBackgroundDrawing(false);
      field.xPosition = x + 4;
      field.yPosition = y + (field.height - 8) / 2;
      field.width = w - 8;
      try {
         field.drawTextBox();
      } finally {
         field.setEnableBackgroundDrawing(true);
         field.xPosition = x;
         field.yPosition = y;
         field.width = w;
      }
   }
   static {
      apply(10);
   }

   public static class StyledButton extends GuiButton {
      private final boolean primary;
      private boolean chosen;

      public StyledButton(int value, int value2, int value3, int value4, int value5, String text, boolean flag) {
         super(value, value2, value3, value4, value5, text);
         this.primary = flag;
      }

      /** Marks an option that is switched on, as opposed to the main action of the screen. */
      public StyledButton chosen(boolean on) {
         this.chosen = on;
         return this;
      }

      public void drawButton(Minecraft minecraft2, int value, int value2) {
         if (this.visible) {
            this.field_146123_n = value >= this.xPosition
               && value2 >= this.yPosition
               && value < this.xPosition + this.width
               && value2 < this.yPosition + this.height;
            int color = plate(this.xPosition, this.yPosition, this.width, this.height, this.chosen ? CHOSEN : this.primary ? PRIMARY : NORMAL, this.enabled, this.field_146123_n);
            label(this.displayString, this.xPosition, this.yPosition, this.width, this.height, color);
            StudioButtonHighlight.draw(this, this.width, this.height);
         }
      }
   }
}
