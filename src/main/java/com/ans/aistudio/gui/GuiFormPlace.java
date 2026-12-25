package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.SceneMerge;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/**
 * Shows a form inside the open scene; the player moves, turns and scales it with the gizmo, then confirms.
 * The scene changes only on "Add", and the last added form can be taken up again.
 */
final class GuiFormPlace extends GuiScreen {
   private static final int ADD = 0, CANCEL = 1, TURN = 2, OVER = 3, MOVE = 10, SPOT = 20, FIT = 30;
   /** The last added form, kept so it can be moved again while the scene stays as it was left. */
   private static final class Placed {
      StudioDocument scene, original;
      StudioDocument.Snapshot before;
      long after;
      int[] at;
      int turns;
      double scale;
      boolean over;
   }

   private static Placed last;
   private static final int NONE = -1, X = 0, Y = 1, Z = 2, GROUND = 3, RING = 4, SIZE = 5;
   private static final int[] COLORS = {0xFFFF5A5A, 0xFF5AE07A, 0xFF5A9CFF, 0xFFFFD24A, 0xFFC58BFF, 0xFFFFFFFF};
   private final GuiAnsStudio studio;
   /** What the preview is built on: the scene itself, or how it was before the form that is being moved again. */
   private final StudioDocument scene;
   private final Placed again;
   private final StudioDocument original;
   private StudioDocument form;
   private int turns, hover = NONE, drag = NONE, turnedBy;
   private double scale = 1, startScale, startReach, startAngle, slide;
   private int[] startAt;
   private final Viewport3DRenderer view = new Viewport3DRenderer();
   private final int[] at = new int[3];
   private int[] used;
   private boolean over;
   private StudioDocument shown;
   private int side, lastX, lastY, held = -1;
   private double slideX, slideZ;

   GuiFormPlace(GuiAnsStudio studio, StudioDocument form) {
      this.studio = studio;
      this.scene = studio.document();
      this.again = null;
      this.original = this.form = form;
      used = SceneMerge.used(scene);
      view.cinematic = true;
      spot(used == null ? 0 : 2);
   }

   private GuiFormPlace(GuiAnsStudio studio, Placed again) {
      this.studio = studio;
      this.again = again;
      this.scene = again.scene.copy();
      scene.restoreSnapshot(again.before);
      this.original = again.original;
      this.turns = again.turns;
      this.scale = again.scale;
      this.over = again.over;
      System.arraycopy(again.at, 0, at, 0, 3);
      used = SceneMerge.used(scene);
      view.cinematic = true;
      shape();
   }

   /** The last added form can be moved again while nothing else was changed after it. */
   static boolean canReopen(StudioDocument doc) {
      return last != null && last.scene == doc && last.after == doc.revision();
   }

   static GuiFormPlace reopen(GuiAnsStudio studio) {
      return new GuiFormPlace(studio, last);
   }

   /** The form from the original at the current size and turn, so neither adds up errors. */
   private void shape() {
      form = original.copy();
      if (scale != 1) form.scaleFromSnapshot(form.createSnapshot(), (int)Math.round(original.getWidth() * scale), (int)Math.round(original.getHeight() * scale), (int)Math.round(original.getLength() * scale));
      for (int i = 0; i < turns; i++) form.rotateY90();
      refresh();
   }

   /** 0 centre, 1 left, 2 right, 3 in front, 4 on top. */
   private void spot(int where) {
      int[] u = used == null ? new int[]{0, 0, 0, scene.getWidth() - 1, 0, scene.getLength() - 1} : used;
      at[0] = where == 1 ? u[0] - form.getWidth() - 1 : where == 2 ? u[3] + 2 : (u[0] + u[3] + 1 - form.getWidth()) / 2;
      at[1] = where == 4 && used != null ? u[4] + 1 : u[1];
      at[2] = where == 3 ? u[5] + 2 : (u[2] + u[5] + 1 - form.getLength()) / 2;
      refresh();
   }

