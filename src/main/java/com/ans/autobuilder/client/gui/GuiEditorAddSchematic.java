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

   public GuiEditorAddSchematic(GuiScreen var1) {
      this.parentScreen = var1;
   }

   private void scanFiles() {
      this.allFiles.clear();
      File var1 = ConfigurationHandler.schematicDirectory;
      if (var1 == null && this.mc != null) {
         var1 = new File(this.mc.mcDataDir, "schematics");
      }

      if (var1 != null && var1.exists()) {
         File[] var2 = var1.listFiles();
         if (var2 != null) {
            Arrays.sort((Object[])var2);

            for (int var3 = 0; var3 < var2.length; var3++) {
               String var4 = var2[var3].getName().toLowerCase();
               if (var2[var3].isFile()
                  && (var4.endsWith(".schematic") || var4.endsWith(".litematic") || var4.endsWith(".schem") || var4.endsWith(".nbt") || var4.endsWith(".bp"))) {
                  this.allFiles.add(var2[var3]);
               }
            }
         }
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String var1 = this.searchText == null ? "" : this.searchText.trim().toLowerCase();

      for (int var2 = 0; var2 < this.allFiles.size(); var2++) {
         File var3 = this.allFiles.get(var2);
         if (var1.isEmpty() || var3.getName().toLowerCase().contains(var1)) {
            this.filtered.add(var3);
         }
      }

      int var4 = Math.max(0, this.filtered.size() - Math.max(1, this.visibleRows));
      if (this.scrollOffset > var4) {
         this.scrollOffset = var4;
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

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (this.tfSearch != null && this.tfSearch.textboxKeyTyped(var1, var2)) {
         this.searchText = this.tfSearch.getText();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.keyTyped(var1, var2);
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.tfSearch != null) {
         this.tfSearch.mouseClicked(var1, var2, var3);
      }

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 2) / 22;
         int var5 = this.scrollOffset + var4;
         if (var5 >= 0 && var5 < this.filtered.size()) {
            File var6 = this.filtered.get(var5);
            int var7 = (int)Math.floor(this.mc.thePlayer.posX) + 1;
            int var8 = (int)Math.floor(this.mc.thePlayer.posY);
            int var9 = (int)Math.floor(this.mc.thePlayer.posZ) + 1;
            SchematicEditorState.addSchematicFile(var6, var7, var8, var9);
            SchematicEditorState.syncToActiveHologram();
            if (this.mc.thePlayer != null) {
               this.mc.thePlayer.addChatMessage(new ChatComponentText("§d[Редактор]§f Додано в сцену: §e" + var6.getName()));
            }

            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lДодати схему до сцени", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Усі формати (.schematic/.litematic/.schem/.nbt/.bp): (" + this.filtered.size() + ")",
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         -7035976
      );
      if (this.tfSearch != null) {
         this.tfSearch.drawTextBox();
      }

      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.filtered.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj, "Схеми не знайдено у папці schematics/", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976
         );
      } else {
         for (int var4 = 0; var4 < this.visibleRows; var4++) {
            int var5 = this.scrollOffset + var4;
            if (var5 >= this.filtered.size()) {
               break;
            }

            File var6 = this.filtered.get(var5);
            int var7 = this.listY + 2 + var4 * 22;
            boolean var8 = var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= var7 && var2 < var7 + 22;
            if (var8) {
               Gui.drawRect(this.listX + 2, var7, this.listX + this.listW - 2, var7 + 22 - 1, 2003711416);
            }

            this.fontRendererObj.drawString("§e+ §f" + var6.getName(), this.listX + 8, var7 + 7, -1906448);
            String var9 = String.format("§8%.1f KB", var6.length() / 1024.0);
            int var10 = this.fontRendererObj.getStringWidth(var9);
            this.fontRendererObj.drawString(var9, this.listX + this.listW - var10 - 8, var7 + 7, -7035976);
         }
      }

      super.drawScreen(var1, var2, var3);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
