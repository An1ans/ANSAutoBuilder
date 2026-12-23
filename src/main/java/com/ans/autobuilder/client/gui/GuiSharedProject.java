package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicListRequest;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public final class GuiSharedProject extends GuiScreen {
   private final GuiScreen parent;
   private final String id;
   private int x;
   private int y;
   private int w;
   private int h;
   private int vis;
   private int scroll;
   private GuiTextField members;
   private GuiTextField comment;
   private GuiButton mode;
   private GuiButton save;
   private GuiButton post;
   private GuiButton editors;
   private GuiButton revision;
   private GuiButton live;
   private boolean initialized;
   private String status = "";

   public GuiSharedProject(GuiScreen var1, String var2) {
      this.parent = var1;
      this.id = var2;
   }

   private ClientPublicCache.PublicItem entry() {
      for (ClientPublicCache.PublicItem var2 : ClientPublicCache.items) {
         if (var2.id.equals(this.id)) {
            return var2;
         }
      }

      return null;
   }

   private boolean owner(ClientPublicCache.PublicItem var1) {
      return var1 != null
         && this.field_146297_k.field_71439_g != null
         && (ClientPublicCache.isAdmin || this.field_146297_k.field_71439_g.func_110124_au().toString().equals(var1.authorUuid));
   }

   public void func_73866_w_() {
      this.w = Math.min(470, this.field_146294_l - 12);
      this.h = Math.min(300, this.field_146295_m - 12);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = (this.field_146295_m - this.h) / 2;
      ClientPublicCache.PublicItem var1 = this.entry();
      if (!this.initialized && var1 != null) {
         this.vis = var1.visibility;
      }

      String var2 = this.members != null ? this.members.func_146179_b() : (var1 != null ? String.join(",", var1.members) : "");
      String var3 = this.comment != null ? this.comment.func_146179_b() : "";
      this.members = new GuiTextField(this.field_146289_q, this.x + 12, this.y + 73, this.w - 111, 17);
      this.members.func_146203_f(700);
      this.members.func_146180_a(var2);
      this.comment = new GuiTextField(this.field_146289_q, this.x + 12, this.y + this.h - 49, this.w - 24, 17);
      this.comment.func_146203_f(160);
      this.comment.func_146180_a(var3);
      this.field_146292_n.clear();
      this.mode = new DarkPurpleStyle.StyledButton(
         1, this.x + 12, this.y + 38, (this.w - 30) / 2, 20, "Доступ: " + PublicSchematicManager.visibilityName(this.vis), false
      );
      this.save = new DarkPurpleStyle.StyledButton(2, this.x + 18 + (this.w - 30) / 2, this.y + 38, (this.w - 30) / 2, 20, "Зберегти доступ", false);
      this.post = new DarkPurpleStyle.StyledButton(3, this.x + 12, this.y + this.h - 27, (this.w - 30) / 2, 19, "Коментувати", true);
      this.field_146292_n.add(this.mode);
      this.field_146292_n.add(this.save);
      this.field_146292_n.add(this.post);
      int var4 = (this.w - 36) / 3;
      this.revision = new DarkPurpleStyle.StyledButton(5, this.x + 12, this.y + 95, var4, 18, "Нова версія", false);
      this.editors = new DarkPurpleStyle.StyledButton(6, this.x + 18 + var4, this.y + 95, var4, 18, "Редактори", false);
      this.live = new DarkPurpleStyle.StyledButton(7, this.x + 24 + 2 * var4, this.y + 95, var4, 18, "Live", true);
      this.field_146292_n.add(this.revision);
      this.field_146292_n.add(this.editors);
      this.field_146292_n.add(this.live);
      this.field_146292_n
         .add(new DarkPurpleStyle.StyledButton(4, this.x + 18 + (this.w - 30) / 2, this.y + this.h - 27, (this.w - 30) / 2, 19, "Назад", false));
      if (owner(var1)) field_146292_n.add(new DarkPurpleStyle.StyledButton(8,x+w-94,y+72,82,19,"Гравці",true));
      this.initialized = true;
   }

   protected void func_146284_a(GuiButton var1) {
      ClientPublicCache.PublicItem var2 = this.entry();
      if (var1.field_146127_k == 8 && owner(var2)) {
         vis = 2;
         field_146297_k.func_147108_a(new PlayerPicker(this,members));
         return;
      }
      if (var1.field_146127_k == 4) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (var1.field_146127_k == 7 && var2 != null && var2.head) {
         this.field_146297_k.func_147108_a(new GuiLiveEditor(this, var2));
      } else if (var1.field_146127_k == 5 && var2 != null && var2.canEdit) {
         this.field_146297_k.func_147108_a(new GuiRevisionUpload(this, var2));
      } else if (var1.field_146127_k == 6 && this.owner(var2) && var2.head && var2.visibility == 2) {
         this.field_146297_k.func_147108_a(new GuiSharedEditors(this, var2));
      } else {
         if (var1.field_146127_k == 1 && this.owner(var2)) {
            this.vis = (this.vis + 1) % 3;
            this.mode.field_146126_j = "Доступ: " + PublicSchematicManager.visibilityName(this.vis);
         }

         if (var1.field_146127_k == 2 && this.owner(var2)) {
            if (this.vis == 2 && this.members.func_146179_b().trim().isEmpty()) {
               this.status = "Вкажіть учасників";
               return;
            }

            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(2, this.id, this.vis, this.members.func_146179_b()));
            this.status = "Запит надіслано; результат у чаті.";
         }

         if (var1.field_146127_k == 3 && var2 != null && !this.comment.func_146179_b().trim().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(1, this.id, 0, this.comment.func_146179_b()));
            this.comment.func_146180_a("");
            this.status = "Запит надіслано; результат у чаті.";
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      ClientPublicCache.PublicItem var4 = this.entry();
      boolean var5 = this.owner(var4);
      this.mode.field_146124_l = this.save.field_146124_l = var5;
      this.post.field_146124_l = var4 != null;
      this.revision.field_146124_l = var4 != null && var4.canEdit;
      this.editors.field_146124_l = var5 && var4.head && var4.visibility == 2;
      this.live.field_146124_l = var4 != null && var4.head;
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      if (var4 == null) {
         this.func_73732_a(this.field_146289_q, "Схема більше недоступна", this.x + this.w / 2, this.y + 12, -1906448);
      } else {
         this.func_73732_a(
            this.field_146289_q, this.field_146289_q.func_78269_a(var4.name, this.w - 100) + " • v" + var4.revision, this.x + this.w / 2, this.y + 9, -1906448
         );
         this.func_73732_a(
            this.field_146289_q,
            this.field_146289_q
               .func_78269_a(
                  var4.authorName
                     + " · "
                     + var4.updatedBy
                     + " / "
                     + PublicSchematicManager.visibilityName(var4.visibility)
                     + " / "
                     + var4.sizeBytes / 1024
                     + " КБ",
                  this.w - 20
               ),
            this.x + this.w / 2,
            this.y + 23,
            -7035976
         );
         if (var5 && this.vis == 2) {
            this.field_146289_q.func_78276_b("Імена онлайн або UUID через кому", this.x + 12, this.y + 62, -7035976);
            this.members.func_146194_f();
         } else {
            this.field_146289_q
               .func_78276_b(
                  var5 ? "Права змінюються лише для цієї версії" : "Лише автор або адміністратор може змінювати доступ", this.x + 12, this.y + 70, -7035976
               );
         }

         int var6 = this.y + 118;
         int var7 = this.y + this.h - 66;
         func_73734_a(this.x + 10, var6, this.x + this.w - 10, var7, DarkPurpleStyle.CARD_BG);
         ArrayList var8 = new ArrayList();

         for (PublicSchematicManager.Comment var10 : var4.comments) {
            var8.addAll(this.field_146289_q.func_78271_c(var10.author + ": " + var10.text, this.w - 32));
         }

         if (var8.isEmpty()) {
            var8.add("Коментарів немає");
         }

         int var11 = Math.max(1, (var7 - var6 - 6) / 11);
         this.scroll = Math.min(this.scroll, Math.max(0, var8.size() - var11));

         for (int var12 = 0; var12 < var11 && var12 + this.scroll < var8.size(); var12++) {
            this.field_146289_q.func_78276_b((String)var8.get(var12 + this.scroll), this.x + 16, var6 + 4 + var12 * 11, -1906448);
         }

         this.field_146289_q.func_78276_b(this.status.isEmpty() ? "Коментар (до 160 символів)" : this.status, this.x + 12, this.y + this.h - 61, -7035976);
         this.comment.func_146194_f();
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (this.owner(this.entry()) && this.vis == 2) {
         this.members.func_146192_a(var1, var2, var3);
      }

      this.comment.func_146192_a(var1, var2, var3);
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 != 1 && this.members.func_146206_l() && this.vis == 2 && this.owner(this.entry())) {
         this.members.func_146201_a(var1, var2);
      } else if (var2 != 1 && this.comment.func_146206_l()) {
         this.comment.func_146201_a(var1, var2);
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_73876_c() {
      this.members.func_146178_a();
      this.comment.func_146178_a();
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 > 0) {
         this.scroll = Math.max(0, this.scroll - 3);
      }

      if (var1 < 0) {
         this.scroll += 3;
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}

