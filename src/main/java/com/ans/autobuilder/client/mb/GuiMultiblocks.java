package com.ans.autobuilder.client.mb;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.Winter;
import com.ans.autobuilder.client.gui.GuiSchematicEditor;
import com.ans.autobuilder.format.MultiFormatSaver;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** The "GT multiblocks" tab: 3D view on the left half, list and controls on the right half. */
@SideOnly(Side.CLIENT)
public class GuiMultiblocks extends GuiScreen {
   private static final int LIST = 0, BUILD = 1, MATERIALS = 2, SAVE = 3, PICKER = 4;
   private static final int SINGLE = 0, LINE = 1, MIRROR = 2, SHARED = 3;
   private static final String[] MODES = {"Один", "Ряд", "Дзеркало", "Спільні стінки"};
   private static final String[] FILTERS = {"Усі", "Обрані", "Недавні", "Мої шаблони"};
   private static final String[] VOLTAGE = {"ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "UHV", "UEV", "UIV", "UMV", "UXV", "MAX"};
   private static final String[] FACING = {"?", "?", "Північ", "Південь", "Захід", "Схід"};
   private static final RenderItem ITEMS = new RenderItem();

   // Kept while the game runs, so leaving for the editor and coming back loses nothing.
   private static MbModel base;
   private static final List<MbModel> undo = new ArrayList<MbModel>();
   private static final List<MbModel> redo = new ArrayList<MbModel>();
   private static int tier = 1, maxTier = 1, hatchTier = 3, mode = SINGLE, count = 4, filter;
   private static final Map<String, Integer> channels = new LinkedHashMap<String, Integer>();
   private static final List<String> channelNames = new ArrayList<String>();
   private static int channelIndex;
   private static boolean showModules = true, showSlots = true, topHatches;
   private static String search = "", fileName = "multiblock";
   private static MultiFormatSaver.Format format = MultiFormatSaver.Format.SCHEMATIC;
   private static final Map<Integer, Boolean> legacy = new HashMap<Integer, Boolean>();

   private final GuiScreen parent;
   private final MbViewport viewport = new MbViewport();
   private MbModel view;
   private int page = base == null ? LIST : BUILD;
   private int rx, rw, scroll;
   private final List<Runnable> actions = new ArrayList<Runnable>();
   private final List<String> report = new ArrayList<String>();
   private GuiTextField field;
   private long pickedSlot;
   private MbEngine.Category category;
   private String status = "";
   private boolean dirty = true, dragging;
   private MovingObjectPosition aimed;
   private final Set<Long> bad = new HashSet<Long>();
   private boolean hologramArmed, formed;
   /** Section headings of the build page: text and y. Hidden when the screen is too low for them. */
   private final List<Object[]> sections = new ArrayList<Object[]>();
   private int buildBottom;

   public static boolean available() {
      return Loader.isModLoaded("gregtech") && Loader.isModLoaded("structurelib");
   }

   /** Opens the tab, or says why it cannot work. */
   public static void open(GuiScreen parent) {
      net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
      if (available()) {
         mc.displayGuiScreen(new GuiMultiblocks(parent));
      } else if (mc.thePlayer != null) {
         mc.thePlayer.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder] Мультиблоки GT потребують GregTech і StructureLib."));
      }
   }

   private GuiMultiblocks(GuiScreen parent) {
      this.parent = parent;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (aimed == null) {
         aimed = mc.objectMouseOver;
      }
      rx = width / 2 + 2;
      rw = width - rx - 3;
      viewport.setBounds(3, 3, width / 2 - 4, height - 6);
      rebuild();
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      viewport.dispose();
      dirty = true;
   }

   private void button(int x, int y, int w, String text, MbUi.Style style, boolean enabled, Runnable action) {
      GuiButton b = new MbUi.Button(actions.size(), x, y, w, 14, fit(text, w - 4), style);
      b.enabled = enabled;
      buttonList.add(b);
      actions.add(action);
   }

   /** Equal-width buttons across the right half. */
   private void row(int y, Object... textAndAction) {
      int n = textAndAction.length / 2;
      int w = (rw - 2 * (n - 1)) / n;
      for (int i = 0; i < n; i++) {
         button(rx + i * (w + 2), y, w, (String)textAndAction[i * 2], MbUi.Style.NORMAL, textAndAction[i * 2 + 1] != null, (Runnable)textAndAction[i * 2 + 1]);
      }
   }

   private void stepper(int y, int x, int w, String label, Runnable less, Runnable more) {
      button(x, y, 14, "-", MbUi.Style.NORMAL, true, less);
      button(x + 15, y, w - 30, label, MbUi.Style.FIELD, false, null);
      button(x + w - 14, y, 14, "+", MbUi.Style.NORMAL, true, more);
   }

   private void page(int p) {
      hologramArmed = false;
      page = p;
      scroll = 0;
      rebuild();
   }

