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

   public GuiTaskManager(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 20, 440);
      this.panelH = Math.min(this.field_146295_m - 20, 290);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 38;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 102;
      this.visibleRows = Math.max(3, (this.listH - 4) / 34);
      int var1 = (this.panelW - 44) / 3;
      int var2 = this.panelY + this.panelH - 54;
      this.btnPauseResume = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, var2, var1, 20, "Пауза / Продовж.", true);
      this.btnMoveUp = new DarkPurpleStyle.StyledButton(2, this.panelX + 22 + var1, var2, var1, 20, "Підняти в черзі", false);
      this.btnCancelTask = new DarkPurpleStyle.StyledButton(3, this.panelX + 28 + 2 * var1, var2, var1, 20, "Скасувати", false);
      this.field_146292_n.add(this.btnPauseResume);
      this.field_146292_n.add(this.btnMoveUp);
      this.field_146292_n.add(this.btnCancelTask);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(4, this.panelX + 16, this.panelY + this.panelH - 28, var1, 20, "Оновити", false));
      this.field_146292_n
         .add(new DarkPurpleStyle.StyledButton(5, this.panelX + this.panelW - 16 - var1, this.panelY + this.panelH - 28, var1, 20, "Назад", false));
      PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      this.updateButtons();
   }

   public static ClientStatusCache.TaskInfo active() {
      for (ClientStatusCache.TaskInfo var1 : ClientStatusCache.tasks) {
         if (var1.status == 0 || var1.status == 1) {
            return var1;
         }
      }

      return null;
   }

   public static void quickPause() {
      ClientStatusCache.TaskInfo var0 = active();
      if (var0 != null || ClientStatusCache.buildActive) {
         boolean var1 = var0 == null ? ClientStatusCache.buildPaused : var0.status == 1;
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(var1 ? 5 : 4, var0 == null ? "" : var0.taskId));
      }
   }

   public void func_73876_c() {
      super.func_73876_c();
      if (++this.ticks % 20 == 0) {
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      }

      this.updateButtons();
   }

   private void updateButtons() {
      List var1 = ClientStatusCache.tasks;
      this.selectedIdx = -1;

      for (int var2 = 0; var2 < var1.size(); var2++) {
         if (((ClientStatusCache.TaskInfo)var1.get(var2)).taskId.equals(this.selection)) {
            this.selectedIdx = var2;
            break;
         }
      }

      if (this.selectedIdx < 0 && !var1.isEmpty() && ((ClientStatusCache.TaskInfo)var1.get(0)).status != 2) {
         this.selectedIdx = 0;
         this.selection = ((ClientStatusCache.TaskInfo)var1.get(0)).taskId;
      }

      this.scrollOffset = Math.max(0, Math.min(this.scrollOffset, var1.size() - this.visibleRows));
      boolean var4 = this.selectedIdx >= 0 && this.selectedIdx < var1.size();
      ClientStatusCache.TaskInfo var3 = active();
      this.btnPauseResume.field_146124_l = var3 != null || ClientStatusCache.buildActive;
      this.btnPauseResume.field_146126_j = (var3 == null ? !ClientStatusCache.buildPaused : var3.status != 1) ? "Пауза" : "Продовжити";
      this.btnMoveUp.field_146124_l = var4 && ((ClientStatusCache.TaskInfo)var1.get(this.selectedIdx)).status == 2 && this.selectedIdx > 1;
      this.btnCancelTask.field_146124_l = var4;
   }

   protected void func_146284_a(GuiButton var1) {
      List var2 = ClientStatusCache.tasks;
      ClientStatusCache.TaskInfo var3 = this.selectedIdx >= 0
            && this.selectedIdx < var2.size()
            && ((ClientStatusCache.TaskInfo)var2.get(this.selectedIdx)).taskId.equals(this.selection)
         ? (ClientStatusCache.TaskInfo)var2.get(this.selectedIdx)
         : null;
      switch (var1.field_146127_k) {
         case 1:
            quickPause();
            break;
         case 2:
            if (var3 != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(2, var3.taskId));
            }
            break;
         case 3:
            if (var3 != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(1, var3.taskId));
               this.selectedIdx = -1;
            }
            break;
         case 4:
            PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
            break;
         case 5:
            this.field_146297_k.func_147108_a(this.parentScreen);
      }

      this.updateButtons();
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 2) / 34;
         int var5 = this.scrollOffset + var4;
         List var6 = ClientStatusCache.tasks;
         if (var4 < this.visibleRows && var5 >= 0 && var5 < var6.size()) {
            this.selectedIdx = var5;
            this.selection = ((ClientStatusCache.TaskInfo)var6.get(var5)).taskId;
            this.updateButtons();
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, ClientStatusCache.tasks.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lПроєкти та менеджер завдань", this.panelX + this.panelW / 2, this.panelY + 14, -1906448);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      List var4 = ClientStatusCache.tasks;
      if (var4.isEmpty()) {
         this.func_73732_a(
            this.field_146289_q,
            ClientStatusCache.buildActive ? "Оновлення стану будівництва…" : "Черга порожня",
            this.listX + this.listW / 2,
            this.listY + this.listH / 2 - 4,
            -7035976
         );
      } else {
         for (int var5 = 0; var5 < this.visibleRows; var5++) {
            int var6 = this.scrollOffset + var5;
            if (var6 >= var4.size()) {
               break;
            }

            ClientStatusCache.TaskInfo var7 = (ClientStatusCache.TaskInfo)var4.get(var6);
            int var8 = this.listY + 2 + var5 * 34;
            boolean var9 = var6 == this.selectedIdx;
            Gui.func_73734_a(this.listX + 2, var8, this.listX + this.listW - 2, var8 + 34 - 2, var9 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
            if (var7.total > 0) {
               Gui.func_73734_a(
                  this.listX + 3,
                  var8 + 34 - 4,
                  this.listX + 3 + (int)((this.listW - 6) * Math.min(1.0, (double)var7.placed / var7.total)),
                  var8 + 34 - 2,
                  DarkPurpleStyle.ACCENT_GLOW
               );
            }

            String var10 = var7.status == 0 ? "§a[АКТИВНЕ]" : (var7.status == 1 ? "§e[ПАУЗА]" : "§b[ЧЕРГА]");
            this.field_146289_q
               .func_78276_b(this.field_146289_q.func_78269_a(var10 + " §f" + var7.projectName, this.listW - 18), this.listX + 8, var8 + 5, -1906448);
            String var11 = "Прогрес: §6" + var7.placed + "/" + var7.total + " §7| Порядок: §b" + BuildOrder.fromOrdinal(var7.buildOrder).displayName;
            this.field_146289_q.func_78276_b(this.field_146289_q.func_78269_a(var11, this.listW - 18), this.listX + 8, var8 + 18, -7035976);
         }
      }

      this.updateButtons();
      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
      return false;
   }
}
