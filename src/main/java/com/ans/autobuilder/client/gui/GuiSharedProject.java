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

   public GuiSharedProject(GuiScreen guiScreen, String text2) {
      this.parent = guiScreen;
      this.id = text2;
   }

   private ClientPublicCache.PublicItem entry() {
      for (ClientPublicCache.PublicItem publicItem : ClientPublicCache.items) {
         if (publicItem.id.equals(this.id)) {
            return publicItem;
         }
      }

      return null;
   }

   private boolean owner(ClientPublicCache.PublicItem publicItem) {
      return publicItem != null
         && this.mc.thePlayer != null
         && (ClientPublicCache.isAdmin || this.mc.thePlayer.getUniqueID().toString().equals(publicItem.authorUuid));
   }

   public void initGui() {
      this.w = Math.min(470, this.width - 12);
      this.h = Math.min(300, this.height - 12);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      ClientPublicCache.PublicItem publicItem = this.entry();
      if (!this.initialized && publicItem != null) {
         this.vis = publicItem.visibility;
      }

      String text2 = this.members != null ? this.members.getText() : (publicItem != null ? String.join(",", publicItem.members) : "");
      String text3 = this.comment != null ? this.comment.getText() : "";
      this.members = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + 73, this.w - 111, 17);
      this.members.setMaxStringLength(700);
      this.members.setText(text2);
      this.comment = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + this.h - 49, this.w - 24, 17);
      this.comment.setMaxStringLength(160);
      this.comment.setText(text3);
      this.buttonList.clear();
      this.mode = new DarkPurpleStyle.StyledButton(
         1, this.x + 12, this.y + 38, (this.w - 30) / 2, 20, "Доступ: " + PublicSchematicManager.visibilityName(this.vis), false
      );
      this.save = new DarkPurpleStyle.StyledButton(2, this.x + 18 + (this.w - 30) / 2, this.y + 38, (this.w - 30) / 2, 20, "Зберегти доступ", false);
      this.post = new DarkPurpleStyle.StyledButton(3, this.x + 12, this.y + this.h - 27, (this.w - 30) / 2, 19, "Коментувати", true);
      this.buttonList.add(this.mode);
      this.buttonList.add(this.save);
      this.buttonList.add(this.post);
      int value = (this.w - 36) / 3;
      this.revision = new DarkPurpleStyle.StyledButton(5, this.x + 12, this.y + 95, value, 18, "Нова версія", false);
      this.editors = new DarkPurpleStyle.StyledButton(6, this.x + 18 + value, this.y + 95, value, 18, "Редактори", false);
      this.live = new DarkPurpleStyle.StyledButton(7, this.x + 24 + 2 * value, this.y + 95, value, 18, "Live", true);
      this.buttonList.add(this.revision);
      this.buttonList.add(this.editors);
      this.buttonList.add(this.live);
      this.buttonList
         .add(new DarkPurpleStyle.StyledButton(4, this.x + 18 + (this.w - 30) / 2, this.y + this.h - 27, (this.w - 30) / 2, 19, "Назад", false));
      if (owner(publicItem)) buttonList.add(new DarkPurpleStyle.StyledButton(8,x+w-94,y+72,82,19,"Гравці",true));
      this.initialized = true;
   }

   protected void actionPerformed(GuiButton guiButton) {
      ClientPublicCache.PublicItem publicItem = this.entry();
      if (guiButton.id == 8 && owner(publicItem)) {
         vis = 2;
         mc.displayGuiScreen(new PlayerPicker(this,members));
         return;
      }
      if (guiButton.id == 4) {
         this.mc.displayGuiScreen(this.parent);
      } else if (guiButton.id == 7 && publicItem != null && publicItem.head) {
         this.mc.displayGuiScreen(new GuiLiveEditor(this, publicItem));
      } else if (guiButton.id == 5 && publicItem != null && publicItem.canEdit) {
         this.mc.displayGuiScreen(new GuiRevisionUpload(this, publicItem));
      } else if (guiButton.id == 6 && this.owner(publicItem) && publicItem.head && publicItem.visibility == 2) {
         this.mc.displayGuiScreen(new GuiSharedEditors(this, publicItem));
      } else {
         if (guiButton.id == 1 && this.owner(publicItem)) {
            this.vis = (this.vis + 1) % 3;
            this.mode.displayString = "Доступ: " + PublicSchematicManager.visibilityName(this.vis);
         }

         if (guiButton.id == 2 && this.owner(publicItem)) {
            if (this.vis == 2 && this.members.getText().trim().isEmpty()) {
               this.status = "Вкажіть учасників";
               return;
            }

            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(2, this.id, this.vis, this.members.getText()));
            this.status = "Запит надіслано; результат у чаті.";
         }

         if (guiButton.id == 3 && publicItem != null && !this.comment.getText().trim().isEmpty()) {
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(1, this.id, 0, this.comment.getText()));
            this.comment.setText("");
            this.status = "Запит надіслано; результат у чаті.";
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      ClientPublicCache.PublicItem publicItem = this.entry();
      boolean owner2 = this.owner(publicItem);
      this.mode.enabled = this.save.enabled = owner2;
      this.post.enabled = publicItem != null;
      this.revision.enabled = publicItem != null && publicItem.canEdit;
      this.editors.enabled = owner2 && publicItem.head && publicItem.visibility == 2;
      this.live.enabled = publicItem != null && publicItem.head;
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      if (publicItem == null) {
         this.drawCenteredString(this.fontRendererObj, "Схема більше недоступна", this.x + this.w / 2, this.y + 12, DarkPurpleStyle.TEXT_PRIMARY);
      } else {
         this.drawCenteredString(
            this.fontRendererObj, this.fontRendererObj.trimStringToWidth(publicItem.name, this.w - 100) + " • v" + publicItem.revision, this.x + this.w / 2, this.y + 9, DarkPurpleStyle.TEXT_PRIMARY
         );
         this.drawCenteredString(
            this.fontRendererObj,
            this.fontRendererObj
               .trimStringToWidth(
                  publicItem.authorName
                     + " · "
                     + publicItem.updatedBy
                     + " / "
                     + PublicSchematicManager.visibilityName(publicItem.visibility)
                     + " / "
                     + publicItem.sizeBytes / 1024
                     + " КБ",
                  this.w - 20
               ),
            this.x + this.w / 2,
            this.y + 23,
            DarkPurpleStyle.TEXT_MUTED
         );
         if (owner2 && this.vis == 2) {
            this.fontRendererObj.drawString("Імена онлайн або UUID через кому", this.x + 12, this.y + 62, DarkPurpleStyle.TEXT_MUTED);
            DarkPurpleStyle.field(this.members);
         } else {
            this.fontRendererObj
               .drawString(
                  owner2 ? "Права змінюються лише для цієї версії" : "Лише автор або адміністратор може змінювати доступ", this.x + 12, this.y + 70, DarkPurpleStyle.TEXT_MUTED
               );
         }

         int value3 = this.y + 118;
         int value4 = this.y + this.h - 66;
         drawRect(this.x + 10, value3, this.x + this.w - 10, value4, DarkPurpleStyle.CARD_BG);
         ArrayList arrayList = new ArrayList();

         for (PublicSchematicManager.Comment comment2 : publicItem.comments) {
            arrayList.addAll(this.fontRendererObj.listFormattedStringToWidth(comment2.author + ": " + comment2.text, this.w - 32));
         }

         if (arrayList.isEmpty()) {
            arrayList.add("Коментарів немає");
         }

         int max2 = Math.max(1, (value4 - value3 - 6) / 11);
         this.scroll = Math.min(this.scroll, Math.max(0, arrayList.size() - max2));

         for (int index = 0; index < max2 && index + this.scroll < arrayList.size(); index++) {
            this.fontRendererObj.drawString((String)arrayList.get(index + this.scroll), this.x + 16, value3 + 4 + index * 11, DarkPurpleStyle.TEXT_PRIMARY);
         }

         this.fontRendererObj.drawString(this.status.isEmpty() ? "Коментар (до 160 символів)" : this.status, this.x + 12, this.y + this.h - 61, DarkPurpleStyle.TEXT_MUTED);
         DarkPurpleStyle.field(this.comment);
      }

      super.drawScreen(value, value2, amount);
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (this.owner(this.entry()) && this.vis == 2) {
         this.members.mouseClicked(value, value2, value3);
      }

      this.comment.mouseClicked(value, value2, value3);
   }

   protected void keyTyped(char character, int value) {
      if (value != 1 && this.members.isFocused() && this.vis == 2 && this.owner(this.entry())) {
         this.members.textboxKeyTyped(character, value);
      } else if (value != 1 && this.comment.isFocused()) {
         this.comment.textboxKeyTyped(character, value);
      } else {
         super.keyTyped(character, value);
      }
   }

   public void updateScreen() {
      this.members.updateCursorCounter();
      this.comment.updateCursorCounter();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel > 0) {
         this.scroll = Math.max(0, this.scroll - 3);
      }

      if (eventDWheel < 0) {
         this.scroll += 3;
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

