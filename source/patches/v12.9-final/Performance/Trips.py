from pathlib import Path
import json,sys,collections,csv,re
n=int(sys.argv[1])
base=Path(__file__).resolve().parents[2]/'v4/lab'/('walk'+str(n))
assert (base/'isolated.txt').read_text().strip()=='loopback only'
out=Path(__file__).resolve().parent/'audit'
out.mkdir(exist_ok=True)
last={}
counts=collections.Counter()
failures=collections.Counter()
trips=[];totals=collections.Counter()
bad=0
for raw in (base/'Host.log').open(encoding='utf8',errors='replace'):
 if 'V19 BOT EVENT ' in raw:
  try:e=json.loads(raw.split('V19 BOT EVENT ',1)[1])
  except ValueError:bad+=1;continue
  ev=e['event'];detail=e.get('detail');i=e['session'];t=e['tick'];pos=' '.join(map(str,e['position']))
  if ev=='route_started':
   rec=dict(obs=i,start=t,origin=pos,destination=detail,end='',last_seen='',ticks='',result='unresolved',extension='',reason='')
   trips.append(rec);last[i]=rec
  elif i in last:
   rec=last[i]
   if ev=='study_detour':rec['extension']=str(detail)+' '+str(t)
   elif ev in ('study_stall','study_deadline','study_replan','study_changed'):rec['reason']=ev+' '+str(detail)
   elif ev in ('route_arrived','route_failed','route_interrupted_death') and detail==rec['destination']:
    rec.update(end=t,last_seen=pos,ticks=t-rec['start'],result=ev[6:]);last.pop(i)
    if ev=='route_interrupted_death':rec['reason']='native death during trip'
    if ev=='route_failed' and not rec['reason']:rec['reason']='trip limit or other cancellation' if rec['ticks']>=1600 else 'unclassified'
 elif 'V19 BOT TOTALS ' in raw:
  try:e=json.loads(raw.split('V19 BOT TOTALS ',1)[1])
  except ValueError:bad+=1;continue
  for k,c in e['events'].items():totals[k.split('/')[-1]]+=c
  totals['loggerErrors']+=e.get('loggerErrors',0)
for r in trips:
 if r['destination']=='Taverley':
  counts[r['result']]+=1
  if r['result']=='failed':failures[r['reason']]+=1
if trips:
 with (out/('walk%d-trips.csv'%n)).open('w',newline='') as f:
  w=csv.DictWriter(f,fieldnames=list(trips[0]));w.writeheader();w.writerows(trips)
print(n,'Taverley:',dict(counts),'failure observations',dict(failures))
print('world counters',{k:totals[k] for k in ['route_started','route_arrived','route_interrupted_death','route_failed','study_deadline','study_stall','study_changed','exception','loggerErrors']},'unreadable',bad)
for r in [r for r in trips if r['destination']=='Taverley' and r['end']!=''][-3:]:
 print(r['start'],r['origin'],'->',r['last_seen'],r['ticks'],r['result'],r['reason'])