   private void rebuild() {
      buttonList.clear();
      actions.clear();
      sections.clear();
      field = null;
      String[] tabs = {"Список", "Збірка", "Блоки", "Зберегти"};
      int w = (rw - 18 - 8) / 4;
      for (int i = 0; i < 4; i++) {
         final int p = i;
         button(rx + i * (w + 2), 3, w, tabs[i], page == i ? MbUi.Style.TAB_ON : MbUi.Style.TAB, i == LIST || base != null, new Runnable() {
            public void run() {
               page(p);
            }
         });
      }
      button(rx + rw - 16, 3, 16, "X", MbUi.Style.DANGER, true, new Runnable() {
         public void run() {
            mc.displayGuiScreen(parent);
         }
      });
      if (page == LIST) {
         listButtons();
      } else if (page == BUILD) {
         buildButtons();
      } else if (page == SAVE) {
         saveButtons();
      } else if (page == PICKER) {
         pickerButtons();
      }
   }

   private void listButtons() {
      field = new GuiTextField(fontRendererObj, rx + 4, 23, rw - 8, 10);
      field.setEnableBackgroundDrawing(false);
      field.setMaxStringLength(48);
      field.setText(search);
      field.setFocused(true);
      row(36, "Фільтр: " + FILTERS[filter], new Runnable() {
         public void run() {
            filter = (filter + 1) % FILTERS.length;
            page(LIST);
         }
      });
      row(height - 17, "Скан: дивлюся на контролер", new Runnable() {
         public void run() {
            scanAimed();
         }
      });
   }

   private int section(String name, int y) {
      if (height < 300) return y;
      sections.add(new Object[] {name, y + 2});
      return y + 12;
   }

   private void buildButtons() {
      final int half = (rw - 2) / 2, right = rx + rw - half;
      int y = section("Форма", 21);
      stepper(y, rx, half, "Тір " + tier + "/" + maxTier, step(-1), step(1));
      if (!channelNames.isEmpty()) {
         final String name = channelNames.get(channelIndex % channelNames.size());
         Integer value = channels.get(name);
         button(right, y, 14, "-", MbUi.Style.NORMAL, true, channel(name, -1));
         // With several channels the middle button switches between them.
         button(right + 15, y, half - 30, name + ": " + (value == null ? "авто" : value), MbUi.Style.FIELD, channelNames.size() > 1, new Runnable() {
            public void run() {
               channelIndex = (channelIndex + 1) % channelNames.size();
               rebuild();
            }
         });
         button(right + half - 14, y, 14, "+", MbUi.Style.NORMAL, true, channel(name, 1));
      }
      y += 16;
      int layer = viewport.getLayer();
      stepper(y, rx, half, "Шар: " + (layer < 0 ? "усі" : String.valueOf(layer)), layer(-1), layer(1));
      button(right, y, half, "Поворот: " + FACING[base.facing], MbUi.Style.NORMAL, true, edit(new Runnable() {
         public void run() {
            base = MbLayout.rotate(base, 1);
         }
      }));

      y = section("Модулі", y + 17);
      stepper(y, rx, half, "Люки: " + VOLTAGE[hatchTier], voltage(-1), voltage(1));
      button(right, y, half, topHatches ? "Режим: Топ" : "Режим: Бюджет", MbUi.Style.NORMAL, true, new Runnable() {
         public void run() {
            topHatches = !topHatches;
            rebuild();
         }
      });
      y += 16;
      button(rx, y, rw, "Авто-вставка модулів", MbUi.Style.PRIMARY, true, edit(new Runnable() {
         public void run() {
            report.clear();
            report.addAll(MbEngine.autoFill(base, hatchTier, topHatches));
            showModules = true;
            raiseParts();
         }
      }));
      y += 16;
      row(y, showModules ? "З модулями" : "Без модулів", new Runnable() {
         public void run() {
            showModules = !showModules;
            refresh();
         }
      }, showSlots ? "Слоти видно" : "Слоти сховані", new Runnable() {
         public void run() {
            showSlots = !showSlots;
            refresh();
         }
      }, "Скинути", edit(new Runnable() {
         public void run() {
            MbEngine.clearModules(base);
         }
      }));

      y = section("Копії та перевірка", y + 17);
      boolean counted = mode == LINE || mode == SHARED;
      button(rx, y, half, "Копії: " + MODES[mode], MbUi.Style.NORMAL, true, new Runnable() {
         public void run() {
            mode = (mode + 1) % MODES.length;
            refresh();
         }
      });
      button(right, y, half, counted ? "Кількість: " + count : "Кількість: 1", MbUi.Style.NORMAL, counted, new Runnable() {
         public void run() {
            count = count >= 8 ? 2 : count + 1;
            refresh();
         }
      });
      y += 16;
      row(y, "Скасувати", undo.isEmpty() ? null : new Runnable() {
         public void run() {
            history(undo, redo);
         }
      }, "Повторити", redo.isEmpty() ? null : new Runnable() {
         public void run() {
            history(redo, undo);
         }
      }, "Перевірити", new Runnable() {
         public void run() {
            report.clear();
            List<String> errors = MbEngine.check(showModules ? base : view);
            report.add(errors.isEmpty() ? "§aВалідно: мультиблок збереться" : "§cНе вистачає / помилки:");
            report.addAll(errors);
         }
      });
      buildBottom = y + 14;
   }

