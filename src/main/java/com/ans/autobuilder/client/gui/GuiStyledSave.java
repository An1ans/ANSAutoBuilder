package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.format.MultiFormatSaver;
import com.ans.autobuilder.network.ClientStatusCache;
import com.github.lunatrius.core.client.gui.GuiNumericField;
import com.github.lunatrius.core.client.gui.GuiScreenBase;
import com.github.lunatrius.core.util.vector.Vector3i;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ChatComponentText;

@SideOnly(Side.CLIENT)
public class GuiStyledSave extends GuiScreenBase {
   private float menuScale;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private GuiNumericField numAX;
   private GuiNumericField numAY;
   private GuiNumericField numAZ;
   private GuiNumericField numBX;
   private GuiNumericField numBY;
   private GuiNumericField numBZ;
   private DarkPurpleStyle.StyledButton btnToggleGuide;
   private DarkPurpleStyle.StyledButton btnSaveGizmo;
   private DarkPurpleStyle.StyledButton btnFormat;
   private MultiFormatSaver.Format selectedFormat = MultiFormatSaver.Format.SCHEMATIC;
   private boolean formatDropdownOpen = false;
   private DarkPurpleStyle.StyledButton btnSave;
   private GuiTextField tfFilename;
   private static final int BTN_POINT_A = 1;
   private static final int BTN_POINT_B = 2;
   private static final int BTN_TOGGLE_GUIDE = 3;
   private static final int BTN_SAVE = 4;
   private static final int BTN_BACK = 5;
   private static final int BTN_FORMAT = 6;
   private static final int BTN_SAVE_GIZMO = 7;

