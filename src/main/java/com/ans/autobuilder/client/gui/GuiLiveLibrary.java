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

   public GuiLiveLibrary(GuiScreen guiScreen, StudioDocument studioDocument) {
      this.parent = guiScreen;
      this.document = studioDocument;
   }

   private void refresh() {
      if (this.mc.thePlayer != null) {
         PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
         this.requestAt = System.currentTimeMillis();
      }
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (!this.publish) {
         this.refresh();
      }

      this.rebuild();
   }

   private GuiButton btn(int value, int value2, int value3, int value4, String text2, boolean flag) {
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(value, value2, value3, Math.max(1, value4), 18, text2, flag);
      this.buttonList.add(styledButton);
      return styledButton;
   }

   private ClientPublicCache.PublicItem entry() {
      for (ClientPublicCache.PublicItem publicItem : this.available) {
         if (publicItem.id.equals(this.selected)) {
            return publicItem;
         }
      }

      return null;
   }

   private void rebuild() {
      this.x = 8;
      this.w = this.width - 16;
      this.rows = Math.max(1, (this.height - 111) / 19);
      this.buttonList.clear();
      if (this.publish) {
         String text2 = this.name == null ? this.document.getName() : this.name.getText();
         String text3 = this.members == null ? "" : this.members.getText();
         this.name = new GuiTextField(this.fontRendererObj, this.x + 6, 44, this.w - 12, 18);
         this.name.setMaxStringLength(72);
         this.name.setText(text2);
         this.members = new GuiTextField(this.fontRendererObj, this.x + 6, 91, this.w - 12, 18);
         this.members.setMaxStringLength(700);
         this.members.setText(text3);
         this.btn(10, this.x + 6, 65, this.w - 12, "Доступ: " + PublicSchematicManager.visibilityName(this.visibility), true);
         this.btn(11, this.x + this.w - 114, this.height - 26, 108, "Підтвердити публікацію", true);
         this.btn(12, this.x + 6, this.height - 26, 76, "Скасувати", false);
      } else {
         this.search = new GuiTextField(this.fontRendererObj, this.x + 4, 30, this.w - 102, 18);
         this.search.setMaxStringLength(100);
         this.search.setText(this.query);
         this.btn(1, this.x + this.w - 94, 30, 94, "Оновити", false);
         this.available.clear();
         String text4 = this.query.toLowerCase(Locale.ROOT);

         for (ClientPublicCache.PublicItem publicItem : ClientPublicCache.items) {
            if (publicItem.head && (publicItem.name + " " + publicItem.authorName).toLowerCase(Locale.ROOT).contains(text4)) {
               this.available.add(publicItem);
            }
         }

         Collections.sort(this.available, (arg, arg2) -> arg.name.compareToIgnoreCase(arg2.name));
         this.page = Math.max(0, Math.min(this.page, Math.max(0, (this.available.size() - 1) / this.rows)));

         for (int index = 0; index < this.rows && this.page * this.rows + index < this.available.size(); index++) {
            ClientPublicCache.PublicItem publicItem2 = this.available.get(this.page * this.rows + index);
            this.btn(
               100 + index,
               this.x + 4,
               53 + index * 19,
               this.w - 8,
               (publicItem2.canEdit ? "✎ " : "◉ ") + publicItem2.name + " • " + publicItem2.authorName + " v" + publicItem2.revision,
               publicItem2.id.equals(this.selected)
            );
         }

         this.btn(2, this.x + 4, this.height - 56, 36, "‹", false).enabled = this.page > 0;
         this.btn(3, this.x + 44, this.height - 56, 36, "›", false).enabled = (this.page + 1) * this.rows < this.available.size();
         int value = (this.w - 12) / 4;
         this.btn(4, this.x, this.height - 25, value, "Назад", false);
         this.btn(5, this.x + value + 4, this.height - 25, value, "Опублікувати", false).enabled = this.document != null;
         this.btn(6, this.x + 2 * (value + 4), this.height - 25, value, "Доступ", false).enabled = this.entry() != null;
         this.btn(7, this.x + 3 * (value + 4), this.height - 25, value, "Live", true).enabled = this.entry() != null;
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         int value = guiButton.id;
         if (value >= 100 && value < 100 + this.rows) {
            this.selected = this.available.get(this.page * this.rows + value - 100).id;
            this.rebuild();
         } else {
            switch (value) {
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
                  this.mc.displayGuiScreen(this.parent);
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
                     this.mc.displayGuiScreen(new GuiSharedProject(this, this.entry().id));
                  }
                  break;
               case 7:
                  if (this.entry() != null) {
                     this.mc.displayGuiScreen(new GuiLiveEditor(this, this.entry()));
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
      if (this.mc.thePlayer != null && this.document != null) {
         String text2 = this.name.getText().trim().replaceAll("[^\\p{L}\\p{N}._ -]", "_");
         if (text2.isEmpty()) {
            this.status = "Вкажіть назву";
         } else if (this.visibility == 2 && this.members.getText().trim().isEmpty()) {
            this.status = "Вкажіть учасників";
         } else {
            File file2 = null;

            try {
               file2 = File.createTempFile("ans-live-", ".schematic");
               if (!SchematicFormat.writeToFile(file2, this.document.toISchematic(), this.mc.theWorld)
                  || file2.length() == 0L
                  || file2.length() > 4194304L) {
                  throw new IOException("Схема завелика або не записана");
               }

               byte[] byteArray = Files.readAllBytes(file2.toPath());
               if (!text2.endsWith(".schematic")) {
                  text2 = text2 + ".schematic";
               }

               SchematicGuard.validate(text2, byteArray);

               for (int index = 0; index < byteArray.length; index += 16384) {
                  int min2 = Math.min(index + 16384, byteArray.length);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           text2, "Інші", index == 0, min2 == byteArray.length, Arrays.copyOfRange(byteArray, index, min2), this.visibility, this.members.getText()
                        )
                     );
               }

               this.publish = false;
               this.status = "Публікація надіслана. Результат у чаті; оновіть список.";
               this.rebuild();
            } catch (Exception exception) {
               this.status = "Помилка: " + exception.getMessage();
            } finally {
               if (file2 != null) {
                  file2.delete();
               }
            }
         }
      } else {
         this.status = "Немає підключення";
      }
   }

   public void updateScreen() {
      if (!this.publish && ClientPublicCache.lastUpdatedMs != this.seen) {
         this.seen = ClientPublicCache.lastUpdatedMs;
         this.rebuild();
      }

      if (!this.publish && this.requestAt != 0L && System.currentTimeMillis() - this.requestAt > 12000L && this.seen < this.requestAt) {
         this.status = "Сервер не відповідає. Перевірте ANSAutoBuilder на сервері.";
         this.requestAt = 0L;
      }

      if (this.publish) {
         this.name.updateCursorCounter();
         this.members.updateCursorCounter();
      } else {
         this.search.updateCursorCounter();
      }
   }

   protected void keyTyped(char character, int value) {
      if (value == 1) {
         if (this.publish) {
            this.publish = false;
            this.rebuild();
         } else {
            this.mc.displayGuiScreen(this.parent);
         }
      } else {
         if (this.publish) {
            if (this.name.textboxKeyTyped(character, value)) {
               return;
            }

            if (this.visibility == 2) {
               this.members.textboxKeyTyped(character, value);
            }
         } else if (this.search.textboxKeyTyped(character, value)) {
            int cursorPosition = this.search.getCursorPosition();
            this.query = this.search.getText();
            this.page = 0;
            this.rebuild();
            this.search.setFocused(true);
            this.search.setCursorPosition(cursorPosition);
         }
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      if (this.publish) {
         this.name.mouseClicked(value, value2, value3);
         if (this.visibility == 2) {
            this.members.mouseClicked(value, value2, value3);
         }
      } else {
         this.search.mouseClicked(value, value2, value3);
      }

      super.mouseClicked(value, value2, value3);
   }

   private void text(String text2, int value, int value2, int value3) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, this.x + this.w - value - 4), value, value2, value3);
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.x - 5, 5, this.w + 10, this.height - 7);
      this.text("ANS / Спільне редагування" + (this.publish ? " / Публікація" : ""), this.x + 4, 15, DarkPurpleStyle.ACCENT_GLOW);
      if (this.publish) {
         this.text("Назва проєкту", this.x + 6, 32, DarkPurpleStyle.TEXT_MUTED);
         DarkPurpleStyle.field(this.name);
         if (this.visibility == 2) {
            this.text("Імена онлайн / UUID через кому", this.x + 6, 83, DarkPurpleStyle.TEXT_MUTED);
            DarkPurpleStyle.field(this.members);
            this.text("Права редактора призначаються в меню «Доступ».", this.x + 6, 114, DarkPurpleStyle.TEXT_MUTED);
         }

         if (this.visibility == 0) {
            this.text("Усі гравці бачитимуть цю схему.", this.x + 6, 92, -20855);
         }

         this.text(this.status, this.x + 6, this.height - 42, DarkPurpleStyle.TEXT_PRIMARY);
      } else {
         DarkPurpleStyle.field(this.search);
         if (this.search.getText().isEmpty() && !this.search.isFocused()) {
            this.text("Пошук назви / автора", this.x + 8, 35, DarkPurpleStyle.TEXT_MUTED);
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
            this.height - 51,
            DarkPurpleStyle.TEXT_MUTED
         );
         this.text(this.status, this.x + 4, this.height - 36, DarkPurpleStyle.TEXT_MUTED);
      }

      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }
}
