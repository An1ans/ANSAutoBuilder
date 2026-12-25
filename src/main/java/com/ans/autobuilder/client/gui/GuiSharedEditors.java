package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicListRequest;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

@SideOnly(Side.CLIENT)
public final class GuiSharedEditors extends GuiScreen {
   private final GuiScreen parent;
   private final ClientPublicCache.PublicItem entry;
   private GuiTextField names;
   private int x;
   private int y;
   private int w;
   private int h;
   private String status = "";

   public GuiSharedEditors(GuiScreen guiScreen, ClientPublicCache.PublicItem publicItem) {
      this.parent = guiScreen;
      this.entry = publicItem;
   }

   public void initGui() {
      this.w = Math.min(440, this.width - 12);
      this.h = Math.min(154, this.height - 8);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      this.buttonList.clear();
      String text = this.names == null ? String.join(",", this.entry.editors) : this.names.getText();
      this.names = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + 53, this.w - 111, 20);
      this.names.setMaxStringLength(700);
      this.names.setText(text);
      buttonList.add(new DarkPurpleStyle.StyledButton(8,x+w-94,y+53,82,20,"Гравці",true));
      int value = (this.w - 30) / 2;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, this.x + 12, this.y + this.h - 29, value, 20, "Зберегти", true));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.x + 18 + value, this.y + this.h - 29, value, 20, "Назад", false));
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 8) {mc.displayGuiScreen(new PlayerPicker(this,names)); return;}
      if (guiButton.id == 1) {
         PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(3, this.entry.id, 0, this.names.getText()));
         this.status = "Запит надіслано. Результат у чаті.";
      } else {
         this.mc.displayGuiScreen(this.parent);
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.drawCenteredString(this.fontRendererObj, "Командні редактори • v" + this.entry.revision, this.x + this.w / 2, this.y + 10, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj.drawString("Імена онлайн або UUID, через кому", this.x + 12, this.y + 27, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Лише наявні учасники команди", this.x + 12, this.y + 39, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.names);
      this.fontRendererObj
         .drawString(this.fontRendererObj.trimStringToWidth("Порожній список = ніхто. Редактори не змінюють ACL.", this.w - 24), this.x + 12, this.y + 79, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(this.status, this.w - 24), this.x + 12, this.y + 94, DarkPurpleStyle.TEXT_PRIMARY);
      super.drawScreen(value, value2, amount);
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      this.names.mouseClicked(value, value2, value3);
   }

   protected void keyTyped(char character, int value) {
      if (value != 1 && this.names.isFocused()) {
         this.names.textboxKeyTyped(character, value);
      } else {
         super.keyTyped(character, value);
      }
   }

   public void updateScreen() {
      this.names.updateCursorCounter();
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

