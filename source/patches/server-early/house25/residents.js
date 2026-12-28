const fs=require("fs"),vm=require("vm"), assert=require("assert")
const src=fs.readFileSync('../zip25/World25.js','utf8')
function between(a,b){
 const i=src.indexOf(a),j=src.indexOf(b,i+1)
 assert(i>=0&&j>i&&src.lastIndexOf(a)===i)
 return src.slice(i,j)
}
let reads=0,hits=0,checks=0
let limit=0
for(let quiet of [false,true]) for(let enabled of [0,1,2]) for(let idle of [true,false])
 for(let a of [true,false]) for(let b of [true,false]) for(let flip of [true,false])
 for(let stock of [-1,0,1]) for(let live of [true,false]) for(let far of [true,false]) {
 let row=(n,x,d,active,q)=>({w:{job:0,home6:{stock:q}},index:-2,b:{name:n,place:x,isActive:()=>active},d})
 let pool=[row('near',a,1,live,stock),row('far',b,far?7:6,true,2)]
 if(flip)pool.reverse()
 let response=[],c={p:{},announced:20},ctx={
  J:()=>({inMarket:q=>q.place}),last:{frontier:{event:{mode:0},rounds:20},settings:{chat:enabled}},
  step5:241,idle6:()=>idle,profile6:()=>({quiet}),locals:()=>{reads++;return pool},jobs:[[0,4]],itemName:()=> 'trout',
  sendLine:(r,t)=>{assert(t==='Selling trout. Right-click Trade with me.');response.push(r.b.name);hits++;return true}}
 run(ctx,c)
 let eligible=!quiet&&enabled===2&&idle,want=eligible?(a&&live&&stock>0?'near':b&&!far?'far':null):null
 assert.deepStrictEqual(response,want?[want]:[])
 if(eligible){assert.strictEqual(c.tradeAt,want?541:256)}
 ctx.step5=255;ctx.socialTick6(c)
 assert.deepStrictEqual(response,want?[want]:[])
 checks+=3
}
function run(ctx,c){vm.runInNewContext(between('var market25=','function sendLine(')+between('function socialTick6(c)','function living6('),ctx);ctx.socialTick6(c)}
console.log('RESIDENT OK',checks,'assertions',reads,'searches',hits,'ads')

