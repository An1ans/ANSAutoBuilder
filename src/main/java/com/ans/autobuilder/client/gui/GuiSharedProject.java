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
         && this.mc.thePlayer != null
         && (ClientPublicCache.isAdmin || this.mc.thePlayer.getUniqueID().toString().equals(var1.authorUuid));
   }

   public void initGui() {
      this.w = Math.min(470, this.width - 12);
      this.h = Math.min(300, this.height - 12);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      ClientPublicCache.PublicItem var1 = this.entry();
      if (!this.initialized && var1 != null) {
         this.vis = var1.visibility;
      }

      String var2 = this.members != null ? this.members.getText() : (var1 != null ? String.join(",", var1.members) : "");
      String var3 = this.comment != null ? this.comment.getText() : "";
      this.members = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + 73, this.w - 111, 17);
      this.members.setMaxStringLength(700);
      this.members.setText(var2);
      this.comment = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + this.h - 49, this.w - 24, 17);
      this.comment.setMaxStringLength(160);
      this.comment.setText(var3);
      this.buttonList.clear();
      this.mode = new DarkPurpleStyle.StyledButton(
         1, this.x + 12, this.y + 38, (this.w - 30) / 2, 20, "Доступ: " + PublicSchematicManager.visibilityName(this.vis), false
      );
      this.save = new DarkPurpleStyle.StyledButton(2, this.x + 18 + (this.w - 30) / 2, this.y + 38, (this.w - 30) / 2, 20, "Зберегти доступ", false);
      this.post = new DarkPurpleStyle.StyledButton(3, this.x + 12, this.y + this.h - 27, (this.w - 30) / 2, 19, "Коментувати", true);
      this.buttonList.add(this.mode);
      this.buttonList.add(this.save);
      this.buttonList.add(this.post);
      int var4 = (this.w - 36) / 3;
      this.revision = new DarkPurpleStyle.StyledButton(5, this.x + 12, this.y + 95, var4, 18, "Нова версія", false);
      this.editors = new DarkPurpleStyle.StyledButton(6, this.x + 18 + var4, this.y + 95, var4, 18, "Редактори", false);
      this.live = new DarkPurpleStyle.StyledButton(7, this.x + 24 + 2 * var4, this.y + 95, var4, 18, "Live", true);
      this.buttonList.add(this.revision);
      this.buttonList.add(this.editors);
      this.buttonList.add(this.live);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(4, this.x + 18 + (this.w - 30) / 2, this.y + this.h - 27, (this.w - 30) / 2, 19, "Назад", false));
      if (owner(var1)) buttonList.add(new DarkPurpleStyle.StyledButton(8,x+w-94,y+72,82,19,"Гравці",true));
      this.initialized = true;
   }

   protected void actionPerformed(GuiButton var1) {
      ClientPublicCache.PublicItem var2 = this.entry();
      if (var1.id == 8 && owner(var2)) {
         vis = 2;
         mc.displayGuiScreen(new PlayerPicker(this,members));
         return;
      }
      if (var1.id == 4) {
         this.mc.displayGuiScreen(this.parent);
      } else if (var1.id == 7 && var2 != null && var2.head) {
         this.mc.displayGuiScreen(new GuiLiveEditor(this, var2));
      } else if (var1.id == 5 && var2 != null && var2.canEdit) {
         this.mc.displayGuiScreen(new GuiRevisionUpload(this, var2));
      } else if (var1.id == 6 && this.owner(var2) && var2.head && var2.visibility == 2) {
         this.mc.displayGuiScreen(new GuiSharedEditors(this, var2));
      } else {
         if (var1.id == 1 && this.owner(var2)) {
            this.vis = (this.vis + 1) % 3;
            this.mode.displayString = "Доступ: " + PublicSchematicManager.visibilityName(this.vis);
         }

         if (var1.id == 2 && this.owner(var2)) {
            if (this.vis == 2 && this.members.getText().trim().isEmpty()) {
               this.status = "Вкажіть учасників";
               return;
            }

            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(2, this.id, this.vis, this.members.getText()));
            this.status = "Запит надіслано; результат у чаті.";
         }

         if (var1.id == 3 && var2 != null && !this.comment.getText().trim().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(1, this.id, 0, this.comment.getText()));
            this.comment.setText("");
            this.status = "Запит надіслано; результат у чаті.";
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      ClientPublicCache.PublicItem var4 = this.entry();
      boolean var5 = this.owner(var4);
      this.mode.enabled = this.save.enabled = var5;
      this.post.enabled = var4 != null;
      this.revision.enabled = var4 != null && var4.canEdit;
      this.editors.enabled = var5 && var4.head && var4.visibility == 2;
      this.live.enabled = var4 != null && var4.head;
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      if (var4 == null) {
         this.drawCenteredString(this.fontRendererObj, "Схема більше недоступна", this.x + this.w / 2, this.y + 12, -1906448);
      } else {
         this.drawCenteredString(
            this.fontRendererObj, this.fontRendererObj.trimStringToWidth(var4.name, this.w - 100) + " • v" + var4.revision, this.x + this.w / 2, this.y + 9, -1906448
         );
         this.drawCenteredString(
            this.fontRendererObj,
            this.fontRendererObj
               .trimStringToWidth(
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
            this.fontRendererObj.drawString("Імена онлайн або UUID через кому", this.x + 12, this.y + 62, -7035976);
            this.members.drawTextBox();
         } else {
            this.fontRendererObj
               .drawString(
                  var5 ? "Права змінюються лише для цієї версії" : "Лише автор або адміністратор може змінювати доступ", this.x + 12, this.y + 70, -7035976
               );
         }

         int var6 = this.y + 118;
         int var7 = this.y + this.h - 66;
         drawRect(this.x + 10, var6, this.x + this.w - 10, var7, DarkPurpleStyle.CARD_BG);
         ArrayList var8 = new ArrayList();

         for (PublicSchematicManager.Comment var10 : var4.comments) {
            var8.addAll(this.fontRendererObj.listFormattedStringToWidth(var10.author + ": " + var10.text, this.w - 32));
         }

         if (var8.isEmpty()) {
            var8.add("Коментарів немає");
         }

         int var11 = Math.max(1, (var7 - var6 - 6) / 11);
         this.scroll = Math.min(this.scroll, Math.max(0, var8.size() - var11));

         for (int var12 = 0; var12 < var11 && var12 + this.scroll < var8.size(); var12++) {
            this.fontRendererObj.drawString((String)var8.get(var12 + this.scroll), this.x + 16, var6 + 4 + var12 * 11, -1906448);
         }

         this.fontRendererObj.drawString(this.status.isEmpty() ? "Коментар (до 160 символів)" : this.status, this.x + 12, this.y + this.h - 61, -7035976);
         this.comment.drawTextBox();
      }

      super.drawScreen(var1, var2, var3);
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.owner(this.entry()) && this.vis == 2) {
         this.members.mouseClicked(var1, var2, var3);
      }

      this.comment.mouseClicked(var1, var2, var3);
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 != 1 && this.members.isFocused() && this.vis == 2 && this.owner(this.entry())) {
         this.members.textboxKeyTyped(var1, var2);
      } else if (var2 != 1 && this.comment.isFocused()) {
         this.comment.textboxKeyTyped(var1, var2);
      } else {
         super.keyTyped(var1, var2);
      }
   }

   public void updateScreen() {
      this.members.updateCursorCounter();
      this.comment.updateCursorCounter();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 > 0) {
         this.scroll = Math.max(0, this.scroll - 3);
      }

      if (var1 < 0) {
         this.scroll += 3;
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

