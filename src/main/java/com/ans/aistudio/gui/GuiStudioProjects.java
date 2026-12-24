package com.ans.aistudio.gui;

import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioProjects;
import com.ans.aistudio.editor.SchematicDiff;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public final class GuiStudioProjects extends GuiScreen {
   private final GuiScreen parent;
   private StudioProjects store;
   private List<StudioProjects.Project> all = new ArrayList<>();
   private List<StudioProjects.Project> filtered = new ArrayList<>();
   private List<String> versions = new ArrayList<>();
   private List<Entry<String, Integer>> materials = new ArrayList<>();
   private StudioProjects.Project project;
   private StudioProjects.Version info;
   private Set<String> missingBlocks = Collections.emptySet();
   private int fieldStep = 25;
   private String selected;
   private SchematicDiff.DiffResult diff;
   private GuiTextField search;
   private GuiTextField[] fields;
   private String find = "";
   private String status = "Створіть проєкт або виберіть папку / версію";
   private int mode = 0;
   private int page = 0;
   private int rowCount = 5;
   private int x;
   private int w;
   private int body = 52;
   private volatile Runnable completed;
   private volatile boolean busy;
   private static final String[] FIELD_NAMES = new String[]{"Назва", "Папка", "Теги", "Нотатки", "Бюджет блоків (0 = без ліміту)"};

   public GuiStudioProjects(GuiScreen var1) {
      this.parent = var1;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (this.store == null) {
         this.store = new StudioProjects(new File(this.mc.mcDataDir, "ans-studio-projects").toPath());
         this.refresh();
      }

      this.rebuild();
   }

   private void refresh() {
      try {
         this.all = this.store.list();
      } catch (IOException var2) {
         this.status = var2.getMessage();
      }
   }

   private void navigate(int var1) {
      this.mode = var1;
      this.page = 0;
      this.rebuild();
   }

   private DarkPurpleStyle.StyledButton add(int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
      DarkPurpleStyle.StyledButton var8 = new DarkPurpleStyle.StyledButton(var1, var2, var3, Math.max(1, var4), var5, var6, var7);
      this.buttonList.add(var8);
      var8.enabled = !this.busy;
      return var8;
   }

   private void rebuild() {
      this.x = 9;
      this.w = this.width - 18;
      this.rowCount = Math.max(1, (this.height - this.body - 70) / 19);
      this.buttonList.clear();
      if (this.mode == 0) {
         this.search = new GuiTextField(this.fontRendererObj, this.x + 4, 31, this.w - 102, 18);
         this.search.setMaxStringLength(128);
         this.search.setText(this.find);
         this.add(1, this.x + this.w - 94, 30, 94, 20, "+ Проєкт", true);
         this.filtered.clear();
         String var1 = this.find.toLowerCase(Locale.ROOT);

         for (StudioProjects.Project var3 : this.all) {
            if ((var3.name + " " + var3.folder + " " + var3.tags).toLowerCase(Locale.ROOT).contains(var1)) {
               this.filtered.add(var3);
            }
         }

         this.clampPage(this.filtered.size());

         for (int var7 = 0; var7 < this.rowCount && this.page * this.rowCount + var7 < this.filtered.size(); var7++) {
            StudioProjects.Project var10 = this.filtered.get(this.page * this.rowCount + var7);
            this.add(100 + var7, this.x + 4, this.body + var7 * 19, this.w - 8, 17, var10.folder + " / " + var10.name + "  #" + var10.tags, false);
         }

         this.pagination(this.filtered.size());
      } else {
         if (this.mode == 1) {
            this.fields = new GuiTextField[5];
            String[] var6 = this.project == null
               ? new String[]{ClientProxy.getActiveDocument().getName(), "Основні", "", "", "0"}
               : new String[]{this.project.name, this.project.folder, this.project.tags, this.project.notes, Integer.toString(this.project.budget)};
            this.fieldStep = Math.max(18, Math.min(25, (this.height - 82) / 5));

            for (int var9 = 0; var9 < 5; var9++) {
               int var12 = this.body - 15 + var9 * this.fieldStep;
               this.fields[var9] = new GuiTextField(this.fontRendererObj, this.x + this.w / 3 + 4, var12, this.w * 2 / 3 - 8, 19);
               this.fields[var9].setMaxStringLength(var9 == 3 ? 1000 : (var9 == 2 ? 160 : (var9 == 4 ? 8 : 100)));
               this.fields[var9].setText(var6[var9]);
            }

            this.add(2, this.x + this.w - 118, this.height - 23, 118, 19, this.project == null ? "Створити" : "Зберегти метадані", true);
            this.add(3, this.x, this.height - 23, 66, 19, "Назад", false);
            return;
         }

         if (this.mode == 2) {
            int var4 = (this.w - 9) / 4;
            this.add(4, this.x, 29, var4, 19, "Метадані", false);
            this.add(5, this.x + var4 + 3, 29, var4, 19, "+ Версія", true);
            this.add(6, this.x + (var4 + 3) * 2, 29, var4, 19, "Матеріали", false).enabled = this.info != null && !this.busy;
            this.add(7, this.x + (var4 + 3) * 3, 29, var4, 19, "Залежності", false).enabled = this.info != null && !this.busy;
            this.clampPage(this.versions.size());

            for (int var8 = 0; var8 < this.rowCount && this.page * this.rowCount + var8 < this.versions.size(); var8++) {
               String var11 = this.versions.get(this.page * this.rowCount + var8);
               this.add(
                  200 + var8,
                  this.x + 4,
                  this.body + var8 * 19,
                  this.w - 8,
                  17,
                  this.versionLabel(var11, this.info != null && var11.equals(this.info.id) ? this.info.name : ""),
                  var11.equals(this.selected)
               );
            }

            this.pagination(this.versions.size());
            this.add(8, this.x + 72, this.height - 23, Math.max(55, (this.w - 80) / 3), 19, "Відновити", true).enabled = this.info != null
               && !this.busy;
            this.add(9, this.x + 72 + Math.max(55, (this.w - 80) / 3) + 3, this.height - 23, Math.max(55, (this.w - 80) / 3), 19, "Порівняти", false).enabled = this.info
                  != null
               && !this.busy;
            this.add(10, this.x + this.w - Math.max(55, (this.w - 80) / 3), this.height - 23, Math.max(55, (this.w - 80) / 3), 19, "3D-різниця", false).enabled = this.diff
                  != null
               && !this.busy;
         } else if (this.mode == 3 || this.mode == 4) {
            List var5 = this.inspectorRows();
            this.clampPage(var5.size());
            this.pagination(var5.size());
            if (this.mode == 3) {
               this.add(11, this.x + this.w - 110, this.height - 23, 110, 19, "Копіювати BOM", false).enabled = !this.busy;
            }
         }
      }

      this.add(3, this.x, this.height - 23, 66, 19, "Назад", false);
   }

   private void clampPage(int var1) {
      this.page = Math.max(0, Math.min(this.page, Math.max(0, (var1 - 1) / this.rowCount)));
   }

   private void pagination(int var1) {
      int var2 = this.height - 63;
      this.add(20, this.x, var2, 36, 17, "‹", false).enabled = this.page > 0 && !this.busy;
      this.add(21, this.x + 40, var2, 36, 17, "›", false).enabled = (this.page + 1) * this.rowCount < var1 && !this.busy;
   }

   private String versionLabel(String var1, String var2) {
      try {
         return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(Long.parseLong(var1.substring(0, 13)))) + "  " + var1.substring(14) + " " + var2;
      } catch (Exception var4) {
         return var1;
      }
   }

   private List<String> inspectorRows() {
      ArrayList var1 = new ArrayList();
      if (this.info == null) {
         return var1;
      } else {
         if (this.mode == 3) {
            for (Entry var3 : this.materials) {
               if (!((String)var3.getKey()).equals("minecraft:air")) {
                  var1.add(
                     (String)var3.getKey()
                        + "  — "
                        + var3.getValue()
                        + " бл. ("
                        + (Integer)var3.getValue() / 64
                        + "×64 + "
                        + (Integer)var3.getValue() % 64
                        + ")"
                  );
               }
            }
         } else {
            Set<String> var5 = this.missingBlocks;

            for (String var4 : this.info.dependencies) {
               var1.add("Мод: " + var4);
            }

            for (String var8 : var5) {
               var1.add("ВІДСУТНІЙ: " + var8);
            }

            if (var1.isEmpty()) {
               var1.add("Лише стандартні блоки Minecraft");
            }
         }

         return var1;
      }
   }

   private void async(GuiStudioProjects.Job var1) {
      if (!this.busy) {
         this.busy = true;
         this.status = "Обробка…";
         this.rebuild();
         Thread var2 = new Thread(() -> {
            try {
               this.completed = var1.run();
            } catch (Exception var3) {
               this.completed = () -> this.status = "Помилка: " + (var3.getMessage() == null ? var3.getClass().getSimpleName() : var3.getMessage());
            }
         }, "ANS-ProjectIO");
         var2.setDaemon(true);
         var2.start();
      }
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.search != null) {
         this.search.updateCursorCounter();
      }

      if (this.fields != null) {
         for (GuiTextField var4 : this.fields) {
            var4.updateCursorCounter();
         }
      }

      Runnable var5 = this.completed;
      if (var5 != null) {
         this.completed = null;
         this.busy = false;
         var5.run();
         this.rebuild();
      }
   }

   private void selectProject(StudioProjects.Project var1) {
      this.project = var1;
      this.selected = null;
      this.info = null;
      this.diff = null;

      try {
         this.versions = this.store.versions(var1.id);
      } catch (IOException var3) {
         this.status = var3.getMessage();
         this.versions = new ArrayList<>();
      }

      this.status = "Версій: " + this.versions.size() + " / 64";
      this.navigate(2);
   }

   private void loadInfo(String var1) {
      String var2 = this.project.id;
      this.selected = var1;
      this.info = null;
      this.diff = null;
      this.async(() -> {
         StudioProjects.Version var3 = this.store.info(var2, var1);
         Set var4 = var3.missingBlocks();
         return () -> {
            this.info = var3;
            this.missingBlocks = var4;
            this.materials = new ArrayList<>(var3.materials.entrySet());
            this.materials.sort((var0, var1xxx) -> Integer.compare(var1xxx.getValue(), var0.getValue()));
            this.status = var3.w + "×" + var3.h + "×" + var3.l + " | " + var3.solid + " блоків";
         };
      });
   }

   private void saveForm() {
      String[] var1 = new String[5];

      for (int var2 = 0; var2 < 5; var2++) {
         var1[var2] = this.fields[var2].getText();
      }

      int var8;
      try {
         var8 = Integer.parseInt(var1[4].trim());
         if (var8 < 0 || var8 > 2097152) {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException var7) {
         this.status = "Бюджет 0–2097152";
         return;
      }

      StudioProjects.Project var3 = this.project;
      StudioDocument var4 = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot var5 = var3 == null ? var4.createSnapshot() : null;
      String var6 = var4.getName();
      this.async(() -> {
         StudioProjects.Project var6x;
         if (var3 == null) {
            var6x = this.store.create(var1[0], var1[1], var1[2], var1[3], var8);
            this.store.saveVersion(var6x, var6, var5);
         } else {
            var3.name = var1[0];
            var3.folder = var1[1];
            var3.tags = var1[2];
            var3.notes = var1[3];
            var3.budget = var8;
            this.store.saveMeta(var3);
            var6x = var3;
         }

         return () -> {
            this.refresh();
            this.selectProject(var6x);
            if (!this.versions.isEmpty()) {
               this.loadInfo(this.versions.get(0));
            }
         };
      });
   }

   private void saveVersion() {
      StudioDocument var1 = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot var2 = var1.createSnapshot();
      String var3 = var1.getName();
      StudioProjects.Project var4 = this.project;
      this.async(() -> {
         String var4x = this.store.saveVersion(var4, var3, var2);
         return () -> {
            this.selectProject(var4);
            this.loadInfo(var4x);
         };
      });
   }

   private void restore(boolean var1) {
      String var2 = this.project.id;
      String var3 = this.selected;
      StudioDocument var4 = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot var5 = var1 ? var4.createSnapshot() : null;
      String var6 = var4.getName();
      this.async(() -> {
         StudioDocument var7 = this.store.read(var2, var3);
         if (var1) {
            StudioDocument var8 = new StudioDocument(var6, var5.width, var5.height, var5.length);
            var8.restoreSnapshot(var5);
            SchematicDiff.DiffResult var9 = SchematicDiff.compare(var7, var8);
            return () -> {
               this.diff = var9;
               this.status = "Щодо поточної: +" + this.diff.added + "  −" + this.diff.removed + "  змінено " + this.diff.changed + "  рівні " + this.diff.same;
            };
         } else {
            return () -> {
               var4.acceptGenerated(var7);
               this.mc.displayGuiScreen(new GuiAnsStudio(var4, 0));
            };
         }
      });
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.enabled && !this.busy) {
         int var2 = var1.id;
         if (var2 >= 200 && var2 < 200 + this.rowCount) {
            int var9 = this.page * this.rowCount + var2 - 200;
            if (var9 < this.versions.size()) {
               this.loadInfo(this.versions.get(var9));
            }
         } else if (var2 >= 100 && var2 < 100 + this.rowCount) {
            int var8 = this.page * this.rowCount + var2 - 100;
            if (var8 < this.filtered.size()) {
               this.selectProject(this.filtered.get(var8));
            }
         } else {
            switch (var2) {
               case 1:
                  this.project = null;
                  this.navigate(1);
                  break;
               case 2:
                  this.saveForm();
                  break;
               case 3:
                  if (this.mode == 0) {
                     this.mc.displayGuiScreen(this.parent);
                     return;
                  }

                  if ((this.mode != 1 || this.project != null) && this.mode != 2) {
                     this.navigate(2);
                  } else {
                     this.project = null;
                     this.refresh();
                     this.navigate(0);
                  }
                  break;
               case 4:
                  this.navigate(1);
                  break;
               case 5:
                  this.saveVersion();
                  break;
               case 6:
                  this.navigate(3);
                  break;
               case 7:
                  this.navigate(4);
                  break;
               case 8:
                  this.restore(false);
                  break;
               case 9:
                  this.restore(true);
                  break;
               case 10:
                  if (this.diff != null) {
                     StudioDocument var7 = ClientProxy.getActiveDocument();
                     var7.acceptGenerated(this.diff.document);
                     this.mc.displayGuiScreen(new GuiAnsStudio(var7, 0));
                  }
                  break;
               case 11:
                  try {
                     StringBuilder var3 = new StringBuilder(this.info.name + "\n");

                     for (String var5 : this.inspectorRows()) {
                        var3.append(var5).append('\n');
                     }

                     Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(var3.toString()), null);
                     this.status = "Скопійовано BOM";
                  } catch (Exception var6) {
                     this.status = "Буфер обміну недоступний";
                  }
               case 12:
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
               case 19:
               default:
                  break;
               case 20:
                  this.page--;
                  this.rebuild();
                  break;
               case 21:
                  this.page++;
                  this.rebuild();
            }
         }
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         if (!this.busy) {
            if (this.mode == 0) {
               this.mc.displayGuiScreen(this.parent);
            } else if (this.mode != 2 && (this.mode != 1 || this.project != null)) {
               this.navigate(2);
            } else {
               this.project = null;
               this.navigate(0);
            }
         }
      } else if (!this.busy) {
         if (this.mode == 0 && this.search != null && this.search.textboxKeyTyped(var1, var2)) {
            this.find = this.search.getText();
            int var7 = this.search.getCursorPosition();
            this.page = 0;
            this.rebuild();
            this.search.setFocused(true);
            this.search.setCursorPosition(var7);
         } else {
            if (this.mode == 1 && this.fields != null) {
               for (GuiTextField var6 : this.fields) {
                  if (var6.textboxKeyTyped(var1, var2)) {
                     return;
                  }
               }
            }
         }
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      if (!this.busy) {
         if (this.mode == 0 && this.search != null) {
            this.search.mouseClicked(var1, var2, var3);
         }

         if (this.mode == 1 && this.fields != null) {
            for (GuiTextField var7 : this.fields) {
               var7.mouseClicked(var1, var2, var3);
            }
         }
      }

      super.mouseClicked(var1, var2, var3);
   }

   private void line(String var1, int var2, int var3, int var4, int var5) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(var1, var4), var2, var3, var5);
   }

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.x, 7, this.w, this.height - 14);
      String var4 = "ANS AI Studio / Проєкти" + (this.project != null && this.mode != 0 ? " / " + this.project.name : "");
      this.line(var4, this.x + 4, 14, this.w - 8, DarkPurpleStyle.ACCENT_GLOW);
      if (this.mode == 0 && this.search != null) {
         this.search.drawTextBox();
         if (!this.search.isFocused() && this.search.getText().isEmpty()) {
            this.line("Пошук: назва, папка, теги", this.x + 8, 36, this.w - 110, -7035976);
         }
      }

      if (this.mode == 1 && this.fields != null) {
         for (int var5 = 0; var5 < this.fields.length; var5++) {
            this.line(FIELD_NAMES[var5], this.x + 4, this.body - 15 + var5 * this.fieldStep + 5, this.w / 3 - 4, -7035976);
            this.fields[var5].drawTextBox();
         }
      }

      if ((this.mode == 3 || this.mode == 4) && this.info != null) {
         if (this.mode == 3) {
            this.line("Матеріал / кількість / умовні стаки 64", this.x + 4, 32, this.w - 8, -7035976);
         } else {
            this.line("Залежності за registry ID (не версії модів)", this.x + 4, 32, this.w - 8, -7035976);
         }

         List var7 = this.inspectorRows();

         for (int var6 = 0; var6 < this.rowCount && this.page * this.rowCount + var6 < var7.size(); var6++) {
            this.line((String)var7.get(this.page * this.rowCount + var6), this.x + 5, this.body + var6 * 19 + 3, this.w - 10, -1906448);
         }
      }

      if (this.mode != 1) {
         int var8 = this.mode == 0 ? this.filtered.size() : (this.mode == 2 ? this.versions.size() : this.inspectorRows().size());
         this.line(
            this.page + 1 + "/" + Math.max(1, (var8 + this.rowCount - 1) / this.rowCount) + "  |  " + var8,
            this.x + 84,
            this.height - 59,
            this.w - 88,
            -7035976
         );
      }

      if (this.mode == 3 && this.project != null && this.info != null) {
         this.line(
            "Бюджет: "
               + this.info.solid
               + " / "
               + (this.project.budget == 0 ? "без ліміту" : this.project.budget)
               + (this.project.budget > 0 && this.info.solid > this.project.budget ? " (перевищено " + (this.info.solid - this.project.budget) + ")" : ""),
            this.x + 5,
            this.height - 42,
            this.w - 10,
            this.project.budget > 0 && this.info.solid > this.project.budget ? -21880 : DarkPurpleStyle.ACCENT_GLOW
         );
      } else {
         this.line(this.status, this.x + 5, this.height - 42, this.w - 10, -7035976);
      }

      super.drawScreen(var1, var2, var3);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private interface Job {
      Runnable run() throws Exception;
   }
}
