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

   public static String orderAndBuild(StudioDocument studioDocument24) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      if (minecraft2.thePlayer != null && studioDocument24 != null && studioDocument24.pushToSchematica(minecraft2.thePlayer)) {
         StudioPersistence.exportBom(studioDocument24, StudioStats.compute(studioDocument24));
         minecraft2.displayGuiScreen(new GuiAutoBuildConfirm(minecraft2.currentScreen, SchematicaHelper.collectBlocksWithStats()));
         return "Перевір матеріали та підтвердь будівництво";
      } else {
         return "Не вдалося передати схему";
      }
   }
}
