change(' option21(v,1641,4704,29460,0,24)',""" if(move5(v,new L(1640,4704,0),0))trigger21(v,1641,4704,29460,'climb-over',12)""")
change('function field21(v){',"""function trigger21(v,x,y,id,name,wait){
 var b=v.b,o=RM2.getObject(0,x,y,id),f=IL6.get(id,1,name)
 if(!o||!f||!o.isActive()||!o.isRenderable()||distanceLoc(o.getLocation(),b.getLocation())>1)return
 if(b.getLocks().isMovementLocked()||b.getLocks().isInteractionLocked()||b.isTeleporting()||b.getWalkingQueue().hasPath())return
 f.invoke(b,o);v.next=step5+wait
}
function field21(v){""")
change(' option21(v,t[0],t[1],16517,0,22);return false',""" var pre=r<=3?[t[0]+1,t[1]+1]:r===4?[t[0]-1,t[1]+1]:r===5?[t[0]+1,t[1]+1]:[t[0]+1,t[1]-1]
 if(move5(v,new L(pre[0],pre[1],0),0))trigger21(v,t[0],t[1],16517,'pass',20)
 return false""")

