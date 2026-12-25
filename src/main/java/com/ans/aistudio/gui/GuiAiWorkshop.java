package com.ans.aistudio.gui;

import com.ans.aistudio.ai.AiResult;
import com.ans.aistudio.ai.AiWorkshop;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.SchemeDoctor;
import com.ans.aistudio.core.SchemeDoctor.Kind;
import com.ans.aistudio.core.SchemeFixes;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** Finds mistakes in the scheme and mends them on a copy; the scheme itself changes once, with "Apply". */
public final class GuiAiWorkshop extends GuiScreen {
   private static final RenderItem ITEMS = new RenderItem();
   private static final int ROW = 30, LINE = 18, SHOW = 100, FIX = 200;
   private static boolean torches, fill;

   private interface Job {
      /** @return what to say afterwards */
      String run(StudioDocument work) throws Exception;
   }

   private final GuiScreen parent;
   private final StudioDocument doc;
   private final StudioDocument before;
   private final StudioStats beforeStats;
   private final Map<BlockEntry, Integer> beforeCounts = new HashMap<>();
   private final Viewport3DRenderer view = new Viewport3DRenderer();
   private final Deque<StudioDocument> steps = new ArrayDeque<>();
   private StudioDocument work;
   private StudioStats stats;
   private SchemeDoctor doctor, beforeDoctor;
   private List<Kind> list = new ArrayList<>();
   private Kind chosen;
   private int[] places = new int[0];
   /** -1 shows every place at once. */
   private int place = -1;
   private boolean busy, old, materials, leaving, dragging;
   private String status = "";
   private int scroll, lines, lastX, lastY;
   private int x, y, w, h, left, vx, vy, vw, vh, listY, listH;

   GuiAiWorkshop(GuiScreen parent, StudioDocument doc) {
      this.parent = parent;
      this.doc = doc;
      this.before = work = AiWorkshop.copy(doc);
      this.beforeStats = stats = StudioStats.compute(before);
      for (StudioStats.MaterialCount m : stats.materials) beforeCounts.put(m.entry, m.count);
      view.showAxes = false;
      work(null);
   }

   /** Runs a change on a copy of the current state and examines the result, all off the game thread. */
   private void work(final Job job) {
      if (busy) return;
      busy = true;
      leaving = false;
      final StudioDocument from = work;
      final Minecraft game = Minecraft.getMinecraft();
      Thread thread = new Thread(() -> {
         StudioDocument to = from;
         String said = "";
         SchemeDoctor seen = null;
         StudioStats counted = null;
         try {
            if (job != null) {
               to = AiWorkshop.copy(from);
               said = job.run(to);
               if (said == null) to = from;
            }
            seen = SchemeFixes.examine(to);
            counted = StudioStats.compute(to);
         } catch (Nothing nothing) {
            said = nothing.getMessage();
         } catch (Exception | OutOfMemoryError failed) {
            said = failed instanceof OutOfMemoryError ? "Замало пам'яті для такої великої схеми" : "Не вдалося. Схема без змін";
         }
         final StudioDocument result = to;
         final String text = said == null ? "Змінювати нічого" : said;
         final SchemeDoctor found = seen;
         final StudioStats total = counted;
         game.func_152344_a(() -> done(from, result, found, total, text));
      }, "ANS scheme assistant");
      thread.setDaemon(true);
      thread.start();
   }

   private void done(StudioDocument from, StudioDocument result, SchemeDoctor found, StudioStats total, String text) {
      busy = false;
      status = text;
      if (found != null) {
         if (result != from) {
            steps.push(from);
            if (steps.size() > 12) steps.removeLast();
            old = false;
         }
         show(result, found, total);
      }
      if (mc != null && mc.currentScreen == this) rebuild();
   }

   private void show(StudioDocument result, SchemeDoctor found, StudioStats total) {
      work = result;
      doctor = found;
      stats = total;
      if (beforeDoctor == null) beforeDoctor = found;
      list = new ArrayList<>(found.found.keySet());
      if (!list.contains(chosen)) choose(null);
      else choose(chosen);
   }

   private void choose(Kind kind) {
      chosen = kind;
      place = -1;
      places = kind == null ? new int[0] : (old ? beforeDoctor : doctor).places(kind);
      view.cutAxis = 0;
      view.fit();
   }

