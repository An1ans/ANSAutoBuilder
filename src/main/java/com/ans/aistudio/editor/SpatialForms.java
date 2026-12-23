package com.ans.aistudio.editor;
import com.ans.aistudio.core.*;

final class SpatialForms {
   static boolean inside(int kind,int variant,double x,double y,double z){
      if(Math.abs(y)>1 || Math.abs(x)>1 || Math.abs(z)>1)return false;
      double r=Math.hypot(x,z), a=Math.atan2(z,x);
      double twist=variant==3?y*2.4:0;
      if(variant==1)z*=1.48;
      if(variant==2)r*=1+.12*Math.sin(7*a+4*y);
      if(variant==3){double u=x;x=u*Math.cos(twist)-z*Math.sin(twist);z=u*Math.sin(twist)+z*Math.cos(twist);}
      double t=(y+1)*.5;
      if(variant==1)r=Math.hypot(x,z);
      if(variant==3)r*=1+.13*Math.sin(a*4+5*y);
      double angle=a+y*(1.5+variant*.6);
      switch(kind){
         case 0:return r*Math.max(Math.abs(Math.sin(angle)),Math.abs(Math.cos(angle)))<.63;
         case 1:return r*r+t*t<=.91+.09*Math.cos((8+variant*2)*a);
         case 2:return r*r<.20+y*y*(.58+variant*.06);
         case 3:return r<.72+.26*Math.cos((5+variant)*a+twist);
         case 4:return r<.23+.76*Math.pow(t,1.2+variant*.6);
         case 5:return Math.max(Math.abs(x),Math.abs(z))<=1-Math.floor(t*(5+variant))/(6+variant);
         case 6:return t<.65+.24*Math.sin(x*(4+variant))*Math.cos(z*3)&&Math.abs(z)<.96;
         case 7:return Math.hypot(r-.65,.58*Math.sin(a-y*Math.PI*(1+variant*.5)))<.25;
         case 8:return Math.pow(r-.64,2)+.12*y*y<.105+.02*Math.cos((4+variant)*a);
         default:return x*x+t*t<1 && Math.abs(z)<.98-.08*variant;
      }
   }
   static StudioDocument generate(AdvancedGenerators.Params p,int kind){
      int w=Math.max(5,Math.min(96,p.width)),h=Math.max(3,Math.min(64,p.height)),l=Math.max(5,Math.min(96,p.length));
      StudioDocument doc=new StudioDocument(p.type.label,w,h,l);
      int thick=Math.max(1,Math.min(6,p.thickness));
      boolean[][][] mask=new boolean[w][h][l];
      for(int x=0;x<w;x++)for(int y=0;y<h;y++)for(int z=0;z<l;z++)
         mask[x][y][z]=inside(kind,p.variant,(2*x+1.0)/w-1,(2*y+1.0)/h-1,(2*z+1.0)/l-1);
      for(int x=0;x<w;x++)for(int y=0;y<h;y++)for(int z=0;z<l;z++){
         if(!mask[x][y][z])continue;
         boolean edge=false;
         for(int d=1;d<=thick && !edge;d++)
            edge=x<d||x+d>=w||z<d||z+d>=l||y<d||y+d>=h||!mask[x-d][y][z]||!mask[x+d][y][z]||!mask[x][y-d][z]||!mask[x][y+d][z]||!mask[x][y][z-d]||!mask[x][y][z+d];
         if(!p.hollow||edge)doc.setBlockRaw(x,y,z,y%6==0 && p.secondary!=null && !p.secondary.isAir()?p.secondary:p.primary);
      }
      return doc;
   }
}
