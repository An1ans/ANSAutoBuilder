package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketJournalPage;
import com.ans.autobuilder.network.PacketJournalRequest;
import com.ans.autobuilder.server.BuildJournal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Admin panel: who built where and when, searched by player and coordinates. */
@SideOnly(Side.CLIENT)
public class GuiJournal extends GuiScreen {
   private static final int ROW_H = 34;
   private static final int FIND = 1, HERE = 2, ALL = 3, PREV = 4, NEXT = 5, BACK = 6;
   private static final String[] LABELS = {"Гравець", "X", "Z", "Радіус"};
   private final GuiScreen parent;
   private final SimpleDateFormat time = new SimpleDateFormat("dd.MM.yyyy HH:mm");
   private final GuiTextField[] fields = new GuiTextField[4];
   private final String[] texts = {"", "", "", "32"};
   private int px, py, pw, ph, listY, visibleRows, scroll, page;
   private String error = "";
   private long askedMs;
   private PacketJournalPage shown;

   public GuiJournal(GuiScreen parent) {
      this.parent = parent;
      PacketJournalPage.last = null;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      pw = Math.min(width - 12, 440);
      ph = Math.min(height - 12, 300);
      px = (width - pw) / 2;
      py = (height - ph) / 2;
      listY = py + 74;
      visibleRows = Math.max(1, (ph - 74 - 30) / ROW_H);
      int w = (pw - 12 - 12) / 4;
      for (int i = 0; i < 4; i++) {
         fields[i] = new GuiTextField(fontRendererObj, px + 6 + i * (w + 4), py + 30, w, 16);
         fields[i].setMaxStringLength(i == 0 ? 16 : 9);
         fields[i].setText(texts[i]);
      }
      buttonList.clear();
      row(py + 50, new int[] {FIND, HERE, ALL}, new String[] {"Знайти", "Біля мене", "Усі записи"});
      row(py + ph - 24, new int[] {PREV, NEXT, BACK}, new String[] {"Новіші", "Старіші", "Назад"});
      if (PacketJournalPage.last == null) {
         search(0);
      }
      updateButtons();
   }

   private void row(int y, int[] ids, String[] labels) {
      int w = (pw - 12 - 4 * (ids.length - 1)) / ids.length;
      for (int i = 0; i < ids.length; i++) {
         buttonList.add(new DarkPurpleStyle.StyledButton(ids[i], px + 6 + i * (w + 4), y, w, 20, labels[i], ids[i] == FIND));
      }
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   /** Empty X and Z mean any place. */
   private void search(int toPage) {
      error = "";
      String x = texts[1].trim(), z = texts[2].trim();
      try {
         boolean anywhere = x.isEmpty() && z.isEmpty();
         int radius = anywhere ? -1 : Math.max(0, Integer.parseInt(texts[3].trim()));
         PacketHandler.INSTANCE.sendToServer(new PacketJournalRequest(texts[0].trim(), anywhere ? 0 : Integer.parseInt(x),
            anywhere ? 0 : Integer.parseInt(z), Math.min(radius, 30000000), toPage));
         PacketJournalPage.last = null;
         askedMs = System.currentTimeMillis();
         page = toPage;
         scroll = 0;
      } catch (NumberFormatException ex) {
         error = "§cX, Z і радіус мають бути цілими числами";
      }
   }

   private List<BuildJournal.Entry> rows() {
      return shown == null ? new ArrayList<BuildJournal.Entry>() : shown.rows;
   }

   private void updateButtons() {
      shown = PacketJournalPage.last;
      for (Object o : buttonList) {
         GuiButton b = (GuiButton)o;
         if (b.id == PREV) {
            b.enabled = page > 0;
         } else if (b.id == NEXT) {
            b.enabled = shown != null && (page + 1) * PacketJournalPage.SIZE < shown.found;
         }
      }
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id == BACK) {
         mc.displayGuiScreen(parent);
      } else if (button.id == PREV || button.id == NEXT) {
         search(page + (button.id == NEXT ? 1 : -1));
      } else {
         if (button.id == HERE) {
            set(1, String.valueOf(MathHelper.floor_double(mc.thePlayer.posX)));
            set(2, String.valueOf(MathHelper.floor_double(mc.thePlayer.posZ)));
         } else if (button.id == ALL) {
            set(0, "");
            set(1, "");
            set(2, "");
         }
         search(0);
      }
   }

