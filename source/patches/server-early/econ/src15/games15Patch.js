// Private practice in a loaded Games Room. Results live only on the player.
// Never create bets, award items, persist progress, grant XP or apply real damage.
;(function(){
 var RM=J('core.game.world.map.RegionManager'),F=J('kotlin.jvm.functions.Function2'),A=J('core.game.world.update.flag.context.Animation')
 var RP=J('content.global.skill.construction.RoomProperties'),empty='wf-games15-last',seq='wf-games15-sequence'
 var SB=J('core.game.node.scenery.SceneryBuilder'),SC=J('core.game.node.scenery.Scenery')
 function choose(n){return Math.floor(Math.random()*n)}
 function near(p,o){
  if(!p||!o||!p.isActive()||!o.isActive()||p.inCombat()||p.isTeleporting()||distance(p,o)>4)return false
  var h=p.getHouseManager()
  if(!h.isInHouse(p)||h.isBuildingMode())return false
  var l=o.getLocation(),r=h.getRoom(l)
  if(!r||r.getProperties()!==RP.GAMES_ROOM||h.getRoom(p.getLocation())!==r)return false
  var ob=RM.getObject(l.getZ(),l.getX(),l.getY(),o.getId())
  return !!ob&&ob.isActive()&&ob.getId()===o.getId()&&ob.getLocation().equals(l)
 }
 function attach(id,option,run){
  if(IL6.get(id,1,option))return
  var cb=Java.extend(F,{invoke:function(p,o){
   if(!near(p,o)){msg6(p,'Enter your own Games Room in normal mode to practise.');return true}
   var n=String(GW.getTicks())+'/'+id+'/'+choose(1000000)
   p.setAttribute(seq,n)
   function current(){return String(p.getAttribute(seq))===n&&near(p,o)}
   function show(title,labels,next){
    if(!current())return
    menu9(p,title,labels.concat(['Stop practice']),function(i){
     if(i<0||i>=labels.length||!current()){if(String(p.getAttribute(seq))===n)p.removeAttribute(seq);return}
     next(i)
    })
   }
   function finish(s){if(current()){p.removeAttribute(seq);p.setAttribute(empty,String(s));msg6(p,s)}}
   if(option==='open'){
    var score=p.getAttribute(empty)
    p.removeAttribute(seq)
    msg6(p,score?'Last practice - '+score:'This chest is empty. Finish a practice game to record a result.')
    msg6(p,'Solo practice has no stake or prize.')
    var opened=new SC(id-1,o.getLocation(),o.getType(),o.getRotation())
    SB.replace(o,opened,5)
    return true
   }
   run(p,id,show,finish)
   return true
  }})
  IL6.add(id,1,Java.to([option],'java.lang.String[]'),new cb())
 }
 function range(p,id,show,finish){
  var game=id===13398?'Hoop and stick':id===13400?'Darts':'Archery',turn=0,score=0
  function step(){
   if(turn===10){finish(game+' - '+score+' points in 10 shots.');return}
   show(game+' '+(turn+1)+'/10  Score '+score,['Steady shot','Aim for the centre'],function(i){
    var lv=Math.min(99,p.getSkills().getLevel(4)),chance=(i===0?63:26)+Math.floor(lv/3)
    var points=choose(100)<chance?(i===0?2+choose(4):7+choose(4)):0
    score+=points;turn++
    msg6(p,points?'You score '+points+' points.':'You missed.')
    step()
   })
  }
  step()
 }
 function stone(p,id,show,finish){
  var name=['Clay','Limestone','Marble'][id-13392],hp=20+10*(id-13392),turn=0
  function step(){
   if(hp<=0){finish(name+' stone - broken in '+turn+' hits.');return}
   show(name+' stone - '+hp+' left',['Controlled hit','Power hit'],function(i){
    var skill=Math.min(99,p.getSkills().getLevel(2)),dmg=i===0?3+Math.floor(skill/20):1+choose(10+Math.floor(skill/12))
    hp-=dmg;turn++
    msg6(p,'Your hit chips away '+dmg+' points.')
    step()
   })
  }
  step()
 }
 function balance(p,id,show,finish){
  var target=3+(id-13395)*2,stepNo=0,ok=0,pairs=['Fire','Water','Earth','Air']
  msg6(p,'Choose the opposing element. Water counters fire and air counters earth.')
  function step(){
   if(stepNo>=target){finish('Elemental balance - '+ok+' of '+target+' balanced.');return}
   var x=choose(4)
   show('Counter '+pairs[x]+' ('+(stepNo+1)+'/'+target+')',pairs,function(i){
    if(i===(x^1)){ok++;msg6(p,'The elements balance.')}else msg6(p,'The opposing element was '+pairs[x^1]+'.')
    stepNo++;step()
   })
  }
  step()
 }
 function jester(p,id,show,finish){
  var names=['Wave','Bow','Dance','Cheer'],moves=[863,858,866,862],count=0,ok=0
  function step(){
   if(count>=10){finish('Jester - '+ok+' out of 10 matched.');return}
   var k=choose(4)
   show('Copy '+names[k]+' ('+(count+1)+'/10)',names,function(i){
    p.animate(new A(moves[i]));if(i===k)ok++
    msg6(p,i===k?'A match!':'The jester chose '+names[k]+'.');count++;step()
   })
  }
  step()
 }
 function hunt(p,id,show,finish){
  var goal=choose(16),turns=0,before=99,names=['North','East','South','West']
  msg6(p,'Find the fairy on a four by four board. Pick a row, then a column. You have six guesses.')
  function step(){
   if(turns===6){finish('Treasure hunt - the fairy hid at '+names[Math.floor(goal/4)]+' '+(1+goal%4)+'.');return}
   show('Row ('+(turns+1)+'/6)',names,function(r){
    show(names[r]+' row - column',['1','2','3','4'],function(c){
     var away=Math.abs(r-Math.floor(goal/4))+Math.abs(c-goal%4);turns++
     if(away===0){finish('Treasure hunt - found in '+turns+' guesses.');return}
     msg6(p,(away===1?'Very hot! ':away<=3?'Warm. ':'Cold. ')+(before===99?'':away<before?'Warmer.':away>before?'Colder.':'Same distance.'))
     before=away;step()
    })
   })
  }
  step()
 }
 function hang(p,id,show,finish){
  var words=['RUNE','BANK','ANVIL','PLANK','DRAGON','SWORD','SHARK','SPELL','ARROW'],word=words[choose(words.length)],shown=word.replace(/./g,'_'),errors=0
  function step(){
   if(shown===word||errors>=6){finish('Hangman - '+(shown===word?'solved ':'missed ')+word+' with '+errors+' errors.');return}
   var pos=shown.indexOf('_'),letters=[word[pos]]
   while(letters.length<4){var s=String.fromCharCode(65+choose(26));if(letters.indexOf(s)<0&&word.indexOf(s)<0)letters.push(s)}
   var j=choose(4),a=letters[j];letters[j]=letters[0];letters[0]=a
   show(shown.split('').join(' ')+'   '+errors+'/6',letters,function(i){
    var ch=letters[i];if(ch===word[pos]){for(var k=0;k<word.length;k++)if(word[k]===ch)shown=shown.slice(0,k)+ch+shown.slice(k+1)}
    else errors++
    step()
   })
  }
  step()
 }
 ;[13385,13387,13389].forEach(function(id){attach(id,'open',null)})
 ;[13392,13393,13394].forEach(function(id){attach(id,'set-up',stone)})
 ;[13395,13396,13397].forEach(function(id){attach(id,'activate',balance)})
 attach(13398,'hoop',range);attach(13400,'throw-at',range);attach(13402,'shoot-at',range)
 attach(13390,'activate',jester);attach(13379,'activate',hunt);attach(13404,'activate',hang)
})()
