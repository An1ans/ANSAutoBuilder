package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.AdvancedGenerators;
import com.ans.aistudio.editor.AdvancedGenerators.GenType;
import com.ans.aistudio.editor.FormPalette;
import com.ans.aistudio.editor.FormSketch.Part;
import com.ans.aistudio.editor.PixelArtConverter;
import com.ans.aistudio.editor.SkinStatueGenerator;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** The forms tab: the list on the left, the form in 3D, its size and blocks on the right. */
final class FormsTab {
   private static final int BACK = 3000, NEXT = 3001, SIZE = 3010, HOLLOW = 3020, LOOK = 3021, MIX = 3022, RANDOM = 3023, ADD = 3030, OPEN = 3031, SCHEMATICA = 3032, SAVE = 3033, FILE = 3040, NICK = 3041, PART = 3050, VARIANTS = 3060, CHAOS = 3061, CALM = 3062, REPLACE = 3063;
   /** Two entries that make a scheme from the player's own picture instead of a generator. */
   private static final String PICTURE = "Картинка з файлу", STATUE = "Статуя гравця";
   private static final String[][] SELF = {{"Стіна", "Підлога"}, {"За ніком"}};
   private static final RenderItem ITEMS = new RenderItem();
   private static final Viewport3DRenderer view = new Viewport3DRenderer();
   /** Kept while the game runs, so leaving the studio loses nothing. */
   private static final AdvancedGenerators.Params params = new AdvancedGenerators.Params();
   private static int self = -1, selfVariant, pictureSize = 48, scroll;
   private static StudioDocument doc;
   private static File picture;
   private static String find = "";
   private static boolean moved;

   private final GuiAnsStudio studio;
   private final Minecraft mc = Minecraft.getMinecraft();
   private final List<Object> list = new ArrayList<>();
   private GuiTextField search, text;
   private Map<Part, List<FormPalette.Share>> mixes;
   private final List<Part> parts = new ArrayList<>();
   private int left, right, row, sizes, blocksTop, lastX, lastY, held = -1;

   static {
      params.choose(GenType.ROOF);
      view.showAxes = false;
      view.cinematic = true;
      view.fit();
   }

   FormsTab(GuiAnsStudio studio) {
      this.studio = studio;
   }

