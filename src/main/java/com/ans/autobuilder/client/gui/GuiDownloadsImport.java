package com.ans.autobuilder.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiDownloadsImport extends GuiScreen {
   private static final int ROW_H = 20;
   private final GuiMultiFormatLoad parentScreen;
   private final List<GuiDownloadsImport.FoundEntry> found = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private int selectedIndex = -1;
   private int scrollOffset = 0;
   private DarkPurpleStyle.StyledButton btnAddSelected;
   private DarkPurpleStyle.StyledButton btnAddAll;
   private GuiDownloadsImport.SortMode sortMode = GuiDownloadsImport.SortMode.NAME;
   private boolean sortAsc = true;
   private String statusMsg = null;
   private static final int BTN_ADD_SELECTED = 1;
   private static final int BTN_ADD_ALL = 2;
   private static final int BTN_BACK = 3;

   public GuiDownloadsImport(GuiMultiFormatLoad guiMultiFormatLoad) {
      this.parentScreen = guiMultiFormatLoad;
      this.scanDownloads();
   }

   private File getSchematicsDir() {
      File file2 = new File(Minecraft.getMinecraft().mcDataDir, "schematics");
      if (!file2.exists()) {
         file2.mkdirs();
      }

      return file2;
   }

   private void scanDownloads() {
      this.found.clear();
      String text2 = System.getProperty("user.home");
      ArrayList<File> fileList = new ArrayList<>();
      fileList.add(new File(text2, "Downloads"));
      fileList.add(new File(text2, "Загрузки"));
      fileList.add(new File(text2, "Завантаження"));
      File file2 = this.getSchematicsDir();
      SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm");

      for (File file3 : fileList) {
         if (file3.exists() && file3.isDirectory()) {
            File[] fileArray = file3.listFiles();
            if (fileArray != null) {
               for (File file4 : fileArray) {
                  if (file4.isFile()) {
                     String text3 = file4.getName().toLowerCase(java.util.Locale.ROOT);
                     if (text3.endsWith(".schematic")
                        || text3.endsWith(".schem")
                        || text3.endsWith(".litematic")
                        || text3.endsWith(".nbt")
                        || text3.endsWith(".schemplus")
                        || text3.endsWith(".bp")) {
                        long lastModified2 = file4.lastModified();

                        try {
                           BasicFileAttributes basicFileAttributes = Files.readAttributes(file4.toPath(), BasicFileAttributes.class);
                           if (basicFileAttributes.creationTime() != null && basicFileAttributes.creationTime().toMillis() > 0L) {
                              lastModified2 = basicFileAttributes.creationTime().toMillis();
                           }
                        } catch (Throwable throwable) {
                        }

                        boolean file5 = new File(file2, file4.getName()).exists();
                        this.found.add(new GuiDownloadsImport.FoundEntry(file4, lastModified2, simpleDateFormat.format(new Date(lastModified2)), file5));
                     }
                  }
               }
            }
         }
      }

      this.sortEntries();
   }

   private void sortEntries() {
      Collections.sort(
         this.found,
         new Comparator<GuiDownloadsImport.FoundEntry>() {
            public int compare(GuiDownloadsImport.FoundEntry foundEntry, GuiDownloadsImport.FoundEntry foundEntry2) {
               int compareToIgnoreCase2 = GuiDownloadsImport.this.sortMode == GuiDownloadsImport.SortMode.DATE
                  ? Long.compare(foundEntry.timestamp, foundEntry2.timestamp)
                  : foundEntry.name.compareToIgnoreCase(foundEntry2.name);
               return GuiDownloadsImport.this.sortAsc ? compareToIgnoreCase2 : -compareToIgnoreCase2;
            }
         }
      );
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 20, 560);
      this.panelH = Math.min(this.height - 20, 326);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 54;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 102;
      this.visibleRows = Math.max(4, (this.listH - 6) / 20);
      int value = this.panelY + this.panelH - 32;
      int fit = this.panelW - 32;
      this.btnAddSelected = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, value, 172 * fit / 528, 22, "Додати обрану до списку", true);
      this.btnAddAll = new DarkPurpleStyle.StyledButton(2, this.panelX + 16 + 178 * fit / 528, value, 198 * fit / 528, 22, "Завантажити всі в список", false);
      this.buttonList.add(this.btnAddSelected);
      this.buttonList.add(this.btnAddAll);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(3, this.panelX + this.panelW - 16 - 124 * fit / 528, value, 124 * fit / 528, 22, "Назад", false));
      this.updateButtons();
   }

   private void updateButtons() {
      this.btnAddSelected.enabled = this.selectedIndex >= 0 && this.selectedIndex < this.found.size();
      this.btnAddAll.enabled = !this.found.isEmpty();
   }

   private boolean copyToSchematics(GuiDownloadsImport.FoundEntry foundEntry) {
      try {
         File file2 = new File(this.getSchematicsDir(), foundEntry.name);
         Files.copy(foundEntry.file.toPath(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);
         foundEntry.alreadyExists = true;
         return true;
      } catch (Throwable throwable) {
         return false;
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 3) {
         this.parentScreen.refreshFiles();
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1 && this.selectedIndex >= 0 && this.selectedIndex < this.found.size()) {
         GuiDownloadsImport.FoundEntry foundEntry = this.found.get(this.selectedIndex);
         if (this.copyToSchematics(foundEntry)) {
            this.statusMsg = "§aДодано: §e" + foundEntry.name;
            if (this.mc.thePlayer != null) {
               this.mc
                  .thePlayer
                  .addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Схему §e" + foundEntry.name + "§f скопійовано в папку schematics/."));
            }

            this.parentScreen.refreshFiles();
         } else {
            this.statusMsg = "§cПомилка копіювання файлу!";
         }
      } else if (guiButton.id == 2 && !this.found.isEmpty()) {
         int value = 0;

         for (GuiDownloadsImport.FoundEntry foundEntry2 : this.found) {
            if (this.copyToSchematics(foundEntry2)) {
               value++;
            }
         }

         if (this.mc.thePlayer != null) {
            this.mc.thePlayer.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Додано схем до списку: §e" + value + "§f."));
         }

         this.parentScreen.refreshFiles();
         this.mc.displayGuiScreen(this.parentScreen);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (value3 == 0 && value2 >= this.listY - 14 && value2 <= this.listY - 1) {
         if (value >= this.listX + 86 && value <= this.listX + 260) {
            if (this.sortMode == GuiDownloadsImport.SortMode.NAME) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiDownloadsImport.SortMode.NAME;
               this.sortAsc = true;
            }

            this.sortEntries();
            return;
         }

         if (value >= this.listX + this.listW - 120 && value <= this.listX + this.listW) {
            if (this.sortMode == GuiDownloadsImport.SortMode.DATE) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiDownloadsImport.SortMode.DATE;
               this.sortAsc = false;
            }

            this.sortEntries();
            return;
         }
      }

      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 4) / 20;
         int value5 = this.scrollOffset + value4;
         if (value5 >= 0 && value5 < this.found.size()) {
            this.selectedIndex = value5;
            this.updateButtons();
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.found.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lПошук схем у папці Завантаження (Downloads)", this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Знайдено файлів: " + this.found.size() + "  |  Копіюються у minecraft/schematics/",
         this.panelX + this.panelW / 2,
         this.panelY + 25,
         DarkPurpleStyle.TEXT_MUTED
      );
      String text2 = this.sortMode == GuiDownloadsImport.SortMode.NAME ? (this.sortAsc ? " §d▲" : " §d▼") : "";
      String text3 = this.sortMode == GuiDownloadsImport.SortMode.DATE ? (this.sortAsc ? " §d▲" : " §d▼") : "";
      this.fontRendererObj.drawString("§7Тип", this.listX + 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("§7Назва схеми" + text2, this.listX + 92, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      String text4 = "§7Дата" + text3;
      this.fontRendererObj.drawString(text4, this.listX + this.listW - this.fontRendererObj.getStringWidth(text4) - 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.found.isEmpty()) {
         this.drawCenteredString(
            this.fontRendererObj, "Нових схем у папці Завантаження не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED
         );
      } else {
         for (int index = 0; index < this.visibleRows; index++) {
            int value3 = this.scrollOffset + index;
            if (value3 >= this.found.size()) {
               break;
            }

            GuiDownloadsImport.FoundEntry foundEntry = this.found.get(value3);
            int value4 = this.listY + 4 + index * 20;
            boolean flag = value >= this.listX && value <= this.listX + this.listW && value2 >= value4 - 1 && value2 <= value4 + 20 - 3;
            if (value3 == this.selectedIndex) {
               Gui.drawRect(this.listX + 2, value4 - 1, this.listX + this.listW - 2, value4 + 20 - 3, DarkPurpleStyle.SELECTED);
            } else if (flag) {
               Gui.drawRect(this.listX + 2, value4 - 1, this.listX + this.listW - 2, value4 + 20 - 3, DarkPurpleStyle.ROW);
            }

            this.fontRendererObj.drawString(foundEntry.badge, this.listX + 6, value4 + 4, DarkPurpleStyle.TEXT_PRIMARY);
            String text5 = foundEntry.alreadyExists ? " §a(вже в списку)" : "";
            this.fontRendererObj.drawString(foundEntry.nameColor + foundEntry.name + text5, this.listX + 92, value4 + 4, DarkPurpleStyle.TEXT_PRIMARY);
            int stringWidth = this.fontRendererObj.getStringWidth(foundEntry.dateStr);
            this.fontRendererObj.drawString("§7" + foundEntry.dateStr, this.listX + this.listW - stringWidth - 8, value4 + 4, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      if (this.statusMsg != null) {
         this.drawCenteredString(this.fontRendererObj, this.statusMsg, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, DarkPurpleStyle.TEXT_PRIMARY);
      }

      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static class FoundEntry {
      final File file;
      final String name;
      final String badge;
      final String nameColor;
      final long timestamp;
      final String dateStr;
      boolean alreadyExists;

      FoundEntry(File file2, long value, String text2, boolean flag) {
         this.file = file2;
         this.name = file2.getName();
         this.timestamp = value;
         this.dateStr = text2;
         this.alreadyExists = flag;
         String text3 = this.name.toLowerCase(java.util.Locale.ROOT);
         if (text3.endsWith(".schematic")) {
            this.badge = "§a[SCHEMATIC]";
            this.nameColor = "§a";
         } else if (text3.endsWith(".litematic")) {
            this.badge = "§b[LITEMATIC]";
            this.nameColor = "§b";
         } else if (text3.endsWith(".schem")) {
            this.badge = "§d[SCHEM]";
            this.nameColor = "§d";
         } else if (text3.endsWith(".bp")) {
            this.badge = "§6[BP]";
            this.nameColor = "§6";
         } else if (text3.endsWith(".nbt")) {
            this.badge = "§e[NBT]";
            this.nameColor = "§e";
         } else {
            this.badge = "§9[SCHEM+]";
            this.nameColor = "§9";
         }
      }
   }

   private static enum SortMode {
      NAME,
      DATE;
   }
}
