import com.ans.autobuilder.network.*;
import com.ans.autobuilder.config.ModConfig;
import io.netty.buffer.*;
public class ThemeTest {
 public static void main(String[] args){
  for(int i=-1;i<=10;i++){
   ModConfig.defaultTheme=i;
   ByteBuf b=Unpooled.buffer();
   new PacketSyncBoundKey(true,341L,false,7).toBytes(b);
   if(i<0)b.writerIndex(b.writerIndex()-1);
   PacketSyncBoundKey v=new PacketSyncBoundKey();v.fromBytes(b);
   new PacketSyncBoundKey.Handler().onMessage(v,null);
   if(PacketSyncBoundKey.serverTheme!=(i<0||i>9?9:i)||v.securityKey!=341L||v.normalRadius!=7||b.isReadable())throw new AssertionError();
  }
  System.out.println("10 theme IDs, legacy and invalid OK");
 }
}
