package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicListRequest;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

@SideOnly(Side.CLIENT)
public final class GuiSharedEditors extends GuiScreen {
   private final GuiScreen parent;
   private final ClientPublicCache.PublicItem entry;
   private GuiTextField names;
   private int x;
   private int y;
   private int w;
   private int h;
   private String status = "";

   public GuiSharedEditors(GuiScreen var1, ClientPublicCache.PublicItem var2) {
      this.parent = var1;
      this.entry = var2;
   }

   public void func_73866_w_() {
      this.w = Math.min(440, this.field_146294_l - 12);
      this.h = Math.min(154, this.field_146295_m - 8);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = (this.field_146295_m - this.h) / 2;
      this.field_146292_n.clear();
      String var1 = this.names == null ? String.join(",", this.entry.editors) : this.names.func_146179_b();
      this.names = new GuiTextField(this.field_146289_q, this.x + 12, this.y + 53, this.w - 111, 20);
      this.names.func_146203_f(700);
      this.names.func_146180_a(var1);
      field_146292_n.add(new DarkPurpleStyle.StyledButton(8,x+w-94,y+53,82,20,"Гравці",true));
      int var2 = (this.w - 30) / 2;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(1, this.x + 12, this.y + this.h - 29, var2, 20, "Зберегти", true));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, this.x + 18 + var2, this.y + this.h - 29, var2, 20, "Назад", false));
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 8) {field_146297_k.func_147108_a(new PlayerPicker(this,names)); return;}
      if (var1.field_146127_k == 1) {
         PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(3, this.entry.id, 0, this.names.func_146179_b()));
         this.status = "Запит надіслано. Результат у чаті.";
      } else {
         this.field_146297_k.func_147108_a(this.parent);
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.func_73732_a(this.field_146289_q, "Командні редактори • v" + this.entry.revision, this.x + this.w / 2, this.y + 10, -1906448);
      this.field_146289_q.func_78276_b("Імена онлайн або UUID, через кому", this.x + 12, this.y + 27, -7035976);
      this.field_146289_q.func_78276_b("Лише наявні учасники команди", this.x + 12, this.y + 39, -7035976);
      this.names.func_146194_f();
      this.field_146289_q
         .func_78276_b(this.field_146289_q.func_78269_a("Порожній список = ніхто. Редактори не змінюють ACL.", this.w - 24), this.x + 12, this.y + 79, -7035976);
      this.field_146289_q.func_78276_b(this.field_146289_q.func_78269_a(this.status, this.w - 24), this.x + 12, this.y + 94, -1906448);
      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      this.names.func_146192_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 != 1 && this.names.func_146206_l()) {
         this.names.func_146201_a(var1, var2);
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_73876_c() {
      this.names.func_146178_a();
   }

   public boolean func_73868_f() {
      return false;
   }
}

