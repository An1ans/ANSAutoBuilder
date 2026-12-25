package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   public GuiSelectionTools(GuiScreen guiScreen, StudioDocument studioDocument, BlockEntry blockEntry) {
      this.parent = guiScreen;
      this.document = studioDocument;
      this.material = blockEntry;
   }

   private int left() {
      return Math.max(6, (this.width - 380) / 2);
   }

   private int top() {
      return Math.max(5, (this.height - 182) / 2);
   }

   public void initGui() {
      this.buttonList.clear();
      int left2 = this.left();
      int index = this.top() + 42;
      int index2 = this.width - 2 * left2;

      for (int index3 = 0; index3 < 7; index3++) {
         int index4 = index3 % 2;
         this.buttonList
            .add(
               new UiTheme.FlatButton(index3, left2 + index4 * (index2 / 2), index + index3 / 2 * 23, index2 / 2 - 4, 20, SelectionTools.NAMES[index3], UiTheme.ACCENT_CYAN)
            );
      }

      this.buttonList.add(new UiTheme.FlatButton(8, left2 + index2 / 2, index + 69, index2 / 2 - 4, 20, "Назад", UiTheme.ACCENT_CYAN));
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      DarkPurpleStyle.drawOrnatePanel(this.left() - 6, this.top() - 6, this.width - 2 * this.left() + 8, 172);
      this.drawCenteredString(this.fontRendererObj, "Інструменти ділянки та автодекор", this.width / 2, this.top() + 5, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "4 інструменти · нові блоки тільки в порожніх клітинках", this.left(), this.top() + 22, UiTheme.TEXT_DIM);
      super.drawScreen(index, index2, scale);
      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.status, this.width - 2 * this.left()),
         this.left(),
         this.top() + 145,
         UiTheme.TEXT_PRIMARY
      );
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         int id2 = guiButton.id;
         if (id2 == 8) {
            this.mc.displayGuiScreen(this.parent);
         } else {
            int index;
            if (id2 == 6) {
               if (this.document.layerLocked[this.document.activeStudioLayer]) {
                  index = -2;
               } else if ((long)this.document.getWidth() * this.document.getHeight() * this.document.getLength() > 250000L) {
                  index = -4;
               } else {
                  if (System.currentTimeMillis() >= this.warn) {
                     this.warn = System.currentTimeMillis() + 5000L;
                     this.status = "Старіння змінює всю схему. Натисни повторно для підтвердження.";
                     return;
                  }

                  this.warn = 0L;
                  index = AutoDetailer.applyDetailAndWeathering(this.document);
               }
            } else {
               this.warn = 0L;
               index = SelectionTools.apply(this.document, id2, this.material);
            }

            switch (index) {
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
                  this.status = "Змінено блоків: " + index + (index > 0 ? " · скасування доступне в редакторі" : "");
            }
         }
      }
   }
}
