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
   public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
      if (StudioConfig.showWorldOverlay) {
         SchematicWorld schematic2 = ClientProxy.schematic;
         StudioDocument activeDocument = com.ans.aistudio.proxy.ClientProxy.getActiveDocument();
         if (schematic2 != null && activeDocument != null && activeDocument.hasSelection) {
            EntityClientPlayerMP thePlayer2 = Minecraft.getMinecraft().thePlayer;
            if (thePlayer2 != null) {
               double amount = thePlayer2.lastTickPosX + (thePlayer2.posX - thePlayer2.lastTickPosX) * renderWorldLastEvent.partialTicks;
               double amount2 = thePlayer2.lastTickPosY + (thePlayer2.posY - thePlayer2.lastTickPosY) * renderWorldLastEvent.partialTicks;
               double amount3 = thePlayer2.lastTickPosZ + (thePlayer2.posZ - thePlayer2.lastTickPosZ) * renderWorldLastEvent.partialTicks;
               double amount4 = schematic2.position.x + activeDocument.selMinX - amount;
               double amount5 = schematic2.position.y + activeDocument.selMinY - amount2;
               double amount6 = schematic2.position.z + activeDocument.selMinZ - amount3;
               double amount7 = activeDocument.selMaxX - activeDocument.selMinX + 1;
               double amount8 = activeDocument.selMaxY - activeDocument.selMinY + 1;
               double amount9 = activeDocument.selMaxZ - activeDocument.selMinZ + 1;
               GL11.glPushAttrib(1048575);
               GL11.glPushMatrix();
               GL11.glTranslated(amount4, amount5, amount6);
               GL11.glDisable(3553);
               GL11.glDisable(2896);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glLineWidth(2.0F);
               GL11.glColor4f(0.15F, 0.9F, 1.0F, 0.9F);
               GL11.glBegin(1);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(amount7, 0.0, 0.0);
               GL11.glVertex3d(amount7, 0.0, 0.0);
               GL11.glVertex3d(amount7, 0.0, amount9);
               GL11.glVertex3d(amount7, 0.0, amount9);
               GL11.glVertex3d(0.0, 0.0, amount9);
               GL11.glVertex3d(0.0, 0.0, amount9);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(0.0, amount8, 0.0);
               GL11.glVertex3d(amount7, amount8, 0.0);
               GL11.glVertex3d(amount7, amount8, 0.0);
               GL11.glVertex3d(amount7, amount8, amount9);
               GL11.glVertex3d(amount7, amount8, amount9);
               GL11.glVertex3d(0.0, amount8, amount9);
               GL11.glVertex3d(0.0, amount8, amount9);
               GL11.glVertex3d(0.0, amount8, 0.0);
               GL11.glVertex3d(0.0, 0.0, 0.0);
               GL11.glVertex3d(0.0, amount8, 0.0);
               GL11.glVertex3d(amount7, 0.0, 0.0);
               GL11.glVertex3d(amount7, amount8, 0.0);
               GL11.glVertex3d(amount7, 0.0, amount9);
               GL11.glVertex3d(amount7, amount8, amount9);
               GL11.glVertex3d(0.0, 0.0, amount9);
               GL11.glVertex3d(0.0, amount8, amount9);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPopAttrib();
            }
         }
      }
   }
}
