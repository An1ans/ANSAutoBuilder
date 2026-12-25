package com.ans.autobuilder.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

@SideOnly(Side.CLIENT)
final class RedButton extends GuiButton {
   RedButton(int id, int x, int y, int w, int h, String text) {
      super(id, x, y, w, h, text);
   }

   @Override
   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (visible) {
         field_146123_n = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
         drawRect(xPosition, yPosition, xPosition + width, yPosition + height, 0xFFFF6666);
         drawRect(xPosition + 1, yPosition + 1, xPosition + width - 1, yPosition + height - 1, field_146123_n ? 0xFFE52B2B : 0xFFB71C1C);
         drawCenteredString(mc.fontRenderer, displayString, xPosition + width / 2, yPosition + (height - 8) / 2, 0xFFFFFF);
      }
   }
}
