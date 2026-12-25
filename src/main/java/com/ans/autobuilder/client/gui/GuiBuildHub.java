package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.builder.BuildHub;
import com.ans.autobuilder.network.HubRow;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketHubAction;
import com.ans.autobuilder.network.PacketHubState;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

/** The admin panel (all builds, server load) and the shared-build screen (give materials). */
@SideOnly(Side.CLIENT)
public class GuiBuildHub extends GuiScreen {
   private static final int ROW_H = 24;
   private final GuiScreen parent;
   private final boolean admin;
   private int px, py, pw, ph, listY, visibleRows, scroll, ticks;
   private String selected = "";
   /** Button id that waits for a second click. */
   private int confirm = -1;

   public GuiBuildHub(GuiScreen parent, boolean admin) {
      this.parent = parent;
      this.admin = admin;
   }

   private static void send(int action, String taskId) {
      PacketHandler.INSTANCE.sendToServer(new PacketHubAction(action, taskId));
   }

   @Override
   public void initGui() {
      pw = Math.min(width - 12, 440);
      ph = Math.min(height - 12, 300);
      px = (width - pw) / 2;
      py = (height - ph) / 2;
      listY = py + 30;
      int listH = admin ? ph - 30 - 52 : (ph - 30 - 52) / 2;
      visibleRows = Math.max(2, listH / ROW_H);
      buttonList.clear();
      if (admin) {
         row(ph - 46, new int[] {BuildHub.PAUSE, BuildHub.RESUME, BuildHub.STOP}, new String[] {"Пауза", "Поновити", "§cСтоп"});
         row(ph - 24, new int[] {BuildHub.PAUSE_ALL, BuildHub.RESUME_ALL, BuildHub.STOP_ALL, 100},
               new String[] {"Пауза всім", "Поновити всім", "§cСтоп усім", "Назад"});
      } else {
         row(ph - 46, new int[] {BuildHub.GIVE_NEEDED, BuildHub.GIVE_HELD, BuildHub.WITHDRAW},
               new String[] {"Віддати все потрібне", "Віддати з руки", "Забрати своє"});
         row(ph - 24, new int[] {BuildHub.TOGGLE_SHARED, 100}, new String[] {"Відкрити для всіх", "Назад"});
      }
      send(BuildHub.REFRESH, "");
      updateButtons();
   }

   private void row(int y, int[] ids, String[] labels) {
      int w = (pw - 12 - 4 * (ids.length - 1)) / ids.length;
      for (int i = 0; i < ids.length; i++) {
         buttonList.add(new DarkPurpleStyle.StyledButton(ids[i], px + 6 + i * (w + 4), py + y, w, 20, labels[i], false));
      }
   }

   private List<HubRow> rows() {
      List<HubRow> out = new ArrayList<HubRow>();
      for (HubRow r : PacketHubState.last.rows) {
         if (admin || r.shared || r.mine) {
            out.add(r);
         }
      }
      return out;
   }

   private HubRow current(List<HubRow> rows) {
      for (HubRow r : rows) {
         if (r.taskId.equals(selected)) {
            return r;
         }
      }
      if (rows.isEmpty() || confirm >= 0) {
         return null;
      }
      selected = rows.get(0).taskId;
      return rows.get(0);
   }

