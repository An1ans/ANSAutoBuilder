package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.EditorTools;

public class Architecture {
   public final StudioDocument d;
   public final BlockEntry floor;
   public final BlockEntry frame;
   public final BlockEntry wall;
   public final BlockEntry accent;
   public final BlockEntry glass;
   public final BlockEntry light;
   public final BlockEntry air = BlockEntry.AIR;

   public static BlockEntry block(String var0) {
      return BlockEntry.parse("minecraft:" + var0);
   }

   public Architecture(String var1, int var2, int var3, int var4, int var5) {
      this.d = new StudioDocument(var1, var2, var3, var4);
      String[][] var6 = new String[][]{
         {"stonebrick", "log", "planks", "brick_block"},
         {"stone", "stonebrick", "brick_block", "stained_hardened_clay:14"},
         {"stonebrick", "stained_hardened_clay:7", "iron_block", "stained_hardened_clay:1"},
         {"stonebrick", "stained_hardened_clay:11", "quartz_block", "stained_hardened_clay:9"},
         {"quartz_block", "obsidian", "stained_hardened_clay:7", "stained_glass:3"},
         {"sandstone", "sandstone:2", "sandstone:1", "stained_hardened_clay:12"},
         {"planks:1", "log:1", "planks:2", "stained_hardened_clay:13"},
         {"stonebrick", "nether_brick", "stonebrick:2", "redstone_block"}
      };
      String[] var7 = var6[var5 % var6.length];
      this.floor = block(var7[0]);
      this.frame = block(var7[1]);
      this.wall = block(var7[2]);
      this.accent = block(var7[3]);
      this.glass = block("glass");
      this.light = block("glowstone");
   }

   public void box(int var1, int var2, int var3, int var4, int var5, int var6, BlockEntry var7) {
      EditorTools.fillBox3D(this.d, var1, var2, var3, var4, var5, var6, var7, false);
   }

   public void slab(int var1, int var2, int var3, int var4, int var5, BlockEntry var6) {
      this.box(var1, var5, var2, var3, var5, var4, var6);
   }

   public void post(int var1, int var2, int var3, BlockEntry var4) {
      this.box(var1, 1, var2, var1, var3, var2, var4);
   }

   public void circle(int var1, int var2, int var3, int var4, BlockEntry var5, boolean var6) {
      for (int var7 = -var3; var7 <= var3; var7++) {
         for (int var8 = -var3; var8 <= var3; var8++) {
            int var9 = var7 * var7 + var8 * var8;
            if (var9 <= var3 * var3 && (!var6 || var9 > (var3 - 1) * (var3 - 1))) {
               this.d.setBlockRaw(var1 + var7, var4, var2 + var8, var5);
            }
         }
      }
   }

   public void tank(int var1, int var2, int var3, int var4) {
      this.circle(var1, var2, var3, 0, this.floor, false);

      for (int var5 = 1; var5 <= var4; var5++) {
         this.circle(var1, var2, var3, var5, var5 != var4 && var5 != 1 ? (var5 % 5 == 0 ? this.accent : this.wall) : this.frame, var5 != var4);
      }

      this.circle(var1, var2, Math.max(1, var3 - 2), var4 + 1, this.glass, false);
      this.d.setBlockRaw(var1, var4 + 2, var2, this.light);
      this.box(var1, 1, var2 - var3, var1, 3, var2 - var3, this.air);
   }

   public void dome(int var1, int var2, int var3, int var4) {
      this.circle(var1, var2, var3, 0, this.floor, false);
      int var5 = var3;

      for (int var6 = 1; var6 <= var4; var6++) {
         int var7 = (int)Math.round(var3 * Math.sqrt(1.0 - Math.pow((var6 - 1.0) / var4, 2.0)));

         for (int var8 = var7; var8 <= var5; var8++) {
            this.circle(var1, var2, var8, var6, var6 % 5 == 1 ? this.frame : this.glass, true);
         }

         var5 = var7;
      }

      this.circle(var1, var2, var5, var4 + 1, this.accent, false);
      this.box(var1 - 1, 1, var2 - var3, var1 + 1, 3, var2 - var3 + 1, this.air);
   }

