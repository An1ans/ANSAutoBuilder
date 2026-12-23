package com.ans.autobuilder;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.command.CommandAnsDeluxe;
import com.ans.autobuilder.command.CommandAnsab;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.item.ItemMECard;
import com.ans.autobuilder.network.PacketHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.io.File;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.ShapedOreRecipe;

@Mod(
   modid = "ansautobuilder",
   name = "ANS AutoBuilder Ultimate Edition BETA",
   version = "1.1.5-beta",
   dependencies = "after:LunatriusCore;after:Schematica;after:appliedenergistics2;after:gregtech"
)
public class ANSAutoBuilderMod {
   public static final String MODID = "ansautobuilder";
   public static final String NAME = "ANS AutoBuilder Ultimate Edition BETA";
   public static final String VERSION = "1.1.5-beta";
   @SidedProxy(clientSide = "com.ans.autobuilder.client.ClientHooks", serverSide = "com.ans.autobuilder.SideHooks")
   public static SideHooks hooks;
   @Instance("ansautobuilder")
   public static ANSAutoBuilderMod instance;
   public static Item meBuilderCard;

   @EventHandler
   public void ready(FMLPostInitializationEvent var1) {
      hooks.ready(var1);
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent var1) {
      boolean client = var1.getSide().isClient();
      if (ANSAutoBuilderMod.class.getResource(client ? "/ans-server-only" : "/ans-client-only") != null)
         throw new IllegalStateException("ANS AutoBuilder: встановіть universal або JAR для відповідної сторони");
      File var2 = new File(var1.getModConfigurationDirectory(), "ansautobuilder.cfg");
      ModConfig.init(var2);
      meBuilderCard = new ItemMECard().func_77655_b("ans_me_card").func_77637_a(CreativeTabs.field_78040_i);
      GameRegistry.registerItem(meBuilderCard, "ans_me_card");
      PacketHandler.init();
      hooks.prepare(var1);
   }

   @EventHandler
   public void init(FMLInitializationEvent var1) {
      GameRegistry.addRecipe(
         new ShapedOreRecipe(
            new ItemStack(meBuilderCard),
            new Object[]{"CGC", "DWD", "W W", 'C', "circuitBasic", 'G', "blockGlass", 'D', Items.field_151045_i, 'W', "wireGt01Tin"}
         )
      );
      ServerAutoBuilder var2 = new ServerAutoBuilder();
      FMLCommonHandler.instance().bus().register(var2);
      MinecraftForge.EVENT_BUS.register(var2);
      hooks.setup(var1);
   }

   @EventHandler
   public void serverStarting(FMLServerStartingEvent var1) {
      var1.registerServerCommand(new CommandAnsDeluxe());
      var1.registerServerCommand(new CommandAnsab());
      ServerAutoBuilder.onServerStarting(var1.getServer());
   }

   @EventHandler
   public void serverStopping(FMLServerStoppingEvent var1) {
      ServerAutoBuilder.onServerStopping();
   }
}

