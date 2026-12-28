package rt4;
import java.io.IOException;
public final class RegionCheck {
 static int tests;
 static void check(boolean condition){if(!condition)throw new AssertionError("Envelope "+tests);tests++;}
 static void expect(Packet p,int len,int expected)throws Exception{
  int off=p.offset;
  try{int n=V4Region.count(p,len);check(n==expected&&expected>0);}
  catch(IOException invalid){check(expected<0);}
  check(p.offset==off);
 }
 static void scene(Packet p,int end,int x,int y,int level){
  int i=end-7;byte[] b=p.data;
  b[i]=(byte)(128-level);b[i+1]=(byte)(x>>8);b[i+2]=(byte)x;b[i+3]=(byte)(y>>8);b[i+4]=(byte)(y+128);
 }
 public static void main(String[] args)throws Exception{
  Packet p=new Packet(512);
  for(int off:new int[]{0,3})for(int x=360;x<368;x++)for(int y=420;y<428;y++)for(int z=0;z<4;z++){
   p.offset=off;int records=0;
   for(int i=(x-6)/8;i<=(x+6)/8;i++)for(int j=(y-6)/8;j<=(y+6)/8;j++)records++;
   int end=off+9+records*16;
   scene(p,end,x,y,z);expect(p,end,records);
   expect(p,end-1,-1);expect(p,end+1,-1);
   scene(p,end,x,y,4);expect(p,end,-1);
   scene(p,end-16,x,y,z);expect(p,end-16,-1);
  }
  p.offset=0;for(int n:new int[]{-1,0,7,9,10,24,154,513,Integer.MAX_VALUE})expect(p,n,-1);
  System.out.println("PASS "+tests+" assertions across static 2x2, 2x3, 3x2, 3x3 envelopes, four planes, mismatched counts, size failures and cursor preservation.");
 }
}
