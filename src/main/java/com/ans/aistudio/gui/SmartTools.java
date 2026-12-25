package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.editor.Copies;
import com.ans.aistudio.editor.Decorator;
import com.ans.aistudio.editor.Figure;
import com.ans.aistudio.editor.Garden;
import com.ans.aistudio.editor.Mix;
import com.ans.aistudio.editor.Plan;
import com.ans.aistudio.editor.Roads;
import com.ans.aistudio.editor.Roofs;
import com.ans.aistudio.editor.ToolType;
import com.ans.aistudio.editor.Turn;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.editor.Walls;
import com.ans.aistudio.editor.Windows;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/** Building tools of the 3D editor: their settings panel, the live preview and the clicks in the scene. */
final class SmartTools {
   static final int ROAD = 145, WALL = 146, ROOF = 147, WINDOW = 148, GARDEN = 149, COPIES = 150, DECOR = 151, BRUSH = 100, FIGURE = 103;
   static final int BUILD = 1510, RESET = 1511;
   static final String[] NAMES = {"Дорога", "Стіна", "Дах", "Вікна", "Сад", "Ряд", "Декор"};
   static final String[] HINTS = {
      "Дорога по точках: бруківка, асфальт, залізниця, міст", "Стіна або паркан по точках, з вежами й брамою", "Дах над будівлею будь-якої форми",
      "Рівні ряди вікон на стіні", "Дерева, кущі, клумби, каміння", "Повторити виділене вздовж лінії", "Прикрасити фасад: цоколь, карниз, рами, ліхтарі, плющ"
   };
   private static final String[] HOW = {
      "ЛКМ  точки шляху    подвійний клік  збудувати    Backspace  крок назад", "ЛКМ  кути стіни    подвійний клік  збудувати    Backspace  крок назад",
      "ЛКМ на верху будівлі  дах по контуру, потягнути  дах над прямокутником", "ЛКМ на стіні  одне вікно, потягнути  ряди вікон", "Наведи на траву    ЛКМ  посадити",
      "Виділи частину, тоді ЛКМ  точки лінії    Enter  збудувати", "Прикрашає виділене або всю сцену    Enter  збудувати"
   };
   private static final int[][] ICONS = {
      {1, 12, 5, 0, -1, 11, 12, 7, 0, -1, 6, 1, 6, 3, -1, 6, 5, 6, 7, -1, 6, 9, 6, 12},
      {0, 12, 0, 2, 3, 2, 3, 5, 5, 5, 5, 2, 7, 2, 7, 5, 9, 5, 9, 2, 12, 2, 12, 12, 0, 12},
      {0, 7, 6, 1, 12, 7, -1, 2, 6, 2, 12, 10, 12, 10, 6},
      {1, 1, 11, 1, 11, 11, 1, 11, 1, 1, -1, 6, 1, 6, 11, -1, 1, 6, 11, 6},
      {6, 12, 6, 7, -1, 6, 8, 2, 7, 1, 4, 4, 1, 8, 1, 11, 4, 10, 7, 6, 8},
      {0, 4, 3, 4, 3, 8, 0, 8, 0, 4, -1, 5, 4, 8, 4, 8, 8, 5, 8, 5, 4, -1, 10, 4, 12, 4, 12, 8, 10, 8, 10, 4},
      {6, 0, 7, 5, 12, 6, 7, 7, 6, 12, 5, 7, 0, 6, 5, 5, 6, 0}
   };

   // settings live as long as the game, so a tool comes back the way it was left
   private static final Roads ROADS = new Roads();
   private static final Walls WALLS = new Walls();
   private static final Roofs ROOFS = new Roofs();
   private static final Windows WINDOWS = new Windows();
   private static final Garden GARDENS = new Garden();
   private static final Copies ROWS = new Copies();
   private static final Decorator DECORATOR = new Decorator();
   private static final Figure FIGURES = new Figure();
   private static final Mix OWN = new Mix("stonebrick*5 cobblestone*3 stonebrick:2*1");
   private static boolean ownMix, ball = true, repaint;
   private static int size = 1, tall;

   private final GuiAnsStudio g;
   private int id;
   private StudioDocument owner;
   private final List<int[]> points = new ArrayList<>();
   private int[] hover;
   private int side, pressX, pressY, lastX, lastY;
   private int[] pressed;
   private boolean stroke, before;
   private String key, note, rowHint;
   private Plan plan;
   private StudioDocument preview;
   private int[] shift;

