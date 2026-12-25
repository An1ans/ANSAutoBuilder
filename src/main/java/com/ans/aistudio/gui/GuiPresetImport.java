package com.ans.aistudio.gui;

import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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

   static String siteUrl(int index) {
      int index2 = index - 3;
      return index2 >= 0 && index2 < SITES.length ? SITES[index2][1] : null;
   }

   GuiPresetImport(GuiPresetCatalog guiPresetCatalog) {
      this.parent = guiPresetCatalog;
   }

   public void initGui() {
      this.closed = false;
      Keyboard.enableRepeatEvents(true);
      this.layout();
   }

   private void button(int index, int index2, int index3, int index4, String text, boolean flag) {
      UiTheme.FlatButton flatButton = new UiTheme.FlatButton(
         index, this.x + index2, this.y + index3, index4, 19, this.fontRendererObj.trimStringToWidth(text, index4 - 8), UiTheme.ACCENT_CYAN
      );
      flatButton.enabled = flag;
      this.buttonList.add(flatButton);
   }

   private void layout() {
      if (this.url != null) {
         this.draft = this.url.getText();
      }

      this.w = Math.min(470, this.width - 16);
      this.x = (this.width - this.w) / 2;
      this.y = Math.max(2, (this.height - 224) / 2);
      this.buttonList.clear();
      this.button(0, this.w - 74, 6, 65, "Назад", true);
      this.button(1, 9, 38, this.w - 18, "Вибрати файл на комп’ютері", !this.busy);
      this.url = new GuiTextField(this.fontRendererObj, this.x + 10, this.y + 76, this.w - 113, 19);
      this.url.setMaxStringLength(1500);
      this.url.setText(this.draft);
      this.button(2, this.w - 99, 76, 90, "Відкрити URL", !this.busy);
      int index = (this.w - 22) / 2;

      for (int index2 = 0; index2 < SITES.length; index2++) {
         int index3 = index2 % 2;
         this.button(3 + index2, index3 == 0 ? 9 : 13 + index, 143 + 22 * (index2 / 2), index3 == 0 ? index : this.w - 22 - index, SITES[index2][0], !this.busy);
      }
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         int id2 = var1.id;
         if (id2 == 0) {
            this.mc.displayGuiScreen(this.parent);
         } else if (!this.busy) {
            String siteUrl2 = siteUrl(id2);
            if (siteUrl2 == null) {
               if (id2 == 1 || id2 == 2) {
                  String trim2 = this.url.getText().trim();
                  if (id2 == 2 && !trim2.toLowerCase(Locale.ROOT).startsWith("https://")) {
                     this.status = "Встав пряме HTTPS-посилання на файл схеми.";
                  } else {
                     File mcDataDir2 = this.mc.mcDataDir;
                     this.busy = true;
                     this.status = "Читаю файл…";
                     this.layout();
                     Thread thread = new Thread(
                        () -> {
                           try {
                              File file;
                              if (id2 == 1) {
                                 File[] file2 = new File[]{null};
                                 SwingUtilities.invokeAndWait(() -> {
                                    JFileChooser jFileChooser = new JFileChooser(new File(mcDataDir2, "schematics"));
                                    jFileChooser.setFileFilter(new FileFilter() {
                                       @Override
                                       public boolean accept(File var1) {
                                          return var1.isDirectory() || SchematicImport.supports(var1.getName());
                                       }

                                       @Override
                                       public String getDescription() {
                                          return "Minecraft blueprint (.schematic / .schem / .litematic / .nbt)";
                                       }
                                    });
                                    if (jFileChooser.showOpenDialog(null) == 0) {
                                       file2[0] = jFileChooser.getSelectedFile();
                                    }
                                 });
                                 file = file2[0];
                              } else {
                                 file = SchematicDownload.download(trim2, new File(mcDataDir2, "ans-studio-imports"));
                              }

                              if (file == null) {
                                 this.finish(null, null, "Файл не вибрано.");
                                 return;
                              }

                              SchematicImport.Result read2 = SchematicImport.read(file);
                              this.finish(read2, file.getName(), null);
                           } catch (Exception exception) {
                              this.finish(
                                 null,
                                 null,
                                 "Не вдалося відкрити файл: " + (exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage())
                              );
                           }
                        },
                        "ANS Preset Import"
                     );
                     thread.setDaemon(true);
                     thread.start();
                  }
               }
            } else {
               try {
                  if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Action.BROWSE)) {
                     throw new IOException();
                  }

                  Desktop.getDesktop().browse(URI.create(siteUrl2));
               } catch (Exception exception2) {
                  this.status = "Не вдалося відкрити браузер. " + siteUrl2;
               }
            }
         }
      }
   }

   private void finish(SchematicImport.Result result, String text, String text2) {
      this.mc.func_152344_a(() -> {
         if (!this.closed && this.mc.currentScreen == this) {
            this.busy = false;
            if (result != null) {
               LocalPresets.invalidate();
               this.parent.showImported(result, text);
               this.mc.displayGuiScreen(this.parent);
            } else {
               this.status = text2 == null ? "Імпорт не вдався." : text2;
               this.layout();
            }
         }
      });
   }

   private void line(String text, int index, int index2) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text, this.w - 18), this.x + 9, this.y + index, index2);
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.backdrop(this.width, this.height);
      UiTheme.drawPanel(this.x, this.y, this.w, 224, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.line("Імпорт у пресети", 11, UiTheme.TEXT_PRIMARY);
      this.line("Пряме посилання на файл (HTTPS)", 64, UiTheme.TEXT_DIM);
      this.line("Відкриється перегляд, поточна схема не зміниться.", 102, UiTheme.TEXT_PRIMARY);
      this.line("Для GTNH шукай файли Minecraft Java 1.7.10.", 116, UiTheme.TEXT_DIM);
      this.line("Сайти зі схемами · відкриються у браузері", 131, UiTheme.TEXT_PRIMARY);
      if (this.url != null) {
         DarkPurpleStyle.field(this.url);
      }

      this.line(this.status.isEmpty() ? "Нові схеми можуть потребувати адаптації блоків." : this.status, 190, UiTheme.ACCENT_CYAN);
      if (!this.status.isEmpty() && this.status.contains("https://")) {
         this.line("Якщо URL не видно повністю, знайди сайт за назвою.", 206, UiTheme.TEXT_DIM);
      }

      super.drawScreen(index, index2, scale);
   }

   protected void mouseClicked(int index, int index2, int index3) {
      super.mouseClicked(index, index2, index3);
      if (!this.busy && this.url != null) {
         this.url.mouseClicked(index, index2, index3);
      }
   }

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (!this.busy && this.url != null) {
         this.url.textboxKeyTyped(ch, index);
      }
   }

   public void updateScreen() {
      if (this.url != null) {
         this.url.updateCursorCounter();
      }
   }

   public void onGuiClosed() {
      this.closed = true;
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
