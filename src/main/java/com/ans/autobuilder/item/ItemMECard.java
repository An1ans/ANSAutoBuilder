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

   public boolean onItemUseFirst(ItemStack itemStack, EntityPlayer entityPlayer, World world2, int number, int number2, int number3, int number4, float amount, float amount2, float amount3) {
      if (world2 == null || entityPlayer == null || itemStack == null || !world2.blockExists(number, number2, number3)) {
         return false;
      }
      TileEntity tileEntity = world2.getTileEntity(number, number2, number3);
      if (tileEntity instanceof ILocatable && tileEntity.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT).contains("security")) {
         if (!world2.isRemote && world2 instanceof WorldServer && entityPlayer instanceof EntityPlayerMP) {
            WorldServer ws = (WorldServer)world2;
            EntityPlayerMP mp = (EntityPlayerMP)entityPlayer;
            if (!ClaimProtectionHelper.canPlaceAt(ws, mp, number, number2, number3, world2.getBlock(number, number2, number3), world2.getBlockMetadata(number, number2, number3))) {
               mp.addChatMessage(new ChatComponentText("§c[ANS AutoBuilder]§f Немає доступу до цього привату."));
               return true;
            }
            ILocatable loc = (ILocatable)tileEntity;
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
            long locatableSerial = loc.getLocatableSerial();
            this.setEncryptionKey(itemStack, String.valueOf(locatableSerial), "");
            mp.inventoryContainer.detectAndSendChanges();
            mp.addChatMessage(new ChatComponentText("§a[ANS AutoBuilder]§f Карту успішно прив'язано до вашого МЄ Терміналу Безпеки."));
         }

         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item2, CreativeTabs creativeTabs, List list) {
      list.add(new ItemStack(item2, 1, 0));
   }

   public String getEncryptionKey(ItemStack itemStack2) {
      return itemStack2 != null && itemStack2.hasTagCompound() ? itemStack2.getTagCompound().getString("encryptionKey") : null;
   }

   public void setEncryptionKey(ItemStack itemStack3, String string, String string2) {
      if (itemStack3 != null) {
         if (!itemStack3.hasTagCompound()) {
            itemStack3.setTagCompound(new NBTTagCompound());
         }

         itemStack3.getTagCompound().setString("encryptionKey", string != null ? string : "");
      }
   }

   public static boolean isLinked(ItemStack itemStack4) {
      if (itemStack4 != null && itemStack4.getItem() instanceof ItemMECard && itemStack4.hasTagCompound()) {
         String string3 = itemStack4.getTagCompound().getString("encryptionKey");
         if (string3 != null && !string3.isEmpty()) {
            try {
               Long.parseLong(string3);
               return true;
            } catch (NumberFormatException numberFormatException) {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static long getParsedKey(ItemStack itemStack5) {
      return Long.parseLong(itemStack5.getTagCompound().getString("encryptionKey"));
   }

   public String getItemStackDisplayName(ItemStack itemStack6) {
      return "ME Карта Будівництва";
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack itemStack7, EntityPlayer entityPlayer2, List list2, boolean flag) {
      if (isLinked(itemStack7)) {
         list2.add("§aПрив'язано до МЄ мережі");
      } else {
         list2.add("§7Не прив'язано! Клікніть ПКМ по МЄ Терміналу Безпеки або покладіть у його слот.");
      }
   }
}
