package com.ans.aistudio.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.SchematicDownload;
import com.ans.aistudio.core.SchematicImport;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.github.lunatrius.schematica.Schematica;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileFilter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public final class GuiSchematicLibrary extends GuiScreen {
   private final GuiScreen parent;
   private File cache;
   private File local;
   private File favFile;
   private final Set<String> favorites = new HashSet<>();
   private final List<File> files = new ArrayList<>();
   private GuiTextField query;
   private String filter = "";
   private String status = "Оберіть файл або відкрийте каталог у браузері.";
   private int mode = 0;
   private int page = 0;
   private int pageSize = 6;
   private int selected = -1;
   private int format = 0;
   private int catalogPage = 1;
   private int categoriesPage = 0;
   private int categoriesRows = 1;
   private int left;
   private int top;
   private int w;
   private int bodyY;
   private volatile boolean busy = false;
   private volatile Thread worker;
   private volatile SchematicImport.Result pending;
   private volatile String pendingStatus;
   private SchematicImport.Result preview;
   private volatile int[] pendingThumbnail;
   private int[] thumbnail;
   private static final int THUMB = 24;
   private static final String[] FORMATS = new String[]{"Усі", ".schematic", ".schem", ".litematic", ".nbt"};
   private static final String[] CATEGORIES = new String[]{
      "Усі схеми", "Архітектура", "Ферми", "Редстоун", "Мистецтво", "Ландшафт", "Транспорт", "Будинки", "Бази", "Замки"
   };
   private static final String[] URLS = new String[]{
      "",
      "/category/structures",
      "/category/farms",
      "/category/redstone",
      "/category/art",
      "/category/terrain",
      "/category/vehicles",
      "/collection/houses",
      "/collection/bases",
      "/collection/castles"
   };
   private static final String BLOX = "https://bloxelizer.com/schematics";

   public GuiSchematicLibrary(GuiScreen guiScreen) {
      this.parent = guiScreen;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (this.cache == null) {
         this.cache = new File(this.mc.mcDataDir, "ans-studio-imports");
         try { BundledSchematics.install(cache.toPath()); }
         catch (java.io.IOException error) { status = "Помилка бібліотеки: " + error.getMessage(); }

         try {
            this.local = Schematica.proxy.getPlayerSchematicDirectory(this.mc.thePlayer, true);
         } catch (Exception exception) {
            this.local = new File(this.mc.mcDataDir, "schematics");
         }

         this.favFile = new File(this.mc.mcDataDir, "ans-studio-favorites.txt");

         try {
            if (this.favFile.isFile() && this.favFile.length() < 262144L) {
               this.favorites.addAll(Files.readAllLines(this.favFile.toPath(), StandardCharsets.UTF_8));
            }
         } catch (IOException ioException) {
         }
      }

      this.left = 8;
      this.w = this.width - 16;
      this.top = 8;
      this.bodyY = this.top + 68;
      this.pageSize = Math.max(1, Math.min(9, (this.height - this.bodyY - 83) / 19));
      this.rebuild();
   }

   private DarkPurpleStyle.StyledButton add(int index, int index2, int index3, int index4, int index5, String text, boolean flag) {
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(index, index2, index3, Math.max(1, index4), index5, text, flag && (index > 3 && index < 100)).chosen(flag && (index <= 3 || index >= 100));
      this.buttonList.add(styledButton);
      return styledButton;
   }

   private void rebuild() {
      String text = this.query == null ? this.filter : this.query.getText();
      this.buttonList.clear();
      int index = (this.w - 8) / 3;
      this.add(1, this.left, this.top + 19, index, 18, "Локальні", this.mode == 0);
      this.add(2, this.left + index + 4, this.top + 19, index, 18, "Обране", this.mode == 1);
      this.add(3, this.left + 2 * (index + 4), this.top + 19, index, 18, "Онлайн", this.mode == 2);
      if (this.mode < 2) {
         this.query = new GuiTextField(this.fontRendererObj, this.left + 4, this.top + 42, this.w - 150, 18);
         this.query.setMaxStringLength(150);
         this.query.setText(text);
         this.add(4, this.left + this.w - 141, this.top + 41, 67, 20, FORMATS[this.format], false);
         this.add(5, this.left + this.w - 70, this.top + 41, 70, 20, "Файл…", true).enabled = !this.busy;
         this.scan();
         int index2 = this.preview != null && this.w >= 270 ? this.w - Math.min(this.w / 3, 130) : this.w;

         for (int index3 = 0; index3 < this.pageSize && this.page * this.pageSize + index3 < this.files.size(); index3++) {
            int index4 = this.page * this.pageSize + index3;
            File get2 = this.files.get(index4);
            int index5 = this.bodyY + index3 * 19;
            this.add(100 + index3, this.left + 4, index5, index2 - 42, 17, get2.getName(), index4 == this.selected).enabled = !this.busy;
            this.add(200 + index3, this.left + index2 - 34, index5, 30, 17, this.favorites.contains(get2.getAbsolutePath()) ? "★" : "☆", false);
         }

         int index8 = this.height - 70;
         this.add(6, this.left, index8, 40, 18, "‹", false).enabled = this.page > 0;
         this.add(7, this.left + 44, index8, 40, 18, "›", false).enabled = (this.page + 1) * this.pageSize < this.files.size();
         this.add(8, this.left + this.w - 122, index8, 122, 18, "Оновити", false);
      } else {
         this.query = new GuiTextField(this.fontRendererObj, this.left + 4, this.top + 42, this.w - 105, 18);
         this.query.setMaxStringLength(2048);
         this.query.setText(text);
         this.add(9, this.left + this.w - 96, this.top + 41, 96, 20, "Імпорт URL", true).enabled = !this.busy;
         byte value = 4;
         int index9 = (this.w - value * 3) / 2;
         int bodyY2 = this.bodyY;
         this.categoriesRows = Math.max(1, Math.min(5, (this.height - this.bodyY - 108) / 18));
         this.categoriesPage = Math.min(this.categoriesPage, Math.max(0, (CATEGORIES.length - 1) / (2 * this.categoriesRows)));
         int index10 = this.categoriesPage * this.categoriesRows * 2;
         int min2 = Math.min(CATEGORIES.length, index10 + this.categoriesRows * 2);

         for (int index6 = index10; index6 < min2; index6++) {
            int index7 = index6 - index10;
            this.add(300 + index6, this.left + index7 % 2 * (index9 + value) + 4, bodyY2 + index7 / 2 * 18, index9, 17, "Bloxelizer: " + CATEGORIES[index6], false);
         }

         bodyY2 += this.categoriesRows * 18;
         this.add(
            16,
            this.left + 4,
            bodyY2,
            index9,
            17,
            "Категорії " + (this.categoriesPage + 1) + "/" + (CATEGORIES.length + 2 * this.categoriesRows - 1) / (2 * this.categoriesRows) + " ›",
            false
         );
         this.add(10, this.left + index9 + 8, bodyY2, index9, 17, "Bloxelizer / " + this.catalogPage + " ↗", false);
         bodyY2 += 18;
         this.add(11, this.left + 4, bodyY2, 34, 17, "–", false).enabled = this.catalogPage > 1;
         this.add(12, this.left + 42, bodyY2, 34, 17, "+", false);
         this.add(15, this.left + 80, bodyY2, index9 - 76, 17, "Файл…", true).enabled = !this.busy;
         this.add(13, this.left + index9 + 8, bodyY2, index9, 17, "Minecraft Schematics ↗", false);
         bodyY2 += 18;
         this.add(14, this.left + index9 + 8, bodyY2, index9, 17, "Planet Minecraft ↗", false);
         this.add(17, this.left + 4, bodyY2, index9, 17, "Abfielder ↗", false);
      }

      this.add(20, this.left, this.height - 21, 76, 18, "Назад", false);
      this.add(21, this.left + this.w - 126, this.height - 21, 126, 18, "До редактора", true).enabled = this.preview != null && !this.busy;
   }

   private void scan() {
      this.files.clear();
      HashSet var1 = new HashSet();

      for (File file3 : new File[]{this.local, this.cache}) {
         File[] listFiles2 = file3.listFiles();
         if (listFiles2 != null) {
            for (File file4 : listFiles2) {
               String lowerCase = file4.getName().toLowerCase(Locale.ROOT);
               if (file4.isFile()
                  && SchematicImport.supports(lowerCase)
                  && (this.format == 0 || lowerCase.endsWith(FORMATS[this.format]))
                  && lowerCase.contains(this.filter.toLowerCase(Locale.ROOT))
                  && (this.mode != 1 || this.favorites.contains(file4.getAbsolutePath()))
                  && var1.add(file4.getAbsolutePath())) {
                  this.files.add(file4);
               }
            }
         }
      }

      Collections.sort(this.files, new Comparator<File>() {
         public int compare(File var1, File file2) {
            return var1.getName().compareToIgnoreCase(file2.getName());
         }
      });
      this.page = Math.max(0, Math.min(this.page, Math.max(0, (this.files.size() - 1) / this.pageSize)));
   }

   private void saveFavorites() {
      try {
         Files.write(this.favFile.toPath(), this.favorites, StandardCharsets.UTF_8);
      } catch (IOException ioException) {
         this.status = "Не вдалося зберегти обране";
      }
   }

   private void open(String text) {
      try {
         if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Action.BROWSE)) {
            throw new IOException("Браузер недоступний");
         }

         Desktop.getDesktop().browse(new URI(text));
         this.status = "Відкрито в браузері. Завантажте дозволену схему, потім Файл…";
      } catch (Exception exception) {
         this.status = text;
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         int id2 = guiButton.id;
         if (id2 >= 300 && id2 < 300 + CATEGORIES.length) {
            this.open("https://bloxelizer.com/schematics" + URLS[id2 - 300]);
         } else if (id2 >= 200 && id2 < 200 + this.pageSize) {
            int index = this.page * this.pageSize + id2 - 200;
            if (index < this.files.size()) {
               String absolutePath = this.files.get(index).getAbsolutePath();
               if (!this.favorites.add(absolutePath)) {
                  this.favorites.remove(absolutePath);
               }

               this.saveFavorites();
               this.selected = -1;
               this.rebuild();
            }
         } else if (id2 >= 100 && id2 < 100 + this.pageSize) {
            this.selected = this.page * this.pageSize + id2 - 100;
            if (this.selected < this.files.size()) {
               this.load(this.files.get(this.selected), null, false);
            }
         } else {
            switch (id2) {
               case 1:
               case 2:
               case 3:
                  if (this.mode != id2 - 1) {
                     this.mode = id2 - 1;
                     this.filter = "";
                     this.query.setText("");
                     this.page = 0;
                     this.selected = -1;
                  }
                  break;
               case 4:
                  this.format = (this.format + 1) % FORMATS.length;
                  this.page = 0;
                  this.selected = -1;
                  break;
               case 5:
               case 15:
                  this.load(null, null, true);
                  return;
               case 6:
                  this.page--;
                  break;
               case 7:
                  this.page++;
                  break;
               case 8:
                  this.selected = -1;
                  break;
               case 9:
                  this.load(null, this.query.getText(), false);
                  return;
               case 10:
                  this.open("https://bloxelizer.com/schematics" + (this.catalogPage > 1 ? "/page/" + this.catalogPage : ""));
                  return;
               case 11:
                  this.catalogPage = Math.max(1, this.catalogPage - 1);
                  break;
               case 12:
                  this.catalogPage = Math.min(10000, this.catalogPage + 1);
                  break;
               case 13:
                  this.open("https://www.minecraft-schematics.com/");
                  return;
               case 14:
                  this.open("https://www.planetminecraft.com/projects/");
                  return;
               case 16:
                  this.categoriesPage = (this.categoriesPage + 1) % Math.max(1, (CATEGORIES.length + 2 * this.categoriesRows - 1) / (2 * this.categoriesRows));
                  break;
               case 17:
                  this.open("https://abfielder.com/");
                  return;
               case 18:
               case 19:
               default:
                  break;
               case 20:
                  this.mc.displayGuiScreen(this.parent);
                  return;
               case 21:
                  if (this.preview != null) {
                     StudioDocument activeDocument = ClientProxy.getActiveDocument();
                     activeDocument.acceptGenerated(this.preview.document);
                     this.mc.displayGuiScreen(new GuiAnsStudio(activeDocument, 0));
                  }

                  return;
            }

            this.rebuild();
         }
      }
   }

   private void load(final File var1, final String var2, final boolean var3) {
      if (!this.busy) {
         this.busy = true;
         this.preview = null;
         this.status = "Завантаження / перевірка…";
         this.rebuild();
         this.worker = new Thread(
            new Runnable() {
               @Override
               public void run() {
                  try {
                     try {
                        File var1x = var1;
                        if (var3) {
                           final File[] var2x = new File[]{null};
                           SwingUtilities.invokeAndWait(new Runnable() {
                              @Override
                              public void run() {
                                 JFileChooser var1x = new JFileChooser(GuiSchematicLibrary.this.local);
                                 var1x.setFileFilter(new FileFilter() {
                                    @Override
                                    public boolean accept(File var1x) {
                                       return var1x.isDirectory() || SchematicImport.supports(var1x.getName());
                                    }

                                    @Override
                                    public String getDescription() {
                                       return "Схеми (.schematic, .schem, .litematic, .nbt)";
                                    }
                                 });
                                 if (var1x.showOpenDialog(null) == 0) {
                                    var2x[0] = var1x.getSelectedFile();
                                 }
                              }
                           });
                           if (var2x[0] == null) {
                              GuiSchematicLibrary.this.pendingStatus = "Скасовано";
                              return;
                           }

                           var1x = var2x[0];
                        }

                        if (var2 != null) {
                           var1x = SchematicDownload.download(var2, GuiSchematicLibrary.this.cache);
                        }

                        if (Thread.currentThread().isInterrupted()) {
                           return;
                        }

                        SchematicImport.Result read2 = SchematicImport.read(var1x);
                        String text = "";
                        if (var3 && var1x != null && !var1x.getCanonicalFile().getParentFile().equals(GuiSchematicLibrary.this.local.getCanonicalFile())) {
                           try {
                              SchematicDownload.cacheLocal(var1x, GuiSchematicLibrary.this.cache);
                           } catch (IOException ioException) {
                              text = " | не закешовано: " + ioException.getMessage();
                           }
                        }

                        GuiSchematicLibrary.this.pendingThumbnail = GuiSchematicLibrary.makeThumbnail(read2.document);
                        GuiSchematicLibrary.this.pending = read2;
                        GuiSchematicLibrary.this.pendingStatus = read2.summary() + text;
                     } catch (Exception exception) {
                        GuiSchematicLibrary.this.pendingStatus = "Помилка: "
                           + (exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
                     }
                  } finally {
                     GuiSchematicLibrary.this.busy = false;
                  }
               }
            },
            "ANS-SchematicLibrary"
         );
         this.worker.setDaemon(true);
         this.worker.start();
      }
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.query != null) {
         this.query.updateCursorCounter();
      }

      if (!this.busy && this.pendingStatus != null) {
         this.preview = this.pending;
         this.thumbnail = this.pendingThumbnail;
         this.status = this.pendingStatus;
         this.pending = null;
         this.pendingThumbnail = null;
         this.pendingStatus = null;
         if (this.preview != null && this.mode == 2) {
            this.mode = 0;
            this.filter = "";
            this.query.setText("");
            this.page = 0;
         }

         this.rebuild();
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.query != null && this.query.textboxKeyTyped(ch, index)) {
         if (this.mode < 2) {
            this.filter = this.query.getText();
            int cursorPosition = this.query.getCursorPosition();
            this.page = 0;
            this.selected = -1;
            this.rebuild();
            this.query.setFocused(true);
            this.query.setCursorPosition(cursorPosition);
         }
      } else {
         if (index == 28 && this.mode == 2 && !this.busy) {
            this.load(null, this.query.getText(), false);
         }
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (this.query != null) {
         this.query.mouseClicked(index, index2, index3);
      }

      super.mouseClicked(index, index2, index3);
   }

   private static int[] makeThumbnail(StudioDocument studioDocument) {
      int[] intArray = new int[576];

      for (int index = 0; index < 24; index++) {
         for (int index2 = 0; index2 < 24; index2++) {
            int index3 = index2 * studioDocument.getWidth() / 24;
            int index4 = index * studioDocument.getLength() / 24;

            for (int index5 = studioDocument.getHeight() - 1; index5 >= 0; index5--) {
               BlockEntry block = studioDocument.getBlock(index3, index5, index4);
               if (!block.isAir()) {
                  intArray[index * 24 + index2] = 0xFF000000 | block.getColorRGB();
                  break;
               }
            }
         }
      }

      return intArray;
   }

   private void drawThumbnail() {
      if (this.mode <= 1 && this.preview != null && this.thumbnail != null && this.w >= 270) {
         int min2 = Math.min(this.w / 3, 130);
         int index = this.left + this.w - min2 + 4;
         int bodyY2 = this.bodyY;
         int min3 = Math.min(min2 - 8, Math.max(0, this.height - this.bodyY - 80));
         int index2 = min3 / 24;
         if (index2 >= 1) {
            min3 = index2 * 24;
            drawRect(index, bodyY2, index + min3, bodyY2 + min3, UiTheme.BG_INPUT);
            Tessellator instance2 = Tessellator.instance;
            GL11.glDisable(3553);
            instance2.startDrawingQuads();

            for (int index3 = 0; index3 < 24; index3++) {
               for (int index4 = 0; index4 < 24; index4++) {
                  int index5 = this.thumbnail[index3 * 24 + index4];
                  if (index5 != 0) {
                     instance2.setColorOpaque_I(index5 & 16777215);
                     int index6 = index + index4 * index2;
                     int index7 = bodyY2 + index3 * index2;
                     instance2.addVertex(index6, index7 + index2, 0.0);
                     instance2.addVertex(index6 + index2, index7 + index2, 0.0);
                     instance2.addVertex(index6 + index2, index7, 0.0);
                     instance2.addVertex(index6, index7, 0.0);
                  }
               }
            }

            instance2.draw();
            GL11.glEnable(3553);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (bodyY2 + min3 + 11 < this.height - 70) {
               this.drawString(this.fontRendererObj, "Вигляд згори", index, bodyY2 + min3 + 3, DarkPurpleStyle.TEXT_MUTED);
            }
         }
      }
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.drawOrnatePanel(this.left - 5, this.top, this.w + 10, this.height - this.top - 2);
      this.drawString(this.fontRendererObj, "ANS AI Studio / Бібліотека схем", this.left + 5, this.top + 5, DarkPurpleStyle.ACCENT_GLOW);
      if (this.query != null) {
         DarkPurpleStyle.field(this.query);
         if (!this.query.isFocused() && this.query.getText().isEmpty()) {
            this.drawString(this.fontRendererObj, this.mode < 2 ? "Пошук за назвою" : "Пряме HTTPS-посилання на файл", this.left + 8, this.top + 47, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      if (this.mode < 2) {
         this.drawString(
            this.fontRendererObj,
            this.page + 1 + "/" + Math.max(1, (this.files.size() + this.pageSize - 1) / this.pageSize) + " | " + this.files.size(),
            this.left + 90,
            this.height - 65,
            DarkPurpleStyle.TEXT_MUTED
         );
      }

      String text = this.status == null ? "" : this.status;
      int index3 = this.preview != null ? DarkPurpleStyle.ACCENT_GLOW : DarkPurpleStyle.TEXT_MUTED;
      String trimStringToWidth2 = this.fontRendererObj.trimStringToWidth(text, this.w - 10);
      this.drawString(this.fontRendererObj, trimStringToWidth2, this.left + 4, this.height - 47, index3);
      if (trimStringToWidth2.length() < text.length()) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj.trimStringToWidth(text.substring(trimStringToWidth2.length()).trim(), this.w - 10),
            this.left + 4,
            this.height - 36,
            index3
         );
      }

      if (this.preview != null && this.preview.missing > 0) {
         this.drawString(
            this.fontRendererObj,
            this.fontRendererObj.trimStringToWidth("Пурпурова вовна = невідомі", Math.max(1, this.w - 210)),
            this.left + 80,
            this.height - 16,
            -22823
         );
      }

      this.drawThumbnail();
      super.drawScreen(index, index2, scale);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      if (this.worker != null && this.busy) {
         this.worker.interrupt();
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}

