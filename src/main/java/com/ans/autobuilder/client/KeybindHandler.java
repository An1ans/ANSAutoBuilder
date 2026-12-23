package com.ans.autobuilder.client;

import com.ans.autobuilder.client.editor.MultiblockHighlighter;
import com.ans.autobuilder.client.editor.SchematicEditorState;
import com.ans.autobuilder.client.gui.BuilderHub;
import com.ans.autobuilder.client.gui.GuiCableTierSwap;
import com.ans.autobuilder.client.gui.GuiGtnhPresets;
import com.ans.autobuilder.client.gui.GuiSchematicEditor;
import com.ans.autobuilder.client.gui.GuiSettings;
import com.ans.autobuilder.client.gui.GuiStyledMaterials;
import com.ans.autobuilder.client.gui.GuiTaskManager;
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
   public static final List<KeyBinding> ALL_KEYS = new ArrayList<>();

   public static void init() {
      ALL_KEYS.clear();
      keyOpenControl = register(0, "Відкрити меню керування");
      keyToggleGizmo = register(0, "Увімк./Вимк. Гізмо");
      keyOpenEditor = register(0, "Відкрити редактор схем");
      keyOpenSettings = register(0, "Відкрити налаштування");
      keyOpenMaterials = register(0, "Відкрити матеріали");
      keyOpenTasks = register(0, "Відкрити проєкти / завдання");
      keyOpenPresets = register(0, "Відкрити пресети GTNH");
      keyOpenCableTiers = register(0, "Відкрити тіри кабелів/труб");
      keyUndo = register(0, "Редактор: Відмінити (Undo)");
      keyRedo = register(0, "Редактор: Повернути (Redo)");
      keyToggleHighlight = register(0, "Панель/підсвітка позицій (Alt+H)");
      keyToggleVisible = register(0, "Показати/сховати голограму");
      keyMoveHere = register(0, "Пересунути схему до себе");
      keyLayerToggle = register(0, "Режим шару (УСІ / ШАР)");
      keyLayerUp = register(0, "Шар вище (+1 Y)");
      keyLayerDown = register(0, "Шар нижче (-1 Y)");
      keyRotateY = register(0, "Повернути схему (вісь Y)");
      keyMirrorX = register(0, "Віддзеркалити схему (вісь X)");
      keySaveCoords = register(0, "Зберегти координати схеми");
      keyStopBuild = register(0, "Зупинити автобудівництво");
   }

   private static KeyBinding register(int var0, String var1) {
      KeyBinding var2 = new KeyBinding(var1, var0, "ANS AutoBuilder");
      ClientRegistry.registerKeyBinding(var2);
      ALL_KEYS.add(var2);
      return var2;
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (var2.field_71462_r == null && var2.field_71439_g != null) {
         SchematicWorld var3 = ClientProxy.schematic;
         if (keyOpenControl.func_151468_f()) {
            PacketHandler.INSTANCE.sendToServer(new PacketRequestStatus());
            var2.func_147108_a(BuilderHub.open());
         } else if (keyToggleGizmo.func_151468_f()) {
            ClientStatusCache.gizmoEnabled = !ClientStatusCache.gizmoEnabled;
            say(var2, "§d[Гізмо]§f " + (ClientStatusCache.gizmoEnabled ? "§aУВІМК." : "§cВИМК."));
         } else if (keyOpenEditor.func_151468_f()) {
            var2.func_147108_a(new GuiSchematicEditor(null));
         } else if (keyOpenSettings.func_151468_f()) {
            var2.func_147108_a(new GuiSettings(null));
         } else if (keyOpenMaterials.func_151468_f()) {
            var2.func_147108_a(new GuiStyledMaterials(null));
         } else if (keyOpenTasks.func_151468_f()) {
            var2.func_147108_a(new GuiTaskManager(null));
         } else if (keyOpenPresets.func_151468_f()) {
            var2.func_147108_a(new GuiGtnhPresets(null));
         } else if (keyOpenCableTiers.func_151468_f()) {
            var2.func_147108_a(new GuiCableTierSwap(null, false));
         } else if (keyUndo.func_151468_f()) {
            if (SchematicEditorState.editorMode && SchematicEditorState.undo()) {
               SchematicEditorState.syncToActiveHologram();
               say(var2, "§d[Редактор]§f Undo виконано.");
            }
         } else if (keyRedo.func_151468_f()) {
            if (SchematicEditorState.editorMode && SchematicEditorState.redo()) {
               SchematicEditorState.syncToActiveHologram();
               say(var2, "§d[Редактор]§f Redo виконано.");
            }
         } else if (keyToggleHighlight.func_151468_f()) {
            if (MultiblockHighlighter.enabled && !MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.collapsed = true;
            } else if (MultiblockHighlighter.enabled && MultiblockHighlighter.collapsed) {
               MultiblockHighlighter.enabled = false;
            } else {
               MultiblockHighlighter.enabled = true;
               MultiblockHighlighter.collapsed = false;
            }

            String var4 = !MultiblockHighlighter.enabled ? "§cВИМК." : (MultiblockHighlighter.collapsed ? "§eЗгорнуто" : "§aУВІМК.");
            say(var2, "§d[Позиції]§f " + var4);
         } else if (keyToggleVisible.func_151468_f() && var3 != null) {
            var3.toggleRendering();
            say(var2, "§d[Голограма]§f " + (var3.isRendering ? "§aПоказано" : "§7Сховано"));
         } else if (keyMoveHere.func_151468_f() && var3 != null) {
            ClientProxy.moveSchematicToPlayer(var3);
            RendererSchematicGlobal.INSTANCE.refresh();
            SchematicPrinter.INSTANCE.refresh();
            say(var2, "§d[Схема]§f Пересунуто до вас.");
         } else if (keyLayerToggle.func_151468_f() && var3 != null) {
            var3.isRenderingLayer = !var3.isRenderingLayer;
            RendererSchematicGlobal.INSTANCE.refresh();
            SchematicPrinter.INSTANCE.refresh();
            say(var2, "§d[Шар]§f " + (var3.isRenderingLayer ? "Лише шар §e" + var3.renderingLayer : "§aУсі шари"));
         } else if (keyLayerUp.func_151468_f() && var3 != null) {
            var3.isRenderingLayer = true;
            var3.renderingLayer = Math.min(Math.max(0, var3.func_72800_K() - 1), var3.renderingLayer + 1);
            RendererSchematicGlobal.INSTANCE.refresh();
            say(var2, "§d[Шар]§f §e" + var3.renderingLayer);
         } else if (keyLayerDown.func_151468_f() && var3 != null) {
            var3.isRenderingLayer = true;
            var3.renderingLayer = Math.max(0, var3.renderingLayer - 1);
            RendererSchematicGlobal.INSTANCE.refresh();
            say(var2, "§d[Шар]§f §e" + var3.renderingLayer);
         } else if (keyRotateY.func_151468_f() && var3 != null) {
            if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
               SchematicEditorState.rotateSelected(ForgeDirection.UP);
               say(var2, "§d[Схема]§f Повернуто вибрану схему навколо Y.");
            } else {
               var3.rotate(ForgeDirection.UP);
               RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var3);
               SchematicPrinter.INSTANCE.refresh();
               say(var2, "§d[Схема]§f Повернуто навколо Y.");
            }
         } else if (keyMirrorX.func_151468_f() && var3 != null) {
            if (SchematicEditorState.sceneItems.size() > 1 && SchematicEditorState.getSelected() != null) {
               SchematicEditorState.flipSelected(ForgeDirection.EAST);
               say(var2, "§d[Схема]§f Віддзеркалено вибрану схему по X.");
            } else {
               var3.flip(ForgeDirection.EAST);
               RendererSchematicGlobal.INSTANCE.createRendererSchematicChunks(var3);
               SchematicPrinter.INSTANCE.refresh();
               say(var2, "§d[Схема]§f Віддзеркалено по X.");
            }
         } else if (keySaveCoords.func_151468_f() && var3 != null) {
            ModConfig.saveSchematicCoords(var3.name, var3.position.x, var3.position.y, var3.position.z, "");
            say(var2, "§a[Схема]§f Координати збережено.");
         } else if (keyStopBuild.func_151468_f()) {
            PacketHandler.INSTANCE.sendToServer(new PacketStopAutoBuild());
            say(var2, "§e[Автобудівництво]§f Надіслано запит зупинки.");
         }
      }
   }

   private static void say(Minecraft var0, String var1) {
      if (var0.field_71439_g != null) {
         var0.field_71439_g.func_145747_a(new ChatComponentText(var1));
      }
   }
}
