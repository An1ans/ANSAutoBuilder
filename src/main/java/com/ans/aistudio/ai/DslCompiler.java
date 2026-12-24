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

   public static StudioDocument compile(String string18) {
      return compile(string18, null);
   }

   public static StudioDocument compile(String string18, StudioDocument studioDocument10) {
      if (string18 != null && string18.length() <= 524288) {
         String string19 = extractJsonObject(string18);
         JsonObject asJsonObject = new JsonParser().parse(string19).getAsJsonObject();
         String string20 = getString(asJsonObject, "name", "AI_Build");
         int intValue2 = clamp(getInt(asJsonObject, "width", 20), 4, 96);
         int intValue3 = clamp(getInt(asJsonObject, "height", 14), 4, 96);
         int intValue4 = clamp(getInt(asJsonObject, "length", 20), 4, 96);
         StudioDocument name4 = studioDocument10 == null ? new StudioDocument(string20, intValue2, intValue3, intValue4) : new StudioDocument(studioDocument10.getName(), 1, 1, 1);
         if (studioDocument10 != null) {
            name4.restoreSnapshot(studioDocument10.createSnapshot());
         }

         long value52 = 32000000L;
         long height3 = (long)name4.getWidth() * name4.getLength() * name4.getHeight();
         HashMap hashMap2 = new HashMap();
         if (asJsonObject.has("palette") && asJsonObject.get("palette").isJsonObject()) {
            JsonObject asJsonObject2 = asJsonObject.getAsJsonObject("palette");

            for (Entry entry4 : asJsonObject2.entrySet()) {
               hashMap2.put((String)entry4.getKey(), checkedBlock(((JsonElement)entry4.getValue()).getAsString()));
            }
         }

         JsonArray asJsonArray = asJsonObject.getAsJsonArray("ops");
         if (asJsonArray != null && asJsonArray.size() >= 1 && asJsonArray.size() <= 512) {
            for (JsonElement jsonElement : asJsonArray) {
               JsonObject asJsonObject3 = jsonElement.getAsJsonObject();
               String string21 = getString(asJsonObject3, "op", "").toLowerCase(Locale.ROOT);
               long value53 = height3;
               if ("set".equals(string21)) {
                  value53 = 1L;
               } else if (string21.contains("sphere") || string21.contains("cylinder") || string21.equals("dome")) {
                  long intValue5 = 2L * Math.max(1, getInt(asJsonObject3, "r", 6)) + 1L;
                  value53 = intValue5 * intValue5 * (string21.contains("cylinder") ? Math.max(1, getInt(asJsonObject3, "h", 8)) : intValue5);
               } else if ("box".equals(string21) || "hollow_box".equals(string21) || "clear".equals(string21) || "room".equals(string21)) {
                  value53 = span(asJsonObject3, "x", name4.getWidth()) * span(asJsonObject3, "y", name4.getHeight()) * span(asJsonObject3, "z", name4.getLength());
               }

               if ((value52 -= value53) < 0L) {
                  throw new IllegalArgumentException("Work limit");
               }

               applyOp(name4, asJsonObject3, hashMap2);
            }

            if (studioDocument10 == null && StudioStats.compute(name4).solidBlocks == 0) {
               throw new IllegalArgumentException("Empty design");
            } else {
               return name4;
            }
         } else {
            throw new IllegalArgumentException("ops");
         }
      } else {
         throw new IllegalArgumentException("Response size");
      }
   }

   private static void applyOp(StudioDocument studioDocument10, JsonObject jsonObject, Map<String, BlockEntry> map2) {
      String string18 = getString(jsonObject, "op", "").toLowerCase();
      BlockEntry string19 = resolveBlock(getString(jsonObject, "block", "minecraft:stonebrick"), map2);
      if ("box".equals(string18) || "hollow_box".equals(string18) || "room".equals(string18) || "clear".equals(string18)) {
         int intValue2 = getInt(jsonObject, "x1", 0);
         int intValue3 = getInt(jsonObject, "y1", 0);
         int intValue4 = getInt(jsonObject, "z1", 0);
         int width3 = getInt(jsonObject, "x2", studioDocument10.getWidth() - 1);
         int height3 = getInt(jsonObject, "y2", studioDocument10.getHeight() - 1);
         int length3 = getInt(jsonObject, "z2", studioDocument10.getLength() - 1);
         boolean flag11 = "hollow_box".equals(string18) || "room".equals(string18);
         BlockEntry blockEntry26 = "clear".equals(string18) ? BlockEntry.AIR : string19;
         EditorTools.fillBox3D(studioDocument10, intValue2, intValue3, intValue4, width3, height3, length3, blockEntry26, flag11);
      } else if ("floor".equals(string18)) {
         int intValue5 = getInt(jsonObject, "y", 0);
         int intValue6 = getInt(jsonObject, "x1", 0);
         int intValue7 = getInt(jsonObject, "z1", 0);
         int width4 = getInt(jsonObject, "x2", studioDocument10.getWidth() - 1);
         int length4 = getInt(jsonObject, "z2", studioDocument10.getLength() - 1);
         EditorTools.fillBox3D(studioDocument10, intValue6, intValue5, intValue7, width4, intValue5, length4, string19, false);
      } else if ("cylinder".equals(string18) || "hollow_cylinder".equals(string18)) {
         int width5 = getInt(jsonObject, "cx", studioDocument10.getWidth() / 2);
         int length5 = getInt(jsonObject, "cz", studioDocument10.getLength() / 2);
         int intValue8 = getInt(jsonObject, "y1", 0);
         int intValue9 = getInt(jsonObject, "h", 8);
         int intValue10 = getInt(jsonObject, "r", 5);
         EditorTools.fillCylinder3D(studioDocument10, width5, intValue8, length5, intValue9, intValue10, string19, "hollow_cylinder".equals(string18));
      } else if ("sphere".equals(string18) || "hollow_sphere".equals(string18) || "dome".equals(string18)) {
         int width6 = getInt(jsonObject, "cx", studioDocument10.getWidth() / 2);
         int height4 = getInt(jsonObject, "cy", studioDocument10.getHeight() / 2);
         int length6 = getInt(jsonObject, "cz", studioDocument10.getLength() / 2);
         int intValue11 = getInt(jsonObject, "r", 6);
         boolean flag12 = !"sphere".equals(string18);
         boolean flag13 = "dome".equals(string18);
         EditorTools.fillSphere3D(studioDocument10, width6, height4, length6, intValue11, string19, flag12, flag13);
      } else if ("pillars".equals(string18)) {
         int intValue12 = getInt(jsonObject, "x1", 0);
         int intValue13 = getInt(jsonObject, "z1", 0);
         int width7 = getInt(jsonObject, "x2", studioDocument10.getWidth() - 1);
         int length7 = getInt(jsonObject, "z2", studioDocument10.getLength() - 1);
         int intValue14 = getInt(jsonObject, "y1", 0);
         int height5 = getInt(jsonObject, "y2", studioDocument10.getHeight() - 1);
         int intValue15 = Math.max(2, getInt(jsonObject, "step", 4));

         for (int index173 = intValue12; index173 <= width7; index173 += intValue15) {
            EditorTools.fillBox3D(studioDocument10, index173, intValue14, intValue13, index173, height5, intValue13, string19, false);
            EditorTools.fillBox3D(studioDocument10, index173, intValue14, length7, index173, height5, length7, string19, false);
         }

         for (int index174 = intValue13; index174 <= length7; index174 += intValue15) {
            EditorTools.fillBox3D(studioDocument10, intValue12, intValue14, index174, intValue12, height5, index174, string19, false);
            EditorTools.fillBox3D(studioDocument10, width7, intValue14, index174, width7, height5, index174, string19, false);
         }
      } else if ("roof_gable".equals(string18)) {
         int height6 = getInt(jsonObject, "y", studioDocument10.getHeight() / 2);
         int intValue16 = getInt(jsonObject, "x1", 0);
         int intValue17 = getInt(jsonObject, "z1", 0);
         int width8 = getInt(jsonObject, "x2", studioDocument10.getWidth() - 1);
         int length8 = getInt(jsonObject, "z2", studioDocument10.getLength() - 1);
         int value52 = Math.max(1, (width8 - intValue16) / 2);

         for (int index175 = 0; index175 <= value52; index175++) {
            int value53 = intValue16 + index175;
            int value54 = width8 - index175;
            int value55 = height6 + index175;
            if (value55 >= studioDocument10.getHeight()) {
               break;
            }

            EditorTools.fillBox3D(studioDocument10, value53, value55, intValue17, value53, value55, length8, string19, false);
            EditorTools.fillBox3D(studioDocument10, value54, value55, intValue17, value54, value55, length8, string19, false);
         }
      } else if ("roof_pyramid".equals(string18)) {
         int height7 = getInt(jsonObject, "y", studioDocument10.getHeight() / 2);
         int intValue18 = getInt(jsonObject, "x1", 0);
         int intValue19 = getInt(jsonObject, "z1", 0);
         int width9 = getInt(jsonObject, "x2", studioDocument10.getWidth() - 1);
         int length9 = getInt(jsonObject, "z2", studioDocument10.getLength() - 1);

         for (int index176 = 0; intValue18 + index176 <= width9 - index176 && intValue19 + index176 <= length9 - index176 && height7 + index176 < studioDocument10.getHeight(); index176++) {
            EditorTools.fillBox3D(studioDocument10, intValue18 + index176, height7 + index176, intValue19 + index176, width9 - index176, height7 + index176, length9 - index176, string19, false);
         }
      } else if ("set".equals(string18)) {
         int intValue20 = getInt(jsonObject, "x", 0);
         int intValue21 = getInt(jsonObject, "y", 0);
         int intValue22 = getInt(jsonObject, "z", 0);
         studioDocument10.setBlockRaw(intValue20, intValue21, intValue22, string19);
      } else {
         if (!"replace".equals(string18)) {
            throw new IllegalArgumentException("Unknown op");
         }

         BlockEntry string20 = resolveBlock(getString(jsonObject, "target", "minecraft:stone"), map2);

         for (int index177 = 0; index177 < studioDocument10.getHeight(); index177++) {
            for (int index178 = 0; index178 < studioDocument10.getLength(); index178++) {
               for (int index179 = 0; index179 < studioDocument10.getWidth(); index179++) {
                  if (studioDocument10.getBlock(index179, index177, index178).equals(string20)) {
                     studioDocument10.setBlockRaw(index179, index177, index178, string19);
                  }
               }
            }
         }
      }
   }

   private static BlockEntry resolveBlock(String string18, Map<String, BlockEntry> map2) {
      return map2.containsKey(string18) ? (BlockEntry)map2.get(string18) : checkedBlock(string18);
   }

   private static long span(JsonObject jsonObject, String string18, int value52) {
      return Math.abs(getInt(jsonObject, string18 + "2", value52 - 1) - getInt(jsonObject, string18 + "1", 0)) + 1L;
   }

   private static BlockEntry checkedBlock(String string18) {
      BlockEntry blockEntry26 = BlockEntry.parse(string18);
      if (blockEntry26.isAir() && !"air".equals(string18) && !"minecraft:air".equals(string18)) {
         throw new IllegalArgumentException("Missing block");
      } else {
         return blockEntry26;
      }
   }

   private static String extractJsonObject(String string18) {
      if (string18 == null) {
         throw new IllegalArgumentException("Empty AI response");
      } else {
         String string19 = string18.trim();
         int value52 = string19.indexOf(123);
         int value53 = string19.lastIndexOf(125);
         if (value52 >= 0 && value53 > value52) {
            return string19.substring(value52, value53 + 1);
         } else {
            throw new IllegalArgumentException("No JSON object found in AI response");
         }
      }
   }

   private static String getString(JsonObject jsonObject, String string18, String string19) {
      return jsonObject.has(string18) && !jsonObject.get(string18).isJsonNull() ? jsonObject.get(string18).getAsString() : string19;
   }

   private static int getInt(JsonObject jsonObject, String string18, int value52) {
      if (jsonObject.has(string18) && !jsonObject.get(string18).isJsonNull()) {
         int asString2 = Integer.parseInt(jsonObject.get(string18).getAsString());
         if (asString2 >= -512 && asString2 <= 512) {
            return asString2;
         } else {
            throw new IllegalArgumentException("Coordinate");
         }
      } else {
         return value52;
      }
   }

   private static int clamp(int value52, int value53, int value54) {
      return Math.max(value53, Math.min(value54, value52));
   }
}
