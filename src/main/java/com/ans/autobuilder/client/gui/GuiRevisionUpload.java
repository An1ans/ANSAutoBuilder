package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicUploadChunk;
import com.ans.autobuilder.server.SchematicGuard;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public final class GuiRevisionUpload extends GuiScreen {
   private final GuiScreen parent;
   private final ClientPublicCache.PublicItem base;
   private final List<File> files = new ArrayList<>();
   private int x;
   private int y;
   private int w;
   private int h;
   private int rows;
   private int scroll;
   private File selected;
   private GuiButton upload;
   private GuiTextField search;
   private boolean sent;
   private String status = "";

   public GuiRevisionUpload(GuiScreen guiScreen, ClientPublicCache.PublicItem publicItem) {
      this.parent = guiScreen;
      this.base = publicItem;
   }

   private String ext(String text) {
      return text.substring(text.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
   }

   private void refresh() {
      this.files.clear();
      File file2 = new File(this.mc.mcDataDir, "schematics");
      File[] fileArray = file2.listFiles();
      String text = this.search.getText().toLowerCase(Locale.ROOT);
      if (fileArray != null) {
         for (File file3 : fileArray) {
            if (file3.isFile()
               && this.ext(file3.getName()).equals(this.ext(this.base.name))
               && SchematicGuard.validateFilename(file3.getName()) == null
               && file3.getName().toLowerCase(Locale.ROOT).contains(text)) {
               this.files.add(file3);
            }
         }
      }

      Collections.sort(this.files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
      this.selected = null;
      this.scroll = 0;
   }

   public void initGui() {
      this.w = Math.min(460, this.width - 12);
      this.h = Math.min(290, this.height - 12);
      this.x = (this.width - this.w) / 2;
      this.y = (this.height - this.h) / 2;
      this.rows = Math.max(1, (this.h - 109) / 15);
      this.buttonList.clear();
      this.search = new GuiTextField(this.fontRendererObj, this.x + 12, this.y + 43, this.w - 24, 18);
      this.search.setMaxStringLength(80);
      int value = (this.w - 30) / 2;
      this.upload = new DarkPurpleStyle.StyledButton(1, this.x + 12, this.y + this.h - 30, value, 20, "Створити v" + (this.base.revision + 1), true);
      this.upload.enabled = false;
      this.buttonList.add(this.upload);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.x + 18 + value, this.y + this.h - 30, value, 20, "Назад", false));
      this.refresh();
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.drawCenteredString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.base.name, this.w - 100) + " • v" + this.base.revision,
         this.x + this.w / 2,
         this.y + 9,
         DarkPurpleStyle.TEXT_PRIMARY
      );
      this.fontRendererObj.drawString("Обрати локальний файл ." + this.ext(this.base.name) + " (до 4 МБ)", this.x + 12, this.y + 25, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.search);
      int value3 = this.y + 65;
      drawRect(this.x + 12, value3, this.x + this.w - 12, value3 + this.rows * 15, DarkPurpleStyle.CARD_BG);
      if (this.files.isEmpty()) {
         this.fontRendererObj.drawString("Сумісних файлів немає", this.x + 18, value3 + 4, DarkPurpleStyle.TEXT_MUTED);
      }

      for (int index = 0; index < this.rows && index + this.scroll < this.files.size(); index++) {
         File file2 = this.files.get(index + this.scroll);
         int value4 = value3 + index * 15;
         if (file2.equals(this.selected)) {
            drawRect(this.x + 13, value4, this.x + this.w - 13, value4 + 15, DarkPurpleStyle.BORDER_PURPLE);
         }

         this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(file2.getName(), this.w - 80), this.x + 18, value4 + 3, DarkPurpleStyle.TEXT_PRIMARY);
      }

      this.fontRendererObj
         .drawString(
            this.fontRendererObj.trimStringToWidth(this.status.isEmpty() ? "Конфлікт версій перевіряється сервером." : this.status, this.w - 24),
            this.x + 12,
            this.y + this.h - 42,
            DarkPurpleStyle.TEXT_MUTED
         );
      this.upload.enabled = this.selected != null && !this.sent;
      super.drawScreen(value, value2, amount);
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         if (guiButton.id == 1 && this.selected != null && !this.sent) {
            try {
               if (this.selected.length() > 4194304L) {
                  throw new IllegalArgumentException("Файл перевищує 4 МБ");
               }

               byte[] byteArray = Files.readAllBytes(this.selected.toPath());
               SchematicGuard.validate(this.selected.getName(), byteArray);
               int value = 0;

               while (value < byteArray.length) {
                  int min2 = Math.min(value + 16384, byteArray.length);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           this.selected.getName(),
                           this.base.category,
                           value == 0,
                           min2 == byteArray.length,
                           Arrays.copyOfRange(byteArray, value, min2),
                           0,
                           "",
                           this.base.id
                        )
                     );
                  value = min2;
               }

               this.sent = true;
               this.status = "Надіслано. Результат у чаті; оновіть список.";
            } catch (Exception exception) {
               this.status = exception.getMessage() == null ? "Помилка запису" : exception.getMessage();
            }
         }
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      this.search.mouseClicked(value, value2, value3);
      int value4 = (value2 - this.y - 65) / 15;
      if (value3 == 0 && value >= this.x + 12 && value < this.x + this.w - 12 && value2 >= this.y + 65 && value4 < this.rows && value4 + this.scroll < this.files.size()) {
         this.selected = this.files.get(value4 + this.scroll);
      }
   }

   protected void keyTyped(char character, int value) {
      if (value != 1 && this.search.isFocused()) {
         String text = this.search.getText();
         this.search.textboxKeyTyped(character, value);
         if (!text.equals(this.search.getText())) {
            this.refresh();
         }
      } else {
         super.keyTyped(character, value);
      }
   }

   public void updateScreen() {
      this.search.updateCursorCounter();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel > 0) {
         this.scroll = Math.max(0, this.scroll - 1);
      }

      if (eventDWheel < 0) {
         this.scroll = Math.min(Math.max(0, this.files.size() - this.rows), this.scroll + 1);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
