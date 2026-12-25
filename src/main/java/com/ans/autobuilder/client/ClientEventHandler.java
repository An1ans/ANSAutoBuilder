package com.ans.autobuilder.client;

import com.ans.aistudio.gui.UiTheme;
import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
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
      Minecraft mc = Minecraft.getMinecraft();
      selected = 0;
      selecting = screen;
      ClientProxy.isRenderingGuide = true;
      mc.displayGuiScreen(null);
      mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText("Порожня рука: ЛКМ — A, ПКМ — B. Після обох точок меню відкриється автоматично. Esc — скасувати."));
   }
   @SubscribeEvent
   public void onClientDisconnect(ClientDisconnectionFromServerEvent clientDisconnectionFromServerEvent) {
      selecting = null; ClientHooks.builtFrom.clear(); ClientStatusCache.reset();
      com.ans.autobuilder.network.PacketHubState.last = new com.ans.autobuilder.network.PacketHubState();
      ClientPublicCache.reset();
      SchematicEditorState.resetOnDisconnect();
      MultiblockHighlighter.invalidate();
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent guiOpenEvent) {
      if (guiOpenEvent.gui != null) { selecting = null;
         Class class2 = guiOpenEvent.gui.getClass();
         if (ModConfig.useStyledMenu && class2 == GuiSchematicControl.class) {
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
            guiOpenEvent.gui = BuilderHub.open();
         } else if (class2 == GuiSchematicLoad.class) {
            guiOpenEvent.gui = new GuiMultiFormatLoad(null);
         } else if (ModConfig.useStyledMenu && class2 == GuiSchematicSave.class) {
            guiOpenEvent.gui = new GuiStyledSave(null);
         } else if (ModConfig.useStyledMenu && class2 == GuiSchematicMaterials.class) {
            guiOpenEvent.gui = new GuiStyledMaterials(null);
         }
      }
   }

   @SubscribeEvent
   public void onMouseInput(MouseEvent mouseEvent) {
      Minecraft mc = Minecraft.getMinecraft();
      if (selecting != null && mc.currentScreen == null && mc.thePlayer != null
            && mc.thePlayer.getCurrentEquippedItem() == null && (mouseEvent.button == 0 || mouseEvent.button == 1) && mouseEvent.buttonstate) {
         mouseEvent.setCanceled(true);
         net.minecraft.util.MovingObjectPosition hit = mc.objectMouseOver;
         if (hit == null || hit.typeOfHit != net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) return;
         boolean a = mouseEvent.button == 0;
         (a ? ClientProxy.pointA : ClientProxy.pointB).set(hit.blockX, hit.blockY, hit.blockZ);
         ClientProxy.updatePoints();
         selected |= a ? 1 : 2;
         mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText((a ? "A " : "B ") + hit.blockX + ", " + hit.blockY + ", " + hit.blockZ));
         if (selected == 3) mc.displayGuiScreen(selecting);
         return;
      }
      if (mouseEvent.button == 0
         && mouseEvent.buttonstate
         && !SchematicEditorState.blockEditMode
         && ClientProxy.schematic != null
         && ClientProxy.schematic.isRendering
         && Minecraft.getMinecraft().currentScreen == null
         && (Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157))) {
         SchematicEditorState.ensureInitializedFromActiveSchematic();
         SchematicEditorState.editorMode = true;
         SchematicEditorState.blockEditMode = true;
         EditorRenderer.refreshHoveredBlockNow();
      }

      if (!SchematicEditorState.blockEditMode) {
         GizmoHandler.handleMouse(mouseEvent);
      }

      if (!mouseEvent.isCanceled()) {
         EditorRenderer.handleMouse(mouseEvent);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
      EditorRenderer.renderAll(renderWorldLastEvent.partialTicks);
      GizmoHandler.renderGizmo(renderWorldLastEvent.partialTicks);
      this.renderProblemBlockHighlight(renderWorldLastEvent.partialTicks);
      MultiblockHighlighter.renderWorld(renderWorldLastEvent.partialTicks);
   }

   private void renderProblemBlockHighlight(float amount) {
      if (ClientStatusCache.hasHighlight) {
         long currentTimeMillis2 = System.currentTimeMillis();
         if (currentTimeMillis2 > ClientStatusCache.highlightUntilMs) {
            ClientStatusCache.hasHighlight = false;
         } else {
            Minecraft minecraft2 = Minecraft.getMinecraft();
            EntityClientPlayerMP entityClientPlayerMP = minecraft2.thePlayer;
            if (entityClientPlayerMP != null && minecraft2.theWorld != null) {
               if (minecraft2.theWorld.provider.dimensionId == ClientStatusCache.highlightDim) {
                  boolean flag = currentTimeMillis2 / 250L % 2L == 0L;
                  float amount2 = flag ? 0.95F : 0.25F;
                  double amount3 = entityClientPlayerMP.lastTickPosX + (entityClientPlayerMP.posX - entityClientPlayerMP.lastTickPosX) * amount;
                  double amount4 = entityClientPlayerMP.lastTickPosY + (entityClientPlayerMP.posY - entityClientPlayerMP.lastTickPosY) * amount;
                  double amount5 = entityClientPlayerMP.lastTickPosZ + (entityClientPlayerMP.posZ - entityClientPlayerMP.lastTickPosZ) * amount;
                  double amount6 = ClientStatusCache.highlightX - 0.02;
                  double amount7 = ClientStatusCache.highlightY - 0.02;
                  double amount8 = ClientStatusCache.highlightZ - 0.02;
                  double amount9 = ClientStatusCache.highlightX + 1.02;
                  double amount10 = ClientStatusCache.highlightY + 1.02;
                  double amount11 = ClientStatusCache.highlightZ + 1.02;
                  GL11.glPushMatrix();
                  GL11.glTranslated(-amount3, -amount4, -amount5);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2929);
                  GL11.glEnable(3042);
                  GL11.glBlendFunc(770, 771);
                  GL11.glLineWidth(3.5F);
                  Tessellator tessellator = Tessellator.instance;
                  tessellator.startDrawing(1);
                  tessellator.setColorRGBA_F(1.0F, 0.12F, 0.12F, amount2);
                  tessellator.addVertex(amount6, amount7, amount8);
                  tessellator.addVertex(amount9, amount7, amount8);
                  tessellator.addVertex(amount9, amount7, amount8);
                  tessellator.addVertex(amount9, amount7, amount11);
                  tessellator.addVertex(amount9, amount7, amount11);
                  tessellator.addVertex(amount6, amount7, amount11);
                  tessellator.addVertex(amount6, amount7, amount11);
                  tessellator.addVertex(amount6, amount7, amount8);
                  tessellator.addVertex(amount6, amount10, amount8);
                  tessellator.addVertex(amount9, amount10, amount8);
                  tessellator.addVertex(amount9, amount10, amount8);
                  tessellator.addVertex(amount9, amount10, amount11);
                  tessellator.addVertex(amount9, amount10, amount11);
                  tessellator.addVertex(amount6, amount10, amount11);
                  tessellator.addVertex(amount6, amount10, amount11);
                  tessellator.addVertex(amount6, amount10, amount8);
                  tessellator.addVertex(amount6, amount7, amount8);
                  tessellator.addVertex(amount6, amount10, amount8);
                  tessellator.addVertex(amount9, amount7, amount8);
                  tessellator.addVertex(amount9, amount10, amount8);
                  tessellator.addVertex(amount9, amount7, amount11);
                  tessellator.addVertex(amount9, amount10, amount11);
                  tessellator.addVertex(amount6, amount7, amount11);
                  tessellator.addVertex(amount6, amount10, amount11);
                  tessellator.draw();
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

   private static boolean ours(net.minecraft.client.gui.GuiScreen screen) {
      return screen != null && screen.getClass().getName().startsWith("com.ans.");
   }

   @SubscribeEvent
   public void onScreenInit(net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent.Pre event) {
      if (ours(event.gui)) AnsFont.install(event.gui);
   }

   @SubscribeEvent
   public void onScreenDraw(net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent.Pre event) {
      if (DarkPurpleStyle.winter && ours(event.gui)) com.ans.autobuilder.client.gui.Winter.snow(event.gui.width, event.gui.height, false);
   }

   @SubscribeEvent
   public void onScreenDrawn(net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent.Post event) {
      if (DarkPurpleStyle.winter && ours(event.gui)) com.ans.autobuilder.client.gui.Winter.snow(event.gui.width, event.gui.height, true);
   }

   @SubscribeEvent
   public void onRenderOverlay(Post post) {
      if (post.type == ElementType.ALL) {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2.thePlayer != null) {
            ScaledResolution scaledResolution = new ScaledResolution(minecraft2, minecraft2.displayWidth, minecraft2.displayHeight);
            int scaledWidth = scaledResolution.getScaledWidth();
            int scaledHeight = scaledResolution.getScaledHeight();
            MultiblockHighlighter.renderHud(scaledWidth, scaledHeight);
            if (ClientProxy.schematic != null && ClientProxy.schematic.isRendering && minecraft2.currentScreen == null && !SchematicEditorState.blockEditMode) {
               boolean keyDown = Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
               String text = keyDown ? "§a[Ctrl]§f Клік §eЛКМ§f по блоку схеми — заміна" : "§7Ctrl + ЛКМ по блоку — швидка заміна";
               float amount = 0.85F;
               int stringWidth = AnsFont.get().getStringWidth(text) + 10;
               int value = (int)((scaledWidth / amount - stringWidth) / 2.0F);
               int value2 = (int)((scaledHeight - 56) / amount);
               GL11.glPushMatrix();
               GL11.glScalef(amount, amount, 1.0F);
               Gui.drawRect(value, value2, value + stringWidth, value2 + 13, DarkPurpleStyle.PANEL_BG);
               Gui.drawRect(value, value2, value + stringWidth, value2 + 1, keyDown ? UiTheme.ACCENT_GREEN : DarkPurpleStyle.ACCENT_GLOW);
               AnsFont.get().drawStringWithShadow(text, value + 5, value2 + 3, 16777215);
               GL11.glPopMatrix();
            }

            if (SchematicEditorState.editorMode && SchematicEditorState.blockEditMode && minecraft2.currentScreen == null) {
               String text2 = SchematicEditorState.hasPendingBlockEdit
                  ? "§d[Заміна блока]§f §e"
                     + SchematicEditorState.editDisplayName
                     + " §7| Поворот: §a"
                     + SchematicEditorState.getFacingLabel(SchematicEditorState.editFacing)
                     + " §7| Колесо/ПКМ: поворот | Клік повз: застосувати"
                  : "§d[Заміна блока]§f Наведіть на блок у схемі і натисніть §eЛКМ§f (NEI) | Клік повз: вихід";
               int stringWidth2 = AnsFont.get().getStringWidth(text2) + 12;
               Gui.drawRect(6, 6, 6 + stringWidth2, 20, DarkPurpleStyle.PANEL_BG);
               AnsFont.get().drawStringWithShadow(text2, 12, 9, 16777215);
            } else if (ClientStatusCache.saveGizmoTarget != 0 && minecraft2.currentScreen == null) {
               String text3 = ClientStatusCache.saveGizmoTarget == 1 ? "§cТочка A" : (ClientStatusCache.saveGizmoTarget == 2 ? "§9Точка B" : "§dОбласть A-B");
               String text4 = "§d[Гізмо точок]§f " + text3 + " §7| Затисни ЛКМ: тягнути | Колесо: ±1";
               int stringWidth3 = AnsFont.get().getStringWidth(text4) + 12;
               Gui.drawRect(6, 6, 6 + stringWidth3, 20, DarkPurpleStyle.PANEL_BG);
               AnsFont.get().drawStringWithShadow(text4, 12, 9, 16777215);
            } else if (SchematicEditorState.editorMode
               && SchematicEditorState.getSelected() != null
               && ClientStatusCache.gizmoEnabled
               && minecraft2.currentScreen == null) {
               String text5 = SchematicEditorState.arrayStepGizmo
                  ? "§d[Гізмо масиву]§f Тягніть осі для кроку повторення | Колесо: ±1"
                  : "§d[Гізмо редактора]§f Тягніть лише виділену схему: §e" + SchematicEditorState.getSelected().name;
               int stringWidth4 = AnsFont.get().getStringWidth(text5) + 12;
               Gui.drawRect(6, 6, 6 + stringWidth4, 20, DarkPurpleStyle.PANEL_BG);
               AnsFont.get().drawStringWithShadow(text5, 12, 9, 16777215);
            } else if (ClientStatusCache.gizmoEnabled && ClientProxy.schematic != null && minecraft2.currentScreen == null) {
               int hoveredAxis = GizmoHandler.getHoveredAxis();
               String text6 = hoveredAxis == 7 ? "§eЦентр (вільно)" : (hoveredAxis == 1 ? "§cX" : (hoveredAxis == 2 ? "§aY" : (hoveredAxis == 3 ? "§9Z" : "§7—")));
               String text7 = "§d[Гізмо]§f " + text6 + " §7| Затисни ЛКМ: тягнути | ПКМ: поворот | Колесо: ±1";
               int stringWidth5 = AnsFont.get().getStringWidth(text7) + 12;
               Gui.drawRect(6, 6, 6 + stringWidth5, 20, DarkPurpleStyle.PANEL_BG);
               AnsFont.get().drawStringWithShadow(text7, 12, 9, 16777215);
            }

            if (ClientStatusCache.buildActive && ClientStatusCache.buildTotal > 0) {
               float amount2 = 0.72F;
               short value3 = 186;
               byte value4 = 22;
               int value5 = (int)((scaledWidth / amount2 - value3) / 2.0F);
               byte value6 = 6;
               int value7 = ClientStatusCache.buildPlaced;
               int value8 = ClientStatusCache.buildTotal;
               float min2 = Math.min(1.0F, Math.max(0.0F, (float)value7 / value8));
               String text8;
               if (ClientStatusCache.buildPaused) {
                  text8 = "§e[ПАУЗА]";
               } else if (ClientStatusCache.buildWaitingCraft) {
                  text8 = "§b[Крафт...]";
               } else {
                  text8 = formatEta(ClientStatusCache.buildEtaSeconds);
               }

               GL11.glPushMatrix();
               GL11.glScalef(amount2, amount2, 1.0F);
               Gui.drawRect(value5, value6, value5 + value3, value6 + value4, DarkPurpleStyle.INSET);
               Gui.drawRect(value5, value6, value5 + value3, value6 + 1, DarkPurpleStyle.ACCENT_GLOW);
               Gui.drawRect(value5, value6 + value4 - 1, value5 + value3, value6 + value4, DarkPurpleStyle.BORDER_MUTED);
               String text9 = "§f" + trimText(ClientStatusCache.buildProjectName, 14) + " §7" + value7 + "/" + value8 + " " + text8;
               AnsFont.get().drawStringWithShadow(text9, value5 + 6, value6 + 3, 16777215);
               int value9 = value5 + 6;
               int value10 = value6 + 14;
               int value11 = value3 - 12;
               byte value12 = 4;
               Gui.drawRect(value9, value10, value9 + value11, value10 + value12, DarkPurpleStyle.INSET);
               int value13 = (int)(value11 * min2);
               if (value13 > 0) {
                  int value14 = ClientStatusCache.buildPaused ? UiTheme.ACCENT_AMBER : DarkPurpleStyle.ACCENT_GLOW;
                  Gui.drawRect(value9, value10, value9 + value13, value10 + value12, value14);
               }

               String text10 = String.format("%.0f%%", min2 * 100.0F);
               int stringWidth6 = AnsFont.get().getStringWidth(text10);
               AnsFont.get().drawStringWithShadow(text10, value5 + value3 - stringWidth6 - 6, value6 + 3, DarkPurpleStyle.TEXT_PRIMARY);
               GL11.glPopMatrix();
            }

            long currentTimeMillis2 = System.currentTimeMillis();
            if (currentTimeMillis2 < ClientStatusCache.completionNoticeUntilMs && !ClientStatusCache.completionNoticeText.isEmpty()) {
               float amount3 = 0.78F;
               String text11 = "§a✔ " + ClientStatusCache.completionNoticeText;
               int max2 = Math.max(150, AnsFont.get().getStringWidth(text11) + 16);
               int value15 = (int)((scaledWidth / amount3 - max2) / 2.0F);
               int value16 = ClientStatusCache.buildActive ? 32 : 10;
               GL11.glPushMatrix();
               GL11.glScalef(amount3, amount3, 1.0F);
               Gui.drawRect(value15, value16, value15 + max2, value16 + 16, DarkPurpleStyle.PANEL_BG);
               Gui.drawRect(value15, value16, value15 + max2, value16 + 1, UiTheme.ACCENT_GREEN);
               AnsFont.get().drawStringWithShadow(text11, value15 + (max2 - AnsFont.get().getStringWidth(text11)) / 2, value16 + 4, 16777215);
               GL11.glPopMatrix();
            }
         }
      }
   }

   private static String formatEta(int value) {
      if (value < 0) {
         return "§7...";
      } else if (value < 60) {
         return "§a~" + value + "с";
      } else {
         int value2 = value / 60;
         int value3 = value % 60;
         return "§a~" + value2 + "хв " + value3 + "с";
      }
   }

   private static String trimText(String text, int value) {
      if (text == null) {
         return "";
      } else {
         return text.length() > value ? text.substring(0, value - 1) + "…" : text;
      }
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent keyInputEvent) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      if (minecraft2 != null && minecraft2.currentScreen == null) {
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

