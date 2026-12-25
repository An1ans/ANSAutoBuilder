package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.GtBlocks;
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
         ArrayList arrayList = new ArrayList(2048);

         for (Object value : Block.blockRegistry) {
            if (value instanceof Block) {
               Block block2 = (Block)value;
               if (block2 != Blocks.air) {
                  Item item2 = Item.getItemFromBlock(block2);
                  if (item2 != null) {
                     String text = "minecraft";
                     String text2 = "";

                     try {
                        UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(block2);
                        if (uniqueIdentifier != null) {
                           text = uniqueIdentifier.modId;
                           text2 = uniqueIdentifier.name;
                        }
                     } catch (Throwable throwable) {
                     }

                     boolean equalsIgnoreCase2 = "gregtech".equalsIgnoreCase(text) && "gt.blockmachines".equalsIgnoreCase(text2);
                     ArrayList arrayList2 = new ArrayList();

                     try {
                        if (item2.getHasSubtypes()) {
                           item2.getSubItems(item2, CreativeTabs.tabAllSearch, arrayList2);
                           if (arrayList2.isEmpty()) {
                              item2.getSubItems(item2, null, arrayList2);
                           }
                        }
                     } catch (Throwable throwable2) {
                     }

                     if (arrayList2.isEmpty()) {
                        arrayList2.add(new ItemStack(item2, 1, 0));
                     }

                     int value2 = equalsIgnoreCase2 ? '鱀' : 128;
                     int value3 = 0;

                     for (int index = 0; index < arrayList2.size() && value3 < value2; index++) {
                        ItemStack itemStack = (ItemStack)arrayList2.get(index);
                        if (itemStack != null && itemStack.getItem() == item2) {
                           int itemDamage = itemStack.getItemDamage();

                           String text3;
                           try {
                              text3 = itemStack.getDisplayName();
                           } catch (Throwable throwable3) {
                              text3 = text2;
                           }

                           if (text3 != null && !text3.isEmpty() && !text3.startsWith("tile.null")) {
                              String text4 = "";

                              try {
                                 text4 = itemStack.getUnlocalizedName();
                                 if (text4 == null) {
                                    text4 = "";
                                 }
                              } catch (Throwable throwable4) {
                              }

                              String text5 = text4 + " " + text2;
                              int value4 = equalsIgnoreCase2 ? itemDamage : -1;

                              int value5;
                              try {
                                 value5 = equalsIgnoreCase2 ? 0 : item2.getMetadata(itemDamage);
                              } catch (RuntimeException runtimeException) {
                                 continue;
                              }

                              if (value5 >= 0 && value5 <= 15) {
                                 arrayList.add(new GuiRegistryBlockPicker.PickResult(block2, value5, value4, text3, text5, text, itemStack));
                                 value3++;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         MASTER_CACHE = arrayList;
         return MASTER_CACHE;
      }
   }

   public GuiRegistryBlockPicker(GuiScreen guiScreen, String text, GuiRegistryBlockPicker.FilterMode filterMode2, String text2, GuiRegistryBlockPicker.Callback callback2) {
      this.parentScreen = guiScreen;
      this.title = text;
      this.filterMode = filterMode2 != null ? filterMode2 : GuiRegistryBlockPicker.FilterMode.ALL;
      this.searchText = text2 != null ? text2 : "";
      this.callback = callback2;
   }

   public void initGui() {
      this.uiScale = Math.min(1.0F, Math.min(this.width / 578.0F, this.height / 350.0F));
      this.logicalW = (int)(this.width / this.uiScale);
      this.logicalH = (int)(this.height / this.uiScale);
      this.buttonList.clear();
      this.panelW = Math.min(this.logicalW - 18, 560);
      this.panelH = Math.min(this.logicalH - 18, 332);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 12, this.panelY + 34, this.panelW - 156, 18);
      this.tfSearch.setMaxStringLength(64);
      this.tfSearch.setText(this.searchText);
      this.tfSearch.setFocused(true);
      this.btnToggleAll = new DarkPurpleStyle.StyledButton(1, this.panelX + this.panelW - 138, this.panelY + 33, 126, 20, "", false);
      this.btnToggleAll.enabled = true;
      this.buttonList.add(this.btnToggleAll);
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 58;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - 96;
      this.visibleRows = Math.max(3, (this.listH - 4) / 22);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 122, this.panelY + this.panelH - 30, 110, 20, "Скасувати", false));
      this.rebuildFiltered();
   }

   private static String getGtMteClassName(int value) {
      if (value < 0) {
         return "";
      } else {
         if (!GT_MTES_CHECKED) {
            GT_MTES_CHECKED = true;
            String[] textArray = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

            for (int index = 0; index < textArray.length; index++) {
               try {
                  Class class2 = Class.forName(textArray[index]);
                  Field field = class2.getField("METATILEENTITIES");
                  Object get2 = field.get(null);
                  if (get2 instanceof Object[]) {
                     GT_MTES_CACHE = (Object[])get2;
                     break;
                  }
               } catch (Throwable throwable) {
               }
            }
         }

         if (GT_MTES_CACHE != null && value < GT_MTES_CACHE.length && GT_MTES_CACHE[value] != null) {
            Class class3 = GT_MTES_CACHE[value].getClass();

            StringBuilder stringBuilder;
            for (stringBuilder = new StringBuilder(); class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
               stringBuilder.append(class3.getSimpleName()).append(' ');
            }

            return stringBuilder.toString().toLowerCase(Locale.ROOT);
         } else {
            return "";
         }
      }
   }

   public static boolean isCoil(Block block2, int value) {
      if (block2 == null || block2 == Blocks.air || value < 0 || value > 15) {
         return false;
      } else if (block2 == Block.blockRegistry.getObject("gregtech:gt.blockcasings5")) {
         return GtBlocks.coilTier(value) >= 0;
      } else {
         try {
            Object invoke2 = block2.getClass().getMethod("getCoilHeat", int.class).invoke(block2, value);
            return invoke2 instanceof Enum && !((Enum)invoke2).name().equalsIgnoreCase("None");
         } catch (Exception exception) {
            return false;
         }
      }
   }

   private static List<GuiRegistryBlockPicker.PickResult> heatingCoils() {
      ArrayList arrayList = new ArrayList();
      Object object = Block.blockRegistry.getObject("gregtech:gt.blockcasings5");
      if (object instanceof Block && object != Blocks.air) {
         Block block2 = (Block)object;

         for (int index = 0; index < GtBlocks.COIL_METAS.length; index++) {
            int value = GtBlocks.COIL_METAS[index];
            ItemStack itemStack = new ItemStack(block2, 1, value);
            if (itemStack.getItem() != null) {
               String text = GtBlocks.COIL_NAMES[index];

               try {
                  String text2 = itemStack.getDisplayName();
                  if (text2 != null && !text2.contains(".name")) {
                     text = text2;
                  }
               } catch (Exception exception) {
               }

               arrayList.add(new GuiRegistryBlockPicker.PickResult(block2, value, -1, text, "gt.blockcasings5 " + GtBlocks.COIL_NAMES[index], "gregtech", itemStack));
            }
         }
      }

      return arrayList;
   }

   private boolean matchesFilter(GuiRegistryBlockPicker.PickResult pickResult) {
      return this.showAllOverride || matchesSlot(this.filterMode, pickResult);
   }

   public static boolean matchesSlot(GuiRegistryBlockPicker.FilterMode filterMode2, GuiRegistryBlockPicker.PickResult pickResult) {
      if (filterMode2 == GuiRegistryBlockPicker.FilterMode.ALL) {
         return true;
      } else if (filterMode2 == GuiRegistryBlockPicker.FilterMode.COILS) {
         return isCoil(pickResult.block, pickResult.meta);
      } else if (filterMode2.ordinal() >= GuiRegistryBlockPicker.FilterMode.ENERGY.ordinal()
         && filterMode2.ordinal() <= GuiRegistryBlockPicker.FilterMode.MUFFLER.ordinal()
         && pickResult.gtMid < 0) {
         return false;
      } else {
         String text = pickResult.displayName != null ? pickResult.displayName.toLowerCase() : "";
         String text2 = pickResult.unlocalizedName != null ? pickResult.unlocalizedName.toLowerCase() : "";
         String text3 = getGtMteClassName(pickResult.gtMid);
         String text4 = text + " " + text2;
         boolean contains2 = text4.contains("input") || text4.contains("вход") || text4.contains("вхід") || text4.contains("stocking") || text4.contains("загруз");
         boolean contains3 = text4.contains("output") || text4.contains("выход") || text4.contains("вихід") || text4.contains("выгруз") || text4.contains("вигруз");
         switch (filterMode2) {
            case ENERGY:
               if (!text3.isEmpty()) {
                  boolean contains4 = text3.contains("energy") || text3.contains("dynamo") || text3.contains("laser");
                  boolean contains5 = text3.contains("hatch")
                     || text3.contains("target")
                     || text3.contains("source")
                     || text3.contains("tunnel")
                     || text3.contains("dynamo");
                  return contains4
                     && contains5
                     && !text3.contains("multiblock")
                     && !text3.contains("turbine")
                     && !text3.contains("battery")
                     && !text3.contains("generator")
                     && !text3.contains("reactor")
                     && !text3.contains("transformer");
               } else {
                  return pickResult.gtMid < 0
                     ? false
                     : text2.contains("hatch.energy")
                        || text2.contains("hatch.dynamo")
                        || text4.contains("energy hatch")
                        || text4.contains("dynamo hatch")
                        || text4.contains("laser target")
                        || text4.contains("laser source")
                        || text4.contains("энерголюк")
                        || text4.contains("енерголюк")
                        || text4.contains("енерговвод")
                        || text4.contains("энерговвод");
               }
            case BUS:
               if (!text3.isEmpty()) {
                  return text3.contains("inputbus")
                     || text3.contains("outputbus")
                     || text3.contains("bus") && (text3.contains("input") || text3.contains("output") || text3.contains("stocking"));
               }

               return text2.contains("bus.input") || text2.contains("bus.output") || (text4.contains("bus") || text4.contains("шин")) && (contains2 || contains3);
            case INPUT_BUS:
               if (!text3.isEmpty()) {
                  return (text3.contains("inputbus") || text3.contains("bus") && (text3.contains("input") || text3.contains("stocking")))
                     && !text3.contains("output");
               }

               return text2.contains("bus.input")
                  || text2.contains("hatch.input.bus")
                  || (
                        text4.contains("input bus")
                           || text4.contains("шин") && contains2
                           || text4.contains("шлюз") && contains2 && !text4.contains("жидкост") && !text4.contains("рідин")
                     )
                     && !text4.contains("output")
                     && !text4.contains("выход");
            case OUTPUT_BUS:
               if (!text3.isEmpty()) {
                  return (text3.contains("outputbus") || text3.contains("bus") && text3.contains("output")) && !text3.contains("input");
               }

               return text2.contains("bus.output")
                  || text2.contains("hatch.output.bus")
                  || (
                        text4.contains("output bus")
                           || text4.contains("шин") && contains3
                           || text4.contains("шлюз") && contains3 && !text4.contains("жидкост") && !text4.contains("рідин")
                     )
                     && !text4.contains("input")
                     && !text4.contains("вход");
            case HATCH:
               if (!text3.isEmpty()) {
                  return (
                        text3.contains("hatchinput")
                           || text3.contains("hatchoutput")
                           || (text3.contains("input") || text3.contains("output")) && text3.contains("hatch")
                     )
                     && !text3.contains("bus");
               }

               return (text2.contains("hatch.input") || text2.contains("hatch.output")) && !text2.contains("bus");
            case INPUT_HATCH:
               if (!text3.isEmpty()) {
                  return (
                        text3.contains("hatchinput")
                           || text3.contains("input") && text3.contains("hatch")
                           || text3.contains("multiinput")
                           || text3.contains("stockinginputhatch")
                     )
                     && !text3.contains("bus")
                     && !text3.contains("output")
                     && !text3.contains("energy")
                     && !text3.contains("dynamo");
               }

               return text2.contains("hatch.input") && !text2.contains("bus")
                  || (text4.contains("input hatch") || text4.contains("люк") && contains2)
                     && !text4.contains("bus")
                     && !text4.contains("шин")
                     && !text4.contains("output");
            case OUTPUT_HATCH:
               if (!text3.isEmpty()) {
                  return (text3.contains("hatchoutput") || text3.contains("output") && text3.contains("hatch"))
                     && !text3.contains("bus")
                     && !text3.contains("input")
                     && !text3.contains("energy")
                     && !text3.contains("dynamo");
               }

               return text2.contains("hatch.output") && !text2.contains("bus")
                  || (text4.contains("output hatch") || text4.contains("люк") && contains3)
                     && !text4.contains("bus")
                     && !text4.contains("шин")
                     && !text4.contains("input");
            case MAINT:
               if (!text3.isEmpty()) {
                  return text3.contains("maintenance") || text3.contains("drone");
               }

               return text4.contains("maintenance")
                  || text4.contains("drone")
                  || text4.contains("downlink")
                  || text4.contains("auto-taping")
                  || text4.contains("taping")
                  || text4.contains("обслугов")
                  || text4.contains("обслуживан")
                  || text4.contains("дрон")
                  || text4.contains("ремонт")
                  || text2.contains("hatch.maintenance");
            case MUFFLER:
               if ("extrautilities".equalsIgnoreCase(pickResult.modId)) {
                  return false;
               } else if (!text3.isEmpty()) {
                  return text3.contains("muffler");
               } else {
                  if (pickResult.gtMid >= 0) {
                     return false;
                  }

                  return text2.contains("hatch.muffler") || text4.contains("muffler hatch") || text4.contains("вихлоп") || text4.contains("выхлоп");
               }
            case GLASS:
               if (!"minecraft".equalsIgnoreCase(pickResult.modId) && pickResult.gtMid < 0) {
                  if (!text4.contains("glass") && !text4.contains("glas") && !text4.contains("скл") && !text4.contains("стек") && !text4.contains("боросил")) {
                     return false;
                  }

                  if (!text4.contains("pane") && !text4.contains("панель")) {
                     return text2.contains("bw.glas")
                        || text2.contains("glass")
                        || text4.contains("borosilicate")
                        || text4.contains("боросил")
                        || text4.contains("reinforced")
                        || text4.contains("укреплен")
                        || text4.contains("укріплен")
                        || text4.contains("laminate")
                        || text4.contains("ламин")
                        || text4.contains("ламін")
                        || text4.contains("optical")
                        || text4.contains("оптич")
                        || text4.contains("warded")
                        || text4.contains("кварцев")
                        || text4.contains("кварцов")
                        || text4.contains("glas")
                        || text4.contains("стекл")
                        || text4.contains("скло");
                  }

                  return false;
               }

               return false;
            case CABLES:
               return text4.contains("cable") || text4.contains("wire") || text4.contains("кабел") || text4.contains("провід") || text4.contains("провод");
            case PIPES:
               return text4.contains("pipe") || text4.contains("conduit") || text4.contains("труб");
            case CABLES_AND_PIPES:
               return text4.contains("cable")
                  || text4.contains("wire")
                  || text4.contains("pipe")
                  || text4.contains("conduit")
                  || text4.contains("кабел")
                  || text4.contains("провід")
                  || text4.contains("провод")
                  || text4.contains("труб");
            case CATALYST:
               return text4.contains("catalyst") || text4.contains("катализ") || text4.contains("каталіз") || text3.contains("catalyst");
            case DATA_ACCESS:
               return text4.contains("data access")
                  || text4.contains("data bank")
                  || text4.contains("optical")
                  || text4.contains("доступ")
                  || text4.contains("оптич")
                  || text3.contains("dataaccess")
                  || text3.contains("optical");
            case PARAM_HATCH:
               return text4.contains("param")
                  || text4.contains("rack")
                  || text4.contains("overclock")
                  || text4.contains("параметр")
                  || text4.contains("стойк")
                  || text3.contains("param")
                  || text3.contains("rack")
                  || text3.contains("overclock");
            case ROTOR:
               return text4.contains("rotor") || text4.contains("ротор") || text4.contains("турбин") || text4.contains("турбін") || text3.contains("rotor");
            case CAPACITOR:
               return text4.contains("capacitor")
                  || text4.contains("lapotronic")
                  || text4.contains("tfft")
                  || text4.contains("конденсатор")
                  || text4.contains("лапотрон")
                  || text4.contains("energycell");
            case PIPE_CASING:
               return text4.contains("pipe") && (text4.contains("casing") || text4.contains("box") || text4.contains("block"))
                  || text4.contains("труб") && (text4.contains("корпус") || text4.contains("обшив") || text4.contains("блок"));
            case UNIT_CASING:
               return text4.contains("unit_casing")
                  || text4.contains("component_casing")
                  || text2.contains("gt.blockcasings8")
                  || text4.contains("chassis")
                  || text4.contains("motor")
                  || text4.contains("accelerator")
                  || text4.contains("ускорит");
            case MANIPULATOR:
               return text4.contains("manipulator")
                  || text4.contains("shielding")
                  || text4.contains("spacetime")
                  || text4.contains("dilation")
                  || text4.contains("stabilis")
                  || text4.contains("манипул")
                  || text4.contains("маніпул")
                  || text4.contains("щит");
            case PISTON:
               return text4.contains("piston_block")
                  || text4.contains("protective")
                  || text4.contains("super_chest")
                  || text4.contains("защит")
                  || text4.contains("захис")
                  || text4.contains("поршен");
            case ESSENTIA:
               return text4.contains("essentia") || text4.contains("alchem") || text4.contains("эссенц") || text4.contains("есенц") || text4.contains("алхим");
            case CASING:
               return (
                     text4.contains("casing")
                        || text4.contains("корпус")
                        || text4.contains("обшив")
                        || text2.contains("gt.blockcasings")
                        || text2.contains("blockcasings")
                  )
                  && !text2.contains("gt.blockcasings5")
                  && !text4.contains("coil")
                  && !text4.contains("катушк")
                  && !text4.contains("котушк");
            default:
               return true;
         }
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      List list = this.filterMode == GuiRegistryBlockPicker.FilterMode.COILS ? heatingCoils() : getMasterCatalog();
      String text = this.searchText == null ? "" : this.searchText.trim().toLowerCase();
      String[] textArray = text.isEmpty() ? new String[0] : text.split("\\s+");

      for (int index = 0; index < list.size(); index++) {
         GuiRegistryBlockPicker.PickResult pickResult = (GuiRegistryBlockPicker.PickResult)list.get(index);
         if (this.matchesFilter(pickResult)) {
            if (textArray.length > 0) {
               String text2 = (pickResult.displayName + " " + pickResult.unlocalizedName + " " + pickResult.modId + (pickResult.gtMid >= 0 ? " " + pickResult.gtMid : "")).toLowerCase();
               boolean flag = true;

               for (int index2 = 0; index2 < textArray.length; index2++) {
                  if (!text2.contains(textArray[index2])) {
                     flag = false;
                     break;
                  }
               }

               if (!flag) {
                  continue;
               }
            }

            this.filtered.add(pickResult);
            if (this.filtered.size() >= 1500) {
               break;
            }
         }
      }

      int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
      if (this.scrollOffset > max2) {
         this.scrollOffset = max2;
      }

      if (this.btnToggleAll != null) {
         this.btnToggleAll.displayString = this.filterMode != GuiRegistryBlockPicker.FilterMode.ALL
            ? "Очистити пошук"
            : (this.showAllOverride ? "§aПоказано: УСІ" : "Фільтр: §e" + this.filterMode.title);
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         if (this.filterMode != GuiRegistryBlockPicker.FilterMode.ALL) {
            this.searchText = "";
            this.tfSearch.setText("");
            this.scrollOffset = 0;
            this.rebuildFiltered();
            return;
         }

         this.showAllOverride = !this.showAllOverride;
         this.scrollOffset = 0;
         this.rebuildFiltered();
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.tfSearch != null && this.tfSearch.textboxKeyTyped(character, value)) {
         this.searchText = this.tfSearch.getText();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      super.mouseClicked(value, value2, value3);
      if (this.tfSearch != null) {
         this.tfSearch.mouseClicked(value, value2, value3);
      }

      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 2) / 22;
         int value5 = this.scrollOffset + value4;
         if (value4 < this.visibleRows && value5 >= 0 && value5 < this.filtered.size()) {
            GuiRegistryBlockPicker.PickResult pickResult = this.filtered.get(value5);
            if (this.callback != null) {
               this.callback.onPicked(pickResult);
            }

            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (eventDWheel > 0) {
            this.scrollOffset = Math.max(0, this.scrollOffset - 3);
         }

         if (eventDWheel < 0) {
            this.scrollOffset = Math.min(max2, this.scrollOffset + 3);
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      GL11.glPushMatrix();

      try {
         GL11.glScalef(this.uiScale, this.uiScale, 1.0F);
         this.renderPanel((int)(value / this.uiScale), (int)(value2 / this.uiScale), amount);
      } finally {
         GL11.glPopMatrix();
      }
   }

   private void renderPanel(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§l" + this.title, this.panelX + this.panelW / 2, this.panelY + 11, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Пошук по реальній базі блоків гри / NEI (знайдено: §f" + this.filtered.size() + "§7)",
         this.panelX + this.panelW / 2,
         this.panelY + 22,
         DarkPurpleStyle.TEXT_MUTED
      );
      if (this.tfSearch != null) {
         DarkPurpleStyle.field(this.tfSearch);
      }

      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.filtered.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj, "Немає сумісних блоків за цим запитом.", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED
         );
      } else {
         for (int index = 0; index < this.visibleRows; index++) {
            int value3 = this.scrollOffset + index;
            if (value3 >= this.filtered.size()) {
               break;
            }

            GuiRegistryBlockPicker.PickResult pickResult = this.filtered.get(value3);
            int value4 = this.listY + 2 + index * 22;
            boolean flag = value >= this.listX && value <= this.listX + this.listW && value2 >= value4 && value2 < value4 + 22;
            if (flag) {
               Gui.drawRect(this.listX + 2, value4, this.listX + this.listW - 2, value4 + 22 - 1, DarkPurpleStyle.ROW);
            }

            RenderHelper.enableGUIStandardItemLighting();

            try {
               ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), pickResult.stack, this.listX + 6, value4 + 3);
            } catch (Throwable throwable) {
            }

            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(2896);
            this.fontRendererObj.drawString(this.trim(pickResult.displayName, 56), this.listX + 28, value4 + 3, DarkPurpleStyle.TEXT_PRIMARY);
            String text = "§7[" + pickResult.modId + "]" + (pickResult.gtMid >= 0 ? " mID:" + pickResult.gtMid : " meta:" + pickResult.meta);
            this.fontRendererObj.drawString(text, this.listX + 28, value4 + 13, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      this.fontRendererObj.drawString("§7Клікніть рядок, щоб вибрати блок.", this.panelX + 12, this.panelY + this.panelH - 24, DarkPurpleStyle.TEXT_MUTED);
      super.drawScreen(value, value2, amount);
   }

   private String trim(String text, int value) {
      if (text == null) {
         return "";
      } else {
         return text.length() > value ? text.substring(0, value - 1) + "…" : text;
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public interface Callback {
      void onPicked(GuiRegistryBlockPicker.PickResult pickResult);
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

      public PickResult(Block block2, int value, int value2, String text, String text2, ItemStack itemStack) {
         this(block2, value, value2, text, "", text2, itemStack);
      }

      public PickResult(Block block2, int value, int value2, String text, String text2, String text3, ItemStack itemStack) {
         this.block = block2;
         this.meta = value;
         this.gtMid = value2;
         this.displayName = text;
         this.unlocalizedName = text2 != null ? text2 : "";
         this.modId = text3;
         this.stack = itemStack;
      }
   }
}
