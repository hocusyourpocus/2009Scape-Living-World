"""Use in-run timestamps only. No session stitching. No discarded delay spikes."""
from pathlib import Path
import datetime as dt,math,json,statistics as st,sys,collections,csv,hashlib
q=Path(__file__).resolve().parent
audit=q/'audit'
audit.mkdir(exist_ok=True)
def readrows(f,sep=','):
 with f.open() as h:
  for line in h:
   if not line.endswith('\n'):continue
   yield list(map(float,line.split(sep)))
def summary(v):
 v=sorted(v)
 return dict(samples=len(v),min=round(v[0],2),median=round(st.median(v),2),p95=round(v[math.ceil(len(v)*.95)-1],2),p99=round(v[math.ceil(len(v)*.99)-1],2),max=round(v[-1],2)) if v else {}
def percent(series,n=1):return 100*sum(series)/max(1,len(series))
def mkt(t):
 return dt.datetime.fromtimestamp(t*.001,dt.timezone(dt.timedelta(hours=-5))).isoformat(timespec='milliseconds')
def report(n):
 d=q.parents[1]/'v4/lab'/('walk'+str(n))
 assert (d/'isolated.txt').read_text().strip()=='loopback only'
 ff=list(d.glob('study-*.jsonl'))
 assert len(ff)==1
 ev=list(map(json.loads,ff[0].read_text().splitlines()))
 first,last=ev[0],ev[-1]
 start,end=first['ms'],last['ms']
 dur=last['monotonicNs']-first['monotonicNs']
 elapsed=end-start
 co=list(readrows(d/'counts.csv'));ticks=list(readrows(d/'ticks.csv'))
 frames={}
 for k in 'op':
  cd=Path(str(d)+'-'+k)
  frames[k]=list(readrows(cd/'perf.csv'))
 def metrics(a,b):
  def select(rows):return [r for r in rows if a<=r[0]<b]
  c=select(co);t=select(ticks)
  r=dict(start=mkt(a),end=mkt(b),samples=len(c),bots=summary([x[2] for x in c]),ids=summary([x[3] for x in c]),players=summary([x[4] for x in c]),intervalsMs=summary([y[0]-x[0] for x,y in zip(c,c[1:])]),tickCount=sum(x[2] for x in t),tickMs=summary([x[3] for x in t]),tickIntervalsOver1200ms=sum(x[3]>1200 for x in t),ticksPerSample=summary([x[2] for x in t]),heapMB=summary([x[5] for x in c]),afterGcMB=summary([x[6] for x in c]))
  for key,k in [('v3','o'),('v4','p')]:
   f=select(frames[k]);fps=[i[2] for i in f if i[1]==30 and i[2]>0]
   outcomes=[v for v in ev if v.get('client')==k and a<=v['ms']<b]
   intervals=[y[0]-x[0] for x,y in zip(f,f[1:])]
   r[key]=dict(framesets=len(f),samplingGapMs=summary(intervals),states=dict(collections.Counter(int(x[1]) for x in f)),fps=summary(fps),impliedFrameMs=summary([1000/f for f in fps]),rollingP95Ms=summary([x[5] for x in f if x[5]>0]),heapMB=summary([i[3] for i in f]),afterGcMB=summary([i[6] for i in f]),stages=dict(collections.Counter(x['stage'] for x in outcomes)),stepsMsIncludingSettling=summary([v['latency'] for v in outcomes if 'latency' in v]),inventories=sorted(set(x['ledger'] for x in outcomes if 'ledger' in x)),locations=sorted(set(x['location'] for x in outcomes if 'location' in x)))
  return r
 overall=metrics(start,end+1)
 blocks=[metrics(a,min(a+600000,end+1)) for a in range(start,end-15000,600000)]
 cycles=sum(x['stage']=='cycle' for x in ev)
 note=dict(site=n,status=last['stage'],start=mkt(start),last=mkt(end),wallSeconds=elapsed/1000,monotonicSeconds=dur/1e9,cycles=cycles,requested=first['duration'],failure=last.get('error',''),overall=overall,tenMinuteBlocks=blocks)
 if last['stage']=='complete':
  seconds=first['duration'];attempts=seconds//180
  assert elapsed>=1000*seconds and dur>=10**9*seconds and cycles==attempts
  assert overall['players']['min']==overall['players']['max']==2
  for field in ('bots','ids'):
   assert overall[field]['min']==overall[field]['max']==first['bots']
  for k in ('v3','v4'):
   stages=overall[k]['stages']
   for step in ['chat','bank','menu','cancel','close bank','map','zoom','close map','game']:
    assert stages[step]==attempts
   if n==24 and k=='v4':
    # Validate the one observed V4 inventory transition. Keep both raw values.
    # The first post-event chat sample lacked the noted cage. It returned
    # when the bank refreshed at tick 4100. Do not discard this discrepancy.
    gap='inv 93 0:995x75 1:304x1 2:591x1 3:1512x2 4:1350x1 6:318x1 slots=6'
    assert hashlib.sha256(gap.encode()).hexdigest()[:12]=='ad21c73515a6'
    assert overall[k]['inventories']==sorted(['70e31a1544ef','2e3e9073f9ed','ad21c73515a6'])
    observer,=[r for r in ev if r['stage']=='observer-note']
    sequence=[r['ledger'] for r in ev if r.get('client')=='p' and r.get('ledger')]
    assert sequence.count('70e31a1544ef')>0 and sequence.count('2e3e9073f9ed')>0
    split=sequence.index('ad21c73515a6')
    assert sequence==['70e31a1544ef']*split+['ad21c73515a6']+['2e3e9073f9ed']*(len(sequence)-split-1)
    unexpected,=[r for r in ev if r.get('ledger')=='ad21c73515a6']
    nextUpdate=next(r for r in ev if r.get('ledger')=='2e3e9073f9ed')
    assert unexpected['tick']==4097 and nextUpdate['tick']==4100
    note['temporarySlotDiscrepancy']=dict(sample=unexpected,view=gap,nextObservation=nextUpdate,firstLaterFullBag=observer['after'])
    for tag,h in [('before','70e31a1544ef'),('after','2e3e9073f9ed')]:
     assert hashlib.sha256(observer[tag].encode()).hexdigest()[:12]==h
    assert observer['normalized']=={'995':75,'303':1,'590':1,'1511':2,'1349':1,'13431':1,'317':1}
    alerts=[r for r in ev if r['stage']=='abort']
    assert len(alerts)==2 and alerts[0]['error']=='p inventory changed'
    assert alerts[1]['tick']==8418 and alerts[1]['error'].startswith('p timeout bank state 30') and '3222,3218,0' in alerts[1]['error']
    assert not (d/'ended.txt').exists()
    assert [r['i'] for r in ev if r['stage']=='cycle']==list(range(40))
    assert sum(1 for r in ev if r['stage']=='start')==1
    assert all(r['ms']>=l['ms'] and r['monotonicNs']>=l['monotonicNs'] and r['tick']>=l['tick'] for l,r in zip(ev,ev[1:]))
    for axis in ['v3','v4']:
     assert set(overall[axis]['states'])=={30}
    assert all(x[0]<y[0] and x[1]<y[1] for x,y in zip(ticks,ticks[1:]) if start<=x[0]<end)
    assert all(0 <= r['ms']-start-i*180000 < 180000 for i,r in enumerate(r for r in ev if r['stage']=='cycle'))
    note['observerEvents']=[r for r in ev if r['stage'] in ('abort','observer-note','respawn-note')]
    death,=[r for r in ev if r['stage']=='respawn-note']
    assert death['alertTick']==8418 and 0<death['timeFromAlertMs']<90000
    retry=next(r for r in ev if r['stage']=='bank' and r.get('client')=='p' and r['ms']>death['ms'])
    assert retry['pouch'] and retry['location']=='3222,3218,0' and retry['ledger']=='2e3e9073f9ed'
    note['bankRetryAfterDeath']=retry
   else:
    assert len(overall[k]['inventories'])==1
   assert not (Path(str(d)+('-p' if k=='v4' else '-o'))/'game/livingworld-client-errors.log').exists()
  assert all(r['pouch'] for r in ev if r['stage']=='game' and r['client']=='p')
 (audit/('timed-'+str(n)+'.json')).write_text(json.dumps(note,indent=2))
 print(n,cycles,last['stage'],note['wallSeconds'],note['monotonicSeconds'],'start',note['start'],'end',note['last'])
 print('p95/max tick',overall['tickMs'].get('p95'),overall['tickMs'].get('max'),'FPS median V3,V4',overall['v3']['fps'].get('median'),overall['v4']['fps'].get('median'),'after GC medians',[x['afterGcMB'].get('median') for x in blocks])
for site in sys.argv[1:]:report(int(site))