   SmartTools(GuiAnsStudio g) {
      this.g = g;
   }

   static void installIcons(int[][] paths) {
      System.arraycopy(ICONS, 0, paths, ROAD, ICONS.length);
   }

   /** The tool in use that has settings here, or 0. */
   int tool() {
      if (g.flat || g.activeTab != 0) return 0;
      return g.mode3D == 4 ? id : g.mode3D == 1 && g.activeTool == ToolType.BRUSH ? BRUSH : g.mode3D == 1 && g.activeTool == ToolType.RECT ? FIGURE : 0;
   }

   /** Section of the right panel: 3 with the build buttons, 4 without them. */
   int section() {
      int t = tool();
      return t == 0 ? 0 : byPoints(t) || t == DECOR ? 3 : 4;
   }

   private static boolean byPoints(int t) {
      return t == ROAD || t == WALL || t == COPIES;
   }

   boolean button(int button) {
      if (button >= ROAD && button <= DECOR) {
         reset();
         id = button;
         g.flat = false;
         g.mode3D = 4;
         g.inspector = 3;
         g.statusText = HOW[id - ROAD];
         if (id == COPIES && !g.doc.hasSelection) g.statusText = "Спершу виділи частину інструментом «Виділення»";
         return true;
      }
      if (button == BUILD) build();
      else if (button == RESET) reset();
      else return false;
      return true;
   }

   void reset() {
      points.clear();
      pressed = null;
      stroke = false;
      before = false;
      hover = null;
      key = null;
      plan = null;
      preview = null;
      note = null;
   }

   // ---- scene ----

   private boolean inView(int mx, int my) {
      int[] v = g.layout.view;
      return mx >= v[0] && my >= v[1] && mx < v[0] + v[2] && my < v[1] + v[3];
   }

   /** Finds the cell under the mouse for the current tool. */
   private void aim(int mx, int my) {
      int t = tool();
      int[] v = g.layout.view;
      hover = null;
      if (!inView(mx, my)) return;
      Viewport3DRenderer.PickHit hit = g.viewport3D.pickVoxel(g.doc, mx, my, v[0], v[1], v[2], v[3]);
      if (t == BRUSH) {
         if (hit != null) hover = repaint ? new int[]{hit.x, hit.y, hit.z} : new int[]{hit.x + hit.nx, hit.y + hit.ny, hit.z + hit.nz};
         else if (!repaint) hover = g.viewport3D.ground(g.doc, mx, my, v, g.doc.activeLayer - 1);
         if (hover != null) {
            if (hit == null) hover[1]++;
            if (!g.doc.inBounds(hover[0], hover[1], hover[2])) hover = null;
         }
         return;
      }
      if (hit != null) {
         hover = new int[]{hit.x, hit.y, hit.z};
         side = hit.nx > 0 ? 1 : hit.nx < 0 ? 3 : hit.nz > 0 ? 2 : hit.nz < 0 ? 0 : -1;
         if (t == WINDOW && side < 0) hover = null;
      } else if (byPoints(t)) {
         // beside the scene: it grows there when the plan is built
         hover = g.viewport3D.ground(g.doc, mx, my, v, points.isEmpty() ? g.doc.activeLayer : points.get(points.size() - 1)[1]);
         if (hover != null && (hover[0] < -64 || hover[2] < -64 || hover[0] > g.doc.getWidth() + 64 || hover[2] > g.doc.getLength() + 64)) hover = null;
      }
   }

   private long clicked;
   private int clickX, clickY;

