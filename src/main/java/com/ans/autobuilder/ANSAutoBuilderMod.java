package com.ans.autobuilder;

import com.ans.autobuilder.builder.ServerAutoBuilder;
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
   version = "1.10.0-beta",
   // Only "after:*": naming a mod here moves it and its dependencies earlier in the pack, which breaks recipes.
   dependencies = "after:*"
)
public class ANSAutoBuilderMod {
   public static final String MODID = "ansautobuilder";
   public static final String NAME = "ANS AutoBuilder Ultimate Edition BETA";
   public static final String VERSION = "1.10.0-beta";
   @SidedProxy(clientSide = "com.ans.autobuilder.client.ClientHooks", serverSide = "com.ans.autobuilder.SideHooks")
   public static SideHooks hooks;
   @Instance("ansautobuilder")
   public static ANSAutoBuilderMod instance;
   public static Item meBuilderCard;

   @EventHandler
   public void ready(FMLPostInitializationEvent fMLPostInitializationEvent) {
      hooks.ready(fMLPostInitializationEvent);
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent fMLPreInitializationEvent) {
      boolean client = fMLPreInitializationEvent.getSide().isClient();
      if (ANSAutoBuilderMod.class.getResource(client ? "/ans-server-only" : "/ans-client-only") != null)
         throw new IllegalStateException("ANS AutoBuilder: встановіть universal або JAR для відповідної сторони");
      // Checked here because "after:*" must stay the only dependency string.
      if (!cpw.mods.fml.common.Loader.isModLoaded("appliedenergistics2"))
         throw new IllegalStateException("ANS AutoBuilder: потрібен мод Applied Energistics 2");
      File file = new File(fMLPreInitializationEvent.getModConfigurationDirectory(), "ansautobuilder.cfg");
      ModConfig.init(file);
      meBuilderCard = new ItemMECard().setUnlocalizedName("ans_me_card").setCreativeTab(CreativeTabs.tabTools);
      GameRegistry.registerItem(meBuilderCard, "ans_me_card");
      PacketHandler.init();
      hooks.prepare(fMLPreInitializationEvent);
   }

   @EventHandler
   public void init(FMLInitializationEvent fMLInitializationEvent) {
      GameRegistry.addRecipe(
         new ShapedOreRecipe(
            new ItemStack(meBuilderCard),
            new Object[]{"CGC", "DWD", "W W", 'C', "circuitBasic", 'G', "blockGlass", 'D', Items.diamond, 'W', "wireGt01Tin"}
         )
      );
      ServerAutoBuilder serverAutoBuilder = new ServerAutoBuilder();
      FMLCommonHandler.instance().bus().register(serverAutoBuilder);
      MinecraftForge.EVENT_BUS.register(serverAutoBuilder);
      hooks.setup(fMLInitializationEvent);
   }

   @EventHandler
   public void serverStarting(FMLServerStartingEvent fMLServerStartingEvent) {
      fMLServerStartingEvent.registerServerCommand(new CommandAnsab());
      ServerAutoBuilder.onServerStarting(fMLServerStartingEvent.getServer());
   }

   @EventHandler
   public void serverStopping(FMLServerStoppingEvent fMLServerStoppingEvent) {
      ServerAutoBuilder.onServerStopping();
   }
}

