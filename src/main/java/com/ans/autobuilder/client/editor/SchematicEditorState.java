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

   public static void toggleHighlightMaterial(Block var0, int var1, String var2) {
      if (var0 != null) {
         int var3 = Block.func_149682_b(var0);
         if (highlightBlockId == var3 && highlightMeta == var1) {
            clearHighlight();
         } else {
            highlightBlockId = var3;
            highlightMeta = var1;
            highlightBlockName = var2 != null ? var2 : "";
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
      ArrayList var0 = new ArrayList(sceneItems.size());

      for (int var1 = 0; var1 < sceneItems.size(); var1++) {
         var0.add(sceneItems.get(var1).copy(sceneItems.get(var1).name));
      }

      return var0;
   }

   private static void restoreScene(List<SchematicEditorState.SceneItem> var0) {
      sceneItems.clear();
      sceneItems.addAll(var0);
      if (selectedIndex >= sceneItems.size()) {
         selectedIndex = sceneItems.size() - 1;
      }
   }

   public static SchematicEditorState.SceneItem getSelected() {
      return selectedIndex >= 0 && selectedIndex < sceneItems.size() ? sceneItems.get(selectedIndex) : null;
   }

   public static void ensureInitializedFromActiveSchematic() {
      if (sceneItems.isEmpty()) {
         SchematicWorld var0 = ClientProxy.schematic;
         if (var0 != null) {
            ISchematic var1 = SchematicaHelper.getUnderlyingSchematic(var0);
            if (var1 != null) {
               SchematicEditorState.SceneItem var2 = fromISchematic(
                  var0.name != null ? var0.name : "Схема", var1, var0.position.x, var0.position.y, var0.position.z
               );
               sceneItems.add(var2);
               selectedIndex = 0;
               hasEditorSelection = false;
            }
         }
      }
   }

   public static SchematicEditorState.SceneItem fromISchematic(String var0, ISchematic var1, int var2, int var3, int var4) {
      int var5 = var1.getWidth();
      int var6 = var1.getHeight();
      int var7 = var1.getLength();
      SchematicEditorState.SceneItem var8 = new SchematicEditorState.SceneItem(var0, var2, var3, var4, var5, var6, var7);

      for (int var9 = 0; var9 < var6; var9++) {
         for (int var10 = 0; var10 < var5; var10++) {
            for (int var11 = 0; var11 < var7; var11++) {
               Block var12 = var1.getBlock(var10, var9, var11);
               if (var12 != null && var12 != Blocks.field_150350_a) {
                  int var13 = var1.getBlockMetadata(var10, var9, var11);
                  TileEntity var14 = var1.getTileEntity(var10, var9, var11);
                  NBTTagCompound var15 = var14 != null ? ModTileCompat.captureAndSanitizeTileNbt(var14) : null;
                  var8.setLocal(var10, var9, var11, Block.func_149682_b(var12), var13, var15);
               }
            }
         }
      }

      return var8;
   }

   public static int[] computePlacementCoords(SchematicEditorState.SceneItem var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var0 == null) {
         return new int[]{var4, var5, var6};
      } else {
         int var7 = Math.max(0, placeGap);
         switch (placeDir) {
            case 0:
               return new int[]{var0.x, var0.y, var0.z - var3 - var7};
            case 1:
               return new int[]{var0.x, var0.y, var0.z + var0.length + var7};
            case 2:
               return new int[]{var0.x - var1 - var7, var0.y, var0.z};
            case 3:
               return new int[]{var0.x + var0.width + var7, var0.y, var0.z};
            case 4:
               return new int[]{var0.x, var0.y + var0.height + var7, var0.z};
            case 5:
               return new int[]{var0.x, var0.y - var2 - var7, var0.z};
            default:
               return new int[]{var0.x + var0.width + var7, var0.y, var0.z};
         }
      }
   }

   public static void addSchematicFile(File var0, int var1, int var2, int var3) {
      if (var0 != null && var0.exists()) {
         try {
            ISchematic var4 = null;
            if (var0.getName().toLowerCase().endsWith(".schematic")) {
               var4 = SchematicFormat.readFromFile(var0);
            }

            if (var4 == null) {
               MultiFormatLoader.LoadResult var5 = MultiFormatLoader.load(var0);
               if (var5 != null) {
                  var4 = var5.schematic;
               }
            }

            if (var4 != null) {
               pushUndo();
               SchematicEditorState.SceneItem var9 = getSelected();
               int[] var6 = computePlacementCoords(var9, var4.getWidth(), var4.getHeight(), var4.getLength(), var1, var2, var3);
               SchematicEditorState.SceneItem var7 = fromISchematic(var0.getName(), var4, var6[0], var6[1], var6[2]);
               sceneItems.add(var7);
               selectedIndex = sceneItems.size() - 1;
               arrayStepGizmo = false;
               blockEditMode = false;
               ClientStatusCache.saveGizmoTarget = 0;
               ClientStatusCache.gizmoEnabled = true;
            }
         } catch (Throwable var8) {
         }
      }
   }

   public static void copySelected() {
      SchematicEditorState.SceneItem var0 = getSelected();
      if (var0 != null) {
         clipboardItem = var0.copy(var0.name + "_copy");
      }
   }

   public static void pasteClipboard() {
      if (clipboardItem != null) {
         pushUndo();
         SchematicEditorState.SceneItem var0 = clipboardItem.copy(clipboardItem.name);
         var0.x += 2;
         sceneItems.add(var0);
         selectedIndex = sceneItems.size() - 1;
      }
   }

   public static void duplicateSelected() {
      SchematicEditorState.SceneItem var0 = getSelected();
      if (var0 != null) {
         pushUndo();
         String var1 = var0.name.replaceAll("_dup(\\d*)$", "");
         SchematicEditorState.SceneItem var2 = var0.copy(var1 + "_dup" + (sceneItems.size() + 1));
         var2.countX = 1;
         var2.countY = 1;
         var2.countZ = 1;
         var2.stepX = var2.width;
         var2.stepY = var2.height;
         var2.stepZ = var2.length;
         int[] var3 = computePlacementCoords(var0, var2.width, var2.height, var2.length, var0.x + var0.width + 1, var0.y, var0.z);
         var2.x = var3[0];
         var2.y = var3[1];
         var2.z = var3[2];
         sceneItems.add(var2);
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
      SchematicEditorState.SceneItem var0 = getSelected();
      if (var0 != null && !var0.blocks.isEmpty()) {
         pushUndo();
         int var1 = Integer.MAX_VALUE;
         int var2 = Integer.MAX_VALUE;
         int var3 = Integer.MAX_VALUE;
         int var4 = Integer.MIN_VALUE;
         int var5 = Integer.MIN_VALUE;
         int var6 = Integer.MIN_VALUE;

         for (int var7 = 0; var7 < var0.height; var7++) {
            for (int var8 = 0; var8 < var0.width; var8++) {
               for (int var9 = 0; var9 < var0.length; var9++) {
                  if (var0.getLocal(var8, var7, var9) != null) {
                     if (var8 < var1) {
                        var1 = var8;
                     }

                     if (var8 > var4) {
                        var4 = var8;
                     }

                     if (var7 < var2) {
                        var2 = var7;
                     }

                     if (var7 > var5) {
                        var5 = var7;
                     }

                     if (var9 < var3) {
                        var3 = var9;
                     }

                     if (var9 > var6) {
                        var6 = var9;
                     }
                  }
               }
            }
         }

         if (var1 <= var4) {
            HashMap var12 = new HashMap();

            for (int var13 = var2; var13 <= var5; var13++) {
               for (int var14 = var1; var14 <= var4; var14++) {
                  for (int var10 = var3; var10 <= var6; var10++) {
                     SchematicEditorState.BlockCell var11 = var0.getLocal(var14, var13, var10);
                     if (var11 != null) {
                        var12.put(SchematicEditorState.SceneItem.key(var14 - var1, var13 - var2, var10 - var3), var11);
                     }
                  }
               }
            }

            var0.x += var1;
            var0.y += var2;
            var0.z += var3;
            var0.width = var4 - var1 + 1;
            var0.height = var5 - var2 + 1;
            var0.length = var6 - var3 + 1;
            var0.blocks.clear();
            var0.blocks.putAll(var12);
         }
      }
   }

   public static void mirrorSelected(int var0) {
      SchematicEditorState.SceneItem var1 = getSelected();
      if (var1 != null) {
         pushUndo();
         HashMap var2 = new HashMap();

         for (int var3 = 0; var3 < var1.height; var3++) {
            for (int var4 = 0; var4 < var1.width; var4++) {
               for (int var5 = 0; var5 < var1.length; var5++) {
                  SchematicEditorState.BlockCell var6 = var1.getLocal(var4, var3, var5);
                  if (var6 != null) {
                     int var7 = var0 == 0 ? var1.width - 1 - var4 : var4;
                     int var8 = var0 == 1 ? var1.height - 1 - var3 : var3;
                     int var9 = var0 == 2 ? var1.length - 1 - var5 : var5;
                     var2.put(SchematicEditorState.SceneItem.key(var7, var8, var9), var6);
                  }
               }
            }
         }

         var1.blocks.clear();
         var1.blocks.putAll(var2);
      }
   }

   public static void fillRegion(Block var0, int var1) {
      SchematicEditorState.SceneItem var2 = getSelected();
      if (var2 != null && var0 != null) {
         pushUndo();
         int var3 = Block.func_149682_b(var0);
         int[] var4 = getLocalBounds(var2);

         for (int var5 = var4[1]; var5 <= var4[4]; var5++) {
            for (int var6 = var4[0]; var6 <= var4[3]; var6++) {
               for (int var7 = var4[2]; var7 <= var4[5]; var7++) {
                  var2.setLocal(var6, var5, var7, var3, var1, null);
               }
            }
         }
      }
   }

   public static void replaceRegion(Block var0, int var1, Block var2, int var3) {
      SchematicEditorState.SceneItem var4 = getSelected();
      if (var4 != null && var2 != null) {
         pushUndo();
         int var5 = var0 != null ? Block.func_149682_b(var0) : -1;
         int var6 = Block.func_149682_b(var2);
         int[] var7 = getLocalBounds(var4);

         for (int var8 = var7[1]; var8 <= var7[4]; var8++) {
            for (int var9 = var7[0]; var9 <= var7[3]; var9++) {
               for (int var10 = var7[2]; var10 <= var7[5]; var10++) {
                  SchematicEditorState.BlockCell var11 = var4.getLocal(var9, var8, var10);
                  if (var11 != null && (var5 < 0 || var11.blockId == var5 && (var1 < 0 || var11.meta == var1))) {
                     var4.setLocal(var9, var8, var10, var6, var3, null);
                  }
               }
            }
         }
      }
   }

   public static void clearRegion() {
      fillRegion(Blocks.field_150350_a, 0);
   }

   public static void wallsRegion(Block var0, int var1) {
      SchematicEditorState.SceneItem var2 = getSelected();
      if (var2 != null && var0 != null) {
         pushUndo();
         int var3 = Block.func_149682_b(var0);
         int[] var4 = getLocalBounds(var2);

         for (int var5 = var4[1]; var5 <= var4[4]; var5++) {
            for (int var6 = var4[0]; var6 <= var4[3]; var6++) {
               for (int var7 = var4[2]; var7 <= var4[5]; var7++) {
                  if (var6 == var4[0] || var6 == var4[3] || var7 == var4[2] || var7 == var4[5]) {
                     var2.setLocal(var6, var5, var7, var3, var1, null);
                  }
               }
            }
         }
      }
   }

   public static int removeHiddenInterior() {
      SchematicEditorState.SceneItem var0 = getSelected();
      if (var0 != null && !var0.blocks.isEmpty()) {
         ArrayList var1 = new ArrayList();
         int[][] var2 = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

         for (int var3 = 0; var3 < var0.height; var3++) {
            for (int var4 = 0; var4 < var0.width; var4++) {
               for (int var5 = 0; var5 < var0.length; var5++) {
                  SchematicEditorState.BlockCell var6 = var0.getLocal(var4, var3, var5);
                  if (var6 != null) {
                     boolean var7 = true;
                     int var8 = 0;

                     while (var8 < 6) {
                        int var9 = var4 + var2[var8][0];
                        int var10 = var3 + var2[var8][1];
                        int var11 = var5 + var2[var8][2];
                        if (var9 >= 0 && var10 >= 0 && var11 >= 0 && var9 < var0.width && var10 < var0.height && var11 < var0.length) {
                           SchematicEditorState.BlockCell var12 = var0.getLocal(var9, var10, var11);
                           if (var12 == null) {
                              var7 = false;
                              break;
                           }

                           Block var13 = Block.func_149729_e(var12.blockId);
                           if (var13 != null && var13.func_149662_c()) {
                              var8++;
                              continue;
                           }

                           var7 = false;
                           break;
                        }

                        var7 = false;
                        break;
                     }

                     if (var7) {
                        var1.add(SchematicEditorState.SceneItem.key(var4, var3, var5));
                     }
                  }
               }
            }
         }

         if (var1.isEmpty()) {
            return 0;
         } else {
            pushUndo();

            for (int var14 = 0; var14 < var1.size(); var14++) {
               var0.blocks.remove(var1.get(var14));
            }

            return var1.size();
         }
      } else {
         return 0;
      }
   }

   public static void hollowRegion() {
      SchematicEditorState.SceneItem var0 = getSelected();
      if (var0 != null) {
         pushUndo();
         int[] var1 = getLocalBounds(var0);

         for (int var2 = var1[1] + 1; var2 < var1[4]; var2++) {
            for (int var3 = var1[0] + 1; var3 < var1[3]; var3++) {
               for (int var4 = var1[2] + 1; var4 < var1[5]; var4++) {
                  var0.setLocal(var3, var2, var4, 0, 0, null);
               }
            }
         }
      }
   }

   private static int[] getLocalBounds(SchematicEditorState.SceneItem var0) {
      if (!hasEditorSelection) {
         return new int[]{0, 0, 0, var0.width - 1, var0.height - 1, var0.length - 1};
      } else {
         int var1 = Math.max(0, Math.min(selAX, selBX) - var0.x);
         int var2 = Math.max(0, Math.min(selAY, selBY) - var0.y);
         int var3 = Math.max(0, Math.min(selAZ, selBZ) - var0.z);
         int var4 = Math.min(var0.width - 1, Math.max(selAX, selBX) - var0.x);
         int var5 = Math.min(var0.height - 1, Math.max(selAY, selBY) - var0.y);
         int var6 = Math.min(var0.length - 1, Math.max(selAZ, selBZ) - var0.z);
         return var1 <= var4 && var2 <= var5 && var3 <= var6
            ? new int[]{var1, var2, var3, var4, var5, var6}
            : new int[]{0, 0, 0, var0.width - 1, var0.height - 1, var0.length - 1};
      }
   }

   public static boolean mergeAllToActiveAndSave(File var0, boolean var1) {
      if (sceneItems.isEmpty()) {
         return false;
      } else {
         int var2 = Integer.MAX_VALUE;
         int var3 = Integer.MAX_VALUE;
         int var4 = Integer.MAX_VALUE;
         int var5 = Integer.MIN_VALUE;
         int var6 = Integer.MIN_VALUE;
         int var7 = Integer.MIN_VALUE;

         for (SchematicEditorState.SceneItem var9 : sceneItems) {
            for (int var10 = 0; var10 < Math.max(1, var9.countX); var10++) {
               for (int var11 = 0; var11 < Math.max(1, var9.countY); var11++) {
                  for (int var12 = 0; var12 < Math.max(1, var9.countZ); var12++) {
                     int var13 = var9.x + var10 * var9.stepX;
                     int var14 = var9.y + var11 * var9.stepY;
                     int var15 = var9.z + var12 * var9.stepZ;
                     if (var13 < var2) {
                        var2 = var13;
                     }

                     if (var13 + var9.width - 1 > var5) {
                        var5 = var13 + var9.width - 1;
                     }

                     if (var14 < var3) {
                        var3 = var14;
                     }

                     if (var14 + var9.height - 1 > var6) {
                        var6 = var14 + var9.height - 1;
                     }

                     if (var15 < var4) {
                        var4 = var15;
                     }

                     if (var15 + var9.length - 1 > var7) {
                        var7 = var15 + var9.length - 1;
                     }
                  }
               }
            }
         }

         if (var2 > var5) {
            return false;
         } else {
            int var26 = var5 - var2 + 1;
            int var27 = var6 - var3 + 1;
            int var28 = var7 - var4 + 1;
            if ((long)var26 * var27 * var28 > 15000000L) {
               return false;
            } else {
               ItemStack var29 = new ItemStack(Blocks.field_150348_b);
               Schematic var30 = new Schematic(var29, var26, var27, var28);

               for (SchematicEditorState.SceneItem var33 : sceneItems) {
                  for (int var35 = 0; var35 < Math.max(1, var33.countX); var35++) {
                     for (int var16 = 0; var16 < Math.max(1, var33.countY); var16++) {
                        for (int var17 = 0; var17 < Math.max(1, var33.countZ); var17++) {
                           int var18 = var33.x + var35 * var33.stepX - var2;
                           int var19 = var33.y + var16 * var33.stepY - var3;
                           int var20 = var33.z + var17 * var33.stepZ - var4;

                           for (int var21 = 0; var21 < var33.height; var21++) {
                              for (int var22 = 0; var22 < var33.width; var22++) {
                                 for (int var23 = 0; var23 < var33.length; var23++) {
                                    SchematicEditorState.BlockCell var24 = var33.getLocal(var22, var21, var23);
                                    if (var24 != null) {
                                       Block var25 = Block.func_149729_e(var24.blockId);
                                       if (var25 != null) {
                                          var30.setBlock(var18 + var22, var19 + var21, var20 + var23, var25, var24.meta);
                                          if (var24.tileNbt != null) {
                                             GtnhPresets.attachTileEntity(var30, var18 + var22, var19 + var21, var20 + var23, var25, var24.meta, var24.tileNbt);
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

               boolean var32 = true;
               if (var0 != null) {
                  var32 = SchematicFormat.writeToFile(var0, var30, null);
               }

               if (var1) {
                  SchematicWorld var34 = new SchematicWorld(var30, var0 != null ? var0.getName() : "merged.schematic");
                  var34.position.set(var2, var3, var4);
                  var34.isRendering = true;
                  ClientProxy.schematic = var34;
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var34);
                  RendererSchematicGlobal.INSTANCE.refresh();
                  SchematicPrinter.INSTANCE.setSchematic(var34);
                  SchematicPrinter.INSTANCE.refresh();
               }

               return var32;
            }
         }
      }
   }

   public static boolean saveSelectionAsSchematic(File var0) {
      SchematicEditorState.SceneItem var1 = getSelected();
      if (var1 != null && var0 != null) {
         int[] var2 = getLocalBounds(var1);
         int var3 = var2[3] - var2[0] + 1;
         int var4 = var2[4] - var2[1] + 1;
         int var5 = var2[5] - var2[2] + 1;
         Schematic var6 = new Schematic(new ItemStack(Blocks.field_150348_b), var3, var4, var5);

         for (int var7 = var2[1]; var7 <= var2[4]; var7++) {
            for (int var8 = var2[0]; var8 <= var2[3]; var8++) {
               for (int var9 = var2[2]; var9 <= var2[5]; var9++) {
                  SchematicEditorState.BlockCell var10 = var1.getLocal(var8, var7, var9);
                  if (var10 != null) {
                     Block var11 = Block.func_149729_e(var10.blockId);
                     if (var11 != null) {
                        var6.setBlock(var8 - var2[0], var7 - var2[1], var9 - var2[2], var11, var10.meta);
                     }
                  }
               }
            }
         }

         return SchematicFormat.writeToFile(var0, var6, null);
      } else {
         return false;
      }
   }

   public static boolean saveSceneWithFormat(EntityPlayer var0, File var1, String var2, MultiFormatSaver.Format var3) {
      if (!sceneItems.isEmpty() && var1 != null && var3 != null) {
         if (!var1.exists()) {
            var1.mkdirs();
         }

         mergeAllToActiveAndSave(null, true);
         SchematicWorld var4 = ClientProxy.schematic;
         if (var4 == null) {
            return false;
         } else {
            String var5 = var2 != null && !var2.trim().isEmpty() ? var2.trim() : "merged_scene";

            for (MultiFormatSaver.Format var9 : MultiFormatSaver.Format.values()) {
               if (var5.toLowerCase().endsWith(var9.ext)) {
                  var5 = var5.substring(0, var5.length() - var9.ext.length());
                  break;
               }
            }

            String var10 = var5 + var3.ext;
            Vector3i var11 = new Vector3i(0, 0, 0);
            Vector3i var12 = new Vector3i(var4.getWidth() - 1, var4.func_72800_K() - 1, var4.getLength() - 1);
            return MultiFormatSaver.save(var0, var1, var10, var3, var4, var11, var12);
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

   public static boolean rotateSelected(ForgeDirection var0) {
      return transformSelectedItem(var0, true);
   }

   public static boolean flipSelected(ForgeDirection var0) {
      return transformSelectedItem(var0, false);
   }

   private static boolean transformSelectedItem(ForgeDirection var0, boolean var1) {
      SchematicEditorState.SceneItem var2 = getSelected();
      if (var2 != null && var0 != null) {
         try {
            Schematic var3 = new Schematic(new ItemStack(Blocks.field_150348_b), var2.width, var2.height, var2.length);

            for (int var4 = 0; var4 < var2.height; var4++) {
               for (int var5 = 0; var5 < var2.width; var5++) {
                  for (int var6 = 0; var6 < var2.length; var6++) {
                     SchematicEditorState.BlockCell var7 = var2.getLocal(var5, var4, var6);
                     if (var7 != null) {
                        Block var8 = Block.func_149729_e(var7.blockId);
                        if (var8 != null) {
                           var3.setBlock(var5, var4, var6, var8, var7.meta);
                           if (var7.tileNbt != null) {
                              GtnhPresets.attachTileEntity(var3, var5, var4, var6, var8, var7.meta, var7.tileNbt);
                           }
                        }
                     }
                  }
               }
            }

            SchematicWorld var10 = new SchematicWorld(var3, var2.name);
            var10.position.set(var2.x, var2.y, var2.z);
            if (var1) {
               var10.rotate(var0);
            } else {
               var10.flip(var0);
            }

            Object var11 = SchematicaHelper.getUnderlyingSchematic(var10);
            if (var11 == null) {
               var11 = var3;
            }

            SchematicEditorState.SceneItem var12 = fromISchematic(var2.name, (ISchematic)var11, var2.x, var2.y, var2.z);
            var12.countX = var2.countX;
            var12.countY = var2.countY;
            var12.countZ = var2.countZ;
            var12.stepX = var2.stepX == var2.width ? var12.width : var2.stepX;
            var12.stepY = var2.stepY == var2.height ? var12.height : var2.stepY;
            var12.stepZ = var2.stepZ == var2.length ? var12.length : var2.stepZ;
            pushUndo();
            sceneItems.set(selectedIndex, var12);
            syncToActiveHologram();
            return true;
         } catch (Throwable var9) {
            FMLLog.warning("[ANSAutoBuilder] transformSelectedItem failed: %s", new Object[]{var9.toString()});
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

   public static void setSelectionFromPoints(Vector3i var0, Vector3i var1) {
      selAX = var0.x;
      selAY = var0.y;
      selAZ = var0.z;
      selBX = var1.x;
      selBY = var1.y;
      selBZ = var1.z;
      hasEditorSelection = true;
   }

   public static String getFacingLabel(int var0) {
      switch (var0) {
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
            return String.valueOf(var0);
      }
   }

   public static int[] raycastSchematicBlock(double var0, double var2, double var4, double var6, double var8, double var10, double var12) {
      double var14 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
      if (var14 < 1.0E-6) {
         return null;
      } else {
         double var16 = var6 / var14;
         double var18 = var8 / var14;
         double var20 = var10 / var14;
         int var22 = Integer.MIN_VALUE;
         int var23 = Integer.MIN_VALUE;
         int var24 = Integer.MIN_VALUE;

         for (double var25 = 0.4; var25 <= var12; var25 += 0.12) {
            int var27 = (int)Math.floor(var0 + var16 * var25);
            int var28 = (int)Math.floor(var2 + var18 * var25);
            int var29 = (int)Math.floor(var4 + var20 * var25);
            if (var27 != var22 || var28 != var23 || var29 != var24) {
               var22 = var27;
               var23 = var28;
               var24 = var29;
               if (selectedIndex >= 0 && selectedIndex < sceneItems.size()) {
                  SchematicEditorState.SceneItem var30 = sceneItems.get(selectedIndex);
                  int var31 = var27 - var30.x;
                  int var32 = var28 - var30.y;
                  int var33 = var29 - var30.z;
                  if (var31 >= 0
                     && var32 >= 0
                     && var33 >= 0
                     && var31 < var30.width
                     && var32 < var30.height
                     && var33 < var30.length
                     && var30.getLocal(var31, var32, var33) != null) {
                     return new int[]{selectedIndex, var31, var32, var33, var27, var28, var29};
                  }
               }

               for (int var35 = 0; var35 < sceneItems.size(); var35++) {
                  if (var35 != selectedIndex) {
                     SchematicEditorState.SceneItem var36 = sceneItems.get(var35);
                     int var37 = var27 - var36.x;
                     int var38 = var28 - var36.y;
                     int var34 = var29 - var36.z;
                     if (var37 >= 0
                        && var38 >= 0
                        && var34 >= 0
                        && var37 < var36.width
                        && var38 < var36.height
                        && var34 < var36.length
                        && var36.getLocal(var37, var38, var34) != null) {
                        return new int[]{var35, var37, var38, var34, var27, var28, var29};
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   public static void startPendingBlockEdit(int var0, int var1, int var2, int var3, int var4, int var5, int var6, Block var7, int var8, int var9, String var10) {
      if (var0 >= 0 && var0 < sceneItems.size() && var7 != null) {
         commitPendingBlockEdit();
         SchematicEditorState.SceneItem var11 = sceneItems.get(var0);
         SchematicEditorState.BlockCell var12 = var11.getLocal(var1, var2, var3);
         int var13 = 2;
         if (var12 != null && var12.tileNbt != null && var12.tileNbt.func_74764_b("mFacing")) {
            var13 = var12.tileNbt.func_74762_e("mFacing") & 7;
         }

         pushUndo();
         selectedIndex = var0;
         editSceneIndex = var0;
         editLX = var1;
         editLY = var2;
         editLZ = var3;
         editWX = var4;
         editWY = var5;
         editWZ = var6;
         editCurrentBlockId = Block.func_149682_b(var7);
         editCurrentMeta = var8;
         editGtMid = var9;
         editFacing = var13 >= 0 && var13 <= 5 ? var13 : 2;
         editDisplayName = var10 != null ? var10 : var7.func_149732_F();
         if (var9 > 0) {
            NBTTagCompound var14 = new NBTTagCompound();
            var14.func_74778_a("id", "BaseMetaTileEntity");
            var14.func_74768_a("x", var1);
            var14.func_74768_a("y", var2);
            var14.func_74768_a("z", var3);
            var14.func_74777_a("mID", (short)var9);
            var14.func_74774_a("mFacing", (byte)editFacing);
            var14.func_74774_a("mColor", (byte)0);
            editCurrentNbt = var14;
         } else {
            editCurrentNbt = null;
         }

         var11.setLocal(var1, var2, var3, editCurrentBlockId, editCurrentMeta, editCurrentNbt);
         hasPendingBlockEdit = true;
         syncToActiveHologram();
      }
   }

   public static boolean rotatePendingBlock(int var0) {
      if (hasPendingBlockEdit && editSceneIndex >= 0 && editSceneIndex < sceneItems.size()) {
         SchematicEditorState.SceneItem var1 = sceneItems.get(editSceneIndex);
         int var2 = var0 >= 0 ? 1 : -1;
         editFacing = (editFacing + var2 + 6) % 6;
         if (editCurrentNbt != null && editCurrentNbt.func_74764_b("mID")) {
            editCurrentNbt.func_74774_a("mFacing", (byte)editFacing);
         } else {
            Block var3 = Block.func_149729_e(editCurrentBlockId);
            if (var3 != null) {
               String var4 = var3.getClass().getName().toLowerCase();
               if (var4.contains("stairs")) {
                  int var5 = editCurrentMeta & 3;
                  int var6 = editCurrentMeta & -4;
                  editCurrentMeta = var6 | (var5 + var2 + 4) % 4;
               } else if (!var4.contains("log") && !var4.contains("pillar") && !var4.contains("hay")) {
                  editCurrentMeta = editCurrentMeta + var2 + 16 & 15;
               } else {
                  int var7 = editCurrentMeta & 3;
                  int var8 = editCurrentMeta >> 2 & 3;
                  var8 = (var8 + var2 + 3) % 3;
                  editCurrentMeta = var7 | var8 << 2;
               }
            } else {
               editCurrentMeta = editCurrentMeta + var2 + 16 & 15;
            }
         }

         var1.setLocal(editLX, editLY, editLZ, editCurrentBlockId, editCurrentMeta, editCurrentNbt);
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

   public static void setBlockEditMode(boolean var0) {
      if (!var0) {
         commitPendingBlockEdit();
      }

      blockEditMode = var0;
   }

   public static class BlockCell {
      public final int blockId;
      public final int meta;
      public final NBTTagCompound tileNbt;

      public BlockCell(int var1, int var2, NBTTagCompound var3) {
         this.blockId = var1;
         this.meta = var2;
         this.tileNbt = var3 != null ? (NBTTagCompound)var3.func_74737_b() : null;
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

      public SceneItem(String var1, int var2, int var3, int var4, int var5, int var6, int var7) {
         this.name = var1;
         this.x = var2;
         this.y = var3;
         this.z = var4;
         this.width = Math.max(1, var5);
         this.height = Math.max(1, var6);
         this.length = Math.max(1, var7);
         this.stepX = this.width;
         this.stepY = this.height;
         this.stepZ = this.length;
      }

      public static long key(int var0, int var1, int var2) {
         return (long)(var0 & 1048575) << 40 | (long)(var1 & 1048575) << 20 | var2 & 1048575L;
      }

      public SchematicEditorState.SceneItem copy(String var1) {
         SchematicEditorState.SceneItem var2 = new SchematicEditorState.SceneItem(var1, this.x, this.y, this.z, this.width, this.height, this.length);
         var2.countX = this.countX;
         var2.countY = this.countY;
         var2.countZ = this.countZ;
         var2.stepX = this.stepX;
         var2.stepY = this.stepY;
         var2.stepZ = this.stepZ;

         for (Entry var4 : this.blocks.entrySet()) {
            SchematicEditorState.BlockCell var5 = (SchematicEditorState.BlockCell)var4.getValue();
            var2.blocks.put((Long)var4.getKey(), new SchematicEditorState.BlockCell(var5.blockId, var5.meta, var5.tileNbt));
         }

         return var2;
      }

      public SchematicEditorState.BlockCell getLocal(int var1, int var2, int var3) {
         return this.blocks.get(key(var1, var2, var3));
      }

      public void setLocal(int var1, int var2, int var3, int var4, int var5, NBTTagCompound var6) {
         if (var4 > 0 && Block.func_149729_e(var4) != Blocks.field_150350_a) {
            this.blocks.put(key(var1, var2, var3), new SchematicEditorState.BlockCell(var4, var5, var6));
         } else {
            this.blocks.remove(key(var1, var2, var3));
         }
      }
   }
}
