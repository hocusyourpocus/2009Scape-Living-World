// Bind only Read Journal buttons. Leave tab switches, headers and the
// achievement diary alone. Unavailable quests never enter QuestRepository.
;(function(){
 'use strict'
 var Q=J('content.data.Quests'),Repo=J('core.game.node.entity.player.link.quest.QuestRepository')
 var UI=J('core.game.interaction.InterfaceListeners'),Fn=J('kotlin.jvm.functions.Function6')
 var dispatch=J('core.game.node.entity.player.link.PacketDispatch'),buffer=dispatch.questLines13
 var Obj=J('java.lang.Object[]'),Int=J('java.lang.Integer'),api=J('core.api.ContentAPIKt')
 var red='<col=8a0808>',blue='<col=08088a>',dark='<col=36291b>',green='<col=14531b>'
 // Group 275 consists of one heading, scenery, a 404 by 215 viewport,
 // a scrollbar, a close button and 300 text rows in 11..310. The first
 // 256 bytes of the cache font are its per-glyph advances in pixels.
 var widths=J('core.cache.Cache').getIndexes()[13].getFileData(495,0)
 function plain(s){return String(s||'').replace(/<[^>]*>/g,'').replace(/\s+/g,' ').trim()}
 function width(s){
  var v=plain(s),w=0
  for(var i=0;i<v.length;i++)w+=(widths[v.charCodeAt(i)]&255)||12
  return w
 }
 function wrap(rows,text){
  var parts=String(text).replace(/[\r\n]+|<br\s*\/?>|<n>/gi,'\n').split('\n')
  parts.forEach(function(part){
   var row='',colour='',strike=''
   function style(){
    var matches=row.match(/<\/?(?:col|str)(?:=[^>]*)?>/gi)||[]
    matches.forEach(function(tag){
     if(/str/i.test(tag))strike=tag.charAt(1)==='/'?'':tag
     else colour=tag.charAt(1)==='/'?'':tag
    })
    return colour+strike
   }
   part.trim().split(/\s+/).forEach(function(word){
    var next=(row?row+' ':'')+word
    if(width(next)<=380||!plain(row)){row=next;return}
    rows.push(row);row=style()+word
   })
   if(plain(row))rows.push(row)
  })
 }
 function title(s){return red+plain(s)+'</col>'}
 function capture(q,p,stage){
  var prior=buffer.get(),a=new Obj(312)
  buffer.set(a)
  try{q.drawJournal(p,stage)}
  finally{if(prior===null)buffer.remove();else buffer.set(prior)}
  return a
 }
 function field(rows,label,text){
  if(!text)return
  var s=String(text).trim()
  if(!/[.?!)]$/.test(s))s+='.'
  wrap(rows,red+label+'   '+blue+s)
 }
 function compose(p,q,name,info){
  if(!q)return [red+'Coming soon', '', blue+'This quest is not yet available in this world.']
  var stage=q.getStage(p),points=q.getQuestPoints(),rows=[],a
  rows.push((stage===100?green+'Completed':stage>0?blue+'In progress':red+'Not started')+dark+'   /   '+points+(points===1?' quest point':' quest points'))
  rows.push('')
  if(info){
   field(rows,'Start',info.start)
   field(rows,'Requirements',info.requires)
   field(rows,'Items',info.items)
   field(rows,'Rewards',info.rewards)
   field(rows,'Notes',info.notes)
  }
  try{a=capture(q,p,stage)}catch(e){err2('Journal '+name,e);return rows}
  var nativeRows=[],blank=false
  // The V6 authored journals begin at nominal line 4. Preserve this
  // text by reflowing it alongside native quests that start at 11.
  for(var n=3;n<=310;n++){
   var s=a[n]&&String(a[n]),v=plain(s)
   if(!v){if(nativeRows.length)blank=true;continue}
   if(!nativeRows.length&&v.toLowerCase()===plain(name).toLowerCase())continue
   if(blank){nativeRows.push('');blank=false}
   wrap(nativeRows,s)
  }
  if(nativeRows.length)rows=rows.concat(['',red+'Quest journal',''],nativeRows)
  return rows
 }
 var legacy={LEARNING_THE_ROPES:'Learning the Ropes',CHASING_JACK_FROST:'Chasing Jack Frost'}
 function render(p,key){
  var item=legacy[key]?null:Q[key],q=item?Repo.getQuests().get(item):null,name=item?String(item.getQuestName()):legacy[key]
  var rows=compose(p,q,name,questInfo13[key]),pd=p.getPacketDispatch()
  api.openInterface(p,275)
  pd.sendString(title(name),275,2)
  for(var i=0;i<300;i++)pd.sendString(rows[i]||'',275,11+i)
  // Script 1207 expects reset first and then the number of 20px rows.
  // Reset to the top even after reading a long journal.
  pd.sendRunScript(1207,'ii',Java.to([Int.valueOf(1),Int.valueOf(Math.min(300,rows.length+1))],'java.lang.Object[]'))
 }
 function bind(button,key){
  if(UI.get(274,button))throw Error('Quest journal button already occupied '+button)
  var handle=Java.extend(Fn,{invoke:function(p,c,op,b,slot,item){
   if(!p||!c||c.getId()!==274||Number(b)!==button)return java.lang.Boolean.FALSE
   render(p,key);return java.lang.Boolean.TRUE
  }})
  UI.add(274,button,new handle())
 }
 var slots={}
 Java.from(Repo.getQuests().values().toArray()).forEach(function(q){
  var k=String(q.getQuest().name())
  if(k!=='TEST_QUEST')slots[q.getButtonId()]=k
 })
 Object.keys(questSlots12).forEach(function(k){slots[questSlots12[k].button]=k})
 // Additional cache controls for seasonal and retired entries. These
 // only handle a click when the unmodified client exposes the control.
 slots[5]='LEARNING_THE_ROPES'
 slots[7]=slots[8]='CHASING_JACK_FROST'
 slots[10]=slots[11]='MYTHS_OF_THE_WHITE_LANDS'
 Object.keys(slots).forEach(function(b){bind(Number(b),slots[b])})
})()

