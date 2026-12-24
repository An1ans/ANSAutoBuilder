package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.GtnhMultiblockCatalog;
import com.ans.autobuilder.client.editor.GtnhPresets;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.editor.StructureLibCapture;
import com.ans.autobuilder.config.ModConfig;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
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
   private static final int ROW_H = 22;
   private static final int BTN_MOD = 1;
   private static final int BTN_BETA_ACCEPT = 2;
   private static final int BTN_SIZE_DOWN = 3;
   private static final int BTN_SIZE_UP = 4;
   private static final int BTN_PAGE = 5;
   private static final int BTN_NONE_ALL = 6;
   private static final int BTN_RESET_ALL = 7;
   private static final int BTN_HOLOGRAM = 8;
   private static final int BTN_TO_EDITOR = 9;
   private static final int BTN_SAVE = 10;
   private static final int BTN_BACK = 11;
   private static final int BTN_PICK = 100;
   private static final int BTN_CLEAR = 200;

   // Slot order is shared by the labels, titles, filters and get/setSlot below.
   private static final String[] LABELS = {
      "Котушки", "Енергія", "Вх. шина", "Вих. шина", "Вх. люк", "Вих. люк", "Тех. люк", "Вихлоп", "Скло", "Каталіз.",
      "Data", "Rack", "Ротор", "Конденс.", "Труби", "Мотор", "Маніп.", "Поршень", "Есенція", "Корпус"
   };
   private static final String[] TITLES = {
      "Котушки (усі тіри GTNH)", "Енерговходи (2A / Multi-Amp / Лазер / Динамо)", "Вхідні шини предметів", "Вихідні шини предметів",
      "Вхідні люки рідин", "Вихідні люки рідин", "Тех. люк (Maintenance / Drone / Auto)", "Вихлопні люки (Muffler)",
      "Спец. скло (Borosilicate / Reinforced / Optical)", "Каталізатор", "Data / Доступ", "Параметр / Rack", "Ротор / Турбіна",
      "Конденсатор / LSC / TFFT", "Трубний корпус", "Мотор / Component", "Маніпулятор / Щит", "Поршень / Захисний блок",
      "Есенція / Алхімія", "Корпус / Обшивка"
   };
   private static final GuiRegistryBlockPicker.FilterMode[] FILTERS = {
      GuiRegistryBlockPicker.FilterMode.COILS, GuiRegistryBlockPicker.FilterMode.ENERGY, GuiRegistryBlockPicker.FilterMode.INPUT_BUS,
      GuiRegistryBlockPicker.FilterMode.OUTPUT_BUS, GuiRegistryBlockPicker.FilterMode.INPUT_HATCH, GuiRegistryBlockPicker.FilterMode.OUTPUT_HATCH,
      GuiRegistryBlockPicker.FilterMode.MAINT, GuiRegistryBlockPicker.FilterMode.MUFFLER, GuiRegistryBlockPicker.FilterMode.GLASS,
      GuiRegistryBlockPicker.FilterMode.CATALYST, GuiRegistryBlockPicker.FilterMode.DATA_ACCESS, GuiRegistryBlockPicker.FilterMode.PARAM_HATCH,
      GuiRegistryBlockPicker.FilterMode.ROTOR, GuiRegistryBlockPicker.FilterMode.CAPACITOR, GuiRegistryBlockPicker.FilterMode.PIPE_CASING,
      GuiRegistryBlockPicker.FilterMode.UNIT_CASING, GuiRegistryBlockPicker.FilterMode.MANIPULATOR, GuiRegistryBlockPicker.FilterMode.PISTON,
      GuiRegistryBlockPicker.FilterMode.ESSENTIA, GuiRegistryBlockPicker.FilterMode.CASING
   };

   private final GuiScreen parentScreen;
   private final List<GtnhMultiblockCatalog.DiscoveredMultiblock> allMbs;
   private final List<GtnhMultiblockCatalog.DiscoveredMultiblock> filtered = new ArrayList<>();
   private final List<String> mods = new ArrayList<>();
   private int modIdx = 0; // 0 = all mods
   private GtnhMultiblockCatalog.DiscoveredMultiblock selected;
   private GtnhMultiblockCatalog.MultiblockCaps caps = new GtnhMultiblockCatalog.MultiblockCaps();
   private GtnhPresets.PresetConfig cfg = new GtnhPresets.PresetConfig();
   private GtnhPresets.BuiltPreset preview;
   private GuiTextField tfSearch;
   private String searchText = "";
   private int scrollOffset = 0;
   private int slotPage = 0;
   private boolean showBetaWarning;
   private boolean confirmHologram = false;
   private boolean buttonsDirty = false;
   private GuiButton btnBetaAccept;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int rightX;
   private int rightW;

   public GuiGtnhPresets(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
      this.showBetaWarning = !ModConfig.gtPresetsBetaAccepted;
      this.allMbs = GtnhMultiblockCatalog.getAllMultiblocks();
      TreeSet<String> tags = new TreeSet<>();

      for (GtnhMultiblockCatalog.DiscoveredMultiblock mb : this.allMbs) {
         tags.add(mb.sourceTag);
      }

      this.mods.addAll(tags);
      if (!this.allMbs.isEmpty()) {
         this.selected = this.allMbs.get(0);
      }

      this.rebuildPreview();
   }

   @Override
   public void initGui() {
      this.panelW = Math.min(this.width - 8, 560);
      this.panelH = Math.min(this.height - 8, 340);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.listX = this.panelX + 8;
      this.listW = Math.max(120, Math.min(210, this.panelW * 36 / 100));
      this.listY = this.panelY + 58;
      this.listH = this.panelH - 86;
      this.rightX = this.listX + this.listW + 8;
      this.rightW = this.panelX + this.panelW - 8 - this.rightX;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.listX, this.panelY + 22, this.listW, 15);
      this.tfSearch.setMaxStringLength(48);
      this.tfSearch.setText(this.searchText);
      this.rebuildFiltered();
      this.rebuildButtons();
   }

   private void rebuildFiltered() {
      String[] words = this.searchText.trim().toLowerCase(java.util.Locale.ROOT).split("\\s+");
      String mod = this.modIdx == 0 ? null : this.mods.get(this.modIdx - 1);
      this.filtered.clear();

      for (GtnhMultiblockCatalog.DiscoveredMultiblock mb : this.allMbs) {
         if (mod == null || mod.equals(mb.sourceTag)) {
            String text = (mb.displayName + " " + mb.sourceTag + " " + mb.className + " " + mb.mId).toLowerCase(java.util.Locale.ROOT);
            boolean match = true;

            for (String word : words) {
               match &= text.contains(word);
            }

            if (match) {
               this.filtered.add(mb);
            }
         }
      }

      this.scroll(0);
   }

   private int visibleRows() {
      return Math.max(1, (this.listH - 4) / ROW_H);
   }

   private void scroll(int delta) {
      this.scrollOffset = Math.max(0, Math.min(this.filtered.size() - this.visibleRows(), this.scrollOffset + delta));
   }

   private int maxSize() {
      return Math.max(1, this.caps.maxTier);
   }

   private void rebuildPreview() {
      this.preview = null;
      this.confirmHologram = false;
      if (this.selected != null) {
         this.caps = GtnhMultiblockCatalog.detectCaps(this.selected);
         this.cfg.sizeParam = Math.max(1, Math.min(this.maxSize(), this.cfg.sizeParam));
         this.preview = GtnhMultiblockCatalog.buildGenericWithController(this.selected, this.cfg);
         if (GtnhMultiblockCatalog.hasCoils(this.preview)) {
            this.caps.hasCoils = true;
         }
      }
   }

   /** Slots this controller can use; a slot with an explicit choice stays visible so it can be undone. */
   private List<Integer> usableSlots() {
      GtnhMultiblockCatalog.MultiblockCaps c = this.caps;
      boolean[] has = {
         c.hasCoils, c.hasEnergy, c.hasInputBus, c.hasOutputBus, c.hasInputHatch, c.hasOutputHatch, c.hasMaint, c.hasMuffler, c.hasGlass,
         c.hasCatalyst, c.hasData, c.hasParam, c.hasRotor, c.hasCapacitor, c.hasPipeCasing, c.hasUnitCasing, c.hasManipulator, c.hasPiston,
         c.hasEssentia, c.hasCasing
      };
      List<Integer> slots = new ArrayList<>();

      for (int slot = 0; this.selected != null && slot < has.length; slot++) {
         if (has[slot] || this.getSlot(slot) != null) {
            slots.add(slot);
         }
      }

      return slots;
   }

   private GuiButton button(int id, int x, int y, int width, String title, boolean primary) {
      DarkPurpleStyle.StyledButton button = new DarkPurpleStyle.StyledButton(id, x, y, width, 17, title, primary);
      this.buttonList.add(button);
      return button;
   }

   private void rebuildButtons() {
      this.buttonList.clear();
      this.button(BTN_MOD, this.listX, this.panelY + 39, this.listW, "Мод: " + (this.modIdx == 0 ? "усі" : this.mods.get(this.modIdx - 1)), false);

      int sizeY = this.panelY + 66;
      if (this.selected != null && this.maxSize() > 1) {
         this.button(BTN_SIZE_DOWN, this.rightX, sizeY, 20, "-", false).enabled = this.cfg.sizeParam > 1;
         this.button(BTN_SIZE_UP, this.rightX + this.rightW - 20, sizeY, 20, "+", false).enabled = this.cfg.sizeParam < this.maxSize();
      }

      int actionsY = this.panelY + this.panelH - 25;
      int utilY = actionsY - 20;
      int slotY = sizeY + 20;
      int rows = Math.max(1, (utilY - slotY - 2) / 18);
      List<Integer> slots = this.usableSlots();
      int pages = Math.max(1, (slots.size() + rows * 2 - 1) / (rows * 2));
      this.slotPage %= pages;
      int colW = (this.rightW - 4) / 2;

      for (int index = 0; index < rows * 2 && this.slotPage * rows * 2 + index < slots.size(); index++) {
         int slot = slots.get(this.slotPage * rows * 2 + index);
         int x = this.rightX + (index % 2) * (colW + 4);
         int y = slotY + (index / 2) * 18;
         GuiRegistryBlockPicker.PickResult pick = this.getSlot(slot);
         String value = pick == GtnhPresets.SKIP_SLOT ? "§cнемає" : (pick == null ? "§7авто" : "§e" + pick.displayName);
         this.button(BTN_PICK + slot, x, y, colW - 17, LABELS[slot] + ": " + value, false);
         this.button(BTN_CLEAR + slot, x + colW - 16, y, 16, pick == GtnhPresets.SKIP_SLOT ? "§a↺" : "§c×", false);
      }

      int third = (this.rightW - 8) / 3;
      if (pages > 1) {
         this.button(BTN_PAGE, this.rightX, utilY, third, "Ще " + (this.slotPage + 1) + "/" + pages + " >", false);
      }

      this.button(BTN_NONE_ALL, this.rightX + third + 4, utilY, third, "Без усього", false);
      this.button(BTN_RESET_ALL, this.rightX + 2 * (third + 4), utilY, third, "Скинути", false);
      this.button(BTN_BACK, this.listX, actionsY, this.listW, "Назад", false);
      boolean ready = this.preview != null && this.preview.blockCount > 0;
      this.button(BTN_HOLOGRAM, this.rightX, actionsY, third, this.confirmHologram ? "§cСтерти?" : "Голограма", true).enabled = ready;
      this.button(BTN_TO_EDITOR, this.rightX + third + 4, actionsY, third, "У редактор", false).enabled = ready;
      this.button(BTN_SAVE, this.rightX + 2 * (third + 4), actionsY, third, "Зберегти", false).enabled = ready;
      this.btnBetaAccept = new DarkPurpleStyle.StyledButton(BTN_BETA_ACCEPT, this.width / 2 - 60, this.height / 2 + 36, 120, 20, "§lПрийняти", true);
   }

   private GuiRegistryBlockPicker.PickResult getSlot(int slot) {
      switch (slot) {
         case 0: return this.cfg.customCoil;
         case 1: return this.cfg.customEnergy;
         case 2: return this.cfg.customInputBus;
         case 3: return this.cfg.customOutputBus;
         case 4: return this.cfg.customInputHatch;
         case 5: return this.cfg.customOutputHatch;
         case 6: return this.cfg.customMaint;
         case 7: return this.cfg.customMuffler;
         case 8: return this.cfg.customGlass;
         case 9: return this.cfg.customCatalyst;
         case 10: return this.cfg.customData;
         case 11: return this.cfg.customParam;
         case 12: return this.cfg.customRotor;
         case 13: return this.cfg.customCapacitor;
         case 14: return this.cfg.customPipeCasing;
         case 15: return this.cfg.customUnitCasing;
         case 16: return this.cfg.customManipulator;
         case 17: return this.cfg.customPiston;
         case 18: return this.cfg.customEssentia;
         default: return this.cfg.customCasing;
      }
   }

   private void setSlot(int slot, GuiRegistryBlockPicker.PickResult pick) {
      switch (slot) {
         case 0: this.cfg.customCoil = pick; break;
         case 1: this.cfg.customEnergy = pick; break;
         case 2: this.cfg.customInputBus = pick; break;
         case 3: this.cfg.customOutputBus = pick; break;
         case 4: this.cfg.customInputHatch = pick; break;
         case 5: this.cfg.customOutputHatch = pick; break;
         case 6: this.cfg.customMaint = pick; break;
         case 7: this.cfg.customMuffler = pick; break;
         case 8: this.cfg.customGlass = pick; break;
         case 9: this.cfg.customCatalyst = pick; break;
         case 10: this.cfg.customData = pick; break;
         case 11: this.cfg.customParam = pick; break;
         case 12: this.cfg.customRotor = pick; break;
         case 13: this.cfg.customCapacitor = pick; break;
         case 14: this.cfg.customPipeCasing = pick; break;
         case 15: this.cfg.customUnitCasing = pick; break;
         case 16: this.cfg.customManipulator = pick; break;
         case 17: this.cfg.customPiston = pick; break;
         case 18: this.cfg.customEssentia = pick; break;
         default: this.cfg.customCasing = pick;
      }
   }

   private void acceptBeta() {
      ModConfig.saveGtPresetsBetaAccepted(true);
      this.showBetaWarning = false;
   }

   @Override
   protected void actionPerformed(GuiButton guiButton) {
      if (this.showBetaWarning) {
         return;
      }

      int id = guiButton.id;
      if (id != BTN_HOLOGRAM) {
         this.confirmHologram = false;
      }

      if (id >= BTN_CLEAR) {
         int slot = id - BTN_CLEAR;
         this.setSlot(slot, this.getSlot(slot) == GtnhPresets.SKIP_SLOT ? null : GtnhPresets.SKIP_SLOT);
         this.rebuildPreview();
      } else if (id >= BTN_PICK) {
         final int slot = id - BTN_PICK;
         this.mc.displayGuiScreen(new GuiRegistryBlockPicker(this, TITLES[slot], FILTERS[slot], "", new GuiRegistryBlockPicker.Callback() {
            @Override
            public void onPicked(GuiRegistryBlockPicker.PickResult pick) {
               GuiGtnhPresets.this.setSlot(slot, pick);
               GuiGtnhPresets.this.rebuildPreview();
            }
         }));
         return;
      } else {
         switch (id) {
            case BTN_MOD:
               this.modIdx = (this.modIdx + 1) % (this.mods.size() + 1);
               this.scrollOffset = 0;
               this.rebuildFiltered();
               break;
            case BTN_SIZE_DOWN:
               this.cfg.sizeParam--;
               this.rebuildPreview();
               break;
            case BTN_SIZE_UP:
               this.cfg.sizeParam++;
               this.rebuildPreview();
               break;
            case BTN_PAGE:
               this.slotPage++;
               break;
            case BTN_NONE_ALL:
               for (int slot = 0; slot < LABELS.length; slot++) {
                  this.setSlot(slot, GtnhPresets.SKIP_SLOT);
               }

               this.rebuildPreview();
               break;
            case BTN_RESET_ALL:
               this.cfg = new GtnhPresets.PresetConfig();
               this.rebuildPreview();
               break;
            case BTN_HOLOGRAM:
               // Loading a hologram clears the editor scene and its history, so ask with a second click.
               boolean hasScene = !SchematicEditorState.sceneItems.isEmpty() || SchematicEditorState.canUndo() || SchematicEditorState.canRedo();
               if (hasScene && !this.confirmHologram) {
                  this.confirmHologram = true;
                  this.say("§cСцену редактора та історію скасування буде стерто. Натисни ще раз, щоб підтвердити, або обери «У редактор».");
                  break;
               }

               GtnhPresets.loadAsActiveHologram(this.preview, this.playerX(), this.playerY(), this.playerZ());
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.invalidate();
               this.say("§aЗавантажено: §e" + this.preview.name + " §7(" + this.preview.blockCount + " блоків)");
               this.mc.displayGuiScreen(null);
               return;
            case BTN_TO_EDITOR:
               GtnhPresets.addToEditorScene(this.preview, this.playerX(), this.playerY(), this.playerZ());
               this.say("§aДодано в Редактор: §e" + this.preview.name);
               this.mc.displayGuiScreen(new GuiSchematicEditor(this.parentScreen));
               return;
            case BTN_SAVE:
               this.save();
               break;
            case BTN_BACK:
               this.mc.displayGuiScreen(this.parentScreen);
               return;
         }
      }

      // Not rebuilt here: vanilla mouseClicked is still iterating buttonList and could press a shifted button too.
      this.buttonsDirty = true;
   }

   private int playerX() {
      return (int)Math.floor(this.mc.thePlayer.posX) + 1;
   }

   private int playerY() {
      return (int)Math.floor(this.mc.thePlayer.posY);
   }

   private int playerZ() {
      return (int)Math.floor(this.mc.thePlayer.posZ) + 1;
   }

   private void save() {
      File dir = ConfigurationHandler.schematicDirectory;
      if (dir == null) {
         dir = new File(this.mc.mcDataDir, "schematics");
      }

      dir.mkdirs();
      File file = GtnhPresets.freeFile(dir, this.preview.name.replaceAll("[^a-zA-Z0-9._-]", "_"));
      this.say(GtnhPresets.savePresetToFile(this.preview, file) ? "§aЗбережено: §e" + file.getName() : "§cПомилка збереження.");
   }

   private void say(String text) {
      if (this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("§d[Мультиблоки GTNH]§f " + text));
      }
   }

   @Override
   protected void keyTyped(char character, int key) {
      if (key == 1) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (!this.showBetaWarning && this.tfSearch.textboxKeyTyped(character, key)) {
         this.searchText = this.tfSearch.getText();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      }
   }

   @Override
   protected void mouseClicked(int x, int y, int mouseButton) {
      if (this.showBetaWarning) {
         if (mouseButton == 0 && this.btnBetaAccept.mousePressed(this.mc, x, y)) {
            this.btnBetaAccept.func_146113_a(this.mc.getSoundHandler());
            this.acceptBeta();
         }

         return;
      }

      super.mouseClicked(x, y, mouseButton);
      // A button may have switched screens.
      if (this.mc.currentScreen != this) {
         return;
      }

      if (this.buttonsDirty) {
         this.buttonsDirty = false;
         this.rebuildButtons();
      }

      this.tfSearch.mouseClicked(x, y, mouseButton);
      if (mouseButton == 0 && x >= this.listX && x < this.listX + this.listW && y >= this.listY + 2 && y < this.listY + 2 + this.visibleRows() * ROW_H) {
         int index = this.scrollOffset + (y - this.listY - 2) / ROW_H;
         if (index < this.filtered.size()) {
            this.selected = this.filtered.get(index);
            this.cfg = new GtnhPresets.PresetConfig();
            this.slotPage = 0;
            this.rebuildPreview();
            this.rebuildButtons();
         }
      }
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0 && !this.showBetaWarning) {
         this.scroll(wheel > 0 ? -3 : 3);
      }
   }

   private void text(String text, int x, int y, int width, int color) {
      if (this.fontRendererObj.getStringWidth(text) > width) {
         text = this.fontRendererObj.trimStringToWidth(text, width - 8) + "…";
      }

      this.fontRendererObj.drawString(text, x, y, color);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.text("§lGTNH / Мультиблоки", this.listX, this.panelY + 9, this.listW, DarkPurpleStyle.TEXT_PRIMARY);
      this.text("Знайдено: " + this.filtered.size() + " з " + this.allMbs.size(), this.rightX, this.panelY + 9, this.rightW, DarkPurpleStyle.TEXT_MUTED);
      this.drawList();

      if (this.preview != null) {
         this.text("§l" + this.preview.name, this.rightX, this.panelY + 23, this.rightW, DarkPurpleStyle.TEXT_PRIMARY);
         this.text(
            "§e" + this.preview.width + "x" + this.preview.height + "x" + this.preview.length + " §7| блоків: §a" + this.preview.blockCount
               + " §7| " + this.selected.sourceTag + " ID " + this.selected.mId,
            this.rightX, this.panelY + 34, this.rightW, DarkPurpleStyle.TEXT_MUTED
         );
         if (!this.preview.missingSlots.isEmpty()) {
            this.text("Не знайдено позицій: " + this.preview.missingSlots, this.rightX, this.panelY + 45, this.rightW, -1726149);
         }
      } else {
         this.text("Немає геометрії для цього контролера", this.rightX, this.panelY + 23, this.rightW, -1726149);
         this.text("Обери інший розмір або контролер", this.rightX, this.panelY + 34, this.rightW, DarkPurpleStyle.TEXT_PRIMARY);
         if (StructureLibCapture.lastError != null) {
            this.text(StructureLibCapture.lastError, this.rightX, this.panelY + 45, this.rightW, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      if (this.selected != null) {
         String size = this.maxSize() > 1 ? "Тір / розмір: §e" + this.cfg.sizeParam + "§7 з " + this.maxSize() : "§7Розмір фіксований";
         this.drawCenteredString(this.fontRendererObj, size, this.rightX + this.rightW / 2, this.panelY + 71, DarkPurpleStyle.TEXT_PRIMARY);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.showBetaWarning) {
         this.drawBetaWarning(mouseX, mouseY);
      } else {
         this.drawSlotTooltip(mouseX, mouseY);
      }
   }

   private void drawList() {
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      int rows = this.visibleRows();
      int count = this.filtered.size();
      if (count == 0) {
         this.text("Нічого не знайдено", this.listX + 6, this.listY + 8, this.listW - 8, DarkPurpleStyle.TEXT_MUTED);
      } else if (count > rows) {
         int thumb = Math.max(12, this.listH * rows / count);
         int y = this.listY + (this.listH - thumb) * this.scrollOffset / (count - rows);
         Gui.drawRect(this.listX + this.listW - 2, y, this.listX + this.listW, y + thumb, DarkPurpleStyle.ACCENT_GLOW);
      }

      for (int row = 0; row < rows && this.scrollOffset + row < count; row++) {
         GtnhMultiblockCatalog.DiscoveredMultiblock mb = this.filtered.get(this.scrollOffset + row);
         int y = this.listY + 2 + row * ROW_H;
         if (mb == this.selected) {
            Gui.drawRect(this.listX + 1, y, this.listX + this.listW - 3, y + ROW_H - 1, DarkPurpleStyle.CARD_HOVER);
         }

         RenderHelper.enableGUIStandardItemLighting();

         try {
            ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), mb.iconStack, this.listX + 3, y + 2);
         } catch (Throwable throwable) {
            // A broken third-party item renderer must not take the screen down.
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(GL11.GL_LIGHTING);
         this.text(mb.displayName, this.listX + 22, y + 2, this.listW - 27, -1906448);
         this.text(mb.sourceTag, this.listX + 22, y + 12, this.listW - 27, -7035976);
      }
   }

   private void drawSlotTooltip(int mouseX, int mouseY) {
      for (Object value : this.buttonList) {
         GuiButton button = (GuiButton)value;
         if (button.id >= BTN_PICK && button.id < BTN_CLEAR && mouseX >= button.xPosition && mouseX < button.xPosition + button.width
            && mouseY >= button.yPosition && mouseY < button.yPosition + button.height
            && this.fontRendererObj.getStringWidth(button.displayString) > button.width - 4) {
            this.drawHoveringText(Collections.singletonList(button.displayString), mouseX, mouseY, this.fontRendererObj);
            GL11.glDisable(GL11.GL_LIGHTING);
            return;
         }
      }
   }

   private void drawBetaWarning(int mouseX, int mouseY) {
      Gui.drawRect(0, 0, this.width, this.height, -871692270);
      int w = Math.min(this.width - 16, 340);
      int x = (this.width - w) / 2;
      int y = this.height / 2 - 66;
      DarkPurpleStyle.drawOrnatePanel(x, y, w, 132);
      this.drawCenteredString(this.fontRendererObj, "§6§l⚠ УВАГА: ПРЕСЕТИ GT (BETA)", this.width / 2, y + 16, -13244);
      this.drawCenteredString(this.fontRendererObj, "§fЦей розділ перебуває у BETA-тестуванні.", this.width / 2, y + 36, -1);
      this.drawCenteredString(this.fontRendererObj, "§eМожливі неточності у блоках та розмірах.", this.width / 2, y + 52, -8056);
      this.drawCenteredString(this.fontRendererObj, "§fПеревіряйте голограму перед будівництвом!", this.width / 2, y + 70, -1);
      this.btnBetaAccept.drawButton(this.mc, mouseX, mouseY);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
