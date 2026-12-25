package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import com.ans.autobuilder.client.editor.CablePipeTierManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiCableTierSwap extends GuiScreen {
   private static final int ROW_H = 26;
   private static final int BTN_ALL_UP = 1;
   private static final int BTN_ALL_DOWN = 2;
   private static final int BTN_CABLES_UP = 3;
   private static final int BTN_CABLES_DOWN = 4;
   private static final int BTN_PIPES_UP = 5;
   private static final int BTN_PIPES_DOWN = 6;
   private static final int BTN_REFRESH = 7;
   private static final int BTN_BACK = 8;
   private final GuiScreen parentScreen;
   private final boolean useEditorScene;
   private List<CablePipeTierManager.Entry> entries = new ArrayList<>();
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
   private String lastStatus = "";

   public GuiCableTierSwap(GuiScreen guiScreen, boolean flag) {
      this.parentScreen = guiScreen;
      this.useEditorScene = flag;
      this.rescan();
   }

   private void rescan() {
      this.entries = CablePipeTierManager.scanActive(this.useEditorScene);
      int max2 = Math.max(0, this.entries.size() - Math.max(1, this.visibleRows));
      if (this.scrollOffset > max2) {
         this.scrollOffset = max2;
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 18, 560);
      this.panelH = Math.min(this.height - 18, 330);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      int value = this.panelY + 38;
      int value2 = (this.panelW - 44) / 3;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 12, value, value2 / 2 - 2, 18, "Усі ↑", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.panelX + 12 + value2 / 2 + 2, value, value2 / 2 - 2, 18, "Усі ↓", false));
      int value3 = this.panelX + 22 + value2;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(3, value3, value, value2 / 2 - 2, 18, "Кабелі ↑", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(4, value3 + value2 / 2 + 2, value, value2 / 2 - 2, 18, "Кабелі ↓", false));
      int value4 = this.panelX + 32 + value2 * 2;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(5, value4, value, value2 / 2 - 2, 18, "Труби ↑", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(6, value4 + value2 / 2 + 2, value, value2 / 2 - 2, 18, "Труби ↓", false));
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 62;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - 110;
      this.visibleRows = Math.max(3, (this.listH - 4) / 26);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(7, this.panelX + 12, this.panelY + this.panelH - 30, 130, 20, "Оновити список", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 122, this.panelY + this.panelH - 30, 110, 20, "Назад", true));
      this.rescan();
   }

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
         case 1:
            int applyTierShift2 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, true, true);
            this.lastStatus = "§aПідвищено тір (+1) для §e" + applyTierShift2 + " §aкабелів/труб.";
            this.rescan();
            break;
         case 2:
            int applyTierShift3 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, true, true);
            this.lastStatus = "§eПонижено тір (-1) для §f" + applyTierShift3 + " §eкабелів/труб.";
            this.rescan();
            break;
         case 3:
            int applyTierShift4 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, true, false);
            this.lastStatus = "§aПідвищено кабелі/проводи (+1): §e" + applyTierShift4 + " §aшт.";
            this.rescan();
            break;
         case 4:
            int applyTierShift5 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, true, false);
            this.lastStatus = "§eПонижено кабелі/проводи (-1): §f" + applyTierShift5 + " §eшт.";
            this.rescan();
            break;
         case 5:
            int applyTierShift6 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, false, true);
            this.lastStatus = "§aПідвищено труби (+1): §e" + applyTierShift6 + " §aшт.";
            this.rescan();
            break;
         case 6:
            int applyTierShift7 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, false, true);
            this.lastStatus = "§eПонижено труби (-1): §f" + applyTierShift7 + " §eшт.";
            this.rescan();
            break;
         case 7:
            this.rescan();
            this.lastStatus = "§7Список оновлено.";
            break;
         case 8:
            this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (value3 == 0) {
         byte value4 = 78;
         byte value5 = 50;
         byte value6 = 18;
         int value7 = this.listX + this.listW - value4 - 6;
         int value8 = value7 - value5 - 4;
         int value9 = value8 - value5 - 4;

         for (int index = 0; index < this.visibleRows; index++) {
            int value10 = this.scrollOffset + index;
            if (value10 >= this.entries.size()) {
               break;
            }

            final CablePipeTierManager.Entry var12 = this.entries.get(value10);
            int value11 = this.listY + 2 + index * 26;
            int value12 = value11 + 4;
            if (value >= value7 && value <= value7 + value4 && value2 >= value12 && value2 <= value12 + value6) {
               this.mc
                  .displayGuiScreen(
                     new GuiRegistryBlockPicker(
                        this,
                        "Заміна: " + this.trim(var12.displayName, 26),
                        GuiRegistryBlockPicker.FilterMode.CABLES_AND_PIPES,
                        "",
                        new GuiRegistryBlockPicker.Callback() {
                           @Override
                           public void onPicked(GuiRegistryBlockPicker.PickResult value) {
                              int replaceEntryWithPicked2 = CablePipeTierManager.replaceEntryWithPicked(GuiCableTierSwap.this.useEditorScene, var12, value);
                              GuiCableTierSwap.this.lastStatus = "§aЗамінено " + replaceEntryWithPicked2 + " шт. на §b" + GuiCableTierSwap.this.trim(value.displayName, 24);
                              GuiCableTierSwap.this.rescan();
                           }
                        }
                     )
                  );
               return;
            }

            if (var12.tierIdx >= 0) {
               if (value >= value8 && value <= value8 + value5 && value2 >= value12 && value2 <= value12 + value6) {
                  int applyTierShift2 = CablePipeTierManager.applyTierShift(this.useEditorScene, var12.key, 1, true, true);
                  this.lastStatus = "§aПідвищено " + var12.displayName + " (+1): §e" + applyTierShift2 + " §aшт.";
                  this.rescan();
                  return;
               }

               if (value >= value9 && value <= value9 + value5 && value2 >= value12 && value2 <= value12 + value6) {
                  int applyTierShift3 = CablePipeTierManager.applyTierShift(this.useEditorScene, var12.key, -1, true, true);
                  this.lastStatus = "§eПонижено " + var12.displayName + " (-1): §f" + applyTierShift3 + " §eшт.";
                  this.rescan();
                  return;
               }
            }
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.entries.size() - this.visibleRows);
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
      String text = this.useEditorScene ? "Редактор" : "Активна схема";
      this.drawCenteredString(this.fontRendererObj, "§lАвтозаміна тірів кабелів і труб (" + text + ")", this.panelX + this.panelW / 2, this.panelY + 11, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Показано всі знайдені кабелі, проводи та труби — підвищуйте або понижуйте тір одним кліком",
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         DarkPurpleStyle.TEXT_MUTED
      );
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.entries.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj, "У схемі не знайдено кабелів або труб.", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED
         );
      } else {
         byte value3 = 78;
         byte value4 = 50;
         byte value5 = 18;
         int value6 = this.listX + this.listW - value3 - 6;
         int value7 = value6 - value4 - 4;
         int value8 = value7 - value4 - 4;

         for (int index = 0; index < this.visibleRows; index++) {
            int value9 = this.scrollOffset + index;
            if (value9 >= this.entries.size()) {
               break;
            }

            CablePipeTierManager.Entry entry = this.entries.get(value9);
            int value10 = this.listY + 2 + index * 26;
            int value11 = value10 + 4;
            this.fontRendererObj.drawString("[" + entry.kind.label + "]", this.listX + 6, value10 + 4, entry.kind.color);
            this.fontRendererObj.drawString(this.trim(entry.displayName, 28), this.listX + 102, value10 + 4, DarkPurpleStyle.TEXT_PRIMARY);
            String text2 = "Тір: §e" + entry.tierName + " §7| Кількість: §f" + entry.count;
            this.fontRendererObj.drawString(text2, this.listX + 6, value10 + 15, DarkPurpleStyle.TEXT_MUTED);
            boolean flag = value >= value6 && value <= value6 + value3 && value2 >= value11 && value2 <= value11 + value5;
            this.drawBtn(value6, value11, value3, value5, "Замінити (NEI)", flag ? DarkPurpleStyle.SELECTED : DarkPurpleStyle.CARD_BG, flag ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.BORDER_PURPLE);
            if (entry.tierIdx >= 0) {
               boolean flag2 = value >= value8 && value <= value8 + value4 && value2 >= value11 && value2 <= value11 + value5;
               this.drawBtn(
                  value8,
                  value11,
                  value4,
                  value5,
                  "↓ -1",
                  flag2 ? -867556742 : DarkPurpleStyle.CARD_BG,
                  flag2 ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED
               );
               boolean flag3 = value >= value7 && value <= value7 + value4 && value2 >= value11 && value2 <= value11 + value5;
               this.drawBtn(value7, value11, value4, value5, "↑ +1", flag3 ? DarkPurpleStyle.SELECTED : DarkPurpleStyle.CARD_BG, UiTheme.ACCENT_GREEN);
            }
         }
      }

      if (!this.lastStatus.isEmpty()) {
         this.fontRendererObj.drawString(this.lastStatus, this.panelX + 150, this.panelY + this.panelH - 24, DarkPurpleStyle.TEXT_PRIMARY);
      }

      super.drawScreen(value, value2, amount);
   }

   private void drawBtn(int value, int value2, int value3, int value4, String text, int value5, int value6) {
      Gui.drawRect(value, value2, value + value3, value2 + value4, value5);
      Gui.drawRect(value, value2, value + value3, value2 + 1, value6);
      Gui.drawRect(value, value2 + value4 - 1, value + value3, value2 + value4, value6);
      Gui.drawRect(value, value2, value + 1, value2 + value4, value6);
      Gui.drawRect(value + value3 - 1, value2, value + value3, value2 + value4, value6);
      this.drawCenteredString(this.fontRendererObj, text, value + value3 / 2, value2 + 5, DarkPurpleStyle.TEXT_PRIMARY);
   }

   private String trim(String text, int value) {
      if (text == null) {
         return "";
      } else {
         return text.length() > value ? text.substring(0, value - 1) + "…" : text;
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
