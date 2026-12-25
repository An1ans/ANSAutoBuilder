package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   public GuiSmartPalette(GuiScreen guiScreen, StudioDocument studioDocument) {
      this.parent = guiScreen;
      this.doc = studioDocument;
      this.counts = studioDocument.materialCounts(false);
      if (scanner == null && !scanned) {
         scanner = GameData.getBlockRegistry().iterator();
      }
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      String text = this.search == null ? "" : this.search.getText();
      this.search = new GuiTextField(this.fontRendererObj, 10, 10, this.width - 20, 18);
      this.search.setText(text);
      this.search.setMaxStringLength(90);
      int index = (this.width - 20) / 4;
      this.add(1, 10, 33, index - 2, this.onlyFavorites ? "★ Обране" : "Усі", this.onlyFavorites);
      this.add(2, 10 + index, 33, index - 2, this.usedOnly ? "Є у схемі" : "Усі блоки", this.usedOnly);
      this.add(3, 10 + index * 2, 33, index - 2, this.nearest ? "Схожі кольори" : "Пошук", this.nearest);
      this.add(4, 10 + index * 3, 33, index - 2, this.selectionOnly ? "Область" : "Уся схема", false);
      this.cols = Math.max(1, (this.width - 20) / 24);
      this.gridRows = Math.max(1, (this.height - 142) / 24);
      this.add(5, 10, this.height - 61, 32, "<", false);
      this.add(6, 44, this.height - 61, 32, ">", false);
      this.add(7, this.width - 76, this.height - 61, 66, "Готово", true);
      this.add(8, 10, this.height - 25, index - 2, "★", false);
      this.add(9, 10 + index, this.height - 25, index - 2, "Джерело", false);
      this.add(10, 10 + index * 2, this.height - 25, index - 2, "Замінити", false);
      this.add(11, 10 + index * 3, this.height - 25, index - 2, "Заповнити", false);
      this.filter();
   }

   private void add(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(index, index2, index3, index4, 18, this.fontRendererObj.trimStringToWidth(text, index4 - 6), UiTheme.ACCENT_CYAN);
      if (flag) {
         if (index >= 7) flatButton.kind = 3;
         else flatButton.active = true;
      }

      this.buttonList.add(flatButton);
   }

   private static void addRow(BlockEntry blockEntry, ItemStack itemStack, Set<Integer> set) {
      if (registry.size() < 60000 && !set.contains(blockEntry.meta)) {
         set.add(blockEntry.meta);

         String text;
         try {
            text = itemStack.getDisplayName();
         } catch (Throwable throwable) {
            text = blockEntry.getSpec();
         }

         registry.add(new GuiSmartPalette.Row(blockEntry, itemStack.copy(), text));
      }
   }

   private static void scanBatch() {
      if (!scanned && scanner != null) {
         long time = System.nanoTime() + 10000000L;

         for (int index = 0; index < 32 && scanner.hasNext() && registry.size() < 60000 && (index == 0 || System.nanoTime() < time); index++) {
            Object next2 = scanner.next();
            if (next2 instanceof Block && next2 != Blocks.air) {
               Block block2 = (Block)next2;

               try {
                  Item itemFromBlock = Item.getItemFromBlock(block2);
                  if (itemFromBlock != null) {
                     HashSet hashSet = new HashSet();
                     ArrayList<ItemStack> arrayList = new ArrayList<>();

                     try {
                        block2.getSubBlocks(itemFromBlock, CreativeTabs.tabAllSearch, arrayList);
                     } catch (Throwable throwable2) {
                     }

                     if (arrayList.isEmpty()) {
                        try {
                           itemFromBlock.getSubItems(itemFromBlock, CreativeTabs.tabAllSearch, arrayList);
                        } catch (Throwable throwable) {
                        }
                     }

                     if (arrayList.isEmpty()) {
                        arrayList.add(new ItemStack(itemFromBlock, 1, 0));
                     }

                     for (ItemStack itemStack : arrayList) {
                        if (itemStack != null && itemStack.getItem() == itemFromBlock) {
                           int metadata = itemFromBlock.getMetadata(itemStack.getItemDamage());
                           if (metadata >= 0 && metadata <= 15 && itemStack.getItemDamage() <= 15 && !itemStack.hasTagCompound()) {
                              addRow(new BlockEntry(block2, metadata), itemStack, hashSet);
                           } else {
                              unsupported++;
                           }
                        }
                     }
                  }
               } catch (Throwable throwable3) {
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
      String text = null;
      if (var1.startsWith("@")) {
         int indexOf2 = var1.indexOf(32);
         text = indexOf2 < 0 ? var1.substring(1) : var1.substring(1, indexOf2);
         var1 = indexOf2 < 0 ? "" : var1.substring(indexOf2 + 1).trim();
      }

      for (GuiSmartPalette.Row row2 : registry) {
         if ((!this.onlyFavorites || favorites.contains(row2.entry.getSpec()))
            && (!this.usedOnly || this.counts.containsKey(row2.entry))
            && (text == null || row2.entry.getModId().toLowerCase(Locale.ROOT).contains(text))
            && (var1.isEmpty() || row2.query.contains(var1))) {
            this.rows.add(row2);
         }
      }

      HashSet hashSet = new HashSet();
      if (this.usedOnly) {
         for (GuiSmartPalette.Row row3 : this.rows) {
            hashSet.add(row3.entry);
         }
      }

      if (this.usedOnly) {
         for (BlockEntry blockEntry : this.counts.keySet()) {
            if ((!this.onlyFavorites || favorites.contains(blockEntry.getSpec()))
               && (text == null || blockEntry.getModId().toLowerCase(Locale.ROOT).contains(text))
               && !hashSet.contains(blockEntry)) {
               try {
                  ItemStack itemStack = blockEntry.toItemStack();
                  if (itemStack != null) {
                     GuiSmartPalette.Row row4 = new GuiSmartPalette.Row(blockEntry, itemStack, itemStack.getDisplayName());
                     if (var1.isEmpty() || row4.query.contains(var1)) {
                        this.rows.add(row4);
                     }
                  }
               } catch (Throwable throwable) {
               }
            }
         }
      }

      if (this.nearest && this.selected != null) {
         int colorRGB = this.selected.entry.getColorRGB();
         final IdentityHashMap var15 = new IdentityHashMap();

         for (GuiSmartPalette.Row row5 : this.rows) {
            var15.put(row5, distance(colorRGB, row5.entry.getColorRGB()));
         }

         Collections.sort(this.rows, new Comparator<GuiSmartPalette.Row>() {
            public int compare(GuiSmartPalette.Row var1, GuiSmartPalette.Row row) {
               return Integer.compare((Integer)var15.get(var1), (Integer)var15.get(row));
            }
         });
      }

      this.page = Math.min(this.page, this.maxPage());
   }

   private static int distance(int index, int index2) {
      int index3 = (index >> 16 & 0xFF) - (index2 >> 16 & 0xFF);
      int index4 = (index >> 8 & 0xFF) - (index2 >> 8 & 0xFF);
      int index5 = (index & 0xFF) - (index2 & 0xFF);
      return index3 * index3 * 2 + index4 * index4 * 3 + index5 * index5;
   }

   private void favorite() {
      if (this.selected != null) {
         String spec = this.selected.entry.getSpec();
         if (!favorites.remove(spec)) {
            favorites.add(spec);
         }

         this.filter();
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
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
            } else if (guiButton.id == 10 && this.source == null) {
               this.status = "Виберіть джерело кнопкою «Джерело»";
               return;
            } else {
               try {
                  int paletteReplace2 = this.doc
                     .paletteReplace(guiButton.id == 10 ? this.source.entry : null, this.selected.entry, this.selectionOnly || guiButton.id == 11);
                  this.status = "Змінено блоків: " + paletteReplace2;
                  this.counts = this.doc.materialCounts(false);
                  this.filter();
               } catch (IllegalArgumentException illegalArgumentException) {
                  this.status = illegalArgumentException.getMessage();
               }
            }
      }
   }

   public void updateScreen() {
      this.search.updateCursorCounter();
      int size2 = registry.size();
      boolean scanned2 = scanned;
      scanBatch();
      if (size2 != registry.size() && ++this.ticks % 6 == 0 || !scanned2 && scanned) {
         this.filter();
      }
   }

   private void icon(GuiSmartPalette.Row row, int index, int index2) {
      GL11.glPushAttrib(1048575);

      try {
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glEnable(2929);
         renderer.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), row.icon, index, index2);
      } catch (Throwable throwable) {
         drawRect(index, index2, index + 16, index2 + 16, 0xFF000000 | row.entry.getColorRGB());
      } finally {
         RenderHelper.disableStandardItemLighting();
         GL11.glPopAttrib();
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      DarkPurpleStyle.field(this.search);
      GuiSmartPalette.Row row = null;

      for (int index3 = 0; index3 < this.capacity() && this.page * this.capacity() + index3 < this.rows.size(); index3++) {
         GuiSmartPalette.Row get2 = this.rows.get(this.page * this.capacity() + index3);
         int index4 = 10 + index3 % this.cols * 24;
         int index5 = 55 + index3 / this.cols * 24;
         boolean flag = index >= index4 && index < index4 + 23 && index2 >= index5 && index2 < index5 + 23;
         UiTheme.drawPanel(
            index4, index5, 23, 23, UiTheme.BG_CARD, this.selected != null && get2.entry.equals(this.selected.entry) ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE
         );
         this.icon(get2, index4 + 3, index5 + 3);
         if (favorites.contains(get2.entry.getSpec())) {
            drawRect(index4 + 18, index5 + 1, index4 + 22, index5 + 5, UiTheme.ACCENT_AMBER);
         }

         if (flag) {
            row = get2;
         }
      }

      String text = scanned ? (registry.size() >= 60000 ? "ліміт каталогу" : "готово") : "сканування…";
      this.drawString(
         this.fontRendererObj,
         this.fontRendererObj.trimStringToWidth(this.page + 1 + "/" + (this.maxPage() + 1) + " • " + this.rows.size() + " • " + text, this.width - 160),
         80,
         this.height - 55,
         UiTheme.TEXT_MUTED
      );
      GuiSmartPalette.Row row2 = row == null ? this.selected : row;
      if (row2 != null) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj
               .trimStringToWidth(
                  row2.name + " " + row2.entry.getSpec() + " | " + (this.counts.containsKey(row2.entry) ? this.counts.get(row2.entry) : 0) + " шт.",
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
      super.drawScreen(index, index2, scale);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (this.mc.currentScreen == this) {
         this.search.mouseClicked(index, index2, index3);
         if (index >= 10 && index < 10 + this.cols * 24 && index2 >= 55 && index2 < 55 + this.gridRows * 24) {
            int index4 = this.page * this.capacity() + (index2 - 55) / 24 * this.cols + (index - 10) / 24;
            if (index4 < this.rows.size()) {
               this.selected = this.rows.get(index4);
               if (index3 == 1) {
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

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.search.textboxKeyTyped(ch, index)) {
         this.page = 0;
         this.filter();
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         this.page = Math.max(0, Math.min(this.maxPage(), this.page + (eventDWheel < 0 ? 1 : -1)));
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

      Row(BlockEntry blockEntry, ItemStack itemStack, String text) {
         this.entry = blockEntry;
         this.icon = itemStack;
         this.name = text;
         this.query = (this.name + " " + blockEntry.getSpec()).toLowerCase(Locale.ROOT);
      }
   }
}
