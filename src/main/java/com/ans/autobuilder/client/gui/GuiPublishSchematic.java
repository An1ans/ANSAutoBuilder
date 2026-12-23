package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicUploadChunk;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.SchematicGuard;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

@SideOnly(Side.CLIENT)
public class GuiPublishSchematic extends GuiScreen {
   private final GuiScreen parentScreen;
   private final File file;
   private int selectedCat = PublicSchematicManager.CATEGORIES.length - 1;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private String errorMsg = null;
   private int visibility = 0;
   private GuiTextField members;
   private DarkPurpleStyle.StyledButton access;
   private int rowHeight = 16;
   private static final int BTN_PUBLISH = 1;
   private static final int BTN_BACK = 2;

   public GuiPublishSchematic(GuiScreen var1, File var2) {
      this.parentScreen = var1;
      this.file = var2;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 12, 360);
      this.panelH = Math.min(this.field_146295_m - 12, 242);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.listX = this.panelX + 18;
      this.listY = this.panelY + 48;
      this.listW = this.panelW - 36;
      this.rowHeight = 17;
      this.listH = this.rowHeight * 5 + 6;
      this.access = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 18, this.listY + this.listH + 5, this.listW, 18, "Доступ: " + PublicSchematicManager.visibilityName(this.visibility), false
      );
      this.field_146292_n.add(this.access);
      String var1 = this.members == null ? "" : this.members.func_146179_b();
      this.members = new GuiTextField(this.field_146289_q, this.listX, this.listY + this.listH + 36, this.listW, 17);
      this.members.func_146203_f(700);
      this.members.func_146180_a(var1);
      this.field_146292_n
         .add(new DarkPurpleStyle.StyledButton(1, this.panelX + 18, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Опублікувати", true));
      this.field_146292_n
         .add(
            new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW / 2 + 4, this.panelY + this.panelH - 32, this.panelW / 2 - 22, 22, "Скасувати", false)
         );
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (this.visibility == 2) {
         this.members.func_146192_a(var1, var2, var3);
      }

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 4) / this.rowHeight + (var1 >= this.listX + this.listW / 2 ? 5 : 0);
         if (var4 >= 0 && var4 < PublicSchematicManager.CATEGORIES.length) {
            this.selectedCat = var4;
         }
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 3) {
         this.visibility = (this.visibility + 1) % 3;
         this.access.field_146126_j = "Доступ: " + PublicSchematicManager.visibilityName(this.visibility);
         this.members.func_146195_b(false);
      } else if (var1.field_146127_k == 2) {
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1) {
         try {
            if (this.file.length() > 4194304L) {
               this.errorMsg = "Макс. 4 МБ";
               return;
            }

            if (this.visibility == 2 && this.members.func_146179_b().trim().isEmpty()) {
               this.errorMsg = "Вкажіть учасників команди";
               return;
            }

            byte[] var2 = Files.readAllBytes(this.file.toPath());
            SchematicGuard.validate(this.file.getName(), var2);
            if (var2.length > 4194304) {
               this.errorMsg = "Файл занадто великий (макс. 4 МБ)!";
               return;
            }

            String var3 = PublicSchematicManager.CATEGORIES[this.selectedCat];
            short var4 = 16384;
            int var5 = 0;
            if (var2.length == 0) {
               PacketHandler.INSTANCE.sendToServer(new PacketPublicUploadChunk(this.file.getName(), var3, true, true, new byte[0]));
            } else {
               while (var5 < var2.length) {
                  int var6 = Math.min(var2.length, var5 + var4);
                  byte[] var7 = Arrays.copyOfRange(var2, var5, var6);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           this.file.getName(), var3, var5 == 0, var6 >= var2.length, var7, this.visibility, this.members.func_146179_b()
                        )
                     );
                  var5 = var6;
               }
            }

            this.field_146297_k.func_147108_a(this.parentScreen);
         } catch (Throwable var8) {
            this.errorMsg = "Помилка читання файлу: " + var8.getMessage();
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lПублікація схеми на сервер", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.func_73732_a(this.field_146289_q, "§7Оберіть категорію для: §e" + this.file.getName(), this.panelX + this.panelW / 2, this.panelY + 26, -7035976);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);

      for (int var4 = 0; var4 < PublicSchematicManager.CATEGORIES.length; var4++) {
         int var5 = this.listY + 4 + var4 % 5 * this.rowHeight;
         int var6 = this.listX + var4 / 5 * (this.listW / 2);
         if (var4 == this.selectedCat) {
            Gui.func_73734_a(var6 + 2, var5 - 1, var6 + this.listW / 2 - 2, var5 + 15, DarkPurpleStyle.BORDER_PURPLE);
         }

         this.field_146289_q
            .func_78276_b(this.field_146289_q.func_78269_a(PublicSchematicManager.CATEGORIES[var4], this.listW / 2 - 12), var6 + 5, var5 + 3, -1906448);
      }

      if (this.visibility == 2) {
         this.field_146289_q.func_78276_b("Імена онлайн / UUID, через кому", this.listX, this.listY + this.listH + 25, -7035976);
         this.members.func_146194_f();
      } else {
         this.field_146289_q.func_78276_b("Для оновлення проєкту: Бібліотека → Нова версія", this.listX, this.listY + this.listH + 32, -7035976);
      }

      if (this.errorMsg != null) {
         this.func_73732_a(this.field_146289_q, "§c" + this.errorMsg, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -43691);
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 != 1 && this.visibility == 2 && this.members.func_146206_l()) {
         this.members.func_146201_a(var1, var2);
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_73876_c() {
      if (this.members != null) {
         this.members.func_146178_a();
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
