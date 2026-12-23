package com.ans.autobuilder.client.gui;

import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.KeybindHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiKeybinds extends GuiScreen {
   private static final int ROW_H = 24;
   private static final int BTN_RESET_ALL = 1;
   private static final int BTN_BACK = 2;
   private final GuiScreen parentScreen;
   private GuiTextField tfSearch;
   private String searchText = "";
   private int scrollOffset = 0;
   private KeyBinding waitingForKey = null;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private final List<KeyBinding> filtered = new ArrayList<>();

   public GuiKeybinds(GuiScreen var1) {
      this.parentScreen = var1;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 24, 520);
      this.panelH = Math.min(this.field_146295_m - 24, 310);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.field_146289_q, this.panelX + 16, this.panelY + 34, this.panelW - 32, 18);
      this.tfSearch.func_146203_f(48);
      this.tfSearch.func_146180_a(this.searchText);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 58;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 96;
      this.visibleRows = Math.max(3, (this.listH - 4) / 24);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 30, 150, 20, "Скинути всі", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 136, this.panelY + this.panelH - 30, 120, 20, "Назад", true));
      this.rebuildFiltered();
   }

   private List<KeyBinding> combinedKeys() {
      ArrayList var1 = new ArrayList<>(KeybindHandler.ALL_KEYS);

      for (KeyBinding var5 : new KeyBinding[]{
         ClientProxy.keyOpenStudio, ClientProxy.keyOpenAi, ClientProxy.keyOpenReplace, ClientProxy.keyToggleOverlay, ClientProxy.keyQuickPush
      }) {
         if (var5 != null && !var1.contains(var5)) {
            var1.add(var5);
         }
      }

      return var1;
   }

   private String titleFor(KeyBinding var1) {
      String var2 = var1.func_151464_g();
      if ("key.ans_ai_studio.open".equals(var2)) {
         return "Studio: редактор";
      } else if ("key.ans_ai_studio.open_ai".equals(var2)) {
         return "Studio: AI чат";
      } else if ("key.ans_ai_studio.open_replace".equals(var2)) {
         return "Studio: пресети";
      } else if ("key.ans_ai_studio.toggle_overlay".equals(var2)) {
         return "Studio: оверлей";
      } else {
         return "key.ans_ai_studio.quick_push".equals(var2) ? "Studio: передати в Schematica" : var2;
      }
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String var1 = this.searchText == null ? "" : this.searchText.trim().toLowerCase();

      for (KeyBinding var3 : this.combinedKeys()) {
         String var4 = this.titleFor(var3).toLowerCase(Locale.ROOT);
         String var5 = this.getKeyName(var3.func_151463_i()).toLowerCase();
         if (var1.isEmpty() || var4.contains(var1) || var5.contains(var1)) {
            this.filtered.add(var3);
         }
      }

      int var6 = Math.max(0, this.filtered.size() - this.visibleRows);
      if (this.scrollOffset > var6) {
         this.scrollOffset = var6;
      }
   }

   private String getKeyName(int var1) {
      if (var1 != 0 && var1 != 0) {
         try {
            String var2 = Keyboard.getKeyName(var1);
            return var2 != null ? var2 : "KEY_" + var1;
         } catch (Throwable var3) {
            return "KEY_" + var1;
         }
      } else {
         return "Немає";
      }
   }

   private String findConflict(KeyBinding var1) {
      int var2 = var1.func_151463_i();
      if (var2 != 0 && var2 != 0) {
         if (this.field_146297_k != null && this.field_146297_k.field_71474_y != null && this.field_146297_k.field_71474_y.field_74324_K != null) {
            KeyBinding[] var3 = this.field_146297_k.field_71474_y.field_74324_K;

            for (int var4 = 0; var4 < var3.length; var4++) {
               KeyBinding var5 = var3[var4];
               if (var5 != var1 && var5.func_151463_i() == var2) {
                  return var5.func_151464_g();
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 2) {
         this.waitingForKey = null;
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1) {
         this.waitingForKey = null;

         for (KeyBinding var3 : this.combinedKeys()) {
            var3.func_151462_b(var3.func_151469_h());
         }

         KeyBinding.func_74508_b();
         this.field_146297_k.field_71474_y.func_74303_b();
         this.rebuildFiltered();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.waitingForKey != null) {
         if (var2 == 1) {
            this.waitingForKey.func_151462_b(0);
         } else {
            this.waitingForKey.func_151462_b(var2);
         }

         KeyBinding.func_74508_b();
         this.field_146297_k.field_71474_y.func_74303_b();
         this.waitingForKey = null;
         this.rebuildFiltered();
      } else if (this.tfSearch != null && this.tfSearch.func_146206_l()) {
         this.tfSearch.func_146201_a(var1, var2);
         this.searchText = this.tfSearch.func_146179_b();
         this.scrollOffset = 0;
         this.rebuildFiltered();
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (this.waitingForKey != null) {
         this.waitingForKey = null;
      } else {
         super.func_73864_a(var1, var2, var3);
         if (this.tfSearch != null) {
            this.tfSearch.func_146192_a(var1, var2, var3);
         }

         if (var3 == 0) {
            byte var4 = 54;
            byte var5 = 92;
            int var6 = this.listX + this.listW - var4 - 6;
            int var7 = var6 - var5 - 6;

            for (int var8 = 0; var8 < this.visibleRows; var8++) {
               int var9 = this.scrollOffset + var8;
               if (var9 >= this.filtered.size()) {
                  break;
               }

               KeyBinding var10 = this.filtered.get(var9);
               int var11 = this.listY + 2 + var8 * 24;
               int var12 = var11 + 3;
               byte var13 = 18;
               if (var1 >= var7 && var1 <= var7 + var5 && var2 >= var12 && var2 <= var12 + var13) {
                  this.waitingForKey = var10;
                  return;
               }

               if (var1 >= var6 && var1 <= var6 + var4 && var2 >= var12 && var2 <= var12 + var13) {
                  var10.func_151462_b(var10.func_151469_h());
                  KeyBinding.func_74508_b();
                  this.field_146297_k.field_71474_y.func_74303_b();
                  this.rebuildFiltered();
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
         int var2 = Math.max(0, this.filtered.size() - this.visibleRows);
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
      this.func_73732_a(this.field_146289_q, "§lГарячі клавіші ANS AutoBuilder", this.panelX + this.panelW / 2, this.panelY + 11, -1906448);
      this.func_73732_a(
         this.field_146289_q,
         this.waitingForKey != null ? "§eНатисніть нову клавішу (ESC — очистити)..." : "§7Пошук, перепризначення та перевірка конфліктів клавіш",
         this.panelX + this.panelW / 2,
         this.panelY + 22,
         -7035976
      );
      if (this.tfSearch != null) {
         this.tfSearch.func_146194_f();
      }

      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.filtered.isEmpty()) {
         this.func_73732_a(this.field_146289_q, "Нічого не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976);
      } else {
         byte var4 = 54;
         byte var5 = 92;
         int var6 = this.listX + this.listW - var4 - 6;
         int var7 = var6 - var5 - 6;

         for (int var8 = 0; var8 < this.visibleRows; var8++) {
            int var9 = this.scrollOffset + var8;
            if (var9 >= this.filtered.size()) {
               break;
            }

            KeyBinding var10 = this.filtered.get(var9);
            int var11 = this.listY + 2 + var8 * 24;
            String var12 = this.findConflict(var10);
            String var13 = this.field_146289_q.func_78269_a(this.titleFor(var10), Math.max(20, var7 - this.listX - 14));
            this.field_146289_q.func_78276_b(var13, this.listX + 8, var11 + 4, -1906448);
            if (var12 != null) {
               this.field_146289_q
                  .func_78276_b(
                     this.field_146289_q.func_78269_a("§c⚠ Конфлікт: §f" + var12, Math.max(20, var7 - this.listX - 14)), this.listX + 8, var11 + 14, -34936
                  );
            }

            int var14 = var11 + 3;
            byte var15 = 18;
            boolean var16 = this.waitingForKey == var10;
            boolean var17 = var1 >= var7 && var1 <= var7 + var5 && var2 >= var14 && var2 <= var14 + var15;
            int var18 = var16 ? -866440318 : (var17 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG);
            int var19 = var16 ? -1726149 : (var12 != null ? -43674 : DarkPurpleStyle.BORDER_PURPLE);
            this.drawBorderedRect(var7, var14, var5, var15, var18, var19);
            String var20 = var16 ? "§e> ? <" : (var12 != null ? "§c" : "§f") + this.getKeyName(var10.func_151463_i());
            this.func_73732_a(this.field_146289_q, var20, var7 + var5 / 2, var14 + 5, 16777215);
            boolean var21 = var1 >= var6 && var1 <= var6 + var4 && var2 >= var14 && var2 <= var14 + var15;
            this.drawBorderedRect(var6, var14, var4, var15, var21 ? -868537766 : -1725883856, DarkPurpleStyle.BORDER_MUTED);
            this.func_73732_a(this.field_146289_q, "Скинути", var6 + var4 / 2, var14 + 5, -7035976);
         }
      }

      this.func_73732_a(
         this.field_146289_q,
         "§7За замовчуванням: §eAlt + H §7— панель/підсвітка позицій  |  §eCtrl + ЛКМ §7— швидка заміна блока",
         this.panelX + this.panelW / 2,
         this.panelY + this.panelH - 42,
         -7035976
      );
      super.func_73863_a(var1, var2, var3);
   }

   private void drawBorderedRect(int var1, int var2, int var3, int var4, int var5, int var6) {
      Gui.func_73734_a(var1, var2, var1 + var3, var2 + var4, var5);
      Gui.func_73734_a(var1, var2, var1 + var3, var2 + 1, var6);
      Gui.func_73734_a(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var6);
      Gui.func_73734_a(var1, var2, var1 + 1, var2 + var4, var6);
      Gui.func_73734_a(var1 + var3 - 1, var2, var1 + var3, var2 + var4, var6);
   }

   public boolean func_73868_f() {
      return false;
   }
}
