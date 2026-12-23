package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.BuildOrder;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

public class PacketStartAutoBuild implements IMessage {
   public boolean hasMeKey;
   public long meSecurityKey;
   public boolean isFirst;
   public boolean isLast;
   public int buildOrder;
   public int priorityBlockId;
   public int priorityMeta;
   public String projectName;
   public boolean enqueue;
   public int scheduleMode;
   public boolean allowOffline;
   public List<ServerAutoBuilder.BuildBlock> blocks;

   public PacketStartAutoBuild() {
      this.blocks = new ArrayList<>(0);
      this.projectName = "";
   }

   public PacketStartAutoBuild(
      boolean var1, long var2, boolean var4, boolean var5, int var6, int var7, int var8, String var9, boolean var10, List<ServerAutoBuilder.BuildBlock> var11
   ) {
      this(var1, var2, var4, var5, var6, var7, var8, var9, var10, 0, false, var11);
   }

   public PacketStartAutoBuild(
      boolean var1,
      long var2,
      boolean var4,
      boolean var5,
      int var6,
      int var7,
      int var8,
      String var9,
      boolean var10,
      int var11,
      boolean var12,
      List<ServerAutoBuilder.BuildBlock> var13
   ) {
      this.hasMeKey = var1;
      this.meSecurityKey = var2;
      this.isFirst = var4;
      this.isLast = var5;
      this.buildOrder = var6;
      this.priorityBlockId = var7;
      this.priorityMeta = var8;
      this.projectName = var9 != null ? var9 : "";
      this.enqueue = var10;
      this.scheduleMode = var11;
      this.allowOffline = var12;
      this.blocks = var13;
   }

