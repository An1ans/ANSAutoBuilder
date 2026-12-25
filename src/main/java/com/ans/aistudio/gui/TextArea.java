package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;

/** A text box with several wrapped lines; the game itself only has one-line fields. */
final class TextArea {
   private static final int LINE = 10;
   private final FontRenderer font;
   private final int limit;
   int x, y, w, h;
   boolean focused = true;
   private String text = "";
   private int cursor;
   private boolean all;
   private int first;

   TextArea(FontRenderer font, int limit) {
      this.font = font;
      this.limit = limit;
   }

   void place(int x, int y, int w, int h) {
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
   }

   String text() {
      return text;
   }

   void set(String value) {
      text = value.length() > limit ? value.substring(0, limit) : value;
      cursor = text.length();
      all = false;
   }

   void insert(String value) {
      StringBuilder clean = new StringBuilder();
      for (char c : value.replace('\t', ' ').replace("\r", "").toCharArray()) if (c == '\n' || ChatAllowedCharacters.isAllowedCharacter(c)) clean.append(c);
      if (all) set("");
      String part = clean.substring(0, Math.min(clean.length(), limit - text.length()));
      text = text.substring(0, cursor) + part + text.substring(cursor);
      cursor += part.length();
   }

   /** Start offsets of the wrapped lines. */
   private List<Integer> lines() {
      List<Integer> starts = new ArrayList<>();
      int from = 0;
      starts.add(0);
      while (from < text.length()) {
         int newline = text.indexOf('\n', from), end = newline < 0 ? text.length() : newline;
         int fits = from + font.trimStringToWidth(text.substring(from, end), w - 8).length();
         if (fits >= end) {
            if (newline < 0) break;
            from = newline + 1;
         } else {
            int space = text.lastIndexOf(' ', fits);
            from = space > from ? space + 1 : Math.max(from + 1, fits);
         }
         starts.add(from);
      }
      return starts;
   }

   private int row(List<Integer> starts, int position) {
      int row = 0;
      while (row + 1 < starts.size() && starts.get(row + 1) <= position) row++;
      return row;
   }

   private String line(List<Integer> starts, int row) {
      return text.substring(starts.get(row), row + 1 < starts.size() ? starts.get(row + 1) : text.length()).replace("\n", "");
   }

   void draw(String placeholder) {
      DarkPurpleStyle.well(x, y, w, h, focused);
      List<Integer> starts = lines();
      int rows = Math.max(1, (h - 3) / LINE), at = row(starts, cursor);
      first = Math.max(0, Math.min(first, starts.size() - rows));
      if (at < first) first = at;
      if (at >= first + rows) first = at - rows + 1;
      if (text.isEmpty()) font.drawString(font.trimStringToWidth(placeholder, w - 12), x + 7, y + 3, UiTheme.TEXT_DIM);
      for (int i = 0; i < rows && first + i < starts.size(); i++) {
         String line = line(starts, first + i);
         if (all) Gui.drawRect(x + 3, y + 2 + i * LINE, x + 5 + font.getStringWidth(line), y + 11 + i * LINE, DarkPurpleStyle.SELECTED);
         font.drawString(line, x + 4, y + 3 + i * LINE, UiTheme.TEXT_PRIMARY);
      }
      if (focused && System.currentTimeMillis() / 500 % 2 == 0) {
         int cx = x + 4 + font.getStringWidth(text.substring(starts.get(at), cursor).replace("\n", "")), cy = y + 2 + (at - first) * LINE;
         Gui.drawRect(cx, cy, cx + 1, cy + 10, UiTheme.ACCENT_CYAN);
      }
   }

   boolean click(int mx, int my) {
      focused = mx >= x && my >= y && mx < x + w && my < y + h;
      if (focused) {
         all = false;
         List<Integer> starts = lines();
         int row = Math.min(starts.size() - 1, first + Math.max(0, my - y - 2) / LINE);
         cursor = starts.get(row) + font.trimStringToWidth(line(starts, row), Math.max(0, mx - x - 3)).length();
      }
      return focused;
   }

   /** @return false for keys the owner should look at (Enter, arrows past the edge) */
   boolean key(char c, int key) {
      if (!focused) return false;
      boolean ctrl = GuiScreen.isCtrlKeyDown();
      if (ctrl && key == 30) {
         all = !text.isEmpty();
      } else if (ctrl && (key == 46 || key == 45)) {
         GuiScreen.setClipboardString(text);
         if (key == 45) set("");
      } else if (ctrl && key == 47) {
         insert(GuiScreen.getClipboardString());
      } else if (key == 14 || key == 211) {
         if (all) set("");
         else if (key == 14 && cursor > 0) text = text.substring(0, cursor - 1) + text.substring(cursor--);
         else if (key == 211 && cursor < text.length()) text = text.substring(0, cursor) + text.substring(cursor + 1);
      } else if (key == 203) {
         cursor = Math.max(0, cursor - 1);
      } else if (key == 205) {
         cursor = Math.min(text.length(), cursor + 1);
      } else if (key == 199) {
         cursor = 0;
      } else if (key == 207) {
         cursor = text.length();
      } else if (key == 200 || key == 208) {
         List<Integer> starts = lines();
         int row = row(starts, cursor), next = row + (key == 200 ? -1 : 1);
         if (next < 0 || next >= starts.size()) return false;
         cursor = starts.get(next) + Math.min(cursor - starts.get(row), line(starts, next).length());
      } else if (key == 28 && GuiScreen.isShiftKeyDown()) {
         insert("\n");
      } else if (!ctrl && key != 28 && ChatAllowedCharacters.isAllowedCharacter(c)) {
         insert(String.valueOf(c));
      } else {
         return false;
      }
      if (key != 30 || !ctrl) all = false;
      return true;
   }
}
