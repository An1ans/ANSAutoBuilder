package com.ans.autobuilder.client;

import com.ans.autobuilder.client.editor.EditorRenderer;
import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.BuilderHub;
import com.ans.autobuilder.client.gui.GuiMultiFormatLoad;
import com.ans.autobuilder.client.gui.GuiStyledMaterials;
import com.ans.autobuilder.client.gui.GuiStyledSave;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.network.ClientPublicCache;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketRequestStatus;
import com.github.lunatrius.schematica.client.gui.control.GuiSchematicControl;
import com.github.lunatrius.schematica.client.gui.control.GuiSchematicMaterials;
import com.github.lunatrius.schematica.client.gui.load.GuiSchematicLoad;
import com.github.lunatrius.schematica.client.gui.save.GuiSchematicSave;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ClientEventHandler {
   private static GuiStyledSave selecting;
   private static int selected;

   public static void beginSelection(GuiStyledSave screen) {
      Minecraft mc = Minecraft.func_71410_x();
      selected = 0;
      selecting = screen;
      ClientProxy.isRenderingGuide = true;
      mc.func_147108_a(null);
      mc.field_71439_g.func_145747_a(new net.minecraft.util.ChatComponentText("Порожня рука: ЛКМ — A, ПКМ — B. Після обох точок меню відкриється автоматично. Esc — скасувати."));
   }
   @SubscribeEvent
   public void onClientDisconnect(ClientDisconnectionFromServerEvent var1) {
      selecting = null; ClientStatusCache.reset();
      ClientPublicCache.reset();
      SchematicEditorState.resetOnDisconnect();
      MultiblockHighlighter.invalidate();
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent var1) {
      if (var1.gui != null) { selecting = null;
         Class var2 = var1.gui.getClass();
         if (ModConfig.useStyledMenu && var2 == GuiSchematicControl.class) {
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
            var1.gui = BuilderHub.open();
         } else if (var2 == GuiSchematicLoad.class) {
            var1.gui = new GuiMultiFormatLoad(null);
         } else if (ModConfig.useStyledMenu && var2 == GuiSchematicSave.class) {
            var1.gui = new GuiStyledSave(null);
         } else if (ModConfig.useStyledMenu && var2 == GuiSchematicMaterials.class) {
            var1.gui = new GuiStyledMaterials(null);
         }
      }
   }

   @SubscribeEvent
   public void onMouseInput(MouseEvent var1) {
      Minecraft mc = Minecraft.func_71410_x();
      if (selecting != null && mc.field_71462_r == null && mc.field_71439_g != null
            && mc.field_71439_g.func_71045_bC() == null && (var1.button == 0 || var1.button == 1) && var1.buttonstate) {
         var1.setCanceled(true);
         net.minecraft.util.MovingObjectPosition hit = mc.field_71476_x;
         if (hit == null || hit.field_72313_a != net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) return;
         boolean a = var1.button == 0;
         (a ? ClientProxy.pointA : ClientProxy.pointB).set(hit.field_72311_b, hit.field_72312_c, hit.field_72309_d);
         ClientProxy.updatePoints();
         selected |= a ? 1 : 2;
         mc.field_71439_g.func_145747_a(new net.minecraft.util.ChatComponentText((a ? "A " : "B ") + hit.field_72311_b + ", " + hit.field_72312_c + ", " + hit.field_72309_d));
         if (selected == 3) mc.func_147108_a(selecting);
         return;
      }
      if (var1.button == 0
         && var1.buttonstate
         && !SchematicEditorState.blockEditMode
         && ClientProxy.schematic != null
         && ClientProxy.schematic.isRendering
         && Minecraft.func_71410_x().field_71462_r == null
         && (Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157))) {
         SchematicEditorState.ensureInitializedFromActiveSchematic();
         SchematicEditorState.editorMode = true;
         SchematicEditorState.blockEditMode = true;
         EditorRenderer.refreshHoveredBlockNow();
      }

      if (!SchematicEditorState.blockEditMode) {
         GizmoHandler.handleMouse(var1);
      }

      if (!var1.isCanceled()) {
         EditorRenderer.handleMouse(var1);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      EditorRenderer.renderAll(var1.partialTicks);
      GizmoHandler.renderGizmo(var1.partialTicks);
      this.renderProblemBlockHighlight(var1.partialTicks);
      MultiblockHighlighter.renderWorld(var1.partialTicks);
   }

   private void renderProblemBlockHighlight(float var1) {
      if (ClientStatusCache.hasHighlight) {
         long var2 = System.currentTimeMillis();
         if (var2 > ClientStatusCache.highlightUntilMs) {
            ClientStatusCache.hasHighlight = false;
         } else {
            Minecraft var4 = Minecraft.func_71410_x();
            EntityClientPlayerMP var5 = var4.field_71439_g;
            if (var5 != null && var4.field_71441_e != null) {
               if (var4.field_71441_e.field_73011_w.field_76574_g == ClientStatusCache.highlightDim) {
                  boolean var6 = var2 / 250L % 2L == 0L;
                  float var7 = var6 ? 0.95F : 0.25F;
                  double var8 = var5.field_70142_S + (var5.field_70165_t - var5.field_70142_S) * var1;
                  double var10 = var5.field_70137_T + (var5.field_70163_u - var5.field_70137_T) * var1;
                  double var12 = var5.field_70136_U + (var5.field_70161_v - var5.field_70136_U) * var1;
                  double var14 = ClientStatusCache.highlightX - 0.02;
                  double var16 = ClientStatusCache.highlightY - 0.02;
                  double var18 = ClientStatusCache.highlightZ - 0.02;
                  double var20 = ClientStatusCache.highlightX + 1.02;
                  double var22 = ClientStatusCache.highlightY + 1.02;
                  double var24 = ClientStatusCache.highlightZ + 1.02;
                  GL11.glPushMatrix();
                  GL11.glTranslated(-var8, -var10, -var12);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2929);
                  GL11.glEnable(3042);
                  GL11.glBlendFunc(770, 771);
                  GL11.glLineWidth(3.5F);
                  Tessellator var26 = Tessellator.field_78398_a;
                  var26.func_78371_b(1);
                  var26.func_78369_a(1.0F, 0.12F, 0.12F, var7);
                  var26.func_78377_a(var14, var16, var18);
                  var26.func_78377_a(var20, var16, var18);
                  var26.func_78377_a(var20, var16, var18);
                  var26.func_78377_a(var20, var16, var24);
                  var26.func_78377_a(var20, var16, var24);
                  var26.func_78377_a(var14, var16, var24);
                  var26.func_78377_a(var14, var16, var24);
                  var26.func_78377_a(var14, var16, var18);
                  var26.func_78377_a(var14, var22, var18);
                  var26.func_78377_a(var20, var22, var18);
                  var26.func_78377_a(var20, var22, var18);
                  var26.func_78377_a(var20, var22, var24);
                  var26.func_78377_a(var20, var22, var24);
                  var26.func_78377_a(var14, var22, var24);
                  var26.func_78377_a(var14, var22, var24);
                  var26.func_78377_a(var14, var22, var18);
                  var26.func_78377_a(var14, var16, var18);
                  var26.func_78377_a(var14, var22, var18);
                  var26.func_78377_a(var20, var16, var18);
                  var26.func_78377_a(var20, var22, var18);
                  var26.func_78377_a(var20, var16, var24);
                  var26.func_78377_a(var20, var22, var24);
                  var26.func_78377_a(var14, var16, var24);
                  var26.func_78377_a(var14, var22, var24);
                  var26.func_78381_a();
                  GL11.glLineWidth(1.0F);
                  GL11.glDisable(3042);
                  GL11.glEnable(2929);
                  GL11.glEnable(3553);
                  GL11.glPopMatrix();
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderOverlay(Post var1) {
      if (var1.type == ElementType.ALL) {
         Minecraft var2 = Minecraft.func_71410_x();
         if (var2.field_71439_g != null) {
            ScaledResolution var3 = new ScaledResolution(var2, var2.field_71443_c, var2.field_71440_d);
            int var4 = var3.func_78326_a();
            int var5 = var3.func_78328_b();
            MultiblockHighlighter.renderHud(var4, var5);
            if (ClientProxy.schematic != null && ClientProxy.schematic.isRendering && var2.field_71462_r == null && !SchematicEditorState.blockEditMode) {
               boolean var6 = Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
               String var7 = var6 ? "§a[Ctrl]§f Клік §eЛКМ§f по блоку схеми — заміна" : "§7Ctrl + ЛКМ по блоку — швидка заміна";
               float var8 = 0.85F;
               int var9 = var2.field_71466_p.func_78256_a(var7) + 10;
               int var10 = (int)((var4 / var8 - var9) / 2.0F);
               int var11 = (int)((var5 - 56) / var8);
               GL11.glPushMatrix();
               GL11.glScalef(var8, var8, 1.0F);
               Gui.func_73734_a(var10, var11, var10 + var9, var11 + 13, var6 ? -870434268 : -1441394396);
               Gui.func_73734_a(var10, var11, var10 + var9, var11 + 1, var6 ? -13318311 : -9554504);
               var2.field_71466_p.func_78261_a(var7, var10 + 5, var11 + 3, 16777215);
               GL11.glPopMatrix();
            }

            if (SchematicEditorState.editorMode && SchematicEditorState.blockEditMode && var2.field_71462_r == null) {
               String var26 = SchematicEditorState.hasPendingBlockEdit
                  ? "§d[Заміна блока]§f §e"
                     + SchematicEditorState.editDisplayName
                     + " §7| Поворот: §a"
                     + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing)
                     + " §7| Колесо/ПКМ: поворот | Клік повз: застосувати"
                  : "§d[Заміна блока]§f Наведіть на блок у схемі і натисніть §eЛКМ§f (NEI) | Клік повз: вихід";
               int var32 = var2.field_71466_p.func_78256_a(var26) + 12;
               Gui.func_73734_a(6, 6, 6 + var32, 20, -1156181724);
               var2.field_71466_p.func_78261_a(var26, 12, 9, 16777215);
            } else if (ClientStatusCache.saveGizmoTarget != 0 && var2.field_71462_r == null) {
               String var25 = ClientStatusCache.saveGizmoTarget == 1 ? "§cТочка A" : (ClientStatusCache.saveGizmoTarget == 2 ? "§9Точка B" : "§dОбласть A-B");
               String var31 = "§d[Гізмо точок]§f " + var25 + " §7| Затисни ЛКМ: тягнути | Колесо: ±1";
               int var35 = var2.field_71466_p.func_78256_a(var31) + 12;
               Gui.func_73734_a(6, 6, 6 + var35, 20, -1156181724);
               var2.field_71466_p.func_78261_a(var31, 12, 9, 16777215);
            } else if (SchematicEditorState.editorMode
               && SchematicEditorState.getSelected() != null
               && ClientStatusCache.gizmoEnabled
               && var2.field_71462_r == null) {
               String var24 = SchematicEditorState.arrayStepGizmo
                  ? "§d[Гізмо масиву]§f Тягніть осі для кроку повторення | Колесо: ±1"
                  : "§d[Гізмо редактора]§f Тягніть лише виділену схему: §e" + SchematicEditorState.getSelected().name;
               int var30 = var2.field_71466_p.func_78256_a(var24) + 12;
               Gui.func_73734_a(6, 6, 6 + var30, 20, -1156181724);
               var2.field_71466_p.func_78261_a(var24, 12, 9, 16777215);
            } else if (ClientStatusCache.gizmoEnabled && ClientProxy.schematic != null && var2.field_71462_r == null) {
               int var23 = GizmoHandler.getHoveredAxis();
               String var29 = var23 == 7 ? "§eЦентр (вільно)" : (var23 == 1 ? "§cX" : (var23 == 2 ? "§aY" : (var23 == 3 ? "§9Z" : "§7—")));
               String var34 = "§d[Гізмо]§f " + var29 + " §7| Затисни ЛКМ: тягнути | ПКМ: поворот | Колесо: ±1";
               int var38 = var2.field_71466_p.func_78256_a(var34) + 12;
               Gui.func_73734_a(6, 6, 6 + var38, 20, -1156181724);
               var2.field_71466_p.func_78261_a(var34, 12, 9, 16777215);
            }

            if (ClientStatusCache.buildActive && ClientStatusCache.buildTotal > 0) {
               float var27 = 0.72F;
               short var33 = 186;
               byte var36 = 22;
               int var39 = (int)((var4 / var27 - var33) / 2.0F);
               byte var41 = 6;
               int var43 = ClientStatusCache.buildPlaced;
               int var12 = ClientStatusCache.buildTotal;
               float var13 = Math.min(1.0F, Math.max(0.0F, (float)var43 / var12));
               String var14;
               if (ClientStatusCache.buildPaused) {
                  var14 = "§e[ПАУЗА]";
               } else if (ClientStatusCache.buildWaitingCraft) {
                  var14 = "§b[Крафт...]";
               } else {
                  var14 = formatEta(ClientStatusCache.buildEtaSeconds);
               }

               GL11.glPushMatrix();
               GL11.glScalef(var27, var27, 1.0F);
               Gui.func_73734_a(var39, var41, var39 + var33, var41 + var36, -1726869732);
               Gui.func_73734_a(var39, var41, var39 + var33, var41 + 1, -1433510682);
               Gui.func_73734_a(var39, var41 + var36 - 1, var39 + var33, var41 + var36, -2008404358);
               String var15 = "§f" + trimText(ClientStatusCache.buildProjectName, 14) + " §7" + var43 + "/" + var12 + " " + var14;
               var2.field_71466_p.func_78261_a(var15, var39 + 6, var41 + 3, 16777215);
               int var16 = var39 + 6;
               int var17 = var41 + 14;
               int var18 = var33 - 12;
               byte var19 = 4;
               Gui.func_73734_a(var16, var17, var16 + var18, var17 + var19, -1156773356);
               int var20 = (int)(var18 * var13);
               if (var20 > 0) {
                  int var21 = ClientStatusCache.buildPaused ? -1722293 : -862105891;
                  Gui.func_73734_a(var16, var17, var16 + var20, var17 + var19, var21);
               }

               String var46 = String.format("%.0f%%", var13 * 100.0F);
               int var22 = var2.field_71466_p.func_78256_a(var46);
               var2.field_71466_p.func_78261_a(var46, var39 + var33 - var22 - 6, var41 + 3, -2043649);
               GL11.glPopMatrix();
            }

            long var28 = System.currentTimeMillis();
            if (var28 < ClientStatusCache.completionNoticeUntilMs && !ClientStatusCache.completionNoticeText.isEmpty()) {
               float var37 = 0.78F;
               String var40 = "§a✔ " + ClientStatusCache.completionNoticeText;
               int var42 = Math.max(150, var2.field_71466_p.func_78256_a(var40) + 16);
               int var44 = (int)((var4 / var37 - var42) / 2.0F);
               int var45 = ClientStatusCache.buildActive ? 32 : 10;
               GL11.glPushMatrix();
               GL11.glScalef(var37, var37, 1.0F);
               Gui.func_73734_a(var44, var45, var44 + var42, var45 + 16, -1156181724);
               Gui.func_73734_a(var44, var45, var44 + var42, var45 + 1, -13318311);
               var2.field_71466_p.func_78261_a(var40, var44 + (var42 - var2.field_71466_p.func_78256_a(var40)) / 2, var45 + 4, 16777215);
               GL11.glPopMatrix();
            }
         }
      }
   }

   private static String formatEta(int var0) {
      if (var0 < 0) {
         return "§7...";
      } else if (var0 < 60) {
         return "§a~" + var0 + "с";
      } else {
         int var1 = var0 / 60;
         int var2 = var0 % 60;
         return "§a~" + var1 + "хв " + var2 + "с";
      }
   }

   private static String trimText(String var0, int var1) {
      if (var0 == null) {
         return "";
      } else {
         return var0.length() > var1 ? var0.substring(0, var1 - 1) + "…" : var0;
      }
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (var2 != null && var2.field_71462_r == null) {
         if (Keyboard.getEventKey() == 35 && Keyboard.getEventKeyState() && (Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184))) {
            if (MultiblockHighlighter.enabled && !MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.collapsed = true;
            } else if (MultiblockHighlighter.enabled && MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.enabled = false;
            } else {
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.collapsed = false;
            }
         }
      }
   }
}

