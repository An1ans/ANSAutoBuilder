package com.ans.aistudio.proxy;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.command.CommandStudio;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.WorldOverlayRenderer;
import com.ans.aistudio.gui.GuiAnsStudio;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
   public static KeyBinding keyOpenStudio;
   public static KeyBinding keyOpenAi;
   public static KeyBinding keyOpenReplace;
   public static KeyBinding keyToggleOverlay;
   public static KeyBinding keyQuickPush;
   private static StudioDocument activeDocument;

   public static StudioDocument getActiveDocument() {
      if (activeDocument == null) {
         activeDocument = new StudioDocument("Untitled", StudioConfig.defaultWidth, StudioConfig.defaultHeight, StudioConfig.defaultLength);
      }

      return activeDocument;
   }

   public static void setActiveDocument(StudioDocument var0) {
      if (var0 != null) {
         activeDocument = var0;
      }
   }

   @Override
   public void preInit(FMLPreInitializationEvent var1) {
      super.preInit(var1);
   }

   @Override
   public void init(FMLInitializationEvent var1) {
      super.init(var1);
      keyOpenStudio = new KeyBinding("key.ans_ai_studio.open", 24, "key.categories.ans_ai_studio");
      keyOpenAi = new KeyBinding("key.ans_ai_studio.open_ai", 23, "key.categories.ans_ai_studio");
      keyOpenReplace = new KeyBinding("key.ans_ai_studio.open_replace", 37, "key.categories.ans_ai_studio");
      keyToggleOverlay = new KeyBinding("key.ans_ai_studio.toggle_overlay", 25, "key.categories.ans_ai_studio");
      ClientRegistry.registerKeyBinding(keyOpenStudio);
      ClientRegistry.registerKeyBinding(keyOpenAi);
      ClientRegistry.registerKeyBinding(keyOpenReplace);
      keyQuickPush = new KeyBinding("key.ans_ai_studio.quick_push", 48, "key.categories.ans_ai_studio");
      ClientRegistry.registerKeyBinding(keyToggleOverlay);
      ClientRegistry.registerKeyBinding(keyQuickPush);
      FMLCommonHandler.instance().bus().register(this);
      MinecraftForge.EVENT_BUS.register(new WorldOverlayRenderer());
      ClientCommandHandler.instance.func_71560_a(new CommandStudio());
   }

   @Override
   public void postInit(FMLPostInitializationEvent var1) {
      super.postInit(var1);
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (var2.field_71462_r == null) {
         if (keyOpenStudio != null && keyOpenStudio.func_151468_f()) {
            var2.func_147108_a(new GuiAnsStudio(getActiveDocument(), 0));
         } else if (keyOpenAi != null && keyOpenAi.func_151468_f()) {
            var2.func_147108_a(new GuiAnsStudio(getActiveDocument(), 1));
         } else if (keyOpenReplace != null && keyOpenReplace.func_151468_f()) {
            var2.func_147108_a(new GuiAnsStudio(getActiveDocument(), 2));
         } else if (keyQuickPush != null && keyQuickPush.func_151468_f()) {
            getActiveDocument().pushToSchematica(var2.field_71439_g);
            if (var2.field_71439_g != null) {
               var2.field_71439_g.func_145747_a(new ChatComponentText("§a[ANS AI Studio] Схему миттєво вставлено у Schematica!"));
            }
         } else if (keyToggleOverlay != null && keyToggleOverlay.func_151468_f()) {
            StudioConfig.showWorldOverlay = !StudioConfig.showWorldOverlay;
            StudioConfig.sync(true);
         }
      }
   }
}
