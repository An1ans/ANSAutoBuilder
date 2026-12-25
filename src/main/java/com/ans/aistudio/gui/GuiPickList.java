package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Choose one thing from a searchable list: a prompt, a model, a schematic. */
final class GuiPickList extends GuiScreen {
   private static final int ROW = 23;

   static final class Row {
      final String title, detail;
      /** Null makes the row a heading. */
      final Runnable pick;
      final Runnable delete;
      int color;

      Row(String title, String detail, Runnable pick, Runnable delete) {
         this.title = title;
         this.detail = detail;
         this.pick = pick;
         this.delete = delete;
      }
   }

   private final GuiScreen parent;
   private final String title;
   private final List<Row> rows;
   private List<Row> shown = new ArrayList<>();
   private GuiTextField search;
   private Row armed;
   private int x, y, w, h, scroll;

   GuiPickList(GuiScreen parent, String title, List<Row> rows) {
      this.parent = parent;
      this.title = title;
      this.rows = rows;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      w = Math.min(420, width - 12);
      h = Math.min(330, height - 10);
      x = (width - w) / 2;
      y = (height - h) / 2;
      String text = search == null ? "" : search.getText();
      search = new GuiTextField(fontRendererObj, x + 9, y + 22, w - 88, 16);
      search.setText(text);
      search.setFocused(true);
      buttonList.clear();
      buttonList.add(new UiTheme.FlatButton(0, x + w - 73, y + 22, 64, 16, "Назад", UiTheme.ACCENT_CYAN));
      filter();
   }

   private void filter() {
      String text = search.getText().trim().toLowerCase(Locale.ROOT);
      shown = new ArrayList<>();
      for (Row row : rows) if (text.isEmpty() || row.pick != null && (row.title + " " + row.detail).toLowerCase(Locale.ROOT).contains(text)) shown.add(row);
      scroll(0);
   }

   private int visible() {
      return (h - 50) / ROW;
   }

   private void scroll(int by) {
      scroll = Math.max(0, Math.min(Math.max(0, shown.size() - visible()), scroll + by));
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      mc.displayGuiScreen(parent);
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scroll(wheel > 0 ? -2 : 2);
   }

   private Row at(int mx, int my) {
      int i = my < y + 43 ? -1 : (my - y - 43) / ROW;
      return mx < x + 6 || mx >= x + w - 6 || i < 0 || i >= visible() || scroll + i >= shown.size() ? null : shown.get(scroll + i);
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      super.mouseClicked(mx, my, button);
      search.mouseClicked(mx, my, button);
      Row row = at(mx, my);
      if (row == null || row.pick == null || button != 0) return;
      if (row.delete != null && mx >= x + w - 70) {
         if (armed == row) {
            row.delete.run();
            rows.remove(row);
            armed = null;
            filter();
         } else {
            armed = row;
         }
         return;
      }
      mc.displayGuiScreen(parent);
      row.pick.run();
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(parent);
      else if (key == 200 || key == 208) scroll(key == 200 ? -1 : 1);
      else if (search.textboxKeyTyped(c, key)) {
         scroll = 0;
         filter();
      }
   }

   @Override
   public void updateScreen() {
      search.updateCursorCounter();
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      DarkPurpleStyle.backdrop(width, height);
      UiTheme.drawPanel(x, y, w, h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      fontRendererObj.drawString(title, x + 9, y + 9, UiTheme.TEXT_PRIMARY);
      DarkPurpleStyle.field(search);
      if (search.getText().isEmpty()) fontRendererObj.drawString("Пошук", x + 14, y + 26, UiTheme.TEXT_DIM);
      Row over = at(mx, my);
      for (int i = 0; i < visible() && scroll + i < shown.size(); i++) {
         Row row = shown.get(scroll + i);
         int top = y + 43 + i * ROW;
         if (row.pick == null) {
            DarkPurpleStyle.section(row.title, x + 9, top + 10, w - 18);
            continue;
         }
         drawRect(x + 6, top, x + w - 6, top + ROW - 2, row == over ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
         if (row.color != 0) drawRect(x + 6, top, x + 8, top + ROW - 2, row.color);
         boolean delete = row.delete != null && (row == over || row == armed);
         int space = w - 26 - (delete ? 66 : 0);
         fontRendererObj.drawString(fontRendererObj.trimStringToWidth(row.title, space), x + 12, top + (row.detail.isEmpty() ? 7 : 2), UiTheme.TEXT_PRIMARY);
         fontRendererObj.drawString(fontRendererObj.trimStringToWidth(row.detail, space), x + 12, top + 12, UiTheme.TEXT_DIM);
         if (delete) DarkPurpleStyle.label(row == armed ? "Точно?" : "Видалити", x + w - 70, top, 62, ROW - 2, UiTheme.ACCENT_RED);
      }
      if (shown.isEmpty()) DarkPurpleStyle.label("Нічого не знайдено", x, y + 60, w, 20, UiTheme.TEXT_DIM);
      if (shown.size() > visible()) {
         int track = visible() * ROW, bar = Math.max(12, track * visible() / shown.size());
         int top = y + 43 + (track - bar) * scroll / (shown.size() - visible());
         drawRect(x + w - 5, top, x + w - 3, top + bar, UiTheme.BORDER_PIP);
      }
      super.drawScreen(mx, my, partial);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
