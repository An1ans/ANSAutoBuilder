package com.ans.aistudio.gui;

import com.ans.aistudio.core.SchematicDownload;
import com.ans.aistudio.core.SchematicImport;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileFilter;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public final class GuiPresetImport extends GuiScreen {
   private final GuiPresetCatalog parent;
   private GuiTextField url;
   private String draft = "";
   private String status = "";
   private int x;
   private int y;
   private int w;
   private boolean busy;
   private boolean closed;
   private static final int SITE_BASE = 3;
   private static final int PANEL_H = 224;
   private static final String[][] SITES = new String[][]{
      {"Planet Minecraft", "https://www.planetminecraft.com/projects/?share=schematic"},
      {"Minecraft Schematics", "https://www.minecraft-schematics.com/"},
      {"Mosaicary", "https://mosaicary.com/axiom"},
      {"Abfielder", "https://www.abfielder.com/Products/BrowseProducts.php"}
   };

   static String siteUrl(int var0) {
      int var1 = var0 - 3;
      return var1 >= 0 && var1 < SITES.length ? SITES[var1][1] : null;
   }

   GuiPresetImport(GuiPresetCatalog var1) {
      this.parent = var1;
   }

   public void func_73866_w_() {
      this.closed = false;
      Keyboard.enableRepeatEvents(true);
      this.layout();
   }

   private void button(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      UiTheme.FlatButton var7 = new UiTheme.FlatButton(
         var1, this.x + var2, this.y + var3, var4, 19, this.field_146289_q.func_78269_a(var5, var4 - 8), UiTheme.ACCENT_CYAN
      );
      var7.field_146124_l = var6;
      this.field_146292_n.add(var7);
   }

   private void layout() {
      if (this.url != null) {
         this.draft = this.url.func_146179_b();
      }

      this.w = Math.min(470, this.field_146294_l - 16);
      this.x = (this.field_146294_l - this.w) / 2;
      this.y = Math.max(2, (this.field_146295_m - 224) / 2);
      this.field_146292_n.clear();
      this.button(0, this.w - 74, 6, 65, "Назад", true);
      this.button(1, 9, 38, this.w - 18, "Вибрати файл на комп’ютері", !this.busy);
      this.url = new GuiTextField(this.field_146289_q, this.x + 10, this.y + 76, this.w - 113, 19);
      this.url.func_146203_f(1500);
      this.url.func_146180_a(this.draft);
      this.button(2, this.w - 99, 76, 90, "Відкрити URL", !this.busy);
      int var1 = (this.w - 22) / 2;

      for (int var2 = 0; var2 < SITES.length; var2++) {
         int var3 = var2 % 2;
         this.button(3 + var2, var3 == 0 ? 9 : 13 + var1, 143 + 22 * (var2 / 2), var3 == 0 ? var1 : this.w - 22 - var1, SITES[var2][0], !this.busy);
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         int var2 = var1.field_146127_k;
         if (var2 == 0) {
            this.field_146297_k.func_147108_a(this.parent);
         } else if (!this.busy) {
            String var3 = siteUrl(var2);
            if (var3 == null) {
               if (var2 == 1 || var2 == 2) {
                  String var4 = this.url.func_146179_b().trim();
                  if (var2 == 2 && !var4.toLowerCase(Locale.ROOT).startsWith("https://")) {
                     this.status = "Встав пряме HTTPS-посилання на файл схеми.";
                  } else {
                     File var5 = this.field_146297_k.field_71412_D;
                     this.busy = true;
                     this.status = "Читаю файл…";
                     this.layout();
                     Thread var6 = new Thread(
                        () -> {
                           try {
                              File var4x;
                              if (var2 == 1) {
                                 File[] var5x = new File[]{null};
                                 SwingUtilities.invokeAndWait(() -> {
                                    JFileChooser var3xx = new JFileChooser(new File(var5, "schematics"));
                                    var3xx.setFileFilter(new FileFilter() {
                                       @Override
                                       public boolean accept(File var1) {
                                          return var1.isDirectory() || SchematicImport.supports(var1.getName());
                                       }

                                       @Override
                                       public String getDescription() {
                                          return "Minecraft blueprint (.schematic / .schem / .litematic / .nbt)";
                                       }
                                    });
                                    if (var3xx.showOpenDialog(null) == 0) {
                                       var5x[0] = var3xx.getSelectedFile();
                                    }
                                 });
                                 var4x = var5x[0];
                              } else {
                                 var4x = SchematicDownload.download(var4, new File(var5, "ans-studio-imports"));
                              }

                              if (var4x == null) {
                                 this.finish(null, null, "Файл не вибрано.");
                                 return;
                              }

                              SchematicImport.Result var7x = SchematicImport.read(var4x);
                              this.finish(var7x, var4x.getName(), null);
                           } catch (Exception var6x) {
                              this.finish(
                                 null,
                                 null,
                                 "Не вдалося відкрити файл: " + (var6x.getMessage() == null ? var6x.getClass().getSimpleName() : var6x.getMessage())
                              );
                           }
                        },
                        "ANS Preset Import"
                     );
                     var6.setDaemon(true);
                     var6.start();
                  }
               }
            } else {
               try {
                  if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Action.BROWSE)) {
                     throw new IOException();
                  }

                  Desktop.getDesktop().browse(URI.create(var3));
               } catch (Exception var7) {
                  this.status = "Не вдалося відкрити браузер. " + var3;
               }
            }
         }
      }
   }

   private void finish(SchematicImport.Result var1, String var2, String var3) {
      this.field_146297_k.func_152344_a(() -> {
         if (!this.closed && this.field_146297_k.field_71462_r == this) {
            this.busy = false;
            if (var1 != null) {
               LocalPresets.invalidate();
               this.parent.showImported(var1, var2);
               this.field_146297_k.func_147108_a(this.parent);
            } else {
               this.status = var3 == null ? "Імпорт не вдався." : var3;
               this.layout();
            }
         }
      });
   }

   private void line(String var1, int var2, int var3) {
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, this.w - 18), this.x + 9, this.y + var2, var3);
   }

   public void func_73863_a(int var1, int var2, float var3) {
      func_73734_a(0, 0, this.field_146294_l, this.field_146295_m, UiTheme.BG_BACKDROP);
      UiTheme.drawPanel(this.x, this.y, this.w, 224, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.line("Імпорт у пресети", 11, UiTheme.TEXT_PRIMARY);
      this.line("Пряме посилання на файл (HTTPS)", 64, UiTheme.TEXT_DIM);
      this.line("Відкриється перегляд, поточна схема не зміниться.", 102, UiTheme.TEXT_PRIMARY);
      this.line("Для GTNH шукай файли Minecraft Java 1.7.10.", 116, UiTheme.TEXT_DIM);
      this.line("Сайти зі схемами · відкриються у браузері", 131, UiTheme.TEXT_PRIMARY);
      if (this.url != null) {
         this.url.func_146194_f();
      }

      this.line(this.status.isEmpty() ? "Нові схеми можуть потребувати адаптації блоків." : this.status, 190, UiTheme.ACCENT_CYAN);
      if (!this.status.isEmpty() && this.status.contains("https://")) {
         this.line("Якщо URL не видно повністю, знайди сайт за назвою.", 206, UiTheme.TEXT_DIM);
      }

      super.func_73863_a(var1, var2, var3);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (!this.busy && this.url != null) {
         this.url.func_146192_a(var1, var2, var3);
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (!this.busy && this.url != null) {
         this.url.func_146201_a(var1, var2);
      }
   }

   public void func_73876_c() {
      if (this.url != null) {
         this.url.func_146178_a();
      }
   }

   public void func_146281_b() {
      this.closed = true;
      Keyboard.enableRepeatEvents(false);
   }

   public boolean func_73868_f() {
      return false;
   }
}
