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

   public static void renderAll(float var0) {
      Minecraft var1 = Minecraft.func_71410_x();
      EntityClientPlayerMP var2 = var1.field_71439_g;
      if (var2 != null && var1.field_71441_e != null) {
         double var3 = var2.field_70142_S + (var2.field_70165_t - var2.field_70142_S) * var0;
         double var5 = var2.field_70137_T + (var2.field_70163_u - var2.field_70137_T) * var0;
         double var7 = var2.field_70136_U + (var2.field_70161_v - var2.field_70136_U) * var0;
         renderEditorScene(var1, var2, var0, var3, var5, var7);
         renderHologramOverlays(var1, var3, var5, var7);
      }
   }

   private static void renderEditorScene(Minecraft var0, EntityPlayer var1, float var2, double var3, double var5, double var7) {
      if (SchematicEditorState.editorMode && !SchematicEditorState.sceneItems.isEmpty()) {
         Vec3 var9 = Vec3.func_72443_a(var3, var5 + var1.func_70047_e(), var7);
         Vec3 var10 = var1.func_70676_i(var2);
         if (SchematicEditorState.blockEditMode && var0.field_71462_r == null) {
            hoveredBlockHit = SchematicEditorState.raycastSchematicBlock(
               var9.field_72450_a, var9.field_72448_b, var9.field_72449_c, var10.field_72450_a, var10.field_72448_b, var10.field_72449_c, 28.0
            );
         } else {
            hoveredBlockHit = null;
         }

         hoveredSceneItemIdx = -1;
         double var11 = 1.8;

         for (int var13 = 0; var13 < SchematicEditorState.sceneItems.size(); var13++) {
            SchematicEditorState.SceneItem var14 = SchematicEditorState.sceneItems.get(var13);
            double var15 = var14.x + var14.width * 0.5;
            double var17 = var14.y + var14.height + 1.8;
            double var19 = var14.z + var14.length * 0.5;
            double var21 = distRayToPoint(var9, var10, var15, var17, var19);
            if (var21 < var11) {
               var11 = var21;
               hoveredSceneItemIdx = var13;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslated(-var3, -var5, -var7);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);

         for (int var29 = 0; var29 < SchematicEditorState.sceneItems.size(); var29++) {
            SchematicEditorState.SceneItem var32 = SchematicEditorState.sceneItems.get(var29);
            boolean var35 = var29 == SchematicEditorState.selectedIndex;
            boolean var16 = var29 == hoveredSceneItemIdx;

            for (int var39 = 0; var39 < Math.max(1, var32.countX); var39++) {
               for (int var18 = 0; var18 < Math.max(1, var32.countY); var18++) {
                  for (int var42 = 0; var42 < Math.max(1, var32.countZ); var42++) {
                     boolean var20 = var39 == 0 && var18 == 0 && var42 == 0;
                     double var45 = var32.x + var39 * var32.stepX;
                     double var23 = var32.y + var18 * var32.stepY;
                     double var25 = var32.z + var42 * var32.stepZ;
                     GL11.glLineWidth(var35 && var20 ? 3.0F : 1.5F);
                     if (var20 && var35) {
                        drawWireBox(var45, var23, var25, var45 + var32.width, var23 + var32.height, var25 + var32.length, 1.0F, 0.85F, 0.2F, 0.95F);
                     } else if (var20) {
                        drawWireBox(var45, var23, var25, var45 + var32.width, var23 + var32.height, var25 + var32.length, 0.72F, 0.45F, 1.0F, 0.75F);
                     } else {
                        drawWireBox(var45, var23, var25, var45 + var32.width, var23 + var32.height, var25 + var32.length, 0.35F, 0.9F, 1.0F, 0.55F);
                     }
                  }
               }
            }

            double var40 = var32.x + var32.width * 0.5;
            double var43 = var32.y + var32.height + 1.8;
            double var46 = var32.z + var32.length * 0.5;
            double var47 = !var35 && !var16 ? 0.48 : 0.65;
            float var48 = var35 ? 1.0F : (var16 ? 1.0F : 0.78F);
            float var26 = var35 ? 0.82F : (var16 ? 0.95F : 0.38F);
            float var27 = var35 ? 0.15F : (var16 ? 0.45F : 1.0F);
            drawSolidBox(var40 - var47, var43 - var47, var46 - var47, var40 + var47, var43 + var47, var46 + var47, var48, var26, var27, var35 ? 0.92F : 0.75F);
            GL11.glLineWidth(2.0F);
            drawWireBox(var40 - var47, var43 - var47, var46 - var47, var40 + var47, var43 + var47, var46 + var47, 1.0F, 1.0F, 1.0F, 0.95F);
            GL11.glLineWidth(2.0F);
            Tessellator var28 = Tessellator.field_78398_a;
            var28.func_78371_b(1);
            var28.func_78369_a(var48, var26, var27, 0.85F);
            var28.func_78377_a(var40, var32.y + var32.height, var46);
            var28.func_78377_a(var40, var43 - var47, var46);
            var28.func_78381_a();
         }

         if (SchematicEditorState.blockEditMode && hoveredBlockHit != null) {
            int var30 = hoveredBlockHit[4];
            int var33 = hoveredBlockHit[5];
            int var36 = hoveredBlockHit[6];
            GL11.glLineWidth(3.0F);
            drawWireBox(var30 - 0.015, var33 - 0.015, var36 - 0.015, var30 + 1.015, var33 + 1.015, var36 + 1.015, 0.2F, 1.0F, 1.0F, 0.95F);
         }

         if (SchematicEditorState.hasPendingBlockEdit) {
            int var31 = SchematicEditorState.editWX;
            int var34 = SchematicEditorState.editWY;
            int var37 = SchematicEditorState.editWZ;
            GL11.glLineWidth(3.5F);
            drawWireBox(var31 - 0.025, var34 - 0.025, var37 - 0.025, var31 + 1.025, var34 + 1.025, var37 + 1.025, 0.3F, 1.0F, 0.35F, 1.0F);
            drawSolidBox(var31 - 0.01, var34 - 0.01, var37 - 0.01, var31 + 1.01, var34 + 1.01, var37 + 1.01, 0.2F, 1.0F, 0.3F, 0.16F);
            double var38 = var31 + 0.5;
            double var41 = var34 + 0.5;
            double var44 = var37 + 0.5;
            double var22 = 0.0;
            double var24 = 0.0;
            double var49 = 0.0;
            switch (SchematicEditorState.editFacing) {
               case 0:
                  var24 = -1.1;
                  break;
               case 1:
                  var24 = 1.1;
                  break;
               case 2:
                  var49 = -1.1;
                  break;
               case 3:
                  var49 = 1.1;
                  break;
               case 4:
                  var22 = -1.1;
                  break;
               case 5:
                  var22 = 1.1;
            }

            Tessellator var50 = Tessellator.field_78398_a;
            var50.func_78371_b(1);
            var50.func_78369_a(1.0F, 0.92F, 0.2F, 1.0F);
            var50.func_78377_a(var38, var41, var44);
            var50.func_78377_a(var38 + var22, var41 + var24, var44 + var49);
            var50.func_78381_a();
            drawSolidBox(
               var38 + var22 - 0.12,
               var41 + var24 - 0.12,
               var44 + var49 - 0.12,
               var38 + var22 + 0.12,
               var41 + var24 + 0.12,
               var44 + var49 + 0.12,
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

   private static void renderHologramOverlays(Minecraft var0, double var1, double var3, double var5) {
      SchematicWorld var7 = ClientProxy.schematic;
      if (var7 != null && var7.isRendering) {
         boolean var8 = SchematicEditorState.highlightBlockId >= 0;
         if (var8) {
            int var9 = var7.getWidth();
            int var10 = var7.func_72800_K();
            int var11 = var7.getLength();
            short var12 = 1024;
            int var13 = var7.position.x;
            int var14 = var7.position.y;
            int var15 = var7.position.z;
            boolean var16 = System.currentTimeMillis() / 220L % 2L == 0L;
            GL11.glPushMatrix();
            GL11.glTranslated(-var1, -var3, -var5);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glLineWidth(2.0F);
            int var17 = 0;

            for (int var18 = 0; var18 < var10 && var17 < 900; var18++) {
               if (!var7.isRenderingLayer || var7.renderingLayer == var18) {
                  int var19 = var14 + var18;
                  double var20 = var19 - var3;
                  if (!(var20 * var20 > var12)) {
                     for (int var22 = 0; var22 < var9 && var17 < 900; var22++) {
                        int var23 = var13 + var22;
                        double var24 = var23 - var1;
                        if (!(var24 * var24 + var20 * var20 > var12)) {
                           for (int var26 = 0; var26 < var11 && var17 < 900; var26++) {
                              int var27 = var15 + var26;
                              double var28 = var27 - var5;
                              if (!(var24 * var24 + var20 * var20 + var28 * var28 > var12)) {
                                 Block var30 = var7.func_147439_a(var22, var18, var26);
                                 int var31 = var7.func_72805_g(var22, var18, var26);
                                 boolean var32 = var30 == null || var30 == Blocks.field_150350_a;
                                 if (!var32
                                    && Block.func_149682_b(var30) == SchematicEditorState.highlightBlockId
                                    && (SchematicEditorState.highlightMeta < 0 || var31 == SchematicEditorState.highlightMeta)) {
                                    float var33 = var16 ? 0.95F : 0.45F;
                                    drawWireBox(var23 - 0.01, var19 - 0.01, var27 - 0.01, var23 + 1.01, var19 + 1.01, var27 + 1.01, 0.2F, 1.0F, 1.0F, var33);
                                    drawSolidBox(
                                       var23 + 0.02, var19 + 0.02, var27 + 0.02, var23 + 0.98, var19 + 0.98, var27 + 0.98, 0.2F, 0.95F, 1.0F, var33 * 0.28F
                                    );
                                    var17++;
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
      Minecraft var0 = Minecraft.func_71410_x();
      if (var0 != null && var0.field_71439_g != null) {
         EntityClientPlayerMP var1 = var0.field_71439_g;
         Vec3 var2 = Vec3.func_72443_a(var1.field_70165_t, var1.field_70163_u + var1.func_70047_e(), var1.field_70161_v);
         Vec3 var3 = var1.func_70676_i(1.0F);
         hoveredBlockHit = SchematicEditorState.raycastSchematicBlock(
            var2.field_72450_a, var2.field_72448_b, var2.field_72449_c, var3.field_72450_a, var3.field_72448_b, var3.field_72449_c, 28.0
         );
      } else {
         hoveredBlockHit = null;
      }
   }

   public static void handleMouse(MouseEvent var0) {
      if (SchematicEditorState.editorMode) {
         final Minecraft var1 = Minecraft.func_71410_x();
         if (var1.field_71462_r == null) {
            if (SchematicEditorState.blockEditMode) {
               if (hoveredBlockHit == null && var0.buttonstate && var0.button == 0) {
                  refreshHoveredBlockNow();
               }

               if (var0.dwheel != 0 && SchematicEditorState.hasPendingBlockEdit) {
                  SchematicEditorState.rotatePendingBlock(var0.dwheel > 0 ? 1 : -1);
                  var0.setCanceled(true);
                  return;
               }

               if (var0.buttonstate && (var0.button == 0 || var0.button == 1)) {
                  boolean var2 = SchematicEditorState.hasPendingBlockEdit
                     && hoveredBlockHit != null
                     && hoveredBlockHit[4] == SchematicEditorState.editWX
                     && hoveredBlockHit[5] == SchematicEditorState.editWY
                     && hoveredBlockHit[6] == SchematicEditorState.editWZ;
                  if (var0.button == 1 && SchematicEditorState.hasPendingBlockEdit) {
                     if (!var2 && hoveredBlockHit == null) {
                        String var7 = SchematicEditorState.editDisplayName;
                        String var8 = SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing);
                        SchematicEditorState.commitPendingBlockEdit();
                        if (var1.field_71439_g != null) {
                           var1.field_71439_g.func_145747_a(new ChatComponentText("§a[Заміна блока]§f Застосовано: §e" + var7 + " §7(" + var8 + ")"));
                        }
                     } else {
                        SchematicEditorState.rotatePendingBlock(1);
                        if (var1.field_71439_g != null) {
                           var1.field_71439_g
                              .func_145747_a(
                                 new ChatComponentText("§d[Заміна блока]§f Поворот: §e" + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing))
                              );
                        }
                     }

                     var0.setCanceled(true);
                     return;
                  }

                  if (var0.button == 0) {
                     if (var2) {
                        SchematicEditorState.rotatePendingBlock(1);
                        if (var1.field_71439_g != null) {
                           var1.field_71439_g
                              .func_145747_a(
                                 new ChatComponentText("§d[Заміна блока]§f Поворот: §e" + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing))
                              );
                        }

                        var0.setCanceled(true);
                        return;
                     }

                     if (hoveredBlockHit != null) {
                        if (SchematicEditorState.hasPendingBlockEdit) {
                           SchematicEditorState.commitPendingBlockEdit();
                        }

                        final int[] var6 = (int[])hoveredBlockHit.clone();
                        var1.func_147108_a(
                           new GuiRegistryBlockPicker(
                              null,
                              "Заміна блока в схемі (NEI)",
                              GuiRegistryBlockPicker.FilterMode.ALL,
                              "",
                              new GuiRegistryBlockPicker.Callback() {
                                 @Override
                                 public void onPicked(GuiRegistryBlockPicker.PickResult var1x) {
                                    SchematicEditorState.startPendingBlockEdit(
                                       var6[0], var6[1], var6[2], var6[3], var6[4], var6[5], var6[6], var1x.block, var1x.meta, var1x.gtMid, var1x.displayName
                                    );
                                    if (var1.field_71439_g != null) {
                                       var1.field_71439_g
                                          .func_145747_a(
                                             new ChatComponentText(
                                                "§d[Заміна блока]§f Встановлено §e"
                                                   + var1x.displayName
                                                   + " §7| Колесо/ПКМ/клік по блоку — поворот, клік повз — застосувати."
                                             )
                                          );
                                    }
                                 }
                              }
                           )
                        );
                        var0.setCanceled(true);
                        return;
                     }

                     if (SchematicEditorState.hasPendingBlockEdit) {
                        String var3 = SchematicEditorState.editDisplayName;
                        String var4 = SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing);
                        SchematicEditorState.commitPendingBlockEdit();
                        if (var1.field_71439_g != null) {
                           var1.field_71439_g.func_145747_a(new ChatComponentText("§a[Заміна блока]§f Застосовано: §e" + var3 + " §7(" + var4 + ")"));
                        }

                        var0.setCanceled(true);
                        return;
                     }

                     SchematicEditorState.blockEditMode = false;
                     if (var1.field_71439_g != null) {
                        var1.field_71439_g.func_145747_a(new ChatComponentText("§7[Заміна блока] Режим вимкнено."));
                     }

                     var0.setCanceled(true);
                     return;
                  }
               }
            }

            if (hoveredSceneItemIdx < 0) {
               if (var0.buttonstate
                  && var0.button == 0
                  && !var0.isCanceled()
                  && !SchematicEditorState.blockEditMode
                  && !SchematicEditorState.arrayStepGizmo
                  && !GizmoHandler.isDragging()
                  && !GizmoHandler.isHoveringHandle()) {
                  SchematicEditorState.exitEditorVisuals();
               }
            } else {
               if (var0.buttonstate && var0.button == 0) {
                  SchematicEditorState.commitPendingBlockEdit();
                  SchematicEditorState.selectedIndex = hoveredSceneItemIdx;
                  SchematicEditorState.blockEditMode = false;
                  SchematicEditorState.arrayStepGizmo = false;
                  ClientStatusCache.saveGizmoTarget = 0;
                  ClientStatusCache.gizmoEnabled = true;
                  SchematicEditorState.SceneItem var5 = SchematicEditorState.getSelected();
                  if (var5 != null && var1.field_71439_g != null) {
                     var1.field_71439_g.func_145747_a(new ChatComponentText("§d[Редактор]§f Виділено схему: §e" + var5.name + " §7(Гізмо готове)"));
                  }

                  var0.setCanceled(true);
               }
            }
         }
      }
   }

   private static float clamp(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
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

   private static void drawWireBox(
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

   private static void drawSolidBox(
      double var0, double var2, double var4, double var6, double var8, double var10, float var12, float var13, float var14, float var15
   ) {
      Tessellator var16 = Tessellator.field_78398_a;
      var16.func_78382_b();
      var16.func_78369_a(var12, var13, var14, var15);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var2, var10);
      var16.func_78377_a(var0, var8, var10);
      var16.func_78377_a(var0, var8, var4);
      var16.func_78377_a(var0, var2, var4);
      var16.func_78377_a(var6, var2, var4);
      var16.func_78377_a(var6, var8, var4);
      var16.func_78377_a(var6, var8, var10);
      var16.func_78377_a(var6, var2, var10);
      var16.func_78381_a();
   }
}
