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

   public PacketPublicListResponse(boolean isAdmin, List<PublicSchematicManager.PublicEntry> list) {
      this.isAdmin = isAdmin;

      for (PublicSchematicManager.PublicEntry publicEntry : list) {
         ClientPublicCache.PublicItem publicItem = new ClientPublicCache.PublicItem(
            publicEntry.id, publicEntry.name, publicEntry.category, publicEntry.authorName, publicEntry.authorUuid, publicEntry.publishedAt
         );
         publicItem.revision = publicEntry.revision;
         publicItem.visibility = publicEntry.visibility;
         publicItem.sizeBytes = publicEntry.sizeBytes;
         publicItem.members = publicEntry.members;
         publicItem.comments = publicEntry.comments;
         publicItem.projectId = publicEntry.projectId;
         publicItem.previousId = publicEntry.previousId;
         publicItem.updatedBy = publicEntry.updatedBy;
         publicItem.editors = publicEntry.editors;
         publicItem.head = publicEntry.head;
         publicItem.canEdit = publicEntry.canEdit;
         this.items.add(publicItem);
      }
   }

   public void fromBytes(ByteBuf buf) {
      this.isAdmin = buf.readBoolean();
      int value = buf.readInt();
      if (value >= 0 && value <= 8192) {
         this.items = new ArrayList<>(value);

         for (int i = 0; i < value; i++) {
            String uTF8String = ByteBufUtils.readUTF8String(buf);
            String text = ByteBufUtils.readUTF8String(buf);
            String uTF8String2 = ByteBufUtils.readUTF8String(buf);
            String uTF8String3 = ByteBufUtils.readUTF8String(buf);
            String uTF8String4 = ByteBufUtils.readUTF8String(buf);
            long value2 = buf.readLong();
            this.items.add(new ClientPublicCache.PublicItem(uTF8String, text, uTF8String2, uTF8String3, uTF8String4, value2));
         }

         if (buf.isReadable()) {
            if (buf.readInt() != 1095652149) {
               throw new IllegalArgumentException("Unknown library extension");
            }

            for (ClientPublicCache.PublicItem publicItem : this.items) {
               publicItem.revision = buf.readInt();
               publicItem.visibility = buf.readUnsignedByte();
               publicItem.sizeBytes = buf.readInt();
               short unsignedByte = buf.readUnsignedByte();
               if (unsignedByte > 16) {
                  throw new IllegalArgumentException("Invalid member count");
               }

               publicItem.members = new String[unsignedByte];

               for (int i = 0; i < unsignedByte; i++) {
                  publicItem.members[i] = ByteBufUtils.readUTF8String(buf);
               }

               unsignedByte = buf.readUnsignedByte();
               if (unsignedByte > 8) {
                  throw new IllegalArgumentException("Invalid comment count");
               }

               publicItem.comments = new ArrayList<>(unsignedByte);

               for (int i = 0; i < unsignedByte; i++) {
                  publicItem.comments.add(new PublicSchematicManager.Comment(ByteBufUtils.readUTF8String(buf), ByteBufUtils.readUTF8String(buf), buf.readLong()));
               }
            }
         }

         if (buf.isReadable()) {
            if (buf.readInt() != 1095652150) {
               throw new IllegalArgumentException("Unknown collaborative extension");
            }

            for (ClientPublicCache.PublicItem publicItem : this.items) {
               publicItem.projectId = ByteBufUtils.readUTF8String(buf);
               publicItem.previousId = ByteBufUtils.readUTF8String(buf);
               publicItem.updatedBy = ByteBufUtils.readUTF8String(buf);
               publicItem.head = buf.readBoolean();
               publicItem.canEdit = buf.readBoolean();
               short unsignedByte = buf.readUnsignedByte();
               if (unsignedByte > 16) {
                  throw new IllegalArgumentException("Invalid editors");
               }

               publicItem.editors = new String[unsignedByte];

               for (int i = 0; i < unsignedByte; i++) {
                  publicItem.editors[i] = ByteBufUtils.readUTF8String(buf);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid entry count");
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.isAdmin);
      buf.writeInt(this.items.size());

      for (ClientPublicCache.PublicItem publicItem : this.items) {
         ByteBufUtils.writeUTF8String(buf, publicItem.id);
         ByteBufUtils.writeUTF8String(buf, publicItem.name);
         ByteBufUtils.writeUTF8String(buf, publicItem.category);
         ByteBufUtils.writeUTF8String(buf, publicItem.authorName);
         ByteBufUtils.writeUTF8String(buf, publicItem.authorUuid);
         buf.writeLong(publicItem.publishedAt);
      }

      buf.writeInt(1095652149);

      for (ClientPublicCache.PublicItem publicItem : this.items) {
         buf.writeInt(publicItem.revision);
         buf.writeByte(publicItem.visibility);
         buf.writeInt(publicItem.sizeBytes);
         buf.writeByte(publicItem.members.length);

         for (String text : publicItem.members) {
            ByteBufUtils.writeUTF8String(buf, text);
         }

         buf.writeByte(publicItem.comments.size());

         for (PublicSchematicManager.Comment comment : publicItem.comments) {
            ByteBufUtils.writeUTF8String(buf, comment.author);
            ByteBufUtils.writeUTF8String(buf, comment.text);
            buf.writeLong(comment.time);
         }
      }

      buf.writeInt(1095652150);

      for (ClientPublicCache.PublicItem publicItem : this.items) {
         ByteBufUtils.writeUTF8String(buf, publicItem.projectId);
         ByteBufUtils.writeUTF8String(buf, publicItem.previousId);
         ByteBufUtils.writeUTF8String(buf, publicItem.updatedBy);
         buf.writeBoolean(publicItem.head);
         buf.writeBoolean(publicItem.canEdit);
         buf.writeByte(publicItem.editors.length);

         for (String text : publicItem.editors) {
            ByteBufUtils.writeUTF8String(buf, text);
         }
      }
   }

   public static class Handler implements IMessageHandler<PacketPublicListResponse, IMessage> {
      @SideOnly(Side.CLIENT)
      public IMessage onMessage(PacketPublicListResponse packetPublicListResponse, MessageContext messageContext) {
         ClientPublicCache.isAdmin = packetPublicListResponse.isAdmin;
         ClientPublicCache.items = Collections.unmodifiableList(packetPublicListResponse.items);
         ClientPublicCache.lastUpdatedMs = System.currentTimeMillis();
         return null;
      }
   }
}
