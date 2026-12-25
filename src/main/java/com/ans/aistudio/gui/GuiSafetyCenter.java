package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.diagnostics.FrameProfiler;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.common.ForgeVersion;
import org.lwjgl.opengl.GL11;

/** What the frame rate is, what it depends on, and buttons that change exactly that. */
public final class GuiSafetyCenter extends GuiScreen {
   private static final int LINE = 11, TIP = 30, FIX = 100;
   /** Mods known to change how fast the game draws. */
   private static final String[] RENDER_MODS = {"angelica", "neodymium", "archaicfix", "hodgepodge", "coretweaks", "FastCraft", "BetterFps", "optimizationsandtweaks"};

   private static final class Tip {
      final String title, why, button;
      final Runnable act;

      Tip(String title, String why, String button, Runnable act) {
         this.title = title;
         this.why = why;
         this.button = button;
         this.act = act;
      }
   }

   private final GuiScreen parent;
   private final StudioDocument doc;
   private final Viewport3DRenderer view;
   private final StudioStats stats;
   private final String sceneMods, renderMods;
   private List<Tip> tips = new ArrayList<>();
   private boolean world;
   private String status = "";
   private int x, y, w, h, left, ticks, scroll;

   public GuiSafetyCenter(GuiScreen parent, StudioDocument doc, Viewport3DRenderer view) {
      this.parent = parent;
      this.doc = doc;
      this.view = view;
      this.stats = StudioStats.compute(doc);
      Map<String, Integer> mods = new TreeMap<>();
      for (StudioStats.MaterialCount m : stats.materials) {
         Integer n = mods.get(m.entry.getModId());
         mods.put(m.entry.getModId(), (n == null ? 0 : n) + m.count);
      }
      StringBuilder scene = new StringBuilder();
      for (Map.Entry<String, Integer> e : mods.entrySet()) scene.append(scene.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(e.getValue());
      sceneMods = scene.length() == 0 ? "немає блоків" : scene.toString();
      StringBuilder render = new StringBuilder(FMLClientHandler.instance().hasOptifine() ? "OptiFine" : "");
      Map<String, ModContainer> all = Loader.instance().getIndexedModList();
      for (String id : RENDER_MODS) if (Loader.isModLoaded(id)) {
         ModContainer mod = all.get(id);
         render.append(render.length() == 0 ? "" : ", ").append(mod == null ? id : mod.getName());
      }
      renderMods = render.length() == 0 ? "немає" : render.toString();
   }

   private static long used() {
      Runtime r = Runtime.getRuntime();
      return r.totalMemory() - r.freeMemory() >> 20;
   }

   private static long max() {
      return Runtime.getRuntime().maxMemory() >> 20;
   }

   private static String number(int n) {
      return String.format(Locale.ROOT, "%,d", n).replace(',', ' ');
   }

   private static String fps(FrameProfiler.Track track) {
      return track.count() < 10 ? "ще немає вимірів" : track.fps() + "   ·   найгірші 1%: " + track.low();
   }

   private String[][] figures() {
      FrameProfiler.Track s = FrameProfiler.STUDIO;
      int faces = view.getCachedFaceCount();
      return new String[][] {
         {"FPS тут", fps(FrameProfiler.SCREEN)},
         {"FPS у світі", fps(FrameProfiler.GAME)},
         {"Кадр студії", s.count() == 0 ? "ще немає вимірів" : String.format(Locale.ROOT, "%.1f мс   ·   найгірший %.1f", s.mean(), s.worst(1))},
         {"3D-вигляд", String.format(Locale.ROOT, "%.1f мс   ·   %s", view.getLastFrameMillis(), faces < 0 ? "кеш граней вимкнено" : "граней " + number(faces))},
         {"Пам'ять", used() + " з " + max() + " MiB"},
         {"Схема", doc.getWidth() + "×" + doc.getHeight() + "×" + doc.getLength() + "   ·   блоків " + number(stats.solidBlocks) + ", видів " + stats.materials.size()},
         {"Моди схеми", sceneMods},
         {"Прискорюють", renderMods}
      };
   }

   private static boolean economy() {
      return DarkPurpleStyle.profile.equals("Економний");
   }

   private void economy(boolean on) {
      DarkPurpleStyle.profile = on ? "Економний" : "Збалансований";
      StudioConfig.spinPreview = !on;
      if (on) {
         DarkPurpleStyle.winter = false;
         Viewport3DRenderer.fast = true;
      }
      StudioConfig.sync(true);
      DarkPurpleStyle.save();
   }

   /** Only advice that fits what is measured now. */
   private List<Tip> advice() {
      List<Tip> out = new ArrayList<>();
      final GameSettings game = mc.gameSettings;
      int fps = FrameProfiler.GAME.count() >= 30 ? FrameProfiler.GAME.fps() : FrameProfiler.SCREEN.fps();
      final SchematicWorld hologram = ClientProxy.schematic;
      if (!Viewport3DRenderer.fast) out.add(new Tip("Кеш граней вимкнено", "Без нього 3D малюється повільніше", "Увімкнути", () -> {
         Viewport3DRenderer.fast = true;
         DarkPurpleStyle.save();
      }));
      if (max() < 3500) out.add(new Tip("Грі дано лише " + max() + " MiB", "Для GTNH став 6 ГБ у лаунчері", null, null));
      if (used() * 100 > max() * 85) out.add(new Tip("Пам'ять майже повна", "Прибрати те, що вже не потрібне грі", "Звільнити", System::gc));
      if (game.limitFramerate < 60) out.add(new Tip("FPS обмежено до " + game.limitFramerate, "Так задано в налаштуваннях графіки", "До 120", () -> {
         game.setOptionFloatValue(GameSettings.Options.FRAMERATE_LIMIT, 120);
      }));
      if (fps > 0 && fps < 60 && hologram != null && hologram.isRendering && (long)hologram.getWidth() * hologram.getHeight() * hologram.getLength() > 50000)
         out.add(new Tip("Велика голограма у світі", "Сховай, поки не будуєш", "Сховати", hologram::toggleRendering));
      if (fps > 0 && fps < 60 && game.renderDistanceChunks > 8) out.add(new Tip("Дальність: " + game.renderDistanceChunks + " чанків", "Найбільше впливає на FPS у світі", "До 8", () -> {
         game.setOptionFloatValue(GameSettings.Options.RENDER_DISTANCE, 8);
         game.saveOptions();
      }));
      if (fps > 0 && fps < 45 && game.fancyGraphics) out.add(new Tip("Графіка: красива", "Швидка дає більше FPS серед дерев", "Швидка", () -> game.setOptionValue(GameSettings.Options.GRAPHICS, 1)));
      if (StudioConfig.spinPreview && view.getCachedFaceCount() > 40000) out.add(new Tip("Моделі обертаються", "Схема велика, без обертання плавніше", "Зупинити", () -> {
         StudioConfig.spinPreview = false;
         StudioConfig.sync(true);
      }));
      if (DarkPurpleStyle.winter && FrameProfiler.SCREEN.fps() < 50) out.add(new Tip("Падає сніг", "Забирає трохи часу в кожному меню", "Вимкнути", () -> {
         DarkPurpleStyle.winter = false;
         DarkPurpleStyle.save();
      }));
      return out;
   }

   @Override
   public void initGui() {
      w = Math.min(660, width - 8);
      h = Math.min(330, height - 6);
      x = (width - w) / 2;
      y = (height - h) / 2;
      left = w * 53 / 100;
      tips = advice();
      rebuild();
   }

   private int tipRows() {
      return (h - 62) / TIP;
   }

   private void add(int id, int bx, int by, int bw, int bh, String text, int kind, boolean active) {
      UiTheme.FlatButton b = new UiTheme.FlatButton(id, bx, by, bw, bh, text, UiTheme.ACCENT_CYAN);
      b.kind = kind;
      b.active = active;
      buttonList.add(b);
   }

   private void rebuild() {
      buttonList.clear();
      scroll = Math.max(0, Math.min(scroll, tips.size() - tipRows()));
      for (int i = 0; i < tipRows() && scroll + i < tips.size(); i++) if (tips.get(scroll + i).act != null)
         add(FIX + scroll + i, x + w - 74, y + 36 + i * TIP + 6, 64, 16, tips.get(scroll + i).button, 3, false);
      int graph = y + 32 + 8 * LINE;
      add(1, x + left - 118, graph, 56, 13, "Тут", 0, !world);
      add(2, x + left - 60, graph, 56, 13, "У світі", 0, world);
      int foot = y + h - 23, part = (w - 16) / 4;
      add(3, x + 6, foot, part - 2, 17, "Копіювати звіт", 0, false);
      add(4, x + 7 + part, foot, part - 2, 17, "Заміряти знову", 0, false);
      add(5, x + 8 + part * 2, foot, part - 2, 17, economy() ? "Звичайний режим" : "Режим економії", 0, economy());
      add(0, x + 9 + part * 3, foot, part - 2, 17, "Назад", 0, false);
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      switch (button.id) {
         case 0:
            mc.displayGuiScreen(parent);
            return;
         case 1:
         case 2:
            world = button.id == 2;
            break;
         case 3:
            setClipboardString(report());
            status = "Звіт скопійовано. Ніка, сервера і шляхів у ньому немає";
            break;
         case 4:
            FrameProfiler.GAME.reset();
            FrameProfiler.SCREEN.reset();
            FrameProfiler.STUDIO.reset();
            status = "Виміри почато заново";
            break;
         case 5:
            economy(!economy());
            status = economy() ? "Обертання і сніг вимкнено" : "Обертання моделей увімкнено";
            break;
         default:
            Tip tip = tips.get(button.id - FIX);
            tip.act.run();
            status = tip.title + ": готово";
      }
      tips = advice();
      rebuild();
   }

   /** Numbers and versions only: no player name, server address, file path or scheme name. */
   private String report() {
      StringBuilder out = new StringBuilder("ANS AutoBuilder: діагностика\n");
      for (String[] f : figures()) out.append(f[0]).append(": ").append(f[1].replaceAll(" +", " ")).append('\n');
      ModContainer self = Loader.instance().getIndexedModList().get("ansautobuilder");
      out.append("Версія мода: ").append(self == null ? "?" : self.getVersion())
         .append("\nForge: ").append(ForgeVersion.getVersion()).append(", модів: ").append(Loader.instance().getActiveModList().size())
         .append("\nJava: ").append(System.getProperty("java.version")).append(", ").append(System.getProperty("os.name"))
         .append("\nВідеокарта: ").append(GL11.glGetString(GL11.GL_RENDERER)).append(", OpenGL ").append(GL11.glGetString(GL11.GL_VERSION))
         .append("\nВікно: ").append(mc.displayWidth).append("×").append(mc.displayHeight).append(", масштаб ").append(mc.gameSettings.guiScale)
         .append(", дальність ").append(mc.gameSettings.renderDistanceChunks).append(", ліміт FPS ").append(mc.gameSettings.limitFramerate)
         .append(mc.gameSettings.enableVsync ? ", VSync" : "").append('\n');
      for (Tip tip : advice()) out.append("Порада: ").append(tip.title).append('\n');
      return out.toString();
   }

   @Override
   public void updateScreen() {
      if (++ticks % 20 != 0) return;
      List<Tip> now = advice();
      boolean same = now.size() == tips.size();
      for (int i = 0; same && i < now.size(); i++) same = now.get(i).title.equals(tips.get(i).title);
      if (same) return;
      tips = now;
      rebuild();
   }

   private void text(String text, int tx, int ty, int space, int color) {
      if (fontRendererObj.getStringWidth(text) > space) text = fontRendererObj.trimStringToWidth(text, Math.max(4, space - 6)) + "…";
      fontRendererObj.drawString(text, tx, ty, color);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      DarkPurpleStyle.backdrop(width, height);
      UiTheme.drawPanel(x, y, w, h, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      text("§lДіагностика та FPS", x + 8, y + 10, w / 2 - 10, UiTheme.TEXT_PRIMARY);
      text(status, x + left + 6, y + 10, w - left - 14, UiTheme.ACCENT_CYAN);

      String over = null;
      String[][] figures = figures();
      for (int i = 0; i < figures.length; i++) {
         int top = y + 26 + i * LINE;
         text(figures[i][0], x + 8, top, 74, UiTheme.TEXT_MUTED);
         text(figures[i][1], x + 82, top, left - 88, UiTheme.TEXT_PRIMARY);
         if (mx >= x + 8 && mx < x + left && my >= top && my < top + LINE && fontRendererObj.getStringWidth(figures[i][1]) > left - 88) over = figures[i][1];
      }
      int gy = y + 32 + 8 * LINE;
      text(world ? "Графік FPS у світі" : "Графік FPS тут", x + 8, gy + 3, left - 130, UiTheme.TEXT_MUTED);
      graph(x + 8, gy + 17, left - 12, y + h - 29 - gy - 17);

      int rx = x + left + 6, rw = w - left - 14;
      DarkPurpleStyle.section("Поради", rx, y + 25, rw);
      for (int i = 0; i < tipRows() && scroll + i < tips.size(); i++) {
         Tip tip = tips.get(scroll + i);
         int top = y + 36 + i * TIP, space = rw - 12 - (tip.act == null ? 0 : 68);
         drawRect(rx, top, rx + rw, top + TIP - 2, UiTheme.BG_CARD);
         drawRect(rx, top, rx + 2, top + TIP - 2, UiTheme.ACCENT_AMBER);
         text(tip.title, rx + 6, top + 4, space, UiTheme.TEXT_PRIMARY);
         text(tip.why, rx + 6, top + 16, space, UiTheme.TEXT_MUTED);
         if (mx >= rx && mx < rx + 6 + space && my >= top && my < top + TIP - 2) over = tip.title + ". " + tip.why;
      }
      if (tips.isEmpty()) DarkPurpleStyle.label("Усе налаштовано добре", rx, y + 50, rw, 20, UiTheme.ACCENT_GREEN);
      super.drawScreen(mx, my, partial);
      if (over != null) func_146283_a(fontRendererObj.listFormattedStringToWidth(over, 220), mx, my);
   }

   private void graph(int gx, int gy, int gw, int gh) {
      DarkPurpleStyle.well(gx, gy, gw, gh, false);
      double[] all = (world ? FrameProfiler.GAME : FrameProfiler.SCREEN).millis();
      if (all.length < 2) {
         DarkPurpleStyle.label(world ? "Пограй кілька секунд і повернися" : "Збираю виміри…", gx, gy, gw, gh, UiTheme.TEXT_DIM);
         return;
      }
      double top = 60;
      for (double ms : all) top = Math.max(top, Math.min(240, 1000 / ms));
      top *= 1.1;
      double step = gw / 240.0;
      for (int i = 0; i < all.length; i++) {
         double fps = Math.min(top, 1000 / all[all.length - 1 - i]);
         int a = gx + gw - (int)Math.ceil((i + 1) * step), b = gx + gw - (int)Math.floor(i * step);
         int color = fps < 30 ? UiTheme.ACCENT_RED : fps < 50 ? UiTheme.ACCENT_AMBER : UiTheme.ACCENT_GREEN, at = gy + gh - Math.max(1, (int)(fps / top * gh));
         drawRect(Math.max(gx, a), at, b, gy + gh, color & 0xFFFFFF | 0x50000000);
         drawRect(Math.max(gx, a), at, b, at + 1, color);
      }
      for (int mark = 30; mark < top; mark += top > 130 ? 60 : 30) {
         int line = gy + gh - (int)(mark / top * gh);
         drawRect(gx, line, gx + gw, line + 1, 0x40FFFFFF);
         if (line - 9 > gy) fontRendererObj.drawString("" + mark, gx + 3, line - 9, UiTheme.TEXT_MUTED);
      }
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = org.lwjgl.input.Mouse.getEventDWheel();
      if (wheel == 0) return;
      scroll += wheel > 0 ? -1 : 1;
      rebuild();
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(parent);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
