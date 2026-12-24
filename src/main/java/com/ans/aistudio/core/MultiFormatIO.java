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

   public static boolean exportNbtStructure(StudioDocument studioDocument25, String string84) {
      try {
         File minecraft3 = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.getMinecraft().thePlayer, true);
         if (!minecraft3.exists()) {
            minecraft3.mkdirs();
         }

         String string85 = string84.replaceAll("[^a-zA-Z0-9._-]", "_");
         if (!string85.endsWith(".nbt")) {
            string85 = string85 + ".nbt";
         }

         File file8 = new File(minecraft3, string85);
         NBTTagCompound nBTTagCompound = new NBTTagCompound();
         NBTTagList nBTTagList = new NBTTagList();
         nBTTagList.appendTag(new NBTTagInt(studioDocument25.getWidth()));
         nBTTagList.appendTag(new NBTTagInt(studioDocument25.getHeight()));
         nBTTagList.appendTag(new NBTTagInt(studioDocument25.getLength()));
         nBTTagCompound.setTag("size", nBTTagList);
         nBTTagCompound.setInteger("DataVersion", 1);
         HashMap hashMap4 = new HashMap();
         ArrayList<String> arrayList5 = new ArrayList<>();
         NBTTagList nBTTagList2 = new NBTTagList();

         for (int index285 = 0; index285 < studioDocument25.getHeight(); index285++) {
            for (int index286 = 0; index286 < studioDocument25.getLength(); index286++) {
               for (int index287 = 0; index287 < studioDocument25.getWidth(); index287++) {
                  BlockEntry block10 = studioDocument25.getBlock(index287, index285, index286);
                  if (!block10.isAir()) {
                     String spec5 = block10.getSpec();
                     Integer integer3 = (Integer)hashMap4.get(spec5);
                     if (integer3 == null) {
                        integer3 = arrayList5.size();
                        hashMap4.put(spec5, integer3);
                        arrayList5.add(spec5);
                     }

                     NBTTagCompound nBTTagCompound2 = new NBTTagCompound();
                     NBTTagList nBTTagList3 = new NBTTagList();
                     nBTTagList3.appendTag(new NBTTagInt(index287));
                     nBTTagList3.appendTag(new NBTTagInt(index285));
                     nBTTagList3.appendTag(new NBTTagInt(index286));
                     nBTTagCompound2.setTag("pos", nBTTagList3);
                     nBTTagCompound2.setInteger("state", integer3);
                     nBTTagList2.appendTag(nBTTagCompound2);
                  }
               }
            }
         }

         NBTTagList nBTTagList4 = new NBTTagList();

         for (String string86 : arrayList5) {
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setString("Name", string86);
            nBTTagList4.appendTag(nBTTagCompound3);
         }

         nBTTagCompound.setTag("palette", nBTTagList4);
         nBTTagCompound.setTag("blocks", nBTTagList2);
         nBTTagCompound.setTag("entities", new NBTTagList());
         FileOutputStream fileOutputStream = new FileOutputStream(file8);

         try {
            CompressedStreamTools.writeCompressed(nBTTagCompound, fileOutputStream);
         } catch (Throwable throwable12) {
            try {
               fileOutputStream.close();
            } catch (Throwable throwable13) {
               throwable12.addSuppressed(throwable13);
            }

            throw throwable12;
         }

         fileOutputStream.close();
         StudioPersistence.addRecent(string85);
         return true;
      } catch (Throwable throwable14) {
         AnsAiStudio.LOG.error("Failed to export .nbt structure", throwable14);
         return false;
      }
   }

   public static StudioDocument importAny(File file8) {
      try {
         SchematicImport.Result result2 = SchematicImport.read(file8);
         StudioPersistence.addRecent(file8.getName());
         AnsAiStudio.LOG.info(result2.summary());
         return result2.document;
      } catch (Exception exception3) {
         AnsAiStudio.LOG.warn("Failed schematic import: " + exception3.getMessage());
         return null;
      }
   }

   public static StudioDocument importFromUrl(String string84) {
      try {
         File minecraft3 = new File(Minecraft.getMinecraft().mcDataDir, "ans-studio-imports");
         return importAny(SchematicDownload.download(string84, minecraft3));
      } catch (Exception exception3) {
         AnsAiStudio.LOG.warn("Failed schematic download: " + exception3.getMessage());
         return null;
      }
   }

   public static boolean exportMcFunction(StudioDocument studioDocument25, String string84) {
      try {
         File minecraft3 = Schematica.proxy.getPlayerSchematicDirectory(Minecraft.getMinecraft().thePlayer, true);
         if (!minecraft3.exists()) {
            minecraft3.mkdirs();
         }

         String name6 = string84 != null && !string84.trim().isEmpty() ? string84.trim() : studioDocument25.getName();
         name6 = name6.replaceAll("[^a-zA-Z0-9._-]", "_");
         if (!name6.endsWith(".mcfunction")) {
            name6 = name6 + ".mcfunction";
         }

         File file8 = new File(minecraft3, name6);
         BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file8), StandardCharsets.UTF_8));

         try {
            bufferedWriter.write("# Exported by ANS AI Studio v3.1\n");

            for (int index285 = 0; index285 < studioDocument25.getHeight(); index285++) {
               for (int index286 = 0; index286 < studioDocument25.getWidth(); index286++) {
                  for (int index287 = 0; index287 < studioDocument25.getLength(); index287++) {
                     BlockEntry block10 = studioDocument25.getBlock(index286, index285, index287);
                     if (block10 != null && !block10.isAir()) {
                        String spec5 = block10.getSpec();
                        int value206 = spec5.indexOf(58);
                        int value207 = value206 >= 0 ? spec5.indexOf(58, value206 + 1) : -1;
                        if (value207 >= 0) {
                           spec5 = spec5.substring(0, value207);
                        }

                        bufferedWriter.write("setblock ~" + index286 + " ~" + index285 + " ~" + index287 + " " + spec5 + "\n");
                     }
                  }
               }
            }
         } catch (Throwable throwable12) {
            try {
               bufferedWriter.close();
            } catch (Throwable throwable13) {
               throwable12.addSuppressed(throwable13);
            }

            throw throwable12;
         }

         bufferedWriter.close();
         StudioPersistence.addRecent(name6);
         return true;
      } catch (Throwable throwable14) {
         AnsAiStudio.LOG.error("Failed to export .mcfunction", throwable14);
         return false;
      }
   }
}
