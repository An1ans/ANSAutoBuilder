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

      for (Object var6 : Block.blockRegistry) {
         if (var6 instanceof Block) {
            Block var7 = (Block)var6;
            if (var7 != Blocks.air) {
               Item var8 = Item.getItemFromBlock(var7);
               if (var8 != null) {
                  String var9 = String.valueOf(Block.blockRegistry.getNameForObject(var7));
                  ArrayList<ItemStack> var10 = new ArrayList<>();

                  try {
                     var7.getSubBlocks(var8, null, var10);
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
                           this.allBlocks.add(new GuiBlockPicker.BlockOption(var7, var12.getItemDamage(), var12, var13, var9));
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
         String var2 = var0.getDisplayName();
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
         this.btnSelect.enabled = false;
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 20, 500);
      this.panelH = Math.min(this.height - 20, 320);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.tfSearch = new GuiTextField(this.fontRendererObj, this.panelX + 16, this.panelY + 42, this.panelW - 32, 18);
      this.tfSearch.setMaxStringLength(64);
      this.tfSearch.setFocused(true);
      this.tfSearch.setText(this.lastQuery);
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 66;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 108;
      this.visibleRows = Math.max(4, (this.listH - 6) / 22);
      this.btnSelect = new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 32, 180, 22, "Замінити на обраний", true);
      this.btnSelect.enabled = this.selectedIndex >= 0 && this.selectedIndex < this.filteredBlocks.size();
      this.buttonList.add(this.btnSelect);
      this.buttonList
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
            if (this.mc.thePlayer != null) {
               this.mc
                  .thePlayer
                  .addChatMessage(
                     new ChatComponentText("§a[ANS AutoBuilder]§f Замінено §e" + var7 + "§f блоків: §7" + this.targetName + "§f -> §a" + var1.displayName)
                  );
            }

            this.parentScreen.rebuildList();
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   protected void actionPerformed(GuiButton var1) {
      if (var1.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (var1.id == 1) {
         this.replaceSelected();
      }
   }

   protected void keyTyped(char var1, int var2) {
      if (this.tfSearch.isFocused()) {
         this.tfSearch.textboxKeyTyped(var1, var2);
         String var3 = this.tfSearch.getText();
         if (!var3.equals(this.lastQuery)) {
            this.lastQuery = var3;
            this.applyFilter(var3);
         }
      }

      super.keyTyped(var1, var2);
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      this.tfSearch.mouseClicked(var1, var2, var3);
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
            this.btnSelect.enabled = true;
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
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

   public void drawScreen(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lВибір блоку для заміни: §e" + this.targetName, this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.drawCenteredString(
         this.fontRendererObj, "§7Пошук за назвою або ID (напр. diamond, алмаз, stone):", this.panelX + this.panelW / 2, this.panelY + 26, -7035976
      );
      this.tfSearch.drawTextBox();
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);

      for (int var4 = 0; var4 < this.visibleRows; var4++) {
         int var5 = this.scrollOffset + var4;
         if (var5 >= this.filteredBlocks.size()) {
            break;
         }

         GuiBlockPicker.BlockOption var6 = this.filteredBlocks.get(var5);
         int var7 = this.listY + 4 + var4 * 22;
         if (var5 == this.selectedIndex) {
            Gui.drawRect(this.listX + 2, var7 - 1, this.listX + this.listW - 2, var7 + 22 - 3, -1435686695);
         }

         RenderHelper.enableGUIStandardItemLighting();

         try {
            ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var6.stack, this.listX + 6, var7 + 1);
         } catch (Throwable var9) {
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         this.fontRendererObj.drawString(var6.displayName, this.listX + 28, var7 + 5, -1906448);
         int var8 = this.fontRendererObj.getStringWidth(var6.regName);
         this.fontRendererObj.drawString("§7" + var6.regName, this.listX + this.listW - var8 - 8, var7 + 5, -7035976);
      }

      super.drawScreen(var1, var2, var3);
   }

   public boolean doesGuiPauseGame() {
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
