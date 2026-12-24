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

   public GuiRevisionUpload(GuiScreen var1, ClientPublicCache.PublicItem var2) {
      this.parent = var1;
      this.base = var2;
   }

   private String ext(String var1) {
      return var1.substring(var1.lastIndexOf(46) + 1).toLowerCase(Locale.ROOT);
   }

   private void refresh() {
      this.files.clear();
      File var1 = new File(this.mc.mcDataDir, "schematics");
      File[] var2 = var1.listFiles();
      String var3 = this.search.getText().toLowerCase(Locale.ROOT);
      if (var2 != null) {
         for (File var7 : var2) {
            if (var7.isFile()
               && this.ext(var7.getName()).equals(this.ext(this.base.name))
               && SchematicGuard.validateFilename(var7.getName()) == null
               && var7.getName().toLowerCase(Locale.ROOT).contains(var3)) {
               this.files.add(var7);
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
      int var1 = (this.w - 30) / 2;
      this.upload = new DarkPurpleStyle.StyledButton(1, this.x + 12, this.y + this.h - 30, var1, 20, "Створити v" + (this.base.revision + 1), true);
      this.upload.enabled = false;
      this.buttonList.add(this.upload);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.x + 18 + var1, this.y + this.h - 30, var1, 20, "Назад", false));
      this.refresh();
   }

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.x, this.y, this.w, this.h);
      this.drawCenteredString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.base.name, this.w - 100) + " • v" + this.base.revision,
         this.x + this.w / 2,
         this.y + 9,
         -1906448
      );
      this.fontRendererObj.drawString("Обрати локальний файл ." + this.ext(this.base.name) + " (до 4 МБ)", this.x + 12, this.y + 25, -7035976);
      this.search.drawTextBox();
      int var4 = this.y + 65;
      drawRect(this.x + 12, var4, this.x + this.w - 12, var4 + this.rows * 15, DarkPurpleStyle.CARD_BG);
      if (this.files.isEmpty()) {
         this.fontRendererObj.drawString("Сумісних файлів немає", this.x + 18, var4 + 4, -7035976);
      }

      for (int var5 = 0; var5 < this.rows && var5 + this.scroll < this.files.size(); var5++) {
         File var6 = this.files.get(var5 + this.scroll);
         int var7 = var4 + var5 * 15;
         if (var6.equals(this.selected)) {
            drawRect(this.x + 13, var7, this.x + this.w - 13, var7 + 15, DarkPurpleStyle.BORDER_PURPLE);
         }

         this.fontRendererObj.drawString(this.fontRendererObj.trimStringToWidth(var6.getName(), this.w - 80), this.x + 18, var7 + 3, -1906448);
      }

      this.fontRendererObj
         .drawString(
            this.fontRendererObj.trimStringToWidth(this.status.isEmpty() ? "Конфлікт версій перевіряється сервером." : this.status, this.w - 24),
            this.x + 12,
            this.y + this.h - 42,
            -7035976
         );
      this.upload.enabled = this.selected != null && !this.sent;
      super.drawScreen(var1, var2, var3);
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 2) {
         this.mc.displayGuiScreen(this.parent);
      } else {
         if (var1.id == 1 && this.selected != null && !this.sent) {
            try {
               if (this.selected.length() > 4194304L) {
                  throw new IllegalArgumentException("Файл перевищує 4 МБ");
               }

               byte[] var2 = Files.readAllBytes(this.selected.toPath());
               SchematicGuard.validate(this.selected.getName(), var2);
               int var3 = 0;

               while (var3 < var2.length) {
                  int var4 = Math.min(var3 + 16384, var2.length);
                  PacketHandler.INSTANCE
                     .sendToServer(
                        new PacketPublicUploadChunk(
                           this.selected.getName(),
                           this.base.category,
                           var3 == 0,
                           var4 == var2.length,
                           Arrays.copyOfRange(var2, var3, var4),
                           0,
                           "",
                           this.base.id
                        )
                     );
                  var3 = var4;
               }

               this.sent = true;
               this.status = "Надіслано. Результат у чаті; оновіть список.";
            } catch (Exception var5) {
               this.status = var5.getMessage() == null ? "Помилка запису" : var5.getMessage();
            }
         }
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      this.search.mouseClicked(var1, var2, var3);
      int var4 = (var2 - this.y - 65) / 15;
      if (var3 == 0 && var1 >= this.x + 12 && var1 < this.x + this.w - 12 && var2 >= this.y + 65 && var4 < this.rows && var4 + this.scroll < this.files.size()) {
         this.selected = this.files.get(var4 + this.scroll);
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 != 1 && this.search.isFocused()) {
         String var3 = this.search.getText();
         this.search.textboxKeyTyped(var1, var2);
         if (!var3.equals(this.search.getText())) {
            this.refresh();
         }
      } else {
         super.keyTyped(var1, var2);
      }
   }

   public void updateScreen() {
      this.search.updateCursorCounter();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 > 0) {
         this.scroll = Math.max(0, this.scroll - 1);
      }

      if (var1 < 0) {
         this.scroll = Math.min(Math.max(0, this.files.size() - this.rows), this.scroll + 1);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