   public void fromBytes(ByteBuf var1) {
      this.hasMeKey = var1.readBoolean();
      this.meSecurityKey = var1.readLong();
      this.isFirst = var1.readBoolean();
      this.isLast = var1.readBoolean();
      this.buildOrder = var1.readInt();
      this.priorityBlockId = var1.readInt();
      this.priorityMeta = var1.readInt();
      this.projectName = ByteBufUtils.readUTF8String(var1);
      if (this.projectName.length() > 128) {
         throw new IllegalArgumentException("Invalid project name");
      } else {
         this.enqueue = var1.readBoolean();
         this.scheduleMode = var1.readByte();
         this.allowOffline = var1.readBoolean();
         if (buildOrder < 0 || buildOrder >= BuildOrder.values().length || scheduleMode < 0 || scheduleMode > 2 ||
             projectName.matches("(?s).*\\p{Cntrl}.*")) throw new IllegalArgumentException("Invalid build options");
         int var2 = var1.readInt();
         if (var2 >= 1 && var2 <= 4096) {
            int[] var3 = new int[var2];

            for (int var4 = 0; var4 < var2; var4++) {
               int var5 = var1.readInt();
               String var6 = ByteBufUtils.readUTF8String(var1);
               if (var6 == null || var6.isEmpty()) {
                  throw new IllegalArgumentException("Missing block registry name");
               }
               Block var7 = null;
               Object var8 = Block.field_149771_c.func_82594_a(var6);
               if (var8 instanceof Block) {
                  var7 = (Block)var8;
               }

               var3[var4] = var7 != null ? Block.func_149682_b(var7) : 0;
            }

            int var18 = var1.readInt();
            if (var18 >= 1 && var18 <= 4096 && var18 <= var1.readableBytes() / 16) {
               int var19 = 0;
               this.blocks = new ArrayList<>(var18);

               for (int var20 = 0; var20 < var18; var20++) {
                  int var21 = var1.readInt();
                  int var22 = var1.readInt();
                  int var9 = var1.readInt();
                  if (var21 < -30000000 || var21 >= 30000000 || var9 < -30000000 || var9 >= 30000000 || var22 < 0 || var22 > 255)
                     throw new IllegalArgumentException("Invalid build coordinates");
                  int var10 = var1.readUnsignedShort();
                  short var11 = var1.readUnsignedByte();
                  if (var10 >= var3.length) {
                     throw new IllegalArgumentException("Invalid palette reference");
                  }

                  int var12 = var3[var10];
                  NBTTagCompound var13 = null;
                  if (var1.readBoolean()) {
                     if (++var19 > 120) {
                        throw new IllegalArgumentException("Too many tile entities");
                     }

                     short var14 = var1.readShort();
                     if (var14 <= 0 || var14 > 16384 || var14 > var1.readableBytes()) {
                        throw new IllegalArgumentException("Invalid compressed tile length");
                     }

                     byte[] var15 = new byte[var14];
                     var1.readBytes(var15);

                     try {
                        var13 = CompressedStreamTools.func_152457_a(var15, new NBTSizeTracker(32768L));
                     } catch (Exception var17) {
                        throw new IllegalArgumentException("Invalid tile NBT", var17);
                     }
                  }

                  this.blocks.add(new ServerAutoBuilder.BuildBlock(var21, var22, var9, var12, var11, var13));
               }

               if (var1.isReadable()) {
                  throw new IllegalArgumentException("Unexpected trailing build payload");
               }
            } else {
               throw new IllegalArgumentException("Invalid build block count");
            }
         } else {
            throw new IllegalArgumentException("Invalid palette size");
         }
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeBoolean(this.hasMeKey);
      var1.writeLong(this.meSecurityKey);
      var1.writeBoolean(this.isFirst);
      var1.writeBoolean(this.isLast);
      var1.writeInt(this.buildOrder);
      var1.writeInt(this.priorityBlockId);
      var1.writeInt(this.priorityMeta);
      ByteBufUtils.writeUTF8String(var1, this.projectName != null ? this.projectName : "");
      var1.writeBoolean(this.enqueue);
      var1.writeByte(this.scheduleMode & 0xFF);
      var1.writeBoolean(this.allowOffline);
      ArrayList var2 = new ArrayList();
      HashMap var3 = new HashMap();

      for (int var4 = 0; var4 < this.blocks.size(); var4++) {
         int var5 = this.blocks.get(var4).blockId;
         if (!var3.containsKey(var5)) {
            var3.put(var5, var2.size());
            var2.add(var5);
         }
      }

      var1.writeInt(var2.size());

      for (int var8 = 0; var8 < var2.size(); var8++) {
         int var10 = (Integer)var2.get(var8);
         var1.writeInt(var10);
         Block var6 = Block.func_149729_e(var10);
         String var7 = var6 != null ? Block.field_149771_c.func_148750_c(var6) : "";
         ByteBufUtils.writeUTF8String(var1, var7 != null ? var7 : "");
      }

      var1.writeInt(this.blocks.size());

      for (int var9 = 0; var9 < this.blocks.size(); var9++) {
         ServerAutoBuilder.BuildBlock var11 = this.blocks.get(var9);
         var1.writeInt(var11.x);
         var1.writeInt(var11.y);
         var1.writeInt(var11.z);
         Integer var12 = (Integer)var3.get(var11.blockId);
         var1.writeShort(var12 != null ? var12 : 0);
         var1.writeByte(var11.meta & 0xFF);
         boolean var13 = var11.tileNbt != null;
         var1.writeBoolean(var13);
         if (var13) {
            ByteBufUtils.writeTag(var1, var11.tileNbt);
         }
      }
   }

   public static class Handler implements IMessageHandler<PacketStartAutoBuild, IMessage> {
      private static final long START_COOLDOWN_MS = 500L;
      private static final int MAX_CHUNKS_PER_SECOND = 40;
      private static final ConcurrentHashMap<UUID, Long> LAST_START_MS = new ConcurrentHashMap<>();
      private static final ConcurrentHashMap<UUID, long[]> PACKET_WINDOWS = new ConcurrentHashMap<>();

      private static boolean allowPacket(UUID playerId, boolean isFirst) {
         long now = System.currentTimeMillis();
         if (PACKET_WINDOWS.size() > 512) {
            PACKET_WINDOWS.entrySet().removeIf(e -> now - e.getValue()[0] > 60000L);
         }
         if (LAST_START_MS.size() > 512) {
            LAST_START_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
         }
         long[] win = PACKET_WINDOWS.compute(playerId, (k, v) -> {
            if (v == null || now - v[0] >= 1000L) {
               return new long[]{now, 1L};
            }
            v[1]++;
            return v;
         });
         if (win[1] > MAX_CHUNKS_PER_SECOND) {
            return false;
         }
         if (isFirst) {
            Long prev = LAST_START_MS.get(playerId);
            if (prev != null && now - prev < START_COOLDOWN_MS) {
               return false;
            }
            LAST_START_MS.put(playerId, now);
         }
         return true;
      }

      public IMessage onMessage(PacketStartAutoBuild var1, MessageContext var2) {
         if (var1 == null || var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         EntityPlayerMP player = var2.getServerHandler().field_147369_b;
         if (!allowPacket(player.func_110124_au(), var1.isFirst)) {
            return null;
         }
         ServerAutoBuilder.submit(player, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketStartAutoBuild var1, MessageContext var2) {
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         ServerAutoBuilder.receiveChunk(
            var3,
            var1.hasMeKey,
            var1.meSecurityKey,
            var1.isFirst,
            var1.isLast,
            BuildOrder.fromOrdinal(var1.buildOrder),
            var1.priorityBlockId,
            var1.priorityMeta,
            var1.projectName,
            var1.enqueue,
            var1.scheduleMode,
            var1.allowOffline,
            var1.blocks
         );
         return null;
      }
   }
}