   public GuiStyledSave(GuiScreen guiScreen) {
      super(guiScreen);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.clear();
      this.panelW = 360;
      this.panelH = 272;
      this.menuScale = Math.min(1f,Math.min(width/370f,height/282f));
      this.panelX = ((int)(this.width/menuScale) - this.panelW) / 2;
      this.panelY = ((int)(this.height/menuScale) - this.panelH) / 2;
      int value = this.panelX + 20;
      int value2 = this.panelX + 190;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + 20, this.panelY + 22, this.panelW - 40, 19, "Порожня рука   ·   ЛКМ — A   /   ПКМ — B", true));
      int value3 = this.panelY + 48;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, value, value3, 150, 20, "§cТочка A (сюди)", false));
      this.numAX = this.createNumField(9101, value + 20, value3 + 26, ClientProxy.pointA.x);
      this.numAY = this.createNumField(9102, value + 20, value3 + 48, ClientProxy.pointA.y);
      this.numAZ = this.createNumField(9103, value + 20, value3 + 70, ClientProxy.pointA.z);
      this.buttonList.add(this.numAX);
      this.buttonList.add(this.numAY);
      this.buttonList.add(this.numAZ);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, value2, value3, 150, 20, "§9Точка B (сюди)", false));
      this.numBX = this.createNumField(9104, value2 + 20, value3 + 26, ClientProxy.pointB.x);
      this.numBY = this.createNumField(9105, value2 + 20, value3 + 48, ClientProxy.pointB.y);
      this.numBZ = this.createNumField(9106, value2 + 20, value3 + 70, ClientProxy.pointB.z);
      this.buttonList.add(this.numBX);
      this.buttonList.add(this.numBY);
      this.buttonList.add(this.numBZ);
      this.btnToggleGuide = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 20, this.panelY + 148, 150, 20, "Рамка: " + (ClientProxy.isRenderingGuide ? "§aУВІМК." : "§cВИМК."), false
      );
      this.buttonList.add(this.btnToggleGuide);
      this.btnSaveGizmo = new DarkPurpleStyle.StyledButton(7, this.panelX + 20, this.panelY + 174, 150, 20, getGizmoLabel(), false);
      this.buttonList.add(this.btnSaveGizmo);
      this.btnFormat = new DarkPurpleStyle.StyledButton(
         6, this.panelX + 190, this.panelY + 174, 150, 20, "Формат: " + this.selectedFormat.label + (this.formatDropdownOpen ? " ▲" : " ▼"), false
      );
      this.buttonList.add(this.btnFormat);
      String text = this.tfFilename != null ? this.tfFilename.getText() : "new_schematic";
      this.tfFilename = new GuiTextField(this.fontRendererObj, this.panelX + 20, this.panelY + 214, this.panelW - 40, 18);
      this.tfFilename.setMaxStringLength(64);
      this.tfFilename.setText(text);
      this.btnSave = new DarkPurpleStyle.StyledButton(4, this.panelX + 20, this.panelY + this.panelH - 32, 160, 22, "Зберегти схему", true);
      this.buttonList.add(this.btnSave);
      DarkPurpleStyle.StyledButton toMultiblocks = new DarkPurpleStyle.StyledButton(
         9, this.panelX + 190, this.panelY + 148, 150, 20, "У мультиблоки GT", false
      );
      toMultiblocks.enabled = com.ans.autobuilder.client.mb.GuiMultiblocks.available();
      this.buttonList.add(toMultiblocks);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(5, this.panelX + this.panelW - 150, this.panelY + this.panelH - 32, 130, 22, "Назад", false));
   }

   private GuiNumericField createNumField(int value, int value2, int value3, int value4) {
      GuiNumericField guiNumericField = new AnsNumericField(this.fontRendererObj, value, value2, value3, 130, 18);
      guiNumericField.setMinimum(-30000000);
      guiNumericField.setMaximum(30000000);
      guiNumericField.setValue(value4);
      return guiNumericField;
   }

   private void syncPointsFromFields() {
      ClientProxy.pointA.set(this.numAX.getValue(), this.numAY.getValue(), this.numAZ.getValue());
      ClientProxy.pointB.set(this.numBX.getValue(), this.numBY.getValue(), this.numBZ.getValue());
      ClientProxy.updatePoints();
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.tfFilename != null) {
         this.tfFilename.updateCursorCounter();
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id >= 9101 && guiButton.id <= 9106) {
         this.syncPointsFromFields();
      } else {
         switch (guiButton.id) {
            case 9:
               this.syncPointsFromFields();
               boolean stored = com.ans.autobuilder.client.mb.MbEngine.saveRegion(
                  this.mc.theWorld, ClientProxy.pointMin, ClientProxy.pointMax, stripKnownExt(this.tfFilename.getText().trim()));
               this.mc.thePlayer.addChatMessage(new ChatComponentText(stored
                  ? "§a[ANS AutoBuilder]§f Збережено в мультиблоки GT → «Мої шаблони»."
                  : "§c[ANS AutoBuilder]§f Не збережено: порожня або завелика область."));
               return;
            case 8:
               syncPointsFromFields();
               com.ans.autobuilder.client.ClientEventHandler.beginSelection(this);
               return;
            case 1:
               ClientProxy.movePointToPlayer(ClientProxy.pointA);
               ClientProxy.updatePoints();
               ClientProxy.isRenderingGuide = true;
               this.btnToggleGuide.displayString = "Рамка: §aУВІМК.";
               if (ClientStatusCache.saveGizmoTarget == 0) {
                  ClientStatusCache.saveGizmoTarget = 1;
                  this.btnSaveGizmo.displayString = getGizmoLabel();
               }

               this.numAX.setValue(ClientProxy.pointA.x);
               this.numAY.setValue(ClientProxy.pointA.y);
               this.numAZ.setValue(ClientProxy.pointA.z);
               break;
            case 2:
               ClientProxy.movePointToPlayer(ClientProxy.pointB);
               ClientProxy.updatePoints();
               ClientProxy.isRenderingGuide = true;
               this.btnToggleGuide.displayString = "Рамка: §aУВІМК.";
               if (ClientStatusCache.saveGizmoTarget == 0) {
                  ClientStatusCache.saveGizmoTarget = 2;
                  this.btnSaveGizmo.displayString = getGizmoLabel();
               }

               this.numBX.setValue(ClientProxy.pointB.x);
               this.numBY.setValue(ClientProxy.pointB.y);
               this.numBZ.setValue(ClientProxy.pointB.z);
               break;
            case 3:
               ClientProxy.isRenderingGuide = !ClientProxy.isRenderingGuide;
               this.btnToggleGuide.displayString = "Рамка: " + (ClientProxy.isRenderingGuide ? "§aУВІМК." : "§cВИМК.");
               break;
            case 4:
               this.syncPointsFromFields();
               String text = this.tfFilename.getText().trim();
               if (text.isEmpty()) {
                  text = "new_schematic";
               }

               String text2 = stripKnownExt(text);
               String text3 = text2 + this.selectedFormat.ext;
               File file = ConfigurationHandler.schematicDirectory;
               if (file == null) {
                  file = new File(this.mc.mcDataDir, "schematics");
               }

               if (!file.exists()) {
                  file.mkdirs();
               }

               boolean save2 = MultiFormatSaver.save(
                  this.mc.thePlayer,
                  file,
                  text3,
                  this.selectedFormat,
                  this.mc.theWorld,
                  ClientProxy.pointMin,
                  ClientProxy.pointMax
               );
               if (this.mc.thePlayer != null) {
                  this.mc
                     .thePlayer
                     .addChatMessage(
                        new ChatComponentText(save2 ? "§a[ANS AutoBuilder]§f Схему збережено як §e" + text3 : "§c[ANS AutoBuilder]§f Не вдалося зберегти схему!")
                     );
               }

               if (save2) {
                  this.mc.displayGuiScreen(this.parentScreen);
               }
               break;
            case 5:
               this.mc.displayGuiScreen(this.parentScreen);
               break;
            case 6:
               this.formatDropdownOpen = !this.formatDropdownOpen;
               this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + (this.formatDropdownOpen ? " ▲" : " ▼");
               break;
            case 7:
               ClientStatusCache.saveGizmoTarget = (ClientStatusCache.saveGizmoTarget + 1) % 4;
               this.btnSaveGizmo.displayString = getGizmoLabel();
               if (ClientStatusCache.saveGizmoTarget != 0) {
                  ClientProxy.isRenderingGuide = true;
                  this.btnToggleGuide.displayString = "Рамка: §aУВІМК.";
                  if (this.mc.thePlayer != null) {
                     this.mc
                        .thePlayer
                        .addChatMessage(new ChatComponentText("§d[Гізмо точок]§f Закрийте меню і тягніть за центр (вільно) або стрілки ±X/±Y/±Z (колесо: ±1)."));
                  }
               }
         }
      }
   }

   protected void keyTyped(char character, int value) {
      if (value == 1 && this.formatDropdownOpen) {
         this.formatDropdownOpen = false;
         this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
      } else if (this.tfFilename.isFocused()) {
         if (value == 1) {
            super.keyTyped(character, value);
         } else {
            this.tfFilename.textboxKeyTyped(character, value);
         }
      } else {
         super.keyTyped(character, value);
         this.syncPointsFromFields();
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      value=(int)(value/menuScale); value2=(int)(value2/menuScale);
      if (this.formatDropdownOpen && value3 == 0) {
         MultiFormatSaver.Format[] formatArray = MultiFormatSaver.Format.values();
         int value4 = this.btnFormat.xPosition;
         int value5 = this.btnFormat.yPosition + this.btnFormat.height + 2;
         int value6 = this.btnFormat.width;
         byte value7 = 16;
         int value8 = formatArray.length * value7 + 6;
         if (value >= value4 && value <= value4 + value6 && value2 >= value5 && value2 <= value5 + value8) {
            int value9 = (value2 - value5 - 3) / value7;
            if (value9 >= 0 && value9 < formatArray.length) {
               this.selectedFormat = formatArray[value9];
               this.formatDropdownOpen = false;
               this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
            }

            return;
         }

         if (value < this.btnFormat.xPosition
            || value > this.btnFormat.xPosition + this.btnFormat.width
            || value2 < this.btnFormat.yPosition
            || value2 > this.btnFormat.yPosition + this.btnFormat.height) {
            this.formatDropdownOpen = false;
            this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
         }
      }

      super.mouseClicked(value, value2, value3);
      this.tfFilename.mouseClicked(value, value2, value3);
      this.syncPointsFromFields();
   }

   public void drawScreen(int x, int y, float partial) {
      org.lwjgl.opengl.GL11.glPushMatrix();
      try {
         org.lwjgl.opengl.GL11.glScalef(menuScale,menuScale,1f);
         drawSelection((int)(x/menuScale),(int)(y/menuScale),partial);
      } finally { org.lwjgl.opengl.GL11.glPopMatrix(); }
   }

   private void drawSelection(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lСтворення схеми (вибір 2 точок)", this.panelX + this.panelW / 2, this.panelY + 7, DarkPurpleStyle.TEXT_PRIMARY);
      
      int value3 = this.panelX + 20;
      int value4 = this.panelX + 190;
      int value5 = this.panelY + 48;
      this.fontRendererObj.drawString("X:", value3 + 4, value5 + 30, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Y:", value3 + 4, value5 + 52, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Z:", value3 + 4, value5 + 74, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("X:", value4 + 4, value5 + 30, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Y:", value4 + 4, value5 + 52, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Z:", value4 + 4, value5 + 74, DarkPurpleStyle.TEXT_MUTED);
      Vector3i vector3i = ClientProxy.pointMin;
      Vector3i vector3i2 = ClientProxy.pointMax;
      int abs2 = Math.abs(vector3i2.x - vector3i.x) + 1;
      int abs3 = Math.abs(vector3i2.y - vector3i.y) + 1;
      int abs4 = Math.abs(vector3i2.z - vector3i.z) + 1;
      this.fontRendererObj.drawString("§7Розмір: §e" + abs2 + " x " + abs3 + " x " + abs4, this.panelX + 190, this.panelY + 202, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj.drawString("Назва файлу (" + this.selectedFormat.ext + "):", this.panelX + 20, this.panelY + 202, DarkPurpleStyle.TEXT_PRIMARY);
      DarkPurpleStyle.field(this.tfFilename);
      super.drawScreen(value, value2, amount);
      if (this.formatDropdownOpen) {
         MultiFormatSaver.Format[] formatArray = MultiFormatSaver.Format.values();
         int value6 = this.btnFormat.xPosition;
         int value7 = this.btnFormat.yPosition + this.btnFormat.height + 2;
         int value8 = this.btnFormat.width;
         byte value9 = 16;
         int value10 = formatArray.length * value9 + 6;
         DarkPurpleStyle.drawOrnatePanel(value6, value7, value8, value10, DarkPurpleStyle.PANEL_BG, DarkPurpleStyle.BORDER_PURPLE);

         for (int index = 0; index < formatArray.length; index++) {
            int value11 = value7 + 3 + index * value9;
            boolean flag = value >= value6 + 2 && value <= value6 + value8 - 2 && value2 >= value11 && value2 < value11 + value9;
            if (formatArray[index] == this.selectedFormat) {
               Gui.drawRect(value6 + 3, value11, value6 + value8 - 3, value11 + value9, DarkPurpleStyle.SELECTED);
            } else if (flag) {
               Gui.drawRect(value6 + 3, value11, value6 + value8 - 3, value11 + value9, DarkPurpleStyle.ROW);
            }

            this.fontRendererObj.drawString(formatArray[index].label, value6 + 10, value11 + 4, DarkPurpleStyle.TEXT_PRIMARY);
         }
      }
   }

   private static String getGizmoLabel() {
      switch (ClientStatusCache.saveGizmoTarget) {
         case 1:
            return "Гізмо: §cТочка A";
         case 2:
            return "Гізмо: §9Точка B";
         case 3:
            return "Гізмо: §dОбласть";
         default:
            return "Гізмо: §7ВИМК.";
      }
   }

   private static String stripKnownExt(String text) {
      String text2 = text.toLowerCase(java.util.Locale.ROOT);
      String[] textArray = new String[]{".schematic", ".litematic", ".schem", ".nbt", ".bp"};

      for (int index = 0; index < textArray.length; index++) {
         if (text2.endsWith(textArray[index])) {
            return text.substring(0, text.length() - textArray[index].length());
         }
      }

      return text;
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}


