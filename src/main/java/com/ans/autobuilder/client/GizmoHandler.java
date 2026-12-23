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

   private static double[] getEditorGizmoCenter(SchematicEditorState.SceneItem var0) {
      return SchematicEditorState.arrayStepGizmo
         ? new double[]{var0.x + var0.stepX + var0.width * 0.5, var0.y + var0.stepY + var0.height * 0.5, var0.z + var0.stepZ + var0.length * 0.5}
         : new double[]{var0.x + var0.width * 0.5, var0.y + var0.height * 0.5, var0.z + var0.length * 0.5};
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
      int var0 = ClientStatusCache.saveGizmoTarget;
      if (var0 == 1) {
         return new double[]{ClientProxy.pointA.x + 0.5, ClientProxy.pointA.y + 0.5, ClientProxy.pointA.z + 0.5};
      } else if (var0 == 2) {
         return new double[]{ClientProxy.pointB.x + 0.5, ClientProxy.pointB.y + 0.5, ClientProxy.pointB.z + 0.5};
      } else {
         Vector3i var1 = ClientProxy.pointMin;
         Vector3i var2 = ClientProxy.pointMax;
         return new double[]{(var1.x + var2.x + 1) * 0.5, (var1.y + var2.y + 1) * 0.5, (var1.z + var2.z + 1) * 0.5};
      }
   }

   public static void renderGizmo(float var0) {
      boolean var1 = isSaveGizmoActive();
      boolean var2 = isEditorGizmoActive();
      SchematicWorld var3 = ClientProxy.schematic;
      boolean var4 = !var1 && !var2 && !SchematicEditorState.blockEditMode && ClientStatusCache.gizmoEnabled && var3 != null;
      if (!var1 && !var2 && !var4) {
         draggingHandle = 0;
      } else {
         Minecraft var5 = Minecraft.func_71410_x();
         EntityClientPlayerMP var6 = var5.field_71439_g;
         if (var6 != null) {
            double var7 = var6.field_70142_S + (var6.field_70165_t - var6.field_70142_S) * var0;
            double var9 = var6.field_70137_T + (var6.field_70163_u - var6.field_70137_T) * var0;
            double var11 = var6.field_70136_U + (var6.field_70161_v - var6.field_70136_U) * var0;
            double var13;
            double var15;
            double var17;
            if (var1) {
               double[] var19 = getSaveGizmoCenter();
               var13 = var19[0];
               var15 = var19[1];
               var17 = var19[2];
            } else if (var2) {
               double[] var28 = getEditorGizmoCenter(SchematicEditorState.getSelected());
               var13 = var28[0];
               var15 = var28[1];
               var17 = var28[2];
            } else {
               var13 = var3.position.x + var3.getWidth() * 0.5;
               var15 = var3.position.y + var3.func_72800_K() * 0.5;
               var17 = var3.position.z + var3.getLength() * 0.5;
            }

            double var29 = Math.sqrt((var13 - var7) * (var13 - var7) + (var15 - var9) * (var15 - var9) + (var17 - var11) * (var17 - var11));
            double var21 = var1 ? Math.max(2.0, Math.min(12.0, var29 * 0.22)) : Math.max(3.0, Math.min(18.0, var29 * 0.25));
            if (var5.field_71462_r == null) {
               if (draggingHandle != 0) {
                  if (!Mouse.isButtonDown(0)) {
                     if (!draggedMoved && draggingHandle >= 1 && draggingHandle <= 6) {
                        if (draggingSaveMode) {
                           stepSaveHandle(draggingHandle, 1);
                        } else if (draggingEditorMode) {
                           stepEditorHandle(draggingHandle, 1);
                        } else if (var3 != null) {
                           stepHandle(var3, draggingHandle, 1);
                        }
                     }

                     if (draggingEditorMode && draggedMoved) {
                        SchematicEditorState.syncToActiveHologram();
                     }

                     draggingHandle = 0;
                     draggedMoved = false;
                  } else if (draggingSaveMode) {
                     updateSaveDrag(var6, var0);
                     double[] var23 = getSaveGizmoCenter();
                     var13 = var23[0];
                     var15 = var23[1];
                     var17 = var23[2];
                  } else if (draggingEditorMode) {
                     SchematicEditorState.SceneItem var30 = SchematicEditorState.getSelected();
                     if (var30 != null) {
                        updateEditorDrag(var6, var0, var30);
                        double[] var24 = getEditorGizmoCenter(var30);
                        var13 = var24[0];
                        var15 = var24[1];
                        var17 = var24[2];
                     }
                  } else if (var3 != null) {
                     updateDrag(var6, var0, var3);
                     var13 = var3.position.x + var3.getWidth() * 0.5;
                     var15 = var3.position.y + var3.func_72800_K() * 0.5;
                     var17 = var3.position.z + var3.getLength() * 0.5;
                  }
               } else {
                  updateHoveredHandle(var6, var0, var13, var15, var17, var21);
               }
            } else {
               draggingHandle = 0;
            }

            int var31 = draggingHandle != 0 ? draggingHandle : hoveredHandle;
            GL11.glPushMatrix();
            GL11.glTranslated(-var7, -var9, -var11);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            if (var1) {
               Vector3i var32 = ClientProxy.pointMin;
               Vector3i var25 = ClientProxy.pointMax;
               GL11.glLineWidth(2.0F);
               drawBox(var32.x, var32.y, var32.z, var25.x + 1.0, var25.y + 1.0, var25.z + 1.0, 0.78F, 0.45F, 1.0F, 0.85F);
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
            Tessellator var33 = Tessellator.field_78398_a;
            drawAxisLine(var33, var13, var15, var17, var13 + var21, var15, var17, 1.0F, var31 == 1 ? 0.9F : 0.2F, 0.2F, var31 == 1 ? 1.0F : 0.85F);
            drawCube(var13 + var21, var15, var17, var31 == 1 ? 0.42 : 0.28, 1.0F, var31 == 1 ? 0.9F : 0.2F, 0.2F, 0.95F);
            drawAxisLine(var33, var13, var15, var17, var13 - var21, var15, var17, 0.85F, var31 == 2 ? 0.9F : 0.15F, 0.15F, var31 == 2 ? 1.0F : 0.65F);
            drawCube(var13 - var21, var15, var17, var31 == 2 ? 0.42 : 0.26, 0.85F, var31 == 2 ? 0.9F : 0.15F, 0.15F, 0.85F);
            drawAxisLine(var33, var13, var15, var17, var13, var15 + var21, var17, var31 == 3 ? 0.9F : 0.2F, 1.0F, 0.2F, var31 == 3 ? 1.0F : 0.85F);
            drawCube(var13, var15 + var21, var17, var31 == 3 ? 0.42 : 0.28, var31 == 3 ? 0.9F : 0.2F, 1.0F, 0.2F, 0.95F);
            drawAxisLine(var33, var13, var15, var17, var13, var15 - var21, var17, var31 == 4 ? 0.9F : 0.15F, 0.85F, 0.15F, var31 == 4 ? 1.0F : 0.65F);
            drawCube(var13, var15 - var21, var17, var31 == 4 ? 0.42 : 0.26, var31 == 4 ? 0.9F : 0.15F, 0.85F, 0.15F, 0.85F);
            drawAxisLine(var33, var13, var15, var17, var13, var15, var17 + var21, 0.2F, var31 == 5 ? 0.9F : 0.4F, 1.0F, var31 == 5 ? 1.0F : 0.85F);
            drawCube(var13, var15, var17 + var21, var31 == 5 ? 0.42 : 0.28, 0.2F, var31 == 5 ? 0.9F : 0.4F, 1.0F, 0.95F);
            drawAxisLine(var33, var13, var15, var17, var13, var15, var17 - var21, 0.15F, var31 == 6 ? 0.9F : 0.35F, 0.85F, var31 == 6 ? 1.0F : 0.65F);
            drawCube(var13, var15, var17 - var21, var31 == 6 ? 0.42 : 0.26, 0.15F, var31 == 6 ? 0.9F : 0.35F, 0.85F, 0.85F);
            float var34 = 1.0F;
            float var26 = 0.85F;
            float var27 = 0.15F;
            if (var1) {
               if (ClientStatusCache.saveGizmoTarget == 1) {
                  var34 = 1.0F;
                  var26 = 0.45F;
                  var27 = 0.25F;
               } else if (ClientStatusCache.saveGizmoTarget == 2) {
                  var34 = 0.35F;
                  var26 = 0.75F;
                  var27 = 1.0F;
               }
            }

            drawCube(var13, var15, var17, var31 == 7 ? 0.6 : 0.45, var34, var31 == 7 ? 1.0F : var26, var31 == 7 ? 0.6F : var27, 1.0F);
            GL11.glLineWidth(1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(2929);
            GL11.glEnable(3553);
            GL11.glPopMatrix();
         }
      }
   }

   private static void drawAxisLine(
      Tessellator var0, double var1, double var3, double var5, double var7, double var9, double var11, float var13, float var14, float var15, float var16
   ) {
      var0.func_78371_b(1);
      var0.func_78369_a(var13, var14, var15, var16);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78381_a();
   }

   private static void drawCube(double var0, double var2, double var4, double var6, float var8, float var9, float var10, float var11) {
      drawBox(var0 - var6, var2 - var6, var4 - var6, var0 + var6, var2 + var6, var4 + var6, var8, var9, var10, var11);
   }

   private static void drawBox(
      double var0, double var2, double var4, double var6, double var8, double var10, float var12, float var13, float var14, float var15
   ) {
      Tessellator var16 = Tessellator.field_78398_a;
      var16.func_78371_b(1);
      var16.func_78369_a(var12, var13, var14, var15);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78381_a();
   }

   private static Vec3 getEyePos(EntityPlayer var0, float var1) {
      return Vec3.func_72443_a(
         var0.field_70142_S + (var0.field_70165_t - var0.field_70142_S) * var1,
         var0.field_70137_T + (var0.field_70163_u - var0.field_70137_T) * var1 + var0.func_70047_e(),
         var0.field_70136_U + (var0.field_70161_v - var0.field_70136_U) * var1
      );
   }

   private static void updateHoveredHandle(EntityPlayer var0, float var1, double var2, double var4, double var6, double var8) {
      Vec3 var10 = getEyePos(var0, var1);
      Vec3 var11 = var0.func_70676_i(var1);
      double var12 = distRayToPoint(var10, var11, var2, var4, var6);
      if (var12 < 1.35) {
         hoveredHandle = 7;
      } else {
         double var14 = 1.6;
         int var16 = 0;
         double[] var17 = new double[]{
            distRayToSegment(var10, var11, var2, var4, var6, var2 + var8, var4, var6),
            distRayToSegment(var10, var11, var2, var4, var6, var2 - var8, var4, var6),
            distRayToSegment(var10, var11, var2, var4, var6, var2, var4 + var8, var6),
            distRayToSegment(var10, var11, var2, var4, var6, var2, var4 - var8, var6),
            distRayToSegment(var10, var11, var2, var4, var6, var2, var4, var6 + var8),
            distRayToSegment(var10, var11, var2, var4, var6, var2, var4, var6 - var8)
         };

         for (int var18 = 0; var18 < var17.length; var18++) {
            if (var17[var18] < var14) {
               var14 = var17[var18];
               var16 = var18 + 1;
            }
         }

         hoveredHandle = var16;
      }
   }

   private static double distRayToPoint(Vec3 var0, Vec3 var1, double var2, double var4, double var6) {
      double var8 = var2 - var0.field_72450_a;
      double var10 = var4 - var0.field_72448_b;
      double var12 = var6 - var0.field_72449_c;
      double var14 = var8 * var1.field_72450_a + var10 * var1.field_72448_b + var12 * var1.field_72449_c;
      if (var14 < 0.0) {
         return Double.MAX_VALUE;
      } else {
         double var16 = var0.field_72450_a + var1.field_72450_a * var14;
         double var18 = var0.field_72448_b + var1.field_72448_b * var14;
         double var20 = var0.field_72449_c + var1.field_72449_c * var14;
         return Math.sqrt((var2 - var16) * (var2 - var16) + (var4 - var18) * (var4 - var18) + (var6 - var20) * (var6 - var20));
      }
   }

   private static double distRayToSegment(Vec3 var0, Vec3 var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      double var14 = Double.MAX_VALUE;

      for (int var16 = 2; var16 <= 10; var16++) {
         double var17 = var16 / 10.0;
         double var19 = distRayToPoint(var0, var1, var2 + (var8 - var2) * var17, var4 + (var10 - var4) * var17, var6 + (var12 - var6) * var17);
         if (var19 < var14) {
            var14 = var19;
         }
      }

      return var14;
   }

   private static void updateDrag(EntityPlayer var0, float var1, SchematicWorld var2) {
      Vec3 var3 = getEyePos(var0, var1);
      Vec3 var4 = var0.func_70676_i(var1);
      double var5 = var3.field_72450_a + var4.field_72450_a * grabDist;
      double var7 = var3.field_72448_b + var4.field_72448_b * grabDist;
      double var9 = var3.field_72449_c + var4.field_72449_c * grabDist;
      int var11 = (int)Math.round(var5 - grabStartHitX);
      int var12 = (int)Math.round(var7 - grabStartHitY);
      int var13 = (int)Math.round(var9 - grabStartHitZ);
      int var14 = var2.position.x;
      int var15 = var2.position.y;
      int var16 = var2.position.z;
      if (draggingHandle == 7) {
         var14 = grabStartX + var11;
         var15 = grabStartY + var12;
         var16 = grabStartZ + var13;
      } else if (draggingHandle == 1 || draggingHandle == 2) {
         var14 = grabStartX + var11;
      } else if (draggingHandle == 3 || draggingHandle == 4) {
         var15 = grabStartY + var12;
      } else if (draggingHandle == 5 || draggingHandle == 6) {
         var16 = grabStartZ + var13;
      }

      if (var14 != var2.position.x || var15 != var2.position.y || var16 != var2.position.z) {
         var2.position.x = var14;
         var2.position.y = var15;
         var2.position.z = var16;
         draggedMoved = true;
         RendererSchematicGlobal.INSTANCE.refresh();
         SchematicPrinter.INSTANCE.refresh();
      }
   }

   private static void updateSaveDrag(EntityPlayer var0, float var1) {
      Vec3 var2 = getEyePos(var0, var1);
      Vec3 var3 = var0.func_70676_i(var1);
      double var4 = var2.field_72450_a + var3.field_72450_a * grabDist;
      double var6 = var2.field_72448_b + var3.field_72448_b * grabDist;
      double var8 = var2.field_72449_c + var3.field_72449_c * grabDist;
      int var10 = (int)Math.round(var4 - grabStartHitX);
      int var11 = (int)Math.round(var6 - grabStartHitY);
      int var12 = (int)Math.round(var8 - grabStartHitZ);
      int var13 = draggingHandle != 7 && draggingHandle != 1 && draggingHandle != 2 ? 0 : var10;
      int var14 = draggingHandle != 7 && draggingHandle != 3 && draggingHandle != 4 ? 0 : var11;
      int var15 = draggingHandle != 7 && draggingHandle != 5 && draggingHandle != 6 ? 0 : var12;
      int var16 = ClientStatusCache.saveGizmoTarget;
      boolean var17 = false;
      if (var16 == 1) {
         int var18 = grabStartX + var13;
         int var19 = grabStartY + var14;
         int var20 = grabStartZ + var15;
         if (var18 != ClientProxy.pointA.x || var19 != ClientProxy.pointA.y || var20 != ClientProxy.pointA.z) {
            ClientProxy.pointA.set(var18, var19, var20);
            var17 = true;
         }
      } else if (var16 == 2) {
         int var24 = grabStartBX + var13;
         int var26 = grabStartBY + var14;
         int var28 = grabStartBZ + var15;
         if (var24 != ClientProxy.pointB.x || var26 != ClientProxy.pointB.y || var28 != ClientProxy.pointB.z) {
            ClientProxy.pointB.set(var24, var26, var28);
            var17 = true;
         }
      } else if (var16 == 3) {
         int var25 = grabStartX + var13;
         int var27 = grabStartY + var14;
         int var29 = grabStartZ + var15;
         int var21 = grabStartBX + var13;
         int var22 = grabStartBY + var14;
         int var23 = grabStartBZ + var15;
         if (var25 != ClientProxy.pointA.x || var27 != ClientProxy.pointA.y || var29 != ClientProxy.pointA.z) {
            ClientProxy.pointA.set(var25, var27, var29);
            ClientProxy.pointB.set(var21, var22, var23);
            var17 = true;
         }
      }

      if (var17) {
         draggedMoved = true;
         ClientProxy.updatePoints();
      }
   }

   private static void updateEditorDrag(EntityPlayer var0, float var1, SchematicEditorState.SceneItem var2) {
      Vec3 var3 = getEyePos(var0, var1);
      Vec3 var4 = var0.func_70676_i(var1);
      double var5 = var3.field_72450_a + var4.field_72450_a * grabDist;
      double var7 = var3.field_72448_b + var4.field_72448_b * grabDist;
      double var9 = var3.field_72449_c + var4.field_72449_c * grabDist;
      int var11 = (int)Math.round(var5 - grabStartHitX);
      int var12 = (int)Math.round(var7 - grabStartHitY);
      int var13 = (int)Math.round(var9 - grabStartHitZ);
      int var14 = draggingHandle != 7 && draggingHandle != 1 && draggingHandle != 2 ? 0 : var11;
      int var15 = draggingHandle != 7 && draggingHandle != 3 && draggingHandle != 4 ? 0 : var12;
      int var16 = draggingHandle != 7 && draggingHandle != 5 && draggingHandle != 6 ? 0 : var13;
      if (SchematicEditorState.arrayStepGizmo) {
         int var17 = grabStartX + var14;
         int var18 = grabStartY + var15;
         int var19 = grabStartZ + var16;
         if (var17 != var2.stepX || var18 != var2.stepY || var19 != var2.stepZ) {
            var2.stepX = var17;
            var2.stepY = var18;
            var2.stepZ = var19;
            draggedMoved = true;
         }
      } else {
         int var20 = grabStartX + var14;
         int var21 = grabStartY + var15;
         int var22 = grabStartZ + var16;
         if (var20 != var2.x || var21 != var2.y || var22 != var2.z) {
            var2.x = var20;
            var2.y = var21;
            var2.z = var22;
            draggedMoved = true;
         }
      }
   }

   private static void stepEditorHandle(int var0, int var1) {
      SchematicEditorState.SceneItem var2 = SchematicEditorState.getSelected();
      if (var2 != null) {
         int var3 = var0 == 1 ? var1 : (var0 == 2 ? -var1 : 0);
         int var4 = var0 == 3 ? var1 : (var0 == 4 ? -var1 : 0);
         int var5 = var0 == 5 ? var1 : (var0 == 6 ? -var1 : 0);
         if (SchematicEditorState.arrayStepGizmo) {
            var2.stepX += var3;
            var2.stepY += var4;
            var2.stepZ += var5;
         } else {
            var2.x += var3;
            var2.y += var4;
            var2.z += var5;
         }

         SchematicEditorState.syncToActiveHologram();
      }
   }

   public static void handleMouse(MouseEvent var0) {
      boolean var1 = isSaveGizmoActive();
      boolean var2 = isEditorGizmoActive();
      SchematicWorld var3 = ClientProxy.schematic;
      boolean var4 = !var1 && !var2 && !SchematicEditorState.blockEditMode && ClientStatusCache.gizmoEnabled && var3 != null;
      if (var1 || var2 || var4) {
         Minecraft var5 = Minecraft.func_71410_x();
         if (var5.field_71462_r == null && var5.field_71439_g != null) {
            if (var0.dwheel != 0 && hoveredHandle >= 1 && hoveredHandle <= 6) {
               int var17 = var0.dwheel > 0 ? 1 : -1;
               if (var1) {
                  stepSaveHandle(hoveredHandle, var17);
               } else if (var2) {
                  stepEditorHandle(hoveredHandle, var17);
               } else {
                  stepHandle(var3, hoveredHandle, var17);
               }

               var0.setCanceled(true);
            } else if (var0.buttonstate && var0.button == 0 && hoveredHandle != 0) {
               draggingHandle = hoveredHandle;
               draggingSaveMode = var1;
               draggingEditorMode = var2;
               draggedMoved = false;
               Vec3 var16 = getEyePos(var5.field_71439_g, 1.0F);
               Vec3 var18 = var5.field_71439_g.func_70676_i(1.0F);
               double var8;
               double var10;
               double var12;
               if (var1) {
                  double[] var14 = getSaveGizmoCenter();
                  var8 = var14[0];
                  var10 = var14[1];
                  var12 = var14[2];
                  grabStartX = ClientProxy.pointA.x;
                  grabStartY = ClientProxy.pointA.y;
                  grabStartZ = ClientProxy.pointA.z;
                  grabStartBX = ClientProxy.pointB.x;
                  grabStartBY = ClientProxy.pointB.y;
                  grabStartBZ = ClientProxy.pointB.z;
               } else if (var2) {
                  SchematicEditorState.SceneItem var19 = SchematicEditorState.getSelected();
                  double[] var15 = getEditorGizmoCenter(var19);
                  var8 = var15[0];
                  var10 = var15[1];
                  var12 = var15[2];
                  if (SchematicEditorState.arrayStepGizmo) {
                     grabStartX = var19.stepX;
                     grabStartY = var19.stepY;
                     grabStartZ = var19.stepZ;
                  } else {
                     grabStartX = var19.x;
                     grabStartY = var19.y;
                     grabStartZ = var19.z;
                  }
               } else {
                  var8 = var3.position.x + var3.getWidth() * 0.5;
                  var10 = var3.position.y + var3.func_72800_K() * 0.5;
                  var12 = var3.position.z + var3.getLength() * 0.5;
                  grabStartX = var3.position.x;
                  grabStartY = var3.position.y;
                  grabStartZ = var3.position.z;
               }

               grabDist = Math.max(
                  2.0,
                  Math.sqrt(
                     (var8 - var16.field_72450_a) * (var8 - var16.field_72450_a)
                        + (var10 - var16.field_72448_b) * (var10 - var16.field_72448_b)
                        + (var12 - var16.field_72449_c) * (var12 - var16.field_72449_c)
                  )
               );
               grabStartHitX = var16.field_72450_a + var18.field_72450_a * grabDist;
               grabStartHitY = var16.field_72448_b + var18.field_72448_b * grabDist;
               grabStartHitZ = var16.field_72449_c + var18.field_72449_c * grabDist;
               var0.setCanceled(true);
            } else {
               if (!var1 && !var2 && var0.buttonstate && var0.button == 1 && hoveredHandle >= 1 && hoveredHandle <= 6) {
                  int var6 = hoveredHandle <= 2 ? 1 : (hoveredHandle <= 4 ? 2 : 3);
                  ForgeDirection var7 = var6 == 1 ? ForgeDirection.EAST : (var6 == 2 ? ForgeDirection.UP : ForgeDirection.SOUTH);
                  var3.rotate(var7);
                  GuiStyledControl.recordTransform(var3, var6 == 1 ? "RX" : (var6 == 2 ? "RY" : "RZ"));
                  RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var3);
                  SchematicPrinter.INSTANCE.refresh();
                  var5.field_71439_g.func_145747_a(new ChatComponentText("§d[Гізмо]§f Повернуто навколо осі §e" + (var6 == 1 ? "X" : (var6 == 2 ? "Y" : "Z"))));
                  var0.setCanceled(true);
               }
            }
         }
      }
   }

   private static void stepHandle(SchematicWorld var0, int var1, int var2) {
      if (var1 == 1) {
         var0.position.x += var2;
      } else if (var1 == 2) {
         var0.position.x -= var2;
      } else if (var1 == 3) {
         var0.position.y += var2;
      } else if (var1 == 4) {
         var0.position.y -= var2;
      } else if (var1 == 5) {
         var0.position.z += var2;
      } else if (var1 == 6) {
         var0.position.z -= var2;
      }

      RendererSchematicGlobal.INSTANCE.refresh();
      SchematicPrinter.INSTANCE.refresh();
   }

   private static void stepSaveHandle(int var0, int var1) {
      int var2 = var0 == 1 ? var1 : (var0 == 2 ? -var1 : 0);
      int var3 = var0 == 3 ? var1 : (var0 == 4 ? -var1 : 0);
      int var4 = var0 == 5 ? var1 : (var0 == 6 ? -var1 : 0);
      int var5 = ClientStatusCache.saveGizmoTarget;
      if (var5 == 1 || var5 == 3) {
         ClientProxy.pointA.x += var2;
         ClientProxy.pointA.y += var3;
         ClientProxy.pointA.z += var4;
      }

      if (var5 == 2 || var5 == 3) {
         ClientProxy.pointB.x += var2;
         ClientProxy.pointB.y += var3;
         ClientProxy.pointB.z += var4;
      }

      ClientProxy.updatePoints();
   }
}
