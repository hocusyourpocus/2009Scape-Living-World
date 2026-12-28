"""Produce QA-only reports for the V4 candidate. Excludes identities, routes in personal worlds and all account files."""
from pathlib import Path
import json,csv,statistics as stats,math,hashlib,collections,sys,shutil,re
root=Path('lab')
dest=Path('build/qa3')
dest.mkdir(parents=True,exist_ok=True)
def read(p):
 if not p.is_file():return []
 return [list(map(float,r)) for r in csv.reader(p.open()) if r and all(re.fullmatch(r'-?[\d.]+',x) for x in r)]
def stat(d,n='perf'):return read(root/d/(n+'.csv'))
def sha(p):return hashlib.file_digest(p.open('rb'),'sha256').hexdigest()
def write(p,records):
 with (dest/p).open('w',newline='') as out:csv.writer(out).writerows(records)
def p95(xs):
 if not xs:return 0
 return round(sorted(xs)[max(0,math.ceil(len(xs)*.95)-1)],2)
def median(xs):return round(stats.median(xs),2) if xs else 0
def mean(xs):return round(stats.mean(xs),2) if xs else 0
def between(data,a,b):return [r for r in data if a<=r[0]<b]
def performance():
 frames=[['world','run','minute_start','minute_end','client','samples','median_fps','median_native_rolling_p95_ms','p95_of_rolling_p95_ms','peak_heap_mb','post_gc_median_mb','menu_ms','bank_ms','map_ms','observer_857_samples','states']]
 servers=[['world','run','minute_start','minute_end','samples','min_bots','max_bots','min_uids','min_humans','ticks','mean_tick_ms','p95_poll_interval_per_tick_ms','max_poll_interval_per_tick_ms','pct_over_700ms','peak_heap_mb','post_gc_median_mb']]
 summaries=[];comparisons=[]
 for site in ['quiettest','clear14','longtest','repeat14']:
  host=root/site
  if not host.exists():continue
  samples=stat(site,'counts');ticks=stat(site,'ticks')
  for entry in sorted(host.glob('study-*.jsonl')):
   events=[json.loads(l) for l in entry.read_text().splitlines() if l.endswith('}')]
   if len(events)<1:continue
   resumed=host/'resume.jsonl'
   if resumed.is_file() and events[-1]['stage']=='abort':
    events.extend([json.loads(l) for l in resumed.read_text().splitlines() if l.endswith('}')])
   start=events[0]['ms'];duration=events[0].get('duration',0)
   completed=events[-1]['stage']=='complete'
   end=events[-1]['ms'] if events[-1]['stage'] in ['abort','complete','owner-review'] else samples[-1][0]
   ss=between(samples,start,end+1)
   if not ss:continue
   evidence=dest/site;evidence.mkdir(exist_ok=True)
   for src,name in [(resumed,'resume.jsonl'),(entry,entry.name),(host/'ticks.csv','ticks.csv'),(host/'counts.csv','counts.csv'),(root/(site+'-p')/'perf.csv','V4.csv'),(root/(site+'-o')/'perf.csv','V3.csv')]:
    if src.is_file():shutil.copyfile(src,evidence/name)
   summaries.append(dict(site=site,session=start,stage=events[-1]['stage'],error=next((x.get('error') for x in events if 'error' in x),None),duration_seconds=int((end-start)/1000),required_seconds=duration,cycles=sum(e['stage']=='cycle' for e in events),census_rows=len(ss),min_bots=int(min(i[2] for i in ss)),max_bots=int(max(i[2] for i in ss)),min_distinct=int(min(i[3] for i in ss)),min_humans=int(min(i[4] for i in ss)),max_census_gap_seconds=max([round((a[0]-b[0])/1000,1) for a,b in zip(ss[1:],ss)]+[0]),bags={v:sorted({a['ledger'] for a in events if a.get('client')==v and a['stage']=='game'}) for v in ['o','p']},receipt=dict(client=sha(root/(site+'-p')/'game/client.jar'),server=sha(host/'game/server.jar'))))
   clients={k:stat(site+'-'+k) for k in ['p','o']}
   for off in range(0,duration,600):
    a=start+off*1000;b=a+600000
    if end<b:break
    rates={}
    for k,label in [('p','V4'),('o','V3')]:
     data=between(clients[k],a,b);inworld=[r for r in data if len(r)>6 and r[1]==30]
     if not inworld:continue
     q=[r[5] for r in inworld if r[5]>0]
     rates[k]=median(q)
     latency=lambda typ:median([r['latency'] for r in events if a<=r['ms']<b and r.get('client')==k and r['stage']==typ])
     frames.append([site,start,off//60,(off+600)//60,label,len(inworld),median([r[2] for r in inworld]),median(q),p95(q),int(max(r[3] for r in inworld)),median([r[6] for r in inworld]),latency('menu'),latency('bank'),latency('map'),sum(r[4]==857 for r in inworld),'/'.join(str(int(x)) for x in sorted(set(r[1] for r in data)))])
    if len(rates)==2 and rates['o'] and off<1800:comparisons.append((site,start,off//60,rates['o'],rates['p'],round((rates['p']/rates['o']-1)*100,2)))
    cc=between(samples,a,b);tt=between(ticks,a,b)
    if not cc or not tt:continue
    elapsed=[r[3]/r[2] for r in tt if r[2]>0]
    servers.append([site,start,off//60,(off+600)//60,len(cc),int(min(r[2] for r in cc)),int(max(r[2] for r in cc)),int(min(r[3] for r in cc)),int(min(r[4] for r in cc)),int(sum(r[2] for r in tt)),round(sum(r[3] for r in tt)/sum(r[2] for r in tt),1),p95(elapsed),round(max(elapsed),2),round(sum(1 for r in elapsed if r>700)/len(elapsed)*100,2),int(max(r[5] for r in cc)),median([r[6] for r in cc])])
 write('frames.csv',frames);write('host.csv',servers)
 write('comparison.csv',[['world','run','start_min','V3_median_native_p95_ms','V4_median_native_p95_ms','V4_change_pct'],*comparisons])
 (dest/'runs.json').write_text(json.dumps(summaries,indent=2))
 print(comparisons)
 for e in summaries:print(e['site'],e['duration_seconds'],e['cycles'],e['stage'],e['min_bots'],e['max_bots'],e['min_distinct'])
def pilots():
 runs=[['world','samples','unique_max','cap_reached','peak_bots','first_tick','last_tick','seconds_at_500_first_to_last','server_sha256']]
 for s in ['a14','bench14','end14','classic']:
  path=root/s
  data=stat(s,'counts')
  pp=[r for r in data if r[2]==r[3]==500]
  runs.append([s,len(data),int(max(r[3] for r in data)),bool(pp),int(max(r[2] for r in data)),int(data[0][1]),int(data[-1][1]),round((pp[-1][0]-pp[0][0])/1000,1) if pp else 0,sha(path/'game/server.jar')])
  sub=dest/'early';sub.mkdir(exist_ok=True)
  for f in ['counts.csv','ticks.csv']:
   shutil.copyfile(path/f,sub/(s+'-'+f))
  for c in ['p','f','o','t','s']:
   cur=root/(s+'-'+c)
   for f in ['run.jsonl','perf.csv']:
    if (cur/f).is_file():shutil.copyfile(cur/f,sub/(s+'-'+c+'-'+f))
 write('pilots.csv',runs)
if __name__=='__main__':
 pilots();performance()
