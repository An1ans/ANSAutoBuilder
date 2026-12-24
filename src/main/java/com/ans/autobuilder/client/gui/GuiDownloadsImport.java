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

   public GuiDownloadsImport(GuiMultiFormatLoad var1) {
      this.parentScreen = var1;
      this.scanDownloads();
   }

   private File getSchematicsDir() {
      File var1 = new File(Minecraft.func_71410_x().field_71412_D, "schematics");
      if (!var1.exists()) {
         var1.mkdirs();
      }

      return var1;
   }

   private void scanDownloads() {
      this.found.clear();
      String var1 = System.getProperty("user.home");
      ArrayList<File> var2 = new ArrayList<>();
      var2.add(new File(var1, "Downloads"));
      var2.add(new File(var1, "Загрузки"));
      var2.add(new File(var1, "Завантаження"));
      File var3 = this.getSchematicsDir();
      SimpleDateFormat var4 = new SimpleDateFormat("dd.MM.yyyy HH:mm");

      for (File var6 : var2) {
         if (var6.exists() && var6.isDirectory()) {
            File[] var7 = var6.listFiles();
            if (var7 != null) {
               for (File var11 : var7) {
                  if (var11.isFile()) {
                     String var12 = var11.getName().toLowerCase();
                     if (var12.endsWith(".schematic")
                        || var12.endsWith(".schem")
                        || var12.endsWith(".litematic")
                        || var12.endsWith(".nbt")
                        || var12.endsWith(".schemplus")
                        || var12.endsWith(".bp")) {
                        long var13 = var11.lastModified();

                        try {
                           BasicFileAttributes var15 = Files.readAttributes(var11.toPath(), BasicFileAttributes.class);
                           if (var15.creationTime() != null && var15.creationTime().toMillis() > 0L) {
                              var13 = var15.creationTime().toMillis();
                           }
                        } catch (Throwable var16) {
                        }

                        boolean var17 = new File(var3, var11.getName()).exists();
                        this.found.add(new GuiDownloadsImport.FoundEntry(var11, var13, var4.format(new Date(var13)), var17));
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
            public int compare(GuiDownloadsImport.FoundEntry var1, GuiDownloadsImport.FoundEntry var2) {
               int var3 = GuiDownloadsImport.this.sortMode == GuiDownloadsImport.SortMode.DATE
                  ? Long.compare(var1.timestamp, var2.timestamp)
                  : var1.name.compareToIgnoreCase(var2.name);
               return GuiDownloadsImport.this.sortAsc ? var3 : -var3;
            }
         }
      );
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 20, 560);
      this.panelH = Math.min(this.field_146295_m - 20, 326);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 54;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 102;
      this.visibleRows = Math.max(4, (this.listH - 6) / 20);
      int var1 = this.panelY + this.panelH - 32;
      this.btnAddSelected = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, var1, 172, 22, "Додати обрану до списку", true);
      this.btnAddAll = new DarkPurpleStyle.StyledButton(2, this.panelX + 194, var1, 198, 22, "Завантажити всі в список", false);
      this.field_146292_n.add(this.btnAddSelected);
      this.field_146292_n.add(this.btnAddAll);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(3, this.panelX + this.panelW - 140, var1, 124, 22, "Назад", false));
      this.updateButtons();
   }

   private void updateButtons() {
      this.btnAddSelected.field_146124_l = this.selectedIndex >= 0 && this.selectedIndex < this.found.size();
      this.btnAddAll.field_146124_l = !this.found.isEmpty();
   }

   private boolean copyToSchematics(GuiDownloadsImport.FoundEntry var1) {
      try {
         File var2 = new File(this.getSchematicsDir(), var1.name);
         Files.copy(var1.file.toPath(), var2.toPath(), StandardCopyOption.REPLACE_EXISTING);
         var1.alreadyExists = true;
         return true;
      } catch (Throwable var3) {
         return false;
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 3) {
         this.parentScreen.refreshFiles();
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1 && this.selectedIndex >= 0 && this.selectedIndex < this.found.size()) {
         GuiDownloadsImport.FoundEntry var5 = this.found.get(this.selectedIndex);
         if (this.copyToSchematics(var5)) {
            this.statusMsg = "§aДодано: §e" + var5.name;
            if (this.field_146297_k.field_71439_g != null) {
               this.field_146297_k
                  .field_71439_g
                  .func_145747_a(new ChatComponentText("§a[ANS AutoBuilder]§f Схему §e" + var5.name + "§f скопійовано в папку schematics/."));
            }

            this.parentScreen.refreshFiles();
         } else {
            this.statusMsg = "§cПомилка копіювання файлу!";
         }
      } else if (var1.field_146127_k == 2 && !this.found.isEmpty()) {
         int var2 = 0;

         for (GuiDownloadsImport.FoundEntry var4 : this.found) {
            if (this.copyToSchematics(var4)) {
               var2++;
            }
         }

         if (this.field_146297_k.field_71439_g != null) {
            this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText("§a[ANS AutoBuilder]§f Додано схем до списку: §e" + var2 + "§f."));
         }

         this.parentScreen.refreshFiles();
         this.field_146297_k.func_147108_a(this.parentScreen);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (var3 == 0 && var2 >= this.listY - 14 && var2 <= this.listY - 1) {
         if (var1 >= this.listX + 86 && var1 <= this.listX + 260) {
            if (this.sortMode == GuiDownloadsImport.SortMode.NAME) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiDownloadsImport.SortMode.NAME;
               this.sortAsc = true;
            }

            this.sortEntries();
            return;
         }

         if (var1 >= this.listX + this.listW - 120 && var1 <= this.listX + this.listW) {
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

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 4) / 20;
         int var5 = this.scrollOffset + var4;
         if (var5 >= 0 && var5 < this.found.size()) {
            this.selectedIndex = var5;
            this.updateButtons();
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.found.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lПошук схем у папці Завантаження (Downloads)", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.func_73732_a(
         this.field_146289_q,
         "§7Знайдено файлів: " + this.found.size() + "  |  Копіюються у minecraft/schematics/",
         this.panelX + this.panelW / 2,
         this.panelY + 25,
         -7035976
      );
      String var4 = this.sortMode == GuiDownloadsImport.SortMode.NAME ? (this.sortAsc ? " §d▲" : " §d▼") : "";
      String var5 = this.sortMode == GuiDownloadsImport.SortMode.DATE ? (this.sortAsc ? " §d▲" : " §d▼") : "";
      this.field_146289_q.func_78276_b("§7Тип", this.listX + 8, this.listY - 12, -7035976);
      this.field_146289_q.func_78276_b("§7Назва схеми" + var4, this.listX + 92, this.listY - 12, -7035976);
      String var6 = "§7Дата" + var5;
      this.field_146289_q.func_78276_b(var6, this.listX + this.listW - this.field_146289_q.func_78256_a(var6) - 8, this.listY - 12, -7035976);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.found.isEmpty()) {
         this.func_73732_a(
            this.field_146289_q, "Нових схем у папці Завантаження не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976
         );
      } else {
         for (int var7 = 0; var7 < this.visibleRows; var7++) {
            int var8 = this.scrollOffset + var7;
            if (var8 >= this.found.size()) {
               break;
            }

            GuiDownloadsImport.FoundEntry var9 = this.found.get(var8);
            int var10 = this.listY + 4 + var7 * 20;
            boolean var11 = var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= var10 - 1 && var2 <= var10 + 20 - 3;
            if (var8 == this.selectedIndex) {
               Gui.func_73734_a(this.listX + 2, var10 - 1, this.listX + this.listW - 2, var10 + 20 - 3, -1435686695);
            } else if (var11) {
               Gui.func_73734_a(this.listX + 2, var10 - 1, this.listX + this.listW - 2, var10 + 20 - 3, 1144730455);
            }

            this.field_146289_q.func_78276_b(var9.badge, this.listX + 6, var10 + 4, -1906448);
            String var12 = var9.alreadyExists ? " §a(вже в списку)" : "";
            this.field_146289_q.func_78276_b(var9.nameColor + var9.name + var12, this.listX + 92, var10 + 4, -1906448);
            int var13 = this.field_146289_q.func_78256_a(var9.dateStr);
            this.field_146289_q.func_78276_b("§7" + var9.dateStr, this.listX + this.listW - var13 - 8, var10 + 4, -7035976);
         }
      }

      if (this.statusMsg != null) {
         this.func_73732_a(this.field_146289_q, this.statusMsg, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -1906448);
      }

      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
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

      FoundEntry(File var1, long var2, String var4, boolean var5) {
         this.file = var1;
         this.name = var1.getName();
         this.timestamp = var2;
         this.dateStr = var4;
         this.alreadyExists = var5;
         String var6 = this.name.toLowerCase();
         if (var6.endsWith(".schematic")) {
            this.badge = "§a[SCHEMATIC]";
            this.nameColor = "§a";
         } else if (var6.endsWith(".litematic")) {
            this.badge = "§b[LITEMATIC]";
            this.nameColor = "§b";
         } else if (var6.endsWith(".schem")) {
            this.badge = "§d[SCHEM]";
            this.nameColor = "§d";
         } else if (var6.endsWith(".bp")) {
            this.badge = "§6[BP]";
            this.nameColor = "§6";
         } else if (var6.endsWith(".nbt")) {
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
