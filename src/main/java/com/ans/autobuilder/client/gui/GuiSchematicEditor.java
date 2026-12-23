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

   public GuiSchematicEditor(GuiScreen var1) {
      this.parentScreen = var1;
      SchematicEditorState.editorMode = true;
      SchematicEditorState.ensureInitializedFromActiveSchematic();
   }

   public void func_73866_w_() {
      this.uiScale = Math.min(1.0F, Math.min(this.field_146294_l / 576.0F, this.field_146295_m / 354.0F));
      this.logicalW = (int)(this.field_146294_l / this.uiScale);
      this.logicalH = (int)(this.field_146295_m / this.uiScale);
      this.field_146292_n.clear();
      this.panelW = Math.min(this.logicalW - 14, 560);
      this.panelH = Math.min(this.logicalH - 14, 336);
      this.panelX = (this.logicalW - this.panelW) / 2;
      this.panelY = (this.logicalH - this.panelH) / 2;
      int var1 = this.panelY + 20;
      this.btnUndo = new DarkPurpleStyle.StyledButton(2, this.panelX + 12, var1, 62, 18, "Скасувати", false);
      this.btnRedo = new DarkPurpleStyle.StyledButton(3, this.panelX + 78, var1, 62, 18, "Повторити", false);
      this.field_146292_n.add(this.btnUndo);
      this.field_146292_n.add(this.btnRedo);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(23, this.panelX + 144, var1, 102, 18, "Кабелі/труби ↑↓", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(24, this.panelX + 250, var1, 116, 18, "Пресети GT §e(BETA)", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(1, this.panelX + this.panelW - 76, var1, 64, 18, "Готово", true));
      short var2 = 194;
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 54;
      this.listW = var2;
      this.listH = 166;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(4, this.listX, this.listY + this.listH + 6, var2, 20, "+ Додати схему (усі формати)", false));
      int var3 = (var2 - 4) / 2;
      this.btnDup = new DarkPurpleStyle.StyledButton(7, this.listX, this.listY + this.listH + 30, var3, 20, "Дублювати", false);
      this.btnDel = new DarkPurpleStyle.StyledButton(8, this.listX + var3 + 4, this.listY + this.listH + 30, var3, 20, "§cВидалити", false);
      this.field_146292_n.add(this.btnDup);
      this.field_146292_n.add(this.btnDel);
      int var4 = this.listX + var2 + 12;
      int var5 = this.panelX + this.panelW - 12 - var4;
      int var6 = this.panelY + 54;
      int var7 = (var5 - 8) / 3;

      for (int var8 = 0; var8 < 6; var8++) {
         int var9 = var8 % 3;
         int var10 = var8 / 3;
         this.dirButtons[var8] = new DarkPurpleStyle.StyledButton(
            40 + var8, var4 + var9 * (var7 + 4), var6 + var10 * 20, var7, 18, SchematicEditorState.PLACE_DIR_LABELS[var8], false
         );
         this.field_146292_n.add(this.dirButtons[var8]);
      }

      this.btnGapMinus = new DarkPurpleStyle.StyledButton(29, var4 + 82, var6 + 44, 24, 16, "-", false);
      this.btnGapPlus = new DarkPurpleStyle.StyledButton(30, var4 + 148, var6 + 44, 24, 16, "+", false);
      this.field_146292_n.add(this.btnGapMinus);
      this.field_146292_n.add(this.btnGapPlus);
      int var13 = var6 + 74;
      int var14 = (var5 - 6) / 2;
      this.tfTargetBlock = new GuiTextField(this.field_146289_q, var4, var13 + 10, var14 - 22, 16);
      this.tfTargetBlock.func_146203_f(64);
      this.tfTargetBlock.func_146180_a(this.targetBlockText);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(25, var4 + var14 - 20, var13 + 10, 20, 16, "...", false));
      int var15 = var4 + var14 + 6;
      this.tfMaskBlock = new GuiTextField(this.field_146289_q, var15, var13 + 10, var14 - 22, 16);
      this.tfMaskBlock.func_146203_f(64);
      this.tfMaskBlock.func_146180_a(this.maskBlockText);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(26, var15 + var14 - 20, var13 + 10, 20, 16, "...", false));
      int var11 = (var5 - 8) / 3;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(13, var4, var13 + 31, var11, 18, "Заповнити", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(14, var4 + var11 + 4, var13 + 31, var11, 18, "Замінити", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(15, var4 + (var11 + 4) * 2, var13 + 31, var11, 18, "Очистити", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(17, var4, var13 + 53, var5, 18, "Прибрати приховане (всередині)", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(10, var4, var13 + 75, var11, 18, "Дзеркало X", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(11, var4 + var11 + 4, var13 + 75, var11, 18, "Дзеркало Y", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(12, var4 + (var11 + 4) * 2, var13 + 75, var11, 18, "Дзеркало Z", false));
      this.btnBlockEdit = new DarkPurpleStyle.StyledButton(27, var4, var13 + 98, var5, 20, "", false);
      this.field_146292_n.add(this.btnBlockEdit);
      this.btnHighlightMode = new DarkPurpleStyle.StyledButton(31, this.panelX + 370, var1, 108, 18, "", false);
      this.field_146292_n.add(this.btnHighlightMode);
      int var12 = this.panelY + this.panelH - 32;
      this.tfSaveName = new GuiTextField(this.field_146289_q, this.panelX + 12, var12 + 2, 224, 18);
      this.tfSaveName.func_146203_f(64);
      this.tfSaveName.func_146180_a(this.saveName);
      this.btnFormat = new DarkPurpleStyle.StyledButton(28, this.panelX + 242, var12, 114, 22, "", false);
      this.field_146292_n.add(this.btnFormat);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(22, this.panelX + 362, var12, this.panelW - 374, 22, "Зберегти зміни", true));
      this.refreshButtons();
   }

   private void refreshButtons() {
      this.btnUndo.field_146124_l = SchematicEditorState.canUndo();
      this.btnRedo.field_146124_l = SchematicEditorState.canRedo();
      boolean var1 = SchematicEditorState.getSelected() != null;
      if (this.btnDup != null) {
         this.btnDup.field_146124_l = var1;
      }

      if (this.btnDel != null) {
         this.btnDel.field_146124_l = var1;
      }

      for (int var2 = 0; var2 < 6; var2++) {
         boolean var3 = SchematicEditorState.placeDir == var2;
         this.dirButtons[var2].field_146126_j = (var3 ? "§a● " : "§7") + SchematicEditorState.PLACE_DIR_LABELS[var2];
      }

      if (this.btnHighlightMode != null) {
         this.btnHighlightMode.field_146126_j = !MultiblockHighlighter.enabled
            ? "Позиції: §cВИМК."
            : (MultiblockHighlighter.collapsed ? "Позиції: §eЗгор." : "Позиції: §aУВІМК.");
      }

      this.btnBlockEdit.field_146126_j = SchematicEditorState.blockEditMode ? "§aЗаміна блока: УВІМК. (ЛКМ по блоку)" : "Замінити блок у схемі (рукою / NEI)";
      this.btnFormat.field_146126_j = "Формат: " + this.saveFormat.label;
   }

   private Block parseBlock(String var1, int[] var2) {
      if (var1 == null) {
         return null;
      } else {
         String var3 = var1.trim();
         if (var3.isEmpty()) {
            return null;
         } else {
            int var4 = 0;
            int var5 = var3.lastIndexOf(58);
            if (var5 > 0) {
               String var6 = var3.substring(var5 + 1);

               try {
                  var4 = Integer.parseInt(var6);
                  var3 = var3.substring(0, var5);
               } catch (NumberFormatException var9) {
                  var4 = 0;
               }
            }

            if (var4 >= 0 && var4 <= 15) {
               var2[0] = var4;
               Object var10 = Block.field_149771_c.func_82594_a(var3);
               if (var10 instanceof Block && var10 != Blocks.field_150350_a) {
                  return (Block)var10;
               } else {
                  try {
                     Block var7 = Block.func_149729_e(Integer.parseInt(var3));
                     return var7 == Blocks.field_150350_a ? null : var7;
                  } catch (NumberFormatException var8) {
                     return null;
                  }
               }
            } else {
               return null;
            }
         }
      }
   }

   private String formatPick(GuiRegistryBlockPicker.PickResult var1) {
      UniqueIdentifier var2 = GameRegistry.findUniqueIdentifierFor(var1.block);
      String var3 = var2 != null ? var2.modId + ":" + var2.name : String.valueOf(Block.func_149682_b(var1.block));
      return var1.meta > 0 ? var3 + ":" + var1.meta : var3;
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         if (var1.field_146127_k != 27 && SchematicEditorState.hasPendingBlockEdit) {
            SchematicEditorState.commitPendingBlockEdit();
         }

         if (var1.field_146127_k == 29) {
            int var10 = func_146272_n() ? 5 : 1;
            SchematicEditorState.placeGap = Math.max(0, SchematicEditorState.placeGap - var10);
         } else if (var1.field_146127_k == 30) {
            int var9 = func_146272_n() ? 5 : 1;
            SchematicEditorState.placeGap = Math.min(64, SchematicEditorState.placeGap + var9);
         } else if (var1.field_146127_k >= 40 && var1.field_146127_k < 46) {
            SchematicEditorState.placeDir = var1.field_146127_k - 40;
            this.refreshButtons();
         } else {
            switch (var1.field_146127_k) {
               case 1:
                  this.field_146297_k.func_147108_a(this.parentScreen);
                  break;
               case 2:
                  if (SchematicEditorState.undo()) {
                     SchematicEditorState.syncToActiveHologram();
                     this.func_73866_w_();
                  }
                  break;
               case 3:
                  if (SchematicEditorState.redo()) {
                     SchematicEditorState.syncToActiveHologram();
                     this.func_73866_w_();
                  }
                  break;
               case 4:
                  this.field_146297_k.func_147108_a(new GuiEditorAddSchematic(this));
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
                  this.func_73866_w_();
                  break;
               case 8:
                  SchematicEditorState.deleteSelected();
                  SchematicEditorState.syncToActiveHologram();
                  this.func_73866_w_();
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
                  int[] var8 = new int[1];
                  Block var12 = this.parseBlock(this.tfTargetBlock.func_146179_b(), var8);
                  if (var12 != null) {
                     SchematicEditorState.fillRegion(var12, var8[0]);
                     SchematicEditorState.syncToActiveHologram();
                     this.say("§aОбласть заповнено.");
                  } else {
                     this.say("§cНевідомий блок: " + this.tfTargetBlock.func_146179_b());
                  }

                  this.refreshButtons();
                  break;
               case 14:
                  int[] var7 = new int[1];
                  Block var11 = this.parseBlock(this.tfTargetBlock.func_146179_b(), var7);
                  int[] var13 = new int[]{-1};
                  Block var5 = this.parseBlock(this.tfMaskBlock.func_146179_b(), var13);
                  if (var5 == null) {
                     this.say("§cВкажи чинний блок у полі «Що замінити». Для всього об’єму обери Заповнити.");
                     return;
                  }

                  if (var11 != null) {
                     SchematicEditorState.replaceRegion(var5, this.tfMaskBlock.func_146179_b().trim().matches(".*:[0-9]+") ? var13[0] : -1, var11, var7[0]);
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
                  int var6 = SchematicEditorState.removeHiddenInterior();
                  if (var6 > 0) {
                     SchematicEditorState.syncToActiveHologram();
                     this.say("§aПрибрано прихованих внутрішніх блоків: §e" + var6);
                  } else {
                     this.say("§7Прихованих блоків усередині не знайдено.");
                  }

                  this.refreshButtons();
                  break;
               case 22:
                  File var2 = ConfigurationHandler.schematicDirectory;
                  if (var2 == null) {
                     var2 = new File(this.field_146297_k.field_71412_D, "schematics");
                  }

                  String var3 = this.tfSaveName.func_146179_b().trim();
                  boolean var4 = SchematicEditorState.saveSceneWithFormat(this.field_146297_k.field_71439_g, var2, var3, this.saveFormat);
                  if (var4) {
                     SchematicEditorState.exitEditorVisuals();
                     this.say("§aЗбережено зміни: §e" + var3 + this.saveFormat.ext + " §7(рамки та Гізмо вимкнено)");
                     this.field_146297_k.func_147108_a(null);
                  } else {
                     this.say("§cПомилка збереження.");
                  }
                  break;
               case 23:
                  this.field_146297_k.func_147108_a(new GuiCableTierSwap(this, true));
                  break;
               case 24:
                  this.field_146297_k.func_147108_a(new GuiGtnhPresets(this));
                  break;
               case 25:
                  this.field_146297_k
                     .func_147108_a(
                        new GuiRegistryBlockPicker(
                           this, "Вибір цільового блока (NEI)", GuiRegistryBlockPicker.FilterMode.ALL, "", new GuiRegistryBlockPicker.Callback() {
                              @Override
                              public void onPicked(GuiRegistryBlockPicker.PickResult var1) {
                                 GuiSchematicEditor.this.targetBlockText = GuiSchematicEditor.this.formatPick(var1);
                              }
                           }
                        )
                     );
                  break;
               case 26:
                  this.field_146297_k
                     .func_147108_a(
                        new GuiRegistryBlockPicker(
                           this, "Вибір маски для заміни (NEI)", GuiRegistryBlockPicker.FilterMode.ALL, "", new GuiRegistryBlockPicker.Callback() {
                              @Override
                              public void onPicked(GuiRegistryBlockPicker.PickResult var1) {
                                 GuiSchematicEditor.this.maskBlockText = GuiSchematicEditor.this.formatPick(var1);
                              }
                           }
                        )
                     );
                  break;
               case 27:
                  if (!SchematicEditorState.blockEditMode) {
                     SchematicEditorState.blockEditMode = true;
                     this.say("§aРежим заміни блока увімкнено! Наведіть на блок у схемі і натисніть §eЛКМ§f (відкриє NEI).");
                     this.field_146297_k.func_147108_a(null);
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

   private void say(String var1) {
      if (this.field_146297_k.field_71439_g != null) {
         this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText("§d[Редактор]§f " + var1));
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 != 1 || !this.tfSaveName.func_146206_l() && !this.tfTargetBlock.func_146206_l() && !this.tfMaskBlock.func_146206_l()) {
         if (this.tfSaveName.func_146206_l()) {
            this.tfSaveName.func_146201_a(var1, var2);
            this.saveName = this.tfSaveName.func_146179_b();
         } else if (this.tfTargetBlock.func_146206_l()) {
            this.tfTargetBlock.func_146201_a(var1, var2);
            this.targetBlockText = this.tfTargetBlock.func_146179_b();
         } else if (this.tfMaskBlock.func_146206_l()) {
            this.tfMaskBlock.func_146201_a(var1, var2);
            this.maskBlockText = this.tfMaskBlock.func_146179_b();
         } else {
            if (func_146271_m()) {
               switch (var2) {
                  case 21:
                     this.func_146284_a(this.btnRedo);
                     return;
                  case 31:
                     for (Object var4 : this.field_146292_n) {
                        if (var4 instanceof GuiButton && ((GuiButton)var4).field_146127_k == 22) {
                           this.func_146284_a((GuiButton)var4);
                           break;
                        }
                     }

                     return;
                  case 32:
                     this.func_146284_a(this.btnDup);
                     return;
                  case 44:
                     this.func_146284_a(this.btnUndo);
                     return;
               }
            }

            super.func_73869_a(var1, var2);
         }
      } else {
         this.tfSaveName.func_146195_b(false);
         this.tfTargetBlock.func_146195_b(false);
         this.tfMaskBlock.func_146195_b(false);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      var1 = (int)(var1 / this.uiScale);
      var2 = (int)(var2 / this.uiScale);
      super.func_73864_a(var1, var2, var3);
      this.tfSaveName.func_146192_a(var1, var2, var3);
      this.tfTargetBlock.func_146192_a(var1, var2, var3);
      this.tfMaskBlock.func_146192_a(var1, var2, var3);
      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 2) / 18;
         int var5 = this.scrollOffset + var4;
         if (var5 >= 0 && var5 < SchematicEditorState.sceneItems.size()) {
            SchematicEditorState.commitPendingBlockEdit();
            SchematicEditorState.selectedIndex = var5;
            this.func_73866_w_();
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, SchematicEditorState.sceneItems.size() - 9);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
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
      this.func_73732_a(this.field_146289_q, "§lРедактор схем / Злиття", this.panelX + this.panelW / 2, this.panelY + 7, -1906448);
      this.field_146289_q.func_78276_b("Схеми в сцені (" + SchematicEditorState.sceneItems.size() + "):", this.listX, this.listY - 10, -7035976);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);

      for (int var4 = 0; var4 < 9; var4++) {
         int var5 = this.scrollOffset + var4;
         if (var5 >= SchematicEditorState.sceneItems.size()) {
            break;
         }

         SchematicEditorState.SceneItem var6 = SchematicEditorState.sceneItems.get(var5);
         int var7 = this.listY + 2 + var4 * 18;
         boolean var8 = var5 == SchematicEditorState.selectedIndex;
         if (var8) {
            Gui.func_73734_a(this.listX + 2, var7, this.listX + this.listW - 2, var7 + 17, DarkPurpleStyle.CARD_HOVER);
         }

         String var9 = var6.width + "×" + var6.height + "×" + var6.length;
         int var10 = this.field_146289_q.func_78256_a(var9);
         String var11 = this.field_146289_q.func_78269_a(var6.name, Math.max(10, this.listW - var10 - 22));
         if (var8) {
            Gui.func_73734_a(this.listX + 2, var7, this.listX + 4, var7 + 17, DarkPurpleStyle.ACCENT_GLOW);
         }

         this.field_146289_q.func_78276_b(var11, this.listX + 8, var7 + 4, -1906448);
         this.field_146289_q.func_78276_b(var9, this.listX + this.listW - var10 - 6, var7 + 4, var8 ? -1906448 : -7035976);
      }

      int var12 = this.listX + this.listW + 12;
      int var13 = this.panelY + 54;
      this.field_146289_q.func_78276_b("Куди ставити при додаванні / дублюванні:", var12, var13 - 10, -7035976);
      this.field_146289_q.func_78276_b("Відступ (бл.):", var12, var13 + 48, -7035976);
      Gui.func_73734_a(var12 + 108, var13 + 44, var12 + 146, var13 + 60, -871231716);
      this.func_73732_a(this.field_146289_q, "§e" + SchematicEditorState.placeGap, var12 + 127, var13 + 48, -1906448);
      this.field_146289_q.func_78276_b("§7(Shift: ±5)", var12 + 178, var13 + 48, -7035976);
      int var14 = var13 + 74;
      this.field_146289_q.func_78276_b("Новий блок", var12, var14 - 1, -7035976);
      this.field_146289_q.func_78276_b("Що замінити", var12 + (this.panelX + this.panelW - 12 - var12 - 6) / 2 + 6, var14 - 1, -7035976);
      this.field_146289_q.func_78276_b("Ctrl+Z / Y   Історія     Ctrl+D   Копія     Ctrl+S   Зберегти", var12, this.panelY + this.panelH - 63, -7035976);
      this.tfTargetBlock.func_146194_f();
      this.tfMaskBlock.func_146194_f();
      this.field_146289_q.func_78276_b("Назва файлу для збереження:", this.panelX + 12, this.panelY + this.panelH - 44, -7035976);
      this.tfSaveName.func_146194_f();
      super.func_73863_a(var1, var2, var3);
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
