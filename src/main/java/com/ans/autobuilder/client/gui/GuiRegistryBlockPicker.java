package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.GtnhPresets;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiRegistryBlockPicker extends GuiScreen {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private static final int ROW_H = 22;
   private static List<GuiRegistryBlockPicker.PickResult> MASTER_CACHE = null;
   private final GuiScreen parentScreen;
   private final String title;
   private final GuiRegistryBlockPicker.FilterMode filterMode;
   private final GuiRegistryBlockPicker.Callback callback;
   private GuiTextField tfSearch;
   private String searchText = "";
   private boolean showAllOverride = false;
   private int scrollOffset = 0;
   private final List<GuiRegistryBlockPicker.PickResult> filtered = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private DarkPurpleStyle.StyledButton btnToggleAll;
   private static final int BTN_TOGGLE_ALL = 1;
   private static final int BTN_CANCEL = 2;
   private static Object[] GT_MTES_CACHE = null;
   private static boolean GT_MTES_CHECKED = false;
   private float uiScale = 1.0F;
   private int logicalW;
   private int logicalH;

   public static void clearCache() {
      MASTER_CACHE = null;
   }

   private static List<GuiRegistryBlockPicker.PickResult> getMasterCatalog() {
      if (MASTER_CACHE != null) {
         return MASTER_CACHE;
      } else {
         ArrayList var0 = new ArrayList(2048);

         for (Object var2 : Block.field_149771_c) {
            if (var2 instanceof Block) {
               Block var3 = (Block)var2;
               if (var3 != Blocks.field_150350_a) {
                  Item var4 = Item.func_150898_a(var3);
                  if (var4 != null) {
                     String var5 = "minecraft";
                     String var6 = "";

                     try {
                        UniqueIdentifier var7 = GameRegistry.findUniqueIdentifierFor(var3);
                        if (var7 != null) {
                           var5 = var7.modId;
                           var6 = var7.name;
                        }
                     } catch (Throwable var20) {
                     }

                     boolean var25 = "gregtech".equalsIgnoreCase(var5) && "gt.blockmachines".equalsIgnoreCase(var6);
                     ArrayList var8 = new ArrayList();

                     try {
                        if (var4.func_77614_k()) {
                           var4.func_150895_a(var4, CreativeTabs.field_78027_g, var8);
                           if (var8.isEmpty()) {
                              var4.func_150895_a(var4, null, var8);
                           }
                        }
                     } catch (Throwable var23) {
                     }

                     if (var8.isEmpty()) {
                        var8.add(new ItemStack(var4, 1, 0));
                     }

                     int var9 = var25 ? '鱀' : 128;
                     int var10 = 0;

                     for (int var11 = 0; var11 < var8.size() && var10 < var9; var11++) {
                        ItemStack var12 = (ItemStack)var8.get(var11);
                        if (var12 != null && var12.func_77973_b() == var4) {
                           int var13 = var12.func_77960_j();

                           String var14;
                           try {
                              var14 = var12.func_82833_r();
                           } catch (Throwable var22) {
                              var14 = var6;
                           }

                           if (var14 != null && !var14.isEmpty() && !var14.startsWith("tile.null")) {
                              String var15 = "";

                              try {
                                 var15 = var12.func_77977_a();
                                 if (var15 == null) {
                                    var15 = "";
                                 }
                              } catch (Throwable var21) {
                              }

                              String var16 = var15 + " " + var6;
                              int var17 = var25 ? var13 : -1;

                              int var18;
                              try {
                                 var18 = var25 ? 0 : var4.func_77647_b(var13);
                              } catch (RuntimeException var24) {
                                 continue;
                              }

                              if (var18 >= 0 && var18 <= 15) {
                                 var0.add(new GuiRegistryBlockPicker.PickResult(var3, var18, var17, var14, var16, var5, var12));
                                 var10++;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         MASTER_CACHE = var0;
         return MASTER_CACHE;
      }
   }

   public GuiRegistryBlockPicker(GuiScreen var1, String var2, GuiRegistryBlockPicker.FilterMode var3, String var4, GuiRegistryBlockPicker.Callback var5) {
      this.parentScreen = var1;
      this.title = var2;
      this.filterMode = var3 != null ? var3 : GuiRegistryBlockPicker.FilterMode.ALL;
      this.searchText = var4 != null ? var4 : "";
      this.callback = var5;
   }

   public void func_73866_w_() {
      this.uiScale = Math.min(1.0F, Math.min(this.field_146294_l / 578.0F, this.field_146295_m / 350.0F));
      this.logicalW = (int)(this.field_146294_l / this.uiScale);
      this.logicalH = (int)(this.field_146295_m / this.uiScale);
      this.field_146292_n.clear();
      this.panelW = Math.min(this.logicalW - 18, 560);
      this.panelH = Math.min(this.logicalH - 18, 332);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.field_146289_q, this.panelX + 12, this.panelY + 34, this.panelW - 156, 18);
      this.tfSearch.func_146203_f(64);
      this.tfSearch.func_146180_a(this.searchText);
      this.tfSearch.func_146195_b(true);
      this.btnToggleAll = new DarkPurpleStyle.StyledButton(1, this.panelX + this.panelW - 138, this.panelY + 33, 126, 20, "", false);
      this.btnToggleAll.field_146124_l = true;
      this.field_146292_n.add(this.btnToggleAll);
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 58;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - 96;
      this.visibleRows = Math.max(3, (this.listH - 4) / 22);
      this.field_146292_n
         .add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 122, this.panelY + this.panelH - 30, 110, 20, "Скасувати", false));
      this.rebuildFiltered();
   }

   private static String getGtMteClassName(int var0) {
      if (var0 < 0) {
         return "";
      } else {
         if (!GT_MTES_CHECKED) {
            GT_MTES_CHECKED = true;
            String[] var1 = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

            for (int var2 = 0; var2 < var1.length; var2++) {
               try {
                  Class var3 = Class.forName(var1[var2]);
                  Field var4 = var3.getField("METATILEENTITIES");
                  Object var5 = var4.get(null);
                  if (var5 instanceof Object[]) {
                     GT_MTES_CACHE = (Object[])var5;
                     break;
                  }
               } catch (Throwable var6) {
               }
            }
         }

         if (GT_MTES_CACHE != null && var0 < GT_MTES_CACHE.length && GT_MTES_CACHE[var0] != null) {
            Class var7 = GT_MTES_CACHE[var0].getClass();

            StringBuilder var8;
            for (var8 = new StringBuilder(); var7 != null && var7 != Object.class; var7 = var7.getSuperclass()) {
               var8.append(var7.getSimpleName()).append(' ');
            }

            return var8.toString().toLowerCase(Locale.ROOT);
         } else {
            return "";
         }
      }
   }

   public static boolean isCoil(Block var0, int var1) {
      if (var0 == null || var0 == Blocks.field_150350_a || var1 < 0 || var1 > 15) {
         return false;
      } else if (var0 == Block.field_149771_c.func_82594_a("gregtech:gt.blockcasings5")) {
         return GtnhPresets.coilTier(var1) >= 0;
      } else {
         try {
            Object var2 = var0.getClass().getMethod("getCoilHeat", int.class).invoke(var0, var1);
            return var2 instanceof Enum && !((Enum)var2).name().equalsIgnoreCase("None");
         } catch (Exception var3) {
            return false;
         }
      }
   }

   private static List<GuiRegistryBlockPicker.PickResult> heatingCoils() {
      ArrayList var0 = new ArrayList();
      Object var1 = Block.field_149771_c.func_82594_a("gregtech:gt.blockcasings5");
      if (var1 instanceof Block && var1 != Blocks.field_150350_a) {
         Block var2 = (Block)var1;

         for (int var3 = 0; var3 < GtnhPresets.COIL_METAS.length; var3++) {
            int var4 = GtnhPresets.COIL_METAS[var3];
            ItemStack var5 = new ItemStack(var2, 1, var4);
            if (var5.func_77973_b() != null) {
               String var6 = GtnhPresets.COIL_NAMES[var3];

               try {
                  String var7 = var5.func_82833_r();
                  if (var7 != null && !var7.contains(".name")) {
                     var6 = var7;
                  }
               } catch (Exception var8) {
               }

               var0.add(new GuiRegistryBlockPicker.PickResult(var2, var4, -1, var6, "gt.blockcasings5 " + GtnhPresets.COIL_NAMES[var3], "gregtech", var5));
            }
         }
      }

      return var0;
   }

   private boolean matchesFilter(GuiRegistryBlockPicker.PickResult var1) {
      return this.showAllOverride || matchesSlot(this.filterMode, var1);
   }

   public static boolean matchesSlot(GuiRegistryBlockPicker.FilterMode var0, GuiRegistryBlockPicker.PickResult var1) {
      if (var0 == GuiRegistryBlockPicker.FilterMode.ALL) {
         return true;
      } else if (var0 == GuiRegistryBlockPicker.FilterMode.COILS) {
         return isCoil(var1.block, var1.meta);
      } else if (var0.ordinal() >= GuiRegistryBlockPicker.FilterMode.ENERGY.ordinal()
         && var0.ordinal() <= GuiRegistryBlockPicker.FilterMode.MUFFLER.ordinal()
         && var1.gtMid < 0) {
         return false;
      } else {
         String var2 = var1.displayName != null ? var1.displayName.toLowerCase() : "";
         String var3 = var1.unlocalizedName != null ? var1.unlocalizedName.toLowerCase() : "";
         String var4 = getGtMteClassName(var1.gtMid);
         String var5 = var2 + " " + var3;
         boolean var6 = var5.contains("input") || var5.contains("вход") || var5.contains("вхід") || var5.contains("stocking") || var5.contains("загруз");
         boolean var7 = var5.contains("output") || var5.contains("выход") || var5.contains("вихід") || var5.contains("выгруз") || var5.contains("вигруз");
         switch (var0) {
            case ENERGY:
               if (!var4.isEmpty()) {
                  boolean var8 = var4.contains("energy") || var4.contains("dynamo") || var4.contains("laser");
                  boolean var9 = var4.contains("hatch")
                     || var4.contains("target")
                     || var4.contains("source")
                     || var4.contains("tunnel")
                     || var4.contains("dynamo");
                  return var8
                     && var9
                     && !var4.contains("multiblock")
                     && !var4.contains("turbine")
                     && !var4.contains("battery")
                     && !var4.contains("generator")
                     && !var4.contains("reactor")
                     && !var4.contains("transformer");
               } else {
                  return var1.gtMid < 0
                     ? false
                     : var3.contains("hatch.energy")
                        || var3.contains("hatch.dynamo")
                        || var5.contains("energy hatch")
                        || var5.contains("dynamo hatch")
                        || var5.contains("laser target")
                        || var5.contains("laser source")
                        || var5.contains("энерголюк")
                        || var5.contains("енерголюк")
                        || var5.contains("енерговвод")
                        || var5.contains("энерговвод");
               }
            case BUS:
               if (!var4.isEmpty()) {
                  return var4.contains("inputbus")
                     || var4.contains("outputbus")
                     || var4.contains("bus") && (var4.contains("input") || var4.contains("output") || var4.contains("stocking"));
               }

               return var3.contains("bus.input") || var3.contains("bus.output") || (var5.contains("bus") || var5.contains("шин")) && (var6 || var7);
            case INPUT_BUS:
               if (!var4.isEmpty()) {
                  return (var4.contains("inputbus") || var4.contains("bus") && (var4.contains("input") || var4.contains("stocking")))
                     && !var4.contains("output");
               }

               return var3.contains("bus.input")
                  || var3.contains("hatch.input.bus")
                  || (
                        var5.contains("input bus")
                           || var5.contains("шин") && var6
                           || var5.contains("шлюз") && var6 && !var5.contains("жидкост") && !var5.contains("рідин")
                     )
                     && !var5.contains("output")
                     && !var5.contains("выход");
            case OUTPUT_BUS:
               if (!var4.isEmpty()) {
                  return (var4.contains("outputbus") || var4.contains("bus") && var4.contains("output")) && !var4.contains("input");
               }

               return var3.contains("bus.output")
                  || var3.contains("hatch.output.bus")
                  || (
                        var5.contains("output bus")
                           || var5.contains("шин") && var7
                           || var5.contains("шлюз") && var7 && !var5.contains("жидкост") && !var5.contains("рідин")
                     )
                     && !var5.contains("input")
                     && !var5.contains("вход");
            case HATCH:
               if (!var4.isEmpty()) {
                  return (
                        var4.contains("hatchinput")
                           || var4.contains("hatchoutput")
                           || (var4.contains("input") || var4.contains("output")) && var4.contains("hatch")
                     )
                     && !var4.contains("bus");
               }

               return (var3.contains("hatch.input") || var3.contains("hatch.output")) && !var3.contains("bus");
            case INPUT_HATCH:
               if (!var4.isEmpty()) {
                  return (
                        var4.contains("hatchinput")
                           || var4.contains("input") && var4.contains("hatch")
                           || var4.contains("multiinput")
                           || var4.contains("stockinginputhatch")
                     )
                     && !var4.contains("bus")
                     && !var4.contains("output")
                     && !var4.contains("energy")
                     && !var4.contains("dynamo");
               }

               return var3.contains("hatch.input") && !var3.contains("bus")
                  || (var5.contains("input hatch") || var5.contains("люк") && var6)
                     && !var5.contains("bus")
                     && !var5.contains("шин")
                     && !var5.contains("output");
            case OUTPUT_HATCH:
               if (!var4.isEmpty()) {
                  return (var4.contains("hatchoutput") || var4.contains("output") && var4.contains("hatch"))
                     && !var4.contains("bus")
                     && !var4.contains("input")
                     && !var4.contains("energy")
                     && !var4.contains("dynamo");
               }

               return var3.contains("hatch.output") && !var3.contains("bus")
                  || (var5.contains("output hatch") || var5.contains("люк") && var7)
                     && !var5.contains("bus")
                     && !var5.contains("шин")
                     && !var5.contains("input");
            case MAINT:
               if (!var4.isEmpty()) {
                  return var4.contains("maintenance") || var4.contains("drone");
               }

               return var5.contains("maintenance")
                  || var5.contains("drone")
                  || var5.contains("downlink")
                  || var5.contains("auto-taping")
                  || var5.contains("taping")
                  || var5.contains("обслугов")
                  || var5.contains("обслуживан")
                  || var5.contains("дрон")
                  || var5.contains("ремонт")
                  || var3.contains("hatch.maintenance");
            case MUFFLER:
               if ("extrautilities".equalsIgnoreCase(var1.modId)) {
                  return false;
               } else if (!var4.isEmpty()) {
                  return var4.contains("muffler");
               } else {
                  if (var1.gtMid >= 0) {
                     return false;
                  }

                  return var3.contains("hatch.muffler") || var5.contains("muffler hatch") || var5.contains("вихлоп") || var5.contains("выхлоп");
               }
            case GLASS:
               if (!"minecraft".equalsIgnoreCase(var1.modId) && var1.gtMid < 0) {
                  if (!var5.contains("glass") && !var5.contains("glas") && !var5.contains("скл") && !var5.contains("стек") && !var5.contains("боросил")) {
                     return false;
                  }

                  if (!var5.contains("pane") && !var5.contains("панель")) {
                     return var3.contains("bw.glas")
                        || var3.contains("glass")
                        || var5.contains("borosilicate")
                        || var5.contains("боросил")
                        || var5.contains("reinforced")
                        || var5.contains("укреплен")
                        || var5.contains("укріплен")
                        || var5.contains("laminate")
                        || var5.contains("ламин")
                        || var5.contains("ламін")
                        || var5.contains("optical")
                        || var5.contains("оптич")
                        || var5.contains("warded")
                        || var5.contains("кварцев")
                        || var5.contains("кварцов")
                        || var5.contains("glas")
                        || var5.contains("стекл")
                        || var5.contains("скло");
                  }

                  return false;
               }

               return false;
            case CABLES:
               return var5.contains("cable") || var5.contains("wire") || var5.contains("кабел") || var5.contains("провід") || var5.contains("провод");
            case PIPES:
               return var5.contains("pipe") || var5.contains("conduit") || var5.contains("труб");
            case CABLES_AND_PIPES:
               return var5.contains("cable")
                  || var5.contains("wire")
                  || var5.contains("pipe")
                  || var5.contains("conduit")
                  || var5.contains("кабел")
                  || var5.contains("провід")
                  || var5.contains("провод")
                  || var5.contains("труб");
            case CATALYST:
               return var5.contains("catalyst") || var5.contains("катализ") || var5.contains("каталіз") || var4.contains("catalyst");
            case DATA_ACCESS:
               return var5.contains("data access")
                  || var5.contains("data bank")
                  || var5.contains("optical")
                  || var5.contains("доступ")
                  || var5.contains("оптич")
                  || var4.contains("dataaccess")
                  || var4.contains("optical");
            case PARAM_HATCH:
               return var5.contains("param")
                  || var5.contains("rack")
                  || var5.contains("overclock")
                  || var5.contains("параметр")
                  || var5.contains("стойк")
                  || var4.contains("param")
                  || var4.contains("rack")
                  || var4.contains("overclock");
            case ROTOR:
               return var5.contains("rotor") || var5.contains("ротор") || var5.contains("турбин") || var5.contains("турбін") || var4.contains("rotor");
            case CAPACITOR:
               return var5.contains("capacitor")
                  || var5.contains("lapotronic")
                  || var5.contains("tfft")
                  || var5.contains("конденсатор")
                  || var5.contains("лапотрон")
                  || var5.contains("energycell");
            case PIPE_CASING:
               return var5.contains("pipe") && (var5.contains("casing") || var5.contains("box") || var5.contains("block"))
                  || var5.contains("труб") && (var5.contains("корпус") || var5.contains("обшив") || var5.contains("блок"));
            case UNIT_CASING:
               return var5.contains("unit_casing")
                  || var5.contains("component_casing")
                  || var3.contains("gt.blockcasings8")
                  || var5.contains("chassis")
                  || var5.contains("motor")
                  || var5.contains("accelerator")
                  || var5.contains("ускорит");
            case MANIPULATOR:
               return var5.contains("manipulator")
                  || var5.contains("shielding")
                  || var5.contains("spacetime")
                  || var5.contains("dilation")
                  || var5.contains("stabilis")
                  || var5.contains("манипул")
                  || var5.contains("маніпул")
                  || var5.contains("щит");
            case PISTON:
               return var5.contains("piston_block")
                  || var5.contains("protective")
                  || var5.contains("super_chest")
                  || var5.contains("защит")
                  || var5.contains("захис")
                  || var5.contains("поршен");
            case ESSENTIA:
               return var5.contains("essentia") || var5.contains("alchem") || var5.contains("эссенц") || var5.contains("есенц") || var5.contains("алхим");
            case CASING:
               return (
                     var5.contains("casing")
                        || var5.contains("корпус")
                        || var5.contains("обшив")
                        || var3.contains("gt.blockcasings")
                        || var3.contains("blockcasings")
                  )
                  && !var3.contains("gt.blockcasings5")
                  && !var5.contains("coil")
                  && !var5.contains("катушк")
                  && !var5.contains("котушк");
            default:
               return true;
         }
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      List var1 = this.filterMode == GuiRegistryBlockPicker.FilterMode.COILS ? heatingCoils() : getMasterCatalog();
      String var2 = this.searchText == null ? "" : this.searchText.trim().toLowerCase();
      String[] var3 = var2.isEmpty() ? new String[0] : var2.split("\\s+");

      for (int var4 = 0; var4 < var1.size(); var4++) {
         GuiRegistryBlockPicker.PickResult var5 = (GuiRegistryBlockPicker.PickResult)var1.get(var4);
         if (this.matchesFilter(var5)) {
            if (var3.length > 0) {
               String var6 = (var5.displayName + " " + var5.unlocalizedName + " " + var5.modId + (var5.gtMid >= 0 ? " " + var5.gtMid : "")).toLowerCase();
               boolean var7 = true;

               for (int var8 = 0; var8 < var3.length; var8++) {
                  if (!var6.contains(var3[var8])) {
                     var7 = false;
                     break;
                  }
               }

               if (!var7) {
                  continue;
               }
            }

            this.filtered.add(var5);
            if (this.filtered.size() >= 1500) {
               break;
            }
         }
      }

      int var9 = Math.max(0, this.filtered.size() - this.visibleRows);
      if (this.scrollOffset > var9) {
         this.scrollOffset = var9;
      }

      if (this.btnToggleAll != null) {
         this.btnToggleAll.field_146126_j = this.filterMode != GuiRegistryBlockPicker.FilterMode.ALL
            ? "Очистити пошук"
            : (this.showAllOverride ? "§aПоказано: УСІ" : "Фільтр: §e" + this.filterMode.title);
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 2) {
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1) {
         if (this.filterMode != GuiRegistryBlockPicker.FilterMode.ALL) {
            this.searchText = "";
            this.tfSearch.func_146180_a("");
            this.scrollOffset = 0;
            this.rebuildFiltered();
            return;
         }

         this.showAllOverride = !this.showAllOverride;
         this.scrollOffset = 0;
         this.rebuildFiltered();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.tfSearch != null && this.tfSearch.func_146201_a(var1, var2)) {
         this.searchText = this.tfSearch.func_146179_b();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      super.func_73864_a(var1, var2, var3);
      if (this.tfSearch != null) {
         this.tfSearch.func_146192_a(var1, var2, var3);
      }

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 2) / 22;
         int var5 = this.scrollOffset + var4;
         if (var4 < this.visibleRows && var5 >= 0 && var5 < this.filtered.size()) {
            GuiRegistryBlockPicker.PickResult var6 = this.filtered.get(var5);
            if (this.callback != null) {
               this.callback.onPicked(var6);
            }

            this.field_146297_k.func_147108_a(this.parentScreen);
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (var1 > 0) {
            this.scrollOffset = Math.max(0, this.scrollOffset - 3);
         }

         if (var1 < 0) {
            this.scrollOffset = Math.min(var2, this.scrollOffset + 3);
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      GL11.glPushMatrix();

      try {
         GL11.glScalef(this.uiScale, this.uiScale, 1.0F);
         this.renderPanel((int)(var1 / this.uiScale), (int)(var2 / this.uiScale), var3);
      } finally {
         GL11.glPopMatrix();
      }
   }

   private void renderPanel(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§l" + this.title, this.panelX + this.panelW / 2, this.panelY + 11, -1906448);
      this.func_73732_a(
         this.field_146289_q,
         "§7Пошук по реальній базі блоків гри / NEI (знайдено: §f" + this.filtered.size() + "§7)",
         this.panelX + this.panelW / 2,
         this.panelY + 22,
         -7035976
      );
      if (this.tfSearch != null) {
         this.tfSearch.func_146194_f();
      }

      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.filtered.isEmpty()) {
         this.func_73732_a(
            this.field_146289_q, "Немає сумісних блоків за цим запитом.", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976
         );
      } else {
         for (int var4 = 0; var4 < this.visibleRows; var4++) {
            int var5 = this.scrollOffset + var4;
            if (var5 >= this.filtered.size()) {
               break;
            }

            GuiRegistryBlockPicker.PickResult var6 = this.filtered.get(var5);
            int var7 = this.listY + 2 + var4 * 22;
            boolean var8 = var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= var7 && var2 < var7 + 22;
            if (var8) {
               Gui.func_73734_a(this.listX + 2, var7, this.listX + this.listW - 2, var7 + 22 - 1, 2003711416);
            }

            RenderHelper.func_74520_c();

            try {
               ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var6.stack, this.listX + 6, var7 + 3);
            } catch (Throwable var10) {
            }

            RenderHelper.func_74518_a();
            GL11.glDisable(2896);
            this.field_146289_q.func_78276_b(this.trim(var6.displayName, 56), this.listX + 28, var7 + 3, -1906448);
            String var9 = "§7[" + var6.modId + "]" + (var6.gtMid >= 0 ? " mID:" + var6.gtMid : " meta:" + var6.meta);
            this.field_146289_q.func_78276_b(var9, this.listX + 28, var7 + 13, -7035976);
         }
      }

      this.field_146289_q.func_78276_b("§7Клікніть рядок, щоб вибрати блок.", this.panelX + 12, this.panelY + this.panelH - 24, -7035976);
      super.func_73863_a(var1, var2, var3);
   }

   private String trim(String var1, int var2) {
      if (var1 == null) {
         return "";
      } else {
         return var1.length() > var2 ? var1.substring(0, var2 - 1) + "…" : var1;
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   public interface Callback {
      void onPicked(GuiRegistryBlockPicker.PickResult var1);
   }

   public static enum FilterMode {
      ALL("Усі блоки"),
      COILS("Котушки"),
      ENERGY("Енерговводи"),
      BUS("Bus (вх/вих предм.)"),
      INPUT_BUS("Вх. люки предметів (Input Bus)"),
      OUTPUT_BUS("Вих. люки предметів (Output Bus)"),
      HATCH("Люки рідин (Hatch)"),
      INPUT_HATCH("Вх. шлюзи рідин (Input Hatch)"),
      OUTPUT_HATCH("Вих. шлюзи рідин (Output Hatch)"),
      MAINT("Тех. люки"),
      MUFFLER("Вихлопні люки"),
      GLASS("Скло"),
      CABLES("Кабелі / Проводи"),
      PIPES("Труби"),
      CABLES_AND_PIPES("Кабелі та труби"),
      CATALYST("Каталізатор"),
      DATA_ACCESS("Data / Доступ"),
      PARAM_HATCH("Параметр / Rack"),
      ROTOR("Ротор / Турбіна"),
      CAPACITOR("Конденсатор / LSC / TFFT"),
      PIPE_CASING("Трубний корпус"),
      UNIT_CASING("Електр. блок / Мотор"),
      MANIPULATOR("Маніпулятор / Щит"),
      PISTON("Поршень / Захист"),
      ESSENTIA("Есенція / Алхімія"),
      CASING("Корпус / Обшивка (Casing)");

      public final String title;

      private FilterMode(String nullxx) {
         this.title = nullxx;
      }
   }

   public static class PickResult {
      public final Block block;
      public final int meta;
      public final int gtMid;
      public final String displayName;
      public final String unlocalizedName;
      public final String modId;
      public final ItemStack stack;

      public PickResult(Block var1, int var2, int var3, String var4, String var5, ItemStack var6) {
         this(var1, var2, var3, var4, "", var5, var6);
      }

      public PickResult(Block var1, int var2, int var3, String var4, String var5, String var6, ItemStack var7) {
         this.block = var1;
         this.meta = var2;
         this.gtMid = var3;
         this.displayName = var4;
         this.unlocalizedName = var5 != null ? var5 : "";
         this.modId = var6;
         this.stack = var7;
      }
   }
}
