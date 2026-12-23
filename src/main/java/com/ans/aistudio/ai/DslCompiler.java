package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.core.StudioStats;
import com.ans.aistudio.editor.EditorTools;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class DslCompiler {
   private DslCompiler() {
   }

   public static StudioDocument compile(String var0) {
      return compile(var0, null);
   }

   public static StudioDocument compile(String var0, StudioDocument var1) {
      if (var0 != null && var0.length() <= 524288) {
         String var2 = extractJsonObject(var0);
         JsonObject var3 = new JsonParser().parse(var2).getAsJsonObject();
         String var4 = getString(var3, "name", "AI_Build");
         int var5 = clamp(getInt(var3, "width", 20), 4, 96);
         int var6 = clamp(getInt(var3, "height", 14), 4, 96);
         int var7 = clamp(getInt(var3, "length", 20), 4, 96);
         StudioDocument var8 = var1 == null ? new StudioDocument(var4, var5, var6, var7) : new StudioDocument(var1.getName(), 1, 1, 1);
         if (var1 != null) {
            var8.restoreSnapshot(var1.createSnapshot());
         }

         long var9 = 32000000L;
         long var11 = (long)var8.getWidth() * var8.getLength() * var8.getHeight();
         HashMap var13 = new HashMap();
         if (var3.has("palette") && var3.get("palette").isJsonObject()) {
            JsonObject var14 = var3.getAsJsonObject("palette");

            for (Entry var16 : var14.entrySet()) {
               var13.put((String)var16.getKey(), checkedBlock(((JsonElement)var16.getValue()).getAsString()));
            }
         }

         JsonArray var23 = var3.getAsJsonArray("ops");
         if (var23 != null && var23.size() >= 1 && var23.size() <= 512) {
            for (JsonElement var25 : var23) {
               JsonObject var17 = var25.getAsJsonObject();
               String var18 = getString(var17, "op", "").toLowerCase(Locale.ROOT);
               long var19 = var11;
               if ("set".equals(var18)) {
                  var19 = 1L;
               } else if (var18.contains("sphere") || var18.contains("cylinder") || var18.equals("dome")) {
                  long var21 = 2L * Math.max(1, getInt(var17, "r", 6)) + 1L;
                  var19 = var21 * var21 * (var18.contains("cylinder") ? Math.max(1, getInt(var17, "h", 8)) : var21);
               } else if ("box".equals(var18) || "hollow_box".equals(var18) || "clear".equals(var18) || "room".equals(var18)) {
                  var19 = span(var17, "x", var8.getWidth()) * span(var17, "y", var8.getHeight()) * span(var17, "z", var8.getLength());
               }

               if ((var9 -= var19) < 0L) {
                  throw new IllegalArgumentException("Work limit");
               }

               applyOp(var8, var17, var13);
            }

            if (var1 == null && StudioStats.compute(var8).solidBlocks == 0) {
               throw new IllegalArgumentException("Empty design");
            } else {
               return var8;
            }
         } else {
            throw new IllegalArgumentException("ops");
         }
      } else {
         throw new IllegalArgumentException("Response size");
      }
   }

   private static void applyOp(StudioDocument var0, JsonObject var1, Map<String, BlockEntry> var2) {
      String var3 = getString(var1, "op", "").toLowerCase();
      BlockEntry var4 = resolveBlock(getString(var1, "block", "minecraft:stonebrick"), var2);
      if ("box".equals(var3) || "hollow_box".equals(var3) || "room".equals(var3) || "clear".equals(var3)) {
         int var22 = getInt(var1, "x1", 0);
         int var30 = getInt(var1, "y1", 0);
         int var38 = getInt(var1, "z1", 0);
         int var45 = getInt(var1, "x2", var0.getWidth() - 1);
         int var51 = getInt(var1, "y2", var0.getHeight() - 1);
         int var55 = getInt(var1, "z2", var0.getLength() - 1);
         boolean var57 = "hollow_box".equals(var3) || "room".equals(var3);
         BlockEntry var60 = "clear".equals(var3) ? BlockEntry.AIR : var4;
         EditorTools.fillBox3D(var0, var22, var30, var38, var45, var51, var55, var60, var57);
      } else if ("floor".equals(var3)) {
         int var5 = getInt(var1, "y", 0);
         int var6 = getInt(var1, "x1", 0);
         int var7 = getInt(var1, "z1", 0);
         int var8 = getInt(var1, "x2", var0.getWidth() - 1);
         int var9 = getInt(var1, "z2", var0.getLength() - 1);
         EditorTools.fillBox3D(var0, var6, var5, var7, var8, var5, var9, var4, false);
      } else if ("cylinder".equals(var3) || "hollow_cylinder".equals(var3)) {
         int var21 = getInt(var1, "cx", var0.getWidth() / 2);
         int var29 = getInt(var1, "cz", var0.getLength() / 2);
         int var37 = getInt(var1, "y1", 0);
         int var44 = getInt(var1, "h", 8);
         int var50 = getInt(var1, "r", 5);
         EditorTools.fillCylinder3D(var0, var21, var37, var29, var44, var50, var4, "hollow_cylinder".equals(var3));
      } else if ("sphere".equals(var3) || "hollow_sphere".equals(var3) || "dome".equals(var3)) {
         int var20 = getInt(var1, "cx", var0.getWidth() / 2);
         int var28 = getInt(var1, "cy", var0.getHeight() / 2);
         int var36 = getInt(var1, "cz", var0.getLength() / 2);
         int var43 = getInt(var1, "r", 6);
         boolean var49 = !"sphere".equals(var3);
         boolean var54 = "dome".equals(var3);
         EditorTools.fillSphere3D(var0, var20, var28, var36, var43, var4, var49, var54);
      } else if ("pillars".equals(var3)) {
         int var15 = getInt(var1, "x1", 0);
         int var23 = getInt(var1, "z1", 0);
         int var31 = getInt(var1, "x2", var0.getWidth() - 1);
         int var39 = getInt(var1, "z2", var0.getLength() - 1);
         int var46 = getInt(var1, "y1", 0);
         int var10 = getInt(var1, "y2", var0.getHeight() - 1);
         int var11 = Math.max(2, getInt(var1, "step", 4));

         for (int var12 = var15; var12 <= var31; var12 += var11) {
            EditorTools.fillBox3D(var0, var12, var46, var23, var12, var10, var23, var4, false);
            EditorTools.fillBox3D(var0, var12, var46, var39, var12, var10, var39, var4, false);
         }

         for (int var58 = var23; var58 <= var39; var58 += var11) {
            EditorTools.fillBox3D(var0, var15, var46, var58, var15, var10, var58, var4, false);
            EditorTools.fillBox3D(var0, var31, var46, var58, var31, var10, var58, var4, false);
         }
      } else if ("roof_gable".equals(var3)) {
         int var16 = getInt(var1, "y", var0.getHeight() / 2);
         int var24 = getInt(var1, "x1", 0);
         int var32 = getInt(var1, "z1", 0);
         int var40 = getInt(var1, "x2", var0.getWidth() - 1);
         int var47 = getInt(var1, "z2", var0.getLength() - 1);
         int var52 = Math.max(1, (var40 - var24) / 2);

         for (int var56 = 0; var56 <= var52; var56++) {
            int var59 = var24 + var56;
            int var13 = var40 - var56;
            int var14 = var16 + var56;
            if (var14 >= var0.getHeight()) {
               break;
            }

            EditorTools.fillBox3D(var0, var59, var14, var32, var59, var14, var47, var4, false);
            EditorTools.fillBox3D(var0, var13, var14, var32, var13, var14, var47, var4, false);
         }
      } else if ("roof_pyramid".equals(var3)) {
         int var17 = getInt(var1, "y", var0.getHeight() / 2);
         int var25 = getInt(var1, "x1", 0);
         int var33 = getInt(var1, "z1", 0);
         int var41 = getInt(var1, "x2", var0.getWidth() - 1);
         int var48 = getInt(var1, "z2", var0.getLength() - 1);

         for (int var53 = 0; var25 + var53 <= var41 - var53 && var33 + var53 <= var48 - var53 && var17 + var53 < var0.getHeight(); var53++) {
            EditorTools.fillBox3D(var0, var25 + var53, var17 + var53, var33 + var53, var41 - var53, var17 + var53, var48 - var53, var4, false);
         }
      } else if ("set".equals(var3)) {
         int var18 = getInt(var1, "x", 0);
         int var26 = getInt(var1, "y", 0);
         int var34 = getInt(var1, "z", 0);
         var0.setBlockRaw(var18, var26, var34, var4);
      } else {
         if (!"replace".equals(var3)) {
            throw new IllegalArgumentException("Unknown op");
         }

         BlockEntry var19 = resolveBlock(getString(var1, "target", "minecraft:stone"), var2);

         for (int var27 = 0; var27 < var0.getHeight(); var27++) {
            for (int var35 = 0; var35 < var0.getLength(); var35++) {
               for (int var42 = 0; var42 < var0.getWidth(); var42++) {
                  if (var0.getBlock(var42, var27, var35).equals(var19)) {
                     var0.setBlockRaw(var42, var27, var35, var4);
                  }
               }
            }
         }
      }
   }

   private static BlockEntry resolveBlock(String var0, Map<String, BlockEntry> var1) {
      return var1.containsKey(var0) ? (BlockEntry)var1.get(var0) : checkedBlock(var0);
   }

   private static long span(JsonObject var0, String var1, int var2) {
      return Math.abs(getInt(var0, var1 + "2", var2 - 1) - getInt(var0, var1 + "1", 0)) + 1L;
   }

   private static BlockEntry checkedBlock(String var0) {
      BlockEntry var1 = BlockEntry.parse(var0);
      if (var1.isAir() && !"air".equals(var0) && !"minecraft:air".equals(var0)) {
         throw new IllegalArgumentException("Missing block");
      } else {
         return var1;
      }
   }

   private static String extractJsonObject(String var0) {
      if (var0 == null) {
         throw new IllegalArgumentException("Empty AI response");
      } else {
         String var1 = var0.trim();
         int var2 = var1.indexOf(123);
         int var3 = var1.lastIndexOf(125);
         if (var2 >= 0 && var3 > var2) {
            return var1.substring(var2, var3 + 1);
         } else {
            throw new IllegalArgumentException("No JSON object found in AI response");
         }
      }
   }

   private static String getString(JsonObject var0, String var1, String var2) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : var2;
   }

   private static int getInt(JsonObject var0, String var1, int var2) {
      if (var0.has(var1) && !var0.get(var1).isJsonNull()) {
         int var3 = Integer.parseInt(var0.get(var1).getAsString());
         if (var3 >= -512 && var3 <= 512) {
            return var3;
         } else {
            throw new IllegalArgumentException("Coordinate");
         }
      } else {
         return var2;
      }
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}
