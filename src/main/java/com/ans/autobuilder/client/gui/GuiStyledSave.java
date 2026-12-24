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

   public GuiStyledSave(GuiScreen var1) {
      super(var1);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.clear();
      this.panelW = 360;
      this.panelH = 272;
      this.menuScale = Math.min(1f,Math.min(width/370f,height/282f));
      this.panelX = ((int)(this.width/menuScale) - this.panelW) / 2;
      this.panelY = ((int)(this.height/menuScale) - this.panelH) / 2;
      int var1 = this.panelX + 20;
      int var2 = this.panelX + 190;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + 20, this.panelY + 22, this.panelW - 40, 19, "Порожня рука   ·   ЛКМ — A   /   ПКМ — B", true));
      int var3 = this.panelY + 48;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, var1, var3, 150, 20, "§cТочка A (сюди)", false));
      this.numAX = this.createNumField(9101, var1 + 20, var3 + 26, ClientProxy.pointA.x);
      this.numAY = this.createNumField(9102, var1 + 20, var3 + 48, ClientProxy.pointA.y);
      this.numAZ = this.createNumField(9103, var1 + 20, var3 + 70, ClientProxy.pointA.z);
      this.buttonList.add(this.numAX);
      this.buttonList.add(this.numAY);
      this.buttonList.add(this.numAZ);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, var2, var3, 150, 20, "§9Точка B (сюди)", false));
      this.numBX = this.createNumField(9104, var2 + 20, var3 + 26, ClientProxy.pointB.x);
      this.numBY = this.createNumField(9105, var2 + 20, var3 + 48, ClientProxy.pointB.y);
      this.numBZ = this.createNumField(9106, var2 + 20, var3 + 70, ClientProxy.pointB.z);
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
      String var4 = this.tfFilename != null ? this.tfFilename.getText() : "new_schematic";
      this.tfFilename = new GuiTextField(this.fontRendererObj, this.panelX + 20, this.panelY + 214, this.panelW - 40, 18);
      this.tfFilename.setMaxStringLength(64);
      this.tfFilename.setText(var4);
      this.btnSave = new DarkPurpleStyle.StyledButton(4, this.panelX + 20, this.panelY + this.panelH - 32, 160, 22, "Зберегти схему", true);
      this.buttonList.add(this.btnSave);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(5, this.panelX + this.panelW - 150, this.panelY + this.panelH - 32, 130, 22, "Назад", false));
   }

   private GuiNumericField createNumField(int var1, int var2, int var3, int var4) {
      GuiNumericField var5 = new GuiNumericField(this.fontRendererObj, var1, var2, var3, 130, 18);
      var5.setMinimum(-30000000);
      var5.setMaximum(30000000);
      var5.setValue(var4);
      return var5;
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

   protected void actionPerformed(GuiButton var1) {
      if (var1.id >= 9101 && var1.id <= 9106) {
         this.syncPointsFromFields();
      } else {
         switch (var1.id) {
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
               String var2 = this.tfFilename.getText().trim();
               if (var2.isEmpty()) {
                  var2 = "new_schematic";
               }

               String var3 = stripKnownExt(var2);
               String var4 = var3 + this.selectedFormat.ext;
               File var5 = ConfigurationHandler.schematicDirectory;
               if (var5 == null) {
                  var5 = new File(this.mc.mcDataDir, "schematics");
               }

               if (!var5.exists()) {
                  var5.mkdirs();
               }

               boolean var6 = MultiFormatSaver.save(
                  this.mc.thePlayer,
                  var5,
                  var4,
                  this.selectedFormat,
                  this.mc.theWorld,
                  ClientProxy.pointMin,
                  ClientProxy.pointMax
               );
               if (this.mc.thePlayer != null) {
                  this.mc
                     .thePlayer
                     .addChatMessage(
                        new ChatComponentText(var6 ? "§a[ANS AutoBuilder]§f Схему збережено як §e" + var4 : "§c[ANS AutoBuilder]§f Не вдалося зберегти схему!")
                     );
               }

               if (var6) {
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

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1 && this.formatDropdownOpen) {
         this.formatDropdownOpen = false;
         this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
      } else if (this.tfFilename.isFocused()) {
         if (var2 == 1) {
            super.keyTyped(var1, var2);
         } else {
            this.tfFilename.textboxKeyTyped(var1, var2);
         }
      } else {
         super.keyTyped(var1, var2);
         this.syncPointsFromFields();
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      var1=(int)(var1/menuScale); var2=(int)(var2/menuScale);
      if (this.formatDropdownOpen && var3 == 0) {
         MultiFormatSaver.Format[] var4 = MultiFormatSaver.Format.values();
         int var5 = this.btnFormat.xPosition;
         int var6 = this.btnFormat.yPosition + this.btnFormat.height + 2;
         int var7 = this.btnFormat.width;
         byte var8 = 16;
         int var9 = var4.length * var8 + 6;
         if (var1 >= var5 && var1 <= var5 + var7 && var2 >= var6 && var2 <= var6 + var9) {
            int var10 = (var2 - var6 - 3) / var8;
            if (var10 >= 0 && var10 < var4.length) {
               this.selectedFormat = var4[var10];
               this.formatDropdownOpen = false;
               this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
            }

            return;
         }

         if (var1 < this.btnFormat.xPosition
            || var1 > this.btnFormat.xPosition + this.btnFormat.width
            || var2 < this.btnFormat.yPosition
            || var2 > this.btnFormat.yPosition + this.btnFormat.height) {
            this.formatDropdownOpen = false;
            this.btnFormat.displayString = "Формат: " + this.selectedFormat.label + " ▼";
         }
      }

      super.mouseClicked(var1, var2, var3);
      this.tfFilename.mouseClicked(var1, var2, var3);
      this.syncPointsFromFields();
   }

   public void drawScreen(int x, int y, float partial) {
      org.lwjgl.opengl.GL11.glPushMatrix();
      try {
         org.lwjgl.opengl.GL11.glScalef(menuScale,menuScale,1f);
         drawSelection((int)(x/menuScale),(int)(y/menuScale),partial);
      } finally { org.lwjgl.opengl.GL11.glPopMatrix(); }
   }

   private void drawSelection(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lСтворення схеми (вибір 2 точок)", this.panelX + this.panelW / 2, this.panelY + 7, -1906448);
      
      int var4 = this.panelX + 20;
      int var5 = this.panelX + 190;
      int var6 = this.panelY + 48;
      this.fontRendererObj.drawString("X:", var4 + 4, var6 + 30, -7035976);
      this.fontRendererObj.drawString("Y:", var4 + 4, var6 + 52, -7035976);
      this.fontRendererObj.drawString("Z:", var4 + 4, var6 + 74, -7035976);
      this.fontRendererObj.drawString("X:", var5 + 4, var6 + 30, -7035976);
      this.fontRendererObj.drawString("Y:", var5 + 4, var6 + 52, -7035976);
      this.fontRendererObj.drawString("Z:", var5 + 4, var6 + 74, -7035976);
      Vector3i var7 = ClientProxy.pointMin;
      Vector3i var8 = ClientProxy.pointMax;
      int var9 = Math.abs(var8.x - var7.x) + 1;
      int var10 = Math.abs(var8.y - var7.y) + 1;
      int var11 = Math.abs(var8.z - var7.z) + 1;
      this.fontRendererObj.drawString("§7Розмір: §e" + var9 + " x " + var10 + " x " + var11, this.panelX + 190, this.panelY + 154, -1906448);
      this.fontRendererObj.drawString("Назва файлу (" + this.selectedFormat.ext + "):", this.panelX + 20, this.panelY + 202, -1906448);
      this.tfFilename.drawTextBox();
      super.drawScreen(var1, var2, var3);
      if (this.formatDropdownOpen) {
         MultiFormatSaver.Format[] var12 = MultiFormatSaver.Format.values();
         int var13 = this.btnFormat.xPosition;
         int var14 = this.btnFormat.yPosition + this.btnFormat.height + 2;
         int var15 = this.btnFormat.width;
         byte var16 = 16;
         int var17 = var12.length * var16 + 6;
         DarkPurpleStyle.drawOrnatePanel(var13, var14, var15, var17, -183234526, DarkPurpleStyle.BORDER_PURPLE);

         for (int var18 = 0; var18 < var12.length; var18++) {
            int var19 = var14 + 3 + var18 * var16;
            boolean var20 = var1 >= var13 + 2 && var1 <= var13 + var15 - 2 && var2 >= var19 && var2 < var19 + var16;
            if (var12[var18] == this.selectedFormat) {
               Gui.drawRect(var13 + 3, var19, var13 + var15 - 3, var19 + var16, -1435686695);
            } else if (var20) {
               Gui.drawRect(var13 + 3, var19, var13 + var15 - 3, var19 + var16, 1715155799);
            }

            this.fontRendererObj.drawString(var12[var18].label, var13 + 10, var19 + 4, -1906448);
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

   private static String stripKnownExt(String var0) {
      String var1 = var0.toLowerCase();
      String[] var2 = new String[]{".schematic", ".litematic", ".schem", ".nbt", ".bp"};

      for (int var3 = 0; var3 < var2.length; var3++) {
         if (var1.endsWith(var2[var3])) {
            return var0.substring(0, var0.length() - var2[var3].length());
         }
      }

      return var0;
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}


