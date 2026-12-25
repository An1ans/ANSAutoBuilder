package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.format.MultiFormatSaver;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import net.minecraft.block.Block;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiSchematicEditor extends GuiScreen {
   private static final int BTN_CLOSE = 1;
   private static final int BTN_UNDO = 2;
   private static final int BTN_REDO = 3;
   private static final int BTN_ADD_SCHEM = 4;
   private static final int BTN_DUPLICATE = 7;
   private static final int BTN_DELETE = 8;
   private static final int BTN_MIRROR_X = 10;
   private static final int BTN_MIRROR_Y = 11;
   private static final int BTN_MIRROR_Z = 12;
   private static final int BTN_FILL = 13;
   private static final int BTN_REPLACE = 14;
   private static final int BTN_CLEAR = 15;
   private static final int BTN_REMOVE_HIDDEN = 17;
   private static final int BTN_SAVE_CHANGES = 22;
   private static final int BTN_CABLE_TIERS = 23;
   private static final int BTN_PRESETS = 24;
   private static final int BTN_PICK_TARGET = 25;
   private static final int BTN_PICK_MASK = 26;
   private static final int BTN_BLOCK_EDIT = 27;
   private static final int BTN_FORMAT = 28;
   private static final int BTN_GAP_MINUS = 29;
   private static final int BTN_GAP_PLUS = 30;
   private static final int BTN_HIGHLIGHT_MODE = 31;
   private DarkPurpleStyle.StyledButton btnHighlightMode;
   private static final int BTN_DIR_BASE = 40;
   private final GuiScreen parentScreen;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int scrollOffset = 0;
   private GuiTextField tfSaveName;
   private GuiTextField tfMaskBlock;
   private GuiTextField tfTargetBlock;
   private DarkPurpleStyle.StyledButton btnUndo;
   private DarkPurpleStyle.StyledButton btnRedo;
   private DarkPurpleStyle.StyledButton btnDup;
   private DarkPurpleStyle.StyledButton btnDel;
   private DarkPurpleStyle.StyledButton btnBlockEdit;
   private DarkPurpleStyle.StyledButton btnFormat;
   private DarkPurpleStyle.StyledButton btnGapMinus;
   private DarkPurpleStyle.StyledButton btnGapPlus;
   private final DarkPurpleStyle.StyledButton[] dirButtons = new DarkPurpleStyle.StyledButton[6];
   private String saveName = "merged_scene";
   private String maskBlockText = "";
   private String targetBlockText = "minecraft:stone";
   private MultiFormatSaver.Format saveFormat = MultiFormatSaver.Format.SCHEMATIC;
   private float uiScale = 1.0F;
   private int logicalW;
   private int logicalH;

   public GuiSchematicEditor(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
      SchematicEditorState.editorMode = true;
      SchematicEditorState.ensureInitializedFromActiveSchematic();
   }

   public void initGui() {
      this.uiScale = Math.min(1.0F, Math.min(this.width / 576.0F, this.height / 354.0F));
      this.logicalW = (int)(this.width / this.uiScale);
      this.logicalH = (int)(this.height / this.uiScale);
      this.buttonList.clear();
      this.panelW = Math.min(this.logicalW - 14, 560);
      this.panelH = Math.min(this.logicalH - 14, 336);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      int value = this.panelY + 20;
      this.btnUndo = new DarkPurpleStyle.StyledButton(2, this.panelX + 12, value, 62, 18, "Скасувати", false);
      this.btnRedo = new DarkPurpleStyle.StyledButton(3, this.panelX + 78, value, 62, 18, "Повторити", false);
      this.buttonList.add(this.btnUndo);
      this.buttonList.add(this.btnRedo);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(23, this.panelX + 144, value, 102, 18, "Кабелі/труби ↑↓", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(24, this.panelX + 250, value, 116, 18, "Мультиблоки GT", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, this.panelX + this.panelW - 76, value, 64, 18, "Готово", false));
      short value2 = 194;
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 54;
      this.listW = value2;
      this.listH = 166;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(4, this.listX, this.listY + this.listH + 6, value2, 20, "+ Додати схему (усі формати)", false));
      int value3 = (value2 - 4) / 2;
      this.btnDup = new DarkPurpleStyle.StyledButton(7, this.listX, this.listY + this.listH + 30, value3, 20, "Дублювати", false);
      this.btnDel = new DarkPurpleStyle.StyledButton(8, this.listX + value3 + 4, this.listY + this.listH + 30, value3, 20, "§cВидалити", false);
      this.buttonList.add(this.btnDup);
      this.buttonList.add(this.btnDel);
      int value4 = this.listX + value2 + 12;
      int value5 = this.panelX + this.panelW - 12 - value4;
      int value6 = this.panelY + 54;
      int value7 = (value5 - 8) / 3;

      for (int index = 0; index < 6; index++) {
         int value8 = index % 3;
         int value9 = index / 3;
         this.dirButtons[index] = new DarkPurpleStyle.StyledButton(
            40 + index, value4 + value8 * (value7 + 4), value6 + value9 * 20, value7, 18, SchematicEditorState.PLACE_DIR_LABELS[index], false
         );
         this.buttonList.add(this.dirButtons[index]);
      }

      this.btnGapMinus = new DarkPurpleStyle.StyledButton(29, value4 + 82, value6 + 44, 24, 16, "-", false);
      this.btnGapPlus = new DarkPurpleStyle.StyledButton(30, value4 + 148, value6 + 44, 24, 16, "+", false);
      this.buttonList.add(this.btnGapMinus);
      this.buttonList.add(this.btnGapPlus);
      int value10 = value6 + 74;
      int value11 = (value5 - 6) / 2;
      this.tfTargetBlock = new GuiTextField(this.fontRendererObj, value4, value10 + 10, value11 - 22, 16);
      this.tfTargetBlock.setMaxStringLength(64);
      this.tfTargetBlock.setText(this.targetBlockText);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(25, value4 + value11 - 20, value10 + 10, 20, 16, "...", false));
      int value12 = value4 + value11 + 6;
      this.tfMaskBlock = new GuiTextField(this.fontRendererObj, value12, value10 + 10, value11 - 22, 16);
      this.tfMaskBlock.setMaxStringLength(64);
      this.tfMaskBlock.setText(this.maskBlockText);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(26, value12 + value11 - 20, value10 + 10, 20, 16, "...", false));
      int value13 = (value5 - 8) / 3;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(13, value4, value10 + 31, value13, 18, "Заповнити", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(14, value4 + value13 + 4, value10 + 31, value13, 18, "Замінити", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(15, value4 + (value13 + 4) * 2, value10 + 31, value13, 18, "Очистити", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(17, value4, value10 + 53, value5, 18, "Прибрати приховане (всередині)", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(10, value4, value10 + 75, value13, 18, "Дзеркало X", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(11, value4 + value13 + 4, value10 + 75, value13, 18, "Дзеркало Y", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(12, value4 + (value13 + 4) * 2, value10 + 75, value13, 18, "Дзеркало Z", false));
      this.btnBlockEdit = new DarkPurpleStyle.StyledButton(27, value4, value10 + 98, value5, 20, "", false);
      this.buttonList.add(this.btnBlockEdit);
      this.btnHighlightMode = new DarkPurpleStyle.StyledButton(31, this.panelX + 370, value, 108, 18, "", false);
      this.buttonList.add(this.btnHighlightMode);
      int value14 = this.panelY + this.panelH - 32;
      this.tfSaveName = new GuiTextField(this.fontRendererObj, this.panelX + 12, value14 + 2, 224, 18);
      this.tfSaveName.setMaxStringLength(64);
      this.tfSaveName.setText(this.saveName);
      this.btnFormat = new DarkPurpleStyle.StyledButton(28, this.panelX + 242, value14, 114, 22, "", false);
      this.buttonList.add(this.btnFormat);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(22, this.panelX + 362, value14, this.panelW - 374, 22, "Зберегти зміни", true));
      this.refreshButtons();
   }

   private void refreshButtons() {
      this.btnUndo.enabled = SchematicEditorState.canUndo();
      this.btnRedo.enabled = SchematicEditorState.canRedo();
      boolean selected = SchematicEditorState.getSelected() != null;
      if (this.btnDup != null) {
         this.btnDup.enabled = selected;
      }

      if (this.btnDel != null) {
         this.btnDel.enabled = selected;
      }

      for (int index = 0; index < 6; index++) {
         boolean flag = SchematicEditorState.placeDir == index;
         this.dirButtons[index].displayString = SchematicEditorState.PLACE_DIR_LABELS[index];
         this.dirButtons[index].chosen(flag);
      }

      if (this.btnHighlightMode != null) {
         this.btnHighlightMode.displayString = !MultiblockHighlighter.enabled
            ? "Позиції: §cВИМК."
            : (MultiblockHighlighter.collapsed ? "Позиції: §eЗгор." : "Позиції: §aУВІМК.");
      }

      this.btnBlockEdit.displayString = SchematicEditorState.blockEditMode ? "§aЗаміна блока: УВІМК. (ЛКМ по блоку)" : "Замінити блок у схемі (рукою / NEI)";
      this.btnFormat.displayString = "Формат: " + this.saveFormat.label;
   }

   private Block parseBlock(String text, int[] intArray) {
      if (text == null) {
         return null;
      } else {
         String text2 = text.trim();
         if (text2.isEmpty()) {
            return null;
         } else {
            int value = 0;
            int lastIndexOf2 = text2.lastIndexOf(58);
            if (lastIndexOf2 > 0) {
               String text3 = text2.substring(lastIndexOf2 + 1);

               try {
                  value = Integer.parseInt(text3);
                  text2 = text2.substring(0, lastIndexOf2);
               } catch (NumberFormatException numberFormatException) {
                  value = 0;
               }
            }

            if (value >= 0 && value <= 15) {
               intArray[0] = value;
               Object object = Block.blockRegistry.getObject(text2);
               if (object instanceof Block && object != Blocks.air) {
                  return (Block)object;
               } else {
                  try {
                     Block block2 = Block.getBlockById(Integer.parseInt(text2));
                     return block2 == Blocks.air ? null : block2;
                  } catch (NumberFormatException numberFormatException2) {
                     return null;
                  }
               }
            } else {
               return null;
            }
         }
      }
   }

   private String formatPick(GuiRegistryBlockPicker.PickResult pickResult) {
      UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(pickResult.block);
      String text = uniqueIdentifier != null ? uniqueIdentifier.modId + ":" + uniqueIdentifier.name : String.valueOf(Block.getIdFromBlock(pickResult.block));
      return pickResult.meta > 0 ? text + ":" + pickResult.meta : text;
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id != 27 && SchematicEditorState.hasPendingBlockEdit) {
            SchematicEditorState.commitPendingBlockEdit();
         }

         if (guiButton.id == 29) {
            int shiftKeyDown = isShiftKeyDown() ? 5 : 1;
            SchematicEditorState.placeGap = Math.max(0, SchematicEditorState.placeGap - shiftKeyDown);
         } else if (guiButton.id == 30) {
            int shiftKeyDown2 = isShiftKeyDown() ? 5 : 1;
            SchematicEditorState.placeGap = Math.min(64, SchematicEditorState.placeGap + shiftKeyDown2);
         } else if (guiButton.id >= 40 && guiButton.id < 46) {
            SchematicEditorState.placeDir = guiButton.id - 40;
            this.refreshButtons();
         } else {
            switch (guiButton.id) {
               case 1:
                  this.mc.displayGuiScreen(this.parentScreen);
                  break;
               case 2:
                  if (SchematicEditorState.undo()) {
                     SchematicEditorState.syncToActiveHologram();
                     this.initGui();
                  }
                  break;
               case 3:
                  if (SchematicEditorState.redo()) {
                     SchematicEditorState.syncToActiveHologram();
                     this.initGui();
                  }
                  break;
               case 4:
                  this.mc.displayGuiScreen(new GuiEditorAddSchematic(this));
               case 5:
               case 6:
               case 9:
               case 16:
               case 18:
               case 19:
               case 20:
               case 21:
               case 29:
               case 30:
               default:
                  break;
               case 7:
                  SchematicEditorState.duplicateSelected();
                  SchematicEditorState.syncToActiveHologram();
                  this.say(
                     "§aПродубльовано §e"
                        + SchematicEditorState.PLACE_DIR_LABELS[SchematicEditorState.placeDir]
                        + " §7(відступ: "
                        + SchematicEditorState.placeGap
                        + "). Гізмо увімкнено."
                  );
                  this.initGui();
                  break;
               case 8:
                  SchematicEditorState.deleteSelected();
                  SchematicEditorState.syncToActiveHologram();
                  this.initGui();
                  break;
               case 10:
                  SchematicEditorState.mirrorSelected(0);
                  SchematicEditorState.syncToActiveHologram();
                  this.say("§aВіддзеркалено по X.");
                  this.refreshButtons();
                  break;
               case 11:
                  SchematicEditorState.mirrorSelected(1);
                  SchematicEditorState.syncToActiveHologram();
                  this.say("§aВіддзеркалено по Y.");
                  this.refreshButtons();
                  break;
               case 12:
                  SchematicEditorState.mirrorSelected(2);
                  SchematicEditorState.syncToActiveHologram();
                  this.say("§aВіддзеркалено по Z.");
                  this.refreshButtons();
                  break;
               case 13:
                  int[] intArray = new int[1];
                  Block block2 = this.parseBlock(this.tfTargetBlock.getText(), intArray);
                  if (block2 != null) {
                     SchematicEditorState.fillRegion(block2, intArray[0]);
                     SchematicEditorState.syncToActiveHologram();
                     this.say("§aОбласть заповнено.");
                  } else {
                     this.say("§cНевідомий блок: " + this.tfTargetBlock.getText());
                  }

                  this.refreshButtons();
                  break;
               case 14:
                  int[] intArray2 = new int[1];
                  Block block3 = this.parseBlock(this.tfTargetBlock.getText(), intArray2);
                  int[] intArray3 = new int[]{-1};
                  Block block4 = this.parseBlock(this.tfMaskBlock.getText(), intArray3);
                  if (block4 == null) {
                     this.say("§cВкажи чинний блок у полі «Що замінити». Для всього об’єму обери Заповнити.");
                     return;
                  }

                  if (block3 != null) {
                     SchematicEditorState.replaceRegion(block4, this.tfMaskBlock.getText().trim().matches(".*:[0-9]+") ? intArray3[0] : -1, block3, intArray2[0]);
                     SchematicEditorState.syncToActiveHologram();
                     this.say("§aЗаміну виконано.");
                  } else {
                     this.say("§cНевідомий цільовий блок.");
                  }

                  this.refreshButtons();
                  break;
               case 15:
                  SchematicEditorState.clearRegion();
                  SchematicEditorState.syncToActiveHologram();
                  this.say("§eОбласть очищено.");
                  this.refreshButtons();
                  break;
               case 17:
                  int removeHiddenInterior2 = SchematicEditorState.removeHiddenInterior();
                  if (removeHiddenInterior2 > 0) {
                     SchematicEditorState.syncToActiveHologram();
                     this.say("§aПрибрано прихованих внутрішніх блоків: §e" + removeHiddenInterior2);
                  } else {
                     this.say("§7Прихованих блоків усередині не знайдено.");
                  }

                  this.refreshButtons();
                  break;
               case 22:
                  File file = ConfigurationHandler.schematicDirectory;
                  if (file == null) {
                     file = new File(this.mc.mcDataDir, "schematics");
                  }

                  String text = this.tfSaveName.getText().trim();
                  boolean saveSceneWithFormat2 = SchematicEditorState.saveSceneWithFormat(this.mc.thePlayer, file, text, this.saveFormat);
                  if (saveSceneWithFormat2) {
                     SchematicEditorState.exitEditorVisuals();
                     this.say("§aЗбережено зміни: §e" + text + this.saveFormat.ext + " §7(рамки та Гізмо вимкнено)");
                     this.mc.displayGuiScreen(null);
                  } else {
                     this.say("§cПомилка збереження.");
                  }
                  break;
               case 23:
                  this.mc.displayGuiScreen(new GuiCableTierSwap(this, true));
                  break;
               case 24:
                  com.ans.autobuilder.client.mb.GuiMultiblocks.open(this);
                  break;
               case 25:
                  this.mc
                     .displayGuiScreen(
                        new GuiRegistryBlockPicker(
                           this, "Вибір цільового блока (NEI)", GuiRegistryBlockPicker.FilterMode.ALL, "", new GuiRegistryBlockPicker.Callback() {
                              @Override
                              public void onPicked(GuiRegistryBlockPicker.PickResult guiButton) {
                                 GuiSchematicEditor.this.targetBlockText = GuiSchematicEditor.this.formatPick(guiButton);
                              }
                           }
                        ).world()
                     );
                  break;
               case 26:
                  this.mc
                     .displayGuiScreen(
                        new GuiRegistryBlockPicker(
                           this, "Вибір маски для заміни (NEI)", GuiRegistryBlockPicker.FilterMode.ALL, "", new GuiRegistryBlockPicker.Callback() {
                              @Override
                              public void onPicked(GuiRegistryBlockPicker.PickResult guiButton) {
                                 GuiSchematicEditor.this.maskBlockText = GuiSchematicEditor.this.formatPick(guiButton);
                              }
                           }
                        ).world()
                     );
                  break;
               case 27:
                  if (!SchematicEditorState.blockEditMode) {
                     SchematicEditorState.blockEditMode = true;
                     this.say("§aРежим заміни блока увімкнено! Наведіть на блок у схемі і натисніть §eЛКМ§f (відкриє NEI).");
                     this.mc.displayGuiScreen(null);
                  } else {
                     SchematicEditorState.setBlockEditMode(false);
                     this.say("§7Режим заміни блока вимкнено.");
                     this.refreshButtons();
                  }
                  break;
               case 28:
                  this.saveFormat = this.saveFormat.next();
                  this.refreshButtons();
                  break;
               case 31:
                  if (MultiblockHighlighter.enabled && !MultiblockHighlighter.collapsed) {
                     MultiblockHighlighter.collapsed = true;
                  } else if (MultiblockHighlighter.enabled && MultiblockHighlighter.collapsed) {
                     MultiblockHighlighter.enabled = false;
                  } else {
                     MultiblockHighlighter.enabled = true;
                     MultiblockHighlighter.collapsed = false;
                  }

                  this.refreshButtons();
            }
         }
      }
   }

   private void say(String text) {
      if (this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("§d[Редактор]§f " + text));
      }
   }

   protected void keyTyped(char character, int value) {
      if (value != 1 || !this.tfSaveName.isFocused() && !this.tfTargetBlock.isFocused() && !this.tfMaskBlock.isFocused()) {
         if (this.tfSaveName.isFocused()) {
            this.tfSaveName.textboxKeyTyped(character, value);
            this.saveName = this.tfSaveName.getText();
         } else if (this.tfTargetBlock.isFocused()) {
            this.tfTargetBlock.textboxKeyTyped(character, value);
            this.targetBlockText = this.tfTargetBlock.getText();
         } else if (this.tfMaskBlock.isFocused()) {
            this.tfMaskBlock.textboxKeyTyped(character, value);
            this.maskBlockText = this.tfMaskBlock.getText();
         } else {
            if (isCtrlKeyDown()) {
               switch (value) {
                  case 21:
                     this.actionPerformed(this.btnRedo);
                     return;
                  case 31:
                     for (Object value2 : this.buttonList) {
                        if (value2 instanceof GuiButton && ((GuiButton)value2).id == 22) {
                           this.actionPerformed((GuiButton)value2);
                           break;
                        }
                     }

                     return;
                  case 32:
                     this.actionPerformed(this.btnDup);
                     return;
                  case 44:
                     this.actionPerformed(this.btnUndo);
                     return;
               }
            }

            super.keyTyped(character, value);
         }
      } else {
         this.tfSaveName.setFocused(false);
         this.tfTargetBlock.setFocused(false);
         this.tfMaskBlock.setFocused(false);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      value = (int)(value / this.uiScale);
      value2 = (int)(value2 / this.uiScale);
      super.mouseClicked(value, value2, value3);
      this.tfSaveName.mouseClicked(value, value2, value3);
      this.tfTargetBlock.mouseClicked(value, value2, value3);
      this.tfMaskBlock.mouseClicked(value, value2, value3);
      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 2) / 18;
         int value5 = this.scrollOffset + value4;
         if (value5 >= 0 && value5 < SchematicEditorState.sceneItems.size()) {
            SchematicEditorState.commitPendingBlockEdit();
            SchematicEditorState.selectedIndex = value5;
            this.initGui();
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, SchematicEditorState.sceneItems.size() - 9);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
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
      this.drawCenteredString(this.fontRendererObj, "§lРедактор схем / Злиття", this.panelX + this.panelW / 2, this.panelY + 7, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj.drawString("Схеми в сцені (" + SchematicEditorState.sceneItems.size() + "):", this.listX, this.listY - 10, DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);

      for (int index = 0; index < 9; index++) {
         int value3 = this.scrollOffset + index;
         if (value3 >= SchematicEditorState.sceneItems.size()) {
            break;
         }

         SchematicEditorState.SceneItem sceneItem = SchematicEditorState.sceneItems.get(value3);
         int value4 = this.listY + 2 + index * 18;
         boolean flag = value3 == SchematicEditorState.selectedIndex;
         if (flag) {
            Gui.drawRect(this.listX + 2, value4, this.listX + this.listW - 2, value4 + 17, DarkPurpleStyle.CARD_HOVER);
         }

         String text = sceneItem.width + "×" + sceneItem.height + "×" + sceneItem.length;
         int stringWidth = this.fontRendererObj.getStringWidth(text);
         String text2 = this.fontRendererObj.trimStringToWidth(sceneItem.name, Math.max(10, this.listW - stringWidth - 22));
         if (flag) {
            Gui.drawRect(this.listX + 2, value4, this.listX + 4, value4 + 17, DarkPurpleStyle.ACCENT_GLOW);
         }

         this.fontRendererObj.drawString(text2, this.listX + 8, value4 + 4, DarkPurpleStyle.TEXT_PRIMARY);
         this.fontRendererObj.drawString(text, this.listX + this.listW - stringWidth - 6, value4 + 4, flag ? DarkPurpleStyle.TEXT_PRIMARY : DarkPurpleStyle.TEXT_MUTED);
      }

      int value5 = this.listX + this.listW + 12;
      int value6 = this.panelY + 54;
      this.fontRendererObj.drawString("Куди ставити при додаванні / дублюванні:", value5, value6 - 10, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Відступ (бл.):", value5, value6 + 48, DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(value5 + 108, value6 + 44, value5 + 146, value6 + 60, DarkPurpleStyle.INSET);
      this.drawCenteredString(this.fontRendererObj, "§e" + SchematicEditorState.placeGap, value5 + 127, value6 + 48, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj.drawString("§7(Shift: ±5)", value5 + 178, value6 + 48, DarkPurpleStyle.TEXT_MUTED);
      int value7 = value6 + 74;
      this.fontRendererObj.drawString("Новий блок", value5, value7 - 1, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Що замінити", value5 + (this.panelX + this.panelW - 12 - value5 - 6) / 2 + 6, value7 - 1, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Ctrl+Z / Y   Історія     Ctrl+D   Копія     Ctrl+S   Зберегти", value5, this.panelY + this.panelH - 63, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.tfTargetBlock);
      DarkPurpleStyle.field(this.tfMaskBlock);
      this.fontRendererObj.drawString("Назва файлу для збереження:", this.panelX + 12, this.panelY + this.panelH - 44, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.tfSaveName);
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
}
