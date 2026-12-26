package com.ans.autobuilder.client.editor;

import com.ans.autobuilder.client.gui.AnsFont;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import com.ans.autobuilder.config.ModConfig;
import com.github.lunatrius.schematica.client.world.SchematicWorld;
import com.github.lunatrius.schematica.proxy.ClientProxy;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class MultiblockHighlighter {
   public static boolean enabled = true;
   public static boolean collapsed = false;
   private static final List<MultiblockHighlighter.Role> HUD_ROWS = new ArrayList<>(16);
   private static SchematicWorld lastSchematic = null;
   private static int lastOriginX = Integer.MIN_VALUE;
   private static int lastOriginY = Integer.MIN_VALUE;
   private static int lastOriginZ = Integer.MIN_VALUE;
   private static int lastTickCheck = -999;
   private static final List<MultiblockHighlighter.Marker> markers = new ArrayList<>();
   private static final Map<MultiblockHighlighter.Role, Integer> totalCounts = new EnumMap<>(MultiblockHighlighter.Role.class);
   private static final Map<MultiblockHighlighter.Role, Integer> missingCounts = new EnumMap<>(MultiblockHighlighter.Role.class);
   private static boolean hasMultiblockContent = false;
   private static Object[] cachedMtes = null;
   private static boolean mtesLookedUp = false;

   public static void invalidate() {
      lastSchematic = null;
      markers.clear();
      totalCounts.clear();
      missingCounts.clear();
      hasMultiblockContent = false;
   }

   private static Object[] getMtes() {
      if (mtesLookedUp) {
         return cachedMtes;
      } else {
         mtesLookedUp = true;
         String[] textArray = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

         for (int index = 0; index < textArray.length; index++) {
            try {
               Class class2 = Class.forName(textArray[index]);
               Field field = class2.getField("METATILEENTITIES");
               Object get2 = field.get(null);
               if (get2 instanceof Object[]) {
                  cachedMtes = (Object[])get2;
                  return cachedMtes;
               }
            } catch (Throwable throwable) {
            }
         }

         return null;
      }
   }

   private static boolean isControllerClass(Class<?> class2) {
      for (Class class3 = class2; class3 != null && class3 != Object.class; class3 = class3.getSuperclass()) {
         String text = class3.getSimpleName();
         if (text.contains("MultiBlockBase")
            || text.contains("MultiblockBase")
            || text.contains("MTEMultiBlockBase")
            || text.contains("EnhancedMultiBlockBase")
            || text.contains("ExtendedPowerMultiBlockBase")) {
            return true;
         }
      }

      return false;
   }

   private static MultiblockHighlighter.Role classifyBlock(SchematicWorld schematicWorld, int value, int value2, int value3, Block block2, int value4) {
      if (block2 != null && block2 != Blocks.air) {
         String text = "";

         try {
            text = block2.getUnlocalizedName();
            if (text == null) {
               text = "";
            }
         } catch (Throwable throwable) {
         }

         String text2 = text.toLowerCase(java.util.Locale.ROOT);
         if (text2.contains("gt.blockmachines")) {
            TileEntity tileEntity = null;

            try {
               tileEntity = schematicWorld.getTileEntity(value, value2, value3);
            } catch (Throwable throwable2) {
            }

            if (tileEntity != null) {
               NBTTagCompound nbtTagCompound = new NBTTagCompound();

               try {
                  tileEntity.writeToNBT(nbtTagCompound);
               } catch (Throwable throwable3) {
               }

               if (nbtTagCompound.hasKey("mID")) {
                  int short2 = nbtTagCompound.getShort("mID") & '\uffff';
                  Object[] mtesArray = getMtes();
                  if (mtesArray != null && short2 < mtesArray.length && mtesArray[short2] != null) {
                     Class class2 = mtesArray[short2].getClass();
                     String text3 = class2.getSimpleName().toLowerCase(java.util.Locale.ROOT);
                     if (text3.contains("catalyst")) {
                        return MultiblockHighlighter.Role.CATALYST;
                     }

                     if (text3.contains("maintenance") || text3.contains("drone") || text3.contains("autotap")) {
                        return MultiblockHighlighter.Role.MAINT;
                     }

                     if (text3.contains("muffler")) {
                        return MultiblockHighlighter.Role.MUFFLER;
                     }

                     if (text3.contains("dynamo") || text3.contains("lasersource")) {
                        return MultiblockHighlighter.Role.DYNAMO;
                     }

                     if (text3.contains("energy") || text3.contains("lasertarget")) {
                        return MultiblockHighlighter.Role.ENERGY;
                     }

                     if (text3.contains("inputbus") || text3.contains("bus") && (text3.contains("input") || text3.contains("stocking"))) {
                        return MultiblockHighlighter.Role.INPUT_BUS;
                     }

                     if (text3.contains("outputbus") || text3.contains("bus") && text3.contains("output")) {
                        return MultiblockHighlighter.Role.OUTPUT_BUS;
                     }

                     if (text3.contains("hatchinput") || text3.contains("input") && text3.contains("hatch") && !text3.contains("bus")) {
                        return MultiblockHighlighter.Role.INPUT_HATCH;
                     }

                     if (text3.contains("hatchoutput") || text3.contains("output") && text3.contains("hatch") && !text3.contains("bus")) {
                        return MultiblockHighlighter.Role.OUTPUT_HATCH;
                     }

                     if (text3.contains("dataaccess") || text3.contains("data") && text3.contains("hatch") || text3.contains("optical")) {
                        return MultiblockHighlighter.Role.DATA_ACCESS;
                     }

                     if (text3.contains("param") || text3.contains("rack") || text3.contains("overclock")) {
                        return MultiblockHighlighter.Role.PARAM_HATCH;
                     }

                     if (text3.contains("rotor") || text3.contains("turbine") && text3.contains("hatch")) {
                        return MultiblockHighlighter.Role.ROTOR;
                     }

                     if (text3.contains("hatch")
                        || text3.contains("bus")
                        || text3.contains("uncertainty")
                        || text3.contains("sensor")
                        || text3.contains("radio")
                        || text3.contains("accelerator")
                        || text3.contains("essentia")
                        || text3.contains("parallel")
                        || text3.contains("wireless")) {
                        return MultiblockHighlighter.Role.TIER_HATCH;
                     }

                     if (isControllerClass(class2)) {
                        return MultiblockHighlighter.Role.CONTROLLER;
                     }
                  }
               }
            }

            return null;
         } else if (text2.contains("catalyst")) {
            return MultiblockHighlighter.Role.CATALYST;
         } else if (!text2.contains("gt.blockcasings5") && !text2.contains("coil") && !text2.contains("solenoid")) {
            if (text2.contains("bw.glas")
               || text2.contains("borosilicate")
               || text2.contains("reinforced") && text2.contains("glas")
               || text2.contains("optical") && text2.contains("glas")
               || text2.contains("laminate") && text2.contains("glas")
               || text2.contains("warded")) {
               return MultiblockHighlighter.Role.GLASS;
            } else if (!text2.contains("capacitor")
               && !text2.contains("lapotronic")
               && !text2.contains("tfft")
               && !text2.contains("energycell")
               && !text2.contains("field.storage")) {
               if (!text2.contains("pipe") || !text2.contains("casing") && !text2.contains("box") && !text2.contains("block")) {
                  if (text2.contains("unit_casing")
                     || text2.contains("component_casing")
                     || text2.contains("gt.blockcasings8")
                     || text2.contains("chassis")
                     || text2.contains("motor")
                     || text2.contains("accelerator_track")) {
                     return MultiblockHighlighter.Role.UNIT_CASING;
                  } else if (text2.contains("manipulator")
                     || text2.contains("shielding")
                     || text2.contains("spacetime")
                     || text2.contains("dilation")
                     || text2.contains("stabilis")) {
                     return MultiblockHighlighter.Role.MANIPULATOR;
                  } else if (text2.contains("piston_block") || text2.contains("protective") || text2.contains("super_chest")) {
                     return MultiblockHighlighter.Role.PISTON;
                  } else {
                     return !text2.contains("essentia") && !text2.contains("alchem") ? null : MultiblockHighlighter.Role.ESSENTIA;
                  }
               } else {
                  return MultiblockHighlighter.Role.PIPE_CASING;
               }
            } else {
               return MultiblockHighlighter.Role.CAPACITOR;
            }
         } else {
            return MultiblockHighlighter.Role.COIL;
         }
      } else {
         return null;
      }
   }

   private static void rebuildIfNeeded(SchematicWorld schematicWorld) {
      if (schematicWorld == null) {
         invalidate();
         return;
      }
      if (schematicWorld.position.x != lastOriginX || schematicWorld.position.y != lastOriginY || schematicWorld.position.z != lastOriginZ) {
         lastOriginX = schematicWorld.position.x;
         lastOriginY = schematicWorld.position.y;
         lastOriginZ = schematicWorld.position.z;
         // Markers are relative to the schematic: a move only needs a new look at what is already placed.
         lastTickCheck = -999;
      }
      if (schematicWorld != lastSchematic) {
         lastSchematic = schematicWorld;
         markers.clear();
         totalCounts.clear();
         missingCounts.clear();
         hasMultiblockContent = false;
         int width = schematicWorld.getWidth();
         int height = schematicWorld.getHeight();
         int length2 = schematicWorld.getLength();
         if (width > 0 && height > 0 && length2 > 0 && (long)width * height * length2 <= 200000L) {
            for (int index = 0; index < height; index++) {
               for (int index2 = 0; index2 < length2; index2++) {
                  for (int index3 = 0; index3 < width; index3++) {
                     Block block2 = schematicWorld.getBlock(index3, index, index2);
                     if (block2 != null && block2 != Blocks.air) {
                        int blockMetadata = schematicWorld.getBlockMetadata(index3, index, index2);
                        MultiblockHighlighter.Role role2 = classifyBlock(schematicWorld, index3, index, index2, block2, blockMetadata);
                        if (role2 != null) {
                           if (markers.size() < 800) {
                              markers.add(new MultiblockHighlighter.Marker(index3, index, index2, block2, blockMetadata, role2));
                           }

                           totalCounts.put(role2, (totalCounts.containsKey(role2) ? totalCounts.get(role2) : 0) + 1);
                           hasMultiblockContent = true;
                        }
                     }
                  }
               }
            }

            boolean containsKey2 = totalCounts.containsKey(MultiblockHighlighter.Role.ENERGY)
               || totalCounts.containsKey(MultiblockHighlighter.Role.INPUT_BUS)
               || totalCounts.containsKey(MultiblockHighlighter.Role.OUTPUT_BUS)
               || totalCounts.containsKey(MultiblockHighlighter.Role.INPUT_HATCH)
               || totalCounts.containsKey(MultiblockHighlighter.Role.OUTPUT_HATCH)
               || totalCounts.containsKey(MultiblockHighlighter.Role.MAINT)
               || totalCounts.containsKey(MultiblockHighlighter.Role.MUFFLER);
            if (totalCounts.containsKey(MultiblockHighlighter.Role.CONTROLLER) && !containsKey2) {
               int value = 0;

               for (int index4 = 0; index4 < height && value < 160 && markers.size() < 800; index4++) {
                  for (int index5 = 0; index5 < length2 && value < 160 && markers.size() < 800; index5++) {
                     for (int index6 = 0; index6 < width && value < 160 && markers.size() < 800; index6++) {
                        Block block3 = schematicWorld.getBlock(index6, index4, index5);
                        if (block3 != null && block3 != Blocks.air) {
                           String text = "";

                           try {
                              text = block3.getUnlocalizedName();
                           } catch (Throwable throwable) {
                           }

                           if (text != null) {
                              String text2 = text.toLowerCase(java.util.Locale.ROOT);
                              if (text2.contains("casing")) {
                                 boolean airBlock = index6 == 0
                                    || index6 == width - 1
                                    || index4 == 0
                                    || index4 == height - 1
                                    || index5 == 0
                                    || index5 == length2 - 1
                                    || schematicWorld.isAirBlock(index6 + 1, index4, index5)
                                    || schematicWorld.isAirBlock(index6 - 1, index4, index5)
                                    || schematicWorld.isAirBlock(index6, index4 + 1, index5)
                                    || schematicWorld.isAirBlock(index6, index4 - 1, index5)
                                    || schematicWorld.isAirBlock(index6, index4, index5 + 1)
                                    || schematicWorld.isAirBlock(index6, index4, index5 - 1);
                                 if (airBlock) {
                                    markers.add(
                                       new MultiblockHighlighter.Marker(
                                          index6, index4, index5, block3, schematicWorld.getBlockMetadata(index6, index4, index5), MultiblockHighlighter.Role.ANY_HATCH
                                       )
                                    );
                                    value++;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (value > 0) {
                  totalCounts.put(MultiblockHighlighter.Role.ANY_HATCH, value);
                  hasMultiblockContent = true;
               }
            }

            lastTickCheck = -999;
         }
      }
   }

   private static void refreshPlacement(SchematicWorld schematicWorld, World world2, int value) {
      if (world2 != null && !markers.isEmpty()) {
         if (Math.abs(value - lastTickCheck) >= 10) {
            lastTickCheck = value;
            missingCounts.clear();

            for (int index = 0; index < markers.size(); index++) {
               MultiblockHighlighter.Marker marker = markers.get(index);
               int value2 = schematicWorld.position.x + marker.lx;
               int value3 = schematicWorld.position.y + marker.ly;
               int value4 = schematicWorld.position.z + marker.lz;
               Block block2 = world2.getBlock(value2, value3, value4);
               boolean flag = block2 == marker.expectedBlock;
               marker.placed = flag;
               if (!flag) {
                  missingCounts.put(marker.role, (missingCounts.containsKey(marker.role) ? missingCounts.get(marker.role) : 0) + 1);
               }
            }
         }
      }
   }

   public static void renderWorld(float amount) {
      if (enabled) {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2 != null && minecraft2.thePlayer != null && minecraft2.theWorld != null) {
            SchematicWorld schematicWorld = ClientProxy.schematic;
            if (schematicWorld == null) {
               invalidate();
            } else if (schematicWorld.isRendering) {
               rebuildIfNeeded(schematicWorld);
               if (hasMultiblockContent && !markers.isEmpty()) {
                  refreshPlacement(schematicWorld, minecraft2.theWorld, minecraft2.thePlayer.ticksExisted);
                  double amount2 = minecraft2.thePlayer.lastTickPosX + (minecraft2.thePlayer.posX - minecraft2.thePlayer.lastTickPosX) * amount;
                  double amount3 = minecraft2.thePlayer.lastTickPosY + (minecraft2.thePlayer.posY - minecraft2.thePlayer.lastTickPosY) * amount;
                  double amount4 = minecraft2.thePlayer.lastTickPosZ + (minecraft2.thePlayer.posZ - minecraft2.thePlayer.lastTickPosZ) * amount;
                  GL11.glPushAttrib(24836);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2884);
                  GL11.glEnable(3042);
                  OpenGlHelper.glBlendFunc(770, 771, 1, 0);
                  GL11.glDepthMask(false);
                  GL11.glDisable(2929);
                  GL11.glLineWidth(1.5F);
                  float max2 = Math.max(0.1F, Math.min(2.0F, ModConfig.highlightBrightness));
                  float max3 = Math.max(0.05F, Math.min(1.0F, 0.48F * max2));
                  float max4 = Math.max(0.03F, Math.min(0.85F, 0.26F * max2));
                  float amount5 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F;
                  Tessellator tessellator = Tessellator.instance;

                  for (int index = 0; index < markers.size(); index++) {
                     MultiblockHighlighter.Marker marker = markers.get(index);
                     if (!marker.placed) {
                        double amount6 = schematicWorld.position.x + marker.lx - amount2;
                        double amount7 = schematicWorld.position.y + marker.ly - amount3;
                        double amount8 = schematicWorld.position.z + marker.lz - amount4;
                        float amount9 = marker.role.r;
                        float amount10 = marker.role.g;
                        float amount11 = marker.role.b;
                        if (marker.role == MultiblockHighlighter.Role.ANY_HATCH) {
                           float amount12 = (amount5 + (marker.lx + marker.ly + marker.lz) * 0.04F) % 1.0F;
                           int hsBtoRGB = Color.HSBtoRGB(amount12, 0.78F, 1.0F);
                           amount9 = (hsBtoRGB >> 16 & 0xFF) / 255.0F;
                           amount10 = (hsBtoRGB >> 8 & 0xFF) / 255.0F;
                           amount11 = (hsBtoRGB & 0xFF) / 255.0F;
                        }

                        GL11.glColor4f(amount9, amount10, amount11, max3);
                        drawBoxEdges(tessellator, amount6 + 0.02, amount7 + 0.02, amount8 + 0.02, amount6 + 0.98, amount7 + 0.98, amount8 + 0.98);
                        GL11.glColor4f(amount9, amount10, amount11, max4);
                        drawBoxFill(tessellator, amount6 + 0.37, amount7 + 0.37, amount8 + 0.37, amount6 + 0.63, amount7 + 0.63, amount8 + 0.63);
                     }
                  }

                  GL11.glEnable(2929);
                  GL11.glDepthMask(true);
                  GL11.glPopAttrib();
               }
            }
         }
      }
   }

   public static void renderHud(int value, int value2) {
      if (enabled) {
         Minecraft minecraft2 = Minecraft.getMinecraft();
         if (minecraft2 != null && minecraft2.thePlayer != null && minecraft2.theWorld != null) {
            if (minecraft2.currentScreen == null) {
               SchematicWorld schematicWorld = ClientProxy.schematic;
               if (schematicWorld != null && schematicWorld.isRendering) {
                  rebuildIfNeeded(schematicWorld);
                  if (hasMultiblockContent && !totalCounts.isEmpty()) {
                     refreshPlacement(schematicWorld, minecraft2.theWorld, minecraft2.thePlayer.ticksExisted);
                     FontRenderer fontRenderer2 = AnsFont.get();
                     HUD_ROWS.clear();
                     List list = HUD_ROWS;
                     MultiblockHighlighter.Role[] roleArray = MultiblockHighlighter.Role.values();

                     for (int index = 0; index < roleArray.length; index++) {
                        if (totalCounts.containsKey(roleArray[index])) {
                           list.add(roleArray[index]);
                        }
                     }

                     if (!list.isEmpty()) {
                        float amount = 0.78F;
                        byte value3 = 6;
                        int value4 = (int)(value2 * 0.65F / amount);
                        short value5 = 148;
                        byte value6 = 11;
                        GL11.glPushMatrix();
                        GL11.glScalef(amount, amount, 1.0F);
                        if (collapsed) {
                           byte value7 = 16;
                           Gui.drawRect(value3, value4, value3 + 108, value4 + value7, DarkPurpleStyle.PANEL_BG);
                           Gui.drawRect(value3, value4, value3 + 108, value4 + 1, DarkPurpleStyle.ACCENT_GLOW);
                           fontRenderer2.drawStringWithShadow("§dПозиції §7(Alt+H [+])", value3 + 5, value4 + 4, -1);
                           GL11.glPopMatrix();
                        } else {
                           int min2 = Math.min(list.size(), Math.max(4, (int)((value2 - 48) / amount - value4) / value6));
                           int value8 = 17 + min2 * value6 + 4;
                           Gui.drawRect(value3, value4, value3 + value5, value4 + value8, DarkPurpleStyle.PANEL_BG);
                           Gui.drawRect(value3, value4, value3 + value5, value4 + 1, DarkPurpleStyle.ACCENT_GLOW);
                           Gui.drawRect(value3, value4 + value8 - 1, value3 + value5, value4 + value8, -11915654);
                           fontRenderer2.drawStringWithShadow("§dПозиції §7(Alt+H)", value3 + 5, value4 + 4, -1);
                           int value9 = value4 + 16;

                           for (int index2 = 0; index2 < min2; index2++) {
                              MultiblockHighlighter.Role role2 = (MultiblockHighlighter.Role)list.get(index2);
                              int get2 = totalCounts.containsKey(role2) ? totalCounts.get(role2) : 0;
                              int get3 = missingCounts.containsKey(role2) ? missingCounts.get(role2) : 0;
                              int value10 = role2.argb;
                              if (role2 == MultiblockHighlighter.Role.ANY_HATCH) {
                                 float amount2 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F;
                                 value10 = 0xFF000000 | Color.HSBtoRGB(amount2, 0.8F, 1.0F) & 16777215;
                              }

                              Gui.drawRect(value3 + 5, value9 + 1, value3 + 12, value9 + 8, value10);
                              fontRenderer2.drawStringWithShadow(role2.label, value3 + 16, value9, get3 > 0 ? -1315856 : -6693462);
                              String text = get3 > 0 ? "§c" + get3 + "§7/" + get2 : "§a✓";
                              int stringWidth = fontRenderer2.getStringWidth(text);
                              fontRenderer2.drawStringWithShadow(text, value3 + value5 - 5 - stringWidth, value9, -1);
                              value9 += value6;
                           }

                           GL11.glPopMatrix();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void drawBoxFill(Tessellator tessellator, double amount, double amount2, double amount3, double amount4, double amount5, double amount6) {
      tessellator.startDrawingQuads();
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount2, amount3);
      tessellator.addVertex(amount, amount2, amount6);
      tessellator.addVertex(amount, amount5, amount6);
      tessellator.addVertex(amount, amount5, amount3);
      tessellator.addVertex(amount4, amount2, amount3);
      tessellator.addVertex(amount4, amount5, amount3);
      tessellator.addVertex(amount4, amount5, amount6);
      tessellator.addVertex(amount4, amount2, amount6);
      tessellator.draw();
   }

   private static void drawBoxEdges(Tessellator tessellator, double amount, double amount2, double amount3, double amount4, double amount5, double amount6) {
      tessellator.startDrawing(1);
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

   private static class Marker {
      final int lx;
      final int ly;
      final int lz;
      final Block expectedBlock;
      final int expectedMeta;
      final MultiblockHighlighter.Role role;
      boolean placed;

      Marker(int value, int value2, int value3, Block block2, int value4, MultiblockHighlighter.Role role2) {
         this.lx = value;
         this.ly = value2;
         this.lz = value3;
         this.expectedBlock = block2;
         this.expectedMeta = value4;
         this.role = role2;
      }
   }

   public static enum Role {
      CONTROLLER("Контролер", -1, 1.0F, 1.0F, 1.0F),
      ANY_HATCH("Будь-який люк/шлюз", -43521, 1.0F, 0.35F, 1.0F),
      ENERGY("Енерговвод", -50384, 1.0F, 0.23F, 0.19F),
      DYNAMO("Динамо-люк", -38559, 1.0F, 0.41F, 0.38F),
      INPUT_BUS("Вх. люк (предм.)", -13318311, 0.2F, 0.78F, 0.35F),
      OUTPUT_BUS("Вих. люк (предм.)", -5972478, 0.64F, 0.87F, 0.01F),
      INPUT_HATCH("Вх. шлюз (рід.)", -16087809, 0.04F, 0.52F, 1.0F),
      OUTPUT_HATCH("Вих. шлюз (рід.)", -13455898, 0.2F, 0.68F, 0.9F),
      MAINT("Тех. люк", -4236558, 0.75F, 0.35F, 0.95F),
      MUFFLER("Вихлоп", -27392, 1.0F, 0.58F, 0.0F),
      CATALYST("Каталізатор", -53870, 1.0F, 0.18F, 0.57F),
      DATA_ACCESS("Data / Доступ", -16714284, 0.0F, 0.96F, 0.83F),
      PARAM_HATCH("Параметр / Rack", -10593050, 0.37F, 0.36F, 0.9F),
      ROTOR("Ротор / Турбіна", -3761043, 0.78F, 0.61F, 0.43F),
      TIER_HATCH("Спец. люк (Ін.)", -24822, 1.0F, 0.62F, 0.04F),
      COIL("Котушки", -10742, 1.0F, 0.84F, 0.04F),
      GLASS("Спец. скло", -1710614, 0.9F, 0.9F, 0.92F),
      CAPACITOR("Конденсатор / LSC", -10169601, 0.39F, 0.82F, 1.0F),
      PIPE_CASING("Трубний корпус", -7434605, 0.56F, 0.56F, 0.58F),
      UNIT_CASING("Електр. / Мотор", -8586240, 0.49F, 0.99F, 0.0F),
      MANIPULATOR("Маніпулятор / Щит", -2461482, 0.85F, 0.44F, 0.84F),
      PISTON("Поршень / Захист", -2968436, 0.82F, 0.71F, 0.55F),
      ESSENTIA("Есенція / Алхім.", -6596170, 0.61F, 0.35F, 0.71F);

      public final String label;
      public final int argb;
      public final float r;
      public final float g;
      public final float b;

      private Role(String nullxx, int nullxxx, float nullxxxx, float nullxxxxx, float nullxxxxxx) {
         this.label = nullxx;
         this.argb = nullxxx;
         this.r = nullxxxx;
         this.g = nullxxxxx;
         this.b = nullxxxxxx;
      }
   }
}