   /** Brings one place to the middle, with everything above it cut away. */
   private void look(int index) {
      if (places.length == 0) return;
      place = Math.floorMod(index, places.length);
      SchemeDoctor d = old ? beforeDoctor : doctor;
      StudioDocument shown = old ? before : work;
      int cx = d.x(places[place]), cy = d.y(places[place]), cz = d.z(places[place]);
      view.fit();
      view.pitch = 48;
      view.cutAxis = 2;
      view.cutPlane = cy;
      view.cutFromHigh = true;
      float[] a = view.project(shown, 0, 0, 0, vx, vy, vw, vh), b = view.project(shown, 0, 1, 0, vx, vy, vw, vh);
      double scale = (a[1] - b[1]) / Math.cos(Math.toRadians(view.pitch));
      view.zoom = (float)Math.max(1, Math.min(8, vh / 14.0 / scale));
      float[] p = view.project(shown, cx + 0.5F, cy + 0.5F, cz + 0.5F, vx, vy, vw, vh);
      view.panX = vx + vw / 2F - p[0];
      view.panY = vy + vh / 2F - p[1];
   }

   private void add(int id, int bx, int by, int bw, int bh, String text, int kind, boolean active, boolean enabled) {
      UiTheme.FlatButton b = new UiTheme.FlatButton(id, bx, by, bw, bh, text, UiTheme.ACCENT_CYAN);
      b.kind = kind;
      b.active = active;
      b.enabled = enabled;
      buttonList.add(b);
   }

   @Override
   public void initGui() {
      w = Math.min(720, width - 8);
      h = Math.min(400, height - 6);
      x = (width - w) / 2;
      y = (height - h) / 2;
      left = Math.max(200, w * 42 / 100);
      vx = x + left + 6;
      vy = y + 40;
      vw = w - left - 12;
      vh = h - 40 - 30;
      listY = y + 40;
      listH = h - 40 - 30 - 40;
      rebuild();
      if (place >= 0) look(place);
   }

   private void rebuild() {
      buttonList.clear();
      int rows = listH / ROW;
      scroll = Math.max(0, Math.min(scroll, list.size() - rows));
      for (int i = 0; i < rows && scroll + i < list.size(); i++) {
         Kind kind = list.get(scroll + i);
         int by = listY + i * ROW + 12;
         if (kind != Kind.MARGIN) add(SHOW + kind.ordinal(), x + left - 116, by, 52, 14, "Показати", 0, chosen == kind, true);
         if (SchemeFixes.fixable(kind)) add(FIX + kind.ordinal(), x + left - 62, by, 58, 14, "Виправити", 0, false, !busy);
      }
      int half = (left - 10) / 2, by = listY + listH + 4;
      add(1, x + 6, by, half - 2, 16, "Палітра споруди…", 0, false, !busy);
      add(2, x + 8 + half, by, half - 2, 16, "Підлога…", 0, false, !busy);
      add(3, x + 6, by + 18, half - 2, 16, "Світло: " + (torches ? "смолоскипи" : "у підлозі"), 0, false, !busy);
      add(4, x + 8 + half, by + 18, half - 2, 16, "Сховане: " + (fill ? "бруківка" : "вийняти"), 0, false, !busy);

      int foot = y + h - 24, third = (w - 16) / 4;
      add(10, x + 6, foot, third, 18, "Виправити все", 0, false, !busy && problems() > 0);
      add(11, x + 8 + third, foot, third, 18, "Крок назад", 0, false, !busy && !steps.isEmpty());
      add(12, x + 10 + third * 2, foot, third, 18, steps.isEmpty() ? "Застосувати" : "Застосувати: " + steps.size(), 3, false, !busy && !steps.isEmpty());
      add(0, x + 12 + third * 3, foot, third - 2, 18, leaving ? "Без змін?" : "Назад", leaving ? 4 : 0, false, true);

      int tab = Math.min(64, (vw - 56) / 3);
      add(20, vx, y + 21, tab - 2, 16, "До", 0, old && !materials, true);
      add(21, vx + tab, y + 21, tab - 2, 16, "Після", 0, !old && !materials, true);
      add(22, vx + tab * 2, y + 21, tab - 2, 16, "Блоки", 0, materials, true);
      if (materials) {
         add(25, vx + vw - 54, y + 21, 54, 16, "Копія", 0, false, true);
      } else if (places.length > 0) {
         add(23, vx + vw - 54, y + 21, 26, 16, "‹", 0, false, true);
         add(24, vx + vw - 26, y + 21, 26, 16, "›", 0, false, true);
      }
   }

