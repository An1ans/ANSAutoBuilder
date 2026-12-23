package com.ans.aistudio.ai;

import com.ans.aistudio.core.BlockEntry;
import com.ans.aistudio.core.StudioDocument;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.block.BlockFalling;

public final class InteriorDesigner {
   private static final String[] SAFE_VANILLA = new String[]{
      "stone",
      "cobblestone",
      "stonebrick",
      "brick_block",
      "planks",
      "wool",
      "hardened_clay",
      "stained_hardened_clay",
      "quartz_block",
      "sandstone",
      "iron_block",
      "gold_block",
      "diamond_block",
      "emerald_block",
      "obsidian",
      "glowstone",
      "bookshelf",
      "log",
      "log2",
      "lapis_block",
      "redstone_block",
      "coal_block",
      "stone_slab",
      "wooden_slab",
      "double_stone_slab",
      "double_wooden_slab"
   };
   private static final Set<String> SAFE_IDS = new HashSet<>();
   private static final int[][] DIR;

   private InteriorDesigner() {
   }

   private static String exactId(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      if (!var1.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+(?::(?:[0-9]|1[0-5]))?")) {
         throw new IllegalArgumentException("Потрібен точний ID mod:block[:meta]: " + var1);
      } else {
         return var1.endsWith(":0") ? var1.substring(0, var1.length() - 2) : var1;
      }
   }

   public static BlockEntry resolveExact(String var0, boolean var1) {
      String var2 = exactId(var0);
      BlockEntry var3 = BlockEntry.parse(var2);
      if (var3 == null || var3.isAir() || !var3.getSpec().equals(var2)) {
         throw new IllegalArgumentException("Блок не знайдено у реєстрі: " + var2);
      } else if (var3.block.hasTileEntity(var3.meta)
         || var3.block instanceof BlockFalling
         || !var3.block.func_149688_o().func_76220_a()
         || var3.toItemStack() == null) {
         throw new IllegalArgumentException("Небезпечний або непереносний блок: " + var2);
      } else if (!var3.block.func_149662_c() && !var1) {
         throw new IllegalArgumentException("Меблі потребують повного твердого блоку: " + var2);
      } else if (var1 && var3.block.func_149750_m() <= 0) {
         throw new IllegalArgumentException("Блок не випромінює світло: " + var2);
      } else {
         String var4 = var2.toLowerCase(Locale.ROOT);
         if (!var4.contains("tnt")
            && !var4.contains("explos")
            && !var4.contains("bomb")
            && !var4.contains("reactor")
            && !var4.contains("machine")
            && !var4.contains("radioactive")
            && !var4.contains("redstone_block")
            && !var4.contains("fire")) {
            return var3;
         } else {
            throw new IllegalArgumentException("Активний блок не дозволено: " + var2);
         }
      }
   }

   public static InteriorDesigner.Materials materials(InteriorDesigner.Config var0, InteriorDesigner.Resolver var1) {
      return new InteriorDesigner.Materials(
         var1.resolve(var0.body.trim().isEmpty() ? var0.style.body : var0.body, false),
         var1.resolve(var0.accent.trim().isEmpty() ? var0.style.accent : var0.accent, false),
         var1.resolve(var0.lamp.trim().isEmpty() ? var0.style.lamp : var0.lamp, true)
      );
   }

   private static boolean air(StudioDocument var0, int var1, int var2, int var3) {
      return var0.inBounds(var1, var2, var3) && var0.getBlock(var1, var2, var3).isAir();
   }

   private static boolean walk(StudioDocument var0, int var1, int var2, int var3) {
      return var2 > 0 && air(var0, var1, var2, var3) && air(var0, var1, var2 + 1, var3) && !var0.getBlock(var1, var2 - 1, var3).isAir();
   }

   private static String name(BlockEntry var0) {
      String var1 = var0.getSpec();
      int var2 = var1.lastIndexOf(58);
      if (var2 > var1.indexOf(58)) {
         var1 = var1.substring(0, var2);
      }

      return var1.toLowerCase(Locale.ROOT);
   }

