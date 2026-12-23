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

public class PacketPublicUploadChunk implements IMessage {
   public String fileName;
   public String category;
   public boolean isFirst;
   public boolean isLast;
   public byte[] data;
   public int visibility;
   public String members = "";
   public String baseId = "";

   public PacketPublicUploadChunk() {
   }

   public PacketPublicUploadChunk(String var1, String var2, boolean var3, boolean var4, byte[] var5) {
      this(var1, var2, var3, var4, var5, 0, "");
   }

   public PacketPublicUploadChunk(String var1, String var2, boolean var3, boolean var4, byte[] var5, int var6, String var7) {
      this(var1, var2, var3, var4, var5, var6, var7, "");
   }

   public PacketPublicUploadChunk(String var1, String var2, boolean var3, boolean var4, byte[] var5, int var6, String var7, String var8) {
      this.baseId = var8;
      this.visibility = var6;
      this.members = var7;
      this.fileName = var1;
      this.category = var2;
      this.isFirst = var3;
      this.isLast = var4;
      this.data = var5;
   }

   public void fromBytes(ByteBuf var1) {
      this.fileName = ByteBufUtils.readUTF8String(var1);
      this.category = ByteBufUtils.readUTF8String(var1);
      this.isFirst = var1.readBoolean();
      this.isLast = var1.readBoolean();
      int var2 = var1.readInt();
      if (var2 >= 0 && var2 <= var1.readableBytes() && var2 <= 16384) {
         this.data = new byte[var2];
         if (var2 > 0) {
            var1.readBytes(this.data);
         }

         if (var1.isReadable()) {
            this.visibility = var1.readInt();
            this.members = ByteBufUtils.readUTF8String(var1);
         }

         if (var1.isReadable()) {
            this.baseId = ByteBufUtils.readUTF8String(var1);
         }

         if (this.fileName.length() > 100 || this.category.length() > 64 || this.members.length() > 700 || this.baseId.length() > 32) {
            throw new IllegalArgumentException("Invalid upload metadata");
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk length");
      }
   }

   public void toBytes(ByteBuf var1) {
      ByteBufUtils.writeUTF8String(var1, this.fileName != null ? this.fileName : "");
      ByteBufUtils.writeUTF8String(var1, this.category != null ? this.category : "Інші");
      var1.writeBoolean(this.isFirst);
      var1.writeBoolean(this.isLast);
      var1.writeInt(this.data != null ? this.data.length : 0);
      if (this.data != null && this.data.length > 0) {
         var1.writeBytes(this.data);
      }

      var1.writeInt(this.visibility);
      ByteBufUtils.writeUTF8String(var1, this.members == null ? "" : this.members);
      ByteBufUtils.writeUTF8String(var1, this.baseId == null ? "" : this.baseId);
   }

   public static class Handler implements IMessageHandler<PacketPublicUploadChunk, IMessage> {
      public IMessage onMessage(PacketPublicUploadChunk var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null || var1 == null) {
            return null;
         }
         ServerAutoBuilder.submit(var2.getServerHandler().field_147369_b, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketPublicUploadChunk var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var1 == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null) {
            return null;
         } else {
            String var4 = PublicSchematicManager.receiveUploadChunk(
               var3, var1.fileName, var1.category, var1.isFirst, var1.isLast, var1.data, var1.visibility, var1.members, var1.baseId
            );
            if (var4 != null) {
               if (var1.isFirst || var1.isLast) {
                  var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f " + var4));
               }
            } else if (var1.isLast) {
               var3.func_145747_a(new ChatComponentText("§a[ANS AutoBuilder]§f Версію збережено у спільній бібліотеці."));
               PacketHandler.INSTANCE
                  .sendTo(new PacketPublicListResponse(PublicSchematicManager.isAdmin(var3), PublicSchematicManager.listEntries(var3)), var3);
            }

            return null;
         }
      }
   }
}
