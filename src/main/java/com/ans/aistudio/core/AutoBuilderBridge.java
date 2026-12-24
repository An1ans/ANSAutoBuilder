package com.ans.aistudio.core;

import com.ans.autobuilder.client.gui.GuiAutoBuildConfirm;
import com.ans.autobuilder.compat.SchematicaHelper;
import net.minecraft.client.Minecraft;

public final class AutoBuilderBridge {
   private AutoBuilderBridge() {
   }

   public static boolean isAutoBuilderInstalled() {
      return true;
   }

   public static String orderAndBuild(StudioDocument var0) {
      Minecraft var1 = Minecraft.getMinecraft();
      if (var1.thePlayer != null && var0 != null && var0.pushToSchematica(var1.thePlayer)) {
         StudioPersistence.exportBom(var0, StudioStats.compute(var0));
         var1.displayGuiScreen(new GuiAutoBuildConfirm(var1.currentScreen, SchematicaHelper.collectBlocksWithStats()));
         return "Перевір матеріали та підтвердь будівництво";
      } else {
         return "Не вдалося передати схему";
      }
   }
}