   private static boolean safeFloor(BlockEntry var0) {
      String var1 = name(var0);
      return !var0.isAir() && (SAFE_IDS.contains(var1) || decorativeMod(var1)) && !var1.endsWith("slab") && !var0.isTransparent();
   }

   private static boolean decorativeMod(String var0) {
      return !var0.startsWith("minecraft:")
            && !var0.contains("machine")
            && !var0.contains("casing")
            && !var0.contains("reactor")
            && !var0.contains("ore")
            && !var0.contains("cable")
            && !var0.contains("pipe")
         ? var0.contains("marble")
            || var0.contains("basalt")
            || var0.contains("limestone")
            || var0.contains("granite")
            || var0.contains("brick")
            || var0.contains("concrete")
            || var0.contains("plank")
            || var0.contains("decorative")
         : false;
   }

   private static boolean protectedBlock(BlockEntry var0) {
      if (var0.isAir()) {
         return false;
      } else {
         String var1 = name(var0);
         return !var1.startsWith("minecraft:")
            || var1.contains("door")
            || var1.contains("gate")
            || var1.contains("ladder")
            || var1.contains("stair")
            || var1.contains("rail")
            || var1.contains("chest")
            || var1.contains("furnace")
            || var1.contains("lever")
            || var1.contains("button")
            || var1.contains("redstone")
            || var1.contains("piston")
            || var1.contains("hopper")
            || var1.contains("dispenser");
      }
   }

   private static int ceiling(StudioDocument var0, int var1, int var2, int var3) {
      for (int var4 = var2 + 2; var4 <= Math.min(var0.getHeight() - 1, var2 + 8); var4++) {
         if (!var0.getBlock(var1, var4, var3).isAir()) {
            return var4;
         }
      }

      return -1;
   }

   private static boolean reserved(StudioDocument var0, int var1, int var2, int var3) {
      for (int var4 = -1; var4 <= 1; var4++) {
         for (int var5 = -1; var5 <= 1; var5++) {
            if (!var0.inBounds(var1 + var5, var2, var3 + var4)) {
               return true;
            }

            for (int var6 = -1; var6 <= 1; var6++) {
               BlockEntry var7 = var0.getBlock(var1 + var5, var2 + var6, var3 + var4);
               if ((var6 != -1 || !decorativeMod(name(var7))) && protectedBlock(var7)) {
                  return true;
               }
            }

            if ((var5 == 0 || var4 == 0)
               && air(var0, var1 + var5, var2, var3 + var4)
               && air(var0, var1 + var5, var2 + 1, var3 + var4)
               && var0.getBlock(var1 + var5, var2 - 1, var3 + var4).isAir()) {
               return true;
            }
         }
      }

      return false;
   }

   public static InteriorDesigner.Plan design(StudioDocument var0, InteriorDesigner.Config var1) {
      return design(var0, var1, InteriorDesigner::resolveExact);
   }

   public static InteriorDesigner.Plan design(StudioDocument var0, InteriorDesigner.Config var1, InteriorDesigner.Resolver var2) {
      return design(var0, var1, materials(var1, var2));
   }

