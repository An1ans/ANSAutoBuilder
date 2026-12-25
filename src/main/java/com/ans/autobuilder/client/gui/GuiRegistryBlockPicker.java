package com.ans.autobuilder.client.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.Bookmarks;
import com.ans.aistudio.core.BuildingBlocks;
import com.ans.aistudio.gui.UiTheme;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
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

/** The one window for choosing a block: a grid, a list of mods, stars for both. */
@SideOnly(Side.CLIENT)
public class GuiRegistryBlockPicker extends GuiScreen {
   private static final RenderItem ITEMS = new RenderItem();
   private static final int CELL = 24, ROW = 14;
   private static final int CANCEL = 2, PAGE_UP = 3, PAGE_DOWN = 4, MODS_UP = 5, MODS_DOWN = 6, KIND = 7;
   private static final String ALL_MODS = "", STARRED = "*";
   private static List<PickResult> catalog;
   /** Kept for the whole game, so the next choice starts where the last one ended. */
   private static boolean everything;
   private static String mod = ALL_MODS;

   private final GuiScreen parentScreen;
   private final String title;
   private final FilterMode filterMode;
   private final Callback callback;
   /** False when the caller can keep only a block and its metadata, so GregTech machines are of no use. */
   private boolean machines = true;
   private String searchText;
   private String modText = "";
   private GuiTextField search, modSearch;
   private final List<PickResult> shown = new ArrayList<>();
   private final List<String> mods = new ArrayList<>();
   private int x, y, w, h, columns, rows, listX, listW, listRows, top, scroll, modScroll;
   private int held, heldTicks;

   public GuiRegistryBlockPicker(GuiScreen parent, String title, FilterMode mode, String search, Callback callback) {
      this.parentScreen = parent;
      this.title = title;
      this.filterMode = mode != null ? mode : FilterMode.ALL;
      this.searchText = search != null ? search : "";
      this.callback = callback;
   }

   /** For places that store a plain block with metadata: the studio, the material list. */
   public static GuiRegistryBlockPicker plain(GuiScreen parent, String title, Consumer<BlockEntry> picked) {
      GuiRegistryBlockPicker screen = new GuiRegistryBlockPicker(parent, title, FilterMode.ALL, "", r -> picked.accept(new BlockEntry(r.block, r.meta)));
      screen.machines = false;
      return screen;
   }

   private static List<PickResult> catalog() {
      if (catalog != null) return catalog;
      List<PickResult> list = new ArrayList<>(4096);
      for (Object value : Block.blockRegistry) {
         Block block = (Block)value;
         Item item = block == Blocks.air ? null : Item.getItemFromBlock(block);
         if (item == null) continue;
         String modId = "minecraft", id = "";
         try {
            UniqueIdentifier unique = GameRegistry.findUniqueIdentifierFor(block);
            if (unique != null) {
               modId = unique.modId;
               id = unique.name;
            }
         } catch (RuntimeException e) {
            // Keeps the vanilla name.
         }
         boolean machine = "gregtech".equalsIgnoreCase(modId) && "gt.blockmachines".equalsIgnoreCase(id);
         List<ItemStack> variants = new ArrayList<>();
         for (CreativeTabs tab : new CreativeTabs[]{null, CreativeTabs.tabAllSearch}) {
            try {
               if (variants.isEmpty()) item.getSubItems(item, tab, variants);
            } catch (RuntimeException | LinkageError e) {
               // Some mods accept only their own tab.
            }
         }
         if (variants.isEmpty()) variants.add(new ItemStack(item, 1, 0));
         Set<Integer> seen = new HashSet<>();
         for (ItemStack stack : variants) {
            try {
               if (stack == null || stack.getItem() != item) continue;
               int damage = stack.getItemDamage(), meta = machine ? 0 : item.getMetadata(damage);
               String name = stack.getDisplayName();
               if (meta < 0 || meta > 15 || name == null || name.isEmpty() || name.startsWith("tile.null") || !seen.add(machine ? damage : meta)) continue;
               list.add(new PickResult(block, meta, machine ? damage : -1, name, stack.getUnlocalizedName() + " " + id, modId, stack));
            } catch (RuntimeException | LinkageError e) {
               // One broken block must not hide the rest.
            }
         }
      }
      return catalog = list;
   }

