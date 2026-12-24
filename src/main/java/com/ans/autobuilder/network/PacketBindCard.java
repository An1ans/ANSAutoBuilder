package com.ans.autobuilder.network;

import com.ans.autobuilder.ANSAutoBuilderMod;
import com.ans.autobuilder.builder.ServerAutoBuilder;
import appeng.api.config.SecurityPermissions;
import com.ans.autobuilder.compat.AE2Helper;
import com.ans.autobuilder.compat.DeluxeHelper;
import com.ans.autobuilder.config.ModConfig;
import com.ans.autobuilder.item.ItemMECard;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;

public class PacketBindCard implements IMessage {
   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   public static class Handler implements IMessageHandler<PacketBindCard, IMessage> {
      public IMessage onMessage(PacketBindCard packetBindCard, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null || messageContext.getServerHandler().playerEntity == null) {
            return null;
         }
         ServerAutoBuilder.submit(messageContext.getServerHandler().playerEntity, () -> this.process(packetBindCard, messageContext));
         return null;
      }

      private IMessage process(PacketBindCard packetBindCard, MessageContext messageContext) {
         if (messageContext == null || messageContext.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP player = messageContext.getServerHandler().playerEntity;
         if (player == null) {
            return null;
         } else {
            int value = -1;
            ItemStack stack = player.getHeldItem();
            if (stack != null && stack.getItem() == ANSAutoBuilderMod.meBuilderCard && ItemMECard.isLinked(stack)) {
               value = player.inventory.currentItem;
            } else {
               for (int i = 0; i < player.inventory.mainInventory.length; i++) {
                  ItemStack stack2 = player.inventory.mainInventory[i];
                  if (stack2 != null && stack2.getItem() == ANSAutoBuilderMod.meBuilderCard && ItemMECard.isLinked(stack2)) {
                     value = i;
                     break;
                  }
               }
            }

            if (value < 0) {
               player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Візьміть у руку прив'язану ANS ME Карту (або покладіть в інвентар)."));
               return null;
            } else {
               ItemStack stack2 = player.inventory.mainInventory[value];
               long value2;
               try {
                  value2 = ItemMECard.getParsedKey(stack2);
               } catch (NumberFormatException ex) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Некоректний ключ у ME Карті."));
                  return null;
               }
               AE2Helper.CachedMEHandle handle = new AE2Helper.CachedMEHandle(value2);
               if (!AE2Helper.canAccess(true, value2, player, handle, SecurityPermissions.EXTRACT)) {
                  player.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає прав EXTRACT у цій МЄ мережі або вона не провантажена."));
                  return null;
               }
               ServerAutoBuilder.setPersistedMeKey(player, value2);
               player.inventory.decrStackSize(value, 1);
               player.inventory.markDirty();
               player.inventoryContainer.detectAndSendChanges();
               PacketHandler.INSTANCE.sendTo(new PacketSyncBoundKey(true, value2, DeluxeHelper.hasDeluxe(player), ModConfig.normalBuildRadius), player);
               player.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Нову ME Карту успішно прив'язано! Попередню карту замінено."));
               return null;
            }
         }
      }
   }
}
