package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

@SideOnly(Side.CLIENT)
public class CablePipeTierManager {
   private static final String[] CABLE_TIER_LABELS = new String[]{
      "ULV (Red Alloy)",
      "LV (Tin)",
      "MV (Copper)",
      "HV (Gold)",
      "EV (Aluminium)",
      "IV (Platinum)",
      "LuV (Vanadium-Gallium)",
      "ZPM (Naquadah)",
      "UV (Naquadah Alloy)",
      "UHV (Draconium)"
   };
   private static final int[] WIRE_BASE_IDS = new int[]{2000, 1200, 1360, 1420, 1480, 1520, 1580, 1620, 1640, 1680};
   private static final int[] CABLE_BASE_IDS = new int[]{2006, 1206, 1366, 1426, 1486, 1526, 1586, 1626, 1646, 1686};
   private static final String[] THICK_LABELS = new String[]{"1x", "2x", "4x", "8x", "12x", "16x"};
   private static final Set<String> TRACKED_CUSTOM_KEYS = new HashSet<>();
   private static final String[] FLUID_TIER_LABELS = new String[]{"Wooden", "Bronze", "Steel", "Stainless Steel", "Titanium", "Tungstensteel", "Neutronium"};
   private static final int[] FLUID_BASE_IDS = new int[]{5110, 5120, 5130, 5140, 5150, 5160, 5170};
   private static final String[] ITEM_TIER_LABELS = new String[]{"Brass", "Electrum", "Platinum", "Osmium", "Quantium"};
   private static final int[] ITEM_BASE_IDS = new int[]{5600, 5610, 5620, 5630, 5640};
   private static final String[] TIER_SHORT = new String[]{"ULV", "LV", "MV", "HV", "EV", "IV", "LuV", "ZPM", "UV", "UHV"};

   public static List<CablePipeTierManager.Entry> scanActive(boolean var0) {
      LinkedHashMap var1 = new LinkedHashMap();
      if (var0 && SchematicEditorState.editorMode) {
         SchematicEditorState.SceneItem var2 = SchematicEditorState.getSelected();
         if (var2 != null) {
            for (SchematicEditorState.BlockCell var19 : var2.blocks.values()) {
               Block var20 = Block.func_149729_e(var19.blockId);
               if (var20 != null && var20 != Blocks.field_150350_a) {
                  int var21 = extractGtMid(var19.tileNbt);
                  inspectBlock(var1, var20, var19.meta, var21);
               }
            }

            return new ArrayList<>(var1.values());
         }
      }

      SchematicWorld var17 = ClientProxy.schematic;
      ISchematic var3 = SchematicaHelper.getUnderlyingSchematic(var17);
      if (var3 == null) {
         return new ArrayList<>();
      } else {
         int var4 = var3.getWidth();
         int var5 = var3.getHeight();
         int var6 = var3.getLength();

         for (int var7 = 0; var7 < var5; var7++) {
            for (int var8 = 0; var8 < var4; var8++) {
               for (int var9 = 0; var9 < var6; var9++) {
                  Block var10 = var3.getBlock(var8, var7, var9);
                  if (var10 != null && var10 != Blocks.field_150350_a) {
                     int var11 = var3.getBlockMetadata(var8, var7, var9);
                     TileEntity var12 = var3.getTileEntity(var8, var7, var9);
                     int var13 = -1;
                     if (var12 != null) {
                        NBTTagCompound var14 = new NBTTagCompound();

                        try {
                           var12.func_145841_b(var14);
                           var13 = extractGtMid(var14);
                        } catch (Throwable var16) {
                        }
                     }

                     inspectBlock(var1, var10, var11, var13);
                  }
               }
            }
         }

         return new ArrayList<>(var1.values());
      }
   }

   private static int extractGtMid(NBTTagCompound var0) {
      if (var0 == null) {
         return -1;
      } else {
         return var0.func_74764_b("mID") ? var0.func_74765_d("mID") & 65535 : -1;
      }
   }