   /** A block as a small picture. */
   static void icon(BlockEntry block, int x, int y, int size) {
      ItemStack stack = block.toItemStack();
      if (stack == null) return;
      Minecraft mc = Minecraft.getMinecraft();
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, 0);
      GL11.glScalef(size / 16F, size / 16F, 1);
      RenderHelper.enableGUIStandardItemLighting();
      GL11.glEnable(32826);
      try {
         ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, 0, 0);
      } catch (RuntimeException broken) {
         // Another mod's block without an item picture.
      }
      GL11.glDisable(32826);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glPopMatrix();
   }

   private void make() {
      if (self < 0) doc = AdvancedGenerators.generate(params);
      mixes = null;
   }

   /** Gives every solid part its own random set of blocks of a close colour. */
   private void chaos() {
      List<BlockEntry> all = new ArrayList<>();
      for (BlockEntry b : com.ans.autobuilder.client.gui.GuiRegistryBlockPicker.find(""))
         if (b.block.isOpaqueCube() && !b.block.hasTileEntity(b.meta) && !(b.block instanceof net.minecraft.block.BlockFalling)) all.add(b);
      if (all.isEmpty()) return;
      java.util.Random random = new java.util.Random();
      // glass, light, plants and liquids keep doing their job
      java.util.EnumSet<Part> keep = java.util.EnumSet.of(Part.GLASS, Part.LIGHT, Part.WATER, Part.LAVA, Part.LEAF, Part.FLOWER, Part.FENCE, Part.GRASS, Part.SOIL);
      for (Part part : params.parts()) {
         if (keep.contains(part)) continue;
         BlockEntry main = all.get(random.nextInt(all.size()));
         int colour = main.block.getMapColor(main.meta).colorValue;
         List<BlockEntry> near = new ArrayList<>();
         for (BlockEntry b : all) if (b != main && distance(b.block.getMapColor(b.meta).colorValue, colour) < 1600) near.add(b);
         List<FormPalette.Share> mix = new ArrayList<>();
         mix.add(new FormPalette.Share(main, 6));
         for (int weight = 2; weight > 0 && !near.isEmpty(); weight--) mix.add(new FormPalette.Share(near.remove(random.nextInt(near.size())), weight));
         params.palette.own.put(part, mix);
      }
   }

   private static int distance(int a, int b) {
      int r = (a >> 16 & 255) - (b >> 16 & 255), g = (a >> 8 & 255) - (b >> 8 & 255), bl = (a & 255) - (b & 255);
      return r * r + g * g + bl * bl;
   }

   private UiTheme.FlatButton button(List<GuiButton> to, int id, int x, int y, int w, int h, String title, String hint) {
      UiTheme.FlatButton button = new UiTheme.FlatButton(id, x, y, w, h, title, UiTheme.ACCENT_CYAN);
      button.hint = hint;
      to.add(button);
      return button;
   }

   private GuiTextField field(int x, int y, int w, GuiTextField old, String value) {
      GuiTextField field = new GuiTextField(AnsFont.get(), x, y, w, 14);
      field.setMaxStringLength(40);
      field.setText(value);
      field.setFocused(old != null && old.isFocused());
      return field;
   }

   private String[] variants() {
      return self < 0 ? params.type.variants : SELF[self];
   }

   void build(List<GuiButton> to) {
      if (doc == null && self < 0) make();
      int width = studio.width, height = studio.height;
      left = width >= 620 ? 150 : width >= 420 ? 112 : 96;
      right = width >= 620 ? 166 : width >= 420 ? 132 : 112;
      row = Math.max(14, Math.min(20, (height - 49) / 13));
      search = field(6, 32, left - 12, search, find);
      filter();
      int x = width - right + 5, w = right - 10, y = 31, half = (w - 2) / 2;
      if (variants().length > 1) {
         button(to, BACK, x, y, 16, row - 1, "‹", "Попередній вигляд, стрілка ліворуч");
         button(to, NEXT, x + w - 16, y, 16, row - 1, "›", "Наступний вигляд, стрілка праворуч");
         if (self < 0) button(to, VARIANTS, x + 18, y, w - 36, row - 1, params.type.variants[params.variant] + "  ▾", "Усі вигляди з картинками");
      }
      y += row;
      GuiTextField typed = text;
      text = null;
      if (self >= 0 || params.type.uses('x')) {
         if (self != 0) {
            text = field(x + 34, y, w - 35, typed, params.customText);
            y += row;
         }
         if (self == 0) button(to, FILE, x, y, w, row - 1, picture == null ? "Вибрати картинку" : "Інша картинка", "PNG або JPG з комп'ютера").kind = picture == null ? 3 : 0;
         if (self == 1) {
            button(to, NICK, x, y, half, row - 1, "Створити", "Завантажити скін за ніком і зробити статую").kind = 3;
            button(to, FILE, x + half + 2, y, w - half - 2, row - 1, "З файлу", "Взяти скін із PNG-файлу");
         }
         if (self >= 0) y += row;
      }
      sizes = y;
      for (int i = 0; i < 4; i++) if (has(i)) {
         button(to, SIZE + i * 2, x, y, 16, row - 1, "−", "Менше. Shift: на 5");
         button(to, SIZE + i * 2 + 1, x + w - 16, y, 16, row - 1, "+", "Більше. Shift: на 5");
         y += row;
      }
      if (self < 0) {
         boolean hollow = params.type.uses('o'), look = params.type.uses('s');
         if (hollow) button(to, HOLLOW, x, y, w, row - 1, params.hollow ? "Всередині: порожньо" : "Всередині: повно", "Порожня чи суцільна форма").active = params.hollow;
         if (look) button(to, LOOK, x, y, w, row - 1, "Інша випадкова форма", "Той самий вид, але трохи інакший");
         if (hollow || look) y += row;
         button(to, MIX, x, y + 11, half, row - 1, "Інша суміш", "Наступний набір споріднених блоків");
         button(to, RANDOM, x + half + 2, y + 11, w - half - 2, row - 1, params.palette.random ? "Мішати: так" : "Мішати: ні", "Випадково чергувати споріднені блоки або брати лише головний").active = params.palette.random;
         button(to, CHAOS, x, y + 11 + row, params.palette.own.isEmpty() ? w : half, row - 1, "Випадково", "Кожна частина отримує інші споріднені за кольором блоки, і з модів теж");
         if (!params.palette.own.isEmpty()) button(to, CALM, x + half + 2, y + 11 + row, w - half - 2, row - 1, "Скинути", "Повернути звичайні блоки");
         blocksTop = y + 11 + 2 * row;
         parts.clear();
         parts.addAll(params.parts());
      } else {
         blocksTop = y + 11;
      }
      int vx = left + 4, vw = width - left - right - 8, cell = (vw - 2) / 2, by = height - 19 - 36;
      // next to "add": take up the last added form again
      boolean again = GuiFormPlace.canReopen(studio.document());
      if (again) button(to, REPLACE, vx + cell - 56, by, 56, 17, "Посунути", "Пересунути, повернути чи змінити розмір щойно доданої форми").enabled = true;
      button(to, ADD, vx, by, again ? cell - 58 : cell, 17, again ? "Додати" : "Додати до схеми", "Поставити форму поруч із тим, що вже є в редакторі").kind = 3;
      button(to, OPEN, vx + cell + 2, by, vw - cell - 2, 17, "У новий проєкт", "Відкрити форму окремо в редакторі");
      button(to, SCHEMATICA, vx, by + 18, cell, 17, "У Schematica", "Показати голограму у світі");
      button(to, SAVE, vx + cell + 2, by + 18, vw - cell - 2, 17, "Зберегти", "Зберегти файл .schematic");
      for (int i = to.size() - 4; i < to.size(); i++) to.get(i).enabled = doc != null;
   }

   private boolean has(int i) {
      return self >= 0 ? self == 0 && i == 0 : params.type.uses("whlt".charAt(i));
   }

   private int size(int i) {
      return self == 0 ? pictureSize : i == 0 ? params.width : i == 1 ? params.height : i == 2 ? params.length : params.thickness;
   }

   private void resize(int i, int by) {
      if (GuiScreen.isShiftKeyDown() && i < 3) by *= 5;
      int value = size(i) + by;
      if (self == 0) {
         pictureSize = Math.max(16, Math.min(96, value));
         if (picture != null) convert();
         return;
      }
      if (i == 3) params.thickness = Math.max(1, Math.min(6, value));
      else {
         value = Math.max(i == 0 ? 5 : 1, Math.min(AdvancedGenerators.MAX, value));
         if (i == 0) params.width = value;
         else if (i == 1) params.height = value;
         else params.length = value;
      }
      make();
   }

   // ---- the list

   private void filter() {
      list.clear();
      String group = "", wanted = find.trim().toLowerCase(Locale.ROOT);
      for (GenType type : GenType.values()) {
         String all = (type.group + " " + type.label + " " + String.join(" ", type.variants)).toLowerCase(Locale.ROOT);
         if (!all.contains(wanted)) continue;
         if (!group.equals(type.group)) list.add(group = type.group);
         list.add(type);
      }
      for (int i = 0; i < 2; i++) if ((GenType.LETTER.group + " " + (i == 0 ? PICTURE : STATUE)).toLowerCase(Locale.ROOT).contains(wanted)) {
         if (!group.equals(GenType.LETTER.group)) list.add(group = GenType.LETTER.group);
         list.add(i);
      }
      slide(0);
   }

   private int visible() {
      return (studio.height - 20 - 50) / 13;
   }

   private void slide(int by) {
      scroll = Math.max(0, Math.min(Math.max(0, list.size() - visible()), scroll + by));
   }

   private Object at(int x, int y) {
      int i = y < 50 ? -1 : (y - 50) / 13;
      return x < 4 || x >= left - 4 || i < 0 || i >= visible() || scroll + i >= list.size() ? null : list.get(scroll + i);
   }

   private void choose(Object entry) {
      moved = false;
      view.fit();
      if (entry instanceof GenType) {
         self = -1;
         params.choose((GenType)entry);
      } else {
         self = (Integer)entry;
         selfVariant = 0;
         doc = null;
      }
      make();
   }

   private void variant(int by) {
      if (self >= 0) {
         selfVariant = Math.floorMod(selfVariant + by, SELF[self].length);
         if (picture != null && self == 0) convert();
      } else {
         params.vary(params.variant + by);
         make();
      }
   }

   // ---- pictures and skins

   private interface Source {
      StudioDocument read() throws Exception;
   }

   /** The skin of a player in this world as the game shows it, or null for the default one. */
   private java.awt.image.BufferedImage wornSkin(String nick) {
      net.minecraft.entity.player.EntityPlayer player = mc.theWorld == null ? null : mc.theWorld.getPlayerEntityByName(nick);
      if (!(player instanceof net.minecraft.client.entity.AbstractClientPlayer) || !((net.minecraft.client.entity.AbstractClientPlayer)player).func_152123_o()) return null;
      mc.getTextureManager().bindTexture(((net.minecraft.client.entity.AbstractClientPlayer)player).getLocationSkin());
      int w = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH);
      int h = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
      if (w < 64 || h < 32 || w > 1024 || h > 1024) return null;
      java.nio.IntBuffer pixels = org.lwjgl.BufferUtils.createIntBuffer(w * h);
      org.lwjgl.opengl.GL11.glGetTexImage(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL12.GL_BGRA, org.lwjgl.opengl.GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels);
      int[] argb = new int[w * h];
      pixels.get(argb);
      java.awt.image.BufferedImage skin = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
      skin.setRGB(0, 0, w, h, argb, 0, w);
      return skin;
   }

   private void load(String wait, Source source) {
      studio.say(wait);
      int mine = self;
      Thread thread = new Thread(() -> {
         StudioDocument made = null;
         String problem = "";
         try {
            made = source.read();
         } catch (Exception | LinkageError failure) {
            problem = "Не вийшло: " + failure.getMessage();
         }
         StudioDocument ready = made;
         String said = problem;
         mc.func_152344_a(() -> {
            if (ready != null && self == mine) {
               doc = ready;
               moved = false;
               view.fit();
               studio.say("Готово: " + ready.getWidth() + "×" + ready.getHeight() + "×" + ready.getLength());
               studio.refreshForms();
            } else if (!said.isEmpty()) studio.say(said);
         });
      }, "ANS form picture");
      thread.setDaemon(true);
      thread.start();
   }

   private void convert() {
      File file = picture;
      int size = pictureSize;
      boolean lying = selfVariant == 1;
      load("Перетворюю картинку…", () -> PixelArtConverter.convert(file, size, lying, false));
   }

   private void chooseFile() {
      boolean skin = self == 1;
      load("Вікно вибору файлів відкрите. Якщо його не видно, вийди з повного екрана", () -> {
         JFrame owner = new JFrame();
         owner.setAlwaysOnTop(true);
         owner.setLocationRelativeTo(null);
         try {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Зображення (*.png, *.jpg)", "png", "jpg", "jpeg"));
            if (chooser.showOpenDialog(owner) != JFileChooser.APPROVE_OPTION) return null;
            File file = chooser.getSelectedFile();
            if (skin) return SkinStatueGenerator.fromFile(file);
            picture = file;
            return PixelArtConverter.convert(file, pictureSize, selfVariant == 1, false);
         } finally {
            owner.dispose();
         }
      });
   }

   // ---- input

   boolean action(int id) {
      if (id == BACK || id == NEXT) variant(id == NEXT ? 1 : -1);
      else if (id >= SIZE && id < SIZE + 8) resize((id - SIZE) / 2, (id - SIZE) % 2 == 0 ? -1 : 1);
      else if (id == HOLLOW) {
         params.hollow = !params.hollow;
         make();
      } else if (id == VARIANTS) {
         mc.displayGuiScreen(new GuiFormVariants(studio, params, i -> {
            params.vary(i);
            make();
         }));
      } else if (id == CHAOS) {
         chaos();
         make();
      } else if (id == CALM) {
         params.palette.own.clear();
         make();
      } else if (id == LOOK) {
         params.seed++;
         make();
      } else if (id == MIX) {
         params.palette.theme++;
         params.palette.seed++;
         make();
      } else if (id == RANDOM) {
         params.palette.random = !params.palette.random;
         make();
      } else if (id == FILE) {
         chooseFile();
      } else if (id == NICK) {
         String nick = text.getText().trim();
         if (nick.isEmpty()) studio.say("Напиши нік гравця");
         else {
            // a player who is here wears the skin the server gave them, which the skin site may not know
            java.awt.image.BufferedImage worn = wornSkin(nick);
            if (worn != null) load("Будую зі скіна гравця " + nick + "…", () -> SkinStatueGenerator.buildFromImage(worn, "Statue_" + nick));
            else load("Завантажую скін " + nick + "… Якщо вийде не твій скін, натисни «З файлу»", () -> SkinStatueGenerator.fromUsername(nick));
         }
      } else if (id == REPLACE) {
         if (GuiFormPlace.canReopen(studio.document())) mc.displayGuiScreen(GuiFormPlace.reopen(studio));
      } else if (doc != null && id == ADD) {
         mc.displayGuiScreen(new GuiFormPlace(studio, copy()));
      } else if (doc != null && id == OPEN) {
         studio.ansApplyCatalogPreset(copy());
      } else if (doc != null && id == SCHEMATICA) {
         studio.say(doc.pushToSchematica(mc.thePlayer) ? "Голограма «" + doc.getName() + "» у світі. Закрий меню, щоб побачити" : "Не вдалося передати у Schematica");
      } else if (doc != null && id == SAVE) {
         studio.say(doc.saveToSchematicFile(doc.getName()) ? "Збережено: " + doc.getName() + ".schematic" : "Не вдалося зберегти. Перевір місце на диску");
      } else return false;
      return true;
   }

   /** The placed or opened form must not change when the tab goes on. */
   private static StudioDocument copy() {
      StudioDocument copy = new StudioDocument(doc.getName(), 1, 1, 1);
      copy.restoreSnapshot(doc.createSnapshot());
      return copy;
   }

   /** @return true when the buttons have to be built again */
   boolean key(char c, int key) {
      if (search.isFocused()) {
         search.textboxKeyTyped(c, key);
         find = search.getText();
         scroll = 0;
         filter();
         return true;
      }
      if (text != null && text.isFocused()) {
         text.textboxKeyTyped(c, key);
         params.customText = text.getText();
         if (self < 0) make();
         else if (key == 28) action(NICK);
         return true;
      }
      if (key == 203 || key == 205) variant(key == 203 ? -1 : 1);
      else if (key == 200 || key == 208) step(key == 200 ? -1 : 1);
      else return false;
      return true;
   }

   /** The next form in the list. */
   private void step(int by) {
      int now = list.indexOf(self < 0 ? (Object)params.type : self), next = now + by;
      while (next >= 0 && next < list.size() && list.get(next) instanceof String) next += by;
      if (now < 0 || next < 0 || next >= list.size()) return;
      choose(list.get(next));
      if (next < scroll) scroll = next;
      if (next >= scroll + visible()) scroll = next - visible() + 1;
   }

   boolean click(int x, int y, int button) {
      search.mouseClicked(x, y, button);
      if (text != null) text.mouseClicked(x, y, button);
      lastX = x;
      lastY = y;
      held = inView(x, y) ? button : -1;
      if (held >= 0) moved = true;
      Object entry = at(x, y);
      if (button == 0 && entry != null && !(entry instanceof String)) {
         choose(entry);
         return true;
      }
      if (button != 0 || x < studio.width - right + 5 || y < blocksTop || doc == null) return false;
      int i = (y - blocksTop) / row + blockScroll;
      if ((y - blocksTop) / row >= shownRows()) return false;
      if (self < 0) {
         if (i < parts.size()) mc.displayGuiScreen(new GuiFormMix(studio, params, parts.get(i), this::make));
      } else {
         List<com.ans.aistudio.core.StudioStats.MaterialCount> found = materials();
         if (i < found.size()) {
            BlockEntry old = found.get(i).entry;
            GuiFormMix.choose(studio, "Замінити: " + old.getDisplayName(), block -> doc.replaceBlock(old, block));
         }
      }
      return false;
   }

   private int blockScroll;

   private List<com.ans.aistudio.core.StudioStats.MaterialCount> materials() {
      return com.ans.aistudio.core.StudioStats.compute(doc).materials;
   }

   /** Rows of the block list that fit under its title. */
   private int shownRows() {
      return Math.max(1, (studio.height - 56 - blocksTop) / row);
   }

   private int blockCount() {
      return self < 0 ? parts.size() : doc == null ? 0 : materials().size();
   }

   private boolean inView(int x, int y) {
      return x > left + 3 && x < studio.width - right - 3 && y > 28 && y < studio.height - 57;
   }

   void drag(int x, int y) {
      if (held == 0) {
         view.yaw += (x - lastX) * 0.65F;
         view.pitch = Viewport3DRenderer.orbit(view.pitch + (y - lastY) * 0.65F);
      } else if (held > 0) {
         view.panX += x - lastX;
         view.panY += y - lastY;
      }
      lastX = x;
      lastY = y;
   }

   /** @return true when the buttons have to be built again */
   boolean wheel(int x, int y, boolean up) {
      if (x < left) slide(up ? -3 : 3);
      else if (inView(x, y)) view.zoom = Math.max(0.25F, Math.min(8.0F, view.zoom * (up ? 1.15F : 0.87F)));
      else if (x > studio.width - right && y >= blocksTop) blockScroll = Math.max(0, Math.min(blockCount() - shownRows(), blockScroll + (up ? -3 : 3)));
      else if (x > studio.width - right) {
         int at = y < sizes ? -1 : (y - sizes) / row;
         for (int i = 0; i < 4; i++) if (has(i) && at-- == 0) {
            resize(i, up ? 1 : -1);
            return true;
         }
      }
      return false;
   }

   void tick() {
      if (search != null) search.updateCursorCounter();
      if (text != null) text.updateCursorCounter();
   }

   // ---- drawing

   void draw(int mx, int my) {
      FontRenderer font = AnsFont.get();
      int width = studio.width, bottom = studio.height - 18, x = width - right + 5, w = right - 10;
      Gui.drawRect(0, 28, left, bottom, UiTheme.BG_PANEL);
      Gui.drawRect(width - right, 28, width, bottom, UiTheme.BG_PANEL);
      DarkPurpleStyle.field(search);
      if (find.isEmpty() && !search.isFocused()) font.drawString("Пошук форми", 11, 35, UiTheme.TEXT_DIM);
      Object over = at(mx, my), now = self < 0 ? (Object)params.type : self;
      for (int i = 0; i < visible() && scroll + i < list.size(); i++) {
         Object entry = list.get(scroll + i);
         int y = 50 + i * 13;
         if (entry instanceof String) {
            font.drawString(font.trimStringToWidth((String)entry, left - 12), 6, y + 4, UiTheme.ACCENT_CYAN);
            continue;
         }
         if (entry.equals(now)) Gui.drawRect(4, y, left - 6, y + 13, DarkPurpleStyle.SELECTED);
         else if (entry.equals(over)) Gui.drawRect(4, y, left - 6, y + 13, DarkPurpleStyle.ROW);
         String name = entry instanceof GenType ? ((GenType)entry).label : (Integer)entry == 0 ? PICTURE : STATUE;
         font.drawString(font.trimStringToWidth(name, left - 22), 12, y + 3, entry.equals(now) ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
      }
      if (list.isEmpty()) font.drawString("Нічого", 8, 54, UiTheme.TEXT_DIM);
      if (list.size() > visible()) {
         int track = visible() * 13, bar = Math.max(12, track * visible() / list.size()), top = 50 + (track - bar) * scroll / (list.size() - visible());
         Gui.drawRect(left - 4, top, left - 2, top + bar, UiTheme.BORDER_PIP);
      }

      int vx = left + 4, vw = width - left - right - 8, vh = bottom - 37 - 32;
      if (doc == null) {
         DarkPurpleStyle.label(self == 0 ? "Вибери картинку праворуч" : "Напиши нік праворуч", vx, 28 + vh / 2, vw, 12, UiTheme.TEXT_MUTED);
      } else {
         if (!moved && StudioConfig.spinPreview) view.yaw = System.currentTimeMillis() % 32000L * 0.01125F;
         view.render(doc, vx, 30, vw, vh);
         font.drawString(doc.getWidth() + "×" + doc.getHeight() + "×" + doc.getLength(), vx + 4, 30 + vh - 11, UiTheme.TEXT_MUTED);
      }

      int choice = self < 0 ? params.variant : selfVariant, edge = variants().length > 1 ? 18 : 0;
      if (self >= 0 || edge == 0) DarkPurpleStyle.label(font.trimStringToWidth(variants()[choice], w - 2 * edge), x + edge, 31, w - 2 * edge, row - 1, UiTheme.TEXT_PRIMARY);
      if (text != null) {
         font.drawString(self < 0 ? "Текст" : "Нік", x, text.yPosition + 3, UiTheme.TEXT_MUTED);
         DarkPurpleStyle.field(text);
      }
      int y = sizes;
      for (int i = 0; i < 4; i++) if (has(i)) {
         DarkPurpleStyle.label(new String[]{"Ширина ", "Висота ", "Довжина ", "Товщина "}[i] + size(i), x + 16, y, w - 32, row - 1, UiTheme.TEXT_PRIMARY);
         y += row;
      }
      if (self < 0) {
         font.drawString(font.trimStringToWidth("Блоки: " + params.palette.name(params.type, Math.floorMod(params.variant, params.type.variants.length)), w), x, blocksTop - row - 9, UiTheme.TEXT_DIM);
         if (mixes == null) mixes = params.palette.mixes(params.type, params.variant);
         blockScroll = Math.max(0, Math.min(blockScroll, parts.size() - shownRows()));
         for (int i = blockScroll; i < parts.size() && i - blockScroll < shownRows(); i++) {
            List<FormPalette.Share> mix = mixes.get(parts.get(i));
            List<BlockEntry> blocks = new ArrayList<>();
            for (int k = 0; k < mix.size() && k < (params.palette.random ? 3 : 1); k++) blocks.add(mix.get(k).block);
            blockRow(font, parts.get(i).label, blocks, x, blocksTop + (i - blockScroll) * row, w, mx, my);
         }
         scrollbar(parts.size(), x + w + 1);
      } else if (doc != null) {
         font.drawString("Блоки, клік замінює", x, blocksTop - 9, UiTheme.TEXT_DIM);
         List<com.ans.aistudio.core.StudioStats.MaterialCount> found = materials();
         blockScroll = Math.max(0, Math.min(blockScroll, found.size() - shownRows()));
         for (int i = blockScroll; i < found.size() && i - blockScroll < shownRows(); i++)
            blockRow(font, found.get(i).entry.getDisplayName(), java.util.Collections.singletonList(found.get(i).entry), x, blocksTop + (i - blockScroll) * row, w, mx, my);
         scrollbar(found.size(), x + w + 1);
      }
   }

   private void scrollbar(int total, int x) {
      if (total <= shownRows()) return;
      int track = shownRows() * row, bar = Math.max(12, track * shownRows() / total), top = blocksTop + (track - bar) * blockScroll / (total - shownRows());
      Gui.drawRect(x, top, x + 2, top + bar, UiTheme.BORDER_PIP);
   }

   private void blockRow(FontRenderer font, String label, List<BlockEntry> blocks, int x, int y, int w, int mx, int my) {
      boolean over = mx >= x && mx < x + w && my >= y && my < y + row - 1;
      Gui.drawRect(x, y, x + w, y + row - 1, over ? DarkPurpleStyle.ROW : UiTheme.BG_CARD);
      int size = Math.min(16, row - 2);
      for (int k = 0; k < blocks.size(); k++) icon(blocks.get(k), x + 1 + k * (size + 1), y, size);
      int from = blocks.size() * (size + 1) + 4;
      font.drawString(font.trimStringToWidth(label, w - from - 2), x + from, y + (row - 9) / 2, over ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
      if (over) studio.tip = "Клік: замінити блоки, змінити їх частку або додати свої";
   }
}
