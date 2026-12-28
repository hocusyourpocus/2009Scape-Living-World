(function(){
 var qp=J('core.net.packet.PacketProcessor'),send=qp.class.getDeclaredMethod('processSceneryAction',Java.to([sa110.class],'java.lang.Class[]'));send.setAccessible(true)
 var af=J('core.game.node.entity.player.Player').class.getDeclaredField('artificial');af.setAccessible(true)
 function enter(l){var p=new AI(l);p.setAttribute('tutorial:complete',true);p.setAttribute('tutorial:stage',1000);p.getSkills().setLifepoints(95);p.tick();p.reset();af.setBoolean(p,false);return p}
 function step(p,n){for(var h=0;h<n;h++){GW.setTicks(GW.getTicks()+1);GW.getPulser().updateAll();p.tick();p.reset()}}
 function sid(o){return o?o.getId():-1}
 var defSet=[[3490,4575,6],[11008,1578,1],[12805,1980,3],[9390,-1,0],[21303,-1,0],[4304,-1,0]],res=[]
 for each(var sr in defSet){
 var base=sr[0],vb=sr[1],last=sr[2],entry=report.filter(function(t){return t.a.base===base})[0],a=entry.a,tiles=entry.tiles.filter(function(u){return !!u.inbound})
 for(var ix=0;ix<=last;ix++){
 var t=tiles[0],p=enter(spot(t.x,t.y,a.z)),obj=RM.getObject(a.z,a.x,a.y,base),opt=1
 if(vb>=0)API.setVarbit(p,vb,ix,true)
 var child=obj.getChild(p),name=child?String(child.getName()):null,options=act(child)
 var sm=options.match(/([0-4])=Smelt/i)
 if(sm)opt=+sm[1]
 if(!sm){
  var w=SD.forId(base).getChildrenIds()
  if(w&&w.length>=2){
   var d=SD.forId(w[w.length-2]),opts=Java.from(d.getOptions()||[]);for(var i=0;i<opts.length;i++)if(opts[i]&&/^smelt/i.test(String(opts[i])))opt=i
  }
 }
 var e=''
 try{send.invoke(qp.INSTANCE,Java.to([new sa110(p,opt,base,a.x,a.y)],'java.lang.Object[]'))}catch(ex){e=String(ex.getCause())}
 step(p,7)
 var ui=p.getInterfaceManager(),result={base:base,plane:a.z,x:a.x,y:a.y,standX:t.x,standY:t.y,varbit:vb,state:ix,actual:vb>=0?API.getVarbit(p,vb):-1,child:sid(child),options:options,optionIndex:opt,box:sid(ui.getChatbox()),main:sid(ui.getOpened()),name:name,exception:e,actorResult:String(p.getLocation())}
 res.push(result)
 print('CHECKCOND',base,ix,sid(child),options,opt,result.box,result.main,name,e,result.actorResult)
 p.getDialogueInterpreter().close();p.getInterfaceManager().close();p.getInterfaceManager().closeChatbox();af.setBoolean(p,true)
 }
 }
 save('conditions.json',res)
})()