   /** Building blocks whose name, id or mod contains every word. */
   public static List<BlockEntry> find(String text) {
      GuiRegistryBlockPicker all = plain(null, "", null);
      all.searchText = text;
      List<BlockEntry> found = new ArrayList<>();
      for (PickResult r : catalog()) if (all.fits(r) && all.matches(r)) found.add(new BlockEntry(r.block, r.meta));
      return found;
   }

   private static String modName(String id) {
      ModContainer container = Loader.instance().getIndexedModList().get(id);
      return id.equals("minecraft") ? "Minecraft" : container == null || container.getName() == null || container.getName().isEmpty() ? id : container.getName();
   }

   private boolean fits(PickResult r) {
      if (filterMode == FilterMode.CABLES_AND_PIPES) return r.search.matches("(?s).*(cable|wire|pipe|conduit|кабел|провід|провод|труб).*");
      return (machines || r.gtMid < 0) && (everything || r.building || Bookmarks.get().blocks.contains(r.key));
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      buttonList.clear();
      w = Math.min(560, width - 10);
      h = Math.min(330, height - 8);
      x = (width - w) / 2;
      y = (height - h) / 2;
      listW = Math.max(104, Math.min(150, w / 4));
      listX = x + w - listW - 9;
      top = y + 40;
      columns = Math.max(1, (listX - x - 22) / CELL);
      rows = Math.max(1, (h - 70) / CELL);
      listRows = Math.max(1, (h - 70) / ROW);
      boolean typingMod = modSearch != null && modSearch.isFocused();
      search = field(x + 9, listX - x - 18, searchText, !typingMod);
      modSearch = field(listX, listW, modText, typingMod);
      int bottom = y + h - 25;
      button(PAGE_UP, x + 9, bottom, 24, "<", "Попередня сторінка. Можна тримати");
      button(PAGE_DOWN, x + 35, bottom, 24, ">", "Наступна сторінка. Можна тримати");
      if (filterMode == FilterMode.ALL) {
         UiTheme.FlatButton kind = button(KIND, x + 63, bottom, 112, everything ? "Показано все" : "Лише будівельні", everything ? "Сховати техніку, рослини й руди" : "Показати також техніку, рослини й руди");
         kind.active = !everything;
      }
      button(MODS_UP, listX, bottom, 20, "▲", "Моди вище. Можна тримати");
      button(MODS_DOWN, listX + 22, bottom, 20, "▼", "Моди нижче. Можна тримати");
      button(CANCEL, listX + 46, bottom, listW - 46, "Назад", "");
      fillMods();
      fill();
   }

   private GuiTextField field(int left, int size, String text, boolean focused) {
      GuiTextField field = new GuiTextField(fontRendererObj, left, y + 21, size, 15);
      field.setMaxStringLength(64);
      field.setText(text);
      field.setFocused(focused);
      return field;
   }

   private UiTheme.FlatButton button(int id, int left, int bottom, int size, String text, String hint) {
      UiTheme.FlatButton button = new UiTheme.FlatButton(id, left, bottom, size, 18, text, id == CANCEL ? UiTheme.ACCENT_RED : UiTheme.ACCENT_CYAN);
      button.hint = hint;
      buttonList.add(button);
      return button;
   }

