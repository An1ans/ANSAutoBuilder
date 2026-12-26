package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.compat.ModTileCompat;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.format.MultiFormatLoader;
import com.ans.autobuilder.format.MultiFormatSaver;
import com.ans.autobuilder.network.ClientStatusCache;
import com.github.lunatrius.core.util.vector.Vector3i;
import com.github.lunatrius.schematica.api.ISchematic;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import com.github.lunatrius.schematica.world.schematic.SchematicFormat;
import com.github.lunatrius.schematica.world.storage.Schematic;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

@SideOnly(Side.CLIENT)
public class SchematicEditorState {
   public static boolean editorMode = false;
   public static boolean arrayStepGizmo = false;
   public static boolean blockEditMode = false;
   public static boolean hasPendingBlockEdit = false;
   public static int editSceneIndex = -1;
   public static int editLX = 0;
   public static int editLY = 0;
   public static int editLZ = 0;
   public static int editWX = 0;
   public static int editWY = 0;
   public static int editWZ = 0;
   public static int editCurrentBlockId = 0;
   public static int editCurrentMeta = 0;
   public static int editGtMid = -1;
   public static NBTTagCompound editCurrentNbt = null;
   public static int editFacing = 2;
   public static String editDisplayName = "";
   public static final List<SchematicEditorState.SceneItem> sceneItems = new ArrayList<>();
   public static int selectedIndex = -1;
   public static int placeDir = 3;
   public static int placeGap = 1;
   public static final String[] PLACE_DIR_LABELS = new String[]{"Спереду", "Ззаду", "Зліва", "Справа", "Зверху", "Знизу"};
   public static SchematicEditorState.SceneItem clipboardItem = null;
   public static int selAX = 0;
   public static int selAY = 0;
   public static int selAZ = 0;
   public static int selBX = 0;
   public static int selBY = 0;
   public static int selBZ = 0;
   public static boolean hasEditorSelection = false;
   public static volatile int highlightBlockId = -1;
   public static volatile int highlightMeta = -1;
   public static volatile String highlightBlockName = "";
   private static final int MAX_HISTORY = 20;
   private static final Deque<List<SchematicEditorState.SceneItem>> undoStack = new ArrayDeque<>();
   private static final Deque<List<SchematicEditorState.SceneItem>> redoStack = new ArrayDeque<>();

   public static void clearHighlight() {
      highlightBlockId = -1;
      highlightMeta = -1;
      highlightBlockName = "";
   }

   public static void toggleHighlightMaterial(Block block2, int value, String text) {
      if (block2 != null) {
         int idFromBlock = Block.getIdFromBlock(block2);
         if (highlightBlockId == idFromBlock && highlightMeta == value) {
            clearHighlight();
         } else {
            highlightBlockId = idFromBlock;
            highlightMeta = value;
            highlightBlockName = text != null ? text : "";
         }
      }
   }

   public static void pushUndo() {
      undoStack.push(cloneScene());
      if (undoStack.size() > 20) {
         undoStack.removeLast();
      }

      redoStack.clear();
   }

   public static boolean canUndo() {
      return !undoStack.isEmpty();
   }

   public static boolean canRedo() {
      return !redoStack.isEmpty();
   }

   public static boolean undo() {
      if (undoStack.isEmpty()) {
         return false;
      } else {
         redoStack.push(cloneScene());
         restoreScene(undoStack.pop());
         return true;
      }
   }

   public static boolean redo() {
      if (redoStack.isEmpty()) {
         return false;
      } else {
         undoStack.push(cloneScene());
         restoreScene(redoStack.pop());
         return true;
      }
   }

   private static List<SchematicEditorState.SceneItem> cloneScene() {
      ArrayList arrayList = new ArrayList(sceneItems.size());

      for (int index = 0; index < sceneItems.size(); index++) {
         arrayList.add(sceneItems.get(index).copy(sceneItems.get(index).name));
      }

      return arrayList;
   }

   private static void restoreScene(List<SchematicEditorState.SceneItem> sceneItemList) {
      sceneItems.clear();
      sceneItems.addAll(sceneItemList);
      if (selectedIndex >= sceneItems.size()) {
         selectedIndex = sceneItems.size() - 1;
      }
   }

   public static SchematicEditorState.SceneItem getSelected() {
      return selectedIndex >= 0 && selectedIndex < sceneItems.size() ? sceneItems.get(selectedIndex) : null;
   }

   public static void ensureInitializedFromActiveSchematic() {
      if (sceneItems.isEmpty()) {
         SchematicWorld schematicWorld = ClientProxy.schematic;
         if (schematicWorld != null) {
            ISchematic iSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
            if (iSchematic != null) {
               SchematicEditorState.SceneItem sceneItem = fromISchematic(
                  schematicWorld.name != null ? schematicWorld.name : "Схема", iSchematic, schematicWorld.position.x, schematicWorld.position.y, schematicWorld.position.z
               );
               sceneItems.add(sceneItem);
               selectedIndex = 0;
               hasEditorSelection = false;
            }
         }
      }
   }

