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

/** Shows a form inside the open scene; the player moves and turns it, then confirms. The scene changes only on "Add". */
final class GuiFormPlace extends GuiScreen {
   private static final int ADD = 0, CANCEL = 1, TURN = 2, OVER = 3, MOVE = 10, SPOT = 20, FIT = 30;
   private final GuiAnsStudio studio;
   private final StudioDocument scene, form;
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
      this.form = form;
      used = SceneMerge.used(scene);
      view.cinematic = true;
      spot(used == null ? 0 : 2);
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
      if (!SceneMerge.apply(scene, form, at[0], at[1], at[2], over)) return;
      mc.displayGuiScreen(studio);
      studio.showEditor("Додано до схеми: " + form.getName() + ". Ctrl+Z прибере");
   }

   private void turn() {
      int w = form.getWidth(), l = form.getLength();
      form.rotateY90();
      at[0] += (w - l) / 2;
      at[2] += (l - w) / 2;
      refresh();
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

   @Override
   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      held = x < width - side ? button : -1;
      lastX = x;
      lastY = y;
      slideX = slideZ = 0;
   }

   @Override
   protected void mouseClickMove(int x, int y, int button, long time) {
      if (held == 1 && shown != null) {
         // Along the ground: undo the camera's turn and tilt.
         float[] a = view.project(shown, 0, 0, 0, 0, 18, width - side, height - 36), b = view.project(shown, 1, 0, 0, 0, 18, width - side, height - 36), c = view.project(shown, 0, 0, 1, 0, 18, width - side, height - 36);
         double ax = b[0] - a[0], ay = b[1] - a[1], cx = c[0] - a[0], cy = c[1] - a[1], det = ax * cy - ay * cx, dx = x - lastX, dy = y - lastY;
         if (Math.abs(det) > 0.01) {
            slideX += (dx * cy - dy * cx) / det;
            slideZ += (dy * ax - dx * ay) / det;
            int mx = (int)slideX, mz = (int)slideZ;
            if (mx != 0 || mz != 0) {
               slideX -= mx;
               slideZ -= mz;
               at[0] += Math.max(-64, Math.min(64, mx));
               at[2] += Math.max(-64, Math.min(64, mz));
               refresh();
            }
         }
      } else if (held == 0) {
         view.yaw += (x - lastX) * 0.65F;
         view.pitch = Math.max(-89.0F, Math.min(89.0F, view.pitch + (y - lastY) * 0.65F));
      } else if (held == 2) {
         view.panX += x - lastX;
         view.panY += y - lastY;
      }
      lastX = x;
      lastY = y;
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
      font.drawString(font.trimStringToWidth("ПКМ тягнути: посунути   Стрілки, PgUp/PgDn (Shift ×8)   R поворот   Enter додати", width - 12), 6, height - 12, UiTheme.TEXT_MUTED);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
