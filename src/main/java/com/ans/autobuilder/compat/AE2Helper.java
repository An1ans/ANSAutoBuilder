package com.ans.autobuilder.compat;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.config.SecurityPermissions;
import appeng.api.features.ILocatable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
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

   public static ILocatable resolveLocatable(long var0) {
      try {
         return AEApi.instance().registries().locatable().getLocatableBy(var0);
      } catch (Throwable var3) {
         return null;
      }
   }

   public static IGrid resolveGrid(ILocatable var0) {
      if (!(var0 instanceof IGridHost)) {
         return null;
      } else {
         IGridHost var1 = (IGridHost)var0;

         try {
            IGridNode var2 = var1.getGridNode(ForgeDirection.UNKNOWN);
            if (var2 != null && var2.getGrid() != null) {
               return var2.getGrid();
            }

            for (ForgeDirection var6 : ForgeDirection.VALID_DIRECTIONS) {
               var2 = var1.getGridNode(var6);
               if (var2 != null && var2.getGrid() != null) {
                  return var2.getGrid();
               }
            }
         } catch (Throwable var7) {
         }

         return null;
      }
   }

   public static String ensureConnected(boolean var0, long var1, AE2Helper.CachedMEHandle var3) {
      if (!var0) {
         return "МЄ карта не прив'язана. Натисніть «Вставити з руки»!";
      } else if (var3.itemInventory != null && var3.grid != null && System.currentTimeMillis() - var3.lastVerifiedMs < 2000L) {
         return null;
      } else {
         var3.invalidate();
         ILocatable var4 = resolveLocatable(var1);
         if (var4 == null) {
            return "МЄ Термінал Безпеки (ключ " + var1 + ") не знайдено або чанк не провантажено.";
         } else {
            IGrid var5 = resolveGrid(var4);
            if (var5 == null) {
               return "МЄ Термінал Безпеки не підключений до активної МЄ мережі.";
            } else {
               IStorageGrid var6 = (IStorageGrid)var5.getCache(IStorageGrid.class);
               if (var6 == null) {
                  return "IStorageGrid не знайдено в МЄ мережі.";
               } else {
                  IMEMonitor var7 = var6.getItemInventory();
                  if (var7 == null) {
                     return "IMEMonitor сховища недоступний.";
                  } else {
                     var3.locatable = var4;
                     var3.grid = var5;
                     var3.itemInventory = var7;

                     try {
                        var3.craftingGrid = (ICraftingGrid)var5.getCache(ICraftingGrid.class);
                     } catch (Throwable var9) {
                        var3.craftingGrid = null;
                     }

                     var3.actionHost = var4 instanceof IActionHost ? (IActionHost)var4 : null;
                     var3.lastVerifiedMs = System.currentTimeMillis();
                     return null;
                  }
               }
            }
         }
      }
   }

   public static boolean canAccess(boolean var0, long var1, EntityPlayer var3, AE2Helper.CachedMEHandle var4, SecurityPermissions var5) {
      if (var3 == null) {
         return false;
      } else {
         try {
            if (ensureConnected(var0, var1, var4) == null && var4.actionHost != null) {
               ISecurityGrid var6 = (ISecurityGrid)var4.grid.getCache(ISecurityGrid.class);
               return var6 != null && var6.hasPermission(var3, var5);
            } else {
               return false;
            }
         } catch (Throwable var7) {
            var4.invalidate();
            return false;
         }
      }
   }

   public static long getAvailableInME(boolean var0, long var1, ItemStack var3, int var4, AE2Helper.CachedMEHandle var5) {
      if (var3 == null || var3.func_77973_b() == null) {
         return 0L;
      } else if (ensureConnected(var0, var1, var5) != null) {
         return 0L;
      } else {
         try {
            IAEItemStack var6 = getOrCreateRequest(var3, var4, var5, 1L);
            if (var6 == null) {
               return 0L;
            } else {
               IAEItemStack var7 = (IAEItemStack)var5.itemInventory.getStorageList().findPrecise(var6);
               return var7 != null ? Math.max(0L, var7.getStackSize()) : 0L;
            }
         } catch (Throwable var8) {
            return 0L;
         }
      }
   }

   public static boolean isCraftableInME(boolean var0, long var1, ItemStack var3, int var4, AE2Helper.CachedMEHandle var5) {
      if (var3 == null || var3.func_77973_b() == null) {
         return false;
      } else if (ensureConnected(var0, var1, var5) != null) {
         return false;
      } else if (var5.craftingGrid == null) {
         return false;
      } else {
         try {
            IAEItemStack var6 = getOrCreateRequest(var3, var4, var5, 1L);
            if (var6 == null) {
               return false;
            } else {
               ImmutableCollection var7 = var5.craftingGrid.getCraftingFor(var6, null, 0, null);
               return var7 != null && !var7.isEmpty();
            }
         } catch (Throwable var8) {
            return false;
         }
      }
   }

   public static Future<ICraftingJob> beginAutocraftJob(
      boolean var0, long var1, World var3, EntityPlayer var4, ItemStack var5, int var6, long var7, AE2Helper.CachedMEHandle var9
   ) {
      if (var5 == null || var5.func_77973_b() == null || var7 <= 0L) {
         return null;
      } else if (ensureConnected(var0, var1, var9) != null) {
         return null;
      } else if (canAccess(var0, var1, var4, var9, SecurityPermissions.CRAFT) && var9.craftingGrid != null && var9.grid != null) {
         try {
            ItemStack var10 = var5.func_77946_l();
            var10.field_77994_a = 1;
            IAEItemStack var11 = AEApi.instance().storage().createItemStack(var10);
            if (var11 == null) {
               return null;
            } else {
               var11.setStackSize(var7);
               PlayerSource var12 = new PlayerSource(var4, var9.actionHost);
               return var9.craftingGrid.beginCraftingJob(var3, var9.grid, var12, var11, null);
            }
         } catch (Throwable var13) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static ICraftingLink submitAutocraftJob(AE2Helper.CachedMEHandle var0, EntityPlayer var1, ICraftingJob var2) {
      if (var0 != null && var2 != null && canAccess(true, var0.securityKey, var1, var0, SecurityPermissions.CRAFT) && var0.craftingGrid != null) {
         try {
            if (var2.isSimulation()) {
               return null;
            } else {
               PlayerSource var3 = new PlayerSource(var1, var0.actionHost);
               return var0.craftingGrid.submitJob(var2, null, null, false, var3);
            }
         } catch (Throwable var4) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static IAEItemStack getOrCreateRequest(ItemStack var0, int var1, AE2Helper.CachedMEHandle var2, long var3) {
      IAEItemStack var5 = var0.func_77942_o() ? null : var2.aeRequestCache.get(var1);
      if (var5 == null) {
         ItemStack var6 = var0.func_77946_l();
         var6.field_77994_a = 1;
         var5 = AEApi.instance().storage().createItemStack(var6);
         if (var5 == null) {
            return null;
         }

         if (!var0.func_77942_o() && var2.aeRequestCache.size() < 4096) {
            var2.aeRequestCache.put(var1, var5);
         }
      }

      var5.setStackSize(var3);
      return var5;
   }

   public static long simulateExtract(boolean var0, long var1, EntityPlayer var3, ItemStack var4, int var5, long var6, AE2Helper.CachedMEHandle var8) {
      if (var6 > 0L && var4 != null && canAccess(var0, var1, var3, var8, SecurityPermissions.EXTRACT)) {
         try {
            IAEItemStack var9 = getOrCreateRequest(var4, var5, var8, var6);
            if (var9 == null) {
               return 0L;
            } else {
               IAEItemStack var10 = (IAEItemStack)var8.itemInventory.extractItems(var9, Actionable.SIMULATE, new PlayerSource(var3, var8.actionHost));
               return var10 == null ? 0L : Math.min(var6, Math.max(0L, var10.getStackSize()));
            }
         } catch (RuntimeException var11) {
            var8.invalidate();
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   public static AE2Helper.ExtractResult extractOneFromME(boolean var0, long var1, EntityPlayer var3, ItemStack var4, int var5, AE2Helper.CachedMEHandle var6) {
      if (var4 != null && var4.func_77973_b() != null) {
         String var7 = ensureConnected(var0, var1, var6);
         if (var7 != null) {
            return new AE2Helper.ExtractResult(false, var7);
         } else {
            try {
               IAEItemStack var8 = getOrCreateRequest(var4, var5, var6, 1L);
               if (var8 == null) {
                  return MISSING;
               } else if (!canAccess(var0, var1, var3, var6, SecurityPermissions.EXTRACT)) {
                  return new AE2Helper.ExtractResult(false, "AE2: немає дозволу на вилучення.");
               } else {
                  IMEMonitor var9 = var6.itemInventory;
                  IAEItemStack var10 = (IAEItemStack)var9.extractItems(var8, Actionable.MODULATE, new PlayerSource(var3, var6.actionHost));
                  if (var10 != null && var10.getStackSize() >= 1L) {
                     return OK;
                  } else {
                     IAEItemStack var11 = (IAEItemStack)var9.getStorageList().findPrecise(var8);
                     if (var11 != null && var11.getStackSize() > 0L) {
                        var6.invalidate();
                        return new AE2Helper.ExtractResult(
                           false, "Предмет є в МЄ (" + var11.getStackSize() + " шт.), але AE2 не дав його витягти (перевірте живлення МЄ)."
                        );
                     } else {
                        return MISSING;
                     }
                  }
               }
            } catch (Throwable var12) {
               var6.invalidate();
               return new AE2Helper.ExtractResult(false, "Помилка AE2: " + var12.getClass().getSimpleName() + ": " + var12.getMessage());
            }
         }
      } else {
         return MISSING;
      }
   }

   public static long getAvailableInMESafe(boolean var0, long var1, EntityPlayer var3, ItemStack var4, int var5, AE2Helper.CachedMEHandle var6) {
      return !canAccess(var0, var1, var3, var6, SecurityPermissions.EXTRACT) ? 0L : getAvailableInME(var0, var1, var4, var5, var6);
   }

   public static boolean isCraftableInMESafe(boolean var0, long var1, EntityPlayer var3, ItemStack var4, int var5, AE2Helper.CachedMEHandle var6) {
      return canAccess(var0, var1, var3, var6, SecurityPermissions.CRAFT) && isCraftableInME(var0, var1, var4, var5, var6);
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

      public CachedMEHandle(long var1) {
         this.securityKey = var1;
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

      public ExtractResult(boolean var1, String var2) {
         this.success = var1;
         this.errorReason = var2;
      }
   }
}
