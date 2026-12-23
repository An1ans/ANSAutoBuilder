package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.ANSAutoBuilderMod;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.item.ItemMECard;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketBindCard;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketStopAutoBuild;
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
import net.minecraft.event.ClickEvent$Action;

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
   private static final int COORDS_W = 138;
   private static final int COORDS_H = 118;
   private int coordsPanelX;
   private int coordsPanelY;
   private boolean draggingCoords = false;
   private boolean pendingReinit = false;
   private boolean showWelcomeModal = false;
   private static final ResourceLocation ANS_BANANA_BADGE = new ResourceLocation("ansautobuilder", "textures/gui/ans_banana_badge.png");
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

   public static void setActiveTransforms(SchematicWorld var0, String var1) {
      trackedSchematic = var0;
      activeTransforms.clear();
      if (var1 != null && !var1.isEmpty()) {
         String[] var2 = var1.split(";");

         for (int var3 = 0; var3 < var2.length; var3++) {
            String var4 = var2[var3].trim();
            if (!var4.isEmpty()) {
               activeTransforms.add(var4);
            }
         }
      }
   }

   private static void ensureTracked(SchematicWorld var0) {
      if (var0 != trackedSchematic) {
         trackedSchematic = var0;
         activeTransforms.clear();
      }
   }

   public static void recordTransform(SchematicWorld var0, String var1) {
      ensureTracked(var0);
      int var2 = activeTransforms.size();
      if (var1.startsWith("F")) {
         if (var2 >= 1 && var1.equals(activeTransforms.get(var2 - 1))) {
            activeTransforms.remove(var2 - 1);
            return;
         }
      } else if (var1.startsWith("R")
         && var2 >= 3
         && var1.equals(activeTransforms.get(var2 - 1))
         && var1.equals(activeTransforms.get(var2 - 2))
         && var1.equals(activeTransforms.get(var2 - 3))) {
         activeTransforms.remove(var2 - 1);
         activeTransforms.remove(var2 - 2);
         activeTransforms.remove(var2 - 3);
         return;
      }

      activeTransforms.add(var1);
   }

   private static String getActiveTransformsString(SchematicWorld var0) {
      ensureTracked(var0);
      if (activeTransforms.isEmpty()) {
         return "";
      } else {
         StringBuilder var1 = new StringBuilder();

         for (int var2 = 0; var2 < activeTransforms.size(); var2++) {
            if (var2 > 0) {
               var1.append(';');
            }

            var1.append(activeTransforms.get(var2));
         }

         return var1.toString();
      }
   }

   public GuiStyledControl(GuiScreen var1) {
      super(var1);
      this.showWelcomeModal = !ModConfig.welcomeNoticeShown;
   }

   public void func_73866_w_() {
      this.uiScale = Math.min(DarkPurpleStyle.scalePercent / 100.0F, Math.min(this.field_146294_l / 464.0F, this.field_146295_m / 322.0F));
      this.logicalW = (int)(this.field_146294_l / this.uiScale);
      this.logicalH = (int)(this.field_146295_m / this.uiScale);
      super.func_73866_w_();
      this.field_146292_n.clear();
      SchematicWorld var1 = ClientProxy.schematic;
      boolean var2 = var1 != null;
      byte var3 = 12;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(609, 12, 254, 150, 18, "AI Studio   BETA", true));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(14, var3, 42, 150, 20, "Матеріали", false));
      this.btnPrinter = new DarkPurpleStyle.StyledButton(
         15, var3, 80, 150, 20, "Принтер: " + (SchematicPrinter.INSTANCE.isPrinting() ? "УВІМК." : "ВИМК."), false
      );
      this.field_146292_n.add(this.btnPrinter);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(16, var3 + 26, 116, 124, 22, "Вставити з руки", false));
      this.btnToggleKey = new DarkPurpleStyle.StyledButton(20, var3, 166, 150, 16, this.showMeKey ? "Сховати ключ" : "Показати ключ", false);
      this.field_146292_n.add(this.btnToggleKey);
      DarkPurpleStyle.StyledButton var4 = new DarkPurpleStyle.StyledButton(17, var3, 186, 150, 22, "Почати будівництво", true);
      var4.field_146124_l = var2;
      this.field_146292_n.add(var4);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(28, var3 + 128, 22, 22, 16, "⚙", false));
      this.btnWelcomeOk = new DarkPurpleStyle.StyledButton(98, this.logicalW / 2 - 70, this.logicalH / 2 + 44, 140, 22, "§lПрийняти", true);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(21, var3, 213, 52, 16, "Схеми", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(29, var3 + 56, 213, 94, 16, "Пресети GT §e(BETA)", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(22, var3, 233, 73, 16, "Створити", false));
      DarkPurpleStyle.StyledButton var5 = new DarkPurpleStyle.StyledButton(27, var3 + 77, 233, 73, 16, "Редактор", false);
      var5.field_146124_l = var2;
      this.field_146292_n.add(var5);
      this.coordsPanelX = ModConfig.coordsPanelX >= 0 ? ModConfig.coordsPanelX : (this.logicalW - 138) / 2;
      this.coordsPanelY = ModConfig.coordsPanelY >= 0 ? ModConfig.coordsPanelY : 16;
      this.clampCoordsPanel();
      this.numericX = new GuiNumericField(this.field_146289_q, 9001, this.coordsPanelX + 28, this.coordsPanelY + 24, 92, 18);
      this.numericY = new GuiNumericField(this.field_146289_q, 9002, this.coordsPanelX + 28, this.coordsPanelY + 46, 92, 18);
      this.numericZ = new GuiNumericField(this.field_146289_q, 9003, this.coordsPanelX + 28, this.coordsPanelY + 68, 92, 18);
      this.setMinMax(this.numericX);
      this.setMinMax(this.numericY);
      this.setMinMax(this.numericZ);
      if (var2) {
         this.numericX.setValue(var1.position.x);
         this.numericY.setValue(var1.position.y);
         this.numericZ.setValue(var1.position.z);
      }

      if (!ModConfig.coordsCollapsed) {
         this.field_146292_n.add(this.numericX);
         this.field_146292_n.add(this.numericY);
         this.field_146292_n.add(this.numericZ);
         DarkPurpleStyle.StyledButton var6 = new DarkPurpleStyle.StyledButton(
            1, this.coordsPanelX + 12, this.coordsPanelY + 92, 114, 20, "Зберегти координати", false
         );
         var6.field_146124_l = var2;
         this.field_146292_n.add(var6);
      }

      int var9 = this.logicalW - 134;
      byte var7 = 20;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, var9, var7, 122, 18, "Вивантажити", false));
      this.btnLayerMode = new DarkPurpleStyle.StyledButton(3, var9, var7 + 22, 122, 18, var2 && var1.isRenderingLayer ? "ШАР" : "УСІ", false);
      this.field_146292_n.add(this.btnLayerMode);
      this.nfLayer = new GuiNumericField(this.field_146289_q, 9004, var9, var7 + 44, 122, 18);
      this.nfLayer.setMinimum(0);
      this.nfLayer.setMaximum(var2 ? Math.max(0, var1.func_72800_K() - 1) : 255);
      if (var2) {
         this.nfLayer.setValue(var1.renderingLayer);
      }

      this.nfLayer.setEnabled(var2 && var1.isRenderingLayer);
      this.field_146292_n.add(this.nfLayer);
      this.btnHide = new DarkPurpleStyle.StyledButton(4, var9, var7 + 86, 122, 18, var2 && var1.isRendering ? "Приховати" : "Показати", false);
      this.field_146292_n.add(this.btnHide);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(5, var9, var7 + 108, 122, 18, "Пересунути сюди", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(6, var9 + 54, var7 + 132, 68, 18, "Віддзерк.", false));
      this.btnFlipX = new DarkPurpleStyle.StyledButton(7, var9, var7 + 132, 17, 18, "X", false);
      this.btnFlipY = new DarkPurpleStyle.StyledButton(8, var9 + 18, var7 + 132, 17, 18, "Y", false);
      this.btnFlipZ = new DarkPurpleStyle.StyledButton(9, var9 + 36, var7 + 132, 17, 18, "Z", false);
      this.field_146292_n.add(this.btnFlipX);
      this.field_146292_n.add(this.btnFlipY);
      this.field_146292_n.add(this.btnFlipZ);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(10, var9 + 54, var7 + 154, 68, 18, "Повернути", false));
      this.btnRotX = new DarkPurpleStyle.StyledButton(11, var9, var7 + 154, 17, 18, "X", false);
      this.btnRotY = new DarkPurpleStyle.StyledButton(12, var9 + 18, var7 + 154, 17, 18, "Y", false);
      this.btnRotZ = new DarkPurpleStyle.StyledButton(13, var9 + 36, var7 + 154, 17, 18, "Z", false);
      this.field_146292_n.add(this.btnRotX);
      this.field_146292_n.add(this.btnRotY);
      this.field_146292_n.add(this.btnRotZ);
      this.btnGizmo = new DarkPurpleStyle.StyledButton(
         23, var9, var7 + 178, 122, 18, "Гізмо: " + (ClientStatusCache.gizmoEnabled ? "§aУВІМК." : "ВИМК."), false
      );
      this.field_146292_n.add(this.btnGizmo);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(24, var9, var7 + 200, 122, 18, "Проєкти / Завдання", false));
      if (ModConfig.coordsCollapsed) {
         DarkPurpleStyle.StyledButton var8 = new DarkPurpleStyle.StyledButton(25, var9, var7 + 222, 100, 18, "Зберегти коорд.", false);
         var8.field_146124_l = var2;
         this.field_146292_n.add(var8);
         this.field_146292_n.add(new DarkPurpleStyle.StyledButton(26, var9 + 102, var7 + 222, 20, 18, "▲", false));
         this.field_146292_n.add(new DarkPurpleStyle.StyledButton(19, var9, var7 + 244, 122, 18, "Готово", false));
      } else {
         this.field_146292_n.add(new DarkPurpleStyle.StyledButton(19, var9, var7 + 222, 122, 18, "Готово", false));
      }

      this.refreshAxisLabels();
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

   private void setMinMax(GuiNumericField var1) {
      var1.setMinimum(-30000000);
      var1.setMaximum(30000000);
   }

   private void refreshAxisLabels() {
      this.btnFlipX.field_146126_j = this.flipAxis == 0 ? "§aX" : "X";
      this.btnFlipY.field_146126_j = this.flipAxis == 1 ? "§aY" : "Y";
      this.btnFlipZ.field_146126_j = this.flipAxis == 2 ? "§aZ" : "Z";
      this.btnRotX.field_146126_j = this.rotateAxis == 0 ? "§aX" : "X";
      this.btnRotY.field_146126_j = this.rotateAxis == 1 ? "§aY" : "Y";
      this.btnRotZ.field_146126_j = this.rotateAxis == 2 ? "§aZ" : "Z";
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         if (var1.field_146127_k == 609) {
            BuilderHub.studio();
         } else {
            SchematicWorld var2 = ClientProxy.schematic;
            if (var1.field_146127_k == this.numericX.field_146127_k && var2 != null) {
               var2.position.x = this.numericX.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (var1.field_146127_k == this.numericY.field_146127_k && var2 != null) {
               var2.position.y = this.numericY.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (var1.field_146127_k == this.numericZ.field_146127_k && var2 != null) {
               var2.position.z = this.numericZ.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else if (var1.field_146127_k == this.nfLayer.field_146127_k && var2 != null) {
               var2.renderingLayer = this.nfLayer.getValue();
               RendererSchematicGlobal.INSTANCE.refresh();
               SchematicPrinter.INSTANCE.refresh();
            } else {
               switch (var1.field_146127_k) {
                  case 1:
                     if (var2 != null) {
                        var2.position.x = this.numericX.getValue();
                        var2.position.y = this.numericY.getValue();
                        var2.position.z = this.numericZ.getValue();
                        ModConfig.saveSchematicCoords(var2.name, var2.position.x, var2.position.y, var2.position.z, getActiveTransformsString(var2));
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                        if (this.field_146297_k.field_71439_g != null) {
                           this.field_146297_k
                              .field_71439_g
                              .func_145747_a(
                                 new ChatComponentText(
                                    "§a[ANS AutoBuilder]§f Координати схеми збережено: " + var2.position.x + ", " + var2.position.y + ", " + var2.position.z
                                 )
                              );
                        }
                     }
                     break;
                  case 2:
                     if (var2 != null) {
                        ModConfig.clearSchematicCoords(var2.name);
                     }

                     setActiveTransforms(null, "");
                     Schematica.proxy.unloadSchematic();
                     SchematicEditorState.clearScene();
                     MultiblockHighlighter.invalidate();
                     this.field_146297_k.func_147108_a(this.parentScreen);
                     break;
                  case 3:
                     if (var2 != null) {
                        var2.isRenderingLayer = !var2.isRenderingLayer;
                        this.btnLayerMode.field_146126_j = var2.isRenderingLayer ? "ШАР" : "УСІ";
                        this.nfLayer.setEnabled(var2.isRenderingLayer);
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                     }
                     break;
                  case 4:
                     if (var2 != null) {
                        var2.toggleRendering();
                        this.btnHide.field_146126_j = var2.isRendering ? "Приховати" : "Показати";
                     }
                     break;
                  case 5:
                     if (var2 != null) {
                        ClientProxy.moveSchematicToPlayer(var2);
                        this.numericX.setValue(var2.position.x);
                        this.numericY.setValue(var2.position.y);
                        this.numericZ.setValue(var2.position.z);
                        RendererSchematicGlobal.INSTANCE.refresh();
                        SchematicPrinter.INSTANCE.refresh();
                     }
                     break;
                  case 6:
                     if (var2 != null) {
                        ForgeDirection var5 = this.flipAxis == 0 ? ForgeDirection.EAST : (this.flipAxis == 1 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                        if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
                           SchematicEditorState.flipSelected(var5);
                        } else {
                           var2.flip(var5);
                           recordTransform(var2, this.flipAxis == 0 ? "FX" : (this.flipAxis == 1 ? "FY" : "FZ"));
                           RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var2);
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
                     if (var2 != null) {
                        ForgeDirection var4 = this.rotateAxis == 0 ? ForgeDirection.EAST : (this.rotateAxis == 1 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                        if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
                           SchematicEditorState.rotateSelected(var4);
                        } else {
                           var2.rotate(var4);
                           recordTransform(var2, this.rotateAxis == 0 ? "RX" : (this.rotateAxis == 1 ? "RY" : "RZ"));
                           RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var2);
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
                     this.field_146297_k.func_147108_a(new GuiStyledMaterials(this));
                     break;
                  case 15:
                     SchematicPrinter.INSTANCE.togglePrinting();
                     this.btnPrinter.field_146126_j = "Принтер: " + (SchematicPrinter.INSTANCE.isPrinting() ? "УВІМК." : "ВИМК.");
                     break;
                  case 16:
                     PacketHandler.INSTANCE.sendToServer(new PacketBindCard());
                     break;
                  case 17:
                     if (var2 != null) {
                        SchematicaHelper.CollectResult var3 = SchematicaHelper.collectBlocksWithStats();
                        this.field_146297_k.func_147108_a(new GuiAutoBuildConfirm(this, var3));
                     }
                     break;
                  
                  case 19:
                     this.field_146297_k.func_147108_a(this.parentScreen);
                     break;
                  case 20:
                     this.showMeKey = !this.showMeKey;
                     this.btnToggleKey.field_146126_j = this.showMeKey ? "Сховати ключ" : "Показати ключ";
                     break;
                  case 21:
                     this.field_146297_k.func_147108_a(new GuiMultiFormatLoad(this));
                     break;
                  case 22:
                     this.field_146297_k.func_147108_a(new GuiStyledSave(this));
                     break;
                  case 23:
                     ClientStatusCache.gizmoEnabled = !ClientStatusCache.gizmoEnabled;
                     this.btnGizmo.field_146126_j = "Гізмо: " + (ClientStatusCache.gizmoEnabled ? "§aУВІМК." : "ВИМК.");
                     if (ClientStatusCache.gizmoEnabled && this.field_146297_k.field_71439_g != null) {
                        this.field_146297_k
                           .field_71439_g
                           .func_145747_a(new ChatComponentText("§d[Гізмо]§f Закрийте меню і наведіть на осі X/Y/Z: ЛКМ/Колесо = рух, ПКМ = поворот."));
                     }
                     break;
                  case 24:
                     this.field_146297_k.func_147108_a(new GuiTaskManager(this));
                     break;
                  case 25:
                     if (var2 != null) {
                        ModConfig.saveSchematicCoords(var2.name, var2.position.x, var2.position.y, var2.position.z, getActiveTransformsString(var2));
                        if (this.field_146297_k.field_71439_g != null) {
                           this.field_146297_k
                              .field_71439_g
                              .func_145747_a(
                                 new ChatComponentText(
                                    "§a[ANS AutoBuilder]§f Координати схеми збережено: " + var2.position.x + ", " + var2.position.y + ", " + var2.position.z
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
                     this.field_146297_k.func_147108_a(new GuiSchematicEditor(this));
                     break;
                  case 28:
                     this.field_146297_k.func_147108_a(new GuiSettings(this));
                     break;
                  case 29:
                     this.field_146297_k.func_147108_a(new GuiGtnhPresets(this));
               }
            }
         }
      }
   }

   public static boolean hasActiveKey(EntityPlayer var0) {
      if (ClientStatusCache.hasSyncedKey) {
         return true;
      } else {
         if (var0 != null) {
            for (int var1 = 0; var1 < var0.field_71071_by.field_70462_a.length; var1++) {
               ItemStack var2 = var0.field_71071_by.field_70462_a[var1];
               if (var2 != null && var2.func_77973_b() instanceof ItemMECard && ItemMECard.isLinked(var2)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static long resolveActiveSecurityKey(EntityPlayer var0) {
      if (ClientStatusCache.hasSyncedKey) {
         return ClientStatusCache.syncedMeKey;
      } else {
         if (var0 != null) {
            for (int var1 = 0; var1 < var0.field_71071_by.field_70462_a.length; var1++) {
               ItemStack var2 = var0.field_71071_by.field_70462_a[var1];
               if (var2 != null && var2.func_77973_b() instanceof ItemMECard && ItemMECard.isLinked(var2)) {
                  return ItemMECard.getParsedKey(var2);
               }
            }
         }

         return 0L;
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
      DarkPurpleStyle.drawTranslucentOrnatePanel(6, 18, 162, 291);
      this.field_146289_q.func_78276_b("Матеріали", 12, 28, -1906448);
      this.field_146289_q.func_78276_b("Принтер", 12, 66, -1906448);
      this.field_146289_q.func_78276_b("МЄ Карта", 12, 104, -1906448);
      byte var4 = 12;
      byte var5 = 116;
      Gui.func_73734_a(var4, var5, var4 + 22, var5 + 22, -1726869732);
      Gui.func_73734_a(var4, var5, var4 + 22, var5 + 1, DarkPurpleStyle.BORDER_PURPLE);
      Gui.func_73734_a(var4, var5 + 21, var4 + 22, var5 + 22, DarkPurpleStyle.BORDER_PURPLE);
      Gui.func_73734_a(var4, var5, var4 + 1, var5 + 22, DarkPurpleStyle.BORDER_PURPLE);
      Gui.func_73734_a(var4 + 21, var5, var4 + 22, var5 + 22, DarkPurpleStyle.BORDER_PURPLE);
      long var6 = resolveActiveSecurityKey(this.field_146297_k.field_71439_g);
      boolean var8 = ClientStatusCache.hasSyncedKey || var6 != 0L || hasActiveKey(this.field_146297_k.field_71439_g);
      if (this.cachedIconStack == null || this.cachedIconKey != var6 || this.cachedIconLinked != var8) {
         this.cachedIconStack = new ItemStack(ANSAutoBuilderMod.meBuilderCard);
         if (var8 && var6 != 0L) {
            ((ItemMECard)ANSAutoBuilderMod.meBuilderCard).setEncryptionKey(this.cachedIconStack, String.valueOf(var6), "");
         }

         this.cachedIconKey = var6;
         this.cachedIconLinked = var8;
      }

      ItemStack var9 = this.cachedIconStack;
      this.cardSlotHovered = var1 >= var4 && var1 <= var4 + 22 && var2 >= var5 && var2 <= var5 + 22;
      if (this.cardSlotHovered) {
         Gui.func_73734_a(var4 + 1, var5 + 1, var4 + 21, var5 + 21, 1157627903);
      }

      RenderHelper.func_74520_c();
      ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var9, var4 + 3, var5 + 3);
      RenderHelper.func_74518_a();
      GL11.glDisable(2896);
      String var10 = var8 ? "§aПрив'язано" : "§cНе прив'язано";
      this.field_146289_q.func_78276_b(var10, 12, 142, -7035976);
      String var11;
      if (!var8) {
         var11 = "Ключ: —";
      } else if (this.showMeKey) {
         var11 = "Ключ: §e" + var6;
      } else {
         var11 = "Ключ: §7••••••••";
      }

      this.field_146289_q.func_78276_b(var11, 12, 154, -7035976);
      String var12 = ClientStatusCache.hasDeluxeStatus ? "Режим: §dDeluxe будування" : "Режим: §eЗвичайний (" + ClientStatusCache.normalBuildRadius + " бл.)";
      this.field_146289_q.func_78276_b(var12, 12, 279, -1906448);
      boolean var13 = false;
      int var14;
      short var15;
      if (!ClientStatusCache.hasDeluxeStatus) {
         String var16 = "Купити Deluxe будування";
         byte var17 = 12;
         short var18 = 292;
         int var19 = this.field_146289_q.func_78256_a(var16);
         boolean var20 = var1 >= var17 && var1 <= var17 + var19 && var2 >= var18 - 1 && var2 <= var18 + 10;
         int var21 = var20 ? -10929 : -4487428;
         this.field_146289_q.func_78276_b("§n" + var16, var17, var18, var21);
         var14 = var17 + var19 + 6;
         var15 = var18;
      } else {
         var14 = 154;
         var15 = 279;
      }

      String var35 = "§l?";
      int var36 = this.field_146289_q.func_78256_a(var35);
      var13 = var1 >= var14 - 2 && var1 <= var14 + var36 + 2 && var2 >= var15 - 2 && var2 <= var15 + 10;
      this.field_146289_q.func_78276_b(var35, var14, var15, var13 ? -10929 : -6456600);
      if (!ModConfig.coordsCollapsed) {
         DarkPurpleStyle.drawTranslucentOrnatePanel(this.coordsPanelX, this.coordsPanelY, 138, 118);
         this.func_73732_a(this.field_146289_q, "Пересунути схему", this.coordsPanelX + 69 - 10, this.coordsPanelY + 8, -1906448);
         this.field_146289_q.func_78276_b("X:", this.coordsPanelX + 12, this.coordsPanelY + 28, -7035976);
         this.field_146289_q.func_78276_b("Y:", this.coordsPanelX + 12, this.coordsPanelY + 50, -7035976);
         this.field_146289_q.func_78276_b("Z:", this.coordsPanelX + 12, this.coordsPanelY + 72, -7035976);
         int var37 = this.coordsPanelX + 138 - 26;
         int var39 = this.coordsPanelY + 4;
         boolean var41 = var1 >= var37 && var1 <= var37 + 10 && var2 >= var39 && var2 <= var39 + 10;
         Gui.func_73734_a(var37, var39, var37 + 10, var39 + 10, var41 ? -1437982086 : 1713446192);
         Gui.func_73734_a(var37 + 2, var39 + 4, var37 + 8, var39 + 6, var41 ? -1726149 : -1906448);
         int var43 = this.coordsPanelX + 138 - 14;
         int var22 = this.coordsPanelY + 4;
         boolean var23 = this.draggingCoords || var1 >= var43 - 2 && var1 <= var43 + 12 && var2 >= var22 - 2 && var2 <= var22 + 12;
         int var24 = var23 ? -1726149 : DarkPurpleStyle.ACCENT_GLOW;
         Gui.func_73734_a(var43, var22, var43 + 10, var22 + 10, var23 ? -1438962845 : 1713446192);

         for (byte var25 = 2; var25 <= 6; var25 += 4) {
            for (byte var26 = 2; var26 <= 6; var26 += 4) {
               Gui.func_73734_a(var43 + var25, var22 + var26, var43 + var25 + 2, var22 + var26 + 2, var24);
            }
         }
      }

      int var38 = this.logicalW - 140;
      DarkPurpleStyle.drawTranslucentOrnatePanel(var38, 14, 134, ModConfig.coordsCollapsed ? 276 : 254);
      this.func_73732_a(this.field_146289_q, "Операції", var38 + 67, 92, -7035976);
      String var40 = "ANS AutoBuilder 5.3.0 BETA  /  An1ans";
      String var42 = DarkPurpleStyle.frameMetrics();
      if (!var42.isEmpty()) {
         var40 = var42 + "  /  " + var40;
      }

      GL11.glPushMatrix();
      float var44 = 0.75F;
      GL11.glScalef(var44, var44, 1.0F);
      int var45 = this.field_146289_q.func_78256_a(var40);
      int var46 = (int)((this.logicalW - 22) / var44) - var45;
      int var47 = (int)((this.logicalH - 10) / var44);
      this.field_146289_q.func_78276_b(var40, var46, var47, -859982383);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.95F);
      this.field_146297_k.func_110434_K().func_110577_a(ANS_BANANA_BADGE);
      Gui.func_146110_a(this.logicalW - 19, this.logicalH - 14, 0.0F, 0.0F, 12, 12, 12.0F, 12.0F);
      GL11.glDisable(GL11.GL_BLEND);
      GL11.glPopMatrix();

      

      super.func_73863_a(var1, var2, var3);
      if (this.showWelcomeModal) {
         Gui.func_73734_a(0, 0, this.logicalW, this.logicalH, -871692270);
         int var49 = Math.min(this.logicalW - 24, 412);
         int var51 = Math.min(this.logicalH - 12, 224);
         int var52 = (this.logicalW - var49) / 2;
         int var28 = (this.logicalH - var51) / 2;
         DarkPurpleStyle.drawOrnatePanel(var52, var28, var49, var51);
         Gui.func_73734_a(var52 + 2, var28 + 2, var52 + var49 - 2, var28 + 4, -6467875);
         this.func_73732_a(this.field_146289_q, "§b§lANS AutoBuilder 5.3.0 BETA", var52 + var49 / 2, var28 + 14, -1);
         this.func_73732_a(this.field_146289_q, "§fЯкщо знайшли баг або маєте ідеї щодо покращення —", var52 + var49 / 2, var28 + 34, -1315856);
         this.func_73732_a(this.field_146289_q, "§fпишіть на форум у нашому Discord:", var52 + var49 / 2, var28 + 48, -1315856);
         String var29 = "§9§nhttps://discord.gg/wgqgTbTrT";
         int var30 = this.field_146289_q.func_78256_a("https://discord.gg/wgqgTbTrT");
         int var31 = var52 + (var49 - var30) / 2;
         int var32 = var28 + 66;
         boolean var33 = var1 >= var31 - 4 && var1 <= var31 + var30 + 4 && var2 >= var32 - 2 && var2 <= var32 + 11;
         this.func_73732_a(this.field_146289_q, var33 ? "§b§nhttps://discord.gg/wgqgTbTrT" : var29, var52 + var49 / 2, var32, var33 ? -10040065 : -11167233);
         this.func_73732_a(this.field_146289_q, "§7(натисніть на посилання, щоб відкрити Discord)", var52 + var49 / 2, var28 + 80, -7035976);
         this.func_73732_a(this.field_146289_q, "§dОберіть тему оформлення:", var52 + var49 / 2, var28 + 100, -1906448);
         int tCols = 5;
         int tGap = 4;
         int tW = (var49 - 24 - tGap * (tCols - 1)) / tCols;
         int tH = 18;
         int tCount = Math.min(10, DarkPurpleStyle.names.length);
         for (int ti = 0; ti < tCount; ti++) {
            int tx = var52 + 12 + (ti % tCols) * (tW + tGap);
            int ty = var28 + 114 + (ti / tCols) * (tH + 4);
            boolean tSel = DarkPurpleStyle.theme == ti;
            boolean tHov = var1 >= tx && var1 < tx + tW && var2 >= ty && var2 < ty + tH;
            Gui.func_73734_a(tx, ty, tx + tW, ty + tH, tSel ? DarkPurpleStyle.ACCENT_GLOW : (tHov ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG));
            Gui.func_73734_a(tx + 1, ty + 1, tx + tW - 1, ty + tH - 1, tSel ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.PANEL_BG);
            String tName = this.field_146289_q.func_78269_a(DarkPurpleStyle.names[ti], tW - 6);
            this.func_73732_a(this.field_146289_q, tName, tx + tW / 2, ty + 5, tSel ? -1 : -1906448);
         }
         if (this.btnWelcomeOk != null) {
            this.btnWelcomeOk.field_146128_h = var52 + var49 / 2 - 70;
            this.btnWelcomeOk.field_146129_i = var28 + var51 - 30;
            this.btnWelcomeOk.func_146112_a(this.field_146297_k, var1, var2);
         }
      } else {
         if (this.cardSlotHovered) {
            this.func_146285_a(var9, var1, var2);
         } else if (var13) {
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

            this.func_146283_a(this.cachedModeTooltip, var1, var2);
         }
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      if (this.showWelcomeModal) {
         if (var3 == 0) {
            int var14 = Math.min(this.logicalW - 24, 412);
            int var16 = Math.min(this.logicalH - 12, 224);
            int var18 = (this.logicalW - var14) / 2;
            int var20 = (this.logicalH - var16) / 2;
            int var21 = this.field_146289_q.func_78256_a("https://discord.gg/wgqgTbTrT");
            int var22 = var18 + (var14 - var21) / 2;
            int var10 = var20 + 66;
            if (var1 >= var22 - 4 && var1 <= var22 + var21 + 4 && var2 >= var10 - 2 && var2 <= var10 + 11) {
               this.openDiscordUrl();
               return;
            }

            int tCols = 5;
            int tGap = 4;
            int tW = (var14 - 24 - tGap * (tCols - 1)) / tCols;
            int tH = 18;
            int tCount = Math.min(10, DarkPurpleStyle.names.length);
            for (int ti = 0; ti < tCount; ti++) {
               int tx = var18 + 12 + (ti % tCols) * (tW + tGap);
               int ty = var20 + 114 + (ti / tCols) * (tH + 4);
               if (var1 >= tx && var1 < tx + tW && var2 >= ty && var2 < ty + tH) {
                  DarkPurpleStyle.select(ti);
                  DarkPurpleStyle.save();
                  return;
               }
            }

            if (this.btnWelcomeOk != null && this.btnWelcomeOk.func_146116_c(this.field_146297_k, var1, var2)) {
               this.btnWelcomeOk.func_146113_a(this.field_146297_k.func_147118_V());
               ModConfig.saveWelcomeNoticeShown(true);
               this.showWelcomeModal = false;
            }
         }
      } else {
         if (var3 == 0 && !ModConfig.coordsCollapsed) {
            int var4 = this.coordsPanelX + 138 - 26;
            int var5 = this.coordsPanelY + 4;
            if (var1 >= var4 && var1 <= var4 + 10 && var2 >= var5 && var2 <= var5 + 10) {
               ModConfig.saveCoordsCollapsed(true);
               this.pendingReinit = true;
               return;
            }

            int var6 = this.coordsPanelX + 138 - 16;
            int var7 = this.coordsPanelY + 2;
            boolean var8 = var1 >= var6 && var1 <= this.coordsPanelX + 138 && var2 >= var7 && var2 <= this.coordsPanelY + 18;
            boolean var9 = var1 >= this.coordsPanelX && var1 <= this.coordsPanelX + 138 && var2 >= this.coordsPanelY && var2 <= this.coordsPanelY + 18;
            if (var8 || var9) {
               this.draggingCoords = true;
               this.dragOffsetX = var1 - this.coordsPanelX;
               this.dragOffsetY = var2 - this.coordsPanelY;
               return;
            }
         }

         super.func_73864_a(var1, var2, var3);
         if (var3 == 0 && !ClientStatusCache.hasDeluxeStatus) {
            String var13 = "Купити Deluxe будування";
            byte var15 = 12;
            short var17 = 292;
            int var19 = this.field_146289_q.func_78256_a(var13);
            if (var1 >= var15 && var1 <= var15 + var19 && var2 >= var17 - 1 && var2 <= var17 + 10) {
               this.openDonateUrl();
            }
         }
      }
   }

   protected void func_146273_a(int var1, int var2, int var3, long var4) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      if (this.draggingCoords && var3 == 0) {
         this.coordsPanelX = var1 - this.dragOffsetX;
         this.coordsPanelY = var2 - this.dragOffsetY;
         this.clampCoordsPanel();
      }

      super.func_146273_a(var1, var2, var3, var4);
   }

   protected void func_146286_b(int var1, int var2, int var3) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      if (this.draggingCoords && var3 == 0) {
         this.draggingCoords = false;
         ModConfig.saveCoordsPanelPos(this.coordsPanelX, this.coordsPanelY);
         this.func_73866_w_();
      }

      super.func_146286_b(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (!this.showWelcomeModal) {
         if (this.cardSlotHovered && var2 == 30) {
            this.tryAddCardToNEIBookmarks();
         } else {
            super.func_73869_a(var1, var2);
         }
      } else {
         if (var2 == 1 || var2 == 28) {
            ModConfig.saveWelcomeNoticeShown(true);
            this.showWelcomeModal = false;
         }
      }
   }

   private void tryAddCardToNEIBookmarks() {
      try {
         ItemStack var1 = new ItemStack(ANSAutoBuilderMod.meBuilderCard);
         Class var2 = Class.forName("codechicken.nei.LayoutManager");
         Object var3 = var2.getField("bookmarkPanel").get(null);
         if (var3 != null) {
            try {
               var3.getClass().getMethod("addOrRemoveItem", ItemStack.class).invoke(var3, var1);
            } catch (NoSuchMethodException var7) {
               try {
                  var3.getClass().getMethod("addItem", ItemStack.class).invoke(var3, var1);
               } catch (NoSuchMethodException var6) {
                  var3.getClass().getMethod("addItem", ItemStack.class, boolean.class).invoke(var3, var1, true);
               }
            }

            if (this.field_146297_k.field_71439_g != null) {
               this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText("§a[ANS AutoBuilder]§f Карту оновлено в закладках NEI!"));
            }
         }
      } catch (Throwable var8) {
         if (this.field_146297_k.field_71439_g != null) {
            this.field_146297_k
               .field_71439_g
               .func_145747_a(new ChatComponentText("§e[ANS AutoBuilder]§f Знайдіть §dME Карта Будівництва§f у NEI та натисніть §aA§f для закладки."));
         }
      }
   }

   private void openDonateUrl() {
      try {
         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("https://pfp-project.com/donate"));
         }
      } catch (Throwable var2) {
      }
   }

   private void openDiscordUrl() {
      try {
         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("https://discord.gg/wgqgTbTrT"));
         }
      } catch (Throwable var3) {
      }

      if (this.field_146297_k != null && this.field_146297_k.field_71439_g != null) {
         ChatComponentText var1 = new ChatComponentText("§b§nhttps://discord.gg/wgqgTbTrT");
         var1.func_150255_a(new ChatStyle().func_150241_a(new ClickEvent(ClickEvent$Action.OPEN_URL, "https://discord.gg/wgqgTbTrT")));
         ChatComponentText var2 = new ChatComponentText("§d[ANS AutoBuilder]§f Форум Discord: ");
         var2.func_150257_a(var1);
         this.field_146297_k.field_71439_g.func_145747_a(var2);
      }
   }

   private int statusTicks;
   public void func_73876_c() {
      if(statusTicks++%100==0 && field_146297_k.field_71439_g!=null)
         PacketHandler.INSTANCE.sendToServer(new com.ans.autobuilder.network.PacketRequestStatus());
      if (++this.pollTicks % 40 == 0 && ClientStatusCache.buildActive) {
         PacketHandler.INSTANCE.sendToServer(new PacketTaskAction(3, ""));
      }

      if (this.pendingReinit) {
         this.pendingReinit = false;
         this.func_73866_w_();
      } else {
         super.func_73876_c();
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}