   private void updateButtons() {
      List<HubRow> rows = rows();
      HubRow r = current(rows);
      for (Object o : buttonList) {
         GuiButton b = (GuiButton)o;
         if (b.id == BuildHub.PAUSE) {
            b.enabled = r != null && r.status != HubRow.PAUSED;
         } else if (b.id == BuildHub.RESUME) {
            b.enabled = r != null && r.status == HubRow.PAUSED;
         } else if (b.id == BuildHub.STOP) {
            b.enabled = r != null;
            b.displayString = confirm == b.id ? "§cТочно? Натисни ще" : "§cСтоп";
         } else if (b.id == BuildHub.STOP_ALL) {
            b.enabled = !rows.isEmpty();
            b.displayString = confirm == b.id ? "§cТочно всім?" : "§cСтоп усім";
         } else if (b.id == BuildHub.PAUSE_ALL || b.id == BuildHub.RESUME_ALL) {
            b.enabled = !rows.isEmpty();
         } else if (b.id == BuildHub.GIVE_NEEDED || b.id == BuildHub.GIVE_HELD) {
            b.enabled = r != null && r.need.length() > 0;
         } else if (b.id == BuildHub.WITHDRAW) {
            b.enabled = r != null && r.donors.length() > 0;
         } else if (b.id == BuildHub.TOGGLE_SHARED) {
            b.enabled = r != null && r.mine;
            b.displayString = r != null && r.shared ? "Закрити внесок" : "Відкрити для всіх";
         }
      }
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id == 100) {
         mc.displayGuiScreen(parent);
         return;
      }
      HubRow r = current(rows());
      boolean danger = button.id == BuildHub.STOP || button.id == BuildHub.STOP_ALL;
      if (danger && confirm != button.id) {
         confirm = button.id;
      } else {
         confirm = -1;
         boolean all = button.id >= BuildHub.PAUSE_ALL && button.id <= BuildHub.STOP_ALL;
         if (r != null || all) {
            send(button.id, all ? "" : r.taskId);
         }
      }
      updateButtons();
   }

   @Override
   public void updateScreen() {
      if (++ticks % 20 == 0) {
         send(BuildHub.REFRESH, "");
      }
      scroll = Math.max(0, Math.min(scroll, rows().size() - visibleRows));
      updateButtons();
   }

   @Override
   protected void mouseClicked(int x, int y, int button) {
      List<HubRow> rows = rows();
      int i = (y - listY) / ROW_H;
      if (button == 0 && x >= px + 6 && x < px + pw - 6 && y >= listY && i < visibleRows && scroll + i < rows.size()) {
         selected = rows.get(scroll + i).taskId;
         confirm = -1;
         updateButtons();
      }
      super.mouseClicked(x, y, button);
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) {
         scroll = Math.max(0, Math.min(scroll + (wheel > 0 ? -1 : 1), rows().size() - visibleRows));
      }
   }

   private String fit(String s, int w) {
      return fontRendererObj.getStringWidth(s) <= w ? s : fontRendererObj.trimStringToWidth(s, w - 6) + "…";
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partial) {
      DarkPurpleStyle.dim(this.width, this.height);
      DarkPurpleStyle.drawOrnatePanel(px, py, pw, ph);
      PacketHubState state = PacketHubState.last;
      drawCenteredString(fontRendererObj, admin ? "§c§lАдмін панель" : "§d§lСпільна стройка", px + pw / 2, py + 7, -1);
      if (admin) {
         String load = String.format("Сервер: %.1f мс/тік (%s%.1f TPS§7) · мод: %.2f мс", state.mspt, state.mspt > 50 ? "§c" : "§a",
               Math.min(20.0F, 1000.0F / Math.max(1.0F, state.mspt)), state.modMs);
         drawCenteredString(fontRendererObj, fit("§7" + load, pw - 12), px + pw / 2, py + 18, -1);
      } else {
         drawCenteredString(fontRendererObj, "§7Віддані предмети йдуть у проєкт, залишок повертається", px + pw / 2, py + 18, -1);
      }
      List<HubRow> rows = rows();
      HubRow current = current(rows);
      if (rows.isEmpty()) {
         drawCenteredString(fontRendererObj, admin ? "§7Зараз ніхто не будує" : "§7Немає ваших чи відкритих проєктів", px + pw / 2, listY + 12, -1);
      }
      for (int i = 0; i < visibleRows && scroll + i < rows.size(); i++) {
         HubRow r = rows.get(scroll + i);
         int y = listY + i * ROW_H;
         Gui.drawRect(px + 6, y, px + pw - 6, y + ROW_H - 2, r == current ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
         String status = r.status == HubRow.ACTIVE ? "§a▶" : r.status == HubRow.PAUSED ? "§e❚❚" : "§b…";
         fontRendererObj.drawString(fit(status + " §f" + r.owner + " §7· §f" + r.project + (r.shared ? " §d[спільний]" : ""), pw - 24),
               px + 11, y + 2, -1);
         String info = "§7" + r.placed + "/" + r.total + (admin ? "  навантаження: §6" + String.format("%.2f мс", r.ms) : "")
               + (r.note.length() > 0 ? "  §8" + r.note : "");
         fontRendererObj.drawString(fit(info, pw - 24), px + 11, y + 12, -1);
      }
      if (!admin && current != null) {
         int y = listY + visibleRows * ROW_H + 4;
         int half = (pw - 18) / 2;
         column("§eЩе потрібно:", current.need.length() > 0 ? current.need : "§aвсе внесено", px + 8, y, half);
         column("§eВнесок:", current.donors.length() > 0 ? current.donors : "§7поки ніхто", px + 10 + half, y, half);
      }
      super.drawScreen(mouseX, mouseY, partial);
   }

   private void column(String title, String text, int x, int y, int w) {
      fontRendererObj.drawString(title, x, y, -1);
      int bottom = py + ph - 50;
      for (String line : text.split("\n")) {
         y += 10;
         if (y + 8 > bottom) {
            break;
         }
         fontRendererObj.drawString(fit(line, w), x, y, DarkPurpleStyle.TEXT_PRIMARY);
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
