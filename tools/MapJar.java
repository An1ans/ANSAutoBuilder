import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
import java.nio.file.*;
class MapJar extends Remapper {
 Map<String,String> names=new HashMap<>();
 public String map(String s){return names.getOrDefault(s,s);}
 public String mapFieldName(String c,String n,String d){return names.getOrDefault(c+"/"+n,n);}
 public String mapMethodName(String c,String n,String d){return names.getOrDefault(c+"/"+n+d,n);}
 public static void main(String[] args)throws Exception{
  MapJar mapping=new MapJar();
  for(String line:Files.readAllLines(Paths.get(args[0]))){
   String[] p=line.split(" ");
   if(p[0].equals("CL:"))mapping.names.put(p[1],p[2]);
   else if(p[0].equals("FD:"))mapping.names.put(p[1],p[2].substring(p[2].lastIndexOf('/')+1));
   else if(p[0].equals("MD:"))mapping.names.put(p[1]+p[2],p[3].substring(p[3].lastIndexOf('/')+1));
  }
  try(ZipOutputStream out=new ZipOutputStream(new FileOutputStream("srg.jar"))){
   Set<String> seen=new HashSet<>();
   for(int i=1;i<args.length;i++){
    ZipFile z=new ZipFile(args[i]);
    for(ZipEntry e:Collections.list(z.entries())){
     if(!e.getName().endsWith(".class"))continue;
     ClassReader cr=new ClassReader(z.getInputStream(e));
     String name=mapping.map(cr.getClassName());
     if(!seen.add(name))continue;
     ClassWriter cw=new ClassWriter(0);
     if (name.equals("net/minecraft/block/Block")) cw.visitMethod(Opcodes.ACC_PUBLIC,"hasTileEntity","(I)Z",null,null).visitEnd();
     cr.accept(new ClassRemapper(new ClassVisitor(Opcodes.ASM9,cw){
      public void visitInnerClass(String n,String o,String i,int a){if(!n.startsWith("net/minecraft/"))super.visitInnerClass(n,o,i,a);}
      public FieldVisitor visitField(int a,String n,String d,String s,Object v){
       if(n.equals("field_146120_f")||n.equals("field_146121_g"))a=Opcodes.ACC_PUBLIC;
       return super.visitField(a,n,d,s,v);
      }
     },mapping),ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG);
     out.putNextEntry(new ZipEntry(name+".class"));out.write(cw.toByteArray());
    }
   }
  }
 }
}



