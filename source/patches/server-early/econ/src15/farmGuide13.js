// Route the Guide option on tree, spirit tree, fruit tree, bush, hop
// and jade vine patch forms to the Farming page used by the Stats tab.
;(function(){
 var bases=[7577,7578,7579,7580,7962,7963,7964,7965,8173,8174,8175,8176,8338,8382,8383,8388,8389,8390,8391,19147,27197,28919]
 var D=J('core.cache.def.impl.SceneryDefinition'), Stats=J('content.global.handlers.iface.tabs.StatsTabInterface$SkillConfig')
 var ids={},action=Java.to(['guide'],'java.lang.String[]'), cfg=Java.from(Stats.values()).filter(function(s){return s.getSkillID()===19})[0]
 if(!cfg)throw Error('No Farming skill tab')
 var H=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,n){
  if(!p||!n||!p.isActive()||p.inCombat()||p.isTeleporting()||distance(p,n)>8)return java.lang.Boolean.TRUE
  API6.openInterface(p,499)
  API6.setVarp(p,965,cfg.getConfigID(),false)
  p.setAttribute('skillMenu',java.lang.Integer.valueOf(cfg.getConfigID()))
  return java.lang.Boolean.TRUE
 }})
 function bind(id,base){
 if(id<0||ids[id])return
 var d=D.forId(id)
 if(!d||!base&&!Java.from(d.getOptions()||[]).some(function(a){return String(a).toLowerCase()==='guide'}))return
 ids[id]=true
 if(!IL6.get(id,1,'guide')&&!D.getOptionHandler(id,'guide'))IL6.add(id,1,action,new H())
 }
 bases.forEach(function(id){bind(id,true);var ids2=D.forId(id).getChildrenIds();if(ids2)Java.from(ids2).forEach(function(v){bind(v,false)})})
})()

