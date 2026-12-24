package com.ans.autobuilder.client;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.SideHooks;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public class ClientHooks extends SideHooks {
   private final ClientProxy studio = new ClientProxy();

   @Override
   public void prepare(FMLPreInitializationEvent var1) {
      StudioConfig.load(new File(var1.getModConfigurationDirectory(), "ans_ai_studio.cfg"));
      DarkPurpleStyle.load(var1.getModConfigurationDirectory());
      this.studio.preInit(var1);
   }

   @Override
   public void setup(FMLInitializationEvent var1) {
      KeybindHandler.init();
      FMLCommonHandler.instance().bus().register(new KeybindHandler());
      ClientEventHandler var2 = new ClientEventHandler();
      FMLCommonHandler.instance().bus().register(var2);
      MinecraftForge.EVENT_BUS.register(var2);
      this.studio.init(var1);
   }

   @Override
   public void runOnClientThread(Runnable task) {
      Minecraft.getMinecraft().func_152344_a(task);
   }

   @Override
   public void ready(FMLPostInitializationEvent var1) {
      this.studio.postInit(var1);
   }
}