   public static InteriorDesigner.Plan design(StudioDocument var0, InteriorDesigner.Config var1, InteriorDesigner.Materials var2) {
      if (var1.density >= 5 && var1.density <= 25) {
         StudioDocument var3 = AiWorkshop.copy(var0);
         int var4 = 0;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         int var8 = 0;

         for (int var9 = 1; var9 < var0.getHeight() - 1; var9++) {
            if (Thread.currentThread().isInterrupted()) {
               throw new IllegalStateException("Перервано");
            }

            InteriorDesigner.Layer var10 = new InteriorDesigner.Layer(var0, var9, var1.requireRoof);
            if (!var10.eligible.isEmpty()) {
               int[] var11 = new int[var10.roomCount + 1];
               var7 += var10.zoneCount;

               for (int var12 = 0; var12 < 2 && var1.furniture && var4 < 96 && var8 < 480; var12++) {
                  for (int var14 : var10.eligible) {
                     if (var4 < 96 && var8 < 480) {
                        int var15 = var14 % var10.w;
                        int var16 = var14 / var10.w;
                        int var17 = var10.component[var14];
                        if (var10.blocked[var14] || !air(var3, var15, var9, var16) || !air(var3, var15, var9 + 1, var16)) {
                           continue;
                        }

                        int var18 = wallDirection(var0, var15, var9, var16);
                        if (var12 == 0 && var18 < 0 || var12 == 1 && var18 >= 0 || var12 == 1 && (var15 + var16 + var9) % 5 != 0) {
                           continue;
                        }

                        int var19 = Math.max(1, var10.sizes[var17] * var1.density / 100);
                        if (var11[var17] >= var19) {
                           continue;
                        }

                        InteriorDesigner.RoomType var20 = var1.type == InteriorDesigner.RoomType.MIXED
                           ? InteriorDesigner.RoomType.values()[1 + Math.floorMod(var10.zone[var14] + var9, InteriorDesigner.RoomType.values().length - 1)]
                           : var1.type;
                        int var21 = var18 < 0 ? 0 : (var18 + 1) % 4;
                        int[] var22 = DIR[var21];
                        int[] var23 = DIR[(var21 + 1) % 4];
                        int[][] var24 = footprint(var20, var4);
                        int[] var25 = new int[var24.length];
                        boolean var26 = true;
                        int var27 = 0;

                        while (var27 < var24.length) {
                           int var28 = var15 + var22[0] * var24[var27][0] + var23[0] * var24[var27][1];
                           int var29 = var16 + var22[1] * var24[var27][0] + var23[1] * var24[var27][1];
                           if (var28 >= 0 && var29 >= 0 && var28 < var10.w && var29 < var10.l) {
                              int var30 = var29 * var10.w + var28;
                              var25[var27] = var30;
                              if (var10.safe[var30]
                                 && var10.component[var30] == var17
                                 && !var10.blocked[var30]
                                 && air(var3, var28, var9, var29)
                                 && air(var3, var28, var9 + 1, var29)) {
                                 for (int[] var34 : DIR) {
                                    int var35 = var28 + var34[0];
                                    int var36 = var29 + var34[1];
                                    if (var35 >= 0 && var36 >= 0 && var35 < var10.w && var36 < var10.l && var10.blocked[var36 * var10.w + var35]) {
                                       var26 = false;
                                       break;
                                    }
                                 }

                                 if (!var26) {
                                    break;
                                 }

                                 var27++;
                                 continue;
                              }

                              var26 = false;
                              break;
                           }

                           var26 = false;
                           break;
                        }

                        if (!var26 || var11[var17] + var25.length > var19) {
                           continue;
                        }

                        var8++;

                        for (int var51 : var25) {
                           var10.blocked[var51] = true;
                        }

                        if (!var10.connected(var17, var10.sizes[var17] - var11[var17] - var25.length)) {
                           for (int var52 : var25) {
                              var10.blocked[var52] = false;
                           }
                           continue;
                        }

                        for (int var43 = 0; var43 < var25.length; var43++) {
                           int var46 = var25[var43] % var10.w;
                           int var49 = var25[var43] / var10.w;
                           var3.setBlockRaw(var46, var9, var49, var43 == 0 ? var2.body : var2.accent);
                           var6++;
                           if ((var20 == InteriorDesigner.RoomType.LIBRARY || var20 == InteriorDesigner.RoomType.WORKSHOP)
                              && var43 == 0
                              && air(var3, var46, var9 + 1, var49)) {
                              var3.setBlockRaw(var46, var9 + 1, var49, var2.accent);
                              var6++;
                           }
                        }

                        var11[var17] += var25.length;
                        var4++;
                        continue;
                     }
                  }
               }

               if (var1.lighting && var5 < 128) {
                  for (int var38 : var10.eligible) {
                     if (var5 >= 128) {
                        break;
                     }

                     int var39 = var38 % var10.w;
                     int var40 = var38 / var10.w;
                     int var41 = var10.roof[var38];
                     if (var41 >= var9 + 3
                        && var39 % 6 == 3
                        && var40 % 6 == 3
                        && air(var3, var39, var41 - 1, var40)
                        && air(var3, var39, var41 - 2, var40)
                        && !protectedBlock(var0.getBlock(var39, var41, var40))
                        && !nearLight(var3, var39, var41 - 1, var40, var2.lamp)) {
                        var3.setBlockRaw(var39, var41 - 1, var40, var2.lamp);
                        var5++;
                        var6++;
                     }
                  }
               }
            }
         }

         return new InteriorDesigner.Plan(var3, var7, var4, var5, var6);
      } else {
         throw new IllegalArgumentException("Щільність: 5–25%");
      }
   }

