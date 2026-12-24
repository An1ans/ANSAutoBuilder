package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.GtnhMultiblockCatalog;
import com.ans.autobuilder.client.editor.GtnhPresets;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.StructureLibCapture;
import com.ans.autobuilder.config.ModConfig;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiGtnhPresets extends GuiScreen {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private static final int ROW_H = 24;
   private static final int BTN_TAB_ALL = 1;
   private static final int BTN_BETA_ACCEPT = 99;
   private static final int BTN_COIL = 10;
   private static final int BTN_ENERGY = 11;
   private static final int BTN_INPUT_BUS = 12;
   private static final int BTN_OUTPUT_BUS = 13;
   private static final int BTN_INPUT_HATCH = 14;
   private static final int BTN_OUTPUT_HATCH = 15;
   private static final int BTN_MAINT = 16;
   private static final int BTN_MUFFLER = 17;
   private static final int BTN_GLASS = 18;
   private static final int BTN_SIZE = 19;
   private static final int BTN_LOAD = 20;
   private static final int BTN_TO_EDITOR = 21;
   private static final int BTN_SAVE = 22;
   private static final int BTN_BACK = 23;
   private static final int BTN_NONE_ALL = 30;
   private static final int BTN_RESET_ALL = 31;
   private static final int BTN_CLR_COIL = 40;
   private static final int BTN_CLR_ENERGY = 41;
   private static final int BTN_CLR_INPUT_BUS = 42;
   private static final int BTN_CLR_OUTPUT_BUS = 43;
   private static final int BTN_CLR_INPUT_HATCH = 44;
   private static final int BTN_CLR_OUTPUT_HATCH = 45;
   private static final int BTN_CLR_MAINT = 46;
   private static final int BTN_CLR_MUFFLER = 47;
   private static final int BTN_CLR_GLASS = 48;
   private static final int BTN_SPEC_1 = 50;
   private static final int BTN_SPEC_2 = 51;
   private static final int BTN_CLR_SPEC_1 = 52;
   private static final int BTN_CLR_SPEC_2 = 53;
   private final GuiScreen parentScreen;
   private boolean showAllFromGame = true;
   private final List<GtnhPresets.PresetType> allPresets = java.util.Collections.emptyList();
   private final List<GtnhPresets.PresetType> filteredPresets = new ArrayList<>();
   private List<GtnhMultiblockCatalog.DiscoveredMultiblock> allGameMbs = new ArrayList<>();
   private final List<GtnhMultiblockCatalog.DiscoveredMultiblock> filteredGameMbs = new ArrayList<>();
   private GtnhMultiblockCatalog.DiscoveredMultiblock selectedGameMb = null;
   private GtnhMultiblockCatalog.MultiblockCaps activeCaps = new GtnhMultiblockCatalog.MultiblockCaps();
   private GtnhPresets.PresetConfig cfg = new GtnhPresets.PresetConfig();
   private GtnhPresets.BuiltPreset previewPreset;
   private GuiTextField tfSearch;
   private String searchText = "";
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int scrollOffset = 0;
   private DarkPurpleStyle.StyledButton btnTabAll;
   private DarkPurpleStyle.StyledButton btnBetaAccept;
   private boolean showBetaWarning = false;
   private boolean sizeDropdownOpen = false;
   private int sizeDropdownScroll = 0;
   private int ddX;
   private int ddY;
   private int ddW;
   private int ddH;
   private int ddVisible;
   private static final int DD_ROW_H = 15;
   private DarkPurpleStyle.StyledButton btnCoil;
   private DarkPurpleStyle.StyledButton btnEnergy;
   private DarkPurpleStyle.StyledButton btnInBus;
   private DarkPurpleStyle.StyledButton btnOutBus;
   private DarkPurpleStyle.StyledButton btnInHatch;
   private DarkPurpleStyle.StyledButton btnOutHatch;
   private DarkPurpleStyle.StyledButton btnMaint;
   private DarkPurpleStyle.StyledButton btnMuffler;
   private DarkPurpleStyle.StyledButton btnGlass;
   private DarkPurpleStyle.StyledButton btnSize;
   private DarkPurpleStyle.StyledButton btnClrCoil;
   private DarkPurpleStyle.StyledButton btnClrEnergy;
   private DarkPurpleStyle.StyledButton btnClrInBus;
   private DarkPurpleStyle.StyledButton btnClrOutBus;
   private DarkPurpleStyle.StyledButton btnClrInHatch;
   private DarkPurpleStyle.StyledButton btnClrOutHatch;
   private DarkPurpleStyle.StyledButton btnClrMaint;
   private DarkPurpleStyle.StyledButton btnClrMuffler;
   private DarkPurpleStyle.StyledButton btnClrGlass;
   private DarkPurpleStyle.StyledButton btnSpec1;
   private DarkPurpleStyle.StyledButton btnSpec2;
   private DarkPurpleStyle.StyledButton btnClrSpec1;
   private DarkPurpleStyle.StyledButton btnClrSpec2;
   private int specPage; private DarkPurpleStyle.StyledButton nextSpec;
   private int specSlot1 = 0;
   private int specSlot2 = 0;
   private float uiScale = 1.0F;
   private int logicalW;
   private int logicalH;

   public GuiGtnhPresets(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
      this.showBetaWarning = !ModConfig.gtPresetsBetaAccepted;
      this.showAllFromGame = true;
      this.allGameMbs = GtnhMultiblockCatalog.getAllMultiblocks();
      if (!this.allGameMbs.isEmpty()) {
         this.selectedGameMb = this.allGameMbs.get(0);
      }

      this.rebuildFiltered();
      this.rebuildPreview();
   }

   private void rebuildFiltered() {
      String text = this.searchText == null ? "" : this.searchText.trim().toLowerCase(java.util.Locale.ROOT);
      String[] textArray = text.isEmpty() ? new String[0] : text.split("\\s+");
      this.filteredPresets.clear();

      for (int index = 0; index < this.allPresets.size(); index++) {
         GtnhPresets.PresetType presetType = this.allPresets.get(index);
         String text2 = (presetType.title + " " + presetType.subtitle).toLowerCase(java.util.Locale.ROOT);
         if (this.matchesAll(text2, textArray)) {
            this.filteredPresets.add(presetType);
         }
      }

      this.filteredGameMbs.clear();

      for (int index2 = 0; index2 < this.allGameMbs.size(); index2++) {
         GtnhMultiblockCatalog.DiscoveredMultiblock discoveredMultiblock = this.allGameMbs.get(index2);
         String text3 = (discoveredMultiblock.displayName + " " + discoveredMultiblock.sourceTag + " " + discoveredMultiblock.className + " " + discoveredMultiblock.mId).toLowerCase(java.util.Locale.ROOT);
         if (this.matchesAll(text3, textArray)) {
            this.filteredGameMbs.add(discoveredMultiblock);
         }
      }

      int size2 = this.showAllFromGame ? this.filteredGameMbs.size() : this.filteredPresets.size();
      int max2 = Math.max(1, (this.listH - 4) / 24);
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, size2 - max2));
   }

   private boolean matchesAll(String text, String[] textArray) {
      for (int index = 0; index < textArray.length; index++) {
         if (!text.contains(textArray[index])) {
            return false;
         }
      }

      return true;
   }

   private void rebuildPreview() {
      if (this.showAllFromGame && this.selectedGameMb != null) {
         this.activeCaps = GtnhMultiblockCatalog.detectCaps(this.selectedGameMb);
         if (this.cfg.sizeParam > this.activeCaps.maxTier) {
            this.cfg.sizeParam = Math.max(1, this.activeCaps.maxTier);
         }

         if (this.cfg.sizeParam < 1) {
            this.cfg.sizeParam = 1;
         }

         this.previewPreset = GtnhMultiblockCatalog.buildGenericWithController(this.selectedGameMb, this.cfg);
         if (GtnhMultiblockCatalog.hasCoils(this.previewPreset)) {
            this.activeCaps.hasCoils = true;
         }
      } else {
         this.previewPreset = this.showAllFromGame ? null : GtnhPresets.build(this.cfg);
      }
   }

   public void initGui() {
      this.uiScale = Math.min(1.0F, Math.min(this.width / 652.0F, this.height / 390.0F));
      this.logicalW = (int)(this.width / this.uiScale);
      this.logicalH = (int)(this.height / this.uiScale);
      this.buttonList.clear();
      this.panelW = Math.min(this.logicalW - 14, 636);
      this.panelH = Math.min(this.logicalH - 14, 374);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      this.listX = this.panelX + 12;
      this.listW = 232;
      this.btnTabAll = new DarkPurpleStyle.StyledButton(
         1, this.listX, this.panelY + 32, this.listW, 16, "Контролери з гри · " + this.allGameMbs.size(), this.showAllFromGame
      );
      this.buttonList.add(this.btnTabAll);
      this.btnBetaAccept = new DarkPurpleStyle.StyledButton(99, this.logicalW / 2 - 70, this.logicalH / 2 + 52, 140, 22, "§lПрийняти", true);
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.listX, this.panelY + 51, this.listW, 16);
      this.tfSearch.setMaxStringLength(48);
      this.tfSearch.setText(this.searchText);
      this.listY = this.panelY + 70;
      this.listH = this.panelH - 110;
      int right=listX+listW+16, half=(panelX+panelW-right-18)/2;
      int other=right+half+6;
      btnCoil=control(10,right,panelY+124,half-21,"",false);
      btnClrCoil=control(40,right+half-19,panelY+124,19,"×",false);
      btnEnergy=control(11,other,panelY+124,half-21,"",false);
      btnClrEnergy=control(41,other+half-19,panelY+124,19,"×",false);
      btnGlass=control(18,right,panelY+147,half-21,"",false);
      btnClrGlass=control(48,right+half-19,panelY+147,19,"×",false);
      btnSize=control(19,other,panelY+147,half,"",false);
      btnInBus=control(12,right,panelY+191,half-21,"",false);
      btnClrInBus=control(42,right+half-19,panelY+191,19,"×",false);
      btnOutBus=control(13,other,panelY+191,half-21,"",false);
      btnClrOutBus=control(43,other+half-19,panelY+191,19,"×",false);
      btnInHatch=control(14,right,panelY+214,half-21,"",false);
      btnClrInHatch=control(44,right+half-19,panelY+214,19,"×",false);
      btnOutHatch=control(15,other,panelY+214,half-21,"",false);
      btnClrOutHatch=control(45,other+half-19,panelY+214,19,"×",false);
      btnMaint=control(16,right,panelY+257,half-21,"",false);
      btnClrMaint=control(46,right+half-19,panelY+257,19,"×",false);
      btnMuffler=control(17,other,panelY+257,half-21,"",false);
      btnClrMuffler=control(47,other+half-19,panelY+257,19,"×",false);
      btnSpec1=control(50,right,panelY+280,half-21,"",false);
      btnClrSpec1=control(52,right+half-19,panelY+280,19,"×",false);
      btnSpec2=control(51,other,panelY+280,half-21,"",false);
      btnClrSpec2=control(53,other+half-19,panelY+280,19,"×",false);
      nextSpec=control(820,panelX+224,panelY+3,134,"",false);
      control(30,right,panelY+308,half,"Без усього (чистий)",false);
      control(31,other,panelY+308,half,"Скинути параметри",false);
      int bottom=panelY+panelH-29;
      control(23,listX,bottom,96,"Назад",false);
      control(22,right-90,bottom,130,"Зберегти .schematic",false);
      control(21,right+46,bottom,131,"У редактор",false);
      control(20,other,bottom,half,"Показати голограму",true);
      this.rebuildFiltered();
      this.refreshButtons();
   }

   private DarkPurpleStyle.StyledButton control(int id,int x,int y,int width,String title,boolean main){
      DarkPurpleStyle.StyledButton b=new DarkPurpleStyle.StyledButton(id,x,y,width,19,title,main);
      buttonList.add(b);
      return b;
   }
   private void section(String title,int x,int y){
      fontRendererObj.drawString(title,x,y,DarkPurpleStyle.ACCENT_GLOW);
      Gui.drawRect(x+fontRendererObj.getStringWidth(title)+8,y+4,panelX+panelW-12,y+5,DarkPurpleStyle.BORDER_MUTED);
   }

   private String labelPick(String text, GuiRegistryBlockPicker.PickResult pickResult, String text2, int value) {
      if (pickResult == GtnhPresets.SKIP_SLOT) {
         return text.replace("§e", "§c").replace("§b", "§c").replace("§a", "§c").replace("§d", "§c").replace("§6", "§c").replace("§f", "§c") + "НЕМАЄ";
      } else {
         String text3 = pickResult != null ? this.trim(pickResult.displayName, value) : text2;
         return text + text3;
      }
   }

   private void updateClrBtn(DarkPurpleStyle.StyledButton styledButton, boolean flag, GuiRegistryBlockPicker.PickResult pickResult) {
      styledButton.enabled = flag;
      styledButton.displayString = pickResult == GtnhPresets.SKIP_SLOT ? "§a↺" : "§c×";
   }

   private void refreshButtons() {
      for (Object value : this.buttonList) {
         if (value instanceof GuiButton) {
            GuiButton guiButton = (GuiButton)value;
            if (guiButton.id == 22 || guiButton.id == 20 || guiButton.id == 21) {
               guiButton.enabled = this.previewPreset != null && this.previewPreset.blockCount > 0;
            }
         }
      }

      boolean flag = this.showAllFromGame;
      GtnhPresets.PresetType presetType = this.cfg.type;
      GtnhMultiblockCatalog.MultiblockCaps multiblockCaps = this.activeCaps != null ? this.activeCaps : new GtnhMultiblockCatalog.MultiblockCaps();
      this.btnCoil.enabled = flag ? multiblockCaps.hasCoils : presetType.hasCoils;
      this.btnCoil.displayString = this.btnCoil.enabled
         ? this.labelPick("Котушки: §e", this.cfg.customCoil, flag ? "авто" : GtnhPresets.COIL_NAMES[this.cfg.coilIdx], 36)
         : "Котушки: §7—";
      this.updateClrBtn(this.btnClrCoil, this.btnCoil.enabled, this.cfg.customCoil);
      this.btnEnergy.enabled = flag ? multiblockCaps.hasEnergy : presetType.hasEnergy;
      this.btnEnergy.displayString = this.btnEnergy.enabled
         ? this.labelPick("Енерговхід NEI: §b", this.cfg.customEnergy, "вибрати...", 18)
         : "Енерговвод: §7—";
      this.updateClrBtn(this.btnClrEnergy, this.btnEnergy.enabled, this.cfg.customEnergy);
      this.btnInBus.enabled = flag ? multiblockCaps.hasInputBus : presetType.hasIO;
      this.btnInBus.displayString = this.btnInBus.enabled
         ? this.labelPick("Вх. люк (предм.): §a", this.cfg.customInputBus, "вибрати", 11)
         : "Вх. шлюз: §7—";
      this.updateClrBtn(this.btnClrInBus, this.btnInBus.enabled, this.cfg.customInputBus);
      this.btnOutBus.enabled = flag ? multiblockCaps.hasOutputBus : presetType.hasIO;
      this.btnOutBus.displayString = this.btnOutBus.enabled
         ? this.labelPick("Вих. люк (предм.): §e", this.cfg.customOutputBus, "вибрати", 10)
         : "Вих. шлюз: §7—";
      this.updateClrBtn(this.btnClrOutBus, this.btnOutBus.enabled, this.cfg.customOutputBus);
      this.btnInHatch.enabled = flag ? multiblockCaps.hasInputHatch : presetType.hasIO;
      this.btnInHatch.displayString = this.btnInHatch.enabled
         ? this.labelPick("Вх. шлюз (рід.): §b", this.cfg.customInputHatch, "вибрати", 11)
         : "Вх. шлюз: §7—";
      this.updateClrBtn(this.btnClrInHatch, this.btnInHatch.enabled, this.cfg.customInputHatch);
      this.btnOutHatch.enabled = flag ? multiblockCaps.hasOutputHatch : presetType.hasIO;
      this.btnOutHatch.displayString = this.btnOutHatch.enabled
         ? this.labelPick("Вих. шлюз (рід.): §3", this.cfg.customOutputHatch, "вибрати", 10)
         : "Вих. шлюз: §7—";
      this.updateClrBtn(this.btnClrOutHatch, this.btnOutHatch.enabled, this.cfg.customOutputHatch);
      this.btnMaint.enabled = flag ? multiblockCaps.hasMaint : presetType.hasMaint;
      this.btnMaint.displayString = this.btnMaint.enabled ? this.labelPick("Тех. люк: §d", this.cfg.customMaint, "Standard", 11) : "Тех. люк: §7—";
      this.updateClrBtn(this.btnClrMaint, this.btnMaint.enabled, this.cfg.customMaint);
      this.btnMuffler.enabled = flag ? multiblockCaps.hasMuffler : presetType.hasMuffler;
      this.btnMuffler.displayString = this.btnMuffler.enabled ? this.labelPick("Вихлоп: §6", this.cfg.customMuffler, "вибрати", 11) : "Вихлоп: §7—";
      this.updateClrBtn(this.btnClrMuffler, this.btnMuffler.enabled, this.cfg.customMuffler);
      this.btnGlass.enabled = flag ? multiblockCaps.hasGlass : presetType.hasGlass;
      this.btnGlass.displayString = this.btnGlass.enabled
         ? this.labelPick("Спец. скло: §f", this.cfg.customGlass, "Borosilicate", 10)
         : "Спец. скло: §7—";
      this.updateClrBtn(this.btnClrGlass, this.btnGlass.enabled, this.cfg.customGlass);
      this.btnSize.enabled = flag ? multiblockCaps.maxTier > 1 : presetType.hasSizeParam;
      if (flag) {
         int max2 = Math.max(1, multiblockCaps.maxTier);
         int max3 = Math.max(1, Math.min(max2, this.cfg.sizeParam));
         this.btnSize.displayString = this.btnSize.enabled
            ? "Тір/Розмір: §e" + max3 + "§7/" + max2 + (this.sizeDropdownOpen ? " ▲" : " ▼")
            : "Тір/Розмір: §7фікс.";
      } else if (presetType == GtnhPresets.PresetType.CLEANROOM) {
         int value2 = this.cfg.sizeParam <= 5 ? 5 : (this.cfg.sizeParam <= 7 ? 7 : 9);
         this.btnSize.displayString = "Розмір: §e" + value2 + "x" + value2 + "x" + value2;
      } else if (!flag && presetType == GtnhPresets.PresetType.DISTILLATION) {
         this.btnSize.displayString = "Висота: §e" + Math.max(4, Math.min(12, this.cfg.sizeParam));
      } else if (!flag && presetType == GtnhPresets.PresetType.ASSEMBLY_LINE) {
         this.btnSize.displayString = "Довжина: §e" + Math.max(5, Math.min(16, this.cfg.sizeParam));
      } else {
         this.btnSize.displayString = "Розмір: §7авто";
      }

      ArrayList arrayList = new ArrayList();
      if (flag) {
         if (multiblockCaps.hasCatalyst) {
            arrayList.add(1);
         }

         if (multiblockCaps.hasData) {
            arrayList.add(2);
         }

         if (multiblockCaps.hasParam) {
            arrayList.add(3);
         }

         if (multiblockCaps.hasRotor) {
            arrayList.add(4);
         }

         if (multiblockCaps.hasCapacitor) {
            arrayList.add(5);
         }

         if (multiblockCaps.hasPipeCasing) {
            arrayList.add(6);
         }

         if (multiblockCaps.hasUnitCasing) {
            arrayList.add(7);
         }

         if (multiblockCaps.hasManipulator) {
            arrayList.add(8);
         }

         if (multiblockCaps.hasPiston) {
            arrayList.add(9);
         }

         if (multiblockCaps.hasEssentia) {
            arrayList.add(10);
         }

         if (multiblockCaps.hasCasing) {
            arrayList.add(11);
         }
      }

      int pages=Math.max(1,(arrayList.size()+1)/2);
      specPage=Math.floorMod(specPage,pages);
      int first=specPage*2;
      nextSpec.visible=pages>1;
      nextSpec.displayString="Спец. слоти  "+(specPage+1)+"/"+pages+"  >";
      specSlot1=arrayList.size()>first?(Integer)arrayList.get(first):0;
      specSlot2=arrayList.size()>first+1?(Integer)arrayList.get(first+1):0;
      this.applySpecBtn(this.btnSpec1, this.btnClrSpec1, this.specSlot1);
      this.applySpecBtn(this.btnSpec2, this.btnClrSpec2, this.specSlot2);
   }

   private void applySpecBtn(DarkPurpleStyle.StyledButton styledButton, DarkPurpleStyle.StyledButton styledButton2, int value) {
      if (styledButton != null && styledButton2 != null) {
         if (value == 0) {
            styledButton.enabled = false;
            styledButton.displayString = "Спец.: §7—";
            styledButton2.enabled = false;
            styledButton2.displayString = "§7×";
         } else {
            styledButton.enabled = true;
            GuiRegistryBlockPicker.PickResult pickResult = this.getSpecValue(value);
            styledButton.displayString = this.labelPick(this.getSpecPrefix(value), pickResult, "вибрати", 10);
            this.updateClrBtn(styledButton2, true, pickResult);
         }
      }
   }

   private String getSpecPrefix(int value) {
      switch (value) {
         case 1:
            return "Каталіз.: §d";
         case 2:
            return "Data: §b";
         case 3:
            return "Rack: §9";
         case 4:
            return "Ротор: §6";
         case 5:
            return "Конденс.: §b";
         case 6:
            return "Труби: §7";
         case 7:
            return "Мотор: §a";
         case 8:
            return "Маніп.: §d";
         case 9:
            return "Поршень: §e";
         case 10:
            return "Есенція: §5";
         case 11:
            return "Casing: §7";
         default:
            return "Спец.: §7";
      }
   }

   private String getSpecTitle(int value) {
      switch (value) {
         case 1:
            return "Каталізатор (Chemical Plant / ін.)";
         case 2:
            return "Data / Доступ (Data Access / Optical)";
         case 3:
            return "Параметр / Rack (Quantum Computer)";
         case 4:
            return "Ротор / Турбіна (Rotor Holder)";
         case 5:
            return "Конденсатор / LSC / TFFT";
         case 6:
            return "Трубний корпус (Pipe Casing)";
         case 7:
            return "Електр. блок / Мотор / Component";
         case 8:
            return "Маніпулятор / Щит / EoH поле";
         case 9:
            return "Поршень / Захисний блок";
         case 10:
            return "Есенція / Алхімія";
         case 11:
            return "Корпус / Обшивка (Casing)";
         default:
            return "Спец. блок";
      }
   }

   private GuiRegistryBlockPicker.FilterMode getSpecFilter(int value) {
      switch (value) {
         case 1:
            return GuiRegistryBlockPicker.FilterMode.CATALYST;
         case 2:
            return GuiRegistryBlockPicker.FilterMode.DATA_ACCESS;
         case 3:
            return GuiRegistryBlockPicker.FilterMode.PARAM_HATCH;
         case 4:
            return GuiRegistryBlockPicker.FilterMode.ROTOR;
         case 5:
            return GuiRegistryBlockPicker.FilterMode.CAPACITOR;
         case 6:
            return GuiRegistryBlockPicker.FilterMode.PIPE_CASING;
         case 7:
            return GuiRegistryBlockPicker.FilterMode.UNIT_CASING;
         case 8:
            return GuiRegistryBlockPicker.FilterMode.MANIPULATOR;
         case 9:
            return GuiRegistryBlockPicker.FilterMode.PISTON;
         case 10:
            return GuiRegistryBlockPicker.FilterMode.ESSENTIA;
         case 11:
            return GuiRegistryBlockPicker.FilterMode.CASING;
         default:
            return GuiRegistryBlockPicker.FilterMode.ALL;
      }
   }

   private GuiRegistryBlockPicker.PickResult getSpecValue(int value) {
      switch (value) {
         case 1:
            return this.cfg.customCatalyst;
         case 2:
            return this.cfg.customData;
         case 3:
            return this.cfg.customParam;
         case 4:
            return this.cfg.customRotor;
         case 5:
            return this.cfg.customCapacitor;
         case 6:
            return this.cfg.customPipeCasing;
         case 7:
            return this.cfg.customUnitCasing;
         case 8:
            return this.cfg.customManipulator;
         case 9:
            return this.cfg.customPiston;
         case 10:
            return this.cfg.customEssentia;
         case 11:
            return this.cfg.customCasing;
         default:
            return null;
      }
   }

   private void setSpecValue(int value, GuiRegistryBlockPicker.PickResult pickResult) {
      switch (value) {
         case 1:
            this.cfg.customCatalyst = pickResult;
            break;
         case 2:
            this.cfg.customData = pickResult;
            break;
         case 3:
            this.cfg.customParam = pickResult;
            break;
         case 4:
            this.cfg.customRotor = pickResult;
            break;
         case 5:
            this.cfg.customCapacitor = pickResult;
            break;
         case 6:
            this.cfg.customPipeCasing = pickResult;
            break;
         case 7:
            this.cfg.customUnitCasing = pickResult;
            break;
         case 8:
            this.cfg.customManipulator = pickResult;
            break;
         case 9:
            this.cfg.customPiston = pickResult;
            break;
         case 10:
            this.cfg.customEssentia = pickResult;
            break;
         case 11:
            this.cfg.customCasing = pickResult;
      }
   }

   private void openPicker(String text, GuiRegistryBlockPicker.FilterMode filterMode, String text2, final int var4) {
      this.mc.displayGuiScreen(new GuiRegistryBlockPicker(this, text, filterMode, text2, new GuiRegistryBlockPicker.Callback() {
         @Override
         public void onPicked(GuiRegistryBlockPicker.PickResult text) {
            switch (var4) {
               case 10:
                  GuiGtnhPresets.this.cfg.customCoil = text;
                  break;
               case 11:
                  GuiGtnhPresets.this.cfg.customEnergy = text;
                  break;
               case 12:
                  GuiGtnhPresets.this.cfg.customInputBus = text;
                  break;
               case 13:
                  GuiGtnhPresets.this.cfg.customOutputBus = text;
                  break;
               case 14:
                  GuiGtnhPresets.this.cfg.customInputHatch = text;
                  break;
               case 15:
                  GuiGtnhPresets.this.cfg.customOutputHatch = text;
                  break;
               case 16:
                  GuiGtnhPresets.this.cfg.customMaint = text;
                  break;
               case 17:
                  GuiGtnhPresets.this.cfg.customMuffler = text;
                  break;
               case 18:
                  GuiGtnhPresets.this.cfg.customGlass = text;
                  break;
               default:
                  if (var4 > 100) {
                     GuiGtnhPresets.this.setSpecValue(var4 - 100, text);
                  }
            }

            GuiGtnhPresets.this.rebuildPreview();
         }
      }));
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (this.showBetaWarning) {
         if (guiButton.id == 99) {
            ModConfig.saveGtPresetsBetaAccepted(true);
            this.showBetaWarning = false;
         }
      } else {
         switch (guiButton.id) {
            case 1:
            
               this.showAllFromGame = true;
               this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
               this.searchText = "";
               this.tfSearch = null;
               this.rebuildPreview();
               this.scrollOffset = 0;
               this.sizeDropdownOpen = false;
               this.initGui();
               break;
            case 10:
               this.openPicker("Котушки (усі тіри GTNH)", GuiRegistryBlockPicker.FilterMode.COILS, "", 10);
               break;
            case 11:
               this.openPicker("Енерговводи (2A / Multi-Amp / Лазер / Динамо)", GuiRegistryBlockPicker.FilterMode.ENERGY, "", 11);
               break;
            case 12:
               this.openPicker("Вх. люки предметів (Input Bus / Quantum / ME / Stocking)", GuiRegistryBlockPicker.FilterMode.INPUT_BUS, "", 12);
               break;
            case 13:
               this.openPicker("Вих. люки предметів (Output Bus / Quantum / ME)", GuiRegistryBlockPicker.FilterMode.OUTPUT_BUS, "", 13);
               break;
            case 14:
               this.openPicker("Вх. шлюзи рідин (Input Hatch / Quad / Humongous / ME)", GuiRegistryBlockPicker.FilterMode.INPUT_HATCH, "", 14);
               break;
            case 15:
               this.openPicker("Вих. шлюзи рідин (Output Hatch / Quad / Humongous / ME)", GuiRegistryBlockPicker.FilterMode.OUTPUT_HATCH, "", 15);
               break;
            case 16:
               this.openPicker("Тех. люк (Maintenance / Drone / Auto / Debug)", GuiRegistryBlockPicker.FilterMode.MAINT, "", 16);
               break;
            case 17:
               this.openPicker("Вихлопні люки (Muffler)", GuiRegistryBlockPicker.FilterMode.MUFFLER, "", 17);
               break;
            case 18:
               this.openPicker("Спец. скло (Borosilicate / Reinforced / Optical)", GuiRegistryBlockPicker.FilterMode.GLASS, "", 18);
               break;
            case 19:
               if (this.showAllFromGame && this.activeCaps != null && this.activeCaps.maxTier > 1) {
                  this.sizeDropdownOpen = !this.sizeDropdownOpen;
                  if (this.sizeDropdownOpen) {
                     int value = this.activeCaps.maxTier;
                     this.ddVisible = Math.min(7, value);
                     this.ddW = this.btnSize.width;
                     this.ddH = this.ddVisible * 15 + 2;
                     this.ddX = this.btnSize.xPosition;
                     this.ddY = this.btnSize.yPosition + this.btnSize.height + 1;
                     if (this.ddY + this.ddH > this.logicalH - 6) {
                        this.ddY = this.btnSize.yPosition - this.ddH - 1;
                     }

                     int max2 = Math.max(1, Math.min(value, this.cfg.sizeParam));
                     this.sizeDropdownScroll = Math.max(0, Math.min(value - this.ddVisible, max2 - this.ddVisible / 2 - 1));
                  }

                  this.refreshButtons();
               } else if (this.cfg.type == GtnhPresets.PresetType.CLEANROOM) {
                  this.cfg.sizeParam = this.cfg.sizeParam <= 5 ? 7 : (this.cfg.sizeParam <= 7 ? 9 : 5);
                  this.rebuildPreview();
                  this.refreshButtons();
               } else if (this.cfg.type == GtnhPresets.PresetType.DISTILLATION) {
                  this.cfg.sizeParam = this.cfg.sizeParam >= 12 ? 4 : this.cfg.sizeParam + 1;
                  this.rebuildPreview();
                  this.refreshButtons();
               } else if (this.cfg.type == GtnhPresets.PresetType.ASSEMBLY_LINE) {
                  this.cfg.sizeParam = this.cfg.sizeParam >= 16 ? 5 : this.cfg.sizeParam + 1;
                  this.rebuildPreview();
                  this.refreshButtons();
               }
               break;
            case 20:
               int floor2 = (int)Math.floor(this.mc.thePlayer.posX) + 1;
               int floor3 = (int)Math.floor(this.mc.thePlayer.posY);
               int floor4 = (int)Math.floor(this.mc.thePlayer.posZ) + 1;
               GtnhPresets.loadAsActiveHologram(this.previewPreset, floor2, floor3, floor4);
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.invalidate();
               this.say("§aЗавантажено: §e" + this.previewPreset.name + " §7(" + this.previewPreset.blockCount + " блоків)");
               this.mc.displayGuiScreen(null);
               break;
            case 21:
               int floor5 = (int)Math.floor(this.mc.thePlayer.posX) + 1;
               int floor6 = (int)Math.floor(this.mc.thePlayer.posY);
               int floor7 = (int)Math.floor(this.mc.thePlayer.posZ) + 1;
               GtnhPresets.addToEditorScene(this.previewPreset, floor5, floor6, floor7);
               this.say("§aДодано в Редактор: §e" + this.previewPreset.name);
               this.mc.displayGuiScreen(new GuiSchematicEditor(this.parentScreen));
               break;
            case 22:
               File file = ConfigurationHandler.schematicDirectory;
               if (file == null) {
                  file = new File(this.mc.mcDataDir, "schematics");
               }

               if (!file.exists()) {
                  file.mkdirs();
               }

               String safeName = (this.previewPreset.name != null ? this.previewPreset.name : "preset").replaceAll("[^a-zA-Z0-9._-]", "_");
               File file2 = new File(file, safeName + ".schematic");
               boolean savePresetToFile2 = GtnhPresets.savePresetToFile(this.previewPreset, file2);
               this.say(savePresetToFile2 ? "§aЗбережено: §e" + file2.getName() : "§cПомилка збереження.");
               break;
            case 23:
               this.mc.displayGuiScreen(this.parentScreen);
               break;
            case 30:
               this.cfg.customCoil = GtnhPresets.SKIP_SLOT;
               this.cfg.customEnergy = GtnhPresets.SKIP_SLOT;
               this.cfg.customInputBus = GtnhPresets.SKIP_SLOT;
               this.cfg.customOutputBus = GtnhPresets.SKIP_SLOT;
               this.cfg.customInputHatch = GtnhPresets.SKIP_SLOT;
               this.cfg.customOutputHatch = GtnhPresets.SKIP_SLOT;
               this.cfg.customMaint = GtnhPresets.SKIP_SLOT;
               this.cfg.customMuffler = GtnhPresets.SKIP_SLOT;
               this.cfg.customGlass = GtnhPresets.SKIP_SLOT;

               for (int index = 1; index <= 11; index++) {
                  this.setSpecValue(index, GtnhPresets.SKIP_SLOT);
               }

               this.rebuildPreview();
               this.refreshButtons();
               this.say("§eУсі додаткові слоти (люки, шини, котушки, скло) вимкнено.");
               break;
            case 31:
               this.cfg.sizeParam = new GtnhPresets.PresetConfig().sizeParam;
               this.sizeDropdownOpen = false;
               this.cfg.customCoil = null;
               this.cfg.customEnergy = null;
               this.cfg.customInputBus = null;
               this.cfg.customOutputBus = null;
               this.cfg.customInputHatch = null;
               this.cfg.customOutputHatch = null;
               this.cfg.customMaint = null;
               this.cfg.customMuffler = null;
               this.cfg.customGlass = null;

               for (int index2 = 1; index2 <= 11; index2++) {
                  this.setSpecValue(index2, null);
               }

               this.rebuildPreview();
               this.refreshButtons();
               this.say("§aУсі слоти скинуто до стандартних.");
               break;
            case 40:
               this.cfg.customCoil = this.cfg.customCoil == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 41:
               this.cfg.customEnergy = this.cfg.customEnergy == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 42:
               this.cfg.customInputBus = this.cfg.customInputBus == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 43:
               this.cfg.customOutputBus = this.cfg.customOutputBus == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 44:
               this.cfg.customInputHatch = this.cfg.customInputHatch == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 45:
               this.cfg.customOutputHatch = this.cfg.customOutputHatch == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 46:
               this.cfg.customMaint = this.cfg.customMaint == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 47:
               this.cfg.customMuffler = this.cfg.customMuffler == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 48:
               this.cfg.customGlass = this.cfg.customGlass == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT;
               this.rebuildPreview();
               this.refreshButtons();
               break;
            case 820: specPage++; refreshButtons(); return;
            case 50:
               if (this.specSlot1 > 0) {
                  this.openPicker(this.getSpecTitle(this.specSlot1), this.getSpecFilter(this.specSlot1), "", 100 + this.specSlot1);
               }
               break;
            case 51:
               if (this.specSlot2 > 0) {
                  this.openPicker(this.getSpecTitle(this.specSlot2), this.getSpecFilter(this.specSlot2), "", 100 + this.specSlot2);
               }
               break;
            case 52:
               if (this.specSlot1 > 0) {
                  this.setSpecValue(this.specSlot1, this.getSpecValue(this.specSlot1) == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT);
                  this.rebuildPreview();
                  this.refreshButtons();
               }
               break;
            case 53:
               if (this.specSlot2 > 0) {
                  this.setSpecValue(this.specSlot2, this.getSpecValue(this.specSlot2) == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT);
                  this.rebuildPreview();
                  this.refreshButtons();
               }
         }
      }
   }

   private void say(String text) {
      if (this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("§d[Мультиблоки GTNH]§f " + text));
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.showBetaWarning) {
         if (value == 1) {
            this.mc.displayGuiScreen(this.parentScreen);
         }
      } else if (this.sizeDropdownOpen && value == 1) {
         this.sizeDropdownOpen = false;
         this.refreshButtons();
      } else if (this.tfSearch != null && this.tfSearch.textboxKeyTyped(character, value)) {
         this.searchText = this.tfSearch.getText(); this.sizeDropdownOpen=false;
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      if (this.showBetaWarning) {
         if (value3 == 0 && this.btnBetaAccept != null && this.btnBetaAccept.mousePressed(this.mc, value, value2)) {
            this.btnBetaAccept.func_146113_a(this.mc.getSoundHandler());
            ModConfig.saveGtPresetsBetaAccepted(true);
            this.showBetaWarning = false;
         }
      } else {
         if (this.sizeDropdownOpen && value3 == 0) {
            if (value >= this.ddX && value <= this.ddX + this.ddW && value2 >= this.ddY && value2 <= this.ddY + this.ddH) {
               int value4 = (value2 - this.ddY - 1) / 15;
               int value5 = this.sizeDropdownScroll + value4 + 1;
               int value6 = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
               if (value5 >= 1 && value5 <= value6) {
                  this.cfg.sizeParam = value5;
                  this.sizeDropdownOpen = false;
                  this.rebuildPreview();
                  this.refreshButtons();
               }

               return;
            }

            boolean flag = value >= this.btnSize.xPosition
               && value <= this.btnSize.xPosition + this.btnSize.width
               && value2 >= this.btnSize.yPosition
               && value2 <= this.btnSize.yPosition + this.btnSize.height;
            this.sizeDropdownOpen = false;
            this.refreshButtons();
            if (flag) {
               return;
            }
         }

         super.mouseClicked(value, value2, value3);
         if (this.tfSearch != null) {
            this.tfSearch.mouseClicked(value, value2, value3);
         }

         if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= listY+2 && value2 < listY+2+((listH-4)/24)*24) {
            int value7 = (value2 - this.listY - 2) / 24;
            int value8 = this.scrollOffset + value7;
            if (this.showAllFromGame) {
               if (value8 >= 0 && value8 < this.filteredGameMbs.size()) {
                  this.selectedGameMb = this.filteredGameMbs.get(value8);
                  this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
                  this.cfg.sizeParam = 1;
                  this.sizeDropdownOpen = false;
                  this.rebuildPreview();
                  this.refreshButtons();
               }
            } else if (value8 >= 0 && value8 < this.filteredPresets.size()) {
               this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
               this.cfg.type = this.filteredPresets.get(value8);
               if (this.cfg.type == GtnhPresets.PresetType.CLEANROOM && this.cfg.sizeParam != 5 && this.cfg.sizeParam != 7 && this.cfg.sizeParam != 9) {
                  this.cfg.sizeParam = 5;
               } else if (this.cfg.type != GtnhPresets.PresetType.DISTILLATION || this.cfg.sizeParam >= 4 && this.cfg.sizeParam <= 12) {
                  if (this.cfg.type == GtnhPresets.PresetType.ASSEMBLY_LINE && (this.cfg.sizeParam < 5 || this.cfg.sizeParam > 16)) {
                     this.cfg.sizeParam = 6;
                  }
               } else {
                  this.cfg.sizeParam = 6;
               }

               this.rebuildPreview();
               this.refreshButtons();
            }
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      if (!this.showBetaWarning) {
         int eventDWheel = Mouse.getEventDWheel();
         if (eventDWheel != 0) {
            if (this.sizeDropdownOpen) {
               int value = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
               int max2 = Math.max(0, value - this.ddVisible);
               if (eventDWheel > 0) {
                  this.sizeDropdownScroll = Math.max(0, this.sizeDropdownScroll - 1);
               }

               if (eventDWheel < 0) {
                  this.sizeDropdownScroll = Math.min(max2, this.sizeDropdownScroll + 1);
               }

               return;
            }

            int max3 = Math.max(1, (this.listH - 4) / 24);
            int size2 = this.showAllFromGame ? this.filteredGameMbs.size() : this.filteredPresets.size();
            int max4 = Math.max(0, size2 - max3);
            if (eventDWheel > 0) {
               this.scrollOffset = Math.max(0, this.scrollOffset - 3);
            }

            if (eventDWheel < 0) {
               this.scrollOffset = Math.min(max4, this.scrollOffset + 3);
            }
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
      int right=listX+listW+16;
      fontRendererObj.drawString("§lGTNH 2.9   /   Мультиблоки",listX,panelY+11,DarkPurpleStyle.TEXT_PRIMARY);
      int count=showAllFromGame?filteredGameMbs.size():filteredPresets.size();
      String found="Знайдено  "+count;
      fontRendererObj.drawString(found,panelX+panelW-12-fontRendererObj.getStringWidth(found),panelY+11,DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(listX,panelY+24,panelX+panelW-12,panelY+25,DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(right-8,panelY+32,right-7,panelY+329,DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(listX,panelY+337,panelX+panelW-12,panelY+338,DarkPurpleStyle.BORDER_MUTED);
      section("Конструкція",right,panelY+111);
      section("Вхід та вихід",right,panelY+178);
      section("Обслуговування й корпус",right,panelY+244);
      if (this.tfSearch != null) {
         this.tfSearch.drawTextBox();
         if(searchText.isEmpty() && !tfSearch.isFocused())fontRendererObj.drawString("Пошук за назвою, модом або ID",listX+5,panelY+55,DarkPurpleStyle.TEXT_MUTED);
      }

      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      int max2 = Math.max(1, (this.listH - 4) / 24);
      if(count==0)fontRendererObj.drawString("Нічого не знайдено",listX+8,listY+10,DarkPurpleStyle.TEXT_MUTED);
      if(count>max2){
         int thumb=Math.max(12,listH*max2/count);
         int y=listY+(listH-thumb)*scrollOffset/(count-max2);
         Gui.drawRect(listX+listW-2,y,listX+listW,y+thumb,DarkPurpleStyle.ACCENT_GLOW);
      }
      if (this.showAllFromGame) {
         for (int index = 0; index < max2; index++) {
            int value3 = this.scrollOffset + index;
            if (value3 >= this.filteredGameMbs.size()) {
               break;
            }

            GtnhMultiblockCatalog.DiscoveredMultiblock discoveredMultiblock = this.filteredGameMbs.get(value3);
            int value4 = this.listY + 2 + index * 24;
            boolean flag = discoveredMultiblock == this.selectedGameMb;
            if (flag) {
               Gui.drawRect(this.listX + 2, value4, this.listX + this.listW - 2, value4 + 24 - 1, DarkPurpleStyle.CARD_HOVER);
            }

            RenderHelper.enableGUIStandardItemLighting();

            try {
               ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), discoveredMultiblock.iconStack, this.listX + 4, value4 + 3);
            } catch (Throwable throwable) {
            }

            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(2896);
            this.fontRendererObj.drawString(fontRendererObj.trimStringToWidth(discoveredMultiblock.displayName,listW-32), this.listX + 24, value4 + 3, -1906448);
            this.fontRendererObj.drawString("§7[" + discoveredMultiblock.sourceTag + "] mID:" + discoveredMultiblock.mId, this.listX + 24, value4 + 13, -7035976);
         }
      } else {
         for (int index2 = 0; index2 < max2; index2++) {
            int value5 = this.scrollOffset + index2;
            if (value5 >= this.filteredPresets.size()) {
               break;
            }

            GtnhPresets.PresetType presetType = this.filteredPresets.get(value5);
            int value6 = this.listY + 2 + index2 * 24;
            boolean flag2 = presetType == this.cfg.type;
            if (flag2) {
               Gui.drawRect(this.listX + 2, value6, this.listX + this.listW - 2, value6 + 24 - 1, DarkPurpleStyle.CARD_HOVER);
            }

            this.fontRendererObj.drawString((flag2 ? "§e▶ " : "§7  ") + this.trim(presetType.title, 28), this.listX + 4, value6 + 3, -1906448);
            this.fontRendererObj.drawString("§7" + this.trim(presetType.subtitle, 32), this.listX + 10, value6 + 13, -7035976);
         }
      }

      int value7 = this.listX + this.listW + 16;
      int value8 = this.panelY + 32;
      if (this.previewPreset != null && !this.previewPreset.missingSlots.isEmpty()) {
         this.fontRendererObj
            .drawString(this.fontRendererObj.trimStringToWidth("Не знайдено позицій · " + this.previewPreset.missingSlots, 316), value7 + 6, value8 + 60, -1726149);
      }

      if (this.previewPreset != null) {
         int value9 = this.panelX + this.panelW - 12 - value7;
         Gui.drawRect(value7, value8, value7 + value9, value8 + 72, DarkPurpleStyle.CARD_BG);
         Gui.drawRect(value7, value8, value7 + value9, value8 + 1, DarkPurpleStyle.BORDER_PURPLE);
         this.fontRendererObj.drawString("§l" + this.trim(this.previewPreset.name, 30), value7 + 8, value8 + 8, -1906448);
         this.fontRendererObj
            .drawString(
               "Розміри: §e"
                  + this.previewPreset.width
                  + "x"
                  + this.previewPreset.height
                  + "x"
                  + this.previewPreset.length
                  + " §7| Блоків: §a"
                  + this.previewPreset.blockCount,
               value7 + 8,
               value8 + 22,
               -7035976
            );
         if (this.showAllFromGame && this.selectedGameMb != null) {
            this.fontRendererObj
               .drawString("Мод · " + this.selectedGameMb.sourceTag + "   /  ID " + this.selectedGameMb.mId, value7 + 8, value8 + 34, -7035976);
            this.fontRendererObj
               .drawString("StructureLib · " + this.trim(StructureLibCapture.lastMethodUsed, 35), value7 + 8, value8 + 46, DarkPurpleStyle.ACCENT_GLOW);
         } else {
            this.fontRendererObj.drawString("Ручний шаблон   /   " + this.trim(this.cfg.type.title, 29), value7 + 8, value8 + 42, -7035976);
         }
      } else {
         this.fontRendererObj.drawString("Немає геометрії для цього контролера", value7 + 6, value8 + 10, -1726149);
         this.fontRendererObj.drawString("Обери інший розмір або контролер", value7 + 6, value8 + 26, -1906448);
         if (StructureLibCapture.lastError != null) {
            this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(StructureLibCapture.lastError, 300), value7 + 6, value8 + 43, -7035976);
         }
      }

      super.drawScreen(value, value2, amount);
      if (this.sizeDropdownOpen && !this.showBetaWarning) {
         int value10 = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
         Gui.drawRect(this.ddX, this.ddY, this.ddX + this.ddW, this.ddY + this.ddH, -266923484);
         Gui.drawRect(this.ddX, this.ddY, this.ddX + this.ddW, this.ddY + 1, DarkPurpleStyle.BORDER_PURPLE);
         Gui.drawRect(this.ddX, this.ddY + this.ddH - 1, this.ddX + this.ddW, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);
         Gui.drawRect(this.ddX, this.ddY, this.ddX + 1, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);
         Gui.drawRect(this.ddX + this.ddW - 1, this.ddY, this.ddX + this.ddW, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);

         for (int index3 = 0; index3 < this.ddVisible; index3++) {
            int value11 = this.sizeDropdownScroll + index3 + 1;
            if (value11 > value10) {
               break;
            }

            int value12 = this.ddY + 1 + index3 * 15;
            boolean flag3 = value >= this.ddX && value <= this.ddX + this.ddW && value2 >= value12 && value2 < value12 + 15;
            boolean flag4 = value11 == this.cfg.sizeParam;
            if (flag3) {
               Gui.drawRect(this.ddX + 1, value12, this.ddX + this.ddW - 1, value12 + 15, -865192520);
            } else if (flag4) {
               Gui.drawRect(this.ddX + 1, value12, this.ddX + this.ddW - 1, value12 + 15, 1716135290);
            }

            String text = (flag4 ? "§e▶ Тір/Розмір: " : "§f  Тір/Розмір: ") + value11;
            this.fontRendererObj.drawString(text, this.ddX + 6, value12 + 4, -1906448);
         }
      }

      if (this.showBetaWarning) {
         Gui.drawRect(0, 0, this.logicalW, this.logicalH, -871692270);
         int min2 = Math.min(this.logicalW - 24, 380);
         short value13 = 152;
         int value14 = (this.logicalW - min2) / 2;
         int value15 = (this.logicalH - value13) / 2;
         DarkPurpleStyle.drawOrnatePanel(value14, value15, min2, value13);
         Gui.drawRect(value14 + 2, value15 + 2, value14 + min2 - 2, value15 + 4, -22016);
         this.drawCenteredString(this.fontRendererObj, "§6§l⚠ УВАГА: ПРЕСЕТИ GT (BETA)", value14 + min2 / 2, value15 + 18, -13244);
         this.drawCenteredString(this.fontRendererObj, "§f§lЦей розділ перебуває у BETA-тестуванні.", value14 + min2 / 2, value15 + 40, -1);
         this.drawCenteredString(this.fontRendererObj, "§e§lМожливі неточності у структурі мультиблоків,", value14 + min2 / 2, value15 + 58, -8056);
         this.drawCenteredString(this.fontRendererObj, "§e§lпідборі блоків, котушок, люків або розмірів.", value14 + min2 / 2, value15 + 72, -8056);
         this.drawCenteredString(this.fontRendererObj, "§f§lЗавжди перевіряйте голограму перед будівництвом!", value14 + min2 / 2, value15 + 92, -1);
         if (this.btnBetaAccept != null) {
            this.btnBetaAccept.xPosition = value14 + min2 / 2 - 70;
            this.btnBetaAccept.yPosition = value15 + value13 - 36;
            this.btnBetaAccept.drawButton(this.mc, value, value2);
         }
      }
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
}

