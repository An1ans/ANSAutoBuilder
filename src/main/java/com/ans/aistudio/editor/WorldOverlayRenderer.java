package com.ans.aistudio.editor;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.core.StudioDocument;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public class WorldOverlayRenderer {
   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (StudioConfig.showWorldOverlay) {
         SchematicWorld var2 = ClientProxy.schematic;
         StudioDocument var3 = com.ans.aistudio.proxy.ClientProxy.getActiveDocument();
         if (var2 != null && var3 != null && var3.hasSelection) {
            EntityClientPlayerMP var4 = Minecraft.func_71410_x().field_71439_g;
            if (var4 != null) {
               double var5 = var4.field_70142_S + (var4.field_70165_t - var4.field_70142_S) * var1.partialTicks;
               double var7 = var4.field_70137_T + (var4.field_70163_u - var4.field_70137_T) * var1.partialTicks;
               double var9 = var4.field_70136_U + (var4.field_70161_v - var4.field_70136_U) * var1.partialTicks;
               double var11 = var2.position.x + var3.selMinX - var5;
               double var13 = var2.position.y + var3.selMinY - var7;
               double var15 = var2.position.z + var3.selMinZ - var9;
               double var17 = var3.selMaxX - var3.selMinX + 1;
               double var19 = var3.selMaxY - var3.selMinY + 1;
               double var21 = var3.selMaxZ - var3.selMinZ + 1;
               GL11.glPushAttrib(1048575);
               GL11.glPushMatrix();
               GL11.glTranslated(var11, var13, var15);
               GL11.glDisable(3553);
               GL11.glDisable(2896);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glLineWidth(2.0F);
               GL11.glColor4f(0.15F, 0.9F, 1.0F, 0.9F);
               GL11.glBegin(1);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(var17, 0.0, 0.0);
               GL11.glVertex3d(var17, 0.0, 0.0);
               GL11.glVertex3d(var17, 0.0, var21);
               GL11.glVertex3d(var17, 0.0, var21);
               GL11.glVertex3d(0.0, 0.0, var21);
               GL11.glVertex3d(0.0, 0.0, var21);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(0.0, var19, 0.0);
               GL11.glVertex3d(var17, var19, 0.0);
               GL11.glVertex3d(var17, var19, 0.0);
               GL11.glVertex3d(var17, var19, var21);
               GL11.glVertex3d(var17, var19, var21);
               GL11.glVertex3d(0.0, var19, var21);
               GL11.glVertex3d(0.0, var19, var21);
               GL11.glVertex3d(0.0, var19, 0.0);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(0.0, var19, 0.0);
               GL11.glVertex3d(var17, 0.0, 0.0);
               GL11.glVertex3d(var17, var19, 0.0);
               GL11.glVertex3d(var17, 0.0, var21);
               GL11.glVertex3d(var17, var19, var21);
               GL11.glVertex3d(0.0, 0.0, var21);
               GL11.glVertex3d(0.0, var19, var21);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPopAttrib();
            }
         }
      }
   }
}