   private void set(int i, String text) {
      texts[i] = text;
      fields[i].setText(text);
   }

   @Override
   protected void keyTyped(char character, int key) {
      if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
         search(0);
         return;
      }
      for (int i = 0; i < 4; i++) {
         if (key == Keyboard.KEY_TAB && fields[i].isFocused()) {
            fields[i].setFocused(false);
            fields[(i + 1) % 4].setFocused(true);
            return;
         }
         if (fields[i].textboxKeyTyped(character, key)) {
            texts[i] = fields[i].getText();
            return;
         }
      }
      super.keyTyped(character, key);
   }

   @Override
   protected void mouseClicked(int x, int y, int button) {
      for (GuiTextField field : fields) {
         field.mouseClicked(x, y, button);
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

   @Override
   public void updateScreen() {
      updateButtons();
      for (GuiTextField field : fields) {
         field.updateCursorCounter();
      }
   }

   private String fit(String s, int w) {
      return fontRendererObj.getStringWidth(s) <= w ? s : fontRendererObj.trimStringToWidth(s, w - 6) + "…";
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partial) {
      DarkPurpleStyle.dim(this.width, this.height);
      DarkPurpleStyle.drawOrnatePanel(px, py, pw, ph);
      drawCenteredString(fontRendererObj, "§lЖурнал будівництв" + (shown == null ? "" : " §7(знайдено: " + shown.found + ")"), px + pw / 2, py + 7, -1);
      for (int i = 0; i < 4; i++) {
         fontRendererObj.drawString("§7" + LABELS[i], fields[i].xPosition, py + 20, -1);
         DarkPurpleStyle.field(fields[i]);
      }
      List<BuildJournal.Entry> rows = rows();
      if (!error.isEmpty() || shown == null || rows.isEmpty()) {
         drawCenteredString(fontRendererObj, !error.isEmpty() ? error : shown == null ? System.currentTimeMillis() - askedMs < 5000L ? "§7Завантаження…" : "§cСервер не відповів. Журнал бачить лише адміністратор (OP)." : "§7Нічого не знайдено", px + pw / 2, listY + 12, -1);
      } else {
         for (int i = 0; i < visibleRows && scroll + i < rows.size(); i++) {
            BuildJournal.Entry e = rows.get(scroll + i);
            int y = listY + i * ROW_H;
            Gui.drawRect(px + 6, y, px + pw - 6, y + ROW_H - 2, DarkPurpleStyle.CARD_BG);
            String status = e.status == BuildJournal.DONE ? "§aзавершено" : e.status == BuildJournal.STOPPED ? "§cзупинено" : "§bбудує зараз";
            String[] lines = {
               "§e" + e.player + " §7· §f" + e.project,
               "§7" + time.format(new Date(e.start)) + " – " + (e.status == BuildJournal.RUNNING ? "…" : time.format(new Date(e.end)))
                  + "  " + status + " §7" + e.placed + "/" + e.total,
               "§7Вимір " + e.dim + ":  §f" + e.x1 + ", " + e.y1 + ", " + e.z1 + " §7→§f " + e.x2 + ", " + e.y2 + ", " + e.z2};
            for (int l = 0; l < 3; l++) {
               fontRendererObj.drawString(fit(lines[l], pw - 24), px + 11, y + 2 + l * 10, -1);
            }
         }
      }
      super.drawScreen(mouseX, mouseY, partial);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
