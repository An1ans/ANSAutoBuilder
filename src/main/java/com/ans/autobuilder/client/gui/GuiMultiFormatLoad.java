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
         protected boolean removeEldestEntry(Entry<String, GuiMultiFormatLoad.PreviewData> entry) {
            return this.size() > 24;
         }
      }
   );
   private static final Set<String> LOADING_KEYS = Collections.synchronizedSet(new HashSet<>());
   public static final ExecutorService PREVIEW_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
      @Override
      public Thread newThread(Runnable runnable) {
         Thread thread = new Thread(runnable, "ANS-PreviewLoader");
         thread.setDaemon(true);
         return thread;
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

   public GuiMultiFormatLoad(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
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
      File file2 = new File(Minecraft.getMinecraft().mcDataDir, "schematics");
      if (!file2.exists()) {
         file2.mkdirs();
      }

      File[] fileArray = file2.listFiles();
      if (fileArray != null) {
         for (File file3 : fileArray) {
            if (file3.isFile()) {
               String text2 = file3.getName().toLowerCase();
               if (text2.endsWith(".schematic")
                  || text2.endsWith(".schem")
                  || text2.endsWith(".litematic")
                  || text2.endsWith(".nbt")
                  || text2.endsWith(".schemplus")
                  || text2.endsWith(".bp")) {
                  long lastModified2 = file3.lastModified();

                  try {
                     BasicFileAttributes basicFileAttributes = Files.readAttributes(file3.toPath(), BasicFileAttributes.class);
                     if (basicFileAttributes.creationTime() != null && basicFileAttributes.creationTime().toMillis() > 0L) {
                        lastModified2 = basicFileAttributes.creationTime().toMillis();
                     }
                  } catch (Throwable throwable) {
                  }

                  this.allFiles
                     .add(new GuiMultiFormatLoad.FileEntry(file3, lastModified2, DATE_FMT.format(new Date(lastModified2)), ModConfig.getSchematicAuthor(file3.getName())));
               }
            }
         }
      }

      this.applyFilterAndSort();
   }

   private void applyFilterAndSort() {
      String text2 = this.selectedIndex >= 0 && this.selectedIndex < this.files.size() ? this.files.get(this.selectedIndex).name : null;
      this.files.clear();
      String text3 = this.searchQuery == null ? "" : this.searchQuery.trim().toLowerCase();

      for (int index = 0; index < this.allFiles.size(); index++) {
         GuiMultiFormatLoad.FileEntry fileEntry = this.allFiles.get(index);
         if (!text3.isEmpty()) {
            boolean contains2 = fileEntry.name.toLowerCase().contains(text3);
            boolean contains3 = fileEntry.takenAuthor != null && fileEntry.takenAuthor.toLowerCase().contains(text3);
            if (!contains2 && !contains3) {
               continue;
            }
         }

         this.files.add(fileEntry);
      }

      Collections.sort(this.files, new Comparator<GuiMultiFormatLoad.FileEntry>() {
         public int compare(GuiMultiFormatLoad.FileEntry text2, GuiMultiFormatLoad.FileEntry fileEntry2) {
            int index;
            if (GuiMultiFormatLoad.this.sortMode == GuiMultiFormatLoad.SortMode.DATE) {
               index = Long.compare(text2.timestamp, fileEntry2.timestamp);
            } else if (GuiMultiFormatLoad.this.sortMode == GuiMultiFormatLoad.SortMode.TYPE) {
               index = text2.ext.compareToIgnoreCase(fileEntry2.ext);
               if (index == 0) {
                  index = text2.name.compareToIgnoreCase(fileEntry2.name);
               }
            } else {
               index = text2.name.compareToIgnoreCase(fileEntry2.name);
            }

            return GuiMultiFormatLoad.this.sortAsc ? index : -index;
         }
      });
      this.selectedIndex = -1;
      if (text2 != null) {
         for (int index2 = 0; index2 < this.files.size(); index2++) {
            if (this.files.get(index2).name.equals(text2)) {
               this.selectedIndex = index2;
               break;
            }
         }
      }

      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.files.size() - Math.max(1, this.visibleRows)));
      if (this.btnLoad != null) {
         this.updateButtonsState();
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.cachedScaleFactor = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight).getScaleFactor();
      this.panelW = Math.min(this.width - 16, 600);
      this.panelH = Math.min(this.height - 16, 344);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      int fit = this.panelW - 32;
      this.buttonList.add(new DarkPurpleStyle.StyledButton(7, this.panelX + 16, this.panelY + 35, 116 * fit / 568, 18, "Відкрити папку", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(9, this.panelX + 16 + 122 * fit / 568, this.panelY + 35, 130 * fit / 568, 18, "Публічні схеми", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(8, this.panelX + this.panelW - 16 - 200 * fit / 568, this.panelY + 35, 200 * fit / 568, 18, "Знайти в Завантаженнях", false));
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 16, this.panelY + 58, 252, 16);
      this.tfSearch.setMaxStringLength(64);
      this.tfSearch.setText(this.searchQuery);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 90;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 138;
      this.visibleRows = Math.max(4, (this.listH - 6) / 20);
      int value = this.panelY + this.panelH - 32;
      this.btnLoad = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, value, 134 * fit / 568, 22, "Завантажити", true);
      this.btnPublish = new DarkPurpleStyle.StyledButton(10, this.panelX + 16 + 140 * fit / 568, value, 110 * fit / 568, 22, "Опублікувати", false);
      this.btnRename = new DarkPurpleStyle.StyledButton(2, this.panelX + 16 + 256 * fit / 568, value, 106 * fit / 568, 22, "Перейменувати", false);
      this.btnDelete = new DarkPurpleStyle.StyledButton(3, this.panelX + 16 + 368 * fit / 568, value, 96 * fit / 568, 22, "Видалити", false);
      this.buttonList.add(this.btnLoad);
      this.buttonList.add(this.btnPublish);
      this.buttonList.add(this.btnRename);
      this.buttonList.add(this.btnDelete);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(4, this.panelX + this.panelW - 16 - 92 * fit / 568, value, 92 * fit / 568, 22, "Назад", false));
      short value2 = 280;
      int value3 = this.panelX + (this.panelW - value2) / 2;
      int value4 = this.panelY + (this.panelH - 86) / 2;
      this.tfRename = new GuiTextField(this.fontRendererObj, value3 + 14, value4 + 30, value2 - 28, 18);
      this.tfRename.setMaxStringLength(80);
      this.btnConfirmRename = new DarkPurpleStyle.StyledButton(5, value3 + 14, value4 + 56, 120, 20, "Зберегти", true);
      this.btnCancelRename = new DarkPurpleStyle.StyledButton(6, value3 + value2 - 134, value4 + 56, 120, 20, "Скасувати", false);
      this.buttonList.add(this.btnConfirmRename);
      this.buttonList.add(this.btnCancelRename);
      this.updateButtonsState();
   }

   private void updateButtonsState() {
      boolean size2 = this.selectedIndex >= 0 && this.selectedIndex < this.files.size();
      this.btnLoad.enabled = !this.renameMode && size2;
      this.btnPublish.enabled = !this.renameMode && size2;
      this.btnRename.enabled = !this.renameMode && size2;
      this.btnDelete.enabled = !this.renameMode && size2;
      this.btnDelete.displayString = this.confirmDelete ? "§cПідтвердити?" : "Видалити";
      this.btnConfirmRename.visible = this.renameMode;
      this.btnCancelRename.visible = this.renameMode;
      this.btnLoad.visible = !this.renameMode;
      this.btnPublish.visible = !this.renameMode;
      this.btnRename.visible = !this.renameMode;
      this.btnDelete.visible = !this.renameMode;
   }

   private void toggleSort(GuiMultiFormatLoad.SortMode sortMode2) {
      if (this.sortMode == sortMode2) {
         this.sortAsc = !this.sortAsc;
      } else {
         this.sortMode = sortMode2;
         this.sortAsc = sortMode2 != GuiMultiFormatLoad.SortMode.DATE;
      }

      this.applyFilterAndSort();
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (this.renameMode) {
         this.tfRename.mouseClicked(value, value2, value3);
      } else {
         this.tfSearch.mouseClicked(value, value2, value3);
         if (value3 == 0 && value2 >= this.listY - 14 && value2 <= this.listY - 1) {
            if (value >= this.listX + 4 && value <= this.listX + 76) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.TYPE);
               return;
            }

            if (value >= this.listX + 84 && value <= this.listX + 300) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.NAME);
               return;
            }

            if (value >= this.listX + this.listW - 140 && value <= this.listX + this.listW) {
               this.toggleSort(GuiMultiFormatLoad.SortMode.DATE);
               return;
            }
         }

         if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
            int value4 = (value2 - this.listY - 4) / 20;
            int value5 = this.scrollOffset + value4;
            if (value5 >= 0 && value5 < this.files.size()) {
               long currentTimeMillis2 = System.currentTimeMillis();
               if (value5 == this.lastClickedIndex && currentTimeMillis2 - this.lastClickTime < 350L) {
                  this.selectedIndex = value5;
                  this.loadSelectedSchematic();
                  return;
               }

               this.selectedIndex = value5;
               this.lastClickedIndex = value5;
               this.lastClickTime = currentTimeMillis2;
               this.confirmDelete = false;
               this.updateButtonsState();
            }
         }
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.renameMode) {
         if (value == 28) {
            this.performRename();
         } else if (value == 1) {
            this.renameMode = false;
            this.updateButtonsState();
         } else {
            this.tfRename.textboxKeyTyped(character, value);
         }
      } else if (this.tfSearch.isFocused()) {
         if (value == 1) {
            if (!this.tfSearch.getText().isEmpty()) {
               this.tfSearch.setText("");
               this.searchQuery = "";
               this.applyFilterAndSort();
            } else {
               this.tfSearch.setFocused(false);
            }
         } else {
            this.tfSearch.textboxKeyTyped(character, value);
            String text2 = this.tfSearch.getText();
            if (!text2.equals(this.searchQuery)) {
               this.searchQuery = text2;
               this.applyFilterAndSort();
            }
         }
      } else {
         super.keyTyped(character, value);
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      if (!this.renameMode) {
         int eventDWheel = Mouse.getEventDWheel();
         if (eventDWheel != 0) {
            int max2 = Math.max(0, this.files.size() - this.visibleRows);
            if (eventDWheel > 0 && this.scrollOffset > 0) {
               this.scrollOffset--;
            }

            if (eventDWheel < 0 && this.scrollOffset < max2) {
               this.scrollOffset++;
            }
         }
      }
   }

   private void loadSelectedSchematic() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
         File file2 = this.files.get(this.selectedIndex).file;

         try {
            MultiFormatLoader.LoadResult loadResult = MultiFormatLoader.load(file2);
            SchematicWorld schematicWorld = new SchematicWorld(loadResult.schematic, file2.getName());
            schematicWorld.isRendering = true;
            SchematicEditorState.clearScene();
            ClientProxy.schematic = schematicWorld;
            if (net.minecraft.client.gui.GuiScreen.isShiftKeyDown() && ModConfig.getSavedSchematicCoords(file2.getName()) != null) {
            int[] intArray = ModConfig.getSavedSchematicCoords(file2.getName());
            String text2 = ModConfig.getSavedSchematicTransforms(file2.getName());
            if (text2 != null && !text2.isEmpty()) {
               String[] textArray = text2.split(";");

               for (int index = 0; index < textArray.length; index++) {
                  String text3 = textArray[index].trim();
                  if ("FX".equals(text3)) {
                     schematicWorld.flip(ForgeDirection.EAST);
                  } else if ("FY".equals(text3)) {
                     schematicWorld.flip(ForgeDirection.UP);
                  } else if ("FZ".equals(text3)) {
                     schematicWorld.flip(ForgeDirection.SOUTH);
                  } else if ("RX".equals(text3)) {
                     schematicWorld.rotate(ForgeDirection.EAST);
                  } else if ("RY".equals(text3)) {
                     schematicWorld.rotate(ForgeDirection.UP);
                  } else if ("RZ".equals(text3)) {
                     schematicWorld.rotate(ForgeDirection.SOUTH);
                  }
               }
            }

            GuiStyledControl.setActiveTransforms(schematicWorld, text2);
            if (intArray != null) {
               schematicWorld.position.set(intArray[0], intArray[1], intArray[2]);
            } else {
               ClientProxy.moveSchematicToPlayer(schematicWorld);
            }

            
            } else {
            net.minecraft.client.entity.EntityClientPlayerMP player = this.mc.thePlayer;
            int facing = Math.floorMod((int)Math.floor(player.rotationYaw / 90.0 + 0.5), 4);
            StringBuilder transforms = new StringBuilder();
            for (int turn = 0; turn < facing; turn++) {
               schematicWorld.rotate(ForgeDirection.UP);
               if (turn > 0) transforms.append(';');
               transforms.append("RY");
            }
            GuiStyledControl.setActiveTransforms(schematicWorld, transforms.toString());
            int w = schematicWorld.getWidth(), l = schematicWorld.getLength();
            int x = (int)Math.round(player.posX - w * 0.5);
            int z = (int)Math.round(player.posZ - l * 0.5);
            int px = (int)Math.floor(player.posX), pz = (int)Math.floor(player.posZ);
            if (facing == 0) z = pz + 1;
            if (facing == 1) x = px - w;
            if (facing == 2) z = pz - l;
            if (facing == 3) x = px + 1;
            schematicWorld.position.set(x, (int)Math.floor(player.boundingBox.minY), z);
            }
            ModTileCompat.initClientSchematicWorld(schematicWorld);
            com.ans.autobuilder.network.ClientStatusCache.gizmoEnabled = true;
            RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
            SchematicPrinter.INSTANCE.setSchematic(schematicWorld);
            SchematicPrinter.INSTANCE.refresh();
            if (this.mc.thePlayer != null) {
               String text4 = "§a[ANS AutoBuilder]§f Завантажено §e" + file2.getName() + "§f.";
               if (loadResult.approximatedCount > 0) {
                  text4 = text4 + " §7(Замінено нових блоків 1.13+ на аналоги 1.7.10: " + loadResult.approximatedCount + ")";
               }

               this.mc.thePlayer.addChatMessage(new ChatComponentText(text4));
            }

            this.mc.displayGuiScreen(BuilderHub.open());
         } catch (Throwable throwable) {
            this.errorMessage = "Помилка: " + throwable.getMessage();
         }
      }
   }

   private void performRename() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
         GuiMultiFormatLoad.FileEntry fileEntry = this.files.get(this.selectedIndex);
         String text2 = this.tfRename.getText().trim();
         if (text2.isEmpty()) {
            this.errorMessage = "Введіть нову назву файлу.";
         } else {
            String text3 = text2.toLowerCase().endsWith(fileEntry.ext) ? text2 : text2 + fileEntry.ext;
            File file2 = new File(fileEntry.file.getParentFile(), text3);
            if (file2.exists() && !file2.equals(fileEntry.file)) {
               this.errorMessage = "Файл з такою назвою вже існує!";
            } else {
               if (fileEntry.file.renameTo(file2)) {
                  int[] intArray = ModConfig.getSavedSchematicCoords(fileEntry.name);
                  if (intArray != null) {
                     String text4 = ModConfig.getSavedSchematicTransforms(fileEntry.name);
                     ModConfig.clearSchematicCoords(fileEntry.name);
                     ModConfig.saveSchematicCoords(text3, intArray[0], intArray[1], intArray[2], text4);
                  }

                  String text5 = ModConfig.getSchematicAuthor(fileEntry.name);
                  if (text5 != null) {
                     ModConfig.clearSchematicAuthor(fileEntry.name);
                     ModConfig.saveSchematicAuthor(text3, text5);
                  }

                  if (ClientProxy.schematic != null && fileEntry.name.equals(ClientProxy.schematic.name)) {
                     ClientProxy.schematic.name = text3;
                  }

                  PREVIEW_CACHE.clear();
                  this.errorMessage = null;
                  this.renameMode = false;
                  this.scanSchematicsDir();

                  for (int index = 0; index < this.files.size(); index++) {
                     if (this.files.get(index).name.equals(text3)) {
                        this.selectedIndex = index;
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
         GuiMultiFormatLoad.FileEntry fileEntry = this.files.get(this.selectedIndex);
         if (!this.confirmDelete) {
            this.confirmDelete = true;
            this.updateButtonsState();
         } else {
            if (fileEntry.file.delete()) {
               ModConfig.clearSchematicCoords(fileEntry.name);
               ModConfig.clearSchematicAuthor(fileEntry.name);
               PREVIEW_CACHE.clear();
               this.confirmDelete = false;
               this.errorMessage = null;
               if (this.mc.thePlayer != null) {
                  this.mc.thePlayer.addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Схему §c" + fileEntry.name + "§f видалено з папки."));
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

   protected void actionPerformed(GuiButton guiButton) {
      switch (guiButton.id) {
         case 1:
            this.loadSelectedSchematic();
            break;
         case 2:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
               GuiMultiFormatLoad.FileEntry fileEntry = this.files.get(this.selectedIndex);
               String text2 = fileEntry.name;
               if (text2.toLowerCase().endsWith(fileEntry.ext)) {
                  text2 = text2.substring(0, text2.length() - fileEntry.ext.length());
               }

               this.tfRename.setText(text2);
               this.tfRename.setFocused(true);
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
            this.mc.displayGuiScreen(this.parentScreen);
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
            this.mc.displayGuiScreen(new GuiDownloadsImport(this));
            break;
         case 9:
            this.mc.displayGuiScreen(new GuiPublicSchematics(this));
            break;
         case 10:
            if (this.selectedIndex >= 0 && this.selectedIndex < this.files.size()) {
               this.mc.displayGuiScreen(new GuiPublishSchematic(this, this.files.get(this.selectedIndex).file));
            }
      }
   }

   private static boolean isOpaqueAt(ISchematic iSchematic, int value, int value2, int value3, int value4, int value5, int value6) {
      if (value >= 0 && value2 >= 0 && value3 >= 0 && value < value4 && value2 < value5 && value3 < value6) {
         Block block2 = iSchematic.getBlock(value, value2, value3);
         return block2 != null && block2 != Blocks.air && block2.isOpaqueCube();
      } else {
         return false;
      }
   }

   private void openSchematicsFolder() {
      try {
         File file2 = new File(this.mc.mcDataDir, "schematics");
         if (!file2.exists()) {
            file2.mkdirs();
         }

         if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file2);
         }
      } catch (Throwable throwable) {
         this.errorMessage = "Не вдалося відкрити папку: " + throwable.getMessage();
      }
   }

   private GuiMultiFormatLoad.PreviewData getOrLoadPreview(final GuiMultiFormatLoad.FileEntry var1) {
      final String var2 = var1.file.getAbsolutePath() + ":" + var1.file.lastModified();
      GuiMultiFormatLoad.PreviewData previewData = PREVIEW_CACHE.get(var2);
      if (previewData != null) {
         return previewData;
      } else {
         if (LOADING_KEYS.add(var2)) {
            PREVIEW_EXECUTOR.submit(
               new Runnable() {
                  @Override
                  public void run() {
                     try {
                        GuiMultiFormatLoad.PreviewData previewData2 = GuiMultiFormatLoad.buildPreviewData(var1.file);
                        GuiMultiFormatLoad.PREVIEW_CACHE.put(var2, previewData2);
                     } catch (Throwable throwable) {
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

   public static GuiMultiFormatLoad.PreviewData buildPreviewDataFromBytes(String text2, byte[] byteArray) throws Exception {
      String text3 = text2 != null ? text2.toLowerCase() : "";
      String text4 = ".schematic";
      if (text3.endsWith(".litematic")) {
         text4 = ".litematic";
      } else if (text3.endsWith(".schem")) {
         text4 = ".schem";
      } else if (text3.endsWith(".nbt")) {
         text4 = ".nbt";
      } else if (text3.endsWith(".bp")) {
         text4 = ".bp";
      } else if (text3.endsWith(".schemplus")) {
         text4 = ".schemplus";
      }

      File file2 = File.createTempFile("ans_prev_", text4);

      GuiMultiFormatLoad.PreviewData previewData;
      try {
         FileOutputStream fileOutputStream = new FileOutputStream(file2);

         try {
            fileOutputStream.write(byteArray);
         } finally {
            fileOutputStream.close();
         }

         previewData = buildPreviewData(file2);
      } finally {
         file2.delete();
      }

      return previewData;
   }

   public static GuiMultiFormatLoad.PreviewData buildPreviewData(File file2) throws Exception {
      MultiFormatLoader.LoadResult loadResult = MultiFormatLoader.load(file2);
      ISchematic iSchematic = loadResult.schematic;
      int width2 = iSchematic.getWidth();
      int height2 = iSchematic.getHeight();
      int length2 = iSchematic.getLength();
      byte value = 1;
      int value2 = width2 * height2 * length2;
      if (value2 > 600000) {
         value = 3;
      } else if (value2 > 120000) {
         value = 2;
      }

      int value3 = 0;
      ArrayList arrayList = new ArrayList();
      float amount = (width2 - 1) * 0.5F;
      float amount2 = (height2 - 1) * 0.5F;
      float amount3 = (length2 - 1) * 0.5F;
      short value4 = 12000;

      for (int index = 0; index < height2; index += value) {
         for (int index2 = 0; index2 < width2; index2 += value) {
            for (int index3 = 0; index3 < length2; index3 += value) {
               Block block2 = null;
               int value5 = index2;
               int value6 = index;
               int value7 = index3;
               if (value == 1) {
                  block2 = iSchematic.getBlock(index2, index, index3);
                  if (block2 == null || block2 == Blocks.air) {
                     continue;
                  }

                  value3++;
                  if (arrayList.size() >= value4
                     || isOpaqueAt(iSchematic, index2 + 1, index, index3, width2, height2, length2)
                        && isOpaqueAt(iSchematic, index2 - 1, index, index3, width2, height2, length2)
                        && isOpaqueAt(iSchematic, index2, index + 1, index3, width2, height2, length2)
                        && isOpaqueAt(iSchematic, index2, index - 1, index3, width2, height2, length2)
                        && isOpaqueAt(iSchematic, index2, index, index3 + 1, width2, height2, length2)
                        && isOpaqueAt(iSchematic, index2, index, index3 - 1, width2, height2, length2)) {
                     continue;
                  }
               } else {
                  for (int index4 = 0; index4 < value && index + index4 < height2; index4++) {
                     for (int index5 = 0; index5 < value && index2 + index5 < width2; index5++) {
                        for (int index6 = 0; index6 < value && index3 + index6 < length2; index6++) {
                           Block block3 = iSchematic.getBlock(index2 + index5, index + index4, index3 + index6);
                           if (block3 != null && block3 != Blocks.air) {
                              value3++;
                              if (block2 == null) {
                                 block2 = block3;
                                 value5 = index2 + index5;
                                 value6 = index + index4;
                                 value7 = index3 + index6;
                              }
                           }
                        }
                     }
                  }

                  if (block2 == null || arrayList.size() >= value4) {
                     continue;
                  }
               }

               int blockMetadata = iSchematic.getBlockMetadata(value5, value6, value7) & 15;
               IIcon[] iIconArray = new IIcon[6];
               boolean flag = false;

               for (int index7 = 0; index7 < 6; index7++) {
                  try {
                     IIcon iIcon = block2.getIcon(index7, blockMetadata);
                     if (iIcon != null) {
                        iIconArray[index7] = iIcon;
                        flag = true;
                     }
                  } catch (Throwable throwable) {
                  }
               }

               int value8 = 16777215;

               try {
                  value8 = block2.getRenderColor(blockMetadata);
                  if (!flag) {
                     value8 = block2.getMapColor(blockMetadata).colorValue;
                  }
               } catch (Throwable throwable2) {
               }

               float amount4 = value == 1 ? index2 - amount : index2 + value * 0.5F - 0.5F - amount;
               float amount5 = value == 1 ? index - amount2 : index + value * 0.5F - 0.5F - amount2;
               float amount6 = value == 1 ? index3 - amount3 : index3 + value * 0.5F - 0.5F - amount3;
               arrayList.add(new GuiMultiFormatLoad.BlockVoxel(amount4, amount5, amount6, iIconArray, value8, flag));
            }
         }
      }

      return new GuiMultiFormatLoad.PreviewData(width2, height2, length2, value3, value * 0.5F, (BlockVoxel[]) arrayList.toArray(new BlockVoxel[0]), null);
   }

   private static void addTexturedCube(Tessellator tessellator, float amount, float amount2, float amount3, float amount4, IIcon[] iIconArray, int value) {
      float amount5 = amount - amount4;
      float amount6 = amount + amount4;
      float amount7 = amount2 - amount4;
      float amount8 = amount2 + amount4;
      float amount9 = amount3 - amount4;
      float amount10 = amount3 + amount4;
      float amount11 = (value >> 16 & 0xFF) / 255.0F;
      float amount12 = (value >> 8 & 0xFF) / 255.0F;
      float amount13 = (value & 0xFF) / 255.0F;
      IIcon iIcon = iIconArray[1] != null ? iIconArray[1] : iIconArray[0];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11, amount12, amount13);
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         tessellator.addVertexWithUV(amount5, amount8, amount10, iIcon.getMinU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount8, amount10, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount8, amount9, iIcon.getMaxU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount5, amount8, amount9, iIcon.getMinU(), iIcon.getMinV());
      }

      iIcon = iIconArray[0] != null ? iIconArray[0] : iIconArray[1];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11 * 0.65F, amount12 * 0.65F, amount13 * 0.65F);
         tessellator.setNormal(0.0F, -1.0F, 0.0F);
         tessellator.addVertexWithUV(amount5, amount7, amount9, iIcon.getMinU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount6, amount7, amount9, iIcon.getMaxU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount6, amount7, amount10, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount5, amount7, amount10, iIcon.getMinU(), iIcon.getMaxV());
      }

      iIcon = iIconArray[2] != null ? iIconArray[2] : iIconArray[1];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11 * 0.82F, amount12 * 0.82F, amount13 * 0.82F);
         tessellator.setNormal(0.0F, 0.0F, -1.0F);
         tessellator.addVertexWithUV(amount6, amount8, amount9, iIcon.getMinU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount6, amount7, amount9, iIcon.getMinU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount5, amount7, amount9, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount5, amount8, amount9, iIcon.getMaxU(), iIcon.getMinV());
      }

      iIcon = iIconArray[3] != null ? iIconArray[3] : iIconArray[2];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11 * 0.9F, amount12 * 0.9F, amount13 * 0.9F);
         tessellator.setNormal(0.0F, 0.0F, 1.0F);
         tessellator.addVertexWithUV(amount5, amount8, amount10, iIcon.getMinU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount5, amount7, amount10, iIcon.getMinU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount7, amount10, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount8, amount10, iIcon.getMaxU(), iIcon.getMinV());
      }

      iIcon = iIconArray[4] != null ? iIconArray[4] : iIconArray[2];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11 * 0.75F, amount12 * 0.75F, amount13 * 0.75F);
         tessellator.setNormal(-1.0F, 0.0F, 0.0F);
         tessellator.addVertexWithUV(amount5, amount8, amount9, iIcon.getMinU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount5, amount7, amount9, iIcon.getMinU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount5, amount7, amount10, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount5, amount8, amount10, iIcon.getMaxU(), iIcon.getMinV());
      }

      iIcon = iIconArray[5] != null ? iIconArray[5] : iIconArray[2];
      if (iIcon != null) {
         tessellator.setColorOpaque_F(amount11 * 0.86F, amount12 * 0.86F, amount13 * 0.86F);
         tessellator.setNormal(1.0F, 0.0F, 0.0F);
         tessellator.addVertexWithUV(amount6, amount8, amount10, iIcon.getMinU(), iIcon.getMinV());
         tessellator.addVertexWithUV(amount6, amount7, amount10, iIcon.getMinU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount7, amount9, iIcon.getMaxU(), iIcon.getMaxV());
         tessellator.addVertexWithUV(amount6, amount8, amount9, iIcon.getMaxU(), iIcon.getMinV());
      }
   }

   private static void addColoredCube(Tessellator tessellator, float amount, float amount2, float amount3, float amount4, int value) {
      float amount5 = amount - amount4;
      float amount6 = amount + amount4;
      float amount7 = amount2 - amount4;
      float amount8 = amount2 + amount4;
      float amount9 = amount3 - amount4;
      float amount10 = amount3 + amount4;
      float amount11 = (value >> 16 & 0xFF) / 255.0F;
      float amount12 = (value >> 8 & 0xFF) / 255.0F;
      float amount13 = (value & 0xFF) / 255.0F;
      tessellator.setColorOpaque_F(amount11, amount12, amount13);
      tessellator.addVertex(amount5, amount8, amount10);
      tessellator.addVertex(amount6, amount8, amount10);
      tessellator.addVertex(amount6, amount8, amount9);
      tessellator.addVertex(amount5, amount8, amount9);
      tessellator.setColorOpaque_F(amount11 * 0.65F, amount12 * 0.65F, amount13 * 0.65F);
      tessellator.addVertex(amount5, amount7, amount9);
      tessellator.addVertex(amount6, amount7, amount9);
      tessellator.addVertex(amount6, amount7, amount10);
      tessellator.addVertex(amount5, amount7, amount10);
      tessellator.setColorOpaque_F(amount11 * 0.82F, amount12 * 0.82F, amount13 * 0.82F);
      tessellator.addVertex(amount6, amount8, amount9);
      tessellator.addVertex(amount6, amount7, amount9);
      tessellator.addVertex(amount5, amount7, amount9);
      tessellator.addVertex(amount5, amount8, amount9);
      tessellator.setColorOpaque_F(amount11 * 0.9F, amount12 * 0.9F, amount13 * 0.9F);
      tessellator.addVertex(amount5, amount8, amount10);
      tessellator.addVertex(amount5, amount7, amount10);
      tessellator.addVertex(amount6, amount7, amount10);
      tessellator.addVertex(amount6, amount8, amount10);
      tessellator.setColorOpaque_F(amount11 * 0.75F, amount12 * 0.75F, amount13 * 0.75F);
      tessellator.addVertex(amount5, amount8, amount9);
      tessellator.addVertex(amount5, amount7, amount9);
      tessellator.addVertex(amount5, amount7, amount10);
      tessellator.addVertex(amount5, amount8, amount10);
      tessellator.setColorOpaque_F(amount11 * 0.86F, amount12 * 0.86F, amount13 * 0.86F);
      tessellator.addVertex(amount6, amount8, amount10);
      tessellator.addVertex(amount6, amount7, amount10);
      tessellator.addVertex(amount6, amount7, amount9);
      tessellator.addVertex(amount6, amount8, amount9);
   }

   private void drawSchematicPreview(GuiMultiFormatLoad.FileEntry fileEntry, int value, int value2) {
      renderPreviewPopup(this.getOrLoadPreview(fileEntry), this, value, value2, this.cachedScaleFactor);
   }

   public static void renderPreviewPopup(GuiMultiFormatLoad.PreviewData previewData, GuiScreen guiScreen, int value, int value2, int value3) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      FontRenderer fontRenderer2 = AnsFont.get();
      short value4 = 192;
      short value5 = 192;
      int min2 = Math.min(value + 14, guiScreen.width - value4 - 6);
      int max2 = Math.max(6, Math.min(value2 - 24, guiScreen.height - value5 - 6));
      DarkPurpleStyle.drawOrnatePanel(min2, max2, value4, value5, DarkPurpleStyle.PANEL_BG, DarkPurpleStyle.BORDER_PURPLE);
      guiScreen.drawCenteredString(fontRenderer2, "§dПрев'ю схеми", min2 + value4 / 2, max2 + 6, DarkPurpleStyle.TEXT_PRIMARY);
      if (previewData == LOADING_SENTINEL) {
         guiScreen.drawCenteredString(fontRenderer2, "§7Завантаження прев'ю...", min2 + value4 / 2, max2 + value5 / 2, DarkPurpleStyle.TEXT_MUTED);
      } else if (previewData.error != null) {
         guiScreen.drawCenteredString(fontRenderer2, "§c" + previewData.error, min2 + value4 / 2, max2 + value5 / 2, -43691);
      } else {
         String text2 = "§7" + previewData.w + "x" + previewData.h + "x" + previewData.l + "  |  " + previewData.totalBlocks + " бл.";
         guiScreen.drawCenteredString(fontRenderer2, text2, min2 + value4 / 2, max2 + 18, DarkPurpleStyle.TEXT_MUTED);
         float amount = (previewData.w + previewData.l) * 0.72F;
         float amount2 = previewData.h * 0.92F + (previewData.w + previewData.l) * 0.25F;
         float min3 = Math.min(138.0F / Math.max(1.0F, amount), 124.0F / Math.max(1.0F, amount2));
         float amount3 = (float)(System.currentTimeMillis() % 10000L / 10000.0 * 360.0);
         int max3 = Math.max(1, value3);
         int value6 = (min2 + 2) * max3;
         int value7 = minecraft2.displayHeight - (max2 + value5 - 2) * max3;
         int value8 = (value4 - 4) * max3;
         int value9 = (value5 - 30) * max3;
         GL11.glPushMatrix();
         GL11.glPushAttrib(24832);

         try {
            GL11.glEnable(3089);
            GL11.glScissor(value6, value7, Math.max(1, value8), Math.max(1, value9));
            GL11.glClear(256);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glTranslatef(min2 + value4 * 0.5F, max2 + 108.0F, 220.0F);
            GL11.glScalef(min3, -min3, min3);
            GL11.glRotatef(26.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(amount3, 0.0F, 1.0F, 0.0F);
            minecraft2.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            GL11.glEnable(3553);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            boolean flag = false;

            for (int index = 0; index < previewData.blocks.length; index++) {
               GuiMultiFormatLoad.BlockVoxel blockVoxel = previewData.blocks[index];
               if (blockVoxel.hasIcons) {
                  addTexturedCube(tessellator, blockVoxel.x, blockVoxel.y, blockVoxel.z, previewData.voxelHalf, blockVoxel.icons, blockVoxel.color);
               } else {
                  flag = true;
               }
            }

            tessellator.draw();
            if (flag) {
               GL11.glDisable(3553);
               tessellator.startDrawingQuads();

               for (int index2 = 0; index2 < previewData.blocks.length; index2++) {
                  GuiMultiFormatLoad.BlockVoxel blockVoxel2 = previewData.blocks[index2];
                  if (!blockVoxel2.hasIcons) {
                     addColoredCube(tessellator, blockVoxel2.x, blockVoxel2.y, blockVoxel2.z, previewData.voxelHalf, blockVoxel2.color);
                  }
               }

               tessellator.draw();
               GL11.glEnable(3553);
            }
         } finally {
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(3089);
            GL11.glPopAttrib();
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private String sortArrow(GuiMultiFormatLoad.SortMode sortMode2) {
      if (this.sortMode != sortMode2) {
         return "";
      } else {
         return this.sortAsc ? " §d▲" : " §d▼";
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(
         this.fontRendererObj, "§lВибір схеми (.schematic / .litematic / .schem / .bp / .nbt)", this.panelX + this.panelW / 2, this.panelY + 10, DarkPurpleStyle.TEXT_PRIMARY
      );
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Папка: minecraft/schematics/  |  Показано: " + this.files.size() + " з " + this.allFiles.size(),
         this.panelX + this.panelW / 2,
         this.panelY + 23,
         DarkPurpleStyle.TEXT_MUTED
      );
      DarkPurpleStyle.field(this.tfSearch);
      if (this.searchQuery.isEmpty() && !this.tfSearch.isFocused()) {
         this.fontRendererObj.drawString("§8Пошук за назвою або автором...", this.panelX + 21, this.panelY + 62, DarkPurpleStyle.TEXT_MUTED);
      }

      String text2 = "§7Сорт: "
         + (this.sortMode == GuiMultiFormatLoad.SortMode.NAME ? "Назва" : (this.sortMode == GuiMultiFormatLoad.SortMode.DATE ? "Дата" : "Тип"))
         + (this.sortAsc ? " ▲" : " ▼");
      this.fontRendererObj.drawString(text2, this.panelX + 278, this.panelY + 62, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("§7Тип" + this.sortArrow(GuiMultiFormatLoad.SortMode.TYPE), this.listX + 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("§7Назва схеми" + this.sortArrow(GuiMultiFormatLoad.SortMode.NAME), this.listX + 88, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      if (this.listW >= 460) this.fontRendererObj.drawString("§7Взято у (Автор)", this.listX + 320, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      String text3 = "§7Дата створення" + this.sortArrow(GuiMultiFormatLoad.SortMode.DATE);
      this.fontRendererObj.drawString(text3, this.listX + this.listW - this.fontRendererObj.getStringWidth(text3) - 8, this.listY - 12, DarkPurpleStyle.TEXT_MUTED);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      int value3 = -1;
      if (this.files.isEmpty()) {
         String text4 = this.allFiles.isEmpty() ? "Файлів не знайдено в папці schematics/" : "За вашим запитом схем не знайдено";
         this.drawCenteredString(this.fontRendererObj, text4, this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED);
      } else {
         for (int index = 0; index < this.visibleRows; index++) {
            int value4 = this.scrollOffset + index;
            if (value4 >= this.files.size()) {
               break;
            }

            GuiMultiFormatLoad.FileEntry fileEntry = this.files.get(value4);
            int value5 = this.listY + 4 + index * 20;
            boolean flag = !this.renameMode && value >= this.listX && value <= this.listX + this.listW && value2 >= value5 - 1 && value2 <= value5 + 20 - 3;
            if (flag) {
               value3 = value4;
            }

            if (value4 == this.selectedIndex) {
               Gui.drawRect(this.listX + 2, value5 - 1, this.listX + this.listW - 2, value5 + 20 - 3, DarkPurpleStyle.SELECTED);
            } else if (flag) {
               Gui.drawRect(this.listX + 2, value5 - 1, this.listX + this.listW - 2, value5 + 20 - 3, DarkPurpleStyle.ROW);
            }

            this.fontRendererObj.drawString(fileEntry.badge, this.listX + 6, value5 + 4, DarkPurpleStyle.TEXT_PRIMARY);
            int stringWidth = this.fontRendererObj.getStringWidth(fileEntry.dateStr);
            int value6 = Math.min(224, this.listW - stringWidth - 104);
            String text5 = fileEntry.name;
            if (this.fontRendererObj.getStringWidth(text5) > value6) {
               text5 = this.fontRendererObj.trimStringToWidth(text5, value6 - 8) + "...";
            }

            this.fontRendererObj.drawString(fileEntry.nameColor + text5, this.listX + 88, value5 + 4, DarkPurpleStyle.TEXT_PRIMARY);
            String text6 = fileEntry.takenAuthor != null ? "§d" + fileEntry.takenAuthor : "§8—";
            if (this.listW >= 460) this.fontRendererObj.drawString(text6, this.listX + 320, value5 + 4, DarkPurpleStyle.TEXT_MUTED);
            this.fontRendererObj.drawString("§7" + fileEntry.dateStr, this.listX + this.listW - stringWidth - 8, value5 + 4, DarkPurpleStyle.TEXT_MUTED);
         }
      }

      if (this.errorMessage != null) {
         this.drawCenteredString(this.fontRendererObj, "§c" + this.errorMessage, this.panelX + this.panelW / 2, this.panelY + this.panelH - 44, -43691);
      }

      if (this.renameMode) {
         short value7 = 280;
         byte value8 = 86;
         int value9 = this.panelX + (this.panelW - value7) / 2;
         int value10 = this.panelY + (this.panelH - value8) / 2;
         DarkPurpleStyle.dim(this.width, this.height);
         DarkPurpleStyle.drawOrnatePanel(value9, value10, value7, value8, DarkPurpleStyle.PANEL_BG, DarkPurpleStyle.BORDER_PURPLE);
         this.drawCenteredString(this.fontRendererObj, "§lПерейменувати схему", value9 + value7 / 2, value10 + 10, DarkPurpleStyle.TEXT_PRIMARY);
         DarkPurpleStyle.field(this.tfRename);
      }

      super.drawScreen(value, value2, amount);
      if (!this.renameMode && value3 >= 0 && value3 < this.files.size()) {
         this.drawSchematicPreview(this.files.get(value3), value, value2);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static class BlockVoxel {
      final float x;
      final float y;
      final float z;
      final IIcon[] icons;
      final int color;
      final boolean hasIcons;

      BlockVoxel(float amount, float amount2, float amount3, IIcon[] iIconArray, int value, boolean flag) {
         this.x = amount;
         this.y = amount2;
         this.z = amount3;
         this.icons = iIconArray;
         this.color = value;
         this.hasIcons = flag;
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

      FileEntry(File file2, long value, String text2, String text3) {
         this.file = file2;
         this.name = file2.getName();
         String text4 = this.name.toLowerCase();
         if (text4.endsWith(".schematic")) {
            this.ext = ".schematic";
            this.badge = "§a[SCHEMATIC]";
            this.nameColor = "§a";
         } else if (text4.endsWith(".litematic")) {
            this.ext = ".litematic";
            this.badge = "§b[LITEMATIC]";
            this.nameColor = "§b";
         } else if (text4.endsWith(".schem")) {
            this.ext = ".schem";
            this.badge = "§d[SCHEM]";
            this.nameColor = "§d";
         } else if (text4.endsWith(".bp")) {
            this.ext = ".bp";
            this.badge = "§6[BP]";
            this.nameColor = "§6";
         } else if (text4.endsWith(".nbt")) {
            this.ext = ".nbt";
            this.badge = "§e[NBT]";
            this.nameColor = "§e";
         } else {
            this.ext = ".schemplus";
            this.badge = "§9[SCHEM+]";
            this.nameColor = "§9";
         }

         this.timestamp = value;
         this.dateStr = text2;
         this.takenAuthor = text3;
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

      PreviewData(int value, int value2, int value3, int value4, float amount, GuiMultiFormatLoad.BlockVoxel[] blockVoxelArray, String text2) {
         this.w = value;
         this.h = value2;
         this.l = value3;
         this.totalBlocks = value4;
         this.voxelHalf = amount;
         this.blocks = blockVoxelArray;
         this.error = text2;
      }
   }

   private static enum SortMode {
      NAME,
      DATE,
      TYPE;
   }
}


