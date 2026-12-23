package com.ans.autobuilder.network;

import com.ans.autobuilder.server.PublicSchematicManager;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PacketPublicListResponse implements IMessage {
   public boolean isAdmin;
   public List<ClientPublicCache.PublicItem> items = new ArrayList<>();

   public PacketPublicListResponse() {
   }

   public PacketPublicListResponse(boolean var1, List<PublicSchematicManager.PublicEntry> var2) {
      this.isAdmin = var1;

      for (PublicSchematicManager.PublicEntry var4 : var2) {
         ClientPublicCache.PublicItem var5 = new ClientPublicCache.PublicItem(
            var4.id, var4.name, var4.category, var4.authorName, var4.authorUuid, var4.publishedAt
         );
         var5.revision = var4.revision;
         var5.visibility = var4.visibility;
         var5.sizeBytes = var4.sizeBytes;
         var5.members = var4.members;
         var5.comments = var4.comments;
         var5.projectId = var4.projectId;
         var5.previousId = var4.previousId;
         var5.updatedBy = var4.updatedBy;
         var5.editors = var4.editors;
         var5.head = var4.head;
         var5.canEdit = var4.canEdit;
         this.items.add(var5);
      }
   }

   public void fromBytes(ByteBuf var1) {
      this.isAdmin = var1.readBoolean();
      int var2 = var1.readInt();
      if (var2 >= 0 && var2 <= 8192) {
         this.items = new ArrayList<>(var2);

         for (int var3 = 0; var3 < var2; var3++) {
            String var4 = ByteBufUtils.readUTF8String(var1);
            String var5 = ByteBufUtils.readUTF8String(var1);
            String var6 = ByteBufUtils.readUTF8String(var1);
            String var7 = ByteBufUtils.readUTF8String(var1);
            String var8 = ByteBufUtils.readUTF8String(var1);
            long var9 = var1.readLong();
            this.items.add(new ClientPublicCache.PublicItem(var4, var5, var6, var7, var8, var9));
         }

         if (var1.isReadable()) {
            if (var1.readInt() != 1095652149) {
               throw new IllegalArgumentException("Unknown library extension");
            }

            for (ClientPublicCache.PublicItem var13 : this.items) {
               var13.revision = var1.readInt();
               var13.visibility = var1.readUnsignedByte();
               var13.sizeBytes = var1.readInt();
               short var15 = var1.readUnsignedByte();
               if (var15 > 16) {
                  throw new IllegalArgumentException("Invalid member count");
               }

               var13.members = new String[var15];

               for (int var18 = 0; var18 < var15; var18++) {
                  var13.members[var18] = ByteBufUtils.readUTF8String(var1);
               }

               var15 = var1.readUnsignedByte();
               if (var15 > 8) {
                  throw new IllegalArgumentException("Invalid comment count");
               }

               var13.comments = new ArrayList<>(var15);

               for (int var19 = 0; var19 < var15; var19++) {
                  var13.comments.add(new PublicSchematicManager.Comment(ByteBufUtils.readUTF8String(var1), ByteBufUtils.readUTF8String(var1), var1.readLong()));
               }
            }
         }

         if (var1.isReadable()) {
            if (var1.readInt() != 1095652150) {
               throw new IllegalArgumentException("Unknown collaborative extension");
            }

            for (ClientPublicCache.PublicItem var14 : this.items) {
               var14.projectId = ByteBufUtils.readUTF8String(var1);
               var14.previousId = ByteBufUtils.readUTF8String(var1);
               var14.updatedBy = ByteBufUtils.readUTF8String(var1);
               var14.head = var1.readBoolean();
               var14.canEdit = var1.readBoolean();
               short var17 = var1.readUnsignedByte();
               if (var17 > 16) {
                  throw new IllegalArgumentException("Invalid editors");
               }

               var14.editors = new String[var17];

               for (int var20 = 0; var20 < var17; var20++) {
                  var14.editors[var20] = ByteBufUtils.readUTF8String(var1);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid entry count");
      }
   }

   public void toBytes(ByteBuf var1) {
      var1.writeBoolean(this.isAdmin);
      var1.writeInt(this.items.size());

      for (ClientPublicCache.PublicItem var3 : this.items) {
         ByteBufUtils.writeUTF8String(var1, var3.id);
         ByteBufUtils.writeUTF8String(var1, var3.name);
         ByteBufUtils.writeUTF8String(var1, var3.category);
         ByteBufUtils.writeUTF8String(var1, var3.authorName);
         ByteBufUtils.writeUTF8String(var1, var3.authorUuid);
         var1.writeLong(var3.publishedAt);
      }

      var1.writeInt(1095652149);

      for (ClientPublicCache.PublicItem var10 : this.items) {
         var1.writeInt(var10.revision);
         var1.writeByte(var10.visibility);
         var1.writeInt(var10.sizeBytes);
         var1.writeByte(var10.members.length);

         for (String var7 : var10.members) {
            ByteBufUtils.writeUTF8String(var1, var7);
         }

         var1.writeByte(var10.comments.size());

         for (PublicSchematicManager.Comment var14 : var10.comments) {
            ByteBufUtils.writeUTF8String(var1, var14.author);
            ByteBufUtils.writeUTF8String(var1, var14.text);
            var1.writeLong(var14.time);
         }
      }

      var1.writeInt(1095652150);

      for (ClientPublicCache.PublicItem var11 : this.items) {
         ByteBufUtils.writeUTF8String(var1, var11.projectId);
         ByteBufUtils.writeUTF8String(var1, var11.previousId);
         ByteBufUtils.writeUTF8String(var1, var11.updatedBy);
         var1.writeBoolean(var11.head);
         var1.writeBoolean(var11.canEdit);
         var1.writeByte(var11.editors.length);

         for (String var17 : var11.editors) {
            ByteBufUtils.writeUTF8String(var1, var17);
         }
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicListResponse, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketPublicListResponse var1, MessageContext var2) {
         ClientPublicCache.isAdmin = var1.isAdmin;
         ClientPublicCache.items = Collections.unmodifiableList(var1.items);
         ClientPublicCache.lastUpdatedMs = System.currentTimeMillis();
         return null;
      }
   }
}
