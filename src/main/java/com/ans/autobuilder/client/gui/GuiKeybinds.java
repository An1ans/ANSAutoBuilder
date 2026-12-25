package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.KeybindHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiKeybinds extends GuiScreen {
   private static final int ROW = 20, KEY_W = 92, RESET_W = 50;
   /** Keys that are part of the screens themselves: a heading, then pairs of key and action. */
   private static final String[][] FIXED = {
      {"Студія: схема", "Ctrl+Z / Ctrl+Y", "Скасувати / повторити", "Ctrl+S", "Зберегти схему", "Ctrl+N", "Нова схема",
         "Ctrl+A / Ctrl+D", "Виділити все / зняти виділення", "Ctrl+C / Ctrl+V", "Копіювати / вставити ділянку", "Ctrl+F", "Заповнити виділення блоком",
         "Delete", "Стерти виділене", "R", "Повернути схему на 90°"},
      {"Студія: інструменти", "B", "Пензель", "X", "Гумка", "V", "Камера", "M", "Палітра блоків", "1 – 0", "Слот швидкого доступу", "Alt + ЛКМ", "Піпетка",
         "Esc", "Скасувати дію або вийти"},
      {"Студія: вигляд", "W A S D", "Рухати камеру", "Q / E", "Віддалити / наблизити", "F", "Показати всю схему", "Tab", "Перемкнути 2D і 3D",
         "PgUp / PgDn", "Шар вище / нижче", "F4", "Сховати панелі", "F6", "Модулі", "F7", "Зануритись у схему", "F8", "Кеш граней", "F9", "Резервні копії",
         "H", "Помічник схем", "F1", "Ця сторінка"},
      {"Занурення у схему", "W A S D", "Ходити", "Пробіл / Shift", "Вгору / вниз", "E або Tab", "Інвентар", "R", "Наступний інструмент", "F", "Швидкість польоту",
         "1 – 9", "Слот", "Ctrl+Z / Ctrl+Y", "Скасувати / повторити", "Esc або F7", "Вийти"},
      {"AI", "Enter", "Надіслати", "Shift+Enter", "Новий рядок", "Ctrl+V", "Вставити фото або текст", "↑ / ↓", "Попередні запити", "Ctrl+Z / Ctrl+Y", "Попередній / наступний варіант"},
      {"Редактор сцени", "Ctrl+Z / Ctrl+Y", "Скасувати / повторити", "Ctrl+D", "Дублювати схему", "Ctrl+S", "Зберегти"},
      {"Світ: завжди діють", "Ctrl + ЛКМ", "Замінити блок голограми", "Alt+H", "Панель позицій мультиблока"}
   };

   private static final class Row {
      final String title, keys;
      final KeyBinding key;

      Row(String title, String keys, KeyBinding key) {
         this.title = title;
         this.keys = keys;
         this.key = key;
      }
   }

   private final GuiScreen parent;
   private final List<Row> rows = new ArrayList<>();
   private GuiTextField search;
   private KeyBinding waiting;
   private boolean conflictsOnly;
   private int x, y, w, h, scroll;

   public GuiKeybinds(GuiScreen parent) {
      this.parent = parent;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      w = Math.min(width - 12, 520);
      h = Math.min(height - 8, 340);
      x = (width - w) / 2;
      y = (height - h) / 2;
      String text = search == null ? "" : search.getText();
      search = new GuiTextField(fontRendererObj, x + 10, y + 24, w - 150, 16);
      search.setMaxStringLength(48);
      search.setText(text);
      filter();
   }

   private static List<KeyBinding> keys() {
      List<KeyBinding> all = new ArrayList<>(KeybindHandler.ALL_KEYS);
      for (KeyBinding key : new KeyBinding[] {ClientProxy.keyOpenStudio, ClientProxy.keyOpenAi, ClientProxy.keyOpenReplace, ClientProxy.keyToggleOverlay, ClientProxy.keyQuickPush})
         if (key != null) all.add(key);
      return all;
   }

   /** Only one of the bindings that share a key gets the press. */
   private String conflict(KeyBinding key) {
      if (key.getKeyCode() == 0) return null;
      for (KeyBinding other : mc.gameSettings.keyBindings)
         if (other != key && other.getKeyCode() == key.getKeyCode()) return I18n.format(other.getKeyDescription()) + " (" + I18n.format(other.getKeyCategory()) + ")";
      return null;
   }

   private int conflicts() {
      int n = 0;
      for (KeyBinding key : keys()) if (conflict(key) != null) n++;
      return n;
   }

   private void filter() {
      String text = search.getText().trim().toLowerCase(Locale.ROOT);
      rows.clear();
      heading("У світі: клацни на клавішу, щоб змінити");
      for (KeyBinding key : keys()) {
         Row row = new Row(I18n.format(key.getKeyDescription()), GameSettings.getKeyDisplayString(key.getKeyCode()), key);
         if (matches(row, text) && (!conflictsOnly || conflict(key) != null)) rows.add(row);
      }
      if (!conflictsOnly) for (String[] group : FIXED) {
         heading(group[0]);
         for (int i = 1; i < group.length; i += 2) {
            Row row = new Row(group[i + 1], group[i], null);
            if (matches(row, text)) rows.add(row);
         }
      }
      dropEmptyHeading();
      scroll(0);
      buttons();
   }

   private static boolean matches(Row row, String text) {
      return text.isEmpty() || (row.title + " " + row.keys).toLowerCase(Locale.ROOT).contains(text);
   }

   private void heading(String title) {
      dropEmptyHeading();
      rows.add(new Row(title, null, null));
   }

   private void dropEmptyHeading() {
      if (!rows.isEmpty() && rows.get(rows.size() - 1).keys == null) rows.remove(rows.size() - 1);
   }

   private void buttons() {
      buttonList.clear();
      int n = conflicts();
      buttonList.add(new DarkPurpleStyle.StyledButton(3, x + w - 134, y + 23, 124, 18, conflictsOnly ? "Показати всі" : "Конфлікти: " + n, false).chosen(conflictsOnly));
      buttonList.add(new DarkPurpleStyle.StyledButton(1, x + 10, y + h - 26, 120, 18, "Скинути всі", false));
      buttonList.add(new DarkPurpleStyle.StyledButton(2, x + w - 110, y + h - 26, 100, 18, "Назад", true));
   }

   private int visible() {
      return (h - 78) / ROW;
   }

   private void scroll(int by) {
      scroll = Math.max(0, Math.min(rows.size() - visible(), scroll + by));
   }

   private void set(KeyBinding key, int code) {
      key.setKeyCode(code);
      KeyBinding.resetKeyBindingArrayAndHash();
      mc.gameSettings.saveOptions();
      filter();
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id == 2) {
         mc.displayGuiScreen(parent);
      } else if (button.id == 3) {
         conflictsOnly = !conflictsOnly;
         scroll = 0;
         filter();
      } else {
         for (KeyBinding key : keys()) key.setKeyCode(key.getKeyCodeDefault());
         KeyBinding.resetKeyBindingArrayAndHash();
         mc.gameSettings.saveOptions();
         filter();
      }
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (waiting != null) {
         KeyBinding target = waiting;
         waiting = null;
         set(target, key == 1 ? 0 : key);
      } else if (key == 1) {
         mc.displayGuiScreen(parent);
      } else if (key == 200 || key == 208) {
         scroll(key == 200 ? -1 : 1);
      } else {
         search.setFocused(true);
         if (search.textboxKeyTyped(c, key)) {
            scroll = 0;
            filter();
         }
      }
   }

   private int keyX() {
      return x + w - 18 - RESET_W - KEY_W;
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      if (waiting != null) {
         waiting = null;
         return;
      }
      super.mouseClicked(mx, my, button);
      search.mouseClicked(mx, my, button);
      int i = my < y + 46 ? -1 : (my - y - 46) / ROW;
      if (button != 0 || i < 0 || i >= visible() || scroll + i >= rows.size()) return;
      KeyBinding key = rows.get(scroll + i).key;
      if (key == null) return;
      if (mx >= keyX() && mx < keyX() + KEY_W) waiting = key;
      else if (mx >= keyX() + KEY_W + 4 && mx < keyX() + KEY_W + 4 + RESET_W) set(key, key.getKeyCodeDefault());
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scroll(wheel > 0 ? -2 : 2);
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
      DarkPurpleStyle.dim(width, height);
      DarkPurpleStyle.drawOrnatePanel(x, y, w, h);
      fontRendererObj.drawString("§lГарячі клавіші", x + 10, y + 9, DarkPurpleStyle.TEXT_PRIMARY);
      if (waiting != null) {
         String text = "Натисни клавішу. Esc прибирає її";
         fontRendererObj.drawString(text, x + w - 10 - fontRendererObj.getStringWidth(text), y + 9, UiTheme.ACCENT_AMBER);
      }
      DarkPurpleStyle.field(search);
      if (search.getText().isEmpty()) fontRendererObj.drawString("Пошук дії або клавіші", x + 15, y + 28, UiTheme.TEXT_DIM);
      String tip = null;
      for (int i = 0; i < visible() && scroll + i < rows.size(); i++) {
         Row row = rows.get(scroll + i);
         int top = y + 46 + i * ROW;
         if (row.keys == null) {
            DarkPurpleStyle.section(row.title, x + 10, top + 8, w - 24);
            continue;
         }
         boolean over = mx >= x + 8 && mx < x + w - 12 && my >= top && my < top + ROW;
         if (over) drawRect(x + 8, top, x + w - 12, top + ROW - 1, DarkPurpleStyle.ROW);
         if (row.key == null) {
            fontRendererObj.drawString(row.title, x + 14, top + 6, DarkPurpleStyle.TEXT_PRIMARY);
            DarkPurpleStyle.label(row.keys, keyX(), top, KEY_W + RESET_W + 4, ROW - 1, DarkPurpleStyle.ACCENT_GLOW);
            continue;
         }
         String conflict = conflict(row.key);
         fontRendererObj.drawString(fontRendererObj.trimStringToWidth(row.title, keyX() - x - 20), x + 14, top + 6, conflict == null ? DarkPurpleStyle.TEXT_PRIMARY : UiTheme.ACCENT_RED);
         if (over && conflict != null) tip = "Та сама клавіша: " + conflict;
         boolean wait = waiting == row.key;
         int color = DarkPurpleStyle.plate(keyX(), top + 1, KEY_W, ROW - 3, wait ? DarkPurpleStyle.CHOSEN : conflict != null ? DarkPurpleStyle.DANGER : DarkPurpleStyle.NORMAL, true,
            over && mx >= keyX() && mx < keyX() + KEY_W);
         DarkPurpleStyle.label(wait ? "…" : row.key.getKeyCode() == 0 ? "немає" : row.keys, keyX(), top + 1, KEY_W, ROW - 3, row.key.getKeyCode() == 0 && !wait ? UiTheme.TEXT_DIM : color);
         if (row.key.getKeyCode() != row.key.getKeyCodeDefault()) {
            int rx = keyX() + KEY_W + 4;
            color = DarkPurpleStyle.plate(rx, top + 1, RESET_W, ROW - 3, DarkPurpleStyle.QUIET, true, over && mx >= rx && mx < rx + RESET_W);
            DarkPurpleStyle.label("Скинути", rx, top + 1, RESET_W, ROW - 3, color);
         }
      }
      if (rows.isEmpty()) DarkPurpleStyle.label(conflictsOnly ? "Конфліктів немає" : "Нічого не знайдено", x, y + 60, w, 20, UiTheme.TEXT_DIM);
      if (rows.size() > visible()) {
         int track = visible() * ROW, bar = Math.max(12, track * visible() / rows.size()), top = y + 46 + (track - bar) * scroll / (rows.size() - visible());
         drawRect(x + w - 8, top, x + w - 6, top + bar, DarkPurpleStyle.BORDER_PURPLE);
      }
      super.drawScreen(mx, my, partial);
      if (tip != null) func_146283_a(fontRendererObj.listFormattedStringToWidth(tip, 220), mx, my);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
