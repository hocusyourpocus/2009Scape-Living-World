function cap(){
var p=new L(3046,4696,3)
for(var a=3041;a<=3048;a++)for(var c=4693;c<=4700;c++){
var l=new L(a,c,3),o=RM.getObject(l)
if(leg(p,l)>-1||o&&[10851,10855,10856].indexOf(o.getId())>=0)print('CAP',a,c,leg(p,l),RM.getClippingFlag(l).toString(16),o?o.getId():0,RM.isLandscape(l))
}
for(var n=0;n<steps.length;n++)print('FLAG',n,RM.getClippingFlag(launch(steps[n])).toString(16),RM.isLandscape(launch(steps[n])))
}
cap()
