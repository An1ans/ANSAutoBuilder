package com.ans.autobuilder.client.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicListRequest;
import com.ans.autobuilder.network.PacketPublicUploadChunk;
import com.ans.autobuilder.server.PublicSchematicManager;
import com.ans.autobuilder.server.SchematicGuard;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public final class GuiLiveLibrary extends GuiScreen {
   private final GuiScreen parent;
   private final StudioDocument document;
   private List<ClientPublicCache.PublicItem> available = new ArrayList<>();
   private GuiTextField search;
   private GuiTextField name;
   private GuiTextField members;
   private int page;
   private int rows;
   private int x;
   private int w;
   private int visibility = 1;
   private String query = "";
   private String status = "Виберіть проєкт або опублікуйте поточну схему";
   private long seen = -1L;
   private long requestAt;
   private boolean publish;
   private String selected;

   public GuiLiveLibrary(GuiScreen var1, StudioDocument var2) {
      this.parent = var1;
      this.document = var2;
   }

   private void refresh() {
      if (this.field_146297_k.field_71439_g != null) {
         PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
         this.requestAt = System.currentTimeMillis();
      }
   }

   public void func_73866_w_() {
      Keyboard.enableRepeatEvents(true);
      if (!this.publish) {
         this.refresh();
      }

      this.rebuild();
   }

   private GuiButton btn(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      DarkPurpleStyle.StyledButton var7 = new DarkPurpleStyle.StyledButton(var1, var2, var3, Math.max(1, var4), 18, var5, var6);
      this.field_146292_n.add(var7);
      return var7;
   }

   private ClientPublicCache.PublicItem entry() {
      for (ClientPublicCache.PublicItem var2 : this.available) {
         if (var2.id.equals(this.selected)) {
            return var2;
         }
      }

      return null;
   }

   private void rebuild() {
      this.x = 8;
      this.w = this.field_146294_l - 16;
      this.rows = Math.max(1, (this.field_146295_m - 111) / 19);
      this.field_146292_n.clear();
      if (this.publish) {
         String var4 = this.name == null ? this.document.getName() : this.name.func_146179_b();
         String var7 = this.members == null ? "" : this.members.func_146179_b();
         this.name = new GuiTextField(this.field_146289_q, this.x + 6, 44, this.w - 12, 18);
         this.name.func_146203_f(72);
         this.name.func_146180_a(var4);
         this.members = new GuiTextField(this.field_146289_q, this.x + 6, 91, this.w - 12, 18);
         this.members.func_146203_f(700);
         this.members.func_146180_a(var7);
         this.btn(10, this.x + 6, 65, this.w - 12, "Доступ: " + PublicSchematicManager.visibilityName(this.visibility), true);
         this.btn(11, this.x + this.w - 114, this.field_146295_m - 26, 108, "Підтвердити публікацію", true);
         this.btn(12, this.x + 6, this.field_146295_m - 26, 76, "Скасувати", false);
      } else {
         this.search = new GuiTextField(this.field_146289_q, this.x + 4, 30, this.w - 102, 18);
         this.search.func_146203_f(100);
         this.search.func_146180_a(this.query);
         this.btn(1, this.x + this.w - 94, 30, 94, "Оновити", false);
         this.available.clear();
         String var1 = this.query.toLowerCase(Locale.ROOT);

         for (ClientPublicCache.PublicItem var3 : ClientPublicCache.items) {
            if (var3.head && (var3.name + " " + var3.authorName).toLowerCase(Locale.ROOT).contains(var1)) {
               this.available.add(var3);
            }
         }

         Collections.sort(this.available, (var0, var1x) -> var0.name.compareToIgnoreCase(var1x.name));
         this.page = Math.max(0, Math.min(this.page, Math.max(0, (this.available.size() - 1) / this.rows)));

         for (int var5 = 0; var5 < this.rows && this.page * this.rows + var5 < this.available.size(); var5++) {
            ClientPublicCache.PublicItem var8 = this.available.get(this.page * this.rows + var5);
            this.btn(
               100 + var5,
               this.x + 4,
               53 + var5 * 19,
               this.w - 8,
               (var8.canEdit ? "✎ " : "◉ ") + var8.name + " • " + var8.authorName + " v" + var8.revision,
               var8.id.equals(this.selected)
            );
         }

         this.btn(2, this.x + 4, this.field_146295_m - 56, 36, "‹", false).field_146124_l = this.page > 0;
         this.btn(3, this.x + 44, this.field_146295_m - 56, 36, "›", false).field_146124_l = (this.page + 1) * this.rows < this.available.size();
         int var6 = (this.w - 12) / 4;
         this.btn(4, this.x, this.field_146295_m - 25, var6, "Назад", false);
         this.btn(5, this.x + var6 + 4, this.field_146295_m - 25, var6, "Опублікувати", false).field_146124_l = this.document != null;
         this.btn(6, this.x + 2 * (var6 + 4), this.field_146295_m - 25, var6, "Доступ", false).field_146124_l = this.entry() != null;
         this.btn(7, this.x + 3 * (var6 + 4), this.field_146295_m - 25, var6, "Live", true).field_146124_l = this.entry() != null;
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 >= 100 && var2 < 100 + this.rows) {
            this.selected = this.available.get(this.page * this.rows + var2 - 100).id;
            this.rebuild();
         } else {
            switch (var2) {
               case 1:
                  this.refresh();
                  this.status = "Запит списку...";
                  break;
               case 2:
                  this.page--;
                  this.rebuild();
                  break;
               case 3:
                  this.page++;
                  this.rebuild();
                  break;
               case 4:
                  this.field_146297_k.func_147108_a(this.parent);
                  break;
               case 5:
                  this.publish = true;
                  this.name = null;
                  this.members = null;
                  this.visibility = 1;
                  this.status = "Схема публікується лише після підтвердження";
                  this.rebuild();
                  break;
               case 6:
                  if (this.entry() != null) {
                     this.field_146297_k.func_147108_a(new GuiSharedProject(this, this.entry().id));
                  }
                  break;
               case 7:
                  if (this.entry() != null) {
                     this.field_146297_k.func_147108_a(new GuiLiveEditor(this, this.entry()));
                  }
               case 8:
               case 9:
               default:
                  break;
               case 10:
                  this.visibility = (this.visibility + 1) % 3;
                  this.rebuild();
                  break;
               case 11:
                  this.publishCurrent();
                  break;
               case 12:
                  this.publish = false;
                  this.rebuild();
            }
         }
      }
   }

   private void publishCurrent() {
      if (this.field_146297_k.field_71439_g != null && this.document != null) {
         String var1 = this.name.func_146179_b().trim().replaceAll("[^\\p{L}\\p{N}._ -]", "_");
         if (var1.isEmpty()) {
            this.status = "Вкажіть назву";
         } else if (this.visibility == 2 && this.members.func_146179_b().trim().isEmpty()) {
            this.status = "Вкажіть учасників";
         } else {
            File var2 = null;

            try {
               var2 = File.createTempFile("ans-live-", ".schematic");
               if (!SchematicFormat.writeToFile(var2, this.document.toISchematic(), this.field_146297_k.field_71441_e)
                  || var2.length() == 0L
                  || var2.length() > 4194304L) {
                  throw new IOException("Схема завелика або не записана");
               }

               byte[] var3 = Files.readAllBytes(var2.toPath());
               if (!var1.endsWith(".schematic")) {
                  var1 = var1 + ".schematic";
               }

               SchematicGuard.validate(var1, var3);

               for (int var4 = 0; var4 < var3.length; var4 += 16384) {
                  int var5 = Math.min(var4 + 16384, var3.length);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           var1, "Інші", var4 == 0, var5 == var3.length, Arrays.copyOfRange(var3, var4, var5), this.visibility, this.members.func_146179_b()
                        )
                     );
               }

               this.publish = false;
               this.status = "Публікація надіслана. Результат у чаті; оновіть список.";
               this.rebuild();
            } catch (Exception var9) {
               this.status = "Помилка: " + var9.getMessage();
            } finally {
               if (var2 != null) {
                  var2.delete();
               }
            }
         }
      } else {
         this.status = "Немає підключення";
      }
   }

   public void func_73876_c() {
      if (!this.publish && ClientPublicCache.lastUpdatedMs != this.seen) {
         this.seen = ClientPublicCache.lastUpdatedMs;
         this.rebuild();
      }

      if (!this.publish && this.requestAt != 0L && System.currentTimeMillis() - this.requestAt > 12000L && this.seen < this.requestAt) {
         this.status = "Сервер не відповідає. Перевірте ANSAutoBuilder на сервері.";
         this.requestAt = 0L;
      }

      if (this.publish) {
         this.name.func_146178_a();
         this.members.func_146178_a();
      } else {
         this.search.func_146178_a();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         if (this.publish) {
            this.publish = false;
            this.rebuild();
         } else {
            this.field_146297_k.func_147108_a(this.parent);
         }
      } else {
         if (this.publish) {
            if (this.name.func_146201_a(var1, var2)) {
               return;
            }

            if (this.visibility == 2) {
               this.members.func_146201_a(var1, var2);
            }
         } else if (this.search.func_146201_a(var1, var2)) {
            int var3 = this.search.func_146198_h();
            this.query = this.search.func_146179_b();
            this.page = 0;
            this.rebuild();
            this.search.func_146195_b(true);
            this.search.func_146190_e(var3);
         }
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (this.publish) {
         this.name.func_146192_a(var1, var2, var3);
         if (this.visibility == 2) {
            this.members.func_146192_a(var1, var2, var3);
         }
      } else {
         this.search.func_146192_a(var1, var2, var3);
      }

      super.func_73864_a(var1, var2, var3);
   }

   private void text(String var1, int var2, int var3, int var4) {
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, this.x + this.w - var2 - 4), var2, var3, var4);
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.x, 8, this.w, this.field_146295_m - 16);
      this.text("ANS / Спільне редагування" + (this.publish ? " / Публікація" : ""), this.x + 4, 15, DarkPurpleStyle.ACCENT_GLOW);
      if (this.publish) {
         this.text("Назва проєкту", this.x + 6, 32, -7035976);
         this.name.func_146194_f();
         if (this.visibility == 2) {
            this.text("Імена онлайн / UUID через кому", this.x + 6, 83, -7035976);
            this.members.func_146194_f();
            this.text("Права редактора призначаються в меню «Доступ».", this.x + 6, 114, -7035976);
         }

         if (this.visibility == 0) {
            this.text("Усі гравці бачитимуть цю схему.", this.x + 6, 92, -20855);
         }

         this.text(this.status, this.x + 6, this.field_146295_m - 42, -1906448);
      } else {
         this.search.func_146194_f();
         if (this.search.func_146179_b().isEmpty() && !this.search.func_146206_l()) {
            this.text("Пошук назви / автора", this.x + 8, 35, -7035976);
         }

         this.text(
            this.page
               + 1
               + "/"
               + Math.max(1, (this.available.size() + this.rows - 1) / this.rows)
               + " · "
               + this.available.size()
               + " | ✎ редактор / ◉ перегляд",
            this.x + 86,
            this.field_146295_m - 51,
            -7035976
         );
         this.text(this.status, this.x + 4, this.field_146295_m - 36, -7035976);
      }

      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
   }
}
