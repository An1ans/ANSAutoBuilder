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

   GuiVoxelImport(GuiAnsStudio var1, StudioDocument var2) {
      this.parent = var1;
      this.target = var2;
   }

   public void initGui() {
      String var1 = this.path == null ? "" : this.path.getText();
      String var2 = this.material == null ? "minecraft:stone" : this.material.getText();
      this.buttonList.clear();
      this.w = Math.min(410, this.width - 16);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - 166) / 2;
      this.path = new GuiTextField(this.fontRendererObj, this.x + 8, this.y + 42, this.w - 90, 18);
      this.path.setMaxStringLength(4096);
      this.path.setText(var1);
      this.material = new GuiTextField(this.fontRendererObj, this.x + 8, this.y + 79, this.w - 16, 18);
      this.material.setMaxStringLength(160);
      this.material.setText(var2);
      this.add(1, this.x + this.w - 78, this.y + 42, 70, "Обрати");
      this.add(2, this.x + 8, this.y + 105, (this.w - 20) / 2, "Розмір " + this.res + " ↻");
      this.add(3, this.x + this.w / 2 + 2, this.y + 105, (this.w - 20) / 2, this.busy ? "Обробка…" : "Імпорт");
      this.add(0, this.x + this.w - 75, this.y + 141, 67, "Назад");
   }

   private void add(int var1, int var2, int var3, int var4, String var5) {
      DarkPurpleStyle.StyledButton var6 = new DarkPurpleStyle.StyledButton(var1, var2, var3, var4, 18, var5, var1 == 3);
      var6.enabled = !this.busy || var1 == 0;
      this.buttonList.add(var6);
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 0) {
         this.mc.displayGuiScreen(this.parent);
      } else if (!this.busy) {
         if (var1.id == 1) {
            this.busy = true;
            this.initGui();
            SwingUtilities.invokeLater(() -> {
               String var1x = null;

               try {
                  JFileChooser var2x = new JFileChooser(this.mc.mcDataDir);
                  var2x.setFileFilter(new FileNameExtensionFilter("OBJ / STL / PNG / JPG", "obj", "stl", "png", "jpg", "jpeg"));
                  if (var2x.showOpenDialog(null) == 0) {
                     var1x = var2x.getSelectedFile().getAbsolutePath();
                  }
               } catch (Exception var3x) {
               }

               String var4x = var1x;
               this.mc.func_152344_a(() -> {
                  this.busy = false;
                  if (this.mc.currentScreen == this) {
                     if (var4x != null) {
                        this.path.setText(var4x);
                     }

                     this.initGui();
                  }
               });
            });
         } else if (var1.id == 2) {
            this.res = this.res == 96 ? 16 : this.res + 16;
            this.initGui();
         } else {
            if (var1.id == 3) {
               File var2 = new File(this.path.getText().trim());
               int var3 = this.res;
               BlockEntry var4 = BlockEntry.parse(this.material.getText().trim());
               if (var4 == null || var4.isAir()) {
                  this.message = "Матеріал не знайдено або це повітря";
                  return;
               }

               long var5 = this.target.revision();
               this.busy = true;
               this.message = "Конвертація локального файлу…";
               this.initGui();
               Thread var7 = new Thread(() -> {
                  try {
                     StudioDocument var6 = VoxelImports.fromFile(var2, var3, var4);
                     this.mc.func_152344_a(() -> {
                        this.busy = false;
                        if (this.mc.currentScreen == this) {
                           if (this.target.revision() != var5) {
                              this.message = "Сцена змінилася; повтори імпорт";
                              this.initGui();
                           } else {
                              this.parent.newProject(var6);
                              this.mc.displayGuiScreen(this.parent);
                           }
                        }
                     });
                  } catch (Exception var8) {
                     String var7x = var8.getMessage();
                     this.mc.func_152344_a(() -> {
                        this.busy = false;
                        if (this.mc.currentScreen == this) {
                           this.message = var7x == null ? "Помилка імпорту" : var7x;
                           this.initGui();
                        }
                     });
                  }
               }, "ANS-voxel-import");
               var7.setDaemon(true);
               var7.start();
            }
         }
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (!this.busy) {
         this.path.mouseClicked(var1, var2, var3);
         this.material.mouseClicked(var1, var2, var3);
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.busy || !this.path.textboxKeyTyped(var1, var2) && !this.material.textboxKeyTyped(var1, var2)) {
         super.keyTyped(var1, var2);
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, UiTheme.BG_BACKDROP);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 166);
      this.drawString(this.fontRendererObj, "Локальна вокселізація", this.x + 8, this.y + 8, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "Файл (до 16 МіБ)", this.x + 8, this.y + 29, UiTheme.TEXT_MUTED);
      this.drawString(this.fontRendererObj, "Блок / registry id", this.x + 8, this.y + 67, UiTheme.TEXT_MUTED);
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.message, this.w - 16), this.x + 8, this.y + 128, UiTheme.TEXT_MUTED);
      this.path.drawTextBox();
      this.material.drawTextBox();
      super.drawScreen(var1, var2, var3);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
