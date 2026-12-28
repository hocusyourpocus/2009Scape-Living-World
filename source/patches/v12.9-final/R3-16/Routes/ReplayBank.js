/* Use the installed code to issue a route. Only the moving actor, clock
   and available budget are stand-ins. The game validates each endpoint. */
var L=Java.type("core.game.world.map.Location");
var RM=Java.type("core.game.world.map.RegionManager");
var engine=Java.type("core.game.world.map.path.Pathfinder");
var hunterMetrics126={walk:0},age=0;
function path(){return true}
function check(x,msg){if(!x)throw Error(msg)}
var PF={find:function(from,to){
 var nativePath=engine.find(from,to);
 return {
  getPoints:function(){return nativePath.getPoints()},
  isSuccessful:function(){return nativePath.isSuccessful()},
  walk:function(b){
   var end=nativePath.getPoints().peekLast();
   check(b.at.equals(from)&&nativePath.isSuccessful()&&end.getX()===to.getX()&&end.getY()===to.getY(),"Inexact endpoint");
   b.at=to;
  }
 };
}};
var bank=[27663,3381,3269,0];
var target=new L(bank[1],bank[2],0);
function simulate(x,y){
 var start=new L(x,y,0),q={hasPath:function(){return false}};
 var b={at:start,getLocation:function(){return this.at},getWalkingQueue:function(){return q}};
 var v={b:b};
 var t={bank:bank,route:hunterBankRoute126(b,bank),routeIndex:0};
 check(t.route&&t.route.length>0,"no route");
 var legs=0;
 function follow(){
  while(hunterBankFollow126(v,t)){age+=12;check(++legs<150,"stalled");}
 }
 follow();
 check(dist(b.at,target)===1,"not adjacent to bank: "+b.at);
 check(b.at.getX()===3381&&b.at.getY()===3268,"wrong side");
 t.route.reverse();t.routeIndex=0;t.returning=true;follow();
 if(!b.at.equals(start))hunterWalk126(v,start);
 check(b.at.equals(start),"did not return");
 print("PASS selected route "+x+","+y+" to bank and back. Follow calls "+legs);
}
check(hunterBankPathIds126.LUMBRIDGE_ARENA===27663,"wrong bank id");
simulate(3228,3220);simulate(3231,3223);simulate(3223,3215);simulate(3226,3222);
check(hunterMetrics126.walk>200,"too few native movements");
print("PASS bank replay movements "+hunterMetrics126.walk);