   private static void inspectBlock(Map<String, CablePipeTierManager.Entry> var0, Block var1, int var2, int var3) {
      int var4 = Block.func_149682_b(var1);
      String var5 = "";

      try {
         UniqueIdentifier var6 = GameRegistry.findUniqueIdentifierFor(var1);
         if (var6 != null) {
            var5 = (var6.modId + ":" + var6.name).toLowerCase();
         }
      } catch (Throwable var12) {
      }

      if (var3 >= 0) {
         for (int var13 = 0; var13 < WIRE_BASE_IDS.length; var13++) {
            if (var3 >= WIRE_BASE_IDS[var13] && var3 < WIRE_BASE_IDS[var13] + 6) {
               int var17 = var3 - WIRE_BASE_IDS[var13];
               String var21 = "gt:" + var3;
               CablePipeTierManager.Entry var25 = (CablePipeTierManager.Entry)var0.get(var21);
               if (var25 != null) {
                  var25.count++;
                  return;
               }

               String var29 = CABLE_TIER_LABELS[var13] + " Wire " + THICK_LABELS[var17];
               var0.put(
                  var21,
                  new CablePipeTierManager.Entry(var21, CablePipeTierManager.Kind.WIRE, var29, TIER_SHORT[var13], var3, var4, var2, var17, var13, false, 1)
               );
               return;
            }

            if (var3 >= CABLE_BASE_IDS[var13] && var3 < CABLE_BASE_IDS[var13] + 6) {
               int var7 = var3 - CABLE_BASE_IDS[var13];
               String var8 = "gt:" + var3;
               CablePipeTierManager.Entry var9 = (CablePipeTierManager.Entry)var0.get(var8);
               if (var9 != null) {
                  var9.count++;
                  return;
               }

               String var10 = CABLE_TIER_LABELS[var13] + " Cable " + THICK_LABELS[var7];
               var0.put(
                  var8, new CablePipeTierManager.Entry(var8, CablePipeTierManager.Kind.CABLE, var10, TIER_SHORT[var13], var3, var4, var2, var7, var13, true, 1)
               );
               return;
            }
         }

         for (int var14 = 0; var14 < FLUID_BASE_IDS.length; var14++) {
            if (var3 >= FLUID_BASE_IDS[var14] && var3 < FLUID_BASE_IDS[var14] + 8) {
               int var18 = var3 - FLUID_BASE_IDS[var14];
               String var22 = "gt:" + var3;
               CablePipeTierManager.Entry var26 = (CablePipeTierManager.Entry)var0.get(var22);
               if (var26 != null) {
                  var26.count++;
                  return;
               }

               String var30 = FLUID_TIER_LABELS[var14] + " Fluid Pipe (#" + var18 + ")";
               var0.put(
                  var22,
                  new CablePipeTierManager.Entry(
                     var22, CablePipeTierManager.Kind.FLUID_PIPE, var30, FLUID_TIER_LABELS[var14], var3, var4, var2, var18, var14, false, 1
                  )
               );
               return;
            }
         }

         for (int var15 = 0; var15 < ITEM_BASE_IDS.length; var15++) {
            if (var3 >= ITEM_BASE_IDS[var15] && var3 < ITEM_BASE_IDS[var15] + 8) {
               int var19 = var3 - ITEM_BASE_IDS[var15];
               String var23 = "gt:" + var3;
               CablePipeTierManager.Entry var27 = (CablePipeTierManager.Entry)var0.get(var23);
               if (var27 != null) {
                  var27.count++;
                  return;
               }

               String var31 = ITEM_TIER_LABELS[var15] + " Item Pipe (#" + var19 + ")";
               var0.put(
                  var23,
                  new CablePipeTierManager.Entry(
                     var23, CablePipeTierManager.Kind.ITEM_PIPE, var31, ITEM_TIER_LABELS[var15], var3, var4, var2, var19, var15, false, 1
                  )
               );
               return;
            }
         }
      }

      String var16 = var3 >= 0 ? resolveGtDisplayName(var1, var3, var2) : resolveDisplayName(var1, var2);
      String var20 = var3 >= 0 ? "gt:" + var3 : "blk:" + var4 + ":" + var2 + ":-1";
      String var24 = (var16 + " " + var5).toLowerCase();
      boolean var28 = TRACKED_CUSTOM_KEYS.contains(var20);
      if (var28
         || var24.contains("cable")
         || var24.contains("wire")
         || var24.contains("pipe")
         || var24.contains("conduit")
         || var24.contains("кабел")
         || var24.contains("труб")
         || var24.contains("провід")
         || var24.contains("провод")) {
         CablePipeTierManager.Kind var32 = CablePipeTierManager.Kind.OTHER_PIPE;
         if (var24.contains("fluid") || var24.contains("рідин") || var24.contains("жидк")) {
            var32 = CablePipeTierManager.Kind.FLUID_PIPE;
         } else if (var24.contains("item") || var24.contains("предмет")) {
            var32 = CablePipeTierManager.Kind.ITEM_PIPE;
         } else if (var24.contains("wire") || var24.contains("провід") || var24.contains("провод")) {
            var32 = CablePipeTierManager.Kind.WIRE;
         } else if (var24.contains("cable") || var24.contains("кабел")) {
            var32 = CablePipeTierManager.Kind.CABLE;
         }

         CablePipeTierManager.Entry var11 = (CablePipeTierManager.Entry)var0.get(var20);
         if (var11 != null) {
            var11.count++;
            return;
         }

         var0.put(
            var20,
            new CablePipeTierManager.Entry(
               var20, var32, var16, var3 >= 0 ? "mID " + var3 : "—", var3, var4, var2, 0, -1, var32 == CablePipeTierManager.Kind.CABLE, 1
            )
         );
      }
   }

