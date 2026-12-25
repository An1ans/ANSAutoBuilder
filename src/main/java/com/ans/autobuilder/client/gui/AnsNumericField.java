package com.ans.autobuilder.client.gui;

import com.github.lunatrius.core.client.gui.GuiNumericField;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;

/** LunatriusCore's number field in the mod's look; its behaviour is untouched. */
@SideOnly(Side.CLIENT)
public final class AnsNumericField extends GuiNumericField {
   private final GuiTextField text = ReflectionHelper.getPrivateValue(GuiNumericField.class, this, "guiTextField");
   private final GuiButton dec = ReflectionHelper.getPrivateValue(GuiNumericField.class, this, "guiButtonDec");
   private final GuiButton inc = ReflectionHelper.getPrivateValue(GuiNumericField.class, this, "guiButtonInc");

   public AnsNumericField(FontRenderer font, int id, int x, int y, int w, int h) {
      super(font, id, x, y, w, h);
   }

   @Override
   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (!visible) return;
      DarkPurpleStyle.field(text);
      for (GuiButton b : new GuiButton[]{dec, inc}) {
         boolean over = mouseX >= b.xPosition && mouseY >= b.yPosition && mouseX < b.xPosition + b.width && mouseY < b.yPosition + b.height;
         int color = DarkPurpleStyle.plate(b.xPosition, b.yPosition, b.width, b.height, DarkPurpleStyle.NORMAL, b.enabled, over);
         DarkPurpleStyle.label(b.displayString.equals("-") ? "−" : b.displayString, b.xPosition, b.yPosition, b.width, b.height, color);
      }
   }
}