   public static SchematicEditorState.SceneItem fromISchematic(String text, ISchematic iSchematic, int value, int value2, int value3) {
      int width2 = iSchematic.getWidth();
      int height2 = iSchematic.getHeight();
      int length2 = iSchematic.getLength();
      SchematicEditorState.SceneItem sceneItem = new SchematicEditorState.SceneItem(text, value, value2, value3, width2, height2, length2);

      for (int index = 0; index < height2; index++) {
         for (int index2 = 0; index2 < width2; index2++) {
            for (int index3 = 0; index3 < length2; index3++) {
               Block block2 = iSchematic.getBlock(index2, index, index3);
               if (block2 != null && block2 != Blocks.air) {
                  int blockMetadata = iSchematic.getBlockMetadata(index2, index, index3);
                  TileEntity tileEntity = iSchematic.getTileEntity(index2, index, index3);
                  NBTTagCompound nbtTagCompound = tileEntity != null ? ModTileCompat.captureAndSanitizeTileNbt(tileEntity) : null;
                  sceneItem.setLocal(index2, index, index3, Block.getIdFromBlock(block2), blockMetadata, nbtTagCompound);
               }
            }
         }
      }

      return sceneItem;
   }

   public static int[] computePlacementCoords(SchematicEditorState.SceneItem sceneItem, int value, int value2, int value3, int value4, int value5, int value6) {
      if (sceneItem == null) {
         return new int[]{value4, value5, value6};
      } else {
         int max2 = Math.max(0, placeGap);
         switch (placeDir) {
            case 0:
               return new int[]{sceneItem.x, sceneItem.y, sceneItem.z - value3 - max2};
            case 1:
               return new int[]{sceneItem.x, sceneItem.y, sceneItem.z + sceneItem.length + max2};
            case 2:
               return new int[]{sceneItem.x - value - max2, sceneItem.y, sceneItem.z};
            case 3:
               return new int[]{sceneItem.x + sceneItem.width + max2, sceneItem.y, sceneItem.z};
            case 4:
               return new int[]{sceneItem.x, sceneItem.y + sceneItem.height + max2, sceneItem.z};
            case 5:
               return new int[]{sceneItem.x, sceneItem.y - value2 - max2, sceneItem.z};
            default:
               return new int[]{sceneItem.x + sceneItem.width + max2, sceneItem.y, sceneItem.z};
         }
      }
   }

