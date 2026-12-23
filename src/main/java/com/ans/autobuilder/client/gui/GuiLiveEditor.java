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

   public GuiLiveEditor(GuiScreen var1, ClientPublicCache.PublicItem var2) {
      this.parent = var1;
      this.entry = var2;
      this.viewport.showHandles = false;
      this.viewport.grid = false;
   }

   public void func_73866_w_() {
      Keyboard.enableRepeatEvents(true);
      if (!this.opened) {
         this.opened = true;
         this.state = new LiveClientState.Session(
            this.entry.id, this.field_146297_k.field_71439_g == null ? "" : this.field_146297_k.field_71439_g.func_110124_au().toString()
         );
         LiveClientState.open(this.entry.id);
         this.send(0, 0, 0, 0, 0, 0);
         this.lastRequest = System.currentTimeMillis();
      }

      this.build();
   }

   private GuiButton add(int var1, int var2, int var3, int var4, String var5, boolean var6) {
      DarkPurpleStyle.StyledButton var7 = new DarkPurpleStyle.StyledButton(var1, var2, var3, Math.max(1, var4), 18, var5, var6);
      this.field_146292_n.add(var7);
      return var7;
   }

   private void build() {
      this.field_146292_n.clear();
      this.gx = 9;
      this.gy = 84;
      this.gw = this.field_146294_l - 18;
      this.gh = Math.max(12, this.field_146295_m - this.gy - 56);
      int var1 = (this.field_146294_l - 24) / 5;
      this.add(1, 8, 24, var1, "Назад", false);
      this.add(2, 12 + var1, 24, var1, "Синхрон.", false);
      this.toggle = this.add(3, 16 + 2 * var1, 24, var1, this.threeD ? "2D шари" : "3D огляд", false);
      this.undo = this.add(4, 20 + 3 * var1, 24, var1, "Скасувати", false);
      this.save = this.add(5, 24 + 4 * var1, 24, var1, this.confirmSave ? "Точно зберегти?" : "Зберегти версію", true);
      int var2 = (this.field_146294_l - 28) / 4;
      this.layerDown = this.add(6, 9, 45, var2, "Шар –", false);
      this.layerUp = this.add(7, 13 + var2, 45, var2, "Шар +", false);
      this.add(8, 17 + 2 * var2, 45, var2, "Зум –", false);
      this.add(9, 21 + 3 * var2, 45, var2, "Зум +", false);
      String var3 = this.material == null ? "minecraft:stone" : this.material.func_146179_b();
      this.material = new GuiTextField(this.field_146289_q, 9, 66, Math.max(40, this.field_146294_l - 198), 16);
      this.material.func_146203_f(128);
      this.material.func_146180_a(var3);
      this.add(10, this.field_146294_l - 185, 65, 58, "Блок", false);
      this.add(11, this.field_146294_l - 123, 65, 56, "Гумка", false);
      this.add(12, this.field_146294_l - 63, 65, 54, "Копія", false);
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

   private void send(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.field_146297_k.field_71439_g != null) {
         PacketHandler.INSTANCE
            .sendToServer(new PacketLiveAction(var1, this.entry.id, this.state == null ? 0L : this.state.version, var2, var3, var4, var5, var6));
      }
   }

   private void sendEdit(LiveClientState.Edit var1) {
      if (var1 != null) {
         int var2 = var1.index % this.state.width;
         int var3 = var1.index / this.state.width % this.state.length;
         int var4 = var1.index / (this.state.width * this.state.length);
         this.send(3, var2, var4, var3, var1.after >>> 4, var1.after & 15);
      }
   }

   private BlockEntry block(int var1) {
      BlockEntry var2 = this.blockCache.get(var1);
      if (var2 != null) {
         return var2;
      } else {
         int var3 = var1 >>> 4;
         if (var3 == 0) {
            var2 = BlockEntry.AIR;
         } else {
            Block var4 = Block.func_149729_e(var3);
            if (var4 != null && var4 != Blocks.field_150350_a) {
               var2 = new BlockEntry(var4, var1 & 15);
            } else {
               var2 = new BlockEntry(Blocks.field_150325_L, 2);
            }
         }

         this.blockCache.put(var1, var2);
         return var2;
      }
   }

   private boolean exact(int var1) {
      return var1 >>> 4 == 0 || Block.func_149729_e(var1 >>> 4) != null && Block.func_149729_e(var1 >>> 4) != Blocks.field_150350_a;
   }

   private boolean parseMaterial() {
      String var1 = this.material.func_146179_b().trim();
      int var2 = 0;
      int var3 = var1.lastIndexOf(58);
      String var4 = var1;
      if (var3 > var1.indexOf(58) && var3 > 0) {
         try {
            var2 = Integer.parseInt(var1.substring(var3 + 1));
            var4 = var1.substring(0, var3);
         } catch (NumberFormatException var7) {
            this.inputStatus = "Формат mod:block:meta";
            return false;
         }
      }

      if (!var4.contains(":")) {
         var4 = "minecraft:" + var4;
      }

      Block var5 = (Block)GameData.getBlockRegistry().func_82594_a(var4);
      if (var5 == null || var5 == Blocks.field_150350_a) {
         var5 = Block.func_149684_b(var4);
      }

      if (var2 >= 0 && var2 <= 15 && var5 != null && (var5 != Blocks.field_150350_a || var4.equals("minecraft:air"))) {
         int var6 = Block.func_149682_b(var5);
         if (var6 >= 0 && var6 <= 65535) {
            this.brush = var6 == 0 ? 0 : var6 << 4 | var2;
            this.inputStatus = "Пензель: " + this.material.func_146179_b();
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
            for (int var1 = 0; var1 < this.state.cells.length; var1++) {
               if (this.previous[var1] != this.state.cells[var1]) {
                  this.preview
                     .setBlockRaw(
                        var1 % this.state.width,
                        var1 / (this.state.width * this.state.length),
                        var1 / this.state.width % this.state.length,
                        this.block(this.state.cells[var1])
                     );
                  this.previous[var1] = this.state.cells[var1];
               }
            }

            this.previewVersion = this.state.version;
         }
      }
   }

   public void func_73876_c() {
      if (this.state != null) {
         this.material.func_146178_a();
         LiveClientState.drain(this.state);
         long var1 = System.currentTimeMillis();
         if (this.state.timedOut(var1)) {
            this.state.needResync("Відповіді сервера немає; синхронізуємо");
         }

         if (this.state.resync && !this.state.closed && var1 - this.lastRequest > 1000L) {
            this.resync();
         }

         if (this.state.ready) {
            this.retries = 0;
         }

         if (!this.state.ready && !this.state.closed && !this.state.resync && var1 - this.lastRequest > 3500L && this.retries < 3) {
            this.retries++;
            this.resync();
         }

         if (!this.state.ready && !this.state.closed && !this.state.resync && var1 - this.lastRequest > 15000L) {
            this.state.status = "Немає відповіді сервера. Спробуйте Синхрон.";
         }

         if (this.state.closed) {
            this.confirmSave = false;
            this.preview = null;
            this.previous = null;
            this.previewSource = null;
         }

         this.geometry();
         this.undo.field_146124_l = this.state.canUndo();
         this.save.field_146124_l = this.state.editable();
         this.layerUp.field_146124_l = this.state.ready && !this.threeD && this.layer < this.state.height - 1;
         this.layerDown.field_146124_l = this.state.ready && !this.threeD && this.layer > 0;
         this.save.field_146126_j = this.confirmSave ? "Точно?" : "Зберегти версію";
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
         StudioDocument var1 = new StudioDocument(this.entry.name + " (копія)", this.state.width, this.state.height, this.state.length);

         for (int var2 = 0; var2 < this.state.cells.length; var2++) {
            int var3 = this.state.cells[var2];
            if (!this.exact(var3)) {
               this.inputStatus = "Неможливо скопіювати відсутні блоки";
               return;
            }

            var1.setBlockRaw(
               var2 % this.state.width, var2 / (this.state.width * this.state.length), var2 / this.state.width % this.state.length, this.block(var3)
            );
         }

         StudioDocument var4 = ClientProxy.getActiveDocument();
         var4.acceptGenerated(var1);
         this.field_146297_k.func_147108_a(new GuiAnsStudio(var4, 0));
      } else {
         this.inputStatus = "Дочекайтесь синхронізації";
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146124_l) {
         if (var1.field_146127_k != 5) {
            this.confirmSave = false;
         }

         switch (var1.field_146127_k) {
            case 1:
               this.field_146297_k.func_147108_a(this.parent);
               break;
            case 2:
               if (!this.state.closed) {
                  this.retries = 0;
                  this.resync();
               }
               break;
            case 3:
               this.threeD = !this.threeD;
               this.toggle.field_146126_j = this.threeD ? "2D шари" : "3D огляд";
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
               this.material.func_146180_a("minecraft:air");
               this.inputStatus = "Гумка";
               break;
            case 12:
               this.copyToStudio();
         }
      }
   }

   private boolean inGrid(int var1, int var2) {
      return var1 >= this.gx && var2 >= this.gy && var1 < this.gx + this.gw && var2 < this.gy + this.gh;
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      this.material.func_146192_a(var1, var2, var3);
      super.func_73864_a(var1, var2, var3);
      if (this.inGrid(var1, var2) && this.state.ready) {
         this.confirmSave = false;
         if (!this.threeD) {
            int var4 = (var1 - this.gx) / this.cell;
            int var5 = (var2 - this.gy) / this.cell;
            if (var4 < this.nx && var5 < this.nz) {
               int var6 = this.ox + var4;
               int var7 = this.oz + var5;
               if (var3 == 1) {
                  this.brush = this.state.value(var6, this.layer, var7);
                  if (this.exact(this.brush)) {
                     this.material.func_146180_a(this.block(this.brush).getSpec());
                     this.inputStatus = "Піпетка";
                  } else {
                     this.brush = 0;
                     this.material.func_146180_a("minecraft:air");
                     this.inputStatus = "Відсутній блок, піпетка недоступна";
                  }
               } else if (var3 == 0 && this.state.editable()) {
                  this.sendEdit(this.state.begin(var6, this.layer, var7, this.brush));
               }
            }
         } else {
            if (var3 == 0 || var3 == 1) {
               this.dragging = true;
               this.mouseLastX = var1;
               this.mouseLastY = var2;
            }
         }
      }
   }

   protected void func_146273_a(int var1, int var2, int var3, long var4) {
      if (this.threeD && this.dragging) {
         this.viewport.yaw = this.viewport.yaw + (var1 - this.mouseLastX) * 0.8F;
         this.viewport.pitch = Math.max(-89.0F, Math.min(89.0F, this.viewport.pitch + (var2 - this.mouseLastY) * 0.8F));
         this.mouseLastX = var1;
         this.mouseLastY = var2;
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (var2 == 1) {
         this.field_146297_k.func_147108_a(this.parent);
      } else if (this.material.func_146206_l() && var2 == 28) {
         this.parseMaterial();
         this.material.func_146195_b(false);
      } else if (!this.material.func_146201_a(var1, var2)) {
         if (this.threeD) {
            if (var2 == 203) {
               this.viewport.yaw -= 10.0F;
            }

            if (var2 == 205) {
               this.viewport.yaw += 10.0F;
            }

            if (var2 == 200) {
               this.viewport.pitch = Math.min(89.0F, this.viewport.pitch + 10.0F);
            }

            if (var2 == 208) {
               this.viewport.pitch = Math.max(-89.0F, this.viewport.pitch - 10.0F);
            }
         } else {
            int var3 = GuiScreen.func_146272_n() ? 10 : 1;
            if (var2 == 203) {
               this.ox -= var3;
            }

            if (var2 == 205) {
               this.ox += var3;
            }

            if (var2 == 200) {
               this.oz -= var3;
            }

            if (var2 == 208) {
               this.oz += var3;
            }

            this.geometry();
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0 && this.state.ready) {
         if (this.threeD) {
            this.viewport.zoom = Math.max(0.2F, Math.min(5.0F, this.viewport.zoom * (var1 > 0 ? 1.1F : 0.9F)));
         } else {
            this.layer += var1 > 0 ? 1 : -1;
            this.geometry();
         }
      }
   }

   private void drawGrid(int var1, int var2) {
      func_73734_a(this.gx, this.gy, this.gx + this.gw, this.gy + this.gh, -15330530);
      if (this.state.ready) {
         GL11.glDisable(3553);
         Tessellator var3 = Tessellator.field_78398_a;
         var3.func_78382_b();

         for (int var4 = 0; var4 < this.nz; var4++) {
            for (int var5 = 0; var5 < this.nx; var5++) {
               int var6 = this.state.value(this.ox + var5, this.layer, this.oz + var4);
               int var7 = var6 == 0 ? 2696244 : this.block(var6).getColorRGB();
               if (this.cell > 3) {
                  int var8 = this.gy + var4 * this.cell;
                  int var9 = this.gx + var5 * this.cell;
                  quad(var3, var7, var9 + 1, var8 + 1, var9 + this.cell, var8 + this.cell);
               } else {
                  int var13 = this.gy + var4 * this.cell;
                  int var14 = this.gx + var5 * this.cell;
                  quad(var3, var7, var14, var13, var14 + this.cell, var13 + this.cell);
               }
            }
         }

         var3.func_78381_a();
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.inGrid(var1, var2)) {
            int var10 = (var1 - this.gx) / this.cell;
            int var11 = (var2 - this.gy) / this.cell;
            if (var10 < this.nx && var11 < this.nz) {
               func_73734_a(this.gx + var10 * this.cell, this.gy + var11 * this.cell, this.gx + (var10 + 1) * this.cell, this.gy + var11 * this.cell + 1, -1);
               func_73734_a(
                  this.gx + var10 * this.cell, this.gy + (var11 + 1) * this.cell - 1, this.gx + (var10 + 1) * this.cell, this.gy + (var11 + 1) * this.cell, -1
               );
               int var12 = this.state.value(this.ox + var10, this.layer, this.oz + var11);
               this.text(
                  "X "
                     + (this.ox + var10)
                     + " Y "
                     + this.layer
                     + " Z "
                     + (this.oz + var11)
                     + " | "
                     + (this.exact(var12) ? this.block(var12).getSpec() : "Невідомий ID " + (var12 >>> 4)),
                  9,
                  this.field_146295_m - 47,
                  -1906448
               );
            }
         }
      }
   }

   private static void quad(Tessellator var0, int var1, int var2, int var3, int var4, int var5) {
      var0.func_78378_d(var1 & 16777215);
      var0.func_78377_a(var2, var5, 0.0);
      var0.func_78377_a(var4, var5, 0.0);
      var0.func_78377_a(var4, var3, 0.0);
      var0.func_78377_a(var2, var3, 0.0);
   }

   private void text(String var1, int var2, int var3, int var4) {
      this.func_73731_b(this.field_146289_q, this.field_146289_q.func_78269_a(var1, Math.max(1, this.field_146294_l - var2 - 7)), var2, var3, var4);
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(5, 5, this.field_146294_l - 10, this.field_146295_m - 10);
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
      this.material.func_146194_f();
      if (this.threeD) {
         func_73734_a(this.gx, this.gy, this.gx + this.gw, this.gy + this.gh, -15330530);
         if (this.state.ready && this.preview != null) {
            this.viewport.render(this.preview, this.gx, this.gy, this.gw, this.gh);
         }

         this.text("3D перегляд; перейдіть у 2D для редагування", 9, this.field_146295_m - 47, -7035976);
      } else {
         this.drawGrid(var1, var2);
      }

      this.text(
         this.state.ready
            ? "Y " + this.layer + "/" + (this.state.height - 1) + " · X " + this.ox + " Z " + this.oz + " · стрілки рух / колесо шар / ПКМ піпетка"
            : "",
         9,
         this.field_146295_m - 36,
         -7035976
      );
      this.text(this.state.status + " | " + this.inputStatus, 9, this.field_146295_m - 24, -1906448);
      this.text("Зміни в RAM до «Зберегти версію»; копія лише блоків, без NBT.", 9, this.field_146295_m - 13, -7035976);
      super.func_73863_a(var1, var2, var3);
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
      if (this.opened) {
         try {
            if (!this.state.closed) {
               this.send(1, 0, 0, 0, 0, 0);
            } else if (this.field_146297_k.field_71439_g != null) {
               PacketHandler.INSTANCE.sendToServer(new PacketPublicListRequest());
            }
         } finally {
            LiveClientState.close(this.entry.id);
            this.opened = false;
         }
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
