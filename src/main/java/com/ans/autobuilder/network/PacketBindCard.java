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
   public void fromBytes(ByteBuf var1) {
   }

   public void toBytes(ByteBuf var1) {
   }

   public static class Handler implements IMessageHandler<PacketBindCard, IMessage> {
      public IMessage onMessage(PacketBindCard var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null || var2.getServerHandler().field_147369_b == null) {
            return null;
         }
         ServerAutoBuilder.submit(var2.getServerHandler().field_147369_b, () -> this.process(var1, var2));
         return null;
      }

      private IMessage process(PacketBindCard var1, MessageContext var2) {
         if (var2 == null || var2.getServerHandler() == null) {
            return null;
         }
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         if (var3 == null) {
            return null;
         } else {
            int var4 = -1;
            ItemStack var5 = var3.func_70694_bm();
            if (var5 != null && var5.func_77973_b() == ANSAutoBuilderMod.meBuilderCard && ItemMECard.isLinked(var5)) {
               var4 = var3.field_71071_by.field_70461_c;
            } else {
               for (int var6 = 0; var6 < var3.field_71071_by.field_70462_a.length; var6++) {
                  ItemStack var7 = var3.field_71071_by.field_70462_a[var6];
                  if (var7 != null && var7.func_77973_b() == ANSAutoBuilderMod.meBuilderCard && ItemMECard.isLinked(var7)) {
                     var4 = var6;
                     break;
                  }
               }
            }

            if (var4 < 0) {
               var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Візьміть у руку прив'язану ANS ME Карту (або покладіть в інвентар)."));
               return null;
            } else {
               ItemStack var9 = var3.field_71071_by.field_70462_a[var4];
               long var10;
               try {
                  var10 = ItemMECard.getParsedKey(var9);
               } catch (NumberFormatException var12) {
                  var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Некоректний ключ у ME Карті."));
                  return null;
               }
               AE2Helper.CachedMEHandle handle = new AE2Helper.CachedMEHandle(var10);
               if (!AE2Helper.canAccess(true, var10, var3, handle, SecurityPermissions.EXTRACT)) {
                  var3.func_145747_a(new ChatComponentText("§c[ANS AutoBuilder]§f Немає прав EXTRACT у цій МЄ мережі або вона не провантажена."));
                  return null;
               }
               ServerAutoBuilder.setPersistedMeKey(var3, var10);
               var3.field_71071_by.func_70298_a(var4, 1);
               var3.field_71071_by.func_70296_d();
               var3.field_71069_bz.func_75142_b();
               PacketHandler.INSTANCE.sendTo(new PacketSyncBoundKey(true, var10, DeluxeHelper.hasDeluxe(var3), ModConfig.normalBuildRadius), var3);
               var3.func_145747_a(new ChatComponentText("§a[ANS AutoBuilder]§f Нову ME Карту успішно прив'язано! Попередню карту замінено."));
               return null;
            }
         }
      }
   }
}
