package com.ans.autobuilder.client;

import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.GuiStyledControl;
import com.ans.autobuilder.network.ClientStatusCache;
import com.github.lunatrius.core.util.vector.Vector3i;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GizmoHandler {
   private static int hoveredHandle = 0;
   private static int draggingHandle = 0;
   private static double grabDist = 10.0;
   private static double grabStartHitX;
   private static double grabStartHitY;
   private static double grabStartHitZ;
   private static int grabStartX;
   private static int grabStartY;
   private static int grabStartZ;
   private static int grabStartBX;
   private static int grabStartBY;
   private static int grabStartBZ;
   private static boolean draggedMoved = false;
   private static boolean draggingSaveMode = false;
   private static boolean draggingEditorMode = false;

   private static boolean isEditorGizmoActive() {
      return !isSaveGizmoActive()
         && !SchematicEditorState.blockEditMode
         && SchematicEditorState.editorMode
         && ClientStatusCache.gizmoEnabled
         && SchematicEditorState.getSelected() != null;
   }

   private static double[] getEditorGizmoCenter(SchematicEditorState.SceneItem sceneItem) {
      return SchematicEditorState.arrayStepGizmo
         ? new double[]{sceneItem.x + sceneItem.stepX + sceneItem.width * 0.5, sceneItem.y + sceneItem.stepY + sceneItem.height * 0.5, sceneItem.z + sceneItem.stepZ + sceneItem.length * 0.5}
         : new double[]{sceneItem.x + sceneItem.width * 0.5, sceneItem.y + sceneItem.height * 0.5, sceneItem.z + sceneItem.length * 0.5};
   }

   public static int getHoveredAxis() {
      if (hoveredHandle == 1 || hoveredHandle == 2) {
         return 1;
      } else if (hoveredHandle == 3 || hoveredHandle == 4) {
         return 2;
      } else if (hoveredHandle == 5 || hoveredHandle == 6) {
         return 3;
      } else {
         return hoveredHandle == 7 ? 7 : 0;
      }
   }

   public static boolean isDragging() {
      return draggingHandle != 0;
   }

   public static boolean isHoveringHandle() {
      return hoveredHandle != 0;
   }

   private static boolean isSaveGizmoActive() {
      return ClientStatusCache.saveGizmoTarget >= 1 && ClientStatusCache.saveGizmoTarget <= 3;
   }

   private static double[] getSaveGizmoCenter() {
      int value = ClientStatusCache.saveGizmoTarget;
      if (value == 1) {
         return new double[]{ClientProxy.pointA.x + 0.5, ClientProxy.pointA.y + 0.5, ClientProxy.pointA.z + 0.5};
      } else if (value == 2) {
         return new double[]{ClientProxy.pointB.x + 0.5, ClientProxy.pointB.y + 0.5, ClientProxy.pointB.z + 0.5};
      } else {
         Vector3i vector3i = ClientProxy.pointMin;
         Vector3i vector3i2 = ClientProxy.pointMax;
         return new double[]{(vector3i.x + vector3i2.x + 1) * 0.5, (vector3i.y + vector3i2.y + 1) * 0.5, (vector3i.z + vector3i2.z + 1) * 0.5};
      }
   }

   public static void renderGizmo(float amount) {
      boolean saveGizmoActive = isSaveGizmoActive();
      boolean editorGizmoActive = isEditorGizmoActive();
      SchematicWorld schematicWorld = ClientProxy.schematic;
      boolean flag = !saveGizmoActive && !editorGizmoActive && !SchematicEditorState.blockEditMode && ClientStatusCache.gizmoEnabled && schematicWorld != null;
      if (!saveGizmoActive && !editorGizmoActive && !flag) {
         draggingHandle = 0;
      } else {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         EntityClientPlayerMP entityClientPlayerMP = minecraft2.thePlayer;
         if (entityClientPlayerMP != null) {
            double amount2 = entityClientPlayerMP.lastTickPosX + (entityClientPlayerMP.posX - entityClientPlayerMP.lastTickPosX) * amount;
            double amount3 = entityClientPlayerMP.lastTickPosY + (entityClientPlayerMP.posY - entityClientPlayerMP.lastTickPosY) * amount;
            double amount4 = entityClientPlayerMP.lastTickPosZ + (entityClientPlayerMP.posZ - entityClientPlayerMP.lastTickPosZ) * amount;
            double amount5;
            double amount6;
            double amount7;
            if (saveGizmoActive) {
               double[] doubleArray = getSaveGizmoCenter();
               amount5 = doubleArray[0];
               amount6 = doubleArray[1];
               amount7 = doubleArray[2];
            } else if (editorGizmoActive) {
               double[] doubleArray2 = getEditorGizmoCenter(SchematicEditorState.getSelected());
               amount5 = doubleArray2[0];
               amount6 = doubleArray2[1];
               amount7 = doubleArray2[2];
            } else {
               amount5 = schematicWorld.position.x + schematicWorld.getWidth() * 0.5;
               amount6 = schematicWorld.position.y + schematicWorld.getHeight() * 0.5;
               amount7 = schematicWorld.position.z + schematicWorld.getLength() * 0.5;
            }

            double sqrt2 = Math.sqrt((amount5 - amount2) * (amount5 - amount2) + (amount6 - amount3) * (amount6 - amount3) + (amount7 - amount4) * (amount7 - amount4));
            double max2 = saveGizmoActive ? Math.max(2.0, Math.min(12.0, sqrt2 * 0.22)) : Math.max(3.0, Math.min(18.0, sqrt2 * 0.25));
            if (minecraft2.currentScreen == null) {
               if (draggingHandle != 0) {
                  if (!Mouse.isButtonDown(0)) {
                     if (!draggedMoved && draggingHandle >= 1 && draggingHandle <= 6) {
                        if (draggingSaveMode) {
                           stepSaveHandle(draggingHandle, 1);
                        } else if (draggingEditorMode) {
                           stepEditorHandle(draggingHandle, 1);
                        } else if (schematicWorld != null) {
                           stepHandle(schematicWorld, draggingHandle, 1);
                        }
                     }

                     if (draggingEditorMode && draggedMoved) {
                        SchematicEditorState.syncToActiveHologram();
                     }

                     draggingHandle = 0;
                     draggedMoved = false;
                  } else if (draggingSaveMode) {
                     updateSaveDrag(entityClientPlayerMP, amount);
                     double[] doubleArray3 = getSaveGizmoCenter();
                     amount5 = doubleArray3[0];
                     amount6 = doubleArray3[1];
                     amount7 = doubleArray3[2];
                  } else if (draggingEditorMode) {
                     SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
                     if (sceneItem != null) {
                        updateEditorDrag(entityClientPlayerMP, amount, sceneItem);
                        double[] doubleArray4 = getEditorGizmoCenter(sceneItem);
                        amount5 = doubleArray4[0];
                        amount6 = doubleArray4[1];
                        amount7 = doubleArray4[2];
                     }
                  } else if (schematicWorld != null) {
                     updateDrag(entityClientPlayerMP, amount, schematicWorld);
                     amount5 = schematicWorld.position.x + schematicWorld.getWidth() * 0.5;
                     amount6 = schematicWorld.position.y + schematicWorld.getHeight() * 0.5;
                     amount7 = schematicWorld.position.z + schematicWorld.getLength() * 0.5;
                  }
               } else {
                  updateHoveredHandle(entityClientPlayerMP, amount, amount5, amount6, amount7, max2);
               }
            } else {
               draggingHandle = 0;
            }

            int value = draggingHandle != 0 ? draggingHandle : hoveredHandle;
            GL11.glPushMatrix();
            GL11.glTranslated(-amount2, -amount3, -amount4);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            if (saveGizmoActive) {
               Vector3i vector3i = ClientProxy.pointMin;
               Vector3i vector3i2 = ClientProxy.pointMax;
               GL11.glLineWidth(2.0F);
               drawBox(vector3i.x, vector3i.y, vector3i.z, vector3i2.x + 1.0, vector3i2.y + 1.0, vector3i2.z + 1.0, 0.78F, 0.45F, 1.0F, 0.85F);
               GL11.glLineWidth(3.0F);
               drawBox(
                  ClientProxy.pointA.x - 0.02,
                  ClientProxy.pointA.y - 0.02,
                  ClientProxy.pointA.z - 0.02,
                  ClientProxy.pointA.x + 1.02,
                  ClientProxy.pointA.y + 1.02,
                  ClientProxy.pointA.z + 1.02,
                  1.0F,
                  0.25F,
                  0.25F,
                  0.95F
               );
               drawBox(
                  ClientProxy.pointB.x - 0.02,
                  ClientProxy.pointB.y - 0.02,
                  ClientProxy.pointB.z - 0.02,
                  ClientProxy.pointB.x + 1.02,
                  ClientProxy.pointB.y + 1.02,
                  ClientProxy.pointB.z + 1.02,
                  0.25F,
                  0.55F,
                  1.0F,
                  0.95F
               );
            }

            GL11.glLineWidth(4.0F);
            Tessellator tessellator = Tessellator.instance;
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5 + max2, amount6, amount7, 1.0F, value == 1 ? 0.9F : 0.2F, 0.2F, value == 1 ? 1.0F : 0.85F);
            drawCube(amount5 + max2, amount6, amount7, value == 1 ? 0.42 : 0.28, 1.0F, value == 1 ? 0.9F : 0.2F, 0.2F, 0.95F);
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5 - max2, amount6, amount7, 0.85F, value == 2 ? 0.9F : 0.15F, 0.15F, value == 2 ? 1.0F : 0.65F);
            drawCube(amount5 - max2, amount6, amount7, value == 2 ? 0.42 : 0.26, 0.85F, value == 2 ? 0.9F : 0.15F, 0.15F, 0.85F);
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5, amount6 + max2, amount7, value == 3 ? 0.9F : 0.2F, 1.0F, 0.2F, value == 3 ? 1.0F : 0.85F);
            drawCube(amount5, amount6 + max2, amount7, value == 3 ? 0.42 : 0.28, value == 3 ? 0.9F : 0.2F, 1.0F, 0.2F, 0.95F);
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5, amount6 - max2, amount7, value == 4 ? 0.9F : 0.15F, 0.85F, 0.15F, value == 4 ? 1.0F : 0.65F);
            drawCube(amount5, amount6 - max2, amount7, value == 4 ? 0.42 : 0.26, value == 4 ? 0.9F : 0.15F, 0.85F, 0.15F, 0.85F);
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5, amount6, amount7 + max2, 0.2F, value == 5 ? 0.9F : 0.4F, 1.0F, value == 5 ? 1.0F : 0.85F);
            drawCube(amount5, amount6, amount7 + max2, value == 5 ? 0.42 : 0.28, 0.2F, value == 5 ? 0.9F : 0.4F, 1.0F, 0.95F);
            drawAxisLine(tessellator, amount5, amount6, amount7, amount5, amount6, amount7 - max2, 0.15F, value == 6 ? 0.9F : 0.35F, 0.85F, value == 6 ? 1.0F : 0.65F);
            drawCube(amount5, amount6, amount7 - max2, value == 6 ? 0.42 : 0.26, 0.15F, value == 6 ? 0.9F : 0.35F, 0.85F, 0.85F);
            float amount8 = 1.0F;
            float amount9 = 0.85F;
            float amount10 = 0.15F;
            if (saveGizmoActive) {
               if (ClientStatusCache.saveGizmoTarget == 1) {
                  amount8 = 1.0F;
                  amount9 = 0.45F;
                  amount10 = 0.25F;
               } else if (ClientStatusCache.saveGizmoTarget == 2) {
                  amount8 = 0.35F;
                  amount9 = 0.75F;
                  amount10 = 1.0F;
               }
            }

            drawCube(amount5, amount6, amount7, value == 7 ? 0.6 : 0.45, amount8, value == 7 ? 1.0F : amount9, value == 7 ? 0.6F : amount10, 1.0F);
            GL11.glLineWidth(1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2929);
            GL11.glEnable(3553);
            GL11.glPopMatrix();
         }
      }
   }

   private static void drawAxisLine(
      Tessellator tessellator, double amount, double amount2, double amount3, double amount4, double amount5, double amount6, float amount7, float amount8, float amount9, float amount10
   ) {
      tessellator.startDrawing(1);
      tessellator.setColorRGBA_F(amount7, amount8, amount9, amount10);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.draw();
   }

   private static void drawCube(double amount, double amount2, double amount3, double amount4, float amount5, float amount6, float amount7, float amount8) {
      drawBox(amount - amount4, amount2 - amount4, amount3 - amount4, amount + amount4, amount2 + amount4, amount3 + amount4, amount5, amount6, amount7, amount8);
   }

   private static void drawBox(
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

   private static Vec3 getEyePos(EntityPlayer entityPlayer, float amount) {
      return Vec3.createVectorHelper(
         entityPlayer.lastTickPosX + (entityPlayer.posX - entityPlayer.lastTickPosX) * amount,
         entityPlayer.lastTickPosY + (entityPlayer.posY - entityPlayer.lastTickPosY) * amount + entityPlayer.getEyeHeight(),
         entityPlayer.lastTickPosZ + (entityPlayer.posZ - entityPlayer.lastTickPosZ) * amount
      );
   }

   private static void updateHoveredHandle(EntityPlayer entityPlayer, float amount, double amount2, double amount3, double amount4, double amount5) {
      Vec3 vec3 = getEyePos(entityPlayer, amount);
      Vec3 vec32 = entityPlayer.getLook(amount);
      double distRayToPoint2 = distRayToPoint(vec3, vec32, amount2, amount3, amount4);
      if (distRayToPoint2 < 1.35) {
         hoveredHandle = 7;
      } else {
         double amount6 = 1.6;
         int value = 0;
         double[] doubleArray = new double[]{
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2 + amount5, amount3, amount4),
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2 - amount5, amount3, amount4),
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2, amount3 + amount5, amount4),
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2, amount3 - amount5, amount4),
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2, amount3, amount4 + amount5),
            distRayToSegment(vec3, vec32, amount2, amount3, amount4, amount2, amount3, amount4 - amount5)
         };

         for (int index = 0; index < doubleArray.length; index++) {
            if (doubleArray[index] < amount6) {
               amount6 = doubleArray[index];
               value = index + 1;
            }
         }

         hoveredHandle = value;
      }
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

   private static double distRayToSegment(Vec3 vec3, Vec3 vec32, double amount, double amount2, double amount3, double amount4, double amount5, double amount6) {
      double amount7 = Double.MAX_VALUE;

      for (int index = 2; index <= 10; index++) {
         double amount8 = index / 10.0;
         double distRayToPoint2 = distRayToPoint(vec3, vec32, amount + (amount4 - amount) * amount8, amount2 + (amount5 - amount2) * amount8, amount3 + (amount6 - amount3) * amount8);
         if (distRayToPoint2 < amount7) {
            amount7 = distRayToPoint2;
         }
      }

      return amount7;
   }

   private static void updateDrag(EntityPlayer entityPlayer, float amount, SchematicWorld schematicWorld) {
      Vec3 vec3 = getEyePos(entityPlayer, amount);
      Vec3 vec32 = entityPlayer.getLook(amount);
      double amount2 = vec3.xCoord + vec32.xCoord * grabDist;
      double amount3 = vec3.yCoord + vec32.yCoord * grabDist;
      double amount4 = vec3.zCoord + vec32.zCoord * grabDist;
      int round2 = (int)Math.round(amount2 - grabStartHitX);
      int round3 = (int)Math.round(amount3 - grabStartHitY);
      int round4 = (int)Math.round(amount4 - grabStartHitZ);
      int value = schematicWorld.position.x;
      int value2 = schematicWorld.position.y;
      int value3 = schematicWorld.position.z;
      if (draggingHandle == 7) {
         value = grabStartX + round2;
         value2 = grabStartY + round3;
         value3 = grabStartZ + round4;
      } else if (draggingHandle == 1 || draggingHandle == 2) {
         value = grabStartX + round2;
      } else if (draggingHandle == 3 || draggingHandle == 4) {
         value2 = grabStartY + round3;
      } else if (draggingHandle == 5 || draggingHandle == 6) {
         value3 = grabStartZ + round4;
      }

      if (value != schematicWorld.position.x || value2 != schematicWorld.position.y || value3 != schematicWorld.position.z) {
         schematicWorld.position.x = value;
         schematicWorld.position.y = value2;
         schematicWorld.position.z = value3;
         draggedMoved = true;
         RendererSchematicGlobal.INSTANCE.refresh();
         SchematicPrinter.INSTANCE.refresh();
      }
   }

   private static void updateSaveDrag(EntityPlayer entityPlayer, float amount) {
      Vec3 vec3 = getEyePos(entityPlayer, amount);
      Vec3 vec32 = entityPlayer.getLook(amount);
      double amount2 = vec3.xCoord + vec32.xCoord * grabDist;
      double amount3 = vec3.yCoord + vec32.yCoord * grabDist;
      double amount4 = vec3.zCoord + vec32.zCoord * grabDist;
      int round2 = (int)Math.round(amount2 - grabStartHitX);
      int round3 = (int)Math.round(amount3 - grabStartHitY);
      int round4 = (int)Math.round(amount4 - grabStartHitZ);
      int value = draggingHandle != 7 && draggingHandle != 1 && draggingHandle != 2 ? 0 : round2;
      int value2 = draggingHandle != 7 && draggingHandle != 3 && draggingHandle != 4 ? 0 : round3;
      int value3 = draggingHandle != 7 && draggingHandle != 5 && draggingHandle != 6 ? 0 : round4;
      int value4 = ClientStatusCache.saveGizmoTarget;
      boolean flag = false;
      if (value4 == 1) {
         int value5 = grabStartX + value;
         int value6 = grabStartY + value2;
         int value7 = grabStartZ + value3;
         if (value5 != ClientProxy.pointA.x || value6 != ClientProxy.pointA.y || value7 != ClientProxy.pointA.z) {
            ClientProxy.pointA.set(value5, value6, value7);
            flag = true;
         }
      } else if (value4 == 2) {
         int value8 = grabStartBX + value;
         int value9 = grabStartBY + value2;
         int value10 = grabStartBZ + value3;
         if (value8 != ClientProxy.pointB.x || value9 != ClientProxy.pointB.y || value10 != ClientProxy.pointB.z) {
            ClientProxy.pointB.set(value8, value9, value10);
            flag = true;
         }
      } else if (value4 == 3) {
         int value11 = grabStartX + value;
         int value12 = grabStartY + value2;
         int value13 = grabStartZ + value3;
         int value14 = grabStartBX + value;
         int value15 = grabStartBY + value2;
         int value16 = grabStartBZ + value3;
         if (value11 != ClientProxy.pointA.x || value12 != ClientProxy.pointA.y || value13 != ClientProxy.pointA.z) {
            ClientProxy.pointA.set(value11, value12, value13);
            ClientProxy.pointB.set(value14, value15, value16);
            flag = true;
         }
      }

      if (flag) {
         draggedMoved = true;
         ClientProxy.updatePoints();
      }
   }

   private static void updateEditorDrag(EntityPlayer entityPlayer, float amount, SchematicEditorState.SceneItem sceneItem) {
      Vec3 vec3 = getEyePos(entityPlayer, amount);
      Vec3 vec32 = entityPlayer.getLook(amount);
      double amount2 = vec3.xCoord + vec32.xCoord * grabDist;
      double amount3 = vec3.yCoord + vec32.yCoord * grabDist;
      double amount4 = vec3.zCoord + vec32.zCoord * grabDist;
      int round2 = (int)Math.round(amount2 - grabStartHitX);
      int round3 = (int)Math.round(amount3 - grabStartHitY);
      int round4 = (int)Math.round(amount4 - grabStartHitZ);
      int value = draggingHandle != 7 && draggingHandle != 1 && draggingHandle != 2 ? 0 : round2;
      int value2 = draggingHandle != 7 && draggingHandle != 3 && draggingHandle != 4 ? 0 : round3;
      int value3 = draggingHandle != 7 && draggingHandle != 5 && draggingHandle != 6 ? 0 : round4;
      if (SchematicEditorState.arrayStepGizmo) {
         int value4 = grabStartX + value;
         int value5 = grabStartY + value2;
         int value6 = grabStartZ + value3;
         if (value4 != sceneItem.stepX || value5 != sceneItem.stepY || value6 != sceneItem.stepZ) {
            sceneItem.stepX = value4;
            sceneItem.stepY = value5;
            sceneItem.stepZ = value6;
            draggedMoved = true;
         }
      } else {
         int value7 = grabStartX + value;
         int value8 = grabStartY + value2;
         int value9 = grabStartZ + value3;
         if (value7 != sceneItem.x || value8 != sceneItem.y || value9 != sceneItem.z) {
            sceneItem.x = value7;
            sceneItem.y = value8;
            sceneItem.z = value9;
            draggedMoved = true;
         }
      }
   }

   private static void stepEditorHandle(int value, int value2) {
      SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
      if (sceneItem != null) {
         int value3 = value == 1 ? value2 : (value == 2 ? -value2 : 0);
         int value4 = value == 3 ? value2 : (value == 4 ? -value2 : 0);
         int value5 = value == 5 ? value2 : (value == 6 ? -value2 : 0);
         if (SchematicEditorState.arrayStepGizmo) {
            sceneItem.stepX += value3;
            sceneItem.stepY += value4;
            sceneItem.stepZ += value5;
         } else {
            sceneItem.x += value3;
            sceneItem.y += value4;
            sceneItem.z += value5;
         }

         SchematicEditorState.syncToActiveHologram();
      }
   }

   public static void handleMouse(MouseEvent mouseEvent) {
      boolean saveGizmoActive = isSaveGizmoActive();
      boolean editorGizmoActive = isEditorGizmoActive();
      SchematicWorld schematicWorld = ClientProxy.schematic;
      boolean flag = !saveGizmoActive && !editorGizmoActive && !SchematicEditorState.blockEditMode && ClientStatusCache.gizmoEnabled && schematicWorld != null;
      if (saveGizmoActive || editorGizmoActive || flag) {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2.currentScreen == null && minecraft2.thePlayer != null) {
            if (mouseEvent.dwheel != 0 && hoveredHandle >= 1 && hoveredHandle <= 6) {
               int value = mouseEvent.dwheel > 0 ? 1 : -1;
               if (saveGizmoActive) {
                  stepSaveHandle(hoveredHandle, value);
               } else if (editorGizmoActive) {
                  stepEditorHandle(hoveredHandle, value);
               } else {
                  stepHandle(schematicWorld, hoveredHandle, value);
               }

               mouseEvent.setCanceled(true);
            } else if (mouseEvent.buttonstate && mouseEvent.button == 0 && hoveredHandle != 0) {
               draggingHandle = hoveredHandle;
               draggingSaveMode = saveGizmoActive;
               draggingEditorMode = editorGizmoActive;
               draggedMoved = false;
               Vec3 vec3 = getEyePos(minecraft2.thePlayer, 1.0F);
               Vec3 vec32 = minecraft2.thePlayer.getLook(1.0F);
               double amount;
               double amount2;
               double amount3;
               if (saveGizmoActive) {
                  double[] doubleArray = getSaveGizmoCenter();
                  amount = doubleArray[0];
                  amount2 = doubleArray[1];
                  amount3 = doubleArray[2];
                  grabStartX = ClientProxy.pointA.x;
                  grabStartY = ClientProxy.pointA.y;
                  grabStartZ = ClientProxy.pointA.z;
                  grabStartBX = ClientProxy.pointB.x;
                  grabStartBY = ClientProxy.pointB.y;
                  grabStartBZ = ClientProxy.pointB.z;
               } else if (editorGizmoActive) {
                  SchematicEditorState.SceneItem sceneItem = SchematicEditorState.getSelected();
                  double[] doubleArray2 = getEditorGizmoCenter(sceneItem);
                  amount = doubleArray2[0];
                  amount2 = doubleArray2[1];
                  amount3 = doubleArray2[2];
                  if (SchematicEditorState.arrayStepGizmo) {
                     grabStartX = sceneItem.stepX;
                     grabStartY = sceneItem.stepY;
                     grabStartZ = sceneItem.stepZ;
                  } else {
                     grabStartX = sceneItem.x;
                     grabStartY = sceneItem.y;
                     grabStartZ = sceneItem.z;
                  }
               } else {
                  amount = schematicWorld.position.x + schematicWorld.getWidth() * 0.5;
                  amount2 = schematicWorld.position.y + schematicWorld.getHeight() * 0.5;
                  amount3 = schematicWorld.position.z + schematicWorld.getLength() * 0.5;
                  grabStartX = schematicWorld.position.x;
                  grabStartY = schematicWorld.position.y;
                  grabStartZ = schematicWorld.position.z;
               }

               grabDist = Math.max(
                  2.0,
                  Math.sqrt(
                     (amount - vec3.xCoord) * (amount - vec3.xCoord)
                        + (amount2 - vec3.yCoord) * (amount2 - vec3.yCoord)
                        + (amount3 - vec3.zCoord) * (amount3 - vec3.zCoord)
                  )
               );
               grabStartHitX = vec3.xCoord + vec32.xCoord * grabDist;
               grabStartHitY = vec3.yCoord + vec32.yCoord * grabDist;
               grabStartHitZ = vec3.zCoord + vec32.zCoord * grabDist;
               mouseEvent.setCanceled(true);
            } else {
               if (!saveGizmoActive && !editorGizmoActive && mouseEvent.buttonstate && mouseEvent.button == 1 && hoveredHandle >= 1 && hoveredHandle <= 6) {
                  int value2 = hoveredHandle <= 2 ? 1 : (hoveredHandle <= 4 ? 2 : 3);
                  ForgeDirection forgeDirection = value2 == 1 ? ForgeDirection.EAST : (value2 == 2 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                  schematicWorld.rotate(forgeDirection);
                  GuiStyledControl.recordTransform(schematicWorld, value2 == 1 ? "RX" : (value2 == 2 ? "RY" : "RZ"));
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
                  SchematicPrinter.INSTANCE.refresh();
                  minecraft2.thePlayer.addChatMessage(new ChatComponentText("§d[Гізмо]§f Повернуто навколо осі §e" + (value2 == 1 ? "X" : (value2 == 2 ? "Y" : "Z"))));
                  mouseEvent.setCanceled(true);
               }
            }
         }
      }
   }

   private static void stepHandle(SchematicWorld schematicWorld, int value, int value2) {
      if (value == 1) {
         schematicWorld.position.x += value2;
      } else if (value == 2) {
         schematicWorld.position.x -= value2;
      } else if (value == 3) {
         schematicWorld.position.y += value2;
      } else if (value == 4) {
         schematicWorld.position.y -= value2;
      } else if (value == 5) {
         schematicWorld.position.z += value2;
      } else if (value == 6) {
         schematicWorld.position.z -= value2;
      }

      RendererSchematicGlobal.INSTANCE.refresh();
      SchematicPrinter.INSTANCE.refresh();
   }

   private static void stepSaveHandle(int value, int value2) {
      int value3 = value == 1 ? value2 : (value == 2 ? -value2 : 0);
      int value4 = value == 3 ? value2 : (value == 4 ? -value2 : 0);
      int value5 = value == 5 ? value2 : (value == 6 ? -value2 : 0);
      int value6 = ClientStatusCache.saveGizmoTarget;
      if (value6 == 1 || value6 == 3) {
         ClientProxy.pointA.x += value3;
         ClientProxy.pointA.y += value4;
         ClientProxy.pointA.z += value5;
      }

      if (value6 == 2 || value6 == 3) {
         ClientProxy.pointB.x += value3;
         ClientProxy.pointB.y += value4;
         ClientProxy.pointB.z += value5;
      }

      ClientProxy.updatePoints();
   }
}
