// Local Holy Grail quest. Stages, rewards and journal use the native quest repository.
;(function(){
 var J=Java.type,K='HOLY_GRAIL',prior='MERLINS_CRYSTAL',IL=J('core.game.interaction.InteractionListeners')
 var NPC=J('core.game.node.entity.npc.NPC'),Item=J('core.game.node.item.Item'),L=J('core.game.world.map.Location')
 var here={},zero=Java.to([],'java.lang.Object[]'),actors={213:[2766,3503,1],219:[2765,4698,0],220:[2763,4682,1],211:[2961,3505,0],212:[2763,4682,1],210:[2778,4683,2]}
 function say(p,text){p.getPacketDispatch().sendMessage(text)}
 function st(p){return stageQuest12(p,K)}
 function at(p,x,y,z,n){var a=p.getLocation();return a.getZ()===z&&Math.max(Math.abs(a.getX()-x),Math.abs(a.getY()-y))<=n}
 function inside(p){var l=p.getLocation();return l.getX()>=2752&&l.getX()<2816&&l.getY()>=4672&&l.getY()<4736}
 function set(p,n){return st(p)<n&&advanceQuest12(p,K,n)}
 function has(p,id){return p.getInventory().getAmount(id)>0}
 function give(p,id){if(p.getInventory().add(new Item(id,1),false)){p.getInventory().refresh();return true}say(p,'You need a free inventory space.');return false}
 function take(p,id){return has(p,id)&&p.getInventory().remove(new Item(id,1))}
 function travel(p,x,y,z){p.getWalkingQueue().reset();p.getProperties().setTeleportLocation(new L(x,y,z))}
 function make(id){
  if(here[id]&&here[id].isActive())return here[id]
  var l=actors[id],b=NPC.create(id,new L(l[0],l[1],l[2]),zero)
  b.setRespawn(false);b.setWalks(false);b.setWalkRadius(0);b.init();here[id]=b;return b
 }
 function removeActor(id){if(here[id]&&here[id].isActive())here[id].clear();delete here[id]}
 function court(p){
  var crown=st(p)>=80
  removeActor(crown?220:212);make(crown?212:220)
  if(crown)make(210)
 }
 function sword(p){var w=p&&p.getEquipment&&p.getEquipment().get(3);return !!(w&&w.getId()===35)}
 function summon(){
  if(here[221]&&here[221].isActive())return
  var titan
  var T=Java.extend(NPC,{
    checkImpact:function(hit){
      Java.super(titan).checkImpact(hit)
      var p=hit.getAttacker(),s=titan.getSkills()
      if(!p||!p.getQuestRepository||st(p)!==50){hit.neutralizeHits();return}
      if(!sword(p)&&Math.max(0,hit.getEstimatedHit())+Math.max(0,hit.getSecondaryHit())>=s.getLifepoints()){
        hit.neutralizeHits();s.setLifepoints(s.getStaticLevel(3))
        say(p,'The Titan recovers. Strike the finishing blow with Excalibur.')
      }
    },
    finalizeDeath:function(p){
      var earned=p&&p.getQuestRepository&&st(p)===50&&inside(p)&&sword(p)
      Java.super(titan).finalizeDeath(p)
      if(earned&&set(p,55)){
       make(219);travel(p,2787,4708,0);say(p,'The Titan falls. You cross the broken bridge. Seek the fisherman on the western bank.')
      }else if(p&&p.getQuestRepository&&st(p)===50)say(p,'Use the whistle to return and challenge the Titan with Excalibur.')
    }
  })
  titan=new T(221,new L(2792,4708,0));titan.setWalks(false);titan.setWalkRadius(0);titan.setRespawn(false);titan.init();here[221]=titan
 }
 var notes={
  0:['King Arthur has a new expedition for me at Camelot.',"I need Merlin's Crystal and 20 Attack."],
  10:['Speak to Merlin upstairs in the east study at Camelot.','If the study door is shut, open it to call Merlin.'],
  20:['Bank weapons and armour. Visit the High Priest in the','church on Entrana, then question the crone nearby.'],
  25:['Ask the crone in the Entrana church about the realm.'],
  30:['Galahad lives west of McGrubor\'s Wood. Ask him for a','keepsake from the court of the Fisher King.'],
  40:['Take the holy table napkin to the upper floor of Draynor','Manor. Open the door to the southern room and take','two magic whistles. Galahad can replace the napkin.'],
  50:['Stand below the four posts north of the Brimhaven gold','mine and blow a whistle. Defeat the Black Knight Titan','by the bridge. Make the last hit with Excalibur.'],
  55:['Find the fisherman on the west bank, north of the castle.'],
  60:['Ring the Grail bell by the north castle gate. Speak to','the Fisher King. The fisherman can replace a lost bell.'],
  65:['Blow a whistle to return to Brimhaven. Ask King Arthur','where I should look for the lost prince.'],
  70:['Blow on the feather. Open the sacks in the east hut in','Goblin Village. Bring a whistle for Sir Percival.'],
  75:['Speak to Sir Percival by the sacks with a spare whistle.','Open the sacks again if he is absent. The Draynor Manor','door provides replacements with a holy table napkin.'],
  80:['Return under the posts with a whistle. Ring the bell at','the castle and speak to the new king.'],
  85:['The new king can take me to the eastern tower. Ask the','Grail Maiden there for the Holy Grail.'],
  90:['Bring the Holy Grail back to King Arthur in Camelot.','The maiden can replace a lost Grail.'],
  100:['Percival took his place at court and I carried the Holy','Grail home to Camelot.']
 }
 registerQuest12({key:K,qp:2,icon:19,xp:[[5,11000],[1,15300]],rewards:['11,000 Prayer XP','15,300 Defence XP'],journal:function(p,s){return notes[s]||notes[0]}})
 function bind(id,type,op,fn){
  var fallback=IL.get(id,type,op)||IL.get(op,type)
  if(IL.get(id,type,op))return
  var F=Java.extend(J('kotlin.jvm.functions.Function2'),{invoke:function(p,o){
   function normal(){return fallback?fallback.invoke(p,o):false}
   try{if(fn(p,o,st(p),normal)===false)return normal()}catch(e){print('[Grail] '+id+' '+op+' '+e);say(p,'That action was interrupted. Try again.')}
   return true
  }})
  IL.add(id,type,Java.to([op],'java.lang.String[]'),new F())
 }
 function talk(id,fn){bind(id,2,'talk-to',fn)}
 function choose(p,title,a,b,fn){if(!menu9(p,title,[a,b],fn))say(p,'Finish your other conversation first.')}
 function speaking(p,o){var l=o.getLocation();return o.isActive()&&at(p,l.getX(),l.getY(),l.getZ(),4)}
 function story(id,when,label,func){
   talk(id,function(p,o,s,normal){
    if(!when(p,s))return false
    choose(p,'Choose a subject',label,'Other matters',function(i){if(!speaking(p,o))return;if(i===1)normal();else if(st(p)===s)func(p,s)})
   })
 }
 story(251,function(p,s){return s<100&&stageQuest12(p,prior)>=100},'The Holy Grail',function(p,s){
   if(!s){
    if(p.getSkills().getStaticLevel(0)<20){say(p,'Arthur asks you to return with 20 Attack.');return}
    if(set(p,10)){make(213);say(p,'Arthur: A cup has gone missing from an older court. Ask Merlin in his east study where to begin.')}
    return
   }
   if(s===65||s===70||s===75){
    if(!has(p,18)&&!give(p,18))return
    set(p,70);say(p,'Arthur: Percival wore this golden feather. Blow on it and follow the direction it bends.');return
   }
   if(s===90&&has(p,19)){
    if(!canRewardQuest12(p,K)||!take(p,19))return
    if(!set(p,100)){give(p,19);return}
    say(p,'Arthur: The Grail is safe, and the old king has an heir. You have done Camelot a great service.');return
   }
   say(p,notes[s][0]+' '+(notes[s][1]||''))
 })
 function merlin(p,o,s){
   if(s===10){set(p,20);say(p,'Merlin: Ask the High Priest on Entrana. A traveller at the church may remember the road into the realm.')}
   else say(p,'Merlin: Keep the blade of the lake safe. You may yet need it.')
 }
 talk(213,merlin)
 story(249,function(p,s){return s===10},'The missing Grail',function(p,s){merlin(p,null,s)})
 story(216,function(p,s){return s===20},'The holy vessel',function(p){set(p,25);say(p,'High Priest: A woman here has seen that court. Ask the crone about the road you cannot see.')})
 story(217,function(p,s){return s===25},'The hidden realm',function(p){set(p,30);say(p,'Crone: The court knows its own. Find Galahad west of the wood and borrow something from his table.')})
 story(218,function(p,s){return s>=30},'A token of the Fisher King',function(p){
   if(!has(p,15)&&!give(p,15))return
   set(p,40);say(p,'Galahad: I saved this napkin. Carry it to the southern room on the top floor of Draynor Manor.')
 })
 bind(24,1,'open',function(p,o,s){
   if(s!==10||!at(p,2764,3503,1,3))return false
   make(213);merlin(p,null,s)
 })
 bind(22,1,'open',function(p,o,s){
   if(!at(p,3106,3361,2,3))return false
   if(s<40||!has(p,15)){say(p,'The room stays shut. You need a keepsake from Galahad.');return}
   choose(p,'The napkin reveals two whistles','Take magic whistles','Leave them',function(i){
    if(i||!at(p,3106,3361,2,3)||st(p)<40||!has(p,15))return
    while(p.getInventory().getAmount(16)<2){if(!give(p,16))break}
    if(!has(p,16))return
    set(p,50);say(p,'The whistles are marked with four posts near the gold mine north of Brimhaven. Save one for a companion.')
   })
 })
 // Do not strand a visitor who drops their last means of leaving the realm.
 bind(16,0,'drop',function(p,o,s){
   if(!inside(p)||s<50||p.getInventory().getAmount(16)>1)return false
   say(p,'Keep one whistle for the return journey. You can drop it after leaving the realm.')
 })
 bind(16,0,'blow',function(p,o,s){
   if(!has(p,16)||s<50||p.isTeleporting()||p.inCombat())return
   if(inside(p)){travel(p,2741,3236,0);return}
   if(!at(p,2741,3235,0,2)){say(p,'The note fades. It will only carry under the four posts by Brimhaven.');return}
   if(s===50){summon();travel(p,2796,4708,0);say(p,'The Black Knight Titan bars the bridge to the west.')}
   else{make(219);travel(p,2787,4708,0);say(p,'You arrive on the west bank. Find the fisherman north of the castle.')}
 })
 talk(221,function(p){say(p,'Black Knight Titan: You will need more than ordinary steel to pass me.')})
 talk(219,function(p,o,s){
   if(!inside(p)||s<55){say(p,'Fisherman: The bridge is guarded.');return}
   if(!has(p,16)&&!give(p,16))return
   if(!has(p,17)&&!give(p,17))return
   set(p,60);say(p,'Fisherman: Ring this bell outside the north gate, just south of me. The court will admit you.')
 })
 bind(17,0,'ring',function(p,o,s){
   if(!has(p,17)||!inside(p)||s<60||p.isTeleporting()||p.inCombat())return
   if(at(p,2764,4683,1,6)||at(p,2777,4683,2,6)){
     court(p);say(p,'The royal court answers your bell.');return
   }
   if(!at(p,2768,4692,0,5)){say(p,'Ring the bell just outside the north castle gate.');return}
   court(p);travel(p,2764,4683,1);say(p,'A servant shows you into the royal chamber.')
 })
 talk(220,function(p,o,s){
   if(s===60&&inside(p)){set(p,65);say(p,'Fisher King: Find my son Percival. Take word to Arthur before my kingdom is lost.')}
   else say(p,'Fisher King: My son must know the way home.')
 })
 bind(18,0,'blow-on',function(p,o,s){
   if(!has(p,18)||s<70)return
   var l=p.getLocation(),dx=2962-l.getX(),dy=3505-l.getY()
   say(p,at(p,2962,3505,0,5)?'The feather points at the sacks.':'The feather bends '+(Math.abs(dy)>4?(dy>0?'north':'south'):'')+(Math.abs(dx)>4?(dx>0?'east':'west'):'')+' towards the east hut in Goblin Village.')
 })
 ;['prod','open'].forEach(function(op){bind(23,1,op,function(p,o,s){
   if(!at(p,2962,3505,0,3))return false
   if((s!==70&&s!==75)||!has(p,18)){say(p,'The sacks rustle. Bring the golden feather Arthur gave you.');return}
   if(op==='prod'){say(p,'Something inside the sack protests. Try opening it.');return}
   make(211);set(p,75);say(p,'You free Sir Percival. Speak to him and offer a magic whistle.')
 })})
 talk(211,function(p,o,s){
   if(s!==75||!at(p,2962,3505,0,5)){say(p,'Sir Percival: I should be on my way.');return}
   if(!take(p,16)){say(p,'Sir Percival: Bring me a magic whistle so I can reach my father.');return}
   if(!set(p,80)){give(p,16);return}
   take(p,18);say(p,'Sir Percival: I remember this sound. Meet me in the castle.');removeActor(211)
 })
 function escort(p){if(st(p)<80||!inside(p))return;make(210);set(p,85);travel(p,2777,4683,2);say(p,'King Percival: My father is at peace. The maiden in the eastern tower will give you the Grail.')}
 talk(212,function(p){escort(p)})
 talk(210,function(p,o,s){
   if(!inside(p)||s<85||s>=100){say(p,'Grail Maiden: The new king will receive you first.');return}
   if(!has(p,19)&&!give(p,19))return
   set(p,90);say(p,'Grail Maiden: Take the Grail to Camelot. Sound the whistle to return.')
 })
})()

