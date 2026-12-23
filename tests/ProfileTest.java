package com.ans.aistudio.gui;
import java.nio.file.*;
public class ProfileTest {
 public static void main(String[] args)throws Exception{
   Path p=Files.createTempDirectory(Paths.get("."),"profile").resolve("test.properties");
   PromptProfileLibrary lib=PromptProfileLibrary.read(p);
   lib.put(null,"Місто","Кам’яний фасад");
   lib.active="Місто"; lib.preset=39;
   lib.write(p);
   lib=PromptProfileLibrary.read(p);
   if(lib.preset!=39||!"Кам’яний фасад".equals(lib.chosen()))throw new AssertionError();
   System.out.println("profile OK");
 }
}