   /**
    * A machine that still does not form may want better glass, capacitors or a bigger shape: tries the channel values and
    * sizes, and keeps the first that the controller accepts.
    */
   private void raiseParts() {
      if (MbEngine.check(base).isEmpty()) return;
      long deadline = System.currentTimeMillis() + 8000;
      List<String> names = new ArrayList<String>(channelNames);
      names.add(null); // the main tier
      for (String name : names) {
         for (int value = 2; value <= (name == null ? Math.min(maxTier, 8) : 12) && System.currentTimeMillis() < deadline; value++) {
            Map<String, Integer> tried = new LinkedHashMap<String, Integer>(channels);
            if (name != null) tried.put(name, value);
            MbModel m = MbEngine.build(base.controllerId, name == null ? value : tier, tried).model;
            if (m == null) continue;
            m = MbLayout.rotate(m, MbEngine.turnsFromNorth(base.facing));
            List<String> notes = MbEngine.autoFill(m, hatchTier, topHatches);
            if (!MbEngine.check(m).isEmpty()) continue;
            if (name == null) tier = value;
            else channels.put(name, value);
            base = m;
            report.clear();
            report.addAll(notes);
            report.add(name == null ? "Підібрано тір " + value : "Підібрано " + name + " " + value);
            return;
         }
      }
   }

   private Runnable step(final int d) {
      return new Runnable() {
         public void run() {
            int next = Math.max(1, Math.min(maxTier, tier + d));
            if (next != tier) {
               tier = next;
               generate(base.controllerId);
            }
         }
      };
   }

   private Runnable channel(final String name, final int d) {
      return new Runnable() {
         public void run() {
            Integer value = channels.get(name);
            int next = Math.max(0, Math.min(32, (value == null ? 0 : value) + d));
            if (next == 0) {
               channels.remove(name);
            } else {
               channels.put(name, next);
            }
            generate(base.controllerId);
         }
      };
   }

   private Runnable layer(final int d) {
      return new Runnable() {
         public void run() {
            viewport.setLayer(Math.max(-1, Math.min(view.size()[1] - 1, viewport.getLayer() + d)));
            rebuild();
         }
      };
   }

   private Runnable voltage(final int d) {
      return new Runnable() {
         public void run() {
            hatchTier = Math.max(0, Math.min(VOLTAGE.length - 1, hatchTier + d));
            rebuild();
         }
      };
   }

   /** Wraps a change of the machine so it can be undone. */
   private Runnable edit(final Runnable change) {
      return new Runnable() {
         public void run() {
            remember();
            change.run();
            refresh();
         }
      };
   }

   private static void remember() {
      undo.add(base.copy());
      if (undo.size() > 50) {
         undo.remove(0);
      }
      redo.clear();
   }

   private void history(List<MbModel> from, List<MbModel> to) {
      to.add(base.copy());
      base = from.remove(from.size() - 1);
      refresh();
   }

   private void refresh() {
      dirty = true;
      rebuild();
   }

   private void generate(int id) {
      MbEngine.Built built = MbEngine.build(id, tier, channels);
      if (built.model == null) {
         status = "§c" + built.error;
         rebuild();
         return;
      }
      MbModel m = built.model;
      if (base != null && base.controllerId == id) {
         remember();
         m = MbLayout.rotate(m, MbEngine.turnsFromNorth(base.facing));
         // Keep the chosen hatches where the new shape still has the same slot.
         for (Long key : m.slots.keySet()) {
            MbModel.Cell old = base.slots.containsKey(key) ? base.cells.get(key) : null;
            if (old != null && old.mteId >= 0) {
               MbEngine.setModule(m, key, MbEngine.stackOf(old));
            }
         }
      }
      channelNames.clear();
      channelNames.addAll(built.channels);
      base = m;
      status = "";
      refresh();
   }

   private void select(int id) {
      page = LIST; // a picker left open would point at the old machine's slot
      tier = 1;
      channels.clear();
      channelIndex = 0;
      undo.clear();
      redo.clear();
      report.clear();
      mode = SINGLE;
      base = null;
      viewport.setLayer(-1);
      maxTier = MbEngine.maxTier(id, null, channels);
      generate(id);
      if (base != null) {
         showModules = false;
         fileName = base.name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim().replace(' ', '_');
         MbStore.addRecent(id);
         page(BUILD);
      }
   }

