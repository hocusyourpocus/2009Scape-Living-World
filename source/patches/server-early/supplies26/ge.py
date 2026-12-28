from pathlib import Path
import json
def transform(s,stock):
 def edit(old,new):
  nonlocal s
  assert s.count(old)==1,(old,s.count(old))
  s=s.replace(old,new)
 ids=[int(x['id']) for x in stock]
 assert len(set(ids))==len(ids) and all(0<i<65536 and i!=995 for i in ids)
 edit('function readStock(){',"""// Singleplayer essentials. Never place an unlimited balance in the shared book.
var basics26=Object.create(null)
;"""+json.dumps(sorted(ids))+""".forEach(function(k){basics26[k]=true})
function ordinary26(o){return !o.getSell()&&basics26[o.getItemID()]&&!o.isBot()}
function readStock(){""")
 edit('Object.keys(spec).forEach(price);identities=', 'Object.keys(spec).forEach(price);Object.keys(basics26).forEach(price);identities=')
 edit('function reserveStock(id,need,v,a){','function reserveStock(id,need,v,a,endless){')
 edit('if(!S.settings.reserve||stock(id)>0||v.used>=a[2])return','if(endless||!S.settings.reserve||stock(id)>0||v.used>=a[2])return')
 edit('function pressure(offers){','function pressure(offers,quotes){')
 edit('var v=price(id),q=o.getAmountLeft(),bid=o.getOfferedValue()',"""var v=price(id),q=o.getAmountLeft(),bid=o.getOfferedValue()
 if(ordinary26(o)){
  quotes[id]=v.p
  if(bid>=v.p)q=min(q,stock(id))
 }""")
 edit('function clearOffer(o){','function clearOffer(o,quoted){')
 edit('if(ask<v.p)return\n unit=v.p',"""var supply=ordinary26(o)
 unit=supply?min(quoted||v.p,v.p):v.p
 if(ask<unit)return
 if(supply&&(o.getAmount()>floor(2147483647/ask)||o.getCompletedAmount()<0||o.getTotalCoinExchange()<0))return""")
 edit('reserveStock(id,room,v,a);q=min(room,stock(id))','reserveStock(id,room,v,a,supply);q=supply?room:min(room,stock(id))')
 edit("q=min(q,other.getAmountLeft())\n if(q<1)return", """// Ordinary stock retains its configured batch cap. The settlement routine
 // consumes both raw quantities, so keep the counteroffer exactly in sync.
 q=min(q,other.getAmountLeft(),other.getAmount())
 if(q<1)return
 other.setAmount(q)
 var delivered=supply?min(q,stock(id)):q,extra=q-delivered
""")
 edit("put(id,stock(id)+(sale?q:-q));S.gp+=(sale?-1:1)*unit*q","""// exchange() also updates the temporary bot offer row. Always restore
 // the true remainder even if the full purchase came from the fallback.
 put(id,stock(id)+(sale?q:-delivered));S.gp+=(sale?-1:1)*unit*delivered""")
 edit('else{commission(id,q,q*unit);v.buy+=q;S.ledger.sold+=q;S.ledger.received+=q*unit}',"""else{
  if(delivered>0){
   commission(id,delivered,delivered*unit);v.buy+=delivered
   S.ledger.sold+=delivered;S.ledger.received+=delivered*unit
  }
  if(extra>0){
   var e=S.ledger.supplies26||(S.ledger.supplies26={items:0,coins:0})
   e.items+=extra;e.coins+=extra*unit
  }
 }""")
 edit('pressure(offers)','var quotes26={};pressure(offers,quotes26)')
 edit('var it=offers.iterator()\n while(it.hasNext())clearOffer(it.next())',"""// Allow ordinary sellers and stock deliveries to settle before the
 // stand-by supply. Only active funded player buys can use this path.
 var it=offers.iterator(),backlog26=[]
 while(it.hasNext()){
  var next26=it.next()
  if(ordinary26(next26))backlog26.push(next26)
  else clearOffer(next26)
 }
 backlog26.forEach(function(buy){
  // Bound per-order work. Very large player orders continue next cycle.
  for(var n=0;n<8&&buy.isActive();n++){
   var remaining26=buy.getAmountLeft()
   clearOffer(buy,quotes26[buy.getItemID()])
   if(buy.getAmountLeft()>=remaining26)break
  }
 })""")
 edit("stock(id)===0?'waiting for stock':'queued'","ordinary26(o)?'normal restock':stock(id)===0?'waiting for stock':'queued'")
 edit("say('Item '+id+' - '+GE.getBotstockForId(id)+' in stock, '+GE.getRecommendedPrice(id,false)+' gp')","say('Item '+id+' - '+(basics26[id]?'unlimited supply':GE.getBotstockForId(id)+' in stock')+', '+GE.getRecommendedPrice(id,false)+' gp')")
 edit("if(spec[id])say('Emergency allowance left '","if(spec[id]&&!basics26[id])say('Emergency allowance left '")
 edit("Object.keys(spec).filter(function(k){return itemName(k).toLowerCase().indexOf(target)>=0})","Object.keys(spec).concat(Object.keys(basics26).filter(function(k){return !spec[k]})).filter(function(k){return itemName(k).toLowerCase().indexOf(target)>=0})")
 edit("last.items[k].p+' gp / '+stock(k)+' in stock'","last.items[k].p+' gp / '+(basics26[k]?'unlimited supply':stock(k)+' in stock')")
 edit("+' gp. '+stock(id)+' on the GE last I checked.'","+' gp. '+(basics26[id]?'Unlimited GE supply.':stock(id)+' on the GE last I checked.')")
 return s

