// Additional live NPC routes. Keep the existing paid transport dialogues,
// bank PIN, and GE account checks on the normal service paths.
function service10(p,n){
 return n&&p.isActive()&&!p.inCombat()&&!p.isTeleporting()&&!p.getLocks().isInteractionLocked()&&distance(p,n)<=4
}
;[1385,2438].forEach(function(id){listen9(id,2,'travel',function(p,n){
 if(service10(p,n))p.getDialogueInterpreter().open(id,Java.to([n],'java.lang.Object[]'))
})})
listen9(4359,2,'sew',function(p,n){
 if(service10(p,n))p.getDialogueInterpreter().open(4359,Java.to([n],'java.lang.Object[]'))
})
;[1998,1999,2000].forEach(function(id){listen9(id,2,'pet',function(p,n){
 if(!service10(p,n))return
 p.faceLocation(n.getLocation());p.animate(new Anim(833));msg6(p,'You gently pat the cow. It gives a low moo.')
})})
;['bank','collect','talk-to'].forEach(function(op){listen9(5383,2,op,function(p,n){
 function account(i){
 if(!service10(p,n))return
 if(!i)API6.openBankAccount(p)
 else if(farmGE10)farmGE10.handle(p,n,'collect')
 }
 if(op==='talk-to')menu9(p,'Odovacar',['Bank','Collect Grand Exchange offers'],account)
 else account(op==='bank'?0:1)
})})
// Local one-item errands for Work-for entries absent from the native
// employer list. Existing jobs, quests and quest dialogue are not altered.
;[[758,1944],[918,1759],[2237,315],[2238,2309],[3806,1947]].forEach(function(row){
 listen9(row[0],2,'work-for',function(p,n){
 if(!service10(p,n))return
 var id=row[1],job='errand'+row[0],today=String(J('java.time.LocalDate').now()),name=String(new Item(id).getName())
 if(profile6(p)[job]===today){msg6(p,'You already completed this errand today.');return}
 menu9(p,String(n.getName())+' needs '+name,['Deliver one for 250 coins','Maybe later'],function(i){
 if(i||!service10(p,n))return
 var v=profile6(p)
 if(v[job]===today)return
 if(p.getInventory().getAmount(id)<1){msg6(p,'Bring one '+name+' in your pack.');return}
 if(p.getInventory().getAmount(995)>2147483397){msg6(p,'Bank some coins first.');return}
 if(!use5(p,id,1))return
 if(!add6(p,995,250)){add6(p,id,1);msg6(p,'Make room for the payment.');return}
 v[job]=today;keep6(p,v);msg6(p,'Delivery complete. You earned 250 coins.')
 })
 })
})
