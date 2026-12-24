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

   public static BlockEntry block(String string13) {
      return BlockEntry.parse("minecraft:" + string13);
   }

   public Architecture(String string13, int value10, int value11, int value12, int value13) {
      this.d = new StudioDocument(string13, value10, value11, value12);
      String[][] stringArray3 = new String[][]{
         {"stonebrick", "log", "planks", "brick_block"},
         {"stone", "stonebrick", "brick_block", "stained_hardened_clay:14"},
         {"stonebrick", "stained_hardened_clay:7", "iron_block", "stained_hardened_clay:1"},
         {"stonebrick", "stained_hardened_clay:11", "quartz_block", "stained_hardened_clay:9"},
         {"quartz_block", "obsidian", "stained_hardened_clay:7", "stained_glass:3"},
         {"sandstone", "sandstone:2", "sandstone:1", "stained_hardened_clay:12"},
         {"planks:1", "log:1", "planks:2", "stained_hardened_clay:13"},
         {"stonebrick", "nether_brick", "stonebrick:2", "redstone_block"}
      };
      String[] stringArray4 = stringArray3[value13 % stringArray3.length];
      this.floor = block(stringArray4[0]);
      this.frame = block(stringArray4[1]);
      this.wall = block(stringArray4[2]);
      this.accent = block(stringArray4[3]);
      this.glass = block("glass");
      this.light = block("glowstone");
   }

   public void box(int value10, int value11, int value12, int value13, int value14, int value15, BlockEntry blockEntry6) {
      EditorTools.fillBox3D(this.d, value10, value11, value12, value13, value14, value15, blockEntry6, false);
   }

   public void slab(int value10, int value11, int value12, int value13, int value14, BlockEntry blockEntry6) {
      this.box(value10, value14, value11, value12, value14, value13, blockEntry6);
   }

   public void post(int value10, int value11, int value12, BlockEntry blockEntry6) {
      this.box(value10, 1, value11, value10, value12, value11, blockEntry6);
   }

   public void circle(int value10, int value11, int value12, int value13, BlockEntry blockEntry6, boolean flag9) {
      for (int index6 = -value12; index6 <= value12; index6++) {
         for (int index7 = -value12; index7 <= value12; index7++) {
            int value14 = index6 * index6 + index7 * index7;
            if (value14 <= value12 * value12 && (!flag9 || value14 > (value12 - 1) * (value12 - 1))) {
               this.d.setBlockRaw(value10 + index6, value13, value11 + index7, blockEntry6);
            }
         }
      }
   }

   public void tank(int value10, int value11, int value12, int value13) {
      this.circle(value10, value11, value12, 0, this.floor, false);

      for (int index6 = 1; index6 <= value13; index6++) {
         this.circle(value10, value11, value12, index6, index6 != value13 && index6 != 1 ? (index6 % 5 == 0 ? this.accent : this.wall) : this.frame, index6 != value13);
      }

      this.circle(value10, value11, Math.max(1, value12 - 2), value13 + 1, this.glass, false);
      this.d.setBlockRaw(value10, value13 + 2, value11, this.light);
      this.box(value10, 1, value11 - value12, value10, 3, value11 - value12, this.air);
   }

   public void dome(int value10, int value11, int value12, int value13) {
      this.circle(value10, value11, value12, 0, this.floor, false);
      int value14 = value12;

      for (int index6 = 1; index6 <= value13; index6++) {
         int value15 = (int)Math.round(value12 * Math.sqrt(1.0 - Math.pow((index6 - 1.0) / value13, 2.0)));

         for (int index7 = value15; index7 <= value14; index7++) {
            this.circle(value10, value11, index7, index6, index6 % 5 == 1 ? this.frame : this.glass, true);
         }

         value14 = value15;
      }

      this.circle(value10, value11, value14, value13 + 1, this.accent, false);
      this.box(value10 - 1, 1, value11 - value12, value10 + 1, 3, value11 - value12 + 1, this.air);
   }

   public void hall(int value10, int value11, int value12, int value13, int value14, int value15) {
      this.slab(value10, value11, value12, value13, 0, this.floor);

      for (int index6 = 1; index6 <= value14; index6++) {
         BlockEntry blockEntry6 = index6 == value14 ? this.accent : (index6 % 5 != 3 && index6 % 5 != 4 ? this.wall : this.glass);
         this.slab(value10, value11, value12, value11, index6, blockEntry6);
         this.slab(value10, value13, value12, value13, index6, blockEntry6);
         this.slab(value10, value11, value10, value13, index6, blockEntry6);
         this.slab(value12, value11, value12, value13, index6, blockEntry6);
      }

      for (int index7 = value10; index7 <= value12; index7 += 6) {
         this.post(index7, value11, value14, this.frame);
         this.post(index7, value13, value14, this.frame);
      }

      for (int index8 = value11; index8 <= value13; index8 += 6) {
         this.post(value10, index8, value14, this.frame);
         this.post(value12, index8, value14, this.frame);
      }

      this.post(value12, value13, value14, this.frame);
      int value16 = (value10 + value12) / 2;

      for (int index9 = value10; index9 <= value12; index9++) {
         int value17 = Math.min(index9 - value10, value12 - index9);
         int value18 = value15 == 1
            ? Math.min(6, value17 / 2)
            : (
               value15 == 2
                  ? (index9 - value10) % 6 / 2
                  : (value15 == 3 ? (int)Math.round(5.0 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((2.0 * index9 - value10 - value12) / (value12 - value10), 2.0)))) : 0)
            );
         if (value18 > 0) {
            this.box(index9, value14 + 1, value11, index9, value14 + value18, value11, this.wall);
            this.box(index9, value14 + 1, value13, index9, value14 + value18, value13, this.wall);
         }

         this.slab(index9, value11 - 1, index9, value13 + 1, value14 + 1 + value18, index9 != value16 && (value15 != 2 || (index9 - value10) % 6 != 5) ? this.frame : this.glass);
         if ((index9 - value10) % 6 == 3) {
            for (int index10 = value11 + 3; index10 < value13; index10 += 6) {
               this.d.setBlockRaw(index9, value14 + 1 + value18, index10, this.light);
            }
         }
      }

      this.box(value16 - 1, 1, value11, value16 + 1, Math.min(4, value14 - 1), value11, this.air);
      this.slab(value16 - 2, value11 - 1, value16 + 2, value11, Math.min(5, value14), this.accent);
   }

   public void gantry(int value10, int value11, int value12, int value13, int value14) {
      for (int index6 : new int[]{value10, value12}) {
         for (int index7 : new int[]{value11, value13}) {
            this.post(index6, index7, value14, this.frame);
            this.d.setBlockRaw(index6, value14 + 1, index7, this.light);
         }
      }

      for (int index8 = 4; index8 <= value14; index8 += 4) {
         this.slab(value10, value11, value12, value11, index8, this.accent);
         this.slab(value10, value13, value12, value13, index8, this.accent);
         this.slab(value10, value11, value10, value13, index8, this.frame);
         this.slab(value12, value11, value12, value13, index8, this.frame);
      }

      this.slab(value10, value11, value12, value13, value14, this.glass);
   }

   public void bridge(int value10, int value11, int value12, int value13, int value14) {
      this.slab(value10, value11, value12, value13, value14, this.frame);
      if (value12 - value10 > value13 - value11) {
         this.slab(value10, value11, value12, value11, value14 + 1, this.accent);
         this.slab(value10, value13, value12, value13, value14 + 1, this.accent);
      } else {
         this.slab(value10, value11, value10, value13, value14 + 1, this.accent);
         this.slab(value12, value11, value12, value13, value14 + 1, this.accent);
      }
   }

   public void stack(int value10, int value11, int value12) {
      for (int index6 = 1; index6 <= value12; index6++) {
         this.circle(value10, value11, index6 < value12 / 3 ? 3 : 2, index6, index6 % 6 < 2 ? this.accent : this.frame, true);
      }

      this.d.setBlockRaw(value10, value12, value11, this.light);
   }

   public void pond(int value10, int value11, int value12, int value13) {
      this.slab(value10, value11, value12, value13, 1, this.frame);
      this.slab(value10 + 1, value11 + 1, value12 - 1, value13 - 1, 1, block("stained_glass:11"));
   }
}