   private void refresh() {
      shown = SceneMerge.merge(scene, form, at[0], at[1], at[2], over);
      if (shown == null) return;
      view.hasPreviewBox = true;
      view.previewMinX = at[0] - Math.min(0, at[0]);
      view.previewMinY = at[1] - Math.min(0, at[1]);
      view.previewMinZ = at[2] - Math.min(0, at[2]);
      view.previewMaxX = view.previewMinX + form.getWidth() - 1;
      view.previewMaxY = view.previewMinY + form.getHeight() - 1;
      view.previewMaxZ = view.previewMinZ + form.getLength() - 1;
   }

   private void button(int id, int x, int y, int w, int h, String text, int kind) {
      UiTheme.FlatButton button = new UiTheme.FlatButton(id, x, y, w, h, text, UiTheme.ACCENT_CYAN);
      button.kind = kind;
      button.active = id == OVER && over;
      buttonList.add(button);
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      buttonList.clear();
      side = Math.max(118, Math.min(170, width * 28 / 100));
      int x = width - side + 6, w = side - 12, row = Math.max(14, Math.min(21, (height - 114) / 9)), y = 44, half = (w - 2) / 2;
      for (int i = 0; i < 3; i++, y += row) {
         button(MOVE + i * 2, x, y, 20, row - 2, "−", 0);
         button(MOVE + i * 2 + 1, x + w - 20, y, 20, row - 2, "+", 0);
      }
      button(TURN, x, y, w, row - 2, "Повернути на 90°", 0);
      y += row + 10;
      String[] spots = {"Ліворуч", "Праворуч", "Спереду", "Зверху"};
      for (int i = 0; i < 4; i++) button(SPOT + 1 + i, x + i % 2 * (half + 2), y + i / 2 * row, half, row - 2, spots[i], 0);
      y += 2 * row;
      button(SPOT, x, y, w, row - 2, "По центру", 0);
      y += row;
      button(OVER, x, y, w, row - 2, over ? "Перекривати блоки: так" : "Перекривати блоки: ні", 0);
      button(FIT, x, y + row, w, row - 2, "Показати все", 0);
      button(ADD, x, height - 58, w, 19, "Додати", 3);
      button(CANCEL, x, height - 37, w, 17, "Скасувати", 0);
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      int id = button.id;
      if (id == CANCEL) mc.displayGuiScreen(studio);
      else if (id == ADD) add();
      else if (id == TURN) turn();
      else if (id == FIT) view.fit();
      else if (id == OVER) {
         over = !over;
         refresh();
         initGui();
      } else if (id >= SPOT) spot(id - SPOT);
      else move((id - MOVE) / 2, (id - MOVE) % 2 == 0 ? -1 : 1);
   }

   private void add() {
      if (shown == null) return;
      StudioDocument real = again == null ? scene : again.scene;
      if (again != null) {
         if (!canReopen(real)) return;
         real.undo();
      }
      StudioDocument.Snapshot before = real.createSnapshot();
      if (!SceneMerge.apply(real, form, at[0], at[1], at[2], over)) return;
      Placed p = new Placed();
      p.scene = real;
      p.original = original;
      p.before = before;
      p.after = real.revision();
      p.at = at.clone();
      p.turns = turns;
      p.scale = scale;
      p.over = over;
      last = p;
      mc.displayGuiScreen(studio);
      studio.showEditor("Додано до схеми: " + form.getName() + ". Ctrl+Z прибере");
   }

   private void turn() {
      int w = form.getWidth(), l = form.getLength();
      turns = (turns + 1) % 4;
      at[0] += (w - l) / 2;
      at[2] += (l - w) / 2;
      shape();
   }

   private void move(int axis, int by) {
      at[axis] += isShiftKeyDown() ? by * 8 : by;
      refresh();
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(studio);
      else if (key == 28 || key == 156) add();
      else if (key == 19) turn();
      else if (key == 203 || key == 205) move(0, key == 203 ? -1 : 1);
      else if (key == 200 || key == 208) move(2, key == 200 ? -1 : 1);
      else if (key == 201 || key == 209) move(1, key == 201 ? 1 : -1);
   }

   private float[] screen(double x, double y, double z) {
      return view.project(shown, (float)x, (float)y, (float)z, 0, 18, width - side, height - 36);
   }