   boolean click(int mx, int my, int button) {
      if (g.activeTab != 0 || g.focusMode && !inView(mx, my)) return false;
      if (g.inspector == 3 && !g.focusMode) for (Knob k : knobs()) if (k.over(mx, my)) {
         press(k, mx, button == 1 ? -1 : button == 0 ? 1 : 0, true);
         return true;
      }
      if (g.overButton(mx, my)) return false;
      int t = tool();
      if (button != 0 || t == 0 || t == FIGURE || !inView(mx, my) || Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184)) return false;
      aim(mx, my);
      if (hover == null || t == DECOR) {
         // empty space turns the camera
         g.rotating3D = true;
         return true;
      }
      pressed = hover;
      pressX = lastX = mx;
      pressY = lastY = my;
      if (t == BRUSH) {
         stroke = true;
         points.clear();
         points.add(hover);
      } else if (byPoints(t)) {
         int n = points.size();
         // a double click finishes even when the second one lands on the next cell
         boolean twice = System.currentTimeMillis() - clicked < 400 && Math.abs(mx - clickX) + Math.abs(my - clickY) < 8;
         clicked = System.currentTimeMillis();
         clickX = mx;
         clickY = my;
         if (n > 1 && (twice || same(points.get(n - 1), hover))) {
            pressed = null;
            build();
         } else if (n == 0 || !same(points.get(n - 1), hover)) points.add(hover);
      }
      return true;
   }

   private void press(Knob k, int mx, int by, boolean click) {
      boolean was = before;
      k.press(mx, by, click);
      // a changed setting is shown at once
      if (was == before) before = false;
      key = null;
   }

   private static boolean same(int[] a, int[] b) {
      return a[0] == b[0] && a[1] == b[1] && a[2] == b[2];
   }

   boolean drag(int mx, int my) {
      if (pressed == null) return false;
      if (stroke) {
         int steps = Math.max(1, Math.max(Math.abs(mx - lastX), Math.abs(my - lastY)) / 3);
         for (int i = 1; i <= steps; i++) {
            aim(lastX + (mx - lastX) * i / steps, lastY + (my - lastY) * i / steps);
            if (hover != null && !same(points.get(points.size() - 1), hover)) points.add(hover);
         }
      }
      lastX = mx;
      lastY = my;
      return true;
   }

   boolean release(int mx, int my) {
      if (pressed == null) return false;
      int t = tool();
      boolean moved = Math.abs(mx - pressX) + Math.abs(my - pressY) > 6;
      aim(mx, my);
      if (byPoints(t)) {
         if (moved && hover != null && !same(points.get(points.size() - 1), hover)) points.add(hover);
      } else build();
      pressed = null;
      if (stroke) reset();
      return true;
   }

   boolean wheel(int mx, int my, int by) {
      if (g.activeTab != 0 || g.inspector != 3 || g.focusMode) return false;
      for (Knob k : knobs()) if (k.over(mx, my)) {
         press(k, mx, by > 0 ? 1 : -1, false);
         return true;
      }
      return false;
   }

   boolean key(int code) {
      int t = tool();
      if (t == 0) return false;
      if (byPoints(t) && !points.isEmpty()) {
         if (code == Keyboard.KEY_BACK) {
            points.remove(points.size() - 1);
            return true;
         }
         if (code == Keyboard.KEY_ESCAPE) {
            reset();
            return true;
         }
      }
      if (code != Keyboard.KEY_RETURN || !byPoints(t) && t != DECOR) return false;
      build();
      return true;
   }

   private Mix mix() {
      if (ownMix) return OWN;
      Mix single = new Mix("stone");
      if (!g.activeBlock.isAir()) single.put(0, g.activeBlock);
      return single;
   }

   private Plan plan(int t) {
      StudioDocument doc = g.doc;
      if (t == DECOR) return DECORATOR.build(doc);
      if (t == FIGURE) {
         if (!g.building3D) return null;
         FIGURES.mix = mix();
         int[] a = {g.buildStartX, g.buildStartY, g.buildStartZ}, b = {g.buildCurX, g.buildCurY, g.buildCurZ};
         if (a[1] == b[1]) {
            int w = Math.abs(a[0] - b[0]) + 1, l = Math.abs(a[2] - b[2]) + 1;
            int auto = new int[]{1, 4, 5, Math.min(w, l), Math.max(w, l), (Math.min(w, l) + 1) / 2, Math.max(w, l), Math.max(w, l) * 2 / 3 + 1, Math.max(w, l)}[FIGURES.shape];
            b[1] = a[1] + (tall > 0 ? tall : auto) - 1;
         }
         return FIGURES.build(doc, a, b);
      }
      if (byPoints(t)) {
         if (points.isEmpty()) return null;
         List<int[]> way = new ArrayList<>(points);
         if (hover != null && (way.isEmpty() || !same(way.get(way.size() - 1), hover))) way.add(hover);
         return t == ROAD ? ROADS.build(doc, way) : t == WALL ? WALLS.build(doc, way) : ROWS.build(doc, way);
      }
      if (hover == null) return t == ROOF && doc.hasSelection ? ROOFS.build(doc, null) : null;
      if (t == BRUSH) {
         List<int[]> cells = stroke ? points : new ArrayList<>();
         if (!stroke) cells.add(hover);
         return Figure.stroke(doc, cells, size, ball, repaint, mix());
      }
      if (t == ROOF) return ROOFS.build(doc, pressed == null ? hover : pressed, pressed != null && !same(pressed, hover) ? hover : null);
      if (t == GARDEN) return GARDENS.build(doc, hover);
      int[] from = pressed == null ? hover : pressed;
      boolean flat = pressed != null && !same(pressed, hover) && ((side & 1) == 1 ? pressed[0] == hover[0] : pressed[2] == hover[2]);
      return WINDOWS.build(doc, from, side, flat ? hover : null);
   }

   /** Works the plan out again only when something it depends on has changed. */
   private void update(int t) {
      StudioDocument doc = g.doc;
      if (doc != owner) {
         owner = doc;
         reset();
      }
      StringBuilder now = new StringBuilder().append(t).append('|').append(doc.revision()).append(doc.hasSelection).append(doc.selMinX).append(',').append(doc.selMaxX).append(',').append(doc.selMinZ).append(',')
         .append(doc.selMaxZ).append(',').append(doc.selMinY).append(',').append(doc.selMaxY).append(doc.symmetryX).append(doc.symmetryZ).append(g.activeBlock.getSpec()).append(points.size());
      // the decorator and a roof over a selection do not follow the mouse
      if (hover != null && t != DECOR && !(t == ROOF && doc.hasSelection)) now.append(':').append(hover[0]).append(',').append(hover[1]).append(',').append(hover[2]).append(side).append(pressed != null);
      if (t == FIGURE && g.building3D) now.append(g.buildStartX).append(',').append(g.buildStartY).append(',').append(g.buildStartZ).append(',').append(g.buildCurX).append(',').append(g.buildCurY).append(',').append(g.buildCurZ);
      else if (t == FIGURE) now.append('-');
      if (now.toString().equals(key)) return;
      key = now.toString();
      plan = plan(t);
      preview = null;
      note = plan == null ? null : plan.note;
      if (plan == null || plan.cells.isEmpty()) return;
      StudioDocument next = doc.copy();
      shift = next.apply("", plan);
      if (shift == null) note = "Не вміщається: сцена до 512 по осі та 2 млн клітинок.";
      else if (shift[0] == 0) note = doc.layerLocked[0] || doc.layerLocked[1] || doc.layerLocked[2] || doc.layerLocked[3] || doc.layerLocked[4] ? "Шар заблоковано або тут нічого міняти." : note == null ? "Тут нічого міняти." : note;
      else preview = next;
   }

   void build() {
      int t = tool();
      if (t == 0) return;
      if (byPoints(t)) {
         hover = null;
         if (points.size() < 2) {
            g.statusText = "Постав щонайменше дві точки.";
            return;
         }
      }
      key = null;
      update(t);
      String name = t == BRUSH ? "Пензель" : t == FIGURE ? Figure.SHAPES[FIGURES.shape] : NAMES[t - ROAD];
      if (preview == null) {
         g.statusText = note == null ? "Тут нічого міняти." : note;
         return;
      }
      StudioDocument old = g.doc.copy();
      int[] done = g.doc.apply(name, plan);
      g.viewport3D.keep(old, g.doc, done[1], done[2], g.layout.view);
      g.cachedStats = StudioStats.compute(g.doc);
      g.statusText = name + ": змінено блоків " + done[0] + "    Ctrl+Z  скасувати";
      reset();
      if (t == DECOR) before = true;
   }

   /** Draws the scene, with the plan in it when there is one. */
   void render(int[] v, int mx, int my) {
      int t = tool();
      rowHint = null;
      if (t != 0) {
         if (t != FIGURE && pressed == null && !g.rotating3D && !g.panning3D) aim(mx, my);
         else if (t != FIGURE && pressed != null && !stroke) aim(mx, my);
         if (t == DECOR && before && key == null) {
            // right after building there is nothing to add to the same facade
            g.viewport3D.render(g.doc, v[0], v[1], v[2], v[3]);
            return;
         }
         update(t);
      }
      if (t == 0 || preview == null || t == DECOR && before) {
         if (t == ROAD || t == WALL || t == COPIES || t == GARDEN || t == WINDOW || t == BRUSH) g.viewport3D.hoveredHit = hover == null ? null : new Viewport3DRenderer.PickHit(hover[0], hover[1], hover[2], 0, 0, 0, 0);
         g.viewport3D.render(g.doc, v[0], v[1], v[2], v[3]);
         return;
      }
      Viewport3DRenderer view = g.viewport3D;
      float zoom = view.zoom, panX = view.panX, panY = view.panY;
      view.keep(g.doc, preview, shift[1], shift[2], v);
      view.hoveredHit = null;
      // frame around everything the tool is about to change
      boolean box = view.hasPreviewBox;
      int[] was = {view.previewMinX, view.previewMinY, view.previewMinZ, view.previewMaxX, view.previewMaxY, view.previewMaxZ};
      int[] b = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
      for (long cell : plan.cells.keySet()) {
         int[] p = {Plan.x(cell) + shift[1], Plan.y(cell), Plan.z(cell) + shift[2]};
         for (int i = 0; i < 3; i++) {
            b[i] = Math.min(b[i], p[i]);
            b[i + 3] = Math.max(b[i + 3], p[i]);
         }
      }
      view.hasPreviewBox = true;
      view.previewMinX = b[0];
      view.previewMinY = b[1];
      view.previewMinZ = b[2];
      view.previewMaxX = b[3];
      view.previewMaxY = b[4];
      view.previewMaxZ = b[5];
      view.render(preview, v[0], v[1], v[2], v[3]);
      view.hasPreviewBox = box;
      view.previewMinX = was[0];
      view.previewMinY = was[1];
      view.previewMinZ = was[2];
      view.previewMaxX = was[3];
      view.previewMaxY = was[4];
      view.previewMaxZ = was[5];
      if (byPoints(t)) for (int[] p : points) {
         float[] at = view.project(preview, p[0] + shift[1] + 0.5F, p[1] + 1, p[2] + shift[2] + 0.5F, v[0], v[1], v[2], v[3]);
         int x = (int)at[0], y = (int)at[1];
         if (!inView(x, y)) continue;
         Gui.drawRect(x - 3, y - 3, x + 3, y + 3, UiTheme.BG_BACKDROP);
         Gui.drawRect(x - 2, y - 2, x + 2, y + 2, UiTheme.ACCENT_AMBER);
      }
      view.zoom = zoom;
      view.panX = panX;
      view.panY = panY;
   }

   /** Line at the bottom of the scene. */
   String caption(String text) {
      if (note != null && tool() != 0) return note;
      if (tool() >= ROAD && preview != null) return NAMES[tool() - ROAD] + "   +" + shift[0] + " блоків" + (shift[1] + shift[2] > 0 || preview.getWidth() != g.doc.getWidth() || preview.getHeight() != g.doc.getHeight() || preview.getLength() != g.doc.getLength() ? "   сцена виросте" : "");
      return text;
   }

   String footer(String text) {
      return rowHint != null ? rowHint : text;
   }

   // ---- panel ----

   private final class Knob {
      int x, y, w, h;
      String hint;
      Supplier<String> text;
      IntConsumer step;
      boolean on;
      Mix mix;
      Supplier<BlockEntry> block;
      java.util.function.Consumer<BlockEntry> pick;

      boolean over(int mx, int my) {
         return mx >= x && my >= y && mx < x + w && my < y + h;
      }

      void press(int mx, int by, boolean click) {
         if (mix != null) {
            int slot = Math.min(Mix.MAX - 1, (mx - x) * Mix.MAX / w);
            if (!click) mix.weigh(slot, by);
            else if (by < 0) mix.remove(slot);
            else if (by > 0) choose("Блок палітри", b -> mix.put(slot, b));
         } else if (pick != null) {
            if (click) choose("Вибір блока", pick);
         } else if (by != 0) step.accept(click && by > 0 && mx < x + w / 3 ? -1 : by);
      }

      void draw(int mx, int my) {
         boolean over = over(mx, my);
         FontRenderer font = AnsFont.get();
         if (over) rowHint = hint;
         if (mix != null) {
            for (int i = 0; i < Mix.MAX; i++) {
               int sx = x + i * w / Mix.MAX, sw = w / Mix.MAX - 1;
               Gui.drawRect(sx, y, sx + sw, y + h, over && mx >= sx && mx <= sx + sw ? UiTheme.BORDER_PIP : UiTheme.BG_CARD);
               if (i >= mix.blocks.size()) {
                  font.drawString("+", sx + (sw - 5) / 2, y + (h - 8) / 2, UiTheme.TEXT_DIM, false);
                  continue;
               }
               int s = Math.min(16, Math.min(sw, h - 2));
               g.drawItemIcon(mix.blocks.get(i), sx + (sw - s) / 2, y, s);
               Gui.drawRect(sx, y + h - 2, sx + Math.max(1, sw * mix.weights.get(i) / 9), y + h, UiTheme.ACCENT_CYAN);
               if (over && mx >= sx && mx <= sx + sw) rowHint = mix.blocks.get(i).getDisplayName() + "  ×" + mix.weights.get(i) + "    ЛКМ  інший    колесо  частка    ПКМ  прибрати";
            }
            return;
         }
         int color = DarkPurpleStyle.plate(x, y, w, h, on ? DarkPurpleStyle.CHOSEN : DarkPurpleStyle.NORMAL, true, over);
         int left = 3;
         if (block != null) {
            int s = Math.min(16, h);
            g.drawItemIcon(block.get(), x + 2, y + (h - s) / 2, s);
            left = s + 4;
         }
         String label = font.trimStringToWidth(text.get(), w - left - 2);
         font.drawString(label, block != null ? x + left : x + (w - font.getStringWidth(label)) / 2, y + (h - 8) / 2, color, false);
      }
   }

   private void choose(String title, java.util.function.Consumer<BlockEntry> to) {
      g.mc.displayGuiScreen(new GuiRegistryBlockPicker((GuiScreen)g, title, GuiRegistryBlockPicker.FilterMode.ALL, "", r -> {
         to.accept(new BlockEntry(r.block, r.meta));
         key = null;
      }));
   }

   private List<Knob> knobs = new ArrayList<>();

   /** @param col 0 whole row, 1 left half, 2 right half */
   private Knob knob(int row, int col, String hint, Supplier<String> text, IntConsumer step) {
      Knob k = new Knob();
      StudioLayout l = g.layout;
      k.x = col == 2 ? l.fieldX + l.fieldW / 2 + 1 : l.fieldX;
      k.y = 81 + row * l.step;
      k.w = col == 0 ? l.fieldW : l.fieldW / 2 - 1;
      k.h = l.step - 2;
      k.hint = hint;
      k.text = text;
      k.step = step;
      knobs.add(k);
      return k;
   }

   private void choice(int row, int col, String[] names, IntSupplier get, IntConsumer set, String hint) {
      knob(row, col, names[get.getAsInt()] + "    " + hint + "    ЛКМ  далі    ПКМ  назад", () -> names[get.getAsInt()], by -> set.accept(Math.floorMod(get.getAsInt() + by, names.length)));
   }

   private void number(int row, int col, String name, IntSupplier get, IntConsumer set, int min, int max, String hint) {
      knob(row, col, hint + "    колесо або ЛКМ / ПКМ", () -> name + " " + get.getAsInt(), by -> set.accept(Math.max(min, Math.min(max, get.getAsInt() + by))));
   }

   private void flag(int row, int col, String name, boolean on, Runnable flip, String hint) {
      knob(row, col, hint, () -> name, by -> flip.run()).on = on;
   }

   private void palette(int row, Mix mix, int along) {
      knob(row, 0, "Додати блок у палітру", null, null).mix = mix;
      choice(row + 1, along, Mix.SPREAD, () -> mix.spread, v -> mix.spread = v, "Як розкидати блоки палітри");
   }

   private void block(int row, int col, String name, Supplier<BlockEntry> get, java.util.function.Consumer<BlockEntry> set, String hint) {
      Knob k = knob(row, col, hint, () -> name, null);
      k.block = get;
      k.pick = set;
   }

   private List<Knob> knobs() {
      knobs = new ArrayList<>();
      switch (tool()) {
         case ROAD:
            choice(0, 0, Roads.TYPES, () -> ROADS.type, ROADS::type, "Вид дороги");
            number(1, 1, "Шир.", () -> ROADS.width, v -> ROADS.width = v, 2, 21, "Ширина проїзду");
            number(1, 2, "Крок", () -> ROADS.step, v -> ROADS.step = v, 3, 32, "Відстань між ліхтарями, деревами й опорами");
            choice(2, 0, Roads.CURBS, () -> ROADS.curb, v -> ROADS.curb = v, "Край дороги");
            choice(3, 0, Roads.SIDES, () -> ROADS.side, v -> ROADS.side = v, "Що ставити обабіч");
            choice(4, 0, Roads.SLOPES, () -> ROADS.slope, v -> ROADS.slope = v, "Як дорога піднімається");
            palette(5, ROADS.mix, 1);
            flag(6, 2, "Плавно", ROADS.smooth, () -> ROADS.smooth = !ROADS.smooth, "Плавні повороти замість прямих кутів");
            break;
         case WALL:
            choice(0, 0, Walls.STYLES, () -> WALLS.style, WALLS::style, "Вид стіни");
            number(1, 1, "Вис.", () -> WALLS.height, v -> WALLS.height = v, 1, 40, "Висота");
            number(1, 2, "Товщ.", () -> WALLS.thick, v -> WALLS.thick = v, 1, 7, "Товщина фортечного муру");
            choice(2, 0, Walls.TOWERS, () -> WALLS.towers, v -> WALLS.towers = v, "Вежі на кутах муру");
            number(3, 1, "Крок", () -> WALLS.step, v -> WALLS.step = v, 2, 24, "Відстань між стовпами");
            flag(3, 2, "Брама", WALLS.gate, () -> WALLS.gate = !WALLS.gate, "Прохід посередині найдовшої сторони");
            palette(4, WALLS.mix, 0);
            break;
         case ROOF:
            choice(0, 0, Roofs.SHAPES, () -> ROOFS.shape, v -> ROOFS.shape = v, "Форма даху");
            choice(1, 0, Roofs.PITCH, () -> ROOFS.pitch, v -> ROOFS.pitch = v, "Нахил");
            choice(2, 0, Roofs.RIDGE, () -> ROOFS.ridge, v -> ROOFS.ridge = v, "Напрям гребеня двосхилого даху");
            number(3, 1, "Звис", () -> ROOFS.eaves, v -> ROOFS.eaves = v, 0, 3, "Наскільки дах виступає за стіни");
            flag(3, 2, "Димар", ROOFS.chimney, () -> ROOFS.chimney = !ROOFS.chimney, "Поставити димар");
            block(4, 1, "Край", () -> ROOFS.trim, b -> ROOFS.trim = b, "Блок для країв даху й фронтону");
            flag(4, 2, "Вікна", ROOFS.dormers, () -> ROOFS.dormers = !ROOFS.dormers, "Мансардні віконця на схилах");
            palette(5, ROOFS.mix, 0);
            break;
         case WINDOW:
            choice(0, 0, Windows.STYLES, () -> WINDOWS.style, v -> WINDOWS.style = v, "Вид вікон");
            number(1, 1, "Шир.", () -> WINDOWS.width, v -> WINDOWS.width = v, 1, 12, "Ширина вікна");
            number(1, 2, "Вис.", () -> WINDOWS.height, v -> WINDOWS.height = v, 1, 12, "Висота вікна");
            number(2, 1, "Між", () -> WINDOWS.gap, v -> WINDOWS.gap = v, 1, 12, "Стіна між вікнами");
            number(2, 2, "Низ", () -> WINDOWS.sill, v -> WINDOWS.sill = v, 1, 12, "Від низу стіни до вікна");
            number(3, 0, "Поверх", () -> WINDOWS.floor, v -> WINDOWS.floor = v, 3, 16, "Висота поверху: через скільки блоків новий ряд");
            block(4, 0, "Скло", () -> WINDOWS.glass, b -> WINDOWS.glass = b, "Блок скла");
            block(5, 0, "Рама", () -> WINDOWS.frame, b -> WINDOWS.frame = b, "Блок підвіконь і рам");
            break;
         case GARDEN:
            choice(0, 0, Garden.KINDS, () -> GARDENS.kind, v -> GARDENS.kind = v, "Що садити");
            number(1, 1, "Коло", () -> GARDENS.radius, v -> GARDENS.radius = v, 0, 24, "Радіус ділянки");
            number(1, 2, "Густо", () -> GARDENS.density, v -> GARDENS.density = v, 1, 5, "Густота");
            number(2, 0, "Розмір", () -> GARDENS.size, v -> GARDENS.size = v, 1, 5, "Розмір дерев, кущів і каменів");
            knob(3, 0, "Розставити й виростити інакше", () -> "Інший варіант", by -> GARDENS.seed += by);
            break;
         case COPIES:
            number(0, 0, "Проміжок", () -> ROWS.gap, v -> ROWS.gap = v, 0, 64, "Відстань між копіями");
            flag(1, 0, "Повертати за лінією", ROWS.turn, () -> ROWS.turn = !ROWS.turn, "Копії повертаються разом із лінією");
            flag(2, 0, "По землі", ROWS.ground, () -> ROWS.ground = !ROWS.ground, "Ставити на землю, а не на висоту лінії");
            flag(3, 0, "Плавна лінія", ROWS.smooth, () -> ROWS.smooth = !ROWS.smooth, "Плавні повороти замість прямих кутів");
            break;
         case DECOR:
            for (int i = 0; i < 8; i++) {
               int n = i;
               flag(i / 2, 1 + i % 2, Decorator.PARTS[i], DECORATOR.parts[i], () -> DECORATOR.parts[n] = !DECORATOR.parts[n], new String[]{
                  "Кам'яний цоколь унизу", "Стовпи на кутах", "Карниз під дахом", "Рами, підвіконня, віконниці", "Балки на поверхах", "Ліхтарі біля дверей і вздовж стін", "Потертий і мохнатий камінь", "Плющ, кущі та квіти"
               }[i]);
            }
            choice(4, 1, Decorator.STYLES, () -> DECORATOR.style, v -> {
               DECORATOR.style = v;
               DECORATOR.ownBase = DECORATOR.ownTrim = DECORATOR.ownBeam = null;
            }, "З чого робити декор (скидає свої блоки)");
            number(4, 2, "Густо", () -> DECORATOR.power, v -> DECORATOR.power = v, 1, 3, "Щільність декору: 1 мало, 3 багато");
            int before4 = knobs.size();
            block(5, 0, "", () -> DECORATOR.ownBase == null ? BlockEntry.parse("minecraft:cobblestone") : DECORATOR.ownBase, b -> DECORATOR.ownBase = b, "Свій блок цоколя");
            block(5, 0, "", () -> DECORATOR.ownTrim == null ? BlockEntry.parse("minecraft:stonebrick") : DECORATOR.ownTrim, b -> DECORATOR.ownTrim = b, "Свій блок карнизів, кутів і рам (потрібні його сходи й плита)");
            block(5, 0, "", () -> DECORATOR.ownBeam == null ? BlockEntry.parse("minecraft:log:1") : DECORATOR.ownBeam, b -> DECORATOR.ownBeam = b, "Свій блок балок");
            block(5, 0, "", () -> DECORATOR.ownLight == null ? BlockEntry.parse("minecraft:glowstone") : DECORATOR.ownLight, b -> DECORATOR.ownLight = b, "Блок ліхтарів");
            // the four blocks share one row, the panel has no room for two on a small screen
            for (int i = 0; i < 4; i++) {
               Knob k = knobs.get(before4 + i);
               k.x += i * g.layout.fieldW / 4;
               k.w = g.layout.fieldW / 4 - 1;
            }
            flag(6, 0, before ? "До" : "Після", before, () -> before = !before, "Порівняти: будівля до і після декору");
            break;
         case BRUSH:
            number(0, 1, "Розм.", () -> size, v -> size = v, 1, 15, "Розмір пензля");
            flag(0, 2, ball ? "Куля" : "Куб", false, () -> ball = !ball, "Форма пензля");
            flag(1, 0, repaint ? "Перефарбувати" : "Додавати блоки", repaint, () -> repaint = !repaint, "Додавати нові блоки чи міняти наявні");
            ownPalette(2);
            break;
         case FIGURE:
            choice(0, 0, Figure.SHAPES, () -> FIGURES.shape, v -> FIGURES.shape = v, "Фігура: потягни по сцені, Ctrl  висота");
            knob(1, 1, "Висота фігури, якщо її не задано Ctrl", () -> tall == 0 ? "Вис. сама" : "Вис. " + tall, by -> tall = Math.max(0, Math.min(128, tall + by)));
            flag(1, 2, "Порожня", FIGURES.hollow, () -> FIGURES.hollow = !FIGURES.hollow, "Лише оболонка завтовшки 1 блок");
            ownPalette(2);
            break;
         default:
      }
      return knobs;
   }

   private void ownPalette(int row) {
      flag(row, 0, ownMix ? "Палітра" : "Обраний блок", ownMix, () -> ownMix = !ownMix, "Малювати обраним блоком чи палітрою з кількох");
      if (ownMix) palette(row + 1, OWN, 0);
   }

   void drawPanel(int mx, int my) {
      for (Knob k : knobs()) k.draw(mx, my);
   }
}
