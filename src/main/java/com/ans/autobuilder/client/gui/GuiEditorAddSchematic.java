package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiEditorAddSchematic extends GuiScreen {
   private static final int ROW_H = 22;
   private static final int BTN_CANCEL = 1;
   private final GuiScreen parentScreen;
   private final List<File> allFiles = new ArrayList<>();
   private final List<File> filtered = new ArrayList<>();
   private GuiTextField tfSearch;
   private String searchText = "";
   private int scrollOffset = 0;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;

   public GuiEditorAddSchematic(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
   }

   private void scanFiles() {
      this.allFiles.clear();
      File file = ConfigurationHandler.schematicDirectory;
      if (file == null && this.mc != null) {
         file = new File(this.mc.mcDataDir, "schematics");
      }

      if (file != null && file.exists()) {
         File[] fileArray = file.listFiles();
         if (fileArray != null) {
            Arrays.sort((Object[])fileArray);

            for (int index = 0; index < fileArray.length; index++) {
               String text = fileArray[index].getName().toLowerCase();
               if (fileArray[index].isFile()
                  && (text.endsWith(".schematic") || text.endsWith(".litematic") || text.endsWith(".schem") || text.endsWith(".nbt") || text.endsWith(".bp"))) {
                  this.allFiles.add(fileArray[index]);
               }
            }
         }
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String text = this.searchText == null ? "" : this.searchText.trim().toLowerCase();

      for (int index = 0; index < this.allFiles.size(); index++) {
         File file = this.allFiles.get(index);
         if (text.isEmpty() || file.getName().toLowerCase().contains(text)) {
            this.filtered.add(file);
         }
      }

      int max2 = Math.max(0, this.filtered.size() - Math.max(1, this.visibleRows));
      if (this.scrollOffset > max2) {
         this.scrollOffset = max2;
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.scanFiles();
      this.panelW = Math.min(this.width - 24, 460);
      this.panelH = Math.min(this.height - 24, 300);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 12, this.panelY + 34, this.panelW - 24, 18);
      this.tfSearch.setMaxStringLength(64);
      this.tfSearch.setText(this.searchText);
      this.tfSearch.setFocused(true);
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 58;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - 96;
      this.visibleRows = Math.max(3, (this.listH - 4) / 22);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(1, this.panelX + this.panelW - 122, this.panelY + this.panelH - 30, 110, 20, "Скасувати", false));
      this.rebuildFiltered();
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.tfSearch != null && this.tfSearch.textboxKeyTyped(character, value)) {
         this.searchText = this.tfSearch.getText();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (this.tfSearch != null) {
         this.tfSearch.mouseClicked(value, value2, value3);
      }

      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 2) / 22;
         int value5 = this.scrollOffset + value4;
         if (value5 >= 0 && value5 < this.filtered.size()) {
            File file = this.filtered.get(value5);
            int floor2 = (int)Math.floor(this.mc.thePlayer.posX) + 1;
            int floor3 = (int)Math.floor(this.mc.thePlayer.posY);
            int floor4 = (int)Math.floor(this.mc.thePlayer.posZ) + 1;
            SchematicEditorState.addSchematicFile(file, floor2, floor3, floor4);
            SchematicEditorState.syncToActiveHologram();
            if (this.mc.thePlayer != null) {
               this.mc.thePlayer.addChatMessage(new ChatComponentText("§d[Редактор]§f Додано в сцену: §e" + file.getName()));
            }

            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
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
      this.drawCenteredString(this.fontRendererObj, "§lДодати схему до сцени", this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Усі формати (.schematic/.litematic/.schem/.nbt/.bp): (" + this.filtered.size() + ")",
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         DarkPurpleStyle.TEXT_MUTED
      );
      if (this.tfSearch != null) {
         DarkPurpleStyle.field(this.tfSearch);
      }

      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.filtered.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj, "Схеми не знайдено у папці schematics/", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED
         );
      } else {
         for (int index = 0; index < this.visibleRows; index++) {
            int value3 = this.scrollOffset + index;
            if (value3 >= this.filtered.size()) {
               break;
            }

            File file = this.filtered.get(value3);
            int value4 = this.listY + 2 + index * 22;
            boolean flag = value >= this.listX && value <= this.listX + this.listW && value2 >= value4 && value2 < value4 + 22;
            if (flag) {
               Gui.drawRect(this.listX + 2, value4, this.listX + this.listW - 2, value4 + 22 - 1, DarkPurpleStyle.ROW);
            }

            this.fontRendererObj.drawString("§e+ §f" + file.getName(), this.listX + 8, value4 + 7, DarkPurpleStyle.TEXT_PRIMARY);
            String text = String.format("§8%.1f KB", file.length() / 1024.0);
            int stringWidth = this.fontRendererObj.getStringWidth(text);
            this.fontRendererObj.drawString(text, this.listX + this.listW - stringWidth - 8, value4 + 7, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
