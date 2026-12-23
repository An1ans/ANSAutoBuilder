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

   public GuiSchematicLibrary(GuiScreen var1) {
      this.parent = var1;
   }

   public void func_73866_w_() {
      Keyboard.enableRepeatEvents(true);
      if (this.cache == null) {
         this.cache = new File(this.field_146297_k.field_71412_D, "ans-studio-imports");
         try { BundledSchematics.install(cache.toPath()); }
         catch (java.io.IOException error) { status = "Помилка бібліотеки: " + error.getMessage(); }

         try {
            this.local = Schematica.proxy.getPlayerSchematicDirectory(this.field_146297_k.field_71439_g, true);
         } catch (Exception var3) {
            this.local = new File(this.field_146297_k.field_71412_D, "schematics");
         }

         this.favFile = new File(this.field_146297_k.field_71412_D, "ans-studio-favorites.txt");

         try {
            if (this.favFile.isFile() && this.favFile.length() < 262144L) {
               this.favorites.addAll(Files.readAllLines(this.favFile.toPath(), StandardCharsets.UTF_8));
            }
         } catch (IOException var2) {
         }
      }

      this.left = 8;
      this.w = this.field_146294_l - 16;
      this.top = 8;
      this.bodyY = this.top + 68;
      this.pageSize = Math.max(1, Math.min(9, (this.field_146295_m - this.bodyY - 83) / 19));
      this.rebuild();
   }

   private DarkPurpleStyle.StyledButton add(int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
      DarkPurpleStyle.StyledButton var8 = new DarkPurpleStyle.StyledButton(var1, var2, var3, Math.max(1, var4), var5, var6, var7);
      this.field_146292_n.add(var8);
      return var8;
   }

   private void rebuild() {
      String var1 = this.query == null ? this.filter : this.query.func_146179_b();
      this.field_146292_n.clear();
      int var2 = (this.w - 8) / 3;
      this.add(1, this.left, this.top + 19, var2, 18, "Локальні", this.mode == 0);
      this.add(2, this.left + var2 + 4, this.top + 19, var2, 18, "Обране", this.mode == 1);
      this.add(3, this.left + 2 * (var2 + 4), this.top + 19, var2, 18, "Онлайн", this.mode == 2);
      if (this.mode < 2) {
         this.query = new GuiTextField(this.field_146289_q, this.left + 4, this.top + 42, this.w - 150, 18);
         this.query.func_146203_f(150);
         this.query.func_146180_a(var1);
         this.add(4, this.left + this.w - 141, this.top + 41, 67, 20, FORMATS[this.format], false);
         this.add(5, this.left + this.w - 70, this.top + 41, 70, 20, "Файл…", true).field_146124_l = !this.busy;
         this.scan();
         int var3 = this.preview != null && this.w >= 270 ? this.w - Math.min(this.w / 3, 130) : this.w;

         for (int var4 = 0; var4 < this.pageSize && this.page * this.pageSize + var4 < this.files.size(); var4++) {
            int var5 = this.page * this.pageSize + var4;
            File var6 = this.files.get(var5);
            int var7 = this.bodyY + var4 * 19;
            this.add(100 + var4, this.left + 4, var7, var3 - 42, 17, var6.getName(), var5 == this.selected).field_146124_l = !this.busy;
            this.add(200 + var4, this.left + var3 - 34, var7, 30, 17, this.favorites.contains(var6.getAbsolutePath()) ? "★" : "☆", false);
         }

         int var11 = this.field_146295_m - 70;
         this.add(6, this.left, var11, 40, 18, "‹", false).field_146124_l = this.page > 0;
         this.add(7, this.left + 44, var11, 40, 18, "›", false).field_146124_l = (this.page + 1) * this.pageSize < this.files.size();
         this.add(8, this.left + this.w - 122, var11, 122, 18, "Оновити", false);
      } else {
         this.query = new GuiTextField(this.field_146289_q, this.left + 4, this.top + 42, this.w - 105, 18);
         this.query.func_146203_f(2048);
         this.query.func_146180_a(var1);
         this.add(9, this.left + this.w - 96, this.top + 41, 96, 20, "Імпорт URL", true).field_146124_l = !this.busy;
         byte var10 = 4;
         int var12 = (this.w - var10 * 3) / 2;
         int var13 = this.bodyY;
         this.categoriesRows = Math.max(1, Math.min(5, (this.field_146295_m - this.bodyY - 108) / 18));
         this.categoriesPage = Math.min(this.categoriesPage, Math.max(0, (CATEGORIES.length - 1) / (2 * this.categoriesRows)));
         int var17 = this.categoriesPage * this.categoriesRows * 2;
         int var18 = Math.min(CATEGORIES.length, var17 + this.categoriesRows * 2);

         for (int var8 = var17; var8 < var18; var8++) {
            int var9 = var8 - var17;
            this.add(300 + var8, this.left + var9 % 2 * (var12 + var10) + 4, var13 + var9 / 2 * 18, var12, 17, "Bloxelizer: " + CATEGORIES[var8], false);
         }

         var13 += this.categoriesRows * 18;
         this.add(
            16,
            this.left + 4,
            var13,
            var12,
            17,
            "Категорії " + (this.categoriesPage + 1) + "/" + (CATEGORIES.length + 2 * this.categoriesRows - 1) / (2 * this.categoriesRows) + " ›",
            false
         );
         this.add(10, this.left + var12 + 8, var13, var12, 17, "Bloxelizer / " + this.catalogPage + " ↗", false);
         var13 += 18;
         this.add(11, this.left + 4, var13, 34, 17, "–", false).field_146124_l = this.catalogPage > 1;
         this.add(12, this.left + 42, var13, 34, 17, "+", false);
         this.add(15, this.left + 80, var13, var12 - 76, 17, "Файл…", true).field_146124_l = !this.busy;
         this.add(13, this.left + var12 + 8, var13, var12, 17, "Minecraft Schematics ↗", false);
         var13 += 18;
         this.add(14, this.left + var12 + 8, var13, var12, 17, "Planet Minecraft ↗", false);
         this.add(17, this.left + 4, var13, var12, 17, "Abfielder ↗", false);
      }

      this.add(20, this.left, this.field_146295_m - 21, 76, 18, "Назад", false);
      this.add(21, this.left + this.w - 126, this.field_146295_m - 21, 126, 18, "До редактора", true).field_146124_l = this.preview != null && !this.busy;
   }

   private void scan() {
      this.files.clear();
      HashSet var1 = new HashSet();

      for (File var5 : new File[]{this.local, this.cache}) {
         File[] var6 = var5.listFiles();
         if (var6 != null) {
            for (File var10 : var6) {
               String var11 = var10.getName().toLowerCase(Locale.ROOT);
               if (var10.isFile()
                  && SchematicImport.supports(var11)
                  && (this.format == 0 || var11.endsWith(FORMATS[this.format]))
                  && var11.contains(this.filter.toLowerCase(Locale.ROOT))
                  && (this.mode != 1 || this.favorites.contains(var10.getAbsolutePath()))
                  && var1.add(var10.getAbsolutePath())) {
                  this.files.add(var10);
               }
            }
         }
      }

      Collections.sort(this.files, new Comparator<File>() {
         public int compare(File var1, File var2) {
            return var1.getName().compareToIgnoreCase(var2.getName());
         }
      });
      this.page = Math.max(0, Math.min(this.page, Math.max(0, (this.files.size() - 1) / this.pageSize)));
   }

   private void saveFavorites() {
      try {
         Files.write(this.favFile.toPath(), this.favorites, StandardCharsets.UTF_8);
      } catch (IOException var2) {
         this.status = "Не вдалося зберегти обране";
      }
   }

   private void open(String var1) {
      try {
         if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Action.BROWSE)) {
            throw new IOException("Браузер недоступний");
         }

         Desktop.getDesktop().browse(new URI(var1));
         this.status = "Відкрито в браузері. Завантажте дозволену схему, потім Файл…";
      } catch (Exception var3) {
         this.status = var1;
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 >= 300 && var2 < 300 + CATEGORIES.length) {
            this.open("https://bloxelizer.com/schematics" + URLS[var2 - 300]);
         } else if (var2 >= 200 && var2 < 200 + this.pageSize) {
            int var5 = this.page * this.pageSize + var2 - 200;
            if (var5 < this.files.size()) {
               String var4 = this.files.get(var5).getAbsolutePath();
               if (!this.favorites.add(var4)) {
                  this.favorites.remove(var4);
               }

               this.saveFavorites();
               this.selected = -1;
               this.rebuild();
            }
         } else if (var2 >= 100 && var2 < 100 + this.pageSize) {
            this.selected = this.page * this.pageSize + var2 - 100;
            if (this.selected < this.files.size()) {
               this.load(this.files.get(this.selected), null, false);
            }
         } else {
            switch (var2) {
               case 1:
               case 2:
               case 3:
                  if (this.mode != var2 - 1) {
                     this.mode = var2 - 1;
                     this.filter = "";
                     this.query.func_146180_a("");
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
                  this.load(null, this.query.func_146179_b(), false);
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
                  this.field_146297_k.func_147108_a(this.parent);
                  return;
               case 21:
                  if (this.preview != null) {
                     StudioDocument var3 = ClientProxy.getActiveDocument();
                     var3.acceptGenerated(this.preview.document);
                     this.field_146297_k.func_147108_a(new GuiAnsStudio(var3, 0));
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

                        SchematicImport.Result var12 = SchematicImport.read(var1x);
                        String var3x = "";
                        if (var3 && var1x != null && !var1x.getCanonicalFile().getParentFile().equals(GuiSchematicLibrary.this.local.getCanonicalFile())) {
                           try {
                              SchematicDownload.cacheLocal(var1x, GuiSchematicLibrary.this.cache);
                           } catch (IOException var9) {
                              var3x = " | не закешовано: " + var9.getMessage();
                           }
                        }

                        GuiSchematicLibrary.this.pendingThumbnail = GuiSchematicLibrary.makeThumbnail(var12.document);
                        GuiSchematicLibrary.this.pending = var12;
                        GuiSchematicLibrary.this.pendingStatus = var12.summary() + var3x;
                     } catch (Exception var10) {
                        GuiSchematicLibrary.this.pendingStatus = "Помилка: "
                           + (var10.getMessage() == null ? var10.getClass().getSimpleName() : var10.getMessage());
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

   public void func_73876_c() {
      super.func_73876_c();
      if (this.query != null) {
         this.query.func_146178_a();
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
            this.query.func_146180_a("");
            this.page = 0;
         }

         this.rebuild();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (this.query != null && this.query.func_146201_a(var1, var2)) {
         if (this.mode < 2) {
            this.filter = this.query.func_146179_b();
            int var3 = this.query.func_146198_h();
            this.page = 0;
            this.selected = -1;
            this.rebuild();
            this.query.func_146195_b(true);
            this.query.func_146190_e(var3);
         }
      } else {
         if (var2 == 28 && this.mode == 2 && !this.busy) {
            this.load(null, this.query.func_146179_b(), false);
         }
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      if (this.query != null) {
         this.query.func_146192_a(var1, var2, var3);
      }

      super.func_73864_a(var1, var2, var3);
   }

   private static int[] makeThumbnail(StudioDocument var0) {
      int[] var1 = new int[576];

      for (int var2 = 0; var2 < 24; var2++) {
         for (int var3 = 0; var3 < 24; var3++) {
            int var4 = var3 * var0.getWidth() / 24;
            int var5 = var2 * var0.getLength() / 24;

            for (int var6 = var0.getHeight() - 1; var6 >= 0; var6--) {
               BlockEntry var7 = var0.getBlock(var4, var6, var5);
               if (!var7.isAir()) {
                  var1[var2 * 24 + var3] = 0xFF000000 | var7.getColorRGB();
                  break;
               }
            }
         }
      }

      return var1;
   }

   private void drawThumbnail() {
      if (this.mode <= 1 && this.preview != null && this.thumbnail != null && this.w >= 270) {
         int var1 = Math.min(this.w / 3, 130);
         int var2 = this.left + this.w - var1 + 4;
         int var3 = this.bodyY;
         int var4 = Math.min(var1 - 8, Math.max(0, this.field_146295_m - this.bodyY - 80));
         int var5 = var4 / 24;
         if (var5 >= 1) {
            var4 = var5 * 24;
            func_73734_a(var2, var3, var2 + var4, var3 + var4, -15264484);
            Tessellator var6 = Tessellator.field_78398_a;
            GL11.glDisable(3553);
            var6.func_78382_b();

            for (int var7 = 0; var7 < 24; var7++) {
               for (int var8 = 0; var8 < 24; var8++) {
                  int var9 = this.thumbnail[var7 * 24 + var8];
                  if (var9 != 0) {
                     var6.func_78378_d(var9 & 16777215);
                     int var10 = var2 + var8 * var5;
                     int var11 = var3 + var7 * var5;
                     var6.func_78377_a(var10, var11 + var5, 0.0);
                     var6.func_78377_a(var10 + var5, var11 + var5, 0.0);
                     var6.func_78377_a(var10 + var5, var11, 0.0);
                     var6.func_78377_a(var10, var11, 0.0);
                  }
               }
            }

            var6.func_78381_a();
            GL11.glEnable(3553);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var3 + var4 + 11 < this.field_146295_m - 70) {
               this.func_73731_b(this.field_146289_q, "Вигляд згори", var2, var3 + var4 + 3, -7035976);
            }
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.left, this.top, this.w, this.field_146295_m - 12);
      this.func_73731_b(this.field_146289_q, "ANS AI Studio / Бібліотека схем", this.left + 5, this.top + 5, DarkPurpleStyle.ACCENT_GLOW);
      if (this.query != null) {
         this.query.func_146194_f();
         if (!this.query.func_146206_l() && this.query.func_146179_b().isEmpty()) {
            this.func_73731_b(this.field_146289_q, this.mode < 2 ? "Пошук за назвою" : "Пряме HTTPS-посилання на файл", this.left + 8, this.top + 47, -7035976);
         }
      }

      if (this.mode < 2) {
         this.func_73731_b(
            this.field_146289_q,
            this.page + 1 + "/" + Math.max(1, (this.files.size() + this.pageSize - 1) / this.pageSize) + " | " + this.files.size(),
            this.left + 90,
            this.field_146295_m - 65,
            -7035976
         );
      }

      String var4 = this.status == null ? "" : this.status;
      int var5 = this.preview != null ? DarkPurpleStyle.ACCENT_GLOW : -7035976;
      String var6 = this.field_146289_q.func_78269_a(var4, this.w - 10);
      this.func_73731_b(this.field_146289_q, var6, this.left + 4, this.field_146295_m - 47, var5);
      if (var6.length() < var4.length()) {
         this.func_73731_b(
            this.field_146289_q,
            this.field_146289_q.func_78269_a(var4.substring(var6.length()).trim(), this.w - 10),
            this.left + 4,
            this.field_146295_m - 36,
            var5
         );
      }

      if (this.preview != null && this.preview.missing > 0) {
         this.func_73731_b(
            this.field_146289_q,
            this.field_146289_q.func_78269_a("Пурпурова вовна = невідомі", Math.max(1, this.w - 210)),
            this.left + 80,
            this.field_146295_m - 16,
            -22823
         );
      }

      this.drawThumbnail();
      super.func_73863_a(var1, var2, var3);
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
      if (this.worker != null && this.busy) {
         this.worker.interrupt();
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}

