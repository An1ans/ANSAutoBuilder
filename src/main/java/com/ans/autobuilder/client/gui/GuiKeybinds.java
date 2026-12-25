package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.KeybindHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiKeybinds extends GuiScreen {
   private static final int ROW_H = 24;
   private static final int BTN_RESET_ALL = 1;
   private static final int BTN_BACK = 2;
   private final GuiScreen parentScreen;
   private GuiTextField tfSearch;
   private String searchText = "";
   private int scrollOffset = 0;
   private KeyBinding waitingForKey = null;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private final List<KeyBinding> filtered = new ArrayList<>();

   public GuiKeybinds(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 24, 520);
      this.panelH = Math.min(this.height - 24, 310);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 16, this.panelY + 34, this.panelW - 32, 18);
      this.tfSearch.setMaxStringLength(48);
      this.tfSearch.setText(this.searchText);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 58;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 102;
      this.visibleRows = Math.max(3, (this.listH - 4) / 24);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 30, 150, 20, "Скинути всі", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 136, this.panelY + this.panelH - 30, 120, 20, "Назад", true));
      this.rebuildFiltered();
   }

   private List<KeyBinding> combinedKeys() {
      ArrayList arrayList = new ArrayList<>(KeybindHandler.ALL_KEYS);

      for (KeyBinding keyBinding : new KeyBinding[]{
         ClientProxy.keyOpenStudio, ClientProxy.keyOpenAi, ClientProxy.keyOpenReplace, ClientProxy.keyToggleOverlay, ClientProxy.keyQuickPush
      }) {
         if (keyBinding != null && !arrayList.contains(keyBinding)) {
            arrayList.add(keyBinding);
         }
      }

      return arrayList;
   }

   private String titleFor(KeyBinding keyBinding) {
      String text = keyBinding.getKeyDescription();
      if ("key.ans_ai_studio.open".equals(text)) {
         return "Studio: редактор";
      } else if ("key.ans_ai_studio.open_ai".equals(text)) {
         return "Studio: AI чат";
      } else if ("key.ans_ai_studio.open_replace".equals(text)) {
         return "Studio: пресети";
      } else if ("key.ans_ai_studio.toggle_overlay".equals(text)) {
         return "Studio: оверлей";
      } else {
         return "key.ans_ai_studio.quick_push".equals(text) ? "Studio: передати в Schematica" : text;
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String text = this.searchText == null ? "" : this.searchText.trim().toLowerCase();

      for (KeyBinding keyBinding : this.combinedKeys()) {
         String text2 = this.titleFor(keyBinding).toLowerCase(Locale.ROOT);
         String text3 = this.getKeyName(keyBinding.getKeyCode()).toLowerCase();
         if (text.isEmpty() || text2.contains(text) || text3.contains(text)) {
            this.filtered.add(keyBinding);
         }
      }

      int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
      if (this.scrollOffset > max2) {
         this.scrollOffset = max2;
      }
   }

   private String getKeyName(int value) {
      if (value != 0 && value != 0) {
         try {
            String text = Keyboard.getKeyName(value);
            return text != null ? text : "KEY_" + value;
         } catch (Throwable throwable) {
            return "KEY_" + value;
         }
      } else {
         return "Немає";
      }
   }

   private String findConflict(KeyBinding keyBinding) {
      int keyCode = keyBinding.getKeyCode();
      if (keyCode != 0 && keyCode != 0) {
         if (this.mc != null && this.mc.gameSettings != null && this.mc.gameSettings.keyBindings != null) {
            KeyBinding[] keyBindingArray = this.mc.gameSettings.keyBindings;

            for (int index = 0; index < keyBindingArray.length; index++) {
               KeyBinding keyBinding2 = keyBindingArray[index];
               if (keyBinding2 != keyBinding && keyBinding2.getKeyCode() == keyCode) {
                  return keyBinding2.getKeyDescription();
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 2) {
         this.waitingForKey = null;
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         this.waitingForKey = null;

         for (KeyBinding keyBinding : this.combinedKeys()) {
            keyBinding.setKeyCode(keyBinding.getKeyCodeDefault());
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         this.mc.gameSettings.saveOptions();
         this.rebuildFiltered();
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.waitingForKey != null) {
         if (value == 1) {
            this.waitingForKey.setKeyCode(0);
         } else {
            this.waitingForKey.setKeyCode(value);
         }

         KeyBinding.resetKeyBindingArrayAndHash();
         this.mc.gameSettings.saveOptions();
         this.waitingForKey = null;
         this.rebuildFiltered();
      } else if (this.tfSearch != null && this.tfSearch.isFocused()) {
         this.tfSearch.textboxKeyTyped(character, value);
         this.searchText = this.tfSearch.getText();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      if (this.waitingForKey != null) {
         this.waitingForKey = null;
      } else {
         super.mouseClicked(value, value2, value3);
         if (this.tfSearch != null) {
            this.tfSearch.mouseClicked(value, value2, value3);
         }

         if (value3 == 0) {
            byte value4 = 54;
            byte value5 = 92;
            int value6 = this.listX + this.listW - value4 - 6;
            int value7 = value6 - value5 - 6;

            for (int index = 0; index < this.visibleRows; index++) {
               int value8 = this.scrollOffset + index;
               if (value8 >= this.filtered.size()) {
                  break;
               }

               KeyBinding keyBinding = this.filtered.get(value8);
               int value9 = this.listY + 2 + index * 24;
               int value10 = value9 + 3;
               byte value11 = 18;
               if (value >= value7 && value <= value7 + value5 && value2 >= value10 && value2 <= value10 + value11) {
                  this.waitingForKey = keyBinding;
                  return;
               }

               if (value >= value6 && value <= value6 + value4 && value2 >= value10 && value2 <= value10 + value11) {
                  keyBinding.setKeyCode(keyBinding.getKeyCodeDefault());
                  KeyBinding.resetKeyBindingArrayAndHash();
                  this.mc.gameSettings.saveOptions();
                  this.rebuildFiltered();
                  return;
               }
            }
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lГарячі клавіші ANS AutoBuilder", this.panelX + this.panelW / 2, this.panelY + 11, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         this.waitingForKey != null ? "§eНатисніть нову клавішу (ESC — очистити)..." : "§7Пошук, перепризначення та перевірка конфліктів клавіш",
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
         this.drawCenteredString(this.fontRendererObj, "Нічого не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED);
      } else {
         byte value3 = 54;
         byte value4 = 92;
         int value5 = this.listX + this.listW - value3 - 6;
         int value6 = value5 - value4 - 6;

         for (int index = 0; index < this.visibleRows; index++) {
            int value7 = this.scrollOffset + index;
            if (value7 >= this.filtered.size()) {
               break;
            }

            KeyBinding keyBinding = this.filtered.get(value7);
            int value8 = this.listY + 2 + index * 24;
            String text = this.findConflict(keyBinding);
            String text2 = this.fontRendererObj.trimStringToWidth(this.titleFor(keyBinding), Math.max(20, value6 - this.listX - 14));
            this.fontRendererObj.drawString(text2, this.listX + 8, value8 + (text == null ? 8 : 3), DarkPurpleStyle.TEXT_PRIMARY);
            if (text != null) {
               this.fontRendererObj
                  .drawString(
                     this.fontRendererObj.trimStringToWidth("§c⚠ Конфлікт: §f" + text, Math.max(20, value6 - this.listX - 14)), this.listX + 8, value8 + 14, -34936
                  );
            }

            int value9 = value8 + 3;
            byte value10 = 18;
            boolean flag = this.waitingForKey == keyBinding;
            boolean flag2 = value >= value6 && value <= value6 + value4 && value2 >= value9 && value2 <= value9 + value10;
            int value11 = flag ? DarkPurpleStyle.SELECTED : (flag2 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
            int value12 = flag ? UiTheme.ACCENT_AMBER : (text != null ? -43674 : DarkPurpleStyle.BORDER_PURPLE);
            this.drawBorderedRect(value6, value9, value4, value10, value11, value12);
            String text3 = flag ? "§e> ? <" : (text != null ? "§c" : "§f") + this.getKeyName(keyBinding.getKeyCode());
            this.drawCenteredString(this.fontRendererObj, text3, value6 + value4 / 2, value9 + 5, 16777215);
            boolean flag3 = value >= value5 && value <= value5 + value3 && value2 >= value9 && value2 <= value9 + value10;
            this.drawBorderedRect(value5, value9, value3, value10, flag3 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG, DarkPurpleStyle.BORDER_MUTED);
            this.drawCenteredString(this.fontRendererObj, "Скинути", value5 + value3 / 2, value9 + 5, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      this.drawCenteredString(
         this.fontRendererObj,
         "§7За замовчуванням: §eAlt + H §7— панель/підсвітка позицій  |  §eCtrl + ЛКМ §7— швидка заміна блока",
         this.panelX + this.panelW / 2,
         this.panelY + this.panelH - 42,
         DarkPurpleStyle.TEXT_MUTED
      );
      super.drawScreen(value, value2, amount);
   }

   private void drawBorderedRect(int value, int value2, int value3, int value4, int value5, int value6) {
      Gui.drawRect(value, value2, value + value3, value2 + value4, value5);
      Gui.drawRect(value, value2, value + value3, value2 + 1, value6);
      Gui.drawRect(value, value2 + value4 - 1, value + value3, value2 + value4, value6);
      Gui.drawRect(value, value2, value + 1, value2 + value4, value6);
      Gui.drawRect(value + value3 - 1, value2, value + value3, value2 + value4, value6);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
