package com.ans.aistudio.editor;
import java.util.*;
public class FormsTest {
 public static void main(String[] args){
   if(AdvancedGenerators.GenType.values().length!=59)throw new AssertionError();
   Set<BitSet> shapes=new HashSet<>();
   for(int k=0;k<10;k++)for(int v=0;v<4;v++){
     BitSet mask=new BitSet();
     for(int i=0;i<21*14*21;i++){
       if(SpatialForms.inside(k,v,(i%21-10)/10.5,(i/441-6.5)/7,(i/21%21-10)/10.5))mask.set(i);
     }
     if(mask.isEmpty()||!shapes.add(mask))System.out.println("duplicate or empty "+k+" "+v);
   }
   System.out.println("shape count "+shapes.size());
 }
}
