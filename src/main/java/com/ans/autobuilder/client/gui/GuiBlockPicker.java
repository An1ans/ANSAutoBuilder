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

   public GuiBlockPicker(GuiStyledMaterials guiStyledMaterials, Block block2, int value, String text) {
      this.parentScreen = guiStyledMaterials;
      this.targetBlock = block2;
      this.targetMeta = value;
      this.targetName = text;

      for (Object value2 : Block.blockRegistry) {
         if (value2 instanceof Block) {
            Block block3 = (Block)value2;
            if (block3 != Blocks.air) {
               Item item2 = Item.getItemFromBlock(block3);
               if (item2 != null) {
                  String text2 = String.valueOf(Block.blockRegistry.getNameForObject(block3));
                  ArrayList<ItemStack> itemStackList = new ArrayList<>();

                  try {
                     block3.getSubBlocks(item2, null, itemStackList);
                  } catch (Throwable throwable) {
                  }

                  if (itemStackList.isEmpty()) {
                     ItemStack itemStack = new ItemStack(item2, 1, 0);
                     String text3 = safeDisplayName(itemStack, text2);
                     this.allBlocks.add(new GuiBlockPicker.BlockOption(block3, 0, itemStack, text3, text2));
                  } else {
                     for (ItemStack itemStack2 : itemStackList) {
                        if (itemStack2 != null) {
                           String text4 = safeDisplayName(itemStack2, text2);
                           this.allBlocks.add(new GuiBlockPicker.BlockOption(block3, itemStack2.getItemDamage(), itemStack2, text4, text2));
                        }
                     }
                  }
               }
            }
         }
      }

      this.applyFilter("");
   }

   private static String safeDisplayName(ItemStack itemStack, String text) {
      try {
         String text2 = itemStack.getDisplayName();
         return text2 != null && !text2.isEmpty() ? text2 : text;
      } catch (Throwable throwable) {
         return text;
      }
   }

   private void applyFilter(String text) {
      this.filteredBlocks.clear();
      String text2 = text == null ? "" : text.trim().toLowerCase();

      for (int index = 0; index < this.allBlocks.size(); index++) {
         GuiBlockPicker.BlockOption blockOption = this.allBlocks.get(index);
         if (text2.isEmpty() || blockOption.displayName.toLowerCase().contains(text2) || blockOption.regName.toLowerCase().contains(text2)) {
            this.filteredBlocks.add(blockOption);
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
         GuiBlockPicker.BlockOption blockOption = this.filteredBlocks.get(this.selectedIndex);
         SchematicWorld schematicWorld = ClientProxy.schematic;
         ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
         if (schematicWorld != null && iSchematic != null) {
            int width2 = iSchematic.getWidth();
            int height2 = iSchematic.getHeight();
            int length = iSchematic.getLength();
            int value = 0;

            for (int index = 0; index < height2; index++) {
               for (int index2 = 0; index2 < width2; index2++) {
                  for (int index3 = 0; index3 < length; index3++) {
                     Block block2 = iSchematic.getBlock(index2, index, index3);
                     int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                     if (block2 == this.targetBlock && blockMetadata == this.targetMeta) {
                        iSchematic.setBlock(index2, index, index3, blockOption.block, blockOption.meta);
                        value++;
                     }
                  }
               }
            }

            RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
            SchematicPrinter.INSTANCE.refresh();
            if (this.mc.thePlayer != null) {
               this.mc
                  .thePlayer
                  .addChatMessage(
                     new ChatComponentText("§a[ANS AutoBuilder]§f Замінено §e" + value + "§f блоків: §7" + this.targetName + "§f -> §a" + blockOption.displayName)
                  );
            }

            this.parentScreen.rebuildList();
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         this.replaceSelected();
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.tfSearch.isFocused()) {
         this.tfSearch.textboxKeyTyped(character, value);
         String text = this.tfSearch.getText();
         if (!text.equals(this.lastQuery)) {
            this.lastQuery = text;
            this.applyFilter(text);
         }
      }

      super.keyTyped(character, value);
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      this.tfSearch.mouseClicked(value, value2, value3);
      if (value3 == 0 && value >= this.listX && value <= this.listX + this.listW && value2 >= this.listY && value2 <= this.listY + this.listH) {
         int value4 = (value2 - this.listY - 4) / 22;
         int value5 = this.scrollOffset + value4;
         if (value5 >= 0 && value5 < this.filteredBlocks.size()) {
            long currentTimeMillis2 = System.currentTimeMillis();
            if (value5 == this.lastClickedIndex && currentTimeMillis2 - this.lastClickTime < 350L) {
               this.selectedIndex = value5;
               this.replaceSelected();
               return;
            }

            this.selectedIndex = value5;
            this.lastClickedIndex = value5;
            this.lastClickTime = currentTimeMillis2;
            this.btnSelect.enabled = true;
         }
      }
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.filteredBlocks.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lВибір блоку для заміни: §e" + this.targetName, this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj, "§7Пошук за назвою або ID (напр. diamond, алмаз, stone):", this.panelX + this.panelW / 2, this.panelY + 26, DarkPurpleStyle.TEXT_MUTED
      );
      DarkPurpleStyle.field(this.tfSearch);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);

      for (int index = 0; index < this.visibleRows; index++) {
         int value3 = this.scrollOffset + index;
         if (value3 >= this.filteredBlocks.size()) {
            break;
         }

         GuiBlockPicker.BlockOption blockOption = this.filteredBlocks.get(value3);
         int value4 = this.listY + 4 + index * 22;
         if (value3 == this.selectedIndex) {
            Gui.drawRect(this.listX + 2, value4 - 1, this.listX + this.listW - 2, value4 + 22 - 3, DarkPurpleStyle.SELECTED);
         }

         RenderHelper.enableGUIStandardItemLighting();

         try {
            ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), blockOption.stack, this.listX + 6, value4 + 1);
         } catch (Throwable throwable) {
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         this.fontRendererObj.drawString(blockOption.displayName, this.listX + 28, value4 + 5, DarkPurpleStyle.TEXT_PRIMARY);
         int stringWidth = this.fontRendererObj.getStringWidth(blockOption.regName);
         this.fontRendererObj.drawString("§7" + blockOption.regName, this.listX + this.listW - stringWidth - 8, value4 + 5, DarkPurpleStyle.TEXT_MUTED);
      }

      super.drawScreen(value, value2, amount);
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

      BlockOption(Block block2, int value, ItemStack itemStack, String text, String text2) {
         this.block = block2;
         this.meta = value;
         this.stack = itemStack;
         this.displayName = text;
         this.regName = text2;
      }
   }
}
