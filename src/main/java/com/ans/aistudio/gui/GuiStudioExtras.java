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

   public GuiStudioExtras(GuiAnsStudio var1, StudioDocument var2, Viewport3DRenderer var3) {
      this.parent = var1;
      this.doc = var2;
      this.view = var3;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.w = Math.min(430, this.field_146294_l - 12);
      this.x = (this.field_146294_l - this.w) / 2;
      int var1 = (IDS.length + 1) / 2;
      int var2 = Math.min(24, Math.max(13, (this.field_146295_m - 44) / var1));
      this.h = 38 + var2 * var1;
      this.y = (this.field_146295_m - this.h) / 2;
      int var3 = (this.w - 19) / 2;

      for (int var4 = 0; var4 < IDS.length; var4++) {
         int var5 = IDS[var4];
         int var6 = this.x + 6 + var4 % 2 * (var3 + 7);
         int var7 = this.y + 32 + var4 / 2 * var2;
         String var8 = this.field_146289_q.func_78269_a(LABELS[var4], var3 - 8);
         DarkPurpleStyle.StyledButton var9 = new DarkPurpleStyle.StyledButton(var5, var6, var7, var3, var2 - 3, var8, var5 == 15);
         if (var5 == 4 && this.parent.aiRequestPending()) {
            var9.field_146124_l = false;
         }

         this.field_146292_n.add(var9);
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         long var3 = this.doc.revision();
         Object var2;
         switch (var1.field_146127_k) {
            case 1:
               var2 = new GuiStudioProjects(this.parent);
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

               var2 = new GuiAiWorkshop(this.parent, this.doc, var3x -> {
                  if (this.doc.revision() == var3) {
                     this.parent.previewResult(var3x);
                  }
               });
               break;
            case 5:
               var2 = new GuiAiProviders(this.parent);
               break;
            case 6:
               var2 = new GuiVoxelImport(this.parent, this.doc);
               break;
            case 7:
               var2 = new GuiSafetyCenter(this, this.doc, this.view);
               break;
            case 8:
               var2 = GuiAppearance.open(this);
               break;
            case 9:
               var2 = new GuiKeybinds(this);
               break;
            case 10:
               var2 = new GuiAiQuota(this);
               break;
            case 12:
               var2 = new GuiTerraformer(this.parent, this.doc);
               break;
            case 14:
               var2 = new GuiLiveLibrary(this.parent, this.doc);
               break;
            case 15:
               var2 = this.parent;
         }

         this.field_146297_k.func_147108_a((GuiScreen)var2);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.func_73731_b(this.field_146289_q, "ANS AI Studio · Додаткове", this.x + 7, this.y + 7, UiTheme.TEXT_PRIMARY);
      this.func_73731_b(this.field_146289_q, "Схеми та імпорт — у вкладці «Пресети».", this.x + 7, this.y + 19, UiTheme.TEXT_MUTED);
      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