   private void adopt(MbModel m, String message) {
      base = m;
      undo.clear();
      redo.clear();
      report.clear();
      channels.clear();
      channelNames.clear();
      tier = maxTier = 1;
      mode = SINGLE;
      showModules = true;
      viewport.setLayer(-1);
      status = message;
      fileName = m.name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim().replace(' ', '_');
      dirty = true;
      page(BUILD);
   }

   private void scanAimed() {
      if (aimed == null || aimed.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
         status = "§cНаведіть приціл на контролер і відкрийте меню знову";
         return;
      }
      MbModel real = MbEngine.scan(mc.theWorld, aimed.blockX, aimed.blockY, aimed.blockZ);
      if (real == null) {
         status = "§cЦе не контролер мультиблока";
      } else {
         adopt(real, "§aЗчитано з вашого світу");
      }
   }

   /** What is drawn, listed and exported: the machine with or without modules, possibly copied. */
   private MbModel makeView() {
      MbModel m = base.copy();
      if (!showModules) {
         MbEngine.clearModules(m);
      }
      int across = m.facing <= 3 ? 0 : 2;
      if (mode == LINE) return MbLayout.line(m, count, 1);
      if (mode == MIRROR) return MbLayout.mirrorPair(m, across);
      if (mode == SHARED) return MbLayout.wallShare(m, count, across);
      return m;
   }

   /** Modules the slot does not accept, and more than one maintenance hatch on a single machine. */
   private void findBad() {
      bad.clear();
      List<Long> maintenance = new ArrayList<Long>();
      for (Map.Entry<Long, List<ItemStack>> slot : view.slots.entrySet()) {
         MbModel.Cell c = view.cells.get(slot.getKey());
         if (c == null || c.mteId < 0) continue;
         boolean accepted = false;
         for (ItemStack s : slot.getValue()) accepted |= s.getItemDamage() == c.mteId;
         if (!accepted) bad.add(slot.getKey());
         if (MbEngine.category(MbEngine.stackOf(c)) == MbEngine.Category.MAINTENANCE) maintenance.add(slot.getKey());
      }
      if (mode == SINGLE && maintenance.size() > 1) bad.addAll(maintenance);
   }

   private void pickerButtons() {
      List<ItemStack> accepted = base.slots.get(pickedSlot);
      final List<MbEngine.Category> kinds = new ArrayList<MbEngine.Category>();
      for (MbEngine.Category c : MbEngine.Category.values()) {
         for (ItemStack s : accepted) {
            if (MbEngine.category(s) == c) {
               kinds.add(c);
               break;
            }
         }
      }
      if (category == null || !kinds.contains(category)) {
         category = kinds.get(0);
      }
      row(20, "Категорія: " + category.title + (kinds.size() > 1 ? "  >" : ""), new Runnable() {
         public void run() {
            category = kinds.get((kinds.indexOf(category) + 1) % kinds.size());
            page(PICKER);
         }
      });
      row(height - 17, "Прибрати модуль", put(null), "Назад", new Runnable() {
         public void run() {
            page(BUILD);
         }
      });
   }

   private Runnable put(final ItemStack hatch) {
      return new Runnable() {
         public void run() {
            remember();
            showModules = true;
            MbEngine.setModule(base, pickedSlot, hatch);
            dirty = true;
            page(BUILD);
         }
      };
   }

   private List<ItemStack> choices() {
      List<ItemStack> out = new ArrayList<ItemStack>();
      for (ItemStack s : base.slots.get(pickedSlot)) {
         if (MbEngine.category(s) == category) out.add(s);
      }
      return out;
   }

   private void saveButtons() {
      field = new GuiTextField(fontRendererObj, rx + 4, 33, rw - 8, 10);
      field.setEnableBackgroundDrawing(false);
      field.setMaxStringLength(48);
      field.setText(fileName);
      field.setFocused(true);
      int y = 49;
      row(y, "Формат: " + format.label, new Runnable() {
         public void run() {
            format = MultiFormatSaver.Format.values()[(format.ordinal() + 1) % MultiFormatSaver.Format.values().length];
            rebuild();
         }
      }, "У схеми", new Runnable() {
         public void run() {
            File file = MbExport.export(view, fileName, format);
            status = file == null ? "§cНе вдалося зберегти" : "§aЗбережено: " + file.getName();
         }
      });
      y += 16;
      row(y, "У мультиблоки GT", new Runnable() {
         public void run() {
            status = MbStore.save(fileName, view) ? "§aЗбережено в «Мої шаблони»" : "§cНе вдалося зберегти шаблон";
         }
      }, MbStore.favorites().contains(base.controllerId) ? "★ в обраних" : "☆ в обрані", new Runnable() {
         public void run() {
            MbStore.toggleFavorite(base.controllerId);
            rebuild();
         }
      });
      y += 16;
      row(y, "Голограма", new Runnable() {
         public void run() {
            if (MbExport.hologramWouldClearEditor() && !hologramArmed) {
               hologramArmed = true;
               status = "§eРедактор не порожній — натисніть ще раз, щоб замінити";
               return;
            }
            MbExport.showHologram(view);
            mc.displayGuiScreen(null);
         }
      }, "У редактор", new Runnable() {
         public void run() {
            MbExport.addToEditor(view);
            mc.displayGuiScreen(new GuiSchematicEditor(GuiMultiblocks.this));
         }
      });
      y += 16;
      row(y, "Рецепти (NEI)", Loader.isModLoaded("NotEnoughItems") ? new Runnable() {
         public void run() {
            recipes();
         }
      } : null);
   }

