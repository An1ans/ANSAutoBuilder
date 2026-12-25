package com.ans.autobuilder.client.mb;

import com.gtnewhorizon.structurelib.StructureEvent;
import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Builds a GregTech multiblock into an in-memory world with its own StructureLib code and records, for every structure
 * position, which hatches may stand there. Nothing about shapes or module positions is hard coded.
 */
@SideOnly(Side.CLIENT)
public final class MbCapture {
   private static List<ItemStack> hatches;

   private MbCapture() {
   }

   public static final class Visit {
      public final int x, y, z;
      final IStructureElement<Object> element;

      Visit(int x, int y, int z, IStructureElement<Object> element) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.element = element;
      }

      java.util.Collection<String> channels() {
         return element.getChannels();
      }
   }

   public static final class Result {
      public final MbWorld world = new MbWorld();
      public BaseMetaTileEntity base;
      public IMetaTileEntity controller;
      public final Map<String, Visit> visits = new LinkedHashMap<String, Visit>();
      /** Position key to the hatch items StructureLib accepts there. */
      public final Map<String, List<ItemStack>> slots = new LinkedHashMap<String, List<ItemStack>>();
      public String error = "";
   }

   public static final class Listener {
      private final Result result;

      Listener(Result result) {
         this.result = result;
      }

      @SuppressWarnings("unchecked")
      @SubscribeEvent
      public void on(StructureEvent.StructureElementVisitedEvent e) {
         if (e.getWorld() == result.world) {
            result.visits.put(e.getX() + "," + e.getY() + "," + e.getZ(),
                  new Visit(e.getX(), e.getY(), e.getZ(), (IStructureElement<Object>)e.getElement()));
         }
      }
   }

   /** Every hatch and bus item registered by GregTech and its addons. */
   public static List<ItemStack> allHatches() {
      if (hatches == null) {
         List<ItemStack> list = new ArrayList<ItemStack>();
         Block machines = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
         for (int id = 0; machines != null && id < GregTechAPI.METATILEENTITIES.length; id++) {
            if (GregTechAPI.METATILEENTITIES[id] instanceof MTEHatch) {
               list.add(new ItemStack(machines, 1, id));
            }
         }
         hatches = list;
      }
      return hatches;
   }

   public static Result capture(int id, ItemStack trigger) {
      Result result = new Result();
      Listener listener = new Listener(result);
      try {
         BaseMetaTileEntity base = new BaseMetaTileEntity();
         base.setWorldObj(result.world);
         base.xCoord = base.yCoord = base.zCoord = 0;
         IMetaTileEntity mte = GregTechAPI.METATILEENTITIES[id].newMetaEntity(base);
         base.setMetaTileID((short)id);
         base.setMetaTileEntity(mte);
         mte.setBaseMetaTileEntity(base);
         base.setFrontFacing(ForgeDirection.NORTH);
         result.base = base;
         result.controller = mte;
         if (!(mte instanceof IConstructable)) {
            result.error = "not constructable";
            return result;
         }
         MinecraftForge.EVENT_BUS.register(listener);
         StructureLibAPI.enableInstrument(MbCapture.class);
         try {
            ((IConstructable)mte).construct(trigger, false);
         } finally {
            StructureLibAPI.disableInstrument();
            MinecraftForge.EVENT_BUS.unregister(listener);
         }
         Block controllerBlock = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
         result.world.setBlock(0, 0, 0, controllerBlock, 0, 2);
         result.world.setTileEntity(0, 0, 0, base);
         findSlots(result, trigger);
         fillBareMachines(result, trigger);
      } catch (Throwable t) {
         result.error = t.getClass().getSimpleName() + " " + t.getMessage();
      }
      return result;
   }

   private static final String[] PROBES = {"MTEHatchInput", "MTEHatchOutput", "MTEHatchInputBus", "MTEHatchOutputBus",
         "MTEHatchEnergy", "MTEHatchDynamo", "MTEHatchMaintenance", "MTEHatchMuffler", "MTEHatchDataAccess"};

   private static boolean has(List<ItemStack> list, Class<?> kind) {
      for (ItemStack s : list) {
         if (GregTechAPI.METATILEENTITIES[s.getItemDamage()].getClass() == kind) return true;
      }
      return false;
   }

   /**
    * Older hatch elements name no blocks. For those, stands a real hatch of each usual kind on the spot and lets the
    * element itself say whether it takes it.
    */
   private static void probe(Result result, Visit v, List<ItemStack> accepted) {
      MbWorld w = result.world;
      long key = MbModel.key(v.x, v.y, v.z);
      int[] block = w.blocks.get(key);
      int[] saved = block == null ? null : block.clone();
      net.minecraft.tileentity.TileEntity tile = w.tiles.get(key);
      Block machines = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
      try {
         w.setBlock(v.x, v.y, v.z, net.minecraft.init.Blocks.dirt, 0, 2);
         // An element that takes dirt takes anything: not a hatch spot.
         if (v.element.check(result.controller, w, v.x, v.y, v.z)) {
            return;
         }
         for (String kind : PROBES) {
            for (ItemStack hatch : allHatches()) {
               IMetaTileEntity proto = GregTechAPI.METATILEENTITIES[hatch.getItemDamage()];
               if (!proto.getClass().getSimpleName().equals(kind)) continue;
               if (has(accepted, proto.getClass())) break;
               BaseMetaTileEntity base = new BaseMetaTileEntity();
               base.setWorldObj(w);
               base.xCoord = v.x;
               base.yCoord = v.y;
               base.zCoord = v.z;
               IMetaTileEntity mte = proto.newMetaEntity(base);
               base.setMetaTileID((short)hatch.getItemDamage());
               base.setMetaTileEntity(mte);
               mte.setBaseMetaTileEntity(base);
               w.setBlock(v.x, v.y, v.z, machines, 0, 2);
               w.setTileEntity(v.x, v.y, v.z, base);
               if (v.element.check(result.controller, w, v.x, v.y, v.z)) {
                  for (ItemStack same : allHatches()) {
                     if (GregTechAPI.METATILEENTITIES[same.getItemDamage()].getClass() == proto.getClass()) accepted.add(same);
                  }
               }
               break;
            }
         }
      } catch (Throwable t) {
         // The element cannot be asked outside a real world: leave the spot without hatches.
      } finally {
         w.blocks.remove(key);
         w.tiles.remove(key);
         if (saved != null) w.blocks.put(key, saved);
         if (tile != null) w.tiles.put(key, tile);
      }
   }

   /** A part that is itself a GregTech machine (a chest inside the structure) comes without its tile: finds which one fits. */
   private static void fillBareMachines(Result result, ItemStack trigger) {
      Block machines = (Block)Block.blockRegistry.getObject("gregtech:gt.blockmachines");
      AutoPlaceEnvironment env = AutoPlaceEnvironment.fromLegacy(null, null, (IChatComponent message) -> {
      });
      for (Visit v : result.visits.values()) {
         if (result.world.getBlock(v.x, v.y, v.z) != machines || result.world.getTileEntity(v.x, v.y, v.z) != null) continue;
         try {
            IStructureElement.BlocksToPlace blocks = v.element.getBlocksToPlace(result.controller, result.world, v.x, v.y, v.z, trigger, env);
            Predicate<ItemStack> allowed = blocks == null ? null : blocks.getPredicate();
            for (int id = 1; allowed != null && id < GregTechAPI.METATILEENTITIES.length; id++) {
               IMetaTileEntity proto = GregTechAPI.METATILEENTITIES[id];
               if (proto == null || !allowed.test(new ItemStack(machines, 1, id))) continue;
               BaseMetaTileEntity base = new BaseMetaTileEntity();
               base.setWorldObj(result.world);
               base.xCoord = v.x;
               base.yCoord = v.y;
               base.zCoord = v.z;
               IMetaTileEntity mte = proto.newMetaEntity(base);
               base.setMetaTileID((short)id);
               base.setMetaTileEntity(mte);
               mte.setBaseMetaTileEntity(base);
               result.world.setTileEntity(v.x, v.y, v.z, base);
               break;
            }
         } catch (Throwable t) {
            // Shown as a plain machine block.
         }
      }
   }

   private static void findSlots(Result result, ItemStack trigger) {
      AutoPlaceEnvironment env = AutoPlaceEnvironment.fromLegacy(null, null, (IChatComponent message) -> {
      });
      // The same element object repeats over many positions: test its predicate once.
      Map<IStructureElement<Object>, List<ItemStack>> cache = new java.util.IdentityHashMap<IStructureElement<Object>, List<ItemStack>>();
      for (Map.Entry<String, Visit> entry : result.visits.entrySet()) {
         Visit v = entry.getValue();
         if (v.x == 0 && v.y == 0 && v.z == 0) {
            continue;
         }
         List<ItemStack> accepted = cache.get(v.element);
         if (accepted == null) {
            accepted = new ArrayList<ItemStack>();
            try {
               IStructureElement.BlocksToPlace blocks = v.element.getBlocksToPlace(result.controller, result.world, v.x, v.y, v.z, trigger, env);
               Predicate<ItemStack> allowed = blocks == null ? null : blocks.getPredicate();
               if (allowed != null) {
                  for (ItemStack hatch : allHatches()) {
                     if (allowed.test(hatch)) {
                        accepted.add(hatch);
                     }
                  }
               }
            } catch (Throwable t) {
               result.error = "slot " + entry.getKey() + ": " + t.getClass().getSimpleName();
            }
            probe(result, v, accepted);
            cache.put(v.element, accepted);
         }
         if (!accepted.isEmpty()) {
            result.slots.put(entry.getKey(), accepted);
         }
      }
   }
}
