import core.game.world.map.Location;
import core.game.world.map.path.Pathfinder;
import lw4.server.StudyWalk16;
public class TravelChecks {
 static int checks,hops,shorter;
 static void check(boolean ok,String message){
  if(!ok)throw new AssertionError(message);
  checks++;
 }
 static void travel(StudyWalk16 s,int x,int y,int tx,int ty){
  s.warm();
  StudyWalk16.Plan p=s.plan(x,y,tx,ty);
  check(p!=null,"planned "+x+","+y+" to "+tx+","+ty);
  int i=0;
  while(x!=tx||y!=ty){
   boolean ok=false;
   for(int retry=0;retry<=5;retry++){
    Location q=p.ahead(x,y,retry);
    check(q!=null&&q.getZ()==0,"waypoint");
    check(Math.max(Math.abs(q.getX()-x),Math.abs(q.getY()-y))<=38,"bounded");
    var route=Pathfinder.find(Location.create(x,y,0),q);
    var end=route.getPoints().peekLast();
    if(!route.isSuccessful()||end==null||end.getX()!=q.getX()||end.getY()!=q.getY()){shorter++;continue;}
    check(end.getX()!=x||end.getY()!=y,"makes progress");
    x=q.getX();y=q.getY();ok=true;hops++;break;
   }
   check(ok&&++i<=p.length(),"native hop "+x+","+y);
  }
  check(p.ahead(x,y,0)==null,"arrived");
  System.out.println("PASS exact native hops "+i+" to "+tx+","+ty+" ground path "+p.length());
 }
 public static void main(String[] a)throws Throwable{
  GridTest.init(a[0]);
  StudyWalk16 s=new StudyWalk16();
  check(!s.ready()&&s.plan(2326,3683,3222,3222)==null,"cold guard");
  int rounds=0;
  while(!s.warm())check(++rounds<800,"bounded warmup");
  check(s.ready()&&s.readErrors()==0,"survey");
  int land=s.area(2326,3683);
  check(land>0&&land==s.area(2314,3663),"colony");
  check(!s.reaches(land,3222,3222)&&!s.reaches(land,2328,3652),"disconnected destinations");
  check(s.plan(2326,3683,3222,3222)==null,"no imaginary shortcut");
  check(s.area(-1,0)==0&&!s.reaches(land,0,0)&&!s.reaches(0,3222,3222),"out of bounds");
  check(s.plan(3222,3222,3222,3222).length()==1,"already there");
  var q=s.plan(2326,3683,2314,3663);
  check(q!=null&&q.ahead(3222,3222,0)==null,"reject displaced actor");
  check(!s.canPlan()&&s.plan(2326,3683,2314,3663)==null,"budget");
  check(s.warm()&&s.canPlan(),"budget restored");
  travel(s,2326,3683,2314,3663);
  travel(s,3087,3495,3222,3222);
  travel(s,3222,3222,3087,3495);
  travel(s,3156,3442,3222,3222);
  travel(s,2900,3400,2605,3084);
  travel(s,2545,3100,2328,3652);
  System.out.println("PASS travel checks "+checks+" exact hops "+hops+" reduced steps "+shorter);
 }
}