   /** NEI page of this controller: the 3D structure tab (BlockRenderer6343) when the pack has it, else its crafting recipe or uses. */
   private void recipes() {
      ItemStack stack = MbEngine.stackOf(controllerCell());
      try {
         boolean opened = false;
         for (String gui : new String[] {"GuiCraftingRecipe", "GuiUsageRecipe"}) {
            opened = opened || (Boolean)Class.forName("codechicken.nei.recipe." + gui).getMethod("openRecipeGui", String.class, Object[].class)
                  .invoke(null, "item", new Object[] {stack});
         }
         if (!opened) {
            status = "§eNEI не має рецептів для цього блока";
            return;
         }
         Class<?> page = Class.forName("codechicken.nei.recipe.GuiRecipe");
         List<?> handlers = (List<?>)page.getField("currenthandlers").get(mc.currentScreen);
         for (int i = 0; i < handlers.size(); i++) {
            if (handlers.get(i).getClass().getName().startsWith("blockrenderer6343.")) {
               java.lang.reflect.Method show = page.getDeclaredMethod("setRecipePage", int.class);
               show.setAccessible(true);
               show.invoke(mc.currentScreen, i);
               return;
            }
         }
      } catch (ReflectiveOperationException | RuntimeException e) {
         status = "§cNEI не відкрив рецепти";
      }
   }

   private void bookmark(ItemStack stack) {
      try {
         Object panel = Class.forName("codechicken.nei.ItemPanels").getField("bookmarkPanel").get(null);
         panel.getClass().getMethod("addOrRemoveItem", ItemStack.class).invoke(panel, stack);
         status = "§aЗакладка NEI: " + stack.getDisplayName();
      } catch (Exception e) {
         status = "§cЗакладки NEI недоступні";
      }
   }

   private MbModel.Cell controllerCell() {
      for (MbModel.Cell c : view.cells.values()) {
         if (c.mteId == view.controllerId) return c;
      }
      return new MbModel.Cell(0, 0, 0, net.minecraft.init.Blocks.air, 0, view.controllerId);
   }

   private boolean isLegacy(MbEngine.Info info) {
      Boolean old = legacy.get(info.id);
      if (old == null) {
         legacy.put(info.id, old = MbStats.isLegacy(info.name, MbEngine.description(info.id)));
      }
      return old;
   }

   /** Rows of the list page: controllers, or template names under "Мої шаблони". */
   private List<Object> entries() {
      List<Object> out = new ArrayList<Object>();
      String query = search.trim().toLowerCase(java.util.Locale.ROOT);
      if (filter == 3) {
         for (String name : MbStore.templates()) {
            if (name.toLowerCase(java.util.Locale.ROOT).contains(query)) out.add(name);
         }
         return out;
      }
      Map<Integer, MbEngine.Info> byId = new LinkedHashMap<Integer, MbEngine.Info>();
      for (MbEngine.Info i : MbEngine.controllers()) byId.put(i.id, i);
      Iterable<Integer> ids = filter == 1 ? MbStore.favorites() : filter == 2 ? MbStore.recent() : byId.keySet();
      for (Integer id : ids) {
         MbEngine.Info i = byId.get(id);
         if (i != null && (i.name + " " + i.tag + " " + i.metaName).toLowerCase(java.util.Locale.ROOT).contains(query)) out.add(i);
      }
      return out;
   }

   private int listTop() {
      return page == LIST ? 53 : page == PICKER ? 37 : 20;
   }

   private int listRows() {
      return Math.max(1, (height - 30 - listTop()) / 18);
   }

   private List<Object> pageRows() {
      if (page == LIST) return entries();
      if (page == PICKER) return new ArrayList<Object>(choices());
      if (page == MATERIALS) return new ArrayList<Object>(MbLayout.blockCounts(view));
      return new ArrayList<Object>();
   }

   @Override
   protected void actionPerformed(GuiButton b) {
      if (b.enabled && b.id < actions.size() && actions.get(b.id) != null) {
         actions.get(b.id).run();
      }
   }

