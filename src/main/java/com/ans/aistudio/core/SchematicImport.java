package com.ans.aistudio.core;

import cpw.mods.fml.common.registry.GameData;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

public final class SchematicImport {
   private SchematicImport() {
   }

   public static boolean supports(String string91) {
      String string92 = string91.toLowerCase(Locale.ROOT);
      return string92.endsWith(".schematic") || string92.endsWith(".schem") || string92.endsWith(".litematic") || string92.endsWith(".nbt");
   }

   public static SchematicImport.Result read(File file17) throws IOException {
      String name9 = file17.getName().toLowerCase(Locale.ROOT);
      String name10 = file17.getName().replaceFirst("\\.[^.]+$", "");
      Map map6 = SafeNbt.read(file17);
      SchematicImport.Counter counter = new SchematicImport.Counter();
      if (name9.endsWith(".litematic")) {
         return new SchematicImport.Result(litematic(name10, map6, counter), "Litematic", counter);
      } else if (name9.endsWith(".schem")) {
         return new SchematicImport.Result(sponge(name10, map6, counter), "Sponge", counter);
      } else if (name9.endsWith(".nbt")) {
         return new SchematicImport.Result(structure(name10, map6, counter), "Structure NBT", counter);
      } else if (name9.endsWith(".schematic")) {
         return new SchematicImport.Result(legacy(name10, map6, counter), "MCEdit .schematic", counter);
      } else {
         throw new IOException("Непідтримуваний формат");
      }
   }

   private static int volume(int value219, int value220, int value221) throws IOException {
      if (value219 >= 1 && value220 >= 1 && value221 >= 1 && value219 <= 512 && value220 <= 512 && value221 <= 512 && (long)value219 * value220 * value221 <= 2097152L) {
         return value219 * value220 * value221;
      } else {
         throw new IOException("Розмір перевищує ліміт Studio (512, 2097152 блоків)");
      }
   }

   private static StudioDocument doc(String string91, int value219, int value220, int value221) throws IOException {
      volume(value219, value220, value221);
      return new StudioDocument(string91, value219, value220, value221);
   }

   private static int dim(Map<String, Object> map6, String string91) throws IOException {
      Object object5 = map6.get(string91);
      return object5 instanceof Short ? (Short)object5 & 65535 : SafeNbt.integer(object5);
   }

   private static int[] xyz(Object object5) throws IOException {
      Map map6 = SafeNbt.compound(object5);
      return new int[]{SafeNbt.integer(map6.get("x")), SafeNbt.integer(map6.get("y")), SafeNbt.integer(map6.get("z"))};
   }

   private static int[] triplet(Object object5) throws IOException {
      List list11 = SafeNbt.list(object5);
      if (list11.size() != 3) {
         throw new IOException("Некоректні XYZ");
      } else {
         return new int[]{SafeNbt.integer(list11.get(0)), SafeNbt.integer(list11.get(1)), SafeNbt.integer(list11.get(2))};
      }
   }

   private static SchematicImport.State unknown() {
      return new SchematicImport.State(new BlockEntry(Blocks.wool, 2), true, false);
   }

   private static SchematicImport.State modern(String string91) throws IOException {
      if (string91.length() > 512) {
         throw new IOException("Завеликий ідентифікатор блоку");
      } else {
         String string92 = string91.split("\\[", 2)[0];
         if (!string92.equals("minecraft:air") && !string92.equals("air") && !string92.equals("minecraft:void_air") && !string92.equals("minecraft:cave_air")) {
            BlockEntry blockEntry56 = ModernBlockMapper.mapTo1710(string91);
            if (blockEntry56.isAir()) {
               return unknown();
            } else {
               String string93 = string92.indexOf(58) < 0 ? "minecraft:" + string92 : string92;
               return new SchematicImport.State(blockEntry56, false, !blockEntry56.registryName.equals(string93) || string91.contains("["));
            }
         } else {
            return new SchematicImport.State(BlockEntry.AIR, false, false);
         }
      }
   }

   private static SchematicImport.State paletteState(Object object5) throws IOException {
      Map map6 = SafeNbt.compound(object5);
      String string91 = SafeNbt.str(map6.get("Name"));
      Object object6 = map6.get("Properties");
      if (object6 instanceof Map) {
         StringBuilder stringBuilder6 = new StringBuilder(string91).append('[');

         for (Entry entry5 : SafeNbt.compound(object6).entrySet()) {
            stringBuilder6.append((String)entry5.getKey()).append('=').append(SafeNbt.str(entry5.getValue())).append(',');
         }

         string91 = stringBuilder6.append(']').toString();
      }

      return modern(string91);
   }

