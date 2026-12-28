var s=String(readFully('adjusted19.js'))
eval(s.slice(s.indexOf('var spec='),s.indexOf('var config='))+'\n'+s.slice(s.indexOf(' var nativeItems='),s.indexOf(' function validNum(n)')))
var ids={}
function use(id){if(+id)ids[id]=true}
Object.keys(nativeItems).forEach(function(k){use(nativeItems[k])})
cart.forEach(use)
merchant.forEach(function(j){j.forEach(use)})
jobs.forEach(function(j){use(j[1]);Object.keys(j[3]).forEach(use)})
var last={frontier:{event:{mode:1}}},max=Math.max,floor=Math.floor,cases=0,bugs=0
var text=s.slice(s.indexOf("  var cost=r.kind==='cart'?"),s.indexOf("units=held(r,id),cash=Number(r.w.cash||0)"))
if(text.slice(-1)!==',')throw Error('price body')
var got=new Function('r','base','trust',text.slice(0,-1)+'; return [cost,bid]')
function check(id,b,kind,trust,mode){
 last.frontier.event.mode=mode
 var q=got({kind:kind},b,trust),mult=kind==='cart'?(mode===5?100:115):(trust>=6?100:110)
 var result=Math.floor((mult*b+99)/100)
 if(q[0]!==result||q[1]!==Math.max(1,Math.floor(4*b/5)))throw Error(id+' price '+b+' got '+q)
 cases++
}
Object.keys(ids).forEach(function(id){
 var b=spec[id][0],old=Math.ceil(b*1.1),newPrice=Math.floor((b*110+99)/100)
 if(old!==newPrice){print('FIX',id,b,old,newPrice);bugs++}
 ;[b,1,2,5,10,20,39,10001,1500003].forEach(function(value){check(id,value,'town',0,0);check(id,value,'town',6,0);check(id,value,'cart',0,1);check(id,value,'cart',0,5)})
})
if(bugs!==6||Object.keys(ids).length!==44)throw Error('bad count')
print('PASS',cases,'prices using V10.1 arithmetic on',Object.keys(ids).length,'items')
