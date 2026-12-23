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

   public GuiGtnhPresets(GuiScreen var1) {
      this.parentScreen = var1;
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
      String var1 = this.searchText == null ? "" : this.searchText.trim().toLowerCase(java.util.Locale.ROOT);
      String[] var2 = var1.isEmpty() ? new String[0] : var1.split("\\s+");
      this.filteredPresets.clear();

      for (int var3 = 0; var3 < this.allPresets.size(); var3++) {
         GtnhPresets.PresetType var4 = this.allPresets.get(var3);
         String var5 = (var4.title + " " + var4.subtitle).toLowerCase(java.util.Locale.ROOT);
         if (this.matchesAll(var5, var2)) {
            this.filteredPresets.add(var4);
         }
      }

      this.filteredGameMbs.clear();

      for (int var6 = 0; var6 < this.allGameMbs.size(); var6++) {
         GtnhMultiblockCatalog.DiscoveredMultiblock var8 = this.allGameMbs.get(var6);
         String var10 = (var8.displayName + " " + var8.sourceTag + " " + var8.className + " " + var8.mId).toLowerCase(java.util.Locale.ROOT);
         if (this.matchesAll(var10, var2)) {
            this.filteredGameMbs.add(var8);
         }
      }

      int var7 = this.showAllFromGame ? this.filteredGameMbs.size() : this.filteredPresets.size();
      int var9 = Math.max(1, (this.listH - 4) / 24);
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, var7 - var9));
   }

   private boolean matchesAll(String var1, String[] var2) {
      for (int var3 = 0; var3 < var2.length; var3++) {
         if (!var1.contains(var2[var3])) {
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

   public void func_73866_w_() {
      this.uiScale = Math.min(1.0F, Math.min(this.field_146294_l / 652.0F, this.field_146295_m / 390.0F));
      this.logicalW = (int)(this.field_146294_l / this.uiScale);
      this.logicalH = (int)(this.field_146295_m / this.uiScale);
      this.field_146292_n.clear();
      this.panelW = Math.min(this.logicalW - 14, 636);
      this.panelH = Math.min(this.logicalH - 14, 374);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      this.listX = this.panelX + 12;
      this.listW = 232;
      this.btnTabAll = new DarkPurpleStyle.StyledButton(
         1, this.listX, this.panelY + 32, this.listW, 16, "Контролери з гри · " + this.allGameMbs.size(), this.showAllFromGame
      );
      this.field_146292_n.add(this.btnTabAll);
      this.btnBetaAccept = new DarkPurpleStyle.StyledButton(99, this.logicalW / 2 - 70, this.logicalH / 2 + 52, 140, 22, "§lПрийняти", true);
      this.tfSearch = new GuiTextField(this.field_146289_q, this.listX, this.panelY + 51, this.listW, 16);
      this.tfSearch.func_146203_f(48);
      this.tfSearch.func_146180_a(this.searchText);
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
      field_146292_n.add(b);
      return b;
   }
   private void section(String title,int x,int y){
      field_146289_q.func_78276_b(title,x,y,DarkPurpleStyle.ACCENT_GLOW);
      Gui.func_73734_a(x+field_146289_q.func_78256_a(title)+8,y+4,panelX+panelW-12,y+5,DarkPurpleStyle.BORDER_MUTED);
   }

   private String labelPick(String var1, GuiRegistryBlockPicker.PickResult var2, String var3, int var4) {
      if (var2 == GtnhPresets.SKIP_SLOT) {
         return var1.replace("§e", "§c").replace("§b", "§c").replace("§a", "§c").replace("§d", "§c").replace("§6", "§c").replace("§f", "§c") + "НЕМАЄ";
      } else {
         String var5 = var2 != null ? this.trim(var2.displayName, var4) : var3;
         return var1 + var5;
      }
   }

   private void updateClrBtn(DarkPurpleStyle.StyledButton var1, boolean var2, GuiRegistryBlockPicker.PickResult var3) {
      var1.field_146124_l = var2;
      var1.field_146126_j = var3 == GtnhPresets.SKIP_SLOT ? "§a↺" : "§c×";
   }

   private void refreshButtons() {
      for (Object var2 : this.field_146292_n) {
         if (var2 instanceof GuiButton) {
            GuiButton var3 = (GuiButton)var2;
            if (var3.field_146127_k == 22 || var3.field_146127_k == 20 || var3.field_146127_k == 21) {
               var3.field_146124_l = this.previewPreset != null && this.previewPreset.blockCount > 0;
            }
         }
      }

      boolean var6 = this.showAllFromGame;
      GtnhPresets.PresetType var7 = this.cfg.type;
      GtnhMultiblockCatalog.MultiblockCaps var8 = this.activeCaps != null ? this.activeCaps : new GtnhMultiblockCatalog.MultiblockCaps();
      this.btnCoil.field_146124_l = var6 ? var8.hasCoils : var7.hasCoils;
      this.btnCoil.field_146126_j = this.btnCoil.field_146124_l
         ? this.labelPick("Котушки: §e", this.cfg.customCoil, var6 ? "авто" : GtnhPresets.COIL_NAMES[this.cfg.coilIdx], 36)
         : "Котушки: §7—";
      this.updateClrBtn(this.btnClrCoil, this.btnCoil.field_146124_l, this.cfg.customCoil);
      this.btnEnergy.field_146124_l = var6 ? var8.hasEnergy : var7.hasEnergy;
      this.btnEnergy.field_146126_j = this.btnEnergy.field_146124_l
         ? this.labelPick("Енерговхід NEI: §b", this.cfg.customEnergy, "вибрати...", 18)
         : "Енерговвод: §7—";
      this.updateClrBtn(this.btnClrEnergy, this.btnEnergy.field_146124_l, this.cfg.customEnergy);
      this.btnInBus.field_146124_l = var6 ? var8.hasInputBus : var7.hasIO;
      this.btnInBus.field_146126_j = this.btnInBus.field_146124_l
         ? this.labelPick("Вх. люк (предм.): §a", this.cfg.customInputBus, "вибрати", 11)
         : "Вх. шлюз: §7—";
      this.updateClrBtn(this.btnClrInBus, this.btnInBus.field_146124_l, this.cfg.customInputBus);
      this.btnOutBus.field_146124_l = var6 ? var8.hasOutputBus : var7.hasIO;
      this.btnOutBus.field_146126_j = this.btnOutBus.field_146124_l
         ? this.labelPick("Вих. люк (предм.): §e", this.cfg.customOutputBus, "вибрати", 10)
         : "Вих. шлюз: §7—";
      this.updateClrBtn(this.btnClrOutBus, this.btnOutBus.field_146124_l, this.cfg.customOutputBus);
      this.btnInHatch.field_146124_l = var6 ? var8.hasInputHatch : var7.hasIO;
      this.btnInHatch.field_146126_j = this.btnInHatch.field_146124_l
         ? this.labelPick("Вх. шлюз (рід.): §b", this.cfg.customInputHatch, "вибрати", 11)
         : "Вх. шлюз: §7—";
      this.updateClrBtn(this.btnClrInHatch, this.btnInHatch.field_146124_l, this.cfg.customInputHatch);
      this.btnOutHatch.field_146124_l = var6 ? var8.hasOutputHatch : var7.hasIO;
      this.btnOutHatch.field_146126_j = this.btnOutHatch.field_146124_l
         ? this.labelPick("Вих. шлюз (рід.): §3", this.cfg.customOutputHatch, "вибрати", 10)
         : "Вих. шлюз: §7—";
      this.updateClrBtn(this.btnClrOutHatch, this.btnOutHatch.field_146124_l, this.cfg.customOutputHatch);
      this.btnMaint.field_146124_l = var6 ? var8.hasMaint : var7.hasMaint;
      this.btnMaint.field_146126_j = this.btnMaint.field_146124_l ? this.labelPick("Тех. люк: §d", this.cfg.customMaint, "Standard", 11) : "Тех. люк: §7—";
      this.updateClrBtn(this.btnClrMaint, this.btnMaint.field_146124_l, this.cfg.customMaint);
      this.btnMuffler.field_146124_l = var6 ? var8.hasMuffler : var7.hasMuffler;
      this.btnMuffler.field_146126_j = this.btnMuffler.field_146124_l ? this.labelPick("Вихлоп: §6", this.cfg.customMuffler, "вибрати", 11) : "Вихлоп: §7—";
      this.updateClrBtn(this.btnClrMuffler, this.btnMuffler.field_146124_l, this.cfg.customMuffler);
      this.btnGlass.field_146124_l = var6 ? var8.hasGlass : var7.hasGlass;
      this.btnGlass.field_146126_j = this.btnGlass.field_146124_l
         ? this.labelPick("Спец. скло: §f", this.cfg.customGlass, "Borosilicate", 10)
         : "Спец. скло: §7—";
      this.updateClrBtn(this.btnClrGlass, this.btnGlass.field_146124_l, this.cfg.customGlass);
      this.btnSize.field_146124_l = var6 ? var8.maxTier > 1 : var7.hasSizeParam;
      if (var6) {
         int var4 = Math.max(1, var8.maxTier);
         int var5 = Math.max(1, Math.min(var4, this.cfg.sizeParam));
         this.btnSize.field_146126_j = this.btnSize.field_146124_l
            ? "Тір/Розмір: §e" + var5 + "§7/" + var4 + (this.sizeDropdownOpen ? " ▲" : " ▼")
            : "Тір/Розмір: §7фікс.";
      } else if (var7 == GtnhPresets.PresetType.CLEANROOM) {
         int var9 = this.cfg.sizeParam <= 5 ? 5 : (this.cfg.sizeParam <= 7 ? 7 : 9);
         this.btnSize.field_146126_j = "Розмір: §e" + var9 + "x" + var9 + "x" + var9;
      } else if (!var6 && var7 == GtnhPresets.PresetType.DISTILLATION) {
         this.btnSize.field_146126_j = "Висота: §e" + Math.max(4, Math.min(12, this.cfg.sizeParam));
      } else if (!var6 && var7 == GtnhPresets.PresetType.ASSEMBLY_LINE) {
         this.btnSize.field_146126_j = "Довжина: §e" + Math.max(5, Math.min(16, this.cfg.sizeParam));
      } else {
         this.btnSize.field_146126_j = "Розмір: §7авто";
      }

      ArrayList var10 = new ArrayList();
      if (var6) {
         if (var8.hasCatalyst) {
            var10.add(1);
         }

         if (var8.hasData) {
            var10.add(2);
         }

         if (var8.hasParam) {
            var10.add(3);
         }

         if (var8.hasRotor) {
            var10.add(4);
         }

         if (var8.hasCapacitor) {
            var10.add(5);
         }

         if (var8.hasPipeCasing) {
            var10.add(6);
         }

         if (var8.hasUnitCasing) {
            var10.add(7);
         }

         if (var8.hasManipulator) {
            var10.add(8);
         }

         if (var8.hasPiston) {
            var10.add(9);
         }

         if (var8.hasEssentia) {
            var10.add(10);
         }

         if (var8.hasCasing) {
            var10.add(11);
         }
      }

      int pages=Math.max(1,(var10.size()+1)/2);
      specPage=Math.floorMod(specPage,pages);
      int first=specPage*2;
      nextSpec.field_146125_m=pages>1;
      nextSpec.field_146126_j="Спец. слоти  "+(specPage+1)+"/"+pages+"  >";
      specSlot1=var10.size()>first?(Integer)var10.get(first):0;
      specSlot2=var10.size()>first+1?(Integer)var10.get(first+1):0;
      this.applySpecBtn(this.btnSpec1, this.btnClrSpec1, this.specSlot1);
      this.applySpecBtn(this.btnSpec2, this.btnClrSpec2, this.specSlot2);
   }

   private void applySpecBtn(DarkPurpleStyle.StyledButton var1, DarkPurpleStyle.StyledButton var2, int var3) {
      if (var1 != null && var2 != null) {
         if (var3 == 0) {
            var1.field_146124_l = false;
            var1.field_146126_j = "Спец.: §7—";
            var2.field_146124_l = false;
            var2.field_146126_j = "§7×";
         } else {
            var1.field_146124_l = true;
            GuiRegistryBlockPicker.PickResult var4 = this.getSpecValue(var3);
            var1.field_146126_j = this.labelPick(this.getSpecPrefix(var3), var4, "вибрати", 10);
            this.updateClrBtn(var2, true, var4);
         }
      }
   }

   private String getSpecPrefix(int var1) {
      switch (var1) {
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

   private String getSpecTitle(int var1) {
      switch (var1) {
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

   private GuiRegistryBlockPicker.FilterMode getSpecFilter(int var1) {
      switch (var1) {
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

   private GuiRegistryBlockPicker.PickResult getSpecValue(int var1) {
      switch (var1) {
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

   private void setSpecValue(int var1, GuiRegistryBlockPicker.PickResult var2) {
      switch (var1) {
         case 1:
            this.cfg.customCatalyst = var2;
            break;
         case 2:
            this.cfg.customData = var2;
            break;
         case 3:
            this.cfg.customParam = var2;
            break;
         case 4:
            this.cfg.customRotor = var2;
            break;
         case 5:
            this.cfg.customCapacitor = var2;
            break;
         case 6:
            this.cfg.customPipeCasing = var2;
            break;
         case 7:
            this.cfg.customUnitCasing = var2;
            break;
         case 8:
            this.cfg.customManipulator = var2;
            break;
         case 9:
            this.cfg.customPiston = var2;
            break;
         case 10:
            this.cfg.customEssentia = var2;
            break;
         case 11:
            this.cfg.customCasing = var2;
      }
   }

   private void openPicker(String var1, GuiRegistryBlockPicker.FilterMode var2, String var3, final int var4) {
      this.field_146297_k.func_147108_a(new GuiRegistryBlockPicker(this, var1, var2, var3, new GuiRegistryBlockPicker.Callback() {
         @Override
         public void onPicked(GuiRegistryBlockPicker.PickResult var1) {
            switch (var4) {
               case 10:
                  GuiGtnhPresets.this.cfg.customCoil = var1;
                  break;
               case 11:
                  GuiGtnhPresets.this.cfg.customEnergy = var1;
                  break;
               case 12:
                  GuiGtnhPresets.this.cfg.customInputBus = var1;
                  break;
               case 13:
                  GuiGtnhPresets.this.cfg.customOutputBus = var1;
                  break;
               case 14:
                  GuiGtnhPresets.this.cfg.customInputHatch = var1;
                  break;
               case 15:
                  GuiGtnhPresets.this.cfg.customOutputHatch = var1;
                  break;
               case 16:
                  GuiGtnhPresets.this.cfg.customMaint = var1;
                  break;
               case 17:
                  GuiGtnhPresets.this.cfg.customMuffler = var1;
                  break;
               case 18:
                  GuiGtnhPresets.this.cfg.customGlass = var1;
                  break;
               default:
                  if (var4 > 100) {
                     GuiGtnhPresets.this.setSpecValue(var4 - 100, var1);
                  }
            }

            GuiGtnhPresets.this.rebuildPreview();
         }
      }));
   }

   protected void func_146284_a(GuiButton var1) {
      if (this.showBetaWarning) {
         if (var1.field_146127_k == 99) {
            ModConfig.saveGtPresetsBetaAccepted(true);
            this.showBetaWarning = false;
         }
      } else {
         switch (var1.field_146127_k) {
            case 1:
            
               this.showAllFromGame = true;
               this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
               this.searchText = "";
               this.tfSearch = null;
               this.rebuildPreview();
               this.scrollOffset = 0;
               this.sizeDropdownOpen = false;
               this.func_73866_w_();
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
                     int var9 = this.activeCaps.maxTier;
                     this.ddVisible = Math.min(7, var9);
                     this.ddW = this.btnSize.field_146120_f;
                     this.ddH = this.ddVisible * 15 + 2;
                     this.ddX = this.btnSize.field_146128_h;
                     this.ddY = this.btnSize.field_146129_i + this.btnSize.field_146121_g + 1;
                     if (this.ddY + this.ddH > this.logicalH - 6) {
                        this.ddY = this.btnSize.field_146129_i - this.ddH - 1;
                     }

                     int var12 = Math.max(1, Math.min(var9, this.cfg.sizeParam));
                     this.sizeDropdownScroll = Math.max(0, Math.min(var9 - this.ddVisible, var12 - this.ddVisible / 2 - 1));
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
               int var8 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70165_t) + 1;
               int var11 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70163_u);
               int var14 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70161_v) + 1;
               GtnhPresets.loadAsActiveHologram(this.previewPreset, var8, var11, var14);
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.invalidate();
               this.say("§aЗавантажено: §e" + this.previewPreset.name + " §7(" + this.previewPreset.blockCount + " блоків)");
               this.field_146297_k.func_147108_a(null);
               break;
            case 21:
               int var7 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70165_t) + 1;
               int var10 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70163_u);
               int var13 = (int)Math.floor(this.field_146297_k.field_71439_g.field_70161_v) + 1;
               GtnhPresets.addToEditorScene(this.previewPreset, var7, var10, var13);
               this.say("§aДодано в Редактор: §e" + this.previewPreset.name);
               this.field_146297_k.func_147108_a(new GuiSchematicEditor(this.parentScreen));
               break;
            case 22:
               File var6 = ConfigurationHandler.schematicDirectory;
               if (var6 == null) {
                  var6 = new File(this.field_146297_k.field_71412_D, "schematics");
               }

               if (!var6.exists()) {
                  var6.mkdirs();
               }

               String safeName = (this.previewPreset.name != null ? this.previewPreset.name : "preset").replaceAll("[^a-zA-Z0-9._-]", "_");
               File var3 = new File(var6, safeName + ".schematic");
               boolean var4 = GtnhPresets.savePresetToFile(this.previewPreset, var3);
               this.say(var4 ? "§aЗбережено: §e" + var3.getName() : "§cПомилка збереження.");
               break;
            case 23:
               this.field_146297_k.func_147108_a(this.parentScreen);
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

               for (int var5 = 1; var5 <= 11; var5++) {
                  this.setSpecValue(var5, GtnhPresets.SKIP_SLOT);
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

               for (int var2 = 1; var2 <= 11; var2++) {
                  this.setSpecValue(var2, null);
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

   private void say(String var1) {
      if (this.field_146297_k.field_71439_g != null) {
         this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText("§d[Мультиблоки GTNH]§f " + var1));
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.showBetaWarning) {
         if (var2 == 1) {
            this.field_146297_k.func_147108_a(this.parentScreen);
         }
      } else if (this.sizeDropdownOpen && var2 == 1) {
         this.sizeDropdownOpen = false;
         this.refreshButtons();
      } else if (this.tfSearch != null && this.tfSearch.func_146201_a(var1, var2)) {
         this.searchText = this.tfSearch.func_146179_b(); this.sizeDropdownOpen=false;
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      if (this.showBetaWarning) {
         if (var3 == 0 && this.btnBetaAccept != null && this.btnBetaAccept.func_146116_c(this.field_146297_k, var1, var2)) {
            this.btnBetaAccept.func_146113_a(this.field_146297_k.func_147118_V());
            ModConfig.saveGtPresetsBetaAccepted(true);
            this.showBetaWarning = false;
         }
      } else {
         if (this.sizeDropdownOpen && var3 == 0) {
            if (var1 >= this.ddX && var1 <= this.ddX + this.ddW && var2 >= this.ddY && var2 <= this.ddY + this.ddH) {
               int var10 = (var2 - this.ddY - 1) / 15;
               int var11 = this.sizeDropdownScroll + var10 + 1;
               int var6 = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
               if (var11 >= 1 && var11 <= var6) {
                  this.cfg.sizeParam = var11;
                  this.sizeDropdownOpen = false;
                  this.rebuildPreview();
                  this.refreshButtons();
               }

               return;
            }

            boolean var4 = var1 >= this.btnSize.field_146128_h
               && var1 <= this.btnSize.field_146128_h + this.btnSize.field_146120_f
               && var2 >= this.btnSize.field_146129_i
               && var2 <= this.btnSize.field_146129_i + this.btnSize.field_146121_g;
            this.sizeDropdownOpen = false;
            this.refreshButtons();
            if (var4) {
               return;
            }
         }

         super.func_73864_a(var1, var2, var3);
         if (this.tfSearch != null) {
            this.tfSearch.func_146192_a(var1, var2, var3);
         }

         if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= listY+2 && var2 < listY+2+((listH-4)/24)*24) {
            int var9 = (var2 - this.listY - 2) / 24;
            int var5 = this.scrollOffset + var9;
            if (this.showAllFromGame) {
               if (var5 >= 0 && var5 < this.filteredGameMbs.size()) {
                  this.selectedGameMb = this.filteredGameMbs.get(var5);
                  this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
                  this.cfg.sizeParam = 1;
                  this.sizeDropdownOpen = false;
                  this.rebuildPreview();
                  this.refreshButtons();
               }
            } else if (var5 >= 0 && var5 < this.filteredPresets.size()) {
               this.cfg = new GtnhPresets.PresetConfig(); specPage=0;
               this.cfg.type = this.filteredPresets.get(var5);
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

   public void func_146274_d() {
      super.func_146274_d();
      if (!this.showBetaWarning) {
         int var1 = Mouse.getEventDWheel();
         if (var1 != 0) {
            if (this.sizeDropdownOpen) {
               int var5 = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
               int var6 = Math.max(0, var5 - this.ddVisible);
               if (var1 > 0) {
                  this.sizeDropdownScroll = Math.max(0, this.sizeDropdownScroll - 1);
               }

               if (var1 < 0) {
                  this.sizeDropdownScroll = Math.min(var6, this.sizeDropdownScroll + 1);
               }

               return;
            }

            int var2 = Math.max(1, (this.listH - 4) / 24);
            int var3 = this.showAllFromGame ? this.filteredGameMbs.size() : this.filteredPresets.size();
            int var4 = Math.max(0, var3 - var2);
            if (var1 > 0) {
               this.scrollOffset = Math.max(0, this.scrollOffset - 3);
            }

            if (var1 < 0) {
               this.scrollOffset = Math.min(var4, this.scrollOffset + 3);
            }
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
      int right=listX+listW+16;
      field_146289_q.func_78276_b("§lGTNH 2.9   /   Мультиблоки",listX,panelY+11,DarkPurpleStyle.TEXT_PRIMARY);
      int count=showAllFromGame?filteredGameMbs.size():filteredPresets.size();
      String found="Знайдено  "+count;
      field_146289_q.func_78276_b(found,panelX+panelW-12-field_146289_q.func_78256_a(found),panelY+11,DarkPurpleStyle.TEXT_MUTED);
      Gui.func_73734_a(listX,panelY+24,panelX+panelW-12,panelY+25,DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(right-8,panelY+32,right-7,panelY+329,DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(listX,panelY+337,panelX+panelW-12,panelY+338,DarkPurpleStyle.BORDER_MUTED);
      section("Конструкція",right,panelY+111);
      section("Вхід та вихід",right,panelY+178);
      section("Обслуговування й корпус",right,panelY+244);
      if (this.tfSearch != null) {
         this.tfSearch.func_146194_f();
         if(searchText.isEmpty() && !tfSearch.func_146206_l())field_146289_q.func_78276_b("Пошук за назвою, модом або ID",listX+5,panelY+55,DarkPurpleStyle.TEXT_MUTED);
      }

      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      int var4 = Math.max(1, (this.listH - 4) / 24);
      if(count==0)field_146289_q.func_78276_b("Нічого не знайдено",listX+8,listY+10,DarkPurpleStyle.TEXT_MUTED);
      if(count>var4){
         int thumb=Math.max(12,listH*var4/count);
         int y=listY+(listH-thumb)*scrollOffset/(count-var4);
         Gui.func_73734_a(listX+listW-2,y,listX+listW,y+thumb,DarkPurpleStyle.ACCENT_GLOW);
      }
      if (this.showAllFromGame) {
         for (int var5 = 0; var5 < var4; var5++) {
            int var6 = this.scrollOffset + var5;
            if (var6 >= this.filteredGameMbs.size()) {
               break;
            }

            GtnhMultiblockCatalog.DiscoveredMultiblock var7 = this.filteredGameMbs.get(var6);
            int var8 = this.listY + 2 + var5 * 24;
            boolean var9 = var7 == this.selectedGameMb;
            if (var9) {
               Gui.func_73734_a(this.listX + 2, var8, this.listX + this.listW - 2, var8 + 24 - 1, DarkPurpleStyle.CARD_HOVER);
            }

            RenderHelper.func_74520_c();

            try {
               ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var7.iconStack, this.listX + 4, var8 + 3);
            } catch (Throwable var14) {
            }

            RenderHelper.func_74518_a();
            GL11.glDisable(2896);
            this.field_146289_q.func_78276_b(field_146289_q.func_78269_a(var7.displayName,listW-32), this.listX + 24, var8 + 3, -1906448);
            this.field_146289_q.func_78276_b("§7[" + var7.sourceTag + "] mID:" + var7.mId, this.listX + 24, var8 + 13, -7035976);
         }
      } else {
         for (int var15 = 0; var15 < var4; var15++) {
            int var17 = this.scrollOffset + var15;
            if (var17 >= this.filteredPresets.size()) {
               break;
            }

            GtnhPresets.PresetType var19 = this.filteredPresets.get(var17);
            int var23 = this.listY + 2 + var15 * 24;
            boolean var26 = var19 == this.cfg.type;
            if (var26) {
               Gui.func_73734_a(this.listX + 2, var23, this.listX + this.listW - 2, var23 + 24 - 1, DarkPurpleStyle.CARD_HOVER);
            }

            this.field_146289_q.func_78276_b((var26 ? "§e▶ " : "§7  ") + this.trim(var19.title, 28), this.listX + 4, var23 + 3, -1906448);
            this.field_146289_q.func_78276_b("§7" + this.trim(var19.subtitle, 32), this.listX + 10, var23 + 13, -7035976);
         }
      }

      int var16 = this.listX + this.listW + 16;
      int var18 = this.panelY + 32;
      if (this.previewPreset != null && !this.previewPreset.missingSlots.isEmpty()) {
         this.field_146289_q
            .func_78276_b(this.field_146289_q.func_78269_a("Не знайдено позицій · " + this.previewPreset.missingSlots, 316), var16 + 6, var18 + 60, -1726149);
      }

      if (this.previewPreset != null) {
         int var20 = this.panelX + this.panelW - 12 - var16;
         Gui.func_73734_a(var16, var18, var16 + var20, var18 + 72, DarkPurpleStyle.CARD_BG);
         Gui.func_73734_a(var16, var18, var16 + var20, var18 + 1, DarkPurpleStyle.BORDER_PURPLE);
         this.field_146289_q.func_78276_b("§l" + this.trim(this.previewPreset.name, 30), var16 + 8, var18 + 8, -1906448);
         this.field_146289_q
            .func_78276_b(
               "Розміри: §e"
                  + this.previewPreset.width
                  + "x"
                  + this.previewPreset.height
                  + "x"
                  + this.previewPreset.length
                  + " §7| Блоків: §a"
                  + this.previewPreset.blockCount,
               var16 + 8,
               var18 + 22,
               -7035976
            );
         if (this.showAllFromGame && this.selectedGameMb != null) {
            this.field_146289_q
               .func_78276_b("Мод · " + this.selectedGameMb.sourceTag + "   /  ID " + this.selectedGameMb.mId, var16 + 8, var18 + 34, -7035976);
            this.field_146289_q
               .func_78276_b("StructureLib · " + this.trim(StructureLibCapture.lastMethodUsed, 35), var16 + 8, var18 + 46, DarkPurpleStyle.ACCENT_GLOW);
         } else {
            this.field_146289_q.func_78276_b("Ручний шаблон   /   " + this.trim(this.cfg.type.title, 29), var16 + 8, var18 + 42, -7035976);
         }
      } else {
         this.field_146289_q.func_78276_b("Немає геометрії для цього контролера", var16 + 6, var18 + 10, -1726149);
         this.field_146289_q.func_78276_b("Обери інший розмір або контролер", var16 + 6, var18 + 26, -1906448);
         if (StructureLibCapture.lastError != null) {
            this.field_146289_q.func_78276_b(this.field_146289_q.func_78269_a(StructureLibCapture.lastError, 300), var16 + 6, var18 + 43, -7035976);
         }
      }

      super.func_73863_a(var1, var2, var3);
      if (this.sizeDropdownOpen && !this.showBetaWarning) {
         int var21 = this.activeCaps != null && this.activeCaps.maxTier > 1 ? this.activeCaps.maxTier : 1;
         Gui.func_73734_a(this.ddX, this.ddY, this.ddX + this.ddW, this.ddY + this.ddH, -266923484);
         Gui.func_73734_a(this.ddX, this.ddY, this.ddX + this.ddW, this.ddY + 1, DarkPurpleStyle.BORDER_PURPLE);
         Gui.func_73734_a(this.ddX, this.ddY + this.ddH - 1, this.ddX + this.ddW, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);
         Gui.func_73734_a(this.ddX, this.ddY, this.ddX + 1, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);
         Gui.func_73734_a(this.ddX + this.ddW - 1, this.ddY, this.ddX + this.ddW, this.ddY + this.ddH, DarkPurpleStyle.BORDER_PURPLE);

         for (int var24 = 0; var24 < this.ddVisible; var24++) {
            int var27 = this.sizeDropdownScroll + var24 + 1;
            if (var27 > var21) {
               break;
            }

            int var10 = this.ddY + 1 + var24 * 15;
            boolean var11 = var1 >= this.ddX && var1 <= this.ddX + this.ddW && var2 >= var10 && var2 < var10 + 15;
            boolean var12 = var27 == this.cfg.sizeParam;
            if (var11) {
               Gui.func_73734_a(this.ddX + 1, var10, this.ddX + this.ddW - 1, var10 + 15, -865192520);
            } else if (var12) {
               Gui.func_73734_a(this.ddX + 1, var10, this.ddX + this.ddW - 1, var10 + 15, 1716135290);
            }

            String var13 = (var12 ? "§e▶ Тір/Розмір: " : "§f  Тір/Розмір: ") + var27;
            this.field_146289_q.func_78276_b(var13, this.ddX + 6, var10 + 4, -1906448);
         }
      }

      if (this.showBetaWarning) {
         Gui.func_73734_a(0, 0, this.logicalW, this.logicalH, -871692270);
         int var22 = Math.min(this.logicalW - 24, 380);
         short var25 = 152;
         int var28 = (this.logicalW - var22) / 2;
         int var29 = (this.logicalH - var25) / 2;
         DarkPurpleStyle.drawOrnatePanel(var28, var29, var22, var25);
         Gui.func_73734_a(var28 + 2, var29 + 2, var28 + var22 - 2, var29 + 4, -22016);
         this.func_73732_a(this.field_146289_q, "§6§l⚠ УВАГА: ПРЕСЕТИ GT (BETA)", var28 + var22 / 2, var29 + 18, -13244);
         this.func_73732_a(this.field_146289_q, "§f§lЦей розділ перебуває у BETA-тестуванні.", var28 + var22 / 2, var29 + 40, -1);
         this.func_73732_a(this.field_146289_q, "§e§lМожливі неточності у структурі мультиблоків,", var28 + var22 / 2, var29 + 58, -8056);
         this.func_73732_a(this.field_146289_q, "§e§lпідборі блоків, котушок, люків або розмірів.", var28 + var22 / 2, var29 + 72, -8056);
         this.func_73732_a(this.field_146289_q, "§f§lЗавжди перевіряйте голограму перед будівництвом!", var28 + var22 / 2, var29 + 92, -1);
         if (this.btnBetaAccept != null) {
            this.btnBetaAccept.field_146128_h = var28 + var22 / 2 - 70;
            this.btnBetaAccept.field_146129_i = var29 + var25 - 36;
            this.btnBetaAccept.func_146112_a(this.field_146297_k, var1, var2);
         }
      }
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
}

