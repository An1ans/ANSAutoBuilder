package com.ans.aistudio.editor;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.Random;

public final class AutoDetailer {
   private AutoDetailer() {
   }

   public static int applyDetailAndWeathering(StudioDocument var0) {
      if (var0 == null) {
         return 0;
      } else {
         var0.beginAction("Auto Detail");
         int var1 = var0.getWidth();
         int var2 = var0.getHeight();
         int var3 = var0.getLength();
         int var4 = 0;
         Random var5 = new Random(var1 * 31L + var2 * 17L + var3 * 13L + System.currentTimeMillis() % 1000L);
         BlockEntry var6 = BlockEntry.parse("minecraft:log:1");
         BlockEntry var7 = BlockEntry.parse("minecraft:quartz_block");
         BlockEntry var8 = BlockEntry.parse("minecraft:stonebrick:2");
         BlockEntry var9 = BlockEntry.parse("minecraft:stonebrick:1");
         BlockEntry var10 = BlockEntry.parse("minecraft:cobblestone");
         BlockEntry var11 = BlockEntry.parse("minecraft:stained_glass:9");
         BlockEntry var12 = BlockEntry.parse("minecraft:glowstone");

         for (int var13 = 0; var13 < var2; var13++) {
            for (int var14 = 0; var14 < var1; var14++) {
               for (int var15 = 0; var15 < var3; var15++) {
                  BlockEntry var16 = var0.getBlock(var14, var13, var15);
                  if (var16 != null && !var16.isAir()) {
                     String var17 = var16.getSpec();
                     boolean var18 = var14 == 0 || var14 == var1 - 1;
                     boolean var19 = var15 == 0 || var15 == var3 - 1;
                     boolean var20 = var18 && var19;
                     boolean var21 = var18 || var19;
                     if (var20 && var13 >= 1 && var13 <= var2 - 2) {
                        var0.setBlockWithHistory(var14, var13, var15, var6);
                        var4++;
                     } else if (var21 && var13 == var2 - 1 && !var20) {
                        var0.setBlockWithHistory(var14, var13, var15, var7);
                        var4++;
                     } else if (var21 && var13 <= 1 && (var17.contains("stonebrick") || var17.contains("cobble")) && var5.nextInt(3) == 0) {
                        var0.setBlockWithHistory(var14, var13, var15, var9);
                        var4++;
                     } else if (!var21
                        || var20
                        || var13 < 1
                        || var13 > var2 - 2
                        || (!var18 || var15 % 5 != 0) && (!var19 || var14 % 5 != 0)
                        || var13 != 1 && var13 != var2 - 2) {
                        if (!var21 || var20 || var13 < 2 || var13 > var2 - 3 || var13 % 2 != 0 || (!var18 || var15 % 4 != 2) && (!var19 || var14 % 4 != 2)) {
                           if (var13 != 3 || !var21 || var20 || (!var18 || var15 % 6 != 0) && (!var19 || var14 % 6 != 0)) {
                              if (var13 == 0 && !var21 && var14 % 6 == 3 && var15 % 6 == 3) {
                                 var0.setBlockWithHistory(var14, var13, var15, var12);
                                 var4++;
                              } else if (var17.contains("stonebrick") && var5.nextInt(7) == 0) {
                                 var0.setBlockWithHistory(var14, var13, var15, var5.nextBoolean() ? var8 : var10);
                                 var4++;
                              }
                           } else {
                              var0.setBlockWithHistory(var14, var13, var15, var12);
                              var4++;
                           }
                        } else {
                           var0.setBlockWithHistory(var14, var13, var15, var11);
                           var4++;
                        }
                     } else {
                        var0.setBlockWithHistory(var14, var13, var15, var7);
                        var4++;
                     }
                  }
               }
            }
         }

         var0.commitAction();
         return var4;
      }
   }
}
