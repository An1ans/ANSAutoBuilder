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

   public GuiStudioProjects(GuiScreen guiScreen) {
      this.parent = guiScreen;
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
      } catch (IOException ioException) {
         this.status = ioException.getMessage();
      }
   }

   private void navigate(int index) {
      this.mode = index;
      this.page = 0;
      this.rebuild();
   }

   private DarkPurpleStyle.StyledButton add(int index, int index2, int index3, int index4, int index5, String text2, boolean flag) {
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(index, index2, index3, Math.max(1, index4), index5, text2, flag);
      this.buttonList.add(styledButton);
      styledButton.enabled = !this.busy;
      return styledButton;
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
         String lowerCase = this.find.toLowerCase(Locale.ROOT);

         for (StudioProjects.Project project2 : this.all) {
            if ((project2.name + " " + project2.folder + " " + project2.tags).toLowerCase(Locale.ROOT).contains(lowerCase)) {
               this.filtered.add(project2);
            }
         }

         this.clampPage(this.filtered.size());

         for (int index2 = 0; index2 < this.rowCount && this.page * this.rowCount + index2 < this.filtered.size(); index2++) {
            StudioProjects.Project get2 = this.filtered.get(this.page * this.rowCount + index2);
            this.add(100 + index2, this.x + 4, this.body + index2 * 19, this.w - 8, 17, get2.folder + " / " + get2.name + "  #" + get2.tags, false);
         }

         this.pagination(this.filtered.size());
      } else {
         if (this.mode == 1) {
            this.fields = new GuiTextField[5];
            String[] textArray = this.project == null
               ? new String[]{ClientProxy.getActiveDocument().getName(), "Основні", "", "", "0"}
               : new String[]{this.project.name, this.project.folder, this.project.tags, this.project.notes, Integer.toString(this.project.budget)};
            this.fieldStep = Math.max(18, Math.min(25, (this.height - 82) / 5));

            for (int index4 = 0; index4 < 5; index4++) {
               int index5 = this.body - 15 + index4 * this.fieldStep;
               this.fields[index4] = new GuiTextField(this.fontRendererObj, this.x + this.w / 3 + 4, index5, this.w * 2 / 3 - 8, 19);
               this.fields[index4].setMaxStringLength(index4 == 3 ? 1000 : (index4 == 2 ? 160 : (index4 == 4 ? 8 : 100)));
               this.fields[index4].setText(textArray[index4]);
            }

            this.add(2, this.x + this.w - 118, this.height - 23, 118, 19, this.project == null ? "Створити" : "Зберегти метадані", true);
            this.add(3, this.x, this.height - 23, 66, 19, "Назад", false);
            return;
         }

         if (this.mode == 2) {
            int index = (this.w - 9) / 4;
            this.add(4, this.x, 29, index, 19, "Метадані", false);
            this.add(5, this.x + index + 3, 29, index, 19, "+ Версія", true);
            this.add(6, this.x + (index + 3) * 2, 29, index, 19, "Матеріали", false).enabled = this.info != null && !this.busy;
            this.add(7, this.x + (index + 3) * 3, 29, index, 19, "Залежності", false).enabled = this.info != null && !this.busy;
            this.clampPage(this.versions.size());

            for (int index3 = 0; index3 < this.rowCount && this.page * this.rowCount + index3 < this.versions.size(); index3++) {
               String get3 = this.versions.get(this.page * this.rowCount + index3);
               this.add(
                  200 + index3,
                  this.x + 4,
                  this.body + index3 * 19,
                  this.w - 8,
                  17,
                  this.versionLabel(get3, this.info != null && get3.equals(this.info.id) ? this.info.name : ""),
                  get3.equals(this.selected)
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
            List inspectorRows2 = this.inspectorRows();
            this.clampPage(inspectorRows2.size());
            this.pagination(inspectorRows2.size());
            if (this.mode == 3) {
               this.add(11, this.x + this.w - 110, this.height - 23, 110, 19, "Копіювати BOM", false).enabled = !this.busy;
            }
         }
      }

      this.add(3, this.x, this.height - 23, 66, 19, "Назад", false);
   }

   private void clampPage(int index) {
      this.page = Math.max(0, Math.min(this.page, Math.max(0, (index - 1) / this.rowCount)));
   }

   private void pagination(int index) {
      int index2 = this.height - 63;
      this.add(20, this.x, index2, 36, 17, "‹", false).enabled = this.page > 0 && !this.busy;
      this.add(21, this.x + 40, index2, 36, 17, "›", false).enabled = (this.page + 1) * this.rowCount < index && !this.busy;
   }

   private String versionLabel(String text2, String text3) {
      try {
         return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(Long.parseLong(text2.substring(0, 13)))) + "  " + text2.substring(14) + " " + text3;
      } catch (Exception exception) {
         return text2;
      }
   }

   private List<String> inspectorRows() {
      ArrayList arrayList = new ArrayList();
      if (this.info == null) {
         return arrayList;
      } else {
         if (this.mode == 3) {
            for (Entry entry : this.materials) {
               if (!((String)entry.getKey()).equals("minecraft:air")) {
                  arrayList.add(
                     (String)entry.getKey()
                        + "  — "
                        + entry.getValue()
                        + " бл. ("
                        + (Integer)entry.getValue() / 64
                        + "×64 + "
                        + (Integer)entry.getValue() % 64
                        + ")"
                  );
               }
            }
         } else {
            Set<String> missingBlocks2 = this.missingBlocks;

            for (String text2 : this.info.dependencies) {
               arrayList.add("Мод: " + text2);
            }

            for (String text3 : missingBlocks2) {
               arrayList.add("ВІДСУТНІЙ: " + text3);
            }

            if (arrayList.isEmpty()) {
               arrayList.add("Лише стандартні блоки Minecraft");
            }
         }

         return arrayList;
      }
   }

   private void async(GuiStudioProjects.Job job) {
      if (!this.busy) {
         this.busy = true;
         this.status = "Обробка…";
         this.rebuild();
         Thread thread = new Thread(() -> {
            try {
               this.completed = job.run();
            } catch (Exception exception) {
               this.completed = () -> this.status = "Помилка: " + (exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
            }
         }, "ANS-ProjectIO");
         thread.setDaemon(true);
         thread.start();
      }
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.search != null) {
         this.search.updateCursorCounter();
      }

      if (this.fields != null) {
         for (GuiTextField guiTextField : this.fields) {
            guiTextField.updateCursorCounter();
         }
      }

      Runnable completed2 = this.completed;
      if (completed2 != null) {
         this.completed = null;
         this.busy = false;
         completed2.run();
         this.rebuild();
      }
   }

   private void selectProject(StudioProjects.Project project2) {
      this.project = project2;
      this.selected = null;
      this.info = null;
      this.diff = null;

      try {
         this.versions = this.store.versions(project2.id);
      } catch (IOException ioException) {
         this.status = ioException.getMessage();
         this.versions = new ArrayList<>();
      }

      this.status = "Версій: " + this.versions.size() + " / 64";
      this.navigate(2);
   }

   private void loadInfo(String text2) {
      String id2 = this.project.id;
      this.selected = text2;
      this.info = null;
      this.diff = null;
      this.async(() -> {
         StudioProjects.Version info2 = this.store.info(id2, text2);
         Set missingBlocks2 = info2.missingBlocks();
         return () -> {
            this.info = info2;
            this.missingBlocks = missingBlocks2;
            this.materials = new ArrayList<>(info2.materials.entrySet());
            this.materials.sort((value, value2) -> Integer.compare(value2.getValue(), value.getValue()));
            this.status = info2.w + "×" + info2.h + "×" + info2.l + " | " + info2.solid + " блоків";
         };
      });
   }

   private void saveForm() {
      String[] string = new String[5];

      for (int index = 0; index < 5; index++) {
         string[index] = this.fields[index].getText();
      }

      int index2;
      try {
         index2 = Integer.parseInt(string[4].trim());
         if (index2 < 0 || index2 > 2097152) {
            throw new NumberFormatException();
         }
      } catch (NumberFormatException numberFormatException) {
         this.status = "Бюджет 0–2097152";
         return;
      }

      StudioProjects.Project project2 = this.project;
      StudioDocument activeDocument = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot snapshot = project2 == null ? activeDocument.createSnapshot() : null;
      String name2 = activeDocument.getName();
      this.async(() -> {
         StudioProjects.Project project3;
         if (project2 == null) {
            project3 = this.store.create(string[0], string[1], string[2], string[3], index2);
            this.store.saveVersion(project3, name2, snapshot);
         } else {
            project2.name = string[0];
            project2.folder = string[1];
            project2.tags = string[2];
            project2.notes = string[3];
            project2.budget = index2;
            this.store.saveMeta(project2);
            project3 = project2;
         }

         return () -> {
            this.refresh();
            this.selectProject(project3);
            if (!this.versions.isEmpty()) {
               this.loadInfo(this.versions.get(0));
            }
         };
      });
   }

   private void saveVersion() {
      StudioDocument activeDocument = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot snapshot = activeDocument.createSnapshot();
      String name2 = activeDocument.getName();
      StudioProjects.Project project2 = this.project;
      this.async(() -> {
         String saveVersion2 = this.store.saveVersion(project2, name2, snapshot);
         return () -> {
            this.selectProject(project2);
            this.loadInfo(saveVersion2);
         };
      });
   }

   private void restore(boolean flag) {
      String id2 = this.project.id;
      String selected2 = this.selected;
      StudioDocument activeDocument = ClientProxy.getActiveDocument();
      StudioDocument.Snapshot snapshot = flag ? activeDocument.createSnapshot() : null;
      String name2 = activeDocument.getName();
      this.async(() -> {
         StudioDocument read2 = this.store.read(id2, selected2);
         if (flag) {
            StudioDocument studioDocument = new StudioDocument(name2, snapshot.width, snapshot.height, snapshot.length);
            studioDocument.restoreSnapshot(snapshot);
            SchematicDiff.DiffResult compare2 = SchematicDiff.compare(read2, studioDocument);
            return () -> {
               this.diff = compare2;
               this.status = "Щодо поточної: +" + this.diff.added + "  −" + this.diff.removed + "  змінено " + this.diff.changed + "  рівні " + this.diff.same;
            };
         } else {
            return () -> {
               activeDocument.acceptGenerated(read2);
               this.mc.displayGuiScreen(new GuiAnsStudio(activeDocument, 0));
            };
         }
      });
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled && !this.busy) {
         int id2 = guiButton.id;
         if (id2 >= 200 && id2 < 200 + this.rowCount) {
            int index2 = this.page * this.rowCount + id2 - 200;
            if (index2 < this.versions.size()) {
               this.loadInfo(this.versions.get(index2));
            }
         } else if (id2 >= 100 && id2 < 100 + this.rowCount) {
            int index = this.page * this.rowCount + id2 - 100;
            if (index < this.filtered.size()) {
               this.selectProject(this.filtered.get(index));
            }
         } else {
            switch (id2) {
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
                     StudioDocument activeDocument = ClientProxy.getActiveDocument();
                     activeDocument.acceptGenerated(this.diff.document);
                     this.mc.displayGuiScreen(new GuiAnsStudio(activeDocument, 0));
                  }
                  break;
               case 11:
                  try {
                     StringBuilder stringBuilder = new StringBuilder(this.info.name + "\n");

                     for (String text2 : this.inspectorRows()) {
                        stringBuilder.append(text2).append('\n');
                     }

                     Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(stringBuilder.toString()), null);
                     this.status = "Скопійовано BOM";
                  } catch (Exception exception) {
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

   protected void keyTyped(char ch, int index) {
      if (index == 1) {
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
         if (this.mode == 0 && this.search != null && this.search.textboxKeyTyped(ch, index)) {
            this.find = this.search.getText();
            int cursorPosition = this.search.getCursorPosition();
            this.page = 0;
            this.rebuild();
            this.search.setFocused(true);
            this.search.setCursorPosition(cursorPosition);
         } else {
            if (this.mode == 1 && this.fields != null) {
               for (GuiTextField guiTextField : this.fields) {
                  if (guiTextField.textboxKeyTyped(ch, index)) {
                     return;
                  }
               }
            }
         }
      }
   }

   protected void mouseClicked(int index, int index2, int index3) {
      if (!this.busy) {
         if (this.mode == 0 && this.search != null) {
            this.search.mouseClicked(index, index2, index3);
         }

         if (this.mode == 1 && this.fields != null) {
            for (GuiTextField guiTextField : this.fields) {
               guiTextField.mouseClicked(index, index2, index3);
            }
         }
      }

      super.mouseClicked(index, index2, index3);
   }

   private void line(String text2, int index, int index2, int index3, int index4) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, index3), index, index2, index4);
   }

   public void drawScreen(int index, int index2, float scale) {
      DarkPurpleStyle.drawOrnatePanel(this.x - 6, 6, this.w + 12, this.height - 9);
      String text2 = "ANS AI Studio / Проєкти" + (this.project != null && this.mode != 0 ? " / " + this.project.name : "");
      this.line(text2, this.x + 4, 14, this.w - 8, DarkPurpleStyle.ACCENT_GLOW);
      if (this.mode == 0 && this.search != null) {
         DarkPurpleStyle.field(this.search);
         if (!this.search.isFocused() && this.search.getText().isEmpty()) {
            this.line("Пошук: назва, папка, теги", this.x + 8, 36, this.w - 110, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      if (this.mode == 1 && this.fields != null) {
         for (int index3 = 0; index3 < this.fields.length; index3++) {
            this.line(FIELD_NAMES[index3], this.x + 4, this.body - 15 + index3 * this.fieldStep + 5, this.w / 3 - 4, DarkPurpleStyle.TEXT_MUTED);
            DarkPurpleStyle.field(this.fields[index3]);
         }
      }

      if ((this.mode == 3 || this.mode == 4) && this.info != null) {
         if (this.mode == 3) {
            this.line("Матеріал / кількість / умовні стаки 64", this.x + 4, 32, this.w - 8, DarkPurpleStyle.TEXT_MUTED);
         } else {
            this.line("Залежності за registry ID (не версії модів)", this.x + 4, 32, this.w - 8, DarkPurpleStyle.TEXT_MUTED);
         }

         List inspectorRows2 = this.inspectorRows();

         for (int index4 = 0; index4 < this.rowCount && this.page * this.rowCount + index4 < inspectorRows2.size(); index4++) {
            this.line((String)inspectorRows2.get(this.page * this.rowCount + index4), this.x + 5, this.body + index4 * 19 + 3, this.w - 10, DarkPurpleStyle.TEXT_PRIMARY);
         }
      }

      if (this.mode != 1) {
         int index5 = this.mode == 0 ? this.filtered.size() : (this.mode == 2 ? this.versions.size() : this.inspectorRows().size());
         this.line(
            this.page + 1 + "/" + Math.max(1, (index5 + this.rowCount - 1) / this.rowCount) + "  |  " + index5,
            this.x + 84,
            this.height - 59,
            this.w - 88,
            DarkPurpleStyle.TEXT_MUTED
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
         this.line(this.status, this.x + 5, this.height - 42, this.w - 10, DarkPurpleStyle.TEXT_MUTED);
      }

      super.drawScreen(index, index2, scale);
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
