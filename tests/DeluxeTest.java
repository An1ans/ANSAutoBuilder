import com.ans.autobuilder.network.*;
import io.netty.buffer.*;
public class DeluxeTest {
 public static void main(String[] args) {
  for(boolean enabled:new boolean[]{false,true,false}) {
    ByteBuf buf=Unpooled.buffer();
    new PacketSyncBoundKey(false,0L,enabled,8).toBytes(buf);
    PacketSyncBoundKey received=new PacketSyncBoundKey();
    received.fromBytes(buf);
    new PacketSyncBoundKey.Handler().onMessage(received,null);
    if(ClientStatusCache.hasDeluxeStatus!=enabled || ClientStatusCache.normalBuildRadius!=8)throw new AssertionError();
  }
  System.out.println("Deluxe sync OK");
 }
}
