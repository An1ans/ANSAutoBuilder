package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import cpw.mods.fml.common.registry.GameData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public final class GuiSmartPalette extends GuiScreen {
   private static final Set<String> favorites = new LinkedHashSet<>();
   private static final List<GuiSmartPalette.Row> registry = new ArrayList<>();
   private static Iterator<?> scanner;
   private static boolean scanned = false;
   private static int unsupported;
   private static final int MAX_ENTRIES = 60000;
   private static final RenderItem renderer = new RenderItem();
   private final GuiScreen parent;
   private final StudioDocument doc;
   private final List<GuiSmartPalette.Row> rows = new ArrayList<>();
   private Map<BlockEntry, Integer> counts;
   private GuiTextField search;
   private GuiSmartPalette.Row selected;
   private GuiSmartPalette.Row source;
   private boolean onlyFavorites;
   private boolean usedOnly;
   private boolean selectionOnly = true;
   private boolean nearest;
   private int page;
   private int cols;
   private int gridRows;
   private int ticks;
   private String status = "ЛКМ — матеріал; ПКМ — обране";

   public GuiSmartPalette(GuiScreen var1, StudioDocument var2) {
      this.parent = var1;
      this.doc = var2;
      this.counts = var2.materialCounts(false);
      if (scanner == null && !scanned) {
         scanner = GameData.getBlockRegistry().iterator();
      }
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      String var1 = this.search == null ? "" : this.search.getText();
      this.search = new GuiTextField(this.fontRendererObj, 10, 10, this.width - 20, 18);
      this.search.setText(var1);
      this.search.setMaxStringLength(90);
      int var2 = (this.width - 20) / 4;
      this.add(1, 10, 33, var2 - 2, this.onlyFavorites ? "★ Обране" : "Усі", this.onlyFavorites);
      this.add(2, 10 + var2, 33, var2 - 2, this.usedOnly ? "Є у схемі" : "Усі блоки", this.usedOnly);
      this.add(3, 10 + var2 * 2, 33, var2 - 2, this.nearest ? "Схожі кольори" : "Пошук", this.nearest);
      this.add(4, 10 + var2 * 3, 33, var2 - 2, this.selectionOnly ? "Область" : "Уся схема", false);
      this.cols = Math.max(1, (this.width - 20) / 24);
      this.gridRows = Math.max(1, (this.height - 142) / 24);
      this.add(5, 10, this.height - 61, 32, "<", false);
      this.add(6, 44, this.height - 61, 32, ">", false);
      this.add(7, this.width - 76, this.height - 61, 66, "Готово", true);
      this.add(8, 10, this.height - 25, var2 - 2, "★", false);
      this.add(9, 10 + var2, this.height - 25, var2 - 2, "Джерело", false);
      this.add(10, 10 + var2 * 2, this.height - 25, var2 - 2, "Замінити", true);
      this.add(11, 10 + var2 * 3, this.height - 25, var2 - 2, "Заповнити", false);
      this.filter();
   }

   private void add(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(var1, var2, var3, var4, 18, this.fontRendererObj.trimStringToWidth(var5, var4 - 6), UiTheme.ACCENT_CYAN);
      if (var6) {
         var7.kind = 3;
      }

      this.buttonList.add(var7);
   }

   private static void addRow(BlockEntry var0, ItemStack var1, Set<Integer> var2) {
      if (registry.size() < 60000 && !var2.contains(var0.meta)) {
         var2.add(var0.meta);

         String var3;
         try {
            var3 = var1.getDisplayName();
         } catch (Throwable var5) {
            var3 = var0.getSpec();
         }

         registry.add(new GuiSmartPalette.Row(var0, var1.copy(), var3));
      }
   }

   private static void scanBatch() {
      if (!scanned && scanner != null) {
         long var0 = System.nanoTime() + 10000000L;

         for (int var2 = 0; var2 < 32 && scanner.hasNext() && registry.size() < 60000 && (var2 == 0 || System.nanoTime() < var0); var2++) {
            Object var3 = scanner.next();
            if (var3 instanceof Block && var3 != Blocks.air) {
               Block var4 = (Block)var3;

               try {
                  Item var5 = Item.getItemFromBlock(var4);
                  if (var5 != null) {
                     HashSet var6 = new HashSet();
                     ArrayList<ItemStack> var7 = new ArrayList<>();

                     try {
                        var4.getSubBlocks(var5, CreativeTabs.tabAllSearch, var7);
                     } catch (Throwable var12) {
                     }

                     if (var7.isEmpty()) {
                        try {
                           var5.getSubItems(var5, CreativeTabs.tabAllSearch, var7);
                        } catch (Throwable var11) {
                        }
                     }

                     if (var7.isEmpty()) {
                        var7.add(new ItemStack(var5, 1, 0));
                     }

                     for (ItemStack var9 : var7) {
                        if (var9 != null && var9.getItem() == var5) {
                           int var10 = var5.getMetadata(var9.getItemDamage());
                           if (var10 >= 0 && var10 <= 15 && var9.getItemDamage() <= 15 && !var9.hasTagCompound()) {
                              addRow(new BlockEntry(var4, var10), var9, var6);
                           } else {
                              unsupported++;
                           }
                        }
                     }
                  }
               } catch (Throwable var13) {
               }
            }
         }

         if (!scanner.hasNext() || registry.size() >= 60000) {
            scanned = true;
            scanner = null;
         }
      }
   }

   private int capacity() {
      return this.cols * this.gridRows;
   }

   private int maxPage() {
      return Math.max(0, (this.rows.size() - 1) / this.capacity());
   }

   private void filter() {
      this.rows.clear();
      String var1 = this.search == null ? "" : this.search.getText().toLowerCase(Locale.ROOT).trim();
      String var2 = null;
      if (var1.startsWith("@")) {
         int var3 = var1.indexOf(32);
         var2 = var3 < 0 ? var1.substring(1) : var1.substring(1, var3);
         var1 = var3 < 0 ? "" : var1.substring(var3 + 1).trim();
      }

      for (GuiSmartPalette.Row var4 : registry) {
         if ((!this.onlyFavorites || favorites.contains(var4.entry.getSpec()))
            && (!this.usedOnly || this.counts.containsKey(var4.entry))
            && (var2 == null || var4.entry.getModId().toLowerCase(Locale.ROOT).contains(var2))
            && (var1.isEmpty() || var4.query.contains(var1))) {
            this.rows.add(var4);
         }
      }

      HashSet var10 = new HashSet();
      if (this.usedOnly) {
         for (GuiSmartPalette.Row var5 : this.rows) {
            var10.add(var5.entry);
         }
      }

      if (this.usedOnly) {
         for (BlockEntry var14 : this.counts.keySet()) {
            if ((!this.onlyFavorites || favorites.contains(var14.getSpec()))
               && (var2 == null || var14.getModId().toLowerCase(Locale.ROOT).contains(var2))
               && !var10.contains(var14)) {
               try {
                  ItemStack var6 = var14.toItemStack();
                  if (var6 != null) {
                     GuiSmartPalette.Row var7 = new GuiSmartPalette.Row(var14, var6, var6.getDisplayName());
                     if (var1.isEmpty() || var7.query.contains(var1)) {
                        this.rows.add(var7);
                     }
                  }
               } catch (Throwable var8) {
               }
            }
         }
      }

      if (this.nearest && this.selected != null) {
         int var13 = this.selected.entry.getColorRGB();
         final IdentityHashMap var15 = new IdentityHashMap();

         for (GuiSmartPalette.Row var17 : this.rows) {
            var15.put(var17, distance(var13, var17.entry.getColorRGB()));
         }

         Collections.sort(this.rows, new Comparator<GuiSmartPalette.Row>() {
            public int compare(GuiSmartPalette.Row var1, GuiSmartPalette.Row var2x) {
               return Integer.compare((Integer)var15.get(var1), (Integer)var15.get(var2x));
            }
         });
      }

      this.page = Math.min(this.page, this.maxPage());
   }

   private static int distance(int var0, int var1) {
      int var2 = (var0 >> 16 & 0xFF) - (var1 >> 16 & 0xFF);
      int var3 = (var0 >> 8 & 0xFF) - (var1 >> 8 & 0xFF);
      int var4 = (var0 & 0xFF) - (var1 & 0xFF);
      return var2 * var2 * 2 + var3 * var3 * 3 + var4 * var4;
   }

   private void favorite() {
      if (this.selected != null) {
         String var1 = this.selected.entry.getSpec();
         if (!favorites.remove(var1)) {
            favorites.add(var1);
         }

         this.filter();
      }
   }

   protected void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 1:
            this.onlyFavorites = !this.onlyFavorites;
            this.page = 0;
            this.initGui();
            return;
         case 2:
            this.usedOnly = !this.usedOnly;
            this.page = 0;
            this.initGui();
            return;
         case 3:
            if (this.selected == null) {
               this.status = "Виберіть зразок кольору";
               return;
            }

            this.nearest = !this.nearest;
            this.page = 0;
            this.initGui();
            return;
         case 4:
            this.selectionOnly = !this.selectionOnly;
            this.initGui();
            return;
         case 5:
            this.page = Math.max(0, this.page - 1);
            return;
         case 6:
            this.page = Math.min(this.maxPage(), this.page + 1);
            return;
         case 7:
            this.mc.displayGuiScreen(this.parent);
            return;
         case 8:
            this.favorite();
            return;
         case 9:
            if (this.selected != null) {
               this.source = this.selected;
               this.status = "Джерело заміни: " + this.source.name;
            }

            return;
         case 10:
         case 11:
            if (this.selected == null) {
               this.status = "Виберіть матеріал";
               return;
            } else if (var1.id == 10 && this.source == null) {
               this.status = "Виберіть джерело кнопкою «Джерело»";
               return;
            } else {
               try {
                  int var2 = this.doc
                     .paletteReplace(var1.id == 10 ? this.source.entry : null, this.selected.entry, this.selectionOnly || var1.id == 11);
                  this.status = "Змінено блоків: " + var2;
                  this.counts = this.doc.materialCounts(false);
                  this.filter();
               } catch (IllegalArgumentException var3) {
                  this.status = var3.getMessage();
               }
            }
      }
   }

   public void updateScreen() {
      this.search.updateCursorCounter();
      int var1 = registry.size();
      boolean var2 = scanned;
      scanBatch();
      if (var1 != registry.size() && ++this.ticks % 6 == 0 || !var2 && scanned) {
         this.filter();
      }
   }

   private void icon(GuiSmartPalette.Row var1, int var2, int var3) {
      GL11.glPushAttrib(1048575);

      try {
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glEnable(2929);
         renderer.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var1.icon, var2, var3);
      } catch (Throwable var8) {
         drawRect(var2, var3, var2 + 16, var3 + 16, 0xFF000000 | var1.entry.getColorRGB());
      } finally {
         RenderHelper.disableStandardItemLighting();
         GL11.glPopAttrib();
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, UiTheme.BG_BACKDROP);
      this.search.drawTextBox();
      GuiSmartPalette.Row var4 = null;

      for (int var5 = 0; var5 < this.capacity() && this.page * this.capacity() + var5 < this.rows.size(); var5++) {
         GuiSmartPalette.Row var6 = this.rows.get(this.page * this.capacity() + var5);
         int var7 = 10 + var5 % this.cols * 24;
         int var8 = 55 + var5 / this.cols * 24;
         boolean var9 = var1 >= var7 && var1 < var7 + 23 && var2 >= var8 && var2 < var8 + 23;
         UiTheme.drawPanel(
            var7, var8, 23, 23, UiTheme.BG_CARD, this.selected != null && var6.entry.equals(this.selected.entry) ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE
         );
         this.icon(var6, var7 + 3, var8 + 3);
         if (favorites.contains(var6.entry.getSpec())) {
            drawRect(var7 + 18, var8 + 1, var7 + 22, var8 + 5, UiTheme.ACCENT_AMBER);
         }

         if (var9) {
            var4 = var6;
         }
      }

      String var10 = scanned ? (registry.size() >= 60000 ? "ліміт каталогу" : "готово") : "сканування…";
      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.page + 1 + "/" + (this.maxPage() + 1) + " • " + this.rows.size() + " • " + var10, this.width - 160),
         80,
         this.height - 55,
         UiTheme.TEXT_MUTED
      );
      GuiSmartPalette.Row var11 = var4 == null ? this.selected : var4;
      if (var11 != null) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj
               .trimStringToWidth(
                  var11.name + " " + var11.entry.getSpec() + " | " + (this.counts.containsKey(var11.entry) ? this.counts.get(var11.entry) : 0) + " шт.",
                  this.width - 20
               ),
            10,
            this.height - 38,
            UiTheme.TEXT_PRIMARY
         );
      } else {
         this.drawString(
            this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.status, this.width - 20), 10, this.height - 38, UiTheme.TEXT_PRIMARY
         );
      }

      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.status + " | NBT/мета >15: " + unsupported, this.width - 20),
         10,
         this.height - 74,
         UiTheme.TEXT_MUTED
      );
      super.drawScreen(var1, var2, var3);
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.mc.currentScreen == this) {
         this.search.mouseClicked(var1, var2, var3);
         if (var1 >= 10 && var1 < 10 + this.cols * 24 && var2 >= 55 && var2 < 55 + this.gridRows * 24) {
            int var4 = this.page * this.capacity() + (var2 - 55) / 24 * this.cols + (var1 - 10) / 24;
            if (var4 < this.rows.size()) {
               this.selected = this.rows.get(var4);
               if (var3 == 1) {
                  this.favorite();
               }

               if (this.nearest) {
                  this.page = 0;
                  this.filter();
               }
            }
         }
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.search.textboxKeyTyped(var1, var2)) {
         this.page = 0;
         this.filter();
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         this.page = Math.max(0, Math.min(this.maxPage(), this.page + (var1 < 0 ? 1 : -1)));
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static final class Row {
      final BlockEntry entry;
      final String name;
      final String query;
      final ItemStack icon;

      Row(BlockEntry var1, ItemStack var2, String var3) {
         this.entry = var1;
         this.icon = var2;
         this.name = var3;
         this.query = (this.name + " " + var1.getSpec()).toLowerCase(Locale.ROOT);
      }
   }
}