   public static void addSchematicFile(File file) {
      if (file != null && file.exists()) {
         try {
            ISchematic iSchematic = null;
            if (file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".schematic")) {
               iSchematic = SchematicFormat.readFromFile(file);
            }

            if (iSchematic == null) {
               MultiFormatLoader.LoadResult loadResult = MultiFormatLoader.load(file);
               if (loadResult != null) {
                  iSchematic = loadResult.schematic;
               }
            }

            if (iSchematic != null) {
               pushUndo();
               SchematicEditorState.SceneItem sceneItem = getSelected();
               int[] at = com.ans.autobuilder.client.WorldPlacement.atPlayer(iSchematic.getWidth(), iSchematic.getLength());
               int[] intArray = computePlacementCoords(sceneItem, iSchematic.getWidth(), iSchematic.getHeight(), iSchematic.getLength(), at[0], at[1], at[2]);
               SchematicEditorState.SceneItem sceneItem2 = fromISchematic(file.getName(), iSchematic, intArray[0], intArray[1], intArray[2]);
               sceneItems.add(sceneItem2);
               selectedIndex = sceneItems.size() - 1;
               arrayStepGizmo = false;
               blockEditMode = false;
               ClientStatusCache.saveGizmoTarget = 0;
               ClientStatusCache.gizmoEnabled = true;
            }
         } catch (Throwable throwable) {
         }
      }
   }

   public static void copySelected() {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null) {
         clipboardItem = sceneItem.copy(sceneItem.name + "_copy");
      }
   }

   public static void pasteClipboard() {
      if (clipboardItem != null) {
         pushUndo();
         SchematicEditorState.SceneItem sceneItem = clipboardItem.copy(clipboardItem.name);
         sceneItem.x += 2;
         sceneItems.add(sceneItem);
         selectedIndex = sceneItems.size() - 1;
      }
   }

   public static void duplicateSelected() {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null) {
         pushUndo();
         String text = sceneItem.name.replaceAll("_dup(\\d*)$", "");
         SchematicEditorState.SceneItem sceneItem2 = sceneItem.copy(text + "_dup" + (sceneItems.size() + 1));
         sceneItem2.countX = 1;
         sceneItem2.countY = 1;
         sceneItem2.countZ = 1;
         sceneItem2.stepX = sceneItem2.width;
         sceneItem2.stepY = sceneItem2.height;
         sceneItem2.stepZ = sceneItem2.length;
         int[] intArray = computePlacementCoords(sceneItem, sceneItem2.width, sceneItem2.height, sceneItem2.length, sceneItem.x + sceneItem.width + 1, sceneItem.y, sceneItem.z);
         sceneItem2.x = intArray[0];
         sceneItem2.y = intArray[1];
         sceneItem2.z = intArray[2];
         sceneItems.add(sceneItem2);
         selectedIndex = sceneItems.size() - 1;
         arrayStepGizmo = false;
         blockEditMode = false;
         ClientStatusCache.saveGizmoTarget = 0;
         ClientStatusCache.gizmoEnabled = true;
      }
   }

   public static void deleteSelected() {
      if (selectedIndex >= 0 && selectedIndex < sceneItems.size()) {
         pushUndo();
         sceneItems.remove(selectedIndex);
         if (selectedIndex >= sceneItems.size()) {
            selectedIndex = sceneItems.size() - 1;
         }
      }
   }

   public static void trimAirSelected() {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && !sceneItem.blocks.isEmpty()) {
         pushUndo();
         int value = Integer.MAX_VALUE;
         int value2 = Integer.MAX_VALUE;
         int value3 = Integer.MAX_VALUE;
         int value4 = Integer.MIN_VALUE;
         int value5 = Integer.MIN_VALUE;
         int value6 = Integer.MIN_VALUE;

         for (int index = 0; index < sceneItem.height; index++) {
            for (int index2 = 0; index2 < sceneItem.width; index2++) {
               for (int index3 = 0; index3 < sceneItem.length; index3++) {
                  if (sceneItem.getLocal(index2, index, index3) != null) {
                     if (index2 < value) {
                        value = index2;
                     }

                     if (index2 > value4) {
                        value4 = index2;
                     }

                     if (index < value2) {
                        value2 = index;
                     }

                     if (index > value5) {
                        value5 = index;
                     }

                     if (index3 < value3) {
                        value3 = index3;
                     }

                     if (index3 > value6) {
                        value6 = index3;
                     }
                  }
               }
            }
         }

         if (value <= value4) {
            HashMap map = new HashMap();

            for (int index4 = value2; index4 <= value5; index4++) {
               for (int index5 = value; index5 <= value4; index5++) {
                  for (int index6 = value3; index6 <= value6; index6++) {
                     SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index5, index4, index6);
                     if (blockCell != null) {
                        map.put(SchematicEditorState.SceneItem.key(index5 - value, index4 - value2, index6 - value3), blockCell);
                     }
                  }
               }
            }

            sceneItem.x += value;
            sceneItem.y += value2;
            sceneItem.z += value3;
            sceneItem.width = value4 - value + 1;
            sceneItem.height = value5 - value2 + 1;
            sceneItem.length = value6 - value3 + 1;
            sceneItem.blocks.clear();
            sceneItem.blocks.putAll(map);
         }
      }
   }

   public static void mirrorSelected(int value) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null) {
         pushUndo();
         HashMap map = new HashMap();

         for (int index = 0; index < sceneItem.height; index++) {
            for (int index2 = 0; index2 < sceneItem.width; index2++) {
               for (int index3 = 0; index3 < sceneItem.length; index3++) {
                  SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index2, index, index3);
                  if (blockCell != null) {
                     int value2 = value == 0 ? sceneItem.width - 1 - index2 : index2;
                     int value3 = value == 1 ? sceneItem.height - 1 - index : index;
                     int value4 = value == 2 ? sceneItem.length - 1 - index3 : index3;
                     map.put(SchematicEditorState.SceneItem.key(value2, value3, value4), blockCell);
                  }
               }
            }
         }

         sceneItem.blocks.clear();
         sceneItem.blocks.putAll(map);
      }
   }

   public static void fillRegion(Block block2, int value) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && block2 != null) {
         pushUndo();
         int idFromBlock = Block.getIdFromBlock(block2);
         int[] intArray = getLocalBounds(sceneItem);

         for (int index = intArray[1]; index <= intArray[4]; index++) {
            for (int index2 = intArray[0]; index2 <= intArray[3]; index2++) {
               for (int index3 = intArray[2]; index3 <= intArray[5]; index3++) {
                  sceneItem.setLocal(index2, index, index3, idFromBlock, value, null);
               }
            }
         }
      }
   }

   public static void replaceRegion(Block block2, int value, Block block3, int value2) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && block3 != null) {
         pushUndo();
         int idFromBlock = block2 != null ? Block.getIdFromBlock(block2) : -1;
         int idFromBlock2 = Block.getIdFromBlock(block3);
         int[] intArray = getLocalBounds(sceneItem);

         for (int index = intArray[1]; index <= intArray[4]; index++) {
            for (int index2 = intArray[0]; index2 <= intArray[3]; index2++) {
               for (int index3 = intArray[2]; index3 <= intArray[5]; index3++) {
                  SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index2, index, index3);
                  if (blockCell != null && (idFromBlock < 0 || blockCell.blockId == idFromBlock && (value < 0 || blockCell.meta == value))) {
                     sceneItem.setLocal(index2, index, index3, idFromBlock2, value2, null);
                  }
               }
            }
         }
      }
   }

   public static void clearRegion() {
      fillRegion(Blocks.air, 0);
   }

   public static void wallsRegion(Block block2, int value) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && block2 != null) {
         pushUndo();
         int idFromBlock = Block.getIdFromBlock(block2);
         int[] intArray = getLocalBounds(sceneItem);

         for (int index = intArray[1]; index <= intArray[4]; index++) {
            for (int index2 = intArray[0]; index2 <= intArray[3]; index2++) {
               for (int index3 = intArray[2]; index3 <= intArray[5]; index3++) {
                  if (index2 == intArray[0] || index2 == intArray[3] || index3 == intArray[2] || index3 == intArray[5]) {
                     sceneItem.setLocal(index2, index, index3, idFromBlock, value, null);
                  }
               }
            }
         }
      }
   }

   public static int removeHiddenInterior() {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && !sceneItem.blocks.isEmpty()) {
         ArrayList arrayList = new ArrayList();
         int[][] intArray = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

         for (int index = 0; index < sceneItem.height; index++) {
            for (int index2 = 0; index2 < sceneItem.width; index2++) {
               for (int index3 = 0; index3 < sceneItem.length; index3++) {
                  SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index2, index, index3);
                  if (blockCell != null) {
                     boolean flag = true;
                     int value = 0;

                     while (value < 6) {
                        int value2 = index2 + intArray[value][0];
                        int value3 = index + intArray[value][1];
                        int value4 = index3 + intArray[value][2];
                        if (value2 >= 0 && value3 >= 0 && value4 >= 0 && value2 < sceneItem.width && value3 < sceneItem.height && value4 < sceneItem.length) {
                           SchematicEditorState.BlockCell blockCell2 = sceneItem.getLocal(value2, value3, value4);
                           if (blockCell2 == null) {
                              flag = false;
                              break;
                           }

                           Block block2 = Block.getBlockById(blockCell2.blockId);
                           if (block2 != null && block2.isOpaqueCube()) {
                              value++;
                              continue;
                           }

                           flag = false;
                           break;
                        }

                        flag = false;
                        break;
                     }

                     if (flag) {
                        arrayList.add(SchematicEditorState.SceneItem.key(index2, index, index3));
                     }
                  }
               }
            }
         }

         if (arrayList.isEmpty()) {
            return 0;
         } else {
            pushUndo();

            for (int index4 = 0; index4 < arrayList.size(); index4++) {
               sceneItem.blocks.remove(arrayList.get(index4));
            }

            return arrayList.size();
         }
      } else {
         return 0;
      }
   }

   public static void hollowRegion() {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null) {
         pushUndo();
         int[] intArray = getLocalBounds(sceneItem);

         for (int index = intArray[1] + 1; index < intArray[4]; index++) {
            for (int index2 = intArray[0] + 1; index2 < intArray[3]; index2++) {
               for (int index3 = intArray[2] + 1; index3 < intArray[5]; index3++) {
                  sceneItem.setLocal(index2, index, index3, 0, 0, null);
               }
            }
         }
      }
   }

   private static int[] getLocalBounds(SchematicEditorState.SceneItem sceneItem) {
      if (!hasEditorSelection) {
         return new int[]{0, 0, 0, sceneItem.width - 1, sceneItem.height - 1, sceneItem.length - 1};
      } else {
         int max2 = Math.max(0, Math.min(selAX, selBX) - sceneItem.x);
         int max3 = Math.max(0, Math.min(selAY, selBY) - sceneItem.y);
         int max4 = Math.max(0, Math.min(selAZ, selBZ) - sceneItem.z);
         int min2 = Math.min(sceneItem.width - 1, Math.max(selAX, selBX) - sceneItem.x);
         int min3 = Math.min(sceneItem.height - 1, Math.max(selAY, selBY) - sceneItem.y);
         int min4 = Math.min(sceneItem.length - 1, Math.max(selAZ, selBZ) - sceneItem.z);
         return max2 <= min2 && max3 <= min3 && max4 <= min4
            ? new int[]{max2, max3, max4, min2, min3, min4}
            : new int[]{0, 0, 0, sceneItem.width - 1, sceneItem.height - 1, sceneItem.length - 1};
      }
   }

   public static boolean mergeAllToActiveAndSave(File file, boolean flag) {
      if (sceneItems.isEmpty()) {
         return false;
      } else {
         int value = Integer.MAX_VALUE;
         int value2 = Integer.MAX_VALUE;
         int value3 = Integer.MAX_VALUE;
         int value4 = Integer.MIN_VALUE;
         int value5 = Integer.MIN_VALUE;
         int value6 = Integer.MIN_VALUE;

         for (SchematicEditorState.SceneItem sceneItem : sceneItems) {
            for (int index = 0; index < Math.max(1, sceneItem.countX); index++) {
               for (int index2 = 0; index2 < Math.max(1, sceneItem.countY); index2++) {
                  for (int index3 = 0; index3 < Math.max(1, sceneItem.countZ); index3++) {
                     int value7 = sceneItem.x + index * sceneItem.stepX;
                     int value8 = sceneItem.y + index2 * sceneItem.stepY;
                     int value9 = sceneItem.z + index3 * sceneItem.stepZ;
                     if (value7 < value) {
                        value = value7;
                     }

                     if (value7 + sceneItem.width - 1 > value4) {
                        value4 = value7 + sceneItem.width - 1;
                     }

                     if (value8 < value2) {
                        value2 = value8;
                     }

                     if (value8 + sceneItem.height - 1 > value5) {
                        value5 = value8 + sceneItem.height - 1;
                     }

                     if (value9 < value3) {
                        value3 = value9;
                     }

                     if (value9 + sceneItem.length - 1 > value6) {
                        value6 = value9 + sceneItem.length - 1;
                     }
                  }
               }
            }
         }

         if (value > value4) {
            return false;
         } else {
            int value10 = value4 - value + 1;
            int value11 = value5 - value2 + 1;
            int value12 = value6 - value3 + 1;
            if ((long)value10 * value11 * value12 > 15000000L) {
               return false;
            } else {
               ItemStack itemStack = new ItemStack(Blocks.stone);
               Schematic schematic2 = new Schematic(itemStack, value10, value11, value12);

               for (SchematicEditorState.SceneItem sceneItem2 : sceneItems) {
                  for (int index4 = 0; index4 < Math.max(1, sceneItem2.countX); index4++) {
                     for (int index5 = 0; index5 < Math.max(1, sceneItem2.countY); index5++) {
                        for (int index6 = 0; index6 < Math.max(1, sceneItem2.countZ); index6++) {
                           int value13 = sceneItem2.x + index4 * sceneItem2.stepX - value;
                           int value14 = sceneItem2.y + index5 * sceneItem2.stepY - value2;
                           int value15 = sceneItem2.z + index6 * sceneItem2.stepZ - value3;

                           for (int index7 = 0; index7 < sceneItem2.height; index7++) {
                              for (int index8 = 0; index8 < sceneItem2.width; index8++) {
                                 for (int index9 = 0; index9 < sceneItem2.length; index9++) {
                                    SchematicEditorState.BlockCell blockCell = sceneItem2.getLocal(index8, index7, index9);
                                    if (blockCell != null) {
                                       Block block2 = Block.getBlockById(blockCell.blockId);
                                       if (block2 != null) {
                                          schematic2.setBlock(value13 + index8, value14 + index7, value15 + index9, block2, blockCell.meta);
                                          if (blockCell.tileNbt != null) {
                                             GtBlocks.attachTileEntity(schematic2, value13 + index8, value14 + index7, value15 + index9, block2, blockCell.meta, blockCell.tileNbt);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               boolean flag2 = true;
               if (file != null) {
                  flag2 = SchematicFormat.writeToFile(file, schematic2, null);
               }

               if (flag) {
                  SchematicWorld schematicWorld = new SchematicWorld(schematic2, file != null ? file.getName() : "merged.schematic");
                  schematicWorld.position.set(value, value2, value3);
                  schematicWorld.isRendering = true;
                  ClientProxy.schematic = schematicWorld;
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                  RendererSchematicGlobal.INSTANCE.refresh();
                  SchematicPrinter.INSTANCE.setSchematic(schematicWorld);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return flag2;
            }
         }
      }
   }

   public static boolean saveSelectionAsSchematic(File file) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && file != null) {
         int[] intArray = getLocalBounds(sceneItem);
         int value = intArray[3] - intArray[0] + 1;
         int value2 = intArray[4] - intArray[1] + 1;
         int value3 = intArray[5] - intArray[2] + 1;
         Schematic schematic2 = new Schematic(new ItemStack(Blocks.stone), value, value2, value3);

         for (int index = intArray[1]; index <= intArray[4]; index++) {
            for (int index2 = intArray[0]; index2 <= intArray[3]; index2++) {
               for (int index3 = intArray[2]; index3 <= intArray[5]; index3++) {
                  SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index2, index, index3);
                  if (blockCell != null) {
                     Block block2 = Block.getBlockById(blockCell.blockId);
                     if (block2 != null) {
                        schematic2.setBlock(index2 - intArray[0], index - intArray[1], index3 - intArray[2], block2, blockCell.meta);
                     }
                  }
               }
            }
         }

         return SchematicFormat.writeToFile(file, schematic2, null);
      } else {
         return false;
      }
   }

   public static boolean saveSceneWithFormat(EntityPlayer entityPlayer, File file, String text, MultiFormatSaver.Format format2) {
      if (!sceneItems.isEmpty() && file != null && format2 != null) {
         if (!file.exists()) {
            file.mkdirs();
         }

         mergeAllToActiveAndSave(null, true);
         SchematicWorld schematicWorld = ClientProxy.schematic;
         if (schematicWorld == null) {
            return false;
         } else {
            String text2 = text != null && !text.trim().isEmpty() ? text.trim() : "merged_scene";

            for (MultiFormatSaver.Format format3 : MultiFormatSaver.Format.values()) {
               if (text2.toLowerCase(java.util.Locale.ROOT).endsWith(format3.ext)) {
                  text2 = text2.substring(0, text2.length() - format3.ext.length());
                  break;
               }
            }

            String text3 = text2 + format2.ext;
            Vector3i vector3i = new Vector3i(0, 0, 0);
            Vector3i vector3i2 = new Vector3i(schematicWorld.getWidth() - 1, schematicWorld.getHeight() - 1, schematicWorld.getLength() - 1);
            return MultiFormatSaver.save(entityPlayer, file, text3, format2, schematicWorld, vector3i, vector3i2);
         }
      } else {
         return false;
      }
   }

   public static void clearScene() {
      exitEditorVisuals();
      sceneItems.clear();
      selectedIndex = -1;
      undoStack.clear();
      redoStack.clear();
      clearHighlight();
   }

   public static void resetOnDisconnect() {
      clearScene();
   }

   public static boolean rotateSelected(ForgeDirection forgeDirection) {
      return transformSelectedItem(forgeDirection, true);
   }

   public static boolean flipSelected(ForgeDirection forgeDirection) {
      return transformSelectedItem(forgeDirection, false);
   }

   private static boolean transformSelectedItem(ForgeDirection forgeDirection, boolean flag) {
      SchematicEditorState.SceneItem sceneItem = getSelected();
      if (sceneItem != null && forgeDirection != null) {
         try {
            Schematic schematic2 = new Schematic(new ItemStack(Blocks.stone), sceneItem.width, sceneItem.height, sceneItem.length);

            for (int index = 0; index < sceneItem.height; index++) {
               for (int index2 = 0; index2 < sceneItem.width; index2++) {
                  for (int index3 = 0; index3 < sceneItem.length; index3++) {
                     SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(index2, index, index3);
                     if (blockCell != null) {
                        Block block2 = Block.getBlockById(blockCell.blockId);
                        if (block2 != null) {
                           schematic2.setBlock(index2, index, index3, block2, blockCell.meta);
                           if (blockCell.tileNbt != null) {
                              GtBlocks.attachTileEntity(schematic2, index2, index, index3, block2, blockCell.meta, blockCell.tileNbt);
                           }
                        }
                     }
                  }
               }
            }

            SchematicWorld schematicWorld = new SchematicWorld(schematic2, sceneItem.name);
            schematicWorld.position.set(sceneItem.x, sceneItem.y, sceneItem.z);
            if (flag) {
               schematicWorld.rotate(forgeDirection);
            } else {
               schematicWorld.flip(forgeDirection);
            }

            Object underlyingSchematic = SchematicaHelper.getUnderlyingSchematic(schematicWorld);
            if (underlyingSchematic == null) {
               underlyingSchematic = schematic2;
            }

            SchematicEditorState.SceneItem sceneItem2 = fromISchematic(sceneItem.name, (ISchematic)underlyingSchematic, sceneItem.x, sceneItem.y, sceneItem.z);
            sceneItem2.countX = sceneItem.countX;
            sceneItem2.countY = sceneItem.countY;
            sceneItem2.countZ = sceneItem.countZ;
            sceneItem2.stepX = sceneItem.stepX == sceneItem.width ? sceneItem2.width : sceneItem.stepX;
            sceneItem2.stepY = sceneItem.stepY == sceneItem.height ? sceneItem2.height : sceneItem.stepY;
            sceneItem2.stepZ = sceneItem.stepZ == sceneItem.length ? sceneItem2.length : sceneItem.stepZ;
            pushUndo();
            sceneItems.set(selectedIndex, sceneItem2);
            syncToActiveHologram();
            return true;
         } catch (Throwable throwable) {
            FMLLog.warning("[ANSAutoBuilder] transformSelectedItem failed: %s", new Object[]{throwable.toString()});
            return false;
         }
      } else {
         return false;
      }
   }

   public static void exitEditorVisuals() {
      commitPendingBlockEdit();
      editorMode = false;
      blockEditMode = false;
      arrayStepGizmo = false;
      hasEditorSelection = false;
      ClientStatusCache.gizmoEnabled = false;
      ClientStatusCache.saveGizmoTarget = 0;
   }

   public static void syncToActiveHologram() {
      mergeAllToActiveAndSave(null, true);
   }

   public static void setSelectionFromPoints(Vector3i vector3i, Vector3i vector3i2) {
      selAX = vector3i.x;
      selAY = vector3i.y;
      selAZ = vector3i.z;
      selBX = vector3i2.x;
      selBY = vector3i2.y;
      selBZ = vector3i2.z;
      hasEditorSelection = true;
   }

   public static String getFacingLabel(int value) {
      switch (value) {
         case 0:
            return "Вниз (D)";
         case 1:
            return "Вгору (U)";
         case 2:
            return "Північ (N)";
         case 3:
            return "Південь (S)";
         case 4:
            return "Захід (W)";
         case 5:
            return "Схід (E)";
         default:
            return String.valueOf(value);
      }
   }

   public static int[] raycastSchematicBlock(double amount, double amount2, double amount3, double amount4, double amount5, double amount6, double amount7) {
      double sqrt2 = Math.sqrt(amount4 * amount4 + amount5 * amount5 + amount6 * amount6);
      if (sqrt2 < 1.0E-6) {
         return null;
      } else {
         double amount8 = amount4 / sqrt2;
         double amount9 = amount5 / sqrt2;
         double amount10 = amount6 / sqrt2;
         int value = Integer.MIN_VALUE;
         int value2 = Integer.MIN_VALUE;
         int value3 = Integer.MIN_VALUE;

         for (double amount11 = 0.4; amount11 <= amount7; amount11 += 0.12) {
            int floor2 = (int)Math.floor(amount + amount8 * amount11);
            int floor3 = (int)Math.floor(amount2 + amount9 * amount11);
            int floor4 = (int)Math.floor(amount3 + amount10 * amount11);
            if (floor2 != value || floor3 != value2 || floor4 != value3) {
               value = floor2;
               value2 = floor3;
               value3 = floor4;
               if (selectedIndex >= 0 && selectedIndex < sceneItems.size()) {
                  SchematicEditorState.SceneItem sceneItem = sceneItems.get(selectedIndex);
                  int value4 = floor2 - sceneItem.x;
                  int value5 = floor3 - sceneItem.y;
                  int value6 = floor4 - sceneItem.z;
                  if (value4 >= 0
                     && value5 >= 0
                     && value6 >= 0
                     && value4 < sceneItem.width
                     && value5 < sceneItem.height
                     && value6 < sceneItem.length
                     && sceneItem.getLocal(value4, value5, value6) != null) {
                     return new int[]{selectedIndex, value4, value5, value6, floor2, floor3, floor4};
                  }
               }

               for (int index = 0; index < sceneItems.size(); index++) {
                  if (index != selectedIndex) {
                     SchematicEditorState.SceneItem sceneItem2 = sceneItems.get(index);
                     int value7 = floor2 - sceneItem2.x;
                     int value8 = floor3 - sceneItem2.y;
                     int value9 = floor4 - sceneItem2.z;
                     if (value7 >= 0
                        && value8 >= 0
                        && value9 >= 0
                        && value7 < sceneItem2.width
                        && value8 < sceneItem2.height
                        && value9 < sceneItem2.length
                        && sceneItem2.getLocal(value7, value8, value9) != null) {
                        return new int[]{index, value7, value8, value9, floor2, floor3, floor4};
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   public static void startPendingBlockEdit(int value, int value2, int value3, int value4, int value5, int value6, int value7, Block block2, int value8, int value9, String text) {
      if (value >= 0 && value < sceneItems.size() && block2 != null) {
         commitPendingBlockEdit();
         SchematicEditorState.SceneItem sceneItem = sceneItems.get(value);
         SchematicEditorState.BlockCell blockCell = sceneItem.getLocal(value2, value3, value4);
         int value10 = 2;
         if (blockCell != null && blockCell.tileNbt != null && blockCell.tileNbt.hasKey("mFacing")) {
            value10 = blockCell.tileNbt.getInteger("mFacing") & 7;
         }

         pushUndo();
         selectedIndex = value;
         editSceneIndex = value;
         editLX = value2;
         editLY = value3;
         editLZ = value4;
         editWX = value5;
         editWY = value6;
         editWZ = value7;
         editCurrentBlockId = Block.getIdFromBlock(block2);
         editCurrentMeta = value8;
         editGtMid = value9;
         editFacing = value10 >= 0 && value10 <= 5 ? value10 : 2;
         editDisplayName = text != null ? text : block2.getLocalizedName();
         if (value9 > 0) {
            NBTTagCompound nbtTagCompound = new NBTTagCompound();
            nbtTagCompound.setString("id", "BaseMetaTileEntity");
            nbtTagCompound.setInteger("x", value2);
            nbtTagCompound.setInteger("y", value3);
            nbtTagCompound.setInteger("z", value4);
            nbtTagCompound.setShort("mID", (short)value9);
            nbtTagCompound.setByte("mFacing", (byte)editFacing);
            nbtTagCompound.setByte("mColor", (byte)0);
            editCurrentNbt = nbtTagCompound;
         } else {
            editCurrentNbt = null;
         }

         sceneItem.setLocal(value2, value3, value4, editCurrentBlockId, editCurrentMeta, editCurrentNbt);
         hasPendingBlockEdit = true;
         syncToActiveHologram();
      }
   }

   public static boolean rotatePendingBlock(int value) {
      if (hasPendingBlockEdit && editSceneIndex >= 0 && editSceneIndex < sceneItems.size()) {
         SchematicEditorState.SceneItem sceneItem = sceneItems.get(editSceneIndex);
         int value2 = value >= 0 ? 1 : -1;
         editFacing = (editFacing + value2 + 6) % 6;
         if (editCurrentNbt != null && editCurrentNbt.hasKey("mID")) {
            editCurrentNbt.setByte("mFacing", (byte)editFacing);
         } else {
            Block block2 = Block.getBlockById(editCurrentBlockId);
            if (block2 != null) {
               String text = block2.getClass().getName().toLowerCase(java.util.Locale.ROOT);
               if (text.contains("stairs")) {
                  int value3 = editCurrentMeta & 3;
                  int value4 = editCurrentMeta & -4;
                  editCurrentMeta = value4 | (value3 + value2 + 4) % 4;
               } else if (!text.contains("log") && !text.contains("pillar") && !text.contains("hay")) {
                  editCurrentMeta = editCurrentMeta + value2 + 16 & 15;
               } else {
                  int value5 = editCurrentMeta & 3;
                  int value6 = editCurrentMeta >> 2 & 3;
                  value6 = (value6 + value2 + 3) % 3;
                  editCurrentMeta = value5 | value6 << 2;
               }
            } else {
               editCurrentMeta = editCurrentMeta + value2 + 16 & 15;
            }
         }

         sceneItem.setLocal(editLX, editLY, editLZ, editCurrentBlockId, editCurrentMeta, editCurrentNbt);
         syncToActiveHologram();
         return true;
      } else {
         return false;
      }
   }

   public static boolean commitPendingBlockEdit() {
      if (!hasPendingBlockEdit) {
         return false;
      } else {
         hasPendingBlockEdit = false;
         editSceneIndex = -1;
         editCurrentNbt = null;
         editGtMid = -1;
         syncToActiveHologram();
         return true;
      }
   }

   public static void setBlockEditMode(boolean flag) {
      if (!flag) {
         commitPendingBlockEdit();
      }

      blockEditMode = flag;
   }

   public static class BlockCell {
      public final int blockId;
      public final int meta;
      public final NBTTagCompound tileNbt;

      public BlockCell(int value, int value2, NBTTagCompound nbtTagCompound) {
         this.blockId = value;
         this.meta = value2;
         this.tileNbt = nbtTagCompound != null ? (NBTTagCompound)nbtTagCompound.copy() : null;
      }
   }

   public static class SceneItem {
      public String name;
      public int x;
      public int y;
      public int z;
      public int width;
      public int height;
      public int length;
      public final Map<Long, SchematicEditorState.BlockCell> blocks = new HashMap<>();
      public int countX = 1;
      public int countY = 1;
      public int countZ = 1;
      public int stepX = 0;
      public int stepY = 0;
      public int stepZ = 0;

      public SceneItem(String text, int value, int value2, int value3, int value4, int value5, int value6) {
         this.name = text;
         this.x = value;
         this.y = value2;
         this.z = value3;
         this.width = Math.max(1, value4);
         this.height = Math.max(1, value5);
         this.length = Math.max(1, value6);
         this.stepX = this.width;
         this.stepY = this.height;
         this.stepZ = this.length;
      }

      public static long key(int value, int value2, int value3) {
         return (long)(value & 1048575) << 40 | (long)(value2 & 1048575) << 20 | value3 & 1048575L;
      }

      public SchematicEditorState.SceneItem copy(String text) {
         SchematicEditorState.SceneItem sceneItem = new SchematicEditorState.SceneItem(text, this.x, this.y, this.z, this.width, this.height, this.length);
         sceneItem.countX = this.countX;
         sceneItem.countY = this.countY;
         sceneItem.countZ = this.countZ;
         sceneItem.stepX = this.stepX;
         sceneItem.stepY = this.stepY;
         sceneItem.stepZ = this.stepZ;

         for (Entry entry : this.blocks.entrySet()) {
            SchematicEditorState.BlockCell blockCell = (SchematicEditorState.BlockCell)entry.getValue();
            sceneItem.blocks.put((Long)entry.getKey(), new SchematicEditorState.BlockCell(blockCell.blockId, blockCell.meta, blockCell.tileNbt));
         }

         return sceneItem;
      }

      public SchematicEditorState.BlockCell getLocal(int value, int value2, int value3) {
         return this.blocks.get(key(value, value2, value3));
      }

      public void setLocal(int value, int value2, int value3, int value4, int value5, NBTTagCompound nbtTagCompound) {
         if (value4 > 0 && Block.getBlockById(value4) != Blocks.air) {
            this.blocks.put(key(value, value2, value3), new SchematicEditorState.BlockCell(value4, value5, nbtTagCompound));
         } else {
            this.blocks.remove(key(value, value2, value3));
         }
      }
   }
}
