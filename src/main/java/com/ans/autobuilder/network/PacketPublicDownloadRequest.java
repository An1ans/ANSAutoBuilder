package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class PacketPublicDownloadRequest implements IMessage {
   public String id;
   public boolean previewOnly;

   public PacketPublicDownloadRequest() {
   }

   public PacketPublicDownloadRequest(String var1) {
      this(var1, false);
   }

   public PacketPublicDownloadRequest(String var1, boolean var2) {
      this.id = var1;
      this.previewOnly = var2;
   }

   public void fromBytes(ByteBuf var1) {
      this.id = ByteBufUtils.readUTF8String(var1);
      this.previewOnly = var1.isReadable() && var1.readBoolean();
   }

   public void toBytes(ByteBuf var1) {
      ByteBufUtils.writeUTF8String(var1, this.id != null ? this.id : "");
      var1.writeBoolean(this.previewOnly);
   }

   public static class Handler implements IMessageHandler<PacketPublicDownloadRequest, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_DL_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicDownloadRequest var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         EntityPlayerMP player = var2.getServerHandler().field_147369_b;
         ServerAutoBuilder.submit(player, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketPublicDownloadRequest var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null || var1 == null || var1.id == null || var1.id.trim().isEmpty() || var1.id.length() > 128) {
            return null;
         }
         if (!var1.previewOnly) {
            long now = System.currentTimeMillis();
            if (LAST_DL_MS.size() > 512) {
               LAST_DL_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
            }
            Long prev = LAST_DL_MS.put(var3.func_110124_au(), now);
            if (prev != null && now - prev < 500L) {
               return null;
            }
         }
         if (PublicSchematicManager.allowDownload(var3, var1.previewOnly)) {
            PublicSchematicManager.PublicEntry var4 = PublicSchematicManager.findById(var3, var1.id);
            byte[] var5 = var4 != null ? PublicSchematicManager.readFileBytes(var3, var4.id) : null;
            if (var4 != null && var5 != null) {
               int var6 = 0;
               int var7 = var5.length;
               if (var7 == 0) {
                  PacketHandler.INSTANCE
                     .sendTo(new PacketPublicDownloadChunk(var4.name, var4.authorName, var1.previewOnly ? var4.id : "", true, true, new byte[0]), var3);
                  return null;
               } else {
                  while (var6 < var7) {
                     int var8 = Math.min(var7, var6 + 16384);
                     byte[] var9 = Arrays.copyOfRange(var5, var6, var8);
                     boolean var10 = var6 == 0;
                     boolean var11 = var8 >= var7;
                     PacketHandler.INSTANCE
                        .sendTo(new PacketPublicDownloadChunk(var4.name, var4.authorName, var1.previewOnly ? var4.id : "", var10, var11, var9), var3);
                     var6 = var8;
                  }

                  return null;
               }
            } else {
               if (!var1.previewOnly) {
                  var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Схема недоступна або пошкоджена."));
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }
}