   private double[] centre() {
      return new double[]{view.previewMinX + form.getWidth() * 0.5, view.previewMinY + form.getHeight() * 0.5, view.previewMinZ + form.getLength() * 0.5};
   }

   /** Arrow length in blocks: a bit past the form's own side. */
   private double reach(int axis) {
      return Math.max(3, (axis == X ? form.getWidth() : axis == Y ? form.getHeight() : form.getLength()) * 0.5 + 3);
   }

   private double ring() {
      return Math.max(form.getWidth(), form.getLength()) * 0.5 + 1.5;
   }

   private static double distance(int mx, int my, float[] a, float[] b) {
      double x = b[0] - a[0], y = b[1] - a[1], t = x * x + y * y < 0.01 ? 0 : Math.max(0, Math.min(1, ((mx - a[0]) * x + (my - a[1]) * y) / (x * x + y * y)));
      return Math.hypot(mx - a[0] - x * t, my - a[1] - y * t);
   }

   private float[] tip(int axis) {
      double[] c = centre();
      c[axis] += reach(axis);
      return screen(c[0], c[1], c[2]);
   }

   /** The four size knobs on the top corners. */
   private float[] corner(int i) {
      return screen(view.previewMinX + (i & 1) * form.getWidth(), view.previewMinY + form.getHeight(), view.previewMinZ + (i >> 1) * form.getLength());
   }

   private float[] ringPoint(int i) {
      double[] c = centre();
      double a = Math.PI * 2 * i / 48;
      return screen(c[0] + Math.cos(a) * ring(), view.previewMinY, c[2] + Math.sin(a) * ring());
   }

   private float[] plane(int i) {
      double[] c = centre();
      double lo = 0.25, hi = 0.55, u = i == 1 || i == 2 ? hi : lo, v = i >= 2 ? hi : lo;
      return screen(c[0] + reach(X) * u, c[1], c[2] + reach(Z) * v);
   }

   private int handle(int mx, int my) {
      if (shown == null || mx >= width - side || my < 18 || my >= height - 17) return NONE;
      for (int i = 0; i < 4; i++) {
         float[] p = corner(i);
         if (Math.hypot(mx - p[0], my - p[1]) < 6) return SIZE;
      }
      float[] c = screen(centre()[0], centre()[1], centre()[2]);
      int best = NONE;
      double near = 6;
      for (int axis = X; axis <= Z; axis++) {
         double d = distance(mx, my, c, tip(axis));
         if (d < near) {
            near = d;
            best = axis;
         }
      }
      if (best != NONE) return best;
      // inside the ground square: on the same side of all four edges
      int sides = 0;
      for (int i = 0; i < 4; i++) {
         float[] a = plane(i), b = plane((i + 1) % 4);
         sides += (b[0] - a[0]) * (my - a[1]) - (b[1] - a[1]) * (mx - a[0]) > 0 ? 1 : -1;
      }
      if (Math.abs(sides) == 4) return GROUND;
      for (int i = 0; i < 48; i++) if (distance(mx, my, ringPoint(i), ringPoint(i + 1)) < 5) return RING;
      return NONE;
   }

   /** Mouse movement along the ground, in blocks: undoes the camera's turn and tilt. */
   private double[] ground(double dx, double dy) {
      float[] a = screen(0, 0, 0), b = screen(1, 0, 0), c = screen(0, 0, 1);
      double ax = b[0] - a[0], ay = b[1] - a[1], cx = c[0] - a[0], cy = c[1] - a[1], det = ax * cy - ay * cx;
      return Math.abs(det) < 0.01 ? new double[2] : new double[]{(dx * cy - dy * cx) / det, (dy * ax - dx * ay) / det};
   }

   private double angle(int mx, int my) {
      float[] c = screen(centre()[0], view.previewMinY, centre()[2]);
      double[] g = ground(mx - c[0], my - c[1]);
      return Math.atan2(g[1], g[0]);
   }

