package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.CablePipeTierManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiCableTierSwap extends GuiScreen {
   private static final int ROW_H = 26;
   private static final int BTN_ALL_UP = 1;
   private static final int BTN_ALL_DOWN = 2;
   private static final int BTN_CABLES_UP = 3;
   private static final int BTN_CABLES_DOWN = 4;
   private static final int BTN_PIPES_UP = 5;
   private static final int BTN_PIPES_DOWN = 6;
   private static final int BTN_REFRESH = 7;
   private static final int BTN_BACK = 8;
   private final GuiScreen parentScreen;
   private final boolean useEditorScene;
   private List<CablePipeTierManager.Entry> entries = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private int scrollOffset = 0;
   private String lastStatus = "";

   public GuiCableTierSwap(GuiScreen var1, boolean var2) {
      this.parentScreen = var1;
      this.useEditorScene = var2;
      this.rescan();
   }

   private void rescan() {
      this.entries = CablePipeTierManager.scanActive(this.useEditorScene);
      int var1 = Math.max(0, this.entries.size() - Math.max(1, this.visibleRows));
      if (this.scrollOffset > var1) {
         this.scrollOffset = var1;
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 18, 560);
      this.panelH = Math.min(this.field_146295_m - 18, 330);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      int var1 = this.panelY + 38;
      int var2 = (this.panelW - 44) / 3;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 12, var1, var2 / 2 - 2, 18, "Усі ↑", true));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, this.panelX + 12 + var2 / 2 + 2, var1, var2 / 2 - 2, 18, "Усі ↓", false));
      int var3 = this.panelX + 22 + var2;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(3, var3, var1, var2 / 2 - 2, 18, "Кабелі ↑", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(4, var3 + var2 / 2 + 2, var1, var2 / 2 - 2, 18, "Кабелі ↓", false));
      int var4 = this.panelX + 32 + var2 * 2;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(5, var4, var1, var2 / 2 - 2, 18, "Труби ↑", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(6, var4 + var2 / 2 + 2, var1, var2 / 2 - 2, 18, "Труби ↓", false));
      this.listX = this.panelX + 12;
      this.listY = this.panelY + 62;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - 110;
      this.visibleRows = Math.max(3, (this.listH - 4) / 26);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(7, this.panelX + 12, this.panelY + this.panelH - 30, 130, 20, "Оновити список", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 122, this.panelY + this.panelH - 30, 110, 20, "Назад", true));
      this.rescan();
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 1:
            int var7 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, true, true);
            this.lastStatus = "§aПідвищено тір (+1) для §e" + var7 + " §aкабелів/труб.";
            this.rescan();
            break;
         case 2:
            int var6 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, true, true);
            this.lastStatus = "§eПонижено тір (-1) для §f" + var6 + " §eкабелів/труб.";
            this.rescan();
            break;
         case 3:
            int var5 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, true, false);
            this.lastStatus = "§aПідвищено кабелі/проводи (+1): §e" + var5 + " §aшт.";
            this.rescan();
            break;
         case 4:
            int var4 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, true, false);
            this.lastStatus = "§eПонижено кабелі/проводи (-1): §f" + var4 + " §eшт.";
            this.rescan();
            break;
         case 5:
            int var3 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, 1, false, true);
            this.lastStatus = "§aПідвищено труби (+1): §e" + var3 + " §aшт.";
            this.rescan();
            break;
         case 6:
            int var2 = CablePipeTierManager.applyTierShift(this.useEditorScene, null, -1, false, true);
            this.lastStatus = "§eПонижено труби (-1): §f" + var2 + " §eшт.";
            this.rescan();
            break;
         case 7:
            this.rescan();
            this.lastStatus = "§7Список оновлено.";
            break;
         case 8:
            this.field_146297_k.func_147108_a(this.parentScreen);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (var3 == 0) {
         byte var4 = 78;
         byte var5 = 50;
         byte var6 = 18;
         int var7 = this.listX + this.listW - var4 - 6;
         int var8 = var7 - var5 - 4;
         int var9 = var8 - var5 - 4;

         for (int var10 = 0; var10 < this.visibleRows; var10++) {
            int var11 = this.scrollOffset + var10;
            if (var11 >= this.entries.size()) {
               break;
            }

            final CablePipeTierManager.Entry var12 = this.entries.get(var11);
            int var13 = this.listY + 2 + var10 * 26;
            int var14 = var13 + 4;
            if (var1 >= var7 && var1 <= var7 + var4 && var2 >= var14 && var2 <= var14 + var6) {
               this.field_146297_k
                  .func_147108_a(
                     new GuiRegistryBlockPicker(
                        this,
                        "Заміна: " + this.trim(var12.displayName, 26),
                        GuiRegistryBlockPicker.FilterMode.CABLES_AND_PIPES,
                        "",
                        new GuiRegistryBlockPicker.Callback() {
                           @Override
                           public void onPicked(GuiRegistryBlockPicker.PickResult var1) {
                              int var2x = CablePipeTierManager.replaceEntryWithPicked(GuiCableTierSwap.this.useEditorScene, var12, var1);
                              GuiCableTierSwap.this.lastStatus = "§aЗамінено " + var2x + " шт. на §b" + GuiCableTierSwap.this.trim(var1.displayName, 24);
                              GuiCableTierSwap.this.rescan();
                           }
                        }
                     )
                  );
               return;
            }

            if (var12.tierIdx >= 0) {
               if (var1 >= var8 && var1 <= var8 + var5 && var2 >= var14 && var2 <= var14 + var6) {
                  int var16 = CablePipeTierManager.applyTierShift(this.useEditorScene, var12.key, 1, true, true);
                  this.lastStatus = "§aПідвищено " + var12.displayName + " (+1): §e" + var16 + " §aшт.";
                  this.rescan();
                  return;
               }

               if (var1 >= var9 && var1 <= var9 + var5 && var2 >= var14 && var2 <= var14 + var6) {
                  int var15 = CablePipeTierManager.applyTierShift(this.useEditorScene, var12.key, -1, true, true);
                  this.lastStatus = "§eПонижено " + var12.displayName + " (-1): §f" + var15 + " §eшт.";
                  this.rescan();
                  return;
               }
            }
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.entries.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      String var4 = this.useEditorScene ? "Редактор" : "Активна схема";
      this.func_73732_a(this.field_146289_q, "§lАвтозаміна тірів кабелів і труб (" + var4 + ")", this.panelX + this.panelW / 2, this.panelY + 11, -1906448);
      this.func_73732_a(
         this.field_146289_q,
         "§7Показано всі знайдені кабелі, проводи та труби — підвищуйте або понижуйте тір одним кліком",
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         -7035976
      );
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.entries.isEmpty()) {
         this.func_73732_a(
            this.field_146289_q, "У схемі не знайдено кабелів або труб.", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976
         );
      } else {
         byte var5 = 78;
         byte var6 = 50;
         byte var7 = 18;
         int var8 = this.listX + this.listW - var5 - 6;
         int var9 = var8 - var6 - 4;
         int var10 = var9 - var6 - 4;

         for (int var11 = 0; var11 < this.visibleRows; var11++) {
            int var12 = this.scrollOffset + var11;
            if (var12 >= this.entries.size()) {
               break;
            }

            CablePipeTierManager.Entry var13 = this.entries.get(var12);
            int var14 = this.listY + 2 + var11 * 26;
            int var15 = var14 + 4;
            this.field_146289_q.func_78276_b("[" + var13.kind.label + "]", this.listX + 6, var14 + 4, var13.kind.color);
            this.field_146289_q.func_78276_b(this.trim(var13.displayName, 28), this.listX + 102, var14 + 4, -1906448);
            String var16 = "Тір: §e" + var13.tierName + " §7| Кількість: §f" + var13.count;
            this.field_146289_q.func_78276_b(var16, this.listX + 6, var14 + 15, -7035976);
            boolean var17 = var1 >= var8 && var1 <= var8 + var5 && var2 >= var15 && var2 <= var15 + var7;
            this.drawBtn(var8, var15, var5, var7, "Замінити (NEI)", var17 ? -866440318 : -1439950270, var17 ? -1726149 : DarkPurpleStyle.BORDER_PURPLE);
            if (var13.tierIdx >= 0) {
               boolean var18 = var1 >= var10 && var1 <= var10 + var6 && var2 >= var15 && var2 <= var15 + var7;
               this.drawBtn(
                  var10,
                  var15,
                  var6,
                  var7,
                  "↓ -1",
                  var18 ? -867556742 : DarkPurpleStyle.CARD_BG,
                  var18 ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED
               );
               boolean var19 = var1 >= var9 && var1 <= var9 + var6 && var2 >= var15 && var2 <= var15 + var7;
               this.drawBtn(var9, var15, var6, var7, "↑ +1", var19 ? -869503415 : -1440921808, var19 ? -9834322 : -13730510);
            }
         }
      }

      if (!this.lastStatus.isEmpty()) {
         this.field_146289_q.func_78276_b(this.lastStatus, this.panelX + 150, this.panelY + this.panelH - 24, -1906448);
      }

      super.func_73863_a(var1, var2, var3);
   }

   private void drawBtn(int var1, int var2, int var3, int var4, String var5, int var6, int var7) {
      Gui.func_73734_a(var1, var2, var1 + var3, var2 + var4, var6);
      Gui.func_73734_a(var1, var2, var1 + var3, var2 + 1, var7);
      Gui.func_73734_a(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var7);
      Gui.func_73734_a(var1, var2, var1 + 1, var2 + var4, var7);
      Gui.func_73734_a(var1 + var3 - 1, var2, var1 + var3, var2 + var4, var7);
      this.func_73732_a(this.field_146289_q, var5, var1 + var3 / 2, var2 + 5, -1906448);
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