   private static int wallDirection(StudioDocument var0, int var1, int var2, int var3) {
      for (int var4 = 0; var4 < 4; var4++) {
         int var5 = var1 + DIR[var4][0];
         int var6 = var3 + DIR[var4][1];
         if (var0.inBounds(var5, var2, var6) && !var0.getBlock(var5, var2, var6).isAir() && !var0.getBlock(var5, var2 + 1, var6).isAir()) {
            return var4;
         }
      }

      return -1;
   }

   private static int[][] footprint(InteriorDesigner.RoomType var0, int var1) {
      switch (var0) {
         case LIVING:
            return new int[][]{{0, 0}, {1, 0}, {2, 0}};
         case BEDROOM:
            return new int[][]{{0, 0}, {1, 0}};
         case LAB:
         case OFFICE:
            return new int[][]{{0, 0}, {1, 0}};
         case LIBRARY:
            return new int[][]{{0, 0}, {1, 0}, {2, 0}};
         case WORKSHOP:
            return new int[][]{{0, 0}, {1, 0}};
         case DINING:
            return new int[][]{{0, 0}, {1, 0}, {0, 1}};
         default:
            return new int[][]{{0, 0}};
      }
   }

   private static boolean nearLight(StudioDocument var0, int var1, int var2, int var3, BlockEntry var4) {
      for (int var5 = -3; var5 <= 3; var5++) {
         for (int var6 = -3; var6 <= 3; var6++) {
            if (Math.abs(var6) + Math.abs(var5) <= 4 && var0.getBlock(var1 + var6, var2, var3 + var5).equals(var4)) {
               return true;
            }
         }
      }

      return false;
   }

