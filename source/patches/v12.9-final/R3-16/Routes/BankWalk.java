import core.game.world.map.Location;
import core.game.world.map.path.Pathfinder;
import lw4.server.StudyWalk16;
import java.util.*;
public class BankWalk {
 static void exact(Location p,Location q){
  if(p.equals(q))return;
  var route=Pathfinder.find(p,q);var end=route.getPoints().peekLast();
  if(!route.isSuccessful()||end==null||end.getX()!=q.getX()||end.getY()!=q.getY()||Math.max(Math.abs(p.getX()-q.getX()),Math.abs(p.getY()-q.getY()))>32)throw new AssertionError(p+" to "+q);
 }
 public static void main(String[] a)throws Throwable{
  GridTest.init(a[0]);
  StudyWalk16 s=new StudyWalk16();
  while(!s.warm()){}
  Location from=Location.create(3228,3220,0),other=Location.create(3231,3223,0),loc=from;
  Location bank=Location.create(3381,3268,0);
  var trip=s.plan(from.getX(),from.getY(),bank.getX(),bank.getY());
  if(trip==null)throw new AssertionError("unreachable");
  exact(other,from);exact(from,other);
  var out=new ArrayList<String>();
  int hops=0;
  for(;;){
    int x=loc.getX(),y=loc.getY();
    out.add("["+x+","+y+",0]");
    if(loc.equals(bank))break;
    Location to=trip.ahead(x,y,1);
    if(to==null||++hops>=45)throw new AssertionError("bank route");
    exact(loc,to);exact(to,loc);loc=to;
  }
  System.out.println(out.toString().replace(" ",""));
  System.out.println("PASS "+hops+" exact ground hops each way plus second anchor, "+trip.length()+" path tiles");
 }
}