   private static String resolveGtDisplayName(Block var0, int var1, int var2) {
      try {
         Item var3 = Item.func_150898_a(var0);
         if (var3 != null) {
            String var4 = new ItemStack(var3, 1, var1).func_82833_r();
            if (var4 != null && !var4.isEmpty() && !var4.startsWith("tile.null")) {
               return var4;
            }
         }
      } catch (Throwable var5) {
      }

      return resolveDisplayName(var0, var2);
   }

   private static String resolveDisplayName(Block var0, int var1) {
      try {
         Item var2 = Item.func_150898_a(var0);
         return var2 != null ? new ItemStack(var2, 1, var0.func_149692_a(var1)).func_82833_r() : var0.func_149732_F();
      } catch (Throwable var3) {
         return var0.func_149739_a();
      }
   }

   private static int computeNewMid(int var0, int var1, boolean var2, boolean var3) {
      if (var2) {
         for (int var4 = 0; var4 < WIRE_BASE_IDS.length; var4++) {
            if (var0 >= WIRE_BASE_IDS[var4] && var0 < WIRE_BASE_IDS[var4] + 6) {
               int var9 = var0 - WIRE_BASE_IDS[var4];
               int var12 = Math.max(0, Math.min(5, var9 + var1));
               return WIRE_BASE_IDS[var4] + var12;
            }

            if (var0 >= CABLE_BASE_IDS[var4] && var0 < CABLE_BASE_IDS[var4] + 6) {
               int var5 = var0 - CABLE_BASE_IDS[var4];
               int var6 = Math.max(0, Math.min(5, var5 + var1));
               return CABLE_BASE_IDS[var4] + var6;
            }
         }
      }

      if (var3) {
         for (int var7 = 0; var7 < FLUID_BASE_IDS.length; var7++) {
            if (var0 >= FLUID_BASE_IDS[var7] && var0 < FLUID_BASE_IDS[var7] + 8) {
               int var10 = Math.max(0, Math.min(FLUID_BASE_IDS.length - 1, var7 + var1));
               if (var10 == var7) {
                  return var0;
               }

               return FLUID_BASE_IDS[var10] + (var0 - FLUID_BASE_IDS[var7]);
            }
         }

         for (int var8 = 0; var8 < ITEM_BASE_IDS.length; var8++) {
            if (var0 >= ITEM_BASE_IDS[var8] && var0 < ITEM_BASE_IDS[var8] + 8) {
               int var11 = Math.max(0, Math.min(ITEM_BASE_IDS.length - 1, var8 + var1));
               if (var11 == var8) {
                  return var0;
               }

               return ITEM_BASE_IDS[var11] + (var0 - ITEM_BASE_IDS[var8]);
            }
         }
      }

      return var0;
   }

