package com.ans.autobuilder.server;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class JournalTest {
 public static void main(String[] args) throws Exception {
    File dir=Files.createTempDirectory(Paths.get("."),"test-").toFile();
    DraftJournal journal=new DraftJournal(dir,"abc:1");
    BitSet locked=new BitSet(); locked.set(1);
    LiveGrid grid=new LiveGrid(2,2,2,new int[8],locked,8);
    grid.journal=journal;
    grid.set(0,0,0,0,16);
    grid.set(1,1,1,1,32);
    for(int[] bad:new int[][]{{0,0,0,0},{2,1,0,0},{2,2,0,0}}) {
       try {grid.set(bad[0],bad[1],bad[2],bad[3],0);throw new AssertionError();} catch(IOException expected){}
    }
    Files.write(dir.listFiles()[0].toPath(),new byte[]{12},StandardOpenOption.APPEND);
    LiveGrid restored=new LiveGrid(2,2,2,new int[8],locked,8);
    journal.restore(restored);
    if(restored.version()!=2 || !Arrays.equals(grid.copy(),restored.copy()))throw new AssertionError();
    journal.committed();
    if(dir.listFiles().length!=0)throw new AssertionError();
    System.out.println("journal OK");
 }
}