   private int problems() {
      int n = 0;
      for (Kind kind : list) if (SchemeFixes.fixable(kind) && kind != Kind.HIDDEN) n++;
      return n;
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      int id = button.id;
      if (id == 0) {
         leave();
         return;
      }
      if (id >= FIX) {
         fix(Kind.values()[id - FIX]);
      } else if (id >= SHOW) {
         Kind kind = Kind.values()[id - SHOW];
         materials = false;
         if (chosen == kind && place + 1 < places.length) look(place + 1);
         else choose(kind);
      } else switch (id) {
         case 1:
            pick("Палітра споруди", WorkshopFloorDecor.STYLES, style -> work(to -> change(to, WorkshopFloorDecor.restyle(to, target(to), style, random()))));
            return;
         case 2:
            pick("Палітра підлоги", WorkshopFloorDecor.STYLES, style -> pick("Візерунок підлоги", WorkshopFloorDecor.PATTERNS,
               pattern -> work(to -> change(to, WorkshopFloorDecor.preview(to, target(to), style, pattern, false, random())))));
            return;
         case 3: torches = !torches; break;
         case 4: fill = !fill; break;
         case 10: all(); break;
         case 11:
            if (steps.isEmpty()) break;
            work = steps.pop();
            status = "Крок скасовано";
            work(null);
            break;
         case 12:
            doc.recordTransform("Помічник схем", doc.createSnapshot());
            doc.restoreSnapshot(work.createSnapshot());
            mc.displayGuiScreen(parent);
            return;
         case 20:
         case 21:
            old = id == 20;
            materials = false;
            if (chosen != null) choose(chosen);
            break;
         case 22: materials = true; lines = 0; break;
         case 23: look(place < 0 ? places.length - 1 : place - 1); break;
         case 24: look(place + 1); break;
         case 25:
            StringBuilder out = new StringBuilder();
            for (StudioStats.MaterialCount m : stats.materials) out.append(name(m.entry)).append('\t').append(m.count).append('\n');
            setClipboardString(out.toString());
            status = "Список блоків скопійовано";
      }
      rebuild();
   }

   private void leave() {
      if (steps.isEmpty() || leaving) {
         mc.displayGuiScreen(parent);
         return;
      }
      leaving = true;
      status = "Виправлення ще не застосовано";
      rebuild();
   }

   private static long random() {
      return ThreadLocalRandom.current().nextLong();
   }

   private WorkshopFloorDecor.Target target(StudioDocument to) {
      boolean same = to.getWidth() == doc.getWidth() && to.getHeight() == doc.getHeight() && to.getLength() == doc.getLength();
      return new WorkshopFloorDecor.Target(same ? doc : to);
   }

   private static String change(StudioDocument to, AiResult result) {
      if (result.document != null) to.restoreSnapshot(result.document.createSnapshot());
      else throw new Nothing(result.message);
      return result.message;
   }

   /** Carries the reason why a job left everything as it was. */
   private static final class Nothing extends RuntimeException {
      Nothing(String why) {
         super(why, null, false, false);
      }
   }

   private interface Choice {
      void take(int index);
   }

   private void pick(String title, String[] names, Choice choice) {
      List<GuiPickList.Row> rows = new ArrayList<>();
      for (int i = 0; i < names.length; i++) {
         int index = i;
         rows.add(new GuiPickList.Row(names[i], "", () -> choice.take(index), null));
      }
      mc.displayGuiScreen(new GuiPickList(this, title, rows));
   }

   private void fix(Kind kind) {
      boolean torch = torches, cobble = fill;
      SchemeDoctor found = doctor;
      work(to -> {
         int n = SchemeFixes.fix(to, found, kind, torch, cobble);
         return n == 0 ? null : kind == Kind.MARGIN ? "Порожні краї обрізано" : title(kind) + ": змінено блоків " + n;
      });
   }

