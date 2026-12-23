package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.builder.BuildOrder;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketStartAutoBuild;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiAutoBuildConfirm extends GuiScreen {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private static final int MAX_BLOCKS_PER_PACKET = 1000;
   private static final int MAX_NBT_PER_PACKET = 120;
   private final GuiScreen parentScreen;
   private final List<SchematicaHelper.BlockEntry> entries;
   private final int skippedLiquids;
   private final int skippedEntities;
   private final List<SchematicaHelper.MaterialSummary> materials;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int scrollOffset = 0;
   private BuildOrder buildOrder = BuildOrder.SUPPORTS_FIRST;
   private int priorityBlockId = 0;
   private int priorityMeta = -1;
   private int selectedMatIdx = -1;
   private GuiTextField tfProjectName;
   private String projectName;
   private DarkPurpleStyle.StyledButton btnOrder;
   private DarkPurpleStyle.StyledButton btnSchedule;
   private DarkPurpleStyle.StyledButton btnOffline;
   private int scheduleMode = 0;
   private boolean allowOffline = false;
   private static final int BTN_START = 1;
   private static final int BTN_ENQUEUE = 2;
   private static final int BTN_ORDER = 3;
   private static final int BTN_CANCEL = 4;
   private static final int BTN_SCHEDULE = 5;
   private static final int BTN_OFFLINE = 6;

   public GuiAutoBuildConfirm(GuiScreen var1, List<SchematicaHelper.BlockEntry> var2) {
      this(var1, new SchematicaHelper.CollectResult(var2, 0, 0));
   }

   public GuiAutoBuildConfirm(GuiScreen var1, SchematicaHelper.CollectResult var2) {
      this.parentScreen = var1;
      this.entries = var2.entries;
      this.skippedLiquids = var2.skippedLiquids;
      this.skippedEntities = var2.skippedEntities;
      this.materials = SchematicaHelper.summarizeMaterials(this.entries);
      String var3 = ClientProxy.schematic != null && ClientProxy.schematic.name != null ? ClientProxy.schematic.name : "Проєкт";
      int var4 = var3.lastIndexOf(46);
      if (var4 > 0) {
         var3 = var3.substring(0, var4);
      }

      this.projectName = var3;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 8, 380);
      this.panelH = Math.min(this.field_146295_m - 6, 314);
      int var1 = (this.panelW - 40) / 3;
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.materials.size() - this.rows()));
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.tfProjectName = new GuiTextField(this.field_146289_q, this.panelX + 76, this.panelY + 56, this.panelW - 92, 16);
      this.tfProjectName.func_146203_f(40);
      this.tfProjectName.func_146180_a(this.projectName);
      boolean var2 = ClientStatusCache.hasDeluxeStatus && ModConfig.enableScheduler;
      this.btnSchedule = new DarkPurpleStyle.StyledButton(
         5, this.panelX + 16, this.panelY + this.panelH - 80, (this.panelW - 36) / 2, 18, this.getScheduleLabel(), false
      );
      this.btnSchedule.field_146124_l = var2;
      this.btnOffline = new DarkPurpleStyle.StyledButton(
         6,
         this.panelX + 20 + (this.panelW - 36) / 2,
         this.panelY + this.panelH - 80,
         (this.panelW - 36) / 2,
         18,
         "Офлайн: " + (this.allowOffline ? "§aУВІМК." : "ВИМК."),
         false
      );
      this.btnOffline.field_146124_l = var2;
      this.field_146292_n.add(this.btnSchedule);
      this.field_146292_n.add(this.btnOffline);
      this.btnOrder = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 16, this.panelY + this.panelH - 58, this.panelW - 32, 20, "Порядок: " + this.buildOrder.displayName, false
      );
      this.field_146292_n.add(this.btnOrder);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 32, var1, 22, "Почати", true));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, this.panelX + 20 + var1, this.panelY + this.panelH - 32, var1, 22, "В чергу", false));
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(4, this.panelX + 24 + 2 * var1, this.panelY + this.panelH - 32, var1, 22, "Скасувати", false));
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.tfProjectName != null && this.tfProjectName.func_146201_a(var1, var2)) {
         this.projectName = this.tfProjectName.func_146179_b();
      } else {
         super.func_73869_a(var1, var2);
      }
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      if (this.tfProjectName != null) {
         this.tfProjectName.func_146192_a(var1, var2, var3);
      }

      int var4 = this.panelX + 16;
      int var5 = this.panelY + 78;
      int var6 = this.panelW - 32;
      int var7 = 2 + 21 * this.rows();
      if (var3 == 0 && var1 >= var4 && var1 <= var4 + var6 && var2 >= var5 && var2 <= var5 + var7) {
         int var8 = (var2 - var5 - 2) / 21;
         if (var8 >= this.rows()) {
            return;
         }

         int var9 = this.scrollOffset + var8;
         if (var9 >= 0 && var9 < this.materials.size()) {
            this.selectedMatIdx = var9;
            ItemStack var10 = this.materials.get(var9).stack;
            if (var10 != null && var10.func_77973_b() != null) {
               Block var11 = Block.func_149634_a(var10.func_77973_b());
               if (var11 != null) {
                  this.priorityBlockId = Block.func_149682_b(var11);
                  this.priorityMeta = var10.func_77960_j();
               }
            }
         }
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 4) {
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 5) {
         this.scheduleMode = (this.scheduleMode + 1) % 3;
         this.btnSchedule.field_146126_j = this.getScheduleLabel();
      } else if (var1.field_146127_k == 6) {
         this.allowOffline = !this.allowOffline;
         this.btnOffline.field_146126_j = "Офлайн: " + (this.allowOffline ? "§aУВІМК." : "ВИМК.");
      } else if (var1.field_146127_k == 3) {
         this.buildOrder = this.buildOrder.next();
         this.btnOrder.field_146126_j = "Порядок: " + this.buildOrder.displayName;
      } else if (var1.field_146127_k == 1 || var1.field_146127_k == 2) {
         boolean var2 = var1.field_146127_k == 2;
         this.sendStartPackets(var2);
         this.field_146297_k.func_147108_a(null);
      }
   }

   private void sendStartPackets(boolean var1) {
      boolean var2 = GuiStyledControl.hasActiveKey(this.field_146297_k.field_71439_g);
      long var3 = GuiStyledControl.resolveActiveSecurityKey(this.field_146297_k.field_71439_g);
      String var5 = this.tfProjectName != null && !this.tfProjectName.func_146179_b().trim().isEmpty() ? this.tfProjectName.func_146179_b().trim() : "Проєкт";
      int var6 = this.entries.size();
      int var7 = 0;

      for (boolean var8 = true; var7 < var6; var8 = false) {
         ArrayList var9 = new ArrayList(256);
         int var10 = 0;

         while (var7 < var6 && var9.size() < 1000 && var10 < 120) {
            SchematicaHelper.BlockEntry var11 = this.entries.get(var7++);
            var9.add(new ServerAutoBuilder.BuildBlock(var11.x, var11.y, var11.z, var11.blockId, var11.meta, var11.tileNbt));
            if (var11.tileNbt != null) {
               var10++;
            }
         }

         boolean var13 = var7 >= var6;
         boolean var12 = ClientStatusCache.hasDeluxeStatus && ModConfig.enableScheduler;
         PacketHandler.INSTANCE
            .sendToServer(
               new PacketStartAutoBuild(
                  var2,
                  var3,
                  var8,
                  var13,
                  this.buildOrder.ordinal(),
                  this.priorityBlockId,
                  this.priorityMeta,
                  var5,
                  var1,
                  var12 ? this.scheduleMode : 0,
                  var12 && this.allowOffline,
                  var9
               )
            );
      }

      SchematicEditorState.exitEditorVisuals();
      MultiblockHighlighter.invalidate();
   }

   private int rows() {
      return Math.max(1, (this.panelH - 164) / 21);
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < Math.max(0, this.materials.size() - this.rows())) {
            this.scrollOffset++;
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lПідтвердження автобудування", this.panelX + this.panelW / 2, this.panelY + 10, -1906448);
      String var4 = ClientStatusCache.hasDeluxeStatus ? "§dDeluxe" : "§e" + ClientStatusCache.normalBuildRadius + " бл.";
      this.field_146289_q.func_78276_b("Блоків: §6" + this.entries.size() + " §7| Режим: " + var4, this.panelX + 18, this.panelY + 26, -1906448);
      this.field_146289_q
         .func_78276_b("Пропущено · рідин §b" + this.skippedLiquids + "§f, сутностей §b" + this.skippedEntities, this.panelX + 18, this.panelY + 39, -7035976);
      this.field_146289_q.func_78276_b("Проєкт:", this.panelX + 18, this.panelY + 60, -7035976);
      if (this.tfProjectName != null) {
         this.tfProjectName.func_146194_f();
      }

      int var5 = this.panelX + 16;
      int var6 = this.panelY + 78;
      int var7 = this.panelW - 32;
      int var8 = 2 + 21 * this.rows();
      Gui.func_73734_a(var5, var6, var5 + var7, var6 + var8, -15722719);
      int var9 = this.rows();

      for (int var10 = 0; var10 < var9; var10++) {
         int var11 = this.scrollOffset + var10;
         if (var11 >= this.materials.size()) {
            break;
         }

         SchematicaHelper.MaterialSummary var12 = this.materials.get(var11);
         int var13 = var6 + 2 + var10 * 21;
         if (var11 == this.selectedMatIdx && this.buildOrder == BuildOrder.MATERIAL_FIRST) {
            Gui.func_73734_a(var5 + 2, var13, var5 + var7 - 2, var13 + 20, 1715851194);
         }

         RenderHelper.func_74520_c();

         try {
            ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var12.stack, var5 + 6, var13 + 2);
         } catch (Throwable var17) {
         }

         RenderHelper.func_74518_a();
         GL11.glDisable(2896);
         String var14 = this.field_146289_q.func_78269_a(var12.stack.func_82833_r(), var7 - 105);
         this.field_146289_q.func_78276_b(var14, var5 + 28, var13 + 6, -1906448);
         String var15 = "x" + var12.count;
         int var16 = this.field_146289_q.func_78256_a(var15);
         this.field_146289_q.func_78276_b(var15, var5 + var7 - var16 - 10, var13 + 6, -1726149);
      }

      super.func_73863_a(var1, var2, var3);
   }

   private String getScheduleLabel() {
      if (!ClientStatusCache.hasDeluxeStatus) {
         return "Планув.: §7лише Deluxe";
      } else if (this.scheduleMode == 1) {
         return "Старт: §bВночі";
      } else {
         return this.scheduleMode == 2 ? "Старт: §bЗа розкладом" : "Старт: §aЗараз";
      }
   }

   public boolean func_73868_f() {
      return false;
   }
}
