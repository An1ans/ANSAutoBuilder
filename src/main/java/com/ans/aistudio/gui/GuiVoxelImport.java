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

   public void func_73866_w_() {
      String var1 = this.path == null ? "" : this.path.func_146179_b();
      String var2 = this.material == null ? "minecraft:stone" : this.material.func_146179_b();
      this.field_146292_n.clear();
      this.w = Math.min(410, this.field_146294_l - 16);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = (this.field_146295_m - 166) / 2;
      this.path = new GuiTextField(this.field_146289_q, this.x + 8, this.y + 42, this.w - 90, 18);
      this.path.func_146203_f(4096);
      this.path.func_146180_a(var1);
      this.material = new GuiTextField(this.field_146289_q, this.x + 8, this.y + 79, this.w - 16, 18);
      this.material.func_146203_f(160);
      this.material.func_146180_a(var2);
      this.add(1, this.x + this.w - 78, this.y + 42, 70, "Обрати");
      this.add(2, this.x + 8, this.y + 105, (this.w - 20) / 2, "Розмір " + this.res + " ↻");
      this.add(3, this.x + this.w / 2 + 2, this.y + 105, (this.w - 20) / 2, this.busy ? "Обробка…" : "Імпорт");
      this.add(0, this.x + this.w - 75, this.y + 141, 67, "Назад");
   }

   private void add(int var1, int var2, int var3, int var4, String var5) {
      DarkPurpleStyle.StyledButton var6 = new DarkPurpleStyle.StyledButton(var1, var2, var3, var4, 18, var5, var1 == 3);
      var6.field_146124_l = !this.busy || var1 == 0;
      this.field_146292_n.add(var6);
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 0) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (!this.busy) {
         if (var1.field_146127_k == 1) {
            this.busy = true;
            this.func_73866_w_();
            SwingUtilities.invokeLater(() -> {
               String var1x = null;

               try {
                  JFileChooser var2x = new JFileChooser(this.field_146297_k.field_71412_D);
                  var2x.setFileFilter(new FileNameExtensionFilter("OBJ / STL / PNG / JPG", "obj", "stl", "png", "jpg", "jpeg"));
                  if (var2x.showOpenDialog(null) == 0) {
                     var1x = var2x.getSelectedFile().getAbsolutePath();
                  }
               } catch (Exception var3x) {
               }

               String var4x = var1x;
               this.field_146297_k.func_152344_a(() -> {
                  this.busy = false;
                  if (this.field_146297_k.field_71462_r == this) {
                     if (var4x != null) {
                        this.path.func_146180_a(var4x);
                     }

                     this.func_73866_w_();
                  }
               });
            });
         } else if (var1.field_146127_k == 2) {
            this.res = this.res == 96 ? 16 : this.res + 16;
            this.func_73866_w_();
         } else {
            if (var1.field_146127_k == 3) {
               File var2 = new File(this.path.func_146179_b().trim());
               int var3 = this.res;
               BlockEntry var4 = BlockEntry.parse(this.material.func_146179_b().trim());
               if (var4 == null || var4.isAir()) {
                  this.message = "Матеріал не знайдено або це повітря";
                  return;
               }

               long var5 = this.target.revision();
               this.busy = true;
               this.message = "Конвертація локального файлу…";
               this.func_73866_w_();
               Thread var7 = new Thread(() -> {
                  try {
                     StudioDocument var6 = VoxelImports.fromFile(var2, var3, var4);
                     this.field_146297_k.func_152344_a(() -> {
                        this.busy = false;
                        if (this.field_146297_k.field_71462_r == this) {
                           if (this.target.revision() != var5) {
                              this.message = "Сцена змінилася; повтори імпорт";
                              this.func_73866_w_();
                           } else {
                              this.parent.newProject(var6);
                              this.field_146297_k.func_147108_a(this.parent);
                           }
                        }
                     });
                  } catch (Exception var8) {
                     String var7x = var8.getMessage();
                     this.field_146297_k.func_152344_a(() -> {
                        this.busy = false;
                        if (this.field_146297_k.field_71462_r == this) {
                           this.message = var7x == null ? "Помилка імпорту" : var7x;
                           this.func_73866_w_();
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

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (!this.busy) {
         this.path.func_146192_a(var1, var2, var3);
         this.material.func_146192_a(var1, var2, var3);
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (this.busy || !this.path.func_146201_a(var1, var2) && !this.material.func_146201_a(var1, var2)) {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, 166);
      this.func_73731_b(this.field_146289_q, "Локальна вокселізація", this.x + 8, this.y + 8, UiTheme.TEXT_PRIMARY);
      this.func_73731_b(this.field_146289_q, "Файл (до 16 МіБ)", this.x + 8, this.y + 29, UiTheme.TEXT_MUTED);
      this.func_73731_b(this.field_146289_q, "Блок / registry id", this.x + 8, this.y + 67, UiTheme.TEXT_MUTED);
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(this.message, this.w - 16), this.x + 8, this.y + 128, UiTheme.TEXT_MUTED);
      this.path.func_146194_f();
      this.material.func_146194_f();
      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
      return false;
   }
}
