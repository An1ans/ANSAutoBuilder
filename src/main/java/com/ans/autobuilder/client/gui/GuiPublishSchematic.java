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

   public GuiPublishSchematic(GuiScreen guiScreen, File file2) {
      this.parentScreen = guiScreen;
      this.file = file2;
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
      String text = this.members == null ? "" : this.members.getText();
      this.members = new GuiTextField(this.fontRendererObj, this.listX, this.listY + this.listH + 36, this.listW, 17);
      this.members.setMaxStringLength(700);
      this.members.setText(text);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(1, this.panelX + 18, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Опублікувати", true));
      this.buttonList
         .add(
            new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW / 2 + 4, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Скасувати", false)
         );
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (this.visibility == 2) {
         this.members.mouseClicked(value, value2, value3);
      }

      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 4) / this.rowHeight + (value >= this.listX + this.listW / 2 ? 5 : 0);
         if (value4 >= 0 && value4 < PublicSchematicManager.CATEGORIES.length) {
            this.selectedCat = value4;
         }
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 3) {
         this.visibility = (this.visibility + 1) % 3;
         this.access.displayString = "Доступ: " + PublicSchematicManager.visibilityName(this.visibility);
         this.members.setFocused(false);
      } else if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         try {
            if (this.file.length() > 4194304L) {
               this.errorMsg = "Макс. 4 МБ";
               return;
            }

            if (this.visibility == 2 && this.members.getText().trim().isEmpty()) {
               this.errorMsg = "Вкажіть учасників команди";
               return;
            }

            byte[] byteArray = Files.readAllBytes(this.file.toPath());
            SchematicGuard.validate(this.file.getName(), byteArray);
            if (byteArray.length > 4194304) {
               this.errorMsg = "Файл занадто великий (макс. 4 МБ)!";
               return;
            }

            String text = PublicSchematicManager.CATEGORIES[this.selectedCat];
            short value = 16384;
            int value2 = 0;
            if (byteArray.length == 0) {
               PacketHandler.INSTANCE.sendToServer(new PacketPublicUploadChunk(this.file.getName(), text, true, true, new byte[0]));
            } else {
               while (value2 < byteArray.length) {
                  int min2 = Math.min(byteArray.length, value2 + value);
                  byte[] byteArray2 = Arrays.copyOfRange(byteArray, value2, min2);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           this.file.getName(), text, value2 == 0, min2 >= byteArray.length, byteArray2, this.visibility, this.members.getText()
                        )
                     );
                  value2 = min2;
               }
            }

            this.mc.displayGuiScreen(this.parentScreen);
         } catch (Throwable throwable) {
            this.errorMsg = "Помилка читання файлу: " + throwable.getMessage();
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lПублікація схеми на сервер", this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(this.fontRendererObj, "§7Оберіть категорію для: §e" + this.file.getName(), this.panelX + this.panelW / 2, this.panelY + 26, DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);

      for (int index = 0; index < PublicSchematicManager.CATEGORIES.length; index++) {
         int value3 = this.listY + 4 + index % 5 * this.rowHeight;
         int value4 = this.listX + index / 5 * (this.listW / 2);
         if (index == this.selectedCat) {
            Gui.drawRect(value4 + 2, value3 - 1, value4 + this.listW / 2 - 2, value3 + 15, DarkPurpleStyle.BORDER_PURPLE);
         }

         this.fontRendererObj
            .drawString(this.fontRendererObj.trimStringToWidth(PublicSchematicManager.CATEGORIES[index], this.listW / 2 - 12), value4 + 5, value3 + 3, DarkPurpleStyle.TEXT_PRIMARY);
      }

      if (this.visibility == 2) {
         this.fontRendererObj.drawString("Імена онлайн / UUID, через кому", this.listX, this.listY + this.listH + 25, DarkPurpleStyle.TEXT_MUTED);
         DarkPurpleStyle.field(this.members);
      } else {
         this.fontRendererObj.drawString("Для оновлення проєкту: Бібліотека → Нова версія", this.listX, this.listY + this.listH + 32, DarkPurpleStyle.TEXT_MUTED);
      }

      if (this.errorMsg != null) {
         this.drawCenteredString(this.fontRendererObj, "§c" + this.errorMsg, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -43691);
      }

      super.drawScreen(value, value2, amount);
   }

   protected void keyTyped(char character, int value) {
      if (value != 1 && this.visibility == 2 && this.members.isFocused()) {
         this.members.textboxKeyTyped(character, value);
      } else {
         super.keyTyped(character, value);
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