   public static int applyTierShift(boolean var0, String var1, int var2, boolean var3, boolean var4) {
      if (var2 == 0) {
         return 0;
      } else {
         int var5 = 0;
         if (var0 && SchematicEditorState.editorMode) {
            SchematicEditorState.SceneItem var19 = SchematicEditorState.getSelected();
            if (var19 == null) {
               return 0;
            } else {
               SchematicEditorState.pushUndo();

               for (SchematicEditorState.BlockCell var21 : var19.blocks.values()) {
                  int var22 = extractGtMid(var21.tileNbt);
                  if (var22 >= 0 && (var1 == null || var1.equals("gt:" + var22))) {
                     int var23 = computeNewMid(var22, var2, var3, var4);
                     if (var23 != var22 && var21.tileNbt != null) {
                        var21.tileNbt.func_74777_a("mID", (short)var23);
                        var5++;
                     }
                  }
               }

               return var5;
            }
         } else {
            SchematicWorld var6 = ClientProxy.schematic;
            ISchematic var7 = SchematicaHelper.getUnderlyingSchematic(var6);
            if (var6 != null && var7 != null) {
               int var8 = var7.getWidth();
               int var9 = var7.getHeight();
               int var10 = var7.getLength();

               for (int var11 = 0; var11 < var9; var11++) {
                  for (int var12 = 0; var12 < var8; var12++) {
                     for (int var13 = 0; var13 < var10; var13++) {
                        TileEntity var14 = var7.getTileEntity(var12, var11, var13);
                        if (var14 != null) {
                           NBTTagCompound var15 = new NBTTagCompound();

                           try {
                              var14.func_145841_b(var15);
                              int var16 = extractGtMid(var15);
                              if (var16 >= 0 && (var1 == null || var1.equals("gt:" + var16))) {
                                 int var17 = computeNewMid(var16, var2, var3, var4);
                                 if (var17 != var16) {
                                    var15.func_74777_a("mID", (short)var17);
                                    var14.func_145839_a(var15);
                                    var5++;
                                 }
                              }
                           } catch (Throwable var18) {
                           }
                        }
                     }
                  }
               }

               if (var5 > 0) {
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var6);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return var5;
            } else {
               return 0;
            }
         }
      }
   }

