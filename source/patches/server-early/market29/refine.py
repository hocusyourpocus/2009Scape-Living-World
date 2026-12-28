from pathlib import Path
d=Path(__file__).resolve().parent
s=(d/'econ/turael.js').read_text()
s=s.replace("P.give(q,10000,'Test')","P.give(q,5000000,'Test')").replace('P.balance(q)===10000-price','P.balance(q)===5000000-price')
s=s.replace(' var price=shop.getBuyPrice(q,0).getAmount()',""" var price=shop.getBuyPrice(q,0).getAmount(),pricing={},rows=shop.getStock()
 for(var t=0;t<rows.length;t++)pricing[rows[t].getItemId()]=shop.getBuyPrice(q,t).getAmount()
 print('SLAYER_PRICES',JSON.stringify(pricing))""")
s=s.replace(" assert(n.getLocation().equals(site),'stationary after packet sequence')",""" for(var t=1;t<rows.length;t++){
  var item=rows[t].getItemId(),money=P.balance(q),cost=shop.getBuyPrice(q,t).getAmount()
  proc.invoke(PP.INSTANCE,Java.to([new IF(q,196,1,620,23,t,item)],'java.lang.Object[]'))
  assert(q.getInventory().getAmount(item)===1&&cost>0&&P.balance(q)===money-cost,'slayer sale '+item)
 }
 print('SLAYER_PURCHASES',rows.length)
 assert(n.getLocation().equals(site),'stationary after packet sequence')""")
(d/'econ/fullslayer.js').write_text(s)
b=d/'build.py'
s=b.read_text()
if 'phoenix.py' not in s:
 b.write_text(s.replace("modules+=['../summon29/patch.py']","modules+=['../summon29/patch.py']\n if 'phoenix' in sys.argv:modules+=['../summon29/phoenix.py']"))

