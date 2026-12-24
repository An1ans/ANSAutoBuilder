package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.GuiAnsStudio;
import com.ans.aistudio.proxy.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public final class BuilderHub {
   private BuilderHub() {
   }

   public static GuiScreen open() {
      return new GuiStyledControl(null);
   }

   public static void studio() {
      Minecraft.getMinecraft().displayGuiScreen(new GuiAnsStudio(ClientProxy.getActiveDocument(), 0));
   }
}