   private void fillMods() {
      Set<String> ids = new LinkedHashSet<>();
      for (PickResult r : catalog()) if (fits(r)) ids.add(r.modId);
      List<String> sorted = new ArrayList<>(ids);
      Set<String> stars = Bookmarks.get().mods;
      sorted.sort(Comparator.comparing((String id) -> !stars.contains(id)).thenComparing(id -> modName(id).toLowerCase(Locale.ROOT)));
      mods.clear();
      String text = modText.trim().toLowerCase(Locale.ROOT);
      if (text.isEmpty()) {
         mods.add(STARRED);
         mods.add(ALL_MODS);
      }
      for (String id : sorted) if (text.isEmpty() || (id + " " + modName(id)).toLowerCase(Locale.ROOT).contains(text)) mods.add(id);
      if (!mod.equals(ALL_MODS) && !mod.equals(STARRED) && !ids.contains(mod)) mod = ALL_MODS;
      moveMods(0);
   }

   private boolean matches(PickResult r) {
      for (String word : searchText.trim().toLowerCase(Locale.ROOT).split("\\s+")) {
         if (word.startsWith("@") ? !(r.modId + " " + modName(r.modId)).toLowerCase(Locale.ROOT).contains(word.substring(1)) : !r.search.contains(word)) return false;
      }
      return true;
   }

   private void fill() {
      shown.clear();
      Set<String> stars = Bookmarks.get().blocks;
      List<PickResult> rest = new ArrayList<>();
      for (PickResult r : catalog()) {
         if (!fits(r) || !mod.equals(ALL_MODS) && (mod.equals(STARRED) ? !stars.contains(r.key) : !r.modId.equals(mod))) continue;
         if (matches(r)) (stars.contains(r.key) ? shown : rest).add(r);
      }
      shown.addAll(rest);
      move(0);
   }

   private void move(int by) {
      int lines = (shown.size() + columns - 1) / columns;
      scroll = Math.max(0, Math.min(Math.max(0, lines - rows), scroll + by));
   }

   private void moveMods(int by) {
      modScroll = Math.max(0, Math.min(Math.max(0, mods.size() - listRows), modScroll + by));
   }

   private void step(int id) {
      if (id == PAGE_UP || id == PAGE_DOWN) move(id == PAGE_UP ? -rows : rows);
      else moveMods(id == MODS_UP ? -3 : 3);
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (button.id == CANCEL) mc.displayGuiScreen(parentScreen);
      else if (button.id == KIND) {
         everything = !everything;
         initGui();
      } else {
         held = button.id;
         heldTicks = 0;
         step(held);
      }
   }

   @Override
   protected void mouseMovedOrUp(int mx, int my, int button) {
      super.mouseMovedOrUp(mx, my, button);
      if (button == 0) held = 0;
   }

   @Override
   public void updateScreen() {
      search.updateCursorCounter();
      modSearch.updateCursorCounter();
      if (held != 0 && ++heldTicks > 7 && heldTicks % 3 == 0) step(held);
   }

   private int cellAt(int mx, int my) {
      int column = mx - x - 9, line = my - top;
      if (column < 0 || line < 0 || column >= columns * CELL || line >= rows * CELL) return -1;
      int index = (scroll + line / CELL) * columns + column / CELL;
      return index < shown.size() ? index : -1;
   }

