package com.ans.autobuilder.client.gui;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.gui.GuiAnsStudio;
import com.ans.aistudio.proxy.ClientProxy;
import com.ans.autobuilder.client.LiveClientState;
import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketLiveAction;
import com.ans.autobuilder.network.PacketPublicListRequest;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public final class GuiLiveEditor extends GuiScreen {
   private final GuiScreen parent;
   private final ClientPublicCache.PublicItem entry;
   private LiveClientState.Session state;
   private GuiTextField material;
   private GuiButton save;
   private GuiButton undo;
   private GuiButton layerUp;
   private GuiButton layerDown;
   private GuiButton toggle;
   private final Viewport3DRenderer viewport = new Viewport3DRenderer();
   private final Map<Integer, BlockEntry> blockCache = new HashMap<>();
   private StudioDocument preview;
   private int[] previous;
   private int[] previewSource;
   private long previewVersion = -1L;
   private long lastRequest;
   private int retries;
   private int layer;
   private int ox;
   private int oz;
   private int cell = 6;
   private int gx;
   private int gy;
   private int gw;
   private int gh;
   private int nx;
   private int nz;
   private int brush = 16;
   private boolean threeD;
   private boolean confirmSave;
   private boolean opened;
   private boolean dragging;
   private int mouseLastX;
   private int mouseLastY;
   private String inputStatus = "";

   public GuiLiveEditor(GuiScreen guiScreen, ClientPublicCache.PublicItem publicItem) {
      this.parent = guiScreen;
      this.entry = publicItem;
      this.viewport.showHandles = false;
      this.viewport.grid = false;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      if (!this.opened) {
         this.opened = true;
         this.state = new LiveClientState.Session(
            this.entry.id, this.mc.thePlayer == null ? "" : this.mc.thePlayer.getUniqueID().toString()
         );
         LiveClientState.open(this.entry.id);
         this.send(0, 0, 0, 0, 0, 0);
         this.lastRequest = System.currentTimeMillis();
      }

      this.build();
   }

   private GuiButton add(int value2, int value3, int value4, int value5, String text2, boolean flag) {
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(value2, value3, value4, Math.max(1, value5), 18, text2, flag);
      this.buttonList.add(styledButton);
      return styledButton;
   }

   private void build() {
      this.buttonList.clear();
      this.gx = 9;
      this.gy = 84;
      this.gw = this.width - 18;
      this.gh = Math.max(12, this.height - this.gy - 56);
      int value2 = (this.width - 24) / 5;
      this.add(1, 8, 24, value2, "Назад", false);
      this.add(2, 12 + value2, 24, value2, "Синхрон.", false);
      this.toggle = this.add(3, 16 + 2 * value2, 24, value2, this.threeD ? "2D шари" : "3D огляд", false);
      this.undo = this.add(4, 20 + 3 * value2, 24, value2, "Скасувати", false);
      this.save = this.add(5, 24 + 4 * value2, 24, value2, this.confirmSave ? "Точно зберегти?" : "Зберегти версію", true);
      int value3 = (this.width - 28) / 4;
      this.layerDown = this.add(6, 9, 45, value3, "Шар –", false);
      this.layerUp = this.add(7, 13 + value3, 45, value3, "Шар +", false);
      this.add(8, 17 + 2 * value3, 45, value3, "Зум –", false);
      this.add(9, 21 + 3 * value3, 45, value3, "Зум +", false);
      String text2 = this.material == null ? "minecraft:stone" : this.material.getText();
      this.material = new GuiTextField(this.fontRendererObj, 9, 66, Math.max(40, this.width - 198), 16);
      this.material.setMaxStringLength(128);
      this.material.setText(text2);
      this.add(10, this.width - 185, 65, 58, "Блок", false);
      this.add(11, this.width - 123, 65, 56, "Гумка", false);
      this.add(12, this.width - 63, 65, 54, "Копія", false);
      this.geometry();
   }

   private void geometry() {
      this.nx = Math.max(1, this.gw / this.cell);
      this.nz = Math.max(1, this.gh / this.cell);
      if (this.state != null && this.state.cells != null) {
         this.nx = Math.min(this.nx, this.state.width);
         this.nz = Math.min(this.nz, this.state.length);
         this.ox = Math.max(0, Math.min(this.ox, this.state.width - this.nx));
         this.oz = Math.max(0, Math.min(this.oz, this.state.length - this.nz));
         this.layer = Math.max(0, Math.min(this.layer, this.state.height - 1));
      }
   }

   private void send(int value2, int value3, int value4, int value5, int value6, int value7) {
      if (this.mc.thePlayer != null) {
         PacketHandler.INSTANCE
            .sendToServer(new PacketLiveAction(value2, this.entry.id, this.state == null ? 0L : this.state.version, value3, value4, value5, value6, value7));
      }
   }

   private void sendEdit(LiveClientState.Edit edit) {
      if (edit != null) {
         int value2 = edit.index % this.state.width;
         int value3 = edit.index / this.state.width % this.state.length;
         int value4 = edit.index / (this.state.width * this.state.length);
         this.send(3, value2, value4, value3, edit.after >>> 4, edit.after & 15);
      }
   }

   private BlockEntry block(int value2) {
      BlockEntry blockEntry = this.blockCache.get(value2);
      if (blockEntry != null) {
         return blockEntry;
      } else {
         int value3 = value2 >>> 4;
         if (value3 == 0) {
            blockEntry = BlockEntry.AIR;
         } else {
            Block block2 = Block.getBlockById(value3);
            if (block2 != null && block2 != Blocks.air) {
               blockEntry = new BlockEntry(block2, value2 & 15);
            } else {
               blockEntry = new BlockEntry(Blocks.wool, 2);
            }
         }

         this.blockCache.put(value2, blockEntry);
         return blockEntry;
      }
   }

   private boolean exact(int value2) {
      return value2 >>> 4 == 0 || Block.getBlockById(value2 >>> 4) != null && Block.getBlockById(value2 >>> 4) != Blocks.air;
   }

   private boolean parseMaterial() {
      String text2 = this.material.getText().trim();
      int value2 = 0;
      int lastIndexOf2 = text2.lastIndexOf(58);
      String text3 = text2;
      if (lastIndexOf2 > text2.indexOf(58) && lastIndexOf2 > 0) {
         try {
            value2 = Integer.parseInt(text2.substring(lastIndexOf2 + 1));
            text3 = text2.substring(0, lastIndexOf2);
         } catch (NumberFormatException numberFormatException) {
            this.inputStatus = "Формат mod:block:meta";
            return false;
         }
      }

      if (!text3.contains(":")) {
         text3 = "minecraft:" + text3;
      }

      Block block2 = (Block)GameData.getBlockRegistry().getObject(text3);
      if (block2 == null || block2 == Blocks.air) {
         block2 = Block.getBlockFromName(text3);
      }

      if (value2 >= 0 && value2 <= 15 && block2 != null && (block2 != Blocks.air || text3.equals("minecraft:air"))) {
         int idFromBlock = Block.getIdFromBlock(block2);
         if (idFromBlock >= 0 && idFromBlock <= 65535) {
            this.brush = idFromBlock == 0 ? 0 : idFromBlock << 4 | value2;
            this.inputStatus = "Пензель: " + this.material.getText();
            return true;
         } else {
            this.inputStatus = "ID блоку поза діапазоном";
            return false;
         }
      } else {
         this.inputStatus = "Невідомий блок або meta";
         return false;
      }
   }

   private void refreshPreview() {
      if (this.threeD && this.state.ready) {
         if (this.preview == null || this.previewSource != this.state.cells || this.previous == null) {
            this.preview = new StudioDocument(this.entry.name, this.state.width, this.state.height, this.state.length);
            this.previous = new int[this.state.cells.length];
            Arrays.fill(this.previous, -1);
            this.previewVersion = -1L;
            this.previewSource = this.state.cells;
         }

         if (this.previewVersion != this.state.version) {
            for (int index2 = 0; index2 < this.state.cells.length; index2++) {
               if (this.previous[index2] != this.state.cells[index2]) {
                  this.preview
                     .setBlockRaw(
                        index2 % this.state.width,
                        index2 / (this.state.width * this.state.length),
                        index2 / this.state.width % this.state.length,
                        this.block(this.state.cells[index2])
                     );
                  this.previous[index2] = this.state.cells[index2];
               }
            }

            this.previewVersion = this.state.version;
         }
      }
   }

   public void updateScreen() {
      if (this.state != null) {
         this.material.updateCursorCounter();
         LiveClientState.drain(this.state);
         long currentTimeMillis2 = System.currentTimeMillis();
         if (this.state.timedOut(currentTimeMillis2)) {
            this.state.needResync("Відповіді сервера немає; синхронізуємо");
         }

         if (this.state.resync && !this.state.closed && currentTimeMillis2 - this.lastRequest > 1000L) {
            this.resync();
         }

         if (this.state.ready) {
            this.retries = 0;
         }

         if (!this.state.ready && !this.state.closed && !this.state.resync && currentTimeMillis2 - this.lastRequest > 3500L && this.retries < 3) {
            this.retries++;
            this.resync();
         }

         if (!this.state.ready && !this.state.closed && !this.state.resync && currentTimeMillis2 - this.lastRequest > 15000L) {
            this.state.status = "Немає відповіді сервера. Спробуйте Синхрон.";
         }

         if (this.state.closed) {
            this.confirmSave = false;
            this.preview = null;
            this.previous = null;
            this.previewSource = null;
         }

         this.geometry();
         this.undo.enabled = this.state.canUndo();
         this.save.enabled = this.state.editable();
         this.layerUp.enabled = this.state.ready && !this.threeD && this.layer < this.state.height - 1;
         this.layerDown.enabled = this.state.ready && !this.threeD && this.layer > 0;
         this.save.displayString = this.confirmSave ? "Точно?" : "Зберегти версію";
         this.refreshPreview();
      }
   }

   private void resync() {
      this.state.requestResync();
      this.lastRequest = System.currentTimeMillis();
      this.send(2, 0, 0, 0, 0, 0);
   }

   private void copyToStudio() {
      if (this.state.ready && this.state.cells != null) {
         StudioDocument studioDocument = new StudioDocument(this.entry.name + " (копія)", this.state.width, this.state.height, this.state.length);

         for (int index2 = 0; index2 < this.state.cells.length; index2++) {
            int value2 = this.state.cells[index2];
            if (!this.exact(value2)) {
               this.inputStatus = "Неможливо скопіювати відсутні блоки";
               return;
            }

            studioDocument.setBlockRaw(
               index2 % this.state.width, index2 / (this.state.width * this.state.length), index2 / this.state.width % this.state.length, this.block(value2)
            );
         }

         StudioDocument studioDocument2 = ClientProxy.getActiveDocument();
         studioDocument2.acceptGenerated(studioDocument);
         this.mc.displayGuiScreen(new GuiAnsStudio(studioDocument2, 0));
      } else {
         this.inputStatus = "Дочекайтесь синхронізації";
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.enabled) {
         if (guiButton.id != 5) {
            this.confirmSave = false;
         }

         switch (guiButton.id) {
            case 1:
               this.mc.displayGuiScreen(this.parent);
               break;
            case 2:
               if (!this.state.closed) {
                  this.retries = 0;
                  this.resync();
               }
               break;
            case 3:
               this.threeD = !this.threeD;
               this.toggle.displayString = this.threeD ? "2D шари" : "3D огляд";
               this.refreshPreview();
               break;
            case 4:
               this.sendEdit(this.state.beginUndo());
               break;
            case 5:
               if (!this.confirmSave) {
                  this.confirmSave = true;
                  this.inputStatus = "Підтвердіть: нова серверна версія, сесію закриє всім";
               } else if (this.state.editable()) {
                  this.state.beginSave();
                  this.send(4, 0, 0, 0, 0, 0);
                  this.confirmSave = false;
               }
               break;
            case 6:
               this.layer--;
               this.geometry();
               break;
            case 7:
               this.layer++;
               this.geometry();
               break;
            case 8:
               if (this.threeD) {
                  this.viewport.zoom = Math.max(0.2F, this.viewport.zoom * 0.85F);
               } else {
                  this.cell = Math.max(3, this.cell - 1);
                  this.geometry();
               }
               break;
            case 9:
               if (this.threeD) {
                  this.viewport.zoom = Math.min(5.0F, this.viewport.zoom * 1.15F);
               } else {
                  this.cell = Math.min(20, this.cell + 1);
                  this.geometry();
               }
               break;
            case 10:
               this.parseMaterial();
               break;
            case 11:
               this.brush = 0;
               this.material.setText("minecraft:air");
               this.inputStatus = "Гумка";
               break;
            case 12:
               this.copyToStudio();
         }
      }
   }

   private boolean inGrid(int value2, int value3) {
      return value2 >= this.gx && value3 >= this.gy && value2 < this.gx + this.gw && value3 < this.gy + this.gh;
   }

   protected void mouseClicked(int value2, int value3, int value4) {
      this.material.mouseClicked(value2, value3, value4);
      super.mouseClicked(value2, value3, value4);
      if (this.inGrid(value2, value3) && this.state.ready) {
         this.confirmSave = false;
         if (!this.threeD) {
            int value5 = (value2 - this.gx) / this.cell;
            int value6 = (value3 - this.gy) / this.cell;
            if (value5 < this.nx && value6 < this.nz) {
               int value7 = this.ox + value5;
               int value8 = this.oz + value6;
               if (value4 == 1) {
                  this.brush = this.state.value(value7, this.layer, value8);
                  if (this.exact(this.brush)) {
                     this.material.setText(this.block(this.brush).getSpec());
                     this.inputStatus = "Піпетка";
                  } else {
                     this.brush = 0;
                     this.material.setText("minecraft:air");
                     this.inputStatus = "Відсутній блок, піпетка недоступна";
                  }
               } else if (value4 == 0 && this.state.editable()) {
                  this.sendEdit(this.state.begin(value7, this.layer, value8, this.brush));
               }
            }
         } else {
            if (value4 == 0 || value4 == 1) {
               this.dragging = true;
               this.mouseLastX = value2;
               this.mouseLastY = value3;
            }
         }
      }
   }

   protected void mouseClickMove(int value2, int value3, int value4, long value5) {
      if (this.threeD && this.dragging) {
         this.viewport.yaw = this.viewport.yaw + (value2 - this.mouseLastX) * 0.8F;
         this.viewport.pitch = Math.max(-89.0F, Math.min(89.0F, this.viewport.pitch + (value3 - this.mouseLastY) * 0.8F));
         this.mouseLastX = value2;
         this.mouseLastY = value3;
      }
   }

   protected void keyTyped(char character, int value2) {
      if (value2 == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (this.material.isFocused() && value2 == 28) {
         this.parseMaterial();
         this.material.setFocused(false);
      } else if (!this.material.textboxKeyTyped(character, value2)) {
         if (this.threeD) {
            if (value2 == 203) {
               this.viewport.yaw -= 10.0F;
            }

            if (value2 == 205) {
               this.viewport.yaw += 10.0F;
            }

            if (value2 == 200) {
               this.viewport.pitch = Math.min(89.0F, this.viewport.pitch + 10.0F);
            }

            if (value2 == 208) {
               this.viewport.pitch = Math.max(-89.0F, this.viewport.pitch - 10.0F);
            }
         } else {
            int shiftKeyDown = GuiScreen.isShiftKeyDown() ? 10 : 1;
            if (value2 == 203) {
               this.ox -= shiftKeyDown;
            }

            if (value2 == 205) {
               this.ox += shiftKeyDown;
            }

            if (value2 == 200) {
               this.oz -= shiftKeyDown;
            }

            if (value2 == 208) {
               this.oz += shiftKeyDown;
            }

            this.geometry();
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0 && this.state.ready) {
         if (this.threeD) {
            this.viewport.zoom = Math.max(0.2F, Math.min(5.0F, this.viewport.zoom * (eventDWheel > 0 ? 1.1F : 0.9F)));
         } else {
            this.layer += eventDWheel > 0 ? 1 : -1;
            this.geometry();
         }
      }
   }

   private void drawGrid(int value2, int value3) {
      drawRect(this.gx, this.gy, this.gx + this.gw, this.gy + this.gh, DarkPurpleStyle.INSET);
      if (this.state.ready) {
         GL11.glDisable(3553);
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();

         for (int index2 = 0; index2 < this.nz; index2++) {
            for (int index3 = 0; index3 < this.nx; index3++) {
               int value4 = this.state.value(this.ox + index3, this.layer, this.oz + index2);
               int colorRGB = value4 == 0 ? 2696244 : this.block(value4).getColorRGB();
               if (this.cell > 3) {
                  int value5 = this.gy + index2 * this.cell;
                  int value6 = this.gx + index3 * this.cell;
                  quad(tessellator, colorRGB, value6 + 1, value5 + 1, value6 + this.cell, value5 + this.cell);
               } else {
                  int value7 = this.gy + index2 * this.cell;
                  int value8 = this.gx + index3 * this.cell;
                  quad(tessellator, colorRGB, value8, value7, value8 + this.cell, value7 + this.cell);
               }
            }
         }

         tessellator.draw();
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.inGrid(value2, value3)) {
            int value9 = (value2 - this.gx) / this.cell;
            int value10 = (value3 - this.gy) / this.cell;
            if (value9 < this.nx && value10 < this.nz) {
               drawRect(this.gx + value9 * this.cell, this.gy + value10 * this.cell, this.gx + (value9 + 1) * this.cell, this.gy + value10 * this.cell + 1, -1);
               drawRect(
                  this.gx + value9 * this.cell, this.gy + (value10 + 1) * this.cell - 1, this.gx + (value9 + 1) * this.cell, this.gy + (value10 + 1) * this.cell, -1
               );
               int value11 = this.state.value(this.ox + value9, this.layer, this.oz + value10);
               this.text(
                  "X "
                     + (this.ox + value9)
                     + " Y "
                     + this.layer
                     + " Z "
                     + (this.oz + value10)
                     + " | "
                     + (this.exact(value11) ? this.block(value11).getSpec() : "Невідомий ID " + (value11 >>> 4)),
                  9,
                  this.height - 47,
                  DarkPurpleStyle.TEXT_PRIMARY
               );
            }
         }
      }
   }

   private static void quad(Tessellator tessellator, int value2, int value3, int value4, int value5, int value6) {
      tessellator.setColorOpaque_I(value2 & 16777215);
      tessellator.addVertex(value3, value6, 0.0);
      tessellator.addVertex(value5, value6, 0.0);
      tessellator.addVertex(value5, value4, 0.0);
      tessellator.addVertex(value3, value4, 0.0);
   }

   private void text(String text2, int value2, int value3, int value4) {
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(text2, Math.max(1, this.width - value2 - 7)), value2, value3, value4);
   }

   public void drawScreen(int value2, int value3, float amount) {
      DarkPurpleStyle.drawOrnatePanel(5, 5, this.width - 10, this.height - 10);
      this.text(
         this.entry.name
            + " | Live "
            + (this.state.ready ? (this.state.canEdit ? "редактор" : "перегляд") : "")
            + " | v"
            + this.state.version
            + " | учасників "
            + this.state.viewers,
         9,
         12,
         DarkPurpleStyle.ACCENT_GLOW
      );
      DarkPurpleStyle.field(this.material);
      if (this.threeD) {
         drawRect(this.gx, this.gy, this.gx + this.gw, this.gy + this.gh, DarkPurpleStyle.INSET);
         if (this.state.ready && this.preview != null) {
            this.viewport.render(this.preview, this.gx, this.gy, this.gw, this.gh);
         }

         this.text("3D перегляд; перейдіть у 2D для редагування", 9, this.height - 47, DarkPurpleStyle.TEXT_MUTED);
      } else {
         this.drawGrid(value2, value3);
      }

      this.text(
         this.state.ready
            ? "Y " + this.layer + "/" + (this.state.height - 1) + " · X " + this.ox + " Z " + this.oz + " · стрілки рух / колесо шар / ПКМ піпетка"
            : "",
         9,
         this.height - 36,
         DarkPurpleStyle.TEXT_MUTED
      );
      this.text(this.state.status + " | " + this.inputStatus, 9, this.height - 24, DarkPurpleStyle.TEXT_PRIMARY);
      this.text("Зміни в RAM до «Зберегти версію»; копія лише блоків, без NBT.", 9, this.height - 13, DarkPurpleStyle.TEXT_MUTED);
      super.drawScreen(value2, value3, amount);
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      if (this.opened) {
         try {
            if (!this.state.closed) {
               this.send(1, 0, 0, 0, 0, 0);
            } else if (this.mc.thePlayer != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
            }
         } finally {
            LiveClientState.close(this.entry.id);
            this.opened = false;
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
