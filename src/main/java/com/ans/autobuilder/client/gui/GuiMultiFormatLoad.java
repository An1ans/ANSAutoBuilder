package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.format.MultiFormatLoader;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiMultiFormatLoad extends GuiScreen {
   private static final int ROW_H = 20;
   private final GuiScreen parentScreen;
   private final List<GuiMultiFormatLoad.FileEntry> allFiles = new ArrayList<>();
   private final List<GuiMultiFormatLoad.FileEntry> files = new ArrayList<>();
   private int selectedIndex = -1;
   private int scrollOffset = 0;
   private long lastClickTime = 0L;
   private int lastClickedIndex = -1;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private DarkPurpleStyle.StyledButton btnLoad;
   private DarkPurpleStyle.StyledButton btnPublish;
   private DarkPurpleStyle.StyledButton btnRename;
   private DarkPurpleStyle.StyledButton btnDelete;
   private DarkPurpleStyle.StyledButton btnConfirmRename;
   private DarkPurpleStyle.StyledButton btnCancelRename;
   private GuiTextField tfSearch;
   private GuiTextField tfRename;
   private String searchQuery = "";
   private boolean renameMode = false;
   private boolean confirmDelete = false;
   private String errorMessage = null;
   private GuiMultiFormatLoad.SortMode sortMode = GuiMultiFormatLoad.SortMode.NAME;
   private boolean sortAsc = true;
   private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd.MM.yyyy HH:mm");
   private static final Map<String, GuiMultiFormatLoad.PreviewData> PREVIEW_CACHE = Collections.synchronizedMap(
      new LinkedHashMap<String, GuiMultiFormatLoad.PreviewData>(24, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<String, GuiMultiFormatLoad.PreviewData> var1) {
            return this.size() > 24;
         }
      }
   );
   private static final Set<String> LOADING_KEYS = Collections.synchronizedSet(new HashSet<>());
   public static final ExecutorService PREVIEW_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
      @Override
      public Thread newThread(Runnable var1) {
         Thread var2 = new Thread(var1, "ANS-PreviewLoader");
         var2.setDaemon(true);
         return var2;
      }
   });
   public static final GuiMultiFormatLoad.PreviewData LOADING_SENTINEL = new GuiMultiFormatLoad.PreviewData(
      0, 0, 0, 0, 0.5F, new GuiMultiFormatLoad.BlockVoxel[0], null
   );
   private int cachedScaleFactor = 1;
   private static final int BTN_LOAD = 1;
   private static final int BTN_RENAME = 2;
   private static final int BTN_DELETE = 3;
   private static final int BTN_BACK = 4;
   private static final int BTN_CONFIRM_RENAME = 5;
   private static final int BTN_CANCEL_RENAME = 6;
   private static final int BTN_OPEN_FOLDER = 7;
   private static final int BTN_SCAN_DOWNLOADS = 8;
   private static final int BTN_PUBLIC_SCHEMS = 9;
   private static final int BTN_PUBLISH = 10;

   public GuiMultiFormatLoad(GuiScreen var1) {
      this.parentScreen = var1;
      this.scanSchematicsDir();
   }

   public void refreshFiles() {
      this.scanSchematicsDir();
      if (this.btnLoad != null) {
         this.updateButtonsState();
      }
   }

   private void scanSchematicsDir() {
      this.allFiles.clear();
      File var1 = new File(Minecraft.func_71410_x().field_71412_D, "schematics");
      if (!var1.exists()) {
         var1.mkdirs();
      }

      File[] var2 = var1.listFiles();
      if (var2 != null) {
         for (File var6 : var2) {
            if (var6.isFile()) {
               String var7 = var6.getName().toLowerCase();
               if (var7.endsWith(".schematic")
                  || var7.endsWith(".schem")
                  || var7.endsWith(".litematic")
                  || var7.endsWith(".nbt")
                  || var7.endsWith(".schemplus")
                  || var7.endsWith(".bp")) {
                  long var8 = var6.lastModified();

                  try {
                     BasicFileAttributes var10 = Files.readAttributes(var6.toPath(), BasicFileAttributes.class);
                     if (var10.creationTime() != null && var10.creationTime().toMillis() > 0L) {
                        var8 = var10.creationTime().toMillis();
                     }
                  } catch (Throwable var11) {
                  }

                  this.allFiles
                     .add(new GuiMultiFormatLoad.FileEntry(var6, var8, DATE_FMT.format(new Date(var8)), ModConfig.getSchematicAuthor(var6.getName())));
               }
            }
         }
      }

      this.applyFilterAndSort();
   }

   private void applyFilterAndSort() {
      String var1 = this.selectedIndex >= 0 && this.selectedIndex < this.files.size() ? this.files.get(this.selectedIndex).name : null;
      this.files.clear();
      String var2 = this.searchQuery == null ? "" : this.searchQuery.trim().toLowerCase();

      for (int var3 = 0; var3 < this.allFiles.size(); var3++) {
         GuiMultiFormatLoad.FileEntry var4 = this.allFiles.get(var3);
         if (!var2.isEmpty()) {
            boolean var5 = var4.name.toLowerCase().contains(var2);
            boolean var6 = var4.takenAuthor != null && var4.takenAuthor.toLowerCase().contains(var2);
            if (!var5 && !var6) {
               continue;
            }
         }

         this.files.add(var4);
      }

      Collections.sort(this.files, new Comparator<GuiMultiFormatLoad.FileEntry>() {
         public int compare(GuiMultiFormatLoad.FileEntry var1, GuiMultiFormatLoad.FileEntry var2x) {
            int var3;
            if (GuiMultiFormatLoad.this.sortMode == GuiMultiFormatLoad.SortMode.DATE) {
               var3 = Long.compare(var1.timestamp, var2x.timestamp);
            } else if (GuiMultiFormatLoad.this.sortMode == GuiMultiFormatLoad.SortMode.TYPE) {
               var3 = var1.ext.compareToIgnoreCase(var2x.ext);
               if (var3 == 0) {
                  var3 = var1.name.compareToIgnoreCase(var2x.name);
               }
            } else {
               var3 = var1.name.compareToIgnoreCase(var2x.name);
            }

            return GuiMultiFormatLoad.this.sortAsc ? var3 : -var3;
         }
      });
      this.selectedIndex = -1;
      if (var1 != null) {
         for (int var7 = 0; var7 < this.files.size(); var7++) {
            if (this.files.get(var7).name.equals(var1)) {
               this.selectedIndex = var7;
               break;
            }
         }
      }

      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.files.size() - Math.max(1, this.visibleRows)));
      if (this.btnLoad != null) {
         this.updateButtonsState();
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.cachedScaleFactor = new ScaledResolution(this.field_146297_k, this.field_146297_k.field_71443_c, this.field_146297_k.field_71440_d).func_78325_e();
      this.panelW = Math.min(this.field_146294_l - 16, 600);
      this.panelH = Math.min(this.field_146295_m - 16, 344);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(7, this.panelX + 16, this.panelY + 35, 116, 18, "Відкрити папку", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(9, this.panelX + 138, this.panelY + 35, 130, 18, "Публічні схеми", true));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 216, this.panelY + 35, 200, 18, "Знайти в Завантаженнях", false));
      this.tfSearch = new GuiTextField(this.field_146289_q, this.panelX + 16, this.panelY + 58, 252, 16);
      this.tfSearch.func_146203_f(64);
      this.tfSearch.func_146180_a(this.searchQuery);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 90;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 138;
      this.visibleRows = Math.max(4, (this.listH - 6) / 20);
      int var1 = this.panelY + this.panelH - 32;
      this.btnLoad = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, var1, 134, 22, "Завантажити", true);
      this.btnPublish = new DarkPurpleStyle.StyledButton(10, this.panelX + 156, var1, 110, 22, "Опублікувати", false);
      this.btnRename = new DarkPurpleStyle.StyledButton(2, this.panelX + 272, var1, 106, 22, "Перейменувати", false);
      this.btnDelete = new DarkPurpleStyle.StyledButton(3, this.panelX + 384, var1, 96, 22, "Видалити", false);
      this.field_146292_n.add(this.btnLoad);
      this.field_146292_n.add(this.btnPublish);
      this.field_146292_n.add(this.btnRename);
      this.field_146292_n.add(this.btnDelete);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(4, this.panelX + this.panelW - 108, var1, 92, 22, "Назад", false));
      short var2 = 280;
      int var3 = this.panelX + (this.panelW - var2) / 2;
      int var4 = this.panelY + (this.panelH - 86) / 2;
      this.tfRename = new GuiTextField(this.field_146289_q, var3 + 14, var4 + 30, var2 - 28, 18);
      this.tfRename.func_146203_f(80);
      this.btnConfirmRename = new DarkPurpleStyle.StyledButton(5, var3 + 14, var4 + 56, 120, 20, "Зберегти", true);
      this.btnCancelRename = new DarkPurpleStyle.StyledButton(6, var3 + var2 - 134, var4 + 56, 120, 20, "Скасувати", false);
      this.field_146292_n.add(this.btnConfirmRename);
      this.field_146292_n.add(this.btnCancelRename);
      this.updateButtonsState();
   }

   private void updateButtonsState() {
      boolean var1 = this.selectedIndex >= 0 && this.selectedIndex < this.files.size();
      this.btnLoad.field_146124_l = !this.renameMode && var1;
      this.btnPublish.field_146124_l = !this.renameMode && var1;
      this.btnRename.field_146124_l = !this.renameMode && var1;
      this.btnDelete.field_146124_l = !this.renameMode && var1;
      this.btnDelete.field_146126_j = this.confirmDelete ? "§cПідтвердити?" : "Видалити";
      this.btnConfirmRename.field_146125_m = this.renameMode;
      this.btnCancelRename.field_146125_m = this.renameMode;
      this.btnLoad.field_146125_m = !this.renameMode;
      this.btnPublish.field_146125_m = !this.renameMode;
      this.btnRename.field_146125_m = !this.renameMode;
      this.btnDelete.field_146125_m = !this.renameMode;
   }

   private void toggleSort(GuiMultiFormatLoad.SortMode var1) {
      if (this.sortMode == var1) {
         this.sortAsc = !this.sortAsc;
      } else {
         this.sortMode = var1;
         this.sortAsc = var1 != GuiMultiFormatLoad.SortMode.DATE;
      }

      this.applyFilterAndSort();
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (this.renameMode) {
         this.tfRename.func_146192_a(var1, var2, var3);
      } else {
         this.tfSearch.func_146192_a(var1, var2, var3);
         if (var3 == 0 && var2 >= this.listY - 14 && var2 <= this.listY - 1) {
            if (var1 >= this.listX + 4 && var1 <= this.listX + 76) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.TYPE);
               return;
            }

            if (var1 >= this.listX + 84 && var1 <= this.listX + 300) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.NAME);
               return;
            }

            if (var1 >= this.listX + this.listW - 140 && var1 <= this.listX + this.listW) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.DATE);
               return;
            }
         }

         if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
            int var4 = (var2 - this.listY - 4) / 20;
            int var5 = this.scrollOffset + var4;
            if (var5 >= 0 && var5 < this.files.size()) {
               long var6 = System.currentTimeMillis();
               if (var5 == this.lastClickedIndex && var6 - this.lastClickTime < 350L) {
                  this.selectedIndex = var5;
                  this.loadSelectedSchematic();
                  return;
               }

               this.selectedIndex = var5;
               this.lastClickedIndex = var5;
               this.lastClickTime = var6;
               this.confirmDelete = false;
               this.updateButtonsState();
            }
         }
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.renameMode) {
         if (var2 == 28) {
            this.performRename();
         } else if (var2 == 1) {
            this.renameMode = false;
            this.updateButtonsState();
         } else {
            this.tfRename.func_146201_a(var1, var2);
         }
      } else if (this.tfSearch.func_146206_l()) {
         if (var2 == 1) {
            if (!this.tfSearch.func_146179_b().isEmpty()) {
               this.tfSearch.func_146180_a("");
               this.searchQuery = "";
               this.applyFilterAndSort();
            } else {
               this.tfSearch.func_146195_b(false);
            }
         } else {
            this.tfSearch.func_146201_a(var1, var2);
            String var3 = this.tfSearch.func_146179_b();
            if (!var3.equals(this.searchQuery)) {
               this.searchQuery = var3;
               this.applyFilterAndSort();
            }
         }
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      if (!this.renameMode) {
         int var1 = Mouse.getEventDWheel();
         if (var1 != 0) {
            int var2 = Math.max(0, this.files.size() - this.visibleRows);
            if (var1 > 0 && this.scrollOffset > 0) {
               this.scrollOffset--;
            }

            if (var1 < 0 && this.scrollOffset < var2) {
               this.scrollOffset++;
            }
         }
      }
   }

   private void loadSelectedSchematic() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
         File var1 = this.files.get(this.selectedIndex).file;

         try {
            MultiFormatLoader.LoadResult var2 = MultiFormatLoader.load(var1);
            SchematicWorld var3 = new SchematicWorld(var2.schematic, var1.getName());
            var3.isRendering = true;
            SchematicEditorState.clearScene();
            ClientProxy.schematic = var3;
            if (net.minecraft.client.gui.GuiScreen.func_146272_n() && ModConfig.getSavedSchematicCoords(var1.getName()) != null) {
            int[] var4 = ModConfig.getSavedSchematicCoords(var1.getName());
            String var5 = ModConfig.getSavedSchematicTransforms(var1.getName());
            if (var5 != null && !var5.isEmpty()) {
               String[] var6 = var5.split(";");

               for (int var7 = 0; var7 < var6.length; var7++) {
                  String var8 = var6[var7].trim();
                  if ("FX".equals(var8)) {
                     var3.flip(ForgeDirection.EAST);
                  } else if ("FY".equals(var8)) {
                     var3.flip(ForgeDirection.UP);
                  } else if ("FZ".equals(var8)) {
                     var3.flip(ForgeDirection.SOUTH);
                  } else if ("RX".equals(var8)) {
                     var3.rotate(ForgeDirection.EAST);
                  } else if ("RY".equals(var8)) {
                     var3.rotate(ForgeDirection.UP);
                  } else if ("RZ".equals(var8)) {
                     var3.rotate(ForgeDirection.SOUTH);
                  }
               }
            }

            GuiStyledControl.setActiveTransforms(var3, var5);
            if (var4 != null) {
               var3.position.set(var4[0], var4[1], var4[2]);
            } else {
               ClientProxy.moveSchematicToPlayer(var3);
            }

            
            } else {
            net.minecraft.client.entity.EntityClientPlayerMP player = this.field_146297_k.field_71439_g;
            int facing = Math.floorMod((int)Math.floor(player.field_70177_z / 90.0 + 0.5), 4);
            StringBuilder transforms = new StringBuilder();
            for (int turn = 0; turn < facing; turn++) {
               var3.rotate(ForgeDirection.UP);
               if (turn > 0) transforms.append(';');
               transforms.append("RY");
            }
            GuiStyledControl.setActiveTransforms(var3, transforms.toString());
            int w = var3.getWidth(), l = var3.getLength();
            int x = (int)Math.round(player.field_70165_t - w * 0.5);
            int z = (int)Math.round(player.field_70161_v - l * 0.5);
            int px = (int)Math.floor(player.field_70165_t), pz = (int)Math.floor(player.field_70161_v);
            if (facing == 0) z = pz + 1;
            if (facing == 1) x = px - w;
            if (facing == 2) z = pz - l;
            if (facing == 3) x = px + 1;
            var3.position.set(x, (int)Math.floor(player.field_70121_D.field_72338_b), z);
            }
            ModTileCompat.initClientSchematicWorld(var3);
            com.ans.autobuilder.network.ClientStatusCache.gizmoEnabled = true;
            RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var3);
            SchematicPrinter.INSTANCE.setSchematic(var3);
            SchematicPrinter.INSTANCE.refresh();
            if (this.field_146297_k.field_71439_g != null) {
               String var10 = "§a[ANS AutoBuilder]§f Завантажено §e" + var1.getName() + "§f.";
               if (var2.approximatedCount > 0) {
                  var10 = var10 + " §7(Замінено нових блоків 1.13+ на аналоги 1.7.10: " + var2.approximatedCount + ")";
               }

               this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText(var10));
            }

            this.field_146297_k.func_147108_a(BuilderHub.open());
         } catch (Throwable var9) {
            this.errorMessage = "Помилка: " + var9.getMessage();
         }
      }
   }

   private void performRename() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
         GuiMultiFormatLoad.FileEntry var1 = this.files.get(this.selectedIndex);
         String var2 = this.tfRename.func_146179_b().trim();
         if (var2.isEmpty()) {
            this.errorMessage = "Введіть нову назву файлу.";
         } else {
            String var3 = var2.toLowerCase().endsWith(var1.ext) ? var2 : var2 + var1.ext;
            File var4 = new File(var1.file.getParentFile(), var3);
            if (var4.exists() && !var4.equals(var1.file)) {
               this.errorMessage = "Файл з такою назвою вже існує!";
            } else {
               if (var1.file.renameTo(var4)) {
                  int[] var5 = ModConfig.getSavedSchematicCoords(var1.name);
                  if (var5 != null) {
                     String var6 = ModConfig.getSavedSchematicTransforms(var1.name);
                     ModConfig.clearSchematicCoords(var1.name);
                     ModConfig.saveSchematicCoords(var3, var5[0], var5[1], var5[2], var6);
                  }

                  String var8 = ModConfig.getSchematicAuthor(var1.name);
                  if (var8 != null) {
                     ModConfig.clearSchematicAuthor(var1.name);
                     ModConfig.saveSchematicAuthor(var3, var8);
                  }

                  if (ClientProxy.schematic != null && var1.name.equals(ClientProxy.schematic.name)) {
                     ClientProxy.schematic.name = var3;
                  }

                  PREVIEW_CACHE.clear();
                  this.errorMessage = null;
                  this.renameMode = false;
                  this.scanSchematicsDir();

                  for (int var7 = 0; var7 < this.files.size(); var7++) {
                     if (this.files.get(var7).name.equals(var3)) {
                        this.selectedIndex = var7;
                        break;
                     }
                  }

                  this.updateButtonsState();
               } else {
                  this.errorMessage = "Не вдалося перейменувати файл!";
               }
            }
         }
      } else {
         this.renameMode = false;
         this.updateButtonsState();
      }
   }

   private void performDelete() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
         GuiMultiFormatLoad.FileEntry var1 = this.files.get(this.selectedIndex);
         if (!this.confirmDelete) {
            this.confirmDelete = true;
            this.updateButtonsState();
         } else {
            if (var1.file.delete()) {
               ModConfig.clearSchematicCoords(var1.name);
               ModConfig.clearSchematicAuthor(var1.name);
               PREVIEW_CACHE.clear();
               this.confirmDelete = false;
               this.errorMessage = null;
               if (this.field_146297_k.field_71439_g != null) {
                  this.field_146297_k.field_71439_g.func_145747_a(new ChatComponentText("§e[ANS AutoBuilder]§f Схему §c" + var1.name + "§f видалено з папки."));
               }

               this.scanSchematicsDir();
               this.updateButtonsState();
            } else {
               this.confirmDelete = false;
               this.errorMessage = "Не вдалося видалити файл (можливо зайнятий іншою програмою).";
               this.updateButtonsState();
            }
         }
      }
   }

   protected void func_146284_a(GuiButton var1) {
      switch (var1.field_146127_k) {
         case 1:
            this.loadSelectedSchematic();
            break;
         case 2:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
               GuiMultiFormatLoad.FileEntry var2 = this.files.get(this.selectedIndex);
               String var3 = var2.name;
               if (var3.toLowerCase().endsWith(var2.ext)) {
                  var3 = var3.substring(0, var3.length() - var2.ext.length());
               }

               this.tfRename.func_146180_a(var3);
               this.tfRename.func_146195_b(true);
               this.renameMode = true;
               this.confirmDelete = false;
               this.errorMessage = null;
               this.updateButtonsState();
            }
            break;
         case 3:
            this.performDelete();
            break;
         case 4:
            this.field_146297_k.func_147108_a(this.parentScreen);
            break;
         case 5:
            this.performRename();
            break;
         case 6:
            this.renameMode = false;
            this.errorMessage = null;
            this.updateButtonsState();
            break;
         case 7:
            this.openSchematicsFolder();
            break;
         case 8:
            this.field_146297_k.func_147108_a(new GuiDownloadsImport(this));
            break;
         case 9:
            this.field_146297_k.func_147108_a(new GuiPublicSchematics(this));
            break;
         case 10:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
               this.field_146297_k.func_147108_a(new GuiPublishSchematic(this, this.files.get(this.selectedIndex).file));
            }
      }
   }

   private static boolean isOpaqueAt(ISchematic var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var1 >= 0 && var2 >= 0 && var3 >= 0 && var1 < var4 && var2 < var5 && var3 < var6) {
         Block var7 = var0.getBlock(var1, var2, var3);
         return var7 != null && var7 != Blocks.field_150350_a && var7.func_149662_c();
      } else {
         return false;
      }
   }

   private void openSchematicsFolder() {
      try {
         File var1 = new File(this.field_146297_k.field_71412_D, "schematics");
         if (!var1.exists()) {
            var1.mkdirs();
         }

         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(var1);
         }
      } catch (Throwable var2) {
         this.errorMessage = "Не вдалося відкрити папку: " + var2.getMessage();
      }
   }

   private GuiMultiFormatLoad.PreviewData getOrLoadPreview(final GuiMultiFormatLoad.FileEntry var1) {
      final String var2 = var1.file.getAbsolutePath() + ":" + var1.file.lastModified();
      GuiMultiFormatLoad.PreviewData var3 = PREVIEW_CACHE.get(var2);
      if (var3 != null) {
         return var3;
      } else {
         if (LOADING_KEYS.add(var2)) {
            PREVIEW_EXECUTOR.submit(
               new Runnable() {
                  @Override
                  public void run() {
                     try {
                        GuiMultiFormatLoad.PreviewData var1x = GuiMultiFormatLoad.buildPreviewData(var1.file);
                        GuiMultiFormatLoad.PREVIEW_CACHE.put(var2, var1x);
                     } catch (Throwable var5) {
                        GuiMultiFormatLoad.PREVIEW_CACHE
                           .put(
                              var2,
                              new GuiMultiFormatLoad.PreviewData(0, 0, 0, 0, 0.5F, new GuiMultiFormatLoad.BlockVoxel[0], "Попередній перегляд недоступний")
                           );
                     } finally {
                        GuiMultiFormatLoad.LOADING_KEYS.remove(var2);
                     }
                  }
               }
            );
         }

         return LOADING_SENTINEL;
      }
   }

   public static GuiMultiFormatLoad.PreviewData buildPreviewDataFromBytes(String var0, byte[] var1) throws Exception {
      String var2 = var0 != null ? var0.toLowerCase() : "";
      String var3 = ".schematic";
      if (var2.endsWith(".litematic")) {
         var3 = ".litematic";
      } else if (var2.endsWith(".schem")) {
         var3 = ".schem";
      } else if (var2.endsWith(".nbt")) {
         var3 = ".nbt";
      } else if (var2.endsWith(".bp")) {
         var3 = ".bp";
      } else if (var2.endsWith(".schemplus")) {
         var3 = ".schemplus";
      }

      File var4 = File.createTempFile("ans_prev_", var3);

      GuiMultiFormatLoad.PreviewData var6;
      try {
         FileOutputStream var5 = new FileOutputStream(var4);

         try {
            var5.write(var1);
         } finally {
            var5.close();
         }

         var6 = buildPreviewData(var4);
      } finally {
         var4.delete();
      }

      return var6;
   }

   public static GuiMultiFormatLoad.PreviewData buildPreviewData(File var0) throws Exception {
      MultiFormatLoader.LoadResult var1 = MultiFormatLoader.load(var0);
      ISchematic var2 = var1.schematic;
      int var3 = var2.getWidth();
      int var4 = var2.getHeight();
      int var5 = var2.getLength();
      byte var6 = 1;
      int var7 = var3 * var4 * var5;
      if (var7 > 600000) {
         var6 = 3;
      } else if (var7 > 120000) {
         var6 = 2;
      }

      int var8 = 0;
      ArrayList var9 = new ArrayList();
      float var10 = (var3 - 1) * 0.5F;
      float var11 = (var4 - 1) * 0.5F;
      float var12 = (var5 - 1) * 0.5F;
      short var13 = 12000;

      for (int var14 = 0; var14 < var4; var14 += var6) {
         for (int var15 = 0; var15 < var3; var15 += var6) {
            for (int var16 = 0; var16 < var5; var16 += var6) {
               Block var17 = null;
               int var18 = var15;
               int var19 = var14;
               int var20 = var16;
               if (var6 == 1) {
                  var17 = var2.getBlock(var15, var14, var16);
                  if (var17 == null || var17 == Blocks.field_150350_a) {
                     continue;
                  }

                  var8++;
                  if (var9.size() >= var13
                     || isOpaqueAt(var2, var15 + 1, var14, var16, var3, var4, var5)
                        && isOpaqueAt(var2, var15 - 1, var14, var16, var3, var4, var5)
                        && isOpaqueAt(var2, var15, var14 + 1, var16, var3, var4, var5)
                        && isOpaqueAt(var2, var15, var14 - 1, var16, var3, var4, var5)
                        && isOpaqueAt(var2, var15, var14, var16 + 1, var3, var4, var5)
                        && isOpaqueAt(var2, var15, var14, var16 - 1, var3, var4, var5)) {
                     continue;
                  }
               } else {
                  for (int var21 = 0; var21 < var6 && var14 + var21 < var4; var21++) {
                     for (int var22 = 0; var22 < var6 && var15 + var22 < var3; var22++) {
                        for (int var23 = 0; var23 < var6 && var16 + var23 < var5; var23++) {
                           Block var24 = var2.getBlock(var15 + var22, var14 + var21, var16 + var23);
                           if (var24 != null && var24 != Blocks.field_150350_a) {
                              var8++;
                              if (var17 == null) {
                                 var17 = var24;
                                 var18 = var15 + var22;
                                 var19 = var14 + var21;
                                 var20 = var16 + var23;
                              }
                           }
                        }
                     }
                  }

                  if (var17 == null || var9.size() >= var13) {
                     continue;
                  }
               }

               int var30 = var2.getBlockMetadata(var18, var19, var20) & 15;
               IIcon[] var31 = new IIcon[6];
               boolean var32 = false;

               for (int var33 = 0; var33 < 6; var33++) {
                  try {
                     IIcon var25 = var17.func_149691_a(var33, var30);
                     if (var25 != null) {
                        var31[var33] = var25;
                        var32 = true;
                     }
                  } catch (Throwable var29) {
                  }
               }

               int var34 = 16777215;

               try {
                  var34 = var17.func_149741_i(var30);
                  if (!var32) {
                     var34 = var17.func_149728_f(var30).field_76291_p;
                  }
               } catch (Throwable var28) {
               }

               float var35 = var6 == 1 ? var15 - var10 : var15 + var6 * 0.5F - 0.5F - var10;
               float var26 = var6 == 1 ? var14 - var11 : var14 + var6 * 0.5F - 0.5F - var11;
               float var27 = var6 == 1 ? var16 - var12 : var16 + var6 * 0.5F - 0.5F - var12;
               var9.add(new GuiMultiFormatLoad.BlockVoxel(var35, var26, var27, var31, var34, var32));
            }
         }
      }

      return new GuiMultiFormatLoad.PreviewData(var3, var4, var5, var8, var6 * 0.5F, (BlockVoxel[]) var9.toArray(new BlockVoxel[0]), null);
   }

   private static void addTexturedCube(Tessellator var0, float var1, float var2, float var3, float var4, IIcon[] var5, int var6) {
      float var7 = var1 - var4;
      float var8 = var1 + var4;
      float var9 = var2 - var4;
      float var10 = var2 + var4;
      float var11 = var3 - var4;
      float var12 = var3 + var4;
      float var13 = (var6 >> 16 & 0xFF) / 255.0F;
      float var14 = (var6 >> 8 & 0xFF) / 255.0F;
      float var15 = (var6 & 0xFF) / 255.0F;
      IIcon var16 = var5[1] != null ? var5[1] : var5[0];
      if (var16 != null) {
         var0.func_78386_a(var13, var14, var15);
         var0.func_78375_b(0.0F, 1.0F, 0.0F);
         var0.func_78374_a(var7, var10, var12, var16.func_94209_e(), var16.func_94210_h());
         var0.func_78374_a(var8, var10, var12, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var8, var10, var11, var16.func_94212_f(), var16.func_94206_g());
         var0.func_78374_a(var7, var10, var11, var16.func_94209_e(), var16.func_94206_g());
      }

      var16 = var5[0] != null ? var5[0] : var5[1];
      if (var16 != null) {
         var0.func_78386_a(var13 * 0.65F, var14 * 0.65F, var15 * 0.65F);
         var0.func_78375_b(0.0F, -1.0F, 0.0F);
         var0.func_78374_a(var7, var9, var11, var16.func_94209_e(), var16.func_94206_g());
         var0.func_78374_a(var8, var9, var11, var16.func_94212_f(), var16.func_94206_g());
         var0.func_78374_a(var8, var9, var12, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var7, var9, var12, var16.func_94209_e(), var16.func_94210_h());
      }

      var16 = var5[2] != null ? var5[2] : var5[1];
      if (var16 != null) {
         var0.func_78386_a(var13 * 0.82F, var14 * 0.82F, var15 * 0.82F);
         var0.func_78375_b(0.0F, 0.0F, -1.0F);
         var0.func_78374_a(var8, var10, var11, var16.func_94209_e(), var16.func_94206_g());
         var0.func_78374_a(var8, var9, var11, var16.func_94209_e(), var16.func_94210_h());
         var0.func_78374_a(var7, var9, var11, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var7, var10, var11, var16.func_94212_f(), var16.func_94206_g());
      }

      var16 = var5[3] != null ? var5[3] : var5[2];
      if (var16 != null) {
         var0.func_78386_a(var13 * 0.9F, var14 * 0.9F, var15 * 0.9F);
         var0.func_78375_b(0.0F, 0.0F, 1.0F);
         var0.func_78374_a(var7, var10, var12, var16.func_94209_e(), var16.func_94206_g());
         var0.func_78374_a(var7, var9, var12, var16.func_94209_e(), var16.func_94210_h());
         var0.func_78374_a(var8, var9, var12, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var8, var10, var12, var16.func_94212_f(), var16.func_94206_g());
      }

      var16 = var5[4] != null ? var5[4] : var5[2];
      if (var16 != null) {
         var0.func_78386_a(var13 * 0.75F, var14 * 0.75F, var15 * 0.75F);
         var0.func_78375_b(-1.0F, 0.0F, 0.0F);
         var0.func_78374_a(var7, var10, var11, var16.func_94209_e(), var16.func_94206_g());
         var0.func_78374_a(var7, var9, var11, var16.func_94209_e(), var16.func_94210_h());
         var0.func_78374_a(var7, var9, var12, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var7, var10, var12, var16.func_94212_f(), var16.func_94206_g());
      }

      var16 = var5[5] != null ? var5[5] : var5[2];
      if (var16 != null) {
         var0.func_78386_a(var13 * 0.86F, var14 * 0.86F, var15 * 0.86F);
         var0.func_78375_b(1.0F, 0.0F, 0.0F);
         var0.func_78374_a(var8, var10, var12, var16.func_94209_e(), var16.func_94206_g());
         var0.func_78374_a(var8, var9, var12, var16.func_94209_e(), var16.func_94210_h());
         var0.func_78374_a(var8, var9, var11, var16.func_94212_f(), var16.func_94210_h());
         var0.func_78374_a(var8, var10, var11, var16.func_94212_f(), var16.func_94206_g());
      }
   }

   private static void addColoredCube(Tessellator var0, float var1, float var2, float var3, float var4, int var5) {
      float var6 = var1 - var4;
      float var7 = var1 + var4;
      float var8 = var2 - var4;
      float var9 = var2 + var4;
      float var10 = var3 - var4;
      float var11 = var3 + var4;
      float var12 = (var5 >> 16 & 0xFF) / 255.0F;
      float var13 = (var5 >> 8 & 0xFF) / 255.0F;
      float var14 = (var5 & 0xFF) / 255.0F;
      var0.func_78386_a(var12, var13, var14);
      var0.func_78377_a(var6, var9, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var7, var9, var10);
      var0.func_78377_a(var6, var9, var10);
      var0.func_78386_a(var12 * 0.65F, var13 * 0.65F, var14 * 0.65F);
      var0.func_78377_a(var6, var8, var10);
      var0.func_78377_a(var7, var8, var10);
      var0.func_78377_a(var7, var8, var11);
      var0.func_78377_a(var6, var8, var11);
      var0.func_78386_a(var12 * 0.82F, var13 * 0.82F, var14 * 0.82F);
      var0.func_78377_a(var7, var9, var10);
      var0.func_78377_a(var7, var8, var10);
      var0.func_78377_a(var6, var8, var10);
      var0.func_78377_a(var6, var9, var10);
      var0.func_78386_a(var12 * 0.9F, var13 * 0.9F, var14 * 0.9F);
      var0.func_78377_a(var6, var9, var11);
      var0.func_78377_a(var6, var8, var11);
      var0.func_78377_a(var7, var8, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78386_a(var12 * 0.75F, var13 * 0.75F, var14 * 0.75F);
      var0.func_78377_a(var6, var9, var10);
      var0.func_78377_a(var6, var8, var10);
      var0.func_78377_a(var6, var8, var11);
      var0.func_78377_a(var6, var9, var11);
      var0.func_78386_a(var12 * 0.86F, var13 * 0.86F, var14 * 0.86F);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var7, var8, var11);
      var0.func_78377_a(var7, var8, var10);
      var0.func_78377_a(var7, var9, var10);
   }

   private void drawSchematicPreview(GuiMultiFormatLoad.FileEntry var1, int var2, int var3) {
      renderPreviewPopup(this.getOrLoadPreview(var1), this, var2, var3, this.cachedScaleFactor);
   }

   public static void renderPreviewPopup(GuiMultiFormatLoad.PreviewData var0, GuiScreen var1, int var2, int var3, int var4) {
      Minecraft var5 = Minecraft.func_71410_x();
      FontRenderer var6 = var5.field_71466_p;
      short var7 = 192;
      short var8 = 192;
      int var9 = Math.min(var2 + 14, var1.field_146294_l - var7 - 6);
      int var10 = Math.max(6, Math.min(var3 - 24, var1.field_146295_m - var8 - 6));
      DarkPurpleStyle.drawOrnatePanel(var9, var10, var7, var8, -300872167, DarkPurpleStyle.BORDER_PURPLE);
      var1.func_73732_a(var6, "§dПрев'ю схеми", var9 + var7 / 2, var10 + 6, -1906448);
      if (var0 == LOADING_SENTINEL) {
         var1.func_73732_a(var6, "§7Завантаження прев'ю...", var9 + var7 / 2, var10 + var8 / 2, -7035976);
      } else if (var0.error != null) {
         var1.func_73732_a(var6, "§c" + var0.error, var9 + var7 / 2, var10 + var8 / 2, -43691);
      } else {
         String var11 = "§7" + var0.w + "x" + var0.h + "x" + var0.l + "  |  " + var0.totalBlocks + " бл.";
         var1.func_73732_a(var6, var11, var9 + var7 / 2, var10 + 18, -7035976);
         float var12 = (var0.w + var0.l) * 0.72F;
         float var13 = var0.h * 0.92F + (var0.w + var0.l) * 0.25F;
         float var14 = Math.min(138.0F / Math.max(1.0F, var12), 124.0F / Math.max(1.0F, var13));
         float var15 = (float)(System.currentTimeMillis() % 10000L / 10000.0 * 360.0);
         int var16 = Math.max(1, var4);
         int var17 = (var9 + 2) * var16;
         int var18 = var5.field_71440_d - (var10 + var8 - 2) * var16;
         int var19 = (var7 - 4) * var16;
         int var20 = (var8 - 30) * var16;
         GL11.glPushMatrix();
         GL11.glPushAttrib(24832);

         try {
            GL11.glEnable(3089);
            GL11.glScissor(var17, var18, Math.max(1, var19), Math.max(1, var20));
            GL11.glClear(256);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glTranslatef(var9 + var7 * 0.5F, var10 + 108.0F, 220.0F);
            GL11.glScalef(var14, -var14, var14);
            GL11.glRotatef(26.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var15, 0.0F, 1.0F, 0.0F);
            var5.func_110434_K().func_110577_a(TextureMap.field_110575_b);
            GL11.glEnable(3553);
            Tessellator var21 = Tessellator.field_78398_a;
            var21.func_78382_b();
            boolean var22 = false;

            for (int var23 = 0; var23 < var0.blocks.length; var23++) {
               GuiMultiFormatLoad.BlockVoxel var24 = var0.blocks[var23];
               if (var24.hasIcons) {
                  addTexturedCube(var21, var24.x, var24.y, var24.z, var0.voxelHalf, var24.icons, var24.color);
               } else {
                  var22 = true;
               }
            }

            var21.func_78381_a();
            if (var22) {
               GL11.glDisable(3553);
               var21.func_78382_b();

               for (int var28 = 0; var28 < var0.blocks.length; var28++) {
                  GuiMultiFormatLoad.BlockVoxel var29 = var0.blocks[var28];
                  if (!var29.hasIcons) {
                     addColoredCube(var21, var29.x, var29.y, var29.z, var0.voxelHalf, var29.color);
                  }
               }

               var21.func_78381_a();
               GL11.glEnable(3553);
            }
         } finally {
            RenderHelper.func_74518_a();
            GL11.glDisable(3089);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private String sortArrow(GuiMultiFormatLoad.SortMode var1) {
      if (this.sortMode != var1) {
         return "";
      } else {
         return this.sortAsc ? " §d▲" : " §d▼";
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(
         this.field_146289_q, "§lВибір схеми (.schematic / .litematic / .schem / .bp / .nbt)", this.panelX + this.panelW / 2, this.panelY + 10, -1906448
      );
      this.func_73732_a(
         this.field_146289_q,
         "§7Папка: minecraft/schematics/  |  Показано: " + this.files.size() + " з " + this.allFiles.size(),
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         -7035976
      );
      this.tfSearch.func_146194_f();
      if (this.searchQuery.isEmpty() && !this.tfSearch.func_146206_l()) {
         this.field_146289_q.func_78276_b("§8Пошук за назвою або автором...", this.panelX + 21, this.panelY + 62, -7035976);
      }

      String var4 = "§7Сорт: "
         + (this.sortMode == GuiMultiFormatLoad.SortMode.NAME ? "Назва" : (this.sortMode == GuiMultiFormatLoad.SortMode.DATE ? "Дата" : "Тип"))
         + (this.sortAsc ? " ▲" : " ▼");
      this.field_146289_q.func_78276_b(var4, this.panelX + 278, this.panelY + 62, -7035976);
      this.field_146289_q.func_78276_b("§7Тип" + this.sortArrow(GuiMultiFormatLoad.SortMode.TYPE), this.listX + 8, this.listY - 12, -7035976);
      this.field_146289_q.func_78276_b("§7Назва схеми" + this.sortArrow(GuiMultiFormatLoad.SortMode.NAME), this.listX + 88, this.listY - 12, -7035976);
      this.field_146289_q.func_78276_b("§7Взято у (Автор)", this.listX + 320, this.listY - 12, -7035976);
      String var5 = "§7Дата створення" + this.sortArrow(GuiMultiFormatLoad.SortMode.DATE);
      this.field_146289_q.func_78276_b(var5, this.listX + this.listW - this.field_146289_q.func_78256_a(var5) - 8, this.listY - 12, -7035976);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      int var6 = -1;
      if (this.files.isEmpty()) {
         String var7 = this.allFiles.isEmpty() ? "Файлів не знайдено в папці schematics/" : "За вашим запитом схем не знайдено";
         this.func_73732_a(this.field_146289_q, var7, this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976);
      } else {
         for (int var16 = 0; var16 < this.visibleRows; var16++) {
            int var8 = this.scrollOffset + var16;
            if (var8 >= this.files.size()) {
               break;
            }

            GuiMultiFormatLoad.FileEntry var9 = this.files.get(var8);
            int var10 = this.listY + 4 + var16 * 20;
            boolean var11 = !this.renameMode && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= var10 - 1 && var2 <= var10 + 20 - 3;
            if (var11) {
               var6 = var8;
            }

            if (var8 == this.selectedIndex) {
               Gui.func_73734_a(this.listX + 2, var10 - 1, this.listX + this.listW - 2, var10 + 20 - 3, -1435686695);
            } else if (var11) {
               Gui.func_73734_a(this.listX + 2, var10 - 1, this.listX + this.listW - 2, var10 + 20 - 3, 1144730455);
            }

            this.field_146289_q.func_78276_b(var9.badge, this.listX + 6, var10 + 4, -1906448);
            int var12 = this.field_146289_q.func_78256_a(var9.dateStr);
            short var13 = 224;
            String var14 = var9.name;
            if (this.field_146289_q.func_78256_a(var14) > var13) {
               var14 = this.field_146289_q.func_78269_a(var14, var13 - 8) + "...";
            }

            this.field_146289_q.func_78276_b(var9.nameColor + var14, this.listX + 88, var10 + 4, -1906448);
            String var15 = var9.takenAuthor != null ? "§d" + var9.takenAuthor : "§8—";
            this.field_146289_q.func_78276_b(var15, this.listX + 320, var10 + 4, -7035976);
            this.field_146289_q.func_78276_b("§7" + var9.dateStr, this.listX + this.listW - var12 - 8, var10 + 4, -7035976);
         }
      }

      if (this.errorMessage != null) {
         this.func_73732_a(this.field_146289_q, "§c" + this.errorMessage, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -43691);
      }

      if (this.renameMode) {
         short var17 = 280;
         byte var18 = 86;
         int var19 = this.panelX + (this.panelW - var17) / 2;
         int var20 = this.panelY + (this.panelH - var18) / 2;
         Gui.func_73734_a(this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, -2013265920);
         DarkPurpleStyle.drawOrnatePanel(var19, var20, var17, var18, -300411868, DarkPurpleStyle.BORDER_PURPLE);
         this.func_73732_a(this.field_146289_q, "§lПерейменувати схему", var19 + var17 / 2, var20 + 10, -1906448);
         this.tfRename.func_146194_f();
      }

      super.func_73863_a(var1, var2, var3);
      if (!this.renameMode && var6 >= 0 && var6 < this.files.size()) {
         this.drawSchematicPreview(this.files.get(var6), var1, var2);
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   private static class BlockVoxel {
      final float x;
      final float y;
      final float z;
      final IIcon[] icons;
      final int color;
      final boolean hasIcons;

      BlockVoxel(float var1, float var2, float var3, IIcon[] var4, int var5, boolean var6) {
         this.x = var1;
         this.y = var2;
         this.z = var3;
         this.icons = var4;
         this.color = var5;
         this.hasIcons = var6;
      }
   }

   private static class FileEntry {
      final File file;
      final String name;
      final String ext;
      final String badge;
      final String nameColor;
      final long timestamp;
      final String dateStr;
      final String takenAuthor;

      FileEntry(File var1, long var2, String var4, String var5) {
         this.file = var1;
         this.name = var1.getName();
         String var6 = this.name.toLowerCase();
         if (var6.endsWith(".schematic")) {
            this.ext = ".schematic";
            this.badge = "§a[SCHEMATIC]";
            this.nameColor = "§a";
         } else if (var6.endsWith(".litematic")) {
            this.ext = ".litematic";
            this.badge = "§b[LITEMATIC]";
            this.nameColor = "§b";
         } else if (var6.endsWith(".schem")) {
            this.ext = ".schem";
            this.badge = "§d[SCHEM]";
            this.nameColor = "§d";
         } else if (var6.endsWith(".bp")) {
            this.ext = ".bp";
            this.badge = "§6[BP]";
            this.nameColor = "§6";
         } else if (var6.endsWith(".nbt")) {
            this.ext = ".nbt";
            this.badge = "§e[NBT]";
            this.nameColor = "§e";
         } else {
            this.ext = ".schemplus";
            this.badge = "§9[SCHEM+]";
            this.nameColor = "§9";
         }

         this.timestamp = var2;
         this.dateStr = var4;
         this.takenAuthor = var5;
      }
   }

   public static class PreviewData {
      final int w;
      final int h;
      final int l;
      final int totalBlocks;
      final float voxelHalf;
      final GuiMultiFormatLoad.BlockVoxel[] blocks;
      final String error;

      PreviewData(int var1, int var2, int var3, int var4, float var5, GuiMultiFormatLoad.BlockVoxel[] var6, String var7) {
         this.w = var1;
         this.h = var2;
         this.l = var3;
         this.totalBlocks = var4;
         this.voxelHalf = var5;
         this.blocks = var6;
         this.error = var7;
      }
   }

   private static enum SortMode {
      NAME,
      DATE,
      TYPE;
   }
}


