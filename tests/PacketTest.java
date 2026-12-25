import com.ans.autobuilder.network.*;
import io.netty.buffer.*;
public class PacketTest {
 public static void main(String[] args) {
  for(int i=0;i<=5;i++) {
   ByteBuf b=Unpooled.buffer();
   new PacketTaskAction(i,"project").toBytes(b);
   PacketTaskAction t=new PacketTaskAction();
   t.fromBytes(b);
   if(t.action!=i || !"project".equals(t.taskId)) throw new AssertionError();
  }
  for(int i:new int[]{-1,6,1000}) {
   ByteBuf b=Unpooled.buffer();
   new PacketTaskAction(i,"project").toBytes(b);
   try {new PacketTaskAction().fromBytes(b);throw new AssertionError();} catch(IllegalArgumentException expected){}
  }
  for(boolean quota:new boolean[]{false,true}){
   ByteBuf b=Unpooled.buffer();
   new PacketPublicListRequest(quota).toBytes(b);
   PacketPublicListRequest r=new PacketPublicListRequest();
   r.fromBytes(b);
   if(r.quota!=quota) throw new AssertionError();
  }
  System.out.println("packet tests OK");
 }
}
