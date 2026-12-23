package com.ans.autobuilder.client.editor;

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
         String[] var0 = new String[]{"gregtech.api.GregTechAPI", "gregtech.api.GregTech_API"};

         for (int var1 = 0; var1 < var0.length; var1++) {
            try {
               Class var2 = Class.forName(var0[var1]);
               Field var3 = var2.getField("METATILEENTITIES");
               Object var4 = var3.get(null);
               if (var4 instanceof Object[]) {
                  cachedMtes = (Object[])var4;
                  return cachedMtes;
               }
            } catch (Throwable var5) {
            }
         }

         return null;
      }
   }

   private static boolean isControllerClass(Class<?> var0) {
      for (Class var1 = var0; var1 != null && var1 != Object.class; var1 = var1.getSuperclass()) {
         String var2 = var1.getSimpleName();
         if (var2.contains("MultiBlockBase")
            || var2.contains("MultiblockBase")
            || var2.contains("MTEMultiBlockBase")
            || var2.contains("EnhancedMultiBlockBase")
            || var2.contains("ExtendedPowerMultiBlockBase")) {
            return true;
         }
      }

      return false;
   }

   private static MultiblockHighlighter.Role classifyBlock(SchematicWorld var0, int var1, int var2, int var3, Block var4, int var5) {
      if (var4 != null && var4 != Blocks.field_150350_a) {
         String var6 = "";

         try {
            var6 = var4.func_149739_a();
            if (var6 == null) {
               var6 = "";
            }
         } catch (Throwable var16) {
         }

         String var7 = var6.toLowerCase();
         if (var7.contains("gt.blockmachines")) {
            TileEntity var8 = null;

            try {
               var8 = var0.func_147438_o(var1, var2, var3);
            } catch (Throwable var15) {
            }

            if (var8 != null) {
               NBTTagCompound var9 = new NBTTagCompound();

               try {
                  var8.func_145841_b(var9);
               } catch (Throwable var14) {
               }

               if (var9.func_74764_b("mID")) {
                  int var10 = var9.func_74765_d("mID") & '\uffff';
                  Object[] var11 = getMtes();
                  if (var11 != null && var10 < var11.length && var11[var10] != null) {
                     Class var12 = var11[var10].getClass();
                     String var13 = var12.getSimpleName().toLowerCase();
                     if (var13.contains("catalyst")) {
                        return MultiblockHighlighter.Role.CATALYST;
                     }

                     if (var13.contains("maintenance") || var13.contains("drone") || var13.contains("autotap")) {
                        return MultiblockHighlighter.Role.MAINT;
                     }

                     if (var13.contains("muffler")) {
                        return MultiblockHighlighter.Role.MUFFLER;
                     }

                     if (var13.contains("dynamo") || var13.contains("lasersource")) {
                        return MultiblockHighlighter.Role.DYNAMO;
                     }

                     if (var13.contains("energy") || var13.contains("lasertarget")) {
                        return MultiblockHighlighter.Role.ENERGY;
                     }

                     if (var13.contains("inputbus") || var13.contains("bus") && (var13.contains("input") || var13.contains("stocking"))) {
                        return MultiblockHighlighter.Role.INPUT_BUS;
                     }

                     if (var13.contains("outputbus") || var13.contains("bus") && var13.contains("output")) {
                        return MultiblockHighlighter.Role.OUTPUT_BUS;
                     }

                     if (var13.contains("hatchinput") || var13.contains("input") && var13.contains("hatch") && !var13.contains("bus")) {
                        return MultiblockHighlighter.Role.INPUT_HATCH;
                     }

                     if (var13.contains("hatchoutput") || var13.contains("output") && var13.contains("hatch") && !var13.contains("bus")) {
                        return MultiblockHighlighter.Role.OUTPUT_HATCH;
                     }

                     if (var13.contains("dataaccess") || var13.contains("data") && var13.contains("hatch") || var13.contains("optical")) {
                        return MultiblockHighlighter.Role.DATA_ACCESS;
                     }

                     if (var13.contains("param") || var13.contains("rack") || var13.contains("overclock")) {
                        return MultiblockHighlighter.Role.PARAM_HATCH;
                     }

                     if (var13.contains("rotor") || var13.contains("turbine") && var13.contains("hatch")) {
                        return MultiblockHighlighter.Role.ROTOR;
                     }

                     if (var13.contains("hatch")
                        || var13.contains("bus")
                        || var13.contains("uncertainty")
                        || var13.contains("sensor")
                        || var13.contains("radio")
                        || var13.contains("accelerator")
                        || var13.contains("essentia")
                        || var13.contains("parallel")
                        || var13.contains("wireless")) {
                        return MultiblockHighlighter.Role.TIER_HATCH;
                     }

                     if (isControllerClass(var12)) {
                        return MultiblockHighlighter.Role.CONTROLLER;
                     }
                  }
               }
            }

            return null;
         } else if (var7.contains("catalyst")) {
            return MultiblockHighlighter.Role.CATALYST;
         } else if (!var7.contains("gt.blockcasings5") && !var7.contains("coil") && !var7.contains("solenoid")) {
            if (var7.contains("bw.glas")
               || var7.contains("borosilicate")
               || var7.contains("reinforced") && var7.contains("glas")
               || var7.contains("optical") && var7.contains("glas")
               || var7.contains("laminate") && var7.contains("glas")
               || var7.contains("warded")) {
               return MultiblockHighlighter.Role.GLASS;
            } else if (!var7.contains("capacitor")
               && !var7.contains("lapotronic")
               && !var7.contains("tfft")
               && !var7.contains("energycell")
               && !var7.contains("field.storage")) {
               if (!var7.contains("pipe") || !var7.contains("casing") && !var7.contains("box") && !var7.contains("block")) {
                  if (var7.contains("unit_casing")
                     || var7.contains("component_casing")
                     || var7.contains("gt.blockcasings8")
                     || var7.contains("chassis")
                     || var7.contains("motor")
                     || var7.contains("accelerator_track")) {
                     return MultiblockHighlighter.Role.UNIT_CASING;
                  } else if (var7.contains("manipulator")
                     || var7.contains("shielding")
                     || var7.contains("spacetime")
                     || var7.contains("dilation")
                     || var7.contains("stabilis")) {
                     return MultiblockHighlighter.Role.MANIPULATOR;
                  } else if (var7.contains("piston_block") || var7.contains("protective") || var7.contains("super_chest")) {
                     return MultiblockHighlighter.Role.PISTON;
                  } else {
                     return !var7.contains("essentia") && !var7.contains("alchem") ? null : MultiblockHighlighter.Role.ESSENTIA;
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

   private static void rebuildIfNeeded(SchematicWorld var0) {
      if (var0 == null) {
         invalidate();
      } else if (var0 != lastSchematic || var0.position.x != lastOriginX || var0.position.y != lastOriginY || var0.position.z != lastOriginZ) {
         lastSchematic = var0;
         lastOriginX = var0.position.x;
         lastOriginY = var0.position.y;
         lastOriginZ = var0.position.z;
         markers.clear();
         totalCounts.clear();
         missingCounts.clear();
         hasMultiblockContent = false;
         int var1 = var0.getWidth();
         int var2 = var0.func_72800_K();
         int var3 = var0.getLength();
         if (var1 > 0 && var2 > 0 && var3 > 0 && (long)var1 * var2 * var3 <= 200000L) {
            for (int var4 = 0; var4 < var2; var4++) {
               for (int var5 = 0; var5 < var3; var5++) {
                  for (int var6 = 0; var6 < var1; var6++) {
                     Block var7 = var0.func_147439_a(var6, var4, var5);
                     if (var7 != null && var7 != Blocks.field_150350_a) {
                        int var8 = var0.func_72805_g(var6, var4, var5);
                        MultiblockHighlighter.Role var9 = classifyBlock(var0, var6, var4, var5, var7, var8);
                        if (var9 != null) {
                           if (markers.size() < 800) {
                              markers.add(new MultiblockHighlighter.Marker(var6, var4, var5, var7, var8, var9));
                           }

                           totalCounts.put(var9, (totalCounts.containsKey(var9) ? totalCounts.get(var9) : 0) + 1);
                           hasMultiblockContent = true;
                        }
                     }
                  }
               }
            }

            boolean var14 = totalCounts.containsKey(MultiblockHighlighter.Role.ENERGY)
               || totalCounts.containsKey(MultiblockHighlighter.Role.INPUT_BUS)
               || totalCounts.containsKey(MultiblockHighlighter.Role.OUTPUT_BUS)
               || totalCounts.containsKey(MultiblockHighlighter.Role.INPUT_HATCH)
               || totalCounts.containsKey(MultiblockHighlighter.Role.OUTPUT_HATCH)
               || totalCounts.containsKey(MultiblockHighlighter.Role.MAINT)
               || totalCounts.containsKey(MultiblockHighlighter.Role.MUFFLER);
            if (totalCounts.containsKey(MultiblockHighlighter.Role.CONTROLLER) && !var14) {
               int var15 = 0;

               for (int var16 = 0; var16 < var2 && var15 < 160 && markers.size() < 800; var16++) {
                  for (int var17 = 0; var17 < var3 && var15 < 160 && markers.size() < 800; var17++) {
                     for (int var18 = 0; var18 < var1 && var15 < 160 && markers.size() < 800; var18++) {
                        Block var19 = var0.func_147439_a(var18, var16, var17);
                        if (var19 != null && var19 != Blocks.field_150350_a) {
                           String var10 = "";

                           try {
                              var10 = var19.func_149739_a();
                           } catch (Throwable var13) {
                           }

                           if (var10 != null) {
                              String var11 = var10.toLowerCase();
                              if (var11.contains("casing")) {
                                 boolean var12 = var18 == 0
                                    || var18 == var1 - 1
                                    || var16 == 0
                                    || var16 == var2 - 1
                                    || var17 == 0
                                    || var17 == var3 - 1
                                    || var0.func_147437_c(var18 + 1, var16, var17)
                                    || var0.func_147437_c(var18 - 1, var16, var17)
                                    || var0.func_147437_c(var18, var16 + 1, var17)
                                    || var0.func_147437_c(var18, var16 - 1, var17)
                                    || var0.func_147437_c(var18, var16, var17 + 1)
                                    || var0.func_147437_c(var18, var16, var17 - 1);
                                 if (var12) {
                                    markers.add(
                                       new MultiblockHighlighter.Marker(
                                          var18, var16, var17, var19, var0.func_72805_g(var18, var16, var17), MultiblockHighlighter.Role.ANY_HATCH
                                       )
                                    );
                                    var15++;
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var15 > 0) {
                  totalCounts.put(MultiblockHighlighter.Role.ANY_HATCH, var15);
                  hasMultiblockContent = true;
               }
            }

            lastTickCheck = -999;
         }
      }
   }

   private static void refreshPlacement(SchematicWorld var0, World var1, int var2) {
      if (var1 != null && !markers.isEmpty()) {
         if (Math.abs(var2 - lastTickCheck) >= 10) {
            lastTickCheck = var2;
            missingCounts.clear();

            for (int var3 = 0; var3 < markers.size(); var3++) {
               MultiblockHighlighter.Marker var4 = markers.get(var3);
               int var5 = var0.position.x + var4.lx;
               int var6 = var0.position.y + var4.ly;
               int var7 = var0.position.z + var4.lz;
               Block var8 = var1.func_147439_a(var5, var6, var7);
               boolean var9 = var8 == var4.expectedBlock;
               var4.placed = var9;
               if (!var9) {
                  missingCounts.put(var4.role, (missingCounts.containsKey(var4.role) ? missingCounts.get(var4.role) : 0) + 1);
               }
            }
         }
      }
   }

   public static void renderWorld(float var0) {
      if (enabled) {
         Minecraft var1 = Minecraft.func_71410_x();
         if (var1 != null && var1.field_71439_g != null && var1.field_71441_e != null) {
            SchematicWorld var2 = ClientProxy.schematic;
            if (var2 == null) {
               invalidate();
            } else if (var2.isRendering) {
               rebuildIfNeeded(var2);
               if (hasMultiblockContent && !markers.isEmpty()) {
                  refreshPlacement(var2, var1.field_71441_e, var1.field_71439_g.field_70173_aa);
                  double var3 = var1.field_71439_g.field_70142_S + (var1.field_71439_g.field_70165_t - var1.field_71439_g.field_70142_S) * var0;
                  double var5 = var1.field_71439_g.field_70137_T + (var1.field_71439_g.field_70163_u - var1.field_71439_g.field_70137_T) * var0;
                  double var7 = var1.field_71439_g.field_70136_U + (var1.field_71439_g.field_70161_v - var1.field_71439_g.field_70136_U) * var0;
                  GL11.glPushAttrib(24836);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2884);
                  GL11.glEnable(3042);
                  OpenGlHelper.func_148821_a(770, 771, 1, 0);
                  GL11.glDepthMask(false);
                  GL11.glDisable(2929);
                  GL11.glLineWidth(1.5F);
                  float var9 = Math.max(0.1F, Math.min(2.0F, ModConfig.highlightBrightness));
                  float var10 = Math.max(0.05F, Math.min(1.0F, 0.48F * var9));
                  float var11 = Math.max(0.03F, Math.min(0.85F, 0.26F * var9));
                  float var12 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F;
                  Tessellator var13 = Tessellator.field_78398_a;

                  for (int var14 = 0; var14 < markers.size(); var14++) {
                     MultiblockHighlighter.Marker var15 = markers.get(var14);
                     if (!var15.placed) {
                        double var16 = var2.position.x + var15.lx - var3;
                        double var18 = var2.position.y + var15.ly - var5;
                        double var20 = var2.position.z + var15.lz - var7;
                        float var22 = var15.role.r;
                        float var23 = var15.role.g;
                        float var24 = var15.role.b;
                        if (var15.role == MultiblockHighlighter.Role.ANY_HATCH) {
                           float var25 = (var12 + (var15.lx + var15.ly + var15.lz) * 0.04F) % 1.0F;
                           int var26 = Color.HSBtoRGB(var25, 0.78F, 1.0F);
                           var22 = (var26 >> 16 & 0xFF) / 255.0F;
                           var23 = (var26 >> 8 & 0xFF) / 255.0F;
                           var24 = (var26 & 0xFF) / 255.0F;
                        }

                        GL11.glColor4f(var22, var23, var24, var10);
                        drawBoxEdges(var13, var16 + 0.02, var18 + 0.02, var20 + 0.02, var16 + 0.98, var18 + 0.98, var20 + 0.98);
                        GL11.glColor4f(var22, var23, var24, var11);
                        drawBoxFill(var13, var16 + 0.37, var18 + 0.37, var20 + 0.37, var16 + 0.63, var18 + 0.63, var20 + 0.63);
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

   public static void renderHud(int var0, int var1) {
      if (enabled) {
         Minecraft var2 = Minecraft.func_71410_x();
         if (var2 != null && var2.field_71439_g != null && var2.field_71441_e != null) {
            if (var2.field_71462_r == null) {
               SchematicWorld var3 = ClientProxy.schematic;
               if (var3 != null && var3.isRendering) {
                  rebuildIfNeeded(var3);
                  if (hasMultiblockContent && !totalCounts.isEmpty()) {
                     refreshPlacement(var3, var2.field_71441_e, var2.field_71439_g.field_70173_aa);
                     FontRenderer var4 = var2.field_71466_p;
                     HUD_ROWS.clear();
                     List var5 = HUD_ROWS;
                     MultiblockHighlighter.Role[] var6 = MultiblockHighlighter.Role.values();

                     for (int var7 = 0; var7 < var6.length; var7++) {
                        if (totalCounts.containsKey(var6[var7])) {
                           var5.add(var6[var7]);
                        }
                     }

                     if (!var5.isEmpty()) {
                        float var22 = 0.78F;
                        byte var8 = 6;
                        int var9 = (int)(var1 * 0.65F / var22);
                        short var10 = 148;
                        byte var11 = 11;
                        GL11.glPushMatrix();
                        GL11.glScalef(var22, var22, 1.0F);
                        if (collapsed) {
                           byte var23 = 16;
                           Gui.func_73734_a(var8, var9, var8 + 108, var9 + var23, -1474948828);
                           Gui.func_73734_a(var8, var9, var8 + 108, var9 + 1, -7447322);
                           var4.func_78261_a("§dПозиції §7(Alt+H [+])", var8 + 5, var9 + 4, -1);
                           GL11.glPopMatrix();
                        } else {
                           int var12 = Math.min(var5.size(), Math.max(4, (int)((var1 - 48) / var22 - var9) / var11));
                           int var13 = 17 + var12 * var11 + 4;
                           Gui.func_73734_a(var8, var9, var8 + var10, var9 + var13, -1474948828);
                           Gui.func_73734_a(var8, var9, var8 + var10, var9 + 1, -7447322);
                           Gui.func_73734_a(var8, var9 + var13 - 1, var8 + var10, var9 + var13, -11915654);
                           var4.func_78261_a("§dПозиції §7(Alt+H)", var8 + 5, var9 + 4, -1);
                           int var14 = var9 + 16;

                           for (int var15 = 0; var15 < var12; var15++) {
                              MultiblockHighlighter.Role var16 = (MultiblockHighlighter.Role)var5.get(var15);
                              int var17 = totalCounts.containsKey(var16) ? totalCounts.get(var16) : 0;
                              int var18 = missingCounts.containsKey(var16) ? missingCounts.get(var16) : 0;
                              int var19 = var16.argb;
                              if (var16 == MultiblockHighlighter.Role.ANY_HATCH) {
                                 float var20 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F;
                                 var19 = 0xFF000000 | Color.HSBtoRGB(var20, 0.8F, 1.0F) & 16777215;
                              }

                              Gui.func_73734_a(var8 + 5, var14 + 1, var8 + 12, var14 + 8, var19);
                              var4.func_78261_a(var16.label, var8 + 16, var14, var18 > 0 ? -1315856 : -6693462);
                              String var24 = var18 > 0 ? "§c" + var18 + "§7/" + var17 : "§a✓";
                              int var21 = var4.func_78256_a(var24);
                              var4.func_78261_a(var24, var8 + var10 - 5 - var21, var14, -1);
                              var14 += var11;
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

   private static void drawBoxFill(Tessellator var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      var0.func_78382_b();
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78381_a();
   }

   private static void drawBoxEdges(Tessellator var0, double var1, double var3, double var5, double var7, double var9, double var11) {
      var0.func_78371_b(1);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var1, var3, var5);
      var0.func_78377_a(var1, var9, var5);
      var0.func_78377_a(var7, var3, var5);
      var0.func_78377_a(var7, var9, var5);
      var0.func_78377_a(var7, var3, var11);
      var0.func_78377_a(var7, var9, var11);
      var0.func_78377_a(var1, var3, var11);
      var0.func_78377_a(var1, var9, var11);
      var0.func_78381_a();
   }

   private static class Marker {
      final int lx;
      final int ly;
      final int lz;
      final Block expectedBlock;
      final int expectedMeta;
      final MultiblockHighlighter.Role role;
      boolean placed;

      Marker(int var1, int var2, int var3, Block var4, int var5, MultiblockHighlighter.Role var6) {
         this.lx = var1;
         this.ly = var2;
         this.lz = var3;
         this.expectedBlock = var4;
         this.expectedMeta = var5;
         this.role = var6;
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
