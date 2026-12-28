package rt4;
import java.nio.charset.StandardCharsets;
import java.awt.Rectangle;
import java.util.Arrays;
import java.lang.reflect.Method;
import static rt4.V4ChatTest.*;

public class BridgeCheck {
 public static void main(String[] args)throws Exception{
  Class<?> server=Class.forName("lw4.server.ServerV4");
  Method packet=server.getDeclaredMethod("packet",int.class,String.class,boolean.class);
  Method concise=server.getDeclaredMethod("concise",String.class);
  packet.setAccessible(true);concise.setAccessible(true);
  V4.active=V4.paired=true;
  SoftwareRaster.setSize(new int[1024*768],1024,768);V4Pouch.anchor(551,9,152,152,true,false);
  for(int v:new int[]{0,1,1000,99999,100000,10000000,Integer.MAX_VALUE}){
   String msg=(String)packet.invoke(null,v,"OK",true);int old=Chat.size;
   Chat.add(-1,0,JagString.of(msg),null,JagString.EMPTY);check(V4.amount==v&&Chat.size==old,"snapshot");
   for(boolean expanded:new boolean[]{false,true}){
    V4.expanded=expanded;Mouse.lastMouseX=733;Mouse.lastMouseY=135;V4Layer.paint(765,503);
    check(V4.coin.contains(733,135)&&!V4.coin.contains(635,80),"target");
    check(SoftwareRaster.pixels[1024*135+733]!=0,"coin rendering");
   }
  }
  System.out.println("PASS D01 paired owner messages from zero to integer cap, collapsed and expanded, software overlay and bounds");
  try(V4SkillCache data=new V4SkillCache(args[0],10);V4SkillCache fonts=new V4SkillCache(args[0],13);V4SkillCache sprites=new V4SkillCache(args[0],8);V4SkillCache interfaces=new V4SkillCache(args[0],3)){
   WordPack.init(new HuffmanCodec(data.js.fetchFile(JagString.EMPTY,JagString.of("huffman"))));
   InterfaceList.init(fonts.js,sprites.js,interfaces.js,null);client.js5Archive13=fonts.js;client.js5Archive8=sprites.js;
   Component[] group=interfaces.components(137);font=group[58].method491(null);check(font!=null,"font");
   SoftwareRaster.setSize(pixels,600,512);
   for(int n:new int[]{79,80,81})for(String letter:new String[]{"W","a"}){
    String before=letter.repeat(n-1)+".";
    String sent=(String)concise.invoke(null,before);
    check(n<=80?sent.equals(before):sent.length()<=80&&sent.endsWith("."),"bot length");
    Buffer buffer=new Buffer(new byte[1024]);int encoded=WordPack.encode(buffer,JagString.of(sent));
    buffer.offset=0;int len=buffer.gsmarts();byte[] delivery=new byte[len];
    int used=WordPack.codec.decode(0,len,delivery,buffer.data,buffer.offset);
    String received=new String(delivery,StandardCharsets.ISO_8859_1);
    check(sent.equals(received)&&used+buffer.offset==encoded,"codec");
    int old=Chat.size;Chat.add(-1,2,JagString.of(received),null,JagString.of("Speaker"));
    check(Chat.size==old+1&&received.equals(Chat.messages[0].toString()),"single entry");
    for(int w:new int[]{512,390}){
     V4Text.view(0,0,w,334);V4Text.say(font,Chat.messages[0],w-1,15,0xffff00,0);
     check(V4Text.spoken.size()==1,"line missing");
     Rectangle r=V4Text.spoken.get(0);check(r.x>=0&&r.x+r.width<=w&&r.height<=35,"outside");
    }
    System.out.println("PASS F07 input="+n+" glyph="+letter+" compressed="+encoded+" bytes, restored="+received.length()+", one history entry and one caption");
   }
  }
  System.out.println("PASS "+checks+" cross-jar assertions. No network transport.");
 }
}
