package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
import com.ans.autobuilder.ANSAutoBuilderMod;
import com.ans.autobuilder.builder.BuildHub;
import com.ans.autobuilder.network.PacketHubAction;
import com.ans.autobuilder.network.PacketHubState;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.item.ItemMECard;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketBindCard;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketTaskAction;
import com.github.lunatrius.core.client.gui.GuiNumericField;
import com.github.lunatrius.core.client.gui.GuiScreenBase;
import com.github.lunatrius.schematica.Schematica;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiStyledControl extends GuiScreenBase {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private GuiNumericField numericX;
   private GuiNumericField numericY;
   private GuiNumericField numericZ;
   private GuiNumericField nfLayer;
   private DarkPurpleStyle.StyledButton btnLayerMode;
   private DarkPurpleStyle.StyledButton btnHide;
   private DarkPurpleStyle.StyledButton btnPrinter;
   private DarkPurpleStyle.StyledButton btnToggleKey;
   private DarkPurpleStyle.StyledButton btnGizmo;
   private boolean showMeKey = false;
   private boolean cardSlotHovered = false;
   private ItemStack cachedIconStack;
   private long cachedIconKey = Long.MIN_VALUE;
   private boolean cachedIconLinked = false;
   private List<String> cachedModeTooltip;
   private int cachedTooltipRadius = -1;
   private static final int LEFT = 14, CARD_Y = 196, MODE_Y = 275, BUY_Y = 290;
   private static final int COORDS_W = 138;
   private static final int COORDS_H = 118;
   private int coordsPanelX;
   private int coordsPanelY;
   private boolean draggingCoords = false;
   private boolean pendingReinit = false;
   private boolean showWelcomeModal = false;
   private static final ResourceLocation DEVELOPER_BADGE = new ResourceLocation("ansautobuilder", "textures/gui/developer.png");
   private static final int BADGE = 48;
   private DarkPurpleStyle.StyledButton btnWelcomeOk;
   private int dragOffsetX;
   private int dragOffsetY;
   private int flipAxis = 0;
   private int rotateAxis = 1;
   private static SchematicWorld trackedSchematic;
   private static final List<String> activeTransforms = new ArrayList<>();
   private DarkPurpleStyle.StyledButton btnFlipX;
   private DarkPurpleStyle.StyledButton btnFlipY;
   private DarkPurpleStyle.StyledButton btnFlipZ;
   private DarkPurpleStyle.StyledButton btnRotX;
   private DarkPurpleStyle.StyledButton btnRotY;
   private DarkPurpleStyle.StyledButton btnRotZ;
   private static final int BTN_SAVE_COORDS = 1;
   private static final int BTN_UNLOAD = 2;
   private static final int BTN_LAYER_MODE = 3;
   private static final int BTN_HIDE = 4;
   private static final int BTN_MOVE_HERE = 5;
   private static final int BTN_FLIP = 6;
   private static final int BTN_FLIP_X = 7;
   private static final int BTN_FLIP_Y = 8;
   private static final int BTN_FLIP_Z = 9;
   private static final int BTN_ROTATE = 10;
   private static final int BTN_ROT_X = 11;
   private static final int BTN_ROT_Y = 12;
   private static final int BTN_ROT_Z = 13;
   private static final int BTN_MATERIALS = 14;
   private static final int BTN_PRINTER = 15;
   private static final int BTN_INSERT_CARD = 16;
   private static final int BTN_AUTOBUILD = 17;
   private static final int BTN_STOP_AUTOBUILD = 18;
   private static final int BTN_DONE = 19;
   private static final int BTN_TOGGLE_KEY = 20;
   private static final int BTN_LOAD_FORMATS = 21;
   private static final int BTN_CREATE_SCHEMATIC = 22;
   private static final int BTN_GIZMO = 23;
   private static final int BTN_TASKS = 24;
   private static final int BTN_SAVE_COORDS_RIGHT = 25;
   private static final int BTN_EXPAND_COORDS = 26;
   private static final int BTN_EDITOR = 27;
   private static final int BTN_SETTINGS = 28;
   private static final int BTN_WELCOME_OK = 98;
   private static final String DISCORD_URL = "https://discord.gg/wgqgTbTrT";
   private static final int BTN_PRESETS = 29;
   private float uiScale = 1.0F;
   private int logicalW;
   private int logicalH;
   private int pollTicks;
   private GuiButton btnAdmin;

   public static void setActiveTransforms(SchematicWorld schematicWorld, String text) {
      trackedSchematic = schematicWorld;
      activeTransforms.clear();
      if (text != null && !text.isEmpty()) {
         String[] textArray = text.split(";");

         for (int index = 0; index < textArray.length; index++) {
            String text2 = textArray[index].trim();
            if (!text2.isEmpty()) {
               activeTransforms.add(text2);
            }
         }
      }
   }

   private static void ensureTracked(SchematicWorld schematicWorld) {
      if (schematicWorld != trackedSchematic) {
         trackedSchematic = schematicWorld;
         activeTransforms.clear();
      }
   }

   public static void recordTransform(SchematicWorld schematicWorld, String text) {
      ensureTracked(schematicWorld);
      int size2 = activeTransforms.size();
      if (text.startsWith("F")) {
         if (size2 >= 1 && text.equals(activeTransforms.get(size2 - 1))) {
            activeTransforms.remove(size2 - 1);
            return;
         }
      } else if (text.startsWith("R")
         && size2 >= 3
         && text.equals(activeTransforms.get(size2 - 1))
         && text.equals(activeTransforms.get(size2 - 2))
         && text.equals(activeTransforms.get(size2 - 3))) {
         activeTransforms.remove(size2 - 1);
         activeTransforms.remove(size2 - 2);
         activeTransforms.remove(size2 - 3);
         return;
      }

      activeTransforms.add(text);
   }

   public static String getActiveTransformsString(SchematicWorld schematicWorld) {
      ensureTracked(schematicWorld);
      if (activeTransforms.isEmpty()) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder();

         for (int index = 0; index < activeTransforms.size(); index++) {
            if (index > 0) {
               stringBuilder.append(';');
            }

            stringBuilder.append(activeTransforms.get(index));
         }

         return stringBuilder.toString();
      }
   }

   public GuiStyledControl(GuiScreen guiScreen) {
      super(guiScreen);
      this.showWelcomeModal = !ModConfig.welcomeNoticeShown;
   }

   public void initGui() {
      this.uiScale = Math.min(DarkPurpleStyle.scalePercent / 100.0F, Math.min(this.width / 464.0F, this.height / 322.0F));
      this.logicalW = (int)(this.width / this.uiScale);
      this.logicalH = (int)(this.height / this.uiScale);
      super.initGui();
      this.buttonList.clear();
      SchematicWorld schematicWorld = ClientProxy.schematic;
      boolean flag = schematicWorld != null;
      int value = LEFT;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(28, value + 128, 24, 22, 16, "⚙", false));
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(17, value, 48, 150, 22, "Почати будівництво", true);
      styledButton.enabled = flag;
      this.buttonList.add(styledButton);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(14, value, 90, 73, 18, "Матеріали", false));
      this.btnPrinter = new DarkPurpleStyle.StyledButton(15, value + 77, 90, 73, 18, printerLabel(), false);
      this.btnPrinter.chosen(SchematicPrinter.INSTANCE.isPrinting());
      this.buttonList.add(this.btnPrinter);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(21, value, 112, 73, 18, "Схеми", false));
      DarkPurpleStyle.StyledButton styledButton2 = new DarkPurpleStyle.StyledButton(27, value + 77, 112, 73, 18, "Редактор", false);
      styledButton2.enabled = flag;
      this.buttonList.add(styledButton2);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(22, value, 134, 73, 18, "Створити", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(29, value + 77, 134, 73, 18, "Мультиблоки GT", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(609, value, 156, 150, 20, "AI Studio   бета", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(16, value + 28, CARD_Y, 122, 22, "Вставити з руки", false));
      this.btnToggleKey = new DarkPurpleStyle.StyledButton(20, value, 250, 150, 16, this.showMeKey ? "Сховати ключ" : "Показати ключ", false);
      this.buttonList.add(this.btnToggleKey);
      this.btnWelcomeOk = new DarkPurpleStyle.StyledButton(98, this.logicalW / 2 - 70, this.logicalH / 2 + 44, 140, 22, "Прийняти", true);
      this.coordsPanelX = ModConfig.coordsPanelX >= 0 ? ModConfig.coordsPanelX : (this.logicalW - 138) / 2;
      this.coordsPanelY = ModConfig.coordsPanelY >= 0 ? ModConfig.coordsPanelY : 16;
      this.clampCoordsPanel();
      this.numericX = new AnsNumericField(this.fontRendererObj, 9001, this.coordsPanelX + 28, this.coordsPanelY + 24, 92, 18);
      this.numericY = new AnsNumericField(this.fontRendererObj, 9002, this.coordsPanelX + 28, this.coordsPanelY + 46, 92, 18);
      this.numericZ = new AnsNumericField(this.fontRendererObj, 9003, this.coordsPanelX + 28, this.coordsPanelY + 68, 92, 18);
      this.setMinMax(this.numericX);
      this.setMinMax(this.numericY);
      this.setMinMax(this.numericZ);
      if (flag) {
         this.numericX.setValue(schematicWorld.position.x);
         this.numericY.setValue(schematicWorld.position.y);
         this.numericZ.setValue(schematicWorld.position.z);
      }

      if (!ModConfig.coordsCollapsed) {
         this.buttonList.add(this.numericX);
         this.buttonList.add(this.numericY);
         this.buttonList.add(this.numericZ);
         DarkPurpleStyle.StyledButton styledButton3 = new DarkPurpleStyle.StyledButton(
            1, this.coordsPanelX + 12, this.coordsPanelY + 92, 114, 20, "Зберегти координати", false
         );
         styledButton3.enabled = flag;
         this.buttonList.add(styledButton3);
      }

      int value2 = this.logicalW - 134;
      byte value3 = 24;
      this.btnLayerMode = new DarkPurpleStyle.StyledButton(3, value2, value3 + 14, 122, 18, layerLabel(flag && schematicWorld.isRenderingLayer), false);
      this.buttonList.add(this.btnLayerMode);
      this.nfLayer = new AnsNumericField(this.fontRendererObj, 9004, value2, value3 + 36, 122, 18);
      this.nfLayer.setMinimum(0);
      this.nfLayer.setMaximum(flag ? Math.max(0, schematicWorld.getHeight() - 1) : 255);
      if (flag) {
         this.nfLayer.setValue(schematicWorld.renderingLayer);
      }

      this.nfLayer.setEnabled(flag && schematicWorld.isRenderingLayer);
      this.buttonList.add(this.nfLayer);
      this.btnHide = new DarkPurpleStyle.StyledButton(4, value2, value3 + 58, 122, 18, flag && schematicWorld.isRendering ? "Приховати" : "Показати", false);
      this.buttonList.add(this.btnHide);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(5, value2, value3 + 96, 122, 18, "Пересунути сюди", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(6, value2 + 54, value3 + 118, 68, 18, "Дзеркало", false));
      this.btnFlipX = new DarkPurpleStyle.StyledButton(7, value2, value3 + 118, 17, 18, "X", false);
      this.btnFlipY = new DarkPurpleStyle.StyledButton(8, value2 + 18, value3 + 118, 17, 18, "Y", false);
      this.btnFlipZ = new DarkPurpleStyle.StyledButton(9, value2 + 36, value3 + 118, 17, 18, "Z", false);
      this.buttonList.add(this.btnFlipX);
      this.buttonList.add(this.btnFlipY);
      this.buttonList.add(this.btnFlipZ);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(10, value2 + 54, value3 + 140, 68, 18, "Повернути", false));
      this.btnRotX = new DarkPurpleStyle.StyledButton(11, value2, value3 + 140, 17, 18, "X", false);
      this.btnRotY = new DarkPurpleStyle.StyledButton(12, value2 + 18, value3 + 140, 17, 18, "Y", false);
      this.btnRotZ = new DarkPurpleStyle.StyledButton(13, value2 + 36, value3 + 140, 17, 18, "Z", false);
      this.buttonList.add(this.btnRotX);
      this.buttonList.add(this.btnRotY);
      this.buttonList.add(this.btnRotZ);
      this.btnGizmo = new DarkPurpleStyle.StyledButton(
         23, value2, value3 + 200, 122, 18, this.gizmoLabel(), false
      ).chosen(ClientStatusCache.gizmoEnabled);
      this.buttonList.add(this.btnGizmo);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(24, value2, value3 + 178, 122, 18, "Проєкти й завдання", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, value2, value3 + 222, 122, 18, "Вивантажити схему", false));
      if (ModConfig.coordsCollapsed) {
         DarkPurpleStyle.StyledButton styledButton4 = new DarkPurpleStyle.StyledButton(25, value2, value3 + 244, 100, 18, "Зберегти координати", false);
         styledButton4.enabled = flag;
         this.buttonList.add(styledButton4);
         this.buttonList.add(new DarkPurpleStyle.StyledButton(26, value2 + 102, value3 + 244, 20, 18, "▲", false));
      }
      this.buttonList.add(new DarkPurpleStyle.StyledButton(19, value2, value3 + (ModConfig.coordsCollapsed ? 266 : 244), 122, 18, "Готово", false));

      int middle = (168 + this.logicalW - 140) / 2;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(32, middle - 98, this.logicalH - 26, 140, 18, snowLabel(), false).chosen(DarkPurpleStyle.winter));
      this.btnAdmin = new RedButton(31, middle - 98, this.logicalH - 50, 140, 20, "§lАдмін-панель");
      this.btnAdmin.visible = PacketHubState.last.admin;
      this.buttonList.add(this.btnAdmin);
      PacketHandler.INSTANCE.sendToServer(new PacketHubAction(BuildHub.REFRESH, ""));
      this.refreshAxisLabels();
   }

   /** A line at the very bottom, a size smaller than the rest. */
   private void small(String text, int left) {
      GL11.glPushMatrix();
      GL11.glScalef(0.75F, 0.75F, 1.0F);
      this.fontRendererObj.drawString(text, (int)(left / 0.75F), (int)((this.logicalH - 9) / 0.75F), DarkPurpleStyle.TEXT_MUTED);
      GL11.glPopMatrix();
   }

   private static int[] welcomeTile(int i, int panelX, int panelY, int panelW) {
      int w = (panelW - 24 - 3 * 4) / 4;
      return new int[]{panelX + 12 + i % 4 * (w + 4), panelY + 114 + i / 4 * 22, w, 18};
   }

   private static String snowLabel() {
      return "Падаючий сніг: " + (DarkPurpleStyle.winter ? "увімк." : "вимк.");
   }

   private static String printerLabel() {
      return "Принтер: " + (SchematicPrinter.INSTANCE.isPrinting() ? "увімк." : "вимк.");
   }

   private static String layerLabel(boolean one) {
      return one ? "Видно: один шар" : "Видно: усі шари";
   }

   private String gizmoLabel() {
      return "Гізмо: " + (ClientStatusCache.gizmoEnabled ? "увімк." : "вимк.");
   }

   private void clampCoordsPanel() {
      if (this.coordsPanelX < 172) {
         this.coordsPanelX = 172;
      }

      if (this.coordsPanelY < 4) {
         this.coordsPanelY = 4;
      }

      if (this.coordsPanelX > this.logicalW - 138 - 144) {
         this.coordsPanelX = Math.max(172, this.logicalW - 138 - 144);
      }

      if (this.coordsPanelY > this.logicalH - 118 - 4) {
         this.coordsPanelY = Math.max(4, this.logicalH - 118 - 4);
      }
   }

   private void setMinMax(GuiNumericField guiNumericField) {
      guiNumericField.setMinimum(-30000000);
      guiNumericField.setMaximum(30000000);
   }

   private void refreshAxisLabels() {
      this.btnFlipX.chosen(this.flipAxis == 0);
      this.btnFlipY.chosen(this.flipAxis == 1);
      this.btnFlipZ.chosen(this.flipAxis == 2);
      this.btnRotX.chosen(this.rotateAxis == 0);
      this.btnRotY.chosen(this.rotateAxis == 1);
      this.btnRotZ.chosen(this.rotateAxis == 2);
   }

   /** Removes the hologram with its panel and hint. */
   public static void unload() {
      if (ClientProxy.schematic != null) {
         ModConfig.clearSchematicCoords(ClientProxy.schematic.name);
      }

      setActiveTransforms(null, "");
      Schematica.proxy.unloadSchematic();
      SchematicEditorState.clearScene();
      MultiblockHighlighter.invalidate();
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id == 609) {
            BuilderHub.studio();
         } else {
            SchematicWorld schematicWorld = ClientProxy.schematic;
            if (guiButton.id == this.numericX.id && schematicWorld != null) {
               schematicWorld.position.x = this.numericX.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (guiButton.id == this.numericY.id && schematicWorld != null) {
               schematicWorld.position.y = this.numericY.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (guiButton.id == this.numericZ.id && schematicWorld != null) {
               schematicWorld.position.z = this.numericZ.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (guiButton.id == this.nfLayer.id && schematicWorld != null) {
               schematicWorld.renderingLayer = this.nfLayer.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else {
               switch (guiButton.id) {
                  case 1:
                     if (schematicWorld != null) {
                        schematicWorld.position.x = this.numericX.getValue();
                        schematicWorld.position.y = this.numericY.getValue();
                        schematicWorld.position.z = this.numericZ.getValue();
                        ModConfig.saveSchematicCoords(schematicWorld.name, schematicWorld.position.x, schematicWorld.position.y, schematicWorld.position.z, getActiveTransformsString(schematicWorld));
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                        if (this.mc.thePlayer != null) {
                           this.mc
                              .thePlayer
                              .addChatMessage(
                                 new ChatComponentText(
                                    "§a[ANS AutoBuilder]§f Координати схеми збережено: " + schematicWorld.position.x + ", " + schematicWorld.position.y + ", " + schematicWorld.position.z
                                 )
                              );
                        }
                     }
                     break;
                  case 2:
                     unload();
                     this.mc.displayGuiScreen(this.parentScreen);
                     break;
                  case 3:
                     if (schematicWorld != null) {
                        schematicWorld.isRenderingLayer = !schematicWorld.isRenderingLayer;
                        this.btnLayerMode.displayString = layerLabel(schematicWorld.isRenderingLayer);
                        this.nfLayer.setEnabled(schematicWorld.isRenderingLayer);
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                     }
                     break;
                  case 4:
                     if (schematicWorld != null) {
                        schematicWorld.toggleRendering();
                        this.btnHide.displayString = schematicWorld.isRendering ? "Приховати" : "Показати";
                     }
                     break;
                  case 5:
                     if (schematicWorld != null) {
                        com.ans.autobuilder.client.WorldPlacement.moveToPlayer(schematicWorld);
                        this.numericX.setValue(schematicWorld.position.x);
                        this.numericY.setValue(schematicWorld.position.y);
                        this.numericZ.setValue(schematicWorld.position.z);
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                     }
                     break;
                  case 6:
                     if (schematicWorld != null) {
                        ForgeDirection forgeDirection = this.flipAxis == 0 ? ForgeDirection.EAST : (this.flipAxis == 1 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                        if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
                           SchematicEditorState.flipSelected(forgeDirection);
                        } else {
                           schematicWorld.flip(forgeDirection);
                           recordTransform(schematicWorld, this.flipAxis == 0 ? "FX" : (this.flipAxis == 1 ? "FY" : "FZ"));
                           RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                           SchematicPrinter.INSTANCE.refresh();
                        }
                     }
                     break;
                  case 7:
                     this.flipAxis = 0;
                     this.refreshAxisLabels();
                     break;
                  case 8:
                     this.flipAxis = 1;
                     this.refreshAxisLabels();
                     break;
                  case 9:
                     this.flipAxis = 2;
                     this.refreshAxisLabels();
                     break;
                  case 10:
                     if (schematicWorld != null) {
                        ForgeDirection forgeDirection2 = this.rotateAxis == 0 ? ForgeDirection.EAST : (this.rotateAxis == 1 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                        if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
                           SchematicEditorState.rotateSelected(forgeDirection2);
                        } else {
                           schematicWorld.rotate(forgeDirection2);
                           recordTransform(schematicWorld, this.rotateAxis == 0 ? "RX" : (this.rotateAxis == 1 ? "RY" : "RZ"));
                           RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                           SchematicPrinter.INSTANCE.refresh();
                        }
                     }
                     break;
                  case 11:
                     this.rotateAxis = 0;
                     this.refreshAxisLabels();
                     break;
                  case 12:
                     this.rotateAxis = 1;
                     this.refreshAxisLabels();
                     break;
                  case 13:
                     this.rotateAxis = 2;
                     this.refreshAxisLabels();
                     break;
                  case 14:
                     this.mc.displayGuiScreen(new GuiStyledMaterials(this));
                     break;
                  case 15:
                     SchematicPrinter.INSTANCE.togglePrinting();
                     this.btnPrinter.displayString = printerLabel();
                     this.btnPrinter.chosen(SchematicPrinter.INSTANCE.isPrinting());
                     break;
                  case 16:
                     PacketHandler.INSTANCE.sendToServer(new PacketBindCard());
                     break;
                  case 17:
                     if (schematicWorld != null) {
                        SchematicaHelper.CollectResult collectResult = SchematicaHelper.collectBlocksWithStats();
                        this.mc.displayGuiScreen(new GuiAutoBuildConfirm(this, collectResult));
                     }
                     break;
                  
                  case 19:
                     this.mc.displayGuiScreen(this.parentScreen);
                     break;
                  case 20:
                     this.showMeKey = !this.showMeKey;
                     this.btnToggleKey.displayString = this.showMeKey ? "Сховати ключ" : "Показати ключ";
                     break;
                  case 21:
                     this.mc.displayGuiScreen(new GuiMultiFormatLoad(this));
                     break;
                  case 22:
                     this.mc.displayGuiScreen(new GuiStyledSave(this));
                     break;
                  case 23:
                     ClientStatusCache.gizmoEnabled = !ClientStatusCache.gizmoEnabled;
                     this.btnGizmo.displayString = this.gizmoLabel();
                     this.btnGizmo.chosen(ClientStatusCache.gizmoEnabled);
                     if (ClientStatusCache.gizmoEnabled && this.mc.thePlayer != null) {
                        this.mc
                           .thePlayer
                           .addChatMessage(new ChatComponentText("§d[Гізмо]§f Закрийте меню і наведіть на осі X/Y/Z: ЛКМ/Колесо = рух, ПКМ = поворот."));
                     }
                     break;
                  case 24:
                     this.mc.displayGuiScreen(new GuiTaskManager(this));
                     break;
                  case 25:
                     if (schematicWorld != null) {
                        ModConfig.saveSchematicCoords(schematicWorld.name, schematicWorld.position.x, schematicWorld.position.y, schematicWorld.position.z, getActiveTransformsString(schematicWorld));
                        if (this.mc.thePlayer != null) {
                           this.mc
                              .thePlayer
                              .addChatMessage(
                                 new ChatComponentText(
                                    "§a[ANS AutoBuilder]§f Координати схеми збережено: " + schematicWorld.position.x + ", " + schematicWorld.position.y + ", " + schematicWorld.position.z
                                 )
                              );
                        }
                     }
                     break;
                  case 26:
                     ModConfig.saveCoordsCollapsed(false);
                     this.pendingReinit = true;
                     break;
                  case 27:
                     this.mc.displayGuiScreen(new GuiSchematicEditor(this));
                     break;
                  case 28:
                     this.mc.displayGuiScreen(new GuiSettings(this));
                     break;
                  case 29:
                     com.ans.autobuilder.client.mb.GuiMultiblocks.open(this);
                     break;
                  case 32:
                     DarkPurpleStyle.winter = !DarkPurpleStyle.winter;
                     DarkPurpleStyle.save();
                     guiButton.displayString = snowLabel();
                     ((DarkPurpleStyle.StyledButton)guiButton).chosen(DarkPurpleStyle.winter);
                     break;
                  case 31:
                     this.mc.displayGuiScreen(new GuiBuildHub(this));
               }
            }
         }
      }
   }

   public static boolean hasActiveKey(EntityPlayer entityPlayer) {
      if (ClientStatusCache.hasSyncedKey) {
         return true;
      } else {
         if (entityPlayer != null) {
            for (int index = 0; index < entityPlayer.inventory.mainInventory.length; index++) {
               ItemStack itemStack = entityPlayer.inventory.mainInventory[index];
               if (itemStack != null && itemStack.getItem() instanceof ItemMECard && ItemMECard.isLinked(itemStack)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static long resolveActiveSecurityKey(EntityPlayer entityPlayer) {
      if (ClientStatusCache.hasSyncedKey) {
         return ClientStatusCache.syncedMeKey;
      } else {
         if (entityPlayer != null) {
            for (int index = 0; index < entityPlayer.inventory.mainInventory.length; index++) {
               ItemStack itemStack = entityPlayer.inventory.mainInventory[index];
               if (itemStack != null && itemStack.getItem() instanceof ItemMECard && ItemMECard.isLinked(itemStack)) {
                  return ItemMECard.getParsedKey(itemStack);
               }
            }
         }

         return 0L;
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
      DarkPurpleStyle.drawTranslucentOrnatePanel(6, 14, 166, 295);
      this.fontRendererObj.drawString("§lANS AutoBuilder", LEFT, 28, DarkPurpleStyle.TEXT_PRIMARY);
      DarkPurpleStyle.section("Схема", LEFT, 78, 150);
      DarkPurpleStyle.section("МЕ-карта", LEFT, 184, 150);
      int value3 = LEFT;
      int value4 = CARD_Y;
      UiTheme.drawBorder(value3, value4, 22, 22, DarkPurpleStyle.BORDER_PURPLE);
      Gui.drawRect(value3 + 1, value4 + 1, value3 + 21, value4 + 21, DarkPurpleStyle.INSET);
      long resolveActiveSecurityKey2 = resolveActiveSecurityKey(this.mc.thePlayer);
      boolean activeKey = ClientStatusCache.hasSyncedKey || resolveActiveSecurityKey2 != 0L || hasActiveKey(this.mc.thePlayer);
      if (this.cachedIconStack == null || this.cachedIconKey != resolveActiveSecurityKey2 || this.cachedIconLinked != activeKey) {
         this.cachedIconStack = new ItemStack(ANSAutoBuilderMod.meBuilderCard);
         if (activeKey && resolveActiveSecurityKey2 != 0L) {
            ((ItemMECard)ANSAutoBuilderMod.meBuilderCard).setEncryptionKey(this.cachedIconStack, String.valueOf(resolveActiveSecurityKey2), "");
         }

         this.cachedIconKey = resolveActiveSecurityKey2;
         this.cachedIconLinked = activeKey;
      }

      ItemStack itemStack = this.cachedIconStack;
      this.cardSlotHovered = value >= value3 && value <= value3 + 22 && value2 >= value4 && value2 <= value4 + 22;
      if (this.cardSlotHovered) {
         Gui.drawRect(value3 + 1, value4 + 1, value3 + 21, value4 + 21, 1157627903);
      }

      RenderHelper.enableGUIStandardItemLighting();
      ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), itemStack, value3 + 3, value4 + 3);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(2896);
      String text = activeKey ? "§aПрив'язано" : "§cНе прив'язано";
      this.fontRendererObj.drawString(text, LEFT, 224, DarkPurpleStyle.TEXT_MUTED);
      String text2;
      if (!activeKey) {
         text2 = "Ключ: —";
      } else if (this.showMeKey) {
         text2 = "Ключ: §e" + resolveActiveSecurityKey2;
      } else {
         text2 = "Ключ: §7••••••••";
      }

      this.fontRendererObj.drawString(text2, LEFT, 236, DarkPurpleStyle.TEXT_MUTED);
      String text3 = ClientStatusCache.hasDeluxeStatus ? "Режим: §dDeluxe будування" : "Режим: §eЗвичайний (" + ClientStatusCache.normalBuildRadius + " бл.)";
      this.fontRendererObj.drawString(text3, LEFT, MODE_Y, DarkPurpleStyle.TEXT_PRIMARY);
      boolean flag = false;
      int value5;
      int value6;
      if (!ClientStatusCache.hasDeluxeStatus) {
         String text4 = "Купити Deluxe будування";
         int value7 = LEFT;
         int value8 = BUY_Y;
         int stringWidth = this.fontRendererObj.getStringWidth(text4);
         boolean flag2 = value >= value7 && value <= value7 + stringWidth && value2 >= value8 - 1 && value2 <= value8 + 10;
         int value9 = flag2 ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.TEXT_MUTED;
         this.fontRendererObj.drawString("§n" + text4, value7, value8, value9);
         value5 = value7 + stringWidth + 6;
         value6 = value8;
      } else {
         value5 = 154;
         value6 = MODE_Y;
      }

      String text5 = "§l?";
      int stringWidth2 = this.fontRendererObj.getStringWidth(text5);
      flag = value >= value5 - 2 && value <= value5 + stringWidth2 + 2 && value2 >= value6 - 2 && value2 <= value6 + 10;
      this.fontRendererObj.drawString(text5, value5, value6, flag ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.ACCENT_GLOW);
      if (!ModConfig.coordsCollapsed) {
         DarkPurpleStyle.drawTranslucentOrnatePanel(this.coordsPanelX, this.coordsPanelY, 138, 118);
         this.drawCenteredString(this.fontRendererObj, "Пересунути схему", this.coordsPanelX + 69 - 10, this.coordsPanelY + 8, DarkPurpleStyle.TEXT_PRIMARY);
         this.fontRendererObj.drawString("X:", this.coordsPanelX + 12, this.coordsPanelY + 28, DarkPurpleStyle.TEXT_MUTED);
         this.fontRendererObj.drawString("Y:", this.coordsPanelX + 12, this.coordsPanelY + 50, DarkPurpleStyle.TEXT_MUTED);
         this.fontRendererObj.drawString("Z:", this.coordsPanelX + 12, this.coordsPanelY + 72, DarkPurpleStyle.TEXT_MUTED);
         int value10 = this.coordsPanelX + 138 - 26;
         int value11 = this.coordsPanelY + 4;
         boolean flag3 = value >= value10 && value <= value10 + 10 && value2 >= value11 && value2 <= value11 + 10;
         Gui.drawRect(value10, value11, value10 + 10, value11 + 10, flag3 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
         Gui.drawRect(value10 + 2, value11 + 4, value10 + 8, value11 + 6, flag3 ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.TEXT_PRIMARY);
         int value12 = this.coordsPanelX + 138 - 14;
         int value13 = this.coordsPanelY + 4;
         boolean flag4 = this.draggingCoords || value >= value12 - 2 && value <= value12 + 12 && value2 >= value13 - 2 && value2 <= value13 + 12;
         int value14 = flag4 ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.ACCENT_GLOW;
         Gui.drawRect(value12, value13, value12 + 10, value13 + 10, flag4 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);

         for (byte index = 2; index <= 6; index += 4) {
            for (byte index2 = 2; index2 <= 6; index2 += 4) {
               Gui.drawRect(value12 + index, value13 + index2, value12 + index + 2, value13 + index2 + 2, value14);
            }
         }
      }

      int value15 = this.logicalW - 140;
      DarkPurpleStyle.drawTranslucentOrnatePanel(value15, 14, 134, ModConfig.coordsCollapsed ? 302 : 280);
      DarkPurpleStyle.section("Показ", value15 + 6, 26, 122);
      DarkPurpleStyle.section("Положення", value15 + 6, 108, 122);
      DarkPurpleStyle.section("Робота", value15 + 6, 190, 122);
      String text6 = "ANS AutoBuilder 1.10.2 BETA";
      String text7 = DarkPurpleStyle.frameMetrics();
      if (!text7.isEmpty()) {
         text6 += "  /  " + text7;
      }

      this.small(text6, 10);
      int badgeX = (168 + this.logicalW - 140) / 2 + 50, badgeY = this.logicalH - BADGE - 10;
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(DEVELOPER_BADGE);
      Gui.func_146110_a(badgeX, badgeY, 0.0F, 0.0F, BADGE, BADGE, BADGE, BADGE);
      GL11.glDisable(GL11.GL_BLEND);
      this.small("Розробник An1ans", badgeX + BADGE / 2 - (int)(this.fontRendererObj.getStringWidth("Розробник An1ans") * 0.375F));

      super.drawScreen(value, value2, amount);
      if (this.showWelcomeModal) {
         DarkPurpleStyle.dim(this.logicalW + 1, this.logicalH + 1);
         int min2 = Math.min(this.logicalW - 24, 412);
         int min3 = Math.min(this.logicalH - 12, 224);
         int value18 = (this.logicalW - min2) / 2;
         int value19 = (this.logicalH - min3) / 2;
         DarkPurpleStyle.drawOrnatePanel(value18, value19, min2, min3);
         this.drawCenteredString(this.fontRendererObj, "§lANS AutoBuilder 1.10.2 BETA", value18 + min2 / 2, value19 + 14, -1);
         this.drawCenteredString(this.fontRendererObj, "§fЯкщо знайшли баг або маєте ідеї щодо покращення —", value18 + min2 / 2, value19 + 34, DarkPurpleStyle.TEXT_PRIMARY);
         this.drawCenteredString(this.fontRendererObj, "§fпишіть на форум у нашому Discord:", value18 + min2 / 2, value19 + 48, DarkPurpleStyle.TEXT_PRIMARY);
         String text8 = "§9§nhttps://discord.gg/wgqgTbTrT";
         int stringWidth4 = this.fontRendererObj.getStringWidth("https://discord.gg/wgqgTbTrT");
         int value20 = value18 + (min2 - stringWidth4) / 2;
         int value21 = value19 + 66;
         boolean flag5 = value >= value20 - 4 && value <= value20 + stringWidth4 + 4 && value2 >= value21 - 2 && value2 <= value21 + 11;
         this.drawCenteredString(this.fontRendererObj, flag5 ? "§b§nhttps://discord.gg/wgqgTbTrT" : text8, value18 + min2 / 2, value21, DarkPurpleStyle.INFO);
         this.drawCenteredString(this.fontRendererObj, "§7(натисніть на посилання, щоб відкрити Discord)", value18 + min2 / 2, value19 + 80, DarkPurpleStyle.TEXT_MUTED);
         this.drawCenteredString(this.fontRendererObj, "Тема оформлення", value18 + min2 / 2, value19 + 100, DarkPurpleStyle.TEXT_PRIMARY);
         for (int ti = 0; ti < 12; ti++) {
            int[] tile = welcomeTile(ti, value18, value19, min2);
            boolean over = value >= tile[0] && value < tile[0] + tile[2] && value2 >= tile[1] && value2 < tile[1] + tile[3];
            GuiAppearance.drawTheme(DarkPurpleStyle.ORDER[ti], tile[0], tile[1], tile[2], tile[3], over);
         }
         if (this.btnWelcomeOk != null) {
            this.btnWelcomeOk.xPosition = value18 + min2 / 2 - 70;
            this.btnWelcomeOk.yPosition = value19 + min3 - 30;
            this.btnWelcomeOk.drawButton(this.mc, value, value2);
         }
      } else {
         if (this.cardSlotHovered) {
            this.renderToolTip(itemStack, value, value2);
         } else if (flag) {
            if (this.cachedModeTooltip == null || this.cachedTooltipRadius != ClientStatusCache.normalBuildRadius) {
               this.cachedTooltipRadius = ClientStatusCache.normalBuildRadius;
               this.cachedModeTooltip = Arrays.asList(
                  "§dРізниця між режимами будування:",
                  "§e• Звичайний: §fбудує лише в радіусі §e" + this.cachedTooltipRadius + " бл.§f від вас",
                  "§7  (потрібно ходити біля схеми, щоб вона будувалась)",
                  "§d• Deluxe: §fбудує всю схему на §aбудь-якій відстані",
                  "§7  (без вашої присутності поруч зі схемою)"
               );
            }

            this.func_146283_a(this.cachedModeTooltip, value, value2);
         }
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      if (this.showWelcomeModal) {
         if (value3 == 0) {
            int min2 = Math.min(this.logicalW - 24, 412);
            int min3 = Math.min(this.logicalH - 12, 224);
            int value4 = (this.logicalW - min2) / 2;
            int value5 = (this.logicalH - min3) / 2;
            int stringWidth = this.fontRendererObj.getStringWidth("https://discord.gg/wgqgTbTrT");
            int value6 = value4 + (min2 - stringWidth) / 2;
            int value7 = value5 + 66;
            if (value >= value6 - 4 && value <= value6 + stringWidth + 4 && value2 >= value7 - 2 && value2 <= value7 + 11) {
               this.openDiscordUrl();
               return;
            }

            for (int ti = 0; ti < 12; ti++) {
               int[] tile = welcomeTile(ti, value4, value5, min2);
               if (value >= tile[0] && value < tile[0] + tile[2] && value2 >= tile[1] && value2 < tile[1] + tile[3]) {
                  DarkPurpleStyle.select(DarkPurpleStyle.ORDER[ti]);
                  return;
               }
            }

            if (this.btnWelcomeOk != null && this.btnWelcomeOk.mousePressed(this.mc, value, value2)) {
               this.btnWelcomeOk.func_146113_a(this.mc.getSoundHandler());
               ModConfig.saveWelcomeNoticeShown(true);
               this.showWelcomeModal = false;
            }
         }
      } else {
         if (value3 == 0 && !ModConfig.coordsCollapsed) {
            int value8 = this.coordsPanelX + 138 - 26;
            int value9 = this.coordsPanelY + 4;
            if (value >= value8 && value <= value8 + 10 && value2 >= value9 && value2 <= value9 + 10) {
               ModConfig.saveCoordsCollapsed(true);
               this.pendingReinit = true;
               return;
            }

            int value10 = this.coordsPanelX + 138 - 16;
            int value11 = this.coordsPanelY + 2;
            boolean flag = value >= value10 && value <= this.coordsPanelX + 138 && value2 >= value11 && value2 <= this.coordsPanelY + 18;
            boolean flag2 = value >= this.coordsPanelX && value <= this.coordsPanelX + 138 && value2 >= this.coordsPanelY && value2 <= this.coordsPanelY + 18;
            if (flag || flag2) {
               this.draggingCoords = true;
               this.dragOffsetX = value - this.coordsPanelX;
               this.dragOffsetY = value2 - this.coordsPanelY;
               return;
            }
         }

         super.mouseClicked(value, value2, value3);
         if (value3 == 0 && !ClientStatusCache.hasDeluxeStatus) {
            String text = "Купити Deluxe будування";
            int value12 = LEFT;
            int value13 = BUY_Y;
            int stringWidth2 = this.fontRendererObj.getStringWidth(text);
            if (value >= value12 && value <= value12 + stringWidth2 && value2 >= value13 - 1 && value2 <= value13 + 10) {
               this.openDonateUrl();
            }
         }
      }
   }

   protected void mouseClickMove(int value, int value2, int value3, long value4) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      if (this.draggingCoords && value3 == 0) {
         this.coordsPanelX = value - this.dragOffsetX;
         this.coordsPanelY = value2 - this.dragOffsetY;
         this.clampCoordsPanel();
      }

      super.mouseClickMove(value, value2, value3, value4);
   }

   protected void mouseMovedOrUp(int value, int value2, int value3) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      if (this.draggingCoords && value3 == 0) {
         this.draggingCoords = false;
         ModConfig.saveCoordsPanelPos(this.coordsPanelX, this.coordsPanelY);
         this.initGui();
      }

      super.mouseMovedOrUp(value, value2, value3);
   }

   protected void keyTyped(char character, int value) {
      if (!this.showWelcomeModal) {
         if (this.cardSlotHovered && value == 30) {
            this.tryAddCardToNEIBookmarks();
         } else {
            super.keyTyped(character, value);
         }
      } else {
         if (value == 1 || value == 28) {
            ModConfig.saveWelcomeNoticeShown(true);
            this.showWelcomeModal = false;
         }
      }
   }

   private void tryAddCardToNEIBookmarks() {
      try {
         ItemStack itemStack = new ItemStack(ANSAutoBuilderMod.meBuilderCard);
         Class class2 = Class.forName("codechicken.nei.LayoutManager");
         Object get2 = class2.getField("bookmarkPanel").get(null);
         if (get2 != null) {
            try {
               get2.getClass().getMethod("addOrRemoveItem", ItemStack.class).invoke(get2, itemStack);
            } catch (NoSuchMethodException noSuchMethodException) {
               try {
                  get2.getClass().getMethod("addItem", ItemStack.class).invoke(get2, itemStack);
               } catch (NoSuchMethodException noSuchMethodException2) {
                  get2.getClass().getMethod("addItem", ItemStack.class, boolean.class).invoke(get2, itemStack, true);
               }
            }

            if (this.mc.thePlayer != null) {
               this.mc.thePlayer.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Карту оновлено в закладках NEI!"));
            }
         }
      } catch (Throwable throwable) {
         if (this.mc.thePlayer != null) {
            this.mc
               .thePlayer
               .addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Знайдіть §d" + new ItemStack(com.ans.autobuilder.ANSAutoBuilderMod.meBuilderCard).getDisplayName() + "§f у NEI та натисніть §aA§f для закладки."));
         }
      }
   }

   private void openDonateUrl() {
      try {
         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("https://pfp-project.com/donate"));
         }
      } catch (Throwable throwable) {
      }
   }

   private void openDiscordUrl() {
      try {
         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("https://discord.gg/wgqgTbTrT"));
         }
      } catch (Throwable throwable) {
      }

      if (this.mc != null && this.mc.thePlayer != null) {
         ChatComponentText chatComponentText = new ChatComponentText("§b§nhttps://discord.gg/wgqgTbTrT");
         chatComponentText.setChatStyle(new ChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/wgqgTbTrT")));
         ChatComponentText chatComponentText2 = new ChatComponentText("§d[ANS AutoBuilder]§f Форум Discord: ");
         chatComponentText2.appendSibling(chatComponentText);
         this.mc.thePlayer.addChatMessage(chatComponentText2);
      }
   }

   private int statusTicks;
   public void updateScreen() {
      if (this.btnAdmin != null) {
         this.btnAdmin.visible = PacketHubState.last.admin;
      }
      if(statusTicks++%100==0 && mc.thePlayer!=null)
         PacketHandler.INSTANCE.sendToServer(new com.ans.autobuilder.network.PacketRequestStatus());
      if (++this.pollTicks % 40 == 0 && ClientStatusCache.buildActive) {
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      }

      if (this.pendingReinit) {
         this.pendingReinit = false;
         this.initGui();
      } else {
         super.updateScreen();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}