   private int modAt(int mx, int my) {
      int line = my - top;
      if (mx < listX || mx >= listX + listW || line < 0 || line >= listRows * ROW) return -1;
      int index = modScroll + line / ROW;
      return index < mods.size() ? index : -1;
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      super.mouseClicked(mx, my, button);
      if (mc.currentScreen != this) return;
      search.mouseClicked(mx, my, button);
      modSearch.mouseClicked(mx, my, button);
      if (!modSearch.isFocused()) search.setFocused(true);
      Bookmarks stars = Bookmarks.get();
      int line = modAt(mx, my);
      if (line >= 0) {
         String id = mods.get(line);
         boolean star = button == 1 || mx >= listX + listW - 13;
         if (star && !id.equals(ALL_MODS) && !id.equals(STARRED)) {
            stars.toggle(stars.mods, id);
            fillMods();
         } else if (button == 0) {
            mod = id;
            scroll = 0;
            fill();
         }
         return;
      }
      int cell = cellAt(mx, my);
      if (cell < 0) return;
      PickResult picked = shown.get(cell);
      if (button == 1) {
         stars.toggle(stars.blocks, picked.key);
         fill();
      } else if (button == 0) {
         if (callback != null) callback.onPicked(picked);
         mc.displayGuiScreen(parentScreen);
      }
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == 1) mc.displayGuiScreen(parentScreen);
      else if (key == 200 || key == 208) move(key == 200 ? -1 : 1);
      else if (key == 201 || key == 209) move(key == 201 ? -rows : rows);
      else if (key == 15) {
         search.setFocused(modSearch.isFocused());
         modSearch.setFocused(!search.isFocused());
      } else if (search.textboxKeyTyped(c, key)) {
         searchText = search.getText();
         scroll = 0;
         fill();
      } else if (modSearch.textboxKeyTyped(c, key)) {
         modText = modSearch.getText();
         modScroll = 0;
         fillMods();
      }
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scrollAt(Mouse.getEventX() * width / mc.displayWidth, wheel > 0 ? -1 : 1);
   }

   private void scrollAt(int mx, int by) {
      if (mx >= listX - 4) moveMods(by * 2);
      else move(by);
   }

   private void icon(ItemStack stack, int left, int up) {
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      try {
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glEnable(GL11.GL_DEPTH_TEST);
         ITEMS.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, left, up);
      } catch (RuntimeException | LinkageError e) {
         // The cell stays empty.
      } finally {
         RenderHelper.disableStandardItemLighting();
         GL11.glPopAttrib();
      }
   }

   private static void bar(int left, int up, int size, int first, int visible, int total) {
      if (total <= visible) return;
      int thumb = Math.max(10, size * visible / total), at = up + (size - thumb) * first / (total - visible);
      drawRect(left, up, left + 2, up + size, UiTheme.BG_INPUT);
      drawRect(left, at, left + 2, at + thumb, UiTheme.BORDER_PIP);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      DarkPurpleStyle.dim(width, height);
      UiTheme.drawPanel(x, y, w, h, UiTheme.BG_PANEL, UiTheme.BORDER_ACCENT);
      fontRendererObj.drawString(fontRendererObj.trimStringToWidth(title, listX - x - 18), x + 9, y + 9, UiTheme.TEXT_PRIMARY);
      fontRendererObj.drawString("Моди", listX, y + 9, UiTheme.TEXT_MUTED);
      DarkPurpleStyle.field(search);
      DarkPurpleStyle.field(modSearch);
      if (searchText.isEmpty()) fontRendererObj.drawString(fontRendererObj.trimStringToWidth("Пошук: назва або @мод", listX - x - 30), x + 15, y + 25, UiTheme.TEXT_DIM);
      if (modText.isEmpty()) fontRendererObj.drawString("Пошук моду", listX + 6, y + 25, UiTheme.TEXT_DIM);

      Bookmarks stars = Bookmarks.get();
      int over = cellAt(mx, my);
      for (int i = 0; i < rows * columns && scroll * columns + i < shown.size(); i++) {
         PickResult r = shown.get(scroll * columns + i);
         int left = x + 9 + i % columns * CELL, up = top + i / columns * CELL;
         boolean hover = scroll * columns + i == over;
         UiTheme.drawPanel(left, up, CELL - 2, CELL - 2, hover ? DarkPurpleStyle.SELECTED : UiTheme.BG_CARD, hover ? UiTheme.ACCENT_CYAN : UiTheme.BORDER_SUBTLE);
         icon(r.stack, left + 3, up + 3);
         if (stars.blocks.contains(r.key)) UiTheme.star(left + CELL - 10, up + 1, 8, UiTheme.ACCENT_AMBER);
      }
      if (shown.isEmpty()) {
         String none = mod.equals(STARRED) && searchText.isEmpty() ? "Закладок ще немає: ПКМ по блоку" : "Нічого не знайдено";
         DarkPurpleStyle.label(none, x + 9, top + 20, columns * CELL, 20, UiTheme.TEXT_DIM);
      }
      bar(x + 10 + columns * CELL, top, rows * CELL - 2, scroll, rows, (shown.size() + columns - 1) / columns);

      int overMod = modAt(mx, my);
      for (int i = 0; i < listRows && modScroll + i < mods.size(); i++) {
         String id = mods.get(modScroll + i);
         int up = top + i * ROW;
         boolean chosen = id.equals(mod), special = id.equals(ALL_MODS) || id.equals(STARRED);
         if (chosen || modScroll + i == overMod) drawRect(listX, up, listX + listW - 3, up + ROW - 1, chosen ? DarkPurpleStyle.SELECTED : DarkPurpleStyle.ROW);
         String name = id.equals(ALL_MODS) ? "Усі моди" : id.equals(STARRED) ? "Закладки блоків" : modName(id);
         fontRendererObj.drawString(fontRendererObj.trimStringToWidth(name, listW - 20), listX + 4, up + 3, chosen ? UiTheme.ACCENT_AMBER : special ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
         boolean star = id.equals(STARRED) || stars.mods.contains(id);
         if (star || !special && modScroll + i == overMod) UiTheme.star(listX + listW - 14, up + 2, 9, star ? UiTheme.ACCENT_AMBER : UiTheme.TEXT_DIM);
      }
      bar(listX + listW - 2, top, listRows * ROW - 1, modScroll, listRows, mods.size());

      int left = x + (filterMode == FilterMode.ALL ? 181 : 65);
      int count = (shown.size() + columns - 1) / columns, page = rows == 0 ? 1 : (scroll + rows - 1) / rows + 1;
      fontRendererObj.drawString(fontRendererObj.trimStringToWidth(page + "/" + Math.max(1, (count + rows - 1) / rows) + " · " + shown.size(), listX - left - 6), left, y + h - 20, UiTheme.TEXT_MUTED);
      super.drawScreen(mx, my, partial);

      // Drawn last and without depth, or the icons would cover it.
      if (over >= 0) {
         PickResult r = shown.get(over);
         UiTheme.tip(mx, my, width, height, r.displayName, r.key + (r.gtMid >= 0 ? "" : " · " + modName(r.modId)), stars.blocks.contains(r.key) ? "ПКМ: прибрати із закладок" : "ПКМ: у закладки");
      } else if (overMod >= 0 && !mods.get(overMod).equals(ALL_MODS) && !mods.get(overMod).equals(STARRED)) {
         String id = mods.get(overMod);
         UiTheme.tip(mx, my, width, height, modName(id), id, stars.mods.contains(id) ? "ПКМ: прибрати із закладок" : "ПКМ: закріпити вгорі");
      } else {
         for (Object button : buttonList) if (((UiTheme.FlatButton)button).over() && !((UiTheme.FlatButton)button).hint.isEmpty()) UiTheme.tip(mx, my, width, height, ((UiTheme.FlatButton)button).hint);
      }
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   public interface Callback {
      void onPicked(PickResult result);
   }

   public enum FilterMode {
      ALL, CABLES_AND_PIPES
   }

   public static class PickResult {
      public final Block block;
      public final int meta;
      /** GregTech machine number, or -1 for an ordinary block. */
      public final int gtMid;
      public final String displayName;
      public final String modId;
      public final ItemStack stack;
      final String key;
      final String search;
      final boolean building;

      PickResult(Block block, int meta, int gtMid, String name, String unlocalized, String modId, ItemStack stack) {
         this.block = block;
         this.meta = meta;
         this.gtMid = gtMid;
         this.displayName = name;
         this.modId = modId;
         this.stack = stack;
         int variant = gtMid >= 0 ? gtMid : meta;
         this.key = Block.blockRegistry.getNameForObject(block) + (variant == 0 ? "" : ":" + variant);
         this.search = (name + " " + unlocalized + " " + modId + " " + key).toLowerCase(Locale.ROOT);
         this.building = gtMid < 0 && BuildingBlocks.allowed(block, meta, name);
      }
   }
}
