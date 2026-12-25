package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.builder.BuildOrder;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketTaskAction;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiTaskManager extends GuiScreen {
   private static final int ROW_H = 34;
   private final GuiScreen parentScreen;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private int scrollOffset = 0;
   private int selectedIdx = -1;
   private DarkPurpleStyle.StyledButton btnPauseResume;
   private DarkPurpleStyle.StyledButton btnMoveUp;
   private DarkPurpleStyle.StyledButton btnCancelTask;
   private static final int BTN_PAUSE_RESUME = 1;
   private static final int BTN_MOVE_UP = 2;
   private static final int BTN_CANCEL_TASK = 3;
   private static final int BTN_REFRESH = 4;
   private static final int BTN_BACK = 5;
   private int ticks;
   private String selection;

   public GuiTaskManager(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 20, 440);
      this.panelH = Math.min(this.height - 20, 290);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 38;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 102;
      this.visibleRows = Math.max(3, (this.listH - 4) / 34);
      int value = (this.panelW - 44) / 3;
      int value2 = this.panelY + this.panelH - 54;
      this.btnPauseResume = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, value2, value, 20, "Пауза / Продовж.", true);
      this.btnMoveUp = new DarkPurpleStyle.StyledButton(2, this.panelX + 22 + value, value2, value, 20, "Підняти в черзі", false);
      this.btnCancelTask = new DarkPurpleStyle.StyledButton(3, this.panelX + 28 + 2 * value, value2, value, 20, "Скасувати", false);
      this.buttonList.add(this.btnPauseResume);
      this.buttonList.add(this.btnMoveUp);
      this.buttonList.add(this.btnCancelTask);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(4, this.panelX + 16, this.panelY + this.panelH - 28, value, 20, "Оновити", false));
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(5, this.panelX + this.panelW - 16 - value, this.panelY + this.panelH - 28, value, 20, "Назад", false));
      PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      this.updateButtons();
   }

   public static ClientStatusCache.TaskInfo active() {
      for (ClientStatusCache.TaskInfo taskInfo : ClientStatusCache.tasks) {
         if (taskInfo.status == 0 || taskInfo.status == 1) {
            return taskInfo;
         }
      }

      return null;
   }

   public static void quickPause() {
      ClientStatusCache.TaskInfo taskInfo = active();
      if (taskInfo != null || ClientStatusCache.buildActive) {
         boolean flag = taskInfo == null ? ClientStatusCache.buildPaused : taskInfo.status == 1;
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(flag ? 5 : 4, taskInfo == null ? "" : taskInfo.taskId));
      }
   }

   public void updateScreen() {
      super.updateScreen();
      if (++this.ticks % 20 == 0) {
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      }

      this.updateButtons();
   }

   private void updateButtons() {
      List list = ClientStatusCache.tasks;
      this.selectedIdx = -1;

      for (int index = 0; index < list.size(); index++) {
         if (((ClientStatusCache.TaskInfo)list.get(index)).taskId.equals(this.selection)) {
            this.selectedIdx = index;
            break;
         }
      }

      if (this.selectedIdx < 0 && !list.isEmpty() && ((ClientStatusCache.TaskInfo)list.get(0)).status != 2) {
         this.selectedIdx = 0;
         this.selection = ((ClientStatusCache.TaskInfo)list.get(0)).taskId;
      }

      this.scrollOffset = Math.max(0, Math.min(this.scrollOffset, list.size() - this.visibleRows));
      boolean size2 = this.selectedIdx >= 0 && this.selectedIdx < list.size();
      ClientStatusCache.TaskInfo taskInfo = active();
      this.btnPauseResume.enabled = taskInfo != null || ClientStatusCache.buildActive;
      this.btnPauseResume.displayString = (taskInfo == null ? !ClientStatusCache.buildPaused : taskInfo.status != 1) ? "Пауза" : "Продовжити";
      this.btnMoveUp.enabled = size2 && ((ClientStatusCache.TaskInfo)list.get(this.selectedIdx)).status == 2 && this.selectedIdx > 1;
      this.btnCancelTask.enabled = size2;
   }

   protected void actionPerformed(GuiButton guiButton) {
      List list = ClientStatusCache.tasks;
      ClientStatusCache.TaskInfo taskInfo = this.selectedIdx >= 0
            && this.selectedIdx < list.size()
            && ((ClientStatusCache.TaskInfo)list.get(this.selectedIdx)).taskId.equals(this.selection)
         ? (ClientStatusCache.TaskInfo)list.get(this.selectedIdx)
         : null;
      switch (guiButton.id) {
         case 1:
            quickPause();
            break;
         case 2:
            if (taskInfo != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(2, taskInfo.taskId));
            }
            break;
         case 3:
            if (taskInfo != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(1, taskInfo.taskId));
               this.selectedIdx = -1;
            }
            break;
         case 4:
            PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
            break;
         case 5:
            this.mc.displayGuiScreen(this.parentScreen);
      }

      this.updateButtons();
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 2) / 34;
         int value5 = this.scrollOffset + value4;
         List list = ClientStatusCache.tasks;
         if (value4 < this.visibleRows && value5 >= 0 && value5 < list.size()) {
            this.selectedIdx = value5;
            this.selection = ((ClientStatusCache.TaskInfo)list.get(value5)).taskId;
            this.updateButtons();
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, ClientStatusCache.tasks.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lПроєкти та менеджер завдань", this.panelX + this.panelW / 2, this.panelY + 14, DarkPurpleStyle.TEXT_PRIMARY);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      List list = ClientStatusCache.tasks;
      if (list.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj,
            ClientStatusCache.buildActive ? "Оновлення стану будівництва…" : "Черга порожня",
            this.listX + this.listW / 2,
            this.listY + this.listH / 2 - 4,
            DarkPurpleStyle.TEXT_MUTED
         );
      } else {
         for (int index = 0; index < this.visibleRows; index++) {
            int value3 = this.scrollOffset + index;
            if (value3 >= list.size()) {
               break;
            }

            ClientStatusCache.TaskInfo taskInfo = (ClientStatusCache.TaskInfo)list.get(value3);
            int value4 = this.listY + 2 + index * 34;
            boolean flag = value3 == this.selectedIdx;
            Gui.drawRect(this.listX + 2, value4, this.listX + this.listW - 2, value4 + 34 - 2, flag ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
            if (taskInfo.total > 0) {
               Gui.drawRect(
                  this.listX + 3,
                  value4 + 34 - 4,
                  this.listX + 3 + (int)((this.listW - 6) * Math.min(1.0, (double)taskInfo.placed / taskInfo.total)),
                  value4 + 34 - 2,
                  DarkPurpleStyle.ACCENT_GLOW
               );
            }

            String text = taskInfo.status == 0 ? "§a[АКТИВНЕ]" : (taskInfo.status == 1 ? "§e[ПАУЗА]" : "§b[ЧЕРГА]");
            this.fontRendererObj
               .drawString(this.fontRendererObj.trimStringToWidth(text + " §f" + taskInfo.projectName, this.listW - 18), this.listX + 8, value4 + 5, DarkPurpleStyle.TEXT_PRIMARY);
            String text2 = "Прогрес: §6" + taskInfo.placed + "/" + taskInfo.total + " §7| Порядок: §b" + BuildOrder.fromOrdinal(taskInfo.buildOrder).displayName;
            this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(text2, this.listW - 18), this.listX + 8, value4 + 18, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      this.updateButtons();
      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
