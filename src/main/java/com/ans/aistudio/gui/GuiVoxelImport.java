package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.VoxelImports;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public final class GuiVoxelImport extends GuiScreen {
   private final GuiAnsStudio parent;
   private final StudioDocument target;
   private GuiTextField path;
   private GuiTextField material;
   private int x;
   private int y;
   private int w;
   private int res = 48;
   private boolean busy;
   private String message = "OBJ/STL — поверхня; PNG/JPG — карта висот";

   GuiVoxelImport(GuiAnsStudio guiAnsStudio, StudioDocument studioDocument) {
      this.parent = guiAnsStudio;
      this.target = studioDocument;
   }

   public void initGui() {
      String text = this.path == null ? "" : this.path.getText();
      String text2 = this.material == null ? "minecraft:stone" : this.material.getText();
      this.buttonList.clear();
      this.w = Math.min(410, this.width - 16);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - 166) / 2;
      this.path = new GuiTextField(this.fontRendererObj, this.x + 8, this.y + 42, this.w - 90, 18);
      this.path.setMaxStringLength(4096);
      this.path.setText(text);
      this.material = new GuiTextField(this.fontRendererObj, this.x + 8, this.y + 79, this.w - 16, 18);
      this.material.setMaxStringLength(160);
      this.material.setText(text2);
      this.add(1, this.x + this.w - 78, this.y + 42, 70, "Обрати");
      this.add(2, this.x + 8, this.y + 105, (this.w - 20) / 2, "Розмір " + this.res + " ↻");
      this.add(3, this.x + this.w / 2 + 2, this.y + 105, (this.w - 20) / 2, this.busy ? "Обробка…" : "Імпорт");
      this.add(0, this.x + this.w - 75, this.y + 141, 67, "Назад");
   }

   private void add(int index, int index2, int index3, int index4, String text) {
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(index, index2, index3, index4, 18, text, index == 3);
      styledButton.enabled = !this.busy || index == 0;
      this.buttonList.add(styledButton);
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 0) {
         this.mc.displayGuiScreen(this.parent);
      } else if (!this.busy) {
         if (guiButton.id == 1) {
            this.busy = true;
            this.initGui();
            SwingUtilities.invokeLater(() -> {
               String text = null;

               try {
                  JFileChooser jFileChooser = new JFileChooser(this.mc.mcDataDir);
                  jFileChooser.setFileFilter(new FileNameExtensionFilter("OBJ / STL / PNG / JPG", "obj", "stl", "png", "jpg", "jpeg"));
                  if (jFileChooser.showOpenDialog(null) == 0) {
                     text = jFileChooser.getSelectedFile().getAbsolutePath();
                  }
               } catch (Exception exception) {
               }

               String text2 = text;
               this.mc.func_152344_a(() -> {
                  this.busy = false;
                  if (this.mc.currentScreen == this) {
                     if (text2 != null) {
                        this.path.setText(text2);
                     }

                     this.initGui();
                  }
               });
            });
         } else if (guiButton.id == 2) {
            this.res = this.res == 96 ? 16 : this.res + 16;
            this.initGui();
         } else {
            if (guiButton.id == 3) {
               File file = new File(this.path.getText().trim());
               int res2 = this.res;
               BlockEntry parse2 = BlockEntry.parse(this.material.getText().trim());
               if (parse2 == null || parse2.isAir()) {
                  this.message = "Матеріал не знайдено або це повітря";
                  return;
               }

               long revision2 = this.target.revision();
               this.busy = true;
               this.message = "Конвертація локального файлу…";
               this.initGui();
               Thread thread = new Thread(() -> {
                  try {
                     StudioDocument fromFile2 = VoxelImports.fromFile(file, res2, parse2);
                     this.mc.func_152344_a(() -> {
                        this.busy = false;
                        if (this.mc.currentScreen == this) {
                           if (this.target.revision() != revision2) {
                              this.message = "Сцена змінилася; повтори імпорт";
                              this.initGui();
                           } else {
                              this.parent.newProject(fromFile2);
                              this.mc.displayGuiScreen(this.parent);
                           }
                        }
                     });
                  } catch (Exception exception2) {
                     String message2 = exception2.getMessage();
                     this.mc.func_152344_a(() -> {
                        this.busy = false;
                        if (this.mc.currentScreen == this) {
                           this.message = message2 == null ? "Помилка імпорту" : message2;
                           this.initGui();
                        }
                     });
                  }
               }, "ANS-voxel-import");
               thread.setDaemon(true);
               thread.start();
            }
         }
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (!this.busy) {
         this.path.mouseClicked(index, index2, index3);
         this.material.mouseClicked(index, index2, index3);
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.busy || !this.path.textboxKeyTyped(ch, index) && !this.material.textboxKeyTyped(ch, index)) {
         super.keyTyped(ch, index);
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 166);
      this.drawString(this.fontRendererObj, "Локальна вокселізація", this.x + 8, this.y + 8, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "Файл (до 16 МіБ)", this.x + 8, this.y + 29, UiTheme.TEXT_MUTED);
      this.drawString(this.fontRendererObj, "Блок / registry id", this.x + 8, this.y + 67, UiTheme.TEXT_MUTED);
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.message, this.w - 16), this.x + 8, this.y + 128, UiTheme.TEXT_MUTED);
      DarkPurpleStyle.field(this.path);
      DarkPurpleStyle.field(this.material);
      super.drawScreen(index, index2, scale);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
