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
         DarkPurpleStyle.label(displayString, xPosition, yPosition, width, height, DarkPurpleStyle.plate(xPosition, yPosition, width, height, DarkPurpleStyle.DANGER, enabled, field_146123_n));
      }
   }
}