   @Override
   protected void keyTyped(char c, int key) {
      if (key == Keyboard.KEY_ESCAPE) {
         if (page == PICKER) page(BUILD);
         else mc.displayGuiScreen(parent);
         return;
      }
      if (field != null && field.textboxKeyTyped(c, key)) {
         if (page == LIST) {
            search = field.getText();
            scroll = 0;
         } else {
            fileName = field.getText();
         }
         return;
      }
      if (key == Keyboard.KEY_A && field == null) {
         ItemStack stack = hovered(Mouse.getX() * width / mc.displayWidth, height - Mouse.getY() * height / mc.displayHeight - 1);
         if (stack != null) bookmark(stack);
      }
   }

   @Override
   protected void mouseClicked(int x, int y, int button) {
      super.mouseClicked(x, y, button);
      if (field != null) field.mouseClicked(x, y, button);
      if (base != null && x < width / 2) {
         dragging = viewport.mouseClicked(x, y, button);
         return;
      }
      int index = (y - listTop()) / 18;
      List<Object> rows = pageRows();
      if (x < rx || y < listTop() || index >= listRows() || scroll + index >= rows.size()) return;
      Object row = rows.get(scroll + index);
      if (row instanceof MbEngine.Info) {
         MbEngine.Info info = (MbEngine.Info)row;
         if (button == 1 || x > rx + rw - 14) MbStore.toggleFavorite(info.id);
         else select(info.id);
      } else if (row instanceof String) {
         if (button == 1) {
            MbStore.delete((String)row);
         } else {
            MbStore.Loaded loaded = MbStore.load((String)row);
            if (loaded == null) {
               status = "§cШаблон пошкоджений";
            } else {
               MbEngine.restoreSlots(loaded.model);
               adopt(loaded.model, loaded.missing.isEmpty() ? "§aШаблон завантажено" : "§eНемає в грі: " + loaded.missing);
               fileName = (String)row;
            }
         }
      } else if (row instanceof ItemStack) {
         put((ItemStack)row).run();
      }
   }

