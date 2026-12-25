package com.ans.autobuilder.client;

import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.BuilderHub;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.client.gui.GuiAutoBuildConfirm;
import com.ans.autobuilder.client.gui.GuiCableTierSwap;
import com.ans.autobuilder.client.gui.GuiMultiFormatLoad;
import com.ans.autobuilder.client.gui.GuiSchematicEditor;
import com.ans.autobuilder.client.gui.GuiSettings;
import com.ans.autobuilder.client.gui.GuiStyledControl;
import com.ans.autobuilder.client.gui.GuiStyledMaterials;
import com.ans.autobuilder.client.gui.GuiTaskManager;
import com.ans.autobuilder.compat.SchematicaHelper;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.network.ClientStatusCache;
import com.ans.autobuilder.network.PacketHandler;
import com.ans.autobuilder.network.PacketRequestStatus;
import com.ans.autobuilder.network.PacketStopAutoBuild;
import com.github.lunatrius.schematica.client.printer.SchematicPrinter;
import com.github.lunatrius.schematica.client.renderer.RendererSchematicGlobal;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.util.ForgeDirection;

@SideOnly(Side.CLIENT)
public class KeybindHandler {
   public static final String CATEGORY = "ANS AutoBuilder";
   public static KeyBinding keyOpenControl;
   public static KeyBinding keyToggleGizmo;
   public static KeyBinding keyOpenEditor;
   public static KeyBinding keyOpenSettings;
   public static KeyBinding keyOpenMaterials;
   public static KeyBinding keyOpenTasks;
   public static KeyBinding keyOpenPresets;
   public static KeyBinding keyOpenCableTiers;
   public static KeyBinding keyUndo;
   public static KeyBinding keyRedo;
   public static KeyBinding keyToggleHighlight;
   public static KeyBinding keyToggleVisible;
   public static KeyBinding keyMoveHere;
   public static KeyBinding keyLayerToggle;
   public static KeyBinding keyLayerUp;
   public static KeyBinding keyLayerDown;
   public static KeyBinding keyRotateY;
   public static KeyBinding keyMirrorX;
   public static KeyBinding keySaveCoords;
   public static KeyBinding keyStopBuild;
   public static KeyBinding keyStartBuild;
   public static KeyBinding keyOpenLibrary;
   public static KeyBinding keyPrinter;
   public static KeyBinding keyMoveUp;
   public static KeyBinding keyMoveDown;
   public static KeyBinding keyShowFps;
   public static final List<KeyBinding> ALL_KEYS = new ArrayList<>();

   public static void init() {
      ALL_KEYS.clear();
      keyOpenControl = register(0, "Відкрити меню керування");
      keyToggleGizmo = register(0, "Увімк./Вимк. Гізмо");
      keyOpenEditor = register(0, "Відкрити редактор схем");
      keyOpenSettings = register(0, "Відкрити налаштування");
      keyOpenMaterials = register(0, "Відкрити матеріали");
      keyOpenTasks = register(0, "Відкрити проєкти / завдання");
      keyOpenPresets = register(0, "Відкрити мультиблоки GT");
      keyOpenCableTiers = register(0, "Відкрити тіри кабелів/труб");
      keyUndo = register(0, "Редактор: Відмінити (Undo)");
      keyRedo = register(0, "Редактор: Повернути (Redo)");
      keyToggleHighlight = register(0, "Панель позицій мультиблока");
      keyToggleVisible = register(0, "Показати/сховати голограму");
      keyMoveHere = register(0, "Пересунути схему до себе");
      keyLayerToggle = register(0, "Режим шару (УСІ / ШАР)");
      keyLayerUp = register(0, "Шар вище (+1 Y)");
      keyLayerDown = register(0, "Шар нижче (-1 Y)");
      keyRotateY = register(0, "Повернути схему (вісь Y)");
      keyMirrorX = register(0, "Віддзеркалити схему (вісь X)");
      keySaveCoords = register(0, "Зберегти координати схеми");
      keyStopBuild = register(0, "Зупинити автобудівництво");
      keyStartBuild = register(0, "Почати автобудівництво");
      keyOpenLibrary = register(0, "Відкрити список схем");
      keyPrinter = register(0, "Увімк./Вимк. принтер");
      keyMoveUp = register(0, "Підняти голограму на блок");
      keyMoveDown = register(0, "Опустити голограму на блок");
      keyShowFps = register(0, "Показати FPS і пам'ять");
   }

