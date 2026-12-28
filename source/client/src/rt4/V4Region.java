package rt4;
import java.io.IOException;

/** Validate a static scene envelope before changing game state or replacing any region arrays.
 * The packet has a 2-byte scene coordinate, n 16-byte records and 7 bytes of scene metadata.
 * Leave all record payloads to the existing client. */
public final class V4Region {
 private static final boolean TRACE=Boolean.getBoolean("livingworld.qa.regions");
 private V4Region(){}
 static int rejected,accepted;
 static int span(int zone){return (zone+6)/8-(zone-6)/8+1;}
 static IOException bad(String reason){
  rejected++;
  if(TRACE)System.err.println("V4 region refused "+reason+" bytes="+Protocol.length);
  return new IOException("Incomplete region update. "+reason);
 }
 public static void header()throws IOException{
  int n=Protocol.length;
  if(n<0||n>Protocol.inboundBuffer.data.length)throw bad("invalid initial size");
 }
 static int count(Packet in,int length)throws IOException{
  int offset=in.offset,bytes=length-offset;
  if(offset<0||length>in.data.length||length<offset||bytes<25||bytes>153||(bytes-9)%16!=0)throw bad("invalid scene length");
  int actual=(bytes-9)/16;
  int zx,zy,level;
  try{
   in.offset=length-7;
   level=in.g1sub();zx=in.g2();zy=in.g2add();
  }finally{in.offset=offset;}
  int expected=span(zx)*span(zy);
  if(level>3||expected!=actual)throw bad("inconsistent scene coordinates");
  return expected;
 }
 public static void checkLogin()throws IOException{
  int n=count(Protocol.inboundBuffer,Protocol.length);
  if(TRACE)System.out.println("V4 login scene accepted records="+n+" opcode="+Protocol.opcode);
  accepted++;
 }
 public static void checkUpdate(boolean dynamic)throws IOException{
  if(!dynamic)count(Protocol.inboundBuffer,Protocol.length);
 }
}