   /** One mend can uncover another trouble, such as a dark corner behind a closed hole, so a few rounds are made. */
   private void all() {
      boolean torch = torches, cobble = fill;
      work(to -> {
         int total = 0;
         for (int round = 0; round < 4; round++) {
            int n = 0;
            for (Kind kind : new Kind[] {Kind.FLOATING, Kind.ODD, Kind.FALLING, Kind.DOOR, Kind.HOLE, Kind.FLUID, Kind.DARK, Kind.MARGIN})
               n += SchemeFixes.fix(to, SchemeFixes.examine(to), kind, torch, cobble);
            total += n;
            if (n == 0) break;
         }
         return total == 0 ? null : "Усе виправлено, змінено блоків: " + total;
      });
   }

   private static String title(Kind kind) {
      switch (kind) {
         case DARK: return "Темні місця";
         case FLOATING: return "Блоки в повітрі";
         case ISLAND: return "Частина споруди висить";
         case HOLE: return "Дірки в стінах і даху";
         case FLUID: return "Рідина витече";
         case FALLING: return "Блоки впадуть";
         case DOOR: return "Двері заставлені";
         case ODD: return "Блоки не для виживання";
         case MARGIN: return "Порожні краї";
         default: return "Сховані блоки";
      }
   }

   private String detail(Kind kind) {
      int n = doctor.found.get(kind).length;
      if (kind == Kind.MARGIN) {
         int[] b = doctor.bounds;
         return doctor.w + "×" + doctor.h + "×" + doctor.l + " → " + (b[3] - b[0] + 1) + "×" + (b[4] - b[1] + 1) + "×" + (b[5] - b[2] + 1);
      }
      return n + (kind == Kind.DARK ? " місць" : " бл.");
   }

   private String hint(Kind kind) {
      switch (kind) {
         case DARK: return torches ? "Тут з'являться моби. Поставлю смолоскипи" : "Тут з'являться моби. Вставлю лампи в підлогу";
         case FLOATING: return "Дрібні блоки ні на чому не тримаються. Приберу їх";
         case ISLAND: return "Велика частина не торкається решти. Перевір, чи так задумано";
         case HOLE: return "Пропущені блоки. Закрию тим, що навколо";
         case FLUID: return "Вода чи лава розтечеться. Закрию отвори склом";
         case FALLING: return "Пісок чи гравій без опори. Заміню нижній на камінь";
         case DOOR: return "Блок не дає пройти крізь двері. Приберу його";
         case ODD: return "Їх не здобути у виживанні. Заміню на сусідній блок";
         case MARGIN: return "Навколо споруди зайве порожнє місце. Обріжу";
         default: return fill ? "Їх не видно. Поставлю дешеву бруківку" : "Їх не видно. Вийму й заощаджу матеріали";
      }
   }

   private static int color(Kind kind) {
      return kind == Kind.HIDDEN || kind == Kind.MARGIN || kind == Kind.ISLAND ? DarkPurpleStyle.INFO
         : kind == Kind.DARK || kind == Kind.FLUID || kind == Kind.FALLING ? UiTheme.ACCENT_RED : UiTheme.ACCENT_AMBER;
   }

