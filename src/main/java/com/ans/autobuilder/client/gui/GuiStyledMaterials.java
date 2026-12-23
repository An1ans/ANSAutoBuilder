package com.ans.autobuilder.client.gui;

import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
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

   public GuiStyledMaterials(GuiScreen var1) {
      this.parentScreen = var1;
      SchematicWorld var2 = ClientProxy.schematic;
      String var3 = var2 != null && var2.name != null ? var2.name : "modified_schematic";
      int var4 = var3.lastIndexOf(46);
      if (var4 > 0) {
         var3 = var3.substring(0, var4);
      }

      this.currentNameText = var3;
      this.rebuildList();
   }

   private String resolveModId(Block var1, ItemStack var2) {
      try {
         if (var2 != null && var2.func_77973_b() != null) {
            UniqueIdentifier var3 = GameRegistry.findUniqueIdentifierFor(var2.func_77973_b());
            if (var3 != null && var3.modId != null) {
               return var3.modId;
            }
         }

         if (var1 != null) {
            UniqueIdentifier var5 = GameRegistry.findUniqueIdentifierFor(var1);
            if (var5 != null && var5.modId != null) {
               return var5.modId;
            }
         }
      } catch (Throwable var4) {
      }

      return "minecraft";
   }

   public void rebuildList() {
      this.rows.clear();
      SchematicWorld var1 = ClientProxy.schematic;
      ISchematic var2 = SchematicaHelper.getUnderlyingSchematic(var1);
      if (var1 != null && var2 != null) {
         int var3 = var2.getWidth();
         int var4 = var2.getHeight();
         int var5 = var2.getLength();
         LinkedHashMap var6 = new LinkedHashMap();

         for (int var7 = 0; var7 < var4; var7++) {
            for (int var8 = 0; var8 < var3; var8++) {
               for (int var9 = 0; var9 < var5; var9++) {
                  Block var10 = var2.getBlock(var8, var7, var9);
                  if (var10 != null && var10 != Blocks.field_150350_a && !ModTileCompat.isLiquidBlock(var10)) {
                     int var11 = var2.getBlockMetadata(var8, var7, var9);
                     TileEntity var12 = var2.getTileEntity(var8, var7, var9);
                     NBTTagCompound var13 = ModTileCompat.captureAndSanitizeTileNbt(var12);
                     List var14 = ModTileCompat.resolveItemStacks(var10, var11, var13);
                     if (!var14.isEmpty()) {
                        for (int var32 = 0; var32 < var14.size(); var32++) {
                           ItemStack var33 = (ItemStack)var14.get(var32);
                           if (var33 != null && var33.func_77973_b() != null) {
                              String var34 = Block.func_149682_b(var10)
                                 + ":"
                                 + var11
                                 + ":"
                                 + Item.func_150891_b(var33.func_77973_b())
                                 + ":"
                                 + var33.func_77960_j();
                              GuiStyledMaterials.MaterialRow var35 = (GuiStyledMaterials.MaterialRow)var6.get(var34);
                              if (var35 == null) {
                                 String var36;
                                 try {
                                    var36 = var33.func_82833_r();
                                 } catch (Throwable var21) {
                                    var36 = var10.func_149739_a();
                                 }

                                 String var37 = Item.func_150891_b(var33.func_77973_b()) + ":" + var33.func_77960_j();
                                 var6.put(var34, new GuiStyledMaterials.MaterialRow(this.resolveModId(var10, var33), var10, var11, var33, var36, var37, 1));
                              } else {
                                 var35.count++;
                              }
                           }
                        }
                     } else {
                        String var15 = Block.func_149682_b(var10) + ":" + var11;
                        GuiStyledMaterials.MaterialRow var16 = (GuiStyledMaterials.MaterialRow)var6.get(var15);
                        if (var16 == null) {
                           Item var17 = Item.func_150898_a(var10);
                           ItemStack var18 = var17 != null ? new ItemStack(var17, 1, var10.func_149692_a(var11)) : null;

                           String var19;
                           try {
                              var19 = var18 != null ? var18.func_82833_r() : var10.func_149732_F();
                           } catch (Throwable var22) {
                              var19 = var10.func_149739_a();
                           }

                           String var20 = var18 != null && var18.func_77973_b() != null
                              ? Item.func_150891_b(var18.func_77973_b()) + ":" + var18.func_77960_j()
                              : "";
                           var6.put(var15, new GuiStyledMaterials.MaterialRow(this.resolveModId(var10, var18), var10, var11, var18, var19, var20, 1));
                        } else {
                           var16.count++;
                        }
                     }
                  }
               }
            }
         }

         TreeMap var23 = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
         ArrayList var24 = new ArrayList();

         for (GuiStyledMaterials.MaterialRow var28 : var6.values()) {
            Object var31 = (List)var23.get(var28.modId);
            if (var31 == null) {
               var31 = new ArrayList();
               var23.put(var28.modId, var31);
            }

            var31.add(var28);
            if (!var28.statusKey.isEmpty() && !var24.contains(var28.statusKey)) {
               var24.add(var28.statusKey);
            }
         }

         for (Entry var29 : var23.entrySet()) {
            this.rows.add(new GuiStyledMaterials.MaterialRow((String)var29.getKey()));
            this.rows.addAll((Collection<? extends GuiStyledMaterials.MaterialRow>)var29.getValue());
         }

         this.scrollOffset = Math.min(this.scrollOffset, Math.max(0, this.rows.size() - Math.max(1, this.visibleRows)));
         if (!var24.isEmpty() && this.field_146297_k != null && this.field_146297_k.field_71439_g != null) {
            boolean var27 = GuiStyledControl.hasActiveKey(this.field_146297_k.field_71439_g);
            long var30 = GuiStyledControl.resolveActiveSecurityKey(this.field_146297_k.field_71439_g);
            PacketHandler.INSTANCE.sendToServer(new PacketRequestMaterialsStatus(var27, var30, var24));
         }
      }
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.panelW = Math.min(this.field_146294_l - 20, 560);
      this.panelH = Math.min(this.field_146295_m - 20, 340);
      this.panelX = (this.field_146294_l - this.panelW) / 2;
      this.panelY = (this.field_146295_m - this.panelH) / 2;
      this.listX = this.panelX + 16;
      this.listY = this.panelY + 42;
      this.listW = this.panelW - 32;
      this.listH = this.panelH - 114;
      this.visibleRows = Math.max(3, (this.listH - 6) / 26);
      this.tfSchematicName = new GuiTextField(this.field_146289_q, this.panelX + 16, this.panelY + this.panelH - 58, this.panelW - 210, 18);
      this.tfSchematicName.func_146203_f(64);
      this.tfSchematicName.func_146180_a(this.currentNameText);
      DarkPurpleStyle.StyledButton var1 = new DarkPurpleStyle.StyledButton(
         1, this.panelX + this.panelW - 186, this.panelY + this.panelH - 60, 170, 22, "Зберегти зміни", true
      );
      var1.field_146124_l = ClientProxy.schematic != null;
      this.field_146292_n.add(var1);
      DarkPurpleStyle.StyledButton var2 = new DarkPurpleStyle.StyledButton(
         3, this.panelX + 16, this.panelY + this.panelH - 30, 170, 20, "Тіри кабелів / труб ↑↓", false
      );
      var2.field_146124_l = ClientProxy.schematic != null;
      this.field_146292_n.add(var2);
      this.field_146292_n.add(new DarkPurpleStyle.StyledButton(2, this.panelX + this.panelW - 146, this.panelY + this.panelH - 30, 130, 20, "Назад", false));
      this.rebuildList();
   }

   protected void func_146284_a(GuiButton var1) {
      if (var1.field_146127_k == 2) {
         this.field_146297_k.func_147108_a(this.parentScreen);
      } else if (var1.field_146127_k == 1) {
         this.saveModifiedSchematic();
      } else if (var1.field_146127_k == 3) {
         this.field_146297_k.func_147108_a(new GuiCableTierSwap(this, false));
      }
   }

   private void saveModifiedSchematic() {
      SchematicWorld var1 = ClientProxy.schematic;
      ISchematic var2 = SchematicaHelper.getUnderlyingSchematic(var1);
      if (var1 != null && var2 != null) {
         String var3 = this.tfSchematicName.func_146179_b().trim();
         if (var3.isEmpty()) {
            var3 = "modified_schematic";
         }

         this.currentNameText = var3;
         String var4 = var3.toLowerCase().endsWith(".schematic") ? var3 : var3 + ".schematic";
         File var5 = ConfigurationHandler.schematicDirectory;
         if (var5 == null) {
            var5 = new File(this.field_146297_k.field_71412_D, "schematics");
         }

         if (!var5.exists()) {
            var5.mkdirs();
         }

         File var6 = new File(var5, var4);
         boolean var7 = SchematicFormat.writeToFile(var6, var2, this.field_146297_k.field_71441_e);
         if (var7) {
            var1.name = var4;
         }

         if (this.field_146297_k.field_71439_g != null) {
            this.field_146297_k
               .field_71439_g
               .func_145747_a(
                  new ChatComponentText(
                     var7 ? "§a[ANS AutoBuilder]§f Схему збережено з новими блоками: §e" + var4 : "§c[ANS AutoBuilder]§f Помилка збереження схеми!"
                  )
               );
         }
      }
   }

   private void deleteBlockFromSchematic(Block var1, int var2, String var3) {
      SchematicWorld var4 = ClientProxy.schematic;
      ISchematic var5 = SchematicaHelper.getUnderlyingSchematic(var4);
      if (var4 != null && var5 != null && var1 != null) {
         int var6 = var5.getWidth();
         int var7 = var5.getHeight();
         int var8 = var5.getLength();
         int var9 = 0;

         for (int var10 = 0; var10 < var7; var10++) {
            for (int var11 = 0; var11 < var6; var11++) {
               for (int var12 = 0; var12 < var8; var12++) {
                  Block var13 = var5.getBlock(var11, var10, var12);
                  int var14 = var5.getBlockMetadata(var11, var10, var12);
                  if (var13 == var1 && var14 == var2) {
                     var5.setBlock(var11, var10, var12, Blocks.field_150350_a, 0);

                     try {
                        var5.removeTileEntity(var11, var10, var12);
                     } catch (Throwable var16) {
                     }

                     var9++;
                  }
               }
            }
         }

         RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var4);
         SchematicPrinter.INSTANCE.refresh();
         this.rebuildList();
         if (this.field_146297_k.field_71439_g != null) {
            this.field_146297_k
               .field_71439_g
               .func_145747_a(new ChatComponentText("§e[ANS AutoBuilder]§f Видалено зі схеми §c" + var9 + "§f блоків: §7" + var3));
         }
      }
   }

   protected void func_73869_a(char var1, int var2) {
      if (this.tfSchematicName.func_146206_l()) {
         this.tfSchematicName.func_146201_a(var1, var2);
         this.currentNameText = this.tfSchematicName.func_146179_b();
      }

      super.func_73869_a(var1, var2);
   }

   protected void func_73864_a(int var1, int var2, int var3) {
      super.func_73864_a(var1, var2, var3);
      this.tfSchematicName.func_146192_a(var1, var2, var3);
      if (var3 == 0) {
         byte var4 = 64;
         byte var5 = 18;
         int var6 = this.listX + this.listW - var4 - 6;
         int var7 = var6 - var4 - 4;

         for (int var8 = 0; var8 < this.visibleRows; var8++) {
            int var9 = this.scrollOffset + var8;
            if (var9 >= this.rows.size()) {
               break;
            }

            GuiStyledMaterials.MaterialRow var10 = this.rows.get(var9);
            if (!var10.isHeader) {
               int var11 = this.listY + 4 + var8 * 26;
               int var12 = var11 + 3;
               if (var1 >= var7 && var1 <= var7 + var4 && var2 >= var12 && var2 <= var12 + var5) {
                  this.field_146297_k.func_147108_a(new GuiBlockPicker(this, var10.block, var10.meta, var10.displayName));
                  return;
               }

               if (var1 >= var6 && var1 <= var6 + var4 && var2 >= var12 && var2 <= var12 + var5) {
                  this.deleteBlockFromSchematic(var10.block, var10.meta, var10.displayName);
                  return;
               }

               if (var1 >= this.listX && var1 < var7 && var2 >= var11 && var2 <= var11 + 26) {
                  SchematicEditorState.toggleHighlightMaterial(var10.block, var10.meta, var10.displayName);
                  return;
               }
            }
         }
      }
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         int var2 = Math.max(0, this.rows.size() - this.visibleRows);
         if (var1 > 0 && this.scrollOffset > 0) {
            this.scrollOffset--;
         }

         if (var1 < 0 && this.scrollOffset < var2) {
            this.scrollOffset++;
         }
      }
   }

   private int countInInventory(ItemStack var1) {
      if (var1 != null && var1.func_77973_b() != null && this.field_146297_k.field_71439_g != null) {
         int var2 = 0;
         Item var3 = var1.func_77973_b();
         int var4 = var1.func_77960_j();
         ItemStack[] var5 = this.field_146297_k.field_71439_g.field_71071_by.field_70462_a;

         for (int var6 = 0; var6 < var5.length; var6++) {
            ItemStack var7 = var5[var6];
            if (var7 != null && var7.func_77973_b() == var3 && var7.func_77960_j() == var4) {
               var2 += var7.field_77994_a;
            }
         }

         return var2;
      } else {
         return 0;
      }
   }

   public void func_73863_a(int var1, int var2, float var3) {
      DarkPurpleStyle.drawOrnatePanel(this.panelX, this.panelY, this.panelW, this.panelH);
      this.func_73732_a(this.field_146289_q, "§lМатеріали схеми (за модами) та заміна блоків", this.panelX + this.panelW / 2, this.panelY + 12, -1906448);
      this.func_73732_a(
         this.field_146289_q,
         "§7Показано наявність в інвентарі, МЄ-мережі та можливість автокрафту AE2",
         this.panelX + this.panelW / 2,
         this.panelY + 26,
         -7035976
      );
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, -1726869732);
      Gui.func_73734_a(this.listX, this.listY, this.listX + this.listW, this.listY + 1, DarkPurpleStyle.BORDER_MUTED);
      Gui.func_73734_a(this.listX, this.listY + this.listH - 1, this.listX + this.listW, this.listY + this.listH, DarkPurpleStyle.BORDER_MUTED);
      if (this.rows.isEmpty()) {
         this.func_73732_a(this.field_146289_q, "Схема не завантажена або порожня", this.panelX + this.panelW / 2, this.listY + this.listH / 2 - 4, -7035976);
      } else {
         byte var4 = 64;
         byte var5 = 18;
         int var6 = this.listX + this.listW - var4 - 6;
         int var7 = var6 - var4 - 4;

         for (int var8 = 0; var8 < this.visibleRows; var8++) {
            int var9 = this.scrollOffset + var8;
            if (var9 >= this.rows.size()) {
               break;
            }

            GuiStyledMaterials.MaterialRow var10 = this.rows.get(var9);
            int var11 = this.listY + 4 + var8 * 26;
            if (var10.isHeader) {
               Gui.func_73734_a(this.listX + 2, var11 + 2, this.listX + this.listW - 2, var11 + 26 - 3, 2000035420);
               this.field_146289_q.func_78276_b("§d§l[" + var10.modId + "]", this.listX + 8, var11 + 8, DarkPurpleStyle.ACCENT_GLOW);
            } else {
               boolean var12 = var10.block != null
                  && SchematicEditorState.highlightBlockId == Block.func_149682_b(var10.block)
                  && SchematicEditorState.highlightMeta == var10.meta;
               if (var12) {
                  Gui.func_73734_a(this.listX + 2, var11, this.listX + this.listW - 2, var11 + 26 - 1, 1427683544);
               }

               if (var10.stack != null) {
                  RenderHelper.func_74520_c();

                  try {
                     ITEM_RENDERER.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), var10.stack, this.listX + 6, var11 + 3);
                  } catch (Throwable var27) {
                  }

                  RenderHelper.func_74518_a();
                  GL11.glDisable(2896);
               }

               this.field_146289_q.func_78276_b(var10.displayName, this.listX + 28, var11 + 2, -1906448);
               int var13 = this.countInInventory(var10.stack);
               ClientStatusCache.MaterialMEStatus var14 = ClientStatusCache.MATERIAL_STATUS.get(var10.statusKey);
               long var15 = var14 != null ? var14.inME : 0L;
               boolean var17 = var14 != null && var14.craftable;
               boolean var18 = var13 + var15 >= var10.count;
               String var19 = (var18 ? "§a" : (var17 ? "§e" : "§c"))
                  + "Потрібно: "
                  + var10.count
                  + " §7| Інв: §f"
                  + var13
                  + " §7| МЕ: §b"
                  + var15
                  + (var17 ? " §7| §aМожна скрафтити" : "");
               this.field_146289_q.func_78276_b(var19, this.listX + 28, var11 + 13, -7035976);
               int var20 = var11 + 3;
               boolean var21 = var1 >= var7 && var1 <= var7 + var4 && var2 >= var20 && var2 <= var20 + var5;
               int var22 = var21 ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG;
               int var23 = var21 ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED;
               Gui.func_73734_a(var7, var20, var7 + var4, var20 + var5, var22);
               Gui.func_73734_a(var7, var20, var7 + var4, var20 + 1, var23);
               Gui.func_73734_a(var7, var20 + var5 - 1, var7 + var4, var20 + var5, var23);
               Gui.func_73734_a(var7, var20, var7 + 1, var20 + var5, var23);
               Gui.func_73734_a(var7 + var4 - 1, var20, var7 + var4, var20 + var5, var23);
               this.func_73732_a(this.field_146289_q, "Замінити", var7 + var4 / 2, var20 + 5, -1906448);
               boolean var24 = var1 >= var6 && var1 <= var6 + var4 && var2 >= var20 && var2 <= var20 + var5;
               int var25 = var24 ? -865395409 : -1439034078;
               int var26 = var24 ? -43674 : -8771525;
               Gui.func_73734_a(var6, var20, var6 + var4, var20 + var5, var25);
               Gui.func_73734_a(var6, var20, var6 + var4, var20 + 1, var26);
               Gui.func_73734_a(var6, var20 + var5 - 1, var6 + var4, var20 + var5, var26);
               Gui.func_73734_a(var6, var20, var6 + 1, var20 + var5, var26);
               Gui.func_73734_a(var6 + var4 - 1, var20, var6 + var4, var20 + var5, var26);
               this.func_73732_a(this.field_146289_q, "Видалити", var6 + var4 / 2, var20 + 5, -19523);
            }
         }
      }

      this.field_146289_q.func_78276_b("Перейменувати / зберегти як (.schematic):", this.panelX + 16, this.panelY + this.panelH - 70, -7035976);
      this.tfSchematicName.func_146194_f();
      super.func_73863_a(var1, var2, var3);
   }

   public boolean func_73868_f() {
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

      MaterialRow(String var1) {
         this.isHeader = true;
         this.modId = var1;
         this.block = null;
         this.meta = 0;
         this.stack = null;
         this.displayName = var1;
         this.statusKey = "";
         this.count = 0;
      }

      MaterialRow(String var1, Block var2, int var3, ItemStack var4, String var5, String var6, int var7) {
         this.isHeader = false;
         this.modId = var1;
         this.block = var2;
         this.meta = var3;
         this.stack = var4;
         this.displayName = var5;
         this.statusKey = var6;
         this.count = var7;
      }
   }
}
