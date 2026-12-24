package com.ans.autobuilder.item;

import appeng.api.config.SecurityPermissions;
import appeng.api.features.ILocatable;
import appeng.api.features.INetworkEncodable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.ISecurityGrid;
import com.ans.autobuilder.compat.AE2Helper;
import com.ans.autobuilder.compat.ClaimProtectionHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

public class ItemMECard extends Item implements INetworkEncodable {
   private static final String TAG_ENCRYPTION_KEY = "encryptionKey";

   public ItemMECard() {
      this.setMaxStackSize(1);
      this.setTextureName("ansautobuilder:ans_me_card");
   }

   public boolean onItemUseFirst(ItemStack var1, EntityPlayer var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
      if (var3 == null || var2 == null || var1 == null || !var3.blockExists(var4, var5, var6)) {
         return false;
      }
      TileEntity var11 = var3.getTileEntity(var4, var5, var6);
      if (var11 instanceof ILocatable && var11.getClass().getSimpleName().toLowerCase().contains("security")) {
         if (!var3.isRemote && var3 instanceof WorldServer && var2 instanceof EntityPlayerMP) {
            WorldServer ws = (WorldServer)var3;
            EntityPlayerMP mp = (EntityPlayerMP)var2;
            if (!ClaimProtectionHelper.canPlaceAt(ws, mp, var4, var5, var6, var3.getBlock(var4, var5, var6), var3.getBlockMetadata(var4, var5, var6))) {
               mp.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає доступу до цього привату."));
               return true;
            }
            ILocatable loc = (ILocatable)var11;
            IGrid grid = AE2Helper.resolveGrid(loc);
            if (grid == null) {
               mp.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Термінал безпеки не підключений до активної МЄ мережі."));
               return true;
            }
            ISecurityGrid sec = (ISecurityGrid)grid.getCache(ISecurityGrid.class);
            if (sec == null || !sec.hasPermission(mp, SecurityPermissions.EXTRACT)) {
               mp.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає прав EXTRACT у цій МЄ мережі."));
               return true;
            }
            long var12 = loc.getLocatableSerial();
            this.setEncryptionKey(var1, String.valueOf(var12), "");
            mp.inventoryContainer.detectAndSendChanges();
            mp.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Карту успішно прив'язано до вашого МЄ Терміналу Безпеки."));
         }

         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      var3.add(new ItemStack(var1, 1, 0));
   }

   public String getEncryptionKey(ItemStack var1) {
      return var1 != null && var1.hasTagCompound() ? var1.getTagCompound().getString("encryptionKey") : null;
   }

   public void setEncryptionKey(ItemStack var1, String var2, String var3) {
      if (var1 != null) {
         if (!var1.hasTagCompound()) {
            var1.setTagCompound(new NBTTagCompound());
         }

         var1.getTagCompound().setString("encryptionKey", var2 != null ? var2 : "");
      }
   }

   public static boolean isLinked(ItemStack var0) {
      if (var0 != null && var0.getItem() instanceof ItemMECard && var0.hasTagCompound()) {
         String var1 = var0.getTagCompound().getString("encryptionKey");
         if (var1 != null && !var1.isEmpty()) {
            try {
               Long.parseLong(var1);
               return true;
            } catch (NumberFormatException var3) {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static long getParsedKey(ItemStack var0) {
      return Long.parseLong(var0.getTagCompound().getString("encryptionKey"));
   }

   public String getItemStackDisplayName(ItemStack var1) {
      return "ME Карта Будівництва";
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      if (isLinked(var1)) {
         var3.add("§aПрив'язано до МЄ мережі");
      } else {
         var3.add("§7Не прив'язано! Клікніть ПКМ по МЄ Терміналу Безпеки або покладіть у його слот.");
      }
   }
}
