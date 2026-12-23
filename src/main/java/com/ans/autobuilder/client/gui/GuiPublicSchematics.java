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
         protected boolean removeEldestEntry(Entry<String, GuiMultiFormatLoad.PreviewData> var1) {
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

   public GuiPublicSchematics(GuiMultiFormatLoad var1) {
      this.parentScreen = var1;
      this.filterCategories.add("Всі");

      for (String var5 : PublicSchematicManager.CATEGORIES) {
         this.filterCategories.add(var5);
      }

      this.lastSeenDownload = ClientPublicCache.lastDownloadCompletedMs;
      PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
      this.rebuildFiltered();
   }

   private void rebuildFiltered() {
      this.filtered.clear();
      String var1 = this.filterCategories.get(this.categoryFilterIndex);
      String var2 = this.lastQuery == null ? "" : this.lastQuery.trim().toLowerCase();

      for (ClientPublicCache.PublicItem var4 : ClientPublicCache.items) {
         if ("Всі".equals(var1) || var1.equals(var4.category)) {
            if (!var2.isEmpty()) {
               boolean var5 = var4.name != null && var4.name.toLowerCase().contains(var2);
               boolean var6 = var4.authorName != null && var4.authorName.toLowerCase().contains(var2);
               if (!var5 && !var6) {
                  continue;
               }
            }

            this.filtered.add(var4);
         }
      }

      Collections.sort(this.filtered, new Comparator<ClientPublicCache.PublicItem>() {
         public int compare(ClientPublicCache.PublicItem var1, ClientPublicCache.PublicItem var2x) {
            int var3;
            if (GuiPublicSchematics.this.sortMode == GuiPublicSchematics.SortMode.DATE) {
               var3 = Long.compare(var1.publishedAt, var2x.publishedAt);
            } else if (GuiPublicSchematics.this.sortMode == GuiPublicSchematics.SortMode.AUTHOR) {
               String var4x = var1.authorName != null ? var1.authorName : "";
               String var5 = var2x.authorName != null ? var2x.authorName : "";
               var3 = var4x.compareToIgnoreCase(var5);
            } else {
               String var6 = var1.name != null ? var1.name : "";
               String var7 = var2x.name != null ? var2x.name : "";
               var3 = var6.compareToIgnoreCase(var7);
            }

            return GuiPublicSchematics.this.sortAsc ? var3 : -var3;
         }
      });
      this.selectedIndex = -1;

      for (int var7 = 0; var7 < this.filtered.size(); var7++) {
         if (this.filtered.get(var7).id.equals(this.selectedId)) {
            this.selectedIndex = var7;
            break;
         }
      }

      this.confirmDelete = false;
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.filtered.size() - Math.max(1, this.visibleRows)));
      if (this.btnTake != null) {
         this.updateButtons();
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.cachedScaleFactor = new ScaledResolution(this.field_146297_k, this.field_146297_k.field_71443_c, this.field_146297_k.field_71440_d).func_78325_e();
      this.panelW = Math.min(this.field_146294_l - 16, 600);
      this.panelH = Math.min(this.field_146295_m - 16, 340);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.field_146289_q, this.panelX + 16, this.panelY + 38, (this.panelW - 40) * 4 / 10, 18);
      this.tfSearch.func_146203_f(64);
      this.tfSearch.func_146180_a(this.lastQuery);
      this.btnCategory = new DarkPurpleStyle.StyledButton(
         1,
         this.panelX + 20 + (this.panelW - 40) * 4 / 10,
         this.panelY + 38,
         (this.panelW - 40) * 4 / 10,
         18,
         "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + (this.categoryDropdownOpen ? " ▲" : " ▼"),
         false
      );
      this.field_146292_n.add(this.btnCategory);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(7, this.panelX + this.panelW - 68, this.panelY + 6, 52, 17, "Квоти", false));
      this.field_146292_n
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
      int var1 = this.panelY + this.panelH - 32;
      int var2 = (this.panelW - 44) / 4;
      this.btnTake = new DarkPurpleStyle.StyledButton(3, this.panelX + 16, var1, var2, 22, "Завантажити", true);
      this.btnDelete = new DarkPurpleStyle.StyledButton(4, this.panelX + 20 + 2 * var2, var1, var2, 22, "Видалити", false);
      this.btnDetail = new DarkPurpleStyle.StyledButton(6, this.panelX + 20 + var2, var1, var2, 22, "Доступ / чат", false);
      this.field_146292_n.add(this.btnDetail);
      this.field_146292_n.add(this.btnTake);
      this.field_146292_n.add(this.btnDelete);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(5, this.panelX + 24 + 3 * var2, var1, var2, 22, "Назад", false));
      this.updateButtons();
   }

   private boolean canDeleteSelected() {
      if (this.selectedIndex < 0 || this.selectedIndex >= this.filtered.size()) {
         return false;
      } else if (ClientPublicCache.isAdmin) {
         return true;
      } else {
         ClientPublicCache.PublicItem var1 = this.filtered.get(this.selectedIndex);
         if (this.field_146297_k.field_71439_g == null) {
            return false;
         } else {
            String var2 = this.field_146297_k.field_71439_g.func_110124_au().toString();
            return var2.equals(var1.authorUuid);
         }
      }
   }

   private void updateButtons() {
      boolean var1 = this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size();
      this.btnTake.field_146124_l = var1;
      this.btnDetail.field_146124_l = var1;
      this.btnDelete.field_146124_l = this.canDeleteSelected();
      this.btnDelete.field_146126_j = this.confirmDelete ? "§cТочно?" : "Видалити";
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 1:
            this.categoryDropdownOpen = !this.categoryDropdownOpen;
            this.btnCategory.field_146126_j = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + (this.categoryDropdownOpen ? " ▲" : " ▼");
            break;
         case 2:
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
            this.statusMessage = "§7Оновлення списку...";
            break;
         case 3:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size()) {
               ClientPublicCache.PublicItem var3 = this.filtered.get(this.selectedIndex);
               ClientPublicCache.lastDownloadError = null;
               PacketHandler.INSTANCE.sendToServer(new PacketPublicDownloadRequest(var3.id));
               this.statusMessage = "§eЗавантаження схеми " + var3.name + "...";
            }
            break;
         case 4:
            if (this.canDeleteSelected()) {
               if (!this.confirmDelete) {
                  this.confirmDelete = true;
                  this.updateButtons();
               } else {
                  ClientPublicCache.PublicItem var2 = this.filtered.get(this.selectedIndex);
                  PacketHandler.INSTANCE.sendToServer(new PacketPublicDelete(var2.id));
                  this.confirmDelete = false;
                  this.updateButtons();
               }
            }
            break;
         case 5:
            this.parentScreen.refreshFiles();
            this.field_146297_k.func_147108_a(this.parentScreen);
            break;
         case 6:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.filtered.size()) {
               this.field_146297_k.func_147108_a(new GuiSharedProject(this, this.filtered.get(this.selectedIndex).id));
            }
            break;
         case 7:
            PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest(4, "", 0, ""));
            this.statusMessage = "Квоти бібліотеки — у чаті";
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1 && this.categoryDropdownOpen) {
         this.categoryDropdownOpen = false;
         this.btnCategory.field_146126_j = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
      } else if (this.tfSearch.func_146206_l()) {
         this.tfSearch.func_146201_a(var1, var2);
         String var3 = this.tfSearch.func_146179_b();
         if (!var3.equals(this.lastQuery)) {
            this.lastQuery = var3;
            this.rebuildFiltered();
         }
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (this.categoryDropdownOpen && var3 == 0) {
         int var4 = this.btnCategory.field_146128_h;
         int var5 = this.btnCategory.field_146129_i + this.btnCategory.field_146121_g + 2;
         int var6 = this.btnCategory.field_146120_f;
         byte var7 = 15;
         int var8 = this.filterCategories.size() * var7 + 6;
         if (var1 >= var4 && var1 <= var4 + var6 && var2 >= var5 && var2 <= var5 + var8) {
            int var9 = (var2 - var5 - 3) / var7;
            if (var9 >= 0 && var9 < this.filterCategories.size()) {
               this.categoryFilterIndex = var9;
               this.categoryDropdownOpen = false;
               this.btnCategory.field_146126_j = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
               this.confirmDelete = false;
               this.rebuildFiltered();
            }

            return;
         }

         if (var1 < this.btnCategory.field_146128_h
            || var1 > this.btnCategory.field_146128_h + this.btnCategory.field_146120_f
            || var2 < this.btnCategory.field_146129_i
            || var2 > this.btnCategory.field_146129_i + this.btnCategory.field_146121_g) {
            this.categoryDropdownOpen = false;
            this.btnCategory.field_146126_j = "Категорія: " + this.filterCategories.get(this.categoryFilterIndex) + " ▼";
         }
      }

      super.func_73864_a(var1, var2, var3);
      this.tfSearch.func_146192_a(var1, var2, var3);
      if (var3 == 0 && var2 >= this.listY - 14 && var2 <= this.listY - 1) {
         if (var1 >= this.listX + 4 && var1 <= this.listX + this.listW * 4 / 10) {
            if (this.sortMode == GuiPublicSchematics.SortMode.NAME) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiPublicSchematics.SortMode.NAME;
               this.sortAsc = true;
            }

            this.rebuildFiltered();
            return;
         }

         if (var1 >= this.listX + this.listW * 6 / 10 && var1 <= this.listX + this.listW * 8 / 10) {
            if (this.sortMode == GuiPublicSchematics.SortMode.AUTHOR) {
               this.sortAsc = !this.sortAsc;
            } else {
               this.sortMode = GuiPublicSchematics.SortMode.AUTHOR;
               this.sortAsc = true;
            }

            this.rebuildFiltered();
            return;
         }

         if (var1 >= this.listX + this.listW * 8 / 10 && var1 <= this.listX + this.listW) {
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

      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var10 = (var2 - this.listY - 4) / 20;
         int var11 = this.scrollOffset + var10;
         if (var11 >= 0 && var11 < this.filtered.size()) {
            this.selectedIndex = var11;
            this.selectedId = this.filtered.get(var11).id;
            this.confirmDelete = false;
            this.updateButtons();
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.filtered.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   private String formatColor(String var1) {
      String var2 = var1.toLowerCase();
      if (var2.endsWith(".schematic")) {
         return "§a";
      } else if (var2.endsWith(".litematic")) {
         return "§b";
      } else if (var2.endsWith(".schem")) {
         return "§d";
      } else if (var2.endsWith(".bp")) {
         return "§6";
      } else {
         return var2.endsWith(".nbt") ? "§e" : "§9";
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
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
         if (this.field_146297_k.field_71439_g != null) {
            this.field_146297_k
               .field_71439_g
               .func_145747_a(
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
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else {
         DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
         this.func_73732_a(
            this.field_146289_q,
            "§lСпільна бібліотека / Версії" + (ClientPublicCache.isAdmin ? " §c[Адмін]" : ""),
            this.panelX + (this.panelW - 52) / 2,
            this.panelY + 10,
            -1906448
         );
         this.func_73732_a(this.field_146289_q, "§7Пошук за назвою або ніком автора:", this.panelX + 126, this.panelY + 25, -7035976);
         this.tfSearch.func_146194_f();
         String var4 = this.sortMode == GuiPublicSchematics.SortMode.NAME ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         String var5 = this.sortMode == GuiPublicSchematics.SortMode.AUTHOR ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         String var6 = this.sortMode == GuiPublicSchematics.SortMode.DATE ? (this.sortAsc ? " §d▲" : " §d▼") : "";
         this.field_146289_q.func_78276_b("§7Назва схеми" + var4, this.listX + 8, this.listY - 12, -7035976);
         this.field_146289_q.func_78276_b("§7Доступ", this.listX + this.listW * 4 / 10, this.listY - 12, -7035976);
         this.field_146289_q.func_78276_b("§7Автор" + var5, this.listX + this.listW * 6 / 10, this.listY - 12, -7035976);
         String var7 = "§7Дата" + var6;
         this.field_146289_q.func_78276_b(var7, this.listX + this.listW - this.field_146289_q.func_78256_a(var7) - 8, this.listY - 12, -7035976);
         Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
         Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
         Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
         ClientPublicCache.PublicItem var8 = null;
         if (this.filtered.isEmpty()) {
            this.func_73732_a(
               this.field_146289_q, "Публічних схем за цим фільтром не знайдено", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976
            );
         } else {
            for (int var9 = 0; var9 < this.visibleRows; var9++) {
               int var10 = this.scrollOffset + var9;
               if (var10 >= this.filtered.size()) {
                  break;
               }

               ClientPublicCache.PublicItem var11 = this.filtered.get(var10);
               int var12 = this.listY + 4 + var9 * 20;
               boolean var13 = !this.categoryDropdownOpen
                  && var1 >= this.listX
                  && var1 <= this.listX + this.listW
                  && var2 >= var12 - 1
                  && var2 <= var12 + 20 - 3;
               if (var13) {
                  var8 = var11;
               }

               if (var10 == this.selectedIndex) {
                  Gui.func_73734_a(this.listX + 2, var12 - 1, this.listX + this.listW - 2, var12 + 20 - 3, -1435686695);
               } else if (var13) {
                  Gui.func_73734_a(this.listX + 2, var12 - 1, this.listX + this.listW - 2, var12 + 20 - 3, 1144730455);
               }

               String var14 = " v" + var11.revision + (var11.head ? "*" : "");
               String var15 = this.field_146289_q.func_78269_a(var11.name, Math.max(8, this.listW * 4 / 10 - 14 - this.field_146289_q.func_78256_a(var14)))
                  + var14;
               this.field_146289_q.func_78276_b(this.formatColor(var11.name) + var15, this.listX + 8, var12 + 4, -1906448);
               String var16 = this.field_146289_q.func_78269_a(PublicSchematicManager.visibilityName(var11.visibility), Math.max(5, this.listW / 5 - 6));
               this.field_146289_q.func_78276_b("§7" + var16, this.listX + this.listW * 4 / 10, var12 + 4, -7035976);
               this.field_146289_q
                  .func_78276_b(
                     "§d" + this.field_146289_q.func_78269_a(var11.authorName, Math.max(8, this.listW / 5 - 8)),
                     this.listX + this.listW * 6 / 10,
                     var12 + 4,
                     -1906448
                  );
               String var17 = new SimpleDateFormat(this.listW < 480 ? "dd.MM.yy" : "dd.MM.yy HH:mm").format(new Date(var11.publishedAt));
               int var18 = this.field_146289_q.func_78256_a(var17);
               this.field_146289_q.func_78276_b("§7" + var17, this.listX + this.listW - var18 - 8, var12 + 4, -7035976);
            }
         }

         if (ClientPublicCache.lastDownloadError != null) {
            this.statusMessage = ClientPublicCache.lastDownloadError;
         }

         if (this.statusMessage != null) {
            this.func_73732_a(this.field_146289_q, this.statusMessage, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -1906448);
         }

         super.func_73863_a(var1, var2, var3);
         if (this.categoryDropdownOpen) {
            int var19 = this.btnCategory.field_146128_h;
            int var21 = this.btnCategory.field_146129_i + this.btnCategory.field_146121_g + 2;
            int var22 = this.btnCategory.field_146120_f;
            byte var23 = 15;
            int var24 = this.filterCategories.size() * var23 + 6;
            DarkPurpleStyle.drawOrnatePanel(var19, var21, var22, var24, -183234526, DarkPurpleStyle.BORDER_PURPLE);

            for (int var25 = 0; var25 < this.filterCategories.size(); var25++) {
               int var26 = var21 + 3 + var25 * var23;
               boolean var27 = var1 >= var19 + 2 && var1 <= var19 + var22 - 2 && var2 >= var26 && var2 < var26 + var23;
               if (var25 == this.categoryFilterIndex) {
                  Gui.func_73734_a(var19 + 3, var26, var19 + var22 - 3, var26 + var23, -1435686695);
               } else if (var27) {
                  Gui.func_73734_a(var19 + 3, var26, var19 + var22 - 3, var26 + var23, 1715155799);
               }

               this.field_146289_q.func_78276_b(this.filterCategories.get(var25), var19 + 8, var26 + 3, -1906448);
            }
         }

         if (var8 == null) {
            this.hoveredId = null;
         } else if (!var8.id.equals(this.hoveredId)) {
            this.hoveredId = var8.id;
            this.hoverSince = System.currentTimeMillis();
         }

         if (var8 != null && !this.categoryDropdownOpen && System.currentTimeMillis() - this.hoverSince > 400L) {
            GuiMultiFormatLoad.PreviewData var20 = this.getOrRequestPublicPreview(var8);
            GuiMultiFormatLoad.renderPreviewPopup(var20, this, var1, var2, this.cachedScaleFactor);
         }
      }
   }

   private GuiMultiFormatLoad.PreviewData getOrRequestPublicPreview(final ClientPublicCache.PublicItem var1) {
      GuiMultiFormatLoad.PreviewData var2 = this.PUBLIC_PREVIEW_CACHE.get(var1.id);
      if (var2 != null) {
         return var2;
      } else {
         final byte[] var3 = ClientPublicCache.takePreviewBytes(var1.id);
         if (var3 != null) {
            GuiMultiFormatLoad.PREVIEW_EXECUTOR
               .submit(
                  new Runnable() {
                     @Override
                     public void run() {
                        try {
                           GuiMultiFormatLoad.PreviewData var1x = GuiMultiFormatLoad.buildPreviewDataFromBytes(var1.name, var3);
                           GuiPublicSchematics.this.PUBLIC_PREVIEW_CACHE.put(var1.id, var1x);
                        } catch (Throwable var5) {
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
            long var4 = System.currentTimeMillis();
            Long var6 = this.PUBLIC_PREVIEW_INFLIGHT.get(var1.id);
            if (var4 - this.lastPreviewRequest > 900L && (var6 == null || var4 - var6 > 12000L)) {
               this.lastPreviewRequest = var4;
               this.PUBLIC_PREVIEW_INFLIGHT.put(var1.id, var4);
               PacketHandler.INSTANCE.sendToServer(new PacketPublicDownloadRequest(var1.id, true));
            }

            return GuiMultiFormatLoad.LOADING_SENTINEL;
         }
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   private static enum SortMode {
      NAME,
      AUTHOR,
      DATE;
   }
}