   private void text(String text, int tx, int ty, int space, int color) {
      if (fontRendererObj.getStringWidth(text) > space) text = fontRendererObj.trimStringToWidth(text, Math.max(4, space - 6)) + "…";
      fontRendererObj.drawString(text, tx, ty, color);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      DarkPurpleStyle.backdrop(width, height);
      UiTheme.drawPanel(x, y, w, h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      text("§lПомічник схем", x + 8, y + 9, left, UiTheme.TEXT_PRIMARY);
      String note = busy ? "Перевіряю схему…" : status;
      Kind over = null;
      int rows = listH / ROW;
      for (int i = 0; i < rows && scroll + i < list.size(); i++) {
         Kind kind = list.get(scroll + i);
         int top = listY + i * ROW;
         boolean hover = mx >= x + 6 && mx < x + left && my >= top && my < top + ROW - 2;
         if (hover) over = kind;
         drawRect(x + 6, top, x + left, top + ROW - 2, chosen == kind ? DarkPurpleStyle.SELECTED : hover ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
         drawRect(x + 6, top, x + 8, top + ROW - 2, color(kind));
         text(title(kind), x + 12, top + 3, left - 14, UiTheme.TEXT_PRIMARY);
         text(detail(kind), x + 12, top + 15, left - 12 - (kind == Kind.MARGIN ? 66 : 120), UiTheme.TEXT_MUTED);
      }
      if (!busy && doctor != null && list.isEmpty()) {
         String empty = doctor.bounds == null ? "Схема порожня" : "Усе гаразд, помилок немає";
         DarkPurpleStyle.label(empty, x + 6, listY + listH / 2 - 10, left - 6, 20, doctor.bounds == null ? UiTheme.TEXT_MUTED : UiTheme.ACCENT_GREEN);
      }
      if (list.size() > rows) {
         int bar = Math.max(10, listH * rows / list.size()), at = (listH - bar) * scroll / (list.size() - rows);
         drawRect(x + left + 1, listY + at, x + left + 3, listY + at + bar, UiTheme.BORDER_PIP);
      }
      if (over != null && !busy) note = hint(over);
      if (note.isEmpty()) note = "Знайдено: " + list.size() + "   ·   зміни лише після «Застосувати»";
      text(note, x + 8, y + 26, left - 8, over != null ? UiTheme.TEXT_MUTED : UiTheme.ACCENT_CYAN);

      if (materials) materials();
      else model();
      super.drawScreen(mx, my, partial);
   }

   private void model() {
      StudioDocument shown = old ? before : work;
      DarkPurpleStyle.well(vx, vy, vw, vh, false);
      view.render(shown, vx, vy, vw, vh);
      SchemeDoctor d = old ? beforeDoctor : doctor;
      if (chosen != null && d != null && d.found.get(chosen) != null) mark(shown, d, d.found.get(chosen));
      String line = place >= 0 ? title(chosen) + " · місце " + (place + 1) + " з " + places.length
         : chosen != null && places.length > 0 ? title(chosen) + " · місць: " + places.length
         : (old ? "Як було" : steps.isEmpty() ? "Схема зараз" : "Після виправлень") + " · " + shown.getWidth() + "×" + shown.getHeight() + "×" + shown.getLength();
      text(line, vx + 4, vy + vh - 11, vw - 8, UiTheme.TEXT_PRIMARY);
   }

   /** Outlines cells through the walls. */
   private void mark(StudioDocument shown, SchemeDoctor d, int[] cells) {
      int f = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT | GL11.GL_SCISSOR_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
      GL11.glEnable(GL11.GL_SCISSOR_TEST);
      GL11.glScissor(vx * f, mc.displayHeight - (vy + vh) * f, vw * f, vh * f);
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glLineWidth(1.5F);
      int color = color(chosen), pulse = 150 + (int)(80 * Math.sin(System.nanoTime() / 2.5E8));
      Tessellator t = Tessellator.instance;
      // Projection keeps parallel lines parallel, so one set of edges serves every cell.
      float[] o = view.project(shown, 0, 0, 0, vx, vy, vw, vh);
      float[][] e = {view.project(shown, 1, 0, 0, vx, vy, vw, vh), view.project(shown, 0, 1, 0, vx, vy, vw, vh), view.project(shown, 0, 0, 1, vx, vy, vw, vh)};
      for (float[] p : e) for (int a = 0; a < 2; a++) p[a] -= o[a];
      for (int pass = 0; pass < 2; pass++) {
         t.startDrawing(pass == 0 ? GL11.GL_QUADS : GL11.GL_LINES);
         t.setColorRGBA_I(color & 0xFFFFFF, pass == 0 ? pulse / 4 : pulse);
         for (int k = 0, step = Math.max(1, cells.length / 1500); k < cells.length; k += step) {
            int cx = d.x(cells[k]), cy = d.y(cells[k]), cz = d.z(cells[k]);
            if (place >= 0 && cy > view.cutPlane) continue;
            float sx = o[0] + cx * e[0][0] + cy * e[1][0] + cz * e[2][0], sy = o[1] + cx * e[0][1] + cy * e[1][1] + cz * e[2][1];
            for (int a = 0; a < 3; a++) {
               float[] u = e[a], v = e[(a + 1) % 3], n = e[(a + 2) % 3];
               if (pass == 0) {
                  if (a != 2) continue;
                  corner(t, sx + n[0], sy + n[1], u, v, 0, 0);
                  corner(t, sx + n[0], sy + n[1], u, v, 1, 0);
                  corner(t, sx + n[0], sy + n[1], u, v, 1, 1);
                  corner(t, sx + n[0], sy + n[1], u, v, 0, 1);
               } else for (int c = 0; c < 4; c++) {
                  float px = sx + (c & 1) * v[0] + (c >> 1) * n[0], py = sy + (c & 1) * v[1] + (c >> 1) * n[1];
                  t.addVertex(px, py, 0);
                  t.addVertex(px + u[0], py + u[1], 0);
               }
            }
         }
         t.draw();
      }
      GL11.glPopAttrib();
      GL11.glColor4f(1, 1, 1, 1);
   }

   private static void corner(Tessellator t, float x, float y, float[] u, float[] v, int a, int b) {
      t.addVertex(x + a * u[0] + b * v[0], y + a * u[1] + b * v[1], 0);
   }

   private static String name(BlockEntry entry) {
      try {
         ItemStack stack = entry.toItemStack();
         if (stack != null) return stack.getDisplayName();
      } catch (RuntimeException broken) {
         // The registry name will do.
      }
      return entry.getDisplayName();
   }

   private static String amount(int n) {
      return n < 64 ? "" + n : n + " = " + n / 64 + "×64" + (n % 64 == 0 ? "" : "+" + n % 64);
   }

   private void materials() {
      DarkPurpleStyle.well(vx, vy, vw, vh, false);
      int saved = beforeStats.solidBlocks - stats.solidBlocks;
      text("Блоків: " + stats.solidBlocks + " · стаків: " + (stats.solidBlocks + 63) / 64 + " · видів: " + stats.materials.size()
         + (saved == 0 ? "" : " · " + (saved > 0 ? "менше на " : "більше на ") + Math.abs(saved)), vx + 5, vy + 5, vw - 10, UiTheme.ACCENT_CYAN);
      int rows = (vh - 20) / LINE;
      lines = Math.max(0, Math.min(lines, stats.materials.size() - rows));
      for (int i = 0; i < rows && lines + i < stats.materials.size(); i++) {
         StudioStats.MaterialCount m = stats.materials.get(lines + i);
         int top = vy + 18 + i * LINE;
         ItemStack stack = m.entry.toItemStack();
         if (stack != null) {
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            ITEMS.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, vx + 4, top);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
         }
         Integer was = beforeCounts.get(m.entry);
         int diff = m.count - (was == null ? 0 : was);
         String count = amount(m.count) + (diff == 0 ? "" : diff > 0 ? " §a+" + diff : " §c" + diff);
         int space = fontRendererObj.getStringWidth(count);
         text(name(m.entry), vx + 24, top + 5, vw - 34 - space, UiTheme.TEXT_PRIMARY);
         fontRendererObj.drawString(count, vx + vw - 6 - space, top + 5, UiTheme.TEXT_MUTED);
      }
   }

   private boolean overView(int mx, int my) {
      return mx >= vx && mx < vx + vw && my >= vy && my < vy + vh;
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      super.mouseClicked(mx, my, button);
      lastX = mx;
      lastY = my;
      dragging = !materials && overView(mx, my);
   }

   @Override
   protected void mouseClickMove(int mx, int my, int button, long time) {
      if (dragging) {
         if (button == 0) {
            view.yaw += (mx - lastX) * 0.8F;
            view.pitch = Math.max(-90, Math.min(90, view.pitch + (my - lastY) * 0.8F));
         } else {
            view.panX += mx - lastX;
            view.panY += my - lastY;
         }
      }
      lastX = mx;
      lastY = my;
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel == 0) return;
      int mx = Mouse.getEventX() * width / mc.displayWidth, my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
      if (!overView(mx, my)) {
         scroll += wheel > 0 ? -1 : 1;
         rebuild();
      } else if (materials) {
         lines += wheel > 0 ? -2 : 2;
      } else {
         view.zoom = Math.max(0.25F, Math.min(12, view.zoom * (wheel > 0 ? 1.15F : 0.87F)));
      }
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) leave();
      else if (key == 44 && isCtrlKeyDown() && !busy && !steps.isEmpty()) actionPerformed(new GuiButton(11, 0, 0, ""));
      else if ((key == 203 || key == 205) && places.length > 0) {
         look(key == 203 ? place < 0 ? places.length - 1 : place - 1 : place + 1);
         rebuild();
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
