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

   public static List<CablePipeTierManager.Entry> scanActive(boolean flag) {
      LinkedHashMap map = new LinkedHashMap();
      if (flag && SchematicEditorState.editorMode) {
         SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
         if (sceneItem != null) {
            for (SchematicEditorState.BlockCell blockCell : sceneItem.blocks.values()) {
               Block block2 = Block.getBlockById(blockCell.blockId);
               if (block2 != null && block2 != Blocks.air) {
                  int extractGtMid2 = extractGtMid(blockCell.tileNbt);
                  inspectBlock(map, block2, blockCell.meta, extractGtMid2);
               }
            }

            return new ArrayList<>(map.values());
         }
      }

      SchematicWorld schematicWorld = ClientProxy.schematic;
      ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
      if (iSchematic == null) {
         return new ArrayList<>();
      } else {
         int width = iSchematic.getWidth();
         int height = iSchematic.getHeight();
         int length2 = iSchematic.getLength();

         for (int index = 0; index < height; index++) {
            for (int index2 = 0; index2 < width; index2++) {
               for (int index3 = 0; index3 < length2; index3++) {
                  Block block3 = iSchematic.getBlock(index2, index, index3);
                  if (block3 != null && block3 != Blocks.air) {
                     int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                     TileEntity tileEntity = iSchematic.getTileEntity(index2, index, index3);
                     int value = -1;
                     if (tileEntity != null) {
                        NBTTagCompound nbtTagCompound = new NBTTagCompound();

                        try {
                           tileEntity.writeToNBT(nbtTagCompound);
                           value = extractGtMid(nbtTagCompound);
                        } catch (Throwable throwable) {
                        }
                     }

                     inspectBlock(map, block3, blockMetadata, value);
                  }
               }
            }
         }

         return new ArrayList<>(map.values());
      }
   }

   private static int extractGtMid(NBTTagCompound nbtTagCompound) {
      if (nbtTagCompound == null) {
         return -1;
      } else {
         return nbtTagCompound.hasKey("mID") ? nbtTagCompound.getShort("mID") & 65535 : -1;
      }
   }

   private static void inspectBlock(Map<String, CablePipeTierManager.Entry> map, Block block2, int value, int value2) {
      int idFromBlock = Block.getIdFromBlock(block2);
      String text = "";

      try {
         UniqueIdentifier uniqueIdentifier = GameRegistry.findUniqueIdentifierFor(block2);
         if (uniqueIdentifier != null) {
            text = (uniqueIdentifier.modId + ":" + uniqueIdentifier.name).toLowerCase(java.util.Locale.ROOT);
         }
      } catch (Throwable throwable) {
      }

      if (value2 >= 0) {
         for (int index = 0; index < WIRE_BASE_IDS.length; index++) {
            if (value2 >= WIRE_BASE_IDS[index] && value2 < WIRE_BASE_IDS[index] + 6) {
               int value3 = value2 - WIRE_BASE_IDS[index];
               String text2 = "gt:" + value2;
               CablePipeTierManager.Entry entry = (CablePipeTierManager.Entry)map.get(text2);
               if (entry != null) {
                  entry.count++;
                  return;
               }

               String text3 = CABLE_TIER_LABELS[index] + " Wire " + THICK_LABELS[value3];
               map.put(
                  text2,
                  new CablePipeTierManager.Entry(text2, CablePipeTierManager.Kind.WIRE, text3, TIER_SHORT[index], value2, idFromBlock, value, value3, index, false, 1)
               );
               return;
            }

            if (value2 >= CABLE_BASE_IDS[index] && value2 < CABLE_BASE_IDS[index] + 6) {
               int value4 = value2 - CABLE_BASE_IDS[index];
               String text4 = "gt:" + value2;
               CablePipeTierManager.Entry entry2 = (CablePipeTierManager.Entry)map.get(text4);
               if (entry2 != null) {
                  entry2.count++;
                  return;
               }

               String text5 = CABLE_TIER_LABELS[index] + " Cable " + THICK_LABELS[value4];
               map.put(
                  text4, new CablePipeTierManager.Entry(text4, CablePipeTierManager.Kind.CABLE, text5, TIER_SHORT[index], value2, idFromBlock, value, value4, index, true, 1)
               );
               return;
            }
         }

         for (int index2 = 0; index2 < FLUID_BASE_IDS.length; index2++) {
            if (value2 >= FLUID_BASE_IDS[index2] && value2 < FLUID_BASE_IDS[index2] + 8) {
               int value5 = value2 - FLUID_BASE_IDS[index2];
               String text6 = "gt:" + value2;
               CablePipeTierManager.Entry entry3 = (CablePipeTierManager.Entry)map.get(text6);
               if (entry3 != null) {
                  entry3.count++;
                  return;
               }

               String text7 = FLUID_TIER_LABELS[index2] + " Fluid Pipe (#" + value5 + ")";
               map.put(
                  text6,
                  new CablePipeTierManager.Entry(
                     text6, CablePipeTierManager.Kind.FLUID_PIPE, text7, FLUID_TIER_LABELS[index2], value2, idFromBlock, value, value5, index2, false, 1
                  )
               );
               return;
            }
         }

         for (int index3 = 0; index3 < ITEM_BASE_IDS.length; index3++) {
            if (value2 >= ITEM_BASE_IDS[index3] && value2 < ITEM_BASE_IDS[index3] + 8) {
               int value6 = value2 - ITEM_BASE_IDS[index3];
               String text8 = "gt:" + value2;
               CablePipeTierManager.Entry entry4 = (CablePipeTierManager.Entry)map.get(text8);
               if (entry4 != null) {
                  entry4.count++;
                  return;
               }

               String text9 = ITEM_TIER_LABELS[index3] + " Item Pipe (#" + value6 + ")";
               map.put(
                  text8,
                  new CablePipeTierManager.Entry(
                     text8, CablePipeTierManager.Kind.ITEM_PIPE, text9, ITEM_TIER_LABELS[index3], value2, idFromBlock, value, value6, index3, false, 1
                  )
               );
               return;
            }
         }
      }

      String text10 = value2 >= 0 ? resolveGtDisplayName(block2, value2, value) : resolveDisplayName(block2, value);
      String text11 = value2 >= 0 ? "gt:" + value2 : "blk:" + idFromBlock + ":" + value + ":-1";
      String text12 = (text10 + " " + text).toLowerCase(java.util.Locale.ROOT);
      boolean contains2 = TRACKED_CUSTOM_KEYS.contains(text11);
      if (contains2
         || text12.contains("cable")
         || text12.contains("wire")
         || text12.contains("pipe")
         || text12.contains("conduit")
         || text12.contains("кабел")
         || text12.contains("труб")
         || text12.contains("провід")
         || text12.contains("провод")) {
         CablePipeTierManager.Kind kind2 = CablePipeTierManager.Kind.OTHER_PIPE;
         if (text12.contains("fluid") || text12.contains("рідин") || text12.contains("жидк")) {
            kind2 = CablePipeTierManager.Kind.FLUID_PIPE;
         } else if (text12.contains("item") || text12.contains("предмет")) {
            kind2 = CablePipeTierManager.Kind.ITEM_PIPE;
         } else if (text12.contains("wire") || text12.contains("провід") || text12.contains("провод")) {
            kind2 = CablePipeTierManager.Kind.WIRE;
         } else if (text12.contains("cable") || text12.contains("кабел")) {
            kind2 = CablePipeTierManager.Kind.CABLE;
         }

         CablePipeTierManager.Entry entry5 = (CablePipeTierManager.Entry)map.get(text11);
         if (entry5 != null) {
            entry5.count++;
            return;
         }

         map.put(
            text11,
            new CablePipeTierManager.Entry(
               text11, kind2, text10, value2 >= 0 ? "mID " + value2 : "—", value2, idFromBlock, value, 0, -1, kind2 == CablePipeTierManager.Kind.CABLE, 1
            )
         );
      }
   }

   private static String resolveGtDisplayName(Block block2, int value, int value2) {
      try {
         Item item2 = Item.getItemFromBlock(block2);
         if (item2 != null) {
            String text = new ItemStack(item2, 1, value).getDisplayName();
            if (text != null && !text.isEmpty() && !text.startsWith("tile.null")) {
               return text;
            }
         }
      } catch (Throwable throwable) {
      }

      return resolveDisplayName(block2, value2);
   }

   private static String resolveDisplayName(Block block2, int value) {
      try {
         Item item2 = Item.getItemFromBlock(block2);
         return item2 != null ? new ItemStack(item2, 1, block2.damageDropped(value)).getDisplayName() : block2.getLocalizedName();
      } catch (Throwable throwable) {
         return block2.getUnlocalizedName();
      }
   }

   private static int computeNewMid(int value, int value2, boolean flag, boolean flag2) {
      if (flag) {
         for (int index = 0; index < WIRE_BASE_IDS.length; index++) {
            if (value >= WIRE_BASE_IDS[index] && value < WIRE_BASE_IDS[index] + 6) {
               int value3 = value - WIRE_BASE_IDS[index];
               int max2 = Math.max(0, Math.min(5, value3 + value2));
               return WIRE_BASE_IDS[index] + max2;
            }

            if (value >= CABLE_BASE_IDS[index] && value < CABLE_BASE_IDS[index] + 6) {
               int value4 = value - CABLE_BASE_IDS[index];
               int max3 = Math.max(0, Math.min(5, value4 + value2));
               return CABLE_BASE_IDS[index] + max3;
            }
         }
      }

      if (flag2) {
         for (int index2 = 0; index2 < FLUID_BASE_IDS.length; index2++) {
            if (value >= FLUID_BASE_IDS[index2] && value < FLUID_BASE_IDS[index2] + 8) {
               int max4 = Math.max(0, Math.min(FLUID_BASE_IDS.length - 1, index2 + value2));
               if (max4 == index2) {
                  return value;
               }

               return FLUID_BASE_IDS[max4] + (value - FLUID_BASE_IDS[index2]);
            }
         }

         for (int index3 = 0; index3 < ITEM_BASE_IDS.length; index3++) {
            if (value >= ITEM_BASE_IDS[index3] && value < ITEM_BASE_IDS[index3] + 8) {
               int max5 = Math.max(0, Math.min(ITEM_BASE_IDS.length - 1, index3 + value2));
               if (max5 == index3) {
                  return value;
               }

               return ITEM_BASE_IDS[max5] + (value - ITEM_BASE_IDS[index3]);
            }
         }
      }

      return value;
   }

   public static int applyTierShift(boolean flag, String text, int value, boolean flag2, boolean flag3) {
      if (value == 0) {
         return 0;
      } else {
         int value2 = 0;
         if (flag && SchematicEditorState.editorMode) {
            SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
            if (sceneItem == null) {
               return 0;
            } else {
               SchematicEditorState.pushUndo();

               for (SchematicEditorState.BlockCell blockCell : sceneItem.blocks.values()) {
                  int extractGtMid2 = extractGtMid(blockCell.tileNbt);
                  if (extractGtMid2 >= 0 && (text == null || text.equals("gt:" + extractGtMid2))) {
                     int computeNewMid2 = computeNewMid(extractGtMid2, value, flag2, flag3);
                     if (computeNewMid2 != extractGtMid2 && blockCell.tileNbt != null) {
                        blockCell.tileNbt.setShort("mID", (short)computeNewMid2);
                        value2++;
                     }
                  }
               }

               return value2;
            }
         } else {
            SchematicWorld schematicWorld = ClientProxy.schematic;
            ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
            if (schematicWorld != null && iSchematic != null) {
               int width = iSchematic.getWidth();
               int height = iSchematic.getHeight();
               int length2 = iSchematic.getLength();

               for (int index = 0; index < height; index++) {
                  for (int index2 = 0; index2 < width; index2++) {
                     for (int index3 = 0; index3 < length2; index3++) {
                        TileEntity tileEntity = iSchematic.getTileEntity(index2, index, index3);
                        if (tileEntity != null) {
                           NBTTagCompound nbtTagCompound = new NBTTagCompound();

                           try {
                              tileEntity.writeToNBT(nbtTagCompound);
                              int extractGtMid3 = extractGtMid(nbtTagCompound);
                              if (extractGtMid3 >= 0 && (text == null || text.equals("gt:" + extractGtMid3))) {
                                 int computeNewMid3 = computeNewMid(extractGtMid3, value, flag2, flag3);
                                 if (computeNewMid3 != extractGtMid3) {
                                    nbtTagCompound.setShort("mID", (short)computeNewMid3);
                                    tileEntity.readFromNBT(nbtTagCompound);
                                    value2++;
                                 }
                              }
                           } catch (Throwable throwable) {
                           }
                        }
                     }
                  }
               }

               if (value2 > 0) {
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return value2;
            } else {
               return 0;
            }
         }
      }
   }

   public static int replaceEntryWithPicked(boolean flag, CablePipeTierManager.Entry entry, GuiRegistryBlockPicker.PickResult pickResult) {
      if (entry != null && pickResult != null && pickResult.block != null) {
         int value = 0;
         int idFromBlock = Block.getIdFromBlock(pickResult.block);
         String text = pickResult.gtMid >= 0 ? "gt:" + pickResult.gtMid : "blk:" + idFromBlock + ":" + pickResult.meta + ":-1";
         TRACKED_CUSTOM_KEYS.add(text);
         if (flag && SchematicEditorState.editorMode) {
            SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
            if (sceneItem == null) {
               return 0;
            } else {
               SchematicEditorState.pushUndo();

               for (Map.Entry entry2 : sceneItem.blocks.entrySet()) {
                  SchematicEditorState.BlockCell blockCell = (SchematicEditorState.BlockCell)entry2.getValue();
                  int extractGtMid2 = extractGtMid(blockCell.tileNbt);
                  boolean flag2 = entry.gtMetaId >= 0 ? extractGtMid2 == entry.gtMetaId : blockCell.blockId == entry.blockId && blockCell.meta == entry.blockMeta;
                  if (flag2) {
                     NBTTagCompound nbtTagCompound = blockCell.tileNbt != null ? (NBTTagCompound)blockCell.tileNbt.copy() : null;
                     if (pickResult.gtMid >= 0) {
                        if (nbtTagCompound == null) {
                           nbtTagCompound = new NBTTagCompound();
                           nbtTagCompound.setString("id", "BaseMetaTileEntity");
                        }

                        nbtTagCompound.setShort("mID", (short)pickResult.gtMid);
                     }

                     entry2.setValue(new SchematicEditorState.BlockCell(idFromBlock, pickResult.meta, nbtTagCompound));
                     value++;
                  }
               }

               if (value > 0) {
                  SchematicEditorState.syncToActiveHologram();
               }

               return value;
            }
         } else {
            SchematicWorld schematicWorld = ClientProxy.schematic;
            ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
            if (schematicWorld != null && iSchematic != null) {
               int width = iSchematic.getWidth();
               int height = iSchematic.getHeight();
               int length2 = iSchematic.getLength();

               for (int index = 0; index < height; index++) {
                  for (int index2 = 0; index2 < width; index2++) {
                     for (int index3 = 0; index3 < length2; index3++) {
                        Block block2 = iSchematic.getBlock(index2, index, index3);
                        if (block2 != null && block2 != Blocks.air) {
                           int idFromBlock2 = Block.getIdFromBlock(block2);
                           int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                           TileEntity tileEntity = iSchematic.getTileEntity(index2, index, index3);
                           int value2 = -1;
                           NBTTagCompound nbtTagCompound2 = null;
                           if (tileEntity != null) {
                              nbtTagCompound2 = new NBTTagCompound();

                              try {
                                 tileEntity.writeToNBT(nbtTagCompound2);
                                 value2 = extractGtMid(nbtTagCompound2);
                              } catch (Throwable throwable) {
                              }
                           }

                           boolean flag3 = entry.gtMetaId >= 0 ? value2 == entry.gtMetaId : idFromBlock2 == entry.blockId && blockMetadata == entry.blockMeta;
                           if (flag3) {
                              iSchematic.setBlock(index2, index, index3, pickResult.block, pickResult.meta);
                              if (pickResult.gtMid >= 0) {
                                 if (nbtTagCompound2 == null) {
                                    nbtTagCompound2 = new NBTTagCompound();
                                    nbtTagCompound2.setString("id", "BaseMetaTileEntity");
                                 }

                                 nbtTagCompound2.setShort("mID", (short)pickResult.gtMid);
                                 if (iSchematic instanceof Schematic) {
                                    GtBlocks.attachTileEntity((Schematic)iSchematic, index2, index, index3, pickResult.block, pickResult.meta, nbtTagCompound2);
                                 }
                              }

                              value++;
                           }
                        }
                     }
                  }
               }

               if (value > 0) {
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return value;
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
         String text, CablePipeTierManager.Kind kind2, String text2, String text3, int value, int value2, int value3, int value4, int value5, boolean flag, int value6
      ) {
         this.key = text;
         this.kind = kind2;
         this.displayName = text2;
         this.tierName = text3;
         this.gtMetaId = value;
         this.blockId = value2;
         this.blockMeta = value3;
         this.thicknessIdx = value4;
         this.tierIdx = value5;
         this.insulated = flag;
         this.count = value6;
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
