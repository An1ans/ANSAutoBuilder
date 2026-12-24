package com.ans.aistudio.core;

import com.ans.aistudio.AnsAiStudio;
import com.github.lunatrius.schematica.Schematica;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;

public final class MultiFormatIO {
   private MultiFormatIO() {
   }

   public static boolean exportNbtStructure(StudioDocument var0, String var1) {
      try {
         File var2 = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.func_71410_x().field_71439_g, true);
         if (!var2.exists()) {
            var2.mkdirs();
         }

         String var3 = var1.replaceAll("[^a-zA-Z0-9._-]", "_");
         if (!var3.endsWith(".nbt")) {
            var3 = var3 + ".nbt";
         }

         File var4 = new File(var2, var3);
         NBTTagCompound var5 = new NBTTagCompound();
         NBTTagList var6 = new NBTTagList();
         var6.func_74742_a(new NBTTagInt(var0.getWidth()));
         var6.func_74742_a(new NBTTagInt(var0.getHeight()));
         var6.func_74742_a(new NBTTagInt(var0.getLength()));
         var5.func_74782_a("size", var6);
         var5.func_74768_a("DataVersion", 1);
         HashMap var7 = new HashMap();
         ArrayList<String> var8 = new ArrayList<>();
         NBTTagList var9 = new NBTTagList();

         for (int var10 = 0; var10 < var0.getHeight(); var10++) {
            for (int var11 = 0; var11 < var0.getLength(); var11++) {
               for (int var12 = 0; var12 < var0.getWidth(); var12++) {
                  BlockEntry var13 = var0.getBlock(var12, var10, var11);
                  if (!var13.isAir()) {
                     String var14 = var13.getSpec();
                     Integer var15 = (Integer)var7.get(var14);
                     if (var15 == null) {
                        var15 = var8.size();
                        var7.put(var14, var15);
                        var8.add(var14);
                     }

                     NBTTagCompound var16 = new NBTTagCompound();
                     NBTTagList var17 = new NBTTagList();
                     var17.func_74742_a(new NBTTagInt(var12));
                     var17.func_74742_a(new NBTTagInt(var10));
                     var17.func_74742_a(new NBTTagInt(var11));
                     var16.func_74782_a("pos", var17);
                     var16.func_74768_a("state", var15);
                     var9.func_74742_a(var16);
                  }
               }
            }
         }

         NBTTagList var21 = new NBTTagList();

         for (String var24 : var8) {
            NBTTagCompound var25 = new NBTTagCompound();
            var25.func_74778_a("Name", var24);
            var21.func_74742_a(var25);
         }

         var5.func_74782_a("palette", var21);
         var5.func_74782_a("blocks", var9);
         var5.func_74782_a("entities", new NBTTagList());
         FileOutputStream var23 = new FileOutputStream(var4);

         try {
            CompressedStreamTools.func_74799_a(var5, var23);
         } catch (Throwable var19) {
            try {
               var23.close();
            } catch (Throwable var18) {
               var19.addSuppressed(var18);
            }

            throw var19;
         }

         var23.close();
         StudioPersistence.addRecent(var3);
         return true;
      } catch (Throwable var20) {
         AnsAiStudio.LOG.error("Failed to export .nbt structure", var20);
         return false;
      }
   }

   public static StudioDocument importAny(File var0) {
      try {
         SchematicImport.Result var1 = SchematicImport.read(var0);
         StudioPersistence.addRecent(var0.getName());
         AnsAiStudio.LOG.info(var1.summary());
         return var1.document;
      } catch (Exception var2) {
         AnsAiStudio.LOG.warn("Failed schematic import: " + var2.getMessage());
         return null;
      }
   }

   public static StudioDocument importFromUrl(String var0) {
      try {
         File var1 = new File(Minecraft.func_71410_x().field_71412_D, "ans-studio-imports");
         return importAny(SchematicDownload.download(var0, var1));
      } catch (Exception var2) {
         AnsAiStudio.LOG.warn("Failed schematic download: " + var2.getMessage());
         return null;
      }
   }

   public static boolean exportMcFunction(StudioDocument var0, String var1) {
      try {
         File var2 = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.func_71410_x().field_71439_g, true);
         if (!var2.exists()) {
            var2.mkdirs();
         }

         String var3 = var1 != null && !var1.trim().isEmpty() ? var1.trim() : var0.getName();
         var3 = var3.replaceAll("[^a-zA-Z0-9._-]", "_");
         if (!var3.endsWith(".mcfunction")) {
            var3 = var3 + ".mcfunction";
         }

         File var4 = new File(var2, var3);
         BufferedWriter var5 = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(var4), StandardCharsets.UTF_8));

         try {
            var5.write("# Exported by ANS AI Studio v3.1\n");

            for (int var6 = 0; var6 < var0.getHeight(); var6++) {
               for (int var7 = 0; var7 < var0.getWidth(); var7++) {
                  for (int var8 = 0; var8 < var0.getLength(); var8++) {
                     BlockEntry var9 = var0.getBlock(var7, var6, var8);
                     if (var9 != null && !var9.isAir()) {
                        String var10 = var9.getSpec();
                        int var11 = var10.indexOf(58);
                        int var12 = var11 >= 0 ? var10.indexOf(58, var11 + 1) : -1;
                        if (var12 >= 0) {
                           var10 = var10.substring(0, var12);
                        }

                        var5.write("setblock ~" + var7 + " ~" + var6 + " ~" + var8 + " " + var10 + "\n");
                     }
                  }
               }
            }
         } catch (Throwable var14) {
            try {
               var5.close();
            } catch (Throwable var13) {
               var14.addSuppressed(var13);
            }

            throw var14;
         }

         var5.close();
         StudioPersistence.addRecent(var3);
         return true;
      } catch (Throwable var15) {
         AnsAiStudio.LOG.error("Failed to export .mcfunction", var15);
         return false;
      }
   }
}
