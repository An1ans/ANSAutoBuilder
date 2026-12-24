package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicUploadChunk;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.SchematicGuard;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

@SideOnly(Side.CLIENT)
public class GuiPublishSchematic extends GuiScreen {
   private final GuiScreen parentScreen;
   private final File file;
   private int selectedCat = PublicSchematicManager.CATEGORIES.length - 1;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private String errorMsg = null;
   private int visibility = 0;
   private GuiTextField members;
   private DarkPurpleStyle.StyledButton access;
   private int rowHeight = 16;
   private static final int BTN_PUBLISH = 1;
   private static final int BTN_BACK = 2;

   public GuiPublishSchematic(GuiScreen var1, File var2) {
      this.parentScreen = var1;
      this.file = var2;
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 12, 360);
      this.panelH = Math.min(this.height - 12, 242);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.listX = this.panelX + 18;
      this.listY = this.panelY + 48;
      this.listW = this.panelW - 36;
      this.rowHeight = 17;
      this.listH = this.rowHeight * 5 + 6;
      this.access = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 18, this.listY + this.listH + 5, this.listW, 18, "Доступ: " + PublicSchematicManager.visibilityName(this.visibility), false
      );
      this.buttonList.add(this.access);
      String var1 = this.members == null ? "" : this.members.getText();
      this.members = new GuiTextField(this.fontRendererObj, this.listX, this.listY + this.listH + 36, this.listW, 17);
      this.members.setMaxStringLength(700);
      this.members.setText(var1);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(1, this.panelX + 18, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Опублікувати", true));
      this.buttonList
         .add(
            new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW / 2 + 4, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Скасувати", false)
         );
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.visibility == 2) {
         this.members.mouseClicked(var1, var2, var3);
      }

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 4) / this.rowHeight + (var1 >= this.listX + this.listW / 2 ? 5 : 0);
         if (var4 >= 0 && var4 < PublicSchematicManager.CATEGORIES.length) {
            this.selectedCat = var4;
         }
      }
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 3) {
         this.visibility = (this.visibility + 1) % 3;
         this.access.displayString = "Доступ: " + PublicSchematicManager.visibilityName(this.visibility);
         this.members.setFocused(false);
      } else if (var1.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (var1.id == 1) {
         try {
            if (this.file.length() > 4194304L) {
               this.errorMsg = "Макс. 4 МБ";
               return;
            }

            if (this.visibility == 2 && this.members.getText().trim().isEmpty()) {
               this.errorMsg = "Вкажіть учасників команди";
               return;
            }

            byte[] var2 = Files.readAllBytes(this.file.toPath());
            SchematicGuard.validate(this.file.getName(), var2);
            if (var2.length > 4194304) {
               this.errorMsg = "Файл занадто великий (макс. 4 МБ)!";
               return;
            }

            String var3 = PublicSchematicManager.CATEGORIES[this.selectedCat];
            short var4 = 16384;
            int var5 = 0;
            if (var2.length == 0) {
               PacketHandler.INSTANCE.sendToServer(new PacketPublicUploadChunk(this.file.getName(), var3, true, true, new byte[0]));
            } else {
               while (var5 < var2.length) {
                  int var6 = Math.min(var2.length, var5 + var4);
                  byte[] var7 = Arrays.copyOfRange(var2, var5, var6);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           this.file.getName(), var3, var5 == 0, var6 >= var2.length, var7, this.visibility, this.members.getText()
                        )
                     );
                  var5 = var6;
               }
            }

            this.mc.displayGuiScreen(this.parentScreen);
         } catch (Throwable var8) {
            this.errorMsg = "Помилка читання файлу: " + var8.getMessage();
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lПублікація схеми на сервер", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.drawCenteredString(this.fontRendererObj, "§7Оберіть категорію для: §e" + this.file.getName(), this.panelX + this.panelW / 2, this.panelY + 26, -7035976);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);

      for (int var4 = 0; var4 < PublicSchematicManager.CATEGORIES.length; var4++) {
         int var5 = this.listY + 4 + var4 % 5 * this.rowHeight;
         int var6 = this.listX + var4 / 5 * (this.listW / 2);
         if (var4 == this.selectedCat) {
            Gui.drawRect(var6 + 2, var5 - 1, var6 + this.listW / 2 - 2, var5 + 15, DarkPurpleStyle.BORDER_PURPLE);
         }

         this.fontRendererObj
            .drawString(this.fontRendererObj.trimStringToWidth(PublicSchematicManager.CATEGORIES[var4], this.listW / 2 - 12), var6 + 5, var5 + 3, -1906448);
      }

      if (this.visibility == 2) {
         this.fontRendererObj.drawString("Імена онлайн / UUID, через кому", this.listX, this.listY + this.listH + 25, -7035976);
         this.members.drawTextBox();
      } else {
         this.fontRendererObj.drawString("Для оновлення проєкту: Бібліотека → Нова версія", this.listX, this.listY + this.listH + 32, -7035976);
      }

      if (this.errorMsg != null) {
         this.drawCenteredString(this.fontRendererObj, "§c" + this.errorMsg, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -43691);
      }

      super.drawScreen(var1, var2, var3);
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 != 1 && this.visibility == 2 && this.members.isFocused()) {
         this.members.textboxKeyTyped(var1, var2);
      } else {
         super.keyTyped(var1, var2);
      }
   }

   public void updateScreen() {
      if (this.members != null) {
         this.members.updateCursorCounter();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