   public static InteriorDesigner.Plan validateProposal(StudioDocument var0, StudioDocument var1, InteriorDesigner.Config var2, InteriorDesigner.Materials var3) {
      if (var1.getWidth() == var0.getWidth() && var1.getHeight() == var0.getHeight() && var1.getLength() == var0.getLength()) {
         int var4 = 0;
         int var5 = 0;
         int var6 = 0;

         for (int var7 = 0; var7 < var0.getHeight(); var7++) {
            for (int var8 = 0; var8 < var0.getLength(); var8++) {
               for (int var9 = 0; var9 < var0.getWidth(); var9++) {
                  BlockEntry var10 = var0.getBlock(var9, var7, var8);
                  BlockEntry var11 = var1.getBlock(var9, var7, var8);
                  if (!var10.equals(var11)) {
                     if (!var10.isAir() || var11.isAir()) {
                        throw new IllegalArgumentException("AI намагався змінити існуючий блок");
                     }

                     if (!var11.equals(var3.body) && !var11.equals(var3.accent) && !var11.equals(var3.lamp)) {
                        throw new IllegalArgumentException("AI використав блок поза обраною палітрою");
                     }

                     if (var11.equals(var3.lamp) && !var2.lighting) {
                        throw new IllegalArgumentException("AI додав лампу всупереч налаштуванню");
                     }

                     if (++var4 > 1024) {
                        throw new IllegalArgumentException("AI: занадто багато нових блоків");
                     }

                     boolean var12 = walk(var0, var9, var7, var8) && !reserved(var0, var9, var7, var8) && safeFloor(var0.getBlock(var9, var7 - 1, var8))
                        || var7 > 1
                           && walk(var0, var9, var7 - 1, var8)
                           && !reserved(var0, var9, var7 - 1, var8)
                           && safeFloor(var0.getBlock(var9, var7 - 2, var8));
                     int var13 = walk(var0, var9, var7, var8) ? var7 : var7 - 1;
                     if (var12 && var2.requireRoof && ceiling(var0, var9, var13, var8) < 0) {
                        var12 = false;
                     }

                     if (var12 && var1.getBlock(var9, var7 - 1, var8).isAir()) {
                        var12 = false;
                     }

                     boolean var14 = false;
                     if (var11.equals(var3.lamp)
                        && var2.lighting
                        && var0.inBounds(var9, var7 + 1, var8)
                        && !var0.getBlock(var9, var7 + 1, var8).isAir()
                        && !protectedBlock(var0.getBlock(var9, var7 + 1, var8))) {
                        for (int var15 = Math.max(1, var7 - 6); var15 <= var7 - 2; var15++) {
                           if (walk(var0, var9, var15, var8) && !reserved(var0, var9, var15, var8)) {
                              var14 = true;
                              break;
                           }
                        }
                     }

                     if ((!var2.furniture || !var12) && !var14) {
                        throw new IllegalArgumentException("AI запропонував блок у проході або поза кімнатою");
                     }

                     if (var14) {
                        var5++;
                     }
                  }
               }
            }
         }

         for (int var16 = 1; var16 < var0.getHeight() - 1; var16++) {
            InteriorDesigner.Layer var17 = new InteriorDesigner.Layer(var0, var16, var2.requireRoof);
            int[] var18 = new int[var17.roomCount + 1];

            for (int var19 = 0; var19 < var17.walk.length; var19++) {
               if (var17.walk[var19]
                  && (!var1.getBlock(var19 % var17.w, var16, var19 / var17.w).isAir() || !var1.getBlock(var19 % var17.w, var16 + 1, var19 / var17.w).isAir())) {
                  if (!var17.safe[var19]) {
                     throw new IllegalArgumentException("AI перекрив захищений прохід");
                  }

                  var17.blocked[var19] = true;
                  var18[var17.component[var19]]++;
               }
            }

            for (int var20 = 1; var20 <= var17.roomCount; var20++) {
               if (var18[var20] > 0) {
                  if (var18[var20] > Math.max(1, var17.sizes[var20] * var2.density / 100) || !var17.connected(var20, var17.sizes[var20] - var18[var20])) {
                     throw new IllegalArgumentException("AI перекрив зв’язність або щільність кімнати");
                  }

                  var6++;
               }
            }
         }

         return new InteriorDesigner.Plan(AiWorkshop.copy(var1), var6, 0, var5, var4, true);
      } else {
         throw new IllegalArgumentException("AI змінив габарити схеми");
      }
   }

   static {
      for (String var3 : SAFE_VANILLA) {
         SAFE_IDS.add("minecraft:" + var3);
      }

      DIR = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
   }

   public static final class Config {
      public InteriorDesigner.RoomType type = InteriorDesigner.RoomType.MIXED;
      public InteriorDesigner.Style style = InteriorDesigner.Style.MODERN;
      public int density = 12;
      public boolean lighting = true;
      public boolean requireRoof = true;
      public boolean furniture = true;
      public String body = "";
      public String accent = "";
      public String lamp = "";

      public InteriorDesigner.Config copy() {
         InteriorDesigner.Config var1 = new InteriorDesigner.Config();
         var1.type = this.type;
         var1.style = this.style;
         var1.density = this.density;
         var1.lighting = this.lighting;
         var1.requireRoof = this.requireRoof;
         var1.furniture = this.furniture;
         var1.body = this.body;
         var1.accent = this.accent;
         var1.lamp = this.lamp;
         return var1;
      }
   }

   private static final class Layer {
      final int w;
      final int l;
      final int y;
      final int[] component;
      final int[] queue;
      final int[] seen;
      final int[] sizes;
      final int[] zone;
      final boolean[] walk;
      final boolean[] inside;
      final boolean[] safe;
      final boolean[] blocked;
      final boolean[] protectedCells;
      final int[] roof;
      int version;
      int roomCount;
      int zoneCount;
      final List<Integer> eligible = new ArrayList<>();

