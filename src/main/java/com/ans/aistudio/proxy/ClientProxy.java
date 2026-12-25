package com.ans.aistudio.proxy;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.command.CommandStudio;
import com.ans.aistudio.core.Scenes;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.diagnostics.FrameProfiler;
import com.ans.aistudio.editor.WorldOverlayRenderer;
import com.ans.aistudio.gui.GuiAnsStudio;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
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
   private int ticks;

   /** The scheme in the active tab of the editor. */
   public static StudioDocument getActiveDocument() {
      return Scenes.get().active();
   }

   @Override
   public void preInit(FMLPreInitializationEvent fmlPreInitializationEvent) {
      super.preInit(fmlPreInitializationEvent);
   }

   @Override
   public void init(FMLInitializationEvent fmlInitializationEvent) {
      super.init(fmlInitializationEvent);
      keyOpenStudio = new KeyBinding("key.ans_ai_studio.open", 24, "key.categories.ans_ai_studio");
      keyOpenAi = new KeyBinding("key.ans_ai_studio.open_ai", 23, "key.categories.ans_ai_studio");
      keyOpenReplace = new KeyBinding("key.ans_ai_studio.open_replace", 37, "key.categories.ans_ai_studio");
      keyToggleOverlay = new KeyBinding("key.ans_ai_studio.toggle_overlay", 0, "key.categories.ans_ai_studio");
      ClientRegistry.registerKeyBinding(keyOpenStudio);
      ClientRegistry.registerKeyBinding(keyOpenAi);
      ClientRegistry.registerKeyBinding(keyOpenReplace);
      keyQuickPush = new KeyBinding("key.ans_ai_studio.quick_push", 0, "key.categories.ans_ai_studio");
      ClientRegistry.registerKeyBinding(keyToggleOverlay);
      ClientRegistry.registerKeyBinding(keyQuickPush);
      FMLCommonHandler.instance().bus().register(this);
      MinecraftForge.EVENT_BUS.register(new WorldOverlayRenderer());
      ClientCommandHandler.instance.registerCommand(new CommandStudio());
   }

   @Override
   public void postInit(FMLPostInitializationEvent fmlPostInitializationEvent) {
      super.postInit(fmlPostInitializationEvent);
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent event) {
      if (event.phase == Phase.END && ++this.ticks % 200 == 0) {
         Scenes.get().autosave();
      }
   }

   @SubscribeEvent
   public void onFrame(RenderTickEvent event) {
      if (event.phase == Phase.END && Minecraft.getMinecraft().theWorld != null) FrameProfiler.frame(Minecraft.getMinecraft().currentScreen != null);
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent keyInputEvent) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      if (minecraft2.currentScreen == null) {
         if (keyOpenStudio != null && keyOpenStudio.isPressed()) {
            minecraft2.displayGuiScreen(new GuiAnsStudio(getActiveDocument(), 0));
         } else if (keyOpenAi != null && keyOpenAi.isPressed()) {
            minecraft2.displayGuiScreen(new GuiAnsStudio(getActiveDocument(), 1));
         } else if (keyOpenReplace != null && keyOpenReplace.isPressed()) {
            minecraft2.displayGuiScreen(new GuiAnsStudio(getActiveDocument(), 2));
         } else if (keyQuickPush != null && keyQuickPush.isPressed()) {
            getActiveDocument().pushToSchematica(minecraft2.thePlayer);
            if (minecraft2.thePlayer != null) {
               minecraft2.thePlayer.addChatMessage(new ChatComponentText("§a[ANS AI Studio] Схему миттєво вставлено у Schematica!"));
            }
         } else if (keyToggleOverlay != null && keyToggleOverlay.isPressed()) {
            StudioConfig.showWorldOverlay = !StudioConfig.showWorldOverlay;
            StudioConfig.sync(true);
         }
      }
   }
}
