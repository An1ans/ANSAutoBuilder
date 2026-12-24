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
   public int seq;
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
      boolean flag, long value, boolean flag2, boolean flag3, int value2, int value3, int value4, String text, boolean flag4, List<ServerAutoBuilder.BuildBlock> list
   ) {
      this(flag, value, flag2, flag3, value2, value3, value4, text, flag4, 0, false, list);
   }

   public PacketStartAutoBuild(
      boolean hasMeKey,
      long meSecurityKey,
      boolean isFirst,
      boolean isLast,
      int buildOrder,
      int priorityBlockId,
      int priorityMeta,
      String text,
      boolean enqueue,
      int scheduleMode,
      boolean allowOffline,
      List<ServerAutoBuilder.BuildBlock> blocks
   ) {
      this.hasMeKey = hasMeKey;
      this.meSecurityKey = meSecurityKey;
      this.isFirst = isFirst;
      this.isLast = isLast;
      this.buildOrder = buildOrder;
      this.priorityBlockId = priorityBlockId;
      this.priorityMeta = priorityMeta;
      this.projectName = text != null ? text : "";
      this.enqueue = enqueue;
      this.scheduleMode = scheduleMode;
      this.allowOffline = allowOffline;
      this.blocks = blocks;
   }

   public void fromBytes(ByteBuf buf) {
      this.hasMeKey = buf.readBoolean();
      this.meSecurityKey = buf.readLong();
      this.isFirst = buf.readBoolean();
      this.isLast = buf.readBoolean();
      this.seq = buf.readInt();
      this.buildOrder = buf.readInt();
      this.priorityBlockId = buf.readInt();
      this.priorityMeta = buf.readInt();
      this.projectName = ByteBufUtils.readUTF8String(buf);
      if (this.projectName.length() > 128) {
         throw new IllegalArgumentException("Invalid project name");
      } else {
         this.enqueue = buf.readBoolean();
         this.scheduleMode = buf.readByte();
         this.allowOffline = buf.readBoolean();
         if (buildOrder < 0 || buildOrder >= BuildOrder.values().length || scheduleMode < 0 || scheduleMode > 2 ||
             projectName.matches("(?s).*\\p{Cntrl}.*")) throw new IllegalArgumentException("Invalid build options");
         int value = buf.readInt();
         if (value >= 1 && value <= 4096) {
            int[] ints = new int[value];

            for (int i = 0; i < value; i++) {
               int value2 = buf.readInt();
               String uTF8String = ByteBufUtils.readUTF8String(buf);
               if (uTF8String == null || uTF8String.isEmpty()) {
                  throw new IllegalArgumentException("Missing block registry name");
               }
               Block block = null;
               Object value3 = Block.blockRegistry.getObject(uTF8String);
               if (value3 instanceof Block) {
                  block = (Block)value3;
               }

               ints[i] = block != null ? Block.getIdFromBlock(block) : 0;
            }

            int value2 = buf.readInt();
            if (value2 >= 1 && value2 <= 4096 && value2 <= buf.readableBytes() / 16) {
               int index = 0;
               this.blocks = new ArrayList<>(value2);

               for (int i = 0; i < value2; i++) {
                  int value3 = buf.readInt();
                  int value4 = buf.readInt();
                  int value5 = buf.readInt();
                  if (value3 < -30000000 || value3 >= 30000000 || value5 < -30000000 || value5 >= 30000000 || value4 < 0 || value4 > 255)
                     throw new IllegalArgumentException("Invalid build coordinates");
                  int unsignedShort = buf.readUnsignedShort();
                  short unsignedByte = buf.readUnsignedByte();
                  if (unsignedShort >= ints.length) {
                     throw new IllegalArgumentException("Invalid palette reference");
                  }

                  int value6 = ints[unsignedShort];
                  NBTTagCompound tag = null;
                  if (buf.readBoolean()) {
                     if (++index > 120) {
                        throw new IllegalArgumentException("Too many tile entities");
                     }

                     short value7 = buf.readShort();
                     if (value7 <= 0 || value7 > 16384 || value7 > buf.readableBytes()) {
                        throw new IllegalArgumentException("Invalid compressed tile length");
                     }

                     byte[] bytes = new byte[value7];
                     buf.readBytes(bytes);

                     try {
                        tag = CompressedStreamTools.func_152457_a(bytes, new NBTSizeTracker(32768L));
                     } catch (Exception ex) {
                        throw new IllegalArgumentException("Invalid tile NBT", ex);
                     }
                  }

                  this.blocks.add(new ServerAutoBuilder.BuildBlock(value3, value4, value5, value6, unsignedByte, tag));
               }

               if (buf.isReadable()) {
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

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.hasMeKey);
      buf.writeLong(this.meSecurityKey);
      buf.writeBoolean(this.isFirst);
      buf.writeBoolean(this.isLast);
      buf.writeInt(this.seq);
      buf.writeInt(this.buildOrder);
      buf.writeInt(this.priorityBlockId);
      buf.writeInt(this.priorityMeta);
      ByteBufUtils.writeUTF8String(buf, this.projectName != null ? this.projectName : "");
      buf.writeBoolean(this.enqueue);
      buf.writeByte(this.scheduleMode & 0xFF);
      buf.writeBoolean(this.allowOffline);
      ArrayList list = new ArrayList();
      HashMap map = new HashMap();

      for (int i = 0; i < this.blocks.size(); i++) {
         int value = this.blocks.get(i).blockId;
         if (!map.containsKey(value)) {
            map.put(value, list.size());
            list.add(value);
         }
      }

      buf.writeInt(list.size());

      for (int i = 0; i < list.size(); i++) {
         int value = (Integer)list.get(i);
         buf.writeInt(value);
         Block block = Block.getBlockById(value);
         String nameForObject = block != null ? Block.blockRegistry.getNameForObject(block) : "";
         ByteBufUtils.writeUTF8String(buf, nameForObject != null ? nameForObject : "");
      }

      buf.writeInt(this.blocks.size());

      for (int i = 0; i < this.blocks.size(); i++) {
         ServerAutoBuilder.BuildBlock buildBlock = this.blocks.get(i);
         buf.writeInt(buildBlock.x);
         buf.writeInt(buildBlock.y);
         buf.writeInt(buildBlock.z);
         Integer value = (Integer)map.get(buildBlock.blockId);
         buf.writeShort(value != null ? value : 0);
         buf.writeByte(buildBlock.meta & 0xFF);
         boolean flag = buildBlock.tileNbt != null;
         buf.writeBoolean(flag);
         if (flag) {
            ByteBufUtils.writeTag(buf, buildBlock.tileNbt);
         }
      }
   }

   public static class Handler implements IMessageHandler<PacketStartAutoBuild, IMessage> {
      private static final long START_COOLDOWN_MS = 500L;
      private static final ConcurrentHashMap<UUID, Long> LAST_START_MS = new ConcurrentHashMap<>();

      private static boolean allowStart(UUID playerId) {
         long now = System.currentTimeMillis();
         if (LAST_START_MS.size() > 512) {
            LAST_START_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
         }

         Long prev = LAST_START_MS.put(playerId, now);
         return prev == null || now - prev >= START_COOLDOWN_MS;
      }

      public IMessage onMessage(PacketStartAutoBuild packetStartAutoBuild, MessageContext messageContext) {
         if (packetStartAutoBuild == null || messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (packetStartAutoBuild.isFirst && !allowStart(player.getUniqueID())) {
            return null;
         }
         ServerAutoBuilder.submit(player, () -> this.process(packetStartAutoBuild, messageContext));
         return null;
      }

      private IMessage process(PacketStartAutoBuild packetStartAutoBuild, MessageContext messageContext) {
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         ServerAutoBuilder.receiveChunk(
            player,
            packetStartAutoBuild.hasMeKey,
            packetStartAutoBuild.meSecurityKey,
            packetStartAutoBuild.isFirst,
            packetStartAutoBuild.isLast,
            BuildOrder.fromOrdinal(packetStartAutoBuild.buildOrder),
            packetStartAutoBuild.priorityBlockId,
            packetStartAutoBuild.priorityMeta,
            packetStartAutoBuild.projectName,
            packetStartAutoBuild.enqueue,
            packetStartAutoBuild.scheduleMode,
            packetStartAutoBuild.allowOffline,
            packetStartAutoBuild.blocks,
            packetStartAutoBuild.seq
         );
         return null;
      }
   }
}

