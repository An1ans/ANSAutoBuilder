package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public class PacketPublicDelete implements IMessage {
   public String id;

   public PacketPublicDelete() {
   }

   public PacketPublicDelete(String var1) {
      this.id = var1;
   }

   public void fromBytes(ByteBuf var1) {
      this.id = ByteBufUtils.readUTF8String(var1);
   }

   public void toBytes(ByteBuf var1) {
      ByteBufUtils.writeUTF8String(var1, this.id != null ? this.id : "");
   }

   public static class Handler implements IMessageHandler<PacketPublicDelete, IMessage> {
      private static final java.util.Map<java.util.UUID, Long> LAST_DELETE_MS = new java.util.concurrent.ConcurrentHashMap<>();

      public IMessage onMessage(PacketPublicDelete var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         EntityPlayerMP player = var2.getServerHandler().field_147369_b;
         ServerAutoBuilder.submit(player, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketPublicDelete var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null || var1 == null || var1.id == null || var1.id.trim().isEmpty() || var1.id.length() > 128) {
            return null;
         }
         long now = System.currentTimeMillis();
         if (LAST_DELETE_MS.size() > 512) {
            LAST_DELETE_MS.entrySet().removeIf(e -> now - e.getValue() > 60000L);
         }
         Long prev = LAST_DELETE_MS.put(var3.func_110124_au(), now);
         if (prev != null && now - prev < 500L) {
            return null;
         } else {
            boolean var4 = PublicSchematicManager.deleteEntry(var3, var1.id);
            if (var4) {
               var3.func_145747_a(new ChatComponentText("§e[ANS AutoBuilder]§f Схему видалено з публічного списку."));
            } else {
               var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Немає прав або це остання версія з історією (спочатку видаліть старі)."));
            }

            PacketHandler.INSTANCE.sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(var3), PublicSchematicManager.listEntries(var3)), var3);
            return null;
         }
      }
   }
}
