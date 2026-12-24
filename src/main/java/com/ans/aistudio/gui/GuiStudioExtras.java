package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.GuiAppearance;
import com.ans.autobuilder.client.gui.GuiKeybinds;
import com.ans.autobuilder.client.gui.GuiLiveLibrary;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public final class GuiStudioExtras extends GuiScreen {
   private final GuiAnsStudio parent;
   private final StudioDocument doc;
   private final Viewport3DRenderer view;
   private int x;
   private int y;
   private int w;
   private int h;
   private static final int[] IDS = new int[]{1, 4, 5, 6, 7, 8, 9, 10, 12, 14, 15};
   private static final String[] LABELS = new String[]{
      "Проєкти та версії",
      "Помічник схем",
      "AI-провайдери",
      "Імпорт OBJ / STL / висот",
      "Діагностика та FPS",
      "Оформлення",
      "Гарячі клавіші",
      "Економія AI",
      "Тераформер",
      "Спільне редагування",
      "Назад"
   };

   public GuiStudioExtras(GuiAnsStudio guiAnsStudio, StudioDocument studioDocument, Viewport3DRenderer viewport3DRenderer) {
      this.parent = guiAnsStudio;
      this.doc = studioDocument;
      this.view = viewport3DRenderer;
   }

   public void initGui() {
      this.buttonList.clear();
      this.w = Math.min(430, this.width - 12);
      this.x = (this.width - this.w) / 2;
      int index = (IDS.length + 1) / 2;
      int min2 = Math.min(24, Math.max(13, (this.height - 44) / index));
      this.h = 38 + min2 * index;
      this.y = (this.height - this.h) / 2;
      int index2 = (this.w - 19) / 2;

      for (int index3 = 0; index3 < IDS.length; index3++) {
         int index4 = IDS[index3];
         int index5 = this.x + 6 + index3 % 2 * (index2 + 7);
         int index6 = this.y + 32 + index3 / 2 * min2;
         String trimStringToWidth2 = this.fontRendererObj.trimStringToWidth(LABELS[index3], index2 - 8);
         DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(index4, index5, index6, index2, min2 - 3, trimStringToWidth2, index4 == 15);
         if (index4 == 4 && this.parent.aiRequestPending()) {
            styledButton.enabled = false;
         }

         this.buttonList.add(styledButton);
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         long revision2 = this.doc.revision();
         Object object;
         switch (guiButton.id) {
            case 1:
               object = new GuiStudioProjects(this.parent);
               break;
            case 2:
            case 3:
            case 11:
            case 13:
            default:
               return;
            case 4:
               if (this.parent.aiRequestPending()) {
                  return;
               }

               object = new GuiAiWorkshop(this.parent, this.doc, value -> {
                  if (this.doc.revision() == revision2) {
                     this.parent.previewResult(value);
                  }
               });
               break;
            case 5:
               object = new GuiAiProviders(this.parent);
               break;
            case 6:
               object = new GuiVoxelImport(this.parent, this.doc);
               break;
            case 7:
               object = new GuiSafetyCenter(this, this.doc, this.view);
               break;
            case 8:
               object = GuiAppearance.open(this);
               break;
            case 9:
               object = new GuiKeybinds(this);
               break;
            case 10:
               object = new GuiAiQuota(this);
               break;
            case 12:
               object = new GuiTerraformer(this.parent, this.doc);
               break;
            case 14:
               object = new GuiLiveLibrary(this.parent, this.doc);
               break;
            case 15:
               object = this.parent;
         }

         this.mc.displayGuiScreen((GuiScreen)object);
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      drawRect(0, 0, this.width, this.height, UiTheme.BG_BACKDROP);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.drawString(this.fontRendererObj, "ANS AI Studio · Додаткове", this.x + 7, this.y + 7, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, "Схеми та імпорт — у вкладці «Пресети».", this.x + 7, this.y + 19, UiTheme.TEXT_MUTED);
      super.drawScreen(index, index2, scale);
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         super.keyTyped(ch, index);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
