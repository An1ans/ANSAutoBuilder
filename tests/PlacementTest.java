import com.ans.autobuilder.client.WorldPlacement;
public class PlacementTest {
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 public static void main(String[] args) {
  int n=0;
  int[][] sizes={{1,1},{2,5},{7,3},{16,16},{31,64}};
  double[][] spots={{0.5,0.5},{-10.95,3.05},{100.31,-7.69},{-0.01,-0.99}};
  // forward and right hand for south, west, north, east
  int[][] fwd={{0,1},{-1,0},{0,-1},{1,0}}, right={{-1,0},{0,-1},{1,0},{0,1}};
  float[] yaws={0,90,180,270};
  for(int f=0;f<4;f++){
   for(int k=-3;k<4;k++)for(int d:new int[]{-44,0,44})check(WorldPlacement.facing(yaws[f]+360*k+d)==f,"facing");
   for(int[] s:sizes)for(double[] p:spots)for(int mode=0;mode<3;mode++){
    int[] o=WorldPlacement.origin(mode,f,p[0],p[1],s[0],s[1]);
    double x1=o[0],x2=o[0]+s[0],z1=o[1],z2=o[1]+s[1];
    check(!(p[0]+.3>x1&&p[0]-.3<x2&&p[1]+.3>z1&&p[1]-.3<z2),"covers the player "+f+" "+mode);
    // distance from the body to the front side
    double gap=fwd[f][0]>0?x1-p[0]:fwd[f][0]<0?p[0]-x2:fwd[f][1]>0?z1-p[1]:p[1]-z2;
    check(gap>.299&&gap<1.301,"gap "+gap);
    boolean ax=right[f][0]!=0;
    int cell=(int)Math.floor(ax?p[0]:p[1]), lo=ax?o[0]:o[1], hi=lo+(ax?s[0]:s[1])-1, sign=right[f][0]+right[f][1];
    if(mode==WorldPlacement.CENTER)check(Math.abs((lo+hi+1)/2.0-(ax?p[0]:p[1]))<=.5001,"centre");
    else check(cell==((mode==WorldPlacement.RIGHT)==(sign>0)?hi:lo),"corner "+f+" "+mode);
    n++;
   }
  }
  System.out.println("Placement OK: "+n);
 }
}
