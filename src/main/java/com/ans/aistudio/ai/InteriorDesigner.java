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

   private static String exactId(String string39) {
      String string40 = string39 == null ? "" : string39.trim();
      if (!string40.matches("[A-Za-z0-9_.-]+:[A-Za-z0-9_./-]+(?::(?:[0-9]|1[0-5]))?")) {
         throw new IllegalArgumentException("Потрібен точний ID mod:block[:meta]: " + string40);
      } else {
         return string40.endsWith(":0") ? string40.substring(0, string40.length() - 2) : string40;
      }
   }

   public static BlockEntry resolveExact(String string39, boolean flag21) {
      String string40 = exactId(string39);
      BlockEntry blockEntry38 = BlockEntry.parse(string40);
      if (blockEntry38 == null || blockEntry38.isAir() || !blockEntry38.getSpec().equals(string40)) {
         throw new IllegalArgumentException("Блок не знайдено у реєстрі: " + string40);
      } else if (blockEntry38.block.hasTileEntity(blockEntry38.meta)
         || blockEntry38.block instanceof BlockFalling
         || !blockEntry38.block.getMaterial().isSolid()
         || blockEntry38.toItemStack() == null) {
         throw new IllegalArgumentException("Небезпечний або непереносний блок: " + string40);
      } else if (!blockEntry38.block.isOpaqueCube() && !flag21) {
         throw new IllegalArgumentException("Меблі потребують повного твердого блоку: " + string40);
      } else if (flag21 && blockEntry38.block.getLightValue() <= 0) {
         throw new IllegalArgumentException("Блок не випромінює світло: " + string40);
      } else {
         String string41 = string40.toLowerCase(Locale.ROOT);
         if (!string41.contains("tnt")
            && !string41.contains("explos")
            && !string41.contains("bomb")
            && !string41.contains("reactor")
            && !string41.contains("machine")
            && !string41.contains("radioactive")
            && !string41.contains("redstone_block")
            && !string41.contains("fire")) {
            return blockEntry38;
         } else {
            throw new IllegalArgumentException("Активний блок не дозволено: " + string40);
         }
      }
   }

   public static InteriorDesigner.Materials materials(InteriorDesigner.Config config2, InteriorDesigner.Resolver resolver) {
      return new InteriorDesigner.Materials(
         resolver.resolve(config2.body.trim().isEmpty() ? config2.style.body : config2.body, false),
         resolver.resolve(config2.accent.trim().isEmpty() ? config2.style.accent : config2.accent, false),
         resolver.resolve(config2.lamp.trim().isEmpty() ? config2.style.lamp : config2.lamp, true)
      );
   }

   private static boolean air(StudioDocument studioDocument16, int value120, int value121, int value122) {
      return studioDocument16.inBounds(value120, value121, value122) && studioDocument16.getBlock(value120, value121, value122).isAir();
   }

   private static boolean walk(StudioDocument studioDocument16, int value120, int value121, int value122) {
      return value121 > 0 && air(studioDocument16, value120, value121, value122) && air(studioDocument16, value120, value121 + 1, value122) && !studioDocument16.getBlock(value120, value121 - 1, value122).isAir();
   }

   private static String name(BlockEntry blockEntry38) {
      String spec3 = blockEntry38.getSpec();
      int value120 = spec3.lastIndexOf(58);
      if (value120 > spec3.indexOf(58)) {
         spec3 = spec3.substring(0, value120);
      }

      return spec3.toLowerCase(Locale.ROOT);
   }

   private static boolean safeFloor(BlockEntry blockEntry38) {
      String string39 = name(blockEntry38);
      return !blockEntry38.isAir() && (SAFE_IDS.contains(string39) || decorativeMod(string39)) && !string39.endsWith("slab") && !blockEntry38.isTransparent();
   }

   private static boolean decorativeMod(String string39) {
      return !string39.startsWith("minecraft:")
            && !string39.contains("machine")
            && !string39.contains("casing")
            && !string39.contains("reactor")
            && !string39.contains("ore")
            && !string39.contains("cable")
            && !string39.contains("pipe")
         ? string39.contains("marble")
            || string39.contains("basalt")
            || string39.contains("limestone")
            || string39.contains("granite")
            || string39.contains("brick")
            || string39.contains("concrete")
            || string39.contains("plank")
            || string39.contains("decorative")
         : false;
   }

   private static boolean protectedBlock(BlockEntry blockEntry38) {
      if (blockEntry38.isAir()) {
         return false;
      } else {
         String string39 = name(blockEntry38);
         return !string39.startsWith("minecraft:")
            || string39.contains("door")
            || string39.contains("gate")
            || string39.contains("ladder")
            || string39.contains("stair")
            || string39.contains("rail")
            || string39.contains("chest")
            || string39.contains("furnace")
            || string39.contains("lever")
            || string39.contains("button")
            || string39.contains("redstone")
            || string39.contains("piston")
            || string39.contains("hopper")
            || string39.contains("dispenser");
      }
   }

   private static int ceiling(StudioDocument studioDocument16, int value120, int value121, int value122) {
      for (int index219 = value121 + 2; index219 <= Math.min(studioDocument16.getHeight() - 1, value121 + 8); index219++) {
         if (!studioDocument16.getBlock(value120, index219, value122).isAir()) {
            return index219;
         }
      }

      return -1;
   }

   private static boolean reserved(StudioDocument studioDocument16, int value120, int value121, int value122) {
      for (int index219 = -1; index219 <= 1; index219++) {
         for (int index220 = -1; index220 <= 1; index220++) {
            if (!studioDocument16.inBounds(value120 + index220, value121, value122 + index219)) {
               return true;
            }

            for (int index221 = -1; index221 <= 1; index221++) {
               BlockEntry block5 = studioDocument16.getBlock(value120 + index220, value121 + index221, value122 + index219);
               if ((index221 != -1 || !decorativeMod(name(block5))) && protectedBlock(block5)) {
                  return true;
               }
            }

            if ((index220 == 0 || index219 == 0)
               && air(studioDocument16, value120 + index220, value121, value122 + index219)
               && air(studioDocument16, value120 + index220, value121 + 1, value122 + index219)
               && studioDocument16.getBlock(value120 + index220, value121 - 1, value122 + index219).isAir()) {
               return true;
            }
         }
      }

      return false;
   }

   public static InteriorDesigner.Plan design(StudioDocument studioDocument16, InteriorDesigner.Config config2) {
      return design(studioDocument16, config2, InteriorDesigner::resolveExact);
   }

   public static InteriorDesigner.Plan design(StudioDocument studioDocument16, InteriorDesigner.Config config2, InteriorDesigner.Resolver resolver) {
      return design(studioDocument16, config2, materials(config2, resolver));
   }

   public static InteriorDesigner.Plan design(StudioDocument studioDocument16, InteriorDesigner.Config config2, InteriorDesigner.Materials materials2) {
      if (config2.density >= 5 && config2.density <= 25) {
         StudioDocument studioDocument17 = AiWorkshop.copy(studioDocument16);
         int value120 = 0;
         int value121 = 0;
         int value122 = 0;
         int value123 = 0;
         int value124 = 0;

         for (int index219 = 1; index219 < studioDocument16.getHeight() - 1; index219++) {
            if (Thread.currentThread().isInterrupted()) {
               throw new IllegalStateException("Перервано");
            }

            InteriorDesigner.Layer layer2 = new InteriorDesigner.Layer(studioDocument16, index219, config2.requireRoof);
            if (!layer2.eligible.isEmpty()) {
               int[] intArray6 = new int[layer2.roomCount + 1];
               value123 += layer2.zoneCount;

               for (int index220 = 0; index220 < 2 && config2.furniture && value120 < 96 && value124 < 480; index220++) {
                  for (int index221 : layer2.eligible) {
                     if (value120 < 96 && value124 < 480) {
                        int value125 = index221 % layer2.w;
                        int value126 = index221 / layer2.w;
                        int value127 = layer2.component[index221];
                        if (layer2.blocked[index221] || !air(studioDocument17, value125, index219, value126) || !air(studioDocument17, value125, index219 + 1, value126)) {
                           continue;
                        }

                        int value128 = wallDirection(studioDocument16, value125, index219, value126);
                        if (index220 == 0 && value128 < 0 || index220 == 1 && value128 >= 0 || index220 == 1 && (value125 + value126 + index219) % 5 != 0) {
                           continue;
                        }

                        int value129 = Math.max(1, layer2.sizes[value127] * config2.density / 100);
                        if (intArray6[value127] >= value129) {
                           continue;
                        }

                        InteriorDesigner.RoomType roomType = config2.type == InteriorDesigner.RoomType.MIXED
                           ? InteriorDesigner.RoomType.values()[1 + Math.floorMod(layer2.zone[index221] + index219, InteriorDesigner.RoomType.values().length - 1)]
                           : config2.type;
                        int value130 = value128 < 0 ? 0 : (value128 + 1) % 4;
                        int[] intArray7 = DIR[value130];
                        int[] intArray8 = DIR[(value130 + 1) % 4];
                        int[][] intArray9 = footprint(roomType, value120);
                        int[] intArray10 = new int[intArray9.length];
                        boolean flag21 = true;
                        int value131 = 0;

                        while (value131 < intArray9.length) {
                           int value132 = value125 + intArray7[0] * intArray9[value131][0] + intArray8[0] * intArray9[value131][1];
                           int value133 = value126 + intArray7[1] * intArray9[value131][0] + intArray8[1] * intArray9[value131][1];
                           if (value132 >= 0 && value133 >= 0 && value132 < layer2.w && value133 < layer2.l) {
                              int value134 = value133 * layer2.w + value132;
                              intArray10[value131] = value134;
                              if (layer2.safe[value134]
                                 && layer2.component[value134] == value127
                                 && !layer2.blocked[value134]
                                 && air(studioDocument17, value132, index219, value133)
                                 && air(studioDocument17, value132, index219 + 1, value133)) {
                                 for (int[] intArray11 : DIR) {
                                    int value135 = value132 + intArray11[0];
                                    int value136 = value133 + intArray11[1];
                                    if (value135 >= 0 && value136 >= 0 && value135 < layer2.w && value136 < layer2.l && layer2.blocked[value136 * layer2.w + value135]) {
                                       flag21 = false;
                                       break;
                                    }
                                 }

                                 if (!flag21) {
                                    break;
                                 }

                                 value131++;
                                 continue;
                              }

                              flag21 = false;
                              break;
                           }

                           flag21 = false;
                           break;
                        }

                        if (!flag21 || intArray6[value127] + intArray10.length > value129) {
                           continue;
                        }

                        value124++;

                        for (int index222 : intArray10) {
                           layer2.blocked[index222] = true;
                        }

                        if (!layer2.connected(value127, layer2.sizes[value127] - intArray6[value127] - intArray10.length)) {
                           for (int index223 : intArray10) {
                              layer2.blocked[index223] = false;
                           }
                           continue;
                        }

                        for (int index224 = 0; index224 < intArray10.length; index224++) {
                           int value137 = intArray10[index224] % layer2.w;
                           int value138 = intArray10[index224] / layer2.w;
                           studioDocument17.setBlockRaw(value137, index219, value138, index224 == 0 ? materials2.body : materials2.accent);
                           value122++;
                           if ((roomType == InteriorDesigner.RoomType.LIBRARY || roomType == InteriorDesigner.RoomType.WORKSHOP)
                              && index224 == 0
                              && air(studioDocument17, value137, index219 + 1, value138)) {
                              studioDocument17.setBlockRaw(value137, index219 + 1, value138, materials2.accent);
                              value122++;
                           }
                        }

                        intArray6[value127] += intArray10.length;
                        value120++;
                        continue;
                     }
                  }
               }

               if (config2.lighting && value121 < 128) {
                  for (int index225 : layer2.eligible) {
                     if (value121 >= 128) {
                        break;
                     }

                     int value139 = index225 % layer2.w;
                     int value140 = index225 / layer2.w;
                     int value141 = layer2.roof[index225];
                     if (value141 >= index219 + 3
                        && value139 % 6 == 3
                        && value140 % 6 == 3
                        && air(studioDocument17, value139, value141 - 1, value140)
                        && air(studioDocument17, value139, value141 - 2, value140)
                        && !protectedBlock(studioDocument16.getBlock(value139, value141, value140))
                        && !nearLight(studioDocument17, value139, value141 - 1, value140, materials2.lamp)) {
                        studioDocument17.setBlockRaw(value139, value141 - 1, value140, materials2.lamp);
                        value121++;
                        value122++;
                     }
                  }
               }
            }
         }

         return new InteriorDesigner.Plan(studioDocument17, value123, value120, value121, value122);
      } else {
         throw new IllegalArgumentException("Щільність: 5–25%");
      }
   }

   private static int wallDirection(StudioDocument studioDocument16, int value120, int value121, int value122) {
      for (int index219 = 0; index219 < 4; index219++) {
         int value123 = value120 + DIR[index219][0];
         int value124 = value122 + DIR[index219][1];
         if (studioDocument16.inBounds(value123, value121, value124) && !studioDocument16.getBlock(value123, value121, value124).isAir() && !studioDocument16.getBlock(value123, value121 + 1, value124).isAir()) {
            return index219;
         }
      }

      return -1;
   }

   private static int[][] footprint(InteriorDesigner.RoomType roomType, int value120) {
      switch (roomType) {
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

   private static boolean nearLight(StudioDocument studioDocument16, int value120, int value121, int value122, BlockEntry blockEntry38) {
      for (int index219 = -3; index219 <= 3; index219++) {
         for (int index220 = -3; index220 <= 3; index220++) {
            if (Math.abs(index220) + Math.abs(index219) <= 4 && studioDocument16.getBlock(value120 + index220, value121, value122 + index219).equals(blockEntry38)) {
               return true;
            }
         }
      }

      return false;
   }

   public static InteriorDesigner.Plan validateProposal(StudioDocument studioDocument16, StudioDocument studioDocument17, InteriorDesigner.Config config2, InteriorDesigner.Materials materials2) {
      if (studioDocument17.getWidth() == studioDocument16.getWidth() && studioDocument17.getHeight() == studioDocument16.getHeight() && studioDocument17.getLength() == studioDocument16.getLength()) {
         int value120 = 0;
         int value121 = 0;
         int value122 = 0;

         for (int index219 = 0; index219 < studioDocument16.getHeight(); index219++) {
            for (int index220 = 0; index220 < studioDocument16.getLength(); index220++) {
               for (int index221 = 0; index221 < studioDocument16.getWidth(); index221++) {
                  BlockEntry block5 = studioDocument16.getBlock(index221, index219, index220);
                  BlockEntry block6 = studioDocument17.getBlock(index221, index219, index220);
                  if (!block5.equals(block6)) {
                     if (!block5.isAir() || block6.isAir()) {
                        throw new IllegalArgumentException("AI намагався змінити існуючий блок");
                     }

                     if (!block6.equals(materials2.body) && !block6.equals(materials2.accent) && !block6.equals(materials2.lamp)) {
                        throw new IllegalArgumentException("AI використав блок поза обраною палітрою");
                     }

                     if (block6.equals(materials2.lamp) && !config2.lighting) {
                        throw new IllegalArgumentException("AI додав лампу всупереч налаштуванню");
                     }

                     if (++value120 > 1024) {
                        throw new IllegalArgumentException("AI: занадто багато нових блоків");
                     }

                     boolean block7 = walk(studioDocument16, index221, index219, index220) && !reserved(studioDocument16, index221, index219, index220) && safeFloor(studioDocument16.getBlock(index221, index219 - 1, index220))
                        || index219 > 1
                           && walk(studioDocument16, index221, index219 - 1, index220)
                           && !reserved(studioDocument16, index221, index219 - 1, index220)
                           && safeFloor(studioDocument16.getBlock(index221, index219 - 2, index220));
                     int value123 = walk(studioDocument16, index221, index219, index220) ? index219 : index219 - 1;
                     if (block7 && config2.requireRoof && ceiling(studioDocument16, index221, value123, index220) < 0) {
                        block7 = false;
                     }

                     if (block7 && studioDocument17.getBlock(index221, index219 - 1, index220).isAir()) {
                        block7 = false;
                     }

                     boolean flag21 = false;
                     if (block6.equals(materials2.lamp)
                        && config2.lighting
                        && studioDocument16.inBounds(index221, index219 + 1, index220)
                        && !studioDocument16.getBlock(index221, index219 + 1, index220).isAir()
                        && !protectedBlock(studioDocument16.getBlock(index221, index219 + 1, index220))) {
                        for (int index222 = Math.max(1, index219 - 6); index222 <= index219 - 2; index222++) {
                           if (walk(studioDocument16, index221, index222, index220) && !reserved(studioDocument16, index221, index222, index220)) {
                              flag21 = true;
                              break;
                           }
                        }
                     }

                     if ((!config2.furniture || !block7) && !flag21) {
                        throw new IllegalArgumentException("AI запропонував блок у проході або поза кімнатою");
                     }

                     if (flag21) {
                        value121++;
                     }
                  }
               }
            }
         }

         for (int index223 = 1; index223 < studioDocument16.getHeight() - 1; index223++) {
            InteriorDesigner.Layer layer2 = new InteriorDesigner.Layer(studioDocument16, index223, config2.requireRoof);
            int[] intArray6 = new int[layer2.roomCount + 1];

            for (int index224 = 0; index224 < layer2.walk.length; index224++) {
               if (layer2.walk[index224]
                  && (!studioDocument17.getBlock(index224 % layer2.w, index223, index224 / layer2.w).isAir() || !studioDocument17.getBlock(index224 % layer2.w, index223 + 1, index224 / layer2.w).isAir())) {
                  if (!layer2.safe[index224]) {
                     throw new IllegalArgumentException("AI перекрив захищений прохід");
                  }

                  layer2.blocked[index224] = true;
                  intArray6[layer2.component[index224]]++;
               }
            }

            for (int index225 = 1; index225 <= layer2.roomCount; index225++) {
               if (intArray6[index225] > 0) {
                  if (intArray6[index225] > Math.max(1, layer2.sizes[index225] * config2.density / 100) || !layer2.connected(index225, layer2.sizes[index225] - intArray6[index225])) {
                     throw new IllegalArgumentException("AI перекрив зв’язність або щільність кімнати");
                  }

                  value122++;
               }
            }
         }

         return new InteriorDesigner.Plan(AiWorkshop.copy(studioDocument17), value122, 0, value121, value120, true);
      } else {
         throw new IllegalArgumentException("AI змінив габарити схеми");
      }
   }

   static {
      for (String string39 : SAFE_VANILLA) {
         SAFE_IDS.add("minecraft:" + string39);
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
         InteriorDesigner.Config config2 = new InteriorDesigner.Config();
         config2.type = this.type;
         config2.style = this.style;
         config2.density = this.density;
         config2.lighting = this.lighting;
         config2.requireRoof = this.requireRoof;
         config2.furniture = this.furniture;
         config2.body = this.body;
         config2.accent = this.accent;
         config2.lamp = this.lamp;
         return config2;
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

      Layer(StudioDocument studioDocument16, int value120, boolean flag21) {
         this.y = value120;
         this.w = studioDocument16.getWidth();
         this.l = studioDocument16.getLength();
         int value121 = this.w * this.l;
         this.walk = new boolean[value121];
         this.inside = new boolean[value121];
         this.safe = new boolean[value121];
         this.blocked = new boolean[value121];
         this.protectedCells = new boolean[value121];
         this.roof = new int[value121];
         this.component = new int[value121];
         this.zone = new int[value121];
         this.queue = new int[value121];
         this.seen = new int[value121];
         this.sizes = new int[value121 + 1];
         Arrays.fill(this.roof, -1);

         for (int index219 = 0; index219 < this.l; index219++) {
            for (int index220 = 0; index220 < this.w; index220++) {
               int value122 = index219 * this.w + index220;
               if (this.walk[value122] = InteriorDesigner.walk(studioDocument16, index220, value120, index219)) {
                  this.roof[value122] = InteriorDesigner.ceiling(studioDocument16, index220, value120, index219);
                  this.inside[value122] = !flag21 || this.roof[value122] >= 0;
                  this.protectedCells[value122] = InteriorDesigner.reserved(studioDocument16, index220, value120, index219);
                  this.safe[value122] = this.inside[value122] && !this.protectedCells[value122] && InteriorDesigner.safeFloor(studioDocument16.getBlock(index220, value120 - 1, index219));
               }
            }
         }

         for (int index221 = 0; index221 < value121; index221++) {
            if (this.walk[index221] && this.component[index221] == 0) {
               int value123 = ++this.roomCount;
               int value124 = 0;
               int value125 = 0;
               this.queue[value124++] = index221;
               this.component[index221] = value123;

               while (value125 < value124) {
                  int value126 = this.queue[value125++];
                  int value127 = value126 % this.w;
                  int value128 = value126 / this.w;

                  for (int[] intArray6 : InteriorDesigner.DIR) {
                     int value129 = value127 + intArray6[0];
                     int value130 = value128 + intArray6[1];
                     if (value129 >= 0 && value130 >= 0 && value129 < this.w && value130 < this.l) {
                        int value131 = value130 * this.w + value129;
                        if (this.walk[value131] && this.component[value131] == 0) {
                           this.component[value131] = value123;
                           this.queue[value124++] = value131;
                        }
                     }
                  }
               }

               this.sizes[value123] = value124;
            }
         }

         for (int index222 = 0; index222 < value121; index222++) {
            if (this.safe[index222]) {
               if (this.sizes[this.component[index222]] >= 9 && this.wide(index222 % this.w, index222 / this.w)) {
                  this.eligible.add(index222);
               } else {
                  this.safe[index222] = false;
               }
            }
         }

         for (int index223 : this.eligible) {
            if (this.zone[index223] == 0) {
               int value132 = ++this.zoneCount;
               int value133 = 0;
               int value134 = 0;
               this.queue[value134++] = index223;
               this.zone[index223] = value132;

               while (value133 < value134) {
                  int value135 = this.queue[value133++];
                  int value136 = value135 % this.w;
                  int value137 = value135 / this.w;

                  for (int[] intArray7 : InteriorDesigner.DIR) {
                     int value138 = value136 + intArray7[0];
                     int value139 = value137 + intArray7[1];
                     if (value138 >= 0 && value139 >= 0 && value138 < this.w && value139 < this.l) {
                        int value140 = value139 * this.w + value138;
                        if (this.safe[value140] && this.zone[value140] == 0) {
                           this.zone[value140] = value132;
                           this.queue[value134++] = value140;
                        }
                     }
                  }
               }
            }
         }
      }

      boolean wide(int value120, int value121) {
         for (int index219 = -2; index219 <= 0; index219++) {
            for (int index220 = -2; index220 <= 0; index220++) {
               int value122 = value120 + index220;
               int value123 = value121 + index219;
               if (value122 >= 0 && value123 >= 0 && value122 + 2 < this.w && value123 + 2 < this.l) {
                  boolean flag21 = true;

                  for (int index221 = value123; index221 < value123 + 3 && flag21; index221++) {
                     for (int index222 = value122; index222 < value122 + 3; index222++) {
                        if (!this.walk[index221 * this.w + index222]) {
                           flag21 = false;
                           break;
                        }
                     }
                  }

                  if (flag21) {
                     return true;
                  }
               }
            }
         }

         return false;
      }

      boolean connected(int value120, int value121) {
         if (value121 <= 0) {
            return false;
         } else {
            int value122 = -1;

            for (int index219 = 0; index219 < this.walk.length; index219++) {
               if (this.component[index219] == value120 && !this.blocked[index219]) {
                  value122 = index219;
                  break;
               }
            }

            if (value122 < 0) {
               return false;
            } else {
               if (++this.version == Integer.MAX_VALUE) {
                  Arrays.fill(this.seen, 0);
                  this.version = 1;
               }

               int value123 = 0;
               int value124 = 0;
               this.queue[value124++] = value122;
               this.seen[value122] = this.version;

               while (value123 < value124) {
                  int value125 = this.queue[value123++];
                  int value126 = value125 % this.w;
                  int value127 = value125 / this.w;

                  for (int[] intArray6 : InteriorDesigner.DIR) {
                     int value128 = value126 + intArray6[0];
                     int value129 = value127 + intArray6[1];
                     if (value128 >= 0 && value129 >= 0 && value128 < this.w && value129 < this.l) {
                        int value130 = value129 * this.w + value128;
                        if (this.component[value130] == value120 && !this.blocked[value130] && this.seen[value130] != this.version) {
                           this.seen[value130] = this.version;
                           this.queue[value124++] = value130;
                        }
                     }
                  }
               }

               return value124 == value121;
            }
         }
      }
   }

   public static final class Materials {
      public final BlockEntry body;
      public final BlockEntry accent;
      public final BlockEntry lamp;

      Materials(BlockEntry blockEntry38, BlockEntry blockEntry39, BlockEntry blockEntry40) {
         this.body = blockEntry38;
         this.accent = blockEntry39;
         this.lamp = blockEntry40;
      }
   }

   public static final class Plan {
      public final StudioDocument document;
      public final int rooms;
      public final int groups;
      public final int lamps;
      public final int blocks;
      public final boolean remote;

      Plan(StudioDocument studioDocument16, int value120, int value121, int value122, int value123) {
         this(studioDocument16, value120, value121, value122, value123, false);
      }

      Plan(StudioDocument studioDocument16, int value120, int value121, int value122, int value123, boolean flag21) {
         this.document = studioDocument16;
         this.rooms = value120;
         this.groups = value121;
         this.lamps = value122;
         this.blocks = value123;
         this.remote = flag21;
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
      BlockEntry resolve(String string39, boolean flag21);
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