      Layer(StudioDocument var1, int var2, boolean var3) {
         this.y = var2;
         this.w = var1.getWidth();
         this.l = var1.getLength();
         int var4 = this.w * this.l;
         this.walk = new boolean[var4];
         this.inside = new boolean[var4];
         this.safe = new boolean[var4];
         this.blocked = new boolean[var4];
         this.protectedCells = new boolean[var4];
         this.roof = new int[var4];
         this.component = new int[var4];
         this.zone = new int[var4];
         this.queue = new int[var4];
         this.seen = new int[var4];
         this.sizes = new int[var4 + 1];
         Arrays.fill(this.roof, -1);

         for (int var5 = 0; var5 < this.l; var5++) {
            for (int var6 = 0; var6 < this.w; var6++) {
               int var7 = var5 * this.w + var6;
               if (this.walk[var7] = InteriorDesigner.walk(var1, var6, var2, var5)) {
                  this.roof[var7] = InteriorDesigner.ceiling(var1, var6, var2, var5);
                  this.inside[var7] = !var3 || this.roof[var7] >= 0;
                  this.protectedCells[var7] = InteriorDesigner.reserved(var1, var6, var2, var5);
                  this.safe[var7] = this.inside[var7] && !this.protectedCells[var7] && InteriorDesigner.safeFloor(var1.getBlock(var6, var2 - 1, var5));
               }
            }
         }

         for (int var20 = 0; var20 < var4; var20++) {
            if (this.walk[var20] && this.component[var20] == 0) {
               int var23 = ++this.roomCount;
               int var25 = 0;
               int var8 = 0;
               this.queue[var25++] = var20;
               this.component[var20] = var23;

               while (var8 < var25) {
                  int var9 = this.queue[var8++];
                  int var10 = var9 % this.w;
                  int var11 = var9 / this.w;

                  for (int[] var15 : InteriorDesigner.DIR) {
                     int var16 = var10 + var15[0];
                     int var17 = var11 + var15[1];
                     if (var16 >= 0 && var17 >= 0 && var16 < this.w && var17 < this.l) {
                        int var18 = var17 * this.w + var16;
                        if (this.walk[var18] && this.component[var18] == 0) {
                           this.component[var18] = var23;
                           this.queue[var25++] = var18;
                        }
                     }
                  }
               }

               this.sizes[var23] = var25;
            }
         }

         for (int var21 = 0; var21 < var4; var21++) {
            if (this.safe[var21]) {
               if (this.sizes[this.component[var21]] >= 9 && this.wide(var21 % this.w, var21 / this.w)) {
                  this.eligible.add(var21);
               } else {
                  this.safe[var21] = false;
               }
            }
         }

         for (int var24 : this.eligible) {
            if (this.zone[var24] == 0) {
               int var27 = ++this.zoneCount;
               int var28 = 0;
               int var29 = 0;
               this.queue[var29++] = var24;
               this.zone[var24] = var27;

               while (var28 < var29) {
                  int var31 = this.queue[var28++];
                  int var32 = var31 % this.w;
                  int var33 = var31 / this.w;

                  for (int[] var37 : InteriorDesigner.DIR) {
                     int var38 = var32 + var37[0];
                     int var39 = var33 + var37[1];
                     if (var38 >= 0 && var39 >= 0 && var38 < this.w && var39 < this.l) {
                        int var19 = var39 * this.w + var38;
                        if (this.safe[var19] && this.zone[var19] == 0) {
                           this.zone[var19] = var27;
                           this.queue[var29++] = var19;
                        }
                     }
                  }
               }
            }
         }
      }

      boolean wide(int var1, int var2) {
         for (int var3 = -2; var3 <= 0; var3++) {
            for (int var4 = -2; var4 <= 0; var4++) {
               int var5 = var1 + var4;
               int var6 = var2 + var3;
               if (var5 >= 0 && var6 >= 0 && var5 + 2 < this.w && var6 + 2 < this.l) {
                  boolean var7 = true;

                  for (int var8 = var6; var8 < var6 + 3 && var7; var8++) {
                     for (int var9 = var5; var9 < var5 + 3; var9++) {
                        if (!this.walk[var8 * this.w + var9]) {
                           var7 = false;
                           break;
                        }
                     }
                  }

                  if (var7) {
                     return true;
                  }
               }
            }
         }

         return false;
      }

