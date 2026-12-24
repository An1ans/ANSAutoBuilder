package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.compat.SchematicaHelper;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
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
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiBlockPicker extends GuiScreen {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private static final int ROW_H = 22;
   private final GuiStyledMaterials parentScreen;
   private final Block targetBlock;
   private final int targetMeta;
   private final String targetName;
   private final List<GuiBlockPicker.BlockOption> allBlocks = new ArrayList<>();
   private final List<GuiBlockPicker.BlockOption> filteredBlocks = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private int selectedIndex = -1;
   private int scrollOffset = 0;
   private long lastClickTime = 0L;
   private int lastClickedIndex = -1;
   private GuiTextField tfSearch;
   private String lastQuery = "";
   private DarkPurpleStyle.StyledButton btnSelect;
   private static final int BTN_SELECT = 1;
   private static final int BTN_BACK = 2;

   public GuiBlockPicker(GuiStyledMaterials var1, Block var2, int var3, String var4) {
      this.parentScreen = var1;
      this.targetBlock = var2;
      this.targetMeta = var3;
      this.targetName = var4;

      for (Object var6 : Block.field_149771_c) {
         if (var6 instanceof Block) {
            Block var7 = (Block)var6;
            if (var7 != Blocks.field_150350_a) {
               Item var8 = Item.func_150898_a(var7);
               if (var8 != null) {
                  String var9 = String.valueOf(Block.field_149771_c.func_148750_c(var7));
                  ArrayList<ItemStack> var10 = new ArrayList<>();

                  try {
                     var7.func_149666_a(var8, null, var10);
                  } catch (Throwable var14) {
                  }

                  if (var10.isEmpty()) {
                     ItemStack var15 = new ItemStack(var8, 1, 0);
                     String var16 = safeDisplayName(var15, var9);
                     this.allBlocks.add(new GuiBlockPicker.BlockOption(var7, 0, var15, var16, var9));
                  } else {
                     for (ItemStack var12 : var10) {
                        if (var12 != null) {
                           String var13 = safeDisplayName(var12, var9);
                           this.allBlocks.add(new GuiBlockPicker.BlockOption(var7, var12.func_77960_j(), var12, var13, var9));
                        }
                     }
                  }
               }
            }
         }
      }

      this.applyFilter("");
   }

   private static String safeDisplayName(ItemStack var0, String var1) {
      try {
         String var2 = var0.func_82833_r();
         return var2 != null && !var2.isEmpty() ? var2 : var1;
      } catch (Throwable var3) {
         return var1;
      }
   }

   private void applyFilter(String var1) {
      this.filteredBlocks.clear();
      String var2 = var1 == null ? "" : var1.trim().toLowerCase();

      for (int var3 = 0; var3 < this.allBlocks.size(); var3++) {
         GuiBlockPicker.BlockOption var4 = this.allBlocks.get(var3);
         if (var2.isEmpty() || var4.displayName.toLowerCase().contains(var2) || var4.regName.toLowerCase().contains(var2)) {
            this.filteredBlocks.add(var4);
         }
      }

      this.scrollOffset = 0;
      this.selectedIndex = -1;
      if (this.btnSelect != null) {
         this.btnSelect.field_146124_l = false;
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 20, 500);
      this.panelH = Math.min(this.field_146295_m - 20, 320);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.field_146289_q, this.panelX + 16, this.panelY + 42, this.panelW - 32, 18);
      this.tfSearch.func_146203_f(64);
      this.tfSearch.func_146195_b(true);
      this.tfSearch.func_146180_a(this.lastQuery);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 66;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 108;
      this.visibleRows = Math.max(4, (this.listH - 6) / 22);
      this.btnSelect = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 32, 180, 22, "Замінити на обраний", true);
      this.btnSelect.field_146124_l = this.selectedIndex >= 0 && this.selectedIndex < this.filteredBlocks.size();
      this.field_146292_n.add(this.btnSelect);
      this.field_146292_n
         .add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 146, this.panelY + this.panelH - 32, 130, 22, "Скасувати", false));
   }

   private void replaceSelected() {
      if (this.selectedIndex >= 0 && this.selectedIndex < this.filteredBlocks.size()) {
         GuiBlockPicker.BlockOption var1 = this.filteredBlocks.get(this.selectedIndex);
         SchematicWorld var2 = ClientProxy.schematic;
         ISchematic var3 = SchematicaHelper.getUnderlyingSchematic(var2);
         if (var2 != null && var3 != null) {
            int var4 = var3.getWidth();
            int var5 = var3.getHeight();
            int var6 = var3.getLength();
            int var7 = 0;

            for (int var8 = 0; var8 < var5; var8++) {
               for (int var9 = 0; var9 < var4; var9++) {
                  for (int var10 = 0; var10 < var6; var10++) {
                     Block var11 = var3.getBlock(var9, var8, var10);
                     int var12 = var3.getBlockMetadata(var9, var8, var10);
                     if (var11 == this.targetBlock && var12 == this.targetMeta) {
                        var3.setBlock(var9, var8, var10, var1.block, var1.meta);
                        var7++;
                     }
                  }
               }
            }

            RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var2);
            SchematicPrinter.INSTANCE.refresh();
            if (this.field_146297_k.field_71439_g != null) {
               this.field_146297_k
                  .field_71439_g
                  .func_145747_a(
                     new ChatComponentText("§a[ANS AutoBuilder]§f Замінено §e" + var7 + "§f блоків: §7" + this.targetName + "§f -> §a" + var1.displayName)
                  );
            }

            this.parentScreen.rebuildList();
            this.field_146297_k.func_147108_a(this.parentScreen);
         }
      }
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 2) {
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1) {
         this.replaceSelected();
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.tfSearch.func_146206_l()) {
         this.tfSearch.func_146201_a(var1, var2);
         String var3 = this.tfSearch.func_146179_b();
         if (!var3.equals(this.lastQuery)) {
            this.lastQuery = var3;
            this.applyFilter(var3);
         }
      }

      super.func_73869_a(var1, var2);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      this.tfSearch.func_146192_a(var1, var2, var3);
      if (var3 == 0 && var1 >= this.listX && var1 <= this.listX + this.listW && var2 >= this.listY && var2 <= this.listY + this.listH) {
         int var4 = (var2 - this.listY - 4) / 22;
         int var5 = this.scrollOffset + var4;
         if (var5 >= 0 && var5 < this.filteredBlocks.size()) {
            long var6 = System.currentTimeMillis();
            if (var5 == this.lastClickedIndex && var6 - this.lastClickTime < 350L) {
               this.selectedIndex = var5;
               this.replaceSelected();
               return;
            }

            this.selectedIndex = var5;
            this.lastClickedIndex = var5;
            this.lastClickTime = var6;
            this.btnSelect.field_146124_l = true;
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.filteredBlocks.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lВибір блоку для заміни: §e" + this.targetName, this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.func_73732_a(
         this.field_146289_q, "§7Пошук за назвою або ID (напр. diamond, алмаз, stone):", this.panelX + this.panelW / 2, this.panelY + 26, -7035976
      );
      this.tfSearch.func_146194_f();
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);

      for (int var4 = 0; var4 < this.visibleRows; var4++) {
         int var5 = this.scrollOffset + var4;
         if (var5 >= this.filteredBlocks.size()) {
            break;
         }

         GuiBlockPicker.BlockOption var6 = this.filteredBlocks.get(var5);
         int var7 = this.listY + 4 + var4 * 22;
         if (var5 == this.selectedIndex) {
            Gui.func_73734_a(this.listX + 2, var7 - 1, this.listX + this.listW - 2, var7 + 22 - 3, -1435686695);
         }

         RenderHelper.func_74520_c();

         try {
            ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var6.stack, this.listX + 6, var7 + 1);
         } catch (Throwable var9) {
         }

         RenderHelper.func_74518_a();
         GL11.glDisable(2896);
         this.field_146289_q.func_78276_b(var6.displayName, this.listX + 28, var7 + 5, -1906448);
         int var8 = this.field_146289_q.func_78256_a(var6.regName);
         this.field_146289_q.func_78276_b("§7" + var6.regName, this.listX + this.listW - var8 - 8, var7 + 5, -7035976);
      }

      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
      return false;
   }

   private static class BlockOption {
      final Block block;
      final int meta;
      final ItemStack stack;
      final String displayName;
      final String regName;

      BlockOption(Block var1, int var2, ItemStack var3, String var4, String var5) {
         this.block = var1;
         this.meta = var2;
         this.stack = var3;
         this.displayName = var4;
         this.regName = var5;
      }
   }
}