   private static SchematicImport.State[] palette(Object object5) throws IOException {
      List list11 = SafeNbt.list(object5);
      if (!list11.isEmpty() && list11.size() <= 65536) {
         SchematicImport.State[] stateArray = new SchematicImport.State[list11.size()];

         for (int index293 = 0; index293 < stateArray.length; index293++) {
            stateArray[index293] = paletteState(list11.get(index293));
         }

         return stateArray;
      } else {
         throw new IOException("Некоректна палітра");
      }
   }

   private static void discard(SchematicImport.Counter counter, Map<String, Object> map6, String... stringArray14) {
      for (String string91 : stringArray14) {
         Object object5 = map6.get(string91);
         if (object5 instanceof List) {
            counter.discarded = counter.discarded + ((List)object5).size();
         }
      }
   }

   private static StudioDocument structure(String string91, Map<String, Object> map6, SchematicImport.Counter counter) throws IOException {
      int[] intArray17 = triplet(map6.get("size"));
      StudioDocument studioDocument28 = doc(string91, intArray17[0], intArray17[1], intArray17[2]);
      Object object5 = map6.get("palette");
      if (object5 == null) {
         List list11 = SafeNbt.list(map6.get("palettes"));
         if (list11.isEmpty()) {
            throw new IOException("Відсутня палітра");
         }

         object5 = list11.get(0);
      }

      SchematicImport.State[] stateArray = palette(object5);

      for (Object object6 : SafeNbt.list(map6.get("blocks"))) {
         Map map7 = SafeNbt.compound(object6);
         int[] intArray18 = triplet(map7.get("pos"));
         int value219 = SafeNbt.integer(map7.get("state"));
         if (value219 < 0
            || value219 >= stateArray.length
            || intArray18[0] < 0
            || intArray18[0] >= intArray17[0]
            || intArray18[1] < 0
            || intArray18[1] >= intArray17[1]
            || intArray18[2] < 0
            || intArray18[2] >= intArray17[2]) {
            throw new IOException("Некоректна позиція/стан структури");
         }

         stateArray[value219].put(studioDocument28, intArray18[0], intArray18[1], intArray18[2], counter);
         if (map7.containsKey("nbt")) {
            counter.discarded++;
         }
      }

      discard(counter, map6, "entities");
      return studioDocument28;
   }

   public static int readVarInt(byte[] byteArray5, int[] intArray17) throws IOException {
      int value219 = 0;

      for (int index293 = 0; index293 < 5; index293++) {
         if (intArray17[0] >= byteArray5.length) {
            throw new IOException("Обрізаний VarInt");
         }

         int value220 = byteArray5[intArray17[0]++] & 255;
         if (index293 == 4 && (value220 & 248) != 0) {
            throw new IOException("Завеликий VarInt");
         }

         value219 |= (value220 & 127) << 7 * index293;
         if ((value220 & 128) == 0) {
            return value219;
         }
      }

      throw new IOException("Некоректний VarInt");
   }

   private static StudioDocument sponge(String string91, Map<String, Object> map6, SchematicImport.Counter counter) throws IOException {
      if (map6.containsKey("Schematic")) {
         map6 = SafeNbt.compound(map6.get("Schematic"));
      }

      int value219 = dim(map6, "Width");
      int value220 = dim(map6, "Height");
      int value221 = dim(map6, "Length");
      StudioDocument studioDocument28 = doc(string91, value219, value220, value221);
      Map map7 = map6.get("Blocks") instanceof Map ? SafeNbt.compound(map6.get("Blocks")) : map6;
      Map map8 = SafeNbt.compound(map7.get("Palette"));
      if (!map8.isEmpty() && map8.size() <= 65536) {
         HashMap hashMap5 = new HashMap();

         for (Entry entry5 : (java.util.Set<Entry>)map8.entrySet()) {
            int value222 = SafeNbt.integer(entry5.getValue());
            if (value222 < 0 || hashMap5.put(value222, modern((String)entry5.getKey())) != null) {
               throw new IOException("Некоректний ID палітри");
            }
         }

         byte[] byteArray5 = SafeNbt.bytes(map7.get(map7 == map6 ? "BlockData" : "Data"));
         int[] intArray17 = new int[]{0};
         int value223 = volume(value219, value220, value221);

         for (int index293 = 0; index293 < value223; index293++) {
            SchematicImport.State state2 = (SchematicImport.State)hashMap5.get(readVarInt(byteArray5, intArray17));
            if (state2 == null) {
               throw new IOException("Невідомий ID палітри");
            }

            state2.put(studioDocument28, index293 % value219, index293 / (value219 * value221), index293 / value219 % value221, counter);
         }

         if (intArray17[0] != byteArray5.length) {
            throw new IOException("Зайві дані Sponge");
         } else {
            discard(counter, map6, "Entities", "TileEntities", "BlockEntities");
            if (map7 != map6) {
               discard(counter, map7, "BlockEntities");
            }

            return studioDocument28;
         }
      } else {
         throw new IOException("Некоректна палітра");
      }
   }

