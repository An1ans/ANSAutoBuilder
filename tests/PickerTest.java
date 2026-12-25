package com.ans.aistudio.core;
import java.nio.file.*;
public class PickerTest {
 static void is(boolean want,String id,String cls,boolean full,boolean tile){ if(BuildingBlocks.allowed(id,cls,full,tile)!=want) throw new AssertionError(id+" "+want); }
 public static void main(String[] args) throws Exception {
  is(true,"minecraft:stone","net.minecraft.block.blockstone",true,false);
  is(true,"minecraft:oak_stairs","net.minecraft.block.blockstairs",false,false);
  is(true,"minecraft:glass_pane","net.minecraft.block.blockpane",false,false);
  is(true,"minecraft:wooden_door","net.minecraft.block.blockdoor",false,false);
  is(true,"ArchitectureCraft:shape","gcewing.architecture.blockshape",false,true);
  is(true,"chisel:marble","team.chisel.block.blockcarvable",true,false);
  is(false,"minecraft:sapling","net.minecraft.block.blocksapling",false,false);
  is(false,"minecraft:tallgrass","net.minecraft.block.blocktallgrass",false,false);
  is(false,"Automagy:blockHourglass","tuhljin.automagy.blocks.blockhourglass",false,true);
  is(false,"minecraft:furnace","net.minecraft.block.blockfurnace",true,true);
  is(false,"minecraft:fire","blockfire",false,false);
  is(false,"bartworks:bw.blockores.01","bwmetageneratedores",true,false);
  is(true,"gregtech:gt.blockfirebricks","blockcasings",true,false);
  Path d=Files.createTempDirectory(Paths.get("."),"marks-"),f=d.resolve("bookmarks.txt");
  Bookmarks b=new Bookmarks(f); b.toggle(b.blocks,"minecraft:stone:1"); b.toggle(b.mods,"chisel"); b.toggle(b.mods,"gregtech"); b.toggle(b.mods,"gregtech");
  b=new Bookmarks(f);
  if(!b.blocks.contains("minecraft:stone:1")||!b.mods.contains("chisel")||b.mods.size()!=1) throw new AssertionError(b.blocks+" "+b.mods);
  Files.delete(f); Files.delete(d);
  System.out.println("building filter and bookmarks OK");
 }
}
