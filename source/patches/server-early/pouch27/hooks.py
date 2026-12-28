# Money flows in the local extension. Bank, staking, and player-to-player escrows stay physical.
rev('floor(inv.getAmount(995)/unit)','floor(purse27.available(s.p)/unit)')
rev("'In your inventory: '+inv.getAmount(995)+' gp, '","'Available: '+purse27.available(s.p)+' gp, '")
rev("var before=inv.getAmount(give),prior=inv.getAmount(get)","var before=buy?purse27.available(p):inv.getAmount(give),prior=inv.getAmount(get),funds27=purse27.snapshot(p)")
rev("if(before<amount||!validNum(prior+qty))","if(before<amount||(buy&&!validNum(prior+qty)))")
span("   if(!inv.remove(new Item(give,amount),false)","   w.cash=cash+",'''   if(buy){
    if(!purse27.take(p,sum,'Bot purchase')||inv.getMaximumAdd(new Item(get,qty))<qty||
       !inv.add(new Item(get,qty),false)||inv.getAmount(get)!==prior+qty)throw Error('bag')
   }else{
    if(!inv.remove(new Item(give,amount),false)||inv.getAmount(give)!==before-amount||
       !purse27.give(p,sum,'Bot sale'))throw Error('bag')
   }
''')
rev('if(stock0===undefined)delete h.o[h.k];else h.o[h.k]=stock0','if(stock0===undefined)delete h.o[h.k];else h.o[h.k]=stock0\n   purse27.restore(p,funds27)')
rev("if(!p.getInventory().remove(new Item(995,cost)))","if(!purse27.take(p,cost,'Hire servant'))")
rev("if(!p.getInventory().remove(new Item(995,fee)))","if(!purse27.take(p,fee,'Servant wages'))")
rev("if(inv.getAmount(995)<fee||inv.getAmount(id)<n)","if(purse27.available(p)<fee||inv.getAmount(id)<n)")
rev("if(!inv.remove(new Item(995,fee)))","if(!purse27.take(p,fee,'Sawmill'))")
rev("if(p.getInventory().getAmount(995)>2147483397)","if(p.getInventory().getAmount(995)>2147483397&&purse27.room(p)<250)")
rev('if(!add6(p,995,250))',"if(!purse27.give(p,250,'Delivery reward'))")
rev('var it=d.items[i],n=inv.getAmount(it[0])',"""var it=d.items[i],n=inv.getAmount(it[0])
   if(it[0]===995&&purse27.auto(p)){
    if(purse27.room(p)<it[1])return false
    if(2147483647-purse27.balance(p)<it[1]&&!n)slots++
    continue
   }""")
rev('var q=d.q,o=d.options,s=stage(p,o.key),inv=p.getInventory(),used=[]','var q=d.q,o=d.options,s=stage(p,o.key),inv=p.getInventory(),used=[],pre27=purse27.snapshot(p)')
rev('if(!inv.add(new Item(row[0],row[1]),false)||inv.getAmount(row[0])!==old+row[1]){',"""if(row[0]===995?!purse27.give(p,row[1],'Quest reward'):(!inv.add(new Item(row[0],row[1]),false)||inv.getAmount(row[0])!==old+row[1])){
     purse27.restore(p,pre27)""")
rev('if(q.getStage(p)!==100)undo(inv,used);throw e','if(q.getStage(p)!==100){purse27.restore(p,pre27);undo(inv,used)}throw e')
rev('var cost=[[10167,10],[1765,1],[1939,1],[995,50]]','var cost=[[10167,10],[1765,1],[1939,1]]')
rev('if(!hasAll(p,cost))return say(p,msg(p,25))',"if(!hasAll(p,cost)||purse27.available(p)<50)return say(p,msg(p,25))")
rev('if(trade(p,cost,[10171,10172,10171,10172]))',"if(trade(p,cost,[10171,10172,10171,10172],50))")
rev('function trade(p,req,out){','function trade(p,req,out,fee27){')
rev('out.forEach(function(id){if(!give(p,id))throw Error(\'no space\');given.push(id)})',"""out.forEach(function(id){if(!give(p,id))throw Error('no space');given.push(id)})
  if(fee27&&!purse27.take(p,fee27,'Disguises'))throw Error('payment failed')""")
rev('var item=new I(id,n),inv=p.getInventory()',"""if(id===995&&Java.type('core.game.system.MoneyPouch').give(p,n,'Random event')){s.reward=id;s.qty=n;return}
 var item=new I(id,n),inv=p.getInventory()""")

