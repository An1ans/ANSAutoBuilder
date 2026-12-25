package com.ans.autobuilder.server;

import cpw.mods.fml.common.FMLLog;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

/**
 * Gives back materials that 1.6 players put into shared builds (removed in 1.7). shared.dat is renamed once and then only
 * read. What a player is still owed lives in the player's own data, saved in the same file as the inventory, so a crash
 * can neither lose nor repeat a refund. Server thread only.
 */
public final class StashRefund {
   private static final String KEY = "ansStashRefund";
   /** Old file name, then donor, then stacks. */
   private static final Map<String, Map<UUID, List<ItemStack>>> OWED = new HashMap<>();

   private StashRefund() {
   }

   public static void load(File dir) {
      OWED.clear();
      File old = new File(dir, "shared.dat");
      if (old.exists() && !old.renameTo(new File(dir, "shared-refund-" + System.currentTimeMillis() + ".dat"))) {
         FMLLog.warning("[ANS] Cannot rename %s, shared materials are not returned", old);
      }
      File[] files = dir.listFiles((d, name) -> name.startsWith("shared-refund-") && name.endsWith(".dat"));
      if (files == null) {
         return;
      }
      Arrays.sort(files);
      for (File file : files) {
         try (FileInputStream in = new FileInputStream(file)) {
            OWED.put(file.getName(), read(CompressedStreamTools.readCompressed(in)));
         } catch (IOException | RuntimeException ex) {
            FMLLog.warning("[ANS] Cannot read %s: %s", file, ex);
         }
      }
   }

   static Map<UUID, List<ItemStack>> read(NBTTagCompound tag) {
      Map<UUID, List<ItemStack>> owed = new HashMap<>();
      NBTTagList stashes = tag.getTagList("stashes", 10);
      for (int i = 0; i < stashes.tagCount(); i++) {
         NBTTagList items = stashes.getCompoundTagAt(i).getTagList("items", 10);
         for (int j = 0; j < items.tagCount(); j++) {
            NBTTagCompound entry = items.getCompoundTagAt(j);
            add(owed, entry.getString("donor"), ItemStack.loadItemStackFromNBT(entry.getCompoundTag("item")), entry.getInteger("count"));
         }
      }
      NBTTagList returns = tag.getTagList("returns", 10);
      for (int i = 0; i < returns.tagCount(); i++) {
         NBTTagCompound entry = returns.getCompoundTagAt(i);
         ItemStack item = ItemStack.loadItemStackFromNBT(entry);
         add(owed, entry.getString("donor"), item, item == null ? 0 : item.stackSize);
      }
      return owed;
   }

   private static void add(Map<UUID, List<ItemStack>> owed, String donor, ItemStack item, int count) {
      if (item == null || item.getItem() == null) {
         FMLLog.warning("[ANS] Shared material of %s no longer exists", donor);
         return;
      }
      List<ItemStack> list;
      try {
         list = owed.computeIfAbsent(UUID.fromString(donor), id -> new ArrayList<>());
      } catch (IllegalArgumentException ex) {
         FMLLog.warning("[ANS] Bad shared material owner %s", donor);
         return;
      }
      while (count > 0) {
         ItemStack stack = item.copy();
         stack.stackSize = Math.min(count, Math.max(1, item.getMaxStackSize()));
         count -= stack.stackSize;
         list.add(stack);
      }
   }

   /**
    * Moves the file's debt into the player's saved data the first time, then hands out what fits.
    *
    * @param give lowers stackSize by what the inventory took
    * @return items handed out now
    */
   static int settle(NBTTagCompound saved, String file, List<ItemStack> owed, Consumer<ItemStack> give) {
      NBTTagCompound state = saved.getCompoundTag(KEY);
      if (!state.hasKey(file)) {
         NBTTagList all = new NBTTagList();
         for (ItemStack stack : owed) {
            all.appendTag(stack.writeToNBT(new NBTTagCompound()));
         }
         state.setTag(file, all);
         saved.setTag(KEY, state);
      }
      NBTTagList left = state.getTagList(file, 10);
      if (left.tagCount() == 0) {
         return 0;
      }
      int given = 0;
      NBTTagList rest = new NBTTagList();
      for (int i = 0; i < left.tagCount(); i++) {
         ItemStack stack = ItemStack.loadItemStackFromNBT(left.getCompoundTagAt(i));
         if (stack == null) {
            rest.appendTag(left.getCompoundTagAt(i));
            continue;
         }
         int before = stack.stackSize;
         give.accept(stack);
         given += before - Math.max(0, stack.stackSize);
         if (stack.stackSize > 0) {
            rest.appendTag(stack.writeToNBT(new NBTTagCompound()));
         }
      }
      state.setTag(file, rest);
      return given;
   }

   /** Every five seconds: a full inventory gets the rest once there is room. */
   public static void tick() {
      MinecraftServer server = MinecraftServer.getServer();
      if (OWED.isEmpty() || server == null) {
         return;
      }
      for (Object online : server.getConfigurationManager().playerEntityList) {
         EntityPlayerMP player = (EntityPlayerMP)online;
         // A creative inventory swallows what does not fit, so those players wait.
         if (player.isDead || player.getHealth() <= 0.0F || player.capabilities.isCreativeMode) {
            continue;
         }
         int given = 0;
         for (Map.Entry<String, Map<UUID, List<ItemStack>>> file : OWED.entrySet()) {
            List<ItemStack> owed = file.getValue().get(player.getUniqueID());
            if (owed != null) {
               NBTTagCompound data = player.getEntityData();
               NBTTagCompound saved = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
               data.setTag(EntityPlayer.PERSISTED_NBT_TAG, saved);
               given += settle(saved, file.getKey(), owed, player.inventory::addItemStackToInventory);
            }
         }
         if (given > 0) {
            player.inventoryContainer.detectAndSendChanges();
            player.addChatMessage(new ChatComponentText("§d[ANS AutoBuilder]§f §eПовернуто ваші матеріали зі спільної стройки: " + given + "."));
         }
      }
   }
}