   public static int replaceEntryWithPicked(boolean var0, CablePipeTierManager.Entry var1, GuiRegistryBlockPicker.PickResult var2) {
      if (var1 != null && var2 != null && var2.block != null) {
         int var3 = 0;
         int var4 = Block.func_149682_b(var2.block);
         String var5 = var2.gtMid >= 0 ? "gt:" + var2.gtMid : "blk:" + var4 + ":" + var2.meta + ":-1";
         TRACKED_CUSTOM_KEYS.add(var5);
         if (var0 && SchematicEditorState.editorMode) {
            SchematicEditorState.SceneItem var22 = SchematicEditorState.getSelected();
            if (var22 == null) {
               return 0;
            } else {
               SchematicEditorState.pushUndo();

               for (Map.Entry var24 : var22.blocks.entrySet()) {
                  SchematicEditorState.BlockCell var25 = (SchematicEditorState.BlockCell)var24.getValue();
                  int var26 = extractGtMid(var25.tileNbt);
                  boolean var27 = var1.gtMetaId >= 0 ? var26 == var1.gtMetaId : var25.blockId == var1.blockId && var25.meta == var1.blockMeta;
                  if (var27) {
                     NBTTagCompound var28 = var25.tileNbt != null ? (NBTTagCompound)var25.tileNbt.func_74737_b() : null;
                     if (var2.gtMid >= 0) {
                        if (var28 == null) {
                           var28 = new NBTTagCompound();
                           var28.func_74778_a("id", "BaseMetaTileEntity");
                        }

                        var28.func_74777_a("mID", (short)var2.gtMid);
                     }

                     var24.setValue(new SchematicEditorState.BlockCell(var4, var2.meta, var28));
                     var3++;
                  }
               }

               if (var3 > 0) {
                  SchematicEditorState.syncToActiveHologram();
               }

               return var3;
            }
         } else {
            SchematicWorld var6 = ClientProxy.schematic;
            ISchematic var7 = SchematicaHelper.getUnderlyingSchematic(var6);
            if (var6 != null && var7 != null) {
               int var8 = var7.getWidth();
               int var9 = var7.getHeight();
               int var10 = var7.getLength();

               for (int var11 = 0; var11 < var9; var11++) {
                  for (int var12 = 0; var12 < var8; var12++) {
                     for (int var13 = 0; var13 < var10; var13++) {
                        Block var14 = var7.getBlock(var12, var11, var13);
                        if (var14 != null && var14 != Blocks.field_150350_a) {
                           int var15 = Block.func_149682_b(var14);
                           int var16 = var7.getBlockMetadata(var12, var11, var13);
                           TileEntity var17 = var7.getTileEntity(var12, var11, var13);
                           int var18 = -1;
                           NBTTagCompound var19 = null;
                           if (var17 != null) {
                              var19 = new NBTTagCompound();

                              try {
                                 var17.func_145841_b(var19);
                                 var18 = extractGtMid(var19);
                              } catch (Throwable var21) {
                              }
                           }

                           boolean var20 = var1.gtMetaId >= 0 ? var18 == var1.gtMetaId : var15 == var1.blockId && var16 == var1.blockMeta;
                           if (var20) {
                              var7.setBlock(var12, var11, var13, var2.block, var2.meta);
                              if (var2.gtMid >= 0) {
                                 if (var19 == null) {
                                    var19 = new NBTTagCompound();
                                    var19.func_74778_a("id", "BaseMetaTileEntity");
                                 }

                                 var19.func_74777_a("mID", (short)var2.gtMid);
                                 if (var7 instanceof Schematic) {
                                    GtnhPresets.attachTileEntity((Schematic)var7, var12, var11, var13, var2.block, var2.meta, var19);
                                 }
                              }

                              var3++;
                           }
                        }
                     }
                  }
               }

               if (var3 > 0) {
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var6);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return var3;
            } else {
               return 0;
            }
         }
      } else {
         return 0;
      }
   }

   public static class Entry {
      public final String key;
      public final CablePipeTierManager.Kind kind;
      public final String displayName;
      public final String tierName;
      public final int gtMetaId;
      public final int blockId;
      public final int blockMeta;
      public final int thicknessIdx;
      public final int tierIdx;
      public final boolean insulated;
      public int count;

      public Entry(
         String var1, CablePipeTierManager.Kind var2, String var3, String var4, int var5, int var6, int var7, int var8, int var9, boolean var10, int var11
      ) {
         this.key = var1;
         this.kind = var2;
         this.displayName = var3;
         this.tierName = var4;
         this.gtMetaId = var5;
         this.blockId = var6;
         this.blockMeta = var7;
         this.thicknessIdx = var8;
         this.tierIdx = var9;
         this.insulated = var10;
         this.count = var11;
      }

      public boolean isCableOrWire() {
         return this.kind == CablePipeTierManager.Kind.CABLE || this.kind == CablePipeTierManager.Kind.WIRE;
      }

      public boolean isPipe() {
         return this.kind == CablePipeTierManager.Kind.FLUID_PIPE || this.kind == CablePipeTierManager.Kind.ITEM_PIPE;
      }
   }

   public static enum Kind {
      CABLE("Кабель", -10036737),
      WIRE("Провід", -6429058),
      FLUID_PIPE("Рідинна труба", -11557889),
      ITEM_PIPE("Предметна труба", -18611),
      OTHER_PIPE("Труба/Кабель", -3238952);

      public final String label;
      public final int color;

      private Kind(String nullxx, int nullxxx) {
         this.label = nullxx;
         this.color = nullxxx;
      }
   }
}
