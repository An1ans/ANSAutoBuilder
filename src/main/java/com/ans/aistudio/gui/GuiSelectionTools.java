package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.AutoDetailer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public final class GuiSelectionTools extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument document;
   private final BlockEntry material;
   private String status = "Виділи ділянку в редакторі перед використанням.";
   private long warn;

   public GuiSelectionTools(GuiScreen var1, StudioDocument var2, BlockEntry var3) {
      this.parent = var1;
      this.document = var2;
      this.material = var3;
   }

   private int left() {
      return Math.max(6, (this.field_146294_l - 380) / 2);
   }

   private int top() {
      return Math.max(5, (this.field_146295_m - 182) / 2);
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      int var1 = this.left();
      int var2 = this.top() + 42;
      int var3 = this.field_146294_l - 2 * var1;

      for (int var4 = 0; var4 < 7; var4++) {
         int var5 = var4 % 2;
         this.field_146292_n
            .add(
               new UiTheme.FlatButton(var4, var1 + var5 * (var3 / 2), var2 + var4 / 2 * 23, var3 / 2 - 4, 20, SelectionTools.NAMES[var4], UiTheme.ACCENT_CYAN)
            );
      }

      this.field_146292_n.add(new UiTheme.FlatButton(8, var1 + var3 / 2, var2 + 69, var3 / 2 - 4, 20, "Назад", UiTheme.ACCENT_CYAN));
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_PANEL);
      this.func_73732_a(this.field_146289_q, "Інструменти ділянки та автодекор", this.field_146294_l / 2, this.top() + 5, UiTheme.TEXT_PRIMARY);
      this.func_73731_b(this.field_146289_q, "4 інструменти · нові блоки тільки в порожніх клітинках", this.left(), this.top() + 22, UiTheme.TEXT_DIM);
      super.func_73863_a(var1, var2, var3);
      this.func_73731_b(
         this.field_146289_q,
         this.field_146289_q.func_78269_a(this.status, this.field_146294_l - 2 * this.left()),
         this.left(),
         this.top() + 145,
         UiTheme.TEXT_PRIMARY
      );
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 == 8) {
            this.field_146297_k.func_147108_a(this.parent);
         } else {
            int var3;
            if (var2 == 6) {
               if (this.document.layerLocked[this.document.activeStudioLayer]) {
                  var3 = -2;
               } else if ((long)this.document.getWidth() * this.document.getHeight() * this.document.getLength() > 250000L) {
                  var3 = -4;
               } else {
                  if (System.currentTimeMillis() >= this.warn) {
                     this.warn = System.currentTimeMillis() + 5000L;
                     this.status = "Старіння змінює всю схему. Натисни повторно для підтвердження.";
                     return;
                  }

                  this.warn = 0L;
                  var3 = AutoDetailer.applyDetailAndWeathering(this.document);
               }
            } else {
               this.warn = 0L;
               var3 = SelectionTools.apply(this.document, var2, this.material);
            }

            switch (var3) {
               case -4:
                  this.status = "Зменш ділянку до 250 000 клітинок.";
                  break;
               case -3:
                  this.status = "Обери доступний матеріал.";
                  break;
               case -2:
                  this.status = "Активний шар заблоковано.";
                  break;
               case -1:
                  this.status = "Спершу виділи ділянку.";
                  break;
               default:
                  this.status = "Змінено блоків: " + var3 + (var3 > 0 ? " · скасування доступне в редакторі" : "");
            }
         }
      }
   }
}