   private void slideGround(int x, int y) {
      double[] by = ground(x - lastX, y - lastY);
      slideX += by[0];
      slideZ += by[1];
      int mx = (int)slideX, mz = (int)slideZ;
      if (mx == 0 && mz == 0) return;
      slideX -= mx;
      slideZ -= mz;
      at[0] += Math.max(-64, Math.min(64, mx));
      at[2] += Math.max(-64, Math.min(64, mz));
      refresh();
   }

   @Override
   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      held = x < width - side ? button : -1;
      lastX = x;
      lastY = y;
      slideX = slideZ = slide = 0;
      drag = button == 0 ? handle(x, y) : NONE;
      if (drag == NONE) return;
      startAt = at.clone();
      startScale = scale;
      turnedBy = 0;
      float[] c = screen(centre()[0], centre()[1], centre()[2]);
      startReach = Math.max(8, Math.hypot(x - c[0], y - c[1]));
      startAngle = angle(x, y);
   }

   @Override
   protected void mouseMovedOrUp(int x, int y, int button) {
      super.mouseMovedOrUp(x, y, button);
      if (button >= 0) {
         held = -1;
         drag = NONE;
      }
   }

   @Override
   protected void mouseClickMove(int x, int y, int button, long time) {
      if (drag != NONE && shown != null) {
         drag(x, y);
      } else if (held == 1 && shown != null) {
         slideGround(x, y);
      } else if (held == 0) {
         view.yaw += (x - lastX) * 0.65F;
         view.pitch = Viewport3DRenderer.orbit(view.pitch + (y - lastY) * 0.65F);
      } else if (held == 2) {
         view.panX += x - lastX;
         view.panY += y - lastY;
      }
      lastX = x;
      lastY = y;
   }

   private void drag(int x, int y) {
      if (drag == GROUND) slideGround(x, y);
      else if (drag == RING) {
         int quarters = (int)Math.round((angle(x, y) - startAngle) / (Math.PI / 2));
         while (((quarters - turnedBy) % 4 + 4) % 4 != 0) {
            turn();
            turnedBy++;
         }
         turnedBy = quarters;
      } else if (drag == SIZE) {
         float[] c = screen(centre()[0], centre()[1], centre()[2]);
         double next = Math.max(0.25, Math.min(4, Math.round(startScale * Math.hypot(x - c[0], y - c[1]) / startReach * 4) / 4.0));
         if (next != scale) {
            int w = form.getWidth(), h = form.getHeight(), l = form.getLength();
            scale = next;
            shape();
            // grows around its middle, stays on its floor
            at[0] += (w - form.getWidth()) / 2;
            at[2] += (l - form.getLength()) / 2;
            refresh();
         }
      } else {
         float[] a = screen(0, 0, 0), b = screen(drag == X ? 1 : 0, drag == Y ? 1 : 0, drag == Z ? 1 : 0);
         double ax = b[0] - a[0], ay = b[1] - a[1], length = ax * ax + ay * ay;
         if (length < 1) return;
         slide += ((x - lastX) * ax + (y - lastY) * ay) / length;
         int by = (int)slide;
         if (by == 0) return;
         slide -= by;
         at[drag] += Math.max(-64, Math.min(64, by));
         refresh();
      }
   }

   private static void line(float[] a, float[] b, int color, float thick) {
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glLineWidth(thick);
      GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, (color >>> 24) / 255F);
      GL11.glBegin(GL11.GL_LINES);
      GL11.glVertex2f(a[0], a[1]);
      GL11.glVertex2f(b[0], b[1]);
      GL11.glEnd();
      GL11.glEnable(GL11.GL_TEXTURE_2D);
      GL11.glColor4f(1, 1, 1, 1);
      GL11.glLineWidth(1);
   }

   private static void dot(float[] p, int r, int color) {
      drawRect((int)p[0] - r - 1, (int)p[1] - r - 1, (int)p[0] + r + 1, (int)p[1] + r + 1, 0xC0000000);
      drawRect((int)p[0] - r, (int)p[1] - r, (int)p[0] + r, (int)p[1] + r, color);
   }

   private void gizmo(int mx, int my, FontRenderer font) {
      int hot = drag != NONE ? drag : handle(mx, my);
      hover = hot;
      for (int i = 0; i < 48; i++) line(ringPoint(i), ringPoint(i + 1), hot == RING ? 0xFFFFFFFF : COLORS[RING], hot == RING ? 5 : 3);
      for (int i = 0; i < 4; i++) line(plane(i), plane((i + 1) % 4), hot == GROUND ? 0xFFFFFFFF : COLORS[GROUND], hot == GROUND ? 5 : 3);
      float[] c = screen(centre()[0], centre()[1], centre()[2]);
      for (int axis = X; axis <= Z; axis++) {
         float[] t = tip(axis);
         line(c, t, hot == axis ? 0xFFFFFFFF : COLORS[axis], hot == axis ? 6 : 4);
         dot(t, hot == axis ? 4 : 3, hot == axis ? 0xFFFFFFFF : COLORS[axis]);
      }
      for (int i = 0; i < 4; i++) dot(corner(i), hot == SIZE ? 4 : 3, hot == SIZE ? 0xFFFFD24A : 0xFFFFFFFF);
      if (hot == NONE) return;
      String what = hot == GROUND ? "Вбік " + at[0] + ", вперед " + at[2] : hot == RING ? "Поворот " + turns * 90 + "°" : hot == SIZE ? "Розмір ×" + scale
            : (hot == X ? "Вбік " : hot == Y ? "Вгору " : "Вперед ") + at[hot] + (drag == hot ? " (" + (at[hot] >= startAt[hot] ? "+" : "") + (at[hot] - startAt[hot]) + ")" : "");
      int w = font.getStringWidth(what) + 8, tx = Math.max(2, Math.min(mx + 10, width - side - w - 2)), ty = Math.max(20, my - 16);
      drawRect(tx, ty, tx + w, ty + 13, UiTheme.BG_HEADER);
      font.drawString(what, tx + 4, ty + 2, UiTheme.TEXT_PRIMARY);
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) view.zoom = Math.max(0.25F, Math.min(8.0F, view.zoom * (wheel > 0 ? 1.15F : 0.87F)));
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      FontRenderer font = AnsFont.get();
      DarkPurpleStyle.backdrop(width, height);
      if (shown == null) DarkPurpleStyle.label("Сцена вийде завеликою. Посунь форму ближче", 0, height / 2 - 6, width - side, 12, UiTheme.ACCENT_RED);
      else view.render(shown, 0, 18, width - side, height - 36);
      ((GuiButton)buttonList.get(buttonList.size() - 2)).enabled = shown != null;
      if (shown != null) gizmo(mx, my, font);
      drawRect(0, 0, width, 18, UiTheme.BG_HEADER);
      drawRect(width - side, 18, width, height - 17, UiTheme.BG_PANEL);
      drawRect(0, height - 17, width, height, UiTheme.BG_HEADER);
      font.drawString(font.trimStringToWidth("Додати до схеми «" + scene.getName() + "»", width - 12), 6, 5, UiTheme.TEXT_PRIMARY);
      int x = width - side + 6, w = side - 12, row = Math.max(14, Math.min(21, (height - 114) / 9));
      font.drawString(font.trimStringToWidth(form.getName(), w), x, 22, UiTheme.ACCENT_CYAN);
      font.drawString("Положення", x, 33, UiTheme.TEXT_DIM);
      for (int i = 0; i < 3; i++) DarkPurpleStyle.label((i == 0 ? "Вбік " : i == 1 ? "Вгору " : "Вперед ") + at[i], x + 20, 44 + i * row, w - 40, row - 2, UiTheme.TEXT_PRIMARY);
      font.drawString("Поставити", x, 44 + 4 * row + 1, UiTheme.TEXT_DIM);
      if (shown != null) font.drawString(shown.getWidth() + "×" + shown.getHeight() + "×" + shown.getLength(), 6, height - 29, UiTheme.TEXT_MUTED);
      super.drawScreen(mx, my, partial);
      font.drawString(font.trimStringToWidth("Тягни стрілки, квадрат, кільце, кути (розмір). Інше місце: крутити. Стрілки, R, Enter", width - 12), 6, height - 12, UiTheme.TEXT_MUTED);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
