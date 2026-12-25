package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.GizmoHandler;
import com.ans.autobuilder.client.gui.GuiRegistryBlockPicker;
import com.ans.autobuilder.network.ClientStatusCache;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EditorRenderer {
   private static int hoveredSceneItemIdx = -1;
   private static int[] hoveredBlockHit = null;

   public static void renderAll(float amount) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      EntityClientPlayerMP entityClientPlayerMP = minecraft2.thePlayer;
      if (entityClientPlayerMP != null && minecraft2.theWorld != null) {
         double amount2 = entityClientPlayerMP.lastTickPosX + (entityClientPlayerMP.posX - entityClientPlayerMP.lastTickPosX) * amount;
         double amount3 = entityClientPlayerMP.lastTickPosY + (entityClientPlayerMP.posY - entityClientPlayerMP.lastTickPosY) * amount;
         double amount4 = entityClientPlayerMP.lastTickPosZ + (entityClientPlayerMP.posZ - entityClientPlayerMP.lastTickPosZ) * amount;
         renderEditorScene(minecraft2, entityClientPlayerMP, amount, amount2, amount3, amount4);
         renderHologramOverlays(minecraft2, amount2, amount3, amount4);
      }
   }

   private static void renderEditorScene(Minecraft minecraft2, EntityPlayer entityPlayer, float amount, double amount2, double amount3, double amount4) {
      if (SchematicEditorState.editorMode && !SchematicEditorState.sceneItems.isEmpty()) {
         Vec3 vec3 = Vec3.createVectorHelper(amount2, amount3 + entityPlayer.getEyeHeight(), amount4);
         Vec3 vec32 = entityPlayer.getLook(amount);
         if (SchematicEditorState.blockEditMode && minecraft2.currentScreen == null) {
            hoveredBlockHit = SchematicEditorState.raycastSchematicBlock(
               vec3.xCoord, vec3.yCoord, vec3.zCoord, vec32.xCoord, vec32.yCoord, vec32.zCoord, 28.0
            );
         } else {
            hoveredBlockHit = null;
         }

         hoveredSceneItemIdx = -1;
         double amount5 = 1.8;

         for (int index = 0; index < SchematicEditorState.sceneItems.size(); index++) {
            SchematicEditorState.SceneItem sceneItem = SchematicEditorState.sceneItems.get(index);
            double amount6 = sceneItem.x + sceneItem.width * 0.5;
            double amount7 = sceneItem.y + sceneItem.height + 1.8;
            double amount8 = sceneItem.z + sceneItem.length * 0.5;
            double distRayToPoint2 = distRayToPoint(vec3, vec32, amount6, amount7, amount8);
            if (distRayToPoint2 < amount5) {
               amount5 = distRayToPoint2;
               hoveredSceneItemIdx = index;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(-amount2, -amount3, -amount4);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);

         for (int index2 = 0; index2 < SchematicEditorState.sceneItems.size(); index2++) {
            SchematicEditorState.SceneItem sceneItem2 = SchematicEditorState.sceneItems.get(index2);
            boolean flag = index2 == SchematicEditorState.selectedIndex;
            boolean flag2 = index2 == hoveredSceneItemIdx;

            for (int index3 = 0; index3 < Math.max(1, sceneItem2.countX); index3++) {
               for (int index4 = 0; index4 < Math.max(1, sceneItem2.countY); index4++) {
                  for (int index5 = 0; index5 < Math.max(1, sceneItem2.countZ); index5++) {
                     boolean flag3 = index3 == 0 && index4 == 0 && index5 == 0;
                     double amount9 = sceneItem2.x + index3 * sceneItem2.stepX;
                     double amount10 = sceneItem2.y + index4 * sceneItem2.stepY;
                     double amount11 = sceneItem2.z + index5 * sceneItem2.stepZ;
                     GL11.glLineWidth(flag && flag3 ? 3.0F : 1.5F);
                     if (flag3 && flag) {
                        drawWireBox(amount9, amount10, amount11, amount9 + sceneItem2.width, amount10 + sceneItem2.height, amount11 + sceneItem2.length, 1.0F, 0.85F, 0.2F, 0.95F);
                     } else if (flag3) {
                        drawWireBox(amount9, amount10, amount11, amount9 + sceneItem2.width, amount10 + sceneItem2.height, amount11 + sceneItem2.length, 0.72F, 0.45F, 1.0F, 0.75F);
                     } else {
                        drawWireBox(amount9, amount10, amount11, amount9 + sceneItem2.width, amount10 + sceneItem2.height, amount11 + sceneItem2.length, 0.35F, 0.9F, 1.0F, 0.55F);
                     }
                  }
               }
            }

            double amount12 = sceneItem2.x + sceneItem2.width * 0.5;
            double amount13 = sceneItem2.y + sceneItem2.height + 1.8;
            double amount14 = sceneItem2.z + sceneItem2.length * 0.5;
            double amount15 = !flag && !flag2 ? 0.48 : 0.65;
            float amount16 = flag ? 1.0F : (flag2 ? 1.0F : 0.78F);
            float amount17 = flag ? 0.82F : (flag2 ? 0.95F : 0.38F);
            float amount18 = flag ? 0.15F : (flag2 ? 0.45F : 1.0F);
            drawSolidBox(amount12 - amount15, amount13 - amount15, amount14 - amount15, amount12 + amount15, amount13 + amount15, amount14 + amount15, amount16, amount17, amount18, flag ? 0.92F : 0.75F);
            GL11.glLineWidth(2.0F);
            drawWireBox(amount12 - amount15, amount13 - amount15, amount14 - amount15, amount12 + amount15, amount13 + amount15, amount14 + amount15, 1.0F, 1.0F, 1.0F, 0.95F);
            GL11.glLineWidth(2.0F);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(1);
            tessellator.setColorRGBA_F(amount16, amount17, amount18, 0.85F);
            tessellator.addVertex(amount12, sceneItem2.y + sceneItem2.height, amount14);
            tessellator.addVertex(amount12, amount13 - amount15, amount14);
            tessellator.draw();
         }

         if (SchematicEditorState.blockEditMode && hoveredBlockHit != null) {
            int value = hoveredBlockHit[4];
            int value2 = hoveredBlockHit[5];
            int value3 = hoveredBlockHit[6];
            GL11.glLineWidth(3.0F);
            drawWireBox(value - 0.015, value2 - 0.015, value3 - 0.015, value + 1.015, value2 + 1.015, value3 + 1.015, 0.2F, 1.0F, 1.0F, 0.95F);
         }

         if (SchematicEditorState.hasPendingBlockEdit) {
            int value4 = SchematicEditorState.editWX;
            int value5 = SchematicEditorState.editWY;
            int value6 = SchematicEditorState.editWZ;
            GL11.glLineWidth(3.5F);
            drawWireBox(value4 - 0.025, value5 - 0.025, value6 - 0.025, value4 + 1.025, value5 + 1.025, value6 + 1.025, 0.3F, 1.0F, 0.35F, 1.0F);
            drawSolidBox(value4 - 0.01, value5 - 0.01, value6 - 0.01, value4 + 1.01, value5 + 1.01, value6 + 1.01, 0.2F, 1.0F, 0.3F, 0.16F);
            double amount19 = value4 + 0.5;
            double amount20 = value5 + 0.5;
            double amount21 = value6 + 0.5;
            double amount22 = 0.0;
            double amount23 = 0.0;
            double amount24 = 0.0;
            switch (SchematicEditorState.editFacing) {
               case 0:
                  amount23 = -1.1;
                  break;
               case 1:
                  amount23 = 1.1;
                  break;
               case 2:
                  amount24 = -1.1;
                  break;
               case 3:
                  amount24 = 1.1;
                  break;
               case 4:
                  amount22 = -1.1;
                  break;
               case 5:
                  amount22 = 1.1;
            }

            Tessellator tessellator2 = Tessellator.instance;
            tessellator2.startDrawing(1);
            tessellator2.setColorRGBA_F(1.0F, 0.92F, 0.2F, 1.0F);
            tessellator2.addVertex(amount19, amount20, amount21);
            tessellator2.addVertex(amount19 + amount22, amount20 + amount23, amount21 + amount24);
            tessellator2.draw();
            drawSolidBox(
               amount19 + amount22 - 0.12,
               amount20 + amount23 - 0.12,
               amount21 + amount24 - 0.12,
               amount19 + amount22 + 0.12,
               amount20 + amount23 + 0.12,
               amount21 + amount24 + 0.12,
               1.0F,
               0.92F,
               0.2F,
               0.95F
            );
         }

         GL11.glLineWidth(1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(2929);
         GL11.glEnable(3553);
         GL11.glPopMatrix();
      } else {
         hoveredSceneItemIdx = -1;
         hoveredBlockHit = null;
      }
   }

   private static void renderHologramOverlays(Minecraft minecraft2, double amount, double amount2, double amount3) {
      SchematicWorld schematicWorld = ClientProxy.schematic;
      if (schematicWorld != null && schematicWorld.isRendering) {
         boolean flag = SchematicEditorState.highlightBlockId >= 0;
         if (flag) {
            int width2 = schematicWorld.getWidth();
            int height2 = schematicWorld.getHeight();
            int length2 = schematicWorld.getLength();
            short value = 1024;
            int value2 = schematicWorld.position.x;
            int value3 = schematicWorld.position.y;
            int value4 = schematicWorld.position.z;
            boolean currentTimeMillis2 = System.currentTimeMillis() / 220L % 2L == 0L;
            GL11.glPushMatrix();
            GL11.glTranslated(-amount, -amount2, -amount3);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glLineWidth(2.0F);
            int value5 = 0;

            for (int index = 0; index < height2 && value5 < 900; index++) {
               if (!schematicWorld.isRenderingLayer || schematicWorld.renderingLayer == index) {
                  int value6 = value3 + index;
                  double amount4 = value6 - amount2;
                  if (!(amount4 * amount4 > value)) {
                     for (int index2 = 0; index2 < width2 && value5 < 900; index2++) {
                        int value7 = value2 + index2;
                        double amount5 = value7 - amount;
                        if (!(amount5 * amount5 + amount4 * amount4 > value)) {
                           for (int index3 = 0; index3 < length2 && value5 < 900; index3++) {
                              int value8 = value4 + index3;
                              double amount6 = value8 - amount3;
                              if (!(amount5 * amount5 + amount4 * amount4 + amount6 * amount6 > value)) {
                                 Block block2 = schematicWorld.getBlock(index2, index, index3);
                                 int blockMetadata = schematicWorld.getBlockMetadata(index2, index, index3);
                                 boolean flag2 = block2 == null || block2 == Blocks.air;
                                 if (!flag2
                                    && Block.getIdFromBlock(block2) == SchematicEditorState.highlightBlockId
                                    && (SchematicEditorState.highlightMeta < 0 || blockMetadata == SchematicEditorState.highlightMeta)) {
                                    float amount7 = currentTimeMillis2 ? 0.95F : 0.45F;
                                    drawWireBox(value7 - 0.01, value6 - 0.01, value8 - 0.01, value7 + 1.01, value6 + 1.01, value8 + 1.01, 0.2F, 1.0F, 1.0F, amount7);
                                    drawSolidBox(
                                       value7 + 0.02, value6 + 0.02, value8 + 0.02, value7 + 0.98, value6 + 0.98, value8 + 0.98, 0.2F, 0.95F, 1.0F, amount7 * 0.28F
                                    );
                                    value5++;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            GL11.glLineWidth(1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2929);
            GL11.glEnable(3553);
            GL11.glPopMatrix();
         }
      }
   }

   public static void refreshHoveredBlockNow() {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      if (minecraft2 != null && minecraft2.thePlayer != null) {
         EntityClientPlayerMP entityClientPlayerMP = minecraft2.thePlayer;
         Vec3 vec3 = Vec3.createVectorHelper(entityClientPlayerMP.posX, entityClientPlayerMP.posY + entityClientPlayerMP.getEyeHeight(), entityClientPlayerMP.posZ);
         Vec3 vec32 = entityClientPlayerMP.getLook(1.0F);
         hoveredBlockHit = SchematicEditorState.raycastSchematicBlock(
            vec3.xCoord, vec3.yCoord, vec3.zCoord, vec32.xCoord, vec32.yCoord, vec32.zCoord, 28.0
         );
      } else {
         hoveredBlockHit = null;
      }
   }

   public static void handleMouse(MouseEvent mouseEvent) {
      if (SchematicEditorState.editorMode) {
         final Minecraft var1 = Minecraft.getMinecraft();
         if (var1.currentScreen == null) {
            if (SchematicEditorState.blockEditMode) {
               if (hoveredBlockHit == null && mouseEvent.buttonstate && mouseEvent.button == 0) {
                  refreshHoveredBlockNow();
               }

               if (mouseEvent.dwheel != 0 && SchematicEditorState.hasPendingBlockEdit) {
                  SchematicEditorState.rotatePendingBlock(mouseEvent.dwheel > 0 ? 1 : -1);
                  mouseEvent.setCanceled(true);
                  return;
               }

               if (mouseEvent.buttonstate && (mouseEvent.button == 0 || mouseEvent.button == 1)) {
                  boolean flag = SchematicEditorState.hasPendingBlockEdit
                     && hoveredBlockHit != null
                     && hoveredBlockHit[4] == SchematicEditorState.editWX
                     && hoveredBlockHit[5] == SchematicEditorState.editWY
                     && hoveredBlockHit[6] == SchematicEditorState.editWZ;
                  if (mouseEvent.button == 1 && SchematicEditorState.hasPendingBlockEdit) {
                     if (!flag && hoveredBlockHit == null) {
                        String text = SchematicEditorState.editDisplayName;
                        String text2 = SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing);
                        SchematicEditorState.commitPendingBlockEdit();
                        if (var1.thePlayer != null) {
                           var1.thePlayer.addChatMessage(new ChatComponentText("§a[Заміна блока]§f Застосовано: §e" + text + " §7(" + text2 + ")"));
                        }
                     } else {
                        SchematicEditorState.rotatePendingBlock(1);
                        if (var1.thePlayer != null) {
                           var1.thePlayer
                              .addChatMessage(
                                 new ChatComponentText("§d[Заміна блока]§f Поворот: §e" + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing))
                              );
                        }
                     }

                     mouseEvent.setCanceled(true);
                     return;
                  }

                  if (mouseEvent.button == 0) {
                     if (flag) {
                        SchematicEditorState.rotatePendingBlock(1);
                        if (var1.thePlayer != null) {
                           var1.thePlayer
                              .addChatMessage(
                                 new ChatComponentText("§d[Заміна блока]§f Поворот: §e" + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing))
                              );
                        }

                        mouseEvent.setCanceled(true);
                        return;
                     }

                     if (hoveredBlockHit != null) {
                        if (SchematicEditorState.hasPendingBlockEdit) {
                           SchematicEditorState.commitPendingBlockEdit();
                        }

                        final int[] var6 = (int[])hoveredBlockHit.clone();
                        var1.displayGuiScreen(
                           new GuiRegistryBlockPicker(
                              null,
                              "Заміна блока в схемі (NEI)",
                              GuiRegistryBlockPicker.FilterMode.ALL,
                              "",
                              new GuiRegistryBlockPicker.Callback() {
                                 @Override
                                 public void onPicked(GuiRegistryBlockPicker.PickResult pickResult) {
                                    SchematicEditorState.startPendingBlockEdit(
                                       var6[0], var6[1], var6[2], var6[3], var6[4], var6[5], var6[6], pickResult.block, pickResult.meta, pickResult.gtMid, pickResult.displayName
                                    );
                                    if (var1.thePlayer != null) {
                                       var1.thePlayer
                                          .addChatMessage(
                                             new ChatComponentText(
                                                "§d[Заміна блока]§f Встановлено §e"
                                                   + pickResult.displayName
                                                   + " §7| Колесо/ПКМ/клік по блоку — поворот, клік повз — застосувати."
                                             )
                                          );
                                    }
                                 }
                              }
                           ).world()
                        );
                        mouseEvent.setCanceled(true);
                        return;
                     }

                     if (SchematicEditorState.hasPendingBlockEdit) {
                        String text3 = SchematicEditorState.editDisplayName;
                        String text4 = SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing);
                        SchematicEditorState.commitPendingBlockEdit();
                        if (var1.thePlayer != null) {
                           var1.thePlayer.addChatMessage(new ChatComponentText("§a[Заміна блока]§f Застосовано: §e" + text3 + " §7(" + text4 + ")"));
                        }

                        mouseEvent.setCanceled(true);
                        return;
                     }

                     SchematicEditorState.blockEditMode = false;
                     if (var1.thePlayer != null) {
                        var1.thePlayer.addChatMessage(new ChatComponentText("§7[Заміна блока] Режим вимкнено."));
                     }

                     mouseEvent.setCanceled(true);
                     return;
                  }
               }
            }

            if (hoveredSceneItemIdx < 0) {
               if (mouseEvent.buttonstate
                  && mouseEvent.button == 0
                  && !mouseEvent.isCanceled()
                  && !SchematicEditorState.blockEditMode
                  && !SchematicEditorState.arrayStepGizmo
                  && !GizmoHandler.isDragging()
                  && !GizmoHandler.isHoveringHandle()) {
                  SchematicEditorState.exitEditorVisuals();
               }
            } else {
               if (mouseEvent.buttonstate && mouseEvent.button == 0) {
                  SchematicEditorState.commitPendingBlockEdit();
                  SchematicEditorState.selectedIndex = hoveredSceneItemIdx;
                  SchematicEditorState.blockEditMode = false;
                  SchematicEditorState.arrayStepGizmo = false;
                  ClientStatusCache.saveGizmoTarget = 0;
                  ClientStatusCache.gizmoEnabled = true;
                  SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
                  if (sceneItem != null && var1.thePlayer != null) {
                     var1.thePlayer.addChatMessage(new ChatComponentText("§d[Редактор]§f Виділено схему: §e" + sceneItem.name + " §7(Гізмо готове)"));
                  }

                  mouseEvent.setCanceled(true);
               }
            }
         }
      }
   }

   private static float clamp(float amount) {
      return Math.max(0.0F, Math.min(1.0F, amount));
   }

   private static double distRayToPoint(Vec3 vec3, Vec3 vec32, double amount, double amount2, double amount3) {
      double amount4 = amount - vec3.xCoord;
      double amount5 = amount2 - vec3.yCoord;
      double amount6 = amount3 - vec3.zCoord;
      double amount7 = amount4 * vec32.xCoord + amount5 * vec32.yCoord + amount6 * vec32.zCoord;
      if (amount7 < 0.0) {
         return Double.MAX_VALUE;
      } else {
         double amount8 = vec3.xCoord + vec32.xCoord * amount7;
         double amount9 = vec3.yCoord + vec32.yCoord * amount7;
         double amount10 = vec3.zCoord + vec32.zCoord * amount7;
         return Math.sqrt((amount - amount8) * (amount - amount8) + (amount2 - amount9) * (amount2 - amount9) + (amount3 - amount10) * (amount3 - amount10));
      }
   }

   private static void drawWireBox(
      double amount, double amount2, double amount3, double amount4, double amount5, double amount6, float amount7, float amount8, float amount9, float amount10
   ) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawing(1);
      tessellator.setColorRGBA_F(amount7, amount8, amount9, amount10);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.draw();
   }

   private static void drawSolidBox(
      double amount, double amount2, double amount3, double amount4, double amount5, double amount6, float amount7, float amount8, float amount9, float amount10
   ) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(amount7, amount8, amount9, amount10);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.draw();
   }
}