   private static Block lookup(String string91) {
      Block object5 = (Block)GameData.getBlockRegistry().getObject(string91);
      if (object5 == null || object5 == Blocks.air) {
         object5 = Block.getBlockFromName(string91);
      }

      return object5;
   }

   private static StudioDocument legacy(String string91, Map<String, Object> map6, SchematicImport.Counter counter) throws IOException {
      int value219 = dim(map6, "Width");
      int value220 = dim(map6, "Height");
      int value221 = dim(map6, "Length");
      int value222 = volume(value219, value220, value221);
      byte[] byteArray5 = SafeNbt.bytes(map6.get("Blocks"));
      byte[] byteArray6 = SafeNbt.bytes(map6.get("Data"));
      byte[] byteArray7 = map6.containsKey("AddBlocks") ? SafeNbt.bytes(map6.get("AddBlocks")) : null;
      if (byteArray5.length == value222 && byteArray6.length == value222 && (byteArray7 == null || byteArray7.length == (value222 + 1) / 2)) {
         HashMap hashMap5 = new HashMap();
         Object object5 = map6.get("SchematicaMapping");
         if (object5 instanceof Map) {
            for (Entry entry5 : SafeNbt.compound(object5).entrySet()) {
               hashMap5.put(SafeNbt.integer(entry5.getValue()) & 65535, (String)entry5.getKey());
            }
         }

         StudioDocument studioDocument28 = doc(string91, value219, value220, value221);
         HashMap hashMap6 = new HashMap();

         for (int index293 = 0; index293 < value222; index293++) {
            int value223 = byteArray5[index293] & 255;
            if (byteArray7 != null) {
               value223 |= ((byteArray7[index293 / 2] & 255) >> 4 * (index293 % 2) & 15) << 8;
            }

            int value224 = byteArray6[index293] & 15;
            int value225 = value223 << 4 | value224;
            SchematicImport.State state2 = (SchematicImport.State)hashMap6.get(value225);
            if (state2 == null) {
               Block blockById = hashMap5.containsKey(value223)
                  ? lookup((String)hashMap5.get(value223))
                  : (hashMap5.isEmpty() ? Block.getBlockById(value223) : (value223 == 0 ? Blocks.air : null));
               state2 = blockById != null && (blockById != Blocks.air || value223 == 0)
                  ? new SchematicImport.State(new BlockEntry(blockById, value224), false, false)
                  : unknown();
               hashMap6.put(value225, state2);
            }

            state2.put(studioDocument28, index293 % value219, index293 / (value219 * value221), index293 / value219 % value221, counter);
         }

         discard(counter, map6, "Entities", "TileEntities");
         return studioDocument28;
      } else {
         throw new IOException("Некоректна довжина .schematic");
      }
   }

   public static int packed(long[] longArray2, int value219, int value220) throws IOException {
      long value221 = (long)value219 * value220;
      int value222 = (int)(value221 >>> 6);
      int value223 = (int)(value221 & 63L);
      if (value222 < longArray2.length && (value223 + value219 <= 64 || value222 + 1 < longArray2.length)) {
         long value224 = longArray2[value222] >>> value223;
         if (value223 + value219 > 64) {
            value224 |= longArray2[value222 + 1] << 64 - value223;
         }

         return (int)(value224 & (1L << value219) - 1L);
      } else {
         throw new IOException("Обрізаний BlockStates");
      }
   }