   private void dropViewport() {
      if (dragging && !Mouse.isButtonDown(0) && !Mouse.isButtonDown(1)) {
         dragging = false;
         viewport.mouseReleased();
         MbModel.Cell hit = viewport.takeClick();
         if (hit != null) {
            long key = MbModel.key(hit.x, hit.y, hit.z);
            if (mode != SINGLE) {
               status = "§eМодулі редагуються в режимі «Один»";
            } else if (base.slots.containsKey(key)) {
               pickedSlot = key;
               category = hit.mteId >= 0 ? MbEngine.category(MbEngine.stackOf(hit)) : null;
               page(PICKER);
            } else {
               status = "§7Сюди модуль не ставиться";
            }
         }
      }
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel == 0) return;
      int x = Mouse.getEventX() * width / mc.displayWidth;
      int y = height - Mouse.getEventY() * height / mc.displayHeight - 1;
      if (base != null && x < width / 2) {
         viewport.scroll(wheel, x, y);
      } else {
         scroll = Math.max(0, Math.min(pageRows().size() - listRows(), scroll + (wheel > 0 ? -3 : 3)));
      }
   }

   /** The item under the cursor in the 3D view or in a list. */
   private ItemStack hovered(int x, int y) {
      if (base != null && x < width / 2) {
         MbModel.Cell c = viewport.pick();
         return c == null ? null : MbEngine.stackOf(c);
      }
      int index = (y - listTop()) / 18;
      List<Object> rows = pageRows();
      if (x < rx || y < listTop() || index >= listRows() || scroll + index >= rows.size()) return null;
      Object row = rows.get(scroll + index);
      if (row instanceof ItemStack) return (ItemStack)row;
      if (row instanceof MbLayout.Count) return ((MbLayout.Count)row).stack;
      return row instanceof MbEngine.Info ? ((MbEngine.Info)row).icon : null;
   }

   private String fit(String s, int w) {
      return fontRendererObj.getStringWidth(s) <= w ? s : fontRendererObj.trimStringToWidth(s, Math.max(0, w - 6)) + "…";
   }

   private void text(String s, int y, int color) {
      fontRendererObj.drawString(fit(s, rw - 2), rx + 1, y, color);
   }

   private void icon(ItemStack stack, int x, int y) {
      RenderHelper.enableGUIStandardItemLighting();
      try {
         ITEMS.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
      } catch (RuntimeException | LinkageError broken) {
         // A broken third-party item renderer must not take the screen down.
      }
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(GL11.GL_LIGHTING);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partial) {
      dropViewport();
      MbUi.sync();
      Gui.drawRect(0, 0, width, height, MbUi.PANEL);
      int half = width / 2 - 4;
      MbUi.blueprint(3, 3, half, height - 6);
      if (DarkPurpleStyle.festive()) Winter.garland(3, 3, half);
      if (base != null) {
         if (dirty) {
            dirty = false;
            try {
               view = makeView();
            } catch (IllegalArgumentException e) {
               status = "§c" + e.getMessage();
               mode = SINGLE;
               view = makeView();
            }
            findBad();
            MbWorld world = MbEngine.world(view);
            // Copies share one controller check, so only a single machine is shown formed.
            formed = mode == SINGLE && bad.isEmpty() && MbEngine.showFormed(view, world);
            viewport.setModel(view, world);
            viewport.setShowSlots(showSlots);
            viewport.setBad(bad);
            if (page == BUILD) rebuild();
         }
         if (dragging) viewport.mouseDragged(mouseX, mouseY);
         viewport.draw(mc, mouseX, mouseY);
         drawViewLabels();
      } else {
         drawCenteredString(fontRendererObj, "Виберіть мультиблок праворуч", width / 4, height / 2 - 4, MbUi.TEXT);
      }

      List<Object> rows = pageRows();
      for (int i = 0; i < listRows() && scroll + i < rows.size(); i++) {
         drawRow(rows.get(scroll + i), listTop() + i * 18, mouseX, mouseY);
      }
      if (rows.size() > listRows()) {
         int track = listRows() * 18, bar = Math.max(8, track * listRows() / rows.size());
         int at = listTop() + (track - bar) * scroll / (rows.size() - listRows());
         Gui.drawRect(rx + rw - 2, at, rx + rw, at + bar, MbUi.MUTED);
      }
      if (field != null) {
         int boxY = field.yPosition - 3;
         Gui.drawRect(rx, boxY, rx + rw, boxY + 13, MbUi.RAISED);
         Gui.drawRect(rx, boxY + 12, rx + rw, boxY + 13, MbUi.AMBER);
      }
      if (page == LIST) {
         if (rows.isEmpty()) text("Нічого не знайдено. Змініть пошук або фільтр.", 58, MbUi.MUTED);
         text(status.isEmpty() ? "Знайдено: " + rows.size() + "   ПКМ додає в обрані" : status, height - 27, MbUi.MUTED);
      } else if (page == MATERIALS) {
         text("Наведіть на блок і натисніть A, щоб додати в закладки NEI", height - 27, MbUi.MUTED);
         if (!status.isEmpty()) text(status, height - 15, MbUi.TEXT);
      } else if (page == SAVE) {
         text("Назва файлу або шаблону", 20, MbUi.MUTED);
         text(status, 118, MbUi.TEXT);
      } else if (page == BUILD && view != null) {
         for (Object[] s : sections) MbUi.section(fontRendererObj, (String)s[0], rx, (Integer)s[1], rw);
         drawCard();
      }
      if (field != null) {
         field.setTextColor(MbUi.TEXT);
         field.drawTextBox();
         if (page == LIST && search.isEmpty()) fontRendererObj.drawString("Пошук за назвою", field.xPosition + 8, field.yPosition, MbUi.MUTED);
      }
      super.drawScreen(mouseX, mouseY, partial);

      ItemStack stack = hovered(mouseX, mouseY);
      if (stack != null && !dragging) {
         if (page == LIST && mouseX >= rx) {
            List<String> lines = new ArrayList<String>();
            lines.add(stack.getDisplayName());
            MbEngine.Info info = (MbEngine.Info)rows.get(scroll + (mouseY - listTop()) / 18);
            // Wrapped and cut so the longest GregTech descriptions stay on screen.
            for (String line : MbEngine.description(info.id)) {
               for (Object part : fontRendererObj.listFormattedStringToWidth(line, width / 2 - 24)) {
                  if (lines.size() < (height - 24) / 10) lines.add((String)part);
               }
            }
            drawHoveringText(lines, mouseX, mouseY, fontRendererObj);
         } else {
            renderToolTip(stack, mouseX, mouseY);
         }
         GL11.glDisable(GL11.GL_LIGHTING);
      }
   }

   /** Name, formed state, colour legend and mouse help over the blueprint. */
   private void drawViewLabels() {
      int max = width / 2 - 20;
      float scale = fontRendererObj.getStringWidth(base.name) * 1.5F <= max ? 1.5F : 1;
      MbUi.scaled(fontRendererObj, fit(base.name, max), 9, 9, scale, MbUi.TEXT);
      int y = 11 + (int)(9 * scale);
      if (formed) MbUi.chip(fontRendererObj, "✔ Зібрано", 9, y, MbUi.OK);
      else if (!bad.isEmpty()) MbUi.chip(fontRendererObj, "Помилка в люках: " + bad.size(), 9, y, MbUi.BAD);
      else MbUi.chip(fontRendererObj, "Не зібрано", 9, y, MbUi.MUTED);
      if (showSlots && !view.slots.isEmpty()) {
         int x = 9;
         x += MbUi.chip(fontRendererObj, "вільний слот", x, height - 27, 0xFFFFD933) + 3;
         x += MbUi.chip(fontRendererObj, "модуль", x, height - 27, MbUi.OK) + 3;
         if (!bad.isEmpty()) MbUi.chip(fontRendererObj, "помилка", x, height - 27, MbUi.BAD);
      }
      fontRendererObj.drawString(fit("ЛКМ крутити, ПКМ рухати, колесо зум", max), 9, height - 15, MbUi.MUTED);
   }

   private void drawRow(Object row, int y, int mouseX, int mouseY) {
      boolean over = mouseX >= rx && mouseY >= y && mouseY < y + 18;
      Gui.drawRect(rx, y, rx + rw, y + 17, over ? MbUi.HOVER : MbUi.RAISED);
      if (over) Gui.drawRect(rx, y, rx + 2, y + 17, MbUi.AMBER);
      if (row instanceof MbEngine.Info) {
         MbEngine.Info info = (MbEngine.Info)row;
         icon(info.icon, rx + 3, y);
         int right = rx + rw - 17 - MbUi.chipWidth(fontRendererObj, info.tag);
         MbUi.chip(fontRendererObj, info.tag, right, y + 4, tagColor(info.tag));
         if (isLegacy(info)) MbUi.chip(fontRendererObj, "LEGACY", right -= MbUi.chipWidth(fontRendererObj, "LEGACY") + 2, y + 4, MbUi.AMBER);
         fontRendererObj.drawString(fit(info.name, right - rx - 26), rx + 23, y + 5, MbUi.TEXT);
         boolean favorite = MbStore.favorites().contains(info.id);
         fontRendererObj.drawString(favorite ? "★" : "☆", rx + rw - 12, y + 5, favorite ? MbUi.AMBER : MbUi.MUTED);
      } else if (row instanceof String) {
         fontRendererObj.drawString(fit((String)row, rw - 60), rx + 6, y + 5, MbUi.TEXT);
         fontRendererObj.drawString("ПКМ видалить", rx + rw - 4 - fontRendererObj.getStringWidth("ПКМ видалить"), y + 5, MbUi.MUTED);
      } else if (row instanceof ItemStack) {
         icon((ItemStack)row, rx + 3, y);
         fontRendererObj.drawString(fit(((ItemStack)row).getDisplayName(), rw - 26), rx + 23, y + 5, MbUi.TEXT);
      } else {
         MbLayout.Count count = (MbLayout.Count)row;
         icon(count.stack, rx + 3, y);
         String amount = "×" + count.count;
         fontRendererObj.drawString(fit(count.stack.getDisplayName(), rw - 56), rx + 23, y + 5, MbUi.TEXT);
         fontRendererObj.drawString(amount, rx + rw - 6 - fontRendererObj.getStringWidth(amount), y + 5, MbUi.AMBER);
      }
   }

   private static int tagColor(String tag) {
      if (tag.equals("GT5U")) return 0xFF7FB8E6;
      if (tag.equals("GT++")) return 0xFFC79BF2;
      if (tag.equals("TT")) return 0xFF6FE0D2;
      if (tag.equals("BW")) return 0xFFA9D97A;
      return 0xFFD9B48F;
   }

   /** Four figures under the controls, then warnings and the last check result. */
   private void drawCard() {
      int[] size = view.size();
      int modules = 0;
      for (Long key : view.slots.keySet()) {
         MbModel.Cell c = view.cells.get(key);
         if (c != null && c.mteId >= 0) modules++;
      }
      MbStats.Power power = MbStats.power(view);
      int y = buildBottom + 4;
      if (y + 21 < height) {
         int w = (rw - 6) / 4;
         MbUi.tile(fontRendererObj, "Розмір", size[0] + "x" + size[1] + "x" + size[2], MbUi.TEXT, rx, y, w);
         MbUi.tile(fontRendererObj, "Блоків", String.valueOf(view.cells.size()), MbUi.TEXT, rx + w + 2, y, w);
         MbUi.tile(fontRendererObj, "Люки", modules + "/" + view.slots.size(), MbUi.OK, rx + 2 * (w + 2), y, w);
         MbUi.tile(fontRendererObj, "EU/t", String.valueOf(power.euPerTick), MbUi.AMBER, rx + 3 * (w + 2), y, rw - 3 * (w + 2));
         y += 24;
      }
      List<String> lines = new ArrayList<String>();
      if (!status.isEmpty()) lines.add(status);
      if (!bad.isEmpty()) lines.add("§cЧервоні люки: заборонені або зайві (" + bad.size() + ")");
      lines.addAll(report);
      lines.add("§7Вхід " + power.amperes + " A × " + power.voltage + " EU. Maintenance: "
            + (MbEngine.needsMaintenance(view.controllerId) ? "потрібен" : "ні") + ". Забруднення " + MbEngine.pollutionPerSecond(view.controllerId) + "/с.");
      for (String line : lines) {
         for (Object part : fontRendererObj.listFormattedStringToWidth(line, rw - 2)) {
            if (y > height - 10) return;
            fontRendererObj.drawString((String)part, rx + 1, y, MbUi.TEXT);
            y += 9;
         }
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
