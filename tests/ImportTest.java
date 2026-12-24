package com.ans.aistudio.gui;
import java.nio.file.*;
public class ImportTest {
 public static void main(String[] args) throws Exception {
  Path temp=Files.createTempDirectory(Paths.get("."),"import-");
  BundledSchematics.install(temp);
  BundledSchematics.install(temp);
  long n=Files.list(temp).filter(p->p.toString().endsWith(".schematic")).count();
  if(n!=347) throw new AssertionError(n);
  System.out.println("347 installed; repeat OK");
 }
}
