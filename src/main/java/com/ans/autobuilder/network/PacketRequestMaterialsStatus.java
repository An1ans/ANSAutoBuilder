package com.ans.autobuilder.network;

import com.ans.autobuilder.builder.ServerAutoBuilder;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;

public class PacketRequestMaterialsStatus implements IMessage {
   public boolean hasMeKey;
   public long meSecurityKey;
   public List<String> keys;

   public PacketRequestMaterialsStatus() {
      this.keys = new ArrayList<>();
   }

   public PacketRequestMaterialsStatus(boolean var1, long var2, List<String> var4) {
      this.hasMeKey = var1;
      this.meSecurityKey = var2;
      this.keys = (List<String>)(var4 != null ? var4 : new ArrayList<>());
   }

   public void fromBytes(ByteBuf var1) {
      this.hasMeKey = var1.readBoolean();
      this.meSecurityKey = var1.readLong();
      int var2 = Math.max(0, Math.min(var1.readInt(), 1024));
      this.keys = new ArrayList<>(var2);

      for (int var3 = 0; var3 < var2; var3++) {
         String k = ByteBufUtils.readUTF8String(var1);
         if (k != null && k.length() <= 256) {
            this.keys.add(k);
         }
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeBoolean(this.hasMeKey);
      var1.writeLong(this.meSecurityKey);
      int var2 = Math.min(this.keys.size(), 1024);
      var1.writeInt(var2);

      for (int var3 = 0; var3 < var2; var3++) {
         ByteBufUtils.writeUTF8String(var1, this.keys.get(var3));
      }
   }

   public static class Handler implements IMessageHandler<PacketRequestMaterialsStatus, IMessage> {
      public IMessage onMessage(PacketRequestMaterialsStatus var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null || var1 == null) {
            return null;
         }
         ServerAutoBuilder.submit(var2.getServerHandler().field_147369_b, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketRequestMaterialsStatus var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var1 == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null) {
            return null;
         }
         ServerAutoBuilder.handleMaterialsStatusRequest(var3, var1.hasMeKey, var1.meSecurityKey, var1.keys);
         return null;
      }
   }
}
