var Ap5=J(G5+'agility.pyramid.AgilityPyramidCourse'),course5=new Ap5()
function objects(x,y,X,Y,z){
 loadRegion(x,y);loadRegion(x,Y);loadRegion(X,y);loadRegion(X,Y)
 for(var a=x;a<=X;a++)for(var c=y;c<=Y;c++){
 var l=new L(a,c,z),o=RM.getObject(l);if(!o||!o.getLocation().equals(l))continue
 var id=o.getId(),opts=Java.from(o.getDefinition().getOptions()).filter(function(opt){return !!opt}).join('|')
 if(!opts)continue
 print('PYR',loc(l),id,String(o.getName()),opts,String(o.getDirection()),o.getDefinition().getSizeX(),o.getDefinition().getSizeY())
 }
}
for(var z=0;z<4;z++){objects(3340,2823,3377,2860,z);objects(3029,4684,3054,4707,z)}