      boolean connected(int var1, int var2) {
         if (var2 <= 0) {
            return false;
         } else {
            int var3 = -1;

            for (int var4 = 0; var4 < this.walk.length; var4++) {
               if (this.component[var4] == var1 && !this.blocked[var4]) {
                  var3 = var4;
                  break;
               }
            }

            if (var3 < 0) {
               return false;
            } else {
               if (++this.version == Integer.MAX_VALUE) {
                  Arrays.fill(this.seen, 0);
                  this.version = 1;
               }

               int var16 = 0;
               int var5 = 0;
               this.queue[var5++] = var3;
               this.seen[var3] = this.version;

               while (var16 < var5) {
                  int var6 = this.queue[var16++];
                  int var7 = var6 % this.w;
                  int var8 = var6 / this.w;

                  for (int[] var12 : InteriorDesigner.DIR) {
                     int var13 = var7 + var12[0];
                     int var14 = var8 + var12[1];
                     if (var13 >= 0 && var14 >= 0 && var13 < this.w && var14 < this.l) {
                        int var15 = var14 * this.w + var13;
                        if (this.component[var15] == var1 && !this.blocked[var15] && this.seen[var15] != this.version) {
                           this.seen[var15] = this.version;
                           this.queue[var5++] = var15;
                        }
                     }
                  }
               }

               return var5 == var2;
            }
         }
      }
   }

   public static final class Materials {
      public final BlockEntry body;
      public final BlockEntry accent;
      public final BlockEntry lamp;

      Materials(BlockEntry var1, BlockEntry var2, BlockEntry var3) {
         this.body = var1;
         this.accent = var2;
         this.lamp = var3;
      }
   }

   public static final class Plan {
      public final StudioDocument document;
      public final int rooms;
      public final int groups;
      public final int lamps;
      public final int blocks;
      public final boolean remote;

      Plan(StudioDocument var1, int var2, int var3, int var4, int var5) {
         this(var1, var2, var3, var4, var5, false);
      }

      Plan(StudioDocument var1, int var2, int var3, int var4, int var5, boolean var6) {
         this.document = var1;
         this.rooms = var2;
         this.groups = var3;
         this.lamps = var4;
         this.blocks = var5;
         this.remote = var6;
      }

      public String summary() {
         return "Кімнати: " + this.rooms + " · Меблі: " + this.groups + " · Лампи: " + this.lamps + " · Нові блоки: " + this.blocks;
      }

      public AiResult asResult() {
         return new AiResult(
            this.blocks == 0 ? null : this.document, this.remote ? "Interior Designer / AI verified" : "Interior Designer / Local", this.summary(), ""
         );
      }
   }

   public interface Resolver {
      BlockEntry resolve(String var1, boolean var2);
   }

   public static enum RoomType {
      MIXED("Змішані"),
      LIVING("Вітальня"),
      BEDROOM("Спальня"),
      LAB("Лабораторія"),
      OFFICE("Кабінет"),
      LIBRARY("Бібліотека"),
      WORKSHOP("Майстерня"),
      DINING("Їдальня");

      public final String label;

      private RoomType(String nullxx) {
         this.label = nullxx;
      }
   }

   public static enum Style {
      MODERN("Сучасний", "minecraft:quartz_block", "minecraft:wool:7", "minecraft:glowstone"),
      INDUSTRIAL("Індустріальний", "minecraft:iron_block", "minecraft:stonebrick", "minecraft:glowstone"),
      MEDIEVAL("Середньовічний", "minecraft:planks:1", "minecraft:brick_block", "minecraft:glowstone"),
      SCIFI("Sci-fi", "minecraft:quartz_block", "minecraft:stained_hardened_clay:9", "minecraft:glowstone"),
      CLASSICAL("Класичний", "minecraft:sandstone", "minecraft:planks:1", "minecraft:glowstone"),
      COZY("Затишний", "minecraft:planks", "minecraft:wool:14", "minecraft:glowstone");

      public final String label;
      public final String body;
      public final String accent;
      public final String lamp;

      private Style(String nullxx, String nullxxx, String nullxxxx, String nullxxxxx) {
         this.label = nullxx;
         this.body = nullxxx;
         this.accent = nullxxxx;
         this.lamp = nullxxxxx;
      }
   }
}
