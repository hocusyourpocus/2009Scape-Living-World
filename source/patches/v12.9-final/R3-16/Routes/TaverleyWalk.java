import lw4.server.StudyWalk16;
public class TaverleyWalk {
 public static void main(String[] a)throws Throwable{
  GridTest.init(a[0]);
  var s=new StudyWalk16();
  while(!s.warm()){}
  int area=s.area(2844,3439);
  for(int[] d:new int[][]{{0,0},{0,1},{0,-1},{1,0},{-1,0}}){
   int x=2895+d[0],y=3444+d[1];
   if(s.area(x,y)!=area)continue;
   TravelChecks.travel(s,2844,3439,x,y);
   TravelChecks.travel(s,2649,3292,x,y);
   System.out.println("PASS "+TravelChecks.hops+" native endpoints. Static replay only.");
   return;
  }
  throw new AssertionError("Taverley not reachable");
 }
}