   private static StudioDocument litematic(String string91, Map<String, Object> map6, SchematicImport.Counter counter) throws IOException {
      Map map7 = SafeNbt.compound(map6.get("Regions"));
      if (!map7.isEmpty() && map7.size() <= 256) {
         long[] longArray2 = new long[]{Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE};
         long[] longArray3 = new long[]{Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE};
         long value219 = 0L;

         for (Object object5 : map7.values()) {
            Map map8 = SafeNbt.compound(object5);
            int[] intArray17 = xyz(map8.get("Position"));
            int[] intArray18 = xyz(map8.get("Size"));
            int[] intArray19 = new int[3];

            for (int index293 = 0; index293 < 3; index293++) {
               if (intArray18[index293] == Integer.MIN_VALUE || intArray18[index293] == 0) {
                  throw new IOException("Некоректний регіон");
               }

               intArray19[index293] = Math.abs(intArray18[index293]);
               long value220 = (long)intArray17[index293] + intArray18[index293] - (intArray18[index293] > 0 ? 1 : -1);
               longArray2[index293] = Math.min(longArray2[index293], Math.min((long)intArray17[index293], value220));
               longArray3[index293] = Math.max(longArray3[index293], Math.max((long)intArray17[index293], value220));
            }

            value219 += volume(intArray19[0], intArray19[1], intArray19[2]);
            if (value219 > 2097152L) {
               throw new IOException("Сумарний обсяг регіонів завеликий");
            }
         }

         int[] intArray20 = new int[3];

         for (int index294 = 0; index294 < 3; index294++) {
            long value221 = longArray3[index294] - longArray2[index294] + 1L;
            if (value221 > 512L) {
               throw new IOException("Завеликий регіон");
            }

            intArray20[index294] = (int)value221;
         }

         StudioDocument studioDocument28 = doc(string91, intArray20[0], intArray20[1], intArray20[2]);

         for (Object object6 : map7.values()) {
            Map map9 = SafeNbt.compound(object6);
            int[] intArray21 = xyz(map9.get("Position"));
            int[] intArray22 = xyz(map9.get("Size"));
            int[] intArray23 = new int[3];
            int[] intArray24 = new int[3];

            for (int index295 = 0; index295 < 3; index295++) {
               intArray23[index295] = Math.abs(intArray22[index295]);
               intArray24[index295] = (int)(Math.min((long)intArray21[index295], (long)intArray21[index295] + intArray22[index295] - (intArray22[index295] > 0 ? 1 : -1)) - longArray2[index295]);
            }

            SchematicImport.State[] stateArray = palette(map9.get("BlockStatePalette"));
            int value222 = Math.max(2, 32 - Integer.numberOfLeadingZeros(stateArray.length - 1));
            long[] longArray4 = SafeNbt.longs(map9.get("BlockStates"));
            int value223 = volume(intArray23[0], intArray23[1], intArray23[2]);
            if (longArray4.length != ((long)value223 * value222 + 63L) / 64L) {
               throw new IOException("Некоректний BlockStates");
            }

            for (int index296 = 0; index296 < value223; index296++) {
               int value224 = packed(longArray4, value222, index296);
               if (value224 >= stateArray.length) {
                  throw new IOException("Некоректний стан Litematic");
               }

               stateArray[value224].put(studioDocument28, intArray24[0] + index296 % intArray23[0], intArray24[1] + index296 / (intArray23[0] * intArray23[2]), intArray24[2] + index296 / intArray23[0] % intArray23[2], counter);
            }

            discard(counter, map9, "Entities", "TileEntities", "PendingBlockTicks", "PendingFluidTicks");
         }

         return studioDocument28;
      } else {
         throw new IOException("Некоректна кількість регіонів");
      }
   }

   private static final class Counter {
      int approx;
      int missing;
      int discarded;

      private Counter() {
      }
   }

   public static final class Result {
      public final StudioDocument document;
      public final int substitutions;
      public final int missing;
      public final int discardedData;
      public final String format;

      Result(StudioDocument studioDocument28, String string91, SchematicImport.Counter counter) {
         this.document = studioDocument28;
         this.format = string91;
         this.substitutions = counter.approx;
         this.missing = counter.missing;
         this.discardedData = counter.discarded;
      }

      public String summary() {
         return this.format
            + " | "
            + this.document.getWidth()
            + "×"
            + this.document.getHeight()
            + "×"
            + this.document.getLength()
            + " | заміни: "
            + this.substitutions
            + " | невідомі: "
            + this.missing
            + " | NBT/сутності пропущено: "
            + this.discardedData;
      }
   }

   private static final class State {
      final BlockEntry b;
      final boolean unknown;
      final boolean approx;

      State(BlockEntry blockEntry56, boolean flag34, boolean flag35) {
         this.b = blockEntry56;
         this.unknown = flag34;
         this.approx = flag35;
      }

      void put(StudioDocument studioDocument28, int value219, int value220, int value221, SchematicImport.Counter counter) {
         if (this.unknown) {
            counter.missing++;
         } else if (this.approx) {
            counter.approx++;
         }

         studioDocument28.setBlockRaw(value219, value220, value221, this.b);
      }
   }
}