   public void hall(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.slab(var1, var2, var3, var4, 0, this.floor);

      for (int var7 = 1; var7 <= var5; var7++) {
         BlockEntry var8 = var7 == var5 ? this.accent : (var7 % 5 != 3 && var7 % 5 != 4 ? this.wall : this.glass);
         this.slab(var1, var2, var3, var2, var7, var8);
         this.slab(var1, var4, var3, var4, var7, var8);
         this.slab(var1, var2, var1, var4, var7, var8);
         this.slab(var3, var2, var3, var4, var7, var8);
      }

      for (int var12 = var1; var12 <= var3; var12 += 6) {
         this.post(var12, var2, var5, this.frame);
         this.post(var12, var4, var5, this.frame);
      }

      for (int var13 = var2; var13 <= var4; var13 += 6) {
         this.post(var1, var13, var5, this.frame);
         this.post(var3, var13, var5, this.frame);
      }

      this.post(var3, var4, var5, this.frame);
      int var14 = (var1 + var3) / 2;

      for (int var15 = var1; var15 <= var3; var15++) {
         int var9 = Math.min(var15 - var1, var3 - var15);
         int var10 = var6 == 1
            ? Math.min(6, var9 / 2)
            : (
               var6 == 2
                  ? (var15 - var1) % 6 / 2
                  : (var6 == 3 ? (int)Math.round(5.0 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((2.0 * var15 - var1 - var3) / (var3 - var1), 2.0)))) : 0)
            );
         if (var10 > 0) {
            this.box(var15, var5 + 1, var2, var15, var5 + var10, var2, this.wall);
            this.box(var15, var5 + 1, var4, var15, var5 + var10, var4, this.wall);
         }

         this.slab(var15, var2 - 1, var15, var4 + 1, var5 + 1 + var10, var15 != var14 && (var6 != 2 || (var15 - var1) % 6 != 5) ? this.frame : this.glass);
         if ((var15 - var1) % 6 == 3) {
            for (int var11 = var2 + 3; var11 < var4; var11 += 6) {
               this.d.setBlockRaw(var15, var5 + 1 + var10, var11, this.light);
            }
         }
      }

      this.box(var14 - 1, 1, var2, var14 + 1, Math.min(4, var5 - 1), var2, this.air);
      this.slab(var14 - 2, var2 - 1, var14 + 2, var2, Math.min(5, var5), this.accent);
   }

   public void gantry(int var1, int var2, int var3, int var4, int var5) {
      for (int var9 : new int[]{var1, var3}) {
         for (int var13 : new int[]{var2, var4}) {
            this.post(var9, var13, var5, this.frame);
            this.d.setBlockRaw(var9, var5 + 1, var13, this.light);
         }
      }

      for (int var14 = 4; var14 <= var5; var14 += 4) {
         this.slab(var1, var2, var3, var2, var14, this.accent);
         this.slab(var1, var4, var3, var4, var14, this.accent);
         this.slab(var1, var2, var1, var4, var14, this.frame);
         this.slab(var3, var2, var3, var4, var14, this.frame);
      }

      this.slab(var1, var2, var3, var4, var5, this.glass);
   }

   public void bridge(int var1, int var2, int var3, int var4, int var5) {
      this.slab(var1, var2, var3, var4, var5, this.frame);
      if (var3 - var1 > var4 - var2) {
         this.slab(var1, var2, var3, var2, var5 + 1, this.accent);
         this.slab(var1, var4, var3, var4, var5 + 1, this.accent);
      } else {
         this.slab(var1, var2, var1, var4, var5 + 1, this.accent);
         this.slab(var3, var2, var3, var4, var5 + 1, this.accent);
      }
   }

   public void stack(int var1, int var2, int var3) {
      for (int var4 = 1; var4 <= var3; var4++) {
         this.circle(var1, var2, var4 < var3 / 3 ? 3 : 2, var4, var4 % 6 < 2 ? this.accent : this.frame, true);
      }

      this.d.setBlockRaw(var1, var3, var2, this.light);
   }

   public void pond(int var1, int var2, int var3, int var4) {
      this.slab(var1, var2, var3, var4, 1, this.frame);
      this.slab(var1 + 1, var2 + 1, var3 - 1, var4 - 1, 1, block("stained_glass:11"));
   }
}
