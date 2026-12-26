package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketOrderMaterials;
import com.ans.autobuilder.network.PacketRequestMaterialsStatus;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.handler.ConfigurationHandler;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiStyledMaterials extends GuiScreen {
   private static final RenderItem ITEM_RENDERER = new RenderItem();
   private static final int ROW_H = 26;
   private final GuiScreen parentScreen;
   private final List<GuiStyledMaterials.MaterialRow> rows = new ArrayList<>();
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int visibleRows;
   private int scrollOffset = 0;
   private GuiTextField tfSchematicName;
   private String currentNameText;
   private static final int BTN_SAVE_CHANGES = 1;
   private static final int BTN_BACK = 2;
   private static final int BTN_CABLE_TIERS = 3;
   private static final int BTN_ORDER_MISSING = 4;

   public GuiStyledMaterials(GuiScreen guiScreen) {
      this.parentScreen = guiScreen;
      SchematicWorld schematicWorld = ClientProxy.schematic;
      String text = schematicWorld != null && schematicWorld.name != null ? schematicWorld.name : "modified_schematic";
      int lastIndexOf2 = text.lastIndexOf(46);
      if (lastIndexOf2 > 0) {
         text = text.substring(0, lastIndexOf2);
      }

      this.currentNameText = text;
      this.rebuildList();
   }

   private String resolveModId(Block block2, ItemStack itemStack) {
      try {
         if (itemStack != null && itemStack.getItem() != null) {
            UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(itemStack.getItem());
            if (uniqueIdentifier != null && uniqueIdentifier.modId != null) {
               return uniqueIdentifier.modId;
            }
         }

         if (block2 != null) {
            UniqueIdentifier uniqueIdentifier2 = GameRegistry.findUniqueIdentifierFor(block2);
            if (uniqueIdentifier2 != null && uniqueIdentifier2.modId != null) {
               return uniqueIdentifier2.modId;
            }
         }
      } catch (Throwable throwable) {
      }

      return "minecraft";
   }

   public void rebuildList() {
      this.rows.clear();
      SchematicWorld schematicWorld = ClientProxy.schematic;
      ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
      if (schematicWorld != null && iSchematic != null) {
         int width2 = iSchematic.getWidth();
         int height2 = iSchematic.getHeight();
         int length2 = iSchematic.getLength();
         LinkedHashMap<String, GuiStyledMaterials.MaterialRow> map = new LinkedHashMap<>();

         for (int index = 0; index < height2; index++) {
            for (int index2 = 0; index2 < width2; index2++) {
               for (int index3 = 0; index3 < length2; index3++) {
                  Block block2 = iSchematic.getBlock(index2, index, index3);
                  if (block2 != null && block2 != Blocks.air && !ModTileCompat.isLiquidBlock(block2)) {
                     int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                     TileEntity tileEntity = iSchematic.getTileEntity(index2, index, index3);
                     NBTTagCompound nbtTagCompound = ModTileCompat.captureAndSanitizeTileNbt(tileEntity);
                     List list = ModTileCompat.resolveItemStacks(block2, blockMetadata, nbtTagCompound);
                     if (!list.isEmpty()) {
                        for (int index4 = 0; index4 < list.size(); index4++) {
                           ItemStack itemStack = (ItemStack)list.get(index4);
                           if (itemStack != null && itemStack.getItem() != null) {
                              String text = Block.getIdFromBlock(block2)
                                 + ":"
                                 + blockMetadata
                                 + ":"
                                 + com.ans.autobuilder.compat.ArchCraft.itemKey(itemStack);
                              GuiStyledMaterials.MaterialRow materialRow = (GuiStyledMaterials.MaterialRow)map.get(text);
                              if (materialRow == null) {
                                 String text2;
                                 try {
                                    text2 = itemStack.getDisplayName();
                                 } catch (Throwable throwable) {
                                    text2 = block2.getUnlocalizedName();
                                 }

                                 String text3 = com.ans.autobuilder.compat.ArchCraft.itemKey(itemStack);
                                 map.put(text, new GuiStyledMaterials.MaterialRow(this.resolveModId(block2, itemStack), block2, blockMetadata, itemStack, text2, text3, 1));
                              } else {
                                 materialRow.count++;
                              }
                           }
                        }
                     } else {
                        String text4 = Block.getIdFromBlock(block2) + ":" + blockMetadata;
                        GuiStyledMaterials.MaterialRow materialRow2 = (GuiStyledMaterials.MaterialRow)map.get(text4);
                        if (materialRow2 == null) {
                           Item item2 = Item.getItemFromBlock(block2);
                           ItemStack itemStack2 = item2 != null ? new ItemStack(item2, 1, block2.damageDropped(blockMetadata)) : null;

                           String text5;
                           try {
                              text5 = itemStack2 != null ? itemStack2.getDisplayName() : block2.getLocalizedName();
                           } catch (Throwable throwable2) {
                              text5 = block2.getUnlocalizedName();
                           }

                           String text6 = itemStack2 != null && itemStack2.getItem() != null
                              ? Item.getIdFromItem(itemStack2.getItem()) + ":" + itemStack2.getItemDamage()
                              : "";
                           map.put(text4, new GuiStyledMaterials.MaterialRow(this.resolveModId(block2, itemStack2), block2, blockMetadata, itemStack2, text5, text6, 1));
                        } else {
                           materialRow2.count++;
                        }
                     }
                  }
               }
            }
         }

         TreeMap<String, List<GuiStyledMaterials.MaterialRow>> map2 = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
         ArrayList<String> stringList = new ArrayList<>();

         for (GuiStyledMaterials.MaterialRow materialRow3 : map.values()) {
            List<GuiStyledMaterials.MaterialRow> materialRowList = map2.get(materialRow3.modId);
            if (materialRowList == null) {
               materialRowList = new ArrayList();
               map2.put(materialRow3.modId, materialRowList);
            }

            materialRowList.add(materialRow3);
            if (!materialRow3.statusKey.isEmpty() && !stringList.contains(materialRow3.statusKey)) {
               stringList.add(materialRow3.statusKey);
            }
         }

         for (Entry<String, List<GuiStyledMaterials.MaterialRow>> entry : map2.entrySet()) {
            this.rows.add(new GuiStyledMaterials.MaterialRow((String)entry.getKey()));
            this.rows.addAll((Collection<? extends GuiStyledMaterials.MaterialRow>)entry.getValue());
         }

         this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.rows.size() - Math.max(1, this.visibleRows)));
         if (!stringList.isEmpty() && this.mc != null && this.mc.thePlayer != null) {
            boolean activeKey = GuiStyledControl.hasActiveKey(this.mc.thePlayer);
            long resolveActiveSecurityKey2 = GuiStyledControl.resolveActiveSecurityKey(this.mc.thePlayer);
            PacketHandler.INSTANCE.sendToServer(new PacketRequestMaterialsStatus(activeKey, resolveActiveSecurityKey2, stringList));
         }
      }
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 20, 560);
      this.panelH = Math.min(this.height - 20, 340);
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 42;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 114;
      this.visibleRows = Math.max(3, (this.listH - 6) / 26);
      this.tfSchematicName = new GuiTextField(this.fontRendererObj, this.panelX + 16, this.panelY + this.panelH - 58, this.panelW - 210, 18);
      this.tfSchematicName.setMaxStringLength(64);
      this.tfSchematicName.setText(this.currentNameText);
      DarkPurpleStyle.StyledButton styledButton = new DarkPurpleStyle.StyledButton(
         1, this.panelX + this.panelW - 186, this.panelY + this.panelH - 60, 170, 22, "Зберегти зміни", true
      );
      styledButton.enabled = ClientProxy.schematic != null;
      this.buttonList.add(styledButton);
      DarkPurpleStyle.StyledButton styledButton2 = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 16, this.panelY + this.panelH - 30, 134, 20, "Тіри кабелів / труб", false
      );
      styledButton2.enabled = ClientProxy.schematic != null;
      this.buttonList.add(styledButton2);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 96, this.panelY + this.panelH - 30, 80, 20, "Назад", false));
      DarkPurpleStyle.StyledButton orderButton = new DarkPurpleStyle.StyledButton(
         BTN_ORDER_MISSING, this.panelX + 154, this.panelY + this.panelH - 30, this.panelW - 254, 20, this.panelW < 440 ? "Замовити нестачу" : "Замовити все, чого бракує", false
      );
      orderButton.enabled = ClientProxy.schematic != null;
      this.buttonList.add(orderButton);
      this.rebuildList();
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 2) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 1) {
         this.saveModifiedSchematic();
      } else if (guiButton.id == 3) {
         this.mc.displayGuiScreen(new GuiCableTierSwap(this, false));
      } else if (guiButton.id == BTN_ORDER_MISSING) {
         this.orderMissing();
         guiButton.enabled = false; // one click, one order; reopening the screen allows the next
      }
   }

   /** Item key to amount for every block that does not stand in the world yet. */
   static java.util.Map<String, Integer> missingItems(net.minecraft.world.World world, SchematicWorld hologram, ISchematic schematic) {
      java.util.Map<String, Integer> needed = new LinkedHashMap<>();
      for (int y = 0; y < schematic.getHeight(); y++) {
         for (int x = 0; x < schematic.getWidth(); x++) {
            for (int z = 0; z < schematic.getLength(); z++) {
               Block block = schematic.getBlock(x, y, z);
               if (block == null || block == Blocks.air || ModTileCompat.isLiquidBlock(block)) {
                  continue;
               }
               int meta = schematic.getBlockMetadata(x, y, z);
               int placed = ModTileCompat.survivalMeta(block, meta);
               int wx = hologram.position.x + x, wy = hologram.position.y + y, wz = hologram.position.z + z;
               if (world.getBlock(wx, wy, wz) == block) {
                  int standing = world.getBlockMetadata(wx, wy, wz);
                  if (standing == meta || standing == placed) {
                     continue;
                  }
               }
               NBTTagCompound tag = ModTileCompat.captureAndSanitizeTileNbt(schematic.getTileEntity(x, y, z));
               for (ItemStack stack : ModTileCompat.resolveItemStacks(block, placed, tag)) {
                  if (stack != null && stack.getItem() != null) {
                     needed.merge(com.ans.autobuilder.compat.ArchCraft.itemKey(stack), 1, (a, b) -> Math.min(PacketOrderMaterials.MAX_COUNT, a + b));
                  }
               }
            }
         }
      }
      return needed;
   }

   /** Sends what the blocks not yet standing in the world cost; the server subtracts the stock and starts the crafts. */
   private void orderMissing() {
      SchematicWorld hologram = ClientProxy.schematic;
      ISchematic schematic = SchematicaHelper.getUnderlyingSchematic(hologram);
      if (hologram == null || schematic == null || this.mc.thePlayer == null) {
         return;
      }
      java.util.Map<String, Integer> needed = missingItems(this.mc.theWorld, hologram, schematic);
      if (needed.isEmpty() || needed.size() > PacketOrderMaterials.MAX_KINDS) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText(needed.isEmpty()
            ? "§a[ANS AutoBuilder]§f Схему вже побудовано: замовляти нічого."
            : "§c[ANS AutoBuilder]§f Забагато видів предметів (" + needed.size() + ", можна " + PacketOrderMaterials.MAX_KINDS + "). Розділіть схему."));
         return;
      }
      PacketHandler.INSTANCE.sendToServer(new PacketOrderMaterials(
         GuiStyledControl.hasActiveKey(this.mc.thePlayer), GuiStyledControl.resolveActiveSecurityKey(this.mc.thePlayer), needed));
   }

   private void saveModifiedSchematic() {
      SchematicWorld schematicWorld = ClientProxy.schematic;
      ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
      if (schematicWorld != null && iSchematic != null) {
         String text = this.tfSchematicName.getText().trim();
         if (text.isEmpty()) {
            text = "modified_schematic";
         }

         this.currentNameText = text;
         String text2 = text.toLowerCase(java.util.Locale.ROOT).endsWith(".schematic") ? text : text + ".schematic";
         File file = ConfigurationHandler.schematicDirectory;
         if (file == null) {
            file = new File(this.mc.mcDataDir, "schematics");
         }

         if (!file.exists()) {
            file.mkdirs();
         }

         File file2 = new File(file, text2);
         boolean writeToFile2 = SchematicFormat.writeToFile(file2, iSchematic, this.mc.theWorld);
         if (writeToFile2) {
            schematicWorld.name = text2;
         }

         if (this.mc.thePlayer != null) {
            this.mc
               .thePlayer
               .addChatMessage(
                  new ChatComponentText(
                     writeToFile2 ? "§a[ANS AutoBuilder]§f Схему збережено з новими блоками: §e" + text2 : "§c[ANS AutoBuilder]§f Помилка збереження схеми!"
                  )
               );
         }
      }
   }

   private void deleteBlockFromSchematic(Block block2, int value, String text) {
      SchematicWorld schematicWorld = ClientProxy.schematic;
      ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
      if (schematicWorld != null && iSchematic != null && block2 != null) {
         int width2 = iSchematic.getWidth();
         int height2 = iSchematic.getHeight();
         int length2 = iSchematic.getLength();
         int value2 = 0;

         for (int index = 0; index < height2; index++) {
            for (int index2 = 0; index2 < width2; index2++) {
               for (int index3 = 0; index3 < length2; index3++) {
                  Block block3 = iSchematic.getBlock(index2, index, index3);
                  int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                  if (block3 == block2 && blockMetadata == value) {
                     iSchematic.setBlock(index2, index, index3, Blocks.air, 0);

                     try {
                        iSchematic.removeTileEntity(index2, index, index3);
                     } catch (Throwable throwable) {
                     }

                     value2++;
                  }
               }
            }
         }

         RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
         SchematicPrinter.INSTANCE.refresh();
         this.rebuildList();
         if (this.mc.thePlayer != null) {
            this.mc
               .thePlayer
               .addChatMessage(new ChatComponentText("§e[ANS AutoBuilder]§f Видалено зі схеми §c" + value2 + "§f блоків: §7" + text));
         }
      }
   }

   protected void keyTyped(char character, int value) {
      if (this.tfSchematicName.isFocused()) {
         this.tfSchematicName.textboxKeyTyped(character, value);
         this.currentNameText = this.tfSchematicName.getText();
      }

      super.keyTyped(character, value);
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      this.tfSchematicName.mouseClicked(value, value2, value3);
      if (value3 == 0) {
         byte value4 = 64;
         byte value5 = 18;
         int value6 = this.listX + this.listW - value4 - 6;
         int value7 = value6 - value4 - 4;

         for (int index = 0; index < this.visibleRows; index++) {
            int value8 = this.scrollOffset + index;
            if (value8 >= this.rows.size()) {
               break;
            }

            GuiStyledMaterials.MaterialRow materialRow = this.rows.get(value8);
            if (!materialRow.isHeader) {
               int value9 = this.listY + 4 + index * 26;
               int value10 = value9 + 3;
               if (value >= value7 && value <= value7 + value4 && value2 >= value10 && value2 <= value10 + value5) {
                  this.mc.displayGuiScreen(GuiRegistryBlockPicker.plain(this, "Замінити: " + materialRow.displayName, picked -> this.replaceBlock(materialRow, picked)));
                  return;
               }

               if (value >= value6 && value <= value6 + value4 && value2 >= value10 && value2 <= value10 + value5) {
                  this.deleteBlockFromSchematic(materialRow.block, materialRow.meta, materialRow.displayName);
                  return;
               }

               if (value >= this.listX && value < value7 && value2 >= value9 && value2 <= value9 + 26) {
                  SchematicEditorState.toggleHighlightMaterial(materialRow.block, materialRow.meta, materialRow.displayName);
                  return;
               }
            }
         }
      }
   }

   private void replaceBlock(GuiStyledMaterials.MaterialRow row, com.ans.aistudio.core.BlockEntry picked) {
      SchematicWorld world = ClientProxy.schematic;
      ISchematic schematic = SchematicaHelper.getUnderlyingSchematic(world);
      if (world == null || schematic == null) return;
      int count = 0;
      for (int y = 0; y < schematic.getHeight(); y++) {
         for (int x = 0; x < schematic.getWidth(); x++) {
            for (int z = 0; z < schematic.getLength(); z++) {
               if (schematic.getBlock(x, y, z) == row.block && schematic.getBlockMetadata(x, y, z) == row.meta) {
                  schematic.setBlock(x, y, z, picked.block, picked.meta);
                  count++;
               }
            }
         }
      }
      RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(world);
      SchematicPrinter.INSTANCE.refresh();
      if (this.mc.thePlayer != null) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Замінено §e" + count + "§f блоків: §7" + row.displayName + "§f -> §a" + picked.getDisplayName()));
      }
      this.rebuildList();
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         int max2 = Math.max(0, this.rows.size() - this.visibleRows);
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < max2) {
            this.scrollOffset++;
         }
      }
   }

   private int countInInventory(ItemStack itemStack) {
      if (itemStack != null && itemStack.getItem() != null && this.mc.thePlayer != null) {
         int value = 0;
         Item item2 = itemStack.getItem();
         int itemDamage = itemStack.getItemDamage();
         ItemStack[] itemStackArray = this.mc.thePlayer.inventory.mainInventory;

         for (int index = 0; index < itemStackArray.length; index++) {
            ItemStack itemStack2 = itemStackArray[index];
            if (itemStack2 != null && itemStack2.getItem() == item2 && itemStack2.getItemDamage() == itemDamage) {
               value += itemStack2.stackSize;
            }
         }

         return value;
      } else {
         return 0;
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lМатеріали схеми (за модами) та заміна блоків", this.panelX + this.panelW / 2, this.panelY + 12, DarkPurpleStyle.TEXT_PRIMARY);
      this.drawCenteredString(
         this.fontRendererObj,
         "§7Показано наявність в інвентарі, МЄ-мережі та можливість автокрафту AE2",
         this.panelX + this.panelW / 2,
         this.panelY + 26,
         DarkPurpleStyle.TEXT_MUTED
      );
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.INSET);
      Gui.drawRect(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.drawRect(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.rows.isEmpty()) {
         this.drawCenteredString(this.fontRendererObj, "Схема не завантажена або порожня", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, DarkPurpleStyle.TEXT_MUTED);
      } else {
         byte value3 = 64;
         byte value4 = 18;
         int value5 = this.listX + this.listW - value3 - 6;
         int value6 = value5 - value3 - 4;

         for (int index = 0; index < this.visibleRows; index++) {
            int value7 = this.scrollOffset + index;
            if (value7 >= this.rows.size()) {
               break;
            }

            GuiStyledMaterials.MaterialRow materialRow = this.rows.get(value7);
            int value8 = this.listY + 4 + index * 26;
            if (materialRow.isHeader) {
               Gui.drawRect(this.listX + 2, value8 + 2, this.listX + this.listW - 2, value8 + 26 - 3, DarkPurpleStyle.ROW);
               this.fontRendererObj.drawString("§d§l[" + materialRow.modId + "]", this.listX + 8, value8 + 8, DarkPurpleStyle.ACCENT_GLOW);
            } else {
               boolean idFromBlock = materialRow.block != null
                  && SchematicEditorState.highlightBlockId == Block.getIdFromBlock(materialRow.block)
                  && SchematicEditorState.highlightMeta == materialRow.meta;
               if (idFromBlock) {
                  Gui.drawRect(this.listX + 2, value8, this.listX + this.listW - 2, value8 + 26 - 1, DarkPurpleStyle.SELECTED & 0x80FFFFFF);
               }

               if (materialRow.stack != null) {
                  RenderHelper.enableGUIStandardItemLighting();

                  try {
                     ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), materialRow.stack, this.listX + 6, value8 + 3);
                  } catch (Throwable throwable) {
                  }

                  RenderHelper.disableStandardItemLighting();
                  GL11.glDisable(2896);
               }

               this.fontRendererObj.drawString(materialRow.displayName, this.listX + 28, value8 + 2, DarkPurpleStyle.TEXT_PRIMARY);
               int countInInventory2 = this.countInInventory(materialRow.stack);
               ClientStatusCache.MaterialMEStatus materialMEStatus = ClientStatusCache.MATERIAL_STATUS.get(materialRow.statusKey);
               long value9 = materialMEStatus != null ? materialMEStatus.inME : 0L;
               boolean flag = materialMEStatus != null && materialMEStatus.craftable;
               boolean flag2 = countInInventory2 + value9 >= materialRow.count;
               String text = (flag2 ? "§a" : (flag ? "§e" : "§c"))
                  + "Потрібно: "
                  + materialRow.count
                  + " §7| Інв: §f"
                  + countInInventory2
                  + " §7| МЕ: §b"
                  + value9
                  + (flag ? " §7| §aМожна скрафтити" : "");
               this.fontRendererObj.drawString(text, this.listX + 28, value8 + 13, DarkPurpleStyle.TEXT_MUTED);
               int value10 = value8 + 3;
               boolean flag3 = value >= value6 && value <= value6 + value3 && value2 >= value10 && value2 <= value10 + value4;
               int value11 = flag3 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG;
               int value12 = flag3 ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED;
               Gui.drawRect(value6, value10, value6 + value3, value10 + value4, value11);
               Gui.drawRect(value6, value10, value6 + value3, value10 + 1, value12);
               Gui.drawRect(value6, value10 + value4 - 1, value6 + value3, value10 + value4, value12);
               Gui.drawRect(value6, value10, value6 + 1, value10 + value4, value12);
               Gui.drawRect(value6 + value3 - 1, value10, value6 + value3, value10 + value4, value12);
               this.drawCenteredString(this.fontRendererObj, "Замінити", value6 + value3 / 2, value10 + 5, DarkPurpleStyle.TEXT_PRIMARY);
               boolean flag4 = value >= value5 && value <= value5 + value3 && value2 >= value10 && value2 <= value10 + value4;
               int value13 = flag4 ? -865395409 : -1439034078;
               int value14 = flag4 ? -43674 : -8771525;
               Gui.drawRect(value5, value10, value5 + value3, value10 + value4, value13);
               Gui.drawRect(value5, value10, value5 + value3, value10 + 1, value14);
               Gui.drawRect(value5, value10 + value4 - 1, value5 + value3, value10 + value4, value14);
               Gui.drawRect(value5, value10, value5 + 1, value10 + value4, value14);
               Gui.drawRect(value5 + value3 - 1, value10, value5 + value3, value10 + value4, value14);
               this.drawCenteredString(this.fontRendererObj, "Видалити", value5 + value3 / 2, value10 + 5, -19523);
            }
         }
      }

      this.fontRendererObj.drawString("Перейменувати / зберегти як (.schematic):", this.panelX + 16, this.panelY + this.panelH - 70, DarkPurpleStyle.TEXT_MUTED);
      DarkPurpleStyle.field(this.tfSchematicName);
      super.drawScreen(value, value2, amount);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   private static class MaterialRow {
      final boolean isHeader;
      final String modId;
      final Block block;
      final int meta;
      final ItemStack stack;
      final String displayName;
      final String statusKey;
      int count;

      MaterialRow(String text) {
         this.isHeader = true;
         this.modId = text;
         this.block = null;
         this.meta = 0;
         this.stack = null;
         this.displayName = text;
         this.statusKey = "";
         this.count = 0;
      }

      MaterialRow(String text, Block block2, int value, ItemStack itemStack, String text2, String text3, int value2) {
         this.isHeader = false;
         this.modId = text;
         this.block = block2;
         this.meta = value;
         this.stack = itemStack;
         this.displayName = text2;
         this.statusKey = text3;
         this.count = value2;
      }
   }
}
