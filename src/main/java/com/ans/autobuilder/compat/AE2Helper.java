package com.ans.autobuilder.compat;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.config.SecurityPermissions;
import appeng.api.features.ILocatable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingGrid;
import appeng.api.networking.crafting.ICraftingJob;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.ISecurityGrid;
import appeng.api.networking.security.PlayerSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEItemStack;
import com.google.common.collect.ImmutableCollection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Future;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class AE2Helper {
   public static final AE2Helper.ExtractResult OK = new AE2Helper.ExtractResult(true, null);
   public static final AE2Helper.ExtractResult MISSING = new AE2Helper.ExtractResult(false, null);

   public static ILocatable resolveLocatable(long value) {
      try {
         return AEApi.instance().registries().locatable().getLocatableBy(value);
      } catch (Throwable ex) {
         return null;
      }
   }

   public static IGrid resolveGrid(ILocatable locatable) {
      if (!(locatable instanceof IGridHost)) {
         return null;
      } else {
         IGridHost gridHost = (IGridHost)locatable;

         try {
            IGridNode gridNode = gridHost.getGridNode(ForgeDirection.UNKNOWN);
            if (gridNode != null && gridNode.getGrid() != null) {
               return gridNode.getGrid();
            }

            for (ForgeDirection forgeDirection : ForgeDirection.VALID_DIRECTIONS) {
               gridNode = gridHost.getGridNode(forgeDirection);
               if (gridNode != null && gridNode.getGrid() != null) {
                  return gridNode.getGrid();
               }
            }
         } catch (Throwable ex) {
         }

         return null;
      }
   }

   public static String ensureConnected(boolean flag, long value, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (!flag) {
         return "МЄ карта не прив'язана. Натисніть «Вставити з руки»!";
      } else if (cachedMEHandle.itemInventory != null && cachedMEHandle.grid != null && System.currentTimeMillis() - cachedMEHandle.lastVerifiedMs < 2000L) {
         return null;
      } else {
         cachedMEHandle.invalidate();
         ILocatable locatable = resolveLocatable(value);
         if (locatable == null) {
            return "МЄ Термінал Безпеки (ключ " + value + ") не знайдено або чанк не провантажено.";
         } else {
            IGrid grid = resolveGrid(locatable);
            if (grid == null) {
               return "МЄ Термінал Безпеки не підключений до активної МЄ мережі.";
            } else {
               IStorageGrid storageGrid = (IStorageGrid)grid.getCache(IStorageGrid.class);
               if (storageGrid == null) {
                  return "IStorageGrid не знайдено в МЄ мережі.";
               } else {
                  IMEMonitor itemInventory = storageGrid.getItemInventory();
                  if (itemInventory == null) {
                     return "IMEMonitor сховища недоступний.";
                  } else {
                     cachedMEHandle.locatable = locatable;
                     cachedMEHandle.grid = grid;
                     cachedMEHandle.itemInventory = itemInventory;

                     try {
                        cachedMEHandle.craftingGrid = (ICraftingGrid)grid.getCache(ICraftingGrid.class);
                     } catch (Throwable ex) {
                        cachedMEHandle.craftingGrid = null;
                     }

                     cachedMEHandle.actionHost = locatable instanceof IActionHost ? (IActionHost)locatable : null;
                     cachedMEHandle.lastVerifiedMs = System.currentTimeMillis();
                     return null;
                  }
               }
            }
         }
      }
   }

   public static boolean canAccess(boolean flag, long value, EntityPlayer player, AE2Helper.CachedMEHandle cachedMEHandle, SecurityPermissions securityPermissions) {
      if (player == null) {
         return false;
      } else {
         try {
            if (ensureConnected(flag, value, cachedMEHandle) == null && cachedMEHandle.actionHost != null) {
               ISecurityGrid securityGrid = (ISecurityGrid)cachedMEHandle.grid.getCache(ISecurityGrid.class);
               return securityGrid != null && securityGrid.hasPermission(player, securityPermissions);
            } else {
               return false;
            }
         } catch (Throwable ex) {
            cachedMEHandle.invalidate();
            return false;
         }
      }
   }

   public static long getAvailableInME(boolean flag, long value, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (stack == null || stack.getItem() == null) {
         return 0L;
      } else if (ensureConnected(flag, value, cachedMEHandle) != null) {
         return 0L;
      } else {
         try {
            IAEItemStack iaeItemStack = getOrCreateRequest(stack, value2, cachedMEHandle, 1L);
            if (iaeItemStack == null) {
               return 0L;
            } else {
               IAEItemStack precise = (IAEItemStack)cachedMEHandle.itemInventory.getStorageList().findPrecise(iaeItemStack);
               return precise != null ? Math.max(0L, precise.getStackSize()) : 0L;
            }
         } catch (Throwable ex) {
            return 0L;
         }
      }
   }

   public static boolean isCraftableInME(boolean flag, long value, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (stack == null || stack.getItem() == null) {
         return false;
      } else if (ensureConnected(flag, value, cachedMEHandle) != null) {
         return false;
      } else if (cachedMEHandle.craftingGrid == null) {
         return false;
      } else {
         try {
            IAEItemStack iaeItemStack = getOrCreateRequest(stack, value2, cachedMEHandle, 1L);
            if (iaeItemStack == null) {
               return false;
            } else {
               ImmutableCollection immutableCollection = cachedMEHandle.craftingGrid.getCraftingFor(iaeItemStack, null, 0, null);
               return immutableCollection != null && !immutableCollection.isEmpty();
            }
         } catch (Throwable ex) {
            return false;
         }
      }
   }

   /** How many of this item the crafting processors still have to deliver as a final result; steps inside a bigger craft do not count. */
   public static long craftingAmount(boolean flag, long value, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (stack == null || ensureConnected(flag, value, cachedMEHandle) != null || cachedMEHandle.craftingGrid == null) {
         return 0L;
      }
      try {
         return craftingAmount(cachedMEHandle.craftingGrid.getCpus(), getOrCreateRequest(stack, value2, cachedMEHandle, 1L));
      } catch (Throwable ex) {
         return 0L;
      }
   }

   public static long craftingAmount(Iterable<ICraftingCPU> cpus, IAEItemStack wanted) {
      long amount = 0L;
      for (ICraftingCPU cpu : cpus) {
         IAEItemStack output = cpu.isBusy() ? cpu.getFinalOutput() : null;
         if (output != null && output.isSameType(wanted)) {
            amount += output.getStackSize();
         }
      }
      return amount;
   }

   public static Future<ICraftingJob> beginAutocraftJob(
      boolean flag, long value, World world, EntityPlayer player, ItemStack stack, int value2, long value3, AE2Helper.CachedMEHandle cachedMEHandle
   ) {
      if (stack == null || stack.getItem() == null || value3 <= 0L) {
         return null;
      } else if (ensureConnected(flag, value, cachedMEHandle) != null) {
         return null;
      } else if (canAccess(flag, value, player, cachedMEHandle, SecurityPermissions.CRAFT) && cachedMEHandle.craftingGrid != null && cachedMEHandle.grid != null) {
         try {
            ItemStack stack2 = stack.copy();
            stack2.stackSize = 1;
            IAEItemStack iaeItemStack = AEApi.instance().storage().createItemStack(stack2);
            if (iaeItemStack == null) {
               return null;
            } else {
               iaeItemStack.setStackSize(value3);
               PlayerSource playerSource = new PlayerSource(player, cachedMEHandle.actionHost);
               return cachedMEHandle.craftingGrid.beginCraftingJob(world, cachedMEHandle.grid, playerSource, iaeItemStack, null);
            }
         } catch (Throwable ex) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static ICraftingLink submitAutocraftJob(AE2Helper.CachedMEHandle cachedMEHandle, EntityPlayer player, ICraftingJob craftingJob) {
      if (cachedMEHandle != null && craftingJob != null && canAccess(true, cachedMEHandle.securityKey, player, cachedMEHandle, SecurityPermissions.CRAFT) && cachedMEHandle.craftingGrid != null) {
         try {
            if (craftingJob.isSimulation()) {
               return null;
            } else {
               PlayerSource playerSource = new PlayerSource(player, cachedMEHandle.actionHost);
               return cachedMEHandle.craftingGrid.submitJob(craftingJob, null, null, false, playerSource);
            }
         } catch (Throwable ex) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static IAEItemStack getOrCreateRequest(ItemStack stack, int value, AE2Helper.CachedMEHandle cachedMEHandle, long value2) {
      IAEItemStack iaeItemStack = stack.hasTagCompound() ? null : cachedMEHandle.aeRequestCache.get(value);
      if (iaeItemStack == null) {
         ItemStack stack2 = stack.copy();
         stack2.stackSize = 1;
         iaeItemStack = AEApi.instance().storage().createItemStack(stack2);
         if (iaeItemStack == null) {
            return null;
         }

         if (!stack.hasTagCompound() && cachedMEHandle.aeRequestCache.size() < 4096) {
            cachedMEHandle.aeRequestCache.put(value, iaeItemStack);
         }
      }

      iaeItemStack.setStackSize(value2);
      return iaeItemStack;
   }

   public static long simulateExtract(boolean flag, long value, EntityPlayer player, ItemStack stack, int value2, long value3, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (value3 > 0L && stack != null && canAccess(flag, value, player, cachedMEHandle, SecurityPermissions.EXTRACT)) {
         try {
            IAEItemStack iaeItemStack = getOrCreateRequest(stack, value2, cachedMEHandle, value3);
            if (iaeItemStack == null) {
               return 0L;
            } else {
               IAEItemStack iaeItemStack2 = (IAEItemStack)cachedMEHandle.itemInventory.extractItems(iaeItemStack, Actionable.SIMULATE, new PlayerSource(player, cachedMEHandle.actionHost));
               return iaeItemStack2 == null ? 0L : Math.min(value3, Math.max(0L, iaeItemStack2.getStackSize()));
            }
         } catch (RuntimeException ex) {
            cachedMEHandle.invalidate();
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   public static AE2Helper.ExtractResult extractOneFromME(boolean flag, long value, EntityPlayer player, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      if (stack != null && stack.getItem() != null) {
         String text = ensureConnected(flag, value, cachedMEHandle);
         if (text != null) {
            return new AE2Helper.ExtractResult(false, text);
         } else {
            try {
               IAEItemStack iaeItemStack = getOrCreateRequest(stack, value2, cachedMEHandle, 1L);
               if (iaeItemStack == null) {
                  return MISSING;
               } else if (!canAccess(flag, value, player, cachedMEHandle, SecurityPermissions.EXTRACT)) {
                  return new AE2Helper.ExtractResult(false, "AE2: немає дозволу на вилучення.");
               } else {
                  IMEMonitor imeMonitor = cachedMEHandle.itemInventory;
                  IAEItemStack iaeItemStack2 = (IAEItemStack)imeMonitor.extractItems(iaeItemStack, Actionable.MODULATE, new PlayerSource(player, cachedMEHandle.actionHost));
                  if (iaeItemStack2 != null && iaeItemStack2.getStackSize() >= 1L) {
                     return OK;
                  } else {
                     IAEItemStack precise = (IAEItemStack)imeMonitor.getStorageList().findPrecise(iaeItemStack);
                     if (precise != null && precise.getStackSize() > 0L) {
                        cachedMEHandle.invalidate();
                        return new AE2Helper.ExtractResult(
                           false, "Предмет є в МЄ (" + precise.getStackSize() + " шт.), але AE2 не дав його витягти (перевірте живлення МЄ)."
                        );
                     } else {
                        return MISSING;
                     }
                  }
               }
            } catch (Throwable ex) {
               cachedMEHandle.invalidate();
               return new AE2Helper.ExtractResult(false, "Помилка AE2: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
         }
      } else {
         return MISSING;
      }
   }

   public static long getAvailableInMESafe(boolean flag, long value, EntityPlayer player, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      return !canAccess(flag, value, player, cachedMEHandle, SecurityPermissions.EXTRACT) ? 0L : getAvailableInME(flag, value, stack, value2, cachedMEHandle);
   }

   public static boolean isCraftableInMESafe(boolean flag, long value, EntityPlayer player, ItemStack stack, int value2, AE2Helper.CachedMEHandle cachedMEHandle) {
      return canAccess(flag, value, player, cachedMEHandle, SecurityPermissions.CRAFT) && isCraftableInME(flag, value, stack, value2, cachedMEHandle);
   }

   public static class CachedMEHandle {
      public final long securityKey;
      public ILocatable locatable;
      public IGrid grid;
      public IMEMonitor<IAEItemStack> itemInventory;
      public ICraftingGrid craftingGrid;
      public IActionHost actionHost;
      private long lastVerifiedMs;
      public final Map<Integer, IAEItemStack> aeRequestCache = new HashMap<>();

      public CachedMEHandle(long securityKey) {
         this.securityKey = securityKey;
      }

      public void invalidate() {
         this.locatable = null;
         this.grid = null;
         this.itemInventory = null;
         this.craftingGrid = null;
         this.actionHost = null;
      }
   }

   public static class ExtractResult {
      public final boolean success;
      public final String errorReason;

      public ExtractResult(boolean success, String errorReason) {
         this.success = success;
         this.errorReason = errorReason;
      }
   }
}
