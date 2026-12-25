package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketPublicDelete;
import com.ans.autobuilder.network.PacketPublicDownloadRequest;
import com.ans.autobuilder.network.PacketPublicListRequest;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiPublicSchematics extends GuiScreen {
   private static final int ROW_H = 20;
   private final GuiMultiFormatLoad parentScreen;
   private final List<ClientPublicCache.PublicItem> filtered = new ArrayList<>();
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
   private long lastSeenUpdate = -1L;
   private long lastSeenDownload = 0L;
   private int categoryFilterIndex = 0;
   private boolean categoryDropdownOpen = false;
   private final List<String> filterCategories = new ArrayList<>();
   private GuiTextField tfSearch;
   private String lastQuery = "";
   private GuiPublicSchematics.SortMode sortMode = GuiPublicSchematics.SortMode.DATE;
   private boolean sortAsc = false;
   private DarkPurpleStyle.StyledButton btnCategory;
   private DarkPurpleStyle.StyledButton btnTake;
   private DarkPurpleStyle.StyledButton btnDelete;
   private DarkPurpleStyle.StyledButton btnDetail;
   private String selectedId = null;
   private long lastPreviewRequest;
   private String hoveredId;
   private long hoverSince;
   private boolean confirmDelete = false;
   private String statusMessage = null;
   private int cachedScaleFactor = 1;
   private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd.MM.yy HH:mm");
   private final Map<String, GuiMultiFormatLoad.PreviewData> PUBLIC_PREVIEW_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, GuiMultiFormatLoad.PreviewData>(24, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, GuiMultiFormatLoad.PreviewData> entry) {
            return this.size() > 8;
         }
      }
   );
   private final Map<String, Long> PUBLIC_PREVIEW_INFLIGHT = Collections.synchronizedMap(new HashMap<>());
   private static final int BTN_CATEGORY = 1;
   private static final int BTN_REFRESH = 2;
   private static final int BTN_TAKE = 3;
   private static final int BTN_DELETE = 4;
   private static final int BTN_BACK = 5;

   public GuiPublicSchematics(GuiMultiFormatLoad guiMultiFormatLoad) {
      this.parentScreen = guiMultiFormatLoad;
      this.filterCategories.add("Всі");

      for (String text2 : PublicSchematicManager.CATEGORIES) {
         this.filterCategories.add(text2);
      }

      this.lastSeenDownload = ClientPublicCache.lastDownloadCompletedMs;
      PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
      this.rebuildFiltered();
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String text2 = this.filterCategories.get(this.categoryFilterIndex);
      String text3 = this.lastQuery == null ? "" : this.lastQuery.trim().toLowerCase();

      for (ClientPublicCache.PublicItem publicItem : ClientPublicCache.items) {
         if ("Всі".equals(text2) || text2.equals(publicItem.category)) {
            if (!text3.isEmpty()) {
               boolean contains2 = publicItem.name != null && publicItem.name.toLowerCase().contains(text3);
               boolean contains3 = publicItem.authorName != null && publicItem.authorName.toLowerCase().contains(text3);
               if (!contains2 && !contains3) {
                  continue;
               }
            }

            this.filtered.add(publicItem);
         }
      }

      Collections.sort(this.filtered, new Comparator<ClientPublicCache.PublicItem>() {
         public int compare(ClientPublicCache.PublicItem text2, ClientPublicCache.PublicItem publicItem2) {
            int value;
            if (GuiPublicSchematics.this.sortMode == GuiPublicSchematics.SortMode.DATE) {
               value = Long.compare(text2.publishedAt, publicItem2.publishedAt);
            } else if (GuiPublicSchematics.this.sortMode == GuiPublicSchematics.SortMode.AUTHOR) {
               String text4 = text2.authorName != null ? text2.authorName : "";
               String contains2 = publicItem2.authorName != null ? publicItem2.authorName : "";
               value = text4.compareToIgnoreCase(contains2);
            } else {
               String contains3 = text2.name != null ? text2.name : "";
               String text5 = publicItem2.name != null ? publicItem2.name : "";
               value = contains3.compareToIgnoreCase(text5);
            }

            return GuiPublicSchematics.this.sortAsc ? value : -value;
         }
      });
      this.selectedIndex = -1;

      for (int text5 = 0; text5 < this.filtered.size(); text5++) {
         if (this.filtered.get(text5).id.equals(this.selectedId)) {
            this.selectedIndex = text5;
            break;
         }
      }

      this.confirmDelete = false;
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.filtered.size() - Math.max(1, this.visibleRows)));
      if (this.btnTake != null) {
         this.updateButtons();
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.cachedScaleFactor = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight).getScaleFactor();
      this.panelW = Math.min(this.width - 16, 600);
      this.panelH = Math.min(this.height - 16, 340);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 16, this.panelY + 38, (this.panelW - 40) * 4 / 10, 18);
      this.tfSearch.setMaxStringLength(64);
      this.tfSearch.setText(this.lastQuery);
      this.btnCategory = new DarkPurpleStyle.StyledButton(
         1,
         this.panelX + 20 + (this.panelW - 40) * 4 / 10,
         this.panelY + 38,
         (this.panelW - 40) * 4 / 10,
         18,
         "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + (this.categoryDropdownOpen ? " ▲" : " ▼"),
         false
      );
      this.buttonList.add(this.btnCategory);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(7, this.panelX + this.panelW - 68, this.panelY + 6, 52, 17, "Квоти", false));
      this.buttonList
         .add(
            new DarkPurpleStyle.StyledButton(
               2, this.panelX + this.panelW - 16 - (this.panelW - 40) * 2 / 10, this.panelY + 38, (this.panelW - 40) * 2 / 10, 18, "Оновити", false
            )
         );
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 74;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 122;
      this.visibleRows = Math.max(1, (this.listH - 6) / 20);
      int value = this.panelY + this.panelH - 32;
      int value2 = (this.panelW - 44) / 4;
      this.btnTake = new DarkPurpleStyle.StyledButton(3, this.panelX + 16, value, value2, 22, "Завантажити", true);
      this.btnDelete = new DarkPurpleStyle.StyledButton(4, this.panelX + 20 + 2 * value2, value, value2, 22, "Видалити", false);
      this.btnDetail = new DarkPurpleStyle.StyledButton(6, this.panelX + 20 + value2, value, value2, 22, "Доступ / чат", false);
      this.buttonList.add(this.btnDetail);
      this.buttonList.add(this.btnTake);
      this.buttonList.add(this.btnDelete);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(5, this.panelX + 24 + 3 * value2, value, value2, 22, "Назад", false));
      this.updateButtons();
   }

   private boolean canDeleteSelected() {
      if (this.selectedIndex < 0 || this.selectedIndex >= this.filtered.size()) {
         return false;
      } else if (ClientPublicCache.isAdmin) {
         return true;
      } else {
         ClientPublicCache.PublicItem publicItem = this.filtered.get(this.selectedIndex);
         if (this.mc.thePlayer == null) {
            return false;
         } else {
            String text2 = this.mc.thePlayer.getUniqueID().toString();
            return text2.equals(publicItem.authorUuid);
         }
      }
   }

   private void updateButtons() {
      boolean size2 = this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size();
      this.btnTake.enabled = size2;
      this.btnDetail.enabled = size2;
      this.btnDelete.enabled = this.canDeleteSelected();
      this.btnDelete.displayString = this.confirmDelete ? "§cТочно?" : "Видалити";
   }

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
         case 1:
            this.categoryDropdownOpen = !this.categoryDropdownOpen;
            this.btnCategory.displayString = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + (this.categoryDropdownOpen ? " ▲" : " ▼");
            break;
         case 2:
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
            this.statusMessage = "§7Оновлення списку...";
            break;
         case 3:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size()) {
               ClientPublicCache.PublicItem publicItem = this.filtered.get(this.selectedIndex);
               ClientPublicCache.lastDownloadError = null;
               PacketHandler.INSTANCE.sendToServer(new PacketPublicDownloadRequest(publicItem.id));
               this.statusMessage = "§eЗавантаження схеми " + publicItem.name + "...";
            }
            break;
         case 4:
            if (this.canDeleteSelected()) {
               if (!this.confirmDelete) {
                  this.confirmDelete = true;
                  this.updateButtons();
               } else {
                  ClientPublicCache.PublicItem publicItem2 = this.filtered.get(this.selectedIndex);
                  PacketHandler.INSTANCE.sendToServer(new PacketPublicDelete(publicItem2.id));
                  this.confirmDelete = false;
                  this.updateButtons();
               }
            }
            break;
         case 5:
            this.parentScreen.refreshFiles();
            this.mc.displayGuiScreen(this.parentScreen);
            break;
         case 6:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size()) {
               this.mc.displayGuiScreen(new GuiSharedProject(this, this.filtered.get(this.selectedIndex).id));
            }
            break;
         case 7:
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(4, "", 0, ""));
            this.statusMessage = "Квоти бібліотеки — у чаті";
      }
   }

   protected void keyTyped(char character, int value) {
      if (value == 1 && this.categoryDropdownOpen) {
         this.categoryDropdownOpen = false;
         this.btnCategory.displayString = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
      } else if (this.tfSearch.isFocused()) {
         this.tfSearch.textboxKeyTyped(character, value);
         String text2 = this.tfSearch.getText();
         if (!text2.equals(this.lastQuery)) {
            this.lastQuery = text2;
            this.rebuildFiltered();
         }
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      if (this.categoryDropdownOpen && value3 == 0) {
         int value4 = this.btnCategory.xPosition;
         int value5 = this.btnCategory.yPosition + this.btnCategory.height + 2;
         int value6 = this.btnCategory.width;
         byte value7 = 15;
         int size2 = this.filterCategories.size() * value7 + 6;
         if (value >= value4 && value <= value4 + value6 && value2 >= value5 && value2 <= value5 + size2) {
            int value8 = (value2 - value5 - 3) / value7;
            if (value8 >= 0 && value8 < this.filterCategories.size()) {
               this.categoryFilterIndex = value8;
               this.categoryDropdownOpen = false;
               this.btnCategory.displayString = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
               this.confirmDelete = false;
               this.rebuildFiltered();
            }

            return;
         }

         if (value < this.btnCategory.xPosition
            || value > this.btnCategory.xPosition + this.btnCategory.width
            || value2 < this.btnCategory.yPosition
            || value2 > this.btnCategory.yPosition + this.btnCategory.height) {
            this.categoryDropdownOpen = false;
            this.btnCategory.displayString = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
         }
      }

      super.mouseClicked(value, value2, value3);
      this.tfSearch.mouseClicked(value, value2, value3);
      if (value3 == 0 && value2 >= this.listY - 14 && value2 <= this.listY - 1) {
         if (value >= this.listX + 4 && value <= this.listX + this.listW * 4 / 10) {
            if (this.sortMode == GuiPublicSchematics.SortMode.NAME) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiPublicSchematics.SortMode.NAME;
               this.sortAsc = true;
            }

            this.rebuildFiltered();
            return;
         }

         if (value >= this.listX + this.listW * 6 / 10 && value <= this.listX + this.listW * 8 / 10) {
            if (this.sortMode == GuiPublicSchematics.SortMode.AUTHOR) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiPublicSchematics.SortMode.AUTHOR;
               this.sortAsc = true;
            }

            this.rebuildFiltered();
            return;
         }

         if (value >= this.listX + this.listW * 8 / 10 && value <= this.listX + this.listW) {
            if (this.sortMode == GuiPublicSchematics.SortMode.DATE) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiPublicSchematics.SortMode.DATE;
               this.sortAsc = false;
            }

            this.rebuildFiltered();
            return;
         }
      }

      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value9 = (value2 - this.listY - 4) / 20;
         int value10 = this.scrollOffset + value9;
         if (value10 >= 0 && value10 < this.filtered.size()) {
            this.selectedIndex = value10;
            this.selectedId = this.filtered.get(value10).id;
            this.confirmDelete = false;
            this.updateButtons();
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   private String formatColor(String text2) {
      String text3 = text2.toLowerCase();
      if (text3.endsWith(".schematic")) {
         return "§a";
      } else if (text3.endsWith(".litematic")) {
         return "§b";
      } else if (text3.endsWith(".schem")) {
         return "§d";
      } else if (text3.endsWith(".bp")) {
         return "§6";
      } else {
         return text3.endsWith(".nbt") ? "§e" : "§9";
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      if (ClientPublicCache.lastUpdatedMs != this.lastSeenUpdate) {
         this.lastSeenUpdate = ClientPublicCache.lastUpdatedMs;
         this.PUBLIC_PREVIEW_CACHE.clear();
         this.PUBLIC_PREVIEW_INFLIGHT.clear();
         this.rebuildFiltered();
         if ("§7Оновлення списку...".equals(this.statusMessage)) {
            this.statusMessage = null;
         }
      }

      if (ClientPublicCache.lastDownloadCompletedMs > this.lastSeenDownload) {
         this.lastSeenDownload = ClientPublicCache.lastDownloadCompletedMs;
         if (this.mc.thePlayer != null) {
            this.mc
               .thePlayer
               .addChatMessage(
                  new ChatComponentText(
                     "§a[ANS AutoBuilder]§f Схему §e"
                        + ClientPublicCache.lastDownloadedFile
                        + "§f (автор: §d"
                        + ClientPublicCache.lastDownloadedAuthor
                        + "§f) додано до вашого списку!"
                  )
               );
         }

         this.parentScreen.refreshFiles();
         this.mc.displayGuiScreen(this.parentScreen);
      } else {
         DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
         this.drawCenteredString(
            this.fontRendererObj,
            "§lСпільна бібліотека / Версії" + (ClientPublicCache.isAdmin ? " §c[Адмін]" : ""),
            this.panelX + (this.panelW - 52) / 2,
            this.panelY + 10,
            DarkPurpleStyle.TEXT_PRIMARY
         );
         this.drawCenteredString(this.fontRendererObj, "§7Пошук за назвою або ніком автора:", this.panelX + 126, this.panelY + 25, DarkPurpleStyle.TEXT_MUTED);
         DarkPurpleStyle.field(this.tfSearch);
         String text2 = this.sortMode == GuiPublicSchematics.SortMode.NAME ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         String text3 = this.sortMode == GuiPublicSchematics.SortMode.AUTHOR ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         String text4 = this.sortMode == GuiPublicSchematics.SortMode.DATE ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         this.fontRendererObj.drawString("§7Назва схеми" + text2, this.listX + 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
         this.fontRendererObj.drawString("§7Доступ", this.listX + this.listW * 4 / 10, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
         this.fontRendererObj.drawString("§7Автор" + text3, this.listX + this.listW * 6 / 10, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
         String text5 = "§7Дата" + text4;
         this.fontRendererObj.drawString(text5, this.listX + this.listW - this.fontRendererObj.getStringWidth(text5) - 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
         Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
         Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
         Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
         ClientPublicCache.PublicItem publicItem = null;
         if (this.filtered.isEmpty()) {
            this.drawCenteredString(
               this.fontRendererObj, "Публічних схем за цим фільтром не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED
            );
         } else {
            for (int index = 0; index < this.visibleRows; index++) {
               int value3 = this.scrollOffset + index;
               if (value3 >= this.filtered.size()) {
                  break;
               }

               ClientPublicCache.PublicItem publicItem2 = this.filtered.get(value3);
               int value4 = this.listY + 4 + index * 20;
               boolean flag = !this.categoryDropdownOpen
                  && value >= this.listX
                  && value <= this.listX + this.listW
                  && value2 >= value4 - 1
                  && value2 <= value4 + 20 - 3;
               if (flag) {
                  publicItem = publicItem2;
               }

               if (value3 == this.selectedIndex) {
                  Gui.drawRect(this.listX + 2, value4 - 1, this.listX + this.listW - 2, value4 + 20 - 3, DarkPurpleStyle.SELECTED);
               } else if (flag) {
                  Gui.drawRect(this.listX + 2, value4 - 1, this.listX + this.listW - 2, value4 + 20 - 3, DarkPurpleStyle.ROW);
               }

               String text6 = " v" + publicItem2.revision + (publicItem2.head ? "*" : "");
               String text7 = this.fontRendererObj.trimStringToWidth(publicItem2.name, Math.max(8, this.listW * 4 / 10 - 14 - this.fontRendererObj.getStringWidth(text6)))
                  + text6;
               this.fontRendererObj.drawString(this.formatColor(publicItem2.name) + text7, this.listX + 8, value4 + 4, DarkPurpleStyle.TEXT_PRIMARY);
               String text8 = this.fontRendererObj.trimStringToWidth(PublicSchematicManager.visibilityName(publicItem2.visibility), Math.max(5, this.listW / 5 - 6));
               this.fontRendererObj.drawString("§7" + text8, this.listX + this.listW * 4 / 10, value4 + 4, DarkPurpleStyle.TEXT_MUTED);
               this.fontRendererObj
                  .drawString(
                     "§d" + this.fontRendererObj.trimStringToWidth(publicItem2.authorName, Math.max(8, this.listW / 5 - 8)),
                     this.listX + this.listW * 6 / 10,
                     value4 + 4,
                     DarkPurpleStyle.TEXT_PRIMARY
                  );
               String text9 = new SimpleDateFormat(this.listW < 480 ? "dd.MM.yy" : "dd.MM.yy HH:mm").format(new Date(publicItem2.publishedAt));
               int stringWidth = this.fontRendererObj.getStringWidth(text9);
               this.fontRendererObj.drawString("§7" + text9, this.listX + this.listW - stringWidth - 8, value4 + 4, DarkPurpleStyle.TEXT_MUTED);
            }
         }

         if (ClientPublicCache.lastDownloadError != null) {
            this.statusMessage = ClientPublicCache.lastDownloadError;
         }

         if (this.statusMessage != null) {
            this.drawCenteredString(this.fontRendererObj, this.statusMessage, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, DarkPurpleStyle.TEXT_PRIMARY);
         }

         super.drawScreen(value, value2, amount);
         if (this.categoryDropdownOpen) {
            int value5 = this.btnCategory.xPosition;
            int value6 = this.btnCategory.yPosition + this.btnCategory.height + 2;
            int value7 = this.btnCategory.width;
            byte value8 = 15;
            int size2 = this.filterCategories.size() * value8 + 6;
            DarkPurpleStyle.drawOrnatePanel(value5, value6, value7, size2, DarkPurpleStyle.PANEL_BG, DarkPurpleStyle.BORDER_PURPLE);

            for (int index2 = 0; index2 < this.filterCategories.size(); index2++) {
               int value9 = value6 + 3 + index2 * value8;
               boolean flag2 = value >= value5 + 2 && value <= value5 + value7 - 2 && value2 >= value9 && value2 < value9 + value8;
               if (index2 == this.categoryFilterIndex) {
                  Gui.drawRect(value5 + 3, value9, value5 + value7 - 3, value9 + value8, DarkPurpleStyle.SELECTED);
               } else if (flag2) {
                  Gui.drawRect(value5 + 3, value9, value5 + value7 - 3, value9 + value8, DarkPurpleStyle.ROW);
               }

               this.fontRendererObj.drawString(this.filterCategories.get(index2), value5 + 8, value9 + 3, DarkPurpleStyle.TEXT_PRIMARY);
            }
         }

         if (publicItem == null) {
            this.hoveredId = null;
         } else if (!publicItem.id.equals(this.hoveredId)) {
            this.hoveredId = publicItem.id;
            this.hoverSince = System.currentTimeMillis();
         }

         if (publicItem != null && !this.categoryDropdownOpen && System.currentTimeMillis() - this.hoverSince > 400L) {
            GuiMultiFormatLoad.PreviewData previewData = this.getOrRequestPublicPreview(publicItem);
            GuiMultiFormatLoad.renderPreviewPopup(previewData, this, value, value2, this.cachedScaleFactor);
         }
      }
   }

   private GuiMultiFormatLoad.PreviewData getOrRequestPublicPreview(final ClientPublicCache.PublicItem var1) {
      GuiMultiFormatLoad.PreviewData previewData = this.PUBLIC_PREVIEW_CACHE.get(var1.id);
      if (previewData != null) {
         return previewData;
      } else {
         final byte[] var3 = ClientPublicCache.takePreviewBytes(var1.id);
         if (var3 != null) {
            GuiMultiFormatLoad.PREVIEW_EXECUTOR
               .submit(
                  new Runnable() {
                     @Override
                     public void run() {
                        try {
                           GuiMultiFormatLoad.PreviewData previewData2 = GuiMultiFormatLoad.buildPreviewDataFromBytes(var1.name, var3);
                           GuiPublicSchematics.this.PUBLIC_PREVIEW_CACHE.put(var1.id, previewData2);
                        } catch (Throwable throwable) {
                           GuiPublicSchematics.this.PUBLIC_PREVIEW_CACHE
                              .put(var1.id, new GuiMultiFormatLoad.PreviewData(0, 0, 0, 0, 0.5F, null, "Попередній перегляд недоступний"));
                        } finally {
                           GuiPublicSchematics.this.PUBLIC_PREVIEW_INFLIGHT.remove(var1.id);
                        }
                     }
                  }
               );
            return GuiMultiFormatLoad.LOADING_SENTINEL;
         } else {
            long currentTimeMillis2 = System.currentTimeMillis();
            Long long2 = this.PUBLIC_PREVIEW_INFLIGHT.get(var1.id);
            if (currentTimeMillis2 - this.lastPreviewRequest > 900L && (long2 == null || currentTimeMillis2 - long2 > 12000L)) {
               this.lastPreviewRequest = currentTimeMillis2;
               this.PUBLIC_PREVIEW_INFLIGHT.put(var1.id, currentTimeMillis2);
               PacketHandler.INSTANCE.sendToServer(new PacketPublicDownloadRequest(var1.id, true));
            }

            return GuiMultiFormatLoad.LOADING_SENTINEL;
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static enum SortMode {
      NAME,
      AUTHOR,
      DATE;
   }
}
