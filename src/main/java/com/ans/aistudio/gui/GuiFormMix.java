package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.editor.AdvancedGenerators;
import com.ans.aistudio.editor.FormPalette;
import com.ans.aistudio.editor.FormSketch.Part;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

/** Every block a form is made of: replace it, change how often it appears, add more. */
final class GuiFormMix extends GuiScreen {
   private static final int ROW = 19;
   private final GuiAnsStudio studio;
   private final AdvancedGenerators.Params params;
   private final Runnable changed;
   /** Part headings and shares, in the order they are drawn. */
   private final List<Object> rows = new ArrayList<>();
   private final List<Part> owner = new ArrayList<>();
   private int x, y, w, h, scroll;

   GuiFormMix(GuiAnsStudio studio, AdvancedGenerators.Params params, Part first, Runnable changed) {
      this.studio = studio;
      this.params = params;
      this.changed = changed;
      fill();
      scroll = Math.max(0, rows.indexOf(first));
   }

   static void choose(GuiScreen back, String title, Consumer<BlockEntry> picked) {
      back.mc.displayGuiScreen(new GuiRegistryBlockPicker(back, title, GuiRegistryBlockPicker.FilterMode.ALL, "", found -> picked.accept(new BlockEntry(found.block, found.meta))));
   }

   private void fill() {
      rows.clear();
      owner.clear();
      java.util.Map<Part, List<FormPalette.Share>> all = params.palette.mixes(params.type, params.variant);
      for (Part part : params.parts()) {
         rows.add(part);
         owner.add(part);
         for (FormPalette.Share share : all.get(part)) {
            rows.add(share);
            owner.add(part);
         }
      }
   }

   /** The player's own copy of a part's mix. */
   private void keep(Part part) {
      List<FormPalette.Share> mix = new ArrayList<>();
      for (int i = 0; i < rows.size(); i++) if (owner.get(i) == part && rows.get(i) instanceof FormPalette.Share) mix.add((FormPalette.Share)rows.get(i));
      params.palette.own.put(part, mix);
      fill();
      changed.run();
   }

   @Override
   public void initGui() {
      w = Math.min(420, width - 12);
      h = Math.min(330, height - 10);
      x = (width - w) / 2;
      y = (height - h) / 2;
      buttonList.clear();
      int third = (w - 24) / 3;
      buttonList.add(new UiTheme.FlatButton(1, x + 8, y + h - 24, third, 17, params.palette.random ? "Випадкова суміш: так" : "Випадкова суміш: ні", UiTheme.ACCENT_CYAN));
      buttonList.add(new UiTheme.FlatButton(2, x + 12 + third, y + h - 24, third, 17, "Скинути мої зміни", UiTheme.ACCENT_CYAN));
      ((GuiButton)buttonList.get(1)).enabled = !params.palette.own.isEmpty();
      UiTheme.FlatButton done = new UiTheme.FlatButton(0, x + 16 + 2 * third, y + h - 24, third, 17, "Готово", UiTheme.ACCENT_CYAN);
      done.kind = 3;
      buttonList.add(done);
      scroll(0);
   }

   private int visible() {
      return (h - 50) / ROW;
   }

