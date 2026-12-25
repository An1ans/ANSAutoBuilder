package com.ans.autobuilder.client.gui;

import com.ans.aistudio.gui.UiTheme;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.CompressedStreamTools;
import java.util.Set;
import java.util.HashSet;
import java.io.IOException;
import net.minecraft.util.ChatComponentText;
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

   public GuiAutoBuildConfirm(GuiScreen guiScreen, List<SchematicaHelper.BlockEntry> blockEntryList) {
      this(guiScreen, new SchematicaHelper.CollectResult(blockEntryList, 0, 0));
   }

   public GuiAutoBuildConfirm(GuiScreen guiScreen, SchematicaHelper.CollectResult collectResult) {
      this.parentScreen = guiScreen;
      this.entries = collectResult.entries;
      this.skippedLiquids = collectResult.skippedLiquids;
      this.skippedEntities = collectResult.skippedEntities;
      this.materials = SchematicaHelper.summarizeMaterials(this.entries);
      String text = ClientProxy.schematic != null && ClientProxy.schematic.name != null ? ClientProxy.schematic.name : "Проєкт";
      int lastIndexOf2 = text.lastIndexOf(46);
      if (lastIndexOf2 > 0) {
         text = text.substring(0, lastIndexOf2);
      }

      this.projectName = text;
   }

   public void initGui() {
      this.buttonList.clear();
      this.panelW = Math.min(this.width - 8, 380);
      this.panelH = Math.min(this.height - 6, 314);
      int value = (this.panelW - 40) / 3;
      this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.materials.size() - this.rows()));
      this.panelX = (this.width - this.panelW) / 2;
      this.panelY = (this.height - this.panelH) / 2;
      this.tfProjectName = new GuiTextField(this.fontRendererObj, this.panelX + 76, this.panelY + 56, this.panelW - 92, 16);
      this.tfProjectName.setMaxStringLength(40);
      this.tfProjectName.setText(this.projectName);
      boolean flag = ClientStatusCache.hasDeluxeStatus && ModConfig.enableScheduler;
      this.btnSchedule = new DarkPurpleStyle.StyledButton(
         5, this.panelX + 16, this.panelY + this.panelH - 80, (this.panelW - 36) / 2, 18, this.getScheduleLabel(), false
      );
      this.btnSchedule.enabled = flag;
      this.btnOffline = new DarkPurpleStyle.StyledButton(
         6,
         this.panelX + 20 + (this.panelW - 36) / 2,
         this.panelY + this.panelH - 80,
         (this.panelW - 36) / 2,
         18,
         "Офлайн: " + (this.allowOffline ? "§aУВІМК." : "ВИМК."),
         false
      );
      this.btnOffline.enabled = flag;
      this.buttonList.add(this.btnSchedule);
      this.buttonList.add(this.btnOffline);
      this.btnOrder = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 16, this.panelY + this.panelH - 58, this.panelW - 32, 20, "Порядок: " + this.buildOrder.displayName, false
      );
      this.buttonList.add(this.btnOrder);
      this.buttonList.add(new DarkPurpleStyle.StyledButton(1, this.panelX + 16, this.panelY + this.panelH - 32, value, 22, "Почати", true));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(2, this.panelX + 20 + value, this.panelY + this.panelH - 32, value, 22, "В чергу", false));
      this.buttonList.add(new DarkPurpleStyle.StyledButton(4, this.panelX + 24 + 2 * value, this.panelY + this.panelH - 32, value, 22, "Скасувати", false));
   }

   protected void keyTyped(char character, int value) {
      if (this.tfProjectName != null && this.tfProjectName.textboxKeyTyped(character, value)) {
         this.projectName = this.tfProjectName.getText();
      } else {
         super.keyTyped(character, value);
      }
   }

   protected void mouseClicked(int value, int value2, int value3) {
      super.mouseClicked(value, value2, value3);
      if (this.tfProjectName != null) {
         this.tfProjectName.mouseClicked(value, value2, value3);
      }

      int value4 = this.panelX + 16;
      int value5 = this.panelY + 78;
      int value6 = this.panelW - 32;
      int rows2 = 2 + 21 * this.rows();
      if (value3 == 0 && value >= value4 && value <= value4 + value6 && value2 >= value5 && value2 <= value5 + rows2) {
         int value7 = (value2 - value5 - 2) / 21;
         if (value7 >= this.rows()) {
            return;
         }

         int value8 = this.scrollOffset + value7;
         if (value8 >= 0 && value8 < this.materials.size()) {
            this.selectedMatIdx = value8;
            ItemStack itemStack = this.materials.get(value8).stack;
            if (itemStack != null && itemStack.getItem() != null) {
               Block block2 = Block.getBlockFromItem(itemStack.getItem());
               if (block2 != null) {
                  this.priorityBlockId = Block.getIdFromBlock(block2);
                  this.priorityMeta = itemStack.getItemDamage();
               }
            }
         }
      }
   }

   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id == 4) {
         this.mc.displayGuiScreen(this.parentScreen);
      } else if (guiButton.id == 5) {
         this.scheduleMode = (this.scheduleMode + 1) % 3;
         this.btnSchedule.displayString = this.getScheduleLabel();
      } else if (guiButton.id == 6) {
         this.allowOffline = !this.allowOffline;
         this.btnOffline.displayString = "Офлайн: " + (this.allowOffline ? "§aУВІМК." : "ВИМК.");
      } else if (guiButton.id == 3) {
         this.buildOrder = this.buildOrder.next();
         this.btnOrder.displayString = "Порядок: " + this.buildOrder.displayName;
      } else if (guiButton.id == 1 || guiButton.id == 2) {
         boolean flag = guiButton.id == 2;
         this.sendStartPackets(flag);
         this.mc.displayGuiScreen(null);
      }
   }

   private void sendStartPackets(boolean flag) {
      boolean activeKey = GuiStyledControl.hasActiveKey(this.mc.thePlayer);
      long resolveActiveSecurityKey2 = GuiStyledControl.resolveActiveSecurityKey(this.mc.thePlayer);
      String text = this.tfProjectName != null && !this.tfProjectName.getText().trim().isEmpty() ? this.tfProjectName.getText().trim() : "Проєкт";
      int size2 = this.entries.size();
      int value = 0;
      int seq = 0;
      int droppedTiles = 0;

      for (boolean flag2 = true; value < size2; flag2 = false) {
         ArrayList<ServerAutoBuilder.BuildBlock> buildBlockList = new ArrayList<>(256);
         Set<Integer> palette = new HashSet<>();
         int value2 = 0;
         int bytes = 256;

         // A serverbound custom payload is capped at 32767 bytes, so chunks are cut by size.
         while (value < size2 && buildBlockList.size() < 1000 && value2 < 120) {
            SchematicaHelper.BlockEntry blockEntry = this.entries.get(value);
            NBTTagCompound tile = blockEntry.tileNbt;
            int size = 16 + (palette.contains(blockEntry.blockId) ? 0 : 128);
            if (tile != null) {
               int packed = compressedSize(tile);
               if (packed > 16384) {
                  tile = null;
               } else {
                  size += packed + 2;
               }
            }

            if (!buildBlockList.isEmpty() && bytes + size > 30000) {
               break;
            }

            value++;
            bytes += size;
            if (tile == null && blockEntry.tileNbt != null) {
               droppedTiles++;
            }

            palette.add(blockEntry.blockId);
            buildBlockList.add(new ServerAutoBuilder.BuildBlock(blockEntry.x, blockEntry.y, blockEntry.z, blockEntry.blockId, blockEntry.meta, tile));
            if (tile != null) {
               value2++;
            }
         }

         boolean flag3 = value >= size2;
         boolean flag4 = ClientStatusCache.hasDeluxeStatus && ModConfig.enableScheduler;
         PacketStartAutoBuild packet = new PacketStartAutoBuild(
               activeKey,
               resolveActiveSecurityKey2,
               flag2,
               flag3,
               this.buildOrder.ordinal(),
               this.priorityBlockId,
               this.priorityMeta,
               text,
               flag,
               flag4 ? this.scheduleMode : 0,
               flag4 && this.allowOffline,
               buildBlockList);
         packet.seq = seq++;
         com.ans.autobuilder.client.ClientHooks.builtFrom.put(text, ClientProxy.schematic);
         PacketHandler.INSTANCE.sendToServer(packet);
      }

      if (droppedTiles > 0) {
         this.mc.thePlayer.addChatMessage(new ChatComponentText(
               "§e[ANS AutoBuilder]§f Дані §e" + droppedTiles + "§f блоків завеликі для передачі: налаштуйте їх вручну."));
      }

      SchematicEditorState.exitEditorVisuals();
      MultiblockHighlighter.invalidate();
   }

   private static int compressedSize(NBTTagCompound tag) {
      try {
         return CompressedStreamTools.compress(tag).length;
      } catch (IOException e) {
         return Integer.MAX_VALUE;
      }
   }

   private int rows() {
      return Math.max(1, (this.panelH - 164) / 21);
   }

   public void handleMouseInput() {
      super.handleMouseInput();
      int eventDWheel = Mouse.getEventDWheel();
      if (eventDWheel != 0) {
         if (eventDWheel > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (eventDWheel < 0 && this.scrollOffset < Math.max(0, this.materials.size() - this.rows())) {
            this.scrollOffset++;
         }
      }
   }

   public void drawScreen(int value, int value2, float amount) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.drawCenteredString(this.fontRendererObj, "§lПідтвердження автобудування", this.panelX + this.panelW / 2, this.panelY + 10, DarkPurpleStyle.TEXT_PRIMARY);
      String text = ClientStatusCache.hasDeluxeStatus ? "§dDeluxe" : "§e" + ClientStatusCache.normalBuildRadius + " бл.";
      this.fontRendererObj.drawString("Блоків: §6" + this.entries.size() + " §7| Режим: " + text, this.panelX + 18, this.panelY + 26, DarkPurpleStyle.TEXT_PRIMARY);
      this.fontRendererObj
         .drawString("Пропущено · рідин §b" + this.skippedLiquids + "§f, сутностей §b" + this.skippedEntities, this.panelX + 18, this.panelY + 39, DarkPurpleStyle.TEXT_MUTED);
      this.fontRendererObj.drawString("Проєкт:", this.panelX + 18, this.panelY + 60, DarkPurpleStyle.TEXT_MUTED);
      if (this.tfProjectName != null) {
         DarkPurpleStyle.field(this.tfProjectName);
      }

      int value3 = this.panelX + 16;
      int value4 = this.panelY + 78;
      int value5 = this.panelW - 32;
      int rows2 = 2 + 21 * this.rows();
      Gui.drawRect(value3, value4, value3 + value5, value4 + rows2, DarkPurpleStyle.INSET);
      int rows3 = this.rows();

      for (int index = 0; index < rows3; index++) {
         int value6 = this.scrollOffset + index;
         if (value6 >= this.materials.size()) {
            break;
         }

         SchematicaHelper.MaterialSummary materialSummary = this.materials.get(value6);
         int value7 = value4 + 2 + index * 21;
         if (value6 == this.selectedMatIdx && this.buildOrder == BuildOrder.MATERIAL_FIRST) {
            Gui.drawRect(value3 + 2, value7, value3 + value5 - 2, value7 + 20, DarkPurpleStyle.ROW);
         }

         RenderHelper.enableGUIStandardItemLighting();

         try {
            ITEM_RENDERER.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), materialSummary.stack, value3 + 6, value7 + 2);
         } catch (Throwable throwable) {
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         String text2 = this.fontRendererObj.trimStringToWidth(materialSummary.stack.getDisplayName(), value5 - 105);
         this.fontRendererObj.drawString(text2, value3 + 28, value7 + 6, DarkPurpleStyle.TEXT_PRIMARY);
         String text3 = "x" + materialSummary.count;
         int stringWidth = this.fontRendererObj.getStringWidth(text3);
         this.fontRendererObj.drawString(text3, value3 + value5 - stringWidth - 10, value7 + 6, UiTheme.ACCENT_AMBER);
      }

      super.drawScreen(value, value2, amount);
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

   public boolean doesGuiPauseGame() {
      return false;
   }
}
