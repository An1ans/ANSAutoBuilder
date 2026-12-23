package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Terraformer;
import com.ans.aistudio.editor.Viewport3DRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class GuiTerraformer extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument source;
   private final Viewport3DRenderer viewport = new Viewport3DRenderer();
   private StudioDocument candidate;
   private GuiTextField[] fields = new GuiTextField[7];
   private final String[] values = new String[]{"64", "36", "64", "9041", "16", "10", "4"};
   private boolean sculpt = false;
   private boolean fluid = false;
   private boolean section = false;
   private boolean dragging = false;
   private int shape = 2;
   private int edit = 0;
   private int palette = 0;
   private int panelWidth;
   private int previewWidth;
   private int lastX;
   private int lastY;
   private long baseRevision = -1L;
   private String status = "Задайте параметри і натисніть «Перегляд»";

   public GuiTerraformer(GuiScreen var1, StudioDocument var2) {
      if (var2 == null) {
         throw new IllegalArgumentException("Потрібен проєкт");
      } else {
         this.parent = var1;
         this.source = var2;
         this.viewport.cinematic = true;
         this.viewport.showAxes = false;
         this.viewport.showHandles = false;
         this.viewport.grid = false;
      }
   }

   private void remember() {
      for (int var1 = 0; var1 < this.fields.length; var1++) {
         if (this.fields[var1] != null) {
            this.values[var1] = this.fields[var1].func_146179_b();
         }
      }
   }

   private void invalidate() {
      this.candidate = null;
      this.baseRevision = -1L;
      this.status = "Параметри змінено — оновіть перегляд";
   }

   public void func_73866_w_() {
      this.remember();
      Keyboard.enableRepeatEvents(true);
      this.field_146292_n.clear();
      this.panelWidth = Math.min(218, Math.max(150, this.field_146294_l / 2));
      this.previewWidth = this.field_146294_l - this.panelWidth - 12;
      int var1 = 10 + this.pnel();
      int var2 = (this.panelWidth - 29) / 2;
      this.add(1, var1, 28, var2, this.sculpt ? "Редактор" : "Генератор", true);
      this.add(2, var1 + var2 + 3, 28, var2, "Вийти", false);
      this.add(3, var1, 49, 18, "<", false);
      this.add(4, var1 + this.panelWidth - 37, 49, 18, ">", false);
      this.add(5, var1, 73, this.panelWidth - 19, Terraformer.Palette.values()[this.palette].label, false);
      int var3 = (this.panelWidth - 25) / 3;

      for (int var4 = 0; var4 < 3; var4++) {
         this.field(var4, var1 + var4 * (var3 + 2), 104, var3, !this.sculpt);
      }

      for (int var6 = 3; var6 <= 4; var6++) {
         this.field(var6, var1 + (var6 - 3) * (var2 + 3), 132, var2, true);
      }

      for (int var7 = 5; var7 <= 6; var7++) {
         this.field(var7, var1 + (var7 - 5) * (var2 + 3), 160, var2, true);
      }

      this.add(6, var1, 181, this.panelWidth - 19, this.fluid ? "Джерела (не принтер)" : "Вода: синє скло", this.fluid);
      int var8 = this.field_146295_m - 27;
      this.add(7, var1, var8, var2, "Перегляд", true);
      GuiButton var5 = this.add(8, var1 + var2 + 3, var8, var2, "Застосувати", true);
      var5.field_146124_l = this.candidate != null;
      this.add(9, 8, this.field_146295_m - 27, Math.max(48, this.previewWidth / 2 - 6), this.section ? "Зріз: увімк." : "Зріз: вимк.", this.section);
      this.add(10, Math.max(58, this.previewWidth / 2 + 5), this.field_146295_m - 27, Math.max(48, this.previewWidth / 2 - 6), "Камера", false);
   }

   private int pnel() {
      return this.field_146294_l - this.panelWidth;
   }

   private GuiButton add(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(var1, var2, var3, var4, 18, this.field_146289_q.func_78269_a(var5, var4 - 5), UiTheme.ACCENT_CYAN);
      if (var6) {
         var7.kind = 3;
      }

      this.field_146292_n.add(var7);
      return var7;
   }

   private void field(int var1, int var2, int var3, int var4, boolean var5) {
      GuiTextField var6 = new GuiTextField(this.field_146289_q, var2, var3, var4, 17);
      var6.func_146203_f(var1 == 3 ? 11 : 4);
      var6.func_146180_a(this.values[var1]);
      var6.func_146184_c(var5);
      this.fields[var1] = var6;
   }

   private int value(int var1) {
      return Integer.parseInt(this.fields[var1].func_146179_b().trim());
   }

   private void preview() {
      try {
         Terraformer.Params var1 = new Terraformer.Params(
            this.value(3), this.value(4), this.value(5), this.value(6), Terraformer.Palette.values()[this.palette], this.fluid
         );
         long var2 = System.nanoTime();
         StudioDocument var4 = this.sculpt
            ? Terraformer.edit(this.source, Terraformer.Edit.values()[this.edit], var1)
            : Terraformer.generate(Terraformer.Shape.values()[this.shape], this.value(0), this.value(1), this.value(2), var1);
         this.candidate = var4;
         this.baseRevision = this.source.revision();
         this.status = "Перегляд • "
            + var4.getWidth()
            + "×"
            + var4.getHeight()
            + "×"
            + var4.getLength()
            + " • "
            + (System.nanoTime() - var2) / 1000000L
            + " мс";
         this.func_73866_w_();
      } catch (IllegalArgumentException var5) {
         this.invalidate();
         this.status = var5.getMessage();
         if (this.status == null || this.status.isEmpty()) {
            this.status = "Перевірте параметри";
         }

         this.func_73866_w_();
      }
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 1:
            this.sculpt = !this.sculpt;
            this.invalidate();
            this.func_73866_w_();
            return;
         case 2:
            this.field_146297_k.func_147108_a(this.parent);
            return;
         case 3:
         case 4:
            int var2 = var1.field_146127_k == 3 ? -1 : 1;
            if (this.sculpt) {
               this.edit = Math.floorMod(this.edit + var2, Terraformer.Edit.values().length);
            } else {
               this.shape = Math.floorMod(this.shape + var2, Terraformer.Shape.values().length);
            }

            this.invalidate();
            this.func_73866_w_();
            return;
         case 5:
            this.palette = (this.palette + 1) % Terraformer.Palette.values().length;
            this.invalidate();
            this.func_73866_w_();
            return;
         case 6:
            this.fluid = !this.fluid;
            this.invalidate();
            this.func_73866_w_();
            return;
         case 7:
            this.preview();
            return;
         case 8:
            if (this.candidate == null) {
               return;
            } else {
               if (this.source.revision() != this.baseRevision) {
                  this.invalidate();
                  this.status = "Сцена змінилась. Оновіть перегляд.";
                  this.func_73866_w_();
                  return;
               }

               this.source.recordTransform(this.sculpt ? "Terraform selection" : "Generate terrain", this.source.createSnapshot());
               this.source.restoreSnapshot(this.candidate.createSnapshot());
               this.source.setName(this.candidate.getName());
               this.field_146297_k.func_147108_a(this.parent);
               return;
            }
         case 9:
            this.section = !this.section;
            this.func_73866_w_();
            return;
         case 10:
            this.viewport.pitch = 28.0F;
            this.viewport.yaw = 38.0F;
            this.viewport.zoom = 1.0F;
            this.viewport.panX = this.viewport.panY = 0.0F;
            return;
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      UiTheme.drawPanel(5, 5, this.previewWidth, this.field_146295_m - 35, UiTheme.BG_INPUT, UiTheme.BORDER_SUBTLE);
      UiTheme.drawPanel(this.pnel() + 3, 5, this.panelWidth - 8, this.field_146295_m - 10, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.func_73731_b(this.field_146289_q, "WORLD TERRAFORMER", 11, 11, UiTheme.TEXT_PRIMARY);
      this.func_73731_b(
         this.field_146289_q,
         this.field_146289_q.func_78269_a(this.candidate != null ? "Кандидат" : "Поточна схема", this.previewWidth - 12),
         11,
         23,
         UiTheme.TEXT_MUTED
      );
      StudioDocument var4 = this.candidate == null ? this.source : this.candidate;
      this.viewport.cutAxis = this.section ? 1 : 0;
      this.viewport.cutPlane = var4.getWidth() / 2;
      this.viewport.render(var4, 7, 35, this.previewWidth - 4, this.field_146295_m - 117);
      if (this.sculpt) {
         this.func_73731_b(
            this.field_146289_q,
            this.field_146289_q.func_78269_a("Будівлі з природних блоків", this.previewWidth - 12),
            11,
            this.field_146295_m - 79,
            UiTheme.ACCENT_AMBER
         );
         this.func_73731_b(
            this.field_146289_q,
            this.field_146289_q.func_78269_a("теж можуть змінитися!", this.previewWidth - 12),
            11,
            this.field_146295_m - 68,
            UiTheme.ACCENT_AMBER
         );
      } else if (this.fluid) {
         this.func_73731_b(
            this.field_146289_q,
            this.field_146289_q.func_78269_a("Рідина: може не будуватися", this.previewWidth - 12),
            11,
            this.field_146295_m - 79,
            UiTheme.ACCENT_AMBER
         );
         this.func_73731_b(
            this.field_146289_q, this.field_146289_q.func_78269_a("автопринтером", this.previewWidth - 12), 11, this.field_146295_m - 68, UiTheme.ACCENT_AMBER
         );
      }

      this.func_73731_b(
         this.field_146289_q,
         this.field_146289_q.func_78269_a(this.status == null ? "" : this.status, this.previewWidth - 12),
         11,
         this.field_146295_m - 57,
         UiTheme.ACCENT_AMBER
      );
      this.func_73731_b(
         this.field_146289_q,
         this.field_146289_q.func_78269_a(this.sculpt ? "Редагування лише виділення" : "Застосування замінить схему", this.previewWidth - 12),
         11,
         this.field_146295_m - 45,
         UiTheme.TEXT_MUTED
      );
      int var5 = this.pnel() + 10;
      this.func_73731_b(this.field_146289_q, "ТЕРАФОРМУВАННЯ", var5, 12, UiTheme.TEXT_PRIMARY);
      this.func_73732_a(
         this.field_146289_q,
         this.field_146289_q
            .func_78269_a(this.sculpt ? Terraformer.Edit.values()[this.edit].label : Terraformer.Shape.values()[this.shape].label, this.panelWidth - 62),
         this.pnel() + this.panelWidth / 2,
         54,
         UiTheme.TEXT_PRIMARY
      );
      this.func_73731_b(this.field_146289_q, this.sculpt ? "Розміри — з виділення" : "X / Y / Z", var5, 95, UiTheme.TEXT_DIM);
      this.func_73731_b(this.field_146289_q, "Seed / сила", var5, 123, UiTheme.TEXT_DIM);
      this.func_73731_b(this.field_146289_q, "Висота води / крок терас", var5, 151, UiTheme.TEXT_DIM);

      for (GuiTextField var9 : this.fields) {
         var9.func_146194_f();
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      GuiTextField[] var4 = this.fields;
      super.func_73864_a(var1, var2, var3);
      if (this.field_146297_k.field_71462_r == this) {
         if (var4 == this.fields) {
            for (GuiTextField var8 : this.fields) {
               var8.func_146192_a(var1, var2, var3);
            }
         }

         if (var1 < this.previewWidth && var2 >= 35 && var2 < this.field_146295_m - 82) {
            this.dragging = true;
            this.lastX = var1;
            this.lastY = var2;
         }
      }
   }

   protected void func_146273_a(int var1, int var2, int var3, long var4) {
      if (this.dragging) {
         this.viewport.yaw = this.viewport.yaw + (var1 - this.lastX);
         this.viewport.pitch = Math.max(-89.0F, Math.min(89.0F, this.viewport.pitch + (var2 - this.lastY) * 0.65F));
         this.lastX = var1;
         this.lastY = var2;
      }
   }

   protected void func_146286_b(int var1, int var2, int var3) {
      super.func_146286_b(var1, var2, var3);
      this.dragging = false;
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         this.viewport.zoom = Math.max(0.1F, Math.min(5.0F, this.viewport.zoom * (var1 > 0 ? 1.12F : 0.89F)));
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (var2 == 28) {
         this.preview();
      } else {
         for (GuiTextField var6 : this.fields) {
            if (var6.func_146201_a(var1, var2)) {
               this.invalidate();

               for (Object var8 : this.field_146292_n) {
                  if (var8 instanceof GuiButton && ((GuiButton)var8).field_146127_k == 8) {
                     ((GuiButton)var8).field_146124_l = false;
                  }
               }

               return;
            }
         }
      }
   }

   public void func_73876_c() {
      for (GuiTextField var4 : this.fields) {
         var4.func_146178_a();
      }
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean func_73868_f() {
      return false;
   }
}