   private static KeyBinding register(int value, String text) {
      KeyBinding keyBinding = new KeyBinding(text, value, "ANS AutoBuilder");
      ClientRegistry.registerKeyBinding(keyBinding);
      ALL_KEYS.add(keyBinding);
      return keyBinding;
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent keyInputEvent) {
      Minecraft minecraft2 = Minecraft.getMinecraft();
      if (minecraft2.currentScreen == null && minecraft2.thePlayer != null) {
         SchematicWorld schematicWorld = ClientProxy.schematic;
         if (keyOpenControl.isPressed()) {
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
            minecraft2.displayGuiScreen(BuilderHub.open());
         } else if (keyToggleGizmo.isPressed()) {
            ClientStatusCache.gizmoEnabled = !ClientStatusCache.gizmoEnabled;
            say(minecraft2, "§d[Гізмо]§f " + (ClientStatusCache.gizmoEnabled ? "§aУВІМК." : "§cВИМК."));
         } else if (keyOpenEditor.isPressed()) {
            minecraft2.displayGuiScreen(new GuiSchematicEditor(null));
         } else if (keyOpenSettings.isPressed()) {
            minecraft2.displayGuiScreen(new GuiSettings(null));
         } else if (keyOpenMaterials.isPressed()) {
            minecraft2.displayGuiScreen(new GuiStyledMaterials(null));
         } else if (keyOpenTasks.isPressed()) {
            minecraft2.displayGuiScreen(new GuiTaskManager(null));
         } else if (keyOpenPresets.isPressed()) {
            com.ans.autobuilder.client.mb.GuiMultiblocks.open(null);
         } else if (keyOpenCableTiers.isPressed()) {
            minecraft2.displayGuiScreen(new GuiCableTierSwap(null, false));
         } else if (keyUndo.isPressed()) {
            if (SchematicEditorState.editorMode && SchematicEditorState.undo()) {
               SchematicEditorState.syncToActiveHologram();
               say(minecraft2, "§d[Редактор]§f Скасовано.");
            } else {
               say(minecraft2, "§d[Редактор]§f Нема чого скасовувати.");
            }
         } else if (keyRedo.isPressed()) {
            if (SchematicEditorState.editorMode && SchematicEditorState.redo()) {
               SchematicEditorState.syncToActiveHologram();
               say(minecraft2, "§d[Редактор]§f Повернуто.");
            } else {
               say(minecraft2, "§d[Редактор]§f Нема чого повертати.");
            }
         } else if (keyToggleHighlight.isPressed()) {
            if (MultiblockHighlighter.enabled && !MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.collapsed = true;
            } else if (MultiblockHighlighter.enabled && MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.enabled = false;
            } else {
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.collapsed = false;
            }

            String text = !MultiblockHighlighter.enabled ? "§cВИМК." : (MultiblockHighlighter.collapsed ? "§eЗгорнуто" : "§aУВІМК.");
            say(minecraft2, "§d[Позиції]§f " + text);
         } else if (keyToggleVisible.isPressed() && schematicWorld != null) {
            schematicWorld.toggleRendering();
            say(minecraft2, "§d[Голограма]§f " + (schematicWorld.isRendering ? "§aПоказано" : "§7Сховано"));
         } else if (keyMoveHere.isPressed() && schematicWorld != null) {
            WorldPlacement.moveToPlayer(schematicWorld);
            RendererSchematicGlobal.INSTANCE.refresh();
            SchematicPrinter.INSTANCE.refresh();
            say(minecraft2, "§d[Схема]§f Пересунуто до вас.");
         } else if (keyLayerToggle.isPressed() && schematicWorld != null) {
            schematicWorld.isRenderingLayer = !schematicWorld.isRenderingLayer;
            RendererSchematicGlobal.INSTANCE.refresh();
            SchematicPrinter.INSTANCE.refresh();
            say(minecraft2, "§d[Шар]§f " + (schematicWorld.isRenderingLayer ? "Лише шар §e" + schematicWorld.renderingLayer : "§aУсі шари"));
         } else if (keyLayerUp.isPressed() && schematicWorld != null) {
            schematicWorld.isRenderingLayer = true;
            schematicWorld.renderingLayer = Math.min(Math.max(0, schematicWorld.getHeight() - 1), schematicWorld.renderingLayer + 1);
            RendererSchematicGlobal.INSTANCE.refresh();
            say(minecraft2, "§d[Шар]§f §e" + schematicWorld.renderingLayer);
         } else if (keyLayerDown.isPressed() && schematicWorld != null) {
            schematicWorld.isRenderingLayer = true;
            schematicWorld.renderingLayer = Math.max(0, schematicWorld.renderingLayer - 1);
            RendererSchematicGlobal.INSTANCE.refresh();
            say(minecraft2, "§d[Шар]§f §e" + schematicWorld.renderingLayer);
         } else if (keyRotateY.isPressed() && schematicWorld != null) {
            if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
               SchematicEditorState.rotateSelected(ForgeDirection.UP);
               say(minecraft2, "§d[Схема]§f Повернуто вибрану схему навколо Y.");
            } else {
               schematicWorld.rotate(ForgeDirection.UP);
               GuiStyledControl.recordTransform(schematicWorld, "RY");
               RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
               SchematicPrinter.INSTANCE.refresh();
               say(minecraft2, "§d[Схема]§f Повернуто навколо Y.");
            }
         } else if (keyMirrorX.isPressed() && schematicWorld != null) {
            if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
               SchematicEditorState.flipSelected(ForgeDirection.EAST);
               say(minecraft2, "§d[Схема]§f Віддзеркалено вибрану схему по X.");
            } else {
               schematicWorld.flip(ForgeDirection.EAST);
               GuiStyledControl.recordTransform(schematicWorld, "FX");
               RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(schematicWorld);
               SchematicPrinter.INSTANCE.refresh();
               say(minecraft2, "§d[Схема]§f Віддзеркалено по X.");
            }
         } else if (keySaveCoords.isPressed() && schematicWorld != null) {
            ModConfig.saveSchematicCoords(schematicWorld.name, schematicWorld.position.x, schematicWorld.position.y, schematicWorld.position.z, GuiStyledControl.getActiveTransformsString(schematicWorld));
            say(minecraft2, "§a[Схема]§f Координати збережено.");
         } else if (keyStopBuild.isPressed()) {
            PacketHandler.INSTANCE.sendToServer(new PacketStopAutoBuild());
            say(minecraft2, "§e[Автобудівництво]§f Надіслано запит зупинки.");
         } else if (keyStartBuild.isPressed() && schematicWorld != null) {
            minecraft2.displayGuiScreen(new GuiAutoBuildConfirm(null, SchematicaHelper.collectBlocksWithStats()));
         } else if (keyOpenLibrary.isPressed()) {
            minecraft2.displayGuiScreen(new GuiMultiFormatLoad(null));
         } else if (keyPrinter.isPressed()) {
            say(minecraft2, "§d[Принтер]§f " + (SchematicPrinter.INSTANCE.togglePrinting() ? "§aУВІМК." : "§cВИМК."));
         } else if (keyMoveUp.isPressed() && schematicWorld != null) {
            nudge(schematicWorld, 1);
         } else if (keyMoveDown.isPressed() && schematicWorld != null) {
            nudge(schematicWorld, -1);
         } else if (keyShowFps.isPressed()) {
            DarkPurpleStyle.telemetry = !DarkPurpleStyle.telemetry;
            DarkPurpleStyle.save();
            say(minecraft2, "§d[FPS]§f У меню мода: " + (DarkPurpleStyle.telemetry ? "§aПОКАЗАНО" : "§7СХОВАНО"));
         }
      }
   }

   private static void nudge(SchematicWorld world, int by) {
      world.position.y += by;
      RendererSchematicGlobal.INSTANCE.refresh();
      SchematicPrinter.INSTANCE.refresh();
   }

   private static void say(Minecraft minecraft2, String text) {
      if (minecraft2.thePlayer != null) {
         minecraft2.thePlayer.addChatMessage(new ChatComponentText(text));
      }
   }
}
