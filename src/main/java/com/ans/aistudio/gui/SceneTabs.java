package com.ans.aistudio.gui;

import com.ans.aistudio.core.Scenes;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/** The strip of open schemes above the 3D view: tabs with a cross, "+" and "bring back the closed one". */
final class SceneTabs {
   static final int HEIGHT = 17;
   private static final int SIDE = 15;
   /** What is under the mouse when it is not a tab. */
   private static final int NOTHING = -1, NEW = -2, REOPEN = -3, BACK = -4, FORWARD = -5;

   private final GuiAnsStudio studio;
   private int x, y, w, size, visible, first, active = -1;

   SceneTabs(GuiAnsStudio studio) {
      this.studio = studio;
   }

   private boolean scrolls() {
      return visible < Scenes.get().tabs().size();
   }

   private int left() {
      return x + (scrolls() ? SIDE : 0);
   }

   private int right() {
      return left() + Math.min(visible, Scenes.get().tabs().size()) * size + (scrolls() ? SIDE : 0);
   }

   private void layout(int x, int y, int w) {
      this.x = x;
      this.y = y;
      this.w = w;
      int count = Scenes.get().tabs().size(), room = w - 2 * SIDE - 2;
      size = Math.min(118, room / count);
      visible = count;
      if (size < 62) {
         room -= 2 * SIDE;
         visible = Math.max(1, Math.min(count, room / 62));
         size = room / visible;
      }
      int now = Scenes.get().activeIndex();
      if (now != active) {
         active = now;
         first = Math.max(now - visible + 1, Math.min(first, now));
      }
      first = Math.max(0, Math.min(count - visible, first));
   }

   private int at(int mx, int my) {
      if (my < y || my >= y + HEIGHT - 1 || mx < x || mx >= x + w) return NOTHING;
      int end = right();
      if (mx >= end) return mx < end + SIDE ? NEW : mx < end + 2 * SIDE && Scenes.get().hasClosed() ? REOPEN : NOTHING;
      if (scrolls() && mx < x + SIDE) return BACK;
      if (scrolls() && mx >= end - SIDE) return FORWARD;
      return first + (mx - left()) / size;
   }

   private boolean cross(int tab, int mx) {
      return mx >= left() + (tab - first + 1) * size - 14;
   }

   boolean click(int mx, int my, int button) {
      int hit = at(mx, my);
      if (hit == NOTHING) return w > 0 && my >= y && my < y + HEIGHT && mx >= x && mx < x + w;
      if (hit >= 0 && (button == 2 || button == 0 && cross(hit, mx))) studio.closeScene(hit);
      else if (button != 0) return true;
      else if (hit >= 0) studio.showScene(hit);
      else if (hit == NEW) studio.askNewScene();
      else if (hit == REOPEN) studio.reopenScene();
      else wheel(mx, my, hit == BACK ? -1 : 1);
      return true;
   }

   boolean wheel(int mx, int my, int by) {
      if (at(mx, my) == NOTHING) return false;
      first = Math.max(0, Math.min(Scenes.get().tabs().size() - visible, first + by));
      return true;
   }

   void draw(int x, int y, int w, int mx, int my) {
      layout(x, y, w);
      Gui.drawRect(x, y, x + w, y + HEIGHT, UiTheme.BG_PANEL);
      Gui.drawRect(x, y + HEIGHT - 1, x + w, y + HEIGHT, UiTheme.BORDER_SUBTLE);
      List<Scenes.Scene> tabs = Scenes.get().tabs();
      FontRenderer font = com.ans.autobuilder.client.gui.AnsFont.get();
      int hit = at(mx, my);
      for (int i = 0; i < visible; i++) {
         int tab = first + i, at = left() + i * size;
         boolean now = tab == active, over = tab == hit;
         Gui.drawRect(at, y + 1, at + size - 1, y + HEIGHT - (now ? 0 : 1), now ? DarkPurpleStyle.SELECTED : over ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
         if (now) Gui.drawRect(at, y, at + size - 1, y + 2, UiTheme.ACCENT_CYAN);
         font.drawString(font.trimStringToWidth(tabs.get(tab).title(), size - 20), at + 5, y + 5, now ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED, false);
         boolean danger = over && cross(tab, mx);
         font.drawString("×", at + size - 11, y + 5, danger ? UiTheme.ACCENT_RED : now || over ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_DIM, false);
      }
      if (scrolls()) {
         side("‹", x, first > 0, hit == BACK);
         side("›", right() - SIDE, first + visible < tabs.size(), hit == FORWARD);
      }
      side("+", right(), true, hit == NEW);
      if (Scenes.get().hasClosed()) {
         int at = right() + SIDE;
         if (hit == REOPEN) Gui.drawRect(at, y + 1, at + SIDE - 1, y + HEIGHT - 1, DarkPurpleStyle.ROW);
         UiTheme.icon(12, at + 1, y + 2, hit == REOPEN ? UiTheme.ACCENT_CYAN : UiTheme.TEXT_MUTED);
      }
   }

   private void side(String text, int at, boolean on, boolean over) {
      if (over && on) Gui.drawRect(at, y + 1, at + SIDE - 1, y + HEIGHT - 1, DarkPurpleStyle.ROW);
      DarkPurpleStyle.label(text, at, y + 1, SIDE, HEIGHT - 2, !on ? UiTheme.TEXT_DIM : over ? UiTheme.ACCENT_CYAN : UiTheme.TEXT_PRIMARY);
   }

   void tip(int mx, int my) {
      int hit = at(mx, my);
      if (hit == NOTHING) return;
      String text;
      if (hit >= 0) text = cross(hit, mx) ? "Закрити  ·  Ctrl+W. Схему можна повернути" : Scenes.get().tabs().get(hit).title();
      else text = hit == NEW ? "Нова вкладка  ·  Ctrl+T" : hit == REOPEN ? "Повернути «" + Scenes.get().lastClosed() + "»  ·  Ctrl+Shift+T" : hit == BACK ? "Лівіше" : "Правіше";
      UiTheme.tip(mx, my + 26, studio.width, studio.height, text);
   }
}