   private void scroll(int by) {
      scroll = Math.max(0, Math.min(Math.max(0, rows.size() - visible()), scroll + by));
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         mc.displayGuiScreen(studio);
         return;
      }
      if (button.id == 1) params.palette.random = !params.palette.random;
      else params.palette.own.clear();
      fill();
      changed.run();
      initGui();
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scroll(wheel > 0 ? -2 : 2);
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      super.mouseClicked(mx, my, button);
      int i = my < y + 22 ? -1 : (my - y - 22) / ROW, right = x + w - 8;
      if (button != 0 || mx < x + 8 || mx >= right || i < 0 || i >= visible() || scroll + i >= rows.size()) return;
      Object row = rows.get(scroll + i);
      Part part = owner.get(scroll + i);
      if (row instanceof Part) {
         if (mx >= right - 70) choose(this, "Ще один блок: " + part.label, block -> {
            int at = rows.indexOf(part) + 1;
            while (at < rows.size() && owner.get(at) == part) at++;
            rows.add(at, new FormPalette.Share(block, 3));
            owner.add(at, part);
            keep(part);
         });
         return;
      }
      FormPalette.Share share = (FormPalette.Share)row;
      if (mx >= right - 16) {
         if (count(part) < 2) return;
         int at = scroll + i;
         rows.remove(at);
         owner.remove(at);
         keep(part);
         initGui();
      } else if (mx >= right - 82 && mx < right - 18) {
         if (mx >= right - 66 && mx < right - 34) return;
         share.weight = Math.max(1, Math.min(20, share.weight + (mx < right - 50 ? -1 : 1)));
         keep(part);
         initGui();
      } else if (mx < right - 82) {
         choose(this, "Замінити: " + share.block.getDisplayName(), block -> {
            share.block = block;
            keep(part);
         });
      }
   }

   private int count(Part part) {
      int n = 0;
      for (int i = 0; i < rows.size(); i++) if (owner.get(i) == part && rows.get(i) != part) n++;
      return n;
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(studio);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      FontRenderer font = AnsFont.get();
      DarkPurpleStyle.backdrop(width, height);
      UiTheme.drawPanel(x, y, w, h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      font.drawString(font.trimStringToWidth("Блоки форми «" + params.type.label + "»: клік по блоку замінює його", w - 18), x + 9, y + 8, UiTheme.TEXT_PRIMARY);
      int right = x + w - 8;
      for (int i = 0; i < visible() && scroll + i < rows.size(); i++) {
         Object row = rows.get(scroll + i);
         Part part = owner.get(scroll + i);
         int top = y + 22 + i * ROW;
         boolean line = my >= top && my < top + ROW - 1 && mx >= x + 8 && mx < right;
         if (row instanceof Part) {
            font.drawString(part.label + (params.palette.own.containsKey(part) ? " (твої)" : ""), x + 9, top + 6, UiTheme.ACCENT_CYAN);
            DarkPurpleStyle.label("+ блок", right - 70, top, 70, ROW - 1, line && mx >= right - 70 ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
            continue;
         }
         FormPalette.Share share = (FormPalette.Share)row;
         int sum = 0;
         for (int k = 0; k < rows.size(); k++) if (owner.get(k) == part && rows.get(k) != part) sum += ((FormPalette.Share)rows.get(k)).weight;
         drawRect(x + 8, top, right, top + ROW - 1, line ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
         FormsTab.icon(share.block, x + 10, top + 1, 16);
         font.drawString(font.trimStringToWidth(share.block.getDisplayName(), w - 126), x + 31, top + 5, UiTheme.TEXT_PRIMARY);
         boolean several = count(part) > 1;
         if (several) {
            DarkPurpleStyle.label("−", right - 82, top, 16, ROW - 1, UiTheme.ACCENT_CYAN);
            DarkPurpleStyle.label(params.palette.random ? Math.round(share.weight * 100F / sum) + "%" : "" + share.weight, right - 66, top, 32, ROW - 1, UiTheme.TEXT_MUTED);
            DarkPurpleStyle.label("+", right - 34, top, 16, ROW - 1, UiTheme.ACCENT_CYAN);
            DarkPurpleStyle.label("×", right - 16, top, 16, ROW - 1, UiTheme.ACCENT_RED);
         }
      }
      if (rows.size() > visible()) {
         int track = visible() * ROW, bar = Math.max(12, track * visible() / rows.size()), top = y + 22 + (track - bar) * scroll / (rows.size() - visible());
         drawRect(right + 2, top, right + 4, top + bar, UiTheme.BORDER_PIP);
      }
      super.drawScreen(mx, my, partial);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
