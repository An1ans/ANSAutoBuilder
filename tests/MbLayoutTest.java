import com.ans.autobuilder.client.mb.MbLayout;
import com.ans.autobuilder.client.mb.MbModel;

/** Layout math on models without blocks, so no Minecraft bootstrap is needed. */
public class MbLayoutTest {
 public static void main(String[] args) {
  MbModel cube=new MbModel();
  for(int x=0;x<3;x++)for(int y=0;y<3;y++)for(int z=0;z<3;z++)
   if(x!=1||y!=1||z!=1)cube.put(new MbModel.Cell(x,y,z,null,0,-1));
  cube.put(new MbModel.Cell(0,1,1,null,0,7));

  MbModel shared=MbLayout.wallShare(cube,4,0);
  check(shared.size()[0]==9 && shared.cells.size()==4*26-3*9, "shared walls counted once");
  check(shared.get(2,1,1).mteId==7 && hatches(shared)==4, "hatch beats casing on a shared wall");
  check(MbLayout.line(cube,3,1).cells.size()==3*26, "line keeps every block");

  MbModel turned=MbLayout.rotate(cube,1);
  check(turned.facing==5 && turned.get(1,1,0).mteId==7, "west face turns north, front turns east");
  MbModel back=MbLayout.rotate(turned,3);
  check(back.facing==2 && back.cells.size()==26 && back.get(0,1,1).mteId==7, "four turns are identity");

  check(MbLayout.outward(cube,cube.get(0,1,1))==4, "hatch faces out of its wall");
  MbModel pair=MbLayout.mirrorPair(cube,0);
  check(pair.get(5,1,1).mteId==7 && pair.cells.size()==52, "mirror");
  check(cube.cells.size()==26, "input untouched");
  System.out.println("MbLayout OK");
 }
 static int hatches(MbModel m){int n=0;for(MbModel.Cell c:m.cells.values())if(c.mteId>=0)n++;return n;}
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
}
