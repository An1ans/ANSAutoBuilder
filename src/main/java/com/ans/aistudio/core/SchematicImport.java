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

   public static boolean supports(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.endsWith(".schematic") || var1.endsWith(".schem") || var1.endsWith(".litematic") || var1.endsWith(".nbt");
   }

   public static SchematicImport.Result read(File var0) throws IOException {
      String var1 = var0.getName().toLowerCase(Locale.ROOT);
      String var2 = var0.getName().replaceFirst("\\.[^.]+$", "");
      Map var3 = SafeNbt.read(var0);
      SchematicImport.Counter var4 = new SchematicImport.Counter();
      if (var1.endsWith(".litematic")) {
         return new SchematicImport.Result(litematic(var2, var3, var4), "Litematic", var4);
      } else if (var1.endsWith(".schem")) {
         return new SchematicImport.Result(sponge(var2, var3, var4), "Sponge", var4);
      } else if (var1.endsWith(".nbt")) {
         return new SchematicImport.Result(structure(var2, var3, var4), "Structure NBT", var4);
      } else if (var1.endsWith(".schematic")) {
         return new SchematicImport.Result(legacy(var2, var3, var4), "MCEdit .schematic", var4);
      } else {
         throw new IOException("Непідтримуваний формат");
      }
   }

   private static int volume(int var0, int var1, int var2) throws IOException {
      if (var0 >= 1 && var1 >= 1 && var2 >= 1 && var0 <= 512 && var1 <= 512 && var2 <= 512 && (long)var0 * var1 * var2 <= 2097152L) {
         return var0 * var1 * var2;
      } else {
         throw new IOException("Розмір перевищує ліміт Studio (512, 2097152 блоків)");
      }
   }

   private static StudioDocument doc(String var0, int var1, int var2, int var3) throws IOException {
      volume(var1, var2, var3);
      return new StudioDocument(var0, var1, var2, var3);
   }

   private static int dim(Map<String, Object> var0, String var1) throws IOException {
      Object var2 = var0.get(var1);
      return var2 instanceof Short ? (Short)var2 & 65535 : SafeNbt.integer(var2);
   }

   private static int[] xyz(Object var0) throws IOException {
      Map var1 = SafeNbt.compound(var0);
      return new int[]{SafeNbt.integer(var1.get("x")), SafeNbt.integer(var1.get("y")), SafeNbt.integer(var1.get("z"))};
   }

   private static int[] triplet(Object var0) throws IOException {
      List var1 = SafeNbt.list(var0);
      if (var1.size() != 3) {
         throw new IOException("Некоректні XYZ");
      } else {
         return new int[]{SafeNbt.integer(var1.get(0)), SafeNbt.integer(var1.get(1)), SafeNbt.integer(var1.get(2))};
      }
   }

   private static SchematicImport.State unknown() {
      return new SchematicImport.State(new BlockEntry(Blocks.field_150325_L, 2), true, false);
   }

   private static SchematicImport.State modern(String var0) throws IOException {
      if (var0.length() > 512) {
         throw new IOException("Завеликий ідентифікатор блоку");
      } else {
         String var1 = var0.split("\\[", 2)[0];
         if (!var1.equals("minecraft:air") && !var1.equals("air") && !var1.equals("minecraft:void_air") && !var1.equals("minecraft:cave_air")) {
            BlockEntry var2 = ModernBlockMapper.mapTo1710(var0);
            if (var2.isAir()) {
               return unknown();
            } else {
               String var3 = var1.indexOf(58) < 0 ? "minecraft:" + var1 : var1;
               return new SchematicImport.State(var2, false, !var2.registryName.equals(var3) || var0.contains("["));
            }
         } else {
            return new SchematicImport.State(BlockEntry.AIR, false, false);
         }
      }
   }

   private static SchematicImport.State paletteState(Object var0) throws IOException {
      Map var1 = SafeNbt.compound(var0);
      String var2 = SafeNbt.str(var1.get("Name"));
      Object var3 = var1.get("Properties");
      if (var3 instanceof Map) {
         StringBuilder var4 = new StringBuilder(var2).append('[');

         for (Entry var6 : SafeNbt.compound(var3).entrySet()) {
            var4.append((String)var6.getKey()).append('=').append(SafeNbt.str(var6.getValue())).append(',');
         }

         var2 = var4.append(']').toString();
      }

      return modern(var2);
   }

   private static SchematicImport.State[] palette(Object var0) throws IOException {
      List var1 = SafeNbt.list(var0);
      if (!var1.isEmpty() && var1.size() <= 65536) {
         SchematicImport.State[] var2 = new SchematicImport.State[var1.size()];

         for (int var3 = 0; var3 < var2.length; var3++) {
            var2[var3] = paletteState(var1.get(var3));
         }

         return var2;
      } else {
         throw new IOException("Некоректна палітра");
      }
   }

   private static void discard(SchematicImport.Counter var0, Map<String, Object> var1, String... var2) {
      for (String var6 : var2) {
         Object var7 = var1.get(var6);
         if (var7 instanceof List) {
            var0.discarded = var0.discarded + ((List)var7).size();
         }
      }
   }

   private static StudioDocument structure(String var0, Map<String, Object> var1, SchematicImport.Counter var2) throws IOException {
      int[] var3 = triplet(var1.get("size"));
      StudioDocument var4 = doc(var0, var3[0], var3[1], var3[2]);
      Object var5 = var1.get("palette");
      if (var5 == null) {
         List var6 = SafeNbt.list(var1.get("palettes"));
         if (var6.isEmpty()) {
            throw new IOException("Відсутня палітра");
         }

         var5 = var6.get(0);
      }

      SchematicImport.State[] var12 = palette(var5);

      for (Object var8 : SafeNbt.list(var1.get("blocks"))) {
         Map var9 = SafeNbt.compound(var8);
         int[] var10 = triplet(var9.get("pos"));
         int var11 = SafeNbt.integer(var9.get("state"));
         if (var11 < 0
            || var11 >= var12.length
            || var10[0] < 0
            || var10[0] >= var3[0]
            || var10[1] < 0
            || var10[1] >= var3[1]
            || var10[2] < 0
            || var10[2] >= var3[2]) {
            throw new IOException("Некоректна позиція/стан структури");
         }

         var12[var11].put(var4, var10[0], var10[1], var10[2], var2);
         if (var9.containsKey("nbt")) {
            var2.discarded++;
         }
      }

      discard(var2, var1, "entities");
      return var4;
   }

   public static int readVarInt(byte[] var0, int[] var1) throws IOException {
      int var2 = 0;

      for (int var3 = 0; var3 < 5; var3++) {
         if (var1[0] >= var0.length) {
            throw new IOException("Обрізаний VarInt");
         }

         int var4 = var0[var1[0]++] & 255;
         if (var3 == 4 && (var4 & 248) != 0) {
            throw new IOException("Завеликий VarInt");
         }

         var2 |= (var4 & 127) << 7 * var3;
         if ((var4 & 128) == 0) {
            return var2;
         }
      }

      throw new IOException("Некоректний VarInt");
   }

   private static StudioDocument sponge(String var0, Map<String, Object> var1, SchematicImport.Counter var2) throws IOException {
      if (var1.containsKey("Schematic")) {
         var1 = SafeNbt.compound(var1.get("Schematic"));
      }

      int var3 = dim(var1, "Width");
      int var4 = dim(var1, "Height");
      int var5 = dim(var1, "Length");
      StudioDocument var6 = doc(var0, var3, var4, var5);
      Map var7 = var1.get("Blocks") instanceof Map ? SafeNbt.compound(var1.get("Blocks")) : var1;
      Map var8 = SafeNbt.compound(var7.get("Palette"));
      if (!var8.isEmpty() && var8.size() <= 65536) {
         HashMap var9 = new HashMap();

         for (Entry var11 : var8.entrySet()) {
            int var12 = SafeNbt.integer(var11.getValue());
            if (var12 < 0 || var9.put(var12, modern((String)var11.getKey())) != null) {
               throw new IOException("Некоректний ID палітри");
            }
         }

         byte[] var15 = SafeNbt.bytes(var7.get(var7 == var1 ? "BlockData" : "Data"));
         int[] var16 = new int[]{0};
         int var17 = volume(var3, var4, var5);

         for (int var13 = 0; var13 < var17; var13++) {
            SchematicImport.State var14 = (SchematicImport.State)var9.get(readVarInt(var15, var16));
            if (var14 == null) {
               throw new IOException("Невідомий ID палітри");
            }

            var14.put(var6, var13 % var3, var13 / (var3 * var5), var13 / var3 % var5, var2);
         }

         if (var16[0] != var15.length) {
            throw new IOException("Зайві дані Sponge");
         } else {
            discard(var2, var1, "Entities", "TileEntities", "BlockEntities");
            if (var7 != var1) {
               discard(var2, var7, "BlockEntities");
            }

            return var6;
         }
      } else {
         throw new IOException("Некоректна палітра");
      }
   }

   private static Block lookup(String var0) {
      Block var1 = (Block)GameData.getBlockRegistry().func_82594_a(var0);
      if (var1 == null || var1 == Blocks.field_150350_a) {
         var1 = Block.func_149684_b(var0);
      }

      return var1;
   }

   private static StudioDocument legacy(String var0, Map<String, Object> var1, SchematicImport.Counter var2) throws IOException {
      int var3 = dim(var1, "Width");
      int var4 = dim(var1, "Height");
      int var5 = dim(var1, "Length");
      int var6 = volume(var3, var4, var5);
      byte[] var7 = SafeNbt.bytes(var1.get("Blocks"));
      byte[] var8 = SafeNbt.bytes(var1.get("Data"));
      byte[] var9 = var1.containsKey("AddBlocks") ? SafeNbt.bytes(var1.get("AddBlocks")) : null;
      if (var7.length == var6 && var8.length == var6 && (var9 == null || var9.length == (var6 + 1) / 2)) {
         HashMap var10 = new HashMap();
         Object var11 = var1.get("SchematicaMapping");
         if (var11 instanceof Map) {
            for (Entry var13 : SafeNbt.compound(var11).entrySet()) {
               var10.put(SafeNbt.integer(var13.getValue()) & 65535, (String)var13.getKey());
            }
         }

         StudioDocument var20 = doc(var0, var3, var4, var5);
         HashMap var21 = new HashMap();

         for (int var14 = 0; var14 < var6; var14++) {
            int var15 = var7[var14] & 255;
            if (var9 != null) {
               var15 |= ((var9[var14 / 2] & 255) >> 4 * (var14 % 2) & 15) << 8;
            }

            int var16 = var8[var14] & 15;
            int var17 = var15 << 4 | var16;
            SchematicImport.State var18 = (SchematicImport.State)var21.get(var17);
            if (var18 == null) {
               Block var19 = var10.containsKey(var15)
                  ? lookup((String)var10.get(var15))
                  : (var10.isEmpty() ? Block.func_149729_e(var15) : (var15 == 0 ? Blocks.field_150350_a : null));
               var18 = var19 != null && (var19 != Blocks.field_150350_a || var15 == 0)
                  ? new SchematicImport.State(new BlockEntry(var19, var16), false, false)
                  : unknown();
               var21.put(var17, var18);
            }

            var18.put(var20, var14 % var3, var14 / (var3 * var5), var14 / var3 % var5, var2);
         }

         discard(var2, var1, "Entities", "TileEntities");
         return var20;
      } else {
         throw new IOException("Некоректна довжина .schematic");
      }
   }

   public static int packed(long[] var0, int var1, int var2) throws IOException {
      long var3 = (long)var1 * var2;
      int var5 = (int)(var3 >>> 6);
      int var6 = (int)(var3 & 63L);
      if (var5 < var0.length && (var6 + var1 <= 64 || var5 + 1 < var0.length)) {
         long var7 = var0[var5] >>> var6;
         if (var6 + var1 > 64) {
            var7 |= var0[var5 + 1] << 64 - var6;
         }

         return (int)(var7 & (1L << var1) - 1L);
      } else {
         throw new IOException("Обрізаний BlockStates");
      }
   }

   private static StudioDocument litematic(String var0, Map<String, Object> var1, SchematicImport.Counter var2) throws IOException {
      Map var3 = SafeNbt.compound(var1.get("Regions"));
      if (!var3.isEmpty() && var3.size() <= 256) {
         long[] var4 = new long[]{Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE};
         long[] var5 = new long[]{Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE};
         long var6 = 0L;

         for (Object var9 : var3.values()) {
            Map var10 = SafeNbt.compound(var9);
            int[] var11 = xyz(var10.get("Position"));
            int[] var12 = xyz(var10.get("Size"));
            int[] var13 = new int[3];

            for (int var14 = 0; var14 < 3; var14++) {
               if (var12[var14] == Integer.MIN_VALUE || var12[var14] == 0) {
                  throw new IOException("Некоректний регіон");
               }

               var13[var14] = Math.abs(var12[var14]);
               long var15 = (long)var11[var14] + var12[var14] - (var12[var14] > 0 ? 1 : -1);
               var4[var14] = Math.min(var4[var14], Math.min((long)var11[var14], var15));
               var5[var14] = Math.max(var5[var14], Math.max((long)var11[var14], var15));
            }

            var6 += volume(var13[0], var13[1], var13[2]);
            if (var6 > 2097152L) {
               throw new IOException("Сумарний обсяг регіонів завеликий");
            }
         }

         int[] var23 = new int[3];

         for (int var24 = 0; var24 < 3; var24++) {
            long var26 = var5[var24] - var4[var24] + 1L;
            if (var26 > 512L) {
               throw new IOException("Завеликий регіон");
            }

            var23[var24] = (int)var26;
         }

         StudioDocument var25 = doc(var0, var23[0], var23[1], var23[2]);

         for (Object var28 : var3.values()) {
            Map var29 = SafeNbt.compound(var28);
            int[] var30 = xyz(var29.get("Position"));
            int[] var31 = xyz(var29.get("Size"));
            int[] var32 = new int[3];
            int[] var16 = new int[3];

            for (int var17 = 0; var17 < 3; var17++) {
               var32[var17] = Math.abs(var31[var17]);
               var16[var17] = (int)(Math.min((long)var30[var17], (long)var30[var17] + var31[var17] - (var31[var17] > 0 ? 1 : -1)) - var4[var17]);
            }

            SchematicImport.State[] var33 = palette(var29.get("BlockStatePalette"));
            int var18 = Math.max(2, 32 - Integer.numberOfLeadingZeros(var33.length - 1));
            long[] var19 = SafeNbt.longs(var29.get("BlockStates"));
            int var20 = volume(var32[0], var32[1], var32[2]);
            if (var19.length != ((long)var20 * var18 + 63L) / 64L) {
               throw new IOException("Некоректний BlockStates");
            }

            for (int var21 = 0; var21 < var20; var21++) {
               int var22 = packed(var19, var18, var21);
               if (var22 >= var33.length) {
                  throw new IOException("Некоректний стан Litematic");
               }

               var33[var22].put(var25, var16[0] + var21 % var32[0], var16[1] + var21 / (var32[0] * var32[2]), var16[2] + var21 / var32[0] % var32[2], var2);
            }

            discard(var2, var29, "Entities", "TileEntities", "PendingBlockTicks", "PendingFluidTicks");
         }

         return var25;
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

      Result(StudioDocument var1, String var2, SchematicImport.Counter var3) {
         this.document = var1;
         this.format = var2;
         this.substitutions = var3.approx;
         this.missing = var3.missing;
         this.discardedData = var3.discarded;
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

      State(BlockEntry var1, boolean var2, boolean var3) {
         this.b = var1;
         this.unknown = var2;
         this.approx = var3;
      }

      void put(StudioDocument var1, int var2, int var3, int var4, SchematicImport.Counter var5) {
         if (this.unknown) {
            var5.missing++;
         } else if (this.approx) {
            var5.approx++;
         }

         var1.setBlockRaw(var2, var3, var4, this.b);
      }
   }
}
