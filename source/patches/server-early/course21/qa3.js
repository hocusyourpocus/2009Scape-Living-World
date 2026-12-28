var centers=Java.from(disps5);centers.push(new L(2805,9590,3))
function tile(l){return RM.isLandscape(l)&&!(RM.getClippingFlag(l)&0x12c0100)}
function leg(s,t){if(distanceLoc(s,t)===0)return 0;var points=PF.find(s,t).getPoints();return points.size()&&points.peekLast().getX()===t.getX()&&points.peekLast().getY()===t.getY()?points.size():-1}
function start(i){var l=centers[i];return l.transform(1,0,0)}
for(var i=0;i<25;i++){
 var s=start(i),a=[i,'at',loc(s),tile(s),RM.getClippingFlag(s).toString(16)]
 for each(var dir in [1,5]){
 var j=i+dir;if(j>24||dir===1&&i%5===4)continue
 var t=start(j),list=[]
 for(var k=1;k<=10;k++){var l=centers[i].transform(dir===5?k:0,dir===1?k:0,0),o=RM.getObject(l);list.push((tile(l)?'+':'-')+(o?o.getId():'.'))}
 a.push('to',j,leg(s,t),list.join('/'))
 }
 print('LEG',a.join(' '))
}
for(var a=2803;a<=2807;a++)for(var c=9588;c<=9592;c++){var l=new L(a,c,3);print('tile',a,c,tile(l),RM.getClippingFlag(l).toString(16))}
for each(var m in Java.from(Player5.class.getMethods()))if(String(m.getName()).match(/lock|hurt|forceWalk/i))print(m)
